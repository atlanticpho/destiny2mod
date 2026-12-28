"""CPU verification: actual installed Iris preprocessor, source gates, rigid-root math.

Does not launch Minecraft/Gradle, alter a shaderpack/config, or claim visual acceptance.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import re
import subprocess
import zipfile
from pathlib import Path, PurePosixPath

ROOT = _project_path(Path(__file__)).resolve().parents[2]
JAVA = _project_path(Path("C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin"))
IRIS = _project_path(Path("E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/mods/iris-neoforge-1.8.14-beta.1+mc1.21.1.jar"))
USER_PACK = _project_path(Path("E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/shaderpacks/photon_v1.3a + Clrwl_1.0.5.zip"))

def sha(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()

def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--output", type=Path, default=_project_path(ROOT/"build/weapon-hand-temporal-20261009"))
    args = ap.parse_args(); out = args.output.resolve(); out.mkdir(parents=True,exist_ok=True)
    oldargs = _project_path(ROOT/"build/weapon-layer-frame-20261009/static-emission/javac.args")
    entries = [s[1:-1] if s.startswith('"') and s.endswith('"') else s for s in oldargs.read_text(encoding="utf-8").splitlines()]
    cp = entries[entries.index("-classpath")+1]
    nested=[]
    with zipfile.ZipFile(IRIS) as z:
        for n in z.namelist():
            if n.endswith("/jcpp-1.4.14.jar"):
                p=out/PurePosixPath(n).name;p.write_bytes(z.read(n));nested.append(p)
    runtime_cp = ";".join([str(out/"classes"),str(IRIS),*(str(p) for p in nested),cp])
    production=_project_path(ROOT/"src/main/java/com/atlanticpho/destiny2mod")
    sources=[production/f for f in ["client/render/PhotonShaderSource.java","client/render/PhotonHandTemporalPatch.java","client/render/WeaponHandTemporalState.java","client/render/IrisWeaponTemporalBridge.java","mixin/client/IrisWeaponTemporalSourceMixin.java","mixin/client/IrisWeaponTemporalUniformMixin.java"]]
    sources.append(_project_path(ROOT/"tools/weapon_pipeline/tests/WeaponHandTemporalChecks.java"))
    javac=["--release","21","-proc:none","-sourcepath","","-classpath",runtime_cp,"-d",str(out/"classes"),*(str(p) for p in sources)]
    argfile=out/"checks-javac.args"
    argfile.write_text("\n".join('"'+a.replace("\\","/")+'"' for a in javac),encoding="utf-8")
    subprocess.run([str(JAVA/"javac.exe"),"@"+str(argfile)],cwd=ROOT,check=True)
    pack_receipts=[];expanded_paths=[]
    for label,pack in [("user-photon-clrwl",USER_PACK),("dev-photon",_project_path(ROOT/"build/fallen-client-smoke/shaderpacks/photon_v1.3a.zip"))]:
        with zipfile.ZipFile(pack) as z:
            entry="shaders/world0/composite4.fsh"
            entries_=[n for n in z.namelist() if n.endswith(".fsh") and b'/program/c4_taa_exposure.fsh' in z.read(n)]
            entry=next((n for n in entries_ if "/world0/" in n),entries_[0])
            def expand(n: str, ancestors: tuple[str,...]=()) -> str:
                if n in ancestors: raise AssertionError(f"Recursive include: {n}")
                s=z.read(n).decode("utf-8")
                def include(m: re.Match) -> str:
                    name=m.group(1)
                    target="shaders"+name if name.startswith("/") else str(PurePosixPath(n).parent/name)
                    return expand(target,(*ancestors,n))
                return re.sub(r'^\s*#include\s+"([^"]+)".*$',include,s,flags=re.M)
            expanded=expand(entry);p=out/(label+".expanded.glsl");p.write_text(expanded,encoding="utf-8");expanded_paths.append(p)
        pack_receipts.append({"label":label,"path":str(pack),"sha256":sha(pack),"entry":entry,"include_expanded_sha256":sha(p)})
    result=subprocess.run([str(JAVA/"java.exe"),"-cp",runtime_cp,"WeaponHandTemporalChecks",*(str(p) for p in expanded_paths)],cwd=ROOT,text=True,capture_output=True)
    (out/"checks.log").write_text(result.stdout+result.stderr,encoding="utf-8")
    print(result.stdout+result.stderr);result.check_returncode()
    receipt={"status":"passed","scope":"CPU source transformation gates + actual Iris JCPP + rigid-root numerical mapping; no GL or visual claim","iris_sha256":sha(IRIS),"packs":pack_receipts,"sources":{str(p.relative_to(ROOT)):sha(p) for p in sources},"output":result.stdout.strip()}
    (out/"checks-receipt.json").write_text(json.dumps(receipt,ensure_ascii=False,indent=2),encoding="utf-8")
    print(out/"checks-receipt.json")

if __name__=="__main__": main()
