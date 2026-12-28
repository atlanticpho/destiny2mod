"""Decode original WEM payloads to full-channel PCM assets, without playback.

No HIRC/event/selection/DSP/time simulation is run. Native loops are ignored
for the asset decode only; their original bank/WEM metadata remains preserved.
"""
import argparse
import subprocess
from pathlib import Path
import prepare_solar_grenade_field_owner as base

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--audio',type=Path,required=True)
    p.add_argument('--out',type=Path,required=True)
    p.add_argument('--decoder',type=Path,default=Path('D:/download/Charm_Latest/ThirdParty/vgmstream/vgmstream-cli.exe'));a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh original audio source conversion required')
    a.out.mkdir(parents=True);source=base.read(a.audio);unique={}
    for sound in source['rows']:
        for media in sound['media']:
            if media['media_file_required']:unique[media['source_id']]=media['copied_WEM']
    rows=[]
    for tag,wem in sorted(unique.items()):
        target=a.out/(tag+'.wav');result=subprocess.run([str(a.decoder),'-i','-o',str(target),wem['path']],capture_output=True,text=True)
        row=dict(source_ID=tag,original_WEM=wem,decoded=False,decoder_return_code=result.returncode,
            original_decoder_metadata=result.stdout,decoder_stderr=result.stderr,native_channel_layout_downmixed=False,
            source_loops_or_HIRC_schedules_not_executed=True)
        if result.returncode==0 and target.exists():row.update(decoded=True,full_original_channel_PCM=base.ref(target))
        rows.append(row)
    base.save(a.out/'report.json',dict(item=2216698406,tool=base.ref(__file__),source_audio=base.ref(a.audio),decoder=base.ref(a.decoder),
        rows=rows,media=len(rows),decoded=sum(r['decoded']for r in rows),audio_asset_decode_only=True,
        original_WEM_and_bank_preserved=True,playback_executed=False,selection_or_DSP_evaluated=False,
        VM_run=False,GL_run=False,MC_run=False,shader_compiled=False,runtime_admitted=False,whole_skill_test_allowed=False,complete_skill=False))
    print(dict(media=len(rows),decoded=sum(r['decoded']for r in rows),playback_executed=False))

if __name__=='__main__':main()
