"""Export more original CPU particle candidates beside frozen HTML outputs.

Uses the previously verified original CPU/VM sampling engine without modifying
it. Only analysis/remaining_inputs is written. No authored particle curves,
replacement geometry, Minecraft resources or game files are generated.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
import math
import struct
from pathlib import Path

import export_pulse_extra_inputs as native
from grenade_vfx import sequence, array

ROOT=native.ROOT
SOURCE=_project_path(ROOT/'art/abilities/d2_pulse_86657')
DEST=SOURCE/'analysis/remaining_inputs'
FROZEN=SOURCE/'analysis/html_layers'
FILES={}
TARGETS=[
    dict(id='work1',sequence='80F2F014',workIndex=1,program='80F2EFFE',material='80FEA024'),
    dict(id='work8',sequence='80F2F014',workIndex=8,program='80C23B4A',material='80FEA2EA'),
    dict(id='work9',sequence='80F2F014',workIndex=9,program='80C23FD6',material='80FEA761'),
]


def sha(data):
    return hashlib.sha256(data).hexdigest()


def source(path):
    data=path.read_bytes()
    key=path.relative_to(ROOT).as_posix()
    FILES[key]=dict(path=key,bytes=len(data),sha256=sha(data))
    return data


def save(name,value,compact=False):
    (DEST/name).write_text(json.dumps(value,ensure_ascii=False,allow_nan=False,
        indent=None if compact else 2,separators=(',',':') if compact else None)+'\n',encoding='utf-8')


def resolve(config):
    layer=dict(config)
    data=source(SOURCE/'raw'/(layer['sequence']+'.bin'))
    node=sequence(layer['sequence'],data,{})['work'][layer['workIndex']]
    matches=[]
    for p in node['particle_systems']:
        if p['empty']:
            continue
        particle=source(SOURCE/'raw'/(p['tag']+'.bin'))
        program,=struct.unpack_from('<I',particle)
        if f'{program:08X}'==layer['program']:
            matches.append((p,particle))
    assert len(matches)==1, f'No unique typed particle match for {layer}'
    p,particle=matches[0]
    actual_material=f'{struct.unpack_from("<I",particle,20)[0]:08X}'
    assert actual_material==layer['material']
    program=source(SOURCE/'raw'/(layer['program']+'.bin'))
    source(SOURCE/'raw'/(layer['material']+'.bin'))
    layer.update(particle=p['tag'],sourceWorkStartField=node['start_seconds'],
        sourceWorkDurationField=node['duration_seconds'],sourceWorkNodeOffset=node['node_offset'],
        sourceParticleFieldOffset=p['offset'],
        computeFields={f'{o:02X}':f'{struct.unpack_from("<I",particle,o)[0]:08X}' for o in (4,8,16)},
        rawAttributeCount=program[0x142],rawAttributeCountOtherField=program[0x48],
        sourceProgramSeedFlag=program[0x46])
    layer['gpuParticlePath']=any(x!='FFFFFFFF' for x in layer['computeFields'].values())
    return layer


def timeline(layer):
    if layer['gpuParticlePath']:
        raise ValueError('Original particle selects GPU compute stages; ordinary CPU birth is unsupported')
    engine=native.ExtraEngine(layer['program'])
    start=math.ceil(layer['sourceWorkStartField']*240)/240
    window=layer['sourceWorkDurationField']
    duration=max(1.,start+window+.75)
    frames=[];alive=[];births=[];updates=[];started=False
    for index in range(math.ceil(duration*240)+1):
        time=index/240;first=not started and time>=start
        dt=native.np.float32(0 if index==0 or first else native.DT)
        retired=[];queued=0;enabled=False
        if time>=start:
            started=True
            engine.floats(engine.semantic(4),[min(max((time-start)/max(window,float(native.DT)),0),1)])
            engine.stage(1)
        for particle in alive:
            particle['banks'],particle['sample']=engine.update(particle['banks'],dt)
            updates.append(dict(frame=index,id=particle['id'],**particle['sample']))
        retired=[p['id'] for p in alive if p['sample']['age']>=1]
        alive=[p for p in alive if p['id'] not in retired]
        occupancy=len(alive)
        if started:
            enabled=(time-start)<window or first
            queued=engine.count(dt,occupancy,enabled)
            assert queued<=2048
            for _ in range(queued):
                birth=engine.birth();birth.update(id=len(births),bornAt=time)
                births.append({k:v for k,v in birth.items() if k!='banks'})
                banks,sample=engine.update(birth['banks'],native.np.float32(0))
                alive.append(dict(id=birth['id'],bornAt=time,lifetime=birth['lifetime'],banks=banks,sample=sample))
                updates.append(dict(frame=index,id=birth['id'],**sample))
        particles=[dict(id=p['id'],bornAt=p['bornAt'],lifetime=p['lifetime'],age=p['sample']['age'],
            ageSeconds=float(native.np.float32(p['sample']['age'])*native.np.float32(p['lifetime'])),
            attributes=p['sample']['attributes'],position=p['sample']['position'],velocity=p['sample']['velocity']) for p in alive]
        frames.append(dict(time=time,dt=float(dt),birthCount=queued,retiredIds=retired,occupancyBeforeBirth=occupancy,
            emitterEnabled=enabled,manualFirstActivation=first,nativeCounterExecuted=started,
            emitterBank5=engine.read_floats(engine.state,28).reshape(7,4).tolist(),nativeBank6=engine.defaults(),
            recordWeight=1,rngState=engine.read_uint(engine.seed),particles=particles))
    assert births
    descriptors={f'{o:02X}':dict(bank=engine.program[0x80+o],scalar=engine.program[0x81+o]) for o in range(0,0x6e,2)}
    data=dict(layer,attributeCount=engine.attribute_count,frames=frames,manualActivation=True,
        manualActivationSeconds=start,sourceSemantics=descriptors,emitterDurationSupplied=window,
        playbackDurationSeconds=frames[-1]['time'],nativeStageByteCounts=list(struct.unpack_from('<8H',engine.program,0x70)),
        positionSelector=engine.program[0x115],velocitySelector=engine.program[0x116],
        originalLiveEventVerified=False,layerRoleVerified=False)
    samples=dict(id=layer['id'],program=layer['program'],initialBurst=engine.initial_burst,
        initialSeed=native.SEED,seedAfterEmitterInitialization=engine.seed_after_init,
        initializationRngDraws=native.draws_between(native.SEED,engine.seed_after_init),births=births,
        totalBirths=len(births),maxAlive=max(len(f['particles']) for f in frames),
        maxAgeError=max(s['ageError'] for s in updates),attributeCount=engine.attribute_count,
        nativeUpdates=updates,finite=True,sourceSemantics=descriptors,nativeCodeSources=engine.sources,
        hostMathCalls=engine.math_calls,manualActivationSeconds=start,
        nativeCounterNotCalledBeforeActivation=True,firstCounterDt=0)
    return data,samples


def verify_layer(layer,samples):
    program=source(SOURCE/'raw'/(layer['program']+'.bin'))
    count=program[0x142]
    assert count==program[0x48]==layer['attributeCount']
    previous=-1;seen=set();births=0;maximum=0;values=0
    defaults=[list(struct.unpack_from('<4f',program,o)) for o in array(program,8,16,0x80800090)]
    for f in layer['frames']:
        assert math.isfinite(f['time']) and f['time']>previous
        previous=f['time'];births+=f['birthCount']
        assert f['nativeBank6']==defaults
        ids={p['id'] for p in f['particles']}
        assert len(ids)==len(f['particles']) and len(ids-seen)==f['birthCount']
        seen.update(ids);maximum=max(maximum,len(ids))
        for p in f['particles']:
            assert len(p['attributes'])==count and p['lifetime']>0 and math.isfinite(p['lifetime'])
            flat=[x for r in p['attributes'] for x in r]
            assert all(math.isfinite(x) for x in flat)
            values+=len(flat)
            for field,offset,n in [('age',0,1),('position',0x0c,3),('velocity',0x0e,3)]:
                bank,index=program[0x80+offset:0x82+offset]
                assert bank==1 and flat[index:index+n]==([p[field]] if n==1 else p[field])
    assert births==samples['totalBirths'] and maximum==samples['maxAlive']
    for birth in samples['births']:
        seed=birth['seedBefore'];draws=0
        for phase in birth['rngPhases']:
            assert phase['seedBefore']==seed
            for _ in range(phase['rngDraws']):
                seed=(seed*1664525+1013904223)&0xffffffff
            assert seed==phase['seedAfter']
            draws+=phase['rngDraws']
        assert seed==birth['seedAfter'] and draws==birth['rngDraws']
    return dict(frames=len(layer['frames']),attributes=count,births=births,maxAlive=maximum,
        finiteAttributeValues=values,sourceDefaultBank6Unchanged=True,sourceDescriptorMappingsVerified=True,
        birthRngPhasesVerified=True,maxAgeError=samples['maxAgeError'])


def reuse_frozen():
    manifest=json.loads(source(FROZEN/'inputs_manifest.json'))
    raw_data=source(FROZEN/'data-extra.js')
    data_record=next(r for r in manifest['outputs'] if r['path']=='data-extra.js')
    assert len(raw_data)==data_record['bytes'] and sha(raw_data)==data_record['sha256']
    text=raw_data.decode('utf-8-sig').split('=',1)[1].strip().removesuffix(';')
    data=json.loads(text)
    layers={};checks={}
    for key in ('burst_core','shell_rays'):
        layer=data['layers'][key]
        row=next(r for r in manifest['outputs'] if r['path']==key+'_samples.json')
        sample_bytes=source(FROZEN/row['path'])
        assert sha(sample_bytes)==row['sha256'] and len(sample_bytes)==row['bytes']
        samples=json.loads(sample_bytes)
        checked=verify_layer(layer,samples)
        checked['reusedFrozenSample']=row['path']
        checked['sampleSha256']=sha(sample_bytes)
        checks[key]=checked
        # Preserve exact data semantics; the entry records its frozen source.
        layers[key]=dict(layer,reusedFrozenInput=True,
            frozenInputPath=(FROZEN/'data-extra.js').relative_to(ROOT).as_posix(),
            frozenSamplesPath=(FROZEN/row['path']).relative_to(ROOT).as_posix(),
            frozenSamplesSha256=sha(sample_bytes))
        source(SOURCE/'raw'/(layer['particle']+'.bin'))
        source(SOURCE/'raw'/(layer['sequence']+'.bin'))
    return layers,checks


def main():
    DEST.mkdir(parents=True,exist_ok=True)
    successful={};checks={};unsupported=[]
    for config in TARGETS:
        layer=resolve(config)
        try:
            data,samples=timeline(layer)
            checked=verify_layer(data,samples)
            name=layer['id']+'_samples.json'
            save(name,samples)
            checked['sampleFile']=name
            successful[layer['id']]=data;checks[layer['id']]=checked
            print(json.dumps(dict(status='passed',id=layer['id'],program=layer['program'],**checked)),flush=True)
        except Exception as exc:
            unsupported.append(dict(layer,reason=repr(exc),sampleDataExported=False,
                approximateReplacementUsed=False))
            print(json.dumps(dict(status='unsupported',id=layer['id'],reason=repr(exc))),flush=True)
    reused,reused_checks=reuse_frozen()
    successful.update(reused);checks.update(reused_checks)
    # Reusing the sampler does not inherit unrecorded dependencies silently.
    for name in ('text-1000.bin','rdata.bin','data.bin'):
        source(_project_path(ROOT/'build/native-d2-probe'/name))
    source(SOURCE/'analysis/html_layers/inputs_manifest.json')
    math_imports=native.original_import_evidence()
    fixtures=[dict(name='activation',value='Each new source work starts independently at ceil(storedStart*240)/240 using its stored duration. Before activation neither stage1 nor native counter runs; first native count uses dt0, preserving initial burst. Frozen reused work0/BCwork3 retain their prior recorded timeline. Flow activation and full skill events remain unverified.',originalLiveInputVerified=False),
        dict(name='time',value='time=index/240; dt=float32(1/240), except first activation dt0; supplied emitter age=min(max((time-manualStart)/max(workDuration,dt),0),1). Stored work duration is not particle lifetime.',originalLiveInputVerified=False),
        dict(name='seed',value=123,perLayerIndependent=True,sharedEmitterSeedContinuouslyAdvanced=True,originalInterlayerRngOrderVerified=False),
        dict(name='transforms',quaternion=[0,0,0,1],translation=[0,0,0],scale=1,attachmentGroups=0,inheritedMotion=0,originalLiveInputVerified=False),
        dict(name='nativeUpdateSubset',value='Original normalized-age fragment, native VM stage4 and native integration fragment. Full recycler/cull/draw paths not run.',originalLiveInputVerified=False),
        dict(name='retirement',value='Host removes native age>=1 and supplies occupancy to original counter.',originalLiveInputVerified=False),
        dict(name='recordWeight',value=1,originalApplicabilityVerified=False),
        dict(name='mathImports',value='Original cosf/sinf import names, evaluated by current Windows ucrtbase; dependency SHA recorded.',originalLiveInputVerified=False)]
    payload=dict(schemaVersion=1,layers=successful,dt=float(native.DT),
        durationSeconds=max((v['playbackDurationSeconds'] for v in successful.values()),default=0),
        unsupported=unsupported,suppliedEnvironment=fixtures,
        originalSkillDispatchVerified=False,originalLiveVisualEquivalenceVerified=False,minecraftRuntimeFilesWritten=False)
    (DEST/'data-remaining.js').write_text('window.D2_PULSE_REMAINING_DATA='+json.dumps(payload,ensure_ascii=False,allow_nan=False,separators=(',',':'))+';\n',encoding='utf-8')
    dependencies=['export_pulse_remaining_inputs.py','export_pulse_extra_inputs.py','export_pulse_html_inputs.py','check_original_pulse_cpu.py','grenade_vfx.py']
    tools=[]
    for name in dependencies:
        path=_project_path(Path(__file__)).with_name(name);b=path.read_bytes()
        tools.append(dict(path=path.relative_to(ROOT).as_posix(),bytes=len(b),sha256=sha(b)))
    outputs=[]
    for name in ['data-remaining.js']+[r['sampleFile'] for r in checks.values() if 'sampleFile' in r]:
        b=(DEST/name).read_bytes();outputs.append(dict(path=name,bytes=len(b),sha256=sha(b)))
    manifest=dict(schemaVersion=1,sourceFiles=list(FILES.values()),tools=tools,outputs=outputs,
        checks=checks,unsupported=unsupported,suppliedEnvironment=fixtures,mathImportAdapter=math_imports,
        nativeSampler='Frozen export_pulse_extra_inputs.ExtraEngine with explicit new host activation timeline; original 11E7E00 birth / 11E1760 count / 12710D0 VM and original update fragments',
        reusedFrozenLayerIds=list(reused),originalSkillDispatchVerified=False,
        originalLiveVisualEquivalenceVerified=False,minecraftRuntimeFilesWritten=False)
    save('inputs_manifest.json',manifest)


if __name__=='__main__':
    main()
