package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.bedrock.*;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.*;
import com.google.gson.*;
import com.mojang.blaze3d.platform.*;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.lwjgl.opengl.*;
import java.nio.file.*;
import java.util.*;

/** Opt-in real-client model-only benchmark. No player/world/AI is created or modified. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class WalkerRenderBenchmark {
    static {if(Boolean.getBoolean("destiny2mod.walkerBenchmark"))poll();}
    private static void poll(){java.util.concurrent.CompletableFuture.delayedExecutor(3,java.util.concurrent.TimeUnit.SECONDS).execute(()->Minecraft.getInstance().execute(()->{
        var mc=Minecraft.getInstance();System.out.println("WALKER_POLL "+mc.screen+" overlay="+mc.getOverlay()+" noRender="+mc.noRender);
        mc.noRender=false;org.lwjgl.glfw.GLFW.glfwShowWindow(mc.getWindow().getWindow());
        org.lwjgl.glfw.GLFW.glfwRestoreWindow(mc.getWindow().getWindow());
        if(mc.screen!=null&&mc.getOverlay()==null&&!started){started=true;mc.setScreen(new Bench());}poll();
    }));}
    private static boolean started;
    private static int ticks;
    @SubscribeEvent public static void tick(net.neoforged.neoforge.client.event.ScreenEvent.Render.Post e) {
        if(!Boolean.getBoolean("destiny2mod.walkerBenchmark")||started)return;
        var mc=Minecraft.getInstance();
        if(ticks++%120==0)System.out.println("WALKER_BENCH_WAIT "+mc.screen+" overlay="+mc.getOverlay());
        if(mc.screen!=null&&mc.getOverlay()==null){started=true;mc.setScreen(new Bench());}
    }
    private static final class Bench extends Screen {
        final Path dir=Path.of(System.getProperty("destiny2mod.walkerBenchmark.dir"));
        final List<Map<String,Object>> samples=new ArrayList<>();
        final BedrockModel model;
        final ResourceLocation texture=ResourceLocation.fromNamespaceAndPath("destiny2mod","walker_benchmark");
        final MultiBufferSource.BufferSource buffers=MultiBufferSource.immediate(new ByteBufferBuilder(8*1024*1024));
        final int[] counts={0,1,4,8};
        final int[] queries=new int[32];final int[] querySamples=new int[32];
        int cubeCount; int stage,frame,qi;long start,last; boolean finished;
        Bench(){super(Component.literal("Walker render benchmark"));
            try{
                var g=new GsonBuilder().registerTypeAdapter(CubesItem.class,new CubesItem.Deserializer()).create();
                var json=JsonParser.parseString(Files.readString(dir.resolve("model.geo.json"))).getAsJsonObject();
                // BB uses +Y up, the existing gun loader reflects Y. Conjugate
                // authored rotations by that reflection before this loader reads them.
                for(var be:json.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones")){
                    var b=be.getAsJsonObject();if(b.has("cubes"))cubeCount+=b.getAsJsonArray("cubes").size();reflectRotation(b);if(b.has("cubes"))for(var c:b.getAsJsonArray("cubes"))reflectRotation(c.getAsJsonObject());
                }
                var geo=g.fromJson(json,BedrockModelPOJO.class);
                model=new BedrockModel(geo,BedrockVersion.NEW);
                var st=JsonParser.parseString(Files.readString(dir.resolve("model.states.json"))).getAsJsonObject();
                for(var n:st.getAsJsonObject("state_rules").getAsJsonArray("default_hidden")){var b=model.getNode(n.getAsString());if(b!=null)b.visible=false;}
                var boss=model.getNode("boss_rocket_launcher");if(boss!=null)boss.visible=false;
                var mc=Minecraft.getInstance();mc.getTextureManager().register(texture,new DynamicTexture(NativeImage.read(Files.newInputStream(dir.resolve("model.png")))));
                mc.options.enableVsync().set(false);mc.options.framerateLimit().set(260);mc.options.pauseOnLostFocus=false;
                GL15.glGenQueries(queries);Arrays.fill(querySamples,-1);
                start=last=System.nanoTime();
            }catch(Exception ex){throw new RuntimeException(ex);}
        }
        static void reflectRotation(JsonObject object){if(object.has("rotation")){var a=object.getAsJsonArray("rotation");a.set(0,new JsonPrimitive(-a.get(0).getAsFloat()));a.set(2,new JsonPrimitive(-a.get(2).getAsFloat()));}}
        @Override public void render(GuiGraphics gg,int mx,int my,float delta){
            if(finished)return;
            long now=System.nanoTime();double elapsed=(now-start)/1e9;
            if(elapsed>12){stage++;start=now;elapsed=0;if(stage==counts.length){finish();return;}}
            gg.fill(0,0,width,height,0xff182027);gg.flush();
            int slot=qi++%queries.length;
            if(querySamples[slot]>=0){long ns=GL33.glGetQueryObjectui64(queries[slot],GL15.GL_QUERY_RESULT);samples.get(querySamples[slot]).put("gpu_ms",ns/1e6);querySamples[slot]=-1;}
            long t=System.nanoTime();GL15.glBeginQuery(GL33.GL_TIME_ELAPSED,queries[slot]);
            Lighting.setupForEntityInInventory();
            var type=RenderType.entityCutout(texture);var consumer=buffers.getBuffer(type);var ps=gg.pose();
            int count=counts[stage];float size=height/(count<=1?4.7f:9.4f);
            for(int i=0;i<count;i++){
                ps.pushPose();ps.translate(count<=1?width*.5:width*(.125+.25*(i%4)),count<=1?height*.86:height*(.46+.46*(i/4)),140);
                ps.scale(size,size,size);ps.translate(0,-1.5,0);ps.mulPose(Axis.YP.rotation(.65f));
                model.getNode("root").render(ps,ItemDisplayContext.GUI,consumer,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);
                ps.popPose();
            }
            buffers.endBatch(type);GL15.glEndQuery(GL33.GL_TIME_ELAPSED);
            double cpu=(System.nanoTime()-t)/1e6;
            if(elapsed>4){var row=new LinkedHashMap<String,Object>();row.put("instances",count);row.put("frame",frame);row.put("cpu_ms",cpu);row.put("frame_ms",(now-last)/1e6);samples.add(row);querySamples[slot]=samples.size()-1;}
            gg.drawString(font,"Walker "+cubeCount+" cubes | instances="+count+" | MODEL ONLY / NO AI",12,12,0xffffffff);
            gg.flush();if(stage==1&&elapsed>6&&!Files.exists(dir.resolve("screenshots/client-model.png")))Screenshot.grab(dir.toFile(),"client-model.png",Minecraft.getInstance().getMainRenderTarget(),c->{});
            frame++;last=now;
        }
        void finish(){finished=true;try{
            for(int i=0;i<queries.length;i++)if(querySamples[i]>=0)samples.get(querySamples[i]).put("gpu_ms",GL33.glGetQueryObjectui64(queries[i],GL15.GL_QUERY_RESULT)/1e6);
            var report=new LinkedHashMap<String,Object>();report.put("cube_count",cubeCount);report.put("scope","Minecraft/NeoForge client GUI model-only; no AI, world terrain, shadows or shader pack");report.put("gpu",GL11.glGetString(GL11.GL_RENDERER));report.put("driver",GL11.glGetString(GL11.GL_VERSION));report.put("window",List.of(Minecraft.getInstance().getWindow().getWidth(),Minecraft.getInstance().getWindow().getHeight()));report.put("samples",samples);
            Files.writeString(dir.resolve("results.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report));
            GL15.glDeleteQueries(queries);Minecraft.getInstance().stop();
        }catch(Exception ex){throw new RuntimeException(ex);}}
        @Override public boolean isPauseScreen(){return false;}
    }
}
