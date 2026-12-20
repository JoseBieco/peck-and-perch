"""Writes the block models, blockstates and item models of the extras' coop blocks (E2).

The geometry is the one built and previewed in Blockbench; vanilla textures are referenced by id.
Run from the repository root: python scripts/gen_coop_models.py
"""
import json
import os

ROOT = "common/src/main/resources/assets/peckandperch/"


def uv(d, f, t):
    x1, y1, z1 = f
    x2, y2, z2 = t
    return {
        "north": [16 - x2, 16 - y2, 16 - x1, 16 - y1],
        "south": [x1, 16 - y2, x2, 16 - y1],
        "west": [z1, 16 - y2, z2, 16 - y1],
        "east": [16 - z2, 16 - y2, 16 - z1, 16 - y1],
        "up": [x1, z1, x2, z2],
        "down": [x1, 16 - z2, x2, 16 - z1],
    }[d]


def element(name, f, t, tex, skip=(), faces=None):
    return {"name": name, "from": f, "to": t, "faces": {
        d: {"uv": uv(d, f, t), "texture": "#" + ((faces or {}).get(d) or tex)}
        for d in ("north", "east", "south", "west", "up", "down") if d not in skip}}


def write(path, data):
    path = ROOT + path
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as out:
        out.write(json.dumps(data, indent=2) + "\n")


def model(name, textures, elements, parent="minecraft:block/block"):
    # block/block gives the 3/4 view in the inventory and the in-hand placement of a vanilla block
    data = {"parent": parent} if parent else {}
    data["textures"] = textures
    data["elements"] = elements
    write(f"models/block/{name}.json", data)


def item(name, model_ref):
    write(f"items/{name}.json", {"model": {"type": "minecraft:model", "model": model_ref}})


# --- incubator: copper box, glass windows and lid, hay bed; the nest's egg models sit on the bed ---
model("incubator", {"copper": "minecraft:block/copper_block", "glass": "minecraft:block/glass",
                    "hay": "minecraft:block/hay_block_top", "particle": "minecraft:block/copper_block"}, [
    element("base", [1, 0, 1], [15, 2, 15], "copper"),
    element("hay_bed", [2, 2, 2], [14, 2.01, 14], "hay", skip=("down",)),
    element("wall_west", [1, 2, 1], [2, 10, 15], "copper"),
    element("wall_east", [14, 2, 1], [15, 10, 15], "copper"),
    element("wall_north", [2, 2, 1], [14, 4, 2], "copper"),
    element("wall_south", [2, 2, 14], [14, 4, 15], "copper"),
    element("window_north", [2, 4, 1], [14, 9, 2], "glass"),
    element("window_south", [2, 4, 14], [14, 9, 15], "glass"),
    element("lid_rim_north", [2, 9, 1], [14, 10, 2], "copper"),
    element("lid_rim_south", [2, 9, 14], [14, 10, 15], "copper"),
    element("lid_glass", [2, 9, 2], [14, 10, 14], "glass"),
    element("lid_handle", [6, 10, 7], [10, 11, 9], "copper"),
])
parts = [{"apply": {"model": "peckandperch:block/incubator"}}]
for slot in range(4):
    for stage in range(1, 4):
        parts.append({"when": {f"egg_{slot}": str(stage)},
                      "apply": {"model": f"peckandperch:block/nest_egg_{slot + 1}_crack{stage}"}})
write("blockstates/incubator.json", {"multipart": parts})
item("incubator", "peckandperch:block/incubator")

# --- feeder: a plank trough along x; seeds at three heights ---
trough = [
    element("floor", [1, 0, 4], [15, 1, 12], "wood"),
    element("side_north", [1, 1, 3], [15, 5, 4], "wood"),
    element("side_south", [1, 1, 12], [15, 5, 13], "wood"),
    element("end_west", [0, 0, 3], [1, 6, 13], "wood"),
    element("end_east", [15, 0, 3], [16, 6, 13], "wood"),
]
model("feeder", {"wood": "minecraft:block/spruce_planks", "particle": "minecraft:block/spruce_planks"}, trough)
for level, top in ((1, 2), (2, 3), (3, 4.5)):
    model(f"feeder_fill{level}", {"seeds": "peckandperch:block/feeder_seeds", "particle": "minecraft:block/spruce_planks"},
          [element("seeds", [1, 1, 4], [15, top, 12], "seeds", skip=("down",))])
rotation = {"north": 0, "east": 90, "south": 180, "west": 270}
parts = []
for facing, y in rotation.items():
    parts.append({"when": {"facing": facing}, "apply": {"model": "peckandperch:block/feeder", "y": y}})
    for level in (1, 2, 3):
        parts.append({"when": {"facing": facing, "fill": str(level)},
                      "apply": {"model": f"peckandperch:block/feeder_fill{level}", "y": y}})
write("blockstates/feeder.json", {"multipart": parts})
item("feeder", "peckandperch:block/feeder")

# --- coop board: a clipboard; the wall model hangs on the north face, the floor one lies flat ---
board = {"wood": "minecraft:block/oak_planks", "paper": "peckandperch:block/coop_board_paper",
         "particle": "minecraft:block/oak_planks"}
model("coop_board", board, [
    element("board", [2, 1, 15], [14, 15, 16], "wood"),
    element("paper", [3, 2, 14.5], [13, 12, 15], "paper", skip=("south",)),
    element("clip", [6, 12, 14.5], [10, 14, 15], "wood", skip=("south",)),
])
model("coop_board_floor", board, [
    element("board", [2, 0, 1], [14, 1, 15], "wood"),
    element("paper", [3, 1, 2], [13, 1.5, 12], "paper", skip=("down",)),
    element("clip", [6, 1, 12], [10, 1.5, 14], "wood", skip=("down",)),
])
variants = {}
for face in ("wall", "floor", "ceiling"):
    for facing, y in rotation.items():
        name = "coop_board_floor" if face != "wall" else "coop_board"
        variants[f"face={face},facing={facing}"] = {"model": f"peckandperch:block/{name}", "y": y}
write("blockstates/coop_board.json", {"variants": variants})
# in the inventory the clipboard stands in the middle of the slot instead of against the back of the block
write("models/item/coop_board.json", {"parent": "minecraft:block/block", "textures": board, "elements": [
    element("board", [2, 1, 7.5], [14, 15, 8.5], "wood"),
    element("paper", [3, 2, 7], [13, 12, 7.5], "paper", skip=("south",)),
    element("clip", [6, 12, 7], [10, 14, 7.5], "wood", skip=("south",)),
]})
item("coop_board", "peckandperch:item/coop_board")

# --- chicken wire: the vanilla bars templates with our mesh texture ---
for part in ("post_ends", "post", "cap", "cap_alt", "side", "side_alt"):
    write(f"models/block/chicken_wire_{part}.json", {
        "parent": f"minecraft:block/template_bars_{part}",
        "textures": {"bars": "peckandperch:block/chicken_wire", "edge": "peckandperch:block/chicken_wire",
                     "particle": "peckandperch:block/chicken_wire"}})
bars = [
    ({}, "post_ends", 0),
    ({"east": "false", "north": "false", "south": "false", "west": "false"}, "post", 0),
    ({"east": "false", "north": "true", "south": "false", "west": "false"}, "cap", 0),
    ({"east": "true", "north": "false", "south": "false", "west": "false"}, "cap", 90),
    ({"east": "false", "north": "false", "south": "true", "west": "false"}, "cap_alt", 0),
    ({"east": "false", "north": "false", "south": "false", "west": "true"}, "cap_alt", 90),
    ({"north": "true"}, "side", 0),
    ({"east": "true"}, "side", 90),
    ({"south": "true"}, "side_alt", 0),
    ({"west": "true"}, "side_alt", 90),
]
parts = []
for when, part, y in bars:
    apply = {"model": f"peckandperch:block/chicken_wire_{part}"}
    if y:
        apply["y"] = y
    parts.append({"apply": apply, "when": when} if when else {"apply": apply})
write("blockstates/chicken_wire.json", {"multipart": parts})
write("models/item/chicken_wire.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "peckandperch:block/chicken_wire"}})
item("chicken_wire", "peckandperch:item/chicken_wire")

# --- coop door (portinhola §7): a plank wall block with a 6x8 hole at the bottom and a sliding cover in front ---
door = {"frame": "minecraft:block/oak_planks", "rail": "minecraft:block/stripped_spruce_log",
        "cover": "minecraft:block/dark_oak_planks", "iron": "minecraft:block/iron_block",
        "particle": "minecraft:block/oak_planks"}


def front(el):
    # parts in front of the north face have z < 0: move the uv of the faces that read z back into 0..16
    for d, (i, j, dz) in {"west": (0, 2, 2), "east": (0, 2, -2), "up": (1, 3, 2), "down": (1, 3, -2)}.items():
        if d in el["faces"]:
            u = el["faces"][d]["uv"]
            u[i], u[j] = u[i] + dz, u[j] + dz
    return el


door_frame = [
    element("frame_top", [0, 8, 0], [16, 16, 16], "frame"),
    element("frame_left", [0, 0, 0], [5, 8, 16], "frame"),
    element("frame_right", [11, 0, 0], [16, 8, 16], "frame"),
    front(element("rail_left", [3, 0, -1], [5, 16, 0], "rail", skip=("south",))),
    front(element("rail_right", [11, 0, -1], [13, 16, 0], "rail", skip=("south",))),
]


def cover(y):
    return [front(element("cover", [5, y, -0.75], [11, y + 9, -0.25], "cover")),
            front(element("cover_handle", [7, y + 1, -1.5], [9, y + 2, -0.75], "iron", skip=("south",)))]


model("coop_door", door, door_frame + cover(0))
model("coop_door_open", door, door_frame + cover(7))  # the cover rides up to the top of the rails; the hole is clear
parts = []
for facing, y in rotation.items():
    for is_open, name in (("false", "coop_door"), ("true", "coop_door_open")):
        parts.append({"when": {"facing": facing, "open": is_open}, "apply": {"model": f"peckandperch:block/{name}", "y": y}})
write("blockstates/coop_door.json", {"multipart": parts})
item("coop_door", "peckandperch:block/coop_door")
