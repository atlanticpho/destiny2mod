"""Measure the source surface for the detailed, rotated-panel BB model.

The original FBXs and blend remain unchanged. Effects/decals are not treated as
solid geometry. Decimation is performed on copies; exported panels retain UVs.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import bpy,json,re,math
from pathlib import Path
from mathutils import Vector
ROOT=_project_path(Path(__file__)).resolve().parents[2];OUT=_project_path(ROOT/'art/enemies/fallen_walker')
state=json.loads((OUT/'export/fallen_walker.states.json').read_text())
def bb(p):return [p.y*8,p.z*8,-p.x*8]
allowed={'80CB63D3':'81086D45','80CA8D3D':'81086D45','80CB63EF':'80C3634C'}
leg_groups={0:'left_front',1:'right_rear',2:'right_middle',3:'left_middle',4:'left_rear',5:'right_front'}
bone_map={}
chains={
 'left_front':['C6049175','1ABE862E','F7CC5802','A76D3EF3','756B5F77'],
 'left_middle':['BD39E38A','B325CFF2','3EB20C8C','1E20EF87','FA03DA64'],
 'left_rear':['130A3B7F','3D749CA1','6067FD1F','ACF3747A','8C955785'],
 'right_front':['9CBE38E0','5434883E','B17C0102','85FCE387','C736F2FD'],
 'right_middle':['7B18A488','95404CDA','A8D0A4F8','0410CD92','0478E9AE'],
 'right_rear':['9D76C139','138DAA1A','9E1D6CB1','7E8C4EAD','DAADB613']}
for tag,ch in chains.items():
 for i,b in enumerate(ch):bone_map[b]='leg_'+tag+('_upper' if i==0 else '_lower' if i<3 else '_foot')
bone_map.update({'7E92D640':'head','38127F50':'head','913939BB':'head','2F284F30':'head','8710891D':'head','87BD44AC':'head','715DEA18':'head','BDF01E1B':'head'})
objects=[o for o in bpy.data.objects if o.type=='MESH' and o.data.polygons and o.data.materials and o.data.materials[0].name.split('.')[0] in allowed]
total=sum(len(o.data.polygons) for o in objects);triangles=[];reports=[]
for o in objects:
    mat=o.data.materials[0].name.split('.')[0];cp=o.copy();cp.data=o.data.copy();bpy.context.scene.collection.objects.link(cp)
    # Preserve each small functional attachment; distribute the rest by face count.
    ratio=min(1,max(.16,24/max(1,len(cp.data.polygons))))
    dec=cp.modifiers.new('Blockbench surface reduction','DECIMATE');dec.ratio=ratio;dec.use_collapse_triangulate=True
    deps=bpy.context.evaluated_depsgraph_get();ev=cp.evaluated_get(deps);mesh=ev.to_mesh();mesh.calc_loop_triangles()
    group=int(re.search(r'_Group(\d+)',o.name)[1]);prefix=o.name.split('_')[0]
    for tri in mesh.loop_triangles:
        pts=[cp.matrix_world@mesh.vertices[i].co for i in tri.vertices]
        if (pts[1]-pts[0]).cross(pts[2]-pts[0]).length<.00005:continue
        if prefix=='80CC0759' and group in leg_groups:bone='armor_'+leg_groups[group]
        elif prefix=='80CC0759' and group==6:bone='head'
        elif prefix=='80CC07D1':bone='cannon_recoil'
        elif prefix=='80CC0782':bone='chin_recoil'
        elif prefix in ('80CC07AD','80CC07C4'):bone='missile_pod_'+('right' if prefix=='80CC07AD' else 'left')
        else:
            weights={}
            for vi in tri.vertices:
                for g in mesh.vertices[vi].groups:
                    name=cp.vertex_groups[g.group].name.split('.')[-1]
                    # Importer group names are hashes; tolerate a prefixed armature name.
                    name=next((b for b in bone_map if b in name),name)
                    mapped=bone_map.get(name,'body');weights[mapped]=weights.get(mapped,0)+g.weight
            bone=max(weights,key=weights.get) if weights else 'body'
        uvs=[list(mesh.uv_layers.active.data[li].uv) for li in tri.loops]
        triangles.append({'p':[bb(p) for p in pts],'uv':uvs,'texture':allowed[mat],'bone':bone,'source':o.name})
    reports.append({'name':o.name,'before':len(o.data.polygons),'after':len(mesh.loop_triangles)})
    ev.to_mesh_clear();bpy.data.objects.remove(cp,do_unlink=True)
(OUT/'reference/detail_surface.json').write_text(json.dumps({'triangles':triangles,'objects':reports},separators=(',',':')),encoding='utf-8')
print('DETAIL_TRIANGLES',len(triangles),reports,flush=True)
