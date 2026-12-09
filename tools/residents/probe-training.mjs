// Probe: does client evidence actually become the training set the agents use?
//
// Reads the world's own append-only files, not a fixture:
//   - run/world/ensouled/training.jsonl   what the server ingested from clients and utterances
//   - run/world/ensouled/frames.jsonl     the chat/wish/speech frames
//   - run/world/ensouled/motor/*.results.jsonl  what each Node body observed
//   - run/stream/ledger.jsonl             the AXIS packages those frames named
//
// It then holds the live package reader to three planted cases: a frame with no decision, a frame
// whose verb disagrees with its package, and a package the body never read. Exits non-zero when an
// accepted training row does not map back to a standing package and the dynamic verb library.
//
//   node tools/residents/probe-training.mjs [--bytes N] [--ledger PATH]   (full ledger by default)
import fs from "node:fs";
import path from "node:path";
import { frameReading, readDecision } from "./src/axis.mjs";
import { verbs, PROJECT_ROOT } from "./src/verbs.mjs";

const args = Object.fromEntries(
	process.argv.slice(2).reduce((pairs, arg, index, argv) => {
		if (arg.startsWith("--")) {
			const value = argv[index + 1] && !argv[index + 1].startsWith("--") ? argv[index + 1] : "true";
			pairs.push([arg.slice(2), value]);
		}
		return pairs;
	}, []),
);
// The live ledger grows past the historical 16 MB window. Read the current world's full ledger
// by default so every accepted client row is checked against its exact package, while still
// allowing a bounded tail explicitly for a quick inspection.
const bytes = args.bytes ? Number(args.bytes) : null;
const world = path.join(PROJECT_ROOT, "run/world/ensouled");
const trainingPath = path.join(world, "training.jsonl");
const framesPath = path.join(world, "frames.jsonl");
const motorDir = path.join(world, "motor");
const ledger = args.ledger ? path.resolve(PROJECT_ROOT, args.ledger)
	: path.join(PROJECT_ROOT, "run/stream/ledger.jsonl");

function readJsonl(file) {
	const rows = [];
	if (!fs.existsSync(file)) {
		return rows;
	}
	for (const line of fs.readFileSync(file, "utf8").split(/\r?\n/)) {
		if (!line.trim()) {
			continue;
		}
		try {
			rows.push(JSON.parse(line));
		} catch {
			// A partial trailing row is not evidence yet.
		}
	}
	return rows;
}

function tailJsonl(file, limit) {
	if (!fs.existsSync(file)) {
		return [];
	}
	const size = fs.statSync(file).size;
	const start = Math.max(0, size - limit);
	const buffer = Buffer.alloc(size - start);
	const fd = fs.openSync(file, "r");
	try {
		fs.readSync(fd, buffer, 0, buffer.length, start);
	} finally {
		fs.closeSync(fd);
	}
	const rows = [];
	for (const line of buffer.toString("utf8").split(/\r?\n/)) {
		if (!line.trim()) {
			continue;
		}
		try {
			rows.push(JSON.parse(line));
		} catch {
			// The first line may be a partial tail.
		}
	}
	return rows;
}

const pointOf = (value) => value && typeof value === "object"
	&& ["x", "y", "z"].every((axis) => Number.isFinite(Number(value[axis])))
	? { x: Number(value.x), y: Number(value.y), z: Number(value.z) } : null;
const samePoint = (left, right) => Boolean(left && right)
	&& ["x", "y", "z"].every((axis) => left[axis] === right[axis]);

/** Resolve a historical duplicate id by the frame's full typed identity, never by recency. */
function resolvePackage(entry, row, { allowLegacy = false } = {}) {
	const candidates = Array.isArray(entry) ? entry : entry ? [entry] : [];
	if (!candidates.length) {
		return null;
	}
	const target = pointOf(row?.target ?? row?.axis?.target);
	const block = String(row?.target_block ?? row?.axis?.target_block ?? "");
	const skill = String(row?.skill ?? row?.facts?.skill ?? "");
	const verb = String(row?.verb ?? row?.facts?.verb ?? "");
	const matches = candidates.filter((pkg) => {
		if (skill && pkg.skill !== skill) {
			return false;
		}
		if (verb && pkg.verb !== verb) {
			return false;
		}
		if (target && (!pkg.target || !samePoint(target, pkg.target))) {
			return false;
		}
		if (block && pkg.target_block !== block) {
			return false;
		}
		return true;
	});
	if (matches.length) {
		return matches[0];
	}
	if (allowLegacy) {
		const byLabel = candidates.filter((pkg) => (!skill || pkg.skill === skill)
			&& (!verb || pkg.verb === verb));
		if (byLabel.length) {
			return byLabel[byLabel.length - 1];
		}
		return candidates[candidates.length - 1] ?? null;
	}
	return null;
}

const failures = [];
const training = readJsonl(trainingPath);
const frames = readJsonl(framesPath);
const results = fs.existsSync(motorDir)
	? fs.readdirSync(motorDir)
		.filter((name) => name.endsWith(".results.jsonl"))
		.flatMap((name) => readJsonl(path.join(motorDir, name)).map((row) => ({ ...row, body: name.replace(/\.results\.jsonl$/, "") })))
	: [];

// The package map: every decision the server actually wrote in the ledger, read with the
// same validator the body uses. A 200 MB ledger is read whole by default: a bounded tail can
// silently turn a stale package into an "unread decision" failure.
let coverage = null;
const packages = new Map();
const allPackages = [];
const ledgerRows = bytes ? tailJsonl(ledger, bytes) : readJsonl(ledger);
for (const row of ledgerRows) {
	if (!row || row.schema !== "secure-shell.ledger/1") {
		continue;
	}
	const detail = row.detail;
	if (!detail) {
		continue;
	}
	if (row.detail?.payload?.format === "civilian.axis-cells/1" || row.detail?.format === "civilian.axis-cells/1") {
		const pkg = row.detail?.payload?.coverage ? row.detail.payload : row.detail;
		if (Array.isArray(pkg.coverage)) {
			const table = new Map();
			for (const entry of pkg.coverage) {
				if (entry && typeof entry.axis === "string" && Array.isArray(entry.values)) {
					table.set(entry.axis, new Set(entry.values.map(String)));
				}
			}
			if (table.has("establishment")) {
				coverage = table;
			}
		}
	}
	if (row.detail?.payload?.format !== "civilian.decision/1") {
		continue;
	}
	const reading = readDecision(row.detail, coverage);
	const list = packages.get(reading.decision) ?? [];
	list.push(reading);
	packages.set(reading.decision, list);
	allPackages.push(reading);
}
if (!coverage) {
	failures.push("no civilian.axis-cells/1 coverage package in the ledger tail");
}

const sources = new Map();
const clients = new Map();
const skills = new Map();
const clientRows = training.filter((row) => row.source === "client");
const frameRows = training.filter((row) => row.source !== "client");
for (const row of training) {
	sources.set(row.source, (sources.get(row.source) ?? 0) + 1);
	if (row.client) {
		clients.set(row.client, (clients.get(row.client) ?? 0) + 1);
	}
}

let exactTargets = 0;
let targetlessAccepted = 0;
for (const row of clientRows) {
	if (!row.accepted) {
		continue;
	}
	const pkg = resolvePackage(packages.get(row.decision), row);
	if (!pkg) {
		failures.push(`client ${row.client} accepted ${row.skill} against unread decision ${row.decision}`);
		continue;
	}
	if (pkg.skill !== row.skill) {
		failures.push(`client ${row.client} skill ${row.skill} disagrees with package ${pkg.skill}`);
	}
	if (pkg.verb !== row.verb) {
		failures.push(`client ${row.client} verb ${row.verb} disagrees with package ${pkg.verb}`);
	}
	const target = pointOf(row.target ?? row.axis?.target);
	const targetBlock = String(row.target_block ?? row.axis?.target_block ?? "");
	if (target) {
		exactTargets++;
		if (!pkg.target) {
			failures.push(`client ${row.client} target ${JSON.stringify(target)} names a package with no target ${pkg.decision}`);
		} else if (!samePoint(target, pkg.target)) {
			failures.push(`client ${row.client} target ${JSON.stringify(target)} disagrees with package ${JSON.stringify(pkg.target)}`);
		}
	} else if (pkg.target && Number(row.target_contract ?? 0) === 1) {
		failures.push(`client ${row.client} accepted ${row.skill} under target-bearing package ${pkg.decision} without a target`);
	} else if (pkg.target) {
		targetlessAccepted++;
	}
	if (Number(row.target_contract ?? 0) === 1 && pkg.target_block && !targetBlock) {
		failures.push(`client ${row.client} accepted ${row.skill} under package ${pkg.decision} without its target block`);
	} else if (targetBlock && !pkg.target_block) {
		failures.push(`client ${row.client} target block ${targetBlock} names a package with no target block ${pkg.decision}`);
	} else if (targetBlock && targetBlock !== pkg.target_block) {
		failures.push(`client ${row.client} target block ${targetBlock} disagrees with package ${pkg.target_block}`);
	}
	if (!verbs.isVerb(row.verb)) {
		failures.push(`client ${row.client} taught unattested verb ${row.verb}`);
	}
	const bySkill = skills.get(row.skill) ?? new Map();
	bySkill.set(row.verb, (bySkill.get(row.verb) ?? 0) + 1);
	skills.set(row.skill, bySkill);
}

// The client's result rows are the other side of the same mapping. New rows carry the exact
// decision in both `axis` and `facts`; old rows are counted as pre-contract evidence, not a pass.
let exactResults = 0;
let oldResults = 0;
for (const row of results) {
	const decision = row.axis?.decision ?? row.facts?.decision ?? "";
	if (!decision) {
		oldResults++;
		continue;
	}
	exactResults++;
	const pkg = resolvePackage(packages.get(decision), {
		skill: row.facts?.skill ?? row.axis?.skill ?? "",
		verb: row.facts?.verb ?? row.axis?.verb ?? "",
		target: row.facts?.target ?? row.axis?.target,
		target_block: row.facts?.target_block ?? row.axis?.target_block ?? "",
	}, { allowLegacy: true });
	if (!pkg) {
		// A result from before the package tail is not evidence about the current package map.
		// Accepted training rows are checked above; an unread result that is still in the live
		// accepted set is a real failure, not an old row.
		if (clientRows.some((accepted) => accepted.accepted && accepted.decision === decision)) {
			failures.push(`client result ${row.id} names unread decision ${decision}`);
		}
		continue;
	}
	const skill = row.facts?.skill ?? row.axis?.skill ?? "";
	const verb = row.facts?.verb ?? row.axis?.verb ?? "";
	if (skill !== pkg.skill) {
		failures.push(`client result ${row.id} skill ${skill} disagrees with ${pkg.skill}`);
	}
	if (verb !== pkg.verb) {
		failures.push(`client result ${row.id} verb ${verb} disagrees with ${pkg.verb}`);
	}
}

for (const source of ["chat", "wish"]) {
	if (![...frameRows].some((row) => row.source === source)) {
		failures.push(`no ${source} frame reached the training set`);
	}
}
if (!clientRows.length) {
	failures.push("no client result reached the training set");
}
if (!clients.size) {
	failures.push("no client is credited in the training set");
}
if (![...skills.keys()].some((skill) => skill !== "wander")) {
	failures.push("no non-wander client skill mapping reached the training set");
}

const known = allPackages.find((reading) => reading.stands && reading.target && reading.target_block)
	?? allPackages.find((reading) => reading.stands && reading.target)
	?? allPackages.find((reading) => reading.stands)
	?? [...packages.values()][0];
const plants = [];
if (known) {
	const exact = {
		decision: known.decision,
		skill: known.skill,
		verb: known.verb,
		verb_basis: known.verb_basis,
		token: known.token,
		target: known.target,
		target_block: known.target_block,
	};
	const matched = frameReading(exact, packages);
	plants.push(["exact package", matched.ok ? "matched" : matched.code, "matched"]);
	plants.push(["no decision", frameReading({ ...exact, decision: "" }, packages).code, "decision_missing"]);
	plants.push(["wrong verb", frameReading({ ...exact, verb: `${exact.verb}_invented` }, packages).code, "decision_mismatch"]);
	if (known.target) {
		plants.push(["wrong target", frameReading({ ...exact,
			target: { x: known.target.x + 1, y: known.target.y, z: known.target.z } }, packages).code,
			"decision_mismatch"]);
	}
	if (known.target_block) {
		plants.push(["wrong target block", frameReading({ ...exact,
			target_block: `${known.target_block}_invented` }, packages).code, "decision_mismatch"]);
	}
	plants.push(["unread package", frameReading({ ...exact, decision: "decision:not-read" }, packages).code, "decision_unread"]);
} else {
	failures.push("no standing decision package to hold the frame rule against");
}

const histogram = (map) => [...map.entries()].sort((a, b) => b[1] - a[1])
	.slice(0, 10).map(([key, count]) => `${key}=${count}`).join(" ");
const skillText = [...skills.entries()].map(([skill, counts]) =>
	`${skill}:${[...counts.entries()].map(([verb, count]) => `${verb}=${count}`).join(",")}`).join(" ");
for (const [name, actual, expected] of plants) {
	if (actual !== expected) {
		failures.push(`plant ${name}: expected ${expected}, got ${actual}`);
	}
}

console.log(`training ${trainingPath}: rows=${training.length} sources=${histogram(sources)}`);
console.log(`clients: ${histogram(clients)}`);
const actors = new Map();
for (const row of frameRows) {
	actors.set(row.actor, (actors.get(row.actor) ?? 0) + 1);
}
console.log(`utterance actors: ${histogram(actors)}`);
console.log(`client results: exact=${exactResults} pre-contract=${oldResults}`);
console.log(`client targets: exact=${exactTargets} targetless=${targetlessAccepted}`);
console.log(`frames: ${frames.length} (${[...new Set(frames.map((row) => row.source))].join(",")})`);
console.log(`skills taught by clients: ${skillText || "(none)"}`);
console.log(`dynamic verb library: ${verbs.size()} verbs, ${verbs.source}`);
console.log(`planted frame rules: ${plants.map(([name, actual]) => `${name}=${actual}`).join(" ")}`);

if (failures.length) {
	for (const failure of failures.slice(0, 20)) {
		console.error(`probe: FAIL ${failure}`);
	}
	console.error(`PROBE FAIL (${failures.length} failure(s))`);
	process.exit(1);
}
console.log("PROBE PASS");
