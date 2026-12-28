"""Original six-constant G/B vertex deformation with source-owned providers.

This is selected by the full existing source program contract, never a weapon
name. The existing equipped interpolator and proven ADS alias are live; the
unrecovered D9ED22AC producer stays a separately declared neutral input.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import copy
import math
import json
from pathlib import Path
import numpy as np
from source_motion import read,sha,write
from reticle_material import decode,prune_vector_lanes,evaluate,vector
from source_vertex_deform import inspect,map_mesh
from source_object_channels import load,lower_render_inputs

ROOT=_project_path(Path(__file__)).resolve().parents[2]
GPU_REPORT=_project_path(ROOT/'build/bow-vertex-input-20261008/oracle/original-vs-java.json')


def profile_sha(profile):return sha(json.dumps(profile,sort_keys=True,separators=(',',':')).encode())


def gpu_acceptance(root,profile,proof,report_path=GPU_REPORT):
    result=dict(original_dynamic_vertex_execution_verified=False,report=str(report_path))
    try:
        report=read(report_path);errors=[];root=_project_path(Path(root))
        expected=dict(source_vertex_sha256=proof['source_vertex_sha256'],
            source_mesh_sha256=sha((_project_path(root/f"source/models/{proof['entity']}.json")).read_bytes()),
            vertex_profile_sha256=profile_sha(profile))
        for key,value in expected.items():
            if report.get(key)!=value:errors.append('Changed '+key)
        actual_class=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeVertexDeformation.java')
        if report.get('actual_java',{}).get('actual_production_vertex_class_sha256')!=sha(actual_class.read_bytes()):errors.append('Changed production Java vertex class')
        object_class=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeObjectChannels.java')
        expression=object_class.read_text().split('    public static final class Expression {',1)[1].split('    public static final class Interpolation',1)[0]
        if report.get('actual_java',{}).get('verbatim_production_expression_sha256')!=sha(expression.encode()):errors.append('Changed production Java Expression')
        if report.get('status')!='passed' or report.get('unmodified_original_vertex_program_executed') is not True:errors.append('Unverified original VS execution')
        if report.get('maximum_native_error',float('inf'))>1e-6 or report.get('actual_java',{}).get('maximum_model_error',float('inf'))>1e-5:errors.append('Vertex tolerance exceeded')
        if len(report.get('cases',[]))!=315 or report.get('original_vs_vertices')!=4410:errors.append('Incomplete original G/B vertex sweep')
        if report.get('actual_java',{}).get('shared_mesh_mutation') is not False or report.get('actual_java',{}).get('per_instance_isolation') is not True:errors.append('Missing mesh/instance isolation checks')
        result.update(validation_errors=errors,report_sha256=sha(_project_path(Path(report_path)).read_bytes()),validated_contract=expected)
        if not errors:result['original_dynamic_vertex_execution_verified']=True
    except (OSError,ValueError,KeyError,TypeError) as error:result['validation_errors']=[str(error)]
    return result


def displacement(colour,cb):
    a=np.clip([cb[0][0],cb[1][0]*colour[1],cb[2][0]],-np.asarray(cb[3][:3]),cb[3][:3])
    b=np.clip([cb[2][0],cb[4][0]*colour[2],cb[2][0]],-np.asarray(cb[5][:3]),cb[5][:3])
    return (a+b).tolist()


def compile_profile(root,chart,material,geo,uv):
    from source_trinity_gear import identify
    from convert import split_tiled_uv,rigid_bones
    root=_project_path(Path(root));folder=_project_path(root/'source/lens_effects/materials');tag=material['material']
    if identify((folder/f'{tag}_Pixel.hlsl').read_text(),(folder/f'{tag}_Vertex.hlsl').read_text())!=(55,50):
        raise ValueError('Changed original six-constant G/B source program')
    proof=inspect(root,chart,material);vm=proof['vertex_tfx'];stage=material['stages']['Vertex']
    keys={i.get('key') for i in vm['inputs'] if i.get('kind')=='object_channel'}
    if vm['status']!='decoded' or set(vm['outputs'])!={'0','1','4'} or len(vm['inputs'])!=3 or keys!={'1C433B39','D9C46BC4','D9ED22AC'}:
        raise ValueError('Changed original G/B vertex TFX inputs or outputs')
    cb=[vector(v) for v in stage['cbuffer']]
    if len(cb)!=6 or any(v<0 for i in (3,5) for v in cb[i][:3]):raise ValueError('Invalid original G/B clamps')
    graphs=load(root);owners=[g for g in graphs if 'D9C46BC4' in g['channels']]
    if len(owners)!=1:raise ValueError('Missing owned original ADS source alias')
    alias,alias_proof=lower_render_inputs(owners[0],'D9C46BC4')
    equipped=owners[0]['channels'].get('1C433B39',{})
    if equipped.get('status')!='decoded' or equipped.get('inputs')!=['6A1C27EE']:
        raise ValueError('Missing original equipped source interpolation')
    def bind(n):
        if n.get('op')=='input' and n.get('key')=='D9C46BC4':return copy.deepcopy(alias)
        return {k:bind(v) if k=='arg' else [bind(x) for x in v] if k=='args' else v for k,v in n.items()}
    expressions={k:bind(prune_vector_lanes(o['expression'])) for k,o in vm['outputs'].items()}
    rig=read(_project_path(root/'converted/first_person/rig.json'));scale=rig['units_per_metre']
    if not math.isfinite(scale) or scale<=0:raise ValueError('Invalid original geometry scale')
    parts=read(_project_path(root/'source/models'/f"{chart['entity']}.json"));parts=parts if isinstance(parts,list) else [parts]
    part=next(p for p in parts if p['index']==chart['part']['index'] and p['material']==tag)
    if any(w['indices']!=[0]*4 or w['values']!=[255,0,0,0] for w in part['weights']):
        raise ValueError('G/B part is not the proven rigid bone-0 source contract')
    stream=split_tiled_uv(part,rigid_bones(part,{b['index'] for b in rig['source']}))
    prefix=f"mesh_{chart['entity'].lower()}_{part['index']}_"
    meshes={b['name']:map_mesh(stream,b,scale,uv) for b in geo['bones'] if b['name'].startswith(prefix) and b.get('poly_mesh')}
    if not meshes:raise ValueError('Missing converted G/B meshes')
    profile=dict(program='colour_gb_clamp_v1',constants=cb,expressions=expressions,
        neutral_inputs={'D9ED22AC':[0.]*4},units_per_metre=scale,meshes=meshes,
        input_policy='Original equipped interpolation and stateless ADS alias are live; unrecovered D9ED22AC remains explicitly neutral')
    proof.update(runtime_enabled=True,engine_input_bound=False,source_adapters=dict(
        equipped=dict(channel='1C433B39',expression=equipped['expression'],interpolation=equipped['interpolation'],
                      mapping='Existing actual-held MC input 6A1C27EE; original native producer not recovered'),
        ads=alias_proof),unresolved_neutral_inputs=profile['neutral_inputs'],
        source_vertex_sha256=sha((folder/f'{tag}_Vertex.bin').read_bytes()),source_part_all_rigid_bone_zero=True,
        source_skinning_order='original G/B offset in dequantized source metres before rigid bone transform',
        runtime_vertices=sum(len(m['colours']) for m in meshes.values()),
        remaining=['D9ED22AC original native producer; its explicit zero is not original gameplay parity'])
    proof['gpu_acceptance']=gpu_acceptance(root,profile,proof)
    return profile,proof


def stage(root,output,install=False):
    root=_project_path(Path(root));output=_project_path(Path(output));output.mkdir(parents=True,exist_ok=True)
    runtime=read(_project_path(root/'converted/source_lens_runtime.json'))
    native=next((_project_path(root/'converted/first_person/native')).glob('weapon_*_lens.json'))
    profile=read(native)
    if runtime['layers']!=profile['layers'] or runtime['object_graph']!=profile.get('object_graph'):
        raise ValueError('Current owned runtime/profile differ')
    geo_path=next((_project_path(root/'converted/first_person/geo_models/gun')).glob('*_geo.json'))
    geo=read(geo_path)['minecraft:geometry'][0]
    materials={m['material']:m for m in read(_project_path(root/'source/lens_effects/materials/materials.json'))}
    plan=read(_project_path(root/'converted/material_plan.json'));staged=copy.deepcopy(runtime);changes=[]
    before_sampling={p['material']:p.get('gpu_acceptance') for p in runtime['proof']}
    for layer in staged['layers']:
        if layer.get('gear_variant')!=55:continue
        chart=next(c for c in plan['charts'] if c['part']['material']==layer['material'])
        deform,proof=compile_profile(root,chart,materials[layer['material']],geo,layer['uv_transform'])
        layer['vertex_deformation']=deform
        evidence=next(p for p in staged['proof'] if p['material']==layer['material'])
        evidence.setdefault('source_vs_deformation',{}).update(runtime_enabled=True,constant_count=6,source_colour_components=['G','B'],
            original_dynamic_vertex_execution_verified=proof['gpu_acceptance']['original_dynamic_vertex_execution_verified'],
            remaining=proof['remaining'],runtime_proof=proof)
        changes.append(dict(material=layer['material'],vertices=proof['runtime_vertices'],proof=proof))
    if len(changes)!=1:raise ValueError('Exactly one source G/B layer expected')
    for old,new in zip(runtime['layers'],staged['layers']):
        if {k:v for k,v in old.items() if k!='vertex_deformation'}!={k:v for k,v in new.items() if k!='vertex_deformation'}:
            raise AssertionError('G/B binding changed existing pixels, sampling or material inputs')
    if before_sampling!={p['material']:p.get('gpu_acceptance') for p in staged['proof']}:raise AssertionError('Changed existing sampling receipt')
    for gap in staged['gaps']:
        if 'six-constant G/B vertex' in gap.get('reason',''):
            gap['reason']='Original six-constant G/B vertex execution enabled with equipped and ADS adapters; one native producer remains neutral'
            gap['inputs']=['D9ED22AC original native producer']
    profile=copy.deepcopy(profile);profile['layers']=staged['layers']
    write(output/'profile.json',profile);write(output/'source_lens_runtime.json',staged)
    result=dict(status='staged',profile=native.name,changes=changes,
        original_profile_sha256=sha(native.read_bytes()),geometry_sha256=sha(geo_path.read_bytes()),
        source_sampling_receipts_preserved=True,existing_layer_payload_preserved=True,
        source_graph_sha256=staged['object_graph']['sha256'])
    if install:
        if not all(c['proof']['gpu_acceptance']['original_dynamic_vertex_execution_verified'] for c in changes):
            raise ValueError('Current original VS / production Java acceptance is required')
        write(output/'before/profile.json',read(native));write(output/'before/source_lens_runtime.json',runtime)
        write(native,profile);write(_project_path(root/'converted/source_lens_runtime.json'),staged)
        from install_staged_lens import install as install_lens
        install_lens(root,output/'installed')
        target=_project_path(ROOT/'src/main/resources/assets/destiny2_gunpack/native'/native.name)
        if read(target)!=profile:raise AssertionError('Installed G/B binding differs from staged payload')
        result.update(status='installed',installed_profile_sha256=sha(target.read_bytes()))
    write(output/'report.json',result);return result


if __name__=='__main__':
    import argparse
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root');p.add_argument('--output',required=True);p.add_argument('--install',action='store_true')
    a=p.parse_args();r=stage(a.root,a.output,a.install);print(r['status'],r['profile'],r['changes'][0]['vertices'])
