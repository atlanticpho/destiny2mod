"""Admission precedes all research artifact allocation."""

from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch

from tools import managed_research as research


class ManagedResearchTests(unittest.TestCase):
    def test_rejected_operation_does_not_inspect_output_or_create_store(self):
        def rejected():
            raise NotImplementedError('PIPE-02')

        @research.bounded_research('retired', admission=rejected)
        def operation(output):
            self.fail('Retired body executed')

        with patch.object(research, 'ArtifactStore') as store:
            with self.assertRaisesRegex(NotImplementedError, 'PIPE-02'):
                operation(None)
        store.assert_not_called()

    def test_admitted_temporary_project_keeps_original_path_semantics(self):
        calls = []

        @research.bounded_research('current', admission=lambda:calls.append('admit'))
        def operation(output):
            calls.append('run')
            return output

        with tempfile.TemporaryDirectory() as directory, patch.object(research, 'ArtifactStore') as store:
            output = Path(directory) / 'output'
            self.assertEqual(operation(output), output.resolve())
            self.assertFalse(output.exists())
        self.assertEqual(calls, ['admit', 'run'])
        store.assert_not_called()


if __name__ == '__main__':
    unittest.main()
