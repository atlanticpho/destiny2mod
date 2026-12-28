import copy
import unittest
from source_selector_adapter import adapt_actions
from player_motion import conditional_choices
from decode_action_selectors import fnv,select


class InvariantSelectorTests(unittest.TestCase):
    def row(self):
        return dict(action_hash=fnv('iron_sight_idle'),names=['iron_sight_idle'],type=2,links=[[3,0]],
            conditions=[dict(name_hash='BBBB',greater=1,less=-1,result=-1,names=[]),
                        dict(name_hash='CCCC',greater=-1,less=-1,result=-2,names=[])],
            choices=[[dict(clip='11111111',weight=1,bank_row=1)],[dict(clip='11111111',weight=1,bank_row=99)]])

    def test_identical_outputs_preserve_source_and_need_no_invented_token(self):
        row=self.row();original=copy.deepcopy(row)
        rows,proof=adapt_actions([row],{3:'AAAA'}, {},conditional_choices)
        self.assertEqual(original,row);self.assertFalse(proof)
        self.assertEqual(original,rows[0])
        self.assertEqual('11111111',select(rows[0],{3:'AAAA'})['choices'][0]['clip'])
        self.assertTrue(select(rows[0],{3:'AAAA'})['path'][0]['entry_fallback'])

    def test_divergent_empty_and_changed_weight_groups_are_not_collapsed(self):
        for change in ('clip','weight','empty'):
            row=self.row()
            if change=='empty':row['choices'][1]=[]
            else:row['choices'][1][0][change]='22222222' if change=='clip' else .5
            rows,proof=adapt_actions([row],{3:'AAAA'}, {},conditional_choices)
            self.assertFalse(proof);self.assertEqual(row,rows[0])

    def test_resolvable_original_keeps_its_gates(self):
        row=self.row();rows,proof=adapt_actions([row],{3:'BBBB'}, {},conditional_choices)
        self.assertFalse(proof);self.assertEqual(row,rows[0])
