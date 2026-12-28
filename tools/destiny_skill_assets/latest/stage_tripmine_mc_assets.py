"""Stage selected Tripmine source bytes without rewriting accepted catalogs."""
import argparse,copy,hashlib,json,struct
from pathlib import Path
import prepare_tripmine_continuation as t
from stage_solar_grenade_light_inputs import parameters
from prepare_thermite_continuation import taglist

S=t.SOURCE;ROOT=t.base.ROOT/'src/main/resources/assets';DEST=ROOT/'destiny2mod'
NAMES=[('solar',12),('thermite',8),('fusion',2),('incendiary',1),('firebolt',3),('healing',4)]
C=[t.base.read(DEST/f'native_skills/{name}_full/source_run{run}/catalog.json')for name,run in NAMES]
ACCEPTED=('f79a0005feb60518ad3a3ac56e67589f42b42b47161acf7b14fc6b38baf62318','40f9574464c5be6942fbad850cd0834de31056c6484af921bbc1a280635b37ca','12c6df49f0ca45ee08570d97a2914adc95aae021a26255b0ef37f9d742994782','cda56898e5cdcf19ea88275b29e69e1cbab22de8ef4d0ed8aa34fb1b54a19776','6e0398a7b4cd673bf5cd1a81e53ec774bac48eb0daa42d9250469a183a3869d4','9daf9a309bd194cb6d97d092a28b8e97292507368bafe8147d479ddfc51a188a')
for(name,run),expected in zip(NAMES,ACCEPTED):
    if hashlib.sha256((DEST/f'native_skills/{name}_full/source_run{run}/catalog.json').read_bytes()).hexdigest()!=expected:raise ValueError('Preserve changed accepted baseline: '+name)
def pinned(row):
    b=t.base.raw(row['path'])
    if len(b)!=row['bytes']or hashlib.sha256(b).hexdigest()!=row['sha256']:raise ValueError('Source changed')
    return b
def encode(v):return json.dumps(v,indent=2,ensure_ascii=False,allow_nan=False)+'\n'
def main():
    p=argparse.ArgumentParser();p.add_argument('action',choices=('textures','stage'));p.add_argument('--verify-current',action='store_true');a=p.parse_args()
    if a.action=='textures':
        known={k for c in C for k in c['textures']}
        mats=sum((t.base.read(S/f'materials_run{r}/materials/materials.json')for r in(2,3,4)),[])
        tags={r['tag']for m in mats for s in m['stages'].values()for r in s['textures']}
        for e in t.base.read(S/'stage3/auxiliary_edges_v2.json'):
            if e['kind']==23:
                path=S/'selected_sources/raw'/(e['tag']+'.bin')
                if not path.exists():path=S/'explosion_auxiliary/raw'/(e['tag']+'.bin')
                if not path.exists():path=S/'trigger_auxiliary/raw'/(e['tag']+'.bin')
                b=path.read_bytes()
                tags.update(f'{t.base.u32(b,o):08X}'for o in (0x2c,0x30)if t.base.u32(b,o)!=0xffffffff)
        taglist(S/'stage3/new_texture_tags.txt',tags-known);print(sorted(tags-known));return
    prefix='native_skills/tripmine_full/source_run4/';out=DEST/prefix
    if out.exists()and not a.verify_current:raise FileExistsError('Preserve staged snapshot')
    files={}
    def store(name,b):
        if isinstance(b,str):b=b.encode('utf8')
        name=name.lower();files[name]=b
        return dict(resource='destiny2mod:'+prefix+name,bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
    known={(r['material'],r['stage'])for c in C for r in c['stages']};stages=[]
    conversion=t.base.read(S/'converted_materials_run2/stages.json')
    extra=t.base.read(S/'converted_materials_run3/stages.json')
    if extra['errors']or extra['converted']!=extra['stage_count']:raise ValueError('Incomplete destruction materials')
    conversion['rows']+=extra['rows']
    extra=t.base.read(S/'converted_materials_run4/stages.json')
    if extra['errors']or extra['converted']!=extra['stage_count']:raise ValueError('Incomplete selected component effect materials')
    conversion['rows']+=extra['rows']
    if conversion['errors']or conversion['converted']!=conversion['stage_count']:raise ValueError('Incomplete materials')
    for r in conversion['rows']:
        if (r['material'],r['stage'])in known:continue
        stages.append(dict(material=r['material'],stage=r['stage'],material_stage=r['material_stage'],TFX=r['TFX'],ABI=r['ABI'],original_metadata=r['original_metadata'],source_DXBC=r['source_DXBC'],body_sha256=r['translated_body']['sha256'],exact_material_bits_present=True,wrapper=store('shader/'+r['material']+'_'+r['stage']+'.glsl',pinned(r['wrapper']))))
    direct=t.base.read(S/'stage3/direct_particle_inputs.json');cpus={};particles=[]
    for tag in direct['programs']:
        if any(tag in c['CPU']for c in C):continue
        b=(S/'inputs/raw'/(tag+'.bin')).read_bytes();ast=(S/'stage3/cpu'/tag/'decoded.json').read_bytes()
        if json.loads(ast)['source_sha256']!=hashlib.sha256(b).hexdigest():raise ValueError('CPU source mismatch')
        cpus[tag]=dict(source=store('cpu/'+tag+'.bin',b),AST=store('cpu/'+tag+'.json',ast))
    for r in direct['particles']:
        if any(any(x['tag']==r['particle']for x in c['particles'])for c in C):continue
        particles.append(dict(tag=r['particle'],source=store('particle/'+r['particle']+'.bin',pinned(r['source'])),slots={str(x['offset']):x['tag']for x in r['direct_slots']}))
    params={};works=[];known_params={k for c in C for k in c['parameters']}
    for e in t.base.read(S/'stage3/auxiliary_edges_v2.json'):
        b=pinned(e['source']);at=e['offset'];path=S/'selected_sources/raw'/(e['tag']+'.bin');kind=e['kind']
        if not path.exists():path=S/'explosion_auxiliary/raw'/(e['tag']+'.bin')
        if not path.exists():path=S/'trigger_auxiliary/raw'/(e['tag']+'.bin')
        r=path.read_bytes();row=dict(e,original_work=b[at:at+(304 if kind==33 else 256 if kind==23 else 248)].hex(),original_resource=r.hex());tags=[]
        if kind==39:
            rt=t.base.resource(b,16)[1];workrow=t.base.array(b,rt+0xd0,48)[e['work']];runtime=workrow+32+struct.unpack_from('<q',b,workrow+32)[0]
            row.update(original_runtime=b[runtime:runtime+96].hex(),selected_resource_element_count=len(t.base.array(r,0x20,12)),main_parameters=f'{t.base.u32(r,0x18):08X}',elements=[dict(zip(('material','parameters','flags'),struct.unpack_from('<3I',r,o)))for o in t.base.array(r,0x20,12)])
            tags=[row['main_parameters']]+[f"{x['parameters']:08X}"for x in row['elements']]
        elif kind in(23,33):tags=[f'{t.base.u32(r,o):08X}'for o in((0xe8,0xec)if kind==33 else(0x40,0x44))]
        else:raise ValueError('New source auxiliary')
        works.append(row)
        for tag in tags:
            if tag not in known_params and tag not in params:
                folder=S/'auxiliary_inputs/raw'
                if not(folder/(tag+'.bin')).exists():folder=S/'explosion_inputs/raw'
                if not(folder/(tag+'.bin')).exists():folder=S/'trigger_inputs/raw'
                v=parameters(tag,folder);v['tag']=tag;params[tag]=store('parameter/'+tag+'.json',encode(v))
    mapping={}
    for name,run in NAMES:
        c=C[NAMES.index((name,run))]
        ref=c['parameters'].get(name+'_geometry')
        if ref:
            mapping.update(json.loads((ROOT/ref['resource'].replace(':','/',1)).read_text('utf8'))['particle_models'])
    for row in t.base.read(S/'explosion_models/particle_models/models.json')+t.base.read(S/'trigger_models/particle_models/models.json'):mapping[row['particle']]=row['model']
    selected={r['particle']:mapping[r['particle']]for r in direct['particles']if (S/'inputs/raw'/(r['program']+'.bin')).read_bytes()[0x154]==1}
    extra_models=t.base.read(S/'explosion_model_buffers/complete_model_buffers.json')
    if any(not any(model in c['models']for c in C)and model not in{x['model']for x in extra_models['models']}for model in selected.values()):raise ValueError('Selected original mesh not packaged')
    params.update(tripmine_geometry=store('parameter/geometry.json',encode(dict(particle_models=selected))),tripmine_auxiliary=store('parameter/auxiliary.json',encode(dict(item=t.ITEM,works=works))),tripmine_timeline=store('parameter/timeline.json',(S/'stage3/native_timeline_v2.json').read_bytes()),tripmine_emitters=store('parameter/emitters.json',(S/'stage3/native_emitters.json').read_bytes()))
    # Retain the original override definition and its exact lists, not five guessed passes.
    b=(S/'selected_sources/raw/80C37232.bin').read_bytes()
    override=dict(resource='80C37232',mask8=t.base.u32(b,8),maskC=t.base.u32(b,12),additional=list(struct.unpack_from('<24h',b,0x10)),replacement=list(struct.unpack_from('<24h',b,0x40)),materials=[f'{t.base.u32(b,o):08X}'for o in t.base.array(b,0x70,4)],parameters=f'{t.base.u32(b,0x80):08X}',priority=struct.unpack_from('<f',b,0x84)[0],original=store('parameter/80c37232.bin',b))
    params['tripmine_model_override']=store('parameter/model_override.json',encode(override))
    from source_object_channels import component
    from source_named_fields import decode_interface_accessor
    from divinity_current_native_index import CurrentNativeIndex,BASE
    native=CurrentNativeIndex();readers=[]
    for at,expected in((0xBDE0F7,'mov r9d, dword ptr [r14 + 0x1b8]'),(0xBDE106,'mov rdx, qword ptr [r14 + 0x1c0]'),(0x1812EF5,'mov eax, dword ptr [rdx + 0x148]'),(0x1812F21,'mov rax, qword ptr [rdx + 0x150]'),(0x1812F31,'call 0x140635870')):
        ins=next(native.md.disasm(native.image[at:at+15],BASE+at,count=1));actual=ins.mnemonic+' '+ins.op_str
        if actual!=expected:raise ValueError('Selected source reader changed: '+hex(at))
        readers.append(dict(rva=f'{at:08X}',instruction=actual,bytes=ins.bytes.hex()))
    graph=(t.FLIGHT/'80C38F6D.bin').read_bytes();constant=component(graph,'80C38F6D')['channels']['1AA7B881']
    if constant['index']!=14 or constant['inputs']or constant['expression']!={'op':'constant','value':[1.,1.,1.,1.]}:raise ValueError('Actual graph constant changed')
    controller=(t.FLIGHT/'80C2E130.bin').read_bytes();body=t.base.resource(controller,24)[1]
    creator=(t.FLIGHT/'80C38F6B.bin').read_bytes();creator_body=t.base.resource(creator,24)[1]
    # BF0630/BF1510 read this as caller age-basis selection. The old
    # automatic-remove label had no matching reader and is invalid.
    if creator[creator_body+0x158]!=0:raise ValueError('Selected query age-basis flag changed')
    source_refs={}
    for tag,raw in [('80C2E130',controller),('80C38F6B',creator),('80C38F6D',graph)]:source_refs[tag]=store('source/'+tag+'.bin',raw)
    for tag,selector in [('80C3A88A',13),('80C3A88B',14)]:
        raw=(S/'property_accessors/raw'/(tag+'.bin')).read_bytes()
        if[(r['owner_schema'],r['selector'])for r in decode_interface_accessor(raw)['entries']]!=[('80802DCC',selector)]:raise ValueError('Selected getter changed')
        source_refs[tag]=store('source/'+tag+'.bin',raw)
    source_refs['80C3C429']=store('source/80c3c429.bin',(S/'attached_child_wrapper/raw/80C3C429.bin').read_bytes())
    params['tripmine_source_contract']=store('parameter/source_contract.json',encode(dict(item=t.ITEM,sources=source_refs,native_image_sha256=native.sha256,readers=readers,
        selected_MC_edges=dict(cast='C2E12D/C38F64+C38F69',projectile='C2E136/C38F6C',contact_controller='C2E130+240/C2E139/C38F73',armed='MC server12tick arming event invokes the source2D4B method4 creation C38F6B+148/C3C429/C44B8B',detonation='MC damage trigger invokes C2E130+1B8/C3C3FA/C44B68'),
        original_event_callers_restored=False,original_314_318_writers_restored=False,original_host4_writer_restored=False,
        MC_inputs=dict(t.current_metric_inputs(),source_carrier_axis='+X into support; authored kind10/11 routes turn the cone outward; rigid model reads carrier not particle route0',arming_ticks=12,damage_radius_blocks=4,host4='Only C44B7B UV wander uses the live MC animation clock',C417_3178='Coherent MC arming remaining/12 and remaining>0; original native business meaning unresolved'),
        original_constant=dict(graph='80C38F6D',key='1AA7B881',index=14,expression=constant['expression']),visual_acceptance_passed=False)))
    textures={}
    for r in t.base.read(S/'texture_upload4/report.json')['rows']:
        row=dict(r);row['upload_payload']=store('texture/'+r['tag']+'.bin',pinned(r['upload_payload']));textures[r['tag']]=row
    models={};buffers={};export=t.base.read(S/'model_buffers/complete_model_buffers.json')
    export['models']+=extra_models['models'];export['buffers']+=extra_models['buffers']
    for r in export['models']:
        row=copy.deepcopy(r);b=Path(r['original_model']).read_bytes()
        if hashlib.sha256(b).hexdigest()!=r['model_sha256']:raise ValueError('Source model changed')
        row.update(source_model_scale=list(struct.unpack_from('<4f',b,80)),source_model_translation=list(struct.unpack_from('<4f',b,96)),source_UV_transform=list(struct.unpack_from('<4f',b,112)))
        models[r['model']]=store('model/'+r['model']+'.json',encode(row))
    for r in export['buffers']:
        header=Path(r['header']).read_bytes();payload=Path(r['payload']).read_bytes()
        if hashlib.sha256(payload).hexdigest()!=r['payload_sha256']or hashlib.sha256(header).hexdigest()!=r['header_sha256']:raise ValueError('Model bytes differ')
        buffers[r['tag']]=dict(stride=r['stride']or 0,header=store('model_buffer/'+r['tag']+'_header.bin',header),payload=store('model_buffer/'+r['tag']+'_payload.bin',payload))
    cat=dict(item=t.ITEM,format=1,stages=stages,CPU=cpus,particles=particles,parameters=params,textures=textures,models=models,model_buffers=buffers,skeletons={},scene={},source_only=True,runtime_admitted=False,whole_skill_test_allowed=False,scope='Selected cast, projectile, exact 2AA1 contact controller and rigid model; original parent channel producers remain unresolved')
    for (name,run),c in zip(NAMES,C):
        cat[('base'if name=='solar'else name)+'_catalog_sha256']=hashlib.sha256((DEST/f'native_skills/{name}_full/source_run{run}/catalog.json').read_bytes()).hexdigest()
    raw=encode(cat);store('catalog.json',raw)
    if a.verify_current:
        actual={p.relative_to(out).as_posix()for p in out.rglob('*')if p.is_file()}
        if actual!=set(files):raise ValueError('Current owned file set differs')
        for name,b in files.items():
            if(out/name).read_bytes()!=b:raise ValueError('Current owned bytes differ: '+name)
        print(dict(verified_current=True,files=len(files),sha256=hashlib.sha256(raw.encode()).hexdigest()));return
    for name,b in files.items():
        path=out/name;path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(b)
    print(dict(files=len(files),stages=len(stages),CPU=len(cpus),particles=len(particles),sha256=hashlib.sha256(raw.encode()).hexdigest()))
if __name__=='__main__':main()
