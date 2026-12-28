"""Compile current renderer changes and check lazy binding allocations, without Gradle/MC."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
import subprocess
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[2]
JAVA = _project_path(Path("C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin"))
OUT = _project_path(ROOT / "build/projectile-performance-20261009/sampler-check")
OUT.mkdir(parents=True, exist_ok=True)
cp = str(_project_path(ROOT / "build/classes/java/main")) + ";" + (_project_path(ROOT / "build/animation-system-checks/classpath.txt")).read_text().strip()
render = _project_path(ROOT / "src/main/java/com/atlanticpho/destiny2mod/client/render")
sources = [render / name for name in ("NativeEffectSamplerBindings.java", "NativeProjectileEffects.java", "NativeBeamEffects.java")]
sources.append(_project_path(ROOT / "tools/weapon_pipeline/checks/NativeEffectSamplerBindingChecks.java"))
subprocess.run([str(JAVA / "javac.exe"), "-proc:none", "-cp", cp, "-d", str(OUT), *map(str, sources)], check=True)
run = subprocess.run([str(JAVA / "java.exe"), "-cp", str(OUT) + ";" + cp,
                      "com.atlanticpho.destiny2mod.client.render.NativeEffectSamplerBindingChecks",
                      str(_project_path(ROOT / "src/main/resources/assets"))], check=True, capture_output=True, text=True)
receipt = json.loads(run.stdout)
receipt["plain_javac_renderers"] = "PASS"
receipt["source_sha256"] = {str(p.relative_to(ROOT)): hashlib.sha256(p.read_bytes()).hexdigest() for p in sources}
receipt["culling"] = "not_changed_without_complete_pass_bounds"
receipt["client_and_gradle_run"] = False
(OUT / "receipt.json").write_text(json.dumps(receipt, indent=2) + "\n", encoding="utf-8")
print(json.dumps(receipt, indent=2))
