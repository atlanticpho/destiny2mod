"""Local javac checks only; never invokes an exporter, native Oracle or Gradle."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import subprocess
from pathlib import Path


def main(repo, output):
    repo, output = _project_path(Path(repo)).resolve(), _project_path(Path(output)).resolve()
    output.mkdir(parents=True, exist_ok=True)
    jars = (repo / 'build/moddev/collectionBatchSmokeLegacyClasspath.txt').read_text(encoding='utf8').splitlines()
    artifacts = repo / 'build/moddev/artifacts'
    runtime_jars = [str(p) for p in artifacts.glob('neoforge-*.jar') if p.stem[-1].isdigit()]
    if len(runtime_jars)!=1: raise ValueError('Expected one current NeoForge runtime')
    classpath = ';'.join([str(repo/'build/classes/java/main'),*runtime_jars,*jars]).replace(chr(92),'/')
    names = [
        'src/main/java/com/atlanticpho/destiny2mod/client/animation/SourceSwordPoseCache.java',
        'src/main/java/com/atlanticpho/destiny2mod/client/animation/SourceSwordPose.java',
        'src/main/java/com/atlanticpho/destiny2mod/client/animation/SourceSwordGrip.java',
        'src/main/java/com/atlanticpho/destiny2mod/client/animation/SourceSwordGuardPose.java',
        'src/main/java/com/atlanticpho/destiny2mod/combat/SourceSwordProfile.java',
        'src/main/java/com/atlanticpho/destiny2mod/combat/SourceSwordTimeline.java',
        'tools/weapon_pipeline/checks/SourceSwordPoseCacheChecks.java',
    ]
    classes = output / 'classes'
    classes.mkdir(exist_ok=True)
    javac = output / 'javac.args'
    javac.write_text('\n'.join(['-proc:none', '-encoding', 'UTF-8', '-classpath', '"' + classpath + '"', '-d', '"' + classes.as_posix() + '"', *['"' + (_project_path(repo / name)).as_posix() + '"' for name in names]]) + '\n')
    subprocess.run(['javac', '@' + str(javac)], check=True, cwd=repo)
    runtime = output / 'java.args'
    runtime.write_text('\n'.join(['-classpath', '"' + classes.as_posix() + ';' + classpath + '"', 'com.atlanticpho.destiny2mod.client.animation.SourceSwordPoseCacheChecks', '"' + repo.as_posix() + '"', '"' + (output / 'receipt.json').as_posix() + '"']) + '\n')
    subprocess.run(['java', '@' + str(runtime)], check=True, cwd=repo)
    paths = names + ['tools/weapon_pipeline/check_sword_pose_cache.py']
    files = {name: hashlib.sha256((_project_path(repo / name)).read_bytes()).hexdigest() for name in paths}
    (output / 'files.json').write_text(json.dumps(files, indent=2) + '\n')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--repo', type=Path, default=_project_path(Path(__file__)).resolve().parents[2])
    parser.add_argument('--output', type=Path, required=True)
    args = parser.parse_args()
    main(args.repo, args.output)
