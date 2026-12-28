"""Verify checked-in delivery dependencies or the resulting JAR, without external folders."""
import argparse, hashlib, json, zipfile
from pathlib import Path
P=Path(__file__).resolve().parents[1]
def main():
 ap=argparse.ArgumentParser();ap.add_argument('--jar',type=Path);args=ap.parse_args()
 manifest=json.loads((P/'docs/bundled-delivery-assets.json').read_text(encoding='utf-8'))
 archive=zipfile.ZipFile(args.jar) if args.jar else None
 def data(path):return archive.read(path) if archive else (P/'src/main/resources'/path).read_bytes()
 def obj(path):return json.loads(data(path))
 required=set();base='assets/destiny2mod/'
 layout=obj(base+'native_skills/character_scene/inspection_layout.json')
 required.update(base+'textures/gui/sprites/inspect/layers/'+key+'.png' for key in layout['layers'])
 required.update(base+'textures/gui/sprites/sanctuary/'+key+'.png' for key in obj(base+'sanctuary/page_sources.json')['sprites'])
 for row in layout['armorText']['sources']:required.add(base+'native_skills/character_scene/texts/'+row['folder']+'/'+row['file'])
 for item in obj(base+'native_skills/character_scene/inspection_ornaments.json')['items'].values():
  for piece in item['pieces']:
   required.add(base+'inspection_ornaments/'+piece['mesh'].lower())
   for plate in piece['plates'].values():required.update(base+'inspection_ornaments/'+i['path'].lower() for i in plate['images'])
  for dye in item['dyes']:required.update(base+'inspection_ornaments/'+dye[k].lower() for k in ('diffuse','normal'))
 for card in obj('data/destiny2mod/namecards.json'):
  for role in ('icon','banner','roster'):required.add(base+'textures/gui/sprites/namecards/'+card['id']+'/'+role+'.png')
 for path in required:data(path)
 if archive:
  packed=json.loads((P/'src/optimized/assets.json').read_text('utf8'))
  outputs=json.loads((P/'src/optimized/outputs.json').read_text('utf8'))
 for path,row in manifest.items():
  if archive and path in packed:
   entry=packed[path]
   assert entry['source']==row['sha256']
   path=entry['path']
   row={'bytes':entry['bytes'],'sha256':entry['sha']}
  elif archive and path in outputs:
   assert hashlib.sha256(data(path)).hexdigest()==outputs[path]
   continue
  b=data(path)
  assert len(b)==row['bytes'] and hashlib.sha256(b).hexdigest()==row['sha256'],path
 if archive:
  assert 'com/atlanticpho/destiny2mod/client/sanctuary/SanctuaryPagePack.class' not in archive.namelist()
  assert not any('/PerkIconPack$' in name for name in archive.namelist())
  classes=P/'build/classes/java/main'
  for stem in ('InspectionOrnament','PerkIconPack','NativeItemTooltip','GuiRenderResources'):
   for file in (classes/'com/atlanticpho/destiny2mod/client/gui').glob(stem+'*.class'):
    assert archive.read(file.relative_to(classes).as_posix())==file.read_bytes(),f'Stale class: {file.name}'
  archive.close()
 print(f'PASS: {len(manifest)} file hashes; {len(required)} indexed dependencies; '+('JAR' if args.jar else 'source resources'))
if __name__=='__main__':main()
