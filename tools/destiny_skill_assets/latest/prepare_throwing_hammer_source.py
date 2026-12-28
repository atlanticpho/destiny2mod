"""Follow Throwing Hammer's exact item, entity and selected Work16 successors.

No other skill's pixels or damage events are substituted. Source extraction,
static translation, runtime admission and visual acceptance remain distinct.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,copy,hashlib,json,re,sqlite3,struct
from pathlib import Path
import prepare_solar_grenade_field_owner as base
from prepare_thermite_continuation import timeline,emitters
from stage_solar_grenade_light_inputs import parameters
from source_object_channels import component

ROOT=base.ROOT
SOURCE=_project_path(Path('E:/A2/throwing_hammer_source_20261017_run1'))
OWNED=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/remaining_actions_mesh_20261012/mesh/locked_prop_raw_run1')
CAST=_project_path(Path('E:/A2/solar_element_owners_20261013_run1/raw'))
ITEM=852252789
PHASES=[('CAST','80C30E52',CAST,CAST),('PROJECTILE','80C38BC4',OWNED,OWNED),
        ('CONTACT','80C38BEB',SOURCE/'direct/raw',SOURCE/'inputs/raw'),
        ('CHILD_D90251','80D90251',SOURCE/'children/raw',SOURCE/'child_components/raw'),
        ('CHILD_C38BE6','80C38BE6',SOURCE/'children/raw',SOURCE/'child_components/raw'),
        ('CAST_CHILD','80D9048F',SOURCE/'cast_child/raw',SOURCE/'child_inputs/raw')]

def save(p,value):
    b=(json.dumps(value,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode('utf8')
    p.parent.mkdir(parents=True,exist_ok=True)
    if p.exists() and p.read_bytes()!=b:raise FileExistsError('Preserve differing source output: '+str(p))
    p.write_bytes(b)

def taglist(p,values):
    b=('\n'.join(sorted(set(values)))+'\n').encode('ascii')
    if p.exists() and p.read_bytes()!=b:raise FileExistsError(p)
    p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(b)

def locate(tag):
    for d in [SOURCE/'direct/raw',SOURCE/'inputs/raw',SOURCE/'child_particles/raw',SOURCE/'child_inputs/raw',SOURCE/'auxiliary/raw',SOURCE/'children/raw',SOURCE/'aux_inputs/raw',SOURCE/'cast_particles/raw',SOURCE/'cast_inputs/raw',OWNED]:
        p=d/(tag+'.bin')
        if p.exists():return p
    raise FileNotFoundError('Exact requested source unavailable: '+tag)

def plan():
    out=SOURCE/'stage2';phases=[];particles=set();aux=[];children=[]
    db=sqlite3.connect((base.SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    for phase,wrapper,wr,co in PHASES:
        p=wr/(wrapper+'.bin');b=p.read_bytes();sequences=[]
        for a in base.array(b,8,12):
            tag=f'{base.u32(b,a):08X}';cp=co/(tag+'.bin');raw=cp.read_bytes()
            if base.resource(raw,24)[0]!=0x80808179:continue
            nodes=base.sequence_nodes(raw)
            for n in nodes:
                if n['group']!='work':continue
                at=n['offset'];kind=raw[at+28]
                n.update(kind=kind,flags=f'{base.u32(raw,at+8):08X}',configured_delay_range=list(struct.unpack_from('<2f',raw,at+12)),configured_duration_range=list(struct.unpack_from('<2f',raw,at+20)))
                particles.update(n.get('particles',[]))
                if kind in (23,33,39):aux.append(dict(sequence=tag,work=n['index'],kind=kind,offset=at,tag=f'{base.u32(raw,at+(0x28 if kind==23 else 0x24)):08X}',source=base.ref(cp)))
                if kind==16:
                    direct,flags,h=struct.unpack_from('<IIQ',raw,at+0x70)
                    matches=[(direct,0x80809ad8)]if flags&1 and direct!=0xffffffff else sorted(set(db.execute('select hash32,class from hash64 where hash64=?',(f'{h:016X}',))))
                    if len(matches)!=1 or matches[0][1]!=0x80809ad8:raise ValueError(('Unclosed exact Work16',tag,n['index'],matches))
                    child=dict(sequence=tag,work=n['index'],wrapper=f'{matches[0][0]:08X}',creation_kind=raw[at+0x67],raw272=raw[at:at+272].hex())
                    children.append(child);n['declared_child']=child
            sequences.append(dict(sequence=tag,source=base.ref(cp),nodes=nodes))
        phases.append(dict(mc_phase=phase,wrapper=wrapper,source=base.ref(p),sequences=sequences))
    b=(OWNED/'80C38B8F.bin').read_bytes();_,d=base.resource(b,24)
    assert base.u32(b,d+0x1d0)==0x80c38b8d
    _,f,h=struct.unpack_from('<IIQ',b,d+0x240)
    assert f==0 and sorted(set(db.execute('select hash32,class from hash64 where hash64=?',(f'{h:016X}',))))==[(0x80c38beb,0x80809ad8)]
    value=dict(item=ITEM,format=1,phases=phases,declared_particles=sorted(particles),actual_children=children,
        main_entity='80C38BC4',projectile_controller='80C38B8F',direct_damage_component='80C38B8D',contact_wrapper='80C38BEB',
        native_source_runtime_ported=False,visual_acceptance_passed=False)
    save(out/'throwing_hammer_source.json',value);save(out/'auxiliary_edges.json',aux)
    taglist(out/'particle_tags.txt',particles)
    timeline(out,'throwing_hammer_source.json',ITEM);emitters(out,'throwing_hammer_source.json',ITEM)
    print(dict(sequences=sum(len(p['sequences'])for p in phases),particles=len(particles),auxiliary=len(aux),children=children))

def derive():
    rows=[];tags=set();mats=set()
    for tag in (SOURCE/'stage2/particle_tags.txt').read_text('ascii').splitlines():
        p=locate(tag);b=p.read_bytes();assert len(b)==72
        slots=[dict(offset=a,tag=f'{base.u32(b,a):08X}')for a in (0,8,12,20,24)]
        tags.update(r['tag']for r in slots if r['tag']!='FFFFFFFF');mats.update(r['tag']for r in slots[1:]if r['tag']!='FFFFFFFF')
        rows.append(dict(particle=tag,source=base.ref(p),program=slots[0]['tag'],raster_material=slots[-1]['tag'],direct_slots=slots))
    save(SOURCE/'stage2/direct_particle_inputs.json',dict(item=ITEM,particles=rows,programs=sorted({r['program']for r in rows})))
    taglist(SOURCE/'stage2/input_tags.txt',tags);taglist(SOURCE/'stage2/material_tags.txt',mats)
    print(dict(particles=len(rows),programs=len({r['program']for r in rows}),materials=len(mats)))

def decode():
    for tag in base.read(SOURCE/'stage2/direct_particle_inputs.json')['programs']:
        d=base.decoder.decode(locate(tag).read_bytes());save(SOURCE/'cpu_run2'/(tag+'.json'),d)
    print('Decoded exact selected particle CPU sources')

def damage():
    from audit_solar_a752_feedback_curves import typed,JAVA_PREFIX,JAVA_SUFFIX
    from close_solar_work29_curves import ast,emit
    p=SOURCE/'child_components/raw/80C34299.bin';b=p.read_bytes();at=8128
    assert b[at+28]==29
    shape=base.resource(b,at+0x28);assert shape==(0x80809138,0x24e8)
    assert b[shape[1]:shape[1]+16].hex()=='020000000000a0401000000000000000'
    codes=typed(b,at+0x98,1,0x80800009);constants=typed(b,at+0xa8,16,0x80800090)
    code=bytes(b[x]for x in codes);bits=[list(struct.unpack_from('<4I',b,x))for x in constants]
    tree,ins=ast(code,bits)
    expected=[0x80c38bce,1]
    assert list(struct.unpack_from('<2I',b,10520+8))==expected
    prefix=JAVA_PREFIX.replace('NativeSolarFeedbackCurves','NativeThrowingHammerDamageCurves').replace("A752's 33 feedback curves","Throwing Hammer C34299 Work7 distance curve").replace('audit_solar_a752_feedback_curves.py','prepare_throwing_hammer_source.py')
    prefix=prefix.replace('sample(int resourceTag, int offset, float time, float seed)','sample(String key, float time, float seed)')
    prefix=re.sub(r'        String key = .*?;\n','',prefix)
    java=prefix+'            case "terminal" -> '+emit(tree)+';\n'+JAVA_SUFFIX
    target=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeThrowingHammerDamageCurves.java');target.write_text(java,'utf8')
    save(SOURCE/'stage2/damage_run2.json',dict(item=ITEM,source=base.ref(p),sequence='80C34299',work=7,offset=at,source_shape=dict(kind=2,radius=5,flags=16,original=b[shape[1]:shape[1]+16].hex()),component='80C38BCE',falloff_code=code.hex(),constant_bits=bits,ast=tree,instructions=ins,java=base.ref(target),direct_component='80C38B8D',mc=dict(source_units_per_block='NativeSkillMetric.SOURCE_UNITS_PER_BLOCK',metric_policy='current_runtime_contract_overrides_historical_fixed_MC2_records',maximum_health=7,recipient='hostile living actors plus actual barricade slabs; original actor-kind correspondence unknown',line_of_sight='MC colliders and other actual barricade clips')))
    print(dict(damage_component='80C38BCE',curve=code.hex()))

def policy():
    from divinity_current_native_index import CurrentNativeIndex,BASE
    from hud_transition import decode_scalar_curve
    n=CurrentNativeIndex()
    expected_tables={0xe26cb0+5*4:0xe26948,0xe26e60+3*4:0xe26e47,0xe28374+2*4:0xe27787}
    for at,value in expected_tables.items():assert struct.unpack_from('<I',n.image,at)[0]==value,(hex(at),hex(value))
    assert n.image[0xe28394+2]==2
    assert struct.unpack_from('<Q',n.image,0x2241c08+0x68)[0]==BASE+0x3f3760
    leaf=list(n.md.disasm(n.image[0x141aff0:0x141b003],BASE+0x141aff0))
    assert [i.mnemonic for i in leaf]==['mov','mov','mov','jmp']
    assert leaf[1].address+leaf[1].size+leaf[1].disp==BASE+0x30ef190
    assert leaf[-1].op_str=='qword ptr [rax + 0x68]'
    native=dict(image=str(n.path),tables=[dict(offset=f'{a:X}',value=f'{v:X}',raw=n.image[a:a+4].hex())for a,v in expected_tables.items()],query_secondary_byte=dict(offset='E28396',value=2),scene_virtual_leaf=[dict(address=f'{i.address-BASE:X}',bytes=i.bytes.hex(),instruction=i.mnemonic+' '+i.op_str)for i in leaf],scene_vtable_slot=dict(offset='2241C70',target='3F3760'),closed_reader='E27787 ->141AFF0 ->30EF190 vtable+68 ->3F3760 ->59F090(0) ->193C3B0 active view record; mode1 shift global302F8F0 is not supplied')
    graph=component(locate('80C34288').read_bytes(),'80C34288')['channels']['790D7C72']
    at=graph['offset'];raw=locate('80C34288').read_bytes()
    # Component decoder supplies the actual selected graph AST; constants
    # retain exact source bits rather than JSON decimal round trips.
    from audit_solar_a752_feedback_curves import typed
    constants=typed(raw,at+24,16,0x80800090)
    bits=[[f'{x:08X}'for x in struct.unpack_from('<4I',raw,a)]for a in constants]
    assert len(bits)==5
    socket=locate('80C38BC1');b=socket.read_bytes();_,de=base.resource(b,24);embedded=de+0x68
    assert struct.unpack_from('<iiB',b,embedded+0x30)==(1,-1,0)
    rows=base.array(b,embedded+0x50,48);assert rows==[768] and struct.unpack_from('<3I',b,800)==(0,0,0xf15fd254)
    wrapper=(OWNED/'80C38BC4.bin').read_bytes();binding=wrapper[0xa70:0xa70+56]
    assert struct.unpack_from('<IIQ',binding)==(0x80c38bc1,0x80809a9d,0x220)
    assert struct.unpack_from('<IIQ',binding,24)==(0x80c3a559,0x80809aa9,0xe8)
    save(SOURCE/'stage2/socket.json',dict(source=base.ref(socket),source_offset=768,local_bits=[f'{x:08X}'for x in struct.unpack_from('<8I',b,768)],raw48=b[768:816].hex(),name='F15FD254',pose_selector=0,requirement=[1,-1,0],binding56=binding.hex(),provider='C3A559 actual entity pose interfaceE8; source pose0, not a bone',cast_player_socket=dict(component='80C3ACBF',name='BB30B1A8',pose_selector=22,MC_bridge='existing actual RIGHT_HAND rendered action cache; source joint correspondence is a scene adapter')))
    work=(OWNED/'80C34281.bin').read_bytes();w=7848
    assert base.u32(work,w+0x90)==0 and base.u32(work,w+0xd8)==0
    strength=decode_scalar_curve(work,w+0x50,'latest',input_names=['age','bound'])
    assert strength['expression']==dict(op='constant',value=[1.,1.,1.,1.])
    cpu=[]
    for tag in base.read(SOURCE/'stage2/direct_particle_inputs.json')['programs']:
        j=base.read(SOURCE/'cpu_run2'/(tag+'.json'));keys=set()
        def walk(v):
            if isinstance(v,dict):
                if v.get('op')=='channel':keys.add(v['key'])
                for x in v.values():walk(x)
            elif isinstance(v,list):
                for x in v:walk(x)
        walk(j);cpu.append(dict(program=tag,channel_consumers=sorted(keys),geometry=j['geometry_mode']))
    value=dict(item=ITEM,native_route5=native,graph_source=base.ref(locate('80C34288')),graph_intensity=dict(bytecode=graph['bytecode'],constant_bits=bits,actual_input='D2163A00',output='790D7C72'),particle_consumers=cpu,source_timing=dict(contact_gate='2DCC21 actual contact accumulator >=.9999; explicit MC physical contact ordinal',marker_seconds=1.,terminal_child_seconds=9.5,own_terminal_damage_seconds=10.,main_Work38_seconds=10.,groups_are_parallel=True),work5=dict(sequence='80C34281',work=5,offset=w,strength=strength,fade_in_time_bits='00000000',fade_out_time_bits='00000000'),MC_typed_policies=dict(D2163A00=dict(mode='UNMODIFIED',value=0,unknown='native875C live writer remains unresolved',effect='790D source curve drives CPU6A bank5row2,CPU7C size1..5 and main light60..40'),B785655A=dict(mode='ACTUAL_ENTITY_CONTACT_ORDINAL',unknown='Native1814CF0 actor classifier does not have an identical MC actor kind',effect='C34281 group6 gate; only MC entity contact increments this adapter'),**{'6A1C27EE':dict(mode='REMAIN_WHILE_AVAILABLE',value=0,unknown='original inherited parent producer unresolved',effect='D91881 gate; actual pickup cancels child instead of inventing a parent producer'),'414428AF':dict(mode='MC_MARKER_ALPHA',value=1,unknown='native inherited producer unresolved',effect='original flare source size curve'),'43A361CE':dict(mode='NORMALIZED_BURST_AGE',unknown='native parent producer unresolved',effect='CPU45 original camera-relative offset transform'),'4474A41E':dict(mode='REST_AGE_NORMALIZED',unknown='native parent5F6317D5/key3911F2EA producer unresolved',effect='original rigid emissive curve; flight0 then MC actual rest age/10s')}),native_runtime_reimplemented=False,visual_acceptance_passed=False)
    save(SOURCE/'stage2/policy.json',value);print(dict(socket='F15FD254',native_scene_reader='3F3760',typed_MC_inputs=len(value['MC_typed_policies'])))

def routes():
    source=base.read(SOURCE/'stage2/throwing_hammer_source.json');defs=[]
    for p in source['phases']:
        for row in p['sequences']:
            path=_project_path(Path(row['source']['path']));b=path.read_bytes();_,rt=base.resource(b,16);_,de=base.resource(b,24);cache=rt+0x260
            ps=base.array(b,cache+0x30,32);flags=base.array(b,cache+0x40,2);external=base.array(b,cache+0x20,32)
            assert len(ps)==len(flags)
            groups=[];rr=[]
            for at in base.array(b,de+0x230,6):
                first,count,start,n,mask=struct.unpack_from('<4BH',b,at);assert first+count<=len(ps)
                groups.append(f'new NativeSolarRoutes.Group({at},{first},{count},{start},{n},{mask})')
            for at in base.array(b,de+0x240,16):
                kind,start,count,unused,mask=struct.unpack_from('<4BH',b,at);name=base.u32(b,at+8);selector=b[at+12]
                assert kind in (0,1,2,3,4,5,9,10,11,12,13) and selector==255 and start+count<=len(ps)
                rr.append(f'new NativeSolarRoutes.Route({at},{kind},{start},{count},{mask},0x{name:08X},{selector})')
            def pose(at):return 'pose('+','.join(f'0x{x:08X}'for x in struct.unpack_from('<8I',b,at))+')'
            vals=[','.join(groups),','.join(rr),','.join(map(pose,ps)),','.join(str(struct.unpack_from('<H',b,a)[0])for a in flags),','.join(map(pose,external))]
            defs.append(f'new NativeSolarRoutes.Definition(0x{row["sequence"]},'+','.join('List.of('+v+')'for v in vals)+')')
    text='''package com.atlanticpho.destiny2mod.client.render;
import java.util.List;
/** Exact original route/cache records, generated by prepare_throwing_hammer_source.py. */
final class NativeThrowingHammerRouteSources {
    private static NativeSolarWork33.Pose pose(int... b){float[] q=new float[4],p=new float[4];for(int i=0;i<4;i++){q[i]=Float.intBitsToFloat(b[i]);p[i]=Float.intBitsToFloat(b[i+4]);}return new NativeSolarWork33.Pose(q,p);}
    static final List<NativeSolarRoutes.Definition> ALL=List.of(%s);
    static NativeSolarRoutes.Definition require(int sequence){return ALL.stream().filter(r->r.sequence()==sequence).findFirst().orElseThrow();}
    private NativeThrowingHammerRouteSources(){}
}
'''%(',\n'.join(defs))
    (_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeThrowingHammerRouteSources.java')).write_text(text,'utf8')
    print(dict(route_tables=len(defs)))

def stage(verify=False):
    dest=_project_path(ROOT/'src/main/resources/assets/destiny2mod');prefix='native_skills/throwing_hammer_full/source_run1/';out=dest/prefix
    known=[];baseline={}
    for name in ['Solar','Thermite','Fusion','Incendiary','Firebolt','Healing','Tripmine','Swarm']:
        text=(_project_path(ROOT/f'src/main/java/com/atlanticpho/destiny2mod/client/render/Native{name}SourceAssetPins.java')).read_text('utf8')
        loc=re.search(r'CATALOG\s*=\s*"destiny2mod:([^\"]+)"',text).group(1);sha=re.search(r'SHA256\s*=\s*"([0-9a-f]{64})"',text).group(1)
        b=(dest/loc).read_bytes();assert hashlib.sha256(b).hexdigest()==sha
        known.append(json.loads(b));baseline[('base'if name=='Solar'else name.lower())+'_catalog_sha256']=sha
    files={}
    def store(name,b):
        if isinstance(b,str):b=b.encode('utf8')
        name=name.lower();files[name]=b;return dict(resource='destiny2mod:'+prefix+name,bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
    def enc(x):return json.dumps(x,ensure_ascii=False,indent=2,allow_nan=False)+'\n'
    stages=[];known_stages={(x['material'],x['stage'])for c in known for x in c['stages']}
    for folder in ['converted_materials','converted_rigid_materials_run2','converted_child_materials']:
        c=base.read(SOURCE/f'{folder}/stages.json');assert not c['errors'] and c['converted']==c['stage_count']
        for r in c['rows']:
            key=(r['material'],r['stage'])
            if key in known_stages:continue
            known_stages.add(key)
            stages.append(dict(material=r['material'],stage=r['stage'],material_stage=r['material_stage'],TFX=r['TFX'],ABI=r['ABI'],original_metadata=r['original_metadata'],source_DXBC=r['source_DXBC'],body_sha256=r['translated_body']['sha256'],exact_material_bits_present=True,wrapper=store(f'shader/{r["material"]}_{r["stage"]}.glsl',base.raw(r['wrapper']['path']))))
    cpus={};particles=[];direct=base.read(SOURCE/'stage2/direct_particle_inputs.json')
    for tag in direct['programs']:
        if any(tag in c['CPU']for c in known):continue
        b=locate(tag).read_bytes();ast=(SOURCE/'cpu_run2'/f'{tag}.json').read_bytes();assert json.loads(ast)['source_sha256']==hashlib.sha256(b).hexdigest()
        cpus[tag]=dict(source=store(f'cpu/{tag}.bin',b),AST=store(f'cpu/{tag}.json',ast))
    for r in direct['particles']:
        if any(any(x['tag']==r['particle']for x in c['particles'])for c in known):continue
        particles.append(dict(tag=r['particle'],source=store(f'particle/{r["particle"]}.bin',base.raw(r['source']['path'])),slots={str(x['offset']):x['tag']for x in r['direct_slots']}))
    params={};aux=[];known_params={k for c in known for k in c['parameters']}
    for e in base.read(SOURCE/'stage2/auxiliary_edges.json'):
        b=base.raw(e['source']['path']);at=e['offset'];kind=e['kind'];r=locate(e['tag']).read_bytes()
        row=dict(e,original_work=b[at:at+(304 if kind==33 else 256 if kind==23 else 248)].hex(),original_resource=r.hex())
        if kind==39:
            rt=base.resource(b,16)[1];p=base.array(b,rt+0xd0,48)[e['work']]+32;rr=p+struct.unpack_from('<q',b,p)[0]
            row.update(original_runtime=b[rr:rr+96].hex(),selected_resource_element_count=len(base.array(r,0x20,12)),main_parameters=f'{base.u32(r,0x18):08X}',elements=[dict(zip(('material','parameters','flags'),struct.unpack_from('<3I',r,a)))for a in base.array(r,0x20,12)])
            tags=[row['main_parameters']]+[f'{x["parameters"]:08X}'for x in row['elements']]
        else:tags=[f'{base.u32(r,a):08X}'for a in ((0xe8,0xec)if kind==33 else (0x40,0x44))]
        aux.append(row)
        for tag in tags:
            if tag in known_params or tag in params:continue
            v=parameters(tag,locate(tag).parent);v['tag']=tag;params[tag]=store(f'parameter/{tag}.json',enc(v))
    params['throwing_hammer_auxiliary']=store('parameter/auxiliary.json',enc(dict(item=ITEM,works=aux)))
    for key,path in [('timeline','native_timeline_v2.json'),('emitters','native_emitters.json'),('source_contract','throwing_hammer_source.json'),('policy','policy.json'),('socket','socket.json'),('damage','damage_run2.json')]:params['throwing_hammer_'+key]=store('parameter/'+key+'.json',(SOURCE/'stage2'/path).read_bytes())
    params['throwing_hammer_geometry']=store('parameter/geometry.json',enc(dict(particle_models={})))
    b=locate('80C38BBE').read_bytes();ov=dict(resource='80C38BBE',mask8=base.u32(b,8),maskC=base.u32(b,12),additional=list(struct.unpack_from('<24h',b,0x10)),replacement=list(struct.unpack_from('<24h',b,0x40)),materials=[f'{base.u32(b,a):08X}'for a in base.array(b,0x70,4)],parameters=f'{base.u32(b,0x80):08X}',priority=struct.unpack_from('<f',b,0x84)[0],original=store('parameter/80c38bbe.bin',b))
    params['throwing_hammer_model_override']=store('parameter/model_override.json',enc(ov))
    if ov['parameters']not in known_params:
        v=parameters(ov['parameters'],locate(ov['parameters']).parent);v['tag']=ov['parameters'];params[ov['parameters']]=store('parameter/'+ov['parameters']+'.json',enc(v))
    models={};buffers={};exp=base.read(SOURCE/'model_buffers/complete_model_buffers.json')
    for row in exp['models']:
        r=copy.deepcopy(row);b=_project_path(Path(r['original_model'])).read_bytes();assert hashlib.sha256(b).hexdigest()==r['model_sha256']
        r.update(source_model_scale=list(struct.unpack_from('<4f',b,80)),source_model_translation=list(struct.unpack_from('<4f',b,96)),source_UV_transform=list(struct.unpack_from('<4f',b,112)))
        models[r['model']]=store('model/'+r['model']+'.json',enc(r))
    for r in exp['buffers']:
        if any(r['tag']in c['model_buffers']for c in known):continue
        h=_project_path(Path(r['header'])).read_bytes();b=_project_path(Path(r['payload'])).read_bytes();assert hashlib.sha256(b).hexdigest()==r['payload_sha256'] and hashlib.sha256(h).hexdigest()==r['header_sha256']
        buffers[r['tag']]=dict(stride=r['stride']or 0,header=store('model_buffer/'+r['tag']+'_header.bin',h),payload=store('model_buffer/'+r['tag']+'_payload.bin',b))
    textures={}
    for r in base.read(SOURCE/'texture_upload/report.json')['rows']:
        if any(r['tag']in c['textures']for c in known):continue
        rr=copy.deepcopy(r);rr['upload_payload']=store('texture/'+r['tag']+'.bin',base.raw(r['upload_payload']['path']));textures[r['tag']]=rr
    cat=dict(item=ITEM,format=1,stages=stages,CPU=cpus,particles=particles,parameters=params,textures=textures,models=models,model_buffers=buffers,skeletons={},scene={},source_only=True,runtime_admitted=False,whole_skill_test_allowed=False,scope='Actual C38BC4 entity and its selected source timeline successors; explicit MC carrier/combat/ownership adapters; no visual acceptance claim',**baseline)
    raw=enc(cat);store('catalog.json',raw)
    if out.exists()and not verify:raise FileExistsError('Preserve source snapshot')
    for name,b in files.items():
        p=out/name
        if verify:assert p.read_bytes()==b,name
        else:p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(b)
    if verify:assert {p.relative_to(out).as_posix()for p in out.rglob('*')if p.is_file()}==set(files)
    print(dict(files=len(files),stages=len(stages),CPU=len(cpus),particles=len(particles),SHA256=hashlib.sha256(raw.encode('utf8')).hexdigest()))

def stage_post(verify=False):
    """Revision2 changes private evidence only; every visual row and file
    reference stays byte-identical to the immutable source_run1 catalog."""
    from divinity_current_native_index import CurrentNativeIndex,BASE
    n=CurrentNativeIndex();assets=_project_path(ROOT/'src/main/resources/assets/destiny2mod');old=assets/'native_skills/throwing_hammer_full/source_run1/catalog.json'
    old_bytes=old.read_bytes();old_sha=hashlib.sha256(old_bytes).hexdigest();assert old_sha=='8c30387c14c2565f6f73d6e8e93e5453fb05e56b14a3ca3bb61117ae60a72114'
    checks={0x7bd891:'lea edx, [r9 + 0x15]',0x7bd895:'call 0x140977420',0x7bd8ba:'lea edx, [r8 + 0x15]',0x7bd8be:'call 0x140977420',0x7bd801:'cmp byte ptr [rcx + 9], r12b',0x7bd86f:'movups xmmword ptr [rax + 0xc0], xmm3',0x7bd6c9:'xor r9d, r9d',0x7bd6d2:'call 0x1407bd7a0',0x7bb3af:'mov r9b, 1',0x7bb3bb:'call 0x1407bd7a0',0x7bddc8:'mov dword ptr [rax + 0x473c], esi'}
    instructions=[]
    for at,expected in checks.items():
        i=next(n.md.disasm(n.image[at:at+16],BASE+at));assert i.mnemonic+' '+i.op_str==expected,(hex(at),i.mnemonic,i.op_str)
        instructions.append(dict(rva=f'{at:X}',raw=i.bytes.hex(),instruction=expected))
    spans=[dict(begin=f'{a:X}',end=f'{b:X}',raw=n.image[a:b].hex())for a,b in [(0x7bd7a0,0x7bd92b),(0x7bb3af,0x7bb3c0),(0x7bd6bf,0x7bd6d7)]]
    cpu=locate('80C34245').read_bytes();assert cpu[0x14e]==21
    b=locate('80C3429C').read_bytes();assert b[3436+28]==40
    source=dict(item=ITEM,source_image=dict(path=str(n.path),sha256=n.sha256),previous_catalog_sha256=old_sha,
      source_particle=dict(sequence='80C34299',work=4,particle='80C34297',CPU='80C34245',CPU_source=base.ref(locate('80C34245')),actual_category=21,material='80C34295'),native_instructions=instructions,native_spans=spans,
      source_post_scope=dict(allocator='7BD7BF..7BD7EC scope38 size160',writer='7BD7F1..7BD832;7BD86C..86F',vec12='xyz=ctx28+10/+14/+18 if ctx28+9 true, else zero;w=1 only selected r9b==1',HDR_caller='7BB3AF..3BB passes1 after post7BB540/7BB8C0/7BDB10',non_HDR_caller='7BD6BF calls7BDD80,7BD6C9 xor r9d,7BD6D2 calls7BD7A0',pixel_consumer='C34295 PS material TFX extern38 vec12 ->cb0[0]; ifw<=0 then polynomial branch is skipped; XYZ are not read on that branch',blend='source material raw00820086 selects blend6:ONE plus SRC_ALPHA*destination; source PS alpha=1-coverage',raster='source material raw00820086 selects raster2',depth='inherited; actual native4738 default is unknown.7BD7A0 does not publish a newRT/DSV or4738/473C; preceding7BDD80 resets473C to0'),
      MC_post_policy=dict(scope='This source-selected particle only. Category remains21, never remapped7.',target='current MC postprocessed scene before present',depth='explicit MC post framebuffer without world DSV; native depth index not claimed',selected_branch='non-HDR-post, actual r9flag0 bridge',extern38_vec12=[0,0,0,0],vec12_zero_reason='source nonHDR flag makesW0, PS skips original polynomial entirely; XYZ are dead on this branch. Not a substitute for an unknown producer.',frame='existing MC exposure/emissive gain actual frame inputs',geometry='unchanged originalCPU/quadrecords, source view and originalVertex11.43005 projection'),
      contact_receiver_boundary=dict(sequence='80C3429C',work=0,source=base.ref(locate('80C3429C')),kind=40,schema='80808375',offset=3436,raw52=b[3436:3488].hex(),status='native receiver unresolved; MC supplies no interface and fabricates no new VFX',work1='Work29 sphere radius6; both recipient feedback payloads are3F32, not3F34 damage-component payloads. No second MC direct-health event is invented.'),
      visual_payload_changed=False,source_only=True,visual_acceptance_passed=False)
    cat=json.loads(old_bytes);cat.update(previous_catalog_sha256=old_sha,evidence_revision=2)
    out=assets/'native_skills/throwing_hammer_full/source_run2';prefix='destiny2mod:native_skills/throwing_hammer_full/source_run2/'
    raw=(json.dumps(source,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode('utf8');cat['parameters']['throwing_hammer_post_policy']=dict(resource=prefix+'parameter/post_policy.json',bytes=len(raw),sha256=hashlib.sha256(raw).hexdigest())
    for key in ['stages','CPU','particles','textures','models','model_buffers','skeletons','scene']:assert cat[key]==json.loads(old_bytes)[key]
    data=(json.dumps(cat,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode('utf8');files={'catalog.json':data,'parameter/post_policy.json':raw}
    for name,value in files.items():
        path=out/name
        if verify:assert path.read_bytes()==value,name
        else:
            if path.exists():raise FileExistsError(path)
            path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(value)
    print(dict(SHA256=hashlib.sha256(data).hexdigest(),evidence_files=len(files),visual_payload_changed=False))

if __name__=='__main__':
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('action',choices=['plan','derive','decode','damage','policy','routes','stage','stage_post']);ap.add_argument('--verify-current',action='store_true');a=ap.parse_args()
    if a.action in ('stage','stage_post'):globals()[a.action](a.verify_current)
    else:globals()[a.action]()
