"""Execute the production request lease logic; no Minecraft or historical exporter fixture."""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path

import hashlib
import json
from pathlib import Path
import shutil
import subprocess

ROOT = _project_path(Path(__file__)).resolve().parents[2]
OUT = _project_path(ROOT / "build/skin-restore-20261009/request-tests")
SOURCE = _project_path(ROOT / "src/main/java/com/atlanticpho/destiny2mod/client/skin/SkinLoadRequests.java")
RUNNER = r"""package com.atlanticpho.destiny2mod.client.skin;
public final class SkinLoadRequestsRegression {
    private static int assertions;
    private static void check(boolean condition,String label){
        assertions++;if(!condition)throw new AssertionError(label);
    }
    public static void main(String[] args){
        var loads=new SkinLoadRequests<String>();
        var first=loads.begin("a",1,0);
        check(first!=null&&loads.begin("a",1,0)==null,"one active attempt per generation");
        var next=loads.begin("a",2,0);
        check(next!=null&&next!=first,"stale generation does not block render retry");
        loads.succeeded("a",first,2);
        check(loads.begin("a",2,0)==null,"old completion cannot erase the new lease");
        check(!loads.failed("a",first,2,0)&&!loads.hasFailed("a",2),"old error cannot poison current request");
        check(loads.failed("a",next,2,10)&&loads.hasFailed("a",2),"current failure records status and first warning");
        check(loads.begin("a",2,2009)==null,"failed attempt backs off without flooding the executor");
        var retry=loads.begin("a",2,2010);
        check(retry!=null,"transient failure recovers without an appearance UI");
        check(!loads.failed("a",retry,2,2010),"repeated failure does not flood warning logs");
        retry=loads.begin("a",2,4010);
        loads.succeeded("a",retry,2);
        check(!loads.hasFailed("a",2),"successful retry clears failure status");
        var beforeClear=loads.begin("a",2,4010);
        loads.clear();
        var afterClear=loads.begin("a",2,4010);
        check(afterClear!=null&&afterClear!=beforeClear,"clear creates a unique attempt even in the same generation");
        loads.succeeded("a",beforeClear,2);
        check(loads.begin("a",2,4010)==null,"pre-clear completion cannot erase post-clear lease");
        check(!loads.failed("a",beforeClear,2,4010)&&!loads.hasFailed("a",2),"pre-clear error cannot replace post-clear state");
        var other=loads.begin("b",2,0);
        check(other!=null,"independent weapon/shader request is not blocked");
        var newer=loads.begin("a",3,0);
        check(newer!=null&&!loads.hasFailed("a",3),"new resource generation ignores old failure/backoff");
        check(!loads.failed("a",afterClear,3,0)&&loads.begin("a",3,0)==null,"cross-generation late failure preserves new lease");
        System.out.println("SkinLoadRequests PASS assertions="+assertions);
    }
}
"""


def main() -> None:
    javac = shutil.which("javac")
    java = shutil.which("java")
    if not javac or not java:
        raise SystemExit("Java 21 javac/java are required")
    runner = OUT / "src/com/atlanticpho/destiny2mod/client/skin/SkinLoadRequestsRegression.java"
    runner.parent.mkdir(parents=True, exist_ok=True)
    runner.write_text(RUNNER, encoding="utf-8")
    classes = OUT / "classes"
    classes.mkdir(exist_ok=True)
    subprocess.run([javac, "-encoding", "UTF-8", "-d", str(classes), str(SOURCE), str(runner)], check=True)
    result = subprocess.run([java, "-cp", str(classes), "com.atlanticpho.destiny2mod.client.skin.SkinLoadRequestsRegression"], check=True, capture_output=True, text=True)
    receipt = {"status": "PASS", "kind": "production_java_request_state_regression", "source": str(SOURCE.relative_to(ROOT)), "source_sha256": hashlib.sha256(SOURCE.read_bytes()).hexdigest(), "output": result.stdout.strip(), "boundaries": "No Minecraft rendering, real logout/rejoin, GPU upload or persistence acceptance; those require the real client helper."}
    (OUT / "receipt.json").write_text(json.dumps(receipt, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(receipt, indent=2))


if __name__ == "__main__":
    main()
