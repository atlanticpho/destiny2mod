import copy
import unittest
from source_recoil_parameters import resolve


def ident(index,component=2):
    return dict(component=component,index=index,selector=-1 if component==2 else 0,name_hash='811C9DC5',flags=0)


def literal(value):
    return dict(**ident(0,0),handle=0,literal_is_sentinel=False,literal=value)


class AngularParameters(unittest.TestCase):
    def fixture(self):
        records=[]
        for index,value in ((62,.1),(63,.2),(64,.3)):
            records.append(dict(kind='scalar',order=index,offset=index*112,operation_raw=4,
                                outputs=[ident(index)],inputs=[literal(value),literal(0),literal(0)]))
        group=dict(hash='owned',tables=[],program=dict(records=records))
        owner=dict(tag='source',sha256='digest',table_schema='80802BDF',groups=[group])
        return owner,group

    def test_return_speed_preserves_rate_curve(self):
        o,g=self.fixture();g['tables']=[dict(index=7,input_stat_index=0,rows=[[1],[2]],minimum=0,maximum=100,interpolation='linear')]
        prior=dict(**ident(64),handle=0,literal_is_sentinel=True)
        curve=dict(**ident(0,0),handle=-800,literal_is_sentinel=True,column_reference=dict(table_index=7,column_index=0))
        g['program']['records'].append(dict(kind='scalar',order=100,offset=1000,operation_raw=2,
            outputs=[ident(64)],inputs=[prior,curve,literal(0)]))
        result=resolve(o,g)['parameters']['return_speed']
        self.assertIsNone(result['value'])
        self.assertEqual(result['expression']['args'][1]['stat'],'4284893193')
        self.assertEqual(result['expression']['args'][0]['value'],.3)

    def test_late_unsupported_override_blocks_binding(self):
        o,g=self.fixture();row=copy.deepcopy(g['program']['records'][-1]);row.update(order=99,operation_raw=999)
        g['program']['records'].append(row)
        with self.assertRaisesRegex(ValueError,'final angular'):resolve(o,g)

    def test_missing_writer_does_not_borrow_constant(self):
        o,g=self.fixture();g['program']['records'].pop()
        o['constants']=dict(groups=[dict(recoil_return_speed=dict(value=.3,offset=10))])
        with self.assertRaisesRegex(ValueError,'return_speed'):resolve(o,g)

    def test_slot_scope_is_not_ignored(self):
        o,g=self.fixture();g['program']['records'][-1]['outputs'][0]['selector']=0
        with self.assertRaises(ValueError):resolve(o,g)

    def test_negative_speed_rejected_zero_allowed(self):
        o,g=self.fixture();g['program']['records'][-1]['inputs'][0]['literal']=-1
        with self.assertRaises(ValueError):resolve(o,g)
        g['program']['records'][-1]['inputs'][0]['literal']=0
        self.assertEqual(resolve(o,g)['parameters']['return_speed']['value'],0)

    def test_missing_state_inputs_are_not_assigned_fake_defaults(self):
        o,g=self.fixture();result=resolve(o,g)
        self.assertEqual(result['state_parameters']['fraction_growth_0']['status'],'unresolved')
        self.assertFalse(result['state_fraction_input']['source_curve_provider_bound'])
        self.assertFalse(result['runtime_installed'])

    def test_fraction_decay_time_uses_its_own_writer(self):
        o,g=self.fixture()
        g['program']['records'].append(dict(kind='scalar',order=100,offset=1000,operation_raw=4,
            outputs=[ident(52)],inputs=[literal(.65),literal(0),literal(0)]))
        result=resolve(o,g)['state_parameters']['fraction_recovery_time']
        self.assertEqual(result['value'],.65)
        self.assertEqual(result['state_offset'],'0AA0')


if __name__=='__main__':unittest.main()
