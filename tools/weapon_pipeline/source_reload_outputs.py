"""Identify reload outputs through independent original named declarations.

Anonymous columns keep their original null names. Their meaning comes from the
final ordered COPY to the same declared reload interface, with the owner's
reciprocal definition/instance slot references and verified investment ABI.
"""
from functools import lru_cache
from pathlib import Path
import math
import struct
from source_motion import read, sha
from source_named_fields import component_type_pair, decode_class
from source_recoil_program import identity
from source_translation_expressions import lower, evaluate

COLUMNS = {'empty':'reload_empty_duration_column', 'tactical':'reload_duration_column'}
ZERO = (0,0,0,'811C9DC5',0)


def copied_column(record):
    args=record['inputs']
    if (record['kind']!='scalar' or record['operation_raw']!=4 or len(args)!=3
            or len(record['outputs'])!=1):return None
    if any(identity(a)!=ZERO or a.get('handle')!=0 or a.get('literal_bits')!='00000000'
           for a in args[1:]):return None
    first=args[0]
    if identity(first)!=ZERO or not first.get('literal_is_sentinel'):return None
    return first.get('column_reference')


@lru_cache(maxsize=1)
def declarations():
    from source_motion import component_body
    from source_gameplay import decode_tables
    # These are original bytes already retained for action-output evidence.
    folder=Path(__file__).parent/'evidence/native_action_timing'
    registry=read(folder/'registry.json');found={key:set() for key in COLUMNS};proofs=[]
    for proof in registry['declarations']:
        raw=(folder/(proof['component']+'.bin')).read_bytes()
        declaration=(folder/(proof['definition']+'.bin')).read_bytes()
        if sha(raw)!=proof['component_sha256'] or sha(declaration)!=proof['definition_sha256']:
            raise ValueError('Reload declaration evidence changed')
        body,schema=component_body(raw)
        if f'{schema:08X}'!=proof['definition']:raise ValueError('Reload declaration owner mismatch')
        declared=decode_class(declaration);groups=decode_tables(raw,body,declared)
        local={key:set() for key in COLUMNS};records=[]
        for group in groups:
            for kind,column in COLUMNS.items():
                copies=[r for r in group['program']['records']
                        if (copied_column(r) or {}).get('column_name')==column]
                if len(copies)!=1:raise ValueError('Ambiguous named reload output')
                row=copies[0];dest=identity(row['outputs'][0])
                if dest[2:]!=(-1,'811C9DC5',0):raise ValueError('Unknown reload output interface')
                writers=[r for r in group['program']['records']
                         if any(identity(o)==dest for o in r['outputs'])]
                if max(writers,key=lambda r:r['order']) is not row:
                    raise ValueError('Named reload output overwritten')
                local[kind].add(dest)
                records.append(dict(kind=kind,group=group['hash'],destination=list(dest),
                    writer_offset=row['offset'],writer_order=row['order'],column=copied_column(row)))
        if any(len(keys)!=1 for keys in local.values()):raise ValueError('Named reload groups disagree')
        for kind,keys in local.items():found[kind].update(keys)
        proofs.append(dict(**proof,class_name=declared['name'],records=records))
    if len({p['definition'] for p in proofs})<2 or any(len(keys)!=1 for keys in found.values()):
        raise ValueError('Missing independent named reload interfaces')
    return dict(destinations={kind:next(iter(keys)) for kind,keys in found.items()},
                evidence=proofs,source_directory=str(folder))


def owner_interface(data,body,definition,component,raw):
    pair=component_type_pair(data,component)
    instance_raw=(Path(raw)/(pair['instance']+'.bin')).read_bytes()
    instance=decode_class(instance_raw)
    name='weapon_reload_component_slot'
    field=definition['fields'][name];runtime=instance['fields'][name]
    if (field['schema'],field['flags'],runtime['schema'],runtime['flags'])!=('80809A9F',0x1001f,'80809A9E',0x1001e):
        raise ValueError('Unknown reload slot declarations')
    at=body+field['offset'];target=pair['configuration_offset']+runtime['offset']
    if struct.unpack_from('<IIQ',data,at)!=(int(component,16),0x80809A9E,target):
        raise ValueError('Reload definition slot reference mismatch')
    if struct.unpack_from('<IIQ',data,target)!=(int(component,16),0x80809A9F,at):
        raise ValueError('Reload instance slot reference mismatch')
    return dict(definition=pair['definition'],definition_class=definition['name'],
        definition_sha256=sha((Path(raw)/(pair['definition']+'.bin')).read_bytes()),
        instance=pair['instance'],instance_class=instance['name'],instance_sha256=sha(instance_raw),
        field=name,definition_member=field,instance_member=runtime,
        definition_reference_offset=at,instance_reference_offset=target,reciprocal_reference_verified=True)


def resolve(report):
    from source_translation_inputs import input_binding
    candidates=[(o,g) for o in report.get('owners',[]) for g in o['groups']
                if g['hash']==report.get('selected_group')]
    if len(candidates)!=1:return None
    owner,group=candidates[0]
    if owner.get('table_schema')!='80802BDF' or not owner.get('reload_interface',{}).get('reciprocal_reference_verified'):
        return None
    proof=declarations();state,writers=lower(owner,group);curves={};bindings={};seconds={};tables={}
    for kind,key in proof['destinations'].items():
        expression=state.get(key);writer=writers.get(key)
        if expression is None or writer is None:return None
        reference=copied_column(writer)
        if not reference or expression['op']!='curve' or expression['stat']!='4188031367' or 'fixed_input' in expression:
            return None
        table=next(t for t in group['tables'] if t['index']==reference['table_index'])
        abi=input_binding(table['input_stat_index'],owner['table_schema'])
        if not abi or abi['stat_hash']!=4188031367:return None
        values=[r[reference['column_index']] for r in table['rows']]
        if expression['values']!=values or any(not math.isfinite(v) or not .05<=v<=30 for v in values):
            raise ValueError('Invalid original reload curve')
        seconds[kind]=evaluate(expression,{str(k):v for k,v in report['investment_values'].items()})
        curves[kind]=values;tables[kind]=table
        bindings[kind]=dict(destination=list(key),writer_offset=writer['offset'],writer_order=writer['order'],
            table_index=reference['table_index'],column_index=reference['column_index'],table_offset=table['offset'],
            declared_table_name=table['name'],declared_column_name=table['columns'][reference['column_index']],
            input_stat_index=table['input_stat_index'],input_abi=abi)
    if tables['empty'] is not tables['tactical']:return None
    table=tables['empty']
    return dict(owner=owner,table=table,curves=curves,seconds=seconds,output_bindings=bindings,
        output_declarations=proof['evidence'],interface=owner['reload_interface'])


def per_round(report):
    value=report.get('selected_constants',{}).get('rounds_reload_at_a_time',{}).get('value')
    return isinstance(value,(int,float)) and math.isfinite(value) and value>0
