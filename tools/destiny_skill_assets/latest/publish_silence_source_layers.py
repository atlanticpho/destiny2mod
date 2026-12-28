"""Publish two pinned same-skill source layers with explicit MC host adapters.

Stages by default. --install installs only the manifest's new source resources,
backs up existing destinations, and rolls back an interrupted installation.
No Java/model/FP/gate edits and no Minecraft/Gradle launch.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
import hashlib
import json
import math
import os
from pathlib import Path
import shutil
import uuid

ROOT=_project_path(Path(__file__)).resolve().parents[3]
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012')
VFX=EV/'native_vfx_port_20261012'
VERSION='245048.26.10.05.2202.v500_live.main'
SMOKE_PIN='5bffb3b23b257c191c635390fbed78f0310dc9ea5f0b2be101f4b97c0d828489'
STREAM_PIN='f23cb815dd54874b80911704421f9632fee4314ee173514893161b1c5a8e628a'
RADIAL_PIN='0d4c39934c4d03734e6615e333e83942019e5a972f216dbf0541839186b3f1aa'
IDENTITY=[1 if i%5==0 else 0 for i in range(16)]

def need(value,message):
    if not value:raise ValueError(message)
def extended(path):
    value=str(_project_path(Path(path)).resolve())
    return _project_path(Path('\\\\?\\'+value))if os.name=='nt'and not value.startswith('\\\\?\\')else _project_path(Path(value))
def sha(path):return hashlib.sha256(extended(path).read_bytes()).hexdigest()
def read(path):return json.loads(extended(path).read_text('utf-8-sig'))
def ref(path):
    p=_project_path(Path(path)).resolve();return dict(path=str(p),bytes=extended(p).stat().st_size,sha256=sha(p))
def write(path,value):
    path=extended(path);path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(json.dumps(value,ensure_ascii=False,indent=2,allow_nan=False)+'\n','utf-8')
def text(path,value):
    path=extended(path);path.parent.mkdir(parents=True,exist_ok=True);path.write_text(value,'utf-8')
def uniform(name,count,values=None):return dict(name=name,type='float',count=count,values=values or[0]*count)
def matrices(names):return[dict(name=n,type='matrix4x4',count=16,values=IDENTITY)for n in names]

SMOKE_VS='''#version 150
#moj_import <d2_skill_silence_geometry.glsl>
in vec3 Position;
in vec2 UV0;
uniform mat4 ModelViewMat, ProjMat, SourceFrame;
uniform vec3 CameraRight, CameraUp, CameraForward;
uniform vec4 P0,P1,P2,P3,P4,P5,P6,P7,P8,P9;
out vec4 sourceUvAlphaClip,sourceWarpTransform,sourceColorTransform;
out vec3 sourceNormal;
out float sourceWarpStrength,sourceAtlasPhase,sourceOpacity,sourceTint;
void main(){
    vec4 p[10]=vec4[10](P0,P1,P2,P3,P4,P5,P6,P7,P8,P9);
    mat4 frame=SourceFrame;frame[3]=vec4(Position,1.0);
    int corner=(UV0.x>0.5?2:0)+(UV0.y>0.5?1:0);
    // Source106=.3 corresponds to original ParticleExtern71=0. Original
    // v5.z is birth ordinal; it is never replaced with an elapsed clock.
    D2SilenceVertex source=d2SilenceVertex(corner,p,frame,vec3(0.0),
        CameraRight,CameraUp,CameraForward,ProjMat*ModelViewMat,1.0,1.0,0.3);
    gl_Position=source.clip;
    sourceUvAlphaClip=source.v0;sourceNormal=source.v1.xyz;
    sourceWarpTransform=source.v3;sourceColorTransform=source.v4;
    sourceWarpStrength=source.v6.w;sourceAtlasPhase=source.v7.y;
    sourceOpacity=source.v8.x;sourceTint=source.v8.y;
}
'''
SMOKE_FS='''#version 150
#moj_import <d2_skill_silence_material.glsl>
uniform sampler2D SceneDepth,SceneLightmap;
uniform mat4 InverseSceneProjection;
uniform vec2 ScreenSize,SceneLightUv;
in vec4 sourceUvAlphaClip,sourceWarpTransform,sourceColorTransform;
in vec3 sourceNormal;
in float sourceWarpStrength,sourceAtlasPhase,sourceOpacity,sourceTint;
out vec4 fragColor;
void main(){
    vec2 uv=gl_FragCoord.xy/ScreenSize;
    float depth=texelFetch(SceneDepth,ivec2(gl_FragCoord.xy),0).r;
    vec4 scenePosition=InverseSceneProjection*vec4(uv*2.0-1.0,depth*2.0-1.0,1.0);
    float sceneLinearDepth=abs(scenePosition.z/scenePosition.w);
    D2SilenceInput source;
    source.uvAlphaClip=sourceUvAlphaClip;source.warpTransform=sourceWarpTransform;
    source.colorTransform=sourceColorTransform;source.warpStrength=sourceWarpStrength;
    source.atlasPhase=sourceAtlasPhase;source.opacity=sourceOpacity;source.tint=sourceTint;
    source.normal=normalize(sourceNormal);
    D2SilenceScene scene;
    scene.irradiance=texture(SceneLightmap,SceneLightUv).rgb;
    scene.directColor=vec3(0.0);scene.directDirection=vec3(0.0);scene.directPower=0.0;
    scene.occlusion=1.0;scene.colorScale=vec3(1.0);scene.exposure=1.0;
    scene.depthLayers=vec3(sceneLinearDepth,sceneLinearDepth,1.0);scene.depthCoverageScale=1.0;
    scene.fogAdd=vec3(0.0);scene.fogTransmittance=1.0;
    fragColor=d2SilenceMaterial(source,scene).target0;
}
'''
RADIAL_VS='''#version 150
#moj_import <d2_skill_silence_radial_geometry.glsl>
in vec3 Position;
in vec2 UV0;
uniform mat4 ModelViewMat,ProjMat;
uniform vec3 CameraRight,CameraUp;
uniform float SourceAge,SourceOpacity;
out vec2 sourceUv;
out float sourceVisibility,sourceOpacity,sourceClipW;
void main(){
    int corner=(UV0.x>0.5?2:0)+(UV0.y>0.5?1:0);
    mat4 frame=mat4(1.0);frame[3]=vec4(Position,1.0);
    // Only source shader-read lanes are supplied. Center/roll are explicit MC
    // actual projectile position/zero-radian adapters, not recovered host data.
    D2SilenceRadialVertex source=d2SilenceRadialVertex(corner,
        vec4(0.0,0.0,0.0,SourceAge),vec4(0.0),vec4(0.0,SourceOpacity,0.0,0.0),
        frame,CameraRight,CameraUp,vec3(0.0),1.0,1.0);
    gl_Position=ProjMat*ModelViewMat*vec4(source.world,1.0);
    sourceUv=source.uv;sourceVisibility=source.visibility;
    sourceOpacity=source.opacity;sourceClipW=gl_Position.w;
    if(source.visibility<9.99999997e-7||source.opacity<9.99999997e-7)
        gl_Position=vec4(10000.0,10000.0,-10000.0,1.0);
}
'''
RADIAL_FS='''#version 150
#moj_import <d2_skill_silence_radial_material.glsl>
uniform sampler2D SceneDepth;
uniform mat4 InverseSceneProjection;
uniform vec2 ScreenSize;
in vec2 sourceUv;
in float sourceVisibility,sourceOpacity,sourceClipW;
out vec4 fragColor;
void main(){
    vec2 uv=gl_FragCoord.xy/ScreenSize;
    float depth=texelFetch(SceneDepth,ivec2(gl_FragCoord.xy),0).r;
    vec4 scenePosition=InverseSceneProjection*vec4(uv*2.0-1.0,depth*2.0-1.0,1.0);
    float sceneLinearDepth=abs(scenePosition.z/scenePosition.w);
    fragColor=d2SilenceRadial(sourceUv,sourceVisibility,sourceOpacity,sourceClipW,
        sceneLinearDepth,vec3(1.0),1.0,1.0);
}
'''

def shader_json(name,smoke):
    matrix_names=['ModelViewMat','ProjMat','InverseSceneProjection']+(['SourceFrame']if smoke else[])
    uniforms=matrices(matrix_names)+[uniform(n,3)for n in ['CameraRight','CameraUp']+(['CameraForward']if smoke else[])]
    uniforms+=[uniform('ScreenSize',2,[1,1])]
    if smoke:uniforms+=[uniform('SceneLightUv',2)]+[uniform('P'+str(i),4)for i in range(10)]
    else:uniforms+=[uniform('SourceAge',1),uniform('SourceOpacity',1)]
    samplers=['NativeSilenceColor0','NativeSilenceAtlas1','NativeSilenceWarp2','SceneDepth','SceneLightmap']if smoke else['SceneDepth']
    return dict(vertex=name,fragment=name,samplers=[dict(name=n)for n in samplers],uniforms=uniforms)

def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--program-dir',type=Path,default=VFX/'silence_program_run1/output_run2')
    ap.add_argument('--smoke-material-dir',type=Path,default=VFX/'silence_material_run1')
    ap.add_argument('--radial-material-dir',type=Path,default=VFX/'silence_radial_material_run1')
    ap.add_argument('--out',type=Path,default=VFX/'silence_publish_run1')
    ap.add_argument('--install',action='store_true');a=ap.parse_args()
    out=extended(a.out);need(not out.exists(),'Use a fresh publication directory')
    program_paths=[a.program_dir/'80C31E99_runtime_stream.json',a.program_dir/'80C31EAC_runtime_curves.json']
    need(sha(program_paths[0])==STREAM_PIN and sha(program_paths[1])==RADIAL_PIN,'Program freeze changed')
    need(sha(a.smoke_material_dir/'material.json')==SMOKE_PIN,'Smoke material freeze changed')
    materials=[read(a.smoke_material_dir/'material.json'),read(a.radial_material_dir/'material.json')]
    programs=[read(p)for p in program_paths]
    inputs=[ref(p)for p in program_paths]+[ref(d/'material.json')for d in (a.smoke_material_dir,a.radial_material_dir)]
    java=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSilenceSquallEffect.java')
    java_text=java.read_text('utf-8')
    for expected in ['"SourceFrame"','"P"+i','"SceneLightUv"','"SceneDepth"','"InverseSceneProjection"','"SourceOpacity"','out[7][2]=out[3][3]>=.354999989f?1f:5f']:
        need(expected in java_text,'Java/source ABI changed: '+expected)
    inputs.append(ref(java));out.mkdir(parents=True)
    resources=out/'resources';evidence=out/'source_evidence';evidence.mkdir()
    snapshots=[]
    for i,p in enumerate(program_paths+[a.smoke_material_dir/'material.json',a.radial_material_dir/'material.json',java,_project_path(Path(__file__))]):
        dest=evidence/f'{i:02}_{p.name}';shutil.copy2(extended(p),dest);snapshots.append(dict(original=ref(p),snapshot=ref(dest)))
    adapter=dict(
        birth='One layer birth per actual MC projectile birthGameTime; no repeated emitter. Native sequence live activation/count/distribution unbound.',
        role='Same inventory/source entity owns both layers; native first/second sickle roles are not identified.',
        frame='Smoke local native+X follows actual MC projectile velocity; native+Z uses projected world-up; source metre maps1:1 to MC block.',
        age='Actual unpaused MC world age since synchronized server projectile birth; source lifetime controls each layer.',
        smoke_seed='One of8 actual native DXBC seed variants selected by MC entityId; original host seed policy unbound.',
        smoke_fields='All10 vec4 from current native GPU prepare. v5.z is source birth particle ordinal0, NOT clock; v2.w is elapsed seconds.',
        smoke_interpolation='Continuous sample lanes linear; exact source v7.z step restored from v3.w>=.354999989 selecting1 else5. Source strict deadage>.999000013 retained.',
        visibility='Generic2y and particle visibility1. Source106=.3 corresponds to original ParticleExtern71=0. Original distance/phase gates retained.',
        lighting='Actual sampled MC SceneLightmap irradiance at real projectile block/sky light; directColor0/directPower0, occlusion1, exposure1,colorScale1.',
        depth='Current MC linear scene depth from copied depth and inverse projection; same depth in two source lanes,coverage1,coverageScale1.',
        fog='No original scene fog: additive0/transmittance1; radial neutral exposure/emissive/colorScale1.',
        compositing='Only original MRT target0 enters MC premultiplied ONE/ONE_MINUS_SRC_ALPHA; original compositor unbound.',
        cleanup='No independently retained particles: draw only actual alive/not resting/not invisible projectiles; world exit clears depth state.',
        unsupported='Iris shader-pack rendering path remains unsupported and skipped; no authored visual fallback.')
    profiles=[]
    for i,(p,m)in enumerate(zip(programs,materials)):
        need((p['inventory_hash'],p['source_version'])==(2625980631,VERSION),'Wrong source inventory/version')
        need((m['particle'],m['program'],m['material'],m['source_version'])==(p['particle'],p['program'],p['material'],VERSION),'Material/program identity mismatch')
        for key,stage in [('pixel_sha256','Pixel'),('vertex_sha256','Vertex')]:
            need(p[key]==m['source_files'][p['material']+'_'+stage+'.bin']['sha256'],'Source shader pins differ')
        keys=['schema','source_version','inventory_hash','particle','program','material','program_sha256','pixel_sha256','vertex_sha256']
        profile={k:p[k]for k in keys}
        if i==0:
            need(len(p['variants'])==8 and all(len(v['samples'])==64 for v in p['variants']),'GPU variant scope differs')
            profile['variants']=[{k:v[k]for k in ['mc_birth_seed','lifetime_seconds','samples']}for v in p['variants']]
            profile['textures']=m['textures']
        else:
            need(m['textures']==[] and p['lifetime_seconds']==6 and p['half_size']==.5,'Radial ABI differs')
            profile.update(lifetime_seconds=p['lifetime_seconds'],half_size=p['half_size'],point_expressions=p['point_expressions'],textures=[])
        profile.update(source_evidence=dict(program=ref(program_paths[i]),material=ref((a.smoke_material_dir if i==0 else a.radial_material_dir)/'material.json')),
            mc_adapter=adapter,native_emitter_complete=False,native_sickle_role_verified=False,visual_acceptance=False,full_skill_acceptance=False)
        profiles.append(profile)
    mip_count=0;texture_files=set()
    for texture in materials[0]['textures']:
        need(texture['lod'][0]==-.5 and texture['wrap']==[True,True],'Original texture sampler differs')
        for mip in texture['mips']:
            source=extended(a.smoke_material_dir/mip['file']);need(sha(source)==mip['sha256'],'Original staged mip SHA differs')
            rel=_project_path(Path(mip['file']));need(rel.as_posix().startswith('assets/destiny2mod/textures/native_skills/vfx/')and rel.suffix=='.png','Out-of-scope mip resource')
            target=resources/rel;target.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(source,target);mip_count+=1;texture_files.add(rel.as_posix())
    need(mip_count==29 and len(texture_files)==29 and len(materials[0]['textures'])==3,'Expected original3 textures29 mips')
    core=resources/'assets/minecraft/shaders/core';includes=resources/'assets/minecraft/shaders/include'
    copies=[(a.smoke_material_dir/'silence_geometry.glsl','d2_skill_silence_geometry.glsl'),
        (a.smoke_material_dir/'silence_material.glsl','d2_skill_silence_material.glsl'),
        (a.radial_material_dir/'silence_radial_geometry.glsl','d2_skill_silence_radial_geometry.glsl'),
        (a.radial_material_dir/'silence_radial_material.glsl','d2_skill_silence_radial_material.glsl')]
    includes.mkdir(parents=True,exist_ok=True)
    for i,(source,name)in enumerate(copies):
        m=materials[0 if i<2 else 1]
        if i<2:need(sha(source)==m['geometry'if i==0 else'shader']['sha256'],'Frozen include differs')
        shutil.copy2(extended(source),includes/name);inputs.append(ref(source))
    for name,vs,fs,smoke in [('d2_skill_silence_smoke',SMOKE_VS,SMOKE_FS,True),('d2_skill_silence_radial',RADIAL_VS,RADIAL_FS,False)]:
        text(core/(name+'.vsh'),vs);text(core/(name+'.fsh'),fs);write(core/(name+'.json'),shader_json(name,smoke))
    for name,p in zip(['smoke','radial'],profiles):write(resources/f'assets/destiny2mod/native_skills/vfx/silence_source_{name}.json',p)
    files=[]
    for src in sorted(resources.rglob('*')):
        if not src.is_file():continue
        rel=src.relative_to(resources);target=extended(_project_path(ROOT/'src/main/resources'/rel))
        entry=dict(resource=rel.as_posix(),bytes=src.stat().st_size,sha256=sha(src),previous_exists=target.exists())
        if target.exists():entry['previous_sha256']=sha(target)
        files.append(entry)
    need(len(files)==41,'Unexpected double-layer resource extent')
    # Freeze all inputs before any install; compiler/profile source evidence stays
    # separate from the minimum runtime payload, not misreported as game proof.
    write(out/'publication_manifest.json',dict(schema=1,tool=ref(__file__),inputs=inputs,snapshots=snapshots,files=files,
        source_field_contract=adapter,original_texture_count=3,original_mips=29,native_emitter_complete=False,
        minecraft_verified=False,visual_acceptance=False,full_skill_acceptance=False))
    installed=[]
    if a.install:
        for entry in files:
            rel=_project_path(Path(entry['resource']));target=extended(_project_path(ROOT/'src/main/resources'/rel))
            need(target.exists()==entry['previous_exists'],'Destination appeared/disappeared during stage')
            if target.exists():
                need(sha(target)==entry['previous_sha256'],'Destination changed during stage')
                backup=out/'previous'/rel;backup.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(target,backup)
        try:
            for entry in files:
                rel=_project_path(Path(entry['resource']));target=extended(_project_path(ROOT/'src/main/resources'/rel));target.parent.mkdir(parents=True,exist_ok=True)
                temp=target.with_name(target.name+'.silence-'+uuid.uuid4().hex+'.tmp')
                try:shutil.copy2(resources/rel,temp);os.replace(temp,target)
                finally:
                    if temp.exists():temp.unlink()
                installed.append(entry);need(sha(target)==entry['sha256'],'Installed bytes differ')
        except Exception:
            for entry in reversed(installed):
                rel=_project_path(Path(entry['resource']));target=extended(_project_path(ROOT/'src/main/resources'/rel))
                if entry['previous_exists']:shutil.copy2(out/'previous'/rel,target)
                elif target.exists():target.unlink()
            write(out/'installation_failed.json',dict(rolled_back=True,completed_before_failure=len(installed)))
            raise
    receipt=dict(schema=1,status='source_resources_installed_structure_checked'if a.install else'source_resources_staged_structure_checked',installed=a.install,
        manifest=ref(out/'publication_manifest.json'),files=files,source_inputs=inputs,tool=ref(__file__),
        original_textures=3,original_mips=29,source_layers=2,authored_skill_effects_enabled=False,prior_native_previews_enabled=False,
        minecraft_verified=False,visual_acceptance=False,full_skill_acceptance=False)
    write(out/'publication_receipt.json',receipt)
    print(json.dumps(dict(status=receipt['status'],resources=len(files),original_mips=mip_count,out=str(a.out.resolve())),ensure_ascii=False))

if __name__=='__main__':main()
