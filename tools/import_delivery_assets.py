import json,hashlib,shutil,argparse
from pathlib import Path
P=Path(__file__).resolve().parents[1]; R=P/'src/main/resources'; A=R/'assets/destiny2mod'; C=A/'native_skills/character_scene'
def read(p): return json.loads(p.read_text(encoding='utf-8-sig'))
def main():
 ap=argparse.ArgumentParser(description='Import only indexed delivery dependencies into MOD resources; normal builds need no delivery.')
 ap.add_argument('runs',type=Path); ap.add_argument('--hud',type=Path,required=True); ap.add_argument('--apply',action='store_true'); args=ap.parse_args(); runs=args.runs
 base=runs/'void-projectile-lifecycle-20261213'; layout=read(C/'inspection_layout.json')
 roots={'controls':runs/'void-and-character-assets-20261212','hud':args.hud,'plugs':base/'character-detail-extra-icons','slots':base/'character-detail-slot-icons-20261214'}
 roots.update({k:base/v for k,v in layout['adjacentPacks'].items()}); plan={}
 def add(src,dst,sha=None):
  data=src.read_bytes(); actual=hashlib.sha256(data).hexdigest()
  if sha and actual!=sha: raise ValueError(f'Hash mismatch: {src}')
  dst=dst.lower()
  if not dst.startswith('assets/destiny2mod/') or '..' in Path(dst).parts or not (R/dst).resolve().is_relative_to(R.resolve()):
   raise ValueError(f'Invalid resource destination: {dst}')
  if dst in plan and plan[dst]['sha256']!=actual: raise ValueError(f'Collision: {dst}')
  target=R/dst
  if target.exists() and target.read_bytes()!=data: raise ValueError(f'Existing resource differs: {target}')
  plan[dst]={'source':str(src.resolve()).replace('\\','/'),'sha256':actual,'bytes':len(data)}
 for key,row in layout['layers'].items(): add(roots[row['root']]/row['file'],f'assets/destiny2mod/textures/gui/sprites/inspect/layers/{key}.png',row['sha256'])
 for key,row in read(A/'sanctuary/page_sources.json')['sprites'].items(): add(runs/'sanctuary-npc-page-assets-20261212/textures'/f"{row['texture']}.png",f'assets/destiny2mod/textures/gui/sprites/sanctuary/{key}.png',row['sha256'])
 for url,row in read(base/'character-perk-icons/url-icons.json').items():
  if url.startswith('/common/destiny2_content/icons/'): add(base/'character-perk-icons'/row['file'],'assets/destiny2mod/textures/gui/sprites/inspect/source_perks/'+url.rsplit('/',1)[1],row['png_sha256'])
 cards={r['id'] for r in read(R/'data/destiny2mod/namecards.json')}
 for row in read(roots['namecards']/'asset-manifest.json'):
  if str(row['inventory_hash']) in cards and row['role'] in ('icon','banner','roster'): add(roots['namecards']/row['relative_resource_path'],row['relative_resource_path'])
 for row in layout['armorText']['sources']: add(base/row['folder']/row['file'],f"assets/destiny2mod/native_skills/character_scene/texts/{row['folder']}/{row['file']}",row['sha256'])
 ornaments=read(C/'inspection_ornaments.json'); paths=set()
 for item in ornaments['items'].values():
  for piece in item['pieces']:
   paths.add(piece['mesh'])
   for plate in piece['plates'].values(): paths.update(i['path'] for i in plate['images'])
  for dye in item['dyes']: paths.update((dye['diffuse'],dye['normal']))
 for path in sorted(paths): add(roots['delivery']/path,'assets/destiny2mod/inspection_ornaments/'+path)
 print(f'{len(plan)} resources, {sum(r["bytes"] for r in plan.values())/1024**2:.1f} MiB; validated before copying')
 if args.apply:
  for dst,row in plan.items():
   target=R/dst; target.parent.mkdir(parents=True,exist_ok=True); shutil.copyfile(runs/row['source'],target)
  (P/'docs/bundled-delivery-assets.json').write_text(json.dumps(plan,indent=2,sort_keys=True)+'\n',encoding='utf-8')
if __name__=='__main__': main()
