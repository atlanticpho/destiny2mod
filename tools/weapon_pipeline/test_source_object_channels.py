import unittest
from unittest.mock import patch
from source_object_channels import decode, lower, lower_render_inputs, _clamped_ammo, compile_runtime
from reticle_material import evaluate


class ObjectChannelTests(unittest.TestCase):
    def setUp(self):
        # These tests supply synthetic decoded graphs. Authored scalar discovery
        # has separate raw-resource tests and must not read an unrelated cwd.
        scalar=patch('source_scalar_material_inputs.discover',return_value=None)
        scalar.start();self.addCleanup(scalar.stop)

    def ammo(self):
        return decode(bytes.fromhex('4a0029004200032a2a290042010f2a29004c00'),
                      [[.11111100018024445,0,0,0],[0,0,1,0]],['rounds_loaded'])

    def test_original_polynomial_and_lane_selection(self):
        ast=self.ammo()
        for ammo in (0,1,4,8,9,10,13,256,10000):
            self.assertEqual(evaluate(ast,{'rounds_loaded':[ammo]*4}),[min(1,ammo*.11111100018024445)]*4)
        self.assertTrue(_clamped_ammo(ast))

    def test_missing_runtime_input_is_not_zero(self):
        with self.assertRaisesRegex(ValueError,'Missing runtime input'):evaluate(self.ammo(),{})

    def test_feedback_requires_scheduler_not_recursive_evaluation(self):
        g={'channels':{'a':{'status':'decoded','expression':decode(bytes.fromhex('4a004c00'),[],['b'])},
                       'b':{'status':'decoded','expression':decode(bytes.fromhex('4a004c00'),[],['a'])}}}
        with self.assertRaisesRegex(ValueError,'Stateful feedback'):lower(g,'a',{})

    def test_leaf_binding_explicit_and_indirect(self):
        g={'channels':{'a':{'status':'decoded','expression':decode(bytes.fromhex('4a004c00'),[],['b'])},
                       'b':{'status':'engine_leaf'}}}
        with self.assertRaisesRegex(ValueError,'Unbound engine leaf'):lower(g,'a',{})
        self.assertEqual(evaluate(lower(g,'a',{'b':'rounds_loaded'}),{'rounds_loaded':[7]*4}),[7]*4)

    def test_invalid_programs_rejected(self):
        for code in ['4a','4a014c00','4a004c01','4a004c004c00','034c00','ff']:
            with self.subTest(code=code), self.assertRaises(ValueError):decode(bytes.fromhex(code),[],['a'])

    def test_current_object_comparison_keeps_stack_order_and_equality(self):
        ast=decode(bytes.fromhex('4a004a010a4c00'),[],['previous','top'])
        self.assertEqual('not_less_than',ast['op'])
        self.assertEqual(['top','previous'],[v['key']for v in ast['args']])
        self.assertEqual([0,1,1,1],evaluate(ast,{'previous':[1,1,1,-0.], 'top':[0,1,2,0.]}))
        # The TFX comparison evaluator remains a separate, strict operation.
        self.assertEqual([1,0,0,0],evaluate(dict(op='less_than',args=ast['args']),{'previous':[1,1,1,-0.], 'top':[0,1,2,0.]}))

    def test_current_object_comparison_never_supplies_unknown_provider(self):
        ast=decode(bytes.fromhex('42004a000a4c00'),[[.01]*4],['C33EAB31'])
        graph=dict(channels={'derived':dict(status='decoded',expression=ast),
            'C33EAB31':dict(status='engine_leaf')})
        with self.assertRaisesRegex(ValueError,'Unbound engine leaf C33EAB31'):lower(graph,'derived',{})
        for code in ('0a4c00','4a000a4c00','4a004a010a4c01'):
            with self.subTest(code=code),self.assertRaises(ValueError):decode(bytes.fromhex(code),[],['a','b'])

    def test_source_floor_spline_decoding_keeps_unknown_producer_rejected(self):
        rows=[[0.]*4 for _ in range(10)]
        ast=decode(bytes.fromhex('4a001a46004c00'),rows,['E0DE5647'])
        self.assertEqual('spline8',ast['op']);self.assertEqual('floor',ast['arg']['op'])
        graph=dict(component='original',sha256='original',channels={
            'derived':dict(index=0,hash='derived',status='decoded',expression=ast,inputs=['E0DE5647']),
            'E0DE5647':dict(index=1,hash='E0DE5647',status='engine_leaf',inputs=[])})
        layer=dict(material='test',program='d2_body_band_v1')
        proof=[dict(material='test',tfx=dict(outputs={'15':dict(expression=dict(op='input',kind='object_channel',key='derived'))}))]
        with patch('source_object_channels.load',return_value=[graph]),patch('source_object_channels.write'):
            result,gaps=compile_runtime('.', [layer],proof)
        self.assertIsNone(result);self.assertNotIn('object_constants',layer)
        self.assertIn('Unbound engine channel E0DE5647',gaps[0]['reason'])
        for code,constants in (('4a0045',rows),('4a0045004c00',rows[:4]),('4a0046014c00',rows)):
            with self.subTest(code=code),self.assertRaises(ValueError):decode(bytes.fromhex(code),constants,['a'])

    def test_current_chain_retains_prior_vector_and_unknown_leaf(self):
        constants=[[0]*4]*3+[[2]*4]+[[0]*4]*3+[[7]*4]+[[.2,.3,.4,.5],[.8,1,1,1]]
        ast=decode(bytes.fromhex('4a004a0147004c00'),constants,['prior','curve'])
        self.assertEqual('spline8_chain',ast['op'])
        for x,wanted in ((.1,[1,2,3,4]),(.2,[2]*4),(.8,[7]*4)):
            self.assertEqual(wanted,evaluate(ast,{'prior':[1,2,3,4],'curve':[x]*4}))
        graph=dict(channels={'derived':dict(status='decoded',expression=ast),
            'prior':dict(status='engine_leaf'),'curve':dict(status='engine_leaf')})
        with self.assertRaisesRegex(ValueError,'Unbound engine leaf curve'):lower(graph,'derived',{'prior':'prior'})
        for code in ('4a0047004c00','4a004a0147','4a004a0147014c00'):
            with self.subTest(code=code),self.assertRaises(ValueError):decode(bytes.fromhex(code),constants,['prior','curve'])

    def test_binding_metadata_clears_only_consumed_admitted_inputs(self):
        import copy
        from source_lens_runtime import refresh_object_binding_metadata
        input_node=lambda k:dict(op='input',kind='object_channel',key=k)
        layer=dict(material='test',time_constants={'9':input_node('59E4FF8D')})
        before=copy.deepcopy(layer)
        proof=[dict(material='test',adapter=dict(neutral_object_inputs=[input_node('59E4FF8D'),input_node('9F03B41A')]))]
        gaps=[dict(material='test',reason='inputs explicitly neutral',inputs=copy.deepcopy(proof[0]['adapter']['neutral_object_inputs']))]
        graph=dict(channels=[dict(hash='59E4FF8D')],adapter=dict(weapon_firing='admitted real lifecycle'))
        bindings=refresh_object_binding_metadata([layer],proof,gaps,graph)
        self.assertEqual(before,layer)
        self.assertEqual(['59E4FF8D'],bindings[0]['channels'])
        self.assertEqual([input_node('9F03B41A')],proof[0]['adapter']['neutral_object_inputs'])
        self.assertEqual([input_node('9F03B41A')],gaps[0]['inputs'])

    def test_no_unproven_lookup_clamping(self):
        self.assertFalse(_clamped_ammo(decode(bytes.fromhex('4a004c00'),[],['rounds_loaded'])))
        ast=self.ammo()
        ast['arg']['arg']['args'][0]['arg']['arg']['arg']['args'][1]['value'][0]=.0001
        self.assertFalse(_clamped_ammo(ast))

    def test_feedback_compiles_in_source_order_with_explicit_adapter(self):
        g={'component':'test','sha256':'test','channels':{
            '59E4FF8D':dict(index=0,hash='59E4FF8D',status='engine_leaf',inputs=[]),
            'feedback':dict(index=1,hash='feedback',status='decoded',inputs=['target'],
                expression=decode(bytes.fromhex('4a004c00'),[],['target']),
                interpolation=dict(schema='808095B9',mode=2,state_index=-1,initial=[0]*4,rise=200000,fall=2,
                    spec=dict(mode=2,algorithm='bounded_linear',rates=[200000.,2.]))),
            'target':dict(index=2,hash='target',status='decoded',inputs=['feedback','59E4FF8D'],
                expression=decode(bytes.fromhex('4a004200014a01032a4c00'),[[.5]*4],['feedback','59E4FF8D']))}}
        layer=dict(material='test',program='d2_body_band_v1')
        proof=[dict(material='test',tfx=dict(outputs={'15':dict(expression=decode(bytes.fromhex('4a004c00'),[],['feedback']))}))]
        with patch('source_object_channels.load',return_value=[g]),patch('source_object_channels.write'):
            result,gaps=compile_runtime('.', [layer],proof)
            self.assertEqual([],gaps);self.assertEqual([0,1,2],[c['index'] for c in result['channels']])
            self.assertIn('object_constants',layer)
            self.assertFalse(result['adapter']['latest_native_execution_verified'])
            g['channels']['feedback']['interpolation']['mode']=99
            bad=dict(material='test',program='d2_body_band_v1')
            result,gaps=compile_runtime('.', [bad],proof)
            self.assertIsNone(result);self.assertNotIn('object_constants',bad)
            self.assertIn('Unsupported channel interpolation',gaps[0]['reason'])

    def test_named_error_fraction_is_not_a_runtime_binding(self):
        from source_object_channels import NAMES
        self.assertEqual('error_fraction',NAMES['F061CA4E'])
        g=dict(component='test',sha256='test',channels={
            'F061CA4E':dict(index=0,hash='F061CA4E',status='engine_leaf',inputs=[])})
        layer=dict(material='test',program='d2_body_band_v1')
        proof=[dict(material='test',tfx=dict(outputs={'15':dict(
            expression=dict(op='input',kind='object_channel',key='F061CA4E'))}))]
        with patch('source_object_channels.load',return_value=[g]),patch('source_object_channels.write'):
            result,gaps=compile_runtime('.', [layer],proof)
        self.assertIsNone(result)
        self.assertNotIn('object_constants',layer)
        self.assertIn('Unbound engine channel F061CA4E',gaps[0]['reason'])

    def test_charge_leaf_keeps_explicit_mc_adapter_and_unknown_siblings(self):
        g=dict(component='test',sha256='test',channels={
            '7AA347DD':dict(index=0,hash='7AA347DD',status='engine_leaf',inputs=[]),
            'F7B1BF03':dict(index=1,hash='F7B1BF03',status='engine_leaf',inputs=[])})
        original=dict(op='add',args=[
            dict(op='input',kind='object_channel',key='7AA347DD'),
            dict(op='add',args=[dict(op='input',kind='object_channel',key='F7B1BF03'),
                dict(op='input',kind='object_channel',key='49FCE899')])])
        layer=dict(material='test',program='d2_lens_gear_pattern_v1',gear_variant=47)
        proof=[dict(material='test',adapter=dict(
            neutral_object_inputs=[dict(kind='object_channel',key='7AA347DD'),dict(kind='object_channel',key='F7B1BF03')],
            element_channel={'49FCE899':2}),tfx=dict(outputs={'8':dict(expression=original)}))]
        with patch('source_object_channels.load',return_value=[g]),patch('source_object_channels.write'):
            graph,gaps=compile_runtime('.', [layer],proof)
        self.assertEqual([],gaps)
        self.assertEqual(['7AA347DD'],[c['hash'] for c in graph['channels']])
        self.assertFalse(graph['adapter']['charge_input']['source_producer_recovered'])
        self.assertEqual({'F7B1BF03':'Unbound engine channel F7B1BF03'},
            proof[0]['unresolved_object_inputs_retained_as_neutral'])
        for charge in (0,.001,.25,.5,.999,1):
            self.assertEqual([charge+2]*4,evaluate(layer['object_constants']['8'],{'7AA347DD':[charge]*4}))
        with self.assertRaisesRegex(ValueError,'Missing runtime input'):
            evaluate(layer['object_constants']['8'],{})

    def ads_alias(self):
        return dict(component='80CECBA9',sha256='source-sha',channels={
            'D9C46BC4':dict(index=107,hash='D9C46BC4',offset=25728,status='decoded',
                bytecode='4a004c00',inputs=['79FD498A'],
                expression=decode(bytes.fromhex('4a004c00'),[],['79FD498A'])),
            '79FD498A':dict(index=145,hash='79FD498A',status='engine_leaf',inputs=[])})

    def test_source_ads_alias_uses_current_render_input_without_graph(self):
        g=self.ads_alias();layer=dict(material='test',program='d2_lens_gear_pattern_v1',gear_variant=53)
        source=dict(op='multiply',args=[dict(op='input',kind='object_channel',key='D9C46BC4'),
                                      dict(op='constant',value=[2]*4)])
        proof=[dict(material='test',adapter=dict(neutral_object_inputs=[dict(kind='object_channel',key='D9C46BC4')]),
                    tfx=dict(outputs={'1':dict(expression=source)}))]
        with patch('source_object_channels.load',return_value=[g]),patch('source_object_channels.write'):
            graph,gaps=compile_runtime('.', [layer],proof)
        self.assertIsNone(graph);self.assertEqual([],gaps)
        for aim in (0,.001,.25,.5,.999,1):
            self.assertEqual([aim*2]*4,evaluate(layer['object_constants']['1'],{'79FD498A':[aim]*4}))
        self.assertEqual([],proof[0]['adapter']['neutral_object_inputs'])
        alias=proof[0]['source_render_input_aliases'][0]
        self.assertEqual(['D9C46BC4','79FD498A'],[c['hash'] for c in alias['channels']])
        self.assertEqual('4a004c00',alias['channels'][0]['bytecode'])
        self.assertFalse(alias['interpolation_bypassed'])

    def test_render_lowering_preserves_interpolation_and_rejects_unknown(self):
        g=self.ads_alias();g['channels']['D9C46BC4']['interpolation']=dict(mode=2)
        with self.assertRaisesRegex(ValueError,'bypass interpolation'):lower_render_inputs(g,'D9C46BC4')
        g=self.ads_alias();g['channels']['79FD498A']['status']='decoded'
        g['channels']['79FD498A']['expression']=dict(op='input',kind='object_channel',key='D9C46BC4')
        with self.assertRaisesRegex(ValueError,'Stateful feedback'):lower_render_inputs(g,'D9C46BC4')
        g=self.ads_alias();g['channels']['79FD498A']['status']='engine_leaf'
        g['channels']['D9C46BC4']['expression']=dict(op='input',kind='object_channel',key='unknown')
        g['channels']['unknown']=dict(status='engine_leaf')
        with self.assertRaisesRegex(ValueError,'Unbound render provider'):lower_render_inputs(g,'D9C46BC4')


if __name__=='__main__':unittest.main()
