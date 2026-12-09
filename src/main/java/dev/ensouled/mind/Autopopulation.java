package dev.ensouled.mind;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import dev.ensouled.EnsouledMod;
import dev.ensouled.core.Vec3i;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.WorldSavePath;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * The population side of a world: presets, named region/map-area groups, the last population
 * restored on load, and the automatic reconciliation loop. The JSON file is the durable record;
 * live bodies remain owned by {@link AgentManager}.
 *
 * <p>The v9 document defines strategic regions as larger groupings of map instances. It does not
 * define bot counts, so the numeric presets and bounds here are explicit project controls, not a
 * claim that v9 specified them.
 */
public final class Autopopulation {
	public static final String SCHEMA = "ensouled.autopopulation/1";
	public static final int MAX_GROUP_SIZE = 64;
	private static final int RECONCILE_INTERVAL_TICKS = 200;
	private static final int AUTOSAVE_INTERVAL_TICKS = 6000;
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private final Path file;
	private final MinecraftServer server;
	private final AgentManager manager;
	private final Map<String, Integer> presets = new LinkedHashMap<>();
	private final Map<String, Region> regions = new LinkedHashMap<>();
	private boolean automatic;
	private boolean unreadable;
	private String activePreset = "medium";
	private Last last = Last.empty();
	private long nextReconcileTick;
	private int ticksSinceSave;
	private boolean dirty;

	private Autopopulation(Path file, MinecraftServer server, AgentManager manager) {
		this.file = file;
		this.server = server;
		this.manager = manager;
		presets.put("small", 2);
		presets.put("medium", 6);
		presets.put("large", 12);
	}

	public static Autopopulation open(MinecraftServer server, AgentManager manager) {
		Path root = server.getSavePath(WorldSavePath.ROOT).resolve("ensouled");
		Path file = root.resolve("autopopulation.json");
		Autopopulation population = new Autopopulation(file, server, manager);
		population.load();
		if (population.unreadable) {
			EnsouledMod.LOG.error("[ensouled] autopopulation store {} is unreadable; automatic spawning is disabled",
					file);
		} else {
			EnsouledMod.LOG.info("[ensouled] autopopulation store {} (automatic={}, presets={}, regions={})",
					file, population.automatic, population.presets.size(), population.regions.size());
		}
		return population;
	}

	/** Begin the automatic loop after the world and the continuity store are ready. */
	public void start() {
		if (automatic && !unreadable) {
			nextReconcileTick = server.getTicks() + RECONCILE_INTERVAL_TICKS;
			EnsouledMod.LOG.info("[ensouled] autopopulation automatic restore armed for tick {}",
					nextReconcileTick);
		}
	}

	public void tick() {
		if (!automatic || unreadable) {
			return;
		}
		if (server.getTicks() < nextReconcileTick) {
			return;
		}
		nextReconcileTick = server.getTicks() + RECONCILE_INTERVAL_TICKS;
		Action action = reconcile();
		if (!action.ok()) {
			EnsouledMod.LOG.warn("[ensouled] autopopulation reconcile: {}", action.message());
		}
		if (dirty || ++ticksSinceSave >= AUTOSAVE_INTERVAL_TICKS) {
			save();
		}
	}

	public boolean automatic() {
		return automatic;
	}

	public boolean setAutomatic(boolean enabled) {
		if (unreadable) {
			return false;
		}
		automatic = enabled;
		nextReconcileTick = server.getTicks();
		dirty = true;
		return true;
	}

	public Map<String, Integer> presets() {
		return Map.copyOf(presets);
	}

	public boolean setPreset(String name, int count) {
		String key = key(name);
		if (key.isEmpty() || count < 1 || count > MAX_GROUP_SIZE) {
			return false;
		}
		presets.put(key, count);
		activePreset = key;
		dirty = true;
		return true;
	}

	/** Define a region's aggregate min/max. Areas are added beneath it. */
	public boolean setRegion(String name, int min, int max) {
		String key = key(name);
		if (key.isEmpty() || min < 0 || max < min || max > MAX_GROUP_SIZE) {
			return false;
		}
		Region old = regions.get(key);
		Map<String, Area> areas = old == null ? new LinkedHashMap<>() : new LinkedHashMap<>(old.areas());
		regions.put(key, new Region(key, min, max, areas));
		dirty = true;
		return true;
	}

	/**
	 * Define a map-area group inside a region. The command source is the anchor; the group's
	 * min/max are its own spawn bounds, and the region's min/max are the aggregate bounds.
	 */
	public boolean setArea(String regionName, String areaName, int min, int max,
			String dimension, Vec3i anchor) {
		String regionKey = key(regionName);
		String areaKey = key(areaName);
		Region region = regions.get(regionKey);
		if (region == null || areaKey.isEmpty() || min < 0 || max < min || max > MAX_GROUP_SIZE
				|| dimension == null || dimension.isBlank()) {
			return false;
		}
		Area old = region.areas().get(areaKey);
		int target = old == null ? min : Math.max(min, Math.min(old.target(), max));
		List<String> members = old == null ? List.of() : old.members();
		Area area = new Area(areaKey, min, max, target, dimension, anchor, members);
		regions.put(regionKey, region.withArea(area));
		dirty = true;
		return true;
	}

	/** A one-time population at the caller's position. It is not an automatic group. */
	public Action autospawn(ServerWorld world, Vec3i anchor, int count) {
		if (unreadable) {
			return new Action(false, "autopopulation store is unreadable; refusing to spawn");
		}
		if (world == null || count < 1) {
			return new Action(false, "autospawn needs a world and a positive count");
		}
		int requested = Math.min(count, MAX_GROUP_SIZE);
		List<String> members = new ArrayList<>();
		List<String> failures = new ArrayList<>();
		int spawned = spawnInto(world, anchor, members, requested, failures);
		last = new Last(spawned, world.getRegistryKey().getValue().toString(), anchor, "",
				List.copyOf(members));
		dirty = true;
		if (automatic) {
			save();
		}
		return result("autospawn", spawned, requested, anchor, failures);
	}

	/**
	 * Restore the last saved population, or apply a named preset at the caller's position. With
	 * named region/map-area groups present, this reconciles the groups instead.
	 */
	public Action autopopulate(ServerWorld sourceWorld, Vec3i sourceAnchor, String presetName) {
		if (unreadable) {
			return new Action(false, "autopopulation store is unreadable; refusing to populate");
		}
		if (presetName != null && !presetName.isBlank()) {
			Integer count = presets.get(key(presetName));
			if (count == null) {
				return new Action(false, "unknown preset " + presetName + "; known: " + presets.keySet());
			}
			activePreset = key(presetName);
			List<String> members = new ArrayList<>();
			List<String> failures = new ArrayList<>();
			int spawned = spawnInto(sourceWorld, sourceAnchor, members, count, failures);
			last = new Last(spawned, sourceWorld.getRegistryKey().getValue().toString(), sourceAnchor,
					activePreset, List.copyOf(members));
			dirty = true;
			save();
			return result("autopopulate " + activePreset, spawned, count, sourceAnchor, failures);
		}
		if (!regions.isEmpty()) {
			Action action = reconcile();
			if (action.ok()) {
				save();
			}
			return action;
		}
		int target = last.count() > 0 ? last.count() : presetCount(activePreset);
		ServerWorld world = sourceWorld;
		Vec3i anchor = sourceAnchor;
		if (!last.dimension().isBlank()) {
			ServerWorld savedWorld = worldFor(last.dimension());
			if (savedWorld == null) {
				return new Action(false, "saved population dimension is not loaded: " + last.dimension());
			}
			world = savedWorld;
			anchor = last.anchor();
		}
		return restore(world, anchor, target, activePreset, true);
	}

	/** Reconcile the saved default or every named group, bounded by each group and region. */
	public Action reconcile() {
		if (unreadable) {
			return new Action(false, "autopopulation store is unreadable; refusing to reconcile");
		}
		if (!regions.isEmpty()) {
			return reconcileAreas();
		}
		if (last.count() <= 0) {
			return new Action(true, "no saved autopopulation to restore");
		}
		ServerWorld world = worldFor(last.dimension());
		if (world == null) {
			return new Action(false, "saved population dimension is not loaded: " + last.dimension());
		}
		return restore(world, last.anchor(), Math.min(last.count(), MAX_GROUP_SIZE),
				last.preset().isBlank() ? activePreset : last.preset(), false);
	}

	private Action restore(ServerWorld world, Vec3i anchor, int target, String preset, boolean saveNow) {
		List<String> members = new ArrayList<>(last.members());
		List<String> failures = new ArrayList<>();
		int spawned = spawnInto(world, anchor, members, target, failures);
		last = new Last(target, world.getRegistryKey().getValue().toString(), anchor, preset,
				List.copyOf(members));
		dirty = true;
		if (saveNow) {
			save();
		}
		return result("autopopulate", spawned, target, anchor, failures);
	}

	private Action reconcileAreas() {
		int spawned = 0;
		List<String> failures = new ArrayList<>();
		for (String regionName : List.copyOf(regions.keySet())) {
			Region region = regions.get(regionName);
			for (String areaName : List.copyOf(region.areas().keySet())) {
				region = regions.get(regionName);
				Area area = region.areas().get(areaName);
				ServerWorld world = worldFor(area.dimension());
				if (world == null) {
					failures.add("area " + regionName + "/" + areaName + " dimension is not loaded: "
							+ area.dimension());
					continue;
				}
				List<String> members = new ArrayList<>(area.members());
				int target = desiredTarget(area);
				int restored = restoreMembers(world, area.anchor(), members, target, failures);
				int current = regionLive(region);
				int remaining = region.max() > 0 ? region.max() - current : Integer.MAX_VALUE;
				if (remaining <= 0) {
					break;
				}
				int live = liveCount(members);
				if (current < region.min()) {
					// Cover only the region's shortfall on this area; do not jump to the area's
					// maximum just because the aggregate is below its own minimum.
					target = Math.max(target, Math.min(area.max(), live + (region.min() - current)));
				}
				target = Math.max(area.min(), Math.min(target, area.max()));
				int add = Math.min(Math.max(0, target - live), remaining);
				int made = restored;
				Set<String> reserved = reservedNames();
				for (String member : area.members()) {
					reserved.remove(key(member));
				}
				for (int i = 0; i < add; i++) {
					String name = spawnOne(world, spread(area.anchor(), live + i, target), failures, reserved);
					if (name == null) {
						break;
					}
					addMember(members, name);
					made++;
					spawned++;
				}
				if (made > 0) {
					Area updated = area.withMembers(List.copyOf(members));
					regions.put(regionName, region.withArea(updated));
					dirty = true;
				}
			}
		}
		String detail = spawned + " spawnplayer(s) reconciled across " + regions.size() + " region(s)";
		if (!failures.isEmpty()) {
			return new Action(spawned > 0, detail + "; " + String.join("; ", failures));
		}
		return new Action(true, detail + (spawned == 0 ? " (already within bounds)" : ""));
	}

	private int spawnInto(ServerWorld world, Vec3i anchor, List<String> members, int target,
			List<String> failures) {
		Set<String> reserved = reservedNames();
		for (String member : members) {
			reserved.remove(key(member));
		}
		int restored = restoreMembers(world, anchor, members, target, failures);
		int live = liveCount(members);
		int spawned = restored;
		for (int i = live; i < target; i++) {
			String name = spawnOne(world, spread(anchor, i, target), failures, reserved);
			if (name == null) {
				break;
			}
			addMember(members, name);
			spawned++;
		}
		return spawned;
	}

	/** Bring back the body a saved member already owns; never mint a replacement for it. */
	private int restoreMembers(ServerWorld world, Vec3i anchor, List<String> members, int target,
			List<String> failures) {
		int restored = 0;
		for (String member : List.copyOf(members)) {
			if (live(member)) {
				continue;
			}
			AgentRecord record = manager.restorePlayer(world,
					spread(anchor, liveCount(members), target), member);
			if (record != null) {
				restored++;
			}
		}
		return restored;
	}

	private String spawnOne(ServerWorld world, Vec3i pos, List<String> failures, Set<String> reserved) {
		AgentRecord record = manager.spawnPlayerAuto(world, pos, reserved);
		if (record != null) {
			return record.name();
		}
		failures.add("the agent could not choose a free corpus-attested name "
				+ "(the library is exhausted or the continuity store refused)");
		return null;
	}

	private static void addMember(List<String> members, String name) {
		for (String member : members) {
			if (member.equalsIgnoreCase(name)) {
				return;
			}
		}
		members.add(name);
	}

	private Action result(String operation, int spawned, int requested, Vec3i anchor,
			List<String> failures) {
		String detail = operation + " spawned " + spawned + "/" + requested + " at " + anchor;
		if (!failures.isEmpty()) {
			return new Action(spawned > 0, detail + "; " + String.join("; ", failures));
		}
		return new Action(spawned == requested, detail);
	}

	private int desiredTarget(Area area) {
		int target = area.target() > 0 ? area.target() : area.min();
		return Math.max(area.min(), Math.min(target, area.max()));
	}

	private int regionLive(Region region) {
		int live = 0;
		for (Area area : region.areas().values()) {
			live += liveCount(area.members());
		}
		return live;
	}

	private int liveCount(List<String> members) {
		return liveMembers(members).size();
	}

	private List<String> liveMembers(List<String> members) {
		List<String> live = new ArrayList<>();
		for (String name : members) {
			if (live(name)) {
				live.add(name);
			}
		}
		return live;
	}

	/** Names already owned by a saved group or the last population, live or waiting. */
	private Set<String> reservedNames() {
		Set<String> names = new HashSet<>();
		last.members().forEach(name -> names.add(key(name)));
		for (Region region : regions.values()) {
			for (Area area : region.areas().values()) {
				area.members().forEach(name -> names.add(key(name)));
			}
		}
		return names;
	}

	private boolean live(String name) {
		return manager.byName(name).map(record -> record.body() != null && record.body().alive())
				.orElse(false);
	}

	private int presetCount(String name) {
		Integer count = presets.get(key(name));
		if (count == null) {
			count = presets.get("medium");
		}
		return count == null ? 1 : count;
	}

	private ServerWorld worldFor(String dimension) {
		if (dimension == null || dimension.isBlank()) {
			return server.getOverworld();
		}
		Identifier id = Identifier.tryParse(dimension);
		if (id == null) {
			return null;
		}
		return server.getWorld(RegistryKey.of(RegistryKeys.WORLD, id));
	}

	private static Vec3i spread(Vec3i anchor, int index, int total) {
		int side = (int) Math.ceil(Math.sqrt(Math.max(1, total)));
		int x = index % side - side / 2;
		int z = index / side - side / 2;
		return anchor.offset(x, 0, z);
	}

	public String describe() {
		if (unreadable) {
			return "autopopulation: UNREADABLE " + file;
		}
		StringBuilder sb = new StringBuilder("autopopulation: automatic=").append(automatic)
				.append(" active_preset=").append(activePreset)
				.append(" presets=").append(presets).append('\n');
		sb.append("  last: target=").append(last.count())
				.append(" live=").append(liveCount(last.members()))
				.append(" dimension=").append(last.dimension().isBlank() ? "-" : last.dimension())
				.append(" anchor=").append(last.anchor())
				.append(" members=").append(last.members().size()).append('\n');
		for (Region region : regions.values()) {
			sb.append("  region ").append(region.name()).append(" min=").append(region.min())
					.append(" max=").append(region.max()).append(" live=").append(regionLive(region))
					.append('\n');
			for (Area area : region.areas().values()) {
				sb.append("    map-area ").append(area.name()).append(" min=").append(area.min())
						.append(" max=").append(area.max()).append(" target=").append(area.target())
						.append(" live=").append(liveCount(area.members()))
						.append(" at ").append(area.anchor()).append(" in ").append(area.dimension())
						.append('\n');
			}
		}
		return sb.toString();
	}

	public boolean save() {
		if (unreadable) {
			return false;
		}
		JsonObject root = new JsonObject();
		root.addProperty("schema", SCHEMA);
		root.addProperty("automatic", automatic);
		root.addProperty("active_preset", activePreset);
		JsonObject presetRows = new JsonObject();
		presets.forEach(presetRows::addProperty);
		root.add("presets", presetRows);
		root.add("last", lastRow());
		JsonArray regionRows = new JsonArray();
		for (Region region : regions.values()) {
			JsonObject regionRow = new JsonObject();
			regionRow.addProperty("name", region.name());
			regionRow.addProperty("min", region.min());
			regionRow.addProperty("max", region.max());
			JsonArray areaRows = new JsonArray();
			for (Area area : region.areas().values()) {
				JsonObject areaRow = new JsonObject();
				areaRow.addProperty("name", area.name());
				areaRow.addProperty("min", area.min());
				areaRow.addProperty("max", area.max());
				areaRow.addProperty("target", area.target());
				areaRow.addProperty("dimension", area.dimension());
				areaRow.addProperty("x", area.anchor().x());
				areaRow.addProperty("y", area.anchor().y());
				areaRow.addProperty("z", area.anchor().z());
				JsonArray members = new JsonArray();
				area.members().forEach(members::add);
				areaRow.add("members", members);
				areaRows.add(areaRow);
			}
			regionRow.add("areas", areaRows);
			regionRows.add(regionRow);
		}
		root.add("regions", regionRows);
		try {
			Path parent = file.getParent();
			if (parent != null) {
				Files.createDirectories(parent);
			}
			Path temp = file.resolveSibling(file.getFileName() + ".tmp");
			Files.writeString(temp, GSON.toJson(root), StandardCharsets.UTF_8,
					StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING,
					StandardOpenOption.WRITE);
			try {
				Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING,
						StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException noAtomic) {
				Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
			}
			dirty = false;
			ticksSinceSave = 0;
			return true;
		} catch (IOException failure) {
			EnsouledMod.LOG.error("[ensouled] autopopulation could not be written to {}: {}", file,
					failure.getMessage());
			return false;
		}
	}

	private void load() {
		if (!Files.isRegularFile(file)) {
			return;
		}
		try {
			JsonObject root = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8))
					.getAsJsonObject();
			if (!SCHEMA.equals(field(root, "schema"))) {
				throw new IllegalStateException("schema is not " + SCHEMA);
			}
			automatic = root.has("automatic") && root.get("automatic").getAsBoolean();
			activePreset = field(root, "active_preset");
			if (root.has("presets") && root.get("presets").isJsonObject()) {
				presets.clear();
				for (Map.Entry<String, JsonElement> row : root.getAsJsonObject("presets").entrySet()) {
					if (row.getValue().isJsonPrimitive()) {
						presets.put(key(row.getKey()),
								Math.max(0, Math.min(MAX_GROUP_SIZE, row.getValue().getAsInt())));
					}
				}
			}
			if (presets.isEmpty()) {
				presets.put("small", 2);
				presets.put("medium", 6);
				presets.put("large", 12);
			}
			if (activePreset.isBlank() || !presets.containsKey(key(activePreset))) {
				activePreset = presets.containsKey("medium") ? "medium" : presets.keySet().iterator().next();
			}
			if (root.has("last") && root.get("last").isJsonObject()) {
				last = readLast(root.getAsJsonObject("last"));
			}
			if (root.has("regions") && root.get("regions").isJsonArray()) {
				regions.clear();
				for (JsonElement element : root.getAsJsonArray("regions")) {
					if (!element.isJsonObject()) {
						continue;
					}
					Region region = readRegion(element.getAsJsonObject());
					regions.put(region.name(), region);
				}
			}
		} catch (IOException | RuntimeException unreadableFile) {
			unreadable = true;
			automatic = false;
			EnsouledMod.LOG.error("[ensouled] autopopulation {} is unreadable: {}", file,
					unreadableFile.getMessage());
		}
	}

	private static Region readRegion(JsonObject row) {
		String name = key(field(row, "name"));
		int min = Math.max(0, Math.min(MAX_GROUP_SIZE, integer(row, "min", 0)));
		int max = Math.max(min, Math.min(MAX_GROUP_SIZE, integer(row, "max", min)));
		Map<String, Area> areas = new LinkedHashMap<>();
		if (row.has("areas") && row.get("areas").isJsonArray()) {
			for (JsonElement element : row.getAsJsonArray("areas")) {
				if (!element.isJsonObject()) {
					continue;
				}
				Area area = readArea(element.getAsJsonObject());
				areas.put(area.name(), area);
			}
		}
		return new Region(name, min, max, areas);
	}

	private static Area readArea(JsonObject row) {
		String name = key(field(row, "name"));
		int min = Math.max(0, Math.min(MAX_GROUP_SIZE, integer(row, "min", 0)));
		int max = Math.max(min, Math.min(MAX_GROUP_SIZE, integer(row, "max", min)));
		int target = Math.max(min, Math.min(max, integer(row, "target", min)));
		Vec3i anchor = new Vec3i(integer(row, "x", 0), integer(row, "y", 0), integer(row, "z", 0));
		List<String> members = new ArrayList<>();
		if (row.has("members") && row.get("members").isJsonArray()) {
			for (JsonElement member : row.getAsJsonArray("members")) {
				members.add(member.getAsString());
			}
		}
		return new Area(name, min, max, target, field(row, "dimension"), anchor, List.copyOf(members));
	}

	private static Last readLast(JsonObject row) {
		Vec3i anchor = new Vec3i(integer(row, "x", 0), integer(row, "y", 0), integer(row, "z", 0));
		List<String> members = new ArrayList<>();
		if (row.has("members") && row.get("members").isJsonArray()) {
			for (JsonElement member : row.getAsJsonArray("members")) {
				members.add(member.getAsString());
			}
		}
		int count = Math.max(0, Math.min(MAX_GROUP_SIZE, integer(row, "count", members.size())));
		return new Last(count, field(row, "dimension"), anchor, field(row, "preset"),
				List.copyOf(members));
	}

	private JsonObject lastRow() {
		JsonObject row = new JsonObject();
		row.addProperty("count", last.count());
		row.addProperty("dimension", last.dimension());
		row.addProperty("preset", last.preset());
		row.addProperty("x", last.anchor().x());
		row.addProperty("y", last.anchor().y());
		row.addProperty("z", last.anchor().z());
		JsonArray members = new JsonArray();
		last.members().forEach(members::add);
		row.add("members", members);
		return row;
	}

	private static String field(JsonObject row, String key) {
		return row.has(key) && !row.get(key).isJsonNull() ? row.get(key).getAsString() : "";
	}

	private static int integer(JsonObject row, String key, int fallback) {
		try {
			return row.has(key) && !row.get(key).isJsonNull() ? row.get(key).getAsInt() : fallback;
		} catch (RuntimeException malformed) {
			return fallback;
		}
	}

	private static String key(String name) {
		return name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
	}

	public record Action(boolean ok, String message) {
	}

	private record Last(int count, String dimension, Vec3i anchor, String preset, List<String> members) {
		static Last empty() {
			return new Last(0, "", new Vec3i(0, 0, 0), "", List.of());
		}
	}

	private record Region(String name, int min, int max, Map<String, Area> areas) {
		Region withArea(Area area) {
			Map<String, Area> next = new LinkedHashMap<>(areas);
			next.put(area.name(), area);
			return new Region(name, min, max, next);
		}
	}

	private record Area(String name, int min, int max, int target, String dimension, Vec3i anchor,
			List<String> members) {
		Area withMembers(List<String> next) {
			return new Area(name, min, max, target, dimension, anchor, next);
		}
	}
}
