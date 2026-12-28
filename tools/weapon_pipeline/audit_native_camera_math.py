"""Execute offline SK2999 camera math; never attaches to a running game.

CRT tanf/atan2f, the stack-cookie check, an unrelated world-FOV getter, and
viewport environment access are stubbed. Aspect adaptation, interpolation,
dolly view translation and final perspective construction execute original code.
Requires unicorn, installed separately in the existing research environment.
"""
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse,hashlib,json,math,struct
from pathlib import Path
from unicorn import Uc,UC_ARCH_X86,UC_MODE_64,UC_HOOK_CODE
from unicorn.x86_const import UC_X86_REG_RIP,UC_X86_REG_RSP,UC_X86_REG_RCX,UC_X86_REG_RAX,UC_X86_REG_XMM0,UC_X86_REG_XMM1

SHA='05e1003488d03739f2e9dd7f563f751a8f77bcfe6deee77a8439530ef3b6e26c'
BASE=0x140000000


def audit(image):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    blob=Path(image).read_bytes()
    if hashlib.sha256(blob).hexdigest()!=SHA:raise ValueError('Unsupported original executable')
    u=Uc(UC_ARCH_X86,UC_MODE_64);u.mem_map(BASE,(len(blob)+4095)&~4095);u.mem_write(BASE,blob)
    stack=0x50000000;data=0x51000000;stop=0x52000000
    for p in (stack,data,stop):u.mem_map(p,0x10000)
    def get(reg):return struct.unpack('<f',struct.pack('<I',u.reg_read(reg)&0xffffffff))[0]
    def put(reg,v):u.reg_write(reg,struct.unpack('<I',struct.pack('<f',v))[0])
    viewport_aspect=16/9
    def hook(uc,address,size,user):
        rva=address-BASE
        if rva==0x187e9a6:put(UC_X86_REG_XMM0,math.tan(get(UC_X86_REG_XMM0)))
        elif rva==0x187e98e:put(UC_X86_REG_XMM0,math.atan2(get(UC_X86_REG_XMM0),get(UC_X86_REG_XMM1)))
        elif rva==0xb369d0:put(UC_X86_REG_XMM0,1.2)
        elif rva==0x11c9e60:put(UC_X86_REG_XMM0,viewport_aspect)
        elif rva==0xdd3740:u.reg_write(UC_X86_REG_RAX,data+0x800)
        elif rva==0x12215d0:pass  # No custom viewport-aspect override.
        elif rva!=0x187c480:return
        sp=u.reg_read(UC_X86_REG_RSP);ret=struct.unpack('<Q',u.mem_read(sp,8))[0]
        u.reg_write(UC_X86_REG_RSP,sp+8);u.reg_write(UC_X86_REG_RIP,ret)
    u.hook_add(UC_HOOK_CODE,hook)
    def call(rva):
        sp=stack+0xff08;u.reg_write(UC_X86_REG_RSP,sp);u.mem_write(sp,struct.pack('<Q',stop))
        u.emu_start(BASE+rva,stop,count=100000)
        if u.reg_read(UC_X86_REG_RIP)!=stop:raise ValueError('Native call did not return')
        return get(UC_X86_REG_XMM0)
    cases=[]
    for angle in (35,50,72):
        for aspect in (4/3,16/9,21/9):
            u.mem_write(data,bytes(0x200))
            for off,val in ((0x40,1.2),(0xb8,aspect),(0xe0,math.radians(angle))):u.mem_write(data+off,struct.pack('<f',val))
            u.reg_write(UC_X86_REG_RCX,data);call(0x12d6520)
            adapted=struct.unpack('<f',u.mem_read(data+0xe0,4))[0]
            put(UC_X86_REG_XMM0,adapted);put(UC_X86_REG_XMM1,aspect);vertical=math.degrees(call(0x11d7890))
            expected=math.degrees(2*math.atan(math.tan(math.radians(angle)/2)/(16/9)))
            assert abs(vertical-expected)<1e-4,(vertical,expected)
            cases.append(dict(horizontal_degrees=angle,aspect=aspect,vertical_degrees=vertical))
    transitions=[]
    for phase in (0,.1,.25,.5,.75,1):
        u.mem_write(data,bytes(0x100));u.mem_write(data,struct.pack('<i',-1))
        for off,val in ((0x10,math.radians(50)),(0x30,math.radians(90)),(0x58,phase)):
            u.mem_write(data+off,struct.pack('<f',val))
        u.mem_write(data+0x50,b'\x01');u.reg_write(UC_X86_REG_RCX,data)
        actual=math.degrees(call(0xde4c30));expected=90+(50-90)*phase
        assert abs(actual-expected)<1e-4,(actual,expected)
        transitions.append(dict(phase=phase,actual_degrees=actual))
    dolly_cases=[]
    for focus in (.15,.3033731225,1.):
        for distance in (0,.2):
            for phase in (0,.5,1):
                u.mem_write(data,bytes(0x100));u.mem_write(data,struct.pack('<i',-1))
                for off,val in ((0x10,math.radians(35)),(0x30,math.radians(90)),
                                (0x18,distance),(0x38,0),(0x58,phase)):
                    u.mem_write(data+off,struct.pack('<f',val))
                u.mem_write(data+0x50,b'\x01');u.reg_write(UC_X86_REG_RCX,data)
                put(UC_X86_REG_XMM1,focus)
                actual=call(0xde5c10)
                expected=2*math.atan2(math.tan(math.radians(90+(35-90)*phase)/2)*focus,focus+distance*phase)
                assert abs(actual-expected)<1e-5,(actual,expected)
                dolly_cases.append(dict(focus=focus,distance=distance,phase=phase,radians=actual))
    final_view_cases=[]
    for mode in (0,2):
        for viewport_aspect in (4/3,16/9,21/9):
            for distance in (0,.2):
                for offcenter in ((0,0),(.1,-.05)):
                    u.mem_write(data,bytes(0x200))
                    # A nonzero input translation distinguishes replacement from addition.
                    identity=[1,0,0,0,0,1,0,0,0,0,1,0,7,8,9,1]
                    u.mem_write(data,struct.pack('<16f',*identity))
                    u.mem_write(data+0x100,struct.pack('<i',mode))
                    u.mem_write(data+0x108,struct.pack('<4f',math.radians(35),*offcenter,distance))
                    u.mem_write(data+0xf4,struct.pack('<f',1000))
                    u.reg_write(UC_X86_REG_RCX,data);call(0x11d72e0)
                    view=list(struct.unpack('<16f',u.mem_read(data,64)))
                    projection=list(struct.unpack('<16f',u.mem_read(data+0x40,64)))
                    assert max(abs(a-b) for a,b in zip(view,identity[:12]+[0,0,-distance,1]))<1e-6
                    expected_x=1/math.tan(math.radians(35)/2)
                    assert abs(projection[0]-expected_x)<1e-5,projection
                    assert abs(projection[5]-expected_x*viewport_aspect)<1e-5,projection
                    assert abs(abs(projection[8])-abs(offcenter[0]))<1e-5,projection
                    assert abs(abs(projection[9])-abs(offcenter[1]))<1e-5,projection
                    final_view_cases.append(dict(mode=mode,aspect=viewport_aspect,distance=distance,
                        offcenter=list(offcenter),view=view,projection=projection))
    return dict(image_sha256=SHA,projection_cases=cases,linear_angle_cases=transitions,dolly_cases=dolly_cases,
                final_view_cases=final_view_cases,
                final_view_environment_stubs=['viewport aspect','video singleton','no custom aspect override'],
                final_view_dolly_replaces_translation=True,
                native_eye_transform_verified=False,latest_executable_tested=False)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('image',type=Path);p.add_argument('--output',type=Path,required=True)
    a=p.parse_args();r=audit(a.image);a.output.parent.mkdir(parents=True,exist_ok=True);a.output.write_text(json.dumps(r,indent=2))
    print(json.dumps(dict(output=str(a.output),case_counts={k:len(v) for k,v in r.items() if k.endswith('_cases')},
        native_eye_transform_verified=r['native_eye_transform_verified'],latest_executable_tested=r['latest_executable_tested'])))
