"""Freeze static Work39 frame/pool/pass source evidence. Does not run any port or effect."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[3]
EV = _project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
JAVA = _project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render')


def pin(path):
    data = path.read_bytes()
    return dict(path=str(path.resolve()), bytes=len(data), sha256=hashlib.sha256(data).hexdigest())


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out', type=Path, required=True)
    args = ap.parse_args()
    args.out.mkdir(parents=True, exist_ok=False)
    native = EV/'solar_work39_frame_source_run1'
    source = {p.name: pin(p) for p in sorted(native.glob('*.asm'))}
    names = ['NativeSolarIndexPool', 'NativeSolarRenderResources', 'NativeSolarType24Pool',
             'NativeSolarWork39', 'NativeSolarWork39Frame', 'NativeSolarWork39Parameters',
             'NativeSolarWork39Render', 'NativeSolarWork39Pass', 'NativeSolarWork39Gl',
             'NativeSolarWork39Query', 'NativeSolarWork39Placement']
    report = dict(
        source_only=True, executable_code_or_shader_invoked=False, effect_test_invoked=False,
        whole_skill_test_allowed=False, runtime_admitted=False,
        whole_skill_complete=False,
        source_build='245048.26.10.05.2202.v500_live.main',
        game_executable_sha256='cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3',
        source_disassembly=source,
        java={name: pin(JAVA/(name+'.java')) for name in names},
        converted_math=pin(EV/'solar_work39_lifecycle_math_run2/report.json'),
        contracts={
            'frame': '1F0920 resets serial;1EF710 samples each type24 once;1F0080 queries current route and19107B0 channels',
            'frame_matrix': '1F0362..1F047E and10D33E0 opcode-order conversion; no matrix/effect evaluation in this receipt',
            'object_channels': 'Actual Snapshot is shared; F42810 last duplicate wins; opcode92 caller52742D initializes zero on miss',
            'scope_allocation': '527C40 rounds cursor to16 and calls1AAFE5C(size,zero);52D4B0 binds allD0 bytes to69',
            'tfx_addressing': '526EE7 scalar index*4;526F17 vector index*16;526F45 matrix start index*16',
            'parameters': 'All4 source AST/default buffers retained;18EF7F0 clears69 then writes progress54',
            'draw_geometry': 'All3 AD20 element bytes=1 select alternate12-index mesh; separate48-index query and6-index auxiliary',
            'pass_branches': '1EED1D context80 bit2 selects auxiliary exclusively;3AA4820=1 selects query;bit3 passes draw-scope70.w',
            'query_scale': '1FD690 expected coverage uses1FF2D0 fixed-z factor;1EF681 draw radius uses1FE530 directly',
            'pool_init': '298DC0 zero allocation;297970->B9ACE0->B9ADF0 builds ascending free chain',
            'pool_lifetime': '13F52D0 generation++ on allocate;294000 generation++ then free-head push;empty2993E0(-1) is no-op',
            'generic_pool': 'One F6D340 manager accepts both type15 and24; F6C290 restores original generic handle',
            'retirement': 'F6C970 slot88 precedes mode340DD80 immediate/141B5D0 queued type destruction;generic freed on queue failure',
            'spatial_flags': '10F0F40 reads owner340/341;D680F0 opcode16->5F3EB0 merges(old&~mask)|(value&mask)',
            'spatial_queue': 'D672F0 first scans deletes opcode14 backward, cancels prior same-handle commands through creation, then dispatches forward',
        },
        still_open=[
            'Actual shared spatial create/update/move/delete queue and its MC scene collection integration',
            'Actual generic resource initialization namespace/capacity and10F310 imported destruction queue consumer scheduling',
            'Complete scene Frame/View providers, paired material CB publication and render event integration',
            'Whole Solar Grenade particle/light/model/audio/postprocess assembly and source closure',
            'Whole-skill runtime verification is forbidden until all skill resources and consumers are complete',
        ])
    output=args.out/'report.json'
    output.write_text(json.dumps(report, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')
    print(json.dumps(dict(report=pin(output), source_functions=len(source), java_files=len(names),
                          whole_skill_complete=False, whole_skill_test_allowed=False)))


if __name__ == '__main__':
    main()
