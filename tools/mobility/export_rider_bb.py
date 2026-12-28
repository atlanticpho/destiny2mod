"""Editable connected MC rider hierarchy plus the unchanged original Sparrow mesh.

The runtime model has sibling parts; the authoring model parents neck/shoulders
to the torso. A future import must flatten evaluated world transforms, not use
the older flat Guardian importer on these parent-relative keys.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import base64, copy, hashlib, json, sys, uuid
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation as R
from PIL import Image

ROOT=_project_path(Path(__file__)).resolve().parents[2]
OUT=_project_path(ROOT/'art/mobility/sparrow_rider_20261001')
ASSETS=_project_path(ROOT/'src/main/resources/assets/destiny2mod')
def uid(name):return str(uuid.uuid5(uuid.NAMESPACE_URL,'destiny2mod/sparrow-rider-editor/'+name))
def main():
    OUT.mkdir(parents=True,exist_ok=True)
    path=OUT/'sparrow_rider_edit.bbmodel'
    if path.exists():raise FileExistsError('Protect artist edits: choose a new output directory before regenerating')
    clip=json.loads((ASSETS/'guardian_animations/sparrow/rider.json').read_text())
    source=json.loads((_project_path(ROOT/'art/guardian_animations/guardian_barricades_mc_rig.bbmodel')).read_text())
    groups={g['name']:copy.deepcopy(g) for g in source['groups']}
    for g in groups.values():g.update(uuid=uid(g['name']),children=[],locked=False,selected=False,isOpen=True)
    groups.pop('body__bend');groups['torso']['origin']=[0,-12,0]
    groups['hips']=dict(name='hips',uuid=uid('hips'),origin=[0,-12,0],rotation=[0,0,0],children=[],export=True,visibility=True)
    elements=[];by_name={}
    for e in source['elements']:
        e=copy.deepcopy(e);e['uuid']=uid(e['name']);e.update(visibility=True,locked=False)
        lo=np.minimum(e['from'],e['to']);hi=np.maximum(e['from'],e['to'])
        if e['name'].endswith('_upper_arm'):lo[1]=-24;hi[1]=-18
        if e['name'].endswith('_forearm'):lo[1]=-18;hi[1]=-12
        e['from']=lo.tolist();e['to']=hi.tolist();elements.append(e);by_name[e['name']]=e['uuid']
    def node(name,children):
        g=copy.deepcopy(groups[name]);g['children']=children;return g
    def limb(side,part,upper,lower):
        name=side+part
        return node(name,[by_name[side+'_'+upper],node(name+'__bend',[by_name[side+'_'+lower]])])
    tree=[node('rig',[node('hips',[
        node('torso',[by_name['chest'],by_name['waist'],node('head',[by_name['head_cube']]),
                      limb('left','Arm','upper_arm','forearm'),limb('right','Arm','upper_arm','forearm')]),
        limb('left','Leg','thigh','shin'),limb('right','Leg','thigh','shin')])])]
    animators={}
    def key(name,kind,values):
        # Blockbench animation X/Y rotation channels invert mesh Euler axes.
        if kind == 'rotation': values = [-values[0], -values[1], values[2]]
        a=animators.setdefault(uid(name),dict(name=name,type='bone',keyframes=[]))
        a['keyframes'].append(dict(uuid=uid(name+'/'+kind),channel=kind,time=0,interpolation='linear',
                                  data_points=[dict(zip('xyz',[str(round(float(v),7)) for v in values]))]))
    rotations={p:R.from_euler('xyz',clip['tracks'][p+'.rotation'][0][1:],degrees=True).as_matrix()
               for p in ['torso','head','leftArm','rightArm','leftLeg','rightLeg']}
    key('hips','position',[0,2.4,0]);key('torso','rotation',clip['tracks']['torso.rotation'][0][1:])
    for part in ['head','leftArm','rightArm','leftLeg','rightLeg']:
        local=rotations['torso'].T@rotations[part] if part in ['head','leftArm','rightArm'] else rotations[part]
        key(part,'rotation',R.from_matrix(local).as_euler('xyz',degrees=True))
        if part+'.bend' in clip['tracks']:
            axis,angle,_=clip['tracks'][part+'.bend'][0][1:];axis=np.deg2rad(-axis)
            bend=R.from_rotvec(np.array([np.cos(axis),0,np.sin(axis)])*np.deg2rad(angle))
            key(part+'__bend','rotation',bend.as_euler('xyz',degrees=True))
    mesh=json.loads((ASSETS/'models/sparrow/wayfarer_zero.json').read_text())
    texture=ASSETS/'textures/entity/sparrow/wayfarer_zero.png';w,h=Image.open(texture).size
    # Match renderer (.9375 player scale), seat (y=.10,z=-.95), and vehicle
    # mesh translation (y=.12,z=-.485). Authoring units are player model pixels.
    verts={f'v{i}':(np.array([v[0],v[1]+.02,v[2]+.465])*16/.9375).tolist() for i,v in enumerate(mesh['vertices'])}
    faces={f'f{i}':dict(vertices=[f'v{j}' for j in t],uv={f'v{j}':[mesh['vertices'][j][6]*w,mesh['vertices'][j][7]*h] for j in t},texture=0)
           for i,t in enumerate(mesh['triangles'])}
    elements.append(dict(type='mesh',name='Wayfarer Zero — original reference',uuid=uid('sparrow_mesh'),origin=[0,0,0],rotation=[0,0,0],
                         vertices=verts,faces=faces,visibility=True,export=False,locked=True))
    tree.append(dict(name='REFERENCE_SPARROW',uuid=uid('reference'),origin=[0,0,0],rotation=[0,0,0],children=[uid('sparrow_mesh')],visibility=True,locked=True,export=False))
    model=dict(meta=dict(format_version='4.10',model_format='free',box_uv=False),name='Sparrow rider — connected editing rig',
        model_identifier='sparrow_rider_edit',resolution=dict(width=w,height=h),elements=elements,outliner=tree,
        textures=[dict(uuid=uid('texture'),name=texture.name,id='0',width=w,height=h,uv_width=w,uv_height=h,
                       source='data:image/png;base64,'+base64.b64encode(texture.read_bytes()).decode())],
        animations=[dict(uuid=uid('rider_hold'),name='rider_hold',loop='hold',length=1,snapping=20,override=False,animators=animators)],
        destiny2mod_authoring=dict(schema='connected_sparrow_rider_v1',runtime_clip='sparrow/rider',
            source_sha256=hashlib.sha256((ASSETS/'guardian_animations/sparrow/rider.json').read_bytes()).hexdigest(),
            import_method='Flatten evaluated world transforms; do not use flat guardian importer',reference_only=['REFERENCE_SPARROW']))
    path.write_text(json.dumps(model,ensure_ascii=False,separators=(',',':')),encoding='utf-8')
    # Independent runtime-space poses for the actual Blockbench codec to verify.
    D=np.diag([1.,-1.,-1.]);positions=[];matrices=[];ids=[]
    base={'head':[0,0,0],'torso':[0,0,0],'leftArm':[5,2,0],'rightArm':[-5,2,0],'leftLeg':[1.9,12,0],'rightLeg':[-1.9,12,0]}
    for part in ['head','leftArm','rightArm','leftLeg','rightLeg']:
        p=np.array(base[part])+clip['tracks'][part+'.position'][0][1:]-[0,24,0]
        ids.append(uid(part));positions.append((D@p).tolist());matrices.append((D@rotations[part]).tolist())
        if part+'.bend' in clip['tracks']:
            length=4 if part.endswith('Arm') else 6
            a,angle,_=clip['tracks'][part+'.bend'][0][1:];a=np.deg2rad(-a)
            B=R.from_rotvec(np.array([np.cos(a),0,np.sin(a)])*np.deg2rad(angle)).as_matrix()
            ids.append(uid(part+'__bend'));positions.append((D@(p+rotations[part]@np.array([0,length,0]))).tolist());matrices.append((D@rotations[part]@B).tolist())
    (OUT/'sparrow_rider_edit_expected_poses.json').write_text(json.dumps({'rider_hold':dict(times=[0],bone_uuids=ids,positions=[positions],rotation_matrices=[matrices])}))
    print(path)
if __name__=='__main__':main()
