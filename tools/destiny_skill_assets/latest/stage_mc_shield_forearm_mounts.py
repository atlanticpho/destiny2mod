"""Stage four explicit MC shield forearm mounts using each original disk mesh.

This is an MC geometric attachment policy, not a recovered grip/native dispatch.
Only staged evidence/candidate files are written. Original mesh, source socket,
body animations and live renderer/registry are read-only.
"""
import argparse
import json
from pathlib import Path

import audit_skill_held_grips as audit
import numpy as np


def segment_distances(a,b,c,d):
    """Squared distance from each independent segmentAB to one segmentCD."""
    u,v,r=b-a,d-c,a-c
    aa=np.sum(u*u,1);ee=float(v@v);bb=u@v;cc=np.sum(u*r,1);ff=r@v
    denominator=aa*ee-bb*bb
    s=np.clip(np.divide(bb*ff-cc*ee,denominator,out=np.zeros_like(aa),where=abs(denominator)>1e-20),0,1)
    t=(bb*s+ff)/ee
    below,above=t<0,t>1
    s[below]=np.clip(-cc[below]/np.maximum(aa[below],1e-20),0,1)
    s[above]=np.clip((bb[above]-cc[above])/np.maximum(aa[above],1e-20),0,1)
    t=np.clip(t,0,1)
    return np.sum((r+s[:,None]*u-t[:,None]*v)**2,1)


def triangle_box_distance(p,t,lo,hi):
    """Exact triangle-surface/AABB distance via face, vertex and edge features."""
    q=p[t]
    if audit.intersect_box(q,(lo+hi)/2,(hi-lo)/2):return 0.
    closest=np.clip(p,lo,hi)
    minimum=float(np.min(np.sum((p-closest)**2,1)))
    corners=np.array([[x,y,z] for x in [lo[0],hi[0]] for y in [lo[1],hi[1]] for z in [lo[2],hi[2]]])
    for point in corners:
        minimum=min(minimum,audit.closest_point(point,q)[0]**2)
    starts=np.concatenate([q[:,0],q[:,1],q[:,2]])
    ends=np.concatenate([q[:,1],q[:,2],q[:,0]])
    for i in range(8):
        for axis in range(3):
            j=i^(1<<axis)
            if i<j:minimum=min(minimum,float(segment_distances(starts,ends,corners[i],corners[j]).min()))
    return float(np.sqrt(minimum))


def armor_profiles():
    result=[]
    for path in sorted((audit.ASSETS/"armor_models").glob("*/*/gauntlets.json")):
        j=json.loads(path.read_bytes())
        p=np.concatenate([np.array(b["vertices"]).reshape(-1,8)[:,:3] for b in j["batches"] if b["bone"]=="left_arm" and b["segment"]=="lower"])
        result.append(dict(name="armor_"+str(path.relative_to(audit.ASSETS/"armor_models")).replace("/","_").replace("\\","_").replace(".json",""),
                           armor=True,slim=False,actual_bounds=[p.min(0).tolist(),p.max(0).tolist()],source=audit.ref(path)))
    return result


def profile_bounds(view,profile,length):
    if profile["armor"]:
        lo,hi=np.array(profile["actual_bounds"])
        if view=="fp":
            lo[1]=(lo[1]-.25)*length/8
            hi[1]=(hi[1]-.25)*length/8
        center_y=6/16 if view=="tp" else 2*length/(8*16)
    elif view=="tp":
        lo=np.array([-1/16,4/16,-2/16])
        hi=np.array([(2 if profile["slim"] else 3)/16,10/16,2/16])
        center_y=6/16
    else:
        half=(1.5 if profile["slim"] else 2)/16
        lo=np.array([-half,0.,-2/16]);hi=np.array([half,length/16,2/16])
        center_y=3*length/(8*16)
    return lo,hi,float(center_y)


def disk_frame(p):
    center=(p.min(0)+p.max(0))/2
    values,vectors=np.linalg.eigh(np.cov(p.T))
    axis=int(np.argmax(abs(vectors[:,0])))
    cardinal=np.eye(3)[axis]
    radial=(p-center)-((p-center)@cardinal)[:,None]*cardinal
    radius=np.linalg.norm(radial,axis=1)
    projection=p@cardinal
    central=radius<.2*radius.max();rim=radius>.9*radius.max()
    center_projection=float(np.median(projection[central]));rim_projection=float(np.median(projection[rim]))
    # Each mesh independently has its convex relief dome on negative thin axis.
    # This is explicitly a geometric MC front choice, not native material/IK.
    normal=cardinal*(1 if center_projection>rim_projection else -1)
    u=np.array([1.,0.,0.]);u-=normal*(u@normal);u/=np.linalg.norm(u)
    v=np.cross(normal,u)
    own=np.column_stack([u,v,normal])
    target=np.column_stack([[0.,0.,1.],[0.,-1.,0.],[1.,0.,0.]])
    rotation=target@own.T
    q=audit.Rotation.from_matrix(rotation).as_quat()
    if q[3]<0:q=-q
    centered=(p-center)@rotation.T
    if np.max(abs(rotation@normal-np.array([1.,0.,0.])))>1e-10 or abs(np.linalg.det(rotation)-1)>1e-10:
        raise ValueError("Shield normal/handedness mapping changed")
    return dict(disk_center_mesh_blocks=center.tolist(),PCA_values=values.tolist(),PCA_thin_normal_mesh=vectors[:,0].tolist(),
                thin_cardinal_axis=axis,mesh_outward_relief_normal=normal.tolist(),mesh_roll_guide_axis=u.tolist(),
                relief_center_projection_blocks=center_projection,relief_rim_projection_blocks=rim_projection,
                front_choice="Own original central dome relief points away from rim plane; choose that thin-axis sign as explicit MC outward face. Native front/material dispatch is not claimed.",
                rotation_matrix_column_major=np.block([[rotation,np.zeros((3,1))],[np.zeros((1,3)),np.ones((1,1))]]).flatten(order="F").tolist(),
                rotation_xyzw=q.tolist(),normal_forearm=[1.,0.,0.],roll_guide_forearm=[0.,0.,1.],
                rotated_centered_bounds=[centered.min(0).tolist(),centered.max(0).tolist()],
                min_support_X_blocks=float(centered[:,0].min()),max_support_X_blocks=float(centered[:,0].max()),
                disk_thickness_blocks=float(np.ptp(centered[:,0])),radius_max_blocks=float(radius.max()))


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument("--out",type=Path,required=True);ap.add_argument("--preview",action="store_true");args=ap.parse_args()
    out=args.out.resolve()
    if out==audit.ROOT/"src" or audit.ROOT/"src" in out.parents:raise ValueError("Staging only")
    out.mkdir(parents=True,exist_ok=True)
    registry=audit.ASSETS/"guardian_skill_meshes.json";rows=json.loads(registry.read_bytes())["bindings"]
    selected=[(i,b) for i,b in enumerate(rows) if b["mesh"].endswith(("/sentinel_shield.json","/shield_throw_native_projectile.json"))]
    if len(selected)!=4:raise ValueError("Expected four source-bound shield cast registrations")
    clearance=1/64
    profiles=[dict(name="classic_skin",armor=False,slim=False),dict(name="slim_skin",armor=False,slim=True)]+armor_profiles()
    bymesh={};bindings=[];metrics=[]
    for index,b in selected:
        meshpath=audit.resource(b["mesh"])
        if audit.ref(meshpath)["sha256"]!=b["mesh_sha256"]:raise ValueError("Original mesh pin changed")
        sourcepath=Path(b["source_evidence"]["mesh"]["path"]);source=json.loads(sourcepath.read_bytes())
        if source.get("grip") is not None:raise ValueError("This mount does not override native grip-held props")
        M=np.array(b["mesh_to_locator"]).reshape(4,4,order="F")
        if np.max(abs(M-np.eye(4)))>1e-10:raise ValueError("Expected own root frame identity; do not apply an unrelated grip")
        p,t,_=audit.mesh(meshpath)
        frame=disk_frame(p);R=audit.Rotation.from_quat(frame["rotation_xyzw"]).as_matrix();center=np.array(frame["disk_center_mesh_blocks"])
        bymesh[b["mesh"]]=dict(mesh=audit.ref(meshpath),source=audit.ref(sourcepath),entity=source["entity"],model=source["model"],model_parent=source["model_parent"],
                                  original_equipped_declaration=source.get("equipped_anchor"),original_parts=source["rigid_proof"],
                                  omitted_original_parts=source.get("omitted_parts",[]),**frame)
        sock=json.loads(audit.resource(b["socket_curve"]).read_bytes());frames=np.array(sock["frames"])
        bodypath=audit.ASSETS/"guardian_animations"/(b["body_clip"]+".json");body=json.loads(bodypath.read_bytes())
        inv=int(body["inventory_hash"]) if b["view"]=="tp" else int(json.loads(Path(b["source_evidence"]["item_prop"]["path"]).read_bytes())["inventory_hash"])
        key=dict(view=b["view"],body_clip=b["body_clip"],inventory_hash=inv,hand=b["hand"])
        if b["hand"]!="left":raise ValueError("Only left shield mounts admitted")
        lengths=audit.sample_lengths(body,"left",frames[:,0])
        cases=[]
        for profile in profiles:
            mount_centers=[];separations=[];distances=[];details=[]
            picks=sorted(set([0,len(frames)//2,len(frames)-1,int(np.argmin(lengths)),int(np.argmax(lengths))]))
            for k,length in enumerate(lengths):
                lo,hi,y=profile_bounds(b["view"],profile,length)
                target=np.array([hi[0]+clearance-frame["min_support_X_blocks"],y,0.])
                posed=(p-center)@R.T+target
                gap=float(posed[:,0].min()-hi[0])
                if gap<clearance-1e-10:raise ValueError("Disk intrudes into skin/armor separating plane")
                mount_centers.append(target.tolist());separations.append(gap)
                if k in picks:
                    distance=triangle_box_distance(posed,t,lo,hi);distances.append(distance)
                    details.append(dict(source_tick=float(frames[k,0]),lower_length_pixels=float(length),forearm_bounds_blocks=[lo.tolist(),hi.tolist()],
                                        disk_center_forearm_blocks=target.tolist(),disk_front_normal_forearm=[1.,0.,0.],
                                        minimum_plane_separation_blocks=gap,nearest_skin_or_armor_AABB_distance_blocks=distance,
                                        exact_for_rectangular_skin=not profile["armor"],conservative_lower_bound_for_actual_armor=profile["armor"]))
            centers=np.array(mount_centers)
            cases.append(dict(profile=profile,frames=len(frames),disk_center_X_blocks=audit.stats(centers[:,0]),disk_center_Y_blocks=audit.stats(centers[:,1]),
                              disk_center_Z_blocks=audit.stats(centers[:,2]),minimum_plane_separation_blocks=audit.stats(separations),
                              exact_triangle_to_skin_AABB_sampled_distance_blocks=audit.stats(distances),samples=details,
                              original_contact_translation_consumed=False,original_contact_rotation_consumed=False,
                              guarantee="All original accepted opaque shield vertices/triangles are outside actual lower-arm skin/armor enclosing outerX plane by1/64 block at every source key. A linear surface cannot cross this separating plane between vertices. Target itself is constant in forearm frame for fixed target geometry; FP source lower length scales onlyY.",
                              limits="TP bare skin Bendy deformation, torso/head/other arm collision and native live dispatch require game review. For armor the actual triangles lie inside the tested enclosing box, so box distance is a conservative minimum clearance."))
        entry=dict(key=key,target_policy="MC_skill_shield_forearm_mount_v1",mesh=b["mesh"],mesh_sha256=b["mesh_sha256"],body_sha256=b["body_sha256"],socket_sha256=b["socket_sha256"],
                   source_mesh_frame="runtime_parsed_mesh",disk_center_blocks=frame["disk_center_mesh_blocks"],mesh_to_forearm_rotation_xyzw=frame["rotation_xyzw"],
                   min_support_x_blocks=frame["min_support_X_blocks"],clearance_blocks=clearance,
                   target_outward_axis_forearm=[1,0,0],target_left_arm_outer_X="actual lower left arm skin/armor maxX",
                   target_center_Y=dict(tp_pixels=6,fp_skin_lower_length_fraction=3/8,fp_armor_lower_length_fraction=2/8),
                   target_frame=dict(tp="ModelPart shoulder frame after existing4px rigid elbow bend; centerY uses shoulder coordinates",fp="IndependentFP elbow frame after upperLength translation and elbow quaternion, before old wrist translation"),
                   native_mount_verified=False,consumes_source_socket_transform=False,parameter_origin="MC_adapter",
                   original_socket_translation_consumed=False,original_socket_rotation_consumed=False,original_mesh_vertices_modified=False,
                   original_mesh_to_locator_identity_verified=True,uses_physical_grip=False,native_grip_recovered=False,native_shield_mount_recovered=False,native_prop_dispatch_recovered=False,
                   MC_assignment="Original same-skill disk surface mounted outside the posed left forearm, own disk normal→outward+X. This is explicitMC forearm display; not recovered native forearm, floating shield, hand grip or live original dispatch.",
                   geometry_evidence="shield_disk_geometry.json",in_game_verified=False)
        bindings.append(entry);metrics.append(dict(binding_index=index,key=key,mesh=b["mesh"],cases=cases,
                                               old_source_wrist_to_contact_blocks=audit.stats(np.linalg.norm(frames[:,1:4],axis=1))))
        print(index,b["body_clip"],"q",frame["rotation_xyzw"],"center",frame["disk_center_mesh_blocks"],"minsupportX",frame["min_support_X_blocks"],flush=True)
    audit.save(out/"guardian_skill_shield_mounts.candidate.json",dict(schema=1,policy="MC_skill_shield_forearm_mount_v1",source_version="245048.26.10.05.2202.v500_live.main",source_registry=audit.ref(registry),
               transform_formula="T([actualArmOuterX + clearance - minSupportX, forearmCenterY,0]) R(ownDiskFrameToForearm) T(-ownDiskCenter)",
               render_instruction="TP retain body+ModelPart shoulder+existing4px rigid elbow hinge; then apply this matrix directly without12px wrist or native socket. FP retain neutral cameraParent+native shoulder+upper+elbow; apply from elbow before wrist. Own original mesh vertices/materials are untouched. Existing cast/release/visibility identity still owns lifetime.",
               skin_profiles=dict(tp_classic_outerX_blocks=3/16,tp_slim_outerX_blocks=2/16,fp_classic_outerX_blocks=2/16,fp_slim_outerX_blocks=1.5/16,
                                  armor_outerX_blocks="max originalX among actualArt left_arm/lower vertices (Y-only scaling does not changeX)"),
               bindings=bindings,boundaries=["MC forearm display policy, not original game restoration.","No physical grip or inferred original floating/forearm relation.","Native socket rotation is retained in source evidence but deliberately not consumed because it has no confirmed root relation to these own disk meshes.","No damage/energy/phase schedule change.","Transparent/native material omissions inherited from original mesh conversion."]))
    audit.save(out/"shield_disk_geometry.json",dict(schema=1,meshes=bymesh,all_model_roots_identity_verified=True,own_model_normal_mappings_independent=True,native_mount_verified=False))
    audit.save(out/"shield_forearm_contact_metrics.json",dict(schema=1,rows=metrics,skin_distance_method="Exact triangle-surface/AABB nearest distance = face/vertex/edge feature minimum; actual armor uses its own conservative enclosing box.",in_game_verified=False))
    (out/"README.md").write_text("# Explicit MC shield forearm mount candidate\n\nFour bindings, two independently measured original same-skill disk meshes. This stage cancels unbound independently animated contact translation and does not claim native grip/forearm/float restoration.\n\nFormula: T([actual left lower-arm maxX +1/64 -minSupportX, forearmCenterY,0]) R(own disk frame→outward+X) T(-own disk center). TP Y=6/16, FP skinY=3*lowerLength/(8*16), FP armorY=2*lowerLength/(8*16). TP classic/slim skin outerX=3/16,2/16; FP=2/16,1.5/16; armor reads actual lower left batch maxX.\n\nAll original opaque vertices remain separated from the skin/armor enclosing plane by1/64 block across all source keys. Exact mesh/skin-box sampled distances, own normal/center/rim relief evidence and all8 armor bounds are recorded. This is independent geometry proof, not actual in-game verification. Native material/transparent omissions remain. No original curve, animation, mesh, userBB or live file was edited; no Gradle/client test was run here.\n",encoding="utf8")
    if args.preview:preview(out,selected,bymesh)
    files=[p for p in out.iterdir() if p.is_file() and p.name!="stage_manifest.json"]
    audit.save(out/"stage_manifest.json",dict(schema=1,tool=audit.ref(__file__),files=[audit.ref(p) for p in sorted(files)],
                                              live_files_modified=False,in_game_verified=False))


def preview(out,selected,bymesh):
    import matplotlib
    matplotlib.use("Agg")
    import matplotlib.pyplot as plt
    from mpl_toolkits.mplot3d.art3d import Poly3DCollection
    fig=plt.figure(figsize=(10,5))
    for i,name in enumerate(bymesh):
        p,t,_=audit.mesh(audit.resource(name));f=bymesh[name];R=audit.Rotation.from_quat(f["rotation_xyzw"]).as_matrix();c=np.array(f["disk_center_mesh_blocks"])
        lo,hi,y=profile_bounds("tp",dict(armor=False,slim=False),8)
        target=np.array([hi[0]+1/64-f["min_support_X_blocks"],y,0]);posed=(p-c)@R.T+target
        ax=fig.add_subplot(1,2,i+1,projection="3d");ax.add_collection3d(Poly3DCollection(posed[t],facecolor="#b25ccf",edgecolor="none",alpha=.7))
        corners=np.array([[x,y,z] for x in [lo[0],hi[0]] for y in [lo[1],hi[1]] for z in [lo[2],hi[2]]]);faces=[[0,1,3,2],[4,5,7,6],[0,1,5,4],[2,3,7,6],[0,2,6,4],[1,3,7,5]]
        ax.add_collection3d(Poly3DCollection(corners[faces],facecolor="#5dbbcf",edgecolor="#169ab4",alpha=.3));ax.scatter(*target,c="red",s=25)
        ax.quiver(*target,1,0,0,length=.15,color="red");allp=np.concatenate([posed,corners]);center=(allp.min(0)+allp.max(0))/2;radius=max(np.ptp(allp,0))/2+.02
        for setlim,c0 in zip([ax.set_xlim,ax.set_ylim,ax.set_zlim],center):setlim(c0-radius,c0+radius)
        ax.set_box_aspect([1,1,1]);ax.view_init(elev=10,azim=-55);ax.set_xlabel("forearmX outward");ax.set_ylabel("forearmY");ax.set_zlabel("forearmZ");ax.set_title(name.split("/")[-1])
    fig.suptitle("Own original disk→MC left forearm; normal+X, clearance1/64 block — geometry stage only")
    fig.tight_layout();fig.savefig(out/"own_shield_forearm_mount_geometry.png",dpi=155);plt.close(fig)


if __name__=="__main__":main()
