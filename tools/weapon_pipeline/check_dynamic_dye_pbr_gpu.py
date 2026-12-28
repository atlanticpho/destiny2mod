"""Actual production MRT shader: original DXBC fixtures plus original Bergusia time fields.

No game launch, no CPU atlas bake, no replacement of the original source algebra.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib,json,subprocess,sys
from pathlib import Path
import numpy as np
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,str(_project_path(ROOT/'build/native-screen-python')))
import moderngl
from PIL import Image
from source_dye_presets import FIELDS
OUT=_project_path(ROOT/'build/dynamic-dye-pbr-20261009');OUT.mkdir(exist_ok=True)

def srgb(c):
    c=np.maximum(c,0);return np.where(c<.0031308,c*12.92,1.055*c**(1/2.4)-.055)

def main():
    shaders=_project_path(ROOT/'src/main/resources/assets/destiny2mod/shaders/program')
    inc=_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/include')
    fragment=(shaders/'native_dye_pbr.fsh').read_text()
    for name in ('destiny2_native_gbuffer.glsl','destiny2_native_dye.glsl'):
        fragment=fragment.replace('#moj_import <'+name+'>',(inc/name).read_text())
    ctx=moderngl.create_standalone_context(require=330)
    p=ctx.program(vertex_shader=(shaders/'native_dye_pbr.vsh').read_text(),fragment_shader=fragment)
    vao=ctx.vertex_array(p,[])
    outputs=[ctx.texture((4,4),4,dtype='f1') for _ in range(3)]
    fbo=ctx.framebuffer(outputs);fbo.use();output_ids=[t.glo for t in outputs]
    for unit in (0,3,4,5,6,7,8,9,10,11,12,13,14,15):
        if 'Sampler'+str(unit) in p:p['Sampler'+str(unit)].value=unit
    p['NativeDye'].value=3
    textures={}
    def bind(unit,pixels):
        pixels=np.asarray(pixels,np.float32)
        if pixels.ndim==1:pixels=np.tile(pixels,(4,4,1))
        tex=ctx.texture((pixels.shape[1],pixels.shape[0]),4,pixels.tobytes(),dtype='f4')
        tex.filter=(moderngl.NEAREST,moderngl.NEAREST);tex.use(unit)
        if unit in textures:textures[unit].release()
        textures[unit]=tex
    fallback=np.array([.19,.31,.47,.63],np.float32)
    normal=np.array([.42,.57,.78,1],np.float32);spec=np.array([.67,.04,.01,1],np.float32)
    for unit,value in ((0,fallback),(14,normal),(7,spec),(15,[.33,0,0,.5])):bind(unit,value)
    fixtures=_project_path(ROOT/'build/requested-weapons-20261006/dye-numeric')
    inputs=json.loads((fixtures/'inputs.json').read_text());native=json.loads((fixtures/'native.json').read_text())
    rows=[]
    for index,(src,expected) in enumerate(zip(inputs,native)):
        fields=np.array([src['fields'][name] for name in FIELDS]*3,np.float32)
        p['DyeFields'].write(fields.tobytes())
        recipes=np.zeros((128,4),np.float32);light=src['emission']
        recipes[0]=(*src['decode'],light['mask_power'],light['gain']);recipes[1]=[2,0,0,0]
        recipes[2]=[1,1,1,0];recipes[3]=[7.96875,0,0,0];p['DyeRecipes'].write(recipes.tobytes())
        slot=index//16;mapping=np.tile([.5,.5,slot,1],(4,4,1)).astype(np.float32);mapping[:,2:,3]=0;bind(8,mapping)
        for unit,key in ((11,'albedo'),(12,'gs'),(13,'normal')):
            value=np.array(src[key]);
            if key=='albedo':value[:3]=srgb(value[:3])
            bind(unit,value)
        detail=np.array(src['detail']);detail[:3]=srgb(detail[:3])
        for unit in (3,4,5):bind(unit,detail)
        for unit in (6,9,10):bind(unit,src['detail_normal'])
        vao.render(moderngl.TRIANGLES,vertices=3)
        got=[np.frombuffer(fbo.read(attachment=i,components=4,alignment=1),np.uint8).reshape(4,4,4) for i in range(3)]
        original=np.asarray(expected);v=original[1,:3]-.5;radius=np.linalg.norm(v);n=v/radius
        rough=np.clip(1-np.clip((radius-.375)*8,0,1),.05,1)
        e=2**(np.clip(original[2,1]*2-1.00784314,0,1)*13-7)-.0078125
        radiance=max(original[0,:3])*e;glow=max(1,np.floor(np.clip(radiance,0,1)*254+.5))/255 if radiance>0 else 1
        reference=[np.r_[srgb(original[0,:3]),fallback[3]],np.r_[n[:2]*.5+.5,src['gs'][0],1],np.array([1-rough,1 if original[2,0]>=.5 else 10/255,0,glow])]
        byte_ref=[np.floor(np.clip(x,0,1)*255+.5).astype(int) for x in reference]
        mapped_error=max(int(abs(got[i][1,0].astype(int)-byte_ref[i]).max()) for i in range(3))
        fallback_error=max(int(abs(got[i][1,3].astype(int)-np.floor(value*255+.5).astype(int)).max()) for i,value in enumerate((fallback,normal,spec)))
        rows.append(dict(case=index,mapped_byte_error=mapped_error,unmapped_byte_error=fallback_error))
    # Evaluate actual shipped original time expressions with the production Java evaluator.
    java_source=OUT/'BergusiaFields.java'
    java_source.write_text('''import java.nio.file.*;import com.google.gson.*;
import com.atlanticpho.destiny2mod.client.shader.NativeDyeFields;
public class BergusiaFields{public static void main(String[] a)throws Exception{
var preset=JsonParser.parseString(Files.readString(Path.of(a[0]))).getAsJsonObject();var out=new JsonArray();
for(double t:new double[]{0,.25,.5,1,2}){var row=new JsonObject();row.addProperty("time",t);var fields=new JsonArray();
for(var dye:preset.getAsJsonArray("dyes")){var f=NativeDyeFields.evaluate(dye.getAsJsonObject(),t);for(String name:NativeDyeFields.NAMES)fields.add(f.get(name));}row.add("fields",fields);out.add(row);}
Files.writeString(Path.of(a[1]),new Gson().toJson(out));}}''')
    cp=(_project_path(ROOT/'build/animation-system-checks/classpath.txt')).read_text().strip()
    java=_project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin'))
    subprocess.run([str(java/'javac.exe'),'-proc:none','-encoding','UTF-8','-cp',cp,'-d',str(OUT/'classes'),str(java_source),str(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/shader/NativeDyeFields.java')),str(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeMaterialTime.java'))],check=True)
    preset_file=_project_path(ROOT/'src/main/resources/assets/destiny2_shared/shaders/3650581589.json')
    subprocess.run([str(java/'java.exe'),'-cp',str(OUT/'classes')+';'+cp,'BergusiaFields',str(preset_file),str(OUT/'bergusia-fields.json')],check=True)
    times=json.loads((OUT/'bergusia-fields.json').read_text());preset=json.loads(preset_file.read_text(encoding='utf-8'))
    for dye,row in enumerate(preset['dyes']):
        for detail_index,unit in enumerate(((3,6),(4,9),(5,10))[dye]):
            ref=row['textures'][detail_index];path=_project_path(ROOT/'src/main/resources/assets'/ref.replace(':','/',1)) if ':' in ref else preset_file.parent/ref
            bind(unit,np.asarray(Image.open(path).convert('RGBA'),np.float32)/255)
    captures=[]
    mapping=np.zeros((4,4,4),np.float32)
    for y in range(4):
        for x in range(4):mapping[y,x]=[(x+.5)/4,(y+.5)/4,0 if y<2 else 4,1]
    bind(8,mapping);bind(12,[.6,.38,.7,.45])
    for frame in times:
        p['DyeFields'].write(np.asarray(frame['fields'],np.float32).tobytes());vao.render(moderngl.TRIANGLES,vertices=3)
        captures.append([fbo.read(attachment=i,components=4,alignment=1) for i in range(3)])
    changed=[sum(a!=b for a,b in zip(captures[0][i],captures[-1][i])) for i in range(3)]
    maximum=max(max(r['mapped_byte_error'],r['unmapped_byte_error']) for r in rows)
    status='PASS' if maximum<=1 and changed[0]>0 and [t.glo for t in outputs]==output_ids else 'FAIL'
    report=dict(status=status,gpu=ctx.info['GL_RENDERER'],original_dxbc_cases=rows,maximum_byte_error=maximum,
                bergusia_original_time_samples=[t['time'] for t in times],bergusia_changed_bytes_color_normal_specular=changed,
                same_output_texture_ids=True,producer_sha256=hashlib.sha256(fragment.encode()).hexdigest(),
                scope='Actual shipped MRT shader and original Java time expressions. Original 96 DXBC algebra samples and immutable unmapped coverage checked; MC Iris consumer and production GL state restoration require runtime fixture.')
    (OUT/'gpu-report.json').write_text(json.dumps(report,indent=2));print(status,'original cases',len(rows),'byte error',maximum,'dynamic changed',changed)
    ctx.release()
    if status!='PASS':raise SystemExit(1)

if __name__=='__main__':main()
