"""Own each magazine's native feed/ready fractions through its content row.

The current 70CB50 mode-2 consumer writes separate +198/+1A8/+1A0
deadlines. These are content parameters, not percentages chosen by this tool.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import math
import struct
from source_motion import read, write, sha, content_group_inputs, component_body, u32


def compile_completion(root, item):
    root = _project_path(Path(root))
    catalog = read(_project_path(root/'source/catalog.json'))['items']
    if len(catalog) != 1 or catalog[0]['inventory_hash'] != item['hash']:
        raise ValueError('Reload content inventory ownership mismatch')
    bound = content_group_inputs(_project_path(root/'source'), catalog[0])
    if bound['status'] == 'no_matching_row':
        # 950950 retains index -1 when no typed array row matches; 951120
        # then returns this same owned component's embedded +70 default.
        # This is an original fallback, never another weapon's template.
        owners=[]
        for tag in catalog[0]['resources']:
            raw=(_project_path(root/'source/raw'/f'{tag}.bin')).read_bytes()
            body,schema=component_body(raw)
            if schema==0x80802cf4:
                owners.append(dict(status='decoded',component=tag,row_offset=body+0x70,
                    content_group=catalog[0]['content_group'],selection='native_embedded_default',
                    row_content_group=f'{u32(raw,body+0x80):08X}'))
        if len(owners)==1:
            bound=owners[0]
    if bound['status'] != 'decoded':
        raise ValueError('Missing unique native reload content row')
    raw = (_project_path(root/'source/raw'/f"{bound['component']}.bin")).read_bytes()
    offset = bound['row_offset']
    values = [struct.unpack_from('<f', raw, offset+k)[0] for k in (0x1c0, 0x1c8, 0x1cc)]
    if any(not math.isfinite(v) or not 0 <= v <= 1 for v in values):
        raise ValueError('Invalid native reload fraction')
    return dict(schema=1, inventory_hash=item['hash'], component=bound['component'],
                sha256=sha(raw), content_group=f"{int(bound['content_group'], 16):08X}", row_offset=offset,
                feed_fraction=values[0], ready_fraction=values[1], other_fraction=values[2],
                selection=bound.get('selection','matching_content_group_row'),
                row_content_group=bound.get('row_content_group',f"{int(bound['content_group'], 16):08X}"),
                feed_offset=offset+0x1c0, ready_offset=offset+0x1c8, other_offset=offset+0x1cc,
                native=dict(activation='017D1F60 -> 002340F0 -> 0070B300 -> 0070CB50',
                    source_clip_rate='017D21E2 -> 000B37A0: source_clip_seconds / full_duration',
                    feed='0070CF0A -> 0094EA10; 0070CFC6 writes runtime+198',
                    ready='0070CEA6 -> 0094F740; 0070D17A writes runtime+1A8',
                    gate='0070B4E0 / 017F1310 check runtime+1B0,+1A8,+198',
                    after_feed='0070BE6A..0070BEA8: runtime+1B0=max(runtime+1B0,runtime+1A8)',
                    full='0070CF85 writes runtime+1A0',
                    other='0094F3C0 -> runtime+1B8; retained without relabelling as fire readiness'),
                adapter='ceil independent source deadlines to MC ticks; visual tail may be interrupted after readiness')


def install(repo, workbench, output):
    """Update current owned magazine resources; never use an old export path.

    Existing timing SHA selects a matching retained current source. Multiple
    retained runs must yield the identical owned contract before installation.
    """
    from source_reload_timing import compile_curve_slots
    from source_gameplay import inspect
    repo, workbench, output = map(Path, (repo, workbench, output))
    rows = []
    for path in sorted((_project_path(repo/'src/main/resources/data/destiny2_gunpack/data/guns')).glob('*_data.json')):
        data = read(path)
        ident = data.get('source_inventory_hash')
        if not ident or data.get('segmented_reload') or (data.get('charge_trigger') or {}).get('kind') == 'bow':
            continue
        if data.get('ammo_profile') == 'bow' or data.get('weapon_type') == 'bow' or data.get('reload', {}).get('feed', {}).get('empty', 0) <= 0:
            continue
        matches = []
        for root in sorted((workbench/str(ident)/'runs').glob('*')):
            if not (_project_path(root/'source/catalog.json')).is_file() or not (_project_path(root/'api_inventory.json')).is_file():
                continue
            item = read(_project_path(root/'api_inventory.json'))
            timing = data.get('source_reload_timing')
            if timing:
                p = _project_path(root/'source/raw'/f"{timing['source']['component']}.bin")
                if not p.exists() or sha(p.read_bytes()) != timing['source']['sha256']:
                    continue
            try:
                contract = compile_completion(root, item)
            except (FileNotFoundError, ValueError):
                continue
            matches.append((root, contract))
        if not matches:
            rows.append(dict(gun=path.stem, installed=False, reason='no matching retained current source'))
            continue
        if any(c != matches[0][1] for _, c in matches):
            raise ValueError('Multiple native reload revisions require selection: '+path.stem)
        root, contract = matches[0]
        timing = data.get('source_reload_timing')
        if timing is None:
            item = read(_project_path(root/'api_inventory.json'))
            timing = compile_curve_slots(item, inspect(root, item))
            # Replace a formerly clip-derived default with the actual initial
            # investment output before applying instance/perk ratios.
            initial = timing['base']+sum(s['values'][s['initial']] for s in timing['slots'])
            at = max(0, min(1, (initial-timing['minimum'])/(timing['maximum']-timing['minimum'])))
            for kind in ('empty', 'tactical'):
                curve=timing[kind]; pos=at*(len(curve)-1); lo=int(pos); hi=min(lo+1,len(curve)-1)
                data['reload']['feed'][kind]=curve[lo]+(curve[hi]-curve[lo])*(pos-lo)
                data['reload']['cooldown'][kind]=data['reload']['feed'][kind]
        timing['completion']=contract
        timing['policy']='native full duration; independent content feed/ready; source clip retimed to full duration'
        data['source_reload_timing']=timing
        destinations=[path, _project_path(repo/'src/main/resources/assets/destiny2_gunpack/data/guns'/path.name)]
        for run, _ in matches:
            destinations.extend([run/'converted/first_person/data/guns'/path.name,
                                 run/'converted/data/guns'/path.name])
        for destination in destinations:
            if not destination.exists():
                continue
            current=read(destination)
            if current.get('source_inventory_hash') != ident:
                raise ValueError('Reload destination identity changed')
            current['source_reload_timing']=timing
            current['reload']=data['reload']
            write(destination,current)
        rows.append(dict(gun=path.stem, installed=True, source_root=str(root), completion=contract,
                         default_seconds=data['reload']['feed']))
    result=dict(schema=1,weapons=rows,installed=sum(r['installed'] for r in rows))
    write(output/'installation.json',result)
    return result


if __name__ == '__main__':
    import argparse, json
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--repo',type=Path,default=_project_path(Path('.')))
    p.add_argument('--workbench',type=Path,default=_project_path(Path('E:/A1/weapons/workbench')))
    p.add_argument('--output',type=Path,default=_project_path(Path('build/reload-feed-next-20261009')))
    args=p.parse_args(); result=install(args.repo,args.workbench,args.output)
    print(json.dumps(dict(installed=result['installed'],report=str(args.output/'installation.json'))))
