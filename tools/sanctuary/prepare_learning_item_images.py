"""Publish the current learning vendor's layered item images, without baking art.

1974460 initializes the item widget's frame to zero and enables background
and background-overlay drawing (1240 |= D0). 65E790 reads container+20 into
context+334. 2C3690 draws that background before container+14 primary; the
primary call at 2C4000 supplies variant zero to 19B2F50. Additional/alternate
container+18 is selected only by the widget's explicit alternate-image flag.
"""
import argparse
import hashlib
import json
import shutil
import struct
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'weapon_pipeline'))
from hud_program_links import image_texture_references


def prepare(root, assets):
    source = root / 'current-learning-ui-20261210'
    requests = json.loads((root / 'vendor-current-rewards-20261210/learning-leaf-requests.json').read_bytes())
    definitions = json.loads((source / 'current-learning-icons.json').read_text(encoding='utf-8-sig'))
    assert {row['inventory_hash'] for row in definitions} == set(requests)
    textures = {}
    items = {}
    target = assets / 'textures/gui/sprites/sanctuary/native'

    def layer(bitmap):
        data = (source / 'raw' / f'{bitmap}.bin').read_bytes()
        # The selected source variant has exactly one pixel frame. Preserve
        # the other variants in research, rather than flattening them together.
        count, relative = struct.unpack_from('<I4xq', data, 0x20)
        variant = 0x28 + relative + 16
        assert count > 0
        assert struct.unpack_from('<I', data, variant - 8)[0] == 0x80803ED2
        assert struct.unpack_from('<I', data, variant)[0] == 1
        refs = image_texture_references(data)
        tag = refs[0]['tag']
        name = 'learning_' + tag.lower()
        if tag not in textures:
            png = source / 'textures' / f'{tag}.png'
            shutil.copyfile(png, target / f'{name}.png')
            textures[tag] = dict(sprite='native/' + name, sha256=hashlib.sha256(png.read_bytes()).hexdigest())
        return dict(bitmap=bitmap, bitmap_sha256=hashlib.sha256(data).hexdigest(),
                    variant=0, frame=0, texture=tag, sprite=textures[tag]['sprite'])

    for row in definitions:
        data = (source / 'raw' / (row['container'] + '.bin')).read_bytes()
        assert len(data) == 128
        # None of these learning items has an overlay, background overlay,
        # special image or dye mask. Do not invent generic layers for them.
        assert all(struct.unpack_from('<I', data, off)[0] == 0xffffffff for off in (28, 36, 40, 44))
        assert not any(data[48:])
        layers = [layer(f'{struct.unpack_from("<I", data, off)[0]:08X}') for off in (32, 20)]
        items[str(row['inventory_hash'])] = dict(inventory_tag=row['item'], strings_tag=row['strings'],
            container=row['container'], container_sha256=hashlib.sha256(data).hexdigest(), layers=layers)
    result = dict(items=items, textures=textures,
        source='Installed current package resources; previewVendorHash leaf closure',
        caller='1972260 -> 1974460; 2BE580 -> 65E790; vtable+F8 -> 2C3690 -> 19B2F50',
        layer_order=['container+20 background', 'container+14 primary'],
        scope='Original Light learning vendors only; no replacement images for other content')
    (assets / 'sanctuary/learning_item_images.json').write_text(json.dumps(result, separators=(',', ':')), encoding='utf-8')
    (source / 'integrated-images.json').write_text(json.dumps(result, indent=2), encoding='utf-8')
    print('Published', len(items), 'current learning item bindings and', len(textures), 'unchanged textures')


if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('--research', type=Path, required=True)
    args = parser.parse_args()
    prepare(args.research, Path(__file__).resolve().parents[2] / 'src/main/resources/assets/destiny2mod')
