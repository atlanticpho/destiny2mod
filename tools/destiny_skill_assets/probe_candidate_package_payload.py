"""Trace one current package entry to physical patch blocks and re-extract it.

Current Tiger/Oodle are SHA pinned; only the existing direct Package reader and
one actual bounded block transform run in isolated PowerShell subprocesses.
No old animation decoder, game, Strategy/workbench or runtime asset is used.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from datetime import datetime, timezone
import hashlib
import json
import os
from pathlib import Path
import shutil
import sqlite3
import struct
import subprocess
import sys

sys.dont_write_bytecode = True
PROJECT = _project_path(Path(__file__)).resolve().parents[2]
TAG = '80A8AD97'
RAW_SHA = '13fdfe9039a4c0c8b80ebb3b00acecd4da7c37ec3514b1167d404722605b7a5c'
TIGER_SHA = 'a3eed5a0497b41721aa8a8df85648ae56781970e8c90003f755b3b0b6b07d77c'
OODLE_SHA = 'a1b41b81cb4be8198bfd54fb52fa0de1daa2740335d48adb5912f7a65489f10d'
READER = _project_path(PROJECT / 'tools/destiny_skill_assets/latest/read_tags.ps1')
READER_SHA = '4d0bf77cf2cc4047293abe7c74776ea566ca2f32d58cd1ea9e1d7d0ef60a8381'
BLOCK_TOOL = _project_path(Path(__file__)).with_name('extract_candidate_package_block.ps1')
ILSPY = _project_path(PROJECT / 'build/weapon-tools/ilspy/tools/net8.0/any/ilspycmd.dll')
TYPES = ('Tiger.DESTINY2_BEYONDLIGHT_3402.Package', 'Tiger.DESTINY2_BEYONDLIGHT_3402.PackageHeader',
         'Tiger.Package', 'Tiger.D2FileEntry', 'Tiger.D2BlockEntry')


def need(ok, message):
    if not ok:
        raise ValueError(message)


def sha(data):
    return hashlib.sha256(data).hexdigest()


def record(path):
    path = path.resolve()
    before = path.stat()
    digest = hashlib.sha256()
    with path.open('rb') as stream:
        while part := stream.read(4 * 1024 * 1024):
            digest.update(part)
    after = path.stat()
    need((before.st_size, before.st_mtime_ns) == (after.st_size, after.st_mtime_ns), f'Input changed while hashing: {path}')
    return dict(path=str(path), bytes=after.st_size, sha256=digest.hexdigest(), full_file_sha256=True,
                mtime_ns=after.st_mtime_ns)


def read(path):
    return json.loads(path.read_text(encoding='utf-8-sig'))


def write(path, value):
    with path.open('x', encoding='utf-8', newline='\n') as stream:
        json.dump(value, stream, indent=2, allow_nan=False)
        stream.write('\n')


def invoke(command, cwd, out, label):
    started = datetime.now(timezone.utc).isoformat()
    result = subprocess.run(command, cwd=cwd, capture_output=True, timeout=120)
    stdout, stderr = out / (label + '.stdout.log'), out / (label + '.stderr.log')
    stdout.write_bytes(result.stdout)
    stderr.write_bytes(result.stderr)
    receipt = dict(command=command, cwd=str(cwd), started_utc=started,
        completed_utc=datetime.now(timezone.utc).isoformat(), exit_code=result.returncode,
        stdout=record(stdout), stderr=record(stderr), actual_subprocess_bytes=True)
    write(out / (label + '.process.json'), receipt)
    need(result.returncode == 0, f'Controlled current tool failed: {label}; inspect preserved subprocess logs')
    return receipt


def run(source, out, charm, pwsh, dotnet):
    lock_path = source / 'source_lock_extended.json'
    lock = read(lock_path)
    raw = source / 'raw' / (TAG + '.bin')
    need(record(raw)['sha256'] == RAW_SHA, 'Admitted current raw candidate SHA changed')
    need(record(READER)['sha256'] == READER_SHA, 'Existing controlled current package reader changed')
    tiger, oodle = charm / 'Tiger.dll', charm / 'ThirdParty/oo2core_9_win64.dll'
    need(record(tiger)['sha256'] == lock['tiger_sha256'] == TIGER_SHA, 'Current Tiger/source-lock fingerprint changed')
    need(record(oodle)['sha256'] == OODLE_SHA, 'Current Oodle9 fingerprint changed')
    exe = _project_path(Path(lock['game_path'])) / 'destiny2.exe'
    need(record(exe)['sha256'] == lock['exe_sha256'], 'Actual current game executable changed')
    with sqlite3.connect((source / 'package_index.sqlite3').as_uri() + '?mode=ro', uri=True) as db:
        rows = db.execute('SELECT class,type,subtype,size,package,entry_index,package_id,patch FROM entries WHERE hash=?',
                          (int(TAG, 16),)).fetchall()
    need(len(rows) == 1 and rows[0][:4] == (0x80808BE0, 8, 0, 12016), 'Current unique candidate entry changed')
    cls, typ, subtype, size, path, index, package_id, patch = rows[0]
    metadata_path = _project_path(Path(path)).resolve()
    family = [p for p in lock['package_files'] if p['package_id'] == package_id and
              _project_path(Path(p['path'])).name.rsplit('_', 1)[0] == metadata_path.name.rsplit('_', 1)[0]]
    need(sorted(p['patch'] for p in family) == [0, 1, 2] and patch == 2, 'Current package family differs')
    family_records = []
    for declared in sorted(family, key=lambda p: p['patch']):
        item = record(_project_path(Path(declared['path'])))
        with _project_path(Path(item['path'])).open('rb') as stream:
            header = stream.read(0x130)
        need(sha(header) == declared['header_sha256'] and item['bytes'] == declared['bytes'], 'Package differs from original source lock')
        item.update(patch=declared['patch'], header_sha256=sha(header))
        family_records.append(item)
    package_map = {r['patch']: r for r in family_records}
    with metadata_path.open('rb') as stream:
        header = stream.read(0x130)
        count, table = struct.unpack_from('<I', header, 0x60)[0], struct.unpack_from('<I', header, 0x44)[0]
        nblocks, block_table = struct.unpack_from('<II', header, 0x68)
        need(0 <= index < count and 0x130 <= table <= table + count * 16 <= metadata_path.stat().st_size and
             0x130 <= block_table <= block_table + nblocks * 48 <= metadata_path.stat().st_size,
             'Actual current file/block tables exceed metadata-package bounds')
        entry_at = table + index * 16
        stream.seek(entry_at)
        entry_raw = stream.read(16)
        reference, kind, c, d = struct.unpack('<4I', entry_raw)
        start, offset = c & 0x3FFF, ((c >> 14) & 0x3FFF) << 4
        entry_size = ((d & 0x3FFFFFF) << 4) | ((c >> 28) & 15)
        blocks_required = 1 + (offset + entry_size - 1) // 262144
        need((reference, (kind >> 9) & 127, (kind >> 6) & 7, entry_size) == (cls, typ, subtype, size) and
             (start, offset, blocks_required) == (179, 210768, 1) and start + blocks_required <= nblocks,
             'Actual current entry placement differs')
        blocks = []
        for block_index in range(start, start + blocks_required):
            block_at = block_table + block_index * 48
            stream.seek(block_at)
            block_raw = stream.read(48)
            physical_offset, physical_bytes, physical_patch, flags = struct.unpack_from('<IIHH', block_raw)
            need(physical_patch in package_map and flags == 3, 'Actual payload patch/codec flags differ from admitted current block')
            physical_package = package_map[physical_patch]
            need(0 <= physical_offset < physical_offset + physical_bytes <= physical_package['bytes'], 'Physical block exceeds actual patch-package bounds')
            with _project_path(Path(physical_package['path'])).open('rb') as physical:
                physical.seek(physical_offset)
                cipher = physical.read(physical_bytes)
            need(len(cipher) == physical_bytes and hashlib.sha1(cipher).hexdigest() == block_raw[12:32].hex(),
                 'Physical encrypted/compressed payload SHA1 does not match the original block table')
            saved = out / f'block{block_index}-physical-patch{physical_patch}-cipher.bin'
            saved.write_bytes(cipher)
            blocks.append(dict(block_index=block_index, metadata_block_offset=block_at,
                metadata_raw48_hex=block_raw.hex(), metadata_raw48_sha256=sha(block_raw),
                physical_offset=physical_offset, physical_bytes=physical_bytes, physical_patch=physical_patch, flags=flags,
                compressed=True, aes_gcm_encrypted=True, redacted=False, stored_payload_sha1=block_raw[12:32].hex(),
                stored_payload_sha1_matches_original_block_table=True, gcm_tag_hex=block_raw[32:48].hex(),
                physical_package=physical_package, saved_cipher=record(saved)))
    # Decompile the CURRENT pinned assembly into this NEW directory; historical
    # source trees are only investigation leads and are not evidence inputs.
    decompiled = []
    processes = []
    for name in TYPES:
        label = 'ilspy-' + name.replace('.', '_')
        process = invoke([str(dotnet), str(ILSPY), '-t', name, str(tiger)], PROJECT, out, label)
        text = _project_path(Path(process['stdout']['path'])).read_text(encoding='utf-8-sig')
        decompiled.append(dict(type=name, source=process['stdout']))
        processes.append(process)
        if name == 'Tiger.Package':
            need(all(fragment in text for fragment in ('GetFileBytes(ushort fileIndex)', 'GetPackageHandle(blockEntry.PatchId)',
                'DecryptAndDecompressBlockBufferIfRequired(array2, blockEntry)', 'fileEntry.StartingBlockOffset',
                'GetSpecificPackagePatchPath(ushort patchId)', 'blockEntry.BitFlag & 1', 'blockEntry.BitFlag & 2',
                'aesGcm.Decrypt(nonce, buffer, array2, array)')), 'Current Tiger direct package/block transform capability differs')
        elif name == 'Tiger.DESTINY2_BEYONDLIGHT_3402.Package':
            need('ThirdParty/oo2core_9_win64.dll' in text and '262144' in text and 'GenerateNonce()' in text,
                 'Current package implementation does not match admitted Oodle9/nonce/block-size capability')
    plan = dict(source_hash=TAG, expected_raw_sha256=RAW_SHA, tiger=record(tiger), oodle=record(oodle),
        metadata_package=package_map[patch], entry=dict(index=index, original_entry_offset=entry_at,
            original_entry_raw16_hex=entry_raw.hex(), original_entry_sha256=sha(entry_raw), class_id=f'{cls:08X}',
            type=typ, subtype=subtype, bytes=size, starting_block_index=start, starting_block_offset=offset,
            blocks_required=blocks_required), blocks=blocks)
    plan_path = out / 'physical_payload_plan.json'
    write(plan_path, plan)
    tags = out / 'candidate_tags.txt'
    tags.write_text(TAG + '\n', encoding='ascii')
    extract = out / 'reextracted'
    processes.append(invoke([str(pwsh), '-NoProfile', '-File', str(READER), '-TagList', str(tags),
        '-SourceLock', str(lock_path), '-OutDir', str(extract), '-CharmDir', str(charm)], charm, out, 'existing-current-reader'))
    reextracted = record(extract / (TAG + '.bin'))
    need(reextracted['bytes'] == size and reextracted['sha256'] == RAW_SHA, 'Existing current reader raw re-extraction differs')
    extraction_receipts = list(extract.glob('extraction_*.json'))
    need(len(extraction_receipts) == 1, 'Existing reader did not produce one unambiguous extraction receipt')
    extracted_rows = read(extraction_receipts[0])
    need(len(extracted_rows) == 1 and extracted_rows[0]['status'] == 'extracted' and extracted_rows[0]['sha256'] == RAW_SHA,
         'Existing current reader did not confirm the exact candidate extraction')
    transformed = out / 'physical_block_transform'
    processes.append(invoke([str(pwsh), '-NoProfile', '-File', str(BLOCK_TOOL), '-Plan', str(plan_path),
        '-CharmDirectory', str(charm), '-OutDirectory', str(transformed)], charm, out, 'bounded-current-block-transform'))
    block_receipt_path = transformed / 'block_extraction_receipt.json'
    receipt = read(block_receipt_path)
    decoded = record(_project_path(Path(receipt['decompressed_block_path'])))
    block_slice = record(_project_path(Path(receipt['actual_slice_path'])))
    need(decoded['sha256'] == receipt['decompressed_block_sha256'] and decoded['bytes'] == 262144 and
         block_slice['sha256'] == receipt['actual_slice_sha256'] == reextracted['sha256'] == RAW_SHA,
         'Actual current transformed block/slice/public extraction fingerprints differ')
    plain = _project_path(Path(decoded['path'])).read_bytes()
    need(plain[offset:offset + size] == _project_path(Path(raw)).read_bytes() == _project_path(Path(reextracted['path'])).read_bytes() == _project_path(Path(block_slice['path'])).read_bytes(),
         'Actual block slice/public extraction/original raw bytes differ')
    need(receipt['actual_physical_patch'] == 1 and receipt['actual_block_index'] == 179 and
         receipt['native_library_loads'] == [str(oodle.resolve())] and
         all(receipt[k] is False for k in ('game_started', 'old_animation_decoder_executed', 'strategy_initialized', 'workbench_started')),
         'Bounded transformation crossed its admitted execution scope')
    for before in family_records:
        current = record(_project_path(Path(before['path'])))
        need(all(current[k] == before[k] for k in current), 'Source package family changed during the experiment')
    return dict(status='current_physical_payload_reextraction_verified', source_hash=TAG, source_class='80808BE0',
        source_lock=record(lock_path), original_raw=record(raw), executable=record(exe),
        metadata_package=package_map[patch], package_patch_family=family_records, entry=plan['entry'], physical_blocks=blocks,
        current_tool_capabilities=dict(existing_controlled_reader=record(READER), tiger=record(tiger), oodle=record(oodle),
            current_tiger_decompiled_types=decompiled, block_transform_tool=record(BLOCK_TOOL),
            ilspy=record(ILSPY), ilspy_decompiler=record(ILSPY.with_name('ICSharpCode.Decompiler.dll')),
            pwsh=record(pwsh), dotnet=record(dotnet), exact_package_class='Tiger.DESTINY2_BEYONDLIGHT_3402.Package'),
        plan=record(plan_path), processes=processes, public_reader_receipt=record(extraction_receipts[0]),
        reextracted_raw=reextracted, block_transform_receipt=record(block_receipt_path),
        actual_block_transform=receipt, actual_decompressed_block=decoded, actual_block_slice=block_slice,
        physical_payload_block_patch_resolution_verified=True, raw_reextraction_byte_equal=True,
        decompressed_block_slice_byte_equal=True, source_packages_unchanged=True,
        source_entry_uses_metadata_patch=2, source_entry_uses_physical_patches=[1],
        game_started=False, old_animation_decoder_executed=False, original_game_native_vm_executed=False,
        strategy_initialized=False, workbench_started=False, runtime_assets_modified=False,
        skill_binding_verified=False, rig_binding_verified=False, bone_pose_solver_verified=False,
        first_person_verified=False, third_person_verified=False, fps_verified=False, native_accepted_sample=False, ready_to_port=False,
        limitations=['Only 80A8AD97 entry3479 is admitted. Current patch2 is the metadata entry point; its one actual payload block179 lives in patch1.',
            'The current pinned Tiger package reader and exact current block decrypt/decompress method are executed, including pinned Oodle9. No original-game code or old animation decoder is executed.',
            'This establishes package/block/raw byte provenance only; it does not establish active actor selection, skill/view identity, rig solving, complete clip decoding or event/FPS semantics.'])


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source', required=True, type=Path)
    parser.add_argument('--hash', required=True, dest='tag')
    parser.add_argument('--out', required=True, type=Path)
    parser.add_argument('--charm', type=Path, default=_project_path(Path('D:/download/Charm_Latest')))
    args = parser.parse_args()
    need(args.tag.upper().removeprefix('0X') == TAG, 'Only the admitted 80A8AD97 candidate is supported')
    source, out, charm = args.source.resolve(), args.out.resolve(), args.charm.resolve()
    need(source.is_dir() and out.is_relative_to((_project_path(PROJECT / 'build')).resolve()) and out != (_project_path(PROJECT / 'build')).resolve()
         and not out.is_relative_to(source), 'Use an existing source and a NEW independent project/build output directory')
    out.mkdir(parents=True, exist_ok=False)
    try:
        pwsh, dotnet = _project_path(Path(shutil.which('pwsh'))), _project_path(Path(shutil.which('dotnet')))
        report = run(source, out, charm, pwsh.resolve(), dotnet.resolve())
    except Exception as error:
        write(out / 'candidate_package_payload_rejection.json', dict(status='rejected', source_hash=TAG,
            generated_utc=datetime.now(timezone.utc).isoformat(), tool=record(_project_path(Path(__file__))),
            error=type(error).__name__ + ': ' + str(error), runtime_assets_modified=False,
            physical_payload_block_patch_resolution_verified=False, ready_to_port=False))
        raise
    report.update(schema_version=1, generated_utc=datetime.now(timezone.utc).isoformat(), tool=record(_project_path(Path(__file__))))
    target = out / 'candidate_package_payload_probe.json'
    write(target, report)
    print(json.dumps(dict(status=report['status'], metadata_patch=2, physical_patches=[1], block=179,
        raw_bytes=12016, raw_sha256=report['reextracted_raw']['sha256'], report=str(target), report_sha256=record(target)['sha256']), indent=2), flush=True)


if __name__ == '__main__':
    main()
