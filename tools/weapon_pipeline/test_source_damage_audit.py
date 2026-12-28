import struct
import tempfile
from pathlib import Path
import unittest
from source_damage_audit import registry_labels,audit


class DamageAuditTests(unittest.TestCase):
    def fixture(self):
        b=bytearray(0x58)
        struct.pack_into('<QQq',b,0,len(b),2,0x30)
        struct.pack_into('<IQII',b,0x3c,0x80809FB8,2,0x80800070,0)
        struct.pack_into('<II',b,0x50,0x12345678,0xABCDEF01)
        return b

    def test_typed_index_is_not_a_damage_number(self):
        self.assertEqual([dict(index=0,hash='12345678',offset=0x50),
                          dict(index=1,hash='ABCDEF01',offset=0x54)],registry_labels(self.fixture()))

    def test_reject_corrupted_array_and_pointer(self):
        for offset,fmt,value in [(0,'Q',1),(16,'q',-100),(0x48,'I',0),(0x40,'Q',3)]:
            b=self.fixture();struct.pack_into('<'+fmt,b,offset,value)
            with self.assertRaises(ValueError):registry_labels(b)

    def test_verified_occurrence_never_enables_runtime(self):
        with tempfile.TemporaryDirectory() as temp:
            Path(temp,'TEST.bin').write_bytes(self.fixture())
            report=dict(checked=1,matches=[dict(hash='TEST',reference='808097A2',size=0x58,package='test',
                links=[dict(target='ABCDEF01',width=4,offset=0x54)])])
            result=audit(report,temp,['ABCDEF01'])
            self.assertFalse(result['runtime_installable'])
            self.assertFalse(result['evidence'][0]['coefficient_semantics_verified'])
            self.assertEqual(1,result['evidence'][0]['matched_entries'][0]['index'])
            report['matches'][0]['links'][0]['offset']=0x50
            with self.assertRaises(ValueError):audit(report,temp,['ABCDEF01'])


if __name__=='__main__':unittest.main()
