"""Independent checks for the shader-to-palette colour conversion."""
import unittest
import numpy as np
from source_colors import Albedo,ROWS,linear,srgb,sample_part

class SourceColours(unittest.TestCase):
    def test_srgb_roundtrip(self):
        values=np.linspace(0,1,256)
        np.testing.assert_allclose(srgb(linear(values)),values,atol=1e-7)
    def test_exported_v_is_reversed_before_material_selection(self):
        p={'positions':[[0,0,0],[1,0,0],[0,1,0]],'uv':[[.2,-.7]]*3,'vertex_indices':[0,1,2],'triangles':[[0,1,2]]}
        uv,_,_=sample_part(p,16)
        np.testing.assert_allclose(uv,np.tile([.2,1.7],(16,1)))
    def test_constant_opaque_material(self):
        s=Albedo('80B02BE2');uv=np.array([[0,0],[.7,1.2],[-2,4]])
        np.testing.assert_allclose(s(uv),np.tile(ROWS['80B02BE2']['stages']['Pixel']['cbuffer'][0][:3],(3,1)))
    def test_common_paint_shader_against_separate_equation(self):
        s=Albedo('80B02B59');uv=np.array([[-2,.4],[-2,1.4],[.4,.7],[.4,1.7]])
        c=s.cb;detail=s.sample(1,1,uv*c[0,:2]+c[0,2:]);mask=s.sample(0,1,uv)
        primary=c[1,:3]+c[2,:3]*np.clip(detail[:,3,None],0,1)
        secondary=c[3,:3]+c[4,:3]*np.clip(detail[:,3,None],0,1)
        worn=c[5,:3]+c[6,:3]*np.clip(detail[:,1,None],0,1)
        base=np.where(uv[:,0,None]>0,primary,secondary)
        amount=np.where(uv[:,1,None]>1,mask[:,0,None],1)
        mixed=base+(worn-base)*amount
        grime=np.clip(c[8,1]*mask[:,1,None]+c[8,0],0,1)
        expected=mixed+(c[7,:3]-mixed)*grime
        np.testing.assert_allclose(s(uv),expected,atol=1e-7)
    def test_decal_is_not_silently_black(self):
        with self.assertRaisesRegex(ValueError,'decal'):Albedo('812AE201')
    def test_forward_glow_is_not_albedo(self):
        with self.assertRaisesRegex(ValueError,'forward'):Albedo('812AE203')

if __name__=='__main__':unittest.main()
