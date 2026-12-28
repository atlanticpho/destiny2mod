from pathlib import Path
import json
ROOT=Path(__file__).resolve().parents[2]/'src/main/resources/assets/destiny2mod'
variants=json.loads((ROOT.parents[1]/'data/destiny2mod/fallen/variants.json').read_text())
zh={'captain':'堕落者队长','dreg':'堕落者渣滓','marauder':'堕落者掠夺者','vandal':'堕落者破坏者','wretch':'堕落者卑劣者'}
weapons={'cannon':'加农炮','fork_rifle':'叉形步枪','tube_rifle':'管式步枪','long_gun':'长筒火箭筒','sword':'双剑','drum_rifle':'弹鼓步枪','scope_rifle':'狙击枪','pistol':'手枪','knife':'匕首','arc_launcher':'电弧发射器','staff':'长矛','charged_staff':'充能长矛'}
for language in ('en_us','zh_cn'):
 p=ROOT/f'lang/{language}.json';d=json.loads(p.read_text(encoding='utf8'))
 for s in zh:d['entity.destiny2mod.fallen_'+s]=zh[s] if language=='zh_cn' else 'Fallen '+s.title()
 for key,v in variants.items():
  name='fallen_'+key+'_spawn_egg';text=(zh[v['unit']]+' · '+weapons[v['family']]+' '+v['tag']+' 刷怪蛋') if language=='zh_cn' else ('Fallen '+v['unit'].title()+' '+v['family'].replace('_',' ').title()+' '+v['tag']+' Spawn Egg')
  d['item.destiny2mod.'+name]=text
  item=ROOT/f'models/item/{name}.json';item.parent.mkdir(parents=True,exist_ok=True);item.write_text('{"parent":"minecraft:item/template_spawn_egg"}')
 for key,cn,en in [('fallen_walker','堕落者地行者','Fallen Walker'),('fallen_skiff','运输舰投放（3名渣滓）','Skiff Delivery (3 Dregs)'),('fallen_portal','地面传送门投放（3名渣滓）','Ground Portal Delivery (3 Dregs)')]:
  name=key+'_spawn_egg';d['item.destiny2mod.'+name]=(cn+' 刷怪蛋') if language=='zh_cn' else en+' Spawn Egg'
  (ROOT/f'models/item/{name}.json').write_text('{"parent":"minecraft:item/template_spawn_egg"}')
  d['entity.destiny2mod.'+key]=cn if language=='zh_cn' else en
 p.write_text(json.dumps(d,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
