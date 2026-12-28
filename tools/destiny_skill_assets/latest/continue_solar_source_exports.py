"""Prepare immutable source exports and assembly joins, never execute an effect."""
import argparse
import runpy
import sys
from pathlib import Path
import prepare_solar_grenade_field_owner as base
from continue_solar_recursive_source import roots,run,FULL

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('mode',choices=['material-tags','audio','manifest']);a=p.parse_args();raw=roots()
    queue=FULL/'recursive_dependency_queue_run12/report.json'
    if a.mode=='material-tags':
        folder=Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run13/raw')
        tags=[f.stem for f in folder.glob('*.json')if base.read(f).get('metadata',{}).get('Reference',{}).get('Hash32')==0x80806DAA]
        tags.append('80D8A447')
        (FULL/'recursive_materials_batch6.txt').write_text('\n'.join(sorted(set(tags)))+'\n',encoding='ascii')
        print(dict(tags=len(tags)))
    elif a.mode=='audio':
        extras=sorted(Path('E:/A2/solar_grenade_terminal_audio_defs_20261013_run1/raw').glob('*.bin'))
        xml=[Path('E:/A2')/x for x in ['solar_grenade_child_audio_20261013_run2','solar_grenade_child_audio_XML_20261013_run3','solar_grenade_child_audio_XML_20261013_run4','solar_grenade_terminal_audio_XML_20261013_run1']]
        args=['--queue',queue,'--out',FULL/'recursive_audio_port_run5']
        args +=[x for r in raw for x in ['--raw',r]]+[x for r in xml for x in ['--xml',r]]+[x for r in extras for x in ['--extra-sound',r]]
        args +=['--media','E:/A2/solar_grenade_recursive_audio_media_20261013_run1/raw']
        args +=['--media','E:/A2/solar_grenade_recursive_audio_media_20261013_run2/raw']
        run('stage_solar_grenade_recursive_audio.py',args)
    else:
        args=['--inventory',FULL/'recursive_owned_work_run17/report.json','--queue',FULL/'recursive_dependency_queue_run15/report.json','--cpu',FULL/'recursive_particle_CPU_decode_run9/report.json',
            '--cpu-source',FULL/'recursive_CPU_source_run2/report.json','--compute',FULL/'all_particle_compute_port_run2/report.json',
            '--out',FULL/'runtime_source_manifest_run2']
        args +=[x for r in raw for x in ['--raw',r]]
        for name in ['raster_DXBC_source_run6','type24_extra_raster_DXBC_run1','recursive_extra_raster_DXBC_run3','recursive_extra_raster_DXBC_run5','recursive_extra_raster_DXBC_run6','recursive_extra_raster_DXBC_run7']:
            args +=['--raster',FULL/name/'report.json']
        args +=['--texture','E:/A2/solar_grenade_all_native_texture_payloads_20261013_run3/receipt.json',
            '--texture','E:/A2/solar_grenade_all_native_texture_payloads_20261013_run4/receipt.json']
        args +=[x for r in sorted(Path('E:/A2').glob('solar_grenade*/complete_model_buffers.json'))for x in ['--models',r]]
        args +=[x for r in sorted(Path('E:/A2/solar_grenade_terminal_audio_defs_20261013_run1/raw').glob('*.bin'))for x in ['--extra-sound',r]]
        run('write_solar_grenade_runtime_source_manifest.py',args)

if __name__=='__main__':main()
