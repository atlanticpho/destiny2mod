"""TriggerRate containers are round-scheduled grains, not file-duration loops."""
import unittest
import xml.etree.ElementTree as ET
from test_native_audio import node
from source_sustained_audio import trigger_grains


class SustainedGrainTests(unittest.TestCase):
    def fixture(self):
        root = node('CAkRanSeqCntr', [('bIsContinuous',1),('eTransitionMode',5),
            ('eMode',0),('eRandomMode',0),('sLoopCount',0),('sLoopModMin',0),
            ('sLoopModMax',0),('_bIsUsingWeight',0),('wAvoidRepeatCount',1),
            ('fTransitionTime',100.0)])
        for child, weight in ((2,10000),(3,50000),(4,30000)):
            item = ET.SubElement(root, 'object', name='AkPlaylistItem')
            ET.SubElement(item, 'field', name='ulPlayID', value=str(child))
            ET.SubElement(item, 'field', name='weight', value=str(weight))
        return {1:root, **{i:node('CAkSound', [('sourceID',i*100)]) for i in (2,3,4)}}

    def test_source_weight_flag_and_avoid_count(self):
        nodes = self.fixture(); emit = lambda child:['owned:'+str(child)]
        result = trigger_grains(nodes,1,emit)
        self.assertEqual([1,1,1], [row['weight'] for row in result['choices']])
        self.assertEqual(1,result['avoid_repeat'])
        self.assertEqual(100.0,result['source_transition_ms'])
        self.assertFalse(result['original_rtpc_dsp_executed'])
        nodes[1].find('.//field[@name="_bIsUsingWeight"]').set('value','1')
        self.assertEqual([10000,50000,30000], [row['weight'] for row in trigger_grains(nodes,1,emit)['choices']])

    def test_actual_trigger_mode_required(self):
        nodes = self.fixture()
        nodes[1].find('.//field[@name="eTransitionMode"]').set('value','2')
        self.assertIsNone(trigger_grains(nodes,1,lambda child:['owned:'+str(child)]))

    def test_nested_random_and_invalid_avoid_fail_closed(self):
        nodes = self.fixture(); nodes[2].set('name','CAkRanSeqCntr')
        with self.assertRaisesRegex(ValueError,'Nested'):
            trigger_grains(nodes,1,lambda child:['owned:'+str(child)])
        nodes = self.fixture(); nodes[1].find('.//field[@name="wAvoidRepeatCount"]').set('value','3')
        with self.assertRaisesRegex(ValueError,'avoid count'):
            trigger_grains(nodes,1,lambda child:['owned:'+str(child)])


if __name__ == '__main__':unittest.main()
