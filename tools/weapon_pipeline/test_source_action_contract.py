import unittest
from source_action_contract import inspect,runtime_aliases,compile_segmented_timing,bind_segmented_rounds,qualify_source_reload
from decode_action_selectors import fnv
from player_motion import export_clip_rows,export_action_hashes,validate_runtime_action_inputs


def row(name,clip):
    return dict(action_hash=fnv(name),names=[name],variants=[dict(runtime_conditions={},
        choices=[dict(clip=clip)] if clip else None)])


class ActionContractTests(unittest.TestCase):
    def test_owned_heat_never_uses_magazine_or_per_round_feed(self):
        selectors=dict(evaluations=[row('reload_enter','enter'),row('reload_continue_empty','vent'),
            row('reload_exit','exit'),row('reload_empty','generic'),row('reload_full','generic')])
        owner=dict(component='owned',source_sha256='hash',heat_schema='80802BB8',reloader_schema='8080AE86')
        report=dict(inventory_hash=123,heat_owners=[owner],selected_constants={'rounds_reload_at_a_time':dict(value=1.)})
        qualified=qualify_source_reload(selectors,report)
        contract=inspect(qualified)
        self.assertEqual('heat_vent',contract['reload_layout'])
        self.assertTrue(contract['mc_reload_supported'])
        self.assertEqual([],contract['missing_reload_stages'])
        self.assertNotIn('source_reload_contract',qualified)
        self.assertFalse(qualified['source_heat_contract']['ammunition_feed'])
        self.assertTrue({fnv(n) for n in ('reload_enter','reload_continue_empty','reload_exit')}<=export_action_hashes(qualified))
        aliases=runtime_aliases(qualified)
        self.assertEqual('reload_enter',aliases['vent_enter'])
        self.assertEqual('reload_continue_empty',aliases['vent_loop'])
        self.assertEqual('reload_exit',aliases['vent_exit'])
        self.assertNotIn('reload_empty',aliases)
        self.assertNotIn('reload_loop',aliases)
        report['heat_owners'].append(owner)
        with self.assertRaisesRegex(ValueError,'Ambiguous owned heat'):qualify_source_reload(selectors,report)

    def test_heat_action_names_alone_do_not_identify_a_heat_weapon(self):
        selectors=dict(evaluations=[row('reload_enter','enter'),row('reload_continue_empty','loop'),
            row('reload_empty','generic'),row('reload_full','generic')])
        self.assertEqual('magazine',inspect(qualify_source_reload(selectors,dict(heat_owners=[])))['reload_layout'])
        selectors['source_heat_contract']=dict(owner='stale cached owner')
        selectors['source_reload_contract']=dict(rounds_per_loop=1)
        fresh=qualify_source_reload(selectors,dict(heat_owners=[]))
        self.assertNotIn('source_heat_contract',fresh)
        self.assertNotIn('source_reload_contract',fresh)
        self.assertEqual('magazine',inspect(fresh)['reload_layout'])

    def test_round_count_requires_owned_native_constant(self):
        report=dict(inventory_hash=123,selected_group='A',selected_constants={'rounds_reload_at_a_time':dict(value=2.,offset=24)},
            owners=[dict(tag='owner',sha256='hash',groups=[dict(hash='A')])])
        bound=bind_segmented_rounds({},report)
        self.assertEqual(2,bound['rounds_per_loop']);self.assertEqual(24,bound['rounds_source']['offset'])
        report['selected_constants']['rounds_reload_at_a_time']['value']=1.5
        with self.assertRaisesRegex(ValueError,'reliable native'):bind_segmented_rounds({},report)
        report['selected_constants']={}
        with self.assertRaisesRegex(ValueError,'reliable native'):bind_segmented_rounds({},report)

    def test_segmented_reload_is_exported_but_not_admitted_as_magazine(self):
        selectors=dict(evaluations=[row('reload_enter','enter'),row('reload_continue_empty','shell'),
            row('reload_empty',None),row('reload_full',None)])
        report=inspect(selectors)
        self.assertEqual('segmented',report['reload_layout'])
        self.assertTrue(report['mc_reload_supported'])
        self.assertEqual(['reload_exit'],report['missing_reload_stages'])
        self.assertTrue({fnv('reload_enter'),fnv('reload_continue_empty')}<=export_action_hashes(selectors))
        self.assertEqual(['enter','shell'],[c['tag'] for c in export_clip_rows(selectors,
            [dict(tag=t) for t in ('enter','shell','unrelated')])])
        with self.assertRaisesRegex(ValueError,'Required MC actions'):
            validate_runtime_action_inputs(selectors)

    def test_no_exit_is_a_transition_not_an_invented_animation(self):
        selectors=dict(evaluations=[row('reload_enter','A'),row('reload_continue_empty','B')])
        aliases=runtime_aliases(selectors)
        self.assertEqual('reload_continue_empty',aliases['reload_loop'])
        self.assertNotIn('reload_tactical',aliases);self.assertNotIn('reload_end',aliases)
        proof={'reload_intro':dict(action='reload_enter',candidates=[dict(clip='A')]),
               'reload_loop':dict(action='reload_continue_empty',candidates=[dict(clip='B')])}
        config=compile_segmented_timing(proof,{'native.a':dict(animation_length=.5),'native.b':dict(animation_length=.9)})
        self.assertEqual((.5,.9,0.),(config['intro_seconds'],config['loop_seconds'],config['end_seconds']))
        self.assertEqual(.9,config['feed_seconds'])
        self.assertIn('MC feed',config['feed_policy'])
        proof['reload_loop']['candidates'].append(dict(clip='C'))
        with self.assertRaisesRegex(ValueError,'different lengths'):
            compile_segmented_timing(proof,{'native.a':dict(animation_length=.5),'native.b':dict(animation_length=.9),'native.c':dict(animation_length=1.)})

    def test_distinct_continue_conditions_are_not_silently_dropped(self):
        selectors=dict(evaluations=[row('reload_enter','A'),row('reload_continue_empty','B'),row('reload_continue','C')])
        with self.assertRaisesRegex(ValueError,'explicit source branch'):runtime_aliases(selectors)

    def test_unselected_branch_is_not_a_reload_clip(self):
        selectors=dict(evaluations=[row('reload_empty',None),row('reload_full',None)])
        report=inspect(selectors)
        self.assertEqual('unresolved',report['reload_layout'])
        self.assertFalse(report['mc_reload_supported'])

    def test_magazine_contract_preserves_native_candidates(self):
        selectors=dict(evaluations=[row('reload_empty','empty'),row('reload_full','full')])
        report=inspect(selectors)
        self.assertTrue(report['mc_reload_supported'])
        self.assertEqual(['empty'],report['actions'][0]['clips'])

    def test_owned_per_round_constant_overrides_generic_magazine_fallback(self):
        selectors=dict(evaluations=[row('reload_enter','enter'),row('reload_continue_empty','shell'),
            row('reload_empty','generic'),row('reload_full','generic')])
        self.assertEqual('magazine',inspect(selectors)['reload_layout'])
        report=dict(inventory_hash=123,selected_group='A',selected_constants={
            'rounds_reload_at_a_time':dict(value=1.,offset=1940)},owners=[
                dict(tag='owner',sha256='hash',groups=[dict(hash='A')])])
        qualified=qualify_source_reload(selectors,report)
        aliases=runtime_aliases(qualified)
        self.assertEqual('segmented',inspect(qualified)['reload_layout'])
        self.assertEqual('reload_enter',aliases['reload_intro'])
        self.assertEqual('reload_continue_empty',aliases['reload_loop'])
        self.assertNotIn('reload_empty',aliases)
        self.assertNotIn('reload_tactical',aliases)
        self.assertEqual(1940,qualified['source_reload_contract']['rounds_source']['offset'])
        self.assertTrue({fnv('reload_enter'),fnv('reload_continue_empty')}<=export_action_hashes(qualified))
        report['selected_constants']={}
        self.assertEqual(selectors,qualify_source_reload(selectors,report))


if __name__=='__main__':unittest.main()
