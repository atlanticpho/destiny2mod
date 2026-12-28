"""Read existing weapon route/version/sampling evidence without exporting assets.

The fixed Trinity Ghoul and Divinity runs are historical snapshots. Their
camera-global version receipt is scoped to that extraction, not the whole run.
No weapon pipeline module or historical executable is imported or executed.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import ast
import ctypes
from datetime import datetime, timezone
import hashlib
import json
import os
from pathlib import Path
import re


RUNS = ((814876685, 'Trinity Ghoul'), (4103414242, 'Divinity'))


def sha(path):
    h = hashlib.sha256()
    with path.open('rb') as stream:
        for block in iter(lambda: stream.read(1024 * 1024), b''):
            h.update(block)
    return h.hexdigest()


def utc(timestamp):
    return datetime.fromtimestamp(timestamp, timezone.utc).isoformat()


def evidence(path, spans=()):
    lines = path.read_text(encoding='utf-8-sig').splitlines() if spans else []
    return dict(path=str(path.resolve()), bytes=path.stat().st_size,
                sha256=sha(path), filesystem_mtime_utc=utc(path.stat().st_mtime),
                excerpts=[dict(start_line=a, end_line=min(b, len(lines)),
                               lines=[dict(line=i, text=lines[i - 1])
                                      for i in range(a, min(b, len(lines)) + 1)])
                          for a, b in spans])


def read(path):
    return json.loads(path.read_text(encoding='utf-8-sig'))


def field_lines(path, keys):
    return [dict(line=i, text=line) for i, line in
            enumerate(path.read_text(encoding='utf-8-sig').splitlines(), 1)
            if any('"' + key + '"' in line for key in keys)]


def function(path, name, owner=None):
    tree = ast.parse(path.read_text(encoding='utf-8-sig'))
    nodes = tree.body
    if owner:
        nodes = next(n for n in nodes if isinstance(n, ast.ClassDef) and n.name == owner).body
    return next(n for n in nodes if isinstance(n, ast.FunctionDef) and n.name == name)


def first_guard(path, name, owner=None, argparse_prefix=False):
    node = function(path, name, owner)
    body = list(node.body)
    if body and isinstance(body[0], ast.Expr) and isinstance(body[0].value, ast.Constant):
        body.pop(0)
    # CLI argument parsing may precede refusal; output/backend operations may not.
    skipped = []
    while body:
        first = body[0]
        safe = isinstance(first, (ast.Import, ast.ImportFrom))
        if argparse_prefix:
            value = first.value if isinstance(first, (ast.Assign, ast.Expr)) else None
            if isinstance(value, ast.Call) and isinstance(value.func, ast.Attribute):
                base = value.func.value
                safe |= (isinstance(base, ast.Name) and
                         ((base.id == 'argparse' and value.func.attr == 'ArgumentParser') or
                          (base.id == 'p' and value.func.attr in ('add_argument', 'parse_args'))))
        if not safe:
            break
        skipped.append(first.lineno)
        body.pop(0)
    first = body[0]
    ok = (isinstance(first, ast.Expr) and isinstance(first.value, ast.Call)
          and isinstance(first.value.func, ast.Name)
          and first.value.func.id == 'require_current_pose_decoder')
    if not ok:
        raise ValueError(f'Expected first-operation pose guard: {path}:{name}')
    return dict(path=str(path.resolve()), function=name, owner=owner,
                guard_line=first.lineno, before_backend_or_output_operations=True,
                permitted_import_or_argument_parse_lines=skipped,
                verification='static AST; function was not called')


def executable_version(path):
    """Read the version resource with Win32, without starting the executable."""
    if os.name != 'nt':
        return dict(value=None, verified=False, reason='Win32 version API unavailable')
    version = ctypes.WinDLL('version', use_last_error=True)
    version.GetFileVersionInfoSizeW.argtypes = [ctypes.c_wchar_p, ctypes.POINTER(ctypes.c_uint)]
    version.GetFileVersionInfoSizeW.restype = ctypes.c_uint
    version.GetFileVersionInfoW.argtypes = [ctypes.c_wchar_p, ctypes.c_uint, ctypes.c_uint, ctypes.c_void_p]
    version.VerQueryValueW.argtypes = [ctypes.c_void_p, ctypes.c_wchar_p,
                                     ctypes.POINTER(ctypes.c_void_p), ctypes.POINTER(ctypes.c_uint)]
    handle = ctypes.c_uint()
    size = version.GetFileVersionInfoSizeW(str(path), ctypes.byref(handle))
    if not size:
        raise ctypes.WinError(ctypes.get_last_error())
    buffer = ctypes.create_string_buffer(size)
    if not version.GetFileVersionInfoW(str(path), 0, size, buffer):
        raise ctypes.WinError(ctypes.get_last_error())
    pointer, count = ctypes.c_void_p(), ctypes.c_uint()
    if not version.VerQueryValueW(buffer, r'\VarFileInfo\Translation',
                                 ctypes.byref(pointer), ctypes.byref(count)):
        raise ValueError('Executable translation resource missing')
    translations = ctypes.cast(pointer, ctypes.POINTER(ctypes.c_ushort))
    for index in range(count.value // 4):
        language, codepage = translations[index * 2], translations[index * 2 + 1]
        key = f'\\StringFileInfo\\{language:04x}{codepage:04x}\\FileVersion'
        if version.VerQueryValueW(buffer, key, ctypes.byref(pointer), ctypes.byref(count)):
            return dict(value=ctypes.wstring_at(pointer), verified=True,
                        method='Win32 version resource; executable not launched')
    raise ValueError('Executable FileVersion string missing')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', required=True, type=Path)
    parser.add_argument('--workbench-root', type=Path, default=_project_path(Path('E:/A1/weapons/workbench')))
    args = parser.parse_args()
    repo = _project_path(Path(__file__)).resolve().parents[3]
    out = args.out.resolve() / 'weapon_export_route_probe.json'
    if out.is_relative_to(args.workbench_root.resolve()):
        raise ValueError('Evidence output must be outside existing weapon exports')

    settings_path = _project_path(repo / 'build/weapon-workbench-v09/settings.json')
    settings = read(settings_path)
    game = _project_path(Path(settings['game_directory'])).resolve()
    manifest = game.parent.parent / 'appmanifest_1085660.acf'
    manifest_text = manifest.read_text(encoding='utf-8-sig')
    build = re.search(r'"buildid"\s*"(\d+)"', manifest_text)
    if not build:
        raise ValueError('Current Steam build id missing')
    packages = sorted((game / 'packages').glob('*.pkg'))
    if not packages:
        raise ValueError('Current packages missing')
    # Same metadata-signature recipe as source_render_globals.package_identity;
    # this is cache identity, not a cryptographic hash of every package byte.
    signature = '\n'.join(f'{p.name}:{p.stat().st_size}:{p.stat().st_mtime_ns}' for p in packages)
    exe = game / 'destiny2.exe'
    current = dict(game_directory=str(game), steam_build_id=build[1],
                   manifest=evidence(manifest), package_count=len(packages),
                   packages_fingerprint=hashlib.sha256(signature.encode()).hexdigest(),
                   signature_basis='Sorted package name, byte size and mtime_ns; change invalidates source cache',
                   signature_recipe=evidence(_project_path(repo / 'tools/weapon_pipeline/source_render_globals.py'), [(40, 53)]),
                   executable=evidence(exe), executable_version=executable_version(exe))

    oracle_path = _project_path(Path(settings['oracle_directory'])) / 'native_original_oracle.py'
    oracle_tree = ast.parse(oracle_path.read_text(encoding='utf-8-sig'))
    image_sha = next(ast.literal_eval(n.value) for n in oracle_tree.body
                     if isinstance(n, ast.Assign) and any(isinstance(t, ast.Name)
                     and t.id == 'IMAGE_SHA256' for t in n.targets))
    old_image = oracle_path.parent.parent / 'research/old_executable_synthetic_image.bin'
    if sha(old_image) != image_sha:
        raise ValueError('Historical backend image no longer matches its declared SHA')
    old_backend = dict(source=evidence(oracle_path, [(1, 5), (17, 21), (35, 39)]),
                       image=evidence(old_image), declared_image_sha256=image_sha,
                       identity='restored old executable / SK2999 compatibility',
                       executed=False, current_executable_same_sha=sha(exe) == image_sha)

    run_rows, monitored = [], []
    for ident, name in RUNS:
        run = args.workbench_root / str(ident) / 'runs' / f'latest_20261007_{ident}'
        catalog_path = run / 'source/catalog.json'
        version_path = run / 'source/camera_globals/source_version.json'
        report_path = run / 'converted/source_direct_pipeline_report.json'
        sample_path = sorted((run / 'converted/first_person/source_control_export/clips').glob('*.sampling.json'))[0]
        catalog, frozen, report, sample = map(read, (catalog_path, version_path, report_path, sample_path))
        if [r['inventory_hash'] for r in catalog['items']] != [ident]:
            raise ValueError('Historical run inventory identity mismatch')
        if catalog['strategy'] != 'DESTINY2_LATEST' or frozen['strategy'] != 'DESTINY2_LATEST':
            raise ValueError('Expected latest-resource route evidence')
        if _project_path(Path(catalog['game'])).resolve() != game or _project_path(Path(frozen['game_directory'])).resolve() != game:
            raise ValueError('Historical route does not point to the configured installation')
        if sample['sampler_backend_sha256'] != image_sha:
            raise ValueError('Sampling receipt does not identify the historical backend')
        paths = (catalog_path, version_path, report_path, sample_path)
        monitored.extend((p, sha(p)) for p in paths)
        run_rows.append(dict(inventory_hash=ident, name=name, run=str(run.resolve()),
            catalog=dict(evidence=evidence(catalog_path), field_lines=field_lines(catalog_path, ('game', 'strategy')),
                         strategy=catalog['strategy'], game=catalog['game']),
            camera_globals_snapshot=dict(evidence=evidence(version_path), receipt=frozen,
                field_lines=field_lines(version_path, ('strategy', 'game_directory', 'package_count', 'packages_fingerprint', 'build_id')),
                scope='camera_globals extraction only; not a version receipt for every file in this run',
                full_run_build_verified=False,
                same_current_steam_build=frozen.get('steam', {}).get('build_id') == build[1],
                same_current_package_signature=frozen['packages_fingerprint'] == current['packages_fingerprint']),
            actual_sampling_receipt=dict(evidence=evidence(sample_path), receipt=sample,
                field_lines=field_lines(sample_path, ('status', 'sampler_backend_sha256')),
                historical_backend_sha_matches=True, latest_native_pose_backend_verified=False,
                recorded_status_is_current_backend_acceptance=False),
            existing_pipeline_report=dict(evidence=evidence(report_path),
                recorded_values={key: report.get(key) for key in ('source_mode', 'fresh_source', 'source_package',
                    'installed', 'build', 'complete_conversion', 'playable', 'note')},
                field_lines=field_lines(report_path, ('source_mode', 'fresh_source', 'installed', 'complete_conversion', 'playable')),
                historical_report_flags_not_retested=True)))

    spans = {
        'source_export_guards.py': [(28, 43)],
        'decode_latest.py': [(1, 5), (25, 31), (58, 62), (116, 128)],
        'source_motion.py': [(143, 156)],
        'verified_sample_cache.py': [(1, 22)],
    }
    pipeline = _project_path(repo / 'tools/weapon_pipeline')
    code = {name: evidence(pipeline / name, areas) for name, areas in spans.items()}
    code['workbench_jobs'] = evidence(_project_path(repo / 'tools/weapon_workbench/jobs.py'),
        [(18, 26), (44, 47), (125, 129), (133, 143), (225, 240), (336, 363), (578, 588)])
    code['workbench_server'] = evidence(_project_path(repo / 'tools/weapon_workbench/server.py'), [(20, 44)])
    code['direct_cli'] = evidence(_project_path(repo / 'tools/weapon_workbench/direct.py'), [(15, 27), (95, 109)])
    guard = function(pipeline / 'source_export_guards.py', 'require_current_pose_decoder')
    statements = [n for n in guard.body if not (isinstance(n, ast.Expr) and isinstance(n.value, ast.Constant))]
    if not statements or not isinstance(statements[0], ast.Raise):
        raise ValueError('Pose guard is no longer an unconditional refusal')
    checks = [first_guard(pipeline / 'decode_latest.py', '__init__', 'LatestRuntime'),
              first_guard(pipeline / 'decode_latest.py', 'main', argparse_prefix=True),
              first_guard(pipeline / 'source_motion.py', 'convert'),
              first_guard(pipeline / 'verified_sample_cache.py', 'seed'),
              first_guard(_project_path(repo / 'tools/weapon_workbench/jobs.py'), 'source_convert', 'Jobs')]
    unchanged = all(sha(p) == before for p, before in monitored)
    if not unchanged:
        raise ValueError('An existing evidence file changed during this read-only probe')
    document = dict(schema=1, generated_utc=datetime.now(timezone.utc).isoformat(),
        scope='Fixed two existing weapon runs plus current route code/configuration and current installation',
        tool=evidence(_project_path(Path(__file__))), settings=evidence(settings_path),
        configured_paths={k: settings[k] for k in ('game_directory', 'charm_directory', 'output_root', 'oracle_directory')},
        current_installation=current, historical_compatibility_backend=old_backend,
        existing_runs=run_rows, current_entry_points=code, static_guard_checks=checks,
        chronology=dict(document=evidence(_project_path(repo / 'docs/WEAPON_TARGET_HUD_DELIVERY_2026-10-10.md'), [(45, 49)]),
            filesystem_mtime_is_modification_clue_not_activation_time=True,
            precise_guard_deployment_or_running_service_reload_time_verified=False,
            note='Guard files have 2026-10-10 mtimes; delivery document describes this protection. No running-service reload is inferred.'),
        conclusions=dict(latest_resource_route_configured=True,
            latest_route_equals_current_verified_pose_backend=False,
            current_new_pose_sampling_supported=False,
            existing_artifacts_reexported=False, historical_backend_executed=False,
            fixed_run_whole_source_version_verified=False, old_export_acceptance_retested=False,
            monitored_existing_evidence_unchanged=unchanged,
            note='Latest-resource extraction, backend version, frozen outputs and in-game acceptance are separate evidence classes.'))
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(document, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print(json.dumps(dict(output=str(out), runs=len(run_rows), steam_build_id=build[1],
                         current_pose_sampling_supported=False, existing_exports_unchanged=unchanged)))


if __name__ == '__main__':
    main()
