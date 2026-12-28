"""Compare GLSL Wander to the extracted original SIMD function, with RIP-only relocation."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import ctypes as c
import hashlib
import json
import struct
import sys
import numpy as np
from check_native_shockwave_gpu import ROOT,ORIGINAL,moderngl
sys.path.insert(0,str(_project_path(ROOT/'tools/destiny_skill_assets')))
from native_particle_math import wander_glsl


def main():
    source=ORIGINAL/'engine_86657';meta=json.loads((source/'provenance.json').read_text())
    raw=(source/'wander.bin').read_bytes()
    assert hashlib.sha256(raw).hexdigest()==next(f['sha256'] for f in meta['functions'] if f['name']=='wander')
    code=bytearray(raw);code.extend(bytes((-len(code))%16));offsets={}
    for key,value in meta['constants'].items():offsets[key]=len(code);code.extend(bytes.fromhex(value))
    for row in meta['wander_relocations']:
        struct.pack_into('<i',code,row['instruction']+row['disp_offset'],offsets[row['constant']]-(row['instruction']+row['size']))
    k=c.WinDLL('kernel32',use_last_error=True)
    k.VirtualAlloc.argtypes=[c.c_void_p,c.c_size_t,c.c_uint,c.c_uint];k.VirtualAlloc.restype=c.c_void_p
    k.VirtualProtect.argtypes=[c.c_void_p,c.c_size_t,c.c_uint,c.POINTER(c.c_uint)]
    k.VirtualFree.argtypes=[c.c_void_p,c.c_size_t,c.c_uint]
    address=k.VirtualAlloc(None,len(code),0x3000,0x04)
    if not address:raise c.WinError(c.get_last_error())
    try:
        c.memmove(address,bytes(code),len(code));old=c.c_uint()
        if not k.VirtualProtect(address,len(code),0x20,c.byref(old)):raise c.WinError(c.get_last_error())
        native=c.CFUNCTYPE(c.c_void_p,c.c_void_p,c.c_void_p)(address)
        values=np.concatenate([np.linspace(-64,64,2049,dtype='f4'),np.array([0,.5,1,1.2345,1e-5],dtype='f4')])
        expected=[]
        for v in values:
            arg=(c.c_float*4)(v,100,-10,3);out=(c.c_float*4)();native(out,arg);expected.append(list(out))
        ctx=moderngl.create_standalone_context(require=430)
        shader=ctx.compute_shader('''#version 430 core
layout(local_size_x=1) in;
layout(std430,binding=0) readonly buffer Inputs { float value[]; };
layout(std430,binding=1) writeonly buffer Outputs { vec4 result[]; };
'''+wander_glsl()+'''void main(){uint i=gl_GlobalInvocationID.x;result[i]=nativeWander(vec4(value[i],100,-10,3));}''')
        a=ctx.buffer(values.tobytes());b=ctx.buffer(reserve=len(values)*16)
        a.bind_to_storage_buffer(0);b.bind_to_storage_buffer(1);shader.run(len(values));ctx.memory_barrier()
        actual=np.frombuffer(b.read(),np.float32).reshape(-1,4);expected=np.array(expected,np.float32)
        error=float(np.max(np.abs(actual-expected)));assert error<1e-6,error
        out=_project_path(ROOT/'build/native-particle-math-checks');out.mkdir(exist_ok=True)
        report=dict(cases=len(values),max_error=error,reference='original 86657 CPU machine code; only RIP displacements relocated',
            opcode=41,function_rva=0x3b7990,gpu=ctx.info['GL_RENDERER'])
        (out/'report.json').write_text(json.dumps(report,indent=2)+'\n');print(report)
    finally:k.VirtualFree(address,0,0x8000)


if __name__=='__main__':main()
