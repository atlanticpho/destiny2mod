package com.atlanticpho.destiny2mod.ability;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;

/** An isolated integrated-server opponent. No client-side clash event is injected. */
public final class VoidRelicDuelFixture {
    private static FakePlayer opponent;
    public static void incoming(ServerPlayer local,float expected){
        for(var a:VoidAspectRuntime.Attack.values())for(var b:VoidAspectRuntime.Attack.values()){
            boolean response=a==VoidAspectRuntime.Attack.GROUND&&(b==VoidAspectRuntime.Attack.GROUND||b==VoidAspectRuntime.Attack.AIR);
            if(a.respondsTo(b)!=response)throw new AssertionError("contact "+a+" "+b);
        }
        if(!NativeTwilightAdjustment.accepts(i->i==7?0x02000000:0)
                ||NativeTwilightAdjustment.accepts(i->0)
                ||NativeTwilightAdjustment.accepts(i->i==8?2:i==9?2:0)
                ||NativeTwilightAdjustment.accepts(i->i==8?2:i==9?Integer.MIN_VALUE:0)
                ||NativeTwilightAdjustment.accepts(i->i==8?2:i==10?512:0))
            throw new AssertionError("32E9 mask");
        var enemy=new net.minecraft.world.entity.monster.Zombie(local.serverLevel());
        var damage=local.damageSources();
        for(var source:java.util.List.of(damage.mobAttack(enemy),damage.fall(),damage.playerAttack(local))){
            var hit=new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(local,
                    new net.neoforged.neoforge.common.damagesource.DamageContainer(source,10));
            VoidAspectRuntime.incoming(hit);
            float want=source.getEntity()==enemy?expected:10;
            if(Math.abs(hit.getAmount()-want)>.001f)throw new AssertionError("32E9 "+hit.getAmount()+" expected "+want);
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[VoidFx] adjustment source={} result={}",source,hit.getAmount());
        }
    }
    public static void setup(ServerPlayer local){
        var level=local.serverLevel();
        opponent=new FakePlayer(level,new GameProfile(UUID.randomUUID(),"RelicDuel")){
            @Override public boolean canHarmPlayer(Player target){return target==local;}
        };
        opponent.moveTo(local.getX(),local.getY(),local.getZ()-2.8,0,8);
        opponent.setOnGround(true);
        VoidAspectRuntime.drop(opponent,opponent.position().add(1.4,.1,0),new Vec3(0,1,0),new Vec3(0,0,1));
        VoidAspectRuntime.request(opponent,VoidAspectRuntime.PICK_UP);
        com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[VoidFx] opposing pickup id={} server={}",opponent.getId(),level.getGameTime());
        if(!VoidAspectRuntime.holding(opponent))throw new IllegalStateException("Opponent pickup failed");
    }
    public static void challenge(ServerPlayer local){
        challenge(local,true,true);
    }
    public static void challenge(ServerPlayer local,boolean ground,boolean enemyGround){
        local.setYRot(180);local.setXRot(8);
        opponent.setYRot(0);opponent.setXRot(8);opponent.setOnGround(enemyGround);
        if(!local.onGround()||!MeleeCombat.enemy(local,opponent)||!MeleeCombat.enemy(opponent,local))
            throw new IllegalStateException("Opponent cannot clash");
        // Only the collision query needs a second player in the level.
        local.serverLevel().addNewPlayer(opponent);
        boolean supported=local.verticalCollisionBelow;
        local.setOnGround(ground);local.verticalCollisionBelow=ground;
        opponent.verticalCollisionBelow=enemyGround;
        try{
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[VoidFx] reciprocal hit server={} id={} local={} enemy={} carry={} pos={} vs={}",
                    local.level().getGameTime(),opponent.getId(),ground,enemyGround,VoidAspectRuntime.holding(local),local.position(),opponent.position());
            VoidAspectRuntime.request(opponent,VoidAspectRuntime.SWING);
            VoidAspectRuntime.request(local,VoidAspectRuntime.SWING);
        }finally{local.setOnGround(true);local.verticalCollisionBelow=supported;remove(local);}
    }
    public static void remove(ServerPlayer local){
        VoidAspectRuntime.clear(opponent);
        local.serverLevel().removePlayerImmediately(opponent,Entity.RemovalReason.DISCARDED);
        opponent=null;
    }
}
