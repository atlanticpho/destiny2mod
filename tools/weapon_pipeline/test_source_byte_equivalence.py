import json,tempfile,unittest
from pathlib import Path
from source_byte_equivalence import build,validate

class ByteEquivalenceTests(unittest.TestCase):
    def setUp(self):
        self.tmp=tempfile.TemporaryDirectory();self.addCleanup(self.tmp.cleanup)
        self.root=Path(self.tmp.name)
        self.old=dict(hash='80ABCDEF',sha256='a'*64,bytes=512,source_version='old',status='extracted',**{'class':'80808BE0'})
        self.new={**self.old,'source_version':'new'}
        self.receipt=self.root/'old.json';self.receipt.write_text(json.dumps([self.old]))
    def proof(self):
        value=build([self.new],[self.receipt],'old');path=self.root/'proof.json'
        path.write_text(json.dumps(value));return path
    def test_identical_bytes_preserve_new_source_version(self):
        result=validate([self.new],self.proof(),'old')
        self.assertEqual(result['source_versions'],['new']);self.assertFalse(result['newer_vm_semantics_verified'])
    def test_changed_content_is_rejected(self):
        self.new['sha256']='b'*64
        with self.assertRaises(ValueError):self.proof()
    def test_wrong_class_is_rejected(self):
        self.new['class']='80809B06'
        with self.assertRaises(ValueError):self.proof()
    def test_altered_receipt_is_rejected(self):
        proof=self.proof();self.receipt.write_text('[]')
        with self.assertRaises(ValueError):validate([self.new],proof,'old')
    def test_proof_cannot_admit_additional_inputs(self):
        proof=self.proof();extra={**self.new,'hash':'80FEDCBA'}
        with self.assertRaises(ValueError):validate([self.new,extra],proof,'old')

if __name__=='__main__':unittest.main()
