"""SK2999 view/HUD transition math, separate from gameplay state naming.

DECD90 advances the source transition. DE4D10/DE52D0 evaluate its two
opacity curves through 3B9FE0, then D9B570 selects a graphics slot.
No MC sprint/ADS assignment or latest resource offsets are inferred here.
"""
import math
import struct
from hud_graphics import typed,decode,vector_evaluate,f32
from hud_settings import transition_slot_sk2999

OLD_TO_LATEST={0x34:0x42,0x3c:0x4a,0x3e:0x4c,0x12:0x15,0x13:0x16,
               0x22:0x29,0x23:0x2a,0x35:0x43,0x37:0x45,0x38:0x46}
# D9B657 loads RVA 01BA64E4 (17 b7 d1 38) before hiding the display slot.
VISIBILITY_THRESHOLD_SK2999=struct.unpack('<f',bytes.fromhex('17b7d138'))[0]


def decode_scalar_curve(data,offset,profile,input_name='transition_phase',*,input_names=None):
    """Decode a caller-owned inline scalar expression, with one explicit input.

    Resource ownership must be established by the caller. This function does
    not search arbitrary bytes or apply one version's offsets to another.
    """
    if profile not in ('latest','sk2999'):raise ValueError('Unknown scalar curve profile')
    if offset<0 or offset+48>len(data):raise ValueError('Truncated scalar curve')
    fast=struct.unpack_from('<I',data,offset+44)[0]
    if fast:raise ValueError(f'Unimplemented native scalar fast path {fast}')
    code=bytes(data[p] for p in typed(data,offset,1,0x80800009))
    constants=[list(struct.unpack_from('<4f',data,p)) for p in typed(data,offset+16,16,0x80800090)]
    if any(not math.isfinite(v) for row in constants for v in row):raise ValueError('Non-finite curve constant')
    normalized=bytearray();pos=0
    while pos<len(code):
        op=code[pos];pos+=1
        normalized.append(OLD_TO_LATEST.get(op,op) if profile=='sk2999' else op)
        if op in ((0x34,0x3c,0x3e,0x22,0x35,0x37,0x38) if profile=='sk2999' else (0x42,0x4a,0x4c,0x29,0x43,0x45,0x46)):
            if pos==len(code):raise ValueError('Truncated scalar curve operand')
            normalized.append(code[pos]);pos+=1
        elif (OLD_TO_LATEST.get(op,op) if profile=='sk2999' else op) not in (1,2,3,4,5,7,8,9,10,0x0f,0x15,0x16,0x2a) and not(profile=='latest' and op==0x1a):
            raise ValueError(f'Unsupported scalar opcode {op:02X}')
    parsed=decode(normalized,constants,[input_name] if input_names is None else input_names)
    return dict(profile=profile,offset=offset,bytecode=list(code),normalized_bytecode=list(normalized),
                constants=constants,**parsed)


def advance_sk2999(phase,delta_seconds,duration_seconds,target_active):
    phase,delta,duration=map(f32,(phase,delta_seconds,duration_seconds))
    if any(not math.isfinite(x) for x in (phase,delta,duration)):raise ValueError('Non-finite transition input')
    if not 0<=phase<=1 or delta<0:raise ValueError('Invalid transition phase or delta')
    if duration<=0:return dict(phase=1.0 if target_active else 0.0,active=False)
    step=f32(delta/duration)
    value=min(f32(phase+step),1.0) if target_active else max(f32(phase-step),0.0)
    return dict(phase=value,active=value<1 if target_active else value>0)


def scalar_value(curve,phase):
    values=vector_evaluate(curve['expression'],{'transition_phase':phase})
    # Native 3B9FE0 zeros all lanes if ANY lane is NaN or infinity.
    return values[0] if all(math.isfinite(x) for x in values) else 0.0


def opacity_pair_sk2999(phase,curves):
    phase=f32(phase)
    if not math.isfinite(phase) or not 0<=phase<=1:raise ValueError('Invalid transition phase')
    # An absent native resource is distinct from present but undecoded curves.
    if curves is None:return (1.0,0.0)
    if len(curves)!=2:raise ValueError('Exactly two source opacity curves required')
    if phase==0:return (1.0,0.0)
    if phase==1:return (0.0,1.0)
    return tuple(min(1.0,max(0.0,scalar_value(curve,phase))) for curve in curves)


def sample_sk2999(phase,curves):
    weights=opacity_pair_sk2999(phase,curves)
    result=transition_slot_sk2999(*weights)
    if result['opacity']<VISIBILITY_THRESHOLD_SK2999:result['display_slot']=None
    return dict(weights=list(weights),**result)
