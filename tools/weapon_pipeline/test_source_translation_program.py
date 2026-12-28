import os
from pathlib import Path
import struct
import unittest
from source_translation_program import decode


class TranslationProgramTests(unittest.TestCase):
    def test_final_literal_volley_overrides_earlier_table_and_rejects_later_dynamic_writer(self):
        from source_translation_program import final_constant_barrel_overrides,copied_barrel_columns
        import copy
        rows=[]
        for index in (0,1,2,3,22,23,24,25):
            target=dict(component=2,index=index,selector=-1,flags=0,name_hash='811C9DC5')
            old=dict(kind='scalar',operation_raw=4,offset=100+index,order=len(rows),outputs=[target],
                inputs=[dict(column_reference=dict(table_index=0,column_index=0),literal_is_sentinel=True),
                        dict(handle=0,literal_bits='00000000'),dict(handle=0,literal_bits='00000000')])
            rows.append(old)
        for index in (0,1,2,3,22,23,24,25):
            rows.append(dict(kind='scalar',operation_raw=4,offset=500+index,order=len(rows),
                outputs=[dict(component=2,index=index,selector=-1,flags=0,name_hash='811C9DC5')],
                inputs=[dict(handle=0,literal=6.,literal_bits='40C00000',literal_is_sentinel=False),
                        dict(handle=0,literal_bits='00000000'),dict(handle=0,literal_bits='00000000')]))
        p=dict(component='own',source_sha256='digest',group='group',records=list(reversed(rows)))
        result=copied_barrel_columns(p,[],[])
        self.assertEqual(6,result['assignments']['rate']['value'])
        self.assertEqual(6,result['assignments']['count']['value'])
        self.assertEqual([100],result['assignments']['rate']['lanes'][0]['overwritten_record_offsets'])
        altered=copy.deepcopy(p);last=copy.deepcopy(rows[0]);last['order']=100;last['offset']=999
        altered['records'].append(last)
        self.assertNotIn('rate',final_constant_barrel_overrides(altered))
        altered=copy.deepcopy(p);next(r for r in altered['records'] if r['offset']==500)['outputs'][0]['flags']=1
        self.assertNotIn('rate',final_constant_barrel_overrides(altered))

    def test_zero_burst_count_keeps_native_rate_without_becoming_zero_projectiles(self):
        from source_translation_program import copied_barrel_columns,copied_single_fire_channels
        import copy
        records=[];channels=[]
        for column,(name,value,indices) in enumerate((
                ('standard_rof_channel',7.5,(0,1,2,3)),
                ('standard_burst_count_channel',0.,(22,23,24,25)))):
            channels.append(dict(table_index=0,column_index=column,value=value,
                members=[dict(name=name)],channel=name))
            for index in indices:
                records.append(dict(kind='scalar',operation_raw=4,offset=100+index,
                    outputs=[dict(component=2,index=index,selector=-1,flags=0,name_hash='811C9DC5')],
                    inputs=[dict(column_reference=dict(table_index=0,column_index=column),literal_is_sentinel=True),
                            dict(handle=0,literal_bits='00000000'),dict(handle=0,literal_bits='00000000')]))
        program=dict(component='owner',source_sha256='digest',group='group',records=records)
        tables=[dict(index=0,offset=64,input_stat_index=0,rows=[[7.5,0],[7.5,0]])]
        decoded=copied_barrel_columns(program,tables,channels)
        self.assertEqual(0,decoded['assignments']['count']['value'])
        self.assertIsNone(copied_single_fire_channels(program,channels))
        admitted=copied_single_fire_channels(program,channels,allow_zero_count=True)
        self.assertEqual(7.5,admitted['shots_per_second'])
        self.assertEqual(0,admitted['shots_per_trigger'])
        self.assertTrue(admitted['native_burst_count_zero'])
        self.assertFalse(admitted['native_full_program_executed'])
        for invalid in (-1,.5):
            altered=copy.deepcopy(tables);altered[0]['rows']=[[7.5,invalid],[7.5,invalid]]
            altered_channels=copy.deepcopy(channels);altered_channels[1]['value']=invalid
            with self.assertRaises(ValueError):copied_barrel_columns(program,altered,altered_channels)
        altered=copy.deepcopy(program);altered['records'].append(copy.deepcopy(records[0]))
        self.assertIsNone(copied_single_fire_channels(altered,channels,allow_zero_count=True))

    def fixture(self):
        data=bytearray(1024)
        def array(at,start,count,width,schema):
            struct.pack_into('<Qq',data,at,count,start-at-24)
            struct.pack_into('<QII',data,start-16,count,schema,0)
        array(16,128,1,112,0x80802BE7)
        array(32,272,1,40,0x80802BE2)
        struct.pack_into('<iiiII',data,128,2,32,-1,0x811c9dc5,0)
        struct.pack_into('<I',data,148,3)
        struct.pack_into('<iI',data,172,-1024,0x7f7fffff)
        struct.pack_into('<I',data,236,9)
        array(272,352,2,20,0x80802BED)
        array(288,432,1,28,0x80802BEC)
        struct.pack_into('<II',data,304,8,4)
        struct.pack_into('<iiiII',data,352,2,4,-1,0x811c9dc5,0)
        struct.pack_into('<iiiII',data,372,2,5,-1,0x811c9dc5,0)
        struct.pack_into('<iI',data,452,-1023,0x7f7fffff)
        tables=[dict(index=0,offset=700,name=None,columns=[None,None],input_stat_index=10)]
        return data,tables

    def test_interleaves_streams_by_source_order_and_keeps_all_outputs(self):
        data,tables=self.fixture();p=decode(data,0,tables)
        self.assertEqual((1,1),(p['scalar_count'],p['multi_count']))
        self.assertEqual([4,9],[r['order'] for r in p['records']])
        self.assertEqual([4,5],[r['index'] for r in p['records'][0]['outputs']])
        self.assertEqual([8,3],[r['operation_raw'] for r in p['records']])
        self.assertFalse(p['runtime_installed'])
        self.assertFalse(p['operation_semantics_verified'])

    def test_column_consumers_retain_operand_position_and_unknown_semantics(self):
        data,tables=self.fixture();p=decode(data,0,tables)
        uses={r['column_index']:r for r in p['column_uses']}
        self.assertEqual({0,1},set(uses))
        self.assertEqual(10,uses[0]['input_stat_index'])
        self.assertEqual(32,uses[0]['consumers'][0]['outputs'][0]['index'])
        self.assertEqual(0,uses[0]['consumers'][0]['argument'])
        self.assertTrue(p['records'][1]['inputs'][0]['literal_is_sentinel'])
        self.assertNotIn('value',uses[0])

    def test_unknown_operation_bits_are_preserved(self):
        data,tables=self.fixture();struct.pack_into('<I',data,148,258)
        p=decode(data,0,tables)
        self.assertEqual(258,p['records'][1]['operation_raw'])

    def test_duplicate_order_wrong_schema_and_invalid_handles_rejected(self):
        for at,value,message in [(236,4,'Duplicate'),(120,0,'array'),(172,0xfffffc02,'missing table')]:
            data,tables=self.fixture();struct.pack_into('<I',data,at,value)
            with self.assertRaisesRegex(ValueError,message):decode(data,0,tables)

    def test_nonfinite_and_out_of_bounds_arrays_rejected(self):
        data,tables=self.fixture();struct.pack_into('<f',data,176,float('nan'))
        with self.assertRaisesRegex(ValueError,'Nonfinite'):decode(data,0,tables)
        data,tables=self.fixture();struct.pack_into('<q',data,24,len(data)*2)
        with self.assertRaisesRegex(ValueError,'exceeds file'):decode(data,0,tables)

    def test_empty_program(self):
        p=decode(bytes(48),0,[])
        self.assertEqual([],p['records'])

    @unittest.skipUnless(os.environ.get('D2_GAMEPLAY_WORKBENCH'),'Requires original resources')
    def test_real_group_programs_and_constant_columns_remain_distinct(self):
        from source_gameplay import inspect
        from source_motion import read
        base=Path(os.environ['D2_GAMEPLAY_WORKBENCH'])
        cases=[('4138415948','7da8c736c3e7',67,3),('1393021133','cbaa1fa68104',80,6)]
        for item,run,scalars,multi in cases:
            root=base/item/'runs'/run;r=inspect(root,read(root/'api_inventory.json'))
            p=r['selected_program']
            self.assertEqual((scalars,multi),(p['scalar_count'],p['multi_count']))
            self.assertEqual(scalars+multi,len(p['records']))
            self.assertTrue(p['source_sha256'])
            self.assertFalse(p['runtime_installed'])
            if item=='4138415948':
                # Previously omitted unnamed column 3 has an actual consumer;
                # this alone does not identify it as the emitter's pellet count.
                use=next(u for u in p['column_uses'] if (u['table_index'],u['column_index'])==(0,3))
                self.assertTrue(any(c['outputs'][0]['index']==32 for c in use['consumers']))
                from source_translation_program import copied_single_fire_channels
                import copy
                binding=copied_single_fire_channels(p,r['channel_evaluation'])
                self.assertAlmostEqual(1.1,binding['shots_per_second'])
                altered=copy.deepcopy(p);altered['records'].append(copy.deepcopy(p['records'][0]))
                self.assertIsNone(copied_single_fire_channels(altered,r['channel_evaluation']))
                altered=copy.deepcopy(p);altered['records'][0]['operation_raw']=2
                self.assertIsNone(copied_single_fire_channels(altered,r['channel_evaluation']))
                altered=copy.deepcopy(p);altered['records'][0]['outputs'][0]['flags']=1
                self.assertIsNone(copied_single_fire_channels(altered,r['channel_evaluation']))


if __name__=='__main__':unittest.main()
