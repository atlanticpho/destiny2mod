
# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json,urllib.request,io,hashlib
from PIL import Image
from concurrent.futures import ThreadPoolExecutor
r=_project_path(Path('.'));c=json.loads((_project_path(r/'build/arc-icon-candidates.json')).read_text());out=r/'src/main/resources/assets/destiny2mod/textures/gui/inspect/icons/ability';manifest=[]
def fetch(pair):
 name,values=pair
 match=next((v for v in values if '.arc.' in (v[3] or '')),values[0]);slug=name.lower().replace("'s",'').replace(' ','_')
 path=out/(slug+'.png');data=urllib.request.urlopen('https://www.bungie.net'+match[1],timeout=40).read()
 source=Image.open(io.BytesIO(data));resource=source.convert('RGBA').resize((96,96),Image.Resampling.LANCZOS);resource.save(path)
 return {'name':name,'id':match[0],'plugCategory':match[3],'url':'https://www.bungie.net'+match[1],
  'sourceSha256':hashlib.sha256(data).hexdigest(),'resourceSha256':hashlib.sha256(path.read_bytes()).hexdigest(),
  'originalSize':list(source.size),'file':str(path).replace('\\','/')}
with ThreadPoolExecutor(max_workers=6) as pool:manifest=list(pool.map(fetch,c.items()))
(r/'docs/arc-class-icon-sources.json').write_text(json.dumps(manifest,indent=2),encoding='utf-8');print('Downloaded',len(manifest),'official icons')
