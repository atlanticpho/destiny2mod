"""Install the converted native action batch without changing artist projects.

Conflicting runtime files are refused. The installed index describes animation
availability separately from actual gameplay/native-event/FP acceptance.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import re
import shutil
from pathlib import Path
from collect_named_melee_actions import ROOT, ref, save


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--conversion',type=Path,required=True)
    ap.add_argument('--out',type=Path,required=True)
    a=ap.parse_args();out=a.out.resolve();out.mkdir(parents=True,exist_ok=False)
    index=json.loads(a.conversion.read_bytes())
    if index['failures'] or len(index['clips'])!=8:raise ValueError('Incomplete conversion batch')
    source=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeMeleeAnimations.java')
    java=source.read_text('utf8')
    target=_project_path(ROOT/'src/main/resources/assets/destiny2mod/guardian_animations')
    copied=[]
    for row in index['clips']:
        p=_project_path(Path(row['runtime']['path']));r=json.loads(p.read_bytes())
        if ref(p)!=row['runtime']:raise ValueError('Converted runtime changed')
        pattern=r'new Entry\('+str(row['inventory_hash'])+r'L,.*?"'+re.escape(row['name'])+r'",\w+,'+str(r['length_ticks'])+r'\)'
        if not re.search(pattern,java):raise ValueError('Server action profile/clip/duration differ: '+row['name'])
        dst=target/p.name
        if dst.exists() and dst.read_bytes()!=p.read_bytes():raise FileExistsError('Preserve edited runtime: '+str(dst))
        if not dst.exists():shutil.copyfile(p,dst)
        copied.append(dict(inventory_hash=row['inventory_hash'],skill=row['skill'],source_contract=row['source_contract'],runtime=ref(dst),duration_ticks=r['length_ticks'],
            integrated=True,gameplay_implemented=False,source_FP_TP_verified=False,native_event_time_verified=False,game_verified=False))
    code=[source,
        _project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/GuardianAbilities.java'),
        _project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/GuardianSkillSelection.java'),
        _project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/gui/GuardianSkillScreen.java'),
        _project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/AbilityClient.java'),
        _project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/GuardianActionClient.java'),
        _project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/animation/GuardianActionDefinitions.java'),
        _project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/network/GuardianActionPacket.java'),
        _project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/network/NetworkHandler.java')]
    record=dict(status='eight_native_actions_integrated_source_only',source_version='245048.26.10.05.2202.v500_live.main',tool=ref(__file__),conversion=ref(a.conversion),
        installed=copied,code=[ref(p) for p in code],blockbench=index['blockbench'],protocol='23',
        entry='GuardianAbilities.request -> NativeMeleeAnimations.request; K slot3 selects; C TAP/HOLD requests one action',
        synchronization='Server accepted cast identity/start/duration; tracking and self START, exact-owner STOP, lifecycle CLEAR; existing authority and PlayerAnimator skin/armor composition',
        adaptation=dict(duration='ceil((source frames-1)*20/30), MC/editor animation clock only',upper_body_only=True,root_motion=False,
            camera='Existing temporary-third-person body-cast adapter; native FP missing',energy_consumed=False,damage_created=False,projectile_created=False,source_events_bound=False),
        checks=dict(conversion_guards=True,base_project_preserved=True,profile_duration_resource_guard=True,
            compiled=False,packaged=False,Blockbench_executed=False,game_executed=False,multiplayer_executed=False,deployed=False),
        counts=dict(new_bound_clips=8,new_converted_clips=8,new_integrated_actions=8,new_gameplay_skills=0,new_native_FP_clips=0,new_game_verified=0,
            preserved_BB_animations=65,total_BB_animations=73),four_element_system_complete=False,
        gaps=['Eight animations only: damage/charge/projectile/status/passive and source gameplay event times remain unimplemented.',
            'Conditional primary only; independent auxiliary/full mixing/root, native view/phase and FP/weapon grip remain unverified.',
            'Batch source is uncompiled/unpackaged/unplayed; user requested one unified package/validation after all action integration.'])
    followup=a.conversion.resolve().parents[1]/'class_super_source/named_melee_action_routes.json'
    if followup.exists():
        extra=json.loads(followup.read_bytes())
        record['class_super_movement_source_followup']=dict(report=ref(followup),new_source_components_extracted=265,
            bounded_item_rows=len(extra['gaps']),additional_bound_routes=len(extra['routes']),
            boundary='No exact route in the bounded 34B1/364D/367D protocol; not a claim that these skills have no original animations.')
    save(out/'integration_record.json',record)
    print(json.dumps(dict(installed=len(copied),record=str(out/'integration_record.json'),compiled=False,game_verified=False)))


if __name__=='__main__':main()
