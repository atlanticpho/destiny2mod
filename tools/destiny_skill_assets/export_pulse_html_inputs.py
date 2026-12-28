"""Export original build-86657 CPU/VM samples for a manual HTML experiment.

No old preview exporter is imported. Unmodified original functions and bounded
update fragments execute in Unicorn. Manual starts/stops, identity frames, input
seed, dt, occupancy retirement, and recordWeight supply are explicit fixtures.
Only writes analysis/html_repro/data.js, manifests, samples and data_evidence/.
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

from check_original_pulse_cpu import Engine, ROOT, np, random_values
from grenade_vfx import array, sequence, u32
from unicorn.x86_const import *

SOURCE=_project_path(ROOT/'art/abilities/d2_pulse_86657')
DEST=SOURCE/'analysis/html_repro'
DT=np.float32(1/240)
SEED=123
FILES={}


def sha(data):return hashlib.sha256(data).hexdigest()


def source(path):
    data=path.read_bytes()
    FILES[path.relative_to(ROOT).as_posix()]=dict(path=path.relative_to(ROOT).as_posix(),
        sha256=sha(data),bytes=len(data))
    return data


def write(name,value,compact=False):
    (DEST/name).write_text(json.dumps(value,ensure_ascii=False,allow_nan=False,
        separators=(',',':') if compact else None,indent=None if compact else 2)+'\n',encoding='utf-8')


class SampleEngine(Engine):
    def __init__(self,tag):
        super().__init__()
        self.tag=tag
        self.program=source(SOURCE/'raw'/(tag+'.bin'))
        self.uc.mem_write(self.raw,self.program)
        self.banks[6]=self.raw+list(array(self.program,8,16,0x80800090))[0]
        self.qword(self.ctx,self.raw+0x80)
        for bank,pointer in enumerate(self.banks):
            for offset in (8,0x48):self.qword(self.ctx+offset+8*bank,pointer)
        cumulative=0
        for index,count in enumerate(struct.unpack_from('<8H',self.program,0x70)):
            self.uc.mem_write(self.wrapper+8+index*2,struct.pack('<H',cumulative));cumulative+=count
        assert self.program[0x46]==0
        self.call(0x1209270,[(UC_X86_REG_RCX,0),(UC_X86_REG_RDX,self.state+0x1C0)])
        self.seed=self.uc.reg_read(UC_X86_REG_RAX)
        assert self.seed==0x1FD6590
        self.qword(self.wrapper+0x40,self.seed);self.qword(self.env+0x10,self.seed)
        self.actor=self.base+0xC000;self.motion=self.base+0xD000;self.output_frame=self.base+0xE000
        self.qword(self.env+8,self.actor);self.uint(self.env+0x28,0)
        self.floats(self.frame,[0,0,0,1,0,0,0,1]);self.floats(self.output_frame,[0,0,0,1,0,0,0,1])
        self.bp=self.base+0x100000;self.sp=self.base+0x170000
        self.reset(SEED,0)
        self.uint(self.group+0xC8,1)
        self.stage(7);self.stage(0)
        # Original initializer's descriptor read and cvttss2si burst conversion.
        self.qword(self.sp+0x20,self.raw+0x80)
        for bank,pointer in enumerate(self.banks):self.qword(self.sp+0x28+bank*8,pointer)
        self.uc.reg_write(UC_X86_REG_RSP,self.sp);self.uc.reg_write(UC_X86_REG_RBX,self.state)
        self.fragment(0x120E47D,0x120E4A4)
        self.initial_burst=struct.unpack('<H',self.uc.mem_read(self.state+0x1BC,2))[0]
        self.seed_after_init=self.read_uint(self.seed)

    def fragment(self,start,end):
        self.uc.emu_start(start,end,count=200000)
        assert self.uc.reg_read(UC_X86_REG_RIP)==end

    def semantic(self,offset,write=False):
        bank,lane=self.program[0x80+offset:0x82+offset]
        assert bank<8
        return self.banks[bank]+lane*4

    def scalar(self,offset):return float(self.read_floats(self.semantic(offset),1)[0])

    def particle_save(self):return [bytes(self.uc.mem_read(self.banks[b],0x400)) for b in (0,1,2)]

    def particle_restore(self,banks):
        for bank,data in zip((0,1,2),banks):self.uc.mem_write(self.banks[bank],data)

    def birth(self):
        for bank in (0,1,2):self.uc.mem_write(self.banks[bank],bytes(0x400))
        before=self.read_uint(self.seed)
        self.call(0x11E7E00,[(UC_X86_REG_RCX,self.env),(UC_X86_REG_RDX,self.motion),
            (UC_X86_REG_R8,self.wrapper),(UC_X86_REG_R9,self.frame)],
            [(0x28,self.output_frame),(0x30,0),(0x38,0),(0x40,0),(0x48,1)])
        draws=8 if self.tag=='80BFB10F' else 3
        expected,_=random_values(before,draws)
        assert self.read_uint(self.seed)==expected
        return dict(banks=self.particle_save(),lifetime=self.scalar(0x0A),
            seedBefore=before,seedAfter=self.read_uint(self.seed),rngDraws=draws,
            rngPhases=([dict(phase='stage6',draws=5),dict(phase='positionSelector2',draws=3),
                dict(phase='velocitySelector3',draws=0)] if self.tag=='80BFB10F' else
                [dict(phase='stage6Empty',draws=0),dict(phase='positionSelector0',draws=0),
                 dict(phase='velocitySelector2EvenWhenSpeedZero',draws=3)]),
            birthAttributes=self.read_floats(self.banks[1],32).reshape(8,4).tolist(),
            initialState=self.read_floats(self.banks[0],4).tolist())

    def update(self,banks,dt):
        self.particle_restore(banks)
        before_position=self.read_floats(self.semantic(0x0C),3)
        before_velocity=self.read_floats(self.semantic(0x0E),3)
        old_age=self.scalar(0x54);lifetime=self.scalar(0x0A)
        # Reconstruct only the original fragment's local bank pointer tables.
        self.qword(self.bp-0x50,self.raw+0x80)
        for bank,pointer in enumerate(self.banks):
            self.qword(self.bp-0x48+bank*8,pointer);self.qword(self.bp-8+bank*8,pointer)
        self.uc.mem_write(self.sp,bytes(0x100))
        self.uc.reg_write(UC_X86_REG_RBP,self.bp);self.uc.reg_write(UC_X86_REG_RSP,self.sp)
        self.uc.reg_write(UC_X86_REG_RSI,self.raw)
        self.uc.reg_write(UC_X86_REG_RDI,self.actor)
        self.uc.reg_write(UC_X86_REG_RAX,0)
        self.floats(self.bp+0x340,[dt])
        self.floats(self.bp+0x1E0,[0,0,0,1])
        self.fragment(0x11E47DE,0x11E47FD)  # Native dt load and broadcast.
        self.fragment(0x11E49BD,0x11E49C9)  # Native float1 load; native xor zero.
        self.fragment(0x11E4C0F,0x11E4CDF)  # Native age update; stop before stage call.
        self.stage(4)
        self.uc.reg_write(UC_X86_REG_RSP,self.sp)
        self.fragment(0x11E4CE4,0x11E527A)  # Native integration, stop before rendering/cull path.
        age=self.scalar(0x54)
        expected_age=min(np.float32(old_age)+np.float32(np.float32(dt)/np.float32(lifetime)),np.float32(1))
        np.testing.assert_array_equal(np.float32(age),expected_age)
        # Both source programs have zero force magnitudes and disabled gravity.
        assert self.program[0x80+0x3E]==255
        assert self.scalar(0x28)==0 and self.scalar(0x2A)==0
        drag=np.float32(self.scalar(0x2C))
        expected_v=np.float32(np.float32(1)-np.clip(np.float32(drag*np.float32(dt)),0,1))*before_velocity
        expected_p=before_position+expected_v*np.float32(dt)
        velocity=self.read_floats(self.semantic(0x0E),3);position=self.read_floats(self.semantic(0x0C),3)
        np.testing.assert_allclose(velocity,expected_v,rtol=2e-6,atol=2e-8)
        np.testing.assert_allclose(position,expected_p,rtol=2e-6,atol=2e-8)
        attrs=self.read_floats(self.banks[1],32).reshape(8,4)
        assert self.scalar(0)==age
        return self.particle_save(),dict(age=age,attributes=attrs.tolist(),position=position.tolist(),
            velocity=velocity.tolist(),ageError=float(abs(age-float(expected_age))),
            attributesBits=attrs.view(np.uint32).tolist(),
            state0=self.read_floats(self.banks[0],4).tolist(),
            state0Bits=self.read_floats(self.banks[0],4).view(np.uint32).tolist(),
            positionError=float(np.max(abs(position-expected_p))),velocityError=float(np.max(abs(velocity-expected_v))))

    def count(self,dt,occupancy,enabled):
        self.uint(self.group+0xA8,occupancy)
        # Counting sees one group; birth separately supplies zero attachment
        # groups to the original adjustment branch. These are scratch inputs.
        self.uint(self.env+0x28,1)
        self.call(0x11E1760,[(UC_X86_REG_RCX,self.env),(UC_X86_REG_RDX,int(enabled)),
            (UC_X86_REG_R8,0),(UC_X86_REG_R9,0)],
            [(0x28,1),(0x30,0),(0x38,int.from_bytes(struct.pack('<f',dt),'little')),(0x40,0),(0x48,0)])
        result=self.read_uint(self.group+0xBC)
        self.uint(self.env+0x28,0)
        return result


def timeline(kind,tag):
    engine=SampleEngine(tag);alive=[];births=[];frames=[];native_checks=[]
    for index in range(241):
        time=index/240;dt=np.float32(0 if index==0 else DT);retired=[]
        engine.floats(engine.semantic(4),[min(time/.4,1)])
        engine.stage(1)
        for particle in alive:
            particle['banks'],sample=engine.update(particle['banks'],dt)
            particle['sample']=sample
            native_checks.append(dict(frame=index,id=particle['id'],**sample))
        # This host retirement policy supplies occupancy to the native counter;
        # the original compact/recycle allocator and full flags are not executed.
        retired=[p['id'] for p in alive if p['sample']['age']>=1]
        alive=[p for p in alive if p['id'] not in retired]
        enabled=(time<.4) if kind=='lightning' else index==0
        occupancy=len(alive);queued=engine.count(dt,occupancy,enabled)
        for _ in range(queued):
            birth=engine.birth();birth.update(id=len(births),bornAt=time)
            stored={k:v for k,v in birth.items() if k!='banks'}
            births.append(stored)
            banks,sample=engine.update(birth['banks'],np.float32(0))
            alive.append(dict(id=birth['id'],bornAt=time,lifetime=birth['lifetime'],banks=banks,sample=sample))
            native_checks.append(dict(frame=index,id=birth['id'],**sample))
        particles=[]
        for particle in alive:
            sample=particle['sample'];attrs=sample['attributes']
            particles.append(dict(id=particle['id'],bornAt=particle['bornAt'],lifetime=particle['lifetime'],
                ageSeconds=float(np.float32(sample['age'])*np.float32(particle['lifetime'])),
                age=sample['age'],position=sample['position'],velocity=sample['velocity'],attributes=attrs,
                atlasRandom=attrs[5][3] if kind=='lightning' else None,
                atlasIndex=min(3,int(math.floor(4*attrs[5][3]))) if kind=='lightning' else None))
        frame=dict(time=time,dt=float(dt),birthCount=queued,retiredIds=retired,occupancyBeforeBirth=occupancy,
            emitterEnabled=enabled,emitterBank5=engine.read_floats(engine.state,28).reshape(7,4).tolist(),
            recordWeight=1,recordWeightSupply='HTML experiment supplies 1; selected original definitions contain constant 1; actual draw applicability unresolved.',
            rngState=engine.read_uint(engine.seed),fractionalRemainder=float(engine.read_floats(engine.state+0x1AC,1)[0]),particles=particles)
        frames.append(frame)
    result=dict(program=tag,particle='80F2F00E' if kind=='lightning' else '80FC707E',
        sequence='80F2F014' if kind=='lightning' else '80BC051A',workIndex=2,
        frames=frames,manualActivation=True,sourceWorkDurationField=.4000000059604645 if kind=='lightning' else .00009999999747378752,
        emitterDurationSupplied=.4 if kind=='lightning' else 0,
        sourceParticleLifetimeIsIndependentOfWorkDuration=True)
    checks=dict(kind=kind,program=tag,initialBurst=engine.initial_burst,seed=SEED,
        seedAfterEmitterInitialization=engine.seed_after_init,births=births,nativeFloat32Samples=native_checks,
        maxAgeError=max(r['ageError'] for r in native_checks),
        maxPositionError=max(r['positionError'] for r in native_checks),
        maxVelocityError=max(r['velocityError'] for r in native_checks),
        maxAlive=max(len(f['particles']) for f in frames),totalBirths=len(births),
        nativeFragmentsAreNotTheCompleteUpdateOrAllocator=True)
    return result,checks,engine


def cross_checks(lightning_samples):
    previous=json.loads(source(SOURCE/'analysis/cpu_oracle/native_check.json'))
    reference=next(r for r in previous['birth']['records'] if r['seed']==SEED and r['emitter_normalized_age']==0)
    first=lightning_samples['births'][0]
    assert first['lifetime']==reference['lifetime']
    assert first['birthAttributes'][5][3]==reference['atlas_random']
    np.testing.assert_allclose(first['birthAttributes'][2][:3],reference['local_position'][:3],rtol=2e-6,atol=1e-7)
    np.testing.assert_allclose(first['birthAttributes'][1][:3],reference['local_velocity'][:3],rtol=2e-6,atol=1e-7)
    history=previous['history']['consecutive_births']
    for birth,row in zip(lightning_samples['births'],history):
        assert birth['seedAfter']==row['final_seed']
        assert birth['birthAttributes'][5][3]==row['atlas_random']
    shell_reference=json.loads(source(SOURCE/'analysis/shell/native_vm_checks.json'))
    shell_engine=SampleEngine('80BFB111');birth=shell_engine.birth()
    maximum=0.
    for row in shell_reference['age_records']:
        shell_engine.particle_restore(birth['banks'])
        shell_engine.floats(shell_engine.semantic(0x54),[row['age']])
        _,sample=shell_engine.update(shell_engine.particle_save(),np.float32(0))
        values=np.asarray(sample['attributes'][:6],np.float32)
        expected=np.asarray(row['bank1'],np.float32)
        np.testing.assert_array_equal(values,expected)
        maximum=max(maximum,float(np.max(abs(values-expected))))
    return dict(priorBirthOracleFirstBirthMatched=True,
        priorContinuousSharedRngBirthsMatched=len(lightning_samples['births']),
        priorShellStage4AgesMatched=len(shell_reference['age_records']),shellMaxAbsoluteError=maximum,
        scope='Independent prior saved oracle fixtures; no live input or rendered-image equivalence.')


def original_evidence():
    import capstone
    folder=DEST/'data_evidence';folder.mkdir(exist_ok=True)
    text=source(_project_path(ROOT/'build/native-d2-probe/text-1000.bin'))
    cs=capstone.Cs(capstone.CS_ARCH_X86,capstone.CS_MODE_64)
    ranges=[('dt_load_broadcast',0x11E47DE,0x11E47FD),
        ('native_float_one_zero',0x11E49BD,0x11E49C9),
        ('age_before_stage4',0x11E4C0F,0x11E4CDF),
        ('motion_after_stage4',0x11E4CE4,0x11E527A),
        ('burst_descriptor_conversion',0x120E47D,0x120E4A4),
        ('native_mask_initializer',0x12744C6,0x1274585),
        ('original_birth_complete',0x11E7E00,0x11E8392),
        ('original_spawn_counter_complete',0x11E1760,0x11E18FE)]
    rows=[]
    for name,start,end in ranges:
        blob=text[start-0x1000:end-0x1000]
        decoded=list(cs.disasm(blob,start));assert sum(i.size for i in decoded)==len(blob)
        (folder/(name+'.bin')).write_bytes(blob)
        (folder/(name+'.asm')).write_text(''.join(f'{i.address:08X} {i.bytes.hex()} {i.mnemonic} {i.op_str}\n' for i in decoded),encoding='ascii')
        rows.append(dict(name=name,startRva=f'{start:08X}',endExclusiveRva=f'{end:08X}',
            bytes=len(blob),sha256=sha(blob),
            path=(folder/(name+'.bin')).relative_to(ROOT).as_posix()))
    return rows


def parameters(tag):
    data=source(SOURCE/'raw'/(tag+'.bin'))
    return dict(program=tag,sha256=sha(data),defaultBank=6,
        defaults=[dict(offset=o,values=list(struct.unpack_from('<4f',data,o)),bits=data[o:o+16].hex())
            for o in array(data,8,16,0x80800090)],
        stageByteCounts=list(struct.unpack_from('<8H',data,0x70)),
        positionSelector=data[0x115],velocitySelector=data[0x116],
        sourceFlagBytes=dict(offset=0x140,bits=data[0x140:0x14B].hex()),
        semantics=[dict(offset=o,bank=data[0x80+o],scalar=data[0x81+o]) for o in range(0,0x6E,2)])


def model_metadata():
    geometry=json.loads(source(SOURCE/'analysis/shell/80FDBE60_geometry.json'))
    previous=json.loads(source(SOURCE/'analysis/shell/source_manifest.json'))['inputs']
    tags=('80FDBE61','80FDBE60','80FDBE5D','80FDBE5F',geometry['vertex_payload'],geometry['index_payload'])
    for tag in tags:
        record=previous[tag];blob=source(_project_path(ROOT/record['path']))
        assert sha(blob)==record['sha256'] and len(blob)==record['bytes']
    assert geometry['vertex_count']==559 and geometry['index_count']==2880
    return dict(layout=geometry['layout'],model=geometry['model'],vertexCount=559,indexCount=2880,
        sourceStride=geometry['stride'],modelScale=geometry['model_scale']['value'],
        modelTranslation=geometry['model_translation']['value'],uvScale=geometry['uv_scale']['value'],
        uvTranslation=geometry['uv_translation']['value'],
        originalLocalRadius=1,radiusAttribute='attributes[4][2] (VS v4.z)',
        originalPassCullBlendAndWorldUnitsVerified=False,
        geometryAssetIsExportedSeparatelyByRenderer=True)


def main():
    DEST.mkdir(parents=True,exist_ok=True)
    lightning,lightning_samples,le=timeline('lightning','80BFB10F')
    shell,shell_samples,se=timeline('shell','80BFB111')
    assert lightning_samples['initialBurst']==15 and shell_samples['initialBurst']==1
    assert shell_samples['totalBirths']==1
    oracle_cross_checks=cross_checks(lightning_samples)
    evidence=original_evidence()
    for layer in (lightning,shell):
        graph=sequence(layer['sequence'],source(SOURCE/'raw'/(layer['sequence']+'.bin')),{})
        node=graph['work'][2]
        assert node['duration_seconds']==layer['sourceWorkDurationField']
        layer['sourceWorkStartField']=node['start_seconds']
        layer['sourceWorkNodeOffset']=node['node_offset']
    program_parameters=[parameters('80BFB10F'),parameters('80BFB111')]
    shell['model']=model_metadata()
    write('cpu_samples.json',lightning_samples)
    write('shell_samples.json',shell_samples)
    supplied=[dict(name='activation',value='Independent single manual starts at t=0; lightning enabled [0,.4), shell initial step only.',verifiedOriginalLiveInput=False),
        dict(name='dt',value=float(DT),frameCount=241,timeUnit='seconds in this experiment',verifiedOriginalLiveInput=False),
        dict(name='initialSharedSeed',value=SEED,perLayerIndependentRuns=True,sourceAddress='01FD6590',verifiedOriginalLiveInput=False),
        dict(name='initialEmitterState',value=[1,0,0,0],bank=5,nativeStage7And0ThenStage1MayWriteIt=True,verifiedOriginalLiveInput=False),
        dict(name='identityFrames',quaternion=[0,0,0,1],translation=[0,0,0],scale=1,attachmentGroupCount=0,inheritedMotion=0,verifiedOriginalLiveInput=False),
        dict(name='counterEnvironment',activeGroupCount=1,suppress=0,flags=0,inhibition=0,optionalPointer=0,verifiedOriginalLiveInput=False),
        dict(name='nativeUpdateSubset',value='Prepared original bank tables, identity inverse frame, zero late attachment flags; stopped before output/culling/draw and allocator.',verifiedOriginalLiveInput=False),
        dict(name='retirement',value='Host removes particle at native normalized age >=1, then supplies live occupancy; native recycler not executed.',verifiedOriginalLiveInput=False),
        dict(name='emitterNormalizedAge',value='Host min(t/.4,1), provided through original semantic; .4 is preview enable choice based on stored work field, not proven runtime duration.',verifiedOriginalLiveInput=False),
        dict(name='recordWeight',value=1,sourceDefinitionsConstantOne=True,actualDrawApplicabilityVerified=False)]
    provenance=dict(build=86657,unmodifiedNativeText=True,liveSkillDispatchVerified=False,
        originalFunctions=['01209270','012710D0','011E7E00','011E1760'],
        originalUpdateFragments=[['011E47DE','011E47FD'],['011E49BD','011E49C9'],['011E4C0F','011E4CDF'],['011E4CE4','011E527A']],
        old160ParticlePreviewInputsUsed=False,sourceBirthPositionIsNotFixedCenterForLightning=True,
        actualSharedRngInterleavingVerified=False,completeNativeUpdateAndRecyclerExecuted=False,
        sourceWorkFieldsAreNotParticleLifetime=True,nativeDefinitionWeightIsNotOpacity=True,
        actualRecordWeightDrawApplicabilityVerified=False,
        nativeStageOrder=dict(emitterInitialization=[7,0,'original burst conversion'],
            emitterUpdate=[1],birth=[6,2,'native position selector','native velocity selector',3,'native transforms'],
            particleUpdate=['native normalized age',4,'native motion integration']),
        emitterInitializationRngDraws=dict(lightning=0,shell=1),
        frameClock='time=index/240; dt passed to original CPU is float32(1/240); age is native accumulated/clamped state.',
        attributesAreOriginalFloat32Bank1Values=True)
    data=dict(schemaVersion=1,durationSeconds=1,dt=float(DT),lightning=lightning,shell=shell,
        provenance=provenance,suppliedEnvironment=supplied)
    text='window.D2_PULSE_DATA = '+json.dumps(data,ensure_ascii=False,allow_nan=False,separators=(',',':'))+';\n'
    (DEST/'data.js').write_text(text,encoding='utf-8')
    for name in ('text-1000.bin','rdata.bin','data.bin'):source(_project_path(ROOT/'build/native-d2-probe'/name))
    for path in (SOURCE/'raw/80F2F00E.bin',SOURCE/'raw/80FC707E.bin',SOURCE/'raw/80F2F014.bin',SOURCE/'raw/80BC051A.bin',
        SOURCE/'analysis/record_definitions/audit.json',SOURCE/'analysis/shell/80FDBE60_geometry.json',
        SOURCE/'analysis/shell/native_vm_checks.json',SOURCE/'analysis/cpu_oracle/native_check.json'):
        source(path)
    tools=[]
    for path in (_project_path(Path(__file__)),_project_path(ROOT/'tools/destiny_skill_assets/check_original_pulse_cpu.py'),_project_path(ROOT/'tools/destiny_skill_assets/grenade_vfx.py')):
        blob=path.read_bytes();tools.append(dict(path=path.relative_to(ROOT).as_posix(),sha256=sha(blob),bytes=len(blob)))
    outputs=[]
    for name in ('data.js','cpu_samples.json','shell_samples.json'):
        blob=(DEST/name).read_bytes();outputs.append(dict(path=(DEST/name).relative_to(ROOT).as_posix(),sha256=sha(blob),bytes=len(blob)))
    manifest=dict(schemaVersion=1,sourceFiles=list(FILES.values()),tools=tools,outputs=outputs,
        native=provenance,nativeCodeEvidence=evidence,programParameters=program_parameters,
        suppliedEnvironment=supplied,crossChecks=oracle_cross_checks,
        storeMaskInitialization=dict(start='012744C6',endExclusive='01274585',bits=le.store_masks,crtOnceLockExecuted=False,threadTlsStateSupplied=True),
        timeline=dict(framesPerLayer=241,durationSeconds=1,dt=float(DT),
            lightningBirths=lightning_samples['totalBirths'],shellBirths=shell_samples['totalBirths'],
            lightningMaxAlive=lightning_samples['maxAlive'],shellMaxAlive=shell_samples['maxAlive']),
        float32Checks=dict(lightning={k:lightning_samples[k] for k in ('maxAgeError','maxPositionError','maxVelocityError')},
            shell={k:shell_samples[k] for k in ('maxAgeError','maxPositionError','maxVelocityError')}),
        sourceDefinitionWeightIsNotOpacity=True,actualDrawApplicabilityVerified=False,
        readyToClaimOriginalVisualEquivalence=False,minecraftRuntimeFilesWritten=False)
    write('inputs_manifest.json',manifest)
    (DEST/'data_evidence/输入与原代码边界.md').write_text('''# HTML 输入：原 CPU/VM 与实验供应边界

本工具输出两层各自单次手动启动的 1 秒时间线，241 帧/层。浏览器 clock 为 `index/240`，传入原 CPU 的 dt 是 float32(1/240)；这不是现场手雷周期。闪电启用 `[0,.4)`，球壳仅启用起始步骤；`.4` 是预览选择，独立保留原 work duration 字段，粒子寿命由原语义读取。球壳原默认寿命约 `.65`，闪电由原 stage2 随机取约 `.08..0.1` 秒。

原未修改函数执行共享 seed 选择 `1209270`、完整出生 `11E7E00`、计数 `11E1760`、VM `12710D0`。每层独立供应 seed=123，连续保留同一原共享地址 `01FD6590`，并不证明两层在游戏内的真实交错。闪电每次出生 stage6 五次随机、position selector2 的形状取样三次随机，velocity selector3 不追加抽样；球壳初始化 stage7 一次，position selector0 不抽样，每次 velocity selector2 三次，即使速度为零也消耗这些抽样。

每个粒子执行原年龄片段 `11E4C0F..11E4CDF`、原 stage4、原运动积分 `11E4CE4..11E527A`。dt 与 1/0 常量由另两段原指令加载；原 bank6 未改。仅准备这组片段需要的 bank 指针表、identity inverse frame、关闭晚期 attachment 条件，没有执行完整更新循环、输出/culling、绘制、压缩或回收 allocator。宿主在原 normalized age>=1 时删除粒子，并将活跃数量供应给原计数函数；因此 occupancy/回收策略属于实验输入。

计数时供应一个 group，出生时供应空 attachment group；emitter/output frame 均为单位四元数、零平移、单位 scale，继承运动为零。计数 suppress/flags/inhibition/optional pointer 均供应零。emitter normalized age 由宿主 min(t/.4,1) 供应；emitterBank5.z 等后续值来自原 stage。实际现场 flags、seed producer、attachment/frame producer 和 event 未证明。

`recordWeight=1` 是 HTML 供应值。两份候选原定义包含常量 1，仍不能证明此值对当前实际 draw 的适用性；它不是 opacity。球壳使用原模型559顶点/2880索引，粒子缩放为原 VS 的 v4.z；模型及纹理导出由独立 renderer 负责。

`cpu_samples.json` / `shell_samples.json` 保存出生 seed 前后、原 lifetime、属性与每次更新 float32 bits。22 次连续闪电 RNG/atlas 与旧 CPU oracle 一致；球壳101个既有 stage4 年龄样本与新片段路径逐位一致。原片段 bin/asm、source/section/helper SHA、原参数和所有供应输入见 `inputs_manifest.json`。这些验证不包含原版屏幕视觉等价或真实技能调度。
''',encoding='utf-8')
    print(json.dumps(dict(status='passed',timeline=manifest['timeline'],checks=manifest['float32Checks'])))


if __name__=='__main__':main()
