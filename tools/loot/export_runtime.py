"""Compatibility entry point for the complete original-surface loot exporter."""
import runpy
from pathlib import Path
runpy.run_path(str(Path(__file__).with_name('export_material_runtime.py')), run_name='__main__')
