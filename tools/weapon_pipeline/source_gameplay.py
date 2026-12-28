"""Decode owned, named weapon translation tables and compile supported values.

Table and column IDs are serialized handles, not offsets. Unknown source
groups or rate overrides are reported instead of borrowing a class template.
Translation-table damage is converted with the user-approved rarity policy;
it is not presented as native PvE or PvP target-response arithmetic.
"""
import math
import struct
from pathlib import Path
from inspect_clips import array
from source_motion import read, write, component_body, content_group_inputs, sha
from source_named_fields import decode_class,component_type_pair

STATS = {
    'rate_of_fire_table': 4284893193, 'range_table': 1240592695,
    'damage_falloff_table': 1240592695, 'accuracy_table': 1240592695,
    'stability_table': 155624089, 'zoom_table': 3555269338,
    'magazine_table': 3871231066, 'inventory_table': 1931675084,
    'ready_table': 943549884, 'reload_table': 4188031367,
    'aim_assist_table': 1345609583, 'recoil_dir_table': 2715839340,
    'airborne_table': 2714457168,
}
DISPLAY_STATS = {4284893193:'rpm', 4043523819:'impact', 1240592695:'range',
    155624089:'stability', 3871231066:'magazine', 4188031367:'reload',
    943549884:'handling', 1345609583:'aim_assistance', 2715839340:'recoil_direction',
    2714457168:'airborne_effectiveness',3555269338:'zoom',2961396640:'charge_time_ms'}


def constant_layout(data):
    """Latest BScript static_stack<T,N> type arguments, not a weapon-ID map."""
    if len(data)<0x88 or struct.unpack_from('<Q',data)[0]!=len(data):
        raise ValueError('Invalid constant stack declaration')
    for at,expected in ((0x58,0x8080001D),(0x5c,0x80809EB0),(0x60,0x80800022),
                        (0x6c,0x8080001E),(0x70,1),(0x7c,0x80800050)):
        if struct.unpack_from('<I',data,at)[0]!=expected:
            raise ValueError('Unsupported constant stack type layout')
    element,capacity=struct.unpack_from('<2I',data,0x64)
    return dict(element=f'{element:08X}',capacity=capacity,
        array=f'{struct.unpack_from("<I",data,0x78)[0]:08X}',
        size=struct.unpack_from('<I',data,0x14)[0])


def decode_constants(data,body,definition,raw,group_count):
    field=definition['fields'].get('constants')
    if not field:return None
    if field['flags']==0x1c:
        # Some translators share one inline named constant structure across
        # all translation groups, instead of a static_stack of per-group rows.
        element=(raw/(field['schema']+'.bin')).read_bytes();decl=decode_class(element)
        width=decl['instance_size'];at=body+field['offset'];values={}
        if at<0 or at+width>len(data):raise ValueError('Inline constants outside owner')
        for name,f in decl['fields'].items():
            if f['schema']!='8080000F' or f['flags']!=0xb or not 0<=f['offset']<=width-4:
                raise ValueError('Unsupported inline constant field '+name)
            offset=at+f['offset'];value=struct.unpack_from('<f',data,offset)[0]
            if not math.isfinite(value):raise ValueError('Nonfinite constant '+name)
            values[name]=dict(value=value,offset=offset)
        return dict(element_type=field['schema'],declaration_sha256=sha(element),
            storage='shared_inline_structure',groups=[dict(values) for _ in range(group_count)])
    if field['flags']!=0x18:raise ValueError('Unknown inline constant owner')
    stack=(raw/(field['schema']+'.bin')).read_bytes();layout=constant_layout(stack)
    element=(raw/(layout['element']+'.bin')).read_bytes();decl=decode_class(element)
    arr=(raw/(layout['array']+'.bin')).read_bytes();width=decl['instance_size']
    if struct.unpack_from('<2I',arr,0x10)!=(int(layout['element'],16),layout['capacity']*width):
        raise ValueError('Constant array type disagrees with stack')
    if layout['size']!=4+layout['capacity']*width:raise ValueError('Invalid constant stack size')
    at=body+field['offset'];count=struct.unpack_from('<I',data,at)[0]
    if count!=group_count or count>layout['capacity'] or at+4+count*width>len(data):
        raise ValueError('Constant groups do not match table groups')
    groups=[]
    for i in range(count):
        values={}
        for name,f in decl['fields'].items():
            if f['schema']!='8080000F' or f['flags']!=0xb or f['offset']+4>width:
                raise ValueError('Unsupported constant field '+name)
            offset=at+4+i*width+f['offset'];value=struct.unpack_from('<f',data,offset)[0]
            if not math.isfinite(value):raise ValueError('Nonfinite constant '+name)
            values[name]=dict(value=value,offset=offset)
        groups.append(values)
    return dict(stack_type=field['schema'],element_type=layout['element'],array_type=layout['array'],
        declaration_sha256=sha(element),groups=groups)


def damage_owner(data,body,definition,tag):
    """Keep the weapon's native damage-label edge; it is not a target response."""
    field=definition['fields'].get('damage_labels_spec')
    if not field:return None
    if field['schema']!='80809785':raise ValueError('Unknown damage label owner')
    from source_damage_labels import decode_spec
    labels=decode_spec(data,body+field['offset'])
    result=dict(component=tag,owner_offset=body+field['offset'],
        labels=labels,
        source_sha256=sha(data),target_response_resolved=False)
    handler=definition['fields'].get('damage_propagate_in_handler_interface')
    if handler and handler['schema']=='80803F67':
        at=body+handler['offset'];relative,accessor=struct.unpack_from('<qI',data,at)
        if at+relative!=body:raise ValueError('Damage handler owner backlink mismatch')
        result['propagation_interface']=dict(offset=at,owner_backlink=body,accessor=f'{accessor:08X}')
    return result


def ensure_source(root,game,charm,powershell):
    """Fetch only referenced declaration dependencies before the package step."""
    import subprocess
    raw=Path(root)/'source/raw';source=raw.parent
    def fetch(tags,expected=0x80800000):
        missing=sorted(t for t in set(tags) if not (raw/(t+'.bin')).exists())
        if not missing:return
        request=source/'gameplay_requested.txt';request.write_text('\n'.join(missing)+'\n',encoding='ascii')
        subprocess.run([powershell,'-NoProfile','-File',str(Path(__file__).with_name('charm_bridge.ps1')),
            '-Action','tags','-TagList',str(request),'-OutputDirectory',str(source),
            '-GameDirectory',game,'-CharmDirectory',charm],check=True)
        for tag in missing:
            path=raw/(tag+'.bin')
            if not path.exists() or read(path.with_suffix('.json'))['metadata']['Reference']['Hash32']!=expected:
                raise ValueError('Missing gameplay type dependency '+tag)
    definitions=[];instances=[]
    for row in read(source/'components.json'):
        data=(raw/(row['hash']+'.bin')).read_bytes();_,schema=component_body(data)
        # 8080xxxx identifies native engine structures, not package type resources.
        if schema>>16!=0x8080:
            pair=component_type_pair(data,row['hash'])
            definitions.append(pair['definition']);instances.append(pair['instance'])
    fetch(definitions+instances)
    registries=[];accessors=[]
    for row in read(source/'components.json'):
        data=(raw/(row['hash']+'.bin')).read_bytes();body,schema=component_body(data)
        if f'{schema:08X}' not in definitions:continue
        c=decode_class((raw/f'{schema:08X}.bin').read_bytes())
        damage=damage_owner(data,body,c,row['hash'])
        if damage:
            registries.extend(x['registry'] for x in damage['labels'])
            if damage.get('propagation_interface'):accessors.append(damage['propagation_interface']['accessor'])
    fetch(registries,0x808097A2)
    fetch(accessors,0x80809B23)
    # Bow scalar channels target an embedded native owner, rather than the
    # enclosing BScript component. Export their declared accessors as well.
    from source_bow_native_inputs import declarations as bow_interfaces
    fetch([row['accessor'] for row in bow_interfaces(root)],0x80809B23)
    stacks=[];inline=[]
    for tag in definitions:
        c=decode_class((raw/(tag+'.bin')).read_bytes())
        if 'grouped_translation_tables' in c['fields'] and 'constants' in c['fields']:
            field=c['fields']['constants']
            if field['flags']==0x18:stacks.append(field['schema'])
            elif field['flags']==0x1c:inline.append(field['schema'])
            else:raise ValueError('Unknown constant storage declaration')
    fetch(stacks+inline)
    nested=[]
    for tag in stacks:
        layout=constant_layout((raw/(tag+'.bin')).read_bytes());nested.extend([layout['element'],layout['array']])
    fetch(nested)
    inventory=Path(root)/'api_inventory.json'
    if inventory.exists():
        from source_gameplay_plugs import ensure_source as ensure_plugs
        from source_gameplay_patterns import ensure_source as ensure_patterns
        ensure_patterns(root,read(inventory),game,charm,powershell)
        ensure_plugs(root,read(inventory),game,charm,powershell)


def burst_binding(values,constants,api_rate):
    count=values.get('shots_per_fire_column',{}).get('value',0)
    rate=constants.get('burst_rate_of_fire',{}).get('value',0)
    if not 1<count<=32 or int(count)!=count or rate<=0 or api_rate<=0:return None
    interval=1/rate
    gap=count*60/api_rate-(count-1)*interval
    if gap<interval-.00001 or abs(rate*60-round(rate*60))>.001:return None
    return dict(count=int(count),bpm=round(rate*60),min_interval=round(gap,6),continuous_shoot=False)


def typed_array(data, at, width, schema):
    rows = array(data, at, width)
    if rows and struct.unpack_from('<I', data, rows[0]-8)[0] != schema:
        raise ValueError(f'Unexpected gameplay array schema at {at:#x}')
    return rows


def investment(item):
    values = {s['statTypeHash']:s['value'] for s in item['investment_stats']
              if not s.get('isConditionallyActive',False)}
    additions=[]
    for socket in item.get('sockets',[]):
        initial=socket.get('initial')
        if not initial: continue
        plugs=[p for p in socket.get('plugs',[]) if isinstance(p,dict) and p['hash']==initial]
        if len(plugs)!=1: raise ValueError('Missing initial gameplay plug metadata')
        for s in plugs[0].get('stats',[]):
            if s.get('isConditionallyActive',False): continue
            key=s['statTypeHash'];values[key]=values.get(key,0)+s['value']
            additions.append(dict(socket=socket['index'],plug=initial,stat=key,value=s['value']))
    return values,additions


def interpolate(rows, minimum, maximum, value):
    if len(rows)<2 or maximum<=minimum: raise ValueError('Invalid translation domain')
    p=max(0,min(len(rows)-1,(value-minimum)/(maximum-minimum)*(len(rows)-1)))
    lo=int(p);hi=min(len(rows)-1,lo+1);t=p-lo
    return [a+(b-a)*t for a,b in zip(rows[lo],rows[hi])]


def decode_input_overrides(data, at):
    result=[];seen=set()
    for offset in typed_array(data,at,8,0x80802AD8):
        index,value=struct.unpack_from('<If',data,offset)
        if index in seen or not math.isfinite(value):
            raise ValueError('Invalid native investment input override')
        seen.add(index)
        result.append(dict(input_stat_index=index,value=value,offset=offset))
    return result


def decode_tables(data, body, definition):
    fields=definition['fields']
    grouped=fields['grouped_translation_tables'];groups=fields['groups']
    if grouped['schema']!='80802BD0' or groups['schema']!='80802AD1':
        raise ValueError('Unknown gameplay table owner layout')
    owners=typed_array(data,body+grouped['offset'],48,0x80802BDB)
    names=typed_array(data,body+groups['offset'],40,0x80802AD6)
    if len(owners)!=len(names): raise ValueError('Gameplay group count mismatch')
    tables={};columns={}
    for name,f in fields.items():
        if f['schema']!='80800007' or f['flags']!=1:continue
        value=struct.unpack_from('<i',data,body+f['offset'])[0]
        if name.endswith('_table'):
            index=(value+0x2400)//32
            if value+0x2400 != index*32 or index<0:raise ValueError('Unknown table handle')
            tables[index]=name
        elif name.endswith('_column'):
            index=value+0x400
            if index>=0:columns[(index//32,index%32)]=name
    result=[]
    for group,name_at in zip(owners,names):
        decoded=[]
        for index,at in enumerate(typed_array(data,group,56,0x80802BDF)):
            cols=typed_array(data,at,16,0x80802BE5)
            rows=[]
            for row in typed_array(data,at+16,16,0x80809F07):
                entries=typed_array(data,row,4,0x8080000F)
                if len(entries)!=len(cols):raise ValueError('Translation row width mismatch')
                values=[struct.unpack_from('<f',data,x)[0] for x in entries]
                if not all(math.isfinite(x) for x in values):raise ValueError('Nonfinite translation value')
                rows.append(values)
            stat,unknown,minimum,maximum,mode,reserved=struct.unpack_from('<2I2f2I',data,at+32)
            if mode!=1 or unknown or reserved:raise ValueError('Unsupported table interpolation mode')
            decoded.append(dict(name=tables.get(index),index=index,offset=at,input_stat_index=stat,
                minimum=minimum,maximum=maximum,interpolation='linear',
                columns=[columns.get((index,c)) for c in range(len(cols))],rows=rows))
        from source_translation_program import decode as decode_program
        result.append(dict(hash=f'{struct.unpack_from("<I",data,name_at+16)[0]:08X}',
            offset=name_at,tables=decoded,program=decode_program(data,group,decoded),
            input_overrides=decode_input_overrides(data,name_at)))
    return result


def decode_channel_bindings(data, body, definition, groups):
    """Resolve named BScript channels through the serialized column handles.

    Newer translators expose channels instead of *_column members. Keep their
    actual names and row values; a channel name is not an investment-stat ID or
    a licence to guess the stat which drives an unnamed table.
    """
    fields=definition['fields'];field=fields.get('channels')
    if field is None:return []
    if field['schema']!='80802AD2' or field['flags']!=0x10019:
        raise ValueError('Unknown translation channel owner')
    names={}
    for name,member in fields.items():
        if member['schema']!='80800070' or member['flags']!=0x14:continue
        offset=body+member['offset']
        if offset<0 or offset+4>len(data):raise ValueError('Channel member outside owner')
        key=struct.unpack_from('<I',data,offset)[0]
        names.setdefault(key,[]).append(dict(name=name,member_offset=offset))
    bindings=[];seen=set()
    for offset in typed_array(data,body+field['offset'],12,0x80802BD1):
        key,handle,reserved=struct.unpack_from('<IiI',data,offset)
        if key in seen:raise ValueError('Duplicate translation channel binding')
        seen.add(key)
        if reserved:raise ValueError('Unsupported translation channel flags')
        index=handle+0x400
        if not 0<=index<0x400:raise ValueError('Translation channel is not a column handle')
        table_index,column_index=divmod(index,32);values=[]
        for group in groups:
            table=next((t for t in group['tables'] if t['index']==table_index),None)
            if table is None or not 0<=column_index<len(table['columns']):
                raise ValueError('Translation channel references missing table/column')
            samples=[row[column_index] for row in table['rows']]
            if not samples:raise ValueError('Translation channel has no source samples')
            values.append(dict(group=group['hash'],table_offset=table['offset'],
                table_name=table['name'],input_stat_index=table['input_stat_index'],
                minimum=table['minimum'],maximum=table['maximum'],samples=samples,
                constant_value=samples[0] if all(v==samples[0] for v in samples) else None))
        bindings.append(dict(hash=f'{key:08X}',offset=offset,handle=handle,
            table_index=table_index,column_index=column_index,
            members=names.get(key,[]),groups=values))
    return bindings


def evaluate_channels(owner, group, investment_values):
    """Evaluate owned channels only when their inputs have source evidence.

    Native input indices are an engine-format ABI, not weapon templates.
    The explicit latest layout can use the declaration-backed index registry;
    unknown layouts still require an owned named table. All curve samples and
    investment values remain those of this weapon.
    Constant columns do not require an investment input at all.
    """
    from source_translation_inputs import input_bindings
    inputs = {}
    if owner.get('table_schema')=='80802BDF':
        for key,binding in input_bindings(owner['table_schema']).items():
            inputs[key]=dict(stat_hash=binding['stat_hash'],declarations=[],
                native_layout=owner['table_schema'],schema_evidence=binding['evidence'],
                native_factory=binding.get('native_factory'),current_native_factory=binding.get('current_native_factory'))
    overrides = {}
    for scope, entries in [('owner',owner.get('input_overrides',[])),
                           ('group',group.get('input_overrides',[]))]:
        for entry in entries:
            index=entry['input_stat_index']
            overrides.setdefault(index,[]).append(dict(scope=scope,**entry))
    for table in group['tables']:
        stat = STATS.get(table['name'])
        if stat is None:
            continue
        index = table['input_stat_index']
        previous = inputs.get(index)
        # A table's output name is not its input stat (rocket accuracy is
        # blast radius). For this ABI only the verified input registry binds it.
        if owner.get('table_schema')=='80802BDF':
            if previous:previous['declarations'].append(dict(table=table['name'],offset=table['offset']))
            continue
        if previous and previous['stat_hash'] != stat:
            raise ValueError('Conflicting owned translation input declarations')
        binding = inputs.setdefault(index, dict(stat_hash=stat, declarations=[]))
        binding['declarations'].append(dict(table=table['name'], offset=table['offset']))

    result = []
    for channel in owner.get('channel_bindings', []):
        matches = [g for g in channel['groups'] if g['group'] == group['hash']]
        if len(matches) != 1:
            raise ValueError('Ambiguous selected channel group')
        selected = matches[0]
        row = dict(component=owner['tag'], source_sha256=owner['sha256'],
            group=group['hash'], channel=channel['hash'],
            members=channel['members'], binding_offset=channel['offset'],
            table_index=channel['table_index'], column_index=channel['column_index'],
            table_offset=selected['table_offset'],
            input_stat_index=selected['input_stat_index'], value=None)
        samples = selected['samples']
        if not samples or not all(math.isfinite(v) for v in samples):
            raise ValueError('Invalid channel samples')
        # Recompute rather than trusting a cached constant_value annotation.
        if all(v == samples[0] for v in samples):
            row.update(status='constant', value=samples[0])
        else:
            binding = inputs.get(selected['input_stat_index'])
            override=overrides.get(selected['input_stat_index'],[])
            if override and len({r['value'] for r in override}) != 1:
                # Precedence between conflicting scopes needs the native consumer.
                row.update(status='conflicting_native_overrides',input_overrides=override)
            elif override:
                value=override[0]['value']
                row.update(status='evaluated_native_override',input=value,
                    input_overrides=override,value=interpolate([[v] for v in samples],
                        selected['minimum'],selected['maximum'],value)[0])
            elif binding is None:
                row['status'] = 'unresolved_input_stat'
            elif binding['stat_hash'] not in investment_values:
                row.update(status='missing_investment_value', input_binding=binding)
            else:
                value = investment_values[binding['stat_hash']]
                if not math.isfinite(value):
                    raise ValueError('Nonfinite channel investment input')
                interpolated = interpolate([[v] for v in samples],
                    selected['minimum'], selected['maximum'], value)[0]
                row.update(status='evaluated', value=interpolated,
                    input=value, input_binding=binding)
        result.append(row)
    return result


def inspect(root,item,*,recoil_only=False):
    root=Path(root);source=root/'source';raw=source/'raw';owners=[];missing=[];damage_owners=[];heat_owners=[]
    for row in read(source/'components.json'):
        p=raw/f"{row['hash']}.bin"
        if not p.exists():continue
        data=p.read_bytes()
        try:body,schema=component_body(data)
        except ValueError:continue
        definition=raw/f'{schema:08X}.bin'
        if not definition.exists():
            missing.append(f'{schema:08X}');continue
        try:c=decode_class(definition.read_bytes())
        except ValueError:continue
        heat=c['fields'].get('heat')
        if heat:
            reloader=c['fields'].get('reloader')
            if heat['schema']!='80802BB8' or not reloader or reloader['schema']!='8080AE86':
                raise ValueError('Unrecognized owned heat/reloader declaration')
            heat_owners.append(dict(component=row['hash'],source_sha256=sha(data),
                definition=f'{schema:08X}',definition_sha256=sha(definition.read_bytes()),
                heat_schema=heat['schema'],reloader_schema=reloader['schema'],
                heat_offset=body+heat['offset'],reloader_offset=body+reloader['offset']))
        damage=damage_owner(data,body,c,row['hash'])
        if damage:
            compiled=c['fields'].get('damage_labels')
            if compiled:
                if compiled['schema']!='80809781':raise ValueError('Unknown compiled damage labels')
                from source_damage_labels import verify_compiled
                damage['compiled_labels']=verify_compiled(data,body+compiled['offset'],damage['labels'],raw)
            handler=damage.get('propagation_interface')
            if handler:
                accessor=raw/(handler['accessor']+'.bin')
                if accessor.exists():
                    from source_named_fields import decode_interface_accessor
                    descriptor=accessor.read_bytes()
                    handler['descriptor']=dict(**decode_interface_accessor(descriptor),source_sha256=sha(descriptor))
                else:handler['descriptor_status']='not_extracted'
            damage_owners.append(damage)
        if 'grouped_translation_tables' not in c['fields']:continue
        groups=decode_tables(data,body,c)
        owner=dict(tag=row['hash'],definition=f'{schema:08X}',sha256=sha(data),table_schema='80802BDF',
            class_name=c['name'],groups=groups)
        from source_reload_outputs import owner_interface
        try:owner['reload_interface']=owner_interface(data,body,c,row['hash'],raw)
        except (KeyError,FileNotFoundError,ValueError) as error:owner['reload_interface_error']=str(error)
        override=c['fields'].get('override_investment_stats')
        if override:
            if override['schema']!='80802AD7' or override['flags']!=0x10019:
                raise ValueError('Unsupported investment override owner')
            owner['input_overrides']=decode_input_overrides(data,body+override['offset'])
        owner['channel_bindings']=decode_channel_bindings(data,body,c,groups)
        try:owner['constants']=decode_constants(data,body,c,raw,len(groups))
        except (FileNotFoundError,ValueError) as error:owner['constants_error']=str(error)
        owners.append(owner)
    inv,plugs=investment(item)
    catalog=read(source/'catalog.json')['items'][0]
    content=content_group_inputs(source,catalog)
    from source_gameplay_patterns import inspect as inspect_pattern
    pattern=inspect_pattern(root,item,catalog)
    token=pattern.get('translation_group')
    candidates=[(owner,g) for owner in owners for g in owner['groups'] if g['hash']==token]
    report=dict(schema=1,inventory_hash=item['hash'],owners=owners,heat_owners=heat_owners,content_group=content,
        group_binding=pattern,
        investment_values=inv,initial_plug_contributions=plugs,missing_definitions=missing,
        damage_binding=dict(status='native_decode_not_required',runtime_installed=False,weapon_owners=damage_owners,
            mc_conversion_policy='rarity_damage_v1',
            missing=['target response/PvE-PvP branch','intrinsic damage overrides',
                     'activity/power scaling']),values={},blockers=[])
    from source_gameplay_plugs import inspect as inspect_plugs
    report['native_plugs']=inspect_plugs(root,item)
    if len(candidates)!=1:
        report['blockers'].append('Missing or ambiguous inventory-pattern translation table')
        from source_charge_trigger import inspect as inspect_charge
        report['charge_trigger']=inspect_charge(item,report)
        return report
    owner,group=candidates[0];report['selected_group']=group['hash']
    if recoil_only:return report
    report['selected_program']=dict(component=owner['tag'],source_sha256=owner['sha256'],
        group=group['hash'],**group['program'])
    report['channel_evaluation']=evaluate_channels(owner,group,inv)
    from source_translation_program import copied_barrel_columns
    report['barrel_assignments']=copied_barrel_columns(
        report['selected_program'],group['tables'],report['channel_evaluation'])
    report['unresolved_channel_inputs']=[r for r in report['channel_evaluation']
        if r['status'] in ('unresolved_input_stat','missing_investment_value','conflicting_native_overrides')]
    report['selected_channels']=[dict(component=owner['tag'],
        **{k:v for k,v in channel.items() if k!='groups'},
        **next(g for g in channel['groups'] if g['group']==group['hash']))
        for channel in owner.get('channel_bindings',[])]
    constants=owner.get('constants')
    selected_constants=constants['groups'][owner['groups'].index(group)] if constants else {}
    report['selected_constants']=selected_constants
    for table in group['tables']:
        from source_translation_inputs import input_binding
        binding=input_binding(table['input_stat_index'],owner.get('table_schema'))
        key=binding['stat_hash'] if binding else (STATS.get(table['name']) if owner.get('table_schema')!='80802BDF' else None)
        if key not in inv:continue
        values=interpolate(table['rows'],table['minimum'],table['maximum'],inv[key])
        for column,value in zip(table['columns'],values):
            if column:report['values'][column]=dict(value=value,component=owner['tag'],
                table=table['name'],table_offset=table['offset'],stat_hash=key,input=inv[key])
    # Source member names identify these channels even when column debug names
    # were stripped. Their own typed handle supplies the table and column.
    aliases={'standard_rof_channel':'rate_of_fire_column',
             'standard_burst_count_channel':'shots_per_fire_column'}
    for channel in report['channel_evaluation']:
        if channel['value'] is None:continue
        for member in channel['members']:
            column=aliases.get(member['name'])
            if not column:continue
            existing=report['values'].get(column)
            if existing and not math.isclose(existing['value'],channel['value'],rel_tol=1e-6):
                raise ValueError('Named table/channel value disagreement')
            report['values'].setdefault(column,dict(value=channel['value'],source_channel=channel))
    if item.get('type')==7:
        from source_shot_pattern import bind_damage
        bind_damage(root,report)
    v=report['values'];rate=v.get('rate_of_fire_column',{}).get('value',0)
    count=v.get('shots_per_fire_column',{}).get('value',0)
    api_rate=next((s['value'] for s in item['stats'] if s['hash']==4284893193),0)
    burst=burst_binding(v,selected_constants,api_rate)
    from source_translation_program import copied_single_fire_channels
    from weapon_capabilities import PRIMARY_TYPES, SPECIAL_PROJECTILE_TYPES, HEAVY_PROJECTILE_TYPES
    capability=(PRIMARY_TYPES | SPECIAL_PROJECTILE_TYPES | HEAVY_PROJECTILE_TYPES).get(item.get('type'))
    direct=copied_single_fire_channels(report['selected_program'],report['channel_evaluation'],
        allow_zero_count=bool(capability and capability[1]=='auto'))
    if direct:report['direct_fire_channels']=direct
    barrel=report.get('barrel_assignments',{});assignments=barrel.get('assignments',{})
    rocket_volley=None
    if item.get('type')==10 and all(assignments.get(k,{}).get('status')=='final_unconditional_literal_copy' for k in ('rate','count')):
        shots=assignments['count']['value'];cadence=assignments['rate']['value']
        if shots>1:
            rocket_volley=dict(schema=1,projectile_count=int(shots),interval_ms=1000/cadence,
                source={k:v for k,v in barrel.items() if k not in ('runtime_installed',)},
                ammo_policy='one reserve round per complete authored volley',
                damage_policy='configured damage applies to each authored rocket',
                cycle_timing_source='API displayed RPM retained; native burst recovery consumer unresolved',
                native_tracking_consumer_decoded=False)
            report['rocket_volley']=rocket_volley
    if burst:
        report['burst_binding']=dict(data=burst,provenance='native shots_per_fire + native burst_rate_of_fire + API displayed RPM',
            cycle_seconds=count*60/api_rate,
            repeat_policy='MC press edge; native hold-repeat consumer remains unresolved',
            native_cycle_equation_verified=False)
    # A differing display rate can reveal an additional trigger override.
    # Do not replace the authored group with one that merely fits the API rate.
    if not burst and not direct and not rocket_volley and (count!=1 or rate<=0 or abs(rate*60-api_rate)>max(2,api_rate*.02)):
        report['blockers'].append('Intrinsic group override or burst cadence requires additional source binding')
    final_count=assignments.get('count',{}).get('value',count)
    report['single_shot_table_ready']=final_count==1 and not report['blockers']
    # Trigger multiplicity does not invalidate the same owner's reload, ADS,
    # handling and spread tables once that trigger has a supported binding.
    report['supported_fire_table_ready']=not report['blockers'] and bool(
        direct or burst or rocket_volley or report['single_shot_table_ready'])
    from source_charge_trigger import inspect as inspect_charge
    report['charge_trigger']=inspect_charge(item,report)
    return report


def apply(root,item,data):
    report=inspect(root,item)
    # Actual displayed stats remain separate from raw 0..100 investment inputs.
    data['source_stats'].update({DISPLAY_STATS[s['hash']]:s['value'] for s in item['stats']
        if s['hash'] in DISPLAY_STATS})
    inv=report['investment_values']
    if 3555269338 in inv:data['source_stats']['zoom']=inv[3555269338]
    for name,key in [('range',1240592695),('stability',155624089),('handling',943549884),
                     ('reload',4188031367),('aim_assistance',1345609583),('recoil_direction',2715839340)]:
        if key in inv:data['source_stats'][name]=max(0,min(100,inv[key]))
    installed=[]
    if report.get('rocket_volley'):
        data['source_rocket_volley']=report['rocket_volley']
        installed.append('source_rocket_volley')
        from source_rocket_tracking import apply as apply_rocket_tracking
        tracking=apply_rocket_tracking(root,item,data)
        if tracking:
            report['rocket_tracking']=tracking
            installed.append('source_rocket_tracking')
    if report.get('direct_fire_channels'):
        data['rpm']=max(1,round(report['direct_fire_channels']['shots_per_second']*60))
        data['source_stats']['rpm']=data['rpm']
        installed.append('rpm')
    if report.get('burst_binding'):
        data['fire_mode']=['burst'];data['burst_data']=report['burst_binding']['data']
        installed.extend(['fire_mode','burst_data'])
    from source_trigger_mode import apply as apply_trigger_mode
    trigger = apply_trigger_mode(item, data)
    if trigger:
        report['trigger_binding'] = data.get('source_trigger_binding')
        installed.append('fire_mode')
    supported_tables=report.get('supported_fire_table_ready',
        bool(report.get('single_shot_table_ready') or report.get('burst_binding')))
    # The selected owner's named reload table is independent of barrel repeat
    # support. A fire-mode blocker must not discard already decoded durations.
    v={k:r['value'] for k,r in report['values'].items()}
    durations={kind:v.get(column) for kind,column in
        [('empty','reload_empty_duration_column'),('tactical','reload_duration_column')]}
    from source_reload_outputs import resolve as resolve_reload_outputs, per_round
    reload_outputs=None
    if any(t is None for t in durations.values()):
        reload_outputs=resolve_reload_outputs(report)
        if reload_outputs:
            durations=reload_outputs['seconds']
            report['reload_output_binding']=dict(seconds=durations,
                output_bindings=reload_outputs['output_bindings'],interface=reload_outputs['interface'],
                output_declarations=reload_outputs['output_declarations'],per_round=per_round(report))
    if (not data.get('segmented_reload') and data.get('reload',{}).get('type')=='magazine'
            and not per_round(report)
            and all(isinstance(t,(int,float)) and math.isfinite(t) and .05<=t<=30 for t in durations.values())):
        durations={k:round(v,4) for k,v in durations.items()}
        data['reload']['feed']=dict(durations);data['reload']['cooldown']=dict(durations)
        installed.append('reload.feed/cooldown')
        report['reload_binding']=dict(seconds=durations,
            timing_source=('final ordered original reload output; independent named declarations; initial investment inputs'
                           if reload_outputs else 'selected native reload table; initial investment inputs'),
            mc_adapter='original table completion with server tick quantization; separate full original clip and audio tail at the same instance speed; accepted actions may cancel completed tail',
            native_feed_event_verified=False)
    if supported_tables:
        v={k:r['value'] for k,r in report['values'].items()}
        for name,column in [('aim_time','ads_duration_column'),('draw_time','ready_duration_column'),
                            ('put_away_time','put_away_duration_column')]:
            if column in v:data[name]=round(v[column],4);installed.append(name)
        if 'initial_error_column' in v:
            degrees=math.degrees(v['initial_error_column'])
            data['inaccuracy'].update(stand=round(degrees,4),sneak=round(degrees,4),lie=round(degrees,4))
            # Movement bloom and ADS error equations need their consumers, not guessed multiplication.
            installed.append('inaccuracy.stand/sneak/lie')
    report['installed_fields']=installed
    from source_perk_stats import compile_stats
    stats = compile_stats(item, report)
    if stats:
        data['source_perk_stats'] = stats
        installed.append('source_perk_stats')
    # Handling outputs do not depend on whether the barrel's repeat policy is
    # supported. Resolve the final owned writes, including anonymous columns.
    from source_action_timing import apply as apply_action_timing
    action_timing=apply_action_timing(report,data,item)
    if action_timing and action_timing['actions']:
        report['action_timing']=action_timing
        installed.extend(field for action,field in [('aim','aim_time'),('draw','draw_time'),('put_away','put_away_time')]
                         if action in action_timing['actions'] and field not in installed)
        installed.append('source_action_timing')
    from source_recoil import apply as apply_recoil
    report['recoil_binding'] = apply_recoil(report, data, item, root=root)
    if report['recoil_binding']['status'] == 'installed':installed.append('source_recoil')
    from source_reload_timing import compile_timing
    timing = compile_timing(item, report, root=root)
    if timing:
        data['source_reload_timing'] = timing
        installed.append('source_reload_timing')
        if timing.get('completion') and report.get('reload_binding'):
            report['reload_binding'].update(
                completion=timing['completion'],
                mc_adapter='owned original content feed and blocking deadlines quantized separately; untouched full source clip and audio retimed by full clip / evaluated D; completed visual tail remains interruptible',
                native_feed_event_verified=True)
    else:
        data.pop('source_reload_timing', None)
    from rarity_damage import apply as apply_rarity_damage
    conversion=apply_rarity_damage(report,item,data)
    report['damage_conversion']=conversion
    if conversion['installed']:
        installed.append('bullet.damage')
        if 'converted_blast_damage' in conversion:installed.append('bullet.explosion.damage')
        if conversion['precision_source']=='native_scalar':installed.append('bullet.extra_damage.head_shot_multiplier')
    from source_spin_up import apply as apply_spin_up
    spin_up=apply_spin_up(item,data)
    if spin_up:
        report['spin_up']=spin_up
        installed.extend(['spin_up','rpm'])
    report['complete_conversion']=False
    report['remaining']= ([] if conversion['installed'] else ['Source damage base for rarity conversion']) + [
        'Intrinsic trigger/group overrides and native repeat policy',
        'Runtime movement/ADS bloom, recoil and falloff consumers'] + (
        [] if timing and timing.get('completion') else ['Native reload feed-event timing'])
    data['source_gameplay']=dict(table_component=report['owners'][0]['tag'] if report['owners'] else None,
        selected_group=report.get('selected_group'),group_binding=report.get('group_binding'),installed_fields=installed,
        damage_binding=report['damage_binding'],damage_conversion=conversion,
        damage_provenance='user_rarity_policy_on_native_base' if conversion['installed'] else 'temporary_mc_values_not_native_pve',
        complete=False,blockers=report['blockers'])
    write(Path(root)/'converted/source_gameplay.json',report)
    return report


if __name__=='__main__':
    import argparse
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('root',type=Path)
    for key in ('game','charm','powershell'):parser.add_argument('--'+key,required=True)
    args=parser.parse_args();ensure_source(args.root,args.game,args.charm,args.powershell)
    print('SOURCE_GAMEPLAY_TYPES_READY')
