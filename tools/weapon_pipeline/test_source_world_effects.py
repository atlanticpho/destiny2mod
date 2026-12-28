import unittest
import numpy as np
from source_world_effects import smoke_bindings


class SmokeBindingsTests(unittest.TestCase):
    def test_low_alpha_spatial_coverage_preserves_mean(self):
        thresholds=[]
        for y in range(8):
            for x in range(8):
                n=0
                for i in range(3):n|=((((x>>i)&1)^((y>>i)&1))*2+((y>>i)&1))<<(2*(2-i))
                thresholds.append((n+.5)/64)
        self.assertEqual(len(set(thresholds)),64)
        for alpha in np.linspace(0,1/32,257):
            coverage=np.floor(alpha*32+np.array(thresholds))/32
            self.assertLessEqual(abs(coverage.mean()-alpha),1/4096+1e-9)
    def material(self):
        return dict(bytecode=[97,9,17,82,119,97,4,187,82,120,98,2,0,82,123,75,26,7,82,10],
                    tile_inputs={'9':{'role':'scale'},'4':{'role':'offset'},'2':{'role':'count'}})

    def test_texture_header_order_and_colour_register_come_from_tfx(self):
        register,headers=smoke_bindings(self.material(),True)
        self.assertEqual(register,7)
        self.assertEqual([h['role'] for h in headers],['scale','offset','count'])

    def test_unknown_op_and_wrong_extern_are_rejected(self):
        m=self.material();m['bytecode']=[255]+m['bytecode']
        with self.assertRaises(ValueError):smoke_bindings(m,True)
        m=self.material();m['bytecode'][-4]=27
        with self.assertRaisesRegex(ValueError,'Generic'):smoke_bindings(m,True)

    def test_ambiguous_constant_writes_are_rejected(self):
        m=self.material();m['bytecode']+=[75,26,1,82,10]
        with self.assertRaisesRegex(ValueError,'Repeated'):smoke_bindings(m,True)


if __name__=='__main__':unittest.main()
