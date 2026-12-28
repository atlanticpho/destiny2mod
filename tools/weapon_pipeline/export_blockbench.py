"""Portable mesh editor file plus independent native-pose expectations for QA."""
import argparse
import base64
import json
from pathlib import Path
import uuid
import numpy as np
from export_animations import transform, fixed_number

WEAPON_ID='mountaintop'
def uid(name):return str(uuid.uuid5(uuid.NAMESPACE_URL,'destiny2/'+WEAPON_ID+'/'+name))
def read(p):return json.loads(p.read_text(encoding='utf-8-sig'))
def main():
    global WEAPON_ID
    p=argparse.ArgumentParser();p.add_argument('root',type=Path);p.add_argument('--weapon',default='mountaintop');p.add_argument('--object-space',action='store_true')
    p.add_argument('--converted-directory',type=Path);p.add_argument('--decoded-directory',type=Path)
    p.add_argument('--composed-directory',type=Path)
    p.add_argument('--static',action='store_true',help='Export the source mesh only; do not require or synthesize animations')
    p.add_argument('--skeleton-path',type=Path);p.add_argument('--camera-index',type=int,default=2)
    args=p.parse_args();root=args.root;out=args.converted_directory or root/'converted'
    if not args.static:
        from source_export_guards import require_current_pose_decoder
        require_current_pose_decoder()
    if not args.weapon.replace('_','').isalnum():raise ValueError('Invalid weapon identifier')
    WEAPON_ID=args.weapon
    geo=read(out/f'geo_models/gun/{WEAPON_ID}_geo.json')['minecraft:geometry'][0]
    rig=read(out/'rig.json')
    animations={} if args.static else read(out/f'animations/{WEAPON_ID}_native.animation.json')['animations']
    w,h=geo['description']['texture_width'],geo['description']['texture_height']
    pos=lambda v:[-v[0],v[1],v[2]]
    rot=lambda v:[-v[0],-v[1],v[2]]
    groups={b['name']:dict(name=b['name'],uuid=uid(b['name']),origin=pos(b['pivot']),
                rotation=rot(b.get('rotation',[0,0,0])),export=True,visibility=True,isOpen=False,children=[])
            for b in geo['bones']}
    tree=[];elements=[]
    for b in geo['bones']:
        group=groups[b['name']]
        (groups[b['parent']]['children'] if b.get('parent') else tree).append(group)
        for i,cube in enumerate(b.get('cubes',[])):
            start=np.array(cube['origin']);end=start+cube['size']
            a=np.array(pos(start));z=np.array(pos(end))
            ident=uid('cube/'+b['name']+'/'+str(i));group['children'].append(ident)
            # These are editor arm proxies. Distinct untextured colours keep
            # both arms legible without sampling arbitrary pixels of the gun atlas.
            elements.append(dict(name=b['name'].replace('_pos','')+'_preview',uuid=ident,type='cube',
                origin=pos(b['pivot']),rotation=[0,0,0],
                **{'from':np.minimum(a,z).tolist(),'to':np.maximum(a,z).tolist()},
                box_uv=False,color=3 if b['name']=='lefthand_pos' else 5,
                faces={face:dict(uv=[0,0,4,12],texture=False) for face in ('north','east','south','west','up','down')},
                visibility=True,export=True,shade=True))
        if 'poly_mesh' not in b:continue
        mesh=b['poly_mesh'];vertices={f'v{i}':pos(v) for i,v in enumerate(mesh['positions'])};faces={}
        for i,poly in enumerate(mesh['polys']):
            keys=[f'v{c[0]}' for c in poly]
            faces[f'f{i}']=dict(vertices=keys,uv={key:[mesh['uvs'][c[2]][0]*w,(1-mesh['uvs'][c[2]][1])*h]
                                                for key,c in zip(keys,poly)},texture=0)
        ident=uid('mesh/'+b['name']);group['children'].append(ident)
        elements.append(dict(name=b['name'],uuid=ident,type='mesh',origin=[0,0,0],rotation=[0,0,0],
                             vertices=vertices,faces=faces,color=0,visibility=True,export=True,shade=True))
    anims=[];sounds=read(out/'sounds.json') if (out/'sounds.json').exists() else {}
    for name,a in animations.items():
        animators={}
        for bone,channels in a['bones'].items():
            keyframes=[]
            for channel,keys in channels.items():
                for time,value in keys.items():
                    value=list(map(float,value))
                    value=rot(value) if channel=='rotation' else pos(value) if channel=='position' else value
                    keyframes.append(dict(channel=channel,time=float(time),data_points=[dict(zip('xyz',map(fixed_number,value)))],interpolation='linear'))
            animators[uid(bone)]=dict(name=bone,type='bone',keyframes=keyframes)
        effects=[]
        for time,value in a.get('sound_effects',{}).items():
            sound=value['effect'];definition=sounds.get(sound.split(':')[-1])
            if not definition:raise ValueError('Animation sound has no definition: '+sound)
            media=definition['sounds'][0];media=media['name'] if isinstance(media,dict) else media
            file=out/'sounds'/(media.split(':')[-1]+'.ogg')
            if not file.exists():raise FileNotFoundError(file)
            effects.append(dict(channel='sound',time=float(time),uuid=uid(name+'/'+time+'/'+sound),weapon_pipeline_audio=True,
                                data_points=[dict(effect=sound,file=str(file.resolve()))]))
        if effects:animators['effects']=dict(name='effects',type='effect',keyframes=effects)
        anims.append(dict(name=name,uuid=uid(name),length=a['animation_length'],loop='once',override=False,snapping=120,animators=animators))
    image=out/f'textures/gun/uv/{WEAPON_ID}.png'
    if args.static and not image.exists():image=out/f'textures/{WEAPON_ID}.png'
    model=dict(meta=dict(format_version='5.0',model_format='free',box_uv=False),name=WEAPON_ID+(' - source mesh' if args.static else ' - native'),
        model_identifier=WEAPON_ID,resolution=dict(width=w,height=h),elements=elements,outliner=tree,animations=anims,
        textures=[dict(uuid=uid('texture'),name=WEAPON_ID+'.png',id='0',width=w,height=h,uv_width=w,uv_height=h,
                       render_mode='default',source='data:image/png;base64,'+base64.b64encode(image.read_bytes()).decode())])
    suffix='static' if args.static else 'native'
    path=out/f'{WEAPON_ID}_{suffix}.bbmodel';path.write_text(json.dumps(model,separators=(',',':')))
    if args.static:
        print(path)
        return
    E=np.eye(4);E[:3,:3]=np.array([[0,-1,0],[0,0,1],[-1,0,0]])
    ref_inv=np.linalg.inv(rig.get('reference_camera_gun',np.eye(4)));expected={}
    fp=read(args.skeleton_path or root/'source/first_person_skeleton.json');hashes={int(b['hash'],16):b['index'] for b in fp}
    for name,a in animations.items():
        tag=name.split('.')[-1].upper();sample=(args.decoded_directory or root/'animation_research/decoded')/f'{tag}.npz'
        if args.composed_directory:
            report=read(args.composed_directory/'composition_report.json')
            if tag in {c['clip'] for c in report['clips']}:sample=args.composed_directory/f'{tag}.npz'
        poses=np.load(sample)['object_poses']
        indices=list(range(0,len(poses),2));times=np.linspace(0,a['animation_length'],len(poses))
        row=dict(times=[float(times[i]) for i in indices],bone_uuids=[uid(rig['bone_names'][str(b['index'])]) for b in rig['source']],positions=[],rotation_matrices=[])
        row['hand_contact_positions']={name:[] for name in rig.get('hands',{})}
        row['hand_contact_local']={name:pos((np.array(hand['wrist_point_pixels'])-np.array(hand['rest_pivot_pixels'])).tolist())
                                   for name,hand in rig.get('hands',{}).items()}
        for index in indices:
            pose=poses[index];ci=args.camera_index;camera=np.eye(4) if args.object_space else np.linalg.inv(transform(pose[ci,:4],pose[ci,4:7],pose[ci,7]));positions=[];rotations=[]
            for b in rig['source']:
                value=pose[hashes[int(b['hash'],16)]];pivot=np.eye(4);pivot[:3,3]=b['position']
                m=E@ref_inv@camera@transform(value[:4],value[4:7],value[7])@np.linalg.inv(transform(b['rotation'],b['position'],b['scale']))@pivot@E.T
                positions.append((m[:3,3]*rig.get('units_per_metre',16)).tolist());rotations.append((m[:3,:3]/np.linalg.norm(m[:3,:3],axis=0)).tolist())
            row['positions'].append(positions);row['rotation_matrices'].append(rotations)
            for hand_name,hand in rig.get('hands',{}).items():
                contact=E@ref_inv@camera@np.r_[pose[hand.get('source_contact_bone',hand['source_bone']),4:7],1]
                row['hand_contact_positions'][hand_name].append((contact[:3]*rig['units_per_metre']).tolist())
        expected[name]=row
    (out/f'{WEAPON_ID}_native_expected_poses.json').write_text(json.dumps(expected,separators=(',',':')))
    print(path)

if __name__=='__main__':main()
