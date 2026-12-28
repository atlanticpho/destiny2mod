"""Exercise the actual BB importer in staging; protect all active artist sources.

This checks authoring/runtime interpolation transport, not native D2 decoding,
FP camera equivalence, a skill binding, or an in-game animation.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import contextlib
import hashlib
import io
import json
from pathlib import Path
import sys

ROOT = _project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0, str(_project_path(ROOT / 'tools')))
import guardian_blockbench as bb
import guardian_export_all as export_all


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def read(path):
    return json.loads(path.read_text('utf-8-sig'))


def main():
    sources = sorted((_project_path(ROOT / 'art/guardian_animations')).glob('*.bbmodel')) + sorted(bb.CLIPS.glob('*.json'))
    before = {str(path.relative_to(ROOT)): sha(path) for path in sources}
    project = _project_path(ROOT / 'art/guardian_animations/guardian_arc_mc_rig.bbmodel')
    out = _project_path(ROOT / 'build/animation-system-checks/linear-import')
    lengths = {'pulse_throw': 26, 'seismic_strike': 22}
    checks = 0

    def check(condition, message):
        nonlocal checks
        checks += 1
        if not condition:
            raise ValueError(message)

    with contextlib.redirect_stdout(io.StringIO()):
        bb.import_project(project, out / 'default', durations=lengths)
        bb.import_project(project, out / 'linear', durations=lengths, interpolations=dict.fromkeys(lengths, 'linear'))
    for name in lengths:
        default = read(out / 'default' / (name + '.json'))
        linear = read(out / 'linear' / (name + '.json'))
        check('interpolation' not in default, 'Default import changed existing curve behavior')
        check(linear.pop('interpolation') == 'linear', 'Explicit interpolation lost')
        check(linear == default, 'Interpolation option changed authored keys or duration')

    # The edited-project wrapper must retain each source clip's own choice,
    # including a default clip in the same project as an explicit linear clip.
    mixed = out / 'mixed-source'
    mixed.mkdir(parents=True, exist_ok=True)
    for name in lengths:
        source = out / ('linear' if name == 'pulse_throw' else 'default') / (name + '.json')
        (mixed / source.name).write_bytes(source.read_bytes())
    original_clips = bb.CLIPS
    try:
        bb.CLIPS = mixed
        with contextlib.redirect_stdout(io.StringIO()):
            export_all.import_edited(project, out / 'edited')
    finally:
        bb.CLIPS = original_clips
    for name in lengths:
        check(read(out / 'edited' / (name + '.json')) == read(mixed / (name + '.json')),
              'Edited-project import changed per-clip interpolation or keys')
    invalid_output = out / 'must-not-write-invalid-profile'
    try:
        bb.import_project(project, invalid_output, lengths, interpolations={'pulse_throw': 'unverified_cubic'})
    except ValueError:
        check(not invalid_output.exists(), 'Invalid profile wrote output before rejection')
    else:
        raise ValueError('Unsupported interpolation accepted')
    after = {str(path.relative_to(ROOT)): sha(path) for path in sources}
    check(before == after, 'Artist project or shipped animation changed')
    report = dict(checks=checks, passed=True, original_projects_and_clips=len(sources),
                  source_hashes=before, source_files_unchanged=True,
                  staged_runtime_files=[dict(path=str(p.relative_to(ROOT)), sha256=sha(p))
                                        for p in sorted(out.glob('*/*.json'))],
                  dependencies=[dict(path=str(p.relative_to(ROOT)), sha256=sha(p)) for p in
                                (_project_path(Path(__file__)), _project_path(ROOT / 'tools/guardian_blockbench.py'), _project_path(ROOT / 'tools/guardian_export_all.py'))],
                  native_skill_conversion_verified=False, first_person_retarget_verified=False,
                  third_person_retarget_verified=False, in_game_verified=False)
    dest = out / 'validation.json'
    dest.write_text(json.dumps(report, indent=2) + '\n', encoding='utf-8')
    print(f'PASS guardian_interpolation_assets: {checks} checks; {len(sources)} artist/runtime sources unchanged; staging only')


if __name__ == '__main__':
    main()
