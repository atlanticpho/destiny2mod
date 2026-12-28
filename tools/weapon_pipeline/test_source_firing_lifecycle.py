import struct
import unittest
from source_firing_lifecycle import burst_gate,firing_output,after_successful_shot,decode_trigger


class FiringLifecycleTests(unittest.TestCase):
    def test_count_zero_is_unbounded_and_count_truncates(self):
        self.assertEqual(burst_gate(0,0,1000),(True,False))
        self.assertEqual(burst_gate(3.9,3.9,2),(False,False))
        self.assertEqual(burst_gate(3.9,3.9,3),(False,True))

    def test_firing_is_event_or_active_phase_not_timer_alone(self):
        self.assertFalse(firing_output(0,4,.1,1))
        self.assertTrue(firing_output(1,4,.1,1))
        self.assertTrue(firing_output(0,1,.1,0))
        self.assertTrue(firing_output(0,1,0,1))
        self.assertFalse(firing_output(4,1,0,0))

    def test_semi_consumes_trigger_but_minimum_keeps_burst(self):
        args=dict(minimum=0,maximum=0,shot_count=1,trigger=True,forced_stop=False,
                  firing_mode=1,source_rate=10,total_recovery=.1,active_recovery=0)
        self.assertEqual(after_successful_shot(**args)['phase'],4)
        self.assertEqual(after_successful_shot(**{**args,'firing_mode':0})['phase'],1)
        self.assertEqual(after_successful_shot(**{**args,'minimum':3,'maximum':3})['phase'],1)
        self.assertEqual(after_successful_shot(**{**args,'minimum':3,'maximum':3,'shot_count':3})['phase'],4)

    def fixture(self,profile):
        old=profile=='sk2999';w=24 if old else 32
        ins=0x8080388a if old else 0x80802a9c;definition=ins+1
        b=bytearray(0x700);base=0x280
        struct.pack_into('<IIQ',b,base,0x80abcdef,ins,0x100)
        struct.pack_into('<IIQ',b,0x100,0x80abcdef,definition,base)
        for i in range(3):struct.pack_into('<qI',b,base+16+i*w,-16-i*w,0x80abcdef-i)
        b[base+16+3*w:base+16+3*w+4]=bytes((0,1,2,1))
        d=dict(fields=dict(trigger=dict(schema=f'{definition:08X}',flags=29 if old else 31,offset=0x80)))
        return b,d,base

    def test_versioned_owned_trigger_fields(self):
        for profile in ('latest','sk2999'):
            b,d,base=self.fixture(profile)
            row=decode_trigger(b,0x200,d,'80ABCDEF',profile)
            self.assertEqual((row['hip_mode'],row['ads_mode'],row['input_kind']),(0,1,2))
            self.assertEqual(row['mode_offset'],base+(0x58 if profile=='sk2999' else 0x70))
            self.assertEqual(row['mode_block_raw'],'0001020100000000')

    def test_wrong_trigger_owner_and_interface_are_rejected(self):
        for profile in ('latest','sk2999'):
            b,d,base=self.fixture(profile);b[base]=0
            with self.assertRaises(ValueError):decode_trigger(b,0x200,d,'80ABCDEF',profile)
            b,d,base=self.fixture(profile);struct.pack_into('<q',b,base+16,0)
            with self.assertRaises(ValueError):decode_trigger(b,0x200,d,'80ABCDEF',profile)


if __name__=='__main__':unittest.main()
