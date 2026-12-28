package com.atlanticpho.destiny2mod.client.mobility;

import com.atlanticpho.destiny2mod.compat.playeranimator.ArmorAnimatorBridge;
import com.google.gson.Gson;
import com.mojang.blaze3d.vertex.*;
import java.util.*;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import org.joml.*;
import java.lang.Math;

/** Original prop geometry, captured at the same MC wrist as skin/armor, drawn after shader resolve. */
public final class ToastProps {
    public static final class Part {float[][] positions,normals,uv;int[][] triangles;}
    record Window(float start,float end){
        Window {
            if(!Float.isFinite(start)||!Float.isFinite(end)||start<0||end<=start)throw new IllegalArgumentException("Invalid prop Work interval");
        }
        boolean visible(float tick){return tick>=start&&tick<end;}
    }
    record Windows(Window chair,Window cup){}
    public static final class Assets {Map<String,Part[]> meshes;Map<String,float[][]> clips;Map<String,Windows> windows;String texture;float scale;}
    private static Assets assets;
    private static ShaderInstance shader;
    private static RenderType type;
    private record Frame(Matrix4f chair,Matrix4f cup,EmoteClient.Toast state,long tick){}
    private static final Map<UUID,Frame> FRAMES=new HashMap<>();
    private record Prop(Matrix4f transform,String mesh,float time,int action,long frame){}
    private static final Map<UUID,List<Prop>> props=new HashMap<>();
    private static Object world;
    public static long propDraws;
    public static long chairDraws,cupDraws;
    public static boolean loaded(){return assets!=null&&shader!=null;}
    public static int capturedCount(){return FRAMES.size();}
    @EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        @SubscribeEvent public static void layers(EntityRenderersEvent.AddLayers e){for(var skin:e.getSkins()){net.minecraft.client.renderer.entity.player.PlayerRenderer r=e.getSkin(skin);if(r!=null)r.addLayer(new Layer(r));}}
        @SubscribeEvent public static void shaders(RegisterShadersEvent e)throws java.io.IOException{
            e.registerShader(new ShaderInstance(e.getResourceProvider(),ResourceLocation.withDefaultNamespace("d2_toast"),
                    DefaultVertexFormat.NEW_ENTITY),s->shader=s);
        }
        @SubscribeEvent public static void resources(RegisterClientReloadListenersEvent event){
            event.registerReloadListener(new PropResources());
        }
    }

    private static final class PropResources extends SimplePreparableReloadListener<Assets>{
        @Override protected Assets prepare(ResourceManager manager,ProfilerFiller profiler){
            var gson=new Gson();
            try(var r=manager.getResourceOrThrow(ResourceLocation.parse("destiny2mod:mobility/luxurious_toast.json")).openAsReader()){
                var a=gson.fromJson(r,Assets.class);
                if(!Float.isFinite(a.scale)||a.scale<=0)throw new IllegalArgumentException("Toast scale");
                for(String role:List.of("chair","cup"))for(var p:a.meshes.get(role)){
                    if(p.positions.length!=p.normals.length||p.positions.length!=p.uv.length)throw new IllegalArgumentException("Toast mesh streams");
                    for(var tri:p.triangles)for(int index:tri)if(index<0||index>=p.positions.length)throw new IllegalArgumentException("Toast mesh index");
                }
                if(!a.clips.keySet().equals(a.windows.keySet()))throw new IllegalArgumentException("Toast grip/Work mismatch");
                for(var clip:a.clips.entrySet()){
                    var schedule=a.windows.get(clip.getKey());
                    if(clip.getValue().length<2||schedule.chair()==null||schedule.cup()==null)throw new IllegalArgumentException("Missing prop keyframes");
                    float last=-1;
                    for(var key:clip.getValue()){
                        if(key.length!=5||!Float.isFinite(key[0])||key[0]<=last)throw new IllegalArgumentException("Invalid toast grip track");
                        last=key[0];
                    }
                }
                try(var input=manager.getResourceOrThrow(ResourceLocation.parse("destiny2mod:mobility/emote_props.json")).openAsReader()){
                    var extra=gson.fromJson(input,Assets.class);
                    for(var entry:extra.meshes.entrySet()){
                        for(var mesh:entry.getValue()){
                            if(mesh.positions.length!=mesh.normals.length||mesh.uv.length!=mesh.positions.length)
                                throw new IllegalArgumentException("Prop attribute count "+entry.getKey());
                            for(var tri:mesh.triangles)for(int i:tri)if(i<0||i>=mesh.positions.length)
                                throw new IllegalArgumentException("Prop index "+entry.getKey());
                        }
                        a.meshes.put(entry.getKey(),entry.getValue());
                    }
                }
                return a;
            }catch(java.io.IOException error){
                throw new java.io.UncheckedIOException("Reading emote props",error);
            }
        }

        @Override protected void apply(Assets prepared,ResourceManager manager,ProfilerFiller profiler){
            var texture=ResourceLocation.parse(prepared.texture);
            Minecraft.getInstance().getTextureManager().getTexture(texture);
            type=createType(texture);
            assets=prepared;
            props.clear();
            FRAMES.clear();
        }
    }
    private static Quaternionf grip(EmoteClient.Toast state,float[][] frames){
        int lo=0,hi=frames.length-1;
        while(hi-lo>1){
            int mid=(lo+hi)>>>1;
            if(frames[mid][0]<=state.time())lo=mid;else hi=mid;
        }
        var a=frames[lo];var b=frames[hi];
        float t=Math.clamp((state.time()-a[0])/Math.max(.001f,b[0]-a[0]),0,1);t=t*t*(3-2*t);
        return new Quaternionf(a[1],a[2],a[3],a[4]).slerp(new Quaternionf(b[1],b[2],b[3],b[4]),t);
    }
    public static final class Layer extends RenderLayer<AbstractClientPlayer,PlayerModel<AbstractClientPlayer>> {
        public Layer(RenderLayerParent<AbstractClientPlayer,PlayerModel<AbstractClientPlayer>> parent){super(parent);ArmorAnimatorBridge.disableAutomaticBodyBend(this);}
        @Override public void render(PoseStack pose,MultiBufferSource buffers,int light,AbstractClientPlayer p,float swing,float amount,float partial,float age,float yaw,float pitch){
            if(world!=p.level()){world=p.level();FRAMES.clear();props.clear();}
            props.remove(p.getUUID());
            int kind=EmoteClient.activeKind(p);
            if((kind==16||kind==17||kind==9)&&!p.isInvisible()&&loaded()
                    &&!com.atlanticpho.destiny2mod.client.compat.IrisShadowPass.active()){
                var sample=EmoteClient.sample(p,partial);
                if(sample!=null)capture(pose,p,kind,sample,EmoteClient.age(p,partial));
            }
            var state=EmoteClient.toast(p,partial);if(state==null||assets==null||p.isInvisible()){FRAMES.remove(p.getUUID());return;}
            ArmorAnimatorBridge.disableAutomaticBodyBend(this);
            var chair=NativePresentationEffects.worldTransform(pose);
            if(chair==null)return;
            Matrix4f arm;
            pose.pushPose();
            try{
                getParentModel().rightArm.translateAndRotate(pose);
                arm=NativePresentationEffects.worldTransform(pose);
            }finally{pose.popPose();}
            if(arm==null)return;
            var joint=EmoteClient.joint(EmoteClient.sample(p,partial),"rightArm");
            var mounted=mount(chair,arm,joint,state,p.level().getGameTime());
            if(mounted==null)FRAMES.remove(p.getUUID());else FRAMES.put(p.getUUID(),mounted);
        }
        private Matrix4f wrist(PoseStack pose,EmoteClient.Sample sample,boolean left){
            pose.pushPose();
            try{
                (left?getParentModel().leftArm:getParentModel().rightArm).translateAndRotate(pose);
                var arm=NativePresentationEffects.worldTransform(pose);
                if(arm==null)return null;
                var joint=EmoteClient.joint(sample,left?"leftArm":"rightArm");
                arm.translate(0,.25f,0);
                if(joint!=null)arm.rotate(joint);
                return arm.translate(0,.375f,-.025f);
            }finally{pose.popPose();}
        }
        // Authored particle meshes. Scale and wrist orientation are MC fittings.
        private void capture(PoseStack pose,AbstractClientPlayer player,int action,EmoteClient.Sample sample,float t){
            if(t<6||t>switch(action){case 16->181;case 17->197;default->153;})return;
            var hand=wrist(pose,sample,action!=9);
            if(hand==null)return;
            var list=new java.util.ArrayList<Prop>();
            long seq=com.atlanticpho.destiny2mod.client.event.ClientEvent.frameSeq();
            float seconds=t/20;
            var center=hand.getTranslation(new org.joml.Vector3f());
            var body=new Matrix4f().translation(center).rotateY((float)Math.toRadians(-player.yBodyRot));
            if(action==9){
                list.add(new Prop(body.rotateX(-(float)Math.PI/2).scale(.49f),"80D9E522",seconds,action,seq));
            }else if(action==17){
                list.add(new Prop(body.translate(0,-.145f,0).rotateX(-(float)Math.PI/2).scale(.53f),"80D9E6F5",seconds,action,seq));
            }else{
                list.add(new Prop(body.translate(0,.065f,0).rotateX(-(float)Math.PI/2).scale(.22f),"80D9E38C",seconds,action,seq));
                var other=wrist(pose,sample,false);
                if(other!=null)list.add(new Prop(other.rotateX(-(float)Math.PI/2).scale(.11f),"80D9E386",seconds,action,seq));
            }
            props.put(player.getUUID(),list);
        }
    }
    // Both roots are owned by the caller. The cup starts in the actual upper
    // arm frame, then follows the same elbow and hand orientation as the skin.
    private static Frame mount(Matrix4f root,Matrix4f arm,Quaternionf joint,EmoteClient.Toast state,long tick){
        var frames=assets.clips.get(state.clip());
        if(frames==null)return null;
        root.translate(0,1.5f,0).scale(assets.scale).mul(new Matrix4f().set(0,0,-1,0, 1,0,0,0, 0,-1,0,0, 0,0,0,1));
        arm.translate(0,.25f,0);
        if(joint!=null)arm.rotate(joint);
        arm.translate(0,.375f,-.025f).rotate(grip(state,frames)).scale(assets.scale);
        return new Frame(root,arm,state,tick);
    }
    public static void preview(PoseStack pose,MultiBufferSource.BufferSource buffers,Matrix4f arm,Quaternionf joint,EmoteClient.Toast state){
        if(!loaded())return;
        // The caller already holds the menu model/view in pose. Never enqueue
        // a menu frame for a world entity, including the local player.
        var mounted=mount(new Matrix4f(),new Matrix4f(arm),joint,state,0);
        if(mounted!=null)drawFrame(pose,buffers,mounted,false);
    }
    private static RenderType createType(ResourceLocation texture){
        return RenderType.create("destiny2_toast_props",DefaultVertexFormat.NEW_ENTITY,VertexFormat.Mode.TRIANGLES,32768,false,false,
            RenderType.CompositeState.builder().setShaderState(new RenderStateShard.ShaderStateShard(()->shader))
                .setTextureState(new RenderStateShard.TextureStateShard(texture,false,false))
                .setTransparencyState(RenderStateShard.ADDITIVE_TRANSPARENCY).setCullState(RenderStateShard.NO_CULL)
                .setWriteMaskState(RenderStateShard.COLOR_WRITE).createCompositeState(false));
    }
    public static void render(PoseStack pose,MultiBufferSource.BufferSource buffers){
        var mc=Minecraft.getInstance();if(mc.level==null||!loaded())return;
        FRAMES.entrySet().removeIf(e->{var p=mc.level.getPlayerByUUID(e.getKey());return p==null||p.isInvisible()||mc.level.getGameTime()-e.getValue().tick>1||EmoteClient.toast(p,0)==null;});
        for(var frame:FRAMES.values())drawFrame(pose,buffers,frame,true);
        long seq=com.atlanticpho.destiny2mod.client.event.ClientEvent.frameSeq();
        for(var entry:props.entrySet()){
            var p=mc.level.getPlayerByUUID(entry.getKey());
            if(p==null||p.isInvisible())continue;
            for(var item:entry.getValue())if(item.frame==seq&&EmoteClient.activeKind(p)==item.action){
                draw(pose,buffers,item.transform,item.mesh,2,item.time,true);
                propDraws++;
            }
        }
        props.clear();
    }
    private static void drawFrame(PoseStack pose,MultiBufferSource.BufferSource buffers,Frame frame,boolean worldPass){
        var state=frame.state;
        var windows=assets.windows.get(state.clip());
        float now=state.time();
        if(windows.chair().visible(now))draw(pose,buffers,frame.chair,"chair",0,(now-windows.chair().start())/20,worldPass);
        if(windows.cup().visible(now))draw(pose,buffers,frame.cup,"cup",1,(now-windows.cup().start())/20,worldPass);
    }
    private static void draw(PoseStack pose,MultiBufferSource.BufferSource buffers,Matrix4f matrix,String name,int kind,float time,boolean worldPass){
        pose.pushPose();
        try{
            pose.mulPose(matrix);var out=buffers.getBuffer(type);
            for(var p:assets.meshes.get(name))for(var tri:p.triangles)for(int i:tri){var v=p.positions[i];var n=p.normals[i];var uv=p.uv[i];
                out.addVertex(pose.last(),v[0],v[1],v[2]).setColor(1f,1f,1f,1f).setUv(uv[0],uv[1]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xf000f0).setNormal(pose.last(),n[0],n[1],n[2]);
            }
            shader.safeGetUniform("PropKind").set(kind);shader.safeGetUniform("EffectTime").set(time);
            var mc=Minecraft.getInstance();
            buffers.endBatch(type);
            if(worldPass){if(kind==0)chairDraws++;else if(kind==1)cupDraws++;}
        }finally{pose.popPose();}
    }
}
