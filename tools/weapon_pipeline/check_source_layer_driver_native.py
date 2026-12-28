"""Execute SK2999 layer weight/time consumers with explicit cached parameters.

The parameter values and a resolved clip duration are fixture inputs. No game
input, latest layout, layer activation, or pose-composition parity is implied.
Neither consumer nor the parameter lookup is replaced by a Python callback.
"""
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
import struct
from check_hud_graphics_native import NativeVm, IMAGE_SHA
from source_motion import write


class NativeLayerDriver(NativeVm):
    def setup(self, parameters, action_active=True):
        b = bytearray(0x10000)
        # Native evaluation context -> state/action parameter storage.
        struct.pack_into('<Q', b, 0x1108, self.heap+0x2000)
        struct.pack_into('<i', b, 0x202c, 0 if action_active else -1)
        for namespace, storage, flags, vectors in ((1,0x2030,0x3000,0x4000),
                                                   (0,0x2090,0x6000,0x7000)):
            struct.pack_into('<q',b,storage+0x38,flags-(storage+0x48))
            struct.pack_into('<q',b,storage+0x48,vectors-(storage+0x58))
            for (space,index),value in parameters.items():
                if space != namespace: continue
                if not 0 <= index < 256: raise ValueError('Fixture parameter index')
                # Zero means an already evaluated cache entry to the original
                # 104E720 lookup; these are declared test inputs, not defaults.
                struct.pack_into('<f',b,flags+4*index,0.)
                struct.pack_into('<4f',b,vectors+16*index,*([value]*4))
        self.uc.mem_write(self.heap,bytes(b))
        self.parameters = parameters

    def call(self, rva, args, xmm=None):
        rsp=self.stack+0xf0008
        self.uc.mem_write(rsp,struct.pack('<Q',self.stop))
        self.uc.reg_write(self.reg.UC_X86_REG_RSP,rsp)
        for reg,value in zip((self.reg.UC_X86_REG_RCX,self.reg.UC_X86_REG_RDX,
                              self.reg.UC_X86_REG_R8,self.reg.UC_X86_REG_R9),args):
            self.uc.reg_write(reg,value)
        for index,value in (xmm or {}).items():
            self.uc.reg_write(getattr(self.reg,'UC_X86_REG_XMM'+str(index)),
                              int.from_bytes(struct.pack('<f',value),'little'))
        self.uc.emu_start(self.base+rva,self.stop,count=100000)
        if self.uc.reg_read(self.reg.UC_X86_REG_RIP)!=self.stop:
            raise ValueError('Original layer driver did not return')

    def node(self, reference, literal=None, duration=1., time_mode=2):
        if reference not in self.parameters and literal is None:
            raise ValueError('Layer fixture requires an explicit parameter')
        namespace,index=reference
        if namespace not in (0,1): raise ValueError('Unknown parameter namespace')
        b=bytearray(64)
        b[0x20]=1 if literal is not None else 2
        struct.pack_into('<f',b,0x24,literal or 0.)
        struct.pack_into('<HH',b,0x28,index,namespace)
        struct.pack_into('<f',b,0x34,duration)
        struct.pack_into('<HH',b,0x38,index,namespace)
        b[0x3f]=time_mode
        self.uc.mem_write(self.heap+0x9000,bytes(b))

    def weight(self,reference,literal=None):
        self.node(reference,literal)
        self.call(0x1049f70,(self.heap,self.heap+0x9000))
        return struct.unpack('<f',(self.uc.reg_read(self.reg.UC_X86_REG_XMM0)&0xffffffff).to_bytes(4,'little'))[0]

    def absolute_time(self,reference,duration,initial=0.37):
        self.node(reference,duration=duration)
        b=bytearray(28);struct.pack_into('<f',b,24,initial)
        self.uc.mem_write(self.heap+0x9100,bytes(b))
        self.call(0x104c9d0,(self.heap+0x9100,self.heap,self.heap+0x9000),{3:1/60})
        return struct.unpack('<f',self.uc.mem_read(self.heap+0x9118,4))[0]


def check(image):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    oracle=NativeLayerDriver(image);cases=[]
    for value in (-2.,0.,0.125,0.5,1.,2.):
        for namespace in (0,1):
            # Deliberately different values at the same index in each table.
            oracle.setup({(namespace,17):value,(1-namespace,17):0.8125})
            actual=oracle.weight((namespace,17));expected=max(0.,min(1.,value))
            assert actual==expected,(namespace,value,actual)
            for duration in (0.5,1.,3.):
                sample=oracle.absolute_time((namespace,17),duration)
                assert abs(sample-expected*duration)<1e-7
                cases.append(dict(namespace=namespace,input=value,duration=duration,
                                  weight=actual,sample_time=sample))
    oracle.setup({(0,17):0.6,(1,17):0.8},action_active=False)
    assert oracle.weight((0,17))==0. and abs(oracle.weight((1,17))-.8)<1e-7
    assert oracle.absolute_time((0,17),1.)==struct.unpack('<f',struct.pack('<f',.37))[0]
    # Literal weights are returned directly, unlike saturating parameter mode.
    for value in (-.5,1.5): assert oracle.weight((1,17),literal=value)==value
    return dict(native_build='SK2999',native_image_sha256=IMAGE_SHA,
                consumer_rvas=['01049F70','0104C9D0','0104E720'],cases=cases,
                absent_action_namespace_verified=True,literal_weight_not_clamped=True,
                original_consumers_executed=True,latest_layout_adapter_verified=False,
                full_layer_composition_verified=False,runtime_installed=False)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--image',required=True);p.add_argument('--output',required=True)
    a=p.parse_args();result=check(a.image);write(a.output,result)
    print('PASS: original layer consumers,',len(result['cases']),'namespace/weight/time cases')
