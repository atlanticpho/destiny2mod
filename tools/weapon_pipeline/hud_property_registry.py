"""Decode the source HUD property dictionary independently of weapon wrappers.

SK2999 E7EBF0 assigns ids from 128 across ordered groups. Latest source has
the same grouped dictionary layout, but its numeric id base is kept separate
until verified against that runtime. Stable keys can be compared directly.
"""
import struct
from hud_graphics import typed
from source_motion import sha


PROFILES={
    'sk2999':dict(schema='808047C1',groups=0x80809f7f,native_base=128),
    'latest':dict(schema='80803C07',groups=0x80809f78,native_base=None),
}


def decode_registry(data,profile):
    if profile not in PROFILES:raise ValueError('Unknown HUD property registry profile')
    if len(data)<24 or struct.unpack_from('<Q',data)[0]!=len(data):raise ValueError('Invalid HUD registry size')
    config=PROFILES[profile];rows=[];seen=set()
    for group,at in enumerate(typed(data,8,16,config['groups'])):
        previous=-1
        for local,p in enumerate(typed(data,at,4,0x80800070)):
            value=struct.unpack_from('<I',data,p)[0]
            if value<=previous:raise ValueError('HUD property group must be sorted and unique')
            if value in seen:raise ValueError('Ambiguous HUD property key across groups')
            previous=value;seen.add(value);ordinal=len(rows)
            rows.append(dict(key=f'{value:08X}',group=group,index=local,ordinal=ordinal,offset=p,
                             native_id=None if config['native_base'] is None else config['native_base']+ordinal))
    return dict(profile=profile,schema=config['schema'],source_sha256=sha(data),properties=rows,
                native_id_base=config['native_base'],native_id_assignment_verified=config['native_base'] is not None)


def compare_registries(old,new):
    old_by_key={r['key']:r for r in old['properties']}
    return [dict(key=row['key'],old_native_id=old_by_key.get(row['key'],{}).get('native_id'),
                 old_ordinal=old_by_key.get(row['key'],{}).get('ordinal'),new_ordinal=row['ordinal'],
                 new_native_id=row['native_id']) for row in new['properties']]


def lookup_sk2999(registry,key):
    if registry['profile']!='sk2999':raise ValueError('Native id lookup requires verified SK2999 profile')
    return next((r['native_id'] for r in registry['properties'] if r['key']==key.upper()),None)
