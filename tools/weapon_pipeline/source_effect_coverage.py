"""Account for every typed shot particle, including nodes skipped by names.

Resource coverage is deliberately separate from visual/native-engine parity.
This audit never chooses emitters from screenshots or installs unknown shaders.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
from source_motion import read, write, u32, sha
from source_fire_effects import view_ancestry
from particle_curves import decode


def build(root):
    root=_project_path(Path(root));folder=_project_path(root/'source/fire_effects');converted=_project_path(root/'converted')
    inventory=read(converted/'source_fire_effects.json')
    flash=read(converted/'source_muzzle_flash.json') if (converted/'source_muzzle_flash.json').exists() else {}
    world=read(converted/'source_world_effects.json') if (converted/'source_world_effects.json').exists() else {}
    groups={n['index']:n for n in inventory['nodes'] if n['group']=='group'}
    admitted={l['node'] for l in flash.get('layers',[])+world.get('smoke',[])+world.get('casings',[])}
    conditional={l['node']:dict(channel=l['gain_channel'],binding=l.get('gain_binding'),default='disabled')
                 for l in flash.get('layers',[]) if l.get('gain_channel')}
    omitted={l['node']:l['reason'] for l in flash.get('omitted',[])+world.get('omitted',[])}
    excluded={l['node']:l['reason'] for l in flash.get('excluded',[])}
    rows=[]
    for node in inventory['nodes']:
        if not node.get('particles'):continue
        row=dict(node=node['index'],name_hash=node['name_hash'],particles=node['particles'],
                 status='converted' if node['index'] in admitted else 'excluded' if node['index'] in excluded else 'missing')
        try:row['view'],parents=view_ancestry(node,groups);row['group_path']=[p['index'] for p in parents]
        except ValueError as error:row['view_error']=str(error)
        if row['status']!='converted':row['reason']=excluded.get(node['index'],omitted.get(node['index'],'No converter claimed this node'))
        resources=[]
        for tag in node['particles']:
            resource=dict(particle=tag)
            try:
                raw=(folder/'raw'/f'{tag}.bin').read_bytes()
                resource['material']=material=f'{u32(raw,24):08X}'
                resource['program']=program=f'{u32(raw,0):08X}'
                resource['gpu']={s:sha((folder/'materials'/f'{material}_{s}.bin').read_bytes()) for s in ('Pixel','Vertex')}
                decoded=decode((folder/'raw'/f'{program}.bin').read_bytes())
                resource['curve_decode']='supported';resource['program_sha256']=decoded['source_sha256']
            except (ValueError,FileNotFoundError) as error:resource['decode_error']=str(error)
            resources.append(resource)
        row['resources']=resources;rows.append(row)
        if node['index'] in conditional:row['external_runtime_input']=conditional[node['index']]
    result=dict(schema=1,source_sequence=inventory['component'],nodes=rows,
                by_view={view:{status:sum(r.get('view')==view and r['status']==status for r in rows)
                              for status in ('converted','missing','excluded')} for view in ('first','third')},
                native_sequence_execution=False,visual_acceptance=False,
                external_gameplay_input_nodes=sorted(conditional),
                note='Converted means resources installed in an MC adapter, not full native emitter/scene parity')
    write(converted/'source_effect_coverage.json',result)
    return result
