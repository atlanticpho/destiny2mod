"""Stage the verified affine material contract without running a legacy exporter.

Only the current chart placement contract and latest owned source plates are
read. Production writes are deliberately a separate explicit installation step.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, copy, hashlib, json, re, shutil
from pathlib import Path

ROOT=_project_path(Path(__file__)).resolve().parents[2]
SHADER=_project_path(Path('assets/minecraft/shaders/include/destiny2_native_dye.glsl'))
GEAR=_project_path(Path('assets/minecraft/shaders/core/d2_gear_surface.json'))
SLUG='weapon_3354242550'
WEAPON=_project_path(Path('assets/destiny2_gunpack/textures/gun/uv'))
SOURCE=_project_path(Path('E:/A1/weapons/workbench/3354242550/runs/latest_20261007_3354242550/source'))

def read(path):return json.loads(_project_path(Path(path)).read_text(encoding='utf-8-sig'))
def digest(path):return hashlib.sha256(_project_path(Path(path)).read_bytes()).hexdigest() if _project_path(Path(path)).exists() else None

def stage_material(output):
    from PIL import Image
    import numpy as np
    from source_dye_materials import plate_chart,vertex_slot,normal_decode,base_metallic_scale_bias,material_indices
    from source_dye_pixels import bake_factory
    from source_dye_recipes import PROGRAMS
    from shared_textures import import_texture
    # This is a placement contract for the installed geometry, not an old visual
    # oracle. All material samples and fields below come from latest source.
    plan_path=SOURCE.parent/'converted/material_plan.json';plan=read(plan_path)
    report=read(_project_path(ROOT/'build/recluse-dye-current-20261009/numeric/adapter-report.json'))
    assert report['status']=='passed';source_digest=report['current_source_sha256']
    material=next(r for r in read(SOURCE/'materials/materials.json') if r['material']=='80CF83A7')
    pixel=SOURCE/'materials/80CF83A7_Pixel.bin';assert digest(pixel)==source_digest
    hlsl=(SOURCE/'materials/80CF83A7_Pixel.hlsl').read_text(encoding='utf-8-sig')
    stage=material['stages']['Pixel'];cb=stage['cbuffer'];recipe=PROGRAMS[source_digest]
    source_dyes=read(SOURCE/'dyes.json');manifest=read(_project_path(ROOT/'src/main/resources'/WEAPON/(SLUG+'.dye.json')))
    assert manifest['source_inventory_hash']==3354242550 and (manifest['width'],manifest['height'])==(plan['width'],plan['height'])
    for original in source_dyes:
        installed=next(d for d in manifest['default_dyes'] if d['channel']==original['channel'])
        assert installed['fields']==original['fields'] and installed['locked']==original['locked']==False
    neutral={key:Image.new('RGBA',(plan['width'],plan['height']),(0,0,0,0)) for key in ('albedo','gstack','normal')}
    slots=Image.new('RGBA',(plan['width'],plan['height']),(0,0,0,255));charts=[];source_files=[pixel,SOURCE/'materials/materials.json',SOURCE/'dyes.json',plan_path]
    for record in plan['charts']:
        part=record['part']
        if part['material']!='80CF83A7':continue
        assert part['render_stage']=='GenerateGbuffer'
        x,y,cw,ch=record['rect'];sx,sy,sw,sh=record['crop'];pw,ph=record['plate_size']
        for channel,image in neutral.items():
            source=SOURCE/'textures'/f"{record['entity']}_{channel}.png";source_files.append(source)
            image.paste(plate_chart(Image.open(source).convert('RGBA'),record),(x,y))
        ids={int(v):i for i,v in enumerate(part['vertex_indices'])};triangles=[]
        assert part.get('uv1_provenance',{}).get('convention')=='native_d3d'
        for tri in part['triangles']:
            v=[ids[int(j)] for j in tri];dye_slots=[vertex_slot(part['colour_slots'][j]) for j in v]
            assert len(set(dye_slots))==1
            atlas=[coord for j in v for coord in (x+(part['uv'][j][0]*pw-sx)*cw/sw,y+(sy+sh-part['uv'][j][1]*ph)*ch/sh)]
            detail=[coord for j in v for coord in part['uv1'][j]]
            triangles.append([round(t,7) for t in atlas+detail]+[dye_slots[0]])
        index=re.search(r'cb0\[(\d+)\]\.x \+ 128\.5',hlsl);assert index and int(index.group(1))==3
        charts.append(dict(material='80CF83A7',source_program=source_digest,rect=record['rect'],recipe=recipe,
            base_iridescence=cb[3][0],normal_decode=normal_decode(hlsl,cb),
            base_metallic_scale_bias=base_metallic_scale_bias(stage,hlsl,recipe),
            emission=dict(kind='dye',dynamic=False,gain=cb[15][0],mask_power=1,color=cb[15][:3]),triangles=triangles))
    assert len(charts)==5 and sum(len(c['triangles']) for c in charts)==15172
    temp=output.parent/'inputs';temp.mkdir(parents=True,exist_ok=True)
    def shared(image,name):
        path=temp/(name+'.png');image.save(path,optimize=True)
        return import_texture(path,output)['texture'].replace(':',':textures/')+'.png'
    manifest['inputs']={name:shared(image,name) for name,image in {**neutral,'slots':slots}.items()}
    manifest['default_dyes']=copy.deepcopy(source_dyes)
    for row in manifest['default_dyes']:
        paths=[]
        for name in row['textures']:
            path=SOURCE/'textures'/(name+'.png');source_files.append(path)
            paths.append(import_texture(path,output)['texture'].replace(':',':textures/')+'.png')
        row['textures']=paths
    manifest['charts']=charts;manifest['unsupported']=[r for r in manifest['unsupported'] if r['program']!=source_digest]
    manifest['complete']=not manifest['unsupported'];manifest['detail_uv_convention']='native_d3d'
    manifest['source_material_proof']=dict(schema=1,source=str(SOURCE),pixel_shader='80CEC1C2',pixel_sha256=source_digest,
        original_fields={'base_metallic':'cb0[2].xy','base_iridescence':'cb0[3].x','emission_gain':'cb0[15].x','normal_decode':'cb0[16].xy'},
        numeric_cases=report['cases'],numeric_max_error=max(report['max_error'].values()),
        source_files={str(p):digest(p) for p in sorted(set(source_files))})
    manifest.pop('source_hash',None);manifest['source_hash']=hashlib.sha256(json.dumps(manifest,sort_keys=True).encode()).hexdigest()
    dest=output/WEAPON;dest.mkdir(parents=True,exist_ok=True)
    # Unsupported independent charts are preserved; only latest proven body
    # samples are rebuilt. They are never evaluated against the retained image.
    for suffix in ('','_n','_s','_emission','_i','_r','_m'):
        shutil.copy2(_project_path(ROOT/'src/main/resources'/WEAPON/(SLUG+suffix+'.png')),dest/(SLUG+suffix+'.png'))
    material_map=np.asarray(material_indices(manifest,neutral['gstack'],slots));preserved=np.array(Image.open(dest/(SLUG+'_i.png')).convert('RGBA'))
    covered=material_map[...,3]>0;preserved[covered]=material_map[covered]
    bake=bake_factory(manifest,dest,SLUG,output,Image.fromarray(preserved))
    (dest/(SLUG+'.dye.json')).write_text(json.dumps(manifest,ensure_ascii=False,separators=(',',':'))+'\n',encoding='utf-8')
    return dict(charts=len(charts),triangles=sum(len(c['triangles']) for c in charts),slots=sorted({int(t[12]) for c in charts for t in c['triangles']}),
                source_hash=manifest['source_hash'],factory=bake)

def shader_with_affine(source):
    if 'vec4 recipe3,' in source:return source
    changes={
        'uniform vec4 DyeRecipes[96];':'uniform vec4 DyeRecipes[128];',
        'vec4 recipe0,vec4 recipe1,vec4 recipe2,out vec3 base':'vec4 recipe0,vec4 recipe1,vec4 recipe2,vec4 recipe3,out vec3 base',
        'dyeSat(gs.a*7.96875)':'dyeSat(gs.a*recipe3.x+recipe3.y)',
        '))-1)*3;':'))-1)*4;',
        'DyeRecipes[recipe],DyeRecipes[recipe+1],DyeRecipes[recipe+2],base':'DyeRecipes[recipe],DyeRecipes[recipe+1],DyeRecipes[recipe+2],DyeRecipes[recipe+3],base',
    }
    for old,new in changes.items():
        expected=2 if old=='dyeSat(gs.a*7.96875)' else 1
        if source.count(old)!=expected:raise ValueError('Unexpected current shader contract: '+old)
        source=source.replace(old,new)
    marker='void nativeDynamicDye('
    compatibility='''// Existing producers keep the historical source-program default.
void nativeDyeProducer(vec4 albedo,vec4 gs,vec4 sourceNormal,vec4 detail,vec4 dn,int channel,int part,
                       vec4 recipe0,vec4 recipe1,vec4 recipe2,out vec3 base,out vec3 tangentNormal,
                       out float rough,out float metal,out float ao,out float code,out float emissionCode){
    nativeDyeProducer(albedo,gs,sourceNormal,detail,dn,channel,part,recipe0,recipe1,recipe2,vec4(7.96875,0,0,0),
                      base,tangentNormal,rough,metal,ao,code,emissionCode);
}
'''
    return source.replace(marker,compatibility+marker)

def gear_with_affine(data):
    data=copy.deepcopy(data);names={r['name'] for r in data['uniforms']}
    assert all(f'DyeRecipes[{i}]' in names for i in range(96))
    for i in range(96,128):
        if f'DyeRecipes[{i}]' not in names:data['uniforms'].append(dict(name=f'DyeRecipes[{i}]',type='float',count=4,values=[0.,0.,0.,0.]))
    return data

def stage(output):
    base=_project_path(ROOT/'src/main/resources');output=_project_path(Path(output))
    target=output/SHADER;target.parent.mkdir(parents=True,exist_ok=True)
    target.write_text(shader_with_affine((base/SHADER).read_text(encoding='utf-8')),encoding='utf-8')
    target=output/GEAR;target.parent.mkdir(parents=True,exist_ok=True)
    target.write_text(json.dumps(gear_with_affine(json.loads((base/GEAR).read_text(encoding='utf-8'))),indent=2)+'\n',encoding='utf-8')
    return {str(path.relative_to(output)):hashlib.sha256(path.read_bytes()).hexdigest() for path in (output/SHADER,output/GEAR)}

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('--output',type=Path,required=True);p.add_argument('--material',action='store_true');p.add_argument('--install',action='store_true');a=p.parse_args()
    if a.install:
        receipt=read(a.output.parent/'resource-stage.json');installed=[]
        for relative,info in receipt['files'].items():
            source=a.output/relative;target=_project_path(ROOT/'src/main/resources'/relative)
            assert digest(source)==info['after']
            assert digest(target) in (info['before'],info['after']), 'Concurrent resource modification: '+relative
        for relative,info in receipt['files'].items():
            source=a.output/relative;target=_project_path(ROOT/'src/main/resources'/relative);target.parent.mkdir(parents=True,exist_ok=True)
            if digest(target)!=info['after']:shutil.copy2(source,target)
            installed.append(relative)
        (a.output.parent/'resource-install.json').write_text(json.dumps(dict(status='installed',files=installed),indent=2))
        print('installed',len(installed))
    else:
        result=stage(a.output)
        if a.material:result['material']=stage_material(a.output)
        result['files']={str(p.relative_to(a.output)).replace('\\','/'):{'before':digest(_project_path(ROOT/'src/main/resources'/p.relative_to(a.output))),'after':digest(p)} for p in sorted(a.output.rglob('*')) if p.is_file()}
        (a.output.parent/'resource-stage.json').write_text(json.dumps(result,indent=2),encoding='utf-8')
        print(json.dumps({k:v for k,v in result.items() if k!='files'},indent=2));print('staged files',len(result['files']))
