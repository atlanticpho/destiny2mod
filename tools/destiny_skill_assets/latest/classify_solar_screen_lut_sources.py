"""Classify only the grenade's declared screen LUT edges from retained AST lanes.

This reads source bytes and follows merge/swizzle lane ownership. It does not
evaluate a TFX formula, execute a shader, or run an effect.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import re
import struct
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[3]
FULL = _project_path(ROOT / 'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012/solar_grenade_full_source_closure_run1')


def wp(path):
    return _project_path(Path('\\\\?\\' + str(Path(path).resolve())))


def read(path):
    return json.loads(wp(path).read_text(encoding='utf-8'))


def pin(path):
    data = wp(path).read_bytes()
    return dict(path=str(_project_path(Path(path)).resolve()), bytes=len(data), sha256=hashlib.sha256(data).hexdigest())


def literal_lane(node, lane):
    """Structural lane selection only. Arithmetic and input nodes stay unknown."""
    operation = node['op']
    if operation == 'constant':
        return node['value'][lane]
    if operation == 'merge':
        split = node['count']
        return literal_lane(node['args'][0], lane) if lane < split else literal_lane(node['args'][1], lane-split)
    if operation == 'swizzle':
        return literal_lane(node['arg'], node['components'][lane])
    return None


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    if wp(args.out).exists():
        raise FileExistsError('Preserve earlier source receipts')
    wp(args.out).mkdir(parents=True)
    sources = _project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarWork23Sources.java')
    rows, seen = [], set()
    for line in wp(sources).read_text(encoding='utf-8').splitlines():
        match = re.search(r'new NativeSolarWork23.Definition\(0x([A-F0-9]+),(\d+),(\d+),0x([A-F0-9]+)', line)
        if not match or match[4] in seen:
            continue
        seen.add(match[4])
        bodies = re.findall(r'bytes\("([a-fA-F0-9]+)"\)', line)
        screen = bytes.fromhex(bodies[-1])
        if len(screen) != 80:
            raise ValueError('Owned screen record changed')
        parameters = struct.unpack_from('<I', screen, 0x44)[0]
        path = FULL/'all_owned_parameters_run3'/f'{parameters:08X}.json'
        source = read(path)
        output = source['AST']['outputs'].get('12')
        default = source['arrays']['defaults']['values'][12]
        literal = literal_lane(output['expression'], 0) if output else default[0]
        if literal is None:
            raise ValueError(f'Nonliteral colour guard requires its actual input: {match[4]}')
        # The already retained77B1D0 consumer reads row12.x>0. This comparison
        # classifies an authored literal; no dynamic source formula is evaluated.
        selected = literal > 0
        rows.append(dict(screen=match[4], parameters=f'{parameters:08X}', parameter_source=pin(path),
                         colour_strength_literal=literal, colour_guard_can_select=selected,
                         LUTs=[f'{tag:08X}' for tag in struct.unpack_from('<II', screen, 0x2c)],
                         guard_evidence='77B1D0 row12.x > 0; lifecycle, positive aggregate weight and first-record selection still apply',
                         lane_source=output if output else dict(original_default_row12=default)))
    possible = sorted({tag for row in rows if row['colour_guard_can_select'] for tag in row['LUTs']})
    inactive = sorted({tag for row in rows if not row['colour_guard_can_select'] for tag in row['LUTs']} - set(possible))
    result = dict(item=2216698406, tool=pin(__file__), work_sources=pin(sources), rows=rows,
                  colour_consumer=pin(FULL.parent/'solar_grenade_screen_effect_closure_run4/report.json'),
                  screen_count=len(rows), potential_colour_edges=sum(2 for row in rows if row['colour_guard_can_select']),
                  inactive_colour_edges=sum(2 for row in rows if not row['colour_guard_can_select']),
                  potential_LUTs=possible, declaration_only_LUTs=inactive,
                  scope='Only owned screen colour LUT sampling; no claim that every work activates or wins aggregation',
                  formula_evaluated=False, shader_compiled=False, GL_run=False, MC_run=False,
                  complete_skill=False, whole_skill_test_allowed=False)
    wp(args.out/'report.json').write_text(json.dumps(result, indent=2, ensure_ascii=False)+'\n', encoding='utf-8')
    print(json.dumps({k:result[k] for k in ('screen_count','potential_colour_edges','inactive_colour_edges','potential_LUTs','declaration_only_LUTs')}))


if __name__ == '__main__':
    main()
