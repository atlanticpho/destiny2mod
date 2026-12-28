"""Export current authored target HUD nodes/keys; MC projection/clock are explicit adapters."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from pathlib import Path
import shutil

from audit_eyes_hud_layout_current import run as audit
from source_motion import read,write,sha

TYPES={'25F1927B47637F25':'root','00000000AE7E6D99':'container',
       '00000000C332E44F':'progress','00000000FA639150':'rotation',
       '725AD1D887A7707B':'layout','000000007D1BD221':'image'}
PORTS={0x205:'opacity',0x206:'x',0x207:'y',0x208:'width',0x209:'height',
       0x20c:'color',0x600:'desired_width',0x601:'desired_height',0x605:'rotation'}
TRACKS={'000000002EDF31FA':'color','00000000B4AD3452':'width',
        '0000000070037E22':'height','00000000E8D34C93':'opacity'}


def export(root,source,destination,out):
    proof=audit(root,source,out)
    layout=read(out.with_name('marker-layout-decoded.json'))
    parents={r['node']:r['parent'] or 0 for r in proof['hierarchy']['nodes']}
    nodes=[]
    for n in layout['nodes']:
        kind=TYPES[n['type_hash']];values={}
        for a in layout['assignments']:
            if a['node']!=n['node'] or a['path']:continue
            port=a['port'];value=a['value']
            if port in PORTS and value['kind'] in ('float','float4'):
                name=PORTS[port]
                if kind=='rotation' and port in (0x600,0x601):name={0x600:'pivot_x',0x601:'pivot_y'}[port]
                values[name]=value['value']
        nodes.append(dict(id=n['node'],parent=parents[n['node']],kind=kind,**values))
    animations=[]
    for g in layout['animation_tracks']['groups']:
        for n in g['nodes']:
            for t in n['tracks']:
                if t['property_key'] not in TRACKS:raise ValueError('Unbound source animation property')
                animations.append(dict(name=g['name_hash'],node=n['node'],property=TRACKS[t['property_key']],
                    duration=t['duration_word'],node_duration=n['duration_word'],flags=t['flags_raw'],
                    keys=[dict(time_word=k['time_word'],curve=k['reference'],
                               value=k['value']['value'] if isinstance(k['value']['value'],list) else [k['value']['value']]) for k in t['keys']]))
    curves={r['tag']:r['expression'] for r in read(out.with_name('marker-animation-curves.json'))}
    onscreen={r['target']['node'] for r in layout['connections'] if r['source']['port']==0x818 and r['converter'] and r['converter']['operation']=='not'}
    offscreen={r['target']['node'] for r in layout['connections'] if r['source']['port']==0x818 and r['converter'] is None}
    rotations={r['value']['node'] for r in layout['assignments'] if r['node']==1 and r['port']==0x842}
    if len(onscreen)!=1 or len(offscreen)!=1 or len(rotations)!=1:raise ValueError('Ambiguous original target branches')
    result=dict(schema=1,layout_key='77E00439',source_tag='80A9F124',style=32,
        source_sha256=proof['layout']['sha256'],source_version=proof['current_source'],
        texture='destiny2mod:textures/native_hud/80a9f496.png',nodes=nodes,animations=animations,curves=curves,
        on_screen_node=onscreen.pop(),off_screen_node=offscreen.pop(),off_screen_rotation=rotations.pop(),
        original_assignments=layout['assignments'],original_connections=layout['connections'],
        adapters=dict(projection='minecraft active world view/projection; target bounding-box centre',
            layout='minecraft normalized HUD adapter; original nodes/rectangles, rotation pivots and dimensions',
            clock='minecraft game clock, 1000 units/second; ordered time_words accumulate as segment durations',
            offscreen='minecraft viewport clamp and bearing; original alternate node branch',
            native_full_layout_verified=False,native_animation_scheduler_verified=False,
            original_curves_verified=True,original_manual_fraction_verified=True))
    destination=_project_path(Path(destination))
    write(destination/'assets/destiny2mod/native_hud/77e00439.json',result)
    texture=destination/'assets/destiny2mod/textures/native_hud/80a9f496.png'
    texture.parent.mkdir(parents=True,exist_ok=True)
    shutil.copyfile(_project_path(Path(source))/'textures/80A9F496.png',texture)
    write(out.with_name('export-receipt.json'),dict(source=proof['current_source'],
        profile_sha256=sha((destination/'assets/destiny2mod/native_hud/77e00439.json').read_bytes()),
        texture_sha256=sha(texture.read_bytes()),nodes=len(nodes),tracks=len(animations),actual_client=False))
    return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--root',type=Path,default=_project_path(Path('build/ntte-current-20261010')))
    p.add_argument('--source',type=Path,default=_project_path(Path('build/ntte-eyes-followup-20261010/hud')))
    p.add_argument('--destination',type=Path,default=_project_path(Path('src/main/resources')))
    p.add_argument('--out',type=Path,default=_project_path(Path('build/weapon-delivery-20261010-followup/hud/current-hud-layout.json')))
    a=p.parse_args();r=export(a.root,a.source,a.destination,a.out)
    print('CURRENT_TARGET_HUD_EXPORTED',len(r['nodes']),len(r['animations']))
