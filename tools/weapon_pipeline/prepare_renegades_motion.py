"""Extract owned gun/body-sword action graphs and convert source geometry.

Discovery is intentionally separate from pose export. A successful extraction
does not enable PIPE-02 or assert that primary tracks are a complete animation.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import sys
import traceback

PROJECT = _project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0, str(_project_path(PROJECT / 'build/weapon-tools/python')))
from convert import convert_geometry
from source_gameplay import ensure_source
from player_motion import convert as discover_player,AbsentFirstPersonSkeleton


def prepare(root, powershell, identities=None):
    root = _project_path(Path(root))
    roster = json.loads((_project_path(root / 'roster.json')).read_text(encoding='utf-8'))
    result = dict(schema=1, complete_weapon_import=False, weapons=[])
    for weapon in roster['weapons']:
        identity = weapon['inventory_hash']
        if identities and identity not in identities:
            continue
        folder = _project_path(root / str(identity))
        row = dict(inventory_hash=identity, name=weapon['name'])
        result['weapons'].append(row)
        print('PREPARE', identity, weapon['english_name'], flush=True)
        try:
            destination = folder / 'converted'
            if not (destination / 'geometry_report.json').exists():
                destination.mkdir(exist_ok=True)
                convert_geometry(folder / 'source', destination, f'weapon_{identity}', model_scale=38.0)
                rig_path = destination / 'rig.json'
                rig = json.loads(rig_path.read_text(encoding='utf-8'))
                rig['world_units_per_metre'] = 38.0
                rig_path.write_text(json.dumps(rig, indent=2)+'\n', encoding='utf-8')
            row['geometry'] = json.loads((destination / 'geometry_report.json').read_text(encoding='utf-8'))
            ensure_source(folder, 'E:/SteamLibrary/steamapps/common/Destiny 2', 'D:/download/Charm_Latest', powershell)
            motion_source=folder/'source/player_motion'
            try:
                report = discover_player(folder, f'weapon_{identity}', None,
                    'E:/SteamLibrary/steamapps/common/Destiny 2', 'D:/download/Charm_Latest', powershell,
                    decode_clips=False, all_source_actions=True)
                row['motion_route']='first_person_gun'
            except AbsentFirstPersonSkeleton:
                # The body route independently checks weapon type 18 and the
                # explicit null source reference; other extraction failures
                # must never silently select a different skeleton.
                from prepare_renegades_sword import prepare as discover_sword
                report=discover_sword(folder,powershell)
                motion_source=folder/'source/body_motion'
                row['motion_route']='shared_body_sword'
            row['motion_discovery'] = report
            row['status'] = 'source_discovered_pose_export_pending'
            row['source_fingerprints'] = {
                p.relative_to(folder).as_posix(): hashlib.sha256(p.read_bytes()).hexdigest()
                for p in motion_source.rglob('*') if p.is_file()}
        except Exception as error:
            row.update(status='incomplete', error=f'{type(error).__name__}: {error}')
            traceback.print_exc()
        (_project_path(root / 'motion_preparation.json')).write_text(json.dumps(result, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')
        print('RESULT', identity, row['status'], row.get('error', ''), flush=True)
    return result


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('root', type=Path)
    parser.add_argument('--powershell', required=True)
    parser.add_argument('--ids', type=int, nargs='*')
    args = parser.parse_args()
    report = prepare(args.root, args.powershell, args.ids)
    if any(w['status'] == 'incomplete' for w in report['weapons']):
        raise SystemExit(1)
