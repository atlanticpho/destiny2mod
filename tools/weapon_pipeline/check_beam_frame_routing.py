"""Run the production frame gate for vanilla and reversed Iris hand ordering."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib,json,subprocess
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[2]
JAVA=_project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin'))
OUT=_project_path(ROOT/'build/projectile-frame-repair-20261008/frame-routing')
OUT.mkdir(parents=True,exist_ok=True)
sources=[_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/BeamFrameRouting.java'),_project_path(ROOT/'tools/weapon_pipeline/fixtures/BeamFrameRoutingCheck.java')]
subprocess.run([str(JAVA/'javac.exe'),'-d',str(OUT),*[str(p) for p in sources]],check=True)
result=subprocess.run([str(JAVA/'java.exe'),'-cp',str(OUT),'BeamFrameRoutingCheck'],check=True,capture_output=True,text=True)
data=json.loads(result.stdout)
data['source_sha256']={str(p.relative_to(ROOT)).replace('\\','/'):hashlib.sha256(p.read_bytes()).hexdigest() for p in sources}
(OUT/'receipt.json').write_text(json.dumps(data,indent=2)+'\n')
print(json.dumps(data))
