"""Check the navigation deliverable and actual opt-in client run results."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import hashlib
import json
import zipfile

repo = _project_path(Path(__file__)).resolve().parents[2]
jar = _project_path(repo / 'build/libs/destiny2mod-1.0.0.jar')
build_log = _project_path(repo / 'build/armory-build.log')
client_log = _project_path(repo / 'build/armory-final-client.log')
assert 'BUILD SUCCESSFUL' in build_log.read_text(encoding='utf-8-sig')
text = client_log.read_text(encoding='utf-8-sig')
assert 'BUILD SUCCESSFUL' in text
assert '[MenuSmoke] FAIL' not in text and '[ArmorySmoke] FAIL' not in text
for marker in [
    '[MenuSmoke] PASS H/four tabs',
    '[MenuSmoke] PASS separate-process save reload',
    '[ArmorySmoke] PASS full reserve/vault/inventory exchange',
    '[ArmorySmoke] PASS character/header/skills',
    '[ArmorySmoke] PASS separate-process persistent reserve/vault',
]:
    assert marker in text, marker
regression_log=_project_path(repo/'build/armory-regression-client.log')
regression=regression_log.read_text(encoding='utf-8-sig')
assert 'BUILD SUCCESSFUL' in regression
assert '[ArmorySmoke] FAIL' not in regression and '[GhostWeaponSmoke] FAIL' not in regression
assert '[ArmorySmoke] PASS character/header/skills' in regression
assert '[ArmorySmoke] PASS separate-process persistent reserve/vault' in regression
assert regression.count('[GhostWeaponSmoke] PASS gun=')==5
required = [
    'client/gui/GuardianMenuSession', 'client/gui/GuardianInventoryScreen',
    'client/gui/GuardianRecordsScreen', 'client/gui/ArmorOverviewScreen',
    'client/gui/ArmoryScreen','client/gui/ArmoryClient','client/gui/GuardianGhostPreview',
    'menu/ArmoryService','menu/ArmoryPacket',
    'menu/GuardianMenuData', 'menu/GuardianMenuPacket', 'mixin/client/GuardianSlotAccessor',
]
with zipfile.ZipFile(jar) as archive:
    names = set(archive.namelist())
    for name in required:
        assert 'com/atlanticpho/destiny2mod/' + name + '.class' in names, name
    assert not any('/gametest/' in name.lower() for name in names)
    assert 'client.GuardianSlotAccessor' in json.loads(archive.read('destiny2mod.mixins.json'))['client']
report = dict(jar=str(jar), bytes=jar.stat().st_size,
              sha256=hashlib.sha256(jar.read_bytes()).hexdigest(),
              build_log=str(build_log.relative_to(repo)), client_log=str(client_log.relative_to(repo)),
              menu_client_pass=True, separate_process_reload_pass=True, ghost_redraw_regression_pass=True, armory_client_pass=True,
              armory_regression_log=str(regression_log.relative_to(repo)),
              game_tests_included=False, required_classes=required)
(_project_path(repo / 'docs/menu/build_verification.json')).write_text(json.dumps(report, indent=2) + '\n', encoding='utf-8')
print(json.dumps(report, indent=2))
