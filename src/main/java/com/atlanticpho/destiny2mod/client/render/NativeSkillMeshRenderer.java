package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.animation.NativeGuardianFPAssets;
import com.atlanticpho.destiny2mod.compat.playeranimator.ArmorAnimatorBridge;
import com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import com.atlanticpho.destiny2mod.armor.ArmorSlot;
import com.atlanticpho.destiny2mod.client.render.armor.ArmorPlayerLayer;
import com.atlanticpho.destiny2mod.client.render.armor.NativeGuardianFPGeometry;
import net.minecraft.client.resources.PlayerSkin;
import org.joml.Vector3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/** Props consume the same accepted action, clip and clock as the actor.
 * Rendering never schedules a cast/event, moves an entity or retains an old wrist. */
public final class NativeSkillMeshRenderer {
    /** Optional smoke witness, after actual vertex submission. Disabled by
     * default; counts are submission evidence, not screenshot/GPU visibility. */
    public record SustainedMeshDraw(int ownerId,long inventoryHash,String bodyClip,String texture,String hand,
        float sourceTime,boolean roaming,int submittedVertices) {}
    /** Optional read-only witness from the real TP prop consumer. poseClip is
     * the actual frozen blended body object, not a separately sampled pose.
     * Legacy casts without a completed wrist-pair contract leave those fields null.
     * Matrices are in the caller's actual model/render frame, not world proof. */
    public record SolarWristDraw(java.util.UUID player,int ownerId,long inventoryHash,long frame,boolean worldPass,
        String propBindingClip,com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips.Clip poseClip,
        float poseTime,boolean roaming,float[] positionSourcePixels,float[] leftWristSourcePixels,float[] contract,
        Vector3f locatorOffsetBlocks,Quaternionf locatorRotation,Matrix4f forearmMatrix,Matrix4f wristMatrix,Matrix4f propMatrix,
        float[] mcHandAnchorContract,float[] rightHandAnchorPixels,float[] leftHandAnchorPixels,Matrix4f handAnchorMatrix) {}
    private record Active(GuardianActionClient.MotionFrame frame,List<NativeSkillMeshAssets.Binding> bindings) {}
    private static boolean actorPresent(AbstractClientPlayer player) {
        var mc=Minecraft.getInstance();
        return player.isAlive()&&!player.isRemoved()&&(!player.isInvisible()||com.atlanticpho.destiny2mod.client.VoidCloakClient.visibleToViewer(player))&&!player.isSpectator()
            &&mc.level!=null&&player.level()==mc.level&&mc.level.getEntity(player.getId())==player;
    }
    private static Active active(AbstractClientPlayer player,float partial,NativeSkillMeshAssets.View view) {
        int action=GuardianActionClient.actionKind(player);
        if(action<=0||!actorPresent(player))return null;
        var frame=GuardianActionClient.motionFrame(player,partial);
        // STOP removes the active action immediately; fading skin never owns a prop.
        if(frame==null||frame.definition().action()!=action||!frame.sample().active()||frame.sample().weight()<=0||frame.definition().mirror())return null;
        if(view==NativeSkillMeshAssets.View.TP&&(!PlayerAnimatorCompat.isInstalled()||!frame.clip().localRig()
            ||(action==3||action==4)&&!com.atlanticpho.destiny2mod.config.client.RenderConfig.BARRICADE_CAST_ANIMATION.get()))return null;
        var rows=NativeSkillMeshAssets.bindings().stream().filter(b->b.view()==view
            &&(action!=179&&action!=180||com.atlanticpho.destiny2mod.ability.NativeMeleeAnimations.action(action)!=null
                &&b.inventoryHash()==com.atlanticpho.destiny2mod.ability.NativeMeleeAnimations.action(action).inventoryHash())
            &&(b.action()==com.atlanticpho.destiny2mod.ability.NativeTitanDashAnimations.SHIELD_BASH
                ||NativeTwilightHeldSource.held(player,b.inventoryHash()))
            &&drawable(b,view==NativeSkillMeshAssets.View.FP)
            &&(b.action()==0||b.action()==action)
            &&(view==NativeSkillMeshAssets.View.FP||b.bodyClip().equals(frame.definition().clip())
                &&frame.definition().includesBone(b.hand()==NativeSkillMeshAssets.Hand.LEFT?"leftArm":"rightArm")
                &&frame.sourceTime()>=b.start()&&frame.sourceTime()<b.end())).toList();
        return rows.isEmpty()?null:new Active(frame,rows);
    }
    private static boolean drawable(NativeSkillMeshAssets.Binding binding,boolean fp) {
        return drawable(binding.mesh(),fp);
    }
    private static boolean drawable(NativeSkillMeshAssets.Mesh mesh,boolean fp) {
        if(mesh.sourceModelTag()!=null)return mesh.sourceModelTag().equals("80C3342C")&&NativeHunterGoldenHeldSource.ready();
        return mesh.batches().stream().anyMatch(batch->batch.vertices().length>=24
            &&NativePartVisibility.visible(batch.sourcePartFlags(),fp,false));
    }
    private static List<NativeSkillMeshAssets.RestBinding> continuous(AbstractClientPlayer player) {
        if(!PlayerAnimatorCompat.isInstalled()||!actorPresent(player)||!com.atlanticpho.destiny2mod.client.SuperClient.active(player))return List.of();
        // Native roaming identity owns its own same-skill source. The legacy
        // numeric super selection must not also attach an unrelated Arc staff.
        if(com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(player)!=null)return List.of();
        int action=GuardianActionClient.actionKind(player),selection=com.atlanticpho.destiny2mod.client.SuperClient.selection(player);
        return NativeSkillMeshAssets.restBindings().stream().filter(b->b.superSelection()==selection
            &&b.actions().contains(action)&&drawable(b.mesh(),false)).toList();
    }
    /** Explicit MC sustained presentation: use the exact skill's already
     * admitted primary cast binding at its final socket sample. This is not a
     * recovered native idle/rest clip, nor evidence of a second weapon/hand. */
    private static List<NativeSkillMeshAssets.Binding> roamingContinuous(AbstractClientPlayer player) {
        if(!PlayerAnimatorCompat.isInstalled()||!actorPresent(player))return List.of();
        var state=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(player);
        if(state==null||!state.consumesWeapons())return List.of();
        String source=com.atlanticpho.destiny2mod.ability.NativeSequenceAnimations.primaryClip(state.inventoryHash(),"");
        if(source.isEmpty())return List.of();
        return NativeSkillMeshAssets.bindings().stream().filter(b->b.view()==NativeSkillMeshAssets.View.TP
            &&b.inventoryHash()==com.atlanticpho.destiny2mod.ability.NativeSuperAnimations.heldPropFamily(state.inventoryHash())&&b.bodyClip().equals(source)&&drawable(b,false)).toList();
    }
    static boolean markedDodge(AbstractClientPlayer player){
        if(!com.atlanticpho.destiny2mod.ability.HunterActionRules.nativeDodge(GuardianActionClient.actionKind(player)))return false;
        var motion=GuardianActionClient.motion(player);
        return motion!=null&&motion.clip()!=null&&motion.definition().clip().startsWith("solar_aspects/")
            &&NativeSkillMeshAssets.crackshot()!=null;
    }
    public static boolean hasThirdPersonMesh(AbstractClientPlayer player,float partial) {
        if(markedDodge(player))return true;
        return ArcAspectView.staff(player)!=0||active(player,partial,NativeSkillMeshAssets.View.TP)!=null||!continuous(player).isEmpty()||!roamingContinuous(player).isEmpty();
    }
    public static boolean hideHeld(LivingEntity actor,float partial) {
        if(actor instanceof AbstractClientPlayer holder&&(StasisLanceView.held(holder)||markedDodge(holder)||VoidAspectView.carrying(holder)||ArcAspectView.staff(holder)!=0))return true;
        if(!(actor instanceof AbstractClientPlayer player)||!PlayerAnimatorCompat.isInstalled())return false;
        var active=active(player,partial,NativeSkillMeshAssets.View.TP);
        return active!=null?active.bindings().stream().anyMatch(NativeSkillMeshAssets.Binding::hideHeld)
            :continuous(player).stream().anyMatch(NativeSkillMeshAssets.RestBinding::hideHeld)
                ||roamingContinuous(player).stream().anyMatch(NativeSkillMeshAssets.Binding::hideHeld);
    }
    public static void thirdPerson(PoseStack pose,MultiBufferSource buffers,int light,AbstractClientPlayer player,
        PlayerModel<AbstractClientPlayer> model,float partial) {
        var mc=Minecraft.getInstance();if(!PlayerAnimatorCompat.isInstalled()
            ||player==mc.getCameraEntity()&&mc.options.getCameraType().isFirstPerson())return;
        var active=active(player,partial,NativeSkillMeshAssets.View.TP);
        ArmorAnimatorBridge.prepare(player,partial);
        if(StasisLanceView.held(player)){StasisLanceView.third(pose,buffers,light,model);return;}
        if(com.atlanticpho.destiny2mod.client.animation.NativeStormsEdgeMotion.active(player)){
            NativeStormsEdgeHeldSource.captureThirdPerson(player,pose,model,partial);return;
        }
        if(markedDodge(player)){
            var frame=GuardianActionClient.motionFrame(player,partial);
            if(frame==null||frame.definition().action()!=GuardianActionClient.actionKind(player))return;
            float t=frame.sample().time();
            float[] offset=frame.clip().sample("weapon.position",t),rotation=frame.clip().sample("weapon.rotation",t);
            if(offset==null||rotation==null)return;
            pose.pushPose();
            try{
                if(!ArmorAnimatorBridge.localCast(player))ArmorAnimatorBridge.bend(pose,player,"body",.375f);
                model.rightArm.translateAndRotate(pose);
                ArmorAnimatorBridge.bend(pose,player,"right_arm",.25f);
                var palm=thirdPersonPalm(player,false);
                float scale=com.atlanticpho.destiny2mod.ability.NativeSkillMetric.blocks(1f/16),rad=(float)Math.PI/180;
                pose.translate(palm.x+offset[0]*scale,palm.y+offset[1]*scale,palm.z+offset[2]*scale);
                pose.mulPose(new Quaternionf().rotationZYX(rotation[2]*rad,rotation[1]*rad,rotation[0]*rad));
                pose.mulPose(NativeSkillMeshAssets.crackshot().meshToLocator());
                NativeSkillHeldSourceCapture.markedDodge(player,frame,pose);
            }finally{pose.popPose();}
            return;
        }
        if(ArcAspectView.staff(player)!=0){
            var body=ArcAspectView.sample(player,partial);
            if(body==null)return;
            for(var rest:NativeSkillMeshAssets.restBindings()){
                var binding=rest.sourceBinding();
                if(binding==null||!NativeArcStaffHeldSource.supports(binding.inventoryHash())||binding.hand()!=NativeSkillMeshAssets.Hand.RIGHT)continue;
                pose.pushPose();
                try{
                    if(!ArmorAnimatorBridge.localCast(player))ArmorAnimatorBridge.bend(pose,player,"body",.375f);
                    model.rightArm.translateAndRotate(pose);
                    ArmorAnimatorBridge.bend(pose,player,"right_arm",.25f);
                    var palm=thirdPersonPalm(player,false);
                    var offset=body.clip().sample("weapon.position",body.time());
                    var rotation=body.clip().sample("weapon.rotation",body.time());
                    float scale=com.atlanticpho.destiny2mod.ability.NativeSkillMetric.blocks(1f/16),rad=(float)Math.PI/180;
                    pose.translate(palm.x+offset[0]*scale,palm.y+offset[1]*scale,palm.z+offset[2]*scale);
                    pose.mulPose(new org.joml.Quaternionf().rotationZYX(rotation[2]*rad,rotation[1]*rad,rotation[0]*rad));
                    pose.mulPose(binding.meshToLocator());
                    NativeSkillHeldSourceCapture.capture(player,binding,pose,false,body.time());
                }finally{pose.popPose();}
                break;
            }
            return;
        }
        if(active==null){renderContinuous(pose,buffers,light,player,model,partial);return;}
        for(var binding:active.bindings()) {
            float time=active.frame().sourceTime();
            if(time<binding.start()||time>=binding.end())continue;
            pose.pushPose();
            try {
                boolean left=binding.hand()==NativeSkillMeshAssets.Hand.LEFT;String bone=left?"left_arm":"right_arm";
                if(!ArmorAnimatorBridge.localCast(player))ArmorAnimatorBridge.bend(pose,player,"body",.375f);
                (left?model.leftArm:model.rightArm).translateAndRotate(pose);
                ArmorAnimatorBridge.bend(pose,player,bone,.25f);
                if(binding.shieldMount()!=null){if(!mountShield(pose,binding,player,false,8))continue;}
                else if(!attachSolarThirdPerson(pose,binding,player,active.frame(),partial))attach(pose,binding,time,thirdPersonPalm(player,left));
                if(binding.shieldVertices()!=null)NativeVoidShieldMaterial.capture(player,pose,binding.shieldVertices());
                boolean nativeSource=NativeSkillHeldSourceCapture.ownsDraw(binding,false);
                if(nativeSource)NativeSkillHeldSourceCapture.capture(player,binding,pose,false,time);
                int submitted=nativeSource?0:draw(pose,buffers,light,binding,false);
                if((binding.inventoryHash()==3683904166L||binding.inventoryHash()==2543177538L)&&submitted>0)NativeSkillHeldSourceCapture.winter(player,binding,pose,false,time);

            }finally{pose.popPose();}
        }
    }
    private static void renderContinuous(PoseStack pose,MultiBufferSource buffers,int light,AbstractClientPlayer player,
        PlayerModel<AbstractClientPlayer> model,float partial) {
        for(var binding:continuous(player)) {
            pose.pushPose();
            try {
                boolean left=binding.hand()==NativeSkillMeshAssets.Hand.LEFT;
                if(!ArmorAnimatorBridge.localCast(player))ArmorAnimatorBridge.bend(pose,player,"body",.375f);
                (left?model.leftArm:model.rightArm).translateAndRotate(pose);
                ArmorAnimatorBridge.bend(pose,player,left?"left_arm":"right_arm",.25f);
                // Original grip closure is at the locator origin. The MC palm
                // occupies the same volume as the cast renderer's target palm.
                var palm=thirdPersonPalm(player,left);pose.translate(palm.x,palm.y,palm.z);
                var socket=binding.socket();
                pose.mulPose(socket.rotation());pose.mulPose(binding.meshToLocator());
                // No old hand-authored guard spin or cast animation clock enters
                // this static source-bind adaptation.
                boolean nativeSource=NativeSkillHeldSourceCapture.ownsDraw(binding);
                if(nativeSource)NativeSkillHeldSourceCapture.capture(player,binding,pose);
                int vertices=nativeSource?0:draw(pose,buffers,light,binding.mesh(),binding.texture(),binding.emission(),false);

            }finally{pose.popPose();}
        }
        for(var binding:roamingContinuous(player)) {
            pose.pushPose();
            try {
                boolean left=binding.hand()==NativeSkillMeshAssets.Hand.LEFT;
                if(!ArmorAnimatorBridge.localCast(player))ArmorAnimatorBridge.bend(pose,player,"body",.375f);
                (left?model.leftArm:model.rightArm).translateAndRotate(pose);
                ArmorAnimatorBridge.bend(pose,player,left?"left_arm":"right_arm",.25f);
                if(binding.shieldMount()!=null){if(!mountShield(pose,binding,player,false,8))continue;}
                else if(!attachRoamingMotion(pose,binding,player,partial,left))
                    attach(pose,binding,binding.curve().end(),thirdPersonPalm(player,left));
                // Source mesh/texture/emission and original grip are unchanged.
                // Solar movement owns the current wrist rotation. Other native
                // roaming skills retain their existing source-hold adapter.
                if(binding.shieldVertices()!=null)NativeVoidShieldMaterial.capture(player,pose,binding.shieldVertices());
                boolean nativeSource=NativeSkillHeldSourceCapture.ownsDraw(binding,false);
                if(nativeSource)NativeSkillHeldSourceCapture.capture(player,binding,pose,false,binding.curve().end());
                int vertices=nativeSource?0:draw(pose,buffers,light,binding,false);
                if(binding.inventoryHash()==3683904166L&&vertices>0)NativeSkillHeldSourceCapture.winter(player,binding,pose,false,binding.curve().end());

            }finally{pose.popPose();}
        }
    }
    /** The two Solar held actors use their current ground/air locator.
     * Maul's completed body tracks already place the model root: transforming
     * its authored grip/support through that root reproduces the source wrists.
     * Applying the legacy palm-slot grip inverse again displaces both contacts
     * by about .31 source units. Hammer of Sol has a different authored frame
     * and retains its admitted grip mapping; the Maul correction is not shared.
     *
     * weapon.position is the current source wrist-to-locator displacement,
     * expressed in this same articulated forearm frame. A successfully fitted
     * body explicitly maps the source hand to its actual MC palm. Raw v1 poses
     * retain the old8px wrist contract; they never impersonate a fitted palm. */
    private static boolean attachRoamingMotion(PoseStack pose,NativeSkillMeshAssets.Binding binding,
            AbstractClientPlayer player,float partial,boolean left){
        if(left||binding.inventoryHash()!=2747500761L&&binding.inventoryHash()!=2747500760L&&binding.inventoryHash()!=2274196886L
            &&binding.inventoryHash()!=375052468L&&binding.inventoryHash()!=375052469L)return false;
        var state=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(player);
        if(state==null||com.atlanticpho.destiny2mod.ability.NativeSuperAnimations.heldPropFamily(state.inventoryHash())!=binding.inventoryHash())return false;
        var body=com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundPose.presentation(player,partial);
        if(body==null)return false;
        return attachSolarPose(pose,binding,player,body.clip(),body.time(),true);
    }
    private static boolean attachSolarPose(PoseStack pose,NativeSkillMeshAssets.Binding binding,AbstractClientPlayer player,
            com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips.Clip body,float time,boolean roaming){
        var angles=body.sample("weapon.rotation",time);
        var offset=body.sample("weapon.position",time);
        if(angles==null||offset==null)return false;
        float rad=(float)Math.PI/180;
        var orientation=new org.joml.Quaternionf().rotationZYX(angles[2]*rad,angles[1]*rad,angles[0]*rad);
        var contract=body.sample("weapon.wrist_source_contract",time);
        if(contract==null||contract[0]!=1||contract[1]!=16||contract[2]!=8)return false;
        var palmContract=body.sample("weapon.mc_hand_anchor_contract",time);
        var rightPalm=body.sample("weapon.mc_right_hand_anchor_pixels",time);
        var leftPalm=body.sample("weapon.mc_left_hand_anchor_pixels",time);
        boolean fitted=palmContract!=null&&palmContract[0]==2&&palmContract[1]==16&&palmContract[2]==9
            &&rightPalm!=null&&leftPalm!=null;
        var sourceGrip=body.sample("weapon.mc_source_grip_in_locator_blocks",time);
        boolean goldenContinuous=(binding.inventoryHash()==375052468L||binding.inventoryHash()==375052469L)
            &&palmContract!=null&&palmContract[0]==4&&palmContract[1]==16&&palmContract[2]==9
            &&rightPalm!=null&&leftPalm!=null&&sourceGrip!=null;
        boolean targetAnchor=fitted||goldenContinuous;
        var anchor=targetAnchor?new Vector3f(rightPalm).div(16):new Vector3f(0,8f/16,0);
        var position=new Vector3f(com.atlanticpho.destiny2mod.ability.NativeSkillMetric.blocks(offset[0]/16),
            com.atlanticpho.destiny2mod.ability.NativeSkillMetric.blocks(offset[1]/16),
            com.atlanticpho.destiny2mod.ability.NativeSkillMetric.blocks(offset[2]/16));
        if(goldenContinuous){
            // P9 is the actual continuous lower-surface palm. The source R/T
            // and selected animated grip already drove its fitted target.
            // Keep that data and inverse the complete locator->grip offset;
            // no source curve or mesh-to-locator matrix is zeroed/replaced.
            var locatorReference=new Vector3f(anchor).sub(new Vector3f(position).add(orientation.transform(new Vector3f(sourceGrip))));
            pose.translate(locatorReference.x+position.x,locatorReference.y+position.y,locatorReference.z+position.z);
        }else pose.translate(anchor.x+position.x,anchor.y+position.y,anchor.z+position.z);
        pose.mulPose(orientation);
        if(binding.inventoryHash()!=2747500760L)pose.mulPose(binding.meshToLocator());

        return true;
    }
    /** Maul's completed full body and HOS's completed upper body share their
     * actual skin pose with the prop. A legacy cast without its own source hand
     * contract retains its curve; it cannot borrow a walking hand pair. */
    private static boolean attachSolarThirdPerson(PoseStack pose,NativeSkillMeshAssets.Binding binding,AbstractClientPlayer player,
            GuardianActionClient.MotionFrame frame,float partial){
        // A completed full-body pose already owns the weapon locator. Sampling
        // binding.curve here would combine its old/unmixed hand frame with the
        // new body's articulated arm. Use the same pose for both consumers.
        if(binding.hand()==NativeSkillMeshAssets.Hand.RIGHT&&!frame.definition().upperBodyOnly()
            &&frame.clip().tracks().containsKey("weapon.wrist_source_contract")
            &&attachSolarPose(pose,binding,player,frame.clip(),frame.sample().time(),false))return true;
        if(binding.hand()!=NativeSkillMeshAssets.Hand.RIGHT
            ||binding.inventoryHash()!=2747500760L&&binding.inventoryHash()!=2747500761L&&binding.inventoryHash()!=2274196886L&&binding.inventoryHash()!=375052468L)return false;
        float time=frame.sample().time();
        if(binding.inventoryHash()==375052468L&&frame.definition().upperBodyOnly()){
            var body=com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundPose.presentation(player,partial);
            if(body!=null&&attachSolarPose(pose,binding,player,body.clip(),body.time(),false))return true;
        }
        if((binding.inventoryHash()==2747500760L||binding.inventoryHash()==2274196886L||binding.inventoryHash()==375052468L)&&attachSolarPose(pose,binding,player,frame.clip(),time,false))return true;
        if(binding.inventoryHash()==2747500761L&&frame.clip().tracks().containsKey("weapon.wrist_source_contract")){
            var body=com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundPose.presentation(player,partial);
            if(body!=null&&attachSolarPose(pose,binding,player,body.clip(),body.time(),false))return true;
        }
        var socket=binding.curve().sample(time);
        pose.translate(socket.position().x,8f/16+socket.position().y,socket.position().z);
        pose.mulPose(socket.rotation());pose.mulPose(binding.meshToLocator());

        return true;
    }
    /** Called inside the independent native FP hand pass, before its buffers flush.
     * A TP-only binding cannot enter this path. */
    public static void firstPerson(PoseStack pose,MultiBufferSource buffers,int light,AbstractClientPlayer player,
        NativeGuardianFPAssets.Clip clip,float sourceTime,float partial) {
        if(NativeHunterGoldenHeldSource.firstPersonProp(pose,player,clip,sourceTime,partial))return;
        var active=active(player,partial,NativeSkillMeshAssets.View.FP);if(active==null)return;
        if(NativeGuardianFPAssets.get(active.frame().definition().action())!=clip)return;
        for(var binding:active.bindings()) {
            if(sourceTime<binding.start()||sourceTime>=binding.end()||Math.abs(binding.curve().end()-clip.end())>.001f)continue;
            pose.pushPose();
            try {
                var arm=clip.sample(binding.hand()==NativeSkillMeshAssets.Hand.LEFT,sourceTime);
                pose.translate(arm.shoulder().x/16,arm.shoulder().y/16,arm.shoulder().z/16);pose.mulPose(arm.upper());
                pose.translate(0,arm.upperLength()/16,0);pose.mulPose(arm.elbow());
                // The original socket already contains native contact/Hand R.
                // The display hand is continuous with the forearm. Anchor at
                // its palm without rotating that offset around the wrist;
                // lower * socket R still retains the source Hand-driven prop
                // rotation. Applying wrist R again would rotate it twice.
                var palm=NativeGuardianFPGeometry.forearmPalm(arm.lowerLength());
                if(binding.shieldMount()!=null){if(!mountShield(pose,binding,player,true,arm.lowerLength()))continue;}
                else attachFirstPerson(pose,binding,sourceTime,palm,arm.lowerLength()/16);
                if(NativeSkillHeldSourceCapture.ownsDraw(binding,true))NativeSkillHeldSourceCapture.capture(player,binding,pose,true,sourceTime);
                else if(draw(pose,buffers,light,binding,true)>0&&binding.inventoryHash()==3683904166L)
                    NativeSkillHeldSourceCapture.winter(player,binding,pose,true,sourceTime);
            }finally{pose.popPose();}
        }
    }
    private static Vector3f thirdPersonPalm(AbstractClientPlayer player,boolean left) {
        boolean armored=ArmorPlayerLayer.art(player,ArmorPlayerLayer.visibleStack(player,ArmorSlot.GAUNTLET))!=null;
        float side=armored||player.getSkin().model()!=PlayerSkin.Model.SLIM?1:.5f;
        return new Vector3f((left?side:-side)/16,9f/16,0);
    }
    private static void attach(PoseStack pose,NativeSkillMeshAssets.Binding binding,float time,Vector3f palm) {
        attachFirstPerson(pose,binding,time,palm,.75f);
    }
    private static void attachFirstPerson(PoseStack pose,NativeSkillMeshAssets.Binding binding,float time,Vector3f palm,float oldWrist) {
        var socket=binding.curve().sample(time);var grip=binding.gripInLocator();
        if(grip==null){pose.translate(socket.position().x,oldWrist+socket.position().y,socket.position().z);pose.mulPose(socket.rotation());}
        else {
            pose.translate(palm.x,palm.y,palm.z);pose.mulPose(socket.rotation());pose.translate(-grip.x,-grip.y,-grip.z);
        }
        pose.mulPose(binding.meshToLocator());
    }
    private static boolean mountShield(PoseStack pose,NativeSkillMeshAssets.Binding binding,AbstractClientPlayer player,boolean fp,float lowerLength){
        var mount=binding.shieldMount();var art=ArmorPlayerLayer.art(player,ArmorPlayerLayer.visibleStack(player,ArmorSlot.GAUNTLET));
        boolean slim=player.getSkin().model()==PlayerSkin.Model.SLIM;float outer=fp?(slim?1.5f:2f)/16:(slim?2f:3f)/16;
        if(fp&&art!=null){
            var geometry=NativeGuardianFPGeometry.armor(art,true);
            if(geometry==null)art=null;
            else {outer=geometry.forearm().maxX();if(!Float.isFinite(outer))return false;}
        }
        if(!fp&&art!=null){outer=art.bounds().leftForearmMaxX();if(!Float.isFinite(outer))return false;}
        float y=fp?NativeGuardianFPGeometry.shieldElbowCenterY(lowerLength):6f/16;
        pose.translate(outer+mount.clearance()-mount.minSupportX(),y,0);pose.mulPose(mount.rotation());
        var center=mount.center();pose.translate(-center.x,-center.y,-center.z);
        return true;
    }
    private static int draw(PoseStack pose,MultiBufferSource buffers,int light,NativeSkillMeshAssets.Binding binding,boolean fp) {
        return draw(pose,buffers,light,binding.mesh(),binding.texture(),binding.emission(),fp);
    }
    /** Original same-skill geometry in the entity's world model frame. The
     * caller owns the explicit MC flight orientation; no hand grip is applied. */
    public static void world(PoseStack pose,MultiBufferSource buffers,int light,NativeSkillMeshAssets.WorldMesh mesh) {
        draw(pose,buffers,light,mesh.mesh(),mesh.texture(),mesh.emission(),false);
    }
    // The direct particle pass needs the projectile's opaque depth first.
    // Flush only this surface, never the rest of the world's queued geometry.
    static void flightBody(PoseStack pose,MultiBufferSource buffers,int light,NativeSkillMeshAssets.WorldMesh mesh,boolean flush) {
        var type=NativeVoidGrenadeMaterial.select(mesh.texture());
        emit(pose,buffers.getBuffer(type),mesh.mesh(),false,light);
        if(flush&&buffers instanceof MultiBufferSource.BufferSource batch)batch.endBatch(type);
    }
    private static int emit(PoseStack pose,com.mojang.blaze3d.vertex.VertexConsumer buffer,NativeSkillMeshAssets.Mesh mesh,boolean fp,int light){
        int vertices=0;
        for(var batch:mesh.batches()) {
            if(!NativePartVisibility.visible(batch.sourcePartFlags(),fp,false))continue;
            try(var frame=batch.geometry().pose(pose.last())){
                frame.emit(buffer,null,0,-1,OverlayTexture.NO_OVERLAY,light,null,com.atlanticpho.destiny2mod.Destiny2Mod.INVERT_MESH_V);
                vertices+=batch.geometry().cornerCount();
            }
        }
        return vertices;
    }
    private static int draw(PoseStack pose,MultiBufferSource buffers,int light,NativeSkillMeshAssets.Mesh mesh,
        net.minecraft.resources.ResourceLocation texture,net.minecraft.resources.ResourceLocation emission,boolean fp) {
        if(mesh.sourceModelTag()!=null)return 0; // GPU-only source has no rigid texture/vertices.
        var actor=StasisWorldActors.binding(texture);
        if(actor!=null)return StasisWorldActors.boundMesh(actor,pose,buffers,light);
        if(StasisWorldActors.ownsHeld(texture))return StasisWorldActors.staff(pose,buffers,light);
        var type=NativeVoidShieldMaterial.select(texture);
        if(type==null)type=NativeGearRenderer.select(texture,MeshRenderTypes.entityCutoutTriangles(texture),ItemStack.EMPTY,fp,0);
        var buffer=buffers.getBuffer(type);
        boolean integrated=emission!=null&&NativeGearRenderer.integratesStaticEmission(type,texture);
        int vertices=emit(pose,buffer,mesh,fp,light);
        if(emission!=null&&!integrated) {
            var glow=buffers.getBuffer(MeshRenderTypes.emissive(emission));
            vertices+=emit(pose,glow,mesh,fp,LightTexture.FULL_BRIGHT);
        }
        return vertices;
    }
    private NativeSkillMeshRenderer(){}
}
