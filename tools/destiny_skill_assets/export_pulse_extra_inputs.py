"""Sample additional original build-86657 CPU particle candidates for HTML.

Writes analysis/html_layers only. Original bytes and frozen two-layer preview
are unchanged. Manual enables, clocks, identity frames and seed are fixtures.
Unsupported programs are explicitly reported rather than synthesized.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import ctypes
import json
import math
import struct
from pathlib import Path

from check_original_pulse_cpu import Engine, ROOT, np, random_values
from export_pulse_html_inputs import SampleEngine
from grenade_vfx import array, sequence
from unicorn import UC_HOOK_CODE
from unicorn.x86_const import *

SOURCE = _project_path(ROOT / 'art/abilities/d2_pulse_86657')
DEST = SOURCE / 'analysis/html_layers'
DT = np.float32(1/240)
SEED = 123
INPUTS = {}
MATH_IMPORTS = {0x187E958:(0x3CC7E78,'cosf'),0x187E964:(0x3CC7E60,'sinf')}
LAYERS = [
    dict(id='burst_core', sequence='80F2F014', workIndex=0, particle='80F2EFFD', program='80F2EFF9', material='80F2EFFC'),
    dict(id='core_sheet', sequence='80F2F014', workIndex=3, particle='80F2F001', program='80F2F000', material='80FDA820'),
    dict(id='core_network', sequence='80F2F014', workIndex=5, particle='80F2F003', program='80F2F002', material='80FEA01D'),
    dict(id='shell_rays', sequence='80BC051A', workIndex=3, particle='80FC7080', program='80BFB113', material=None),
    dict(id='radial_particles', sequence='80BC051A', workIndex=4, particle=None, program='80BFB11E', material=None),
]


def sha(data):
    return hashlib.sha256(data).hexdigest()


def source(path):
    data = path.read_bytes()
    INPUTS[path.relative_to(ROOT).as_posix()] = dict(path=path.relative_to(ROOT).as_posix(), bytes=len(data), sha256=sha(data))
    return data


def draws_between(before, after, limit=4096):
    state = before
    for count in range(limit+1):
        if state == after:
            return count
        state = (state*1664525+1013904223)&0xffffffff
    raise ValueError(f'Seed transition not on original LCG within {limit} steps: {before:08X}->{after:08X}')


def original_import_evidence():
    path=_project_path(Path('E:/OLDD2/111/destiny2.exe'))
    records=[]
    with path.open('rb') as handle:
        def read(offset,size):
            handle.seek(offset)
            return handle.read(size)
        pe=struct.unpack_from('<I',read(0,64),60)[0]
        header=read(pe,24)
        count=struct.unpack_from('<H',header,6)[0]
        optional_size=struct.unpack_from('<H',header,20)[0]
        optional=read(pe+24,optional_size)
        assert struct.unpack_from('<H',optional,0)[0]==0x20b
        sections=[struct.unpack_from('<4I',read(pe+24+optional_size+i*40,40),8) for i in range(count)]
        def file_offset(rva):
            for virtual_size,virtual_address,raw_size,raw_offset in sections:
                if virtual_address<=rva<virtual_address+max(virtual_size,raw_size):
                    return raw_offset+rva-virtual_address
            raise ValueError(f'RVA not in file section {rva:08X}')
        def name(rva):
            return read(file_offset(rva),200).split(b'\0')[0].decode('ascii')
        import_rva,import_size=struct.unpack_from('<2I',optional,120)
        wanted={iat:function for iat,function in MATH_IMPORTS.values()}
        for index in range(import_size//20):
            ilt,_,_,dll,iat=struct.unpack('<5I',read(file_offset(import_rva)+index*20,20))
            if not dll:
                break
            for slot in range(10000):
                value=struct.unpack('<Q',read(file_offset(ilt)+slot*8,8))[0]
                if not value:
                    break
                address=iat+slot*8
                if address in wanted:
                    function=name(value+2)
                    assert function==wanted[address]
                    raw=read(file_offset(ilt)+slot*8,8)
                    records.append(dict(iatRva=f'{address:08X}',function=function,dll=name(dll),
                        sourceThunkHex=raw.hex(),nameRecordHex=read(file_offset(value),len(function)+3).hex()))
    assert len(records)==len(wanted)
    with path.open('rb') as handle:
        original_sha=hashlib.file_digest(handle,'sha256').hexdigest()
    dll=_project_path(Path('C:/Windows/System32/ucrtbase.dll'))
    with dll.open('rb') as handle:
        host_sha=hashlib.file_digest(handle,'sha256').hexdigest()
    return dict(originalExecutable=dict(path=str(path),bytes=path.stat().st_size,sha256=original_sha),
        imports=records,hostRuntime=dict(path=str(dll),sha256=host_sha,bytes=dll.stat().st_size),
        adapter='At the original import jump stub only, evaluate current Windows ucrtbase float sinf/cosf and return using original stack. Original IAT binding was not captured; current OS math runtime is an explicit dependency.')


class ExtraEngine(SampleEngine):
    def __init__(self, tag):
        super().__init__(tag)
        self.attribute_count = self.program[0x142]
        assert 1 <= self.attribute_count <= 64
        self.phase_trace = []
        self.pending = []
        self.record_phases = False
        self.default_count = len(list(array(self.program,8,16,0x80800090)))
        self.math_calls=[]
        self.crt=ctypes.CDLL('ucrtbase.dll')
        self.math_functions={}
        for _,name in MATH_IMPORTS.values():
            function=getattr(self.crt,name)
            function.argtypes=[ctypes.c_float]
            function.restype=ctypes.c_float
            self.math_functions[name]=function
        self.uc.hook_add(UC_HOOK_CODE, self.trace_phase)
        self.uc.ctl_flush_tb()

    def defaults(self):
        return self.read_floats(self.banks[6],self.default_count*4).reshape(self.default_count,4).tolist()

    def native_bank_snapshot(self):
        return dict(attributes=self.attributes().tolist(),
            bank2=self.read_floats(self.banks[2],64).reshape(16,4).tolist(),
            bank3=self.read_floats(self.banks[3],64).reshape(16,4).tolist(),
            bank6=self.defaults())

    def trace_phase(self, uc, address, size, user_data):
        if address in MATH_IMPORTS:
            _,name=MATH_IMPORTS[address]
            argument_bits=uc.reg_read(UC_X86_REG_XMM0)&0xffffffff
            argument=struct.unpack('<f',struct.pack('<I',argument_bits))[0]
            result=self.math_functions[name](argument)
            result_bits=struct.unpack('<I',struct.pack('<f',result))[0]
            self.math_calls.append(dict(stubRva=f'{address:08X}',function=name,
                argument=argument,argumentBits=argument_bits,result=result,resultBits=result_bits))
            rsp=uc.reg_read(UC_X86_REG_RSP)
            uc.reg_write(UC_X86_REG_XMM0,result_bits)
            uc.reg_write(UC_X86_REG_RIP,struct.unpack('<Q',uc.mem_read(rsp,8))[0])
            uc.reg_write(UC_X86_REG_RSP,rsp+8)
            return
        if not self.record_phases:
            return
        # Observe real entries and real return addresses in the original full
        # birth function. No stand-in stage execution or replacement RNG.
        for item in self.pending[::-1]:
            if address == item['returnRva'] and uc.reg_read(UC_X86_REG_RSP) == item['entryRsp']+8:
                after = self.read_uint(self.seed)
                self.phase_trace.append(dict(phase=item['phase'], seedBefore=item['seedBefore'], seedAfter=after,
                    rngDraws=draws_between(item['seedBefore'], after), entryRva=f"{item['entryRva']:08X}", returnRva=f'{address:08X}',
                    nativeBankSnapshot=self.native_bank_snapshot()))
                self.pending.remove(item)
        phase = None
        if address == 0x12710D0:
            phase = 'stage'+str(uc.reg_read(UC_X86_REG_RDX))
        elif address == 0x11E13F0:
            phase = 'positionSelector'+str(self.program[0x115])
        elif address == 0x11E1050:
            phase = 'velocitySelector'+str(self.program[0x116])
        if phase:
            rsp = uc.reg_read(UC_X86_REG_RSP)
            self.pending.append(dict(phase=phase, entryRva=address, entryRsp=rsp,
                returnRva=struct.unpack('<Q',uc.mem_read(rsp,8))[0], seedBefore=self.read_uint(self.seed)))

    def attributes(self):
        result = self.read_floats(self.banks[1],self.attribute_count*4).reshape(self.attribute_count,4)
        assert np.isfinite(result).all(), f'{self.tag}: non-finite bank1 attributes'
        return result

    def birth(self):
        for bank in (0,1,2):
            self.uc.mem_write(self.banks[bank],bytes(0x400))
        before = self.read_uint(self.seed)
        self.phase_trace = []
        self.pending = []
        self.record_phases = True
        try:
            self.call(0x11E7E00,[(UC_X86_REG_RCX,self.env),(UC_X86_REG_RDX,self.motion),
                (UC_X86_REG_R8,self.wrapper),(UC_X86_REG_R9,self.frame)],
                [(0x28,self.output_frame),(0x30,0),(0x38,0),(0x40,0),(0x48,1)])
        finally:
            self.record_phases = False
        assert not self.pending, self.pending
        after = self.read_uint(self.seed)
        draws = draws_between(before,after)
        assert draws == sum(x['rngDraws'] for x in self.phase_trace)
        expected, _ = random_values(before,draws)
        assert after == expected
        lifetime = self.scalar(0x0A)
        assert math.isfinite(lifetime) and lifetime > 0, f'{self.tag}: unsupported lifetime {lifetime}'
        return dict(banks=self.particle_save(), lifetime=lifetime, seedBefore=before, seedAfter=after,
            rngDraws=draws, rngPhases=list(self.phase_trace), birthAttributes=self.attributes().tolist(),
            initialState=self.read_floats(self.banks[0],4).tolist())

    def update(self,banks,dt):
        self.particle_restore(banks)
        old_age = self.scalar(0x54)
        lifetime = self.scalar(0x0A)
        self.qword(self.bp-0x50,self.raw+0x80)
        for bank,pointer in enumerate(self.banks):
            self.qword(self.bp-0x48+bank*8,pointer)
            self.qword(self.bp-8+bank*8,pointer)
        self.uc.mem_write(self.sp,bytes(0x100))
        self.uc.reg_write(UC_X86_REG_RBP,self.bp)
        self.uc.reg_write(UC_X86_REG_RSP,self.sp)
        self.uc.reg_write(UC_X86_REG_RSI,self.raw)
        self.uc.reg_write(UC_X86_REG_RDI,self.actor)
        self.uc.reg_write(UC_X86_REG_RAX,0)
        self.floats(self.bp+0x340,[dt])
        self.floats(self.bp+0x1E0,[0,0,0,1])
        self.fragment(0x11E47DE,0x11E47FD)
        self.fragment(0x11E49BD,0x11E49C9)
        self.fragment(0x11E4C0F,0x11E4CDF)
        self.stage(4)
        self.uc.reg_write(UC_X86_REG_RSP,self.sp)
        self.fragment(0x11E4CE4,0x11E527A)
        age = self.scalar(0x54)
        expected_age = min(np.float32(old_age)+np.float32(np.float32(dt)/np.float32(lifetime)),np.float32(1))
        np.testing.assert_array_equal(np.float32(age),expected_age)
        assert 0 <= age <= 1
        attrs = self.attributes()
        assert self.scalar(0) == age, 'Native age output descriptor differs from normalized-age descriptor'
        position = self.read_floats(self.semantic(0x0C),3)
        velocity = self.read_floats(self.semantic(0x0E),3)
        assert np.isfinite(position).all() and np.isfinite(velocity).all()
        output_bank,output_scalar = self.program[0x80:0x82]
        if output_bank == 1:
            assert attrs.ravel()[output_scalar] == age
        return self.particle_save(),dict(age=age, attributes=attrs.tolist(), attributesBits=attrs.view(np.uint32).tolist(),
            position=position.tolist(), velocity=velocity.tolist(), ageError=float(abs(age-float(expected_age))))


def resolve_layers():
    result = []
    for configured in LAYERS:
        layer = dict(configured)
        blob = source(SOURCE/'raw'/(layer['sequence']+'.bin'))
        node = sequence(layer['sequence'],blob,{})['work'][layer['workIndex']]
        candidates = [p for p in node['particle_systems'] if not p['empty']]
        matches = []
        for particle in candidates:
            b = source(SOURCE/'raw'/(particle['tag']+'.bin'))
            program, = struct.unpack_from('<I',b,0)
            if f'{program:08X}' == layer['program']:
                matches.append((particle,b))
        assert len(matches)==1, (layer,matches)
        particle,b = matches[0]
        layer.update(particle=particle['tag'],material=f'{struct.unpack_from("<I",b,20)[0]:08X}',
            sourceWorkStartField=node['start_seconds'],sourceWorkDurationField=node['duration_seconds'],
            sourceWorkNodeOffset=node['node_offset'], sourceParticleFieldOffset=particle['offset'])
        layer['computeFields']={f'{o:02X}':f'{struct.unpack_from("<I",b,o)[0]:08X}' for o in (4,8,16)}
        layer['gpuParticlePath']=any(v!='FFFFFFFF' for v in layer['computeFields'].values())
        source(SOURCE/'raw'/(layer['program']+'.bin'))
        result.append(layer)
    return result


def timeline(layer):
    if layer['gpuParticlePath']:
        raise ValueError('Original particle declares GPU compute birth/update/prepare resources; CPU birth is not its particle initializer')
    engine = ExtraEngine(layer['program'])
    # Inspect original stages and descriptors; clock policy remains explicit.
    work_start = layer['sourceWorkStartField']
    work_duration = layer['sourceWorkDurationField']
    duration = max(1.,work_start+work_duration+.75)
    count = math.ceil(duration*240)+1
    alive=[];births=[];frames=[];updates=[]
    for index in range(count):
        time=index/240
        dt=np.float32(0 if index==0 else DT)
        local=time-work_start
        clock=min(max(local/max(work_duration,float(DT)),0),1)
        engine.floats(engine.semantic(4),[clock])
        engine.stage(1)
        for p in alive:
            p['banks'],p['sample']=engine.update(p['banks'],dt)
            updates.append(dict(frame=index,id=p['id'],**p['sample']))
        retired=[p['id'] for p in alive if p['sample']['age']>=1]
        alive=[p for p in alive if p['id'] not in retired]
        enabled=local>=0 and (local<work_duration or index==round(work_start*240))
        occupancy=len(alive)
        queued=engine.count(dt,occupancy,enabled)
        assert queued<=2048, (layer['id'],queued)
        for _ in range(queued):
            birth=engine.birth()
            birth.update(id=len(births),bornAt=time)
            births.append({k:v for k,v in birth.items() if k!='banks'})
            banks,sample=engine.update(birth['banks'],np.float32(0))
            alive.append(dict(id=birth['id'],bornAt=time,lifetime=birth['lifetime'],banks=banks,sample=sample))
            updates.append(dict(frame=index,id=birth['id'],**sample))
        particles=[dict(id=p['id'],bornAt=p['bornAt'],lifetime=p['lifetime'],age=p['sample']['age'],
            ageSeconds=float(np.float32(p['sample']['age'])*np.float32(p['lifetime'])),
            attributes=p['sample']['attributes'],position=p['sample']['position'],velocity=p['sample']['velocity']) for p in alive]
        frames.append(dict(time=time,dt=float(dt),birthCount=queued,retiredIds=retired,occupancyBeforeBirth=occupancy,
            emitterEnabled=enabled,emitterBank5=engine.read_floats(engine.state,28).reshape(7,4).tolist(),
            nativeBank6=engine.defaults(),recordWeight=1, rngState=engine.read_uint(engine.seed),particles=particles))
    assert births, 'Original native counter produced no particles under supplied inputs'
    descriptors={f'{o:02X}':dict(bank=engine.program[0x80+o],scalar=engine.program[0x81+o]) for o in range(0,0x6E,2)}
    payload=dict(layer,attributeCount=engine.attribute_count,frames=frames,manualActivation=True,
        sourceSemantics=descriptors,emitterDurationSupplied=work_duration,playbackDurationSeconds=(count-1)/240,
        nativeStageByteCounts=list(struct.unpack_from('<8H',engine.program,0x70)),
        positionSelector=engine.program[0x115],velocitySelector=engine.program[0x116],
        originalLiveEventVerified=False,layerRoleVerified=False)
    sample=dict(id=layer['id'],program=layer['program'],initialBurst=engine.initial_burst,
        initialSeed=SEED,seedAfterEmitterInitialization=engine.seed_after_init,
        initializationRngDraws=draws_between(SEED,engine.seed_after_init),births=births,
        totalBirths=len(births),maxAlive=max(len(f['particles']) for f in frames),
        maxAgeError=max(r['ageError'] for r in updates),attributeCount=engine.attribute_count,nativeUpdates=updates,
        finite=True,sourceSemantics=descriptors,nativeCodeSources=engine.sources)
    sample['hostMathCalls']=engine.math_calls
    return payload,sample


def main():
    DEST.mkdir(parents=True,exist_ok=True)
    import_evidence=original_import_evidence()
    successful={};checks={};unsupported=[]
    for layer in resolve_layers():
        try:
            data,samples=timeline(layer)
            successful[layer['id']]=data
            sample_name=layer['id']+'_samples.json'
            (DEST/sample_name).write_text(json.dumps(samples,ensure_ascii=False,allow_nan=False,indent=2)+'\n',encoding='utf-8')
            checks[layer['id']]={k:v for k,v in samples.items() if k not in ('births','nativeUpdates','nativeCodeSources','hostMathCalls')}
            checks[layer['id']]['hostMathCallCount']=len(samples['hostMathCalls'])
            checks[layer['id']]['sampleFile']=sample_name
            print(json.dumps(dict(status='passed',id=layer['id'],program=layer['program'],attributes=data['attributeCount'],
                births=samples['totalBirths'],maxAlive=samples['maxAlive']),ensure_ascii=False),flush=True)
        except Exception as exc:
            unsupported.append(dict(**layer,reason=repr(exc),sampleDataExported=False))
            print(json.dumps(dict(status='unsupported',id=layer['id'],program=layer['program'],reason=repr(exc)),ensure_ascii=False),flush=True)
    for name in ('text-1000.bin','rdata.bin','data.bin'):
        source(_project_path(ROOT/'build/native-d2-probe'/name))
    source(SOURCE/'analysis/engine_86657/particle_update_banks.asm')
    tools=[]
    for name in ('export_pulse_extra_inputs.py','export_pulse_html_inputs.py','check_original_pulse_cpu.py','grenade_vfx.py'):
        p=_project_path(Path(__file__)).with_name(name);b=p.read_bytes()
        tools.append(dict(path=p.relative_to(ROOT).as_posix(),bytes=len(b),sha256=sha(b)))
    supplied=[dict(name='activation',value='Independent manual start for each source work; enabled using stored work start/duration fields, with one minimum start step. Real flow selection and pulse timing unverified.',verifiedOriginalLiveInput=False),
        dict(name='clock',value='time=index/240; native dt=float32(1/240); normalized emitter age is clamped (time-workStart)/max(workDuration,dt). Source work duration is not particle lifetime.',verifiedOriginalLiveInput=False),
        dict(name='seed',value=SEED,perLayerIndependentRuns=True,sharedAddress='01FD6590',verifiedOriginalLiveInput=False),
        dict(name='frames',quaternion=[0,0,0,1],translation=[0,0,0],scale=1,inheritedMotion=0,attachmentGroups=0,verifiedOriginalLiveInput=False),
        dict(name='countEnvironment',activeGroupCount=1,suppress=0,flags=0,inhibition=0,optionalPointer=0,verifiedOriginalLiveInput=False),
        dict(name='updateSubset',value='Original age fragment, VM stage4 and motion fragment; local bank tables and identity inverse frame supplied. Full output/cull/allocator not executed. No zero-force or zero-gravity assumption imposed.',verifiedOriginalLiveInput=False),
        dict(name='retirement',value='Host removes native age>=1; remaining occupancy supplied to original counter.',verifiedOriginalLiveInput=False),
        dict(name='recordWeight',value=1,actualDrawApplicabilityVerified=False,verifiedOriginalLiveInput=False)]
    payload=dict(schemaVersion=1,layers=successful,durationSeconds=max((x['playbackDurationSeconds'] for x in successful.values()),default=0),
        dt=float(DT),suppliedEnvironment=supplied,unsupported=unsupported,
        originalSkillDispatchVerified=False,originalLiveVisualEquivalenceVerified=False,minecraftRuntimeFilesWritten=False)
    (DEST/'data-extra.js').write_text('window.D2_PULSE_EXTRA_DATA = '+json.dumps(payload,ensure_ascii=False,allow_nan=False,separators=(',',':'))+';\n',encoding='utf-8')
    outputs=[]
    for name in ['data-extra.js']+[x['sampleFile'] for x in checks.values()]:
        b=(DEST/name).read_bytes();outputs.append(dict(path=name,bytes=len(b),sha256=sha(b)))
    manifest=dict(schemaVersion=1,sourceFiles=list(INPUTS.values()),tools=tools,outputs=outputs,
        suppliedEnvironment=supplied,checks=checks,unsupported=unsupported,unmodifiedNativeText=True,
        nativeBirth='011E7E00',nativeCount='011E1760',nativeVM='012710D0',
        nativeUpdateFragments=[['011E47DE','011E47FD'],['011E49BD','011E49C9'],['011E4C0F','011E4CDF'],['011E4CE4','011E527A']],
        attributesCountSource='program+142 byte; original 011E49F8 reads it then shifts left four bits for stride',
        rngValidation='Observed real VM/shape/velocity function entry and return seed; infer original LCG steps and verify phase sum equals whole birth transition',
        mathImportAdapter=import_evidence,
        originalSkillDispatchVerified=False,originalLiveVisualEquivalenceVerified=False,minecraftRuntimeFilesWritten=False)
    (DEST/'inputs_manifest.json').write_text(json.dumps(manifest,ensure_ascii=False,allow_nan=False,indent=2)+'\n',encoding='utf-8')


if __name__=='__main__':
    main()
