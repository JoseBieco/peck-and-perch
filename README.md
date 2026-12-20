# Peck & Perch

Chickens stop being egg dispensers. Hens lay in nests and brood their eggs, roosters crow at dawn and keep foxes away, the flock forages by day and perches together at night.

Minecraft **26.4.1** (Java Edition) · **NeoForge**, **Fabric** and **Forge** · required on client **and** server · no config file.

![Rooster](docs/screenshots/rooster.png)

## Features

### Nests and brooding
- **Nest** (crafted from 1 hay block and 4 sticks): hens within 8 blocks walk to a free nest to lay. A nest holds 4 eggs and shows them as they pile up.
- **Fertile eggs** (tooltip "Fertile") are decided when the egg is laid: with the gamerule `peckandperch:rooster_required` on (default), an adult rooster must be within 16 blocks.
- A hen sitting on a nest with **3 or more fertile eggs** broods them for 48000 ticks (two in-game days), then every fertile egg hatches into a chick of the egg's variant. If she stays away for 24000 ticks, the eggs go cold and become infertile.
- Right-click an empty hand on a nest to take an egg (a brooding hen pecks you, no damage); right-click with an egg to put it back.
- **Hoppers** only pull from below, and never take fertile eggs from a brooding nest.

![Nest](docs/screenshots/nest.png)

### Foraging and worms
- Adult chickens peck at grass, dirt, podzol, moss and similar blocks by day, sometimes turning up seeds, **worms** or biome finds (cocoa in jungles, berries in forests, gold nuggets in deserts). The loot table `peckandperch:gameplay/foraging` is data-driven.
- One peck in 20 on grass wears it down to coarse dirt (respects the `mob_griefing` gamerule).
- **Worm** in the off hand while fishing counts as +1 Lure, and is used up when a fish bites. Feeding a worm to a chick speeds up its growth like seeds.

![Peck](docs/screenshots/peck_side.png)

### Perching and the flock
- **Perch** (3 sticks over 2 wooden fences, makes 2): three seats per perch. At night adult chickens take a free seat within 16 blocks, or sit on a fence or wall within 8, and come down at dawn.
- Perched chickens are left alone by foxes and ocelots.
- A chicken with nobody within 3 blocks walks back to the nearest one.

![Perch](docs/screenshots/perch.png) ![Sit](docs/screenshots/sit_side.png)

### Roosters
- One chicken in four is a rooster, including chickens in existing worlds. Roosters never lay.
- Every adult rooster crows once a day at dawn. The volume follows the vanilla *Friendly Creatures* slider.
- Foxes and ocelots keep 8 blocks away from adult roosters. Two roosters closer than 6 blocks shove each other apart, and the younger one walks off.

![Crow](docs/screenshots/crow_side.png)

### Coop door
- **Coop Door** (2 iron nuggets, a wooden trapdoor and a daylight detector): a small passage for the coop wall. Chickens walk through it while it is open; foxes, other mobs, players and items never do.
- It opens at dawn and closes at 13000, an hour after dusk, by the world clock (it works under a roof). A redstone signal keeps it open; right-click opens or closes it until the next dawn or dusk. In dimensions without a day cycle only redstone and right-click work.
- Chickens still outside when it closes perch where they can, on a fence or wall, unprotected. That is on purpose: close it later with redstone if your flock wanders far.
- Mods that cache pathfinding per block state (such as Lithium) are not tested yet and may let foxes treat an open door as open.

![Coop door](docs/screenshots/coop_door.png)

### Advancements (Husbandry tab)
- **Home Sweet Home**: watch a hen lay an egg in a nest.
- **Which Came First?**: watch a chick hatch in a nest.
- **Cock-a-Doodle-Doo**: hear a rooster crow.

Translations: English and Brazilian Portuguese.

## Building

Java 25. From the repository root:

```
./gradlew build
```

The jars land in `fabric/build/libs`, `neoforge/build/libs` and `forge/build/libs`. `./gradlew :<loader>:runClient` starts a game, `./gradlew :<loader>:runGameTestServer` runs the GameTests, `./gradlew :common:test` runs the unit tests.

NeoForge for 26.4.1 is still a beta (`26.4.1.3-beta`).

## Credits

- Code, models, textures and animations: José Bieco. Models, textures and animations were made in Blockbench; the projects are in `docs/blockbench/`.
- Rooster crow sound: trimmed from [Medium rooster crowing.ogg](https://commons.wikimedia.org/wiki/File:Medium_rooster_crowing.ogg) by alys, Wikimedia Commons, public domain.
- Project layout based on [MultiLoader-Template](https://github.com/jaredlll08/MultiLoader-Template) by Jared.

## License

- Code: [MIT](LICENSE).
- Assets (textures, models, animations, sounds under `common/src/main/resources/assets/` and `docs/`): [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).
