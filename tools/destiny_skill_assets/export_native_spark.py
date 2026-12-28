"""Translate the four original node-61 DXBC stages, preserving raw register bits.

Only the observed instruction subset is supported; unknown operations fail closed.
The scene/extern bindings remain a documented diagnostic host adapter, not a claim
that arc_grenades/node61 is the complete pulse-grenade explosion.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
import re
from dxbc_assembly import disassemble
from grenade_vfx import OUT, ROOT, write
import native_collision_adapter as collision

DEST = _project_path(ROOT/'src/main/resources/assets/destiny2mod/native_vfx/spark')
STAGES = {'birth':'80FA395E','update':'80FEA909','prepare':'80FEA903','vertex':'80FEA503'}


def arguments(text):
    result=[]; start=0; depth=0
    for i,ch in enumerate(text):
        if ch in '([':depth+=1
        elif ch in ')]':depth-=1
        elif ch==',' and depth==0:result.append(text[start:i].strip());start=i+1
    result.append(text[start:].strip())
    return result


def ref(text):
    # Dynamic indices are integer register contents, not numeric float conversions.
    return re.sub(r'\[(r\d+\.[xyzw])\s*\+\s*(\d+)\]', r'[int(\1) + \2]', text)


def source(text, kind='f'):
    negative=text.startswith('-')
    if negative:text=text[1:]
    absolute=text.startswith(('abs(', '|'))
    if absolute:text=text[1:-1] if text.startswith('|') else text[4:-1]
    if text.startswith('l('):
        words=arguments(text[2:-1])
        if not all(re.fullmatch(r'0x[0-9a-fA-F]{8}',v) for v in words):
            raise ValueError('Imprecise literal: '+text)
        if len(words)==1:words*=4
        raw='uvec4('+','.join(v+'u' for v in words)+')'
    else:
        match=re.fullmatch(r'(.+?)(?:\.([xyzw]{1,4}))?',text)
        base,swizzle=match.groups();base=ref(base)
        if base.startswith('cb'):base='floatBitsToUint('+base+')'
        raw=base if swizzle is None else base+'.'+(swizzle*4 if len(swizzle)==1 else swizzle)
        if swizzle is not None and len(swizzle) not in (1,4):raise ValueError(text)
    value={'f':lambda:f'uintBitsToFloat({raw})','u':lambda:raw,'i':lambda:f'ivec4({raw})'}[kind]()
    if absolute:value='abs('+value+')'
    if negative:value='(-'+value+')'
    return value


def translate(assembly, vertex=False, graphics=None):
    lines=[];decl=[];serial=0;ops={}
    def assign(dst, expr, kind='f', saturated=False):
        nonlocal serial
        if dst=='null':return
        if saturated:expr='clamp('+expr+',0.0,1.0)'
        encoded={'f':lambda:'floatBitsToUint('+expr+')','u':lambda:'uvec4('+expr+')','b':lambda:'mask('+expr+')'}[kind]()
        # Full RHS temporary prevents clobbering aliasing source/destination swizzles.
        serial+=1
        if kind=='f':
            lines.append(f'  precise vec4 f{serial} = {expr};')
            encoded=f'floatBitsToUint(f{serial})'
        lines.append(f'  uvec4 z{serial} = {encoded};')
        match=re.fullmatch(r'(.+?)\.([xyzw]+)',dst)
        if not match:raise ValueError('Destination '+dst)
        base,swizzle=match.groups()
        lines.append(f'  {ref(base)}.{swizzle} = z{serial}.{swizzle};')
    for raw in assembly.splitlines():
        line=raw.strip()
        if not line or line.startswith('//') or line in ('cs_5_0','vs_5_0','ps_5_0'):continue
        op,_,tail=line.partition(' ')
        if op.startswith('dcl_'):
            if op=='dcl_constantbuffer':
                name,count=re.match(r'CB(\d+)\[(\d+)\]',tail).groups()
                decl.append(f'uniform vec4 cb{name}[{count}];')
            elif op=='dcl_temps':decl.extend(f'uvec4 r{i};' for i in range(int(tail)))
            elif op=='dcl_indexableTemp':decl.append('uvec4 '+tail.split(',')[0]+';')
            elif op=='dcl_output' or op=='dcl_output_siv':
                declaration='uvec4 '+tail.split('.')[0]+';'
                if declaration not in decl:decl.append(declaration)
            continue
        ops[op]=ops.get(op,0)+1
        args=arguments(tail)
        if op=='ret':continue
        if op=='endif':lines.append('  }');continue
        if op=='if_nz':lines.append('  if (('+source(args[0],'u')+').x != 0u) {');continue
        if op=='store_uav_typed':
            if args[0]!='u0.xyzw':raise ValueError(line)
            lines.append('  particleOut[int(('+source(args[1],'u')+').x)] = '+source(args[2])+';');continue
        if op.startswith('ld_indexable'):
            resource,swizzle=args[2].split('.')
            if '(buffer)' in op:expr='particleIn[int(('+source(args[1],'u')+').x)].'+swizzle
            elif '(texture2d)' in op:expr=f'loadScene{resource[1:]}(ivec2(({source(args[1],"i")}).xy)).'+swizzle
            else:raise ValueError(line)
            assign(args[0],expr);continue
        if op.startswith(('sample_indexable','sample_l_indexable')) and graphics:
            resource,swizzle=args[2].split('.')
            dimension=op.split('(')[1].split(')')[0]
            binding=graphics.get('samplers',{}).get(resource,('texture2d','s1'))
            if (dimension,args[3])!=tuple(binding) or dimension not in ('texture2d','texture3d'):
                raise ValueError('Unmapped native sampler: '+line)
            coordinates='xy' if dimension=='texture2d' else 'xyz'
            explicit_lod=op.startswith('sample_l_indexable')
            if len(args)!=(5 if explicit_lod else 4):raise ValueError('Unsupported sample operands: '+line)
            sample=(f'textureLod({resource},({source(args[1])}).{coordinates},({source(args[4])}).x)'
                    if explicit_lod else f'texture({resource},({source(args[1])}).{coordinates})')
            assign(args[0],f'{sample}.{swizzle}');continue
        if op=='sincos':
            # Both destinations consume the old source value.
            serial+=1;tmp=f'sc{serial}';lines.append(f'  vec4 {tmp} = {source(args[2])};')
            assign(args[0],f'sin({tmp})');assign(args[1],f'cos({tmp})');continue
        saturated=op.endswith('_sat');op=op.removesuffix('_sat')
        if op=='imul':
            if args[0]!='null':raise ValueError('High multiply not supported')
            args=args[1:]
        dst=args[0];s=args[1:]
        floats=[source(a) for a in s];uints=[source(a,'u') for a in s]
        signed=[source(a,'i') for a in s]
        kind='f'
        if op in ('add','mul','div'):expr=f'({floats[0]} '+{'add':'+','mul':'*','div':'/'}[op]+f' {floats[1]})'
        elif op=='mad':expr=f'({floats[0]} * {floats[1]} + {floats[2]})'
        elif op in ('min','max'):expr=op+'('+','.join(floats)+')'
        elif op.startswith('dp'):
            n=int(op[2]);sw='xyzw'[:n];expr=f'vec4(dot(({floats[0]}).{sw},({floats[1]}).{sw}))'
        elif op in ('frc','sqrt','rsq','log','exp','round_ne','round_ni'):
            fn={'frc':'fract','rsq':'inversesqrt','log':'log2','exp':'exp2','round_ne':'roundEven','round_ni':'floor'}.get(op,op)
            expr=fn+'('+floats[0]+')'
        elif op=='mov':
            numeric=saturated or s[0].startswith(('-', 'abs('))
            expr=floats[0] if numeric else uints[0];kind='f' if numeric else 'u'
        elif op=='movc':expr=f'selectBits({uints[2]},{uints[1]},notEqual({uints[0]},uvec4(0)))';kind='u'
        elif op in ('ftoi','ftou'):expr=('ivec4' if op=='ftoi' else 'uvec4')+'('+floats[0]+')';kind='u'
        elif op in ('itof','utof'):expr=('vec4('+signed[0]+')') if op=='itof' else ('uintToFloatEven('+uints[0]+')')
        elif op in ('lt','ge','ult','ilt'):
            values=uints if op=='ult' else signed if op=='ilt' else floats
            expr=('greaterThanEqual' if op=='ge' else 'lessThan')+'('+','.join(values)+')';kind='b'
        elif op in ('and','or','xor','iadd','imul','ushr','ishl'):
            operator={'and':'&','or':'|','xor':'^','iadd':'+','imul':'*','ushr':'>>','ishl':'<<'}[op]
            # Signed add/multiply have the same low 32 bits as unsigned arithmetic.
            values=uints
            if op=='iadd' and s[0].startswith('-'):values[0]='(uvec4(0)-'+source(s[0][1:],'u')+')'
            expr=f'({values[0]} {operator} {values[1]})';kind='u'
        elif op=='imad':expr=f'({uints[0]} * {uints[1]} + {uints[2]})';kind='u'
        else:raise ValueError('Unsupported: '+line)
        assign(dst,expr,kind,saturated)
    header=['#version 430 core','// Generated from native DXBC; raw uint registers preserve integer/float bit aliasing.',
            'uvec4 selectBits(uvec4 a,uvec4 b,bvec4 c) { return uvec4(c.x?b.x:a.x,c.y?b.y:a.y,c.z?b.z:a.z,c.w?b.w:a.w); }',
            'uvec4 mask(bvec4 v) { return selectBits(uvec4(0),uvec4(0xffffffffu),v); }',
            'float uintEven(uint v) { int e=findMSB(v); if(e<=23) return float(v); uint shift=uint(e-23); uint m=v>>shift; uint tail=v&((1u<<shift)-1u); uint midpoint=1u<<(shift-1u); if(tail>midpoint || (tail==midpoint && (m&1u)!=0u)) ++m; return uintBitsToFloat((uint(e+126)<<23)+m); }',
            'vec4 uintToFloatEven(uvec4 v) { return vec4(uintEven(v.x),uintEven(v.y),uintEven(v.z),uintEven(v.w)); }',
            'layout(std430,binding=0) readonly buffer InputParticles { vec4 particleIn[]; };']
    uniforms=[d for d in decl if d.startswith('uniform')];locals_=[d for d in decl if not d.startswith('uniform')]
    header+=uniforms
    if graphics:
        header+=graphics['header']
        header+=['void main() {']+graphics['inputs']
    elif vertex:
        header+=['uniform mat4 HostClip;','out vec4 nativeUvOpacity;','out vec2 nativeSizeBrightness;',
                 'void main() {','uvec4 v7 = uvec4(gl_VertexID);']
        header += [f'uvec4 v{i} = floatBitsToUint(particleIn[gl_InstanceID*7+{i}]);' for i in range(7)]
    else:
        header+=['layout(local_size_x=64) in;',
                 'layout(std430,binding=1) writeonly buffer OutputParticles { vec4 particleOut[]; };']
        if 'loadScene' in '\n'.join(lines):
            header+=['// Empty-scene adapter. Native depth/normal collision bindings are not installed.',
                     'vec4 loadScene0(ivec2 p) { return vec4(0.5,0.5,1,1); }',
                     'vec4 loadScene1(ivec2 p) { return vec4(0); }']
        header+=['void main() {','uvec4 vThreadID = uvec4(gl_GlobalInvocationID,0);']
    ending=[]
    if graphics:ending=graphics['outputs']
    elif vertex:ending=['nativeUvOpacity=uintBitsToFloat(o0);','nativeSizeBrightness=uintBitsToFloat(o3).xy;',
                      '// cb12 projection is an identity host frame; Minecraft clip transform follows.',
                      'gl_Position=HostClip*uintBitsToFloat(o4);']
    return '\n'.join(header+locals_+lines+ending+['}'])+'\n',ops


def export():
    DEST.mkdir(parents=True,exist_ok=True)
    records=[]
    for name,tag in STAGES.items():
        data=(OUT/f'shaders/{tag}.dxbc').read_bytes();asm=disassemble(data)
        (OUT/f'shaders/{tag}.asm').write_text(asm,encoding='ascii')
        glsl,ops=translate(asm,name=='vertex')
        if name=='update':glsl=collision.install(glsl)
        filename=name+('.vert' if name=='vertex' else '.comp')
        (DEST/filename).write_text(glsl,encoding='ascii',newline='\n')
        records.append(dict(stage=name,shader=tag,dxbc_sha256=hashlib.sha256(data).hexdigest(),
                            glsl_sha256=hashlib.sha256(glsl.encode()).hexdigest(),instructions=ops))
    # Literal original PS arithmetic, with the native vertex outputs now connected.
    fragment='''#version 430 core
uniform sampler2D NativeMask;
uniform vec4 CB13;
in vec4 nativeUvOpacity;
in vec2 nativeSizeBrightness;
out vec4 fragColor;
void main() {
    vec3 c=nativeSizeBrightness.y*vec3(CB13.w,CB13.w,1.0)*CB13.zzw;
    float coverage=clamp(nativeUvOpacity.z*pow(texture(NativeMask,nativeUvOpacity.xy).r,2.20000005),0.0,1.0);
    c*=vec3(coverage,coverage,CB13.z);
    fragColor=vec4(c*vec3(0.0669009984,0.467738986,coverage),0.0);
}
'''
    (DEST/'spark.frag').write_text(fragment,encoding='ascii',newline='\n')
    pixel=(OUT/'shaders/80BFDAB4.dxbc').read_bytes()
    texture=(DEST.parent/'textures/80c70c86.dds').read_bytes()
    report=dict(build='86657.20.08.23.1800.d2_rc',source_sequence='80EF1C70',node=61,particle='80FC672B',
                stages=records,grenade_binding_verified=False,full_explosion=False,
                pixel_shader='80BFDAB4',pixel_sha256=hashlib.sha256(pixel).hexdigest(),
                fragment_sha256=hashlib.sha256(fragment.encode()).hexdigest(),
                texture='80C70C86',texture_sha256=hashlib.sha256(texture).hexdigest(),
                mode='native_particle_dynamics_with_explicit_host_inputs',collision_adapter=collision.PROVENANCE,
                host_inputs=dict(count=25,step_seconds=1/60,transforms='identity',external_scalar=3,
                                 step_bindings='particle_compute_bindings.json: all four age/integration/force/damping step slots',
                                 exposure=[1,1],scene='Minecraft copied depth and reconstructed normals; empty scene for baseline',
                                 grenade_trigger='opt-in MOD pulse cadence, not native emitter VM'),
                unresolved=['emitter VM and spawn schedule','native extern values','in-game scene collision acceptance',
                            'grenade variant binding','other six particle layers','blend state','original exposure'])
    write(DEST/'provenance.json',report)
    write(OUT/'native_spark_port.json',report)
    print(json.dumps(dict(stages=len(records),instructions=sum(sum(r['instructions'].values()) for r in records))))


if __name__=='__main__':export()
