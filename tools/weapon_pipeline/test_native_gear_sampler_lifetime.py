"""Exercise the production NativeGearShader against a deterministic GL state stub.

This does not create an OpenGL context or launch Minecraft. The real render-client
rejoin regression must separately check GlDebug after released texture ownership.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path

import hashlib
import json
import subprocess
from pathlib import Path


ROOT = _project_path(Path(__file__)).resolve().parents[2]
OUT = _project_path(ROOT / "build/weapon-layer-frame-20261009/sampler-lifetime")
JAVA = _project_path(Path("C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin"))
SOURCE = _project_path(ROOT / "src/main/java/com/atlanticpho/destiny2mod/client/render/NativeGearShader.java")
RENDERER = _project_path(ROOT / "src/main/java/com/atlanticpho/destiny2mod/client/render/NativeGearRenderer.java")

STUBS = {
    "com/mojang/blaze3d/pipeline/RenderTarget.java": "package com.mojang.blaze3d.pipeline; public class RenderTarget { public int getColorTextureId(){return 0;} }",
    "com/mojang/blaze3d/platform/GlStateManager.java": "package com.mojang.blaze3d.platform; public class GlStateManager { public static int active=33984; public static int _getActiveTexture(){return active;} public static void _activeTexture(int unit){active=unit;org.lwjgl.opengl.GL13.glActiveTexture(unit);} }",
    "com/mojang/blaze3d/systems/RenderSystem.java": "package com.mojang.blaze3d.systems; public class RenderSystem { public static void assertOnRenderThread(){} }",
    "com/mojang/blaze3d/vertex/DefaultVertexFormat.java": "package com.mojang.blaze3d.vertex; public class DefaultVertexFormat { public static final Object NEW_ENTITY=new Object(); }",
    "net/minecraft/resources/ResourceLocation.java": "package net.minecraft.resources; public class ResourceLocation { public static ResourceLocation withDefaultNamespace(String name){return new ResourceLocation();} }",
    "net/minecraft/server/packs/resources/ResourceProvider.java": "package net.minecraft.server.packs.resources; public interface ResourceProvider {}",
    "net/minecraft/client/renderer/texture/AbstractTexture.java": "package net.minecraft.client.renderer.texture; public class AbstractTexture { public int getId(){return 0;} }",
    "net/minecraft/client/renderer/ShaderInstance.java": """package net.minecraft.client.renderer;
import net.minecraft.resources.ResourceLocation; import net.minecraft.server.packs.resources.ResourceProvider;
import com.mojang.blaze3d.platform.GlStateManager; import org.lwjgl.opengl.GL13;
public class ShaderInstance {
 public static boolean failApply,failClear; public int dirty;
 public ShaderInstance(ResourceProvider p,ResourceLocation r,Object f){} public int getId(){return 99;}
 public void setSampler(String n,Object t){} public void markDirty(){dirty++;}
 public void apply(){int saved=GlStateManager._getActiveTexture();GlStateManager._activeTexture(GL13.GL_TEXTURE0);if(failApply){failApply=false;throw new IllegalStateException("super apply fixture");}GlStateManager._activeTexture(saved);}
 public void clear(){GlStateManager._activeTexture(GL13.GL_TEXTURE0);if(failClear){failClear=false;throw new IllegalStateException("super clear fixture");}}
 public void close(){}
}""",
    "org/lwjgl/opengl/GL.java": "package org.lwjgl.opengl; public class GL { public static final class Caps { public boolean OpenGL33=true,GL_ARB_sampler_objects=true; } public static Caps getCapabilities(){return new Caps();} }",
    "org/lwjgl/opengl/GL11.java": """package org.lwjgl.opengl;
public class GL11 {
 public static final int GL_TEXTURE_BINDING_2D=32873,GL_TEXTURE_2D=3553;
 public static int active=33984,invalid,failTexture=-1; public static final int[] textures=new int[32],samplers=new int[32];
 public static final java.util.Set<Integer> live=new java.util.HashSet<>();
 public static int glGetInteger(int p){if(p==GL20.GL_MAX_TEXTURE_IMAGE_UNITS)return 32;if(p==GL13.GL_ACTIVE_TEXTURE)return active;if(p==GL_TEXTURE_BINDING_2D)return textures[active-33984];throw new AssertionError(p);}
 public static void glBindTexture(int target,int id){if(id==failTexture){failTexture=-1;throw new IllegalStateException("raw bind fixture");}if(id!=0&&!live.contains(id)){invalid++;return;}textures[active-33984]=id;}
}""",
    "org/lwjgl/opengl/GL13.java": "package org.lwjgl.opengl; public class GL13 { public static final int GL_TEXTURE0=33984,GL_ACTIVE_TEXTURE=34016; public static void glActiveTexture(int unit){GL11.active=unit;} }",
    "org/lwjgl/opengl/GL20.java": 'package org.lwjgl.opengl; public class GL20 { public static final int GL_MAX_TEXTURE_IMAGE_UNITS=34930; public static int glGetUniformLocation(int program,String name){return Integer.parseInt(name.substring(7));} public static void glUniform1i(int location,int unit){if(location!=unit)throw new AssertionError("unit");} }',
    "org/lwjgl/opengl/GL30.java": "package org.lwjgl.opengl; public class GL30 { public static int glGetIntegeri(int name,int unit){return GL11.samplers[unit];} }",
    "org/lwjgl/opengl/GL33.java": "package org.lwjgl.opengl; public class GL33 { public static final int GL_SAMPLER_BINDING=35097; public static void glBindSampler(int unit,int sampler){GL11.samplers[unit]=sampler;} }",
}

HARNESS = r"""import com.atlanticpho.destiny2mod.client.render.NativeGearShader;
import com.mojang.blaze3d.platform.GlStateManager; import net.minecraft.client.renderer.ShaderInstance; import org.lwjgl.opengl.*;
public final class SamplerLifetimeHarness {
 private static int assertions;
 private static void check(boolean ok,String why){assertions++;if(!ok)throw new AssertionError(why);}
 private static void host(){for(int i=0;i<4;i++){GL11.textures[12+i]=301+i;GL11.samplers[12+i]=701+i;GL11.live.add(301+i);}GlStateManager.active=GL13.GL_TEXTURE0+5;GL11.active=GlStateManager.active;}
 private static void active(){check(GlStateManager.active==GL13.GL_TEXTURE0+5&&GL11.active==GL13.GL_TEXTURE0+5,"active cache/raw lease");}
 private static void restored(){for(int i=0;i<4;i++){check(GL11.textures[12+i]==301+i,"host texture "+i);check(GL11.samplers[12+i]==701+i,"host sampler "+i);}active();}
 private static void bind(NativeGearShader shader,int first){for(int i=0;i<4;i++){GL11.live.add(first+i);shader.setSampler("Sampler"+(12+i),first+i);}}
 private static void bound(int first){for(int i=0;i<4;i++){check(GL11.textures[12+i]==(first==0?0:first+i),"material texture "+i);check(GL11.samplers[12+i]==0,"material sampler "+i);}active();}
 public static void main(String[] ignored)throws Exception {
  host();var shader=new NativeGearShader(null);
  shader.beginMaterial();bind(shader,101);shader.apply();bound(101);
  shader.apply();bound(101);shader.clear();restored();
  // Negative control: released IDs are retained without a fresh material configuration.
  GL11.live.remove(103);GL11.live.remove(104);shader.apply();check(GL11.invalid==2,"retained released IDs negative control");shader.clear();restored();
  GL11.invalid=0;shader.beginMaterial();shader.apply();bound(0);shader.clear();restored();check(GL11.invalid==0,"factory must not bind released material IDs");
  shader.beginMaterial();bind(shader,501);shader.apply();bound(501);shader.clear();restored();check(GL11.invalid==0,"replacement material IDs");
  shader.beginMaterial();bind(shader,501);shader.apply();ShaderInstance.failApply=true;
  try{shader.apply();throw new AssertionError("expected super apply");}catch(IllegalStateException expected){}restored();
  shader.beginMaterial();bind(shader,501);GL11.failTexture=503;
  try{shader.apply();throw new AssertionError("expected raw apply");}catch(IllegalStateException expected){}restored();
  shader.beginMaterial();bind(shader,501);shader.apply();ShaderInstance.failClear=true;
  try{shader.clear();throw new AssertionError("expected super clear");}catch(IllegalStateException expected){}restored();
  shader.beginMaterial();bind(shader,501);shader.apply();shader.close();restored();
  System.out.println("{\"status\":\"PASS_PRODUCTION_CLASS_GL_STUB\",\"assertions\":"+assertions+",\"negative_control_invalid_binds\":2,\"fixed_invalid_binds\":"+GL11.invalid+"}");
 }
}"""


def main() -> None:
    OUT.mkdir(parents=True, exist_ok=True)
    sources = []
    for name, body in STUBS.items():
        path = OUT / "src" / name
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(body + "\n", encoding="utf-8")
        sources.append(str(path))
    harness = OUT / "src/SamplerLifetimeHarness.java"
    harness.write_text(HARNESS, encoding="utf-8")
    sources.extend((str(harness), str(SOURCE)))
    classes = OUT / "classes"
    classes.mkdir(exist_ok=True)
    subprocess.run([str(JAVA / "javac.exe"), "-encoding", "UTF-8", "-d", str(classes), *sources], check=True, capture_output=True, text=True)
    run = subprocess.run([str(JAVA / "java.exe"), "-cp", str(classes), "SamplerLifetimeHarness"], check=True, capture_output=True, text=True)
    result = json.loads(run.stdout.strip())
    renderer = RENDERER.read_text(encoding="utf-8")
    assert renderer.index("shader.beginMaterial();") < renderer.index("DynamicDyeEmission.applyNativeGear(shader,t,8,9)")
    assert 'RenderSystem.setShaderTexture(1,t);' in renderer and 'RenderSystem.setShaderTexture(11,t);' in renderer
    result.update({
        "production_shader": str(SOURCE), "production_shader_sha256": hashlib.sha256(SOURCE.read_bytes()).hexdigest(),
        "production_renderer": str(RENDERER), "production_renderer_sha256": hashlib.sha256(RENDERER.read_bytes()).hexdigest(),
        "test_script_sha256": hashlib.sha256(_project_path(Path(__file__)).read_bytes()).hexdigest(),
        "cases": ["material A actual apply/clear", "repeated apply preserves original host lease", "retained released IDs negative control", "factory configuration clears borrowed IDs", "replacement material B", "super apply exception", "partial raw bind exception", "super clear exception", "close restores original bindings"],
        "boundaries": "Production Java class with simulated GL/MC APIs; not a real OpenGL error or Minecraft rendering acceptance. Root must rerun disconnect/rejoin and inspect GlDebug.",
        "gradle_or_minecraft_run": False,
    })
    receipt = OUT / "receipt.json"
    receipt.write_text(json.dumps(result, indent=2) + "\n", encoding="utf-8")
    print(json.dumps({"status": result["status"], "assertions": result["assertions"], "receipt": str(receipt), "fixed_invalid_binds": result["fixed_invalid_binds"]}))


if __name__ == "__main__":
    main()
