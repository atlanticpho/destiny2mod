import unittest
import numpy as np
from scipy.spatial.transform import Rotation
from source_ads_reference import Reference,adapt_controls
from complete_mountaintop_motion import control_matrices


class SourceAdsReferenceTests(unittest.TestCase):
    def controls(self,n):
        a=np.zeros((n,8));a[:,3]=1;a[:,7]=1;return a

    def test_constant_basis_keeps_every_relative_delta_and_internal_tail(self):
        source=self.controls(3);target=source.copy()
        source[:,:4]=Rotation.from_euler('xyz',[[.1,.2,.3],[0,0,0],[.4,0,0]]).as_quat()
        target[:,:4]=Rotation.from_euler('xyz',[[.3,-.2,.1],[0,0,0],[.4,.1,0]]).as_quat()
        source[:,4:7]=[[.2,.4,.6],[0,0,0],[.1,0,0]]
        target[:,4:7]=[[.7,.2,.3],[0,0,0],[.4,0,0]]
        ref=Reference(dict(policy='recorded_shared_ads_control_basis'),source,target)
        samples=np.repeat(self.controls(5)[None,...],9,axis=0)
        samples[:,0,:4]=Rotation.from_euler('y',np.linspace(0,.8,9)[:,None]).as_quat()
        samples[:,0,4]=np.linspace(0,2,9);samples[:,1,5]=np.linspace(0,1,9)
        samples[:,4,6]=np.linspace(0,-.5,9)
        before=samples.copy();mapped,proof=adapt_controls(ref,samples,3)
        self.assertTrue(np.array_equal(before,samples))
        self.assertTrue(np.array_equal(mapped[:,3:],samples[:,3:]))
        self.assertLess(proof['relative_control_delta_error'],1e-12)
        self.assertGreater(np.max(abs(mapped[:,:3]-samples[:,:3])),.1)

    def test_excluded_root_must_be_actual_rig_default_not_guessed_keys(self):
        source=self.controls(3);target=source.copy();target[2,6]=.01
        ref=Reference(dict(policy='recorded_shared_ads_control_basis'),source,target)
        rest=self.controls(5);batch=np.repeat(rest[None,...],2,axis=0)
        with self.assertRaisesRegex(ValueError,'verified source rig defaults'):
            adapt_controls(ref,batch,2)
        result,evidence=adapt_controls(ref,batch,2,rest)
        self.assertEqual(evidence['default_controls_mapped'],1)
        self.assertAlmostEqual(result[0,2,6],.01)
        batch[0,2,6]=.00001
        with self.assertRaisesRegex(ValueError,'not the original rig defaults'):
            adapt_controls(ref,batch,2,rest)

    def test_identity_is_exact_and_does_not_alias(self):
        source=self.controls(4)
        result,evidence=adapt_controls(Reference(dict(policy='identity')),source,4)
        self.assertTrue(np.array_equal(result,source));self.assertIsNot(result,source)
        self.assertEqual(evidence['relative_control_delta_error'],0)


if __name__=='__main__':unittest.main()
