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
