package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;

/** Runs the screen-material part of RegisterShadersEvent on the release package or source assets and the local driver. */
public final class NativeAbilityScreenReloadChecks {
    public static void main(String[] args) throws Exception {
        Path input=Path.of(args[0]);
        try(var jar=Files.isDirectory(input)?null:FileSystems.newFileSystem(input)){
            var root=jar==null?input:jar.getPath("/assets");
            // In a source checkout exclude the same loose files as processResources
            // when checking the generated bundle, so no loose duplicate masks a miss.
            Path generated=args.length>2?Path.of(args[2]):null;
            var packed=generated==null?java.util.Set.<String>of():
                    new java.util.HashSet<>(Files.readAllLines(Path.of(args[3])));
            ResourceProvider provider=id->{
                if(generated!=null&&id.getPath().equals("skill_inputs/v2.bin"))
                    return Optional.of(new Resource(null,()->Files.newInputStream(generated)){
                        @Override public String sourcePackId(){return "mod/destiny2mod";}
                    });
                if(generated!=null&&id.getPath().startsWith("native_skills/")&&
                        (packed.contains(id.getPath().substring("native_skills/".length()))||id.getPath().endsWith(".glsl")))
                    return Optional.empty();
                Path file=root.resolve(id.getNamespace()).resolve(id.getPath());
                return Files.isRegularFile(file)?Optional.of(new Resource(null,()->Files.newInputStream(file)){
                    @Override public String sourcePackId(){return "mod/destiny2mod";}
                }):Optional.empty();
            };
            if(generated!=null)System.out.println("Generated skill bundle "+generated+" packed paths="+packed.size());
            var sources=NativeSolarSourceAssets.read(provider);
            var math=new NativeSolarOriginalMath(new NativeSolarFloatMath(Path.of(args[1]).toAbsolutePath()));
            for(String id:java.util.List.of("daybreak_fx_auxiliary","song_actor_auxiliary","well_bdca_auxiliary",
                    "well_persistent_auxiliary","solar_rift_auxiliary","hunter_golden_activation_auxiliary",
                    "arc_fists_action_runtime_auxiliary","arc_fists_surface_runtime_auxiliary","arc_fists_model_linked_runtime_auxiliary"))
                NativeSolarWarlockMeleeAuxiliary.installAdditional(sources,id);
            NativeFistsDisplaySources.install(sources);
            var programs=new NativeSolarMcScreenFrame(sources,math);

            if(!GLFW.glfwInit())throw new IllegalStateException("GLFW initialization failed");
            long window=0;
            try{
                GLFW.glfwDefaultWindowHints();
                GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE,GLFW.GLFW_FALSE);
                GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR,4);
                GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR,4);
                GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE,GLFW.GLFW_OPENGL_CORE_PROFILE);
                window=GLFW.glfwCreateWindow(16,16,"Ability screen reload",0,0);
                if(window==0)throw new IllegalStateException("OpenGL 4.4 context unavailable");
                GLFW.glfwMakeContextCurrent(window);GL.createCapabilities();RenderSystem.initRenderThread();
                var device=new NativeSolarMaterialGl();
                try(var screens=new NativeSolarMcScreenRenderer(sources,device,math,programs)){
                    try(var targets=new NativeSolarMcFrameTargets(device)){
                        targets.prepareViewport(100,100,org.lwjgl.opengl.GL14.GL_DEPTH_COMPONENT24);
                        targets.clear(targets.scene(),new float[]{.25f,.5f,.75f,1});
                        var camera=NativeSolarMcFrame.sourceView(new org.joml.Matrix4f(),new org.joml.Matrix4f().perspective(1,1,.1f,100),100,100);
                        var env=new NativeSolarMcFrameBindings.Environment(.25f,.05f,1,0,100,new float[4],new float[4],new float[4],1,new float[4]);
                        var frame=sources.frameBindings(math).capture(camera,env,5);
                        var keys=java.util.Set.of(0x80C39EE6,0x80C3BC71,0x80C3BC8E,0x80D9041C);
                        int drawn=0;
                        for(var source:NativeSolarScreenPreparationChecks.definitions(sources)){
                            if(!keys.contains(source.firstMaterial())&&!keys.contains(source.secondMaterial()))continue;
                            var effect=NativeSolarScreenPreparationChecks.sample(math,programs,source);
                            var isolated=new NativeSolarMcScreenFrame.Frame(java.util.List.of(effect),null,null);
                            screens.render(isolated,frame,targets,targets.scene(),null,
                                new NativeSolarMcScreenRenderer.CameraSettings(new float[8],0,0,0),false);
                            drawn++;
                        }
                        System.out.println("Isolated custom passes drawn="+drawn);
                        if(drawn!=5)throw new AssertionError("Expected all five Work23 routes");
                    }
                    int error=GL11.glGetError();
                    if(error!=GL11.GL_NO_ERROR)throw new AssertionError("Screen resource registration GL error "+error);
                    System.out.println("PASS NativeAbilityScreenReloadChecks: declared custom materials="+programs.materials().size()
                        +", LUTs="+programs.lutTextures().size()+", GL="+GL11.glGetString(GL11.GL_VERSION));
                }finally{device.release();}
            }finally{
                if(window!=0)GLFW.glfwDestroyWindow(window);
                GLFW.glfwTerminate();
            }
        }
    }
}

