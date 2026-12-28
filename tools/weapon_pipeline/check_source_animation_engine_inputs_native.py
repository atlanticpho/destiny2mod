"""Run the original SK2999 actor velocity input, including its physics read.

The fixtures supply source-layout actor/rigid-body memory. No gameplay getter is
stubbed. This proves the old kind-4 operation, not a latest-enum correspondence.
"""
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
import math
import struct
from check_source_parameter_interpolation_native import NativeInterpolation
from check_hud_graphics_native import IMAGE_SHA
from source_motion import write


class NativeEngineInputs:
    def __init__(self, image):
        self.native=NativeInterpolation(image)

    def velocity(self, vector, quaternion, *, disabled=False, missing=False):
        native=self.native;vm=native.vm;u=vm.uc;r=vm.reg;h=vm.heap
        b=bytearray(0x9000)
        struct.pack_into('<4f',b,0x1000,*quaternion)
        struct.pack_into('<i',b,0x20dc,-1 if missing else 0)
        struct.pack_into('<Q',b,0x4000,h+0x4100)
        struct.pack_into('<Q',b,0x4108,h+0x5000)
        struct.pack_into('<II',b,0x4130,0x500,0)
        struct.pack_into('<Q',b,0x5190,h+0x6000)
        struct.pack_into('<i',b,0x5204,0)
        b[0x5238]=int(disabled);b[0x5240]=1
        struct.pack_into('<Q',b,0x6020,h+0x7000)
        struct.pack_into('<4f',b,0x7230,*vector)
        # Source descriptor kind 4, passed through the real dispatch function.
        struct.pack_into('<IBB',b,0x8500,0x3b289173,4,5)
        u.mem_write(h,bytes(b))
        u.mem_write(vm.base+0x2439c70,struct.pack('<Q',h+0x4000))
        for register,value in ((r.UC_X86_REG_RCX,h+0x8500),
                (r.UC_X86_REG_RDX,h+0x1000),(r.UC_X86_REG_R8,h+0x8000)):
            u.reg_write(register,value)
        native._call(0x10524d0)
        return dict(available=bool(u.reg_read(r.UC_X86_REG_RAX)&0xff),
                    value=list(struct.unpack('<4f',u.mem_read(h+0x8000,16))))


def inverse_rotate(vector, quaternion):
    x,y,z,w=quaternion;qx,qy,qz=-x,-y,-z;vx,vy,vz,_=vector
    dot=qx*vx+qy*vy+qz*vz
    cross=(qy*vz-qz*vy,qz*vx-qx*vz,qx*vy-qy*vx)
    return [2*(dot*q+(w*w-.5)*v+w*c) for q,v,c in zip((qx,qy,qz),(vx,vy,vz),cross)]+[0.]


def check(image):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    native=NativeEngineInputs(image);cases=[]
    for angle in (0.,.1,.5,1.,2.,math.pi):
        for axis in ((1.,0.,0.),(0.,1.,0.),(0.,0.,1.),(1/math.sqrt(3),)*3):
            quaternion=[x*math.sin(angle/2) for x in axis]+[math.cos(angle/2)]
            for vector in ([0.,0.,0.,0.],[1.,2.,3.,0.],[-2.,.7,-.6,9.]):
                actual=native.velocity(vector,quaternion)
                expected=inverse_rotate(vector,quaternion)
                error=max(abs(a-b) for a,b in zip(actual['value'],expected))
                if not actual['available'] or error>2e-6:raise AssertionError((actual,expected))
                cases.append(dict(vector=vector,quaternion=quaternion,**actual,maximum_error=error))
    for disabled,missing in ((True,False),(False,True)):
        actual=native.velocity([2.,3.,4.,5.],[0.,0.,0.,1.],disabled=disabled,missing=missing)
        if actual['value']!=[0.]*4 or actual['available']!= (not missing):raise AssertionError(actual)
        cases.append(dict(disabled=disabled,missing=missing,**actual))
    return dict(native_image_sha256=IMAGE_SHA,native_functions=['010524D0','0104FA00','00457BE0'],
        native_source_read_executed=True,source_branch='selected physics body +0x230',
        operation='inverse root-quaternion rotation of world linear velocity; W=0',
        neutral_at_rest_verified=True,latest_enum_mapping_verified=False,cases=cases)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--image',required=True);p.add_argument('--output',required=True)
    a=p.parse_args();result=check(a.image);write(a.output,result)
    print('PASS',len(result['cases']),'original engine-velocity cases')
