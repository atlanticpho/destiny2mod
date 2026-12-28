package com.atlanticpho.destiny2mod.compat.playeranimator;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;

/** Keep optional KosmX class references in the lazily entered implementation. */
public final class ArmorAnimatorBridge {
    private static float renderPartial;
    public static void prepare(LivingEntity entity,float partial) {
        renderPartial=partial;
        if(PlayerAnimatorCompat.isInstalled())Loaded.prepare(entity,partial);
    }
    public static void disableAutomaticBodyBend(Object layer) {
        if(PlayerAnimatorCompat.isInstalled())Loaded.disable(layer);
    }
    public static void bend(PoseStack pose,LivingEntity player,String bone,float pivot) {
        if(player instanceof net.minecraft.world.entity.player.Player p){
            var sample=com.atlanticpho.destiny2mod.client.mobility.EmoteClient.presentation(p,renderPartial);
            if(sample==null&&!PlayerAnimatorCompat.isInstalled())sample=com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundPose.presentation(p,renderPartial);
            if(sample!=null){String name=switch(bone){case "right_arm"->"rightArm";case "left_arm"->"leftArm";case "right_leg"->"rightLeg";case "left_leg"->"leftLeg";default->bone;};
                var rotation=com.atlanticpho.destiny2mod.client.mobility.EmoteClient.joint(sample,name.equals("body")&&sample.clip().localRig()?"torso":name);
                if(rotation!=null){pose.translate(0,pivot,0);pose.mulPose(rotation);pose.translate(0,-pivot,0);}
                return;
            }
        }
        if(PlayerAnimatorCompat.isInstalled())Loaded.bend(pose,player,bone,pivot);
    }
    public static boolean localCast(LivingEntity player) {
        if(player instanceof net.minecraft.world.entity.player.Player p){
            var sample=com.atlanticpho.destiny2mod.client.mobility.EmoteClient.presentation(p,renderPartial);
            // Imported head/arm transforms already include the waist hierarchy.
            if(sample!=null&&sample.clip().localRig())return true;
        }
        return com.atlanticpho.destiny2mod.client.GuardianActionClient.castJoint(player,"torso",renderPartial)!=null
            ||com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundPose.joint(player,"torso",renderPartial)!=null;
    }
    public static void correctHeldJoint(PoseStack pose,LivingEntity player,net.minecraft.world.entity.HumanoidArm arm) {
        if(player instanceof net.minecraft.world.entity.player.Player p&&!PlayerAnimatorCompat.isInstalled()) {
            var sample=com.atlanticpho.destiny2mod.client.mobility.EmoteClient.presentation(p,renderPartial);
            if(sample==null)sample=com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundPose.presentation(p,renderPartial);
            var exact=com.atlanticpho.destiny2mod.client.mobility.EmoteClient.joint(sample,
                arm==net.minecraft.world.entity.HumanoidArm.LEFT?"leftArm":"rightArm");
            if(exact!=null){pose.translate(0,.25,0);pose.mulPose(exact);pose.translate(0,-.25,0);}
            return;
        }
        if(PlayerAnimatorCompat.isInstalled())Loaded.correctHeldJoint(pose,player,arm);
    }
    private static final class Loaded {
        static void correctHeldJoint(PoseStack pose,LivingEntity entity,net.minecraft.world.entity.HumanoidArm arm) {
            if(!(entity instanceof dev.kosmx.playerAnim.impl.IAnimatedPlayer player))return;
            String name=arm==net.minecraft.world.entity.HumanoidArm.LEFT?"leftArm":"rightArm";
            var sample=entity instanceof net.minecraft.world.entity.player.Player p
                ? com.atlanticpho.destiny2mod.client.mobility.EmoteClient.presentation(p,renderPartial) : null;
            var exact=sample!=null ? com.atlanticpho.destiny2mod.client.mobility.EmoteClient.joint(sample,name)
                : com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundPose.joint(entity,name,renderPartial);
            if(sample==null&&exact==null)exact=com.atlanticpho.destiny2mod.client.GuardianActionClient.castJoint(entity,name,renderPartial);
            if(exact==null)return;
            var bend=player.playerAnimator_getAnimation().getBend(name);if(bend==null)return;
            float axis=-bend.getLeft();
            if(!Float.isFinite(axis)||!Float.isFinite(bend.getRight()))return;
            var correction=new Quaternionf().rotationAxis(bend.getRight(),(float)Math.cos(axis),0,(float)Math.sin(axis)).invert().mul(exact);
            // PlayerAnimator already applied its arm swing at the four-pixel elbow.
            pose.translate(0,.25,0);pose.mulPose(correction);pose.translate(0,-.25,0);
        }
        static void prepare(LivingEntity entity,float partial) {
            if(entity instanceof dev.kosmx.playerAnim.impl.IAnimatedPlayer player)
                player.playerAnimator_getAnimation().setTickDelta(partial);
        }
        static void disable(Object layer) {
            if(layer instanceof dev.kosmx.playerAnim.impl.IUpperPartHelper helper)helper.setUpperPart(false);
        }
        static void bend(PoseStack pose,LivingEntity entity,String bone,float pivot) {
            // Rigid armor hinges use the animation data directly, not BendyLib's skin deformation.
            if(!(entity instanceof dev.kosmx.playerAnim.impl.IAnimatedPlayer player))return;
            var animation=player.playerAnimator_getAnimation();if(!animation.isActive())return;
            String name=switch(bone){case "right_arm"->"rightArm";case "left_arm"->"leftArm";case "right_leg"->"rightLeg";case "left_leg"->"leftLeg";default->bone;};
            var exact=com.atlanticpho.destiny2mod.client.GuardianActionClient.castJoint(entity,name.equals("body")?"torso":name,renderPartial);
            var ground=com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundPose.joint(entity,name.equals("body")?"torso":name,renderPartial);
            if(ground!=null)exact=ground;
            if(exact!=null) {
                pose.translate(0,pivot,0);pose.mulPose(exact);pose.translate(0,-pivot,0);return;
            }
            var bend=animation.getBend(name);if(bend==null)return;
            float axis=-bend.getLeft(),angle=bend.getRight();
            if(!Float.isFinite(axis)||!Float.isFinite(angle)||Math.abs(angle)<0.0001f)return;
            pose.translate(0,pivot,0);
            pose.mulPose(new Quaternionf().rotationAxis(angle,(float)Math.cos(axis),0,(float)Math.sin(axis)));
            pose.translate(0,-pivot,0);
        }
    }
}
