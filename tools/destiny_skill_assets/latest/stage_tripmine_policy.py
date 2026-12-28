"""Stage a fresh Tripmine policy snapshot; preserve all existing visual bytes.

Swarm7's shared dependency remains checked against the frozen Tripmine4
catalog, carried as a pinned compatibility receipt inside this snapshot.
"""
import argparse, copy, hashlib, json
from pathlib import Path
import stage_tripmine_mc_assets as old

DEST=old.DEST
OLD='native_skills/tripmine_full/source_run4/'
OLD_SHA='38131672e5263ff4b7e4d3f60d5dd37d290d12908f655b733528a3e6e75b2666'
SWARM='3ce7ece40453681f5f9e88d6da4860bb99f0698587c5408fc49305d011a11523'
def sha(b):return hashlib.sha256(b).hexdigest()
def encode(x):return (json.dumps(x,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode('utf8')


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--revision',type=int,default=10);p.add_argument('--verify-current',action='store_true');a=p.parse_args()
    assert a.revision>=5
    assert sha((DEST/OLD/'catalog.json').read_bytes())==OLD_SHA
    assert sha((DEST/'native_skills/swarm_full/source_run7/catalog.json').read_bytes())==SWARM
    prefix=f'native_skills/tripmine_full/source_run{a.revision}/';out=DEST/prefix
    if out.exists()and not a.verify_current:raise FileExistsError('Preserve existing snapshot')
    files={};cache={}
    def store(name,b):
        files[name]=b
        return dict(resource='destiny2mod:'+prefix+name,bytes=len(b),sha256=sha(b))
    def copy_ref(ref):
        path=ref['resource'];oldprefix='destiny2mod:'+OLD
        if not path.startswith(oldprefix):return ref
        name=path[len(oldprefix):]
        if name not in cache:
            raw=(DEST/OLD/name).read_bytes();assert len(raw)==ref['bytes']and sha(raw)==ref['sha256']
            if name.endswith('.json'):
                parsed=json.loads(raw);changed=visit(parsed)
                if changed!=parsed:raw=encode(changed)
            cache[name]=store(name,raw)
        return cache[name]
    def visit(x):
        if isinstance(x,dict):
            if all(k in x for k in ('resource','bytes','sha256')):
                return dict(x,**copy_ref(x))
            return {k:visit(v)for k,v in x.items()}
        if isinstance(x,list):return [visit(v)for v in x]
        return x
    original=(DEST/OLD/'catalog.json').read_bytes();base=json.loads(original);cat=visit(base)
    # Re-encoding JSON must not change any shared shader/CPU/particle/light
    # payload. Tripmine's named parameter files with nested refs are private.
    for name,b in files.items():
        if not name.startswith(('parameter/geometry','parameter/auxiliary','parameter/timeline','parameter/emitters','parameter/model_override','parameter/source_contract')):
            assert b==(DEST/OLD/name).read_bytes(),('Shared payload changed',name)
    policy_path=old.S/'native_policy_run1/policy.json';policy=json.loads(policy_path.read_text('utf8'))
    source_refs={}
    for tag,ref in policy['sources'].items():source_refs[tag]=store('policy/'+tag.lower()+'.bin',old.pinned(ref))
    policy['packaged_sources']=source_refs
    cat['parameters']['tripmine_source_policy']=store('parameter/policy.json',encode(policy))
    ref=cat['parameters']['tripmine_source_contract'];name=ref['resource'].split(prefix,1)[1];contract=json.loads(files[name])
    contract.update(original_event_callers_restored=False,selected_warning_query_callers_closed=True,original_314_318_writers_restored=True,
        selected_MC_edges=dict(contract['selected_MC_edges'],armed='Actual settled contact ->BF0630 mask204 ->1812E80 ->C3C429/C44B8B',detonation='Selected source convex query +predicates +visibility ->BF0B02/BDE040 ->C3C3FA/C44B68'),
        MC_inputs=dict(contract['MC_inputs'],arming_ticks=0,C417_3178='Source snapshot104/108 elapsed/.7 and104>0 after actual BDE040 trigger; source parent kept until .7s'),
        source_policy='tripmine_source_policy',native_host_runtime_ported=False,
        event_scope_note='Selected2D4B warning/query and2DCC burst clock chain translated; MC provides physical contact, ownership, scene and damage. No complete native host scheduler is claimed.',visual_acceptance_passed=False)
    cat['parameters']['tripmine_source_contract']=store(name,encode(contract))
    if a.revision>=8:
        damage_path=old.t.base.ROOT/'src/main/resources/data/destiny2mod/native_solar_grenade_damage_events.json'
        damage=json.loads(damage_path.read_text('utf8'))
        damage['packaged_sources']={tag:store('damage/'+tag.lower()+'.bin',path.read_bytes())for tag,path in (
            ('80C2E137',old.S/'damage_run1/direct/raw/80C2E137.bin'),
            ('80C3C42C',old.S/'damage_run1/own_events/raw/80C3C42C.bin'))}
        cat['parameters']['tripmine_damage_events']=store('parameter/damage_events.json',encode(damage))
        policy['clock']['writer']='BDFF90 def64/68 ->snapshot108;BDE040 starts104;BE0F80 expiry ->C0=101 ->BE76B0 ->BDA0E0 ->C2E139/C38F73 damage controller'
        policy['MC_inputs'].pop('damage_radius_blocks',None)
        policy['MC_inputs']['damage_event']='C38F73 ->C2E137; separate C3C42C convex and287510 angular/radial proximity; MC health12/scorch40 retained'
        policy['supersedes']+='; source_run7 instant Fusion-style damage sphere and cleanup-only .7second interpretation'
        cat['parameters']['tripmine_source_policy']=store('parameter/policy.json',encode(policy))
        contract['selected_MC_edges']['detonation']='BF0B02/BDE040 ->C3C3FA/C44B68 trigger cue; .7s expiry ->BE76B0/BDA0E0 ->C2E139/C38F73 ->C2E137 independent damage event'
        contract['event_scope_note']='Trigger cue and delayed damage controller are separate. Independent compiled damage geometry/proximity/curve; native recipient-kind mapping and final visible explosion remain unverified.'
        contract['source_damage_events']='tripmine_damage_events'
        cat['parameters']['tripmine_source_contract']=store(name,encode(contract))
        timeline=cat['parameters']['tripmine_timeline'];tn=timeline['resource'].split(prefix,1)[1];tl=json.loads(files[tn])
        for seq in tl['sequences']:
            if seq['sequence']=='80C38F73':seq['mc_phase']='DAMAGE_CONTROLLER'
            if seq['sequence']=='80C44B68':seq['mc_phase']='TRIGGER_CUE'
        cat['parameters']['tripmine_timeline']=store(tn,encode(tl))
    if a.revision>=9:
        burst_path=old.S/('burst_selection_run2'if a.revision>=10 else'burst_selection_run1')/'contract.json'
        burst=json.loads(burst_path.read_text('utf8'))
        if a.revision<10:assert sha(burst_path.read_bytes())=='2ee08d959c19e1329e46b50565804818f6828bc2bd8d012ce909011dc3bc339c'
        cat['parameters']['tripmine_burst_selection']=store('parameter/burst_selection.json',encode(burst))
        contract['selected_MC_edges']['detonation']='BF0B02/BDE040 creates selected C3C3FA/C44B68 source burst at trigger; .7s expiry delivers C2E139/C38F73/C2E137 independent damage event'
        contract['event_scope_note']='C44B68 is the selected source visible burst; no source proof requires another origin explosion. Its three particle works start in parallel and do not read inherited warning channels. Full paid-cast visual review remains separate from native static proof.'
        contract['source_burst_selection']='tripmine_burst_selection'
        contract['supersedes_burst_assumption']='source_run8 cue-only label and presumed missing second origin prefab are not supported by the selected native resource/call chain.'
        cat['parameters']['tripmine_source_contract']=store(name,encode(contract))
        for seq in tl['sequences']:
            if seq['sequence']=='80C44B68':seq['mc_phase']='SOURCE_TRIGGER_BURST'
        cat['parameters']['tripmine_timeline']=store(tn,encode(tl))
    if a.revision>=10:
        from prepare_tripmine_delayed_selection import export
        delayed_path=old.S/'delayed_visible_20261018_run1/contract.json'
        delayed=export()
        assert encode(delayed)==delayed_path.read_bytes(),'Changed direct terminal/recipient source contract'
        delayed['packaged_sources']={tag:store('delayed_source/'+tag.lower()+'.bin',old.pinned(ref))
            for tag,ref in delayed['sources'].items()}
        cat['parameters']['tripmine_delayed_selection']=store('parameter/delayed_selection.json',encode(delayed))
        contract['MC_inputs'].update(old.t.current_metric_inputs())
        policy['MC_inputs'].update(old.t.current_metric_inputs())
        contract.update(source_delayed_selection='tripmine_delayed_selection',
            selected_terminal9='C2E130+1D0 ->C37222(3F70) ->C3A44C(31DE); local terminal9 overrides absent',
            source9_no_second_origin_conclusion_withdrawn=True,
            event_scope_note='C44B68 is the actual immediate trigger fan/burst subchain. Warning CPU C44B6E also reads live C417/3178 independently of sequence bound_keys. The later orange origin producer, terminal surface recipients and Work75 active recipient are unresolved; source9 proved no absence of another origin explosion.',
            supersedes_burst_assumption='source9 overbroad no-second-origin conclusion; C3C722 digit-order misread; warning input inference from sequence bound_keys. Original selected visual bytes and factory bindings remain unchanged.')
        cat['parameters']['tripmine_source_contract']=store(name,encode(contract))
        cat['parameters']['tripmine_source_policy']=store('parameter/policy.json',encode(policy))
        frozen9=(DEST/'native_skills/tripmine_full/source_run9/catalog.json').read_bytes()
        assert sha(frozen9)=='2b56d206ae724ef80e49f1f12299ef28d37301ab01ad289f5c803fb0c6d260ed'
        cat['frozen_visual_compatibility_descriptor']=store('compatibility/tripmine9_catalog.bin',frozen9)
    # This byte receipt is parsed only for metadata comparison, not appended
    # as an active asset catalog. Its historical paths are never loaded.
    cat['shared_compatibility_catalog']=store('compatibility/tripmine4_catalog.bin',original)
    cat['scope']=('Separate trigger cue and delayed C38F73/C2E137 damage controller; own convex/proximity and explicit MC world inputs; final explosion visual pending' if a.revision>=8 else 'Selected cast/contact/warning/convex trigger/detonation and post-burst source clock; MC world inputs explicit; user visual acceptance pending')
    if a.revision>=9:cat['scope']='Selected BDE040/C44B68 source visible burst and delayed C38F73/C2E137 own damage controller; visual payloads unchanged; MC paid-cast presentation and user acceptance remain distinct.'
    if a.revision>=10:cat['scope']='Unchanged selected visual payloads; corrected actual C37222 terminal chain, source dynamic-warning input scope and common NativeSkillMetric metadata. Reference delayed orange-origin producer remains unresolved; no visual acceptance claim.'
    store('catalog.json',encode(cat))
    if a.verify_current:
        assert {p.relative_to(out).as_posix()for p in out.rglob('*')if p.is_file()}==set(files)
        for name,b in files.items():assert(out/name).read_bytes()==b,name
    else:
        for name,b in files.items():p=out/name;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(b)
    print(dict(revision=a.revision,files=len(files),sha256=sha(files['catalog.json']),verified=a.verify_current,preserved_swarm7=SWARM))


if __name__=='__main__':main()
