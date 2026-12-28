"""Bounded exact-item local parameters -> initialized exported default -> FP.

This is static default inheritance, not an observation of live dispatch. Only
Chain Lightning and Combination Blow are admitted; non-item modifier branches
are preserved rather than silently assumed inactive in all native contexts.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
from pathlib import Path
import sqlite3
import struct
import subprocess
import sys

ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/p)) for p in ('tools/destiny_skill_assets/latest','tools/weapon_pipeline','build/weapon-tools/python')]
from collect_named_melee_actions import EV,ref,save
from trace_player import resource,pointer,u32
from trace_action_graph import typed
from decode_action_selectors import decode
from divinity_current_native_index import CurrentNativeIndex,BASE
from current_native_schema_index import CurrentSchemaIndex

TARGETS={1232050831:('80C30F5D','80C3280F','73D45398','80A8A5A4',40),
         2716335211:('80A5B07E','80C33B64','A561CF51','80A8A5A3',25)}


def need(value,message):
    if not value:raise ValueError(message)


def ownership(read,old):
    own=old['ownership'];actor=read(own['entity'])
    members={f'{u32(actor,o):08X}' for o in typed(actor,8,12,0x80809ACD)}
    item=read(own['component']);o=own['field_offset']
    need(item[o:o+16].hex()==own['raw16_hex'],'Independent inventory FP actor field differs')
    c=own['components']
    for role in ('actions','control','skeleton'):
        tag=c[role]['tag'];b=read(tag)
        need(tag in members and resource(b,24)==(int(c[role]['schema'],16),c[role]['body_offset']),'FP ownership/type differs')
    action=read(c['actions']['tag']);rp=resource(action,24)[1]
    need([u32(action,rp+o) for o in (0xA8,0xAC,0xB4)]==[int(c[k]['tag'],16) for k in ('bank','registry','selector')],'FP owner actions differ')
    read(c['registry']['tag'])
    bank=read(c['bank']['tag']);descs=typed(bank,0x58,48,0x80808BDE);handles=typed(bank,8,16,0x80808BDF)
    rows=decode(read(c['selector']['tag']),[{} for _ in descs],{})
    return own,bank,descs,handles,rows


def routes(read,old,join):
    own,bank,descs,handles,selectors=ownership(read,old)
    accessor=read('80C36AC1');need(struct.unpack_from('<II',accessor,664)==(0x8080364D,8),'364D:8 accessor changed')
    lookup=read('80C0C0E3');selection=read('80AA2145')
    db=sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    output=[]
    for inventory,(wh,mh,key,clip,action) in TARGETS.items():
        item,=[r for r in join['records'] if r['inventory_hash']==inventory]
        data=read(item['source_hash']);need(u32(data,136)==inventory,'Item identity differs')
        props=item['property_rows'];need({p['conditional_wrapper'] for p in props}=={wh},'Item wrappers differ')
        keys={0x811C9DC5}|{int(p['local_parameter_key'],16) for p in props}
        for p in props:
            o=p['source_offset'];need(data[o:o+40].hex()==p['raw40_hex'],'Item parameter bytes differ')
            q=p['selector_source_row_offset'];need(selection[q:q+28].hex()==p['selector_source_raw28_hex'],'Item selector source differs')
            l=p['lookup_source'];o=l['offset'];need(lookup[o:o+24].hex()==l['raw24_hex'],'Wrapper lookup differs')
            targets=db.execute('SELECT DISTINCT hash32,class FROM hash64 WHERE hash64=?',(l['hash64'],)).fetchall()
            need(targets==[(int(wh,16),0x80809AD8)],'Item selector does not resolve uniquely to owned wrapper')
        wrapper=read(wh);members=[];local_rows=[];other_367d=[];tables=[]
        for wo in typed(wrapper,8,12,0x80809ACD):
            tag=f'{u32(wrapper,wo):08X}';b=read(tag);ri,rd=resource(b,16),resource(b,24)
            members.append(dict(tag=tag,wrapper_member_offset=wo,resource16=list(ri),resource24=list(rd)))
            if rd[0] not in (0x808034BA,0x8080343F,0x80803420):continue
            rows=typed(b,rd[1]+0xA8,56,0x8080386B);tables.append(dict(tag=tag,definition_schema=f'{rd[0]:08X}',head=rd[1]+0xA8,count=len(rows)))
            for ordinal,o in enumerate(rows):
                cls,v=resource(b,o+48);local=u32(b,o+16)
                row=dict(component=tag,ordinal=ordinal,offset=o,raw56_hex=b[o:o+56].hex(),local_parameter_key=f'{local:08X}',
                         parameter_hash=f'{u32(b,o+20):08X}',runtime_field_index=u32(b,o+28),value_schema=f'{cls:08X}',value_offset=v,
                         value_raw32_hex=b[v:v+32].hex())
                if local in keys:local_rows.append(row)
                elif cls==0x8080367D:other_367d.append(row)
        need(not any(r['value_schema']=='8080367D' for r in local_rows),'Selected item/default local parameters override action keys')
        need(mh in {r['tag'] for r in members},'Main is not an owned wrapper member')
        main=read(mh);ri,rd=resource(main,16),resource(main,24)
        need((ri[0],rd[0])==(0x808034B1,0x808034B2),'Different main module')
        embedded=rd[1]+0x8F0;method=ri[1]+0xCA0+0x20
        need(struct.unpack_from('<II',main,embedded)==(int(mh,16),0x8080364D),'Inline exported action is not same main')
        need(struct.unpack_from('<4I',main,method)==(0x808034B1,12,int(mh,16),0x808034B1),'Export getter is not same main instance')
        exports=[]
        for ordinal,o in enumerate(typed(wrapper,0x50,40,0x80809AED)):
            if struct.unpack_from('<4I',wrapper,o+4)!=(0xCA0,0,0x8080364D,int(mh,16)):continue
            t=u32(wrapper,o+24)
            if u32(wrapper,o+32)!=0x80C36AC1:continue
            need(pointer(main,t)==embedded,'Wrapper export does not close to same inline action')
            exports.append(dict(ordinal=ordinal,offset=o,raw40_hex=wrapper[o:o+40].hex(),main_export_offset=t,
                main_export_raw24_hex=main[t:t+24].hex(),accessor='80C36AC1',protocol='2BBF ordinal25 -> 364D:8/660ED0 -> 34B1:12/666F30'))
        need(exports,'No exact main export')
        cls,d=resource(main,embedded+0x20);need(cls==0x8080365C,'Default is not typed365C')
        pair=struct.unpack_from('<II',main,d+0x30);need(pair==(int(key,16),0x811C9DC5),'Default pair differs')
        row,=[r for r in selectors if r['action_hash']==key]
        need(row['type']==1 and not row['links'] and not row['conditions'] and len(row['choices'])==1 and len(row['choices'][0])==1,'Default FP selector is not unique unconditional choice')
        choice=row['choices'][0][0];need(choice['weight']==1,'Default choice weight differs')
        bi=choice['bank_row'];o=descs[bi];handle=handles[u32(bank,o+40)]
        need(bank[o+24:o+40]==bank[handle:handle+16],'FP descriptor/handle mismatch')
        h64=f'{struct.unpack_from("<Q",bank,o+32)[0]:016X}'
        physical=db.execute('SELECT hash32,class,package,record_offset FROM hash64 WHERE hash64=?',(h64,)).fetchall()
        need({(p[0],p[1]) for p in physical}=={(int(clip,16),0x80808BE0)},'Default source physical reference differs')
        output.append(dict(inventory_hash=inventory,catalog_contexts=item['catalog_contexts'],item_hash=item['source_hash'],properties=props,
            binding_scope='exact_item_local_parameters_inherit_typed_export_default',wrapper=wh,wrapper_members=members,modifier_tables=tables,
            checked_local_parameter_keys=[f'{k:08X}' for k in sorted(keys)],selected_local_rows=local_rows,selected_local_367D_overrides=[],
            non_item_367D_branches=other_367d,main_hash=mh,embedded_definition_offset=embedded,main_method_offset=method,
            main_method_raw24_hex=main[method:method+24].hex(),exports=exports,default_offset=d,default_raw64_hex=main[d:d+64].hex(),
            source_default_key_pair=[f'{v:08X}' for v in pair],initialized_default_key_pair=[key,key],action_key=key,
            candidate=dict(clip=clip),source_view='inventory_owned_first_person',fp_selector=row,
            fp_bank=dict(tag=own['components']['bank']['tag'],row=bi,offset=o,name_hash=f'{u32(bank,o+16):08X}',hash64=h64,
                descriptor_raw48_hex=bank[o:o+48].hex(),handle_offset=handle,handle_raw16_hex=bank[handle:handle+16].hex()),
            physical_references=[dict(target=f'{p[0]:08X}',schema=f'{p[1]:08X}',package=p[2],record_offset=p[3]) for p in physical],
            MC_action_id_candidate=action,native_live_dispatch_verified=False,non_item_modifier_activation_verified=False,
            whole_composition_verified=False,runtime_profile_bound=False))
    return own,output


def initializer(out):
    native=CurrentNativeIndex();schemas=CurrentSchemaIndex(native);s=schemas.schema('8080365C')
    at=0x180A4D5+7+0x1274C1C;desc=struct.unpack_from('<Q',native.image,at)[0]
    need(f'0x{desc:x}' in {i['descriptor'] for i in s['native_identities']},'Initializer default dispatch is not365C')
    funcs={}
    for rva in (0x666C20,0x180A550,0x180A360,0x666F30,0x660ED0):
        p=out/'asm'/f'{rva:08X}.asm';native.dump(rva,p);funcs[f'{rva:08X}']=ref(p)
    a={k:_project_path(Path(v['path'])).read_text('utf8') for k,v in funcs.items()}
    for k,strings in {'00666C20':['lea r8, [rdi + 0x1020]','call 0x14180a550','lea rcx, [rdi + 0xca0]','lea rdx, [rdi + 0x1020]'],
         '0180A550':['add rcx, 0x8f0','call 0x14180a360'],
         '0180A360':['mov eax, dword ptr [rsp + rdx + 0x38]','mov dword ptr [r11], eax','mov eax, dword ptr [rsp + rdx + 0x3c]',
                       'mov dword ptr [r11 + 4], eax','cmp dword ptr [r11 + 4], 0x811c9dc5','mov eax, dword ptr [r11]'],
         '00666F30':['mov eax, dword ptr [rdi + 0x1024]','mov eax, dword ptr [rdi + 0x1020]']}.items():
        need(all(t in a[k] for t in strings),'Initializer/getter path differs: '+k)
    return dict(native_image=ref(native.path),functions=funcs,default_schema=s,dispatch_global_rva=f'{at:08X}',dispatch_descriptor=f'0x{desc:x}',
        descriptor_type_word=u32(native.image,desc-BASE),inline_action_definition_offset=0x8F0,source_default_offsets=[0x30,0x34],
        initialized_main_key_offsets=[0x1020,0x1024],coalesce_secondary_default_811C9DC5_to_primary=True,
        same_main_instance_getter_interface='808034B1:12',native_initializer_executed=False,native_live_selection_verified=False)


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);ap.add_argument('--finalize',action='store_true');a=ap.parse_args()
    out=a.out.resolve();oldpath=EV/'native_melee_fp_20261012/reference_index.json';old=json.loads(oldpath.read_bytes())
    jp=_project_path(ROOT/'build/current_ability_bind_followup/conditional_item_selector_join_run1/conditional_item_selector_join_probe.json');join=json.loads(jp.read_bytes());inputs={}
    if not a.finalize:
        out.mkdir(parents=True,exist_ok=True)
        need(not any(out.iterdir()),'Preparation output must be empty')
        files=subprocess.check_output(['rg','--files',str(EV),'build','-g','8???????.bin'],cwd=ROOT,text=True).splitlines();cache={}
        for f in files:
            p=_project_path(Path(f));p=p if p.is_absolute() else _project_path(ROOT/p)
            if p.relative_to(ROOT).parts[0]=='build' and not p.relative_to(ROOT).parts[1].startswith('current'):continue
            cache.setdefault(p.stem.upper(),p)
        def read(tag):
            p=cache[tag];inputs[tag]=ref(p);return p.read_bytes()
        own,rr=routes(read,old,join);tags=sorted(set(inputs)|{r['candidate']['clip'] for r in rr})
        (out/'tags.txt').write_text('\n'.join(tags)+'\n',encoding='ascii')
        save(out/'prepare.json',dict(ownership_reference=ref(oldpath),item_join=ref(jp),requested_tags=tags,routes=rr,tool=ref(__file__)))
        print(json.dumps(dict(tags=len(tags),routes=len(rr),clips=[r['candidate']['clip'] for r in rr])));return
    prepared=json.loads((out/'prepare.json').read_bytes());need(prepared['ownership_reference']==ref(oldpath) and prepared['item_join']==ref(jp),'Parent evidence changed')
    logs=list((out/'raw').glob('extraction_*.json'));need(len(logs)==1,'One fresh source receipt required')
    records={r['hash']:r for r in json.loads(logs[0].read_text('utf-8-sig'))};need(set(records)==set(prepared['requested_tags']),'Extraction extent differs')
    def read(tag):
        p=out/'raw'/(tag+'.bin');r=records[tag]
        need(r['status']=='extracted' and r['source_version']==old['source_version'] and ref(p)['sha256']==r['sha256'],'Fresh source differs: '+tag)
        inputs[tag]=dict(**ref(p),package=r['package'],schema=r['class']);return p.read_bytes()
    own,rr=routes(read,old,join)
    for r in rr:read(r['candidate']['clip'])
    init=initializer(out)
    save(out/'reference_index.json',dict(status='native_owned_fp_skill_extracted',source_version=old['source_version'],source_lock=ref(EV/'source_lock_extended.json'),
        ownership_reference=ref(oldpath),ownership=own,item_join=ref(jp),inputs=inputs,routes=rr,initializer_evidence=init,
        tool=ref(__file__),extraction_receipt=ref(logs[0]),native_live_dispatch_verified=False,runtime_profile_bound=False,game_verified=False,
        limitations=['Exact item property/selector/wrapper/export/default/local-parameter inheritance is static. It is not an observed native cast.',
         'Non-item local367D branches exist in these shared wrappers; their activation by other native systems is not asserted absent.',
         '3861 modifier constants4E192F3D/5352E3F6 are not animation hashes. Only initialized typed365C keys enter the FP selector.',
         'Basic MC action9 has no selected source item/request in this bounded chain and is not inferred from these clips.']))
    # Combo is the newly decoded clip. Chain reuses frozen A5A4 source conversion;
    # leave its runtime alias/publication decision to the parent batch publisher.
    combo=dict(json.loads((out/'reference_index.json').read_bytes()));combo['routes']=[r for r in rr if r['inventory_hash']==2716335211]
    save(out/'combo_decode_references.json',combo);save(out/'action_map.json',{'80A8A5A3':[25]})
    print(json.dumps(dict(extracted=len(records),routes=len(rr),new_decode='80A8A5A3',chain_shared='80A8A5A4',runtime_profile_bound=False)))


if __name__=='__main__':main()
