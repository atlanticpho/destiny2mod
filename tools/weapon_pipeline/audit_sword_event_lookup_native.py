"""Original kind-2 clip-event lookup against the latest owned sword clips.

This verifies sample-index decoding, not the meaning of an integer. In
particular it does not enable a guessed early combo/cancel window.
"""
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
import hashlib
import importlib.util
import json
from pathlib import Path
import struct
import sys
from source_motion import read, write
from source_sword_motion import raw_events


def audit(player, oracle_folder, source_audit, output):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    player, oracle_folder = Path(player), Path(oracle_folder)
    sys.path.insert(0,str(oracle_folder))
    from native_original_oracle import OriginalOracle, IMAGE_SHA256
    oracle=OriginalOracle();rows=[]
    for sword in read(source_audit)['swords']:
        for action in sword['actions']:
            tag=action['clip'];source=player/'raw'/f'{tag}.bin'
            raw=source.read_bytes()
            if hashlib.sha256(raw).hexdigest()!=action['sha256']:
                raise ValueError('Latest original sword clip SHA mismatch')
            events=raw_events(raw);oracle._load_source(raw);lookups=[]
            for code in (1,4,19,28,29,46,47,50,51,127):
                expected=next((e['frame'] for e in events if e['schema']=='80808C1A' and e['integer_code']==code),-1)
                result=oracle._call(0xA600D0,oracle.SOURCE,oracle.OUTPUT,code,0)
                if result!=oracle.OUTPUT:
                    raise ValueError('Original event lookup ABI differs')
                actual=struct.unpack('<q',oracle.uc.mem_read(oracle.OUTPUT,8))[0]
                if actual!=expected:
                    raise ValueError(f'Original sample lookup mismatch {tag}/{code}: {actual}/{expected}')
                lookups.append(dict(code=code,sample_index=actual))
            rows.append(dict(inventory_hash=sword['inventory_hash'],action=action['action'],clip=tag,
                source=str(source),source_sha256=action['sha256'],lookups=lookups))
    result=dict(original_image_sha256=IMAGE_SHA256,original_lookup_rva='00A600D0',
        latest_layout_boundary='The original function reads count +0x160, relative event pointers +0x168, kind byte +2, signed code byte +4 and signed sample u16 +0. No header/frame-count or class-id translation is used.',
        cases=rows,lookup_cases=len(rows)*10,event_meanings_verified=False,early_sword_combo_window_enabled=False,
        consumer_boundary='Old F49F80/F4A480/F4ABE0 use 46/47 as movement interval endpoints. Old F4B390 stores code4 sample/30 at state+0x140; F4C620 reads it in a phase-and-velocity-dependent activity-liveness branch. Neither proves latest sword next-attack acceptance.')
    write(output,result)
    print(json.dumps(dict(actions=len(rows),lookup_cases=len(rows)*10,original_lookup_pass=True,
        early_combo_cancel_window_recovered=False,output=str(output))))
    return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--player',required=True);p.add_argument('--oracle',required=True)
    p.add_argument('--source-audit',required=True);p.add_argument('--output',required=True)
    a=p.parse_args();audit(a.player,a.oracle,a.source_audit,a.output)
