"""Reaudit only an archived unbound inventory; stage reload-only deltas.

Never searches all package files, mutates the workbench, or turns clip length
into gameplay duration. The installer is a separate explicit operation.
"""
import argparse
import copy
from pathlib import Path
from source_motion import read, write
from source_gameplay import inspect
from source_reload_outputs import resolve, declarations, per_round
from source_reload_timing import compile_timing


def audit(repo, workbench, inventory, output):
    repo,workbench,inventory,output=map(Path,(repo,workbench,inventory,output))
    selected=[int(r['weapon']) for r in read(inventory) if not r['table_bound']]
    if len(selected)!=21 or len(set(selected))!=21:
        raise ValueError('Expected the bounded original 21-entry unbound inventory')
    output.mkdir(parents=True,exist_ok=True);rows=[];proof=declarations()
    write(output/'independent-reload-output-declarations.json',proof)
    for ident in selected:
        latest=workbench/str(ident)/'latest.json'
        root=Path(read(latest)['root']) if latest.exists() else workbench/str(ident)/'runs'/f'latest_20261006_{ident}'
        item=read(root/'api_inventory.json')
        if item['hash']!=ident:raise ValueError('Owned inventory identity mismatch')
        report=inspect(root,item);binding=resolve(report)
        if binding is None:raise ValueError('Original output proof missing: '+str(ident))
        # inspect freshly decodes each owned raw resource and its declaration.
        write(output/f'{ident}-source-inspected.json',report)
        stage=per_round(report);owner=binding['owner'];seconds=binding['seconds']
        row=dict(inventory_hash=ident,name=item['name'],root=str(root),type=item['type'],
            component=owner['tag'],sha256=owner['sha256'],group=report['selected_group'],
            class_name=owner['class_name'],reload_interface=binding['interface'],
            original_seconds=seconds,output_bindings=binding['output_bindings'],
            per_round=stage,rounds_reload_at_a_time=report.get('selected_constants',{}).get('rounds_reload_at_a_time'),
            safe_whole_reload=not stage,original_table_name=binding['table']['name'],
            initial_investment=report['investment_values'][4188031367])
        rows.append(row)
        if stage:continue
        data_path=repo/f'src/main/resources/data/destiny2_gunpack/data/guns/weapon_{ident}_data.json'
        data=read(data_path)
        if data.get('segmented_reload') or data.get('reload',{}).get('type')!='magazine':
            raise ValueError('Current adapter is not a whole magazine reload: '+str(ident))
        previous_path=root/'converted/source_gameplay.json'
        previous=read(previous_path) if previous_path.exists() else report
        staged_report=copy.deepcopy(previous)
        for field in ('owners','investment_values','selected_constants','selected_group'):
            staged_report[field]=copy.deepcopy(report[field])
        fields=staged_report.setdefault('installed_fields',list(data.get('source_gameplay',{}).get('installed_fields',[])))
        for field in ('reload.feed/cooldown','source_reload_timing'):
            if field not in fields:fields.append(field)
        durations={k:round(v,4) for k,v in seconds.items()}
        staged_report['reload_binding']=dict(seconds=durations,
            timing_source=('selected native reload table; initial investment inputs' if binding['table']['name']=='reload_table'
                else 'final ordered original reload output; independent named declarations; initial investment inputs'),
            mc_adapter='original table completion with server tick quantization; separate full original clip and audio tail at the same instance speed; accepted actions may cancel completed tail',
            native_feed_event_verified=False)
        if binding['table']['name'] is None:
            staged_report['reload_output_binding']=dict(seconds=seconds,output_bindings=binding['output_bindings'],
                interface=binding['interface'],output_declarations=binding['output_declarations'],per_round=False)
        profile=compile_timing(item,staged_report)
        if profile is None:raise ValueError('Original profile failed closed: '+str(ident))
        data['reload']['feed']=dict(durations);data['reload']['cooldown']=dict(durations)
        data['source_reload_timing']=profile
        fields=data.setdefault('source_gameplay',{}).setdefault('installed_fields',[])
        for field in ('reload.feed/cooldown','source_reload_timing'):
            if field not in fields:fields.append(field)
        write(output/f'{ident}-source_gameplay.json',staged_report)
        write(output/f'{ident}-source_reload_timing.json',profile)
        write(output/f'{ident}-staged-gun.json',data)
    result=dict(schema=1,source_inventory=str(inventory),weapons=rows,
        independent_declarations=proof,safe_whole_reload=sum(r['safe_whole_reload'] for r in rows),
        per_round=sum(r['per_round'] for r in rows),native_ammo_feed_callback_verified=False)
    write(output/'audit.json',result);write(output/'terminal-reload-output-audit.json',result)
    return result


if __name__=='__main__':
    import json
    p=argparse.ArgumentParser(description=__doc__)
    for field in ('repo','workbench','inventory','output'):p.add_argument('--'+field,required=True)
    a=p.parse_args();result=audit(a.repo,a.workbench,a.inventory,a.output)
    print(json.dumps(dict(audited=len(result['weapons']),safe_whole_reload=result['safe_whole_reload'],
                          per_round=result['per_round'],output=a.output)))
