"""Reconcile original build-86657 section captures and duplicate .text naming.

Reads current preserved files, original PE metadata, and the exact historical
capture calls. Does not read any running process or modify original resources.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
import struct
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[2]
DEST = _project_path(ROOT/'art/abilities/d2_pulse_86657/analysis/snapshot_coverage')
HISTORY = _project_path(Path('C:/Users/Administrator/.codex/sessions/2026/09/15/rollout-2026-09-15T17-37-42-01a0a46d-eaa8-7010-bffa-958e965b20ad.jsonl'))
CALLS = ('call_Um1Y7AMCN0je5zuxK9IHLbtW','call_MoblMfWh0Bh7k38ng7P9h0A4')


def sha(data): return hashlib.sha256(data).hexdigest()


def main():
    DEST.mkdir(parents=True,exist_ok=True)
    historical = []
    for line in HISTORY.open(encoding='utf-8'):
        if not any(call in line for call in CALLS): continue
        row=json.loads(line);payload=row.get('payload',{})
        if payload.get('call_id') not in CALLS: continue
        if payload.get('type') not in ('custom_tool_call','custom_tool_call_output'): continue
        historical.append(dict(timestamp=row['timestamp'],payload=payload))
    assert len(historical)==4
    call_text=next(r['payload']['input'] for r in historical if r['payload']['call_id']==CALLS[0] and r['payload']['type']=='custom_tool_call')
    assert "name[1:]+'.bin'" in call_text and 'for section in exe.sections' in call_text
    reread_text=next(r['payload']['input'] for r in historical if r['payload']['call_id']==CALLS[1] and r['payload']['type']=='custom_tool_call')
    assert "base']+0x1000" in reread_text and 'text-1000.bin' in reread_text
    dump_output=next(r['payload']['output'] for r in historical if r['payload']['call_id']==CALLS[0] and r['payload']['type']=='custom_tool_call_output')
    nested=json.loads(next(block['text'] for block in dump_output if block['text'].startswith('{')))
    section_lines=[line for line in nested['output'].splitlines() if line.startswith(('.text ','.rdata ','.data '))]
    assert section_lines==['.text 0x1000 28898816 same as disk False',
        '.rdata 0x1b91000 3667968 same as disk False',
        '.data 0x1f11000 23849392 same as disk False',
        '.text 0x3cc9000 81353216 same as disk False']
    exe_path=_project_path(Path('E:/OLDD2/111/destiny2.exe'));exe=exe_path.read_bytes()
    pe=struct.unpack_from('<I',exe,0x3C)[0]
    start=pe+24+struct.unpack_from('<H',exe,pe+20)[0]
    rows=[]
    for index in range(struct.unpack_from('<H',exe,pe+6)[0]):
        offset=start+index*40
        name=exe[offset:offset+8].rstrip(b'\0').decode('ascii')
        size,rva,raw_size,raw_offset=struct.unpack_from('<4I',exe,offset+8)
        rows.append(dict(index=index,name=name,rva=f'{rva:08X}',virtual_size=size,
            raw_size=raw_size,raw_offset=raw_offset,header_hex=exe[offset:offset+40].hex()))
    text_sections=[r for r in rows if r['name']=='.text']
    assert [(r['rva'],r['virtual_size']) for r in text_sections]==[('00001000',28898816),('03CC9000',81353216)]
    process_path=_project_path(ROOT/'build/native-d2-probe-process.json')
    process_raw=process_path.read_bytes();process=json.loads(process_raw.decode('utf-8-sig'))
    assert process['base']==0x7FF651B20000 and process['pid']==9852
    captures=[]
    for name,rva in [('text-1000.bin',0x1000),('rdata.bin',0x1B91000),('data.bin',0x1F11000),('text.bin',0x3CC9000)]:
        p=_project_path(ROOT/'build/native-d2-probe'/name);raw=p.read_bytes()
        row=next(r for r in rows if int(r['rva'],16)==rva)
        assert len(raw)==row['virtual_size']
        captures.append(dict(file=str(p.relative_to(ROOT)),rva=f'{rva:08X}',bytes=len(raw),sha256=sha(raw)))
    # Save only the relevant code/metadata witness, not unrelated historical logs.
    witness=dict(history_file=str(HISTORY),capture_call_id=CALLS[0],reread_call_id=CALLS[1],
        capture_timestamp=historical[0]['timestamp'],
        record_digests=[dict(timestamp=r['timestamp'],type=r['payload']['type'],call_id=r['payload']['call_id'],
            payload_sha256=sha(json.dumps(r['payload'],ensure_ascii=True,sort_keys=True).encode())) for r in historical],
        filename_rule="out/(name[1:]+'.bin')",duplicate_text_name_overwrites_first=True,
        output_section_lines=section_lines,first_text_explicit_reread=True)
    result=dict(build='86657.20.08.23.1800.d2_rc',analysis_script_sha256=sha(_project_path(Path(__file__)).read_bytes()),
        exe=dict(path=str(exe_path),bytes=len(exe),sha256=sha(exe)),pe_sections=rows,
        historical_capture_witness=witness,process_metadata=dict(file=str(process_path.relative_to(ROOT)),sha256=sha(process_raw),
            captured_image_base=f"{process['base']:016X}",historical_process_id=process['pid']),
        verified_captures=captures,second_text_mapping_verified=True,
        initial_three_sections_cover_second_text=False,
        live_process_read_performed=False,game_started=False,runtime_export_performed=False,
        protected_control_flow_semantics_verified_by_this_audit=False,ready_to_port=False)
    (DEST/'audit.json').write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(dict(verified_captures=len(captures),second_text_rva='03CC9000',second_text_bytes=81353216,
        duplicate_text_name_overwrite_confirmed=True,live_read=False)))


if __name__=='__main__': main()
