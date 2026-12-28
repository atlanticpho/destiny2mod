"""Regression checks for family isolation and material vertex interpolation."""
import hashlib
import json
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch
import native_family
from convert import split_tiled_uv


class GeneralizationTests(unittest.TestCase):
    def setUp(self):
        self.temp=tempfile.TemporaryDirectory();self.root=Path(self.temp.name)
        (self.root/'source/raw').mkdir(parents=True);(self.root/'converted').mkdir()
        self.bones=[dict(index=0,parent=-1,hash='000000ab',position=[0,0,0],rotation=[0,0,0,1],scale=1)]
        canonical=[dict(self.bones[0],hash='000000AB')]
        digest=hashlib.sha256(json.dumps(canonical,sort_keys=True,separators=(',',':')).encode()).hexdigest()
        self.profile=dict(id='fixture',pattern='80ABCDEF',weapon_skeleton_sha256=digest,
                          source_sha256={'80AAAAAA':hashlib.sha256(b'original').hexdigest()})
        native_family.write(self.root/'source/skeleton.json',self.bones)
        self.catalog(123,'Any name')
        self.original_read=native_family.read
        self.mock=patch.object(native_family,'read',side_effect=lambda p:
            dict(profiles=[self.profile]) if Path(p).name=='native_profiles.json' else self.original_read(p))
        self.mock.start()

    def tearDown(self):self.mock.stop();self.temp.cleanup()

    def catalog(self,ident,name,pattern='80ABCDEF'):
        native_family.write(self.root/'source/catalog.json',dict(items=[dict(inventory_hash=ident,name=name,pattern=pattern)]))

    def test_identity_is_not_a_motion_family(self):
        self.assertEqual(native_family.match(self.root/'source')['id'],'fixture')
        self.catalog(456,'Different name')
        self.assertEqual(native_family.match(self.root/'source')['id'],'fixture')
        self.catalog(123,'Any name','80BBBBBB')
        self.assertIsNone(native_family.match(self.root/'source'))

    def test_same_bone_count_does_not_allow_changed_bind_pose(self):
        self.bones[0]['position'][0]=.01
        native_family.write(self.root/'source/skeleton.json',self.bones)
        self.assertIsNone(native_family.match(self.root/'source'))

    def test_source_update_cannot_silently_reuse_old_profile(self):
        tag=self.root/'source/raw/80AAAAAA.bin';tag.write_bytes(b'updated')
        with self.assertRaisesRegex(ValueError,'version changed'):native_family.verify(self.root)
        self.assertFalse((self.root/'converted/native_family.json').exists())
        tag.write_bytes(b'original');native_family.verify(self.root)
        self.assertTrue((self.root/'converted/native_family.json').exists())

    def test_detail_uv_and_material_inputs_follow_clipped_geometry(self):
        part=dict(uv=[[.75,.2],[1.25,.2],[.75,.8]],positions=[[0,0,0],[2,0,0],[0,2,0]],
                  normals=[[0,0,1]]*3,vertex_indices=[0,1,2],triangles=[[0,1,2]],
                  uv1=[[0,0],[4,0],[0,4]],colours=[[.2,.4,.6,1]]*3,colour_slots=[[1,0,0]]*3)
        split=split_tiled_uv(part,[0]*3)
        for p,uv,c,slot in zip(split['positions'],split['uv1'],split['colours'],split['colour_slots']):
            self.assertAlmostEqual(uv[0],2*p[0]);self.assertAlmostEqual(uv[1],2*p[1])
            self.assertEqual(c,[.2,.4,.6,1]);self.assertEqual(slot,[1,0,0])


if __name__=='__main__':unittest.main(verbosity=2)
