import os
import struct
import unittest
from pathlib import Path
from source_shot_pattern import decode, inspect, apply, single_slug_intrinsic,damage_division,bind_damage


class ShotPatternTests(unittest.TestCase):
    def test_single_slug_requires_selected_intrinsic_not_roll_candidates(self):
        slug=dict(hash=1,category='intrinsics',description='发射独头弹。垂直后坐。')
        item=dict(manifest_version='current',sockets=[dict(index=0,initial=2,plugs=[slug])])
        self.assertIsNone(single_slug_intrinsic(item))
        item['sockets'][0]['initial']=1
        self.assertEqual(1,single_slug_intrinsic(item)['plug_hash'])
        item['sockets'][0]['plugs'][0]=dict(slug,category='other')
        self.assertIsNone(single_slug_intrinsic(item))

    def test_unit_division_is_owned_and_keeps_whole_slug_damage(self):
        from unittest.mock import patch
        import copy
        channel=dict(value=170,table_index=0,column_index=2,members=[dict(name='damage_channel')])
        record=dict(kind='scalar',operation_raw=3,offset=123,outputs=[dict(component=2,index=32)],
            inputs=[dict(column_reference=dict(table_index=0,column_index=2)),
                    dict(column_reference=dict(table_index=0,column_index=3))])
        report=dict(channel_evaluation=[channel],selected_program=dict(component='own',records=[record]),
            selected_group='slug',owners=[dict(tag='own',sha256='rawsha',groups=[dict(hash='slug',tables=[
                dict(index=0,rows=[[1,1,170,1],[2,1,170,1]])])])],values={},
            selected_constants=dict(precision_damage_scalar=dict(value=1.75)))
        self.assertEqual(1,damage_division(report)['divisor'])
        pattern=dict(projectile_count=1,component='barrel',source_sha256='barrelsha')
        with patch('source_shot_pattern.inspect',return_value=pattern):bind_damage('unused',report)
        self.assertEqual(170,report['values']['damage_per_shot_column']['value'])
        self.assertEqual(1.75,report['values']['precision_damage_scalar_column']['value'])
        from rarity_damage import apply as apply_damage
        report['blockers']=[]
        data=dict(bullet=dict(bullet_amount=1,damage=13.85,extra_damage={}))
        result=apply_damage(report,dict(tier=5),data)
        self.assertTrue(result['installed'])
        self.assertEqual(85,data['bullet']['damage'])
        self.assertEqual(1.75,data['bullet']['extra_damage']['head_shot_multiplier'])
        broken=copy.deepcopy(report);broken['selected_program']['records'].append(copy.deepcopy(record))
        self.assertIsNone(damage_division(broken))
        broken=copy.deepcopy(report);broken['owners'][0]['groups'][0]['tables'][0]['rows'][1][3]=12
        self.assertIsNone(damage_division(broken))

    def fixture(self):
        data=bytearray(4400);at=4096;rows=4240
        struct.pack_into('<q',data,0xfa0,at-0xfa0)
        struct.pack_into('<I',data,at,0x8080848E)
        for off,index in ((24,1),(48,2)):
            struct.pack_into('<II',data,at+off,0x8080848E,index)
            struct.pack_into('<Q',data,at+off+16,at)
        struct.pack_into('<I',data,at+72,2)
        struct.pack_into('<q',data,at+80,rows-(at+72+24))
        struct.pack_into('<ffI',data,at+88,.02,.02,5)
        struct.pack_into('<I',data,rows-16,2)
        struct.pack_into('<I',data,rows-8,0x80808490)
        for index,count in enumerate((1,4)):
            struct.pack_into('<fffIf',data,rows+index*20,0,1,0,count,.25)
        return data

    def test_owned_count_and_angle_not_weapon_default(self):
        result=decode(self.fixture(),0)
        self.assertEqual(5,result['projectile_count'])
        target={'bullet':{'damage':20},'inaccuracy':{'aim':0,'stand':0}}
        apply({'hash':123},target,dict(inventory_hash=123,**result))
        self.assertEqual(5,target['bullet']['bullet_amount'])
        self.assertEqual(20,target['bullet']['damage'])
        self.assertAlmostEqual(1.145916,target['inaccuracy']['aim'])

    def test_broken_schema_count_reference_and_bounds_rejected(self):
        for offset,value in ((4096,0),(4096+24,0),(4096+96,6),(4240-8,0),(4240+12,0)):
            data=self.fixture();struct.pack_into('<I',data,offset,value)
            with self.assertRaises(ValueError):decode(data,0)
        data=self.fixture();struct.pack_into('<q',data,0xfa0,999999)
        with self.assertRaises(ValueError):decode(data,0)
        self.assertIsNone(decode(bytes(4400),0))

    def test_foreign_owner_and_elliptical_adapter_rejected(self):
        for pattern in (None,dict(inventory_hash=456),dict(inventory_hash=123,angles_radians=[.01,.02])):
            with self.assertRaises(ValueError):apply({'hash':123},{},pattern)

    @unittest.skipUnless(os.environ.get('D2_GAMEPLAY_WORKBENCH'),'Requires original resources')
    def test_real_shotgun_count_has_independent_distribution_evidence(self):
        root=Path(os.environ['D2_GAMEPLAY_WORKBENCH'])/'4138415948/runs/7da8c736c3e7'
        report=inspect(root)
        self.assertEqual(12,report['projectile_count'])
        self.assertEqual([1,4,7],[r['count'] for r in report['distribution']])
        self.assertEqual('80CEB645',report['component'])
        self.assertFalse(report['native_sampling_verified'])
        from source_gameplay import inspect as gameplay
        from source_motion import read
        from rarity_damage import apply as damage
        stats=gameplay(root,read(root/'api_inventory.json'))
        self.assertEqual([],stats['blockers'])
        self.assertEqual(276,stats['values']['damage_per_shot_column']['value'])
        data={'bullet':{'bullet_amount':12,'damage':13.85,'extra_damage':{}}}
        result=damage(stats,read(root/'api_inventory.json'),data)
        self.assertTrue(result['installed'])
        self.assertEqual(55.2,data['bullet']['damage'])
        self.assertEqual(1.1,data['bullet']['extra_damage']['head_shot_multiplier'])


if __name__=='__main__':unittest.main()
