"""Admit retained decoder inputs by exact bytes, without relabelling their version.

This proves input identity only. It does not claim that a newer game's VM or
scheduler is equivalent to the retained offline conversion backend.
"""
import hashlib
import json
from pathlib import Path


def sha(data):
    return hashlib.sha256(data).hexdigest()


def identity(row):
    return (row['hash'].upper(), row['sha256'].lower(), row['bytes'], row['class'].upper())


def validate(rows, proof_path, backend_version):
    proof_bytes = Path(proof_path).read_bytes()
    proof = json.loads(proof_bytes)
    if proof.get('schema') != 1 or proof.get('backend_source_version') != backend_version:
        raise ValueError('Byte-equivalence backend identity differs')
    witnesses = {}
    for reference in proof['receipts']:
        payload = Path(reference['path']).read_bytes()
        if sha(payload) != reference['sha256']:
            raise ValueError('Retained extraction receipt changed: ' + reference['path'])
        for row in json.loads(payload):
            if row.get('status') == 'extracted' and row.get('source_version') == backend_version:
                witnesses[identity(row)] = True
    expected = {identity(row) for row in rows if row['source_version'] != backend_version}
    admitted = {identity(row) for row in proof['resources']}
    if admitted != expected or not admitted.issubset(witnesses):
        raise ValueError('New source input has no exact retained backend byte witness')
    return dict(policy='exact_retained_input_bytes', proof_sha256=sha(proof_bytes),
                source_versions=sorted({row['source_version'] for row in rows}),
                equivalent_resources=len(admitted), newer_vm_semantics_verified=False)


def build(rows, receipt_paths, backend_version):
    needed = {identity(row) for row in rows if row['source_version'] != backend_version}
    remaining = set(needed)
    receipts = []
    for path in receipt_paths:
        payload = Path(path).read_bytes()
        records = json.loads(payload)
        if not isinstance(records, list):
            continue
        available = {identity(row) for row in records
                     if isinstance(row, dict) and row.get('status') == 'extracted'
                     and row.get('source_version') == backend_version}
        if remaining & available:
            receipts.append(dict(path=str(Path(path).resolve()), sha256=sha(payload)))
            remaining -= available
        if not remaining:
            break
    if remaining:
        raise ValueError('Missing retained byte witnesses: ' + ', '.join(sorted(row[0] for row in remaining)))
    return dict(schema=1, backend_source_version=backend_version, receipts=receipts,
                resources=[dict(hash=tag,sha256=digest,bytes=size,**{'class':schema})
                           for tag,digest,size,schema in sorted(needed)])
