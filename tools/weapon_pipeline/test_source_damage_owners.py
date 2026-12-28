import json
import os
from pathlib import Path
import struct
import unittest
from unittest.mock import patch

from source_damage_owners import classify, trace


def fixture(schema=0x80803F70):
    b=bytearray(0x240)
    struct.pack_into('<Q',b,0,len(b))
    struct.pack_into('<q',b,16,0xb0-16)
    struct.pack_into('<q',b,24,0xe0-24)
    struct.pack_into('<I',b,0xac,0x80803F6F)
    struct.pack_into('<I',b,0xdc,schema)
    struct.pack_into('<IIQ',b,0xb0,0x80C3FC54,schema,0xe0)
    struct.pack_into('<IIQ',b,0xe0,0x80C3FC54,0x80803F6F,0xb0)
    return b


class OwnerTests(unittest.TestCase):
    def test_self_identity_is_not_a_call(self):
        b=fixture()
        for at in (0xb0,0xe0):
            self.assertEqual('component_identity',classify(b,'80C3FC54',at,'80C3FC54')['kind'])
        struct.pack_into('<Q',b,0xe8,0xe0)
        with self.assertRaises(ValueError):classify(b,'80C3FC54',0xe0,'80C3FC54')

    def test_only_exact_node_field_is_bound(self):
        b=fixture(0x80808179);struct.pack_into('<IIQ',b,0x130,0x80C3FC54,1,0)
        node=dict(offset=0x100,schema='80803F2F')
        with patch('source_damage_owners.sequence_nodes',return_value=[node]):
            self.assertEqual('sequence_node_reference',classify(b,'80C3FC58',0x130,'80C3FC54')['kind'])
            node['offset']-=8
            self.assertEqual('unresolved_sequence_reference',classify(b,'80C3FC58',0x130,'80C3FC54')['kind'])

    def test_nested_record_does_not_invent_nearest_node_ownership(self):
        b=fixture(0x80808179)
        struct.pack_into('<I',b,0x174,0x80803F33)
        struct.pack_into('<IIQ',b,0x180,0x80C3FC54,1,0)
        struct.pack_into('<q',b,0x158,0x20)
        with patch('source_damage_owners.sequence_nodes',return_value=[dict(offset=0x100,schema='80803F24')]):
            r=classify(b,'80C3FC58',0x180,'80C3FC54')
            self.assertEqual('sequence_nested_record_reference',r['kind'])
            self.assertFalse(r['owning_node_resolved'])
            self.assertIn(0x158,r['relative_pointer_candidates'])

    @unittest.skipUnless(os.environ.get('D2_DAMAGE_OWNER_REPORT'),'Requires original owner extracts')
    def test_original_owners_do_not_enable_target_response(self):
        p=Path(os.environ['D2_DAMAGE_OWNER_REPORT'])
        r=trace(json.loads(p.read_text(encoding='utf-8-sig')),p.parent/'raw',p.parent.parent/'references/raw')
        self.assertEqual(9,r['distinct_targets'])
        self.assertEqual(9,r['external_owner_count'])
        self.assertEqual(18,r['reference_counts']['component_identity'])
        self.assertFalse(r['runtime_installable'])
        self.assertNotIn('unresolved_reference',r['reference_counts'])


if __name__=='__main__':unittest.main()
