"""Export the frozen current NPCs through the native Blockbench Bedrock codec.

Never run preview motion generators or modify the user's .bbmodel sources.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import base64, hashlib, json, sys

REPO = _project_path(Path(__file__)).resolve().parents[2]
STAGE = _project_path(REPO / 'art/npcs/tower_runtime_20261018')
sys.path.insert(0, str(_project_path(REPO / 'art/npcs/tower_remaining_ten_revision_20261018')))
from mcp import call, plain

def main():
    rows=json.loads((STAGE/'inputs.json').read_text(encoding='utf8'))
    assets=_project_path(REPO/'src/main/resources/assets/destiny2mod')
    receipts=[]
    for row in rows:
        p=_project_path(Path(row['snapshot'])); data=p.read_bytes()
        assert hashlib.sha256(data).hexdigest()==row['sha256']
        assert hashlib.sha256(_project_path(Path(row['path'])).read_bytes()).hexdigest()==row['sha256'], 'User edited source; take a fresh snapshot first'
        model=json.loads(data)
        assert all(e['type']=='cube' for e in model['elements'])
        dest=assets/'geo/npc'/f"{row['id']}.geo.json"
        dest.parent.mkdir(parents=True,exist_ok=True)
        code='''(async()=>{
          for(const p of [...ModelProject.all]){p.saved=true;await p.close(true);}
          const fs=require('fs'), path=INPUT, out=OUTPUT;
          Codecs.project.load(JSON.parse(fs.readFileSync(path,'utf8')),{path,no_file:true});
          Animator.preview();
          const geo=Codecs.bedrock.compile({raw:true});
          const d=geo['minecraft:geometry'][0].description;
          d.identifier='geometry.npc.'+NPC;
          d.visible_bounds_width=4;d.visible_bounds_height=5;d.visible_bounds_offset=[0,1.5,0];
          fs.writeFileSync(out,JSON.stringify(geo));
          return {cubes:Cube.all.length,meshes:Mesh.all.length,bones:Group.all.length,format:Format.id};
        })()'''.replace('INPUT',json.dumps(str(p))).replace('OUTPUT',json.dumps(str(dest))).replace('NPC',json.dumps(row['id']))
        result=plain(call('risky_eval',{'code':code}))
        geo=json.loads(dest.read_text(encoding='utf8'))['minecraft:geometry'][0]
        count=sum(len(b.get('cubes',[])) for b in geo['bones'])
        assert count==row['cubes'], (row['id'],count,row['cubes'])
        tex=model['textures'][0]
        png=base64.b64decode(tex['source'].split(',',1)[1])
        t=assets/'textures/entity/npc'/f"{row['id']}.png"
        t.parent.mkdir(parents=True,exist_ok=True);t.write_bytes(png)
        receipts.append(dict(id=row['id'],source=row['path'],source_sha256=row['sha256'],cubes=count,
            native=result,geometry_sha256=hashlib.sha256(dest.read_bytes()).hexdigest(),texture_sha256=hashlib.sha256(png).hexdigest(),
            bones=[dict(name=b['name'],parent=b.get('parent'),pivot=b['pivot'],rotation=b.get('rotation',[0,0,0])) for b in geo['bones']]))
        print(row['id'], count, result,flush=True)
    (STAGE/'model_exports.json').write_text(json.dumps(receipts,ensure_ascii=False,indent=2),encoding='utf8')

if __name__=='__main__':main()
