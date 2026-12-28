import struct
import unittest
from source_action_channels import describe,compatible_copy
from check_source_pose_layers_native import adapt_clip,pose_error
import numpy as np


def fixture():
    b=bytearray(0x400)
    struct.pack_into('<Q',b,0,len(b))
    struct.pack_into('<4H',b,0x140,2,1,1,0)
    b[0x181]=1
    # Typed name array and one scalar constant codec.
    struct.pack_into('<I',b,0x90,1);struct.pack_into('<q',b,0x98,0x210-0xa8)
    struct.pack_into('<I',b,0x200,1);struct.pack_into('<I',b,0x208,0x80800070)
    struct.pack_into('<I',b,0x210,0xE96B3B72)
    struct.pack_into('<I',b,0x118,1)
    struct.pack_into('<q',b,0x20,0x240-0x20)
    struct.pack_into('<4H',b,0x240,2,1,0,0)
    return b


class ActionChannelsTests(unittest.TestCase):
    def test_stream_mode_is_not_composition_mode(self):
        b=fixture();r=describe(b,'x')
        self.assertEqual(r['stream_mode_raw'],0)
        self.assertEqual(r['composition_mode_raw'],1)
        self.assertEqual(r['names'],['E96B3B72'])

    def test_overlapping_masks_rejected(self):
        b=fixture();struct.pack_into('<I',b,0x11c,1)
        with self.assertRaisesRegex(ValueError,'masks'):describe(b,'x')

    def test_missing_block_rejected(self):
        b=fixture();struct.pack_into('<q',b,0x20,0)
        with self.assertRaisesRegex(ValueError,'Missing'):describe(b,'x')

    def test_name_type_checked(self):
        b=fixture();struct.pack_into('<I',b,0x208,0x80800006)
        with self.assertRaises(ValueError):describe(b,'x')

    def test_unsupported_codec_is_not_silently_sampled(self):
        b=fixture();struct.pack_into('<H',b,0x240,7)
        with self.assertRaisesRegex(ValueError,'Unsupported named'):compatible_copy(b,describe(b,'x'))

    def test_header_adapter_preserves_source_and_composition(self):
        b=bytes(fixture());adapted,h=adapt_clip(b)
        self.assertEqual(adapted[0x13c:0x144],b[0x140:0x148])
        self.assertEqual(adapted[0x144:],b[0x144:])
        self.assertEqual(b[0x13c:0x140],bytes(4))
        self.assertEqual(h['composition_mode_raw'],1)

    def test_quaternion_hemisphere_comparison(self):
        a=np.array([[0.,0.,0.,1.,2.,3.,4.,1.]])
        b=a.copy();b[:,:4]*=-1
        self.assertEqual(pose_error(a,b),0)
        b[:,4]+=1
        self.assertEqual(pose_error(a,b),1)


if __name__=='__main__':unittest.main()
