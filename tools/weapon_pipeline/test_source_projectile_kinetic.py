"""Source-backed contracts for the five-vector kinetic family (no MC needed)."""
import copy,json,os,tempfile,unittest
from pathlib import Path
import numpy as np
from particle_curves import decode,Machine
from source_motion import read
import source_projectile_kinetic as kinetic
from test_source_prism_flash import ClosedMachine

ROOT=Path(__file__).resolve().parents[2]
SOURCE=Path(os.environ.get('D2_KINETIC_SOURCE_ROOT',ROOT/'build/weapon-followup-20261007/eyes/all-projectile-chains/entity_sources'))


@unittest.skipUnless((SOURCE/'raw/80A6C9FA.bin').exists(),'Extracted native kinetic fixture required')
class SourceKineticTests(unittest.TestCase):
    def setUp(self):
        self.program=decode((SOURCE/'raw/80A6C9FA.bin').read_bytes())
        self.materials={m['material']:m for m in read(SOURCE/'materials/materials.json')}

    def test_all_variants_keep_live_clock_ast_and_complete_sample_layout(self):
        for seed in kinetic.SEEDS:
            track=kinetic.sample(self.program,seed,1)
            self.assertEqual((64,20),np.array(track['samples']).shape)
            self.assertEqual((64,9),np.array(track['extra_samples']).shape)
            self.assertEqual(3,len(track['uniform_expressions']))
            self.assertIn('host_scalar',json.dumps(track['uniform_expressions']))
            first=None;changed=False
            for seconds in (0,.25,3.5,51.25,28799.5,28800,28800.25):
                native=kinetic.machine(self.program,seed,1,seconds)
                for stage in (7,0,1):native.stage(stage)
                closed=ClosedMachine(self.program,{},seed,{1:seconds%28800})
                actual=np.array([closed.evaluate(n) for n in track['uniform_expressions']])
                expected=np.array([native.banks[5,i] for i in kinetic.UNIFORM_REGISTERS])
                np.testing.assert_allclose(actual,expected,atol=1e-7)
                if first is None:first=actual
                else:changed|=not np.array_equal(actual,first)
                if seconds==28800:np.testing.assert_allclose(actual,first,atol=1e-7)
            self.assertTrue(changed)

    def test_element_colours_are_source_gradient_not_yellow_template(self):
        values=[]
        for element in kinetic.DAMAGE_CHANNEL:
            s=np.array(kinetic.sample(self.program,123,element)['samples'])
            values.append(s[0,3:6])
            self.assertGreater(s[:,1].max(),0)
            self.assertGreater(s[:,7].max(),0)
        self.assertGreater(len({tuple(v) for v in values}),3)
        # Original kinetic defaults are blue-grey; no authored golden tracer.
        np.testing.assert_allclose(values[0],[.286464989,.328640014,.348509997],atol=1e-7)

    def test_late_uniform_writer_and_unknown_element_fail_closed(self):
        bad=copy.deepcopy(self.program)
        bad['stages'][4].append(dict(target=[5,0,0],expression=dict(op='constant',value=[1]*4)))
        with self.assertRaisesRegex(ValueError,'additional stage'):
            kinetic.sample(bad,123,1)
        with self.assertRaises(KeyError):kinetic.sample(self.program,123,99)

    def test_exact_source_contract_and_content_addressed_mips(self):
        with tempfile.TemporaryDirectory() as shared:
            layer=kinetic.compile_layer(SOURCE,{'index':1},[], '80A6C9FC',self.materials,shared,1)
            self.assertEqual(kinetic.PAIR,(layer['pixel_sha256'],layer['vertex_sha256']))
            self.assertEqual(5,layer['source_trail_record_vectors'])
            self.assertNotIn('unknown_host_scalars',layer)
            self.assertEqual([8,9,10],[len(t['mips']) for t in layer['textures']])
            self.assertEqual([False,False,True],[t['srgb'] for t in layer['textures']])
            self.assertEqual(27,len(list(Path(shared).rglob('*.png'))))
            kinetic.compile_layer(SOURCE,{'index':1},[], '80A6C9FC',self.materials,shared,1)
            self.assertEqual(27,len(list(Path(shared).rglob('*.png'))))
            bad=copy.deepcopy(self.materials)
            bad['80A6CA0D']['stages']['Pixel']['bytecode'][19]=255
            with self.assertRaisesRegex(ValueError,'TFX'):
                kinetic.compile_layer(SOURCE,{'index':1},[], '80A6C9FC',bad,shared,1)


if __name__=='__main__':unittest.main()
