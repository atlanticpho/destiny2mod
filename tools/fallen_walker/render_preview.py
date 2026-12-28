"""Offline preview of the delivered BB cube hierarchy, not a game screenshot."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import bpy, json, math, sys
from pathlib import Path
from mathutils import Vector, Matrix, Euler

ROOT=_project_path(Path(__file__)).resolve().parents[2];ART=_project_path(ROOT/'art/enemies/fallen_walker');OUT=ART/'preview';OUT.mkdir(exist_ok=True)
DETAIL='--detail' in sys.argv
STEM='fallen_walker_detail' if DETAIL else 'fallen_walker'
if DETAIL:OUT=ART/'preview/detail';OUT.mkdir(exist_ok=True)
D=json.loads((ART/(STEM+'.bbmodel')).read_text(encoding='utf-8'))
STATE=json.loads((ART/('export/'+STEM+'.states.json')).read_text(encoding='utf-8'))
C=Matrix(((1,0,0),(0,0,-1),(0,1,0)))
def pos(v):return C@Vector(v)/8
def rot(v):return (C@Euler([math.radians(x) for x in v],'XYZ').to_matrix()@C.transposed()).to_4x4()
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False)
scene=bpy.context.scene;scene.render.engine='CYCLES';scene.cycles.samples=24
scene.render.resolution_x=1440;scene.render.resolution_y=1080;scene.render.resolution_percentage=100
scene.world.use_nodes=True;scene.world.node_tree.nodes.get('Background').inputs[0].default_value=(.11,.15,.19,1);scene.world.node_tree.nodes.get('Background').inputs[1].default_value=.55
scene.view_settings.view_transform='AgX'
base=bpy.data.images.load(str(ART/(STEM+'.png')));mask=bpy.data.images.load(str(ART/(STEM+'_emissive.png')))
materials={}
for name,strength in [('surface',0),('signal',1.2),('leg_glow',2.4),('core_glow',3.5)]:
    m=bpy.data.materials.new(name);m.use_nodes=True;nodes=m.node_tree.nodes;nodes.clear();bs=nodes.new('ShaderNodeBsdfPrincipled');output=nodes.new('ShaderNodeOutputMaterial');m.node_tree.links.new(bs.outputs[0],output.inputs['Surface'])
    tex=nodes.new('ShaderNodeTexImage');tex.image=base;tex.interpolation='Closest';m.node_tree.links.new(tex.outputs['Color'],bs.inputs['Base Color']);m.node_tree.links.new(tex.outputs['Alpha'],bs.inputs['Alpha']);bs.inputs['Roughness'].default_value=.65;bs.inputs['Metallic'].default_value=.45
    if strength:
        t=nodes.new('ShaderNodeTexImage');t.image=mask;m.node_tree.links.new(t.outputs['Color'],bs.inputs['Emission Color']);bs.inputs['Emission Strength'].default_value=strength
    materials[name]=m
bones={};pivots={}
for g in D['groups']:
    name=g['name'];o=bpy.data.objects.new(name,None);scene.collection.objects.link(o);bones[name]=o;pivots[name]=pos(g['origin'])
for name,o in bones.items():
    par=STATE['bones'][name]['parent']
    if par:o.parent=bones[par];o.location=pivots[name]-pivots[par]
    else:o.location=pivots[name]
meshes=[]
cube_bones={}
byuuid={g['uuid']:g['name'] for g in D['groups']}
def visit(n):
    name=byuuid[n['uuid']]
    for c in n['children']:
        if isinstance(c,dict):visit(c)
        else:cube_bones[c]=name
for n in D['outliner']:visit(n)
# BB face corner ordering, atlas origin upper-left.
F={'north':(1,0,3,2),'south':(4,5,6,7),'west':(0,4,7,3),'east':(5,1,2,6),'up':(3,7,6,2),'down':(0,1,5,4)}
for e in D['elements']:
    lo,hi=e['from'],e['to'];x,y,z=lo;X,Y,Z=hi
    vertices=[(x,y,z),(X,y,z),(X,Y,z),(x,Y,z),(x,y,Z),(X,y,Z),(X,Y,Z),(x,Y,Z)]
    orig=pos(e['origin']);R=rot(e.get('rotation',[0,0,0])).to_3x3();bn=cube_bones[e['uuid']]
    vs=[R@(pos(v)-orig)+orig-pivots[bn] for v in vertices]
    faces={f:ix for f,ix in F.items() if e['faces'][f]['texture'] is not None and not (Z==z and f=='north')}
    mesh=bpy.data.meshes.new(e['name']);mesh.from_pydata(vs,[],list(faces.values()));mesh.update()
    uv=mesh.uv_layers.new(name='UVMap')
    for poly,(face,indices) in zip(mesh.polygons,faces.items()):
        u,v,U,V=e['faces'][face]['uv'];coords=[(u/2048,1-V/2048),(U/2048,1-V/2048),(U/2048,1-v/2048),(u/2048,1-v/2048)]
        for loop,coord in zip(poly.loop_indices,coords):uv.data[loop].uv=coord
    obj=bpy.data.objects.new(e['name'],mesh);scene.collection.objects.link(obj);obj.parent=bones[bn]
    mat=STATE['emission']['material_by_cube'][e['uuid']];obj['surface']=mat;obj['bone']=bn
    mesh.materials.append(materials['signal' if mat=='eye' else 'surface']);meshes.append(obj)

# Studio floor and clear rim light make the cube structure assessable.
bpy.ops.mesh.primitive_plane_add(size=200,location=(0,0,-.04));floor=bpy.context.object;floor.name='Preview floor'
m=bpy.data.materials.new('Floor');m.diffuse_color=(.035,.047,.059,1);floor.data.materials.append(m)
center=Vector((0,.6,3.2))
for name,off,power,size in [('Key',(-8,8,15),2600,10),('Fill',(9,4,7),1450,8),('Rim',(0,-9,12),2900,7)]:
    ld=bpy.data.lights.new(name,'AREA');ld.energy=power;ld.shape='DISK';ld.size=size
    o=bpy.data.objects.new(name,ld);scene.collection.objects.link(o);o.location=off;o.rotation_euler=(center-o.location).to_track_quat('-Z','Y').to_euler()
cam=bpy.data.cameras.new('Asset preview');co=bpy.data.objects.new('Asset preview',cam);scene.collection.objects.link(co);scene.camera=co;cam.type='ORTHO';cam.ortho_scale=20.8
co.location=(13,18,12);co.rotation_euler=(center-co.location).to_track_quat('-Z','Y').to_euler()
anims={a['name']:a for a in D['animations']}
def sample(frames,ch,t):
    fs=sorted([f for f in frames if f['channel']==ch],key=lambda f:f['time'])
    if not fs:return [1,1,1] if ch=='scale' else [0,0,0]
    def v(f):return Vector([float(f['data_points'][0][c]) for c in 'xyz'])
    if t<=fs[0]['time']:return v(fs[0])
    for a,b in zip(fs,fs[1:]):
        if t<=b['time']:return v(a).lerp(v(b),(t-a['time'])/(b['time']-a['time']))
    return v(fs[-1])
def pose(anim=None,t=0,broken=None):
    for n,o in bones.items():
        par=STATE['bones'][n]['parent'];o.location=pivots[n]-(pivots[par] if par else Vector((0,0,0)));o.rotation_euler=(0,0,0);o.scale=(1,1,1)
    if anim:
        for a in anims[anim]['animators'].values():
            n=a['name'];o=bones[n];fs=a['keyframes'];o.location+=pos(sample(fs,'position',t));o.rotation_euler=rot(sample(fs,'rotation',t)).to_euler();sc=sample(fs,'scale',t);o.scale=(sc[0],sc[2],sc[1])
    if broken:bones['armor_'+broken].scale=(0,0,0)
    for o in meshes:
        mat=o['surface'];active=mat=='core_glow' and anim in ('stagger_open','core_exposed','recover')
        if mat=='leg_glow':active=broken and o['bone']=='weakpoint_'+broken
        o.data.materials[0]=materials[mat if active else 'signal' if mat=='eye' else 'surface']
    bpy.context.view_layer.update()
def render(file):scene.render.filepath=str(file);bpy.ops.render.render(write_still=True)
args=sys.argv[sys.argv.index('--')+1:] if '--' in sys.argv else []
if '--video' in args:
    # Image sequence is deliberately separate from editable source/animation data.
    seq=OUT/'frames';seq.mkdir(exist_ok=True);scene.render.engine='BLENDER_EEVEE';scene.render.resolution_x=960;scene.render.resolution_y=720;scene.cycles.samples=8
    shots=[('walk',3.2,None),('main_cannon_fire',2.4,None),('stagger_open',1.8,'left_front'),('core_exposed',2,'left_front'),('recover',2.4,'left_front')]
    i=0
    for name,length,br in shots:
        for f in range(round(length*20)):
            pose(name,f/20,br);render(seq/f'{i:04}.png');i+=1
    print('PREVIEW_FRAMES',i)
else:
    pose();render(OUT/'walker_normal.png')
    pose('core_exposed',1,'left_front');render(OUT/'walker_core_exposed.png')
    pose('walk',.55);render(OUT/'walker_walk.png')
    pose();co.location=(0,0,28);co.rotation_euler=(Vector((0,0,0))-co.location).to_track_quat('-Z','Y').to_euler();cam.ortho_scale=21.5;render(OUT/'walker_top.png')
    bpy.ops.wm.save_as_mainfile(filepath=str(OUT/'fallen_walker_preview.blend'))
