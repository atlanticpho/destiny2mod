"""Compile the shipped catalog against the Guardian body's own action selectors.

FP selectors contribute only their registered weapon-type token. Every body
clip is selected from actor 80C304B0's pool, with its exact descriptor identity.
MC event clocks and character proportions are separate from native clip data.
"""
import argparse, hashlib, itertools, json, math, shutil, sqlite3, struct, sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path[:0] = [str(ROOT/'tools'), str(ROOT/'tools/destiny_skill_assets/latest')]
from workspace_paths import resolve_project_path
from decode_action_selectors import decode, decode_registry, fnv, select
from trace_action_graph import typed
from trace_player import resource, u32
from inspect_clips import inspect

EV = resolve_project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
PACK = ROOT/'src/main/resources/assets/destiny2_gunpack'
ASSETS = ROOT/'src/main/resources/assets/destiny2mod'
VERSION = '245048.26.10.05.2202.v500_live.main'
ACTIONS = ('fire_1', 'reload_1', 'reload_empty', 'reload_enter',
           'reload_continue', 'reload_continue_empty', 'reload_exit', 'ready', 'chamber_1')

def read(p): return json.loads(Path(p).read_bytes())
def digest(p): return hashlib.sha256(Path(p).read_bytes()).hexdigest()
def write(p, value):
    p = Path(p); p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(value, ensure_ascii=False, indent=2)+'\n', encoding='utf8')

def collect(out):
    raw = EV/'raw'
    actor = (raw/'80C304B0.bin').read_bytes()
    assert all(int(t,16) in {u32(actor,o) for o in typed(actor,8,12,0x80809ACD)}
               for t in ('80C2FFB0','80C3AC72','80C3ABDE'))
    comp = (raw/'80C2FFB0.bin').read_bytes(); cls, origin = resource(comp,24)
    assert cls == 0x808025F8
    assert tuple(u32(comp,origin+n) for n in (0xA8,0xAC,0xB4)) == (0x80C2FF98,0x80C2FF9B,0x80C2FF9C)
    bank = (raw/'80C2FF98.bin').read_bytes()
    desc = typed(bank,0x58,48,0x80808BDE); handles = typed(bank,8,16,0x80808BDF)
    db = sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    rows=[]
    for i,o in enumerate(desc):
        hi=u32(bank,o+40)
        assert hi<len(handles) and bank[o+24:o+40]==bank[handles[hi]:handles[hi]+16]
        h=f'{struct.unpack_from("<Q",bank,o+32)[0]:016X}'
        refs=set(db.execute('SELECT hash32,class FROM hash64 WHERE hash64=?',(h,)))
        clip=None
        if len(refs)==1:
            tag,cls=next(iter(refs))
            if cls==0x80808BE0:clip=f'{tag:08X}'
        rows.append(dict(row=i,bank_offset=o,hash64=h,clip=clip))
    registry=decode_registry((raw/'80C2FF9B.bin').read_bytes(),{})
    actions={a['action_hash']:a for a in decode((raw/'80C2FF9C.bin').read_bytes(),rows,{})}
    ground=read(ASSETS/'guardian_ground_profiles.json')
    profiles=[];wanted={'80C3AC72','80C3ABDE'};variants={}
    families=dict.fromkeys(('auto_rifle','pulse_rifle','scout_rifle','trace_rifle'),'rifle')
    families.update(hand_cannon='pistol',sniper='sniper_rifle')
    for index in sorted((PACK/'index/guns').glob('*.json')):
        item=read(index);slug=index.stem;kind=item['type'];family=families.get(kind,kind)
        # This preserved early import predates shotgun catalog categories.
        # Its legacy "rifle" UI category must not choose a rifle body action.
        if slug=='mindbendersambition':family='shotgun'
        data=read(PACK/'data/guns'/(item['data'].split(':')[1]+'.json'))
        if data.get('source_bow'):family='bow'
        path=PACK/'native'/(slug+'_runtime.json')
        # Legacy model aliases retain their geometry; the body family is still
        # selected by a real registered token, never by a neighboring gun clip.
        token=read(path)['context'].get('3') if path.exists() else fnv(family)
        assert token in registry[3], (slug,token)
        # A UI category is not the original body family: for example the heat
        # crossbow is catalogued as a bow but its source body token is a rifle.
        native_families={fnv(name):name for name in ('rifle','pistol','sidearm','shotgun','sniper_rifle',
            'machine_gun','smg','fusion_rifle','rocket_launcher','grenade_launcher','bow','sword')}
        native_families[fnv('grenade_launcher_2')]='grenade_launcher'
        family=next(native_families[h] for h in registry[3][token]['ancestors'] if h in native_families)
        profile=dict(weapon=slug,type=kind,body_family=family,weapon_token=token,
                     token_source=str(path) if path.exists() else 'MC category to native registry family',stances={})
        for stance in ('stand','crouch'):
            context={d:fnv('') for d in registry}
            context.update({1:fnv(stance),3:token,10:fnv('combat'),11:fnv('ground'),20:fnv('hunter'),21:fnv('male')})
            # Selection is invariant over these class/sex inputs for gun actions;
            # record all choices instead of silently making a hunter-only pack.
            choices={}
            for action in (('ready',) if kind=='sword' else ACTIONS):
                selections=[]
                for guardian,sex in itertools.product(('hunter','titan','warlock'),('male','female')):
                    c={**context,20:fnv(guardian),21:fnv(sex)}
                    result=select(actions[fnv(action)],c,registry)
                    assert result.get('choices') is not None, (slug,action,result)
                    selections.append(result)
                assert all(s['choices']==selections[0]['choices'] for s in selections), (slug,action,'class-dependent')
                choices[action]=selections[0]
                assert all(c['clip'] is not None for c in selections[0]['choices']), (slug,action,'unresolved reference')
                wanted.update(c['clip'] for c in selections[0]['choices'])
            key=family+('_crouch' if stance=='crouch' else '')
            candidates=[p for p in ground['profiles'] if key in [p['context']]+p.get('aliases',[])]
            assert candidates,(slug,key)
            base_resource=candidates[0]['standing']['clip']
            base=read(ASSETS/'guardian_animations'/(base_resource+'.json'))['source_clip']
            wanted.add(base)
            profile['stances'][stance]=dict(context=context,base_clip=base,base_resource=base_resource,actions=choices)
            for action,result in choices.items():
                for c in result['choices']:
                    variant=base+'_'+c['clip'];variants.setdefault(variant,dict(base=base,clip=c['clip'],uses=[]))['uses'].append([slug,stance,action])
        profiles.append(profile)
    receipts={};sources={}
    # Exact old extraction receipts are inputs; do not invent new extraction dates.
    folders=[raw,EV/'native_equipment_20261012/raw',EV/'native_airborne_20261012/raw']
    for folder in folders:
        for receipt in sorted(folder.glob('extraction_*.json')):
            for row in read(receipt):
                tag=row.get('hash','').upper();path=folder/(tag+'.bin')
                if tag not in wanted or row.get('status')!='extracted' or not path.exists():continue
                if digest(path)!=row['sha256']:raise ValueError('Extraction bytes changed '+tag)
                if tag in receipts and receipts[tag]['sha256']!=row['sha256']:raise ValueError('Conflicting source '+tag)
                receipts[tag]=row;sources[tag]=dict(path=str(path),receipt=str(receipt),sha256=row['sha256'])
    assert wanted==set(receipts), sorted(wanted-set(receipts))
    (out/'raw').mkdir(exist_ok=True)
    for tag in sorted(wanted):shutil.copyfile(sources[tag]['path'],out/'raw'/(tag+'.bin'))
    report=dict(schema=1,source_version=VERSION,actor='80C304B0',component='80C2FFB0',pool='80C2FF98',selector='80C2FF9C',
                source_files=sources,profiles=profiles,variants=variants,source_action_keys={a:fnv(a) for a in ACTIONS},
                gameplay_scheduler='Minecraft accepted action states; not the original Destiny scheduler',client_tested=False)
    write(out/'extraction_receipt.json',[receipts[t] for t in sorted(receipts)])
    write(out/'body_action_bindings.json',report)
    print(json.dumps(dict(weapons=len(profiles),source_clips=len(wanted)-2,body_variants=len(variants))))
    return report

if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--output',type=Path,required=True)
    args=parser.parse_args();collect(args.output)
