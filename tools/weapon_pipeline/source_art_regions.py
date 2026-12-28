"""One selected source entity set for geometry, optics and cached conversion data.

Scope-index interpretation is an MC import adapter. It has not been executed
against the original client. Other variable regions remain explicit blockers.
"""
import argparse
import copy
import json
import re
import subprocess
from pathlib import Path

MESH = re.compile(r'^mesh_([0-9a-fA-F]{8})_')
ZOOM_STAT = 3555269338
ARROW_ART_STAT = 3291498659


def initial_arrow_art_adapter(root, region):
    """Explicit MC selection, not a decoded native ArtRegion dispatcher.

    An equipped source placeholder-4 value of one selects the second authored
    arrow alternative. Missing, conditional, conflicting or other values stay
    unresolved. Original catalog/model files are never rewritten by this rule.
    """
    path=Path(root)/'api_inventory.json'
    if region['selector']!=5 or region['selected_index'] is not None or not path.exists():return None
    item=read(path)
    if item.get('type')!=31:return None
    inputs=[]
    for socket in item.get('sockets',[]):
        initial=socket.get('initial')
        plugs=[p for p in socket.get('plugs',[]) if isinstance(p,dict) and p.get('hash')==initial]
        if len(plugs)!=1:continue
        for stat in plugs[0].get('stats',[]):
            if stat.get('statTypeHash')==ARROW_ART_STAT and not stat.get('isConditionallyActive',False):
                inputs.append(dict(socket=socket['index'],plug=initial,stat_hash=ARROW_ART_STAT,value=stat['value']))
    if len(inputs)!=1 or type(inputs[0]['value']) is not int or inputs[0]['value']!=1:return None
    options=region['alternatives'];index=inputs[0]['value']
    if index>=len(options) or not options[index].get('entity'):return None
    return dict(selector=5,selected_index=index,selected_entity=options[index]['entity'],
        selected_assignment=options[index].get('assignment'),source=inputs[0],native_execution_verified=False,
        policy='MC arrow art adapter uses the equipped original placeholder-4 value 1 as source alternative index; native dispatcher and runtime perk appearance switching remain unimplemented')


def default_zoom(item):
    """Add the initial equipped plugs once; API Zoom uses additive aggregation.

    Definition stats do not include these socket contributions. Conditional perk
    effects remain runtime work and are not folded into an unconditional zoom.
    """
    base=[s['value'] for s in item.get('investment_stats',[]) if s['statTypeHash']==ZOOM_STAT]
    if len(base)>1:raise ValueError('Ambiguous base Zoom stat')
    base=base[0] if base else next((s['value'] for s in item.get('stats',[]) if s['hash']==ZOOM_STAT),10)
    inputs=[]
    for socket in item.get('sockets',[]):
        initial=socket.get('initial')
        if not initial:continue
        plugs=[p for p in socket.get('plugs',[]) if isinstance(p,dict) and p['hash']==initial]
        if len(plugs)!=1:raise ValueError('Initial plug metadata missing or ambiguous')
        for stat in plugs[0].get('stats',[]):
            if stat['statTypeHash']==ZOOM_STAT and not stat.get('isConditionallyActive',False):
                inputs.append(dict(socket=socket['index'],plug=initial,value=stat['value']))
    return dict(base=base,initial_plugs=inputs,value=base+sum(x['value'] for x in inputs))


def zoom_profile(item):
    """Keep source socket alternatives for per-stack zoom, without baking twice."""
    from perk_pools import compile_pool
    bindings={b['socket']:b['column'] for b in compile_pool(item,[])[2]}
    slots=[]
    for socket in item.get('sockets',[]):
        values={str(p['hash']):sum(s['value'] for s in p.get('stats',[])
            if s['statTypeHash']==ZOOM_STAT and not s.get('isConditionallyActive',False))
            for p in socket.get('plugs',[])}
        if not any(values.values()):continue
        initial=str(socket['initial'])
        if initial not in values:raise ValueError('Missing initial Zoom plug')
        slots.append(dict(column=bindings[socket['index']],initial=initial,values=values))
    return dict(base=default_zoom(item)['base'],divisor=10,slots=slots)


def read(path):
    return json.loads(Path(path).read_text(encoding='utf-8-sig'))


def selection(root):
    path = Path(root)/'source/catalog.json'
    if not path.exists():
        return None
    item = read(path)['items'][0]
    art = item.get('art_regions')
    if not art:
        return None
    expected = set()
    for region in art['regions']:
        options = region['alternatives']; index = region['selected_index']
        if [r['position'] for r in options] != list(range(len(options))):
            raise ValueError('Non-contiguous art region alternatives')
        if index is not None and (type(index) is not int or not 0 <= index < len(options)):
            raise ValueError('Art region selector outside source array')
        expected.update(r['entity'] for r in options if r['entity'] and (index is None or r['position'] == index))
    if expected != set(item['entities']):
        raise ValueError('Catalog entities disagree with source art selection')
    metadata=copy.deepcopy(art);adapters=[]
    for region in metadata['regions']:
        adapter=initial_arrow_art_adapter(root,region)
        if adapter is None:continue
        adapters.append(adapter);region['selected_index']=adapter['selected_index']
    if adapters:
        expected={r['entity'] for region in metadata['regions'] for r in region['alternatives']
                  if r['entity'] and (region['selected_index'] is None or r['position']==region['selected_index'])}
        metadata['unresolved_regions']=[s for s in metadata.get('unresolved_regions',[]) if s not in {a['selector'] for a in adapters}]
        metadata['mc_adapters']=adapters
    return dict(selected=expected, all=set(item['all_entities']), metadata=metadata)


def selected_charts(root, charts):
    state = selection(root)
    return charts if state is None else [c for c in charts if c['entity'] in state['selected']]


def filter_geometry(doc, state):
    result = copy.deepcopy(doc); removed = []
    if state is None:
        return result, removed
    for geo in result['minecraft:geometry']:
        for bone in geo['bones']:
            match = MESH.match(bone['name'])
            if not match or not bone.get('poly_mesh'):
                continue
            entity = match[1].upper()
            if entity not in state['all']:
                raise ValueError('Geometry entity absent from source arrangement: '+entity)
            if entity not in state['selected']:
                # Keep transform/parent bones; animations may refer to them.
                del bone['poly_mesh']; removed.append(bone['name'])
                for field in ('source_part', 'source_part_flags'):
                    bone.pop(field, None)
    return result, removed


def apply_file(root, path):
    path = Path(path);state = selection(root)
    if state is None:return dict(status='legacy_catalog_without_regions', removed=[])
    original=path.read_bytes();doc,removed=filter_geometry(read(path),state)
    if removed:
        backup=Path(root)/'art_region_backups'/path.parent.name/path.name
        backup.parent.mkdir(parents=True,exist_ok=True)
        if not backup.exists():backup.write_bytes(original)
        path.write_text(json.dumps(doc,ensure_ascii=False,separators=(',',':'))+'\n',encoding='utf-8')
    return dict(removed=removed, selected_entities=sorted(state['selected']),mc_adapters=state['metadata'].get('mc_adapters',[]),
                unresolved_regions=state['metadata']['unresolved_regions'], native_execution_verified=False)


def ensure_source(root,game,charm,powershell):
    root=Path(root);catalog=root/'source/catalog.json';item=read(catalog)['items'][0]
    if 'art_regions' not in item:
        subprocess.run([powershell,'-NoProfile','-File',str(Path(__file__).with_name('charm_bridge.ps1')),
            '-Action','catalog','-InventoryHash',str(item['inventory_hash']),'-OutputDirectory',str(root/'source'),
            '-GameDirectory',game,'-CharmDirectory',charm],check=True)
    selection(root)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path)
    for key in ('game','charm','powershell'):p.add_argument('--'+key,required=True)
    a=p.parse_args();ensure_source(a.root,a.game,a.charm,a.powershell)
    print('SOURCE_ART_REGIONS_READY')
