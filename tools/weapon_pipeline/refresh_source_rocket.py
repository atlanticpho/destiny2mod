"""Refresh decoded rocket policy/owned object bindings without re-baking geometry.

Cached source packages must not silently keep an older, incomplete rocket policy.
Only current output folders explicitly selected by the caller are synchronized.
"""
import argparse
from pathlib import Path
from source_motion import read, write, sha
from source_rocket_tracking import compile_profile
from source_object_channels import compile_runtime


def refresh(root, destinations=()):
    root=Path(root);item=read(root/'api_inventory.json');slug=f"weapon_{item['hash']}"
    fp=root/'converted/first_person';data_path=fp/'data/guns'/f'{slug}_data.json'
    data=read(data_path);tracking=compile_profile(item,data.get('source_rocket_volley'),root)
    if tracking is None:raise ValueError('No selected native multitarget rocket intrinsic')
    data['source_rocket_tracking']=tracking;write(data_path,data)
    gameplay_path=root/'converted/source_gameplay.json';gameplay=read(gameplay_path)
    gameplay['rocket_tracking']=tracking
    gameplay['installed_fields']=list(dict.fromkeys([*gameplay.get('installed_fields',[]),'source_rocket_tracking']))
    write(gameplay_path,gameplay)
    lens=read(root/'converted/source_lens_runtime.json')
    graph,gaps=compile_runtime(root,lens['layers'],lens['proof'])
    if graph is None or '1067404C' not in {c['hash'] for c in graph['channels']}:
        raise ValueError('Latest owned native targeting graph did not bind')
    lens['object_graph']=graph;lens['rocket_refresh_gaps']=gaps
    write(root/'converted/source_lens_runtime.json',lens)
    native_path=fp/'native'/f'{slug}_lens.json';native=read(native_path)
    native['layers']=lens['layers'];native['object_graph']=graph;write(native_path,native)
    from source_material_firing import export_for_graph
    firing=export_for_graph(root,slug,data_path,graph)
    if firing is None:raise ValueError('Owned rocket graph lacks its original firing-phase consumer')
    firing_profile=read(fp/'native_material_firing'/f'{slug}.json')
    changed=[]
    for destination in destinations:
        destination=Path(destination)
        for relative,payload in [
            (f'assets/destiny2_gunpack/data/guns/{slug}_data.json',data),
            (f'data/destiny2_gunpack/data/guns/{slug}_data.json',data),
            (f'assets/destiny2_gunpack/native_material_firing/{slug}.json',firing_profile),
            (f'assets/destiny2_gunpack/native/{slug}_lens.json',native)]:
            output=destination/relative;write(output,payload);changed.append(dict(path=str(output),sha256=sha(output.read_bytes())))
    report=dict(schema=1,inventory_hash=item['hash'],tracking=tracking,graph_adapter=graph['adapter'],
        source_material_firing=firing,graphs_original=True,source_scope_camera_modified=False,files=changed,
        remaining=tracking['remaining'],game_acceptance=False)
    write(root/'converted/source_rocket_refresh.json',report)
    direct_path=root/'direct_export_report.json'
    if direct_path.exists():
        direct=read(direct_path);selected=Path(direct['resource_folder']).resolve()
        if any(Path(p).resolve()==selected for p in destinations):
            for relative in direct.get('files',{}):
                if relative.endswith((f'{slug}_data.json',f'{slug}_lens.json',f'native_material_firing/{slug}.json')):
                    direct['files'][relative]=sha((selected/relative).read_bytes())
            relative=f'assets/destiny2_gunpack/native_material_firing/{slug}.json'
            direct.setdefault('files',{})[relative]=sha((selected/relative).read_bytes())
            direct['rocket_refresh']=report
            write(direct_path,direct)
    return report


if __name__=='__main__':
    parser=argparse.ArgumentParser();parser.add_argument('root',type=Path)
    parser.add_argument('--destination',type=Path,action='append',default=[])
    args=parser.parse_args();result=refresh(args.root,args.destination)
    print({'inventory_hash':result['inventory_hash'],'files':len(result['files']),
            'tracking':True,'targeting_graph':True,'native_enum_verified':True})
