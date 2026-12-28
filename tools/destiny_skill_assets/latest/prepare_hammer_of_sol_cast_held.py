"""Convert only Hammer of Sol's owned initial cast and held-actor resources.

The current MC super lifecycle is an explicit host bridge. A declaration,
serialized runtime template, and native live factory selection stay distinct.
Attack/projectile/contact resources are produced by a separate exporter.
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
from close_solar_work2 import decode as decode_work2
from source_object_channels import component
from hud_transition import decode_scalar_curve

ROOT=base.ROOT;ITEM=2747500761
S=_project_path(Path('E:/A2/hammer_of_sol_cast_held_20261018_run1'));O=S/'stage2'
P=_project_path(ROOT/'src/main/resources/assets/destiny2mod')
ORIGINAL_PREFIX='native_skills/hammer_of_sol_cast_held/source_run1/'
PREVIOUS_PREFIX='native_skills/hammer_of_sol_cast_held/source_run2/'
WORK39_PREFIX='native_skills/hammer_of_sol_cast_held/source_run3/'
PREFIX='native_skills/hammer_of_sol_cast_held/source_run4/'
CAST=_project_path(Path('E:/A2/solar_element_owners_20261013_run1/raw'))
HELD=base.SK/'remaining_actions_mesh_20261012/mesh/props_run3/raw'
OLD=base.EV/'solar_source_layers_run1/extraction_batch_run1'
FAMILIES=['Solar','Thermite','Fusion','Incendiary','Firebolt','Healing','Tripmine','Swarm',
          'ThrowingHammer','HammerStrike','Barricade','SolarWarlockMelee','ProximityKnife','HunterSolarKnife']

def enc(x):return json.dumps(x,ensure_ascii=False,indent=2,allow_nan=False)+'\n'
def save(path,value):
    path=_project_path(Path(path));path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(value if isinstance(value,str)else enc(value),encoding='utf8',newline='\n')
def tags(path,values):save(path,'\n'.join(sorted(set(values)))+'\n')
def catalogs():
    result=[]
    for family in FAMILIES:
        pin=_project_path(ROOT/f'src/main/java/com/atlanticpho/destiny2mod/client/render/Native{family}SourceAssetPins.java')
        text=pin.read_text('utf8');loc=re.search(r'CATALOG\s*=\s*"destiny2mod:([^\"]+)"',text).group(1)
        sha=re.search(r'SHA256\s*=\s*"([0-9a-f]{64})"',text).group(1);data=(P/loc).read_bytes()
        assert hashlib.sha256(data).hexdigest()==sha,pin
        result.append((pin.stem,sha,json.loads(data)))
    return result
def pinned(ref):
    path=P/ref['resource'].split(':',1)[1];data=path.read_bytes()
    assert len(data)==ref['bytes']and hashlib.sha256(data).hexdigest()==ref['sha256'],path
    return path
def raw(tag):
    folders=[S/'particles/raw',S/'inputs/raw',S/'auxiliary/raw',S/'auxiliary_inputs/raw',
             CAST,HELD,OLD/'particles/raw',OLD/'programs/raw',OLD/'raster_materials/raw']
    for folder in folders:
        p=folder/(tag+'.bin')
        if p.exists():return p
    for _,_,cat in catalogs():
        for kind in ['CPU','particles']:
            rows=cat[kind]
            row=next((r for r in rows if r['tag']==tag),None)if kind=='particles'else rows.get(tag)
            if row:return pinned(row['source'])
    raise FileNotFoundError('Exact Hammer cast/held source unavailable: '+tag)

def work39_reader_evidence(path,b,work,source_offset,state):
    """Only the selected6A48 prefix and6A47 bytes consumed by the callbacks."""
    assert work==10 and source_offset==0x5130
    assert source_offset>=4 and source_offset+0x118<=len(b) and state>=4 and state+96<=len(b)
    assert base.u32(b,source_offset-4)==0x80806A48 and base.u32(b,state-4)==0x80806A47
    assert (base.u32(b,source_offset+0x24),base.u32(b,source_offset+0x28))==(0x80C2FA75,1)
    curves=[]
    for relative in (0x40,0x88,0xD0):
        at=source_offset+relative;curve=decode_scalar_curve(b,at,'latest',input_names=['age','bound'])
        code=bytes(b[x]for x in base.array(b,at,1))
        bits=[list(struct.unpack_from('<4I',b,x))for x in base.array(b,at+16,16)]
        refs=[base.u32(b,x)for x in base.array(b,at+48,4)]
        assert code==bytes.fromhex('42004C00') and bits==[[0x3F800000]*4] and not refs
        assert curve['expression']==dict(op='constant',value=[1.0]*4)
        curves.append(dict(relative_offset=relative,source_offset=at,source_raw72=b[at:at+72].hex(),bytecode=code.hex(),constant_bits=[[f'{v:08X}'for v in row]for row in bits],bound_references=refs,expression=curve['expression']))
    fades=[base.u32(b,source_offset+relative)for relative in (0x80,0xC8)];assert fades==[0,0]
    folder=base.EV/'solar_work39_lifecycle_source_run2';frame=base.EV/'solar_work39_source_run1/001F0080.asm'
    checks=[(folder/'018FA1D0.asm','1418FA211: movaps xmm0, xmmword ptr [r14 + 0x30]'),
            (folder/'018FA5A0.asm','1418FA685: mulps xmm3, xmmword ptr [rdi + 0x30]'),
            (folder/'018FA840.asm','1418FA90A: mulps xmm4, xmmword ptr [rdi + 0x30]'),
            (frame,'1401F04B1: lea rcx, [r13 + 0x80]'),(frame,'1401F0509: lea r8, [r13 + 0x40]'),
            (frame,'1401F0535: mulss xmm7, dword ptr [rax]')]
    for proof,instruction in checks:assert instruction in proof.read_text('utf8'),instruction
    return dict(policy='EXACT_SELECTED_6A48_FLOAT4_PREFIX_AND_6A47_RUNTIME',source=base.ref(path),definition_schema='80806A48',runtime_schema='80806A47',definition_offset=source_offset,runtime_offset=state,
        original_work_prefix_bytes=64,minimum_definition_read_end_exclusive=64,complete_6A48_definition_claim=False,original_runtime_bytes=96,
        local_offset_source_offset=source_offset+0x30,local_offset_bits=[f'{v:08X}'for v in struct.unpack_from('<4I',b,source_offset+0x30)],
        native_float4_readers=[dict(instruction=line,proof=base.ref(proof))for proof,line in checks[:3]],
        source_scalar_curves=curves,fade_time_relative_offsets=[0x80,0xC8],fade_time_bits=[f'{v:08X}'for v in fades],
        frame_opacity=dict(policy='OWN_SELECTED_CONSTANT_CURVES_IDENTITY',constant_bits='3F800000',source_sequence='80C3D634',source_work=work,
            reader='1F04B1->1646F80 evaluates fade pair at+80 (times80/C8 and curves88/D0);1F0509->10ED660 evaluates curve40;1F0535 multiplies,1F0541 writesframe4C',
            proof=[dict(instruction=line,source=base.ref(proof))for proof,line in checks[3:]],shared_357D6_constant_is_not_the_source=True),
        boundary='The64-byte prefix is the actual lifecycle read footprint, not the complete6A48 definition. Three later scalar expression records are preserved separately and independently prove this selected source constant1. No local offset lane or runtime byte is synthesized.')

def work39_opacity_contract(proof):
    return dict(schema=1,policy='SOURCE_WORK39_CONSTANT_CURVES',value=1.0,constant_bits='3F800000',
        source_sequence='80C3D634',source_work=10,source=proof['source'],definition_offset=proof['definition_offset'],
        curve_offsets=[64,136,208],curves=proof['source_scalar_curves'],fade_offsets=[128,200],fade_bits=proof['fade_time_bits'],
        native_reader=proof['frame_opacity']['reader'],native_proof=proof['frame_opacity']['proof'],
        source_flags_bits='00000000',shared_357D6_constant_is_not_the_source=True)

def verify_work39_record(row):
    if row['kind']!=39:return
    path=_project_path(Path(row['source']['path']));b=path.read_bytes();at=row['offset'];proof=row['work39_source_reader'];state=proof['runtime_offset']
    assert base.ref(path)==row['source'] and base.u32(b,at+8)==0
    expected=work39_reader_evidence(path,b,row['work'],at,state)
    assert proof==expected and row['owned_frame_opacity_contract']==work39_opacity_contract(expected)
    assert bytes.fromhex(row['original_work'])==b[at:at+64] and bytes.fromhex(row['original_runtime'])==b[state:state+96]
    assert len(bytes.fromhex(row['original_work']))==64 and len(bytes.fromhex(row['original_runtime']))==96

def plan():
    phases=[];aux=[]
    for phase,wrapper,tag,folder in [('CAST','80C2FA8C','80C3D634',CAST),('HELD','80C2FAAB','80C33606',HELD)]:
        path=folder/(tag+'.bin');b=path.read_bytes();nodes=base.sequence_nodes(b);rt=base.resource(b,16)[1]
        assert tag in{f'{base.u32((folder/(wrapper+".bin")).read_bytes(),a):08X}'for a in base.array((folder/(wrapper+'.bin')).read_bytes(),8,12)}
        for n in nodes:
            if n['group']!='work':continue
            at=n['offset'];kind=b[at+28]
            n.update(kind=kind,flags=f'{base.u32(b,at+8):08X}',configured_delay_range=list(struct.unpack_from('<2f',b,at+12)),configured_duration_range=list(struct.unpack_from('<2f',b,at+20)))
            selected=phase=='HELD'or n['index']<30
            n['initial_cast_or_held_subtree']=selected
            if selected and kind in(23,33,39):
                pointer=base.array(b,rt+0xD0,48)[n['index']]+32;state=pointer+struct.unpack_from('<q',b,pointer)[0]
                work_bytes={23:256,33:304,39:64}[kind];runtime_bytes=96 if kind==39 else 40
                assert at+work_bytes<=len(b) and state+runtime_bytes<=len(b)
                proof=work39_reader_evidence(path,b,n['index'],at,state)if kind==39 else None
                aux.append(dict(sequence=tag,work=n['index'],kind=kind,offset=at,tag=f'{base.u32(b,at+(0x28 if kind==23 else 0x24)):08X}',source=base.ref(path),
                    original_work=b[at:at+work_bytes].hex(),original_runtime=b[state:state+runtime_bytes].hex(),**({'work39_source_reader':proof,'owned_frame_opacity_contract':work39_opacity_contract(proof)}if proof else{})))
        phases.append(dict(mc_phase=phase,wrapper=wrapper,source=base.ref(folder/(wrapper+'.bin')),sequences=[dict(sequence=tag,source=base.ref(path),nodes=nodes)]))
    save(O/'source.json',dict(item=ITEM,format=1,source_version=base.read(base.SK/'source_lock_extended.json')['exe_version'],phases=phases,
        phaseSource={'CAST':{'wrapper':'80C2FA8C','sequence':'80C3D634','initial_subtree':1,'source_work_indices':list(range(30))},'HELD':{'wrapper':'80C2FAAB','sequence':'80C33606','source_work_indices':list(range(7))}},
        ownModel={'held_wrapper':'80C2FAAB','model_parent':'80C3D63B','model':'80C34226','equipped_anchor':'primary_weapon','grip_component':'80C38C27'},
        selection_boundary='The exact item owns C2FA8C; MC uses its source initial CAST subtree and the actual owned held actor. Native host factory admission remains unresolved. C34244 is held, never the thrown attack.',visual_acceptance_passed=False))
    timeline(O,'source.json',ITEM);emitters(O,'source.json',ITEM)
    original=base.read(O/'native_emitters.json');allrows=original['works'];original['works']=[r for r in allrows if r['sequence']=='80C33606'or r['work_index']<30]
    original['excluded_later_state_works']=[r['work_index']for r in allrows if r not in original['works']];save(O/'selected_emitters.json',original)
    particles={p['particle']for r in original['works']for p in r['particles']if p['particle']!='FFFFFFFF'}
    tags(O/'selected_particle_tags.txt',particles);save(O/'auxiliary_edges.json',dict(item=ITEM,works=aux))
    print(dict(phases=2,initial_or_held_particles=len(particles),auxiliary=len(aux)))

def derive():
    rows=[];inputs=set();materials=set();missing=[]
    for tag in (O/'selected_particle_tags.txt').read_text('ascii').split():
        try:path=raw(tag)
        except FileNotFoundError:missing.append(tag);continue
        b=path.read_bytes();assert len(b)==72
        slots=[dict(offset=a,tag=f'{base.u32(b,a):08X}')for a in(0,8,12,20,24)]
        rows.append(dict(particle=tag,source=base.ref(path),program=slots[0]['tag'],raster_material=slots[-1]['tag'],direct_slots=slots))
        inputs.update(r['tag']for r in slots if r['tag']!='FFFFFFFF');materials.update(r['tag']for r in slots[1:]if r['tag']!='FFFFFFFF')
    assert not missing,missing
    own=base.read(S/'model_buffers/complete_model_buffers.json');assert [m['model']for m in own['models']]==['80C34226']
    # MC main-view rigid material path uses source LOD0 stages0/7. All parts and
    # auxiliary passes remain preserved in the model, not relabelled visible.
    model_materials={p['material']for m in own['models']for mesh in m['meshes']for p in mesh['parts']if p['lod']=='MainGeom0'and p['render_stage']in(0,7)}
    assert model_materials=={'80C3421E','80C3421A','80C34220'};materials.update(model_materials);inputs.update(model_materials)
    save(O/'direct_particle_inputs.json',dict(item=ITEM,particles=rows,programs=sorted({r['program']for r in rows}),raster_materials=sorted({r['raster_material']for r in rows}),all_materials=sorted(materials),own_model_materials=sorted(model_materials)))
    known=catalogs();known_cpu={t for _,_,c in known for t in c['CPU']};known_mat={r['material']for _,_,c in known for r in c['stages']}
    tags(O/'input_tags.txt',inputs);tags(O/'material_tags.txt',materials);tags(O/'new_input_tags.txt',inputs-known_cpu-known_mat);tags(O/'new_material_tags.txt',materials-known_mat)
    tags(O/'auxiliary_tags.txt',{r['tag']for r in base.read(O/'auxiliary_edges.json')['works']})
    print(dict(particles=len(rows),CPU=len({r['program']for r in rows}),new_inputs=len(inputs-known_cpu-known_mat),new_materials=len(materials-known_mat)))

def decode():
    rows=[]
    for tag in base.read(O/'direct_particle_inputs.json')['programs']:
        p=raw(tag);j=base.decoder.decode(p.read_bytes());save(O/'cpu'/tag/'decoded.json',j)
        channels=set()
        def walk(v):
            if isinstance(v,dict):
                if v.get('op')=='channel':channels.add(v['key'])
                for a in v.values():walk(a)
            elif isinstance(v,list):
                for a in v:walk(a)
        walk(j);rows.append(dict(CPU=tag,source=base.ref(p),category=p.read_bytes()[0x14E],geometry=p.read_bytes()[0x154],required_channels=sorted(channels)))
    save(O/'CPU_consumers.json',dict(rows=rows));print(dict(decoded=len(rows),modes=sorted({r['geometry']for r in rows})))

def auxiliary():
    rows=[];mats=set();params=set()
    for edge in base.read(O/'auxiliary_edges.json')['works']:
        row=copy.deepcopy(edge);p=raw(row['tag']);b=p.read_bytes();row['original_resource']=b.hex();row['resource_source']=base.ref(p)
        verify_work39_record(row)
        if row['kind']==33:
            v=[f'{base.u32(b,a):08X}'for a in(0xD0,0xE0,0xE8,0xEC)];mats.update(v[:2]);params.update(v[2:])
            row.update(raster=v[0],compute=v[1],shading=v[2],visibility=v[3])
        elif row['kind']==23:
            v=[f'{base.u32(b,a):08X}'for a in(0x40,0x44)];params.update(v);row.update(weight=v[0],effect=v[1])
            # Exact definition consumer: these optional custom materials are
            # absent here; the authored screen parameter output still exists.
            row.update(first_material=f'{base.u32(b,0x34):08X}',second_material=f'{base.u32(b,0x38):08X}')
            mats.update(row[x]for x in('first_material','second_material')if row[x]!='FFFFFFFF')
        elif row['kind']==39:
            main=f'{base.u32(b,0x18):08X}';params.add(main);elements=[]
            for at in base.array(b,0x20,12):
                mat=f'{base.u32(b,at):08X}';parameter=f'{base.u32(b,at+4):08X}';flags=base.u32(b,at+8)
                mats.add(mat);params.add(parameter);elements.append(dict(material=mat,parameters=parameter,flags=flags))
            row.update(main_parameters=main,elements=elements)
        else:raise AssertionError(row['kind'])
        rows.append(row)
    save(O/'auxiliary.json',dict(item=ITEM,works=rows));tags(O/'auxiliary_input_tags.txt',mats|params);tags(O/'auxiliary_material_tags.txt',mats);tags(O/'auxiliary_parameter_tags.txt',params)
    known={r['material']for _,_,cat in catalogs()for r in cat['stages']};tags(O/'new_auxiliary_material_tags.txt',mats-known)
    print(dict(auxiliary=len(rows),materials=len(mats),parameters=len(params),new_materials=len(mats-known)))

def screen_lut_contract():
    """Work23 LUTs are direct Screen fields, not shader-TFX texture refs.

    Keep all source predicates/timing intact. The current actual paid base cast
    reached C3D634/W9/C2F222 and its non-custom colour pass; later declared
    screens are recorded without asserting their gates are selected.
    """
    rows=[]
    for work in base.read(O/'auxiliary.json')['works']:
        if work['kind']!=23:continue
        resource=raw(work['tag']);data=resource.read_bytes()
        assert data.hex()==work['original_resource'] and len(data)==80,work['tag']
        refs=[]
        for at,slot in ((0x2C,'38:1:texture'),(0x30,'38:2:texture')):
            tag=f'{base.u32(data,at):08X}';assert tag!='FFFFFFFF',(work['tag'],at,'Missing selected colour LUT')
            refs.append(dict(source_offset=at,texture=tag,MC_binding=slot))
        rows.append(dict(sequence=work['sequence'],work=work['work'],screen=work['tag'],source=base.ref(resource),
            original80=data.hex(),LUTs=refs,current_basic_cast_observed=work['sequence']=='80C3D634'and work['work']==9,
            source_gates_and_timing_unchanged=True))
    assert [(r['sequence'],r['work'],r['screen'])for r in rows]==[('80C3D634',9,'80C2F222'),('80C3D634',14,'80C2FA76'),('80C3D634',15,'80C2FA77')]
    assert [r['texture']for r in rows[0]['LUTs']]==['80C3A5D5','80C3A4EE']
    contract=dict(schema=1,item=ITEM,policy='ACTUAL_WORK23_SCREEN_DIRECT_LUT_FIELDS_TO_ORIGINAL_COLOUR_PASS',works=rows,
        readers=['NativeSolarMcScreenFrame.collect reads actual Screen+2C/+30 into Effect.firstLut/secondLut',
                 'NativeSolarMcScreenRenderer.colour sourceLuts pass binds 38:1/38:2 and uploads the exact source texture'],
        new_original_texture='80C3A5D5',white_texture_substitution=False,screen_skipped=False,source_visual_bytes_modified=False,
        scope='Direct Screen LUT provider closure only; no source colour/weight/geometry/timing changes and no new conditional screen admission',
        visual_acceptance_passed=False)
    save(O/'screen_lut_contract.json',contract)
    return contract

def held_skin_abi():
    """Prove the selected model's real VS branch, not just its CB size."""
    exported=base.read(S/'model_buffers/complete_model_buffers.json')
    model=next(row for row in exported['models']if row['model']=='80C34226')
    buffers={row['tag']:row for row in exported['buffers']}
    mesh=model['meshes'][0]
    assert mesh['buffers']==[dict(tag=t,role=r)for t,r in[
        ('80C38C09','vertex0'),('80C38C0B','vertex1'),('80C38C0D','indices'),('80C3A649','single_pass_skinning')]]
    def payload(tag):
        row=buffers[tag];path=_project_path(Path(row['payload']));data=path.read_bytes()
        assert len(data)==row['payload_bytes']and hashlib.sha256(data).hexdigest()==row['payload_sha256']
        return path,data
    vb_path,vb=payload('80C38C09');ix_path,ix=payload('80C38C0D');skin_path,skin=payload('80C3A649')
    assert buffers['80C38C09']['stride']==24 and len(vb)==2381*24 and skin==b'\xff'*4
    assert all(struct.unpack_from('<h',vb,at+6)[0]==0 for at in range(0,len(vb),24))
    indices=struct.unpack('<'+'H'*(len(ix)//2),ix);parts=[];selected=[]
    for index,part in enumerate(mesh['parts']):
        if part['lod']!='MainGeom0'or part['render_stage']not in(0,7):continue
        actual=[v for v in indices[part['index_offset']:part['index_offset']+part['index_count']]if v!=0xFFFF]
        assert actual and all(v<2381 and struct.unpack_from('<h',vb,v*24+6)[0]==0 for v in actual)
        parts.append(dict(part=index,material=part['material'],stage=part['render_stage'],index_offset=part['index_offset'],index_count=part['index_count'],non_restart_indices=len(actual),unique_vertices=len(set(actual)),all_position_w_snorm16_zero=True))
        selected.append((index,part['material'],part['render_stage'],len(actual)))
    assert selected==[(0,'80C3421E',0,1520),(6,'80C3421A',7,543),(9,'80C34220',7,1520)]
    stages=base.read(S/'converted_materials/stages.json')['rows'];vertices=[]
    for material,digest in [('80C3421E','b2125e3c0fa292771f6fef8ac943f58b973777828ee1ab7853de7a0375016482'),('80C3421A','7eb9932e1f8252e9c3a53b5b67231b4ee6b90ab96028195ebd96a6c15c6d8b18'),('80C34220','7eb9932e1f8252e9c3a53b5b67231b4ee6b90ab96028195ebd96a6c15c6d8b18')]:
        row=next(v for v in stages if v['material']==material and v['stage']=='Vertex')
        assert row['source_DXBC']['sha256']==digest and row['ABI']['cbuffers']['C_cb1']==24
        ins=[v['source']for v in row['ABI']['original_instructions']]
        for instruction in ('mul r0.x, v0.w, l(0x46fffe33)','ftoi r0.x, r0.x','ige r0.z, r0.y, l(0x00000800)','mov r4.xyz, cb1[r1.x + 8].xyzx'):
            assert instruction in ins,(material,instruction)
        vertices.append(dict(material=material,shader=row['material_stage']['shader'],source_DXBC=row['source_DXBC'],C_cb1_rows=24))
    return dict(policy='EXACT_C34226_SINGLE_BONE0_VS_WITH_ACTUAL_MC_HELD_AFFINE',model='80C34226',vertex0=base.ref(vb_path),indices=base.ref(ix_path),single_pass_skinning=dict(tag='80C3A649',source=base.ref(skin_path),raw_hex=skin.hex(),native_typed_OOB_result='Original out-of-range uint buffer load is zero; this w0 branch does not consume that result'),vertex_stride=24,position_w_snorm16_byte_offset=6,vertex_count=2381,all_position_w_snorm16_zero=True,selected_lod='MainGeom0',selected_parts=parts,source_vertices=vertices,actual_selected_bone=0,source_bone_rows=[8,9,10],original_declared_C_cb1_rows=24,
        selected_branch='SNORM16 POSITION.w is exactly0 -> ftoi(v0.w*0x46FFFE33)=0 -> abs<2048, weighted branch unselected; source matrix indices are3*0+[8,9,10]',
        palette_policy='MC_ACTUAL_FINAL_HELD_SOURCE_AFFINE_TO_BONE0_AFTER_MATRIX_OVERRIDE',palette_rows={'8':['m0','m4','m8','m12'],'9':['m1','m5','m9','m13'],'10':['m2','m6','m10','m14']},native_live_palette_recovered=False,native_skeletal_animation_recovered=False,
        boundary='The selected original VS/skin words are retained. Bone0 receives the same final actual MC held affine already used for source placement; no native live skeleton/palette or additional animated bone is claimed. Material/TFX/decompression/UV source bytes remain unchanged.')

def policy():
    graphs=[];templates=[]
    for tag,folder,keys in [('80C3D63A',CAST,['8B399753','3557489A','6A68789F']),('80C3D646',HELD,['EF64A86A','BBE0B10F','4474A41E'])]:
        p=folder/(tag+'.bin');b=p.read_bytes();g=component(b,tag);graphs.append(g);rt=base.resource(b,16)[1];states=base.array(b,rt+0x50,16)
        for key in keys:
            r=g['channels'][key];at=states[r['index']]
            templates.append(dict(graph=tag,key=key,source=base.ref(p),channel_index=r['index'],channel_offset=r['offset'],state_offset=at,serialized_template_bits=list(struct.unpack_from('<4I',b,at)),
                parent_namespace=[x for x in g['namespace_tables']['parent']if x['target_hash']==key],native_live_writer_recovered=False,template_is_live_initial_state_proof=False))
    data=raw('80C33606').read_bytes();de=base.resource(data,24)[1];rt=base.resource(data,16)[1];a=8072
    defs=base.array(data,de+0x1F8,56);states=base.array(data,rt+0xF0,64);assert len(defs)==len(states)==1
    target=base.u32(data,a+40);key=f'{base.u32(data,defs[target]+48):08X}';assert key=='DB3D4788'
    refs=[base.u32(data,x)for x in base.array(data,a+96,4)];assert refs==[0]
    code=bytes(data[x]for x in base.array(data,a+48,1));constants=[list(struct.unpack_from('<4I',data,x))for x in base.array(data,a+64,16)]
    expression,trace=decode_work2(code,constants,['original_progress_input0','EF64A86A']);assert expression==dict(op='input',key='EF64A86A')
    save(O/'work2.json',dict(channels=[dict(sequence='80C33606',index=0,key=key,definition_offset=defs[0],state_offset=states[0],initial_value_bits=list(struct.unpack_from('<4I',data,states[0]+32)),initial_active_references=base.u32(data,states[0]+48))],
        works=[dict(sequence='80C33606',work=5,offset=a,source=base.ref(raw('80C33606')),raw112=data[a:a+112].hex(),target=target,key=key,expression=expression,bytecode=code.hex(),instructions=trace,bound_keys=['EF64A86A'])]))
    shader=[]
    def inputs(tree):
        found=[]
        def visit(v):
            if isinstance(v,dict):
                if v.get('op')=='input'and v.get('kind')in('object_channel','global_channel'):found.append(v)
                for x in v.values():visit(x)
            elif isinstance(v,list):
                for x in v:visit(x)
        visit(tree);return list({enc(x):x for x in found}.values())
    for folder in ['converted_materials','converted_auxiliary']:
        for row in base.read(S/folder/'stages.json')['rows']:
            v=inputs(row['TFX'])
            if v:shader.append(dict(material=row['material'],stage=row['stage'],inputs=v))
    save(O/'inputs.json',dict(item=ITEM,graphs=graphs,named_resource_templates=templates,CPU=base.read(O/'CPU_consumers.json')['rows'],shader=shader,
        MC_policies={'4474A41E':dict(policy='ACTUAL_REMAINING_SUPER_BUDGET_FRACTION',value='actual MC authoritative super remaining / maximum, broadcast into all four lanes',native_source='C3D646 parent namespace5F6317D5/key3911F2EA',native_parent_producer_recovered=False,claim='MC held-material presentation bridge, not original heat/state semantics'),
            'E729F6E8':'Actual MC viewer-owner relationship, not an inferred source actor category',
            '8B399753':'Native state source unknown; current MC CAST uses initial G1 subtree only, no G10/G20/G18 automatic admission',
            'EF64A86A':'Native parent5F6317D5/key5C6FEDF6 unknown. Work2 copies this input to DB3D4788; do not silently supply zero or equate it to progress',
            'BBE0B10F':'Native held graph parent producer unknown; do not silently supply zero',
            '3557489A':'Native cast parent producer unknown, exact W28 C346D9 reader recorded',
            '6A68789F':'Native cast parent producer unknown, exact W29 C346DB reader recorded'},
        visual_acceptance_passed=False))
    own=base.read(S/'model_buffers/complete_model_buffers.json')['models'][0]
    assert own['model']=='80C34226'
    model_parent=raw('80C3D63B');mp=model_parent.read_bytes();_,at=base.resource(mp,24);assert base.u32(mp,at+0x264)==0x80C34226
    save(O/'held_model.json',dict(item=ITEM,entity='80C2FAAB',model='80C34226',model_parent='80C3D63B',model_reader='Charm EntityModelParent.GetModel -> Reader.Model; latest6D8F serialized model field at definition+0x264',model_reference_offset=at+0x264,model_parent_source=base.ref(model_parent),model_source=base.ref(_project_path(Path(own['original_model']))),
        selected_main_view_stages=[0,7],selected_lod='MainGeom0',original_part_indices=[0,6,9],materials=['80C3421E','80C3421A','80C34220'],work5_selected=False,
        attachment='Current MC same-cast actual TP held-prop matrix with original model/grip/socket transform. Native live factory/locator admission remains unresolved; no fake FP clip.',
        geometry='All30 original model parts and four actual buffers retained; stages3/9/12/23 and other LODs are not extra main-view layers',source_frame=base.read(base.SK/'remaining_actions_mesh_20261012/mesh/converted_run1/hammer_of_sol_source.json'),named_inputs=['4474A41E'],skinned_main_view_abi=held_skin_abi(),visual_acceptance_passed=False))
    save(O/'selection.json',dict(item=ITEM,native_factory_admission_recovered=False,
        current_MC_source_selection={'CAST':'Own C2FA8C ->C3D634 initial G1 subtree; action route owns source141000BF/TPA8FE; no inferred live factory', 'HELD':'Own C2FAAB ->C33606 parallel sequence and C34226 MainGeom0 stage0/7, on actual MC paid super lifetime'},
        source_groups={'C3D634_initial_G1':'No group start/finish/channel predicates in G1 subtree; original authored delays retained','C3D634_G10_G20':'Conditional 8B399753 state input, not admitted automatically','C3D634_G18':'790D7C72 gate, nested under stateG10; not admitted automatically','C33606':'No group start/finish/channel predicates; five source Work4, one original Work2, one Work33 in parallel repeating groups'},
        runtime_executable_without_unknown_named_inputs={'CAST_particle_work_indices':[0,1,2,3,5,6,7,8,11,12,13,16,17,19,20,21,22,23,24,25,27],'HELD_particle_work_indices':[0,1,3,4]},
        unknown_named_input_work_indices={'CAST':[28,29],'HELD':[2,5]},
        original_resources_preserved=True,visual_acceptance_passed=False))
    for tag in(O/'auxiliary_parameter_tags.txt').read_text('ascii').split():
        p=raw(tag);v=parameters(tag,p.parent);v['tag']=tag;save(O/'parameters'/(tag+'.json'),v)
    print(dict(graphs=2,source_named_templates=len(templates),shader_named_stages=len(shader),source_work2=1,held_work5=False))

def routes():
    defs=[];records=[]
    def pose(b,a):return 'pose('+','.join(f'0x{x:08X}'for x in struct.unpack_from('<8I',b,a))+')'
    for tag in ['80C3D634','80C33606']:
        p=raw(tag);b=p.read_bytes();rt=base.resource(b,16)[1];de=base.resource(b,24)[1];cache=rt+0x260
        pp=base.array(b,cache+0x30,32);ff=base.array(b,cache+0x40,2);ee=base.array(b,cache+0x20,32);assert len(pp)==len(ff)
        gg=[];rr=[]
        for a in base.array(b,de+0x230,6):gg.append('new NativeSolarRoutes.Group('+','.join(map(str,[a,*struct.unpack_from('<4BH',b,a)]))+')')
        for a in base.array(b,de+0x240,16):
            kind,start,count,unused,mask=struct.unpack_from('<4BH',b,a);name=base.u32(b,a+8);selector=b[a+12]
            assert kind in(0,1,2,4,9,11,13)and selector==255 and start+count<=len(pp)
            rr.append(f'new NativeSolarRoutes.Route({a},{kind},{start},{count},{mask},0x{name:08X},{selector})')
        values=[','.join(gg),','.join(rr),','.join(pose(b,a)for a in pp),','.join(str(struct.unpack_from('<H',b,a)[0])for a in ff),','.join(pose(b,a)for a in ee)]
        defs.append(f'new NativeSolarRoutes.Definition(0x{tag},'+','.join('List.of('+x+')'for x in values)+')')
        records.append(dict(sequence=tag,source=base.ref(p),groups=[list(struct.unpack_from('<4BH',b,a))for a in base.array(b,de+0x230,6)],route_original16=[b[a:a+16].hex()for a in base.array(b,de+0x240,16)],poses=[list(struct.unpack_from('<8I',b,a))for a in pp],pose_flags=[struct.unpack_from('<H',b,a)[0]for a in ff],external=[list(struct.unpack_from('<8I',b,a))for a in ee]))
    b=raw('80C38C27').read_bytes();e=base.resource(b,24)[1]+0x68;schema,name=struct.unpack_from('<II',b,e+0x40);count,fmt,flags=struct.unpack_from('<iiB',b,e+0x30);sr=[]
    for a in base.array(b,e+0x50,48):
        condition,selector,key,_=struct.unpack_from('<4I',b,a+32);assert condition==selector==0
        sr.append(f'new NativeSolarSockets.Row({a},{condition},{selector},0x{key:08X},{pose(b,a)})')
    socket=f'new NativeSolarSockets.Definition(0x80C38C27,0x{schema:08X},0x{name:08X},new NativeSolarSockets.PoseRequirement({count},{fmt},{flags}),List.of('+','.join(sr)+'))'
    java='''package com.atlanticpho.destiny2mod.client.render;
import java.util.List;
/** Exact own CAST/HELD source route/cache records. Native admission remains separate. */
final class NativeHammerOfSolCastHeldRouteSources {
 private static NativeSolarWork33.Pose pose(int... b){float[]q=new float[4],p=new float[4];for(int i=0;i<4;i++){q[i]=Float.intBitsToFloat(b[i]);p[i]=Float.intBitsToFloat(b[i+4]);}return new NativeSolarWork33.Pose(q,p);}
 static final List<NativeSolarRoutes.Definition> ALL=List.of(%s);
 static final NativeSolarSockets.Definition HELD_SOCKET=%s;
 static NativeSolarRoutes.Definition require(int sequence){return ALL.stream().filter(r->r.sequence()==sequence).findFirst().orElseThrow();}
 private NativeHammerOfSolCastHeldRouteSources(){}
}
'''%(',\n'.join(defs),socket)
    save(S/'stagedJava/NativeHammerOfSolCastHeldRouteSources.java',java);save(O/'routes.json',dict(sequences=records,held_socket_source=base.ref(raw('80C38C27')),held_socket_original=raw('80C38C27').read_bytes().hex()))
    print(dict(route_tables=2,held_socket_rows=len(sr)))

def geometry():
    known=catalogs();known_models={t:r for _,_,c in known for t,r in c['models'].items()};mapping={};proof=[];modes={};segments=[]
    exports=[base.read(S/folder/'complete_model_buffers.json')for folder in ['model_buffers','particle_model_buffers']]
    new_models={r['model']:r for x in exports for r in x['models']}
    with sqlite3.connect((base.SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)as db:
        for row in base.read(O/'direct_particle_inputs.json')['particles']:
            cpu=raw(row['program']).read_bytes();mode=cpu[0x154];modes[row['particle']]=mode
            if mode==1:
                b=raw(row['particle']).read_bytes();h=f'{struct.unpack_from("<Q",b,40)[0]:016X}'
                targets=sorted(set(db.execute('select hash32,class from hash64 where hash64=?',(h,))));assert len(targets)==1 and targets[0][1]==0x80806929
                container=f'{targets[0][0]:08X}';path=S/'particle_containers/raw'/(container+'.bin')
                if not path.exists():path=_project_path(Path('E:/A2/solar_grenade_full_model_headers_20261013_run1/raw'))/(container+'.bin')
                cb=path.read_bytes();rows=base.array(cb,16,4);assert len(rows)==1;model=f'{base.u32(cb,rows[0]):08X}';assert model in new_models or model in known_models
                definition=new_models.get(model)or json.loads(pinned(known_models[model]).read_bytes());mesh=definition['meshes'][0];part=mesh['parts'][0]
                assert part['primitive_type']==3 and part['index_offset']==0
                mapping[row['particle']]=model;proof.append(dict(particle=row['particle'],CPU=row['program'],geometry_offset=0x154,geometry_mode=mode,source=base.ref(raw(row['particle'])),hash64_offset=40,hash64=h,container=container,container_source=base.ref(path),container_model_row=rows[0],model=model,selected_mesh=0,selected_part=0,primitive_type=3,index_count=part['index_count']))
            elif mode==4:
                assert row['particle']=='80C3478A'and row['program']=='80C34782'and row['raster_material']=='80C34785'and cpu[0x14C]==9
                ast=base.read(O/'cpu'/row['program']/'decoded.json');ds=[ast['descriptors'][x]for x in [6,28,29,37]]
                assert ds==[[1,12],[1,16],[1,11],[1,20]]
                stage=next(x for x in base.read(S/'converted_materials/stages.json')['rows']if x['material']=='80C34785'and x['stage']=='Vertex')
                assert stage['source_DXBC']['sha256']=='e0f4e52d626eaa93cc76e99aa3bafee6ff30e73c4a3915b3ebe429de4c7fb006'
                segments.append(dict(particle=row['particle'],CPU=row['program'],source=base.ref(raw(row['program'])),rows=9,descriptors_6_28_29_37=ds,required_t2_row_masks=[15,15,8,15,0,15,15,15,15],source_vertex=stage['source_DXBC'],lowered_vertex=stage['translated_body'],
                    reader='C34785 VS t2 row6.z is used in nativeValue100 for width in addition to row6.xy/w; distinct from Hunter row6 mask11. Row4 is actual adjacency output.'))
            else:assert mode==0,mode
    save(O/'geometry.json',dict(item=ITEM,particle_models=mapping,actual_geometry_modes=modes,source_mesh_bindings=proof,segments=segments,scope='Actual CPU154 geometry mode, not category14E; no quad replacement'))
    print(dict(particle_meshes=len(mapping),own_segment_layouts=len(segments)))

def stage(verify=False,install=False):
    known=catalogs();used=set();files={};out=S/'runtime_assets'/PREFIX
    for row in base.read(O/'auxiliary.json')['works']:verify_work39_record(row)
    def provided(kind,tag):
        for index,(_,_,c)in enumerate(known):
            if any(r['tag']==tag for r in c[kind])if kind=='particles'else tag in c[kind]:used.add(index);return True
        return False
    def store(name,data):
        if isinstance(data,str):data=data.encode('utf8')
        name=name.lower()
        # Revision2 changes only the held ABI contract. Preserve every original
        # payload and descriptor path instead of copying an immutable source1.
        for prefix in (WORK39_PREFIX,PREVIOUS_PREFIX,ORIGINAL_PREFIX):
            original=P/prefix/name
            if name!='catalog.json'and original.is_file()and original.read_bytes()==data:
                return dict(resource='destiny2mod:'+prefix+name,bytes=len(data),sha256=hashlib.sha256(data).hexdigest())
        files[name]=data;return dict(resource='destiny2mod:'+PREFIX+name,bytes=len(data),sha256=hashlib.sha256(data).hexdigest())
    stages=[]
    for folder in ['converted_materials','converted_auxiliary']:
        conversion=base.read(S/folder/'stages.json');assert not conversion['errors']and conversion['stage_count']==conversion['converted']
        for row in conversion['rows']:
            existing=False
            for index,(_,_,c)in enumerate(known):
                match=next((r for r in c['stages']if r['material']==row['material']and r['stage']==row['stage']),None)
                if match:
                    assert match['source_DXBC']['sha256']==row['source_DXBC']['sha256'];used.add(index);existing=True;break
            if existing:continue
            stages.append(dict(material=row['material'],stage=row['stage'],material_stage=row['material_stage'],TFX=row['TFX'],ABI=row['ABI'],original_metadata=row['original_metadata'],source_DXBC=row['source_DXBC'],body_sha256=row['translated_body']['sha256'],exact_material_bits_present=True,
                wrapper=store(f'shader/{row["material"]}_{row["stage"]}.glsl',_project_path(Path(row['wrapper']['path'])).read_bytes())))
    direct=base.read(O/'direct_particle_inputs.json');cpus={};particles=[]
    for tag in direct['programs']:
        if provided('CPU',tag):continue
        b=raw(tag).read_bytes();ast=(O/'cpu'/tag/'decoded.json').read_bytes();assert json.loads(ast)['source_sha256']==hashlib.sha256(b).hexdigest()
        cpus[tag]=dict(source=store(f'cpu/{tag}.bin',b),AST=store(f'cpu/{tag}.json',ast))
    for row in direct['particles']:
        if provided('particles',row['particle']):continue
        particles.append(dict(tag=row['particle'],source=store(f'particle/{row["particle"]}.bin',raw(row['particle']).read_bytes()),slots={str(x['offset']):x['tag']for x in row['direct_slots']}))
    # A direct particle slot can refer to an existing material which did not
    # need conversion. Record only the providers actually consumed here.
    local_materials={r['material']for r in stages}
    for row in direct['particles']:
        for slot in row['direct_slots'][1:]:
            if slot['tag']=='FFFFFFFF'or slot['tag']in local_materials:continue
            matched=False
            for index,(_,_,c)in enumerate(known):
                if any(r['material']==slot['tag']for r in c['stages']):used.add(index);matched=True;break
            assert matched,('actual material absent',row['particle'],slot['tag'])
    params={}
    for path in (O/'parameters').glob('*.json'):
        tag=path.stem
        if not provided('parameters',tag):params[tag]=store(f'parameter/{tag}.json',path.read_bytes())
    screen_luts=screen_lut_contract()
    for key,file in [('source_contract','source.json'),('timeline','native_timeline_v2.json'),('emitters','selected_emitters.json'),('selection','selection.json'),('inputs','inputs.json'),('auxiliary','auxiliary.json'),('geometry','geometry.json'),('work2','work2.json'),('routes','routes.json'),('held_model','held_model.json'),('screen_lut_contract','screen_lut_contract.json')]:
        params['hammer_of_sol_cast_held_'+key]=store('parameter/'+key+'.json',(O/file).read_bytes())
    models={};buffers={}
    for folder in ['model_buffers','particle_model_buffers']:
        exp=base.read(S/folder/'complete_model_buffers.json')
        for row in exp['models']:
            if provided('models',row['model']):continue
            d=copy.deepcopy(row);b=_project_path(Path(d['original_model'])).read_bytes();assert hashlib.sha256(b).hexdigest()==d['model_sha256']
            d.update(source=store('model/'+d['model']+'_source.bin',b),source_model_scale=list(struct.unpack_from('<4f',b,80)),source_model_translation=list(struct.unpack_from('<4f',b,96)),source_UV_transform=list(struct.unpack_from('<4f',b,112)))
            models[d['model']]=store('model/'+d['model']+'.json',enc(d))
        for row in exp['buffers']:
            if provided('model_buffers',row['tag']):continue
            head=_project_path(Path(row['header'])).read_bytes();payload=_project_path(Path(row['payload'])).read_bytes();assert hashlib.sha256(head).hexdigest()==row['header_sha256']and hashlib.sha256(payload).hexdigest()==row['payload_sha256']
            buffers[row['tag']]=dict(stride=row['stride']or 0,header=store('model_buffer/'+row['tag']+'_header.bin',head),payload=store('model_buffer/'+row['tag']+'_payload.bin',payload))
    for tag in base.read(O/'geometry.json')['particle_models'].values():
        if tag not in models:assert provided('models',tag)
    textures={}
    for r in base.read(O/'texture_needs.json')['all']:assert provided('textures',r),('Selected shader texture absent',r)
    needed={ref['texture']for work in screen_luts['works']for ref in work['LUTs']}
    texture_source=S/'screen_lut_run1/upload/report.json';exported=base.read(texture_source)
    assert [r['tag']for r in exported['rows']]==['80C3A5D5'],('Only the actual missing direct LUT is extracted',texture_source)
    new_textures={r['tag']:r for r in exported['rows']}
    for tag in sorted(needed):
        if provided('textures',tag):continue
        row=copy.deepcopy(new_textures[tag]);header=_project_path(Path(row['source_header']['path'])).read_bytes();original=_project_path(Path(row['original_native_payload']['path'])).read_bytes();upload=_project_path(Path(row['upload_payload']['path'])).read_bytes()
        assert len(header)==row['source_header']['bytes']and hashlib.sha256(header).hexdigest()==row['source_header']['sha256']
        assert len(original)==row['original_native_payload']['bytes']and hashlib.sha256(original).hexdigest()==row['original_native_payload']['sha256']
        assert len(upload)==row['upload_payload']['bytes']and hashlib.sha256(upload).hexdigest()==row['upload_payload']['sha256']
        assert row['all_original_mips_preserved']and not row['generated_mips']and row['no_vertical_flip']
        row['source_header_payload']=store(f'texture/{tag}_header.bin',header)
        row['upload_payload']=store(f'texture/{tag}.bin',upload);textures[tag]=row
    # The explicit finite source subset never requests other states' models,
    # CPU programs or auxiliary resources merely because their nodes coexist.
    deps={known[i][0]:known[i][1]for i in sorted(used)}
    cat=dict(item=ITEM,format=1,stages=stages,CPU=cpus,particles=particles,parameters=params,textures=textures,models=models,model_buffers=buffers,skeletons={},scene={},dependencies=deps,
        source_only=True,runtime_admitted=True,whole_skill_test_allowed=False,visual_acceptance_passed=False,
        scope='Own Hammer of Sol initial cast and actual held actor. Native factory/live named-input producers remain individually identified; current MC paid super lifecycle supplies explicit adapters. No attack/contact borrowing.')
    content=enc(cat);store('catalog.json',content)
    for name,value in files.items():
        path=out/name
        if verify:assert path.read_bytes()==value,name
        elif path.exists():assert path.read_bytes()==value,('Preserve immutable bundle',path)
        else:path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(value)
    sha=hashlib.sha256(content.encode('utf8')).hexdigest()
    pin='''package com.atlanticpho.destiny2mod.client.render;
/** Own CAST/HELD source resources; MC runtime admission is not visual acceptance. */
final class NativeHammerOfSolCastHeldSourceAssetPins {
 static final String CATALOG="destiny2mod:%scatalog.json";
 static final String SHA256="%s";
 static final boolean RUNTIME_ADMITTED=true;
 private NativeHammerOfSolCastHeldSourceAssetPins(){}
}
'''%(PREFIX,sha)
    save(S/'stagedJava/NativeHammerOfSolCastHeldSourceAssetPins.java',pin)
    receipt=dict(item=ITEM,catalog_sha256=sha,files=len(files),stages=len(stages),CPU=len(cpus),particles=len(particles),models=len(models),buffers=len(buffers),parameters=len(params),dependencies=deps,source_bundle=str(out),visual_acceptance_passed=False,tool=base.ref(__file__))
    save(S/'bundle_receipt.json',receipt)
    if install:
        dest=P/PREFIX
        for name,value in files.items():
            path=dest/name
            if path.exists():assert path.read_bytes()==value,('Preserve production bundle',path)
            else:path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(value)
        # Runtime classes are independently maintained after initial staging.
        # This generator owns only its typed route table and exact asset pin.
        for filename in ('NativeHammerOfSolCastHeldRouteSources.java','NativeHammerOfSolCastHeldSourceAssetPins.java'):
            file=S/'stagedJava'/filename
            dest=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'/file.name)
            if file.name=='NativeHammerOfSolCastHeldSourceAssetPins.java':dest.write_bytes(file.read_bytes())
            elif dest.exists():assert dest.read_bytes()==file.read_bytes(),('Preserve shared/parallel production Java',dest)
            else:dest.write_bytes(file.read_bytes())
    print(receipt)

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('action',choices=['plan','derive','decode','auxiliary','policy','routes','geometry','stage','camera-relative']);p.add_argument('--verify',action='store_true');p.add_argument('--install',action='store_true');a=p.parse_args()
    if a.action=='camera-relative':
        # Revisions1..4 remain immutable. This separately bounded generator
        # copies their actual descriptors and revises only the MC held ABI.
        if a.install:raise ValueError('Use the reviewed exact CastHeld5 batch installer so the strict consumer and pin change together')
        from prepare_hammer_of_sol_camera_relative import export,HERE
        export(HERE/'runtime_final/source_run5')
    elif a.action=='stage':stage(a.verify,a.install)
    else:globals()[a.action]()
if __name__=='__main__':main()
