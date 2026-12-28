import unittest
from source_translation_expressions import lower, evaluate, conditions, NATIVE_CONDITION
from source_recoil_program import identity
from test_source_recoil_parameters import ident, literal
from source_recoil_parameters import resolve
from source_recoil_math import f32


def reference(index):
    return dict(**ident(index),handle=0,literal_is_sentinel=True)


def column(index=0):
    return dict(**ident(0,0),handle=-1024+index,literal_is_sentinel=True,
                column_reference=dict(table_index=0,column_index=index))


def record(order,op,args,outputs=(65,),kind='scalar'):
    return dict(order=order,offset=order*112,operation_raw=op,inputs=args,
                outputs=[ident(i) for i in outputs],kind=kind)


def fixture(records,tables=None):
    g=dict(hash='owned',tables=tables or [],program=dict(records=records))
    o=dict(tag='source',sha256='digest',table_schema='80802BDF',groups=[g])
    return o,g


class TranslationExpressions(unittest.TestCase):
    def test_conditional_write_preserves_previous_and_requires_explicit_flag(self):
        o,g=fixture([record(2,258,[reference(65),literal(.8),literal(0)]),
                     record(1,4,[literal(.7),literal(0),literal(0)])])
        state,_=lower(o,g);expr=state[identity(ident(65))]
        self.assertEqual(conditions(expr),[NATIVE_CONDITION])
        self.assertAlmostEqual(evaluate(expr,runtime_inputs={NATIVE_CONDITION:False}),.7)
        self.assertAlmostEqual(evaluate(expr,runtime_inputs={NATIVE_CONDITION:True}),.56)
        with self.assertRaises(KeyError):evaluate(expr)
        with self.assertRaises(ValueError):evaluate(expr,runtime_inputs={NATIVE_CONDITION:1})

    def test_conditional_without_prior_value_does_not_invent_zero(self):
        o,g=fixture([record(1,258,[literal(1),literal(.8),literal(0)])])
        self.assertIsNone(lower(o,g)[0][identity(ident(65))])

    def test_unknown_late_write_poisons_dependents(self):
        o,g=fixture([record(1,4,[literal(1),literal(0),literal(0)]),
                     record(2,514,[literal(1),literal(.8),literal(0)]),
                     record(3,2,[reference(65),literal(2),literal(0)],(52,))])
        state,_=lower(o,g)
        self.assertIsNone(state[identity(ident(65))])
        self.assertIsNone(state[identity(ident(52))])

    def test_multi_division_writes_all_targets_and_guards_zero(self):
        for divisor,expected in ((4,.125),(0,0)):
            o,g=fixture([record(1,8,[literal(.5),literal(divisor)],(10,12,11,13),'multi')])
            state,_=lower(o,g)
            self.assertEqual([evaluate(state[identity(ident(i))]) for i in (10,11,12,13)],[expected]*4)

    def test_recovery_follows_rate_and_burst_count_not_declared_constant(self):
        tables=[dict(index=0,input_stat_index=0,rows=[[2,3],[4,3]],minimum=0,maximum=100,interpolation='linear')]
        rows=[record(1,0,[literal(15),column(0),column(1)],(4,5),'multi'),
              record(2,2,[reference(4),literal(2),literal(0)],(52,))]
        rows.extend(record(i,4,[literal(.1),literal(0),literal(0)],(i,)) for i in (62,63,64))
        o,g=fixture(rows,tables)
        o['constants']=dict(groups=[dict(recoil_deceleration_time=dict(value=.25,offset=100))])
        result=resolve(o,g)['state_parameters']['fraction_recovery_time']
        self.assertFalse(result['declared_constant_present_in_expression'])
        self.assertAlmostEqual(evaluate(result['expression'],{'4284893193':0}),.6)
        self.assertAlmostEqual(evaluate(result['expression'],{'4284893193':100}),.1)

    def test_burst_branch_cases_match_native(self):
        for args,expected in (((15,5,1),.2),((0,5,3),.2),((15,0,3),0),((15,5,3),0)):
            o,g=fixture([record(1,0,list(map(literal,args)),(4,),'multi')])
            self.assertAlmostEqual(evaluate(lower(o,g)[0][identity(ident(4))]),expected)

    def test_native_op_one_is_bounded_complement_of_prior_recovery(self):
        for value in (-2.,0.,.04,.05,.1,.5,.9,.95,1.,2.):
            o,g=fixture([record(1,4,[literal(value),literal(0),literal(0)],(4,)),
                         record(2,1,[reference(4)],(28,29),'multi')])
            state,_=lower(o,g)
            expected=min(f32(.95),max(f32(.05),f32(1-f32(value))))
            for index in (28,29):self.assertEqual(evaluate(state[identity(ident(index))]),expected)

    def test_constant_column_needs_no_guessed_stat_id(self):
        table=dict(index=0,input_stat_index=99,rows=[[30],[30]],minimum=0,maximum=100,interpolation='linear')
        o,g=fixture([record(1,8,[literal(1),column()],(10,),'multi')],[table])
        expr=lower(o,g)[0][identity(ident(10))]
        self.assertAlmostEqual(evaluate(expr),1/30)
        table['rows'][1][0]=31
        self.assertIsNone(lower(o,g)[0][identity(ident(10))])

    def test_factory_charge_input_uses_raw_investment_not_display_time(self):
        table=dict(index=0,input_stat_index=10,rows=[[1],[.5]],minimum=0,maximum=100,interpolation='linear')
        o,g=fixture([record(1,4,[column(),literal(0),literal(0)],(4,))],[table])
        expr=lower(o,g)[0][identity(ident(4))]
        self.assertEqual(expr['stat'],'2961396640')
        self.assertAlmostEqual(evaluate(expr,{'2961396640':40}),.8)
        with self.assertRaises(KeyError):evaluate(expr,{'4284893193':40})

    def test_prior_expression_is_a_snapshot(self):
        o,g=fixture([record(1,4,[literal(.5),literal(0),literal(0)],(4,)),
                     record(2,2,[reference(4),literal(2),literal(0)],(52,)),
                     record(3,4,[literal(10),literal(0),literal(0)],(4,))])
        state,_=lower(o,g)
        self.assertEqual(evaluate(state[identity(ident(52))]),1)


if __name__=='__main__':unittest.main()
