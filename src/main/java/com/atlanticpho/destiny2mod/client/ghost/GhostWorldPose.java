package com.atlanticpho.destiny2mod.client.ghost;

import com.atlanticpho.destiny2mod.ghost.GhostEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.*;

/** Shared evaluated core position for the shell, scan beam and transmission effects. */
public record GhostWorldPose(GhostPlayback playback,GhostNativeAssets.Pose pose,Quaternionf rotation,Vec3 center,Vec3 offset) {
    public boolean scanReady(){return playback.role().equals("scan_loop");}
    public static GhostWorldPose sample(GhostEntity ghost,GhostNativeAssets.Model model,float partial){
        var playback=GhostPlayback.sample(ghost,model,partial);
        var pose=model.clips().get(playback.role()).sample((float)playback.seconds(),playback.loop());
        var position=ghost.getPosition(partial);
        var target=ghost.phase()==GhostEntity.SCANNING?ghost.target().orElse(null):null;
        Vec3 facing;
        if(target!=null)facing=Vec3.atCenterOf(target).subtract(position);
        else{
            var owner=ghost.ownerId()==null?null:ghost.level().getPlayerByUUID(ghost.ownerId());
            facing=owner==null?new Vec3(0,0,1):owner.getEyePosition(partial).subtract(position);
        }
        var rotation=new Quaternionf();if(facing.lengthSqr()>1e-6)rotation.rotationTo(new Vector3f(0,0,1),facing.toVector3f().normalize());
        var core=pose.transforms()[4].getTranslation(new Vector3f());
        var relative=rotation.transform(new Vector3f(core.y,core.z,core.x).mul(model.scale()));
        var destination=position.add(new Vec3(relative));
        var center=GhostTravel.center(ghost,partial,destination);
        return new GhostWorldPose(playback,pose,rotation,center,center.subtract(destination));
    }
}
