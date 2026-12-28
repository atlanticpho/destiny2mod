"""Render the exact Java cube assets, with their face UVs, in a small assembled sample."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import bpy,json,math
from pathlib import Path
from mathutils import Vector
ROOT=_project_path(Path(__file__).resolve().parents[2]/'art/firing_range/block_kit_v1')
ASSET=_project_path(ROOT/'assets/destiny2mod');PREVIEW=_project_path(ROOT/'preview');PREVIEW.mkdir(exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False)
materials={}
for path in (ASSET/'textures/block/range_sample').glob('*.png'):
    m=bpy.data.materials.new(path.stem);m.use_nodes=True;n=m.node_tree.nodes;p=n.get('Principled BSDF');p.inputs['Roughness'].default_value=.88
    tx=n.new('ShaderNodeTexImage');tx.image=bpy.data.images.load(str(path));tx.image.pack();tx.interpolation='Closest';tx.extension='REPEAT';m.node_tree.links.new(tx.outputs['Color'],p.inputs['Base Color'])
    if path.stem in ['damage','console','lamp']:
        m.node_tree.links.new(tx.outputs['Color'],p.inputs['Emission Color']);p.inputs['Emission Strength'].default_value=.35 if path.stem!='lamp' else 1.2
    materials[path.stem]=m
cache={};placed=[]
def build(name):
    if name in cache:return cache[name]
    model=json.loads((ASSET/f'models/block/range_sample/{name}.json').read_text());verts=[];faces=[];uvs=[];mats=[]
    for e in model['elements']:
        x,y,z=[v/16 for v in e['from']];X,Y,Z=[v/16 for v in e['to']]
        # All face orders are outward, with UV corners starting at image bottom-left.
        planes={'north':[(X,y,z),(x,y,z),(x,Y,z),(X,Y,z)],'south':[(x,y,Z),(X,y,Z),(X,Y,Z),(x,Y,Z)],'west':[(x,y,z),(x,y,Z),(x,Y,Z),(x,Y,z)],'east':[(X,y,Z),(X,y,z),(X,Y,z),(X,Y,Z)],'up':[(x,Y,z),(x,Y,Z),(X,Y,Z),(X,Y,z)],'down':[(x,y,Z),(x,y,z),(X,y,z),(X,y,Z)]}
        for face,data in e['faces'].items():
            start=len(verts);verts += [(p[0],-p[2],p[1]) for p in planes[face]];faces.append(tuple(range(start,start+4)))
            u,v,U,V=[f/16 for f in data['uv']];uvs.append([(u,1-V),(U,1-V),(U,1-v),(u,1-v)]);mats.append(data['texture'][1:])
    mesh=bpy.data.meshes.new(name);mesh.from_pydata(verts,[],faces);mesh.update();layer=mesh.uv_layers.new()
    used=sorted(set(mats))
    for key in used:mesh.materials.append(materials[key])
    for poly,uv,mat in zip(mesh.polygons,uvs,mats):
        poly.material_index=used.index(mat)
        for i,value in zip(poly.loop_indices,uv):layer.data[i].uv=value
    cache[name]=mesh;return mesh
def put(name,x,y,z,angle=0):
    obj=bpy.data.objects.new(name,build(name));bpy.context.collection.objects.link(obj)
    # Rotate around block centre, same convention as model variants.
    a=math.radians(-angle);obj.rotation_euler.z=a
    c=Vector((.5,-.5,0));rot=Vector((math.cos(a)*c.x-math.sin(a)*c.y,math.sin(a)*c.x+math.cos(a)*c.y,0))
    obj.location=Vector((x,-z,y))+c-rot
    placed.append(dict(model=name,position=[x,y,z],rotation_y=angle));return obj
for x in range(10):
    for z in range(7):put('floor',x,-1,z)
for x in range(10):
    for y in range(4):
        if x not in [6,7,8]:put('structure_light',x,y,6)
for z in range(2,5):
    for y in range(3):put('structure_light',0,y,z)
for x in [0,5]:
    for y in range(3):put('beam',x,y,5)
for x in range(10):put('truss',x,3,5)
for x in range(1,9):put('track_lit' if x in [2,4,7] else 'track_straight',x,2,3)
put('track_corner',9,2,3,0)
for z in range(1,3):put('track_straight',9,2,z,90)
for x in range(6,10):
    for z in range(3,6):put('floor',x,0,z)
for x in [6,7]:put('stairs',x,0,2)
put('stairs_outer',8,0,2)
put('slab',9,0,2)
for x in [6,7,8]:put('rail_straight',x,1,5)
put('rail_corner',9,1,5,270)
for z in [3,4]:put('rail_straight',9,1,z,90)
put('gate_closed',8,1,3)
for x in range(1,6):put('hazard_panel',x,0,1)
for z in range(2,5):put('grate_panel',1,0,z)
for x in [2,4]:
    put('display_stand',x,0,2);put('damage_panel',x,1,2)
put('console',7,1,4)
put('spawn_pad',3,0,4)
put('crate',1,0,5);put('crate',2,0,5);put('crate',1,1,5)
for x in [1,2,3,4]:put('conduit',x,2,5)
for x in [6,7,8]:
    for y in [1,2]:put('damage_panel',x,y,6)
# Preview text is deliberately separate from the reusable screen block mesh.
ink=bpy.data.materials.new('Preview display text');ink.use_nodes=True
p=ink.node_tree.nodes.get('Principled BSDF');p.inputs['Base Color'].default_value=(.72,.85,.73,1)
p.inputs['Emission Color'].default_value=(.72,.85,.73,1);p.inputs['Emission Strength'].default_value=.7
def display_text(body,x,y,z,size):
    d=bpy.data.curves.new('DEMO ONLY '+body,'FONT');d.body=body;d.size=size;d.align_x='CENTER';d.align_y='CENTER';d.extrude=0
    o=bpy.data.objects.new(d.name,d);bpy.context.collection.objects.link(o)
    o.location=(x,-z,y);o.rotation_euler=(math.pi/2,0,math.pi);d.materials.append(ink)
for x in [2,4]:
    display_text('DAMAGE',x+.5,1.79,2.30,.12)
    display_text('12480',x+.5,1.54,2.30,.24)
    display_text('DPS  3120',x+.5,1.23,2.30,.12)
display_text('TEAM TOTAL',7.5,2.70,6.24,.23)
display_text('24 960',7.5,2.31,6.24,.42)
display_text('DPS   6240',7.5,1.69,6.24,.25)
display_text('SAMPLE DISPLAY',7.5,1.31,6.24,.14)
# Neutral 1.8-block cuboid scale reference, not a new mod entity.
def solid(name,color):
    m=bpy.data.materials.new(name);m.diffuse_color=(*color,1);return m
refmat=solid('1.8 block scale reference',(.19,.35,.37))
def refbox(name,position,size):
    bpy.ops.mesh.primitive_cube_add(size=1,location=position);o=bpy.context.object;o.name=name;o.dimensions=size;o.data.materials.append(refmat)
for name,pos,size in [('Head',(4.6,1.0,1.57),(.45,.45,.46)),('Body',(4.6,1.0,1.01),(.5,.28,.66)),('Arm L',(4.22,1,1.01),(.24,.28,.66)),('Arm R',(4.98,1,1.01),(.24,.28,.66)),('Leg L',(4.46,1,.34),(.24,.28,.68)),('Leg R',(4.74,1,.34),(.24,.28,.68))]:refbox('Scale reference '+name,pos,size)
scene=bpy.context.scene;scene.render.engine='CYCLES';scene.cycles.samples=32;scene.cycles.use_denoising=True
scene.render.resolution_x=1600;scene.render.resolution_y=1100;scene.render.resolution_percentage=100
scene.world.use_nodes=True;scene.world.node_tree.nodes['Background'].inputs[0].default_value=(.28,.34,.4,1);scene.world.node_tree.nodes['Background'].inputs[1].default_value=.55
scene.view_settings.view_transform='Standard'
floor=solid('Studio ground',(.075,.10,.12));bpy.ops.mesh.primitive_plane_add(size=200,location=(0,0,-1.03));bpy.context.object.data.materials.append(floor)
def light(name,position,power,size,color):
    d=bpy.data.lights.new(name,'AREA');d.energy=power;d.shape='DISK';d.size=size;d.color=color;o=bpy.data.objects.new(name,d);bpy.context.collection.objects.link(o);o.location=position;o.rotation_euler=(Vector((4,-3,0))-o.location).to_track_quat('-Z','Y').to_euler()
light('Soft key',(1,5,10),1900,8,(1,.94,.81));light('Cool fill',(10,-2,7),1300,7,(.75,.87,1));light('Rear fill',(4,-8,9),1500,5,(1,.83,.57))
data=bpy.data.cameras.new('Sample camera');cam=bpy.data.objects.new('Sample camera',data);bpy.context.collection.objects.link(cam);scene.camera=cam
def camera(p,target,lens=45):cam.location=p;cam.rotation_euler=(Vector(target)-cam.location).to_track_quat('-Z','Y').to_euler();data.lens=lens
camera((15,15,12),(4.5,-2.6,1.1),48)
scene.render.filepath=str(PREVIEW/'01-assembled-sample.png');bpy.ops.render.render(write_still=True)
bpy.ops.wm.save_as_mainfile(filepath=str(_project_path(ROOT/'block_kit_sample.blend')))
camera((8,-.7,2.1),(7.6,-4.4,1.5),42);scene.render.resolution_x=1440;scene.render.resolution_y=1000
scene.render.filepath=str(PREVIEW/'02-console-and-connections.png');bpy.ops.render.render(write_still=True)
camera((3.5,1,1.62),(3.5,-5,1.5),22)
scene.render.filepath=str(PREVIEW/'03-eye-height.png');bpy.ops.render.render(write_still=True)
(_project_path(ROOT/'sample_placements.json')).write_text(json.dumps(placed,indent=2),encoding='utf-8')
print('Sample assembled from',len(placed),'reused block placements.')
