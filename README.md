# Peck & Perch

Chickens stop being egg dispensers. Hens lay in nests and brood their eggs, roosters crow at dawn and keep foxes away, the flock forages by day and perches together at night. Build them a proper coop, with an incubator, a feeder, chicken wire, a door that opens and closes with the sun and a board that tells you how the flock is doing.

Minecraft **26.4.1** (Java Edition) · **NeoForge**, **Fabric** and **Forge** · required on client **and** server · no config file.

![A coop with nests, a perch, a feeder, an incubator, a coop door, a coop board and the flock](docs/screenshots/coop_overview.png)

Everything is built to look and feel like vanilla Minecraft: blocks show their state in the world (eggs in the nest, seeds in the feeder, cracks on hatching eggs), the egg basket uses the bundle's tooltip, and the coop board's notebook draws only vanilla sprites, so resource packs change the mod along with the game. All recipes use vanilla items only and appear in the recipe book.

## Contents

- [The flock](#the-flock): roosters, foraging and worms, perching, the alarm call
- [Nests and brooding](#nests-and-brooding): nest, fertile eggs, rotten eggs, foxes
- [Egg Basket](#egg-basket)
- [Coop equipment](#coop-equipment): incubator, feeder, chicken wire, coop door, coop board
- [Recipes at a glance](#recipes-at-a-glance)
- [Advancements](#advancements)
- [Gamerules](#gamerules)

---

## The flock

These changes apply to every chicken, including the ones already in your world. You don't need to craft anything.

### Roosters

![Rooster](docs/screenshots/rooster.png)

- One chicken in four is a **rooster**, with a red comb and a dark tail feather. Roosters never lay eggs.
- Every adult rooster **crows once a day at dawn**. The volume follows the vanilla *Friendly Creatures* slider.
- **Foxes and ocelots keep 8 blocks away** from adult roosters.
- Two roosters closer than 6 blocks shove each other apart, and the younger one walks off. One rooster per coop is enough.
- By default an egg is only fertile if an adult rooster was within 16 blocks of the hen when she laid it (see [Gamerules](#gamerules)).

![Rooster crowing](docs/screenshots/crow_side.png)

### Foraging and worms

![Chicken pecking the ground](docs/screenshots/peck_side.png)

- By day, adult chickens peck at grass, dirt, podzol, moss and similar blocks. Sometimes they turn up seeds, **worms** or biome finds: cocoa beans in jungles, sweet berries in forests, gold nuggets in deserts. The loot table `peckandperch:gameplay/foraging` is data-driven, so datapacks can change it.
- One peck in 20 on grass wears it down to coarse dirt. This respects the `mob_griefing` gamerule.
- **Worm**: hold it in your off hand while fishing and it counts as +1 Lure. It is used up when a fish bites. Feed a worm to a chick and it grows faster, like with seeds.

### Perching at night

![Chickens on a perch](docs/screenshots/perch.png) ![Chicken sitting](docs/screenshots/sit_side.png)

- At night adult chickens look for a free seat on a **Perch** within 16 blocks, or sit on a fence or wall within 8 blocks, and come down at dawn. Each perch has three seats.
- Perched chickens are left alone by foxes and ocelots.
- A chicken with nobody within 3 blocks walks back to the nearest flockmate, so the flock stays together.

**Perch** (makes 2): 3 sticks over 2 wooden fences (any wood).

![Perch recipe](docs/screenshots/recipes/perch.png)

### The alarm call

- A chicken that sees a fox, an ocelot, an angry wolf or an untamed cat within 10 blocks **raises the alarm**: a high-pitched cry with its own subtitle, "Chicken raises the alarm".
- Every chicken within 16 blocks panics and runs. Each chicken can only raise the alarm once every 10 seconds.

---

## Nests and brooding

### Nest

![Nest with eggs](docs/screenshots/nest.png)

**Nest**: 1 hay bale with sticks on both sides and 2 sticks on top.

![Nest recipe](docs/screenshots/recipes/nest.png)

- Hens within 8 blocks walk to a free nest to lay their eggs there instead of dropping them on the ground. A nest holds **4 eggs** and shows them as they pile up.
- **Taking eggs:** right-click a nest with an empty hand to take an egg, or with an egg to put one back. A brooding hen pecks you if you reach under her (no damage).
- **Hoppers** only pull from below the nest, and never take fertile eggs from a nest a hen is brooding.

### Fertile eggs

![A fertile egg's tooltip](docs/screenshots/fertile_egg_tooltip.png)

- Whether an egg is **fertile** is decided when it is laid. Fertile eggs have the "Fertile" line in their tooltip and a small sparkle on the icon.
- With the default gamerule, an egg is fertile only if an adult rooster is within 16 blocks of the hen.

### Brooding and hatching

- A hen that sits on a nest with **3 or more fertile eggs** goes broody and broods them for **two in-game days**. The eggs crack as they get closer to hatching.
- When the time is up, every fertile egg hatches into a chick of the egg's variant (white, brown or blue).
- A broody hen gets up now and then to eat. If she stays away for **a whole day**, the eggs go cold and stop being fertile.

### Rotten eggs

- An infertile egg left in a nest for **3 in-game days** turns into a **Rotten Egg**. Fertile eggs never rot.
- Rotten eggs stack to 16 and can be thrown like normal eggs. They never hatch a chick: they burst into a small cloud of **Nausea** (2.5 block radius, 6 seconds).
- Hoppers take rotten eggs out of nests, so a hopper under the nest keeps it clean.

### Foxes steal eggs

- At night a fox within 16 blocks of a nest **that no hen is sitting on** walks up, takes one egg and carries it off in its mouth.
- An adult rooster nearby scares it off, and a closed coop keeps it out: the fox simply cannot find a path in.

---

## Egg Basket

![Egg basket tooltip](docs/screenshots/egg_basket_tooltip.png)

**Egg Basket**: a stick over 3 wheat in a U shape.

![Egg basket recipe](docs/screenshots/recipes/egg_basket.png)

- Works like a bundle, but only for eggs: holds up to **64 eggs** of any kind (white, brown, blue, fertile and rotten, mixed).
- **Right-click a nest** to collect its eggs into the basket. It follows the same rule as a hopper, so it never empties a nest a hen is brooding.
- In the inventory it behaves exactly like a bundle: click eggs onto it to store them, hover it to see the contents, scroll to pick one.
- **Right-click in the air** to drop the last egg stored.
- The basket shows eggs inside when it's not empty.

---

## Coop equipment

![Coop equipment: nests, feeder, coop board, perch and incubator](docs/screenshots/coop_equipment.png)

### Incubator

![Incubator with four eggs](docs/screenshots/incubator.png)

**Incubator**: 6 copper ingots on the sides, a glass pane on top, a hay bale in the middle and a campfire at the bottom.

![Incubator recipe](docs/screenshots/recipes/incubator.png)

Hatches eggs without a hen.

- **Needs heat:** place it on top of a **lit campfire**, a **lit soul campfire** or a **magma block** (block tag `peckandperch:heat_sources`). Without heat the eggs simply wait; they don't go cold.
- **Only fertile eggs.** Right-click with a fertile egg to put it in (up to 4). An infertile or rotten egg is refused with a click. Right-click with an empty hand to take the last egg back.
- Each egg has its own timer, so you can add eggs at any time. An egg hatches after **one in-game day**, half the time a hen needs. The eggs show three stages of cracks as they go.
- The chick appears on top of the incubator (or beside it, if the top is blocked) with the egg's variant.
- A warm incubator glows softly and lets out a thin wisp of smoke.
- **Automation:** hoppers can put fertile eggs in from the top and the sides. Nothing comes out. A comparator reads the number of eggs.

### Feeder

**Feeder**: 5 wooden slabs in a U shape (any wood).

![Feeder recipe](docs/screenshots/recipes/feeder.png)

- Holds up to **64 seeds** (anything chickens eat). Right-click with seeds to pour in the whole stack, like a composter. The seeds you see inside show how full it is.
- **Chicks** within 8 blocks eat from it once a minute and grow faster, as if you had fed them by hand.
- A **broody hen** with a feeder within 8 blocks of her nest comes back to her eggs twice as fast after eating.
- By day, chickens within 16 blocks tend to stay within 8 blocks of the feeder, so the flock hangs around the coop.
- It does **not** make adult chickens breed on their own: egg production stays vanilla.
- **Automation:** a hopper on top fills it. A comparator reads how full it is.

### Chicken Wire

**Chicken Wire** (makes 16): 2 sticks in the middle column, 4 iron nuggets on the sides.

![Chicken wire recipe](docs/screenshots/recipes/chicken_wire.png)

- A thin wire panel that connects like iron bars, and also to fences, fence gates and walls.
- It works as a fence (1.5 blocks tall, nothing jumps over it) that you can see through. Use a vanilla fence gate as the gate.

### Coop Door

![Coop door](docs/screenshots/coop_door.png)

**Coop Door**: a wooden trapdoor between 2 iron nuggets, over a daylight detector.

![Coop door recipe](docs/screenshots/recipes/coop_door.png)

A small passage for the coop wall that only chickens use.

- While it is open, **chickens walk through it**. Foxes, other mobs, players and items never do.
- It **opens at dawn and closes an hour after dusk**, by the world clock, so it works under a roof too.
- A **redstone signal** keeps it open. **Right-click** opens or closes it until the next dawn or dusk.
- In dimensions without a day cycle only redstone and right-click work.
- Chickens still outside when it closes perch wherever they can, on a fence or wall, unprotected. That is on purpose: if your flock wanders far, keep the door open longer with redstone.
- The entity tag `peckandperch:passes_coop_door` lists which mobs may use it.
- Mods that cache pathfinding per block state (such as Lithium) are not tested yet and may let foxes treat an open door as open.

### Coop Board and the notebook

**Coop Board**: 4 planks on the sides, a book on top and a compass in the middle.

![Coop board recipe](docs/screenshots/recipes/coop_board.png)

Place it on a wall or on the floor and **right-click it** to open the coop's notebook: a read-only report of everything within a 24 × 12 × 24 box around the board. It updates every two seconds while it is open, and does nothing when nobody is looking at it.

![The coop notebook's four tabs: Summary, Flock, Nests and Equipment](docs/screenshots/notebook.png)

| Tab | What it shows |
|---|---|
| **Summary** | A checklist: a nest, perch room for every adult, a feeder with seeds and, if your world needs one, a rooster. Hover a missing item for a hint. Also warns you about foxes nearby. |
| **Flock** | Hens, roosters, chicks and broody hens; perch seats against adults; how many coop doors are open. |
| **Nests** | Nests and fertile, infertile and rotten eggs; each active brood with its progress and time left. |
| **Equipment** | Each incubator with its eggs, progress and whether it is warm; each feeder and how many seeds it has. |

Tabs with nothing to show are hidden. Rename the board in an anvil to give the notebook a title. Ticking every item on the checklist earns the **Model Coop** advancement. It gives no other bonus.

---

## Recipes at a glance

| Item | Ingredients | Makes |
|---|---|---|
| Nest | 1 hay bale, 4 sticks | 1 |
| Perch | 3 sticks, 2 wooden fences | 2 |
| Egg Basket | 1 stick, 3 wheat | 1 |
| Incubator | 6 copper ingots, 1 glass pane, 1 hay bale, 1 campfire | 1 |
| Feeder | 5 wooden slabs | 1 |
| Chicken Wire | 2 sticks, 4 iron nuggets | 16 |
| Coop Door | 1 wooden trapdoor, 2 iron nuggets, 1 daylight detector | 1 |
| Coop Board | 4 planks, 1 book, 1 compass | 1 |

Blocks drop themselves, and their contents, when broken. Nest, perch, feeder, coop board and coop door break fastest with an axe; incubator and chicken wire with a pickaxe.

In the Creative inventory each item sits next to its closest vanilla relative: the egg basket next to the bundle, the rotten egg next to the egg, chicken wire next to iron bars, and so on.

## Advancements

All in the **Husbandry** tab.

- **Home Sweet Home**: watch a hen lay an egg in a nest.
- **Which Came First?**: watch a chick hatch in a nest.
- **Cock-a-Doodle-Doo**: hear a rooster crow at dawn.
- **Model Coop**: open a coop board's notebook with every check ticked.

## Gamerules

- `peckandperch:rooster_required` (default **true**): an egg is fertile only if an adult rooster is within 16 blocks of the hen that lays it. Turn it off and every egg laid in a nest is fertile.

Translations: English and Brazilian Portuguese.

---

## Building from source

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
