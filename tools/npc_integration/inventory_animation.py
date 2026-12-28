
# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json, struct
REPO=_project_path(Path(__file__)).resolve().parents[2];STAGE=_project_path(REPO/'art/npcs/tower_runtime_20261018')
SOURCES={
 'cayde6':('cayde6/reference','80C03B24'),
 'shaxx':('tower_heads_20261016_v1','80C035FC'),
 'zavala':('tower_heads_20261016_v1','80C035FA'),
 'ikora':('tower_next_three_20261018','80C032DE'),
 'banshee44':('tower_next_three_20261018','80C03600'),
 'saint14':('tower_next_three_20261018','80C03575'),
 **{k:('tower_remaining_ten_20261018',v) for k,v in dict(crow='80C02E6B',rahool='80A86DE2',ada1='80C03CDA',drifter='80C03641',saladin='80BFD0E5',xur='80BFD070',eva='80A86DE6',tess='80BFD1AB',hawthorne='80C03643',kadi='80A86065').items()}}

def main():
    rows=[];tags=set()
    for ch,(folder,tag) in SOURCES.items():
        source=_project_path(REPO/'art/npcs'/folder/('source_'+tag))
        d=json.loads((source/'entity.json').read_text(encoding='utf-8-sig'))
        tags.update(d['components']);tags.add(tag)
        row=dict(id=ch,entity=tag,skeleton=d['skeleton'],source=str(source),components=d['components'])
        for c in d['components']:
            p=STAGE/'latest_animation/raw'/f'{c}.bin'
            if not p.exists():continue
            b=p.read_bytes();base=24+struct.unpack_from('<q',b,24)[0]
            if not 4<=base<len(b):continue
            cl=struct.unpack_from('<I',b,base-4)[0]
            if cl==0x80808b5f:row['control']=c
            if cl==0x808025f8:
                row['idle_component']=c
                row['bank']=f'{struct.unpack_from("<I",b,base+0xa8)[0]:08X}'
                row['selector']=f'{struct.unpack_from("<I",b,base+0xac)[0]:08X}'
                row['sets']=f'{struct.unpack_from("<I",b,base+0xb4)[0]:08X}'
                tags.update([row['bank'],row['selector'],row['sets']])
        rows.append(row)
        print(ch,{k:row.get(k) for k in ['skeleton','control','bank','selector','sets']})
    (STAGE/'animation_bindings.json').write_text(json.dumps(rows,indent=2),encoding='utf8')
    (STAGE/'latest_tags.txt').write_text('\n'.join(sorted(tags)),encoding='ascii')
if __name__=='__main__':main()
