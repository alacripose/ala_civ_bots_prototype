# Technical Design Analysis: A Persistent City-Building Tower Defense Ecosystem (Version 5)

**Document type:** Comparative design analysis and systems proposal  
**Status:** Exploratory / non-final. This is a design space, not a locked specification.  
**Scope:** Desktop Tower Defense and maze-defense descendants; Bloons Tower Defense and related modes/spinoffs; The Perfect Tower II; plus transferable systems from Deadlock, Cookie Clicker, Clash of Clans, Satisfactory, RimWorld, Astroneer, Infinitode 2, Nubbies Number Factory, Fortnite, The Binding of Isaac, Hades, No Man's Sky, Minecraft/Create, and Rain World.

---

## 1. Executive design thesis

The proposed game is best understood as a **persistent defensive settlement attached to a network of connected, scalable battle maps**. The player develops a homebase and its surrounding city, then expands into adjacent tracks, districts, resource sites, expeditions, and hostile frontiers. The primary track remains a legible threat corridor: enemy waves travel toward the homebase and can damage or breach it. Other maps are connected spaces that can be scouted, built, mined, automated, contested, or defended.

The design should combine three distinct tower-defense traditions rather than flatten them into one:

1. **Maze construction and spatial denial** from *Desktop Tower Defense*: the player shapes enemy movement by placing structures and manipulating the traversable field.
2. **Readable fixed-route defense and deep tower identity** from *Bloons TD*: towers have roles, targeting rules, upgrade branches, status interactions, hero-like support, and wave-specific counters.
3. **Buildcraft, modular optimization, incremental progression, and automation** from *The Perfect Tower II*: the player can create highly specialized defensive configurations and build a town whose subsystems materially improve the defensive core.

The city-builder should not be a detached idle menu. It should produce tangible battlefield capabilities: ammunition, construction materials, power, repair capacity, scouting, specialized units, research, transport, consumables, and new map connections. Conversely, the battle layer should feed the city with resources, salvage, discoveries, prisoners or recruits (where appropriate), creature samples, blueprints, and strategic territory.

The long-term play surface should be **effectively unbounded in progression and expandable in geography**, while the actual simulation remains finite and controlled at any given moment. “Endless” should mean there is always another frontier, map segment, challenge, or deeper system to uncover—not that the engine must simulate an infinite number of active entities at full fidelity.

### Design principles

- **One world, multiple zoom scales:** strategic city view, district/map view, and tactical track view should represent the same underlying world state.
- **Readable threat first:** players must understand which enemies are approaching the homebase, which route they will take, and what failure costs.
- **Meaningful spatial choices:** placement, pathing, line of sight, terrain, elevation, transport, and logistics should matter.
- **Combinatorial builds, bounded complexity:** upgrades and loot should create synergies without making every item interact unpredictably with every other item.
- **Automation is earned and inspectable:** the player may automate mature, understood tasks, but should be able to see why an automation rule acted.
- **Ecology is not just enemy spawning:** creatures can hunt, flee, migrate, compete, nest, scavenge, and respond to changes in habitat.
- **No single mandatory play style:** active tactical play, construction, optimization, exploration, and incremental management should all contribute.
- **Expansion should not invalidate earlier investments:** old districts should remain useful through logistics, specialization, defense, trade, or resource production.
- **The design remains open:** every proposed system should have a minimum viable form and optional deeper layers.

---

## 2. The three tower-defense design trees

### 2.1 Desktop Tower Defense and maze-defense descendants

*Desktop Tower Defense* (2007) established a highly influential form of maze tower defense: enemies cross an open grid, and player-built towers also act as obstacles. The path is not merely a level-authored spline; it is partly a consequence of the player's construction. This makes the battlefield itself a puzzle.

#### Core design tree

**A. Open-field maze construction**
- The map begins with a traversable field, entry points, and an exit or protected objective.
- Towers occupy cells and alter pathfinding.
- The player constructs corridors, loops, choke points, and firing lanes.
- The central question is not only “which tower is strongest?” but “what route does my layout force the enemy to take?”

**B. Path validation and anti-blocking rules**
- The game must prevent placements that make the goal unreachable unless deliberate trapping is a supported mechanic.
- If multiple entrances/exits exist, path validation must cover every active route.
- Enemy pathfinding should be deterministic enough that players can reason about it.
- Path recalculation should be triggered by topology changes, not every simulation frame.

**C. Tower placement as geometry**
- Towers are blockers, weapons, utility structures, or hybrid structures.
- Their footprint matters. A large artillery tower may occupy more cells but cover a wider region.
- Rotatable structures, walls, gates, bridges, slow fields, and destructible barricades can extend the vocabulary.
- Terrain can add constraints: cliffs, water, rubble, vegetation, roads, tunnels, and buildable platforms.

**D. Enemy response**
- Basic enemies follow the shortest or lowest-cost route.
- Armored units may prefer wide roads or break weak barriers.
- Flying units can ignore ground maze geometry but remain affected by anti-air coverage and weather.
- Burrowers, climbers, teleporters, sappers, and path-disruptors can challenge overly static layouts.
- Enemies should not arbitrarily cheat path rules; special movement needs clear telegraphing and counterplay.

#### What this contributes to the proposed game

Maze defense is the strongest foundation for the **connected-map construction layer**. Rather than treating each map as a fixed track, the player could gradually alter districts, build bridges, redirect canals, open tunnels, raise walls, and create defensive corridors. However, unrestricted maze building can produce degenerate loops or force extreme enemy travel times. The design therefore needs explicit path-cost rules and anti-exploit limits.

Recommended rule: use a **path budget** or soft path-length constraint. A map may allow detours and loops, but enemy routes cannot be extended indefinitely by a single wall placement. Some enemy classes may attack structures when the detour exceeds a threshold. The player should see the predicted route and estimated travel-time change before confirming a build.

#### Useful descendants and adjacent patterns

- Fixed-lane games such as *Plants vs. Zombies* simplify spatial planning and make lane-specific counters legible.
- Multi-path TD games create route specialization: one lane can be optimized for slow, another for burst, another for area damage.
- Map editors and user-authored levels, as seen in *Infinitode 2*, can make spatial design itself a progression and community activity.

**Risk:** If maze construction dominates every other system, the player may solve the game with one perfect corridor and then repeat it. Counter this with multiple objectives, changing terrain, enemy adaptation, environmental hazards, and maps with distinct spatial constraints.

### 2.2 Bloons Tower Defense and its series/spinoffs

The *Bloons TD* family demonstrates the value of a fixed, readable route combined with a broad roster of towers, upgrade paths, target priorities, heroes, abilities, enemy properties, and escalating rounds. Its core strength is the clarity of the combat grammar: the track is understandable, towers have identifiable jobs, and enemies create specific problems.

#### Core design tree

**A. Fixed route and track identity**
- Each map has one or more authored paths.
- The player places towers in legal areas adjacent to the track.
- Track shape, bends, loops, elevation, water, obstacles, and line-of-sight blockers define tower value.
- The map is a stable tactical reference; challenge comes from wave composition and build choices.

**B. Tower roles and upgrade branches**
- Towers should have distinct primary functions: single-target damage, area damage, crowd control, support, economy, detection, anti-armor, anti-air, and boss damage.
- Upgrade paths should create different strategic identities, not simply three numerical versions of the same tower.
- Cross-path restrictions can preserve meaningful trade-offs.
- Tiered upgrades can change attack behavior, targeting, projectile type, range, or utility—not just damage.

**C. Targeting and combat rules**
- Targeting priorities such as first, last, strongest, weakest, closest, or special-class targeting create player agency without requiring constant manual aiming.
- Damage types and enemy resistances create a reason to diversify.
- Status effects—slow, stun, burn, poison, corrosion, knockback, mark, vulnerability, and armor shred—should have explicit stacking rules.
- Projectiles need clear rules for travel time, piercing, splash, homing, and collision.

**D. Heroes and active abilities**
- A hero-like commander can provide a persistent battlefield identity.
- Active abilities create timing decisions during dense waves or boss phases.
- Abilities should have readable cooldowns, range, area, and resource costs.
- The commander can also exist as a persistent character in the city/exploration layer, but battlefield power must remain balanced separately from city progression.

**E. Enemy families and wave grammar**
- Basic enemies teach the base damage loop.
- Fast enemies test coverage and targeting.
- Armored enemies test damage composition.
- Shielded or regenerating enemies test sustained damage.
- Camouflaged/hidden enemies test detection.
- Splitters create post-death swarms.
- Support enemies buff, heal, shield, or accelerate other enemies.
- Bosses create multi-phase objectives that demand preparation rather than only high DPS.

**F. Round economy**
- Players earn currency for defeating enemies, completing rounds, or meeting objectives.
- Spending between waves creates a deliberate preparation window.
- Optional early-start or risk-reward mechanics can trade preparation time for bonus income.
- Difficulty modes can alter starting resources, enemy scaling, lives, and available upgrades.

#### What this contributes to the proposed game

Use Bloons-style combat readability as the **tactical language of the main track**. Every tower should communicate its role through silhouette, effects, targeting behavior, and concise stats. Every enemy should communicate its threat through visible traits and a short combat descriptor.

A particularly useful approach is to combine fixed tracks and player-shaped tracks:
- Main homebase approach: authored, readable, and strategically important.
- District defense maps: partially editable maze spaces.
- Expedition maps: more exploratory and terrain-driven.
- Special challenge maps: fixed geometry with unusual rules.

This avoids forcing every map into the same pathing model.

#### Risks and adaptations

- Too many tower upgrades can overwhelm the player. Use a role taxonomy and clear upgrade previews.
- Pure DPS scaling creates a solved meta. Add enemy behaviors, objectives, terrain, and logistics constraints.
- A hero can become a mandatory carry. Ensure towers, infrastructure, and tactical positioning remain independently valuable.
- Avoid copying Bloons' exact tower identities, upgrade names, visual language, or proprietary presentation. Transfer the structural design lessons, not protected expression.

### 2.3 The Perfect Tower II

*The Perfect Tower II* takes a different approach: instead of placing a field of towers, the player configures and improves one central tower using modules, while a town provides multiple supporting minigames and progression systems. Its official materials describe a module-based tower, a town with twelve buildings, many minigames, automation scripts, offline progression, and several modes. This makes it especially relevant to the proposed game's **persistent meta-system**.

#### Core design tree

**A. Modular defensive core**
- A central tower or homebase can accept interchangeable modules.
- Modules can be offensive, defensive, utility, active, passive, or special.
- A blueprint is a saved configuration that can be swapped between challenges.
- Elemental or damage-type specialization encourages matchup planning.
- Modules can create conditional effects and interactions rather than only raw stat increases.

**B. Town as a collection of meaningful subsystems**
- Buildings have individual gameplay loops.
- A power facility can manage generation, storage, and distribution.
- A mine can discover and extract materials.
- A factory can transform raw resources into components.
- A laboratory can unlock research and experiments.
- Other buildings can provide training, trade, scouting, defense, or specialized minigames.

**C. Incremental progression**
- Long-term upgrades can persist across runs.
- Prestige or tier resets can unlock new layers without deleting the player's sense of progress.
- Endless modes support long-horizon scaling.
- Offline production allows mature systems to continue at a bounded rate.

**D. Scripting and automation**
- Repeated tasks can be expressed as rules or scripts.
- Automation turns solved micro-management into a strategic configuration problem.
- The player should be able to inspect, pause, and override automation.
- Scripts should operate within a clear permission model and resource budget.

#### What this contributes to the proposed game

The strongest adaptation is to make the homebase itself a **modular defensive organism**. It has fixed core functions—health, shields, command, storage, power, and emergency systems—but its modules can be specialized for a particular campaign, region, or threat.

Examples:
- A shield module that converts surplus grid power into temporary barrier capacity.
- A targeting module that marks elite enemies for all nearby towers.
- A logistics module that increases ammunition delivery but consumes fuel.
- A salvage module that increases recoverable components from defeated enemies.
- An emergency repair module that activates only when the base falls below a health threshold.
- A command module that improves allied minion coordination or defensive unit response.

The town should not be twelve disconnected minigames by default. Each building should have an explicit input-output relationship with the wider simulation. Minigames are optional interaction surfaces for optimizing the building, not isolated chores.

**Important lesson:** modularity is powerful when the module taxonomy and interaction rules are discoverable. Avoid hundreds of upgrades whose effects cannot be compared. Provide tags, previewed interactions, blueprint comparisons, and a combat log explaining what a module contributed.

---

## 3. Unified world structure: an endless connected map network

### 3.1 The map is a graph, not one giant level

Represent the world as a graph of map nodes and connections.

- **Node:** a district, track, city sector, mine, forest, cave, factory site, outpost, biome, or special encounter.
- **Connection:** road, rail, tunnel, bridge, river route, portal, elevator, gate, or discovered passage.
- **Map instance:** the actual navigable local space shown when zoomed in.
- **Strategic region:** a larger grouping of map instances with shared climate, factions, resources, and threat pressure.

The player navigates from a strategic overview into a district, then into a tactical track or building interior. These are not separate saves; they are different representations of the same persistent world state.

### 3.2 Endless and “impossible” default mode

The default campaign should be an open-ended mode with no mandatory final wave. “Impossible” can be a difficulty profile or challenge modifier, but should not be confused with the infinite map itself.

Suggested mode structure:
- **Open Frontier (default):** ongoing expansion, persistent city, connected maps, escalating threat.
- **Endless Siege:** the main track continues escalating until the homebase falls or the player withdraws.
- **Expedition:** enter a remote map for exploration, resource recovery, or boss encounters.
- **Challenge Contract:** fixed map, fixed constraints, curated objective.
- **Sandbox/Creative:** test towers, map layouts, production chains, and enemy behavior.
- **Scenario/Story:** authored arcs that introduce factions, regions, and mechanics.

In the open-ended mode, progression can generate new connected map nodes using seeded procedural rules. A new node should be generated from a constrained template and validated for path connectivity, buildable area, resource placement, spawn rules, and performance limits. Procedural generation should create variation within a designed grammar—not arbitrary noise.

### 3.3 Zoom and map continuity

A useful camera hierarchy:

| Scale | View | Primary decisions |
|---|---|---|
| Strategic | World/region map | Choose expansion direction, assign resources, inspect threat fronts |
| City | Homebase and districts | Place buildings, plan roads, manage residents and production |
| Tactical | Individual track/map | Place towers, manage waves, target enemies, use abilities |
| Close interaction | Building/interior/encounter | Operate machinery, craft, loot, solve a minigame |

The camera should support smooth zoom and map transitions, but the simulation should not require all map geometry to be loaded simultaneously. Use stable map IDs and world-space coordinates so a player can zoom out, select a neighboring map, and zoom in without losing orientation.

### 3.4 The main track and homebase threat

The main track is the persistent strategic threat corridor. Enemy minions travel along it toward the homebase. This creates a continuous defensive reason to maintain the city.

The main track should support:
- Multiple spawn regions and wave compositions.
- Enemy squads with roles and formations.
- Lane pressure and occasional route changes.
- Forward defenses and secondary outposts.
- Boss or siege units that attack infrastructure.
- Minions that can target towers, logistics nodes, power lines, gates, or the homebase depending on their role.
- Breach consequences: damage, temporary loss of district services, resource theft, fires, contamination, or forced repairs.

Do not make every enemy attack every structure. Give enemy archetypes explicit target priorities. A raider might target storage; a sapper might disable power; a siege unit might attack walls; a standard minion might continue toward the homebase. This makes defensive planning legible.

### 3.5 Persistent damage and recovery

A city-builder defense game needs failure that matters without making one lost wave permanently ruin a long save.

Possible consequence ladder:
1. **Local damage:** damaged towers, walls, roads, and machines.
2. **Service interruption:** power, water, transport, or production temporarily reduced.
3. **District breach:** enemies enter a district and create a short cleanup/containment objective.
4. **Homebase damage:** persistent health loss or disabled modules.
5. **Critical breach:** emergency retreat, evacuation, or a recovery scenario.

Recovery should require meaningful resources and time, but not demand tedious manual repair of every tile. Provide repair crews, automated maintenance, salvage recovery, and emergency plans that can be prepared before a siege.

---

## 4. City-builder systems and transferable game inspirations

### 4.1 Deadlock: lane pressure, minion waves, objectives, and economy

*Deadlock* offers a useful model for making lanes more than enemy conveyor belts. Its lanes connect income, wave control, map pressure, and objective progression. Troopers create a moving frontline; destroying structures changes access and strategic options.

Adaptations:
- Friendly militia or drones spawn from barracks and move along roads or tracks.
- Enemy and friendly waves can clash before reaching towers.
- Clearing a wave can create a window to capture a resource node, repair a forward base, or attack an enemy structure.
- Lane objectives can unlock new district services, map connections, or build permissions.
- A courier or supply convoy can carry a high-value resource across the map, creating a timed escort/defense event.
- Optional neutral camps can provide materials, temporary buffs, recruitable units, or rare crafting components.

Do not turn the game into a MOBA clone. Borrow the strategic relationship between wave position, objective access, and resource collection. The player should be able to influence the frontline through tower placement, production, route control, and tactical abilities.

### 4.2 Cookie Clicker: production curves, synergies, and prestige

*Cookie Clicker* is useful as a reference for readable incremental economies: buildings produce resources, upgrades alter production, and synergies make old investments scale in new ways.

Adaptations:
- Every production building has a base output, upkeep, and upgrade curve.
- Building classes can synergize: mines feed smelters; smelters feed factories; factories feed towers; farms feed population and biofuel.
- Milestone upgrades can alter a building's function rather than only multiply output.
- Prestige can unlock new production rules, automation capacity, or map-generation options.
- Offline production should be capped and should account for storage capacity, power, and input availability.

Avoid exponential number inflation as the only progression. Use multiple resource dimensions and meaningful bottlenecks: throughput, power, labor, storage, transport, pollution, and local availability.

### 4.3 Clash of Clans: readable base layout, builders, and defensive investment

*Clash of Clans* demonstrates the strategic appeal of a compact base where defensive buildings, resource storage, walls, and upgrade timing are visible. Builder capacity creates a meaningful construction queue, while separate bases can support different progression loops.

Adaptations:
- Construction crews are a limited strategic resource.
- Buildings have upgrade durations or staged construction, but the game should offer active alternatives such as supplying materials, assigning specialists, or completing a short construction task.
- Defensive buildings can have secondary utility functions.
- Separate outposts can specialize in mining, research, logistics, or forward defense.
- A builder unit or repair crew can become part of the defense if the player invests in protecting it.

Avoid making wait timers the primary source of friction. The construction queue should create planning choices, not monetized waiting.

### 4.4 Satisfactory and Minecraft Create: visible automation and logistics

*Satisfactory* provides a strong model for factory throughput, conveyors, pipes, power generation, vehicles, and long-distance logistics. The Create mod for Minecraft is especially relevant because it emphasizes visible, spatially arranged mechanical contraptions rather than hiding all production behind menus.

Adaptations:
- Conveyors move ammunition, ore, components, food, and salvage.
- Pipes move liquids, coolant, fuel, or chemical reagents.
- Belts and lifts connect production buildings to depots and defensive platforms.
- Trains and trucks connect distant map nodes.
- Mechanical power can drive certain machines; electrical power can support advanced systems.
- Storage buffers and throughput limits make logistics design matter.
- Production lines can be physically inspected and debugged.
- Machines can have modular recipes and alternate production paths.

A key design decision is how much physical logistics to simulate. A good compromise is **visible logistics with abstracted throughput**: belts and trains are spatially present and can be disrupted, but the engine does not need to simulate every item as a full rigid-body object. Item packets can move along a path with deterministic throughput.

Create-inspired contraptions could include:
- Rotating gear-driven gates.
- Mechanical lifts that move supplies between map elevations.
- Train-mounted artillery or mobile depots.
- Sorting systems that route salvage by material tag.
- Water wheels, windmills, turbines, and flywheels.
- Automated assembly arms that load ammunition into turrets.

### 4.5 RimWorld: colony needs, factions, and storyteller pacing

*RimWorld* is useful for the social and narrative layer. Its storyteller systems modulate event pressure, while colonists have needs, relationships, skills, and individual stories.

Adaptations:
- Residents have roles, skills, fatigue, morale, and workplace preferences.
- Specialists improve specific building categories or repair/production tasks.
- Factions can trade, threaten, ally, raid, migrate, or request help.
- A storyteller director chooses events based on the player's current stability and recent pressure.
- Events should create narrative variety: storms, disease, sabotage, refugee arrivals, trade caravans, power failures, animal migrations, raids, and discoveries.
- Residents can generate emergent stories through work assignments, injuries, rivalries, rescues, and successful defenses.

The storyteller should not secretly cheat by spawning arbitrary counters to the player's build. It should select from a documented event budget and respect cooldowns, threat ceilings, and player recovery windows. Give the player difficulty controls for event frequency and severity.

### 4.6 Astroneer: exploration, terrain, resources, and transport

*Astroneer* contributes a tactile exploration and resource-discovery loop:
- Terrain can be excavated or reshaped.
- Resource deposits are discovered in the environment.
- Vehicles and rails extend reach.
- Remote sites require power and transport planning.
- Research objects and discoveries create reasons to explore beyond the homebase.

Adaptations:
- A map can contain buried deposits, caves, unusual flora, ruins, and environmental hazards.
- Players can build extraction outposts and connect them with rail or convoy routes.
- Terrain deformation can open passages, expose ore, or create defensive berms.
- Portable tools can let the player survey, scan, repair, or temporarily power a remote site.
- Expedition rewards should include new recipes and machine components, not only currency.

### 4.7 Infinitode 2: research breadth, mining, and user maps

*Infinitode 2* is a particularly direct reference for a research-heavy TD progression tree. Its published feature list describes many tower types, tower leveling and abilities, modifiers, mining, a large research tree, and a map editor.

Adaptations:
- Research nodes unlock new tower roles, map tools, production recipes, enemy analysis, and logistics systems.
- Towers gain battlefield experience and can specialize through a small set of meaningful choices.
- Mining can occur during defense, creating a trade-off between economy and coverage.
- Modifiers can boost nearby towers or production structures.
- Player-authored maps can become shareable challenge spaces with validation rules.

The research tree should be divided into understandable domains: combat, construction, logistics, ecology, exploration, automation, and civic development. Avoid one enormous flat tree.

### 4.8 Nubbies Number Factory: numerical production as a specialized subsystem

*Nubbies Number Factory* is a less widely documented reference than the other titles in this analysis, so this section is intentionally provisional. The transferable idea is a factory/incremental loop where numerical transformations, generators, multipliers, and production chains become the central puzzle.

Potential adaptation:
- A dedicated computation or synthesis facility converts base quantities into advanced data, energy, research points, or exotic components.
- Machines can combine, split, normalize, compress, multiply, or transform resource streams.
- The player can optimize a production graph for throughput, efficiency, or a target output.
- Higher-level recipes can require specific ratios rather than simply larger quantities.

This should remain a specialized optional system, not a mandatory mathematical minigame. The design can use visible node graphs and simple throughput rules while allowing advanced players to optimize ratios and conversion chains.

### 4.9 Fortnite: Save the World and trap-defense construction

The most relevant Fortnite reference is *Save the World*, particularly its base defense and trap-placement concepts, rather than Battle Royale building alone.

Adaptations:
- Trap corridors can be built into walls, floors, ceilings, and chokepoints.
- Traps can trigger based on proximity, weight, enemy class, or environmental conditions.
- Players can prepare a defense before a storm or siege event.
- Construction materials have durability and repair costs.
- Enemy waves can attack structures and create multiple breach points.
- Defenders can use gadgets or deployable support devices.

This pairs naturally with Desktop Tower Defense maze logic: the player shapes the route and equips it with layered traps, while the Bloons-style tower roster provides active coverage.

---

## 5. Roguelite, loot, crafting, and upgrade systems

The roguelite references should expand the *variety and recombination* of builds. They should not simply add random stat drops to a tower-defense game.

### 5.1 The Binding of Isaac: item pools and emergent synergies

Useful patterns:
- Items are drawn from contextual pools rather than one universal loot table.
- Rooms, bosses, shops, secrets, and risk-reward areas can have different reward identities.
- A run can transform dramatically through a small number of synergistic items.
- Some items modify the behavior of other items, creating surprising but legible combinations.

Adaptation:
- Loot pools should be associated with biome, faction, boss, facility, expedition type, and risk level.
- A swamp boss might drop toxin, spore, or regeneration modules; a machine boss might drop gears, targeting logic, or power components.
- Relics can alter tower behavior: projectiles split on kill, slow effects spread, burning enemies leave hazard tiles, or nearby towers share a percentage of overkill damage.
- The player should be able to inspect the source pool and understand why a reward was possible.

Use a synergy-tag system rather than hand-authoring every possible pair. Example tags: `projectile`, `burn`, `chain`, `summon`, `shield`, `kinetic`, `poison`, `construct`, `economy`, `minion`, `terrain`. Synergy rules can operate on tags with explicit priority and stacking limits.

### 5.2 Hades: boon choices, build identity, and duo synergies

Useful patterns:
- Rewards are offered as meaningful choices rather than only random drops.
- Boons create an evolving run identity.
- Duo or cross-domain synergies reward deliberate combinations.
- Keepsakes and weapon aspects support planning before the run begins.

Adaptation:
- Each expedition or siege can offer a small set of boons after milestones.
- Boons may modify the commander, towers, minions, city services, or the homebase.
- A pre-run doctrine or relic can bias reward pools.
- Cross-domain synergies can reward combining, for example, electricity with water, machinery with fire, or ecology with poison.
- The player should see the opportunity cost of each choice.

A boon should ideally alter a rule, not just add 8% damage. Example: “Overcharged Supply Lines” makes powered towers fire faster when a nearby generator has surplus capacity, but increases grid instability during storms.

### 5.3 No Man's Sky: procedural discovery and resource identity

Useful patterns:
- Procedural worlds create a large discovery space.
- Planetary conditions and biomes affect resources and hazards.
- Scanning and cataloguing create knowledge as a reward.
- Refining converts raw materials into more advanced components.
- Technology upgrades can be discovered, installed, and compared.

Adaptation:
- Each generated region has a resource profile, climate, terrain grammar, ecology, and hazard profile.
- A survey can reveal deposits, points of interest, creature behavior, ruins, and environmental modifiers.
- Rare resources should have distinct uses, not simply be a higher-tier version of common ore.
- Refiners can convert raw materials into alloys, catalysts, bio-components, and module ingredients.
- Discovered recipes and map data can persist even if the player abandons an outpost.

### 5.4 Minecraft and Create: crafting as a physical production problem

Adaptations:
- Crafting recipes can be represented as production graphs.
- Advanced components require multiple stages and machine types.
- Create-like mechanical systems can physically transport, rotate, sort, press, mill, mix, and assemble components.
- Player-built contraptions can improve throughput or reduce labor.
- Blueprints allow the player to reproduce a proven machine layout in another district.

The game should offer two levels of interaction:
1. **Quick craft / abstract recipe:** a low-friction interface for simple items.
2. **Physical production line:** optional spatial construction for advanced, high-volume, or specialized goods.

This prevents the factory layer from becoming a mandatory burden for players who primarily enjoy tower defense.

---

## 6. Rain World-inspired ecology: creatures as agents, not wave decorations

Rain World's ecosystem is especially interesting because creatures can be built from modular behavioral components and relationship trackers. A creature's behavior can emerge from prey, threats, allies, items, and home locations rather than from one fixed attack script.

### 6.1 Proposed creature model

Each creature type can be composed from:
- **Needs:** food, shelter, safety, territory, reproduction, warmth, hydration.
- **Perception:** nearby prey, predators, threats, resources, dens, terrain, sounds, light, scent.
- **Behavior modules:** hunt, flee, forage, scavenge, guard, migrate, investigate, cooperate, carry, nest, rest.
- **Relationships:** prey, predator, competitor, neutral, symbiotic, domesticated, faction-aligned.
- **Memory:** recent threat, known food source, home route, player interaction, learned avoidance.
- **Capabilities:** climb, swim, fly, burrow, glide, camouflage, poison, carry, swarm, construct.

A modular behavior architecture allows the same broad creature family to behave differently depending on traits and environment.

### 6.2 Ecological interactions

- Predators hunt smaller creatures.
- Herbivores consume local vegetation and may migrate when food is depleted.
- Scavengers gather remains and can compete with the player for salvage.
- Parasites or pests can affect crops, storage, or machines.
- Pollinators or symbiotic species can improve local production.
- Territorial creatures can defend nests or resource sites.
- Some species can be domesticated, recruited, repelled, studied, or harvested.

### 6.3 Ecology and tower defense

Ecology should intersect with defense without making every creature hostile.

Examples:
- A migrating herd can trample an exposed road or reveal a hidden resource deposit.
- Predators may attack enemy minions, creating an unpredictable third party.
- A burrowing species can undermine walls but also expose underground minerals.
- A territorial creature may defend a nest that the player can route around or negotiate with.
- Pollution or excessive extraction can change local populations.
- Certain enemies can exploit ecological corridors, nests, or darkness.

### 6.4 Simulation budget and fidelity tiers

A fully simulated ecosystem across an endless world would be prohibitively expensive. Use simulation levels:
- **Active local:** full behavior and pathing near the player or active battle.
- **Regional:** aggregate population, food, migration, and threat calculations.
- **Distant:** statistical updates at intervals, with no individual creature simulation.
- **Dormant:** deterministic seed plus stored changes; instantiate when visited.

The world should remain coherent when revisited. If a region's prey population was depleted while distant, that fact should persist even if individual creatures were not simulated.

---

## 7. Core systems architecture

### 7.1 Separate simulation domains

Recommended high-level domains:

1. **World graph service:** map nodes, connections, region ownership, discovery.
2. **Map simulation:** terrain, buildable cells, path topology, local hazards.
3. **Wave director:** schedules, enemy compositions, escalation, boss phases.
4. **Entity simulation:** enemies, allied minions, creatures, residents, vehicles.
5. **Combat resolver:** targeting, damage, status, armor, resistance, projectile impacts.
6. **Construction system:** placement, footprint, collision, build permissions, upgrades.
7. **Economy and inventory:** resources, currencies, storage, loot, recipes.
8. **Production/logistics:** factories, power, transport, throughput, automation.
9. **City simulation:** residents, services, morale, district status, events.
10. **Research and progression:** unlocks, blueprints, prestige, permanent upgrades.
11. **Roguelite run layer:** temporary boons, relics, run modifiers, reward pools.
12. **Ecology simulation:** populations, relationships, habitats, migration.
13. **Persistence:** save snapshots, event log, procedural seeds, version migration.
14. **UI/telemetry:** route previews, build validation, combat logs, production graphs.

These domains should communicate through typed events and stable interfaces. For example, a tower kill can emit `EnemyDefeated`; the economy system grants rewards, the ecology system updates local population, the loot system rolls eligible drops, and the wave director updates the remaining threat count. Avoid direct hard-coded calls from every subsystem into every other subsystem.

### 7.2 Event-driven simulation

Example event flow:

```text
EnemySpawned
  -> PathAssigned
  -> EnemyEnteredTowerRange
  -> TargetAcquired
  -> ProjectileLaunched
  -> ProjectileImpact
  -> DamageResolved
  -> StatusApplied
  -> EnemyDefeated
       -> RewardGranted
       -> LootRolled
       -> EcologyUpdated
       -> WaveProgressUpdated
       -> QuestOrContractProgressed
```

Events should carry stable entity IDs, map IDs, timestamps/tick numbers, source IDs, and relevant payload data. Keep authoritative state changes in the owning system; events announce facts rather than becoming a second source of truth.

### 7.3 Deterministic tick model

A fixed simulation tick is recommended for combat, logistics, and reproducibility. Rendering can run independently at a variable frame rate.

Potential update order:
1. Apply queued player commands.
2. Update map topology and construction changes.
3. Update wave director and spawn schedules.
4. Update entity perception and decisions.
5. Update movement and path following.
6. Resolve targeting and weapon firing.
7. Resolve projectiles and damage.
8. Apply status effects and deaths.
9. Update production and logistics.
10. Update economy and objective state.
11. Emit telemetry and save checkpoints.

The exact order should be tested because it determines whether, for example, a tower can fire at an enemy that entered range during the same tick.

### 7.4 Pathfinding strategy

- Use grid or navmesh pathfinding depending on map representation.
- Maintain a navigation graph per map.
- Recompute paths when topology changes, not for every unit every frame.
- Use shared path caches for units with the same destination and movement class.
- Support weighted terrain and enemy-specific traversal.
- Use local avoidance for moving crowds without constantly rebuilding global routes.
- Make route previews use the same rules as the authoritative simulation.

For maze maps, path validation should happen before construction is committed. For fixed-track maps, use authored splines or waypoint graphs with optional branches and dynamic blockers.

### 7.5 Entity and performance strategy

- Use data-oriented entity storage for large crowds.
- Separate high-fidelity entities from aggregated distant populations.
- Pool projectiles and short-lived effects.
- Avoid per-frame allocations in hot simulation loops.
- Use spatial partitioning for range checks and creature perception.
- Use level-of-detail simulation for distant maps.
- Profile worst-case wave density, not only normal gameplay.

### 7.6 Save architecture

Persist:
- World seed and generated map identifiers.
- Map topology edits and building placements.
- Entity state that must persist.
- City inventory, production queues, and resource stores.
- Research, unlocks, and blueprints.
- Faction and ecology state.
- Active run modifiers and campaign objectives.
- Event-log checkpoint and save schema version.

Do not serialize every transient projectile or every distant creature. Save authoritative state and enough information to deterministically reconstruct ephemeral entities.

---

## 8. Combat, towers, enemies, and loot: proposed taxonomies

### 8.1 Tower taxonomy

A starting taxonomy could include:

| Role | Primary purpose | Example interaction |
|---|---|---|
| Ballistic | Reliable direct damage | Strong against ordinary targets |
| Artillery | Long-range area damage | Punishes dense formations |
| Beam/energy | Sustained or chained damage | Interacts with shields and conductive targets |
| Cryo/control | Slow, freeze, or route manipulation | Extends allied firing windows |
| Chemical/biological | Damage-over-time and debuffs | Synergizes with ecology or corrosion |
| Anti-air | Targets flying units | Limited ground utility |
| Detection | Reveals stealth or hidden threats | Enables other towers |
| Support | Buffs, repairs, reloads, or shields allies | Requires placement coordination |
| Economy | Generates or improves resources | Sacrifices immediate damage |
| Trap/terrain | Alters pathing or triggers on movement | Combines with maze layouts |
| Summoner | Deploys allied units | Creates a mobile defensive layer |
| Command | Marks targets or coordinates units | Strong strategic utility |

### 8.2 Enemy taxonomy

Enemies should be defined by behavior and counterplay, not only health:
- Swarm: many low-health bodies.
- Runner: high speed, low durability.
- Armored: high physical resistance.
- Shielded: regenerating or directional protection.
- Stealth: requires detection.
- Flyer: ignores ground obstacles.
- Burrower: bypasses or undermines some defenses.
- Sapper: attacks infrastructure.
- Support: heals, buffs, or shields nearby enemies.
- Splitter: creates smaller units on defeat.
- Harvester: steals or consumes resources.
- Siege: prioritizes walls and large structures.
- Elite: combines multiple traits.
- Boss: phased encounter with telegraphed mechanics.

Enemy combinations should be authored with clear intent. Avoid stacking so many traits that the player cannot infer a counter.

### 8.3 Loot categories

- **Materials:** common construction and crafting inputs.
- **Components:** refined machine and tower parts.
- **Modules:** installable defensive or production upgrades.
- **Relics:** rare rule-changing effects.
- **Boons:** temporary run-specific effects.
- **Blueprints:** reproducible structures or recipes.
- **Research samples:** unlock knowledge or creature studies.
- **Artifacts:** exploration rewards with unique utility.
- **Currency:** trade, construction, or upgrade medium.

### 8.4 Reward source and rarity logic

Use contextual pools:
- Enemy family pool.
- Boss pool.
- Biome pool.
- Faction pool.
- Expedition pool.
- Facility/production pool.
- Challenge contract pool.
- Secret/rare discovery pool.

A reward should have an intelligible provenance. Show whether it came from a boss, biome, research node, faction contract, or random drop. This supports player learning and reduces the feeling that progression is arbitrary.

---

## 9. Economy, production, and balancing

### 9.1 Avoid one universal currency

Use a small number of resource classes with distinct roles:
- **Construction materials:** buildings, walls, roads, repairs.
- **Industrial components:** towers, machines, advanced upgrades.
- **Energy:** power budget and active abilities.
- **Food/biomass:** residents, creatures, bio-production.
- **Research data:** unlocks and experiments.
- **Salvage:** recovered from battle and exploration.
- **Rare regional materials:** specialized recipes and modules.

A separate soft currency can simplify trading, but should not replace all material flows.

### 9.2 Throughput is a balancing axis

A factory's output should be constrained by:
- Input availability.
- Machine speed.
- Power supply.
- Transport throughput.
- Storage capacity.
- Labor or automation level.
- Environmental conditions.
- Damage and maintenance.

This creates meaningful city planning without needing arbitrary build caps everywhere.

### 9.3 Defensive economy trade-offs

A tower that generates resources should have a real opportunity cost. It may:
- Occupy a valuable firing position.
- Consume power.
- Need protection.
- Produce less than a dedicated factory.
- Require a nearby logistics connection.
- Be vulnerable to raiders.

The player should be able to make a defensible choice between immediate combat strength and future economic growth.

### 9.4 Prestige and long-term progression

Prestige should unlock new decision spaces, not erase all meaningful history. Possible reset scopes:
- A temporary expedition run resets its boons and carried loot.
- A regional campaign reset can regenerate enemy pressure while retaining the homebase.
- A prestige tier can unlock new building families or automation capabilities.
- A high-level era can introduce new enemy rules, resource types, or map dimensions.

Always communicate exactly what resets, what persists, and what is gained.

---

## 10. Difficulty director and pacing

Use a RimWorld-like storyteller concept combined with explicit wave scheduling.

The director can consider:
- Current homebase health.
- Recent breaches and losses.
- Defensive strength and tower composition.
- Resource reserves and production stability.
- Number of active map fronts.
- Player-selected difficulty.
- Time since last major event.
- Recent rewards and recovery opportunities.

The director should select from designed event templates and budgets. It should not secretly hard-counter a player's build every time the player becomes strong.

### Suggested pressure rhythm

1. **Signal:** scouting reveals an incoming threat or environmental change.
2. **Preparation:** player builds, repairs, crafts, reroutes, or reallocates.
3. **Engagement:** waves attack and secondary objectives appear.
4. **Resolution:** rewards, damage, salvage, and map-state changes are applied.
5. **Recovery/expansion:** player repairs, researches, explores, or opens another connected map.

Endless mode can vary the duration and intensity of these phases. It should include periods of lower pressure so the city can grow and the player can interact with production systems.

---

## 11. Player-facing interface and information design

The game will have many interacting systems. UI clarity is a core technical requirement, not a polish task.

### 11.1 Strategic overview
- Show connected map nodes, threat direction, ownership, resources, and travel/logistics links.
- Use icons and concise labels for map categories.
- Show which maps are active, dormant, contested, or undiscovered.
- Let players compare resource and threat profiles before expanding.

### 11.2 Tactical track interface
- Show enemy route, predicted travel time, homebase destination, and path changes.
- Show tower range, target priority, damage type, status effects, and line of sight.
- Preview construction legality and the route after placement.
- Show wave composition and special enemy traits before they arrive where possible.
- Provide combat logs and damage attribution for advanced players.

### 11.3 City and factory interface
- Show production inputs, outputs, throughput, power draw, storage, and bottlenecks.
- Use overlays for power, transport, threat, pollution, and service coverage.
- Allow a building to be inspected without opening a maze of nested menus.
- Offer quick actions for repair, upgrade, assign worker, and configure recipe.
- Provide a blueprint placement preview and a way to compare variants.

### 11.4 Build and loot interface
- Filter by role, damage type, tags, rarity, source, and compatibility.
- Show exact module effects and stacking rules.
- Compare current and proposed loadouts.
- Explain synergies in plain language.
- Preserve saved blueprints and loadout history.

---

## 12. Development roadmap and minimum viable sequence

The project is broad enough that building all systems simultaneously would create high integration risk. A staged implementation is recommended.

### Phase 1 — Prove the defense loop
- One homebase.
- One fixed track.
- A small tower roster with distinct roles.
- A small enemy roster with clear counters.
- Wave director and round economy.
- Base health, damage, defeat, and recovery.
- Deterministic combat tests and route tests.

**Exit criteria:** a complete, replayable defense loop with understandable balance and no major pathing/combat inconsistencies.

### Phase 2 — Add maze maps and connected map graph
- Grid-based maze map.
- Placement validation and route preview.
- Multiple map nodes connected by roads or gates.
- Strategic zoom and tactical zoom.
- Map persistence.

**Exit criteria:** players can move between maps, build a maze, and preserve topology changes across save/load.

### Phase 3 — Add city production
- A small set of buildings: mine, power plant, factory, storage, repair depot, research lab.
- Resource inputs and outputs.
- Power and transport constraints.
- Construction and repair.
- Basic worker or crew assignments.

**Exit criteria:** city production materially supports defense and defense materially supports city production.

### Phase 4 — Add modular homebase and buildcraft
- Homebase modules.
- Tower upgrades and blueprints.
- Damage types and resistances.
- Active abilities.
- Contextual loot pools.

**Exit criteria:** multiple viable defensive builds exist and can be compared through telemetry.

### Phase 5 — Add expeditions, roguelite rewards, and exploration
- Procedural map templates.
- Biome resources and hazards.
- Boons, relics, artifacts, and crafting recipes.
- Boss encounters and expedition extraction.
- Persistent discoveries.

**Exit criteria:** expeditions create useful long-term rewards without replacing the city or main defense loop.

### Phase 6 — Add ecology and storyteller
- Creature behavior modules.
- Population and habitat simulation.
- Faction relationships.
- Event director.
- Ecological changes that affect resources and threats.

**Exit criteria:** local ecology produces observable, coherent behavior and does not overwhelm simulation performance.

### Phase 7 — Add automation and advanced logistics
- Conveyor and pipe networks.
- Trains/vehicles.
- Blueprint copying.
- Scriptable automation with permissions and inspectable logs.
- Offline production with caps.

**Exit criteria:** automation reduces repetitive management without hiding important failures or making the game play itself before the player understands the systems.

### Phase 8 — Endless scale and community maps
- Procedural region generation.
- Infinite frontier expansion.
- Challenge contracts.
- Map editor and validation.
- Long-run performance and save migration tests.

**Exit criteria:** world expansion remains performant and new regions are meaningfully different rather than just larger numbers.

---

## 13. Risks, design questions, and unresolved decisions

This document intentionally does not resolve every design choice. The following questions should be answered through prototypes and playtests.

### Spatial design
- How much of the main track can the player modify?
- Can towers block paths, or are some tower foundations non-blocking?
- Are roads also enemy routes, or do enemies use separate paths?
- How are flying, burrowing, climbing, and teleporting enemies represented?
- Is terrain deformation a core mechanic or an expedition-only feature?

### City simulation
- Are residents individually simulated or mostly role-based?
- How much upkeep should buildings require?
- Can production continue during a siege?
- Can enemies destroy logistics lines, and how quickly can they be repaired?
- How many active districts should be simulated at full fidelity?

### Combat
- Is the player directly controlling a commander, or primarily issuing strategic orders?
- Do friendly minions fight automatically, follow lanes, or receive tactical commands?
- Can towers target structures and infrastructure as well as enemies?
- How many status effects can stack, and which are mutually exclusive?

### Roguelite progression
- Are boons temporary per expedition, per siege, or per campaign chapter?
- Can rare relics permanently alter the homebase?
- Should the player be able to reroll rewards, and what resource should that cost?
- How do item pools avoid repetitive or invalid combinations?

### Endless progression
- Does the world expand horizontally through new regions, vertically through deeper layers, or both?
- How does enemy scaling avoid making old towers obsolete?
- Does prestige introduce new mechanics or mostly larger numerical ranges?
- What is the long-term purpose of exploring a map after its resources are depleted?

### Ecology
- How much creature behavior should be simulated outside active maps?
- Can the player meaningfully protect or restore an ecosystem?
- Are some creatures neutral, beneficial, or domesticated?
- How do ecological systems remain understandable when many species interact?

### Automation
- Is automation configured through simple rules, node graphs, or a scripting language?
- Can automation issue construction commands, or only operate existing systems?
- How does the player inspect why a script made a decision?
- What permissions prevent automation from consuming reserved resources or dismantling critical defenses?

---

## 14. Recommended prototype experiments

Before committing to the full architecture, build small experiments that answer the highest-risk questions.

1. **Maze-vs-fixed-track prototype:** compare player comprehension, path exploits, and tactical variety.
2. **Multi-map zoom prototype:** test whether a world graph and seamless zoom are navigable and understandable.
3. **Main-track breach prototype:** test whether minions attacking a persistent homebase creates compelling pressure or becomes a repair chore.
4. **Tower synergy prototype:** test a small tag-based interaction system with 10–15 modules.
5. **Factory-throughput prototype:** test whether visible belts, storage, and power constraints are fun at small scale.
6. **Ecology prototype:** simulate three prey species, two predators, one scavenger, and one resource patch; measure whether behavior is legible.
7. **Storyteller prototype:** compare fixed wave schedules with a budgeted adaptive director.
8. **Automation prototype:** let players automate one mature production line and inspect every decision.
9. **Offline progression prototype:** test bounded production, storage overflow, and power failure while away.
10. **Long-run performance prototype:** stress-test thousands of entities across active and dormant maps.

Each experiment should have a written hypothesis, a measurable success criterion, a known failure condition, and a record of observed results. Do not treat a prototype that merely runs as evidence that the system is fun or scalable.

---

## 15. Synthesis: the strongest combined design

A coherent version of this game could work as follows:

The player begins with a small homebase on a clearly defined main track. Enemies approach along the track in readable waves. The player places a handful of towers, traps, and support structures, learning the Bloons-style combat language. The track has enough editable space to allow limited maze construction, borrowing Desktop Tower Defense's spatial puzzle.

Between waves, the player expands the settlement. A mine produces raw materials, a power plant supports the defenses, a factory creates ammunition and modules, and a repair depot maintains the homebase. Production is visible and spatially connected, drawing from Satisfactory and Create. Residents and specialists improve the city, while a storyteller introduces raids, weather, trade, discoveries, and faction events in a controlled rhythm inspired by RimWorld.

The player then opens a nearby map node. It may be a resource district, a cave, a forest, a ruined industrial site, or a new track. Each map has a distinct terrain and ecological profile. The player can explore it, build an outpost, establish transport, and connect it back to the city. The world map becomes a network of useful places rather than a menu of disconnected levels.

Expeditions provide roguelite rewards. The player chooses boons, discovers artifacts, crafts modules, and builds synergies inspired by Isaac and Hades. Procedural regions and resource discoveries provide the sense of exploration found in No Man's Sky and Astroneer. The ecology can create emergent interactions: predators hunt prey, creatures avoid threats, scavengers seek remains, and some species can disrupt or assist the player's operations, using Rain World as a behavioral reference.

As the settlement grows, the homebase becomes modular. It can be configured for shields, artillery, logistics, command, repair, or specialized damage types. The player saves defensive blueprints and can switch configurations for different threats, using The Perfect Tower II's modular buildcraft as a foundation. The research system expands into multiple domains, while automation gradually takes over repetitive production and maintenance.

The main track never becomes irrelevant. It remains the central strategic pressure that gives the city a reason to exist. But the player is no longer confined to a single arena: the track is the heart of a growing network of maps, production sites, ecological regions, and defensive fronts.

The result is not simply a tower defense game with a city attached. It is a **persistent strategy sandbox in which tower defense is the primary conflict-resolution language, city building is the long-term preparation layer, exploration expands the available world, and automation converts accumulated understanding into scale**.

---

## 16. Reference notes and source links

These sources support the factual descriptions of the reference games and their publicly documented mechanics. Some design interpretations and all proposed integrations are original synthesis rather than claims made by the source games.

### Primary and high-value references

- Desktop Tower Defense / maze-defense overview: https://compendium.tallmove.com/mechanics/tower-defence
- The Perfect Tower II official site: https://www.perfecttower2.com/
- The Perfect Tower II developer page: https://www.fs-studios.com/games/the-perfect-tower-2
- The Perfect Tower II wiki — modules: https://wiki.perfecttower2.com/Modules
- The Perfect Tower II wiki — main page: https://wiki.perfecttower2.com/Main_Page
- Bloons TD 6 reference document (community-maintained technical overview; verify details against current game versions): https://github.com/roger765/Monkey-Bloons-Tower-Defence/blob/main/BTD6-REFERENCE.md
- Infinitode 2 official press kit: https://infinitode.prineside.com/?m=press_kit_en
- Infinitode 2 Steam page: https://store.steampowered.com/app/937310/Infinitode_2Infinite_Tower_Defense/
- Deadlock lanes and troopers: https://deadlock.io/en/mechanics/lanes-and-troopers
- Deadlock guardians: https://www.deadlock.io/en/mechanics/guardians
- Supercell support — Builders and Builder's Huts: https://support.supercell.com/clash-of-clans/en/articles/builders-4.html
- Supercell support — Builder Base: https://support.supercell.com/clash-of-clans/en/articles/builder-base-the-basics-2.html
- Satisfactory Wiki — systems and logistics: https://satisfactory.wiki.gg/wiki/Satisfactory_wiki
- RimWorld Console Edition — storyteller systems: https://rimworld.double11.com/features
- No Man's Sky official site: https://www.nomanssky.com/about/
- Minecraft Create mod overview: https://www.curseforge.com/minecraft/mc-mods/create
- Rain World creature behavior and ecosystem design (Unity developer article): https://unity.com/blog/exploring-procedural-design-rain-world
- The Binding of Isaac: Rebirth — item pools: https://bindingofisaacrebirth.wiki.gg/wiki/Item_pool
- Cookie Clicker production systems reference: https://teemo.dev/game-design/cookie-clicker/systems/buildings-and-cps-reference/

### Reference limitations

- The exact mechanics and balance of live-service games can change. Treat game-specific values and patch-sensitive behavior as version-dependent.
- Some references are community-maintained wikis or technical summaries, not primary developer documentation.
- Nubbies Number Factory is included as a provisional inspiration because publicly accessible technical documentation is limited; its proposed role should be validated against direct gameplay observation.
- Fortnite references here are focused on *Save the World*-style base defense and traps; Battle Royale construction is a separate inspiration for rapid spatial building, not the primary model.
- This document deliberately avoids copying exact protected tower rosters, item names, characters, maps, art direction, or proprietary formulas. It extracts general design patterns and proposes original combinations.

---

# Addendum A — Deadlock match-state, persistent homebase expeditions, Rust-inspired settlement founding, and Secure Shell integration

**Research snapshot:** October 31, 2026  
**Purpose:** Extend the original design with a deeper analysis of Deadlock's changing match state, high-level coaching perspectives, expedition-based homebase founding, persistent world saves, and the intended Secure Shell platform boundary.

> **Precedence note:** This addendum supersedes any older or simplified Deadlock timing, lane-count, Mid-Boss, Rejuvenator, or comeback-mechanic statements elsewhere in this document. Deadlock is an actively updated game; exact timers and values below are patch snapshots, not constants to hard-code into the proposed game.

## A1. Evidence method: distinguish rules, measured outcomes, and coaching advice

Deadlock is useful because its game state changes in several interacting dimensions. It is not enough to study the match clock or the order of objectives. A match evolves through lane pressure, resource acquisition, contested map events, item power spikes, player availability, structure vulnerability, and the ability to convert a temporary advantage into permanent map control.

Three evidence classes must be kept separate:

1. **Rules and patch facts:** mechanics documented by Valve's in-game guide or patch notes. These can be implemented as game rules, but must be versioned.
2. **Measured match observations:** statistics such as average match length or the average time of the first major objective. These are samples from a particular period and matchmaking population, not guaranteed schedules.
3. **Coach/player decision principles:** heuristics used by high-level players to decide when to farm, push, rotate, group, contest, or disengage. These are contextual policies, not fixed engine rules.

This separation matters. For example, a scheduled objective may spawn at a known time, but a team should not automatically contest it if doing so abandons a large wave, exposes a structure, or gives the opponent a better trade elsewhere.

### A1.1 Deathy: diagnose the player's mental model, not only their mechanics

Deathy's public coaching profile identifies him as a verified Deadlock coach, full-time content creator, and former high-ranked competitive player. The profile documents more than 25 completed coaching sessions. Student reviews describe a method centered on asking the player to explain what they believe is happening, then correcting inaccurate assumptions and identifying repeatable decision errors. Reviews specifically mention misconceptions about midgame strategy, role understanding, and decision-making across match phases.

His indexed *How to Navigate Deadlock's Mid-Game — 2026* material separates macro between fights, wave pushing before farming, and converting a won fight into the nearest objective. His October 8, 2026 beginner guide is especially useful as a current-version index for map movement, the Soul Urn, catch-up systems, and additional soul sources. The indexed moments are evidence of the topics covered; they are not a substitute for a full transcript of every coaching session.

**Design translation:** the game should expose enough state that a player can form and revise a mental model. It should not only display an objective marker and say “go here.” It should explain the current wave, next event, structure risk, available resources, and likely cost of leaving a position. Post-action summaries should identify which assumptions were correct or incorrect.

### A1.2 POSHYPOP: competitive team coordination, macro priorities, and closing a lead

POSHYPOP's public coaching profile records a history as a professional player, Rank 1 NA, eight consecutive Deadlock Fight Night championships with Melee Creeps, a first LAN victory, and a subsequent transition into coaching. The current profile records him as Head Coach of Melee Creeps from July 2026. Publicly indexed reviews describe VOD review, objective approach, shot-calling/IGL considerations, macro, how to preserve a lead, and a midgame concept described as “half Mid-Boss.”

His *Deadlock Coaching Session on Midgame Macro as Pick* video dates to October 20, 2025. It is valuable as a coaching example, but predates the current three-lane map and several major objective changes. It should be used for the reasoning patterns of coordinated midgame play, not for current route timings or old lane structure.

**Design translation:** a multi-unit settlement should have a coordination layer. It needs to know who is assigned to hold a route, who can safely leave, what capability is ready, what objective is being prepared, and which structure or resource will be lost if the group rotates. A commander's or manager's job is not to issue every action; it is to coordinate units with different roles and readiness states.

### A1.3 Midknight: teach by match phase, role, and VOD review

Midknight's *Everything I've Learned From 1 Year of Coaching in Deadlock* (September 8, 2025) is structured around laning mistakes, mid/late game, and general principles. His July 29, 2026 *How to Play Spirit Carry* role guide is more current and separates role fundamentals, laning, midgame, and late game. The publicly indexed video descriptions identify his coaching and VOD-review background, but the underlying videos are not full-text transcripts in this research set.

**Design translation:** the game should teach both general rules and role-specific responsibilities. An artillery crew, scout, engineer, carrier, repair team, or mobile defender should receive different advice because their position and contribution differ. The same event can be correct for one role and a mistake for another.

### A1.4 Research limitations

This research uses current public game mechanics pages, the October 30, 2026 patch record, public coaching profiles/reviews, and indexed creator-video chapters. It does **not** claim to have exhaustively watched every stream or recovered complete transcripts from Deathy, POSHYPOP, or Midknight. The coach section therefore identifies documented teaching emphases and translates them into proposed mechanics; it does not fabricate quotations or attribute unverified build orders to the creators.

## A2. Deadlock as a changing match-state system

The most useful model is not “early game, midgame, late game” as three fixed scripts. It is a state vector that changes as events, structures, economy, and unit availability change.

### A2.1 Match state vector

A match director or AI opponent should evaluate at least these dimensions:

| Dimension | Variables to observe | Why it changes decisions |
|---|---|---|
| Lane pressure | Wave position, wave size, push direction, time to structure, route access | Determines whether it is safe to rotate or whether a structure will be pressured |
| Economy | Earned resources, unspent resources, carried/unsecured rewards, income rate, distribution between players | A nominal lead is not the same as a usable immediate power spike |
| Map control | Structures, neutral sites, camps, transport routes, vision/knowledge, safe regions | Determines which routes and objectives can be approached safely |
| Unit readiness | Alive/downed units, health, cooldowns, ammunition, active abilities, role coverage | A numerically even team may still lack the tools for a particular engagement |
| Objective schedule | Spawn timers, warning windows, capture/contest state, reward duration | Creates short windows when map control can be converted into value |
| Structure state | Protection, health, repair, nearby friendly wave, exposed attack surfaces | Determines whether an objective can actually be damaged or captured |
| Threat information | Visible enemies, missing enemies, recent sightings, likely rotations | Absence is information; missing units should increase caution around high-value events |
| Power spikes | Purchased or unlocked upgrades, item breakpoints, technology readiness | A player or squad may be temporarily stronger even if total economy is similar |
| Comeback pressure | Relative wealth, bounties, bonus income, exposed high-value targets | A lead that is not converted into permanent objectives can be reversed |
| Time horizon | Respawn duration, event time, travel time, build/repair time | Determines whether a temporary advantage lasts long enough for a particular action |

A suitable engine representation is:

```text
MatchState
  clock
  map_revision
  lanes[]
  structures[]
  active_units[]
  downed_units[]
  objective_events[]
  neutral_sites[]
  economy_by_player[]
  economy_by_team[]
  unspent_resources[]
  unsecured_rewards[]
  active_buffs[]
  cooldown_state[]
  known_enemy_positions[]
  threat_estimates[]
  current_power_spikes[]
  next_decision_deadlines[]
```

The state vector should be recomputed as events occur, then used by a decision layer. A “phase” is a derived interpretation of this state, not the authoritative truth.

### A2.2 Current three-lane opening: collection and lane pressure

The current main Deadlock map uses three lanes, with teams beginning in a 2-2-2 distribution. The old four-lane assumptions in older guides are obsolete. Trooper waves arrive every 30 seconds, then more frequently later in the match: every 25 seconds from 20:00 and every 20 seconds from 35:00 in the current timing reference.

The early game is a repeated collection-and-positioning problem:

- Clear or contest the lane wave.
- Collect the resulting rewards rather than treating damage dealt as automatically secured income.
- Decide whether the wave should be pushed forward or held in a safer position.
- Use the interval before the next wave for a nearby camp, crate, shop, buff, or short rotation.
- Avoid leaving a wave in a position where it will pressure one's own structure.
- Watch missing enemy players because they may be moving toward a camp, another lane, or an objective.

The key lesson is that a wave is both income and positional leverage. Clearing it creates time and changes the next engagement location. It is not always best to clear as fast as possible: the important question is what the resulting position enables.

Deadlock's current soul collection model also demonstrates the difference between damage, reward generation, and reward security. Trooper rewards can include a ground pickup and a contestable airborne orb. A player who shoots a wave and immediately leaves may abandon part of the reward. The design should make this distinction legible.

**Transfer to the proposed game:** a defensive wave should create an economic and operational window. Defeating attackers might release salvage, a capture opportunity, or a short interval in which builders can repair a gate, a convoy can move, or a scout can establish a forward point. The reward should not be considered banked until it has been secured or transported.

### A2.3 Transition: scheduled objectives create coordination pressure

As the laning phase winds down, the match becomes less about maintaining one local position and more about moving between several valuable map events. Current sources place the first Soul Urn at 10:00 and every five minutes thereafter. The Unstable Rift is a separate event that appears on a random side lane at roughly seven-minute intervals, with a variation window and a short warning. Bridge power-ups and neutral sites create other timing opportunities.

The important structure is not a single fixed rotation. It is a competition between:

- The lane wave that will be lost if a player leaves.
- The objective reward if the team arrives in time.
- The enemy's likely ability to contest.
- The travel path and movement options.
- The possibility of trading a different objective on the opposite side.

A team that cannot contest one event may gain more by taking a structure, collecting a resource, or pushing another route while the opponent is committed elsewhere.

**Transfer to the proposed game:** add scheduled and event-driven world opportunities that compete for the player's attention. A rare ore bloom, traveling convoy, creature migration, weather event, siege warning, or temporary power surge should not all be automatically mandatory. Each event should have a window, opportunity cost, and possible counter-trade.

### A2.4 Midgame: map control and objective conversion

The midgame emerges when the map opens and players can rotate between lanes, neutral sites, and structures. Deadlock coaching and guides emphasize a repeating macro cycle:

1. Clear a wave that would otherwise pressure a structure.
2. Push it when it is safe and useful.
3. Use the interval before the next wave to farm a nearby camp, collect supplies, or rotate.
4. Arrive early enough to establish position around the next objective.
5. Fight only when unit count, readiness, positioning, and reward justify it.
6. After a won fight, convert the temporary advantage into a nearby permanent objective.
7. Reset, spend resources, recover, and repeat.

This is a decision cycle rather than a mandatory sequence. If the home structure is threatened, the player should defend. If an objective is uncontestable and a different trade is available, the player should not sacrifice an entire squad for a low-probability contest.

A kill or local victory should be interpreted as a temporary absence of opposing actions. It creates a time budget. The correct follow-up depends on what can be reached before the defeated force returns.

In Deadlock, objective progression also unlocks strategic capacity. Destroying Walkers grants team Flex Slots. Later structures alter the access to the base and the strength of allied troopers. A structure kill is therefore more than a payout: it changes the future capability set of the team.

**Transfer to the proposed game:** a successful defense or expedition should change the world graph or settlement capabilities. Capturing a depot could create an additional logistics connection. Securing a region might increase construction privileges. Defeating a siege engine could unlock an artillery blueprint. Protecting an industrial site could create a permanent supply link. These are persistent conversions, not only currency rewards.

### A2.5 Late game: long recovery times and irreversible objectives

Late Deadlock matches are shaped by long respawn windows, grouped fights, base access, and the need to convert a won engagement into an objective before defenders return. An October 2026 guide records illustrative respawn times of 38 seconds at 20 minutes, 70 seconds at 30 minutes, and 85 seconds at 40 minutes, with a 90-second ceiling. These are version-specific values, not a formula for this game.

The late match structure progresses through increasingly protected objectives. The enemy base requires the relevant defensive layers to be removed before the Patron can be attacked. Super Troopers and the Mid-Boss reward support the final push. A lost late fight can expose the base; a won fight can create a short window to finish a structure.

Teamfight advice also emphasizes conditions before engagement: numbers, cooldowns, position, role coverage, and an objective worth winning. Focus fire and staggered abilities create more value than six units independently choosing targets. A team that wins but fails to take an objective has not fully converted its advantage.

**Transfer to the proposed game:** late-stage threats should change the cost of failure. A lost battle may expose a homebase module, regional command facility, or transport hub. A successful defense may create an unusually long construction/repair window or permit a counter-expedition. The game can make late combat consequential without requiring a final victory screen.

### A2.6 Current October 30, 2026 patch: a concrete example of dynamic rules

The October 30, 2026 Deadlock gameplay update is especially important because it changes the value and risk profile of the Mid-Boss event:

- Mid-Boss health and per-minute health scaling increased by 20%.
- Resistance reductions are only half as effective against it.
- Its roar now occurs at 25% health rather than 50%.
- Its bounty fell from 3,000 (+50/min) to 1,500 (+25/min).
- The Rejuvenator now drops as three crystals placed around the pit rather than one central crystal.
- Each crystal is broken with one heavy melee and grants one team Rejuvenator; all three together preserve the total three rewards.
- Breaking each crystal now grants a full heal and a personal bounty, and the crystal drop time increased from six to 7.5 seconds.
- Haunt rewards and difficulty rose; Haunted Soul secure timing became slower at baseline but can accelerate for the team behind.
- Non-hero-source comeback gold increased from a 26% maximum to 30% at a roughly 20% net-worth deficit, and the two poorest players also receive extra tick-soul benefit.

This alters the event's tactical grammar. The boss is harder and less directly lucrative, while the reward phase becomes spatially distributed. Teams must decide who clears the boss, who controls the pit, who can contest the crystals, and whether to split or protect the reward collectors. The game did not merely increase a number; it changed the sequence of post-boss decisions.

**Design application:** world events should be data-driven and versioned. A boss may change from one dropped reward to several scattered caches, forcing a different post-fight formation. A patch-like world modifier could alter the reward's spatial layout, defense requirements, or catch-up support without changing the entire combat system.

## A3. Translate Deadlock's match dynamics into a persistent tower-defense world

The game should borrow the decision principles, not the MOBA's exact six-player structure or its hero combat. The equivalent systems can be expressed in a city-builder's language:

| Deadlock concept | Proposed game equivalent |
|---|---|
| Lane wave | Enemy convoy/minion column on a route |
| Trooper wave push | Friendly militia, drones, or escort convoy advancing the frontline |
| Souls | Salvage, materials, data, energy, or secured supply crates |
| Contested airborne orb | Exposed reward that must be collected, carried, or defended |
| Neutral camp | Local hazard site, creature den, abandoned facility, or resource pocket |
| Soul Urn | Timed high-value convoy, relic, or regional delivery event |
| Unstable Rift | Temporary hazard/reward zone with a capture or containment window |
| Guardian/Walker | Outer and inner district defenses or enemy route anchors |
| Flex Slot | Permanent additional building/module capability |
| Mid-Boss | Regional siege organism, command engine, or dangerous neutral objective |
| Rejuvenator | Temporary reinforcement/respawn/repair reserve for the next push |
| Respawn timer | Time before an enemy raid group or rival faction can act again |
| Backdoor protection | Objective resistance unless a friendly escort/wave establishes proximity |
| Comeback souls | Adaptive recovery resources for a settlement that has fallen behind |

### A3.1 Dynamic action priorities

The game should compute candidate actions and their costs instead of executing a rigid script. A possible priority evaluation:

1. Prevent an imminent critical breach or protect a structure whose loss disconnects the world.
2. Respond to a scheduled event if its reward is valuable and the arrival window is feasible.
3. Convert a recent win into a nearby objective before the opponent recovers.
4. Secure a wave reward or resource packet before it expires or is stolen.
5. Push a route if it creates a safe period for construction, repair, or extraction.
6. Collect nearby neutral resources when doing so does not sacrifice a higher-value wave or event.
7. Recover, resupply, spend earned resources, and reassign roles.

The player may override this priority. The UI should display the expected opportunity cost: for example, “Leaving this route now risks one wave and exposes Gate B, but allows the convoy to reach the quarry before its 40-second departure.”

### A3.2 State-aware “pressure windows”

Rather than fixed rounds alone, define **pressure windows**. A pressure window opens when a force is defeated, an enemy structure is disabled, a wave is cleared, a boss is interrupted, or an event is captured. It has an estimated duration based on enemy travel time, reinforcement arrival, repair capacity, and active objectives.

```text
PressureWindow
  window_id
  world_id
  origin_event
  opened_at_tick
  estimated_close_tick
  enemy_recovery_estimate
  safe_routes[]
  exposed_objectives[]
  candidate_actions[]
  confidence
```

This system makes timing consequential without tying it to a single match clock. A player can see that the window is likely to last long enough to repair a wall or establish a forward claim, but not long enough to build a complete factory.

### A3.3 Catch-up that preserves strategy

Deadlock's comeback systems are a useful example of preventing an early lead from becoming automatically irreversible. The proposed game can provide catch-up resources without simply inflating every output:

- Lost districts may expose salvage caches.
- The two least-developed outposts may receive emergency supply contracts.
- A besieged settlement may gain a temporary evacuation or repair bonus.
- A weaker faction may receive migration or trade opportunities.
- A player behind in research may discover lower-tier technologies that remain useful.

Catch-up should be transparent and should not erase the consequences of bad decisions. It should create a new path to recovery, not secretly equalize every state.

## A4. Rust-inspired runs that found new homebases

The proposal should distinguish a **run** from the lifetime of a **world**.

A run is a bounded expedition, raid, survey, resource campaign, or settlement-founding operation. A world is the persistent container in which the homebase network, maps, factions, production, ecology, and history continue to exist. A run can conclude successfully or unsuccessfully; the world does not need to conclude.

### A4.1 Founding expedition loop

A homebase-founding run can have the following structure:

1. **Depart:** choose a transport, crew, equipment, construction kit, supplies, and a destination region from an existing homebase.
2. **Survey:** inspect candidate locations for resources, elevation, choke points, hazards, water/energy access, creature activity, and routes back to existing territory.
3. **Claim:** deploy a claim core or founding charter. This creates a new base identity and reserves a build/management area under the world's ownership rules.
4. **Establish:** build minimum shelter, storage, power, communications, and a defensive perimeter.
5. **Survive the founding window:** defend the site while local threats, creatures, weather, and hostile factions react to the new presence.
6. **Bootstrap:** establish at least one repeatable supply chain or local resource source.
7. **Connect or specialize:** connect a road, rail, power, data, or supply route to an existing base, or configure the location as a deliberately isolated outpost.
8. **Commit:** register the new base in the world's Homebase Registry and save its full state.
9. **Return or switch focus:** the player can leave it, revisit it, expand it later, or launch another founding run elsewhere.

The run should provide tension and meaningful risk, but it should not delete the homebase simply because the player exits the session. The run is an operation within a persistent world, not a wipe of the world.

### A4.2 Rust's Tool Cupboard as a claim-and-upkeep reference

Rust's Tool Cupboard provides a useful spatial ownership model. It establishes building privilege in a radius, tracks authorized players, and is tied to upkeep that prevents structural decay. Separate disconnected buildings generally require their own claim/upkeep object. Rust's 2026 updates also demonstrate that upkeep can vary with authorization/group size.

The proposed game can translate these ideas into a **Claim Core** or **Homebase Charter**:

- Establishes a base identity and the local construction/management radius.
- Defines who can build, dismantle, configure, or automate structures.
- Supports permission tiers for visitors, crew, faction allies, and automation agents.
- Maintains an upkeep buffer based on structural complexity, defensive systems, and logistics burden.
- Supports local boundaries, gates, and external defenses.
- Can be damaged, disabled, captured, or relocated under world rules.

Do not copy Rust's offline decay as the default. The user requirement is that worlds persist and can be resumed. A stored base must not be silently destroyed while the player is away. Upkeep should normally be evaluated in simulated world time only while the world is active, or through an explicitly configured bounded catch-up system. Any harsher decay/raid behavior should be an opt-in server/world ruleset.

### A4.3 Base instances versus blueprints

A **base instance** is a living object in a particular world. It contains current damage, inventory, workers, production queues, power, defenses, local topology, and relationships.

A **base blueprint** is a reusable design description. It may contain a construction layout, machine placements, routing plan, module loadout, and required materials, but it should not overwrite the state of an already founded base.

These must be separate data types. A player can save a blueprint from an existing base, found a new base from that blueprint, then modify the new instance independently.

### A4.4 Homebase Registry

```text
HomebaseRecord
  base_id
  world_id
  display_name
  region_id
  map_node_id
  claim_core_id
  founding_run_id
  founded_at_tick
  last_active_tick
  topology_revision
  structure_ids[]
  resident_and_crew_ids[]
  inventory_reference
  production_queue_reference
  power_network_reference
  logistics_network_reference
  defensive_state
  local_threat_state
  access_policy
  upkeep_buffer
  supply_connections[]
  activity_mode
  save_revision
```

A world can contain multiple homebases. The player may have one active focus at a time, but other bases remain in the registry and can be inspected, visited, or simulated at reduced fidelity.

### A4.5 Multiple bases should have different jobs

Avoid making every base a complete copy of the first. Give the player reasons to establish specialized settlements:

- Main homebase: command, storage, research, and central defense.
- Mining base: extraction and ore refinement.
- Rail junction: logistics, transfer, and repair.
- Forward fort: defensive staging and route control.
- Research station: rare materials, anomalies, and experiments.
- Agricultural/ecological reserve: food, biomass, and species management.
- Expedition camp: temporary deployment and remote recovery.

The player can still create general-purpose bases; specialization is a strategic incentive, not a mandatory class system.

## A5. Persistent worlds and resumable simulation

The world is the durable unit of continuity. A match/run/session is a temporary activity inside it.

### A5.1 World lifecycle

```text
World
  world_id
  world_seed
  schema_version
  content_version
  simulation_tick
  world_clock
  owner_and_access_policy
  map_graph
  homebase_registry
  faction_state
  ecological_state
  economy_state
  research_state
  active_run_registry
  event_history_cursor
  snapshot_revision
  save_status
```

The game should support several world records per account/profile. Each world should have its own independent save lifecycle, seed, settings, and history. Resuming a world should restore the exact strategic state, not merely reload the player's last camera position or an approximate base layout.

### A5.2 What must be persisted

At minimum, save:

- Map graph and map generation seeds.
- Terrain/topology revisions and player construction.
- Structure and entity identities.
- Homebase Registry and all base instances.
- Resources, inventories, reservations, and storage contents.
- Production queues and machine state.
- Power, transport, and automation configuration.
- Research, upgrades, modules, loot, and blueprints.
- Residents, factions, creature populations, and ecological aggregates.
- Active expedition/run state, objectives, route, and carried supplies.
- Wave director, objective timers, and world event schedule.
- RNG state or deterministic event seed state.
- Simulation tick, event sequence, save revision, and schema version.

Transient visual particles and reconstructable UI state need not be saved as authoritative world data.

### A5.3 Snapshot plus journal

A robust persistence model is a periodic full snapshot plus an ordered journal of state-changing events since that snapshot.

- **Snapshot:** a consistent serialized view of the authoritative world at tick N.
- **Journal:** ordered domain events after tick N.
- **Checkpoint:** a durable point that allows recovery without replaying the entire world history.
- **Migration:** explicit transformation from one schema/content version to another.

On resume, load the most recent valid snapshot, replay the ordered journal, verify the resulting revision, then reopen simulation. The journal should have bounded retention/compaction so a world that lives for years does not require replaying every historic event on every launch.

### A5.4 Offline behavior and catch-up

The default should be **pause-on-unload**: when the player closes a world, its world clock and active threats stop. This makes resumability reliable and prevents offline punishment from undermining a persistent sandbox.

A separate opt-in mode can allow bounded catch-up:

- Production can advance up to a configured duration.
- Storage overflow is recorded and visible.
- Power/fuel constraints continue to apply.
- Ecology can advance at regional aggregate level.
- No irreversible raid, base destruction, or player-character death should occur while the world is unloaded unless the player explicitly enabled that world rule.

For online shared worlds, offline behavior is a distinct server policy and should be configurable per world. It must not be conflated with local save semantics.

### A5.5 Infinite duration is not infinite simulation cost

A world can be conceptually endless while using bounded runtime resources:

- Active map: full entity simulation.
- Nearby map: lower-frequency updates.
- Distant region: aggregate populations, production, and threat statistics.
- Dormant region: stored state and deterministic re-instantiation.
- Unloaded world: paused by default.

World age and region count should not require every creature, projectile, item, or conveyor packet to remain a live runtime object.

## A6. Secure Shell as the platform boundary

The user has identified the repository [alacripose/secure-shell](https://github.com/alacripose/secure-shell) as the intended source of:

1. Backend server architecture.
2. Frontend game UI.
3. A package-streamer format.

This document treats those as user-supplied project requirements. The repository itself has **not yet been inspected**, so this section is an integration proposal, not a claim about Secure Shell's existing modules, protocols, package schemas, or implementation quality. A GitHub connection has been suggested so the repository can be examined directly once connected.

### A6.1 Boundary principle

Secure Shell should provide the platform foundation; the game should provide domain-specific simulation services. Do not duplicate the server, UI, or streaming foundations inside the game if Secure Shell already supplies them.

The game-specific backend should expose typed domain operations such as:

- Create/load/save world.
- Resume/pause world.
- Start/restore/resolve expedition run.
- Found/inspect/rename/archive homebase.
- Place/remove/upgrade structure.
- Assign unit or crew role.
- Configure tower, module, or automation.
- Query world/map/region state.
- Subscribe to world-state changes.
- Retrieve snapshots and replay recent event history.

The frontend should issue commands and render authoritative results. It should not independently decide combat outcomes, award loot, or commit resource transactions.

### A6.2 Suggested message categories for the package-streamer boundary

The actual Secure Shell streamer/package contract must be inspected before adopting field names or framing. The game should nevertheless define clear semantic message categories that can be mapped onto the existing format:

| Message category | Use |
|---|---|
| WorldManifest | World ID, schema/content version, world settings, save revision |
| WorldSnapshot | Consistent initial state for a new connection or resume |
| WorldDelta | State changes after a known sequence/tick |
| MapTopologyDelta | Terrain, path, structure, and connection changes |
| EntityDelta | Entity creation, update, and removal |
| EconomyDelta | Resource balances, reservations, production, storage |
| ObjectiveDelta | Waves, pressure windows, timed events, and goals |
| HomebaseRegistryDelta | New, modified, captured, archived, or visited bases |
| RunState | Expedition lifecycle, current stage, results, and carried inventory |
| PlayerCommand | A requested action from the client; subject to server validation |
| EventFeed | Human-readable and machine-readable world events |
| SimulationClock | Authoritative world tick and pause/resume state |
| SaveStatus | Checkpoint, durable-write confirmation, and recovery state |

For reconnect support, messages need an ordering model. The implementation may use the Secure Shell format's existing envelope, but the game-level semantics should include stable world ID, session or connection ID, ordered sequence/tick information, message type, schema version, and a payload. Chunking, compression, checksums, acknowledgements, backpressure, and resume tokens should be handled by the transport/package layer rather than reinvented ad hoc in each gameplay system.

### A6.3 Server-authoritative simulation

The backend should own:

- World clock and deterministic tick.
- Pathfinding and map topology revisions.
- Combat resolution.
- Resource creation, collection, and spending.
- Production, power, and logistics state.
- AI decisions and faction/ecology updates.
- Run and homebase founding transactions.
- Save/checkpoint state.

The frontend should own presentation concerns:

- Camera, zoom, layout, and visual interpolation.
- Input mapping and selection.
- Local panels, filters, tooltips, and visual overlays.
- Command composition and previews.
- Streaming presentation and user feedback.

The client may preview a building placement or route, but the server validates it against the authoritative map, permissions, resources, and topology revision before committing it.

### A6.4 Commands, events, and idempotency

Use a clear distinction:

- A **command** asks the world to do something.
- An **event** records something that the authoritative simulation accepted and did.
- A **snapshot** describes the resulting world state at a known revision.

Example:

```text
Command: FoundHomebase
  world_id
  expedition_run_id
  candidate_region_id
  claim_core_blueprint_id
  expected_world_revision
  idempotency_key

Events on success:
  ClaimSiteValidated
  ClaimCorePlaced
  HomebaseFounded
  HomebaseRegistered
  FoundingRunAdvanced
```

Use idempotency keys for commands that may be retried after a disconnected stream. A reconnect must not found the same base twice, spend the same resource packet twice, or create duplicate structures because an acknowledgement was lost.

### A6.5 Save consistency

A save should correspond to a consistent tick/revision boundary. Do not serialize half of a combat transaction and half of a resource transaction. The backend should either checkpoint a world after the tick commits or use a transactional write strategy that guarantees a consistent snapshot.

### A6.6 What must wait for repository inspection

The following cannot be specified accurately until Secure Shell's actual source and package format are reviewed:

- Existing server lifecycle and process model.
- Whether the stream is framed, chunked, message-oriented, or file-oriented.
- Package manifest and metadata schema.
- Frontend UI framework and component lifecycle.
- Serialization format and versioning conventions.
- Existing authentication/authorization boundaries.
- Whether multiplayer, remote administration, or multiple concurrent world sessions are already supported.
- How the game should register domain plugins or packages.

The integration goal is to adapt the game to Secure Shell's real contracts, not create a parallel architecture based on guesses.

## A7. Revised long-running campaign model

The game should distinguish at least four nested lifetimes:

| Layer | Lifetime | Example |
|---|---|---|
| World | Persistent; can remain open-ended | A named generated world with its map graph, factions, ecology, and base registry |
| Homebase | Persistent world object | Main city, mining base, rail junction, or frontier fort |
| Run/expedition | Bounded activity within a world | Surveying and founding a new base, retrieving a relic, clearing a siege site |
| Encounter/round | Short simulation segment | Enemy wave, defense event, boss encounter, convoy ambush |

A world can contain many completed and active runs. A run can end without ending the world. A new homebase can be founded from a run and stored as a separate first-class object. The player can then return to any base, launch another expedition, or continue the main defense.

This is a stronger fit for the requested open-ended design than treating “run” as a full roguelike reset. The roguelite structure can still exist within each run—temporary boons, loot, item synergies, and risky choices—but successful discoveries can be committed to the persistent world through blueprints, research, resources, and new settlements.

## A8. New prototype tests

| Prototype | Hypothesis | Required observation |
|---|---|---|
| Deadlock-style wave window | Clearing a wave creates useful time for a second action | Measure whether the player can predict the safe window and choose between repair, farm, rotate, or push |
| Objective trade | Two simultaneous opportunities create real prioritization | Compare decisions when the player cannot contest both events |
| Power-spike readiness | Unlock thresholds change when an expedition should begin | Track purchases/upgrades and whether timing matters more than total resource count |
| Multi-base founding | A successful run creates a useful permanent settlement | Verify that the new base is revisitable and has independent state |
| Base blueprint vs instance | A layout can be reused without overwriting a live base | Modify one instance and ensure the blueprint and other instances remain distinct |
| Claim-core permissions | Territory and access rules are legible | Test build authorization, automation permissions, and separate disconnected claims |
| Persistent resume | A world resumes at its last committed state | Close/reopen at multiple save boundaries; verify no duplicated rewards or lost events |
| Pause-on-unload | Offline time does not destroy a base | Compare state before unload and after resume |
| Bounded catch-up | Optional production simulation remains predictable | Verify overflow, energy limits, and resource reservations |
| Stream reconnect | Client can resume after losing the connection | Reconcile snapshot revision, event sequence, and idempotent command retry |
| Secure Shell boundary | Game logic can be hosted without duplicating platform UI/server facilities | Confirm actual repository APIs and package-streamer contracts before implementation |

## A9. Revised synthesis

The game is a persistent network of worlds and homebases, not one campaign that must eventually end. The player begins from a primary settlement and defends a central route, but can launch bounded expeditions into connected regions. Some expeditions return with resources or knowledge; others establish entirely new homebases. Each successful founding operation creates a distinct base instance in the world's registry, with its own terrain, structures, crews, inventory, production, defenses, and history.

Deadlock contributes the idea that the state between fights matters as much as the fight itself. Waves create time windows. Resource collection is not the same as resource security. A won engagement creates a temporary opportunity that must be converted into a structure, route, supply connection, or objective. High-level coaching emphasizes understanding the decision context, recognizing when to leave a lane, coordinating roles, and turning a lead into durable advantages. These concepts become the game's pressure-window and objective-conversion systems.

Rust contributes a base-claim and territory grammar: a central claim object, local build privileges, permissions, upkeep, and the tension of defending a physical settlement. The adaptation should not punish a player by silently decaying a world while it is closed. Instead, each world saves its authoritative state and resumes it when loaded, with optional and explicit catch-up rules.

Secure Shell is intended to provide the server architecture, UI foundation, and package-streamer format. The game should integrate through those real interfaces once the repository is inspectable. The backend remains authoritative for simulation and world persistence; the frontend presents a streamed view and submits validated commands. Each world has stable identity, snapshot/checkpoint state, ordered changes, and a resumable simulation clock.

The resulting game has no mandatory final round. It can continue as long as the player wants to develop it. The player may pause, leave, and later resume a world; establish a new homebase through a run; switch between stored settlements; and keep expanding the same persistent simulation.

---

## Addendum A — Sources and verification

### Deadlock rules and patch state

- Valve/official mechanics guide — lanes and troopers: https://www.deadlock.io/en/mechanics/lanes-and-troopers
- Valve/official mechanics guide — souls: https://www.deadlock.io/en/mechanics/souls
- Current Deadlock update, October 30, 2026 (patch record): https://deadlock.wiki/Latest_Update
- SteamDB mirror of the October 30, 2026 patch notes: https://steamdb.info/patchnotes/26333912/
- Deadlock Labs match timers and spawn reference: https://deadlocklabs.gg/tools/mechanics/
- Deadlock late-game strategy reference (updated October 7, 2026): https://deadlockhandbook.com/strategy/late-game/
- Deadlock team-fighting strategy reference: https://deadlockhandbook.com/strategy/team-fighting/
- Deadlock macro/rotation guide (October 2026 source and creator index): https://deadlock.vi.ki/macro-and-rotations
- Deadlock current macro guide, lane pressure and farm decisions: https://www.deadlockmeta.dev/en/guides/macro-and-rotations

### Coaches and player perspectives

- Deathy coaching profile and public reviews: https://coachlock.gg/coaches/deathy/
- Deathy's *How to Navigate Deadlock's Mid-Game — 2026* (February 14, 2026): https://www.youtube.com/watch?v=YwWdz1h97xc
- Deathy's *Deadlock for Beginners in 20 Minutes — Updated Late 2026* (October 8, 2026): https://www.youtube.com/watch?v=7L-j1mjASk0
- POSHYPOP coaching profile and public reviews: https://coachlock.gg/coaches/poshypop/
- POSHYPOP, *Deadlock Coaching Session on Midgame Macro as Pick* (October 20, 2025): https://www.youtube.com/watch?v=4JvPv78QYi0
- Midknight, *Everything I've Learned From 1 Year of Coaching in Deadlock* (September 8, 2025): https://www.youtube.com/watch?v=Tw_NEU1FY7E
- Midknight, *How to Play Spirit Carry | Deadlock Role Guide* (July 29, 2026): https://www.youtube.com/watch?v=ViQx1AXkn5s

### Rust settlement ownership and upkeep

- Facepunch official Rust Wiki — Tool Cupboard: https://wiki.facepunch.com/rust/The_Tool_Cupboard
- Facepunch official Rust update — Breach and Clear (September 3, 2026): https://rust.facepunch.com/news/breach-and-clear

### Secure Shell

- User-designated repository: https://github.com/alacripose/secure-shell
- Repository-specific architecture and package-streamer details remain pending direct source inspection. The design recommendations in Section A6 are explicitly provisional until the repository's real interfaces are reviewed.

### Version and attribution limitations

- Deadlock mechanics are patch-sensitive. Exact lane counts, wave intervals, neutral-event timers, rewards, respawn values, and objective behavior must be externalized into versioned data.
- Match averages are descriptive samples and must not be treated as guaranteed encounter timings.
- Public coaching profile biographies/reviews establish experience and coaching topics, but do not prove every individual strategy claim. Creator-video chapter metadata establishes subject and phase coverage, not a verbatim transcript.
- Rust is a survival game with rules designed around its own server persistence and decay model. The proposed game intentionally changes the default offline behavior to preserve resumable worlds.
- Secure Shell's intended role is supplied by the user; no claim is made here about uninspected source code or actual protocol behavior.

---

# 17. Secure Shell integration: repository-grounded architecture

**Repository inspected:** `alacripose/secure-shell`  
**Branch inspected:** `main`  
**Inspection snapshot:** October 31, 2026  
**Purpose:** Map the proposed game onto the actual Secure Shell architecture and identify what can be reused, what is not implemented yet, and what needs a new user-owned design decision.

This section is based on source and documentation reads from the private repository, not assumptions inferred from the project name. The analysis is intentionally read-only: no repository files, branches, issues, or commits were changed as part of this inspection.

## 17.1 What Secure Shell actually is

Secure Shell is a desktop-class shell with a Debian-hosted backend, a forked Openlock window manager and taskbar, a package stream, and a project-activity ledger. Its architecture separates the backend's responsibilities from the client's responsibilities:

| Responsibility | Current owner in Secure Shell | What that means for the game |
|---|---|---|
| Package admission and mounted-package records | Debian backend | The game should arrive through the established package path, not mount itself |
| Project activity ledger | Backend | Records important development, package, build, test, and mount events |
| Activity watcher and event publication | Backend | Changes can be announced to connected clients |
| Shell windows, frames, focus, taskbar, toasts | Forked Openlock client | The game must consume the existing display rather than implement another desktop |
| Window content | Mounted package/content | Game views belong inside the shell's content area |
| Security verdicts and trust decisions | Enclave/backend side | The client displays the verdict; it must not invent or self-issue one |
| Tests that count as shell evidence | Actual client surface | A Node-only or browser-only test cannot prove the real client experience |

This is a valuable foundation for the game's backend services and UI integration, but it is not yet a game engine. I found no implemented world simulation, tactical renderer, creature simulation, factory simulation, world save database, or homebase registry in the inspected Secure Shell paths. Those remain game-domain work.

The repository README explicitly describes the client test surface and toast stack as not yet built. The architecture document lists the client display fork, axis lane, client test surface, and live toast path as subsequent work. Therefore, the repository contains substantial backend infrastructure and a stream adapter, but a complete, witnessed desktop client path should not yet be claimed.

Sources: [README.md](https://github.com/alacripose/secure-shell/blob/main/README.md), [AGENTS.md](https://github.com/alacripose/secure-shell/blob/main/AGENTS.md), [docs/ARCHITECTURE.md](https://github.com/alacripose/secure-shell/blob/main/docs/ARCHITECTURE.md).

## 17.2 Three separate planes: packages, game state, and activity

The integration should explicitly separate three kinds of data. Treating all three as one stream would create unnecessary coupling and make both persistence and client delivery harder to reason about.

### Plane A — package and presentation control

This is the existing Secure Shell package and display path. It answers questions such as:

- Which package has been admitted?
- Which mounted surface is being presented?
- Which client windows and content tree are available?
- Which package wishes were loaded, missing, refused, or differ from the plan?
- Which display notices should be shown?

This is where a game UI package, launcher integration, game content view, theme-compatible controls, and package lifecycle information belong.

### Plane B — persistent game simulation

This is new game-domain state. It answers questions such as:

- Which world is this?
- What is its current simulation tick and revision?
- Which maps, districts, tracks, structures, creatures, factions, factories, and logistics networks exist?
- Which homebases have been founded, and what is their state?
- Which expedition is active or completed?
- What resources and unlocks exist in each world and base?
- What state should be restored when the user resumes?

The simulation plane needs snapshots, deterministic or explicitly specified state transitions, and durable save/recovery. It should not be written as thousands of project-ledger entries per second.

### Plane C — project and user-visible activity

This is what the Secure Shell project ledger and its event feed already do well. It answers questions such as:

- A game package was built, admitted, mounted, or updated.
- A world was created, imported, exported, or deleted.
- A homebase was founded, renamed, transferred, or archived.
- An expedition completed and produced a durable result.
- A save snapshot was committed or a recovery was refused.
- A test, build, or integrity check passed or failed.

This plane is suitable for noteworthy, auditable events and notifications. It is not the authoritative storage for every moving enemy, projectile, resident, or conveyor item.

**Design rule:** the world store owns the world; the package stream owns delivery of the UI package; the Secure Shell ledger owns the audit trail and activity notifications. They may reference one another by stable IDs and digests, but must not become competing copies of the same fact.

## 17.3 The package formats and their actual boundaries

The repository has several distinct formats with different jobs. They must not be conflated.

| Format or mechanism | Current purpose | Game integration rule |
|---|---|---|
| `dl-enclave.surface/1` | Declarative shell surface and window/content declaration | Use the existing declaration and mount lineage for shell content |
| `surface.mount/2` | Append-only mount receipt for a receiver | Reuse for mount acknowledgement; do not turn it into the world save format |
| `secure-shell.ingest/1` | Upstream package admission frame | It terminates at the backend; the client must never parse it |
| `secure-shell.admission/1` | Backend admission result | Treat as server-side admission evidence, not live simulation state |
| `secure-shell.served/1` | Server-to-client served presentation record | This is the served shell payload, not the save-game schema |
| `secure-shell.ledger/1` | Project activity/audit record | Use for coarse important events and test/build/mount evidence, not every sim tick |
| `dl-enclave.sig/1` | Signed checkpoint format for a ledger head | A checkpoint proves the signed head bytes, not that the underlying game world is fun, valid, or truthful |

### `secure-shell.ingest/1`

The implementation is in `server/ingest.mjs`, with the shared declaration grammar in `server/decl.mjs` and the builder/acceptor path represented by `tools/ingest-cli.mjs`.

The inspected implementation declares:

- Magic: `SHINGEST`.
- Frame schema: `1`.
- Domain: `secure-shell.ingest`.
- Kinds: `decl` and `code`.
- Maximum payload: 1 MiB.
- Digest preimage includes the domain, schema, kind, and payload.
- The declaration parser is shared by the builder and the acceptor.
- Older and newer frame schemas are refused by name.
- The `code` kind is currently reserved and refused with `frame-kind-reserved` until a reader exists.

The declaration grammar names a package and title and includes windows, claims, witnesses, a presenter, denials, and optional migration declarations. Windows use lanes and rules from the existing surface table. These are useful package-governance and presentation contracts, but they do not define a full game world or a simulation snapshot.

**Important:** the presence of the word `game` in another schema's wish vocabulary does not mean the package door accepts a game binary. The `game` wish kind is a plan/status row, not an executable game-package reader. Similarly, a reserved `code` kind is not permission to stream executable content.

Sources: [server/ingest.mjs](https://github.com/alacripose/secure-shell/blob/main/server/ingest.mjs), [server/decl.mjs](https://github.com/alacripose/secure-shell/blob/main/server/decl.mjs), [server/test/ingest.test.mjs](https://github.com/alacripose/secure-shell/blob/main/server/test/ingest.test.mjs), [docs/DECISIONS.md](https://github.com/alacripose/secure-shell/blob/main/docs/DECISIONS.md).

### `surface.mount/2`

`tools/port/store.mjs` records a receiver's acknowledgement of a mounted surface. A row carries the surface ID, sequence, digest, patch/package references, receiver, state, window count, refusal, time, and receipt ID. Its states distinguish applied results from refused, stale, and conflicting pushes. The store also provides an applied row and a high-water floor for a receiver.

This is the right place to prove that a shell surface arrived at a receiver. It is not the right place to store homebase inventory, enemy wave history, or factory production state. The mount receipt store and the project ledger are separate mechanisms with different invariants.

Source: [tools/port/store.mjs](https://github.com/alacripose/secure-shell/blob/main/tools/port/store.mjs).

### `secure-shell.served/1`

`tools/port/served.mjs` builds a client payload from a mounted surface and associated evidence. The inspected payload includes:

- Format identifier.
- Wishes and notices.
- Surface ID, sequence, digest, and timestamp.
- Window records and content nodes.
- Requirement names and evidence digests.

It derives a tier from named requirements and evidence. It refuses a carried-in tier (`tier-not-derived`) because a client should not accept a conclusion it cannot reproduce from evidence. It also refuses missing requirements/evidence, missing surfaces, or empty window sets.

This schema is a presentation and evidence envelope. It should not become the high-frequency transport for all world simulation state. A moving enemy's position is not a shell window declaration; a factory's item throughput is not a package wish; a world snapshot is not a served toast.

Source: [tools/port/served.mjs](https://github.com/alacripose/secure-shell/blob/main/tools/port/served.mjs).

## 17.4 A concrete stream/display integration issue found in source

There is a specific static contract mismatch worth resolving before relying on the current end-to-end path.

1. `server/shell.mjs` mounts `packages/toast/toast.surface` and calls `served(...)` with the mounted surface's windows and nodes.
2. `served.mjs` serializes the mounted windows into the `windows` array of `secure-shell.served/1`.
3. The current client adapter, `shell/openlock/panorama/scripts/secure_shell_stream.js`, parses the served payload and explicitly refuses when `payload.windows` is non-empty, returning `stream-windows-open` because the mounted-set-to-display-window mapping is still an open design layer.
4. The current `applyServed` path applies wishes; it does not map the mounted window record into the Openlock display's window record.

That means the source currently contains both a server path that produces a window-bearing served record and a client adapter that refuses non-empty window records. This is a **static integration mismatch**, not a claim that I ran the client and observed a live failure. The repository documentation itself says the client witness is not yet complete.

The right fix is not to silently drop `windows`, and not to make a second renderer. The next step is to resolve the existing `Display contract` layer in `AGENTS.md` §2.1 / `docs/SELECTIONS.md`, record the user's chosen mapping in `docs/DECISIONS.md`, and add a projection test proving that every mounted window maps to exactly one display window with the same identity, title, and geometry—or is refused by ID. Until that is resolved, claims that the stream fully delivers game windows should remain **unwitnessed**.

Sources: [server/shell.mjs](https://github.com/alacripose/secure-shell/blob/main/server/shell.mjs), [tools/port/served.mjs](https://github.com/alacripose/secure-shell/blob/main/tools/port/served.mjs), [secure_shell_stream.js](https://github.com/alacripose/secure-shell/blob/main/shell/openlock/panorama/scripts/secure_shell_stream.js), [docs/SELECTIONS.md](https://github.com/alacripose/secure-shell/blob/main/docs/SELECTIONS.md).

## 17.5 What the existing server provides—and what it does not

The current backend contains a substantial project-activity service:

- `server/ledger.mjs`: canonical JSON, SHA-256 hash chain, contiguous sequence, idempotency by operation ID, expected-sequence validation, fsynced append, tamper verification, and Ed25519 checkpoints.
- `server/watch.mjs`: digest-based project file scan, with a default two-second poll interval, emitting one typed entry per changed path.
- `server/http.mjs`: authenticated health/ledger/checkpoint/append routes and an SSE event feed.
- `server/shell.mjs`: a composition layer that mounts a declared surface and constructs a served payload.
- `server/test/`: backend checks for ledger, watcher, HTTP, ingest, and served/stream behavior.

The documented HTTP routes include:

| Route | Current function | Proposed game use |
|---|---|---|
| `GET /api/health` | Liveness, project identity, current head | Shell/backend status only |
| `GET /api/ledger/head` | Current activity sequence/hash | Activity cursor, not world tick |
| `GET /api/ledger/verify` | Verify activity chain | Audit/integrity view |
| `GET /api/ledger/events?after=N` | JSON page or SSE event feed | Toasts and notable events, not full combat state |
| `GET /api/ledger/checkpoint` | Retrieve signed checkpoint | Audit history view |
| `POST /api/ledger/checkpoint` | Sign current ledger head | Administrative/audit operation |
| `POST /api/ledger/entries` | Append typed activity entry | Authorized coarse-grained world lifecycle records, only if the ledger's project/actor semantics are deliberately extended |
| `GET /api/shell/served` | Get served shell package/presentation payload | Shell surface delivery |

The README and architecture docs describe the first slice as one project and one writer token, loopback by default, with TLS termination required before remote access and multi-user scopes not yet implemented. The HTTP source currently exposes a token-based boundary; it is not a full account/role/party/world authorization model.

For a single-player local prototype, this can be sufficient to establish the first service boundary. For multiplayer, shared homebases, player-owned worlds, or a public hosted world, it is not yet enough. The game needs world-scoped authorization, actor identity, permissions, ownership/transfer semantics, rate limits, and a clear remote transport policy. Do not mistake a bearer token for a complete player identity system.

Sources: [server/ledger.mjs](https://github.com/alacripose/secure-shell/blob/main/server/ledger.mjs), [server/http.mjs](https://github.com/alacripose/secure-shell/blob/main/server/http.mjs), [server/watch.mjs](https://github.com/alacripose/secure-shell/blob/main/server/watch.mjs), [docs/LEDGER.md](https://github.com/alacripose/secure-shell/blob/main/docs/LEDGER.md).

## 17.6 Game-world persistence must be a separate domain contract

The user requirement is explicit: the game does not necessarily end, and the player must be able to resume a world in the state where it was left. Each world must therefore have a stable identity and durable independent state.

Do not store each simulation tick as a project-ledger entry. The ledger's schema is intentionally bounded to project activity and its detail field is limited. The world has a different write frequency, state shape, recovery model, and authority boundary.

The recommended model is:

- **World catalog:** discovers and indexes saved worlds.
- **Per-world state:** owns the actual current simulation state.
- **Per-world event journal:** records accepted domain mutations and deterministic world events between snapshots.
- **Periodic snapshots:** allow bounded replay and fast restore.
- **Secure Shell activity ledger:** records selected lifecycle operations and proof that a save, import, export, migration, or validation occurred.
- **Served shell stream:** tells the UI what to display and which important notices to show; it does not contain the complete live world.

A world must be resumable without depending on the lifetime of a shell window, a browser tab, a process's memory, or a temporary client connection.

### Proposed world identity and save metadata

```text
WorldRecord
  world_id                 stable, immutable identifier
  display_name             mutable player-facing name
  world_schema              explicit domain save schema
  generator_id              world-generation ruleset identity
  world_seed                deterministic generation seed
  created_at                creation time
  last_saved_at             last durable save time
  simulation_tick           deterministic simulation clock
  state_revision            committed domain revision
  snapshot_id               last verified snapshot
  snapshot_digest           digest of snapshot bytes
  event_head                last journal event/revision
  run_registry[]            run IDs associated with this world
  homebase_registry[]       base IDs within this world
  resume_policy             paused-on-unload by default
  current_focus              last viewed map/base, not an authority field
```

The simulation tick and state revision are deliberately separate. A tick measures game progression; a revision measures committed state changes. Several commands can be committed during one tick, and a tick can advance without a structural change. Neither should be substituted for the Secure Shell project-ledger sequence.

### Proposed snapshot and journal contract

```text
WorldSnapshot
  world_id
  world_schema
  state_revision
  simulation_tick
  parent_snapshot_id
  generator_id
  state_blob_ref
  state_digest
  created_at

WorldEvent
  world_id
  event_seq
  simulation_tick
  operation_id
  actor_id
  command_kind
  subject_id
  expected_revision
  outcome
  payload_ref_or_bounded_payload
  previous_event_digest
  event_digest
```

The snapshot is a complete recoverable state at one committed revision. The journal contains subsequent accepted state transitions. Recovery loads the last verified snapshot, validates its digest and schema, then replays later events in order. If a journal record is malformed, stale, or inconsistent with the expected revision, recovery should stop at a named boundary rather than silently skip it.

Use stable IDs for world, region, map, entity, run, base, structure, and inventory records. Do not identify world objects by their current array index or screen position.

### Save lifecycle

1. A user command arrives with a world ID, actor, operation ID, and expected state revision.
2. The server validates ownership/permission, schema, available resources, target existence, and preconditions.
3. The authoritative simulation applies the command or refuses it by code, subject, and reason.
4. The committed result advances the world revision and enters the per-world journal.
5. A save policy periodically writes a snapshot from a consistent committed revision.
6. The snapshot is written to a temporary object, validated, flushed, and atomically promoted to the catalog's current snapshot reference.
7. On resume, the server validates the snapshot and replays journal entries after its revision.
8. Secure Shell records a coarse-grained `record`, `milestone`, `build`, or other approved activity event for notable lifecycle operations—not one ledger event per tick.

The exact file/database format remains a user-owned decision. No implementation should add a second package format or repurpose `secure-shell.ledger/1` to bypass that decision.

### Pause and offline progression

Default behavior should be **pause-on-unload**. When the player leaves a world, its simulation tick stops. This directly supports the user's requirement that worlds can be resumed without the world silently advancing or being destroyed while the player is away.

Optional world modes can be considered later:

- Paused single-player world.
- Explicit offline progression, using bounded aggregate updates rather than simulating every entity.
- Hosted shared world, where server time continues under a player-visible policy.

These are distinct rules and must not be mixed implicitly. Rust-style base vulnerability does not require the game to punish players for being offline. A hosted PvP mode, if one is ever chosen, can have explicit raid windows, upkeep, or offline vulnerability, but it should not be the default persistence policy.

## 17.7 Runs that found new homebases: Rust-inspired progression

The Rust reference should be used for the feeling of establishing a physical foothold in a persistent world: claim a site, place a core, create building privilege, establish protected storage, construct barriers, set up production, and defend the first vulnerable period.

It should not imply Rust's wipe cadence or offline decay as mandatory features. The user specifically wants saved worlds that can be resumed; the proposed game should preserve founded bases unless the player deliberately abandons them or an explicit game mode allows permanent loss.

### Separate the concepts

- **Run:** a bounded expedition or challenge with a launch point, objective set, temporary run state, and durable result.
- **Founding action:** an outcome of a run that establishes a new homebase at a discovered or secured site.
- **Homebase instance:** a persistent settlement with its own inventory, structures, residents, production, defenses, and state revision.
- **Blueprint:** a reusable design/template. It is not the same thing as a live base.
- **World:** the persistent container that owns a map graph, regions, resources, factions, and one or more homebases.

A single world can contain many homebases. The player can also maintain several separate worlds in the world catalog. This preserves the difference between founding a new base inside a world and starting a wholly new world.

### Proposed run-to-homebase sequence

1. The player selects an origin homebase and launches an expedition.
2. The run establishes a temporary forward context: discovered map, route, supplies, temporary equipment, party/units, and objective state.
3. The player explores and secures a candidate site.
4. A founding condition is satisfied: enough construction material, a deployable core/claim device, suitable terrain, and a defensible perimeter or a deliberate risk acceptance.
5. The run commits `HomebaseFounded` with a stable new base ID and a reference to the founding run.
6. The new base enters `founding` state with its own starting inventory, structures, territory/claim footprint, threat level, and construction capacity.
7. The player can return to the origin base, continue building the new base, or begin another expedition.
8. The base remains registered and resumable after leaving the map or closing the game.

The run result should be a durable result object, not a narrative-only pop-up. A failed founding attempt can still retain discoveries, mapped routes, salvage, and partial construction if the game rules say those outcomes survive.

### Proposed base state model

```text
Homebase
  base_id
  world_id
  founding_run_id
  site_id
  region_id
  map_id
  status                  founding | operational | besieged | breached | abandoned
  claim_core_id
  claim_footprint
  owner_or_faction_id
  base_revision
  inventory_ref
  structures_ref
  residents_ref
  production_ref
  defense_ref
  logistics_links[]
  blueprint_ref
  founded_at_tick
  last_active_tick
```

Each base owns its own inventory by default. Resources should not teleport between bases merely because they share one world. Moving resources requires a transport link, convoy, train, portal, or a specifically unlocked logistics capability. This makes remote bases meaningful and gives the player reasons to build roads, rails, freight routes, and defensive corridors.

### Rust-inspired territorial mechanics

| Rust concept | Adaptation | Design caveat |
|---|---|---|
| Tool Cupboard / building privilege | Claim core that authorizes construction and repair in a footprint | The core is a world object with a visible authority radius, not an opaque ownership flag |
| Upkeep | Optional maintenance input for structures and claim coverage | Do not silently decay an offline single-player base |
| Foundations and building tiers | Structural classes with load, durability, cost, and upgrade requirements | Must remain compatible with the game's voxel/grid/terrain rules |
| External building / raid risk | Enemies can attack claim infrastructure, depots, and perimeter routes | Communicate attack priorities and consequences clearly |
| Storage and loot protection | Physical, destructible, or protected storage with local access rules | Do not make every loss permanent by default |
| Blueprint / construction planning | Save and reuse base layouts | Separate blueprint data from live inventory, damage, and entity state |

The central Rust-like lesson is **base identity and spatial commitment**. The player has to choose where to establish a foothold, how much territory to control, how to defend access, and how to connect the new site to the larger network.

## 17.8 Many bases, one world: networked settlement strategy

Once a world can contain multiple homebases, the city-builder becomes a settlement network rather than one central city with distant disposable outposts.

A base can specialize:

- Main homebase: central defensive command, high-capacity storage, research.
- Mining base: extraction and raw material processing.
- Railhead: transport interchange and freight storage.
- Frontier fortress: defense and staging for expeditions.
- Agricultural base: food, biomass, biological processing.
- Research outpost: rare samples, laboratories, observation facilities.
- Ecological reserve: protected habitat, creature study, renewable resources.
- Industrial base: advanced machinery, heavy artillery, ammunition, and components.

Bases should exchange goods through explicit network edges. Each edge has throughput, travel time, capacity, ownership, route vulnerability, and possibly power/communications dependencies.

```text
Homebase A (central city)
  -> freight route
  -> Homebase B (mine)
  -> rail interchange
  -> Homebase C (industrial works)
  -> protected convoy
  -> Homebase D (frontier fortress)
```

The player can save a base blueprint, found a new base from a run, and then choose whether it remains independent or joins a larger supply/defense network. A disconnected base should continue to have local production and local needs; it should not depend on a global inventory pool.

The world map should support a base registry and a clear base-selection UI. The player should be able to inspect:

- Current status and last saved revision.
- Threat and nearby enemy pressure.
- Local production and stock levels.
- Route connectivity.
- Base privilege/claim footprint.
- Damaged or disabled infrastructure.
- Which expedition founded it.
- Which blueprint it was based on.
- Whether it is currently loaded in full simulation or represented by a regional aggregate.

## 17.9 Deadlock's changing match state as a simulation reference

The game should borrow Deadlock's dynamic macro structure, not a fixed list of minute marks. The match changes because lane waves, resources, power spikes, map access, neutral objectives, team positions, and defensive structures change relative to one another.

The useful abstraction is a **state of opportunity and pressure**. A wave creates a collection window and pushes the frontline. A cleared wave can enable a rotation or objective; a player who chases a low-value fight may miss the next wave or camp timing. A structure changes what space is safe. A neutral objective can turn local control into a larger team advantage. The next decision depends on the current state, not simply the timer.

### Coach viewpoints as separate evidence streams

The research tracks the three requested creators separately:

- **Deathy:** coaching/VOD review material is useful for identifying the player's underlying decision error—missed farm, bad trade, mistimed rotation, weak objective conversion, or poor awareness—rather than only prescribing a build or repeating a route.
- **POSHYPOP:** high-level competitive/team-coaching material is useful for coordinated rotations, timing team commitments, balancing lane pressure against grouping, and converting an advantage into an objective rather than merely recording a kill.
- **Midknight:** long-form coaching breakdowns provide a useful structure for separating laning errors from mid/late-game macro and general decision rules. Older coaching videos should be used for durable reasoning patterns, not patch-specific current timings.

These are not three fixed AI policies. The game should model the decisions and the state variables behind them. Current official mechanics and patch notes remain the authority for mechanics that can change; coaches are evidence for how experienced players interpret those mechanics.

### Match state as a vector, not a phase enum

```text
MatchState
  elapsed_tick
  team_economy[]
  unspent_resources[]
  player_power_profiles[]
  lane_wave_positions[]
  lane_pressure[]
  structure_health_and_control[]
  neutral_objective_state[]
  camp_and_resource_respawn_state[]
  team_positions[]
  vision_or_information_state[]
  respawn_and_reinforcement_state[]
  available_rotations[]
  current_power_spikes[]
```

A phase label such as `opening`, `midgame`, or `late-game siege` can be computed for UI explanation, but it should not be the authoritative logic. A game may enter a midgame-like state early because a structure falls or a large economy lead develops; a stalled game may remain in a lane-control state much later.

### Functional phases and their state transitions

| Functional state | Typical conditions | Important decisions | Proposed game translation |
|---|---|---|---|
| Lane establishment | Initial waves and resource routes are active; players have limited equipment and incomplete map information | Secure resources, manage wave position, avoid losing farm to low-value fights, trade when the exchange supports the next collection cycle | Early defense and scouting: protect the main track while investing in the first production chain |
| First power windows | A player/unit gains a key upgrade, resource threshold, or ability; nearby structure/camp/objective is contestable | Convert the spike into pressure, a camp, a structure, or an advantageous rotation | Use new tower modules, artillery, or units to secure an outpost or resource site before the opportunity closes |
| Map opening | A lane/structure falls or wave control creates safe travel space | Rotate, invade a resource area, reinforce another route, or pressure an objective | The player can deploy a convoy, claim a district, open a new map connection, or attack enemy logistics |
| Midgame contest | Several routes and objectives are live; resource advantages and map position interact | Split pressure vs grouping, defend a valuable route, contest neutral resources, avoid over-rotating | Multiple fronts are active; a homebase must choose where to commit defenders, power, and construction capacity |
| Objective conversion | A team secures a major neutral/objective advantage | Convert the advantage into structures, resource control, territory, or a decisive push | A successful boss/siege/expedition unlocks a new base location, regional access, or a durable industrial advantage |
| Late-game siege | Equipment and economy are mature; the cost of losing a coordinated fight is high; objectives and structures determine access | Manage waves, prevent base exposure, choose when to force or avoid a fight, coordinate an end-state push | Defend a network of homebases, protect critical routes, prepare a coordinated siege, and keep fallback infrastructure available |

### Map objectives are opportunities with costs

A neutral objective should not be a button that gives an unconditional buff. It should create a timing and commitment problem:

- What lane pressure must be maintained while the objective is contested?
- Which units or players must leave their current route?
- What resource or structure will be exposed while they rotate?
- What is the payoff if the objective is secured?
- What happens if the enemy arrives first?
- Can a smaller force stall while another force secures a different advantage?

The game can use this structure for neutral creature nests, industrial control points, energy wells, boss arenas, rare deposits, and transport junctions.

### Patch-aware objective design

Deadlock's October 30, 2026 update changed the Mid-Boss/rejuvenator interaction: the objective's reward can be split across separately contestable crystals, while the boss itself and its bounty/catch-up economy were adjusted. The design lesson is not to copy that specific reward. It is that a major objective can become a series of contestable sub-rewards instead of one all-or-nothing pickup. A fortress siege could similarly expose multiple salvage cores, power cells, or command relays that can be captured independently.

**Patch-specific caution:** exact lane count, trooper behavior, neutral timings, souls rules, structure rules, and objective rewards must be versioned in the game's Deadlock research notes. Do not freeze old coaching advice as a timeless mechanic.

## 17.10 Event timing, state transitions, and the game's tick model

A Deadlock-like decision system should be implemented around events and conditions:

```text
OpportunityCreated
  -> OpportunityObserved
  -> CommitmentChosen
  -> ResourcesAndUnitsReserved
  -> RouteOrObjectiveContested
  -> ResultResolved
  -> RewardOrLossCommitted
  -> MapStateRecomputed
```

An opportunity can expire, be contested, be secured, be lost, or be converted into another opportunity. A player may intentionally decline it. The game should explain why: not enough defenders, insufficient supplies, a more valuable wave approaching, transport time too long, or the expected reward too small.

The simulation tick remains separate from the shell activity sequence. The server can advance world ticks in batches when appropriate, but each authoritative mutation is committed against a world revision. Deterministic replay should be possible from a snapshot and recorded commands/events, subject to the game's chosen randomness and simulation determinism policy.

## 17.11 Client architecture: Secure Shell should host the game, not become the game engine

The Openlock fork is the selected owner of window chrome, focus, taskbar, launcher, and toasts. The game should not create a second desktop or its own floating-window system inside a shell window.

A good first game surface is one substantial content window with an internal view/router. Inside that content area the game can switch between:

- World selection and resume.
- Strategic world map.
- Homebase overview.
- District/city construction.
- Main-track tactical defense.
- Expeditions and founding runs.
- Production/logistics inspection.
- Research and run rewards.
- Creature/ecology observation.

These are game views, not automatically separate Secure Shell windows. The player should not be overwhelmed with a dozen empty panes. Additional shell windows should be added one at a time only when a real interaction and its evidence are ready, following the repository's own rule.

### Separate shell UI from simulation rendering

The shell can own menus, status, inventory panels, map controls, logs, configuration, world selection, and notification surfaces. The actual tactical and world renderer still needs a deliberate technology/embedding decision. The inspected repository includes a Panorama-specific adapter under `shell/openlock/panorama/scripts/`, but that fact alone does not prove a complete 3D/voxel renderer or a cross-platform game rendering host.

The game renderer should expose a bounded interface to the shell content view:

- Current world/base/map identity.
- Current simulation tick and world revision.
- Selected entity and current tool/action mode.
- Commands the player is allowed to submit.
- Renderable snapshot/delta references.
- Explicit interaction errors/refusals.
- A way to show the corresponding proof/log entry for notable actions.

The shell should not directly mutate world state by writing package files or ledger rows. It sends a typed game command to the game backend; the backend validates and commits; the shell renders the result and any relevant notice.

## 17.12 Proposed backend service boundaries

The following is a proposal for game-specific services that can sit beside Secure Shell's existing components. It is not a statement that these services already exist.

| Service | Owns | Must not own |
|---|---|---|
| `WorldCatalog` | World IDs, display names, save locations, last verified revision, resume listing | Full simulation logic |
| `WorldHost` | Active world sessions, tick scheduling, snapshot/replay coordination | Shell window state |
| `WorldCommandService` | Typed mutations, validation, idempotency, expected-revision checks | Package admission |
| `WorldStateStore` | Per-world snapshots and domain journal | Project activity ledger schema |
| `RunService` | Expedition launch, temporary run state, outcome, founding eligibility | Persistent package mount state |
| `HomebaseRegistry` | Base identity, site, status, blueprint link, ownership/permissions | Global item teleportation |
| `SimulationSystems` | Combat, pathing, production, logistics, ecology, factions | User-facing desktop chrome |
| `GameStream` | World snapshot/delta delivery and reconnect from world revision | Secure Shell package format |
| `ShellIntegration` | Served content view, package wishes, notices, launch/resume commands | Authoritative simulation mutation without a backend command |

A minimal first version can combine some of these modules in one process, but their ownership boundaries should remain explicit. Splitting them into microservices before the game loop exists would add deployment complexity without proving any gameplay value.

### World command envelope (proposal)

```json
{
  "world_id": "world-...",
  "operation_id": "op:...",
  "expected_revision": 42,
  "actor_id": "player:...",
  "command": {
    "kind": "found_homebase",
    "run_id": "run-...",
    "site_id": "site-...",
    "starting_blueprint_id": "blueprint-..."
  }
}
```

The backend returns either a committed result with the new world revision and event reference, or a named refusal with the subject and reason. Retrying the same operation ID must not found two bases. A stale revision must be rejected rather than silently overwriting a newer base or world state.

This resembles Secure Shell's typed command boundary at the design level, but the game command contract remains a separate domain schema. It should not be added to `secure-shell.ledger/1` as new arbitrary fields.

## 17.13 Notifications: coarse events to the shell, high-volume state to the game

The existing SSE ledger feed is appropriate for human-visible activity:

- World saved.
- World restored.
- Expedition completed.
- New homebase founded.
- Base breached or recovered.
- Major objective secured.
- Research unlocked.
- Package updated or refused.
- Integrity check failed.

It is not appropriate for:

- Every minion coordinate update.
- Every projectile position.
- Every creature perception check.
- Every item moving one belt segment.
- Every building production tick.

Those should use the game's own snapshot/delta or state replication mechanism. That mechanism can be designed to support reconnect by world revision and bounded delta batches. It must apply backpressure and fall back to a fresh snapshot if a client has fallen too far behind.

A single noteworthy event may be represented in both systems, but the roles differ: the world journal is authoritative game history; the Secure Shell ledger records the user-visible project/activity fact and references the world's event or snapshot digest. There should not be two independent event sources that can disagree about whether a homebase exists.

## 17.14 Security and multiplayer implications

The current Secure Shell boundary is bearer-token-based, loopback-first, and single-project/single-writer in the documented first slice. It is a strong local capability boundary, not a finished public game account system.

Before public multiplayer or remote hosting, the game needs explicit answers for:

- Who owns a world?
- Who may join it?
- Who may issue building, inventory, trade, and combat commands?
- Can a homebase be transferred or shared?
- What authority is needed to found a new base?
- Can visitors modify terrain or only interact with public surfaces?
- How are actions rate-limited?
- How are disconnections and reconnects handled?
- What does the server do when a player submits an old world revision?
- How are package integrity and game-world authority kept separate?

A shell token should not automatically become a game player's identity. A valid package digest does not prove the user's authority to claim a site. A valid ledger signature does not prove the world simulation was balanced or that a player had permission to execute a command. Each fact needs its own authority and witness.

The shell's own rules say it renders security verdicts and does not issue them. The game client should follow the same pattern: the server or enclave issues the verdict; the client displays the outcome and reason.

## 17.15 Current-state audit: confirmed, open, and not present

| Area | Repository evidence | Status for game integration |
|---|---|---|
| Debian-hosted Node 22 backend | `server/ledger.mjs`, `server/http.mjs`, README | Present as project infrastructure |
| Project ledger with idempotency and fsync | `server/ledger.mjs`, docs/LEDGER.md | Present; use for audit/activity, not world tick storage |
| Digest watcher and SSE notices | `server/watch.mjs`, `server/http.mjs` | Present as project activity service |
| Package admission frame | `server/ingest.mjs` | Present for declarations; `code` kind still refused |
| Surface mount receipt | `tools/port/mount.mjs`, `tools/port/store.mjs` | Present as mount/receipt path |
| Served shell format | `tools/port/served.mjs`, `server/shell.mjs` | Present, includes windows/nodes/wishes/notices/evidence |
| Openlock stream adapter | `shell/openlock/panorama/scripts/secure_shell_stream.js` | Present; reads wishes/notices, refuses nonempty window mapping |
| Mounted-window-to-display mapping | AGENTS.md §2.1; docs/SELECTIONS.md | Open; requires user-owned ruling and projection test |
| Completed client test surface | README / docs/ARCHITECTURE.md | Not yet built according to repository status |
| Complete desktop toast/client witness | README | Not yet built according to repository status |
| Game renderer / tactical map / city view | Not found in inspected source paths | Not present in inspected Secure Shell slice |
| Game world save/load catalog | Not found in inspected source paths | Not present; must be designed |
| World snapshots and replay journal | Not found in inspected source paths | Not present; must be designed |
| Runs and persistent homebase registry | Not found in inspected source paths | Not present; must be designed |
| Player/world multiplayer permissions | Docs state single project and one token, future multi-user scopes | Not present as a complete game permission model |

This table is deliberately conservative. “Not found in inspected source paths” is not a claim about every branch or uninspected file in every related repository. It is the status of the current `secure-shell` source and documentation I examined.

## 17.16 Recommended integration sequence

The correct order is to establish the shell's real delivery contract, prove one usable game surface, then add resumable game state and only then expand into multiple homebases. This avoids building an entire game UI on a window contract that the shell itself still marks open.

### Integration stage A — settle the existing display boundary

- Resolve the mounted set to Openlock display-window projection.
- Record the choice and the rejected alternatives in the repository's decision record.
- Keep the existing `dl-enclave.surface/1` and `surface.mount/2` ownership.
- Do not create a third window/package format.
- Prove the served payload can be read by the real client without silently dropping windows.
- Use the client test surface when it exists; do not report a Node or browser fixture as the desktop witness.

### Integration stage B — one meaningful game content surface

- Select one initial content window with an actual producer and complete behavior.
- Use the existing Openlock frame/taskbar/toast owner.
- Build a content view that can show world selection/resume and one initial world state.
- Do not add multiple empty windows for tactical, city, logistics, ecology, or research before those views exist.
- Preserve responsive behavior at the repository's 1440×900 and 1024×768 baseline sizes.

### Integration stage C — world persistence prototype

- Declare the world schema, stable IDs, state revision, simulation tick, snapshot format, and resume policy.
- Implement one world, one base, one primary track, and a very small enemy wave.
- Save a snapshot, stop the process, restart, restore, and verify the same world ID, base ID, revision, and key state.
- Test corruption, partial writes, stale commands, duplicate command retries, missing snapshot references, and schema mismatch.
- Emit one coarse Secure Shell activity event for a successful save/restore; do not flood the shell ledger with per-tick state.

### Integration stage D — founding runs and multiple bases

- Implement an expedition that discovers one candidate site.
- Add the founding command with operation ID and expected world revision.
- Verify a retry cannot create a duplicate base.
- Verify the base appears in the world catalog after restart.
- Verify each base has separate inventory and local production.
- Add one physical connection between bases and test transport capacity/failure.

### Integration stage E — strategic/macro simulation

- Model lane wave positions, resource windows, power spikes, rotations, structures, camps/objectives, and available reinforcements as state.
- Use conditions rather than hard-coded match minutes for state transitions.
- Introduce several active fronts only after the player can understand pressure and opportunity cost.
- Add coach-informed AI decision explanations: what the agent was trying to gain, what opportunity it gave up, and why the rotation/defense made sense.

### Integration stage F — broader simulation

- Add industrial networks, modules, loot, creature ecology, factions, and regional simulation as independently testable systems.
- Keep snapshots and deltas bounded.
- Add dormant-map aggregation and regional simulation only when the single-map simulation is already correct.
- Add multiplayer scopes only after a single-player world and permission model have clear invariants.

## 17.17 Concrete test obligations

The test plan should prove properties, not merely launch successfully.

| Test | Required proof |
|---|---|
| Package admission | A valid declaration is admitted; tampering, unknown kinds, and unsupported schemas are refused by name |
| Mount and display projection | Each mounted window maps exactly once; ID/title/geometry remain identical; unrepresentable windows are refused |
| Stream round trip | The exact server-produced `secure-shell.served/1` payload is accepted by the client adapter and rendered in the real shell |
| World identity | A saved world retains its ID and seed through restart and restore |
| Snapshot integrity | Changed bytes are refused and the last verified snapshot is identified |
| Journal replay | Snapshot + later events reconstruct the same state digest and revision |
| Duplicate command | Retrying a founding/build command with the same operation ID does not duplicate its effect |
| Stale command | A command using an older world revision is refused rather than overwriting newer state |
| Base founding | A successful run creates exactly one persistent homebase with a source run ID |
| Base independence | Two homebases do not share stock by default; transport is required |
| Pause/resume | A paused world does not advance while unloaded; resumed tick/state matches its saved boundary |
| Homebase recovery | Breach/damage is persisted; a repair operation changes the base revision and can itself be replayed |
| Shell notices | Save/found/restore events create a human-readable notice with a named state, not just a color |
| Client witness | The real client renders the view and presents the command, exit status, check count, surface, and digest |

## 17.18 Architectural conclusion

Secure Shell is a strong candidate to provide the game's **desktop shell, package admission/delivery, project activity trail, and user-facing notification path**. Its existing ledger and mount mechanisms are useful precisely because they have narrow, explicit responsibilities.

It should not be stretched into the game database. The game needs a separate world-domain state store with per-world snapshots and a replayable event journal. That store should borrow the same principles—typed commands, stable identity, idempotency, revision checks, explicit refusals, integrity verification, recoverable commits—but it must not pretend to be `secure-shell.ledger/1` or `surface.mount/2`.

The desired user experience is therefore:

1. Secure Shell opens the game package in its existing display.
2. The game presents a catalog of persistent worlds.
3. The player resumes any saved world at its last committed state.
4. A run explores beyond the current settlement and can found another homebase.
5. The new base is stored as a first-class world object, not a disposable run reward.
6. The player can return to any base or world, expand its logistics network, and continue playing indefinitely.
7. The shell reports important activity and package/security events, while the game simulation remains authoritative for all world state.

That separation allows the game to grow into the full city-building tower-defense ecosystem without turning the shell package stream, desktop UI, or activity ledger into a fragile all-purpose system.

---

# 18. Secure Shell source bibliography

All source links below refer to `alacripose/secure-shell` on `main`, inspected on October 31, 2026. A link identifies the source inspected; it does not imply that a runtime/client witness has passed.

- [README.md](https://github.com/alacripose/secure-shell/blob/main/README.md) — repository identity, status, commands, backend/client boundary.
- [AGENTS.md](https://github.com/alacripose/secure-shell/blob/main/AGENTS.md) — project conventions, evidence rules, layer owners, security boundary, one-window-at-a-time requirement.
- [docs/ARCHITECTURE.md](https://github.com/alacripose/secure-shell/blob/main/docs/ARCHITECTURE.md) — backend/client separation, ledger, HTTP/SSE, test surface, deployment model.
- [docs/LEDGER.md](https://github.com/alacripose/secure-shell/blob/main/docs/LEDGER.md) — `secure-shell.ledger/1`, append protocol, routes, evidence, limitations.
- [docs/DECISIONS.md](https://github.com/alacripose/secure-shell/blob/main/docs/DECISIONS.md) — user decisions for the package lineage, display owner, backend and ledger.
- [docs/SELECTIONS.md](https://github.com/alacripose/secure-shell/blob/main/docs/SELECTIONS.md) — selected and open package/display layers.
- [docs/PLAN.md](https://github.com/alacripose/secure-shell/blob/main/docs/PLAN.md) — staged plan and machine-readable exit gates.
- [docs/FIRST-TEN-HOURS.md](https://github.com/alacripose/secure-shell/blob/main/docs/FIRST-TEN-HOURS.md) — work order and witness requirements.
- [docs/FORMAT-SOURCES-AUDIT.md](https://github.com/alacripose/secure-shell/blob/main/docs/FORMAT-SOURCES-AUDIT.md) — package lineage and format-source audit.
- [server/ledger.mjs](https://github.com/alacripose/secure-shell/blob/main/server/ledger.mjs) — activity ledger implementation.
- [server/http.mjs](https://github.com/alacripose/secure-shell/blob/main/server/http.mjs) — authenticated HTTP routes and SSE event stream.
- [server/watch.mjs](https://github.com/alacripose/secure-shell/blob/main/server/watch.mjs) — digest-based activity watcher.
- [server/ingest.mjs](https://github.com/alacripose/secure-shell/blob/main/server/ingest.mjs) — `secure-shell.ingest/1` admission frame.
- [server/decl.mjs](https://github.com/alacripose/secure-shell/blob/main/server/decl.mjs) — shared declaration grammar.
- [server/shell.mjs](https://github.com/alacripose/secure-shell/blob/main/server/shell.mjs) — mount-to-served composition.
- [tools/port/mount.mjs](https://github.com/alacripose/secure-shell/blob/main/tools/port/mount.mjs) — mount host and reconnect behavior.
- [tools/port/store.mjs](https://github.com/alacripose/secure-shell/blob/main/tools/port/store.mjs) — `surface.mount/2` receipt store.
- [tools/port/served.mjs](https://github.com/alacripose/secure-shell/blob/main/tools/port/served.mjs) — `secure-shell.served/1` payload validation and derivation.
- [tools/port/shell-record.mjs](https://github.com/alacripose/secure-shell/blob/main/tools/port/shell-record.mjs) — shell record verification.
- [packages/toast/toast.surface](https://github.com/alacripose/secure-shell/blob/main/packages/toast/toast.surface) — first toast/wish demo surface.
- [shell/openlock/panorama/scripts/secure_shell_stream.js](https://github.com/alacripose/secure-shell/blob/main/shell/openlock/panorama/scripts/secure_shell_stream.js) — client stream adapter and current open window-mapping refusal.
- [server/test/http.test.mjs](https://github.com/alacripose/secure-shell/blob/main/server/test/http.test.mjs) — backend HTTP, SSE, checkpoint, and stale-sequence tests.
- [server/test/ingest.test.mjs](https://github.com/alacripose/secure-shell/blob/main/server/test/ingest.test.mjs) — admission, digest, schema, declaration, and reserved-kind tests.

## 18.1 Inspection limitations

This was a source/documentation inspection through the connected GitHub repository interface. I did not clone or execute the repository, run its tests, connect to a live Debian server, render the client, inspect every related upstream repository, or validate a live game package. Statements about the current client path are therefore based on source contracts and repository status documentation; the identified served-window mismatch is a static finding awaiting an end-to-end client witness.
# Dawnbreak: Public Research, Version Archaeology, and Mod-List Analysis

**Research date:** 31 October 2026  
**Source supplied by the user:** `references.md` (100 lines; 3 non-mod references and 95 mod/project references)  
**Scope:** Identify what can be verified about the Dawnbreak Minecraft modpack and its variants; classify the supplied mod list; inspect public repository/project history where available; and extract technical design lessons relevant to the persistent city-builder / tower-defense project.

> **Evidence boundary.** The uploaded file is a URL/reference inventory, not a CurseForge manifest, Modrinth index, Packwiz lockfile, launcher export, or server `mods/` directory. It does not itself prove that every linked project was installed in every Dawnbreak version. This report therefore distinguishes (1) facts visible in the supplied list, (2) public facts from the linked projects, (3) likely compatibility groupings, and (4) facts that remain unverified.

---

## 1. Executive findings

### 1.1 What I could confirm about Dawnbreak itself

The connected GitHub account is `alacripose`. It contains a public repository named [`alacripose/dawnbreak-coders`](https://github.com/alacripose/dawnbreak-coders). The repository metadata identifies it as a public repository created in July 2025, but it is empty in the currently visible repository state: its reported size is zero and its visible history consists of a single initial commit dated 19 July 2025. GitHub code searches within it did not expose a README, modpack manifest, `modrinth.index.json`, `manifest.json`, `mods.toml`, or a mod list. It confirms that the name has been reserved/used in your public GitHub workspace; it does **not** document the pack's playable versions or its history.

I searched public web and GitHub indexes for the exact name in combination with Minecraft, modpack, CurseForge, Modrinth, Create, NeoForge, Packwiz, and your GitHub handle. I did not find a public CurseForge or Modrinth project that I could confidently attribute to your and your partner's Dawnbreak pack. That is a negative search result, not proof that no page exists: a page may be private, unindexed, published under another account or title, or represented only in launcher exports and distribution files.

The visible CurseForge result named **The Voyager's Kit-Dawnbreak** is a false positive for this investigation. It is a different modpack by SevArktic, for Minecraft 1.12.2, with a sequence of 2018 release names such as `The Voyager's Kit-Dawnbreak-1.11.3.5`. Its title happens to contain the word Dawnbreak; it is not evidence about your pack. Other search hits for a DawnBreak SMP, a Steam game titled *Dawn Break*, and the *Dawnbreak Forest* biome in another Minecraft mod are also unrelated name collisions.

### 1.2 What the supplied list actually contains

The uploaded list contains **95 mod/project references**, plus three additional references that are not mods: a Gist, an article about greedy/backtracking algorithms, and the *Age of Engineering* modpack page. It also states that libraries are not included. The list combines several kinds of material:

- The Create industrial-production and transportation ecosystem.
- Refined Storage logistics and automatic replenishment.
- GregTech, Tinkers' Construct, BuildCraft, Calculator, and other technology/progression systems.
- World generation, terrain, plants, seasons, weather, creature behavior, and environmental sound.
- Performance, rendering, memory, networking, debugging, and quality-of-life projects.
- A datapack (`Archipelago`) and several libraries/APIs or compatibility pieces, not only end-user content mods.

The list reads much more like a curated set of references across the pack's development and variants than a clean, single-version manifest. It is not safe to assume all 95 references were simultaneously installed in one release.

### 1.3 Strong evidence for multiple Minecraft/loader generations

The strongest version fingerprints are:

| Fingerprint in the supplied list | Public compatibility evidence | What it means for reconstruction |
|---|---|---|
| BuildCraft | Its familiar official line is the Minecraft 1.12.2 Forge generation. | Treat it as a legacy profile/version unless an exact fork/port is supplied. |
| Calculator (SonarSonic) | Public release history points to the older 1.12.2 generation. | It cannot be assumed to coexist with current Create 1.21.1 builds. |
| Tinkers' Construct | Current mainstream releases in the searched official sources are centered on 1.20.1 Forge/NeoForge and earlier supported versions. | Likely a 1.20.1-era progression profile or a separately curated branch; exact jar needed. |
| Create add-on cluster | Many entries have explicit 1.21.1 NeoForge releases and/or 1.20.1 Forge releases. | A modern Create-oriented branch is plausible, but each add-on must be pinned to the same Minecraft, loader, and Create API generation. |
| Fabric-focused projects | Resquake, Krypton, Lazy Language Loader, and some visual/QoL mods are Fabric-oriented or expose Fabric-only releases in the checked pages. | These suggest a Fabric profile, optional client profile, or version-specific alternatives—not automatic compatibility with a NeoForge server pack. |
| TerraFirmaCraft | Current public releases exist for 1.21.1 NeoForge and 1.20.1 Forge/NeoForge, with significantly different survival/worldgen behavior. | Could be a distinct survival-oriented variant, or a major world-generation/progression dependency within one profile. Verify the actual manifest. |

A plausible high-level reconstruction is that Dawnbreak has had (or considered) multiple generations: an older 1.12.2 technology/progression branch; a 1.20.1 Forge/NeoForge branch; and a more modern 1.21.1 NeoForge Create/automation branch, with some Fabric-specific projects used in separate builds or client-only alternatives. This is a hypothesis inferred from the linked projects' public compatibility, **not a verified release timeline for Dawnbreak**.

---

## 2. Public identity and version search: what is and is not established

### 2.1 Confirmed public repository

[`alacripose/dawnbreak-coders`](https://github.com/alacripose/dawnbreak-coders) is the only directly relevant repository found under the connected GitHub account. Its current public state is too sparse to establish:

- which Minecraft versions Dawnbreak targeted;
- whether the pack used Forge, NeoForge, or Fabric in a given release;
- the exact mod IDs, filenames, file hashes, or dependency versions;
- release names, changelogs, server configs, datapacks, resource packs, or world-generation settings;
- which content belongs to a branch maintained jointly with your partner.

The repository name alone is not enough to identify Dawnbreak's actual pack source. I did not treat unrelated repositories or search hits containing the same word as your work.

### 2.2 False positives worth excluding from the history

- **The Voyager's Kit-Dawnbreak:** an unrelated 2018 CurseForge modpack release series for Minecraft 1.12.2. It is useful only as a warning about name collisions.
- **DawnBreak SMP listings:** public directory results describe a Java-only modded SMP with factions, but the listings do not identify your pack and do not match the supplied list. Do not attribute them to you.
- **Dawnbreak Forest:** a biome name in the unrelated *Adventurer's Beyond* mod. It is not evidence of a Dawnbreak modpack release.
- **Dawn Break (Steam):** a separate non-Minecraft game.

### 2.3 What would establish the version history conclusively

A release's name, icon, or mod-count is not enough. The authoritative artifact is the manifest/lockfile for each distributed build, backed by the exact downloaded files. For every Dawnbreak release, the history should preserve:

1. Pack release ID and human release label.
2. Minecraft version and loader family/version.
3. The pack manifest format and schema version (CurseForge manifest, Modrinth index, Packwiz lockfile, Prism export, or another source).
4. Every mod's project ID, file/version ID, mod ID, file name, download origin, and SHA-256 digest.
5. Required libraries and APIs, even though the supplied curated list intentionally says libraries are not included.
6. Optional client-only mods, server-only mods, datapacks, resource packs, shader packs, and config overrides as separate categories.
7. Removed, replaced, and newly introduced projects between pack releases.
8. Known compatibility exceptions and the reason each one was retained.
9. A world-generation compatibility statement: whether a world may be upgraded, whether old chunks retain their generator, and whether new chunks can be generated safely.

A diff between these files would let us produce a genuine Dawnbreak changelog: what changed, why it changed, which systems it affected, and whether an existing world could move to the new version. The supplied reference list is a strong research index, but it cannot replace those manifests.

---

## 3. Mod-list analysis by system

The sections below interpret each project according to its public purpose where it could be verified. For names whose public source did not establish purpose or compatibility clearly, I explicitly mark the entry as unresolved rather than infer mechanics from its name. Minecraft and loader versions stated below refer to public project pages checked on or around 31 October 2026; they are not proof that Dawnbreak used that exact release.

### 3.1 Create: industrial production, process control, transport, and factories

This is the clearest design identity in the supplied list. The cluster is not merely a collection of decorative Create add-ons. It appears to build a multi-layer industrial simulation: material extraction and conversion, energy, fluid networks, machine status, factory control, automated distribution, storage, and rail logistics.

| Supplied reference | Verified or likely role | Compatibility / evidence note |
|---|---|---|
| [Create](https://github.com/Creators-of-Create/Create) | Base kinetic automation framework: rotating shafts, gears, belts, mechanical power, contraptions, processing machinery, and physical logistics. It is the core dependency for much of the cluster. | The repository link is authoritative, but the uploaded list does not name the exact Create build. Add-ons must match its exact Minecraft, loader, and Create API generation. |
| [Create Diesel Generators](https://github.com/george8188625/Create-Diesel-Generators) | Adds fuel-oriented industrial machinery and energy production. It makes fuels, fluids, and processing chains meaningful parts of a factory rather than treating rotational power as the only energy language. | Public project pages expose 1.21.1 NeoForge and older 1.20.1/1.19.2 branches. Check the selected file, not just the mod name. |
| [Create: Factory Controller](https://github.com/nbcss/create-factory-controller) | Factory-scale monitoring and orchestration. A central display can collect gauges, show machine/network state, organize views, and provide logic or control hooks. | Public 1.21.1 NeoForge and 1.20.1 Forge releases exist. The checked listing notes a compatibility limitation: Extra Gauges can coexist, but its custom gauge types cannot be embedded in Factory Controller dashboards. |
| [Create Extra Gauges](https://github.com/LIUKRAST/CreateExtraGauges) | Extends measurement and logic: integer/logic/string/passive gauges, arithmetic, counters, selectors, and boolean operations. This is a major step from visual machines to inspectable control systems. | Public 1.21.1 NeoForge and 1.20.1 Forge releases surfaced. Verify the exact version pair against Factory Controller. |
| [Create: The Factory Must Grow](https://github.com/DrMango14/Create-The_Factory_Must_Grow) | Heavy industrial expansion: additional production chains, material processing, industrial infrastructure, fluids, and large factory equipment. | Public releases include 1.21.1 NeoForge and 1.20.1 Forge branches; some files are beta. It must be treated as a major progression system, not a harmless decorative add-on. |
| [Create New Age](https://gitlab.com/antarcticgardens/create-new-age/) | Bridges Create to electrical and thermal power: generators, motors, coils, wires, solar/heat systems, and reactor/boiler integration. This creates multiple energy conversion and distribution problems. | Public 1.21.1 NeoForge and older 1.20.1/1.19.2 loader variants surfaced. Exact Botarium/dependency requirements differ by version. |
| [Create: Pantographs & Wires](https://github.com/MisterJulsen/Create-Pantographs-and-Wires) | Adds catenary wires, poles/masts, and pantographs for electrified trains. It links transport infrastructure to energy distribution and visual engineering. | Public 1.21.1 NeoForge files are beta; Create 6 releases have distinct labels/dependencies. |
| [Create Pressure Gauges](https://modrinth.com/mod/create-pressure-gauges) | Diagnostic tool for fluid networks: reports pump distance and remaining pressure/throughput along connected pipe runs. This makes fluid systems observable rather than opaque. | Public Modrinth page identifies Minecraft 1.21.x NeoForge and client/server support. |
| [Create Threaded Trains](https://github.com/MisterJulsen/Create-Threaded-Trains) | Moves train-network calculations to another thread so large rail graphs may be processed alongside the main server tick. | Public builds exist for 1.21.1 NeoForge and older 1.20.1 Forge/Fabric lines. It has a significant thread-safety caveat for add-ons that modify or depend on Create rail internals; test with a copy of the world and the whole add-on set. |
| [Create Mobile Packages](https://github.com/timplay33/Create-Mobile-Packages) | Logistics-network shipping: package depots/ports and mobile carriers move inventory between endpoints. This is a physicalized alternative to a single global inventory. | Public 1.21.1 NeoForge and 1.20.1 Forge release lines surfaced. The 1.21.1 line has specific NeoForge/Create minimums. |
| [Create Repackaged](https://github.com/LIUKRAST/Repackaged) | Extends Create's packaging/logistics ideas; the current project page describes package handling for resources and fluid/energy-related logistics. | Public 1.21.1 NeoForge release is present. Treat it as a Create logistics add-on, not as Secure Shell's package-stream format. |
| [Create Metalwork](https://github.com/AverageAnime/create-metalwork) | Adds a molten-metal and metal-processing layer, with ore/dust/fluid transformations and yield stages. It can make ore refinement a sequence with different efficiencies rather than a one-step recipe. | Public 1.21.1 NeoForge and 1.20.1/1.19.2 branches surfaced. Add-on configs matter because overlapping ore/metal recipes may duplicate or conflict with other metallurgy mods. |
| [Create Sifter / Create Sifting](https://github.com/oierbravo/createsifter) | Adds hand/mechanical sifting and configurable mesh tiers, with filtering and redstone-controlled processing on higher-tier machines. It supplies an early-to-midgame resource-recovery chain. | The repository link resolves to the Create Sifting project family; 1.21.1 NeoForge files exist. The newer line has a Mechanical's Lib dependency. |
| [Create More Vertical Additions](https://github.com/rekales/create-more-vertical-additions) | The current project identity surfaced as **Create More: Vertical Belts**: vertical belt variants improve vertical item transport and compact factory layouts. | Public 1.21.1 NeoForge and 1.20.1 Forge lines surfaced. The project title/slug has changed from the wording in the supplied reference. |
| [Create EZ Stock Ticker](https://github.com/cakeGit/Create-Ez-Stock-Ticker/) | Client-side quality-of-life changes for stock-ticker quantity entry and interaction; reduces friction when setting large item requests or batch sizes. | The current listing appears under the name **Create Easy Stock Ticker**. Confirm the exact JAR/mod ID when deduplicating. |
| [Create Storage (NeoForge)](https://modrinth.com/mod/create-storage-neo-forge) | Tiered storage and linked inventory networks that join Create logistics with expandable item storage. | Public 1.21.1 NeoForge and 1.20.1 Forge lines surfaced; Create minimum versions matter. |
| [Rubberworks](https://github.com/hadron13/Rubberworks) | Reference to a project in the rubber/material-processing space. The exact released functionality and current loader/version were not established conclusively from the available indexed material. | Keep as an unresolved project reference until its selected release/JAR and README are available. Do not assign it an inferred recipe chain. |
| [SteamPowered](https://git.tilera.org/Anvilcraft/SteamPowered) | Steam/industrial technology reference. The supplied link establishes a repository, but the available research did not establish which build, loader, or exact machine set belongs to the Dawnbreak variants. | Verify repository release, dependencies, and Minecraft version before placing it into the modern Create branch. |
| [DenseOres](https://github.com/NewJumper/DenseOres) | Ore-density/resource-distribution reference. Exact current project behavior and compatibility remain unconfirmed from the evidence retrieved. | Treat ore-generation balance and worldgen compatibility as open questions, not confirmed pack mechanics. |

**Interpretation:** this cluster implies a design that values *production as a visible physical process*. Machines are not just crafting recipe buttons. Their placement, power source, material inputs, pressure, network connectivity, throughput, and control signals all matter. For the proposed game, that suggests an industrial simulation whose logic can be understood by inspecting the machine graph, not a single abstract “factory level.”

### 3.2 Refined Storage, inventory networks, and recurring demand

| Supplied reference | Role | Compatibility note |
|---|---|---|
| [Refined Storage](https://github.com/refinedmods/refinedstorage) | Networked item/fluid storage and crafting. Centralizes access without requiring each machine to physically touch every other machine. | Exact main branch/file version not specified in the uploaded list. Keep storage network identity and physical transport as separate concepts. |
| [Extra Disks](https://modrinth.com/mod/extra-disks) | Extends storage capacities beyond the base disk progression. | Public 1.21.1 NeoForge line surfaced. Verify dependency and tier compatibility. |
| [Cable Tiers](https://modrinth.com/mod/cable-tiers) | Adds throughput/upgrade tiers to Refined Storage cables and network devices, changing transfer speed and/or filtering capacity. | Public 1.21.1 NeoForge support surfaced. Exact tier values must come from the selected config/release. |
| [StockBridge (Refined Storage + Create)](https://modrinth.com/mod/stockbridge(refinedstrotage%2Bcreate)) | Exposes Refined Storage inventory to Create logistics through network interfaces so depots, funnels, arms, and stock systems can interact with the digital inventory. | Public 1.21.1/1.20.1 loader builds surfaced. The project slug in the uploaded URL contains the spelling `RefinedStrotage`; preserve that exact source identity when matching files. |
| [Refined Fluid Substitution](https://modrinth.com/mod/refined-fluid-substitution) | Allows fluid requirements to participate in Refined Storage autocrafting without manually substituting filled buckets for each fluid request. | Public 1.21.1 NeoForge/Fabric variants surfaced. Requires Refined Storage. |
| [Create Storage (NeoForge)](https://modrinth.com/mod/create-storage-neo-forge) | Bridges physical storage infrastructure to Create workflows. Listed above as part of the Create cluster; it is relevant here too. | Avoid double-counting the reference in a manifest. |
| [Step Crafter](https://github.com/starforcraft/Step-Crafter) | Adds step-based recursive autocrafting and minimum/maximum stock targets to Refined Storage; it can replenish a resource when stock falls below a minimum. | Public 1.21.1 Fabric and NeoForge builds surfaced. This mod introduces demand-driven production rather than only player-triggered crafting. |

The key separation is between **inventory access** and **physical movement**. Refined Storage can let a player access a remote stock; Create packages, trains, arms, belts, and depots move goods through a spatial network. That contrast is directly applicable to a game with multiple homebases: some resources can be in a shared account/network, while others must be shipped through actual routes with capacity, delays, risk, and transfer costs.

### 3.3 Technology and progression branches beyond Create

| Supplied reference | Role | Version evidence / caution |
|---|---|---|
| [GregTech CEu Modern](https://github.com/GregTechCEu/GregTech-Modern) | Large industrial progression system with staged materials, machines, recipes, energy tiers, and increasingly advanced production. | Public 1.20.1 Forge and 1.21.x NeoForge development/build lines surfaced; the newest 1.21 line has experimental/alpha/beta status in parts. Do not treat a new version label as proof of a stable pack-compatible release. |
| [Tinkers' Construct](https://github.com/SlimeKnights/TinkersConstruct) | Modular tools, material traits, smeltery and alloying progression. It offers a player-facing metallurgy/crafting system distinct from Create automation. | Mainstream release history surfaced around 1.20.1 Forge/NeoForge and earlier versions; do not assume a 1.21.1 file exists for the exact supplied release. |
| [BuildCraft](https://github.com/BuildCraft/BuildCraft) | Legacy industrial automation: pipes, engines, quarries, pumps, and transport. | Official public project line is the old 1.12.2 Forge ecosystem. Treat as a separate old pack generation, unless a specific maintained port is provided. |
| [Calculator](https://github.com/SonarSonic/Calculator) | Legacy technology/crafting system built around calculator-driven recipes, machines, power generation, and specialized tools. | Public project history is centered on 1.12.2. It is not evidence of a modern 1.21.x Create add-on. |
| [Age of Engineering](https://www.curseforge.com/minecraft/modpacks/age-of-engineering) | Not a mod in this inventory: it is a modpack reference. It is likely included as a progression/design source rather than an installed Dawnbreak dependency. | Excluded from the count of 95 mods. |

These technologies should not be merged into one undifferentiated progression tree. GregTech and Tinkers' Construct can each own distinct material/tool/industrial progression. BuildCraft and Calculator are more likely historical branch references, and the *Age of Engineering* pack should be treated as a progression inspiration unless a Dawnbreak manifest says otherwise.

### 3.4 World generation, biomes, terrain, and geology

| Supplied reference | Role | Version/compatibility note |
|---|---|---|
| [Archipelago](https://modrinth.com/datapack/archipelago) | A datapack, not a conventional mod JAR. Generates an island/archipelago-style world and changes the spatial distribution of terrain/biomes. | Public datapack support surfaced across 1.20.x and 1.21.x. Worldgen datapacks must be recorded with the world preset and config, not just the mod list. |
| [BigGlobe](https://github.com/Builderb0y/BigGlobe) | Major world-generation framework with configurable terrain, biomes, ores, flowers, structures, and other features. | The public project line is Fabric-oriented. It needs explicit compatibility testing with other terrain/biome mods and is not a safe assumption for a NeoForge build. |
| [TerraFirmaCraft](https://github.com/TerraFirmaCraft/TerraFirmaCraft) | Major survival and world-generation overhaul: geological progression, terrain/continents, rivers, mountains, flora/fauna, and a different survival economy. | Public 1.21.1 NeoForge and 1.20.1 Forge/NeoForge branches surfaced. TFC changes far more than a cosmetic worldgen layer; it may define a separate Dawnbreak variant. |
| [Lithostitched](https://github.com/Apollounknowndev/lithostitched/) | World-generation/structure integration library and extension point. | This is closer to infrastructure than visible content; include it in dependency/loader accounting even when the curated list excludes libraries. |
| [DenseOres](https://github.com/NewJumper/DenseOres) | Potential resource/ore distribution tuning layer. | Exact behavior and build compatibility unresolved; do not infer its worldgen effect from its name alone. |
| [Chunky](https://github.com/pop4959/Chunky) | Chunk pre-generation for servers/worlds. It can move expensive terrain creation out of live exploration and reduce first-visit spikes. | Exact version is not given. Server-side generation settings and worldgen mod set must be pinned together. |
| [Resquake](https://github.com/polina4096/resquake) | Quake-style movement (bunnyhopping, trimping, sharking) rather than world generation; listed separately here only in the mechanical traversal layer below. | Public README describes a Fabric rewrite; server installation is needed for consistent fall-damage behavior. |

**A major world migration hazard:** terrain generation is not simply a visual asset that can be upgraded at any time. A world created under one generator may contain terrain/biome IDs and chunk-generation assumptions that a later profile no longer reproduces. For Dawnbreak versions, the manifest and world preset must be treated as one compatibility unit. For the proposed game, world generation parameters should be frozen in a per-world generation record; changing the generator for future unexplored territory must be an explicit, versioned world transition.

### 3.5 Plants, agriculture, seasons, and weather

| Supplied reference | Role | Version/compatibility note |
|---|---|---|
| [Dynamic Trees](https://github.com/DynamicTreesTeam/DynamicTrees) | Trees grow as connected structures with branch/leaf networks rather than remaining static blocks. Growth, shape, and leaf distribution are simulated. | Public 1.21.1 multi-loader builds surfaced. The living-tree model is relevant to a persistent ecology simulation. |
| [Dynamic Trees Plus](https://github.com/DynamicTreesTeam/DynamicTreesPlus) | Expands the Dynamic Trees model to more plant-like structures and advanced vegetation. | Public 1.21.1 NeoForge and older 1.20.1 branches surfaced; depends on Dynamic Trees. |
| [Serene Seasons](https://github.com/Glitchfiend/SereneSeasons) | Adds seasonal visual and climate changes; seasons can affect temperatures, snow, and crop growth. | Public 1.21.1 NeoForge and other loader branches surfaced. Seasonal effects must be reconciled with other agriculture mods. |
| [Immersive Weathering](https://github.com/Silversmith-Mods/Immersive-Weathering) | Environmental aging of blocks: moss, rust, cracking, char, icicles, and other weather-driven changes. | The indexed project line surfaced chiefly for 1.20.1 and older in the checked references; do not assume a current 1.21.1 file without checking the exact release. |
| [Water Your Crops](https://www.curseforge.com/minecraft/mc-mods/water-your-crops) | Makes crop survival/growth depend more directly on adequate water/moisture; the public listing describes dry farmland causing crop growth regression or crop loss under configured rules. | The checked page's common file line is 1.20.1 Forge. Exact 1.21.x loader support was not confirmed. |
| [Ecologics](https://github.com/samedifferent/Ecologics) | Vanilla-style biome ecology: flora, small wildlife, and biome-specific features such as coconut palms, crabs, squirrels, walnuts, and penguins. | Public 1.21.1 NeoForge release surfaced. |
| [Create Sifter](https://github.com/oierbravo/createsifter) | Included in the industrial section; it also matters to agricultural/mineral material recovery loops. | See §3.1. |
| [SeedDelight](https://github.com/HiedaCamellia/SeedDelight) | A food/agriculture-related project reference. Its exact current feature set and compatibility were not fully established by the indexed evidence. | Keep marked unresolved until the selected JAR/README is checked. |
| [Ratatouille](https://github.com/TeamStarfruit/Ratatouille) | A Create-adjacent food processing/culinary automation mod reference. | Public 1.21.1 NeoForge and 1.20.1 Forge/NeoForge branches surfaced; verify the exact source version and dependencies. |
| [Create Diesel Generators](https://github.com/george8188625/Create-Diesel-Generators) | Listed in §3.1; it also provides a path for biofuel/fuel production and agricultural-industry coupling depending on the pack's configs/recipes. | Do not infer exact crops/biomass recipes without the selected recipe/config files. |

A separate public repository under your account, [`Agricultural_Enhancements`](https://github.com/alacripose/Agricultural_Enhancements/tree/1.21.1-neoforge), is especially relevant even though it is **not present in the supplied 95-link list**. Its README and build properties describe a 1.21.1 NeoForge agricultural mod (version 0.3.21 in the inspected branch; NeoForge 21.1.73; requiring VapourWare 0.2.36) with:

- an **Irrigation Controller** that pressurizes irrigation pipe networks up to 15 blocks away and supplies sprayers that affect a 3×3 crop/soil area;
- a **Fertilizer Producer** that breaks ingredients into macro-nutrients and produces fertilizer at an NPK ratio of 1:1:1, with storage/output constraints that can jam the machine if nutrient balances are mishandled;
- a **Crop Manager** that tills, plants, and maintains soil nutrition using fertilizer;
- a **Harvester** with destructive and non-destructive modes, where non-destructive harvesting returns growth to zero when supported;
- **Tilled Soil** with moisture and nutrient state, moisture propagation, rainfall/biome-precipitation effects, crop growth consumption, and soft trampling.

This is a direct example of agriculture treated as a material/biological process rather than a recipe list. It is a strong candidate for a Dawnbreak integration comparison, but I did not find it in the uploaded curated references and therefore do not claim it is installed in Dawnbreak.

### 3.6 Wildlife, creature movement, and living-world behavior

| Supplied reference | Role | Version/compatibility note |
|---|---|---|
| [Boids Reforged](https://www.curseforge.com/minecraft/mc-mods/boids-reforged) | Boids-style flocking/herding behavior for entities such as birds and fish; emergent movement can make groups behave as a coordinated flock rather than unrelated pathfinders. | The project's current name surfaced as **Boids** with 1.21.1 multi-loader support. Confirm exact file ID and whether the older Forge project is the same lineage. |
| [Boids Birds](https://github.com/Leclowndu93150/Boids-Birds) | Bird species/content layer for the Boids behavior framework. | Public 1.21.1 NeoForge/Fabric support surfaced. Check the exact dependency version. |
| [Curious Mobs](https://www.curseforge.com/minecraft/mc-mods/curious-mobs) | Changes mob behavior so creatures can move toward a player's last known location after losing aggro, extending pursuit/memory beyond direct line of sight. | The indexed files are centered on older 1.20.1/1.19.x Forge releases; a current 1.21.1 build was not confirmed. |
| [Dynamic Trees](https://github.com/DynamicTreesTeam/DynamicTrees) | Listed above; its growing tree structures are part of the habitat/vegetation simulation. | See §3.5. |
| [Ecologics](https://github.com/samedifferent/Ecologics) | Adds biome-linked wildlife and flora. | See §3.5. |
| [BigGlobe](https://github.com/Builderb0y/BigGlobe) | Alters the landscape and ecological distribution on which wildlife depends. | Fabric-oriented; see §3.4. |

This cluster has a clear connection to the requested game's Rain World-inspired ecosystem. There are at least three distinct levels: (1) an individual creature's internal goal/last-known-target state, (2) group movement such as boids/flocking, and (3) habitat/resource distribution generated by world terrain and plants. A simulation should not collapse those into one “AI quality” slider. Each level should have its own rules and observable evidence.

### 3.7 Construction, traversal, and player-facing interaction

| Supplied reference | Role | Version/compatibility note |
|---|---|---|
| [Effortless Building](https://github.com/huskuraft/effortless) | Shape-based building, placement patterns, mirrors/arrays, clipboard-style copying, and faster structure construction. | Public multi-loader 1.21.1 support surfaced. It is a powerful building tool, not just a cosmetic convenience. |
| [Resquake](https://github.com/polina4096/resquake) | Quake-like movement: bunnyhopping, trimping, sharking and tunable movement values. | Fabric-focused; public README says installing on the server is necessary for consistent fall-damage handling. |
| [Personality](https://github.com/team-abnormals/personality) | Adds sitting, crawling, and movement/animation “gamefeel” interactions. | The official Team Abnormals project lists Forge and a 1.20.1 line; Blueprint is a dependency. |
| [Mouse Tweaks](https://github.com/YaLTeR/MouseTweaks) | Improves inventory drag/scroll interactions, reducing mechanical friction in item handling. | Client-side UX; exact build must match loader/Minecraft profile. |
| [Minecraft Smooth Scrolling](https://github.com/SmajloSlovakian/Minecraft-Smooth-Scrolling) | Smooth scrolling in chat, hotbar, inventory, server/world lists, and resource-pack lists. | The source describes a Fabric mod; do not assume it can be used in a NeoForge-only profile. |
| [Pickup Notifier](https://github.com/Fuzss/pick-up-notifier) | Makes item pickup events more visible, improving feedback when collecting drops and resources. | Loader and exact release need to be pinned. |
| [Enhanced Tooltips](https://modrinth.com/mod/tooltips-enhanced) | Adds contextual item information such as tool durability/mining speed, armor stats, enchantment descriptions, and food nutrition/saturation/effects. | There are similarly named Enhanced Tooltips projects. The supplied link resolves to one particular project; match the actual mod ID before conflating it with other projects of the same name. |
| [Jade](https://github.com/Snownee/Jade) | In-world inspection overlay for blocks/entities/machines. Especially valuable for understanding modded machine state. | API/loader version must match the relevant pack branch. |
| [Searchables](https://github.com/jaredlll08/searchables) | Search UI support/library used by other mods' searchable lists and menus. | Treat as infrastructure/dependency rather than a content feature. |
| [Camera Overhaul](https://github.com/Mirsario/Minecraft-CameraOverhaul) | Camera behavior/feel changes tied to player motion. | Client-facing; confirm exact release and loader before assigning to a build. |
| [Minecraft AR Mod](https://github.com/mt1006/mc-ar-mod) | The linked project is an experimental asynchronous frame-reprojection/AR-style visual prototype, not a general gameplay feature. | The checked project material describes a proof-of-concept Fabric 1.20.1 line and warns that it can hurt main-thread performance even when disabled. Treat as experimental, not a baseline optimization. |

### 3.8 Audio, weather presentation, and environmental feedback

| Supplied reference | Role | Version/compatibility note |
|---|---|---|
| [AmbientSounds](https://github.com/CreativeMD/AmbientSounds) | Rich biome/environment ambience with custom sound engines and sound states responsive to the environment. | Public pages show broad 1.21.x support and multiple loaders; requires CreativeCore. |
| [Cool Rain](https://github.com/Leclowndu93150/Cool-Rain) | Adds different rain sounds depending on the material/surface: glass, water, lava/magma, foliage, metal, wool; volume responds to proximity and surrounding blocks. | Public pages list 1.21.x and 1.20.1 files; loader support differs by release (Fabric/NeoForge surfaced). |
| [Presence Footsteps](https://github.com/Sollace/Presence-Footsteps) | Surface-aware player footsteps and movement audio. | Client-side sound presentation; check the chosen build's loader and compatibility. |
| [Matmos Ambient Sound](https://modrinth.com/mod/matmos-ambient-sound) | Environmental and interaction soundscape, with spatial sources, weather, biome, indoor/outdoor, cave, and Nether behavior. | Public pages describe 1.18.2–1.21.8 and newer support; requires TCTCore. |
| [Biome Music](https://github.com/someaddons/biomemusic) | Adjusts music delay/variety and improves music selection for modded biomes. | Public 1.21.x/NeoForge and Fabric releases surfaced. |
| [Sound Physics Remastered](https://www.curseforge.com/minecraft/mc-mods/sound-physics-remastered) | Acoustic occlusion, reverberation, and propagation behavior that makes caves, enclosed spaces, and materials sound different. | Verify a build compatible with the specific Minecraft/loader profile. |
| [Immersive Thunder](https://www.curseforge.com/minecraft/mc-mods/immersivethunder) | Weather/thunder audiovisual enhancement. | Exact selected build and loader were not confirmed in this research pass. |
| [Cool Rain](https://github.com/Leclowndu93150/Cool-Rain) | Also a physical-material audio system; listed once in the manifest but relevant to both weather and environmental presentation. | Avoid counting the same project twice. |

The pack appears to treat sound as world information, not just decoration: rain communicates what surface it strikes, footsteps communicate ground material, music changes with biome, and ambience distinguishes enclosed/exposed spaces. The game design could adopt the same principle for settlement feedback: power hums, machine load, water movement, distant creature calls, structural stress, approaching waves, and weather should help players infer simulation state without opening a dashboard.

### 3.9 Performance, rendering, networking, and stability

This is the largest and most compatibility-sensitive group. Several entries are alternative rendering paths or low-level mixin/runtime patches. Their presence in one reference inventory does not establish that they all belong together or that they are all enabled at once.

| Supplied reference | Role | Key caveat |
|---|---|---|
| [Sodium](https://github.com/CaffeineMC/sodium) | Optimizes terrain rendering. | Exact mod loader and Sodium branch must match all dependent rendering add-ons. |
| [ImmediatelyFast](https://github.com/RaphiMC/ImmediatelyFast) | Batches/optimizes immediate rendering work for entities, block entities, particles, text, and GUI. | Verify compatibility with the exact rendering pipeline. |
| [FerriteCore](https://github.com/malte0811/FerriteCore) | Reduces memory use, especially from model/state data. | Core optimization layer; use matched loader release. |
| [Lithium](https://github.com/CaffeineMC/lithium) | Optimizes game logic/tick hot paths. | Not a guarantee of identical behavior under every mixin combination; pin and test. |
| [ModernFix](https://github.com/embeddedt/ModernFix) | Broad performance, memory, startup, and bug-fix optimization. | Overlaps with other optimizers in some areas; profile rather than assume cumulative gains. |
| [Krypton](https://github.com/astei/krypton) | Network protocol/stack optimization. | Fabric/Quilt-oriented in the checked release ecosystem; don't list it as a universal NeoForge dependency. |
| [Reese's Sodium Options](https://github.com/FlashyReese/reeses-sodium-options) | Alternate/expanded Sodium options UI. | Requires a compatible Sodium/options API version. |
| [Sodium Dynamic Lights](https://github.com/txnimc/SodiumDynamicLights) | Dynamic-light behavior integrated with Sodium. | Rendering backend-specific; verify the exact fork/build. |
| [Sodium Extras](https://github.com/txnimc/SodiumExtras) | Additional rendering/visual settings for Sodium. | Requires matching Sodium and options infrastructure. |
| [Sodium Leaf Culling](https://github.com/txnimc/SodiumLeafCulling) | Improves culling of leaves/foliage for rendering performance. | Visual compatibility depends on block models/resource packs and Sodium version. |
| [Sodium Options API](https://github.com/txnimc/SodiumOptionsAPI) | API used by Sodium option integrations. | Library/API role; likely part of the omitted dependency accounting rather than an end-user feature. |
| [Flywheel](https://github.com/Engine-Room/Flywheel) | Rendering engine/library used for Create's animated instanced visuals. | Important Create dependency/path; exact branch must match Create. |
| [Distant Horizons](https://gitlab.com/distant-horizons-team/distant-horizons) | Far-distance LOD rendering to display terrain beyond normal render distance. | It changes rendering workload and visual representation; do not assume it is compatible with Voxy or every shader/render mod. |
| [Voxy](https://github.com/MCRcortex/voxy) | Alternative/different high-distance voxel/LOD renderer. | Treat as a separate rendering experiment/profile until compatibility is proven. Its coexistence with Distant Horizons is not established by the reference list. |
| [Accelerated Rendering](https://github.com/Argon4W/AcceleratedRendering) | GPU/compute-oriented rendering acceleration. | Requires a capable OpenGL 4.6 path in the checked project description. Hardware/driver coverage must be tested. |
| [Accelerated Recoiling](https://github.com/wiyuka-owo/AcceleratedRecoiling) | Optimizes entity collision/pushing/cramming calculations while attempting to retain vanilla behavior. | Low-level behavior patch; test multiplayer entity interactions and collision edge cases. |
| [TT20](https://github.com/snackbag/tt20) | TPS-oriented timer behavior changes intended to keep actions feeling responsive under low TPS. | This is not necessarily a semantics-preserving optimization: depending on configured hooks, elapsed/tick-based gameplay behaviors can change when TPS is low. Test crop growth, breeding, fluids, sleep, projectiles, and other timer-dependent systems rather than calling it purely performance-neutral. |
| [Mercuryium](https://github.com/tcgqimingxc/mercuryium-mod) | Performance-related project reference. | Exact current implementation, build, and compatibility were not established here; treat as unresolved pending source/JAR. |
| [Redirected](https://github.com/txnimc/Redirected) | Small memory/enum-array allocation optimization. | Multi-loader project with 1.21.1 support surfaced; verify the exact selected file. |
| [Neruina](https://github.com/Bawnorton/Neruina) | Error containment/recovery for ticking entities and block entities to prevent one broken object from repeatedly crashing the world. | A recovery mechanism is not proof that a mod bug is harmless; preserve crash/error reports and affected entity identity. |
| [MixinTraceReforged](https://github.com/txnimc/MixinTraceReforged) | Diagnostics for mixin stack traces and mod conflict investigation. | Developer/debug utility, not a runtime gameplay system. |
| [Chunky](https://github.com/pop4959/Chunky) | Pregenerates chunks to reduce first-visit generation spikes on servers. | Must be run with the intended worldgen mods/config active. |
| [Lazy Language Loader](https://github.com/ChachyDev/lazy-language-loader) | Reloads language data without rebuilding all resources when changing the client language. | Fabric-only in the current public project line; client-side. |
| [Shuttfup](https://modrinth.com/mod/shuttfup) | The current public project is named **Stfu** and targets client annoyances/performance/loading and UI noise. | Fabric/Quilt-oriented in the current indexed page. See possible duplicate/alias with the separate `Stfu` GitHub reference. |
| [Stfu](https://github.com/ItsFelix5/Stfu) | Appears closely related to the Shuttfup/Stfu project lineage. Its feature set includes disabling startup advice/warnings, toasts, narrator/Realms notifications, chat/particle/HUD noise, and other annoyances. | Do not install both URLs as separate mods without comparing mod IDs and exact files; they may be the same project or a fork/renamed distribution. |
| [No More Knockback Latency](https://modrinth.com/mod/no-more-knockback-latency) | Removes the historical ~150 ms knockback delay and can provide more immediate feedback. | Public compatibility is 1.20.1/1.20.6 and multiple loaders; the exact pack build must match. It affects player feel/network response, not only rendering. |

**Compatibility note:** Distant Horizons, Voxy, Sodium, Sodium add-ons, Flywheel, Accelerated Rendering, and other render-path mods should be tracked as an explicit compatibility matrix. A list of mod names alone cannot tell whether a given profile has one renderer, an experimental alternative, or a tested combined setup. Similarly, low-level mixin/tick modifications should each have a test suite covering their specific behavioral claim.

### 3.10 Remaining utility, content, and unresolved references

These references are still important to preserve, even where the current search pass did not establish a detailed implementation or exact supported build.

| Supplied reference | Best-supported classification | What remains to verify |
|---|---|---|
| [Optical](https://github.com/luccaPossamai/optical) | Unresolved project reference; likely in the client/rendering/visual category from its linked repository context, but not enough evidence was retrieved to state its exact job. | Read the selected release README and mod metadata; verify Minecraft version and loader. |
| [Rubberworks](https://github.com/hadron13/Rubberworks) | Unresolved industrial/material project. | Exact recipes, features, loader, and release. |
| [SteamPowered](https://git.tilera.org/Anvilcraft/SteamPowered) | Unresolved steam/technology project. | Exact branch and runtime compatibility. |
| [DenseOres](https://github.com/NewJumper/DenseOres) | Unresolved ore-generation/material project. | Confirm whether it changes ore density, drops, worldgen, or a separate processing mechanic. |
| [SeedDelight](https://github.com/HiedaCamellia/SeedDelight) | Agriculture/food-oriented project reference. | Exact feature and supported version. |
| [Resquake](https://github.com/polina4096/resquake) | Quake-style movement; described in §3.7. | Match Fabric build and server/client arrangement. |
| [Minecraft Camera Overhaul](https://github.com/Mirsario/Minecraft-CameraOverhaul) | Camera-motion/presentation change; described in §3.7. | Exact release and compatibility with other camera/movement mods. |
| [Countered's Smooth Steps](https://www.curseforge.com/minecraft/mc-mods/countereds-smooth-steps) | Movement/step interaction and presentation utility. | Exact feature details and selected build. |
| [Matmos Ambient Sound](https://modrinth.com/mod/matmos-ambient-sound) | Environmental audio; described in §3.8. | TCTCore version and compatibility with AmbientSounds/Sound Physics Remastered. |
| [Immersive Thunder](https://www.curseforge.com/minecraft/mc-mods/immersivethunder) | Weather audio/visual presentation. | Exact selected file, loader, and overlap with Cool Rain/Matmos. |
| [ReplayMod](https://github.com/ReplayMod/ReplayMod) | Replay capture/editing and cinematic observation tooling. | Supported versions and loader; check whether it is used for player-facing content capture rather than normal gameplay. |
| [Minecraft Smooth Scrolling](https://github.com/SmajloSlovakian/Minecraft-Smooth-Scrolling) | UI scrolling; described in §3.7. | Fabric version/file. |
| [Create Pressure Gauges](https://modrinth.com/mod/create-pressure-gauges) | Create fluid diagnostics; described in §3.1. | Ensure it is not just a reference for a future branch. |
| [Tidal](https://github.com/Icywhenhot/Tidal) | Project reference whose current indexed lineage may have changed name to Wavify; a beach/ocean tidal-wave effect is described by the current project page. | Confirm whether the Dawnbreak item corresponds to the old Tidal source, the Wavify project, or a particular fork. |
| [Create Storage NeoForge](https://modrinth.com/mod/create-storage-neo-forge) | Create/linked storage; described in §3.2. | Exact version. |
| [Extra Disks](https://modrinth.com/mod/extra-disks) | Refined Storage capacity extension; described in §3.2. | Exact file. |
| [Cable Tiers](https://modrinth.com/mod/cable-tiers) | Refined Storage capacity/throughput upgrade; described in §3.2. | Exact file. |
| [StockBridge](https://modrinth.com/mod/stockbridge(refinedstrotage%2Bcreate)) | Refined Storage/Create bridge; described in §3.2. | Exact file and source spelling/mod ID. |
| [Create Mobile Packages](https://github.com/timplay33/Create-Mobile-Packages) | Package-based physical distribution; described in §3.1. | Exact file and dependency. |
| [Create Repackaged](https://github.com/LIUKRAST/Repackaged) | Package logistics; described in §3.1. | Exact file and dependency. |
| [Create Factory Controller](https://github.com/nbcss/create-factory-controller) | Machine monitoring/control; described in §3.1. | Dashboard/gauge compatibility. |
| [Create Extra Gauges](https://github.com/LIUKRAST/CreateExtraGauges) | Gauge logic; described in §3.1. | Factory Controller interaction. |
| [Create Diesel Generators](https://github.com/george8188625/Create-Diesel-Generators) | Fuel production/energy; described in §3.1. | Exact fuel recipe set. |
| [Create The Factory Must Grow](https://github.com/DrMango14/Create-The_Factory_Must_Grow) | Industrial progression; described in §3.1. | Beta/alpha branch stability. |
| [Create Metalwork](https://github.com/AverageAnime/create-metalwork) | Metalworking and molten-metal chain; described in §3.1. | Recipe overlap and configs. |
| [Create New Age](https://gitlab.com/antarcticgardens/create-new-age/) | Electricity/heat; described in §3.1. | Dependencies per version. |
| [Create Pantographs and Wires](https://github.com/MisterJulsen/Create-Pantographs-and-Wires) | Electrified train line; described in §3.1. | Create 6 / DragonLib versions. |
| [Create Threaded Trains](https://github.com/MisterJulsen/Create-Threaded-Trains) | Train calculation threading; described in §3.1. | Thread-safety with all rail addons. |
| [Create Sifter](https://github.com/oierbravo/createsifter) | Mechanical/hand sifting; described in §3.1. | Mechanical's Lib and version. |
| [Create EZ Stock Ticker](https://github.com/cakeGit/Create-Ez-Stock-Ticker/) | Stock ticker UX; described in §3.1. | Current project name and ID. |

The “remaining” table intentionally includes repeated project references only where their original role has already been explained. In a real manifest inventory, each JAR/project should appear once; this report repeats a few for cross-reference rather than implying duplicate installation.

---

## 4. The three non-mod references in the uploaded file

The first three URLs are not entries in the 95-project mod list:

1. [Victor Taelin Gist](https://gist.github.com/VictorTaelin/91837951a5ce5b38f341ec1ba1df6449) — an algorithm/source reference. The supplied file does not state which Dawnbreak system it informed.
2. [Greedy and Backtracking](https://blackflow.co.uk/custom-software-development/greedy-and-backtracking/) — an algorithmic reference. It may be relevant to search/planning/solver design, but the list does not specify its exact intended application.
3. [Age of Engineering](https://www.curseforge.com/minecraft/modpacks/age-of-engineering) — a distinct modpack reference, not a Dawnbreak mod. It may have been included as progression research or inspiration.

These should be stored as design/research references with an attribution and a short “used for” note, rather than copied into the mod manifest.

---

## 5. What the list says about Dawnbreak's design identity

This is an inference from the set of projects, not a statement from a Dawnbreak README.

### 5.1 The central axis appears to be physical industry plus logistics

The Create cluster is unusually broad: base kinetic machinery, industrial fuel, metalworking, sifting, gauge logic, factory dashboards, stock tickers, mobile packages, trains, electrification, vertical belts, and storage bridges. It implies a pack where factories are intended to become large systems with observable production state and meaningful distribution.

This is more specific than “a tech modpack.” The combination points toward factories that can:

- extract or acquire raw materials;
- separate, wash, sift, crush, melt, cast, alloy, or otherwise refine inputs;
- power machines through rotational, fuel, electrical, and possibly thermal systems;
- monitor pressure, inventory, gauge state, and production levels;
- use logic or stock thresholds to control machines;
- package and ship goods across a rail/logistics network;
- feed remote inventories or separate settlements through an explicit network bridge.

That is a strong systems reference for the proposed game. A city could have districts that specialize in mining, primary refining, metallurgy, energy, agriculture, machine assembly, logistics, and defensive production. Its industrial UI should expose actual bottlenecks: missing input, blocked output, lack of power, low fluid pressure, train congestion, or a stock target that has not been fulfilled.

### 5.2 It appears to value measurable machine state

Factory Controller, Extra Gauges, Pressure Gauges, stock ticker UX, and Refined Storage stock management point toward an important design value: **automation should be inspectable**. The player should be able to see the thresholds and state behind an automated decision. That is compatible with the existing design goal of avoiding opaque autonomous agents.

For the game, this means automation rules should be modeled as declarative conditions and actions with a visible reason: “produce ammunition because the homebase reserve is below its minimum,” “reroute because the freight buffer is full,” or “suspend because the steam manifold is under pressure.” It should be possible to inspect the exact sensor inputs and the rule that fired.

### 5.3 Logistics may be physical, networked, or hybrid

Create trains and packages represent physical delivery with path capacity and travel time. Refined Storage represents network-addressable inventory. StockBridge and Create Storage bridge these concepts. This is a particularly useful design pattern for a game with multiple persistent homebases:

- A homebase has its own local warehouses and factory buffers.
- A trade/industrial network may expose selected inventories remotely.
- A physical expedition train/convoy still has cargo capacity, a route, a delay, and a chance of interception or loss.
- A shared network may move data/requests instantly but cannot magically make a resource appear at a remote battlefield unless a physical delivery path exists.

This prevents the familiar design problem where every base becomes an arbitrary view of one global inventory and geography stops mattering.

### 5.4 The pack balances technology against a living world and environmental presentation

Dynamic Trees, Dynamic Trees Plus, Boids, Boids Birds, Curious Mobs, Ecologics, Serene Seasons, TerraFirmaCraft, BigGlobe, Archipelago, Immersive Weathering, and the weather/audio mods show a separate interest: the world is not meant to be only a flat factory canvas. It has vegetation, climate, terrain, wildlife, and environmental character.

That has direct consequences for the tower-defense design. Clearing a forest could change sightlines and routes but also remove habitat and food. A quarry could supply ore but disrupt water/soil. A seasonal shift could change crop yields, river behavior, creature migration, or road maintenance. Wildlife should not only be hostile units to kill; their populations and behavior should respond to habitat changes.

### 5.5 Performance is treated as a system constraint, not an afterthought

The list includes memory, rendering, tick, network, culling, collision, replay, and mixin-debug tools. The likely lesson is that a rich modded environment demands careful performance engineering. For the proposed game, performance must be separated by simulation layer: active tactical entities, nearby ecology, distant world state, factory networks, and persistence/streaming. High-distance rendering should not force all distant creatures and machines to tick at the same fidelity as the active battlefield.

---

## 6. Compatibility risks and release archaeology

### 6.1 The actual pack is a product of exact files, not project names

A project page can support 1.21.1, but a particular file may support only Fabric; another file for the same project may support NeoForge. One add-on may require Create 6.0.9, while another branch targets Create 0.5.1. The mod name is not enough to determine whether two JARs can coexist.

Each variant must pin:

- Minecraft exact version (not only “1.21”);
- loader family and exact build (Forge, NeoForge, Fabric, Quilt);
- Java major version;
- exact Create version for Create add-ons;
- API/library versions (Flywheel, Ponder, Registrate, Architectury, Cloth Config, Mod Menu, Balm, Blueprint, etc., where actually required);
- server/client/both environment;
- worldgen datapacks and their load order;
- configs, tags, KubeJS/CraftTweaker scripts, and datapack overrides.

### 6.2 Loader-family collisions are visible in the reference set

Several entries have Fabric-oriented compatibility in their current release ecosystem (Resquake, Krypton, Lazy Language Loader, Smooth Scrolling, and some Sodium add-ons). Others have clear NeoForge/Forge Create releases. This is not a reason to assume the pack is inconsistent; it is a reason to treat the references as multiple profiles or version branches until the actual manifests prove a single loader arrangement.

### 6.3 Some names likely refer to aliases, renamed projects, or duplicate distribution links

- **Shuttfup / Stfu:** the Modrinth slug and the GitHub source name may refer to the same Stfu project lineage or a fork/renamed distribution. Compare mod ID, version, and JAR digest before counting as two installed mods.
- **Tidal / Wavify:** the repository reference may point to a project that has since evolved or been renamed. Verify the exact release lineage.
- **Create More Vertical Additions / Create More: Vertical Belts:** the public project title surfaced in the latter form; compare exact file identity.
- **Create EZ Stock Ticker / Create Easy Stock Ticker:** public name appears normalized to Easy Stock Ticker.
- **Create Sifter / Create Sifting:** project title has evolved; use the file's mod ID/version.
- **Enhanced Tooltips:** multiple projects with similar titles exist. Match the link to the correct project ID, not the display name.
- **Boids Reforged / Boids and Boids Birds:** confirm whether the older project and current project are the same lineage and which dependency set is used.

### 6.4 Rendering and tick optimizers require compatibility baselines

A pack with Sodium, add-ons, Distant Horizons, Voxy, Flywheel, and GPU/compute experiments needs an explicit matrix. Do not interpret “more optimizers” as “more performance.” They may hook the same rendering paths, change culling assumptions, or require different loaders/drivers. Record at least:

- clean launch and world load;
- average and 1% low frame time in a fixed scene;
- memory use at startup and after long sessions;
- server MSPT/TPS under a fixed Create factory workload;
- entity/collision stress scene;
- chunk generation and view-distance load;
- Create contraption and train scene;
- shader/LOD interactions (if present);
- crash and mixin trace output.

TT20-like timing adjustments deserve a separate semantic regression suite because a lower perceived delay can be achieved by changing game-time behavior. Crop growth, breeding, fluids, TNT, sleep, projectiles, and other timer-driven mechanics should be compared against the unmodified baseline.

---

## 7. Translating Dawnbreak's systems into the proposed game

The strongest reusable concepts are not individual Minecraft blocks; they are the simulation contracts between systems.

### 7.1 Industrial graph

Represent each factory as a directed graph of sources, machines, buffers, and destinations. Each machine has explicit input/output slots, process duration, energy demand, heat/pressure constraints, and failure state. The graph should support:

- item throughput per tick or production interval;
- fluid volume and pressure loss;
- electrical load, generation, storage, and brownout behavior;
- mechanical power demand and capacity;
- thermal generation, transfer, and dissipation;
- machine state telemetry and event logs;
- stock thresholds and control rules;
- physical transport capacity and travel time.

Don't use one global “power” number for kinetic, electrical, thermal, and fuel systems. Conversion devices should own their conversion ratio and losses.

### 7.2 Warehouse and shipping model

Use two distinct abstractions:

1. **Inventory network:** a logical set of authorized storage nodes that exposes counts and can reserve/claim resources. This mirrors Refined Storage.
2. **Logistics graph:** physical edges with capacity, speed, queueing, blockage, cargo and route state. This mirrors belts, packages, and trains.

A remote homebase can be on the same inventory network only if the design explicitly grants it that connection. Physical deployment still needs a shipment/route. This preserves the significance of geography, raids, and defended corridors.

### 7.3 Living agriculture and plant morphology

A plant should have a persistent state, not just an age integer. Relevant state might include species, growth stage, branch graph, leaf canopy, moisture, nutrients, sunlight, temperature, biome compatibility, damage, and reproduction status. Soil has nutrient/water state; crop growth consumes nutrients; rain and season modify moisture; harvest can be destructive or non-destructive. These state dimensions fit the user's cuboid voxel shaper idea: a voxel profile provides the geometric growth envelope, while the plant's physiological rules determine which regions are occupied and when.

### 7.4 Ecology and behavior

Use separate individual and group behavior layers. A creature can track threat, prey, food, den, social bonds, and last-known position. Flocks/herds use a group-motion model, but individual decisions can break a flock when hunger, danger, mating, migration, or injury changes the local goal. A biome/season/resource layer supplies the environmental state the behavior consumes.

### 7.5 Tactical defense informed by a factory economy

A tower or defensive machine should be more than a purchased damage number. It might require a feedstock, ammunition, power, heat management, crew, line-of-sight, repair parts, and resupply. A turret can be powerful but idle because an ammunition belt is blocked; a high-energy cannon may force a local grid upgrade; an automated rail delivery can keep distant outposts supplied if the line remains secure.

### 7.6 Versioned worlds

A persistent world should store its generation profile, content registry, and compatibility contract. The save must know which worldgen algorithms, biome IDs, structure rules, block/entity definitions, recipes, and simulation semantics were used when it was created. Mod updates should be classified as:

- content-compatible (new content only, old IDs and rules preserved);
- data migration required (explicit conversion with a verifiable migration report);
- forward-only generation change (old chunks remain as-is; only new regions use a new profile);
- incompatible (refuse to load the world under that profile).

This is especially important if Dawnbreak has TFC, BigGlobe, Archipelago, Dynamic Trees, or other generator changes across releases.

---

## 8. Recommended next evidence collection for Dawnbreak

To turn this report into a true history rather than a reference-list analysis, the best artifacts are:

1. **One manifest per distributed Dawnbreak version.** CurseForge `manifest.json`, Modrinth `modrinth.index.json`, Packwiz `pack.toml` plus lockfile, Prism export, or whichever format was distributed.
2. **The actual mod JAR inventory for each variant.** Include file hashes; filenames alone may be ambiguous where projects fork/rename.
3. **The server pack and client pack separately.** This identifies client-only rendering/audio/QoL files and server-side simulation dependencies.
4. **Configs/scripts/datapacks.** These can be as important as the mod versions for recipes, world generation, Create processing balance, seasons, ecology, and performance.
5. **Release/change history.** Pack version labels, update notes, known issues, and worlds that were migrated or intentionally kept on older builds.
6. **Partner-owned public distribution/repository location if applicable.** I did not guess the partner's account or attribute unrelated DawnBreak listings to them.

With those records, we can compute a per-version mod diff, separate common/core mods from branch-specific mods, identify dependency and loader changes, and make an accurate graph of Dawnbreak's evolution. The current report deliberately does not claim that the 95 linked projects were all used in a single Dawnbreak release.

---

## 9. Source register and provenance

### User-provided source

- `references.md` uploaded in this conversation. The 95 mod/project links are the scope of the mod-list review; the first three links are separate research references. The source includes the note “Libraries are not included in this list.”

### Dawnbreak identity and false-positive checks

- [`alacripose/dawnbreak-coders`](https://github.com/alacripose/dawnbreak-coders) — repository metadata/history; no manifest/readme/version history was visible during this inspection.
- [The Voyager's Kit CurseForge page](https://www.curseforge.com/minecraft/modpacks/the-voyagers-kit/files/all) — unrelated 1.12.2 pack with historical “Dawnbreak” file names. It is cited only to explicitly exclude this false positive.
- Other search results for DawnBreak SMP, Steam's Dawn Break, and another mod's Dawnbreak Forest were also excluded as unrelated.

### Direct project pages and useful primary references

- [Create](https://github.com/Creators-of-Create/Create)
- [Create Diesel Generators](https://github.com/george8188625/Create-Diesel-Generators)
- [Create Factory Controller](https://github.com/nbcss/create-factory-controller)
- [Create Extra Gauges](https://github.com/LIUKRAST/CreateExtraGauges)
- [The Factory Must Grow](https://github.com/DrMango14/Create-The_Factory_Must_Grow)
- [Create New Age](https://gitlab.com/antarcticgardens/create-new-age/)
- [Create Pantographs & Wires](https://github.com/MisterJulsen/Create-Pantographs-and-Wires)
- [Create Threaded Trains](https://github.com/MisterJulsen/Create-Threaded-Trains)
- [Create Mobile Packages](https://github.com/timplay33/Create-Mobile-Packages)
- [Create Metalwork](https://github.com/AverageAnime/create-metalwork)
- [Create Sifting](https://github.com/oierbravo/createsifter)
- [Create Pressure Gauges](https://modrinth.com/mod/create-pressure-gauges)
- [Create Storage](https://modrinth.com/mod/create-storage-neo-forge)
- [Refined Storage](https://github.com/refinedmods/refinedstorage)
- [Extra Disks](https://modrinth.com/mod/extra-disks)
- [Cable Tiers](https://modrinth.com/mod/cable-tiers)
- [StockBridge](https://modrinth.com/mod/stockbridge(refinedstrotage%2Bcreate))
- [Refined Fluid Substitution](https://modrinth.com/mod/refined-fluid-substitution)
- [Step Crafter](https://modrinth.com/mod/step-crafter)
- [GregTech CEu Modern](https://github.com/GregTechCEu/GregTech-Modern)
- [Tinkers' Construct](https://github.com/SlimeKnights/TinkersConstruct)
- [BuildCraft](https://github.com/BuildCraft/BuildCraft)
- [Calculator](https://github.com/SonarSonic/Calculator)
- [TerraFirmaCraft](https://github.com/TerraFirmaCraft/TerraFirmaCraft)
- [BigGlobe](https://github.com/Builderb0y/BigGlobe)
- [Archipelago datapack](https://modrinth.com/datapack/archipelago)
- [Dynamic Trees](https://github.com/DynamicTreesTeam/DynamicTrees)
- [Dynamic Trees Plus](https://github.com/DynamicTreesTeam/DynamicTreesPlus)
- [Boids](https://www.curseforge.com/minecraft/mc-mods/boids-reforged)
- [Boids Birds](https://github.com/Leclowndu93150/Boids-Birds)
- [Ecologics](https://github.com/samedifferent/Ecologics)
- [Serene Seasons](https://github.com/Glitchfiend/SereneSeasons)
- [Immersive Weathering](https://github.com/Silversmith-Mods/Immersive-Weathering)
- [AmbientSounds](https://github.com/CreativeMD/AmbientSounds)
- [Cool Rain](https://github.com/Leclowndu93150/Cool-Rain)
- [MAtmos](https://modrinth.com/mod/matmos-ambient-sound)
- [Biome Music](https://github.com/someaddons/biomemusic)
- [Resquake](https://github.com/polina4096/resquake)
- [Effortless Building](https://github.com/huskuraft/effortless)
- [Personality](https://github.com/team-abnormals/personality)
- [Sodium](https://github.com/CaffeineMC/sodium)
- [Lithium](https://github.com/CaffeineMC/lithium)
- [FerriteCore](https://github.com/malte0811/FerriteCore)
- [ImmediatelyFast](https://github.com/RaphiMC/ImmediatelyFast)
- [ModernFix](https://github.com/embeddedt/ModernFix)
- [Krypton](https://github.com/astei/krypton)
- [Distant Horizons](https://gitlab.com/distant-horizons-team/distant-horizons)
- [Voxy](https://github.com/MCRcortex/voxy)
- [Accelerated Rendering](https://github.com/Argon4W/AcceleratedRendering)
- [Accelerated Recoiling](https://github.com/wiyuka-owo/AcceleratedRecoiling)
- [TT20](https://github.com/snackbag/tt20)
- [Neruina](https://github.com/Bawnorton/Neruina)
- [No More Knockback Latency](https://modrinth.com/mod/no-more-knockback-latency)
- [Lazy Language Loader](https://github.com/ChachyDev/lazy-language-loader)
- [Stfu](https://github.com/ItsFelix5/Stfu)
- [Enhanced Tooltips](https://modrinth.com/mod/tooltips-enhanced)
- [Minecraft Smooth Scrolling](https://github.com/SmajloSlovakian/Minecraft-Smooth-Scrolling)
- [Consistent Block Drops](https://github.com/tnoctua/consistent-block-drops)
- [Agricultural Enhancements (your separate public mod repository)](https://github.com/alacripose/Agricultural_Enhancements/tree/1.21.1-neoforge)

### Research notes

- Compatibility values are time-sensitive; check the selected file's exact Minecraft, loader, and dependency versions before assembling a profile.
- “Supported” does not mean “tested together.” A mod's project page establishes its own release claims, not compatibility with every other project in this list.
- Version conclusions about Dawnbreak are inferences until release manifests or file inventories are provided.

### Additional Dawnbreak inventory verification (31 October 2026)

Two entries in the uploaded `references.md` list needed explicit rows in the mod analysis: **Particle Core** and **Just Enough Items (JEI)**. Particle Core provides client-side particle culling and configurable per-type particle reduction, with public loader variants including NeoForge and Fabric; JEI is the item/recipe browser used to inspect the large set of processing chains. For JEI, note the server-side boundary change: up through Minecraft 1.21.1 it can run client-only with some features disabled, while from 1.21.2 onward full modded recipe synchronization requires server installation. See [Particle Core's source](https://github.com/fzzyhmstrs/pc), [JEI's source](https://github.com/mezz/JustEnoughItems), and the public project compatibility notes. <Cite refs={['turn803362search1','turn803362search2','turn803362search3','turn803362search6']}/>


# Appendix: Dawnbreak, Rainworld: Coalescence, and the Coalescent Nights Community


---

## Project and community identity correction (31 October 2026)

This section supersedes any earlier wording in this report that treated **Coalescent Nights** as the name of a modpack or as a simple public rebrand of Dawnbreak.

### The three distinct identities

The project's current identity is best represented as three related but separate layers:

1. **Coalescent Nights — the community.** A small, multi-game gaming community whose main focus is Minecraft. It also supports *Don't Starve*, *Deadlock*, *Roblox*, *Team Fortress 2*, and other games. Community members can socialize across games and arrange community events.
2. **Rainworld: Coalescence — the Minecraft project.** This is the named Minecraft project at the centre of Coalescent Nights. The community description supplied by the project owner identifies it as the principal Minecraft focus. The exact spelling and punctuation above preserve the supplied project title.
3. **Dawnbreak — an earlier project stage.** The owner states that Dawnbreak advanced into the present Coalescent Nights ecosystem. In light of the clarification that Coalescent Nights is the community and Rainworld: Coalescence is the Minecraft project, Dawnbreak should be recorded as an earlier stage in the same project history—not automatically described as an earlier name for the community or as a confirmed one-to-one rename of the present Minecraft project.

The available evidence does not yet establish the exact transition mechanics between Dawnbreak and Rainworld: Coalescence. It may have been a successor pack, a renamed/reworked server project, or a broader continuation with multiple release branches. A per-release manifest or dated server announcement is required before choosing among those interpretations.

### Distribution and historical record

The owner reports the following archive pattern:

- **Google Drive:** versions of the Minecraft project were released/distributed here.
- **Coalescent Nights Discord:** most historical information about the project and community is held on the community server.
- **X:** the owner's account contains sparse public posts, so it is a supplementary public timeline rather than a complete development archive.
- **Local systems:** only sparse surviving files remain, so the local archive is incomplete.

This changes the interpretation of the earlier public-platform search. Failure to find a publicly indexed CurseForge or Modrinth project does not imply that the project was unreleased or did not have versioned distributions. Google Drive and Discord are the relevant primary archival locations according to the owner. The supplied permanent Discord invite is: <https://discord.gg/sQYHfY6Eyc>.

The invite page could not be inspected for channel contents through the available browser access. No Discord messages, channel names, file attachments, Google Drive archives, release manifests, or X posts have been independently read for this update. The statements in this section are therefore clearly attributed to the project owner's supplied description, not presented as independently verified Discord/Drive findings.

### Community structure and operating details

According to the community description supplied by the owner:

- Coalescent Nights is LGBTQIA+ friendly.
- Its Discord and Minecraft server are actively moderated and regularly updated.
- Members interested in helping create the Minecraft mod for the server can contact **@Cosmic** to request addition to the helpers team. This is a volunteer role and provides no compensation.
- A **build team** role is available for people who want creative build access on the server.
- Build-team, game-specific, and other self-assignable roles are managed through the Discord `#reaction-roles` channel.
- The community can organize events for people who want to play together, hang out, or chat.
- The Minecraft servers are hosted by **Monkestation**.

These points describe the community's stated organization and recruitment model. They should not be mistaken for details of the Minecraft mod's codebase, pack composition, or release history.

### Corrected research model

Future documentation should keep four records separate and cross-reference them by date and release identifier:

| Record | Proper subject | Primary evidence to collect |
|---|---|---|
| Community history | Coalescent Nights as a multi-game community | Discord server overview, dated announcements, role configuration, event posts, moderation/community policy revisions |
| Minecraft project history | Rainworld: Coalescence | Development discussions, feature plans, source repositories, issue threads, screenshots, server changelogs |
| Predecessor and release lineage | Dawnbreak and its successor stages | Google Drive release archives, dated ZIPs, launcher exports, manifests, mod JARs, changelogs, world/config migrations |
| Infrastructure history | Minecraft server hosting and operation | Monkestation service records or owner-provided invoices/panels where appropriate, server software/version notes, deployment and maintenance announcements |

For each Google Drive release, the ideal evidence bundle is the original archive, its Drive filename and timestamp, any accompanying changelog, `manifest.json` / `modrinth.index.json` / Packwiz lockfile or launcher export, client and server mod lists, configuration/scripts/datapacks, and hashes of the included JARs. A release index should record the exact release label and date, Minecraft version, loader, server/client split, world compatibility, and its predecessor release.

For Discord, the most valuable sources are the earliest project-origin messages, channel/topic descriptions, release announcements, patch notes, pinned messages, bug reports, discussions about the Dawnbreak-to-Rainworld: Coalescence transition, and messages identifying which Drive archive corresponds to each server deployment. Message timestamps and attachment links should be retained. Where possible, export the messages with author and channel IDs intact so that quotations and chronology can be attributed accurately.

### Revised confidence statement

**Owner-confirmed in this conversation:** Coalescent Nights is the community; Rainworld: Coalescence is its principal Minecraft project; Dawnbreak is an earlier stage in the same broader lineage; versions were distributed on Google Drive; most historical information is on the community server; the X and local archives are sparse; and the community structure/roles/hosting details listed above.

**Not yet independently inspected:** the contents of the Discord server, the actual Google Drive release files, the full X post history, exact release dates/version numbers, the complete mod lists per release, and the precise technical transition from Dawnbreak to Rainworld: Coalescence.

**Still supported by the earlier mod-list analysis:** the uploaded `references.md` is a useful project-reference inventory, but it is not a release manifest and cannot prove that all 95 mod/project links were installed together in one version. Exact pack composition must be reconstructed from the Drive archives or equivalent release artifacts.
