"""Source instance layout, modular cube adaptation (0.8 blocks/source unit)."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json,math
from pathlib import Path
from collections import Counter
ROOT=_project_path(Path(__file__)).resolve().parents[2];SRC=_project_path(ROOT/'art/firing_range/source_24238629')
OUT=_project_path(ROOT/'src/main/resources/data/destiny2mod/range/layout.json')
blocks={};evidence=[];boards=[]
def at(x,y,z,block,**props):
    if block=='range_metal':props['phase']=str(x%4+(z%4)*4)
    if block=='range_wall':props['phase']=str((x+z)%4+((y-64)%16)*4)
    blocks[(x,y,z)]=(block,tuple(sorted(props.items())))
def box(x0,y0,z0,x1,y1,z1,block,**props):
    for x in range(x0,x1+1):
        for y in range(y0,y1+1):
            for z in range(z0,z1+1):at(x,y,z,block,**props)
def mapxz(x,y):return round((x+184.5)*.8),round((-y-30)*.8)
def mapy(z):return round(64+(z+237)*.8)
def fixture(x,y,z,b,facing='north',**props):at(x,y,z,b,facing=facing,**props)
def floor(x,z):return 65 if (-18<=x<=18 and 5<=z<=15) or (-18<=x<=-10 and -15<=z<=4) else 64
def record(r,role):evidence.append({'source_mesh':r['mesh'],'instance':r['index'],'role':role,'source_bounds':[r['min'],r['max']]})
def track_loop(radius,near,far,cut):
    corners=[(-radius+cut,near),(radius-cut,near),(radius,near+cut),(radius,far-cut),(radius-cut,far),(-radius+cut,far),(-radius,far-cut),(-radius,near+cut)]
    path=[]
    for a,b in zip(corners,corners[1:]+corners[:1]):
        n=max(abs(b[i]-a[i]) for i in range(2));dx=(b[0]-a[0])//n;dz=(b[1]-a[1])//n
        path.extend((a[0]+k*dx,a[1]+k*dz) for k in range(n))
    edges={}
    for i,p in enumerate(path):
        edges[p]={tuple(q[k]-p[k] for k in range(2)) for q in [path[i-1],path[(i+1)%len(path)]]}
    return edges
def tracks():
    graph={}
    for args in [(7,15,72,3),(4,18,69,2),(2,20,66,1)]:
        for p,dirs in track_loop(*args).items():graph.setdefault(p,set()).update(dirs)
    # Switch link between parallel paths: shared center-line joints, not an
    # overlapping separate diagonal. Explicit MC route adaptation.
    for k in range(4):
        p=(4+k,30+k);dirs=graph.setdefault(p,set())
        if k:dirs.add((-1,-1))
        if k<3:dirs.add((1,1))
    patterns={'range_track':{(-1,0),(1,0)},'range_track_diagonal':{(-1,-1),(1,1)},'range_track_bend':{(-1,0),(1,1)},'range_track_bend_left':{(-1,0),(1,-1)},'range_track_fork':{(-1,0),(1,0),(1,1)}}
    # A second mirrored fork allows the diagonal to meet the other run.
    patterns['range_track_fork_left']={(-1,0),(1,0),(1,-1)}
    for (x,z),dirs in graph.items():
        matched=False
        for block,base in patterns.items():
            rotated=base
            for facing in ['north','east','south','west']:
                if rotated==dirs:fixture(x,72,z,block,facing);matched=True;break
                rotated={(-b,a) for a,b in rotated}
            if matched:break
        if not matched:raise ValueError(('track junction missing',x,z,dirs))

def repair_boundaries(rows):
    # Close the unused external opening; entry/exit are dimension teleports.
    # This is an MC enclosure repair, not a claim to reconstruct a source door.
    box(-3,64,-18,3,69,-18,'range_wall')
    # Source central flight is between the entrance apron and shooting deck.
    # Leave side flights at z=4; the central one belongs at z=8.
    for x in range(-4,5):
        for z in range(4,8):blocks.pop((x,64,z),None)
    box(-4,64,8,4,64,8,'range_metal_stairs',facing='south',half='bottom',shape='straight',waterlogged='false')
    def rail_y(x,z):
        if -4<=x<=4 and 4<=z<=8:return 64
        return floor(x,z)
    for r in rows:
        if r['mesh'] not in ['80B03168','80B02E69']:continue
        lo,hi=r['min'],r['max'];x0,z1=mapxz(*lo[:2]);x1,z0=mapxz(*hi[:2])
        if not(-28<=x0<=x1<=28 and -17<=z0<=z1<=15 and 63<=mapy(lo[2])<=65):continue
        # The curved returns become short orthogonal elbows on the MC grid.
        cells=[]
        if x1-x0>z1-z0:cells=[(x,round((z0+z1)/2)) for x in range(x0,x1+1)]
        elif z1-z0>x1-x0:cells=[(round((x0+x1)/2),z) for z in range(z0,z1+1)]
        else:cells=[(x,z0) for x in range(x0,x1+1)]+[(x1,z) for z in range(z0+1,z1+1)]
        for x,z in cells:
            if x==-9 and z<=3:x=-10 # mount on the upper left walkway edge
            y=rail_y(x,z);existing=blocks.get((x,y,z))
            if existing and existing[0] not in ['range_rail']:continue
            at(x,y,z,'range_rail')
        record(r,'entrance / platform source guardrail; snapped to walkable deck')
    # Measured stair rail instances reduced to a one-block MC rise. The
    # stair/rail assembly prevents a handrail from replacing its stair mesh.
    placements={1696:(-9,64,-12,'south'),1697:(-9,64,-12,'south'),1698:(-9,64,-7,'south'),1699:(-9,64,-7,'south'),1700:(4,64,8,'east'),1701:(16,64,4,'east'),1702:(-4,64,8,'east'),1703:(13,64,4,'east'),1704:(1,64,8,'east'),1705:(-1,64,8,'east')}
    for r in rows:
        if r['mesh']!='80B02E72' or r['index'] not in placements:continue
        x,y,z,f=placements[r['index']];fixture(x,y,z,'range_rail_stairs',f)
        # Flat landings meet the exact high/low endpoints; the high rail lives
        # one cell above the slope's base. Keep source closed-end vocabulary.
        dx,dz={'east':(0,1),'south':(-1,0)}[f]
        for xx,yy,zz in [(x-dx,y,z-dz),(x+dx,y+1,z+dz)]:
            if (xx,yy,zz) not in blocks:at(xx,yy,zz,'range_rail')
        record(r,'source inclined stair handrail; reusable stair assembly')

def main():
    rows=[r for r in json.loads((SRC/'instance_bounds.json').read_text()) if r['map']=='80B038C0']
    box(-29,62,-18,29,63,82,'range_metal')
    box(-18,64,5,18,64,15,'range_metal');box(-18,64,-15,-10,64,4,'range_metal')
    box(-9,64,4,18,64,4,'range_metal_stairs',facing='south',half='bottom',shape='straight',waterlogged='false')
    box(-18,64,16,18,64,16,'range_metal_stairs',facing='north',half='bottom',shape='straight',waterlogged='false')
    box(-9,64,-15,-9,64,3,'range_metal_stairs',facing='west',half='bottom',shape='straight',waterlogged='false')
    # Simplified enclosing walls, without the invented repetitive column grid.
    for x in [-29,29]:box(x,64,-18,x,84,82,'range_wall')
    box(-29,64,82,29,84,82,'range_wall');box(-29,85,-18,29,85,82,'range_metal')
    box(-29,64,-18,-4,84,-18,'range_wall');box(4,64,-18,29,84,-18,'range_wall');box(-3,70,-18,3,84,-18,'range_wall')
    # Source support columns and overhead I-sections, including the suspended
    # middle uprights. Ignore buried supports and small horizontal brackets.
    supports=set()
    for r in rows:
        if r['mesh'] not in ['80B028C9','80B02AE4','80B02BA4']:continue
        lo,hi=r['min'],r['max'];size=[b-a for a,b in zip(lo,hi)]
        if size[2]<2 or size[2]<max(size[:2])*2 or hi[2]<-237:continue
        if r['mesh']!='80B028C9' and lo[2]<-242 and hi[2]<-230:continue
        x,z=mapxz((lo[0]+hi[0])/2,(lo[1]+hi[1])/2)
        if not(-28<=x<=28 and -17<=z<=80):continue
        y0=max(64,mapy(lo[2]));y1=min(84,mapy(hi[2])-1)
        if y1<y0:continue
        for y in range(y0,y1+1):
            if r['mesh']=='80B028C9':fixture(x,y,z,'range_column')
            else:at(x,y,z,'range_ibeam',axis='y')
            supports.add((x,y,z))
        record(r,'source vertical support')
    # Roof simplification needs a continuous attachment above each source
    # suspension. Extend the same section to the ceiling, not floating ends.
    for x,z in {(p[0],p[2]) for p in supports}:
        top=max(y for xx,y,zz in supports if (xx,zz)==(x,z))
        if abs(x)<=8 and z>=14:
            for y in range(top+1,85):fixture(x,y,z,'range_column')
    # The source uses additional I-section meshes for roof members and thin
    # cantilever brackets. A vertical-only filter silently dropped these.
    beam_cells=set();bracket_cells=set()
    for r in rows:
        if r['mesh'] not in ['80B028C9','80B02B4B','80B02BD8','80B02A5D','80B02AB9']:continue
        lo,hi=r['min'],r['max'];size=[b-a for a,b in zip(lo,hi)]
        if size[2]>max(size[:2]) or hi[2]<-237 or lo[2]>-211:continue
        x0,z1=mapxz(lo[0],lo[1]);x1,z0=mapxz(hi[0],hi[1]);y=mapy((lo[2]+hi[2])/2)
        if not(64<=y<=84) or x1<-28 or x0>28 or z1<-17 or z0>80:continue
        if size[0]>size[1]:cells=[(x,y,round((z0+z1)/2)) for x in range(max(-28,x0),min(28,x1)+1)];axis='x'
        else:cells=[(round((x0+x1)/2),y,z) for z in range(max(-17,z0),min(80,z1)+1)];axis='z'
        for p in cells:
            if not(-28<=p[0]<=28 and -17<=p[2]<=80):continue
            if size[2]<.3:
                fixture(*p,'range_bracket','north' if axis=='x' else 'east');bracket_cells.add(p)
            else:at(*p,'range_ibeam',axis=axis);beam_cells.add(p)
        record(r,'horizontal roof I-beam / cantilever bracket')
    # Original 35 truss instances. Multi-axis joins are explicit joint blocks.
    truss_cells={}
    for r in rows:
        if r['mesh']!='80B02B69' or not(-227<r['min'][2]<r['max'][2]<-224):continue
        x0,z1=mapxz(r['min'][0],r['min'][1]);x1,z0=mapxz(r['max'][0],r['max'][1]);y=mapy(r['min'][2])
        if x1-x0>z1-z0:cells=[(x,y,round((z0+z1)/2)) for x in range(x0,x1+1)];f='north'
        else:cells=[(round((x0+x1)/2),y,z) for z in range(z0,z1+1)];f='east'
        for p in cells:truss_cells.setdefault(p,set()).add(f)
        record(r,'measured suspended truss')
    for (x,y,z),directions in truss_cells.items():
        join=len(directions)>1 or (x,y-1,z) in supports or (x,y+1,z) in supports or (x,y,z) in supports or (x,y,z) in beam_cells
        fixture(x,y,z,'range_truss_joint' if join else 'range_truss_bracket' if (x,y,z) in bracket_cells else 'range_truss',next(iter(sorted(directions))))
    tracks()
    for r in rows:
        if r['mesh'] in ['80B0370C','80B0370D']:record(r,'track source route extents; octagonal grid reduction')
    # Pair of luminous strips at each of six measured source spans.
    lamp_spans=set()
    for r in rows:
        if r['mesh']!='80B02946':continue
        x0,z1=mapxz(r['min'][0],r['min'][1]);x1,z0=mapxz(r['max'][0],r['max'][1]);x=round((x0+x1)/2)
        if (x,z0,z1) in lamp_spans:continue
        lamp_spans.add((x,z0,z1))
        for z in range(z0,z1+1):fixture(x,72,z,'range_light','east')
        record(r,'visible twin strip light')
    for side in [-1,1]:
        box(side*10,64,17,side*10,64,76,'range_rail')
        box(min(side*4,side*18),65,15,max(side*4,side*18),65,15,'range_rail')
        box(side*18,65,5,side*18,65,14,'range_rail')
        for z in range(18,76):fixture(side*9,64,z,'range_grate')
    box(-10,64,76,10,64,76,'range_rail')
    for r in rows:
        if r['mesh']!='80B03618' or not(-239<r['min'][2]<-235):continue
        x,z=mapxz((r['min'][0]+r['max'][0])/2,(r['min'][1]+r['max'][1])/2)
        if not(-22<x<22 and -17<z<17):continue
        fixture(x,floor(x,z),z,'range_console','north' if z>=12 else 'east' if x<0 else 'west');record(r,'source control lever')
    # True industrial equipment types, positioned and stacked by source bounds.
    # Compact overlapping piles are snapped as a group; never force a small
    # chest on top of every case.
    occupied=set()
    for r in sorted(rows,key=lambda r:r['min'][2]):
        large=r['mesh'] in ['80B02B83','80B02C7A','80B02C84','80B02E37']
        small=r['mesh'] in ['80B02ED5','80B02ED6','80B03079','80B03089']
        if not(large or small) or r['max'][2]<-236.7 or r['min'][2]>-229:continue
        lo,hi=r['min'],r['max'];cx,cz=mapxz((lo[0]+hi[0])/2,(lo[1]+hi[1])/2)
        if not(13<=abs(cx)<=27 and -16<cz<77):continue
        size=(6,3,4) if large else (4,2,2);turn=hi[0]-lo[0]<hi[1]-lo[1]
        w,d=(size[2],size[0]) if turn else (size[0],size[2]);x0=cx-w//2;z0=cz-d//2;y0=max(64,mapy(lo[2]))
        if x0<-28 or x0+w>29:continue
        cells={(x0+x,y0+y,z0+z) for x in range(w) for y in range(size[1]) for z in range(d)}
        if len(cells&occupied)>len(cells)*.2:continue
        # Snap upper cases to a supported course if source stacking is rounded.
        if y0>64 and not any((x,y0-1,z) in occupied for x,y,z in cells if y==y0):y0=64
        for y in range(size[1]):
            for z in range(size[2]):
                for x in range(size[0]):
                    xx,zz=(size[2]-1-z,x) if turn else (x,z)
                    part=(0 if large else 72)+y*size[0]*size[2]+z*size[0]+x
                    style={'80B02C7A':1,'80B02C84':2,'80B02E37':3,'80B03079':1,'80B03089':1}.get(r['mesh'],0)
                    fixture(x0+xx,y0+y,z0+zz,'range_equipment','east' if turn else 'north',part=str(part),style=str(style));occupied.add((x0+xx,y0+y,z0+zz))
        record(r,'large industrial case' if large else 'long storage case')
    for x in [-15,15]:fixture(x,65,10,'range_spawn_pad')
    fixture(6,64,-9,'range_rally');fixture(0,64,-15,'range_exit')
    for i,x in enumerate([10,6,2,-2,-6,-10]):
        fixture(x,65,15,'range_damage_panel',hanging='false')
        boards.append({'role':'player'+str(i),'position':[x,65,15],'text':str(i+1)})
    fixture(0,70,17,'range_damage_panel',hanging='true');fixture(0,72,17,'range_hanger')
    boards.append({'role':'team','position':[0,70,17],'text':'TEAM'})
    for z in [23,34,46,58,70]:
        for x in [-8,8]:
            fixture(x,64,z,'range_distance_marker');boards.append({'role':'distance','position':[x,64,z],'text':str(z-15)+' m'})
    before=dict(blocks);repair_boundaries(rows)
    def state(s):return {'block':'destiny2mod:'+s[0],'properties':dict(s[1])} if s else {'block':'minecraft:air','properties':{}}
    repairs=[{'revision':1,'position':list(p),'before':state(before.get(p)),'after':state(blocks.get(p))} for p in sorted(before.keys()|blocks.keys()) if before.get(p)!=blocks.get(p)]
    # User-selected stair-side levers move six blocks toward the scoreboards.
    # Record whole-fixture moves separately so occupied destinations never
    # cause an existing control or its interaction proxy to be lost.
    moves=[]
    for x in [-4,4]:
        old=(x,65,7);new=(x,65,13);previous=blocks.pop(old)
        assert previous[0]=='range_console' and new not in blocks
        fixture(*new,'range_console','north')
        moves.append({'revision':2,'from':list(old),'to':list(new),'before':state(previous),'after':state(blocks[new])})
    palette=sorted(set(blocks.values()));index={s:i for i,s in enumerate(palette)}
    data={'version':3,'origin':[1024,0,0],'bounds':[-29,62,-18,29,86,82],'entry':[.5,64,-11.5],'firing_line':15,
          'pads':[[x,64,z] for z in [23,34,46,58,70] for x in [0,-5,5]],'exit':[0,64,-15],
          'palette':[{'block':'destiny2mod:'+b,'properties':dict(p)} for b,p in palette],
          'blocks':[[*pos,index[state]] for pos,state in sorted(blocks.items(),key=lambda v:(v[0][1],v[0][2],v[0][0]))],
          'boards':boards,'boundary_revision':2,'boundary_repairs':repairs,'fixture_moves':moves,'source_build':'24238629','source_map':'80B038C0','source_transform':{'xz_scale':.8,'source_center_x':-184.5,'source_entry_y':-30,'source_floor_z':-237,'mc_floor_y':64},
          'adaptations':['Source supports/trusses/strip lamps and industrial case instances snapped to cubic modules','Curved triple track reduced to continuous octagonal routes; switch link is a MOD adaptation','Enclosing shell remains simplified; source dynamic display positions unresolved','Distance markers display actual MC distance from firing line; functional targets are MOD placements'],
          'evidence':evidence}
    OUT.write_text(json.dumps(data,ensure_ascii=False,separators=(',',':')),encoding='utf-8')
    (_project_path(ROOT/'art/firing_range/runtime_layout_report.json')).write_text(json.dumps({k:v for k,v in data.items() if k not in ['blocks','palette']},ensure_ascii=False,indent=2),encoding='utf-8')
    print('Layout:',len(blocks),'blocks;',len(evidence),'source anchors;',Counter(b for b,p in blocks.values()))
if __name__=='__main__':main()
