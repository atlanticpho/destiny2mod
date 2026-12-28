package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.entity.MountaintopGrenade;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.WeaponPerkData;
import com.atlanticpho.destiny2mod.component.Rarity;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry;
import com.atlanticpho.destiny2mod.perk.WeaponStats;
import net.minecraft.resources.ResourceLocation;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;
import java.util.UUID;

@GameTestHolder("destiny2mod_mountaintop")
@PrefixGameTestTemplate(false)
public final class MountaintopTests {
    @GameTest(template="empty")
    public static void ordinaryWeaponsUseTheirRenderedMuzzle(GameTestHelper helper) {
        var p=player(helper);p.setPos(p.position().add(0,20,0));
        var offset=new Vec3(.2,-.2,-1.2);
        var data=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p).getDataHolder();
        data.shotMuzzleViewOffset=offset;
        var expected=p.getEyePosition().add(com.atlanticpho.destiny2mod.combat.ProjectileMuzzle.worldOffset(offset,0,0));
        for(var item:java.util.List.of(ModRegistry.SUNSHOT_GUN.get(),ModRegistry.SWEET_BUSINESS_GUN.get(),ModRegistry.MINDBENDERS_GUN.get())) {
            var stack=new ItemStack(item);stack.set(ModDataComponents.GUN_AMMO.get(),3);
            p.getInventory().setItem(p.getInventory().selected,stack);
            ((com.atlanticpho.destiny2mod.item.GunItem)item).shoot(data,stack,()->0f,()->0f,p);
            var bullets=helper.getLevel().getEntitiesOfClass(com.atlanticpho.destiny2mod.entity.DestinyBullet.class,
                p.getBoundingBox().inflate(5),b->b.getOwner()==p);
            int expectedCount=GunDataAccess.gunData(stack).orElseThrow().getBulletData().getBulletAmount();
            check(bullets.size()==expectedCount,"pellets lost for "+item);
            for(var bullet:bullets) {
                check(bullet.position().distanceToSqr(expected)<1e-10,"ordinary weapon still starts at eye: "+item);
                check(bullet.getDeltaMovement().z>0,"ordinary weapon fires backward");bullet.discard();
            }
        }
        helper.succeed();
    }
    @GameTest(template="empty")
    public static void ordinaryProjectileCannotSkipBarrelCover(GameTestHelper helper) {
        var p=player(helper);p.setPos(p.position().add(0,20,0));
        var data=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p).getDataHolder();
        data.shotMuzzleViewOffset=new Vec3(0,0,-2);
        var wall=BlockPos.containing(p.getEyePosition().add(0,0,1));helper.getLevel().setBlockAndUpdate(wall,Blocks.STONE.defaultBlockState());
        var stack=new ItemStack(ModRegistry.SWEET_BUSINESS_GUN.get());stack.set(ModDataComponents.GUN_AMMO.get(),3);
        p.getInventory().setItem(p.getInventory().selected,stack);
        ((com.atlanticpho.destiny2mod.item.GunItem)stack.getItem()).shoot(data,stack,()->0f,()->0f,p);
        check(helper.getLevel().getEntitiesOfClass(com.atlanticpho.destiny2mod.entity.DestinyBullet.class,p.getBoundingBox().inflate(5),b->b.getOwner()==p&&!b.isRemoved()).isEmpty(),"ordinary bullet skipped near cover");
        helper.succeed();
    }
    @GameTest(template="empty")
    public static void hitscanCannotSkipBarrelCover(GameTestHelper helper) throws Exception {
        var p=player(helper);p.setPos(p.position().add(0,20,0));
        var data=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p).getDataHolder();data.shotMuzzleViewOffset=new Vec3(0,0,-2);
        var stack=new ItemStack(ModRegistry.SWEET_BUSINESS_GUN.get());p.getInventory().setItem(p.getInventory().selected,stack);
        var target=helper.spawn(EntityType.COW,new BlockPos(2,3,3));target.setNoAi(true);
        target.setPos(p.getEyePosition().add(0,-.5,4));target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);target.setHealth(100);
        var wall=BlockPos.containing(p.getEyePosition().add(0,0,1));helper.getLevel().setBlockAndUpdate(wall,Blocks.STONE.defaultBlockState());
        var fire=com.atlanticpho.destiny2mod.item.GunItem.class.getDeclaredMethod("fireHitscan",ServerPlayer.class,ItemStack.class);fire.setAccessible(true);
        fire.invoke(null,p,stack);check(target.getHealth()==100,"hitscan skipped barrel cover");
        helper.getLevel().setBlockAndUpdate(wall,Blocks.AIR.defaultBlockState());
        fire.invoke(null,p,stack);check(target.getHealth()<100,"hitscan failed to converge on camera target");
        helper.succeed();
    }
    private static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    private static ServerPlayer player(GameTestHelper helper) {
        var player=new FakePlayer(helper.getLevel(),new GameProfile(UUID.randomUUID(),"MountaintopTest"));
        player.setPos(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(2,2,1))));
        player.setYRot(0);player.setXRot(0);player.setYHeadRot(0);player.yHeadRotO=0;
        player.getInventory().setItem(player.getInventory().selected,new ItemStack(ModRegistry.MOUNTAINTOP_GUN.get()));
        return player;
    }
    private static MountaintopGrenade launch(GameTestHelper helper,ServerPlayer player) {
        var stack=player.getMainHandItem();
        return MountaintopGrenade.launch(player,stack,ShotContext.capture(player,stack));
    }
    private static ServerPlayer genericPlayer(GameTestHelper helper) {
        var p=player(helper);p.setPos(p.position().add(0,20,0));
        var holder=ModRegistry.GENERATED_GUNS.get("weapon_1946491241");
        check(holder!=null,"generated grenade item was not registered");
        p.getInventory().setItem(p.getInventory().selected,new ItemStack(holder.value()));return p;
    }
    @GameTest(template="empty")
    public static void genericGrenadeUsesGravityAndOwnResources(GameTestHelper helper) {
        var p=genericPlayer(helper);var grenade=launch(helper,p);var velocity=grenade.getDeltaMovement();
        var policy=com.atlanticpho.destiny2mod.combat.GrenadeProfile.of(p.getMainHandItem());
        check(policy.valid() && policy.remoteRelease && policy.mode.equals("bounce"),"API lightweight did not select breach policy");
        check(grenade.gunId().getPath().equals("weapon_1946491241"),"projectile retained MountainTop resource ID");
        check(!grenade.flightSound().contains("mountaintop"),"copied another weapon's projectile sound");
        check(grenade.flightSound().startsWith("destiny2_gunpack:weapon_1946491241.source_projectile_flight"),"generic flight audio missing");
        check(policy.impactSounds.length==2,"generic source explosion layers missing");
        grenade.tick();check(grenade.getDeltaMovement().distanceToSqr(velocity.scale(policy.drag).add(0,-policy.gravity,0))<1e-12,"gravity/drag were not integrated");
        grenade.discard();helper.succeed();
    }
    @GameTest(template="empty")
    public static void grenadeToleranceHitsGrazesButNotWiderMisses(GameTestHelper helper) {
        var p=genericPlayer(helper);var grenade=launch(helper,p);
        var target=helper.spawn(EntityType.COW,new BlockPos(2,3,3));target.setNoAi(true);
        target.setPos(target.position().add(0,20,0));
        var box=target.getBoundingBox();double y=box.getCenter().y;
        var start=new Vec3(box.maxX+.22,y,box.minZ-1);var end=start.add(0,0,4);
        var hit=com.atlanticpho.destiny2mod.combat.GrenadeCollision.trace(grenade,start,end,grenade.collisionRadius(),e->e==target);
        check(hit!=null && hit.getEntity()==target,"0.22 block graze missed");
        check(com.atlanticpho.destiny2mod.combat.GrenadeCollision.trace(grenade,start,end,.1f,e->e==target)==null,"test does not distinguish old tolerance");
        check(com.atlanticpho.destiny2mod.combat.GrenadeCollision.trace(grenade,start.add(.14,0,0),end.add(.14,0,0),grenade.collisionRadius(),e->e==target)==null,"0.36 block miss became hit");
        check(Math.abs(grenade.getBoundingBox().getXsize()-.6)<1e-6,"entity box was not enlarged");
        check(grenade.getBoundingBox().getCenter().distanceToSqr(grenade.position())<1e-12,"entity box is not centered on round");
        target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);target.setHealth(100);
        grenade.setPos(start);grenade.setDeltaMovement(end.subtract(start));grenade.tick();
        check(grenade.isRemoved() && target.getHealth()<100,"flight path did not use graze tolerance");
        helper.succeed();
    }
    @GameTest(template="empty")
    public static void grenadeToleranceDoesNotReachThroughThinWalls(GameTestHelper helper) {
        var p=genericPlayer(helper);var grenade=launch(helper,p);
        var wall=BlockPos.containing(grenade.position().add(0,0,2));
        var state=Blocks.OAK_TRAPDOOR.defaultBlockState()
            .setValue(net.minecraft.world.level.block.TrapDoorBlock.OPEN,true)
            .setValue(net.minecraft.world.level.block.TrapDoorBlock.FACING,net.minecraft.core.Direction.SOUTH);
        helper.getLevel().setBlockAndUpdate(wall,state);
        var shape=state.getCollisionShape(helper.getLevel(),wall).bounds().move(wall);
        var target=helper.spawn(EntityType.COW,new BlockPos(2,3,3));target.setNoAi(true);
        target.setPos(shape.getCenter().x,shape.minY,shape.maxZ+.05+target.getBbWidth()/2);
        var start=new Vec3(shape.getCenter().x,shape.minY+.5,shape.minZ-1);
        var end=new Vec3(start.x,start.y,shape.minZ);
        check(target.getBoundingBox().inflate(grenade.collisionRadius()).clip(start,end).isPresent(),"fixture expanded box did not protrude through wall");
        check(com.atlanticpho.destiny2mod.combat.GrenadeCollision.trace(grenade,start,end,grenade.collisionRadius(),e->e==target)==null,"expanded box hit target through thin wall");
        helper.getLevel().setBlockAndUpdate(wall,Blocks.AIR.defaultBlockState());
        check(com.atlanticpho.destiny2mod.combat.GrenadeCollision.trace(grenade,start,end,grenade.collisionRadius(),e->e==target)!=null,"unobstructed graze was incorrectly rejected");
        grenade.discard();helper.succeed();
    }
    @GameTest(template="empty")
    public static void grenadeRadiusConfigurationRejectsInvalidValues(GameTestHelper helper) {
        var profile=new com.atlanticpho.destiny2mod.combat.GrenadeProfile();
        for(float radius:new float[]{Float.NaN,Float.POSITIVE_INFINITY,0f,-1f,.76f}) {
            profile.collisionRadius=radius;check(!profile.valid(),"invalid collision radius accepted: "+radius);
        }
        for(float radius:new float[]{.05f,.3f,.75f}) {profile.collisionRadius=radius;check(profile.valid(),"valid collision radius rejected");}
        var p=player(helper);p.setPos(p.position().add(0,20,0));var grenade=launch(helper,p);
        check(Math.abs(grenade.collisionRadius()-.3)<1e-6,"legacy Mountaintop omitted default tolerance");
        grenade.discard();helper.succeed();
    }
    @GameTest(template="empty")
    public static void genericGrenadeBouncesInsteadOfMicroMissileImpact(GameTestHelper helper) {
        var p=genericPlayer(helper);var grenade=launch(helper,p);var pos=grenade.position();
        var wall=BlockPos.containing(pos.add(0,0,1));helper.getLevel().setBlockAndUpdate(wall,Blocks.STONE.defaultBlockState());
        grenade.setPos(wall.getX()+.5,wall.getY()+.5,wall.getZ()-.5);grenade.setDeltaMovement(0,0,1);
        grenade.tick();check(!grenade.isRemoved() && grenade.getDeltaMovement().z<0,"breach round failed to bounce");
        check(helper.getLevel().getBlockState(wall).is(Blocks.STONE),"grenade broke terrain");
        helper.getLevel().setBlockAndUpdate(wall,Blocks.AIR.defaultBlockState());grenade.discard();helper.succeed();
    }
    @GameTest(template="empty")
    public static void genericRemoteReleaseChecksOwnerInstanceAndArming(GameTestHelper helper) {
        var p=genericPlayer(helper);var grenade=launch(helper,p);grenade.setDeltaMovement(Vec3.ZERO);
        String id=ShotContext.ensureWeaponId(p.getMainHandItem());
        MountaintopGrenade.release(p,"wrong-instance");grenade.tick();check(!grenade.isRemoved(),"wrong weapon instance detonated grenade");
        var other=genericPlayer(helper);MountaintopGrenade.release(other,id);grenade.tick();check(!grenade.isRemoved(),"other player detonated grenade");
        MountaintopGrenade.release(p,id);
        for(int i=0;i<7;i++)grenade.tick();check(!grenade.isRemoved(),"release ignored arming delay");
        grenade.tick();check(grenade.isRemoved(),"queued release did not detonate at arming time");helper.succeed();
    }
    @GameTest(template="empty")
    public static void genericGrenadeFuseAndProfileValidation(GameTestHelper helper) {
        var p=genericPlayer(helper);var grenade=launch(helper,p);grenade.setDeltaMovement(Vec3.ZERO);
        for(int i=0;i<81 && !grenade.isRemoved();i++){grenade.setDeltaMovement(Vec3.ZERO);grenade.tick();}
        check(grenade.isRemoved(),"unreleased grenade did not expire");
        var profile=new com.atlanticpho.destiny2mod.combat.GrenadeProfile();check(profile.valid(),"default profile invalid");
        profile.gravity=Double.NaN;check(!profile.valid(),"NaN gravity accepted");profile.gravity=.04;
        profile.mode="wave";check(!profile.valid(),"unsupported wave silently became ordinary impact");helper.succeed();
    }
    @GameTest(template="empty")
    public static void sweptEntityHitExplodesOnce(GameTestHelper helper) {
        var player=player(helper);
        var target=helper.spawn(EntityType.COW,new BlockPos(2,3,3));target.setNoAi(true);
        target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);target.setHealth(100);
        var grenade=launch(helper,player);grenade.tick();
        check(grenade.isRemoved(),"fast grenade missed target between tick endpoints");
        float health=target.getHealth();check(health<100,"impact did not deal damage");
        grenade.tick();check(target.getHealth()==health,"removed projectile damaged twice");helper.succeed();
    }
    @GameTest(template="empty",timeoutTicks=60)
    public static void emptyReloadWaitsForOriginalRecoil(GameTestHelper helper) {
        var p=player(helper);p.getAbilities().instabuild=true;var stack=p.getMainHandItem();
        stack.set(ModDataComponents.GUN_AMMO.get(),1);
        var gun=(com.atlanticpho.destiny2mod.item.GunItem)stack.getItem();
        gun.shoot(new com.atlanticpho.destiny2mod.entity.shooter.ShooterDataHolder(),stack,()->0f,()->0f,p);
        check(stack.get(ModDataComponents.GUN_AMMO.get())==0,"shot did not consume magazine");
        check(p.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_RELOAD_UNTIL.get())==0,"reload pre-empted recoil");
        helper.runAtTickTime(18,()->{
            com.atlanticpho.destiny2mod.item.GunItem.tickReload(p,stack);
            check(p.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_RELOAD_UNTIL.get())==0,"reload began before recoil ended");
        });
        helper.runAtTickTime(20,()->{
            com.atlanticpho.destiny2mod.item.GunItem.tickReload(p,stack);
            check(p.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_RELOAD_UNTIL.get())>p.level().getGameTime(),"delayed reload did not start");
            helper.succeed();
        });
    }
    @GameTest(template="empty",timeoutTicks=60)
    public static void switchingWeaponCancelsPendingAutoReload(GameTestHelper helper) {
        var p=player(helper);p.getAbilities().instabuild=true;var stack=p.getMainHandItem();
        stack.set(ModDataComponents.GUN_AMMO.get(),1);
        ((com.atlanticpho.destiny2mod.item.GunItem)stack.getItem()).shoot(
            new com.atlanticpho.destiny2mod.entity.shooter.ShooterDataHolder(),stack,()->0f,()->0f,p);
        p.getInventory().selected=1;
        com.atlanticpho.destiny2mod.item.GunItem.tickReload(p,p.getMainHandItem());
        helper.runAtTickTime(20,()->{
            p.getInventory().selected=0;com.atlanticpho.destiny2mod.item.GunItem.tickReload(p,stack);
            check(p.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_RELOAD_UNTIL.get())==0,"stale reload survived weapon switch");
            helper.succeed();
        });
    }
    @GameTest(template="empty")
    public static void wallBlocksShotAndBlast(GameTestHelper helper) {
        var player=player(helper);
        for(int x=0;x<=5;x++)for(int y=1;y<=5;y++)helper.setBlock(new BlockPos(x,y,3),Blocks.STONE);
        var target=helper.spawn(EntityType.COW,new BlockPos(2,3,4));target.setNoAi(true);
        float health=target.getHealth();var grenade=launch(helper,player);grenade.tick();
        check(grenade.isRemoved(),"grenade tunneled through wall");
        check(target.getHealth()==health,"blast damaged a fully occluded target");
        check(helper.getBlockState(new BlockPos(2,3,3)).is(Blocks.STONE),"explosion destroyed terrain");helper.succeed();
    }
    @GameTest(template="empty")
    public static void lifetimeAndStraightFlight(GameTestHelper helper) {
        var p=player(helper);p.setPos(p.position().add(0,20,0));
        var grenade=launch(helper,p);var start=grenade.position();var motion=grenade.getDeltaMovement();
        grenade.tick();check(grenade.position().distanceToSqr(start.add(motion))<1e-12 && grenade.getDeltaMovement().equals(motion),"unexpected gravity or drag: start="+start+" motion="+motion+" end="+grenade.position()+" removed="+grenade.isRemoved());
        grenade.setDeltaMovement(Vec3.ZERO);
        for(int i=0;i<81;i++)grenade.tick();
        check(grenade.isRemoved(),"expired grenade remained active");helper.succeed();
    }
    @GameTest(template="empty")
    public static void muzzleOriginConvergesOnCameraTarget(GameTestHelper helper) {
        var p=player(helper);var data=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p).getDataHolder();
        p.setPos(p.position().add(0,20,0));
        data.shotMuzzleViewOffset=new Vec3(.3,-.25,-1.1);
        var forward=p.getViewVector(1).normalize();var right=Vec3.directionFromRotation(0,p.getYRot()+90);var up=right.cross(forward).normalize();
        var grenade=launch(helper,p);var expected=p.getEyePosition().add(right.scale(.3)).add(up.scale(-.25)).add(forward.scale(1.1));
        check(grenade.position().distanceToSqr(expected)<1e-10,"projectile did not start at muzzle: expected="+expected+" actual="+grenade.position()+" removed="+grenade.isRemoved());
        check(grenade.position().distanceToSqr(p.getEyePosition())>1,"projectile still starts at eye");
        var target=p.getEyePosition().add(forward.scale(128));var expectedDirection=target.subtract(expected).normalize();
        check(grenade.getDeltaMovement().normalize().distanceToSqr(expectedDirection)<1e-10,"muzzle did not converge on camera target");
        helper.succeed();
    }
    @GameTest(template="empty")
    public static void barrelCannotSpawnBeyondCloseWall(GameTestHelper helper) {
        var p=player(helper);var data=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p).getDataHolder();
        data.shotMuzzleViewOffset=new Vec3(0,-.1,-1.5);
        for(int x=1;x<=3;x++)for(int y=2;y<=5;y++)helper.setBlock(new BlockPos(x,y,2),Blocks.STONE);
        var grenade=launch(helper,p);
        check(grenade.isRemoved(),"barrel teleported through close wall");
        check(grenade.getZ()<helper.absolutePos(new BlockPos(0,0,2)).getZ(),"impact was behind cover");
        helper.succeed();
    }
    @GameTest(template="empty")
    public static void invalidMuzzleOffsetsUseServerFallback(GameTestHelper helper) {
        var p=player(helper);var data=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p).getDataHolder();
        for(var invalid:new Vec3[]{new Vec3(Double.NaN,0,-1),new Vec3(100,0,-1),new Vec3(0,0,1)}) {
            check(!com.atlanticpho.destiny2mod.combat.ProjectileMuzzle.valid(invalid),"invalid muzzle accepted");
            data.shotMuzzleViewOffset=invalid;var grenade=launch(helper,p);
            check(Double.isFinite(grenade.position().lengthSqr()) && grenade.position().distanceToSqr(p.getEyePosition())<9,"fallback outside permitted muzzle range");
            grenade.discard();
        }
        helper.succeed();
    }
    @GameTest(template="empty")
    public static void apiInventoryAndPerksLoad(GameTestHelper helper) {
        var player=player(helper);var stack=player.getMainHandItem();
        var data=GunDataAccess.gunData(stack).orElseThrow();
        check(data.getSourceInventoryHash()==3993415705L && data.getSourceEquipmentBucket()==1498876634L,"wrong API edition or bucket");
        check(data.getSourceStats().get("rpm")==90 && data.getSourceStats().get("magazine")==1,"API stats missing");
        var id=ResourceLocation.parse("destiny2_gunpack:mountaintop");
        for(int i=0;i<20;i++) {
            var roll=WeaponPerkRegistry.roll(id,Rarity.LEGENDARY);
            check(roll!=null && roll.archetype().getPath().equals("micro_missile_frame"),"missing frame");
            check(roll.selectedTrait1().getPath().equals("rangefinder") && roll.selectedTrait2().getPath().equals("rampage"),"wrong classic trait columns");
            check(roll.originTrait().isEmpty() && roll.masterworkStat()==WeaponPerkData.MasterworkStat.VELOCITY,"invented origin or masterwork");
        }
        stack.getItem().inventoryTick(stack,helper.getLevel(),player,0,true);
        check(stack.has(ModDataComponents.WEAPON_PERK_DATA.get()),"/give item did not initialize perks");
        var initial=stack.get(ModDataComponents.WEAPON_PERK_DATA.get());
        check(initial.barrel().getPath().equals("hard_launch") && initial.magazine().getPath().equals("spike_grenades"),"API initial socket selections lost");
        check(WeaponPerkRegistry.getPerk("spike_grenades").inventory_hash()==3301904089L,"API perk definition missing");
        helper.succeed();
    }
    @GameTest(template="empty")
    public static void stickyGrenadeArmsAndDetectsEnemy(GameTestHelper helper) {
        var player=player(helper);var stack=player.getMainHandItem();
        var base=WeaponPerkRegistry.withTraits(ResourceLocation.parse("destiny2_gunpack:mountaintop"),null,null);
        stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),new WeaponPerkData(base.archetype(),base.barrel(),
            ResourceLocation.parse("destiny2mod:sticky_grenades"),base.trait1(),0,base.trait2(),0,base.originTrait(),0,
            0,0,0,WeaponPerkData.MasterworkStat.VELOCITY,java.util.List.of()));
        check(WeaponStats.sum(stack,"sticky_grenades")==1,"sticky policy missing");
        helper.setBlock(new BlockPos(2,3,3),Blocks.STONE);
        var grenade=launch(helper,player);grenade.tick();
        check(grenade.isStuck() && !grenade.isRemoved() && grenade.getDeltaMovement().equals(Vec3.ZERO),"grenade did not stick");
        for(int i=0;i<8;i++)grenade.tick();
        check(!grenade.isRemoved(),"sticky detonated without an enemy");
        var target=helper.spawn(EntityType.COW,new BlockPos(2,3,2));target.setNoAi(true);
        grenade.tick();check(grenade.isRemoved(),"sticky did not trigger on nearby enemy");helper.succeed();
    }
}
