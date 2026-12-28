"""Source camera math recovered from the SK2999 executable.

DE4C30 evaluates the curve at parameters+0x78, clamps it, then linearly
interpolates the first-person render angle. 12D6520 converts authored angles
from horizontal 16:9 to the current aspect; the renderer subsequently converts
horizontal to vertical. MC can perform the equivalent reference-aspect divide
directly. This does not recover scope selection or the camera eye transform.
"""
import math
import struct
from hud_graphics import vector_evaluate

REFERENCE_ASPECT = struct.unpack('<f', bytes.fromhex('398ee33f'))[0]
FIRST_PERSON_CURVE_INDEX = 2


def vertical_degrees(horizontal):
    if not math.isfinite(horizontal) or not 0 < horizontal < 180:
        raise ValueError('Invalid horizontal camera angle')
    return math.degrees(2*math.atan(math.tan(math.radians(horizontal)/2)/REFERENCE_ASPECT))


def first_person_curve(data, body, definition, owners, index=FIRST_PERSON_CURVE_INDEX):
    if index not in (0,2,3):raise ValueError('Unsupported native camera curve channel')
    member = definition['fields'].get('aim_down_sights_parameters')
    if not member or member['schema'] != '808038F3':
        raise ValueError('Unsupported declared ADS camera parameters')
    base = body + member['offset']
    if member['offset'] < 0 or member['offset']+0x200 > definition['instance_size'] or base < 0 or base+0x200 > len(data):
        raise ValueError('ADS parameters outside declared instance')
    pair = base + index*56
    # The optional function is distinct from its inline expression. Never
    # silently substitute the latter for an unresolved function reference.
    if struct.unpack_from('<Q', data, pair)[0]:
        raise ValueError('Unresolved first-person zoom function')
    owner = next((o for o in owners if o['field']=='aim_down_sights_parameters'), None)
    if owner is None:
        raise ValueError('Missing declared ADS curves')
    row = next((r for r in owner['curves'] if r['index']==index), None)
    if row is None or row['status']!='decoded' or row['offset']!=pair+8:
        raise ValueError('First-person zoom curve is not decoded at its declared offset')
    samples=[]
    for i in range(1001):
        if i in (0,1000):
            value=i/1000 # DE4C30 bypasses the curve at exact endpoints.
        else:
            lanes=vector_evaluate(row['expression'], {'source_scalar_input':i/1000})
            value=lanes[0] if all(math.isfinite(v) for v in lanes) else 0.0
        samples.append(round(max(0.,min(1.,value)),7))
    return dict(index=index,offset=row['offset'],
                native_member={0:'camera_pose_weight',2:'m_first_person_zoom_curve',3:'m_dolly_zoom_distance_curve'}[index],
                native_member_hash='28077B83' if index==2 else None,
                consumer_rva={0:'00DE4980',2:'00DE4C30',3:'00DE4B00'}[index],samples=samples)
