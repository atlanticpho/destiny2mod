"""Native dye transport, precedence and source slot classification contracts."""
import copy
import tempfile
import unittest
from pathlib import Path

import numpy as np
from PIL import Image

from source_dye_presets import CHANNELS,FIELDS,SCHEMA,compile_preset,install,read,resolve,write
from source_dye_materials import texture_slots,plate_chart
from reticle_material import evaluate


class NativeDyePresetTests(unittest.TestCase):
    def setUp(self):
        self.temp=tempfile.TemporaryDirectory();self.addCleanup(self.temp.cleanup)
        self.root=Path(self.temp.name);self.source=self.root/'source'
        (self.source/'textures').mkdir(parents=True)
        # Source tags can differ while their actual image content is shared.
        for tag in ['80000001','80000002']:
            Image.new('RGBA',(8,8),(72,111,146,255)).save(self.source/'textures'/f'{tag}.png')
        (self.source/'icons').mkdir()
        Image.new('RGBA',(8,8),(72,111,146,255)).save(self.source/'icons/source.png')
        self.rows=[];api=[]
        for i,(name,channel) in enumerate(CHANNELS.items()):
            self.rows.append(dict(channel=name,locked=False,hash=f'8000100{i}',
                fields={field:[n+.01234567,n+.7654321,-n-.13579,1.] for n,field in enumerate(FIELDS)},
                textures=['80000001','80000002'],source_binding=dict(group='CustomDyes',art_dye_hash=100+i,
                dye_manifest_hash=200+i,dye_index=300+i,channel=name,channel_hash=channel),
                stages=dict(Pixel=dict(bytecode=[74,1,0,82,4],tfx_constants=[]))))
            api.append(dict(channelHash=channel,dyeHash=100+i))
        write(self.source/'dyes.json',self.rows)
        write(self.source/'dye_source.json',dict(strategy='DESTINY2_LATEST',mode='shader-dyes',inventory_hash=7,inventory_tag='80000700'))
        self.item=dict(hash=7,name='source shader',english_name='source shader',icon='/common/destiny2_content/icons/source.png',description='source description',rarity=5,rarity_name='Legendary',manifest_version='latest',translation_block=dict(customDyes=api))
        self.output=self.root/'compiled/shaders/7.json'

    def compile(self):return compile_preset(self.source,self.item,self.output)

    def test_shared_preset_resolves_only_the_item_family(self):
        from source_dye_presets import ARMOR_CHANNELS
        armor=copy.deepcopy(self.rows)
        for i,(channel,key) in enumerate(ARMOR_CHANNELS.items()):
            armor[i].update(channel=channel,hash=f'8000200{i}')
            armor[i]['source_binding'].update(channel=channel,channel_hash=key,art_dye_hash=900+i)
            self.item['translation_block']['customDyes'].append(dict(channelHash=key,dyeHash=900+i))
        legacy=self.compile()
        self.assertEqual(resolve(armor,legacy),armor)
        write(self.source/'dyes.json',self.rows+armor)
        shared=self.compile()
        self.assertEqual(len(shared['contract']['armor_slot_order']),6)
        self.assertEqual(resolve(self.rows,shared),legacy['dyes'])
        armor[1]['locked']=True
        self.assertEqual(resolve(armor,shared),[shared['dyes'][3],armor[1],shared['dyes'][5]])
        write(self.source/'dyes.json',self.rows+armor[:2])
        with self.assertRaises(ValueError):self.compile()

    def test_preserves_all_native_vectors_and_dynamic_source(self):
        preset=self.compile()
        for original,row in zip(self.rows,preset['dyes']):
            self.assertEqual(original['fields'],row['fields'])
            self.assertEqual(original['stages'],row['stages'])
            output=row['tfx']['Pixel']['outputs']['4']
            self.assertEqual(output['field'],'PrimaryEmissiveTintColorAndIntensityBias')
            self.assertEqual(evaluate(output['expression'],{'1:0:float':.375}),[.375]*4)

    def test_original_icon_and_metadata_are_preserved(self):
        preset=self.compile()
        self.assertEqual(preset['icon'],self.item['icon'])
        self.assertEqual(preset['description'],'source description')
        self.assertEqual((preset['rarity'],preset['rarity_name']),(5,'Legendary'))
        self.assertTrue(preset['icon_resource'].startswith('destiny2_shared:textures/by_content/'))
        self.assertEqual(preset['icon_source']['content_sha256'],preset['dyes'][0]['texture_sources'][0]['content_sha256'])
        self.assertEqual(len(preset['icon_source']['source_bytes_sha256']),64)

    def test_api_art_identity_cannot_be_replaced_by_native_manifest_hash(self):
        self.item['translation_block']['customDyes'][0]['dyeHash']=200
        with self.assertRaisesRegex(ValueError,'API art dye hash'):self.compile()

    def test_locked_weapon_channel_survives_shader_replacement_without_mutation(self):
        preset=self.compile();defaults=copy.deepcopy(self.rows);defaults[1]['locked']=True
        defaults[1]['fields']['PrimaryAlbedoTint']=[9,8,7,6]
        snapshot=copy.deepcopy(defaults);preset_snapshot=copy.deepcopy(preset)
        combined=resolve(defaults,preset)
        self.assertEqual(combined[1],defaults[1]);self.assertEqual(combined[0],preset['dyes'][0])
        combined[1]['fields']['PrimaryAlbedoTint'][0]=-5
        self.assertEqual(defaults,snapshot);self.assertEqual(preset,preset_snapshot)

    def test_shared_image_identity_and_relocatable_publishing(self):
        preset=self.compile();receipt=install(self.output,self.root/'resources')
        self.assertEqual(len(receipt['textures']),1)
        actual=Path(receipt['preset']);self.assertEqual(read(actual),preset)
        self.assertEqual(len(list((self.root/'resources').rglob('*.png'))),1)
        for row in preset['dyes']:
            for texture in row['textures']:self.assertTrue((actual.parent/texture).is_file())

    def test_oversize_native_texture_requires_explicit_conversion(self):
        Image.new('RGBA',(2049,1),(72,111,146,255)).save(self.source/'textures/80000001.png')
        with self.assertRaisesRegex(ValueError,'2K'):self.compile()

    def test_corrupt_shared_image_is_not_overwritten(self):
        preset=self.compile();install(self.output,self.root/'resources')
        target=self.root/'resources/assets/destiny2_shared/shaders'/preset['dyes'][0]['textures'][0]
        Image.new('RGBA',(8,8),(1,2,3,255)).save(target)
        with self.assertRaisesRegex(ValueError,'conflicts'):install(self.output,self.root/'resources')

    def test_dyemap_six_slots_and_native_blue_repair(self):
        # Six encodings used by the original D3D11 shader probe; a blue-only
        # sample is repaired to black, not classified as the third channel.
        pixels=np.array([[0,0,0,255],[255,0,0,255],[0,255,0,255],[255,255,0,255],
                         [0,255,255,255],[255,255,255,255],[0,0,255,255],[255,0,255,255]],dtype=np.uint8)
        self.assertEqual(texture_slots(pixels).tolist(),[0,1,2,3,4,5,0,1])
        # 127/128 threshold and the 1.2/255 repair tolerance are independent.
        edge=np.array([[127,127,255,255],[128,127,255,255],[127,128,127,255],
                       [128,128,126,255]],dtype=np.uint8)
        self.assertEqual(texture_slots(edge).tolist(),[0,1,4,3])

    def test_half_resolution_dyemap_keeps_normalized_uv_and_v_direction(self):
        # Albedo is 16x16; the dyemap is 8x8. Its lower-right quadrant is white
        # channel 2 primary, while all other quadrants select black/red/cyan.
        pixels=np.zeros((8,8,4),np.uint8);pixels[...,3]=255
        pixels[:4,4:,:3]=[255,0,0]
        pixels[4:,:4,:3]=[0,255,255]
        pixels[4:,4:,:3]=[0,255,0]
        chart=dict(crop=[8,0,8,8],plate_size=[16,16],rect=[20,30,8,8])
        slots=texture_slots(plate_chart(Image.fromarray(pixels),chart))
        self.assertTrue(np.all(slots[2:-2,2:-2]==2))
        # The old albedo-sized crop reads outside the dyemap and selects slot 0.
        wrong=Image.fromarray(pixels).crop((8,8,16,16))
        self.assertTrue(np.all(texture_slots(wrong)==0))

    def test_fractional_plate_box_matches_independent_normalized_sampler(self):
        from source_gear_forward import sample
        # Affine ramps make bilinear interpolation measurable without image
        # similarity or relying on this helper's box calculation as an oracle.
        yy,xx=np.mgrid[:8,:12]
        pixels=np.stack([xx*16,yy*24,xx*8+yy*8,np.full_like(xx,255)],axis=-1).astype(np.uint8)
        chart=dict(crop=[5,7,12,10],plate_size=[24,24],rect=[0,0,12,10])
        tile=np.asarray(plate_chart(Image.fromarray(pixels),chart),dtype=float)
        y,x=np.mgrid[:10,:12]
        uv=np.stack([(5+x+.5)/24,1-(7+10-y-.5)/24],axis=-1)
        expected=sample(pixels.astype(float),uv)
        np.testing.assert_allclose(tile,expected,atol=1)

    def test_equal_resolution_plate_preserves_existing_crop(self):
        pixels=np.arange(16*16*4,dtype=np.uint8).reshape((16,16,4))
        # This checks the crop coordinate contract. A variable scalar alpha
        # cannot use Pillow's premultiplied RGBA resize as the texture oracle.
        pixels[...,3]=255
        image=Image.fromarray(pixels)
        chart=dict(crop=[3,5,7,8],plate_size=[16,16],rect=[0,0,9,10])
        actual=plate_chart(image,chart)
        expected=image.crop((3,3,10,11)).resize((9,10),Image.Resampling.BILINEAR)
        np.testing.assert_array_equal(np.asarray(actual),np.asarray(expected))


if __name__=='__main__':unittest.main()
