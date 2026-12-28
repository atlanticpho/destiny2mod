"""Owned native heat/cooling curves and socket bindings; no guessed vent timing."""
import argparse
import hashlib
import json
import math
import struct
from pathlib import Path
from source_gameplay import decode_tables,investment,interpolate
from source_named_fields import component_type_pair,decode_class
from source_translation_inputs import input_binding
from source_perk_stats import compile_stats


def heat_definition_parameters(weapon,raw):
    candidates=[]
    for row in weapon['classes']:
        data=(raw/(row['component']+'.bin')).read_bytes()
        if hashlib.sha256(data).hexdigest()!=row['source_sha256']:raise ValueError('Heat definition owner changed')
        definition=(raw/(row['definition']+'.bin')).read_bytes()
        if hashlib.sha256(definition).hexdigest()!=row['definition_sha256']:raise ValueError('Heat class declaration changed')
        fields=decode_class(definition)['fields'];heat=fields.get('heat');reload=fields.get('reloader')
        if heat is None:continue
        if heat['schema']!='80802BB8' or not reload or reload['schema']!='8080AE86':raise ValueError('Unknown native heat/reloader pair')
        pair=component_type_pair(data,row['component']);at=pair['body_offset']+heat['offset']
        target=struct.unpack_from('<f',data,at+0x158)[0]
        if target!=0:raise ValueError('Nonzero source vent target requires explicit runtime formula')
        candidates.append(dict(component=row['component'],source_sha256=row['source_sha256'],
            definition=row['definition'],definition_sha256=row['definition_sha256'],heat_definition_offset=at,
            target_heat=target,target_offset=at+0x158,consumer_rva='00707B9C'))
    if len(candidates)!=1:raise ValueError('Ambiguous native heat definition owner')
    return candidates[0]


def bind_active_vent(group,values):
    from source_reload_outputs import declarations,copied_column
    from source_recoil_program import identity
    from current_heat_vent import evidence
    dest=declarations()['destinations']['tactical']
    writers=[r for r in group['program']['records'] if any(identity(o)==dest for o in r['outputs'])]
    if not writers:raise ValueError('Missing native vent-duration writer')
    row=max(writers,key=lambda r:r['order']);ref=copied_column(row)
    if ref is None:raise ValueError('Unsupported final native vent-duration writer')
    tables=[t for t in group['tables'] if t['index']==ref['table_index']]
    if len(tables)!=1:raise ValueError('Ambiguous native vent-duration table')
    table=tables[0];binding=input_binding(table['input_stat_index'])
    if not binding or binding['stat_hash']!=4188031367 or table['interpolation']!='linear':
        raise ValueError('Unknown native vent reload input')
    samples=[r[ref['column_index']] for r in table['rows']]
    if not samples or not all(math.isfinite(v) and .05<=v<=30 for v in samples):raise ValueError('Invalid vent duration curve')
    source_input=values[binding['stat_hash']]
    seconds=interpolate([[v] for v in samples],table['minimum'],table['maximum'],source_input)[0]
    return dict(value=seconds,unit='seconds_per_full_heat_active_phase',input_binding=binding,source_input=source_input,
        curve=dict(stat=str(binding['stat_hash']),minimum=table['minimum'],maximum=table['maximum'],values=samples),
        destination=list(dest),table_index=table['index'],column_index=ref['column_index'],
        final_writer_offset=row['offset'],consumer=evidence(),includes_enter_exit=False)


def bind(group,values):
    result={}
    records=sorted(group['program']['records'],key=lambda r:r['order'])
    if len({r['order'] for r in records})!=len(records):raise ValueError('Duplicate heat program order')
    for name,index,input_index in (('cooling_per_second',0,24),('heat_per_shot',1,23)):
        writers=[r for r in records if any(o['component']==5 and o['index']==index for o in r['outputs'])]
        if not writers:raise ValueError('Missing native heat writer')
        row=writers[-1]
        if row['kind']!='scalar' or row['operation_raw']!=4 or len(row['outputs'])!=1:
            raise ValueError('Unsupported final native heat operation')
        target=row['outputs'][0]
        if (target['selector'],target['flags'],target['name_hash'])!=(-1,0,'811C9DC5'):
            raise ValueError('Conditional native heat destination')
        args=row['inputs']
        if len(args)!=3 or any(a.get('column_reference') or a.get('handle')!=0 or a.get('literal_bits')!='00000000' for a in args[1:]):
            raise ValueError('Unsupported native heat operands')
        ref=args[0].get('column_reference')
        if not ref or not args[0].get('literal_is_sentinel'):raise ValueError('Native heat is not a table copy')
        matches=[t for t in group['tables'] if t['index']==ref['table_index']]
        if len(matches)!=1:raise ValueError('Ambiguous owned heat table')
        table=matches[0];column=ref['column_index']
        if table['input_stat_index']!=input_index or table['interpolation']!='linear':
            raise ValueError('Native heat input ABI/interpolation changed')
        binding=input_binding(input_index)
        if binding is None or not binding.get('current_native_factory'):raise ValueError('Current heat input proof absent')
        samples=[r[column] for r in table['rows']]
        if len(samples)<2 or not all(math.isfinite(v) and 0<v<=1 for v in samples):raise ValueError('Invalid heat curve')
        constant=all(v==samples[0] for v in samples)
        source_input=values.get(binding['stat_hash'])
        if source_input is None and not constant:raise ValueError('Missing heat investment input')
        evaluated=samples[0] if constant else interpolate([[v] for v in samples],table['minimum'],table['maximum'],source_input)[0]
        result[name]=dict(value=evaluated,unit='heat_fraction_per_second' if index==0 else 'heat_fraction_per_shot',
            constant=constant,source_input=source_input,input_binding=binding,
            curve=dict(stat=str(binding['stat_hash']),minimum=table['minimum'],maximum=table['maximum'],values=samples),
            table_index=table['index'],column_index=column,table_offset=table['offset'],
            final_writer_offset=row['offset'],overwritten_offsets=[r['offset'] for r in writers[:-1]],
            destination_component=5,destination_index=index,native_instance_property_offset=0xE0+index*0x38)
    return result


def run(root,game_test_fixture=None):
    root=Path(root);audit=json.loads((root/'native_heat_audit.json').read_text(encoding='utf8'))
    report=dict(schema=1,native_heat_rate_bindings_ready=True,complete_heat_mechanism=False,runtime_installed=False,weapons=[])
    fixtures=[]
    for weapon in audit['weapons']:
        if not weapon['heat_profile_required']:continue
        ident=weapon['inventory_hash'];folder=root/str(ident)
        item=json.loads((folder/'api_inventory.json').read_text(encoding='utf8'))
        raw=root/'gameplay'/str(ident)/'raw'
        if len(weapon['owned_heat_tables'])!=1:raise ValueError('Ambiguous heat owner')
        source=weapon['owned_heat_tables'][0];tag=source['component']
        data=(raw/(tag+'.bin')).read_bytes()
        if hashlib.sha256(data).hexdigest()!=source['source_sha256']:raise ValueError('Heat owner source changed')
        pair=component_type_pair(data,tag);definition_raw=(raw/(pair['definition']+'.bin')).read_bytes()
        if hashlib.sha256(definition_raw).hexdigest()!=source['definition_sha256']:raise ValueError('Heat declaration changed')
        groups=decode_tables(data,pair['body_offset'],decode_class(definition_raw))
        group=next(g for g in groups if g['hash']==weapon['pattern']['translation_group'])
        values,contributions=investment(item);rates=bind(group,values);vent=bind_active_vent(group,values)
        vent['heat_definition']=heat_definition_parameters(weapon,raw)
        owner=dict(tag=tag,sha256=source['source_sha256'],table_schema='80802BDF',groups=groups)
        curves={name:r['curve'] for name,r in rates.items()};curves['active_vent_seconds']=vent['curve']
        stats=compile_stats(item,dict(selected_group=group['hash'],owners=[owner]),curves)
        row=dict(inventory_hash=ident,name=weapon['name'],source_component=tag,source_sha256=source['source_sha256'],
            selected_group=group['hash'],rates=rates,active_vent=vent,source_perk_stats=stats,
            initial_plug_contributions=contributions,complete_heat_mechanism=False,runtime_installed=False,
            remaining=['native vent phase timing and delays','dynamic/balanced intrinsic modifiers','current full motion composition','actual weapon client validation'])
        (folder/'native_heat_parameters.json').write_text(json.dumps(row,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
        report['weapons'].append(row)
        if game_test_fixture:
            from perk_metadata import compile_metadata_pool
            pool,missing,_=compile_metadata_pool(item,[])
            if missing:raise ValueError('Missing source fixture perk registration')
            battery=next(s for s in item['sockets'] if any(p.get('category')=='batteries' for p in s['plugs']))
            initial=next((p for p in battery['plugs'] if p['hash']==battery['initial']),{'stats':[]})
            def contributions(plug):
                return {r['statTypeHash']:r['value'] for r in plug.get('stats',[]) if not r.get('isConditionallyActive',False)}
            variants=[]
            for plug in battery['plugs']:
                if plug.get('category')!='batteries':continue
                altered=dict(values)
                for key,value in contributions(initial).items():altered[key]=altered.get(key,0)-value
                for key,value in contributions(plug).items():altered[key]=altered.get(key,0)+value
                selected=bind(group,altered)
                variants.append(dict(perk='source_'+str(plug['hash']),heat=selected['heat_per_shot']['value'],cooling=selected['cooling_per_second']['value'],
                    active_vent_seconds=bind_active_vent(group,altered)['value']))
            heat_hashes={'3481294762','4006394725','4188031367'}
            heat_slots=[]
            for slot in stats['slots']:
                projection={key:{k:v for k,v in value.items() if k in heat_hashes} for key,value in slot['values'].items()}
                if any(projection.values()):heat_slots.append({**slot,'values':projection})
            heat_stats={**stats,'base':{k:v for k,v in stats['base'].items() if k in heat_hashes},
                'slots':heat_slots,'curves':{k:v for k,v in stats['curves'].items() if k in curves}}
            battery_hashes={p['hash'] for p in battery['plugs']}
            heat_pool={'source_perks':[{k:p[k] for k in ('id','name','inventory_hash','slot','type','params')}
                for p in pool['source_perks'] if p['inventory_hash'] in battery_hashes]}
            fixtures.append(dict(inventory_hash=ident,source_sha256=source['source_sha256'],stats=heat_stats,
                perk_pool=heat_pool,batteries=variants,initial_heat=rates['heat_per_shot']['value'],initial_cooling=rates['cooling_per_second']['value'],
                initial_active_vent_seconds=vent['value']))
        print(ident,weapon['name'],'heat/shot',rates['heat_per_shot']['value'],'cool/sec',rates['cooling_per_second']['value'])
    (root/'native_heat_parameters.json').write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    if game_test_fixture:
        path=Path(game_test_fixture);path.parent.mkdir(parents=True,exist_ok=True)
        path.write_text(json.dumps(dict(schema=1,actual_weapon_installation=False,weapon_source_fixtures=fixtures),ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    return report


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('root',type=Path)
    parser.add_argument('--game-test-fixture',type=Path)
    args=parser.parse_args();run(args.root,args.game_test_fixture)
