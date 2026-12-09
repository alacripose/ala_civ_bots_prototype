# Technical Design Analysis: A Persistent City-Building Tower Defense Ecosystem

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
