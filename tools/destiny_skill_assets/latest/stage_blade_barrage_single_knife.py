"""Select one original opaque connected knife from the already-bound Blade Barrage fan.

No packages/resources are extracted, no other skill mesh is borrowed, and no live
asset/renderer/registry is edited. Connectivity welding is analysis only: output
retains every selected original seam vertex, triangle, UV and normal unchanged.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import base64
from collections import defaultdict
import copy
import hashlib
import json
from pathlib import Path
import shutil
import uuid

import numpy as np

ROOT = _project_path(Path(__file__)).resolve().parents[3]
EVIDENCE = _project_path(ROOT / "art/abilities/d2_skills_245048_20261010")
SOURCE = EVIDENCE / "remaining_actions_mesh_20261012/mesh/props_run4/skill_meshes.json"
CONVERTED = EVIDENCE / "remaining_actions_mesh_20261012/mesh/converted_additional_run1"
MODEL = CONVERTED / "meshes/blade_barrage_native_knife_fan.json"
TEXTURE = CONVERTED / "textures/blade_barrage_native_knife_fan.png"
SOURCE_RECORD = CONVERTED / "blade_barrage_native_knife_fan_source.json"
B = np.array([[0, 1, 0], [0, 0, 1], [-1, 0, 0]], dtype=float)
C = np.diag([1, -1, 1]) @ B

def ref(path):
    path = _project_path(Path(path))
    data = path.read_bytes()
    return dict(path=str(path.resolve()), bytes=len(data), sha256=hashlib.sha256(data).hexdigest())

def save(path, data):
    _project_path(Path(path)).write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

def components(part):
    positions = np.array(part["positions"])
    lookup = {int(v): i for i, v in enumerate(part["vertex_indices"])}
    triangles = np.array([[lookup[int(v)] for v in tri] for tri in part["triangles"]])
    parent = list(range(len(positions)))
    def find(i):
        while parent[i] != i:
            parent[i] = parent[parent[i]]
            i = parent[i]
        return i
    def union(a, b):
        a, b = find(a), find(b)
        if a != b:
            parent[b] = a
    # Source exported positions are exact float values. No proximity tolerance or
    # silhouette clustering joins independent pieces or modifies their vertices.
    seen = {}
    for index, position in enumerate(positions):
        key = tuple(position)
        if key in seen:
            union(index, seen[key])
        else:
            seen[key] = index
    for tri in triangles:
        union(int(tri[0]), int(tri[1]))
        union(int(tri[0]), int(tri[2]))
    groups = defaultdict(list)
    for index in range(len(positions)):
        groups[find(index)].append(index)
    result = []
    for vertices in sorted(groups.values(), key=lambda indices: min(indices)):
        indices = [i for i, tri in enumerate(triangles) if find(int(tri[0])) == find(vertices[0])]
        remap = {old: new for new, old in enumerate(vertices)}
        faces = [[remap[int(v)] for v in triangles[i]] for i in indices]
        result.append(dict(source_local_vertices=vertices, source_triangle_ordinals=indices, local_triangles=faces))
    return result

def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("--out", required=True, type=Path)
    ap.add_argument("--component", default=0, type=int)
    ap.add_argument("--preview", action="store_true", help="Write a geometry research plot; not a runtime test")
    args = ap.parse_args()
    out = args.out.resolve()
    if out == _project_path(ROOT / "src") or (_project_path(ROOT / "src")) in out.parents:
        raise ValueError("Stage output cannot overwrite live src")
    out.mkdir(parents=True, exist_ok=True)
    row = next(r for r in json.loads(SOURCE.read_bytes()) if r["entity"] == "80CECD75")
    record = json.loads(SOURCE_RECORD.read_bytes())
    if record["runtime"]["sha256"] != ref(MODEL)["sha256"] or record["texture"]["sha256"] != ref(TEXTURE)["sha256"]:
        raise ValueError("Pinned converted source changed")
    if record["source"]["sha256"] != ref(SOURCE)["sha256"]:
        raise ValueError("Pinned original mesh export changed")
    part = next(p for p in row["parts"] if p["index"] == 0 and p["stage"] == "GenerateGbuffer")
    if part["material"] != "80CEAD22" or part["lod"] != "MainGeom0":
        raise ValueError("Source material/part/LOD differs")
    groups = components(part)
    if len(groups) != 3 or any(len(g["source_local_vertices"]) != 708 or len(g["source_triangle_ordinals"]) != 1001 for g in groups):
        raise ValueError("Expected exact three-component source fan")
    if args.component not in range(len(groups)):
        raise ValueError("Component out of range")
    geometry = json.loads(MODEL.read_bytes())
    bone = geometry["minecraft:geometry"][0]["bones"][0]
    if bone["name"] != "native_part_0" or len(geometry["minecraft:geometry"][0]["bones"]) != 1:
        raise ValueError("Converted original part identity changed")
    mesh = bone["poly_mesh"]
    if len(mesh["positions"]) != len(part["positions"]):
        raise ValueError("Source-to-converted vertex indexing differs")
    original_p = np.array(part["positions"])
    if not np.allclose(np.array(mesh["positions"]), (original_p @ B.T * 16).round(7), atol=1e-10, rtol=0):
        raise ValueError("Expected original basis conversion differs")
    chosen = groups[args.component]
    vertices, triangles = chosen["source_local_vertices"], chosen["source_triangle_ordinals"]
    remap = {old: new for new, old in enumerate(vertices)}
    derived = copy.deepcopy(geometry)
    description = derived["minecraft:geometry"][0]["description"]
    description["identifier"] = "geometry.native_skill_blade_barrage_single_knife_component"
    selected = derived["minecraft:geometry"][0]["bones"][0]["poly_mesh"]
    for key in ["positions", "normals", "uvs"]:
        selected[key] = [mesh[key][index] for index in vertices]
    selected["polys"] = [[[remap[int(v)] for v in corner] for corner in mesh["polys"][i]] for i in triangles]
    for local, source in enumerate(triangles):
        for a, b in zip(selected["polys"][local], mesh["polys"][source]):
            for key, channel in [("positions", 0), ("normals", 1), ("uvs", 2)]:
                if selected[key][a[channel]] != mesh[key][b[channel]]:
                    raise ValueError("Derivative corner data differs")
    dest = out / "blade_barrage_single_knife_component.json"
    save(dest, derived)
    texture_dest = out / "blade_barrage_single_knife_component.png"
    shutil.copyfile(TEXTURE, texture_dest)
    def uid(name):
        return str(uuid.uuid5(uuid.NAMESPACE_URL, "destiny2/blade_barrage/source_component/"+str(args.component)+"/"+name))
    width, height = description["texture_width"], description["texture_height"]
    mesh_id = uid("mesh")
    faces = {}
    for index, face in enumerate(selected["polys"]):
        keys = ["v"+str(corner[0]) for corner in face]
        faces["f"+str(index)] = dict(vertices=keys, uv={key: [selected["uvs"][corner[2]][0]*width, (1-selected["uvs"][corner[2]][1])*height]
                                                        for key, corner in zip(keys, face)}, texture=0)
    editor = dict(meta=dict(format_version="5.0", model_format="free", box_uv=False),
        name="Blade Barrage - original single opaque knife component", resolution=dict(width=width, height=height),
        elements=[dict(name="native_part_0_component_"+str(args.component), uuid=mesh_id, type="mesh", origin=[0,0,0], rotation=[0,0,0],
            vertices={"v"+str(i): value for i,value in enumerate(selected["positions"])}, faces=faces, color=0, visibility=True, export=True, shade=True)],
        outliner=[mesh_id], animations=[], textures=[dict(uuid=uid("texture"), name="blade_barrage_native_knife_fan.png", id="0", width=width, height=height,
            uv_width=width, uv_height=height, mode="bitmap", saved=False, source="data:image/png;base64,"+base64.b64encode(TEXTURE.read_bytes()).decode())],
        source_component_editor=dict(position_space="Original converted poly positions = 16*[source_y,source_z,-source_x]; no recentering/mirroring/whole-object rotation.",
            uv_policy="V flipped for Blockbench top-origin UVs, matching current runtime INVERT_MESH_V=true.",
            source_geometry=ref(dest), native_single_projectile_binding_confirmed=False))
    bb = out / "blade_barrage_single_knife_component.bbmodel"
    save(bb, editor)
    # Keep exact original source geometry separately; no centering/rotation bake.
    original = dict(entity=row["entity"], model=row["model"], model_parent=row["model_parent"], source_part=0,
                    source_vertex_indices=[part["vertex_indices"][i] for i in vertices],
                    source_triangle_ordinals=triangles, source_triangles=[part["triangles"][i] for i in triangles],
                    positions=[part["positions"][i] for i in vertices], normals=[part["normals"][i] for i in vertices],
                    uv=[part["uv"][i] for i in vertices], weights=[part["weights"][i] for i in vertices],
                    local_triangles=chosen["local_triangles"], material=part["material"], lod=part["lod"])
    save(out / "selected_original_geometry.json", original)
    xyz = original_p[vertices]
    center = xyz.mean(0)
    eigenvalues, vectors = np.linalg.eigh((xyz-center).T @ (xyz-center) / len(xyz))
    forward = vectors[:, -1]
    if forward[0] > 0:
        forward *= -1
    projection = (xyz-center) @ forward
    clones = []
    uv = np.array(part["uv"])
    normals = np.array(part["normals"])
    for index, group in enumerate(groups):
        indices = group["source_local_vertices"]
        points = original_p[indices]
        center2 = points.mean(0)
        u, _, vt = np.linalg.svd((xyz-center).T @ (points-center2))
        rotation = u @ vt
        if np.linalg.det(rotation) < 0:
            u[:, -1] *= -1
            rotation = u @ vt
        clones.append(dict(component=index, vertex_count=len(indices), triangle_count=len(group["source_triangle_ordinals"]),
                           identical_triangle_topology=chosen["local_triangles"] == group["local_triangles"],
                           identical_uvs=bool(np.array_equal(uv[vertices], uv[indices])),
                           kabsch_position_max_error_m=float(np.linalg.norm((xyz-center) @ rotation+center2-points, axis=1).max()),
                           kabsch_normal_max_error=float(np.linalg.norm(normals[vertices] @ rotation-normals[indices], axis=1).max()),
                           rotation_row_major=rotation.tolist(), translation_source_m=(center2-center@rotation).tolist(),
                           source_local_vertices=indices, source_triangle_ordinals=group["source_triangle_ordinals"]))
    evidence = dict(schema=1, status="same_skill_original_opaque_connected_component_staged",
        source_version="245048.26.10.05.2202.v500_live.main", inventory_hash=375052471,
        source_entity=row["entity"], source_model=row["model"], source_model_parent=row["model_parent"],
        source_raw_tags={key:ref(SOURCE.parent/"raw"/(row[key]+".bin")) for key in ["entity","model","model_parent"] if (SOURCE.parent/"raw"/(row[key]+".bin")).exists()},
        original_export=ref(SOURCE), original_converted_model=ref(MODEL), original_conversion_contract=ref(SOURCE_RECORD),
        original_texture=ref(TEXTURE), source_material=record["material"], source_rigidity=record["rigid_proof"],
        source_material_complete=record["native_material_complete"], omitted_parts=record["omitted_parts"],
        selection=dict(component=args.component, policy="Exact source-position weld + source triangle connectivity; no epsilon/proximity weld. Welding used only to classify faces; output retains seam duplicates unchanged.",
                       output_vertex_count=len(vertices), output_triangle_count=len(triangles), exact_subset_corner_values_verified=True),
        components=clones, derived_mesh=ref(dest), derived_texture=ref(texture_dest), editable_blockbench=ref(bb), original_selected_geometry=ref(out/"selected_original_geometry.json"),
        MC_world_orientation_candidate=dict(policy="Geometry-only PCA candidate; sign chosen toward narrow negative-source-X end. Not a recovered native projectile frame or flight dispatcher.",
            geometry_before_parser="16 * [source_y, source_z, -source_x]", parser_frame_blocks="[source_y, -source_z, -source_x]",
            source_long_axis=forward.tolist(), model_forward_after_runtime_Y_reflection=(C@forward).tolist(),
            optional_model_center_blocks=(C@center).tolist(), source_center_m=center.tolist(),
            geometry_positions_recentered=False, eigenvalues_m2=eigenvalues.tolist(), long_axis_extent_m=float(np.ptp(projection)),
            source_tip_extreme=xyz[int(projection.argmax())].tolist(), source_butt_extreme=xyz[int(projection.argmin())].tolist(),
            draw_order="rotationTo(modelForward, serverVelocity); optional pose.translate(-modelCenter); draw original subset. No wrist/grip matrix.",
            runtime_view_verified=False),
        native_single_projectile_resource_binding_confirmed=False, native_projectile_count_or_timing_confirmed=False,
        runtime_registry_modified=False, runtime_rendering_verified=False,
        limitations=["Derivative is one of three congruent knives already present in the same Blade Barrage held fan; this is MC per-projectile geometry reuse, not a newly bound native independent projectile asset.",
                     "Only original GenerateGbuffer part0 is selected. Source transparent part8/material80CEEFD3 is still omitted, as in the parent conversion; no replacement glow is fabricated.",
                     "Original base-color output texture is unchanged. Native normals/material GBuffer and dynamic/translucent programs remain unported.",
                     "Native fan has three components. MC gameplay currently schedules two fans of six projectiles; this geometry result does not validate that MC count as the original count.",
                     "PCA gives an auditable model-axis candidate; blade-tip sign and roll require visual/game validation before live admission.",
                     "Editable BB embeds the exact parent color texture and original subset positions/UVs. BB does not retain the runtime's explicit per-corner source normals; the runtime JSON and selected_original_geometry.json remain authoritative for normals."])
    save(out / "single_knife_provenance.json", evidence)
    world_contract = dict(schema=1, policy="MC_server_projectile_original_component", bindings=[dict(
        inventory_hash=375052471, provenance="original_component_MC_transport_not_native_projectile",
        source_version=evidence["source_version"], source_fan_mesh="destiny2mod:skill_meshes/blade_barrage_native_knife_fan.json",
        source_fan_mesh_sha256=ref(MODEL)["sha256"], mesh="destiny2mod:skill_meshes/blade_barrage_single_knife_component.json",
        mesh_sha256=ref(dest)["sha256"], texture="destiny2mod:textures/skill_meshes/blade_barrage_native_knife_fan.png",
        texture_sha256=ref(TEXTURE)["sha256"], model_forward=(C@forward).tolist(), model_origin=(C@center).tolist(),
        model_origin_space="MC_parser_blocks", model_orientation_status="geometry_derived_MC_candidate_not_native_flight_frame",
        source_component=args.component, source_material="80CEAD22", source_evidence=ref(out/"single_knife_provenance.json"),
        native_projectile_dispatch_verified=False, native_material_complete=False, game_verified=False,
        limits=evidence["limitations"])])
    save(out / "guardian_skill_world_meshes.candidate.json", world_contract)
    if args.preview:
        import matplotlib
        matplotlib.use("Agg")
        import matplotlib.pyplot as plt
        from mpl_toolkits.mplot3d.art3d import Poly3DCollection
        fig = plt.figure(figsize=(12, 5))
        axes = [fig.add_subplot(121, projection="3d"), fig.add_subplot(122, projection="3d")]
        colors = ["#f4a74b", "#56a9da", "#8dca78"]
        for component, group in enumerate(groups):
            local = original_p[group["source_local_vertices"]]
            faces = local[np.array(group["local_triangles"])]
            axes[0].add_collection3d(Poly3DCollection(faces, facecolor=colors[component], edgecolor="none", alpha=.9))
            if component == args.component:
                axes[1].add_collection3d(Poly3DCollection(faces, facecolor=colors[component], edgecolor="#473222", linewidth=.08))
        for axis, pts in zip(axes, [original_p, xyz]):
            lo, hi = pts.min(0), pts.max(0)
            ctr = (lo+hi)*.5
            span = (hi-lo).max()*.55
            axis.set_xlim(ctr[0]-span, ctr[0]+span);axis.set_ylim(ctr[1]-span, ctr[1]+span);axis.set_zlim(ctr[2]-span, ctr[2]+span)
            axis.set_box_aspect([1,1,1]);axis.set_xlabel("source X (m)");axis.set_ylabel("source Y (m)");axis.set_zlabel("source Z (m)")
            axis.view_init(elev=28, azim=-65)
        axes[0].set_title("Original fan: 3 exact connected components")
        axes[1].set_title("Selected component: original 708 vertices / 1001 triangles")
        axes[1].quiver(*center, *(forward*.12), color="red", arrow_length_ratio=.13)
        fig.tight_layout();fig.savefig(out / "geometry_component_preview.png", dpi=170);plt.close(fig)
    print("staged", len(vertices), "original vertices", len(triangles), "original triangles; source has", len(groups), "components")
    print("candidate modelForward", (C@forward).tolist())

if __name__ == "__main__":
    main()
