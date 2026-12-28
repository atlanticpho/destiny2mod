"""Execute the native local-camera read with deliberately different world data."""
import argparse,hashlib,json,struct
from pathlib import Path
from unicorn import Uc,UC_ARCH_X86,UC_MODE_64
from unicorn.x86_const import *
from audit_native_camera_math import BASE,SHA


def audit(image):
    blob=Path(image).read_bytes()
    if hashlib.sha256(blob).hexdigest()!=SHA:raise ValueError('Wrong native image')
    u=Uc(UC_ARCH_X86,UC_MODE_64);u.mem_map(BASE,(len(blob)+4095)&~4095);u.mem_write(BASE,blob)
    data=0x51000000;u.mem_map(data,0x10000)
    bp=data+0x2000;sp=data+0x1000;row=data+0x3000
    local=[0.,0.,0.,1.,0.,0.,1.66,1.]
    world=[0.,0.,0.,1.,31.,42.,53.,1.]
    u.mem_write(bp-0x10,struct.pack('<Q',row))
    u.mem_write(bp,struct.pack('<8f',*world))
    u.mem_write(row+0x10,struct.pack('<8f',*local))
    u.reg_write(UC_X86_REG_RBP,bp);u.reg_write(UC_X86_REG_RSP,sp)
    u.emu_start(BASE+0xd5d4f6,BASE+0xd5d513,count=32)
    actual=list(struct.unpack('<8f',u.mem_read(sp+0x60,32)))
    expected=list(struct.unpack('<8f',struct.pack('<8f',*local)))
    if actual!=expected:raise AssertionError((actual,expected))
    return dict(image_sha256=SHA,consumer='00D5D4F6-00D5D513',
        local_fixture=local,computed_world_fixture=world,actual=actual,
        selected_row_local_read_verified=True,provider_selection_executed=False,
        focus_computed_world_read='0129341B uses result+0x20; 0129342B uses result+0x10',
        latest_executable_verified=False)


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('image',type=Path);p.add_argument('--output',type=Path,required=True)
    a=p.parse_args();r=audit(a.image);a.output.parent.mkdir(parents=True,exist_ok=True)
    a.output.write_text(json.dumps(r,indent=2));print(r)
