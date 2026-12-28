"""Bake only the selected CFG parts into the mod art folder; never save the source blend."""
import bpy,json,sys,runpy
from pathlib import Path
args=sys.argv[sys.argv.index('--')+1:];cfg=Path(args[0]);out=Path(args[1]).resolve();out.mkdir(parents=True,exist_ok=True)
data=json.loads(cfg.read_text(encoding='utf-8'));parts={name:mat for p in data['Parts'].values() for name,mat in p.get('PartMaterials',{}).items()}
report=[]
for o in list(bpy.data.objects):
 if o.type!='MESH':continue
 if o.name not in parts:bpy.data.objects.remove(o,do_unlink=True);continue
 o.hide_render=False;o.hide_set(False);o.select_set(True)
 for slot in o.material_slots:
  m=slot.material
  path=cfg.parent/'Materials'/(parts[o.name]+'.json')
  original=json.loads(path.read_text(encoding='utf-8')) if path.exists() else {}
  transparent='TRANSPARENT' in original.get('Scopes',[])
  report.append({'part':o.name,'material':m.name if m else None,'source_material':parts[o.name],'transparent':transparent,'scopes':original.get('Scopes',[]),'render_states':original.get('RenderStates',{}),'note':'Source shader opacity is not reconstructed automatically; retain material inputs.'})
(out/'source_material_report.json').write_text(json.dumps(report,indent=2),encoding='utf-8')
runpy.run_path(str(Path(__file__).with_name('restore_class_weapon_materials.py')), init_globals={'cfg_path':cfg})
sys.argv=['d2_bake.py','--','--size','1024','--maps','color,rough,normal,metal,emissive,alpha','--alpha-to-color','--source-config',str(cfg),'--repair-source-alpha','--export','both','--outdir',str(out),'--ao-strength','0','--no-labpbr','--no-gstack','--no-gstack-atlas','--no-regions']
runpy.run_path('D:/D2BakeTool/d2_bake.py',run_name='__main__')
