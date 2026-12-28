import os
import struct
import unittest
from pathlib import Path
from source_gameplay_patterns import decode,inspect
from source_motion import read


def table(rows):
    data=bytearray(48+len(rows)*48)
    struct.pack_into('<Q',data,0,len(data))
    struct.pack_into('<I',data,8,len(rows));struct.pack_into('<q',data,16,16)
    struct.pack_into('<I',data,32,len(rows));struct.pack_into('<I',data,40,0x808052AE)
    for i,(global_id,content,group) in enumerate(rows):
        at=48+i*48
        struct.pack_into('<2I',data,at,100+i,global_id)
        struct.pack_into('<2I',data,at+16,content,group)
    return data


class PatternTests(unittest.TestCase):
    def test_authored_group_is_distinct_from_content_and_row_order(self):
        data=table([(22,33,44),(55,66,77)])
        row=decode(data,'00000037','00000042')
        self.assertEqual('0000004D',row['translation_group'])
        self.assertEqual(116,row['translation_group_offset'])
        self.assertNotEqual(row['translation_group'],row['content_group'])

    def test_missing_ambiguous_and_mismatched_identity_are_rejected(self):
        data=table([(22,33,44)])
        with self.assertRaisesRegex(ValueError,'Missing or ambiguous'):decode(data,'00000001','00000021')
        with self.assertRaisesRegex(ValueError,'content identity'):decode(data,'00000016','00000001')
        with self.assertRaisesRegex(ValueError,'Missing or ambiguous'):
            decode(table([(22,33,44),(22,33,55)]),'00000016','00000021')
        with self.assertRaisesRegex(ValueError,'no translation group'):
            decode(table([(22,33,0x811c9dc5)]),'00000016','00000021')

    def test_wrong_schema_and_truncation_are_rejected(self):
        data=table([(22,33,44)]);struct.pack_into('<I',data,40,0x80805B7C)
        with self.assertRaisesRegex(ValueError,'row schema'):decode(data,'00000016','00000021')
        with self.assertRaisesRegex(ValueError,'length'):decode(data[:-1],'00000016','00000021')

    @unittest.skipUnless(os.environ.get('D2_GAMEPLAY_WORKBENCH'),'Requires original pattern export')
    def test_original_aggressive_and_scout_bindings(self):
        for h,group in [(3185293915,'BEE93385'),(3361694400,'8DF21A25'),
                        (3361694403,'8DF21A25'),(3504336176,'8DF21A25')]:
            root=Path(read(Path(os.environ['D2_GAMEPLAY_WORKBENCH'])/str(h)/'latest.json')['root'])
            row=inspect(root,read(root/'api_inventory.json'),read(root/'source/catalog.json')['items'][0])
            self.assertEqual('decoded',row['status']);self.assertEqual(group,row['translation_group'])


if __name__=='__main__':unittest.main()
