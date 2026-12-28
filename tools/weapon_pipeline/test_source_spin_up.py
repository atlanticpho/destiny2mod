import copy
import unittest
from source_spin_up import apply


class SpinUpTest(unittest.TestCase):
    def item(self):
        return dict(hash=7,stats=[dict(hash=4284893193,value=360)],sockets=[
            dict(initial=h,plugs=[dict(hash=h)]) for h in (1853177948,3755070117)])

    def test_selected_perks_not_inventory_name(self):
        item=self.item();before=copy.deepcopy(item);data=dict(rpm=360,bullet=dict(damage=12),source_stats=dict(rpm=360))
        apply(item,data)
        self.assertEqual(data['rpm'],900);self.assertEqual(data['spin_up'],dict(time=1.38,base_rpm=360))
        self.assertEqual(data['bullet']['damage'],12);self.assertEqual(data['source_stats']['rpm'],360)
        self.assertEqual(item,before)
        self.assertFalse(data['source_spin_up']['native_curve_decoded'])

    def test_candidate_only_does_not_enable(self):
        item=self.item();item['sockets'][0]['initial']=0;data=dict(rpm=360)
        self.assertIsNone(apply(item,data));self.assertEqual(data,dict(rpm=360))

    def test_changed_api_rate_requires_review(self):
        item=self.item();item['stats'][0]['value']=450
        with self.assertRaisesRegex(ValueError,'base rate changed'):apply(item,{})


if __name__=='__main__':unittest.main()
