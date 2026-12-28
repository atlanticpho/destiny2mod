"""Add all four separately exported gun/missile attachments at CFG transforms."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import bpy
from pathlib import Path
SOURCE=_project_path(Path('E:/D2RIPPER/DARE OUTPUT/80CC0759'))
OUT=_project_path(Path(__file__).resolve().parents[2]/'art/enemies/fallen_walker/reference')
bpy.ops.preferences.addon_enable(module='D2MapImporter')
for file in sorted(SOURCE.glob('*_info.cfg')):
    if file.name=='80CC0759_info.cfg':continue
    bpy.ops.destiny.importer('EXEC_DEFAULT',filepath=str(file),files=[{'name':file.name}],
        use_import_materials=True,merge_meshes=False,import_lights=False,rename_bones=False,
        import_decal_planes=False,use_geo_node_instancing=False,use_terrain_dyemap_output=False,debug_logs=False)
bpy.ops.wm.save_as_mainfile(filepath=str(OUT/'fallen_walker_assembled.blend'))
