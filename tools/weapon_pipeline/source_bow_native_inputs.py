"""Latest owned bow scalar interfaces and current 245048 native getter contract.

The channel keys identify consumers; admission additionally requires the exact
serialized interface, reciprocal native owner and accessor selector. MC owns
input/shot decisions. The recovered native getter math is presentation only.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import math
import struct
from pathlib import Path
from source_motion import read, sha
from source_named_fields import decode_interface_accessor
from source_barrel_recoil import owned_pair, property_default

CHANNELS = {'7AA347DD':5, '8C2B3422':7, 'F7B1BF03':8, 'E0DE5647':9}
CURRENT_SHA = '351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031'


def declarations(root):
    """Locate shaped properties, never a bare hash occurrence or a weapon ID."""
    raw=_project_path(Path(root)/'source/raw');result=[]
    if not (raw.parent/'components.json').exists():return result
    for component in read(raw.parent/'components.json'):
        tag=component['hash'];path=raw/f'{tag}.bin'
        if not path.exists():continue
        data=path.read_bytes()
        if sha(data).lower()!=read(path.with_suffix('.json'))['sha256'].lower():
            raise ValueError('Bow component digest mismatch '+tag)
        for key,selector in CHANNELS.items():
            needle=struct.pack('<II',int(key,16),1);start=0
            while True:
                at=data.find(needle,start)
                if at<0:break
                start=at+1;prop=at-32
                if prop<0:continue
                relative,accessor,reserved=struct.unpack_from('<qII',data,prop)
                if not relative or reserved or any(data[prop+16:at]):continue
                try:
                    owner=owned_pair(data,prop+relative,tag,0x80802ce8,0x80802ce9)
                    parent_ref=owner['configuration_offset']+16
                    parent=owned_pair(data,parent_ref+struct.unpack_from('<q',data,parent_ref)[0],tag,0x80802a9d,0x80802a9c)
                except ValueError:continue
                result.append(dict(channel=key,selector=selector,component=tag,component_sha256=sha(data),
                    property_offset=at,interface_offset=prop,accessor=f'{accessor:08X}',owner=owner,parent=parent))
    return result


def discover(root):
    rows=declarations(root)
    if not rows:return None
    if len(rows)!=4 or {r['channel'] for r in rows}!=CHANNELS.keys():
        raise ValueError('Bow getter quartet is incomplete or ambiguous')
    owners={(r['component'],r['owner']['offset']) for r in rows}
    if len(owners)!=1:raise ValueError('Bow getter quartet has multiple native owners')
    raw=_project_path(Path(root)/'source/raw')
    for row in rows:
        path=raw/(row['accessor']+'.bin');data=path.read_bytes()
        if sha(data).lower()!=read(path.with_suffix('.json'))['sha256'].lower():raise ValueError('Bow accessor digest mismatch')
        accessor=decode_interface_accessor(data)
        if (accessor['definition_interface'],accessor['instance_interface'])!=('808098D2','808098D3'):
            raise ValueError('Bow accessor is not a float4 getter interface')
        if [(r['owner_schema'],r['selector']) for r in accessor['entries']]!=[('80802CE8',row['selector'])]:
            raise ValueError('Bow accessor selector/native owner mismatch')
        row.update(accessor_sha256=sha(data),descriptor=accessor)
    tag,at=next(iter(owners));data=(raw/(tag+'.bin')).read_bytes()
    durations=[property_default(data,at+0x10+i*0x20) for i in range(3)]
    cancel_enabled=data[at+0x94]
    penalty,decay,recovery=struct.unpack_from('<f4xff',data,at+0x98)
    if cancel_enabled not in (0,1) or any(not math.isfinite(v) or v<0 for v in [*map(lambda r:r['value'],durations),penalty,decay,recovery]):
        raise ValueError('Invalid owned bow duration/cancel configuration')
    return dict(schema=1,native_schema='80802CE8',native_build='245048.26.10.05.2202.v500_live.main',
        current_image_sha256=CURRENT_SHA,source_getter_math_recovered=True,
        getter_rvas={'5':'00BD13C0','7':'00BD0DF0','8':'00BD0290','9':'00BD0FB0'},
        lifecycle_rvas=['00BD03B0','00BD17C0','00BD13F0'],interfaces=rows,
        charge_default_seconds=durations[0]['value'],hold_seconds=durations[1]['value'],overdraw_seconds=durations[2]['value'],
        duration_properties=durations,cancel_enabled=bool(cancel_enabled),cancel_charge_penalty=penalty,
        cancel_decay_rate=decay,cancel_recovery_seconds=recovery,
        adapter='MC accepted charge elapsed/current stat-and-perk duration; native second/third durations and cancellation coefficients retained; MC cancellation maps to native state8, discharge clears state0',
        full_native_engine_executed=False)
