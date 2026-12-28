"""Close Blade's selected native absent-interface branch and its original FX.

The MC adapter has no D2 controller744 or AF E420 input receiver. Original
427100 returns true and112F3F0 returns0 on those absent branches;1131EF0
therefore selects mode0. Wrapper918C bindings select B1A/B1B/B20, while the
four other mode triples remain source definitions and are never all started.
"""
from __future__ import annotations
import argparse, hashlib, json, struct, sys
import copy,re
from pathlib import Path
ROOT=Path(__file__).resolve().parents[3]
sys.path[:0]=[str(ROOT/'tools/weapon_pipeline')]
from source_fire_effects import sequence_nodes
from trace_player import resource,array
from prepare_thermite_continuation import timeline,emitters

def save(path,value):
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(json.dumps(value,ensure_ascii=False,indent=2,allow_nan=False)+'\n',encoding='utf8')
def declarations(root):
    root=Path(root);out=root/'blade-prepared-v2';out.mkdir(exist_ok=True)
    phases=[]
    for phase,tag,folder in [('action','80C38B1A','blade-owned-sequences'),('stop','80C38B1B','blade-default-fx-inputs'),('end','80C38B20','blade-default-fx-inputs'),('flight','80C38B6D','blade-flight-components'),('contact','80C38B7D','blade-flight-contact-fx')]:
        path=root/folder/'raw'/(tag+'.bin');data=path.read_bytes();nodes=sequence_nodes(data)
        for n in nodes:
            if n['group']=='work':
                at=n['offset'];n.update(kind=data[at+28],flags='%08X'%struct.unpack_from('<I',data,at+8)[0],configured_delay_range=list(struct.unpack_from('<2f',data,at+12)),configured_duration_range=list(struct.unpack_from('<2f',data,at+20)))
        phases.append(dict(mc_phase=phase,sequences=[dict(sequence=tag,source=dict(path=str(path),bytes=len(data),sha256=hashlib.sha256(data).hexdigest()),nodes=nodes)]))
    save(out/'source.json',dict(phases=phases))
    save(out/'graph.json',json.loads((root/'blade-prepared/graph.json').read_text(encoding='utf8')))
    timeline(out,'source.json',375052471);emitters(out,'source.json',375052471)
    timelines=json.loads((out/'native_timeline_v2.json').read_text())
    print([(s['sequence'],s['bound_keys'],[(g['index'],g['kind'],g['start_predicate'],g['finish_predicate'],g['channel_gate'])for g in s['groups']])for s in timelines['sequences']])

def stage(root):
    from stage_solar_grenade_light_inputs import parameters
    from hud_transition import decode_scalar_curve
    root=Path(root);prepared=root/'blade-prepared-v2';assets=ROOT/'src/main/resources/assets/destiny2mod';java=ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'
    prefix='native_skills/hunter_blade_fx/source_run1/';out=assets/prefix;files={}
    def raw(tag):
        paths=list(root.glob('*/raw/'+tag+'.bin'));assert paths,tag
        values={p.read_bytes()for p in paths};assert len(values)==1,('Current source mismatch',tag)
        return paths[0]
    def enc(v):return (json.dumps(v,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode()
    def store(name,data):
        name=name.lower();files[name]=data
        return dict(resource='destiny2mod:'+prefix+name,bytes=len(data),sha256=hashlib.sha256(data).hexdigest())
    catalogs=[];pins=[]
    reader=(java/'NativeSolarSourceAssets.java').read_text(encoding='utf8')
    for name in sorted(set(re.findall(r'(Native\w+)\.CATALOG',reader))):
        p=java/(name+'.java')
        if not p.exists() or name=='NativeBladeBarrageFxSourceAssetPins':continue
        text=p.read_text(encoding='utf8')
        if re.search(r'RUNTIME_ADMITTED\s*=\s*false',text):continue
        location=re.search(r'CATALOG\s*=\s*"destiny2mod:([^\"]+)"',text);sha=re.search(r'(?:CATALOG_)?SHA256\s*=\s*"([0-9a-f]{64})"',text)
        if not location or not sha:continue
        path=assets/location.group(1);data=path.read_bytes();assert hashlib.sha256(data).hexdigest()==sha.group(1),name
        catalogs.append(json.loads(data));pins.append(dict(owner=name,resource='destiny2mod:'+location.group(1),bytes=len(data),sha256=sha.group(1)))
    def known(section,tag):
        for i,c in enumerate(catalogs):
            if section=='stages':
                row=next((r for r in c.get(section,[])if(r['material'],r['stage'])==tag),None)
            elif section=='particles':row=next((r for r in c.get(section,[])if r['tag']==tag),None)
            else:row=c.get(section,{}).get(tag)
            if row is not None:return i,row
        return None
    manifest=json.loads((prepared/'source.json').read_text())
    sequences=[(r['sequence'],Path(r['source']['path']))for p in manifest['phases']for r in p['sequences']]
    light_dependencies=[]
    for sequence,path in sequences:
        data=path.read_bytes()
        for node in sequence_nodes(data):
            if node['group']!='work' or data[node['offset']+28]!=33:continue
            tag='%08X'%struct.unpack_from('<I',data,node['offset']+0x24)[0];light=raw(tag).read_bytes()
            refs={name:'%08X'%struct.unpack_from('<I',light,offset)[0]
                  for name,offset in [('raster',0xD0),('compute',0xE0),('shading',0xE8),('visibility',0xEC)]}
            light_dependencies.append(dict(sequence=sequence,work=node['index'],light=tag,**refs))
    shared=[];stages=[];converted_stages={}
    for folder in ['blade-converted','blade-surface-converted','blade-flight-converted','blade-light-converted']:
        receipt=json.loads((root/folder/'stages.json').read_text());assert not receipt['errors']
        for r in receipt['rows']:
            converted_stages[(r['material'],r['stage'])]=r
            old=known('stages',(r['material'],r['stage']))
            if old:
                i,v=old;assert r['source_DXBC']['sha256']==v['source_DXBC']['sha256']and r['TFX']==v['TFX']
                left,right=copy.deepcopy(r['material_stage']),copy.deepcopy(v['material_stage'])
                for value in [left,right]:value['textures']=[{k:t[k]for k in ['slot','tag','width','height','dimension','srgb']}for t in value.get('textures',[])]
                for exact,floats in [('cbuffer_u32','cbuffer'),('tfx_constants_u32','tfx_constants')]:
                    if exact in left and exact not in right:
                        recovered=[[struct.unpack('<I',struct.pack('<f',x))[0]for x in row]for row in right.get(floats,[])]
                        assert left[exact]==recovered,('Shared original float bits differ',r['material'],r['stage'],exact)
                        right[exact]=recovered
                assert left==right,('Shared static material input differs',r['material'],r['stage'])
                shared.append(dict(kind='shader',material=r['material'],stage=r['stage'],catalog=pins[i],runtime_wrapper=v['wrapper'],source_DXBC_sha256=r['source_DXBC']['sha256'],TFX_exact=True,material_static_inputs_exact=True));continue
            row={k:r[k]for k in ['material','stage','material_stage','TFX','ABI','original_metadata','source_DXBC']}
            row.update(body_sha256=r['translated_body']['sha256'],exact_material_bits_present=True,wrapper=store('shader/'+r['material']+'_'+r['stage']+'.glsl',Path(r['wrapper']['path']).read_bytes()));stages.append(row)
    # Work33 consumes its definition+D0 Vertex/Pixel and+E0 Compute, not
    # merely its+E8/+EC parameter buffers. Derive this closure from each owned
    # source work so adding a flight light cannot silently omit its programs.
    light_texture_tags=set()
    for light in light_dependencies:
        light['stages']=[]
        for material,stage_name in [(light['raster'],'Vertex'),(light['raster'],'Pixel'),(light['compute'],'Compute')]:
            row=converted_stages[(material,stage_name)]
            light['stages'].append(dict(material=material,stage=stage_name,source_DXBC_sha256=row['source_DXBC']['sha256']))
            light_texture_tags.update(t['tag']for t in row['material_stage'].get('textures',[]))
    particles={p for phase in manifest['phases']for sequence in phase['sequences']for n in sequence['nodes']for p in n.get('particles',[])}
    cpus={};particle_rows=[]
    for tag in sorted(particles):
        data=raw(tag).read_bytes();slots={str(i):'%08X'%struct.unpack_from('<I',data,i)[0]for i in [0,8,12,20,24]}
        if old:=known('particles',tag):assert old[1]['source']['sha256']==hashlib.sha256(data).hexdigest()
        else:particle_rows.append(dict(tag=tag,source=store('particle/'+tag+'.bin',data),slots=slots))
        tag=slots['0'];data=raw(tag).read_bytes()
        if old:=known('CPU',tag):assert old[1]['source']['sha256']==hashlib.sha256(data).hexdigest()
        else:cpus[tag]=dict(source=store('cpu/'+tag+'.bin',data),AST=store('cpu/'+tag+'.json',(root/'blade-cpu'/(tag+'.json')).read_bytes()))
    textures={}
    texture_sources={}
    for r in [row for folder in ['blade-texture-upload','blade-flight-texture-upload','blade-light-texture-upload']for row in json.loads((root/folder/'report.json').read_text())['rows']]:
        texture_sources[r['tag']]=r
        if old:=known('textures',r['tag']):
            i,v=old;assert r['upload_payload']['sha256']==v['upload_payload']['sha256'];shared.append(dict(kind='texture',tag=r['tag'],catalog=pins[i],runtime_payload=v['upload_payload'],current_original_payload_sha256=r['upload_payload']['sha256']));continue
        r=copy.deepcopy(r);r['upload_payload']=store('texture/'+r['tag']+'.bin',Path(r['upload_payload']['path']).read_bytes());textures[r['tag']]=r
    for tag in sorted(light_texture_tags):
        current=texture_sources[tag]
        assert tag in textures or any(r.get('kind')=='texture'and r.get('tag')==tag for r in shared),('Unpublished Work33 texture',tag)
        assert current['all_original_mips_preserved'] and not current['generated_mips']
    params={};aux=[];overrides=[]
    def parameter(tag,folder):
        if tag in params or known('parameters',tag):return
        v=parameters(tag,raw(tag).parent);v['tag']=tag;params[tag]=store('parameter/'+tag+'.json',enc(v))
    for tag,path in sequences:
        data=path.read_bytes()
        for n in sequence_nodes(data):
            if n['group']!='work':continue
            at=n['offset'];kind=data[at+28]
            if kind in [23,33]:
                resource_tag='%08X'%struct.unpack_from('<I',data,at+(0x28 if kind==23 else 0x24))[0];b=raw(resource_tag).read_bytes()
                aux.append(dict(sequence=tag,work=n['index'],kind=kind,offset=at,tag=resource_tag,original_work=data[at:at+(256 if kind==23 else 304)].hex(),original_resource=b.hex()))
                if kind==33:
                    dep=next(r for r in light_dependencies if(r['sequence'],r['work'])==(tag,n['index']))
                    aux[-1].update({key:dep[key]for key in ['raster','compute','shading','visibility']})
                for off in ([0x40,0x44]if kind==23 else [0xe8,0xec]):parameter('%08X'%struct.unpack_from('<I',b,off)[0],'blade-surface-screen-inputs'if kind==23 else'blade-default-cpu-materials')
            if kind==5:
                target='%08X'%struct.unpack_from('<I',data,at+0x24)[0];b=(root/'blade-default-fx-inputs/raw'/(target+'.bin')).read_bytes()
                strength=decode_scalar_curve(data,at+0x50,'latest',input_names=['age','bound']);assert strength['expression']==dict(op='constant',value=[1.,1.,1.,1.])
                overrides.append(dict(sequence=tag,work=n['index'],offset=at,tag=target,original_work=data[at:at+528].hex(),original_override=b.hex(),strength=strength,materials={'7':'80A5BE79','8':'80A5BE7E'}))
    data=(root/'blade-owned-fan-components/raw/80CEEFE1.bin').read_bytes();n=next(n for n in sequence_nodes(data)if n['group']=='work');at=n['offset'];b=(root/'blade-original-overrides/raw/80CECD71.bin').read_bytes()
    strength=decode_scalar_curve(data,at+0x50,'latest',input_names=['age','bound']);assert strength['expression']==dict(op='constant',value=[1.,1.,1.,1.])
    overrides.append(dict(sequence='80CEEFE1',work=0,offset=at,tag='80CECD71',duration_seconds=struct.unpack_from('<f',data,at+20)[0],original_work=data[at:at+528].hex(),original_override=b.hex(),strength=strength,replacements={'0':'80CECD62','7':'80CECD62'},additions={'7':'80CECD6C'}))
    params['hunter_blade_fx_auxiliary']=store('parameter/auxiliary.json',enc(dict(works=aux)))
    params['hunter_blade_fx_overrides']=store('parameter/overrides.json',enc(dict(works=overrides)))
    for name,file in [('timeline','native_timeline_v2.json'),('emitters','native_emitters.json'),('graph','graph.json')]:params['hunter_blade_fx_'+name]=store('parameter/'+name+'.json',(prepared/file).read_bytes())
    model_map={r['particle']:r['model']for r in json.loads((root/'blade-particle-models/particle_models/models.json').read_text())}
    model_map.update({r['particle']:r['model']for r in json.loads((root/'blade-flight-models/particle_models/models.json').read_text())})
    params['hunter_blade_fx_geometry']=store('parameter/geometry.json',enc(dict(particle_models=model_map)))
    models={};buffers={};geometry=json.loads((root/'blade-model-buffers/complete_model_buffers.json').read_text())
    for row in geometry['models']:
        if known('models',row['model']):continue
        row=copy.deepcopy(row);data=Path(row['original_model']).read_bytes();assert hashlib.sha256(data).hexdigest()==row['model_sha256']
        row.update(source_model_scale=list(struct.unpack_from('<4f',data,80)),source_model_translation=list(struct.unpack_from('<4f',data,96)),source_UV_transform=list(struct.unpack_from('<4f',data,112)));models[row['model']]=store('model/'+row['model']+'.json',enc(row))
    for row in geometry['buffers']:
        if known('model_buffers',row['tag']):continue
        head=Path(row['header']).read_bytes();payload=Path(row['payload']).read_bytes();assert hashlib.sha256(head).hexdigest()==row['header_sha256']and hashlib.sha256(payload).hexdigest()==row['payload_sha256']
        buffers[row['tag']]=dict(stride=row['stride']or 0,header=store('model_buffer/'+row['tag']+'_header.bin',head),payload=store('model_buffer/'+row['tag']+'_payload.bin',payload))
    def pose(data,at):return'pose('+','.join('0x%08X'%v for v in struct.unpack_from('<8I',data,at))+')'
    definitions=[]
    for tag,path in sequences:
        data=path.read_bytes();rt=resource(data,16)[1];de=resource(data,24)[1];cache=rt+0x260
        groups=','.join('new NativeSolarRoutes.Group('+','.join(map(str,[a,*struct.unpack_from('<4BH',data,a)]))+')'for a in array(data,de+0x230,6));routes=[]
        for a in array(data,de+0x240,16):
            kind,start,count,_,flags=struct.unpack_from('<4BH',data,a);assert kind in [0,1,2,3,4,9,11,13]and data[a+12]==255
            routes.append('new NativeSolarRoutes.Route(%d,%d,%d,%d,%d,0x%08X,255)'%(a,kind,start,count,flags,struct.unpack_from('<I',data,a+8)[0]))
        values=[groups,','.join(routes),','.join(pose(data,a)for a in array(data,cache+0x30,32)),','.join(str(struct.unpack_from('<H',data,a)[0])for a in array(data,cache+0x40,2)),','.join(pose(data,a)for a in array(data,cache+0x20,32))]
        definitions.append('new NativeSolarRoutes.Definition(0x'+tag+','+','.join('List.of('+v+')'for v in values)+')')
    socket=raw('80A5BF1C').read_bytes();at=resource(socket,24)[1]+0x68
    schema,name=struct.unpack_from('<II',socket,at+0x40);count,fmt,flags=struct.unpack_from('<iiB',socket,at+0x30);socket_rows=[]
    for a in array(socket,at+0x50,48):
        condition,selector,key=struct.unpack_from('<3I',socket,a+32);assert selector==0
        socket_rows.append('new NativeSolarSockets.Row(%d,%d,%d,0x%08X,%s)'%(a,condition,selector,key,pose(socket,a)))
    socket_source='new NativeSolarSockets.Definition(0x80A5BF1C,0x%08X,0x%08X,new NativeSolarSockets.PoseRequirement(%d,%d,%d),List.of(%s))'%(schema,name,count,fmt,flags,','.join(socket_rows))
    (java/'NativeBladeBarrageFxRouteSources.java').write_text('''package com.atlanticpho.destiny2mod.client.render;
import java.util.List;
/** Exact mode0 action/stop/end route tables; the four native alternatives stay unselected. */
final class NativeBladeBarrageFxRouteSources {
 private static NativeSolarWork33.Pose pose(int...b){float[]q=new float[4],p=new float[4];for(int i=0;i<4;i++){q[i]=Float.intBitsToFloat(b[i]);p[i]=Float.intBitsToFloat(b[i+4]);}return new NativeSolarWork33.Pose(q,p);}
 static final List<NativeSolarRoutes.Definition> ALL=List.of(%s);
 static final NativeSolarSockets.Definition FLIGHT_SOCKET=%s;
 static NativeSolarRoutes.Definition require(int tag){return ALL.stream().filter(r->r.sequence()==tag).findFirst().orElseThrow();}
 private NativeBladeBarrageFxRouteSources(){}
}
'''%(','.join(definitions),socket_source),encoding='utf8')
    catalog=dict(item=375052471,format=1,stages=stages,CPU=cpus,particles=particle_rows,parameters=params,textures=textures,models=models,model_buffers=buffers,skeletons={},scene={},dependencies={},shared_resource_pins=shared,work33_dependencies=light_dependencies,work33_texture_tags=sorted(light_texture_tags),source_only=True,runtime_admitted=False,whole_skill_test_allowed=False,
                 selection='MC has no original744 or AFE420 input receiver. Native absent branches427100=true/112F3F0=0 select mode0 via1131EF0. Actual wrapper918C bindings select80C38B1A/B1B/B20; modes1..4 are not all started.')
    from prepare_hunter_blade_flight_inputs import payload as flight_inputs_payload
    params['hunter_blade_flight_channel_inputs']=store('parameter/flight_channel_inputs.json',enc(flight_inputs_payload(root)))
    cb=enc(catalog);store('catalog.json',cb)
    for name,data in files.items():p=out/name;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(data)
    sha=hashlib.sha256(cb).hexdigest();(java/'NativeBladeBarrageFxSourceAssetPins.java').write_text('''package com.atlanticpho.destiny2mod.client.render;
/** Original Blade mode0 FX closure. Admission is not visual acceptance. */
final class NativeBladeBarrageFxSourceAssetPins {
 static final String CATALOG="destiny2mod:%scatalog.json";
 static final String SHA256="%s";
 static final boolean RUNTIME_ADMITTED=true;
 private NativeBladeBarrageFxSourceAssetPins(){}
}
'''%(prefix,sha),encoding='utf8')
    print(dict(files=len(files),new_stages=len(stages),CPU=len(cpus),particles=len(particle_rows),textures=len(textures),models=len(models),buffers=len(buffers),aux=len(aux),SHA256=sha))
if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--root',type=Path,required=True);p.add_argument('--stage',action='store_true');a=p.parse_args();stage(a.root)if a.stage else declarations(a.root)
