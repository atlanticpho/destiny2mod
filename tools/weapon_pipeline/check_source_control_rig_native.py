"""Produce native F61420 fixtures for portable Python and Java evaluators."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,gc
from pathlib import Path
import numpy as np
from source_motion import read,write,sha
from source_activity_layers import ActivityAssets,ActivityComposer
from source_control_rig import schema,evaluate
from source_progressive_controls import rig_document
from decode_latest import LatestRuntime
from check_source_pose_layers_native import create
from check_source_progressive_factorization_native import action_selection
from inspect_clips import inspect
from decode_action_selectors import fnv
from player_motion import conditional_choices


def run(inventory,output):
    oracle=_project_path(Path('E:/A1/fallen/blockbench_native_animation/recipe'));out=_project_path(Path(output));out.mkdir(parents=True,exist_ok=True)
    fixtures=[];weapons=[];cache={};maximum=0.
    for item in read(inventory)['weapons']:
        a=ActivityAssets(_project_path(Path(item['root'])));d=a.discovery;r=d['control']['tag'];sk=d['skeleton']['tag']
        rb,sb=a.load(r),a.load(sk);key=sha(rb+sb)
        if key in cache:
            weapons.append(dict(weapon=item['weapon'],fixture_index=cache[key]));continue
        cache[key]=len(fixtures);weapons.append(dict(weapon=item['weapon'],fixture_index=cache[key]))
        rt=LatestRuntime(a.root/'source/player_motion',r,sk,oracle);s=schema(rb,sb)
        pairs=[('rest',rt.rest.copy())];rng=np.random.default_rng(71)
        for j in range(16):
            c=rt.rest.copy();c[:,:4]+=rng.normal(0,.2,(rt.count,4))
            c[:,4:7]+=rng.normal(0,.05,(rt.count,3));c[:,7]*=rng.uniform(.75,1.25,rt.count)
            pairs.append((f'perturbed_source_controls_{j}',c))
        # Selected original base and progressive source samples exercise true
        # source controls, including sparse prefix handling in the compositor.
        plans=[]
        for action in ('fire','iron_sight_fire'):
            rows=[r for r in a.selectors['actions'] if r['action_hash']==fnv(action)]
            for row in rows:
                for variant in conditional_choices(row,a.fixed,a.registry):
                    if variant.get('choices') is None:raise ValueError('Unresolved original action predicate')
                    for c in variant['choices']:
                        plans.append(a.plan(action,c['bank_row'],{**a.fixed,**variant['runtime_conditions']}))
        tags={p['clip'] for p in plans}
        for p in plans:
            tags.update(l['selected_node']['clip'] for l in p['layers'] if l['name_hash']=='8DAF79C2' and l['status']=='resolved')
        source={t:a.load(t) for t in tags};stack=create(rt,rb,source)
        for t,raw in source.items():
            for phase in (0.,.25,.5,.75,1.):
                stack.begin();stack.append(0,1.,[(t,(inspect(raw,t)['frames']-1)*phase,1.)]);stack.finalize()
                pairs.append((f'original_{t}_{phase}',stack.evaluate()))
        if item['weapon']=='weapon_531591352':
            # These snapshots came from the recovered parameter scheduler and
            # ADS producer with explicit 0/.5/1 scope inputs. Re-execute each
            # complete original layer stack, including repeated shot history.
            full=read('build/ads-fire-live-blend-20261006/activity-layers/source-dispatched-stack.json')
            alltags={s['source'] for e in full['experiments'] for row in e['selected']
                     for layer in row['stack']['layers'] for s in layer['sources']}
            del stack,rt;gc.collect()
            rt=LatestRuntime(a.root/'source/player_motion',r,sk,oracle)
            stack=create(rt,rb,{t:a.load(t) for t in alltags})
            ActivityComposer(a,stack,None,None,{})
            for experiment in full['experiments']:
                for selected in experiment['selected']:
                    stack.begin()
                    for layer in selected['stack']['layers']:
                        weights=[];remaining=1.
                        for source in reversed(layer['sources']):
                            alpha=source['sequential_alpha'];weights.append(alpha*remaining);remaining*=1-alpha
                        stack.append(layer['id'],layer['weight'],[(s['source'],s['frame_time'],w)
                            for s,w in zip(layer['sources'],reversed(weights))])
                    stack.finalize()
                    pairs.append((f'original_full_stack_scope{experiment["aim_weight_fixture"]}_frame{selected["frame"]}',stack.evaluate()))
        samples=[];errors=[]
        for label,c in pairs:
            expected=rt.evaluate(c);actual=evaluate(s,c);error=float(np.max(abs(actual-expected)))
            maximum=max(maximum,error);errors.append(error)
            samples.append(dict(label=label,controls=c.tolist(),expected_object_poses=expected.tolist()))
        if max(errors)>3e-6:raise ValueError(f'Portable native mismatch {r}: {max(errors)}')
        fixtures.append(dict(rig=rig_document(rt,rb,sb),samples=samples,python_max_abs_error=max(errors)))
        print(r,len(samples),max(errors),flush=True)
        del rt,stack;gc.collect()
    fixture=dict(schema=1,native_function='0x140F61420',weapons=weapons,fixtures=fixtures,
        source_evaluator_sha256=sha(_project_path(Path(__file__)).with_name('source_control_rig.py').read_bytes()),
        tested_modes=dict(operation=[0],reference=[0,2,3],propagation=[-1,0]),
        max_abs_error=maximum,fixture_samples=sum(len(f['samples']) for f in fixtures))
    write(out/'fixtures.json',fixture)
    write(out/'python-result.json',{k:v for k,v in fixture.items() if k!='fixtures'})
    print(len(weapons),len(fixtures),fixture['fixture_samples'],maximum,flush=True)
    return fixture


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('--inventory',default='build/weapon-recoil-all-20261005/inventory-verification.json')
    p.add_argument('--output',default='build/ads-native-fire-20261006/portable-rig');a=p.parse_args();run(a.inventory,a.output)
