"""Continue prepared collection models through the established current actor path.

Each stage keeps its source identity and log. Failed actors are not published.
"""
import argparse,json,sqlite3,subprocess,sys,traceback,shutil,uuid
from pathlib import Path
REPO=Path(__file__).resolve().parents[2]
sys.path.insert(0,str(REPO/'tools'))
from artifact_store import ArtifactStore
from source_motion import read,write
from prepare_byte_equivalent_backend import prepare

def run(a):
    store=ArtifactStore();store.depend_on([a.catalog,a.export,a.image,a.bootstrap])
    db=sqlite3.connect(a.catalog.resolve().as_uri()+'?mode=ro',uri=True)
    receipts=sorted(a.retained.glob('*/current_motion_audit/current_extraction_receipt.json'))
    for ident in a.ids:
        root=a.root/str(ident);slug=f'weapon_{ident}'
        state=read(root/'material-preparation.json')
        if state['state']!='prepared':raise ValueError('Material preparation incomplete')
        receipt=root/'action-preparation.json'
        previous=read(receipt) if receipt.exists() else None
        stages=['gameplay-source','player-discovery','owned-discovery','authenticate-inputs','backend-admission','complete-motion','assembly','reticle-source','package','material-bind','audio-bind']
        resume_stage=previous['stage'] if a.resume_stage and previous and previous.get('state')=='failed' else None
        resume_motion=a.resume_after_motion and previous and previous.get('state')=='failed' and previous.get('stage')=='complete-motion'
        if previous and not(resume_stage or resume_motion or a.resume_admission and previous.get('state')=='failed' and previous.get('stage')=='backend-admission'):
            raise ValueError('Inspect existing action run before resuming: '+str(receipt))
        if resume_stage:
            if stages.index(resume_stage)<=stages.index('complete-motion'):
                raise ValueError('--resume-stage requires a completed motion report; use the explicit admission/motion repair route')
            decoded=read(root/'current_complete_motion/runtime_v2/decode_report.json')
            if decoded['failures']:raise ValueError('Cannot resume with failed pose conversion')
            attempt=root/'action-attempts'/uuid.uuid4().hex[:12];attempt.mkdir(parents=True)
            shutil.copy2(receipt,attempt/receipt.name)
            for stage in stages[stages.index(resume_stage):]:
                if (root/(stage+'.log')).exists():shutil.copy2(root/(stage+'.log'),attempt/(stage+'.log'))
        store.pin(state['reservation']);result=dict(inventory_hash=ident,state='preparing',runtime_installed=False)
        def command(name,argv):
            if resume_stage and stages.index(name)<stages.index(resume_stage):return
            if previous and name in ('gameplay-source','player-discovery','owned-discovery','authenticate-inputs'):return
            if resume_motion and name=='complete-motion':return
            result['stage']=name;write(receipt,result);print('STAGE',ident,name,flush=True)
            with (root/(name+'.log')).open('w',encoding='utf8') as log:
                subprocess.run([str(v) for v in argv],cwd=REPO,stdout=log,stderr=subprocess.STDOUT,check=True)
        def python(name,script,*args):command(name,[sys.executable,'-B',REPO/'tools/weapon_pipeline'/script,*args])
        try:
            item=json.loads(db.execute('SELECT data FROM weapons WHERE hash=?',(str(ident),)).fetchone()[0])
            if item['type']==18:raise ValueError('Sword inventory requires its body actor package, not the firearm FP route')
            for socket in item['sockets']:
                socket['plugs']=[json.loads(db.execute('SELECT data FROM plugs WHERE hash=?',(str(p),)).fetchone()[0]) if isinstance(p,int) else p for p in socket['plugs']]
            write(root/'api_inventory.json',item)
            common=['--game',a.game,'--charm',a.charm,'--powershell',a.powershell]
            python('gameplay-source','source_gameplay.py',root,*common)
            python('player-discovery','player_motion.py',root,'--weapon',slug,'--oracle-directory',a.image.parent,*common)
            python('owned-discovery','source_motion.py',root,'--weapon',slug,'--oracle-directory',a.image.parent,'--discovery-only',*common)
            pm=root/'source/player_motion';tags=pm/'current-input-tags.txt'
            tags.write_text('\n'.join(sorted(p.stem for p in (pm/'raw').glob('*.bin')))+'\n')
            command('authenticate-inputs',[a.powershell,'-NoProfile','-File',REPO/'tools/weapon_pipeline/charm_bridge.ps1',
                '-Action','tags','-GameDirectory',a.game,'-CharmDirectory',a.charm,'-OutputDirectory',pm,'-TagList',tags])
            if not resume_motion and not resume_stage:
                result['stage']='backend-admission';write(receipt,result)
                prepare(root,[a.export/'current-action-clip-sources.json',a.export/'current-action-owners.json'],receipts,
                    a.image,a.bootstrap,a.export/'resource-version.json',a.retained_reader)
            python('complete-motion','convert_renegades_current.py',a.root,ident,'--version','runtime_v2')
            report=root/'current_complete_motion/runtime_v2/decode_report.json'
            if not report.exists() or read(report)['failures']:raise ValueError('Complete pose conversion failed')
            python('assembly','assemble_current_weapon.py',root)
            command('reticle-source',[a.powershell,'-NoProfile','-File',REPO/'tools/weapon_pipeline/charm_bridge.ps1',
                '-Action','reticles','-InventoryHash',ident,'-GameDirectory',a.game,'-CharmDirectory',a.charm,
                '-OutputDirectory',root/'source/reticles','-SharedTextureDirectory',a.root/'_shared'])
            python('package','package_current_weapon.py',root)
            python('material-bind','bind_current_materials.py',root,*common)
            python('audio-bind','bind_current_weapon_audio.py',root,*common,'--vgmstream',a.vgmstream)
            result['state']='assembled'
        except Exception as error:
            result.update(state='failed',error=str(error));traceback.print_exc()
        finally:write(receipt,result)
        print('RESULT',ident,result['state'],flush=True)

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for key in ('root','catalog','export','retained','image','bootstrap','game','charm','vgmstream'):
        p.add_argument('--'+key,type=Path,required=True)
    p.add_argument('--powershell',default='pwsh');p.add_argument('--ids',nargs='+',type=int,required=True)
    p.add_argument('--resume-admission',action='store_true',help='Retry a failed byte admission using its existing authenticated inputs')
    p.add_argument('--resume-after-motion',action='store_true',help='Continue a failed motion stage only after its separately repaired complete report passes')
    p.add_argument('--resume-stage',action='store_true',help='Retry a reviewed assembly or packaging failure, preserving the prior receipt and logs')
    p.add_argument('--retained-reader',type=Path)
    run(p.parse_args())
