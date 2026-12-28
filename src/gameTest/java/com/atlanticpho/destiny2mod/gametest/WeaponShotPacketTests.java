package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.combat.ProjectileMuzzle;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.network.message.ClientMessagePlayerShoot;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_mountaintop")
@PrefixGameTestTemplate(false)
public final class WeaponShotPacketTests {
    private static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    private static ServerPlayer player(GameTestHelper h) {
        var p=new net.neoforged.neoforge.common.util.FakePlayer(h.getLevel(),new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"ShotPacketTest"));
        p.setPos(Vec3.atBottomCenterOf(h.absolutePos(new net.minecraft.core.BlockPos(2,22,1))));
        p.setXRot(0);p.setYRot(0);p.setYHeadRot(0);
        var gun=new ItemStack(ModRegistry.SWEET_BUSINESS_GUN.get());ShotContext.ensureWeaponId(gun);
        gun.set(ModDataComponents.GUN_AMMO.get(),10);p.getInventory().setItem(0,gun);p.getInventory().selected=0;
        IGunOperator.fromLivingEntity(p).getDataHolder().currentGunItem=p::getMainHandItem;
        return p;
    }
    private static ClientMessagePlayerShoot packet(ServerPlayer p,Vec3 offset,boolean third) {
        return new ClientMessagePlayerShoot(100,offset,third,IGun.getIGunOrNull(p.getMainHandItem()).getGunId(p.getMainHandItem()),0,ShotContext.weaponId(p.getMainHandItem()));
    }
    @GameTest(template="empty") public static void packetRoundTripAndThirdPersonBounds(GameTestHelper h) {
        var p=player(h);var offset=new Vec3(.3,-1.5,.1);var original=packet(p,offset,true);
        var buf=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
        try {ClientMessagePlayerShoot.encode(original,buf);check(original.equals(ClientMessagePlayerShoot.decode(buf)),"shot packet changed during codec round trip");check(buf.readableBytes()==0,"trailing packet data");}
        finally {buf.release();}
        check(ProjectileMuzzle.valid(offset,true)&&!ProjectileMuzzle.valid(offset),"view-specific bounds lost");
        for(var bad:java.util.List.of(new Vec3(Double.NaN,0,0),new Vec3(0,-8,0),new Vec3(4,0,0)))check(!ProjectileMuzzle.valid(bad,true),"third-person range escaped server bounds");
        h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=20) public static void delayedPacketCannotFireReplacementWeapon(GameTestHelper h) {
        var p=player(h);var message=packet(p,new Vec3(.2,-.2,-1),false);
        var replacement=p.getMainHandItem().copy();replacement.remove(ModDataComponents.WEAPON_INSTANCE_ID.get());ShotContext.ensureWeaponId(replacement);
        p.getInventory().setItem(0,replacement);
        h.runAfterDelay(5,()->{
            check(!ClientMessagePlayerShoot.matchesWeapon(p,message.gunId(),message.selectedSlot(),message.weaponInstance()),"delayed packet accepted replacement of same gun type");message.apply(p);
            check(replacement.get(ModDataComponents.GUN_AMMO.get())==10,"rejected packet consumed replacement ammo");h.succeed();
        });
    }
    @GameTest(template="empty") public static void packetUsesCurrentServerPositionAndFacing(GameTestHelper h) {
        var p=player(h);var offset=new Vec3(.3,-1.5,.1);var message=packet(p,offset,true);
        // Position/facing changed while packet was in transport. No client world position is trusted.
        p.setPos(p.position().add(4,3,2));p.setYRot(90);p.setXRot(-20);p.setYHeadRot(-45);
        var expected=p.getEyePosition().add(ProjectileMuzzle.worldOffset(offset,p.getXRot(),p.getYRot()));
        message.apply(p);
        var bullets=h.getLevel().getEntitiesOfClass(com.atlanticpho.destiny2mod.entity.DestinyBullet.class,p.getBoundingBox().inflate(5),b->b.getOwner()==p);
        check(bullets.size()==1,"valid third-person packet failed to fire");
        check(bullets.getFirst().position().distanceToSqr(expected)<1e-10,"third-person barrel used a camera position or stale world position");
        check(bullets.getFirst().getDeltaMovement().x<0,"targeting used interpolated head yaw instead of authoritative facing");
        var data=IGunOperator.fromLivingEntity(p).getDataHolder();check(data.shotMuzzleViewOffset==null&&!data.shotMuzzleThirdPerson,"shot context leaked to next packet");
        bullets.getFirst().discard();h.succeed();
    }
    @GameTest(template="empty") public static void delayedPacketCannotCrossHotbarSlots(GameTestHelper h) {
        var p=player(h);var message=packet(p,new Vec3(0,0,-1),false);
        p.getInventory().setItem(1,p.getMainHandItem().copy());p.getInventory().selected=1;
        check(!ClientMessagePlayerShoot.matchesWeapon(p,message.gunId(),message.selectedSlot(),message.weaponInstance()),"slot mismatch accepted");message.apply(p);
        check(p.getMainHandItem().get(ModDataComponents.GUN_AMMO.get())==10,"wrong-slot shot consumed ammo");h.succeed();
    }
}
