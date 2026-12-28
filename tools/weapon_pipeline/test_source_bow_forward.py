import unittest
from pathlib import Path
import numpy as np
from source_bow_forward import identify,decode_tfx,ARROW_CORE,ARROW_SCENE,BODY_CORE,BODY_SCENE,TRIPLE_FLOW_CORE
from reticle_material import evaluate
from particle_curves import Machine
from convert import split_tiled_uv


def pixel(core,scene):return 'void main(){float4 r0,r1,r2,r3;uint4 bitmask,uiDest;float4 fDest;'+core+scene+'}'
def vertex(color=False):
    return ('void main(out float4 o5 : TEXCOORD8){'if color else 'void main(){')+'o3.xyzw = v3.xyxy * cb1[6].xyxy + cb1[6].zwzw; o0.xyz = r1.xyz; o4.xyz = r2.xyz + r0.xyz;'+('o5.xyzw = t0.Load(r0.x).xyzw;'if color else '')+'}'


class BowForwardTests(unittest.TestCase):
    def test_arithmetic_contract_does_not_use_weapon_material_or_program_hash(self):
        self.assertEqual((46,19),identify(pixel(ARROW_CORE,ARROW_SCENE),vertex()))
        self.assertEqual((47,16),identify(pixel(BODY_CORE,BODY_SCENE),vertex(True)))
        self.assertEqual((47,16),identify('// Any source decompiler timestamp\n'+pixel(BODY_CORE,BODY_SCENE),vertex(True)))
        self.assertEqual((52,21),identify(pixel(TRIPLE_FLOW_CORE,BODY_SCENE),vertex(True)))
        self.assertIsNone(identify(pixel(TRIPLE_FLOW_CORE.replace('t6.Sample','t5.Sample'),BODY_SCENE),vertex(True)))
    def test_changed_equation_or_unimplemented_scene_consumer_is_rejected(self):
        original=pixel(ARROW_CORE,ARROW_SCENE)
        self.assertIsNone(identify(original.replace('r0.w * r0.w','abs(r0.w)'),vertex()))
        self.assertIsNone(identify(original.replace('o0.w = 0','o0.w = 1'),vertex()))
        self.assertIsNone(identify(original.replace('return;','o0.x += 0.2;return;'),vertex()))
    def test_body_requires_real_vertex_color_interpolant(self):
        with self.assertRaisesRegex(ValueError,'vertex-color'):identify(pixel(BODY_CORE,BODY_SCENE),vertex())
    def test_gradient8_lowering_keeps_two_authored_ramp_groups(self):
        rng=np.random.default_rng(50887);machine=Machine(dict(defaults=[]),{},0)
        for _ in range(25):
            constants=rng.uniform(-2,2,(11,4)).tolist()
            constants[9]=sorted(rng.uniform(0,1,4));constants[10]=sorted(rng.uniform(0,1,4))
            for value in [-.1,0,.25,.5,.75,1,1.1,*constants[9],*constants[10]]:
                c=[[value]*4,*constants]
                vm=decode_tfx(dict(bytecode=[66,0,73,1,82,0],tfx_constants=c))
                native=machine.evaluate(dict(op='gradient8',constants=constants,arg=dict(op='constant',value=[value]*4)))
                np.testing.assert_allclose(evaluate(vm['outputs']['0']['expression'],{}),native,rtol=1e-12,atol=1e-12)
                self.assertEqual(1,len(vm['gradient8_lowerings']))
    def test_gradient8_collapsed_intervals_and_edges(self):
        c=[[0]*4,*np.eye(4).tolist(),*np.eye(4).tolist(),[0,.5,1,1],[1,1,1,1]]
        for x,want in [(0,[0,0,0,0]),(.5,[1,0,0,0]),(1,[2,2,2,2])]:
            vm=decode_tfx(dict(bytecode=[66,0,73,1,82,0],tfx_constants=[[x]*4,*c]))
            np.testing.assert_allclose(evaluate(vm['outputs']['0']['expression'],{}),want)
    def test_unknown_and_truncated_opcodes_stay_failures(self):
        for code in ([73],[255],[66,0,73,1,82,0]):
            with self.assertRaises(ValueError):decode_tfx(dict(bytecode=code,tfx_constants=[[0]*4]))
        with self.assertRaisesRegex(ValueError,'scratch'):decode_tfx(dict(bytecode=[84,255],tfx_constants=[]))
    def test_live_division_by_zero_is_not_silently_forgiven(self):
        vm=decode_tfx(dict(bytecode=[66,0,66,1,4,82,0],tfx_constants=[[.2]*4,[0]*4]))
        with self.assertRaises(ZeroDivisionError):evaluate(vm['outputs']['0']['expression'],{})
    def test_uv_tile_cut_interpolates_color_with_position(self):
        part=dict(uv=[[.5,0],[1.5,0],[.5,1]],positions=[[0,0,0],[1,0,0],[0,1,0]],normals=[[0,0,1]]*3,
            colours=[[1,0,0,1],[0,1,0,1],[0,0,1,1]],vertex_indices=[0,1,2],triangles=[[0,1,2]],weights=[dict(indices=[0],values=[255])]*3)
        result=split_tiled_uv(part,[0,0,0])
        self.assertEqual(len(result['positions']),len(result['colours']))
        found=[c for p,c in zip(result['positions'],result['colours'])if np.allclose(p,[.5,0,0])]
        self.assertTrue(found)
        for color in found:np.testing.assert_allclose(color,[.5,.5,0,1])


if __name__=='__main__':unittest.main()
