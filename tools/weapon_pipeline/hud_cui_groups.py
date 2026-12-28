"""Source CUI property-group keys and SK2999 context fallback enumeration.

014EBDF0 initializes the iterator; 014EC3D0 applies groups in ascending mask
order, while 014EC470 searches backwards. Context axes remain unnamed.
Matching keys in latest layouts do not verify the latest native scheduler.
"""
import struct
from hud_graphics import typed

DEFAULT_KEYS = (0x701cfa3e7f9b89af, 0xecbabae340fb9d24, 0xad52c0b9)
GROUP_DOMAIN = 0xb93a719d
SCHEMAS = {'sk2999':0x8080462a, 'latest':0x80803a4c}


def key_value(value):
    value=int(value,16) if isinstance(value,str) else value
    if type(value) is not int or not 0 <= value < (1 << 64):raise ValueError('Invalid CUI context key')
    return value


def candidate_keys(context, reverse=False):
    if len(context)!=3:raise ValueError('CUI context requires three keys')
    context=tuple(key_value(v) for v in context)
    default_mask=sum(1 << i for i in range(3) if context[i]==DEFAULT_KEYS[i])
    result=[]
    for mask in (range(7,-1,-1) if reverse else range(8)):
        if mask & default_mask:continue  # Native skips duplicate default substitutions.
        key=tuple(context[i] if mask & (1 << i) else DEFAULT_KEYS[i] for i in range(3))+(GROUP_DOMAIN,)
        result.append(dict(mask=mask,keys=[f'{v:016X}' for v in key]))
    return result


def decode_groups(data,profile):
    groups=[];previous=None
    for at in typed(data,0x48,64,SCHEMAS[profile]):
        keys=struct.unpack_from('<4Q',data,at)
        if previous is not None and keys<=previous:raise ValueError('CUI groups must have sorted unique keys')
        previous=keys
        groups.append(dict(offset=at,keys=[f'{v:016X}' for v in keys],
                           assignment_owner_count=struct.unpack_from('<Q',data,at+32)[0],
                           auxiliary_count=struct.unpack_from('<Q',data,at+48)[0]))
    return groups


def select_groups(graph,contexts):
    """Return selected offsets in native application order for explicit contexts."""
    if 'property_groups' not in graph:raise ValueError('CUI property-group metadata missing; re-export the layout')
    by_instance={i['instance']:{} for i in graph['instances']}
    for group in graph.get('property_groups',[]):
        key=tuple(f'{key_value(v):016X}' for v in group['keys'])
        table=by_instance[group['instance']]
        if key in table:raise ValueError('Duplicate CUI group key within instance')
        table[key]=group['offset']
    result={}
    for instance,context in contexts.items():
        if instance not in by_instance:raise ValueError(f'Unknown CUI context instance: {instance}')
        table=by_instance[instance]
        result[instance]=[table[tuple(row['keys'])] for row in candidate_keys(context) if tuple(row['keys']) in table]
    return result
