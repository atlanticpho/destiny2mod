"""Regress source blend state/quest slot selection and non-clipping composition."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json,sys,struct
from pathlib import Path
import numpy as np
root=_project_path(Path(__file__)).resolve().parents[2];sys.path.insert(0,str(_project_path(root/'build/native-screen-python')))
import moderngl
read=lambda p:json.loads(p.read_text(encoding='utf-8-sig'))
core=_project_path(root/'src/main/resources/assets/minecraft/shaders/core')
native=read(_project_path(root/'src/main/resources/assets/destiny2mod/models/loot/native.json'))
for tag in ['80A5B6C2','80A5B6D4','80A5B6CC','80A5B6F1']:
    raw=_project_path(Path(f'E:/A1/loot/source/raw/{tag}.bin')).read_bytes()
    assert raw[0x30]==0x88,'Original material must use blend table entry 8'
    spec=native['programs']['d2_loot_'+tag.lower()]
    assert spec['blend']=='premultiplied'
    assert spec['cull']==(raw[0x32]!=0x81)
params={u['name']:u['values'] for u in read(core/'d2_loot_80a5b6d4.json')['uniforms']}
source=next(m for m in read(_project_path(Path('E:/A1/loot/materials/materials.json'))) if m['material']=='80A5B6D4')['stages']['Pixel']['cbuffer']
assert params['SurfaceParams']==[source[9][0],source[22][0],source[22][1],source[34][0]]
assert params['OpacityScale']==[source[35][0]]
ctx=moderngl.create_standalone_context(require=330)
vs='#version 150\nin vec2 p;out vec2 uv;void main(){gl_Position=vec4(p,0,1);uv=p*.5+.5;}'
buf=ctx.buffer(np.array([-1,-1,3,-1,-1,3],dtype='f4').tobytes())
program=ctx.program(vertex_shader=vs,fragment_shader='#version 150\nuniform vec4 Layer;out vec4 fragColor;void main(){fragColor=Layer;}')
vao=ctx.vertex_array(program,[(buf,'2f','p')]);target=ctx.texture((8,8),4,dtype='f2');fbo=ctx.framebuffer([target]);fbo.use()
fbo.clear(.2,.3,.4,1);ctx.enable(moderngl.BLEND);ctx.blend_func=moderngl.ONE,moderngl.ONE_MINUS_SRC_ALPHA
# Shader already premultiplies .5 alpha: should not be multiplied a second time.
program['Layer'].value=(2,.5,.1,.5);vao.render();pixel=np.frombuffer(target.read(),np.float16).reshape(8,8,4)[4,4].astype(float)
np.testing.assert_allclose(pixel,[2.1,.65,.3,1],atol=.002);assert pixel[0]>1
program['Layer'].value=(4,2,.5,0);vao.render();hdr=np.frombuffer(target.read(),np.float16).reshape(8,8,4)[4,4].astype(float)
np.testing.assert_allclose(hdr,[6.1,2.65,.8,1],atol=.005)
ctx.disable(moderngl.BLEND)
post=ctx.program(vertex_shader=vs,fragment_shader=(core/'d2_loot_composite.fsh').read_text())
post['Sampler0'].value=0;post['Sampler1'].value=1;target.use(0)
zero=ctx.texture((8,8),4,np.zeros((8,8,4),dtype='f4').tobytes(),dtype='f4');zero.use(1)
display={u['name']:u['values'][0] for u in read(core/'d2_loot_composite.json')['uniforms']}
exposure=display['Exposure'];bloom_strength=display['BloomStrength']
post['Exposure'].value=exposure;post['BloomStrength'].value=bloom_strength
output=ctx.texture((8,8),4,dtype='f4');ctx.framebuffer([output]).use();ctx.vertex_array(post,[(buf,'2f','p')]).render()
pixel=np.frombuffer(output.read(),np.float32).reshape(8,8,4)[4,4]
expected=(hdr[:3]*exposure/(1+hdr[:3].max()*exposure))**(1/2.2)
np.testing.assert_allclose(pixel[:3],expected,atol=.002)
assert pixel[0]>pixel[1]>pixel[2] and pixel.max()<=1,'Highlight hue survives composition'
report=dict(original_blend_table_entry=8,original_rasterizer_1_is_two_sided=True,quest_uniform_slots_verified=True,
    hdr_accumulated_pixel=hdr.tolist(),final_pixel=pixel.tolist(),display_settings=display,premultiplied_blending_verified=True,
    scope='GPU regression of recovered blend semantics and explicit host display mapping; no D2 frame equivalence claim')
(_project_path(root/'docs/loot/alpha_hdr_checks.json')).write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(report))
