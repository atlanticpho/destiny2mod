"""Read-only, bounded provenance audit after the 60 explicit retirements.

Examines the old barrier/effect/static D2 particle textures only. Unknown
authorship is not authority to delete; native extracts and shared resources
are retained. This script never changes a runtime asset or build exclusion.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import re
import sys

import numpy as np
from PIL import Image

sys.path.insert(0, str(_project_path(Path(__file__)).parent))
import publish_solar_mrt_layers as io

ROOT, EV = io.ROOT, io.EV


def lines(path, needle):
    return [dict(line=i, text=t.strip()) for i,t in enumerate(io.raw(path).decode('utf-8-sig').splitlines(),1) if needle in t]


def mask_matches(source, target, gamma):
    with Image.open(source) as image:
        rgb = np.asarray(image.convert('RGB')).astype(np.float32)/255.0
    luminance=.2126*rgb[:,:,0]+.7152*rgb[:,:,1]+.0722*rgb[:,:,2]
    luminance=np.clip(luminance/max(float(np.percentile(luminance,99.5)),1e-3),0.0,1.0)**gamma
    expected=np.dstack([np.full_like(luminance,255)]*3+[luminance*255]).astype(np.uint8)
    with Image.open(target) as image:
        actual=np.asarray(image.convert('RGBA'))
    return bool(actual.shape==expected.shape and np.array_equal(actual,expected))


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out',type=Path,default=EV/'remaining_skill_texture_audit_run1')
    args=parser.parse_args();out=args.out.resolve()
    if out.exists():raise ValueError('Choose a fresh read-only audit output')
    resources=_project_path(ROOT/'src/main/resources/assets/destiny2mod')
    render=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render')
    guards=[(render/'BarricadeRenderer.java','authoredSkillEffectsAllowed()'),
            (render/'PulseVfx.java','public static final boolean ENABLED = false'),
            (render/'PulseShaders.java','authoredSkillEffectsAllowed()'),
            (_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/effects/GuardianElementEffects.java'),'authoredSkillEffectsAllowed(){return false;}'),
            (render/'StasisCrystalRenderer.java','if(entity.isInvisible()||entity.isRemoved())return;'),
            (_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeRoamingSupers.java'),'crystal.setInvisible(true)')]
    guard_rows=[dict(source=io.reference(path),matches=lines(path,needle)) for path,needle in guards]
    assert all(row['matches'] for row in guard_rows)
    originals_path=_project_path(ROOT/'art/effects/d2_originals/installed.json')
    original_records=io.read(originals_path)
    pulse_sources={'d2_pulse_arc.png':('3511312029_electricity_noise.png',1.05),
        'd2_pulse_glow.png':('3107841013_vfx_gradient_radial_a.png',.95),
        'd2_pulse_ground.png':('1442532712_energy_ring.png',1.0)}
    paths=[resources/'textures/entity/barricade.png',*sorted((resources/'textures/effect').glob('*.png')),
           *sorted((resources/'textures/particle/d2').glob('*.png'))]
    rows=[]
    for path in paths:
        with Image.open(path) as image:
            shape=list(image.size);mode=image.mode;metadata=image.info
        row=dict(resource=path.relative_to(_project_path(ROOT/'src/main/resources')).as_posix(),source=io.reference(path),
            dimensions=shape,mode=mode,png_metadata=metadata,action='retain',originality_confirmed=False)
        if path.name=='barricade.png':
            row.update(provenance='unresolved; no exact author/export record found in bounded current tools/docs/git file history',
                runtime='BarricadeRenderer lateSurface hard-gated by authoredSkillEffectsAllowed()==false; render() only super.render',
                visual_shape_is_not_provenance=True,evidence=[dict(source=io.reference(render/name),matches=lines(render/name,'barricade.png')) for name in ('BarricadeRenderer.java','BarricadeRenderTypes.java')])
        elif path.name in pulse_sources:
            name,gamma=pulse_sources[path.name];source=_project_path(ROOT/'art/effects/pulse_d2_sources'/name)
            exact=mask_matches(source,path,gamma)
            row.update(provenance='original D2 hash-labelled source with documented white RGB/luminance alpha/gamma conversion',
                source_image=io.reference(source),source_pixels_match_documented_conversion=exact,
                conversion_gamma=gamma,native_byte_identical=False,originality_confirmed=exact,
                method=io.reference(_project_path(ROOT/'art/effects/pulse_d2_sources/convert_to_mc.py')),
                runtime='PulseVfx ENABLED=false; PulseShaders register hard-gated; retired source shader programs absent')
        elif path.name in original_records:
            record=original_records[path.name];source=_project_path(Path(record['source']))
            row.update(provenance='existing d2_texture_finder source extraction/install record, normalized white-RGB/luminance-alpha conversion',
                extraction_record=record,extraction_manifest=io.reference(originals_path),
                method=io.reference(_project_path(ROOT/'tools/d2_texture_finder.py')),native_byte_identical=False,
                runtime='No additional current static texture caller found except disabled pulse path for streak')
            if source.exists():
                row['original_source']=io.reference(source)
                row['recorded_source_sha1_prefix_matches']=hashlib.sha1(io.raw(source)).hexdigest()[:12]==record['sha1_12']
                row['source_pixels_match_default_mask_conversion']=mask_matches(source,path,1.0)
                row['originality_confirmed']=row['recorded_source_sha1_prefix_matches'] and row['source_pixels_match_default_mask_conversion']
        else:
            row.update(provenance='not established in this bounded check; D2 prefix/appearance is not sufficient evidence',
                runtime='No direct current static path reference found; previous authored skill emitter definitions have been retired',
                do_not_infer_native_or_authored_from_filename=True)
        rows.append(row)
    white=resources/'textures/misc/geometry_white.png'
    shared=dict(policy='retain shared geometry_white and all Walker/weapon/native-hash directories; do not disable StasisCrystalRenderer globally',
        stasis='skill-created crystals remain invisible; shared vanilla block renderer must remain for weapon perk/legacy crystal sources')
    if white.exists():shared['geometry_white']=io.reference(white)
    io.save(out/'receipt.json',dict(schema=1,source_version=io.VERSION,tool=io.reference(__file__),
        scope='finite old barrier/effect/static d2 particle texture provenance only; not a full GPU/frame audit',textures=rows,
        source_guards=guard_rows,shared_preservation=shared,reviewed_texture_count=len(rows),
        proven_authored_new_removals=0,runtime_assets_deleted=0,build_excludes_added=0,
        production_modified=False,Gradle_run=False,MC_run=False,
        limits=['Barrier1x1/PNG shape does not prove source authorship.',
                'No new native consumer search or extraction was performed.',
                'Retained normalized legacy native-source masks are not complete newer-skill VFX reconstruction.',
                'No claim that unknown-source/unreferenced assets are confirmed native or cannot be referenced dynamically.']))
    io.write(out/'README.md',('''# Remaining legacy skill texture check

Read-only bounded follow-up to the60 exact authored asset retirements. No runtime files were deleted and no build exclusions changed.

`textures/entity/barricade.png` is1x1 RGBA with no embedded provenance. Exact current tools/docs references and the bounded file Git history do not establish who generated it. BarricadeRenderer.lateSurface is behind authoredSkillEffectsAllowed()==false; entity render submits no pane. Retain the texture as unresolved, rather than guessing that a flat texel was authored or native.

Seven old effect textures have existing D2 source hash/install or conversion records. Receipt records actual source/pixel comparison where locally available. They are luminance-alpha masks, not byte-identical native shader textures; disabling the authored shader does not justify deleting original source-derived assets. Thirteen particle/d2 textures lack a direct static current caller and sufficient provenance in this finite check; retain unresolved.

StasisCrystalRenderer remains: skill crystals are explicitly invisible, while the shared renderer is needed by weapon-perk crystal sources. Walker, weapons, GUI icons, original hashed VFX/model textures and shared geometry_white were not touched. No client, build, shader/GPU proof or full visual acceptance occurred.
''').encode())
    print(json.dumps(dict(textures=len(rows),deleted=0,build_excludes_added=0,out=str(out))))


if __name__=='__main__':main()
