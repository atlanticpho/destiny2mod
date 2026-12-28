import struct
import unittest
from source_fire_effects import sequence_nodes


class SourceFireNullSlotsTests(unittest.TestCase):
    def test_null_particle_slots_are_preserved_as_evidence_not_resource_requests(self):
        data=bytearray(900)
        struct.pack_into('<Q',data,0,len(data))
        struct.pack_into('<q',data,24,40)
        struct.pack_into('<I',data,60,0x80808179)
        struct.pack_into('<I',data,536,1)
        struct.pack_into('<q',data,544,40)
        struct.pack_into('<I',data,584,1)
        struct.pack_into('<q',data,616,24)
        struct.pack_into('<I',data,636,0x808067B9)
        struct.pack_into('<h',data,646,-1)
        struct.pack_into('<I',data,680,3)
        struct.pack_into('<q',data,688,56)
        struct.pack_into('<I',data,744,3)
        for offset,tag in zip((776,800,824),(0xffffffff,0x80abcd12,0)):
            struct.pack_into('<I',data,offset,tag)
        node=sequence_nodes(data)[0]
        self.assertEqual(node['particle_references'],['FFFFFFFF','80ABCD12','00000000'])
        self.assertEqual(node['particles'],['80ABCD12'])
