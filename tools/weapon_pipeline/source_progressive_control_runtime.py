"""Package source control streams, inputs, and the existing MC holding basis.

Produces an inspectable staging contract. The installer must separately verify
the actual Java compositor, rig, pose adapter, and animated runner before enabling.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import base64
import copy
import json
import math
from pathlib import Path
import numpy as np
from source_motion import read, write, sha
from source_progressive_runtime import validate_parameters


def verify_sampling(c,document):
    proof=c.get('sampling_verification',{})
    admitted_limits={'position_mc38':.005,'rotation_degrees':.02,'scale':.00001}
    if (proof.get('status')!='native_codec_verified' or proof.get('policy')!='native_codec_adaptive_v1' or
            proof.get('source_sha256')!=c['source_sha256'] or proof.get('document_sha256')!=c['sha256'] or
            proof.get('sampler_backend_sha256')!=document.get('sampler_backend_sha256') or
            proof.get('samples_per_source_frame')!=document.get('samples_per_source_frame') or
            proof.get('limits')!=admitted_limits or set(proof.get('max_errors',{}))!=set(admitted_limits)):
        raise ValueError('Original control sampling requires a current native codec error proof')
    for key,limit in admitted_limits.items():
        actual=proof['max_errors'][key]
        if not isinstance(actual,(int,float)) or not math.isfinite(actual) or not 0<=actual<=limit:
            raise ValueError('Original control sampling exceeds native codec tolerance: '+key)


def pack_curve(document):
    """Losslessly encode the float32 values consumed by the native/Java ABI."""
    packed=copy.deepcopy(document)
    for component in packed['components'].values():
        values=np.asarray(component.pop('values'),dtype='<f4')
        component['values_f32_le_base64']=base64.b64encode(values.tobytes()).decode('ascii')
    packed['runtime_encoding']='sparse_float32_le_base64'
    return packed


def copy_shared_curves(source,resources,namespace_directory=None):
    source=source if isinstance(source,dict) else read(source)
    resources=_project_path(Path(resources))
    curves={c['source_sha256']:c for row in source['weapons']
            if row['status']=='original_control_curves_exported' for c in row['clips']}
    result={}
    for digest,c in curves.items():
        path=_project_path(Path(c['path']))
        if sha(path.read_bytes())!=c['sha256']:raise ValueError('Source control stream changed')
        document=read(path);verify_sampling(c,document)
        payload=(json.dumps(pack_curve(document),ensure_ascii=False,separators=(',',':'))+'\n').encode()
        namespace=_project_path(Path(namespace_directory)) if namespace_directory is not None else resources/'assets/destiny2_gunpack'
        target=namespace/'native/controls'/(digest+'.json')
        target.parent.mkdir(parents=True,exist_ok=True);target.write_bytes(payload)
        result[digest]=dict(path=str(target),sha256=sha(payload),bytes=len(payload))
    return result


def validate_activity_inputs(plans,program,action_inputs):
    """An action parameter belongs to one selected clip, never the whole bank."""
    from source_animation_parameters import dependency_slice
    curves={(c['action'],c['clip'],c['parameter']):c for c in action_inputs}
    for plan in plans:
        for layer in plan['layers']:
            for parameter in (layer['weight_parameter'],layer['clock']['parameter']):
                if parameter is None:continue
                for key in dependency_slice(program,parameter)['parameters']:
                    source=program['parameters'][key]
                    if source['namespace']!=0:continue
                    curve=curves.get((plan['action'],plan['base_clip'],key))
                    if (source['status']!='action_input' or curve is None or
                            source.get('input_hash')!=curve['input_hash']):
                        raise ValueError('Layer action input has no curve owned by this activity: '+key)


def compile_one(row, resources, directory=None, random_report=None,action_inputs=()):
    from source_activity_layers import ActivityAssets
    from source_ads_reference import load_reference
    from source_animation_inputs import discover
    from source_animation_parameters import owned_program, decode
    from source_animation_providers import export
    from complete_mountaintop_motion import control_matrices
    root=_project_path(Path(row['root']));slug=row['weapon'];assets=ActivityAssets(root)
    supplied_directory=directory is not None
    directory=_project_path(Path(directory)) if directory is not None else _project_path(root/'converted/first_person')
    if not supplied_directory and not (directory/'native'/f'{slug}_runtime.json').is_file():
        directory=_project_path(root/'converted')
    resources=_project_path(Path(resources))
    cached=read(_project_path(root/'converted/source_animation_parameters.json'))
    component=cached['owner']['component'];owner=owned_program(assets.load(component),component)
    program=decode(assets.load(owner['target']),owner['target'],owner)
    routes=discover(root)
    if (routes['program'],routes['program_sha256'],routes['owner'])!=(program['tag'],program['sha256'],program['owner']):
        raise ValueError('Foreign source parameter program')
    runtime=read(directory/'native'/f'{slug}_runtime.json')
    overlays=[];plans=[];seen={}
    for p in row['plans']:
        context={**runtime['context'],**runtime.get('action_contexts',{}).get(p['action'],{})}
        context={str(k):v for k,v in context.items()}
        if any(context.get(str(k))!=v for k,v in p['conditions'].items()):continue
        resolved=[l for l in p['progressive_layers'] if l['status']=='resolved']
        plan=dict(action=p['action'],base_clip=p['base_clip'],layers=[])
        for l in resolved:
            n=l['selected_node']
            if l['flags'] or len(n['pool'])!=1:
                raise ValueError('Unimplemented original progressive source selection/flags')
            inputs=dict(weight_parameter=n['weight_parameter'],clock=n['clock'])
            overlays.append(dict(original_inputs=inputs))
            plan['layers'].append(dict(id=l['layer_id'],clip=n['clip'],weight_mode=n['weight_mode'],
                weight_parameter=n['weight_parameter'],literal_weight=n['literal_weight'],clock=n['clock']))
        key=(plan['action'],plan['base_clip'])
        if key in seen:
            if seen[key]!=plan:raise ValueError('Same selected action requires unbound layer condition: '+slug+' '+str(key))
        else:seen[key]=plan;plans.append(plan)
    if not plans:raise ValueError('No source firing plan matches the current runtime context')
    if random_report is not None:
        from source_random_fire_control_runtime import validate_owned_random
        validate_owned_random(root,row,random_report,runtime,program,action_inputs)
    elif action_inputs:raise ValueError('Activity curves require their owned random-fire route')
    validate_activity_inputs(plans,program,action_inputs)
    closure=validate_parameters(program,overlays,('43A361CE','779901A3','FB2E53BC','0B440DA9')
                                if random_report is not None else ('43A361CE','779901A3','FB2E53BC'),
                                {c['parameter'] for c in action_inputs})
    stats_path=(directory/'data/guns'/f'{slug}_data.json') if supplied_directory else (resources/'assets/destiny2_gunpack/data/guns'/f'{slug}_data.json')
    stats=read(stats_path)['source_perk_stats']
    providers=export(root,stats)
    if not providers['java_ready']:raise ValueError('Unbound original firing provider')
    reference=load_reference(root)
    matrices=control_matrices(reference.target_base)@np.linalg.inv(control_matrices(reference.source_base)) if reference.requires_mapping else np.empty((0,4,4))
    rig_path=_project_path(Path(row['rig']['path']))
    if sha(rig_path.read_bytes())!=row['rig']['sha256']:raise ValueError('Source rig changed')
    clips=[]
    for c in row['clips']:
        if c['composition_mode'] not in (0,1):
            raise ValueError('Unsupported source control composition mode: '+str(c['composition_mode']))
        path=_project_path(Path(c['path']))
        if sha(path.read_bytes())!=c['sha256'] or sha(assets.load(c['tag']))!=c['source_sha256']:
            raise ValueError('Original control curve changed')
        document=read(path);verify_sampling(c,document)
        payload=(json.dumps(pack_curve(document),ensure_ascii=False,separators=(',',':'))+'\n').encode()
        namespace=directory if supplied_directory else resources/'assets/destiny2_gunpack'
        target=namespace/'native/controls'/(c['source_sha256']+'.json')
        if not target.is_file() or target.read_bytes()!=payload:
            raise ValueError('Missing or changed packed source control resource: '+str(target))
        clips.append({**c,'resource':'destiny2_gunpack:native/controls/'+c['source_sha256']+'.json',
                      'resource_sha256':sha(payload)})
    weapon_rig_path=directory/'rig.json'
    from assemble_source_player import resolve_roles
    source_rig=read(rig_path);weapon_rig=read(weapon_rig_path)
    camera=resolve_roles(source_rig['skeleton'],weapon_rig['source'])['camera']
    result=dict(schema=2,runtime_enabled=False,parameters=program,input_routes=routes,providers=providers,
        plans=plans,clips=clips,source_rig=source_rig,weapon_rig=weapon_rig,camera_index=camera,
        ads_reference_matrices=matrices.tolist(),
        provenance=dict(weapon=slug,required_parameters=closure,source_rig_sha256=row['rig']['sha256'],
            weapon_rig_sha256=sha(weapon_rig_path.read_bytes()),mc_reference=reference.evidence,
            scope='source firing progressive layers with the existing MC holding adapter',
            full_dynamic_layer_stack_complete=False))
    if random_report is not None:result['random_inputs']=random_report
    if action_inputs:result['action_inputs']=list(action_inputs)
    return result


def semantic_sha256(bundle):
    """Fingerprint consumed data, excluding audit paths and enable/proof metadata.

    Packed resource hashes include the sampler grid and all float32 values. Rig,
    control-space holding matrices, selected plans and input programs are bound
    too; a different export directory alone cannot invalidate the same data.
    """
    keys=('schema','parameters','input_routes','providers','plans','source_rig',
          'weapon_rig','camera_index','ads_reference_matrices')
    value={key:bundle[key] for key in keys}
    value['random_inputs']=bundle.get('random_inputs',{})
    if 'action_inputs' in bundle:value['action_inputs']=bundle['action_inputs']
    value['clips']=[{key:c[key] for key in ('tag','source_sha256','accepted_controls',
        'source_control_count','composition_mode','resource','resource_sha256')} for c in bundle['clips']]
    def portable(v):
        if isinstance(v,dict):return {k:portable(x) for k,x in v.items() if k not in ('path','root','directory')}
        if isinstance(v,list):return [portable(x) for x in v]
        return v
    return sha(json.dumps(portable(value),sort_keys=True,separators=(',',':'),ensure_ascii=False).encode())


def preserve_on_runtime_rebuild(previous, runtime):
    """Carry verified data forward but block packaging until freshly rebuilt.

    A source runtime rebuild changes the reference/selector/rig upstream of the
    bundle. Keeping the field without this marker would ship stale transforms;
    dropping it would silently disable an already delivered implementation.
    """
    if 'source_progressive' in previous:
        runtime['source_progressive']=copy.deepcopy(previous['source_progressive'])
        runtime['source_progressive_revalidation_required']=True


def reconcile(previous, generated):
    """Never silently disable an enabled bundle or claim a fresh Java proof."""
    if previous and previous.get('runtime_enabled'):
        if semantic_sha256(previous)!=semantic_sha256(generated):
            raise ValueError('Enabled source controls changed; fresh source/Java composition proof is required before replacement')
        # Preserve the actual delivery evidence rather than synthesizing it.
        result=copy.deepcopy(previous)
        result['clips']=copy.deepcopy(generated['clips'])
        result['provenance']=copy.deepcopy(generated['provenance'])
        return result
    return generated


def build(root,slug,out,oracle,allow_unimplemented=False):
    """Re-export one weapon by its source routes; newly built bundles stay off.

    This is the generic conversion hook, not an enable gate. Existing enabled
    bundles survive an identical regeneration; changed data require a fresh
    native/Java end-to-end proof and cannot be packaged in the interim.
    """
    from source_progressive_controls import export as export_controls
    root,out=_project_path(Path(root)),_project_path(Path(out))
    runtime_path=out/'native'/f'{slug}_runtime.json'
    runtime=read(runtime_path);previous=runtime.get('source_progressive')
    evidence=out/'source_control_export'
    try:
        if oracle is None:raise ValueError('Source control export requires the configured original codec oracle')
        report=export_controls(dict(weapons=[dict(root=str(root),weapon=slug)]),oracle,evidence,include_base_only=True)
        row=report['weapons'][0]
        if row['status']!='original_control_curves_exported':
            raise ValueError('Original firing controls unavailable: '+row['status'])
        from source_random_fire_control_runtime import candidate as random_candidate
        random_report,random_admission=random_candidate(root,slug,row,runtime,oracle,{})
        if random_report is not None:
            report=export_controls(dict(weapons=[dict(root=str(root),weapon=slug)]),oracle,evidence,
                                   include_base_only=True,layer_hashes=('8DAF79C2','E4E61EE3'))
            row=report['weapons'][0]
        copy_shared_curves(report,out,namespace_directory=out)
        bundle=compile_one(row,out,directory=out,random_report=random_report,action_inputs=random_admission.get('action_inputs',[]))
        write(evidence/'staged_bundle.json',bundle)
        selected=reconcile(previous,bundle)
        runtime['source_progressive']=selected
        runtime.pop('source_progressive_revalidation_required',None)
        write(runtime_path,runtime)
        result=dict(schema=1,weapon=slug,status='preserved_verified' if selected.get('runtime_enabled') else 'staged_requires_runtime_proof',
            runtime_enabled=bool(selected.get('runtime_enabled')),semantic_sha256=semantic_sha256(selected),
            has_progressive_layers=row['has_progressive_layers'],clips=len(bundle['clips']),plans=len(bundle['plans']),
            bundle=str(evidence/'staged_bundle.json'),random_fire=random_admission,full_dynamic_layer_stack_complete=False)
    except Exception as exc:
        result=dict(schema=1,weapon=slug,status='blocked_source_controls',reason=str(exc),
                    runtime_enabled=bool(previous and previous.get('runtime_enabled')))
        write(evidence/'package_report.json',result)
        # Preserve prior data on failure, while preventing stale installs even
        # when a caller runs direct_package after catching this exception.
        if previous is not None:
            runtime['source_progressive_revalidation_required']=True
            write(runtime_path,runtime)
        elif allow_unimplemented and isinstance(exc,ValueError) and str(exc) in (
                'Unimplemented original progressive source selection/flags',
                'Progressive runtime requires the recovered absolute parameter clock'):
            result['fallback']='Original converted base clips; unsupported progressive source controls remain unbound'
            result['runtime_enabled']=False
            write(evidence/'package_report.json',result)
            return result
        raise
    write(evidence/'package_report.json',result)
    return result


def resource_entries(bundle):
    """Only content-addressed references in this namespace are admissible."""
    for c in bundle.get('clips',[]):
        if (len(c.get('source_sha256',''))!=64 or
                any(x not in '0123456789abcdef' for x in c.get('source_sha256',''))):
            raise ValueError('Invalid source control content hash')
        expected='destiny2_gunpack:native/controls/'+c['source_sha256']+'.json'
        if (c.get('resource')!=expected or len(c.get('resource_sha256',''))!=64 or
                any(x not in '0123456789abcdef' for x in c.get('resource_sha256',''))):
            raise ValueError('Invalid source control resource reference')
        yield c,_project_path(Path('native/controls'))/(c['source_sha256']+'.json')


def resource_copies(runtime,namespace,destination):
    if runtime.get('source_progressive_revalidation_required'):
        raise ValueError('Source control bundle requires regeneration and proof before packaging')
    copies=[]
    seen=set()
    for name in ('source_progressive','source_charge_controls'):
        for c,relative in resource_entries(runtime.get(name,{})):
            source=_project_path(Path(namespace))/relative
            if not source.is_file() or sha(source.read_bytes())!=c['resource_sha256']:
                raise ValueError('Missing or changed owned source control resource: '+str(source))
            if relative not in seen:copies.append((source,_project_path(Path(destination))/relative));seen.add(relative)
    return copies


def stage(source,resources,destination):
    rows=[]
    for row in read(source)['weapons']:
        if row['status']!='original_control_curves_exported':
            rows.append(dict(weapon=row['weapon'],status=row['status']));continue
        bundle=compile_one(row,resources)
        path=destination/(row['weapon']+'.json');write(path,bundle)
        rows.append(dict(weapon=row['weapon'],status='staged',path=str(path),sha256=sha(path.read_bytes()),
                         clips=len(bundle['clips']),plans=len(bundle['plans'])))
    report=dict(schema=2,weapons=rows,runtime_enabled=False)
    write(destination/'report.json',report);return report


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--source',type=Path,required=True);p.add_argument('--output',type=Path,required=True)
    p.add_argument('--resources',type=Path,default=_project_path(Path('src/main/resources')))
    a=p.parse_args();print(stage(a.source,a.resources,a.output)['runtime_enabled'])
