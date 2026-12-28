"""Bound current namespace binder callbacks to native classes and owned records.

No values are supplied for missing bow inputs.  The twelve-player bridge is
identified through its original table, callback registration and player-pool
consumer; it is not relabelled as twelve weapon parts.  Definition addresses
read by a callback are not assumed to name an instantiated bow component.
"""
import argparse
import struct
from pathlib import Path

from current_native_schema_index import CurrentSchemaIndex
from decode_action_selectors import fnv
from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from source_material_object_scope import source_objects
from source_motion import read, sha, write, component_body


BLOCKS = ((0x6D30BC, 0x6D82B9), (0x93F78C, 0x9414D3), (0xFA4421, 0xFA6168))
CLASSES = (
    ('808032AB', '0x143ec0eb0', 0x83C90, (0x833F0, 0x856B0), (0x4E8, 0x4EC)),
    ('8080B769', '0x143ed1290', 0xD84290, (0xD840B0,), (0x4C, 0x50)),
    ('8080B4B5', '0x143ebee90', 0x50C120, (0x50C190, 0x50C4D0), ()),
)


def owned_records(root, runtime_schemas):
    root = Path(root)
    catalog = read(root/'source/catalog.json')
    assert catalog['strategy'] == 'DESTINY2_LATEST'
    objects, selection = source_objects(root)
    owners = sorted({obj['owner'] for obj in objects})
    sources, matches = [], []
    for path in sorted((root/'source/raw').glob('*.bin')):
        data = path.read_bytes()
        metadata = read(path.with_suffix('.json'))
        assert sha(data) == metadata['sha256'].lower(), path
        tag = int(path.stem, 16)
        try:
            body, schema = component_body(data)
        except ValueError:
            body, schema = None, None
        sources.append(dict(tag=path.stem, sha256=sha(data), bytes=len(data),
                            main_body_offset=body, main_body_schema=None if schema is None else f'{schema:08X}'))
        for runtime in runtime_schemas:
            needle = struct.pack('<II', tag, runtime)
            at = 0
            while True:
                at = data.find(needle, at)
                if at < 0:
                    break
                start = at
                at += 1
                if start % 4 or start+16 > len(data):
                    continue
                back = struct.unpack_from('<Q', data, start+8)[0]
                if back+16 > len(data):
                    continue
                owner, definition, reciprocal = struct.unpack_from('<IIQ', data, back)
                if owner != tag or reciprocal != start:
                    continue
                matches.append(dict(tag=path.stem, runtime_schema=f'{runtime:08X}',
                    definition_schema=f'{definition:08X}', runtime_reference_offset=start,
                    reciprocal_reference_offset=back, sha256=sha(data)))
    return dict(root=str(root), selected_art=selection, object_graph_owners=owners,
                source_record_count=len(sources), checked_source_records=sources,
                reciprocal_component_matches=matches,
                scope='Current exported raw closure only; absent records do not prove absence from the protected live game factory.')


def run(roots, out):
    out = Path(out)
    native = CurrentNativeIndex()
    schemas = CurrentSchemaIndex(native)
    groups = [g for a, b in BLOCKS for g in registrations(native, a, b)]
    types = []
    for schema, descriptor, helper, wrappers, offsets in CLASSES:
        identity = schemas.schema(schema)
        assert len(identity['native_identities']) == 1
        assert identity['native_identities'][0]['descriptor'] == descriptor
        registry = [g for g in groups if g['descriptor'] == descriptor]
        assert len(registry) == 1
        methods = registry[0]['methods']
        assert all(any(int(m['callback'], 16) == BASE+w for m in methods) for w in wrappers)
        for rva in (helper, *wrappers):
            native.dump(rva, out/f'current-{rva:08X}.asm')
        types.append(dict(runtime_class=identity, method_registry=registry[0],
            helper_rva=f'{helper:08X}', registered_wrapper_rvas=[f'{w:08X}' for w in wrappers],
            namespace_configuration_offsets=[f'0x{at:X}' for at in offsets],
            configuration_definition_schema_recovered=False,
            configuration_values_are_not_read_from_unrelated_source=True))
    actual = struct.unpack_from('<12I', native.image, 0x289A460)
    player_rows = [dict(slot=i, namespace=f'{value:08X}', source_name=f'player_{i}',
                       fnv_matches=fnv(f'player_{i}') == f'{value:08X}')
                   for i, value in enumerate(actual)]
    assert all(row['fnv_matches'] for row in player_rows)
    assert len(set(actual)) == 12 and 0x811C9DC5 not in actual
    native.dump(0x50C2E0, out/'current-0050C2E0.asm')
    native.dump(0x1611E00, out/'current-01611E00.asm')
    weapons = [owned_records(root, {int(c[0], 16) for c in CLASSES}) for root in roots]
    report = dict(schema=1, current_image_sha256=native.sha256, native_types=types,
        player_identity_bridge=dict(namespace_table_rva='0289A460', rows=player_rows,
            runtime_identity_slot_start='0x30', runtime_slot_stride=16,
            original_identity_resolver_rva='01611E00', original_player_actor_field='0x78',
            player_pool_enumerator_rva='0050C4D0', normal_namespace='player_i',
            no_matching_identity_fallback_namespace='811C9DC5',
            is_weapon_part_or_perk_slot_table=False),
        weapons=weapons, target_inputs={'Ticuu_DC11C6CF':'owned publisher not recovered',
                                     'Trinity_3592477A':'owned publisher not recovered'},
        original_runtime_instance_factory_executed=False,
        unknown_inputs_filled=False, production_changed=False,
        conclusion='Native callback class identities and the player bridge are recovered. No reciprocal instance of these three classes occurs in the checked current bow raw closure, so their callback configuration offsets cannot be reported as actual bow configuration values. The two missing publishers remain unresolved; neither zero nor another weapon same-hash producer is substituted.')
    write(out/'report.json', report)
    print('BOW_CURRENT_TYPED_BINDERS', len(types), 'registered classes,', len(player_rows),
          'verified player namespaces,', sum(w['source_record_count'] for w in weapons),
          'current raw records,', sum(len(w['reciprocal_component_matches']) for w in weapons),
          'owned matching reciprocal instances')
    return report


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('roots', nargs='+')
    parser.add_argument('--out', required=True)
    args = parser.parse_args()
    run(args.roots, args.out)
