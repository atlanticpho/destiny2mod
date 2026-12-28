"""Audit owned current-build heat tables without guessing their input stat ABI.

This is source evidence, not a weapon converter or executable heat profile.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
from source_named_fields import component_type_pair, decode_class
from source_gameplay import decode_tables
from source_gameplay_patterns import decode as decode_pattern
from source_translation_inputs import input_binding


def sha(data):
    return hashlib.sha256(data).hexdigest()


def inspect(root):
    roster=json.loads((_project_path(root/'roster.json')).read_text(encoding='utf-8'))
    manifest=json.loads((_project_path(root/'patterns/manifest.json')).read_text(encoding='utf-8'))
    table=manifest['pattern_table']
    raw=(_project_path(root/'patterns/raw'/(table['tag']+'.bin'))).read_bytes()
    if sha(raw)!=table['sha256'].lower():raise ValueError('Pattern table SHA mismatch')
    report={'schema':1,'native_parameters_ready':False,'converted':False,'installed':False,
            'pattern_table':table,'weapons':[]}
    for item in roster['weapons']:
        ident=item['inventory_hash'];folder=_project_path(root/'gameplay'/str(ident))
        components=json.loads((folder/'gameplay_components.json').read_text(encoding='utf-8'))
        binding=next(w for w in manifest['weapons'] if w['inventory_hash']==ident)
        inventory=(_project_path(root/'patterns/raw'/(binding['inventory_tag']+'.bin'))).read_bytes()
        if sha(inventory)!=binding['inventory_sha256'].lower():raise ValueError('Inventory SHA mismatch')
        if components['inventory_tag']!=binding['inventory_tag']:raise ValueError('Inventory owner mismatch')
        pattern=decode_pattern(raw,binding['pattern_global_id'],binding['content_group'])
        row={'inventory_hash':ident,'name':item['name'],'exotic':item['exotic'],
             'pattern':pattern,'classes':[],'owned_heat_tables':[],
             'unresolved_input_slots':[],'native_parameters_ready':False}
        for component in components['components']:
            if not component.get('runtime_schema'):continue
            source=(folder/'raw'/(component['hash']+'.bin')).read_bytes()
            pair=component_type_pair(source,component['hash'])
            if pair['definition']!=component['schema'] or pair['instance']!=component['runtime_schema']:
                raise ValueError('Type pair mismatch')
            definition_raw=(folder/'raw'/(pair['definition']+'.bin')).read_bytes()
            definition=decode_class(definition_raw)
            row['classes'].append({'component':component['hash'],'source_sha256':sha(source),
                'definition':pair['definition'],'definition_sha256':sha(definition_raw),
                'name':definition['name'],'heat_members':[f for n,f in definition['fields'].items()
                    if any(word in n.lower() for word in ('heat','vent','cool'))]})
            if 'grouped_translation_tables' not in definition['fields']:continue
            groups=decode_tables(source,pair['body_offset'],definition)
            selected=[g for g in groups if g['hash']==pattern['translation_group']]
            if len(selected)!=1:raise ValueError(f'Unique owned stat group missing: {ident}')
            group=selected[0]
            heat_tables=[t for t in group['tables'] if t['name'] in ('heat_table','cooling_table','reload_table')]
            for t in heat_tables:
                t['input_binding']=input_binding(t['input_stat_index'])
                t['constant_columns']={name:t['rows'][0][column] for column,name in enumerate(t['columns'])
                    if name is not None and t['rows'] and all(r[column]==t['rows'][0][column] for r in t['rows'])}
                if t['input_binding'] is None:row['unresolved_input_slots'].append(t['input_stat_index'])
            row['owned_heat_tables'].append({'component':component['hash'],'source_sha256':sha(source),
                'definition':pair['definition'],'definition_sha256':sha(definition_raw),
                'selected_group':group['hash'],'input_overrides':group['input_overrides'],'tables':heat_tables})
        row['unresolved_input_slots']=sorted(set(row['unresolved_input_slots']))
        row['heat_profile_required']=any(t['name']=='heat_table' for owner in row['owned_heat_tables'] for t in owner['tables'])
        row['remaining']=['Complete PIPE-02 current whole-clip conversion before full weapon import']
        if row['heat_profile_required']:
            if row['unresolved_input_slots']:
                row['remaining'].append('Bind unresolved current-build heat/cooling input ABI')
            row['remaining']+=['Decode native heat/reloader timing and archetype trait modifiers',
                'Decode battery and rolled perk modifiers; do not treat displayed ratings as percentages']
        if item['exotic']:row['remaining'].append('Bind this exotic gameplay, effects and animation dispatch')
        report['weapons'].append(row)
    return report


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('root',type=Path)
    args=parser.parse_args();report=inspect(args.root)
    out=args.root/'native_heat_audit.json'
    out.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    for w in report['weapons']:
        print(w['inventory_hash'],w['name'],'translation owners',len(w['owned_heat_tables']),
              'unresolved inputs',w['unresolved_input_slots'])
    print(out)
