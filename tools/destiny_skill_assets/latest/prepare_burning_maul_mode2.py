"""Install Maul's own W41/42/43 sustained particles without rebuilding its grip.

The original B049B0 getter is identified, but the native protected2C0 writer
is not claimed recovered. Its value is an explicit same-paid-cast MC remaining
fraction bridge, never a made-up constant or the unrelated root4F66 zero.
"""
from __future__ import annotations
import argparse, hashlib, json, re, struct, sys
from pathlib import Path

ROOT=Path(__file__).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(ROOT/'tools/weapon_pipeline'),str(Path(__file__).parent),
             'E:/destiny2mod-workspace/toolchains/research-python/weapon']
import prepare_solar_grenade_field_owner as base
from prepare_super_work6_audio import extract, pin
from source_named_fields import decode_interface_accessor
from divinity_current_native_index import CurrentNativeIndex, BASE

PREFIX='native_skills/burning_maul_sustain/source_run3/'
PREVIOUS='native_skills/burning_maul_sustain/source_run2/'
OLD_SHA='c9c4a694a8cbff0318b6bb2dc2d6f65b021668039ee7fbf321abf5257a2f8e9c'
IMAGE=Path('E:/destiny2mod-workspace/research/runs/native-weapon-third-person-20261019/native-image/synthetic-image.bin')
IMAGE_SHA='215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'
PAIRS=[(41,'80C32DA3','80C32D9A','80C32D9D',5),
       (42,'80C32DAC','80C32DA6','80C32DA9',9),
       (43,'80C32DB5','80C32DB1','80C32DB4',5)]

def enc(v):return (json.dumps(v,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode()

def build(ev:Path,install:bool):
    assets=ROOT/'src/main/resources/assets/destiny2mod'
    old=assets/'native_skills/burning_maul_sustain/source_run1/catalog.json'
    assert hashlib.sha256(old.read_bytes()).hexdigest()==OLD_SHA
    cat=json.loads(old.read_bytes());files={}
    def store(name,data):
        if not isinstance(data,bytes):data=enc(data)
        name=name.lower();assert name not in files
        # Preserve the previous immutable payloads. The geometry fix adds the
        # missing model closure, not a second copy of all six shader stages.
        previous=assets/PREVIOUS/name
        if previous.is_file() and previous.read_bytes()==data:
            return dict(resource='destiny2mod:'+PREVIOUS+name,bytes=len(data),sha256=hashlib.sha256(data).hexdigest())
        files[name]=data
        return dict(resource='destiny2mod:'+PREFIX+name,bytes=len(data),sha256=hashlib.sha256(data).hexdigest())
    native_raw=extract(['80C3B374','80C3B34B','80C3B383'],ev/'mode2-native-current',
                       'Own Maul mode2 sequence, root and graph current-byte identity')
    raw=(native_raw/'80C3B374.bin').read_bytes()
    assert hashlib.sha256(raw).hexdigest()=='4bd0a53a63ab308a06048cd48afdc949207aff0a876ca3cd03a8f4e032f52090'
    root=(native_raw/'80C3B34B.bin').read_bytes()
    assert struct.unpack_from('<I',root,0x47A8+8)[0]==0x80C3A59B
    assert struct.unpack_from('<I',root,0x47A8+32)[0]==0x5033FF29
    accessor=ev/'logical-getter-current/raw/80C3A59B.bin'
    getter=decode_interface_accessor(accessor.read_bytes())
    assert getter['definition_interface']=='808098D2' and getter['instance_interface']=='808098D3'
    assert getter['entries']==[dict(offset=64,owner_schema='80802E05',selector=8)]
    n=CurrentNativeIndex(IMAGE,IMAGE_SHA)
    checks={0xB049C0:'call 0x140fa3340',0xB049C5:'shufps xmm0, xmm0, 0',
            0xB049C9:'movups xmmword ptr [rbx], xmm0',0xB049CC:'movzx eax, byte ptr [rdi + 0x963]',
            0xFA3344:'movss xmm0, dword ptr [rcx + 0x2c0]'}
    proof=[]
    for at,want in checks.items():
        i=next(n.md.disasm(n.image[at:at+15],BASE+at));assert i.mnemonic+' '+i.op_str==want
        proof.append(dict(rva=f'{at:08X}',instruction=want,bytes=i.bytes.hex()))
    callback=struct.unpack_from('<Q',n.image,0x2393EF0+8*16)[0]
    assert callback==BASE+0xB049B0
    base_pin=(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarSourceAssetPins.java').read_text()
    location=re.search(r'CATALOG\s*=\s*"destiny2mod:([^\"]+)"',base_pin)[1]
    base_cat=json.loads((assets/location).read_bytes())
    converted=json.loads((ev/'mode2-converted/stages.json').read_text())
    assert converted['converted']==converted['stage_count']==6 and not converted['errors']
    for r in converted['rows']:
        assert r['material'] in {v[3] for v in PAIRS}
        def walk(v):
            if isinstance(v,dict):
                assert v.get('kind')!='object_channel'
                if v.get('op')=='texture':assert v['tag'] in base_cat['textures']
                for w in v.values():walk(w)
            elif isinstance(v,list):
                for w in v:walk(w)
        walk(r['TFX'])
        for t in r['material_stage'].get('textures',[]):assert t['tag'] in base_cat['textures']
        cat['stages'].append(dict(material=r['material'],stage=r['stage'],material_stage=r['material_stage'],
            TFX=r['TFX'],ABI=r['ABI'],original_metadata=r['original_metadata'],source_DXBC=r['source_DXBC'],
            body_sha256=r['translated_body']['sha256'],exact_material_bits_present=True,
            wrapper=store('shader/'+r['material']+'_'+r['stage']+'.glsl',Path(r['wrapper']['path']).read_bytes())))
    for work,particle,cpu,material,selector in PAIRS:
        pb=(ev/'mode2-particles-current/raw'/(particle+'.bin')).read_bytes()
        cb=(ev/'mode2-cpu-current/raw'/(cpu+'.bin')).read_bytes();ast=base.decoder.decode(cb)
        assert struct.unpack_from('<I',pb)[0]==int(cpu,16) and struct.unpack_from('<I',pb,24)[0]==int(material,16)
        assert all(struct.unpack_from('<I',pb,a)[0]==0xffffffff for a in [8,12,20])
        assert cb[0x154]==ast['geometry_mode']==1
        inputs=set()
        def channels(v):
            if isinstance(v,dict):
                if v.get('op')=='channel':inputs.add(v['key'])
                for w in v.values():channels(w)
            elif isinstance(v,list):
                for w in v:channels(w)
        channels(ast);assert inputs=={'8B399753','5033FF29'}
        cat['CPU'][cpu]=dict(source=store('cpu/'+cpu+'.bin',cb),AST=store('cpu/'+cpu+'.json',ast))
        cat['particles'].append(dict(tag=particle,source=store('particle/'+particle+'.bin',pb),
            slots={str(a):f'{struct.unpack_from("<I",pb,a)[0]:08X}' for a in [0,8,12,20,24]}))
    # CPU byte154=1 is an original model draw, not a generated billboard.
    # Follow particle+40 Hash64 through its current typed container and retain
    # the actual source model, all mesh declarations and buffer payloads.
    resolution=json.loads((ev/'mode2-model-current-hash64.json').read_bytes())
    assert resolution['before_after_source_unchanged']
    assert [(r['requested_hash64'],r['target'],r['current_target_verified']) for r in resolution['records']]==[('2E864CCA3E970000','80D89C95',True)]
    container=(ev/'mode2-model-container-current/raw/80D89C95.bin').read_bytes()
    rows=base.array(container,16,4)
    assert len(rows)==1 and base.u32(container,rows[0])==0x80D89C94
    model_raw=(ev/'mode2-model-header-current/raw/80D89C94.bin').read_bytes()
    exported=json.loads((ev/'mode2-model-buffers-current/complete_model_buffers.json').read_text(encoding='utf-8-sig'))
    assert [r['model'] for r in exported['models']]==['80D89C94']
    model=exported['models'][0];assert hashlib.sha256(model_raw).hexdigest()==model['model_sha256']
    mesh=model['meshes'][0];part=mesh['parts'][0]
    assert len(model['meshes'])==1 and part['primitive_type']==3 and part['index_count']==5760 and part['index_offset']==0
    assert {r['role']:r['tag'] for r in mesh['buffers']}=={'vertex0':'80D89C91','indices':'80D89C93'}
    assert mesh['input_layout_per_stage']==[12]*24
    buffers={r['tag']:r for r in exported['buffers']};assert set(buffers)=={'80D89C91','80D89C93'}
    for tag,payload_tag in [('80D89C91','80D89C90'),('80D89C93','80D89C92')]:
        r=buffers[tag];header=Path(r['header']).read_bytes();payload=Path(r['payload']).read_bytes()
        assert header==(ev/'mode2-model-buffer-header-current/raw'/(tag+'.bin')).read_bytes()
        assert payload==(ev/'mode2-model-buffer-payload-current/raw'/(payload_tag+'.bin')).read_bytes()
        assert hashlib.sha256(header).hexdigest()==r['header_sha256'] and hashlib.sha256(payload).hexdigest()==r['payload_sha256']
        cat['model_buffers'][tag]=dict(stride=r['stride'] or 0,
            header=store('model_buffer/'+tag+'_header.bin',header),payload=store('model_buffer/'+tag+'_payload.bin',payload))
    vertices=Path(buffers['80D89C91']['payload']).read_bytes();indices=Path(buffers['80D89C93']['payload']).read_bytes()
    assert buffers['80D89C91']['stride']==32 and len(vertices)==35776 and len(indices)==11520
    assert max(struct.unpack('<5760H',indices))<len(vertices)//32
    model_definition=dict(model='80D89C94',source=store('model/80D89C94.bin',model_raw),meshes=model['meshes'],
        source_model_scale=list(struct.unpack_from('<4f',model_raw,80)),
        source_model_translation=list(struct.unpack_from('<4f',model_raw,96)),
        source_UV_transform=list(struct.unpack_from('<4f',model_raw,112)),model_transform_applied=False,UV_flipped=False)
    cat['models']['80D89C94']=store('model/80D89C94.json',model_definition)
    bindings=[]
    for work,particle,cpu,material,selector in PAIRS:
        pb=(ev/'mode2-particles-current/raw'/(particle+'.bin')).read_bytes()
        assert struct.unpack_from('<Q',pb,40)[0]==0x2E864CCA3E970000
        bindings.append(dict(work=work,particle=particle,CPU=cpu,geometry_mode=1,hash64_offset=40,hash64='2E864CCA3E970000',
            container='80D89C95',container_sha256=hashlib.sha256(container).hexdigest(),container_model_row=rows[0],model='80D89C94',
            model_source_sha256=model['model_sha256'],selected_mesh=0,selected_part=0,original_layout=12,
            primitive_type=3,index_count=5760,vertex_buffer='80D89C91',index_buffer='80D89C93',
            current_original_model_and_buffers_verified=True))
    geometry=dict(schema=1,particle_models={r[1]:'80D89C94' for r in PAIRS},source_mesh_bindings=bindings,
        model_container=store('model/80D89C95.bin',container),no_replacement_geometry=True)
    cat['parameters']['burning_maul_mode2_geometry']=store('parameter/geometry.json',geometry)
    timeline=json.loads((assets/'native_skills/burning_maul_cast/source_run1/parameter/timeline.json').read_bytes())['sequences'][0]
    runtimes=base.array(raw,base.resource(raw,16)[1]+0xD0,48);emitters=[]
    for work,particle,cpu,material,selector in PAIRS:
        w=next(v for v in timeline['works'] if v['index']==work);at=w['offset']
        assert raw[at+28]==4 and w['configured_duration_range']==[5.,5.]
        assert struct.unpack_from('<i',raw,at+40)[0]==1
        row=at+64+struct.unpack_from('<q',raw,at+48)[0]
        header=row+16+struct.unpack_from('<q',raw,row+8)[0]
        assert base.u32(raw,row)==1 and list(raw[header+8:header+9])==[selector]
        assert base.u32(raw,row+16)==int(particle,16) and struct.unpack_from('<i',raw,row+20)[0]==-1
        p=runtimes[work]+32;p+=struct.unpack_from('<q',raw,p)[0]
        emitters.append(dict(sequence='80C3B374',work_index=work,source_offset=at,source=pin(native_raw/'80C3B374.bin'),
            original56=raw[at:at+56].hex(),runtime40=raw[p:p+40].hex(),runtime_schema=f'{base.u32(raw,p-4):08X}',
            particles=[dict(ordinal=0,source_offset=row,pose_definition_offset=header,original24=raw[row:row+24].hex(),
                source_location_count=1,selectors=[selector],particle=particle,dynamic_index=-1)]))
    contract=dict(schema=1,item=2747500760,sequence='80C3B374',particle_works=[41,42,43],works=emitters,
        source_inputs=['8B399753','5033FF29'],native_getter=dict(channel='5033FF29',root_source=pin(native_raw/'80C3B34B.bin'),
            root_property_offset=0x47A8,accessor=pin(accessor),owner_schema='80802E05',selector=8,callback='00B049B0',
            value='decoded runtime protected2C0, broadcast float4',polling='runtime byte963',native_image_sha256=IMAGE_SHA,
            method_table_rva='02393EF0',instruction_checks=proof,original_2C0_writer_recovered=False),
        MC_adapter=dict(policy='SAME_PAID_MAUL_AUTHORITATIVE_REMAINING_FRACTION',native_2C0_units_recovered=False,
            source_value='same owner/cast GuardianRoamingSuperStatePacket remaining/maximum; source-clock elapsed subtracted once',
            absent='wait for an actual same-cast sample; retain its last value across packet retirement until actual END/STOP',
            actual_END_or_STOP=0,root_4F66_zero_aliased=False,constant_fallback=False),
        geometry_mode=1,required_geometry_parameter='burning_maul_mode2_geometry',adjacency_history_required=False,original_repeat_duration_seconds=5,
        untouched=['accepted grip','models','body actions','96B4D901 held gate'],visual_acceptance_passed=False)
    cat['parameters']['burning_maul_mode2']=store('parameter/mode2.json',contract)
    cat['scope']+='; own W41/W42/W43 source particles with explicit same-paid-cast remaining-fraction MC bridge; native2C0 writer not recovered'
    files['catalog.json']=enc(cat);sha=hashlib.sha256(files['catalog.json']).hexdigest()
    dest=assets/PREFIX if install else ev/'staged'/PREFIX
    for name,data in files.items():
        p=dest/name;p.parent.mkdir(parents=True,exist_ok=True)
        if p.exists():assert p.read_bytes()==data,('Current immutable Maul mode2 bytes differ',p)
        else:p.write_bytes(data)
    if install:
        p=ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeBurningMaulSustainSourceAssetPins.java'
        p.write_text('package com.atlanticpho.destiny2mod.client.render;\n/** Own W41-45 source particles; protected2C0 remains an explicit MC bridge. */\nfinal class NativeBurningMaulSustainSourceAssetPins {\n static final String CATALOG="destiny2mod:'+PREFIX+'catalog.json";\n static final String SHA256="'+sha+'";\n private NativeBurningMaulSustainSourceAssetPins(){}\n}\n',encoding='utf8')
    (ev/'mode2-receipt.json').write_bytes(enc(dict(catalog_sha256=sha,files=len(files),new_bytes=sum(map(len,files.values())),
        source_stages=6,new_textures=0,particle_works=[41,42,43],original_geometry1_bindings=3,original_models=1,original_model_buffers=2,
        native_2C0_writer_recovered=False,
        actual_remaining_fraction_bridge=True,production_installed=install,MC_or_Gradle_run=False)))
    print(dict(catalog_sha256=sha,files=len(files),new_bytes=sum(map(len,files.values())),production_installed=install))

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--evidence',type=Path,required=True);p.add_argument('--install',action='store_true')
    a=p.parse_args();build(a.evidence.resolve(),a.install)
