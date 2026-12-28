"""Generate a material-input preview referencing the shared PNG, never copying it."""
import json
import os
from pathlib import Path
from urllib.parse import quote


def write_preview(manifest, path):
    items=[]
    for surface in manifest['surfaces']:
        material=surface['decoded_material']
        if material['status']!='decoded': continue
        recipe=material['recipe']
        texture=next(t for t in surface['textures'] if t['texture']==recipe['texture'])
        relative=os.path.relpath(Path(manifest['shared_root'])/texture['asset'],path.parent).replace('\\','/')
        items.append(dict(material=surface.get('material'),recipe=recipe,
                          file=quote(relative,safe='/.'),http='/api/shared/'+recipe['texture'].rsplit('/',1)[1]+'.png'))
    data=json.dumps(items,ensure_ascii=True).replace('<','\\u003c')
    script=Path(__file__).with_name('reticle_preview.js').read_text(encoding='utf-8')
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text('''<!doctype html><html lang="zh-CN"><meta charset="utf-8">
<title>原版准星材质预览</title><style>
body{background:#171b22;color:#eef1f6;font:16px system-ui;max-width:900px;margin:35px auto;padding:0 24px}
canvas{width:256px;height:256px;background:#202833}section{display:inline-block;margin:12px 24px 12px 0}
label{display:block;margin:16px 0}input[type=range]{width:320px}small,p{color:#b8c3d1;line-height:1.6}
code{color:#83d6ff}button{padding:5px 12px}#error{color:#ffb7a5}
</style><h1>原版准星材质预览</h1>
<p>读取共享 RGB 遮罩、材质颜色和原始 TFX 曲线。此处是材质测试，不代表游戏中的瞄具大小、位置或遮挡已接通。</p>
<label>瞄准通道 <code>parent.fp_iron_sight</code>：<output id="value">1.000</output><br>
<input id="aim" type="range" min="0" max="1" step="0.001" value="1">
<button data-aim="0.99">0.990</button> <button data-aim="0.995">0.995</button> <button data-aim="1">1.000</button></label>
<label><input id="visible" type="checkbox" checked> 测试可见性输入 t7.y = 4（取消后为 0）</label>
<p>预览输入：曝光乘数 1，UiHdrTransform 关闭；按原版 ONE / INV_SRC_ALPHA 混合。
输出在 SDR 画布中截断，未模拟原版 HDR 输出及环境曝光。</p>
<main id="surfaces"></main><p id="error"></p><script>const reticleItems='''+data+';\n'+script+'</script></html>\n',encoding='utf-8')
