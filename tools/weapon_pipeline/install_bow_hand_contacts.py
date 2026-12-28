"""Install only the audited bow hand channels and mapping contract.

Source roots, original packs and installed assets are updated in one receipt.
Other animation channels and concurrent precision repairs are preserved exactly.
"""
import argparse,copy,json
from pathlib import Path
from source_motion import read,write,sha
from runtime_animation_provenance import synchronize


def install(summary,stage,resources,output):
    rows=[];changes={};runtime_native_paths={};output=Path(output);resources=Path(resources);stage=Path(stage)
    def change(path,data,kind):
        path=path.resolve()
        if not path.exists():raise ValueError('Missing owned installation target: '+str(path))
        if path in changes and changes[path][1]!=data:raise ValueError('Conflicting merged target')
        changes[path]=(sha(path.read_bytes()),data,kind)
    for item in read(summary)['weapons']:
        root=Path(item['root']);slug=item['weapon'];staged=stage/slug
        evidence=read(staged/'hand-contact-audit.json')
        if evidence['max_after_contact_error_pixels']>1e-6 or evidence['max_after_axis_error_degrees']>1e-4:
            raise ValueError('Unaccepted source hand adapter')
        rig=read(staged/'rig.json');source=read(staged/'animations'/f'{slug}_native.animation.json')
        oldrig=read(root/'converted/first_person/rig.json');newrig=copy.deepcopy(oldrig);newrig['hands']=rig['hands']
        if {k:v for k,v in newrig.items() if k!='hands'}!={k:v for k,v in rig.items() if k!='hands'}:
            raise ValueError('Staged rig source/camera contract changed')
        change(root/'converted/first_person/rig.json',newrig,'hand_mapping')
        report=read(root/'direct_export_report.json')
        bases=list(dict.fromkeys([resources,root/'resourcepack',Path(report['resource_folder'])]))
        assets=[b/'assets/destiny2_gunpack' for b in bases]+[root/'converted/first_person']
        for asset in assets:
            runtime_path=asset/'native'/f'{slug}_runtime.json';runtime=read(runtime_path);before=copy.deepcopy(runtime)
            bundle=runtime['source_charge_controls'];bundle['weapon_rig']['hands']=rig['hands']
            bundle['provenance']['weapon_rig_sha256']=sha((json.dumps(bundle['weapon_rig'],ensure_ascii=False,indent=2)+'\n').encode())
            bundle['provenance']['hand_contact_policy']='authored bind hand-contact offset transformed by its own animated wrist; weapon attachment animation is not a physical palm'
            expected=copy.deepcopy(before);expected['source_charge_controls']=copy.deepcopy(bundle)
            assert expected==runtime
            for filename in (f'{slug}.animation.json',f'{slug}_native.animation.json'):
                path=asset/'animations'/filename
                if not path.exists():continue
                animation=read(path);previous=copy.deepcopy(animation);count=0
                for name,track in animation['animations'].items():
                    if name not in source['animations']:continue
                    for hand in rig['hands']:track['bones'][hand]=copy.deepcopy(source['animations'][name]['bones'][hand])
                    count+=1
                if count!=len(source['animations']):raise ValueError('Native clip inventory changed: '+str(path))
                for name,track in animation['animations'].items():
                    old=previous['animations'][name]
                    assert {k:v for k,v in track.items() if k!='bones'}=={k:v for k,v in old.items() if k!='bones'}
                    assert {k:v for k,v in track['bones'].items() if k not in rig['hands']}=={k:v for k,v in old['bones'].items() if k not in rig['hands']}
                change(path,animation,'arm_channels_only')
            native_path=(asset/'animations'/f'{slug}_native.animation.json').resolve()
            if native_path not in changes:raise ValueError('Missing native animation for runtime provenance: '+str(native_path))
            # Insert metadata after its animation so the hash uses actual on-disk
            # bytes, including platform newline handling and each copy's content.
            change(runtime_path,runtime,'charge_hand_mapping')
            runtime_native_paths[runtime_path.resolve()]=native_path
        rows.append(dict(weapon=slug,clips=len(source['animations']),audit=evidence))
    # All source/targets are staged before any mutation; reject concurrent writes.
    for path,(digest,_,_) in changes.items():
        if sha(path.read_bytes())!=digest:raise ValueError('Installation target changed during staging: '+str(path))
    files=[]
    for index,(path,(digest,data,kind)) in enumerate(changes.items()):
        backup=output/'before'/f'{index:03d}-{path.name}'
        backup.parent.mkdir(parents=True,exist_ok=True);backup.write_bytes(path.read_bytes())
        if sha(backup.read_bytes())!=digest:raise AssertionError('Backup SHA mismatch')
        provenance=synchronize(data,runtime_native_paths[path]) if path in runtime_native_paths else None
        write(path,data)
        row=dict(path=str(path),kind=kind,before_sha256=digest,after_sha256=sha(path.read_bytes()),backup=str(backup.resolve()))
        if provenance is not None:row['animation_provenance']=provenance
        files.append(row)
    for path,native_path in runtime_native_paths.items():
        if read(path)['animation_sha256']!=sha(native_path.read_bytes()):raise AssertionError('Installed native animation provenance mismatch: '+str(path))
    receipt=dict(weapons=rows,files=files,non_hand_animation_channels_unchanged=True,
        geometry_modified=False,source_clips_modified=False,bb_modified=False,
        each_runtime_matches_its_written_native_animation=True)
    write(output/'installation-receipt.json',receipt)
    print('BOW_HAND_CONTACT_INSTALL',len(rows),len(files))
    return receipt


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--summary',required=True,type=Path)
    p.add_argument('--stage',required=True,type=Path);p.add_argument('--resources',required=True,type=Path);p.add_argument('--output',required=True,type=Path)
    a=p.parse_args();install(a.summary,a.stage,a.resources,a.output)
