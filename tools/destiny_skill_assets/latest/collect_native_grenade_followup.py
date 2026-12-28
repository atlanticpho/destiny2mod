"""Resolve the five default/conditional grenade routes on already extracted bytes.

No animation is re-decoded. Default-state initialization and conditional
modifier ownership are explicit evidence classes, not observed live selection.
"""
import argparse
import copy
import json
import struct
from pathlib import Path
from collect_named_melee_actions import ROOT, EV, ref, save
from trace_player import resource, pointer, u32
from trace_action_graph import typed
from divinity_current_native_index import CurrentNativeIndex, BASE
from current_native_schema_index import CurrentSchemaIndex


def need(value,message):
    if not value:raise ValueError(message)


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--references',type=Path,required=True);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args()
    out=a.out.resolve();out.mkdir(parents=True,exist_ok=False);old=json.loads(a.references.read_bytes());inputs={}
    def read(tag):
        row=old['inputs'][tag];p=Path(row['path']);need(ref(p)['sha256']==row['sha256'],'Extracted source changed: '+tag);inputs[tag]=row;return p.read_bytes()
    join=json.loads(Path(old['item_join']['path']).read_bytes());need(ref(old['item_join']['path'])==old['item_join'],'Item join changed')
    native=CurrentNativeIndex();need(native.sha256==old['native_image']['sha256'],'Current native image changed')
    schemas=CurrentSchemaIndex(native);default_schema=schemas.schema('8080365C')
    global_at=0x180A4D5+7+0x1274C1C;descriptor=struct.unpack_from('<Q',native.image,global_at)[0]
    need(f'0x{descriptor:x}' in {v['descriptor']for v in default_schema['native_identities']},'Default-state initializer dispatch type differs')
    functions={}
    for rva in (0x668B70,0x180A360,0x668FE0):
        p=out/'asm'/f'{rva:08X}.asm';native.dump(rva,p);functions[f'{rva:08X}']=ref(p)
    init=Path(functions['00668B70']['path']).read_text('utf8');copy_keys=Path(functions['0180A360']['path']).read_text('utf8')
    need('lea rbx, [rsi + 0xd20]' in init and 'add rax, 0x650' in init and 'call 0x14180a360' in init,'Default-state initializer path differs')
    need('mov eax, dword ptr [rsp + rdx + 0x38]' in copy_keys and 'mov dword ptr [r11], eax' in copy_keys
        and 'mov eax, dword ptr [rsp + rdx + 0x3c]' in copy_keys and 'mov dword ptr [r11 + 4], eax' in copy_keys,'Default key copy path differs')
    default_evidence=dict(main_definition_inline_action_offset=0x650,initializer=functions['00668B70'],key_copy=functions['0180A360'],getter=functions['00668FE0'],
        source_default_keys=[0x30,0x34],destination_state_keys=[0xD20,0xD24],schema=default_schema,dispatch_descriptor=f'0x{descriptor:x}',dispatch_global_rva=f'{global_at:08X}',
        offline_descriptor_type_word=u32(native.image,descriptor-BASE),runtime_type_initialization_executed=False,live_state_initialized=False)
    template={}
    for route in old['routes']:
        need(route['action_key']=='8079804B','Unexpected existing grenade action family')
        template.setdefault((route['MC_context']['character_class'],route['MC_context']['stance']),route)
    owners={}
    for item in join['records']:
        if item['catalog_contexts'][0]['category']=='grenade':
            for prop in item['property_rows']:owners.setdefault(prop['conditional_wrapper'],set()).add(item['inventory_hash'])
    extras=[]
    for gap in old['gaps']:
        inventory=gap['inventory_hash'];item,=[r for r in join['records']if r['inventory_hash']==inventory];data=read(item['source_hash']);need(u32(data,136)==inventory,'Item identity differs')
        prop=next(p for p in item['property_rows']if p['local_parameter_key']=='811C9DC5');wrapper=read(prop['conditional_wrapper'])
        need(owners[prop['conditional_wrapper']]=={inventory},'Conditional wrapper is shared by distinct grenades')
        export=next(o for o in typed(wrapper,0x50,40,0x80809AED)if u32(wrapper,o+12)==0x8080364D)
        tag=f'{u32(wrapper,export+16):08X}';main=read(tag);definition=pointer(main,u32(wrapper,export+24));main_definition=resource(main,24)[1]
        need(definition==main_definition+0x650,'Export is not the initialized inline action')
        schema,default=resource(main,definition+0x20);need(schema==0x8080365C,'Different source default type')
        keys=struct.unpack_from('<II',main,default+0x30)
        if keys[0]==0x8079804B:
            producer=dict(kind='typed_export_default_initialized_into_getter_state',main_hash=tag,embedded_definition_offset=definition,
                default_offset=default,default_raw64_hex=main[default:default+64].hex(),state_key_pair=[f'{k:08X}'for k in keys],initializer_evidence=default_evidence)
        else:
            need(keys==(0x811C9DC5,0x811C9DC5),'Unknown default branch')
            candidates=[]
            for o in typed(wrapper,8,12,0x80809ACD):
                member=f'{u32(wrapper,o):08X}';b=read(member)
                if resource(b,16)[0]!=0x8080366D:continue
                at=resource(b,24)[1]
                for ordinal,q in enumerate(typed(b,at+0xA8,56,0x8080386B)):
                    if u32(b,q+16)!=0x12FD5473:continue
                    kind,value=resource(b,q+48)
                    if kind==0x8080367D and u32(b,value+16)==0x8079804B:
                        candidates.append(dict(kind='named_grenade_owned_conditional_modifier',modifier_hash=member,modifier_ordinal=ordinal,
                            modifier_offset=q,modifier_raw56_hex=b[q:q+56].hex(),value_offset=value,value_raw32_hex=b[value:value+32].hex(),
                            request_parameter_key='12FD5473',item_parameter_key='811C9DC5',exact_item_parameter_equals_modifier_parameter=False,
                            state_key_pair=[f'{u32(b,value+16):08X}',f'{u32(b,value+20):08X}'],request_activation_verified=False,
                            binding_scope='This grenade exclusively owns this grenade configuration wrapper; typed367D writes the same exported getter state. Actual keyed request/optional modifier activation is unverified.'))
            need(candidates,'No typed owned throw-state producer for '+str(inventory));producer=candidates[0];producer['other_same_key_branches']=candidates[1:]
        for (kind,stance),source in template.items():
            contexts=[c for c in item['catalog_contexts']if c['character_class']==kind]
            if not contexts:continue
            row={k:copy.deepcopy(v)for k,v in source.items()if k in ('selector','selection','MC_context','bank_index','bank_offset','bank_raw48_hex','handle_raw16_hex','hash64','clip_hash','physical_references','action_key')}
            row.update(inventory_hash=inventory,catalog_contexts=contexts,item_hash=item['source_hash'],property=prop,wrapper=prop['conditional_wrapper'],
                wrapper_export_offset=export,wrapper_export_raw40_hex=wrapper[export:export+40].hex(),producer=producer,
                binding_scope=producer['kind'],native_live_activation_verified=False,source_phase=None)
            extras.append(row)
    need(len({r['inventory_hash']for r in extras})==5,'Followup extent differs')
    routes=old['routes']+extras
    save(out/'reference_index.json',dict(status='all26_named_grenades_static_default_or_conditional_body_routes',source_version=old['source_version'],
        previous_routes=ref(a.references),tool=ref(__file__),source_lock=old['source_lock'],inputs=inputs,body_ownership=old['body_ownership'],
        default_initializer_evidence=default_evidence,native_image=old['native_image'],routes=routes,gaps=[],
        unique_source_keys=['8079804B'],unique_body_clips=sorted({r['clip_hash']for r in routes}),native_live_selection_verified=False,
        conditional_activation_gaps=[dict(inventory_hash=r['inventory_hash'],producer_kind=r['producer']['kind'])for r in extras if r['producer']['kind']=='named_grenade_owned_conditional_modifier'],
        source_events_verified=False,converted_again=False,game_verified=False))
    print(json.dumps(dict(named_grenades=len({r['inventory_hash']for r in routes}),new_named_grenades=5,new_clips=0,source_body_clips=len({r['clip_hash']for r in routes}),remaining_conditional_activation_items=3)))


if __name__=='__main__':main()
