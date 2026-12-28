"""Package the bound Luxurious Toast clips and original chair/chalice meshes.

Source curves and triangle/UV/normal data are preserved. MC proportions, grip
calibration are MC adapters; native particle IK is not run.
"""
import hashlib, json, shutil
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation as R
from export_emote_tracks import main as export, bone, C, ROOT as BASE

ROOT=Path('E:/A1/mobility/luxurious_toast')
REPO=Path(__file__).resolve().parents[2]
DEST=REPO/'src/main/resources/assets/destiny2mod'
CLIPS={'toast_enter':'80A8B822','toast_loop':'80A8B823','toast_exit':'80A8B824'}
PROP_SCALE_RATIO=32/16
SEAT_FORWARD_OFFSET_SOURCE=np.array([.24,0.,0.])
read=lambda p:json.loads(p.read_text(encoding='utf-8-sig'))
sha=lambda p:hashlib.sha256(p.read_bytes()).hexdigest()

def prop_windows(root,models,clips):
    # Match by the duration of the whole sequence (including its final frame),
    # then follow each Work's actual particle -> model reference. No array ordinal.
    graphs=read(root/'graph/typed_graphs.json')
    geometry={m['particle']:m['model'] for m in models}
    roles={geometry['80C6058E']:'chair',geometry['80C605A8']:'cup'}
    windows={}
    for clip,track in clips.items():
        length=track[-1][0]/20+1/30
        graph,=[v for v in graphs.values() if abs(max(w['start_seconds']+w['duration_seconds'] for w in v['works'])-length)<.005]
        assert sha(root/'graph/raw'/(graph['tag']+'.bin'))==graph['sha256']
        windows[clip]={}
        for work in graph['works']:
            for obj in work.get('particle_entries',[]):
                particle=obj['particle']
                if geometry.get(particle) not in roles or not obj['enabled_reference']:continue
                role=roles[geometry[particle]]
                start=work['start_seconds']
                # The short end-of-stage overlay references the same mesh.
                # Keep its separate material out of the primary shape.
                if role in windows[clip] and windows[clip][role]['start']<=start*20:continue
                windows[clip][role]=dict(sequence=graph['tag'],work=work['index'],particle=particle,
                                         start=round(start*20,4),end=round((start+work['duration_seconds'])*20,4))
        assert set(windows[clip])==set(roles.values())
    return windows

def main():
    export(ROOT,CLIPS)
    standing=np.load(BASE/'decoded/80A8B002.npz')['object_poses'][0]
    seat=np.load(ROOT/'decoded/80A8B823.npz')['object_poses'][0,bone('b_pelvis'),4:7]
    unit=12/standing[bone('b_pelvis'),6]
    # Enlarge the props about their source origin. Move the MC pelvis to the
    # corresponding seat anchor, without scaling the player's limbs. Blend the
    # correction with the original lowering/rising curve, not a new animation.
    seat_shift=C @ (seat*(PROP_SCALE_RATIO-1)+SEAT_FORWARD_OFFSET_SOURCE*PROP_SCALE_RATIO) * unit
    for name,tag in CLIPS.items():
        poses=np.load(ROOT/'decoded'/f'{tag}.npz')['object_poses']
        weight=np.clip((standing[bone('b_pelvis'),6]-poses[:,bone('b_pelvis'),6])/(standing[bone('b_pelvis'),6]-seat[2]),0,1)
        if name=='toast_loop':weight[:]=1
        path=DEST/'guardian_animations/emotes'/f'{name}.json';clip=read(path)
        for key,frames in clip['tracks'].items():
            if key.endswith('.position'):
                values=np.array(frames);values[:,1:]+=weight[:,None]*seat_shift;clip['tracks'][key]=values.tolist()
        clip['description']+=' Props use user-requested 32/16 scale; source pelvis-height curve adapts the seat anchor.'
        path.write_text(json.dumps(clip,separators=(',',':')),encoding='utf-8')
    models=read(ROOT/'graph/particle_models/models.json')
    result={'clips':{},'meshes':{}}
    for name,tag in [('chair','80C6058E'),('cup','80C605A8')]:
        source=next(m for m in models if m['particle']==tag)
        parts=[]
        for p in source['parts']:
            remap={v:i for i,v in enumerate(p['vertex_indices'])}
            parts.append(dict(positions=p['positions'],normals=p['normals'],uv=p['uv'],triangles=[[remap[v] for v in tri] for tri in p['triangles']]))
        result['meshes'][name]=parts
    # The original right hand holds the chalice. Preserve its source rotation
    # relative to the idle grip; apply this to the connected MC forearm socket.
    rest=np.load(ROOT/'decoded/80A8B823.npz')['object_poses'][0,bone('b_r_hand'),:4]
    reference=R.from_quat(rest).as_matrix()
    for name,tag in CLIPS.items():
        poses=np.load(ROOT/'decoded'/f'{tag}.npz')['object_poses']
        track=read(DEST/'guardian_animations/emotes'/f'{name}.json')['tracks']
        upper=R.from_euler('xyz',np.array(track['rightArm.rotation'])[:,1:],degrees=True).as_matrix()
        lower=upper @ R.from_euler('xyz',np.array(track['rightArm.joint_rotation'])[:,1:],degrees=True).as_matrix()
        desired=C @ R.from_quat(poses[:,bone('b_r_hand'),:4]).as_matrix() @ reference.T
        local=lower.transpose(0,2,1) @ desired
        q=R.from_matrix(local).as_quat()
        for i in range(1,len(q)):
            if np.dot(q[i-1],q[i])<0:q[i]*=-1
        result['clips'][name]=np.column_stack((np.array(track['rightArm.rotation'])[:,0],q)).tolist()
    result['windows']=prop_windows(ROOT,models,result['clips'])
    result['scale']=float(unit/16*PROP_SCALE_RATIO)
    target=DEST/'mobility/luxurious_toast.json'
    mats=read(ROOT/'graph/materials/materials.json')
    mat=next(m for m in mats if m['material']=='80C60589')
    tx=next(t for t in mat['stages']['Pixel']['textures'] if t['slot']==0)
    texture=DEST/'textures/mobility/native_vfx'/(tx['tag'].lower()+'.png')
    result['texture']='destiny2mod:'+texture.relative_to(DEST).as_posix()
    target.write_text(json.dumps(result,separators=(',',':'))+'\n',encoding='utf-8')
    shutil.copyfile(tx['file'],texture)
    report=dict(inventory=read(ROOT/'source/inventory_sections.json'),clips=read(ROOT/'decoded/decode_report.json'),
        models=[dict(particle=m['particle'],model=m['model'],container=m['container']) for m in models],
        graph=str(ROOT/'graph/typed_graphs.json'),materials=str(ROOT/'graph/materials/materials.json'),
        shader_sources=['80C60589_Pixel.hlsl','80C605A3_Pixel.hlsl'],
        artifacts={str(p.relative_to(REPO)):sha(p) for p in [target,texture]},
        prop_scale_ratio=PROP_SCALE_RATIO,seat_forward_offset_source=SEAT_FORWARD_OFFSET_SOURCE.tolist(),seat_shift_model_pixels=seat_shift.tolist(),
        adapters=['MC body proportions and idle-grip calibration; user 32/16 prop scale and source-height-driven seat alignment','Original source normals, UVs, noise and Fresnel/color constants; scene-depth and engine exposure adapted','MC phase clocks for source enter/loop/exit with original mesh Work windows; no native particle VM or hand IK claim'])
    (REPO/'docs/mobility/luxurious-toast-source.json').write_text(json.dumps(report,indent=2,ensure_ascii=False)+'\n',encoding='utf-8')
    print('Packaged original chair, chalice, texture, and three clips')

if __name__=='__main__':main()
