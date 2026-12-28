"""Export standalone FP authoring projects; never change runtime assets.

Uses current articulated FP BB curves, actual MC armor surfaces and prop sockets.
The camera is the measured MC hand-pass eye, not a claimed native D2 camera.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import base64
import copy
import hashlib
import json
import math
from pathlib import Path
import shutil
import sys
import uuid

sys.dont_write_bytecode = True
ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.path.insert(0, str(_project_path(Path(__file__)).resolve().parent))
sys.path.insert(0, str(_project_path(ROOT/'build/weapon-tools/python')))
import numpy as np
from PIL import Image
from scipy.spatial.transform import Rotation
from retarget_current_marksman_tp_candidate import angles, blockbench_number
from fp_bb_armor_geometry import load_armor_geometry, bb_mesh

ASSETS = _project_path(ROOT/'src/main/resources/assets/destiny2mod')
BATCH = _project_path(ROOT/'art/abilities/d2_skills_245048_20261010/held_grip_camera_20261012')
D = np.diag([1., -1., -1.])
CONVERSION = BATCH/'anatomical_retarget_run1/melee'


def load(path): return json.loads(path.read_bytes())
def save(path, value): path.write_text(json.dumps(value, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')
def uid(name): return str(uuid.uuid5(uuid.NAMESPACE_URL, 'destiny2/245048/manual-fp/'+name))
def ref(path):
    b=path.read_bytes()
    return dict(path=str(path.resolve()), bytes=len(b), sha256=hashlib.sha256(b).hexdigest())
def asset(name):
    ns, name = name.split(':',1)
    assert ns == 'destiny2mod'
    return ASSETS/name
def group(name, origin=(0,0,0), children=None):
    return dict(name=name, uuid=uid(name), origin=list(origin), rotation=[0,0,0],
                children=children or [], visibility=True, export=True)
def groups_of(model):
    result={}
    def walk(g):
        if not isinstance(g,dict): return
        result[g['name']]=g
        for c in g.get('children',[]): walk(c)
    for g in model['outliner']: walk(g)
    return result


def add_texture(model, path, name):
    with Image.open(path) as im: w,h=im.size
    index=len(model['textures'])
    model['textures'].append(dict(path='', name=name, folder='', namespace='', id=str(index),
        uuid=uid(name), width=w, height=h, uv_width=w, uv_height=h, particle=False,
        render_mode='default', visible=True, saved=False, internal=True,
        source='data:image/png;base64,'+base64.b64encode(path.read_bytes()).decode('ascii')))
    return index,w,h


def keys(animation, node, channel, times, values):
    a=animation['animators'].setdefault(node['uuid'],dict(name=node['name'],type='bone',keyframes=[]))
    for i,(t,v) in enumerate(zip(times,values)):
        a['keyframes'].append(dict(uuid=uid(f'{animation["name"]}/{node["name"]}/{channel}/{i}'),
            channel=channel,time=float(t/20),interpolation='linear',
            data_points=[dict(zip('xyz',map(blockbench_number,v)))]))


def rebase_edit_pose(model, animation):
    """Make Edit mode show source frame0 without changing animated poses.

    Blockbench 5 BoneAnimator adds XYZ position/Euler keys to the static bind.
    Move an entire bind subtree for each first position, subtract it from keys;
    store first Euler as static rotation and subtract it component-wise. Bake
    geometry-only initial scales into surfaces, leaving ratio scale keys.
    """
    elements={e['uuid']:e for e in model['elements']}
    groups=groups_of(model)
    def move(node, delta):
        node['origin']=(np.array(node['origin'])+delta).tolist()
        for child in node.get('children',[]):
            if isinstance(child,dict):move(child,delta)
            else:
                e=elements[child]
                assert e['type']=='mesh', 'Only arm/prop meshes belong in pose subtrees'
                e['origin']=(np.array(e['origin'])+delta).tolist()
                # Mesh.vertices are LOCAL to mesh.origin in Blockbench5.
                # Moving both would translate the surface a second time.
    rebases=[]
    for node in groups.values():
        animator=animation['animators'].get(node['uuid'])
        if animator is None:continue
        for channel in ('position','rotation','scale'):
            frames=sorted((k for k in animator['keyframes'] if k['channel']==channel),key=lambda k:k['time'])
            if not frames:continue
            assert frames[0]['time']==0
            first=np.array([float(frames[0]['data_points'][0][a]) for a in 'xyz'])
            if channel=='position':move(node,first)
            elif channel=='rotation':
                node['rotation']=(np.array(node.get('rotation',[0,0,0]))+first).tolist()
            else:
                assert np.all(first>0) and all(isinstance(c,str) for c in node['children'])
                pivot=np.array(node['origin'])
                for child in node['children']:
                    e=elements[child]
                    offset=np.array(e['origin'])-pivot
                    e['vertices']={k:((np.array(v)+offset)*first-offset).tolist() for k,v in e['vertices'].items()}
            for k in frames:
                value=np.array([float(k['data_points'][0][a]) for a in 'xyz'])
                value=value/first if channel=='scale' else value-first
                k['data_points']=[dict(zip('xyz',map(blockbench_number,value)))]
            rebases.append(dict(group=node['name'],channel=channel,first=first.tolist()))
    return rebases


def torso_space_reference(model, animation, tag, primary_path=None):
    """Hidden8px MC torso, following source chest; an authoring width witness."""
    from retarget_native_melee_fp import E, ROLE_HASHES
    primary_path=primary_path or _project_path(ROOT/f'art/abilities/d2_skills_245048_20261010/native_melee_fp_20261012/decoded_run2/{tag}.conditional_fp_primary.npz')
    with np.load(primary_path) as z:
        bind=z['source_bind'];poses=z['conditional_object_poses'];names=z['name_hashes'];times=z['times_source_frames']*20/30
    ids={k:np.flatnonzero(names==int(ROLE_HASHES[k],16)).item() for k in ('chest','leftArm','rightArm')}
    chest=ids['chest'];mid=(bind[ids['leftArm'],4:7]+bind[ids['rightArm'],4:7])/2
    delta=E@Rotation.from_quat(poses[:,chest,:4]).as_matrix()@Rotation.from_quat(bind[chest,:4]).as_matrix().T@E.T
    origin=np.array([0,0,1.6600000858306885])
    position=(poses[:,chest,4:7]-origin)@E.T*16+delta@(E@(mid-bind[chest,4:7])*16)
    node=group('MC_TORSO_SPACE_REFERENCE_8px');node['visibility']=False;node['export']=False
    points=[[-4,2,-2],[4,2,-2],[4,-10,-2],[-4,-10,-2],[-4,2,2],[4,2,2],[4,-10,2],[-4,-10,2]]
    mesh=dict(name='MC_torso_width_reference_not_native_mesh',type='mesh',uuid=uid('MC_torso_ref'),origin=[0,0,0],
        vertices={str(i):p for i,p in enumerate(points)},faces={},visibility=False,export=False,color=5)
    for i,face in enumerate(((0,3,2,1),(4,5,6,7),(0,1,5,4),(3,7,6,2),(0,4,7,3),(1,2,6,5))):
        mesh['faces'][str(i)]=dict(vertices=list(map(str,face)),uv={str(v):[0,0] for v in face},texture=False)
    node['children']=[mesh['uuid']];model['elements'].append(mesh);model['outliner'].append(node)
    keys(animation,node,'position',times,position)
    keys(animation,node,'rotation',times,angles(delta@np.diag([-1.,-1.,1.])@D)[0])


def native_mesh(path, mesh_matrix, grip, pivot, texture_index, width, height):
    """Mirror NativeSkillMeshAssets boneTransform/mesh and render UV inversion."""
    geometry=load(path)['minecraft:geometry'][0]
    bones={b['name']:b for b in geometry['bones']}; cache={}
    def transform(name):
        if name in cache: return cache[name]
        b=bones[name]; p=np.array(b.get('pivot',[0,0,0]),float)
        if 'parent' in b:
            pp=np.array(bones[b['parent']].get('pivot',[0,0,0]),float)
            tr=(p-pp)*[1,-1,1]/16
            m=transform(b['parent']).copy()
        else: m=np.eye(4);tr=p*[1,-1,1]/16
        T=np.eye(4);T[:3,3]=tr;m=m@T
        Q=np.eye(4);Q[:3,:3]=Rotation.from_euler('xyz',b.get('rotation',[0,0,0]),degrees=True).as_matrix()
        cache[name]=m@Q
        return cache[name]
    vertices={}; faces={}; audit=[]
    for name,bone in bones.items():
        if 'poly_mesh' not in bone: continue
        flags=bone.get('source_part_flags')
        if flags is not None and not flags&1: continue
        poly=bone['poly_mesh']; assert not poly.get('skinning')
        m=transform(name);piv=np.array(bone.get('pivot',[0,0,0]))
        positions=(np.array(poly['positions'])-piv)*[1,-1,1]/16
        positions=positions@m[:3,:3].T+m[:3,3]
        # T(-gripInLocator) * original meshToLocator, with translation retained.
        adapted=positions@mesh_matrix[:3,:3].T+mesh_matrix[:3,3]-grip
        bb=adapted@D.T*16+np.array(pivot)
        normals=np.array(poly['normals'])*[1,-1,1]
        normals=normals@np.linalg.inv(m[:3,:3])
        normals=normals@np.linalg.inv(mesh_matrix[:3,:3])@D.T
        count=0
        for polygon in poly['polys']:
            for tri in range(1,len(polygon)-1):
                corners=[polygon[i] for i in (0,tri,tri+1)]
                pts=np.array([bb[c[0]] for c in corners]); n=sum((normals[c[1]] for c in corners))
                if np.dot(np.cross(pts[1]-pts[0],pts[2]-pts[0]),n)<0: corners.reverse()
                ids=[];uvs={}
                for pi,ni,ui in corners:
                    vi=f'v{len(vertices)}';vertices[vi]=bb[pi].tolist();ids.append(vi)
                    u,v=poly['uvs'][ui]
                    if not poly.get('normalized_uvs',False):u/=width;v/=height
                    uvs[vi]=[float(u*width),float((1-v)*height)]
                faces[f'f{len(faces)}']=dict(vertices=ids,uv=uvs,texture=texture_index);count+=1
        audit.append(dict(bone=name,triangles=count,source_part_flags=flags))
    mesh=dict(name='Original_skill_mesh',uuid=uid(path.stem+'/mesh'),type='mesh',
        origin=[0,0,0],rotation=[0,0,0],vertices=vertices,faces=faces,
        visibility=True,export=True,color=0)
    return mesh,audit


def attach_prop(model, animation, groups, binding, adapter, clip, previous_clip):
    """Compose the current socket through the corrected forearm and Hand.

    This preserves the actual supplied socket world rotation. Whether that
    socket has a decoded native attachment is recorded separately by its source
    metadata; the exporter never adds spins or treats a contact as proof.
    """
    socket_path=asset(binding['socket_curve']);socket=load(socket_path)
    assert ref(socket_path)['sha256']==binding['socket_sha256']
    side=binding['hand'];rows=np.array(clip['segment_frames'][side+'Arm'],float)
    frames=np.array(socket['frames'],float)
    assert rows.shape[1]==18 and np.allclose(rows[:,0],frames[:,0],atol=1e-8)
    ll=rows[:,13];wrist=Rotation.from_quat(rows[:,14:18]).as_matrix()
    sr=Rotation.from_quat(frames[:,4:8]).as_matrix()
    old_rows=np.array(previous_clip['segment_frames'][side+'Arm'],float)
    old_lower=Rotation.from_quat(old_rows[:,4:8]).as_matrix()@Rotation.from_quat(old_rows[:,8:12]).as_matrix()
    new_lower=Rotation.from_quat(rows[:,4:8]).as_matrix()@Rotation.from_quat(rows[:,8:12]).as_matrix()
    socket_world=old_lower@sr
    sr=new_lower.transpose(0,2,1)@socket_world
    relative=wrist.transpose(0,2,1)@sr
    socket_group=group(side+'PropSocket',(0,-9,0))
    adjust=group(side+'Prop_Adjust',(0,-9,0));socket_group['children']=[adjust]
    groups[side+'Hand']['children'].append(socket_group)
    # The glove is rigid with the forearm, but this parent retains source Hand
    # rotation. Transport the fixed forearm palm offset back through that
    # semantic frame, so prop R remains native-Hand-driven without orbiting the
    # grip position around a visually absent wrist joint.
    palm_lower=np.column_stack((ll*0,ll/4,ll*0))
    palm_in_hand=np.einsum('nji,nj->ni',wrist,palm_lower)
    keys(animation,socket_group,'position',rows[:,0],palm_in_hand@D.T+[0,1,0])
    keys(animation,socket_group,'rotation',rows[:,0],angles(D@relative@D)[0])
    mt=np.array(binding['mesh_to_locator']).reshape((4,4),order='F')
    grip=np.array(adapter['mesh_grip_after_mesh_to_locator_blocks'])
    pi,pw,ph=add_texture(model,asset(binding['texture']),_project_path(Path(binding['texture'])).name)
    prop,mesh_audit=native_mesh(asset(binding['mesh']),mt,grip,[0,-9,0],pi,pw,ph)
    model['elements'].append(prop);adjust['children']=[prop['uuid']]
    upper=Rotation.from_quat(rows[:,4:8]).as_matrix();joint=Rotation.from_quat(rows[:,8:12]).as_matrix()
    lower=upper@joint;world_hand=lower@wrist
    wrist_pos=rows[:,1:4]/16+upper[:,:,1]*rows[:,12,None]/16+lower[:,:,1]*ll[:,None]/16
    production_palm=wrist_pos+lower[:,:,1]*ll[:,None]/64
    bb_palm=wrist_pos+np.einsum('nij,nj->ni',world_hand,palm_in_hand)/16
    orientation_error=float(np.max(np.abs(world_hand@relative-lower@sr)))
    native_prop_world_error=float(np.max(np.abs(lower@sr-socket_world)))
    palm_error=float(np.max(np.abs(production_palm-bb_palm)))
    assert max(orientation_error,native_prop_world_error,palm_error)<1e-6
    return dict(source_socket=ref(socket_path),source_mesh=ref(asset(binding['mesh'])),mesh_parts=mesh_audit,
        socket_source_metadata={k:v for k,v in socket.items() if k!='frames'},
        hand_relative_prop_rotation_max_error=orientation_error,prop_palm_position_max_error_blocks=palm_error,
        native_prop_world_rotation_preserved_error=native_prop_world_error,
        mesh_grip_policy='Current explicit MC palm grip adapter; no native attachment completeness implied')


def attach_forearm_shield(model, animation, groups, binding, mount, armor, clip):
    """Mirror the MC shield branch, which does not consume a palm socket."""
    side=binding['hand'];assert side=='left'
    rows=np.array(clip['segment_frames'][side+'Arm'],float)
    outer=max(v[0] for quad in armor['parts'][side]['forearm']['local_quads'] for v in quad)
    position=np.column_stack((np.full(len(rows),outer+mount['clearance_blocks']-mount['min_support_x_blocks']),
        rows[:,13]/32,np.zeros(len(rows))))
    socket_group=group(side+'ForearmShieldSocket',(0,-4,0))
    adjust=group(side+'Prop_Adjust',(0,-4,0));socket_group['children']=[adjust]
    groups[side+'Forearm']['children'].append(socket_group)
    keys(animation,socket_group,'position',rows[:,0],position@D.T*16)
    rotation=Rotation.from_quat(mount['mesh_to_forearm_rotation_xyzw']).as_matrix()
    keys(animation,socket_group,'rotation',rows[:1,0],angles((D@rotation@D)[None,...])[0])
    pi,pw,ph=add_texture(model,asset(binding['texture']),_project_path(Path(binding['texture'])).name)
    prop,mesh_audit=native_mesh(asset(binding['mesh']),np.eye(4),np.array(mount['disk_center_blocks']),[0,-4,0],pi,pw,ph)
    model['elements'].append(prop);adjust['children']=[prop['uuid']]
    return dict(source_mesh=ref(asset(binding['mesh'])),mesh_parts=mesh_audit,
        mount_policy=mount['target_policy'],mount=mount,actual_forearm_outer_blocks=outer,
        socket_rotation_consumed=False,native_shield_mount_verified=False,
        source_rotation_driver='Actual articulated forearm; static explicit MC disk mount',
        position_equation='[actualArmorForearmMaxX + clearance - minSupportX, lowerLengthPixels/32, 0] blocks')


def export(out, tag, label, armor_set, slug, registry, grips, shields, base, receipt, conversion, source_row, allow_shared_camera=False):
    model=copy.deepcopy(base);name=f'native_245048_fp_{tag.lower()}'
    model['name']=model['model_identifier']=slug
    animation=next(a for a in model['animations'] if a['name']==name)
    animation['selected']=True;model['animations']=[animation]
    model['textures']=[];model['elements']=[]
    g=groups_of(model);layout=g['camera_origin'];layout['name']='FP_LAYOUT_ADJUST'
    # These unanimated parents let artists change placement without editing
    # source keys. The camera is a separate root and never follows the arms.
    layout['children']=[group(side+'Arm_Adjust',children=[g[side+'Arm']]) for side in ('left','right')]
    armor_path=ASSETS/f'armor_models/{armor_set}/male/gauntlets.json'
    armor=load_armor_geometry(armor_path)
    ti,tw,th=add_texture(model,_project_path(Path(armor['texture_asset']['path'])),armor_set+'_male.png')
    for side in ('left','right'):
        g[side+'HandGeometry']['children']=[]
        for segment,suffix in (('upper','UpperGeometry'),('continuousForearm','LowerGeometry')):
            part=armor['parts'][side]['upper'] if segment=='upper' else armor['continuous_forearms'][side]
            element=bb_mesh(part,name=side+suffix+'_armor',texture_index=ti,texture_width=tw,texture_height=th)
            model['elements'].append(element);g[side+suffix]['children']=[element['uuid']]
    bindings=[b for b in registry['bindings'] if b['view']=='fp' and b['body_clip']=='fp/'+name]
    assert len(bindings)<=1
    binding=bindings[0] if bindings else None
    previous_clip_path=ASSETS/f'guardian_animations/fp/{name}.json';previous_clip=load(previous_clip_path)
    if binding:assert ref(previous_clip_path)['sha256']==binding['body_sha256']
    clip_path=conversion/f'runtime/{name}.json';clip=load(clip_path)
    assert clip['source_clip']==previous_clip['source_clip'] and clip['source_primary_sha256']==previous_clip['source_primary_sha256']
    prop_evidence=None
    if binding:
        mounts=[b for b in shields['bindings'] if b['key']['view']=='fp' and b['key']['body_clip']=='fp/'+name]
        if mounts:prop_evidence=attach_forearm_shield(model,animation,g,binding,mounts[0],armor,clip)
        else:
            adapter=next(b for b in grips['bindings'] if b['key']['view']=='fp' and b['key']['body_clip']=='fp/'+name)
            prop_evidence=attach_prop(model,animation,g,binding,adapter,clip,previous_clip)
    primary_path=_project_path(Path(source_row['primary']['path']))
    assert ref(primary_path)==source_row['primary']
    if clip.get('MC_shoulder_width_pixels'):torso_space_reference(model,animation,tag,primary_path)
    edit_rebase=rebase_edit_pose(model,animation)
    camera=dict(name='MC_FP_CAMERA',uuid=uid('MC_FP_CAMERA'),type='camera',position=[0,0,0],
        rotation=[0,0,0],fov=70,aspect_ratio=[3,2],linked_preview='main',camera_linked=True,visibility=False)
    camera_rig=group('CAMERA_RIG',children=[camera['uuid']]);camera_rig['export']=False
    model['elements'].append(camera);model['outliner'].append(camera_rig)
    model['editor_state']=dict(mode='animate',tool='move_tool',selected_elements=[],selected_groups=[],
        mesh_selection={},selected_texture=model['textures'][0]['uuid'],
        previews=dict(main=dict(position=[0,0,0],target=[0,0,-16],
        orthographic=False,zoom=1,angle=None)))
    near=.8;far=3072.
    admitted_actions=[p['action'] for p in load(ASSETS/'guardian_fp_profiles.json')['profiles'] if p['source_clip']==tag]
    assert admitted_actions
    model['d2_fp_edit']=dict(schema=1,skill_zh=label,source_clip=tag,action=source_row['action'],
        actions=admitted_actions,
        camera=dict(position=[0,0,0],rotation=[0,0,0],forward=[0,0,-1],up=[0,1,0],
            vertical_fov=70,aspect=[3,2],near=near,far=far,units_per_block=16),
        runtime_depth_blocks=0,source_pose_curve_preserved=True,
        file_key_encoding='Frame0 static bind plus position/Euler residuals and geometry scale ratios',
        edit_pose_frame0_rebase=edit_rebase,
        hand_geometry_bind='Historical HandGeometry frame retained without visible children; source Hand and prop frames remain independent of it',
        anatomical_limb_bind=clip.get('anatomical_limb_geometry_bind',False),MC_shoulder_width_pixels=clip.get('MC_shoulder_width_pixels'),
        visible_geometry_policy='upper_and_continuous_forearm_no_separate_wrist_surface',
        source_Hand_role='semantic grip frame and prop rotation only; no separate rendered hand',
        palm_position_policy='Fixed on lower-arm axis at elbow + 1.25 * source lower length; source Hand rotation retained for prop R',
        runtime_assets_modified=False)
    camera_samples=[a for c in receipt['captures'] for a in c.get('arms',[]) if a['sourceClip']==tag]
    camera_sample_same_clip=bool(camera_samples)
    if not camera_samples:
        assert allow_shared_camera,'No measured hand-pass for '+tag+'; explicitly allow shared MC camera measurement to export an untested clip'
        camera_samples=[a for c in receipt['captures'] for a in c.get('arms',[])]
    assert camera_samples
    assert all(np.max(np.abs(np.array(a['parentToCamera']).reshape(4,4,order='F')-np.eye(4)))<1e-6 for a in camera_samples)
    P=np.array(camera_samples[0]['projection']).reshape(4,4,order='F')
    assert abs(math.degrees(2*math.atan(1/P[1,1]))-70)<1e-4 and abs(P[1,1]/P[0,0]-1.5)<1e-6
    target=out/(slug+'.bbmodel');save(target,model)
    return dict(skill_zh=label,source_clip=tag,output=ref(target),animation=name,
        source_duration_seconds=animation['length'],MC_runtime_duration_ticks=clip['source_end_ticks'],
        source_BB=ref(conversion/'guardian_native_independent_fp_melee.bbmodel'),
        source_runtime=ref(clip_path),previous_runtime=ref(previous_clip_path),source_armor=ref(armor_path),
        source_primary=source_row['primary'],armor_geometry={s:a['diagnostics'] for s,a in armor['arms'].items()},
        prop=prop_evidence,has_runtime_prop_binding=binding is not None,
        representative_armor_only=True,source_skill_class=source_row['route'].get('skill',{}).get('character_class',
            'shared_blink' if source_row['route'].get('family_inventory_hashes') else 'shared_grenade'),
        anatomical_limb_bind=clip.get('anatomical_limb_geometry_bind',False),MC_shoulder_width_pixels=clip.get('MC_shoulder_width_pixels'),
        visible_geometry_policy='upper_and_continuous_forearm_no_separate_wrist_surface',
        source_Hand_geometry_visible=False, source_Hand_prop_rotation_retained=True,
        camera_measured_parent_identity=True,camera_sample_same_clip=camera_sample_same_clip,
        camera_measurement_scope='same_clip_hand_pass' if camera_sample_same_clip else 'shared_MC_hand_pass_only_clip_not_captured',
        camera_fov=70,camera_aspect=[3,2],
        camera_near_BB_units=near,camera_far_BB_units=far,
        editor_state_valid_for_Blockbench5=True,edit_mode_default_is_action_frame0=True,
        edit_pose_frame0_rebase=edit_rebase,
        original_D2_camera_dispatch_verified=False,actual_client_rerun=False,
        runtime_assets_modified=False,visual_acceptance=False,admitted_runtime_actions=admitted_actions)


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True)
    ap.add_argument('--conversion',type=Path,action='append',help='Fresh FP conversion directory; repeat for melee and grenade batches')
    ap.add_argument('--all',action='store_true',help='Export every clip in the specified conversions; default is the two accepted examples')
    ap.add_argument('--receipt',type=Path,default=BATCH/'client_hand_batch_run1/receipt.json',help='Existing MC hand-pass camera measurement; not a new visual acceptance')
    ap.add_argument('--allow-shared-camera-measurement',action='store_true',help='For an untested clip, use other clips\' measured common MC hand pass; record that the new clip was not captured')
    args=ap.parse_args();out=args.out.resolve();out.mkdir(parents=True,exist_ok=False)
    conversions=args.conversion or ([CONVERSION,BATCH/'anatomical_retarget_run1/grenade',
        BATCH/'blink_fp_run1/converted_run1',BATCH/'legacy_fp_routes_run1/combo_converted_run1'] if args.all else [CONVERSION])
    registry=load(ASSETS/'guardian_skill_meshes.json');grips=load(ASSETS/'guardian_skill_grip_adapters.json')
    shields=load(ASSETS/'guardian_skill_shield_mounts.json')
    receipt=load(args.receipt);results=[];seen=set()
    known={'80A8A5B3':('飞锤','brave_titan','throwing_hammer_fp'),
        '80A8A5B6':('加重飞刀','daring_hunter','weighted_knife_fp')}
    for conversion in conversions:
        conversion=conversion.resolve();index=load(conversion/'output_index.json')
        base_path=conversion/'guardian_native_independent_fp_melee.bbmodel';base=load(base_path)
        assert ref(base_path)==index['blockbench']
        for row in index['clips']:
            tag=row['tag']
            if not args.all and tag not in known:continue
            assert tag not in seen;seen.add(tag)
            if tag in known:label,armor_set,slug=known[tag]
            elif tag=='80A8A59E':label,armor_set,slug='闪现（猎人/术士共享）','daring_hunter','blink_fp'
            elif tag=='80A8A5A3':label,armor_set,slug='组合打击','daring_hunter','combination_blow_fp'
            else:
                skill=row['route'].get('skill',{});character=skill.get('character_class','titan')
                armor_set={'titan':'brave_titan','hunter':'daring_hunter','warlock':'wise_warlock'}[character]
                label=skill.get('name_zh',{'80A8A59C':'站姿手雷投掷（共享）','80A8A59B':'蹲姿手雷投掷（共享）'}.get(tag,tag))
                slug=row['name']
            results.append(export(out,tag,label,armor_set,slug,registry,grips,shields,base,receipt,conversion,row,args.allow_shared_camera_measurement))
    assert results and (args.all or seen==set(known))
    companion=_project_path(Path(__file__)).with_name('d2_fp_edit_camera.js')
    shutil.copy2(companion,out/companion.name)
    (out/'source_tools').mkdir()
    for tool in (_project_path(Path(__file__)),_project_path(Path(__file__)).with_name('fp_bb_armor_geometry.py')):
        shutil.copy2(tool,out/'source_tools'/tool.name)
    save(out/'export_index.json',dict(schema=1,tool=ref(_project_path(Path(__file__))),
        executed_tool=ref(out/'source_tools'/_project_path(Path(__file__)).name),
        executed_armor_geometry_tool=ref(out/'source_tools'/'fp_bb_armor_geometry.py'),clips=results,
        camera_companion=ref(out/companion.name),
        purpose='User editable first-person batch based on accepted run6; no claim that occlusion is repaired',
        camera_measurement_receipt=ref(args.receipt),
        source_version='245048.26.10.05.2202.v500_live.main'))
    print(json.dumps(dict(outputs=[r['output']['path'] for r in results]),ensure_ascii=False))


if __name__=='__main__':main()
