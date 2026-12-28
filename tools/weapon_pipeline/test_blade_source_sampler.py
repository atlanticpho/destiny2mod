"""Actual current source sampler/mip contract and malformed admission negatives."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import copy,json,unittest
from pathlib import Path
from source_gear_pattern import blade_mask_sampler
from reticle_material import decode

ROOT=_project_path(Path(__file__)).resolve().parents[2]

class BladeSourceSamplerTests(unittest.TestCase):
    def setUp(self):
        source=_project_path(ROOT/'build/weapon-six-items-20261013/material14/current-source/materials/materials/materials.json')
        self.stage=next(m for m in json.loads(source.read_text())if m['material']=='80D0307F')['stages']['Pixel']
        self.vm=decode(dict(self.stage,tfx_bytecode=self.stage['bytecode']))
        profile=_project_path(ROOT/'src/main/resources/assets/destiny2_gunpack/native/weapon_3366545721_lens.json')
        self.texture=json.loads(profile.read_text())['layers'][0]['mask']

    def test_current_sampler_binding_and_complete_chain(self):
        wrap,lod,proof=blade_mask_sampler(self.stage,self.vm,self.texture)
        self.assertEqual(wrap,[True,True]);self.assertEqual(lod,[-.5,0,8,1])
        self.assertEqual(proof['shader_sampler'],3);self.assertEqual(proof['tfx_sampler_index'],2)
        self.assertEqual(proof['exported_mip_levels'],9)

    def test_incomplete_and_malformed_chains_rejected(self):
        for levels in [[],self.texture['mips'][:1],self.texture['mips'][:-1],self.texture['mips'][::-1]]:
            with self.subTest(levels=len(levels)),self.assertRaises(ValueError):
                blade_mask_sampler(self.stage,self.vm,dict(self.texture,mips=levels))
        broken=copy.deepcopy(self.texture);broken['mips'][3]['width']+=1
        with self.assertRaises(ValueError):blade_mask_sampler(self.stage,self.vm,broken)

    def test_wrong_actual_sampler_and_missing_binding_rejected(self):
        for filter_value,address in [(20,1),(85,1),(21,4)]:
            stage=copy.deepcopy(self.stage)
            for sampler in stage['samplers']:
                if sampler['index']==2:sampler['filter']=filter_value;sampler['address_u']=address
            with self.subTest(filter=filter_value,address=address),self.assertRaises(ValueError):blade_mask_sampler(stage,self.vm,self.texture)
        vm=copy.deepcopy(self.vm);vm['bindings']=[b for b in vm['bindings']if not(b['kind']=='sampler'and b['encoded_target']==35)]
        with self.assertRaises(ValueError):blade_mask_sampler(self.stage,vm,self.texture)

if __name__=='__main__':unittest.main()
