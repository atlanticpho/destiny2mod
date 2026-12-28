import copy
import unittest
import tempfile
from pathlib import Path
from unittest.mock import patch
from hud_mc_reticles import compile_program, compile_states, select_source, apply_report
from source_motion import read,write


def fixture():
    e = dict(status='decoded', expression=dict(op='constant', value=[1]*4), inputs=[], viewport_scaled=False)
    p = dict(offset=100, kind='line_segment', thickness_expression=0, opacity_expression=0,
             rotation_degrees_expression=0, origin=dict(expression_indices=[0, 0]),
             start=dict(expression_indices=[0, 0]), end=dict(expression_indices=[0, 0]),
             image_container=0xffffffff, symmetry_raw=4, mirror_x=False, mirror_y=False)
    return dict(tag='80A00001', source_sha256='a'*64, reference_extent=720,
                expressions=[e], primitive_bindings=dict(status='decoded', primitives=[p]), layers=[dict(offset=100)])


class McReticleTests(unittest.TestCase):
    def test_shared_sprint_reused_across_inventories_preserves_ads(self):
        compiled,_,_=compile_program(fixture())
        binding=dict(resource='destiny2_shared:by_content/caret',program=compiled,evidence={},state_switch='mc_sprint_state')
        with tempfile.TemporaryDirectory() as temp:
            root=Path(temp);resources=root/'pack';shared=root/'shared'
            (shared/'hud_sprint_source').mkdir(parents=True)
            ads=dict(hide=True)
            for n in (123,456):
                write(resources/f'assets/guns/index/guns/{n}.json',dict(data=f'guns:{n}',display=f'guns:{n}'))
                write(resources/f'assets/guns/data/guns/{n}.json',dict(source_inventory_hash=n))
                write(resources/f'assets/guns/display/guns/{n}.json',dict(crosshairs=dict(ads=ads)))
                with patch('shared_sprint_source.load',return_value=binding):
                    result=apply_report(dict(inventory_hash=n,graphics_programs=[],program_overrides=[]),resources,shared)
                display=read(resources/f'assets/guns/display/guns/{n}.json')
                self.assertEqual(display['crosshairs']['ads'],ads)
                self.assertEqual(display['crosshairs']['sprint'],{'source_program_ref':binding['resource']})
                self.assertTrue(result['states']['sprint']['complete_geometry'])
            self.assertEqual(len(list((resources/'assets/destiny2_shared/reticle_programs').rglob('*.json'))),1)
            # Custom sprint styles are explicit user data, not fallback templates.
            path=resources/'assets/guns/display/guns/123.json'
            display=read(path);display['crosshairs']['sprint']={'hide':True};write(path,display)
            with patch('shared_sprint_source.load',return_value=binding):
                result=apply_report(dict(inventory_hash=123,graphics_programs=[],program_overrides=[]),resources,shared)
            self.assertEqual(read(path)['crosshairs']['sprint'],{'hide':True})
            self.assertFalse(result['states']['sprint']['complete_geometry'])

    def test_rejected_shared_dot_in_old_reports_cannot_be_reinstalled(self):
        shared=dict(status='source_geometry_available',adapter='mc_sprint_shared_center_dot_v1',
                    mc_state='sprint',source_role='shared_center_dot',program=fixture())
        report=dict(graphics_programs=[],program_overrides=[],mc_shared_sprint=shared)
        states,_,details=compile_states(report)
        self.assertNotIn('sprint',states)
        self.assertEqual(details['sprint']['status'],'mc_legacy_fallback')

    def test_absent_name_uses_explicit_source_lookup_but_bound_unknown_does_not(self):
        g=fixture();g['expressions'][0].update(inputs=[dict(hash='DEADBEEF')],expression=dict(op='input',hash='DEADBEEF'))
        contract=dict(status='static_source_name_slots',lookup_profile='sk2999_01655370',missing_name_result=0,
                      supplied_names=['C29096C3','C4255DF6','4EC47F43'])
        program,_,omitted=compile_program(g,contract)
        self.assertFalse(omitted);self.assertEqual(program['absent_widget_inputs'],['DEADBEEF'])
        self.assertEqual(program['expressions'][0]['expression'],dict(op='constant',value=[0.]*4))
        contract['supplied_names'].append('DEADBEEF')
        self.assertIsNone(compile_program(g,contract)[0])

    def test_content_roles_match_properties_even_if_rows_are_reordered(self):
        def link(scope,field,tag,value):return dict(scope=scope,field=field,program=tag,component='owner',
                settings=dict(properties=[[267,value]],program_guard=0))
        report=dict(content_selection=[dict(component='owner',status='matched')],program_overrides=[
            link('weapon_definition','hud_state','base_hip',1),link('weapon_definition','hud_state_ironsights','base_ads',0),
            link('component_default','field_270','wrong_default',1),
            link('content_group','arbitrary_second','special_ads',0),link('content_group','arbitrary_first','special_hip',1)])
        self.assertEqual(select_source(report,'hud_state')[0]['program'],'special_hip')
        self.assertEqual(select_source(report,'hud_state_ironsights')[0]['program'],'special_ads')
        report['program_overrides'].append(link('content_group','conflict','different_hip',1))
        self.assertIsNone(select_source(report,'hud_state')[0])
        report['program_overrides']=report['program_overrides'][:4]+[dict(scope='content_group',field='null',status='absent',program=None)]
        self.assertEqual(select_source(report,'hud_state')[0]['program'],'base_hip')

    def test_unknown_input_omits_primitive_instead_of_inventing_default(self):
        g = fixture(); g['expressions'][0]['inputs'] = [dict(hash='DEADBEEF')]
        compiled, refs, missing = compile_program(g)
        self.assertIsNone(compiled); self.assertEqual(missing[0]['unknown_inputs'], ['DEADBEEF'])

    def test_unknown_unused_expression_does_not_block_known_geometry(self):
        g = fixture(); g['expressions'].append(dict(status='unsupported', inputs=[dict(hash='DEADBEEF')]))
        program, _, omitted = compile_program(g)
        self.assertEqual(len(program['expressions']), 1); self.assertFalse(omitted)

    def test_missing_texture_is_not_rendered_as_a_white_ring(self):
        g = fixture(); g['primitive_bindings']['primitives'][0]['image_container'] = 0x80a00003
        self.assertEqual(compile_program(g)[2][0]['reason'], 'texture_selection_unresolved')

    def test_named_binding_keeps_sprint_unassigned(self):
        report = dict(graphics_programs=[fixture()], program_overrides=[dict(scope='weapon_definition',
                      field='hud_state',program='80A00001')])
        states, _, details = compile_states(report)
        self.assertEqual(set(states), {'hip'}); self.assertEqual(details['sprint']['status'], 'mc_legacy_fallback')
        report['program_overrides'].append(dict(scope='content_group', field='field_200', program='80B00001'))
        states, _, details = compile_states(report)
        self.assertFalse(states); self.assertEqual(details['hip']['status'], 'content_override_selection_unresolved')

    def test_ambiguous_named_owners_do_not_pick_first(self):
        report = dict(graphics_programs=[fixture()], program_overrides=[dict(scope='weapon_definition',
                      field='hud_state',program=p) for p in ['80A00001','80B00001']])
        self.assertEqual(compile_states(report)[2]['hip']['status'], 'missing_or_ambiguous_source')


if __name__ == '__main__': unittest.main()
