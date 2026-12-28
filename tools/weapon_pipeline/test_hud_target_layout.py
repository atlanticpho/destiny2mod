import struct
import unittest

from hud_target_layout import decode_predicates, predicate_matches, select_layout, target_subtree


def fixture(bits=(107,),code=bytes.fromhex('4a004c00')):
    data=bytearray(0x700)
    def array(header, schema, payload, count):
        head=(len(data)+4+15)&~15
        data.extend(b'\0'*(head-len(data)))
        struct.pack_into('<Qq',data,header,count,head-header-8)
        data.extend(struct.pack('<QII',count,schema,0)+payload)
        struct.pack_into('<I',data,head-4,0x80809fb8)
        return head+16
    row=array(0x600,0x80803b64,bytes(80),1)
    array(row,0x80800009,code,len(code))
    struct.pack_into('<I',data,row+48,len(bits))
    struct.pack_into(f'<{len(bits)}H',data,row+52,*bits)
    struct.pack_into('<I',data,row+72,0x77e00439)
    return data,row


class TargetLayoutTests(unittest.TestCase):
    def test_additive_or_opcode_preserves_non_boolean_sum(self):
        from hud_graphics import decode, vector_evaluate
        expression=decode(bytes.fromhex('4a004a01064c00'),[],['a','b'])['expression']
        self.assertEqual([2,0,0,0],vector_evaluate(expression,{'a':[1,0,0,0],'b':[1,0,0,0]}))

    def test_bit_indices_are_not_material_hash_inputs_or_splatted_lanes(self):
        data,_=fixture(code=bytes.fromhex('4a0029554c00')) # select Y: always zero
        row=decode_predicates(data)[0];context=bytearray(64);context[13]=8
        self.assertFalse(predicate_matches(row,context))
        data,_=fixture();row=decode_predicates(data)[0]
        self.assertTrue(predicate_matches(row,context))
        context[13]=4
        self.assertFalse(predicate_matches(row,context))

    def test_first_match_priority_and_explicit_absence(self):
        data,_=fixture();row=decode_predicates(data)[0]
        second=dict(row,layout_key='12345678');context=bytearray(64)
        self.assertIsNone(select_layout([row,second],context))
        context[13]=8
        self.assertIs(row,select_layout([row,second],context))

    def test_corrupt_index_fast_path_schema_and_context_are_rejected(self):
        for bits in ((512,),tuple(range(9))):
            data,_=fixture(bits)
            with self.assertRaises(ValueError):decode_predicates(data)
        data,row=fixture();struct.pack_into('<I',data,row+44,1)
        with self.assertRaises(ValueError):decode_predicates(data)
        data,row=fixture();struct.pack_into('<I',data,row-8,0x80803be5)
        with self.assertRaises(ValueError):decode_predicates(data)
        data,_=fixture();row=decode_predicates(data)[0]
        with self.assertRaises(ValueError):predicate_matches(row,bytes(65))

    def test_subtree_uses_local_ids_and_excludes_previous_import_endpoint(self):
        master=dict(imports=[dict(layout='80A9F124',node_base=10,node_count=2)])
        layout=dict(nodes=[dict(node=1),dict(node=2)])
        tree=dict(edges=[dict(node=0,parent=0x7fff),dict(node=10,parent=0),
                         dict(node=50,parent=0),dict(node=11,parent=50),dict(node=12,parent=11)])
        subtree=target_subtree(master,tree,layout,'80A9F124')
        self.assertEqual([11,50,0],subtree['root_ancestry'])
        self.assertEqual([None,1],[n['parent'] for n in subtree['nodes']])
        # A child outside the advertised import range must not disappear.
        tree['edges'].append(dict(node=13,parent=12))
        with self.assertRaises(ValueError):target_subtree(master,tree,layout,'80A9F124')


if __name__=='__main__':unittest.main()
