"""Cracked-egg nest block models and blockstate, and the fertile-egg item mark.

Run from the repo root (needs Pillow): python scripts/gen_egg_textures.py
"""
import json

from PIL import Image

A = 'common/src/main/resources/assets/peckandperch/'
# nest_crack1..3.png are painted in Blockbench (on docs/blockbench/nest.bbmodel), not here: this only writes their models.
for stage in range(1, 4):
    for n in range(1, 5):
        json.dump({'parent': f'peckandperch:block/nest_egg_{n}',
                   'textures': {'0': f'peckandperch:block/nest_crack{stage}', 'particle': 'peckandperch:block/nest'}},
                  open(f'{A}models/block/nest_egg_{n}_crack{stage}.json', 'w', newline='\n'), indent=2)

def values(lo, hi):
    return '|'.join(str(v) for v in range(lo, hi + 1))

# egg n cracks only while the nest holds at least n fertile eggs (fertile <= eggs): infertile eggs stay whole
parts = [{'apply': {'model': 'peckandperch:block/nest'}}]
for n in range(1, 5):
    parts.append({'when': {'OR': [{'eggs': values(n, 4), 'hatch': '0'}, {'eggs': values(n, 4), 'fertile': values(0, n - 1)}]},
                  'apply': {'model': f'peckandperch:block/nest_egg_{n}'}})
    for stage in range(1, 4):
        parts.append({'when': {'fertile': values(n, 4), 'hatch': str(stage)},
                      'apply': {'model': f'peckandperch:block/nest_egg_{n}_crack{stage}'}})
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
