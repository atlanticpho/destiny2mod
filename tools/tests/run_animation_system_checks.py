"""Run selected offline checks against the current Gradle output, without a game window.

First run: gradlew classes writeGuardianCheckClasspath
No game bootstrap, external code download, source/resource editing, or silent test skips.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import os
import re
import shutil
import subprocess
import sys
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[2]
OUT = _project_path(ROOT / 'build/animation-system-checks')
CLIPS = _project_path(ROOT / 'src/main/resources/assets/destiny2mod/guardian_animations')
CLIP_READERS = frozenset(('GuardianMovementChecks', 'GuardianActionCompositionChecks',
                          'GuardianActionPlaybackChecks', 'HunterRuntimeChecks'))


def current_classpath():
    """Read the classpath exported by the current Gradle classes task."""
    classpath_file = OUT / 'classpath.txt'
    if not classpath_file.exists():
        raise ValueError('Run gradlew classes writeGuardianCheckClasspath first.')
    classpath = classpath_file.read_text(encoding='utf-8').strip()
    if not classpath:
        raise ValueError('Current Gradle check classpath is empty: ' + str(classpath_file))
    return classpath


def run_checks(tests, arguments_by_test=None):
    """Use current Gradle classes for every suite; never skip a missing check.

    Only animation readers take the clip directory. Rule and codec checks run
    without implicit arguments; other suites can supply an explicit mapping.
    """
    classpath = current_classpath()
    java, javac = shutil.which('java'), shutil.which('javac')
    if not java or not javac:
        raise ValueError('Java 21 java and javac must be on PATH.')
    checks = []
    for name in tests:
        if not name.isidentifier():
            raise ValueError('Invalid check class name: ' + name)
        source = ROOT / 'tools/tests' / (name + '.java')
        if not source.is_file():
            raise ValueError('Missing check source: ' + str(source))
        package = re.search(r'^\s*package\s+([\w.$]+)\s*;',
                            source.read_text(encoding='utf-8-sig'), re.MULTILINE)
        main_class = package.group(1) + '.' + name if package else name
        if arguments_by_test is None:
            arguments = [str(CLIPS)] if name in CLIP_READERS else []
        else:
            arguments = list(arguments_by_test.get(name, ()))
        checks.append((name, source, main_class, arguments))
    OUT.mkdir(parents=True, exist_ok=True)
    results = []
    for name, source, main_class, arguments in checks:
        compile_result = subprocess.run([javac, '-proc:none', '--release', '21', '-encoding', 'UTF-8', '-cp', classpath,
                                         '-d', str(OUT), str(source)], cwd=ROOT, capture_output=True,
                                        text=True, encoding='utf-8', errors='replace')
        log = compile_result.stdout + compile_result.stderr
        passed = False
        stage = 'compile'
        if compile_result.returncode == 0:
            stage = 'run'
            result = subprocess.run([java, '-cp', str(OUT) + os.pathsep + classpath, main_class, *arguments],
                                    cwd=ROOT, capture_output=True, text=True,
                                    encoding='utf-8', errors='replace')
            log += result.stdout + result.stderr
            passed = result.returncode == 0
        (OUT / (name + '.log')).write_text(log, encoding='utf-8')
        print(('PASS ' if passed else 'FAIL ') + name + ': ' +
              (log.strip().splitlines()[-1] if log.strip() else stage))
        if not passed:
            print(log[-6000:])
        results.append({'test': name, 'main_class': main_class, 'passed': passed, 'stage': stage})
    (OUT / 'results.json').write_text(json.dumps(results, indent=2) + '\n', encoding='utf-8')
    return 0 if all(r['passed'] for r in results) else 1


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('tests', nargs='+', help='Standalone Java check class names in tools/tests')
    args = parser.parse_args()
    try:
        return run_checks(args.tests)
    except ValueError as error:
        parser.error(str(error))


if __name__ == '__main__':
    sys.exit(main())
