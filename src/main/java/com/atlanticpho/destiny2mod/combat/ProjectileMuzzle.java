package com.atlanticpho.destiny2mod.combat;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Server validation and view-to-world mapping; never accepts a client world position. */
public final class ProjectileMuzzle {
    private ProjectileMuzzle() {}
    public static boolean valid(Vec3 offset) {
        // Match the rendered hand projection, including wide world FOV and
        // off-axis rocket barrels. A separate axis cap rejected valid anchors
        // inside this sphere and silently fell back to a camera-based origin.
        return offset!=null && Double.isFinite(offset.lengthSqr()) && offset.lengthSqr()<=25
            && offset.z<=0 && offset.z>=-4.5;
    }
    public static Vec3 origin(LivingEntity shooter, Vec3 offset, boolean aiming) {
        // Unknown anchors must not borrow another weapon's geometry.
        if(!valid(offset))return shooter.getEyePosition();
        return world(shooter,offset);
    }
    public static boolean valid(Vec3 offset,boolean thirdPerson) {
        if(!thirdPerson)return valid(offset);
        // A lowered third-person arm may put the barrel below or just behind the eye.
        // MC38 long rifles extend beyond the former 2.8-block forward cap.
        // Retain the side/back limits and the same bounded 5-block sphere as FP.
        return offset!=null&&Double.isFinite(offset.lengthSqr())&&offset.lengthSqr()<=25
            &&Math.abs(offset.x)<=1.5&&Math.abs(offset.y)<=2&&offset.z>=-4.5&&offset.z<=1;
    }
    public static Vec3 origin(LivingEntity shooter,net.minecraft.world.item.ItemStack stack) {
        var operator=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(shooter);
        Vec3 offset=operator.getDataHolder().shotMuzzleViewOffset;
        if(valid(offset,operator.getDataHolder().shotMuzzleThirdPerson))return world(shooter,offset);
        boolean aiming=operator.getSynAimingProgress()>.5;
        if(!valid(offset)) {
            var data=com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(stack).orElse(null);
            if(data!=null&&data.getProjectileMuzzle()!=null)offset=data.getProjectileMuzzle().offset(aiming);
            if(!valid(offset)&&data!=null&&data.getGrenadeProfile()!=null)offset=data.getGrenadeProfile().fallback(aiming);
        }
        return origin(shooter,offset,aiming);
    }
    public static Vec3 origin(LivingEntity shooter, Vec3 offset, boolean aiming, GrenadeProfile profile) {
        if(profile==null)return origin(shooter,offset,aiming);
        return world(shooter,valid(offset)?offset:profile.fallback(aiming));
    }
    private static Vec3 world(LivingEntity shooter, Vec3 offset) {
        Vec3 eye=shooter.getEyePosition(),delta=worldOffset(offset,shooter.getXRot(),shooter.getYRot());
        Vec3 muzzle=eye.add(delta);
        // A rendered long barrel can extend into a wall. Keep the shot on the
        // shooter's side of that obstruction instead of spawning through it.
        var hit=shooter.level().clip(new net.minecraft.world.level.ClipContext(eye,muzzle,
            net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,shooter));
        return hit.getType()==net.minecraft.world.phys.HitResult.Type.MISS?muzzle:hit.getLocation().subtract(delta.normalize().scale(.001));
    }
    public static Vec3 worldOffset(Vec3 offset,float pitch,float yaw) {
        var forward=Vec3.directionFromRotation(pitch,yaw).normalize();
        var right=Vec3.directionFromRotation(0,yaw+90);
        var up=right.cross(forward).normalize();
        return right.scale(offset.x).add(up.scale(offset.y)).subtract(forward.scale(offset.z));
    }
    /** Inverse of the server's view basis, after undoing the renderer's actual view. */
    public static Vec3 viewOffset(Vec3 world,float pitch,float yaw) {
        var forward=Vec3.directionFromRotation(pitch,yaw).normalize();
        var right=Vec3.directionFromRotation(0,yaw+90);
        var up=right.cross(forward).normalize();
        return new Vec3(world.dot(right),world.dot(up),-world.dot(forward));
    }
    public static Vec3 direction(Vec3 muzzle, Vec3 target, Vec3 forward) {
        var difference=target.subtract(muzzle);
        // A very close camera hit may lie behind the barrel; never shoot backward.
        return difference.lengthSqr()>1e-8 && difference.dot(forward)>0 ? difference.normalize():forward.normalize();
    }
}
