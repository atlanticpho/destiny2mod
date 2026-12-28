"""Project Solar's Work6 and explicitly selected contact sounds into MC media.

This is asset decoding, never event evaluation, playback, native execution or a test.
Keep raw action properties: bank150's old wwiser labels are not reliable here.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, hashlib, json, re, subprocess, sys
from pathlib import Path
import xml.etree.ElementTree as ET
ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(ROOT/'build/weapon-tools/python')), str(_project_path(ROOT/'tools/weapon_pipeline'))]
from bind_mountaintop_audio import field
from source_audio_rtpc import decode
from audio_encoding import write_vorbis

def pin(p):
    p=_project_path(Path(p)); b=p.read_bytes()
    return dict(path=str(p.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def readpin(p):
    assert pin(p['path'])['sha256']==p['sha256'],p
    return _project_path(Path(p['path']))
def value(n,k,default=None):
    f=n.find('.//field[@name="'+k+'"]')
    return default if f is None else float(f.get('value'))
def props(n,where):
    out={}
    for p in n.findall(where):
        v=p.find('.//field[@name="pValue"]')
        if v is not None:out[str(field(p,'pID'))]=float(v.get('value'))
    return out

def main():
    a=argparse.ArgumentParser(description=__doc__)
    a.add_argument('--audio',type=Path,required=True);a.add_argument('--out',type=Path,required=True)
    a.add_argument('--decode-media',action='store_true')
    a.add_argument('--reuse-media',type=Path,help='Reuse already decoded pinned assets without decoding again')
    a.add_argument('--extra-sound',action='append',default=[],help='Explicit source sound tag reached by an owned contact component')
    a.add_argument('--decode-missing-media',action='store_true',help='With --reuse-media, decode only newly selected source media')
    a.add_argument('--decoder',type=Path,default=_project_path(Path('D:/download/Charm_Latest/ThirdParty/vgmstream/vgmstream-cli.exe')))
    args=a.parse_args()
    if args.decode_media and args.reuse_media:raise ValueError('Decode or reuse, not both')
    if args.decode_missing_media and not args.reuse_media:raise ValueError('Missing-only conversion requires a pinned prior media report')
    prior_media={} if args.reuse_media is None else {m['id']:m for m in json.loads(args.reuse_media.read_text())['media']}
    if args.out.exists():raise FileExistsError('Fresh source conversion receipt required')
    args.out.mkdir(parents=True)
    catalog=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarWork6Sources.java')
    tags=set(re.findall(r'new NativeSolarWork6.Definition\(0x[0-9A-F]+,\s*\d+,\s*\d+,\s*0x([0-9A-F]+)',catalog.read_text()))
    # Generator formatting has no semantic meaning; the source tuples are pinned.
    if len(tags)!=10:raise ValueError('Expected exactly ten owned sound definitions, got '+str(tags))
    work_tags=set(tags)
    extras={tag.upper() for tag in args.extra_sound}
    if any(not re.fullmatch('[0-9A-F]{8}',tag) for tag in extras):raise ValueError('Explicit eight-digit source sound tags required')
    tags.update(extras)
    source=json.loads(args.audio.read_text());banks=[];media={};reports=[];rtpcs=set()
    absent=tags-{row['sound'] for row in source['rows']}
    if absent:raise ValueError('Selected sound lacks the pinned source bank: '+str(sorted(absent)))
    for row in source['rows']:
        if row['sound']not in tags:continue
        xml=ET.parse(readpin(row['parsed_XML'])).getroot();version=int(xml.get('version'))
        nodes={};raw={}
        for nr in row['HIRC_nodes']:
            n=ET.parse(readpin(nr['exact_source_XML'])).getroot();ident=f'{field(n,"ulID"):08X}';raw[ident]=n
            kind=n.get('name');r=dict(id=ident,kind=kind,parent=f'{int(value(n,"DirectParentID",0)):08X}',
                properties=props(n,'.//object[@name="NodeInitialParams"]/object/list[@name="pProps"]/object'))
            curves=[decode(c,version)for c in n.findall('.//object[@name="RTPC"]')]
            r['voice_curves']=[c for c in curves if c['property']in(0,1,42) and c['accumulation']in(1,2,3,5) and c['scaling']in(0,2)]
            r['other_source_properties']=[c for c in curves if c not in r['voice_curves']]
            rtpcs.update(c['parameter']for c in r['voice_curves'])
            if kind=='CAkSound':
                r['media']=f'{field(n,"sourceID"):08X}'
                r['silence']=field(n,'ulPluginID')==0x00650002
            elif kind=='CAkRanSeqCntr':
                r.update(mode=field(n,'eMode'),random_mode=field(n,'eRandomMode'),continuous=bool(field(n,'bIsContinuous')),
                    loops=field(n,'sLoopCount'),avoid=field(n,'wAvoidRepeatCount'),transition_mode=field(n,'eTransitionMode'),
                    transition_ms=value(n,'fTransitionTime'),choices=[dict(node=f'{field(c,"ulPlayID"):08X}',weight=field(c,'weight'))for c in n.findall('.//object[@name="AkPlaylistItem"]')])
                assert field(n,'sLoopModMin')==0 and field(n,'sLoopModMax')==0
                assert r['transition_mode']in(0,4) and r['mode']in(0,1) and r['random_mode']in(0,1)
            elif kind=='CAkSwitchCntr':
                r.update(group=f'{field(n,"ulGroupID"):08X}',default=f'{field(n,"ulDefaultSwitch"):08X}',switches={})
                for c in n.findall('.//object[@name="CAkSwitchPackage"]'):
                    r['switches'][f'{field(c,"ulSwitchID"):08X}']=[f'{int(f.get("value")):08X}'for f in c.findall('.//field[@name="NodeID"]')]
                if not r['switches']:raise ValueError('No switch rows '+ident)
            elif kind=='CAkLayerCntr':r['children']=[f'{int(f.get("value")):08X}'for f in n.findall('.//field[@name="ulChildID"]')]
            elif kind=='CAkEvent':r['actions']=[f'{int(f.get("value")):08X}'for f in n.findall('.//field[@name="ulActionID"]')]
            elif kind.startswith('CAkAction'):
                r.update(target=f'{field(n,"idExt"):08X}',action_properties=props(n,'./object[@name="ActionInitialValues"]/object/list[@name="pProps"]/object'),fade_curve=int(value(n,'eFadeCurve',4)))
                if kind=='CAkActionSeek':r.update(seek_relative=bool(field(n,'bIsSeekRelativeToDuration')),seek=value(n,'fSeekValue'),seek_min=value(n,'fSeekValueMin'),seek_max=value(n,'fSeekValueMax'),snap=field(n,'bSnapToNearestMarker'))
            nodes[ident]=r
        # Only entry/companion graph and parents participate; all other bank nodes remain source evidence.
        reachable=set();external_stops=set()
        def visit(k):
            if k=='00000000' or k in reachable:return
            if k not in nodes:raise ValueError('Selected audio dependency not present '+k)
            reachable.add(k);n=nodes[k]
            for c in n.get('actions',[])+n.get('children',[]):visit(c)
            for c in n.get('choices',[]):visit(c['node'])
            for cs in n.get('switches',{}).values():
                for c in cs:visit(c)
            if 'target'in n:
                if n['kind'] in ('CAkActionStop','CAkActionBreak') and n['target'] not in nodes:
                    # A stop request names an existing voice, not media to
                    # instantiate. Keep its exact target; the owned MC voice
                    # registry resolves it without importing unrelated banks.
                    external_stops.add(n['target'])
                else:visit(n['target'])
            if n['parent']in nodes:visit(n['parent'])
        binding=row['binding'];visit(binding['entry_event'])
        if binding['companion_event']:visit(binding['companion_event'])
        banks.append(dict(sound=row['sound'],binding=binding,bank_version=version,nodes={k:nodes[k]for k in sorted(reachable)}))
        wanted={nodes[k]['media']for k in reachable if 'media'in nodes[k]}
        for m in row['media']:
            if m['source_id']in wanted and m['media_file_required']:media[m['source_id']]=m['copied_WEM']
        reports.append(dict(sound=row['sound'],source_sound=row['source_sound'],source_bank=row['source_bank'],parsed_XML=row['parsed_XML'],selected_nodes=sorted(reachable),external_stop_targets=sorted(external_stops)))
    resources=_project_path(ROOT/'src/main/resources/assets/destiny2mod');output_media=[]
    for ident,original in sorted(media.items()):
        record=dict(id=ident,source_WEM=original,resource='destiny2mod:sounds/solar/2216698406/'+ident.lower()+'.ogg')
        reused=args.reuse_media is not None and ident in prior_media
        if reused:
            old=prior_media[ident]
            if old['source_WEM']['sha256']!=original['sha256']:raise ValueError('Changed source media '+ident)
            readpin(old['decoded_PCM']);readpin(old['mc_mono_OGG']);record.update(old)
        if args.reuse_media and not reused and not args.decode_missing_media:
            raise ValueError('Selected media is absent from prior receipt: '+ident)
        if args.decode_media or args.decode_missing_media and not reused:
            import soundfile as sf
            wem=readpin(original);wave=args.out/(ident+'.wav')
            result=subprocess.run([str(args.decoder),'-i','-D','2','-o',str(wave),str(wem)],capture_output=True,text=True,check=True)
            samples,rate=sf.read(wave,always_2d=True,dtype='float32')
            # MC spatial channels require mono. Preserve the layout-aware stereo decode separately.
            output=resources/'sounds/solar/2216698406'/(ident.lower()+'.ogg');output.parent.mkdir(parents=True,exist_ok=True)
            write_vorbis(output,samples.mean(axis=1),rate)
            record.update(decoded_PCM=pin(wave),mc_mono_OGG=pin(output),source_channels=samples.shape[1],frames=len(samples),sample_rate=rate,decoder_metadata=result.stdout)
        output_media.append(record)
    init=_project_path(Path('E:/A2/solar_audio_init_banks_XML_20261014_run1/80A605C4.xml'))
    defaults={}
    for p in ET.parse(init).getroot().findall('.//object[@name="RTPCRamping"]'):
        key=f'{field(p,"RTPC_ID"):08X}'
        if key in rtpcs:defaults[key]=dict(value=value(p,'fValue'),builtin=field(p,'eBindToBuiltInParam'),ramp=field(p,'rampType'))
    assert set(defaults)==rtpcs
    profile=dict(schema=1,item=2216698406,work_count=13,sound_definitions=banks,media=output_media,original_parameter_defaults=defaults,
        work_sound_tags=sorted(work_tags),contact_sound_tags=sorted(extras-work_tags),
        scope='Selected Work6 and explicitly owned contact entry/companion events; host spatialization/category/DSP are Minecraft adapters',
        rtpc_inputs=sorted(rtpcs),action_property_mapping={
            '58':dict(meaning='delay',source_unit='milliseconds',consumer='1DFF750 converts to sample ticks;1DFF100;1D946D0 queues by delay'),
            '59':dict(meaning='transition duration',source_unit='milliseconds',consumer='1DFF1C0;1E3DD4E transition time/fade curve pair')})
    target=resources/'solar/2216698406/audio.json';target.parent.mkdir(parents=True,exist_ok=True);target.write_text(json.dumps(profile,indent=2)+'\n')
    # One declared streaming event per media; preserve unrelated existing sound definitions.
    sounds=resources/'sounds.json';definitions=json.loads(sounds.read_text())if sounds.exists()else{}
    for m in output_media:definitions['solar.2216698406.'+m['id'].lower()]={'sounds':[{'name':'destiny2mod:solar/2216698406/'+m['id'].lower(),'stream':True}]}
    sounds.write_text(json.dumps(definitions,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    report=dict(item=2216698406,tool=pin(__file__),catalog=pin(catalog),source_audio=pin(args.audio),source_parameter_initializers=pin(init),rows=reports,profile=pin(target),media=output_media,
        sound_count=len(banks),media_count=len(media),asset_decode_only=True,selection_evaluated=False,playback_executed=False,compiled=False,VM_run=False,MC_run=False,whole_skill_test_allowed=False,
        host_adapter=['Mono spatial PCM from original layout-aware decode','MC listener/category/channel ownership replaces original mixer and buses'],
        reused_media=None if args.reuse_media is None else pin(args.reuse_media),
        extra_sound_tags=sorted(extras),
        required_remaining=['Whole grenade owner connection and full-skill validation after the no-test gate opens'],
        source_conversion=pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarMcAudioPlayback.java')))
    (args.out/'report.json').write_text(json.dumps(report,indent=2)+'\n');print(dict(sounds=len(banks),media=len(media),profile=str(target)))
if __name__=='__main__':main()
