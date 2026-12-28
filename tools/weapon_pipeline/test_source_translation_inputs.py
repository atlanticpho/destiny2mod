import unittest
from unittest.mock import patch
from source_translation_inputs import input_bindings, input_binding
from source_perk_stats import compile_stats


class TranslationInputs(unittest.TestCase):
    def test_original_factory_registry_and_unknown_inputs(self):
        bindings=input_bindings()
        self.assertEqual(bindings[6]['stat_hash'],2523465841)
        self.assertEqual(bindings[8]['stat_hash'],3614673599)
        self.assertEqual(bindings[10]['stat_hash'],2961396640)
        self.assertIsNone(input_binding(99))
        self.assertIsNone(input_binding(10,'unknown'))

    def test_current_heat_inputs_use_source_investment_hashes(self):
        self.assertEqual(input_binding(23)['stat_hash'],3481294762)
        self.assertEqual(input_binding(24)['stat_hash'],4006394725)
        for index in (23,24):
            self.assertEqual(input_binding(index)['current_native_factory']['factory_rva'],'00989380')

    def test_output_names_do_not_select_input_domain(self):
        table=dict(index=0,input_stat_index=8,columns=['initial_error_column'],
                   rows=[[.2],[.1]],minimum=0,maximum=100,interpolation='linear')
        charge=dict(index=1,input_stat_index=10,columns=[None],
                    rows=[[1],[.5]],minimum=0,maximum=100,interpolation='linear')
        owner=dict(tag='owned',sha256='digest',table_schema='80802BDF',groups=[dict(hash='g',tables=[table,charge])])
        item=dict(hash=7,sockets=[],investment_stats=[dict(statTypeHash=2961396640,value=40),dict(statTypeHash=3614673599,value=20)])
        with patch('source_perk_stats.compile_pool',return_value=(None,None,[])):
            result=compile_stats(item,dict(selected_group='g',owners=[owner]),
                                 {'accuracy':dict(stat='1240592695',values=[.2,.1])})
        self.assertEqual(result['curves']['accuracy']['stat'],'3614673599')
        self.assertEqual(result['base'],{'2961396640':40,'3614673599':20})
        override={**result['curves']['accuracy'],'fixed_input':75}
        with patch('source_perk_stats.compile_pool',return_value=(None,None,[])):
            result=compile_stats(item,dict(selected_group='g',owners=[owner]),{'accuracy':override})
        self.assertEqual(result['curves']['accuracy']['fixed_input'],75)


if __name__=='__main__':unittest.main()
