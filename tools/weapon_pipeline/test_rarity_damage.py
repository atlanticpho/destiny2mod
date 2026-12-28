import copy
import unittest

from rarity_damage import apply


class RarityDamageTests(unittest.TestCase):
    def fixture(self):
        return (dict(selected_group='source_group', blockers=[], values=dict(
            damage_per_bullet_column=dict(value=42, component='original'),
            precision_damage_scalar_column=dict(value=1.85))),
            dict(bullet=dict(damage=6,extra_damage=dict(head_shot_multiplier=1.6))))

    def test_all_five_api_tiers_and_precision(self):
        for tier,expected in [(2,4.2),(3,8.4),(4,12.6),(5,21),(6,29.4)]:
            report,data=self.fixture()
            r=apply(report,dict(tier=tier),data)
            self.assertEqual(expected,data['bullet']['damage'])
            self.assertEqual(1.85,data['bullet']['extra_damage']['head_shot_multiplier'])
            self.assertFalse(r['native_target_response_decoded'])

    def test_repeat_export_never_compounds_and_old_profile_is_replaced(self):
        report,data=self.fixture();data['target_damage']={'old':'profile'}
        apply(report,dict(tier=6),data);first=copy.deepcopy(data)
        apply(report,dict(tier=6),data)
        self.assertEqual(first,data)
        self.assertNotIn('target_damage',data)
        apply(report,dict(tier=3),data)
        self.assertEqual(8.4,data['bullet']['damage'])

    def test_unbound_source_or_missing_tier_keeps_existing_damage(self):
        for tier,change in [(None,{}),(7,{}),(3,{'selected_group':None}),
                            (3,{'blockers':['unknown group']}),(3,{'values':{}})]:
            report,data=self.fixture();report.update(change);before=copy.deepcopy(data)
            self.assertFalse(apply(report,dict(tier=tier),data)['installed'])
            self.assertEqual(before,data)

    def test_missing_precision_preserves_existing_ratio(self):
        report,data=self.fixture();del report['values']['precision_damage_scalar_column']
        r=apply(report,dict(tier=3),data)
        self.assertEqual(8.4,data['bullet']['damage'])
        self.assertEqual(1.6,data['bullet']['extra_damage']['head_shot_multiplier'])
        self.assertEqual('existing_mc_scalar',r['precision_source'])

    def test_split_explosion_is_not_replaced_with_one_ambiguous_scalar(self):
        report,data=self.fixture();data['bullet']['explosion']=dict(explode=True,damage=16)
        before=copy.deepcopy(data)
        self.assertFalse(apply(report,dict(tier=5),data)['installed'])
        self.assertEqual(before,data)

    def test_owned_impact_and_detonation_are_converted_separately_once(self):
        report,data=self.fixture()
        data['bullet']['explosion']=dict(explode=True,damage=20)
        report['values'].update(impact_damage_column=dict(value=40),detonation_damage_column=dict(value=35))
        result=apply(report,dict(tier=3),data)
        self.assertEqual(8,data['bullet']['damage'])
        self.assertEqual(7,data['bullet']['explosion']['damage'])
        self.assertEqual(7,result['converted_blast_damage'])
        again=copy.deepcopy(data);apply(report,dict(tier=3),data)
        self.assertEqual(again,data)
        for key in ('impact_damage_column','detonation_damage_column'):
            broken=copy.deepcopy(report);broken['values'][key]['value']=float('nan')
            before=copy.deepcopy(data)
            with self.assertRaises(ValueError):apply(broken,dict(tier=3),data)
            self.assertEqual(before,data)
            del broken['values'][key]
            self.assertFalse(apply(broken,dict(tier=3),data)['installed'])
            self.assertEqual(before,data)

    def test_simultaneous_projectiles_use_whole_shot_base_without_double_division(self):
        report,data=self.fixture();data['bullet']['bullet_amount']=12
        self.assertFalse(apply(report,dict(tier=3),data)['installed'])
        self.assertEqual(6,data['bullet']['damage'])
        report['values']['damage_per_shot_column']=dict(value=276)
        result=apply(report,dict(tier=3),data)
        self.assertEqual(55.2,data['bullet']['damage'])
        self.assertEqual('damage_per_shot_column',result['source_column'])
        apply(report,dict(tier=3),data)
        self.assertEqual(55.2,data['bullet']['damage'])

    def test_invalid_source_fails_before_mutation(self):
        for key,value in [('damage_per_bullet_column',float('nan')),('damage_per_bullet_column',-1),
                          ('precision_damage_scalar_column',float('inf'))]:
            report,data=self.fixture();report['values'][key]['value']=value;before=copy.deepcopy(data)
            with self.assertRaises(ValueError):apply(report,dict(tier=6),data)
            self.assertEqual(before,data)


if __name__=='__main__':unittest.main()
