"""Source HUD settings, with explicitly versioned native merge semantics.

SK2999 DE7D30 merges sorted uint16 property/value pairs (maximum 256).
These are HUD properties, not the graphics expression input hashes.
State names and the latest executable's selection logic are not inferred.
"""
import math
import struct
from hud_program_links import typed_array


def decode_wrapper(data, property_schema=0x80805b30):
    if len(data)<32 or struct.unpack_from('<Q',data)[0]!=len(data):
        raise ValueError('Invalid HUD settings wrapper')
    pairs=[struct.unpack_from('<HH',data,at) for at in typed_array(data,8,4,property_schema)]
    validate_pairs(pairs)
    tag,guard=struct.unpack_from('<Ii',data,24)
    return dict(properties=pairs,program=None if tag==0xffffffff else f'{tag:08X}',
                program_guard=guard)


def validate_pairs(pairs):
    if len(pairs)>256:raise ValueError('HUD settings exceed native capacity')
    previous=-1
    for key,value in pairs:
        if not (previous<key<=65535 and 0<=value<=65535):
            raise ValueError('HUD properties must have sorted unique uint16 keys and values')
        previous=key


def merge_sk2999(current, incoming):
    """DE7D30: incoming pairs win; smallest 256 keys survive overflow.

    Program comparison is signed. The native routine does NOT update +408
    when replacing +404; do not turn it into an assumed priority accumulator.
    """
    validate_pairs(current['properties']);validate_pairs(incoming['properties'])
    pairs=dict(current['properties']);pairs.update(incoming['properties'])
    program=current['program'];guard=current['program_guard']
    for value in (guard,incoming['program_guard']):
        if not -(1<<31)<=value<(1<<31):raise ValueError('Program guard is not int32')
    if incoming['program'] is not None and (program is None or guard<incoming['program_guard']):
        program=incoming['program']
    return dict(properties=sorted(pairs.items())[:256],program=program,program_guard=guard)


def transition_slot_sk2999(first_weight,second_weight):
    """D9B5D5..D9B63A, before the separate visibility threshold.

    Labels deliberately remain slot 0/1 until the upstream transition state
    has been identified. Two zero weights mean hidden, not a third program.
    """
    weights=[struct.unpack('<f',struct.pack('<f',v))[0] for v in (first_weight,second_weight)]
    if any(not math.isfinite(v) for v in weights):raise ValueError('Non-finite HUD transition weight')
    first,second=weights
    if first==0 and second==0:return dict(slot=0,display_slot=None,opacity=0.0)
    slot=0 if first>second else 1
    return dict(slot=slot,display_slot=slot,opacity=weights[slot])


def select_content_wrapper_sk2999(defaults,selected_row,slot):
    """C9E320: a selected content row's null does NOT use component defaults.

    A null result proceeds to the caller's separate equipment fallback.
    """
    if slot not in (0,1):raise ValueError('HUD program slot must be 0 or 1')
    pair=defaults if selected_row is None else selected_row
    if len(pair)!=2:raise ValueError('Expected exactly two HUD program slots')
    return pair[slot]
