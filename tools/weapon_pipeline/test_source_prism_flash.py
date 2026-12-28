import copy,json,os,tempfile,unittest
from pathlib import Path
import numpy as np
from particle_curves import Machine,decode
import source_prism_flash as prism
import source_distorted_flare as flare

class ClosedMachine(Machine):
    def evaluate(self,n):
        if n['op']=='select':
            v=self.evaluate(n['arg']);c=n['components']
            return np.full(4,v[c[0]]) if n['splat'] else np.r_[v[c],np.zeros(4-len(c))]
        if n['op']=='splice':
            a,b=[self.evaluate(x) for x in n['args']];a=a.copy();a[n['components']]=b[:len(n['components'])];return a
        return super().evaluate(n)

@unittest.skipUnless(os.environ.get('D2_EFFECT_SOURCE_ROOT'),'Source integration root required')
class SourcePrismTests(unittest.TestCase):
    def setUp(self):
        self.root=Path(os.environ['D2_EFFECT_SOURCE_ROOT'])/'source/fire_effects'
        self.materials={m['material']:m for m in json.loads((self.root/'materials/materials.json').read_text())}
    def program(self,tag):return decode((self.root/'raw'/f'{tag}.bin').read_bytes())
    def test_unbound_channel_fails_instead_of_inventing_activation(self):
        p=self.program('80A6CA9F');m=Machine(p,{'D9C46BC4':0},123,{0:0,1:0})
        for i in range(16):m.banks[5,i]=np.zeros(4)
        m.stage(0)
        with self.assertRaisesRegex(ValueError,'9F03B41A'):m.stage(1)
    def test_gain_is_linear_and_zero_is_invisible_for_both_views(self):
        for tag in ('80A6CA9F','80CFB394'):
            p=self.program(tag)
            for aim in (0,1):
                tracks=[prism.sample(p,aim,123,g) for g in (0,.25,1)]
                values=[np.array(t['samples']) for t in tracks]
                np.testing.assert_array_equal(values[0][:,7],0)
                np.testing.assert_allclose(values[1][:,7],values[2][:,7]*.25,atol=1e-7)
                self.assertEqual(tracks[0]['lifetime'],tracks[2]['lifetime'])
                np.testing.assert_array_equal(values[0][:,[1,2,6,16]],values[2][:,[1,2,6,16]])
    def test_material_clock_expressions_match_source_stages(self):
        for tag,registers in [('80A6CA9F',[0,1,2,5,6,7,10,11]),('80CFB394',[0,1,2,4,5,6,9,10])]:
            p=self.program(tag)
            for seed in (123,65535):
                expr=prism.uniform_expressions(p,registers,seed);first=None;changed=False
                for time in (0,.25,3.5,51.25):
                    m=Machine(p,{'D9C46BC4':0,prism.GAIN:1},seed,{0:time,1:time})
                    for i in range(16):m.banks[5,i]=np.zeros(4)
                    for stage in (7,0,1):m.stage(stage)
                    closed=ClosedMachine(p,{},seed,{0:time,1:time})
                    actual=np.array([closed.evaluate(n) for n in expr]);expected=np.array([m.banks[5,r] for r in registers])
                    np.testing.assert_allclose(actual,expected,atol=1e-6)
                    if first is None:first=actual
                    else:changed|=not np.array_equal(actual,first)
                self.assertTrue(changed)
    def test_exact_material_routing_and_shared_textures(self):
        with tempfile.TemporaryDirectory() as shared:
            for tag,layout in [('80A6CB33',0),('80A6CB34',1)]:
                m=self.materials[tag];params,mask=prism.parameters(m,layout,shared)
                self.assertEqual('80A683A8',mask['tag']);self.assertTrue(params['palette_srgb'])
                self.assertEqual(prism.GAIN,params['gain_channel'])
                bad=copy.deepcopy(m);bad['stages']['Pixel']['bytecode'][19]=255
                with self.assertRaisesRegex(ValueError,'routing'):prism.parameters(bad,layout,shared)
    def test_distorted_flare_preserves_birth_frame_and_source_motion(self):
        p=self.program('80CFB372')
        a=np.array(flare.sample(p,0,123,1)['samples'])
        self.assertEqual((64,21),a.shape);self.assertGreater(a[:,7].max(),0)
        self.assertLess(a[-1,7],a[0,7]);self.assertGreater(np.max(np.abs(a[0]-a[-1])),.01)
        p['render_transform']=0
        with self.assertRaisesRegex(ValueError,'frames'):flare.sample(p,0,123,1)

if __name__=='__main__':unittest.main()
