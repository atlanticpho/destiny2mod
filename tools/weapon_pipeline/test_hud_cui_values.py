import struct
import unittest

from hud_cui_links import decode_layout


def fixture():
    data=bytearray(0x180)
    def array(header,schema,payload,count):
        head=(len(data)+4+15)&~15
        data.extend(b'\0'*(head-len(data)))
        struct.pack_into('<Qq',data,header,count,head-header-8)
        data.extend(struct.pack('<QII',count,schema,0)+payload)
        struct.pack_into('<I',data,head-4,0x80809fb8)
        return head+16
    array(0x18,0x80803a3a,struct.pack('<I',0x77e00439),1)
    boolean=array(0x88,0x80803ab4,bytes([1,0]),2)
    array(0x98,0x80803abd,struct.pack('<2I',2,0xffffffff),2)
    colour=array(0xd8,0x80803aba,struct.pack('<4f',.25,.5,.75,1),1)
    group=array(0x48,0x80803a4c,bytes(64),1)
    owner=array(group+32,0x80803b0c,struct.pack('<I',1)+bytes(20),1)
    assignment=array(owner+8,0x80803ca3,bytes(24),1)
    path=len(data);data.extend(bytes(16))
    struct.pack_into('<qIq',data,assignment,path-assignment,0x202,0)
    struct.pack_into('<q',data,assignment+16,colour-assignment-16)
    animation=array(group+48,0x80803b2b,bytes(24),1)
    node=array(animation+8,0x80803b2d,bytes(32),1)
    track=array(node+8,0x80803b2f,bytes(48),1)
    key=array(track+32,0x80803b33,bytes(16),1)
    struct.pack_into('<qII',data,key,colour-key,0x80a9f491,1000)
    struct.pack_into('<Q',data,0,len(data))
    return data,boolean,colour


class CuiValueTests(unittest.TestCase):
    def test_colour_assignment_and_animation_share_full_float4(self):
        data,_,colour=fixture();layout=decode_layout(data)
        value=layout['assignments'][0]['value']
        key=layout['animation_tracks']['groups'][0]['nodes'][0]['tracks'][0]['keys'][0]
        self.assertEqual([.25,.5,.75,1],value['value'])
        self.assertEqual('float4',value['kind'])
        self.assertEqual(colour,value['offset'])
        self.assertEqual(value,key['value'])
        self.assertEqual('77E00439',layout['source_name_table'][0]['hash'])
        self.assertEqual([True,False],[v['value'] for v in layout['property_values'] if v['kind']=='boolean'])
        self.assertEqual([2,0xffffffff],[v['raw_u32'] for v in layout['property_values'] if v['kind']=='integer32'])

    def test_bad_colour_table_nonfinite_value_and_noncanonical_bool_rejected(self):
        for bad in ('schema','nan','bool'):
            data,boolean,colour=fixture()
            if bad=='schema':struct.pack_into('<I',data,colour-8,0x80803abb)
            elif bad=='nan':struct.pack_into('<f',data,colour+8,float('nan'))
            else:data[boolean]=2
            with self.assertRaises(ValueError):decode_layout(data)


if __name__=='__main__':unittest.main()
