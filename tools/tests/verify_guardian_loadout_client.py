"""Verify a completed real GUI/network/save-rejoin receipt and retain its scope."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path


def digest(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--receipt', type=Path, required=True)
    parser.add_argument('--log', type=Path, required=True)
    parser.add_argument('--output', type=Path, required=True)
    args = parser.parse_args()
    root = _project_path(Path(__file__)).resolve().parents[2]
    receipt = json.loads(args.receipt.read_text('utf-8'))
    game = args.receipt.resolve().parent.parent

    def require(value, message):
        if not value:
            raise ValueError(message)

    require(game == _project_path(root / 'build/guardian-loadout-client-smoke'), 'Receipt is outside the isolated game directory')
    if receipt.get('mode') == 'character_visual':
        from PIL import Image
        log = args.log.read_text('utf-8', errors='replace')
        expected = {'k-arc': 'ARC', 'k-element-options': 'ARC', 'prismatic-equipped': 'PRISMATIC'}
        gear = receipt['server_equipment']
        empty = receipt.get('server_empty_equipment')
        if empty is not None:
            expected['k-arc-empty'] = 'ARC'
            require(empty['weapons'] == ['minecraft:air'] * 3 and empty['armor'] == ['minecraft:air'] * 5 and empty['light'] == 0,
                    'The empty control was not unequipped on the server')
        require(receipt['passed'] and receipt['actual_c2s_s2c_gui_transactions'] and receipt['capture_requires_two_completed_frames']
                and f'PASS equipped character visuals captures={len(expected)}' in log and 'BUILD SUCCESSFUL' in log, 'Incomplete visual run')
        require(len(set(gear['armor'])) == 5 and all(item.startswith('destiny2mod:armor_brave_titan_') for item in gear['armor'])
                and gear['weapons'] == ['destiny2mod:mountaintop_gun', 'destiny2mod:mindbenders_gun', 'destiny2mod:weapon_2399110176_gun']
                and gear['light'] > 0, 'The server did not equip the production loadout')
        require(len(receipt['capture_metadata']) == len(receipt['captures']) == len(expected)
                and set(receipt['captured_equipment']) == set(expected), 'Visual capture labels differ')
        captures = {}
        for row in receipt['capture_metadata']:
            label = row['label']
            require(label not in captures and row['screen'] == 'ArmorOverviewScreen' and row['configuration']['element'] == expected[label]
                    and receipt['captured_equipment'][label] == (empty if label == 'k-arc-empty' else gear),
                    'Wrong captured screen, branch or equipment')
            alternative_elements = {'烈日', '虚空', '冰影', '缚丝'} & set(row['visibleOptions'])
            require(len(alternative_elements) == (4 if label == 'k-element-options' else 0), 'Wrong selector visibility for ' + label)
            path = (game / row['file']).resolve()
            require(path.is_relative_to(game / 'loadout-evidence'), 'Unexpected screenshot destination')
            with Image.open(path) as image:
                require(image.format == 'PNG' and image.size == (1280, 720), 'Unexpected screenshot format or size')
                image.verify()
            captures[label] = dict(file=str(path), sha256=digest(path), equipped=expected[label], gear=receipt['captured_equipment'][label])
        report = dict(passed=True, mode=receipt['mode'], receipt_sha256=digest(args.receipt),
                      log_sha256=digest(args.log), server_equipment=gear, captures=captures)
        args.output.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
        print('PASS character screenshots;', gear, captures.keys())
        return
    require(receipt['passed'] and receipt['actual_c2s_s2c_gui_transactions'] and receipt['actual_same_save_rejoin']
            and receipt['capture_requires_two_completed_frames'], 'Actual configuration/network/rejoin proof missing')
    require(not any(receipt[k] for k in ('native_skill_animation_verified', 'multiplayer_verified', 'passive_effects_implemented')),
            'Configuration GUI receipt promoted to skill acceptance')
    log = args.log.read_text('utf-8', errors='replace')
    require('[GuardianLoadoutClientSmoke] PASS real GUI/C2S/S2C/capacity/branch cleanup/save rejoin' in log and 'BUILD SUCCESSFUL' in log,
            'Actual completed client run log missing')
    metadata = receipt['capture_metadata']
    require(len(metadata) == len(receipt['captures']) == 14, 'Actual stable frame capture scope differs')
    transaction = receipt['skill_slot_transaction']
    require(transaction['chosen'] == transaction['server'] == transaction['client'] != transaction['previous']
            and transaction['inventory_hash'] > 0 and transaction['name'], 'Skill slot click did not reach server and client')
    expected = {
        'k-arc': ('ArmorOverviewScreen', '', 'ARC'),
        'k-element-options': ('ArmorOverviewScreen', '', 'ARC'),
        'arc-movement-options': ('GuardianSkillScreen', '', 'ARC'),
        'arc-movement-selected': ('GuardianSkillScreen', '', 'ARC'),
        'prismatic-inspection': ('GuardianSkillScreen', '', 'ARC'),
        'prismatic-equipped': ('ArmorOverviewScreen', '', 'PRISMATIC'),
        'stasis-selected': ('GuardianSkillCatalogScreen', 'super', 'STASIS'),
        'stasis-two-aspects': ('GuardianSkillCatalogScreen', 'aspect', 'STASIS'),
        'stasis-fragments-full': ('GuardianSkillCatalogScreen', 'fragment', 'STASIS'),
        'fragment-capacity-rejected': ('GuardianSkillCatalogScreen', 'fragment', 'STASIS'),
        'aspect-capacity-rejected': ('GuardianSkillCatalogScreen', 'aspect', 'STASIS'),
        'solar-unloaded': ('ArmorOverviewScreen', '', 'SOLAR'),
        'before-real-save-rejoin': ('GuardianSkillCatalogScreen', 'fragment', 'STASIS'),
        'k-after-real-rejoin': ('ArmorOverviewScreen', '', 'STASIS'),
    }
    require({r['label'] for r in metadata} == set(expected), 'Actual capture labels differ')
    require(next(r for r in metadata if r['label'] == 'prismatic-inspection')['previewElement'] == 'PRISMATIC',
            'Prismatic inspection did not show the requested branch')
    element_labels = next(r['visibleOptions'] for r in metadata if r['label'] == 'k-element-options')
    require({'烈日', '虚空', '冰影', '缚丝', '棱镜'} <= set(element_labels), 'Subclass palette was not visible')
    movement_labels = next(r['visibleOptions'] for r in metadata if r['label'] == 'arc-movement-options')
    require(len(movement_labels) > 1 and movement_labels[transaction['chosen']] == transaction['name'], 'Expanded mobility option was not drawn')
    images = []
    for row in metadata:
        configuration = row['configuration']
        require((row['screen'], row['category'], configuration['element']) == expected[row['label']],
                'Actual screen/category/configuration differs from capture label: ' + row['label'])
        require(configuration['guardianClass'] == 'TITAN', 'Configuration receipt changed owner class')
        path = (game / row['file']).resolve()
        require(path.is_relative_to(game / 'loadout-evidence') and path.read_bytes().startswith(b'\x89PNG\r\n\x1a\n'),
                'Capture missing or outside isolated evidence')
        images.append(dict(path=str(path), sha256=digest(path), actual_screen=row))
    states = [r['loadout'] for r in receipt['server_snapshots']]
    require(len(states) == 13 and states[-1] == states[-2], 'Actual same-save server configuration restoration differs')
    require(any(r['element'] == 'STASIS' and all(r['aspects']) and len(r['fragments']) == 4 for r in states),
            'Real server full fragment configuration missing')
    require(any(r['element'] == 'SOLAR' and r['aspects'] == [0, 0] and not r['fragments'] for r in states),
            'Real branch switch did not unload both passive categories')
    source = _project_path(root / 'src/gameTest/java/com/atlanticpho/destiny2mod/gametest/GuardianLoadoutClientSmoke.java')
    report = dict(passed=True, receipt=dict(path=str(args.receipt.resolve()), sha256=digest(args.receipt)),
                  log=dict(path=str(args.log.resolve()), sha256=digest(args.log)),
                  test_source=dict(path=str(source), sha256=digest(source)),
                  checks=len(receipt['checks']), real_server_snapshots=len(states), captures=images, skill_slot_transaction=transaction,
                  actual_gui_c2s_s2c_and_same_save_rejoin_verified=True,
                  native_skill_animation_verified=False, multiplayer_verified=False, passive_effects_verified=False)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print('PASS actual GUI/C2S/S2C/save-rejoin receipt;', len(states), 'server snapshots;', len(images), 'stable captures; mobility', transaction)


if __name__ == '__main__':
    main()
