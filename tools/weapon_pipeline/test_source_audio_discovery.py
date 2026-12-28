import os
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET
from source_weapon_audio import discover_sequence_events, sequence_sounds


class AudioDiscoveryTests(unittest.TestCase):
    def test_conditional_event_and_parameter_actions_are_not_dropped(self):
        event=ET.fromstring('<object name="CAkEvent"><field name="ulActionID" value="2"/>'
                            '<field name="ulActionID" value="3"/></object>')
        stop=ET.fromstring('<object name="CAkActionStop"><field name="idExt" value="4"/></object>')
        parameter=ET.fromstring('<object name="CAkActionSetGameParameter">'
                                 '<field name="idExt" value="99"/><field name="fValue" value="0.5"/></object>')
        switch=ET.fromstring('<object name="CAkSwitchCntr"><field name="ulGroupID" value="123"/></object>')
        row=dict(sound='sound',immediate_root=False,parent_chain=[dict(index=1,parent=0)])
        report=discover_sequence_events({'component':[row]}, {'sound':'bank'},
            {'bank':{1:event,2:stop,3:parameter,4:switch}}, {'00000001':['original_event']})
        item=report['sequences'][0]
        self.assertEqual(row,item['node'])
        self.assertEqual(['original_event'],item['events'][0]['names'])
        actions=item['events'][0]['actions']
        self.assertEqual(['CAkActionStop','CAkActionSetGameParameter'],[a['kind'] for a in actions])
        self.assertEqual(123,actions[0]['switch_group'])
        self.assertIn('0.5',actions[1]['source_xml'])
        self.assertFalse(report['runtime_installed'])
        self.assertFalse(report['event_selection_verified'])

    def test_missing_action_cannot_silently_produce_an_empty_event(self):
        event=ET.fromstring('<object name="CAkEvent"><field name="ulActionID" value="2"/></object>')
        with self.assertRaisesRegex(ValueError,'Missing source audio action'):
            discover_sequence_events({'c':[dict(sound='s')]},{'s':'b'},{'b':{1:event}},{})

    def test_event_selection_does_not_claim_conditional_sequence_is_executed(self):
        event=ET.fromstring('<object name="CAkEvent"/>')
        row=dict(sound='s',immediate_root=False,parent_chain=[dict(index=1,parent=0)])
        binding=dict(references=[dict(role='entry',event='00000001')])
        report=discover_sequence_events({'c':[row]},{'s':'b'},
            {'b':{1:event,2:event}},{},{'s':binding})
        self.assertTrue(report['event_selection_verified'])
        self.assertFalse(report['sequence_dispatch_verified'])
        self.assertEqual(['entry'],report['sequences'][0]['events'][0]['reference_roles'])
        self.assertEqual([],report['sequences'][0]['events'][1]['reference_roles'])

    @unittest.skipUnless(os.environ.get('D2_GAMEPLAY_WORKBENCH'),'Requires original resources')
    def test_real_fusion_fire_keeps_parent_conditions(self):
        from source_motion import read
        source=Path(os.environ['D2_GAMEPLAY_WORKBENCH'])/'1393021133/runs/cbaa1fa68104/source'
        links={r['hash64']:r['target'] for r in read(source/'audio_sequences/hash64_links.json')}
        result=sequence_sounds((source/'raw/80CF1A47.bin').read_bytes(),links)
        sound=next(r for r in result if r['sound']=='80D4C370')
        self.assertFalse(sound['immediate_root'])
        self.assertEqual([1,0],[r['index'] for r in sound['parent_chain']])
        self.assertEqual([48,32],[r['flags_raw'] for r in sound['parent_chain']])
        self.assertEqual('unresolved_parent_dispatch',sound['dispatch_status'])


if __name__=='__main__':unittest.main()
