"""End-to-end fixtures: original compositor, original rig and Python mapper.

Layer drivers/weights are explicit operator probes, not guessed gameplay inputs.
The original compositor receives only already-decoded values (and the recorded
MC basis adapter); its own masks, accumulation, interpolation and ordering run.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import gc
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation,Slerp
from source_motion import read,write
from source_activity_layers import ActivityAssets
from decode_latest import LatestRuntime
from check_source_pose_layers_native import create
from check_source_control_compositor_native import decode,expand_native_budget
from source_control_native_injection import evaluate_injected
from inspect_clips import inspect
from complete_mountaintop_motion import control_matrices
from export_animations import local_channels,JSON_REFLECTION,RUNTIME_BASIS


def run(inventory_path=None,bundle_folder=None,output_folder=None,edge_scopes=False):
    folder=_project_path(Path('build/ads-native-fire-20261006'));out=_project_path(Path(output_folder or folder/'control-player-audit'));out.mkdir(exist_ok=True)
    inventory={w['weapon']:w for w in read(inventory_path or folder/'progressive-controls/summary.json')['weapons'] if w['status']=='original_control_curves_exported'}
    summary=[]
    for slug,item in inventory.items():
        bundle=read(_project_path(Path(bundle_folder or folder/'progressive-control-runtime'))/f'{slug}.json');a=ActivityAssets(_project_path(Path(item['root'])));d=a.discovery
        rt=LatestRuntime(a.root/'source/player_motion',d['control']['tag'],d['skeleton']['tag'],_project_path(Path('E:/A1/fallen/blockbench_native_animation/recipe')))
        expand_native_budget(rt);rig=bundle['weapon_rig'];basis=np.asarray(bundle['ads_reference_matrices'])
        clip_rows={c['tag']:c for c in item['clips']};raw={t:a.load(t) for t in clip_rows};headers={t:inspect(b,t) for t,b in raw.items()}
        hip=next(p for p in bundle['plans'] if p['action']=='fire');ads=next(p for p in bundle['plans'] if p['action']=='iron_sight_fire')
        action_curves={(r['action'],r['clip'],r['parameter']):r for r in bundle.get('action_inputs',[])}
        action_decoder=None
        if action_curves:
            from source_action_channels import ActionChannelDecoder,describe
            from source_action_scalar_runtime import validate
            from native_original_oracle import OriginalOracle
            action_decoder=ActionChannelDecoder(OriginalOracle())
            for row in action_curves.values():validate(a,row)
        aliases={'hip':hip['base_clip'],'ads':ads['base_clip']}
        for name,p in [('hip',hip),('ads',ads)]:
            for layer in p['layers']:aliases[f'{name}:{layer["id"]}']=layer['clip']
        stack=create(rt,a.load(d['control']['tag']),{alias:raw[tag] for alias,tag in aliases.items()})
        cache={};cases=[]
        def source(alias,phase):
            key=(alias,phase)
            if key in cache:return cache[key]
            tag=aliases[alias];h=headers[tag];v=decode(rt,raw[tag],h,phase)
            values=np.asarray(v['controls'],dtype='<f4');prefix=clip_rows[tag]['accepted_controls']
            if alias.startswith('ads') and len(basis):
                count=min(prefix,len(basis))
                if h['composition_mode_raw']==0:
                    # The inspected base clips cover all accepted components.
                    for ids in v['masks']:
                        if not set(range(prefix)).issubset(ids):raise ValueError('ABS adapter needs mapped sparse-default semantics')
                    matrices=basis[:count]@control_matrices(values[:count])
                    sizes=np.linalg.norm(matrices[:,:3,:3],axis=1)
                    values[:count,:4]=Rotation.from_matrix(matrices[:,:3,:3]/sizes[:,None,:]).as_quat()
                    values[:count,4:7]=matrices[:,:3,3];values[:count,7]=sizes[:,0]
                else:
                    for i in v['masks'][2]:
                        if i<count:values[i,4:7]=basis[i,:3,:3]@values[i,4:7]
            cache[key]=values;return values
        def compose(layers,values):
            stack.begin()
            for lid,sources in layers:
                sources=[s for s in sources if s[2]>.0001]
                if not sources:continue
                total=sum(s[2] for s in sources)
                stack.append(lid,min(1.,total),[(alias,phase*(headers[aliases[alias]]['frames']-1),weight/total)
                                              for alias,phase,weight in sources])
            stack.finalize();c,e=evaluate_injected(stack,values)
            channels,_,_=local_channels(np.array([rt.evaluate(c)]),rt.skeleton_rows,rig,2)
            return channels
        def matrices(channels):
            result={};rests={}
            for bone in rig['source']:
                p=bone['parent'];origin=np.asarray(bone['position'])-(np.asarray(rig['source'][p]['position']) if p!=-1 else 0)
                rests[rig['bone_names'][str(bone['index'])]]=RUNTIME_BASIS@origin*rig.get('units_per_metre',16)
            for name,hand in rig.get('hands',{}).items():rests[name]=JSON_REFLECTION@hand['rest_pivot_pixels']
            for name,c in channels.items():
                q=Rotation.from_euler('xyz',c['rotation'][0],degrees=True)
                m=np.eye(4);m[:3,:3]=q.as_matrix()*c['scale'][0];m[:3,3]=rests[name]+JSON_REFLECTION@c['position'][0]
                result[name]=dict(matrix=m,rest=rests[name],position=np.asarray(c['position'][0]),rotation=q,scale=np.asarray(c['scale'][0]))
            return result
        for phase in ((0.,.04,.08,.16,.5,1.) if action_curves else (0.,.5,1.)):
            values={'hip':source('hip',phase),'ads':source('ads',phase)}
            pure={key:matrices(compose([(0,[(key,phase,1.)])],{key:values[key]})) for key in ('hip','ads')}
            for scope in ((0.,.00005,.5,.99995,1.) if edge_scopes else (0.,.5,1.)):
                for weight_probe,driver in (((.65,0.),(.65,.5),(.65,1.),(0.,0.)) if hip['layers'] or ads['layers'] else ((0.,0.),)):
                    parameters={};layers={};samples=dict(values)
                    for name,p,activity in [('hip',hip,1-scope),('ads',ads,scope)]:
                        for layer in p['layers']:
                            action_curve=action_curves.get((p['action'],p['base_clip'],layer['weight_parameter']))
                            if layer['weight_parameter'] is not None and action_curve is None:parameters[layer['weight_parameter']]=weight_probe
                            parameters[layer['clock']['parameter']]=driver
                            weight=layer['literal_weight'] if layer['weight_mode']==1 else weight_probe
                            if action_curve is not None:
                                # Execute the actual action-local lookup for expected
                                # composition, independent of the exported scalar array.
                                blob=raw[p['base_clip']]
                                weight=action_decoder.lookup(blob,describe(blob,p['base_clip']),action_curve['input_hash'],phase)[0]
                            alias=f'{name}:{layer["id"]}';samples[alias]=source(alias,driver)
                            layers.setdefault(layer['id'],[]).append((alias,driver,weight*activity))
                    base=[(0,[('hip',phase,1-scope),('ads',phase,scope)])]
                    before=matrices(compose(base,samples));after=matrices(compose(base+sorted(layers.items()),samples))
                    bones={}
                    for name,b in before.items():
                        h,ad=pure['hip'][name],pure['ads'][name]
                        q=Slerp([0,1],Rotation.from_quat([h['rotation'].as_quat(),ad['rotation'].as_quat()]))(scope)
                        current_p=(1-scope)*h['position']+scope*ad['position'];current_s=(1-scope)*h['scale']+scope*ad['scale']
                        actual=np.eye(4);actual[:3,:3]=q.as_matrix()*current_s;actual[:3,3]=b['rest']+JSON_REFLECTION@current_p
                        native_delta=np.linalg.inv(b['matrix'])@after[name]['matrix']
                        delta=np.linalg.inv(actual)@after[name]['matrix'];predicted=actual@delta
                        bones[name]=dict(delta=delta.tolist(),expected_full=after[name]['matrix'].tolist(),rest=b['rest'].tolist(),
                            native_composed_baseline=b['matrix'].tolist(),native_layer_delta=native_delta.tolist(),
                            expected_applied=predicted.tolist(),current_channels=[(current_p/16).tolist(),q.as_quat().tolist(),current_s.tolist()],
                            source_baseline_gap_model_units=float(np.linalg.norm(actual[:3,3]-b['matrix'][:3,3])),
                            corrected_full_gap_model_units=float(np.linalg.norm(predicted[:3,3]-after[name]['matrix'][:3,3])))
                    cases.append(dict(phase=phase,scope=scope,driver=driver,weight_probe=weight_probe,parameters=parameters,bones=bones))
        if action_curves:
            # Interleave frozen old-shot phases with new-shot phases. An action
            # channel accidentally cached globally would depend on call order.
            cases=cases+list(reversed(cases))
        resources={c['resource']:read(clip_rows[c['tag']]['path']) for c in bundle['clips']}
        output=out/f'{slug}.json';write(output,dict(schema=2,weapon=slug,bundle=bundle,resources=resources,
            hip_clip=hip['base_clip'],ads_clip=ads['base_clip'],cases=cases,
            compositor_original_executed=True,codec_values_injected=True,rig_original_executed=True,
            action_inputs_native_lookup_executed=bool(action_curves),
            action_inputs_excluded_from_global_provider=bool(action_curves),
            action_context_phase_order_replayed=bool(action_curves),
            parameter_values_are_explicit_operator_probes=True,python_exporter_unrounded=True,
            correction_baseline='separately mapped HIP/ADS bones blended as MC channels; target is original composed controls then native FK'))
        gap=max(b['corrected_full_gap_model_units'] for c in cases for b in c['bones'].values())
        summary.append(dict(weapon=slug,fixture=str(output),cases=len(cases),max_corrected_full_gap_model_units=gap))
        write(out/'summary.json',dict(weapons=summary,complete=False));print(slug,len(cases),gap,flush=True)
        del stack,rt;gc.collect()
    write(out/'summary.json',dict(weapons=summary,complete=True));return summary


if __name__=='__main__':
    import argparse
    parser=argparse.ArgumentParser();parser.add_argument('--inventory');parser.add_argument('--bundles');parser.add_argument('--output');parser.add_argument('--edge-scopes',action='store_true')
    args=parser.parse_args();run(args.inventory,args.bundles,args.output,args.edge_scopes)
