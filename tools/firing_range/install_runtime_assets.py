"""Install reviewed cube resources; generate blockstate variants and collision data."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import copy,json,itertools,math,shutil
from pathlib import Path
from model_geometry_v2 import elements
from surface_textures import rotate_point

ROOT=_project_path(Path(__file__)).resolve().parents[2]
KIT=_project_path(ROOT/'art/firing_range/block_kit_v2/assets/destiny2mod')
RES=_project_path(ROOT/'src/main/resources');ASSET=RES/'assets/destiny2mod'
read=lambda p:json.loads(p.read_text(encoding='utf-8-sig'))
def write(p,obj):p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(obj,ensure_ascii=False,indent=2),encoding='utf-8')
def ref(n,**kw):return {'model':'destiny2mod:block/range_v2/'+n,**kw}
YAWS={'north':0,'east':90,'south':180,'west':270}
FIXTURES={'range_console':'terminal','range_damage_panel':'damage_board','range_spawn_pad':'spawn_projector','range_rally':'rally_banner','range_exit':'return_beacon'}
DECOR={'range_truss':'truss','range_track':'track','range_track_corner':'track_corner','range_conduit':'conduit','range_hanger':'hanger','range_crate':'crate','range_framed_case':'framed_case','range_rail_slope':'rail_slope','range_light':'lamp'}
SOLIDS={'range_metal':'plate','range_wall':'wall','range_grate':'grate','range_hazard':'hazard'}

def main():
    names=read(_project_path(ROOT/'art/firing_range/block_kit_v2/manifest.json'))['model_templates']
    used=set();models={}
    for name in names:
        md=read(KIT/f'models/block/range_v2/{name}.json')
        # Cull only actual complete cube boundaries, never thin or rotated faces.
        if name in ['plate','wall']:
            for e in md['elements']:
                for face,fd in e['faces'].items():fd['cullface']=face
        # Small negative Y offsets are review-space centring; lift the board
        # into the occupied 2-high proxy footprint without changing its shape.
        if name=='damage_board':
            for e in md['elements']:
                for key in ['from','to']:e[key][1]+=.84
                if 'rotation' in e:e['rotation']['origin'][1]+=.84
        models[name]=md
        used.update(v.split('/')[-1] for v in md['textures'].values())
        write(ASSET/f'models/block/range_v2/{name}.json',md)
    for name in used:
        target=ASSET/f'textures/block/range_v2/{name}.png';target.parent.mkdir(parents=True,exist_ok=True)
        shutil.copyfile(KIT/f'textures/block/range_v2/{name}.png',target)
    # Four-way rail and standalone closed segment reuse the exact same cubes.
    for name,base in [('rail_cross','rail_t'),('rail_single','rail_end')]:
        md=copy.deepcopy(models[base])
        source=copy.deepcopy(models['rail_end_right' if name=='rail_single' else 'rail_middle'])
        if name=='rail_single':md['elements'].append(source['elements'][-1])
        else:
            for e in source['elements'][3:5]:
                y0,y1=e['from'][1],e['to'][1]
                e['from']=[8,y0,8.5];e['to']=[9,y1,16]
                for face,fd in e['faces'].items():
                    u,v={'north':(0,1),'south':(0,1),'east':(2,1),'west':(2,1),'up':(0,2),'down':(0,2)}[face]
                    fd['uv']=[0,0,e['to'][u]-e['from'][u],e['to'][v]-e['from'][v]]
                md['elements'].append(e)
        md['textures'].update(source['textures']);models[name]=md;write(ASSET/f'models/block/range_v2/{name}.json',md)
    write(ASSET/'models/block/range_v2/empty.json',{'textures':{},'elements':[]})
    hanger=copy.deepcopy(models['conduit']);e=hanger['elements'][0];e['from']=[6.5,0,6.5];e['to']=[9.5,16,9.5]
    for face,fd in e['faces'].items():fd['uv']=[0,0,3,3 if face in ['up','down'] else 16]
    models['hanger']=hanger;write(ASSET/'models/block/range_v2/hanger.json',hanger)
    hanging=copy.deepcopy(models['damage_board']);hanging['textures'].update(hanger['textures'])
    neck=copy.deepcopy(hanger['elements'][0]);neck['from'][1]=max(e['to'][1] for e in hanging['elements']);neck['to'][1]=32
    for face,fd in neck['faces'].items():fd['uv']=[0,0,3,3 if face in ['up','down'] else 32-neck['from'][1]]
    hanging['elements'].append(neck);models['damage_board_hanging']=hanging;write(ASSET/'models/block/range_v2/damage_board_hanging.json',hanging)
    from runtime_v3_models import extend
    extra_items=extend(models,used,DECOR,FIXTURES)
    for block,model in SOLIDS.items():write(ASSET/f'blockstates/{block}.json',{'variants':{'':ref(model)}})
    from runtime_v3_models import surfaces
    surfaces(models,used)
    for block,model in (FIXTURES|DECOR).items():write(ASSET/f'blockstates/{block}.json',{'variants':{f'facing={d}':ref(model,y=y) for d,y in YAWS.items()}})
    write(ASSET/'blockstates/range_damage_panel.json',{'variants':{f'facing={d},hanging={str(h).lower()}':ref('damage_board_hanging' if h else 'damage_board',y=y) for d,y in YAWS.items() for h in [False,True]}})
    write(ASSET/'blockstates/range_fixture_part.json',{'variants':{'':ref('empty')}})
    write(ASSET/'blockstates/range_metal_slab.json',{'variants':{'type=bottom':ref('slab'),'type=top':ref('slab_top'),'type=double':ref('plate')}})
    variants={}
    for facing,half,shape in itertools.product(YAWS,['bottom','top'],['straight','inner_left','inner_right','outer_left','outer_right']):
        # X inversion reverses the handedness of inner/outer upper corners.
        yaw=(YAWS[facing]+180+(90 if shape.endswith('right') else 0)+(180 if half=='top' else 0)+(270 if half=='top' and shape!='straight' else 0))%360
        variants[f'facing={facing},half={half},shape={shape}']=ref('stairs' if shape=='straight' else 'stairs_'+shape.split('_')[0],y=yaw,x=180 if half=='top' else 0)
    write(ASSET/'blockstates/range_metal_stairs.json',{'variants':variants})
    expected={}
    for state,variant in variants.items():
        name=variant['model'].split('/')[-1];boxes=[]
        for e in models[name]['elements']:
            points=list(itertools.product(*zip(e['from'],e['to'])))
            if variant['x']:points=[(x,16-y,16-z) for x,y,z in points]
            for _ in range(variant['y']//90):points=[(16-z,y,x) for x,y,z in points]
            boxes.append([*[min(p[k] for p in points)/16 for k in range(3)],*[max(p[k] for p in points)/16 for k in range(3)]])
        expected[state]=boxes
    write(_project_path(ROOT/'src/gameTest/resources/data/destiny2mod_range/stair_geometry.json'),expected)
    write(ASSET/'blockstates/range_ibeam.json',{'variants':{f'axis={a}':ref('ibeam_'+a) for a in 'xyz'}})
    # Bit order N E S W. Straight/corner/tee/end variants are selected by live adjacency.
    rails={0:('rail_single',0),1:('rail_end_right',90),2:('rail_end',0),3:('rail_corner',90),4:('rail_end',90),5:('rail_middle',90),6:('rail_corner',180),7:('rail_t',90),8:('rail_end_right',0),9:('rail_corner',0),10:('rail_middle',0),11:('rail_t',0),12:('rail_corner',270),13:('rail_t',270),14:('rail_t',180),15:('rail_cross',0)}
    write(ASSET/'blockstates/range_rail.json',{'variants':{','.join(f'{d}={str(bool(mask&(1<<i))).lower()}' for i,d in enumerate(YAWS)):ref(model,y=yaw) for mask,(model,yaw) in rails.items()}})
    write(ASSET/'blockstates/range_gate.json',{'variants':{f'facing={d},open={str(o).lower()}':ref('gate_open' if o else 'gate_closed',y=y) for d,y in YAWS.items() for o in [False,True]}})
    items=SOLIDS|FIXTURES|DECOR|extra_items|{'range_metal_slab':'slab','range_metal_stairs':'stairs','range_ibeam':'ibeam_x','range_rail':'rail_single','range_gate':'gate_closed'}
    items['range_metal']='plate_0';items['range_wall']='wall_0'
    for block,model in items.items():
        write(ASSET/f'models/item/{block}.json',{'parent':'destiny2mod:block/range_v2/'+model,'display':{'gui':{'rotation':[30,225,0],'translation':[0,-1,0],'scale':[.48,.48,.48]},'ground':{'scale':[.25,.25,.25]},'fixed':{'scale':[.5,.5,.5]},'thirdperson_righthand':{'rotation':[75,45,0],'translation':[0,2.5,0],'scale':[.35,.35,.35]}}})
        write(RES/f'data/destiny2mod/loot_table/blocks/{block}.json',{'type':'minecraft:block','pools':[{'rolls':1,'conditions':[{'condition':'minecraft:survives_explosion'}],'entries':[{'type':'minecraft:item','name':'destiny2mod:'+block}]}]})
    slab_loot=RES/'data/destiny2mod/loot_table/blocks/range_metal_slab.json';loot=read(slab_loot)
    loot['pools'][0]['entries'][0]['functions']=[{'function':'minecraft:set_count','count':2,'conditions':[{'condition':'minecraft:block_state_property','block':'destiny2mod:range_metal_slab','properties':{'type':'double'}}]}];write(slab_loot,loot)
    tag=RES/'data/minecraft/tags/block/mineable/pickaxe.json';data=read(tag) if tag.exists() else {'replace':False,'values':[]}
    data['values']=sorted(set(data['values'])|{'destiny2mod:'+b for b in items});write(tag,data)
    shapes={}
    for name,md in models.items():
        boxes=[]
        for e in elements(md):
            points=[rotate_point(p,e.get('rotation')) for p in itertools.product(*zip(e['from'],e['to']))]
            boxes.append([*[min(p[k] for p in points)/16 for k in range(3)],*[max(p[k] for p in points)/16 for k in range(3)]])
        shapes[name]=boxes
    write(RES/'data/destiny2mod/range/shapes.json',shapes)
    labels={'range_wall':'靶场工业墙板','range_truss':'靶场桁架','range_track':'靶场悬吊轨道','range_track_corner':'靶场轨道转角','range_conduit':'靶场线槽','range_crate':'靶场设备箱','range_framed_case':'靶场护框箱','range_rail_slope':'靶场斜护栏','range_ibeam':'靶场工字钢','range_rail':'靶场连接护栏','range_gate':'靶场活动护栏'}
    labels['range_hanger']='靶场吊杆'
    labels['range_rail_stairs']='靶场带斜扶手楼梯'
    labels.update({'range_bracket':'靶场小截面工字支架','range_truss_bracket':'靶场桁架侧支架连接段'})
    labels['range_track_fork_left']='靶场反向分叉轨道'
    labels.update({'range_column':'靶场窄工字立柱','range_truss_joint':'靶场立柱桁架接头','range_track_diagonal':'靶场45度轨道','range_track_bend':'靶场45度过渡轨道','range_track_bend_left':'靶场45度反向过渡轨道','range_track_fork':'靶场轨道分叉','range_equipment':'靶场工业箱拼装模块','range_distance_marker':'靶场距离标识牌'})
    for lang in ['zh_cn','en_us']:
        path=ASSET/f'lang/{lang}.json';data=read(path)
        for key,label in labels.items():data['block.destiny2mod.'+key]=label if lang=='zh_cn' else key.replace('range_','Range ').replace('_',' ').title()
        write(path,data)
    write(_project_path(ROOT/'art/firing_range/runtime_asset_manifest.json'),{'blocks':items,'source':'block_kit_v2 plus source-bound runtime_v3 corrections','base_pixel_density':32,'hd_exceptions':['terminal front/back 384x256','source counter glyph atlas'], 'templates':len(models),'textures':len(used),'geometry':'cube modules and inherited paint variants; no source triangles','connections':'live rail adjacency; native stairs/slabs; source surface phase states; shared truss joints; continuous diagonal and fork endpoints'})
    print(f'Installed {len(items)} blocks, {len(models)} models, {len(used)} textures')

if __name__=='__main__':main()
