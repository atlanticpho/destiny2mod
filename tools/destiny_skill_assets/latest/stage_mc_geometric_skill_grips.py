"""Stage same-mesh MC handle anchors where native grip-frame closure is insufficient.

Keeps every source vertex, body track, socket rotation and original inverse-grip
matrix. Only the MC palm anchor point changes. No original hand IK is claimed.
"""
import argparse
import copy
import json
from pathlib import Path
import sys

import audit_skill_held_grips as audit
import completed_maul_grip_policy as completed_maul
import numpy as np


def section(positions, triangles, y):
    p = positions[triangles]
    hits, evidence = [], []
    for ordinal, tri in enumerate(p):
        for edge in range(3):
            a, b = tri[edge], tri[(edge+1)%3]
            if (a[1] < y <= b[1]) or (b[1] < y <= a[1]):
                alpha = float((y-a[1])/(b[1]-a[1]))
                point = a+alpha*(b-a)
                hits.append(point)
                evidence.append(dict(triangle_ordinal=ordinal, vertex_a=int(triangles[ordinal,edge]),
                                     vertex_b=int(triangles[ordinal,(edge+1)%3]), edge_alpha=alpha,
                                     runtime_intersection_blocks=point.tolist()))
    if not hits:
        raise ValueError("No original geometry section")
    p = np.array(hits)
    return dict(Y_blocks=float(y), min_blocks=p.min(0).tolist(), max_blocks=p.max(0).tolist(),
                center_blocks=((p.min(0)+p.max(0))/2).tolist(), hits=evidence,
                triangle_ordinals=sorted(set(e["triangle_ordinal"] for e in evidence)))


def original_geometry(source, positions, triangles, selected):
    raw = json.loads(Path(source["source"]["path"]).read_bytes())
    if audit.ref(source["source"]["path"])["sha256"] != source["source"]["sha256"]:
        raise ValueError("Source original mesh export changed")
    row = next(r for r in raw if r["entity"] == source["entity"])
    part = next(p for p in row["parts"] if p["index"] == 0 and p["stage"] == "GenerateGbuffer")
    original = np.array(part["positions"])
    if original.shape != positions.shape or np.max(abs(original @ audit.C.T-positions)) > 1e-8:
        raise ValueError("Expected one-part original basis/index relationship differs")
    mapping = {int(v):i for i,v in enumerate(part["vertex_indices"])}
    native_t = np.array([[mapping[int(v)] for v in tri] for tri in part["triangles"]])
    if not np.array_equal(native_t, triangles):
        raise ValueError("Source triangle topology/index differs")
    indices = np.unique(triangles[selected])
    return dict(source_export=audit.ref(source["source"]["path"]), source_entity=row["entity"], source_model=row["model"],
                source_model_parent=row["model_parent"], source_part_index=0, source_material=part["material"],
                runtime_triangle_ordinals=selected.tolist(), source_triangle_ordinals=selected.tolist(),
                source_original_triangles=[part["triangles"][i] for i in selected],
                runtime_vertex_indices=indices.tolist(), source_vertex_indices=[part["vertex_indices"][i] for i in indices],
                source_original_positions=[part["positions"][i] for i in indices],
                runtime_parsed_positions=positions[indices].tolist(),
                coordinate_conversion="runtime parsed blocks = [source_y,-source_z,-source_x]; all original positions/topology unchanged")


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("--out", type=Path, required=True)
    ap.add_argument("--preview", action="store_true")
    args = ap.parse_args()
    out = args.out.resolve()
    if out == audit.ROOT/"src" or audit.ROOT/"src" in out.parents:
        raise ValueError("Stage must not write src")
    out.mkdir(parents=True,exist_ok=True)
    base = json.loads((out/"guardian_skill_grip_adapters.candidate.json").read_bytes())
    live = json.loads((audit.ASSETS/"guardian_skill_meshes.json").read_bytes())["bindings"]
    native_audit = json.loads((out/"held_grip_audit.json").read_bytes())["rows"]
    candidate = copy.deepcopy(base)
    completed = [(binding, json.loads((audit.ASSETS/"guardian_animations"/(binding["body_clip"]+".json")).read_bytes()))
                 for binding in live if binding["body_clip"] in completed_maul.CLIPS]
    retired = completed_maul.retire(candidate, completed)
    result, anchors = [], {}
    for name in ["hunter_knife_current", "burning_maul", "twilight_arsenal_native_axe", "daybreak_native_sword"]:
        bindings = [b for b in live if b["mesh"].endswith("/"+name+".json")]
        source = json.loads(Path(bindings[0]["source_evidence"]["mesh"]["path"]).read_bytes())
        p,t,_ = audit.mesh(audit.resource(bindings[0]["mesh"]))
        old_grip = audit.C @ np.array(source["grip"]["xyzw_xyz_scale"][4:7]) if source.get("grip") else None
        if name == "daybreak_native_sword":
            q=p[t]
            selected=np.flatnonzero((q[:,:,1].min(1)>-.13)&(q[:,:,1].max(1)<.09)&(np.ptp(q[:,:,1],axis=1)>.1))
            v=p[np.unique(t[selected])]
            y=np.unique(v[:,1])
            if len(selected)!=54 or len(y)!=2 or not np.allclose(y,[-.1127724375,.06367618125],atol=1e-10):
                raise ValueError("Daybreak original hilt endpoints changed")
            central=section(p,t,float(y.mean()))
            samples=[section(p,t,float(y.mean()+delta)) for delta in [-.025,0,.025]]
            grip=np.array(central["center_blocks"])
            rule="Midpoint between two original long hilt endpoint planes (-.1127724375,.06367618125 Y); center of its original closed cross-section bounds, not blade/guard/pommel."
            primitive=dict(kind="original_long_hilt_segment", endpoint_Y_blocks=y.tolist(), vertex_indices=np.unique(t[selected]).tolist(), triangle_ordinals=selected.tolist())
        else:
            # The original grip owns the axial height. Keep that height, replace
            # only its radial offset by the same mesh's narrow handle center.
            central=section(p,t,float(old_grip[1]))
            samples=[section(p,t,float(old_grip[1]+delta)) for delta in [-.025,0,.025]]
            grip=np.array(central["center_blocks"])
            selected=np.array(sorted(set(x for sample in samples for x in sample["triangle_ordinals"])))
            rule="Preserve original source grip-marker axialY. At thatY intersect original same-mesh shaft/handle triangles, center their closed cross-section bounds inX/Z; no nearest blade/head projection."
            primitive=dict(kind="original_marker_axial_height_handle_cross_section", native_marker_Y_blocks=float(old_grip[1]))
            if name in ["burning_maul", "twilight_arsenal_native_axe"]:
                for s in samples:
                    c=np.array(s["center_blocks"])
                    if np.linalg.norm(c[[0,2]])>1e-8:
                        raise ValueError("Expected narrow shaft center axis differs")
                primitive["axis_runtime_mesh"]=[0,1,0]
                primitive["head_exclusion"]="Head is above the selected negativeY shaft region; the section is a narrow circular shaft, not the wide damage head."
            else:
                primitive["head_exclusion"]="Blade extends toY=-.37177; selected short back handle section isY=-.00789077, with stable mirrorX center across ±.025Y. No blade triangles intersect this axial section."
                if np.ptp(np.array([s["center_blocks"][0] for s in samples]))>1e-8:
                    raise ValueError("Expected knife mirrored handle center differs")
        geometry=original_geometry(source,p,t,selected)
        evidence=dict(schema=1, provenance="original_same_mesh_handle_geometry_MC_palm_adapter_not_native_grip",
                      mesh=audit.ref(audit.resource(bindings[0]["mesh"])), mesh_source=audit.ref(bindings[0]["source_evidence"]["mesh"]["path"]),
                      original_native_grip_point_blocks=None if old_grip is None else old_grip.tolist(),
                      proposed_MC_mesh_grip_point_blocks=grip.tolist(), selection_rule=rule, original_primitive=primitive,
                      center_section=central, neighboring_sections=samples, original_geometry=geometry,
                      native_grip_point_modified=False, original_vertices_modified=False, original_socket_modified=False,
                      native_hand_IK_recovered=False, native_live_hand_dispatch_recovered=False,
                      limits=["Source native grip marker remains original evidence; proposed point is MC palm geometry adaptation.",
                              "No fingers/independent wrist articulation in target MC hand.","Contact tests do not constitute in-game visual verification."])
        audit.save(out/(name+"_MC_handle_evidence.json"),evidence)
        anchors[name]=dict(positions=p,triangles=t,selected=selected,grip=grip,old_grip=old_grip)
        for binding in bindings:
            clip=binding["body_clip"];body=json.loads((audit.ASSETS/"guardian_animations"/(clip+".json")).read_bytes())
            if completed_maul.uses_completed_model_root(binding, body):
                continue
            original=next(r for r in native_audit if r["key"]["body_clip"]==clip and r["key"]["hand"]==binding["hand"])
            key=original["key"]
            matrix=np.array(binding["mesh_to_locator"]).reshape(4,4,order="F")
            frames=np.array(json.loads(audit.resource(binding["socket_curve"]).read_bytes())["frames"])
            lengths=audit.sample_lengths(body,binding["hand"],frames[:,0])
            cases={}
            for case,armor,slim in [("armor",True,False),("classic_skin",False,False),("slim_skin",False,True)]:
                # Restrict contact tests to original handle faces. Blade/head
                # contact cannot accidentally count as a passing grip here.
                cases[case]=audit.metrics(p,t[selected],matrix,frames,binding["view"],binding["hand"],lengths,grip,armor,slim)
                if cases[case]["corrected_surface_intersects_palm_frames"]!=len(frames):
                    raise ValueError("Corrected selected original handle fails palm contact at a source frame")
            entry=dict(key=key,target_policy="MC_actual_palm_center_v1",mesh_grip_basis="runtime_parsed_mesh",
                       native_grip_adaptation_verified=False,mesh=binding["mesh"],mesh_sha256=binding["mesh_sha256"],
                       body_sha256=binding["body_sha256"],socket_sha256=binding["socket_sha256"],
                       mesh_grip_point_blocks=grip.tolist(),mesh_grip_after_mesh_to_locator_blocks=(matrix[:3,:3]@grip+matrix[:3,3]).tolist(),
                       native_grip_recovered=source.get("grip") is not None, original_socket_translation_consumed=False,
                       socket_rotation_unchanged=True,original_mesh_matrix_unchanged=True,
                       grip_basis="original_same_mesh_handle_geometry_MC_palm_adapter_not_native_grip",
                       geometry_evidence=name+"_MC_handle_evidence.json",in_game_verified=False)
            prior=next((i for i,a in enumerate(candidate["bindings"]) if a["key"]==key),None)
            if prior is None:candidate["bindings"].append(entry)
            else:candidate["bindings"][prior]=entry
            result.append(dict(key=key,mesh=binding["mesh"],mesh_grip_point_blocks=grip.tolist(),
                               grip_after_mesh_to_locator_blocks=entry["mesh_grip_after_mesh_to_locator_blocks"],
                               contact_triangles="Selected original shaft/handle faces only, with triangle ordinals in evidence; local metric triangle ordinal is relative to this selected list.",
                               original_native_grip_mesh_center_blocks=None if old_grip is None else old_grip.tolist(),cases=cases))
            print(name,clip,"all selected handle frames touch",len(frames),"grip",grip.tolist(),flush=True)
    candidate["revision"]=2
    candidate["excluded_bindings"]=[e for e in candidate.get("excluded_bindings",[]) if not e["key"]["body_clip"].endswith(("5953385a_a921","714daf2f_a973"))]
    candidate["geometric_handle_override_evidence"]="geometric_handle_contact_run2.json"
    candidate["boundaries"].append("Run2 uses same-mesh geometric handle centers for Knife/BurningMaul/Twilight/Daybreak. Source original grip evidence/rotations remain unchanged; these points are explicit MC palm adaptations.")
    audit.save(out/"guardian_skill_grip_adapters.candidate_run2.json",candidate)
    audit.save(out/"geometric_handle_contact_run2.json",dict(schema=1,rows=result,
               retired_completed_maul_legacy_adapters=[row["key"] for row in retired],
               contact_scope="Original selected handle triangles, all source socket keys, actual armor/classic/slim palm boxes; no blade/head contact is counted.",in_game_verified=False))
    shields(out,live)
    if args.preview:preview(out,anchors)


def shields(out,live):
    records=[]
    normals={}
    for name in ["sentinel_shield","shield_throw_native_projectile"]:
        bindings=[(i,b) for i,b in enumerate(live) if b["mesh"].endswith("/"+name+".json")]
        source=json.loads(Path(bindings[0][1]["source_evidence"]["mesh"]["path"]).read_bytes())
        p,t,_=audit.mesh(audit.resource(bindings[0][1]["mesh"]))
        eigenvalues,eigenvectors=np.linalg.eigh(np.cov(p.T));normal=eigenvectors[:,0]
        normals[name]=normal
        # Exact-position connectivity is analysis only. No source seam is welded
        # in runtime files. Component shape cannot infer invisible/native bones.
        parent=list(range(len(p)))
        def find(i):
            while parent[i]!=i:
                parent[i]=parent[parent[i]];i=parent[i]
            return i
        def join(a,b):
            a,b=find(int(a)),find(int(b))
            if a!=b:parent[b]=a
        seen={}
        for i,point in enumerate(p):
            k=tuple(point)
            if k in seen:join(i,seen[k])
            else:seen[k]=i
        for face in t:join(face[0],face[1]);join(face[0],face[2])
        groups={}
        for i in range(len(p)):groups.setdefault(find(i),[]).append(i)
        components=[dict(vertices=len(indices),min_blocks=p[indices].min(0).tolist(),max_blocks=p[indices].max(0).tolist()) for indices in groups.values()]
        casts=[]
        for index,b in bindings:
            f=np.array(json.loads(audit.resource(b["socket_curve"]).read_bytes())["frames"])
            rotation=audit.Rotation.from_quat(f[:,4:8]).as_matrix()
            casts.append(dict(binding_index=index,view=b["view"],body_clip=b["body_clip"],hand=b["hand"],
                              source_socket=audit.ref(audit.resource(b["socket_curve"])),
                              wrist_to_source_contact_blocks=audit.stats(np.linalg.norm(f[:,1:4],axis=1)),
                              at_tick_zero_wrist_to_contact_blocks=f[0,1:4].tolist(),
                              disc_normal_absolute_forearmY_projection=audit.stats(abs((rotation@normal)[:,1])),
                              source_translation_includes_independently_animated_contact=True,
                              source_animated_contact_interpretation="Contact may move independently of wrist. Numeric motion does not identify held/launch/recall phases or select a projectile root-to-hand transform.",
                              original_grip_present=False,MC_grip_adapter_enabled=False))
        records.append(dict(mesh=audit.ref(audit.resource(bindings[0][1]["mesh"])),source=audit.ref(bindings[0][1]["source_evidence"]["mesh"]["path"]),
                            source_entity=source["entity"],source_model=source["model"],native_grip=source.get("grip"),
                            source_equipped_anchor=source.get("equipped_anchor"),source_rig_root=source.get("source_mesh_root"),
                            runtime_bounds_blocks=[p.min(0).tolist(),p.max(0).tolist()],PCA_eigenvalues_blocks2=eigenvalues.tolist(),
                            PCA_thin_disc_normal_mesh=normal.tolist(),exact_coordinate_connected_components=components,
                            accepted_opaque_geometry="Broad thin disc. No independently selected cylindrical/straight grip surface like hammer, sword or staff has been established in the accepted converted opaque parts.",
                            omitted_original_parts=source.get("omitted_parts",[]),casts=casts,
                            native_forearm_mount_verified=False,native_floating_shield_verified=False,
                            missing_edge="Exact same-skill held mesh root-to-Guardian forearm/hand attachment/visibility relation. Native no-grip disc root cannot be assumed to be a physical handle.",
                            recommendation="Keep excluded from palm-grip registry. Compare source equipped secondary_weapon declaration for Sentinel and existing batch game views; add a separately named MC shield mount policy only with explicit forearm/float behavior and geometry-space offset, not a fake grip point."))
    angle=float(np.degrees(np.arccos(np.clip(abs(np.dot(*normals.values())),0,1))))
    audit.save(out/"shield_attachment_boundaries_run2.json",dict(schema=1,records=records,disc_mesh_normal_angle_degrees=angle,
               cross_skill_frame_borrowing_permitted=False,in_game_verified=False,
               conclusion="Sentinel's own equipped declaration selects secondary_weapon, but source root has no physical grip. ShieldThrow is a different unskinned projectile model with its disc in a different model plane. Neither forearm mounting nor native floating spacing is confirmed from this converted geometry alone; four live bindings remain outside geometric palm-grip candidates."))


def preview(out,anchors):
    import matplotlib
    matplotlib.use("Agg")
    import matplotlib.pyplot as plt
    from mpl_toolkits.mplot3d.art3d import Poly3DCollection
    fig=plt.figure(figsize=(14,9))
    for index,(name,mesh) in enumerate(anchors.items()):
        p,t,s,g,old=mesh["positions"],mesh["triangles"],mesh["selected"],mesh["grip"],mesh["old_grip"]
        for detail in [False,True]:
            ax=fig.add_subplot(2,4,index+1+(4 if detail else 0),projection="3d")
            ax.add_collection3d(Poly3DCollection(p[t],facecolor="#b3bcc5",edgecolor="none",alpha=.35))
            ax.add_collection3d(Poly3DCollection(p[t[s]],facecolor="#e99d26",edgecolor="none",alpha=.9))
            ax.scatter(*g,c="blue",s=35,label="MC handle center")
            if old is not None:ax.scatter(*old,c="red",s=35,label="native grip marker")
            if detail:
                center=g;radius=.13 if old is None else max(.08,float(np.linalg.norm(old-g))+.025)
            else:
                center=(p.min(0)+p.max(0))/2;radius=max(np.ptp(p,0))/2+.01
            for setlim,c in zip([ax.set_xlim,ax.set_ylim,ax.set_zlim],center):setlim(c-radius,c+radius)
            ax.set_box_aspect([1,1,1]);ax.view_init(elev=15,azim=-60)
            ax.set_xlabel("mesh X");ax.set_ylabel("mesh Y");ax.set_zlabel("mesh Z");ax.set_title(name+(" handle detail" if detail else " original mesh"))
            if index==0 and detail:ax.legend(fontsize=7)
    fig.suptitle("Original same-mesh handle selection; blue=MC anchor, red=original native marker kept unchanged — geometry research only")
    fig.tight_layout();fig.savefig(out/"same_mesh_geometric_handle_selection_run2.png",dpi=155);plt.close(fig)


if __name__=="__main__":main()
