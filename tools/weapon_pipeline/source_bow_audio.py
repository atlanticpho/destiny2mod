"""Bind the selected bow's explicitly named fire work node to MC release."""
import xml.etree.ElementTree as ET
from bind_mountaintop_audio import field
from decode_action_selectors import fnv
from source_weapon_audio import PERSPECTIVE


def compile_roles(sequences,banks,nodes,bindings):
    shots={'fire':[],'hip fire':[],'ads fire':[]}
    names={fnv(name):name for name in shots}
    for component,rows in sequences.items():
        for row in rows:
            if row['name'] not in names or row['start']!=0 or row['flags_raw']!=0:continue
            if any(p['schema']!='808091E3' or p['start']!=0 or p['flags_raw']!=0 for p in row['parent_chain']):continue
            sound=row['sound'];bank=banks[sound];ns=nodes[bank];binding=bindings[sound]
            event=ns[int(binding['entry_event'],16)];play=[];parameters=[]
            for ref in event.findall('.//field[@name="ulActionID"]'):
                action=ns[int(ref.get('value'))];kind=action.get('name')
                if kind=='CAkActionPlay':play.append(field(action,'idExt'))
                elif kind=='CAkActionSetGameParameter':parameters.append(ET.tostring(action,encoding='unicode'))
                else:raise ValueError('Unimplemented action in named bow firing event: '+kind)
            if not play or not any(ns[t].get('name')=='CAkSwitchCntr' and field(ns[t],'ulGroupID')==PERSPECTIVE for t in play):
                raise ValueError('Named bow release event lacks source perspective playback')
            shots[names[row['name']]].append(dict(component=component,node=row,bank=bank,sound=sound,event=binding['entry_event'],
                play=play,stop=[],source_parameters=parameters,sound_event_binding=binding))
    if len(shots['fire'])==1 and not shots['hip fire'] and not shots['ads fire']:
        shot=shots['fire'][0];aimed=None
    elif not shots['fire'] and len(shots['hip fire'])==len(shots['ads fire'])==1:
        shot=shots['hip fire'][0];aimed=shots['ads fire'][0]
        if shot['component']!=aimed['component']:raise ValueError('Bow hip/ADS audio has conflicting source owners')
    else:raise ValueError('No unique source named bow fire work node')
    return dict(shot=shot,aimed_shot=aimed,dry_fire=dict(shot,play=[],reason='No owned dry-fire audio dispatch recovered; silent rather than borrowed'),
        environment=None,environment_layers=[],no_separate_environment=None,
        dispatch='MC release invokes the weapon-owned named fire work node; original sequence scheduler and parameter-dependent Wwise mixing remain unimplemented',
        unbound=['charge/relax sequence audio gates','Wwise SetGameParameter and native DSP'])
