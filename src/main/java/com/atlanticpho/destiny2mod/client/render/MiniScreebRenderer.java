package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.network.ServerTraitEffect;
import com.atlanticpho.destiny2mod.perk.MiniScreeb;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import java.util.LinkedHashMap;
import java.util.Map;

/** Entity culling supplies the live sources. Resolve alongside other low-alpha
 * weapon effects after Iris, never inside an entity or shadow shader. */
public final class MiniScreebRenderer extends EntityRenderer<MiniScreeb> {
    private static final Map<Integer,MiniScreeb> visible=new LinkedHashMap<>();
    private static final Map<Long,ServerTraitEffect> blasts=new LinkedHashMap<>();
    private static PerkActor.Playback playback;
    private static long audioGeneration=-1;
    public static long trackingDraws, fuseDraws, burstDraws;
    public MiniScreebRenderer(EntityRendererProvider.Context context){super(context);}
    private static ResourceLocation source(){return ModRegistry.MINI_SCREEB.getId();}
    static void tracked(){WeaponResourcePreparation.requestEffects(source());}
    static void clear(){visible.clear();blasts.clear();playback=null;audioGeneration=-1;}
    static void beginFrame(){visible.clear();}
    private static long expires(ServerTraitEffect p,NativePerkParticles.Profile profile){
        double seconds=profile==null||profile.burstDurations==null?0:profile.burstDurations[(int)p.id()&7];
        if(profile!=null&&profile.actor!=null&&profile.actor.burst!=null)
            seconds=Math.max(seconds,profile.actor.burst.duration);
        return Math.max(p.end(),p.start()+(long)Math.ceil(20.0*seconds));
    }
    static void tick(long now){
        if(audioGeneration!=NativeWeaponEffectDefinitions.generation()){
            playback=null;
            audioGeneration=NativeWeaponEffectDefinitions.generation();
        }
        if(blasts.isEmpty())return;
        var profile=NativeWeaponEffectDefinitions.perk(source());
        blasts.values().removeIf(b->expires(b,profile)<=now);
    }
    static void burst(ServerTraitEffect p){
        NativePerkParticles.worldChanged();
        if(p.end()<=p.start()||!Double.isFinite(p.to().lengthSqr()))return;
        var level=Minecraft.getInstance().level;
        if(level==null)return;
        var profile=NativeWeaponEffectDefinitions.perk(source());
        long now=level.getGameTime();
        if(now>=expires(p,profile))return;
        var previous=blasts.get(p.id());
        if(previous!=null&&previous.start()>=p.start())return;
        tracked();
        blasts.put(p.id(),p);
        // Late packets may still have a visible tail. Never restart expired audio.
        if(now<p.end()&&profile!=null&&profile.actor!=null){
            if(playback==null||playback.actor!=profile.actor)
                playback=new PerkActor.Playback(profile.actor);
            audioGeneration=NativeWeaponEffectDefinitions.generation();
            playback.play(p.to());
        }
    }
    @Override public ResourceLocation getTextureLocation(MiniScreeb entity){
        var p=NativeWeaponEffectDefinitions.perk(source());
        var texture=p!=null&&p.actor!=null&&p.actor.crawl!=null?
            NativeMipTexture.resident(p.actor.crawl.parts[0].texture):null;
        return texture!=null?texture:net.minecraft.client.renderer.texture.MissingTextureAtlasSprite.getLocation();
    }
    @Override public void render(MiniScreeb e,float yaw,float partial,PoseStack pose,MultiBufferSource buffer,int light){
        if(e.isInvisible()||e.isRemoved()||blasts.containsKey((long)e.getId()))return;
        var p=NativeWeaponEffectDefinitions.perk(source());
        if(p==null||!p.summon)return;
        long now=e.level().getGameTime();
        if(e.detonationTick()>=0&&now>=e.detonationTick())return;
        visible.put(e.getId(),e);
        if(p.actor==null||p.actor.crawl==null||e.birthTick()<0)return;
        // Use the authoritative spawn epoch even for a late tracker. Hold
        // the last locomotion sample during the committed contact countdown.
        double clock=now+(double)partial;
        if(e.detonationTick()>=0)clock=Math.min(clock,e.detonationTick()-MiniScreeb.FUSE_UPDATES);
        pose.pushPose();
        try{
            // In the exported Y,Z,-X basis the head points down -Z on every
            // crawl frame. Minecraft's zero yaw travels towards +Z.
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180f-yaw));
            p.actor.crawl.draw((float)((clock-e.birthTick())*.05),pose,buffer,light);
        }finally{pose.popPose();}
    }
    static void finish(PoseStack pose,MultiBufferSource.BufferSource buffers,ShaderInstance shader,long tick,float partial){
        if(visible.isEmpty()&&blasts.isEmpty())return;
        var profile=NativeWeaponEffectDefinitions.perk(source());
        if(profile==null||!profile.summon)return;
        // Layered parts use the same entity clock outside Iris terrain/shadow passes.
        var clip=profile.actor==null?null:profile.actor.crawl;
        if(clip!=null&&clip.hasSurfaces)for(var e:visible.values()){
            if(e.birthTick()<0||e.isRemoved()||blasts.containsKey((long)e.getId()))continue;
            double clock=tick+(double)partial;
            if(e.detonationTick()>=0)clock=Math.min(clock,e.detonationTick()-MiniScreeb.FUSE_UPDATES);
            var pos=e.getPosition(partial);
            pose.pushPose();
            try{
                pose.translate(pos.x,pos.y,pos.z);
                pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180f-e.getViewYRot(partial)));
                int light=net.minecraft.client.renderer.LevelRenderer.getLightColor(e.level(),e.blockPosition());
                clip.draw((float)((clock-e.birthTick())*.05),pose,buffers,light,true);
            }finally{pose.popPose();}
        }
        drawDetonations(pose,buffers,shader,profile,tick,partial);
        // Work 2 is below group 2 (alive >= 0.9999). Its textures
        // cannot be reused as a post-discard explosion.
        if(profile.actor!=null&&profile.actor.burst!=null){
            for(var b:blasts.values()){
                float elapsed=(tick-b.start()+partial)*.05f;
                if(elapsed<0||elapsed>=profile.actor.burst.duration)continue;
                pose.pushPose();
                try{
                    pose.translate(b.to().x,b.to().y,b.to().z);
                    profile.actor.burst.draw(elapsed,pose,buffers,net.minecraft.client.renderer.LightTexture.FULL_BRIGHT);
                    burstDraws++;
                }finally{pose.popPose();}
            }
        }
        if(visible.isEmpty())return;
        var type=NativePerkParticles.bind(profile.layers[0],27);
        if(type==null)return;
        shader.safeGetUniform("FieldTime").set((tick%1200+partial)*.05f);
        var v=buffers.getBuffer(type);
        for(var e:visible.values()){
            if(e.isRemoved()||blasts.containsKey((long)e.getId()))continue;
            long end=e.detonationTick();
            float charge=end<0?0:Math.clamp(1-(end-tick-partial)/MiniScreeb.FUSE_UPDATES,0,1);
            emit(pose,v,e.getPosition(partial).add(0,e.getBbHeight()*.5,0),
                e.getBbWidth(),charge,0,(e.getId()&7)/8f);
            if(end<0)trackingDraws++;else fuseDraws++;
        }
        buffers.endBatch(type);
    }
    private static final float[] detonationFrame=new float[9];
    private static void drawDetonations(PoseStack pose,MultiBufferSource.BufferSource buffers,ShaderInstance shader,
                                       NativePerkParticles.Profile profile,long tick,float partial){
        if(profile.explosion==null||blasts.isEmpty())return;
        var camera=Minecraft.getInstance().gameRenderer.getMainCamera();
        boolean captured=false;
        for(var layer:profile.explosion){
            var motion=layer.motion;
            net.minecraft.client.renderer.RenderType type=null;
            for(var event:blasts.values()){
                float age=(tick-event.start()+partial)*.05f;
                if(age<0||age>=(motion!=null?motion.duration((int)event.id()):layer.shell==null?layer.flash.seconds:layer.shell.seconds))continue;
                if(type==null){
                    type=NativePerkParticles.bind(layer,motion!=null?motion.mode:layer.shell==null?31:32);
                    if(type==null)break;
                }
                if(motion==null||motion.mode==34||motion.mode==35){
                    if(!captured){
                        NativeLensDistortion.captureWorldDepth();
                        var projection=com.mojang.blaze3d.systems.RenderSystem.getProjectionMatrix();
                        double ratio=NativeSkillSceneDepth.depthRatio(projection);
                        shader.safeGetUniform("BurstProjection").set((float)ratio,
                            (float)(projection.m32()-ratio*projection.m33()));
                        captured=true;
                    }
                    // bind() changes SourceNoise for every material, even if
                    // all of them share one scene snapshot.
                    shader.setSampler("SourceNoise",NativeLensDistortion.worldDepthTexture());
                }
                if(motion!=null){
                    if(motion.draw(pose,buffers,type,shader,camera,event.to(),age,(int)event.id()))burstDraws++;
                    continue;
                }
                if(layer.shell!=null){
                    var at=event.to();
                    pose.pushPose();
                    try{
                        pose.translate(at.x,at.y,at.z);
                        if(layer.shell.draw(layer,pose,buffers,type,shader,age,(int)(event.id()&7),
                                camera.getPosition().distanceTo(at),detonationFrame))burstDraws++;
                    }finally{pose.popPose();}
                    continue;
                }
                var track=layer.flash;
                track.sample(age,detonationFrame);
                var f=detonationFrame;
                var toCamera=camera.getPosition().subtract(event.to());
                double distance=toCamera.length();
                float visible=(float)Math.clamp(Math.min(distance*999.999939,10000-distance),0,1);
                if(age/track.seconds>.999f||distance<1.e-8)continue;
                var center=event.to().add(toCamera.scale(.5*f[0]/distance));
                // Bias can be negative and gain exceeds one; keep float uniforms,
                // never quantize these native controls into byte vertex colors.
                shader.safeGetUniform("CageMask").set(f[2],f[3],f[4],f[0]);
                var vertices=buffers.getBuffer(type);
                pose.pushPose();
                try{
                    pose.translate(center.x,center.y,center.z);
                    pose.mulPose(camera.rotation());
                    for(int corner=0;corner<4;corner++){
                        int u=corner==1||corner==2?1:0,v=corner>1?1:0;
                        vertices.addVertex(pose.last().pose(),(2*u-1)*f[0],(1-2*v)*f[0],0)
                            .setUv(u,v).setColor(1f,1f,1f,visible);
                    }
                    burstDraws++;
                }finally{pose.popPose();}
                buffers.endBatch(type);
            }
        }
    }
    private static void emit(PoseStack pose,VertexConsumer out,Vec3 pos,float radius,float charge,float t,float seed){
        pose.pushPose();
        pose.translate(pos.x,pos.y,pos.z);
        pose.mulPose(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
        for(int k=0;k<4;k++){
            int u=k==1||k==2?1:0,v=k>1?1:0;
            out.addVertex(pose.last().pose(),(2*u-1)*radius,(2*v-1)*radius,0)
                .setUv(u,v).setColor(charge,t,seed,1f);
        }
        pose.popPose();
    }
}
