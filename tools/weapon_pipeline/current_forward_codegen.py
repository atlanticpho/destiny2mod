"""Translate owned forward PS register arithmetic; never infer a material by name.

The generated fragment keeps source UV/colour arithmetic. D2 atmosphere, exposure
and screen visibility are named neutral MC scene adapters. Geometry is skinned by
the existing source-pose path. The catalog records both original program hashes.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json,re
from pathlib import Path
from source_motion import sha,read,write
ROOT=_project_path(Path(__file__)).resolve().parents[2]
CATALOG=_project_path(Path(__file__)).with_name('current_forward_programs.json')
SCREEN_DYE_PIXEL='89820c9038f9e52674353b1c7c285ff8c2e9dad36d7991165ab3ba0b1d532f0a'

def screen_dye_source(source):
    """Fold only the static, per-triangle PlayerGear term into owned atlases."""
    start=source.index('  r1.w = (uint)v2.w;')
    end=source.index('  r3.yzw = saturate(r4.zyx',start)
    source=source[:start]+'''  r4.xyz = t0.Sample(s2_s, v3.xy).xyz;
  r2.xyzw = t4.Sample(s2_s, v3.xy);
  r4.w = r2.w;
'''+source[end:]
    source=source.replace('cb7[r3.x+0].xyz * r4.xyz','t5.Sample(s2_s, v3.xy).xyz * r4.xyz')
    source=source.replace('Texture2D<float4> t6 : register(t6);','Texture2D<float4> t5 : register(t5);')
    return source

def convert(source,variant,screen_dye=False):
    if screen_dye:source=screen_dye_source(source)
    inputs=dict((n,s)for _,n,s in re.findall(r'((?:float|uint)\d?) (v\d+) : (\w+)',source))
    sample_pairs=sorted(set((int(t),int(s))for t,s in re.findall(r't(\d+)\.Sample\w*\(s(\d+)_s',source)if int(t)not in(15,20,21)))
    if len(sample_pairs)>7:raise ValueError('Too many material samplers')
    body=source[source.index('{',source.index('void main'))+1:source.rfind('}')]
    # DXBC comparisons are signed all-one masks. This exported sign sequence
    # uses them arithmetically, unlike condition-only programs. Admit only the
    # complete known sequence; all other integer casts remain unsupported.
    signed_masks=False
    sign_sequence='r1.xy = (int2)-r1.xy + (int2)r1.zw;\n  r1.xy = (int2)r1.xy;'
    if sign_sequence in body:
        if body.count(sign_sequence)!=1:raise ValueError('Ambiguous signed-mask sequence')
        body=body.replace(sign_sequence,'r1.xy = -r1.xy + r1.zw;')
        signed_masks=True
    if re.search(r'\(u?int|asuint|asfloat|\.Load\(|cb(?:3|10)\[',body):raise ValueError('Unimplemented typed/scene operation')
    body=re.sub(r'  uint4.*?;|  float4 fDest;', '',body)
    body=body.replace('float4 ','vec4 ').replace('float3 ','vec3 ').replace('float2 ','vec2 ')
    body=re.sub(r'cb0\[(\d+)\]',r'Cb\1',body)
    if screen_dye:
        body=body.replace('cb12[12]','vec4(0.0,0.0,1.0/SceneSize.x,1.0/SceneSize.y)')
        body=body.replace('cb13[12]','vec4(0.0,0.0,SceneSize.x,SceneSize.y)')
    body=re.sub(r'cb12\[(\d+)\]',lambda m:'vec4(1.0)'if int(m[1])in(12,13)else'vec4(0.0)',body)
    body=re.sub(r'cb(?:8|13)\[\d+\]', 'vec4(1.0)',body)
    # Neutral scene visibility/atmosphere, not copied pixels from another scope.
    body=re.sub(r't(?:15|20|21)\.SampleLevel\(s\d+_s, [^,]+, 0\)', 'vec4(1.0)',body)
    body=re.sub(r't(\d+)\.Sample\(s(\d+)_s, ([^)]+)\)',lambda m:f'patternRead({sample_pairs.index((int(m[1]),int(m[2])))}, {m[3]})',body)
    if '.Sample' in body:raise ValueError('Unimplemented sample instruction')
    body=body.replace('float4(', 'vec4(').replace('float3(', 'vec3(').replace('float2(', 'vec2(')
    body=body.replace('frac(', 'fract(').replace('rsqrt(', 'inversesqrt(').replace('ddx_coarse(', 'dFdx(').replace('ddy_coarse(', 'dFdy(')
    body=re.sub(r'(?<![\w.])\d+(?:\.\d*)?(?:[eE][+-]?\d+)?',lambda m:m[0]+'.0'if not any(c in m[0]for c in'.eE')else m[0],body)
    body=re.sub(r'patternRead\((\d+)\.0,',r'patternRead(\1,',body)
    def width(s):
        if re.fullmatch(r'\d+(?:\.\d+)?',s.strip()):return 1
        m=re.search(r'\.([xyzwrgba]+)\b',s);return len(m[1])if m else 4 if s.strip().startswith(('vec4','r','Cb'))else 1
    lines=[]
    for line in body.splitlines():
        match=re.match(r'(\s*)([ro]\d+\.([xyzw]+)) = (.+);',line)
        if match:
            indent,lhs,sw,expr=match.groups();n=len(sw);typ='float'if n==1 else f'vec{n}'
            if expr.startswith('cmp('):
                a,op,b=re.fullmatch(r'cmp\((.*?) (>=|<=|==|!=|>|<) (.*?)\)',expr).groups()
                if n==1:expr=f'float({a} {op} {b})'
                else:
                    fn={'>=':'greaterThanEqual','<=':'lessThanEqual','==':'equal','!=':'notEqual','>':'greaterThan','<':'lessThan'}[op]
                    expr=f'{typ}({fn}({typ}({a}), {typ}({b})))'
                if signed_masks:expr='-'+expr
            elif '?'in expr:
                cond,a,b=re.fullmatch(r'(.*?) \? (.*?) : (.*)',expr).groups()
                expr=f'({cond} != 0.0 ? {a} : {b})'if width(cond)==1 else f'mix({typ}({b}), {typ}({a}), notEqual({cond}, {typ}(0.0)))'
            expr=re.sub(r'\bsaturate\(', 'd2CurrentSaturate(',expr)
            if re.fullmatch(r'-?[\d.e+-]+',expr):expr=f'{typ}({expr})'
            line=f'{indent}{lhs} = {expr};'
        lines.append(line)
    body='\n'.join(lines).replace('o0.', 'fragColor.').replace('patternRead(', 'nativeCompositeSample(')
    pre=['vec4 v0=vec4(normalize(viewNormal),1.0);','vec4 v1=vec4(normalize(ViewTangent.xyz),0.0);','vec4 v2=vec4(cross(v0.xyz,v1.xyz)*ViewTangent.w,0.0);','vec4 v3=texCoord.xyxy;','vec4 v4=vec4(viewPosition,0.0);']
    for name,semantic in inputs.items():
        if name in ('v0','v1','v2','v3','v4'):continue
        if semantic.startswith('SV_isFrontFace'):
            pre.append(f'vec4 {name}=vec4(gl_FrontFacing?1.0:0.0);')
            continue
        pre.append(f'vec4 {name}='+('clamp(vertexTangent*.5+.5,0.0,1.0);'if semantic=='TEXCOORD8'else'vec4(gl_FragCoord.x,SceneSize.y-gl_FragCoord.y,gl_FragCoord.zw);'if screen_dye else'gl_FragCoord;'))
    return f'#if !defined(D2_CURRENT_VARIANT) || D2_CURRENT_VARIANT == {variant}\n// Original pixel program variant {variant}\nif(variant=={variant}){{\n'+ '\n'.join(pre)+body+'\n}\n#endif\n',sample_pairs

def generate():
    programs=read(_project_path(ROOT/'build/renegades-full-motion-20261018/material_programs.json'))
    catalog={};blocks=[]
    for pixel,paths in programs.items():
        path=_project_path(Path(paths[0]));source=path.with_suffix('.hlsl').read_text();tag=path.stem.split('_')[0]
        # Lit environment/dye/particle programs have separate scene contracts.
        if any(s in source for s in ('TextureCube','cb3[','TEXCOORD5','t23.','.Load(')):continue
        variant=60+len(catalog)
        try:block,pairs=convert(source,variant)
        except ValueError as e:print('SKIP',tag,e);continue
        catalog[pixel]=dict(variant=variant,samples=pairs,vertex_sha256=sha((path.parent/(tag+'_Vertex.bin')).read_bytes()),source=str(path),source_hlsl_sha256=sha(source.encode()))
        blocks.append(block)
    # Append the one owned screen/dye program without renumbering existing IDs.
    path=_project_path(Path(programs[SCREEN_DYE_PIXEL][0]));source=path.with_suffix('.hlsl').read_text();tag=path.stem.split('_')[0]
    variant=86;block,pairs=convert(source,variant,screen_dye=True)
    catalog[SCREEN_DYE_PIXEL]=dict(variant=variant,samples=pairs,vertex_sha256=sha((path.parent/(tag+'_Vertex.bin')).read_bytes()),source=str(path),source_hlsl_sha256=sha(source.encode()),static_screen_dye=True)
    blocks.append(block)
    write(CATALOG,catalog)
    dest=_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/include/destiny2_current_forward.glsl')
    dest.write_text('// Generated by current_forward_codegen.py from cataloged original PS.\n'+''.join(blocks))
    print('GENERATED',len(catalog))
def append_sources(paths):
    """Extend exact-program dispatch without renumbering installed variants."""
    catalog=read(CATALOG)
    dest=ROOT/'src/main/resources/assets/minecraft/shaders/include/destiny2_current_forward.glsl'
    blocks=[]
    for value in paths:
        path=Path(value).resolve();source=path.with_suffix('.hlsl').read_text()
        pixel=sha(path.read_bytes());tag=path.stem.split('_')[0]
        vertex=sha((path.parent/(tag+'_Vertex.bin')).read_bytes())
        if pixel in catalog:
            if catalog[pixel]['vertex_sha256']!=vertex:raise ValueError('Existing program vertex mismatch')
            continue
        core=(ROOT/'src/main/resources/assets/minecraft/shaders/include/destiny2_lens_core.glsl').read_text()
        occupied={int(v) for v in re.findall(r'variant\s*==\s*(\d+)',core)}
        variant=max(s['variant'] for s in catalog.values())+1
        while variant in occupied:variant+=1
        block,pairs=convert(source,variant)
        catalog[pixel]=dict(variant=variant,samples=pairs,vertex_sha256=vertex,
            source=str(path),source_hlsl_sha256=sha(source.encode()))
        blocks.append(block)
    # Finish every conversion before publishing either file.
    if blocks:
        dest.write_text(dest.read_text()+''.join(blocks))
        write(CATALOG,catalog)
    print('APPENDED',len(blocks))

if __name__=='__main__':
    import argparse
    parser=argparse.ArgumentParser();parser.add_argument('--append',nargs='+')
    args=parser.parse_args()
    if args.append:append_sources(args.append)
    else:generate()
