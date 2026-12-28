"""Read-only exact allowed-field audit of the Heritage native clock install."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from pathlib import Path

from source_motion import read,write,sha
from install_heritage_native_reload import isolation


def audit(receipt_path):
    receipt_path=_project_path(Path(receipt_path));receipt=read(receipt_path)
    assert receipt['stage']['schema']==2 and receipt['stage']['phase_clock']=='native_independent'
    stage=receipt['stage']
    assert stage['intro_seconds']==.5333333611488342
    assert stage['loop_seconds']==.7214999794960022
    assert stage['feed_seconds']==stage['loop_seconds']*.4 and stage['feed_fraction']==.4
    assert (stage['source_intro_seconds'],stage['source_loop_seconds'],stage['source_end_seconds'])==(.5,.9,0.)
    assert stage['rounds_per_loop']==1
    timing=receipt['source_reload_timing']
    assert timing['schema']==1 and timing['scope']=='native_segmented_loop_only'
    assert (timing['source']['component'],timing['source']['group'])==('80CEB688','1014007F')
    assert timing['base']==45 and len(timing['empty'])==len(timing['tactical'])==11
    assert timing['empty']==timing['tactical']
    assert (timing['empty'][4]+timing['empty'][5])/2==stage['loop_seconds']
    resources=[]
    for row in receipt['resources']:
        path=_project_path(Path(row['path']));before=read(row['backup']);current=read(path)
        isolation(before,current,row['kind'])
        assert current['segmented_reload']==stage
        assert sha(path.read_bytes())==row['sha256']
        if row['kind']=='gun':
            assert current['source_reload_timing']==timing
            full=stage['intro_seconds']+current['ammo_amount']*stage['loop_seconds']
            assert all(current['reload'][field][mode]==full for field in ('feed','cooldown') for mode in ('empty','tactical'))
        elif row['kind']=='audio':assert current['reload_length']==stage['intro_seconds']
        resources.append(dict(path=str(path),sha256=row['sha256'],kind=row['kind'],isolation_passed=True))
    result=dict(status='PASS',receipt=str(receipt_path),receipt_sha256=sha(receipt_path.read_bytes()),
        resources=resources,production_files=4,source_package_files=len(resources)-4,
        only_allowed_fields='segmented_reload, gun.source_reload_timing, gun.reload.feed/cooldown empty/tactical, audio.reload_length',
        animations_required_closure_markers_sounds_and_all_other_json_values_unchanged=True)
    output=receipt_path.parent/'isolation-audit.json';write(output,result)
    print(dict(passed=True,files=len(resources),output=str(output)))
    return result


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--receipt',type=Path,default=_project_path(Path('build/heritage-segmented-20261008/native-clock-install/installation.json')))
    args=parser.parse_args();audit(args.receipt)
