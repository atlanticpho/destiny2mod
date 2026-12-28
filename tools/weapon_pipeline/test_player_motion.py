import struct
import tempfile
import unittest
from pathlib import Path
from player_motion import first_person_reference,registered_type_input,conditional_choices,AbsentFirstPersonSkeleton


class PlayerMotionTests(unittest.TestCase):
    def test_direct_preflight_rejects_unresolved_fire_before_material_baking(self):
        from player_motion import validate_runtime_action_inputs
        from build_native_runtime import ALIASES
        from decode_action_selectors import fnv
        rows=[dict(action_hash=fnv(a),variants=[dict(choices=[dict(clip='source')])])
              for a in (*ALIASES.values(),'sprint_loop')]
        selectors=dict(evaluations=rows)
        validate_runtime_action_inputs(selectors)
        next(r for r in rows if r['action_hash']==fnv('fire'))['variants']=[dict(choices=None)]
        with self.assertRaisesRegex(ValueError,'source choice: fire'):
            validate_runtime_action_inputs(selectors)

    def test_weapon_export_keeps_every_candidate_and_composed_layer(self):
        from player_motion import export_clip_rows
        from decode_action_selectors import fnv
        selectors=dict(evaluations=[dict(action_hash=fnv('fire'),variants=[dict(choices=[dict(clip='A')]),dict(choices=[dict(clip='B')])]),
            dict(action_hash=fnv('ability'),variants=[dict(choices=[dict(clip='C')])])])
        rows=[dict(tag=t) for t in ('A','B','C')]+[dict(tag='D',source_layer={'target':'layer'})]
        self.assertEqual(['A','B','D'],[c['tag'] for c in export_clip_rows(selectors,rows)])
        selectors['all_source_actions']=True
        self.assertEqual(rows,export_clip_rows(selectors,rows))

    def test_entity_reference_comes_from_content_group_field_not_weapon_name(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);(root/'raw').mkdir();b=bytearray(4096)
            struct.pack_into('<Q',b,0,len(b));struct.pack_into('<q',b,24,104);struct.pack_into('<I',b,124,0x8080356e)
            field=128+0x680;row=2048
            struct.pack_into('<Qq',b,field,1,row-field-24)
            struct.pack_into('<I',b,row-16,1);struct.pack_into('<I',b,row-8,0x8080319b)
            struct.pack_into('<I',b,row,123);struct.pack_into('<IIQ',b,row+0xa0,0xffffffff,0,0x1234567890abcdef)
            (root/'raw/ABCDEF01.bin').write_bytes(b)
            item=dict(resources=['ABCDEF01'],content_group='0000007B')
            got=first_person_reference(root,item)
            self.assertEqual('1234567890ABCDEF',got['hash64']);self.assertEqual(row+0xa8,got['offset'])
            # The source sword row declares this exact null Tag64. It must not
            # resolve hash zero, borrow another rig, or report a new codec.
            struct.pack_into('<IIQ',b,row+0xa0,0xffffffff,1,0)
            (root/'raw/ABCDEF01.bin').write_bytes(b)
            with self.assertRaises(AbsentFirstPersonSkeleton) as missing:
                first_person_reference(root,item)
            self.assertEqual(row+0xa0,missing.exception.evidence['offset'])
            self.assertEqual('explicit_null',missing.exception.evidence['reference_kind'])
            # A non-null unsupported tag encoding remains a format error.
            struct.pack_into('<IIQ',b,row+0xa0,0x12345678,2,0)
            (root/'raw/ABCDEF01.bin').write_bytes(b)
            with self.assertRaisesRegex(ValueError,'Unsupported skeleton-entity reference encoding'):
                first_person_reference(root,item)
            item['content_group']='0000007C'
            with self.assertRaisesRegex(ValueError,'absent'):first_person_reference(root,item)

    def test_inline_default_requires_exact_secondary_group_and_keeps_owned_tokens(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);(root/'raw').mkdir();b=bytearray(4096)
            struct.pack_into('<Q',b,0,len(b));struct.pack_into('<q',b,24,104)
            struct.pack_into('<I',b,124,0x8080356e)
            row=128+0x558
            struct.pack_into('<I',b,row,0x811c9dc5)
            struct.pack_into('<I',b,row+0x28,123)
            struct.pack_into('<II',b,row+0x90,0x1234,0x5678)
            struct.pack_into('<IIQ',b,row+0xa0,0xffffffff,0,0x1234567890abcdef)
            (root/'raw/ABCDEF01.bin').write_bytes(b)
            item=dict(resources=['ABCDEF01'],content_group='0000007B')
            got=first_person_reference(root,item)
            self.assertEqual('inline_default_secondary_content_group',got['selection'])
            self.assertEqual('00005678',got['animation_tokens']['94']['hash'])
            self.assertEqual(row+0x94,got['animation_tokens']['94']['offset'])
            item['content_group']='0000007C'
            with self.assertRaisesRegex(ValueError,'absent'):first_person_reference(root,item)

    def test_player_type_uses_the_skeleton_owner_row(self):
        inputs=dict(tokens={'90':dict(hash='AAAA'),'94':dict(hash='BBBB'),
                            '14':dict(hash='WRONG'),'18':dict(hash='WRONG')})
        registry={3:{'AAAA':dict(ancestors=['AAAA']),'BBBB':dict(ancestors=['BBBB','AAAA'])}}
        result=registered_type_input(inputs,registry)
        self.assertEqual('BBBB',result['chosen']['hash'])
        self.assertEqual('94',result['chosen']['field'])

    def test_unrelated_owned_tokens_require_unique_complete_action_coverage(self):
        from build_native_runtime import ALIASES
        from decode_action_selectors import fnv
        inputs=dict(tokens={'90':dict(hash='AAAA'),'94':dict(hash='BBBB')})
        registry={3:{'AAAA':dict(ancestors=['AAAA']),'BBBB':dict(ancestors=['BBBB'])}}
        actions=[]
        for name in set(ALIASES.values())|{'sprint_loop'}:
            actions.append(dict(action_hash=fnv(name),type=1,choices=[[dict(clip='owned')]],conditions=[],links=[]))
        fire=next(a for a in actions if a['action_hash']==fnv('fire'))
        fire.update(type=2,links=[[3,0]],conditions=[dict(name_hash='BBBB',greater=-1,less=-1,result=-1,names=[])])
        result=registered_type_input(inputs,registry,actions)
        self.assertEqual('BBBB',result['chosen']['hash'])
        self.assertEqual([],result['action_coverage'][0]['missing_actions'])
        self.assertEqual(1,result['action_coverage'][0]['entry_fallbacks'])
        fire.update(type=1,conditions=[],links=[])
        with self.assertRaisesRegex(ValueError,'unique'):registered_type_input(inputs,registry,actions)

    def test_type_pair_keeps_unregistered_values_and_rejects_unrelated_roots(self):
        inputs=dict(tokens={'14':dict(hash='AAAA'),'18':dict(hash='BBBB')})
        reg={3:{'AAAA':dict(ancestors=['AAAA']),'BBBB':dict(ancestors=['BBBB','AAAA'])}}
        self.assertEqual('BBBB',registered_type_input(inputs,reg)['chosen']['hash'])
        del reg[3]['BBBB'];result=registered_type_input(inputs,reg)
        self.assertEqual('AAAA',result['chosen']['hash']);self.assertEqual('BBBB',result['unregistered'][0]['hash'])
        self.assertFalse(result['native_input_assignment_verified'])
        reg[3]['BBBB']=dict(ancestors=['BBBB'])
        with self.assertRaisesRegex(ValueError,'unique'):registered_type_input(inputs,reg)

    def test_missing_runtime_condition_is_retained_in_each_branch(self):
        action=dict(type=2,links=[[4,0]],conditions=[dict(name_hash='AAAA',greater=-1,less=1,result=-1,names=[]),
            dict(name_hash='BBBB',greater=-1,less=-1,result=-2,names=[])],choices=[[dict(clip='one')],[dict(clip='two')]])
        reg={4:{'AAAA':dict(ancestors=['AAAA']),'BBBB':dict(ancestors=['BBBB'])}}
        variants=conditional_choices(action,{},reg)
        self.assertEqual({'AAAA','BBBB'},{v['runtime_conditions']['4'] for v in variants})
        self.assertEqual({'one','two'},{v['choices'][0]['clip'] for v in variants})

    def test_unregistered_dimensions_keep_exact_source_tokens_without_default(self):
        action=dict(type=2,links=[[10,0],[12,1]],conditions=[
            dict(name_hash='AAAA',greater=-1,less=-1,result=2,names=[]),
            dict(name_hash='BBBB',greater=-1,less=-1,result=-1,names=[])],choices=[[dict(clip='idle')]])
        variants=conditional_choices(action,{}, {})
        self.assertEqual([{'10':'AAAA','12':'BBBB'}],[v['runtime_conditions'] for v in variants])
        self.assertEqual('idle',variants[0]['choices'][0]['clip'])
        from decode_action_selectors import select
        action['conditions'][0]['name_hash']='811C9DC5'
        result=select(action,{10:'UNKNOWN'}, {})
        self.assertEqual(12,result['missing_dimension'])
        self.assertTrue(result['path'][0]['entry_fallback'])


if __name__=='__main__':unittest.main()
