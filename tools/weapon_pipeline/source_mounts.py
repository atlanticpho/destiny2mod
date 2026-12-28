"""Convert weapon-owned named socket defaults to MC mounts, including their parent.

Latest 8080819D stores 48-byte transform/name rows at body+0xb8. These are
source defaults, not an execution of the weapon's dynamic attachment program.
No weapon IDs, mesh-shape heuristics or fixed bone indices select sockets.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import struct
import uuid
from pathlib import Path
import numpy as np
from source_motion import read,write,sha,component_body,u32,HERE
from decode_latest import array
from decode_action_selectors import fnv
from export_animations import transform,RUNTIME_BASIS,continuous_euler
from convert import vector
from muzzle_anchors import neutral_profile

NAMES=('grip','primary_trigger','iron_sight','fx_ejection','support')


def selected_scope_eye(source,rig,allow_dolly=True):
    """Use the equipped eye with source-frame focus, never ADS-eye focus.

    A caller retaining the older rendered-frame focus adapter must explicitly
    disable dolly eyes. Runtime fp_camera overrides remain a separate boundary.
    """
    from source_scope import discover as scope_markers,camera_overrides
    source=_project_path(Path(source))
    eyes=[m for m in scope_markers(source,rig) if m['name']=='iron_sight']
    if len(eyes)!=1:return None,dict(status='no_unique_scope_eye')
    eye=eyes[0];scope=camera_overrides((source/'raw'/f"{eye['source_component']}.bin").read_bytes())
    distance=scope['dolly_metres']
    if distance<0:
        from source_camera import discover as camera_fields
        distance=camera_fields(source)['fields']['aim_down_sights_dolly_zoom_distance']['value']
    audit=dict(component=eye['source_component'],dolly_metres=distance)
    if distance>0 and not allow_dolly:return None,dict(audit,status='deferred_coupled_dolly_provider')
    return eye,dict(audit,status='selected_scope_overrides_pattern')


def thirdperson_attachment(rig,evidence):
    rows=[r for r in evidence['rows'] if r.get('name')=='grip']
    if len(rows)!=1:raise ValueError('Missing or ambiguous original grip socket')
    scale=float(rig['units_per_metre'])
    if not np.isfinite(scale) or scale<=0:raise ValueError('Invalid third-person model scale')
    matrix=np.asarray(rows[0]['object_matrix'])
    return dict(parent='positioning',pivot=vector(matrix[:3,3],scale),
        rotation=continuous_euler([RUNTIME_BASIS@matrix[:3,:3]@RUNTIME_BASIS.T])[0].tolist()),float(rig.get('world_units_per_metre',16.0))/scale


def composed_ads_view(rig,native_ads,eye,*,parent_index=None,local_eye=None):
    """View inverse * animated ADS gun must equal the authored eye inverse.

    Player clips already contain ADS placement; simply replacing iron_view
    with the raw marker would apply this placement twice.
    """
    reference=np.asarray(rig['reference_camera_gun'])
    aim=np.asarray(native_ads['camera_gun'])
    marker=np.asarray(eye,dtype=float).copy()
    if parent_index is not None:
        # D5A720 selects the marker's parent in iron_sight_idle; D5D2F0
        # composes THAT animated reference transform with the local socket.
        # Root animation * object-bind socket loses animated barrel/sight parts.
        poses=native_ads.get('camera_bones',{}).get(str(parent_index))
        if poses is None and rig['source'][parent_index]['parent']==-1:
            poses=[aim]
        if not poses or local_eye is None:raise ValueError('Missing source ADS marker-parent samples')
        if any(not np.allclose(p,poses[0],atol=1e-4,rtol=0) for p in poses[1:]):
            raise ValueError('Source ADS candidates disagree on marker parent')
        marker=np.linalg.inv(aim)@np.asarray(poses[0])@np.asarray(local_eye)
    if marker.shape!=(4,4) or not np.isfinite(marker).all():raise ValueError('Invalid scope eye')
    # Authored float quaternions can carry a few ppm of scale error.
    u,s,v=np.linalg.svd(marker[:3,:3])
    # Providers can author a positive uniform scale (e.g. 1.37). A camera
    # placement consumes position/orientation; MC magnification comes from the
    # independently bound source zoom profile, not a scaled view matrix.
    if min(s)<=0 or np.max(abs(s-s.mean()))>1e-4 or np.linalg.det(marker[:3,:3])<=0:
        raise ValueError('Non-uniform or reflected scope eye')
    marker[:3,:3]=u@v
    if native_ads.get('mc_preserve_actor_eye_relief'):
        # Current full actor poses already establish a usable longitudinal eye
        # distance. Use the authored sight for lateral alignment/orientation,
        # preserving that distance instead of placing MC's eye inside the grip.
        world_eye=aim@marker
        # Keep the same optical ray. Moving only camera X leaves a tilted
        # sight laterally displaced (especially visible at sniper FOVs).
        # Dolly along the authored eye's forward axis to the camera X plane.
        forward=world_eye[:3,0]
        if abs(forward[0])<1e-4:raise ValueError('Scope eye is perpendicular to actor camera forward')
        world_eye[:3,3]-=forward*(world_eye[0,3]/forward[0])
        marker=np.linalg.inv(aim)@world_eye
    view=np.linalg.inv(reference)@aim@marker
    return view,marker


def extract_entity_components(root,game,charm,powershell):
    """Upgrade cached exports without re-exporting or overwriting user geometry."""
    from inspect_clips import array as typed_array
    import subprocess
    source=_project_path(Path(root)/'source');missing=set()
    for entity in read(source/'catalog.json')['items'][0]['entities']:
        data=(source/'raw'/f'{entity}.bin').read_bytes()
        for at in typed_array(data,8,12):
            tag=f'{u32(data,at):08X}'
            if not (source/'raw'/f'{tag}.bin').exists():missing.add(tag)
    if not missing:return
    request=source/'model_components_missing.txt';request.write_text('\n'.join(sorted(missing))+'\n',encoding='ascii')
    subprocess.run([powershell,'-NoProfile','-File',str(HERE/'charm_bridge.ps1'),'-Action','tags',
        '-TagList',str(request),'-OutputDirectory',str(source),'-GameDirectory',game,'-CharmDirectory',charm],check=True)
    if any(not (source/'raw'/f'{tag}.bin').exists() for tag in missing):raise ValueError('Unable to extract selected entity components')


def decode(data,bones,allow_multiple=False):
    body,schema=component_body(data)
    if schema!=0x8080819d:raise ValueError('Unsupported socket schema')
    count=u32(data,body+0xb8);start=array(data,body+0xb8)
    if not 0<count<1024 or start<body or start+48*count>len(data):raise ValueError('Socket array outside resource')
    rows=[];names=set();known={fnv(n):n for n in NAMES}
    for i in range(count):
        at=start+i*48;values=np.array(struct.unpack_from('<8f',data,at),dtype=float)
        space,parent=struct.unpack_from('<2i',data,at+32);name=f'{u32(data,at+40):08X}'
        if name in names and not allow_multiple and name!=fnv('fx_muzzle_brake'):
            raise ValueError('Duplicate source socket name')
        names.add(name)
        if space!=0 or not 0<=parent<len(bones):raise ValueError('Unsupported socket space/parent')
        if not np.all(np.isfinite(values)) or abs(np.linalg.norm(values[:4])-1)>1e-4 or abs(values[7]-1)>1e-4:
            raise ValueError('Invalid socket transform')
        bone=bones[parent];parent_matrix=transform(bone['rotation'],bone['position'],bone['scale'])
        local=transform(values[:4],values[4:7],values[7]);world=parent_matrix@local
        rows.append(dict(index=i,offset=at,name_hash=name,name=known.get(name),parent_index=parent,
            parent_hash=bone['hash'],local_matrix=local.tolist(),object_matrix=world.tolist()))
    return rows


def merge_owned_sockets(defaults,owners,*,multi_roles=()):
    """A selected render entity supplies its own authored sockets over the pattern.

    Unknown multi-socket roles (e.g. brake ports) remain lists; known singleton
    mounts must be unambiguous. Array order never chooses between candidates.
    """
    import copy
    result=copy.deepcopy(defaults);by={}
    for row in result['rows']:by.setdefault(row['name_hash'],[]).append(row)
    overrides={};evidence=[]
    for owner in owners:
        evidence.append({k:v for k,v in owner.items() if k!='rows'})
        for row in owner['rows']:
            candidate=copy.deepcopy(row);candidate['owner_entity']=owner['entity'];candidate['owner_component']=owner['component']
            overrides.setdefault(row['name_hash'],[]).append(candidate)
    for name,rows in overrides.items():
        if rows[0].get('name') and rows[0]['name'] not in multi_roles:
            unique=[]
            for row in rows:
                if not any(row['parent_hash']==r['parent_hash'] and np.allclose(row['object_matrix'],r['object_matrix'],atol=1e-6) for r in unique):unique.append(row)
            if len(unique)!=1:
                sources=', '.join(r['owner_entity']+'/'+r['owner_component'] for r in unique)
                raise ValueError('Conflicting entity-owned socket '+rows[0]['name']+': '+sources)
            rows=unique
        by[name]=rows
    result['default_rows']=result['rows'];result['rows']=[r for rows in by.values() for r in rows]
    result['entity_socket_sources']=evidence;result['socket_precedence']='selected render entity overrides pattern defaults by name hash; conflicting singleton sockets rejected'
    return result


def discover(root,rig,*,roles=None,multi_roles=()):
    source=_project_path(Path(root)/'source');found=[]
    for tag in read(source/'catalog.json')['items'][0]['resources']:
        data=(source/'raw'/f'{tag}.bin').read_bytes()
        if component_body(data)[1]==0x8080819d:
            found.append(dict(component=tag,sha256=sha(data),schema='8080819D',rows=decode(data,rig['source'])))
    if len(found)!=1:raise ValueError('No unique weapon-owned socket table')
    from inspect_clips import array as typed_array
    owners=[]
    for entity in read(source/'catalog.json')['items'][0]['entities']:
        entity_path=source/'raw'/f'{entity}.bin'
        if not entity_path.exists():raise ValueError('Missing selected render entity '+entity)
        data=entity_path.read_bytes()
        for at in typed_array(data,8,12):
            tag=f'{u32(data,at):08X}';path=source/'raw'/f'{tag}.bin'
            if not path.exists():raise ValueError('Selected entity components not exported; re-extract source sockets: '+tag)
            payload=path.read_bytes();body,schema=component_body(payload)
            if schema==0x8080819d:
                owners.append(dict(entity=entity,component=tag,sha256=sha(payload),schema='8080819D',rows=decode(payload,rig['source'],True)))
    if roles is not None:
        # A grip-only consumer must not select or collapse unrelated muzzle arrays.
        for table in [*found,*owners]:
            table['rows']=[row for row in table['rows'] if row.get('name') in roles]
    return merge_owned_sockets(found[0],owners,multi_roles=multi_roles)


def patch_bb(path,slug,mounts):
    if not path.exists():return
    bb=read(path);groups={}
    def collect(rows):
        for g in rows:
            if isinstance(g,dict):groups[g['name']]=g;collect(g.get('children',[]))
    collect(bb['outliner'])
    def detach(rows,target):
        for g in list(rows):
            if g is target:rows.remove(g);return True
            if isinstance(g,dict) and detach(g.get('children',[]),target):return True
        return False
    for name,mount in mounts.items():
        if name in groups:
            group=groups[name];detach(bb['outliner'],group)
        else:
            group=dict(name=name,uuid=str(uuid.uuid5(uuid.NAMESPACE_URL,'destiny2/'+slug+'/'+name)),children=[],export=True,visibility=True,isOpen=False)
            groups[name]=group
        (groups[mount['parent']]['children'] if mount.get('parent') else bb['outliner']).append(group)
        p=mount['pivot'];r=mount.get('rotation',[0,0,0])
        group.update(origin=[-p[0],p[1],p[2]],rotation=[-r[0],-r[1],r[2]])
    write(path,bb)


def mounts_from_source(geo,rig,evidence,require_ads=True):
    rows={r['name']:r for r in evidence['rows'] if r.get('name')}
    if 'primary_trigger' not in rows:raise ValueError('Missing source primary_trigger socket')
    native_ads=evidence.get('native_ads_camera')
    if require_ads and 'iron_sight' not in rows and not native_ads:raise ValueError('Missing source iron_sight socket; no geometric fallback')
    scale=float(rig['units_per_metre']);bones=geo['minecraft:geometry'][0]['bones'];names={b['name']:b for b in bones}
    def compact(values):return [0.0 if abs(float(v))<.005 else round(float(v),2) for v in values]
    def point(role):return compact(vector(np.asarray(rows[role]['object_matrix'])[:3,3],scale))
    def rotation(role):
        m=np.asarray(rows[role]['object_matrix'])[:3,:3]
        return compact(continuous_euler([RUNTIME_BASIS@m@RUNTIME_BASIS.T])[0])
    parent=rig['bone_names'][str(rows['primary_trigger']['parent_index'])]
    if parent not in names:raise ValueError('Unbound source muzzle parent')
    muzzle=point('primary_trigger')
    mounts={name:dict(parent=parent,pivot=muzzle,rotation=rotation('primary_trigger')) for name in ('muzzle_pos','muzzle_flash')}
    for index,row in enumerate(r for r in evidence['rows'] if r['name_hash']==fnv('fx_muzzle_brake')):
        parent=rig['bone_names'][str(row['parent_index'])]
        if parent not in names:raise ValueError('Unbound source brake parent')
        matrix=np.asarray(row['object_matrix'])
        mounts[f'source_brake_{index}']=dict(parent=parent,pivot=compact(vector(matrix[:3,3],scale)),
            rotation=compact(continuous_euler([RUNTIME_BASIS@matrix[:3,:3]@RUNTIME_BASIS.T])[0]))
    if 'fx_ejection' in rows:
        ejection_parent=rig['bone_names'][str(rows['fx_ejection']['parent_index'])]
        if ejection_parent not in names:raise ValueError('Unbound source ejection parent')
        mounts['source_ejection']=dict(parent=ejection_parent,pivot=point('fx_ejection'),rotation=rotation('fx_ejection'))
    points=np.array([p for b in bones if b.get('poly_mesh') for p in b['poly_mesh']['positions']])
    if not len(points):raise ValueError('No source geometry for display placement')
    lo=points.min(axis=0);hi=points.max(axis=0);center=(lo+hi)/2
    # Converted meshes are already Y-up, forward -Z. FIXED is an inverse
    # placement frame: yaw the weapon into a side view without rolling its up
    # axis. A Z=90 mount rolled the gun onto its side in frames and inspection.
    mounts.update(positioning=dict(pivot=[0,0,0]),fixed=dict(parent='positioning',pivot=compact(center),rotation=[0,90,0]),
        ground=dict(parent='positioning',pivot=compact([center[0],lo[1],center[2]])),
        thirdperson_hand=dict(parent='positioning',pivot=[0,0,0]))
    if 'grip' in rows:
        mounts['thirdperson_hand']=thirdperson_attachment(rig,evidence)[0]
    fallback=None
    if native_ads and evidence.get('selected_scope_eye'):
        # The equipped scope owns an explicit marker override. A pattern's
        # fallback eye can describe another sight (including a different side
        # of the weapon), so its presence must not suppress this provider.
        selected=evidence['selected_scope_eye']
        view,eye=composed_ads_view(rig,native_ads,selected['object_matrix'],
            parent_index=selected['parent_index'],local_eye=selected['local_matrix'])
        mounts['iron_view']=dict(parent='view',pivot=vector(view[:3,3],scale),
            rotation=continuous_euler([RUNTIME_BASIS@view[:3,:3]@RUNTIME_BASIS.T])[0].tolist())
        fallback=neutral_profile(rig,muzzle,ads_camera_gun=np.linalg.inv(eye).tolist())
    elif 'iron_sight' in rows:
        eye=point('iron_sight');rot=rotation('iron_sight')
        if evidence.get('optical_axis'):
            lateral=evidence['optical_axis']['lateral_center']
            eye[:2]=compact(np.asarray(lateral)*scale)
        if 'view' not in names:raise ValueError('Player camera assembly missing')
        mounts['iron_view']=dict(parent='view',pivot=eye,rotation=rot)
        # Invert the same eye frame used by the rendered mount, including its
        # authored orientation. Subtracting two positions only works for an
        # axis-aligned sight. Keep the compacted pivot / optional optical center.
        marker=np.asarray(rows['iron_sight']['object_matrix'],dtype=float).copy()
        marker[:3,3]=[-eye[2]/scale,eye[0]/scale,eye[1]/scale]
        u,s,v=np.linalg.svd(marker[:3,:3])
        if np.max(abs(s-1))>1e-4 or np.linalg.det(marker[:3,:3])<=0:
            raise ValueError('Non-rigid iron_sight socket')
        marker[:3,:3]=u@v
        if native_ads:
            parent_index=rows['iron_sight']['parent_index'];parent_bone=rig['source'][parent_index]
            bind=transform(parent_bone['rotation'],parent_bone['position'],parent_bone['scale'])
            view,marker=composed_ads_view(rig,native_ads,marker,
                parent_index=parent_index,local_eye=np.linalg.inv(bind)@marker)
            mounts['iron_view']=dict(parent='view',pivot=vector(view[:3,3],scale),
                rotation=continuous_euler([RUNTIME_BASIS@view[:3,:3]@RUNTIME_BASIS.T])[0].tolist())
        fallback=neutral_profile(rig,muzzle,ads_camera_gun=np.linalg.inv(marker))
    elif native_ads:
        if 'idle_view' not in names:raise ValueError('Source camera-relative idle anchor missing')
        # The assembled source animation already places gun and hands relative
        # to the declared sampling camera. Keep the same ADS basis; do not apply a
        # second guessed translation or discard the authored camera rotation.
        anchor=names['idle_view']
        mounts['iron_view']={k:anchor[k] for k in ('parent','pivot','rotation')}
        fallback=neutral_profile(rig,muzzle,ads_camera_gun=native_ads['camera_gun'])
    return mounts,fallback


def source_ads_camera(root,out,slug,rig):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    from source_fp_camera import sampling_camera
    runtime=read(out/'native'/f'{slug}_runtime.json')
    if not runtime or runtime.get('scheduler')!='native_full_pose_v1':raise ValueError('Missing source ADS camera/runtime binding')
    choices=runtime['action_evidence']['idle_aim']['candidates']
    if not choices:raise ValueError('No source ADS pose candidates')
    roles=rig['source_roles'];weapon_root=next(b['index'] for b in rig['source'] if b['parent']==-1)
    gun_index=roles['weapon_indices'][str(weapon_root)];camera_index=roles['camera']
    decoded=_project_path(Path(root)/'animation_research/player_decoded')
    records={c['tag']:c for c in read(decoded/'decode_report.json')['clips']};matrices=[];proof=[];camera_bones={}
    for tag in sorted({c['clip'] for c in choices}):
        row=records[tag];path=decoded/f'{tag}.npz'
        if sha(path.read_bytes())!=row['sample_sha256']:raise ValueError('Changed source ADS samples')
        pose=np.load(path)['object_poses'][0]
        matrix=lambda i:transform(pose[i,:4],pose[i,4:7],pose[i,7])
        camera_inverse=np.linalg.inv(sampling_camera(pose,rig,camera_index))
        matrices.append(camera_inverse@matrix(gun_index))
        for bone,index in roles['weapon_indices'].items():
            camera_bones.setdefault(str(bone),[]).append((camera_inverse@matrix(index)).tolist())
        proof.append(dict(clip=tag,source_sha256=row['sha256'],sample_sha256=row['sample_sha256'],sample=0))
    if any(not np.allclose(m,matrices[0],atol=1e-4,rtol=0) for m in matrices[1:]):
        raise ValueError('Source ADS candidates have different neutral cameras')
    return dict(camera_gun=matrices[0].tolist(),camera_bones=camera_bones,candidates=proof,camera_bone=camera_index,weapon_bone=gun_index,
        camera_basis='actor_fp_camera_local' if rig.get('actor_camera') else 'b_utility',
        policy='source camera-relative ADS pose; retain idle view basis; no geometric eye placement')


def build(root,slug,directory=None,muzzle_only=False):
    root=_project_path(Path(root));out=_project_path(Path(directory)) if directory else _project_path(root/'converted/first_person')
    rig=read(out/'rig.json');evidence=discover(root,rig)
    if not muzzle_only:
        evidence['native_ads_camera']=source_ads_camera(root,out,slug,rig)
    if not muzzle_only:
        eye,selection=selected_scope_eye(_project_path(Path(root)/'source'),rig)
        evidence['scope_eye_selection']=selection
        if eye is not None:
            evidence['selected_scope_eye']=dict(eye,
                adapter='authored eye position/orientation composed with source ADS holding pose; uniform provider scale retained as evidence, magnification bound independently; provider execution not recovered')
    from source_optics import discover as optical_axis
    evidence['optical_axis']=optical_axis(root)
    path=out/'geo_models/gun'/f'{slug}_geo.json';geo=read(path)
    mounts,fallback=mounts_from_source(geo,rig,evidence,not muzzle_only)
    bones=geo['minecraft:geometry'][0]['bones'];by={b['name']:b for b in bones}
    for name,mount in mounts.items():
        if name in by:by[name].update(mount)
        else:bones.append(dict(name=name,**mount))
    write(path,geo);patch_bb(out/f'{slug}_native.bbmodel',slug,mounts)
    result=dict(schema=1,weapon=slug,source=evidence,mounts=mounts,projectile_muzzle=fallback,
        source_default_socket_transforms=True,dynamic_source_attachment_program_recovered=False,
        display_placement='MC fixed/ground bounding box; third-person authored grip when available',
        thirdperson_scale=float(rig.get('world_units_per_metre',16.0))/float(rig['units_per_metre']),
        muzzle_role='resolved source primary_trigger: selected entity over pattern default',
        ads_role='selected source eye composed with source ADS pose' if evidence.get('selected_scope_eye') else
            'source iron_sight composed with source ADS pose' if evidence.get('native_ads_camera') and any(r.get('name')=='iron_sight' for r in evidence['rows']) else
            'source ADS camera-relative pose' if evidence.get('native_ads_camera') else 'source iron_sight' if 'iron_view' in mounts else None,visual_acceptance=False)
    write(out/'native'/f'{slug}_mounts.json',result);return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path);p.add_argument('--weapon',required=True)
    p.add_argument('--directory',type=Path);p.add_argument('--muzzle-only',action='store_true')
    p.add_argument('--extract-owners',action='store_true')
    p.add_argument('--inspect-only',action='store_true',help='Check source socket ownership before baking or animation sampling; do not modify geometry')
    for key in ('game','charm','powershell'):p.add_argument('--'+key)
    a=p.parse_args()
    if a.extract_owners:
        if not all((a.game,a.charm,a.powershell)):p.error('Owner extraction requires game/charm/powershell paths')
        extract_entity_components(a.root,a.game,a.charm,a.powershell)
    if a.inspect_only:
        r=discover(a.root,read(a.root/'converted/rig.json'))
        if not any(row.get('name')=='primary_trigger' for row in r['rows']):
            raise ValueError('Missing source primary_trigger socket')
        write(a.root/'converted/source_socket_preflight.json',dict(source=r,passed=True,geometry_modified=False))
        print('SOURCE_SOCKET_OWNERSHIP_READY')
    else:
        r=build(a.root,a.weapon,a.directory,a.muzzle_only);print({k:v for k,v in r.items() if k not in ('source','mounts')})
