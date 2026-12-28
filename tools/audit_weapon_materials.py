"""Read source blend material signals without changing source files (Blender CLI)."""
import bpy,json,sys
from pathlib import Path
out=Path(sys.argv[sys.argv.index('--')+1]);rows=[]
for m in bpy.data.materials:
 if not m.use_nodes:continue
 row={'material':m.name,'render_method':getattr(m,'surface_render_method',''),'signals':[]}
 for n in m.node_tree.nodes:
  if n.type=='GROUP' and n.node_tree:
   for output in n.node_tree.nodes:
    if output.type=='GROUP_OUTPUT':
     for s in output.inputs:
      if s.name in ['Bake_Transparency','Bake_Emission','Final Output']:
       row['signals'].append({'group':n.node_tree.name,'socket':s.name,'links':[(l.from_node.name,l.from_socket.name) for l in s.links],'default':str(getattr(s,'default_value',''))})
   row['signals'].extend({'input':s.name,'value':str(s.default_value),'linked':s.is_linked} for s in n.inputs if s.name in ['Emission Strength','Extra Emission'])
 rows.append(row)
out.write_text(json.dumps({'materials':rows,'objects':[{'name':o.name,'hidden':o.hide_render,'bounds':[list(o.matrix_world@__import__('mathutils').Vector(v)) for v in o.bound_box]} for o in bpy.data.objects if o.type=='MESH']},indent=2),encoding='utf-8')
