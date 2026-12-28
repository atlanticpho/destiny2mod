"""Check Fusion's actual selected collision reader; no engine-wide scan or render."""
import struct
from pathlib import Path
import prepare_solar_grenade_field_owner as source
from divinity_current_native_index import BASE, CurrentNativeIndex
from trace_solar_grenade_geometry_upload import IMAGE, IMAGE_SHA


def main():
    directory=Path('E:/A2/fusion_source_20261016_run1')
    actual=source.read(directory/'stage1/fusion_source.json')['actual_contact_edge']
    raw=source.raw(actual['source']['path'])
    assert source.ref(actual['source']['path'])==actual['source']
    schema,definition=source.resource(raw,24)
    assert schema==0x80802AA1 and raw[definition+0x231]==1
    native=CurrentNativeIndex(IMAGE,IMAGE_SHA)
    for at,expected in [(0xBE46D4,'movzx edx, byte ptr [rcx + rax + 0x231]'),
                        (0xBE4713,'cmp dl, 1'),(0xBE4811,'call 0x14022f4c0')]:
        instruction=next(native.md.disasm(native.image[at:at+15],BASE+at,count=1))
        assert instruction.mnemonic+' '+instruction.op_str==expected
    timeline=source.read(directory/'stage1/native_timeline_v2.json')
    phase=next(r for r in timeline['sequences']if r['sequence']=='80C3CABF')
    work=phase['works'][2];binary=source.raw(phase['source']['path']);offset=work['offset']
    assert binary[offset+28]==0
    assert struct.unpack_from('<4I',binary,offset+12)==(0x3ECCCCCD,0x3ECCCCCD,0x3DCCCCCD,0x3DCCCCCD)
    print('PASS selected C2F942 mode1 -> BE4713 ->22F4C0; C3CABF Work0 .4s delay plus .1s duration.')
    print('MC contact normal and projected incoming axis remain explicit adapters; original contact170 writer/302F980 live producer are not claimed recovered.')


if __name__=='__main__':main()
