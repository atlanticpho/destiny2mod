"""Execute the production rigid-sword cache/scope with instrumented GL API doubles.

This checks ownership, vertex uploads and captured matrices, not real GPU/FPS output.
No old export, authored animation, Minecraft launch or Gradle is used.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import hashlib
import json
import subprocess

ROOT = _project_path(Path(__file__)).resolve().parents[2]
OUT = _project_path(ROOT / "build/sword-render-repair-20261009/contract")
SRC = OUT / "src"
CLASSES = OUT / "classes"
JAVA = _project_path(Path("C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin"))
BASE = "com/atlanticpho/destiny2mod/"
STUBS = {
    BASE + "Destiny2Mod.java": """package com.atlanticpho.destiny2mod;
public class Destiny2Mod { public static int DEBUG_MESH_MODE; public static boolean INVERT_MESH_V; }""",
    BASE + "item/SourceSwordItem.java": """package com.atlanticpho.destiny2mod.item; public class SourceSwordItem {}""",
    "net/minecraft/world/item/ItemStack.java": """package net.minecraft.world.item;
public class ItemStack { private final Object item; public ItemStack(Object item){this.item=item;} public Object getItem(){return item;} }""",
    "net/neoforged/api/distmarker/Dist.java": """package net.neoforged.api.distmarker; public enum Dist { CLIENT }""",
    "net/neoforged/bus/api/SubscribeEvent.java": """package net.neoforged.bus.api; public @interface SubscribeEvent {}""",
    "net/neoforged/fml/common/EventBusSubscriber.java": """package net.neoforged.fml.common;
public @interface EventBusSubscriber { String modid(); net.neoforged.api.distmarker.Dist value(); Bus bus(); enum Bus { MOD } }""",
    "net/neoforged/neoforge/client/event/RegisterShadersEvent.java": """package net.neoforged.neoforge.client.event; public class RegisterShadersEvent {}""",
    BASE + "client/render/MeshShaders.java": """package com.atlanticpho.destiny2mod.client.render;
public class MeshShaders { public static boolean iris=true; public static boolean isIrisShaderPackInUse(){return iris;} }""",
    "net/minecraft/client/renderer/ShaderInstance.java": """package net.minecraft.client.renderer;
public class ShaderInstance { public boolean normals=true; public int getId(){return 1;} public Object getUniform(String key){return key.equals("NormalMat")&&!normals?null:this;} }""",
    "org/lwjgl/opengl/GL20.java": """package org.lwjgl.opengl;
public class GL20 { public static int normalAttribute=-1; public static int glGetAttribLocation(int id,String name){return normalAttribute;} }""",
    "net/irisshaders/iris/pipeline/programs/ExtendedShader.java": """package net.irisshaders.iris.pipeline.programs;
public class ExtendedShader extends net.minecraft.client.renderer.ShaderInstance {}""",
    "net/minecraft/client/renderer/GameRenderer.java": """package net.minecraft.client.renderer;
public class GameRenderer { public static ShaderInstance shader=new net.irisshaders.iris.pipeline.programs.ExtendedShader();
 public static ShaderInstance getRendertypeEyesShader(){return shader;} public static ShaderInstance getRendertypeEntityCutoutShader(){return shader;} }""",
    "com/mojang/blaze3d/systems/RenderSystem.java": """package com.mojang.blaze3d.systems;
public class RenderSystem { public static org.joml.Matrix4f view=new org.joml.Matrix4f(),projection=new org.joml.Matrix4f();
 public static Object shader; public static org.joml.Matrix4f getModelViewMatrix(){return view;}
 public static org.joml.Matrix4f getProjectionMatrix(){return projection;} public static Object getShader(){return shader;} }""",
    "net/minecraft/client/renderer/RenderType.java": """package net.minecraft.client.renderer;
public class RenderType { public final String name; public int setups,clears; public RenderType(String name){this.name=name;}
 public void setupRenderState(){setups++;com.mojang.blaze3d.systems.RenderSystem.shader=this;}
 public void clearRenderState(){clears++;} }""",
    "com/mojang/blaze3d/vertex/VertexFormat.java": """package com.mojang.blaze3d.vertex;
public class VertexFormat { public enum Mode { TRIANGLES } public int getVertexSize(){return 36;} }""",
    "com/mojang/blaze3d/vertex/DefaultVertexFormat.java": """package com.mojang.blaze3d.vertex;
public class DefaultVertexFormat { public static final VertexFormat NEW_ENTITY=new VertexFormat(); }""",
    "com/mojang/blaze3d/vertex/ByteBufferBuilder.java": """package com.mojang.blaze3d.vertex;
public class ByteBufferBuilder implements AutoCloseable { public static int open; public ByteBufferBuilder(int size){open++;} public void close(){open--;} }""",
    "com/mojang/blaze3d/vertex/BufferBuilder.java": """package com.mojang.blaze3d.vertex;
public class BufferBuilder { private final java.util.List<float[]> vertices=new java.util.ArrayList<>(); private float[] v;
 public static long writes; public BufferBuilder(ByteBufferBuilder memory,VertexFormat.Mode mode,VertexFormat format){}
 public BufferBuilder addVertex(float x,float y,float z){v=new float[14];v[0]=x;v[1]=y;v[2]=z;vertices.add(v);writes++;return this;}
 public BufferBuilder setColor(float r,float g,float b,float a){v[3]=r;v[4]=g;v[5]=b;v[6]=a;return this;}
 public BufferBuilder setUv(float u,float vv){v[7]=u;v[8]=vv;return this;}
 public BufferBuilder setOverlay(int o){v[9]=o;return this;} public BufferBuilder setLight(int l){v[10]=l;return this;}
 public BufferBuilder setNormal(float x,float y,float z){v[11]=x;v[12]=y;v[13]=z;return this;}
 public MeshData buildOrThrow(){return new MeshData(vertices);} }""",
    "com/mojang/blaze3d/vertex/MeshData.java": """package com.mojang.blaze3d.vertex;
public class MeshData implements AutoCloseable { public static int open; public final java.util.List<float[]> vertices;
 public MeshData(java.util.List<float[]> vertices){open++;this.vertices=vertices;} public void close(){open--;} }""",
    "com/mojang/blaze3d/vertex/VertexBuffer.java": """package com.mojang.blaze3d.vertex;
public class VertexBuffer implements AutoCloseable { public enum Usage { STATIC } public boolean closed; public static VertexBuffer bound;
 public static int uploads,deleted; public static final java.util.List<Draw> DRAWS=new java.util.ArrayList<>();
 public java.util.List<float[]> vertices; public record Draw(VertexBuffer buffer,Object shader,org.joml.Matrix4f view,org.joml.Matrix4f projection){}
 public VertexBuffer(Usage u){} public void bind(){if(closed)throw new AssertionError("deleted VBO bind");bound=this;}
 public static void unbind(){bound=null;} public void upload(MeshData data){uploads++;vertices=data.vertices;}
 public void drawWithShader(org.joml.Matrix4f v,org.joml.Matrix4f p,Object s){if(bound!=this||closed)throw new AssertionError("ownership");DRAWS.add(new Draw(this,s,new org.joml.Matrix4f(v),new org.joml.Matrix4f(p)));}
 public void close(){if(!closed){deleted++;closed=true;}} }""",
    "net/irisshaders/iris/shadows/ShadowRenderingState.java": """package net.irisshaders.iris.shadows;
public class ShadowRenderingState { public static boolean active; public static boolean areShadowsCurrentlyBeingRendered(){return active;} }""",
    BASE + "client/bedrock/tacz/SwordScopeProbe.java": """package com.atlanticpho.destiny2mod.client.bedrock.tacz;
import com.atlanticpho.destiny2mod.client.render.ResidentEntityMesh;
import com.atlanticpho.destiny2mod.client.render.SourceSwordMeshRender;
import com.atlanticpho.destiny2mod.client.compat.IrisShadowPass;
import com.mojang.blaze3d.vertex.*;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
public class SwordScopeProbe {
 static int asserts; static void check(boolean b){asserts++;if(!b)throw new AssertionError("assertion "+asserts);}
 static void equal(float a,float b){check(Math.abs(a-b)<1e-6f);}
 static float[] V={0,0,0,.2f,.4f,0,1,0, 16,0,0,.7f,.3f,0,1,0, 0,16,0,.5f,.8f,0,1,0};
 static int[] I={0,1,2};
 static ItemStack sword=new ItemStack(new com.atlanticpho.destiny2mod.item.SourceSwordItem());
 static boolean q(ResidentEntityMesh cache,RenderType type,Matrix4f p,int light,boolean e){return cache.queue(type,p,light,2,1,1,1,1,e);}
 public static void main(String[] args){
  var cache=new ResidentEntityMesh(V,I);var base=new RenderType("body");var glow=new RenderType("emission");
  check(!q(cache,base,new Matrix4f(),7,false));check(VertexBuffer.uploads==0);
  try(var scope=SourceSwordMeshRender.begin(sword)){
   com.atlanticpho.destiny2mod.client.render.MeshShaders.iris=false;check(!q(cache,base,new Matrix4f(),7,false));
   com.atlanticpho.destiny2mod.client.render.MeshShaders.iris=true;
   net.minecraft.client.renderer.GameRenderer.shader=new net.minecraft.client.renderer.ShaderInstance();check(!q(cache,base,new Matrix4f(),7,false));
   net.minecraft.client.renderer.GameRenderer.shader=new net.irisshaders.iris.pipeline.programs.ExtendedShader();
   net.minecraft.client.renderer.GameRenderer.shader.normals=false;check(!q(cache,base,new Matrix4f(),7,false));
   net.irisshaders.iris.shadows.ShadowRenderingState.active=true;
   check(SourceSwordMeshRender.localVerticesSupported(false));
   net.minecraft.client.renderer.GameRenderer.shader=new net.irisshaders.iris.pipeline.programs.ExtendedShader();
   net.minecraft.client.renderer.GameRenderer.shader.normals=false;org.lwjgl.opengl.GL20.normalAttribute=0;
   check(!SourceSwordMeshRender.localVerticesSupported(false));
   org.lwjgl.opengl.GL20.normalAttribute=-1;net.irisshaders.iris.shadows.ShadowRenderingState.active=false;
   net.minecraft.client.renderer.GameRenderer.shader.normals=true;
  }
  try(var normal=SourceSwordMeshRender.begin(new ItemStack(new Object()))){check(!SourceSwordMeshRender.active());check(!q(cache,base,new Matrix4f(),7,false));}
  RenderSystem.view.translation(3,4,5);RenderSystem.projection.scaling(2,3,4);var pose=new Matrix4f().translation(1,2,3);
  var expected=new Matrix4f(RenderSystem.view).mul(pose);var expectedProjection=new Matrix4f(RenderSystem.projection);
  try(var scope=SourceSwordMeshRender.begin(sword)){
   check(q(cache,glow,pose,15728880,true));check(q(cache,base,pose,7,false));
   check(VertexBuffer.DRAWS.isEmpty());pose.translation(99,99,99);RenderSystem.view.identity();RenderSystem.projection.identity();
  }
  check(!SourceSwordMeshRender.active());check(VertexBuffer.DRAWS.size()==2);
  check(VertexBuffer.DRAWS.get(0).shader()==base);check(VertexBuffer.DRAWS.get(1).shader()==glow);
  check(VertexBuffer.DRAWS.get(0).view().equals(expected,0));check(VertexBuffer.DRAWS.get(0).projection().equals(expectedProjection,0));
  check(base.setups==1&&base.clears==1&&glow.setups==1&&glow.clears==1);check(VertexBuffer.bound==null);
  var vertex=VertexBuffer.DRAWS.get(0).buffer().vertices.get(1);equal(vertex[0],1);equal(vertex[1],0);equal(vertex[7],.7f);equal(vertex[8],.3f);equal(vertex[9],2);equal(vertex[10],7);equal(vertex[12],1);
  long cold=BufferBuilder.writes;int uploads=VertexBuffer.uploads;
  for(int frame=0;frame<500;frame++)try(var scope=SourceSwordMeshRender.begin(sword)){
   check(q(cache,base,new Matrix4f().translation(frame,0,0),7,false));check(q(cache,glow,new Matrix4f(),15728880,true));
  }
  check(BufferBuilder.writes==cold);check(VertexBuffer.uploads==uploads);check(SourceSwordMeshRender.cacheHits==1000);
  int before=VertexBuffer.DRAWS.size();
  try(var outer=SourceSwordMeshRender.begin(sword)){
   check(q(cache,base,new Matrix4f().translation(1,0,0),7,false));
   try(var inner=SourceSwordMeshRender.begin(sword)){check(q(cache,glow,new Matrix4f().translation(2,0,0),15728880,true));}
   check(VertexBuffer.DRAWS.size()==before+1);check(SourceSwordMeshRender.active());
  }
  check(VertexBuffer.DRAWS.size()==before+2);check(!SourceSwordMeshRender.active());
  try(var scope=SourceSwordMeshRender.begin(sword)){
   com.atlanticpho.destiny2mod.Destiny2Mod.INVERT_MESH_V=true;
   check(q(cache,base,new Matrix4f(),7,false));
  }
  equal(VertexBuffer.DRAWS.getLast().buffer().vertices.get(0)[8],.6f);
  try(var scope=SourceSwordMeshRender.begin(sword)){
   com.atlanticpho.destiny2mod.Destiny2Mod.DEBUG_MESH_MODE=1;check(q(cache,base,new Matrix4f(),7,false));
  }
  var debug=VertexBuffer.DRAWS.getLast().buffer().vertices.get(0);equal(debug[3],.2f);equal(debug[4],.4f);equal(debug[5],.5f);
  com.atlanticpho.destiny2mod.Destiny2Mod.DEBUG_MESH_MODE=0;
  try(var scope=SourceSwordMeshRender.begin(sword)){
   com.atlanticpho.destiny2mod.Destiny2Mod.INVERT_MESH_V=false;
   check(q(cache,base,new Matrix4f(),7,false));check(q(cache,glow,new Matrix4f(),15728880,true));
   com.atlanticpho.destiny2mod.Destiny2Mod.INVERT_MESH_V=true;check(q(cache,base,new Matrix4f(),7,false));
   com.atlanticpho.destiny2mod.Destiny2Mod.DEBUG_MESH_MODE=1;check(q(cache,base,new Matrix4f(),7,false));
   com.atlanticpho.destiny2mod.Destiny2Mod.DEBUG_MESH_MODE=0;
   for(int l=20;l<24;l++)check(q(cache,base,new Matrix4f(),l,false));
   check(!q(cache,base,new Matrix4f(),99,false));
  }
  int allocated=VertexBuffer.uploads;check(allocated==8);
  try(var scope=SourceSwordMeshRender.begin(sword)){check(q(cache,base,new Matrix4f(),99,false));}
  check(VertexBuffer.deleted==1);allocated++;
  SourceSwordMeshRender.reload(null);check(VertexBuffer.deleted==allocated);
  try(var scope=SourceSwordMeshRender.begin(sword)){check(q(cache,base,new Matrix4f(),7,false));}
  check(VertexBuffer.uploads==allocated+1);cache.close();check(VertexBuffer.deleted==VertexBuffer.uploads);
  check(ByteBufferBuilder.open==0&&MeshData.open==0);
  check(!IrisShadowPass.active());net.irisshaders.iris.shadows.ShadowRenderingState.active=true;check(IrisShadowPass.active());
  net.irisshaders.iris.shadows.ShadowRenderingState.active=false;check(!IrisShadowPass.active());
  System.out.println("PASS assertions="+asserts+" heat_frames=500 cold_uploads="+uploads+" hot_uploads=0 hot_vertex_writes=0");
 }
}""",
}


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    for rel, code in STUBS.items():
        target = SRC / rel
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text(code, encoding="utf-8")
    actual = [
        _project_path(ROOT / "src/main/java" / BASE / name)
        for name in ["client/render/SourceSwordMeshRender.java", "client/render/ResidentEntityMesh.java", "client/compat/IrisShadowPass.java"]
    ]
    args = (_project_path(ROOT / "build/weapon-layer-frame-20261009/static-emission/javac.args")).read_text().splitlines()
    cp = json.loads(args[args.index('"-classpath"') + 1])
    joml = next(p for p in cp.split(";") if p.endswith("joml-1.10.5.jar"))
    cmd = [str(JAVA / "javac.exe"), "--release", "21", "-proc:none", "-cp", joml, "-d", str(CLASSES)]
    cmd += [str(p) for p in SRC.rglob("*.java")] + [str(p) for p in actual]
    compiled = subprocess.run(cmd, capture_output=True, text=True)
    (OUT / "javac.log").write_text(compiled.stdout + compiled.stderr)
    assert compiled.returncode == 0, compiled.stderr
    ran = subprocess.run([str(JAVA / "java.exe"), "-cp", str(CLASSES) + ";" + joml,
                          "com.atlanticpho.destiny2mod.client.bedrock.tacz.SwordScopeProbe"], capture_output=True, text=True)
    (OUT / "probe.log").write_text(ran.stdout + ran.stderr)
    assert ran.returncode == 0, ran.stderr
    mesh = (_project_path(ROOT / "src/main/java" / BASE / "client/bedrock/tacz/BedrockPolyMesh.java")).read_text(encoding="utf-8")
    lens = (_project_path(ROOT / "src/main/java" / BASE / "client/render/NativeLensRenderer.java")).read_text(encoding="utf-8")
    item = (_project_path(ROOT / "src/main/java" / BASE / "client/renderer/item/GunItemRenderer.java")).read_text(encoding="utf-8")
    assert "skinning==null&&deformed==null" in mesh and "!surface.translucent()" in mesh
    assert "DyeEmissionRenderer.renderType(surface.color())==null" in mesh
    assert lens.index("IrisShadowPass.active()){shadowCapturesRejected++;return;}") < lens.index("var drawn=renderingItem;")
    assert "IrisShadowPass.active())return;" in lens
    assert item.index("NativeLensRenderer.beginItem(stack)") < item.index("SourceSwordMeshRender.begin(stack)")
    result = {"status": "PASS_PRODUCTION_JAVA_GL_DOUBLES", "stdout": ran.stdout.strip(),
              "real_gpu_or_fps_verified": False, "shadow_capture_contract_checked": True,
              "source_sha256": {str(p.relative_to(ROOT)): hashlib.sha256(p.read_bytes()).hexdigest() for p in actual}}
    (OUT / "receipt.json").write_text(json.dumps(result, indent=2))
    print(json.dumps(result, indent=2))


if __name__ == "__main__":
    main()
