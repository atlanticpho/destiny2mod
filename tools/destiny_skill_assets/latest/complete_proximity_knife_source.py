"""Selected Proximity Knife source staging; no engine execution or acceptance.

Dependency order is explicit. Later families can never become accidental
dependencies through a glob of Java pins. Original resources are immutable.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,copy,hashlib,json,re,sqlite3,struct
from pathlib import Path
import prepare_proximity_knife_source as p
from hud_transition import decode_scalar_curve
from prepare_throwing_hammer_source import parameters

S=p.SOURCE; ROOT=p.base.ROOT; O=S/'stage2'; J=S/'stagedJava'
PREFIX='native_skills/proximity_knife_full/source_run4/'
OUTPUT=S/'runtime_assets_run4'/PREFIX
KNOWN=['Solar','Thermite','Fusion','Incendiary','Firebolt','Healing','Tripmine','Swarm','ThrowingHammer','HammerStrike','Barricade','SolarWarlockMelee']
def enc(x):return json.dumps(x,ensure_ascii=False,indent=2,allow_nan=False)+'\n'
def save(path,value):path.parent.mkdir(parents=True,exist_ok=True);path.write_text(value if isinstance(value,str)else enc(value),'utf8')
def pose(b,a):return 'pose('+','.join('0x%08X'%x for x in struct.unpack_from('<8I',b,a))+')'

def routes():
    defs=[];source=json.loads((O/'proximity_knife_source.json').read_text('utf8'))
    for phase in source['phases']:
        for row in phase['sequences']:
            b=p.raw(row['sequence']).read_bytes();rt=p.base.resource(b,16)[1];de=p.base.resource(b,24)[1];cache=rt+0x260
            ps=p.base.array(b,cache+0x30,32);ff=p.base.array(b,cache+0x40,2);ee=p.base.array(b,cache+0x20,32);assert len(ps)==len(ff)
            gg=[];rr=[]
            for a in p.base.array(b,de+0x230,6):gg.append('new NativeSolarRoutes.Group('+','.join(map(str,[a,*struct.unpack_from('<4BH',b,a)]))+')')
            for a in p.base.array(b,de+0x240,16):
                kind,start,count,unused,mask=struct.unpack_from('<4BH',b,a);name=p.base.u32(b,a+8);sel=b[a+12]
                assert kind in(0,1,2,3,4,9)and sel==255 and start+count<=len(ps)
                rr.append(f'new NativeSolarRoutes.Route({a},{kind},{start},{count},{mask},0x{name:08X},{sel})')
            vals=[','.join(gg),','.join(rr),','.join(pose(b,a)for a in ps),','.join(str(struct.unpack_from('<H',b,a)[0])for a in ff),','.join(pose(b,a)for a in ee)]
            defs.append(f'new NativeSolarRoutes.Definition(0x{row["sequence"]},'+','.join('List.of('+v+')'for v in vals)+')')
    b=p.raw('80C34648').read_bytes();e=p.base.resource(b,24)[1]+0x68;schema,name=struct.unpack_from('<II',b,e+0x40);assert schema==0x808081A9
    count,fmt,flags=struct.unpack_from('<iiB',b,e+0x30);rows=[]
    for a in p.base.array(b,e+0x50,48):
        condition,selector,key,_=struct.unpack_from('<4I',b,a+32);assert condition==0 and selector==0
        rows.append(f'new NativeSolarSockets.Row({a},{condition},{selector},0x{key:08X},{pose(b,a)})')
    socket=f'new NativeSolarSockets.Definition(0x80C34648,0x{schema:08X},0x{name:08X},new NativeSolarSockets.PoseRequirement({count},{fmt},{flags}),List.of('+','.join(rows)+'))'
    text='''package com.atlanticpho.destiny2mod.client.render;
import java.util.List;
/** Exact selected source route/cache and819C records; generated, not guessed joints. */
final class NativeProximityKnifeRouteSources {
 private static NativeSolarWork33.Pose pose(int... b){float[]q=new float[4],p=new float[4];for(int i=0;i<4;i++){q[i]=Float.intBitsToFloat(b[i]);p[i]=Float.intBitsToFloat(b[i+4]);}return new NativeSolarWork33.Pose(q,p);}
 static final List<NativeSolarRoutes.Definition> ALL=List.of(%s);
 static final NativeSolarSockets.Definition SOCKET=%s;
 static NativeSolarRoutes.Definition require(int sequence){return ALL.stream().filter(r->r.sequence()==sequence).findFirst().orElseThrow();}
 private NativeProximityKnifeRouteSources(){}
}
'''%(',\n'.join(defs),socket)
    save(J/'NativeProximityKnifeRouteSources.java',text)
    work=p.raw('80C3E532').read_bytes();a=next(n['offset']for n in p.base.sequence_nodes(work)if n['group']=='work'and work[n['offset']+28]==5)
    curve=decode_scalar_curve(work,a+0x50,'latest',input_names=['age','bound']);assert curve['expression']==dict(op='constant',value=[1.,1.,1.,1.])
    assert not p.base.array(work,a+0x90,16)and not p.base.array(work,a+0xd8,16)
    save(O/'work5.json',dict(sequence='80C3E532',work=4,offset=a,strength=curve,source=p.base.ref(p.raw('80C3E532')),zero_envelope_counts=True,override='80C37232',additional_stage7='80C3722D'))
    print(dict(routes=len(defs),socket_rows=len(rows),work5_strength=1))

def stage(verify=False):
    assets=_project_path(ROOT/'src/main/resources/assets/destiny2mod');prefix=PREFIX;out=OUTPUT;known=[];pins=[];used=set()
    for family in KNOWN:
        pin=_project_path(ROOT/f'src/main/java/com/atlanticpho/destiny2mod/client/render/Native{family}SourceAssetPins.java')
        if not pin.exists():raise FileNotFoundError(pin)
        text=pin.read_text('utf8');loc=re.search(r'CATALOG\s*=\s*"destiny2mod:([^\"]+)"',text).group(1);sha=re.search(r'SHA256\s*=\s*"([0-9a-f]{64})"',text).group(1)
        b=(assets/loc).read_bytes();assert hashlib.sha256(b).hexdigest()==sha;known.append(json.loads(b));pins.append((pin.stem,sha))
    def provided(kind,tag):
        for i,c in enumerate(known):
            if (any(r['tag']==tag for r in c[kind])if kind=='particles'else tag in c[kind]):used.add(i);return True
        return False
    files={}
    def store(name,b):
        if isinstance(b,str):b=b.encode('utf8')
        name=name.lower();files[name]=b;return dict(resource='destiny2mod:'+prefix+name,bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
    stages=[];seen={(r['material'],r['stage'])for c in known for r in c['stages']}
    for folder in ['converted_materials','converted_additional_materials','converted_complete_aux_materials_run2']:
        c=json.loads((S/f'{folder}/stages.json').read_text('utf8'));assert not c['errors']and c['converted']==c['stage_count']
        for r in c['rows']:
            if folder=='converted_complete_aux_materials_run2'and r['material']not in{'80C34643','80C34645'}:continue # C33BCE's Trick/Weighted light branches are not selected by Prox.
            key=(r['material'],r['stage'])
            if key in seen:
                for i,k in enumerate(known):
                    if any((x['material'],x['stage'])==key for x in k['stages']):used.add(i);break
                continue
            seen.add(key);stages.append(dict(material=r['material'],stage=r['stage'],material_stage=r['material_stage'],TFX=r['TFX'],ABI=r['ABI'],original_metadata=r['original_metadata'],source_DXBC=r['source_DXBC'],body_sha256=r['translated_body']['sha256'],exact_material_bits_present=True,wrapper=store(f'shader/{r["material"]}_{r["stage"]}.glsl',_project_path(Path(r['wrapper']['path'])).read_bytes())))
    direct=json.loads((O/'direct_particle_inputs.json').read_text('utf8'));cpus={};particles=[]
    for tag in direct['programs']:
        if provided('CPU',tag):continue
        b=p.raw(tag).read_bytes();ast=(S/'stage1/cpu'/tag/'decoded.json').read_bytes();assert json.loads(ast)['source_sha256']==hashlib.sha256(b).hexdigest()
        cpus[tag]=dict(source=store(f'cpu/{tag}.bin',b),AST=store(f'cpu/{tag}.json',ast))
    for row in direct['particles']:
        if provided('particles',row['particle']):continue
        particles.append(dict(tag=row['particle'],source=store(f'particle/{row["particle"]}.bin',_project_path(Path(row['source']['path'])).read_bytes()),slots={str(x['offset']):x['tag']for x in row['direct_slots']}))
    params={};aux=[];seenp={k for c in known for k in c['parameters']}
    def parameter(tag):
        if provided('parameters',tag)or tag in params:return
        path=S/'stage1/parameters'/(tag+'.json')
        if path.exists():v=json.loads(path.read_text('utf8'))
        else:v=parameters(tag,p.raw(tag).parent)
        v['tag']=tag;params[tag]=store('parameter/'+tag+'.json',enc(v))
    for row in json.loads((O/'auxiliary_edges.json').read_text('utf8')):
        b=_project_path(Path(row['source']['path'])).read_bytes();a=row['offset'];kind=row['kind'];r=p.raw(row['tag']).read_bytes();v=dict(row,selected_for_proximity_base=row['sequence']!='80C33BCE',selection_status='declared_only_Trick_or_Weighted_gate_false'if row['sequence']=='80C33BCE'else'base_selected',original_work=b[a:a+(304 if kind==33 else 256 if kind==23 else 248)].hex(),original_resource=r.hex())
        if kind==39:
            at=row['runtime_offset'];v.update(original_runtime=b[at:at+96].hex(),selected_resource_element_count=len(p.base.array(r,0x20,12)),main_parameters=f'{p.base.u32(r,0x18):08X}',elements=[dict(zip(('material','parameters','flags'),struct.unpack_from('<3I',r,z)))for z in p.base.array(r,0x20,12)])
            tags=[v['main_parameters']]+[f'{x["parameters"]:08X}'for x in v['elements']]
        else:tags=[f'{p.base.u32(r,z):08X}'for z in((0xe8,0xec)if kind==33 else(0x40,0x44))]
        aux.append(v)
        for tag in tags:parameter(tag)
    parameter('80C3A7A6')
    params['proximity_knife_auxiliary']=store('parameter/auxiliary.json',enc(dict(item=p.ITEM,works=aux)))
    target=p.raw('80A5B717').read_bytes();target_offset=0x1638;assert target[target_offset+28]==5 and p.base.u32(target,target_offset+0x24)==0x80C3A6F6
    strength=decode_scalar_curve(target,target_offset+0x50,'latest',input_names=['age','bound']);assert strength['expression']==dict(op='constant',value=[1.,1.,1.,1.])
    assert not p.base.array(target,target_offset+0x90,16)and not p.base.array(target,target_offset+0xD8,16)
    override=p.raw('80C3A6F6').read_bytes();assert len(override)==196 and struct.unpack_from('<24h',override,0x10)[7]==0 and p.base.u32(override,p.base.array(override,0x70,4)[0])==0x80C3A6F1
    params['proximity_knife_target_work5']=store('parameter/target_work5.json',enc(dict(sequence='80A5B717',work=3,offset=target_offset,override='80C3A6F6',additional_stage7='80C3A6F1',original_work=target[target_offset:target_offset+528].hex(),original_override=override.hex(),strength=strength,source=p.base.ref(p.raw('80A5B717')),override_source=p.base.ref(p.raw('80C3A6F6')),source_timer_expression_constant=-1,source_timer_getter_initial_recovered=False,MC_target_response_window_seconds=5,original_stop_producer_recovered=False)))
    for name,path in [('timeline',O/'native_timeline_v2.json'),('emitters',O/'native_emitters.json'),('source_contract',O/'proximity_knife_source.json'),('policy',S/'stage1/proximity_policy.json'),('work5',O/'work5.json')]:params['proximity_knife_'+name]=store('parameter/'+name+'.json',path.read_bytes())
    params['proximity_knife_inputs']=store('parameter/inputs.json',enc(dict(
        source_inputs_recovered=False,
        MC_inputs={'19C4F9C0':dict(policy='MC_UNMODIFIED_ZERO',value=0,unknown='live875C parent producer; affects source trail colour and size'),
            '69420EF1':dict(policy='MC_ACTUAL_CARRIER_SPEED_DIVIDED_BY_PROFILE_SPEED',reader='BDAF80 source vector length/190 or198',unknown='native denominator writers and original vector provider'),
            'C4173DA8':dict(policy='MC_ACTUAL_TRIGGER_COUNTER_RATIO',reader='BDE240 target104/108',source_threshold_bits='3ECCCCCD'),
            '9EAFCBCF':dict(policy='MC_VIEWER_OWNER_RELATION',unknown='A5B716 parent import live producer'),
            '23F78DB7':dict(policy='MC_ACCEPTED_RESPONSE_ACTIVE_ONE',value=1,unknown='A5B716 parent import live producer'),
            '8A4DE2D7':dict(policy='MC_AUDIO_UNAVAILABLE_ZERO',value=0,unknown='A5B716 parent import live producer'),
            '414428AF':dict(policy='MC_TARGET_RESPONSE_REMAINING_SECONDS',value='max(0,MC_target_response_window_seconds-actual_MC_response_age)',reader='A5B712/C3A792 selector10 -> B80960 reads u64 A0 ->seconds and returnsB1',source_expression_literal=-1,unknown='B11F start/messagewriter timing and native stop producer; expression is not getter output or a native5s entity lifetime')},
        MC_arm_ticks=8,MC_trap_ticks=200,source14='only target110 writer closed, termination reader unknown; not used as lifetime',
        MC_query_scale=1,source_query_scale_producer='99B1D826 ->C3A7CA/875C live writer unknown',
        MC_target_child_selection='Only actual server-authorized hostile Living recipients; explicit relation/actor-bit/authority bridge for native selector144; never unconditional origin child',
        MC_target_surface='vanilla actor has no819C sockets or native9436 material provider; original absent socket fallback is retained; no invented original bone or native actor kind',
        MC_target_response_window_seconds=5,original_target_stop_producer_recovered=False,
        visual_acceptance_passed=False)))
    geometry=json.loads((O/'geometry_mode1.json').read_text('utf8'))
    assert geometry['particle_models']=={'80C33B7D':'80D8A0B6','80C33F35':'80D8A0B6'}
    with sqlite3.connect((p.base.SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)as db:
        for binding in geometry['source_bindings']:
            particle=p.raw(binding['particle']).read_bytes();h64=f'{struct.unpack_from("<Q",particle,40)[0]:016X}'
            assert h64==binding['model_hash64']
            assert db.execute('select hash32,class from hash64 where hash64=?',(h64,)).fetchall()==[(int(binding['model_container'],16),0x80806929)]
            ref=binding['container_source'];container=_project_path(Path(ref['path'])).read_bytes();assert len(container)==ref['bytes']and hashlib.sha256(container).hexdigest()==ref['sha256']
            rows=p.base.array(container,16,4);assert rows==[binding['model_entry_offset']]
            assert f'{struct.unpack_from("<I",container,rows[0])[0]:08X}'==binding['model']==geometry['particle_models'][binding['particle']]
    assert all(provided('models',tag)for tag in set(geometry['particle_models'].values()))
    params['proximity_knife_geometry']=store('parameter/geometry.json',enc(geometry))
    models={};buffers={};exp=json.loads((S/'model_buffers/complete_model_buffers.json').read_text('utf8'))
    for row in exp['models']:
        r=copy.deepcopy(row);b=_project_path(Path(r['original_model'])).read_bytes();assert hashlib.sha256(b).hexdigest()==r['model_sha256'];r.update(source_model_scale=list(struct.unpack_from('<4f',b,80)),source_model_translation=list(struct.unpack_from('<4f',b,96)),source_UV_transform=list(struct.unpack_from('<4f',b,112)));models[r['model']]=store('model/'+r['model']+'.json',enc(r))
    for row in exp['buffers']:
        if provided('model_buffers',row['tag']):continue
        h=_project_path(Path(row['header'])).read_bytes();b=_project_path(Path(row['payload'])).read_bytes();assert hashlib.sha256(h).hexdigest()==row['header_sha256']and hashlib.sha256(b).hexdigest()==row['payload_sha256'];buffers[row['tag']]=dict(stride=row['stride']or 0,header=store('model_buffer/'+row['tag']+'_header.bin',h),payload=store('model_buffer/'+row['tag']+'_payload.bin',b))
    textures={}
    texture_rows=[]
    for folder in ['texture_upload','complete_aux_texture_upload']:texture_rows.extend(json.loads((S/folder/'report.json').read_text('utf8'))['rows'])
    for row in texture_rows:
        if row['tag']in textures:continue
        if provided('textures',row['tag']):continue
        r=copy.deepcopy(row);r['upload_payload']=store('texture/'+r['tag']+'.bin',_project_path(Path(r['upload_payload']['path'])).read_bytes());textures[r['tag']]=r
    deps={pins[i][0]:pins[i][1]for i in sorted(used)}
    cat=dict(item=p.ITEM,format=1,stages=stages,CPU=cpus,particles=particles,parameters=params,textures=textures,models=models,model_buffers=buffers,skeletons={},scene={},dependencies=deps,source_only=True,runtime_admitted=False,whole_skill_test_allowed=False,scope='Selected C3464B and C35272; true source convex query and .4f trigger; explicit MC arm/lifetime, actor mapping, parent inputs, world scale and damage policies; conditional target response is never an unconditional origin blast')
    raw=enc(cat);store('catalog.json',raw)
    if out.exists()and not verify:raise FileExistsError(out)
    for name,b in files.items():
        path=out/name
        if verify:assert path.read_bytes()==b,name
        else:path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(b)
    if verify:assert {z.relative_to(out).as_posix()for z in out.rglob('*')if z.is_file()}==set(files)
    sha=hashlib.sha256(raw.encode('utf8')).hexdigest();save(J/'NativeProximityKnifeSourceAssetPins.java',f'''package com.atlanticpho.destiny2mod.client.render;
/** Selected source assets; runtime admission is not visual acceptance. */
final class NativeProximityKnifeSourceAssetPins {{
 static final String CATALOG="destiny2mod:{prefix}catalog.json";
 static final String SHA256="{sha}";
 static final boolean RUNTIME_ADMITTED=true;
 private NativeProximityKnifeSourceAssetPins(){{}}
}}
''');print(dict(files=len(files),stages=len(stages),CPU=len(cpus),particles=len(particles),textures=len(textures),SHA256=sha))

if __name__=='__main__':
    a=argparse.ArgumentParser(description=__doc__);a.add_argument('action',choices=('routes','stage','verify'));x=a.parse_args();J.mkdir(parents=True,exist_ok=True)
    (routes if x.action=='routes'else lambda:stage(x.action=='verify'))()
