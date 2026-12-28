"""Verify the final frozen source boundaries, scale evidence and dual gun data."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json
from pathlib import Path
from prepare_renegades_inspect import IDS,ROOT,PACK
def read(p):return json.loads(p.read_text(encoding='utf8'))
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def main():
    parser=argparse.ArgumentParser();parser.add_argument('previous');parser.add_argument('frozen');parser.add_argument('output');args=parser.parse_args()
    old,new=_project_path(Path(args.previous)).resolve(),_project_path(Path(args.frozen)).resolve()
    before={r['path']:r['sha256']for r in read(old/'manifest.json')['files']}
    after={r['path']:r['sha256']for r in read(new/'manifest.json')['files']}
    changed=sorted(k for k in before.keys()|after.keys()if before.get(k)!=after.get(k))
    allowed={'classes/java/main/com/atlanticpho/destiny2mod/client/gui/InspectTheme.class',
        'classes/java/gameTest/com/atlanticpho/destiny2mod/gametest/RenegadesClientValidation.class',
        'resources/main/assets/destiny2mod/inspect_views.json'}
    assert all(k in allowed or k.startswith('classes/java/main/com/atlanticpho/destiny2mod/client/gui/InspectTheme$')for k in changed),changed
    rows=[]
    audit=read(_project_path(ROOT/'build/renegades-full-motion-20261018/weapon-scale-inspection-audit.json'))
    scale={r['weapon']:r for r in audit['weapons']}
    for key in IDS:
        name='weapon_'+key;rel=f'destiny2_gunpack/data/guns/{name}_data.json'
        files=[new/'resources/main'/side/rel for side in ('assets','data')]
        source=[_project_path(ROOT/'src/main/resources'/side/rel) for side in ('assets','data')]
        assert len({sha(p)for p in files+source})==1,name
        geo=new/f'resources/main/assets/destiny2_gunpack/geo_models/gun/{name}_geo.json'
        assert sha(geo)==scale[name]['model_sha256']==sha(PACK/f'geo_models/gun/{name}_geo.json')
        assert read(new/f'resources/main/assets/destiny2_gunpack/display/guns/{name}_display.json')['transform']['scale']['thirdperson']==[1,1,1]
        assert read(_project_path(Path(scale[name]['rig'])))['units_per_metre']==16
        rows.append(dict(inventory_hash=key,data_sha256=sha(files[0]),server_client_equal=True,workspace_matches_frozen=True,physical_size=scale[name]))
    views=new/'resources/main/assets/destiny2mod/inspect_views.json'
    assert sha(views)==audit['views_sha256']==sha(_project_path(ROOT/'src/main/resources/assets/destiny2mod/inspect_views.json'))
    eyes=[]
    for side in ('assets','data'):
        data=read(new/f'resources/main/{side}/destiny2_gunpack/data/guns/weapon_2399110176_data.json')
        # Source fields can be nested; record the actual matching value.
        def find(obj):
            if isinstance(obj,dict):
                if 'retain_ticks'in obj:eyes.append(obj['retain_ticks'])
                for value in obj.values():find(value)
            elif isinstance(obj,list):
                for value in obj:find(value)
        find(data)
    assert eyes==[80,80],eyes
    result=dict(passed=True,frozen=str(new),changed_from_previous=changed,weapons=rows,
        eyes_retain_ticks=80,eyes_runtime_retest=False,physical_scale_changed=False,
        gui_fit='Rotated full body bounds and Praxic blade; independent uniform GUI fit',
        source_adapter='16 converted pixels per metre divided by 16 pixels per MC block; held scale 1')
    _project_path(Path(args.output)).write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(passed=True,weapons=len(rows),changed=changed)))
if __name__=='__main__':main()
