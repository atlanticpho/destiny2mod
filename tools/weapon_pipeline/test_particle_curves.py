import unittest
import numpy as np
from particle_curves import Machine


class ParticleCurvesTests(unittest.TestCase):
    def machine(self):return Machine(dict(defaults=[],descriptors=[],stages=[]),{},123)
    def test_narrow_bank_reads_and_writes_keep_correct_lanes(self):
        m=self.machine();m.banks[1,0]=np.array([10.,20.,30.,40.])
        np.testing.assert_equal(m.evaluate(dict(op='read',address=[1,0,1])),[10,20,30,0])
        np.testing.assert_equal(m.evaluate(dict(op='read',address=[1,0,3])),[30,40,0,0])
        m.program['stages']=[[dict(target=[1,0,3],expression=dict(op='constant',value=[5,6,7,8]))]]
        m.stage(0);np.testing.assert_equal(m.banks[1,0],[10,20,5,6])
    def test_missing_runtime_input_does_not_become_zero(self):
        m=self.machine()
        for node in [dict(op='channel',key='unbound'),dict(op='read',address=[5,0,0])]:
            with self.assertRaises(ValueError):m.evaluate(node)
    def test_source_polynomial_and_lerp_operand_order(self):
        m=self.machine();c=lambda v:dict(op='constant',value=v)
        np.testing.assert_allclose(m.evaluate(dict(op='cubic',args=[c([.5]*4),c([2,3,4,5])])),[8]*4)
        np.testing.assert_allclose(m.evaluate(dict(op='lerp',args=[c([10]*4),c([2]*4),c([.25]*4)])),[4]*4)
    def test_gradient8_boundaries_and_collapsed_intervals(self):
        m=self.machine();constants=[[1,2,3,4]]+np.eye(4).tolist()+np.eye(4).tolist()+[[0,.25,.5,.75],[1,1,1,1]]
        def gradient(x):return m.evaluate(dict(op='gradient8',constants=constants,arg=dict(op='constant',value=[x]*4)))
        np.testing.assert_equal(gradient(-1),[1,2,3,4])
        np.testing.assert_equal(gradient(.5),[2,3,3,4])
        np.testing.assert_equal(gradient(1),[3,4,5,6])
    def test_smoke_lane_merges_are_not_componentwise_arithmetic(self):
        m=self.machine();a=dict(op='constant',value=[1,2,3,4]);b=dict(op='constant',value=[5,6,7,8])
        np.testing.assert_equal(m.evaluate(dict(op='merge13',args=[a,b])),[1,5,6,7])
        np.testing.assert_equal(m.evaluate(dict(op='merge22',args=[a,b])),[1,2,5,6])
        np.testing.assert_equal(m.evaluate(dict(op='splat_x',arg=b)),[5,5,5,5])
    def test_host_scalars_require_explicit_finite_binding(self):
        m=self.machine();node=dict(op='host_scalar',index=0)
        with self.assertRaisesRegex(ValueError,'Missing particle host scalar'):m.evaluate(node)
        m.channels['0']=123
        with self.assertRaises(ValueError):m.evaluate(node)
        m.host_scalars[0]=2.5
        np.testing.assert_equal(m.evaluate(node),[2.5]*4)
        m.host_scalars[0]=float('nan')
        with self.assertRaisesRegex(ValueError,'Non-finite'):m.evaluate(node)
    def test_gradient4_uses_native_collapsed_interval_epsilon(self):
        m=self.machine();c=[[1,2,3,4]]+np.eye(4).tolist()+[[0,.00005,.5,1]]
        def run(x):return m.evaluate(dict(op='gradient4',constants=c,arg=dict(op='constant',value=[x]*4)))
        np.testing.assert_equal(run(-1),[1,2,3,4])
        np.testing.assert_equal(run(0),[2,2,3,4])
        np.testing.assert_equal(run(1),[2,3,4,5])
    def test_spline8_selects_second_group_at_its_first_threshold(self):
        m=self.machine();c=np.zeros((10,4));c[3]=[1,2,3,4];c[7]=[5,6,7,8]
        c[8]=[0,.125,.25,.375];c[9]=[.5,.625,.75,.875]
        def run(x):return m.evaluate(dict(op='spline8',constants=c.tolist(),arg=dict(op='constant',value=[x]*4)))
        np.testing.assert_equal(run(.499),[4]*4)
        np.testing.assert_equal(run(.5),[5]*4)
        np.testing.assert_equal(run(.875),[8]*4)
    def test_indexed_noise_is_not_birth_rng_and_does_not_consume_seed(self):
        m=self.machine();seed=m.seed
        def run(op,x):return m.evaluate(dict(op=op,arg=dict(op='constant',value=[x,9,8,7])))
        np.testing.assert_equal(run('indexed_random',.1),run('indexed_random',.9))
        self.assertFalse(np.array_equal(run('jitter',.1),run('jitter',.9)))
        self.assertEqual(m.seed,seed)

if __name__=='__main__':unittest.main()
