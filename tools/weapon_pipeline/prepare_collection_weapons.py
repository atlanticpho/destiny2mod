"""Prepare an exported weapon roster through the existing geometry/material tools.

Each weapon owns a reserved working directory. This stage does not register an
item until its action, gameplay, material and sound package is actually complete.
"""
import argparse,json,os,subprocess,sys,traceback,uuid,shutil
from pathlib import Path

REPO=Path(__file__).resolve().parents[2]
sys.path.insert(0,str(REPO/'tools'))
from artifact_store import ArtifactStore


def run(args):
    rows=json.loads(args.index.read_text(encoding='utf-8-sig'))
    if args.collection:
        rows=[dict(inventory_hash=v['inventory_hash'],name=v['texts']['name']['en'],kind=v['texts']['type']['en'])
            for entry in rows['entries'] for v in entry['variants']
            if v['texts']['type'].get('en') in ('Vehicle','Ship','Ghost Shell')]
    if not isinstance(rows,list) or len({r['inventory_hash'] for r in rows})!=len(rows):
        raise ValueError('Expected a unique exported weapon index')
    if args.ids:
        selected=set(args.ids)
        if selected-{r['inventory_hash'] for r in rows}:raise ValueError('Requested ID absent from exported roster')
        rows=[r for r in rows if r['inventory_hash'] in selected]
    store=ArtifactStore();store.depend_on([args.index.parent])
    for row in rows:
        ident=row['inventory_hash'];root=args.output/str(ident);slug=f'collectible_{ident}' if args.collection else f'weapon_{ident}'
        receipt=root/'material-preparation.json'
        resume_stage=None
        if root.exists():
            if not receipt.exists():raise ValueError('Existing conversion belongs to another operation: '+str(root))
            prior=json.loads(receipt.read_text())
            if prior.get('state')=='prepared':continue
            if not(args.resume_failed and prior.get('state')=='failed'):
                raise ValueError('Inspect failed conversion before resuming: '+str(receipt))
            resume_stage=prior['stage'];token=prior['reservation'];store.pin(token)
            attempt=root/'attempts'/uuid.uuid4().hex[:12];attempt.mkdir(parents=True)
            shutil.copy2(receipt,attempt/receipt.name)
            if (root/(resume_stage+'.log')).exists():shutil.copy2(root/(resume_stage+'.log'),attempt/(resume_stage+'.log'))
        else:
            token=store.reserve(('research-collection-conversion-' if args.collection else 'research-weapon-conversion-')+str(ident),[root]);root.mkdir(parents=True)
        result=dict(inventory_hash=ident,name=row.get('name'),reservation=token,state='preparing',runtime_installed=False)
        def record():receipt.write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
        def command(name,argv,env=None):
            order=['source','geometry','material-prepare','material-bake','material-pack']
            if resume_stage and order.index(name)<order.index(resume_stage):return
            print('STAGE',ident,name,flush=True);result['stage']=name;record()
            with (root/(name+'.log')).open('w',encoding='utf8') as log:
                subprocess.run([str(v) for v in argv],cwd=REPO,env=env,stdout=log,stderr=subprocess.STDOUT,check=True)
        record()
        try:
            collection_args=['-DyeChannelsFromInventory'] if args.collection else []
            if args.collection and row['kind']=='Ghost Shell':
                host=json.loads((REPO/'docs/ghost/native_asset_manifest.json').read_text(encoding='utf-8-sig'))
                collection_args+=['-CollectionActor',host['entity']]
                result['host_rig_adapter']=dict(entity=host['entity'],skeleton=host['skeleton'],
                    scope='Existing MC Ghost actor; model skin indices must fit the current actor skeleton')
            command('source',[args.powershell,'-NoProfile','-File',REPO/'tools/weapon_pipeline/charm_bridge.ps1',
                '-Action','extract','-InventoryHash',ident,'-GameDirectory',args.game,'-CharmDirectory',args.charm,'-OutputDirectory',root/'source',*collection_args])
            command('geometry',[sys.executable,'-B',REPO/'tools/weapon_pipeline/convert.py',root/'source',root/'converted','--weapon',slug,'--model-scale',16 if args.collection else 38])
            command('material-prepare',[sys.executable,'-B',REPO/'tools/weapon_pipeline/material_pipeline.py','prepare',root,'--weapon',slug,'--texel-density','source_crop_1_to_1'])
            environment=dict(os.environ,PYTHONPATH=str(args.blender_python))
            command('material-bake',[args.blender,'--background','--factory-startup','--python-use-system-env','--threads','2','--python-exit-code','1',
                '--python',REPO/'tools/weapon_pipeline/blender_materials.py','--',root,slug,args.shader_library],environment)
            command('material-pack',[sys.executable,'-B',REPO/'tools/weapon_pipeline/material_pipeline.py','pack',root,'--weapon',slug])
            result.update(state='prepared',geometry=str(root/'converted/geometry_report.json'),material=str(root/'converted/material_report.json'))
        except Exception as error:
            result.update(state='failed',error=str(error));traceback.print_exc()
        finally:
            record();store.pin(token)
        print('RESULT',ident,result['state'],flush=True)


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--index',type=Path,required=True);parser.add_argument('--output',type=Path,required=True)
    parser.add_argument('--ids',type=int,nargs='+');parser.add_argument('--powershell',default='pwsh')
    parser.add_argument('--collection',action='store_true',help='Use the exported vehicle/ship/Ghost index and its native dye channel order')
    parser.add_argument('--resume-failed',action='store_true',help='Resume the failed stage after reviewing its preserved error and inputs')
    parser.add_argument('--game',type=Path,required=True);parser.add_argument('--charm',type=Path,required=True)
    parser.add_argument('--blender',type=Path,required=True);parser.add_argument('--blender-python',type=Path,required=True)
    parser.add_argument('--shader-library',type=Path,required=True)
    run(parser.parse_args())
