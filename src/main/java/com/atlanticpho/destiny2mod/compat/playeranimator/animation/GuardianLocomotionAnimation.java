package com.atlanticpho.destiny2mod.compat.playeranimator.animation;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.SuperClient;
import com.atlanticpho.destiny2mod.client.animation.GuardianActionMotion;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.api.layered.*;
import dev.kosmx.playerAnim.core.util.Vec3f;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

/** High-priority transient locomotion layer, independent of the four gun layers. */
public final class GuardianLocomotionAnimation implements IAnimation {
    public static final ResourceLocation ID=ResourceLocation.parse("destiny2mod:guardian_locomotion");
    private final AbstractClientPlayer player;
    private final Level level;
    private final GuardianActionMotion motion;

    private GuardianLocomotionAnimation(AbstractClientPlayer player,GuardianActionMotion motion) {
        this.player=player;this.level=player.level();this.motion=motion;
    }
    @SuppressWarnings("unchecked") public static void play(AbstractClientPlayer player,String name,long start,int duration) {
        var layer=(ModifierLayer<IAnimation>)PlayerAnimationAccess.getPlayerAssociatedData(player).get(ID);
        if(layer==null)return;
        var motion=GuardianActionClient.motion(player);
        // Missing/invalid resources must release the previous action instead of leaving it visible.
        if(motion==null||(motion.clip()==null&&motion.definition().mode()!=com.atlanticpho.destiny2mod.client.animation.GuardianActionPlayback.Mode.CONTROLS)||!motion.definition().clip().equals(name)||motion.start()!=start||motion.duration()!=duration) {
            layer.setAnimation(null);return;
        }
        layer.setAnimation(new GuardianLocomotionAnimation(player,motion));
    }
    public static void stop(AbstractClientPlayer player){stop(player,false);}
    @SuppressWarnings("unchecked") public static void stop(AbstractClientPlayer player,boolean immediate) {
        var layer=(ModifierLayer<IAnimation>)PlayerAnimationAccess.getPlayerAssociatedData(player).get(ID);
        if(layer!=null&&!immediate&&layer.getAnimation() instanceof GuardianLocomotionAnimation action) {
            // The shared motion also fades the armor joints; adding a layer fade would fade skin twice.
            action.motion.stop(player.level().getGameTime(),false);
            return;
        }
        finishLayer(layer,immediate);
    }
    /** Also usable by offline lifecycle checks without constructing a player/world. */
    public static void finishLayer(ModifierLayer<IAnimation> layer,boolean immediate) {
        if(layer!=null&&immediate){layer.setAnimation(null);return;}
        if(layer!=null)layer.replaceAnimationWithFade(dev.kosmx.playerAnim.api.layered.modifier.AbstractFadeModifier.standardFadeIn(3,dev.kosmx.playerAnim.core.util.Ease.INOUTSINE),null);
    }
    @Override public boolean isActive(){return player.isAlive()&&!player.isRemoved()&&player.level()==level&&motion.sample(level.getGameTime(),0,SuperClient.active(player)).active();}
    private GuardianActionClient.MotionFrame frame;
    private com.atlanticpho.destiny2mod.client.mobility.EmoteClient.Sample composed;
    private boolean air,arms;
    private static final com.atlanticpho.destiny2mod.client.animation.GuardianActionPlayback.Sample FULL =
        new com.atlanticpho.destiny2mod.client.animation.GuardianActionPlayback.Sample(0,1,true);
    @Override public void setupAnim(float tickDelta) {
        frame=null;composed=null;air=false;
        if(player.level()!=level)return;
        frame=com.atlanticpho.destiny2mod.client.animation.NativeGuardianAirPose.actionFrame(player,tickDelta);
        if(frame!=null){air=true;return;}
        var definition=motion.definition();
        arms=GuardianActionClient.allowsArmMotion(player,definition);
        if(definition.upperBodyOnly()&&definition.clip().startsWith("native_")){
            composed=com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundPose.presentation(player,tickDelta);
            if(composed!=null)return;
        }
        var sample=motion.sample(level.getGameTime(),tickDelta,SuperClient.active(player));
        frame=com.atlanticpho.destiny2mod.client.animation.NativeGuardianSuperMotion.fullBody(player,
            new GuardianActionClient.MotionFrame(definition,motion.clip(),sample),tickDelta);
    }
    @Override public Vec3f get3DTransform(String bone,TransformType type,float tickDelta,Vec3f incoming) {
        if(player.level()!=level)return incoming;
        if(air)return type==TransformType.BEND?new Vec3f(0,0,0):GuardianClipTransform.sample(frame.clip(),bone,type,frame.sample(),incoming);
        var definition=motion.definition();
        if(bone.endsWith("Arm")&&type!=TransformType.POSITION&&!arms)return incoming;
        if(composed!=null){
            if(!definition.includesBone(bone))return incoming;
            return type==TransformType.BEND?new Vec3f(0,0,0):GuardianClipTransform.sample(composed.clip(),bone,type,FULL,incoming);
        }
        if(frame==null)return incoming;
        // The same exact joint now bends Maul skin and rigid armor. Do not
        // additionally deform the skin with PlayerAnimator's bend-only solver.
        if(frame.clip()!=motion.clip()){
            if(type==TransformType.BEND)return new Vec3f(0,0,0);
            return GuardianClipTransform.sample(frame.clip(),bone,type,frame.sample(),incoming);
        }
        return GuardianActionComposition.sample(definition,frame.clip(),bone,type,frame.sample(),incoming,player.isCrouching());
    }
}
