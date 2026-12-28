package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockGunModel;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.*;
import java.lang.Math;
import java.util.*;
import java.util.function.Consumer;

/** Actual source meshes/curves, with MC emission, world lighting and casing physics.
 * A shot waits for its owner's rendered sockets. It never borrows another gun's
 * muzzle or places a missing ejection socket at the camera. Queues are bounded.
 */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class NativeWeaponEffects {
    private static final float[][] CORNERS={{-1,1,0,0},{-1,-1,0,1},{1,-1,1,1},{1,1,1,0}};
    @SubscribeEvent public static void shutdown(net.neoforged.neoforge.event.GameShuttingDownEvent event){
        NativeLensDefinitions.closeCubes();
        try{NativeBeamEffects.shutdown();}finally{NativeProjectileEffects.shutdown();}
    }
    public static final class Part { public float[][] positions,normals,uv; public int[][] triangles; }
    public static final class Casing { public String view; public NativeMuzzleFlash.Texture texture; public Part[] parts; }
    public static final class Physics { public float smoke_forward_speed,smoke_up_speed,casing_lifetime,casing_speed,casing_up_speed,gravity; }
    public static final class Profile { public int schema; public float units_per_metre; public NativeMuzzleFlash.Layer[] smoke; public Casing[] casings; public Physics physics; }
    private record Anchor(Vec3 point,Vec3 x,Vec3 y,Vec3 z) {
        Vec3 direction(float x,float y,float z){return this.x.scale(x).add(this.y.scale(y)).add(this.z.scale(z));}
    }
    private record Sockets(ResourceLocation gun,Anchor muzzle,Anchor ejection,boolean first,double time,Map<String,Anchor> named,float pitch,float yaw) {}
    private static final class Shot implements AutoCloseable {
        LivingEntity owner;ResourceLocation gun;double requested,started=-1,lifetime;int variant,aim;boolean first;
        Sockets sockets;Profile profile;Vec3 casingPosition,casingVelocity;double casingAge;boolean landed;
        final Map<NativeMuzzleFlash.Layer,List<NativeMuzzleFlash.MaskLease>> masks=new IdentityHashMap<>();
        NativeMuzzleFlash.MaskLease mask(NativeMuzzleFlash.Layer layer,int index){
            var leases=masks.get(layer);
            if(leases==null){
                var first=NativeMuzzleFlash.acquireMask(layer);if(first==null)return null;
                leases=new ArrayList<>();leases.add(first);masks.put(layer,leases);
            }
            while(leases.size()<=index){
                var next=NativeMuzzleFlash.acquireMask(layer);if(next==null)return null;
                leases.add(next);
            }
            return leases.get(index);
        }
        @Override public void close(){
            masks.values().forEach(leases->leases.forEach(NativeMuzzleFlash.MaskLease::close));masks.clear();
        }
    }
    private record Billboard(Shot shot,NativeMuzzleFlash.Layer layer,float[] sample,ResourceLocation texture) {}
    private static final Map<Integer,Sockets> SOCKETS=new HashMap<>();
    private static final List<Shot> SHOTS=new ArrayList<>();
    private static void clearShots(){SHOTS.forEach(Shot::close);SHOTS.clear();}
    private static final List<Billboard> FRAME=new ArrayList<>();
    private static final ProjectileMuzzleProjection CAMERA=new ProjectileMuzzleProjection();
    private static Object world;private static boolean worldPass;
    private static long definitionsGeneration=-1;
    public static float effectTimeSeconds(){return (float)(clock%28800);}
    /** Persistent producer clocks must not inherit the shader time wrap. */
    public static double effectElapsedSeconds(){return clock;}
    private static long lastNanos;private static double clock;private static int serial;
    private static net.minecraft.client.renderer.ShaderInstance worldShader;
    private static final Map<String,RenderType> TYPES=new HashMap<>();
    private static final net.minecraft.client.renderer.RenderStateShard.TransparencyStateShard TRACE_BLEND=new net.minecraft.client.renderer.RenderStateShard.TransparencyStateShard("source_trace_muzzle_add",()->{
        RenderSystem.enableBlend();RenderSystem.blendFuncSeparate(com.mojang.blaze3d.platform.GlStateManager.SourceFactor.ONE,com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,com.mojang.blaze3d.platform.GlStateManager.SourceFactor.ONE,com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
    },()->{RenderSystem.disableBlend();RenderSystem.defaultBlendFunc();});
    static void register(net.neoforged.neoforge.client.event.RegisterShadersEvent event) throws java.io.IOException {
        NativeWeaponLayers.reload();
        NativeSpinUpInput.clear();
        com.atlanticpho.destiny2mod.client.sound.NativeWeaponSequenceAudio.clear();
        com.atlanticpho.destiny2mod.client.sound.NativeWeaponAudio.clearProfiles();
        NativeProjectileEffects.register(event);
        NativeBeamEffects.register(event);
        NativeTraitActors.register(event);
        NativePerkParticles.register(event);
        TYPES.clear();clearShots();SOCKETS.clear();
        event.registerShader(new net.minecraft.client.renderer.ShaderInstance(event.getResourceProvider(),ResourceLocation.withDefaultNamespace("d2_world_effect"),com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY),s->worldShader=s);
    }
    private static RenderType type(ResourceLocation texture,boolean mesh){
        return type(texture,mesh,false);
    }
    private static RenderType type(ResourceLocation texture,boolean mesh,boolean additive){
        return type(texture,mesh,additive,false);
    }
    private static RenderType type(ResourceLocation texture,boolean mesh,boolean additive,boolean nativeSampler){
        return type(texture,mesh,additive,nativeSampler,false);
    }
    private static RenderType type(ResourceLocation texture,boolean mesh,boolean additive,boolean nativeSampler,boolean trace){
        return TYPES.computeIfAbsent(texture+":"+mesh+":"+additive+":"+nativeSampler+":"+trace,key->RenderType.create("destiny2_source_world_effect",com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY,
            mesh?com.mojang.blaze3d.vertex.VertexFormat.Mode.TRIANGLES:com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS,256,false,true,
            RenderType.CompositeState.builder().setShaderState(new net.minecraft.client.renderer.RenderStateShard.ShaderStateShard(()->worldShader))
                .setTextureState(new net.minecraft.client.renderer.RenderStateShard.TextureStateShard(texture,nativeSampler,nativeSampler))
                .setTransparencyState(trace?TRACE_BLEND:additive?net.minecraft.client.renderer.RenderStateShard.ADDITIVE_TRANSPARENCY:net.minecraft.client.renderer.RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                .setCullState(net.minecraft.client.renderer.RenderStateShard.NO_CULL)
                .setLightmapState(net.minecraft.client.renderer.RenderStateShard.LIGHTMAP)
                .setWriteMaskState(mesh?net.minecraft.client.renderer.RenderStateShard.COLOR_DEPTH_WRITE:net.minecraft.client.renderer.RenderStateShard.COLOR_WRITE)
                .createCompositeState(false)));
    }
    private static ResourceLocation gun(ItemStack stack){var item=IGun.getIGunOrNull(stack);return item==null?null:item.getGunId(stack);}
    private static void definitionsChanged(){
        long generation=NativeWeaponEffectDefinitions.generation();
        if(definitionsGeneration!=generation){definitionsGeneration=generation;clearShots();SOCKETS.clear();}
    }
    private static Profile profile(ResourceLocation id){
        definitionsChanged();return NativeWeaponEffectDefinitions.world(id);
    }
    /** The same world layers consumed by frame(), without shot/world state. */
    private static void worldLayers(ResourceLocation gun,Consumer<NativeMuzzleFlash.Layer> out){
        var world=NativeWeaponEffectDefinitions.world(gun);
        if(world!=null)for(var layer:world.smoke)out.accept(layer);
        var muzzle=NativeMuzzleFlash.profile(gun);
        if(muzzle!=null)for(var layer:muzzle.layers)
            if(!"first".equals(layer.view)||layer.axial||layer.source_billboard)out.accept(layer);
    }
    private static boolean baked(NativeMuzzleFlash.Layer layer){return layer.trace_flash_mode==0&&!layer.moving_mask;}
    private static void nativeTextures(NativeMuzzleFlash.Layer layer,Consumer<NativeMuzzleFlash.Texture> out){
        if(layer.trace_flash_mode!=0){
            out.accept(layer.texture);
            if(layer.trace_flash_mode>=4){
                if(layer.atlas!=null)out.accept(layer.atlas);
                if(layer.distortion!=null)out.accept(layer.distortion);
                if(layer.palette!=null)out.accept(layer.palette);
            }
        }else if(layer.moving_mask){out.accept(layer.texture);out.accept(layer.atlas);out.accept(layer.distortion);}
    }
    static void directReads(ResourceLocation gun,Consumer<ResourceLocation> out){
        worldLayers(gun,layer->{if(baked(layer))NativeMuzzleFlash.directReads(layer,out);});
        var world=NativeWeaponEffectDefinitions.world(gun);
        if(world!=null)for(var casing:world.casings)out.accept(NativeMuzzleFlash.directLocation(casing.texture));
    }
    static void mipReads(ResourceLocation gun,Consumer<NativeMipTexture.Sampler> out){
        worldLayers(gun,layer->nativeTextures(layer,texture->out.accept(NativeMuzzleFlash.sourceSampler(texture))));
    }
    static void maskLayers(ResourceLocation gun,Consumer<NativeMuzzleFlash.Layer> out){
        worldLayers(gun,layer->{if(baked(layer))out.accept(layer);});
    }
    private static AbstractTexture residentSource(NativeMuzzleFlash.Texture source){
        return NativeMuzzleFlash.residentTexture(NativeMuzzleFlash.residentSourceTexture(source,true));
    }
    public static void onShot(LivingEntity owner,ItemStack stack){
        var mc=Minecraft.getInstance();if(!mc.isSameThread()){var snapshot=stack.copy();mc.execute(()->onShot(owner,snapshot));return;}
        if(owner.level()!=mc.level)return;var id=gun(stack);if(id==null)return;
        WeaponResourcePreparation.requestEffects(id);
        com.atlanticpho.destiny2mod.client.sound.RenegadesExoticAudio.shoot(owner,stack);
        NativeWeaponLayers.confirmedShot(owner,stack);
        var p=profile(id);var flash=NativeMuzzleFlash.profile(id);if(p==null&&flash==null)return;
        var s=new Shot();s.owner=owner;s.gun=id;s.requested=clock;s.variant=Math.floorMod(++serial,8);s.profile=p;
        s.first=owner==mc.player&&mc.options.getCameraType().isFirstPerson();
        s.aim=s.first?Math.clamp(Math.round(com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator.fromLocalPlayer(mc.player).getClientAimingProgress(1f)*10),0,10):0;
        if(p!=null)for(var layer:p.smoke)if(s.first=="first".equals(layer.view))
            s.lifetime=Math.max(s.lifetime,layer.delay+layer.aim_steps[s.aim][s.variant].lifetime);
        if(flash!=null)for(var layer:flash.layers)if(s.first=="first".equals(layer.view)&&(!s.first||layer.axial||layer.source_billboard))
            s.lifetime=Math.max(s.lifetime,layer.delay+layer.aim_steps[s.aim][s.variant].lifetime);
        if(SHOTS.size()>=64)SHOTS.remove(0).close();SHOTS.add(s);
    }
    public static void capture(PoseStack pose,BedrockGunModel model,ItemStack stack,boolean first){
        var mc=Minecraft.getInstance();var held=HeldWeaponRenderContext.current();
        var owner=first?mc.player:held==null?null:held.owner();
        if(owner==null||mc.level==null||(!first&&!worldPass))return;
        if(!first&&owner==mc.player&&mc.options.getCameraType().isFirstPerson())return;
        var id=gun(stack);if(id==null||profile(id)==null&&NativeMuzzleFlash.profile(id)==null&&NativeBeamEffects.profile(id)==null)return;
        var muzzle=anchor(pose,model,model.muzzleSocket(),first);if(muzzle==null)return;
        var named=new HashMap<String,Anchor>();named.put("muzzle_flash",muzzle);
        var flashes=NativeMuzzleFlash.profile(id);
        if(flashes!=null)for(var layer:flashes.layers)if(layer.anchor!=null&&!named.containsKey(layer.anchor)){
            var a=anchor(pose,model,layer.anchor,first);if(a!=null)named.put(layer.anchor,a);
        }
        var camera=mc.gameRenderer.getMainCamera();
        SOCKETS.put(owner.getId(),new Sockets(id,muzzle,anchor(pose,model,"source_ejection",first),first,clock,named,camera.getXRot(),camera.getYRot()));
        if(first)NativeBeamEffects.renderCapturedFirstPerson(owner.getId(),id,muzzle.point);
    }
    private static Anchor anchor(PoseStack pose,BedrockGunModel model,String name,boolean first){
        var part=model.getNode(name);if(part==null)return null;
        var path=new ArrayDeque<com.atlanticpho.destiny2mod.client.bedrock.BedrockPart>();
        while(part!=null){path.addFirst(part);part=part.getParent();}
        var local=new PoseStack();local.last().pose().set(pose.last().pose());for(var node:path)node.translateAndRotateAndScale(local);
        var matrix=new Matrix4f(RenderSystem.getModelViewMatrix()).mul(local.last().pose());
        Vec3 p=point(matrix,first),x=point(new Matrix4f(matrix).translate(.01f,0,0),first),y=point(new Matrix4f(matrix).translate(0,.01f,0),first),z=point(new Matrix4f(matrix).translate(0,0,.01f),first);
        return p==null||x==null||y==null||z==null?null:new Anchor(p,x.subtract(p).scale(100),y.subtract(p).scale(100),z.subtract(p).scale(100));
    }
    private static Vec3 point(Matrix4f matrix,boolean first){
        var mc=Minecraft.getInstance();Vector3f result;
        if(first){var value=CAMERA.worldOffset(matrix,RenderSystem.getProjectionMatrix());if(value.isEmpty())return null;result=value.get();}
        else {var inverse=CAMERA.inverseView();if(inverse.isEmpty())return null;
            var v=new Vector4f(0,0,0,1).mul(matrix).mul(inverse.get());if(!v.isFinite()||Math.abs(v.w)<1e-5)return null;result=new Vector3f(v.x/v.w,v.y/v.w,v.z/v.w);}
        return new Vec3(result).add(mc.gameRenderer.getMainCamera().getPosition());
    }
    /** Current rendered source socket for continuous visual attachments only.
     * This never changes the confirmed shot origin or server collision path.
     */
    static Vec3 beamMuzzle(int shooter,ResourceLocation gun,boolean first){
        var mc=Minecraft.getInstance();if(world!=mc.level)return null;
        var socket=SOCKETS.get(shooter);
        if(socket==null||!socket.gun.equals(gun)||socket.first!=first||clock-socket.time>.15)return null;
        if(first){
            if(mc.player==null||mc.player.getId()!=shooter)return null;
            var offset=ProjectileMuzzleCapture.forShot(mc.player.getMainHandItem());
            if(offset==null)return null;
            var camera=mc.gameRenderer.getMainCamera();
            return camera.getPosition().add(com.atlanticpho.destiny2mod.combat.ProjectileMuzzle.worldOffset(offset,camera.getXRot(),camera.getYRot()));
        }
        return socket.muzzle.point;
    }
    @SubscribeEvent public static void logout(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event){
        NativeProjectileHdr.release();
        NativeBeamEffects.releaseViewport();
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Pre event){
        definitionsChanged();
        NativeBeamEffects.beginFrame();
        NativeTraitActors.beginFrame();
        MiniScreebRenderer.beginFrame();
        NativePerkParticles.worldChanged();
        var mc=Minecraft.getInstance();long now=System.nanoTime();double delta=lastNanos==0?0:Math.min(.1,(now-lastNanos)*1e-9);lastNanos=now;
        if(world!=mc.level){world=mc.level;clearShots();SOCKETS.clear();}if(!mc.isPaused())clock+=delta;
        RenegadesEnergyRenderer.beginFrame();SourceEffigyOrbRenderer.beginFrame();FRAME.clear();worldPass=false;if(mc.level==null)return;
        SOCKETS.entrySet().removeIf(e->clock-e.getValue().time>.3);
        for(var iterator=SHOTS.iterator();iterator.hasNext();){
            var s=iterator.next();
            if(s.owner.isRemoved()||s.owner.level()!=mc.level){s.close();iterator.remove();continue;}
            if(s.started<0){var socket=SOCKETS.get(s.owner.getId());
                if(socket==null||!socket.gun.equals(s.gun)||socket.first!=s.first){if(clock-s.requested>.25){s.close();iterator.remove();}continue;}
                s.sockets=socket;s.started=clock;
                if(socket.ejection!=null&&s.profile!=null){s.casingPosition=socket.ejection.point;
                    var physics=s.profile.physics;s.lifetime=Math.max(s.lifetime,physics.casing_lifetime);s.casingVelocity=socket.ejection.z.normalize().scale(-physics.casing_speed).add(0,physics.casing_up_speed,0);}
            }
            double age=clock-s.started;
            if(age>=s.lifetime){s.close();iterator.remove();continue;}
            if(s.profile!=null){for(var layer:s.profile.smoke)if(s.first=="first".equals(layer.view))prepare(s,layer,(float)age);
                if(age>=s.profile.physics.casing_lifetime)s.casingPosition=null;
                else moveCasing(s,age);
            }
            var p=NativeMuzzleFlash.profile(s.gun);if(p!=null)for(var layer:p.layers)if(s.first=="first".equals(layer.view)&&(!s.first||layer.axial||layer.source_billboard))prepare(s,layer,(float)age);
        }
    }
    private static void prepare(Shot s,NativeMuzzleFlash.Layer layer,float age){
        age-=layer.delay;
        var track=layer.aim_steps[s.aim][s.variant];if(age<0||age>=track.lifetime)return;
        if(layer.trace_flash_mode!=0){
            var points=track.trace_points==null?new NativeMuzzleFlash.Track[]{track}:track.trace_points;
            if(FRAME.size()+points.length>256)return;
            var texture=NativeMuzzleFlash.residentSourceTexture(layer.texture,true);
            if(texture==null)return;
            for(var point:points)FRAME.add(new Billboard(s,layer,NativeMuzzleFlash.sample(point,age),texture));
            return;
        }
        // A source expansion is an atomic group under the MC frame budget.
        int count=layer.spatial?track.spatial_samples.length:1;if(FRAME.size()+count>256)return;
        if(layer.spatial){
            if(s.mask(layer,count-1)==null)return;
            for(int index=0;index<count;index++){
                var values=track.spatial_samples[index];
                var texture=NativeMuzzleFlash.bakeWorld(layer,values,s.mask(layer,index));
                if(texture!=null)FRAME.add(new Billboard(s,layer,values,texture));
            }
            return;
        }
        var values=NativeMuzzleFlash.sample(track,age);
        if(layer.gain_channel!=null){
            var input=new com.atlanticpho.destiny2mod.api.event.client.SourceEffectChannelEvent(s.owner,s.gun,layer.gain_channel);
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(input);
            if(!input.isBound()||!layer.acceptsGain(input.getValue()))return;
            values[7]*=input.getValue();
        }
        // This family must retain derivatives in the final world footprint;
        // baking its three textures into a fixed-size intermediate loses LOD.
        ResourceLocation texture;
        if(layer.moving_mask)texture=NativeMuzzleFlash.residentSourceTexture(layer.texture,true);
        else{
            var mask=s.mask(layer,0);if(mask==null)return;
            texture=NativeMuzzleFlash.bakeWorld(layer,values,mask);
        }
        if(texture!=null)FRAME.add(new Billboard(s,layer,values,texture));
    }
    private static void moveCasing(Shot s,double age){
        if(s.casingPosition==null||s.landed)return;double dt=age-s.casingAge;s.casingAge=age;if(dt<=0)return;
        var end=s.casingPosition.add(s.casingVelocity.scale(dt)).add(0,-.5*s.profile.physics.gravity*dt*dt,0);
        var hit=s.owner.level().clip(new ClipContext(s.casingPosition,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,s.owner));
        if(hit.getType()!=HitResult.Type.MISS){s.casingPosition=hit.getLocation();s.landed=true;}else{s.casingPosition=end;s.casingVelocity=s.casingVelocity.add(0,-s.profile.physics.gravity*dt,0);}
    }
    static Matrix4f worldItemPose(PoseStack pose){
        if(!worldPass)return null;
        return CAMERA.inverseView()
                .map(inv->new Matrix4f(inv).mul(RenderSystem.getModelViewMatrix()).mul(pose.last().pose())).orElse(null);
    }
    static boolean inWorldPass(){return worldPass;}
    @SubscribeEvent public static void world(RenderLevelStageEvent event){
        if(event.getStage()==RenderLevelStageEvent.Stage.AFTER_LEVEL){NativeProjectileEffects.render(event);NativeBeamEffects.render(event);}
        if(event.getStage()==RenderLevelStageEvent.Stage.AFTER_SKY){CAMERA.capture(event.getProjectionMatrix(),event.getModelViewMatrix());worldPass=true;}
        if(event.getStage()==RenderLevelStageEvent.Stage.AFTER_LEVEL)worldPass=false;
        // Source smoke opacity is often < .01: vanilla entity/particle shaders'
        // .1 alpha discard deletes it. Draw the source threshold after Iris's
        // world resolve, using real scene depth, world projection and lightmap.
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_LEVEL||worldShader==null)return;
        var mc=Minecraft.getInstance();if(mc.level==null)return;var camera=event.getCamera();var cameraPosition=camera.getPosition();
        var buffers=mc.renderBuffers().bufferSource();
        var savedProjection=new Matrix4f(RenderSystem.getProjectionMatrix());var sorting=RenderSystem.getVertexSorting();
        var modelView=RenderSystem.getModelViewStack();modelView.pushMatrix();modelView.identity().mul(event.getModelViewMatrix());RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix(new Matrix4f(event.getProjectionMatrix()),com.mojang.blaze3d.vertex.VertexSorting.DISTANCE_TO_ORIGIN);
        var pose=new PoseStack();pose.translate(-cameraPosition.x,-cameraPosition.y,-cameraPosition.z);
        try{
            RenegadesEnergyRenderer.resolve();
            NativeTraitActors.render(event);
            NativePerkParticles.render(event,pose);
            // Sort translucent smoke back-to-front; muzzle layers remain depth tested.
            var sorted=new ArrayList<>(FRAME);sorted.sort(Comparator.comparingDouble((Billboard b)->b.shot.sockets.muzzle.point.distanceToSqr(cameraPosition)).reversed());
            var local=new PoseStack();var roll=new Quaternionf();
            for(var b:sorted){
                if(NativeMuzzleFlash.residentTexture(b.texture)==null)continue;
                boolean nativeExtras=b.layer.trace_flash_mode>=4||b.layer.moving_mask;
                var atlas=nativeExtras&&b.layer.atlas!=null?residentSource(b.layer.atlas):null;
                var noise=nativeExtras&&b.layer.distortion!=null?residentSource(b.layer.distortion):null;
                var palette=b.layer.trace_flash_mode>=4&&b.layer.palette!=null?residentSource(b.layer.palette):null;
                if(nativeExtras&&(b.layer.atlas!=null&&atlas==null||b.layer.distortion!=null&&noise==null)
                    ||b.layer.trace_flash_mode>=4&&b.layer.palette!=null&&palette==null)continue;
                var s=b.shot;var anchor=s.sockets.muzzle;
                if(!b.layer.smoke&&!b.layer.fixed_birth){var latest=SOCKETS.get(s.owner.getId());var current=latest!=null&&latest.first==s.first&&latest.gun.equals(s.gun)?latest:s.sockets;
                    anchor=b.layer.anchor==null?current.muzzle:current.named.get(b.layer.anchor);if(anchor==null)continue;}
                double traceSocketAge=0;
                if(b.layer.trace_flash_mode!=0){
                    var fresh=SOCKETS.get(s.owner.getId());if(fresh==null||!fresh.gun.equals(s.gun)||fresh.first!=s.first||clock-fresh.time>.15)continue;
                    traceSocketAge=clock-fresh.time;anchor=fresh.muzzle;
                    if(s.first){
                        var at=beamMuzzle(s.owner.getId(),s.gun,true);if(at==null)continue;
                        var gameCamera=mc.gameRenderer.getMainCamera();
                        anchor=new Anchor(at,remapViewBasis(anchor.x,fresh.pitch,fresh.yaw,gameCamera.getXRot(),gameCamera.getYRot()),remapViewBasis(anchor.y,fresh.pitch,fresh.yaw,gameCamera.getXRot(),gameCamera.getYRot()),remapViewBasis(anchor.z,fresh.pitch,fresh.yaw,gameCamera.getXRot(),gameCamera.getYRot()));
                    }
                }
                Vec3 position=anchor.point;float scale=(s.profile!=null?s.profile.units_per_metre:NativeMuzzleFlash.profile(s.gun).units_per_metre)/16f*(float)anchor.x.length();
                if(b.layer.source_world_metres)scale=1;
                // D2 local XYZ -> model (Y, -Z, -X), matching source mesh and
                // casing conversion. Apply source birth-frame translation
                // before view-angle/distance evaluation, once at model scale.
                if(b.layer.thermal&&b.sample.length>=18){
                    position=position.add(anchor.x.normalize().scale(b.sample[16]*scale))
                            .add(anchor.y.normalize().scale(-b.sample[17]*scale))
                            .add(anchor.z.normalize().scale(-b.sample[15]*scale));
                }
                if(b.layer.prism){
                    position=position.add(anchor.x.normalize().scale(b.sample[14]*scale))
                            .add(anchor.y.normalize().scale(-b.sample[15]*scale))
                            .add(anchor.z.normalize().scale(-b.sample[13]*scale));
                }
                if(b.layer.distorted_flare){
                    position=position.add(anchor.x.normalize().scale(b.sample[18]*scale))
                            .add(anchor.y.normalize().scale(-b.sample[19]*scale))
                            .add(anchor.z.normalize().scale(-b.sample[17]*scale));
                }
                if(b.layer.moving_mask){
                    position=position.add(anchor.x.normalize().scale(b.sample[20]*scale))
                            .add(anchor.y.normalize().scale(-b.sample[21]*scale))
                            .add(anchor.z.normalize().scale(-b.sample[19]*scale));
                }
                if(b.layer.trace_flash_mode!=0){position=position.add(anchor.x.normalize().scale(b.sample[18])).add(anchor.y.normalize().scale(-b.sample[19])).add(anchor.z.normalize().scale(-b.sample[17]));}
                if(b.layer.smoke){double age=clock-s.started;position=position.add(anchor.z.normalize().scale(-s.profile.physics.smoke_forward_speed*age)).add(0,s.profile.physics.smoke_up_speed*age,0);}
                float opacity=b.layer.thermal||b.layer.source_billboard?(b.layer.source_distance_fade?Math.clamp(Math.min((float)position.distanceTo(cameraPosition)/scale*4-2,10000-(float)position.distanceTo(cameraPosition)/scale),0,1):1):s.first?1:Math.clamp((float)position.distanceTo(cameraPosition)*4-2,0,1);
                if(b.layer.moving_mask){float distance=(float)position.distanceTo(cameraPosition)/scale;opacity=Math.clamp(Math.min(distance-1,10000-distance),0,1);}
                if(b.layer.source_billboard)position=position.add(cameraPosition.subtract(position).normalize().scale((b.layer.moving_mask?b.layer.camera_offset*b.sample[1]:b.layer.prism?b.sample[16]:b.layer.camera_offset)*scale));
                Vec3 axis=null,side=null;
                if(b.layer.axial){
                    axis=anchor.z.normalize().scale(-1);var view=cameraPosition.subtract(position);side=view.cross(axis);
                    if(side.lengthSqr()<1e-12||view.lengthSqr()<1e-12)continue;
                    side=side.normalize();double a=Math.cos(Math.toRadians(b.layer.angle_start)),z=Math.cos(Math.toRadians(b.layer.angle_start+b.layer.angle_span));
                    float angular=b.layer.view_stretched?1:Math.clamp((float)((Math.abs(view.normalize().dot(axis))-a)/(z-a)),0,1);
                    opacity*=angular;
                }
                if(b.layer.elliptic){
                    axis=anchor.z.normalize().scale(-1);var view=cameraPosition.subtract(position);
                    side=axis.cross(view);if(side.lengthSqr()<1e-12||view.lengthSqr()<1e-12)continue;side=side.normalize();
                }
                if(b.layer.trace_flash_mode==2||b.layer.trace_flash_mode>=7){
                    axis=anchor.z.normalize().scale(-1);var view=cameraPosition.subtract(position);
                    side=view.cross(axis);if(side.lengthSqr()<1e-12||view.lengthSqr()<1e-12)continue;side=side.normalize();
                    double firstAngle=Math.cos(Math.toRadians(b.layer.trace_angle_start)),lastAngle=Math.cos(Math.toRadians(b.layer.trace_angle_start+b.layer.trace_angle_span));
                    opacity*=Math.clamp((float)((Math.abs(view.normalize().dot(axis))-firstAngle)/(lastAngle-firstAngle)),0,1);
                    if(b.layer.trace_flash_mode==2||b.layer.trace_flash_mode==8)opacity*=Math.clamp((float)Math.min(view.length()*(b.layer.trace_flash_mode==2?20:4)-2,10000-view.length()),0,1);
                }
                local.setIdentity();local.last().pose().set(pose.last().pose());local.translate(position.x,position.y,position.z);local.mulPose(camera.rotation());local.mulPose(roll.rotationZ(b.sample[2]));
                float radius=b.sample[1]*scale;var type=type(b.texture,false,b.layer.additive,b.layer.moving_mask||b.layer.trace_flash_mode!=0,b.layer.trace_flash_mode!=0);var vertex=buffers.getBuffer(type);
                int light=b.layer.smoke?LevelRenderer.getLightColor(mc.level,BlockPos.containing(position)):0xf000f0;
                Vec3[] traceVertices=b.layer.trace_flash_mode==2||b.layer.trace_flash_mode>=7?NativeTraceMuzzleGeometry.vertices(b.layer.trace_flash_mode,b.sample,position,axis,cameraPosition):null;int traceVertex=0;
                for(var c:CORNERS){
                    if(traceVertices!=null){
                        var at=traceVertices[traceVertex++];
                        vertex.addVertex(pose.last().pose(),(float)at.x,(float)at.y,(float)at.z);
                    }else if(b.layer.axial){
                        // Source mode-5 VS widens the axis according to the
                        // current view at each spatial sample; this is not a
                        // lifetime curve or a camera-facing substitute axis.
                        double length=b.layer.view_stretched?.7+.75*Math.pow(Math.abs(cameraPosition.subtract(position).normalize().dot(axis)),2.5)*(b.sample[12]-.7):b.sample[11];
                        double u=c[1]*b.sample[12],v=(c[0]+b.layer.axial_offset)*length,cos=Math.cos(b.sample[2]),sin=Math.sin(b.sample[2]);
                        var at=position.add(side.scale(radius*(u*cos+v*sin))).add(axis.scale(radius*(v*cos-u*sin)));
                        vertex.addVertex(pose.last().pose(),(float)at.x,(float)at.y,(float)at.z);
                    }else if(b.layer.elliptic){
                        var view=cameraPosition.subtract(position).normalize();var up=view.cross(side);
                        double length=b.sample[14]+Math.pow(Math.abs(view.dot(axis)),2.5)*(b.sample[13]-b.sample[14]);
                        double u=c[1]*b.sample[13],v=c[0]*length,co=Math.cos(b.sample[2]),si=Math.sin(b.sample[2]);
                        var at=position.add(side.scale(radius*(u*co+v*si))).add(up.scale(radius*(v*co-u*si)));
                        vertex.addVertex(pose.last().pose(),(float)at.x,(float)at.y,(float)at.z);
                    }else vertex.addVertex(local.last().pose(),c[0]*radius*(b.layer.moving_mask?b.sample[22]:1),c[1]*radius*(b.layer.moving_mask?b.sample[23]:1),0);
                    vertex.setColor(b.layer.additive?opacity:1f,b.layer.additive?opacity:1f,b.layer.additive?opacity:1f,opacity).setUv(c[2],c[3]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(local.last(),0,0,1);
                }
                worldShader.safeGetUniform("DitherLowAlpha").set(b.layer.smoke?1f:0f);
                worldShader.safeGetUniform("SourceMovingMask").set(b.layer.moving_mask?1f:0f);
                worldShader.safeGetUniform("SourceTraceMode").set((float)b.layer.trace_flash_mode);
                if(b.layer.trace_flash_mode!=0){
                    worldShader.safeGetUniform("SourceTint").set(b.sample[3],b.sample[4],b.sample[5]);
                    worldShader.safeGetUniform("SourceControl").set(b.sample[6],b.sample[7],b.sample[8],b.sample[12]);
                    worldShader.safeGetUniform("SourceTraceFlips").set(b.sample[10],b.sample[11]);
                    if(b.layer.trace_flash_mode==3){var noiseUniforms=NativeParticleUniforms.evaluate(b.layer.trace_noise_uniforms[s.variant],(float)(clock%28800));worldShader.safeGetUniform("SourceTraceNoise").set(noiseUniforms[0],noiseUniforms[1],noiseUniforms[2],noiseUniforms[3]);}
                    if(b.layer.trace_flash_mode>=4){
                        worldShader.safeGetUniform("SourceTraceA").set(b.sample[20],b.sample[21],b.sample[22],b.sample[23]);
                        worldShader.safeGetUniform("SourceTraceB").set(b.sample[24],b.sample[25],b.sample[26],b.sample[27]);
                        worldShader.safeGetUniform("SourceTraceC").set(b.sample[28],b.sample[29],b.sample[30],b.sample[31]);
                        if(atlas!=null)worldShader.setSampler("SourceMaskAtlas",atlas.getId());
                        if(noise!=null)worldShader.setSampler("SourceMaskNoise",noise.getId());
                        if(palette!=null)worldShader.setSampler("SourceTracePalette",palette.getId());
                        if(b.layer.trace_flash_mode>=6){worldShader.safeGetUniform("SourceTraceAtlas").set(b.layer.tile_scale[0],b.layer.tile_scale[1],b.layer.tile_offset[0],b.layer.tile_offset[1]);worldShader.safeGetUniform("SourceTraceTileCount").set(b.layer.tile_count);}
                    }
                }
                if(b.layer.moving_mask){
                    worldShader.setSampler("SourceMaskAtlas",atlas.getId());
                    worldShader.setSampler("SourceMaskNoise",noise.getId());
                    worldShader.safeGetUniform("SourceTint").set(b.sample[3],b.sample[4],b.sample[5]);
                    worldShader.safeGetUniform("SourceControl").set(b.sample[6],b.sample[7],b.sample[8],b.sample[10]);
                    worldShader.safeGetUniform("SourceNoise").set(b.sample[9]);
                    worldShader.safeGetUniform("SourceColorUV").set(b.sample[11],b.sample[12],b.sample[13],b.sample[14]);
                    worldShader.safeGetUniform("SourceNoiseUV").set(b.sample[15],b.sample[16],b.sample[17],b.sample[18]);
                }
                buffers.endBatch(type);
            }
            var spin=new Quaternionf();var rotated=new Vector3f();var normal=new Vector3f();
            for(var s:SHOTS){if(s.started<0||s.profile==null||s.casingPosition==null)continue;
                worldShader.safeGetUniform("DitherLowAlpha").set(0f);
                worldShader.safeGetUniform("SourceMovingMask").set(0f);
                worldShader.safeGetUniform("SourceTraceMode").set(0f);
                for(var casing:s.profile.casings){if(s.first!="first".equals(casing.view))continue;
                    var id=NativeMuzzleFlash.directLocation(casing.texture);
                    if(NativeMuzzleFlash.residentTexture(id)==null)continue;
                    var type=type(id,true);
                    var vertices=buffers.getBuffer(type);float scale=s.profile.units_per_metre/16f;
                    spin.rotationXYZ((float)s.casingAge*7,s.variant,(float)s.casingAge*11);int light=LevelRenderer.getLightColor(mc.level,BlockPos.containing(s.casingPosition));
                    for(var part:casing.parts)for(var tri:part.triangles)for(int i:tri){
                        var p=part.positions[i];var n=part.normals[i];rotated.set(p[1],-p[2],-p[0]).rotate(spin).mul(scale);
                        var offset=s.sockets.ejection.direction(rotated.x,rotated.y,rotated.z);var at=s.casingPosition.add(offset);
                        normal.set(n[1],-n[2],-n[0]).rotate(spin);var wn=s.sockets.ejection.direction(normal.x,normal.y,normal.z).normalize();
                        vertices.addVertex(pose.last().pose(),(float)at.x,(float)at.y,(float)at.z).setColor(0xffffffff).setUv(part.uv[i][0],1-part.uv[i][1]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose.last(),(float)wn.x,(float)wn.y,(float)wn.z);
                    }buffers.endBatch(type);
                }
            }
        }finally{worldShader.safeGetUniform("SourceMovingMask").set(0f);modelView.popMatrix();RenderSystem.applyModelViewMatrix();RenderSystem.setProjectionMatrix(savedProjection,sorting);}
    }
    private static Vec3 remapViewBasis(Vec3 world,float oldPitch,float oldYaw,float pitch,float yaw){return com.atlanticpho.destiny2mod.combat.ProjectileMuzzle.worldOffset(com.atlanticpho.destiny2mod.combat.ProjectileMuzzle.viewOffset(world,oldPitch,oldYaw),pitch,yaw);}
}
