"""Offline orthographic check of the menu's joint/mesh transforms, not a game screenshot."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import bpy,json,math
from pathlib import Path
from mathutils import Matrix,Vector
R=_project_path(Path(__file__)).resolve().parents[1];A=_project_path(R/'src/main/resources/assets');out=_project_path(R/'build/guardian-preview');out.mkdir(exist_ok=True)
convert=Matrix(((1,0,0,0),(0,0,1,0),(0,-1,0,0),(0,0,0,1)))
def arm(side,hand):
    s=Vector((side*.3125,.125,0));hand=Vector(hand);d=hand-s;distance=max(.126,min(.624,d.length));d.normalize()
    along=(.25**2-.375**2+distance**2)/(2*distance);rad=Vector((side*.7,.5,.05))-s;rad-=d*rad.dot(d);rad.normalize()
    e=s+d*along+rad*math.sqrt(max(0,.25**2-along**2));w=s+d*distance
    u=Matrix.Translation(s)@Vector((0,1,0)).rotation_difference((e-s).normalized()).to_matrix().to_4x4()
    l=Matrix.Translation(e)@Vector((0,1,0)).rotation_difference((w-e).normalized()).to_matrix().to_4x4()@Matrix.Translation((0,-.25,0))
    assert abs((e-s).length-.25)<1e-5 and abs((w-e).length-.375)<1e-5
    return u,l,w
def material(path):
    m=bpy.data.materials.new(str(path));m.use_nodes=True;b=m.node_tree.nodes.get('Principled BSDF');b.inputs['Roughness'].default_value=.7
    im=bpy.data.images.load(str(path),check_existing=True);t=m.node_tree.nodes.new('ShaderNodeTexImage');t.image=im;m.node_tree.links.new(t.outputs['Color'],b.inputs['Base Color']);m.node_tree.links.new(t.outputs['Alpha'],b.inputs['Alpha']);return m
def mesh(name,values,stride,mat,transform):
    coords=[];uv=[]
    for i in range(0,len(values),8):coords.append(convert@(transform@Vector(values[i:i+3])));uv.append((values[i+3],1-values[i+4]))
    me=bpy.data.meshes.new(name);me.from_pydata(coords,[],[list(range(i,i+stride)) for i in range(0,len(coords),stride)]);layer=me.uv_layers.new()
    for loop in me.loops:layer.data[loop.index].uv=uv[loop.vertex_index]
    ob=bpy.data.objects.new(name,me);bpy.context.collection.objects.link(ob);ob.data.materials.append(mat)
for kind,setname,sex,gun,rhand,lhand,direction in [
 ('titan','brave_titan','male','sweetbusiness',(-.17,.53,-.28),(.28,.66,-.36),(.95,.27,-.17)),
 ('hunter','daring_hunter','female','sunshot',(-.47,.43,-.15),(.4,.43,-.2),(-.72,-.6,-.34)),
 ('warlock','wise_warlock','male','riskrunner',(-.37,.7,-.1),(.42,.35,-.2),(-.3,.94,-.17))]:
    bpy.ops.wm.read_factory_settings(use_empty=True);ra=arm(-1,rhand);la=arm(1,lhand)
    transforms=json.loads((A/'destiny2mod/selection_poses'/f'{kind}.json').read_text())['transforms']
    def authored(key):
        a=transforms[key];return Matrix([a[i:i+4] for i in range(0,16,4)]).transposed()
    for p in (A/'destiny2mod/armor_models'/setname/sex).glob('*.json'):
        data=json.loads(p.read_text());ns,path=data['texture'].split(':');mat=material(A/ns/path)
        for i,b in enumerate(data['batches']):
            bone=b['bone'];lower=b['segment']=='lower';tr=ra[lower] if bone=='right_arm' else la[lower] if bone=='left_arm' else Matrix.Translation((-.11875,.75,0)) if bone=='right_leg' else Matrix.Translation((.11875,.75,0)) if bone=='left_leg' else Matrix.Identity(4)
            key=('right_forearm' if lower else 'right_upper_arm') if bone=='right_arm' else ('left_forearm' if lower else 'left_upper_arm') if bone=='left_arm' else bone if bone in ('head','left_leg','right_leg') else 'body'
            mesh(p.stem+str(i),b['vertices'],4,mat,authored(key)@tr)
    tex=A/'destiny2_gunpack/textures/gun/uv/sweetbussiness.png' if kind=='titan' else A/'destiny2mod/class_weapons'/f'{gun}_color.png'
    tr=Matrix.Translation(ra[2])@Vector((0,0,-1)).rotation_difference(Vector(direction).normalized()).to_matrix().to_4x4()
    tr=authored('weapon_'+gun)@tr
    mesh(gun,json.loads((A/'destiny2mod/class_weapons'/f'{gun}.json').read_text())['vertices'],3,material(tex),tr)
    cam=bpy.data.cameras.new('Camera');ob=bpy.data.objects.new('Camera',cam);bpy.context.collection.objects.link(ob);bounds=json.loads((A/'destiny2mod/selection_poses'/f'{kind}.json').read_text())['bounds'];lo,hi=bounds;target=Vector(((lo[0]+hi[0])*.5,0,-(lo[1]+hi[1])*.5));ob.location=target+Vector((0,-8,0));ob.rotation_euler=(target-ob.location).to_track_quat('-Z','Y').to_euler();cam.type='ORTHO';cam.ortho_scale=max(hi[1]-lo[1]+.25,(hi[0]-lo[0]) *800/650+.25);bpy.context.scene.camera=ob
    for i,loc in enumerate([(2,-4,3),(-3,-2,1)]):
        li=bpy.data.lights.new('Key'+str(i),'AREA');li.energy=350;li.size=4;o=bpy.data.objects.new(li.name,li);bpy.context.collection.objects.link(o);o.location=loc;o.rotation_euler=(Vector((0,0,-.5))-o.location).to_track_quat('-Z','Y').to_euler()
    scene=bpy.context.scene;scene.render.engine='CYCLES';scene.cycles.samples=8;scene.render.resolution_x=650;scene.render.resolution_y=800;scene.render.resolution_percentage=100;scene.world=bpy.data.worlds.new('World');scene.world.color=(.2,.2,.2);scene.render.filepath=str(out/f'{kind}.png');bpy.ops.render.render(write_still=True)
print('PASS: menu arm lengths and three offline pose renders')
