"""Bake plated source albedo at 2048 into the user's unchanged atlas UVs.

Run Blender with the original Sunshot blend loaded. Never save that blend.
Match triangles in world space, retaining original UV seams for texture lookup.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import bpy, runpy, math, itertools
from mathutils import Vector
from mathutils.bvhtree import BVHTree
from mathutils.geometry import barycentric_transform
from pathlib import Path
R=_project_path(Path(__file__)).resolve().parents[1]
cfg=_project_path(Path('E:/D2RIPPER/DARE OUTPUT/GearOutput13/Sunshot_info.cfg'))
runpy.run_path(str(_project_path(R/'tools/restore_class_weapon_materials.py')),init_globals={'cfg_path':cfg})
def key(v):return tuple(round(x,5) for x in v)
lookup={};materials={};near={};faces={};triangles=[];bvhverts=[]
def cell(corners):return tuple(math.floor(sum(k[i] for k in corners)/len(corners)*1000) for i in range(3))
for ob in list(bpy.data.objects):
    if ob.type!='MESH':continue
    me=ob.data;me.calc_loop_triangles();uv=me.uv_layers.active
    for poly in me.polygons:
        coords={key(ob.matrix_world@me.vertices[me.loops[li].vertex_index].co):tuple(uv.data[li].uv) for li in poly.loop_indices}
        for k in coords:faces.setdefault(cell([k]),[]).append((coords,me.materials[poly.material_index]))
    for tri in me.loop_triangles:
        corners={key(ob.matrix_world@me.vertices[me.loops[li].vertex_index].co):tuple(uv.data[li].uv) for li in tri.loops}
        lookup[tuple(sorted(corners))]=(corners,me.materials[tri.material_index])
        triangles.append((corners,me.materials[tri.material_index]));bvhverts.extend(corners)
        near.setdefault(cell(corners),[]).append((corners,me.materials[tri.material_index]))
    bpy.data.objects.remove(ob,do_unlink=True)
bvh=BVHTree.FromPolygons(bvhverts,[range(i,i+3) for i in range(0,len(bvhverts),3)],all_triangles=True)
bpy.ops.wm.obj_import(filepath='E:/命运2模型素材/sunshot/raw/sunshot.obj',forward_axis='NEGATIVE_Z',up_axis='Y')
objects=[o for o in bpy.context.selected_objects if o.type=='MESH']
matched=0;missing=[]
for ob in objects:
    me=ob.data;atlas=me.uv_layers.active;atlas.name='ATLAS';src=me.uv_layers.new(name='SRC_UV')
    me.materials.clear();slots={}
    for poly in me.polygons:
        corners=[key(ob.matrix_world@me.vertices[me.loops[li].vertex_index].co) for li in poly.loop_indices]
        found=lookup.get(tuple(sorted(corners)))
        if not found:
            c=cell(corners)
            for delta in itertools.product((-1,0,1),repeat=3):
                for coords,mat in near.get(tuple(c[i]+delta[i] for i in range(3)),[]):
                    mapping={k:min(coords,key=lambda v:sum((k[i]-v[i])**2 for i in range(3))) for k in corners}
                    if len(set(mapping.values()))==len(corners) and all(sum((k[i]-v[i])**2 for i in range(3))<4e-10 for k,v in mapping.items()):
                        found=({k:coords[v] for k,v in mapping.items()},mat);break
                if found:break
        if not found:
            c=cell([corners[0]])
            for delta in itertools.product((-1,0,1),repeat=3):
                for coords,mat in faces.get(tuple(c[i]+delta[i] for i in range(3)),[]):
                    mapping={k:min(coords,key=lambda v:sum((k[i]-v[i])**2 for i in range(3))) for k in corners}
                    if len(set(mapping.values()))==len(corners) and all(sum((k[i]-v[i])**2 for i in range(3))<4e-10 for k,v in mapping.items()):
                        found=({k:coords[v] for k,v in mapping.items()},mat);break
                if found:break
        if not found:
            center=sum((Vector(k) for k in corners),Vector())/len(corners)
            point,normal,index,distance=bvh.find_nearest(center)
            if index is not None and distance<.002:
                coords,mat=triangles[index];vs=list(coords);uvs=[Vector((*coords[v],0)) for v in vs]
                found=({k:tuple(barycentric_transform(Vector(k),*[Vector(v) for v in vs],*uvs))[:2] for k in corners},mat)
        if not found:missing.append((ob.name,corners));continue
        coords,mat=found
        if mat.name not in slots:slots[mat.name]=len(me.materials);me.materials.append(mat);materials[mat.name]=mat
        poly.material_index=slots[mat.name]
        for li,k in zip(poly.loop_indices,corners):src.data[li].uv=coords[k]
        matched+=1
    me.uv_layers.active=atlas;atlas.active_render=True
assert not missing,('Unmatched triangles',len(missing),missing[:2])
api=runpy.run_path('D:/D2BakeTool/d2_bake.py',run_name='uv_bake_helpers')
api['force_source_uv'](list(materials.values()),'SRC_UV')
img=bpy.data.images.new('Sunshot2048',width=2048,height=2048,alpha=True)
for mat in materials.values():
    nt=mat.node_tree;bs=nt.nodes.get('D2Display_Principled');out=next(n for n in nt.nodes if n.type=='OUTPUT_MATERIAL')
    emit=nt.nodes.new('ShaderNodeEmission');color=bs.inputs['Base Color']
    if color.is_linked:nt.links.new(color.links[0].from_socket,emit.inputs['Color'])
    else:emit.inputs['Color'].default_value=color.default_value
    nt.links.new(emit.outputs[0],out.inputs['Surface'])
    target=nt.nodes.new('ShaderNodeTexImage');target.image=img;nt.nodes.active=target
scene=bpy.context.scene;scene.render.engine='CYCLES';scene.cycles.samples=1
scene.render.bake.use_clear=True;scene.render.bake.margin=4
bpy.ops.object.select_all(action='DESELECT')
for ob in objects:ob.select_set(True)
bpy.context.view_layer.objects.active=objects[0]
bpy.ops.object.bake(type='EMIT')
dest=_project_path(R/'build/sunshot-restored-2048.png');img.filepath_raw=str(dest);img.file_format='PNG';img.save()
print('SOURCE_UV_BAKE_OK',matched,dest)


