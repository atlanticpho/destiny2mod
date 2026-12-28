"""Read all socket ability pool alternatives for the verified 86657 layout.

This exports definition hashes and links, not a flattened list of simultaneously
active effects. Layout reference: Sunrise ability_pool_reader.cpp and Dawn
package_subclass_build.cpp, commits recorded in README.md.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
import struct
from catalog import DEFAULT_OUT
from trace import array, pointer, save, u32

EMPTY = {0, 0xffffffff, 0x811c9dc5}


def main(root=DEFAULT_OUT):
    raw = _project_path(root / 'raw')
    name_file = _project_path(root / 'resolved_names.json')
    names = json.loads(name_file.read_text(encoding='utf-8')) if name_file.exists() else {}
    table = (raw / '8131932C.bin').read_bytes()
    socket_lists, records, pools, missing = [], [], set(), set()
    for index, row in enumerate(array(table, 8, 24)):
        tag = f'{u32(table, row + 16):08X}'
        data = (raw / f'{tag}.bin').read_bytes()
        entries = []
        for i, o in enumerate(array(data, 16, 64)):
            pool = u32(data, o + 56)
            selector = None
            if struct.unpack_from('<q', data, o + 32)[0]:
                selector = data[pointer(data, o + 32)]
            entries.append(dict(index=i, plug_source=f'{u32(data, o+8):08X}',
                                group=data[o+12], kind=data[o+13], selector=selector,
                                pool=f'{pool:08X}'))
            if pool not in EMPTY:
                pools.add(f'{pool:08X}')
        socket_lists.append(dict(index=index, definition_hash=f'{u32(table, row):08X}',
                                 tag=tag, entries=entries,
                                 character_class='Hunter' if index in [1, 2, 3] else
                                 'Titan' if index in [5, 6, 7] else
                                 'Warlock' if index in [9, 10, 11] else None))
    for tag in sorted(pools):
        path = raw / f'{tag}.bin'
        if not path.exists():
            missing.add(tag)
            continue
        b = path.read_bytes()
        for gi, group in enumerate(array(b, 8, 144)):
            variants = list(array(b, group, 88))
            for vi, variant in enumerate(variants):
                for ri, o in enumerate(array(b, variant, 16)):
                    h, category, entry, subgroup, element, kind, dest = struct.unpack_from('<IIBBBBB', b, o)
                    records.append(dict(pool=tag, group=gi, variant=vi, record=ri,
                                        hash=f'{h:08X}', category=category,
                                        link_entry=entry, link_subgroup=subgroup,
                                        link_element=element, kind=kind, destination=dest,
                                        empty_hash=h in EMPTY,
                                        candidate_names=names.get(f'{h:08X}', [])))
    if missing:
        (_project_path(root / 'missing_ability_pools.txt')).write_text('\n'.join(sorted(missing)), encoding='utf-8')
        raise ValueError(f'{len(missing)} ability pools still need extraction')
    save(root, 'socket_entries.json', socket_lists)
    save(root, 'ability_pool_records.json', records)
    by_pool = {}
    for record in records:
        by_pool.setdefault(record['pool'], []).append(record)
    catalog = []
    for row in socket_lists:
        if not row['character_class']:
            continue
        selections = []
        for entry in row['entries']:
            i = entry['index']
            category = 'sprint' if i == 1 else 'class' if i in [2, 3] else 'movement' if i in [4, 5, 6] else 'grenade' if i in [7, 8, 9] else 'super' if i in [10, 20] else 'melee' if i in [11, 15, 21] else 'passive_or_link'
            selections.append(dict(**entry, selection_category=category,
                                   pool_records=by_pool.get(entry['pool'], [])))
        catalog.append(dict(socket_list_index=row['index'], character_class=row['character_class'],
                            socket_tag=row['tag'], semantic_subclass_name=None,
                            selections=selections))
    save(root, 'skill_hash_catalog.json', catalog)
    print('Subclass lists', len(catalog), 'pool records', len(records), 'nonempty hashes',
          len({x['hash'] for x in records if not x['empty_hash']}))


if __name__ == '__main__':
    main()
