"""Use a shipped dynamic declaration to locate sandbox configuration data.

Confirm the 'abilities' declared array and value membership. Opaque row keys,
item modifier integers and runtime execution remain unassigned.
"""
import argparse
import hashlib
import json
from pathlib import Path
from trace_player import resource,u32
from trace_action_graph import typed
from export_skeleton import fnv1


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    schemas=json.loads((a.out/'native_runtime_schemas.json').read_text('utf-8'))['records']
    schema=next(r for r in schemas if r['hash']=='80C0D76D')
    prop=[r for r in schema['properties'] if r['name_hash']==fnv1('abilities')]
    if len(prop)!=1 or not any(r['text']=='abilities' for r in prop[0]['same_file_name_candidates']):raise ValueError('Current abilities declaration missing')
    tag='80C0D76F';b=(a.out/'raw'/(tag+'.bin')).read_bytes();payload=resource(b,24)
    if not payload or f'{payload[0]:08X}'!=schema['hash'] or schema['struct_size']!=32:raise ValueError('Current configuration payload/schema mismatch')
    head=payload[1]+prop[0]['byte_offset'];rows=[];lookup={}
    for i,off in enumerate(typed(b,head,24,0x80802F9A)):
        values=[]
        for j,o in enumerate(typed(b,off+8,4,0x80800070)):
            h=f'{u32(b,o):08X}';value=dict(index=j,offset=o,hash=h);values.append(value)
            lookup.setdefault(h,[]).append(dict(row_index=i,value_index=j,value_offset=o))
        rows.append(dict(index=i,offset=off,raw_key_hash=f'{u32(b,off):08X}',raw_secondary_hash=f'{u32(b,off+4):08X}',values=values,row_key_semantics_verified=False))
    properties=json.loads((a.out/'native_item_property_candidates.json').read_text('utf-8'))['records'];links=[];unresolved=[]
    for item in properties:
        h=item['candidate_name_hash']
        if h=='811C9DC5':continue
        matches=lookup.get(h,[]);record=dict(inventory_hash=item['inventory_hash'],source_hash=item['source_hash'],source_offset=item['offset']+4,
            candidate_name_hash=h,configuration_matches=matches,hash_value_membership_verified=bool(matches),
            runtime_selection_or_animation_binding_verified=False)
        links.append(record)
        if not matches:unresolved.append(record)
    components=json.loads((a.out/'player_structure.json').read_text('utf-8'))['components'];class_metadata=[];by_hash={r['hash']:r for r in schemas}
    for component in components:
        for r in component['resources']:
            definition=by_hash.get(r['class_id'])
            if not definition:continue
            literals=[s for s in definition['literal_strings'] if s['text'] in ('c_titan_character_translation','c_hunter_character_translation','c_warlock_character_translation','c_script_ability_manager')]
            if literals:class_metadata.append(dict(component=component['hash'],pointer_offset=r['pointer_offset'],payload_offset=r['data_offset'],
                type_definition=r['class_id'],type_source_sha256=definition['sha256'],literal_evidence=literals,
                all_entity_actions_have_this_class=False))
    result=dict(source_hash=tag,source_sha256=hashlib.sha256(b).hexdigest(),payload_offset=payload[1],type_definition=schema['hash'],
        type_source_sha256=schema['sha256'],declared_abilities_property=prop[0],abilities_array_header_offset=head,
        rows=rows,item_modifier_value_links=links,unresolved_value_memberships=unresolved,player_component_type_literals=class_metadata,
        declared_array_location_verified=True,runtime_ability_selection_verified=False,skill_animation_bindings_confirmed=0,
        note='Hash membership in a declared abilities configuration is confirmed, but does not resolve item modifier IDs, state selection, animation ownership or events.')
    (a.out/'native_sandbox_configuration.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8')
    print('declared abilities rows',len(rows),'named item records',len(links),'matching value membership',len(links)-len(unresolved),'unresolved',len(unresolved),'skill bindings 0')


if __name__=='__main__':main()
