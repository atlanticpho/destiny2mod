"""Owned sound topology checks against extracted resources, without decoding media again."""
import copy
import os
import unittest
import xml.etree.ElementTree as ET
from pathlib import Path
from source_motion import read, source_names
from source_weapon_audio import sequence_sounds
from source_charge_audio import compile_roles, DAMAGE_TYPE
from bind_mountaintop_audio import field


class ChargeAudioSourceTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        if not os.environ.get('D2_GAMEPLAY_WORKBENCH'):
            raise unittest.SkipTest('Requires extracted original resources')
        cls.root=Path(os.environ['D2_GAMEPLAY_WORKBENCH'])/'1393021133/runs/59303edbad8b'
        report=read(cls.root/'converted/source_weapon_audio_report.json')
        cls.bindings=report['sound_event_bindings']
        research=cls.root/'source/audio_sequences'
        links={r['hash64']:r['target'] for r in read(research/'hash64_links.json')}
        cls.sequences={t:sequence_sounds((cls.root/'source/raw'/f'{t}.bin').read_bytes(),links)
                       for t in report['source_sequence_sha256']}
        cls.banks={r['sound']:report['sound_event_bindings'][r['sound']]['bank']
                   for rows in cls.sequences.values() for r in rows}
        tree=ET.fromstring('<banks>'+(research/'runtime_banks.xml').read_text(encoding='utf-8')+'</banks>')
        cls.nodes={Path(b.get('filename')).stem:{field(n,'ulID'):n for n in b.findall('./object[@name="HircChunk"]/list/object')} for b in tree}
        cls.names=source_names([f'{i:08X}' for ns in cls.nodes.values() for i,n in ns.items() if n.get('name')=='CAkEvent'],Path('D:/download/Charm_Latest/wordlist.txt.gz'))
        cls.item=read(cls.root/'api_inventory.json')

    def compile(self,sequences=None):
        return compile_roles(self.root,sequences or self.sequences,self.banks,self.nodes,self.bindings,self.item,self.names)

    def test_owned_charge_fraction_gates_and_element_switch(self):
        r=self.compile()
        self.assertEqual(2,len(r['charge_roles']))
        self.assertEqual(0x28be9486,r['source_switches'][DAMAGE_TYPE])
        flare=next(v for v in r['charge_roles'] if not v['loop'])
        gate=next(g for g in flare['gates'] if g['key']=='7AA347DD')
        self.assertAlmostEqual(.7999,gate['minimum'],places=4)
        self.assertEqual('48F8193D',r['shot']['event'])
        self.assertFalse(r['native_sequence_scheduler_verified'])

    def test_ambiguous_sound_topology_cannot_silently_select_one(self):
        seq=copy.deepcopy(self.sequences)
        key=next(k for k,rows in seq.items() if any(r['name']=='7C1CD12A' for r in rows))
        seq[key].append(copy.deepcopy(next(r for r in seq[key] if r['name']=='7C1CD12A')))
        with self.assertRaisesRegex(ValueError,'unique owned'):self.compile(seq)

    def test_missing_firing_owner_is_not_replaced_by_sound_shape_or_name(self):
        seq=copy.deepcopy(self.sequences)
        for rows in seq.values():
            for row in rows:
                row['parent_chain']=[p for p in row['parent_chain'] if p['name']!='33505484']
        with self.assertRaisesRegex(ValueError,'unique owned'):self.compile(seq)


if __name__=='__main__':unittest.main()
