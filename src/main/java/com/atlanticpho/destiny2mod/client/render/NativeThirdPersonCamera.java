package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.NativeSuperCastContext;
import com.atlanticpho.destiny2mod.combat.NativeThirdPersonAim;
import com.atlanticpho.destiny2mod.combat.NativeThirdPersonCameraProfile;
import com.atlanticpho.destiny2mod.combat.NativeHunterGoldenCameraProfile;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** One local BACK camera. Original track/view orientation; shared MC eye and
 * collision adapter. Never changes a player's position or authoritative aim. */
public final class NativeThirdPersonCamera {
    public interface Access {
        void destiny2mod$thirdPersonPosition(Vec3 position);
        void destiny2mod$thirdPersonRotation(float yaw,float pitch,float roll);
    }
    public record Applied(long frame,int owner,String profile,String selection,long inventory,
                          int action,long identity,float inputPitch,float inputYaw,
                          NativeThirdPersonCameraProfile.Sample source,Vec3 eye,Vec3 desired,
                          Vec3 actual,Vec3 direction,boolean collision,float pitchFeedback,float yawFeedback,
                          float appliedPitch,float appliedYaw,float appliedRoll,
                          NativeThirdPersonCameraProfile.Sample presented,float transitionRemaining,float angularTransitionRemaining) {}
    private static Applied last;
    private static Object world,owner;
    private static final NativeThirdPersonCameraProfile.PositionTransition positionTransition=new NativeThirdPersonCameraProfile.PositionTransition();
    private static final NativeThirdPersonCameraProfile.RotationTransition rotationTransition=new NativeThirdPersonCameraProfile.RotationTransition();
    private static Object requestIdentity;
    private static double positionOrdinal;
    private static boolean returningFromRequest;

    public static boolean applies(Entity viewed,boolean detached,boolean mirrored){
        var mc=Minecraft.getInstance();
        return mc.player!=null&&mc.level!=null&&viewed==mc.player&&mc.getCameraEntity()==mc.player
            &&viewed.level()==mc.level&&detached&&!mirrored
            &&mc.options.getCameraType()==CameraType.THIRD_PERSON_BACK;
    }

    /** Read-only: no new source sample, ray, state advancement or render. */
    public static Applied lastApplied(){
        var mc=Minecraft.getInstance();
        return world==mc.level&&owner==mc.player&&mc.options.getCameraType()==CameraType.THIRD_PERSON_BACK
            &&mc.getCameraEntity()==mc.player?last:null;
    }
    /** Release per-view interpolation on camera ownership changes; prepared profiles remain shared. */
    public static void releaseView(){
        last=null;world=null;owner=null;requestIdentity=null;returningFromRequest=false;
        positionTransition.clear();rotationTransition.clear();
    }
    public static void apply(Camera camera,Entity viewed,boolean detached,boolean mirrored,float partial){
        var mc=Minecraft.getInstance();
        if(!applies(viewed,detached,mirrored)){
            releaseView();return;
        }
        var player=mc.player;
        float pitch=player.getViewXRot(partial),yaw=player.getViewYRot(partial);
        var paid=NativeRoamingSuperClient.state(player);
        boolean goldenAds=paid!=null&&paid.consumesWeapons()&&NativeHunterGoldenCameraProfile.active(paid.inventoryHash(),
            com.atlanticpho.destiny2mod.client.NativeHunterGoldenAim.aiming(player));
        var arc=NativeArcStartCameraWork.select(player,pitch);
        NativeFistsActionCamera.actualViewSelected(player,arc);
        var carry=arc==null?VoidAspectView.carriedInstance(player):null;
        var equipped=carry==null?null:VoidAspectView.equippedCamera(player);
        var sample=arc!=null?arc.sample():equipped!=null?
            com.atlanticpho.destiny2mod.combat.NativeArcStartCameraProfile.sample(equipped.samples(),pitch):NativeHunterGoldenCameraProfile.adapt(NativeThirdPersonCameraProfile.sample(pitch),
            paid==null?0:paid.inventoryHash(),goldenAds,player.getEyeHeight());
        double ordinal=com.atlanticpho.destiny2mod.client.NativeSkillClientClock.eventOrdinal(partial);
        if(world!=mc.level||owner!=player){
            positionTransition.clear();rotationTransition.clear();requestIdentity=null;returningFromRequest=false;positionOrdinal=ordinal;
        }
        float dt=(float)Math.max(0,(ordinal-positionOrdinal)/20.0);positionOrdinal=ordinal;
        Object incoming=arc!=null?arc.requestIdentity():equipped!=null?carry:null;
        boolean changed=incoming!=requestIdentity;
        if(incoming!=null)returningFromRequest=false;
        else if(requestIdentity!=null&&arc==null)returningFromRequest=true;
        boolean transitioning=incoming!=null||returningFromRequest;
        // Current 9BA755/9BA789 default is float[218F580] = 0.5s;
        // actual Work21 durations come from its 6077+28h, including zero.
        float seconds=arc!=null?arc.transitionSeconds():equipped!=null?equipped.transition():returningFromRequest?.5f:0;
        var presented=positionTransition.step(sample,dt,transitioning?changed:true,seconds);
        presented=rotationTransition.step(presented,dt,transitioning?changed:true,seconds);
        requestIdentity=incoming;
        if(!transitioning)presented=sample;
        if(returningFromRequest&&positionTransition.remainingSeconds()==0&&rotationTransition.remainingSeconds()==0)returningFromRequest=false;
        Vec3 eye=player.getEyePosition(partial);
        double radians=Math.toRadians(yaw),sin=Math.sin(radians),cos=Math.cos(radians);
        Vec3 desired=eye.add(-sin*presented.forward()+cos*presented.left(),presented.up(),cos*presented.forward()+sin*presented.left());
        Vec3 actual=NativeThirdPersonAim.cameraOrigin(player,eye,yaw,presented);
        // Arc's actual selected source quaternion must drive this same view;
        // the common helper would silently resample the unrelated old track.
        Vec3 direction=new Vec3(
            -sin*presented.directionForward()+cos*presented.directionLeft(),presented.directionUp(),
            cos*presented.directionForward()+sin*presented.directionLeft()).normalize();
        float sourcePitch=(float)Math.toDegrees(Math.asin(Math.clamp(-direction.y,-1,1)));
        float sourceYaw=(float)Math.toDegrees(Math.atan2(-direction.x,direction.z));
        // Preserve the already-consumed presentation shake/roll. The original
        // view quaternion supplies the baseline, not a mutation of mouse aim.
        float pitchFeedback=camera.getXRot()-pitch;
        float yawFeedback=net.minecraft.util.Mth.wrapDegrees(camera.getYRot()-yaw);
        var access=(Access)camera;
        access.destiny2mod$thirdPersonRotation(sourceYaw+yawFeedback,sourcePitch+pitchFeedback,camera.getRoll());
        access.destiny2mod$thirdPersonPosition(actual);
        int action=GuardianActionClient.actionKind(player);
        long identity=GuardianActionClient.actionInstance(player),inventory=0;
        var cast=NativeSuperCastContext.context(player);
        if(paid!=null){inventory=paid.inventoryHash();if(identity<=0)identity=paid.castId();}
        else if(cast!=null){inventory=cast.inventoryHash();identity=cast.identity();}
        else inventory=com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(player.getMainHandItem())
            .map(data->data.getSourceInventoryHash()).orElse(0L);
        if(arc!=null){identity=arc.cast();inventory=arc.inventory();}
        else if(equipped!=null){
            identity=VoidAspectView.get(player,com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.CARRY).id();
            inventory=NativeTwilightHeldSource.INVENTORY;
        }
        world=mc.level;owner=player;
        last=new Applied(GuardianPoseSockets.frame(),player.getId(),arc!=null?arc.track():equipped!=null?equipped.track():NativeThirdPersonCameraProfile.SOURCE_TAG,
            arc!=null?arc.selection():equipped!=null?"80C35B17/0":goldenAds?NativeHunterGoldenCameraProfile.SELECTION:NativeThirdPersonCameraProfile.SELECTION,inventory,action,identity,pitch,yaw,sample,eye,desired,actual,
            direction,actual.distanceToSqr(desired)>1.e-10,pitchFeedback,yawFeedback,camera.getXRot(),camera.getYRot(),camera.getRoll(),presented,positionTransition.remainingSeconds(),rotationTransition.remainingSeconds());
    }
    private NativeThirdPersonCamera(){}
    static void releaseWorld(Object world){if(NativeThirdPersonCamera.world==world)releaseView();}
}
