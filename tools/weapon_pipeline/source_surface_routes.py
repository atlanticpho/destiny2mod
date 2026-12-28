"""Separate source forward/dynamic opaque programs from the base albedo pass.

Live source layers own their routed charts. source_opaque_fallback subsequently
merges a source-derived static snapshot into the same primary atlas for views
without that live pass. Transparent passes keep no primary color coverage.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import re
from PIL import Image
from source_motion import read,write,sha


def zero_output_alpha(hlsl):
    code=re.sub(r'//[^\n]*|/\*[\s\S]*?\*/','',hlsl)
    assignments=re.findall(r'\bo0\.(?:w|a|xyzw|rgba)\s*=\s*([^;]+);',code)
    # Only unconditional, sole, scalar zero alpha writes are admitted. Never
    # infer transparency from a texture's color or a weapon/material identity.
    matches=re.findall(r'\bo0\.(?:w|a)\s*=\s*(?:0(?:\.0*)?)[fF]?\s*;',code)
    if len(assignments)!=1 or len(matches)!=1:return False
    at=code.rfind(matches[0]);before=code[:at]
    depth=before.count('{')-before.count('}')
    boundary=max(before.rfind(';'),before.rfind('{'),before.rfind('}'))
    return depth==1 and not before[boundary+1:].strip() and bool(re.fullmatch(r'\s*(?:return\s*;)?\s*}\s*',code[at+len(matches[0]):]))


def build(root,slug,lens_runtime=None,output_directory=None):
    root=_project_path(Path(root));out=_project_path(Path(output_directory)) if output_directory else _project_path(root/'converted/first_person');tex=out/'textures/gun/uv'
    plan=read(_project_path(root/'converted/material_plan.json'));routes=[]
    material_rows=read(_project_path(root/'source/materials/materials.json')) if (_project_path(root/'source/materials/materials.json')).exists() else []
    if isinstance(material_rows,dict):material_rows=[material_rows]
    known={r['material'] for r in material_rows}
    from source_art_regions import selected_charts
    for chart in selected_charts(root,plan['charts']):
        part=chart['part'];material=part['material'];shader=_project_path(root/'source/materials'/f'{material}_Pixel.hlsl')
        if part['render_stage']=='Distortion':
            supported=any(l['material']==material and l.get('runtime_enabled',False) for l in (lens_runtime or {}).get('distortions',[]))
            routes.append(dict(entity=chart['entity'],part=part['index'],material=material,rect=chart['rect'],
                source_stage='Distortion',mc_route='source normal/depth MAX distortion with MC scene resolve' if supported else 'excluded from base combat albedo: source scene-refraction pass is not a color plate',
                omitted_source_effect=not supported,native_scene_parity=False))
            continue
        supported=any(l['material']==material for l in (lens_runtime or {}).get('layers',[]))
        if part['render_stage']!='Transparents':
            if any(l['material']==material and l.get('source_opaque') for l in (lens_runtime or {}).get('layers',[])):
                routes.append(dict(entity=chart['entity'],part=part['index'],material=material,rect=chart['rect'],source_stage=part['render_stage'],
                    mc_route='source opaque shader with depth write; native base/emission terms separated; fixed shader does not consume PlayerGear dyes',omitted_source_effect=False,native_scene_parity=False))
            continue
        if material not in known or not shader.exists():continue
        zero=zero_output_alpha(shader.read_text(encoding='utf-8-sig'))
        routes.append(dict(entity=chart['entity'],part=part['index'],material=material,rect=chart['rect'],
            shader_sha256=sha(shader.read_bytes()),source_output_alpha=0 if zero else 'shader computed',
            mc_route='native_lens depth-tested mesh with explicit MC scene adapters' if supported else 'excluded from base combat albedo: unsupported source forward pass, not a color plate',
            omitted_source_effect=not supported,native_scene_parity=False))
    if routes:
        # Each original forward or dynamic opaque shader owns its color AND
        # emission. Leaving the old library emission chart produces a second
        # unrelated glow even though the base-color chart was cleared.
        for suffix in ('','_emission'):
            source=_project_path(root/'converted/textures/gun/uv'/f'{slug}{suffix}.png')
            if not source.exists():continue
            image=Image.open(source).convert('RGBA')
            for row in routes:
                x,y,w,h=row['rect'];image.paste((0,0,0,0),(x,y,x+w,y+h))
            image.save(tex/f'{slug}{suffix}.png')
    result=dict(schema=1,routes=routes,source_forward_rgb_recovered=False,source_atlas_preserved=True)
    write(out/'native'/f'{slug}_surface_routes.json',result)
    return result
