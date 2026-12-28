"""Execute all original 104C9D0 clocks, including fixed/reverse wrapping."""
import argparse,math,struct
from source_layer_driver import advance
from source_motion import write
from check_source_layer_driver_native import NativeLayerDriver
from check_hud_graphics_native import IMAGE_SHA


def check(image):
    from unicorn import UC_HOOK_CODE
    oracle=NativeLayerDriver(image);u=oracle.uc;r=oracle.reg
    thunk=oracle.base+0x187e9b2;code=bytes(u.mem_read(thunk,6))
    if code[:2]!=b'\xff\x25':raise ValueError('Changed fmodf thunk')
    iat=thunk+6+struct.unpack_from('<i',code,2)[0];stub=oracle.heap+0xff00
    u.mem_write(iat,struct.pack('<Q',stub));u.mem_write(stub,b'\xc3')
    def mod(uc,address,size,user):
        f=lambda i:struct.unpack('<f',(uc.reg_read(getattr(r,'UC_X86_REG_XMM'+str(i)))&0xffffffff).to_bytes(4,'little'))[0]
        uc.reg_write(r.UC_X86_REG_XMM0,int.from_bytes(struct.pack('<f',math.fmod(f(0),f(1))),'little'))
    hook=u.hook_add(UC_HOOK_CODE,mod,begin=stub,end=stub);cases=[]
    for mode in (1,2,3):
        for duration in (.0333333,.8,3.2):
            for new in (False,True):
                for value in (-100.,-1.,0.,.00001,.25,1.,100.):
                    for dt in (0.,1/144,1/60,.4):
                        oracle.setup({(1,17):value});u.mem_write(stub,b'\xc3')
                        oracle.node((1,17),duration=duration,time_mode=mode)
                        u.mem_write(oracle.heap+0x9030,struct.pack('<f',1.1))
                        b=bytearray(28);b[0x12]=int(new);struct.pack_into('<f',b,24,.37)
                        u.mem_write(oracle.heap+0x9100,bytes(b))
                        oracle.call(0x104c9d0,(oracle.heap+0x9100,oracle.heap,oracle.heap+0x9000),{3:dt})
                        actual=struct.unpack('<f',u.mem_read(oracle.heap+0x9118,4))[0]
                        expected=advance(dict(mode=mode,speed=1.1,clock_executable=True),.37,duration,dt,new=new,parameter=value)
                        if abs(actual-expected)>2e-6:raise AssertionError((mode,duration,new,value,dt,actual,expected))
                        cases.append(dict(mode=mode,duration=duration,new=new,input=value,dt=dt,error=abs(actual-expected)))
    return dict(native_image_sha256=IMAGE_SHA,original_function='0104C9D0',cases=cases,
                crt_fmodf_host=True,nonzero_reselection_flags_recovered=False,runtime_installed=False)


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('--image',required=True);p.add_argument('--output',required=True)
    a=p.parse_args();result=check(a.image);write(a.output,result);print('PASS',len(result['cases']),'original clip-clock cases')
