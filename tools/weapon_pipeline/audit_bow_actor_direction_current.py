"""Current C0390 actor getter versus production Java, plus owned FP binders.

The original getter/copy/XY-mask/sqrt/validity run unchanged. Its imported CRT
atan2f is bridged to Windows UCRT atan2f; controlled actor directions are not a
claim that the original live parent/aim-selection program was executed.
"""
import argparse
import ctypes
import json
import os
import shutil
import struct
import subprocess
from pathlib import Path

import numpy as np
from unicorn import UC_HOOK_CODE, x86_const as x
from check_bow_current_object_vm import ObjectOracle
from divinity_current_native_index import BASE, CurrentNativeIndex
from source_motion import write, sha
from source_object_channels import load
from source_bow_actor_direction import discover


def run(roots,out):
    out=Path(out);out.mkdir(parents=True,exist_ok=True)
    index=CurrentNativeIndex();oracle=ObjectOracle(index);u=oracle.u
    if index.image[0x1AAFEFE:0x1AAFF00]!=b'\xff\x25':raise ValueError('Current CRT atan2f thunk differs')
    crt=ctypes.CDLL('ucrtbase.dll');atan=crt.atan2f;atan.argtypes=[ctypes.c_float,ctypes.c_float];atan.restype=ctypes.c_float
    calls=[]
    def imported(uc,address,size,data):
        def f(reg):return struct.unpack('<f',struct.pack('<I',uc.reg_read(reg)&0xFFFFFFFF))[0]
        a,b=f(x.UC_X86_REG_XMM0),f(x.UC_X86_REG_XMM1)
        value=atan(a,b);calls.append([a,b,value]);uc.reg_write(x.UC_X86_REG_XMM0,struct.unpack('<I',struct.pack('<f',value))[0])
        rsp=uc.reg_read(x.UC_X86_REG_RSP);target=struct.unpack('<Q',uc.mem_read(rsp,8))[0]
        uc.reg_write(x.UC_X86_REG_RSP,rsp+8);uc.reg_write(x.UC_X86_REG_RIP,target)
    u.hook_add(UC_HOOK_CODE,imported,begin=BASE+0x1AAFEFE,end=BASE+0x1AAFEFE)
    rng=np.random.default_rng(24504859)
    directions=[np.array(v,'f4') for v in ([1,0,0],[-1,0,0],[0,1,0],[0,-1,0],[0,0,1],[0,0,-1],[0,0,0])]
    directions.extend(rng.uniform(-1,1,(512,3)).astype('f4'))
    cases=[]
    for direction in directions:
        h=oracle.heap;u.mem_write(h,bytes(0x2000));u.mem_write(h+0xB2C,direction.tobytes())
        # Actual C4460 validity branch: a present original attachment bit; no
        # virtual/provider function needs substituting to execute this getter.
        u.mem_write(h+0xA64,struct.pack('<ii',0,-1));u.mem_write(h+0x1800,b'\xAA'*16)
        rsp=oracle.stack+0xF008;u.mem_write(rsp,struct.pack('<Q',oracle.stop))
        for reg,value in [(x.UC_X86_REG_RSP,rsp),(x.UC_X86_REG_RCX,h),(x.UC_X86_REG_RDX,h+0x1800)]:u.reg_write(reg,value)
        u.emu_start(BASE+0xC0390,oracle.stop,count=10000)
        if u.reg_read(x.UC_X86_REG_RIP)!=oracle.stop or u.reg_read(x.UC_X86_REG_RAX)&255!=1:raise AssertionError('Native actor getter did not return valid')
        actual=np.frombuffer(u.mem_read(h+0x1800,16),'<f4').copy()
        if np.any(actual[2:].view('u4')):raise AssertionError('Original angle upper lanes were not zero')
        cases.append(dict(source=direction.tolist(),native=actual.tolist(),native_bits=actual.view('u4').tolist()))
    write(out/'fixtures.json',dict(cases=cases))
    source=Path('src/main/java/com/atlanticpho/destiny2mod/client/render/NativeActorMaterialInputs.java')
    (out/'NativeActorMaterialInputs.java').write_text(source.read_text().replace('package com.atlanticpho.destiny2mod.client.render;',''))
    (out/'Probe.java').write_text('''import com.google.gson.*;import java.nio.file.*;public class Probe{public static void main(String[]a)throws Exception{var root=JsonParser.parseString(Files.readString(Path.of(a[0]))).getAsJsonObject();int count=0;float worst=0;for(var item:root.getAsJsonArray("cases")){var row=item.getAsJsonObject();var s=row.getAsJsonArray("source");var n=row.getAsJsonArray("native");float x=s.get(0).getAsFloat(),y=s.get(1).getAsFloat(),z=s.get(2).getAsFloat();var direct=NativeActorMaterialInputs.fromSource(x,y,z);var world=NativeActorMaterialInputs.fromMinecraft(y,z,-x);for(var result:new float[][]{direct,world})for(int i=0;i<4;i++){float e=Math.abs(result[i]-n.get(i).getAsFloat());worst=Math.max(worst,e);if(e>0.000002f||i>=2&&Float.floatToRawIntBits(result[i])!=0)throw new AssertionError("actor direction "+count+" lane "+i+" "+e);}count++;}System.out.println("BOW_ACTOR_DIRECTION_CURRENT passed "+count+" native/source/MC cases; max angle error="+worst);}}''')
    gson=next(Path('C:/Users/Administrator/.gradle/caches/modules-2/files-2.1/com.google.code.gson/gson').rglob('gson-*.jar'))
    classes=out/'classes';classes.mkdir(exist_ok=True)
    subprocess.run([shutil.which('javac'),'-encoding','UTF-8','-cp',str(gson),'-d',str(classes),str(out/'NativeActorMaterialInputs.java'),str(out/'Probe.java')],check=True)
    java=subprocess.run([shutil.which('java'),'-cp',str(classes)+os.pathsep+str(gson),'Probe',str(out/'fixtures.json')],check=True,capture_output=True,text=True)
    providers=[dict(root=str(root),profile=discover(root,load(root))) for root in map(Path,roots)]
    if any(p['profile'] is None for p in providers):raise AssertionError('No shaped original actor binder')
    for rva in (0xC0390,0x22EFF0,0xC4460):index.dump(rva,out/f'current-{rva:08X}.asm')
    report=dict(status='passed',current_image_sha256=index.sha256,native_getter_rva='000C0390',native_instructions_unmodified=True,
        stubs=['Original imported CRT atan2f -> Windows UCRT atan2f'],security_cookie_skip_unused=True,
        original_actor_validity_executed=True,original_live_parent_dispatch_executed=False,
        case_count=len(cases),crt_calls=len(calls),production_java_sha256=sha(source.read_bytes()),stdout=java.stdout,providers=providers)
    write(out/'report.json',report);print(java.stdout.strip());return report


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('roots',nargs='+');p.add_argument('--out',required=True);a=p.parse_args();run(a.roots,a.out)
