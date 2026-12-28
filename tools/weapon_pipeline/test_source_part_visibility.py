import copy
import unittest
from source_part_visibility import bind_geometry


class SourcePartVisibilityTests(unittest.TestCase):
    def test_rigid_splits_and_material_clones_keep_source_flags_without_geometry_edits(self):
        row=dict(entity='80ABCDEF',mesh=0,part=4,flags=0x4001,visibility_index=8)
        bones=[dict(name=n,poly_mesh=dict(positions=[[1,2,3]],uvs=[[.2,.8]],polys=[]))
               for n in ('mesh_80abcdef_4_0','mesh_80abcdef_4_2','mesh_80abcdef_4_2_illuminated')]
        bones.append(dict(name='lefthand',cubes=[]))
        original={'minecraft:geometry':[dict(bones=bones)]}
        before=copy.deepcopy(original)
        result,bindings=bind_geometry(original,[row])
        self.assertEqual(original,before)
        self.assertEqual(3,len(bindings))
        self.assertTrue(all(b['hip'] and not b['ads'] for b in bindings))
        for old,new in zip(bones,result['minecraft:geometry'][0]['bones']):
            if 'poly_mesh' in old:
                self.assertEqual(old['poly_mesh'],new['poly_mesh'])
                self.assertEqual(0x4001,new['source_part_flags'])
            else:self.assertEqual(old,new)

    def test_missing_or_ambiguous_part_must_not_get_default_visibility(self):
        doc={'minecraft:geometry':[dict(bones=[dict(name='mesh_80abcdef_4_0',poly_mesh=dict(positions=[[0,0,0]]))])]}
        a=dict(entity='80ABCDEF',mesh=0,part=4,flags=0,visibility_index=2)
        for rows in ([],[a,dict(a,mesh=1)]):
            with self.assertRaisesRegex(ValueError,'Missing or ambiguous'):bind_geometry(doc,rows)
        doc['minecraft:geometry'][0]['bones'][0]['source_part']=a
        out,_=bind_geometry(doc,[a,dict(a,mesh=1,flags=5)])
        self.assertEqual(0,out['minecraft:geometry'][0]['bones'][0]['source_part_flags'])

    def test_invalid_raw_fields_rejected(self):
        doc={'minecraft:geometry':[dict(bones=[])]}
        a=dict(entity='80ABCDEF',mesh=0,part=0,flags=5,visibility_index=0)
        for bad in (dict(a,flags=-1),dict(a,flags=None),dict(a,visibility_index=65536)):
            with self.assertRaises(ValueError):bind_geometry(doc,[bad])


if __name__=='__main__':unittest.main()
