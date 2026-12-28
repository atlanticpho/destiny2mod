package com.atlanticpho.destiny2mod.client.mobility;

import com.atlanticpho.destiny2mod.armor.ArmorSlot;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.client.render.NativeGuardianHandGeometry;
import com.atlanticpho.destiny2mod.client.render.armor.ArmorPlayerLayer;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.mojang.blaze3d.vertex.*;
import java.util.*;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Owned AD86 elbow on the existing two-segment MC arm surface.
 * The lower segment includes the visible hand continuously; no separate
 * Hand block or Hand rotation is drawn. Source Hand semantics, actual MC
 * palm9 and the independently authored held locator remain unchanged.
 */
public final class NativeBladeBarrageThirdPersonHands {
    private static final String CLIP="native_245048_priority_action_f0640b4c_ad86";
    private record State(AbstractClientPlayer owner,Object level,long identity,long frame,GuardianMotionClips.Clip source,
                         GuardianMotionClips.Clip catalogSource,Quaternionf elbow,Vector3f palm) {}
    private static final Map<ModelPart,State> STATES=new WeakHashMap<>();
    static void endFrame(){STATES.clear();}

    /** Actual setupAnim partial, not the unrelated ground/null emote sample. */
    public static void track(HumanoidModel<?> model,LivingEntity entity,float partial){
        STATES.remove(model.leftArm);STATES.remove(model.rightArm);
        if(model instanceof PlayerModel<?> p){STATES.remove(p.leftSleeve);STATES.remove(p.rightSleeve);}
        if(!(entity instanceof AbstractClientPlayer player)||!(model instanceof PlayerModel<?> p)
            ||!player.isAlive()||player.isRemoved()||GuardianActionClient.actionKind(player)!=141
            ||ArmorPlayerLayer.art(player,ArmorPlayerLayer.visibleStack(player,ArmorSlot.GAUNTLET))!=null)return;
        long identity=GuardianActionClient.actionInstance(player);
        if(!GuardianActionIdentity.valid(identity)||!NativeSkillClientClock.bound(player.getId(),identity))return;
        var frame=GuardianActionClient.motionFrame(player,partial);
        var source=GuardianMotionClips.get(CLIP);
        boolean completed=frame!=null&&frame.clip().tracks().containsKey("weapon.blade_current_body_contract");
        if(frame==null||source==null||frame.definition().action()!=141||!frame.definition().clip().equals(CLIP)
            ||frame.clip()!=source&&!completed||!frame.sample().active()||frame.sample().weight()<=0)return;
        // The completed AD86 frame already includes source rig/auxiliary and
        // its lifetime weight. Skin and this surface must read that same clip.
        // Raw catalog frames retain their existing one-time lifetime blend.
        // Source Hand tracks remain semantic/locator inputs, not skin joints.
        // AD86 has no source wrist pair: no fit/anchor contract is invented here.
        var normalized=completed?new EmoteClient.Sample(frame.clip(),frame.sample().time(),frame.sample().weight())
            :new EmoteClient.Sample(EmotePose.sample(source,frame.sample().time(),frame.sample().weight()),0,1);
        for(boolean left:new boolean[]{true,false}){
            var elbow=EmoteClient.joint(normalized,left?"leftArm":"rightArm");
            var palm=NativeGuardianHandGeometry.palmPixels(player,left);
            var arm=left?p.leftArm:p.rightArm;var sleeve=left?p.leftSleeve:p.rightSleeve;
            if(elbow==null||palm==null||!NativeHunterGoldenThirdPersonHands.canonicalPalm(arm,palm)
                ||!NativeHunterGoldenThirdPersonHands.canonicalPalm(sleeve,palm))continue;
            var state=new State(player,player.level(),identity,GuardianPoseSockets.frame(),frame.clip(),source,elbow,new Vector3f(palm));
            STATES.put(arm,state);STATES.put(sleeve,state);
        }
    }
    /** Existing real ModelPart draw consumes only the same owner/cast/render frame. */
    public static boolean render(ModelPart part,PoseStack pose,VertexConsumer buffer,int light,int overlay,int color){
        var state=STATES.get(part);if(state==null)return false;
        var owner=state.owner();
        if(owner.level()!=state.level()||!owner.isAlive()||owner.isRemoved()||GuardianPoseSockets.frame()!=state.frame()
            ||GuardianActionClient.actionKind(owner)!=141||GuardianActionClient.actionInstance(owner)!=state.identity()
            ||GuardianMotionClips.get(CLIP)!=state.catalogSource()||!NativeSkillClientClock.bound(owner.getId(),state.identity())
            ||ArmorPlayerLayer.art(owner,ArmorPlayerLayer.visibleStack(owner,ArmorSlot.GAUNTLET))!=null){STATES.remove(part);return false;}
        return NativeHunterGoldenThirdPersonHands.drawContinuousSurface(part,pose,buffer,light,overlay,color,state.elbow());
    }
    private NativeBladeBarrageThirdPersonHands(){}
}
