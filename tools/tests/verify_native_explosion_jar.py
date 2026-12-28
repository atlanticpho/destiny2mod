"""Verify the built explosion assets and render classes match this checkout byte for byte."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
from pathlib import Path
import zipfile

ROOT=_project_path(Path(__file__)).resolve().parents[2]


def main():
    jar=_project_path(ROOT/'build/libs/destiny2mod-1.0.0.jar')
    resources=_project_path(ROOT/'src/main/resources')
    native=resources/'assets/destiny2mod/native_vfx'
    classes=_project_path(ROOT/'build/classes/java/main')
    render=classes/'com/atlanticpho/destiny2mod/client/render'
    assets=[p for p in native.rglob('*') if p.is_file()]
    assets.extend((resources/'assets/minecraft/shaders/core').glob('d2_native_radial_*.*'))
    runtime=[file for name in ['NativeGrenade','UploadState','NativeDdsTexture'] for file in render.glob(name+'*.class')]
    assert len(assets)>=55 and len(runtime)>=17,(len(assets),len(runtime))
    entries={file.relative_to(base).as_posix():file.read_bytes() for base,files in [(resources,assets),(classes,runtime)] for file in files}
    digest=hashlib.sha256()
    for name,data in sorted(entries.items()):digest.update(name.encode()+b'\0'+data)
    acceptance_path=_project_path(ROOT/'build/native-grenade-client/acceptance.json')
    acceptance=json.loads(acceptance_path.read_text())
    for flag in ['passed','manual','grenade_trigger','resource_reload','stop_cleanup','dds_unpack_state','first_person_shader_probes','camera_cleanup']:assert acceptance[flag],flag
    assert acceptance['runtime_layers']==8 and acceptance['center_bolts']
    assert acceptance['runtime_sha256']==digest.hexdigest(),'Client acceptance is stale; run runNativeGrenadeSmoke against these resources/classes'
    with zipfile.ZipFile(jar) as archive:
        for name,data in entries.items():assert archive.read(name)==data,f'Stale or mismatched JAR entry: {name}'
        assert not any('NativeGrenadeClientSmoke' in name for name in archive.namelist()),'Test harness in release JAR'
    report=dict(jar=str(jar),bytes=jar.stat().st_size,sha256=hashlib.sha256(jar.read_bytes()).hexdigest(),
        verified_resources=len(assets),verified_classes=len(runtime),
        runtime_layers=['spark61','secondary_spark62','shockwave59','arc_sheet58_shell_candidate','smoke63','lit_core57','volume_core60','center_bolts_candidate_80F2F014_work2'],
        runtime_sha256=digest.hexdigest(),client_acceptance=str(acceptance_path),
        lit_core_runtime_installed=True,volume_core_runtime_installed=True,minecraft_in_game_verified=True,
        first_person_shader_probes_verified=True,native_fidelity_verified=False,complete_explosion=False)
    out=_project_path(ROOT/'build/native-explosion-checks');out.mkdir(parents=True,exist_ok=True)
    (out/'verification.json').write_text(json.dumps(report,indent=2)+'\n')
    print(json.dumps(report))


if __name__=='__main__':main()
