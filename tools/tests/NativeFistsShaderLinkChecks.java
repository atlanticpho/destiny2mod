package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonParser;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;

/** Compile/link the entire pinned Fists stage scope through the actual device
 * in a hidden independent driver context. No Minecraft client/world is run. */
public final class NativeFistsShaderLinkChecks {
    private static void lifetimes(NativeSolarMaterialGl device,NativeSolarSourceAssets sources)throws Exception{
        var nativeVertex=sources.stageText("80C0D5B9","Vertex");var nativePixel=sources.stageText("80C0D5B9","Pixel");
        var nativePipeline=device.createOriginalRasterPair(nativeVertex,nativePixel);
        var payload=java.nio.ByteBuffer.allocateDirect(4);payload.putInt(0xff7f3f1f).flip();
        var texture=device.uploadOriginalTexture(new NativeSolarMaterialGl.NativeTexture("lifetime_fixture",28,1,1,false,false,
            java.util.List.of(new NativeSolarMaterialGl.NativeMip(0,1,1,1,0,4)),new int[4]),payload);
        int model=device.uploadSourceModelBuffer(new NativeSolarMaterialGl.SourceBufferKey("lifetime_fixture","0".repeat(64),"1".repeat(64),4,4),new byte[]{1,2,3,4});
        String vertex="#version 330 core\nvoid main(){gl_Position=vec4(0,0,0,1);}";
        String pixel="#version 330 core\nout vec4 colour;void main(){colour=vec4(1);}";
        int program=device.hostRasterProgram(vertex,pixel);
        if(device.hostRasterProgram(vertex,pixel)!=program)throw new AssertionError("Host raster program was rebuilt for another world");
        int mutable=device.allocateMcStorage(16);
        var view=device.createBufferSrv(mutable,org.lwjgl.opengl.GL30.GL_RGBA32F,0,16,"float",new int[4]);
        var target=device.allocateOriginalTarget(new NativeSolarSceneTargets.Shape(2,2,1,1),NativeSolarSceneTargets.POST_LEVEL_2,new int[4]);
        var before=device.resourceSnapshot();device.releaseWorldStorage();var after=device.resourceSnapshot();
        for(String key:java.util.List.of("source_programs","source_pipelines","source_textures","source_model_buffers","host_programs","prepared_stage_selections","prepared_raster_selections"))
            if(!before.get(key).equals(after.get(key)))throw new AssertionError("World retirement deleted "+key);
        if(!GL11.glIsTexture(texture.texture())||!org.lwjgl.opengl.GL15.glIsBuffer(model)||!org.lwjgl.opengl.GL20.glIsProgram(program))
            throw new AssertionError("World retirement destroyed an immutable generation resource");
        if(GL11.glIsTexture(view.texture())||GL11.glIsTexture(target.shaderView().texture())||org.lwjgl.opengl.GL15.glIsBuffer(mutable))
            throw new AssertionError("World retirement retained mutable scene storage");
        for(String key:java.util.List.of("scene_textures","scene_buffers","scene_framebuffers"))
            if(!after.get(key).equals(0))throw new AssertionError("World storage remains: "+after);
        if(device.hostRasterProgram(vertex,pixel)!=program)throw new AssertionError("Reentered world did not reuse its generation program");
        if(device.createOriginalRasterPair(nativeVertex,nativePixel)!=nativePipeline
                ||!org.lwjgl.opengl.GL20.glIsProgram(nativePipeline.vertex().program())
                ||!org.lwjgl.opengl.GL41.glIsProgramPipeline(nativePipeline.pipeline()))throw new AssertionError("Reentered world did not reuse its native shader preparation");
        device.release();
        if(GL11.glIsTexture(texture.texture())||org.lwjgl.opengl.GL15.glIsBuffer(model)||org.lwjgl.opengl.GL20.glIsProgram(program))
            throw new AssertionError("Resource reload retained a retired generation resource");
    }
    public static void main(String[] args)throws Exception{
        if(args.length!=2)throw new IllegalArgumentException("Pinned source-scope JSON and its SHA256 required");
        byte[] scopeBytes=Files.readAllBytes(Path.of(args[0]));
        String hash=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(scopeBytes));
        if(!hash.equals(args[1]))throw new AssertionError("Original Fists source scope bytes changed");
        var scope=JsonParser.parseString(new String(scopeBytes,StandardCharsets.UTF_8)).getAsJsonObject();
        Map<String,Set<String>> materials=new LinkedHashMap<>();int sourceStages=0;
        for(var raw:scope.getAsJsonArray("rows")){
            var row=raw.getAsJsonObject();
            if(!materials.computeIfAbsent(row.get("material").getAsString(),ignored->new LinkedHashSet<>())
                    .add(row.get("stage").getAsString()))throw new AssertionError("Duplicate original stage");
            sourceStages++;
        }
        if(materials.size()!=scope.get("materials").getAsInt()||sourceStages!=scope.get("stages").getAsInt())
            throw new AssertionError("Original stage/material scope count differs");
        if(materials.put("80C0D5B9",Set.of("Vertex","Pixel"))!=null)
            throw new AssertionError("World slope source is already in the supplied scope");
        Path assets=Path.of("src/main/resources/assets");
        ResourceProvider provider=location->{
            Path file=assets.resolve(location.getNamespace()).resolve(location.getPath());
            return Files.isRegularFile(file)?Optional.of(new Resource(null,()->Files.newInputStream(file))):Optional.empty();
        };
        // The production reader checks every selected source catalog pin.
        var sources=NativeSolarSourceAssets.read(provider);
        for(var entry:materials.entrySet())for(String stage:entry.getValue())sources.stageText(entry.getKey(),stage);
        if(!GLFW.glfwInit())throw new AssertionError("Hidden driver context initialization failed");
        long window=0;
        try{
            GLFW.glfwDefaultWindowHints();
            GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE,GLFW.GLFW_FALSE);
            GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR,4);
            GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR,4);
            GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE,GLFW.GLFW_OPENGL_CORE_PROFILE);
            window=GLFW.glfwCreateWindow(8,8,"Fists source shader checks",0,0);
            if(window==0)throw new AssertionError("Hidden GL4.4 context unavailable");
            GLFW.glfwMakeContextCurrent(window);GL.createCapabilities();RenderSystem.initRenderThread();
            int pairs=0,computes=0;var failed=new ArrayList<String>();
            var device=new NativeSolarMaterialGl();
            var waterTransport=new NativeSolarMcWaterSurfaceReceiver(device);
            try{
                waterTransport.prepare();
                for(var entry:materials.entrySet()){
                    String material=entry.getKey();Set<String> stages=entry.getValue();
                    try{
                        if(stages.equals(Set.of("Vertex","Pixel"))){
                            device.createOriginalRasterPair(sources.stageText(material,"Vertex"),sources.stageText(material,"Pixel"));
                            pairs++;
                        }else if(stages.equals(Set.of("Compute"))){
                            device.createCompute(sources.stageText(material,"Compute"));computes++;
                        }else throw new AssertionError("Unowned original stage composition "+material+"/"+stages);
                    }catch(IllegalStateException|IllegalArgumentException error){failed.add(material+": "+error.getMessage());}
                }
                if(GL11.glGetError()!=GL11.GL_NO_ERROR)throw new AssertionError("GL error while linking original programs");
                for(String error:failed)System.err.println(error);
                if(!failed.isEmpty())throw new AssertionError("Original shader failures="+failed.size()+"; linked raster pairs="+pairs+", computes="+computes);
                waterTransport.close();lifetimes(device,sources);
                System.out.println("PASS NativeFistsShaderLinkChecks: source_materials="+scope.get("materials")
                        +" source_stages="+sourceStages+" world_slope_stages=2 raster_pairs="+pairs+" computes="+computes
                        +" MC_water_normal_transport=true resource_world_ownership=true GL="+GL11.glGetString(GL11.GL_VERSION)
                        +"; draw_pixels=false client=false visual_acceptance=false");
            }finally{waterTransport.close();device.release();}
        }finally{
            if(window!=0)GLFW.glfwDestroyWindow(window);
            GLFW.glfwTerminate();
        }
    }
}
