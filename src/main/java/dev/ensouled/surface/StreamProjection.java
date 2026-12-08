package dev.ensouled.surface;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.bson.Document;

import com.google.gson.JsonObject;

/**
 * The per-agent projection: every committed ledger row and every learning row, written to disk,
 * read back from disk, and compared field by field before it is served.
 *
 * <p>This used to be a MongoDB projection into a database of the mod's own (`ensouled_streams`).
 * That database was a private store beside the family's, it never existed on the machine the mod
 * actually runs on, and the stream refused to mount when it could not open it — the mod served
 * nothing while reporting a missing store. The durable stores are already files (the stream ledger
 * and the training log); the projection is a second, verified reading of those files, and it needs
 * no server to be true.
 *
 * <p>The store the mod writes *through* is the family's `secure_shell`, and a document reaches it
 * only by admission (`game-admit` with an Axis receipt). That path is not this class: the family's
 * validator requires `laya` and `von`/`classifier` decisions (`impl/game/admission.py:problems`),
 * and the mod runs neither instrument. Until that rule is settled, nothing here claims to be the
 * store; it is the local projection the mod can prove by itself, and the store gate names the
 * admitted-document count rather than inventing one.
 *
 * <p>The write rules are unchanged and are the reason this class exists at all: a write is not a
 * record until it has been read back from disk and compared, a verification row is kept for every
 * attempt, a row that reads back different is never served, and one agent's rows cannot appear in
 * another agent's tail.
 */
public final class StreamProjection implements AutoCloseable {
	/** The store this class keeps, named the way a reader can find it. */
	public static final String STORE = "run/stream/projection";

	private static final String EVENTS = "events.jsonl";
	private static final String TRAINING = "training.jsonl";
	private static final String VERIFICATIONS = "verifications.jsonl";
	private static final String STREAMS = "streams";

	private final Path dir;
	private final String project;
	/** The last document per id, loaded from disk at open and kept current by verified writes. */
	private final Map<String, Document> events = new LinkedHashMap<>();
	private final Map<String, Document> trainings = new LinkedHashMap<>();
	private final Map<String, Document> streams = new LinkedHashMap<>();

	private StreamProjection(Path dir, String project) {
		this.dir = dir;
		this.project = project;
	}

	/** Open (and create) the projection under the given root; the files are the authority. */
	public static StreamProjection open(Path root, String project) {
		Path dir = root.resolve(STORE);
		StreamProjection projection = new StreamProjection(dir, project);
		try {
			Files.createDirectories(dir.resolve(STREAMS));
			projection.load(dir.resolve(EVENTS), projection.events);
			projection.load(dir.resolve(TRAINING), projection.trainings);
			projection.loadStreams(dir.resolve(STREAMS));
		} catch (IOException unreadable) {
			throw new SurfaceRefusal("stream-store-unavailable", STORE,
					"the projection could not be read: " + unreadable.getMessage());
		}
		return projection;
	}

	private void load(Path file, Map<String, Document> into) throws IOException {
		if (!Files.exists(file)) {
			return;
		}
		for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
			if (line.isBlank()) {
				continue;
			}
			Document row;
			try {
				row = Document.parse(line);
			} catch (RuntimeException partial) {
				// A partial trailing row is not evidence yet; the next write rewrites the tail.
				continue;
			}
			Object id = row.get("_id");
			if (id != null) {
				into.put(String.valueOf(id), row);
			}
		}
	}

	private void loadStreams(Path streamsDir) throws IOException {
		if (!Files.exists(streamsDir)) {
			return;
		}
		try (var listing = Files.list(streamsDir)) {
			for (Path file : listing.filter(path -> path.getFileName().toString().endsWith(".json"))
					.toList()) {
				String text = Files.readString(file, StandardCharsets.UTF_8);
				Document row;
				try {
					row = Document.parse(text);
				} catch (RuntimeException partial) {
					continue;
				}
				Object id = row.get("_id");
				if (id != null) {
					streams.put(String.valueOf(id), row);
				}
			}
		}
	}

	/**
	 * One document per agent and surface; a second registration is an update, never a second
	 * stream. The file is replaced atomically and read back before the call returns.
	 */
	public void register(String agent, String surface, String digest) {
		String at = DateTimeFormatter.ISO_INSTANT.format(Instant.now());
		Document previous = streams.get(key(agent));
		Document row = new Document("_id", key(agent))
				.append("project", project)
				.append("agent", agent)
				.append("surface", surface)
				.append("digest", digest)
				.append("updated_at", at)
				.append("created_at", previous == null ? at : previous.get("created_at"));
		String fileName = sha256(key(agent)).substring(0, 24) + ".json";
		Path file = dir.resolve(STREAMS).resolve(fileName);
		try {
			Files.createDirectories(file.getParent());
			Path temporary = file.resolveSibling(fileName + ".tmp");
			Files.writeString(temporary, row.toJson(), StandardCharsets.UTF_8);
			Files.move(temporary, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING,
					java.nio.file.StandardCopyOption.ATOMIC_MOVE);
			Document back = Document.parse(Files.readString(file, StandardCharsets.UTF_8));
			if (!surface.equals(back.getString("surface")) || !digest.equals(back.getString("digest"))) {
				throw new SurfaceRefusal("stream-readback-mismatch", agent,
						"the stream registration did not read back as it was written");
			}
			streams.put(key(agent), back);
		} catch (IOException unwritable) {
			throw new SurfaceRefusal("stream-store-unwritable", STORE,
					"the registration could not be written: " + unwritable.getMessage());
		}
	}

	/**
	 * Project one committed ledger row and verify it by reading it back from disk.
	 *
	 * <p>Returns the mismatches; an empty list means the row on disk is the row that was written.
	 */
	public List<String> record(String agent, JsonObject entry) {
		int seq = entry.get("seq").getAsInt();
		String id = key(agent) + ":" + seq;
		Document document;
		try {
			document = Document.parse(entry.toString());
		} catch (RuntimeException malformed) {
			return List.of("row " + seq + " is not a document: " + malformed.getMessage());
		}
		document.put("_id", id);
		document.put("agent", agent);
		document.put("verified", false);
		List<String> mismatches = appendAndVerify(dir.resolve(EVENTS), id, document, events,
				List.of("agent", "seq", "kind", "outcome", "subject", "digest", "hash", "at"));
		appendVerification(new Document("agent", agent).append("seq", seq).append("id", id)
				.append("result", mismatches.isEmpty() ? "PASS" : "FAIL")
				.append("mismatches", mismatches)
				.append("at", DateTimeFormatter.ISO_INSTANT.format(Instant.now())));
		return mismatches;
	}

	/**
	 * Project one learning row and verify it by reading it back from disk. The row's stable id
	 * makes a restart or a replay idempotent: a second write of the same row is the same document.
	 */
	public List<String> recordTraining(String agent, JsonObject row) {
		if (agent == null || agent.isBlank() || row == null) {
			return List.of("training row has no agent or body");
		}
		String rowId = row.has("row_id") && row.get("row_id").isJsonPrimitive()
				? row.get("row_id").getAsString() : "";
		if (rowId.isBlank()) {
			rowId = "row:" + sha256(row.toString());
		}
		String id = key(agent) + ":training:" + rowId;
		Document document;
		try {
			document = Document.parse(row.toString());
		} catch (RuntimeException malformed) {
			return List.of("training row " + rowId + " is not a document: " + malformed.getMessage());
		}
		document.put("_id", id);
		document.put("agent", agent);
		document.put("row_id", rowId);
		document.put("verified", false);
		List<String> mismatches = appendAndVerify(dir.resolve(TRAINING), id, document, trainings,
				List.of("agent", "row_id", "source", "client", "noun",
						"block_id", "item_id", "skill", "accepted", "tick"));
		appendVerification(new Document("agent", agent).append("kind", "training")
				.append("row_id", rowId).append("id", id)
				.append("result", mismatches.isEmpty() ? "PASS" : "FAIL")
				.append("mismatches", mismatches)
				.append("at", DateTimeFormatter.ISO_INSTANT.format(Instant.now())));
		return mismatches;
	}

	/**
	 * Append the row, read it back from the bytes this call wrote, and compare every declared
	 * field. Only a row that reads back as written is stamped `verified` and served.
	 */
	private List<String> appendAndVerify(Path file, String id, Document document,
			Map<String, Document> current, List<String> fields) {
		long before;
		try {
			Files.createDirectories(file.getParent());
			before = Files.exists(file) ? Files.size(file) : 0L;
			append(file, document);
		} catch (IOException unwritable) {
			throw new UncheckedIOException(unwritable);
		}
		Document back = readBack(file, before, id);
		List<String> mismatches = new ArrayList<>();
		if (back == null) {
			mismatches.add("row " + id + " was written and does not read back");
		} else {
			for (String field : fields) {
				Object written = document.get(field);
				Object read = back.get(field);
				if (!Objects.equals(written, read)) {
					mismatches.add(field + ": wrote " + written + ", read " + read);
				}
			}
		}
		Document settled = new Document(document);
		settled.put("verified", mismatches.isEmpty());
		if (mismatches.isEmpty()) {
			try {
				append(file, settled);
			} catch (IOException unwritable) {
				throw new UncheckedIOException(unwritable);
			}
			current.put(id, settled);
		} else {
			current.put(id, settled);
		}
		return mismatches;
	}

	/** The last document with this id among the bytes appended by the call that just wrote it. */
	private Document readBack(Path file, long from, String id) {
		try (FileChannel channel = FileChannel.open(file, StandardOpenOption.READ)) {
			long size = channel.size();
			if (size <= from) {
				return null;
			}
			java.nio.ByteBuffer buffer = java.nio.ByteBuffer.allocate((int) (size - from));
			channel.position(from);
			while (buffer.hasRemaining() && channel.read(buffer) > 0) {
				// read the appended bytes only: the row this call wrote, not the history
			}
			String text = new String(buffer.array(), 0, buffer.position(), StandardCharsets.UTF_8);
			Document found = null;
			for (String line : text.split("\n")) {
				if (line.isBlank()) {
					continue;
				}
				try {
					Document row = Document.parse(line);
					if (id.equals(row.get("_id"))) {
						found = row;
					}
				} catch (RuntimeException partial) {
					// a line still being written is not a reading
				}
			}
			return found;
		} catch (IOException unreadable) {
			return null;
		}
	}

	/** The verification row is kept for every attempt, including a refusal: it is the evidence. */
	private void appendVerification(Document verification) {
		try {
			append(dir.resolve(VERIFICATIONS), verification);
		} catch (IOException unwritable) {
			throw new SurfaceRefusal("stream-store-unwritable", STORE,
					"the verification could not be written: " + unwritable.getMessage());
		}
	}

	private void append(Path file, Document row) throws IOException {
		Files.createDirectories(file.getParent());
		byte[] bytes = (row.toJson() + "\n").getBytes(StandardCharsets.UTF_8);
		try (FileChannel channel = FileChannel.open(file, StandardOpenOption.CREATE,
				StandardOpenOption.WRITE, StandardOpenOption.APPEND)) {
			channel.write(java.nio.ByteBuffer.wrap(bytes));
			channel.force(true);
		}
	}

	public long trainingCount(String agent) {
		return trainings.values().stream()
				.filter(row -> agent.equals(row.get("agent")) && Boolean.TRUE.equals(row.get("verified")))
				.count();
	}

	public boolean has(String agent) {
		return streams.containsKey(key(agent));
	}

	public long count(String agent) {
		return events.values().stream()
				.filter(row -> agent.equals(row.get("agent")) && Boolean.TRUE.equals(row.get("verified")))
				.count();
	}

	/** The agent's own verified tail, oldest of the last `limit` first. Another agent's rows cannot be here. */
	public List<Document> tail(String agent, int limit) {
		return tailOf(agent, limit, row -> true);
	}

	/**
	 * The tail the toast stack draws: a refusal or a mount change, not every control packet.
	 *
	 * <p>`test` rows used to be served here too, and a reader's client drew them as toasts whose
	 * title was the word "test" and whose body was the surface path — internal bookkeeping shown as
	 * news. A witness is the client's own claim about a payload it checked; it belongs in the ledger
	 * and in the client's log, not on the screen of whoever is watching the world.
	 */
	public List<Document> noticeTail(String agent, int limit) {
		return tailOf(agent, limit, row -> "rejected".equals(row.get("outcome"))
				|| "mount".equals(row.get("kind")));
	}

	private List<Document> tailOf(String agent, int limit, java.util.function.Predicate<Document> keep) {
		List<Document> rows = new ArrayList<>();
		for (Document row : events.values()) {
			if (agent.equals(row.get("agent")) && Boolean.TRUE.equals(row.get("verified"))
					&& keep.test(row)) {
				rows.add(row);
			}
		}
		rows.sort((left, right) -> Long.compare(number(right.get("seq")), number(left.get("seq"))));
		if (rows.size() > limit) {
			rows = new ArrayList<>(rows.subList(0, limit));
		}
		Collections.reverse(rows);
		return rows;
	}

	private static long number(Object value) {
		return value instanceof Number numeric ? numeric.longValue() : 0L;
	}

	private String key(String agent) {
		return project + ":" + agent;
	}

	/** The projection's own home, named for a reader; it holds no credential. */
	public String root() {
		return dir.toString().replace('\\', '/');
	}

	public String storeName() {
		return "files";
	}

	private static String sha256(String value) {
		try {
			return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
					.digest(value.getBytes(StandardCharsets.UTF_8)));
		} catch (NoSuchAlgorithmException impossible) {
			throw new IllegalStateException(impossible);
		}
	}

	@Override
	public void close() {
		// Nothing is held open: every write was fsynced and read back from the file itself.
	}
}
