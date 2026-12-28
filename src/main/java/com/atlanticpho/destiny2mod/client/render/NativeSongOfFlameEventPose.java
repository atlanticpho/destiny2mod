package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.util.Arrays;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** One Song MC event's actual owner publication and owned kind11 route.
 * No native allocation/Node/Work start or skeletal pose is manufactured. */
final class NativeSongOfFlameEventPose implements NativeSolarRoutes.Inputs {
    private final NativeSolarFloatMath math;
    private final NativeSolarRoutes routes;
    private Entity owner;
    private NativeSolarWork33.Pose pose;
    private int revision;

    private static final NativeSolarRoutes.Definition SOURCE=source();
    private static NativeSolarRoutes.Definition source(){
        var cache=new NativeSolarWork33.Pose(0,0,0,1, 0,0,0,1);
        return new NativeSolarRoutes.Definition(0x80C3473A,
                List.of(new NativeSolarRoutes.Group(28912,0,1,0,1,63)),
                List.of(new NativeSolarRoutes.Route(28976,11,0,1,63,0x811C9DC5,255)),
                List.of(cache),List.of(63),List.of());
        }
    NativeSongOfFlameEventPose(NativeSolarFloatMath math) {
        this.math=math;
        routes=new NativeSolarRoutes(SOURCE,this,math);
    }

    NativeSolarWork33.Pose sample(Entity actualOwner,float partialTick,NativeSolarMcSpace space) {
        if(actualOwner==null||!actualOwner.isAlive()||actualOwner.isRemoved())
            throw new IllegalArgumentException("Song actual owner is absent");
        if(owner!=null&&owner!=actualOwner)throw new IllegalArgumentException("Song event crossed its actual owner");
        owner=actualOwner;
        var actual=NativeSolarMcActorGraphBridge.actualMcEntityPose().actualSourcePose(actualOwner,partialTick,space);
        //MC policy: full entity look yaw/pitch and zero roll, scale1. Use the
        //actual yaw for the side axis, including vertical look; no fallback axis.
        float yaw=actualOwner.getViewYRot(partialTick)*Mth.DEG_TO_RAD;
        Vec3 left=space.directionFromMc(new Vec3(Mth.cos(yaw),0,Mth.sin(yaw))).normalize();
        Vec3 forward=actual.forward().normalize();
        float[] quaternion=NativeSolarSpawnTransform.fromOriginalFirstTwoAxes(vector(forward),vector(left),math);
        Vec3 p=actual.position();
        var next=new NativeSolarWork33.Pose(quaternion,new float[]{(float)p.x,(float)p.y,(float)p.z,1});
        if(pose==null||!Arrays.equals(pose.rotation(),next.rotation())||!Arrays.equals(pose.positionScale(),next.positionScale())) {
            pose=next;revision++;
        }
        var sampled=routes.refreshed(0,0,1);
        if(sampled.size()!=1||(sampled.getFirst().flags0()&1)==0)
            throw new IllegalStateException("Song owned kind11 did not publish its actual frame");
        return sampled.getFirst().pose();
    }

    @Override public NativeSolarWork33.Pose ownerPose() {
        if(pose==null)throw new IllegalStateException("Song full owner frame has not been sampled");
        return pose;
    }
    @Override public int entityPoseRevision48(){return revision;}
    @Override public NativeSolarRoutes.Socket bindSocket(int name,int selector) {
        throw new IllegalStateException("Song route0 has no socket input");
    }
    @Override public float[] actorAttachmentPosition() {
        throw new IllegalStateException("Song route0 has no attachment-position input");
    }
    private static float[] vector(Vec3 value){return new float[]{(float)value.x,(float)value.y,(float)value.z,0};}
}
