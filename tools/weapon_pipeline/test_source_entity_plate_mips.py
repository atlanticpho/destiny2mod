import copy
import tempfile
import unittest
from pathlib import Path
from PIL import Image
from source_motion import write
from source_entity_plate_mips import reference


class EntityPlateMipTests(unittest.TestCase):
    def test_only_identity_plate_with_equal_mip0_is_admitted(self):
        with tempfile.TemporaryDirectory() as temp:
            root=Path(temp);source=root/'source';(source/'textures').mkdir(parents=True)
            mips=[]
            for level,size in enumerate((4,2,1)):
                p=root/f'mip{level}.png';Image.new('RGBA',(size,size),(level*60,20,30,255)).save(p)
                mips.append(dict(mip=level,width=size,height=size,file=str(p)))
            Image.open(mips[0]['file']).save(source/'textures/ENTITY_albedo.png')
            texture=dict(texture='TEXTURE',width=4,height=4,translation=[0,0],scale=[4,4],srgb=True,
                native_mips=dict(levels=mips,native_mip_count=3,source_sha256='original'))
            plate=dict(kind='AlbedoPlate',plate='PLATE',width=4,height=4,transforms=[texture])
            owner=dict(entity='ENTITY',model_parent='PARENT',model_parent_sha256='parent',texture_plates='PLATES',rows=[plate])
            original=dict(schema=1,strategy='DESTINY2_LATEST',entities=[owner])
            path=source/'entity_plate_mips/source-plate-mips.json';write(path,original)
            ref,proof=reference(root,'ENTITY','AlbedoPlate',root/'shared')
            self.assertEqual([4,2,1],[m['width'] for m in ref['mips']])
            self.assertTrue(proof['mip0_matches_composed_plate'])
            for field,value in [('translation',[1,0]),('scale',[2,2]),('width',8)]:
                changed=copy.deepcopy(original);changed['entities'][0]['rows'][0]['transforms'][0][field]=value;write(path,changed)
                with self.subTest(field=field),self.assertRaises(ValueError):reference(root,'ENTITY','AlbedoPlate',root/'shared')
            changed=copy.deepcopy(original);changed['entities'][0]['rows'][0]['transforms']*=2;write(path,changed)
            with self.assertRaisesRegex(ValueError,'Composite'):reference(root,'ENTITY','AlbedoPlate',root/'shared')
            write(path,original);Image.new('RGBA',(4,4),'red').save(source/'textures/ENTITY_albedo.png')
            with self.assertRaisesRegex(ValueError,'mip0 differs'):reference(root,'ENTITY','AlbedoPlate',root/'shared')


if __name__=='__main__':unittest.main()
