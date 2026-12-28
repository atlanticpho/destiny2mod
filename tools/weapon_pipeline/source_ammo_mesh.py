"""Extract an intact loading round from source b_ammo geometry.

Some source b_ammo meshes include a loading carrier and repeated rounds. Weld
UV seams for connectivity, retain a complete repeated component and its caps,
and choose the instance aligned with the authored muzzle. This is an explicit
MC projectile-display adapter, not recovery of a native projectile entity.
"""
import copy
import numpy as np
from scipy.spatial.transform import Rotation
from decode_action_selectors import fnv


def components(mesh):
    points=np.asarray(mesh['positions']);parents=list(range(len(points)));weld={}
    def root(i):
        while parents[i]!=i:
            parents[i]=parents[parents[i]];i=parents[i]
        return i
    def union(a,b):parents[root(a)]=root(b)
    for i,p in enumerate(points):union(i,weld.setdefault(tuple(np.round(p,4)),i))
    for face in mesh['polys']:
        for v in face[1:]:union(face[0][0],v[0])
    groups={}
    for face in mesh['polys']:groups.setdefault(root(face[0][0]),[]).append(face)
    result=[]
    for faces in groups.values():
        ids=sorted({v[0] for f in faces for v in f});p=points[ids]
        spectrum=np.linalg.svd(p-p.mean(0),compute_uv=False)/len(p)**.5
        result.append(dict(faces=faces,vertices=ids,points=p,center=p.mean(0),spectrum=spectrum))
    return result


def subset(bone,faces):
    result=copy.deepcopy(bone);mesh=result['poly_mesh'];maps=[]
    for column,field in enumerate(('positions','normals','uvs')):
        ids=sorted({v[column] for f in faces for v in f});maps.append({old:new for new,old in enumerate(ids)})
        mesh[field]=[mesh[field][i] for i in ids]
    mesh['polys']=[[[maps[c][v[c]] for c in range(3)] for v in f] for f in faces]
    return result


def loading_round(geo,rig,muzzle):
    ammo=[b for b in rig['source'] if int(b['hash'],16)==int(fnv('b_ammo'),16)]
    if len(ammo)!=1:raise ValueError('No unique source b_ammo joint')
    parent=rig['bone_names'][str(ammo[0]['index'])]
    bones=[b for b in geo['bones'] if b.get('parent')==parent and b.get('poly_mesh')]
    if not bones:raise ValueError('Source loading-round mesh absent')
    separated=[(b,components(b['poly_mesh'])) for b in bones]
    repeats=[]
    for bone,parts in separated:
        volumes=[p for p in parts if p['spectrum'][-1]>.001]
        signatures={}
        for part in volumes:signatures.setdefault((len(part['vertices']),len(part['faces'])),[]).append(part)
        for group in signatures.values():
            if len(group)<2:continue
            reference=group[0]
            if not all(np.allclose(p['spectrum'],reference['spectrum'],rtol=.04,atol=.002) for p in group):continue
            repeats.append((bone,group))
    if not repeats:
        # A unique compact round is the pre-existing single-loading-round route.
        # Do not accept a carrier with unmatched repeated planar end caps.
        if any(len(parts)>3 for _,parts in separated):raise ValueError('Unresolved multi-round source ammo geometry')
        return copy.deepcopy(bones),dict(joint=ammo[0]['hash'],mode='single_loading_round')
    position=np.asarray(muzzle['pivot']);axis=Rotation.from_euler('xyz',muzzle.get('rotation',[0,0,0]),degrees=True).apply([0,0,-1])
    def distance(p):
        delta=p['center']-position
        return np.linalg.norm(delta-axis*np.dot(delta,axis))
    # Several rounds can share one connected decoration. The most repeated
    # intact topology identifies individual rounds, not the shared decoration.
    reference=max(repeats,key=lambda entry:(len(entry[1]),len(entry[1][0]['vertices'])))[1]
    ranking=sorted(reference,key=distance)
    if distance(ranking[0])+.001>=distance(ranking[1]):raise ValueError('No unique loading round aligned with source muzzle')
    chosen=ranking[0];spacing=min(np.linalg.norm(p['center']-chosen['center']) for p in reference if p is not chosen)
    if distance(chosen)>spacing*.35:raise ValueError('Source loading round does not align with source muzzle')
    selected=[];evidence=[]
    def transverse_radius(part):
        offsets=part['points']-part['center']
        return max(np.linalg.norm(offsets-np.outer(offsets@axis,axis),axis=1))
    for bone,parts in separated:
        faces=[]
        for p in parts:
            # Match transverse position, allowing separate nose/base caps along
            # the same round axis. Exclude the shared loading carrier itself.
            delta=p['center']-chosen['center'];transverse=delta-axis*np.dot(delta,axis)
            if np.linalg.norm(transverse)>spacing*.25:continue
            if transverse_radius(p)>transverse_radius(chosen)*1.5:continue
            faces.extend(p['faces'])
        if faces:
            selected.append(subset(bone,faces));evidence.append(dict(mesh=bone['name'],faces=len(faces),source_faces=len(bone['poly_mesh']['polys'])))
    if not selected:raise ValueError('No complete source round component selected')
    return selected,dict(joint=ammo[0]['hash'],mode='repeated_loading_round',instances=len(reference),
        source_center=chosen['center'].tolist(),muzzle_distance=float(distance(chosen)),parts=evidence,
        native_projectile_entity_recovered=False,adapter='Intact original loading round nearest the authored muzzle axis; carrier excluded')
