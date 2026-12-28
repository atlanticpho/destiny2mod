import unittest
from source_parameter_runtime import ParameterRuntime,UnavailableInput


def leaf(key,hash):
    ns,i=map(int,key.split(':'))
    return dict(key=key,namespace=ns,index=i,status='property_input',property_hash=hash)


def expression(key,deps,op='input',spec=None):
    ns,i=map(int,key.split(':'))
    ast=dict(op='input',hash=deps[0]) if op=='input' else dict(op=op,args=[dict(op='input',hash=d) for d in deps])
    row=dict(key=key,namespace=ns,index=i,status='expression',dependencies=deps,
             expression_status='decoded',expression=ast)
    if spec:row['interpolation']=dict(spec,execution_recovered=True)
    return row


class ParameterRuntimeTests(unittest.TestCase):
    def test_shared_dependency_is_interpolated_once(self):
        rows={'1:0':leaf('1:0','aim'),'1:1':expression('1:1',['1:0'],spec=dict(mode=1,rates=[1.])),
              '0:0':expression('0:0',['1:1','1:1'],'add')}
        vm=ParameterRuntime(dict(parameters=rows));vm.begin(.1,properties={'aim':0.})
        self.assertEqual([0.]*4,vm.read('0:0','fire'))
        vm.begin(.1,properties={'aim':1.});a=vm.read('0:0','fire');b=vm.read('0:0','ads')
        self.assertEqual(a,b);self.assertAlmostEqual(.2,a[0],places=6)
        self.assertEqual(1,vm.evaluations[('1:1',None)])

    def test_action_curves_are_isolated_and_missing_is_not_one(self):
        row=dict(key='0:0',namespace=0,index=0,status='action_input',input_hash='blend')
        vm=ParameterRuntime(dict(parameters={'0:0':row}))
        vm.begin(.1,actions={'fire':{'blend':.2},'ads':{'blend':.8}})
        self.assertAlmostEqual(.2,vm.read('0:0','fire')[0]);self.assertAlmostEqual(.8,vm.read('0:0','ads')[0])
        with self.assertRaises(UnavailableInput):vm.read('0:0','missing')
        with self.assertRaises(UnavailableInput):vm.read('0:0')

    def test_velocity_survives_updates_and_action_release(self):
        rows={'1:0':leaf('1:0','input'),'0:0':expression('0:0',['1:0'],spec=dict(mode=3,accelerations=[2.],reset_opposing_velocity=False))}
        vm=ParameterRuntime(dict(parameters=rows));vm.begin(.1,properties={'input':0});vm.read('0:0','shot')
        for _ in range(3):vm.begin(.1,properties={'input':1});vm.read('0:0','shot')
        self.assertGreater(vm.actions['shot']['0:0']['velocity'][0],0)
        vm.release_action('shot');self.assertNotIn('shot',vm.actions)

    def test_explicit_initial_fallback_before_interpolation(self):
        rows={'1:0':leaf('1:0','input'),'1:1':expression('1:1',['1:0'],spec=dict(mode=1,rates=[1.]))}
        rows['1:1']['fallback']=dict(execution_recovered=True,algorithm='constant',value_raw=[.3]*4)
        vm=ParameterRuntime(dict(parameters=rows));vm.begin(.1,properties={'input':1})
        self.assertAlmostEqual(.3,vm.read('1:1')[0]);self.assertNotIn(('1:0',None),vm.evaluations)
        vm.begin(.1,properties={'input':1});self.assertAlmostEqual(.4,vm.read('1:1')[0])

    def test_vector_inputs_and_unresolved_fallback_fail_closed(self):
        rows={'1:0':leaf('1:0','vec')};vm=ParameterRuntime(dict(parameters=rows))
        vm.begin(.1,properties={'vec':[1,2,3,4]});self.assertEqual([1,2,3,4],vm.read('1:0'))
        rows['1:0']['fallback']=dict(schema='unknown')
        vm.begin(.1)
        with self.assertRaises(UnavailableInput):vm.read('1:0')


if __name__=='__main__':unittest.main()
