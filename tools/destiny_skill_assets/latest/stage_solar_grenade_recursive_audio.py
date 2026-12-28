"""Preserve all actual owned audio banks/events/media without playing or choosing.

Source HIRC selection, parent records, random/sequence parameters and source
IDs remain exact XML. A missing media source is an open dependency, not silence.
"""
import argparse
from pathlib import Path
import xml.etree.ElementTree as ET
import prepare_solar_grenade_field_owner as base
import export_solar_grenade_full_geometry_sources as geometry
from bind_mountaintop_audio import field
from source_sound_events import decode

def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--queue',type=Path,required=True);p.add_argument('--raw',type=Path,action='append',required=True)
    p.add_argument('--xml',type=Path,action='append',required=True);p.add_argument('--media',type=Path,action='append',default=[])
    p.add_argument('--extra-sound',type=Path,action='append',default=[])
    p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh recursive owned audio evidence required')
    a.out.mkdir(parents=True);queue=base.read(a.queue);rows=[];wanted=set();all_sources=set();missing=[]
    definitions=queue['definitions']+[dict(role='sound_definition',tag=f.stem,source=base.ref(f))for f in a.extra_sound]
    for definition in definitions:
        if definition['role']!='sound_definition':continue
        sound=Path(definition['source']['path']);data=base.raw(sound);bank=f'{base.u32(data,24):08X}'
        bankpath=next(folder/(bank+'.bin')for folder in a.raw if Path(base.wp(folder/(bank+'.bin'))).exists())
        xmlpath=next(folder/(bank+'.xml')for folder in a.xml if Path(base.wp(folder/(bank+'.xml'))).exists())
        root=ET.fromstring('<banks>'+base.raw(xmlpath).decode()+'</banks>')
        nodes={field(n,'ulID'):n for n in root.findall('.//object[@name="HircChunk"]/list/object')}
        binding=decode(data,base.read(sound.with_suffix('.json')),nodes,bank)
        graph=[];media=[]
        for ident,node in nodes.items():
            path=a.out/'HIRC'/bank/(f'{ident:08X}.xml')
            geometry.write_bytes(path,ET.tostring(node,encoding='utf8'))
            graph.append(dict(id=f'{ident:08X}',kind=node.get('name'),exact_source_XML=base.ref(path)))
            if node.get('name')!='CAkSound':continue
            source=field(node,'sourceID');all_sources.add(source);matches=[]
            plugin=field(node,'ulPluginID');stream=field(node,'StreamType')
            memory_size=field(node,'uInMemoryMediaSize');source_bits=field(node,'uSourceBits')
            plugin_size=field(node,'uSize') if node.find('.//field[@name="uSize"]')is not None else None
            # These source records explicitly instantiate the native Silence
            # generator (company0/source101), with no media payload. Preserve
            # its original HIRC and timing; do not invent a silent WEM file.
            no_media_generator=plugin==0x00650002 and stream==0 and memory_size==0 and source_bits==0 and plugin_size==0
            if not no_media_generator:wanted.add(source)
            for folder in a.media:
                for meta in folder.glob('*.json'):
                    m=base.read(meta)
                    if m.get('metadata',{}).get('Reference',{}).get('Hash32')==source:matches.append(meta.with_suffix('.bin'))
            bysha={base.ref(m)['sha256']:m for m in matches}
            if len(bysha)>1:raise ValueError(f'Ambiguous actual source media {source:08X}')
            row=dict(sound=f'{ident:08X}',source_id=f'{source:08X}',source_ID_field='CAkBankSourceData.sourceID',media_static_closed=False,
                original_plugin_id=f'{plugin:08X}',original_StreamType=stream,original_source_bits=source_bits,
                original_in_memory_size=memory_size,original_plugin_size=plugin_size,media_file_required=not no_media_generator)
            if no_media_generator:
                assert not bysha
                row.update(media_static_closed=True,source_kind='original_Wwise_Silence_generator',
                    original_generator_HIRC=base.ref(a.out/'HIRC'/bank/(f'{ident:08X}.xml')),replacement_media_generated=False)
            elif bysha:
                original=next(iter(bysha.values()));target=a.out/'media'/(original.stem+'.wem')
                if not Path(base.wp(target)).exists():geometry.write_bytes(target,base.raw(original))
                assert base.ref(original)['sha256']==base.ref(target)['sha256']
                row.update(original_media=base.ref(original),copied_WEM=base.ref(target),media_static_closed=True)
            else:missing.append(dict(bank=bank,**row))
            media.append(row)
        target=a.out/'banks'/(bank+'.bnk');geometry.write_bytes(target,base.raw(bankpath))
        rows.append(dict(sound=definition['tag'],source_sound=base.ref(sound),source_bank=base.ref(bankpath),copied_bank=base.ref(target),
            parsed_XML=base.ref(xmlpath),binding=binding,HIRC_nodes=graph,media=media,
            source_bank_full_HIRC_preserved=True,random_selection_or_seek_evaluated=False))
    base.save(a.out/'report.json',dict(item=2216698406,tool=base.ref(__file__),queue=base.ref(a.queue),rows=rows,
        sound_count=len(rows),media_reference_count=sum(len(r['media'])for r in rows),unique_source_IDs=len(all_sources),unique_source_media_IDs=len(wanted),
        missing_media=missing,owned_bank_events_media_static_closed=not missing,shared_audio_DSP_RTPC_bus_inputs_not_synthesized=True,
        selection_evaluated=False,playback_executed=False,source_only=True,complete_skill=False,whole_skill_test_allowed=False,
        compiled=False,VM_run=False,GL_run=False,MC_run=False,runtime_admitted=False))
    (a.out/'source_media_ids.txt').write_text('\n'.join(f'{i:08X}'for i in sorted(wanted))+'\n',encoding='ascii')
    print(dict(sounds=len(rows),source_media_IDs=len(wanted),missing_media=len(missing),playback_executed=False))

if __name__=='__main__':main()
