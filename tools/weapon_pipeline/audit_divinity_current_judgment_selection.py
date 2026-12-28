"""Bounded exact original sandbox identities in the restored current image.

This is an operand audit, not proof of absence in protected code or resources.
It intentionally does not reopen material candidates or actor initialization.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
from pathlib import Path
import struct

from capstone import x86 as cx
from divinity_current_native_index import CurrentNativeIndex, BASE

ROOT=_project_path(Path('build/divinity-world-cage-20261008'))
OUT=_project_path(ROOT/'current-effect-consumer')


def main():
    native=CurrentNativeIndex()
    keys=[line.strip() for line in (_project_path(ROOT/'judgment-sandbox-keys.txt')).read_text().splitlines() if line.strip()]
    assert keys==['B6E41F52','58223C8A','58223C89','58223C88','CF36B756']
    cached={}
    rows=[]
    for key in keys:
        value=int(key,16);needle=struct.pack('<I',value);at=0;hits=[]
        while True:
            at=native.image.find(needle,at)
            if at<0:break
            rva=at;at+=1
            region=('restored_first_text' if 0x1000<=rva<0x215C000 else
                    'restored_rdata' if 0x215C000<=rva<0x276A000 else
                    'compiler_container' if 0x444D000<=rva<0x4A19D10 else
                    'other_or_still_protected')
            entry=native.entry(rva) if region=='restored_first_text' else None
            decoded=[]
            if entry:
                if entry[0] not in cached:
                    cached[entry[0]]=list(native.md.disasm(native.image[entry[0]:entry[1]],BASE+entry[0]))
                for ins in cached[entry[0]]:
                    if ins.address<=BASE+rva and BASE+rva+4<=ins.address+ins.size:
                        exact_imm=any(op.type==cx.X86_OP_IMM and (op.imm&0xFFFFFFFF)==value for op in ins.operands)
                        decoded.append(dict(rva=hex(ins.address-BASE),instruction=ins.mnemonic+' '+ins.op_str,
                            exact_immediate=exact_imm,owner_rva=hex(native.owners[entry[0]])))
            hits.append(dict(rva=hex(rva),region=region,decoded_operand_evidence=decoded))
        rows.append(dict(original_sandbox_key=key,hits=hits))
    exact=[dict(key=row['original_sandbox_key'],**ins) for row in rows for hit in row['hits']
           for ins in hit['decoded_operand_evidence'] if ins['exact_immediate']]
    receipt=dict(status='bounded_current_sandbox_identity_operand_audit_complete',
        frozen_image=dict(path=str(native.path),sha256=native.sha256),
        source_key_file=str(_project_path(ROOT/'judgment-sandbox-keys.txt')),
        source_key_file_sha256=hashlib.sha256((_project_path(ROOT/'judgment-sandbox-keys.txt')).read_bytes()).hexdigest(),
        prior_exact_resource_reference_search=dict(path=str(_project_path(ROOT/'judgment-dispatch-references/reference_search.json')),
            checked_tags=259056,matches=0,not_rerun=True),
        keys=rows,exact_restored_native_operands=exact,
        precise_scope='Five existing original sandbox identities only; no new shape/material or actor-cache search',
        absence_limit='Remaining second protected text is not restored; indirect/native-enumerated identities need not appear as literal u32 operands.',
        Judgment_selection_or_FX_handle_recovered=False,renderer_modified=False,
        native_game_code_executed=False)
    path=OUT/'current-judgment-selection-receipt.json'
    path.write_text(json.dumps(receipt,indent=2,ensure_ascii=False)+'\n',encoding='utf8')
    print(json.dumps(dict(receipt=str(path),sha256=hashlib.sha256(path.read_bytes()).hexdigest(),
        key_hit_counts={row['original_sandbox_key']:len(row['hits']) for row in rows},exact_operands=exact)))


if __name__=='__main__':
    main()
