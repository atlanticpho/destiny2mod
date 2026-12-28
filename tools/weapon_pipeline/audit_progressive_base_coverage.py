"""Check source masks without treating excluded control groups as clip defaults."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import numpy as np
from source_motion import read,write
from source_ads_reference import load_reference
from complete_mountaintop_motion import control_matrices


def run():
    folder=_project_path(Path('build/ads-native-fire-20261006'));rows=[]
    for weapon in read(folder/'progressive-controls/summary.json')['weapons']:
        if weapon['status']!='original_control_curves_exported':continue
        reference=load_reference(weapon['root'])
        transform=None if not reference.requires_mapping else control_matrices(reference.target_base)@np.linalg.inv(control_matrices(reference.source_base))
        clips={c['tag']:c for c in weapon['clips']};checks=[]
        for plan in weapon['plans']:
            c=clips[plan['base_clip']];clip=read(c['path']);accepted=c['accepted_controls']
            common=len(transform) if transform is not None and plan['action'].startswith('iron_sight_') else 0
            missing={k:sorted(set(range(accepted))-set(v['control_indices'])) for k,v in clip['components'].items()}
            excluded=[dict(control=i,basis=transform[i].tolist(),max_distance_from_identity=float(np.max(abs(transform[i]-np.eye(4)))))
                      for i in range(accepted,common)]
            checks.append(dict(action=plan['action'],clip=c['tag'],accepted_controls=accepted,
                common_reference_controls=common,composition_mode=c['composition_mode'],
                missing_accepted_components=missing,excluded_common_basis=excluded,
                complete_accepted_components=not any(missing.values())))
        rows.append(dict(weapon=weapon['weapon'],checks=checks))
    result=dict(weapons=rows,all_accepted_base_components_complete=all(c['complete_accepted_components'] for w in rows for c in w['checks']),
        warning='Do not expand the clip accepted mask to common-reference width: excluded lanes can retain an earlier HIP contribution. Mapping the original default requires proving the final lane still equals the source default.')
    write(folder/'progressive-base-coverage.json',result);return result


if __name__=='__main__':print(run()['all_accepted_base_components_complete'])
