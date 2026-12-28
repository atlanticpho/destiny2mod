"""Own Maul state-gated W44/W45; no guessed parent material inputs.

Reads the current, bounded extraction/translation beside --evidence. The
accepted CAST/held/attack bundles are neither rebuilt nor repinned.
"""
from __future__ import annotations
import argparse, hashlib, json, re, struct, sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
sys.path[:0] = [str(ROOT/'tools/weapon_pipeline'), str(Path(__file__).parent),
               'E:/destiny2mod-workspace/toolchains/research-python/weapon']
import prepare_solar_grenade_field_owner as base
from divinity_current_native_index import CurrentNativeIndex, BASE
from prepare_super_work6_audio import pin

PREFIX = 'native_skills/burning_maul_sustain/source_run1/'
PINS = ['NativeSolarSourceAssetPins', 'NativeHammerOfSolCastHeldSourceAssetPins']
IMAGE = Path('E:/destiny2mod-workspace/research/runs/native-weapon-third-person-20261019/native-image/synthetic-image.bin')
IMAGE_SHA = '215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'


def enc(value):
    return (json.dumps(value, ensure_ascii=False, indent=2, allow_nan=False)+'\n').encode('utf8')


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--evidence', required=True, type=Path)
    ap.add_argument('--install', action='store_true')
    args = ap.parse_args(); ev = args.evidence.resolve()
    assets = ROOT/'src/main/resources/assets/destiny2mod'
    active_pin=ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeBurningMaulSustainSourceAssetPins.java'
    if args.install and re.search(r'burning_maul_sustain/source_run[23]/',active_pin.read_text('utf8')):
        raise RuntimeError('W41/W42/W43 are installed. Use prepare_burning_maul_mode2.py to retain them; the older W44/W45-only installer cannot replace that active catalog.')
    deps, known = {}, []
    for name in PINS:
        text = (ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'/(name+'.java')).read_text('utf8')
        location = re.search(r'CATALOG\s*=\s*"destiny2mod:([^\"]+)"', text)[1]
        digest = re.search(r'SHA256\s*=\s*"([0-9a-f]{64})"', text)[1]
        raw = (assets/location).read_bytes(); assert hashlib.sha256(raw).hexdigest() == digest
        deps[name] = digest; known.append(json.loads(raw))

    # Immutable source stores, not inferred enum labels. MC admission/release/
    # stop below is explicitly the host adapter for these three original modes.
    native = CurrentNativeIndex(IMAGE, IMAGE_SHA)
    checks = {0xAFB94D:'mov byte ptr [rbx + 0x6f0], 1',
              0xAFB61F:'mov byte ptr [rbx + 0x6f0], 2',
              0xAFE11B:'mov byte ptr [rdi + 0x6f0], 0',
              0xB05580:'movsx eax, byte ptr [rcx + 0x6f0]',
              0xAFFF05:'cmp byte ptr [rcx + 0x6f0], 1',
              0xAFFF1D:'call 0x140afb5e0',
              0xAFAD9F:'cmp byte ptr [rcx + 0x6f0], 2',
              0xAFAE58:'call 0x140afbab0'}
    verified = []
    for at, want in checks.items():
        ins = next(native.md.disasm(native.image[at:at+15], BASE+at))
        assert ins.mnemonic+' '+ins.op_str == want
        verified.append(dict(rva=f'{at:08X}', instruction=want, raw=ins.bytes.hex()))

    files = {}
    def store(name, data):
        if not isinstance(data, bytes): data = enc(data)
        files[name.lower()] = data
        return dict(resource='destiny2mod:'+PREFIX+name.lower(), bytes=len(data), sha256=hashlib.sha256(data).hexdigest())

    cat = dict(item=2747500760, format=1, stages=[], CPU={}, particles=[], parameters={},
               textures={}, models={}, model_buffers={}, skeletons={}, scene={},
               dependencies=deps, source_only=True, runtime_admitted=True,
               whole_skill_test_allowed=False, visual_acceptance_passed=False,
               scope='Own state-gated body W44/W45 only; W39 and other unknown-parent effects remain withheld')
    converted = json.loads((ev/'sustain-converted/stages.json').read_text('utf8'))
    assert converted['converted'] == converted['stage_count'] == 7 and not converted['errors']
    for row in converted['rows']:
        matching = [s for c in known for s in c['stages'] if s['material']==row['material'] and s['stage']==row['stage']]
        if matching:
            assert all(s['source_DXBC']['sha256']==row['source_DXBC']['sha256'] for s in matching)
            continue
        assert row['material'] in {'80C32DB9', '80C32DBA'}
        stack = [row['TFX']]
        while stack:
            value = stack.pop()
            if isinstance(value, dict):
                assert value.get('kind') != 'object_channel'
                if value.get('op') == 'texture': assert any(value['tag'] in c['textures'] for c in known)
                stack.extend(value.values())
            elif isinstance(value, list): stack.extend(value)
        for tex in row['material_stage'].get('textures', []):
            assert any(tex['tag'] in c['textures'] for c in known)
        cat['stages'].append(dict(material=row['material'], stage=row['stage'], material_stage=row['material_stage'],
            TFX=row['TFX'], ABI=row['ABI'], original_metadata=row['original_metadata'], source_DXBC=row['source_DXBC'],
            body_sha256=row['translated_body']['sha256'], exact_material_bits_present=True,
            wrapper=store(f'shader/{row["material"]}_{row["stage"]}.glsl', Path(row['wrapper']['path']).read_bytes())))
    assert len(cat['stages']) == 3
    for particle, cpu in [('80C32DBC','80C32DB8'), ('80C32DC1','80C32DBE')]:
        particle_raw = (ev/'body-particles/raw'/(particle+'.bin')).read_bytes()
        cpu_raw = (ev/'body-cpu/raw'/(cpu+'.bin')).read_bytes()
        assert struct.unpack_from('<I',particle_raw)[0] == int(cpu,16) and cpu_raw[0x154] == 0
        decoded = base.decoder.decode(cpu_raw); stack = [decoded]
        while stack:
            value = stack.pop()
            if isinstance(value, dict):
                assert value.get('op') != 'channel'; stack.extend(value.values())
            elif isinstance(value,list): stack.extend(value)
        cat['CPU'][cpu] = dict(source=store('cpu/'+cpu+'.bin',cpu_raw), AST=store('cpu/'+cpu+'.json',decoded))
        slots = {str(at):f'{struct.unpack_from("<I",particle_raw,at)[0]:08X}' for at in (0,8,12,20,24)}
        cat['particles'].append(dict(tag=particle,source=store('particle/'+particle+'.bin',particle_raw),slots=slots))

    source = ev/'body-source/raw/80C3B374.bin'; raw = source.read_bytes()
    timeline = json.loads((assets/'native_skills/burning_maul_cast/source_run1/parameter/timeline.json').read_text('utf8'))['sequences'][0]
    runtime = base.array(raw, base.resource(raw,16)[1]+0xD0,48); emitters=[]
    for work in timeline['works']:
        if work['index'] not in (44,45): continue
        at=work['offset']; assert raw[at+28]==4 and work['configured_duration_range']==[5.0,5.0]
        count=struct.unpack_from('<i',raw,at+40)[0]; start=at+64+struct.unpack_from('<q',raw,at+48)[0]
        particles=[]
        for ordinal in range(count):
            p=start+24*ordinal; declared=base.u32(raw,p); header=p+16+struct.unpack_from('<q',raw,p+8)[0]
            assert base.u32(raw,header)==0x80800009 and base.u32(raw,header-8)==declared
            selectors=list(raw[header+8:header+8+declared]); assert selectors == [1,3]
            particles.append(dict(ordinal=ordinal,source_offset=p,pose_definition_offset=header,original24=raw[p:p+24].hex(),
                source_location_count=declared,selectors=selectors,particle=f'{base.u32(raw,p+16):08X}',dynamic_index=struct.unpack_from('<i',raw,p+20)[0]))
        pointer=runtime[work['index']]+32; r=pointer+struct.unpack_from('<q',raw,pointer)[0]
        emitters.append(dict(sequence='80C3B374',work_index=work['index'],source_offset=at,source=pin(source),
            original56=raw[at:at+56].hex(),runtime40=raw[r:r+40].hex(),runtime_schema=f'{base.u32(raw,r-4):08X}',particles=particles))
    contract=dict(item=2747500760, state_key='8B399753', getter='00B05580', accessor='80C3A598',
        runtime_component='80C3B34B', runtime_schema='808036AC', source_field='signed byte6F0',
        native_image=pin(IMAGE), original_stores_and_readers=verified,
        MC_adapter=dict(CAST=1, actual_paid_HELD_release=2, actual_END_or_STOP=0,
            release_is_not_CAST_END=True, no_default_or_unknown_gate_assigned=True),
        particle_works=[44,45], works=emitters,
        withheld={'W39':'Own80C37F7B/80C37F76 still needs parent A7A7FE43/B2EBA402/270E8F60 and logical5033FF29; no substitute W30',
                  'W40':'Parent5C6FEDF6 unavailable', 'W41_W43':'Actual logical5033FF29 plus mode inputs not assembled',
                  'W38':'Own newly admitted state-branch sound not exported in prior profile'},
        visual_acceptance_passed=False)
    cat['parameters']['burning_maul_sustain']=store('parameter/sustain.json',contract)
    files['catalog.json']=enc(cat); digest=hashlib.sha256(files['catalog.json']).hexdigest()
    destination=assets/PREFIX if args.install else ev/'staged'/PREFIX
    for name,data in files.items():
        p=destination/name;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(data)
    if args.install:
        name=ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeBurningMaulSustainSourceAssetPins.java'
        name.write_text('package com.atlanticpho.destiny2mod.client.render;\n/** Own state-gated W44/W45. Rendering is separate from visual acceptance. */\nfinal class NativeBurningMaulSustainSourceAssetPins {\n static final String CATALOG="destiny2mod:'+PREFIX+'catalog.json";\n static final String SHA256="'+digest+'";\n private NativeBurningMaulSustainSourceAssetPins(){}\n}\n',encoding='utf8')
    (ev/'sustain-receipt.json').write_bytes(enc(dict(catalog_sha256=digest,files=len(files),bytes=sum(map(len,files.values())),
        output=str(destination),dependencies=deps,existing_pins_unchanged=True,production_installed=args.install)))
    print(json.dumps(dict(catalog_sha256=digest,files=len(files),bytes=sum(map(len,files.values())),production_installed=args.install)))

if __name__=='__main__': main()
