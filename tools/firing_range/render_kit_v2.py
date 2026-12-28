"""Render v2 Java models and separate original-geometry comparison fixtures."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import bpy,json,math,sys
from pathlib import Path
from mathutils import Vector,Matrix
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,str(_project_path(Path(__file__)).resolve().parent))
from model_geometry_v2 import elements as model_elements
OUT=_project_path(ROOT/'art/firing_range/block_kit_v2');SRC=_project_path(ROOT/'art/firing_range/source_24238629');A=OUT/'assets/destiny2mod'
P=OUT/'preview';P.mkdir(exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False)
materials={};cache={};content=[]
color_audit=json.loads((OUT/'source_color_audit.json').read_text())
source_palette_materials={}
def plain(n,rgb):
    m=bpy.data.materials.new(n);m.use_nodes=True;p=m.node_tree.nodes.get('Principled BSDF');p.inputs['Base Color'].default_value=(*rgb,1);p.inputs['Roughness'].default_value=.8;return m
source_mat=plain('Native geometry - diagnostic only',(.37,.42,.44))
for path in (A/'textures/block/range_v2').glob('*.png'):
    m=plain(path.stem,(.5,.5,.5));tx=m.node_tree.nodes.new('ShaderNodeTexImage');tx.image=bpy.data.images.load(str(path));tx.image.pack();tx.interpolation='Closest'
    p=m.node_tree.nodes.get('Principled BSDF');m.node_tree.links.new(tx.outputs['Color'],p.inputs['Base Color']);m.node_tree.links.new(tx.outputs['Alpha'],p.inputs['Alpha'])
    if path.stem.startswith('src_80b02946_p1_'):m.node_tree.links.new(tx.outputs['Color'],p.inputs['Emission Color']);p.inputs['Emission Strength'].default_value=.6
    materials[path.stem]=m
def model(n):
    if n in cache:return cache[n]
    d=json.loads((A/f'models/block/range_v2/{n}.json').read_text());vs=[];fs=[];uvs=[];ms=[]
    for e in model_elements(d):
        x,y,z=[v/16 for v in e['from']];X,Y,Z=[v/16 for v in e['to']]
        planes={'north':[(X,y,z),(x,y,z),(x,Y,z),(X,Y,z)],'south':[(x,y,Z),(X,y,Z),(X,Y,Z),(x,Y,Z)],'west':[(x,y,z),(x,y,Z),(x,Y,Z),(x,Y,z)],'east':[(X,y,Z),(X,y,z),(X,Y,z),(X,Y,Z)],'up':[(x,Y,Z),(X,Y,Z),(X,Y,z),(x,Y,z)],'down':[(x,y,z),(X,y,z),(X,y,Z),(x,y,Z)]}
        for f,fd in e['faces'].items():
            points=planes[f]
            if 'rotation' in e:
                r=e['rotation'];o=Vector([v/16 for v in r['origin']]);mat=Matrix.Rotation(math.radians(r['angle']),3,r['axis'].upper());points=[mat@(Vector(v)-o)+o for v in points]
            k=len(vs);vs += [(v[0],-v[2],v[1]) for v in points];fs.append(list(range(k,k+4)));u,v,U,V=[a/16 for a in fd['uv']];uvs.append([(u,1-V),(U,1-V),(U,1-v),(u,1-v)]);ms.append(fd['texture'][1:])
    m=bpy.data.meshes.new(n);m.from_pydata(vs,[],fs);m.update();uv=m.uv_layers.new();names=sorted(set(ms))
    for t in names:m.materials.append(materials[t])
    for p,coords,t in zip(m.polygons,uvs,ms):
        p.material_index=names.index(t)
        for i,v in zip(p.loop_indices,coords):uv.data[i].uv=v
    cache[n]=m;return m
def put(n,p=(0,0,0),scale=1):
    o=bpy.data.objects.new(n,model(n));bpy.context.collection.objects.link(o);o.location=p;o.scale=(scale,)*3;content.append(o);return o
def native(tag,folder,p,width=None,height=None,swap=False):
    source=SRC/folder/f'{tag}.json'
    if (SRC/'color_entities'/f'{tag}.json').exists():source=SRC/'color_entities'/f'{tag}.json'
    d=json.loads(source.read_text(encoding='utf-8-sig'));vs=[];fs=[];uvs=[];indices=[];mats=[]
    rows=color_audit['meshes'][tag]
    for i,part in enumerate(d['parts']):
        row=rows[i]
        # Animated effects/decals aren't opaque colour. Keep the source body;
        # don't silently paint an unsupported effect grey or black.
        if row['status']!='opaque_albedo':continue
        identity=f'{tag}_part_{i}'
        if identity not in source_palette_materials:
            m=plain('SOURCE palette '+identity,tuple(row['linear_mean']))
            if tag=='80CB7A57' and i==0:
                tx=m.node_tree.nodes.new('ShaderNodeTexImage');tx.image=bpy.data.images.load(str(OUT/'palette_assets/banner_cloth.png'));tx.image.pack();tx.interpolation='Closest'
                m.node_tree.links.new(tx.outputs['Color'],m.node_tree.nodes.get('Principled BSDF').inputs['Base Color'])
            source_palette_materials[identity]=m
        mats.append(source_palette_materials[identity]);mi=len(mats)-1
        ids={v:j+len(vs) for j,v in enumerate(part['vertex_indices'])};vs+=part['positions'];uvs+=part.get('uv',[[0,0]]*len(part['positions']))
        for t in part['triangles']:fs.append([ids[v] for v in t]);indices.append(mi)
    vs=[(-v[1],v[0],v[2]) if swap else (v[0],-v[1],v[2]) for v in vs]
    lo=[min(v[a] for v in vs) for a in range(3)];hi=[max(v[a] for v in vs) for a in range(3)]
    scale=width/(hi[0]-lo[0]) if width else height/(hi[2]-lo[2])
    vs=[((v[0]-(lo[0]+hi[0])/2)*scale,(v[1]-(lo[1]+hi[1])/2)*scale,(v[2]-lo[2])*scale) for v in vs]
    mesh=bpy.data.meshes.new('SOURCE GEOMETRY + STATIC PALETTE '+tag);mesh.from_pydata(vs,[],fs);mesh.update()
    for mat in mats:mesh.materials.append(mat)
    layer=mesh.uv_layers.new()
    for poly,mi in zip(mesh.polygons,indices):
        poly.material_index=mi
        for loop in poly.loop_indices:layer.data[loop].uv=uvs[mesh.loops[loop].vertex_index]
    o=bpy.data.objects.new('SOURCE static material palette '+tag,mesh);bpy.context.collection.objects.link(o);o.location=p;content.append(o);return o

scene=bpy.context.scene;scene.render.engine='CYCLES';scene.cycles.samples=32;scene.cycles.use_denoising=True
scene.render.resolution_percentage=100;scene.render.resolution_x=2100;scene.render.resolution_y=1600
scene.world.use_nodes=True;scene.world.node_tree.nodes['Background'].inputs[0].default_value=(.24,.27,.3,1);scene.world.node_tree.nodes['Background'].inputs[1].default_value=.6;scene.view_settings.view_transform='Standard'
floor=plain('Review background',(.055,.065,.074));bpy.ops.mesh.primitive_plane_add(size=200,location=(0,0,-.06));bpy.context.object.data.materials.append(floor)
for name,pos,power,size in [('Key',(0,5,15),2100,12),('Fill',(16,0,10),1600,10)]:
    d=bpy.data.lights.new(name,'AREA');d.energy=power;d.size=size;o=bpy.data.objects.new(name,d);bpy.context.collection.objects.link(o);o.location=pos;o.rotation_euler=(Vector((6,-4,0))-o.location).to_track_quat('-Z','Y').to_euler()
d=bpy.data.cameras.new('Review camera');cam=bpy.data.objects.new('Review camera',d);bpy.context.collection.objects.link(cam);scene.camera=cam
def camera(p,target,ortho=None):
    cam.location=p;cam.rotation_euler=(Vector(target)-cam.location).to_track_quat('-Z','Y').to_euler();d.type='ORTHO' if ortho else 'PERSP';d.ortho_scale=ortho or 10;d.lens=40
labelmat=plain('Review labels',(.7,.76,.73))
def label(body,p,size=.19):
    t=bpy.data.curves.new(body,'FONT');t.body=body;t.size=size;t.align_x='CENTER';t.align_y='CENTER';o=bpy.data.objects.new(body,t);bpy.context.collection.objects.link(o);o.location=p;o.rotation_euler=cam.rotation_euler;t.materials.append(labelmat);content.append(o)

def board_review():
    global content
    for o in content:o.hide_render=True
    content=[]
    ground=next(o for o in bpy.data.objects if o.type=='MESH' and o.data.materials and o.data.materials[0]==floor)
    ground.hide_render=True
    scene.render.resolution_x=1800;scene.render.resolution_y=850
    camera((0,12,1.35),(0,0,.55),5.3)
    native('80CC7993','entities_review',(-1.3,0,0),width=2,swap=True)
    put('damage_board',(.8,.5,.84/16))
    label('SOURCE / 80CC7993',(-1.3,.1,-.2),.12)
    label('MC / SINGLE 2-BLOCK MODEL',(1.3,.1,-.2),.12)
    scene.render.filepath=str(P/'13-damage-board-front.png');bpy.ops.render.render(write_still=True)
    # Equal per-object rotation keeps both profiles at the same viewing angle.
    for o in content:
        if o.type=='MESH':o.rotation_euler.z=math.radians(25)
    scene.render.filepath=str(P/'14-damage-board-oblique.png');bpy.ops.render.render(write_still=True)
    bpy.ops.wm.save_as_mainfile(filepath=str(OUT/'damage_board_review.blend'))

if '--board-only' in sys.argv:
    board_review();sys.exit(0)

def texture_review():
    global content
    for o in content:o.hide_render=True
    content=[]
    ground=next(o for o in bpy.data.objects if o.type=='MESH' and o.data.materials and o.data.materials[0]==floor)
    ground.hide_render=False
    scene.render.resolution_x=1800;scene.render.resolution_y=1250
    for x in range(3):
        for z in range(2):put('plate',(x,-z,-1))
    put('stairs',(2,-2,0));put('slab',(1,-2,0));put('wall',(0,-3,0))
    put('wall',(1,-3,0));put('rail_middle',(0,-1,0));put('rail_end_right',(1,-1,0))
    put('ibeam_x',(3.4,-.2,0));put('terminal',(3.5,-2.1,0));put('crate',(4.5,-2.5,0))
    camera((7,10,8),(2,-1,.35),8.5)
    label('SOURCE TEXTURE PATCHES / 32px PER BLOCK',(2,1.3,-.15),.17)
    scene.render.filepath=str(P/'17-texture-closeup.png');bpy.ops.render.render(write_still=True)
    bpy.ops.wm.save_as_mainfile(filepath=str(OUT/'textured_surface_review.blend'))

if '--texture-only' in sys.argv:
    texture_review();sys.exit(0)

def floor_review():
    global content
    for o in content:o.hide_render=True
    content=[]
    scene.render.resolution_x=1600;scene.render.resolution_y=1100
    for x in range(4):
        for z in range(3):put('plate',(x,-z,-1))
    put('slab',(0,-3,0));put('slab',(1,-3,0))
    put('stairs',(2,-3,0));put('stairs',(3,-3,0))
    camera((7,9,8),(2,-1.3,.15),7)
    scene.render.filepath=str(_project_path(ROOT/'build/floor-before.png') if '--floor-before' in sys.argv else P/'18-floor-surfaces.png')
    bpy.ops.render.render(write_still=True)
    if '--floor-before' not in sys.argv:bpy.ops.wm.save_as_mainfile(filepath=str(OUT/'floor_surface_review.blend'))

if '--floor-only' in sys.argv:
    floor_review();sys.exit(0)

if '--rotations-only' not in sys.argv and '--details-only' not in sys.argv:
    # Six matched shape comparisons. No source mesh belongs to the MC asset package.
    camera((6,25,30),(6,-4.8,.5),20)
    pairs=[('TUBE RAIL','80B03168','meshes','rail_middle',False),('THIN CONTROL PLATE','80B03618','meshes','terminal',True),('ONE DISPLAY MODEL','80CC7993','entities_review','damage_board',True),('PROJECTOR / MOD ADAPTATION','80CC79B5','entities_review','spawn_projector',False),('BANNER / MOD RETURN MARKER','80CB7A57','entities_review','return_beacon',True),('LATCHED EQUIPMENT CASE','80B031A7','meshes','crate',False)]
    for i,(title,tag,folder,n,swap) in enumerate(pairs):
        col=i%2;row=i//2;x=col*7;yy=-row*5.5
        label(title,(x+2.5,yy+1.5,0),.22)
        if n=='rail_middle':
            native(tag,folder,(x+.9,yy,0),width=2.8,swap=swap)
            for j in range(5):put('rail_end' if j==0 else 'rail_end_right' if j==4 else 'rail_middle',(x+2.5+j*.56,yy,0),.56)
        else:
            h={'terminal':1.5,'damage_board':1.25,'spawn_projector':1.875,'return_beacon':2,'crate':.75}[n]
            native(tag,folder,(x+.8,yy,0),width=2 if n=='damage_board' else None,height=h,swap=swap)
            put(n,(x+3.3,yy+.2,0))
        label('SOURCE  '+tag,(x+.8,yy+.7,0),.15);label('MC  32px / block',(x+3.8,yy+.7,0),.15)
    scene.render.filepath=str(P/'01-source-vs-cube.png');bpy.ops.render.render(write_still=True)
    bpy.ops.wm.save_as_mainfile(filepath=str(OUT/'reference_comparison.blend'))
    for o in content:o.hide_render=True
    content=[]

    # A deliberately small construction test, not the final map layout.
    for p in json.loads((OUT/'sample_scene.json').read_text()):
        x,y,z=p['position'];put(p['model'],(x,-z,y))
    for i in range(3):put(f'connected/ibeam_run_{i}',(9+i,-1,0))
    put('ibeam_y',(9,-3,0));put('ibeam_z',(11,-3,0))
    put('stairs_inner',(9,-5,0));put('stairs_outer',(11,-5,0));put('slab_top',(10,-7,0));put('grate',(12,-5,0));put('hazard',(12,-7,0))
    camera((15,18,14),(5.7,-3,1),19)
    scene.render.filepath=str(P/'02-construction-and-connections.png');bpy.ops.render.render(write_still=True)
    bpy.ops.wm.save_as_mainfile(filepath=str(OUT/'construction_sample.blend'))
    if '--overview-only' in sys.argv:
        board_review();sys.exit(0)
    camera((4.8,3.3,2.6),(2,-2.3,.7));scene.render.resolution_x=1600;scene.render.resolution_y=1100
    scene.render.filepath=str(P/'03-edge-detail.png');bpy.ops.render.render(write_still=True)
if '--details-only' not in sys.argv:
    # Dedicated element-rotation review, rendered from the exported JSON. Objects
    # retain their authored cube pivots; the terminal is turned only for side viewing.
    for o in content:o.hide_render=True
    content=[]
    camera((5,15,18),(3,-2.5,.8),12)
    scene.render.resolution_x=1800;scene.render.resolution_y=1450
    put('rail_middle',(0,0,0));put('rail_slope',(1,0,0));put('rail_middle',(2,0,1))
    put('stairs',(1,-1.54,0)).rotation_euler.z=math.pi/2
    put('plate',(2,-.54,0))
    label('SLOPE RAIL  /  45 DEG',(1.5,1.3,.25),.19)
    label('Inset post + octagonal elbows',(1.5,1.6,0),.13)
    o=put('terminal',(5.1,-.1,0),1.25);o.rotation_euler.z=math.radians(60)
    label('CONTROL PLATE  /  +15 DEG',(5.6,1.3,.25),.19)
    label('Lever rotates about its transverse axle',(5.6,1.6,0),.13)
    for i in range(3):put('truss',(i,-6.5,0),1)
    label('TRUSS  /  +45 AND -45 DEG',(1.5,-4.2,.25),.19)
    label('Brace ends meet both chords',(1.5,-3.9,0),.13)
    put('spawn_projector',(5,-6.5,0),1.15)
    label('DEVICE ARM  /  22.5 DEG',(5.6,-4.2,.25),.19)
    label('Source shape, MOD function adaptation',(5.6,-3.9,0),.13)
    scene.render.filepath=str(P/'04-cube-rotations.png');bpy.ops.render.render(write_still=True)
    bpy.ops.wm.save_as_mainfile(filepath=str(OUT/'rotation_sample.blend'))
def clear_review():
    global content
    for obj in content:obj.hide_render=True
    content=[]

def save_review(name):
    scene.render.filepath=str(P/name);bpy.ops.render.render(write_still=True)

clear_review()
scene.render.resolution_x=1800;scene.render.resolution_y=1100
camera((4,8,6),(1.3,0,.9),6)
native('80CC79B5','entities_review',(0,0,0),height=1.875)
put('spawn_projector',(2,-.2,0))
label('SOURCE  80CC79B5',(0,1.2,.05),.16)
label('8 FACETS / ROTATED CUBES',(2.5,1.2,.05),.16)
save_review('05-octagonal-device.png')

clear_review()
# Orthographic side view: source +X maps to MC -Z (towards the operator).
camera((12,0,1.1),(0,0,1.1),5.5)
ground=next(o for o in bpy.data.objects if o.type=='MESH' and o.data.materials and o.data.materials[0]==floor)
ground.hide_render=True
native('80B03618','meshes',(0,1.6,0),height=1.5,swap=True)
put('terminal',(-.5,-1.6,0))
label('SOURCE  /  15.09 DEG',(0,1.6,-.2),.15)
label('MC  /  +15 DEG',(0,-2.1,-.2),.15)
label('SIDE VIEW - front surface normal points upward',(0,-.25,1.95),.13)
save_review('06-terminal-side.png')

clear_review();ground.hide_render=False
put('rail_middle',(0,0,0));put('rail_slope',(1,0,0));put('rail_middle',(2,0,1))
put('stairs',(1,-1.54,0)).rotation_euler.z=math.pi/2;put('plate',(2,-.54,0))
camera((3,6,3.6),(1.5,-.6,1),4.8)
label('INSET POST / OCTAGONAL ELBOWS',(1.5,1,.15),.11)
save_review('07-rail-joints.png')

clear_review();ground.hide_render=True
camera((0,10,1),(0,0,.8),5.5)
native('80B03618','meshes',(-1.5,0,0),height=1.5,swap=True)
put('terminal',(1,0,0))
label('SOURCE  80B03618',(-1.5,0,-.2),.15)
label('MC  /  MECHANICAL LEVER',(1.5,0,-.2),.15)
save_review('08-terminal-front.png')
clear_review();ground.hide_render=True
camera((1,8,4),(.1,0,1.22),2.8)
scene.render.resolution_x=1800;scene.render.resolution_y=1100
native('80B03618','meshes',(-.7,0,0),height=1.5,swap=True)
put('terminal',(.35,0,0))
label('SOURCE / LEVER',(-.7,.8,.97),.085)
label('MC / LEVER',(.85,.8,.97),.085)
save_review('09-terminal-lever.png')
bpy.ops.wm.save_as_mainfile(filepath=str(OUT/'geometry_details.blend'))
board_review()
# Complete palette contact sheet, all reusable template states.
clear_review();ground.hide_render=False
names=list(json.loads((OUT/'manifest.json').read_text())['model_templates'])
scene.render.resolution_x=2400;scene.render.resolution_y=1900
camera((8,22,29),(8,-6,.7),26)
for i,name in enumerate(names):
    col=i%6;row=i//6;x=col*3.3;yy=-row*3.3
    put(name,(x,yy,0))
    label(name,(x+.6,yy+1.05,.02),.17)
label('SOURCE MATERIAL TEXTURES / 32px PER BLOCK / ALL 32 TEMPLATES',(8,3,1),.3)
save_review('15-all-block-colors.png')
bpy.ops.wm.save_as_mainfile(filepath=str(OUT/'all_block_colors.blend'))
texture_review()
floor_review()
print('Rendered reference comparisons and native-JSON construction samples.')
