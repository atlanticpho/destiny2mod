"""Stage Swarm's selected source payloads; preserve all previous skill pins."""
import argparse
import copy
import hashlib
import json
import struct
from pathlib import Path

import collect_swarm_selected_dependencies as c
from stage_solar_grenade_light_inputs import parameters
from source_object_channels import component

s=c.s;S=s.SOURCE;DEST=c.ROOT
NAMES=[('solar',12),('thermite',8),('fusion',2),('incendiary',1),('firebolt',3),('healing',4),('tripmine',4)]
EXPECTED=['f79a0005feb60518ad3a3ac56e67589f42b42b47161acf7b14fc6b38baf62318','40f9574464c5be6942fbad850cd0834de31056c6484af921bbc1a280635b37ca','12c6df49f0ca45ee08570d97a2914adc95aae021a26255b0ef37f9d742994782','cda56898e5cdcf19ea88275b29e69e1cbab22de8ef4d0ed8aa34fb1b54a19776','6e0398a7b4cd673bf5cd1a81e53ec774bac48eb0daa42d9250469a183a3869d4','9daf9a309bd194cb6d97d092a28b8e97292507368bafe8147d479ddfc51a188a','38131672e5263ff4b7e4d3f60d5dd37d290d12908f655b733528a3e6e75b2666']


def encoded(value):return json.dumps(value,ensure_ascii=False,indent=2,allow_nan=False)+'\n'


def pinned(row):
    data=Path(row['path']).read_bytes()
    assert len(data)==row['bytes']and hashlib.sha256(data).hexdigest()==row['sha256'],row
    return data


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--revision',type=int,default=1);p.add_argument('--verify-current',action='store_true');a=p.parse_args()
    for (name,run),sha in zip(NAMES,EXPECTED):
        assert hashlib.sha256((DEST/f'native_skills/{name}_full/source_run{run}/catalog.json').read_bytes()).hexdigest()==sha,name
    prefix=f'native_skills/swarm_full/source_run{a.revision}/';out=DEST/prefix
    if out.exists()and not a.verify_current:raise FileExistsError('Preserve staged snapshot')
    files={}
    def store(name,data):
        if isinstance(data,str):data=data.encode('utf-8')
        name=name.lower();files[name]=data
        return dict(resource='destiny2mod:'+prefix+name,bytes=len(data),sha256=hashlib.sha256(data).hexdigest())
    known_stages={(r['material'],r['stage'])for cat in c.CATALOGS for r in cat['stages']}
    conversion=s.base.read(S/'converted_materials_run1/stages.json');assert not conversion['errors']and conversion['converted']==conversion['stage_count']
    stages=[]
    for r in conversion['rows']:
        if(r['material'],r['stage'])in known_stages:continue
        stages.append(dict(material=r['material'],stage=r['stage'],material_stage=r['material_stage'],TFX=r['TFX'],ABI=r['ABI'],
            original_metadata=r['original_metadata'],source_DXBC=r['source_DXBC'],body_sha256=r['translated_body']['sha256'],exact_material_bits_present=True,
            wrapper=store('shader/'+r['material']+'_'+r['stage']+'.glsl',pinned(r['wrapper']))))
    direct=s.base.read(S/'stage1/direct_particle_inputs.json');cpus={};known_cpu={k:v for cat in c.CATALOGS for k,v in cat['CPU'].items()}
    for tag in direct['programs']:
        data=(S/'inputs/raw'/(tag+'.bin')).read_bytes()
        if tag in known_cpu:
            assert hashlib.sha256(data).hexdigest()==known_cpu[tag]['source']['sha256'];continue
        ast=(S/'stage1/cpu'/tag/'decoded.json').read_bytes();assert json.loads(ast)['source_sha256']==hashlib.sha256(data).hexdigest()
        cpus[tag]=dict(source=store('cpu/'+tag+'.bin',data),AST=store('cpu/'+tag+'.json',ast))
    known_particles={r['tag']:r for cat in c.CATALOGS for r in cat['particles']};particles=[]
    for r in direct['particles']:
        if r['particle']in known_particles:
            assert r['source']['sha256']==known_particles[r['particle']]['source']['sha256'];continue
        particles.append(dict(tag=r['particle'],source=store('particle/'+r['particle']+'.bin',pinned(r['source'])),slots={str(p['offset']):p['tag']for p in r['direct_slots']}))
    params={};known_params={k for cat in c.CATALOGS for k in cat['parameters']};works=[]
    for edge in s.base.read(S/'stage1/auxiliary_edges.json'):
        row=dict(edge);raw=pinned(edge['source']);at=edge['offset'];kind=edge['kind'];assert kind in(23,33)
        data=(S/'selected_extra_inputs/raw'/(edge['tag']+'.bin')).read_bytes()
        row.update(original_work=raw[at:at+(304 if kind==33 else 256)].hex(),original_resource=data.hex());works.append(row)
        for offset in ((0xe8,0xec)if kind==33 else(0x40,0x44)):
            tag=f'{s.base.u32(data,offset):08X}'
            if tag not in known_params and tag not in params:
                value=parameters(tag,S/'new_inputs/raw');value['tag']=tag;params[tag]=store('parameter/'+tag+'.json',encoded(value))
    geometry={r['particle']:r['model']for r in s.base.read(S/'particle_models/particle_models/models.json')}
    params['swarm_auxiliary']=store('parameter/auxiliary.json',encoded(dict(item=s.ITEM,works=works)))
    params['swarm_geometry']=store('parameter/geometry.json',encoded(dict(particle_models=geometry)))
    params['swarm_timeline']=store('parameter/timeline.json',(S/'stage1/native_timeline_v2.json').read_bytes())
    params['swarm_emitters']=store('parameter/emitters.json',(S/'stage1/native_emitters.json').read_bytes())
    source=s.base.read(S/'stage1/swarm_source.json');graphs={};source_refs={}
    for phase in source['phases']:
        wrapper=s.raw(phase['wrapper']);raw=wrapper.read_bytes()
        for at in s.base.array(raw,8,12):
            tag=f'{s.base.u32(raw,at):08X}';path=s.raw(tag);data=path.read_bytes()
            if s.base.resource(data,24)[0]==0x80809597:
                graphs[phase['mc_phase']]=component(data,tag)
                source_refs[tag]=store('source/'+tag+'.bin',data)
    for edge in source['actual_contact_edges']:
        tag=edge['component'];source_refs[tag]=store('source/'+tag+'.bin',pinned(edge['source']))
    source_refs['80C3A1AB']=store('source/80c3a1ab.bin',(S/'accessors/raw/80C3A1AB.bin').read_bytes())
    params['swarm_graphs']=store('parameter/graphs.json',encoded(graphs))
    if a.revision>=3:
        feedback='targeting_run2' if a.revision>=7 else 'targeting_run1' if a.revision>=6 else 'feedback_run3' if a.revision>=5 else 'feedback_run2' if a.revision>=4 else 'stage1'
        motion=s.base.read(S/feedback/'steering_feedback.json')
        source_refs['80C30451']=store('source/80c30451.bin',pinned(motion['source']))
        params['swarm_motion']=store('parameter/motion.json',encoded(motion))
    if a.revision>=4:params['swarm_deployment']=store('parameter/deployment.json',(S/feedback/'deployment_feedback.json').read_bytes())
    if a.revision>=6:
        targeting=s.base.read(S/feedback/'targeting_feedback.json')
        for tag,ref in targeting['sources'].items():source_refs[tag]=store('source/'+tag+'.bin',pinned(ref))
        params['swarm_targeting']=store('parameter/targeting.json',encoded(targeting))
    reader=s.base.read(S/'stage1/EDF46392_reader.json')
    if a.revision>=4:reader['original_producer']=motion['runtime160']
    params['swarm_source_contract']=store('parameter/source_contract.json',encoded(dict(item=s.ITEM,phases=source['phases'],actual_contact_edges=source['actual_contact_edges'],sources=source_refs,
        EDF46392=reader,original_EDF46392_writer=motion['runtime160'] if a.revision>=3 else 'unknown',original_event_callers='unknown',
        target_acquisition=targeting if a.revision>=6 else 'unresolved in this historical snapshot',
        MC_adapter=('Nine source children, birth motion and C30451 steering; C3B0E5 selector with original sphere6source units, scale1 bound to8768, refresh67252clock ticks, selected predicate tree, sampled-distance ranking, final reachability, periodic replacement and retained old target on empty query. MC supplies actual actors/team/liveness, physical colliders, body-centre samples, world occlusion, units supplied by NativeSkillMetric,20Hz,lifetime80,damage3 and .205block swept-collision clearance. Original3904 geometry is not invented for MC-only actors.' if a.revision>=6 else 'Nine children from source Work16 4+1+4 and8492 distribution; source2AA1 F0 initial20units/sec and C30451 speed/angular curves; active elapsed seconds feed EDF46392. MC actor acquisition/radius8, physical contact frame, units supplied by NativeSkillMetric,20Hz,lifetime80,damage3 and .205block swept-collision clearance remain explicit adapters. No hover or invented spread timer; original acquisition caller unresolved.' if a.revision>=4 else 'Five actual MC children; source C30451 curves and angular-turn limit; actual synchronized active motion seconds feed EDF46392. MC target acquisition, launch axis/.02, dormant placement radius.25/clearance.4+.3, units supplied by NativeSkillMetric,20Hz,lifetime80,damage3,radius8 remain adaptations; original Work16 launch/acquisition caller unresolved.' if a.revision>=3 else 'Five actual MC children; source drone prefab is distinct. Actual server-synchronized dormant/seek state feeds EDF46392 and the original27D program; native160 semantics remain unknown. MC hover radius.25/clearance.4+.3, speed.5, lifetime80, damage3 each, radius8 are adaptation choices.'),visual_acceptance_passed=False)))
    textures={}
    for r in s.base.read(S/'texture_upload_run2/report.json')['rows']:
        row=dict(r);row['upload_payload']=store('texture/'+r['tag']+'.bin',pinned(r['upload_payload']));textures[r['tag']]=row
    models={};buffers={}
    for folder in ('model_buffers','particle_model_buffers'):
        export=s.base.read(S/folder/'complete_model_buffers.json')
        for r in export['models']:
            row=copy.deepcopy(r);data=Path(r['original_model']).read_bytes();assert hashlib.sha256(data).hexdigest()==r['model_sha256']
            row.update(source_model_scale=list(struct.unpack_from('<4f',data,80)),source_model_translation=list(struct.unpack_from('<4f',data,96)),source_UV_transform=list(struct.unpack_from('<4f',data,112)))
            models[r['model']]=store('model/'+r['model']+'.json',encoded(row))
        for r in export['buffers']:
            h=Path(r['header']).read_bytes();b=Path(r['payload']).read_bytes();assert hashlib.sha256(h).hexdigest()==r['header_sha256']and hashlib.sha256(b).hexdigest()==r['payload_sha256']
            buffers[r['tag']]=dict(stride=r['stride']or 0,header=store('model_buffer/'+r['tag']+'_header.bin',h),payload=store('model_buffer/'+r['tag']+'_payload.bin',b))
    known_models={k for cat in c.CATALOGS for k in cat['models']}|set(models);assert set(geometry.values())<=known_models
    cat=dict(item=s.ITEM,format=1,stages=stages,CPU=cpus,particles=particles,parameters=params,textures=textures,models=models,model_buffers=buffers,skeletons={},scene={},source_only=True,runtime_admitted=False,whole_skill_test_allowed=False,
        scope=('Selected cast, main projectile/contact, typed Work16 drone/contact, source target selector before motion; MC actor/geometry and paid release event bridge remain explicit' if a.revision>=6 else 'Selected cast, main projectile/contact, typed Work16 drone and its own contact; original event callers/parent writers remain unresolved'))
    for(name,run),sha in zip(NAMES,EXPECTED):cat[('base'if name=='solar'else name)+'_catalog_sha256']=sha
    text=encoded(cat);store('catalog.json',text)
    if a.verify_current:
        assert {p.relative_to(out).as_posix()for p in out.rglob('*')if p.is_file()}==set(files)
        for n,b in files.items():assert(out/n).read_bytes()==b,n
    else:
        for n,b in files.items():p=out/n;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(b)
        java=s.base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSwarmSourceAssetPins.java'
        java.write_text('package com.atlanticpho.destiny2mod.client.render;\nfinal class NativeSwarmSourceAssetPins {\n'
            '    static final String CATALOG="destiny2mod:'+prefix+'catalog.json";\n'
            '    static final String SHA256="'+hashlib.sha256(text.encode()).hexdigest()+'";\n'
            '    static final boolean RUNTIME_ADMITTED=true;\n    private NativeSwarmSourceAssetPins(){}\n}\n',encoding='utf-8')
    print(dict(files=len(files),stages=len(stages),CPU=len(cpus),particles=len(particles),sha256=hashlib.sha256(text.encode()).hexdigest(),verified_current=a.verify_current))


if __name__=='__main__':main()
