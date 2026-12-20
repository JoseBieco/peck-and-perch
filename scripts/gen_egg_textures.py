"""Cracked-egg nest textures, their block models and blockstate, and the fertile-egg item mark.

Run from the repo root (needs Pillow): python scripts/gen_egg_textures.py
The cracks are drawn on this mod's own nest texture, on the egg faces listed in models/block/nest_egg_N.json.
"""
import json

from PIL import Image

A = 'common/src/main/resources/assets/peckandperch/'
PX = 8  # texture is 128 px for UV 0-16
CRACK = (70, 58, 48, 255)
# crack pixels per stage on a 3x3 side face (x, y), cumulative
STAGES = [[(1, 0), (1, 1)], [(0, 1)], [(2, 2), (2, 0)]]
SIDES = ['north', 'east', 'south', 'west']

base = Image.open(A + 'textures/block/nest.png').convert('RGBA')
models = [json.load(open(f'{A}models/block/nest_egg_{n}.json')) for n in range(1, 5)]
for stage in range(1, 4):
    img = base.copy()
    for model in models:
        for element in model['elements']:
            if element['name'].endswith('_top'):
                continue
            for i, side in enumerate(SIDES):
                u0, v0 = element['faces'][side]['uv'][:2]
                ox, oy = round(u0 * PX), round(v0 * PX)
                for s in range(stage):
                    for x, y in STAGES[s]:
                        # mirror on alternate faces so the cracks do not line up around the egg
                        img.putpixel((ox + (2 - x if i % 2 else x), oy + y), CRACK)
    img.save(f'{A}textures/block/nest_crack{stage}.png')
    for n in range(1, 5):
        json.dump({'parent': f'peckandperch:block/nest_egg_{n}',
                   'textures': {'0': f'peckandperch:block/nest_crack{stage}', 'particle': 'peckandperch:block/nest'}},
                  open(f'{A}models/block/nest_egg_{n}_crack{stage}.json', 'w', newline='\n'), indent=2)

parts = [{'apply': {'model': 'peckandperch:block/nest'}}]
for n in range(1, 5):
    for stage in range(4):
        parts.append({'when': {'eggs': '|'.join(str(e) for e in range(n, 5)), 'hatch': str(stage)},
                      'apply': {'model': f'peckandperch:block/nest_egg_{n}' + (f'_crack{stage}' if stage else '')}})
open(A + 'blockstates/nest.json', 'w', newline='\n').write(json.dumps({'multipart': parts}, indent=2) + '\n')

# fertile mark: a small warm-gold sparkle at the upper right, drawn over the vanilla egg textures
mark = Image.new('RGBA', (16, 16))
for (x, y), c in {(12, 2): (255, 214, 90, 255), (11, 3): (255, 214, 90, 255), (13, 3): (255, 214, 90, 255),
                  (12, 4): (255, 214, 90, 255), (12, 3): (255, 250, 210, 255)}.items():
    mark.putpixel((x, y), c)
mark.save(A + 'textures/item/fertile_mark.png')
for egg in ['egg', 'brown_egg', 'blue_egg']:
    json.dump({'parent': 'minecraft:item/generated',
               'textures': {'layer0': f'minecraft:item/{egg}', 'layer1': 'peckandperch:item/fertile_mark'}},
              open(f'{A}models/item/fertile_{egg}.json', 'w', newline='\n'), indent=2)
print('ok')
