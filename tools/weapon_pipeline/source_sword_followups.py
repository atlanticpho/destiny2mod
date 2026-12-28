"""Owned latest sword windows, with an explicit MC action-clock adapter.

Current B39280 compares the first/third programs inclusively and publishes the
second as activity transition time. Native hit-event offsets, movement cancel,
airborne selectors and original resource conditions are not emulated here.
"""
import hashlib
import math
import struct
from inspect_clips import array
from source_motion import component_body

POLICY='source_ground_attack_window_mc_v1'

def compile_followups(raw,actions,chains,*,retain_unmapped=False):
    body,schema=component_body(raw)
    if schema!=0x808036B6:raise ValueError('Sword windows need an owned current melee component')
    typed=set();scan=0
    while True:
        scan=raw.find(struct.pack('<I',0x808020E3),scan)
        if scan<0:break
        count=struct.unpack_from('<Q',raw,scan-8)[0];start=scan+8
        if not 0<count<100 or start+count*0x180>len(raw):raise ValueError('Invalid typed sword action array')
        typed.update(start+i*0x180 for i in range(count));scan+=4
    roots=[]
    for field in (0x688,0x698):
        for row in array(raw,body+field,0x80):
            if raw[row+0x28:row+0x38]!=bytes.fromhex('ffffffff010000000000000000000000'):
                raise ValueError('Unknown sword startup phase')
            roots.extend(p+struct.unpack_from('<q',raw,p)[0] for p in array(raw,row+0x68,8))
    nodes={};pending=roots[:]
    while pending:
        node=pending.pop()
        if node in nodes:continue
        if node not in typed:raise ValueError('Sword candidate does not reference an original typed action')
        windows=[]
        indices=array(raw,node+0x150,0xF0)
        if indices and struct.unpack_from('<I',raw,indices[0]-8)[0]!=0x808020DE:
            raise ValueError('Wrong sword window schema')
        for win in indices:
            curves=[]
            for member in (0x10,0x48,0x80):
                at=win+member;code=bytes(raw[p] for p in array(raw,at,1));constants=array(raw,at+16,16)
                if code!=bytes.fromhex('42004c00') or len(constants)!=1:
                    raise ValueError('Sword window requires an unbound dynamic source program')
                values=struct.unpack_from('<4f',raw,constants[0])
                if not all(v==values[0] and math.isfinite(v) for v in values):raise ValueError('Non-scalar sword window')
                curves.append(values[0])
            nexts=[p+struct.unpack_from('<q',raw,p)[0] for p in array(raw,win+0xE0,8)]
            pending+=nexts
            windows.append(dict(offset=win,flags=raw[win],ground=raw[win+1],curves=curves,nexts=nexts))
        selection,action=struct.unpack_from('<II',raw,node);prereq=struct.unpack_from('<I',raw,node+0x10)[0]
        nodes[node]=dict(selection=selection,action=action,prerequisite=prereq,windows=windows)
    selected={}
    for key,action in actions.items():
        source=int(action['source_action'],16)
        choices=[o for o,n in nodes.items() if n['action']==source and
                 (n['prerequisite']==0xCFF06E51 if key=='powered_light_1' else
                  n['selection']==source if not key.startswith('powered_') else True)]
        if len(choices)!=1:raise ValueError('Ambiguous owned source node for '+key)
        selected[key]=choices[0]
    reverse={value:key for key,value in selected.items()}
    output={};proof=[];unmapped=[]
    for key,node in selected.items():
        output[key]=[]
        # A cross-chain window is only a candidate. MC selectAttack requires
        # its next_chain to equal the existing captured-input/trait context.
        # In particular, powered heavy -> ordinary light3 is accepted only
        # after the current MC heavy has consumed energy/stacks and the input
        # selects an ordinary action; it never relabels that clip as revved.
        for window in nodes[node]['windows']:
            if window['ground'] not in (0,1):continue
            if window['flags'] not in (1,2):
                if not retain_unmapped:raise ValueError('Unknown sword window input flags')
                unmapped.append(dict(action=key,window=window,reason='native input flag has no MC request mapping; full-clip queue retained'))
                continue
            nexts=[o for o in window['nexts'] if o in reverse]
            if len(nexts)!=1:raise ValueError('Unresolved grounded next action')
            target=nexts[0];next_key=reverse[target];input_key='heavy' if window['flags']==1 else 'light'
            next_chains=[c for c,keys in chains.items() if next_key in keys and c in (input_key,'guarded_'+input_key)]
            if len(next_chains)!=1:raise ValueError('Unresolved MC source chain')
            start,transition,end=window['curves']
            if not 0<=start<=end or transition<0:raise ValueError('Invalid original window interval')
            record=dict(input=input_key,next_action=next_key,next_chain=next_chains[0],source_node=hex(node),
                        source_window=hex(window['offset']),source_next_node=hex(target),
                        accept_start_seconds=start,transition_seconds=transition,accept_end_seconds=end)
            output[key].append(record);proof.append(dict(action=key,**record))
    return output,dict(policy=POLICY,source_sha256=hashlib.sha256(raw).hexdigest(),windows=proof,unmapped_windows=unmapped,
                       original_curve_consumer='B39280 -> B337D0',original_constant_program='42004c00',
                       source_phase=8,original_hit_event_offset_recovered=False,
                       original_candidate_conditions_recovered=False,original_movement_cancel_recovered=False,
                       mc_policy='grounded received click inside inclusive source window; MC action clock; existing ammo/energy/trait conditions; outside window retains full-clip queue',
                       excluded=['airborne branches'],
                       powered_heavy_next_policy='original normal light3 node; only existing MC contextChain=light; normal single instance, no revved shield piercing; original trait lifecycle not claimed')
