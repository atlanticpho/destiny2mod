"""Audit consume_begin producers independently from the Void hand parent imports."""
import argparse
import hashlib
import json
from pathlib import Path
import struct
import sys

root = Path(__file__).resolve().parent
sys.path[:0] = [str(root / 'latest'), str(root.parent / 'weapon_pipeline')]
from hud_transition import decode_scalar_curve
from source_fire_effects import sequence_nodes
from source_object_channels import component
from trace_player import array, resource


def trace(folder, actor, sequence, graph):
    pins = {}
    def data(tag):
        raw = (folder / f'{tag}.bin').read_bytes()
        pins[tag] = hashlib.sha256(raw).hexdigest()
        return raw
    owner, source, channels = map(data, (actor, sequence, graph))
    writer, = [n for n in sequence_nodes(source) if n['schema'] == '808091D1']
    start = writer['offset']
    assert writer['parent'] == writer['start'] == 0
    assert source[start+28] == 2 and source[start+32] == 255 and source[start+36] == 0
    assert struct.unpack_from('<2f',source,start+20) == (0.,0.)
    expression = decode_scalar_curve(source,start+48,'latest',input_name='source_work_clock')['expression']
    assert expression == {'op':'constant','value':[1.]*4}
    idx, = struct.unpack_from('<I', source, start+40)
    body, = struct.unpack_from('<Q',source,resource(source,16)[1]+8)
    port = array(source,body+0x1f8,56)[idx]+16
    assert struct.unpack_from('<I',source,port+8)[0] == 0x80C3A7E8
    key = '%08X' % struct.unpack_from('<I',source,port+32)[0]
    assert key == '31F2C947'
    binding, = [at for at in array(owner,24,56)
                if struct.unpack_from('<IIQ',owner,at+24) == (int(sequence,16),0x808098D2,port)]
    tag,kind,endpoint = struct.unpack_from('<IIQ',owner,binding)
    assert (tag,kind) == (int(graph,16),0x808095B0)
    assert struct.unpack_from('<II',channels,endpoint) == (tag,0x808095AF)
    tables = component(channels,graph)['namespace_tables']
    assert not tables['parent']
    for scope in ('external','local'):
        row, = tables[scope]
        assert row['hash'] == row['target_hash'] == key and row['channel_index'] == idx
    return dict(actor=actor,sequence=sequence,graph=graph,source_sha256=pins,work=writer,
                key=key,expression=expression,forced_clear=False,interface_offset=port,
                wrapper_binding=binding,graph_endpoint=endpoint,namespaces=tables)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('directory',type=Path)
    folder = parser.parse_args().directory
    report = dict(producers=[trace(folder,*row) for row in (
        ('80C36CC5','80C3230C','80C32311'),('80C3347B','80C399BB','80C399BF'))],
        proves_hand_parent_connection=False, proves_unbreakable_selection=False)
    ports = (folder/'all-void-ports.txt').read_text(encoding='utf-8-sig').splitlines()
    report['EE02C835_aligned_matches'] = [row for row in ports if '=EE02C835' in row]
    assert [r.split()[0] for r in report['EE02C835_aligned_matches']] == ['80C31829']
    equipment = (folder/'equipment-ports.txt').read_text(encoding='utf-8-sig').splitlines()
    report['equipment_matches'] = [row for row in equipment if '=EE02C835' in row or '=31F2C947' in row]
    assert not report['equipment_matches']
    out = folder / 'consume-producers.json'
    out.write_text(json.dumps(report, indent=2), encoding='utf8')
    print(out)
