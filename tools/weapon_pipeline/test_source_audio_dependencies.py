import struct
import tempfile
import unittest
import xml.etree.ElementTree as ET
from pathlib import Path
from unittest.mock import patch

from source_audio_dependencies import Dependencies,hirc_payloads,package_snapshot
from source_motion import sha,write
from native_audio_runtime import layers


def bank(entries):
    hirc=struct.pack('<I',len(entries))
    for ident,payload in entries:
        hirc+=struct.pack('<BII',2,4+len(payload),ident)+payload
    return b'BKHD'+struct.pack('<II',4,150)+b'HIRC'+struct.pack('<I',len(hirc))+hirc


def node(name,**fields):
    n=ET.Element('object',name=name)
    for k,v in fields.items():ET.SubElement(n,'field',name=k,value=str(v))
    return n


class DependenciesTests(unittest.TestCase):
    def test_negative_cache_is_invalidated_by_current_package_snapshot(self):
        with tempfile.TemporaryDirectory() as temp:
            root=Path(temp);packages=root/'game/packages';packages.mkdir(parents=True)
            package=packages/'w64_test.pkg';package.write_bytes(b'current')
            source=root/'source';folder=source/'audio_dependencies';folder.mkdir(parents=True)
            receipt=dict(action='audio-nodes',lookup_complete=True,strategy='DESTINY2_LATEST',
                package_pattern='.*',checked=100,package_snapshot_sha256=package_snapshot(root/'game'),
                receipt_sha256='receipt',requested=['00000003'],matches=[])
            write(folder/'lookup_history.json',[receipt])
            first=Dependencies(source,{},None,root/'game','charm','ps','wwiser')
            with patch.object(first,'lookup') as lookup:
                with self.assertRaisesRegex(ValueError,'no bank'):first.node('consumer',3)
                lookup.assert_not_called()
            package.write_bytes(b'new original package')
            second=Dependencies(source,{},None,root/'game','charm','ps','wwiser')
            with patch.object(second,'lookup',return_value={}) as lookup:
                with self.assertRaisesRegex(ValueError,'no bank'):second.node('consumer',3)
                lookup.assert_called_once()

    def test_hirc_boundary_and_duplicate_id_validation(self):
        self.assertEqual({12},set(hirc_payloads(bank([(12,b'original')]))))
        for data in (b'bad',bank([(12,b'a'),(12,b'b')]),bank([(12,b'a')])[:-1]):
            with self.assertRaises(ValueError):hirc_payloads(data)

    def test_selected_foreign_voice_is_resolved_without_importing_foreign_events(self):
        with tempfile.TemporaryDirectory() as temp:
            root=Path(temp);raw=root/'raw';raw.mkdir()
            for name,entries in [('A',[(1,b'layer')]),('B',[(2,b'voice'),(3,b'event')])]:
                p=raw/(name+'.bin');p.write_bytes(bank(entries))
                write(p.with_suffix('.json'),dict(metadata=dict(Type=26,SubType=6),sha256=sha(p.read_bytes())))
            layer=node('CAkLayerCntr');child=ET.SubElement(layer,'object',name='Children')
            ET.SubElement(child,'field',name='ulChildID',value='2')
            banks={'A':{1:layer},'B':{2:node('CAkSound',sourceID=77),3:node('CAkEvent')}}
            d=Dependencies(root,banks,lambda tag:raw/(tag+'.bin'),'game','charm','ps','wwiser')
            view=d.view('A')
            self.assertEqual([[77]],[[x['media'] for x in rows] for _,rows in layers(view,1,{})])
            self.assertEqual({1,2},set(view))
            self.assertNotIn(3,view)
            self.assertEqual('B',d.report()['external_objects'][0]['source_bank'])
            self.assertFalse(d.report()['foreign_events_used_for_role_selection'])

    def test_same_id_with_conflicting_authored_payload_is_not_chosen_by_bank_name(self):
        with tempfile.TemporaryDirectory() as temp:
            root=Path(temp);raw=root/'raw';raw.mkdir()
            for name,payload in [('A',b'first'),('B',b'other')]:
                p=raw/(name+'.bin');p.write_bytes(bank([(2,payload)]))
                write(p.with_suffix('.json'),dict(metadata=dict(Type=26,SubType=6),sha256=sha(p.read_bytes())))
            d=Dependencies(root,{'A':{2:node('CAkSound',sourceID=77)},'B':{2:node('CAkSound',sourceID=88)}},
                lambda tag:raw/(tag+'.bin'),'game','charm','ps','wwiser')
            with self.assertRaisesRegex(ValueError,'nonidentical'):d.node('consumer',2)

    def test_unresolved_requested_object_is_an_error_not_a_dropped_layer(self):
        with tempfile.TemporaryDirectory() as temp:
            d=Dependencies(Path(temp),{},None,'game','charm','ps','wwiser')
            with patch.object(d,'lookup',return_value={'matches':[]}) as lookup:
                for _ in range(2):
                    with self.assertRaisesRegex(ValueError,'no bank'):d.node('consumer',123)
                self.assertEqual(1,lookup.call_count)

    def test_only_selected_undeclared_and_globally_absent_switch_entry_can_be_silent(self):
        with tempfile.TemporaryDirectory() as temp:
            root=Path(temp);raw=root/'raw';raw.mkdir()
            p=raw/'A.bin';p.write_bytes(bank([(1,b'switch'),(2,b'voice')]))
            write(p.with_suffix('.json'),dict(metadata=dict(Type=26,SubType=6),sha256=sha(p.read_bytes())))
            switch=node('CAkSwitchCntr',ulGroupID=10)
            declared=ET.SubElement(switch,'object',name='Children')
            ET.SubElement(declared,'field',name='ulChildID',value='2')
            selected=ET.SubElement(switch,'object',name='CAkSwitchPackage')
            ET.SubElement(selected,'field',name='ulSwitchID',value='20')
            for ident in (2,3):ET.SubElement(selected,'field',name='NodeID',value=str(ident))
            receipt=dict(lookup_complete=True,strategy='DESTINY2_LATEST',package_pattern='.*',checked=100,
                package_snapshot_sha256='source_packages',receipt_sha256='receipt')
            d=Dependencies(root,{'A':{1:switch,2:node('CAkSound',sourceID=7)}},
                lambda tag:raw/(tag+'.bin'),'game','charm','ps','wwiser')
            with patch.object(d,'lookup',return_value=receipt):
                self.assertEqual([[7]],[[v['media'] for v in selection] for _,selection in layers(d.view('A'),1,{10:20})])
                self.assertEqual([1],d.report()['source_orphan_references'][0]['selected_path'])
                self.assertEqual([2],d.report()['source_orphan_references'][0]['declared_children'])
                ET.SubElement(declared,'field',name='ulChildID',value='3')
                with self.assertRaisesRegex(ValueError,'no bank'):layers(d.view('A'),1,{10:20})


if __name__=='__main__':unittest.main()
