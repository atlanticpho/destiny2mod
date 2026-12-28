package com.atlanticpho.destiny2mod.combat;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.perk.*;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.SourceAccuracy;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Prepared barrel expressions are shared with the sight. The shooter owns
 * recovery. Each accepted discharge owns just one angular offset for all bolts. */
public final class WeaponAccuracy {
    private WeaponAccuracy(){}
    public static float hipScale(Player player,ItemStack stack){
        float modifier=Math.max(.1f,1-WeaponStats.sum(stack,"accuracy"))
                *MasterworkBonus.multiplier(stack,com.atlanticpho.destiny2mod.component.WeaponPerkData.MasterworkStat.STABILITY)
                *SharedPerkEffects.accuracy(player,stack);
        if(SharedPerkEffects.has(stack,"payday",3755070117L)&&SourceSpinUpRuntime.fraction(player,stack)>=1)modifier*=.85f;
        return modifier;
    }
    public static final class State {
        private SourceAccuracy profile;
        private String instance;
        private long tick;
        private float fraction;
        public void clear(){profile=null;instance=null;fraction=0;}
        float sample(SourceAccuracy current,ItemStack stack,String id,long now,int branch,float period,float growth){
            if(profile!=current||!id.equals(instance)||now<tick){
                profile=current;instance=id;
                fraction=Math.clamp(0f,current.fraction_bounds[0],current.fraction_bounds[1]);
            }else if(now>tick){
                fraction=current.recover(fraction,(now-tick)/20f,stack,current.inputs());
            }
            tick=now;
            float before=fraction;
            fraction=current.shot(before,branch,period,stack,current.inputs(),growth);
            return before;
        }
    }

    /** MC maps a cone to a uniform disk in angular space. Rotate around
     * the live sight ray so yaw, near-vertical shots and delayed volleys agree. */
    public record Offset(double radius,double azimuth){
        public static final Offset ZERO=new Offset(0,0);
        public Vec3 apply(Vec3 forward){
            if(radius==0)return forward;
            var axis=forward.normalize();
            var side=Math.abs(axis.y)>.999999?new Vec3(1,0,0):new Vec3(0,1,0);
            var right=axis.cross(side).normalize();
            var up=right.cross(axis);
            double sine=Math.sin(radius);
            return axis.scale(Math.cos(radius)).add(right.scale(sine*Math.cos(azimuth)))
                    .add(up.scale(sine*Math.sin(azimuth))).scale(forward.length());
        }
    }

    public static Offset discharge(ServerPlayer player,ItemStack stack,ShotContext shot){
        var op=IGunOperator.fromLivingEntity(player);
        var holder=op.getDataHolder();
        var data=GunDataAccess.gunData(stack).orElseThrow();
        var source=data.getSourceAccuracy();
        if(source==null){holder.accuracy.clear();return null;}
        var mode=((IGun)stack.getItem()).getFireMode(stack);
        long interval=holder.acceptedShotInterval;
        if(interval<=0)interval=mode==com.atlanticpho.destiny2mod.api.item.gun.FireMode.BURST
                ?data.getBurstShootInterval():data.getShootInterval(player,mode);
        int branch=source.branch(op.getSynAimingProgress(),player.onGround(),player.getPose()==Pose.CROUCHING);
        float fraction=holder.accuracy.sample(source,stack,shot.weaponId(),player.level().getGameTime(),
                branch,Math.max(1,interval)/1000f,SharedPerkEffects.coneGrowth(player,stack));
        // Keep the optical adapter's ADS baseline. Hip endpoints are unzoomed.
        // The separate pellet pattern belongs to the shotgun, not its axis.
        if(branch>=2)return null;
        var inputs=source.inputs();
        float half=source.hipAngle(fraction,stack,inputs,source.airborneAdditive(!player.onGround(),stack,inputs));
        half*=hipScale(player,stack)*com.atlanticpho.destiny2mod.armor.ActiumEffect.accuracy(player,stack);
        if(half<=0)return Offset.ZERO;
        var rng=player.getRandom();
        return new Offset(half*Math.sqrt(rng.nextDouble()),2*Math.PI*rng.nextDouble());
    }
}
