"""Publish explicitly selected bundles only after native/Java and real client proof."""
import argparse
import copy
from pathlib import Path
from source_motion import read,write,sha
from source_progressive_control_runtime import resource_entries,semantic_sha256


def publish(repo,bundles,resources,client_path,native_path,roots,receipt_path):
    repo,bundles,resources=map(Path,(repo,bundles,resources))
    client=read(client_path);native=read(native_path)
    if native.get('passed') is not True:raise ValueError('Native Java comparison has not passed')
    nrows={r['weapon']:r for r in native['weapons']}
    if len({r['weapon'] for r in client})!=len(client):raise ValueError('Duplicate client evidence')
    implementation={str(p.relative_to(repo)):sha(p.read_bytes()) for p in (repo/'src/main/java').rglob('*.java')
        if p.name.startswith(('NativeControl','NativeObjectPose','NativeProgressive','NativeAnimation','NativeSource','ObjectAnimation'))}
    writes=[];receipts=[]
    for row in client:
        slug=row['weapon']
        if (slug not in roots or not row.get('passed') or not row.get('switch_cleared')
            or row.get('confirmed_shots',0)<4 or row.get('half_frames',0)<=0
            or row.get('peak_camera_degrees',0)<=.001 or row.get('once_per_render_checks',0)<=30
            or not nrows.get(slug,{}).get('source_gap_within_half_export_pixel')):
            raise ValueError('Incomplete original control proof for '+slug)
        path=bundles/(slug+'.json');bundle=read(path)
        if sha(path.read_bytes())!=row['bundle_sha256'] or bundle.get('runtime_enabled'):
            raise ValueError('Client did not exercise this staged bundle: '+slug)
        if bundle.get('random_inputs') and (row.get('random_calls')!=row['confirmed_shots'] or row.get('random_half_ads_shots',0)<=0):
            raise ValueError('Missing original random-event timing proof: '+slug)
        receipt=dict(schema=1,source_bundle_sha256=sha(path.read_bytes()),semantic_sha256=semantic_sha256(bundle),
            client_report=str(Path(client_path).resolve()),client_report_sha256=sha(Path(client_path).read_bytes()),
            native_report=str(Path(native_path).resolve()),native_report_sha256=sha(Path(native_path).read_bytes()),
            confirmed_shots=row['confirmed_shots'],half_ads_frames=row['half_frames'],
            scope='native control composition and actual Minecraft playback',
            original_game_visual_equivalence_verified=False,implementation_sha256=implementation)
        targets=[repo/'src/main/resources/assets/destiny2_gunpack/native'/(slug+'_runtime.json')]
        root=Path(roots[slug])
        targets += [p for p in (root/'converted/native'/(slug+'_runtime.json'),root/'converted/first_person/native'/(slug+'_runtime.json')) if p.is_file()]
        if len(targets)<2:raise ValueError('Missing authoring runtime '+slug)
        # This is also an installable authoring pack, not only a source of curve
        # payloads. Leaving its control disabled would undo admission on reinstall.
        source_profile=resources/'assets/destiny2_gunpack/native'/(slug+'_runtime.json')
        if source_profile.is_file() and all(source_profile.resolve()!=p.resolve() for p in targets):
            targets.append(source_profile)
        payloads=[]
        for clip,relative in resource_entries(bundle):
            data=(resources/'assets/destiny2_gunpack'/relative).read_bytes()
            if sha(data)!=clip['resource_sha256']:raise ValueError('Changed native curve '+str(relative))
            payloads.append((relative,data))
        enabled=copy.deepcopy(bundle);enabled.update(runtime_enabled=True,runtime_verification=receipt)
        for target in targets:
            doc=read(target);existing=doc.get('source_progressive')
            if not existing or semantic_sha256(existing)!=semantic_sha256(bundle):
                raise ValueError('Installed profile differs from reviewed profile: '+str(target))
            doc['source_progressive']=enabled;doc.pop('source_progressive_revalidation_required',None)
            writes.append((target,doc,True))
            for relative,data in payloads:
                dst=target.parent.parent/relative
                if dst.exists() and dst.read_bytes()!=data:raise ValueError('Changed published curve '+str(dst))
                writes.append((dst,data,False))
        receipts.append(dict(weapon=slug,**receipt))
    if set(roots)!={r['weapon'] for r in receipts}:raise ValueError('Not every requested weapon passed both paths')
    for index,(target,data,json) in enumerate(writes):
        if json:
            backup=Path(receipt_path).parent/'control-publish-backups'/(target.stem+'-'+sha(target.read_bytes())[:12]+'.json')
            backup.parent.mkdir(parents=True,exist_ok=True)
            if not backup.exists():backup.write_bytes(target.read_bytes())
            write(target,data)
        else:target.parent.mkdir(parents=True,exist_ok=True);target.write_bytes(data)
    write(receipt_path,dict(published=True,weapons=receipts))
    return receipts


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for name in ('repo','bundles','resources','client','native','inventory','receipt'):p.add_argument('--'+name,required=True,type=Path)
    a=p.parse_args();roots={r['weapon']:r['root'] for r in read(a.inventory)['weapons']}
    print('Published',len(publish(a.repo.resolve(),a.bundles,a.resources,a.client,a.native,roots,a.receipt)),'verified weapons')
