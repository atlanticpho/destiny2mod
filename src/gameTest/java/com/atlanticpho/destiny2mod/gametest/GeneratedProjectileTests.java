package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.combat.ProjectileMuzzle;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.network.message.ClientMessagePlayerShoot;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_projectiles")
@PrefixGameTestTemplate(false)
public final class GeneratedProjectileTests {
    @GameTest(template="empty",timeoutTicks=100)
    public static void registeredRocketsImpactAndSplashOnceWithoutBreakingTerrain(GameTestHelper h) {
        int checked=0;
        for (var holder:ModRegistry.GENERATED_GUNS.values()) {
            var stack=new ItemStack(holder.value());var gun=IGun.getIGunOrNull(stack);
            var index=TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).orElseThrow();
            if (!"rocket_launcher".equals(index.getType())) continue;
            var player=new net.neoforged.neoforge.common.util.FakePlayer(h.getLevel(),
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"RocketTest"));
            player.setPos(Vec3.atBottomCenterOf(h.absolutePos(new net.minecraft.core.BlockPos(2,22,1))));
            player.setXRot(0);player.setYRot(0);player.setYHeadRot(0);
            player.getInventory().setItem(0,stack);player.getInventory().selected=0;
            var rocket=com.atlanticpho.destiny2mod.entity.MountaintopGrenade.launch(player,stack,ShotContext.capture(player,stack));
            var destination=rocket.position().add(rocket.getDeltaMovement().normalize().scale(2));
            var direct=h.spawn(net.minecraft.world.entity.EntityType.COW,new net.minecraft.core.BlockPos(2,22,5));
            var splash=h.spawn(net.minecraft.world.entity.EntityType.COW,new net.minecraft.core.BlockPos(4,22,5));
            var targets=java.util.List.of(direct,splash);
            for(var target:targets) {
                target.setNoAi(true);target.setNoGravity(true);
                target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(100);
                target.setHealth(100);
            }
            direct.setPos(destination.add(0,-.5,0));splash.setPos(destination.add(1.5,-.5,0));
            var floor=net.minecraft.core.BlockPos.containing(destination.add(0,-2,0));
            h.getLevel().setBlockAndUpdate(floor,net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
            rocket.tick();
            if (!rocket.isRemoved() || direct.getHealth()>=100 || splash.getHealth()>=100)
                throw new AssertionError(gun.getGunId(stack)+" failed impact/direct/splash damage");
            float directHealth=direct.getHealth(),splashHealth=splash.getHealth();rocket.tick();
            if(direct.getHealth()!=directHealth || splash.getHealth()!=splashHealth)
                throw new AssertionError("Removed rocket damaged targets twice");
            if(!h.getLevel().getBlockState(floor).is(net.minecraft.world.level.block.Blocks.STONE))
                throw new AssertionError("Rocket destroyed terrain");
            targets.forEach(net.minecraft.world.entity.Entity::discard);
            h.getLevel().setBlockAndUpdate(floor,net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());checked++;
        }
        if(checked==0)throw new AssertionError("No registered rocket tested");
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=100)
    public static void everyRegisteredNonTraceGunSpawnsMovingMuzzleProjectile(GameTestHelper h) {
        if (ModRegistry.GENERATED_GUNS.isEmpty()) throw new AssertionError("No generated weapons loaded");
        int checked = 0;
        for (var item : net.minecraft.core.registries.BuiltInRegistries.ITEM) {
            var id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
            if (!"destiny2mod".equals(id.getNamespace()) || !(item instanceof com.atlanticpho.destiny2mod.item.GunItem)) continue;
            var stack = new ItemStack(item);
            var gun = IGun.getIGunOrNull(stack);
            var index = TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).orElseThrow();
            if ("trace_rifle".equals(index.getType())) continue;
            var player = new net.neoforged.neoforge.common.util.FakePlayer(h.getLevel(),
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"ProjectileTest"));
            player.setPos(Vec3.atBottomCenterOf(h.absolutePos(new net.minecraft.core.BlockPos(2,22,1))));
            player.setXRot(0);player.setYRot(0);player.setYHeadRot(0);
            ShotContext.ensureWeaponId(stack);stack.set(ModDataComponents.GUN_AMMO.get(),1);
            player.getInventory().setItem(0,stack);player.getInventory().selected=0;
            IGunOperator.fromLivingEntity(player).getDataHolder().currentGunItem=player::getMainHandItem;
            var mounts=index.getGunData().getProjectileMuzzle();
            var offset=mounts==null?new Vec3(.2,-.2,-1):mounts.offset(true);
            if (!ProjectileMuzzle.valid(offset)) throw new AssertionError(id+" has an invalid authored muzzle");
            var expected=player.getEyePosition().add(ProjectileMuzzle.worldOffset(offset,0,0));
            new ClientMessagePlayerShoot(100,offset,false,gun.getGunId(stack),0,ShotContext.weaponId(stack)).apply(player);
            var bullets=h.getLevel().getEntitiesOfClass(Projectile.class,player.getBoundingBox().inflate(5),b->b.getOwner()==player);
            if (bullets.isEmpty()) throw new AssertionError(id+" did not create a projectile entity");
            if ("shotgun".equals(index.getType()) && bullets.size()!=index.getGunData().getBulletData().getBulletAmount())
                throw new AssertionError(id+" projectile count differs from its authored shot pattern");
            for (var bullet:bullets) {
                if (bullet.position().distanceToSqr(expected)>1e-8)
                    throw new AssertionError(id+" did not originate at the muzzle");
                if (!(bullet.getDeltaMovement().lengthSqr()>0))
                    throw new AssertionError(id+" spawned a stationary projectile");
                if ("rocket_launcher".equals(index.getType())) {
                    if (!(bullet instanceof com.atlanticpho.destiny2mod.entity.MountaintopGrenade explosive))
                        throw new AssertionError(id+" rocket did not use an explosive projectile entity");
                    if (!explosive.gunId().equals(gun.getGunId(stack)))
                        throw new AssertionError(id+" rocket uses another weapon's projectile resources");
                    var velocity=bullet.getDeltaMovement();bullet.tick();
                    if (bullet.isRemoved() || bullet.getDeltaMovement().distanceToSqr(velocity)>1e-12)
                        throw new AssertionError(id+" straight rocket acquired gravity/drag or immediately disappeared");
                }
                bullet.discard();
            }
            if (gun.getCurrentAmmoCount(stack)!=0) throw new AssertionError(id+" did not consume one round");
            checked++;
        }
        com.mojang.logging.LogUtils.getLogger().info("Verified muzzle projectile creation and ammo consumption for {} registered weapons",checked);
        h.succeed();
    }
}
