"""Publish the verified Thundercrash Work29 controls and explicit MC input contract.

The source is the retained six-layer VM export, not the hand-authored editor
project. Verify each current/decoder input pair before updating production.
"""
import argparse
import hashlib
import json
import math
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]


def digest(path):
    return hashlib.sha256(Path(path).read_bytes()).hexdigest()


def stage(source, output):
    document = json.loads(source.read_bytes())
    assert document['kind'] == 'native_thundercrash_work29_controls'
    assert document['inventory_hash'] == 119041298
    for row in document['source_byte_equivalence']:
        assert digest(row['current_path']) == digest(row['old_path']) == row['sha256'], row['tag']
    pin = document['source_phase_proof']
    assert digest(pin['path']) == pin['sha256']
    proof = json.loads(Path(pin['path']).read_bytes())
    assert digest(proof['main']['path']) == proof['main']['sha256']
    assert proof['actual_prediction_argument']['value'] == 1.0
    document['prediction_input'] = {
        'seconds': proof['actual_prediction_argument']['value'],
        'interpolation': proof['channels']['4B2EED7B']['interpolation']['spec'],
        'source': {'main': proof['main'], 'runtime_type': '808034FE', 'selector': 2,
                   'getter_rva': '004683A0'},
        'MC_adapter': 'accepted action18; actual MC velocity in blocks/second; body-centre block/entity sweep; gravity is zero during authoritative flight; original engine collision shape/filter are not ported',
    }
    document['admission'] = {'production_admitted': True, 'MC_paid_flight_action': 18,
                             'current_245114_full_state_dispatch_verified': False}
    document['unresolved'] = [
        'Native outer state scheduler is replaced by the MC authoritative paid flight phase',
        'Original independent-layer inheritance across source stages is not claimed',
        'Original engine query collision shape/filter are replaced by the MC body sweep',
    ]
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(json.dumps(document, ensure_ascii=False, separators=(',', ':')) + '\n', encoding='utf8')
    print('Published verified six-layer controls:', digest(output))


def stage_phases(receipt):
    """Install complete original single-activity phases into existing bindings."""
    proof = json.loads(receipt.read_bytes())
    bindings = json.loads((ROOT / 'src/main/resources/data/destiny2mod/guardian_native_sequence_actions.json').read_bytes())
    owned = {r['source_key']: r['action'] for r in bindings['bindings'] if r['inventory_hash'] == 119041298}
    actions = {r['action']: r for r in bindings['actions']}
    expected = {'78FE3586', '39961203', '1C11F22C', '08974143'}
    assert {r['action'] for r in proof['profiles']} == expected
    prepared = []
    for row in proof['profiles']:
        assert digest(row['source']['path']) == row['source']['sha256']
        assert digest(row['output']['path']) == row['output']['sha256']
        document = json.loads(Path(row['output']['path']).read_bytes())
        action = actions[owned[row['action']]]
        assert document['source_clip'] == action['source_clip']
        assert document['source_action'] == row['action']
        assert document['complete_clip_decoded'] and document['native_auxiliary_math']
        assert document['current_bytes_equal_decoder'] and document['source_layer_route'] is None
        assert len(row['samples']) == 3
        # The MC clip container has an integer extent. Keep the source's
        # 30 Hz keys and floating-point duration unchanged inside that extent;
        # rounding/re-timing every key would change the original playback.
        document['source_duration_ticks'] = document['length_ticks']
        document['length_ticks'] = math.ceil(document['source_duration_ticks'])
        assert all(0 <= key[0] <= document['length_ticks']
                   for track in document['tracks'].values() for key in track)
        output = ROOT / 'src/main/resources/assets/destiny2mod/guardian_animations' / (action['clip'] + '.json')
        prepared.append((output, document))
    for output, document in prepared:
        output.write_text(json.dumps(document, ensure_ascii=False, separators=(',', ':')) + '\n', encoding='utf8')
        print('Published complete phase:', document['source_action'], digest(output))


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source', type=Path)
    parser.add_argument('--phase-receipt', type=Path)
    parser.add_argument('--output', type=Path, default=ROOT / 'src/main/resources/assets/destiny2mod/arc/thundercrash_controls.json')
    args = parser.parse_args()
    if args.phase_receipt:
        stage_phases(args.phase_receipt)
    elif args.source:
        stage(args.source, args.output)
    else:
        parser.error('--source or --phase-receipt required')
