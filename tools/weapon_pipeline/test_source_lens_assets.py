import tempfile
import unittest
from pathlib import Path
from PIL import Image
from source_lens_assets import cube_reference,FACES,build
from source_motion import write

class CubeResources(unittest.TestCase):
    def test_program_bytes_are_shared_by_content_but_every_usage_must_exist(self):
        with tempfile.TemporaryDirectory() as directory:
            root=Path(directory);folder=root/'source/lens_effects/materials'
            write(folder/'materials.json',[dict(material=m,stages={'Pixel':dict(shader='shared',textures=[])},externs=[]) for m in ('one','two')])
            (folder/'one_Pixel.bin').write_bytes(b'DXBCfixture')
            result=build(root,root/'shared')
            self.assertFalse(result['shader_bytes_complete']);self.assertEqual(1,len(result['resource_gaps']))
            (folder/'two_Pixel.bin').write_bytes(b'DXBCfixture')
            result=build(root,root/'shared')
            self.assertTrue(result['shader_bytes_complete']);self.assertEqual(1,len(result['shader_programs']))
            self.assertEqual(2,len(result['program_references']));self.assertFalse(result['runtime_ready'])

    def test_single_material_legacy_manifest(self):
        with tempfile.TemporaryDirectory() as directory:
            root=Path(directory)
            write(root/'source/lens_effects/materials/materials.json',dict(material='example',stages={'Pixel':{'textures':[]}},externs=[]))
            result=build(root,root/'shared')
            self.assertEqual(['example'],[s['material'] for s in result['surfaces']])
            self.assertFalse(result['runtime_ready'])
    def test_faces_preserve_identity_and_share_equal_content(self):
        with tempfile.TemporaryDirectory() as directory:
            root=Path(directory);faces=[]
            for index,name in enumerate(FACES):
                path=root/(name+'.png')
                Image.new('RGBA',(4,4),(index*30,50,90,255)).save(path)
                faces.append(dict(face=name,file=str(path)))
            source=dict(dimension='CUBE',width=4,srgb=True,dds='source.dds',faces=faces)
            first=cube_reference(source,root/'shared');second=cube_reference(source,root/'shared')
            self.assertEqual(first,second)
            self.assertEqual(list(FACES),first['face_order'])
            self.assertEqual(6,len(list((root/'shared/assets/destiny2_shared/textures/by_content').glob('*.png'))))
            self.assertEqual(6,len({r['content_sha256'] for r in first['faces'].values()}))
            self.assertFalse(first['native_mip_chain_preserved'])

    def test_incomplete_or_duplicate_faces_rejected(self):
        for faces in ([dict(face=n,file='missing.png') for n in FACES[:-1]],
                      [dict(face='px',file='missing.png')]*6):
            with self.assertRaisesRegex(ValueError,'Incomplete or duplicate'):
                cube_reference(dict(dimension='CUBE',faces=faces),'unused')

if __name__=='__main__':unittest.main()
