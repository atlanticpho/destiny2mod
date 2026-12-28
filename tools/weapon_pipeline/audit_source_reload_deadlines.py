"""Read-only audit of owned gameplay reload tables and independent raw clips.

Named table seconds and independently declared final reload outputs are gameplay
durations. No clip event is relabelled as an ammo-feed callback and no missing
table is replaced by a clip percentage.
"""
import argparse
import hashlib
import json
from pathlib import Path
from inspect_clips import inspect
from source_gameplay import decode_tables, inspect as inspect_gameplay
from source_motion import component_body, read, write
from source_named_fields import decode_class
from source_reload_timing import COLUMNS


def audit(repo, workbench, output, expected_weapons=None):
    repo, workbench = Path(repo), Path(workbench)
    rows = []
    for path in sorted((repo/'src/main/resources/data/destiny2_gunpack/data/guns').glob('*_data.json')):
        data = read(path)
        timing = data.get('source_reload_timing')
        if not timing:
            continue
        if data.get('segmented_reload') is not None or data.get('reload',{}).get('type') != 'magazine':
            raise ValueError('Owned table is not eligible for the ordinary magazine clock: '+path.name)
        source = timing['source']; inventory = data['source_inventory_hash']
        if source['inventory_hash'] != inventory or source['stat_hash'] != 4188031367:
            raise ValueError('Foreign reload table')
        asset = repo/'src/main/resources/assets/destiny2_gunpack/data/guns'/path.name
        if read(asset).get('source_reload_timing') != timing:
            raise ValueError('Assets/data timing mismatch')
        runs = sorted((workbench/str(inventory)/'runs').glob('*'))
        owners = [r/'source/raw'/f"{source['component']}.bin" for r in runs]
        owners = [p for p in owners if p.is_file() and hashlib.sha256(p.read_bytes()).hexdigest() == source['sha256']]
        if source.get('binding') == 'final_ordered_original_reload_output':
            interface = source.get('reload_interface', {})
            # Multiple extraction runs can retain identical owner bytes while
            # only one contains the original instance declaration. Select the
            # complete byte domain, then independently decode its semantics.
            owners = [p for p in owners if all(
                p.with_name(interface.get(kind,'')+'.bin').is_file()
                and hashlib.sha256(p.with_name(interface[kind]+'.bin').read_bytes()).hexdigest()
                    == interface.get(kind+'_sha256') for kind in ('definition','instance'))]
        if not owners:
            raise ValueError('Owned raw timing source absent: '+str(inventory))
        owner = next((p for p in reversed(owners)
            if p.with_name(f'{component_body(p.read_bytes())[1]:08X}.bin').is_file()), owners[-1])
        raw = owner.read_bytes(); body, schema = component_body(raw)
        definitions = [r/'source/raw'/f'{schema:08X}.bin' for r in runs]
        definitions = [p for p in definitions if p.is_file()]
        if not definitions or len({hashlib.sha256(p.read_bytes()).hexdigest() for p in definitions}) != 1:
            raise ValueError('Missing or revised original table definition')
        definition = definitions[-1]; declared = decode_class(definition.read_bytes())
        groups = decode_tables(raw, body, declared)
        output_proof = None
        if source.get('binding') == 'final_ordered_original_reload_output':
            # Re-read the owning class, reciprocal definition/instance reload
            # slot, input ABI and ordered program. The declaration resolver
            # independently checks original named declarations and final COPY
            # writers; production metadata never supplies their meaning.
            from source_reload_outputs import resolve, per_round
            root = owner.parents[2]
            item = read(root/'api_inventory.json')
            report = inspect_gameplay(root, item)
            output_proof = resolve(report)
            if (item['hash'] != inventory or report.get('selected_group') != source['group']
                    or per_round(report) or output_proof is None):
                raise ValueError(f'Unbound or per-round original reload output: weapon={inventory}'
                    f' item={item["hash"]} group={report.get("selected_group")}/{source["group"]}'
                    f' per_round={per_round(report)} resolved={output_proof is not None}')
            original_owner = output_proof['owner']
            if (original_owner['tag'] != source['component']
                    or original_owner['sha256'] != source['sha256']
                    or source.get('reload_interface') != output_proof['interface']
                    or source.get('output_bindings') != output_proof['output_bindings']
                    or source.get('output_declarations') != output_proof['output_declarations']):
                raise ValueError('Original reload interface/output provenance differs')
            table = output_proof['table']
            if table['offset'] != source['table_offset']:
                raise ValueError('Original terminal reload table changed')
            original_curves = output_proof['curves']
        elif source.get('binding') is not None:
            raise ValueError('Unsupported original reload binding')
        else:
            matches = [t for g in groups if g['hash'] == source['group'] for t in g['tables']
                       if t['name'] == 'reload_table' and t['offset'] == source['table_offset']]
            if len(matches) != 1:
                raise ValueError('Ambiguous owned original reload table')
            table = matches[0]
            original_curves = {kind:[row[table['columns'].index(column)] for row in table['rows']]
                               for kind,column in COLUMNS.items()}
        if table['interpolation'] != 'linear' or table['minimum'] != timing['minimum'] or table['maximum'] != timing['maximum']:
            raise ValueError('Reload input domain changed')
        for kind in COLUMNS:
            if original_curves[kind] != timing[kind]:
                raise ValueError('Original reload seconds differ from production')
        original_stat = timing['base'] + sum(s['values'][s['initial']] for s in timing['slots'])
        if output_proof and original_stat != report['investment_values'][4188031367]:
            raise ValueError('Original reload investment differs from API source')
        position = max(0, min(1, (original_stat-timing['minimum'])/(timing['maximum']-timing['minimum'])))
        originals = {}
        for kind in COLUMNS:
            curve = timing[kind]; at = position*(len(curve)-1); lo=int(at); hi=min(lo+1,len(curve)-1)
            seconds = curve[lo]+(curve[hi]-curve[lo])*(at-lo)
            if abs(seconds-data['reload']['feed'][kind]) > .000051:
                raise ValueError('Original initial duration/export mismatch')
            originals[kind] = seconds
        runtime = read(repo/f'src/main/resources/assets/destiny2_gunpack/native/weapon_{inventory}_runtime.json')
        if runtime.get('segmented_reload') is not None:
            raise ValueError('Segmented runtime cannot use the ordinary magazine clock')
        clips = []
        for action in ('reload_empty','reload_tactical'):
            choices = runtime['action_evidence'][action]['candidates']
            if not choices:
                raise ValueError('Owned table lacks a selected original reload clip')
            for choice in choices:
                tag = choice['clip']
                candidates = [r/'source'/folder/f'{tag}.bin' for r in runs
                              for folder in ('player_motion/raw','owned_motion/raw','raw')]
                candidates = [p for p in candidates if p.is_file()]
                if not candidates:
                    raise ValueError('Owned selected raw reload clip absent')
                domains = {hashlib.sha256(p.read_bytes()).hexdigest():p for p in candidates}
                if len(domains) != 1:
                    raise ValueError('Multiple raw clip revisions require explicit selection')
                clip = next(iter(domains.values())); header=inspect(clip.read_bytes(),tag)
                if header['frames'] != choice['frames']:
                    raise ValueError('Original selector frame domain differs')
                seconds=(header['frames']-1)/30
                kind='tactical' if action=='reload_tactical' else 'empty'
                clips.append(dict(action=action,clip=tag,source=str(clip),sha256=header['sha256'],frames=header['frames'],
                                  full_seconds=seconds,completion_seconds=originals[kind],
                                  tail_seconds=seconds-originals[kind],earlier_completion=originals[kind]<seconds))
        rows.append(dict(inventory_hash=inventory,owner=str(owner),owner_sha256=source['sha256'],
            original_class=declared['name'],definition=str(definition),definition_sha256=hashlib.sha256(definition.read_bytes()).hexdigest(),
            table=table['name'],columns=table['columns'],
            binding=source.get('binding','named_original_reload_table'),
            output_bindings=output_proof['output_bindings'] if output_proof else None,
            original_reload_interface=output_proof['interface'] if output_proof else None,
            original_output_declarations=output_proof['output_declarations'] if output_proof else None,
            terminal_writer_and_input_abi_verified=output_proof is not None,
            ordinary_magazine_clock_eligible=True,
            initial_investment=original_stat,original_seconds=originals,clips=clips))
    identities = [r['inventory_hash'] for r in rows]
    if not rows or len(set(identities)) != len(rows):
        raise ValueError('Owned table coverage is empty or contains duplicate source identities')
    if expected_weapons is not None and len(rows) != expected_weapons:
        raise ValueError(f'Owned table coverage changed: actual={len(rows)} expected={expected_weapons}')
    result=dict(source_strategy='DESTINY2_LATEST',bound_weapons=len(rows),weapons=rows,
        source_inventory_hashes=sorted(identities),clip_cases=sum(len(r['clips']) for r in rows),
        named_table_weapons=sum(r['binding']=='named_original_reload_table' for r in rows),
        final_output_weapons=sum(r['binding']=='final_ordered_original_reload_output' for r in rows),
        earlier_completion_cases=sum(c['earlier_completion'] for r in rows for c in r['clips']),
        later_completion_cases=sum(c['completion_seconds']>c['full_seconds'] for r in rows for c in r['clips']),
        equal_completion_cases=sum(c['completion_seconds']==c['full_seconds'] for r in rows for c in r['clips']),
        original_feed_event_verified=False,source_early_sword_combo_window_verified=False,
        mc_adapter='server tick-quantized original gameplay duration; untouched full clip/audio tail at the same instance speed; completed tail may be interrupted by accepted actions')
    write(output,result)
    print(json.dumps(dict(bound_weapons=len(rows),clip_cases=sum(len(r['clips']) for r in rows),
        earlier=sum(c['earlier_completion'] for r in rows for c in r['clips']),output=str(output))))
    return result


if __name__ == '__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--repo',required=True);p.add_argument('--workbench',required=True);p.add_argument('--output',required=True)
    p.add_argument('--expected-weapons',type=int,help='Optional independently expected unique source count; no coverage is inferred from this number')
    a=p.parse_args();audit(a.repo,a.workbench,a.output,a.expected_weapons)
