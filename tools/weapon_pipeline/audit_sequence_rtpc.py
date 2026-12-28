"""Inventory current owned audio curves without treating labels as runtime producers."""
import argparse
import json
import xml.etree.ElementTree as ET
from pathlib import Path
from source_audio_rtpc import decode


def value(node, name, default=None):
    found = node.find('.//field[@name="' + name + '"]')
    return default if found is None else found.get('value')


def curve(node, version):
    result = decode(node, version)
    result['parameter'] = int(result['parameter'], 16)
    return result


def inspect(root):
    runtime = json.loads((root/'converted/first_person/native/weapon_1345867570_audio_runtime.json').read_text())
    gates = runtime['sequence_gates']
    owned = set()
    def walk(obj):
        if isinstance(obj, dict):
            if 'source_node' in obj: owned.add(obj['source_node'])
            if 'node' in obj and isinstance(obj['node'], int): owned.add(obj['node'])
            for k, v in obj.items():
                if k != 'source_xml': walk(v)
        elif isinstance(obj, list):
            for v in obj: walk(v)
    walk(gates['voices'])
    tree = ET.fromstring('<banks>'+(root/'source/audio_sequences/runtime_banks.xml').read_text()+'</banks>')
    rows = []; actions = []
    for bank in tree:
        for node in bank.findall('./object[@name="HircChunk"]/list/object'):
            ident = int(value(node, 'ulID', '0'))
            if ident in owned:
                props = [dict(id=int(value(p, 'pID')), value=float(value(p, 'pValue')))
                    for p in node.findall('.//object[@name="NodeInitialParams"]/object/list[@name="pProps"]/object')
                    if value(p, 'pValue') is not None]
                rows.append(dict(bank=bank.get('filename'), version=int(bank.get('version')), id=ident,
                    kind=node.get('name'), parent=value(node, 'DirectParentID'), properties=props,
                    curves=[curve(c, int(bank.get('version'))) for c in node.findall('.//object[@name="RTPC"]')]))
            if bank.get('filename') == '80D48627.bnk' and node.get('name', '').startswith('CAkAction'):
                actions.append(dict(id=ident, kind=node.get('name'), fields={f.get('name'):f.get('value')
                    for f in node.findall('.//field') if f.get('name') not in ('pData',)}))
    return dict(owned_nodes=rows, property_actions=actions, excluded=gates['excluded'])


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('root', type=Path); p.add_argument('--output', type=Path, required=True)
    args = p.parse_args(); report = inspect(args.root)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(report, indent=2)+'\n')
    print(json.dumps(dict(nodes=len(report['owned_nodes']),
        rtpc_ids=sorted({c['parameter'] for n in report['owned_nodes'] for c in n['curves']}),
        property_actions=report['property_actions']), indent=2))
