"""Owned recoil inputs and versioned Minecraft aim adapters.

Source-backed weapons use the recovered radial shot/target-return solver with
an explicit Minecraft state bridge. This does not execute the original camera
input VM or unresolved script spring events. Endpoints are signed radians.
"""
import math
from source_motion import read, write, sha
from pathlib import Path

DIRECTIONS = {f'recoil_{axis}_{end}': f'recoil_dir_{end}_{axis}_column'
              for axis in ('pitch', 'yaw') for end in ('min', 'max')}


def apply(report, data, item=None, *, root=None):
    data.pop('source_recoil',None)
    if item is not None and (report.get('inventory_hash')!=item['hash']
            or data.get('source_inventory_hash',item['hash'])!=item['hash']):
        raise ValueError('Recoil inventory ownership mismatch')
    group = report.get('selected_group')
    owners = [(o,g) for o in report.get('owners',[]) for g in o['groups'] if group and g['hash']==group]
    stats = data.get('source_perk_stats')
    if len(owners)!=1:
        return {'status':'unresolved', 'reason':'No unique owned group and investment curves'}
    owner,g = owners[0]
    curves = {};program=None
    if g.get('program'):
        from source_recoil_program import resolve
        try:program=resolve(owner,g)
        except ValueError as error:return dict(status='unresolved',reason=str(error))
        curves.update(program['curves'])
    for key,column in ([] if program else DIRECTIONS.items()):
        tables=[t for t in g['tables'] if column in t['columns']]
        if len(tables)!=1:return {'status':'unresolved','reason':'Missing owned '+column}
        t=tables[0];values=[r[t['columns'].index(column)] for r in t['rows']]
        if t.get('interpolation')!='linear' or len(values)<2 or t['maximum']<=t['minimum'] or not all(math.isfinite(x) for x in values):
            raise ValueError('Unsupported recoil curve '+column)
        curves[key]=dict(stat='2715839340',minimum=t['minimum'],maximum=t['maximum'],values=values)
    if item is not None:
        from source_perk_stats import compile_stats
        stats=compile_stats(item,report,{**(stats or {}).get('curves',{}),**curves})
    elif stats:
        import copy
        stats=copy.deepcopy(stats);stats['curves'].update(curves)
    if not stats or 'recoil' not in stats['curves']:return {'status':'unresolved','reason':'Missing owned stability scale'}
    data['source_perk_stats']=stats
    profile=dict(schema=1,adapter='mc_angular_impulse_v1',units='radians',
        source=dict(component=owner['tag'],sha256=owner['sha256'],group=group),
        native_solver_verified=False,
        policy='Uniform sample of signed direction endpoints times stability; additive player rotation after shot dispatch. No model-animation scaling, automatic return or radial spring approximation.')
    if program:
        profile['extra_scale_curves']=program['extra_scale_curves']
        profile['program_binding']=program
        from source_recoil_parameters import resolve as resolve_parameters
        try:
            parameters=resolve_parameters(owner,g)
            if root is not None:
                from source_recoil_parameters import bind_scope,bind_state_resources
                bind_scope(parameters,root)
                bind_state_resources(parameters,root)
            profile['decoded_angular_parameters']=parameters
            if root is not None:
                from source_recoil_runtime import compile_motion
                try:
                    profile['angular_motion']=compile_motion(parameters,stats['curves'])
                    profile['adapter']='source_angular_motion_mc_v2'
                    profile['policy']='Four source provider programs and radial shot deltas feed the explicit MC per-shot aim adapter. Recovering presentation offsets never subtract from accumulated player aim. Original camera/input VM, second selector semantics and script spring events are not claimed restored.'
                except ValueError as error:
                    profile['angular_motion_binding']=dict(status='unresolved',reason=str(error))
        except ValueError as error:
            profile['decoded_angular_parameters']=dict(status='unresolved',reason=str(error),runtime_installed=False)
    data['source_recoil']=profile
    return dict(status='installed',**profile)


def resolve_source_root(row,item,workbenches):
    if row.get('root'):return Path(row['root'])
    inventory_hash=item.get('hash',item.get('inventory_hash'))
    if inventory_hash is None:return None
    candidates=[]
    for workbench in workbenches:
        folder=Path(workbench)/str(inventory_hash)
        latest=folder/'latest.json'
        if not latest.exists():continue
        entry=read(latest)
        if entry.get('id')!=row['weapon']:continue
        root=Path(entry['root']).resolve()
        if not root.is_relative_to((folder/'runs').resolve()):
            raise ValueError('Source run outside owned inventory folder')
        normalized=read(folder/'api_inventory.json')
        if normalized.get('hash')!=inventory_hash:
            raise ValueError('Source run inventory ownership mismatch')
        if root.is_dir() and root not in candidates:candidates.append(root)
    if len(candidates)>1:raise ValueError('Ambiguous owned source runs')
    return candidates[0] if candidates else None


def refresh(resources,index,output,reports=None):
    assets=resources/'assets/destiny2_gunpack';changes={};rows=[]
    inventory=read(index)
    workbenches={Path(row['root']).parent.parent.parent for row in inventory
                 if row.get('root') and Path(row['root']).parent.name=='runs'}
    for row in inventory:
        slug=row['weapon'];item=read(assets/'native'/f'{slug}_inventory.json')
        root=resolve_source_root(row,item,workbenches)
        if root is None:
            rows.append(dict(weapon=slug,status='unresolved',reason='No source gameplay report'));continue
        if 'hash' not in item:
            # Early exports stored the manifest envelope. Use the same item's
            # normalized inventory, never another weapon or a rarity template.
            normalized=read(root.parent.parent/'api_inventory.json')
            if normalized['hash']!=item.get('inventory_hash'):raise ValueError('Legacy inventory ownership mismatch')
            item=normalized
        path=reports/f'{slug}.json' if reports else None
        if path and path.exists():report=read(path)
        else:
            from source_gameplay import inspect
            report=inspect(root,item,recoil_only=True)
        for owner in report.get('owners',[]):
            if sha((root/'source/raw'/(owner['tag']+'.bin')).read_bytes())!=owner['sha256']:
                raise ValueError('Recoil owner source hash mismatch')
        write(output/'source_reports'/f'{slug}.json',report)
        results=[]
        for p in (assets/'data/guns'/f'{slug}_data.json',resources/'data/destiny2_gunpack/data/guns'/f'{slug}_data.json',root/'converted/first_person/data/guns'/f'{slug}_data.json'):
            if not p.exists():continue
            data=read(p)
            if not data.get('source_perk_stats'):
                from source_perk_stats import compile_stats
                compiled=compile_stats(item,report)
                if compiled:data['source_perk_stats']=compiled
            result=apply(report,data,item,root=root);results.append(result)
            if result['status']=='installed':changes[p]=data
        if not results:raise ValueError('Missing installed gun data '+slug)
        if any(r['status']!=results[0]['status'] for r in results):raise ValueError('Installed/cache recoil mismatch '+slug)
        rows.append(dict(weapon=slug,**results[0]))
    backups=[]
    for i,p in enumerate(changes):
        backup=output/'before'/f'{i:04d}.json'
        if backup.exists():raise ValueError('Use a new output directory')
        backup.parent.mkdir(parents=True,exist_ok=True);backup.write_bytes(p.read_bytes())
        backups.append(dict(path=str(p),backup=str(backup),sha256=sha(p.read_bytes())))
    write(output/'backups.json',backups)
    for p,data in changes.items():write(p,data)
    result=dict(weapons=rows,files=len(changes));write(output/'report.json',result)
    print({status:sum(r['status']==status for r in rows) for status in ('installed','unresolved')})


if __name__=='__main__':
    import argparse
    p=argparse.ArgumentParser(description=__doc__)
    for arg in ('resources','index','output'):p.add_argument('--'+arg,type=Path,required=True)
    p.add_argument('--reports',type=Path)
    a=p.parse_args();refresh(a.resources,a.index,a.output,a.reports)
