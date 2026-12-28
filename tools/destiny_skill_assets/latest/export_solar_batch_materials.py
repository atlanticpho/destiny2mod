"""Batch mechanical translation of the frozen Solar Hammer/Maul native shaders.

Preserves full register arithmetic, all output targets, original sampler pairings
and original mip bytes. No production admission, guessed host defaults, generated
mips or replacement visual. The optional single GL compile batch is syntax/link
validation only, never D3D equivalence or MC acceptance.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse
import hashlib
import json
import os
import re
import shutil
import sys
import traceback

ROOT = _project_path(Path(__file__)).resolve().parents[3]
EV = _project_path(ROOT / 'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
SOURCE = EV / 'solar_source_layers_run1'
MATERIALS = SOURCE / 'extraction_batch_run1/raster_materials/materials'
HELPERS = '''float sourceSat(float v){return clamp(v,0.0,1.0);}
vec2 sourceSat(vec2 v){return clamp(v,0.0,1.0);}
vec3 sourceSat(vec3 v){return clamp(v,0.0,1.0);}
vec4 sourceSat(vec4 v){return clamp(v,0.0,1.0);}
float sourceCmp(bool v){return v?-1.0:0.0;}
vec2 sourceCmp(bvec2 v){return mix(vec2(0.0),vec2(-1.0),v);}
vec3 sourceCmp(bvec3 v){return mix(vec3(0.0),vec3(-1.0),v);}
vec4 sourceCmp(bvec4 v){return mix(vec4(0.0),vec4(-1.0),v);}
'''


def wp(path):
    p = str(_project_path(Path(path)).resolve())
    return '\\\\?\\' + p if os.name == 'nt' and not p.startswith('\\\\?\\') else p


def data(path):
    with open(wp(path), 'rb') as f:
        return f.read()


def ref(path):
    b = data(path)
    return dict(path=str(_project_path(Path(path)).resolve()), bytes=len(b), sha256=hashlib.sha256(b).hexdigest())


def read(path):
    return json.loads(data(path).decode('utf-8-sig'))


def save(path, value):
    path = _project_path(Path(path))
    path.parent.mkdir(parents=True, exist_ok=True)
    with open(wp(path), 'w', encoding='utf8', newline='\n') as f:
        f.write(json.dumps(value, ensure_ascii=False, indent=2, allow_nan=False) + '\n')


def text(path, value):
    path = _project_path(Path(path))
    path.parent.mkdir(parents=True, exist_ok=True)
    with open(wp(path), 'w', encoding='utf8', newline='\n') as f:
        f.write(value)


def copy(source, target):
    target.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy2(wp(source), wp(target))
    assert ref(source)['sha256'] == ref(target)['sha256']


def split_args(value):
    level = 0
    result = []
    start = 0
    for i, c in enumerate(value):
        if c in '([':
            level += 1
        elif c in ')]':
            level -= 1
        elif c == ',' and level == 0:
            result.append(value[start:i].strip())
            start = i + 1
    result.append(value[start:].strip())
    return result


def replace_calls(value, pattern, transform):
    while True:
        m = re.search(pattern + r'\(', value)
        if not m:
            return value
        start = m.end()
        depth = 1
        end = start
        while depth:
            c = value[end]
            depth += (c == '(') - (c == ')')
            end += 1
        value = value[:m.start()] + transform(m, split_args(value[start:end-1])) + value[end:]


def gltype(typ):
    return {'float': 'float', 'float2': 'vec2', 'float3': 'vec3', 'float4': 'vec4',
            'uint': 'uint', 'uint4': 'uvec4', 'int': 'int', 'int4': 'ivec4'}[typ]


def parse_signature(hlsl):
    m = re.search(r'void main\((.*?)\)\s*\{', hlsl, re.S)
    rows = []
    for part in split_args(m.group(1)):
        v = re.fullmatch(r'(out\s+)?(float[234]?|uint)\s+(\w+)\s*:\s*(\w+)', part)
        if not v:
            raise ValueError('Unknown shader signature: ' + part)
        rows.append(dict(output=bool(v[1]), type=gltype(v[2]), name=v[3], semantic=v[4]))
    return rows, hlsl[m.end():hlsl.rfind('}')]


def translate(hlsl, stage):
    sig, body = parse_signature(hlsl)
    body = re.sub(r'//[^\n]*', '', body)
    body = body.replace('1.#INF','uintBitsToFloat(0x7f800000u)')
    prefix = 'V' if stage == 'Vertex' else 'P'
    uniforms = []
    cbuffers = []
    for n, size in re.findall(r'float4\s+(cb\d+)\[(\d+)\]', hlsl[:hlsl.index('void main')]):
        uniforms.append(f'uniform vec4 {prefix}_{n}[{size}];')
        cbuffers.append(dict(source=n, uniform=prefix+'_'+n, rows=int(size)))
        body = re.sub(r'\b' + n + r'\b', prefix+'_'+n, body)
    types = {n: d for d, n in re.findall(r'(Texture2D|Texture3D|Buffer)<float4>\s+(t\d+)\s*:', hlsl)}
    sample_pairs = []
    def sample(m, args):
        texture, method = m[1], m[2]
        sampler = args[0]
        name = prefix + '_' + texture + '_' + sampler
        declaration = 'uniform ' + {'Texture2D':'sampler2D','Texture3D':'sampler3D'}[types[texture]] + ' ' + name + ';'
        if declaration not in uniforms:
            uniforms.append(declaration)
            sample_pairs.append(dict(source_texture=texture, source_sampler=sampler, uniform=name, dimension=types[texture]))
        return ('texture(' + name + ',' + args[1] + ')' if method == 'Sample' else
                'textureLod(' + name + ',' + args[1] + ',float(' + args[2] + '))')
    body = replace_calls(body, r'(t\d+)\.(SampleLevel|Sample)', sample)
    loads = []
    def load(m, args):
        texture = m[1]
        name = prefix + '_' + texture + '_load'
        arg = args[0]
        if types.get(texture) == 'Buffer' or re.fullmatch(r'r\d+\.[xyzw]', arg):
            declaration = 'uniform samplerBuffer ' + name + ';'
            result = 'texelFetch(' + name + ',int(' + arg + '))'
            kind = 'source linear element buffer; native decompiler may spell Texture2D'
        else:
            declaration = 'uniform sampler2D ' + name + ';'
            result = 'texelFetch(' + name + ',ivec2((' + arg + ').xy),int((' + arg + ').z))'
            kind = 'integer texel x/y and native mip z'
        if declaration not in uniforms:
            uniforms.append(declaration)
            loads.append(dict(source_texture=texture, uniform=name, input=arg, interpretation=kind))
        return result
    body = replace_calls(body, r'(t\d+)\.Load', load)
    body = re.sub(r'\bfloat([234])\b', r'vec\1', body)
    body = re.sub(r'\buint([234])\b', r'uvec\1', body)
    body = re.sub(r'\bint([234])\b', r'ivec\1', body)
    body = re.sub(r'\((ivec[234]|uvec[234])\)(-?\w+(?:\.[xyzw]+)?)', r'\1(\2)', body)
    body = re.sub(r'\((int|uint)\)(-?\w+(?:\.[xyzw]+)?)', r'\1(\2)', body)
    # Native scalar SV IDs are declared uint but the decompiler spells .x.
    for row in sig:
        if row['type'] in ['uint','float']:
            def scalar_swizzle(match):
                n=len(match[1])
                return row['name'] if n==1 else 'vec'+str(n)+'('+row['name']+')'
            body = re.sub(r'\b' + row['name'] + r'\.([xyzw]+)',scalar_swizzle,body)
    body = re.sub(r'\bfrac\(', 'fract(', body)
    body = re.sub(r'\bround\(', 'roundEven(', body)
    body = re.sub(r'\brsqrt\(', 'inversesqrt(', body)
    body = re.sub(r'\bsaturate\(', 'sourceSat(', body)
    body = replace_calls(body, r'sincos', lambda m,a: '{ float sourceAngle=' + a[0] + '; ' + a[1] + '=sin(sourceAngle); ' + a[2] + '=cos(sourceAngle); }')
    def compare(m, args):
        value = args[0]
        match = re.fullmatch(r'(.+?)\s*(<|>=|>|<=|==|!=)\s*(.+)', value)
        if not match:
            raise ValueError('Unknown compare expression: ' + value)
        a, op, b = match.groups()
        vector = bool(re.search(r'\.[xyzw]{2,}|\bvec[234]\(', a+b))
        relation = {'<':'lessThan','>':'greaterThan','<=':'lessThanEqual','>=':'greaterThanEqual','==':'equal','!=':'notEqual'}[op]
        return 'sourceCmp(' + (relation+'('+a+','+b+')' if vector else a+op+b) + ')'
    body = replace_calls(body, r'cmp', compare)
    lines = []
    for line in body.splitlines():
        match = re.match(r'(\s*\w+(?:\.[xyzw]+)?\s*=\s*)([\w.]+)\s*\?\s*(.*?)\s*:\s*(.*?);', line)
        if match:
            lead, condition, yes, no = match.groups()
            if '.' in condition and len(condition.split('.')[-1]) > 1:
                size = len(condition.split('.')[-1])
                line = lead+'mix('+no+','+yes+',notEqual('+condition+',vec'+str(size)+'(0.0)));'
            else:
                line = lead+'('+condition+' != 0.0) ? '+yes+' : '+no+';'
        # GLSL index operands are integral. Native decompiler stores them in rN.
        line = re.sub(r'\[(r\d+\.[xyzw])(?:\+0)?\]', r'[int(\1)]', line)
        # Int-to-float assignment keeps original numeric casts, unlike bitcasts.
        if (' << ' in line or ' | ' in line) and '=' in line:
            lead, expr = line.split('=', 1)
            expr = re.sub(r'<<\s*(\d+)', r'<< \1u', expr.strip().rstrip(';'))
            shape=re.search(r'\.([xyzw]+)\s*$',lead)
            cast='vec'+str(len(shape[1])) if shape and len(shape[1])>1 else 'float'
            line = lead + '= '+cast+'(' + expr + ');'
        # Bare scalar numeric arguments in builtins must have float type.
        line = re.sub(r'\b(min|max)\((\d+),', r'\1(\2.0,', line)
        lines.append(line)
    body = '\n'.join(lines)
    if any(token in body for token in ['.Sample(', '.SampleLevel(', '.Load(', 'sincos(', 'cmp(', '(int)', '(uint)']):
        raise ValueError('Untranslated shader token remains')
    args = ','.join(('out ' if r['output'] else '')+r['type']+' '+r['name'] for r in sig)
    func = 'd2Native' + stage
    output = '\n'.join(uniforms)+'\n'+HELPERS+'\nvoid '+func+'('+args+'){\n'+body+'\n}\n'
    return output, dict(signature=sig, cbuffers=cbuffers, texture_sampler_pairs=sample_pairs, texture_loads=loads, function=func)


def make_stage(code, abi, stage):
    declarations = []
    call = []
    assign = []
    for r in abi['signature']:
        name, typ, semantic = r['name'], r['type'], r['semantic']
        if r['output']:
            if stage == 'Vertex' and semantic.startswith('SV_POSITION'):
                declarations.append(typ+' '+name+';')
                assign.append('gl_Position='+name+';')
            elif stage == 'Pixel' and semantic == 'SV_Depth':
                declarations.append(typ+' '+name+';')
                assign.append('gl_FragDepth='+name+';')
            else:
                qualifier = 'out '
                if stage == 'Pixel':
                    qualifier = 'layout(location='+re.search(r'\d+$',semantic)[0]+') out '
                declarations.append(qualifier+typ+' Native_'+semantic+';')
                declarations.append(typ+' '+name+';')
                assign.append('Native_'+semantic+'='+name+';')
            call.append(name)
        elif semantic.startswith('SV_VERTEXID'):
            call.append('uint(gl_VertexID)')
        elif semantic.startswith('SV_InstanceID'):
            call.append('uint(gl_InstanceID)')
        elif semantic.startswith('SV_isFrontFace'):
            call.append('(gl_FrontFacing?1u:0u)')
        elif semantic.startswith('SV_POSITION'):
            call.append('gl_FragCoord')
        else:
            identifier=('Attribute_' if stage=='Vertex' else 'Native_')+semantic
            declarations.append('in '+typ+' '+identifier+';')
            call.append(identifier)
    return '#version 330\n'+code+'\n'+'\n'.join(declarations)+'\nvoid main(){'+abi['function']+'('+','.join(call)+');'+'\n'.join(assign)+'}\n'


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out', type=Path, default=EV/'solar_batch_materials_run1')
    ap.add_argument('--short-source', type=Path, default=_project_path(Path('E:/A2/solar_native_mips_20261013_run1')))
    ap.add_argument('--source-stage', type=Path, default=SOURCE)
    ap.add_argument('--original-materials',type=Path,help='Original pinned materials directory; defaults to the frozen short extraction for a new dataset')
    ap.add_argument('--direct-inputs',type=Path,help='Optional raw program extraction directory, containing raw/TAG.bin')
    ap.add_argument('--prior-compiled-stage',type=Path,help='Reuse only byte-identical successful stage compilations; changed shaders are compiled normally')
    ap.add_argument('--gpu-compile', action='store_true')
    args = ap.parse_args()
    out = args.out.resolve()
    if out.exists():
        raise ValueError('Existing stage evidence must not be overwritten')
    out.mkdir(parents=True)
    source=args.source_stage.resolve()
    owner_path=source/('owned_inventory.json' if (source/'owned_inventory.json').exists() else 'item_owned_inventory.json')
    originals=args.original_materials or (MATERIALS if source==SOURCE.resolve() else args.short_source/'materials')
    freeze = read(args.short_source/'source_freeze_materials.json')
    owners = read(owner_path)
    if not freeze['before_after_frozen'] or freeze['source_version'] != owners['source_version']:
        raise ValueError('Short-path extraction does not match current frozen game')
    direct=read(source/'direct_particle_inputs.json')
    raster_tags=set(direct['raster_materials'])
    mats = [m for m in read(originals/'materials.json') if m['material'] in raster_tags]
    current_mats = {m['material']:m for m in read(args.short_source/'materials/materials.json')}
    particles = direct['particles']
    inspection = read(source/'input_inspection.json') if (source/'input_inspection.json').exists() else dict(programs=[])
    copy(__file__,out/'tools'/_project_path(Path(__file__)).name)
    for n in [owner_path.name,'direct_particle_inputs.json','input_inspection.json','conversion_candidates.json','material_tags.txt']:
        if (source/n).exists():copy(source/n,out/'source'/n)
    for n in ['source_freeze_materials.json','materials/materials.json']:
        copy(args.short_source/n,out/'source/short_extraction'/n)
    cache = {}
    rows = []
    errors = []
    actual_compile_count=0
    reused_compile_count=0
    ctx = None
    if args.gpu_compile:
        sys.path.insert(0,str(_project_path(ROOT/'build/native-screen-python')))
        import moderngl
        ctx = moderngl.create_standalone_context(require=330)
    for mat in mats:
        tag = mat['material']
        folder = out/'materials'/tag
        folder.mkdir(parents=True)
        row = dict(material=tag, particle_ids=[p['particle'] for p in particles if p['raster_material']==tag],
                   full_native_effect=False, production_admitted=False, runtime_abi_bound=False,
                   original_render_states=mat['render_states'], original_externs=mat['externs'], stages={}, blockers=[])
        current = current_mats[tag]
        for stage, st in mat['stages'].items():
            cs = current['stages'][stage]
            if stage not in ['Vertex','Pixel']:
                row['blockers'].append('Non-raster '+stage+' retained in source material metadata; not translated by this tool')
                continue
            original_bin = originals/(tag+'_'+stage+'.bin')
            new_bin = args.short_source/'materials'/(tag+'_'+stage+'.bin')
            if ref(original_bin)['sha256'] != ref(new_bin)['sha256']:
                raise ValueError('Current source DXBC differs '+tag+' '+stage)
            for ext in ['.hlsl','.bin']:
                copy(originals/(tag+'_'+stage+ext),folder/'source'/(stage+ext))
            sr = dict(original_hlsl=ref(originals/(tag+'_'+stage+'.hlsl')), original_dxbc=ref(original_bin),
                      shader_id=st['shader'], original_material_stage=st, texture_inputs=[], source_register_math_preserved=True,
                      numeric_equivalence_verified=False, gpu_compile=False)
            for tx in cs.get('textures',[]):
                native = tx.get('native_mips')
                if not native or tx.get('native_mips_error'):
                    row['blockers'].append('Missing original mip chain '+tx['tag'])
                    continue
                levels = []
                for level in native['levels']:
                    level_source = _project_path(Path(level['file']))
                    relative = _project_path(Path('textures'))/(tx['tag']+'_'+native['source_sha256'][:12]+'_m'+str(level['mip'])+'.png')
                    target = out/relative
                    if tx['tag'] not in cache:
                        copy(level_source,target)
                    levels.append(dict(file=relative.as_posix(), mip=level['mip'],width=level['width'],height=level['height'],
                                       sha256=ref(target)['sha256'], source=ref(level_source)))
                cache[tx['tag']]=dict(tag=tx['tag'],native_mip_count=native['native_mip_count'],
                                     native_full_byte_sha256=native['source_sha256'],mips=levels,srgb=tx['srgb'],dimension=tx['dimension'])
                sr['texture_inputs'].append(dict(slot=tx['slot'],**cache[tx['tag']]))
            try:
                code, abi = translate(data(originals/(tag+'_'+stage+'.hlsl')).decode('utf8'),stage)
                text(folder/(stage+'.glsl'),code)
                shader = make_stage(code,abi,stage)
                shader_path = folder/('stage.vert' if stage=='Vertex' else 'stage.frag')
                text(shader_path,shader)
                sr.update(translated_function=ref(folder/(stage+'.glsl')),stage_wrapper=ref(shader_path),abi=abi,translated=True)
                old=args.prior_compiled_stage/'materials'/tag if args.prior_compiled_stage else None
                prior=read(old/'material.json')['stages'].get(stage,{}) if old and (old/'material.json').exists() else {}
                old_shader=old/('stage.vert' if stage=='Vertex' else 'stage.frag') if old else None
                if prior.get('gpu_compile') and old_shader and old_shader.exists() and ref(old_shader)['sha256']==ref(shader_path)['sha256']:
                    sr['gpu_compile']=True
                    sr['compile_reused_from']=ref(old/'material.json')
                    reused_compile_count+=1
                elif ctx is not None:
                    program=ctx.program(**{'vertex_shader' if stage=='Vertex' else 'fragment_shader':shader})
                    program.release()
                    sr['gpu_compile']=True
                    actual_compile_count+=1
            except Exception as exc:
                sr.update(translated=False,error=str(exc),traceback=traceback.format_exc())
                errors.append(dict(material=tag,stage=stage,error=str(exc)))
            row['stages'][stage]=sr
        ps = data(originals/(tag+'_Pixel.hlsl')).decode('utf8') if (originals/(tag+'_Pixel.hlsl')).exists() else ''
        targets=re.findall(r'out float4 (\w+) : SV_TARGET(\d+)',ps)
        row['native_outputs']=dict(targets=[int(i) for n,i in targets],
             zero_alpha_registers=[n for n,i in targets if re.search(r'\b'+n+r'\.w = 0;',ps)],
             compositor_role_confirmed=tag=='80C3420B',
             warning='Preserve every target. RGB-looking or signed scalar output is not proof of flame/color role.')
        if any(int(i)>0 for n,i in targets):
            row['blockers'].append('Native multi-target compositor attachment roles unbound; no single RGB substitute admitted')
        source_slots={t['slot'] for t in mat['stages'].get('Pixel',{}).get('textures',[])}
        used_slots={int(m[1:]) for m in re.findall(r'\b(t\d+)\.(?:Sample|SampleLevel|Load)\(',ps)}
        row['external_pixel_texture_slots']=sorted(used_slots-source_slots)
        if row['external_pixel_texture_slots']:
            row['blockers'].append('Explicit live scene texture slots required: '+','.join(map(str,row['external_pixel_texture_slots'])))
        invalid=[(s,samp['index'],samp.get('tag')) for s,st in mat['stages'].items() for samp in st.get('samplers',[]) if samp.get('filter') not in [0,1,4,5,16,17,20,21,85]]
        row['invalid_unreferenced_sampler_metadata']=invalid
        row['blockers']+=['Original emitted GPU attrs / CPU-bank-to-attr mapping and host transforms must be supplied explicitly',
                          'Original live sequencer phase, particle birth count, rate and cancellation remain unbound']
        save(folder/'material.json',row)
        rows.append(row)
    program_rows=[]
    for p in inspection['programs']:
        tag=p['tag']
        rawdir=(args.direct_inputs/'raw') if args.direct_inputs else source/'extraction_batch_run1/direct_inputs/raw'
        copy(rawdir/(tag+'.bin'),out/'programs'/tag/'source.bin')
        record=dict(p,converted_runtime=False,bank_to_gpu_attribute_mapping_verified=False)
        if p['decoded']:
            copy(source/'decoded_programs'/(tag+'.json'),out/'programs'/tag/'decoded.json')
        program_rows.append(record)
    save(out/'programs/index.json',program_rows)
    save(out/'texture_index.json',dict(source_freeze=ref(args.short_source/'source_freeze_materials.json'),
         textures=list(cache.values()),original_mips=sum(len(c['mips']) for c in cache.values()),generated_mips=0))
    receipt=dict(schema=1,source_version=owners['source_version'],source_inventory=ref(owner_path),
         short_path_original_extraction=ref(args.short_source/'source_freeze_materials.json'), tool=ref(__file__),
         materials=len(mats),particles=len(particles),programs=len(direct['programs']),decoded_programs=sum(p['decoded'] for p in program_rows),
         cpu_program_metadata_included=bool(program_rows),missing_raster_materials=sorted(raster_tags-set(m['material'] for m in mats)),
         translated_stages=sum(s.get('translated',False) for r in rows for s in r['stages'].values()),
         compiled_stages=sum(s['gpu_compile'] for r in rows for s in r['stages'].values()),
         actual_compile_count=actual_compile_count,reused_byte_identical_compile_count=reused_compile_count,
         original_unique_textures=len(cache),original_mips=sum(len(c['mips']) for c in cache.values()),generated_mips=0,
         failures=errors,gpu_renderer=ctx.info['GL_RENDERER'] if ctx else None,
         validation_scope='One mechanical GLSL syntax compile batch only. No D3D math equivalence, runtime ABI, GPU live inputs, compositor or visual acceptance.',
         production_modified=False,mc_run=False,complete_solar_element=False)
    save(out/'batch_receipt.json',receipt)
    save(out/'index.json',dict(materials=[dict(material=r['material'],particle_ids=r['particle_ids'],profile='materials/'+r['material']+'/material.json',
        stages={k:dict(translated=s.get('translated',False),compiled=s['gpu_compile']) for k,s in r['stages'].items()},blockers=r['blockers']) for r in rows],receipt=ref(out/'batch_receipt.json')))
    text(out/'README.md', '''# Frozen Solar shader conversion batch

Run from the repository root with Python 3.12:
`python -X utf8 -B tools/destiny_skill_assets/latest/export_solar_batch_materials.py --out <new path> --short-source E:/A2/solar_native_mips_20261013_run1 --gpu-compile`

The short extraction was obtained once with `extract_locked_skill_effects.ps1 -Action materials -TagList solar_source_layers_run1/material_tags.txt -OutputDirectory E:/A2/solar_native_mips_20261013_run1`, checking the same game/Tiger/package source lock before and after. Each source DXBC is compared byte-for-byte with the original long-path extraction. Complete original mips are copied; none is generated. Source extraction metadata and actual PNG SHA are separately retained.

VS and PS are full native register-operation translations. Each include exposes explicit native cbuffers and unique texture/sampler pair uniforms. The GLSL stage wrappers expose the original semantic inputs; they do not provide white-light, zero-depth, identity-transform or guessed attribute defaults. cbuffers/static values/TFX bytecode and original blend states are retained in each material profile. Source units, handedness, winding, exposure, native alpha and all MRT outputs remain explicit.

Distortion and multi-target outputs remain data, not recolored fire. Stages may compile while native runtime providers/compositor attachments are still missing. Invalid unused sampler metadata is retained as an exporter limitation and never turned into a fake sampler. The existing 80C3420B runtime is not overwritten or retested. Program JSON is decoded source bytecode, not a GPU particle stream; CPU banks are not claimed to be raster attributes. All 26 configured owner records remain frozen in source/owned_inventory.json. No production code/resources, models, BB files or MC instance is modified.
''')
    manifest=[]
    for folder,dirs,files in os.walk(wp(out)):
        for name in files:
            file=_project_path(Path(folder))/name
            digest=ref(file)
            relative=os.path.relpath(str(file),wp(out)).replace('\\','/')
            manifest.append(dict(file=relative,bytes=digest['bytes'],sha256=digest['sha256']))
    save(out/'manifest.json',dict(schema=1,files=sorted(manifest,key=lambda r:r['file']),production_modified=False))
    print(json.dumps({k:v for k,v in receipt.items() if k not in ['failures','tool','source_inventory','short_path_original_extraction']},ensure_ascii=False))
    if ctx:
        ctx.release()


if __name__=='__main__':
    main()
