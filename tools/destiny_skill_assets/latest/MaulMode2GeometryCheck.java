package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.*;
import com.google.gson.*;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.server.packs.resources.*;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;
import static org.lwjgl.opengl.GL43C.*;

/** Finite actual Work4 allocator -> original CPU birth/update -> geometry1
 * reader/upload/pack -> production renderer indexed draw. The stationary pose,
 * camera, frame buffers and small scene views are explicit finite caller inputs,
 * not a Minecraft scene or proof of native parent values/visual appearance.
 * Original model, material textures, CPU, shader, topology and draw stay intact. */
public final class MaulMode2GeometryCheck {
    private static final NativeSolarWork33.Pose POSE=new NativeSolarWork33.Pose(new float[]{0,0,0,1},new float[]{0,0,0,1});
    private static NativeSolarSourceAssets assets(Path root)throws Exception {
        ResourceProvider provider=id->{var p=root.resolve("assets").resolve(id.getNamespace()).resolve(id.getPath());
            return Files.isRegularFile(p)?Optional.of(new Resource(null,()->Files.newInputStream(p))):Optional.empty();};
        return NativeSolarSourceAssets.read(provider);
    }
    private static NativeSolarMaterialGl.TextureView sceneTexture(boolean volume,List<Integer> textures) {
        int target=volume?GL_TEXTURE_3D:GL_TEXTURE_2D,texture=glGenTextures();textures.add(texture);glBindTexture(target,texture);
        glTexParameteri(target,GL_TEXTURE_MIN_FILTER,GL_NEAREST);glTexParameteri(target,GL_TEXTURE_MAG_FILTER,GL_NEAREST);
        if(volume)glTexImage3D(target,0,GL_RGBA32F,1,1,1,0,GL_RGBA,GL_FLOAT,(ByteBuffer)null);
        else glTexImage2D(target,0,GL_RGBA32F,16,16,0,GL_RGBA,GL_FLOAT,(ByteBuffer)null);
        return new NativeSolarMaterialGl.TextureView(texture,target,1,volume?"3D":"2D","float",new int[4],new NativeSolarMaterialGl.StorageIdentity("texture",texture));
    }
    private static NativeSolarMcParticleRenderer.Inputs drawInputs(NativeSolarSourceAssets assets,String material,String stage,
            NativeSolarMcParticleGeometry.Part part,NativeSolarMaterialGl.TextureView flat,NativeSolarMaterialGl.TextureView volume) throws Exception {
        var source=assets.stage(material,stage);var scalars=new HashMap<String,float[]>();
        // Controlled caller frame values; only these three real TFX inputs
        // occur in the unchanged selected materials. No named channel supplied.
        scalars.put("26:2:vec4",new float[]{1,1,1,1});scalars.put("26:3:vec4",new float[]{1,1,1,1});
        scalars.put("27:77:float",new float[]{0,0,0,0});scalars.putAll(part.particleScalars());
        var buffers=new HashMap<String,float[]>();
        for(var row:source.abi().getAsJsonObject("cbuffers").entrySet())buffers.put(row.getKey(),new float[row.getValue().getAsInt()*4]);
        buffers.putAll(part.actualConstantBuffers());
        // A concrete finite camera, rather than an absent CB padded by runtime.
        var view=buffers.get("C_cb12");if(view!=null)for(int i=0;i<Math.min(4,view.length/4);i++)view[i*4+i]=1;
        var resources=new HashMap<String,Object>();
        for(var row:source.abi().getAsJsonObject("resources").entrySet()) {
            String dimension=source.abi().getAsJsonObject("resource_dimensions").get(row.getKey()).getAsString();
            if(!Set.of("2D","3D").contains(dimension))throw new AssertionError("New original view consumer");
            var actual=dimension.equals("3D")?volume:flat;
            resources.put("frame:"+stage+":"+row.getKey(),new NativeSolarOwnedMaterialBindings.SourceResourceView(dimension,row.getValue().getAsString(),actual));
        }
        var samplers=source.materialStage().getAsJsonArray("samplers");
        for(var pair:source.abi().getAsJsonObject("texture_sampler_pairs").entrySet())
            resources.put("frame:"+stage+":"+pair.getValue().getAsJsonObject().get("sampler").getAsString(),samplers.get(0).getAsJsonObject());
        return new NativeSolarMcParticleRenderer.Inputs(scalars,buffers,resources,NativeSolarMcSourcePass.materialBuffer(source));
    }
    public static void main(String[] args)throws Exception {
        var assets=assets(Path.of(args[0]));var works=NativeBurningMaulMode2Inputs.install(assets);
        if(NativeBurningMaulMode2Geometry.bindings(assets).size()!=3)throw new AssertionError("Incomplete model bindings");
        if(!GLFW.glfwInit())throw new AssertionError("GLFW unavailable");
        GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE,GLFW.GLFW_FALSE);GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR,4);GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR,3);
        long window=GLFW.glfwCreateWindow(16,16,"Maul original geometry1 closure",0,0);if(window==0)throw new AssertionError("Hidden GL unavailable");
        GLFW.glfwMakeContextCurrent(window);GL.createCapabilities();RenderSystem.initRenderThread();
        var textures=new ArrayList<Integer>();
        try {
            var floats=new NativeSolarFloatMath(Path.of(args[1]));var math=new NativeSolarOriginalMath(floats);var device=new NativeSolarMaterialGl();
            try(var geometry=new NativeSolarMcParticleGeometry(assets,device,math);var renderer=NativeSolarMcParticleRenderer.create(assets,device,math)) {
                geometry.prepareRegisteredParticles();
                var flat=sceneTexture(false,textures);var volume=sceneTexture(true,textures);var output=sceneTexture(false,textures);
                var target=device.createFramebuffer(List.of(new NativeSolarMaterialGl.Attachment(output,0,null)),null,0,16,16);
                var camera=NativeSolarMcFrame.capture(new NativeSolarMcFrame.WorldSnapshot(new Matrix4f().lookAt(8,9,10,0,0,0,0,1,0),new Matrix4f().perspective(1.2f,1,.05f,256),new Vec3(8,9,10)),new NativeSolarMcSpace(Vec3.ZERO,NativeSkillMetric.SOURCE_UNITS_PER_BLOCK),16,16);
                int checked=0;var modelIds=new HashSet<Integer>();var counts=new JsonObject();
                for(var emitter:works) {
                    int index=emitter.get("work_index").getAsInt();String tag=emitter.getAsJsonArray("particles").get(0).getAsJsonObject().get("particle").getAsString();
                    long[] now={0};var cpuInputs=new NativeSolarMcParticleScene.Inputs(){
                        public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu source,NativeSolarObjectChannels.Snapshot channels,float dt){float t=NativeSolarWorkClock.ticksToSeconds(now[0]);return new NativeSolarParticleCpu.Inputs(Map.of(0,t,1,t),Map.of("8B399753",2f,"5033FF29",.9f),Map.of(135,NativeSolarMcFrameBindings.sceneVector135()),floats);}
                        public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu source,List<NativeSolarWork33.Pose> poses){return new NativeSolarSourceInputs.Bounds(0,0,0,3);}
                        public NativeSolarSourceInputs.View camera(){return new NativeSolarSourceInputs.View(8,9,10,1);}
                        public NativeSolarSourceInputs.OriginalLength originalLength(){return(x,y,z)->floats.squareRoot(x*x+y*y+z*z);}
                        public float initialSceneScalar(NativeSolarSourceInputs.Bounds bounds){return NativeSolarSourceInputs.initialSceneScalar(false,null);}
                        public int creationFlags(NativeSolarSourceAssets.Cpu source,NativeSolarChildActors.Node ignored){return 0;}
                        public int ownerViewClass(){return 1;}public int ownerViewMask(){return 255;}public boolean forceVisible(int flags,int mask){return false;}
                    };
                    var host=new NativeSolarWarlockMeleeParticleScene.Host(){
                        private final Object identity=new Object();public Object identity(){return identity;}public int scope(){return 0;}public int sequence(){return 0x80C3B374;}public int actorId(){return 1;}public long sourceNow(){return now[0];}
                        public NativeSolarMcParticleScene.Inputs inputs(){return cpuInputs;}public JsonObject emitter(int sequence,int work){if(sequence!=0x80C3B374||work!=index)throw new AssertionError();return emitter;}
                        public NativeSolarObjectChannels.Snapshot channels(){return NativeSolarObjectChannels.writeOriginal(new byte[16],List.of());}
                        public List<NativeSolarWork33.Pose> particlePoses(int selector,String source){if(selector!=(index==42?9:5)||!source.equals(tag))throw new AssertionError();return List.of(POSE);}public float[] motion(){return new float[4];}
                    };
                    var batch=new NativeSolarWarlockMeleeParticleScene.Batch(assets,()->73,new NativeSolarGrenadeOwner.Identity(1,71));var scene=new NativeSolarWarlockMeleeParticleScene(host,batch);
                    var particle=emitter.getAsJsonArray("particles").get(0).getAsJsonObject();byte[] original=HexFormat.of().parseHex(emitter.get("original56").getAsString());var raw=ByteBuffer.wrap(original).order(ByteOrder.LITTLE_ENDIAN);
                    var clock=new NativeSolarWorkClock.State(0);clock.started(NativeSolarWorkClock.startParticle(new NativeSolarWorkClock.SourceDefinition(4,raw.getInt(8),raw.getFloat(12),raw.getFloat(16),raw.getFloat(20),raw.getFloat(24)),new NativeSolarWorkClock.SharedRandom(73),0,0));
                    var sourceRow=new NativeSolarWork4.ParticleRow(particle.get("ordinal").getAsInt(),particle.get("source_offset").getAsInt(),particle.get("source_location_count").getAsInt(),particle.get("pose_definition_offset").getAsInt(),Integer.parseUnsignedInt(tag,16),-1,HexFormat.of().parseHex(particle.get("original24").getAsString()));
                    var work=new NativeSolarWork4(new NativeSolarWork4.Definition(0x80C3B374,index,emitter.get("source_offset").getAsInt(),List.of(sourceRow),original),HexFormat.of().parseHex(emitter.get("runtime40").getAsString()),clock,batch.effects(),scene);
                    work.callbacks().start08(index,clock,0);work.flagsOriginalSlot58();var records=new NativeSolarMcParticleRecords(math);NativeSolarMcParticleRecords.Updated actual=null;
                    for(int i=0;i<4;i++){now[0]=NativeSolarGrenadePhaseClock.toSourceTicks((i+1)/60f);var rows=records.advance(batch,camera,1f/60,NativeSkillSourceSpaceCompatibility.hostParticleGravitySourceUnitsPerSecondSquared());if(!rows.isEmpty()&&rows.get(0).groups().stream().anyMatch(g->!g.records.isEmpty())){actual=rows.get(0);break;}}
                    if(actual==null)throw new AssertionError("Original CPU produced no finite sample "+tag);
                    int rows=Byte.toUnsignedInt(actual.collected().cpuSource().originalSource()[0x14C]);int count=actual.groups().stream().mapToInt(g->g.records.size()).sum();
                    int arena=device.allocateMcStorage(Math.max(16,(long)count*rows*16));
                    var scopes=new ArrayList<Map<String,float[]>>();for(var group:actual.groups())scopes.add(Map.of("C_cb1",NativeSolarMcParticleScopes.rigid(group.current)));
                    String material=actual.collected().source().requireSlot(24);var packed=geometry.assemble(actual,material,arena,0,null,0,scopes);device.uploadMcStorage(arena,0,packed.stream());
                    if(packed.draws().size()!=1||packed.stream().remaining()!=count*rows*16)throw new AssertionError("Original pack shape differs");
                    var part=packed.draws().get(0);var draw=part.geometry();
                    if(draw.count()!=5760||draw.instances()!=count||draw.indexType()!=GL_UNSIGNED_SHORT||draw.indexOffset()!=0||draw.vertices().size()!=10)throw new AssertionError("Original geometry1 draw differs");
                    for(var attribute:draw.vertices())if(attribute.semantic().startsWith("POSITION")){if(attribute.stride()!=32||attribute.divisor()!=0)throw new AssertionError();modelIds.add(attribute.sourceBuffer());}
                    var vs=drawInputs(assets,material,"Vertex",part,flat,volume);var ps=drawInputs(assets,material,"Pixel",part,flat,volume);
                    var actualDraw=new NativeSolarMcParticleRenderer.Draw(material,vs,ps,draw,target,0,0,new NativeSolarGlRenderStates.SourceDynamic(new float[4],-1,0,0,0,16,16,false,false,40,1),(descriptor,format)->new NativeSolarGlRenderStates.SourceDepthBias(0,0,0));
                    renderer.render(new NativeSolarMcParticleRenderer.Frame(List.of(),Map.of(),List.of(),List.of(actualDraw)));glFinish();int error=glGetError();if(error!=GL_NO_ERROR)throw new AssertionError("Actual GL indexed draw error "+error);
                    counts.addProperty(tag,count);checked++;device.releaseMcStorage(arena,null);work.callbacks().end10(index,clock);batch.clearMcWorld();
                }
                if(checked!=3||modelIds.size()!=1)throw new AssertionError("Three original model draws or model-buffer reuse absent");
                System.out.println("PASS actual_Work4_CPU_births_and_geometry_pack="+checked+" original_model=80D89C94 original_vertex_count=1118 original_index_count=5760 actual_shared_model_vertex_buffers="+modelIds.size()+" actual_record_counts="+counts+" actual_production_raster_draw_returns=3 GL_error=0 original_geometry_replaced=false MC=false visual=false caller_scene_views_are_finite_fixtures=true");
            }
        }finally{for(int texture:textures)glDeleteTextures(texture);GLFW.glfwDestroyWindow(window);GLFW.glfwTerminate();}
    }
}
