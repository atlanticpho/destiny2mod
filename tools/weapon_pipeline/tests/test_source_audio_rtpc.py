"""Regression against an actual current bank150 voice pitch descriptor."""
import copy
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET
from source_audio_rtpc import decode


class SourceAudioRtpcTests(unittest.TestCase):
    def setUp(self):
        self.node = ET.parse(Path(__file__).parent / 'fixtures/business_voice_pitch_bank150.xml').getroot()

    def test_raw_current_property_and_curve_identity(self):
        result = decode(self.node, 150)
        self.assertEqual(result['parameter'], 'BF74EA1A')
        # The old parser annotates raw1 as LFE. Bank150 uses unified Pitch=1.
        self.assertEqual(result['property_name'], 'pitch_cents')
        self.assertEqual(result['curve'], int(self.node.find('.//field[@name="rtpcCurveID"]').get('value')))
        self.assertGreater(result['curve'], 0)
        self.assertGreater(result['points'][-1]['y'], result['points'][0]['y'])

    def test_missing_curve_identity_cannot_silently_default(self):
        curve = self.node.find('./field[@name="rtpcCurveID"]')
        self.node.remove(curve)
        with self.assertRaises(ValueError): decode(self.node, 150)

    def test_unverified_property_table_is_rejected(self):
        for version in (0, 134, 155):
            with self.assertRaises(ValueError): decode(self.node, version)

    def test_nonfinite_and_unordered_points_are_rejected(self):
        for value in ('nan', 'inf', '-inf'):
            node = copy.deepcopy(self.node)
            node.find('.//field[@name="To"]').set('value', value)
            with self.assertRaises(ValueError): decode(node, 150)
        points = self.node.findall('.//object[@name="AkRTPCGraphPoint"]')
        points[1].find('./field[@name="From"]').set('value', points[0].find('./field[@name="From"]').get('value'))
        with self.assertRaises(ValueError): decode(self.node, 150)


if __name__ == '__main__': unittest.main()
