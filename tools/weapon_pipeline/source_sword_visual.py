"""Compile held-weapon forward materials without assuming a first-person rig.

Shader dispatch uses original program digests. Source charts remain intact;
the runtime copy splits opaque coverage from supported forward mesh programs.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import shutil
from PIL import Image
from source_motion import read, write
from source_art_regions import selected_charts, selection, filter_geometry
from source_lens_runtime import source_uv_transform
from source_gear_pattern import compile_layer
from source_object_channels import compile_runtime


def references(value):
    if isinstance(value, dict):
        if 'content_sha256' in value:
            yield value
        for child in value.values():
            yield from references(child)
    elif isinstance(value, list):
        for child in value:
            yield from references(child)


def build(root, slug):
    root = _project_path(Path(root))
    converted = _project_path(root/'converted')
    output = converted/'runtime_visual'
    plan = read(converted/'material_plan.json')
    assets = read(converted/'source_lens_assets.json')
    if assets.get('gaps'):
        raise ValueError('Forward resource extraction has gaps')
    folder = _project_path(root/'source/lens_effects/materials')
    rows = read(folder/'materials.json')
    if isinstance(rows, dict): rows = [rows]
    materials = {r['material']: r for r in rows}
    refs = {r['material']: r for r in assets['surfaces']}
    document, removed = filter_geometry(read(converted/'geo_models/gun'/f'{slug}_geo.json'), selection(root))
    geo = document['minecraft:geometry'][0]
    rig = read(converted/'rig.json')
    layers, proof, routes = [], [], []
    for chart in selected_charts(root, plan['charts']):
        part = chart['part']
        # Static source decals already have their own baked atlas chart/mesh.
        # Keep that route; only forward shader charts are removed below.
        if part['render_stage'] in ('GenerateGbuffer','Decals'): continue
        if part['render_stage'] != 'Transparents':
            raise ValueError('Unsupported held-weapon stage '+part['render_stage'])
        tag = part['material']
        prefix = f"mesh_{chart['entity'].lower()}_{part['index']}_"
        bones = [b['name'] for b in geo['bones'] if b['name'].startswith(prefix) and b.get('poly_mesh')]
        if not bones: raise ValueError('Forward source part has no mesh')
        compiled = compile_layer(root, chart, materials[tag], folder, assets['shared_root'], bones,
                                 source_uv_transform(plan, chart), refs[tag], geo, rig_override=rig)
        if compiled is None: raise ValueError('Unimplemented held-weapon shader '+tag)
        layer, evidence = compiled
        layers.append(layer); proof.append(evidence)
        routes.append(dict(entity=chart['entity'], part=part['index'], material=tag, rect=chart['rect'], bones=bones))
    graph, gaps = compile_runtime(root, layers, proof)
    if gaps: raise ValueError('Unbound material channels '+str(gaps))
    profile = dict(schema=1, held_world_materials=True, layers=layers, distortions=[], object_graph=graph)
    write(output/'native'/f'{slug}_lens.json', profile)
    write(output/'geo_models/gun'/f'{slug}_geo.json', document)
    write(output/'rig.json', rig)
    destination = output/'textures/gun/uv'
    destination.mkdir(parents=True, exist_ok=True)
    for suffix in ('', '_n', '_s', '_r', '_m', '_emission'):
        source = converted/'textures/gun/uv'/f'{slug}{suffix}.png'
        target = destination/source.name
        if not source.exists(): raise ValueError('Missing converted texture '+str(source))
        with Image.open(source) as texture:
            maximum=8192 if plan.get('texel_density')=='source_crop_1_to_1' else 2048
            if max(texture.size)>maximum or texture.size!=(plan['width'],plan['height']):
                raise ValueError('Runtime atlas differs from its material plan')
            if suffix in ('', '_emission'):
                texture = texture.convert('RGBA')
                for route in routes:
                    x,y,w,h = route['rect']
                    texture.paste((0,0,0,0), (x,y,x+w,y+h))
                texture.save(target)
            else: shutil.copy2(source, target)
    dependencies = {r['content_sha256']:r for r in references(profile)}
    forward_dyes=converted/'source_forward_dyes.json'
    if forward_dyes.exists():
        dye_report=read(forward_dyes)
        for row in dye_report['layers']:
            manifest=_project_path(Path(row['manifest']))
            prefix=manifest.name.removesuffix('.dye.json')
            for source in manifest.parent.glob(prefix+'*'):
                if source.is_file():shutil.copy2(source,destination/source.name)
            dependencies.update({r['content_sha256']:r for r in row['shared_textures']})
    report = dict(schema=1, slug=slug, source=str(_project_path(root/'source')), output=str(output),
                  layers=len(layers), routes=routes, proof=proof, removed_region_bones=removed,
                  shared_root=assets['shared_root'], shared_textures=list(dependencies.values()),
                  texture_size=[plan['width'],plan['height']], units_per_metre=rig['units_per_metre'],
                  adapters=['synchronized MC melee energy and held state',
                            'original channel interpolation with 60 Hz MC clock',
                            'optional unnamed external blade override = zero',
                            'source environment mip zero, direction-only MC probe; no native world probe translation',
                            'neutral native exposure/ambient/fog; MC depth test'], native_scene_parity=False)
    write(converted/'source_sword_visual.json', report)
    return report


if __name__ == '__main__':
    import argparse
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('root', type=Path); parser.add_argument('slug')
    args=parser.parse_args()
    report=build(args.root,args.slug)
    print('SOURCE_SWORD_VISUAL_READY',report['slug'],report['layers'],len(report['shared_textures']))
