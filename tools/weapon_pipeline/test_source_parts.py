import hashlib
import json
from pathlib import Path
import tempfile
import unittest
from source_parts import renderable


class SourcePartAdmission(unittest.TestCase):
    def test_only_explicit_unchanged_part_is_excluded(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);(root/'models').mkdir();path=root/'models/AAAAAAAA.json'
            parts=[dict(index=0,material='BBBBBBBB'),dict(index=1,material='CCCCCCCC')]
            path.write_text(json.dumps(parts))
            self.assertEqual(parts,renderable(root,'AAAAAAAA',parts))
            policy=dict(schema=1,policy='omit_unresolved_surface_for_usable_preview',surfaces=[dict(
                entity='AAAAAAAA',part=1,material='CCCCCCCC',reason='Proven missing original plate',
                source_model_sha256=hashlib.sha256(path.read_bytes()).hexdigest())])
            (root/'unresolved_surface_policy.json').write_text(json.dumps(policy))
            self.assertEqual([parts[0]],renderable(root,'AAAAAAAA',parts))
            self.assertEqual(parts,json.loads(path.read_text()))
            path.write_text('changed')
            with self.assertRaisesRegex(ValueError,'stale'):renderable(root,'AAAAAAAA',parts)


if __name__=='__main__':unittest.main()
