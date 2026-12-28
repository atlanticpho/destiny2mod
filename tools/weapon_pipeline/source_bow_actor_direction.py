"""Admit the current bow's parent direction through its actual FP actor binder.

The native getter is recovered; the live parent-handle selection remains an MC
adapter. The shared camera's typed actor ownership is required, so a same-hash
property from another weapon or an arbitrary actor never authorizes this input.
"""
import os
import shutil
import struct
from pathlib import Path

from inspect_clips import array
from source_motion import read, sha, component_body
from source_named_fields import decode_interface_accessor
from source_object_channels import component
from source_bow_native_inputs import CURRENT_SHA


def preserve_current_dependency_evidence(root, cache, binding, fingerprint):
    """Persist only positive direction dependencies from a fresh actor export.

    The caller checks the current package fingerprint before and after Charm
    discovery. This receipt never re-labels an older complete camera cache.
    """
    root, cache = Path(root), Path(cache)
    paths = {}
    for actor in binding['actors']:
        owner = cache/'owners/raw'/(actor['entity']+'.bin')
        data = owner.read_bytes()
        if sha(data) != actor['entity_sha256']:
            raise ValueError('Current actor evidence owner SHA differs')
        paths[actor['entity']] = owner
        for at in array(data, 8, 12):
            tag = f'{struct.unpack_from("<I", data, at)[0]:08X}'
            path = cache/'components/raw'/(tag+'.bin')
            blob = path.read_bytes();body, schema = component_body(blob)
            if schema == 0x80802C28 and struct.unpack_from('<I', blob, body+0x698)[0] == 0x369E2D86:
                paths[tag] = path
                accessor = f'{struct.unpack_from("<I", blob, body+0x680)[0]:08X}'
                paths[accessor] = cache/'components/raw'/(accessor+'.bin')
            elif schema == 0x80809597:
                graph = component(blob, tag)
                if any((e['namespace'], e['hash']) == ('811C9DC5', '369E2D86') for e in graph['namespace_tables']['local']):
                    paths[tag] = path
    from source_motion import write
    destination = root/'source/bow_actor_direction'
    (destination/'raw').mkdir(parents=True, exist_ok=True)
    rows = []
    for tag, path in sorted(paths.items()):
        shutil.copy2(path, destination/'raw'/path.name)
        rows.append(dict(tag=tag, sha256=sha(path.read_bytes()), current_export_origin=str(path)))
    write(destination/'current_dependency_evidence.json', dict(current_package_fingerprint=fingerprint,
        actor_discovery_fingerprint=binding['game_packages_fingerprint'], dependencies=rows,
        whole_discovery_cache_revalidated=False,
        note='Only the listed positive actor direction dependencies are claimed by this receipt; a full actor cache is not represented as a direction proof.'))


def endpoint(data, at, members):
    resource, schema, target, name, ordinal = struct.unpack_from('<IIQII', data, at)
    if resource == 0xFFFFFFFF:
        if (schema,target,ordinal) != (0xFFFFFFFF,0,65535):
            raise ValueError('Malformed unbound actor endpoint')
        return dict(resource='FFFFFFFF',schema='FFFFFFFF',target=0,name_hash=f'{name:08X}',ordinal=ordinal,unbound=True)
    if ordinal >= len(members) or members[ordinal] != resource:
        raise ValueError('Actor endpoint outside typed component owner')
    return dict(resource=f'{resource:08X}',schema=f'{schema:08X}',target=target,name_hash=f'{name:08X}',ordinal=ordinal)


def discover(root, graphs):
    root = Path(root)
    wanted = [g for g in graphs if '50BC8D0A' in g['channels']]
    if not wanted:
        return None
    imports = []
    for graph in wanted:
        entries = [e for e in graph['namespace_tables']['parent'] if e['target_hash'] == '50BC8D0A']
        if len(entries) != 1 or (entries[0]['namespace'], entries[0]['hash']) != ('5F6317D5', '369E2D86'):
            return None
        imports.append(dict(component=graph['component'], sha256=graph['sha256'], entry=entries[0]))
    binding_path = root/'source/player_motion/actor_camera_binding.json'
    if not binding_path.exists():
        return None
    binding = read(binding_path)
    if not binding.get('provider_default_verified') or not binding.get('actors') or not binding.get('game_packages_fingerprint'):
        return None
    cache = Path(os.environ.get('LOCALAPPDATA', str(Path.home())))/'DestinyWeaponPipeline/actor_camera'/binding['game_packages_fingerprint']
    actors = []
    accessor_records = {}
    for actor in binding['actors']:
        path = cache/'owners/raw'/(actor['entity']+'.bin')
        if not path.exists():
            return None
        data = path.read_bytes()
        if sha(data) != actor['entity_sha256']:
            raise ValueError('Actor direction owner SHA differs')
        members = [struct.unpack_from('<I', data, at)[0] for at in array(data, 8, 12)]
        native, publishers = {}, {}
        for member in members:
            tag = f'{member:08X}'
            p = cache/'components/raw'/(tag+'.bin')
            if not p.exists():
                raise ValueError('Incomplete actor direction component closure '+tag)
            blob = p.read_bytes()
            body, schema = component_body(blob)
            if schema == 0x80802C28:
                configuration = struct.unpack_from('<Q', blob, body+8)[0]
                if struct.unpack_from('<IIQ', blob, body) != (member, 0x80802E74, configuration) or struct.unpack_from('<IIQ', blob, configuration) != (member, 0x80802C28, body):
                    raise ValueError('Actor definition/runtime reciprocal owner differs')
                prop = body+0x678
                relative, accessor, reserved = struct.unpack_from('<qII', blob, prop)
                if prop+relative != body or reserved or any(blob[prop+16:prop+32]) or struct.unpack_from('<I', blob, prop+32)[0] != 0x369E2D86:
                    raise ValueError('Actor direction shaped property differs')
                native[tag] = dict(tag=tag, sha256=sha(blob), definition='80802C28', instance='80802E74',
                                   definition_offset=configuration, runtime_offset=body, property_offset=prop, accessor=f'{accessor:08X}')
            if schema == 0x80809597:
                graph = component(blob, tag)
                matches = [e for e in graph['namespace_tables']['local'] if (e['namespace'], e['hash']) == ('811C9DC5', '369E2D86')]
                if len(matches) == 1:
                    publishers[tag] = dict(tag=tag, sha256=sha(blob), export=matches[0])
        matches = []
        for at in array(data, 24, 56):
            first, second = endpoint(data, at, members), endpoint(data, at+24, members)
            owner = native.get(second['resource'])
            if first['resource'] in publishers and first['schema'] == '808095B0' and owner and second['schema'] == '808098D2' and second['target'] == owner['property_offset']:
                matches.append(dict(offset=at, first=first, second=second, publisher=publishers[first['resource']], native_owner=owner))
        if len(matches) != 1:
            raise ValueError('No unique actor direction getter binding')
        row = matches[0]
        accessor = row['native_owner']['accessor']
        if accessor not in accessor_records:
            # The accessor is a shared original interface dependency, not a
            # synthesized callback table. It was extracted with current actors.
            candidates = [cache/'components/raw'/(accessor+'.bin'), root/'source/bow_actor_direction/raw'/(accessor+'.bin')]
            path = next((p for p in candidates if p.exists()), None)
            if path is None:
                return None
            payload = path.read_bytes()
            desc = decode_interface_accessor(payload)
            if (desc['definition_interface'], desc['instance_interface']) != ('808098D2', '808098D3') or [(e['owner_schema'], e['selector']) for e in desc['entries']] != [('80802E74', 59)]:
                raise ValueError('Actor direction original getter selector differs')
            accessor_records[accessor] = dict(tag=accessor, sha256=sha(payload), descriptor=desc)
        actors.append(dict(entity=actor['entity'], entity_sha256=actor['entity_sha256'], binding=row))
    positive = {a['entity']: a['entity_sha256'] for a in actors}
    for actor in actors:
        for role in ('publisher', 'native_owner'):
            item = actor['binding'][role]
            positive[item['tag']] = item['sha256']
    positive.update({a['tag']: a['sha256'] for a in accessor_records.values()})
    revalidation = None
    evidence_path = root/'source/bow_actor_direction/current_dependency_evidence.json'
    if evidence_path.exists():
        evidence = read(evidence_path)
        rows = {row['tag']: row for row in evidence['dependencies']}
        if set(rows) != set(positive):
            raise ValueError('Current actor dependency evidence closure differs')
        for tag, expected in positive.items():
            current = evidence_path.parent/'raw'/(tag+'.bin')
            if not current.exists() or sha(current.read_bytes()) != expected or rows[tag]['sha256'] != expected:
                raise ValueError('Current actor dependency bytes differ '+tag)
        revalidation = dict(report='source/bow_actor_direction/current_dependency_evidence.json',
                            report_sha256=sha(evidence_path.read_bytes()), **evidence)
    return dict(schema=1, channel='50BC8D0A', parent_namespace='5F6317D5', parent_hash='369E2D86',
        publisher_namespace='811C9DC5', native_schema='80802E74', selector=59, getter_rva='000C0390',
        direction_offset=0xB2C, math_rva='0022EFF0', current_image_sha256=CURRENT_SHA,
        source_getter_recovered=True, source_actor_binder_recovered=True, native_live_parent_dispatch_executed=False,
        actor_discovery_fingerprint=binding['game_packages_fingerprint'], consumer_imports=imports, actors=actors,
        entire_actor_cache_revalidated_against_current_packages=False,
        current_positive_dependency_revalidation=revalidation,
        accessors=list(accessor_records.values()),
        adapter='MC current actor view direction, per render; native parent handle/actor aim override selection is host-owned',
        mc_to_source_basis=[[0,0,-1],[1,0,0],[0,1,0]],
        coordinate_evidence='Inverse of convert.vector [source.y,source.z,-source.x]; same NativeLens source world basis (-z,x,y). No 16/38 scale applies to unit directions/radians. Left/right held-mesh reflection does not mirror the parent actor world vector.',
        output='[atan2(source.y,source.x),atan2(-source.z,sqrt(source.x^2+source.y^2)),0,0]; native XY mask retained')
