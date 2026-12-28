"""Stage the AFF7 particle/optical dependency closure with original Work indices.

The source folder is a hash-locked extraction; runtime state is not generated
here. W25 surface query remains separate from the beam's direct world layers.
"""
import argparse, hashlib, json, struct
from pathlib import Path
from stage_arc_warlock_layers import read, pinned, phase


def stage(source, assets):
    followup=source.parent/'arc-small-abilities/warlock-fx-next/followup'
    raw=followup/'remaining-source/aff7-extra'
    original=followup/'seven-layer-integration'
    target=assets/'native_skills/arc/warlock_sustain_layers'
    catalog=read(target/'catalog.json');written=[]
    def store(name,value):
        data=value if isinstance(value,bytes) else (json.dumps(value,ensure_ascii=False,separators=(',',':'),allow_nan=False)+'\n').encode()
        path=target/name;path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
        pin=dict(resource='destiny2mod:'+path.relative_to(assets).as_posix(),bytes=len(data),sha256=hashlib.sha256(data).hexdigest())
        written.append(pin);return pin
    for row in read(raw/'dependencies.json'):
        tag=row['tag'];data=(raw/'particles/raw'/f'{tag}.bin').read_bytes()
        assert hashlib.sha256(data).hexdigest()==row['sha256']
        catalog['particles']=[p for p in catalog['particles'] if p['tag']!=tag]
        catalog['particles'].append(dict(tag=tag,slots=row['slots'],source=store(f'particle/{tag.lower()}.bin',data)))
        cpu=row['slots']['0'];data=(raw/'programs/raw'/f'{cpu}.bin').read_bytes();ast=read(raw/'programs'/f'{cpu}.json')
        assert ast['source_sha256']==hashlib.sha256(data).hexdigest()
        catalog['CPU'][cpu]=dict(source=store(f'cpu/{cpu.lower()}.bin',data),AST=store(f'cpu/{cpu.lower()}.json',ast))
    for folder in ('converted','aux-converted','compute-converted'):
        translated=read(source/folder/'stages.json')
        assert not translated['errors'] and all(r['converted'] for r in translated['rows'])
        for row in translated['rows']:
            catalog['stages']=[r for r in catalog['stages'] if (r['material'],r['stage'])!=(row['material'],row['stage'])]
            entry={k:row[k] for k in ('material','stage','material_stage','TFX','ABI','original_metadata','source_DXBC')}
            entry.update(body_sha256=row['translated_body']['sha256'],exact_material_bits_present=True,
                wrapper=store('shader/'+row['material'].lower()+'_'+row['stage'].lower()+'.glsl',pinned(row['wrapper'])))
            catalog['stages'].append(entry)
    required={(row['slots'][str(slot)],stage)
              for row in read(raw/'dependencies.json')
              for slot,stage in ((4,'Compute'),(8,'Compute'),(12,'Compute'),(20,'Compute'),(24,'Vertex'),(24,'Pixel'))
              if row['slots'][str(slot)]!='FFFFFFFF'}
    actual={(row['material'],row['stage']) for row in catalog['stages']}
    assert required<=actual, ('Missing original particle stages',sorted(required-actual))
    for folder in ('texture-upload','aux-texture-upload'):
        for row in read(source/folder/'report.json')['rows']:
            entry=dict(row);tag=row['tag']
            entry['upload_payload']=store(f'texture/{tag.lower()}.bin',pinned(row['upload_payload']))
            entry['source_header_payload']=store(f'texture/{tag.lower()}_header.bin',pinned(row['source_header']))
            catalog['textures'][tag]=entry
    auxiliary=read(source/'auxiliary-dependencies.json')
    for tag in auxiliary['parameters']:
        catalog['parameters'][tag]=store(f'parameter/{tag.lower()}.json',read(source/'parameters'/f'{tag}.json'))
    # Current source model bytes are checked against the already prepared shared
    # mesh. Bind the two actual particle references without duplicating geometry.
    shared=read(assets/'native_skills/arc/small_abilities/catalog.json')
    models=read(source/'model-buffers/complete_model_buffers.json')
    for row in models['models']:
        existing=read(assets/shared['models'][row['model']]['resource'].split(':',1)[1])
        assert existing['model_sha256']==row['model_sha256'], 'Shared mesh source version differs'
    selected={0,1,2,4,5,6,8,9,10,11,12,13,14,15,16,17,18,20,21,22,23,24,26,27}
    phases=read(target/'phase_sequences.json');previous=next(r for r in phases['rows'] if r['phase']=='chaos_main')
    projected=phase(original,'80C3AFF7',1081893461,'chaos_main',selected)
    previous.update(sequence=projected['sequence'],timing_only=projected['timing_only'],auxiliary_works=[5,10,11])
    graph=read(source/'extra-input-graphs.json')['80C3AFF9']
    for key in ('B0E7CFA3','BF8A2A4B'):
        channel=graph['channels'][key]
        assert channel['status']=='engine_leaf' and not channel['bytecode']
        assert any(row['target_hash']==key for row in graph['namespace_tables']['parent'])
        previous['flight_inputs'][key]=list(struct.unpack('<4f',bytes.fromhex(channel['descriptor_hex'])[:16]))
    previous['input_provenance']={'optional_parent_imports':['B0E7CFA3','BF8A2A4B'],
        'graph':'80C3AFF9','graph_sha256':graph['sha256'],
        'policy':'Preserve original unbound import initial values. No MC activity modifier or inferred native producer.'}
    store('phase_sequences.json',phases)
    emitters=read(target/'emitters.json')
    emitters['works']=[r for r in emitters['works'] if r['sequence']!='80C3AFF7']
    emitters['works'] += [r for r in read(original/'native_emitters.json')['works'] if r['sequence']=='80C3AFF7' and r['work_index'] in selected]
    emitters.setdefault('particle_models',{}).update({r['particle']:r['model'] for r in read(source/'model-map/particle_models/models.json')})
    catalog['parameters']['arc_warlock_layer_emitters']=store('emitters.json',emitters)
    body=assets/'native_skills/arc/stormtrance_body';bodycat=read(body/'catalog.json')
    pin=bodycat['parameters']['arc_storm_sustain_lights'];path=assets/pin['resource'].split(':',1)[1]
    aux=read(path);aux['works']=[r for r in aux['works'] if r['sequence']!='80C3AFF7']+auxiliary['works']
    payload=(json.dumps(aux,separators=(',',':'),ensure_ascii=False)+'\n').encode();path.write_bytes(payload)
    bodycat['parameters']['arc_storm_sustain_lights']=dict(resource=pin['resource'],bytes=len(payload),sha256=hashlib.sha256(payload).hexdigest())
    (body/'catalog.json').write_text(json.dumps(bodycat,separators=(',',':'))+'\n',encoding='utf8')
    store('catalog.json',catalog)
    java=assets.parents[2]/'java/com/atlanticpho/destiny2mod/client/render/NativeSolarSourceAssets.java'
    # Update only catalog pins already present in this owner; no asset preload list.
    import re
    text=java.read_text(encoding='utf8')
    for folder in ('warlock_sustain_layers','stormtrance_body'):
        cat=assets/'native_skills/arc'/folder/'catalog.json';digest=hashlib.sha256(cat.read_bytes()).hexdigest()
        pattern=r'("destiny2mod:native_skills/arc/'+folder+r'/catalog.json"\),\s*")[0-9a-f]{64}(")'
        text,count=re.subn(pattern,lambda m:m[1]+digest+m[2],text)
        assert count==1,(folder,count)
    java.write_text(text,encoding='utf8')
    (source/'staged.json').write_text(json.dumps(dict(files=written,selected_works=sorted(selected),surface_query_integrated=False,photon_verified=False),indent=2)+'\n',encoding='utf8')
    return len(written)


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--source',type=Path,required=True);parser.add_argument('--assets',type=Path,required=True)
    args=parser.parse_args();print('Staged',stage(args.source.resolve(),args.assets.resolve()),'resources')
