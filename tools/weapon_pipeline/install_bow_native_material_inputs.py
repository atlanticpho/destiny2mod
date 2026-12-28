"""Restore current native bow getters and arrow PS without rebuilding geometry.

Existing sampler/UV/material payloads are preserved; object/time ASTs alone are
rebound. Newly admitted arrow46 uses existing original mesh bones and shaders.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
from pathlib import Path
from source_motion import read,write,sha
from source_bow_forward import compile_layer
from source_lens_runtime import source_uv_transform
from source_object_channels import compile_runtime
from refresh_material_object_bindings import stable_layer

ROOT=_project_path(Path(__file__)).resolve().parents[2]


def run(root,out,install=False):
    root=_project_path(Path(root));out=_project_path(Path(out));out.mkdir(parents=True,exist_ok=True)
    runtime_path=_project_path(root/'converted/source_lens_runtime.json');before=read(runtime_path)
    slug=read(_project_path(root/'direct_export_report.json')).get('weapon')
    if not slug:
        paths=list((_project_path(root/'converted/first_person/native')).glob('weapon_*_lens.json'))
        if len(paths)!=1:raise ValueError('Expected unique current native profile')
        slug=paths[0].stem.removesuffix('_lens')
    target=_project_path(ROOT/'src/main/resources/assets/destiny2_gunpack/native'/(slug+'_lens.json'))
    profile=read(target)
    if before['layers']!=profile['layers'] or before.get('object_graph')!=profile.get('object_graph'):
        raise ValueError('Owned current profile differs from installed material')
    runtime=copy.deepcopy(before);original=copy.deepcopy(runtime['layers']);added=[]
    plan=read(_project_path(root/'converted/material_plan.json'));assets=read(_project_path(root/'converted/source_lens_assets.json'))
    geo=read(next((_project_path(root/'converted/first_person/geo_models')).rglob('*.json')))['minecraft:geometry'][0]
    folder=_project_path(root/'source/lens_effects/materials');materials={m['material']:m for m in read(folder/'materials.json')}
    for chart in plan['charts']:
        tag=chart['part']['material']
        if tag!='80CF63FE':continue
        prefix=f"mesh_{chart['entity'].lower()}_{chart['part']['index']}_"
        bones=[b['name'] for b in geo['bones'] if b['name'].startswith(prefix) and b.get('poly_mesh')]
        if not bones:continue # A separate original world-only mesh has no FP bones.
        if any(l.get('gear_variant')==46 and l['bones']==bones for l in runtime['layers']):continue
        reference=next(r for r in assets['surfaces'] if r['material']==tag)
        layer,proof=compile_layer(root,chart,materials[tag],folder,_project_path(Path(assets['shared_root'])),bones,source_uv_transform(plan,chart),reference,geo)
        if layer['gear_variant']!=46:raise ValueError('Expected original arrow arithmetic')
        proof['current_getter_admission']='current 245048 type/registry/getter oracle plus owned accessor quartet; MC lifecycle adapter'
        runtime['layers'].append(layer);runtime['proof'].append(proof);added.append(dict(material=tag,bones=bones))
    graph,gaps=compile_runtime(root,runtime['layers'],runtime['proof'])
    if not graph or not graph.get('bow_charge'):raise ValueError('Current native bow getter profile not admitted')
    required={'7AA347DD','8C2B3422','F7B1BF03','E0DE5647','07AA2D14'}
    if not required<={r['hash'] for r in graph['channels']}:raise ValueError('Arrow graph still has unresolved native inputs')
    for old,new in zip(original,runtime['layers']):
        if stable_layer(old)!=stable_layer(new):raise AssertionError('Existing geometry/UV/sampling/material changed')
    runtime['object_graph']=graph
    runtime['gaps']=[g for g in runtime.get('gaps',[]) if g.get('material') not in {r['material'] for r in added}]
    runtime['bow_native_input_repair']=dict(native_getter_math_recovered=True,full_native_engine_executed=False,
        mc_lifecycle_adapter=graph['bow_charge']['adapter'],added_arrow_layers=added,compiler_gaps=gaps,
        remaining_neutral={p['material']:p.get('unresolved_object_inputs_retained_as_neutral',{}) for p in runtime['proof']},
        existing_geometry_uv_sampler_and_colors_preserved=True)
    profile=copy.deepcopy(profile);profile['object_graph']=graph;profile['layers']=runtime['layers']
    write(out/'before/profile.json',read(target));write(out/'before/source_lens_runtime.json',before)
    write(out/'profile.json',profile);write(out/'source_lens_runtime.json',runtime)
    report=dict(status='staged',weapon=slug,added=added,compiler_gaps=gaps,
        source_profile=graph['bow_charge'],before_profile_sha256=sha(target.read_bytes()),after_profile_sha256=sha((out/'profile.json').read_bytes()),
        remaining_neutral=runtime['bow_native_input_repair']['remaining_neutral'],existing_material_payloads_preserved=True)
    if install:
        write(runtime_path,runtime);write(_project_path(root/'converted/first_person/native'/(slug+'_lens.json')),profile)
        from install_staged_lens import install as install_lens
        install_lens(root,out/'installed')
        if sha(target.read_bytes())!=report['after_profile_sha256']:raise AssertionError('Installed bow profile differs')
        report['status']='installed'
    write(out/'report.json',report);print('BOW_NATIVE_INPUT_REPAIR',report['status'],slug,len(added),len(gaps));return report


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('root');p.add_argument('--out',required=True);p.add_argument('--install',action='store_true');a=p.parse_args();run(a.root,a.out,a.install)
