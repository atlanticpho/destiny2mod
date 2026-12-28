"""Inspect actual source-bank audio consumers and owned object inputs only."""
import argparse,json,struct,xml.etree.ElementTree as ET
from pathlib import Path
from bind_mountaintop_audio import field
from source_object_channels import load
from source_sound_events import decode
from source_motion import read,sha

def fields(node):
    return {f.get('name'):dict(value=f.get('value'),label=f.get('valuefmt'),offset=f.get('offset')) for f in node.findall('.//field')}

def run(root,out):
    root=Path(root);out=Path(out);out.mkdir(parents=True,exist_ok=True)
    profile=read(root/'converted/source_sequence_audio_report.json')['profile'];graphs=load(root)
    banks=ET.fromstring('<banks>'+(root/'source/audio_sequences/runtime_banks.xml').read_text(encoding='utf8')+'</banks>')
    nodes={Path(b.get('filename')).stem:{field(n,'ulID'):n for n in b.findall('./object[@name="HircChunk"]/list/object')} for b in banks}
    consumers=[];needed=set();actions=[];playlists=[];binding_rows=[]
    for role in profile['voices']+profile['excluded']:
        bank=role['bank'];ns=nodes[bank];tag=role['sound'];source=root/'source/raw'/(tag+'.bin')
        binding=decode(source.read_bytes(),read(source.with_suffix('.json')),ns,bank);binding_rows.append(dict(sound=tag,binding=binding))
        for event_key in ('entry_event','companion_event'):
            if not binding.get(event_key):continue
            for ref in ns[int(binding[event_key],16)].findall('.//field[@name="ulActionID"]'):
                action=ns[int(ref.get('value'))];actions.append(dict(sound=tag,event_role=event_key,event=binding[event_key],kind=action.get('name'),id=field(action,'ulID'),fields=fields(action),source_xml=ET.tostring(action,encoding='unicode')))
        for view in role.get('views',{}).values():
            for voice in view['entry']+view['exit']:
                playlist=ns[voice['source_node']]
                if playlist.get('name')=='CAkRanSeqCntr':playlists.append(dict(sound=tag,node=voice['source_node'],fields=fields(playlist)))
                mixitems=[voice.get('mix',{})]+[c['mix'] for c in voice.get('choices',[])]
                for mix in mixitems:
                    for rtpc in mix.get('rtpc',[]):
                        element=ET.fromstring(rtpc['source_xml']);rtpcid=field(element,'RTPCID');key=f'{rtpcid:08X}';needed.add(key)
                        consumers.append(dict(sound=tag,voice=voice['source_node'],owner_node=rtpc['node'],key=key,fields=fields(element),points=[fields(p) for p in element.findall('.//object[@name="AkRTPCGraphPoint"]')]))
    owned={}
    def need(key):
        if key in owned:return
        matches=[(g,g['channels'][key]) for g in graphs if key in g['channels']]
        if len(matches)!=1:owned[key]=dict(status='no_unique_owned_channel',matches=len(matches));return
        graph,c=matches[0];owned[key]=dict(component=graph['component'],component_sha256=graph['sha256'],channel=c)
        for dependency in c['inputs']:need(dependency)
    for key in needed:need(key)
    raw=(root/'source/raw/80CF753E.bin').read_bytes();reset_gate=struct.unpack_from('<ffII',raw,5816+64)
    result=dict(source_root=str(root),bank_xml_sha256=sha((root/'source/audio_sequences/runtime_banks.xml').read_bytes()),bindings=binding_rows,actions=actions,playlists=playlists,rtpc_consumers=consumers,owned_inputs=owned,reset_volume_gate=dict(minimum=reset_gate[0],maximum=reset_gate[1],input_index=reset_gate[2],key=f'{reset_gate[3]:08X}'),numeric_labels_from_local_wwiser_may_be_stale=True)
    (out/'audio-consumers.json').write_text(json.dumps(result,indent=2),encoding='utf8')
    return dict(actions=len(actions),rtpc_consumers=len(consumers),owned_inputs={k:v.get('status','owned') for k,v in owned.items()},reset_gate=result['reset_volume_gate'])
if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('--root',required=True);p.add_argument('--out',required=True);a=p.parse_args();print(run(a.root,a.out))
