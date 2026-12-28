"""Compile selected owned exotic descriptors with explicit MC lifecycle roles.

Selection keeps the original sequence nodes, bank entry/companion and media.
MC states schedule these events; unlabelled D2 producers and DSP remain gaps.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import sys,struct,shutil,subprocess,xml.etree.ElementTree as ET
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(ROOT/'tools/destiny_skill_assets/latest'))]
from source_motion import read,write,sha
from source_weapon_audio import sequence_sounds,PERSPECTIVE,VIEWS,ENVIRONMENT,ENVIRONMENTS,action_graph
from source_sound_events import decode as binding
from source_audio_dependencies import Dependencies
from native_audio_runtime import layers
from bind_mountaintop_audio import field
from inspect_clips import array
from audio_encoding import write_vorbis
import soundfile as sf

BASE=_project_path(Path('E:/A1/weapons/renegades_20261018'))
PW='C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/native/powershell/pwsh.EXE'
CHARM='D:/download/Charm_Latest';GAME='E:/SteamLibrary/steamapps/common/Destiny 2'
ROLES={
 '1685137410':{'charge_1':'80D4FC1B','charge_2':'80D508AF','charge_3':'80D51F43','heat_warning':'80D51F87'},
 '3049715579':{'ignite':'811E6154','hum':'811E615D','retract':'811E6143','catch':'811E6152'},
 '4284533075':{'firing_inside':'80D4CCC3','firing_outside':'80D4CCC3'},
}
HEAT_IDS=['3146657388','3146657389','3984776322','1419158093','2819552809','3210792817','1863583117','2873508409','71057630','4062069077','954563454']
for ident in HEAT_IDS:ROLES[ident]={}

def compile(ident,destination):
 root=_project_path(BASE/ident);out=_project_path(root/'converted/exotic_audio_v2');out.mkdir(parents=True,exist_ok=True)
 source=_project_path(root/'source');paths={p.stem:p for p in source.rglob('*.bin') if p.with_suffix('.json').exists()};links={}
 for p in source.rglob('*links.json'):
  for row in read(p):
   if 'hash64'in row:links[row['hash64']]=row['target']
 seq={o['component']:sequence_sounds(paths[o['component']].read_bytes(),links) for o in read(source/'effect_owners.json')['owners']}
 if ident in HEAT_IDS or ident=='1685137410':
  selected=[]
  for component,rows in seq.items():
   b=paths[component].read_bytes()
   for n in rows:
    gates=[struct.unpack_from('<ffII',b,p['offset']+64)for p in n['parent_chain']if p['schema']=='808091D9']
    if len(gates)==1 and gates[0][3]==0xCD887E17 and abs(gates[0][0]-.9999)<1e-6:
     if any(p['schema']not in ('808091E3','808091D9')or not 0<=p['start']<=2 or p.get('start_predicate')or p.get('finish_predicate')for p in n['parent_chain']):raise ValueError('Unsupported overheat ancestry')
     selected.append(n['sound'])
  if len(selected)!=1:raise ValueError('No unique source overheat voice '+ident)
  ROLES[ident]['overheat']=selected[0]
 def raw(tag):
  p=paths.get(tag,source/'audio_dependencies/raw'/(tag+'.bin'))
  if sha(p.read_bytes())!=read(p.with_suffix('.json'))['sha256'].lower():raise ValueError('Changed audio source '+tag)
  return p
 banks={s:f'{struct.unpack_from("<I",raw(s).read_bytes(),24)[0]:08X}'for s in ROLES[ident].values()}
 needed=set(banks.values())
 for s in banks:
  b=raw(s).read_bytes();needed.update(f'{struct.unpack_from("<I",b,at)[0]:08X}'for at in array(b,32,4))
 extracted=out/'extracted'
 for p in extracted.glob('raw/*.bin'):
  if p.with_suffix('.json').exists():paths[p.stem]=p
 missing=needed-paths.keys()
 if missing:
  request=out/'needed-tags.txt';request.write_text('\n'.join(sorted(missing))+'\n')
  subprocess.run([PW,'-NoProfile','-File',str(_project_path(ROOT/'tools/weapon_pipeline/charm_bridge.ps1')),'-Action','tags','-TagList',str(request),'-OutputDirectory',str(extracted)],check=True)
  paths.update({p.stem:p for p in extracted.glob('raw/*.bin')})
 evidence=out/'evidence';evidence.mkdir(exist_ok=True)
 for b in set(banks.values()):shutil.copy2(raw(b),evidence/(b+'.bnk'))
 xml=evidence/'banks.xml'
 cache=source/'audio_sequences/runtime_banks.xml'
 if cache.exists():
  cached=ET.fromstring('<banks>'+cache.read_text(encoding='utf8')+'</banks>')
  subset=[b for b in cached if _project_path(Path(b.get('filename'))).stem in banks.values()]
  if {_project_path(Path(b.get('filename'))).stem for b in subset}==set(banks.values()):
   for bank in banks.values():
    if sha((source/'audio_sequences'/(bank+'.bnk')).read_bytes())!=sha(raw(bank).read_bytes()):raise ValueError('Cached Wwise source drift')
   xml.write_text('\n'.join(ET.tostring(b,encoding='unicode')for b in subset),encoding='utf8')
   cache=None
 if cache is not None:
  subprocess.run([sys.executable,str(_project_path(ROOT/'build/weapon-tools/wwiser/wwiser.py')),'-d','xml','-dn',str(xml.with_suffix('')),*[str(evidence/(b+'.bnk'))for b in sorted(set(banks.values()))]],check=True)
 tree=ET.fromstring('<banks>'+xml.read_text(encoding='utf8')+'</banks>')
 nodes={_project_path(Path(b.get('filename'))).stem:{field(n,'ulID'):n for n in b.findall('./object[@name="HircChunk"]/list/object')}for b in tree}
 deps=Dependencies(source,nodes,raw,GAME,CHARM,PW,_project_path(ROOT/'build/weapon-tools/wwiser/wwiser.py'))
 media={}
 for s in banks:
  b=raw(s).read_bytes()
  for at in array(b,32,4):
   tag=f'{struct.unpack_from("<I",b,at)[0]:08X}'
   media[read(raw(tag).with_suffix('.json'))['metadata']['Reference']['Hash32']]=tag
 definitions={};files={};roles={}
 for role,sound in ROLES[ident].items():
  ns=deps.view(banks[sound]);desc=binding(raw(sound).read_bytes(),read(raw(sound).with_suffix('.json')),ns,banks[sound])
  owned=[dict(sequence=c,sequence_sha256=sha(raw(c).read_bytes()),node=n)for c,rows in seq.items()for n in rows if n['sound']==sound]
  if not owned:raise ValueError('No owned sequence node '+sound)
  result=dict(sound=sound,descriptor_sha256=sha(raw(sound).read_bytes()),bank=banks[sound],binding=desc,owned_nodes=owned,views={})
  if role=='overheat':
   delays={n['node']['start']+sum(p['start']for p in n['node']['parent_chain'])for n in owned}
   if len(delays)!=1:raise ValueError('Ambiguous overheat source delay')
   result['delay_seconds']=delays.pop();result['delay_adapter']='MC overheat rising edge schedules this source delay, cancelled by stow/death; native sequence flags are not executed'
  for view,perspective in VIEWS.items():
   stages={}
   for phase,event in [('entry',desc['entry_event']),('exit',desc.get('companion_event'))]:
    voices=[]
    if event:
     plays=[];stops=[]
     for ref in ns[int(event,16)].findall('.//field[@name="ulActionID"]'):
      action=ns[int(ref.get('value'))];kind=action.get('name');target=field(action,'idExt')
      if kind=='CAkActionPlay':plays.append(target)
      elif kind in ('CAkActionStop','CAkActionBreak'):stops.append(target)
      elif kind=='CAkActionSeek':
       result.setdefault('unexecuted_seek',[]).append(dict(phase=phase,target=target,source_xml=ET.tostring(action,encoding='unicode'),mc_adapter='Start the owned continuous PCM at zero; original random phase seek remains unexecuted'))
      elif kind=='CAkActionSetAkProp' and field(action,'ulActionType')==0x0B03:
       if any(float(x.get('value'))!=0 for x in action.findall('.//object[@name="RandomizerModifier"]/field')):raise ValueError('Nonzero ResetVolume')
       result.setdefault('reset_volume',[]).append(dict(phase=phase,target=target,source_xml=ET.tostring(action,encoding='unicode'),adapter='Fresh MC voice starts with the original static gain; no prior object-volume override exists'))
      else:raise ValueError('Unsupported native action '+str(kind))
     result.setdefault('source_actions',{})[phase]=dict(play=plays,stop=stops)
     for target in plays:
      switches={PERSPECTIVE:perspective}
      if role.startswith('firing_'):switches[ENVIRONMENT]=ENVIRONMENTS[role.split('_')[1]]
      for node,selection in layers(ns,target,switches,allow_continuous=True,allow_silence=True):
       parents=[node]
       while parents[-1]!=target:
        parent=field(ns[parents[-1]],'DirectParentID')
        if parent in parents:raise ValueError('Cyclic static voice ancestry')
        ns[parent] # Resolve the actual owned parent before accepting its gain.
        parents.append(parent)
       deps.resolve_media({r['media']for r in selection},media)
       entries=[];gains=[];pitches=[]
       continuous=bool(field(ns[node],'bIsContinuous'))if ns[node].get('name')=='CAkRanSeqCntr' else False
       if continuous and len(selection)>1:raise ValueError('Continuous random sequence requires PCM queue '+sound)
       for leaf in selection:
        tag=media[leaf['media']];src=deps.path(tag);key=sha(src.read_bytes())+('_mono'if view=='remote'else'')
        dest=out/'sounds/by_content'/(key+'.ogg')
        if key not in files:
         wav=evidence/(tag+'.wav')
         if not wav.exists():
          wem=evidence/(tag+'.wem');shutil.copy2(src,wem)
          subprocess.run([CHARM+'/ThirdParty/vgmstream/vgmstream-cli.exe','-i','-D','2','-o',str(wav),str(wem)],check=True,stdout=subprocess.DEVNULL)
         pcm,rate=sf.read(wav,always_2d=True);dest.parent.mkdir(parents=True,exist_ok=True)
         write_vorbis(dest,pcm.mean(axis=1)if view=='remote'else pcm,rate)
         files[key]=dict(source=tag,source_sha256=sha(src.read_bytes()),sha256=sha(dest.read_bytes()),duration=len(pcm)/rate,channels=1 if view=='remote'else pcm.shape[1])
        entries.append(dict(name='destiny2_shared:by_content/'+key,stream=False))
        # Preserve static source gain/pitch along this particular playback path.
        volume=pitch=0.
        for n in dict.fromkeys([*parents,*leaf.get('path',[])]):
         for prop in ns[n].findall('.//object[@name="NodeInitialParams"]/object/list[@name="pProps"]/object'):
          value=prop.find('.//field[@name="pValue"]')
          if value is None:continue
          if field(prop,'pID')==0:volume+=float(value.get('value'))
          if field(prop,'pID')==1:pitch+=float(value.get('value'))
        entries[-1].update(volume=10**(volume/20),pitch=2**(pitch/1200))
       name=f'renegades_exotic.{ident}.{role}.{phase}.{view}.{node}'
       definitions[name]=dict(sounds=entries)
       voices.append(dict(event='destiny2_shared:'+name,loop=continuous,source_root=target,source_node=node,static_parent_path=parents,leaves=selection))
    stages[phase]=voices
   result['views'][view]=stages
  roles[role]=result
 # The OGG stream serial is randomized by libsndfile. A source-content key
 # must select one encoded file for every owner, not the last weapon's encode.
 # Accept an existing shared encode only after exact decoded-PCM comparison.
 pack=_project_path(Path(destination));shared=pack/'assets/destiny2_shared';shared.mkdir(parents=True,exist_ok=True)
 import numpy as np
 for key,record in files.items():
  local=out/'sounds/by_content'/(key+'.ogg');canonical=shared/'sounds/by_content'/(key+'.ogg')
  if canonical.exists() and sha(canonical.read_bytes())!=record['sha256']:
   previous,previous_rate=sf.read(canonical,always_2d=True);current,current_rate=sf.read(local,always_2d=True)
   if previous_rate!=current_rate or not np.array_equal(previous,current):raise ValueError('Shared audio PCM conflict '+key)
   shutil.copy2(canonical,local);record['sha256']=sha(canonical.read_bytes())
  else:
   canonical.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(local,canonical)
 profile=dict(schema=1,inventory_hash=int(ident),roles=roles,files=files,dependencies=deps.report(),
  scheduling='MC actual charge tier, heat, held/throw/catch lifecycle and confirmed firing; original sequence nodes and descriptor entry/companion identities retained',
  native_producers_recovered=False,native_mixer_dsp_executed=False)
 write(out/'profile.json',profile);write(out/'sounds.json',definitions)
 existing=read(shared/'sounds.json')if(shared/'sounds.json').exists()else{}
 existing.update(definitions);write(shared/'sounds.json',existing)
 shutil.copytree(out/'sounds',shared/'sounds',dirs_exist_ok=True)
 write(pack/'assets/destiny2_gunpack/native'/f'weapon_{ident}_exotic_audio.json',profile)
 print('EXOTIC_AUDIO',ident,len(roles),len(files),[(k,{v:[(x['loop'])for x in d['entry']]for v,d in r['views'].items()})for k,r in roles.items()],flush=True)
 return profile

if __name__=='__main__':
 import argparse
 p=argparse.ArgumentParser();p.add_argument('destination');p.add_argument('ids',nargs='*');a=p.parse_args()
 for ident in a.ids or ROLES:compile(ident,a.destination)
