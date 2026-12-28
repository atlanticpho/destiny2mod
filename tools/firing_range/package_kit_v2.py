"""Package the finished sample, excluding editor backups; run after rendering."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED

ROOT = _project_path(Path(__file__)).resolve().parents[2]
kit = _project_path(ROOT / 'art/firing_range/block_kit_v2')
target = kit.with_suffix('.zip')
previews = sorted((kit / 'preview').glob('*.png'))
assert (kit / 'preview/04-cube-rotations.png').is_file()
with ZipFile(target, 'w', ZIP_DEFLATED) as archive:
    for path in sorted(kit.rglob('*')):
        if path.is_file() and path.suffix not in ['.blend1', '.pyc']:
            archive.write(path, path.relative_to(kit.parent).as_posix())
    for name in ['build_kit_v2.py', 'render_kit_v2.py', 'validate_kit_v2.py', 'package_kit_v2.py', 'model_geometry_v2.py', 'audit_kit_v2_geometry.py', 'inspect_lever_structure.py', 'render_lever_structure.py', 'source_colors.py', 'bind_source_colors.py', 'test_source_colors.py', 'extract_color_materials.ps1', 'extract_color_entities.ps1', 'bake_surface_textures.py', 'surface_textures.py']:
        archive.write(_project_path(ROOT / 'tools/firing_range' / name), 'block_kit_v2/source/' + name)
    archive.write(_project_path(ROOT / 'docs/FIRING_RANGE_V2_REBUILD.md'), 'block_kit_v2/reference-notes.md')
with ZipFile(target) as archive:
    assert archive.testzip() is None
    for path in previews:
        assert archive.read(path.relative_to(kit.parent).as_posix()) == path.read_bytes()
    print(f'{target}: {len(archive.namelist())} files, {target.stat().st_size} bytes; previews verified')
