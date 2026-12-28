"""Owned audio for the current-native actor assembly, without legacy pose export."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,shutil
from pathlib import Path
from current_weapon_motion import np
from source_motion import read,write,sha
from bind_native_audio import bind,apply_timeline
from source_weapon_audio import build

REPO=_project_path(Path(__file__)).resolve().parents[2]
PW='C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/native/powershell/pwsh.EXE'
GAME='E:/SteamLibrary/steamapps/common/Destiny 2';CHARM='D:/download/Charm_Latest'
WWISER=_project_path(REPO/'build/weapon-tools/wwiser/wwiser.py');VGM=_project_path(Path(CHARM))/'ThirdParty/vgmstream/vgmstream-cli.exe'

def run(root,*,game=GAME,charm=CHARM,powershell=PW,vgmstream=VGM,wwiser=WWISER):
    root=_project_path(Path(root));slug='weapon_'+root.name;out=_project_path(root/'converted/current_runtime')
    document=read(out/'animations'/f'{slug}.animation.json')
    report=read(_project_path(root/'current_complete_motion/runtime_v2/decode_report.json'))
    runtime=read(out/'native'/f'{slug}_runtime.json')
    if sha((_project_path(root/'current_complete_motion/runtime_v2/decode_report.json')).read_bytes())!=runtime['current_complete_pose']['report_sha256']:
        raise ValueError('Current complete pose receipt differs')
    native=dict(format_version='1.8.0',animations={k:v for k,v in document['animations'].items() if k.startswith('native.')})
    path=_project_path(root/'converted/animations'/f'{slug}_player.animation.json');write(path,native)
    audio=bind(root,slug,wwiser,vgmstream,game,charm,powershell,True,'player')
    updated=apply_timeline(native,audio['timelines'])
    document['animations'].update(updated['animations']);write(out/'animations'/f'{slug}.animation.json',document)
    shutil.copytree(_project_path(root/'converted/sounds'),out/'sounds',dirs_exist_ok=True)
    shutil.copy2(_project_path(root/'converted/sounds.json'),out/'sounds.json')
    result=build(root,slug,game,charm,powershell,str(vgmstream),str(wwiser),out)
    display=read(out/'display/guns'/f'{slug}_display.json');display.update(read(out/'native'/f'{slug}_display_fragment.json'))
    write(out/'display/guns'/f'{slug}_display.json',display)
    print('CURRENT_AUDIO',root.name,audio['bound_markers'],len(audio['unresolved_source_markers']),len(result['files']),flush=True)
    return result

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('root',type=Path)
    p.add_argument('--game',default=GAME);p.add_argument('--charm',default=CHARM);p.add_argument('--powershell',default=PW)
    p.add_argument('--vgmstream',type=Path,default=VGM);p.add_argument('--wwiser',type=Path,default=WWISER)
    a=p.parse_args();run(a.root,game=a.game,charm=a.charm,powershell=a.powershell,vgmstream=a.vgmstream,wwiser=a.wwiser)
