"""Assemble the current 13 gun actors with owned materials and audio."""
import argparse,subprocess,sys,time,traceback
from pathlib import Path
from source_motion import read,write
REPO=Path(__file__).resolve().parents[2]
def run(root,ids):
    root=Path(root);rows=[]
    for ident in ids:
        folder=root/ident;logs=folder/'current_runtime_logs';logs.mkdir(exist_ok=True)
        row=dict(inventory_hash=int(ident),steps=[]);rows.append(row)
        try:
            deadline=time.monotonic()+3600
            while not (folder/'converted/material_report.json').exists():
                if time.monotonic()>deadline:raise TimeoutError('Owned material bake missing')
                time.sleep(2)
            for name in ('assemble_current_weapon','package_current_weapon','bind_current_materials','bind_current_weapon_audio'):
                with (logs/(name+'.log')).open('w',encoding='utf8') as log:
                    subprocess.run([sys.executable,'-X','utf8',str(REPO/'tools/weapon_pipeline'/(name+'.py')),str(folder)],
                        stdout=log,stderr=subprocess.STDOUT,check=True,cwd=REPO)
                row['steps'].append(name);print('CURRENT_RUNTIME_STEP',ident,name,flush=True)
            row['assembled']=True
        except Exception as error:row['error']=str(error);traceback.print_exc()
        write(root/'current_runtime_batch.json',dict(weapons=rows,client_verified=False))
if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('root');p.add_argument('ids',nargs='+');a=p.parse_args();run(a.root,a.ids)
