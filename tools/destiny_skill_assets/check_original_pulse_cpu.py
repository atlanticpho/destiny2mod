"""Execute preserved build-86657 emitter/VM code with explicit scratch inputs.

The game is not launched. Native .text remains unmodified. Results establish
arithmetic and state transitions for supplied inputs, not real skill dispatch,
game seed selection, attachment transforms, or visual equivalence.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
import struct
import sys
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0, str(_project_path(ROOT / 'build/mobility-python')))
import numpy as np
from unicorn import Uc, UC_ARCH_X86, UC_MODE_64
from unicorn.x86_const import *
from grenade_vfx import array

DEST = _project_path(ROOT / 'art/abilities/d2_pulse_86657/analysis/cpu_oracle')


def sha(data):
    return hashlib.sha256(data).hexdigest()


class Engine:
    def __init__(self):
        self.uc = Uc(UC_ARCH_X86, UC_MODE_64)
        self.sources = []
        for name, address in [('text-1000.bin',0x1000),('rdata.bin',0x1B91000),('data.bin',0x1F11000)]:
            b = (_project_path(ROOT / 'build/native-d2-probe' / name)).read_bytes()
            self.uc.mem_map(address, (len(b)+4095)//4096*4096)
            self.uc.mem_write(address,b)
            self.sources.append(dict(file=name,rva=hex(address),sha256=sha(b)))
        self.base = 0x10000000
        self.uc.mem_map(self.base,0x300000)
        self.stack = self.base+0x2EFFF8
        self.stop = self.base+0x2F0000
        self.program = (_project_path(ROOT / 'art/abilities/d2_pulse_86657/raw/80BFB10F.bin')).read_bytes()
        self.raw = self.base+0x1000
        self.ctx = self.base+0x4000
        self.wrapper = self.base+0x5000
        self.env = self.base+0x6000
        self.state = self.base+0x7000
        self.seed = self.base+0x8000
        self.group = self.base+0x9000
        self.frame = self.base+0xA000
        self.output = self.base+0xB000
        self.banks = [self.base+0x10000+i*0x1000 for i in range(8)]
        self.banks[5] = self.state
        self.banks[6] = self.raw+list(array(self.program,8,16,0x80800090))[0]
        self.uc.mem_write(self.raw,self.program)
        self.qword(self.ctx,self.raw+0x80)
        for bank,pointer in enumerate(self.banks):
            for offset in (8,0x48):
                self.qword(self.ctx+offset+bank*8,pointer)
        self.qword(self.wrapper,self.raw+0x50)
        cumulative = 0
        for index,count in enumerate(struct.unpack_from('<8H',self.program,0x70)):
            self.uc.mem_write(self.wrapper+8+index*2,struct.pack('<H',cumulative))
            cumulative += count
        self.qword(self.wrapper+0x18,self.ctx)
        self.qword(self.wrapper+0x40,self.seed)
        for offset,pointer in [(0,self.raw),(0x10,self.seed),(0x18,self.ctx),(0x20,self.state),(0x30,self.group)]:
            self.qword(self.env+offset,pointer)
        self.uint(self.env+0x28,1)
        # Native store opcode consults CRT thread-initialization state via GS.
        # Model an initialized thread, then initialize its captured static masks.
        gs=self.base+0x180000;slots=gs+0x100;tls=self.base+0x190000
        self.uc.reg_write(UC_X86_REG_GS_BASE,gs)
        self.qword(gs+0x58,slots)
        index=self.read_uint(0x330F0E0)
        assert index<0x1000,index
        self.qword(slots+index*8,tls)
        self.uint(tls+0x9AA54,0x7FFFFFFF)
        # Captured .data predates this function's first call. Execute its actual
        # static mask-copy block; only CRT once-lock entry/exit are outside scope.
        self.uc.reg_write(UC_X86_REG_RBP,self.base+0x140000)
        self.uc.emu_start(0x12744C6,0x1274585,count=1000)
        assert self.uc.reg_read(UC_X86_REG_RIP)==0x1274585
        self.store_masks=bytes(self.uc.mem_read(0x2F218D0,128)).hex()

    def qword(self,at,value):
        self.uc.mem_write(at,struct.pack('<Q',value))

    def uint(self,at,value):
        self.uc.mem_write(at,struct.pack('<I',value))

    def floats(self,at,values):
        self.uc.mem_write(at,np.asarray(values,dtype='<f4').tobytes())

    def read_uint(self,at):
        return struct.unpack('<I',self.uc.mem_read(at,4))[0]

    def read_floats(self,at,count):
        return np.frombuffer(self.uc.mem_read(at,count*4),dtype='<f4').copy()

    def call(self,address,registers=(),stack=(),xmm=(),limit=200000):
        self.qword(self.stack,self.stop)
        for offset,value in stack:
            self.qword(self.stack+offset,value)
        for register,value in registers:
            self.uc.reg_write(register,value)
        for register,value in xmm:
            self.uc.reg_write(register,int.from_bytes(struct.pack('<4f',value,0,0,0),'little'))
        self.uc.reg_write(UC_X86_REG_RSP,self.stack)
        try:
            self.uc.emu_start(address,self.stop,count=limit)
        except Exception as exc:
            raise RuntimeError(f'Native function {address:X}, RIP {self.uc.reg_read(UC_X86_REG_RIP):X}') from exc
        assert self.uc.reg_read(UC_X86_REG_RIP)==self.stop,hex(address)

    def stage(self,index):
        self.call(0x12710D0,[(UC_X86_REG_RCX,self.wrapper),(UC_X86_REG_RDX,index)])

    def reset(self,seed,emitter_age,serial=0):
        for bank in (0,1,2,3,4,5,7):
            self.uc.mem_write(self.banks[bank],bytes(0x400))
        self.uc.mem_write(self.group,bytes(0xD0))
        self.floats(self.state,[1,emitter_age,0,0])
        self.uint(self.state+0x1B8,serial)
        self.uint(self.seed,seed)


def random_values(state,count):
    values=[]
    scale=struct.unpack('<f',struct.pack('<I',0x37800080))[0]
    for _ in range(count):
        state=(state*1664525+1013904223)&0xFFFFFFFF
        values.append(float(np.float32(np.float32(state>>16)*np.float32(scale))))
    return state,values


def check_birth(engine):
    records=[];max_position_error=0.;max_velocity_error=0.
    for seed in (0,1,123,65535,0xFFFFFFFF,0x3210ABCD):
        for emitter_age in (0.,.25,.8,1.):
            engine.reset(seed,emitter_age,17)
            engine.stage(1)
            engine.call(0x11EF140,[(UC_X86_REG_RCX,engine.env)])
            p=engine.read_floats(engine.banks[1],32).reshape(8,4)
            assert p[2,3]==np.float32(emitter_age)
            assert p[4,3]==17
            assert engine.read_uint(engine.state+0x1B8)==18
            engine.stage(6)
            state,random=random_values(seed,5)
            p=engine.read_floats(engine.banks[1],32).reshape(8,4)
            np.testing.assert_array_equal([p[6,2],p[6,3],p[7,0],p[7,1],p[7,2]],random)
            assert engine.read_uint(engine.seed)==state
            engine.stage(2)
            particle_state=engine.read_floats(engine.banks[0],4)
            assert .079999 <= particle_state[2] <= .100001
            # Execute the original shape and velocity selectors, not host RNG geometry.
            engine.call(0x11E13F0,[(UC_X86_REG_RCX,engine.env),(UC_X86_REG_RDX,engine.output),(UC_X86_REG_R8,17)])
            pos=engine.read_floats(engine.output,4)
            engine.call(0x11E1050,[(UC_X86_REG_RCX,engine.env),(UC_X86_REG_RDX,engine.output+16),(UC_X86_REG_R8,engine.output)])
            vel=engine.read_floats(engine.output+16,4)
            final_seed,geometry_random=random_values(state,3)
            v=np.asarray([2*geometry_random[2]-1,2*geometry_random[1]-1,2*geometry_random[0]-1],np.float32)
            expected=v/np.linalg.norm(v)*np.float32(.25)
            expected_velocity=expected/np.linalg.norm(expected)*np.float32(.1)
            np.testing.assert_allclose(pos[:3],expected,rtol=2e-6,atol=1e-7)
            np.testing.assert_allclose(vel[:3],expected_velocity,rtol=2e-6,atol=1e-7)
            assert engine.read_uint(engine.seed)==final_seed
            engine.floats(engine.banks[2]+3*16,pos)
            engine.floats(engine.banks[2]+2*16,vel)
            engine.stage(3)
            p=engine.read_floats(engine.banks[1],32).reshape(8,4)
            np.testing.assert_array_equal(p[2,:3],pos[:3])
            np.testing.assert_array_equal(p[1,:3],vel[:3])
            assert p[5,3]==random[3]
            max_position_error=max(max_position_error,float(np.max(np.abs(pos[:3]-expected))))
            max_velocity_error=max(max_velocity_error,float(np.max(np.abs(vel[:3]-expected_velocity))))
            records.append(dict(seed=seed,emitter_normalized_age=emitter_age,birth_serial=17,
                final_seed=final_seed,lifetime=float(particle_state[2]),local_position=pos.tolist(),
                local_velocity=vel.tolist(),particle_attributes=p.tolist(),
                shared_emitter=engine.read_floats(engine.state,4).tolist(),atlas_random=float(p[5,3])))
    return dict(cases=len(records),max_position_error=max_position_error,max_velocity_error=max_velocity_error,records=records)


def check_rate(engine):
    rows=[]
    for dt in (0.,1/240,1/60,.02,.05,.1,.4):
        for occupancy in (0,5,19,20,21):
            for initial in (0,15):
                engine.reset(123,0)
                engine.uc.mem_write(engine.state+0x1BC,struct.pack('<H',initial))
                engine.uint(engine.group+0xA8,occupancy)
                engine.uint(engine.group+0xC8,1)
                # RCX=context, DL=active, R8B=suppress, R9D=flags.
                # Arguments 5..9: group budget, inhibition, dt, data, optional pointer.
                engine.call(0x11E1760,[(UC_X86_REG_RCX,engine.env),(UC_X86_REG_RDX,1),
                    (UC_X86_REG_R8,0),(UC_X86_REG_R9,0)],
                    [(0x28,1),(0x30,0),(0x38,int.from_bytes(struct.pack('<f',dt),'little')),(0x40,0),(0x48,0)])
                queued=engine.read_uint(engine.group+0xBC)
                total=np.float32(np.float32(dt)*np.float32(20))
                expected=min(initial+int(total),max(0,20-occupancy))
                assert queued==expected,(dt,occupancy,initial,queued,expected)
                assert struct.unpack('<H',engine.uc.mem_read(engine.state+0x1BC,2))[0]==0
                remainder=float(engine.read_floats(engine.state+0x1AC,1)[0])
                assert remainder==float(np.float32(total-np.float32(int(total))))
                rows.append(dict(dt=dt,occupancy=occupancy,initial=initial,queued=queued,remainder=remainder))
    return dict(cases=len(rows),inputs='One enabled group, zero inhibition, flags=0, no real skill scheduler',records=rows)


def rotate(q,v):
    q=np.asarray(q,np.float32);v=np.asarray(v,np.float32)
    return v+2*np.cross(q[:3],np.cross(q[:3],v)+q[3]*v)


def check_output_frames(engine,birth):
    """Full birth function, unit-scale frames and disabled attachment branches."""
    reference=next(r for r in birth['records'] if r['seed']==123 and r['emitter_normalized_age']==.25)
    local=np.asarray(reference['local_position'][:3],np.float32)
    velocity=np.asarray(reference['local_velocity'][:3],np.float32)
    s=float(np.float32(np.sqrt(.5)))
    frames=[([0,0,0,1],[0,0,0]),([0,0,0,1],[3,-2,7]),
            ([0,s,0,s],[0,0,0]),([s,0,0,s],[-5,4,1])]
    actor=engine.base+0xC000;motion=engine.base+0xD000;output_frame=engine.base+0xE000
    engine.qword(engine.env+8,actor)
    # The original 11E9020 attachment branch is bypassed by an explicit empty
    # group count. This does not establish which branch the real grenade uses.
    engine.uint(engine.env+0x28,0)
    rows=[];maximum=0.
    for emitter_q,emitter_p in frames:
        for output_q,output_p in frames:
            engine.reset(123,.25,17)
            engine.stage(1)
            engine.floats(engine.frame,emitter_q+emitter_p+[1])
            engine.floats(output_frame,output_q+output_p+[1])
            engine.call(0x11E7E00,[(UC_X86_REG_RCX,engine.env),(UC_X86_REG_RDX,motion),
                (UC_X86_REG_R8,engine.wrapper),(UC_X86_REG_R9,engine.frame)],
                [(0x28,output_frame),(0x30,0),(0x38,0),(0x40,0),(0x48,1)])
            p=engine.read_floats(engine.banks[1],32).reshape(8,4)
            inverse=np.asarray(output_q,np.float32)*np.array([-1,-1,-1,1],np.float32)
            expected=rotate(inverse,rotate(emitter_q,local)+np.asarray(emitter_p)-np.asarray(output_p))
            expected_velocity=rotate(inverse,rotate(emitter_q,velocity))
            np.testing.assert_allclose(p[2,:3],expected,atol=3e-6,rtol=2e-6)
            np.testing.assert_allclose(p[1,:3],expected_velocity,atol=2e-7,rtol=2e-6)
            maximum=max(maximum,float(np.max(np.abs(p[2,:3]-expected))))
            rows.append(dict(emitter_frame=dict(quaternion=emitter_q,translation=emitter_p,scale=1),
                output_frame=dict(quaternion=output_q,translation=output_p,scale=1),
                position=p[2,:3].tolist(),velocity=p[1,:3].tolist()))
    engine.uint(engine.env+0x28,1)
    return dict(cases=len(rows),max_position_error=maximum,
        position_formula='inverse(outputFrame) * emitterFrame * localPosition',
        velocity_formula='inverseRotation(outputFrame) * rotation(emitterFrame) * localVelocity',
        scope='Unit-scale input frames; attachment adjustment disabled; inherited motion zero; game frame producers unresolved',records=rows)


def check_history_and_seed_selection(engine):
    rows=[]
    # Source selector uses the shared seed address when program+0x46 is zero.
    assert engine.program[0x46]==0
    for flag in (0,1):
        engine.call(0x1209270,[(UC_X86_REG_RCX,flag),(UC_X86_REG_RDX,engine.state+0x1C0)])
        selected=engine.uc.reg_read(UC_X86_REG_RAX)
        assert selected==(0x1FD6590 if flag==0 else engine.state+0x1C0)
    engine.reset(123,.25,0)
    engine.stage(1)
    state=123
    for serial in range(32):
        for bank in (0,1,2):
            engine.uc.mem_write(engine.banks[bank],bytes(0x400))
        engine.call(0x11EF140,[(UC_X86_REG_RCX,engine.env)])
        engine.stage(6);engine.stage(2)
        engine.call(0x11E13F0,[(UC_X86_REG_RCX,engine.env),(UC_X86_REG_RDX,engine.output),(UC_X86_REG_R8,serial)])
        engine.call(0x11E1050,[(UC_X86_REG_RCX,engine.env),(UC_X86_REG_RDX,engine.output+16),(UC_X86_REG_R8,engine.output)])
        state,values=random_values(state,8)
        assert engine.read_uint(engine.seed)==state
        p=engine.read_floats(engine.banks[1],32).reshape(8,4)
        assert p[4,3]==serial and p[5,3]==np.float32(values[3])
        rows.append(dict(serial=serial,final_seed=state,atlas_random=float(p[5,3])))
    # Continuous emission history: caller supplies empty occupancy every step.
    # This intentionally avoids asserting a game particle-recycling policy.
    engine.reset(123,0)
    engine.uint(engine.group+0xC8,1)
    remainder=np.float32(0)
    counts=[]
    for _ in range(120):
        dt=np.float32(1/60)
        engine.call(0x11E1760,[(UC_X86_REG_RCX,engine.env),(UC_X86_REG_RDX,1),(UC_X86_REG_R8,0),(UC_X86_REG_R9,0)],
            [(0x28,1),(0x30,0),(0x38,int.from_bytes(dt.tobytes(),'little')),(0x40,0),(0x48,0)])
        total=np.float32(np.float32(dt*np.float32(20))+remainder)
        count=int(total);remainder=np.float32(total-np.float32(count))
        assert engine.read_uint(engine.group+0xBC)==count
        assert engine.read_floats(engine.state+0x1AC,1)[0]==remainder
        counts.append(count)
    return dict(seed_selection_cases=2,source_program_seed_flag=0,selected_shared_rng_rva='01FD6590',
        seed_writer=dict(instruction_rva='01210B40',input='dword [[RCX+8]+0xE4] in function 01210AA0',
                         producer_of_that_input_verified=False),
        consecutive_births=rows,continuous_steps=len(counts),continuous_counts=counts,
        scope='Scratch seed histories and supplied time steps. Real shared RNG interleaving, input producer and recycling unresolved')


def evidence_fragments(engine):
    import capstone
    ranges=[('rng_selector',0x1209270,0x1209281),('rng_seed_writer',0x1210AA0,0x1210B4C),
        ('birth_initial_state',0x11EF140,0x11EF1C3),('complete_birth_function',0x11E7E00,0x11E8392),
        ('inverse_output_frame',0x388C20,0x388D1B),('native_store_mask_initialization',0x12744C6,0x1274585)]
    text=(_project_path(ROOT/'build/native-d2-probe/text-1000.bin')).read_bytes()
    cs=capstone.Cs(capstone.CS_ARCH_X86,capstone.CS_MODE_64)
    result=[]
    for name,start,end in ranges:
        data=text[start-0x1000:end-0x1000]
        assert data==bytes(engine.uc.mem_read(start,end-start))
        decoded=list(cs.disasm(data,start))
        assert sum(i.size for i in decoded)==len(data),name
        (DEST/f'{name}.bin').write_bytes(data)
        (DEST/f'{name}.asm').write_text(''.join(f'{i.address:08X} {i.mnemonic} {i.op_str}\n' for i in decoded),encoding='ascii')
        result.append(dict(name=name,rva=hex(start),end_exclusive=hex(end),sha256=sha(data)))
    return result


def main():
    DEST.mkdir(parents=True,exist_ok=True)
    engine=Engine()
    birth=check_birth(engine)
    rate=check_rate(engine)
    frames=check_output_frames(engine,birth)
    history=check_history_and_seed_selection(engine)
    evidence=evidence_fragments(engine)
    report=dict(source_build=86657,sources=engine.sources,program='80BFB10F',
        program_sha256=sha(engine.program),original_text_modified=False,
        native_functions=['11EF140','12710D0','11E13F0','11E1050','11E1760','11E7E00'],
        store_masks=dict(native_initializer=['12744C6','1274585'],bits=engine.store_masks,
                         crt_once_lock_emulated=False),
        birth=birth,rate=rate,frames=frames,history=history,code_fragments=evidence,ready_to_port=False,
        scope='Original CPU functions with scratch seed/time/serial/group inputs; no skill dispatch, seed producer, world transform, material extern or visual verification')
    (DEST/'native_check.json').write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(dict(birth_cases=birth['cases'],rate_cases=rate['cases'],frame_cases=frames['cases'],
        consecutive_births=len(history['consecutive_births']),continuous_steps=history['continuous_steps'],
        max_position_error=birth['max_position_error'],max_velocity_error=birth['max_velocity_error'],ready_to_port=False)))


if __name__=='__main__':
    main()
