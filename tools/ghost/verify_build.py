"""Verify the formal JAR's Ghost resources against the working source tree."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
from pathlib import Path
import zipfile

REPO=_project_path(Path(__file__)).resolve().parents[2]
assets=_project_path(REPO/'src/main/resources')
jar=_project_path(REPO/'build/libs/destiny2mod-1.0.0.jar')
sha=lambda b:hashlib.sha256(b).hexdigest()
files=[p for sub in ['models/ghost','animations/ghost','guardian_animations/ghost','textures/entity/ghost','sounds/ghost']
       for p in (assets/'assets/destiny2mod'/sub).rglob('*') if p.is_file()]
files+=list((assets/'assets/minecraft/shaders/core').glob('d2_ghost_eye.*'))
with zipfile.ZipFile(jar) as z:
    names=set(z.namelist())
    for p in files:
        entry=p.relative_to(assets).as_posix()
        assert entry in names,entry
        assert sha(p.read_bytes())==sha(z.read(entry)),entry
    for cls in ['GhostRenderer','GhostEyeMaterial','GhostNativeAssets','GhostFirstPerson','GhostHands','GhostThirdPerson','GhostPlayerLayer','GhostOverlay','GhostClient']:
        assert f'com/atlanticpho/destiny2mod/client/ghost/{cls}.class' in names,cls
    for lang in ['zh_cn','en_us']:
        entry=f'assets/destiny2mod/lang/{lang}.json'
        assert sha((assets/entry).read_bytes())==sha(z.read(entry)),entry
    assert not any('/gametest/' in n.lower() for n in names)
report=dict(jar=str(jar),bytes=jar.stat().st_size,sha256=sha(jar.read_bytes()),requiredEntriesPresent=True,
            gameTestsIncluded=False,ghostAudioFiles=sum(p.suffix=='.ogg' for p in files),
            ghostResourceFiles=len(files),allGhostResourceHashesMatch=True,eyeShaderIncluded=True)
(_project_path(REPO/'docs/ghost/build_verification.json')).write_text(json.dumps(report,indent=2)+'\n')
print(json.dumps(report,indent=2))
