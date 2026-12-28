"""Follow Hammer of Sol's own attack/carrier/contact resources.

Cast/held C33606 is a different owner and is staged by the companion exporter.
No small Throwing Hammer payload or generic Solar damage event is substituted.
Only the explicit direct graph below is read; unselected child gates remain in
the source timeline and are not promoted by declaration membership.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,sqlite3,struct,sys,re,copy
from pathlib import Path
import prepare_solar_grenade_field_owner as base
from prepare_thermite_continuation import timeline,emitters
from prepare_throwing_hammer_source import save,taglist
from trace_action_graph import typed
from hud_transition import decode_scalar_curve
from stage_solar_grenade_light_inputs import parameters

ROOT=base.ROOT;ITEM=2747500761;SOURCE=_project_path(Path('E:/A2/solar_hammer_full_20261018_run1'));OUT=SOURCE/'stage2'
HELD=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/remaining_actions_mesh_20261012/mesh/props_run3/raw')
PREFIX='native_skills/hammer_of_sol_attack/source_run1/'
RUNTIME=OUT/'runtime'
PHASES=[('ATTACK','80C2FAAB',HELD,HELD,{'80C3D644'}),
 ('PROJECTILE','80C2FADB',SOURCE/'default_projectile/raw',SOURCE/'default_components/raw',None),
 ('CONTACT','80C2FAEF',SOURCE/'contact_wrapper/raw',SOURCE/'contact_components/raw',None),
 ('CONDITIONAL_C2F3BE','80C2F3BE',SOURCE/'child_wrapper/raw',SOURCE/'child_components/raw',None),
 ('CONDITIONAL_C2F3DE','80C2F3DE',SOURCE/'child_wrapper/raw',SOURCE/'child_components/raw',None),
 ('CONDITIONAL_C310C8','80C310C8',SOURCE/'child_wrapper/raw',SOURCE/'child_components/raw',None)]

def raw(tag):
    for folder in [SOURCE/'particles/raw',SOURCE/'inputs/raw',SOURCE/'auxiliary/raw',SOURCE/'auxiliary_inputs/raw',SOURCE/'model_buffers/raw',
                   SOURCE/'default_projectile/raw',SOURCE/'default_components/raw',SOURCE/'projectile_wrapper/raw',SOURCE/'projectile_components/raw',SOURCE/'contact_wrapper/raw',SOURCE/'contact_components/raw',
                   SOURCE/'child_wrapper/raw',SOURCE/'child_components/raw',HELD]:
        p=folder/(tag+'.bin')
        if p.exists():return p
    raise FileNotFoundError('Exact Hammer of Sol direct resource unavailable: '+tag)

def catalogs():
    import prepare_hammer_of_sol_cast_held as h
    result=h.catalogs()
    for family in ['HammerOfSolCastHeld']:
        pin=_project_path(ROOT/f'src/main/java/com/atlanticpho/destiny2mod/client/render/Native{family}SourceAssetPins.java');text=pin.read_text('utf8')
        loc=re.search(r'CATALOG\s*=\s*"destiny2mod:([^\"]+)"',text).group(1);sha=re.search(r'SHA256\s*=\s*"([0-9a-f]{64})"',text).group(1)
        path=_project_path(ROOT/'src/main/resources/assets/destiny2mod'/loc);assert hashlib.sha256(path.read_bytes()).hexdigest()==sha
        result.append((pin.stem,sha,json.loads(path.read_bytes())))
    return result

def enc(value):return json.dumps(value,ensure_ascii=False,indent=2,allow_nan=False)+'\n'

def inputs():
    from source_object_channels import component
    from decode_solar_grenade_recursive_particles import required_inputs
    graphs=[]
    for tag in ['80C3D646','80C3D65C','80C3D665']:
        g=component(raw(tag).read_bytes(),tag);g['source']=base.ref(raw(tag));graphs.append(g)
    flight=graphs[1];row=flight['channels']['790D7C72'];assert row['inputs']==['D2163A00'] and row['bytecode']=='4a0029002a2a290045002a29004c00'
    scalar=raw('80C2FAD9').read_bytes();a=0x3D0;de=a+struct.unpack_from('<q',scalar,a)[0]
    assert de==0x3C0 and base.u32(scalar,de+4)==0x8080875C and base.u32(scalar,a+8)==0x80C3A6A3 and base.u32(scalar,a+32)==0xD2163A00
    bits=list(struct.unpack_from('<4I',scalar,de+64));assert bits==[0]*4
    cpu=[dict(particle=r['particle'],CPU=r['program'],source=base.ref(raw(r['program'])),requirements=required_inputs(base.read(SOURCE/'cpu'/(r['program']+'.json'))))for r in base.read(RUNTIME/'direct_particle_inputs.json')['particles']]
    def tree_inputs(tree):
        found=[]
        def walk(v):
            if isinstance(v,dict):
                if v.get('op')=='input'and v.get('kind')in['object_channel','global_channel']:found.append(v)
                for z in v.values():walk(z)
            elif isinstance(v,list):
                for z in v:walk(z)
        walk(tree);return list({enc(v):v for v in found}.values())
    materials=set((RUNTIME/'material_tags.txt').read_text('ascii').split())|set((RUNTIME/'auxiliary_material_tags.txt').read_text('ascii').split())
    shader=[]
    for folder in ['converted_materials','converted_auxiliary']:
        for r in base.read(SOURCE/folder/'stages.json')['rows']:
            if r['material']in materials:
                required=tree_inputs(r['TFX'])
                if required:shader.append(dict(material=r['material'],stage=r['stage'],inputs=required))
    value=dict(item=ITEM,graphs=graphs,CPU=cpu,shader=shader,
      flight_790d=dict(graph='80C3D65C',key='790D7C72',input_key='D2163A00',bytecode=row['bytecode'],constant_bits=[[f'{struct.unpack("<I",struct.pack("<f",x))[0]:08X}'for x in v]for v in row['constants']],baseline_bits=[f'{x:08X}'for x in bits],mc_policy='MC_NO_PARAMETER_MESSAGES_RETAIN_AUTHORED_875C_BASELINE',
        source=base.ref(raw('80C2FAD9')),wrapper='80C2FADB',wrapper_binding=0xB50,interface=a,definition=de,accessor='80C3A6A3',selector=1,original_row80=scalar[de:de+80].hex(),initializer='1649C30 copies definition40 to runtime20',getter='16CADA0 returns runtime20 float4',later_native_message_writer_recovered=False,offline_template_is_live_state_proof=False),
      runtime_selection=dict(particle_works=[dict(sequence=r['sequence'],work=r['work_index'])for r in base.read(RUNTIME/'native_emitters.json')['works']],
        blocked_groups=[dict(sequence='80C3D644',group=1,reason='Serial G2 E14DEC17 depends on unresolved D18A18C0 and parent69DBD8FB; neither0 nor .2s path is silently selected'),dict(sequence='80C3D664',group=1,reason='D18A18C0 live creation/import producer is not provided; no conditional C2F3BE/DE'),dict(sequence='80C3D664',group=6,reason='99C04C89 parent producer not provided; no C310C8 branch'),dict(sequence='80C3D664',group=8,reason='99C04C89 parent producer not provided; no C310C8 branch')],
        blocked_works=[],unconditional_default_flight='C3D65A G1/G2/G3 repeat until actual projectile contact/removal; all6 Work4 have no source group gates; retain source clocks/tails',
        source_clock_is_not_MC_release='C3D644 kind13 at .3/.966666s selects C2FA82/31DE feedback, not a proven actor launch. ATTACK phase uses actual MC accepted attack; RELEASE is independent real server projectile birth.'),
      MC_policies={'4474A41E':dict(policy='ACTUAL_REMAINING_SUPER_BUDGET_FRACTION',value='same paid super authoritative remaining/maximum; actual END gives0',native='C3D65C parent5F6317D5/key3911F2EA',native_parent_producer_recovered=False,not_small_hammer_rest_age=True),
        'D2163A00':'Single owned875C authored baseline retained when MC does not dispatch parameter messages. Not a global unknown-zero rule.',
        '790D7C72':'Evaluate the actual C3D65C graph expression from D2163A00; do not hardcode this output.',
        'E729F6E8':'Actual MC viewer-owner relationship bridge, not native actor classification',
        'DC44E70B':'Actual MC owner==local viewer bridge, independently from E729 relationship; original40FF selector15 getter identity',
        '9D6F1C04':'Explicit MC_BASE_QUERY_SCALE1 in own damage; native8768 live producer remains unknown',
        'D18A18C0':'Not provided. Default FADB is actual embedded reference; conditional3685 FAF5 is not promoted.',
        '99C04C89':'Not provided; conditional impactchild gates blocked.',
        'E14DEC17':'Not provided. Graph multiplies D18 and parent69DBD8FB; no invented attack-wait path.'},
      contact_frame=dict(policy='MC_ACTUAL_COLLISION_FRAME',point='actual real collision point',direction='actual incoming projectile direction',normal='actual surface normal',original_scene_frame_producer_recovered=False),native_runtime_reimplemented=False,visual_acceptance_passed=False)
    save(RUNTIME/'inputs.json',value)
    for tag in(RUNTIME/'auxiliary_parameter_tags.txt').read_text('ascii').split():
        p=raw(tag);v=parameters(tag,p.parent);v['tag']=tag;save(RUNTIME/'parameters'/(tag+'.json'),v)
    print(dict(graphs=len(graphs),CPU=len(cpu),shader=len(shader),blocked_groups=len(value['runtime_selection']['blocked_groups'])))

def geometry():
    known=catalogs();models={k:r for _,_,c in known for k,r in c['models'].items()};assets=_project_path(ROOT/'src/main/resources/assets/destiny2mod');modes={};mapping={};proof=[];segments=[]
    def pinned(ref):
        b=(assets/ref['resource'].split(':',1)[1]).read_bytes();assert len(b)==ref['bytes']and hashlib.sha256(b).hexdigest()==ref['sha256'];return b
    with sqlite3.connect((base.SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)as db:
        for r in base.read(RUNTIME/'direct_particle_inputs.json')['particles']:
            cpu=raw(r['program']).read_bytes();mode=cpu[0x154];modes[r['particle']]=mode
            if mode==1:
                b=raw(r['particle']).read_bytes();h=struct.unpack_from('<Q',b,40)[0];rows=sorted(set(db.execute('select hash32,class from hash64 where hash64=?',(f'{h:016X}',))));assert len(rows)==1 and rows[0][1]==0x80806929
                tag=f'{rows[0][0]:08X}';path=SOURCE/'particle_containers/raw'/(tag+'.bin');cb=path.read_bytes();rr=base.array(cb,16,4);assert len(rr)==1;model=f'{base.u32(cb,rr[0]):08X}';definition=json.loads(pinned(models[model]));part=definition['meshes'][0]['parts'][0];assert part['primitive_type']==3
                mapping[r['particle']]=model;proof.append(dict(particle=r['particle'],CPU=r['program'],mode=mode,source=base.ref(raw(r['particle'])),hash64=f'{h:016X}',container=tag,container_source=base.ref(path),container_model_row=rr[0],model=model,selected_mesh=0,selected_part=0,source_index_count=part['index_count']))
            elif mode==2:
                ast=base.read(SOURCE/'cpu'/(r['program']+'.json'));stage=next(v for v in base.read(SOURCE/'converted_materials/stages.json')['rows']if v['material']==r['raster_material']and v['stage']=='Vertex')
                segments.append(dict(particle=r['particle'],CPU=r['program'],category=cpu[0x14E],render_rows=cpu[0x14C],descriptors_6_28_29_37=[ast['descriptors'][x]for x in[6,28,29,37]],source=base.ref(raw(r['program'])),actual_vertex=stage['source_DXBC'],actual_lowered=stage['translated_body'],MC_geometry_consumer_admission_not_proven_by_row_count=True))
            else:assert mode==0
    mp=raw('80C3425B').read_bytes();de=base.resource(mp,24)[1];assert base.u32(mp,de+0x264)==0x80C34258
    rigid=json.loads(pinned(models['80C34258']));selected=[dict(index=p['part'],material=p['material'],render_stage=p['render_stage'],flags=p['flags'],index_count=p['index_count'],original_export_lod_name=p['lod'])for m in rigid['meshes']for p in m['parts']if p['lod']in['MainGeom0','GripStock0']and p['render_stage']in[0,7]]
    assert [(v['index'],v['material'],v['render_stage'])for v in selected]==[(0,'80C34252',0),(4,'80C3424B',7),(6,'80C34254',7)]
    save(RUNTIME/'geometry.json',dict(item=ITEM,particle_models=mapping,actual_geometry_modes=modes,source_mesh_bindings=proof,segments=segments,rigid_model=dict(model='80C34258',parent='80C3425B',source=base.ref(raw('80C3425B')),model_field=de+0x264,actual_main_view_parts=selected,actual_shared_model_with_small_hammer=True,controller_particles_damage_not_shared_by_this_fact=True,work5_selected=False),no_geometry_mode_replaced_with_quad=True))
    print(dict(mesh_particles=len(mapping),segments=len(segments),rigid_model='80C34258'))

def stage(verify=False,install=False):
    known=catalogs();assets=_project_path(ROOT/'src/main/resources/assets/destiny2mod');files={};used=set();dest=SOURCE/'runtime_assets'/PREFIX
    def provided(kind,tag):
        for i,(_,_,c)in enumerate(known):
            row=next((r for r in c[kind]if r['tag']==tag),None)if kind=='particles'else c[kind].get(tag)
            if row is not None:used.add(i);return row
        return None
    def store(name,data):
        if isinstance(data,str):data=data.encode('utf8')
        name=name.lower();files[name]=data;return dict(resource='destiny2mod:'+PREFIX+name,bytes=len(data),sha256=hashlib.sha256(data).hexdigest())
    wanted=set((RUNTIME/'material_tags.txt').read_text('ascii').split())|set((RUNTIME/'auxiliary_material_tags.txt').read_text('ascii').split())|{'80C34252','80C3424B','80C34254'}
    stages=[];selected_stages=[]
    for folder in ['converted_materials','converted_auxiliary']:
        converted=base.read(SOURCE/folder/'stages.json');assert converted['converted']==converted['stage_count']and not converted['errors']
        for row in converted['rows']:
            if row['material']not in wanted:continue
            selected_stages.append(row);present=False
            for i,(_,_,c)in enumerate(known):
                old=next((r for r in c['stages']if(r['material'],r['stage'])==(row['material'],row['stage'])),None)
                if old is not None:
                    assert old['source_DXBC']['sha256']==row['source_DXBC']['sha256'];used.add(i);present=True;break
            if not present:stages.append(dict(material=row['material'],stage=row['stage'],material_stage=row['material_stage'],TFX=row['TFX'],ABI=row['ABI'],original_metadata=row['original_metadata'],source_DXBC=row['source_DXBC'],body_sha256=row['translated_body']['sha256'],exact_material_bits_present=True,wrapper=store(f'shader/{row["material"]}_{row["stage"]}.glsl',_project_path(Path(row['wrapper']['path'])).read_bytes())))
    # Positive reuse for C34258's own LOD0 main-view material stages.
    for tag in wanted:
        if any(r['material']==tag for r in selected_stages):continue
        found=False
        for i,(_,_,c)in enumerate(known):
            if any(r['material']==tag for r in c['stages']):used.add(i);found=True;break
        assert found,('Missing selected material',tag)
    cpu={};particles=[];direct=base.read(RUNTIME/'direct_particle_inputs.json')
    for tag in direct['programs']:
        source=raw(tag).read_bytes();ast=(SOURCE/'cpu'/(tag+'.json')).read_bytes();assert json.loads(ast)['source_sha256']==hashlib.sha256(source).hexdigest()
        old=provided('CPU',tag)
        if old is not None:assert old['source']['sha256']==hashlib.sha256(source).hexdigest();continue
        cpu[tag]=dict(source=store('cpu/'+tag+'.bin',source),AST=store('cpu/'+tag+'.json',ast))
    for row in direct['particles']:
        source=raw(row['particle']).read_bytes();old=provided('particles',row['particle'])
        if old is not None:assert old['source']['sha256']==hashlib.sha256(source).hexdigest();continue
        particles.append(dict(tag=row['particle'],source=store('particle/'+row['particle']+'.bin',source),slots={str(r['offset']):r['tag']for r in row['direct_slots']}))
    params={}
    for path in(RUNTIME/'parameters').glob('*.json'):
        if provided('parameters',path.stem)is None:params[path.stem]=store('parameter/'+path.name,path.read_bytes())
    for key,path in [('timeline',RUNTIME/'native_timeline_v2.json'),('emitters',RUNTIME/'native_emitters.json'),('source_contract',OUT/'hammer_of_sol_attack_source.json'),('auxiliary',RUNTIME/'auxiliary.json'),('geometry',RUNTIME/'geometry.json'),('inputs',RUNTIME/'inputs.json'),('damage',OUT/'damage.json'),('action_binding',OUT/'action_binding.json'),('routes',RUNTIME/'routes.json')]:
        params['hammer_of_sol_attack_'+key]=store('parameter/'+key+'.json',path.read_bytes())
    for model in {'80C34258',*base.read(RUNTIME/'geometry.json')['particle_models'].values()}:assert provided('models',model)is not None,('Missing actual source model',model)
    texture_tags=set()
    for row in selected_stages:
        texture_tags.update(t['tag']for t in row['material_stage'].get('textures',[]))
        tiles=row['material_stage'].get('tile_inputs',{})
        for value in(tiles.values()if isinstance(tiles,dict)else tiles):
            if isinstance(value,dict)and isinstance(value.get('tag'),str):texture_tags.add(value['tag'])
    for tag in texture_tags:assert provided('textures',tag)is not None,('Missing selected original texture/metadata',tag)
    deps={known[i][0]:known[i][1]for i in sorted(used)}
    catalog=dict(item=ITEM,format=1,stages=stages,CPU=cpu,particles=particles,parameters=params,textures={},models={},model_buffers={},skeletons={},scene={},dependencies=deps,
        source_only=True,runtime_admitted=True,whole_skill_test_allowed=False,visual_acceptance_passed=False,
        scope='Own A18A/A8AE attack and default embedded C2FADB/FAB1 flight/contact chain. Source actual independent damage and native radial curve. Unknown E14/D18/99 gates remain blocked, conditional FAF5 and C2F3BE/DE/C310C8 subtrees are not promoted or required for startup.')
    data=enc(catalog);store('catalog.json',data);digest=hashlib.sha256(data.encode('utf8')).hexdigest()
    for name,data in files.items():
        path=dest/name
        if verify:assert path.read_bytes()==data,name
        elif path.exists():assert path.read_bytes()==data,('Preserve staged exact bundle',path)
        else:path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
    if verify:assert {p.relative_to(dest).as_posix()for p in dest.rglob('*')if p.is_file()}==set(files)
    pin='''package com.atlanticpho.destiny2mod.client.render;
/** Exact basic attack source. Runtime admission is not visual acceptance. */
final class NativeHammerOfSolAttackSourceAssetPins {
 static final String CATALOG="destiny2mod:%scatalog.json";
 static final String SHA256="%s";
 static final boolean RUNTIME_ADMITTED=true;
 private NativeHammerOfSolAttackSourceAssetPins(){}
}
'''%(PREFIX,digest)
    (SOURCE/'stagedJava/NativeHammerOfSolAttackSourceAssetPins.java').write_text(pin,'utf8')
    receipt=dict(catalog_sha256=digest,files=len(files),stages=len(stages),CPU=len(cpu),particles=len(particles),models=0,parameters=len(params),textures=0,dependencies=deps,private_bundle=str(dest),visual_acceptance_passed=False)
    save(SOURCE/'bundle_receipt.json',receipt)
    if install:
        for name,data in files.items():
            path=assets/PREFIX/name
            if path.exists():assert path.read_bytes()==data,('Preserve production source',path)
            else:path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
        for path in(SOURCE/'stagedJava').glob('*.java'):
            target=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'/path.name)
            if target.exists():assert target.read_bytes()==path.read_bytes(),('Preserve source Java',target)
            else:target.write_bytes(path.read_bytes())
    print(receipt)
def resolve(db,h):
    rows=sorted(set(db.execute('select hash32,class from hash64 where hash64=?',(f'{h:016X}',))))
    assert len(rows)==1 and rows[0][1]==0x80809AD8,('Exact actor reference',f'{h:016X}',rows)
    return f'{rows[0][0]:08X}'

def plan():
    OUT.mkdir(parents=True,exist_ok=True);phases=[];particles=set();aux=[];children=[]
    with sqlite3.connect((base.SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)as db:
        modifier=raw('80C2FAA4').read_bytes();_,d=base.resource(modifier,24)
        selected=[(i,a,base.resource(modifier,a+48))for i,a in enumerate(typed(modifier,d+0xA8,56,0x8080386B))if base.u32(modifier,a+16)==0xD18A18C0 and base.u32(modifier,a+20)==0x15079391]
        assert selected==[(3,0x728,(0x80803685,0x7E8))]
        assert struct.unpack_from('<IIQ',modifier,0x7E8+0x20)==(0xFFFFFFFF,0,0x623803E4D78B0000)
        assert resolve(db,0x623803E4D78B0000)=='80C2FAF5'
        main=raw('80C3D63D').read_bytes();embedded=base.resource(main,24)[1]+0x8F0
        assert embedded==0x2C20 and struct.unpack_from('<IIQ',main,embedded+0x68)==(0xFFFFFFFF,0,0xF591C937E3EC0000)
        assert resolve(db,0xF591C937E3EC0000)=='80C2FADB'
        controller=raw('80C2FAB1').read_bytes();_,c=base.resource(controller,24)
        assert c==0x1500 and base.u32(controller,c+0x1D0)==0x80C2FAAF
        direct,flags,h=struct.unpack_from('<IIQ',controller,c+0x240)
        assert direct==0xFFFFFFFF and flags==0 and resolve(db,h)=='80C2FAEF'
        for phase,wrapper,wr,co,selection in PHASES:
            wp=wr/(wrapper+'.bin');wb=wp.read_bytes();sequences=[]
            for a in base.array(wb,8,12):
                tag=f'{base.u32(wb,a):08X}';path=co/(tag+'.bin');b=path.read_bytes()
                if base.resource(b,24)[0]!=0x80808179 or selection is not None and tag not in selection:continue
                nodes=base.sequence_nodes(b)
                for n in nodes:
                    if n['group']!='work':continue
                    at=n['offset'];kind=b[at+28]
                    n.update(kind=kind,flags=f'{base.u32(b,at+8):08X}',configured_delay_range=list(struct.unpack_from('<2f',b,at+12)),configured_duration_range=list(struct.unpack_from('<2f',b,at+20)))
                    particles.update(n.get('particles',[]))
                    if kind in (23,33,39):aux.append(dict(sequence=tag,work=n['index'],kind=kind,offset=at,tag=f'{base.u32(b,at+(0x28 if kind==23 else 0x24)):08X}',source=base.ref(path)))
                    if kind==16:
                        direct,flags,h=struct.unpack_from('<IIQ',b,at+0x70)
                        target=f'{direct:08X}'if flags&1 and direct!=0xFFFFFFFF else resolve(db,h)
                        row=dict(sequence=tag,work=n['index'],parent_group=n['parent'],wrapper=target,creation_kind=b[at+0x67],raw272=b[at:at+272].hex(),selected_by_membership=False)
                        n['declared_child']=row;children.append(row)
                sequences.append(dict(sequence=tag,source=base.ref(path),nodes=nodes))
            phases.append(dict(mc_phase=phase,wrapper=wrapper,source=base.ref(wp),sequences=sequences))
    value=dict(format=1,item=ITEM,phases=phases,actual_children=children,declared_particles=sorted(particles),
      attack_main='80C3D63D',attack_action='A18A7702',attack_clip='80A8A8AE',actual_projectile='80C2FADB',projectile_controller='80C2FAB1',
      direct_damage_component='80C2FAAF',contact_wrapper='80C2FAEF',contact_sequence='80C3D664',contact_work=0,region_damage_component='80C36DC8',
      modifier=dict(source=base.ref(raw('80C2FAA4')),local='D18A18C0',key='15079391',row=3,row_offset=0x728,value_offset=0x7E8,
                    conditional_projectile='80C2FAF5',actual_request_key_producer_verified=False,source_candidate_is_not_live_selection=True),
      default_projectile_factory=dict(source=base.ref(raw('80C3D63D')),embedded=embedded,field=embedded+0x68,raw16=main[embedded+0x68:embedded+0x78].hex(),wrapper='80C2FADB',modifier_candidates_are_not_default=True),
      controller_edge=dict(source=base.ref(raw('80C2FAB1')),definition=c,damage_field=c+0x1D0,impact_field=c+0x240,
                    exact_impact_raw16=controller[c+0x240:c+0x250].hex(),reader='Existing actual2AA1 BE6700/06 reads definition240/248; component1D0 identifies own direct event'),
      old_C34244_layer_is_not_projectile_owner=True,stage1_correction='C2FAF5 is a D18A18C0 conditional3685 candidate; the actual embedded default is C2FADB/FAB1. Shared direct/contact/model/sequence payload conclusions survive, default controller and graph admission do not.',native_runtime_reimplemented=False,visual_acceptance_passed=False)
    save(OUT/'hammer_of_sol_attack_source.json',value);save(OUT/'auxiliary_edges.json',aux);taglist(OUT/'particle_tags.txt',particles)
    timeline(OUT,'hammer_of_sol_attack_source.json',ITEM);emitters(OUT,'hammer_of_sol_attack_source.json',ITEM)
    print(dict(sequences=sum(len(p['sequences'])for p in phases),particles=len(particles),aux=len(aux),children=len(children)))

def derive():
    rows=[];tags=set();materials=set()
    for tag in (OUT/'particle_tags.txt').read_text('ascii').splitlines():
        p=raw(tag);b=p.read_bytes();assert len(b)==72
        slots=[dict(offset=a,tag=f'{base.u32(b,a):08X}')for a in (0,8,12,20,24)]
        tags.update(r['tag']for r in slots if r['tag']!='FFFFFFFF');materials.update(r['tag']for r in slots[1:]if r['tag']!='FFFFFFFF')
        rows.append(dict(particle=tag,source=base.ref(p),program=slots[0]['tag'],raster_material=slots[-1]['tag'],direct_slots=slots))
    save(OUT/'direct_particle_inputs.json',dict(item=ITEM,particles=rows,programs=sorted({r['program']for r in rows})))
    taglist(OUT/'input_tags.txt',tags);taglist(OUT/'material_tags.txt',materials);print(dict(particles=len(rows),programs=len({r['program']for r in rows}),materials=len(materials)))

def damage():
    from audit_solar_a752_feedback_curves import typed,JAVA_PREFIX,JAVA_SUFFIX
    from close_solar_work29_curves import ast,emit
    from source_damage_labels import decode_spec
    b=raw('80C3D664').read_bytes();at=0x1D00;shape,s=base.resource(b,at+0x28)
    assert shape==0x80809138 and struct.unpack_from('<IfI',b,s)==(2,3.299999952316284,16)
    components=[]
    for row in base.array(b,at+0x160,96):
        typ,v=base.resource(b,row+0x58)
        if typ==0x80803F34:components.append(f'{base.u32(b,v+8):08X}')
    assert components==['80C36DC8']
    code=bytes(b[x]for x in typed(b,at+0x98,1,0x80800009));bits=[list(struct.unpack_from('<4I',b,x))for x in typed(b,at+0xA8,16,0x80800090)]
    tree,instructions=ast(code,bits)
    java=JAVA_PREFIX.replace('NativeSolarFeedbackCurves','NativeHammerOfSolDamageCurves').replace("A752's 33 feedback curves",'Hammer of Sol C3D664 Work0 radial falloff').replace('audit_solar_a752_feedback_curves.py','prepare_hammer_of_sol_attack_source.py')
    java=java.replace('sample(int resourceTag, int offset, float time, float seed)','sample(float time, float seed)')
    java=re.sub(r'        String key = .*?;\n','',java).replace('Vec4 result = switch (key) {','Vec4 result = ')
    java+=emit(tree)+';\n        return Float.isFinite(result.x) && Float.isFinite(result.y) && Float.isFinite(result.z) && Float.isFinite(result.w) ? result : splat(0.0F);\n    }\n'
    java+=JAVA_SUFFIX[JAVA_SUFFIX.index('    private static Vec4 v('):]
    target=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeHammerOfSolDamageCurves.java');target.write_text(java,'utf8')
    fields={}
    for tag in ['80C2FAAF','80C36DC8']:
        cb=raw(tag).read_bytes();_,de=base.resource(cb,24)
        fields[tag]=dict(source=base.ref(raw(tag)),definition=de,original_definition=cb[de:].hex(),damage4_raw=cb[de+0x10:de+0x20].hex(),mode_word=base.u32(cb,de+0x20),primary_labels=decode_spec(cb,de+0x88),secondary_labels=decode_spec(cb,de+0x98),health_conversion_proven=False)
    value=dict(item=ITEM,sequence='80C3D664',work=0,source=base.ref(raw('80C3D664')),offset=at,
      query_shape=dict(schema='80809138',offset=s,raw16=b[s:s+16].hex(),kind=2,radius_source=3.299999952316284,flags=16),
      falloff=decode_scalar_curve(b,at+0x98,'latest',input_names=['normalized_distance','bound']),
      query_scale=decode_scalar_curve(b,at+0xC8,'latest',input_names=['source_time','bound']),
      spatial_scale=decode_scalar_curve(b,at+0x108,'latest',input_names=['source_time','bound']),
      direct_component=base.ref(raw('80C2FAAF')),region_component=base.ref(raw('80C36DC8')),
      component_fields=fields,falloff_ast=tree,falloff_code=code.hex(),falloff_constant_bits=bits,falloff_instructions=instructions,converted_java=base.ref(target),
      actual_query_scale_key='9D6F1C04',query_scale_sequence_bound=0,query_scale_graph_channel=2,
      query_scale_provider=dict(wrapper='80C2FAEF',graph='80C3D665',binding=0x3C0,provider='80C2FADD',interface=0x3B0,accessor='80C3A659',runtime_schema='80808768',selector=1,reader='16CAD70 runtime+20 broadcasts scalar; constructor1649BD0 copies definition+40. Later named-message/creation producer not closed; offline template zero is not live semantics.'),
      MC_inputs=dict(metric='NativeSkillMetric.SOURCE_UNITS_PER_BLOCK',health_values='Existing NativeRoamingSupers profile damage16 remains MC maximum; DIRECT profile.damage, REGION profile.damage*.35. Not original3F70 health conversion.',
       recipient_mapping='Ordinary MC Living/construct interface remains separate from native actor kinds',
       query_scale=dict(policy='MC_BASE_QUERY_SCALE',value=1,native_default_proven=False),region_direct_recipient='Preserve existing MC finite projectile policy: direct recipient is excluded from region health delivery; no native actor-kind/3F70 exclusion is claimed',line_of_sight='Snapshot all original-shape candidates and MC block/other Barricade occlusion before any damage callback; tested Barricade is excluded only from its own visibility segment.'))
    save(OUT/'damage.json',value)
    production=_project_path(ROOT/'src/main/resources/data/destiny2mod/native_hammer_of_sol_damage.json')
    encoded=(json.dumps(value,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode('utf8')
    production.write_bytes(encoded)
    print(dict(radius_source=value['query_shape']['radius_source'],direct='80C2FAAF',region='80C36DC8',production=base.ref(production)))

def decode():
    for tag in base.read(OUT/'direct_particle_inputs.json')['programs']:
        d=base.decoder.decode(raw(tag).read_bytes());save(SOURCE/'cpu'/f'{tag}.json',d)
    print('Decoded only the exact declared attack/projectile/contact particle CPUs')

def action():
    source=SOURCE/'attack_action/converted_run1/runtime/native_245048_hammer_of_sol_attack_a8ae.json'
    data=source.read_bytes();assert hashlib.sha256(data).hexdigest()=='87b67e7216b17abe7a21c93b6b930dd9e42640858878d7f764340cab038d60bb'
    target=_project_path(ROOT/'src/main/resources/assets/destiny2mod/guardian_animations/native_245048_priority_action_a18a7702_a8ae.json')
    if target.exists()and target.read_bytes()!=data:raise ValueError('Preserve differing attack action')
    target.write_bytes(data)
    main=raw('80C3D63D').read_bytes();a=base.resource(main,24)[1]+0x8F0;typ,de=base.resource(main,a+0x20)
    assert (typ,de)==(0x8080365C,0x3B20) and struct.unpack_from('<II',main,de+0x30)==(0xA18A7702,0x811C9DC5)
    contract=dict(schema=1,inventory_hash=ITEM,body_action='A18A7702',body_clip='80A8A8AE',source=base.ref(SOURCE/'attack_action/raw/80A8A8AE.bin'),
        main=base.ref(raw('80C3D63D')),embedded_action=a,source_action_definition=de,source_action_pair=main[de+0x30:de+0x38].hex(),
        actual_body_selection=dict(actor='80C304B0',actions='80C2FFB0',bank='80C2FF98',selector='80C2FF9C',selector_row=140,bank_row=881,hash64='FF57A912510B0000',unconditional_weight=1),
        converted_animation=base.ref(target),converted_contract=base.ref(SOURCE/'attack_action/converted_run1/source/80A8A8AE.source_contract.json'),
        source_frames=48,MC_length_ticks=32,target_scope='upper_body',source_admitted_joints=61,source_total_joints=72,
        cast_action_unchanged=dict(key='141000BF',clip='80A8A8FE',MC_action=86),
        markers=dict(frame0=['8C1A marker4','8C12 50A8D7E2','8C13 audio'],frame15='8C13 audio; not a proven projectile release',frame36='8C1A marker1',frame45='8C1A marker47'),
        source_duration_getters=dict(default365C98=struct.unpack_from('<f',main,de+0x98)[0],default365C9C=struct.unpack_from('<f',main,de+0x9C)[0],
            primary='364D selector15 / 6606D0 reads the selected 365C +9C primary request deadline',secondary='364D selector16/662D60→default365C+98'),
        FP=dict(exact_A18_key_in_C3E653=False,independent_selected_clip_verified=False,MC_body_fallback_only=True,source_weapon_context_fallback_not_closed=True),
        MC_release_scheduler='Request kind28 uses 17BC050/BFDE30, primary 17BFEC0 -> 660510. The original base aggregate has no intervening burst rows.',
        native_runtime_reimplemented=False,visual_acceptance_passed=False)
    assert struct.unpack_from('<H',main,a+0x10)[0]==28 and struct.unpack_from('<Q',main,a+0x70)[0]==0xF591C937E3EC0000
    assert bytes(main[i] for i in base.array(main,de+0x48,1)).hex()=='4a0129002a2a290045002a290043054c00'
    binding=base.array(main,de+0x78,32);assert len(binding)==1 and base.u32(main,binding[0]+0x20)==0xE14DEC17
    contract['basic_projectile_release']=dict(request_kind=28,action_key=contract['body_action'],default_projectile='80C2FADB',
        rate_graph='80C3D646',rate_input='E14DEC17',basic_rate=1.0,
        rate_basis='Basic 35E28CE3 leaves D18A18C0 at its original reset 0. E14 multiplies it by parent 69DBD8FB; native MAXPS(x,+0) in the rate expression produces +0 for either signed zero or an unordered product. The source spline and lerp return 1.',
        source_ticks_per_second=673200,primary_source_ticks=201960)
    save(OUT/'action_binding.json',contract)
    (_project_path(ROOT/'src/main/resources/data/destiny2mod/native_hammer_of_sol_attack_action.json')).write_text(json.dumps(contract,ensure_ascii=False,indent=2)+'\n','utf8')
    print(dict(animation=base.ref(target),contract=base.ref(OUT/'action_binding.json')))

def runtime():
    """The exact three base owners; conditional children stay declared only."""
    full=base.read(OUT/'hammer_of_sol_attack_source.json');phases=full['phases'][:3]
    save(RUNTIME/'source.json',dict(full,phases=phases,conditional_children_not_promoted=True))
    timeline(RUNTIME,'source.json',ITEM);emitters(RUNTIME,'source.json',ITEM)
    selected={t for phase in phases for seq in phase['sequences']for n in seq['nodes']for t in n.get('particles',[])}
    direct=base.read(OUT/'direct_particle_inputs.json');rows=[r for r in direct['particles']if r['particle']in selected]
    assert len(rows)==9
    save(RUNTIME/'direct_particle_inputs.json',dict(item=ITEM,particles=rows,programs=sorted({r['program']for r in rows})))
    mats={x['tag']for r in rows for x in r['direct_slots'][1:]if x['tag']!='FFFFFFFF'}
    taglist(RUNTIME/'material_tags.txt',mats)
    aux=[r for r in base.read(OUT/'auxiliary_edges.json')if r['sequence']in{v['sequence']for ph in phases for v in ph['sequences']}]
    save(RUNTIME/'auxiliary_edges.json',aux);rows=[];pm=set();am=set()
    for edge in aux:
        row=copy.deepcopy(edge);p=raw(row['tag']);b=p.read_bytes();source=_project_path(Path(row['source']['path'])).read_bytes();at=row['offset'];kind=row['kind']
        row.update(original_work=source[at:at+{23:256,33:304}[kind]].hex(),original_resource=b.hex(),resource_source=base.ref(p))
        if kind==33:
            values=[f'{base.u32(b,a):08X}'for a in[0xD0,0xE0,0xE8,0xEC]]
            am.update(values[:2]);pm.update(values[2:]);row.update(raster=values[0],compute=values[1],shading=values[2],visibility=values[3])
        else:
            values=[f'{base.u32(b,a):08X}'for a in[0x40,0x44]];pm.update(values)
            row.update(weight=values[0],effect=values[1],first_material=f'{base.u32(b,0x34):08X}',second_material=f'{base.u32(b,0x38):08X}')
            am.update(row[k]for k in['first_material','second_material']if row[k]!='FFFFFFFF')
        rows.append(row)
    assert len(rows)==4
    save(RUNTIME/'auxiliary.json',dict(item=ITEM,works=rows));taglist(RUNTIME/'auxiliary_input_tags.txt',am|pm);taglist(RUNTIME/'auxiliary_material_tags.txt',am);taglist(RUNTIME/'auxiliary_parameter_tags.txt',pm)
    print(dict(runtime_sequences=sum(len(p['sequences'])for p in phases),particles=len(selected),auxiliary=len(rows),conditional_subtree_particles_not_staged=sorted(set(full['declared_particles'])-selected)))

def routes():
    defs=[];records=[];components=['80C38C27','80C38BC1',None]
    def pose(b,a):return 'pose('+','.join(f'0x{x:08X}'for x in struct.unpack_from('<8I',b,a))+')'
    names=[]
    for index,phase in enumerate(base.read(RUNTIME/'source.json')['phases']):
        for seq in phase['sequences']:
            tag=seq['sequence'];p=_project_path(Path(seq['source']['path']));b=p.read_bytes();rt=base.resource(b,16)[1];de=base.resource(b,24)[1];cache=rt+0x260
            pp=base.array(b,cache+0x30,32);ff=base.array(b,cache+0x40,2);ee=base.array(b,cache+0x20,32);assert len(pp)==len(ff)
            gg=[];rr=[]
            for a in base.array(b,de+0x230,6):gg.append('new NativeSolarRoutes.Group('+','.join(map(str,[a,*struct.unpack_from('<4BH',b,a)]))+')')
            for a in base.array(b,de+0x240,16):
                kind,start,count,unused,mask=struct.unpack_from('<4BH',b,a);name=base.u32(b,a+8);selector=b[a+12]
                assert kind in(0,1,2,3,4,5,9,10,11,12,13)and selector==255 and start+count<=len(pp)
                rr.append(f'new NativeSolarRoutes.Route({a},{kind},{start},{count},{mask},0x{name:08X},{selector})')
            vals=[','.join(gg),','.join(rr),','.join(pose(b,a)for a in pp),','.join(str(struct.unpack_from('<H',b,a)[0])for a in ff),','.join(pose(b,a)for a in ee)]
            defs.append(f'new NativeSolarRoutes.Definition(0x{tag},'+','.join('List.of('+x+')'for x in vals)+')')
            if components[index]is not None:names.append((tag,components[index]))
            records.append(dict(sequence=tag,source=base.ref(p),socket_component=components[index],groups=[list(struct.unpack_from('<4BH',b,a))for a in base.array(b,de+0x230,6)],route_original16=[b[a:a+16].hex()for a in base.array(b,de+0x240,16)],poses=[list(struct.unpack_from('<8I',b,a))for a in pp],pose_flags=[struct.unpack_from('<H',b,a)[0]for a in ff],external=[list(struct.unpack_from('<8I',b,a))for a in ee]))
    sockets=[]
    for tag in sorted(x for x in set(components)if x is not None):
        b=raw(tag).read_bytes();e=base.resource(b,24)[1]+0x68;schema,name=struct.unpack_from('<II',b,e+0x40);count,fmt,flags=struct.unpack_from('<iiB',b,e+0x30);sr=[]
        for a in base.array(b,e+0x50,48):
            condition,selector,key,_=struct.unpack_from('<4I',b,a+32);assert condition==selector==0
            sr.append(f'new NativeSolarSockets.Row({a},{condition},{selector},0x{key:08X},{pose(b,a)})')
        sockets.append((tag,f'new NativeSolarSockets.Definition(0x{tag},0x{schema:08X},0x{name:08X},new NativeSolarSockets.PoseRequirement({count},{fmt},{flags}),List.of('+','.join(sr)+'))'))
    java='''package com.atlanticpho.destiny2mod.client.render;
import java.util.List;
/** Exact default-attack/flight/contact routes. MC contact frame is explicit. */
final class NativeHammerOfSolAttackRouteSources {
 private static NativeSolarWork33.Pose pose(int... b){float[]q=new float[4],p=new float[4];for(int i=0;i<4;i++){q[i]=Float.intBitsToFloat(b[i]);p[i]=Float.intBitsToFloat(b[i+4]);}return new NativeSolarWork33.Pose(q,p);}
 static final List<NativeSolarRoutes.Definition> ALL=List.of(%s);
 static NativeSolarRoutes.Definition require(int sequence){return ALL.stream().filter(r->r.sequence()==sequence).findFirst().orElseThrow();}
 static NativeSolarSockets.Definition socket(int component){return switch(component){%s default->throw new IllegalArgumentException("Unknown source socket");};}
 static NativeSolarSockets.Definition socketForSequence(int sequence){return socket(switch(sequence){%s default->throw new IllegalArgumentException("No source socket mapping");});}
 private NativeHammerOfSolAttackRouteSources(){}
}
'''%(',\n'.join(defs),' '.join(f'case 0x{t}-> {s};'for t,s in sockets),' '.join(f'case 0x{t}->0x{s};'for t,s in names))
    (SOURCE/'stagedJava').mkdir(exist_ok=True);(SOURCE/'stagedJava/NativeHammerOfSolAttackRouteSources.java').write_text(java,'utf8')
    save(RUNTIME/'routes.json',dict(sequences=records,sequence_socket_components=dict(names),contact_frame=dict(MC='actual collision point, incoming direction and actual surface normal',native_frame_producer_recovered=False)))
    print(dict(routes=len(defs),sockets=len(sockets)))

if __name__=='__main__':
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('action',nargs='?',default='verify',choices=['verify','export_current','plan','derive','damage','decode','action','runtime','routes','inputs','geometry','stage'])
    ap.add_argument('--verify',action='store_true')
    ap.add_argument('--export',type=Path,help='Current source3 metadata export to a private directory only')
    ap.add_argument('--legacy-source1',action='store_true',help='Explicit historical research actions; never current basic admission')
    ap.add_argument('--install',action='store_true',help=argparse.SUPPRESS)
    a=ap.parse_args()
    if a.install:ap.error('Source1/2/3 are immutable; this exporter cannot install production files')
    if not a.legacy_source1:
        if a.action not in ['verify','stage','export_current']:ap.error('Historical source1 actions require --legacy-source1; default/--verify validate current source3')
        from prepare_hammer_of_sol_basic_source import run
        run(verify=True,export=a.export)
    else:
        if a.export is not None or a.action in ['verify','export_current']:ap.error('Current verification/export cannot use --legacy-source1')
        stage(a.verify,False)if a.action=='stage'else globals()[a.action]()
