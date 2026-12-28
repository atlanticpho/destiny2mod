"""Publish the original shield ribbon with explicit MC trajectory/depth inputs."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import shutil

ROOT = _project_path(Path(__file__)).resolve().parents[3]
EV = _project_path(ROOT / 'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')


def sha(p):
    return hashlib.sha256(p.read_bytes()).hexdigest()


def save(p, value):
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(value, ensure_ascii=False, indent=2, allow_nan=False)+'\n', encoding='utf8')


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--program', type=Path, default=EV/'shield_second_program_run1/output_run2/runtime_curves.json')
    ap.add_argument('--material-dir', type=Path, default=EV/'shield_second_material_run1')
    ap.add_argument('--out', type=Path, required=True)
    ap.add_argument('--install', action='store_true')
    a = ap.parse_args(); a.out.mkdir(parents=True, exist_ok=False)
    profile = json.loads(a.program.read_bytes()); material = json.loads((a.material_dir/'material.json').read_bytes())
    geometry = json.loads((a.material_dir/'ribbon_geometry_profile.json').read_bytes())
    assert profile['inventory_hash'] == 4220332374
    assert (profile['particle'], profile['program'], profile['material']) == ('80C3601F', '80C36019', '80C3601C')
    assert (material['particle'], material['program'], material['material']) == ('80C3601F', '80C36019', '80C3601C')
    assert profile['source_version'] == material['source_version'] == '245048.26.10.05.2202.v500_live.main'
    assert material['textures'] == [] and material['native_mip_count'] == 0
    assert sha(a.material_dir/material['shader']['file']) == material['shader']['sha256']
    assert sha(a.material_dir/material['geometry']['profile']) == material['geometry']['profile_sha256']
    for stage, key in [('Vertex', 'vertex_sha256'), ('Pixel', 'pixel_sha256')]:
        assert profile[key] == material['source_files'][f'80C3601C_{stage}.bin']['sha256']
    profile.update(half_width=geometry['half_width'], angle_start=material['constants']['vertex_110'][0],
                   angle_span=material['constants']['vertex_111'][0], textures=[], source_layer_only=True,
                   native_emitter_complete=False, visual_acceptance=False, source_geometry=geometry)
    profile['mc_adapter'] = {
        'history': 'One actual synchronized previous-tick projectile position per MC tick plus the interpolated render head; each point expires at source .4000000059604645 seconds',
        'age': '(MC unpaused time-point birth)/original lifetime -> source descriptor0 p1.w; source curves determine opacity and RGB',
        'emitter_strength': 'Accepted live MC emitter1 -> original unbound bank5:0.z, using its unchanged source cubic',
        'p0_w': 'Cumulative actual world-path distance from first observed MC projectile point; original ribbon host coordinate remains unbound',
        'p4_xy': 'MC world up projected perpendicular to actual projectile velocity supplies world width direction; source yaw/pitch producer remains unbound',
        'source_basis': 'The source center/width shader equations are evaluated after consistent world-basis adaptation; no global180 rotation or width applied twice',
        'birth_frame': 'Source0x5D math decoded, but original frame0/1 pose providers remain unbound; MC actual-history frame is an explicit adaptation',
        'units': 'One shader world unit -> one MC block, explicit adapter; native physical units independently unverified',
        'scene': 'MC world depth copied before drawing; inverse MC projection supplies linear depth for unchanged saturate(2*(sceneDepth-clipW)); neutral exposure1/no source fog',
        'cleanup': 'Immediate drop on actual projectile removal/rest/invisibility or world exit; no independent lingering effect after cancellation',
        'limits': '128 points per actual entity; reset bridges exceeding8 blocks/tick; draw96-block range; Iris pack path unsupported',
        'scope': 'Original source ribbon material/curves/width/gates plus explicit MC host; not the full original emitter, selection, impact or scene system',
    }
    resources = a.out/'resources'
    save(resources/'assets/destiny2mod/native_skills/vfx/shield_throw_source_ribbon.json', profile)
    core = resources/'assets/minecraft/shaders/core'; core.mkdir(parents=True)
    include = resources/'assets/minecraft/shaders/include'; include.mkdir(parents=True)
    shutil.copy2(a.material_dir/'shield_ribbon_material.glsl', include/'d2_skill_shield_ribbon_material.glsl')
    (core/'d2_skill_shield_ribbon.vsh').write_text('''#version 150
in vec3 Position;
in vec2 UV0;
uniform mat4 ModelViewMat, ProjMat;
uniform vec3 SourceColorA, SourceColorB;
uniform vec2 SourceAlphaAB, SourceColorFadeAB, SourceLengthAB, SourceVsAlphaAB;
out vec4 sourceV0;
out vec3 sourceColor;
out float sourceFade, sourceOpacity;
void main() {
    gl_Position=ProjMat*ModelViewMat*vec4(Position,1.0);
    float t=UV0.y;
    sourceV0=vec4(mix(SourceLengthAB.x,SourceLengthAB.y,t),UV0.x,
                  mix(SourceVsAlphaAB.x,SourceVsAlphaAB.y,t),gl_Position.w);
    sourceColor=mix(SourceColorA,SourceColorB,t);
    sourceFade=mix(SourceColorFadeAB.x,SourceColorFadeAB.y,t);
    sourceOpacity=mix(SourceAlphaAB.x,SourceAlphaAB.y,t);
}
''', encoding='utf8')
    (core/'d2_skill_shield_ribbon.fsh').write_text('''#version 150
#moj_import <d2_skill_shield_ribbon_material.glsl>
uniform sampler2D SceneDepth;
uniform mat4 InverseSceneProjection;
uniform vec2 ScreenSize;
in vec4 sourceV0;
in vec3 sourceColor;
in float sourceFade, sourceOpacity;
out vec4 fragColor;
void main() {
    vec2 uv=gl_FragCoord.xy/ScreenSize;
    float d=texelFetch(SceneDepth,ivec2(gl_FragCoord.xy),0).r;
    vec4 scene=InverseSceneProjection*vec4(uv*2.0-1.0,d*2.0-1.0,1.0);
    float linearDepth=abs(scene.z/scene.w);
    fragColor=d2ShieldRibbonMaterial(sourceV0,sourceColor,sourceFade,sourceOpacity,
                                    d2ShieldRibbonSoftDepth(linearDepth,sourceV0.w));
}
''', encoding='utf8')
    identity = [1 if i % 5 == 0 else 0 for i in range(16)]
    save(core/'d2_skill_shield_ribbon.json', {
        'vertex': 'd2_skill_shield_ribbon', 'fragment': 'd2_skill_shield_ribbon',
        'samplers': [dict(name='SceneDepth')],
        'uniforms': [
            *[dict(name=n, type='matrix4x4', count=16, values=identity) for n in ['ModelViewMat','ProjMat','InverseSceneProjection']],
            *[dict(name=n, type='float', count=3, values=[1,1,1]) for n in ['SourceColorA','SourceColorB']],
            *[dict(name=n, type='float', count=2, values=[1,1]) for n in ['SourceAlphaAB','SourceColorFadeAB','SourceLengthAB','SourceVsAlphaAB','ScreenSize']],
        ],
    })
    files = []
    for source in sorted(resources.rglob('*')):
        if not source.is_file(): continue
        rel = source.relative_to(resources); target = _project_path(ROOT/'src/main/resources'/rel)
        entry = dict(resource=rel.as_posix(), bytes=source.stat().st_size, sha256=sha(source))
        if a.install:
            if target.exists():
                old = a.out/'previous'/rel;old.parent.mkdir(parents=True, exist_ok=True);shutil.copy2(target, old)
                entry['previous_sha256'] = sha(target)
            target.parent.mkdir(parents=True, exist_ok=True);shutil.copy2(source, target)
            assert sha(target) == entry['sha256']
        files.append(entry)
    save(a.out/'publication_receipt.json', dict(schema=1, files=files, installed=a.install,
        program_input=dict(path=str(a.program.resolve()), sha256=sha(a.program)),
        material_input=dict(path=str((a.material_dir/'material.json').resolve()), sha256=sha(a.material_dir/'material.json')),
        authored_skill_effects_enabled=False, complete_native_skill_vfx=False, minecraft_verified=False))
    print(json.dumps(dict(published=len(files), installed=a.install, out=str(a.out))))


if __name__ == '__main__':
    main()
