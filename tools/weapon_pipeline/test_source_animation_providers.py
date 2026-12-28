import copy
import unittest
from source_animation_providers import compile_program, REQUIRED


def fixture():
    source=dict(inventory_hash=7,component='owned',sha256='digest',group='one')
    stats=dict(schema=1,source=source,base={'rate':20},slots=[dict(initial='a',values={'a':{'rate':10},'b':{'rate':40}})])
    lifecycle=dict(source_component='owned',source_sha256='digest',group='one',barrel_component='barrel',barrel_source_sha256='barrel_digest',
        providers=[dict(index=i,expression=dict(op='constant',value=1),default=dict(literal_type=0,value=.2),writer_offset=i*16) for i in REQUIRED])
    return lifecycle,stats


class AnimationProviders(unittest.TestCase):
    def test_unknown_writer_must_not_use_known_default(self):
        lifecycle,stats=fixture();lifecycle['providers'][0]['expression']=None
        result=compile_program(lifecycle,stats)
        self.assertEqual(result['blocked_slots'],[4])
        self.assertEqual(result['providers'][0]['reason'],'unresolved_original_writer')

    def test_defaults_only_without_writer_and_with_original_type(self):
        lifecycle,stats=fixture();row=lifecycle['providers'][0];row['expression']=None;row.pop('writer_offset')
        self.assertEqual(compile_program(lifecycle,stats)['providers'][0]['status'],'typed_default')
        for invalid in (dict(value=.2),dict(literal_type=2,value=200),dict(literal_type=1,value=.1)):
            row['default']=invalid
            self.assertEqual(compile_program(lifecycle,stats)['providers'][0]['status'],'blocked')

    def test_dynamic_curve_and_initial_audit_sample_are_distinct(self):
        lifecycle,stats=fixture();expr=dict(op='curve',stat='rate',minimum=0,maximum=100,values=[2,4])
        lifecycle['providers'][0]['expression']=expr;result=compile_program(lifecycle,stats)
        self.assertEqual(result['providers'][0]['expression'],expr)
        self.assertEqual(result['providers'][0]['initial_audit_sample'],2.6)
        self.assertFalse(result['initial_samples_are_runtime_defaults'])
        del stats['base']['rate'];stats['slots']=[]
        self.assertEqual(compile_program(lifecycle,stats)['providers'][0]['reason'],'owned_investment_stat_not_exported')

    def test_mismatched_owner_is_rejected(self):
        lifecycle,stats=fixture();stats['source']['sha256']='other'
        with self.assertRaises(ValueError):compile_program(lifecycle,stats)

    def test_conditional_keeps_unbound_native_input(self):
        lifecycle,stats=fixture();row=lifecycle['providers'][0]
        row['expression']=dict(op='conditional',condition='native_owner_entity_flag_38c',
            if_true=copy.deepcopy(row['expression']),if_false=dict(op='constant',value=.1))
        result=compile_program(lifecycle,stats)
        self.assertFalse(result['source_expressions_ready']);self.assertFalse(result['java_ready'])
        self.assertNotIn('initial_audit_sample',result['providers'][0])
        self.assertEqual(result['required_native_conditions'],['native_owner_entity_flag_38c'])


if __name__=='__main__':unittest.main()
