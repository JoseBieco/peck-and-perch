"""Writes the flat 11x4x11 GameTest structure (grass floor, air above) as gzipped NBT."""
import gzip
import struct
import sys

SIZE_X, SIZE_Y, SIZE_Z = 11, 4, 11
DATA_VERSION = 5141  # world_version of Minecraft 26.4.1


def name(s):
    b = s.encode("utf-8")
    return struct.pack(">H", len(b)) + b


def tag(tag_id, key, payload):
    return bytes([tag_id]) + name(key) + payload


def int_list(key, values):
    return tag(9, key, bytes([3]) + struct.pack(">i", len(values)) + b"".join(struct.pack(">i", v) for v in values))


def compound_list(key, compounds):
    return tag(9, key, bytes([10]) + struct.pack(">i", len(compounds)) + b"".join(c + b"\x00" for c in compounds))


blocks = []
for y in range(SIZE_Y):
    for x in range(SIZE_X):
        for z in range(SIZE_Z):
            blocks.append(int_list("pos", [x, y, z]) + tag(3, "state", struct.pack(">i", 0 if y == 0 else 1)))

palette = [tag(8, "id", name("minecraft:grass_block")), tag(8, "id", name("minecraft:air"))]
root = (
    int_list("size", [SIZE_X, SIZE_Y, SIZE_Z])
    + compound_list("entities", [])
    + compound_list("blocks", blocks)
    + compound_list("palette", palette)
    + tag(3, "DataVersion", struct.pack(">i", DATA_VERSION))
)
with gzip.open(sys.argv[1], "wb") as out:
    out.write(tag(10, "", root) + b"\x00")
