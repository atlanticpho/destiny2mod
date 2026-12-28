"""Freeze source-only MC adapter evidence. No compilation, formula evaluation or playback."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, hashlib, json, struct
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
def pin(path):
    p=_project_path(Path(path));b=p.read_bytes()
    return dict(path=str(p.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--out',type=Path,required=True)
    args=parser.parse_args();args.out.mkdir(parents=True,exist_ok=False)
    java=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render')
    source=_project_path(Path('E:/A2/solar_audio_action_timing_static_20261014_run1'))
    evidence=[pin(p)for p in sorted(source.glob('*.asm'))]
    groups=[]
    for tag in ['80C31069','80C31163']:
        p=_project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run7/raw'))/(tag+'.bin');b=p.read_bytes();r=224
        groups.append(dict(tag=tag,source=pin(p),runtime4020=r,
            fields={hex(k):f'{struct.unpack_from("<I",b,r+k)[0]:08X}'for k in [0x954,0x958,0x470,0x494,0x928]},
            context364_3A8=b[r+0x364:r+0x3A8].hex(),mode4A6=b[r+0x4A6],linked950=b[r+0x950]))
    report=dict(schema=1,item=2216698406,tool=pin(__file__),
        converted_media=pin('E:/A2/solar_mc_audio_assets_20261014_run4/report.json'),
        profile=pin(_project_path(ROOT/'src/main/resources/assets/destiny2mod/solar/2216698406/audio.json')),
        java=[pin(java/(name+'.java'))for name in ['NativeSolarMcAudioPlayback','NativeSolarMcChildScene',
            'NativeSolarMcTargets','NativeSolarMcTargetScene','NativeSolarMcLocalEvents','NativeSolarMcFeedback']],
        native_image=pin(_project_path(ROOT/'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin')),
        action_timing=dict(evidence=evidence,source_key58='1DFF750 retains serialized key58 then converts authored milliseconds into sample ticks;1DFF100 returns delay;1D946D0 schedules it',
            source_key59='1DFF1C0 reads59 unchanged;1E3DD4E consumes it next to fade curve as transition duration',
            default_table='File-backed decrypted .data2AC3550: key58/59 at2AC3638/3C are0; not snapshot BSS defaults',
            original_disk_exe_encrypted=True,mc_conversion='authored milliseconds*.001 into seconds; no property58/59 probability interpretation'),
        source_child_groups=groups,
        adapters=['Accepted server cast owns MC authority, source identities and shared graph allocation',
            'External MC collision uses actual bounding boxes, live/dead/spectator state and isAlliedTo; categories are explicit MC buckets, not recovered D2 type names',
            'Only actual local player owns camera feedback; remote clients own their own accepted snapshots',
            'Native75 typed receiver is explicitly absent unless a real B789 consumer is registered; C2FF3C candidate is never silently attached',
            'MC mono OGG and normal SoundManager channel ownership replace generic audio device, mixer, bus and DSP facilities',
            'Owned feedback source curves/time feed MC camera; perspective and screenEffectScale are explicit host recipient/settings choices',
            'No hardware controller rumble backend exists in MC; four source device channels remain separately exposed'],
        required_remaining=['Whole Factory integration static review is ongoing',
            'Feedback Frame screenVectors must be consumed by whole screen compositor',
            'External MC target tags with unknown source semantics remain explicit query misses; no raw tag bits are invented',
            'Whole-skill validation only after complete resource/behavior/MC integration admission'],
        compiled=False,expressions_evaluated=False,native_VM_executed=False,GL_executed=False,MC_executed=False,audio_played=False,tests_run=False)
    p=args.out/'report.json';p.write_text(json.dumps(report,indent=2)+'\n',encoding='utf8');print(json.dumps(pin(p)))
if __name__=='__main__':main()
