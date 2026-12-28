"""Install one completed MC-constrained FP batch without overwriting differing files."""
import argparse
import json
from pathlib import Path
import shutil
import sys

ROOT=Path(__file__).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path.insert(0,str(Path(__file__).parent))
from collect_named_melee_actions import ref,save


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--conversion',type=Path,required=True)
    ap.add_argument('--out',type=Path,required=True);ap.add_argument('--install',action='store_true')
    a=ap.parse_args();d=json.loads(a.conversion.read_bytes());out=a.out.resolve();out.mkdir(parents=True,exist_ok=False)
    if d['arm_constraint']!='mc_two_bone' or d['converted']!=10:raise ValueError('Complete MC-constrained ten-route batch required')
    assets=ROOT/'src/main/resources/assets/destiny2mod';requests=[]
    for row in d['clips']:
        path=Path(row['runtime']['path'])
        if ref(path)!=row['runtime']:raise ValueError('Conversion file changed')
        clip=json.loads(path.read_bytes())
        if clip['retarget_arm_constraint']!='mc_two_bone' or clip['target_view']!='fp' or not clip['all_arm_owner_lanes_accepted']:
            raise ValueError('Unadmitted FP runtime')
        requests.append((path,assets/'guardian_animations/fp'/path.name))
    source=Path(d['contract']['path'])
    if ref(source)!=d['contract']:raise ValueError('FP contract changed')
    requests.append((source,assets/source.name))
    # Check the entire install before writing any file.
    for src,dst in requests:
        if dst.exists() and dst.read_bytes()!=src.read_bytes():raise FileExistsError('Preserve differing file: '+str(dst))
    rows=[]
    for src,dst in requests:
        if a.install:
            dst.parent.mkdir(parents=True,exist_ok=True)
            if not dst.exists():shutil.copy2(src,dst)
        rows.append(dict(source=ref(src),destination=str(dst),installed=a.install))
    save(out/'installation.json',dict(status='native_fp_runtime_resources_installed' if a.install else 'staged',
        tool=ref(__file__),conversion=ref(a.conversion),files=rows,source_wiring_verified=False,
        compiled=False,packaged=False,game_verified=False,complete_native_composition=False))
    print(json.dumps(dict(runtime_files=10,installed=a.install,receipt=str(out/'installation.json'))))


if __name__=='__main__':main()
