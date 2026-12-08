// Proof: does a client record actually reach the training set, and does the same client's
// chat/wish traffic resolve through the dynamic verb library?
//
// The primary reading is the live world. A committed fixture is read only to report drift; it is
// never allowed to become the green live cell. Missing live stores produce LIVE_UNAVAILABLE.
//
//   node tools/residents/prove-ingest.mjs [--json] [--fixture PATH] [--compare PATH]
//
// Source checks name the actual Java/JS path that produced each artifact; they are checks on the
// implementation, not a substitute for the live rows.

import fs from "node:fs";
import path from "node:path";
import readline from "node:readline";
import { readDecision } from "./src/axis.mjs";
import { verbs, PROJECT_ROOT } from "./src/verbs.mjs";

const args = process.argv.slice(2);
const asJson = args.includes("--json");
const flag = (name, fallback) => {
	const index = args.indexOf(name);
	return index >= 0 && args[index + 1] ? path.resolve(PROJECT_ROOT, args[index + 1]) : fallback;
};
const fixtureOnly = flag("--fixture", null);
const compareRoot = flag("--compare", path.join(PROJECT_ROOT, "tools/proofs/ingest"));
const liveRoot = path.join(PROJECT_ROOT, "run/world/ensouled");
const liveLedger = path.join(PROJECT_ROOT, "run/stream/ledger.jsonl");

// The live ledger is rotated: its history is moved to ledger.full.jsonl and the live file starts
// again at seq 1. Tick continuity across that seam (head ends at tick 1587489, tail begins at
// 1587498) proves both files are one ledger, so a proof of the live world reads the history rather
// than only the newest segment.
function ledgerHistory(file) {
	if (path.basename(file) !== "ledger.jsonl") {
		return [file];
	}
	const archive = path.join(path.dirname(file), "ledger.full.jsonl");
	return fs.existsSync(archive) ? [archive, file] : [file];
}

function label(file) {
	const relative = path.relative(PROJECT_ROOT, file);
	return relative.startsWith("..") ? file.replaceAll("\\", "/") : relative.replaceAll("\\", "/");
}

function readJsonl(file) {
	const rows = [];
	if (!fs.existsSync(file)) {
		return rows;
	}
	fs.readFileSync(file, "utf8").split(/\r?\n/).forEach((line, index) => {
		if (!line.trim()) {
			return;
		}
		try {
			rows.push({ ...JSON.parse(line), _line: index + 1 });
		} catch {
			// A partial trailing row is not evidence yet.
		}
	});
	return rows;
}

function readJson(file, fallback) {
	try {
		return JSON.parse(fs.readFileSync(file, "utf8"));
	} catch {
		return fallback;
	}
}

function sourceCheck(name, relative, markers) {
	const file = path.join(PROJECT_ROOT, relative);
	const text = fs.existsSync(file) ? fs.readFileSync(file, "utf8") : "";
	const missing = markers.filter((marker) => !text.includes(marker));
	return {
		name,
		file: relative,
		markers,
		status: missing.length ? "FAIL" : "PASS",
		detail: missing.length ? `missing ${missing.join(", ")}` : "path present",
	};
}

function coverageFromPackage(pkg) {
	if (!pkg || !Array.isArray(pkg.coverage)) {
		return null;
	}
	const table = new Map();
	for (const entry of pkg.coverage) {
		if (entry && typeof entry.axis === "string" && Array.isArray(entry.values)) {
			table.set(entry.axis, new Set(entry.values.map(String)));
		}
	}
	return table.has("establishment") ? table : null;
}

async function scanLedger(files, wanted) {
	const found = [];
	let coverage = null;
	for (const file of files) {
		if (!fs.existsSync(file)) {
			continue;
		}
		const input = fs.createReadStream(file, { encoding: "utf8" });
		const lines = readline.createInterface({ input, crlfDelay: Infinity });
		for await (const line of lines) {
			if (!line.includes("civilian.axis-cells/1") && !line.includes("civilian.decision/1")) {
				continue;
			}
			let row;
			try {
				row = JSON.parse(line);
			} catch {
				continue;
			}
			const detail = row.detail;
			if (!detail) {
				continue;
			}
			const pkg = detail.payload ?? detail;
			if (pkg.format === "civilian.axis-cells/1") {
				coverage = coverageFromPackage(pkg) ?? coverage;
				continue;
			}
			if (pkg.format !== "civilian.decision/1") {
				continue;
			}
			const decision = String(detail.message_id ?? pkg.decision ?? "");
			if (!wanted.has(decision) || !String(pkg.verb_basis ?? "").startsWith("client:")) {
				continue;
			}
			found.push({ envelope: detail, ledgerSeq: row.seq ?? 0 });
		}
	}
	return { coverage, found };
}

function clientSources(motorDir) {
	const byId = new Map();
	if (!fs.existsSync(motorDir)) {
		return byId;
	}
	for (const name of fs.readdirSync(motorDir).filter((value) => value.endsWith(".results.jsonl"))) {
		for (const row of readJsonl(path.join(motorDir, name))) {
			if (row.id) {
				byId.set(row.id, { ...row, _file: label(path.join(motorDir, name)) });
			}
		}
	}
	return byId;
}

function histogram(map) {
	return [...map.entries()].sort((a, b) => b[1] - a[1])
		.map(([key, count]) => `${key}=${count}`);
}

function countsOf(training, frames, acceptedClients, ledger) {
	const sources = new Map();
	const clients = new Map();
	const skills = new Map();
	for (const row of training) {
		sources.set(row.source, (sources.get(row.source) ?? 0) + 1);
		if (row.client) {
			clients.set(row.client, (clients.get(row.client) ?? 0) + 1);
		}
		if (row.source === "client" && row.accepted) {
			const key = `${row.skill}:${row.verb}`;
			skills.set(key, (skills.get(key) ?? 0) + 1);
		}
	}
	return {
		training_rows: training.length,
		client_rows: acceptedClients.length,
		sources: histogram(sources),
		clients: histogram(clients),
		skills_taught: histogram(skills),
		frames: frames.length,
		verbs: verbs.size(),
		packages_found: ledger.found.length,
	};
}

function traceClient(candidate) {
	if (!candidate) {
		return null;
	}
	const { row, result, reading, item } = candidate;
	return {
		training: {
			file: label(candidate.trainingPath),
			line: row._line,
			client: row.client,
			command: row.command,
			decision: row.decision,
			skill: row.skill,
			verb: row.verb,
			verb_basis: row.verb_basis,
			accepted: row.accepted,
		},
		result: {
			file: result._file,
			line: result._line,
			id: result.id,
			status: result.status,
			decision: result.facts?.decision ?? "",
			skill: result.facts?.skill ?? "",
			verb: result.facts?.verb ?? "",
		},
		package: {
			decision: reading.decision,
			ledger_seq: item.ledgerSeq,
			skill: reading.skill,
			verb: reading.verb,
			verb_basis: reading.verb_basis,
			stands: reading.stands,
			refusals: reading.refusals,
		},
		mapping: {
			skill: row.skill,
			verb: row.verb,
			expected: verbs.verbFor(row.skill),
			library_count: verbs.count(row.verb),
		},
	};
}

function traceChat(chatRow, chatFrame, trainingPath, framesPath) {
	if (!chatRow || !chatFrame) {
		return null;
	}
	return {
		file: label(trainingPath),
		line: chatRow._line,
		frame_id: chatRow.frame_id,
		utterance: chatRow.utterance,
		verb: chatRow.verb,
		verb_state: chatRow.verb_state,
		attested: chatRow.attested,
		frame_file: label(framesPath),
		frame_line: chatFrame._line,
		frame_source: chatFrame.source,
		frame_verb: chatFrame.verb,
		frame_basis: chatFrame.verb_basis,
		unattested: verbs.unattestedWords(chatFrame.utterance),
		library_count: verbs.count(chatRow.verb),
	};
}

/** The wish id a ticket was opened for: the key the command, frame and training row share. */
function wishIdOf(ticket) {
	const explicit = String(ticket?.wish ?? "").trim();
	if (explicit) {
		return explicit;
	}
	const purpose = String(ticket?.purpose ?? "");
	return purpose.startsWith("wish:") ? purpose.slice("wish:".length) : "";
}

function legacyWish(tickets, frames, training) {
	const rows = training.filter((row) => row.source === "wish" && row.accepted)
		.sort((a, b) => Number(b.tick ?? 0) - Number(a.tick ?? 0));
	const ticket = tickets.filter((candidate) => String(candidate.purpose ?? "").startsWith("wish:"))
		.sort((a, b) => Number(b.opened_tick ?? 0) - Number(a.opened_tick ?? 0))[0];
	if (!rows.length || !ticket) {
		return null;
	}
	return {
		ticket,
		wishId: wishIdOf(ticket),
		frame: frames.find((frame) => frame.frame_id === rows[0].frame_id) ?? null,
		row: rows[0],
	};
}

/** Completion is read from the ticket's own state and its own spent decisions, never from a frame. */
function wishCompletion(ticket, decisions, packages, planNow, planWhy) {
	if (!ticket) {
		return { state: "", reason: "" };
	}
	const state = String(ticket.state ?? "");
	if (state === "HELD") {
		return { state, reason: `witness: ${ticket.witness || "none recorded"}` };
	}
	if (state === "ABSENT" || state === "REFUSED") {
		return { state, reason: `closed: ${ticket.closed_why || "no reason recorded"}` };
	}
	const used = Number(ticket.used_cells ?? 0);
	const declared = Number(ticket.declared_cells ?? 0);
	const window = `window [${ticket.opened_tick ?? 0}..${ticket.closes_tick ?? 0}] is ABSENT`;
	const first = packages?.[0] ?? null;
	const plan = planNow
		? `; plan now ${planNow}${planWhy ? ` (replanned: ${planWhy})` : ""}`
		: "";
	const spent = decisions.length
		? `${decisions.length} decision(s) spent${first
			? ` (first method ${first.skill}:${first.verb}, cell ${first.cell})` : ""}, no delivery observed`
		: "no decision has spent a cell";
	return { state: state || "OPEN", reason: `${window}; ${used}/${declared} cells; ${spent}${plan}` };
}

function traceWish(ticket, wishId, frame, row, skill, decisions, packages, completion,
		trainingPath, workPath, wishTrained, planNow, planWhy, legacy) {
	if (!ticket) {
		return null;
	}
	const basis = String(ticket.verb_basis ?? "");
	let basisKind = "UNRECORDED";
	if (basis.startsWith("client:")) {
		basisKind = "client-training";
	} else if (basis.startsWith("lexicon:")) {
		basisKind = "verb-library";
	} else if (basis && basis !== "unattested") {
		basisKind = "other";
	}
	const expectedBasis = skill
		? (() => {
			const count = wishTrained.filter((candidate) => candidate.skill === skill
				&& candidate.verb === ticket.verb).length;
			return count > 0 ? `client:${count}` : "";
		})()
		: "";
	const first = packages[0] ?? null;
	return {
		training_file: label(trainingPath),
		training_line: row?._line ?? 0,
		utterance: row?.utterance ?? frame?.utterance ?? "",
		frame_id: frame?.frame_id ?? "",
		frame_wish_id: frame?.wish_id ?? "",
		frame_verb: frame?.verb ?? "",
		frame_utterance: frame?.utterance ?? "",
		ticket_file: label(workPath),
		ticket_id: ticket.ticket_id ?? "",
		ticket_purpose: ticket.purpose ?? "",
		ticket_wish_id: wishId,
		ticket_state: ticket.state ?? "",
		ticket_verb: ticket.verb ?? "",
		ticket_basis: basis,
		basis_kind: basisKind,
		expected_client_basis: expectedBasis,
		basis_matches_live_training: Boolean(expectedBasis) && basis === expectedBasis,
		decision_ids: decisions,
		decision_count: decisions.length,
		decision_package_count: packages.length,
		decision_id: first?.message_id ?? "",
		decision_ticket: first?.ticket ?? "",
		decision_intention: first?.intention ?? "",
		decision_cell: first?.cell ?? null,
		decision_source: "ticket.evidence",
		decision_skill: first?.skill ?? "",
		decision_verb: first?.verb ?? "",
		decision_basis: first?.verb_basis ?? "",
		decision_authorised: first ? first.verb === ticket.verb : null,
		plan_now: planNow ?? "",
		plan_now_why: planWhy ?? "",
		plan_changed: Boolean(planNow && skill && planNow !== skill),
		legacy: Boolean(legacy),
		resolved_skill: skill ?? "",
		action: skill ? verbs.phrase(skill) : "",
		action_verb: skill ? verbs.verbFor(skill) : "",
		library_count: verbs.count(ticket.verb),
		identity_match: Boolean(wishId) && frame?.wish_id === wishId && row?.wish_id === wishId,
		window: {
			opened: ticket.opened_tick ?? 0,
			closes: ticket.closes_tick ?? 0,
			cells: `${ticket.used_cells ?? 0}/${ticket.declared_cells ?? 0}`,
		},
		completion: completion.state,
		completion_reason: completion.reason,
	};
}

/** Resolve a ticket's spent intention ids to the decision packages that name that same ticket. */
async function scanWishDecisions(files, ticketId, intentions) {
	const found = new Map();
	for (const file of files) {
		if (!fs.existsSync(file)) {
			continue;
		}
		const input = fs.createReadStream(file, { encoding: "utf8" });
		const lines = readline.createInterface({ input, crlfDelay: Infinity });
		for await (const line of lines) {
			if (!line.includes("civilian.decision/1")) {
				continue;
			}
			let row;
			try {
				row = JSON.parse(line);
			} catch {
				continue;
			}
			const detail = row.detail;
			const pkg = detail?.payload ?? detail;
			if (!pkg || pkg.format !== "civilian.decision/1") {
				continue;
			}
			const intention = String(pkg.intention ?? "");
			const ticket = String(pkg.ticket ?? "");
			// Both halves must name this ticket. A decision made with no ticket carries its
			// intention in the ticket slot, and an intention id is not unique across agents.
			if (ticket !== ticketId || !intentions.has(intention)) {
				continue;
			}
			found.set(intention, {
				message_id: String(detail.message_id ?? ""),
				intention,
				ticket,
				cell: pkg.cell,
				skill: String(pkg.skill ?? ""),
				verb: String(pkg.verb ?? ""),
				verb_basis: String(pkg.verb_basis ?? ""),
				admitted: Boolean(pkg.admitted),
				ledger_seq: row.seq ?? 0,
			});
		}
	}
	return found;
}

async function prove(store, ledgerPath, source) {
	const trainingPath = path.join(store, "training.jsonl");
	const framesPath = path.join(store, "frames.jsonl");
	const workPath = path.join(store, "work.json");
	const motorDir = path.join(store, "motor");
	const failures = [];
	for (const required of [trainingPath, framesPath, workPath, ledgerPath]) {
		if (!fs.existsSync(required)) {
			failures.push(`missing live store: ${label(required)}`);
		}
	}
	if (!fs.existsSync(motorDir)) {
		failures.push(`missing live store: ${label(motorDir)}`);
	}
	if (failures.length) {
		return {
			status: "LIVE_UNAVAILABLE",
			source,
			missing: failures.map((failure) => failure.replace("missing live store: ", "")),
			failures,
			counts: null,
			trace: { client: null, chat: null, wish: null },
		};
	}

	const training = readJsonl(trainingPath);
	const frames = readJsonl(framesPath);
	const work = readJson(workPath, {});
	const results = clientSources(motorDir);
	const acceptedClients = training.filter((row) => row.source === "client" && row.accepted);
	// A target row is the body's own successful gather evidence: it teaches both the noun's
	// block/item pair and the skill's verb. It is not a second client result row, but it is
	// legitimate training for the wish's verb/library check.
	const acceptedTargets = training.filter((row) => row.source === "target" && row.accepted
		&& row.verb && row.skill);
	const wishTrained = [...acceptedClients, ...acceptedTargets];
	const byDecision = new Map();
	for (const row of acceptedClients) {
		if (row.decision) {
			byDecision.set(row.decision, row);
		}
	}
	const ledgerFiles = ledgerHistory(ledgerPath);
	const ledger = await scanLedger(ledgerFiles, new Set(byDecision.keys()));
	if (!ledger.coverage) {
		failures.push(`no civilian.axis-cells/1 coverage package in ${label(ledgerPath)}`);
	}

	const candidates = [];
	for (const item of ledger.found) {
		if (!ledger.coverage) {
			continue;
		}
		const reading = readDecision(item.envelope, ledger.coverage);
		const row = byDecision.get(reading.decision);
		if (!row || !reading.stands) {
			continue;
		}
		if (reading.skill !== row.skill || reading.verb !== row.verb) {
			failures.push(`package ${reading.decision} disagrees with training row ${row.skill}:${row.verb}`);
			continue;
		}
		const result = results.get(row.command);
		if (!result || result.status !== "SUCCESS") {
			continue;
		}
		const facts = result.facts ?? {};
		if ((facts.decision ?? "") !== reading.decision || (facts.skill ?? "") !== row.skill
			|| (facts.verb ?? "") !== row.verb) {
			continue;
		}
		candidates.push({ item, reading, row, result, trainingPath });
	}
	candidates.sort((a, b) => {
		const harvest = (a.row.skill === "harvest_tree" ? -1 : 0)
			- (b.row.skill === "harvest_tree" ? -1 : 0);
		if (harvest) {
			return harvest;
		}
		const exact = (a.reading.verb_basis === a.row.verb_basis ? -1 : 0)
			- (b.reading.verb_basis === b.row.verb_basis ? -1 : 0);
		return exact;
	});
	const clientTrace = candidates[0];
	if (!clientTrace) {
		failures.push("no accepted client row traced to a standing client-basis package and Node result");
	}
	if (clientTrace) {
		const { row } = clientTrace;
		if (!verbs.isVerb(row.verb)) {
			failures.push(`client verb is not in the dynamic library: ${row.verb}`);
		}
		const expected = verbs.verbFor(row.skill);
		if (expected && expected !== row.verb) {
			failures.push(`client mapping ${row.skill}=${row.verb} disagrees with library ${expected}`);
		}
	}

	const chatRows = training.filter((row) => row.source === "chat" && row.accepted
		&& row.verb && verbs.isVerb(row.verb)
		&& frames.some((frame) => frame.frame_id === row.frame_id));
	chatRows.sort((a, b) => (b.verb === "wander" ? 1 : 0) - (a.verb === "wander" ? 1 : 0));
	const chatRow = chatRows[0];
	const chatFrame = chatRow ? frames.find((frame) => frame.frame_id === chatRow.frame_id) : null;
	if (!chatRow || !chatFrame) {
		failures.push("no accepted chat frame traced from training to frames.jsonl");
	} else {
		if (!verbs.isVerb(chatRow.verb)) {
			failures.push(`chat verb is not in the dynamic library: ${chatRow.verb}`);
		}
		const missing = verbs.unattestedWords(chatFrame.utterance);
		if (missing.length) {
			failures.push(`chat contains invented words: ${missing.join(", ")}`);
		}
	}

	// One ticket, then only the rows keyed by that ticket's own wish id. Never the newest frame:
	// another wish's frame is not this wish's evidence, however recently it was said.
	const tickets = Array.isArray(work.tickets) ? work.tickets : [];
	const plans = Array.isArray(work.plans) ? work.plans : [];
	const wishTickets = tickets.filter((ticket) => String(ticket.purpose ?? "").startsWith("wish:"));
	// A wish ticket with no spent decision is a request that never became work. It is not a
	// witness for the verb, and it must not make the report demand evidence it never had.
	const spentWishTickets = wishTickets.filter((ticket) => Number(ticket.used_cells ?? 0) > 0
		&& Array.isArray(ticket.evidence) && ticket.evidence.length > 0);
	const linked = spentWishTickets
		.map((ticket) => ({ ticket, wishId: wishIdOf(ticket) }))
		.filter((entry) => entry.wishId)
		.map((entry) => ({
			...entry,
			frames: frames.filter((frame) => frame.wish_id === entry.wishId),
			rows: training.filter((row) => row.source === "wish" && row.wish_id === entry.wishId),
		}))
		.filter((entry) => entry.frames.length && entry.rows.length)
		.sort((a, b) => Number(b.ticket.opened_tick ?? 0) - Number(a.ticket.opened_tick ?? 0));
	if (!wishTickets.length) {
		failures.push("no wish ticket in work.json");
	}
	if (wishTickets.length && !wishTickets.some((ticket) => wishIdOf(ticket))) {
		failures.push("no wish ticket carries a wish identity in its purpose");
	}
	if (wishTickets.length && !spentWishTickets.length) {
		failures.push("no wish ticket records a spent decision");
	}
	const traced = linked[0];
	// The committed fixture predates wish ids on frames. It is a drift reference recorded before
	// this key existed, so it keeps its old row selection for the snapshot only; live never takes
	// this path, and the fixture can never make a live cell green.
	const legacy = source === "snapshot" && !traced ? legacyWish(tickets, frames, training) : null;
	if (wishTickets.length && !traced && !legacy) {
		failures.push("no wish ticket has a frame and training row keyed by the same wish id");
	}
	const wishTicket = traced?.ticket ?? legacy?.ticket ?? null;
	const wishId = traced?.wishId ?? legacy?.wishId ?? "";
	const wishFrame = traced?.frames?.[0] ?? legacy?.frame ?? null;
	const wishRow = traced?.rows?.[0] ?? legacy?.row ?? null;
	if (traced && wishId && traced.frames.length !== 1) {
		failures.push(`wish ${wishId} has ${traced.frames.length} frames; one traced wish needs exactly one`);
	}
	if (traced && wishId && traced.rows.length !== 1) {
		failures.push(`wish ${wishId} has ${traced.rows.length} training rows; one traced wish needs exactly one`);
	}
	if (wishTicket && !wishFrame) {
		failures.push(`wish ticket ${wishTicket.ticket_id} has no frame of its own`);
	}
	if (wishTicket && !wishRow) {
		failures.push(`wish ticket ${wishTicket.ticket_id} has no training row of its own`);
	}
	if (wishRow && wishFrame && wishRow.frame_id !== wishFrame.frame_id) {
		failures.push(`wish ${wishId} training row names frame ${wishRow.frame_id}, not ${wishFrame.frame_id}`);
	}
	const wishPlan = wishTicket
		? plans.find((plan) => String(plan.commitment_id ?? "") === String(wishTicket.commitment_id ?? ""))
		: null;
	const wishStep = Number(wishPlan?.current ?? 0);
	const wishPlanNow = wishPlan && Array.isArray(wishPlan.steps)
		? String(wishPlan.steps[wishStep] ?? "") : "";
	const wishPlanWhy = String(wishPlan?.replaced_why ?? "");
	// The ticket authorises an action by the verb it was opened with. Its plan may later replan to a
	// method step (here `wander`), but that does not rewrite the ticket: the action comes from the
	// ticket's own verb and the client-trained library, never from the mutable current plan.
	const wishSkills = wishTicket
		? [...new Set(wishTrained
			.filter((row) => row.verb === wishTicket.verb)
			.map((row) => row.skill))]
		: [];
	const wishSkill = wishSkills.length === 1 ? wishSkills[0] : "";
	if (wishTicket && wishSkills.length !== 1) {
		failures.push(`wish ticket verb ${wishTicket.verb} maps to ${wishSkills.length} client-trained skills (${wishSkills.join(",") || "none"}); one is required`);
	}
	const expected = wishSkill
		? (() => {
			const count = wishTrained.filter((row) => row.skill === wishSkill
				&& row.verb === wishTicket?.verb).length;
			return count > 0 ? `client:${count}` : "";
		})()
		: "";
	if (wishTicket) {
		const basis = String(wishTicket.verb_basis ?? "");
		if (!basis.trim()) {
			failures.push(`wish ticket ${wishTicket.ticket_id} has no recorded verb_basis`);
		}
		if (!verbs.isVerb(wishTicket.verb)) {
			failures.push(`wish ticket verb is not in the dynamic library: ${wishTicket.verb}`);
		}
		if (wishSkill && verbs.verbFor(wishSkill) !== wishTicket.verb) {
			failures.push(`wish ticket verb ${wishTicket.verb} is not the library verb for its own plan step ${wishSkill} (${verbs.verbFor(wishSkill)})`);
		}
		if (source === "live" && !basis.startsWith("client:")) {
			failures.push(`wish ticket ${wishTicket.ticket_id} basis is not client-trained: ${basis || "missing"}`);
		}
		if (source === "live" && expected && basis !== expected) {
			failures.push(`wish ticket basis ${basis} does not match live training ${expected}`);
		}
	}
	const decisions = wishTicket && Array.isArray(wishTicket.evidence)
		? wishTicket.evidence.map(String).filter(Boolean) : [];
	if (wishTicket && decisions.length !== Number(wishTicket.used_cells ?? 0)) {
		failures.push(`wish ticket ${wishTicket.ticket_id} records ${wishTicket.used_cells ?? 0} spent cells but ${decisions.length} decision ids`);
	}
	if (wishTicket && String(wishTicket.state ?? "") === "HELD" && !decisions.length) {
		failures.push(`wish ticket ${wishTicket.ticket_id} is HELD with no decision evidence`);
	}
	const decisionRows = wishTicket
		? await scanWishDecisions(ledgerFiles, wishTicket.ticket_id, new Set(decisions))
		: new Map();
	const decisionPackages = decisions.map((id) => decisionRows.get(id)).filter(Boolean);
	if (wishTicket && decisions.length && decisionPackages.length !== decisions.length) {
		failures.push(`wish ticket ${wishTicket.ticket_id} has ${decisions.length} spent decisions but ${decisionPackages.length} decision packages`);
	}
	for (const pkg of decisionPackages) {
		if (pkg.ticket !== wishTicket.ticket_id) {
			failures.push(`wish decision ${pkg.message_id} names ticket ${pkg.ticket}, not ${wishTicket.ticket_id}`);
		}
		if (!verbs.isVerb(pkg.verb)) {
			failures.push(`wish decision ${pkg.message_id} verb is not in the dynamic library: ${pkg.verb}`);
		}
	}
	const completion = wishCompletion(wishTicket, decisions, decisionPackages, wishPlanNow,
		wishPlanWhy);

	const trace = {
		client: traceClient(clientTrace),
		chat: traceChat(chatRow, chatFrame, trainingPath, framesPath),
		wish: traceWish(wishTicket, wishId, wishFrame, wishRow, wishSkill, decisions,
			decisionPackages, completion, trainingPath, workPath, wishTrained,
			wishPlanNow, wishPlanWhy, Boolean(legacy)),
	};
	return {
		status: failures.length ? "FAIL" : "PASS",
		source,
		counts: countsOf(training, frames, acceptedClients, ledger),
		trace,
		failures,
	};
}

function driftReport(live, fixture) {
	if (live.status !== "PASS") {
		return { status: "NOT_COMPARED", detail: `live proof is ${live.status}` };
	}
	if (!fixture || fixture.status !== "PASS") {
		return {
			status: "FIXTURE_UNAVAILABLE",
			detail: fixture ? `fixture proof is ${fixture.status}` : "no fixture proof",
		};
	}
	const countChanges = [];
	for (const key of ["training_rows", "client_rows", "frames", "verbs", "packages_found"]) {
		const before = fixture.counts?.[key];
		const after = live.counts?.[key];
		if (before !== after) {
			countChanges.push(`${key}=${before}->${after}`);
		}
	}
	for (const key of ["sources", "clients", "skills_taught"]) {
		const before = JSON.stringify(fixture.counts?.[key] ?? []);
		const after = JSON.stringify(live.counts?.[key] ?? []);
		if (before !== after) {
			countChanges.push(`${key}=${before}->${after}`);
		}
	}
	const same = (key, field) => {
		const a = live.trace?.[key]?.[field] ?? "";
		const b = fixture.trace?.[key]?.[field] ?? "";
		return { same: a === b, live: a, fixture: b };
	};
	const sameNested = (key, outer, field) => {
		const a = live.trace?.[key]?.[outer]?.[field] ?? "";
		const b = fixture.trace?.[key]?.[outer]?.[field] ?? "";
		return { same: a === b, live: a, fixture: b };
	};
	const trace = {
		client: {
			decision: sameNested("client", "training", "decision"),
			command: sameNested("client", "training", "command"),
			row_still_exists: Boolean(live.trace?.client?.training?.line),
		},
		chat: {
			frame_id: same("chat", "frame_id"),
			verb: same("chat", "verb"),
			row_still_exists: Boolean(live.trace?.chat?.line),
		},
		wish: {
			ticket_id: same("wish", "ticket_id"),
			verb: same("wish", "ticket_verb"),
			row_still_exists: Boolean(live.trace?.wish?.training_line),
		},
	};
	const traceChanged = Object.values(trace).some((entry) =>
		Object.values(entry).some((value) => value && typeof value === "object" && value.same === false));
	return {
		status: countChanges.length || traceChanged ? "DRIFT" : "MATCH",
		counts: countChanges,
		trace,
	};
}

async function fixtureProof() {
	if (!fs.existsSync(compareRoot)) {
		return { status: "FIXTURE_UNAVAILABLE", detail: label(compareRoot) };
	}
	return prove(path.join(compareRoot, "world"), path.join(compareRoot, "ledger.jsonl"), "snapshot");
}

async function main() {
	const sourceChecks = [
		sourceCheck("client result path", "src/main/java/dev/ensouled/body/FileMotor.java",
			["TrainingLedger.clientResult"]),
		sourceCheck("training builder", "src/main/java/dev/ensouled/core/TrainingLedger.java",
			["clientResult", "skillVerbs", "liveVerb", "spokenVerb", "VerbLibrary.corpus().basis"]),
		sourceCheck("frame ingestion", "src/main/java/dev/ensouled/core/FrameLedger.java",
			["TrainingLedger.frame"]),
		sourceCheck("frame parser", "src/main/java/dev/ensouled/core/FrameParser.java",
			["ProseLogic", "Lexicon.corpus"]),
		sourceCheck("decision package", "src/main/java/dev/ensouled/axis/DecisionPackage.java",
			["TrainingLedger.phrase", "TrainingLedger.spokenVerb"]),
		sourceCheck("wish ticket", "src/main/java/dev/ensouled/work/WorkLedger.java",
			["TrainingLedger.spokenVerb", "TrainingLedger.basis"]),
		sourceCheck("wish identity", "src/main/java/dev/ensouled/core/FrameLedger.java",
			["recordWish", "wish_id"]),
		sourceCheck("speech gate", "tools/residents/src/main.mjs", ["verbs.unattestedWords"]),
		sourceCheck("dynamic library", "tools/residents/src/verbs.mjs",
			["prose_verbs.tsv", "unattestedWords"]),
	];

	if (fixtureOnly) {
		const snapshot = await prove(path.join(fixtureOnly, "world"),
			path.join(fixtureOnly, "ledger.jsonl"), "snapshot");
		const payload = {
			status: snapshot.status === "PASS" ? "SNAPSHOT" : snapshot.status,
			source: "snapshot",
			fixture: label(fixtureOnly),
			counts: snapshot.counts,
			trace: snapshot.trace,
			checks: sourceChecks,
			failures: snapshot.failures,
		};
		print(payload);
		return;
	}

	const live = await prove(liveRoot, liveLedger, "live");
	const fixture = await fixtureProof();
	const allChecks = sourceChecks;
	if (allChecks.some((check) => check.status !== "PASS")) {
		live.failures = [...(live.failures ?? []),
			...allChecks.filter((check) => check.status !== "PASS")
				.map((check) => `${check.name}: ${check.detail}`)];
		if (live.status === "PASS") {
			live.status = "FAIL";
		}
	}
	const payload = {
		status: live.status,
		source: "live",
		live: {
			status: live.status,
			missing: live.missing ?? [],
			failures: live.failures ?? [],
		},
		fixture: {
			path: label(compareRoot),
			status: fixture.status,
			counts: fixture.counts ?? null,
			trace: fixture.trace ?? null,
			failures: fixture.failures ?? [],
		},
		drift: driftReport(live, fixture),
		counts: live.counts,
		trace: live.trace,
		checks: allChecks,
		failures: live.failures ?? [],
	};
	print(payload);
}

function print(payload) {
	if (asJson) {
		process.stdout.write(`${JSON.stringify(payload, null, 2)}\n`);
	} else {
		console.log(`ingest proof: ${payload.status} (${payload.source})`);
		if (payload.counts) {
			console.log(`counts: ${payload.counts.training_rows} training rows, `
				+ `${payload.counts.client_rows} accepted client rows, ${payload.counts.frames} frames, `
				+ `${payload.counts.verbs} dynamic verbs`);
		}
		if (payload.trace?.client) {
			console.log(`client: ${payload.trace.client.training.client} `
				+ `${payload.trace.client.training.command} -> ${payload.trace.client.training.decision} `
				+ `${payload.trace.client.package.skill}:${payload.trace.client.package.verb} `
				+ `(${payload.trace.client.package.verb_basis})`);
		}
		if (payload.trace?.chat) {
			console.log(`chat: ${payload.trace.chat.frame_id} "${payload.trace.chat.utterance}" `
				+ `-> ${payload.trace.chat.verb}`);
		}
		if (payload.trace?.wish) {
			console.log(`wish: ${payload.trace.wish.ticket_id} wish=${payload.trace.wish.ticket_wish_id} -> `
				+ `${payload.trace.wish.resolved_skill}:${payload.trace.wish.ticket_verb} `
				+ `(basis=${payload.trace.wish.ticket_basis}, kind=${payload.trace.wish.basis_kind}) `
				+ `decision=${payload.trace.wish.decision_id || "none"} `
				+ `completion=${payload.trace.wish.completion}`);
		}
		if (payload.drift) {
			console.log(`drift: ${payload.drift.status}${payload.drift.counts?.length
				? ` ${payload.drift.counts.join("; ")}` : ""}`);
		}
		for (const check of payload.checks ?? []) {
			console.log(`check ${check.status} ${check.name}: ${check.file}`);
		}
		for (const failure of payload.failures ?? []) {
			console.error(`proof: FAIL ${failure}`);
		}
	}
	process.exit(payload.status === "PASS" || payload.status === "SNAPSHOT" ? 0 : 1);
}

await main();
