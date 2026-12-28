"""Verify the actual built JAR against the saved Fallen resources and classes."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import hashlib, json, zipfile

ROOT=_project_path(Path(__file__)).resolve().parents[2]
jar=_project_path(ROOT/'build/libs/destiny2mod-1.0.0.jar')
resources=_project_path(ROOT/'src/main/resources')
paths=sorted((resources/'assets/destiny2mod/geo/fallen').glob('*.geo.json'))
paths+=sorted((resources/'data/destiny2mod/fallen').glob('*'))
classes=_project_path(ROOT/'build/classes/java/main')
class_paths=sorted((classes/'com/atlanticpho/destiny2mod/enemy/fallen').glob('*.class'))
class_paths+=sorted((classes/'com/atlanticpho/destiny2mod/client/render/enemy').glob('FallenInfantry*.class'))
assert len(paths)==28 and class_paths
with zipfile.ZipFile(jar) as archive:
    for p in paths:assert archive.read(p.relative_to(resources).as_posix())==p.read_bytes(),p
    for p in class_paths:assert archive.read(p.relative_to(classes).as_posix())==p.read_bytes(),p
    assert not any('/gametest/' in name for name in archive.namelist())
manifest=json.loads((_project_path(ROOT/'tools/fallen_integration/asset_manifest.json')).read_text())
for row in manifest:assert hashlib.sha256(_project_path(Path(row['source'])).read_bytes()).hexdigest()==row['sha256']
report=dict(status='PASS',artifact=str(jar),bytes=jar.stat().st_size,sha256=hashlib.sha256(jar.read_bytes()).hexdigest(),
            verified_resources=len(paths),verified_production_classes=len(class_paths),
            production_classes_match=True,test_classes_excluded=True,model_manifest_hashes_match=True)
(_project_path(ROOT/'tools/fallen_integration/native_release_validation.json')).write_text(json.dumps(report,indent=2))
print(json.dumps(report,indent=2))
