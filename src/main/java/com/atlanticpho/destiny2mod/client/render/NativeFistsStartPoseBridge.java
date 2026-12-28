package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Actual MC entity frame for the original entity c0/d0 route readers.
 * This bridge creates no native148/278370 component. Its explicit MC vehicle
 * anchor is separate from named bones and from a recovered native creator. */
final class NativeFistsStartPoseBridge {
    private final AbstractClientPlayer owner;
    private final long parent;
    private final NativeSolarMcSpace space;
    private final com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath math;
    private NativeSolarWork33.Pose ownerPose;
    private float[] attachmentPosition;

    NativeFistsStartPoseBridge(AbstractClientPlayer owner,long paid,NativeSolarMcSpace space,
            com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath math){
        this.owner=owner;parent=GuardianActionIdentity.cast(paid);this.space=space;this.math=math;
        if(parent<=0)throw new IllegalArgumentException("Actual Fists paid identity required");
    }
    void refresh(float partial){
        ownerPose=null;attachmentPosition=null;var mc=Minecraft.getInstance();
        if(mc.level==null||owner.level()!=mc.level||mc.level.getEntity(owner.getId())!=owner
                ||!owner.isAlive()||owner.isRemoved()||!Float.isFinite(partial)
                ||!Set.of(10,11,12,13,16).contains(GuardianActionClient.actionKind(owner))
                ||GuardianActionIdentity.cast(GuardianActionClient.actionInstance(owner))!=parent){return;}
        var actual=NativeSolarMcActorGraphBridge.actualMcEntityPose().actualSourcePose(owner,partial,space);
        float yaw=owner.getViewYRot(partial)*Mth.DEG_TO_RAD;
        Vec3 left=space.directionFromMc(new Vec3(Mth.cos(yaw),0,Mth.sin(yaw))).normalize();
        Vec3 forward=actual.forward().normalize();
        float[] quaternion=NativeSolarSpawnTransform.fromOriginalFirstTwoAxes(vector(forward),vector(left),math);
        Vec3 p=actual.position();ownerPose=new NativeSolarWork33.Pose(quaternion,new float[]{(float)p.x,(float)p.y,(float)p.z,1});
        var vehicle=owner.getVehicle();
        if(vehicle!=null){
            if(vehicle.level()!=owner.level()||vehicle.isRemoved()||!vehicle.hasPassenger(owner))throw new IllegalStateException("Actual Fists vehicle attachment membership changed");
            var anchor=vehicle.getPassengerRidingPosition(owner);var a=space.positionFromMc(anchor);
            attachmentPosition=new float[]{(float)a.x,(float)a.y,(float)a.z,1};
        }
    }
    boolean available(){return ownerPose!=null;}
    NativeSolarWork33.Pose ownerPose(){if(ownerPose==null)throw new IllegalStateException("Actual Fists entity frame missing");return ownerPose;}
    float[] attachmentPosition(){ownerPose();return attachmentPosition==null?null:attachmentPosition.clone();}
    Map<String,Object> snapshot(){return ownerPose==null?Map.of():Map.of("owner",owner.getId(),"owner_uuid",owner.getUUID().toString(),
            "source_owner_rotation",ownerPose.rotation(),"source_owner_position_scale",ownerPose.positionScale(),
            "actual_MC_vehicle_present",attachmentPosition!=null,"MC_entity_frame_adapter",true);}
    /** EMPTY_NAME is a positive original entity query (F00DFEED), not a
     * failed named joint's zero-count fallback or an identity substitute. */
    NativeSolarRoutes.Socket emptyNameSocket(){return new NativeSolarRoutes.Socket(){
        public boolean componentPresent(){return available();}public boolean descriptorPresent(){return available();}
        public NativeSolarRoutes.SocketSample sample(int capacity,int mode){return new NativeSolarRoutes.SocketSample(capacity>0&&available()?java.util.List.of(ownerPose()):java.util.List.of(),null);}
    };}
    private static float[] vector(Vec3 p){return new float[]{(float)p.x,(float)p.y,(float)p.z,0};}
}
