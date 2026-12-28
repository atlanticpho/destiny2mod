"""Regenerate the current reviewed range resources, never the retired vanilla-material kit."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import runpy
import sys

root = _project_path(Path(__file__)).resolve().parents[1]
tools = _project_path(root / 'tools/firing_range')
sys.path.insert(0, str(tools))
for name in ['install_runtime_assets.py', 'bake_board_digits.py', 'build_runtime_layout.py', 'validate_runtime_assets.py']:
    runpy.run_path(str(tools / name), run_name='__main__')
