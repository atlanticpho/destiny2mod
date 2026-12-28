"""Inventory every imported gun; group missing native optical programs."""
import argparse
import collections
import hashlib
import json
from pathlib import Path

def read(path):return json.loads(path.read_text(encoding='utf-8-sig'))

def audit(repo,workbench):
    assets=repo/'src/main/resources/assets/destiny2_gunpack';rows=[];groups=collections.defaultdict(list)
    for ip in sorted((assets/'native').glob('*_inventory.json')):
        item=read(ip);slug=ip.stem.removesuffix('_inventory')
        identity=item.get('hash',item.get('inventory_hash'))
        name=item.get('name') or item['item']['displayProperties']['name']
        p=assets/'native'/f'{slug}_lens.json';layers=read(p).get('layers',[]) if p.exists() else []
        roots=list((workbench/str(identity)/'runs').glob('*/converted/source_lens_runtime.json'))
        root=max(roots,key=lambda p:p.stat().st_mtime).parents[1] if roots else None
        row=dict(weapon=slug,name=name,type=item.get('type_name'),root=str(root) if root else None,
                 layers=len(layers),anchor=any(l.get('aim_anchor') for l in layers),gaps=[])
        if root:
            from source_art_regions import selection
            state=selection(root)
            entities={alt['entity'] for region in state['metadata']['regions'] if region['selector']==17
                      for alt in region['alternatives'] if alt['position']==region['selected_index']} if state else set()
            row['selected_optics']=sorted(entities)
            report=read(root/'converted/source_lens_runtime.json');folder=root/'source/lens_effects/materials'
            for gap in report['gaps']:
                if gap.get('reason','').startswith(('Forward mask rendered','Source body program active','Source flow math active','Source object graph')):continue
                tag=gap.get('material');pixel=folder/f'{tag}_Pixel.bin';vertex=folder/f'{tag}_Vertex.bin'
                detail={**gap,'ps':hashlib.sha256(pixel.read_bytes()).hexdigest() if pixel.exists() else None,
                        'vs':hashlib.sha256(vertex.read_bytes()).hexdigest() if vertex.exists() else None,
                        'optic':gap.get('entity') in entities}
                row['gaps'].append(detail)
                groups[(detail['ps'],detail['vs'],detail['reason'])].append((slug,name,tag,str(folder)))
        rows.append(row)
    return rows,groups

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('--repo',type=Path,default=Path.cwd())
    p.add_argument('--workbench',type=Path,default=Path('E:/A1/weapons/workbench'))
    p.add_argument('--output',type=Path,required=True);a=p.parse_args();rows,groups=audit(a.repo,a.workbench)
    a.output.parent.mkdir(parents=True,exist_ok=True);a.output.write_text(json.dumps(rows,ensure_ascii=False,indent=2),encoding='utf-8')
    for key,values in groups.items():print('GROUP',key,'\n',values)
    print('TOTAL',len(rows),'LENS',sum(r['layers']>0 for r in rows),'ANCHOR',sum(r['anchor'] for r in rows),
          'GAPS',sum(bool(r['gaps']) for r in rows),'NO_ROOT',[r['weapon'] for r in rows if not r['root']])
