"""Latest native barrel spread owner, read through its typed relative pointer.

8080848E contains the authored simultaneous projectile count and 80808490
distribution rows. Keep the rows raw: their native sampling algorithm is not
recovered. MC uses its existing circular spread adapter, not native sampling.
"""
import math
import re
import struct
from pathlib import Path
from inspect_clips import array
from source_motion import read, sha, component_body
from source_named_fields import decode_class, pointer


def decode(data, barrel):
    slot = barrel + 0xFA0
    if slot + 8 > len(data):
        raise ValueError('Barrel spread pointer outside resource')
    if struct.unpack_from('<q', data, slot)[0] == 0:
        return None
    at = pointer(data, slot, 104)
    if struct.unpack_from('<I', data, at)[0] != 0x8080848E:
        raise ValueError('Unsupported native barrel spread owner')
    # The two reference records must identify this same inline owner.
    for off, selector in ((24, 1), (48, 2)):
        schema, actual = struct.unpack_from('<II', data, at + off)
        if schema != 0x8080848E or actual != selector or struct.unpack_from('<Q', data, at + off + 16)[0] != at:
            raise ValueError('Spread owner reference mismatch')
    samples = array(data, at + 72, 20)
    if not samples or struct.unpack_from('<I', data, samples[0] - 8)[0] != 0x80808490:
        raise ValueError('Missing typed projectile distribution')
    x, y, count = struct.unpack_from('<ffI', data, at + 88)
    if not 1 <= count <= 128 or not all(math.isfinite(v) and 0 < v < math.pi / 2 for v in (x, y)):
        raise ValueError('Invalid native projectile count or angle')
    rows = []
    for pos in samples:
        a, b, c, n, weight = struct.unpack_from('<fffIf', data, pos)
        if not 1 <= n <= 128 or not all(math.isfinite(v) for v in (a,b,c,weight)):
            raise ValueError('Invalid projectile distribution row')
        rows.append(dict(offset=pos, values=[a,b,c], count=n, weight=weight))
    if sum(r['count'] for r in rows) != count:
        raise ValueError('Distribution count disagrees with total projectile count')
    return dict(pointer_offset=slot, offset=at, schema='8080848E',
        projectile_count=count, angles_radians=[x,y], distribution=rows,
        native_sampling_verified=False)


def single_slug_intrinsic(item):
    """Only a selected API intrinsic can override the shared pellet emitter."""
    matches=[]
    for socket in item.get('sockets',[]):
        for plug in socket.get('plugs',[]):
            if (plug.get('hash')!=socket.get('initial') or plug.get('category')!='intrinsics'):
                continue
            description=plug.get('description','')
            if re.search(r'\bsingle[- ]slug\b|\bfires? (?:a )?slug\b|发射独头弹',description,re.I):
                matches.append(dict(plug_hash=plug['hash'],socket=socket.get('index'),description=description,
                    manifest_version=item.get('manifest_version')))
    if len(matches)>1:raise ValueError('Ambiguous selected single-slug intrinsic')
    return matches[0] if matches else None


def damage_division(report):
    channels=[c for c in report.get('channel_evaluation',[]) if c['value'] is not None
              and any(m['name']=='damage_channel' for m in c['members'])]
    if len(channels)!=1:return None
    channel=channels[0];program=report['selected_program'];group=report['selected_group']
    owner=next(o for o in report['owners'] if o['tag']==program['component'])
    tables=next(g['tables'] for g in owner['groups'] if g['hash']==group)
    matches=[]
    for record in program['records']:
        if record['kind']!='scalar' or record['operation_raw']!=3:continue
        if [(o['component'],o['index']) for o in record['outputs']]!=[(2,32)]:continue
        a,b=record['inputs'][:2];ref=a.get('column_reference',{});div=b.get('column_reference',{})
        if (ref.get('table_index'),ref.get('column_index'))!=(channel['table_index'],channel['column_index']):continue
        if not div:continue
        table=next(t for t in tables if t['index']==div['table_index'])
        samples=[row[div['column_index']] for row in table['rows']]
        if samples and all(math.isfinite(v) and v==samples[0] for v in samples):
            matches.append(dict(component=owner['tag'],source_sha256=owner['sha256'],group=group,
                division_record_offset=record['offset'],divisor=samples[0],source_channel=channel,
                divisor_table=table['index'],divisor_column=div['column_index']))
    return matches[0] if len(matches)==1 else None


def inspect(root,gameplay=None):
    root=Path(root);raw=root/'source/raw';result=[]
    for entry in read(root/'source/components.json'):
        data=(raw/(entry['hash']+'.bin')).read_bytes()
        body,schema=component_body(data);definition=raw/f'{schema:08X}.bin'
        if not definition.exists():continue
        fields=decode_class(definition.read_bytes())['fields']
        field=fields.get('barrel')
        if not field:continue
        if field['schema']!='8080BD8B':
            raise ValueError('Unsupported declared barrel layout')
        pattern=decode(data,body+field['offset'])
        if pattern:result.append(dict(component=entry['hash'],source_sha256=sha(data),
                                      declared_member=field,**pattern))
    if len(result)!=1:raise ValueError('Missing or ambiguous owned projectile distribution')
    item=read(root/'api_inventory.json')
    pattern=dict(inventory_hash=item['hash'],**result[0])
    intrinsic=single_slug_intrinsic(item)
    if intrinsic:
        if gameplay is None:
            # bind_damage passes its in-progress decoded report back below,
            # so the owned translator is evaluated once without recursion.
            from source_gameplay import inspect as inspect_gameplay
            gameplay=inspect_gameplay(root,item)
        division=damage_division(gameplay)
        if not division or division['divisor']!=1:
            raise ValueError('Selected single-slug intrinsic lacks its owned unit damage divisor')
        pattern=dict(pattern,projectile_count=1,angles_radians=[0.,0.],
            base_distribution_projectile_count=pattern['projectile_count'],
            base_distribution_angles_radians=pattern['angles_radians'],
            single_slug=dict(intrinsic=intrinsic,damage_division=division,
                quantity_source='selected Bungie intrinsic single-slug declaration plus owned damage divisor of one',
                native_override_consumer_decoded=False))
    return pattern


def apply(item, data, pattern):
    if not pattern or pattern.get('inventory_hash')!=item['hash']:
        raise ValueError('Shotgun requires its own native projectile distribution')
    x,y=pattern['angles_radians']
    if not math.isclose(x,y,rel_tol=1e-6,abs_tol=1e-8):
        raise ValueError('Anisotropic native spread needs a separate MC adapter')
    data['bullet']['bullet_amount']=pattern['projectile_count']
    angle=round(math.degrees(x),6)
    data['inaccuracy']={key:angle for key in data['inaccuracy']}
    data['source_shot_pattern']=dict(**pattern,
        mc_sampling=('single physical slug; base pellet distribution overridden by selected intrinsic'
            if pattern.get('single_slug') else 'existing circular uniform disk; native distribution weights not executed'),
        damage_policy='configured whole-shot MC damage divided across simultaneous projectiles')


def bind_damage(root, report):
    """Retain the named whole-shot channel, not its per-projectile quotient.

    Check the authored divisor against the independent barrel distribution.
    This does not pretend to execute the complete native translation program.
    """
    division=damage_division(report)
    if not division:return
    channel=division['source_channel'];pattern=inspect(root,gameplay=report)
    if division['divisor']!=pattern['projectile_count']:
        report['damage_channel_status']='unresolved_per_projectile_divisor; retain MC damage'
        return
    report['values']['damage_per_shot_column']=dict(value=channel['value'],source_channel=channel,
        projectile_count=pattern['projectile_count'],distribution_component=pattern['component'],
        distribution_sha256=pattern['source_sha256'],division_record_offset=division['division_record_offset'])
    if division['divisor']==1:
        # The runtime's single-projectile branch consumes per-bullet damage.
        # A verified unit divisor makes that the same authored whole-shot
        # value; do not fall back to a generic shotgun base after slug binding.
        report['values']['damage_per_bullet_column']=dict(report['values']['damage_per_shot_column'],
            authored_projectile_divisor=1)
    precision=report.get('selected_constants',{}).get('precision_damage_scalar')
    if precision:report['values']['precision_damage_scalar_column']=dict(precision,component=division['component'])
