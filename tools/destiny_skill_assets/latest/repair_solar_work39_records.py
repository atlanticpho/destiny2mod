"""Refresh the two truncated published Work39 records from pinned source bytes.

The full publishers use source_auxiliary_records.snapshot too. This bounded
repair changes no shader, texture, timing, route, selected Work or source file.
"""
import argparse
import hashlib
import json
from pathlib import Path
import re
import struct
import prepare_solar_grenade_field_owner as base
from source_auxiliary_records import snapshot

ROOT = Path(__file__).resolve().parents[3]
JAVA = ROOT / 'src/main/java/com/atlanticpho/destiny2mod/client/render'
ASSETS = ROOT / 'src/main/resources/assets/destiny2mod'


def enc(value):
    return (json.dumps(value, ensure_ascii=False, indent=2, allow_nan=False) + '\n').encode()


def sha(data):
    return hashlib.sha256(data).hexdigest()


def catalog(owner):
    pin = JAVA / (owner + '.java')
    text = pin.read_text(encoding='utf8')
    path = ASSETS / re.search(r'CATALOG\s*=\s*"destiny2mod:([^"]+)"', text)[1]
    expected = re.search(r'SHA256\s*=\s*"([a-f0-9]{64})"', text)[1]
    data = path.read_bytes()
    if sha(data) != expected:
        raise ValueError('Changed installed catalog: ' + owner)
    return pin, text, path, expected, json.loads(data)


def parameter(doc, name):
    ref = doc['parameters'][name]
    path = ASSETS / ref['resource'].split(':', 1)[1]
    data = path.read_bytes()
    if len(data) != ref['bytes'] or sha(data) != ref['sha256']:
        raise ValueError('Changed installed parameter: ' + name)
    return path, json.loads(data)


def install_catalog(owner, value, receipt):
    pin, text, path, previous, _ = catalog(owner)
    data = enc(value)
    path.write_bytes(data)
    digest = sha(data)
    pin.write_text(text.replace(previous, digest), encoding='utf8')
    receipt.append(dict(owner=owner, previous_catalog_sha256=previous, catalog_sha256=digest))
    return digest


def repair():
    receipt = []; sources = []; changed = {}
    for owner, prefix in [('NativeDaybreakFxSourceAssetPins', 'daybreak_fx'),
                          ('NativeSolarWarlockMeleeSourceAssetPins', 'solar_warlock_melee')]:
        _, _, _, _, doc = catalog(owner)
        path, auxiliary = parameter(doc, prefix + '_auxiliary')
        _, timeline = parameter(doc, prefix + '_timeline')
        sequences = {row['sequence']: row for row in timeline['sequences']}
        for row in auxiliary['works']:
            if row['kind'] != 39:
                continue
            sequence = sequences[row['sequence']]; ref = sequence['source']; data = base.raw(ref['path'])
            if len(data) != ref['bytes'] or sha(data) != ref['sha256']:
                raise ValueError('Changed exact original source: ' + ref['path'])
            node = next(n for n in sequence['works'] if n['index'] == row['work'] and n['group'] == 'work')
            if node['offset'] != row['offset'] or node['kind'] != 39:
                raise ValueError('Published Work39 source identity differs')
            runtime_table = base.resource(data, 16)[1]
            pointer = base.array(data, runtime_table + 0xD0, 48)[row['work']] + 32
            runtime = pointer + struct.unpack_from('<q', data, pointer)[0]
            exact = snapshot(data, row['offset'], runtime, 39, row['sequence'], row['work'])
            for field in ('original_work', 'original_runtime'):
                if not bytes.fromhex(exact[field]).startswith(bytes.fromhex(row[field])):
                    raise ValueError('Installed prefix differs from exact source')
            row.update(exact)
            sources.append(dict(sequence=row['sequence'], work=row['work'], resource=row['tag'], source=ref,
                                source_work_offset=row['offset'], source_runtime_offset=runtime, work_bytes=64, runtime_bytes=96,
                                local_offset_bits=[f'{v:08X}' for v in struct.unpack_from('<4I', data, row['offset'] + 0x30)]))
        encoded = enc(auxiliary); path.write_bytes(encoded)
        doc['parameters'][prefix + '_auxiliary'].update(bytes=len(encoded), sha256=sha(encoded))
        changed[owner] = install_catalog(owner, doc, receipt)
    # This live catalog authenticates the shared melee owner. Its shaders and
    # resources are unchanged; update only that exact dependency and own pin.
    owner = 'NativeHammerStrikeSourceAssetPins'; _, _, _, _, doc = catalog(owner)
    dependency = 'NativeSolarWarlockMeleeSourceAssetPins'
    if dependency in doc['dependencies']:
        doc['dependencies'][dependency] = changed[dependency]
        install_catalog(owner, doc, receipt)
    return dict(catalogs=receipt, exact_sources=sources, modified_original_sources=False, GL=False, MC=False, visual=False)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__); parser.add_argument('--receipt', type=Path, required=True)
    args = parser.parse_args(); result = repair(); args.receipt.parent.mkdir(parents=True, exist_ok=True)
    args.receipt.write_bytes(enc(result)); print(json.dumps(result, ensure_ascii=False))
