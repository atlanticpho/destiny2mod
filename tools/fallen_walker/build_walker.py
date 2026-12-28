"""Create the editable cube Walker, atlas, Bedrock assets and state contract.

Coordinates are measured from the supplied DARE skeleton: source +X forward,
Z up -> Blockbench -Z forward, Y up. No player animation files are touched.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json, math, uuid, base64, io, argparse, hashlib
import numpy as np
from PIL import Image, ImageDraw

ROOT=_project_path(Path(__file__)).resolve().parents[2]
OUT=_project_path(ROOT/'art/enemies/fallen_walker')
OUT.mkdir(parents=True,exist_ok=True)
MANIFEST=OUT/'authoring_manifest.json'
if MANIFEST.exists():
    for name,expected in json.loads(MANIFEST.read_text())['generated_files'].items():
        path=OUT/name
        if path.exists() and hashlib.sha256(path.read_bytes()).hexdigest()!=expected:
            raise SystemExit('Artist edit detected; generator refuses to overwrite: '+str(path))
S=8.0
def uid(s): return str(uuid.uuid5(uuid.NAMESPACE_URL,'d2-walker-v1/'+s))
def bb(p): return np.array([p[1]*S,p[2]*S,-p[0]*S],float)
def rnd(v): return [round(float(x),6) for x in v]
def unit(v): return v/max(np.linalg.norm(v),1e-10)
def rotation(a,b):
    a,b=unit(a),unit(b);v=np.cross(a,b);c=float(np.dot(a,b))
    if c>.99999999:return np.eye(3)
    if c<-.99999999:
        n=unit(np.cross(a,[0,1,0] if abs(a[1])<.9 else [1,0,0]));return 2*np.outer(n,n)-np.eye(3)
    k=np.array([[0,-v[2],v[1]],[v[2],0,-v[0]],[-v[1],v[0],0]])
    return np.eye(3)+k+k@k/(1+c)
def euler(m):
    y=math.asin(float(np.clip(-m[2,0],-1,1)))
    if abs(math.cos(y))>1e-7:x,z=math.atan2(m[2,1],m[2,2]),math.atan2(m[1,0],m[0,0])
    else:x,z=math.atan2(-m[1,2],m[1,1]),0
    return np.degrees([x,y,z])

# Shared material swatches have physical scratches/vents, not baked lighting.
# The atlas has two-pixel gutters and independent visible/emission/roughness data.
PALETTE={
 'paint':(121,129,134),'paint_light':(163,167,161),'paint_dark':(66,76,82),
 'ivory':(196,184,154),'steel':(81,89,91),'dark':(35,41,44),'rubber':(21,25,27),
 'brass':(158,121,76),'rust':(112,65,41),'vent':(47,54,55),'cable':(83,108,63),
 'red':(146,39,24),'warning':(186,153,69),'eye':(152,211,237),
 'leg_glow':(66,143,202),'core_glow':(255,141,35),'core_dark':(118,53,23),
 'muzzle':(246,192,104),'white':(195,199,191)}
KEYS=list(PALETTE);N=256
atlas=Image.new('RGBA',(2048,2048),(30,34,37,255));em=Image.new('RGBA',(2048,2048),(0,0,0,0));rough=Image.new('RGB',(2048,2048),(200,200,200))
UV={}
for i,key in enumerate(KEYS):
    x,y=(i%8)*N,(i//8)*N; rng=np.random.default_rng(1700+i)
    noise=rng.normal(0,2.0,(N,N,1)); c=np.array(PALETTE[key]); a=np.clip(c+noise,0,255).astype(np.uint8)
    tile=Image.fromarray(a,'RGB');d=ImageDraw.Draw(tile)
    if 'glow' not in key and key not in ('eye','muzzle','rubber','cable'):
        for _ in range(95):
            px,py=map(int,rng.integers(3,N-3,2)); length=int(rng.integers(1,11))
            dark=tuple(int(v*.54) for v in c);d.line((px,py,px+length,py+rng.integers(-1,2)),fill=dark,width=1)
        d.rectangle((3,3,N-4,N-4),outline=tuple(int(v*.72) for v in c),width=2)
        d.line((5,5,N-6,5),fill=tuple(min(255,int(v*1.14)) for v in c),width=1)
    if key=='vent':
        for yy in range(12,246,16):d.rectangle((8,yy,247,yy+6),fill=(13,19,21));d.line((9,yy+7,245,yy+7),fill=(95,96,84))
    if key=='warning':
        for xx in range(-240,256,52):d.polygon([(xx,0),(xx+23,0),(xx+279,256),(xx+256,256)],fill=(35,38,35))
    if key=='core_glow':
        for xx in range(8,256,24):d.rectangle((xx,0,xx+4,255),fill=(150,51,14))
    atlas.paste(tile,(x,y));UV[key]=[x+4,y+4,x+252,y+252]
    if key in ('eye','leg_glow','core_glow','muzzle'):
        em.paste(tile,(x,y))
    val=170 if key.startswith('paint') else 108 if key in ('steel','brass') else 218
    ImageDraw.Draw(rough).rectangle((x,y,x+255,y+255),fill=(val,)*3)
atlas.save(OUT/'fallen_walker.png');em.save(OUT/'fallen_walker_emissive.png');rough.save(OUT/'fallen_walker_roughness.png')

groups=[];elements=[];children={};parent={};legs={};sockets={};element_material={}
def bone(name,p=(0,0,0),par=None):
    groups.append({'name':name,'origin':rnd(bb(p)),'rotation':[0,0,0],'uuid':uid(name),'export':True,'isOpen':False,'visibility':True,'autouv':0})
    children[name]=[];parent[name]=par
    if par:children[par].append(name)
    return name
def box(name,center,size,mat='paint',par='body',rot=(0,0,0),origin=None):
    # center and dimensions in source coordinates; rotations already BB degrees.
    p=bb(center);dim=np.array([size[1],size[2],size[0]])*S
    i=len(elements);identity=uid(name+'/'+str(i));u=UV[mat]
    e={'name':name,'type':'cube','uuid':identity,'from':rnd(p-dim/2),'to':rnd(p+dim/2),'origin':rnd(bb(origin) if origin is not None else p),'rotation':rnd(rot),'box_uv':False,'autouv':0,'color':KEYS.index(mat)%8,'export':True,'visibility':True,'faces':{f:{'uv':u[:],'texture':0} for f in ['north','east','south','west','up','down']}}
    
    if 0 in dim:
        axis=list(dim).index(0);keep=[('east','west'),('up','down'),('north','south')][axis]
        for f in e['faces']:
            if f not in keep:e['faces'][f]['texture']=None
    elements.append(e);children[par].append(identity);element_material[identity]=mat
    return e
def beam(name,a,b,width,depth=None,mat='steel',par='body'):
    a,b=np.array(a,float),np.array(b,float);d=unit(bb(b)-bb(a));length=np.linalg.norm(b-a)
    # local Y along the measured endpoints, Rz * Rx.
    rot=np.degrees([math.asin(float(np.clip(d[2],-1,1))),0,math.atan2(-d[0],d[1])])
    return box(name,(a+b)/2,[depth or width,width,length],mat,par,rot)
def panel(name,center,u,v,width,height,thickness,mat,par):
    u=unit(np.array(u,float));v=unit(np.array(v,float)-u*np.dot(u,v));n=unit(np.cross(u,v));R=np.stack([u,v,n],axis=1)
    e=box(name,center,(thickness,width,height),mat,par)
    p=bb(center);sz=np.array([width,height,thickness])*S
    e.update({'from':rnd(p-sz/2),'to':rnd(p+sz/2),'rotation':rnd(euler(R))})
    return e

def slab_hull(name,c,size,par,mat='paint',edge='paint_dark'):
    x,y,z=c;l,w,h=size
    if name in ('foot_pad','missile_casing','belly'):
        box(name+'_core',c,(l*.82,w,h*.58),mat,par)
        box(name+'_top',(x,y,z+h*.34),(l*.67,w*.83,h*.32),mat,par)
        for sign in [-1,1]:
            box(name+'_cheek',(x,y+sign*w*.43,z),(l*.78,w*.22,h*.68),mat,par,rot=(0,0,sign*23))
            box(name+'_end',(x+sign*l*.405,y,z),(l*.20,w*.80,h*.58),mat,par,rot=(sign*22,0,0))
        return
    # Opaque, overlapping rotated plates form a rounded carapace with real depth.
    # Latitude strips keep the broad shell while the longitude panels shape its ends.
    center=np.array(c,float);r=np.array(size)/2
    azimuths=16;latitudes=[-math.pi/2,-math.pi/3,-math.pi/6,0,math.pi/6,math.pi/3,math.pi/2]
    def surface(a,b):return center+r*np.array([math.cos(b)*math.cos(a),math.cos(b)*math.sin(a),math.sin(b)])
    for k in range(azimuths):
        a=(k+.5)*2*math.pi/azimuths;da=math.pi/azimuths
        for j,(b0,b1) in enumerate(zip(latitudes,latitudes[1:])):
            b=(b0+b1)/2;p=surface(a,b)
            u=bb(surface(a+da,b)-surface(a-da,b));v=bb(surface(a,b1)-surface(a,b0))
            width=np.linalg.norm(surface(a+da,b)-surface(a-da,b))*1.10
            height=np.linalg.norm(surface(a,b1)-surface(a,b0))*1.10
            material=mat if j<4 else 'paint_light'
            panel(name+'_shaped_plate',p,u,v,width,height,max(.055,min(size)*.055),material,par)
    box(name+'_upper_cap',(x,y,z+h*.415),(l*.46,w*.46,h*.13),'paint_light',par)

def ring(name,c,outer,inner,length,axis='x',mat='steel',par='body',sides=8):
    # Rectangular tangent segments produce editable octagonal cylinders.
    c=np.array(c,float);thick=outer-inner;mid=(outer+inner)/2
    for k in range(sides):
        t=2*math.pi*k/sides
        if axis=='x':
            p=c+[0,math.sin(t)*mid,math.cos(t)*mid]
            box(name,p,(length,2*mid*math.tan(math.pi/sides)*1.04,thick),mat,par,rot=(0,0,-math.degrees(t)))
        elif axis=='y':
            p=c+[math.sin(t)*mid,0,math.cos(t)*mid]
            box(name,p,(2*mid*math.tan(math.pi/sides)*1.04,length,thick),mat,par,rot=(-math.degrees(t),0,0))
        else:
            p=c+[math.cos(t)*mid,math.sin(t)*mid,0]
            box(name,p,(thick,2*mid*math.tan(math.pi/sides)*1.04,length),mat,par,rot=(0,-math.degrees(t),0))
def socket(name,p,par): sockets[name]={'bone':par,'position':rnd(bb(p))}

bone('root');bone('body',(0,0,3.564),'root')
slab_hull('belly',(-.9,0,2.95),(6.1,3.65,1.8),'body','dark','rubber')
slab_hull('dorsal_hull',(-1.15,0,4.20),(5.15,3.5,1.35),'body','paint_dark')
for s in [-1,1]:
    for x in [-2.4,-.7,1.0]:
        box('side_access',(x,s*1.76,3.73),(1.2,.18,.74),'paint','body',rot=(0,0,s*12))
        box('side_vent',(x,s*1.89,3.13),(.85,.06,.38),'vent','body')
    for x in [-2.0,-.2,1.35]:
        beam('coolant_line',(x-.6,s*1.94,3.02),(x+.56,s*1.94,3.02),.075,.075,'cable','body')
        box('coolant_clamp',(x,s*1.98,3.02),(.12,.13,.17),'brass','body')
    # Rear shoulder pods, vents and tall exhaust pipes.
    slab_hull('reactor_pod',(-2.48,s*1.7,4.7),(2.55,1.18,1.68),'body')
    ring('pod_grille',(-2.35,s*2.28,4.66),.51,.40,.1,'y','brass','body')
    box('pod_grille_insert',(-2.35,s*2.31,4.66),(.71,.07,.75),'vent','body')
    for j in range(2):
        p=(-2.7-j*.42,s*(1.58+j*.32),5.32);q=(-3.05-j*.45,s*(1.76+j*.33),6.15+j*.14)
        beam('exhaust_stem',p,q,.23,.24,'steel','body')
        ring('exhaust_tip',q,.175,.102,.25,'z','dark','body')
        socket('exhaust_%s_%s'%(s,j),q,'body')
    box('rear_armor',(-3.83,s*1.35,4.26),(1.5,.7,1.5),'paint','body',rot=(24,0,s*12))
    box('rear_stripe',(-4.0,s*1.7,4.22),(.82,.05,.18),'ivory','body')
slab_hull('rear_cap',(-4.38,0,4.20),(1.4,2.25,1.60),'body')
box('rear_grille',(-5.02,0,4.23),(.08,1.12,.62),'vent','body')

# Head is separate from the orange motor collar; shell slides forward during exposure.
bone('engine_neck',(1.5,0,3.1),'body');bone('engine_core',(1.7,0,3.05),'engine_neck')
ring('motor_housing',(1.92,0,3.16),.93,.70,1.46,'x','dark','engine_neck')
ring('motor_hot_fins',(1.99,0,3.16),.70,.42,1.38,'x','core_glow','engine_core',12)
for x in [1.44,1.68,1.92,2.16,2.40,2.60]:ring('core_rib',(x,0,3.16),.74,.665,.075,'x','steel','engine_core')
bone('head',(2.791,0,3.822),'body')
slab_hull('command_shell',(3.29,0,3.45),(3.4,3.13,2.27),'head')
box('head_top_stripe',(3.42,0,4.60),(1.75,.31,.045),'ivory','head')
for s in [-1,1]:
    box('head_accent',(4.58,s*.89,3.57),(.15,.54,.76),'paint_dark','head',rot=(12,0,0))
    box('optic_mount',(4.82,s*.64,3.31),(.24,.46,.34),'dark','head')
    box('optic_lens',(4.96,s*.64,3.34),(.035,.25,.13),'eye','head')
    beam('head_rail',(4.58,s*.86,2.82),(5.34,s*.86,2.4),.10,.12,'steel','head')
    beam('claw_piston',(2.87,s*1.018,2.082),(3.46,s*1.018,1.03),.18,.16,'brass','head')
    beam('front_claw',(3.46,s*1.018,1.03),(4.285,s*1.018,1.835),.28,.15,'steel','head')
socket('engine_weakpoint',(2.06,0,3.16),'engine_core')
bone('chin_gun',(3.30,0,2.02),'head');bone('chin_recoil',(3.3,0,2.02),'chin_gun')
ring('chin_breech',(3.8,0,1.95),.37,.20,.78,'x','brass','chin_recoil')
ring('chin_barrel',(4.37,0,1.95),.25,.16,.55,'x','steel','chin_recoil')
socket('chin_muzzle',(4.7,0,1.95),'chin_recoil')

# Independent turret / pitch / recoil. Cannon measurements include 80CC07D1.
bone('turret',(-.43,-.034,5.13),'body')
ring('turret_race',(-.60,0,4.91),1.37,1.00,.26,'z','dark','turret')
slab_hull('turret_shell',(-.37,0,5.52),(3.15,2.91,1.50),'turret')
box('hatch',(-.6,0,6.31),(1.06,1.2,.13),'paint_dark','turret')
ring('hatch_rim',(-.6,0,6.40),.55,.45,.09,'z','ivory','turret')
box('hatch_handle',(-.6,0,6.51),(.35,.09,.12),'brass','turret')
for s in [-1,1]:
    ring('turret_bolt',(.04,s*1.46,5.49),.40,.23,.10,'y','dark','turret')
    ring('turret_bolt_face',(.04,s*1.53,5.49),.23,.10,.055,'y','brass','turret')
    box('turret_seam',(-.55,s*1.20,6.0),(1.8,.1,.08),'ivory','turret')
bone('cannon_pitch',(.86,0,5.54),'turret');bone('cannon_recoil',(.86,0,5.54),'cannon_pitch')
ring('mantlet',(1.27,0,5.54),.57,.33,.91,'x','steel','cannon_pitch')
for a,b,r,mat in [(1.65,2.5,.34,'dark'),(2.5,3.72,.28,'steel'),(3.72,5.3,.175,'steel'),(5.3,6.57,.16,'steel'),(6.57,7.36,.31,'paint_dark')]:
    ring('cannon_section',((a+b)/2,0,5.54),r,r*.65,b-a,'x',mat,'cannon_recoil')
ring('bore',(7.49,0,5.54),.27,.19,.21,'x','dark','cannon_recoil')
box('barrel_inner_shadow',(7.22,0,5.54),(.03,.29,.29),'rubber','cannon_recoil')
beam('rangefinder',(2.05,-.18,6.03),(3.53,-.18,6.03),.16,.18,'steel','cannon_pitch')
box('rangefinder_lens',(3.55,-.18,6.03),(.04,.12,.12),'eye','cannon_pitch')
socket('main_muzzle',(7.61,0,5.54),'cannon_recoil');socket('aim_laser',(3.58,-.18,6.03),'cannon_pitch')
for s in [-1,1]:
    par=bone('missile_pod_'+('left' if s>0 else 'right'),(-.135,s*1.63,4.945),'turret')
    slab_hull('missile_casing',(.02,s*1.66,4.93),(1.65,.60,.76),par,'paint_dark')
    for j in [-1,1]:
        ring('missile_socket',(.87,s*1.67,4.93+j*.17),.14,.083,.08,'x','dark',par)
        socket(par+'_'+str(j),(.94,s*1.67,4.93+j*.17),par)

# Leg positions are taken directly from the DARE armature, not a generic spider rig.
CHAINS={
 'front':[(2.002,2.082,2.526),(2.583,4.249,2.355),(3.095,6.146,.542)],
 'middle':[(-.815,1.279,2.526),(-.717,3.52,2.355),(-.628,5.483,.542)],
 'rear':[(-2.364,1.036,2.526),(-3.651,2.874,2.355),(-4.774,4.486,.542)]}
for side,s in [('left',1),('right',-1)]:
  for li,(slot,chain) in enumerate(CHAINS.items()):
    tag=side+'_'+slot; hip,knee,foot=[np.array([x,s*y,z]) for x,y,z in chain]
    upper=bone('leg_'+tag+'_upper',hip,'body');lower=bone('leg_'+tag+'_lower',knee,upper);ankle=bone('leg_'+tag+'_foot',foot,lower)
    armor=bone('armor_'+tag,knee,lower);weak=bone('weakpoint_'+tag,knee,lower)
    legs[tag]={'hip':rnd(bb(hip)),'knee':rnd(bb(knee)),'foot':rnd(bb(foot)), 'upper':upper,'lower':lower,'ankle':ankle,'armor':armor,'weakpoint':weak,'tripod':(li+(0 if s>0 else 1))%2}
    ring('hip_joint',hip,.43,.23,.7,'y','brass',upper)
    beam('upper_link',hip,knee,.70,.70,'dark',upper)
    delta=knee-hip
    for j in [-1,1]:
        off=np.array([j*.26,0,.12]);beam('upper_piston',hip+off+delta*.14,knee+off-delta*.12,.15,.15,'steel',upper)
    beam('upper_cowl',hip+delta*.17+[0,0,.23],knee-delta*.19+[0,0,.23],.62,.52,'paint_dark',upper)
    ring('knee_hub',knee,.39,.22,.91,'x','brass',lower)
    beam('shin_frame',knee,foot,.53,.53,'steel',lower)
    for j in [-1,1]:
        off=np.array([j*.32,0,0]);beam('shin_hydraulic',knee+off+(foot-knee)*.13,foot+off-(foot-knee)*.14,.135,.12,'dark',lower)
    d=foot-knee
    # Armor is four shaped panels around an emissive, separately targetable underplate.
    beam('leg_core',knee+d*.14+[0,0,.14],knee+d*.67+[0,0,.14],.66,.27,'leg_glow',weak)
    for a,b,w,dep in [(.02,.30,1.15,.58),(.28,.61,.92,.47),(.59,.85,.61,.38)]:
        beam('leg_armor_panel',knee+d*a+[0,0,.29],knee+d*b+[0,0,.29],w,dep,'paint',armor)
    beam('armor_center_stripe',knee+d*.34+[0,0,.55],knee+d*.69+[0,0,.48],.21,.07,'ivory',armor)
    plate=knee+d*.19+[.01,0,.64]
    box('leg_target_mount',plate,(.49,.44,.085),'dark',armor)
    box('leg_target_lamp',plate+[0,0,.05],(.29,.16,.035),'eye',armor)
    ring('ankle',foot,.27,.14,.70,'x','steel',ankle)
    slab_hull('foot_pad',foot+[0,s*.13,-.25],(1.17,1.04,.55),ankle,'paint_dark')
    for j in [-1,1]:
        toe=foot+[j*.36,s*.36,-.33]
        box('toe_claw',toe,(.28,.73,.25),'steel',ankle,rot=(0,s*j*9,0))
    socket('leg_damage_'+tag,knee+d*.34+[0,0,.25],weak)

# Detail pass: independent collars, gasket seams, fasteners and thin grille cards.
# There is no cube budget imposed here; these are functional visual structures.
for tag,L in legs.items():
    def src(p):return np.array([-p[2]/8,p[0]/8,p[1]/8])
    h,k,f=[src(np.array(L[a])) for a in ('hip','knee','foot')];delta=f-k
    for side_offset in [-.32,.32]:
        for q in [.2,.72]:
            center=k+delta*q+np.array([side_offset,0,0])
            ring('hydraulic_collar',center,.11,.069,.13,'x','brass',L['lower'])
    for j in range(12):
        ang=2*math.pi*j/12;p=k+np.array([.48,.38*math.sin(ang),.38*math.cos(ang)])
        box('knee_gear_tooth',p,(.10,.11,.15),'steel',L['lower'],rot=(0,0,-math.degrees(ang)))
    # Shaped curved knee cap, separately hidden when this leg loses armor.
    u=unit(bb(delta));across=unit(np.cross(u,[0,1,0]));normal=unit(np.cross(across,u))
    for q in [.12,.28,.44,.60,.76]:
        for j in [-2,-1,0,1,2]:
            angle=j*math.radians(23);local_across=across*math.cos(angle)+normal*math.sin(angle)
            p=k+delta*q+np.array([0,0,.24]);pb=bb(p)+across*(math.sin(angle)*4.25)+normal*(math.cos(angle)*3.0)
            center=src(pb);mat='paint_light' if j==0 else 'paint'
            panel('curved_leg_armor',center,local_across,u,.39,.43,.075,mat,L['armor'])
    for j in [-1,1]:
        for q in [.20,.58]:
            p=k+delta*q+np.array([j*.42,0,.55])
            ring('armor_fastener',p,.075,.02,.08,'z','brass',L['armor'],6)
        for q in [-.28,.13,.42]:
            box('foot_traction',f+np.array([j*.35,q,-.50]),(.18,.15,.08),'rubber',L['ankle'])
    # Multiple coils underneath the broken plate, rather than one solid blue bar.
    for q in np.linspace(.19,.64,9):
        p=k+delta*q+np.array([0,0,.20]);beam('weakpoint_conductor',p+[-.28,0,0],p+[.28,0,0],.055,.045,'steel',L['weakpoint'])
for s in [-1,1]:
    for x in np.linspace(-3.3,-1.7,7):
        box('reactor_cooling_fin',(x,s*2.22,4.42),(.072,.12,.63),'dark','body')
    for x in [-1.10,-.35,.42]:
        ring('turret_rivet',(x,s*1.40,5.87),.065,.022,.055,'y','brass','turret',6)
    for j in range(5):
        p=(-3.55+j*.28,s*1.33,5.40)
        box('exhaust_heat_shield',p,(.13,.44,.035),'steel','body',rot=(0,0,s*8))
    # Thin cards with no depth: grille slits sit on the outer casing.
    for j in range(9):
        box('grille_card',(-2.60+j*.09,s*2.327,4.65),(.04,0,.37),'dark','body')
for x in [2.38,3.72,5.24,6.55]:
    ring('barrel_band',(x,0,5.54),.29 if x<3 else .20,.17 if x<3 else .13,.085,'x','brass','cannon_recoil',12)
for j in range(12):
    a=j*math.tau/12
    ring('hatch_fastener',(-.6+.66*math.cos(a),.66*math.sin(a),6.31),.055,.015,.052,'z','brass','turret',6)

def tree(name):return {'uuid':uid(name),'isOpen':False,'children':[tree(c) if c in children else c for c in children[name]]}
blob=io.BytesIO();atlas.save(blob,format='PNG')
texture={'name':'fallen_walker.png','id':'0','uuid':uid('atlas'),'path':'','folder':'','namespace':'','width':2048,'height':2048,'uv_width':2048,'uv_height':2048,'mode':'bitmap','internal':True,'saved':True,'render_mode':'default','source':'data:image/png;base64,'+base64.b64encode(blob.getvalue()).decode()}
model={'meta':{'format_version':'5.0','model_format':'bedrock','box_uv':False},'name':'Fallen Walker | DARE 80CC0759','model_identifier':'geometry.fallen_walker','visible_box':[12,7,3],'resolution':{'width':2048,'height':2048},'elements':elements,'groups':groups,'outliner':[tree('root')],'textures':[texture],'animations':[]}

# Numeric clips only. A two-link IK solver authors planted feet and independent joints.
clips={};events={};ik_metrics=[]
def clip(name,length,loop=False):
    clips[name]={'length':length,'loop':loop,'bones':{}};return name
def key(c,b,ch,t,val): clips[c]['bones'].setdefault(b,{}).setdefault(ch,{})[round(t,6)]=rnd(val)
def ik_pose(c,t,body_offset=(0,0,0),stride=0,phase=0,turn=0):
    off=np.array(body_offset,float);key(c,'body','position',t,off)
    for tag,L in legs.items():
        h,k,f=[np.array(L[a],float) for a in ('hip','knee','foot')];H=h+off
        p=(phase+L['tripod']*.5)%1;target=f.copy()
        # Half cycle planted (world forward speed = 2*stride/cycle), half recovery.
        dz=stride*(4*p-1) if p<.5 else stride*math.cos((p-.5)*2*math.pi)
        lift=0 if p<.5 else 2.15*math.sin((p-.5)*2*math.pi)**2
        target[2]+=dz if not turn else 0;target[1]+=lift
        if turn:
            target[0]+=turn*dz*(-f[2]/52);target[2]+=turn*dz*f[0]/52
        v=target-H;dist=np.linalg.norm(v);a=np.linalg.norm(k-h);b=np.linalg.norm(f-k)
        dist=min(max(dist,abs(a-b)+.001),a+b-.001);D=unit(v)
        along=(a*a-b*b+dist*dist)/(2*dist);rise=math.sqrt(max(0,a*a-along*along))
        pref=k-h;P=unit(pref-D*np.dot(pref,D));K=H+D*along+P*rise
        m1=rotation(k-h,K-H);m2=rotation(f-k,target-K)
        key(c,L['upper'],'rotation',t,euler(m1));key(c,L['lower'],'rotation',t,euler(m1.T@m2));key(c,L['ankle'],'rotation',t,euler(m2.T))
        achieved=H+m1@(k-h)+m2@(f-k)
        err=float(np.linalg.norm(achieved-target));ik_metrics.append(err)
        if err>.1: print('IK_LIMIT',c,tag,t,round(err,3))

for name,sign,trn in [('walk',1,0),('walk_backward',-1,0),('turn_left',1,-1),('turn_right',1,1)]:
    c=clip(name,3.2,True)
    for i in range(65):
        t=i/20;ph=i/64;ik_pose(c,t,(0,.28*math.sin(ph*4*math.pi),0),3.2*sign,ph,trn)
        key(c,'turret','rotation',t,[0,0,.25*math.sin(ph*2*math.pi)])
c=clip('idle',4,True)
for i in range(41):
    t=i/10;ik_pose(c,t,(0,.10*math.sin(t*math.pi/2),0));key(c,'cannon_pitch','rotation',t,[.3*math.sin(t*math.pi/2),0,0])
c=clip('deploy',2.6)
for t,drop in [(0,-8),(.4,-8),(.8,-5.5),(1.4,-2.5),(2.1,.5),(2.6,0)]:ik_pose(c,t,(0,drop,0))
events[c]={'0.45':['foot_contact_all'],'2.1':['hydraulic_lock']}
c=clip('main_cannon_fire',2.4)
for t,a in [(0,0),(.4,-4),(1.35,-4),(1.43,-7),(1.60,-2),(2.4,0)]:key(c,'cannon_pitch','rotation',t,[a,0,0])
for t,z in [(0,0),(1.38,0),(1.43,3.6),(1.62,2),(2.1,0),(2.4,0)]:key(c,'cannon_recoil','position',t,[0,0,z])
events[c]={'0.15':['aim_laser_on'],'1.1':['muzzle_charge'],'1.40':['main_projectile','main_muzzle_burst','aim_laser_off']}
c=clip('chin_burst',.9)
for t in [0,.12,.24,.36,.48,.6,.72,.9]:
    key(c,'chin_recoil','position',t,[0,0, .72 if t in [.12,.36,.6] else 0])
events[c]={'0.12':['arc_round'],'0.36':['arc_round'],'0.60':['arc_round']}
c=clip('missile_salvo',1.8)
for name in ['missile_pod_left','missile_pod_right']:
    for t,a in [(0,0),(.2,-8),(.45,-8),(.6,-12),(.85,-8),(1,-12),(1.4,-5),(1.8,0)]:key(c,name,'rotation',t,[a,0,0])
events[c]={'0.55':['missile_left'],'0.95':['missile_right']}
for tag,L in legs.items():
    c=clip('break_'+tag,.95)
    for t,scl in [(0,1),(.12,1),(.13,0),(.95,0)]:key(c,L['armor'],'scale',t,[scl]*3)
    for t,a in [(0,0),(.16,4),(.32,-2),(.6,.6),(.95,0)]:key(c,L['lower'],'rotation',t,[a,0,0])
    events[c]={'0.12':['detach_armor_'+tag,'leg_arc_'+tag]}
c=clip('stagger_open',1.8)
for t,drop in [(0,0),(.18,-1),(.45,-6),(.68,-7),(.9,-5.8),(1.3,-6),(1.8,-6)]:
    ik_pose(c,t,(0,drop,0));f=min(1,max(0,(t-.35)/.7))
    key(c,'head','position',t,[0,-3*f,-16*f]);key(c,'head','rotation',t,[12*f,0,0])
    key(c,'engine_neck','position',t,[0,0,-6*f]);key(c,'cannon_pitch','rotation',t,[7*f,0,0])
events[c]={'0.18':['hydraulics_fail'],'0.5':['hull_impact'],'1.1':['core_exposed']}
c=clip('core_exposed',4,True)
for i in range(41):
    t=i/10;ik_pose(c,t,(0,-6+.08*math.sin(t*math.pi*2),0))
    key(c,'head','position',t,[0,-3,-16]);key(c,'head','rotation',t,[12,0,0]);key(c,'engine_neck','position',t,[0,0,-6]);key(c,'cannon_pitch','rotation',t,[7,0,0])
c=clip('recover',2.4)
for t,f in [(0,0),(.4,0),(.9,.25),(1.5,.70),(1.95,1.07),(2.4,1)]:
    ik_pose(c,t,(0,-6*(1-f),0));g=min(1,f)
    key(c,'head','position',t,[0,-3*(1-g),-16*(1-g)]);key(c,'head','rotation',t,[12*(1-g),0,0]);key(c,'engine_neck','position',t,[0,0,-6*(1-g)]);key(c,'cannon_pitch','rotation',t,[7*(1-g),0,0])
events[c]={'0.35':['arc_recovery_ring'],'1.9':['core_closed']}
c=clip('arc_repulse',1.7)
for t,v in [(0,0),(.4,1),(.7,-.6),(1,0),(1.7,0)]:ik_pose(c,t,(0,v,0))
events[c]={'0.2':['arc_warning'],'0.65':['arc_ground_shell']}
c=clip('death',4.5)
for t,d in [(0,0),(.2,-1),(.55,-7),(1.1,-6),(1.7,-8),(3,-9),(4.5,-9)]:
    ik_pose(c,t,(0,d,0));key(c,'turret','rotation',t,[0,min(t*7,22),min(t*3,9)]);key(c,'cannon_pitch','rotation',t,[min(t*12,30),0,0])
events[c]={'0.4':['reactor_crack'],'1.4':['secondary_explosions'],'3.0':['death_blast'],'4.5':['reward_settlement']}

for name,cl in clips.items():
    anim={'uuid':uid('animation/'+name),'name':name,'loop':'loop' if cl['loop'] else 'hold','override':False,'length':cl['length'],'snapping':20,'animators':{}}
    for bn,channels in cl['bones'].items():
        frames=[]
        for ch,points in channels.items():
            for t,v in points.items():frames.append({'channel':ch,'data_points':[dict(zip(['x','y','z'],map(str,v)))],'uuid':uid(f'{name}/{bn}/{ch}/{t}'),'time':t,'color':-1,'interpolation':'linear'})
        anim['animators'][uid(bn)]={'name':bn,'type':'bone','rotation_global':False,'keyframes':frames}
    model['animations'].append(anim)

def dump(path,data): path.parent.mkdir(parents=True,exist_ok=True);path.write_text(json.dumps(data,ensure_ascii=False,indent=2),encoding='utf-8')
dump(OUT/'fallen_walker.bbmodel',model)
geo={'format_version':'1.12.0','minecraft:geometry':[{'description':{'identifier':'geometry.fallen_walker','texture_width':2048,'texture_height':2048,'visible_bounds_width':14,'visible_bounds_height':8,'visible_bounds_offset':[0,3,0]},'bones':[]}]}
lookup={e['uuid']:e for e in elements}
for g in groups:
    name=g['name'];b={'name':name,'pivot':g['origin'],'cubes':[]}
    if parent[name]:b['parent']=parent[name]
    for c in children[name]:
        if c not in lookup:continue
        e=lookup[c];b['cubes'].append({'origin':e['from'],'size':rnd(np.array(e['to'])-e['from']),'pivot':e['origin'],'rotation':e['rotation'],'uv':{f:{'uv':v['uv'][:2],'uv_size':[v['uv'][2]-v['uv'][0],v['uv'][3]-v['uv'][1]]} for f,v in e['faces'].items() if v['texture'] is not None}})
    if any(s['bone']==name for s in sockets.values()):b['locators']={n:s['position'] for n,s in sockets.items() if s['bone']==name}
    geo['minecraft:geometry'][0]['bones'].append(b)
runtime={'format_version':'1.8.0','animations':{}}
for n,c in clips.items():runtime['animations']['animation.fallen_walker.'+n]={'loop':True if c['loop'] else 'hold_on_last_frame','animation_length':c['length'],'bones':{b:{ch:{str(t):v for t,v in points.items()} for ch,points in channels.items()} for b,channels in c['bones'].items()}}
dump(OUT/'export/fallen_walker.geo.json',geo);dump(OUT/'export/fallen_walker.animation.json',runtime)
contract={'schema_version':1,'asset_only':True,'coordinate_system':{'forward':'-Z','up':'+Y','left':'+X (left side of the Blockbench front view; not an anatomical naming rule)','pixels_per_source_unit':S,'pixels_per_minecraft_block':16},'bones':{g['name']:{'pivot':g['origin'],'parent':parent[g['name']]} for g in groups},'legs':legs,'sockets':sockets,'animation_events':events,'emission':{'always':['eye'],'after_leg_break':['leg_glow'],'while_engine_exposed':['core_glow'],'texture':'fallen_walker_emissive.png','material_by_cube':element_material},'state_rules':{'broken_armor':'Persist six-bit mask server-side; hide only armor_<side>_<position>, independently of currently playing clip.','core':'Only damageable and emissive while server state EXPOSED. Normal head shell covers the motor.','events':'Visual timing markers only; do not deal damage or grant rewards from client animation callbacks.','normal_effect_layers':'Do not render original DARE blue effect shells as solid leg armor.','emission_pass':'Draw only the explicitly enabled emissive-material cubes. Do not redraw a black mask across the entire body through the eyes pipeline.'},'measurements':{'cubes':len(elements),'bones':len(groups),'clips':len(clips),'max_ik_endpoint_error_pixels':max(ik_metrics)}}
dump(OUT/'export/fallen_walker.states.json',contract)
dump(MANIFEST,{'generated_files':{n:hashlib.sha256((OUT/n).read_bytes()).hexdigest() for n in ['fallen_walker.bbmodel','fallen_walker.png','fallen_walker_emissive.png','fallen_walker_roughness.png']},'purpose':'Protect future Blockbench/texture edits from accidental generator reruns.'})
print(json.dumps(contract['measurements'],indent=2))
