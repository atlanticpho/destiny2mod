import copy
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch
from PIL import Image
from reticle_geometry import geometry
from reticle_resources import convert
from source_motion import read,write


def surface():
    return dict(geometry_contract='charm_model_dequantized_xyz_uv_flipped_v',
        model_scale=[2,2,2,2],positions=[[-.1,.1,0],[-.1,-.1,0],[.1,.1,0]],
        uv=[[.25,.75],[.25,.25],[.75,.75]],vertex_indices=[14,29,53],triangles=[[14,29,53]])


class ReticleGeometryTests(unittest.TestCase):
    def test_quantized_endpoint_roundoff_is_not_wrapping(self):
        s=surface();s['uv']=[[-5.9604645e-8,1.0000038],[0,0],[1,1]]
        self.assertEqual([[0,0],[0,1],[1,0]],geometry(s,4.5)['uv'])
        self.assertLess(s['uv'][0][0],0) # Preserve extracted source evidence.
        s['uv']=[[-2.0086765e-5,-2.360344e-5],[0,0],[1,1]]
        self.assertEqual([[0,1],[0,1],[1,0]],geometry(s,24)['uv'])
        s['uv'][0][1]=1.001
        with self.assertRaises(ValueError):geometry(s,4.5)

    def test_source_dequantization_not_applied_twice_and_indices_remapped(self):
        s=surface();g=geometry(s,4.5)
        self.assertEqual(s['positions'],g['positions'])
        self.assertEqual([[0,1,2]],g['triangles'])
        self.assertEqual([[.25,.25],[.25,.75],[.75,.25]],g['uv'])
        self.assertEqual(4.5,g['depth_offset'])
        self.assertEqual(2.0,g['display_scale']) # explicit MC readability adjustment

    def test_unverified_or_unrepresentable_geometry_rejected(self):
        for update in [dict(geometry_contract='unknown'),dict(model_scale=[1,2,1,1]),
            dict(model_scale=[0,0,0,0]),dict(triangles=[[14,29,99]]),
            dict(vertex_indices=[14,14,53]),dict(uv=[[0,0],[2,0],[0,1]]),
            dict(positions=[[0,0,5],[0,1,0],[1,0,0]])]:
            with self.subTest(update=update),self.assertRaises(ValueError):geometry(dict(surface(),**update),4.5)

    def test_unsupported_surface_or_extraction_error_prevents_partial_ads_output(self):
        with tempfile.TemporaryDirectory() as temp:
            root=Path(temp);png=root/'mask.png';Image.new('RGBA',(4,4),'white').save(png)
            s=dict(surface(),render_stage='Reticle',textures=[dict(file=str(png),dimension='D2',
                stage='Pixel',slot=0,tag='TEST',source_sha256='TEST',srgb=True)])
            source=dict(schema=1,inventory_hash=123,pattern='TEST',ownership='inventory -> entity -> mesh Reticle range -> material stage/texture slot',parts=[s])
            def material(s,strategy):
                if s.get('unknown'):return dict(status='unsupported')
                return dict(status='decoded',ads_channel_identified=True,recipe=dict(texture=s['textures'][0]['texture'],vertex_depth_offset=4.5))
            for broken in ('none','unknown_surface','extraction_error'):
                case=copy.deepcopy(source)
                if broken=='unknown_surface':case['parts'].append(dict(s,unknown=True))
                if broken=='extraction_error':case['errors']=['another surface failed to extract']
                write(root/'source.json',case)
                with patch('reticle_resources.compile_material',side_effect=material),patch('reticle_resources.write_preview'):
                    report=convert(root/'source.json',root/'reticles.json',root/'shared')
                display=read(root/'reticles.mc_display.json')
                self.assertEqual(broken=='none',display['mc_projection_ready'])
                self.assertEqual(broken=='none',bool(display['display_fragment']))
                self.assertEqual(display['mc_projection_ready'],report['mc_projection_ready'])


if __name__=='__main__':unittest.main()
