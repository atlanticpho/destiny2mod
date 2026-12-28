"""Upgrade installed source-camera fallback metadata without editing placement."""
import argparse
from pathlib import Path
from source_motion import read,write
from source_camera import apply

def refresh(resources,output):
    resources=Path(resources);output=Path(output);assets=resources/'assets/destiny2_gunpack';changes={}
    for cp in sorted((assets/'native').glob('*_camera.json')):
        dp=assets/'display/guns'/(cp.stem.removesuffix('_camera')+'_display.json')
        if not dp.exists():continue
        camera=read(cp)
        if camera.get('fov_axis')!='horizontal_16_9':continue
        changes[dp]=apply(read(dp),camera);changes[cp]=camera
    for p in changes:
        backup=output/'before'/p.relative_to(resources)
        if backup.exists():raise ValueError('Use fresh output directory')
        backup.parent.mkdir(parents=True,exist_ok=True);backup.write_bytes(p.read_bytes())
    for p,value in changes.items():write(p,value)
    write(output/'report.json',dict(files=len(changes),source='native_builtin_fallback',
        latest_loaded_globals_verified=False,placement_modified=False))

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--resources',type=Path,required=True);p.add_argument('--output',type=Path,required=True)
    a=p.parse_args();refresh(a.resources,a.output)
