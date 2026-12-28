"""Compile current production gain/pitch/position math without starting MC."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import os
import subprocess
from pathlib import Path
from source_motion import write, sha


def run():
    repo = Path.cwd().resolve(); out = _project_path(repo/'build/business-native-audio-20261009/listener-java')
    out.mkdir(parents=True, exist_ok=True)
    java = _project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin'))
    gson = next(_project_path(Path('C:/Users/Administrator/.gradle/caches/modules-2/files-2.1/com.google.code.gson/gson')).rglob('gson-*.jar'))
    sources = [_project_path(repo/'src/main/java/com/atlanticpho/destiny2mod/client/sound'/name) for name in ['NativeAudioCurve.java','NativeAudioRtpcMix.java']]
    sources.append(_project_path(repo/'tools/weapon_pipeline/fixtures/NativeAudioListenerCheck.java'))
    subprocess.run([str(java/'javac.exe'), '-encoding', 'UTF-8', '-cp', str(gson), '-d', str(out), *map(str,sources)], check=True)
    profile = _project_path(repo/'src/main/resources/assets/destiny2_gunpack/native/weapon_1345867570_audio_runtime.json')
    result = subprocess.run([str(java/'java.exe'), '-cp', str(out)+os.pathsep+str(gson), 'NativeAudioListenerCheck', str(profile)], check=True, capture_output=True, text=True)
    report = dict(status='passed', actual_client=False, runtime_sha256=sha(profile.read_bytes()),
        sources={str(p.relative_to(repo)):sha(p.read_bytes()) for p in sources}, output=result.stdout.strip())
    write(out/'acceptance.json', report); print(result.stdout.strip()); return report


if __name__ == '__main__': run()
