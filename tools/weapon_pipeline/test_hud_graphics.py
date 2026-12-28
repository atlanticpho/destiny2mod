import unittest
from hud_graphics import decode, evaluate, vector_evaluate
from hud_cui_links import pointer, decode_layout


class HudGraphicsTests(unittest.TestCase):
    def test_animation_vector_construction_preserves_all_lanes(self):
        for op,expected in ((12,[1,5,6,7]),(13,[1,2,5,6]),(14,[1,2,3,5])):
            ast=decode(bytes([0x4a,0,0x4a,1,op,0x4c,0]),[],['a','b'])['expression']
            self.assertEqual(expected,vector_evaluate(ast,{'a':[1,2,3,4],'b':[5,6,7,8]}))
        ast=decode(bytes.fromhex('4a002955204c00'),[],['a'])['expression']
        self.assertEqual([-2]*4,vector_evaluate(ast,{'a':[1,2,3,4]}))

    def test_vector_length_and_noise_are_deterministic(self):
        ast=decode(bytes.fromhex('4a002d4c00'),[],['a'])['expression']
        self.assertEqual([85]*4,vector_evaluate(ast,{'a':[3,4,12,84]}))
        ast=decode(bytes.fromhex('4a00314c00'),[],['a'])['expression']
        self.assertEqual([.3152618408203125]*4,vector_evaluate(ast,{'a':3}))

    def test_native_step_includes_equal_threshold(self):
        # SK2999 VM returns 1 when input equals the threshold, despite the
        # generic enum's misleading LessThan label.
        expr=decode(bytes([0x42,0,0x4a,0,0x0a,0x4c,0]),[[1]*4],['perk'])['expression']
        self.assertEqual([0]*4,vector_evaluate(expr,{'perk':0}))
        self.assertEqual([1]*4,vector_evaluate(expr,{'perk':1}))

    def test_real_three_operand_order(self):
        code=bytes([0x42,0,0x42,1,0x42,2,0x16,0x4c,0])
        expr=decode(code,[[2,-1,5,1],[0]*4,[4]*4],[])['expression']
        self.assertEqual([2,0,4,1],vector_evaluate(expr,{}))

    def test_unknown_input_is_not_silently_zero(self):
        expr=decode(bytes([0x4a,0,0x4c,0]),[],['missing'])['expression']
        with self.assertRaises(KeyError):vector_evaluate(expr,{})

    def test_viewport_scaled_input_and_output_both_apply(self):
        row=dict(status='decoded',viewport_scaled=True,inputs=[dict(hash='fraction')],
                 **decode(bytes([0x4a,0,0x4c,0]),[],['fraction']))
        self.assertEqual(270,evaluate(row,{'fraction':0.25},reference_extent=720,viewport_extent=1080))

    def test_wrapper_rejects_nonfinite_lane_before_broadcasting_x(self):
        row=dict(status='decoded',viewport_scaled=False,inputs=[],
                 **decode(bytes([0x42,0,0x42,1,4,0x4c,0]),[[1]*4,[1,0,1,1]],[]))
        self.assertEqual(0,evaluate(row,{}))

    def test_material_extern_abi_and_unknown_opcodes_do_not_pass_as_cui(self):
        for code in [bytes([0x4a]),bytes([0xff]),bytes([0x4a,0,0,0x4c,0]),bytes([0x42,2,0x4c,0])]:
            with self.assertRaises(ValueError):decode(code,[[1]*4],['x'])

    def test_corrupt_cui_resource_and_pointer_are_rejected(self):
        with self.assertRaises(ValueError):decode_layout(bytes(0x170))
        with self.assertRaises(ValueError):pointer(b'\xff'*8,0)


if __name__=='__main__':unittest.main()
