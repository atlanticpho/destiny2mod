package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.combat.*;
import com.google.gson.Gson;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import java.util.function.Consumer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.opengl.*;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Original target-layout assets with explicit Minecraft projection/layout/clock
 * adapters. HUD pixels remain outside world TAA; no gun geometry/FBO/readback. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class SourceTargetHudRenderer {
    private static final Matrix4f VIEW=new Matrix4f(),PROJECTION=new Matrix4f();
    private static Object world;
    private static net.minecraft.world.phys.Vec3 camera;
    private record Definition(SourceTargetHudProgram program,ResourceLocation texture){}
    private static Map<ResourceLocation,Definition> programs=Map.of();
    private static final Map<UUID,Long> STARTS=new HashMap<>();
    private static String instance;
    private static long draws,rectangles;
    public static long drawsForTest(){return draws;}
    public static long rectanglesForTest(){return rectangles;}
    @SubscribeEvent public static void view(RenderLevelStageEvent e){
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_LEVEL)return;
        var level=Minecraft.getInstance().level;
        if(world!=level){STARTS.clear();instance=null;world=level;}
        VIEW.set(e.getModelViewMatrix());PROJECTION.set(e.getProjectionMatrix());camera=e.getCamera().getPosition();
    }
    private static SourceTargetHudProgram program(String path){
        var definition=programs.get(ResourceLocation.tryParse(path));return definition==null?null:definition.program();
    }
    static Map<ResourceLocation,Definition> preparePrograms(ResourceManager resources){
        var gson=new Gson();
        var result=new HashMap<ResourceLocation,Definition>();
        resources.listResources("native_hud",id->id.getPath().endsWith(".json")).forEach((id,resource)->{
            try(var reader=resource.openAsReader()){
                var value=gson.fromJson(reader,SourceTargetHudProgram.class);value.prepare();
                var texture=ResourceLocation.parse(value.texture);resources.getResourceOrThrow(texture);
                result.put(id,new Definition(value,texture));
            }catch(Exception failure){throw new IllegalStateException("Cannot prepare original target HUD "+id,failure);}
        });
        return Map.copyOf(result);
    }
    public static void directReads(ResourceLocation gun,Consumer<ResourceLocation> read){
        var profile=com.atlanticpho.destiny2mod.api.TimelessAPI.getCommonGunIndex(gun).map(index->index.getGunData().getSourceRocketTracking()).orElse(null);
        if(profile!=null&&profile.targetHud!=null){
            var definition=Objects.requireNonNull(programs.get(ResourceLocation.parse(profile.targetHud)),"Unprepared target HUD");
            read.accept(definition.texture());
        }
    }
    @SubscribeEvent public static void draw(RenderGuiEvent.Post e){
        var mc=Minecraft.getInstance();
        if(mc.player==null||mc.level==null||world!=mc.level||camera==null||mc.screen!=null||mc.options.hideGui
            ||mc.getCameraEntity()!=mc.player){STARTS.clear();return;}
        var stack=mc.player.getMainHandItem();var profile=SourceRocketTrackingProfile.of(stack);
        if(profile==null||profile.targetHud==null){STARTS.clear();instance=null;return;}
        String current=ShotContext.weaponId(stack);if(!Objects.equals(current,instance)){STARTS.clear();instance=current;}
        var targets=SourceRocketVisualState.markers(mc.player,stack);Set<UUID> alive=new HashSet<>();
        for(var target:targets)alive.add(target.uuid());STARTS.keySet().retainAll(alive);
        if(targets.isEmpty())return;
        var program=program(profile.targetHud);if(program==null)return;
        var image=programs.get(ResourceLocation.parse(profile.targetHud)).texture();
        var resident=mc.getTextureManager().getTexture(image,null);
        if(resident==null||!PreparedTextureUploads.ready(resident))return;
        var g=e.getGuiGraphics();int width=g.guiWidth(),height=g.guiHeight();
        float partial=e.getPartialTick().getGameTimeDeltaPartialTick(true);long tick=mc.level.getGameTime();
        List<Quad> quads=new ArrayList<>(targets.size()*12);
        var clip=new Vector4f();var root=new Matrix4f();
        java.util.function.Function<UUID,Long> started=unused->tick;
        for(var row:targets){
            var target=mc.level.getEntity(row.entityId());if(target==null)continue;
            long start=STARTS.computeIfAbsent(row.uuid(),started);
            var center=target.getBoundingBox().getCenter().add(target.getPosition(partial).subtract(target.position()));
            clip.set((float)(center.x-camera.x),(float)(center.y-camera.y),(float)(center.z-camera.z),1);
            VIEW.transform(clip);PROJECTION.transform(clip);
            if(!Float.isFinite(clip.x)||!Float.isFinite(clip.y)||!Float.isFinite(clip.w)||Math.abs(clip.w)<1e-6f)continue;
            float nx=clip.x/Math.abs(clip.w),ny=-clip.y/Math.abs(clip.w);
            boolean outside=clip.w<=0||Math.abs(nx)>1||Math.abs(ny)>1;
            float x=(nx+1)*width/2f,y=(ny+1)*height/2f;
            if(outside){float limit=Math.max(Math.abs(nx),Math.abs(ny));if(limit<1e-6f){nx=0;ny=1;limit=1;}
                x=width/2f+nx/limit*(width/2f-height*.06f);y=height/2f+ny/limit*(height/2f-height*.06f);}
            // Original top/left strokes rotated -45 degrees form a left-facing
            // chevron at zero node21 rotation. Convert MC bearing from +X to
            // this authored -X basis; this is an MC viewport adapter.
            float angle=(float)Math.toDegrees(Math.atan2(ny,nx))+180;
            var sample=program.sample(row.progress(),Math.max(0,(tick-start+partial)/20f));
            append(program,sample,root.set(g.pose().last().pose()).translate(x,y,0),height,outside,angle,quads);
        }
        if(quads.isEmpty())return;
        g.flush();var shader=RenderSystem.getShader();int texture=RenderSystem.getShaderTexture(0);
        boolean blend=GL11.glIsEnabled(GL11.GL_BLEND),depth=GL11.glIsEnabled(GL11.GL_DEPTH_TEST),cull=GL11.glIsEnabled(GL11.GL_CULL_FACE);
        int src=GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB),dst=GL11.glGetInteger(GL14.GL_BLEND_DST_RGB),
            srcA=GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA),dstA=GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA),
            eq=GL11.glGetInteger(GL20.GL_BLEND_EQUATION_RGB),eqA=GL11.glGetInteger(GL20.GL_BLEND_EQUATION_ALPHA);
        try{
            RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.blendEquation(GL14.GL_FUNC_ADD);
            RenderSystem.disableDepthTest();RenderSystem.disableCull();RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            RenderSystem.setShaderTexture(0,image);
            var b=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
            for(var q:quads){vertex(b,q,0,0);vertex(b,q,0,1);vertex(b,q,1,1);vertex(b,q,1,0);}
            BufferUploader.drawWithShader(b.buildOrThrow());draws++;rectangles+=quads.size();
        }finally{
            RenderSystem.setShader(()->shader);RenderSystem.setShaderTexture(0,texture);
            RenderSystem.blendFuncSeparate(src,dst,srcA,dstA);GL20.glBlendEquationSeparate(eq,eqA);
            if(blend)RenderSystem.enableBlend();else RenderSystem.disableBlend();
            if(depth)RenderSystem.enableDepthTest();else RenderSystem.disableDepthTest();
            if(cull)RenderSystem.enableCull();else RenderSystem.disableCull();
        }
    }
    private record Quad(Matrix4f pose,float width,float height,float[] color){}
    private static void vertex(BufferBuilder b,Quad q,float u,float v){
        b.addVertex(q.pose,u*q.width,v*q.height,0).setUv(u,v).setColor(q.color[0],q.color[1],q.color[2],q.color[3]);
    }
    private static void append(SourceTargetHudProgram p,SourceTargetHudProgram.Value[] sample,Matrix4f root,float extent,
                               boolean outside,float bearing,List<Quad> quads){
        var matrices=new Matrix4f[sample.length];var colors=new float[sample.length][];
        matrices[0]=root;colors[0]=new float[]{1,1,1,1};
        // These branches are actual source connections from root port 818.
        // Minecraft's viewport supplies their explicit adapter input.
        int index=0;
        for(var n:p.nodes){
            index++;
            if(matrices[n.parentIndex]==null||(n.id==p.onScreenNode&&outside)||(n.id==p.offScreenNode&&!outside))continue;
            var s=sample[index];float x=n.x*extent,y=n.y*extent,w=s.width()*extent,h=s.height()*extent;
            Matrix4f m=new Matrix4f(matrices[n.parentIndex]);
            if(n.kind.equals("layout")){
                // MC layout adapter retains authored child-space dimensions.
                float naturalW=n.desiredWidth*extent,naturalH=n.desiredHeight*extent;
                if(n.width!=null||n.animateWidth)x+=(naturalW-w)/2;
                if(n.height!=null||n.animateHeight)y+=(naturalH-h)/2;
                m.translate(x,y,0).scale(naturalW>0?w/naturalW:1,naturalH>0?h/naturalH:1,1);
            }else m.translate(x,y,0);
            if(n.kind.equals("rotation")){
                float angle=n.rotation+(outside&&n.id==p.offScreenRotation?bearing:0);
                m.translate(n.pivotX*extent,n.pivotY*extent,0).rotateZ((float)Math.toRadians(angle)).translate(-n.pivotX*extent,-n.pivotY*extent,0);
            }
            matrices[index]=m;float[] inherited=colors[n.parentIndex],color=s.color().clone();
            for(int i=0;i<4;i++)color[i]*=inherited[i];color[3]*=s.opacity();colors[index]=color;
            if(n.kind.equals("image")&&w>0&&h>0&&color[3]>0)quads.add(new Quad(m,w,h,color));
        }
    }
    @SubscribeEvent public static void unload(net.neoforged.neoforge.event.level.LevelEvent.Unload event){
        if(world==event.getLevel())clear();
    }
    public static void clear(){STARTS.clear();instance=null;world=null;camera=null;}
    @EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
    public static final class Reload {
        @SubscribeEvent public static void register(RegisterClientReloadListenersEvent e){e.registerReloadListener(new SimplePreparableReloadListener<Map<ResourceLocation,Definition>>(){
            @Override protected Map<ResourceLocation,Definition> prepare(ResourceManager manager,ProfilerFiller profiler){return preparePrograms(manager);}
            @Override protected void apply(Map<ResourceLocation,Definition> value,ResourceManager manager,ProfilerFiller profiler){programs=value;clear();}
        });}
    }
    private SourceTargetHudRenderer(){}
}
