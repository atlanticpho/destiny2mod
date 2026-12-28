"""Read the per-group native translation program, without inventing opcodes.

The global runtime_logic array can be empty while grouped programs are not.
The latest group stores tables at +0, scalar records at +16 and variable
input/output records at +32. Both record streams share an execution order.
This module preserves operations numerically; it is not a gameplay executor.
"""
import math
import struct
from inspect_clips import array


def final_constant_barrel_overrides(program):
    """Final unconditional COPY literals supersede earlier table assignments.

    All four authored barrel lanes must end with the same literal. A later
    dynamic/conditional writer invalidates the binding; no search for a value
    that happens to match a known weapon's behavior is performed.
    """
    records=program['records'];orders=[r.get('order',i) for i,r in enumerate(records)]
    if len(set(orders))!=len(orders):raise ValueError('Duplicate translation execution order')
    ordered=[r for _,r in sorted(zip(orders,records),key=lambda x:x[0])]
    result={}
    for name,indices in [('rate',(0,1,2,3)),('count',(22,23,24,25))]:
        lanes=[]
        for index in indices:
            writers=[r for r in ordered if any(o['component']==2 and o['index']==index for o in r['outputs'])]
            if not writers:break
            row=writers[-1]
            if row['kind']!='scalar' or row['operation_raw']!=4 or len(row['outputs'])!=1:break
            target=row['outputs'][0]
            if (target['selector'],target['flags'],target['name_hash'])!=(-1,0,'811C9DC5'):break
            args=row['inputs']
            if len(args)!=3 or any(a.get('column_reference') or a.get('handle')!=0
                    or a.get('literal_bits')!='00000000' for a in args[1:]):break
            value=args[0]
            if value.get('column_reference') or value.get('handle')!=0 or value.get('literal_is_sentinel'):break
            scalar=value.get('literal')
            if not isinstance(scalar,(int,float)) or not math.isfinite(scalar):break
            lanes.append(dict(index=index,value=scalar,record_offset=row['offset'],
                overwritten_record_offsets=[r['offset'] for r in writers[:-1]],literal_bits=value['literal_bits']))
        if len(lanes)!=4 or len({l['literal_bits'] for l in lanes})!=1:continue
        value=lanes[0]['value']
        if value>128 or (name=='rate' and value<=0) or (name=='count' and (value<0 or int(value)!=value)):
            raise ValueError('Invalid final native barrel literal')
        result[name]=dict(status='final_unconditional_literal_copy',value=value,lanes=lanes,
            destination_component=2,destination_indices=list(indices),record_offsets=[l['record_offset'] for l in lanes])
    return result


def copied_barrel_columns(program, tables, channels):
    """Resolve the barrel's rate/count assignments independently of channel names.

    The four rate destinations are the same destinations used by the named
    standard_rof_channel in single-fire translators. Charged translators can
    instead copy a different column to them. Preserve unresolved variable
    columns: neither the API rate nor the charge duration selects a table row.
    """
    result = {};overrides=final_constant_barrel_overrides(program)
    for name, indices in [('rate', (0, 1, 2, 3)), ('count', (22, 23, 24, 25))]:
        if name in overrides:
            result[name]=overrides[name]
            continue
        references, offsets = [], []
        for index in indices:
            writers = [r for r in program['records'] if any(
                o['component'] == 2 and o['index'] == index for o in r['outputs'])]
            if len(writers) != 1:
                break
            row = writers[0]
            if row['kind'] != 'scalar' or row['operation_raw'] != 4 or len(row['outputs']) != 1:
                break
            target = row['outputs'][0]
            if (target['selector'], target['flags'], target['name_hash']) != (-1, 0, '811C9DC5'):
                break
            # Only the known one-operand copy encoding is admitted.
            args = row['inputs']
            if len(args) != 3 or any(a.get('column_reference') or a.get('handle') != 0
                                     or a.get('literal_bits') != '00000000' for a in args[1:]):
                break
            ref = args[0].get('column_reference')
            if not ref or not args[0].get('literal_is_sentinel'):
                break
            references.append((ref['table_index'], ref['column_index']))
            offsets.append(row['offset'])
        if len(references) != 4 or len(set(references)) != 1:
            result[name] = dict(status='unsupported_assignment', value=None)
            continue
        table_index, column_index = references[0]
        matches = [t for t in tables if t['index'] == table_index]
        if len(matches) != 1:
            raise ValueError('Missing or ambiguous barrel column table')
        table = matches[0]
        if not table['rows'] or any(not 0 <= column_index < len(r) for r in table['rows']):
            raise ValueError('Invalid barrel column rows')
        samples = [r[column_index] for r in table['rows']]
        if not all(math.isfinite(v) for v in samples):
            raise ValueError('Nonfinite barrel column')
        evaluated = [c for c in channels if
                     (c['table_index'], c['column_index']) == (table_index, column_index)
                     and c['value'] is not None]
        values = {c['value'] for c in evaluated}
        if len(values) > 1:
            raise ValueError('Conflicting barrel column evaluations')
        value = next(iter(values), None)
        status = 'evaluated_channel' if value is not None else 'unresolved_input_stat'
        if all(v == samples[0] for v in samples):
            if value is not None and value != samples[0]:
                raise ValueError('Constant barrel column disagrees with channel')
            value, status = samples[0], 'constant'
        # Zero is present in the authored machine-gun burst-count column.
        # Preserve that value: this column limits a trigger sequence and is
        # not the number of physical projectiles in one shot. Decoding zero
        # does not itself establish the native trigger-repeat semantics.
        if value is not None and (not math.isfinite(value) or value > 128
                                  or (name == 'rate' and value <= 0)
                                  or (name == 'count' and (value < 0 or value != int(value)))):
            raise ValueError('Invalid barrel rate or count')
        result[name] = dict(status=status, value=value, table_index=table_index,
            column_index=column_index, table_offset=table['offset'],
            input_stat_index=table['input_stat_index'], samples=samples,
            record_offsets=offsets, destination_component=2, destination_indices=list(indices))
    return dict(source_component=program['component'], source_sha256=program['source_sha256'],
                group=program['group'], assignments=result,
                native_full_program_executed=False, runtime_installed=False)


def copied_single_fire_channels(program, channels, *, allow_zero_count=False):
    """Recognize the direct ROF/burst-count assignments, not arbitrary math.

    Native scalar copy records have one active operand. Require all four barrel
    lanes and reject any later writer; a displayed API RPM is not an execution
    input and need not equal a curve evaluated with initial plug contributions.
    """
    found={}
    for name,indices in [('standard_rof_channel',{0,1,2,3}),
                         ('standard_burst_count_channel',{22,23,24,25})]:
        matches=[c for c in channels if c['value'] is not None
                 and any(m['name']==name for m in c['members'])]
        if len(matches)!=1:return None
        channel=matches[0];writers=[]
        for index in sorted(indices):
            rows=[r for r in program['records'] if any(o['component']==2 and o['index']==index for o in r['outputs'])]
            if len(rows)!=1:return None
            row=rows[0]
            if row['kind']!='scalar' or row['operation_raw']!=4:return None
            if len(row['outputs'])!=1:return None
            target=row['outputs'][0]
            if target['selector']!=-1 or target['flags']!=0 or target['name_hash']!='811C9DC5':return None
            ref=row['inputs'][0].get('column_reference',{})
            if (ref.get('table_index'),ref.get('column_index'))!=(channel['table_index'],channel['column_index']):return None
            writers.append(row['offset'])
        found[name]=dict(value=channel['value'],record_offsets=writers,channel=channel['channel'])
    rate=found['standard_rof_channel']['value'];count=found['standard_burst_count_channel']['value']
    if count not in ((0,1) if allow_zero_count else (1,)) or not math.isfinite(rate) or not 0<rate<=100:return None
    result = dict(shots_per_second=rate,shots_per_trigger=count,assignments=found,
                source_component=program['component'],source_sha256=program['source_sha256'],
                native_full_program_executed=False)
    if count==0:
        result.update(native_burst_count_zero=True,
            repeat_policy='Existing MC automatic trigger adapter; native zero-count repeat consumer is not decoded')
    return result


def rows(data, at, width, schema):
    result = array(data, at, width)
    if result and struct.unpack_from('<I', data, result[0] - 8)[0] != schema:
        raise ValueError(f'Unexpected translation program array at {at:#x}')
    return result


def identifier(data, at):
    if at < 0 or at + 20 > len(data):
        raise ValueError('Translation identifier outside owner')
    component, index, selector, name, flags = struct.unpack_from('<iiiII', data, at)
    return dict(offset=at, component=component, index=index, selector=selector,
                name_hash=f'{name:08X}', flags=flags)


def operand(data, at, tables):
    if at < 0 or at + 28 > len(data):
        raise ValueError('Translation operand outside owner')
    value = identifier(data, at)
    handle, bits = struct.unpack_from('<iI', data, at + 20)
    literal = struct.unpack_from('<f', data, at + 24)[0]
    if not math.isfinite(literal):
        raise ValueError('Nonfinite translation operand')
    value.update(handle=handle, literal_bits=f'{bits:08X}', literal=literal,
                 literal_is_sentinel=bits == 0x7f7fffff)
    if -0x400 <= handle < 0:
        table_index, column_index = divmod(handle + 0x400, 32)
        matches = [t for t in tables if t['index'] == table_index]
        if len(matches) != 1 or not 0 <= column_index < len(matches[0]['columns']):
            raise ValueError('Translation program references missing table/column')
        table = matches[0]
        value['column_reference'] = dict(table_index=table_index,
            column_index=column_index, table_offset=table['offset'],
            table_name=table['name'], column_name=table['columns'][column_index],
            input_stat_index=table['input_stat_index'])
    return value


def decode(data, group_offset, tables):
    scalar = []
    for at in rows(data, group_offset + 16, 112, 0x80802BE7):
        scalar.append(dict(kind='scalar', offset=at,
            outputs=[identifier(data, at)],
            operation_raw=struct.unpack_from('<I', data, at + 20)[0],
            inputs=[operand(data, at + off, tables) for off in (24, 52, 80)],
            order=struct.unpack_from('<I', data, at + 108)[0]))
    multi = []
    for at in rows(data, group_offset + 32, 40, 0x80802BE2):
        multi.append(dict(kind='multi', offset=at,
            outputs=[identifier(data, p) for p in rows(data, at, 20, 0x80802BED)],
            inputs=[operand(data, p, tables) for p in rows(data, at + 16, 28, 0x80802BEC)],
            operation_raw=struct.unpack_from('<I', data, at + 32)[0],
            order=struct.unpack_from('<I', data, at + 36)[0]))
    ordered = sorted(scalar + multi, key=lambda r: r['order'])
    if len({r['order'] for r in ordered}) != len(ordered):
        raise ValueError('Duplicate translation execution order')
    uses = {}
    for record in ordered:
        for argument, value in enumerate(record['inputs']):
            reference = value.get('column_reference')
            if reference is None:
                continue
            key = (reference['table_index'], reference['column_index'])
            use = uses.setdefault(key, dict(**reference, consumers=[]))
            use['consumers'].append(dict(order=record['order'], kind=record['kind'],
                record_offset=record['offset'], argument=argument,
                operation_raw=record['operation_raw'], outputs=record['outputs']))
    return dict(schema=1, group_offset=group_offset, scalar_count=len(scalar),
        multi_count=len(multi), records=ordered, column_uses=list(uses.values()),
        operation_semantics_verified=False, runtime_installed=False)
