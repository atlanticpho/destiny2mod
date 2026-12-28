"""Fingerprint-gated Praxic C13 gun-data publication to both real consumers.

Default is an external dry-run proposal. --apply additionally requires that
proposal's SHA and revalidates every input immediately before atomic writes.
Only weapon_3049715579_data.json in assets/data is writable. This is not a
source converter, JAR installer, build step, or client test.
"""
import argparse
import copy
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import sys
import uuid
import zipfile

sys.dont_write_bytecode = True
PROJECT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(PROJECT / 'tools'))
from artifact_store import ArtifactStore, atomic_json, identity, sha
from workspace_paths import resolve_project_path

NAME = 'weapon_3049715579_data.json'
NAMESPACE = 'destiny2_gunpack'
SOURCE_TOKEN = '74DCD179'
RESOURCE_ROOT = PROJECT / 'src/main/resources'
ROOTS = {kind: RESOURCE_ROOT / kind / NAMESPACE / 'data/guns' for kind in ('assets', 'data')}
TARGETS = {kind: root / NAME for kind, root in ROOTS.items()}
ALLOWED_TOP_LEVEL_CHANGES = {'source_sword', 'draw_time', 'put_away_time'}


def load(path):
    return json.loads(Path(path).read_text(encoding='utf-8-sig'))


def encoded(value):
    # shared atomic_json uses Path.write_text(newline=None), which translates
    # JSON formatting newlines to CRLF on Windows. Predict those actual bytes.
    return json.dumps(value, ensure_ascii=False, indent=2).replace('\n', os.linesep).encode('utf8')


def digest(value):
    return hashlib.sha256(encoded(value)).hexdigest()


def pin(path):
    path = Path(path).resolve()
    return dict(path=str(path), sha256=sha(path), bytes=path.stat().st_size)


def fingerprint(value):
    if not isinstance(value, str) or not re.fullmatch('[0-9a-f]{64}', value):
        raise ValueError('An explicit lowercase SHA256 is required')
    return value


def verified(row):
    if not isinstance(row, dict) or not {'path', 'sha256', 'bytes'} <= row.keys():
        raise ValueError('Incomplete source pin')
    path = Path(resolve_project_path(row['path'])).resolve()
    if not path.is_file() or sha(path) != fingerprint(row['sha256']) or path.stat().st_size != row['bytes']:
        raise ValueError('Source pin mismatch: ' + str(path))
    return path


def source_target(path):
    path = Path(path).resolve()
    if not path.is_relative_to(RESOURCE_ROOT.resolve()):
        raise ValueError('Integration resource escapes formal src/main/resources')
    for parent in (path, *path.parents):
        if parent.is_symlink() or parent.is_junction():
            raise ValueError('Reparse-point source refused: ' + str(parent))
        if parent == PROJECT:
            break
    return path


def peer_audit():
    paths = {kind: {p.name: p for p in root.glob('*.json')} for kind, root in ROOTS.items()}
    if paths['assets'].keys() != paths['data'].keys() or NAME not in paths['data']:
        raise ValueError('Gun-data consumer inventories differ')
    rows = []
    for name in sorted(paths['data']):
        pair = {kind: pin(source_target(paths[kind][name])) for kind in ROOTS}
        pair.update(name=name, semantic_equal=load(paths['assets'][name]) == load(paths['data'][name]))
        if name != NAME and not pair['semantic_equal']:
            raise ValueError('Unrelated gun-data pair already differs; no installation: ' + name)
        rows.append(pair)
    return rows


def differences(a, b, path=''):
    # Array payloads are one changed field, not thousands of trajectory scalars.
    if type(a) is not type(b):
        return [path]
    if isinstance(a, dict):
        result = []
        for key in sorted(a.keys() | b.keys()):
            child = path + '/' + key
            result.extend([child] if key not in a or key not in b else differences(a[key], b[key], child))
        return result
    return [] if a == b else [path]


def prepare(integration_path, expected_integration, candidate, expected_candidate):
    if sha(integration_path) != fingerprint(expected_integration):
        raise ValueError('Integration receipt fingerprint differs')
    if sha(candidate) != fingerprint(expected_candidate):
        raise ValueError('Immutable candidate JAR fingerprint differs')
    receipt = load(integration_path)
    if receipt.get('schema') != 1 or receipt.get('source_token') != SOURCE_TOKEN or len(receipt.get('files', [])) != 13:
        raise ValueError('Expected the exact thirteen-resource Praxic C13 integration')
    sources = [(source_target(verified(row)), row) for row in receipt['files']]
    if len({p for p, _ in sources}) != 13 or sum(p == TARGETS['data'] for p, _ in sources) != 1:
        raise ValueError('Ambiguous converted gun-data owner')
    for path, _ in sources:
        relative = path.relative_to(RESOURCE_ROOT)
        if path != TARGETS['data'] and not (relative.parts[:2] == ('assets', 'destiny2mod') and
            (relative.as_posix() == 'assets/destiny2mod/guardian_weapon_actions.json' or
             relative.as_posix().startswith('assets/destiny2mod/guardian_animations/'))):
            raise ValueError('Unexpected resource in C13 integration receipt: ' + str(path))
    proof_paths = {key: verified(receipt[key]) for key in
                   ('source_selector_proof', 'body_conversion', 'actual_locomotion_and_air', 'profile_binding')}
    binding = load(proof_paths['profile_binding'])
    if binding.get('source_token') != SOURCE_TOKEN:
        raise ValueError('The action conversion belongs to another source category')
    old = binding['source_data_before']
    # The frozen candidate itself must contain both the new source data and the
    # exact old assets-side consumer. No assumption that a build fixed parity.
    with zipfile.ZipFile(candidate) as jar:
        names = jar.namelist()
        for path, row in sources:
            entry = path.relative_to(RESOURCE_ROOT).as_posix()
            if names.count(entry) != 1 or hashlib.sha256(jar.read(entry)).hexdigest() != row['sha256']:
                raise ValueError('Candidate does not contain the pinned resource: ' + entry)
        peer_entry = TARGETS['assets'].relative_to(RESOURCE_ROOT).as_posix()
        if names.count(peer_entry) != 1 or hashlib.sha256(jar.read(peer_entry)).hexdigest() != fingerprint(old['sha256']):
            raise ValueError('Frozen assets-side baseline is not the proved pre-integration data')
    if sha(TARGETS['assets']) != old['sha256'] or TARGETS['assets'].stat().st_size != old['bytes']:
        raise ValueError('Assets-side gun data was edited after the frozen baseline; refusing overwrite')
    payload = load(TARGETS['data'])
    sword = payload.get('source_sword', {})
    if payload.get('source_inventory_hash') != 3049715579 or sword.get('source_type_input') != SOURCE_TOKEN \
            or sword.get('source_type_input_proof_sha256') != receipt['source_selector_proof']['sha256']:
        raise ValueError('Converted gun data lacks its proved source owner')
    if payload.get('draw_time') != binding['ready_clock'] or payload.get('put_away_time') != binding['put_away_clock']:
        raise ValueError('Converted ready/put-away clocks differ from source conversion')
    if len(binding.get('actions', [])) != 9:
        raise ValueError('Expected all nine C13 action bindings')
    for action in binding['actions']:
        if sword['actions'][action['action']]['clip'].lower() != 'native.' + action['source_clip'].lower():
            raise ValueError('Converted selected action is not the owned C13 action')
    before = {kind: pin(path) for kind, path in TARGETS.items()}
    changes = differences(load(TARGETS['assets']), payload)
    if not changes or {p.split('/')[1] for p in changes} != ALLOWED_TOP_LEVEL_CHANGES:
        raise ValueError('Unexpected changed field scope; refusing to rewrite the whole gun blindly')
    peers = peer_audit()
    candidate_pin, integration_pin = pin(candidate), pin(integration_path)
    if candidate_pin['sha256'] != expected_candidate or integration_pin['sha256'] != expected_integration:
        raise RuntimeError('Receipt or immutable candidate changed during validation')
    for _, row in sources:
        verified(row)
    for key in proof_paths:
        verified(receipt[key])
    basis = dict(integration_receipt=integration_pin, candidate=candidate_pin, candidate_identity=identity(candidate), source_token=SOURCE_TOKEN,
                 source_resources=[pin(p) for p, _ in sources], source_proofs={k: pin(p) for k, p in proof_paths.items()},
                 before=before, peers=peers, changed_fields=changes, proposed_sha256=digest(payload),
                 proposed_bytes=len(encoded(payload)))
    return payload, basis


def assert_unchanged(basis):
    verified(basis['integration_receipt'])
    for row in basis['source_proofs'].values():
        verified(row)
    if identity(basis['candidate']['path']) != basis['candidate_identity']:
        raise RuntimeError('Frozen candidate identity changed after validation')
    for row in basis['source_resources']:
        verified(row)
    for row in basis['before'].values():
        verified(row)
    if peer_audit() != basis['peers']:
        raise RuntimeError('Gun-data peer content changed after the proposal')


def atomic_restore(backup, target, expected_new, expected_old):
    # Restore exact preexisting bytes, not a reserialized approximation.
    if sha(target) != expected_new or sha(backup) != expected_old:
        raise RuntimeError('Rollback would overwrite a concurrent edit; refused')
    pending = target.with_name(target.name + '.rollback-' + uuid.uuid4().hex)
    try:
        shutil.copyfile(backup, pending)
        if sha(pending) != expected_old or sha(target) != expected_new:
            raise RuntimeError('Concurrent edit during exact rollback')
        os.replace(pending, target)
    finally:
        if pending.exists():
            pending.unlink()


def apply_pair(payload, basis, output, store):
    targets = list(TARGETS.items())
    with store.lock('praxic-category-gun-data'):
        assert_unchanged(basis)
        store.depend_on([basis['candidate']['path'], basis['integration_receipt']['path'],
                         *[p['path'] for p in basis['source_proofs'].values()]])
        backup = store.root / 'archive/managed/resource-backups' / ('praxic-category-pair-' + uuid.uuid4().hex)
        token = store.reserve('resource-backups', [backup])
        backup.mkdir(parents=True)
        saved = {}
        for kind, target in targets:
            saved[kind] = store.shared_copy(target, backup / kind / NAME)
        store.complete(token, disposable=False)
        journal = dict(schema=1, state='prepared', multi_file_atomic=False,
                       transaction_scope='two atomic_json replacements, exact backup rollback on caught errors',
                       before=basis['before'], proposed_sha256=basis['proposed_sha256'], backup_token=token,
                       backup={k: pin(v) for k, v in saved.items()}, written=[])
        atomic_json(output / 'transaction.json', journal)
        changed = []
        try:
            assert_unchanged(basis)
            for kind, target in targets:
                if sha(target) != basis['before'][kind]['sha256']:
                    raise RuntimeError('Consumer root changed before atomic replacement: ' + kind)
                atomic_json(target, payload)
                changed.append(kind)
                if sha(target) != basis['proposed_sha256']:
                    raise RuntimeError('Consumer replacement digest differs: ' + kind)
                journal.update(state='writing', written=changed.copy())
                atomic_json(output / 'transaction.json', journal)
            peers = peer_audit()
            others_before = [r for r in basis['peers'] if r['name'] != NAME]
            others_after = [r for r in peers if r['name'] != NAME]
            if others_before != others_after or any(not r['semantic_equal'] for r in peers):
                raise RuntimeError('Unexpected peer change during paired publication')
            for row in basis['source_resources']:
                if Path(row['path']) != TARGETS['data']:
                    verified(row)
            if any(sha(path) != basis['proposed_sha256'] or load(path) != payload for path in TARGETS.values()):
                raise RuntimeError('Both consumers must match the full proposed value and bytes')
            journal.update(state='committed', after={k: pin(p) for k, p in TARGETS.items()}, peer_audit_after=peers)
            atomic_json(output / 'transaction.json', journal)
            return journal
        except BaseException as error:
            failures = []
            for kind in reversed(changed):
                try:
                    atomic_restore(saved[kind], TARGETS[kind], basis['proposed_sha256'], basis['before'][kind]['sha256'])
                except Exception as rollback:
                    failures.append(dict(root=kind, error=str(rollback)))
            journal.update(state='rollback_blocked' if failures else 'rolled_back', failure=repr(error), rollback_failures=failures,
                           after={k: pin(p) for k, p in TARGETS.items()})
            atomic_json(output / 'transaction.json', journal)
            raise


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--integration-receipt', required=True, type=Path)
    parser.add_argument('--expected-integration-sha256', required=True)
    parser.add_argument('--candidate-jar', required=True, type=Path)
    parser.add_argument('--expected-candidate-sha256', required=True)
    parser.add_argument('--output', required=True, type=Path, help='New small receipt directory under the external workspace')
    parser.add_argument('--apply', action='store_true')
    parser.add_argument('--proposal', type=Path, help='Previously reviewed dry-run proposal.json; required with --apply')
    parser.add_argument('--expected-proposal-sha256')
    args = parser.parse_args()
    integration = Path(resolve_project_path(args.integration_receipt)).resolve()
    candidate = Path(resolve_project_path(args.candidate_jar)).resolve()
    store = ArtifactStore()
    output = store.safe(args.output)
    if output.exists():
        raise FileExistsError('Use a new external receipt directory; previous evidence is immutable: ' + str(output))
    payload, basis = prepare(integration, args.expected_integration_sha256, candidate, args.expected_candidate_sha256)
    proposal = dict(schema=1, tool=pin(__file__), applied=False, basis=basis, basis_sha256=digest(basis),
                    targets=[str(p) for p in TARGETS.values()], write_scope='only the two Praxic gun-data consumer roots',
                    other_guns_modified=False, tests_run=False, build_run=False, client_started=False,
                    byte_normalization='shared atomic_json serialization; source-converted values are unchanged',
                    crash_boundary='OS offers atomic replacement per file, not across two files. A prepared/writing journal is incomplete and must not be built; verify parity is the publication gate.')
    if args.apply:
        if args.proposal is None or args.expected_proposal_sha256 is None:
            raise ValueError('--apply requires the reviewed proposal path and explicit SHA256')
        if sha(args.proposal) != fingerprint(args.expected_proposal_sha256):
            raise ValueError('Reviewed dry-run proposal fingerprint differs')
        approved = load(args.proposal)
        if approved.get('applied') is not False or approved.get('tool') != proposal['tool'] or approved.get('basis_sha256') != proposal['basis_sha256']:
            raise ValueError('Tool or source basis changed since the reviewed dry run')
    output.mkdir(parents=True)
    atomic_json(output / 'proposal.json', proposal)
    result = dict(schema=1, applied=False, proposal=pin(output / 'proposal.json'), tool=pin(__file__), before=basis['before'],
                  candidate=basis['candidate'], source_resources_checked=13, source_token=SOURCE_TOKEN,
                  changed_field_count=len(basis['changed_fields']), peer_guns=len(basis['peers']) - 1,
                  source_values_preserved=True, tests_run=False, build_run=False, client_started=False)
    if args.apply:
        transaction = apply_pair(payload, basis, output, store)
        result.update(applied=True, transaction=pin(output / 'transaction.json'), after=transaction['after'],
                      peer_audit_before=basis['peers'], peer_audit_after=transaction['peer_audit_after'], other_guns_modified=False)
    else:
        # A dry run must finish with the original thirteen source pins and both
        # real consumer files intact, not merely avoid entering the apply loop.
        assert_unchanged(basis)
        result.update(after={k: pin(p) for k, p in TARGETS.items()}, production_bytes_unchanged=True,
                      proposed_pair_sha256=basis['proposed_sha256'])
    atomic_json(output / 'receipt.json', result)
    print(json.dumps(dict(applied=result['applied'], output=str(output), proposal_sha256=sha(output / 'proposal.json'),
                          source_resources_checked=13, peer_guns=result['peer_guns'], changed_fields=result['changed_field_count'])))


if __name__ == '__main__':
    main()
