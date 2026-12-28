"""Export original work[59] shader pair and independently addressable particle curves.

The particle VM is a different domain from the material VM. Unknown operations are
retained as explicit inputs; no material-VM meaning is silently assigned to them.
"""
import hashlib
import json
import struct
from grenade_vfx import OUT, ROOT, array, write
from dxbc_assembly import disassemble
from export_native_spark import translate

DEST=ROOT/'src/main/resources/assets/destiny2mod/native_vfx/shockwave'


def vector(values):
    # Hex bits preserve the exact original float constants through GLSL parsing.
    return 'uintBitsToFloat(uvec4('+','.join(f'0x{v:08x}u' for v in values)+'))'


def curves(data,opaque_statements=None):
    constants=[vector(struct.unpack_from('<4I',data,p)) for p in array(data,0x60,16,0x80800090)]
    rows=list(array(data,0x50,1,0x80800009));code=data[rows[0]:rows[-1]+1]
    stack=[];writes=[];i=0
    # Every pushed value is a vec4. Field 4..7 selects and replicates one lane.
    def read(bank,reg,field):
        if field not in range(8):raise ValueError('Unknown field shape')
        return dict(kind='read',bank=bank,register=reg,field=field)
    while i<len(code):
        if i in (opaque_statements or {}):
            raw=bytes.fromhex(opaque_statements[i])
            if stack or code[i:i+len(raw)]!=raw or raw[-4]!=0x3f:
                raise ValueError('Opaque statement does not match the audited source range')
            writes.append(dict(offset=i+len(raw)-4,target=list(raw[-3:]),
                expression=dict(kind='unresolved',raw_hex=raw.hex(),offset=i)))
            i+=len(raw);continue
        start=i;op=code[i];i+=1
        if op in (0x3e,0x3f):
            bank,reg,field=code[i:i+3];i+=3
            if op==0x3e:stack.append(read(bank,reg,field))
            else:
                if len(stack)!=1:raise ValueError(('Unexpected stack at store',start,len(stack)))
                writes.append(dict(offset=start,target=[bank,reg,field],expression=stack.pop()))
        elif op in (0x34,0x35,0x37,0x22,0x43,0x47):
            arg=code[i];i+=1
            if op==0x34:stack.append(dict(kind='constant',index=arg))
            elif op in (0x43,0x47):stack.append(dict(kind='unresolved',opcode=op,argument=arg))
            else:stack.append(dict(kind={0x35:'lerp',0x37:'spline',0x22:'swizzle'}[op],argument=arg,input=stack.pop()))
        elif op in (0x23,0x1a,0x1d,0x21,0x29):
            stack.append(dict(kind={0x23:'saturate',0x1a:'fraction',0x1d:'negate',0x21:'splat_x',0x29:'wander'}[op],input=stack.pop()))
        elif op==0x3d:stack.append(dict(kind='unresolved',opcode=op,offset=start))
        elif op in (0x02,0x03,0x08,0x09,0x0c,0x0d,0x0f,0x12):
            count=3 if op==0x12 else 2
            values=stack[-count:];del stack[-count:]
            if len(values)!=count:raise ValueError('Stack underflow')
            stack.append(dict(kind={2:'subtract',3:'multiply',8:'min',9:'max',12:'merge13',13:'merge22',15:'cubic',18:'mad'}[op],inputs=values))
        else:raise ValueError(f'Unsupported particle opcode {op:02x} at {start:x}')
    if stack:raise ValueError('Unconsumed expression stack')
    return constants,writes,code


def expression_glsl(node,constants):
    kind=node['kind']
    if kind=='constant':return constants[node['index']]
    if kind=='read':
        key=(node['bank'],node['register'],node['field'])
        if key==(1,0,7):return 'vec4(NormalizedAge)'
        if key==(5,2,7):return 'vec4(ExternalRadius)'
        raise ValueError(f'Unresolved particle field {key}')
    if kind=='unresolved':
        if node['opcode']==0x47 and node.get('argument')==1:return 'vec4(ExternalScale)'
        raise ValueError('Unresolved operation '+str(node))
    if 'input' in node:
        x=expression_glsl(node['input'],constants)
        if kind=='saturate':return f'clamp({x},0.0,1.0)'
        if kind=='fraction':return f'fract({x})'
        if kind=='swizzle':
            # In this source all selected expressions use xxxx; reject other encodings.
            if node['argument']!=0:raise ValueError('Unresolved swizzle encoding')
            return f'({x}).xxxx'
        index=node['argument']
        if kind=='lerp':return f'({constants[index]}+{x}*({constants[index+1]}-{constants[index]}))'
        if kind=='spline':return 'nativeSpline('+','.join([x]+constants[index:index+5])+')'
    values=[expression_glsl(n,constants) for n in node['inputs']]
    if kind=='multiply':return '('+'*'.join(values)+')'
    if kind=='subtract':return f'({values[0]}-{values[1]})'
    if kind=='cubic':return f'nativeCubic({values[0]},{values[1]})'
    if kind=='mad':return f'({values[0]}*{values[1]}+{values[2]})'
    raise ValueError('Unsupported selected expression '+kind)


def export():
    DEST.mkdir(parents=True,exist_ok=True)
    digest=lambda b:hashlib.sha256(b).hexdigest()
    program=(OUT/'raw/80BDE32B.bin').read_bytes()
    constants,writes,code=curves(program)
    # Direct writes to native VS attributes: distortion, radius, dissolve, brightness, opacity.
    channels={'distortion':[1,2,5],'radius':[1,2,6],'dissolve':[1,2,7],'brightness':[1,3,4],'opacity':[1,3,5]}
    chosen={name:next(w for w in writes if w['target']==target) for name,target in channels.items()}
    shader='''#version 430 core
layout(local_size_x=1) in;
layout(std430,binding=1) writeonly buffer Result { vec4 particleOut[]; };
uniform float NormalizedAge;
uniform float ExternalRadius;
uniform float ExternalScale;
vec4 nativeCubic(vec4 t,vec4 c) { return (c.x*t+c.y)*(t*t)+(c.z*t+c.w); }
vec4 nativeSpline(vec4 t,vec4 a,vec4 b,vec4 c,vec4 d,vec4 knots) {
    vec4 values=(a*t+b)*(t*t)+(c*t+d);
    bvec4 passed=greaterThanEqual(t,knots);
    // Piecewise cubic with a final endpoint. Exactly one lane contributes for ordered knots.
    return vec4((passed.x!=passed.y?values.x:0.0)+(passed.y!=passed.z?values.y:0.0)
               +(passed.z!=passed.w?values.z:0.0)+(passed.w?values.w:0.0));
}
void main() {
'''
    for name,node in chosen.items():shader+=f'    float {name}=({expression_glsl(node["expression"],constants)}).x;\n'
    shader+='''    particleOut[0]=vec4(0,0,0,NormalizedAge);
    particleOut[1]=vec4(0); // Explicit stationary, unrotated host emitter.
    particleOut[2]=vec4(0,distortion,radius,dissolve);
    particleOut[3]=vec4(brightness,opacity,0,0); // Host random rotation fixed to zero.
}
'''
    (DEST/'curves.comp').write_text(shader,encoding='ascii',newline='\n')
    records=[]
    import native_depth_adapter as depth
    vertex=dict(header=['uniform mat4 HostClip;']+depth.VERTEX_HEADER+[f'out vec4 NativeV{i};' for i in range(4)],
                inputs=['uvec4 v4=uvec4(gl_VertexID);']+[f'uvec4 v{i}=floatBitsToUint(particleIn[gl_InstanceID*4+{i}]);' for i in range(4)],
                outputs=[f'NativeV{i}=uintBitsToFloat(o{i});' for i in range(4)]+depth.vertex_outputs('o4'))
    pixel=dict(header=['uniform sampler2D t0;','uniform sampler2D t1;',
                       'uniform vec2 HostViewport;','out vec4 fragColor;']+depth.PIXEL_HEADER+[f'in vec4 NativeV{i};' for i in range(4)],
               inputs=[f'uvec4 v{i}=floatBitsToUint(NativeV{i});' for i in range(4)]+[
                   'uvec4 v4=floatBitsToUint(vec4(gl_FragCoord.x,HostViewport.y-gl_FragCoord.y,gl_FragCoord.zw));'],
               outputs=['fragColor=uintBitsToFloat(o0);'])
    for tag,name,config in [('8152C86A','vertex.vert',vertex),('8152C83F','pixel.frag',pixel)]:
        dxbc=(OUT/f'shaders/{tag}.dxbc').read_bytes();asm=disassemble(dxbc)
        glsl,ops=translate(asm,graphics=config)
        # Different stages have differently sized CB0/12. OpenGL uniforms share a program namespace.
        prefix='vs_' if name.endswith('vert') else 'ps_'
        import re
        glsl=re.sub(r'\bcb(\d+)\b',lambda m:prefix+m.group(),glsl)
        (DEST/name).write_text(glsl,encoding='ascii',newline='\n')
        records.append(dict(shader=tag,file=name,dxbc_sha256=digest(dxbc),glsl_sha256=digest(glsl.encode()),instructions=ops))
    textures=[]
    for tag in ('80C704C6','80C709EA'):
        dds=(OUT/f'textures/{tag}.dds').read_bytes();(DEST/f'{tag.lower()}.dds').write_bytes(dds)
        textures.append(dict(tag=tag,dxgi=struct.unpack_from('<I',dds,128)[0],sha256=digest(dds)))
    report=dict(node=59,node_name='shockwave',particle='8152829E',material='8152C841',program='80BDE32B',
        program_sha256=digest(program),program_hex=code.hex(),selected_curves=chosen,all_writes=writes,
        curves_glsl_sha256=digest(shader.encode()),shaders=records,textures=textures,
        grenade_binding_verified=False,emitter_vm_complete=False,full_explosion=False,depth_adapter=depth.PROVENANCE,
        host_inputs=dict(lifetime_seconds=.215,lifetime_verified=False,normalized_age='elapsed / host lifetime',
                         external_radius=0,external_scale=0,position=[0,0,0],rotation=0,
                         uv_transform=[1.5,1.5,0,0],uv_animation_verified=False,scene_depth='Minecraft snapshot when available; far for offline probe',exposure=[1,1]))
    write(DEST/'provenance.json',report);write(OUT/'native_shockwave_port.json',report)
    print(json.dumps(dict(curves=len(chosen),shaders=len(records),textures=len(textures))))


if __name__=='__main__':export()
