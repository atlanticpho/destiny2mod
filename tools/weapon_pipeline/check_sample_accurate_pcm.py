"""Compile/run byte-exact PCM seam regression against current production classes.

Use the Gradle-resolved classpath, not a stale or stubbed Minecraft audio API.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import hashlib
import json
import subprocess


def run():
    repo=Path.cwd().resolve()
    out=_project_path(repo/'build/business-gapless-20261009/pcm-seams')
    out.mkdir(parents=True,exist_ok=True)
    java=_project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin'))
    classpath=(_project_path(repo/'build/animation-system-checks/classpath.txt')).read_text(encoding='utf-8')
    source=_project_path(repo/'tools/weapon_pipeline/fixtures/NativeSampleAccurateCheck.java')
    args=out/'javac.args'
    args.write_text('\n'.join(['-encoding','UTF-8','-cp','"'+classpath.replace('\\','/')+'"',
        '-d','"'+str(out).replace('\\','/')+'"','"'+str(source).replace('\\','/')+'"']),encoding='utf-8')
    subprocess.run([str(java/'javac.exe'),'@'+str(args)],check=True)
    result=subprocess.run([str(java/'java.exe'),'-cp',str(out)+';'+classpath,'NativeSampleAccurateCheck'],check=True,capture_output=True,text=True)
    production=_project_path(repo/'src/main/java/com/atlanticpho/destiny2mod/client/sound/NativeSampleAccurateStream.java')
    receipt=dict(status='PASS',actual_production_pcm_stream=True,source_sha256=hashlib.sha256(production.read_bytes()).hexdigest(),
        original_wwise_scheduler_executed=False,output=result.stdout.strip())
    (out/'acceptance.json').write_text(json.dumps(receipt,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(receipt,indent=2))


if __name__=='__main__':run()
