import json,tempfile,unittest
from pathlib import Path
from resource_install import commit,replace_file,verify_owned_replacements,digest

class ResourceInstallTests(unittest.TestCase):
    def test_shared_edit_after_merge_is_preserved(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);resources=root/'resources';resources.mkdir()
            target=resources/'registry.json';target.write_text('[]')
            baseline={target:digest(target)}
            target.write_text('[{"id":"parallel_edit"}]')
            with self.assertRaisesRegex(ValueError,'after plan preparation'):
                commit([],{target:[{'id':'batch'}]},resources,root/'backup',expected_before=baseline)
            self.assertEqual(json.loads(target.read_text()),[{'id':'parallel_edit'}])
    def test_owned_file_created_after_absence_check_is_preserved(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);resources=root/'resources';resources.mkdir()
            target=resources/'mesh';source=root/'source';source.write_text('generated')
            copies=[(source,target)];baseline=verify_owned_replacements(copies,[])
            target.write_text('parallel model')
            with self.assertRaisesRegex(ValueError,'after plan preparation'):
                commit(copies,{},resources,root/'backup',expected_before=baseline)
            self.assertEqual(target.read_text(),'parallel model')
    def test_user_edit_requires_current_input_baseline(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);target=root/'target';target.write_text('installed')
            previous=[dict(path=str(target),sha256=digest(target))]
            source=root/'source';source.write_text('regenerated')
            verify_owned_replacements([(source,target)],previous)
            target.write_text('user adjustment')
            with self.assertRaises(ValueError):verify_owned_replacements([(source,target)],previous)
            self.assertEqual(target.read_text(),'user adjustment')
            verify_owned_replacements([(source,target)],previous,[dict(path=str(target),sha256=digest(target))])
    def test_missing_input_does_not_publish(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);resources=root/'resources';resources.mkdir();target=resources/'registry.json';target.write_text('old')
            with self.assertRaises(FileNotFoundError):commit([(root/'missing',resources/'texture.png')],{target:[]},resources,root/'backup')
            self.assertEqual(target.read_text(),'old')
    def test_failure_restores_previous_and_removes_new(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);resources=root/'resources';resources.mkdir();a=resources/'a';a.write_text('old');source=root/'source';source.write_text('new')
            def fail(source,target):
                if target.name=='registry.json':raise OSError('injected write failure')
                replace_file(source,target)
            with self.assertRaises(OSError):commit([(source,a),(source,resources/'b')],{resources/'registry.json':[]},resources,root/'backup',replace=fail)
            self.assertEqual(a.read_text(),'old');self.assertFalse((resources/'b').exists())
            self.assertEqual(json.loads((root/'backup/transaction.json').read_text())['state'],'rolled_back')
    def test_all_files_and_shared_json_commit(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);resources=root/'resources';source=root/'source';source.write_text('native')
            commit([(source,resources/'texture')],{resources/'registry.json':[{'id':'new'}]},resources,root/'backup')
            self.assertEqual((resources/'texture').read_text(),'native')
            self.assertEqual(json.loads((resources/'registry.json').read_text()),[{'id':'new'}])
    def test_duplicate_conflict_is_rejected_before_write(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);resources=root/'resources';a=root/'a';a.write_text('a');b=root/'b';b.write_text('b')
            with self.assertRaises(ValueError):commit([(a,resources/'x'),(b,resources/'x')],{},resources,root/'backup')
            self.assertFalse((resources/'x').exists())

if __name__=='__main__':unittest.main()
