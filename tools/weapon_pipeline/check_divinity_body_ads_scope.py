"""Compile the admitted Divinity body input from its owned selected-art route.

No model, shader, legacy pose/NPZ export, native game callback, or MC client is
run. This proves source/data closure, not Judgment or prism activation.
"""
import argparse
import hashlib
from pathlib import Path
from source_motion import write
from source_material_object_scope import source_objects, resolve


def run(root, out):
    root=Path(root);out=Path(out);out.mkdir(parents=True,exist_ok=True)
    objects,selection=source_objects(root)
    graph=resolve(objects,'80D0E8D5',{'64590948'},selection)
    actual=[(p['component'],[(c['index'],c['hash']) for c in p['channels']]) for p in graph['objects']]
    expected=[('80CEC379',[(94,'64590948'),(145,'79FD498A')]),('80CF2998',[(0,'64590948')])]
    if actual!=expected:raise AssertionError('Current owned source route changed')
    channel=graph['objects'][0]['channels'][0]
    if channel['expression']!={'op':'input','kind':'object_channel','key':'79FD498A'}:raise AssertionError('Original expression changed')
    interpolation=channel['interpolation']
    if (interpolation['schema'],interpolation['mode'],interpolation['rise'],interpolation['fall'],interpolation['initial'])!=('808095B9',2,8.0,2.5,[0.]*4):raise AssertionError('Original interpolation changed')
    unresolved=[]
    for obj in objects:
        if '9F03B41A' not in obj['channels']:continue
        try:resolve(objects,obj['owner'],{'9F03B41A'},selection)
        except ValueError as error:unresolved.append(dict(object=obj['id'],reason=str(error)))
        else:raise AssertionError('Prism provider needs new review')
    if not unresolved:raise AssertionError('Missing original prism consumer')
    scope_path=out/'divinity-body-ads-scope.json';write(scope_path,graph)
    source_paths=[root/'source/raw'/(p['component']+'.bin') for p in graph['objects']]
    source_paths.append(root/'source/raw/80D0E8D5.bin')
    receipt=dict(status='source_scope_compiled',source_root=str(root.resolve()),
        inputs=[dict(path=str(p.resolve()),sha256=hashlib.sha256(p.read_bytes()).hexdigest())for p in source_paths],
        output=dict(path=str(scope_path.resolve()),sha256=hashlib.sha256(scope_path.read_bytes()).hexdigest()),
        actual_owned_route=actual,original_interpolation=interpolation,
        host_adapter='Existing MC fractional ADS only at original parent 5F6317D5:43A361CE -> 79FD498A. Original default-namespace output and smoothing retained.',
        actual_native_parent_handles_recovered=False,prism_9F03B41A=unresolved,Judgment_world_fx_recovered=False,
        client_visual_validation=False,production_resource_written=False)
    write(out/'body-ads-source-receipt.json',receipt)
    print('DIVINITY_BODY_ADS_SCOPE source route compiled; 9F03 and Judgment remain OPEN')
    return receipt


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--root',type=Path,required=True);p.add_argument('--out',type=Path,required=True)
    a=p.parse_args();run(a.root,a.out)
