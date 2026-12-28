import unittest
from unittest.mock import Mock
import numpy as np
from decode_latest import LatestRuntime


class LayerControlTests(unittest.TestCase):
    def runtime(self):
        runtime=LatestRuntime.__new__(LatestRuntime);runtime.count=2;runtime.bones=3
        runtime.rest=np.array([[0,0,0,1,1,2,3,1],[0,0,0,1,4,5,6,1]],dtype='<f4')
        memory={};runtime.u=Mock()
        runtime.u.mem_write.side_effect=lambda address,data:memory.update({address:data})
        runtime.u.mem_read.side_effect=lambda address,length:memory[address][:length]
        runtime.oracle=Mock(SOURCE=0x1000);runtime.evaluate=Mock(side_effect=AssertionError('Premature skeleton evaluation'))
        return runtime

    def header(self,mode=1):return dict(mode_raw=mode,nodes=3,channels=2,blocks=[],frames=1)

    def test_layer_never_passes_full_pose_interface(self):
        runtime=self.runtime()
        with self.assertRaisesRegex(ValueError,'explicit source base'):runtime.decode(b'data',self.header(),0)
        with self.assertRaisesRegex(ValueError,'explicit missing'):runtime.decode_controls(b'data',self.header(),0)

    def test_sparse_layer_inherits_declared_basis_without_evaluating_it(self):
        runtime=self.runtime();basis=runtime.rest.copy();basis[0,4]=17
        actual=runtime.decode_controls(b'data',self.header(),0,missing_controls=basis)
        np.testing.assert_array_equal(actual,basis);runtime.evaluate.assert_not_called()
        self.assertEqual(1,runtime.rest[0,4])

    def test_layer_rejects_wrong_basis_and_wrong_rig(self):
        runtime=self.runtime()
        with self.assertRaisesRegex(ValueError,'basis'):runtime.decode_controls(b'',self.header(),0,missing_controls=np.zeros((1,8)))
        header=self.header();header['nodes']=4
        with self.assertRaisesRegex(ValueError,'dimensions'):runtime.decode_controls(b'',header,0,missing_controls=runtime.rest)

    def test_absolute_sparse_controls_preserve_rest_default(self):
        runtime=self.runtime()
        np.testing.assert_array_equal(runtime.decode_controls(b'',self.header(0),0),runtime.rest)
