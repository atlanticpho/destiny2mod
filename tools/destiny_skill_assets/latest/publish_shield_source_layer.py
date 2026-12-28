"""Publish the source-owned shield material/program without enabling old VFX.

The geometry/frame adapter draws one layer at a real MC shield projectile. It
does not infer native particle births, emission counts, collision FX or timing.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import os
from pathlib import Path
import shutil

ROOT = _project_path(Path(__file__)).resolve().parents[3]
EV = _project_path(ROOT / 'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def save(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2, allow_nan=False)+'\n', encoding='utf8')


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--program', type=Path, required=True)
    ap.add_argument('--material-dir', type=Path, default=EV/'shield_material_run1')
    ap.add_argument('--out', type=Path, required=True)
    ap.add_argument('--install', action='store_true')
    a = ap.parse_args()
    # Authored SHA filenames below deep evidence directories exceed MAX_PATH.
    # Extended paths also cover copytree's child paths, not just its root.
    def absolute(path):
        value = str(path.resolve())
        return _project_path(Path('\\\\?\\'+value)) if os.name == 'nt' and not value.startswith('\\\\?\\') else _project_path(Path(value))
    a.out = absolute(a.out)
    a.program = a.program.resolve()
    a.material_dir = absolute(a.material_dir)
    a.out.mkdir(parents=True, exist_ok=False)
    profile = json.loads(a.program.read_bytes())
    material = json.loads((a.material_dir/'material.json').read_bytes())
    assert (profile['inventory_hash'], profile['particle'], profile['program'], profile['material']) == (4220332374, '80C36016', '80C36014', '80C36015')
    assert profile['source_version'] == material['source_version'] == '245048.26.10.05.2202.v500_live.main'
    profile['schema'] = 1
    profile['textures'] = material['textures']
    profile['angle_start'] = 76.811
    profile['angle_span'] = 76.398
    profile['native_emitter_complete'] = False
    profile['visual_acceptance'] = False
    profile['source_layer_only'] = True
    profile['adapter'] = {
        'geometry': 'One original 1:4 quad at each alive server shield projectile, original swapped corners/UV and original angle/distance gates; no invented cloud or trail births',
        'frame': 'MC velocity supplies source frame Z, source world metre maps to one MC block; particle local position and roll zero, visibility one. Original attachment/distribution unresolved',
        'clock': 'Unpaused MC world seconds modulo 28800 supplies the explicitly declared clock_seconds input',
        'speed': 'Actual synchronized projectile velocity times 20 supplies speed_blocks_per_second; original bank5:3.y host meaning unconfirmed',
        'scene': material.get('scene_adapter', 'Neutral exposure 1, no Destiny scene fog contribution; MC hard depth'),
        'scope': 'Original material and closed VM uniform expressions only; no impact branch or second undecoded particle, no original complete shield VFX claim',
    }
    resources = a.out/'resources'
    shutil.copytree(a.material_dir/'assets', resources/'assets')
    save(resources/'assets/destiny2mod/native_skills/vfx/shield_throw_source_layer.json', profile)
    core = resources/'assets/minecraft/shaders/core'
    include = resources/'assets/minecraft/shaders/include'
    core.mkdir(parents=True, exist_ok=True)
    include.mkdir(parents=True, exist_ok=True)
    shutil.copy2(a.material_dir/'shield_material.glsl', include/'d2_skill_shield_material.glsl')
    (core/'d2_skill_shield_source.vsh').write_text('''#version 150
in vec3 Position;
in vec2 UV0;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
out vec2 sourceUV;
void main() {
    sourceUV = UV0;
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
}
''', encoding='utf8')
    (core/'d2_skill_shield_source.fsh').write_text('''#version 150
#moj_import <d2_skill_shield_material.glsl>
uniform float SourceOpacity;
in vec2 sourceUV;
out vec4 fragColor;
void main() { fragColor = d2ShieldMaterial(vec3(sourceUV, SourceOpacity)); }
''', encoding='utf8')
    matrix = [1 if i % 5 == 0 else 0 for i in range(16)]
    save(core/'d2_skill_shield_source.json', {
        'vertex': 'd2_skill_shield_source', 'fragment': 'd2_skill_shield_source',
        'samplers': [{'name': n} for n in ['NativeNoise0', 'NativeNoise1']],
        'uniforms': [
            *[dict(name=n, type='matrix4x4', count=16, values=matrix) for n in ['ModelViewMat', 'ProjMat']],
            *[dict(name=n, type='float', count=4, values=[1, 1, 0, 0]) for n in ['SourceCb10', 'SourceCb11']],
            dict(name='SourceOpacity', type='float', count=1, values=[1]),
        ],
    })
    files = []
    for source in sorted(resources.rglob('*')):
        if not source.is_file():
            continue
        rel = source.relative_to(resources)
        target = _project_path(ROOT/'src/main/resources'/rel)
        entry = dict(resource=rel.as_posix(), sha256=sha(source), bytes=source.stat().st_size)
        if a.install:
            if target.exists():
                backup = a.out/'previous'/rel
                backup.parent.mkdir(parents=True, exist_ok=True)
                shutil.copy2(target, backup)
                entry['previous_sha256'] = sha(target)
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(source, target)
            assert sha(target) == entry['sha256']
        files.append(entry)
    save(a.out/'publication_receipt.json', dict(schema=1, installed=a.install,
        program_input=dict(path=str(a.program.resolve()), sha256=sha(a.program)),
        material_input=dict(path=str((a.material_dir/'material.json').resolve()), sha256=sha(a.material_dir/'material.json')),
        files=files, authored_skill_effects_enabled=False, prior_native_previews_enabled=False,
        minecraft_verified=False, complete_native_skill_vfx=False))
    print(json.dumps(dict(published=len(files), installed=a.install, out=str(a.out))))


if __name__ == '__main__':
    main()
