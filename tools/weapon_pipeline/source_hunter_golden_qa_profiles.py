"""Fix Golden profile reader fields in a fresh QA overlay, retaining source proof."""
import copy
import hashlib
import json
from pathlib import Path
import struct
import sys
import zipfile

ROOT=Path(__file__).resolve().parents[2]
sys.path[:0]=[str(ROOT/'tools'),str(ROOT/'tools/weapon_pipeline'),str(ROOT/'tools/destiny_skill_assets/latest')]
from source_hunter_golden_fp import WORK,source
from source_hunter_golden_selection import collect
from inspect_clips import inspect
from trace_player import resource
from decode_current_auxiliary_motion import parse_independent_type2
import current_control_codec as codec
import numpy as np
from catalog_body_actions import read,write,digest


def ref(p):
    p=Path(p);return dict(path=str(p),sha256=digest(p),bytes=p.stat().st_size)


def run():
    out=WORK/'qa-fix2';out.mkdir(exist_ok=False)
    original=WORK/'converted'
    selected=collect(out/'selection')
    ground=read(original/'guardian_ground_profiles.additions.json')
    air=read(original/'guardian_airborne_profiles.additions.json')
    distances=[];probes=[]
    for profile in ground['profiles']:
        row=profile['standing'];tag=row['source_clip'];raw=source(tag);h=inspect(raw,tag)
        trajectory=resource(raw,0x60);evidence=dict(source_clip=tag,source_sha256=hashlib.sha256(raw).hexdigest(),
            frames=h['frames'],pointer_field_offset=0x60,pointer_field_raw16=raw[0x60:0x70].hex(),
            source_end_ticks=(h['frames']-1)*20/30)
        if trajectory is None:
            distance=0.
            evidence.update(typed_root_trajectory_absent=True,
                distance_policy='This stationary MC cycle has no serialized source trajectory. Its locomotion-distance clock is zero; no source actor world-velocity claim.')
        else:
            if trajectory[0]!=0x80808B42:raise ValueError('Unknown Golden standing trajectory')
            parsed=parse_independent_type2(raw,trajectory[1],h['frames'])
            values=np.array([codec.evaluate(parsed['tracks'][1],f,h['frames'])for f in range(h['frames'])])
            distance=float(np.linalg.norm((values[-1]-values[0])[:2]))
            evidence.update(trajectory_offset=trajectory[1],first=values[0].tolist(),last=values[-1].tolist(),distance=distance)
        row.update(cycle_distance_blocks=distance,source_cycle_distance_evidence=evidence)
        distances.append(dict(context=profile['context'],distance=distance,evidence=evidence))
    for profile in air['profiles']:
        choices={}
        for name,row in profile['actions'].items():
            male,female=[next(x for x in selected['actions']if x['sex']==sex and x['stance']=='stand'
                and x['phase']=='airborne'and x['action']==name)for sex in ('male','female')]
            # Same source bank choice/weight plus complete selected route plan.
            # Context21 naturally differs, so it is retained separately.
            def signature(x):
                return [(q['bank_row'],q['weight'])for q in x['selection']['choices']]
            if signature(male)!=signature(female):raise ValueError('Golden air choices differ by sex '+name)
            def route_identity(r):
                plan=copy.deepcopy(r['plan'])
                if isinstance(plan,dict):
                    for key in ('context','input_context','source_context'):plan.pop(key,None)
                return dict(source_clip=r['source_clip'],bank_row=r['bank_row'],plan=plan)
            if [route_identity(r)for r in male['routes']]!=[route_identity(r)for r in female['routes']]:
                raise ValueError('Golden air selected layer route differs by sex '+name)
            if len(male['routes'])!=1 or male['routes'][0]['source_clip']!=row['source_clip']:
                raise ValueError('Golden source/runtime action changed '+name)
            choices[name]=dict(male=male,female=female,agree=True)
        # This matches the existing source_super_air_feedback contract: static
        # serialized selector probes, never live input/native scheduler proof.
        profile.update(sex_static_probes_agree=all(c['agree']for c in choices.values()),
            sex_source_selections=choices,
            static_probe_scope='Hunter class only, actual Golden category, male/female, stand/combat/airborne; current source selector replay',
            native_live_selection_verified=False)
        probes.append(dict(context=profile['context'],actions=choices,sex_static_probes_agree=True,
            native_executable_selector_invoked=False))
    write(out/'guardian_ground_profiles.additions.json',ground)
    write(out/'guardian_airborne_profiles.additions.json',air)
    candidate=WORK.parent/'candidate-final3/destiny2mod-1.0.0.jar'
    overrides=[]
    with zipfile.ZipFile(candidate)as z:
        for name,addition in [('guardian_ground_profiles.json',ground),('guardian_airborne_profiles.json',air)]:
            relative='assets/destiny2mod/'+name;old=z.read(relative);merged=json.loads(old)
            replacements={p['context']:p for p in addition['profiles']};seen=set()
            for i,p in enumerate(merged['profiles']):
                if p['context']in replacements:
                    merged['profiles'][i]=replacements[p['context']];seen.add(p['context'])
            if seen!=set(replacements):raise ValueError('Candidate does not contain exact Golden profile rows')
            target=out/'resources'/relative;write(target,merged)
            overrides.append(dict(resource=relative,base_candidate_resource_sha256=hashlib.sha256(old).hexdigest(),
                staged=ref(target),replacement_contexts=sorted(seen),operation='replace existing Golden contexts after original additions; never append duplicates'))
    write(out/'source-proof.json',dict(schema=1,source_version=selected['source_version'],
        stationary_distance_proofs=distances,sex_static_source_probes=probes,
        input_selection=ref(out/'selection/golden-selected-routes.json'),
        original_inputs=[ref(original/n)for n in ['guardian_ground_profiles.additions.json','guardian_airborne_profiles.additions.json']],
        original_assets_modified=False,integrated=False,client_verified=False))
    write(out/'resource-overrides.json',dict(schema=1,overrides=overrides,source_proof=ref(out/'source-proof.json'),
        original_candidate_modified=False,original_converted_additions_modified=False))
    print('GOLDEN_QA_PROFILE_FIX',len(ground['profiles']),'ground',len(air['profiles']),'air',flush=True)


if __name__=='__main__':run()
