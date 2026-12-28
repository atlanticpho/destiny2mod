package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** Actual final prop transform, captured beside its accepted hand draw.
 * No cached wrist, synthetic pose, item texture or different cast is substituted. */
final class NativeSkillHeldSourceCapture {
    record Held(int ownerId,long inventoryHash,long cast,int actionKind,float sourceTime,String bodyClip,
            NativeSkillMeshAssets.View view,Matrix4f heldLocalBlocksToWorldRelative,
            Vec3 cameraOrigin,Matrix4f projection,Matrix4f worldView,long frame,Object level,Matrix4f locatorToMesh) {
        Held(int ownerId,long inventoryHash,long cast,int actionKind,float sourceTime,String bodyClip,
             NativeSkillMeshAssets.View view,Matrix4f matrix,Vec3 camera,Matrix4f projection,Matrix4f worldView,long frame,Object level){
            this(ownerId,inventoryHash,cast,actionKind,sourceTime,bodyClip,view,matrix,camera,projection,worldView,frame,level,null);
        }
        Held {
            heldLocalBlocksToWorldRelative=new Matrix4f(heldLocalBlocksToWorldRelative);
            projection=new Matrix4f(projection);
            worldView=new Matrix4f(worldView);
        }
        @Override public Matrix4f heldLocalBlocksToWorldRelative(){return new Matrix4f(heldLocalBlocksToWorldRelative);}
        @Override public Matrix4f projection(){return new Matrix4f(projection);}
        @Override public Matrix4f worldView(){return new Matrix4f(worldView);}
    }
    private record Key(int owner,long inventory,NativeSkillMeshAssets.View view){}
    private static final Map<Key,Held> CURRENT=new LinkedHashMap<>();
    private static long currentFrame;
    private static Object currentLevel;
    static void clear(){CURRENT.clear();currentLevel=null;}
    static boolean supports(long hash){
        return hash==NativeTwilightHeldSource.INVENTORY||NativeThrowingHammerHeldSource.supports(hash)||NativeHunterSolarKnifeHeldSource.supports(hash)||NativeHammerOfSolHeldSource.supports(hash)||NativeBurningMaulHeldSource.supports(hash)||NativeHunterGoldenHeldSource.supports(hash)||NativeBladeBarrageHeldSource.supports(hash)||NativeDaybreakHeldSource.supports(hash)||NativeArcStaffHeldSource.supports(hash);
    }
    /** Draw ownership is a rendering-route decision, not the outcome of this
     * frame's capture. A pending action publication must not switch to a
     * different mesh/material renderer. Shadow-only draws remain in that pass. */
    static boolean ownsDraw(NativeSkillMeshAssets.Binding binding,boolean firstPerson){
        return supports(binding.inventoryHash())
            &&(firstPerson||GuardianPoseSockets.worldPass());
    }
    static boolean ownsDraw(NativeSkillMeshAssets.RestBinding binding){
        return binding.sourceBinding()!=null&&ownsDraw(binding.sourceBinding(),false);
    }
    static boolean capture(AbstractClientPlayer owner,NativeSkillMeshAssets.Binding binding,
            PoseStack pose,boolean firstPerson,float sourceTime) {
        return capture(owner,binding,pose,firstPerson,sourceTime,false);
    }
    static boolean capture(AbstractClientPlayer owner,NativeSkillMeshAssets.RestBinding binding,PoseStack pose) {
        return binding.sourceBinding()!=null&&capture(owner,binding.sourceBinding(),pose,false,-1,true);
    }
    private static boolean capture(AbstractClientPlayer owner,NativeSkillMeshAssets.Binding binding,
            PoseStack pose,boolean firstPerson,float sourceTime,boolean rest) {
        if(!NativeSolarMcRenderer.hasSession()||!supports(binding.inventoryHash()))return false;
        var state=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(owner);
        boolean roaming=(NativeHammerOfSolHeldSource.supports(binding.inventoryHash())||NativeBurningMaulHeldSource.supports(binding.inventoryHash())||NativeDaybreakHeldSource.supports(binding.inventoryHash()))&&state!=null&&state.inventoryHash()==binding.inventoryHash();
        boolean isGolden=NativeHunterGoldenHeldSource.supports(binding.inventoryHash());
        var golden=isGolden
            ?NativeHunterGoldenHeldSource.captureFrame(owner,firstPerson,Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)):null;
        if(isGolden&&golden==null)return false;
        if(golden!=null){roaming=true;sourceTime=golden.sourceTime();}
        if(NativeBladeBarrageHeldSource.supports(binding.inventoryHash())
            &&(firstPerson||binding.view()!=NativeSkillMeshAssets.View.TP||binding.hand()!=NativeSkillMeshAssets.Hand.RIGHT
                ||binding.action()!=0&&binding.action()!=141))return false;
        boolean staff=NativeArcStaffHeldSource.supports(binding.inventoryHash());
        if(staff&&(firstPerson||binding.hand()!=NativeSkillMeshAssets.Hand.RIGHT))return false;
        long staffCast=staff?NativeArcStaffEnergySource.meshCast(owner):0;
        long cast=staff?staffCast:golden!=null?golden.castId():roaming?state.castId():GuardianActionClient.actionInstance(owner);int action=golden!=null?golden.action():GuardianActionClient.actionKind(owner);
        if(cast<=0||!roaming&&!staff&&(action<=0||binding.action()!=0&&action!=binding.action()))return false;
        if(NativeThrowingHammerHeldSource.supports(binding.inventoryHash())&&!NativeThrowingHammerHeldSource.ready(owner.getId(),cast)
            ||NativeHunterSolarKnifeHeldSource.supports(binding.inventoryHash())&&!NativeHunterSolarKnifeHeldSource.ready(owner.getId(),cast)
            ||NativeHammerOfSolHeldSource.supports(binding.inventoryHash())&&!NativeHammerOfSolHeldSource.ready(owner.getId(),cast)
            ||NativeBurningMaulHeldSource.supports(binding.inventoryHash())&&!NativeBurningMaulHeldSource.ready(owner.getId(),cast)
            ||NativeDaybreakHeldSource.supports(binding.inventoryHash())&&!NativeDaybreakHeldSource.ready(owner.getId(),cast)
            ||NativeBladeBarrageHeldSource.supports(binding.inventoryHash())&&!NativeBladeBarrageHeldSource.ready(owner.getId(),cast))return false;
        var view=firstPerson?NativeSkillMeshAssets.View.FP:NativeSkillMeshAssets.View.TP;
        if(binding.view()!=view||NativeHunterDefaultHeldFactory.supports(binding.inventoryHash())&&binding.locatorToMesh()==null)return false;
        boolean captured=save(owner,binding.inventoryHash(),cast,action,sourceTime,
            staff&&ArcAspectView.staff(owner)!=0?ArcAspectView.motionName(owner):rest?"MC_static_source_rig_rest":binding.bodyClip(),view,pose,binding.locatorToMesh());
        if(!captured)return false;
        if(staff&&ArcAspectView.staff(owner)!=0)NativeArcGrenadeParticles.modelPosePublished(owner);
        if(golden!=null)NativeHunterGoldenHeldSource.captured(owner.getId(),view,golden);
        return true;
    }
    static void markedDodge(AbstractClientPlayer owner,GuardianActionClient.MotionFrame frame,PoseStack pose){
        long cast=GuardianActionClient.actionInstance(owner);
        if(cast>0&&NativeSolarMcRenderer.hasSession()&&GuardianPoseSockets.worldPass())
            save(owner,com.atlanticpho.destiny2mod.ability.SolarPassives.CRACK,cast,frame.definition().action(),
                frame.sample().time(),frame.definition().clip(),NativeSkillMeshAssets.View.TP,pose,null);
    }
    // Winter retains its normal prop draw. Only publish the matrix actually
    // used by that draw, in the current roaming cast and world pass.
    static void winter(AbstractClientPlayer owner,NativeSkillMeshAssets.Binding binding,PoseStack pose,boolean fp,float time){
        if(!fp&&!GuardianPoseSockets.worldPass())return;
        if(binding.inventoryHash()==2543177538L){
            long instance=GuardianActionClient.actionInstance(owner);
            int action=GuardianActionClient.actionKind(owner);
            if(!fp&&instance>0&&action==com.atlanticpho.destiny2mod.network.GuardianActionPacket.NATIVE_PENUMBRAL_BLAST
                    &&save(owner,binding.inventoryHash(),instance,action,time,binding.bodyClip(),NativeSkillMeshAssets.View.TP,pose,null))
                NativeArcGrenadeParticles.modelPosePublished(owner);
            return;
        }
        var state=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(owner);
        if(state==null||state.inventoryHash()!=binding.inventoryHash())return;
        if(save(owner,binding.inventoryHash(),state.castId(),GuardianActionClient.actionKind(owner),time,
                binding.bodyClip(),fp?NativeSkillMeshAssets.View.FP:NativeSkillMeshAssets.View.TP,pose,null))
            NativeArcGrenadeParticles.modelPosePublished(owner);
    }
    private static boolean save(AbstractClientPlayer owner,long inventory,long cast,int action,float time,String clip,
            NativeSkillMeshAssets.View view,PoseStack pose,Matrix4f locatorToMesh){
        var transform=GuardianPoseSockets.modelCaptureTransform(owner,view==NativeSkillMeshAssets.View.FP?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON);
        if(transform.isEmpty())return false;
        var actual=transform.get();var matrix=actual.posedToWorldRelative().mul(pose.last().pose());
        var worldView=GuardianPoseSockets.currentWorldView();
        var projection=new Matrix4f(RenderSystem.getProjectionMatrix());
        if(actual.frame()!=GuardianPoseSockets.frame()||!matrix.isFinite()
            ||worldView.isEmpty()||!worldView.get().isFinite()||!projection.isFinite())return false;
        if(currentFrame!=actual.frame()||currentLevel!=actual.level()){CURRENT.clear();currentFrame=actual.frame();currentLevel=actual.level();}
        CURRENT.put(new Key(owner.getId(),inventory,view),new Held(owner.getId(),inventory,cast,
            action,time,clip,view,matrix,actual.cameraOrigin(),projection,worldView.get(),actual.frame(),actual.level(),locatorToMesh));
        return true;
    }
    static List<Held> current(NativeSkillMeshAssets.View view){
        if(CURRENT.isEmpty())return List.of();
        var mc=Minecraft.getInstance();if(mc.level==null)return List.of();
        return CURRENT.values().stream().filter(h->h.view()==view&&h.frame()==GuardianPoseSockets.frame()&&h.level()==mc.level)
            .filter(h->mc.level.getEntity(h.ownerId()) instanceof AbstractClientPlayer p&&p.isAlive()&&!p.isRemoved()
                &&!p.isInvisible()&&!p.isSpectator()&&belongs(p,h))
            .toList();
    }
    static Held current(AbstractClientPlayer owner,long inventory,NativeSkillMeshAssets.View view){
        var held=CURRENT.get(new Key(owner.getId(),inventory,view));
        return held!=null&&held.frame()==GuardianPoseSockets.frame()&&held.level()==owner.level()
            &&owner.isAlive()&&!owner.isRemoved()&&!owner.isInvisible()&&!owner.isSpectator()&&belongs(owner,held)?held:null;
    }
    private static boolean belongs(AbstractClientPlayer player,Held held){
        if(held.inventoryHash()==2543177538L)
            return held.cast()==GuardianActionClient.actionInstance(player)&&held.actionKind()==GuardianActionClient.actionKind(player);
        if(held.inventoryHash()==3683904166L){
            var state=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(player);
            return state!=null&&state.inventoryHash()==held.inventoryHash()&&state.castId()==held.cast();
        }
        if(held.inventoryHash()==com.atlanticpho.destiny2mod.ability.SolarPassives.CRACK)
            return held.cast()==GuardianActionClient.actionInstance(player)&&held.actionKind()==GuardianActionClient.actionKind(player)
                &&NativeSkillMeshRenderer.markedDodge(player);
        if(NativeArcStaffHeldSource.supports(held.inventoryHash()))return held.view()==NativeSkillMeshAssets.View.TP
            &&NativeArcStaffEnergySource.meshCast(player)==held.cast();
        if(NativeHunterGoldenHeldSource.supports(held.inventoryHash()))return NativeHunterGoldenHeldSource.belongs(player,held);
        if(NativeBladeBarrageHeldSource.supports(held.inventoryHash()))return held.view()==NativeSkillMeshAssets.View.TP
            &&held.actionKind()==141&&NativeBladeBarrageHeldSource.ready(player.getId(),held.cast());
        if(NativeHammerOfSolHeldSource.supports(held.inventoryHash())||NativeBurningMaulHeldSource.supports(held.inventoryHash())||NativeDaybreakHeldSource.supports(held.inventoryHash())){
            var state=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(player);
            if(state!=null)return state.inventoryHash()==held.inventoryHash()&&state.castId()==held.cast()
                &&GuardianActionClient.actionKind(player)==held.actionKind();
        }
        return GuardianActionClient.actionInstance(player)==held.cast()&&GuardianActionClient.actionKind(player)==held.actionKind()
            &&NativeTwilightHeldSource.held(player,held.inventoryHash());
    }
    private NativeSkillHeldSourceCapture(){}
}
