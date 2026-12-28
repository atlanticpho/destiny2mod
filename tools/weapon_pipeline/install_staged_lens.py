"""Install only compiled optical profiles and their recursively owned texture closure."""
from pathlib import Path
import sys
ROOT=Path(__file__).resolve().parents[2];sys.path.insert(0,str(ROOT/'tools/weapon_pipeline'))
from source_motion import read,write,sha
from shared_textures import install_references
from direct_package import lens_texture_references,validate

def install(root,output):
    root=Path(root);report=read(root/'direct_export_report.json')
    slug=report.get('weapon') or report.get('slug')
    if not slug:
        profile_files=list((root/'converted/first_person/native').glob('weapon_*_lens.json'))
        if len(profile_files)!=1:raise ValueError('Unique staged lens profile required')
        slug=profile_files[0].stem.removesuffix('_lens')
    ident=int(slug.removeprefix('weapon_'));output=Path(output);output.mkdir(parents=True,exist_ok=True)
    report=read(root/'direct_export_report.json');profile=read(root/'converted/first_person/native'/f'{slug}_lens.json');runtime=read(root/'converted/source_lens_runtime.json')
    refs=list(lens_texture_references(profile));relative=f'assets/destiny2_gunpack/native/{slug}_lens.json'
    geo_relative=f'geo_models/gun/{slug}_geo.json'
    converted_geo=root/'converted/first_person'/geo_relative
    installed_geo=ROOT/'src/main/resources/assets/destiny2_gunpack'/geo_relative
    # Reject a stale UV/geometry binding instead of replacing the user's model.
    if sha(converted_geo.read_bytes())!=sha(installed_geo.read_bytes()):
        raise ValueError('Staged lens mesh/UV resource differs from installed source model')
    protected_paths=[installed_geo,converted_geo,*list((ROOT/'src/main/resources/assets/destiny2_gunpack/animations').glob(slug+'*.json'))]
    protected={str(p):sha(p.read_bytes()) for p in protected_paths}
    for base in dict.fromkeys([ROOT/'src/main/resources',root/'resourcepack',Path(report['resource_folder'])]):
        target=base/relative
        if target.exists():
            backup=output/'before'/sha(str(base).encode())[:12]/Path(relative).name
            if not backup.exists():backup.parent.mkdir(parents=True,exist_ok=True);backup.write_bytes(target.read_bytes())
        write(target,profile)
        install_references([r for r in refs if r['texture'].startswith('destiny2_shared:')],Path(read(root/'converted/source_lens_assets.json')['shared_root']),base)
    report['files'][relative]=sha((ROOT/'src/main/resources'/relative).read_bytes())
    for ref in refs:
        ns,path=ref['texture'].split(':');key=f'assets/{ns}/textures/{path}.png'
        report['files'][key]=sha((ROOT/'src/main/resources'/key).read_bytes())
    report['source_lens_runtime']=runtime
    report.setdefault('visual_readiness',{}).update(partial_lens_runtime=bool(profile['layers']),source_lens_layers=len(profile['layers']))
    write(root/'direct_export_report.json',report)
    package=root/'converted/source_weapon_package.json'
    if package.exists():
        data=read(package);data['source_lens_runtime']=runtime;data['visual_readiness'].update(report['visual_readiness']);write(package,data)
    assert all(sha(Path(k).read_bytes())==v for k,v in protected.items())
    checked=validate(Path(report['resource_folder']),slug)
    result=dict(inventory=ident,layers=[dict(material=l['material'],variant=l.get('gear_variant'),body_views=l.get('body_views',False))for l in profile['layers']],references=len(refs),errors=checked['errors'],protected=protected,remaining=runtime['gaps'])
    write(output/f'install-{ident}.json',result);print(ident,len(profile['layers']),checked['errors'])
    if checked['errors']:raise ValueError('Installed optical resource closure incomplete')

if __name__=='__main__':
    import argparse
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--root',type=Path,required=True);p.add_argument('--output',type=Path,required=True)
    a=p.parse_args();install(a.root,a.output)
