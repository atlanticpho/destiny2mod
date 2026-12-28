"""Decode versioned voice RTPC curves; never substitute an absent producer.

Bank 150 unified the property identifiers. The older wwiser annotation for
ParamID=1 says LFE even though that bank's raw identifier is Pitch.
"""
import math
from bind_mountaintop_audio import field


def decode(node, version):
    if not 150 <= version <= 154:
        raise ValueError('Voice RTPC property table is not verified for bank '+str(version))
    points = [dict(x=float(p.find('.//field[@name="From"]').get('value')),
                   y=float(p.find('.//field[@name="To"]').get('value')),
                   interpolation=field(p, 'Interp'))
              for p in node.findall('.//object[@name="AkRTPCGraphPoint"]')]
    if (not points or any(not math.isfinite(p['x']) or not math.isfinite(p['y'])
                          or not 0 <= p['interpolation'] <= 9 for p in points)
            or any(b['x'] <= a['x'] for a, b in zip(points, points[1:]))):
        raise ValueError('Voice RTPC graph is empty or not strictly ordered')
    prop = field(node, 'ParamID')
    return dict(schema=1, bank_version=version, parameter=f'{field(node,"RTPCID"):08X}',
                parameter_type=field(node, 'rtpcType'), property=prop,
                property_name={0:'volume_db', 1:'pitch_cents', 42:'positioning_type_blend_percent'}.get(prop, 'other'),
                accumulation=field(node, 'rtpcAccum'), scaling=field(node, 'eScaling'),
                curve=field(node, 'rtpcCurveID'), points=points)
