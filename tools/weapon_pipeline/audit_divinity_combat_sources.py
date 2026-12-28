"""Verify latest cached Divinity rule records and raw plug identities.

Clarity is a published gameplay observation. Inventory-to-sandbox references
are original metadata; neither proves executable dispatch or original FX.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
from source_gameplay_plugs import inspect
from source_motion import read, write


def audit(root, clarity, out):
    root=_project_path(Path(root));clarity=_project_path(Path(clarity))
    payload=clarity.read_bytes();digest=hashlib.sha256(payload).hexdigest()
    if digest!='34b75650581f55e474530540af6a43af844279447d123016ca3d7eed2715e415':
        raise ValueError('Expected the latest verified 2026-10-07 complete Clarity snapshot')
    records=json.loads(payload)
    selected={key:records[str(key)] for key in (1797707170,1185480639)}
    if any(row['itemHash']!=4103414242 for row in selected.values()):raise ValueError('Wrong weapon identity')
    native=inspect(root,read(_project_path(root/'api_inventory.json')))
    native['plugs']=[row for row in native['plugs'] if row['inventory_hash'] in selected]
    if len(native['plugs'])!=2 or any(not row['perks'] for row in native['plugs']):raise ValueError('Native selected intrinsic/trait identity missing')
    result=dict(schema=1,inventory_hash=4103414242,source_run=str(root.resolve()),
        original_inventory_to_sandbox_identity=native,
        published_rules=dict(commit='5d5b7e31685a851d9cd5e04634193876c61bb5c9',commit_time='2026-10-07T21:07:28Z',
            sha256=digest,count=len(records),records=selected,
            url='https://raw.githubusercontent.com/Database-Clarity/Live-Clarity-Database/5d5b7e31685a851d9cd5e04634193876c61bb5c9/descriptions/clarity.json'),
        official_context=[dict(date='2026-06-09',url='https://www.bungie.net/7/en/News/Article/destiny_update_9_7_0',
            change='Penance +20%; general activation 4->3s; PvE buildup 14->10 shots. Post-patch observed absolute damage is not multiplied again.'),
            dict(date='2026-07-07',url='https://www.bungie.net/7/en/News/Article/destiny_2_update_9_7_0_3',
            change='Insurrection Prime encounter blocks Divinity and cage damage; that encounter/entity is absent in this MOD. Existing host damage immunity still applies.')],
        conflict_policy='Preserve later observed explicit 3.75s first / 3s repeat distinction; official general 3s statement does not silently erase it.',
        rules=dict(pve_hits=10,pvp_hits=5,maximum_buildup_hit_gap_seconds=.15,cage_linger_seconds=1.25,
            all_source_damage_scale=1.15,divinity_damage_scale=1.30,penance_first_seconds=3.75,
            penance_repeat_seconds=3,penance_pve_source_damage=1060,penance_pvp_source_damage=520),
        mc_adapters=['Server game ticks round source timing to 3/25/75/60 ticks; actual accepted-hit cadence is Minecraft gun cadence.',
            'Procedural 0.7-block-radius sphere at the real host bounding-box center; entity target-id/deadline/pulse use vanilla synced data.',
            'Sphere precision uses the original shot target damage profile exactly once; no precision is inferred for ordinary host body damage.',
            'Penance source damage uses existing MOD rarity conversion once.'],
        native_executable_dispatch_recovered=False,native_weakpoint_mesh_material_particle_dispatch_recovered=False,
        original_prism_input_9F03B41A_bound=False,native_champion_overload_entity_supported=False)
    write(out,result);print('verified latest Clarity and two original selected plug identities');return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root');p.add_argument('--clarity',default='build/perk-completion-20261008/clarity.json');p.add_argument('--output',required=True)
    a=p.parse_args();audit(a.root,a.clarity,a.output)
