"""Bind decoded latest material expressions and gameplay to the owned native spin input.

No image recolouring or weapon template: only the owned BF74EA1A dependency
may change from a neutral constant to the recovered source producer. MC supplies
firing eligibility; native float math supplies its clock and rate mapping.
"""
import argparse
from pathlib import Path
from source_motion import read,write
from source_object_channels import compile_runtime
from source_lens_runtime import refresh_object_binding_metadata


def install(root,slug,destination=None,data_destination=None):
    root=Path(root);destination=Path(destination) if destination else None
    from source_spin_inputs import native_profile
    spin=native_profile(root)
    if spin is None:return None
    gun_path=root/'converted/first_person/data/guns'/(slug+'_data.json');gun=read(gun_path)
    if not gun.get('source_spin_up'):raise ValueError('Native spin cap has no authorized source provenance')
    gun['source_spin_up_native']=spin
    gun['spin_up']=dict(time=spin['rise_seconds'],base_rpm=round(spin['base_rate_per_second']*60))
    write(gun_path,gun)
    if data_destination:write(Path(data_destination)/(slug+'_data.json'),gun)
    # The source clock consumes barrel phase1. Export the owned phase providers
    # with the producer, rather than assuming another weapon installed them.
    from export_material_firing_inputs import export as export_firing
    firing_path=root/'converted/first_person/native_material_firing'/(slug+'.json')
    firing=export_firing(root,gun_path,firing_path)
    report=read(root/'converted/source_lens_runtime.json')
    graph,gaps=compile_runtime(root,report['layers'],report['proof'])
    if not graph or not graph.get('spin_input'):raise ValueError('No owned material spin dependency with an actual MC producer')
    bindings=refresh_object_binding_metadata(report['layers'],report['proof'],report['gaps'],graph)
    bound=[r for r in bindings if 'BF74EA1A' in r['channels']]
    if not bound:raise ValueError('Original source material does not consume spin fraction')
    report['object_graph']=graph;report['adapter']['material_object_inputs']=bindings
    report['gaps'].extend(gaps);report['spin_input']=graph['spin_input']
    write(root/'converted/source_lens_runtime.json',report)
    path=root/'converted/first_person/native'/(slug+'_lens.json');profile=read(path)
    profile['layers']=report['layers'];profile['object_graph']=graph;profile['adapter']=report['adapter']
    write(path,profile)
    if destination:
        write(destination/'native'/path.name,profile)
        # CommonAssetsManager consumes the assets-side GunData. The datapack
        # duplicate must carry the same bytes for common/network consumers.
        write(destination/'data/guns'/(slug+'_data.json'),gun)
        write(destination/'native_material_firing'/firing_path.name,read(firing_path))
    result=dict(bound_materials=bound,source_spin_input=graph['spin_input'],source_firing_input=firing,original_tfx_expressions=True,
        image_or_geometry_changes=False,game_acceptance=False)
    write(root/'converted/source_spin_materials.json',result)
    return result


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('root',type=Path)
    parser.add_argument('--weapon',required=True);parser.add_argument('--destination',type=Path,required=True)
    parser.add_argument('--data-destination',type=Path)
    parser.add_argument('--report',type=Path);args=parser.parse_args()
    result=install(args.root,args.weapon,args.destination,args.data_destination)
    if args.report:write(args.report,result)
    print(dict(bound_materials=len(result['bound_materials']),original_tfx_expressions=True))
