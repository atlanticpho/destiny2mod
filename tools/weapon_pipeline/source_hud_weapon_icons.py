"""Bind the original HUD row icon through owned content/model selection.

Native order: content-group row +150 override, then held actor parameters +28.
Both use the same authored content-group key. Inventory +8C is recorded only as
the inventory default; it cannot establish an exotic HUD override.
"""
import argparse
import importlib.util
import shutil
import struct
from pathlib import Path

from inspect_clips import array
from source_hud_icon_atlas import checked
from source_motion import component_body, read, sha, write
from source_owned_weapon_parts import source_root


def resolve(reader, root, item, output):
    group = int(item['content_group'], 16)
    contents, models = [], []
    for tag in item['resources']:
        path = Path(root)/'source/raw'/f'{tag}.bin'
        if not path.is_file():
            raise ValueError('Owned component absent '+tag)
        data = path.read_bytes()
        origin, schema = component_body(data)
        if schema not in (0x80802cf4, 0x8080356e):
            continue
        original, receipt = checked(reader, tag, output, '80809B06')
        if original != data:
            raise ValueError('Owned component differs from authenticated original '+tag)
        if schema == 0x80802cf4:
            for row in array(data, origin+0x318, 0x2a8):
                if struct.unpack_from('<I', data, row+0x10)[0] == group:
                    contents.append(dict(component=tag, source_sha256=receipt['sha256'],
                        source_offset=row+0x150, icon_key=f'{struct.unpack_from("<I",data,row+0x150)[0]:08X}'))
        else:
            rows = array(data, origin+0x680, 0x128)
            selected = [row for row in rows if struct.unpack_from('<I', data, row)[0] == group]
            if len(selected) > 1:
                raise ValueError('Ambiguous owned held actor parameter key')
            row = selected[0] if selected else origin+0x558
            models.append(dict(component=tag, source_sha256=receipt['sha256'],
                content_group_parameter_index=rows.index(row) if selected else -1,
                selected_row_offset=row, source_offset=row+0x28,
                icon_key=f'{struct.unpack_from("<I",data,row+0x28)[0]:08X}'))
    if len(contents) > 1 or len(models) != 1:
        raise ValueError('Ambiguous owned content/held actor icon selection')
    content = contents[0] if contents else None
    selected = content if content and content['icon_key'] != '811C9DC5' else models[0]
    return dict(inventory_hash=item['inventory_hash'], content_group=item['content_group'],
        content_override=content, held_actor=models[0], icon_key=selected['icon_key'],
        selected_source='content_group_override' if selected is content else 'held_actor_parameters',
        selection=dict(weapon_hud_state='006F8F00', content_icon='00950BA0: group+150',
            actor_interface='80A6DC88 row6 -> 80803197 method11 -> 007ECB70',
            parameter_selection='006F5920 -> 006D2EB0 row5 -> 0180D5D0; group-label equality',
            parameter_read='007EE770 -> selected model+680 row or model+558 default, +28'))


def native_binding(reader, output, image, expected_sha):
    from divinity_current_native_index import CurrentNativeIndex, BASE, registrations
    from source_named_fields import decode_interface_accessor
    native = CurrentNativeIndex(image, expected_sha)
    data, receipt = checked(reader, '80A6DC88', output, '80809B23')
    accessor = decode_interface_accessor(data)
    for row, selector in [(5, 10), (6, 11)]:
        if accessor['entries'][row]['owner_schema'] != '80803197' or accessor['entries'][row]['selector'] != selector:
            raise ValueError('Changed original held actor interface')
    registry = registrations(native, 0x6d30bc, 0x6d82b9)
    actor = next(row for row in registry if row['descriptor']=='0x143ec31f0')
    if actor['methods'][10]['callback'] != '0x14180d5d0' or actor['methods'][11]['callback'] != '0x1407ecb70':
        raise ValueError('Changed original held actor parameter selector/getter')
    exact = []
    for rva, expected in {
        0x6f8f7d: 'call 0x140950ba0',
        0x6f8f84: 'mov dword ptr [rdi + 0xc], ecx',
        0x6f905a: 'call 0x1406d28f0',
        0x6f9061: 'mov dword ptr [rdi + 0xc], ecx',
        0x6f5ac8: 'call 0x1406d2eb0',
        0x7ecb7e: 'mov eax, dword ptr [rax + 0x28]',
        0x7ee7be: 'movsxd rax, dword ptr [r9 + 0x534]',
        0x7ee7c9: 'cmp eax, dword ptr [rdx + 0x680]',
        0x7ee7dd: 'imul rcx, rax, 0x128',
        0x7ee7f5: 'lea rax, [rdx + 0x558]',
        0x180d663: 'cmp dword ptr [rdx], eax',
        0x180d687: 'mov dword ptr [rdi + 0x534], ebx',
        0x950c17: 'add rdx, 0x480',
        0x8f425b: 'mov eax, dword ptr [rcx + 0x1c]',
        0x8e3f6e: 'mov eax, dword ptr [r10 + 0xc]',
        0x8e3f72: 'mov dword ptr [r8 + 0x1c], eax',
    }.items():
        instruction = next(native.md.disasm(native.image[rva:rva+16], BASE+rva))
        actual = instruction.mnemonic+' '+instruction.op_str
        if actual != expected:
            raise ValueError(f'Changed original HUD icon producer {rva:X}: {actual}')
        exact.append(dict(rva=f'{rva:08X}', instruction=actual, bytes=instruction.bytes.hex()))
    return dict(image_sha256=native.sha256, actor_registry=actor,
        accessor_source_sha256=receipt['sha256'], accessor=accessor,
        exact_instructions=exact, native_execution_performed=False,
        source_group_array_base='source model+680+24+relative; native model+698+relative',
        source_content_icon='source group array base+330, native icon read+480 = row+150')


def stage(reader, resources, output, atlas_path, source_map=None, binding=None):
    output = Path(output)
    identities = sorted({int(data['source_inventory_hash'])
        for path in (Path(resources)/'assets/destiny2_gunpack/data/guns').glob('*.json')
        if (data := read(path)).get('source_inventory_hash')})
    atlas = read(atlas_path)
    by_key = {entry['key']: entry for entry in atlas['entries']}
    overlays = read(source_map) if source_map else {}
    rows = []
    for inventory in identities:
        root = Path(overlays[str(inventory)]) if str(inventory) in overlays else source_root(inventory)
        try:
            item = read(root/'source/catalog.json')['items'][0]
            row = resolve(reader, root, item, output)
            images = by_key[row['icon_key']]['textures']
            if len(images) != 1:
                raise ValueError('HUD icon image does not have one authored bitmap')
            image = images[0]
            row.update(texture=image['texture'], width=image['width'], height=image['height'],
                png_sha256=image['png_sha256'], source_png=image['path'], status='bound')
        except (OSError, ValueError, KeyError, TypeError) as error:
            row = dict(inventory_hash=inventory, status='unresolved', reason=str(error))
        rows.append(row)
    report = dict(weapons=rows, atlas_sha256=sha(Path(atlas_path).read_bytes()), native_binding=binding,
                  runtime_installed=False, game_started=False)
    write(output/'weapon-icons.json', report)
    return report


def install(report, repo):
    if report.get('native_binding') is None or any(row['status'] != 'bound' for row in report['weapons']):
        raise ValueError('Whole-roster HUD installation requires every selector to be bound')
    repo = Path(repo)
    destination = repo/'src/main/resources/assets/destiny2mod/textures/gui/combat/native_weapon'
    destination.mkdir(parents=True, exist_ok=True)
    for row in report['weapons']:
        source = Path(row['source_png'])
        if sha(source.read_bytes()) != row['png_sha256']:
            raise ValueError('Changed authenticated HUD pixels')
        shutil.copyfile(source, destination/(row['texture'].lower()+'.png'))
    lines = [
        'package com.atlanticpho.destiny2mod.client.gui;', '',
        'import net.minecraft.resources.ResourceLocation;', '',
        '/** Generated from authenticated 80A9E796 and each weapon\'s own HUD selector.',
        ' * Source: tools/weapon_pipeline/source_hud_weapon_icons.py. No inventory tile recoloring. */',
        'final class NativeWeaponHudIcons {',
        '    record Icon(ResourceLocation texture, int width, int height) {}']
    textures = {row['texture']:row for row in report['weapons']}
    for tag, row in sorted(textures.items()):
        lines.append(f'    private static final Icon I_{tag} = icon("{tag.lower()}", {row["width"]}, {row["height"]});')
    lines += ['    static Icon get(long inventory) {',
        '        if (inventory < 0 || inventory > 0xffffffffL) return null;',
        '        return switch ((int)inventory) {']
    for row in report['weapons']:
        lines.append(f'            case (int){row["inventory_hash"]}L -> I_{row["texture"]};')
    lines += ['            default -> null;', '        };', '    }',
        '    private static Icon icon(String tag, int width, int height) {',
        '        return new Icon(ResourceLocation.fromNamespaceAndPath("destiny2mod",',
        '                "textures/gui/combat/native_weapon/"+tag+".png"), width, height);',
        '    }', '    private NativeWeaponHudIcons() {}', '}']
    target = repo/'src/main/java/com/atlanticpho/destiny2mod/client/gui/NativeWeaponHudIcons.java'
    target.write_text('\n'.join(lines)+'\n', encoding='utf8')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--reader', type=Path, required=True)
    parser.add_argument('--resources', type=Path, required=True)
    parser.add_argument('--output', type=Path, required=True)
    parser.add_argument('--atlas', type=Path, required=True)
    parser.add_argument('--source-map', type=Path)
    parser.add_argument('--image', type=Path, required=True)
    parser.add_argument('--image-sha256', required=True)
    parser.add_argument('--install', type=Path, help='Explicit MOD repo, after a complete staged report')
    args = parser.parse_args()
    spec = importlib.util.spec_from_file_location('authenticated_hud_icon_reader', args.reader)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    reader = module.Reader()
    binding = native_binding(reader, args.output, args.image, args.image_sha256)
    report = stage(reader, args.resources, args.output, args.atlas, args.source_map, binding)
    if args.install:
        install(report, args.install)
        report['runtime_installed'] = True
        write(args.output/'weapon-icons.json', report)
    print('Original weapon HUD selectors', len(report['weapons']),
          'bound', sum(row['status']=='bound' for row in report['weapons']),
          'runtime installed', report['runtime_installed'])
