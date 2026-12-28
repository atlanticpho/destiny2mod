"""Reusable runtime correction modules. All geometry is axis/45-degree cuboids."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import copy,math,itertools,shutil
from PIL import Image
from install_runtime_assets import ROOT,ASSET,read,write,ref,YAWS

SURFACE=_project_path(ROOT/'art/firing_range/runtime_v3/surfaces')
FACES={'north':(0,1),'south':(0,1),'east':(2,1),'west':(2,1),'up':(0,2),'down':(0,2)}

def surfaces(models,used):
    for name in ['floor_up','wall_north']:
        shutil.copyfile(SURFACE/f'{name}.png',ASSET/f'textures/block/range_v2/v3_{name}.png');used.add('v3_'+name)
    for phase in range(64):
        wall=copy.deepcopy(models['wall']);wall['textures']['source_wall']='destiny2mod:block/range_v2/v3_wall_north'
        col,row=phase%4,phase//4
        for e in wall['elements']:
            for face in ['north','south','east','west']:e['faces'][face].update(texture='#source_wall',uv=[col*4,row,(col+1)*4,row+1])
            # Top/bottom cuts are metal; never reuse the old grate material.
            for face in ['up','down']:
                base=models['plate'];wall['textures'].update(base['textures']);e['faces'][face]=copy.deepcopy(base['elements'][0]['faces']['down'])
        models['wall_'+str(phase)]=wall;write(ASSET/f'models/block/range_v2/wall_{phase}.json',wall)
        if phase<16:
            plate=copy.deepcopy(models['plate']);plate['textures']['source_floor']='destiny2mod:block/range_v2/v3_floor_up'
            x,z=phase%4,phase//4;plate['elements'][0]['faces']['up'].update(texture='#source_floor',uv=[x*4,(3-z)*4,(x+1)*4,(4-z)*4])
            models['plate_'+str(phase)]=plate;write(ASSET/f'models/block/range_v2/plate_{phase}.json',plate)
    write(ASSET/'blockstates/range_wall.json',{'variants':{'phase='+str(i):ref('wall_'+str(i)) for i in range(64)}})
    write(ASSET/'blockstates/range_metal.json',{'variants':{'phase='+str(i):ref('plate_'+str(i%16)) for i in range(64)}})

def extend(models,used,DECOR,FIXTURES):
    # One reusable assembly keeps inclined handrails and their stair in the
    # same cell. Native north model rises toward +X; yaw variants reuse it.
    stair=copy.deepcopy(models['stairs']);rails=copy.deepcopy(models['rail_slope'])
    turn={'north':'west','west':'south','south':'east','east':'north','up':'up','down':'down'}
    for e in stair['elements']:
        lo,hi=e['from'][:],e['to'][:];e['from']=[lo[2],lo[1],16-hi[0]];e['to']=[hi[2],hi[1],16-lo[0]]
        e['faces']={turn[f]:fd for f,fd in e['faces'].items()}
        for f,fd in e['faces'].items():
            if 'cullface' in fd:fd['cullface']=turn[fd['cullface']]
            if f in ['up','down']:
                u0,v0,u1,v1=fd['uv'];fd['uv']=[v0,u0,v1,u1]
    # rail_slope may use composite children for octagonal elbows.
    stair['textures'].update(rails.get('textures',{}))
    if 'children' in rails:
        assembly=rails;assembly['children']['steps']=stair
    else:
        stair['elements']+=rails['elements'];assembly=stair
    models['rail_stairs']=assembly;write(ASSET/'models/block/range_v2/rail_stairs.json',assembly);DECOR['range_rail_stairs']='rail_stairs'
    textures={}
    def tile(slot,key):
        target=ASSET/f'textures/block/range_v2/v3_{slot}.png';shutil.copyfile(_project_path(ROOT/f'art/firing_range/block_kit_v2/surface_tiles/{key}.png'),target)
        textures[slot]='destiny2mod:block/range_v2/v3_'+slot;used.add('v3_'+slot)
    for slot,key in [('steel','src_80b028c9_p0'),('track','src_80b0370d_p0'),('shell','src_80cc7993_p0'),('dark','src_80cc7993_p2'),('light','src_80b02946_p1')]:tile(slot,key)
    wide=Image.new('RGB',(64,32));base=Image.open(ASSET/'textures/block/range_v2/v3_track.png');wide.paste(base,(0,0));wide.paste(base,(32,0));wide.save(ASSET/'textures/block/range_v2/v3_track_wide.png');textures['track_wide']='destiny2mod:block/range_v2/v3_track_wide';used.add('v3_track_wide')
    def cube(lo,hi,mat='steel',rotation=None,emit=False):
        faces={f:{'texture':'#'+mat,'uv':[0,0,hi[u]-lo[u],hi[v]-lo[v]]} for f,(u,v) in FACES.items()}
        for f,(u,v) in FACES.items():
            if mat=='track' and hi[u]-lo[u]>16:faces[f].update(texture='#track_wide',uv=[0,0,(hi[u]-lo[u])/2,hi[v]-lo[v]])
        e={'from':lo,'to':hi,'faces':faces}
        if rotation:e['rotation']=rotation
        if emit:e.update(shade=False,neoforge_data={'block_light':15,'sky_light':15,'ambient_occlusion':False})
        return e
    def model(name,els):
        md={'textures':dict(textures,particle=textures['steel']),'elements':els,'ambientocclusion':True};models[name]=md;write(ASSET/f'models/block/range_v2/{name}.json',md)
    # Source 0.34 x 0.67 column section at 0.8 map scale. All segments share
    # continuous section and UV scale, including the intersecting joint cell.
    column=[cube([5.85,0,3.7],[10.15,16,4.7]),cube([7.45,0,4.7],[8.55,16,11.3]),cube([5.85,0,11.3],[10.15,16,12.3])]
    model('column',column)
    joint=copy.deepcopy(column)
    for y in [0,14]:joint += [cube([0,y,7],[16,y+2,9]),cube([7,y,0],[9,y+2,16])]
    model('truss_joint',joint)
    # Small source cantilevers are the same I-section at a much smaller scale,
    # rotated onto its side. They must not become metre-high roof beams.
    bracket=[cube([0,0,7.1],[16,.2,8.9]),cube([0,.2,7.75],[16,.66,8.25]),cube([0,.66,7.1],[16,.86,8.9])]
    model('bracket',bracket)
    perpendicular=copy.deepcopy(bracket)
    for e in perpendicular:
        for k in ['from','to']:e[k][0],e[k][2]=e[k][2],e[k][0]
        # Recompute UVs after exchanging X/Z.
        for f,(u,v) in FACES.items():e['faces'][f]['uv']=[0,0,e['to'][u]-e['from'][u],e['to'][v]-e['from'][v]]
    combined=copy.deepcopy(models['truss']);combined['textures'].update(textures);combined['elements']+=perpendicular;models['truss_bracket']=combined;write(ASSET/'models/block/range_v2/truss_bracket.json',combined)
    # Cross-section 0.28 blocks. Line endpoints agree exactly at cell borders;
    # diagonal length is sqrt(2), so no gaps from merely rotating a short rail.
    def segment(a,b):
        dx,dz=b[0]-a[0],b[1]-a[1];length=math.hypot(dx,dz);x,z=(a[0]+b[0])/2,(a[1]+b[1])/2
        angle=-math.degrees(math.atan2(dz,dx));out=[]
        for y0,y1,width in [(8,9,4.5),(9,15,1.2),(15,16,4.5)]:
            out.append(cube([x-length/2,y0,z-width/2],[x+length/2,y1,z+width/2],'track',{'origin':[x,12,z],'axis':'y','angle':angle,'rescale':False} if angle else None))
        return out
    model('track',segment((0,8),(16,8)))
    model('track_diagonal',segment((0,0),(16,16)))
    model('track_bend',segment((0,8),(8,8))+segment((8,8),(16,16)))
    model('track_bend_left',segment((0,8),(8,8))+segment((8,8),(16,0)))
    model('track_fork',segment((0,8),(16,8))+segment((8,8),(16,16)))
    model('track_fork_left',segment((0,8),(16,8))+segment((8,8),(16,0)))
    # Visible broad paired strips with full-bright faces, not just block-light.
    model('lamp',[cube([0,2,3],[16,3,13]),cube([0,0,3.5],[16,2,6],'light',emit=True),cube([0,0,10],[16,2,12.5],'light',emit=True)])
    model('distance_marker',[cube([6.8,0,7],[9.2,6,9]),cube([0,4,6],[16,14,8],'shell'),cube([.6,4.6,5.7],[15.4,13.4,6.1],'dark')])
    DECOR.update({'range_column':'column','range_truss_joint':'truss_joint','range_track_diagonal':'track_diagonal','range_track_bend':'track_bend','range_track_bend_left':'track_bend_left','range_track_fork':'track_fork'})
    DECOR['range_track_fork_left']='track_fork_left'
    DECOR.update({'range_bracket':'bracket','range_truss_bracket':'truss_bracket'})
    FIXTURES['range_distance_marker']='distance_marker'
    # The inclined lever panel gets the entire source UV region at 384x256.
    terminal=models['terminal'];child=terminal['children']['cube_4'] if 'children' in terminal else terminal
    panel=child['elements'][0] if 'children' in terminal else child['elements'][4]
    for face in ['north','south']:
        name='v3_terminal_'+face;shutil.copyfile(SURFACE/f'terminal_{face}.png',ASSET/f'textures/block/range_v2/{name}.png');used.add(name)
        child['textures'][name]='destiny2mod:block/range_v2/'+name;panel['faces'][face]={'texture':'#'+name,'uv':[0,0,16,16]}
    write(ASSET/'models/block/range_v2/terminal.json',terminal)
    # Industrial cases are built from a repeatable cell vocabulary. Outer
    # slices carry complete source UV regions, with seams only at source seams.
    index=0
    for name,size in [('equipment',(6,3,4)),('storage',(4,2,2))]:
        for face in FACES:
            key='v3_'+name+'_'+face;textures[key]='destiny2mod:block/range_v2/'+key;shutil.copyfile(SURFACE/f'{name}_{face}.png',ASSET/f'textures/block/range_v2/{key}.png');used.add(key)
        for y,z,x in itertools.product(range(size[1]),range(size[2]),range(size[0])):
            pos=[x,y,z];lo=[0,0,0];hi=[16,16,16]
            # Recessed bottom and stepped top edges preserve the source box's
            # broad lid/body/foot silhouette without tessellating round corners.
            if y==0:lo[1]=1
            if y==size[1]-1:hi[1]=15
            if x==0:lo[0]=.6
            if x==size[0]-1:hi[0]=15.4
            if z==0:lo[2]=.6
            if z==size[2]-1:hi[2]=15.4
            if y==0 and 0<x<size[0]-1:lo[1]=3
            bounds=[(lo,hi)]
            if y==size[1]-1:
                body_hi=hi.copy();body_hi[1]=12.5
                lid_lo=lo.copy();lid_lo[1]=12.5
                lid_hi=hi.copy()
                for axis,coord in [(0,x),(2,z)]:
                    if coord==0:lid_lo[axis]+=1.5
                    if coord==size[axis]-1:lid_hi[axis]-=1.5
                bounds=[(lo,body_hi),(lid_lo,lid_hi)]
            els=[]
            for low,high in bounds:
                e=cube(low,high)
                for f,fd in e['faces'].items():
                    u,v=FACES[f];a=(pos[u]+low[u]/16)/size[u];b=(pos[u]+high[u]/16)/size[u]
                    c=1-(pos[v]+high[v]/16)/size[v];d=1-(pos[v]+low[v]/16)/size[v]
                    if f in ['north','east']:a,b=1-b,1-a
                    fd.update(texture='#v3_'+name+'_'+f,uv=[a*16,c*16,b*16,d*16])
                    axis,side={'north':(2,0),'south':(2,1),'west':(0,0),'east':(0,1),'up':(1,1),'down':(1,0)}[f]
                    if (side==0 and low[axis]==0) or (side==1 and high[axis]==16):fd['cullface']=f
                els.append(e)
            if len(els)==2:
                # The lid bottom is internal. The exposed shoulder of the body
                # remains visible around it.
                els[1]['faces'].pop('down')
            model('equipment_'+str(index),els);index+=1
    for style in [1,2,3]:
        for kind in ['equipment','storage']:
            actual=style if kind=='equipment' else 1
            for face in FACES:
                key='v3_'+kind+'_style'+str(style)+'_'+face
                shutil.copyfile(SURFACE/f'{kind}_style{actual}_{face}.png',ASSET/f'textures/block/range_v2/{key}.png');used.add(key)
        for i in range(88):
            kind='equipment' if i<72 else 'storage'
            override={'v3_'+kind+'_'+f:'destiny2mod:block/range_v2/v3_'+kind+'_style'+str(style)+'_'+f for f in FACES}
            write(ASSET/f'models/block/range_v2/equipment_{i}_style{style}.json',{'parent':'destiny2mod:block/range_v2/equipment_'+str(i),'textures':override})
    write(ASSET/'blockstates/range_equipment.json',{'variants':{f'facing={d},part={i},style={style}':ref('equipment_'+str(i)+('_style'+str(style) if style else ''),y=y) for i in range(88) for d,y in YAWS.items() for style in range(4)}})
    return {'range_equipment':'equipment_0'}
