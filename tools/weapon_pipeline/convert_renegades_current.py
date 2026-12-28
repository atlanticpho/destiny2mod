"""Convert the complete runtime action set through the current native MC actor."""
import argparse,json,traceback,uuid
from pathlib import Path
from current_weapon_motion import CurrentWeaponMotion
from source_action_contract import qualify_source_reload,runtime_aliases
from source_motion import read,write
from decode_action_selectors import fnv

def run(root,ids,version,retry_failed=False):
    result=[]
    for ident in ids:
        folder=Path(root)/str(ident)
        try:
            motion=CurrentWeaponMotion(folder)
            from source_gameplay import inspect as inspect_gameplay
            gameplay=inspect_gameplay(folder,read(folder/'api_inventory.json'))
            selectors=qualify_source_reload(motion.selectors,gameplay)
            actions=set(runtime_aliases(selectors).values())|{'sprint_loop','iron_sight_fire'}
            if int(ident)==1685137410:actions.update(('charge_enter','charge_loop','charge_exit','iron_sight_charge_enter','iron_sight_charge_loop'))
            tags={c['clip'] for a in selectors['evaluations'] if a['action_hash'] in {fnv(n) for n in actions}
                for v in a['variants'] for c in v.get('choices') or []}
            out=folder/'current_complete_motion'/version
            if out.exists() and retry_failed:
                prior=read(out/'decode_report.json')
                if not prior.get('failures'):raise ValueError('Only a failed generated conversion may be archived for retry')
                archive=folder/'current_complete_motion'/('failed_'+version+'_'+uuid.uuid4().hex[:12])
                if not(out.resolve().is_relative_to(folder.resolve()) and archive.resolve().is_relative_to(folder.resolve())):
                    raise ValueError('Conversion retry paths escape their owner')
                out.rename(archive)
            if out.exists():raise ValueError('Preserve prior decoded poses; choose a fresh --version: '+str(out))
            report=motion.convert(tags,out)
            write(out/'qualified_selectors.json',selectors)
            result.append(dict(inventory_hash=int(ident),status='converted_current_native_MC_actor',clips=len(report['clips'])))
        except Exception as error:
            traceback.print_exc();result.append(dict(inventory_hash=int(ident),status='failed',error=str(error)))
        # Each conversion owns its receipt; separate weapon workers must not
        # overwrite a shared aggregate while converting independent actors.
        write(folder/'current_complete_motion_result.json',dict(weapons=[result[-1]],runtime_installed=False,client_verified=False))
        print('WEAPON',result[-1],flush=True)

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('root',type=Path);p.add_argument('ids',nargs='+');p.add_argument('--version',required=True)
    p.add_argument('--retry-failed',action='store_true',help='Archive the failed generated conversion inside its reserved owner before retrying')
    a=p.parse_args();run(a.root,a.ids,a.version,a.retry_failed)
