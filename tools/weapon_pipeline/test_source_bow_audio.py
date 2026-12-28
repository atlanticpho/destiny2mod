import copy
import unittest
from test_native_audio import node
from source_bow_audio import compile_roles
from source_weapon_audio import PERSPECTIVE
from decode_action_selectors import fnv


class BowAudioTests(unittest.TestCase):
    def fixture(self):
        row=dict(name=fnv('fire'),sound='sound',start=0,flags_raw=0,
            parent_chain=[dict(schema='808091E3',start=0,flags_raw=0)])
        nodes={1:node('CAkEvent',[('ulActionID',2),('ulActionID',3)]),
            2:node('CAkActionPlay',[('idExt',4)]),3:node('CAkActionSetGameParameter',[('idExt',9)]),
            4:node('CAkSwitchCntr',[('ulGroupID',PERSPECTIVE)])}
        return {'component':[row]},{'sound':'bank'},{'bank':nodes},{'sound':dict(entry_event='00000001')}

    def test_named_source_release_keeps_parameters_as_unexecuted_evidence(self):
        result=compile_roles(*self.fixture())
        self.assertEqual([4],result['shot']['play']);self.assertEqual([],result['dry_fire']['play'])
        self.assertEqual(1,len(result['shot']['source_parameters']))
        self.assertTrue(result['unbound'])

    def test_conditional_parent_or_multiple_release_cannot_be_silently_selected(self):
        data=self.fixture();data[0]['component'][0]['parent_chain'][0]['schema']='808091D9'
        with self.assertRaisesRegex(ValueError,'unique'):compile_roles(*data)

    def test_exact_hip_ads_names_select_distinct_owned_roles(self):
        data=self.fixture();hip=data[0]['component'][0];hip['name']=fnv('hip fire')
        aimed=copy.deepcopy(hip);aimed['name']=fnv('ads fire');data[0]['component'].append(aimed)
        result=compile_roles(*data)
        self.assertEqual(fnv('hip fire'),result['shot']['node']['name'])
        self.assertEqual(fnv('ads fire'),result['aimed_shot']['node']['name'])
        aimed['parent_chain'][0]['schema']='808091D9'
        with self.assertRaisesRegex(ValueError,'unique'):compile_roles(*data)
        data=self.fixture();data[0]['component'].append(copy.deepcopy(data[0]['component'][0]))
        with self.assertRaisesRegex(ValueError,'unique'):compile_roles(*data)


if __name__=='__main__':unittest.main()
