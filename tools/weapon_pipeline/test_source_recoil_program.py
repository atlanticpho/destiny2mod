import copy
from pathlib import Path
import unittest
from source_motion import read
from source_recoil_program import resolve


class RecoilProgram(unittest.TestCase):
    def fixture(self,indirect=False):
        registry=read(Path(__file__).with_name('native_recoil_destinations.json'))
        def ident(index):return dict(component=2,index=index,selector=-1,name_hash='811C9DC5',flags=0)
        def column(t,c):return dict(component=0,index=0,selector=0,name_hash='811C9DC5',flags=0,
            handle=-1024+t*32+c,literal_is_sentinel=True,literal_bits='7F7FFFFF',column_reference=dict(table_index=t,column_index=c))
        zero=dict(component=0,index=0,selector=0,name_hash='811C9DC5',flags=0,handle=0,literal_bits='00000000')
        temp=dict(**ident(65),handle=0,literal_is_sentinel=True,literal_bits='7F7FFFFF')
        records=[]
        def add(index,operation,a,b=None):
            records.append(dict(kind='scalar',operation_raw=operation,order=len(records),offset=100+len(records)*112,
                outputs=[ident(index)],inputs=[a,b if b is not None else zero,zero]))
        tables=[dict(index=7,input_stat_index=5,columns=[None],rows=[[1],[.5]],minimum=0,maximum=100,interpolation='linear'),
                dict(index=3,input_stat_index=18,columns=[None]*8,rows=[[-.01]*8,[-.02]*8],minimum=0,maximum=100,interpolation='linear'),
                dict(index=1,input_stat_index=0,columns=[None],rows=[[.5],[.5]],minimum=0,maximum=100,interpolation='linear')]
        if indirect:add(65,4,column(7,0));add(65,2,temp,column(1,0))
        for ci,binding in enumerate(registry['destinations'].values()):
            add(binding['destination']['index'],2,temp if indirect else column(7,0),column(3,ci))
        # Reuse of the temporary after the angular writes must not change them.
        if indirect:add(65,4,column(1,0))
        owner=dict(tag='owner',sha256='sha',table_schema='80802BDF')
        group=dict(hash='group',tables=tables,program=dict(records=records))
        return owner,group

    def test_unnamed_nonstandard_table_order(self):
        o,g=self.fixture();r=resolve(o,g)
        self.assertEqual(r['curves']['recoil_pitch_min']['values'],[-.01,-.02])
        self.assertEqual(r['curves']['recoil']['values'],[1,.5])

    def test_temporary_uses_preceding_writer_not_future(self):
        o,g=self.fixture(True);r=resolve(o,g)
        self.assertEqual(r['extra_scale_curves'],['recoil_factor_0'])
        self.assertEqual(r['curves']['recoil_factor_0']['values'],[.5,.5])

    def test_late_unsupported_output_poisoned(self):
        o,g=self.fixture();row=copy.deepcopy(g['program']['records'][0]);row.update(order=100,operation_raw=987)
        g['program']['records'].append(row)
        with self.assertRaises(ValueError):resolve(o,g)

    def test_unknown_dependency_rejected(self):
        o,g=self.fixture(True);g['program']['records'][0]['operation_raw']=987
        with self.assertRaises(ValueError):resolve(o,g)

    def test_conflicting_input_override_rejected(self):
        o,g=self.fixture();o['input_overrides']=[dict(input_stat_index=5,value=20)]
        g['input_overrides']=[dict(input_stat_index=5,value=30)]
        with self.assertRaises(ValueError):resolve(o,g)

    def test_fixed_input_preserved(self):
        o,g=self.fixture();g['input_overrides']=[dict(input_stat_index=5,value=20)]
        self.assertEqual(resolve(o,g)['curves']['recoil']['fixed_input'],20)

    def test_named_declaration_contradiction_rejected(self):
        o,g=self.fixture();g['tables'][1]['columns'][0]='wrong_column'
        with self.assertRaises(ValueError):resolve(o,g)

if __name__=='__main__':unittest.main()
