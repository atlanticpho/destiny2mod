"""Rebind existing installed layers from their owned original TFX expressions.

The material, geometry, sampling contract and curves are retained. Only live
object/time expressions and their source graph change; unknown leaves stay
explicitly neutral. A matching display of a channel's name is not admission.
"""
import argparse
import copy
from pathlib import Path
from source_motion import read, write, sha
from source_object_channels import compile_runtime


ROOT=Path(__file__).resolve().parents[2]
CHARGE='7AA347DD'


def keys(node):
    result={node['key']} if node.get('op')=='input' and node.get('kind')=='object_channel' else set()
    for child in node.get('args',[]): result|=keys(child)
    if 'arg' in node:result|=keys(node['arg'])
    return result


def stable_layer(layer):
    return {k:v for k,v in layer.items() if k not in ('object_constants','time_constants')}


def refresh(root, output, install=False):
    root=Path(root);output=Path(output);output.mkdir(parents=True,exist_ok=True)
    report=read(root/'direct_export_report.json')
    slug=report.get('weapon') or report.get('slug')
    if not slug:
        files=list((root/'converted/first_person/native').glob('weapon_*_lens.json'))
        if len(files)!=1:raise ValueError('Unique installed material profile required')
        slug=files[0].stem.removesuffix('_lens')
    installed=ROOT/'src/main/resources/assets/destiny2_gunpack/native'/(slug+'_lens.json')
    runtime_path=root/'converted/source_lens_runtime.json'
    previous=read(runtime_path);profile=read(installed)
    if profile['layers']!=previous['layers'] or profile.get('object_graph')!=previous.get('object_graph'):
        raise ValueError('Installed material differs from owned current compiler proof')
    runtime=copy.deepcopy(previous);layers=runtime['layers']
    graph,gaps=compile_runtime(root,layers,runtime['proof'])
    if any(stable_layer(a)!=stable_layer(b) for a,b in zip(previous['layers'],layers)):
        raise AssertionError('Rebinding changed material geometry, sampler or curves')
    if len(layers)!=len(previous['layers']):raise AssertionError('Rebinding changed layer selection')
    if not graph or CHARGE not in {c['hash'] for c in graph['channels']}:
        raise ValueError('This material has no source-closed charge consumer')
    by_material={p['material']:p for p in runtime['proof']}
    closed=[];remaining={}
    for layer in layers:
        proof=by_material[layer['material']]
        for slot,source in proof.get('tfx',{}).get('outputs',{}).items():
            if CHARGE not in keys(source['expression']):continue
            actual=layer.get('object_constants',{}).get(slot,layer.get('time_constants',{}).get(slot))
            if actual is None or CHARGE not in keys(actual):
                raise ValueError(f'Charge remained frozen in {layer["material"]} slot {slot}')
            closed.append(dict(material=layer['material'],bones=layer['bones'],slot=slot,
                expression=actual,source_expression=source['expression']))
        remaining[layer['material']]=proof.get('unresolved_object_inputs_retained_as_neutral',{})
    if not closed:raise ValueError('No original charge expression was restored')
    for p in runtime['proof']:
        neutral=p.get('adapter',{}).get('neutral_object_inputs')
        if neutral is not None:p['adapter']['neutral_object_inputs']=[n for n in neutral if n.get('key')!=CHARGE]
        if any(c['material']==p['material'] for c in closed):
            p['runtime_charge_adapter']=graph['adapter']['charge_input']
    render_aliases=[dict(material=p['material'],**alias) for p in runtime['proof'] for alias in p.get('source_render_input_aliases',[])]
    for gap in runtime.get('gaps',[]):
        proof=by_material.get(gap.get('material'),{})
        if 'neutral' in gap.get('reason','') and isinstance(gap.get('inputs'),list) and all(isinstance(n,dict) for n in gap['inputs']):
            resolved=set(proof.get('runtime_bound_object_inputs',[]))
            gap['inputs']=[n for n in gap['inputs'] if n.get('key') not in resolved]
        if 'six-constant G/B vertex' in gap.get('reason','') and proof.get('source_vs_deformation',{}).get('resolved_provider_aliases'):
            gap['inputs']=proof['source_vs_deformation']['remaining']
    # The source plate sampler's independently validated acceptance receipt is
    # metadata only; the immutable layer payload is deliberately not rebuilt.
    if any(l.get('gear_variant') in (54,55) for l in layers):
        from source_trinity_gear import gpu_acceptance
        assets=read(root/'converted/source_lens_assets.json')
        for layer in layers:
            if layer.get('gear_variant') not in (54,55):continue
            surface=next(s for s in assets['surfaces'] if s['material']==layer['material'])
            cube=next(i['resource'] for i in surface['inputs'] if i['stage']=='Pixel' and i['slot']==26)
            accepted=gpu_acceptance(root/'source/lens_effects/materials',layer,assets['shared_root'],layer['source_gear_constants'],cube)
            if not accepted['all_original_texture_pixels_passed'] or accepted['validation_errors']:
                raise ValueError('Current source plate sampling acceptance is incomplete')
            by_material[layer['material']]['gpu_acceptance']=accepted
    runtime['object_graph']=graph
    runtime['object_binding_refresh']=dict(source_producer_recovered=False,adapter=graph['adapter']['charge_input'],
        closed_charge_slots=closed,source_render_input_aliases=render_aliases,remaining_neutral_inputs=remaining,compiler_gaps=gaps,
        material_geometry_sampling_and_curves_preserved=True)
    profile=copy.deepcopy(profile);profile['layers']=layers;profile['object_graph']=graph
    write(output/'profile.json',profile);write(output/'source_lens_runtime.json',runtime)
    result=dict(status='staged',weapon=slug,original_profile_sha256=sha(installed.read_bytes()),
        staged_profile_sha256=sha((output/'profile.json').read_bytes()),
        original_owned_proof_sha256=sha(runtime_path.read_bytes()),
        source_graph_component=graph['component'],source_graph_sha256=graph['sha256'],
        source_charge_provider_recovered=False,closed_charge_slots=closed,source_render_input_aliases=render_aliases,remaining_neutral_inputs=remaining,
        compiler_gaps=gaps,stable_materials_and_sampling=True)
    if install:
        write(output/'before/profile.json',read(installed));write(output/'before/source_lens_runtime.json',previous)
        write(runtime_path,runtime)
        write(root/'converted/first_person/native'/(slug+'_lens.json'),profile)
        from install_staged_lens import install as install_lens
        install_lens(root,output/'installed')
        if sha(installed.read_bytes())!=result['staged_profile_sha256']:
            raise AssertionError('Installed object binding differs from staging')
        result['status']='installed'
    write(output/'report.json',result)
    return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path)
    p.add_argument('--output',type=Path,required=True);p.add_argument('--install',action='store_true')
    a=p.parse_args();r=refresh(a.root,a.output,a.install)
    print(r['status'],r['weapon'],len(r['closed_charge_slots']))
