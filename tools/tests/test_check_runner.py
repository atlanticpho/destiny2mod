"""Check suite isolation without starting Java or a game client."""

import contextlib
import io
import json
from pathlib import Path
import subprocess
import tempfile
import unittest
from unittest.mock import patch

from tools.tests import run_animation_system_checks as runner


class CheckRunnerTests(unittest.TestCase):
    def setUp(self):
        self.directory = tempfile.TemporaryDirectory()
        self.addCleanup(self.directory.cleanup)
        self.root = Path(self.directory.name)
        self.out = self.root / 'build/animation-system-checks'
        self.out.mkdir(parents=True)
        (self.out / 'classpath.txt').write_text('current-gradle-classes', encoding='utf-8')
        (self.root / 'tools/tests').mkdir(parents=True)
        for target, value in [('ROOT', self.root), ('OUT', self.out)]:
            mock = patch.object(runner, target, value)
            mock.start()
            self.addCleanup(mock.stop)
        self.java = patch.object(runner.shutil, 'which', side_effect=lambda name: name)
        self.java.start()
        self.addCleanup(self.java.stop)

    def source(self, name, package=''):
        text = ('package ' + package + ';\n' if package else '')
        text += 'public final class ' + name + ' {}\n'
        (self.root / 'tools/tests' / (name + '.java')).write_text(text, encoding='utf-8')

    def run_checks(self, names, arguments):
        with contextlib.redirect_stdout(io.StringIO()):
            return runner.run_checks(names, arguments)

    def test_all_required_sources_are_checked_before_any_compilation(self):
        self.source('Present')
        with patch.object(runner.subprocess, 'run') as command:
            with self.assertRaisesRegex(ValueError, 'Missing check source'):
                self.run_checks(('Present', 'Missing'), {})
        command.assert_not_called()

    def test_failed_compile_does_not_run_stale_classes(self):
        self.source('CompileFailure')
        with patch.object(runner.subprocess, 'run', return_value=
                          subprocess.CompletedProcess([], 1, '', 'compile failed')) as command:
            self.assertEqual(self.run_checks(('CompileFailure',), {}), 1)
        self.assertEqual(command.call_count, 1)
        result = json.loads((self.out / 'results.json').read_text(encoding='utf-8'))
        self.assertFalse(result[0]['passed'])
        self.assertEqual(result[0]['stage'], 'compile')

    def test_packaged_check_runs_its_real_main_class_and_suite_arguments(self):
        self.source('CameraCheck', 'com.example.render')
        with patch.object(runner.subprocess, 'run', return_value=
                          subprocess.CompletedProcess([], 0, 'passed', '')) as command:
            self.assertEqual(self.run_checks(('CameraCheck',), {'CameraCheck': ['actual-input']}), 0)
        runtime = command.call_args_list[1].args[0]
        self.assertEqual(runtime[-2:], ['com.example.render.CameraCheck', 'actual-input'])

    def test_empty_classpath_is_a_failure_before_any_compilation(self):
        self.source('Present')
        (self.out / 'classpath.txt').write_text('', encoding='utf-8')
        with patch.object(runner.subprocess, 'run') as command:
            with self.assertRaisesRegex(ValueError, 'classpath is empty'):
                self.run_checks(('Present',), {})
        command.assert_not_called()

    def test_code_only_check_receives_no_implicit_clip_argument(self):
        self.source('AbilityChecks')
        with patch.object(runner.subprocess, 'run', return_value=
                          subprocess.CompletedProcess([], 0, 'passed', '')) as command:
            self.assertEqual(self.run_checks(('AbilityChecks',), None), 0)
        self.assertEqual(command.call_args_list[1].args[0][-1], 'AbilityChecks')

    def test_animation_reader_receives_the_current_clip_directory(self):
        self.source('GuardianActionCompositionChecks')
        with patch.object(runner.subprocess, 'run', return_value=
                          subprocess.CompletedProcess([], 0, 'passed', '')) as command:
            self.assertEqual(self.run_checks(('GuardianActionCompositionChecks',), None), 0)
        self.assertEqual(command.call_args_list[1].args[0][-1], str(runner.CLIPS))


if __name__ == '__main__':
    unittest.main()
