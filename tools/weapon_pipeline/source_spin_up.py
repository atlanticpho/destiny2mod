"""Selected perk spin-up bindings with versioned, non-binary numerical provenance."""
import json
from copy import deepcopy
from pathlib import Path


def compile_profile(item):
    selected={p['hash'] for s in item.get('sockets',[]) for p in s.get('plugs',[])
              if isinstance(p,dict) and p.get('hash')==s.get('initial')}
    rules=json.loads((Path(__file__).parent/'profiles/spin_up_perk_values.json').read_text(encoding='utf-8'))
    matches=[r for r in rules['rules'] if set(r['selected_perks']).issubset(selected)]
    if not matches:return None
    if len(matches)!=1:raise ValueError('Ambiguous selected perk spin-up binding')
    rule=matches[0]
    base=next((s['value'] for s in item.get('stats',[]) if s['hash']==4284893193),0)
    if base!=rule['base_rpm']:raise ValueError('Selected perk spin-up API base rate changed; refresh numerical rule')
    return dict(schema=1,source_inventory_hash=item['hash'],selected_perks=rule['selected_perks'],
        base_rpm=base,maximum_rpm=rule['maximum_rpm'],duration_seconds=rule['duration_seconds'],
        numerical_source=deepcopy(rule['source']),native_curve_decoded=False,
        adapter='Existing MC held-trigger clock interpolates shot interval; original acceleration curve is not decoded')


def apply(item,data):
    profile=compile_profile(item)
    if profile is None:return None
    data['spin_up']=dict(time=profile['duration_seconds'],base_rpm=profile['base_rpm'])
    data['rpm']=profile['maximum_rpm']
    data['source_spin_up']=profile
    return profile
