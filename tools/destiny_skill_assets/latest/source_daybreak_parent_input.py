"""Bind Daybreak's missing parent distance to actual MC steering events.

FF04497C belongs to the PRECEDING interface+20 and uses C3A1AA/selector14,
not the adjacent C3A1AB/selector15 clock. This checks the actual exporter,
getter and distance writer before publishing the explicit MC target adapter.
"""
import argparse
import hashlib
import json
from pathlib import Path
import struct
import sys

ROOT = Path(__file__).resolve().parents[3]
sys.path[:0] = [str(ROOT/'tools/weapon_pipeline'),
               'E:/destiny2mod-workspace/toolchains/research-python/weapon']
from divinity_current_native_index import CurrentNativeIndex, BASE, registrations
from current_native_schema_index import CurrentSchemaIndex
from source_named_fields import decode_interface_accessor
from source_object_channels import component
from repair_solar_work39_records import catalog, parameter, install_catalog, enc, sha

IMAGE = Path('E:/destiny2mod-workspace/research/runs/native-weapon-third-person-20261019/native-image/synthetic-image.bin')
IMAGE_SHA = '215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'
DAYBREAK = Path('E:/destiny2mod-workspace/research/runs/solar-super-feedback-20261025/daybreak')


def original(path):
    data = path.read_bytes()
    metadata = json.loads(path.with_suffix('.json').read_bytes())
    if sha(data) != metadata['sha256'].lower():
        raise ValueError('Changed original Daybreak parent source: '+str(path))
    return data


def source_contract(accessor_root):
    path = DAYBREAK/'attack-components/raw/80A5AA17.bin'
    body = original(path)
    if struct.unpack_from('<II', body, 0x600) != (0xFF04497C, 0):
        raise ValueError('Different original target-distance named export')
    interface=0x5E0
    if struct.unpack_from('<qI', body, interface) != (0x308-interface, 0x80C3A1AA):
        raise ValueError('Different original parent distance exporter/accessor connection')
    if interface+0x20!=0x600 or struct.unpack_from('<qI', body, 0x608)!=(0x308-0x608,0x80C3A1AB):
        raise ValueError('Original adjacent interface boundary changed; do not attach the next accessor to this key')
    if struct.unpack_from('<II', body, 0x308) != (0x80A5AA17, 0x80802D47):
        raise ValueError('Different original parent runtime owner')
    if struct.unpack_from('<f', body, 0x120+0x164)[0] != 0 or body[0x120+0x16E] != 3:
        raise ValueError('Different original initial target distance/state')
    accessor_path = accessor_root/'raw/80C3A1AA.bin'
    accessor = decode_interface_accessor(original(accessor_path))
    if accessor['entries'] != [dict(offset=64, owner_schema='80802D47', selector=14)]:
        raise ValueError('Different original distance accessor')
    neighbor_path=accessor_root/'raw/80C3A1AB.bin'
    neighbor=decode_interface_accessor(original(neighbor_path))
    if neighbor['entries'] != [dict(offset=64,owner_schema='80802D47',selector=15)]:
        raise ValueError('Adjacent clock accessor changed')
    graph_path = DAYBREAK/'impact-visual-components/raw/80C35D19.bin'
    graph = component(original(graph_path), '80C35D19')
    if graph['namespace_tables']['parent'] != [dict(offset=3504, namespace='811C9DC5',
            hash='FF04497C', channel_index=3, target_hash='FF04497C')]:
        raise ValueError('Different actual impact-child parent lookup')
    native = CurrentNativeIndex(IMAGE, IMAGE_SHA)
    schemas = CurrentSchemaIndex(native)
    descriptor = schemas.schema('80802D47')['native_identities'][0]['descriptor']
    registry = next(r for r in registrations(native,0xFA4421,0xFA6168)
                    if r['descriptor']==descriptor)
    if registry['methods'][14]['callback'] != hex(BASE+0xB98D0) or registry['methods'][15]['callback']!=hex(BASE+0xB8CE0):
        raise ValueError('Different registered distance/adjacent-clock getters')
    expected = {
        0xB98DA: 'xorps xmm0, xmm0',
        0xB98E0: 'movups xmmword ptr [rdx], xmm0',
        0xB98E6: 'cmp byte ptr [rcx + 0x16e], 0',
        0xB98ED: 'je 0x1400b9914',
        0xB98EF: 'call 0x1400b7bc0',
        0xB98F4: 'test al, al',
        0xB98F8: 'je 0x1400b9916',
        0xB98FA: 'movss xmm0, dword ptr [rbx + 0x164]',
        0xB9902: 'shufps xmm0, xmm0, 0',
        0xB9906: 'movups xmmword ptr [rdi], xmm0',
        0xB8CE0: 'movss xmm0, dword ptr [rcx + 0x160]',
        0xB7CE9: 'mov rdi, rcx',
        0xB7D3E: 'call 0x1400b7bc0',
        0xB7DD7: 'mov dword ptr [rdi + 0x164], eax',
        0xB7E3F: 'subps xmm2, xmm1',
        0xB7E42: 'mulps xmm2, xmm2',
        0xB7E67: 'rsqrtps xmm3, xmm4',
        0xB7EA4: 'movss dword ptr [rdi + 0x164], xmm0',
        0xBA95F: 'mov dword ptr [rsi + 0x164], 0',
        0xBAA5F: 'subps xmm1, xmm2',
        0xBAA62: 'mulps xmm1, xmm1',
        0xBAA80: 'rsqrtps xmm2, xmm4',
        0xBAABD: 'movss dword ptr [rsi + 0x164], xmm0',
    }
    checked=[]
    for rva,text in expected.items():
        ins=next(native.md.disasm(native.image[rva:rva+15], BASE+rva, count=1))
        if ins.mnemonic+' '+ins.op_str != text:
            raise ValueError('Different original target-distance instruction: '+hex(rva))
        checked.append(dict(rva=f'{rva:08X}',instruction=text,bytes=ins.bytes.hex()))
    return dict(key='FF04497C',parent_component='80A5AA17',export_interface_offset=interface,key_offset=interface+0x20,
        accessor='80C3A1AA',getter='80802D47:14 / B98D0',runtime_offset=0x164,
        adjacent_interface=dict(offset=0x608,accessor='80C3A1AB',getter='80802D47:15 / B8CE0',runtime_offset=0x160,excluded=True),
        original_initial_value=0,original_initial_state=3,
        original_update='B7CA0/BA7B0 clears+164, then writes XYZ length of actual target-position minus carrier-position; B98D0 returns zero for state0 or invalid target',
        MC_input='Existing authoritative steering query target, including real target loss; at CONTACT transmit target-center to actual contact distance in source units; parent REMOVED restores original child zero',
        native_targeting_algorithm_reimplemented=False,MC_adapter=True,
        original_particle='80C35D10',original_CPU='80C35D0A',
        original_CPU_and_material_changed=False,
        source_pins=[dict(path=str(p),bytes=p.stat().st_size,sha256=sha(p.read_bytes()))
                     for p in (path,accessor_path,neighbor_path,graph_path)],
        image_sha256=IMAGE_SHA,checked_instructions=checked)


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--accessor-root',type=Path,required=True)
    parser.add_argument('--out',type=Path,required=True)
    parser.add_argument('--install',action='store_true')
    args=parser.parse_args()
    proof=source_contract(args.accessor_root)
    receipt=[]
    if args.install:
        owner='NativeDaybreakFxSourceAssetPins'
        _,_,_,_,doc=catalog(owner)
        path,data=parameter(doc,'daybreak_fx_inputs')
        admission=data['admission']
        admission['unresolved'].pop('FF04497C',None)
        admission['MC_parent_input_bindings']={'FF04497C':proof}
        payload=enc(data)
        path.write_bytes(payload)
        doc['parameters']['daybreak_fx_inputs'].update(bytes=len(payload),sha256=sha(payload))
        install_catalog(owner,doc,receipt)
    args.out.write_bytes(enc(dict(parent_input=proof,catalogs=receipt,MC=False,visual_acceptance=False)))
    print(json.dumps(dict(original_getter_verified=True,original_update_verified=True,
                         explicit_MC_target_distance=True,adjacent_accessor_excluded=True,installed=args.install,catalogs=receipt)))


if __name__=='__main__':main()
