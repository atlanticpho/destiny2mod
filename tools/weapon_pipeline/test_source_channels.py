import struct
import unittest
from unittest.mock import patch
from source_gameplay import decode_channel_bindings, evaluate_channels


class ChannelBindingTests(unittest.TestCase):
    def fixture(self):
        data=bytearray(128)
        struct.pack_into('<I',data,24,0x12345678)
        struct.pack_into('<IiI',data,64,0x12345678,-0x400+33,0)
        definition=dict(fields={
            'channels':dict(schema='80802AD2',flags=0x10019,offset=8),
            'bullets_per_shot':dict(schema='80800070',flags=0x14,offset=24)})
        groups=[dict(hash='GROUP',tables=[dict(index=1,columns=[None,None],
            name=None,offset=100,input_stat_index=0,minimum=0,maximum=100,
            rows=[[10,7],[20,7]])])]
        return data,definition,groups

    def test_named_channel_resolves_column_without_inventing_input_stat(self):
        data,definition,groups=self.fixture()
        with patch('source_gameplay.typed_array',return_value=[64]) as rows:
            result=decode_channel_bindings(data,0,definition,groups)
        rows.assert_called_once_with(data,8,12,0x80802BD1)
        binding=result[0]
        self.assertEqual((1,1),(binding['table_index'],binding['column_index']))
        self.assertEqual('bullets_per_shot',binding['members'][0]['name'])
        self.assertEqual(7,binding['groups'][0]['constant_value'])
        self.assertIsNone(binding['groups'][0]['table_name'])
        self.assertNotIn('stat_hash',binding['groups'][0])

    def test_varying_group_is_not_collapsed_to_one_sample(self):
        data,definition,groups=self.fixture();groups[0]['tables'][0]['rows'][1][1]=9
        with patch('source_gameplay.typed_array',return_value=[64]):
            binding=decode_channel_bindings(data,0,definition,groups)[0]
        self.assertEqual([7,9],binding['groups'][0]['samples'])
        self.assertIsNone(binding['groups'][0]['constant_value'])

    def test_bad_handles_flags_and_duplicate_keys_are_rejected(self):
        for handle,flags,message in [(-1,0,'missing table'),(-1025,0,'column handle'),(-991,1,'flags')]:
            data,definition,groups=self.fixture()
            struct.pack_into('<IiI',data,64,0x12345678,handle,flags)
            with patch('source_gameplay.typed_array',return_value=[64]):
                with self.assertRaisesRegex(ValueError,message):decode_channel_bindings(data,0,definition,groups)
        data,definition,groups=self.fixture()
        with patch('source_gameplay.typed_array',return_value=[64,64]):
            with self.assertRaisesRegex(ValueError,'Duplicate'):decode_channel_bindings(data,0,definition,groups)

    def evaluation_fixture(self):
        data,definition,groups=self.fixture()
        with patch('source_gameplay.typed_array',return_value=[64]):
            channels=decode_channel_bindings(data,0,definition,groups)
        return dict(tag='OWN',sha256='SOURCE',channel_bindings=channels),groups[0]

    def test_constant_needs_no_input_and_preserves_source(self):
        owner,group=self.evaluation_fixture()
        row=evaluate_channels(owner,group,{})[0]
        self.assertEqual(('constant',7), (row['status'],row['value']))
        self.assertEqual(('OWN','SOURCE','GROUP',64),
            (row['component'],row['source_sha256'],row['group'],row['binding_offset']))
        self.assertNotIn('input_binding',row)

    def test_variable_channel_cannot_guess_input_from_output_name_or_api_match(self):
        owner,group=self.evaluation_fixture()
        channel=owner['channel_bindings'][0]
        channel['members'][0]['name']='standard_rof_channel'
        channel['groups'][0]['samples']=[1,2]
        # Even the old constant annotation cannot override actual samples.
        row=evaluate_channels(owner,group,{4284893193:50})[0]
        self.assertEqual('unresolved_input_stat',row['status'])
        self.assertIsNone(row['value'])

    def test_owned_named_table_binds_input_with_initial_investment_value(self):
        owner,group=self.evaluation_fixture()
        group['tables'][0]['name']='inventory_table'
        owner['channel_bindings'][0]['groups'][0]['samples']=[10,30]
        row=evaluate_channels(owner,group,{1931675084:25})[0]
        self.assertEqual(('evaluated',15), (row['status'],row['value']))
        self.assertEqual(1931675084,row['input_binding']['stat_hash'])
        self.assertEqual([dict(table='inventory_table',offset=100)],row['input_binding']['declarations'])

    def test_missing_investment_is_not_zero_and_bindings_do_not_leak_between_owners(self):
        owner,group=self.evaluation_fixture()
        group['tables'][0]['name']='inventory_table'
        owner['channel_bindings'][0]['groups'][0]['samples']=[10,30]
        row=evaluate_channels(owner,group,{})[0]
        self.assertEqual('missing_investment_value',row['status'])
        self.assertIsNone(row['value'])
        group['tables'][0]['name']=None
        self.assertEqual('unresolved_input_stat',evaluate_channels(owner,group,{1931675084:25})[0]['status'])

    def test_conflicting_owned_declarations_and_nonfinite_samples_fail(self):
        owner,group=self.evaluation_fixture()
        group['tables'][0]['name']='inventory_table'
        group['tables'].append(dict(name='range_table',input_stat_index=0,offset=200))
        with self.assertRaisesRegex(ValueError,'Conflicting'):evaluate_channels(owner,group,{})
        group['tables'].pop()
        owner['channel_bindings'][0]['groups'][0]['samples']=[float('nan')]
        with self.assertRaisesRegex(ValueError,'Invalid channel samples'):evaluate_channels(owner,group,{})

    def test_native_index_override_needs_no_guessed_api_stat(self):
        for scope in ('owner','group'):
            owner,group=self.evaluation_fixture()
            owner['channel_bindings'][0]['groups'][0]['samples']=[10,30]
            target=owner if scope=='owner' else group
            target['input_overrides']=[dict(input_stat_index=0,value=25,offset=500)]
            row=evaluate_channels(owner,group,{})[0]
            self.assertEqual(('evaluated_native_override',15),(row['status'],row['value']))
            self.assertEqual(scope,row['input_overrides'][0]['scope'])
            self.assertNotIn('input_binding',row)

    def test_explicit_latest_layout_uses_shared_stat_abi_not_other_weapon_samples(self):
        owner,group=self.evaluation_fixture()
        owner['table_schema']='80802BDF'
        owner['channel_bindings'][0]['groups'][0]['samples']=[10,30]
        row=evaluate_channels(owner,group,{4284893193:25})[0]
        self.assertEqual(('evaluated',15),(row['status'],row['value']))
        self.assertEqual('80802BDF',row['input_binding']['native_layout'])
        self.assertGreaterEqual(len({e['definition'] for e in row['input_binding']['schema_evidence']}),2)
        owner['table_schema']='UNKNOWN'
        self.assertIsNone(evaluate_channels(owner,group,{4284893193:25})[0]['value'])

    def test_conflicting_override_precedence_is_not_guessed(self):
        owner,group=self.evaluation_fixture()
        owner['channel_bindings'][0]['groups'][0]['samples']=[10,30]
        owner['input_overrides']=[dict(input_stat_index=0,value=25,offset=500)]
        group['input_overrides']=[dict(input_stat_index=0,value=75,offset=600)]
        row=evaluate_channels(owner,group,{})[0]
        self.assertEqual('conflicting_native_overrides',row['status'])
        self.assertIsNone(row['value'])
        group['input_overrides'][0]['value']=25
        self.assertEqual(15,evaluate_channels(owner,group,{})[0]['value'])


if __name__=='__main__':unittest.main()
