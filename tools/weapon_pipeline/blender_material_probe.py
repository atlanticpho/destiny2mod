import bpy
import json
import sys
with bpy.data.libraries.load(sys.argv[-1], link=False) as (src, dst):
    dst.materials = ['D2GearShader', 'D2ReticleShader']
for mat in bpy.data.materials:
    if mat.use_nodes:
        print('MATERIAL_PROBE', mat.name, json.dumps([
            dict(name=n.name, type=n.type, attribute=getattr(n,'attribute_name',''),
                 uv=getattr(n,'uv_map',''), inputs=[s.name for s in n.inputs],
                 outputs=[s.name for s in n.outputs]) for n in mat.node_tree.nodes]))
