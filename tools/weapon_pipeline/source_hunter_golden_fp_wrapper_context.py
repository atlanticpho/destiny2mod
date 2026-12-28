"""Inspect only Golden's retained FP wrapper, its declared components and ports."""
import hashlib
import json
from pathlib import Path
import struct
import sys

ROOT = Path(__file__).resolve().parents[2]
sys.path[:0] = [str(ROOT/'tools'), str(ROOT/'tools/weapon_pipeline'),
               str(ROOT/'tools/destiny_skill_assets/latest'),
               'E:/destiny2mod-workspace/toolchains/research-python/weapon']
from artifact_store import ArtifactStore
from source_hunter_golden_extract import WORK, package, sha
from source_hunter_golden_fp import source
from source_object_channels import component
from trace_player import array, resource


def pin(path):
    path = Path(path)
    return dict(path=str(path), sha256=sha(path), bytes=path.stat().st_size)


def main():
    out = WORK/'c12-fpwrapper-context'
    scopes = [WORK/'fp-actor1', WORK/'fp-components1']
    locks = [json.loads((p/'source_lock_245114.json').read_text(encoding='utf-8')) for p in scopes]
    versions = {lock['exe_version'] for lock in locks}
    assert versions == {'245114.26.10.13.2000.v500_live.main'}
    executable = Path(locks[0]['game_path'])/'destiny2.exe'
    tiger = Path(locks[0]['tiger_path'])
    expected_packages = {row['path']:row for lock in locks for row in lock['package_files']}

    def current():
        result = dict(exe_sha256=sha(executable), tiger_sha256=sha(tiger),
            packages=[package(Path(path)) for path in sorted(expected_packages)])
        assert all(result['exe_sha256'] == lock['exe_sha256'] and result['tiger_sha256'] == lock['tiger_sha256'] for lock in locks)
        assert result['packages'] == [expected_packages[path] for path in sorted(expected_packages)]
        return result

    before = current()
    store = ArtifactStore()
    store.depend_on(scopes+[WORK/'c12-ownfactory-context/receipt.json'])
    token = store.reserve('hunter-golden-context', [out])
    out.mkdir()
    retained = {}
    for scope, lock in zip(scopes, locks):
        verification = json.loads((scope/'verification.json').read_text(encoding='utf-8'))
        assert verification['before_after_source_unchanged'] and verification['extraction_returncode'] == 0
        assert verification['lock_sha256'] == sha(scope/'source_lock_245114.json')
        for row in verification['records']:
            path = scope/'raw'/(row['tag']+'.bin')
            assert sha(path) == row['sha256'] and path.stat().st_size == row['bytes']
            retained[row['tag']] = pin(path)

    wrapper_tag = '80C3C21E'
    wrapper = source(wrapper_tag)
    assert retained[wrapper_tag]['sha256'] == hashlib.sha256(wrapper).hexdigest()
    members = []; graphs = []
    for index, at in enumerate(array(wrapper, 8, 12)):
        tag = f'{struct.unpack_from("<I",wrapper,at)[0]:08X}'
        raw = source(tag)
        assert tag in retained and retained[tag]['sha256'] == hashlib.sha256(raw).hexdigest()
        definition = resource(raw, 24)
        members.append(dict(index=index, tag=tag, declaration_offset=at, source=retained[tag],
            definition_schema=f'{definition[0]:08X}', definition_offset=definition[1]))
        if definition[0] == 0x80809597:
            decoded = component(raw, tag)
            graph = dict(source=retained[tag], component=tag, channels=len(decoded['channels']),
                namespace_tables=decoded['namespace_tables'],
                desired_key_channels=[row for row in decoded['channels'].values() if row['hash'] == '978987E2'],
                desired_local_exports=[row for row in decoded['namespace_tables']['local'] if row['hash'] == '978987E2'],
                desired_namespace_entries=[dict(table=name, **row) for name, rows in decoded['namespace_tables'].items()
                                           for row in rows if row['namespace'] == '5F6317D5'],
                exact_pair_entries=[dict(table=name, **row) for name, rows in decoded['namespace_tables'].items()
                                   for row in rows if (row['namespace'],row['hash']) == ('5F6317D5','978987E2')])
            graphs.append(graph)
            (out/(tag.lower()+'-graph.json')).write_text(json.dumps(decoded, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')

    bindings = []
    for index, at in enumerate(array(wrapper, 24, 56)):
        endpoints = []
        for field in (0, 24):
            tag, schema, offset, namespace, member_index, mode, reserved = struct.unpack_from('<IIQIhbb', wrapper, at+field)
            assert mode == reserved == 0
            if member_index >= 0:
                assert f'{tag:08X}' == members[member_index]['tag']
                assert 0 <= offset < retained[f'{tag:08X}']['bytes']
            else:
                assert (tag,schema,offset,member_index) == (0xffffffff,0xffffffff,0,-1)
            endpoints.append(dict(tag=f'{tag:08X}', schema=f'{schema:08X}', source_offset=offset,
                namespace=f'{namespace:08X}', member_index=member_index, mode=mode, reserved=reserved))
        bindings.append(dict(index=index, wrapper_offset=at, endpoints=endpoints, raw56=wrapper[at:at+56].hex()))
    assert len(members) == 8 and len(bindings) == 89 and len(graphs) == 1
    assert not graphs[0]['desired_local_exports'] and not graphs[0]['desired_key_channels']
    assert not graphs[0]['exact_pair_entries']
    literal = []
    for tag in [wrapper_tag]+[m['tag'] for m in members]:
        raw = source(tag); matches = {}
        for key in (0x978987E2, 0x5F6317D5):
            word = struct.pack('<I',key)
            matches[f'{key:08X}'] = [i for i in range(len(raw)-3) if raw[i:i+4] == word]
        assert not matches['978987E2']
        literal.append(dict(tag=tag, source=retained[tag], exact_little_endian_occurrences=matches))
    namespace_ports = [dict(binding=b['index'], endpoint=e) for b in bindings for e in b['endpoints']
                       if e['namespace'] in ('5F6317D5','978987E2')]
    assert not namespace_ports
    after = current()
    assert before == after
    report = dict(schema=1, source_version=next(iter(versions)),
        scope='Only own FP actor80C3C21E, its8 declared components,89 bindings and the single declared channel graph. No package content/index scan, new extraction or unrelated actor traversal.',
        retained_current_source_proof=[dict(lock=pin(p/'source_lock_245114.json'), extraction_verification=pin(p/'verification.json')) for p in scopes],
        before_after_current_source_unchanged=True, current_source_before=before, current_source_after=after,
        wrapper=retained[wrapper_tag], declared_components=members, wrapper_bindings=bindings,
        endpoint_count=178, null_sentinel_endpoints=sum(e['member_index'] == -1 for b in bindings for e in b['endpoints']),
        desired_namespace_wrapper_ports=namespace_ports, owned_channel_graphs=graphs, exact_literal_checks=literal,
        result='NEGATIVE_IN_EXACT_FP_WRAPPER_STATIC_SCOPE',
        precise_positive_fact='The owned FP graph80C44E6F has namespace5F6317D5 only as a parent import of key5FE9D260 -> channel86/4AC23124 at36196. It is not key978987E2 and is not a local export.',
        missing_runtime_context='C12 import5F6317D5:978987E2 still requires the actual registered peer/local-export graph selected by runtime ownerhandle+2C and own-scope enumeration. These static FP wrapper declarations do not identify that runtime peer graph/parentHandle.',
        global_publisher_absence_claim=False, namespace_parent_not_assumed_actor_parent=True,
        no_unknown_zero_or_ADS_substitution=True, runtime_or_manifest_modified=False,
        build_or_client_started=False, stop_boundary='No matching local export in this exact declared FP scope; no expansion to unknown player actor or global package index.')
    (out/'receipt.json').write_text(json.dumps(report, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')
    store.complete(token)
    print(json.dumps(dict(result=report['result'], components=len(members), bindings=len(bindings),
        graphs=len(graphs), local_exports=len(graphs[0]['namespace_tables']['local']),
        desired_local_exports=0, receipt=str(out/'receipt.json'))))


if __name__ == '__main__':
    main()
