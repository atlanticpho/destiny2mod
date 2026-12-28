"""Regenerate loaded multi-output udiv stages from their pinned original DXBC.

The lowerer snapshots operands before writing either destination. Original
instructions, bindings and render states are preserved; historical bundles
that are not loaded are not rewritten.
"""
import argparse
import hashlib
import json
import re
from pathlib import Path
import prepare_solar_grenade_compute as compute
import solar_particle_dxbc_source as port
from repair_solar_work39_records import ASSETS, JAVA, catalog, enc, install_catalog


def sha(data):
    return hashlib.sha256(data).hexdigest()


def repair():
    changed = {}; stages = []; receipts = []
    # Resolve the actual loader pins, rather than copying another old bundle.
    for pin in JAVA.glob('*SourceAssetPins.java'):
        if not re.search(r'CATALOG\s*=\s*"destiny2mod:', pin.read_text()):
            continue
        owner = pin.stem
        _, _, _, _, doc = catalog(owner)
        touched = False
        for row in doc.get('stages', []):
            instructions = row.get('ABI', {}).get('original_instructions', [])
            if not any(i['opcode'] == 'udiv' for i in instructions):
                continue
            original = row['source_DXBC']; source = Path(original['path'])
            raw = source.read_bytes()
            if sha(raw) != original['sha256'] or len(raw) != original['bytes']:
                raise ValueError('Changed actual shader source: ' + str(source))
            body, abi = port.lower(compute.disassemble(raw), row['stage'], source.with_suffix('.hlsl').read_text())
            if abi != row['ABI']:
                raise ValueError('Original shader ABI changed: ' + row['material'])
            wrapper = port.source_canvas_wrapper(body, abi, row['stage']).encode()
            ref = row['wrapper']; target = ASSETS / ref['resource'].split(':', 1)[1]
            previous = target.read_bytes()
            if sha(previous) != ref['sha256']:
                raise ValueError('Changed loaded shader: ' + str(target))
            if previous == wrapper:
                continue
            target.write_bytes(wrapper)
            ref.update(bytes=len(wrapper), sha256=sha(wrapper))
            row['body_sha256'] = sha(body.encode())
            stages.append(dict(material=row['material'], stage=row['stage'], source=original,
                               resource=ref['resource'], previous_sha256=sha(previous), sha256=sha(wrapper)))
            touched = True
        if touched:
            changed[owner] = install_catalog(owner, doc, receipts)
    # Existing dependency hashes authenticate a catalog's actual reader graph.
    # Update only dependencies on owners changed above, including direct chains.
    # Include current pins on an idempotent run too: a caller may have published
    # a shared-resource receipt before this repair updated its parent catalog.
    changed.update({p.stem: catalog(p.stem)[3] for p in JAVA.glob('*SourceAssetPins.java')
                    if re.search(r'CATALOG\s*=\s*"destiny2mod:', p.read_text())})
    while changed:
        pending = {}
        for pin in JAVA.glob('*SourceAssetPins.java'):
            if not re.search(r'CATALOG\s*=\s*"destiny2mod:', pin.read_text()):
                continue
            owner = pin.stem; _, _, _, _, doc = catalog(owner)
            dependencies = doc.get('dependencies', {})
            replacements = {k: v for k, v in changed.items() if k in dependencies and dependencies[k] != v}
            touched = bool(replacements); dependencies.update(replacements)
            # The older live additions store these same dependencies as top
            # level fields. 'previous_catalog_sha256' is historical evidence,
            # not an input to the current reader, and remains untouched.
            for prefix, source_owner in dict(base='NativeSolarSourceAssetPins',
                    thermite='NativeThermiteSourceAssetPins', fusion='NativeFusionSourceAssetPins',
                    incendiary='NativeIncendiarySourceAssetPins', firebolt='NativeFireboltSourceAssetPins',
                    healing='NativeHealingSourceAssetPins', tripmine='NativeTripmineSourceAssetPins',
                    swarm='NativeSwarmSourceAssetPins').items():
                key = prefix + '_catalog_sha256'
                if key in doc and source_owner in changed and doc[key] != changed[source_owner]:
                    doc[key] = changed[source_owner]; touched = True
            for row in doc.get('shared_resource_pins', []):
                ref = row['catalog']; source_owner = ref['owner']
                if source_owner in changed and ref['sha256'] != changed[source_owner]:
                    _, _, source_path, digest, _ = catalog(source_owner)
                    ref.update(sha256=digest, bytes=source_path.stat().st_size)
                    touched = True
            if touched:
                pending[owner] = install_catalog(owner, doc, receipts)
        changed = pending
    return dict(stages=stages, catalogs=receipts, original_instructions_changed=False,
                render_states_changed=False, GL=False, MC=False, visual_accepted=False)


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__); p.add_argument('--receipt', required=True, type=Path)
    args = p.parse_args(); result = repair()
    args.receipt.parent.mkdir(parents=True, exist_ok=True); args.receipt.write_bytes(enc(result))
    print(json.dumps(result))
