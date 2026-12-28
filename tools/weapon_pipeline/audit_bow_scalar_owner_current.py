"""Follow Trinity's actual 8B graph binder to its scalar owner, not a homonym.

This is an evidence audit. It does not inject a value, execute live gameplay,
or equate an entity's exposed setter interface with a caller of that setter.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import struct
from pathlib import Path

from inspect_clips import array
from source_gameplay import inspect
from source_motion import component_body, read, sha, write
from source_named_fields import decode_interface_accessor
from source_object_channels import load


KEY = '8B1CAF28'


def run(root, scan, out):
    root, scan, out = map(Path, (root, scan, out))
    raw = _project_path(root/'source/raw')
    catalog = read(_project_path(root/'source/catalog.json'))['items']
    if len(catalog) != 1:
        raise ValueError('An actual selected pattern owner is required')
    pattern = catalog[0]['pattern']
    data = (raw/(pattern+'.bin')).read_bytes()
    members = [f'{struct.unpack_from("<I", data, at)[0]:08X}' for at in array(data, 8, 12)]
    graphs = {g['component']: g for g in load(root) if KEY in g['channels']}
    bindings = []
    for at in array(data, 24, 56):
        endpoints = []
        for where in (at, at+24):
            tag, schema, target, name, ordinal = struct.unpack_from('<IIQII', data, where)
            tag = f'{tag:08X}'
            if tag != 'FFFFFFFF' and (ordinal >= len(members) or members[ordinal] != tag):
                raise ValueError('Pattern endpoint is outside its typed component owner')
            endpoints.append(dict(tag=tag, schema=f'{schema:08X}', target=target, namespace=f'{name:08X}', ordinal=ordinal))
        first, second = endpoints
        if first['tag'] not in graphs or second['schema'] != '808098D2':
            continue
        payload = (raw/(second['tag']+'.bin')).read_bytes()
        where = second['target']
        if where+36 > len(payload) or struct.unpack_from('<I', payload, where+32)[0] != int(KEY, 16):
            continue
        relative, accessor, reserved = struct.unpack_from('<qII', payload, where)
        base = where+relative
        owner, instance, configuration = struct.unpack_from('<IIQ', payload, base)
        if owner != int(second['tag'], 16) or instance != 0x80808768 or relative != -16 or reserved:
            raise ValueError('Actual scalar getter owner differs')
        if struct.unpack_from('<IIQ', payload, configuration) != (owner, 0x80808769, base):
            raise ValueError('Scalar getter reciprocal definition differs')
        if component_body(payload)[1] != 0x80808766:
            raise ValueError('Scalar component group definition differs')
        accessor = f'{accessor:08X}'
        accessor_path = raw/(accessor+'.bin')
        if not accessor_path.exists():
            accessor_path = _project_path(Path('build/bow-native-inputs-20261009/sibling-accessors/accessors/raw')/(accessor+'.bin'))
        if not accessor_path.exists():
            # The audit accepts an explicitly exported sibling dependency;
            # it never manufactures an accessor from a known selector number.
            candidates = list(_project_path(Path('build/bow-native-inputs-20261009/sibling-accessors')).glob('*/raw/'+accessor+'.bin'))
            if len(candidates) != 1:
                raise ValueError('Missing or ambiguous original scalar accessor')
            accessor_path = candidates[0]
        accessor_data = accessor_path.read_bytes()
        descriptor = decode_interface_accessor(accessor_data)
        if [(e['owner_schema'], e['selector']) for e in descriptor['entries']] != [('80808768', 1)]:
            raise ValueError('Scalar source selector differs')
        bindings.append(dict(pattern_offset=at, endpoints=endpoints, graph_sha256=graphs[first['tag']]['sha256'],
                             graph_leaf=graphs[first['tag']]['channels'][KEY], scalar_sha256=sha(payload),
                             scalar_runtime_offset=base, scalar_definition_offset=configuration,
                             initial_value=struct.unpack_from('<f', payload, base+0x20)[0],
                             accessor=dict(tag=accessor, sha256=sha(accessor_data), descriptor=descriptor)))
    if len(bindings) != 1:
        raise ValueError('No unique actual scalar source binding')
    gameplay = inspect(root, read(_project_path(root/'api_inventory.json')), recoil_only=True)
    translators = [dict(tag=o['tag'], sha256=o['sha256'], channel_bindings=o['channel_bindings']) for o in gameplay['owners']]
    if KEY in str(translators):
        raise ValueError('Revisit a newly discovered owned translator output')
    classified = read(scan/'8B-owner-classification.json')
    report = dict(status='actual_scalar_owner_located_writer_unresolved', channel=KEY,
                  pattern=pattern, pattern_sha256=sha(data), actual_binding=bindings[0],
                  owned_translation_channels=translators, owned_translation_publishes_channel=False,
                  sandbox_scan_count=read(scan/'reference_search.json')['checked'],
                  exact_channel_match_count=len(classified),
                  tf_expression_resource_matches=[r for r in classified if r['reference']=='80806927'],
                  source_setter_interface_is_not_a_call=True,
                  excluded_homonym_vector_component='80CEC082',
                  excluded_projectile_scalar_component='80CF00DD',
                  native_generic_setters=['0008D920', '0008D3B0', '00FD5A20'],
                  actual_weapon_writer_recovered=False, production_value_changed=False,
                  boundary='The owned scalar and its exposed interfaces are proven; actual caller/target value remain unrecovered. TFX consumers and a separate projectile group do not authorize an MC value.')
    write(out/'report.json', report)
    print('BOW_SCALAR_OWNER', report['status'], pattern, bindings[0]['endpoints'][1]['tag'])
    return report


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('root');p.add_argument('--scan', required=True);p.add_argument('--out', required=True)
    a = p.parse_args();run(a.root, a.scan, a.out)
