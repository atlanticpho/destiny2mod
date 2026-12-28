"""Run the original lazy parameter scheduler with explicit external leaves.

Only engine/property/action leaves are supplied as fixtures. The original
104E720, recursive expression evaluation, cache commit and interpolation run.
Latest source rows retain offsets; only enum/opcodes/header ABI are adapted.
"""
import argparse
import struct
from pathlib import Path
from check_source_parameter_interpolation_native import NativeInterpolation
from check_hud_graphics_native import ADAPTER,IMAGE_SHA
from source_parameter_runtime import ParameterRuntime,UnavailableInput,vector
from source_animation_parameters import decode
from source_motion import read,write


class NativeParameters:
    def __init__(self,image,raw,program):
        from unicorn import UC_HOOK_CODE
        self.kernel=NativeInterpolation(image);self.vm=vm=self.kernel.vm
        self.uc=u=vm.uc;self.reg=r=vm.reg;self.program=program
        self.program_address=vm.heap+0x10000
        u.mem_map(self.program_address,0x30000)
        blob=bytearray(raw)
        self.leaves={};self.rows={};self.external={};self.calls={}
        for key,row in program['parameters'].items():
            at=row['offset'];self.rows[self.program_address+at]=key
            fallback=row.get('fallback')
            if fallback and fallback.get('initialization_common_to_vector_fallbacks') and not fallback.get('execution_recovered'):
                # Both vector fallback variants read the same source value on
                # first initialization. Use that common branch only; the hook
                # below rejects any later unknown failure-fallback operation.
                struct.pack_into('<I',blob,fallback['offset']-4,0xfffffff1)
            if row['status']!='expression':
                blob[at+4]={'property_input':20,'action_input':19}.get(row['status'],row['kind'])
                self.leaves[self.program_address+at]=key
                continue
            if row.get('expression_status')!='decoded':continue
            blob[at+4]=21
            payload=row['payload_offset']
            # Original arrays have the same relative-pointer layout.
            field=payload+16;code_at=field+24+struct.unpack_from('<q',blob,field+8)[0]
            for instruction in row['instructions']:
                op=instruction['opcode'];blob[code_at+instruction['offset']]=ADAPTER.get(op,op)
            info=row.get('interpolation')
            if info:
                serialized=bytes.fromhex(info['bytes_hex'])
                spec=serialized[:8]+serialized[24:]
                blob[info['offset']:info['offset']+len(spec)]=spec
        u.mem_write(self.program_address,bytes(blob))
        constant_identity=struct.unpack('<Q',u.mem_read(vm.base+0x2098bc8,8))[0]
        u.mem_write(constant_identity,struct.pack('<I',0xfffffff1))
        b=bytearray(0xe000)
        struct.pack_into('<Q',b,0x10f8,self.program_address)
        struct.pack_into('<Q',b,0x1108,vm.heap+0x2000)
        struct.pack_into('<i',b,0x202c,0)
        self.flags={};self.aux={}
        for ns,storage,flags,values,velocity in ((1,0x2030,0x3000,0x4000,0x5000),(0,0x2090,0x6000,0x7000,0x8000)):
            struct.pack_into('<q',b,storage+0x38,flags-(storage+0x48))
            struct.pack_into('<q',b,storage+0x48,values-(storage+0x58))
            struct.pack_into('<q',b,storage+0x58,velocity-(storage+0x68))
            struct.pack_into('<q',b,storage+0x28,0x9000-(storage+0x38))
            for key,row in program['parameters'].items():
                if row['namespace']==ns:
                    where=flags+4*row['index'];struct.pack_into('<f',b,where,1.)
                    self.flags[key]=vm.heap+where
                    aux=row.get('auxiliary_velocity_index')
                    if aux is not None:self.aux[key]=vm.heap+velocity+aux*16
        u.mem_write(vm.heap,bytes(b))
        # Fallback class identity is adapted by semantic name, not source order.
        # Constants themselves remain the serialized source values.
        for row in program['parameters'].values():
            fallback=row.get('fallback')
            if not fallback or not fallback.get('execution_recovered'):continue
            slot={'previous_or_default':0x2098bc0,'constant':0x2098bc8}.get(fallback['algorithm'])
            if slot:
                address=struct.unpack('<Q',u.mem_read(vm.base+slot,8))[0]
                u.mem_write(address,struct.pack('<I',int(fallback['schema'],16)))
        def leaf(uc,address,size,user):
            row_at=uc.reg_read(r.UC_X86_REG_RCX)
            if row_at not in self.leaves:return
            key=self.leaves[row_at];output=uc.reg_read(r.UC_X86_REG_R8)
            supplied=self.external.get(key)
            if supplied is not None:uc.mem_write(output,struct.pack('<4f',*vector(supplied)))
            uc.reg_write(r.UC_X86_REG_RAX,int(supplied is not None))
            self.calls[key]=self.calls.get(key,0)+1
            rsp=uc.reg_read(r.UC_X86_REG_RSP)
            target=struct.unpack('<Q',uc.mem_read(rsp,8))[0]
            uc.reg_write(r.UC_X86_REG_RSP,rsp+8);uc.reg_write(r.UC_X86_REG_RIP,target)
        self.hook=u.hook_add(UC_HOOK_CODE,leaf,begin=vm.base+0x10524d0,end=vm.base+0x10524d0)
        def fallback_guard(uc,address,size,user):
            key=self.rows[uc.reg_read(r.UC_X86_REG_RCX)];row=self.program['parameters'][key]
            fallback=row.get('fallback')
            if fallback and not fallback.get('execution_recovered'):
                flag=struct.unpack('<f',uc.mem_read(self.flags[key],4))[0]
                if flag<1 or not fallback.get('initialization_common_to_vector_fallbacks'):
                    raise ValueError('Unrecovered failure fallback '+key)
        self.fallback_guard=u.hook_add(UC_HOOK_CODE,fallback_guard,begin=vm.base+0x1052d20,end=vm.base+0x1052d20)

    def begin(self,dt,external):
        self.external=external;self.calls={}
        self.uc.mem_write(self.vm.heap+0x10d0,struct.pack('<f',dt))
        for address in self.flags.values():
            value=struct.unpack('<f',self.uc.mem_read(address,4))[0]
            # Explicit update invalidation. Never turn an uninitialized slot
            # into an initialized one or clear its velocity/cache value.
            if value<1:self.uc.mem_write(address,struct.pack('<f',.5))

    def read(self,key):
        vm=self.vm;u=self.uc;r=self.reg;ns,index=map(int,key.split(':'))
        for reg,val in ((r.UC_X86_REG_RCX,vm.heap),(r.UC_X86_REG_RDX,index|(ns<<16)),(r.UC_X86_REG_R8,vm.heap+0xd000)):
            u.reg_write(reg,val)
        self.kernel._call(0x104e720)
        value=list(struct.unpack('<4f',u.mem_read(vm.heap+0xd000,16)))
        return bool(u.reg_read(r.UC_X86_REG_RAX)&255),value


def check(root,image):
    root=Path(root);previous=read(root/'converted/source_animation_parameters.json')
    raw=(root/'source/player_layers/raw'/(previous['tag']+'.bin')).read_bytes()
    program=decode(raw,previous['tag'],previous['owner'])
    native=NativeParameters(image,raw,program);runtime=ParameterRuntime(program)
    # Actual source dependency chains: progressive hip/ADS, random fire,
    # secondary-vector motion and acceleration. External values are declared.
    keys=['1:75','1:12','1:14','1:53','1:26','1:43','1:20','1:1']
    cases=[]
    for frame in range(180):
        external={};properties={};engine={}
        for key,row in program['parameters'].items():
            value=[.05*(1+i)*(1 if frame//30%2 else 0) for i in range(4)]
            if key=='1:28':value=[float(30<=frame<100)]*4
            if row['status']=='property_input':properties[row['property_hash']]=value;external[key]=value
            elif row['status']=='engine_input':engine[row['engine_kind_raw']]=value;external[key]=value
        native.begin(1/60,external);runtime.begin(1/60,properties=properties,engine=engine)
        for key in keys:
            expected=runtime.read(key);ok,actual=native.read(key)
            error=max(abs(a-b) for a,b in zip(actual,expected))
            if not ok or error>3e-5*max(1.,*(abs(x) for x in actual)):
                raise AssertionError((frame,key,ok,actual,expected,error))
            if native.read(key)!=(ok,actual) or runtime.read(key)!=expected:
                raise AssertionError('Repeated consumer resmoothed '+key)
            cases.append(dict(frame=frame,parameter=key,error=error,value=actual))
        if any(v>1 for v in native.calls.values()):raise AssertionError('Shared dependency evaluated twice')
    return dict(native_image_sha256=IMAGE_SHA,source_program_sha256=program['sha256'],
        frames=180,parameter_reads=len(cases),cases=cases,original_scheduler_executed=True,
        functions=['0104E720','010524D0','01052410','003B7A80','00599020'],
        external_leaf_values='explicit float4 fixtures; not claimed game inputs',
        update_invalidation='explicit per-update dirty flags; native invalidation scheduling not executed',
        fallback_adapter='unclassified vector types use common initial-value path only; later failure fallback rejected',
        latest_executable_parity_verified=False,runtime_installed=False)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root');p.add_argument('--image',required=True);p.add_argument('--output',required=True)
    a=p.parse_args();result=check(a.root,a.image);write(a.output,result)
    print('PASS',result['parameter_reads'],'native parameter reads')
