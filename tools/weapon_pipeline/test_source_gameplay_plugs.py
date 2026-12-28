import os
import struct
import tempfile
import unittest
from pathlib import Path
from source_gameplay_plugs import decode,inspect,selected
from source_motion import read,write


class NativePlugTests(unittest.TestCase):
    def test_only_initial_plugs_are_selected_and_shared_plugs_are_deduplicated(self):
        item=dict(sockets=[dict(index=0,initial=7,plugs=[dict(hash=8)]),dict(index=1,initial=7),dict(index=2,initial=0)])
        self.assertEqual([7],selected(item))

    @unittest.skipUnless(os.environ.get('D2_GAMEPLAY_WORKBENCH'),'Requires extracted native plug resources')
    def test_native_frame_chain_is_not_discarded_when_api_stats_are_empty(self):
        root=Path(read(Path(os.environ['D2_GAMEPLAY_WORKBENCH'])/'3185293915/latest.json')['root'])
        item=read(root/'api_inventory.json');report=inspect(root,item)
        frame=next(p for p in report['plugs'] if p['inventory_hash']==item['sockets'][0]['initial'])
        self.assertEqual([439,1123,4766],[p['perk_index'] for p in frame['perks']])
        self.assertEqual([281733738,682617678,2917776374],[p['sandbox_hash'] for p in frame['perks']])
        self.assertFalse(report['runtime_effects_installed'])
        self.assertTrue(all(not p['runtime_effect_verified'] for p in frame['perks']))
        folder=root/'source/gameplay_plugs/raw'
        data=bytearray((folder/(frame['tag']+'.bin')).read_bytes())
        table=(folder/(report['sandbox_perk_map']['tag']+'.bin')).read_bytes()
        struct.pack_into('<i',data,frame['perks'][0]['inventory_row_offset'],0x7fffffff)
        with self.assertRaisesRegex(ValueError,'index out of bounds'):
            decode(data,frame['stats_perks_offset'],table)
        with tempfile.TemporaryDirectory() as temp:
            dest=Path(temp)/'source/gameplay_plugs';dest.mkdir(parents=True)
            manifest=read(root/'source/gameplay_plugs/manifest.json')
            manifest['plugs']=[];write(dest/'manifest.json',manifest)
            with self.assertRaisesRegex(ValueError,'selection is stale'):inspect(temp,item)


if __name__=='__main__':unittest.main()
