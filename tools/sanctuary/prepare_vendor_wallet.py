"""Publish the current 80A9F7B3 wallet bindings; never synthesize artwork."""
import argparse
import hashlib
import json
import shutil
import struct
import sys
from pathlib import Path


def prepare(root, assets):
    sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'weapon_pipeline'))
    from hud_program_links import image_texture_references
    path = assets / 'sanctuary/native_widgets.json'
    result = json.loads(path.read_bytes())
    graph = json.loads((root / 'native-dispatch/composed-selected-child-80C0E3C1.json').read_bytes())
    used = set(range(315, 335))
    for assignment in graph['assignments']:
        if assignment['node'] not in used:
            continue
        value = assignment['value']
        if value['kind'] not in ('float', 'float4', 'boolean', 'integer32'):
            continue
        key = '/'.join(map(str, [*assignment['path'], assignment['port']]))
        result['properties'].setdefault(str(assignment['node']), {}).setdefault(
            key, value.get('value', value.get('raw_u32')))
    # 323 and 329 use the same 6DFE676D/18 source family already prepared for
    # inventory text. Keep the exact family and line advance, not InspectTheme.
    style = next(v for v in result['fonts'].values() if v['key'] == '6DFE676D' and v['size'] == 18)
    for node in (323, 329):
        assert result['properties'][str(node)]['1056'] == 18
        result['fonts'][str(node)] = dict(style)
    research = root / 'vendor-current-rewards-20261210'
    items = json.loads((research / 'current-currency-icons.json').read_text(encoding='utf-8-sig'))
    rows = []
    for item in items:
        localized = (research / 'raw' / f"{item['strings']}.bin").read_bytes()
        assert struct.unpack_from('<i', localized, 0x78)[0] == item['icon_index']
        image = (research / 'raw' / f"{item['container']}.bin").read_bytes()
        bitmap = f'{struct.unpack_from("<I", image, 20)[0]:08X}'
        textures = image_texture_references((research / 'raw' / f'{bitmap}.bin').read_bytes())
        # 322.1544 = 1; 10EE280/10F32F5 passes that bitmap frame to 19B2F50.
        # The image variant is the constructor's zero, not a Manifest thumbnail.
        frame = int(result['properties']['322']['1544'])
        assert frame == 1 and len(textures) >= 3
        texture = textures[frame]['tag']
        sprite = 'wallet_' + str(item['inventory_hash'])
        png = research / 'textures' / f'{texture}.png'
        shutil.copyfile(png, assets / 'textures/gui/sprites/sanctuary/native' / f'{sprite}.png')
        rows.append(dict(inventory_hash=item['inventory_hash'], sprite=sprite,
                         strings=item['strings'], image_index=item['icon_index'],
                         image=item['container'], bitmap=bitmap, frame=frame,
                         texture=texture, sha256=hashlib.sha256(png.read_bytes()).hexdigest()))
    result['wallet'] = dict(items=rows, source_layout='80A9F7B3',
        collection='5966[4].8 -> 315[2048].7; 315[2048].9 -> 316.2569',
        image='317[2053,5].2 -> 322.1540; bitmap frame 322.1544 = 1',
        count='325[2053].513 -> 334.513 -> 333.517 -> 329.1030',
        width='329.1051 -> 564E40 bit22; 55F780 at 560799/5607A4 writes measured width through F7AEA0',
        mc_adapter='The MC wallet supplies Glimmer and Bright Dust amounts. No other currencies are fabricated.')
    path.write_text(json.dumps(result, ensure_ascii=False, separators=(',', ':')), encoding='utf-8')
    print('Prepared current wallet images:', [(r['inventory_hash'], r['texture']) for r in rows])


if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('--research', type=Path, required=True)
    args = parser.parse_args()
    prepare(args.research, Path(__file__).resolve().parents[2] / 'src/main/resources/assets/destiny2mod')
