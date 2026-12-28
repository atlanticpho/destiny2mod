"""Resolve the actor-owned fp_camera socket; do not substitute b_utility.

Consumes typed Charm search/extraction results. A name hit alone is insufficient:
the socket component and skeleton must belong to the same actor entity. This
module describes the authored provider default, not execution of its overrides.
"""
import argparse
import struct
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation
from source_motion import read,write,sha,component_body,skeleton_rows
from inspect_clips import array
from decode_action_selectors import fnv
from export_animations import transform


def local_camera(binding):
    """D5D4F6 reads result.row->local, NOT result.computed_world.

    A1E983 writes the selected row pointer to result+0; its computed parent
    transform is separately at result+0x10. The first-person pose consumer
    dereferences the pointer before reading +0x10/+0x20. Focus (129341B)
    instead reads the computed result directly. Do not animate this local
    first-person camera with the weapon animation's similarly named root.
    """
    if binding.get('name_hash') != fnv('fp_camera') or not binding.get('provider_default_verified') or not binding.get('actors'):
        raise ValueError('Unverified actor camera binding')
    m=np.asarray(binding['local_matrix'],dtype=float)
    if m.shape!=(4,4) or not np.isfinite(m).all() or not np.allclose(m[3],[0,0,0,1]):
        raise ValueError('Invalid actor camera local matrix')
    if not np.allclose(m[:3,:3].T@m[:3,:3],np.eye(3),atol=1e-5):
        raise ValueError('Non-rigid actor camera default')
    return m


def sampling_camera(pose,rig,camera_index):
    if camera_index is None:return np.eye(4)
    if rig.get('actor_camera'):
        return local_camera(rig['actor_camera'])
    a=pose[camera_index]
    return transform(a[:4],a[4:7],a[7])


def load_binding(root):
    path=Path(root)/'source/player_motion/actor_camera_binding.json'
    if not path.exists():return None
    binding=read(path);local_camera(binding)
    return binding


def ensure_binding(root,game,charm,powershell):
    """Find the shared actor socket once per package snapshot, not per gun ID.

    New package sets get a fresh named-reference search and typed ownership
    check. The disk cache contains source evidence, not an unconditional camera
    constant copied from a different Destiny version.
    """
    import hashlib,os,subprocess
    from source_motion import HERE
    game=Path(game);packages=game/'packages'
    def package_signature():
        files=sorted(packages.glob('*.pkg'))
        if not files:raise ValueError('No source game packages for actor camera')
        return hashlib.sha256('\n'.join(f'{p.name}:{p.stat().st_size}:{p.stat().st_mtime_ns}'
            for p in files).encode()).hexdigest()
    fingerprint=package_signature()
    cache=Path(os.environ.get('LOCALAPPDATA',str(Path.home())))/'DestinyWeaponPipeline/actor_camera'/fingerprint
    def bridge(action,folder,tags):
        folder.mkdir(parents=True,exist_ok=True);request=folder/'requested.txt'
        request.write_text('\n'.join(sorted(set(tags)))+'\n',encoding='ascii')
        subprocess.run([powershell,'-NoProfile','-File',str(HERE/'charm_bridge.ps1'),'-Action',action,
            '-GameDirectory',str(game),'-CharmDirectory',str(charm),'-OutputDirectory',str(folder),
            '-TagList',str(request),'-PackagePattern','sandbox|globals'],check=True)
    search,owners,components=(cache/n for n in ('source','owners','components'))
    if not (cache/'complete.json').exists():
        bridge('findrefs',search,[fnv('fp_camera')])
        tags=[]
        for row in read(search/'reference_search.json')['matches']:
            if row['reference']=='80809B06' and component_body((search/'raw'/f"{row['hash']}.bin").read_bytes())[1]==0x8080819d:
                socket((search/'raw'/f"{row['hash']}.bin").read_bytes(),'fp_camera');tags.append(row['hash'])
        if len(tags)!=1:raise ValueError('No unique shared actor camera socket component')
        bridge('findrefs',owners,tags);owned=[]
        for row in read(owners/'reference_search.json')['matches']:
            if row['reference']!='80809AD8':continue
            data=(owners/'raw'/f"{row['hash']}.bin").read_bytes()
            actor_tags=[f'{struct.unpack_from("<I",data,a)[0]:08X}' for a in array(data,8,12)]
            if tags[0] in actor_tags:owned.extend(actor_tags)
        if not owned:raise ValueError('Named camera component has no typed actor owner')
        bridge('tags',components,owned)
    binding=resolve(search,owners,components);local_camera(binding)
    # Preserve the actual actor's direction accessor dependency as well. The
    # camera owner discovery already proved these typed actors; never search
    # for a same-hash getter in a different weapon or an unrelated actor.
    actor_accessors=[]
    for actor in binding['actors']:
        payload=(owners/'raw'/(actor['entity']+'.bin')).read_bytes()
        for at in array(payload,8,12):
            tag=f'{struct.unpack_from("<I",payload,at)[0]:08X}'
            data=(components/'raw'/(tag+'.bin')).read_bytes();body,schema=component_body(data)
            if schema!=0x80802C28:continue
            prop=body+0x678
            if prop+40<=len(data) and struct.unpack_from('<I',data,prop+32)[0]==0x369E2D86:
                relative,accessor,reserved=struct.unpack_from('<qII',data,prop)
                if prop+relative==body and not reserved:actor_accessors.append(f'{accessor:08X}')
    missing=[tag for tag in sorted(set(actor_accessors)) if not (components/'raw'/(tag+'.bin')).exists()]
    if missing:bridge('tags',components,missing)
    if package_signature()!=fingerprint:raise ValueError('Game packages changed during actor camera discovery')
    binding['game_packages_fingerprint']=fingerprint
    binding['first_person_consumer']='selected row local, 00D5D4F6-00D5D513'
    write(cache/'complete.json',dict(fingerprint=fingerprint,binding=binding))
    write(Path(root)/'source/player_motion/actor_camera_binding.json',binding)
    from source_bow_actor_direction import preserve_current_dependency_evidence
    preserve_current_dependency_evidence(root,cache,binding,fingerprint)
    return binding


def socket(data,name):
    body,schema=component_body(data)
    if schema!=0x8080819d:raise ValueError('Not a named socket component')
    matches=[]
    for at in array(data,body+0xb8,48):
        values=struct.unpack_from('<8f',data,at)
        space,parent,key,opaque=struct.unpack_from('<4I',data,at+32)
        if f'{key:08X}'!=fnv(name):continue
        if space!=0 or not np.isfinite(values).all() or abs(np.linalg.norm(values[:4])-1)>1e-4 or abs(values[7]-1)>1e-4:
            raise ValueError('Unsupported fp_camera socket frame')
        matches.append(dict(name=name,name_hash=f'{key:08X}',parent_index=parent,
            offset=at,local_matrix=transform(values[:4],values[4:7],values[7]).tolist()))
    if len(matches)!=1:raise ValueError('No unique actor-owned fp_camera')
    return matches[0]


def resolve(search,owners,components):
    search,owners,components=map(Path,(search,owners,components));candidates=[]
    for row in read(search/'reference_search.json')['matches']:
        if row['reference']!='80809B06':continue
        data=(search/'raw'/f"{row['hash']}.bin").read_bytes()
        if component_body(data)[1]!=0x8080819d:continue
        marker=socket(data,'fp_camera');actor_rows=[]
        for actor in read(owners/'reference_search.json')['matches']:
            if actor['reference']!='80809AD8':continue
            payload=(owners/'raw'/f"{actor['hash']}.bin").read_bytes()
            tags=[f'{struct.unpack_from("<I",payload,a)[0]:08X}' for a in array(payload,8,12)]
            if row['hash'] not in tags:continue
            skeletons=[]
            for tag in tags:
                raw=components/'raw'/f'{tag}.bin'
                if not raw.exists():raise ValueError('Missing owned actor component '+tag)
                b=raw.read_bytes()
                if component_body(b)[1]==0x808081de:skeletons.append((tag,b,skeleton_rows(b)))
            if len(skeletons)!=1:raise ValueError('Ambiguous actor skeleton')
            tag,b,bones=skeletons[0];parent=bones[marker['parent_index']]
            actor_rows.append(dict(entity=actor['hash'],entity_sha256=sha(payload),
                skeleton=tag,skeleton_sha256=sha(b),parent_hash=parent['hash'],parent_parent=parent['parent']))
        if not actor_rows:raise ValueError('Socket has no verified actor owner')
        if len({r['parent_hash'] for r in actor_rows})!=1:raise ValueError('Actor camera parent hashes differ')
        candidates.append(dict(**marker,component=row['hash'],source_sha256=sha(data),
            parent_hash=actor_rows[0]['parent_hash'],actors=actor_rows,
            native_consumers=['00D5D476','0129338A'],
            provider_default_verified=True,dynamic_provider_execution_verified=False))
    if len(candidates)!=1:raise ValueError('Ambiguous actor camera provider defaults')
    return candidates[0]


def pose_camera(pose,bones,binding):
    parents=[b['index'] for b in bones if b['hash']==binding['parent_hash']]
    if len(parents)!=1:raise ValueError('Missing or ambiguous fp_camera parent identity')
    a=pose[parents[0]]
    return transform(a[:4],a[4:7],a[7])@np.asarray(binding['local_matrix'])


def compare(index,binding):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    results=[]
    for row in read(index):
        if not row.get('root'):continue
        root=Path(row['root']);slug=row['weapon'];out=root/'converted/first_person'
        decoded=root/'animation_research/player_decoded';report=decoded/'decode_report.json'
        if not report.exists():
            results.append(dict(weapon=slug,status='source_samples_not_in_this_root'));continue
        rig=read(out/'rig.json');player=read(root/'converted/native'/f'{slug}_player_rig.json')['source']
        runtime=read(out/'native'/f'{slug}_runtime.json');records={r['tag']:r for r in read(report)['clips']};cases=[]
        composition= root/'animation_research/player_composed/composition_report.json'
        composed={c['clip']:c for c in read(composition)['clips']} if composition.exists() else {}
        for action in ('idle_aim','shoot','jump','land_soft','sprint_loop'):
            choices=runtime.get('action_evidence',{}).get(action,{}).get('candidates',[])
            for tag in sorted({r['clip'] for r in choices}):
                p=decoded/f'{tag}.npz'
                if tag not in records or not p.exists():continue
                if sha(p.read_bytes())!=records[tag]['sample_sha256']:raise ValueError('Changed source samples '+str(p))
                basis='raw_decoded'
                if tag in composed:
                    p=composition.parent/f'{tag}.npz'
                    if sha(p.read_bytes())!=composed[tag]['composed_sample_sha256']:raise ValueError('Changed composed source samples')
                    basis='existing_MC_holding_composition'
                poses=np.load(p)['object_poses'];dist=[];angle=[]
                for pose in poses:
                    a=pose[rig['source_roles']['camera']];utility=transform(a[:4],a[4:7],a[7]);fp=pose_camera(pose,player,binding)
                    delta=np.linalg.inv(fp)@utility
                    dist.append(float(np.linalg.norm(delta[:3,3])))
                    angle.append(float(np.degrees(Rotation.from_matrix(delta[:3,:3]).magnitude())))
                cases.append(dict(action=action,clip=tag,samples=len(poses),basis=basis,
                    initial_position_difference_metres=dist[0],initial_angle_difference_degrees=angle[0],
                    max_position_difference_metres=max(dist),max_angle_difference_degrees=max(angle)))
        results.append(dict(weapon=slug,status='compared_source_samples',cases=cases))
    return results


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for k in ('search','owners','components','index','output'):p.add_argument('--'+k,type=Path,required=True)
    a=p.parse_args();binding=resolve(a.search,a.owners,a.components)
    report=dict(binding=binding,weapons=compare(a.index,binding),runtime_changed=False,
        note='Decoded poses or verified existing MC holding composition, labelled per case; does not execute actor provider overrides or MC layer scheduling.')
    write(a.output,report)
    print(dict(component=binding['component'],actors=len(binding['actors']),weapons=len(report['weapons'])))
