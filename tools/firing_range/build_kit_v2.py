"""Reference-led cube kit. Surface skins are resolved against coplanar neighbours.
No v1 asset is imported. No source triangle is exported into the Minecraft assets.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
from PIL import Image,ImageDraw
import json,hashlib,uuid,base64,math,copy

ROOT=_project_path(Path(__file__)).resolve().parents[2]
OUT=_project_path(ROOT/'art/firing_range/block_kit_v2')
A=OUT/'assets/destiny2mod';T=A/'textures/block/range_v2';T.mkdir(parents=True,exist_ok=True)
MODELS={};META={};PLACEMENTS=[];TEXTURES={};WRITTEN=set()
COLORS={'plate':(105,105,100),'wall':(154,151,141),'steel':(94,92,87),'rail':(172,157,109),'dark':(37,41,40),'console':(69,77,69),'red':(122,55,42),'light':(207,222,200),'case':(95,99,86),'screen':(19,25,25),'board_shell':(176,185,188),'board_face':(162,173,177),'board_mount':(172,182,185),'board_panel':(163,174,178)}
FACES={'north':(2,-1,0,1),'south':(2,1,0,1),'east':(0,1,2,1),'west':(0,-1,2,1),'up':(1,1,0,2),'down':(1,-1,0,2)}
def dump(p,d):p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(d,ensure_ascii=False,indent=2),encoding='utf-8')
def cube(a,b,mat='steel',rot=None):
    d={'from':a,'to':b,'mat':mat}
    if rot:d['rotation']=rot
    return d
def add(n,boxes,source='',note=''):
    MODELS[n]=boxes;META[n]={'source':source,'note':note,'cubes':len(boxes),'rotated_cubes':[{'element':i,**b['rotation']} for i,b in enumerate(boxes) if 'rotation' in b]}
def transform(boxes,axis):
    out=copy.deepcopy(boxes)
    # X-long beam -> Y/Z-long by coordinate permutation, preserving I section.
    perm={'x':(0,1,2),'y':(2,0,1),'z':(2,1,0)}[axis]
    for b in out:
        for key in ['from','to']:b[key]=[b[key][i] for i in perm]
    return out

def octagon(center,radius,height,mat='steel',axis='y'):
    """Four inscribed rotated cuboids have an exact regular-octagon union.

    Only their two outside end faces and lids render. Internal long sides are
    omitted. Lids are solid: stagger by 0.002 model units per layer to avoid
    coincident planes, below 1/30 of a texture pixel for the complete stack.
    """
    x,y,z=center;r=radius;a=r*(math.sqrt(2)-1);out=[]
    for i,(angle,across_x) in enumerate([(0,True),(0,False),(45,True),(45,False)]):
        eps=(i+1)*.002
        lo=[x-r,y-eps,z-a] if across_x else [x-a,y-eps,z-r]
        hi=[x+r,y+height+eps,z+a] if across_x else [x+a,y+height+eps,z+r]
        b=cube(lo,hi,mat,{'origin':[x,y,z],'axis':'y','angle':angle,'rescale':False} if angle else None)
        b['visible_faces']=(['east','west'] if across_x else ['north','south'])+['up','down']
        b['flat_caps']=['up','down'];b['octagon_radius']=radius;b['octagon_layer']=i
        out.append(b)
    if axis=='z':
        mapping={'north':'down','south':'up','up':'south','down':'north','east':'east','west':'west'}
        for b in out:
            for key in ['from','to']:
                X,Y,Z=b[key];b[key]=[X,y+(Z-z),z+(Y-y)]
            b['visible_faces']=[mapping[f] for f in b['visible_faces']]
            b['flat_caps']=['north','south']
            if 'rotation' in b:b['rotation'].update(origin=[x,y,z],axis='z',angle=-b['rotation']['angle'])
    if axis=='x':
        mapping={'north':'down','south':'up','up':'east','down':'west','east':'south','west':'north'}
        for b in out:
            for key in ['from','to']:
                X,Y,Z=b[key];b[key]=[x+(Y-y),y+(Z-z),z+(X-x)]
            b['visible_faces']=[mapping[f] for f in b['visible_faces']]
            b['flat_caps']=['east','west']
            if 'rotation' in b:b['rotation'].update(origin=[x,y,z],axis='x')
    return out

# Architectural solids; cut surfaces receive shape-aware trim during export.
add('plate',[cube([0,0,0],[16,16,16],'plate')],'80B02B96')
add('wall',[cube([0,0,0],[16,16,16],'wall')],'80B02DF1')
add('slab',[cube([0,0,0],[16,8,16],'plate')],'80B02B96')
add('slab_top',[cube([0,8,0],[16,16,16],'plate')],'80B02B96')
lower=cube([0,0,0],[16,8,16],'plate');upper=cube([0,8,8],[16,16,16],'plate')
add('stairs',[lower,upper],'80B02B96')
add('stairs_inner',[lower,upper,cube([8,8,0],[16,16,8],'plate')],'80B02B96')
add('stairs_outer',[lower,cube([8,8,8],[16,16,16],'plate')],'80B02B96')
beam=[cube([0,0,4],[16,2,12]),cube([0,2,7],[16,14,9]),cube([0,14,4],[16,16,12])]
for axis in 'xyz':add('ibeam_'+axis,transform(beam,axis),'80B028C9','Continuous flange/web section; no base cap')
truss=[cube([0,0,7],[16,2,9]),cube([0,14,7],[16,16,9])]
for angle,z in [(45,7.125),(-45,8.125)]:
    # Land the brace centre-lines on y=1/15 inside the chords. Merely rotating
    # the old short vertical bars left floating ends. Two depth lanes meet at
    # their inside face without coincident exterior faces at the crossing.
    truss.append(cube([7.5,8-7*math.sqrt(2),z],[8.5,8+7*math.sqrt(2),z+.75],rot={'origin':[8,8,8],'axis':'z','angle':angle,'rescale':False}))
add('truss',truss,'80B02B69')
# One-square-pixel tube section at 32px/block: 1/16 block = two texture pixels.
rail=[cube([7,0,6],[10,1,10],'steel'),cube([8,1,7.5],[9,6,8.5],'rail'),cube([8,7,7.5],[9,15,8.5],'rail'),cube([0,15,7.5],[16,16,8.5],'rail'),cube([0,6,7.5],[16,7,8.5],'rail')]
add('rail_middle',rail,'80B03168')
add('rail_end',rail+[cube([0,7,7.5],[1,15,8.5],'rail')],'80B02E69','Squared-off U return replaces curved tube')
right=copy.deepcopy(MODELS['rail_end'])
for b in right:b['from'][0],b['to'][0]=16-b['to'][0],16-b['from'][0]
add('rail_end_right',right,'80B02E69','Mirrored closed return')
corner=[cube([7,0,6],[10,1,10],'steel'),cube([8,1,7.5],[9,6,8.5],'rail'),cube([8,7,7.5],[9,15,8.5],'rail')]
for y in [6,15]:corner += [cube([0,y,7.5],[9,y+1,8.5],'rail'),cube([8,y,0],[9,y+1,7.5],'rail')]
add('rail_corner',corner,'80B03168')
add('rail_t',corner+[cube([9,y,7.5],[16,y+1,8.5],'rail') for y in [6,15]],'80B03168')
# The source has inclined twin rails with vertical posts (80B02E72).
# Adapt the incline to MC stairs: one block rise per block run. Exact diagonal
# length, not rescale, keeps the tube section and 32 px/block face density.
slope=[cube([3,8,6],[6,9,10]),cube([4.125,9,7.625],[4.875,20.25,8.375],'rail')]
for y in [6.5,15.5]:
    slope.append(cube([8-8*math.sqrt(2),y+7.5,7.5],[8+8*math.sqrt(2),y+8.5,8.5],'rail',
        {'origin':[8,y+8,8],'axis':'z','angle':45,'rescale':False}))
    slope += octagon([0,y,7.375],.875,1.25,'rail','z')
    slope += octagon([16,y+16,7.375],.875,1.25,'rail','z')
add('rail_slope',slope,'80B02E72','45-degree MC stair adaptation; recessed upright intersects rails; octagonal elbow joints')
gate=[cube([0,6,7.5],[16,7,8.5],'rail'),cube([0,15,7.5],[16,16,8.5],'rail'),cube([0,7,7.5],[1,15,8.5],'rail'),cube([15,7,7.5],[16,15,8.5],'rail')]
add('gate_closed',gate,'80B02E69','MOD gate uses native U-frame vocabulary')
add('gate_open',transform(gate,'z'),'80B02E69')
track=[cube([0,8,4],[16,10,12]),cube([0,10,7],[16,14,9]),cube([0,14,4],[16,16,12])]
add('track',track,'80B0370D','I-section tracks; native large curve becomes modular square turn')
turn=[]
for bottom,top,lo,hi in [(8,10,4,12),(10,14,7,9),(14,16,4,12)]:
    turn += [cube([0,bottom,lo],[hi,top,hi]),cube([lo,bottom,0],[hi,top,lo])]
add('track_corner',turn,'80B0370D')
add('conduit',[cube([0,6,6],[16,9,9])],'80B03618','Main wiring simplified to square conduit')
add('grate',[cube([0,0,0],[16,1,16],'dark')],'80B02DF1','Perforations are texture marks, not geometry')
add('hazard',[cube([0,0,0],[16,1,16],'rail')],'80B02DF1')
add('lamp',[cube([0,.5,7],[16,1,9]),cube([0,0,7.5],[7,.5,8.5],'light'),cube([9,0,7.5],[16,.5,8.5],'light'),cube([7,0,6],[9,2,10])],'80B02946','Thin paired-strip geometry confirmed; emissive material is a MOD adaptation')

# Native thin tilted plate, narrow ribbed pedestal, mechanical pull lever.
tilt={'origin':[8,18,8],'axis':'x','angle':15,'rescale':False}
terminal=[cube([4,0,5],[12,1,12]),cube([7,1,8],[9,18,10]),cube([6,1,10],[7,17,11]),cube([9,1,10],[10,17,11]),cube([2,16,7],[14,24,8.5],'console',tilt)]
# Measured in the source panel's untilted (width, outward depth, height) frame.
# Part 4 splits into: 72-triangle hanging bail, 42-triangle fixed mounting
# plate/ears, and a 24-triangle hexagonal axle. The grip is BELOW the axle.
LEVER_DEPTH=0.4724975777201532
def lever_point(w,d,h):return [8+16*w,1+16*h,7-16*(d-LEVER_DEPTH)]
lever_hinge=lever_point(-.0679699,.50071654,1.26989175)
def panel_point(q):
    a=math.radians(15);dy=q[1]-18;dz=q[2]-8
    return [q[0],18+dy*math.cos(a)-dz*math.sin(a),8+dy*math.sin(a)+dz*math.cos(a)]
lever_world_hinge=panel_point(lever_hinge)
def lever_part(b,name,group):
    b=copy.deepcopy(b);r=b.get('rotation',{})
    origin=r.get('origin',lever_hinge if group=='bail' else tilt['origin'])
    assert not r or r['axis']=='x'
    world=panel_point(origin);delta=[a-b for a,b in zip(world,origin)]
    for key in ['from','to']:b[key]=[v+d for v,d in zip(b[key],delta)]
    b['rotation']={'origin':world,'axis':'x','angle':15+r.get('angle',0),'rescale':False}
    b['part_name']=name;b['lever_group']=group;terminal.append(b)
def lever_box(w0,w1,d0,d1,h0,h1,name,group):
    lever_part(cube(lever_point(w0,d1,h0),lever_point(w1,d0,h1)),name,group)
# Backplate stops at the underside of the top flange: no duplicated top face.
lever_box(-.13647,.00055,.4724975777201532,.50167,1.23441,1.31720,'lever_mount_backplate','mount')
lever_box(-.15994,.02400,.4724975777201532,.52306,1.31720,1.33608,'lever_mount_top_flange','mount')
lever_box(-.13647,-.11761,.50167,.52306,1.25710,1.31720,'lever_mount_ear_left','mount')
lever_box(-.01833,.00055,.50167,.52306,1.25710,1.31720,'lever_mount_ear_right','mount')
# Thin arms hang from the upper transverse axle; the centre stays open below it.
lever_box(-.15752,-.14227,.48016,.52128,1.14673,1.30162,'lever_bail_arm_left','bail')
lever_box(.00633,.02158,.48016,.52128,1.14673,1.30162,'lever_bail_arm_right','bail')
grip_start=lever_point(-.15752,.50072,1.14673)
for i,b in enumerate(octagon(grip_start,.02056*16*math.cos(math.radians(22.5)),(.02158+.15752)*16,axis='x')):
    # Source grip has vertices at top/bottom, not a horizontal bottom facet.
    r=b.get('rotation',{'origin':grip_start,'axis':'x','angle':0,'rescale':False})
    b['rotation']={**r,'angle':r['angle']+22.5}
    lever_part(b,f'lever_bail_lower_grip_{i}','bail')
# The source axle has a hexagonal cross-section, reproduced with three rotated
# rectangles, not a square crossbar. This uses the NeoForge root transform path.
axle_start=lever_point(-.16608198,.50071654,1.26989175)
x,y,z=axle_start;r=.01393185*16;length=(.030142173+.16608198)*16
for i,angle in enumerate([0,60,-60]):
    eps=(i+1)*.002
    b=cube([x-eps,y-r*math.sqrt(3)/2,z-r/2],[x+length+eps,y+r*math.sqrt(3)/2,z+r/2],rot={'origin':[x,y,z],'axis':'x','angle':angle,'rescale':False})
    b['visible_faces']=['up','down','east','west'];b['flat_caps']=['east','west']
    lever_part(b,f'lever_upper_axle_{i}','axle')
add('terminal',terminal,'80B03618 part 4','Source-measured upper mounting plate and hex axle, hanging U-bail with LOWER octagonal grip. Small ear/arm chamfers omitted. Static source pose; original animation unverified.')
META['terminal'].update(lever_hinge=lever_world_hinge,lever_source_components={'bail_triangles':72,'mount_triangles':42,'axle_triangles':24},lever_role_order=['upper fixed plate','upper transverse hex axle','hanging bail','lower octagonal grip'])
# ONE model/anchor. Width 2 blocks; tiny rounded source corners become stepped cuts.
# Source 80CC7993: body width 4.48274m, height 2.33890m; two rear
# straps at source Y +/- .5m, NOT side-mounted latches. Uniform scale to 2 blocks.
BOARD_SCALE=32/4.48274
BOARD_HEIGHT=2.33890*BOARD_SCALE
def clipped_board(x0,y0,x1,y1,z0,z1,cut,mat):
    """Solid clipped rectangle: two strips and four inscribed 45-degree cubes.
    Internal side faces are omitted; corner caps are recessed < .01 model units; uniform materials only.
    """
    boxes=[cube([x0+cut,y0,z0],[x1-cut,y1,z1],mat),cube([x0,y0+cut,z0+.002],[x1,y1-cut,z1-.002],mat)]
    boxes[0]['visible_faces']=['north','south','up','down']
    boxes[1]['visible_faces']=['north','south','east','west']
    for i,(x,y,side) in enumerate([(x0+cut,y0+cut,'west'),(x1-cut,y0+cut,'down'),(x1-cut,y1-cut,'east'),(x0+cut,y1-cut,'up')]):
        half=cut/math.sqrt(2);eps=-(i+2)*.002
        b=cube([x-half,y-half,z0-eps],[x+half,y+half,z1+eps],mat,{'origin':[x,y,(z0+z1)/2],'axis':'z','angle':45,'rescale':False})
        b['visible_faces']=['north','south',side];boxes.append(b)
    for b in boxes:b['no_outline']=True
    return boxes
board=clipped_board(-8,0,24,BOARD_HEIGHT,7,9.1,1.35,'board_shell')
board+=clipped_board(-7.05,.72,23.05,BOARD_HEIGHT-.72,6.84,7.02,1.0,'board_face')
for cx in [8-.49394*BOARD_SCALE,8+.50350*BOARD_SCALE]:
    board.append(cube([cx-1.137,-.84,9.06],[cx+1.137,BOARD_HEIGHT+.84,9.18],'board_mount'))
    for y0,y1 in [(-.84,.5),(BOARD_HEIGHT-.5,BOARD_HEIGHT+.84)]:
        board.append(cube([cx-1.137,y0,6.95],[cx+1.137,y1,9.18],'board_mount'))
for x0,y0,x1,y1 in [(-5.33,3.14,14.74,7.92),(-5.33,8.76,14.74,15.76),(16.1,3.71,21.1,5.0),(16.1,9.47,21.1,10.75)]:
    board.append(cube([x0,y0,6.78],[x1,y1,6.85],'board_panel'))
for b in board:b['no_outline']=True
add('damage_board',board,'80CC7993','Single 2-block-wide clipped housing; two rear straps and four centred tabs; no painted outline. Original source-part colours, live text later.')
spawn=octagon([8,0,8],11,2)+octagon([8,2,8],7,.5,'dark')
spawn += [cube([7,2.5,7],[9,27.5,9]),cube([14,2,8],[18,17,12],'console'),cube([13,15,8.25],[16,29,10.75],rot={'origin':[14,18,9],'axis':'z','angle':22.5,'rescale':False})]
spawn += octagon([8,27,8],8,2)+octagon([8,29,8],5,.5,'console')
add('spawn_projector',spawn,'80CC79B5 / 812AE222','MOD function adaptation; native device function unverified')
banner=[cube([5,0,5],[11,1,11]),cube([7.5,1,7.5],[8.5,32,8.5]),cube([8.5,16,8],[15,30,9],'red'),cube([7,30,7],[16,31,10]),cube([7,25,7],[8,30,8]),cube([15,25,7],[16,30,8])]
add('return_beacon',banner,'80CB7A57','MOD return marker borrows native banner silhouette; not a verified original exit device')
add('rally_banner',[dict(b,mat='console') if b['mat']=='red' else b for b in banner],'80CB7A57','Source shape only; gameplay binding unverified')
add('crate',[cube([0,0,1],[16,10,15],'case'),cube([0,10,1],[16,12,15],'case'),cube([1,1,0],[15,9,1],'case')],'80B031A7','Latch/handle details stay in the texture')
add('framed_case',[cube([1,1,1],[15,12,15],'case'),cube([0,0,0],[2,14,16]),cube([14,0,0],[16,14,16]),cube([2,0,0],[14,2,16]),cube([2,12,0],[14,14,16])],'80B033C5')

from bind_source_colors import bind
from surface_textures import face_image
SOURCE_COLOR_BINDINGS=bind(MODELS,META,COLORS,OUT)

def translated(boxes,pos):
    out=copy.deepcopy(boxes)
    for b in out:
        for key in ['from','to']:b[key]=[v+16*p for v,p in zip(b[key],pos)]
        if 'rotation' in b:
            # Several attached parts intentionally share one authored pivot.
            # Break that alias before translating each element exactly once.
            b['rotation']=copy.deepcopy(b['rotation'])
            b['rotation']['origin']=[v+16*p for v,p in zip(b['rotation']['origin'],pos)]
    return out

def surface_at(p,normal,sign,mat,context):
    """Same-material exposed coplanar face; does not join across heights or gaps."""
    plane=p[normal];hit=False
    for c in context:
        if c['mat']!=mat or 'rotation' in c:continue
        if all(c['from'][k]-.001<=p[k]<=c['to'][k]+.001 for k in range(3) if k!=normal):
            boundary=c['to'][normal] if sign>0 else c['from'][normal]
            if abs(boundary-plane)<.001:hit=True
            if c['from'][normal]+.001<plane+sign*.01<c['to'][normal]-.001:return False
    return hit

def skin(b,face,context,special=''):
    normal,sign,u,v=FACES[face];lo=b['from'];hi=b['to'];w=hi[u]-lo[u];h=hi[v]-lo[v]
    size=32 if max(w,h)<=16 else 64
    paint=b.get('face_mats',{}).get(face,b['mat'])
    im=Image.new('RGB',(size,size),COLORS[paint]);px=im.load();base=COLORS[paint]
    # Diagonals have irrational local length. Paint the last partial texel but
    # retain the exact UV extent; rounding UVs would stretch the pixel density.
    width=max(1,math.ceil(w*2-1e-8));height=max(1,math.ceil(h*2-1e-8))
    for y in range(height):
        for x in range(width):
            p=[0.,0.,0.];p[normal]=hi[normal] if sign>0 else lo[normal]
            p[u]=hi[u]-(x+.5)/2 if face in ['north','east'] else lo[u]+(x+.5)/2
            p[v]=lo[v]+(y+.5)/2 if face=='up' else hi[v]-(y+.5)/2
            edge=False
            if not b.get('no_outline',False) and b['mat'] not in ['rail','light']:
                for du,dv in [(-.5,0),(.5,0),(0,-.5),(0,.5),(-.5,-.5),(-.5,.5),(.5,-.5),(.5,.5)]:
                    q=p.copy();q[u]+=du;q[v]+=dv
                    if not surface_at(q,normal,sign,b['mat'],context):edge=True;break
            # Periodic subtle grain; the boundary pixels themselves stay constant.
            grain=0 if paint.startswith('src_') else 2 if (int(p[u]*2)%16==7 and int(p[v]*2)%16 in [5,6,7]) else 0
            color=tuple(min(255,c+grain) for c in base)
            if edge:color=tuple(min(255,int(c*.7)+52) for c in base)
            if b['mat'].startswith('board_'):color=base
            px[x,y]=color
    d=ImageDraw.Draw(im)
    if special=='grate' and face=='up' and not paint.startswith('src_'):
        for yy in range(4,29,4):d.line((3,yy,28,yy),fill=(72,77,70))
    if special=='hazard' and face=='up' and not paint.startswith('src_'):
        for xx in range(-32,64,16):d.polygon([(xx,0),(xx+5,0),(xx+37,31),(xx+32,31)],fill=(55,55,49))
    if special in ['crate','framed_case'] and not paint.startswith('src_') and face in ['north','south'] and width>=24 and height>=12:
        for xx in [5,width-9]:d.rectangle((xx,3,xx+3,6),outline=(181,182,167));d.line((xx,4,xx+3,4),fill=(39,42,38))
    if b['mat']=='console' and face=='north' and width>=20 and height>=12:
        d.line((2,height-3,width-3,height-3),fill=(122,124,103))
    if b['mat']=='screen':
        # Frame follows silhouette; deliberately no tiled numbers or 1-block bezel.
        for y in range(height):
            for x in range(width):
                if px[x,y]!=base and px[x,y]!=(base[0]+2,base[1]+2,base[2]+2):px[x,y]=(104,109,103)
    if face in b.get('flat_caps',[]):
        # Solid coplanar-looking lids use one material colour across rotations.
        im=Image.new('RGB',(size,size),base)
    if paint.startswith('src_'):
        im=face_image(b,face,paint,size,width,height)
    if b.get('source_motif')=='banner_cloth' and face in ['north','south']:
        motif=Image.open(OUT/'palette_assets/banner_cloth.png').convert('RGB').resize((width,height),Image.Resampling.NEAREST)
        im.paste(motif,(0,0))
    if b.get('source_motif')=='terminal_panel' and face in ['north','south']:
        motif=Image.open(OUT/f'palette_assets/terminal_{face}.png').convert('RGB').crop((0,0,24,16))
        im.paste(motif.resize((width,height),Image.Resampling.NEAREST),(0,0))
    key=paint+'_'+hashlib.sha256(im.tobytes()+str(im.size).encode()).hexdigest()[:12]
    if key not in TEXTURES:im.save(T/(key+'.png'));TEXTURES[key]=im.size
    return key,[0,0,w*2/size*16,h*2/size*16]

def export(name,boxes,context=None,pos=(0,0,0),special=''):
    WRITTEN.add(name)
    world=translated(boxes,pos);context=context if context is not None else world
    elements=[];used=set()
    for original,b in zip(boxes,world):
        e={k:copy.deepcopy(original[k]) for k in ['from','to','rotation'] if k in original};e['faces']={}
        ctx=[{k:v for k,v in b.items() if k!='rotation'}] if 'rotation' in b else context
        for f in original.get('visible_faces',FACES):
            tex,uv=skin(b,f,ctx,special);used.add(tex);e['faces'][f]={'texture':'#'+tex,'uv':uv}
        elements.append(e)
    md={'textures':{t:'destiny2mod:block/range_v2/'+t for t in sorted(used)},'elements':elements,'ambientocclusion':True}
    md['textures']['particle']=md['textures'][sorted(used)[0]]
    md['render_type']='minecraft:cutout'
    composite=any(e.get('rotation',{}).get('angle',0) not in [-45,-22.5,0,22.5,45] or any(a < -16 or b > 32 for a,b in zip(e['from'],e['to'])) for e in elements)
    if composite:
        children={}
        for i,e in enumerate(elements):
            part=copy.deepcopy(e);r=part.pop('rotation',None);origin=r['origin'] if r else [8,8,8]
            for key in ['from','to']:part[key]=[v-o for v,o in zip(part[key],origin)]
            tr={'origin':[0,0,0],'translation':[v/16 for v in origin]}
            if r:tr['rotation']={r['axis']:r['angle']}
            children[f'cube_{i}']={'textures':md['textures'],'elements':[part],'transform':tr,'render_type':'minecraft:cutout','ambientocclusion':True}
        md.pop('elements');md.update(loader='neoforge:composite',children=children)
    dump(A/f'models/block/range_v2/{name}.json',md)
    bb=[];texnames=sorted(used)
    for i,e in enumerate(elements):
        faces={f:{'texture':None,'uv':[0,0,0,0]} for f in FACES}
        faces.update({f:{'texture':texnames.index(v['texture'][1:]),'uv':[a*TEXTURES[v['texture'][1:]][0]/16 for a in v['uv']]} for f,v in e['faces'].items()})
        rot=e.get('rotation',{});angles=[0,0,0]
        if rot:angles['xyz'.index(rot['axis'])]=rot['angle']
        bb.append({'name':boxes[i].get('part_name',f'{name}_{i}'),'uuid':str(uuid.uuid5(uuid.NAMESPACE_URL,'v2'+name+str(i))),'type':'cube','from':e['from'],'to':e['to'],'origin':rot.get('origin',[8,8,8]),'rotation':angles,'rescale':rot.get('rescale',False),'faces':faces,'box_uv':False})
    textures=[{'name':t+'.png','id':str(i),'uuid':str(uuid.uuid5(uuid.NAMESPACE_URL,t)),'width':TEXTURES[t][0],'height':TEXTURES[t][1],'uv_width':TEXTURES[t][0],'uv_height':TEXTURES[t][1],'source':'data:image/png;base64,'+base64.b64encode((T/(t+'.png')).read_bytes()).decode()} for i,t in enumerate(texnames)]
    outliner=[e['uuid'] for e in bb]
    if name=='terminal':
        moving=[e['uuid'] for b,e in zip(boxes,bb) if b.get('lever_group')=='bail']
        outliner=[u for u in outliner if u not in moving]+[{'name':'hanging_bail','uuid':str(uuid.uuid5(uuid.NAMESPACE_URL,'range-terminal-bail')),'origin':lever_world_hinge,'rotation':[0,0,0],'children':moving}]
    dump(OUT/f'blockbench/{name}.bbmodel',{'meta':{'format_version':'4.10','model_format':'free' if composite else 'java_block','box_uv':False},'name':name,'resolution':{'width':32,'height':32},'elements':bb,'outliner':outliner,'textures':textures})
    return name

def make_scene():
    # Adjacent solids share context; no manually chosen interior texture in this scene.
    layout=[]
    for x in range(8):
        for z in range(4):layout.append(('plate',(x,-1,z)))
    for x in range(5):
        for y in range(3):
            if x!=0 and not(x==2 and y==2):layout.append(('wall',(x,y,4)))
    for x in range(2):
        layout += [('stairs',(x,0,1)),('slab',(x,0,0)),('plate',(x,0,2)),('plate',(x,0,3))]
    layout += [('ibeam_y',(0,i,4)) for i in range(3)]
    layout += [('truss',(i,3,4)) for i in range(1,7)]
    context=sum((translated(MODELS[n],p) for n,p in layout),[])
    for i,(n,p) in enumerate(layout):
        baked=f'connected/{n}_{i}';export(baked,MODELS[n],context,p);PLACEMENTS.append({'model':baked,'position':p,'base':n})
    run=[(9+i,0,1) for i in range(3)];runctx=sum((translated(MODELS['ibeam_x'],p) for p in run),[])
    for i,p in enumerate(run):export(f'connected/ibeam_run_{i}',MODELS['ibeam_x'],runctx,p)
    props=[('terminal',(3,0,1)),('rail_end',(0,1,3)),('rail_middle',(1,1,3)),('rail_corner',(2,0,3)),('damage_board',(5,1,3)),('spawn_projector',(6,0,0)),('return_beacon',(7,0,3)),('crate',(3,0,3)),('framed_case',(4,0,3))]
    # Showcase objects may share panel backdrop space, but are NOT a world generator.
    for n,p in props:PLACEMENTS.append({'model':n,'position':p,'base':n})
    dump(OUT/'sample_scene.json',PLACEMENTS)

def normalized_mask(mask):
    # N,E,S,W bits 0..3; NE,SE,SW,NW 4..7 require both adjoining sides.
    for k,(a,b) in enumerate([(0,1),(1,2),(2,3),(3,0)]):
        if not(mask>>a&1 and mask>>b&1):mask &= ~(1<<(k+4))
    return mask

if __name__=='__main__':
    dump(OUT/'source_color_bindings.json',SOURCE_COLOR_BINDINGS)
    for name,boxes in MODELS.items():export(name,boxes,special=name)
    make_scene()
    # This private generated directory may contain derivatives from a preceding run.
    # Restrict cleanup to verified descendants and known generated file extensions.
    for folder,ext in [(A/'models/block/range_v2','.json'),(OUT/'blockbench','.bbmodel')]:
        for path in folder.rglob('*'+ext):
            key=path.relative_to(folder).with_suffix('').as_posix()
            if key not in WRITTEN and path.resolve().is_relative_to(OUT.resolve()):path.unlink()
    for path in T.glob('*.png'):
        if path.stem not in TEXTURES and path.resolve().is_relative_to(OUT.resolve()):path.unlink()
    masks=sorted({normalized_mask(i) for i in range(256)})
    dump(OUT/'connection_rules.json',{'pixel_density':32,'normalized_8_neighbour_masks':masks,'coplanar_only':True,'same_material_only':True,'rotated_faces':'local UV only; automatic connection across rotated planes is not implemented','cut_face_uv':'physical extent, not cropped full-block border','implementation':'build_kit_v2.surface_at + skin; offline reference resolver; no Minecraft client update hook yet'})
    dump(OUT/'manifest.json',{'status':'v2 review assets; not installed','base_pixel_density':32,'model_templates':META,'texture_files':len(TEXTURES),'texture_sizes':{str(s):sum(v==s for v in TEXTURES.values()) for s in set(TEXTURES.values())},'source_build':'24238629; local, online latest unverified','source_meshes_in_mc_assets':False,'screens':'single decorative model; dynamic text not baked','mod_adaptations':['spawn_projector','return_beacon','lamp emission'],'unresolved':['source gameplay roles of projector/banner','complete game-side material appearance']})
    manifest=json.loads((OUT/'manifest.json').read_text(encoding='utf-8'))
    manifest.update(revision='floor-texture-refinement-32px',polygon_method='4 solid cuboids per octagon; 2 rotated 45 degrees; hidden interior sides; 0.002 model-unit lid stagger; no alpha-cut caps',loader_requirements=['NeoForge composite and child root transforms for terminal +15 degrees and rail elbow bounds'])
    manifest.update(surface_textures='surface_texture_manifest.json',texture_projection='Shared surface coordinates; source 32px tiles; rotated points projected before texel lookup',colour_bindings='source_color_bindings.json',colour_audit='source_color_audit.json',colour_scope='All 32 templates. Source opaque PS base-colour palettes, static normal-incidence sampling where needed. Original scene lighting and dynamic effects not reproduced.',automatic_texture_outlines=False)
    dump(OUT/'manifest.json',manifest)
    print('v2',len(MODELS),'templates;',len(TEXTURES),'textures;',len(masks),'normalized neighbour masks')
