"""Fresh extraction of registered action tables and their referenced bank/layer clips."""
import argparse
import hashlib
import json
from pathlib import Path
import subprocess
from native_family import match

def main():
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None, None, operation='fetch_native_actions.main')
    p=argparse.ArgumentParser();p.add_argument('root',type=Path);p.add_argument('--game',required=True);p.add_argument('--charm',required=True);p.add_argument('--powershell',default='pwsh')
    a=p.parse_args();profile=match(a.root/'source')
    if not profile:raise ValueError('No original motion family')
    dest=a.root/'source/action_search';dest.mkdir(parents=True,exist_ok=True)
    tags=dest/'selector_tags.txt';tags.write_text('\n'.join(profile['action_source_sha256']),encoding='ascii')
    def bridge(action):
        subprocess.run([a.powershell,'-NoProfile','-File',str(Path(__file__).with_name('charm_bridge.ps1')),
            '-Action',action,'-GameDirectory',a.game,'-CharmDirectory',a.charm,'-OutputDirectory',str(dest),'-TagList',str(tags)],check=True)
    bridge('tags')
    report=json.loads((dest/'extra_tags.json').read_text(encoding='utf-8-sig'));report=report if isinstance(report,list) else [report]
    found={r['hash'] for r in report if r['status']=='extracted'}
    if set(profile['action_source_sha256'])-found:raise ValueError('Incomplete fresh action source extraction')
    for tag,digest in profile['action_source_sha256'].items():
        if hashlib.sha256((dest/'raw'/f'{tag}.bin').read_bytes()).hexdigest()!=digest:raise ValueError('Action source changed '+tag)
    (dest/'action_source_extract.json').write_text(json.dumps(report),encoding='utf-8')
    # Only these typed tables contain the bank/layer references we need. The
    # scan resolves hash64 candidates; decode_action_selectors consumes exact fields.
    tags.write_text(profile['action_sources']['bank']+'\n'+profile['sprint_layer']['source'],encoding='ascii')
    bridge('links')
    print('FRESH_ACTION_TABLES',profile['id'],flush=True)

if __name__=='__main__':main()
