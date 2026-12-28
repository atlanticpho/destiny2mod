"""Typed, inspectable relationships; byte-scan hits remain candidates."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
from .catalog import read, write

def source_graph(root):
    source=_project_path(Path(root)/'source');catalog=read(source/'catalog.json',{});nodes={};edges=[]
    def node(key,kind,label=None):
        nodes.setdefault(str(key),dict(id=str(key),kind=kind,label=label or str(key)))
    def edge(a,b,kind,evidence):
        if a and b:edges.append(dict(source=str(a),target=str(b),kind=kind,evidence=evidence,verified=True))
    for item in catalog.get('items',[]):
        ident=str(item['inventory_hash']);node(ident,'inventory',item.get('name',ident))
        for field,kind in [('inventory_tag','inventory_tag'),('pattern','pattern'),('skeleton','skeleton'),('control','control_rig')]:
            if item.get(field):node(item[field],kind);edge(ident,item[field],field,'catalog.json/'+field)
        for tag in item.get('entities',[]):node(tag,'entity');edge(item['pattern'],tag,'geometry','catalog.json/entities')
        for tag in item.get('resources',[]):node(tag,'component');edge(item['pattern'],tag,'component','catalog.json/resources')
    for component in read(source/'components.json',[]) or []:
        node(component['hash'],'component',component.get('body',component['hash']))
        for name,value in component.get('fields',{}).items():
            if isinstance(value,dict) and value.get('hash'):
                node(value['hash'],value.get('type','tag'));edge(component['hash'],value['hash'],name,'components.json/fields')
    for path in sorted((source/'models').glob('*.json')):
        rows=read(path,[]);rows=rows if isinstance(rows,list) else [rows]
        for part in rows:
            material=part.get('material');node(path.stem,'entity')
            if material:node(material,'material');edge(path.stem,material,'material',path.name+'/part/'+str(part.get('index')))
    for sound in read(source/'sounds.json',[]) or []:
        key=sound.get('sound');node(key,'sound',sound.get('name') or key)
        for media in sound.get('wems',[]):node(media,'wem');edge(key,media,'media','sounds.json')
    selectors=read(_project_path(Path(root)/'animation_research/action_selectors.json'),{})
    if selectors:
        node(selectors['source'],'action_selector');node(selectors['bank'],'animation_bank')
        edge(selectors['source'],selectors['bank'],'bank','action_selectors.json')
        for row in selectors['actions']:
            for group in row['choices']:
                for choice in group:
                    node(choice['clip'],'animation');edge(selectors['bank'],choice['clip'],','.join(row['names']) or row['action_hash'],'decoded bank row '+str(choice['bank_row']))
    # Hash64 scan matches are useful navigation, but do not prove semantic ownership.
    native=read(_project_path(Path(root)/'converted/native_family.json'),{})
    if native:
        node(native['id'],'motion_adapter',native['label'])
        edge(native['pattern'],native['id'],'structural_adapter','pattern + full bind skeleton SHA256')
        for tag,digest in native['source_sha256'].items():
            node(tag,'native_resource');edge(native['id'],tag,'verified_source','fresh extraction SHA256 '+digest)
    candidates=read(source/'hash64_links.json',[]) or []
    discoveries=[read(_project_path(Path(root)/'converted'/name),{}) for name in ('source_motion_discovery.json','player_motion_discovery.json')]
    for link in [edge for discovery in discoveries for edge in discovery.get('edges',[])]:
        node(link['source'],'source_resource');node(link['target'],'source_resource')
        edge(link['source'],link['target'],link['field'],
             'typed '+link['schema']+' field at '+str(link.get('offset','component array')))
    layer=read(_project_path(Path(root)/'converted/source_player_layer_discovery.json'),{})
    if layer.get('selection',{}).get('source_dispatch_resolved') and layer.get('selected_node'):
        reference=layer['reference'];table=reference['target'];clip=layer['selected_node']['clip']
        node(reference['component'],'component');node(table,'motion_layer_table');node(clip,'animation')
        edge(reference['component'],table,'player_layers','typed '+reference['schema']+' field at '+str(reference['offset']))
        for path in layer['selection']['paths']:
            ident=table+':dispatch:'+str(path['bank_row'])
            node(ident,'motion_dispatch','sprint bank row '+str(path['bank_row']))
            edge(table,ident,'source_dispatch','descriptor at '+str(path['dispatch_offset'])+' -> route '+str(path['route_index']))
            edge(ident,clip,'selected_sprint','group '+str(path['edge']['group'])+' / node '+str(path['node_offset'])+'; fixed source conditions; driver composition is an MC adapter')
    return dict(nodes=list(nodes.values()),edges=edges,candidate_count=len(candidates),
                candidate_note='扫描命中未作为已确认的动作绑定。',source=str(source))

def write_graph(root):
    graph=source_graph(root);write(_project_path(Path(root)/'resource_graph.json'),graph);return graph

def support(item, source_root=None):
    known=item.get('profile')=='mountaintop_classic'
    families=read(_project_path(Path(__file__)).parent/'families.json')['families']
    family=next((x for x in families if item.get('type') in x['subtypes']),None)
    capabilities=[dict(name='API 属性、原始槽位与 perk 池',state='ready',detail='按 hash 关联；不把描述当作已实现效果'),
        dict(name='模型、图集、关联音频导出',state='conditional',detail='需要本地资源；刚性 mesh 支持，多权重蒙皮明确报错'),
        dict(name='原版动作、运动层与手部绑定',state='conditional',detail='读取本武器动作表和玩家骨架生成 MC 配置；缺失分支单独报告'),
        dict(name='材质烘焙、准星、LabPBR',state='conditional',detail='裁剪 UV 后重排 2K 图集；准星按源字段和材质程序匹配；特殊材质保留缺口'),
        dict(name='音频事件与动画时间轴',state='conditional',detail='原始事件、时间标记和远近分支自动绑定；未知运行分支单独报告'),
        dict(name='Java 状态机与 MOD 安装',state='profile' if known else 'missing',detail='使用仓库已有山巅 Java 适配器' if known else '尚未生成此武器的状态配置及注册'),
        dict(name='perk 实际行为',state='review',detail='只显示按 inventory hash 找到的已实现行为；未知效果不自动冒充支持')]
    return dict(profile=item.get('profile'),family_candidate=family,can_rebuild=known and bool(source_root and _project_path(Path(source_root,'source/catalog.json')).exists()),
                capabilities=capabilities,complete_conversion_supported=known,
                note='原数据转换入口对所有武器类型开放；自动读取武器自身模型、骨骼、动作表和动画。完整玩家动作与玩法接入按实际产物报告。')
