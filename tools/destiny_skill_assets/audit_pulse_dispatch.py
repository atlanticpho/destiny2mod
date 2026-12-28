"""Read-only build-86657 grenade reference/selection-table audit.

Only writes art/abilities/d2_pulse_86657/analysis/dispatch. Resource ownership,
serialized selection lists and actual native dispatch are reported separately.
No Minecraft exporter, runtime source modification or game launch is performed.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import gzip
import hashlib
import json
import sqlite3
import struct
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[2]
SOURCE = _project_path(ROOT / 'art/abilities/d2_pulse_86657')
BASE = _project_path(ROOT / 'art/guardian_animations/d2_original_20260921')
DEST = SOURCE / 'analysis/dispatch'
FOLDERS = [SOURCE/'raw', _project_path(ROOT/'art/abilities/d2_grenades_86657/raw'), _project_path(BASE/'raw')]
BUILD = '86657.20.08.23.1800.d2_rc'


def sha(data):
    return hashlib.sha256(data).hexdigest()


def u32(data, offset):
    return struct.unpack_from('<I', data, offset)[0]


def raw(tag):
    for folder in FOLDERS:
        path = folder / (tag + '.bin')
        if path.exists():
            return path, path.read_bytes()
    raise FileNotFoundError(tag)


def fnv1(word):
    value = 2166136261
    for byte in word.encode('utf-8'):
        value = ((value * 16777619) & 0xffffffff) ^ byte
    return f'{value:08X}'


def typed_array(data, field, stride, schema):
    count = struct.unpack_from('<Q', data, field)[0]
    if not count:
        return dict(field_offset=field, count=0, schema=f'{schema:08X}', rows=[])
    pointer = field + 8
    header = pointer + struct.unpack_from('<q', data, pointer)[0]
    if not (4 <= header and header + 16 + count*stride <= len(data)):
        raise ValueError(f'Array bounds at {field:X}')
    assert u32(data, header-4) == 0x80809FBD
    assert struct.unpack_from('<Q', data, header)[0] == count
    assert u32(data, header+8) == schema
    return dict(field_offset=field, pointer_offset=pointer, header_offset=header,
                count=count, schema=f'{schema:08X}', stride=stride,
                rows=list(range(header+16, header+16+count*stride, stride)))


def entry(db, tag):
    row = db.execute('SELECT class,size,package,entry_index FROM entries WHERE hash=?',
                     (int(tag,16),)).fetchone()
    if row is None:
        return dict(tag=tag, indexed=False)
    return dict(tag=tag, indexed=True, package_class=f'{row[0]:08X}', bytes=row[1],
                package=row[2], entry_index=row[3])


def entity(db, tag):
    path, data = raw(tag)
    meta = entry(db,tag)
    assert meta['package_class'] == '80809C0F'
    assert struct.unpack_from('<Q',data)[0] == len(data) == meta['bytes']
    table = typed_array(data, 16, 12, 0x80809C04)
    resources = []
    for offset in table['rows']:
        target = f'{u32(data,offset):08X}'
        record = dict(reference_offset=offset, **entry(db,target))
        try:
            rpath, payload = raw(target)
        except FileNotFoundError:
            record['extracted'] = False
        else:
            record.update(extracted=True,source=str(rpath.relative_to(ROOT)),sha256=sha(payload))
            if record.get('package_class') == '80809C36':
                for field, role in ((16,'instance'),(24,'definition')):
                    at = field + struct.unpack_from('<q',payload,field)[0]
                    assert 4 <= at < len(payload)
                    record[role] = dict(offset=at, resource_type=f'{u32(payload,at-4):08X}',
                        prefix_owner=f'{u32(payload,at):08X}', prefix_class=f'{u32(payload,at+4):08X}')
        resources.append(record)
    return dict(**meta, source=str(path.relative_to(ROOT)), sha256=sha(data),
                name_hash=f'{u32(data,8):08X}', resource_array=table, resources=resources,
                native_spawn_event_verified=False)


def effect_table(db, tag):
    path, data = raw(tag)
    meta = entry(db,tag)
    assert meta['package_class'] == '80808BCD'
    assert struct.unpack_from('<Q',data)[0] == len(data) == meta['bytes']
    groups = []
    # Two independent typed category lists. Meanings and priority are unresolved.
    for root_field in (0x80, 0x98):
        table = typed_array(data, root_field, 24, 0x80808BD5)
        categories = []
        for row in table['rows']:
            materials = typed_array(data, row+8, 32, 0x80808BD7)
            material_rows = []
            for item in materials['rows']:
                entities = typed_array(data,item+8,4,0x80800014)
                targets = [dict(reference_offset=at,**entry(db,f'{u32(data,at):08X}'))
                           for at in entities['rows']]
                material_rows.append(dict(offset=item,key=f'{u32(data,item):08X}',
                    unknown_u32_04=u32(data,item+4),unknown_u64_18=struct.unpack_from('<Q',data,item+24)[0],
                    resource_array=entities,targets=targets))
            categories.append(dict(offset=row,category_code=u32(data,row),
                unknown_u32_04=u32(data,row+4),material_array=materials,materials=material_rows))
        groups.append(dict(**table,categories=categories))
    return dict(**meta,source=str(path.relative_to(ROOT)),sha256=sha(data),
        prefix_words=[f'{u32(data,o):08X}' for o in range(0x80,0xB0,4)],
        groups=groups, category_enum_verified=False, material_key_consumer_checked_in_this_audit=False,
        list_selection_checked_in_this_audit=False, native_skill_event_verified=False,
        supplemental_native_selection_audit='native_selection/summary.json')


def component_reference(db, tag, target, offset, expected_definition,
                        enclosing_prefix, enclosing_class):
    path, data = raw(tag)
    meta = entry(db,tag)
    assert meta['package_class'] == '80809C36'
    assert len(data) == meta['bytes'] == struct.unpack_from('<Q',data)[0]
    definition = 24 + struct.unpack_from('<q',data,24)[0]
    instance = 16 + struct.unpack_from('<q',data,16)[0]
    assert u32(data,definition-4) == expected_definition
    assert u32(data,enclosing_prefix) == int(tag,16)
    assert u32(data,enclosing_prefix+4) == enclosing_class
    assert u32(data,offset) == int(target,16)
    lo, hi = max(0,offset-64),min(len(data),offset+64)
    prefix_occurrences = [o for o in range(0,len(data)-16,4)
        if u32(data,o)==int(tag,16) and u32(data,o+4)==enclosing_class]
    all_prefixes = [o for o in range(0,offset,4)
        if u32(data,o)==int(tag,16) and u32(data,o+4)&0xffff0000==0x80800000]
    assert max(all_prefixes) == enclosing_prefix
    peer = struct.unpack_from('<Q',data,enclosing_prefix+8)[0]
    assert 0 <= peer < len(data)-16
    assert u32(data,peer) == int(tag,16)
    assert struct.unpack_from('<Q',data,peer+8)[0] == enclosing_prefix
    return dict(source=tag,target=target,reference_offset=offset,
        source_file=str(path.relative_to(ROOT)),source_sha256=sha(data),
        source_package=meta, destination_package=entry(db,target),
        instance=dict(offset=instance,allocation_marker=f'{u32(data,instance-4):08X}',
                      header_type=f'{u32(data,instance+4):08X}',
                      resource_type=f'{u32(data,instance-4):08X}',
                      prefix_class=f'{u32(data,instance+4):08X}'),
        root_definition=dict(offset=definition,allocation_marker=f'{expected_definition:08X}',
                             header_type=f'{u32(data,definition+4):08X}',
                             resource_type=f'{expected_definition:08X}',
                             prefix_class=f'{u32(data,definition+4):08X}'),
        type_field_scope='allocation_marker is prefix-4; header_type is prefix+4; legacy resource_type/prefix_class aliases preserve these distinct values',
        enclosing_owner_class_prefix=dict(offset=enclosing_prefix,schema=f'{enclosing_class:08X}',
            reference_delta=offset-enclosing_prefix,
            encoded_object_offset=struct.unpack_from('<Q',data,enclosing_prefix+8)[0],
            all_same_prefix_offsets=prefix_occurrences,
            nearest_self_owned_prefix_before_reference=True,
            paired_instance_prefix=dict(offset=peer,schema=f'{u32(data,peer+4):08X}',
                encoded_definition_offset=enclosing_prefix),
            scope='Paired serialized prefixes and physical reference delta; native field layout/consumer not inferred'),
        byte_window=dict(offset=lo,end_exclusive=hi,hex=data[lo:hi].hex()),
        serialized_reference_confirmed=True, field_semantics_verified=False,
        field_semantics_checked_in_this_audit=False,
        supplemental_context_producer_audit='context_producers/summary.json',
        native_event_verified=False)


def dictionary_matches(wanted, path):
    matches = {}
    with gzip.open(path,'rt',encoding='utf-8') as words:
        for word in words:
            word = word.rstrip('\r\n')
            key = fnv1(word)
            if key in wanted:
                values = matches.setdefault(key,[])
                if word not in values:
                    values.append(word)
    return matches


def save(name, value):
    (DEST/name).write_text(json.dumps(value,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')


def main(wordlist):
    DEST.mkdir(parents=True,exist_ok=True)
    db_path = _project_path(BASE/'package_index.sqlite3')
    db = sqlite3.connect('file:'+db_path.as_posix()+'?mode=ro',uri=True)
    refs = [component_reference(db,'80BC3136','80B80DC5',0x19D8,0x80804368,0x1970,0x8080436D),
            component_reference(db,'80BC3146','80BFB0ED',0xC70,0x8080388F,0xC38,0x80809BD8)]
    tags = sorted({p.stem for folder in FOLDERS[:2] for p in folder.glob('*.bin')
        if entry(db,p.stem).get('package_class') == '80808BCD'})
    tables = [effect_table(db,t) for t in tags]
    selected = next(t for t in tables if t['tag']=='80BFB0ED')
    bindings = [dict(root_field=g['field_offset'],category_row=c['offset'],category_code=c['category_code'],
        material_row=m['offset'],material_key=m['key'],resource_array=m['resource_array'],
        targets=m['targets'],target=target)
        for g in selected['groups'] for c in g['categories'] for m in c['materials']
        for target in m['targets'] if target['tag']=='80BFB150']
    focus = next(x for x in bindings if x['target']['reference_offset']==0x960)
    assert (focus['root_field'],focus['category_row'],focus['category_code'],focus['material_row'],
            focus['material_key'],focus['resource_array']['header_offset']) == (0x98,0x430,1,0x780,'54FC684B',0x950)
    selected_bytes = raw('80BFB0ED')[1]
    stored_owner_words = [o for o in range(0,len(selected_bytes)-3,4)
                          if u32(selected_bytes,o)==0x80BFB150]
    assert sorted(x['target']['reference_offset'] for x in bindings) == stored_owner_words
    assert len(bindings) == 13
    assert {(x['root_field'],x['category_code']) for x in bindings} == {(0x98,1)}
    owners = [entity(db,t) for t in ['80B80DB4','80B80DC5','80BFB150']]
    assert owners[0]['name_hash'] == fnv1('pulse_grenade')
    for owner,target,offset in zip(owners,['80BC3136','80BC3146','80F2F014'],[0xE4,0xE4,0xCC]):
        assert any(r['tag']==target and r['reference_offset']==offset for r in owner['resources'])
    wanted = {m['key'] for t in tables for g in t['groups'] for c in g['categories'] for m in c['materials']}
    for t in ['80BC3136','80BC3146']:
        data = raw(t)[1]
        wanted.update(f'{u32(data,o):08X}' for o in range(0,len(data)-3,4))
    matches = dictionary_matches(wanted,wordlist)
    assert matches['54FC684B'] == [r'content\common\materials\default.material.tft']
    for t in tables:
        for g in t['groups']:
            for c in g['categories']:
                for m in c['materials']:
                    m['dictionary_labels'] = matches.get(m['key'],[])
    save('component_references.json',dict(build=BUILD,references=refs))
    save('effect_selection_tables.json',dict(build=BUILD,tables=tables,
        selection_order_checked_in_this_audit=False,native_event_dispatch_verified=False,
        supplemental_native_selection_audit='native_selection/summary.json'))
    save('entity_owners.json',dict(build=BUILD,entities=owners))
    save('80BFB150_selection_bindings.json',dict(build=BUILD,table='80BFB0ED',bindings=bindings,
        selected_focus=focus,counts_are_serialized_resources_not_emitted_particles=True,
        list_consumption_checked_in_this_audit=False,native_pulse_dispatch_verified=False,
        supplemental_native_selection_audit='native_selection/summary.json'))
    save('dictionary_labels.json',dict(source=str(wordlist),sha256=sha(wordlist.read_bytes()),
        dictionary_version='Installed Charm dictionary; not a build-86657 engine capture',
        algorithm='FNV1 UTF8 32-bit',matches=matches,
        names_are_not_runtime_binding_evidence=True))
    save('summary.json',dict(build=BUILD,input_index=str(db_path.relative_to(ROOT)),
        input_index_sha256=sha(db_path.read_bytes()),analysis_script_sha256=sha(_project_path(Path(__file__)).read_bytes()),
        effect_tables=len(tables),selected_owner_appearances=len(bindings),
        focus_reference_is_typed_tag_array=True,
        focus_material_key='54FC684B',focus_material_name=matches['54FC684B'],
        root_name=owners[0]['name_hash'],root_name_matches_pulse_grenade=True,
        all_three_stored_reference_offsets_revalidated=True,
        original_skill_hash_dispatch_verified=False,
        scope='Serialized structure audit; native selection is in native_selection/summary.json; context producer is in context_producers/summary.json',
        gaps_are_limited_to_this_audit=True,
        gaps=['8080436D serialized prefix +0x68 field consumer', '80809BD8 serialized prefix +0x38 field consumer',
              '80808BD5 category enum meaning',
              'native pulse/impact/timer event and specific entity spawn'],
        ready_to_port=False,runtime_changed=False))
    print(json.dumps(dict(effect_tables=len(tables),selected_owner_appearances=len(bindings),
        typed_focus_reference=True,material_key=focus['material_key'],ready_to_port=False)))


if __name__ == '__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--wordlist',type=Path,default=_project_path(Path('D:/download/Charm_Latest/wordlist.txt.gz')))
    args=parser.parse_args()
    main(args.wordlist)
