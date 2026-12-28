import unittest
from unittest.mock import patch
import copy
import tempfile
from pathlib import Path
from PIL import Image
import numpy as np
from source_optic_anchor import attach,mask_center
from source_gear_forward import shade,linear,srgb,sample


class OpticAnchorTests(unittest.TestCase):
    def setUp(self):
        self.state=dict(metadata=dict(regions=[dict(selector=17,selected_index=1,
            alternatives=[dict(position=0,entity='00000001'),dict(position=1,entity='00000002')])]))
        self.bone=dict(name='mesh_00000002_0_0',pivot=[2,4,6],poly_mesh=dict(
            positions=[[0,0,0],[4,8,12],[4,0,12],[999,999,999]],polys=[[[0,0,0],[1,1,1],[2,2,2]]]))
        self.layer=dict(program='d2_emissive_mask_v1',bones=[self.bone['name']])

    def run_attach(self,bones=None,layers=None):
        with patch('source_optic_anchor.selection',return_value=self.state):
            return attach(None,dict(bones=bones or [self.bone]),layers or [self.layer])

    def test_only_used_vertices_and_runtime_pivot_y_convention(self):
        self.run_attach();np.testing.assert_allclose(self.layer['aim_anchor']['point'],[0,0,0])

    def test_scale_tracks_converted_geometry_not_hardcoded_source_scale(self):
        self.bone['pivot']=[0,0,0]
        for scale in (16,38):
            b=copy.deepcopy(self.bone);b['poly_mesh']['positions']=(np.asarray(b['poly_mesh']['positions'])*scale).tolist()
            l=copy.deepcopy(self.layer);self.run_attach([b],[l])
            np.testing.assert_allclose(l['aim_anchor']['point'],np.array([2,-4,6])*scale/16)

    def test_body_emission_cannot_become_sight(self):
        self.state['metadata']['regions'][0]['selector']=3
        self.assertEqual([],self.run_attach());self.assertNotIn('aim_anchor',self.layer)

    def test_unknown_program_and_ambiguous_multiple_planes_not_guessed(self):
        self.layer['program']='d2_body_gear_add_v1';self.assertEqual([],self.run_attach())
        self.layer['program']='d2_emissive_mask_v1';self.assertEqual([],self.run_attach(layers=[self.layer,copy.deepcopy(self.layer)]))

    def test_transparent_card_padding_does_not_define_visible_center(self):
        with tempfile.TemporaryDirectory() as temp:
            root=Path(temp);folder=root/'source/textures';folder.mkdir(parents=True)
            mask=np.zeros((32,32,4),np.uint8);mask[:8,:,:3]=255;mask[:,:,3]=255
            Image.fromarray(mask).save(folder/'00000002_albedo.png')
            Image.fromarray(np.full_like(mask,255)).save(folder/'00000002_gstack.png')
            bone=dict(name=self.bone['name'],poly_mesh=dict(normalized_uvs=True,
                positions=[[0,0,0],[16,0,0],[16,16,0],[0,16,0]],
                uvs=[[0,0],[1,0],[1,1],[0,1]],polys=[[[i,i,i] for i in range(4)]]))
            layer=dict(uv_transform=[1,1,0,0],dynamic_constants={str(i):[[1,1,1,1]]*1001 for i in (6,7,8)})
            center=mask_center(root,bone,layer)
            self.assertAlmostEqual(center[0],8,delta=.1)
            self.assertGreater(center[1],1.8);self.assertLess(center[1],2.4)

    def test_current_coincident_masks_share_axis_but_volume_is_not_a_sight(self):
        bones=[];layers=[]
        for i in range(3):
            b=copy.deepcopy(self.bone);b['name']=f'mesh_00000002_{i}_0';b['parent']='optic'
            b['poly_mesh']['positions']=[[0,0,2],[4,8,2],[4,0,2]]
            if i==2:b['poly_mesh']['positions'][0][2]=-10
            bones.append(b);layers.append(dict(program='d2_lens_gear_pattern_v1',gear_variant=78+i,bones=[b['name']]))
        self.assertEqual(1,len(self.run_attach(bones,layers)))
        self.assertEqual(bones[0]['name'],layers[0]['aim_anchor']['bone'])
        self.assertNotIn('aim_anchor',layers[2])
        bones[1]['poly_mesh']['positions'][0][2]=3
        bones[1]['poly_mesh']['positions'][1][2]=3
        bones[1]['poly_mesh']['positions'][2][2]=3
        self.assertEqual([],self.run_attach(bones,layers))


class ForwardGearTests(unittest.TestCase):
    def test_no_dye_uses_source_gstack_green_coverage(self):
        f={k:v for k,v in [('PrimaryAlbedoTint',[1,0,0]),('PrimaryWornAlbedoTint',[0,1,0]),('PrimaryMaterialParams',[0]),('PrimaryWornMaterialParameters',[0]),('PrimaryWearRemap',[0,1,0,1])]}
        got=shade(np.array([[.2,.3,.4]]),np.array([[0,.25,0,0]]),np.array([[.5]*3]),f,'Primary')
        np.testing.assert_allclose(got,[[.2,.3,.4,.25]])

    def test_dye_wear_endpoints_and_alpha(self):
        f=dict(PrimaryAlbedoTint=[1,0,0],PrimaryWornAlbedoTint=[0,1,0],PrimaryMaterialParams=[0],PrimaryWornMaterialParameters=[0],PrimaryWearRemap=[0,1,0,1])
        got=shade(np.array([[.25]*3]*2),np.array([[0,.25,0,48/255],[0,.25,0,1]]),np.array([[.5]*3]*2),f,'Primary')
        np.testing.assert_allclose(got,[[0,1,0,1],[1,0,0,1]],atol=1e-6)

    def test_srgb_roundtrip_and_repeat_seam_filtering(self):
        v=np.linspace(0,1,256);np.testing.assert_allclose(srgb(linear(v)),v,atol=1e-12)
        image=np.array([[[0.],[1.]]]);np.testing.assert_allclose(sample(image,np.array([[0,.5],[1,.5]]),True),[[.5],[.5]])

if __name__=='__main__':unittest.main()
