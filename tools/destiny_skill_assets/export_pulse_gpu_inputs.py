"""Replay one original GPU particle candidate with explicit scene fixtures.

Writes only analysis/html_layers/data-gpu.js, gpu_samples.json,
gpu_inputs_manifest.json and gpu_evidence/. Original DXBC executes on D3D11;
the original game is not started. No old spark initializer or particle count is
used. Supplied externs/frames and the manual start are not captured live inputs.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import ctypes as c
import hashlib
import io
import json
import math
import sqlite3
import struct
import sys
from pathlib import Path

from check_original_pulse_cpu import Engine, ROOT, np, random_values
from grenade_vfx import DEFAULT_OUT, OUT, array, sequence, u32
from unicorn.x86_const import *
from PIL import Image

sys.path.insert(0,str(_project_path(ROOT/'tools/tests')))
from native_d3d_oracle import Oracle, P, U, L, Mapped, call, check

SOURCE=_project_path(ROOT/'art/abilities/d2_pulse_86657')
DEST=SOURCE/'analysis/html_layers'
DISTANCE_HELPER=SOURCE/'analysis/extra_materials/bank5_distance_producer.py'
sys.path.insert(0,str(DISTANCE_HELPER.parent))
from bank5_distance_producer import apply_distance_inputs
FPS=60
DT=np.float32(1/FPS)
SEED=123
FILES={}


def sha(b):return hashlib.sha256(b).hexdigest()


def read(path):
    b=path.read_bytes()
    FILES[path.relative_to(ROOT).as_posix()]=dict(path=path.relative_to(ROOT).as_posix(),bytes=len(b),sha256=sha(b))
    return b


def raw(tag):
    for root in (SOURCE,OUT,DEFAULT_OUT):
        path=_project_path(root/'raw'/(tag+'.bin'))
        if path.exists():return read(path)
    raise FileNotFoundError(tag)


def save(name,data):
    (DEST/name).write_text(json.dumps(data,ensure_ascii=False,allow_nan=False,indent=2)+'\n',encoding='utf-8')


def material(db,tag):
    b=raw(tag)
    assert db.execute('select class from entries where hash=?',(int(tag,16),)).fetchone()==(0x808071E8,)
    shader=f'{u32(b,0x368):08X}'
    payload=f'{db.execute("select class from entries where hash=?",(int(shader,16),)).fetchone()[0]:08X}'
    raw(shader);dxbc=raw(payload)
    assert dxbc[:4]==b'DXBC' and u32(dxbc,24)==len(dxbc)
    values=np.asarray([struct.unpack_from('<4f',b,o) for o in array(b,0x3b8,16,0x80800090)],np.float32)
    code=bytes(b[o] for o in array(b,0x388,1,0x80800009))
    assignments=decode_bindings(code)
    return dict(tag=tag,sha256=sha(b),shader=shader,payload=payload,dxbc_sha256=sha(dxbc),
        defaultConstants=values.tolist(),tfxHex=code.hex(),assignments=assignments,
        textures=[dict(slot=u32(b,o),tag=f'{u32(b,o+4):08X}') for o in array(b,0x370,8,0x80807211)],
        samplers=[dict(index=i,tag=f'{u32(b,o):08X}') for i,o in enumerate(array(b,0x3a8,16,0x808073f3))]),dxbc


def decode_bindings(code):
    stack=[];out=[];i=0
    while i<len(code):
        start=i;op=code[i];i+=1
        if op in (0x3c,0x3d,0x3f,0x41):
            extern,index=code[i:i+2];i+=2
            stack.append(dict(kind={0x3c:'float',0x3d:'vec4',0x3f:'resource',0x41:'uav'}[op],extern=extern,index=index))
        elif op==0x4c:
            stack.append(dict(kind='sampler',index=code[i]));i+=1
        elif op==0x22:
            swizzle=code[i];i+=1
            assert swizzle in (0,0xaa) and len(stack)==1
            stack[-1]=dict(kind='swizzle',source=stack[-1],lane=0 if swizzle==0 else 2)
        elif op in (0x43,0x47,0x48,0x49,0x4a):
            dest=code[i];i+=1
            assert len(stack)==1
            source=stack.pop()
            target=(dict(kind='constant',register=dest) if op==0x43 else
                    dict(kind={0x47:'texture',0x48:'buffer',0x49:'sampler',0x4a:'uav'}[op],stage=dest>>5,slot=dest&31))
            if op!=0x43:assert target['stage']==5
            out.append(dict(offset=start,source=source,destination=target,sourceBytes=code[start:i].hex()))
        else:raise ValueError(f'Unsupported material TFX {op:02X} at {start:X}')
    assert not stack
    return out


def constants(mat,externs):
    cb=np.asarray(mat['defaultConstants'],np.float32).copy()
    def value(src):
        if src['kind']=='swizzle':return np.full(4,value(src['source'])[src['lane']],np.float32)
        b=externs[src['extern']]
        if src['kind']=='float':return np.full(4,b[src['index']],np.float32)
        if src['kind']=='vec4':return np.asarray(b[src['index']*4:src['index']*4+4],np.float32)
        raise ValueError(src)
    for a in mat['assignments']:
        if a['destination']['kind']=='constant':cb[a['destination']['register']]=value(a['source'])
    return cb


class Emitter(Engine):
    def __init__(self):
        super().__init__()
        b=raw('80BFB11E');self.program=b;self.uc.mem_write(self.raw,b)
        self.banks[6]=self.raw+list(array(b,8,16,0x80800090))[0]
        self.qword(self.ctx,self.raw+0x80)
        for bank,pointer in enumerate(self.banks):
            for offset in (8,0x48):self.qword(self.ctx+offset+8*bank,pointer)
        total=0
        for i,length in enumerate(struct.unpack_from('<8H',b,0x70)):
            self.uc.mem_write(self.wrapper+8+i*2,struct.pack('<H',total));total+=length
        # Execute the actual seed-pointer selector with the raw source byte.
        self.call(0x1209270,[(UC_X86_REG_RCX,b[0x46]),(UC_X86_REG_RDX,self.state+0x1c0)])
        self.seed=self.uc.reg_read(UC_X86_REG_RAX)
        self.qword(self.wrapper+0x40,self.seed);self.qword(self.env+0x10,self.seed)
        self.reset(SEED,0)
        # The reference belongs to the supplied emitter-distance experiment;
        # it is independent of the HTML diagnostic observation camera.
        self.distance_inputs=apply_distance_inputs(self,[0,0,0,0],[0,0,0,0],1.0)
        assert self.distance_inputs['bank5Vec2']==[0.0,1.0,0.0,0.0]
        # Three identity frame records, with separate typed-index slots0/1/2.
        self.frames=self.base+0x21000;table=self.base+0x22000;framectx=self.base+0x23000
        for index in range(3):
            self.floats(self.frames+index*32,[0,0,0,1,0,0,0,1])
            self.uc.mem_write(table+index*16+2,struct.pack('<h',index))
        self.qword(framectx,self.frames);self.qword(framectx+8,table);self.qword(self.wrapper+0x48,framectx)
        self.uint(self.group+0xc8,1)
        self.stage(7);self.stage(0);self.stage(1)
        self.frame_records=self.read_floats(self.frames,24).reshape(3,8).tolist()
        self.initial_seed=self.read_uint(self.seed)
        # Original burst descriptor/bank read and uint16 conversion.
        sp=self.base+0x170000
        self.qword(sp+0x20,self.raw+0x80)
        for bank,pointer in enumerate(self.banks):self.qword(sp+0x28+bank*8,pointer)
        self.uc.reg_write(UC_X86_REG_RSP,sp);self.uc.reg_write(UC_X86_REG_RBX,self.state)
        self.uc.emu_start(0x120e47d,0x120e4a4,count=1000)
        assert self.uc.reg_read(UC_X86_REG_RIP)==0x120e4a4
        self.initial_burst=struct.unpack('<H',self.uc.mem_read(self.state+0x1bc,2))[0]
        self.call(0x11e1760,[(UC_X86_REG_RCX,self.env),(UC_X86_REG_RDX,1),
            (UC_X86_REG_R8,0),(UC_X86_REG_R9,0)],[(0x28,1),(0x30,0),(0x38,0),(0x40,0),(0x48,0)])
        self.birth_count=self.read_uint(self.group+0xbc)
        assert self.birth_count==self.initial_burst==400
        self.stage(2)  # Original stage2 is empty, recorded rather than invented.
        self.bank2=self.read_floats(self.banks[2],24).reshape(6,4).tolist()
        self.bank3=self.read_floats(self.banks[3],12).reshape(3,4).tolist()
        self.emitter_bank5=self.read_floats(self.state,28).reshape(7,4).tolist()


def volume(db):
    tag='80C70C7B';h=raw(tag)
    payload=f'{db.execute("select class from entries where hash=?",(int(tag,16),)).fetchone()[0]:08X}'
    b=raw(payload);fmt=u32(h,4)
    assert fmt==98
    width,height,depth=struct.unpack_from('<3H',h,14)
    assert (width,height,depth)==(64,64,64)
    # Preserve all compressed source levels; the original shader explicitly
    # samples LOD0, so only source LOD0 is decoded and uploaded for this replay.
    sizes=[]
    for level in range(h[0x17]):
        w,hh,d=max(1,width>>level),max(1,height>>level),max(1,depth>>level)
        sizes.append(max(1,(w+3)//4)*max(1,(hh+3)//4)*16*d)
    assert sum(sizes)==len(b)==u32(h,0)
    pitch=max(1,(width+3)//4)*max(1,(height+3)//4)*16
    dds_header=[124,0x1007,height,width,0,0,1]+[0]*11
    dds_header += [32,4,int.from_bytes(b'DX10','little'),0,0,0,0,0]+[0x1000,0,0,0,0]
    prefix=b'DDS '+struct.pack('<31I',*dds_header)+struct.pack('<5I',98,3,0,1,0)
    slices=[np.asarray(Image.open(io.BytesIO(prefix+b[z*pitch:(z+1)*pitch])).convert('RGBA'),np.float32)/np.float32(255)
            for z in range(depth)]
    values=np.ascontiguousarray(np.stack(slices),dtype=np.float32)
    assert values.shape==(64,64,64,4) and np.isfinite(values).all()
    sampler=raw('80C70B8D');raw('80C70B8E')
    assert len(sampler)==52
    return values,sampler,dict(texture=tag,payload=payload,format=98,dimensions=[64,64,64],
        source_bytes=len(b),source_sha256=sha(b),mip_compressed_bytes=sizes,
        sampled_lod=0,decoded_float32_sha256=sha(values.tobytes()),
        upload_format='RGBA32_FLOAT decoded from original BC7_UNORM LOD0 blocks',
        decode='Pillow BC7 per2Dslice; no invented field/noise texture',
        sampler='80C70B8E/80C70B8D',sampler_payload_hex=sampler.hex())


class GPU(Oracle):
    def __init__(self,field,sampler):
        super().__init__()
        self.field=self.volume(field)
        desc=c.create_string_buffer(sampler);self.field_sampler=P()
        check(call(self.device,23,L,P,c.POINTER(P))(desc,c.byref(self.field_sampler)))
        self.objects.append(self.field_sampler)

    def run(self,dxbc,constants,count,data=None,stride=4,scene=False):
        mark=len(self.objects);shader=P();binary=c.create_string_buffer(dxbc)
        check(call(self.device,18,L,P,c.c_size_t,P,c.POINTER(P))(binary,len(dxbc),None,c.byref(shader)))
        self.objects.append(shader)
        output=self.buffer(size=count*stride*16,bind=128);uav=self.view(output,count*stride,True)
        for slot,values in constants.items():
            buffer=self.buffer(np.asarray(values,dtype=np.float32),bind=4)
            call(self.context,71,None,U,U,c.POINTER(P))(slot,1,c.byref(buffer))
        if data is not None:
            inp=self.buffer(data,bind=8);srv=self.view(inp,data.size//4)
            call(self.context,67,None,U,U,c.POINTER(P))(2 if scene else 0,1,c.byref(srv))
        if scene:
            views=(P*2)(self.texture([.5,.5,1,1]),self.texture([0,0,0,0]))
            call(self.context,67,None,U,U,c.POINTER(P))(0,2,views)
            call(self.context,67,None,U,U,c.POINTER(P))(3,1,c.byref(self.field))
            call(self.context,70,None,U,U,c.POINTER(P))(1,1,c.byref(self.field_sampler))
        call(self.context,68,None,U,U,c.POINTER(P),c.POINTER(U))(0,1,c.byref(uav),None)
        call(self.context,69,None,P,P,U)(shader,None,0)
        call(self.context,41,None,U,U,U)((count+63)//64,1,1)
        readback=self.buffer(size=count*stride*16,staging=True)
        call(self.context,47,None,P,P)(readback,output)
        mapped=Mapped();check(call(self.context,14,L,P,U,U,U,c.POINTER(Mapped))(readback,0,1,0,c.byref(mapped)))
        result=np.frombuffer(c.string_at(mapped.data,count*stride*16),dtype=np.float32).copy().reshape(count,stride,4)
        call(self.context,15,None,P,U)(readback,0)
        nulls=(P*4)();call(self.context,67,None,U,U,c.POINTER(P))(0,4,nulls)
        call(self.context,68,None,U,U,c.POINTER(P),c.POINTER(U))(0,1,nulls,None)
        for obj in self.objects[mark:]:call(obj,2,U)()
        del self.objects[mark:]
        assert np.isfinite(result).all(),'Original DXBC produced nonfinite data under supplied inputs'
        return result


def externs(count,dt,bank5):
    values={26:np.zeros(88,np.float32),79:np.zeros(32,np.float32),3:np.zeros(4,np.float32),25:np.zeros(28,np.float32)}
    values[26][77]=1
    values[26][78]=dt
    values[26][79]=0  # Supplied packet+78 float, base birth ordinal.
    values[26][81]=SEED  # Supplied packet+7C float, GPU hash seed input.
    values[26][82]=0  # Supplied packet+90 integer converted to float, frame index.
    values[26][83]=3  # Supplied emitter+23C frame count; identity frames0/1/2.
    values[79][24:28]=[count,0,0,0]
    values[79][16:20]=[0,0,0,0]  # Input/output buffer base offsets.
    values[3][:]=[1/120,(120-.1)/(120*.1),0,0]
    values[25][:]=np.asarray(bank5,np.float32).reshape(-1)
    return values


def replay(gpu,mats,binaries,emitter):
    count=emitter.birth_count
    frames=[];hashes=[];dispatches=0
    transforms=np.zeros((64,4),np.float32)
    for i,frame in enumerate(emitter.frame_records):
        transforms[i]=frame[:4];transforms[32+i]=frame[4:]
    # Source birth shader accesses cb10[1/2].x; the original shared-parameter
    # producer is unresolved. Supply identity frame indices0/2 explicitly.
    shared=np.asarray(emitter.bank3,np.float32)
    shared[1,0]=0;shared[2,0]=2
    fixture_view=np.zeros((13,4),np.float32);fixture_view[:4]=np.eye(4,dtype=np.float32)
    fixture_view[7,:3]=[0,0,8];fixture_view[12]=[1,1,1,1]
    start=float(sequence('80BC051A',raw('80BC051A'),{})['work'][4]['start_seconds'])
    birth_frame=math.ceil(start*FPS)
    current=None;birth_output=None
    for index in range(FPS+1):
        dt=np.float32(0 if index in (0,birth_frame) else DT)
        if index==birth_frame:
            cb=constants(mats['birth'],externs(count,np.float32(0),emitter.emitter_bank5))
            current=gpu.run(binaries['birth'],{0:cb,9:transforms,10:shared},count)
            birth_output=current.copy();dispatches+=1
        elif index>birth_frame:
            cb=constants(mats['update'],externs(count,DT,emitter.emitter_bank5))
            current=gpu.run(binaries['update'],{0:cb,12:fixture_view},count,current,scene=True)
            dispatches+=1
        particles=[]
        if current is not None:
            cb=constants(mats['prepare'],externs(count,dt,emitter.emitter_bank5))
            render=gpu.run(binaries['prepare'],{0:cb},count,current,stride=6)
            dispatches+=1
            for ident,(a,s) in enumerate(zip(render,current)):
                particles.append(dict(id=ident,age=float(s[0,3]),position=s[1,:3].tolist(),
                    velocity=s[0,:3].tolist(),attributes=a.tolist()))
            hashes.append(dict(frame=index,simulation_sha256=sha(current.tobytes()),render_sha256=sha(render.tobytes())))
        frames.append(dict(time=index/FPS,dt=float(dt),emitterEnabled=index==birth_frame,
            birthCount=count if index==birth_frame else 0,recordWeight=1,
            emitterBank5=emitter.emitter_bank5,particles=particles,
            particleBufferCount=len(particles),
            ageEligibleCount=sum(p['age']<=struct.unpack('<f',struct.pack('<I',0x3f7fbe77))[0] for p in particles)))
    return frames,hashes,dispatches,birth_output,dict(sourceWorkStart=start,
        manualActivationFrame=birth_frame,manualActivationSeconds=birth_frame/FPS,
        transforms=transforms.tolist(),sharedParameters=shared.tolist(),collisionView=fixture_view.tolist())


def evidence():
    from dxbc_assembly import disassemble
    folder=DEST/'gpu_evidence';folder.mkdir(exist_ok=True)
    text=read(_project_path(ROOT/'build/native-d2-probe/text-1000.bin'))
    import capstone
    cs=capstone.Cs(capstone.CS_ARCH_X86,capstone.CS_MODE_64)
    rows=[]
    for name,start,end in [('vm_frame_read',0x12738ef,0x127398b),
            ('vm_frame_store',0x1273a24,0x1273af0),('vm_stage_wrapper',0x12710d0,0x1271140),
            ('burst_descriptor_init',0x120e47d,0x120e4a4),('native_count',0x11e1760,0x11e18fe),
            ('distance_input_producer',0x126e7d0,0x126e8f4),
            ('distance_descriptor_writer',0x121c460,0x121c487),
            ('extern26_birth_inputs',0x11ec371,0x11ec3cf)]:
        b=text[start-0x1000:end-0x1000]
        (folder/(name+'.bin')).write_bytes(b)
        asm=''.join(f'{x.address:08X} {x.mnemonic} {x.op_str}\n' for x in cs.disasm(b,start))
        (folder/(name+'.asm')).write_text(asm,encoding='ascii')
        rows.append(dict(name=name,rva=f'{start:08X}',endExclusive=f'{end:08X}',sha256=sha(b),bytes=len(b),
                         executed_in_this_audit=name!='extern26_birth_inputs'))
    return rows


def main():
    DEST.mkdir(parents=True,exist_ok=True)
    db=sqlite3.connect(f'file:{(DEFAULT_OUT/"package_index.sqlite3").as_posix()}?mode=ro',uri=True)
    particle=raw('80FC7083')
    mats={};binaries={}
    for stage,offset in [('birth',4),('update',8),('prepare',16)]:
        tag=f'{u32(particle,offset):08X}'
        mats[stage],binaries[stage]=material(db,tag)
        from dxbc_assembly import disassemble
        folder=DEST/'gpu_evidence';folder.mkdir(exist_ok=True)
        (folder/(stage+'.dxbc')).write_bytes(binaries[stage])
        (folder/(stage+'.asm')).write_text(disassemble(binaries[stage]),encoding='ascii')
    emitter=Emitter();field,sampler,field_evidence=volume(db)
    gpu=GPU(field,sampler)
    try:
        frames,hashes,dispatches,birth,fixtures=replay(gpu,mats,binaries,emitter)
        replay_frames,replay_hashes,replay_dispatches,replay_birth,_=replay(gpu,mats,binaries,emitter)
        assert hashes==replay_hashes
        assert np.array_equal(birth.view(np.uint32),replay_birth.view(np.uint32))
    finally:gpu.close()
    layer=dict(sequence='80BC051A',workIndex=4,particle='80FC7083',program='80BFB11E',material='80FC7089',
        attributeVec4Count=6,simulationVec4Count=4,manualActivation=True,frames=frames,
        expiredEntriesRetainedInSourceGPUBuffer=True,
        visibilityCulledByOriginalVertexShader=True,
        sourceWorkStartSeconds=fixtures['sourceWorkStart'],
        birthCountSource='Original program stage0, original burst descriptor init, original 11E1760 count result',
        originalSkillDispatchVerified=False,originalLiveEmitterInputsVerified=False)
    data=dict(schemaVersion=1,dt=float(DT),durationSeconds=1,layers=dict(radial_particles=layer))
    js='window.D2_PULSE_GPU_DATA='+json.dumps(data,ensure_ascii=False,allow_nan=False,separators=(',',':'))+';\n'
    (DEST/'data-gpu.js').write_text(js,encoding='utf-8')
    sample=dict(birthCount=emitter.birth_count,initialBurst=emitter.initial_burst,
        programRawSeedSelector=emitter.program[0x46],seedPointer=f'{emitter.seed:08X}',
        VMSeedFixture=SEED,VMSeedAfterStage7_0_1=emitter.initial_seed,
        stageByteCounts=list(struct.unpack_from('<8H',emitter.program,0x70)),
        stage2IsEmpty=True,stage2Bank2=emitter.bank2,stage2Bank3=emitter.bank3,
        sourceProgramStage6NotUsedAsGPUBirthInitializer=True,
        sourceBirthOutputSha256=sha(birth.tobytes()),firstBirthSimulationAttributes=birth[:3].tolist(),
        frameHashes=hashes,finite=True,replayExact=True,dispatches=dispatches,
        sourceShaderTransformFrameRecords=emitter.frame_records,
        distanceProducerUnderSuppliedInputs=emitter.distance_inputs,
        originalStage1ExecutedWithIdentityFrameFixture=True)
    save('gpu_samples.json',sample)
    native_evidence=evidence()
    for name in ('rdata.bin','data.bin'):read(_project_path(ROOT/'build/native-d2-probe'/name))
    tools={}
    for path in (_project_path(Path(__file__)),_project_path(ROOT/'tools/destiny_skill_assets/check_original_pulse_cpu.py'),
                 _project_path(ROOT/'tools/tests/native_d3d_oracle.py'),_project_path(ROOT/'tools/destiny_skill_assets/grenade_vfx.py'),DISTANCE_HELPER):
        b=path.read_bytes();key=path.relative_to(ROOT).as_posix();tools[key]=dict(path=key,bytes=len(b),sha256=sha(b))
    outputs={}
    for name in ('data-gpu.js','gpu_samples.json'):
        path=DEST/name;b=path.read_bytes();outputs[name]=dict(path=path.relative_to(ROOT).as_posix(),bytes=len(b),sha256=sha(b))
    manifest=dict(schemaVersion=1,sourceFiles=FILES,tools=tools,outputs=outputs,
        decodedBindings=mats,sourceFieldTexture=field_evidence,nativeEvidence=native_evidence,
        nativeExecution=dict(backend='Original unmodified DXBC on D3D11 hardware',dispatches=dispatches,
            repeatedDispatches=replay_dispatches,finite=True,replayExact=True,
            emitterDistanceProducerExecuted=True,emitterDistanceDescriptorWritesExecuted=True,
            originalSkillDispatchVerified=False,originalLiveInputsVerified=False,
            collisionAcceptanceVerified=False,shaderTranslationUsedForCompute=False),
        explicitFixtures=dict(manualActivation=fixtures,
            emitterBank5Vec2=emitter.distance_inputs['bank5Vec2'],
            emitterBank5Vec2Producer=dict(
                computation='Original126E7D0 and original121C460 descriptor writes under supplied bounds/reference/scale',
                controlledInputsAndOutput=emitter.distance_inputs,
                comparisonReferenceIsIndependentOfHTMLObservationCamera=True,
                actualLiveBoundsReferenceScaleOrFlagInputsVerified=False,
                forcedVisibilityBranchUsed=False),
            GPUBirthSeed=dict(extern26Float81=SEED,sourceConsumer='80FC708C: hash uint(threadId + CB0[13].x + CB0[14].x)',
                materialBinding='extern26.float81 -> CB0[14]',
                knownProducer='11EC39D/11EC3A0 copies packet+7C to extern26+144',
                originalPacketProducerVerified=False),
            GPUBirthOrdinal=dict(extern26Float79=0,knownProducer='11EC394/11EC397 copies packet+78 to extern26+13C',
                                 originalPacketProducerVerified=False),
            frameIndicesAndCount=dict(extern26Float82=0,extern26Float83=3,sharedParameterFrameIndices=[0,2],
                originalFrameAndSharedParameterProducerVerified=False),
            emptyScene=dict(normalTexel=[.5,.5,1,1],depthTexel=[0,0,0,0],depthInverseCoefficients=[1/120,(120-.1)/(120*.1),0,0],
                sceneIdentityVerified=False),recordWeight=1,
            originalCountIsConditionalOnFixtureInputs=True,
            lifetimeAndGeometryFromOriginalGPUShaders=True,
            oldSparkCountsOrParticleAttributeDefaultsUsed=False),
        originalSkillDispatchVerified=False,minecraftRuntimeExportPerformed=False)
    save('gpu_inputs_manifest.json',manifest)
    print(json.dumps(dict(layer='radial_particles',birthCount=emitter.birth_count,frames=len(frames),
        maxAlive=max(len(f['particles']) for f in frames),dispatches=dispatches,replayExact=True,
        dataBytes=outputs['data-gpu.js']['bytes'],finite=True),indent=2))


if __name__=='__main__':main()
