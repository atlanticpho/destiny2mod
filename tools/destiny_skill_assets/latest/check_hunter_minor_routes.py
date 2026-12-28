"""Compile the current Hunter refund/dispatch consumers and run two bounded checks.

No game, Gradle, registry bootstrap or fake player is created. The charge check
executes the saved CompoundTag mutation used by the real dodge reward consumer.
"""
import argparse
import hashlib
import json
import subprocess
from pathlib import Path


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out', type=Path, required=True)
    ap.add_argument('--classpath-args', type=Path, required=True)
    args = ap.parse_args()
    root = Path(__file__).resolve().parents[3]
    out = args.out.resolve()
    out.mkdir(parents=True, exist_ok=True)
    classes = out / 'classes'
    classes.mkdir(exist_ok=True)
    old = [json.loads(line) for line in args.classpath_args.read_text().splitlines() if line.strip()]
    cp = old[old.index('-classpath') + 1]
    source = root / 'src/main/java/com/atlanticpho/destiny2mod'
    paths = [source / ('ability/' + name + '.java') for name in (
        'NativeMeleeGameplay', 'NativeMeleeAnimations', 'NativeHunterDodgeRewards', 'ArcClassAbilities')]
    paths += [source / 'client/animation/GuardianActionDefinitions.java']
    paths += [Path(__file__).parent / (name + '.java') for name in (
        'HunterDodgeChargeCheck', 'HunterMinorDispatchCheck')]
    java = Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin')
    compile_args = ['-proc:none', '--release', '21', '-encoding', 'UTF-8',
                    '-classpath', cp, '-sourcepath', '', '-d', str(classes), *map(str, paths)]
    argfile = out / 'javac.args'
    argfile.write_text('\n'.join(json.dumps(x) for x in compile_args), encoding='utf8')
    result = subprocess.run([str(java / 'javac.exe'), '-J-Duser.language=en', '-J-Duser.country=US',
                             '-J-Dfile.encoding=UTF-8', '@' + str(argfile)], capture_output=True, text=True, encoding='utf8', errors='replace')
    (out / 'compile.log').write_text(result.stdout + result.stderr, encoding='utf8')
    if result.returncode:
        raise RuntimeError(result.stderr)
    checks = []
    for name in ('HunterDodgeChargeCheck', 'HunterMinorDispatchCheck'):
        run_args = ['-Dfile.encoding=UTF-8', '-classpath',
                    str(classes) + ';' + str(root / 'src/main/resources') + ';' + cp,
                    'com.atlanticpho.destiny2mod.ability.' + name]
        argsfile = out / (name + '.args')
        argsfile.write_text('\n'.join(json.dumps(x) for x in run_args), encoding='utf8')
        run = subprocess.run([str(java / 'java.exe'), '@' + str(argsfile)], capture_output=True, text=True, encoding='utf8', errors='replace')
        (out / (name + '.log')).write_text(run.stdout + run.stderr, encoding='utf8')
        checks.append(dict(name=name, passed=run.returncode == 0, output=run.stdout, error=run.stderr))
    receipt = dict(compiled=True, sources=[dict(path=str(p), sha256=hashlib.sha256(p.read_bytes()).hexdigest()) for p in paths],
                   checks=checks, game_started=False, gradle_started=False, visual_acceptance=False)
    (out / 'result.json').write_text(json.dumps(receipt, ensure_ascii=False, indent=2), encoding='utf8')
    print(json.dumps(dict(compiled=True, checks=[dict(name=c['name'], passed=c['passed']) for c in checks])))
    if not all(c['passed'] for c in checks):
        raise RuntimeError('Actual Hunter minor consumer check failed; see exact logs')


if __name__ == '__main__':
    main()
