"""Compile and exercise the MC palm adapter against installed original tracks."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib, json, os, subprocess
from pathlib import Path

repo=_project_path(Path(__file__)).resolve().parents[2]
output=_project_path(repo/'build/sword-repair-20261010/grip-geometry')
output.mkdir(parents=True,exist_ok=True)
original=(_project_path(repo/'build/requested-weapons-20261006/sword-runtime-check/javac.args')).read_text().splitlines()
classpath=original[original.index('-classpath')+1].strip('"')
names=['src/main/java/com/atlanticpho/destiny2mod/client/animation/SourceSwordGrip.java',
       'src/main/java/com/atlanticpho/destiny2mod/client/animation/SourceSwordGuardPose.java',
       'tools/weapon_pipeline/checks/SourceSwordGripChecks.java']
classes=output/'classes';classes.mkdir(exist_ok=True)
args=output/'javac.args'
args.write_text('\n'.join(['-proc:none','-encoding','UTF-8','-classpath','"'+classpath+'"','-d','"'+classes.as_posix()+'"',*['"'+(_project_path(repo/name)).as_posix()+'"' for name in names]])+'\n')
java=_project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin'))
subprocess.run([java/'javac.exe','@'+str(args)],cwd=repo,check=True)
subprocess.run([java/'java.exe','-classpath',str(classes)+os.pathsep+classpath,
    'com.atlanticpho.destiny2mod.client.animation.SourceSwordGripChecks',str(repo),str(output/'receipt.json')],cwd=repo,check=True)
(output/'tested-files.json').write_text(json.dumps({name:hashlib.sha256((_project_path(repo/name)).read_bytes()).hexdigest() for name in names},indent=2)+'\n')
