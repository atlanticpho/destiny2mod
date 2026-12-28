"""Bind decoded reload curves to selected API plug investments, without class templates."""
import math
from perk_pools import compile_pool

STAT = 4188031367
COLUMNS = {'empty': 'reload_empty_duration_column', 'tactical': 'reload_duration_column'}


def compile_timing(item, report, root=None):
    if report.get('inventory_hash') != item['hash']:
        raise ValueError('Reload source inventory mismatch')
    if 'reload.feed/cooldown' not in report.get('installed_fields', []):
        return None
    from source_reload_outputs import per_round
    if per_round(report):return None
    result = compile_curve_slots(item, report)
    if root is not None:
        from source_reload_completion import compile_completion
        result['completion'] = compile_completion(root, item)
        result['policy'] = 'native full duration; independent content feed/ready; source clip retimed to full duration'
    return result


def compile_curve_slots(item, report):
    """Compile source curve/socket data, without choosing a completion domain.

    Ordinary whole-mag callers must use compile_timing. A proven native
    segmented contract may reuse this data compiler and label its loop scope.
    """
    if report.get('inventory_hash') != item['hash']:
        raise ValueError('Reload source inventory mismatch')
    candidates = [(owner, table) for owner in report['owners'] for group in owner['groups']
                  if group['hash'] == report.get('selected_group') for table in group['tables']
                  if table['name'] == 'reload_table' and all(c in table['columns'] for c in COLUMNS.values())]
    resolved = None
    if len(candidates) == 1:
        owner, table = candidates[0]
        curves = {k: [row[table['columns'].index(col)] for row in table['rows']] for k, col in COLUMNS.items()}
    elif not candidates:
        from source_reload_outputs import resolve
        resolved = resolve(report)
        if resolved is None:raise ValueError('Missing bound original reload output')
        owner, table, curves = resolved['owner'], resolved['table'], resolved['curves']
    else:
        raise ValueError('Ambiguous bound reload table')
    if table.get('interpolation') != 'linear' or table['maximum'] <= table['minimum']:
        raise ValueError('Unsupported reload interpolation')
    if any(len(v) < 2 or any(not math.isfinite(n) or not .05 <= n <= 30 for n in v) for v in curves.values()):
        raise ValueError('Invalid decoded reload seconds')
    def contribution(stats):
        return sum(s['value'] for s in stats if s['statTypeHash'] == STAT and not s.get('isConditionallyActive', False))
    base = contribution(item['investment_stats'])
    _, _, bindings = compile_pool(item, [])
    bindings = {b['socket']: b['column'] for b in bindings}
    slots = []
    for socket in item.get('sockets', []):
        initial = socket.get('initial') or 0
        values = {str(p['hash']): contribution(p.get('stats', [])) for p in socket['plugs']}
        # Unrolled inventory sockets contribute zero until a plug is chosen.
        if not initial:
            values['0'] = 0
        if str(initial) not in values:
            raise ValueError('Missing initial reload investment plug')
        # Non-exposed sockets remain at their source initial selection.
        if any(values.values()):
            slots.append(dict(column=bindings[socket['index']], initial=str(initial), values=values))
    initial = base + sum(s['values'][s['initial']] for s in slots)
    expected = report['investment_values'].get(str(STAT), report['investment_values'].get(STAT))
    if expected is None or abs(expected - initial) > 1e-6:
        raise ValueError('Initial reload investment differs from decoded source')
    source=dict(inventory_hash=item['hash'], component=owner['tag'], sha256=owner['sha256'],
                group=report['selected_group'], table_offset=table['offset'], stat_hash=STAT)
    if resolved:
        source.update(binding='final_ordered_original_reload_output',output_bindings=resolved['output_bindings'],
                      output_declarations=resolved['output_declarations'],reload_interface=resolved['interface'])
    return dict(schema=1, base=base, minimum=table['minimum'], maximum=table['maximum'], **curves, slots=slots,
                source=source,
                policy='selected_curve_over_initial_curve; existing MC reload completion feed')


def install(resources, workbench, output):
    import json
    import uuid
    from pathlib import Path
    resources, workbench, output = map(Path, (resources, workbench, output))
    read = lambda p: json.loads(p.read_text(encoding='utf-8'))
    encoded = lambda value: json.dumps(value, ensure_ascii=False, indent=2) + '\n'
    edits, rows = {}, []
    for path in sorted((resources/'data/destiny2_gunpack/data/guns').glob('*_data.json')):
        data = read(path)
        ident = data.get('source_inventory_hash')
        latest = workbench/str(ident)/'latest.json'
        if not latest.exists():
            rows.append(dict(gun=path.stem, installed=False, reason='no source workbench'))
            continue
        root = Path(read(latest)['root'])
        report_path = root/'converted/source_gameplay.json'
        if not report_path.exists():
            rows.append(dict(gun=path.stem, installed=False, reason='no decoded gameplay report'))
            continue
        item, report = read(root/'api_inventory.json'), read(report_path)
        if item['hash'] != ident:
            raise ValueError('Source identity mismatch')
        timing = compile_timing(item, report, root=root)
        if timing is None:
            rows.append(dict(gun=path.stem, installed=False, reason='native reload binding unavailable'))
            continue
        rows.append(dict(gun=path.stem, installed=True, source=timing['source'], slots=len(timing['slots'])))
        for destination in [path, resources/'assets/destiny2_gunpack/data/guns'/path.name,
                            root/'converted/first_person/data/guns'/path.name, root/'converted/data/guns'/path.name]:
            if not destination.exists():
                continue
            current = read(destination)
            if current.get('source_inventory_hash') != ident:
                raise ValueError('Destination identity mismatch: '+str(destination))
            current['source_reload_timing'] = timing
            edits[destination] = encoded(current)
    output.mkdir(parents=True, exist_ok=True)
    backup = output/('backup_'+uuid.uuid4().hex[:12])
    backup.mkdir()
    manifest = []
    for index, path in enumerate(edits):
        saved = backup/f'{index:03d}.json'
        saved.write_bytes(path.read_bytes())
        manifest.append(dict(path=str(path.resolve()), backup=str(saved.resolve())))
    (backup/'manifest.json').write_text(encoded(manifest), encoding='utf-8')
    for path, text in edits.items():
        path.write_text(text, encoding='utf-8')
    result = dict(guns=rows, installed=sum(r['installed'] for r in rows), files=len(edits), backup=str(backup))
    (output/'installation.json').write_text(encoded(result), encoding='utf-8')
    return result


if __name__ == '__main__':
    import argparse
    import json
    parser = argparse.ArgumentParser(description=__doc__)
    for key in ('resources', 'workbench', 'output'):
        parser.add_argument('--'+key, required=True)
    args = parser.parse_args()
    result = install(args.resources, args.workbench, args.output)
    print(json.dumps({k:v for k,v in result.items() if k != 'guns'}))
