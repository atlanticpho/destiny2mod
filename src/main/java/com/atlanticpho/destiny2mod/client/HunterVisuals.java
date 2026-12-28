package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.client.effects.SnowstormEffects;
import com.atlanticpho.destiny2mod.client.render.PulseGrenadeRenderer;
import com.atlanticpho.destiny2mod.network.ArcVisualPacket;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.*;
import org.joml.Vector3f;
import java.util.*;
import static com.atlanticpho.destiny2mod.network.GuardianActionPacket.*;

/** Frozen posed surfaces for Blink, and small bounded world-space skip-bolt trails. */
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod",value=net.neoforged.api.distmarker.Dist.CLIENT)
public final class HunterVisuals {
    private static final class Capture {
        final float time;final Vec3 anchor;final List<Vector3f> points=new ArrayList<>();
        Capture(float t,Vec3 anchor){time=t;this.anchor=anchor;}
    }
    private record Effect(int kind,Vec3 pos,long start,int duration,int seed,List<Vector3f> ghost){}
    private static final Map<Integer,Capture> CAPTURES=new HashMap<>();
    private static final List<Effect> EFFECTS=new ArrayList<>();
    private static net.minecraft.client.multiplayer.ClientLevel world;
    private static final MultiBufferSource.BufferSource BUFFERS=MultiBufferSource.immediate(new ByteBufferBuilder(262144));
    private static void level(){var current=Minecraft.getInstance().level;if(world!=current){CAPTURES.clear();EFFECTS.clear();world=current;}}
    public static boolean captureNeeded(AbstractClientPlayer p){return com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects.authoredSkillEffectsAllowed()&&GuardianActionClient.actionKind(p)==HUNTER_BLINK;}
    /** Called by existing body/armor layers after their final transforms; no second entity is rendered. */
    public static void capture(AbstractClientPlayer p,List<Vector3f> points){
        level();if(!captureNeeded(p)||points.isEmpty()||world==null)return;
        var mc=Minecraft.getInstance();float t=p.tickCount+mc.getTimer().getGameTimeDeltaPartialTick(false);
        var saved=CAPTURES.get(p.getId());
        if(saved==null||saved.time!=t){saved=new Capture(t,p.position());CAPTURES.put(p.getId(),saved);}
        var camera=mc.gameRenderer.getMainCamera().getPosition().subtract(saved.anchor);
        for(var point:points){if(saved.points.size()>=16384)break;saved.points.add(new Vector3f(point).add((float)camera.x,(float)camera.y,(float)camera.z));}
    }
    public static boolean receive(ArcVisualPacket p){
        if(!com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects.authoredSkillEffectsAllowed()){CAPTURES.clear();EFFECTS.clear();return p.kind()>=13&&p.kind()<=17;}
        if(p.kind()<13||p.kind()>17)return false;
        level();if(world==null||p.duration()<1||p.duration()>20||!Double.isFinite(p.x())||!Double.isFinite(p.y())||!Double.isFinite(p.z()))return true;
        Vec3 at=new Vec3(p.x(),p.y(),p.z());List<Vector3f> ghost=List.of();
        if(p.kind()==13||p.kind()==14){var cached=CAPTURES.get(p.seed());
            var actor=world.getEntity(p.seed());
            if(cached!=null&&actor!=null&&actor.tickCount-cached.time<14){
                ghost=List.copyOf(cached.points);
            }
        }
        if(EFFECTS.size()>=256)EFFECTS.removeFirst();
        EFFECTS.add(new Effect(p.kind(),at,world.getGameTime(),p.duration(),p.seed(),ghost));return true;
    }
    @SubscribeEvent public static void draw(RenderLevelStageEvent event){
        if(!com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects.authoredSkillEffectsAllowed()){CAPTURES.clear();EFFECTS.clear();return;}
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES)return;
        level();if(world==null)return;long now=world.getGameTime();float partial=event.getPartialTick().getGameTimeDeltaPartialTick(false);
        EFFECTS.removeIf(x->now-x.start>=x.duration||now<x.start);
        CAPTURES.entrySet().removeIf(x->world.getEntity(x.getKey())==null||world.getEntity(x.getKey()).tickCount-x.getValue().time>20);
        var camera=event.getCamera().getPosition();var pose=event.getPoseStack();
        for(var effect:EFFECTS){if(camera.distanceToSqr(effect.pos)>4096)continue;
            float t=now-effect.start+partial,fade=Math.clamp(1-t/effect.duration,0,1);
            pose.pushPose();pose.translate(effect.pos.x-camera.x,effect.pos.y-camera.y,effect.pos.z-camera.z);
            if(effect.kind==15){
                pose.scale(.26f,.26f,.26f);
                SnowstormEffects.draw("ball_lightning",t,false,effect.seed,pose,BUFFERS,camera.subtract(effect.pos).scale(1/.26));
                // A point-sized quad provides a visible core even if effect data is reloading.
                core(pose,BUFFERS.getBuffer(PulseGrenadeRenderer.ARC),.08f,fade,event.getCamera().rotation());
            }else if(effect.kind==16){
                pose.scale(.38f,.38f,.38f);SnowstormEffects.draw("arc_detonation",t,false,effect.seed,pose,BUFFERS,camera.subtract(effect.pos).scale(1/.38));
            }else{
                pose.translate(0,effect.kind==17?0:.8,0);SnowstormEffects.draw("glide_wisp",t,false,effect.seed,pose,BUFFERS,camera.subtract(effect.pos));
            }
            pose.popPose();
            if(!effect.ghost.isEmpty()){
                var offset=effect.pos.subtract(camera);
                var out=BUFFERS.getBuffer(PulseGrenadeRenderer.ARC);
                for(int i=0;i+3<effect.ghost.size();i+=4)for(int k=0;k<4;k++){
                    var v=effect.ghost.get(i+k);
                    out.addVertex((float)(v.x+offset.x),(float)(v.y+offset.y),(float)(v.z+offset.z))
                        .setColor(.32f,.72f,1f,fade*.22f).setUv(.5f,.5f).setLight(LightTexture.FULL_BRIGHT);
                }
            }
        }
        BUFFERS.endBatch();
    }
    private static void core(PoseStack pose,VertexConsumer out,float radius,float alpha,org.joml.Quaternionf rotation){
        pose.pushPose();pose.mulPose(rotation);
        for(int i=0;i<4;i++)out.addVertex(pose.last(),i==1||i==2?radius:-radius,i>=2?radius:-radius,0)
            .setColor(.65f,.9f,1f,alpha).setUv(.5f,.5f).setLight(LightTexture.FULL_BRIGHT);
        pose.popPose();
    }
    @SubscribeEvent public static void blinkLens(ComputeFovModifierEvent event){
        if(!com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects.authoredSkillEffectsAllowed())return;
        var mc=Minecraft.getInstance();if(mc.player==null||!mc.options.getCameraType().isFirstPerson())return;
        float t=GuardianActionClient.blinkTime(mc.player,mc.getTimer().getGameTimeDeltaPartialTick(false));
        event.setNewFovModifier(event.getNewFovModifier()*(1-.08f*com.atlanticpho.destiny2mod.ability.HunterActionRules.blinkLens(t)));
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){CAPTURES.clear();EFFECTS.clear();world=null;}
    private HunterVisuals(){}
}
