"""Rebuild installed material input profiles from the latest owned raw providers.

This proves resource provenance and strict lifecycle admission; the root client
test separately proves actual held/release/accepted-shot dispatch.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import tempfile
from export_material_firing_inputs import export
from source_motion import read,sha,write

def main():
    repo=_project_path(Path(__file__)).resolve().parents[2];rows=[]
    with tempfile.TemporaryDirectory(prefix='material-firing-') as folder:
      for inventory in (4103414242,1363238943):
        root=_project_path(Path(f'E:/A1/weapons/workbench/{inventory}/runs/latest_20261007_{inventory}'))
        data=_project_path(repo/f'src/main/resources/assets/destiny2_gunpack/data/guns/weapon_{inventory}_data.json')
        installed=_project_path(repo/f'src/main/resources/assets/destiny2_gunpack/native_material_firing/weapon_{inventory}.json')
        output=_project_path(Path(folder))/installed.name;export(root,data,output)
        original,current=read(output),read(installed)
        if original!=current:raise AssertionError('Installed material lifecycle diverges from latest source: '+str(inventory))
        providers=current['providers'];assert providers['required_slots']==[4,5,22,23,24,25,28,29]
        assert len(providers['providers'])==8 and all(r['writer_present'] and r['status']=='expression' for r in providers['providers'])
        assert not current['adapter']['shot_timeout_is_held']
        assert not current['render_object_registration_proved'] and not current['material_program_admitted']
        rows.append(dict(inventory=inventory,profile_sha256=sha(installed.read_bytes()),
            source=providers['source'],barrel_source=providers['barrel_source'],rebuild_exact=True,
            original_writer_count=8,source_typed_default_count=0,unknown_conditions=[]))
    result=dict(status='passed',weapons=rows,production_lifecycle_adapter_not_material_activation=True,
        source_held_inferred=False,latest_executable_parity_verified=False)
    write(_project_path(repo/'build/weapon-visual-repair-20261008/divinity-scope-native/material-firing-source-profile-audit.json'),result)
    print('MATERIAL_FIRING_SOURCE_PROFILE passed',len(rows),'weapons')

if __name__=='__main__':main()
