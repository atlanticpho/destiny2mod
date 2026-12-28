"""Calibrate only the Minecraft page mannequin against the project's pose checks.

No image, animation track, skeleton, camera or effect is emitted. The scale and
translation register the MC actor; the other coefficients fit MC arm dimensions.
Run with a directory of matching pose-check .poses.npz files. Default is read-only.
"""
import argparse, ast, json, hashlib, sys
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation

ROOT = Path(__file__).resolve().parents[3]
SCENES = ROOT / "src/main/resources/assets/destiny2mod/native_skills/subclass_scenes"
MC_TO_SCENE = np.array([[0.,1.,0.],[0.,0.,-1.],[-1.,0.,0.]])
UNIT = .9375 / 16

def load(path):
    return json.loads(path.read_text("utf8"))

def measure(doc, archive, roles, bones):
    indices = {k:list(archive["names"]).index(int(v,16)) for k,v in roles.items()}
    points = archive["poses"][:,:,4:7].astype(float)
    tracks = doc["tracks"]
    def track(key):
        samples = np.array(tracks[key])
        np.testing.assert_allclose(samples[:,0],archive["seconds"]*20,atol=1e-5)
        return samples[:,1:]
    def rotation(key):
        return Rotation.from_euler("xyz",track(key),degrees=True).as_matrix()
    def source(name):
        return points[:,indices[name]]
    def mc(xyz):
        return (xyz-[0,24,0]) @ MC_TO_SCENE * UNIT

    pelvis = rotation("torso.rotation")
    chest = pelvis @ rotation("torso.joint_rotation")
    shoulders = {side:mc(track(side+"Arm.position")+[x,2,0])
                 for side,x in (("left",5),("right",-5))}
    model = np.stack([mc(track("head.position")-[0,4,0]),*shoulders.values(),
                      mc(track("torso.position")+pelvis@[0,12,0])],axis=1)
    reference = np.stack([source(k) for k in ("head","leftArm","rightArm","pelvis")],axis=1)
    # One similarity fit, with the authored orientation held fixed.
    a,b = model.mean((0,1)),reference.mean((0,1))
    scale = ((model-a)*(reference-b)).sum()/np.square(model-a).sum()
    shift = b-a*scale
    # The similarity fit establishes the dimensions, but a fixed translation
    # cannot follow the actual pelvis. Preserve the shoulder -> wrist chain
    # independently of this rigid correction. Only adapter deltas are stored.
    root = source("pelvis") - (model[:,3]*scale+shift)
    result = dict(scale=scale,translation=shift.tolist())
    channels=[root]
    errors = {}
    for side,anchor in shoulders.items():
        shoulder,elbow,wrist = [source(side+bone) for bone in ("Arm","Forearm","Hand")]
        upper = rotation(side+"Arm.rotation")
        lower = upper @ rotation(side+"Arm.joint_rotation")
        # The MC arm cuboid spans -2..10 with one elbow at 4.
        # The source wrist is an endpoint for the six remaining pixels.
        # Never rotate or subdivide the end of the MC forearm.
        lengths = np.array([np.linalg.norm(v,axis=1).mean()
                            for v in (elbow-shoulder,wrist-elbow)])
        offset = (shoulder-(anchor*scale+shift+root)) @ MC_TO_SCENE.T
        correction = np.einsum("nji,nj->ni",chest,offset)
        index=indices[side+"Hand"]
        assert int(bones[index]["name_hash"],16)==int(archive["names"][index])
        channels.append(correction/(scale*.9375))
        predicted = anchor*scale+shift+root+(np.einsum("nij,nj->ni",chest,correction)+upper[:,:,1]*lengths[0]+lower[:,:,1]*lengths[1])@MC_TO_SCENE
        diff = np.linalg.norm(predicted-wrist,axis=1)
        errors[side] = float(diff.max())
        if diff.max()>.02:
            raise ValueError((doc["source_clip"],side,"wrist drift in scene units",diff.max()))
        if side=="left":
            result.update(upper=lengths[0]/(4*UNIT*scale),lower=lengths[1]/(6*UNIT*scale))
        else:
            np.testing.assert_allclose(lengths,[result["upper"]*4*UNIT*scale,result["lower"]*6*UNIT*scale],atol=.0001)
    ticks=archive["seconds"]*20
    np.testing.assert_allclose(ticks,np.arange(len(ticks))*ticks[1],atol=1e-5)
    result["step_ticks"]=float(ticks[1])
    result["deltas"]=np.column_stack(channels).round(7).tolist()
    return result,errors

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('checks',type=Path)
    parser.add_argument('--apply',action='store_true')
    args=parser.parse_args()
    src=Path(__file__).with_name("retarget_current_marksman_tp_candidate.py")
    roles=ast.literal_eval(next(n.value for n in ast.parse(src.read_text("utf8")).body
          if isinstance(n,ast.Assign) and getattr(n.targets[0],"id","")=="ROLE_HASHES"))
    sys.path.insert(0,str(ROOT/'tools'))
    from workspace_paths import resolve_project_path
    bones=load(Path(resolve_project_path(ROOT/'art/abilities/d2_skills_245048_20261010'))/'player_structure.json')["skeletons"][0]["bones"]
    records=load(args.checks.parent/'conversion.json')["bodies"]
    jobs={}
    for scene in sorted(SCENES.glob('*/scene.json')):
        key=load(scene)["body_clip_file"]
        if key in jobs:continue
        path=ROOT/"src/main/resources/assets"/key.replace(":","/")
        doc=load(path)
        with np.load(args.checks/(doc["source_clip"]+".poses.npz")) as archive:
            record=records[doc['source_clip']]
            assert record['source']['sha256']==doc['source_sha256'].lower()
            assert hashlib.sha256(archive['poses'].tobytes()).hexdigest()==record['pose_sha256']
            coefficients,errors=measure(doc,archive,roles,bones)
        print(key,errors)
        text=path.read_text('utf8').rstrip()
        # Preserve all existing track bytes and their keyframe precision.
        marker=',"menu_registration":'
        if "menu_registration" in doc:
            assert marker in text and list(doc)[-1]=="menu_registration"
            text=text[:text.rindex(marker)]+'}'
        updated=text[:-1]+marker+json.dumps(coefficients,separators=(',',':'),allow_nan=False)+'}\n'
        assert load(path)["tracks"]==json.loads(updated)["tracks"]
        jobs[key]=(path,updated)
    if args.apply:
        for path,updated in jobs.values():
            path.write_bytes(updated.encode("utf8"))

if __name__=="__main__":
    main()
