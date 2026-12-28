"""Resolve Thruster's actual default3413 program through its original2C request.

Default selection is admitted because current4E5420/4E57E0 explicitly select
811C9DC5 programs. It is not guessed from a matching clip key or graph order.
Fresh extract tags.txt using read_tags.ps1, then run --finalize.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,json,sqlite3,struct,subprocess
from pathlib import Path
from collect_named_melee_actions import ROOT,EV,ref,save
from trace_player import resource,u32
from trace_action_graph import typed
from decode_action_selectors import decode,decode_registry,select,fnv
from divinity_current_native_index import CurrentNativeIndex,BASE
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields


def need(v,m):
    if not v:raise ValueError(m)


def collect(read):
    jp=_project_path(ROOT/'build/current_ability_bind_followup/conditional_item_selector_join_run1/conditional_item_selector_join_probe.json')
    item,=[r for r in json.loads(jp.read_bytes())['records'] if r['inventory_hash']==489583098]
    prop,=item['property_rows'];need((item['source_hash'],prop['conditional_wrapper'],prop['local_parameter_key'])==('80DE122C','80C2E369','811C9DC5'),'Thruster item contract changed')
    data=read(item['source_hash']);need(u32(data,136)==item['inventory_hash'] and data[prop['source_offset']:prop['source_offset']+40].hex()==prop['raw40_hex'],'Item differs')
    wrapper=read('80C2E369');member_rows=typed(wrapper,8,12,0x80809ACD)
    need(u32(wrapper,member_rows[0])==0x80C396F0,'Thruster main owner differs')
    b=read('80C396F0');ri=resource(b,16);rd=resource(b,24)
    need(ri==(0x8080340E,192) and rd==(0x8080360B,4696),'Thruster main types differ')
    # This exact declared341C data vector has one3413 source program.
    programs=typed(b,rd[1]+0x688+16,248,0x80803413)
    need(programs==[8016] and u32(b,programs[0]+16)==0x811C9DC5,'Default program not unique')
    program=programs[0]
    native=CurrentNativeIndex();schemas=CurrentSchemaIndex(native)
    need(schemas.schema('80803413')['declared_value_size']==248,'Program stride differs')
    sites={0x4E542E:'lea r8, [rbx + 0xa40]',0x4E543D:'call 0x1404e57e0',
        0x4E582F:'cmp dword ptr [rcx], 0x811c9dc5',0x4E583E:'or dword ptr [rsp + rax*4 + 0x30], edx',
        0x4E5621:'mov eax, dword ptr [rdi + 0xa44]',0x4E562F:'or eax, dword ptr [rdi + 0xa40]',
        0x4E5750:'call 0x1404ee630',0x17C8FAF:'mov eax, dword ptr [rdi + 0x34]',
        0x17C8FB4:'mov eax, dword ptr [rdi + 0x38]',0x17C8FB9:'mov eax, dword ptr [rdi + 0x40]',
        0x17C8FBE:'mov eax, dword ptr [rdi + 0x3c]',0x17C8FCE:'call 0x1400b3420'}
    instructions=[]
    for at,want in sites.items():
        ins=next(native.md.disasm(native.image[at:at+16],BASE+at));actual=ins.mnemonic+' '+ins.op_str
        need(actual==want,f'Current request instruction differs {at:X}: {actual}')
        instructions.append(dict(rva=f'{at:08X}',instruction=actual,raw_hex=bytes(ins.bytes).hex()))
    bank=read('80C2FF98');descriptors=typed(bank,88,48,0x80808BDE);handles=typed(bank,8,16,0x80808BDF)
    actions={r['action_hash']:r for r in decode(read('80C2FF9C'),[{} for _ in descriptors],{})};registry=decode_registry(read('80C2FF9B'),{})
    actor=read('80C304B0');component=read('80C2FFB0');origin=resource(component,24)[1]
    need(0x80C2FFB0 in {u32(actor,o) for o in typed(actor,8,12,0x80809ACD)} and [u32(component,origin+o) for o in (0xA8,0xAC,0xB4)]==[0x80C2FF98,0x80C2FF9B,0x80C2FF9C],'Body action ownership changed')
    db=sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True);routes=[]
    for delta,state in ((0xC8,4),(0xCC,3),(0xD0,1),(0xD4,2)):
        key=f'{u32(b,program+delta):08X}';action=actions[key]
        inputs={0:fnv(''),1:fnv('stand'),3:fnv('rifle'),10:fnv('combat'),11:fnv('air'),20:fnv('titan'),21:fnv('male')}
        choice=select(action,inputs,registry);need(len(choice.get('choices',[]))==1,'Thruster context not unique')
        index=choice['choices'][0]['bank_row'];d=descriptors[index];h=handles[u32(bank,d+40)]
        need(bank[d+24:d+40]==bank[h:h+16],'Bank handle differs')
        h64=f'{struct.unpack_from("<Q",bank,d+32)[0]:016X}'
        physical=db.execute('SELECT hash32,class,package,record_offset FROM hash64 WHERE hash64=?',(h64,)).fetchall()
        need(len({(r[0],r[1]) for r in physical})==1 and physical[0][1]==0x80808BE0,'Physical clip differs')
        clip=f'{physical[0][0]:08X}'
        routes.append(dict(inventory_hash=item['inventory_hash'],catalog_contexts=item['catalog_contexts'],item_hash=item['source_hash'],property=prop,
            wrapper='80C2E369',wrapper_member_offset=member_rows[0],main_hash='80C396F0',main_types=[f'{ri[0]:08X}',f'{rd[0]:08X}'],
            program_schema='80803413',program_offset=program,program_raw248_hex=b[program:program+248].hex(),source_program_key='811C9DC5',
            binding_scope='exact_item_owned_default3413_program_original2C_request',default_program_selection_instruction_evidence=instructions,
            default_program_selection_verified=True,action_key=key,source_key_offset=program+delta,source_key_raw4_hex=b[program+delta:program+delta+4].hex(),
            source_direction_state=state,source_cardinal_direction=None,selector=action,static_context=['stand','rifle','titan','male'],selection=choice,
            bank_index=index,bank_offset=d,bank_raw48_hex=bank[d:d+48].hex(),handle_raw16_hex=bank[h:h+16].hex(),hash64=h64,clip_hash=clip,
            physical_references=[dict(package=r[2],offset=r[3]) for r in physical],runtime_slug='thruster_'+key.lower(),source_phase=None,native_activation_verified=False))
    return dict(source_version='245048.26.10.05.2202.v500_live.main',item_join=ref(jp),native_image=ref(native.path),
        program_schema=schemas.schema('80803413'),program_declared_fields=declared_fields(schemas,schemas.schema('80803413')),routes=routes,
        limitations=['Exact default program selection and original directional2C request only; live activation and animation condition scheduler unobserved.',
            'Anatomical directions will be classified from source pose/root trajectory after conversion, not inferred from state enumeration.',
            'No native damage/energy/event semantics or full FP ownership inferred.'])


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);ap.add_argument('--finalize',action='store_true')
    a=ap.parse_args();out=a.out.resolve();inputs={}
    if not a.finalize:
        out.mkdir(parents=True,exist_ok=False);cache={}
        for v in subprocess.check_output(['rg','--files','art/abilities/d2_skills_245048_20261010','build','-g','8???????.bin'],cwd=ROOT,text=True).splitlines():
            p=_project_path(Path(v))
            if p.parts[0]!='build' or p.parts[1].startswith('current'):cache.setdefault(p.stem.upper(),_project_path(ROOT/p))
        def read(h):
            p=cache[h];inputs[h]=ref(p);return p.read_bytes()
        doc=collect(read);tags=sorted(set(inputs)|{r['clip_hash'] for r in doc['routes']})
        (out/'tags.txt').write_text('\n'.join(tags)+'\n',encoding='ascii');save(out/'prepare.json',dict(tool=ref(__file__),inputs=inputs,requested_tags=tags,**doc))
    else:
        prep=json.loads((out/'prepare.json').read_bytes());logs=list((out/'raw').glob('extraction_*.json'));need(len(logs)==1,'One fresh extraction required')
        records={r['hash']:r for r in json.loads(logs[0].read_text('utf-8-sig'))};need(set(records)==set(prep['requested_tags']),'Extraction extent differs')
        def read(h):
            p=out/'raw'/(h+'.bin');row=records[h];v=ref(p)
            need(row['status']=='extracted' and row['source_version']==prep['source_version'] and row['sha256']==v['sha256'],'Fresh extraction differs')
            if h in prep['inputs']:need(row['sha256']==prep['inputs'][h]['sha256'],'Source changed')
            inputs[h]=dict(**v,package=row['package'],schema=row['class']);return p.read_bytes()
        doc=collect(read)
        for r in doc['routes']:read(r['clip_hash']);r['clip_source']=ref(out/'raw'/(r['clip_hash']+'.bin'))
        save(out/'action_routes.json',dict(tool=ref(__file__),source_lock=ref(EV/'source_lock_extended.json'),inputs=inputs,extraction_receipt=ref(logs[0]),**doc))
        save(out/'conversion_routes.json',dict(source_version=doc['source_version'],routes=doc['routes']))
        save(out/'conversion_specs.json',{'489583098':dict(slug='thruster',scope='auto',group_policy='original_shared_prefix')})
    print(json.dumps(dict(routes=len(doc['routes']),clips=[r['clip_hash'] for r in doc['routes']],out=str(out))))


if __name__=='__main__':main()
