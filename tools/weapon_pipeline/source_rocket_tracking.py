"""Selected source multitarget intrinsic with an explicitly labelled MC guidance adapter.

The package preserves raw marker evidence. A marker hash is not a decoded native
lock-time/range/turn-rate consumer, so none of those numbers are called original.
"""
from copy import deepcopy
from pathlib import Path
import hashlib
import json
import re
import struct

INTRINSIC=2200569208
ADAPTIVE_ORDNANCE=1281243303
MARKED_TARGET=0xC966A857
MC_ADAPTER=dict(schema=1,parameter_source='minecraft_adapter',range_blocks=96,
    cone_degrees=12,lock_ticks=6,retain_ticks=80,turn_degrees_per_tick=10,
    maximum_targets=6,requires_ads=True,native_guidance_parameters_verified=False)

def published_perk_values():
    """Versioned user-authorized supplement; never present it as decoded native bytes."""
    return json.loads((Path(__file__).parent/'profiles/rocket_perk_values.json').read_text(encoding='utf-8'))

def targeting_encoding():
    """Decoded current native getter constants; acquisition timing stays an MC adapter."""
    proof=json.loads((Path(__file__).parent/'profiles/rocket_targeting_state.json').read_text(encoding='utf-8'))
    if proof['status']!='decoded_current_getter' or proof['values']!={'inactive':0,'acquiring':.5,'acquired':1}:
        raise ValueError('Missing decoded current original targeting state scalar')
    return dict(**proof['values'],source_getter_rva=proof['source_getter_rva'],native_image_sha256=proof['native_image_sha256'])


def selected(item):
    return [p for s in item.get('sockets',[]) for p in s.get('plugs',[])
            if isinstance(p,dict) and p.get('hash')==s.get('initial')]


def marker_evidence(root):
    result=[];source=Path(root)/'source';needle=struct.pack('<I',MARKED_TARGET)
    for row in json.loads((source/'components.json').read_text(encoding='utf-8')):
        path=source/'raw'/f"{row['hash']}.bin"
        if not path.exists():continue
        data=path.read_bytes();positions=[p for p in range(0,len(data)-3,4) if data[p:p+4]==needle]
        if not positions:continue
        digest=hashlib.sha256(data).hexdigest()
        meta=json.loads(path.with_suffix('.json').read_text(encoding='utf-8'))
        if meta['sha256'].lower()!=digest:raise ValueError('Tracking source component SHA mismatch')
        body=24+struct.unpack_from('<q',data,24)[0] if len(data)>=32 else -1
        result.append(dict(component=row['hash'],sha256=digest,offsets=positions,
            body_schema=f'{struct.unpack_from("<I",data,body-4)[0]:08X}' if 4<=body<=len(data) else None,
            evidence='owned aligned marked_target name-hash occurrence; native consuming algorithm unresolved'))
    return result


def target_hud_binding(root,evidence):
    """Current typed tracker style, never a weapon-name or input-hash guess.

    Built-in shared HUD asset is exported independently from current UI bytes.
    Unknown styles remain explicit unbound rather than borrowing this layout.
    """
    if root is None:return None
    for row in evidence:
        if row['body_schema']!='80802B5F':continue
        data=(Path(root)/'source/raw'/f"{row['component']}.bin").read_bytes()
        body=24+struct.unpack_from('<q',data,24)[0]
        if body+0x558>=len(data):raise ValueError('Truncated target tracker style')
        if data[body+0x558]==32:return 'destiny2mod:native_hud/77e00439.json'
    return None


def compile_profile(item,volley,root=None):
    plugs=selected(item);intrinsic=next((p for p in plugs if p['hash']==INTRINSIC and p.get('category')=='intrinsics'),None)
    if intrinsic is None:return None
    if item.get('type')!=10 or not volley or volley.get('projectile_count',0)<2:
        raise ValueError('Multitarget rocket intrinsic requires an owned decoded physical volley')
    result=deepcopy(MC_ADAPTER);result['maximum_targets']=min(result['maximum_targets'],volley['projectile_count'])
    result['source']=dict(inventory_hash=item['hash'],intrinsic_hash=INTRINSIC,description=intrinsic.get('description',''),
        count_source='source barrel decoded projectile count constrains the MC target cap',
        marker_components=marker_evidence(root) if root else [])
    trait=next((p for p in plugs if p['hash']==ADAPTIVE_ORDNANCE),None)
    if trait:
        # Only a numeric count explicitly present in the selected original text.
        count=re.search(r'(?:击败|defeat\w*)[^\d]*([1-9]\d*)',trait.get('description',''),re.I)
        if count:
            result['adaptive_kill_threshold']=int(count[1])
            supplement=published_perk_values();entry=supplement['entries'][str(ADAPTIVE_ORDNANCE)]
            if entry['values']['adaptive_kill_threshold']!=int(count[1]):
                raise ValueError('Selected API threshold conflicts with versioned Adaptive Ordnance supplement')
            result['adaptive_damage_multiplier']=entry['values']['adaptive_damage_multiplier']
            result['source']['adaptive_ordnance']=dict(hash=ADAPTIVE_ORDNANCE,description=trait.get('description',''),
                threshold_source='selected source API description',refund='return at most the one round spent on this volley',
                damage_multiplier=result['adaptive_damage_multiplier'],damage_bonus_implemented=True,
                numerical_source=dict(**supplement['source'],entry_last_upload=entry['lastUpload'],entry_text=entry['text']),
                numerical_source_kind='versioned published supplement; not original binary decoding')
    result['targeting_encoding']=targeting_encoding()
    hud=target_hud_binding(root,result['source']['marker_components'])
    if hud is not None:result['target_hud']=hud
    result['material_adapter']=dict(targeting_state='original getter states: inactive 0, positive acquisition .5, acquired 1; dwell/LOS remain MC adapter',
        native_scalar_enum_verified=True,marked_target_count_7B8F8685='current 004D1500 persistent target-list count +5C0 -> +AD4; 004D2E40 signed scalar getter; actual live MC locked targets, distinct from launched missile count',
        firing='current 80CEA563 selector9 -> 006EB710; 006EE6C0 eventFlags or nonempty phase1, with owned min/max-shot/recovery providers; authoritative per-bolt dispatch advances the original phase')
    result['remaining']=['native lock acquisition and target selection algorithm','native range/cone/retain/turn-rate parameters',
        'native enemy-attached or projected lock effect resource ownership and HUD/audio lifecycle']
    return result


def apply(root,item,data):
    result=compile_profile(item,data.get('source_rocket_volley'),root)
    if result is not None:data['source_rocket_tracking']=result
    return result
