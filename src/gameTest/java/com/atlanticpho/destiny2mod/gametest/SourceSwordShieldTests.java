package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.perk.*;
import com.mojang.authlib.GameProfile;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.gametest.*;

/** Real vanilla shield use and the shared sword guard consumer. No Champion
 * substitute, immunity stub, modified damage tags, or production fixture. */
@GameTestHolder("destiny2mod_lament_instances") @PrefixGameTestTemplate(false)
public final class SourceSwordShieldTests {
    @GameTest(template="empty") public static void ordinaryThreeSwordsAreStillBlocked(GameTestHelper h) {
        List<Fixture> fs=new ArrayList<>();
        try {
            int lane=0;
            for(String id:List.of("1270948323","3487253372","3366545721"))fs.add(new Fixture(h,id,false,false,lane++));
            afterShieldsReady(h,fs,()->{
                for(var f:fs) {
                    f.readyShield();f.contact();
                    check(f.target.attempts==1&&f.target.accepted==0,"ordinary attack blocked exactly once: "+f.describe());
                    near(f.target.getHealth(),1000,"ordinary sword did not damage shield user");
                    check(!f.target.sources.getFirst().is(DamageTypeTags.BYPASSES_SHIELD),"ordinary source retains vanilla shield tag semantics");
                    check(AmmoEconomy.count(f.gun)==19,"blocked ordinary action still spends only its one ammo");
                }
            });
        }catch(RuntimeException|Error failure){fs.forEach(Fixture::close);throw failure;}
    }

    @GameTest(template="empty") public static void revvedLightPiercesActiveVanillaShield(GameTestHelper h){revved(h,false);}
    @GameTest(template="empty") public static void revvedHeavyPiercesActiveVanillaShield(GameTestHelper h){revved(h,true);}
    private static void revved(GameTestHelper h,boolean heavy) {
        var f=new Fixture(h,"3487253372",true,heavy,0);
        afterShieldsReady(h,List.of(f),()->{
                f.readyShield();int shieldDamage=f.target.getOffhandItem().getDamageValue();
                // The actual accepted attack snapshot survives release, not a
                // current key flag or current post-heavy stack count.
                f.diagnostic("before_release");SourceSwordCombat.guard(f.player,false);f.diagnostic("after_release");
                f.contact();
                check(f.target.attempts==3&&f.target.accepted==3,"revved attack has three accepted shield-piercing instances: "+f.describe());
                check(f.target.getHealth()<1000,"active vanilla shield no longer absorbs revved sword damage");
                check(f.target.isBlocking(),"piercing does not disable the target's shield use");
                check(f.target.getOffhandItem().getDamageValue()==shieldDamage,"piercing does not charge blocked-hit shield durability");
                check(f.target.sources.stream().allMatch(s->s instanceof SourceSwordDamageSource&&s.is(DamageTypeTags.BYPASSES_SHIELD)),"actual production contacts use bounded source");
                check(AmmoEconomy.count(f.gun)==19,"one ammo for the whole revved attack");
                check(SharedPerkEffects.state(f.gun).getInt("batch_lament_stacks")== (heavy?0:4),"actual successful-instance stacks preserved");
                near(f.player.getHealth(),f.health+3*f.player.getMaxHealth()*7/200,"actual successful-instance healing preserved");
        });
    }

    @GameTest(template="empty") public static void snapshotDoesNotLeakPiercingOrBypassOtherDefenses(GameTestHelper h) {
        try(var f=new Fixture(h,"3487253372",true,false,0)) {
            f.startAttack();
            ShotContext captured=(ShotContext)field(f.state,"shot");
            var source=new SourceSwordDamageSource(f.player.damageSources().playerAttack(f.player),captured);
            var standard=(ShotContext.GunDamageSource)captured.damageSource(f.player.damageSources().playerAttack(f.player),false);
            ExoticSwordEffects.stopped(f.gun);
            check(source.is(DamageTypeTags.BYPASSES_SHIELD),"accepted source is immutable after live action-state cleanup");
            check(!new SourceSwordDamageSource(f.player.damageSources().playerAttack(f.player),ShotContext.capture(f.player,f.gun)).is(DamageTypeTags.BYPASSES_SHIELD),"later idle snapshot cannot inherit revoked piercing");
            check(source.typeHolder().equals(standard.typeHolder())&&source.element()==standard.element(),"existing element damage type retained");
            check(source.shot()==captured&&source.getEntity()==f.player&&source.getDirectEntity()==f.player,"same accepted weapon and attacker attribution");
            for(var tag:List.of(DamageTypeTags.BYPASSES_ARMOR,DamageTypeTags.BYPASSES_INVULNERABILITY,
                    DamageTypeTags.BYPASSES_RESISTANCE,DamageTypeTags.BYPASSES_EFFECTS,DamageTypeTags.BYPASSES_ENCHANTMENTS))
                check(source.is(tag)==standard.is(tag),"no additional defense bypass: "+tag.location());
        }
        for(String id:List.of("1270948323","3366545721"))try(var f=new Fixture(h,id,true,false,0)) {
            f.startAttack();
            var shot=(ShotContext)field(f.state,"shot");
            check(!new SourceSwordDamageSource(f.player.damageSources().playerAttack(f.player),shot).is(DamageTypeTags.BYPASSES_SHIELD),"guarded non-Lament cannot inherit piercing: "+id);
        }h.succeed();
    }

    @GameTest(template="empty") public static void invulnerableTargetStillRejectsEveryInstance(GameTestHelper h) {
        var f=new Fixture(h,"3487253372",true,false,0);f.target.setInvulnerable(true);
        afterShieldsReady(h,List.of(f),()->{
                f.readyShield();f.contact();
                check(f.target.attempts==3&&f.target.accepted==0,"shield piercing cannot bypass target invulnerability");
                near(f.target.getHealth(),1000,"invulnerable target loses no health");near(f.player.getHealth(),f.health,"rejected instances do not heal");
                check(SharedPerkEffects.state(f.gun).getInt("batch_lament_stacks")==1,"rejected instances do not add stacks");
        });
    }

    @GameTest(template="empty") public static void revvedSourceBypassesActualSwordGuardConsumer(GameTestHelper h) {
        try(var f=new Fixture(h,"3487253372",true,false,0)) {
            f.startAttack();
            var defender=damageablePlayer(h);
            var server=h.getLevel().getServer();boolean priorPvp=server.isPvpAllowed();
            defender.setPos(f.player.position().add(0,0,1.5));defender.setYRot(180);defender.setYHeadRot(180);defender.setYBodyRot(180);defender.setXRot(0);defender.setOnGround(true);
            ItemStack defending=weapon("1270948323");defender.getInventory().setItem(0,defending);defender.getInventory().selected=0;
            SourceSwordCombat.guard(defender,true);check(SourceSwordCombat.guarding(defender),"real accepted defender guard active");
            ShotContext shot=(ShotContext)field(f.state,"shot");
            var normal=shot.damageSource(f.player.damageSources().playerAttack(f.player),false);
            var revved=new SourceSwordDamageSource(f.player.damageSources().playerAttack(f.player),shot);
            List<Float> amounts=new ArrayList<>();
            Consumer<LivingIncomingDamageEvent> observe=e->{if(e.getEntity()==defender)amounts.add(e.getAmount());};
            NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,true,LivingIncomingDamageEvent.class,observe);
            try {
                server.setPvpAllowed(true);check(defender.canHarmPlayer(f.player),"fixture permits real player damage");
                check(!defender.isInvulnerableTo(normal)&&!defender.isInvulnerableTo(revved),"real survival defender is damageable without overriding immunity");
                boolean ordinaryAccepted=defender.hurt(normal,4);defender.invulnerableTime=0;
                check(SourceSwordCombat.guarding(defender),"ordinary blocked hit did not exhaust guard");
                boolean revvedAccepted=defender.hurt(revved,4);
                com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[SwordShieldTest] real guard consumer normalAccepted={} revvedAccepted={} incoming={} defenderHP={} guarding={}",ordinaryAccepted,revvedAccepted,amounts,defender.getHealth(),SourceSwordCombat.guarding(defender));
                check(amounts.size()==2,"both actual hurts traversed the incoming event: "+amounts+", accepted="+ordinaryAccepted+"/"+revvedAccepted);
                check(amounts.get(0)<amounts.get(1),"actual sword guard reduced ordinary damage and did not reduce piercing damage: "+amounts);
                check(SourceSwordCombat.guarding(defender),"piercing does not cancel guard state");
            } finally {server.setPvpAllowed(priorPvp);NeoForge.EVENT_BUS.unregister(observe);SourceSwordCombat.logout(new PlayerEvent.PlayerLoggedOutEvent(defender));}
        }h.succeed();
    }

    /** Helper ticks do not count a newly forced chunk's entity ticks. Wait for
     * the actual vanilla use clock, then start the attack so loading cannot
     * consume its action lifetime. No manual entity tick or clock override. */
    private static void afterShieldsReady(GameTestHelper h,List<Fixture> fixtures,Runnable assertions) {
        awaitShields(h,fixtures,assertions,0);
    }
    private static void awaitShields(GameTestHelper h,List<Fixture> fixtures,Runnable assertions,int waited) {
        h.runAfterDelay(1,()->{
            boolean ready=fixtures.stream().allMatch(Fixture::shieldReady);
            if(!ready&&waited<59){awaitShields(h,fixtures,assertions,waited+1);return;}
            try {
                check(ready,"actual shield warmup timed out after "+(waited+1)+" helper ticks: "
                    +fixtures.stream().map(Fixture::describe).toList());
                for(var fixture:fixtures){fixture.startAttack();fixture.diagnostic("shield_ready_after_"+(waited+1)+"_helper_ticks");}
                assertions.run();h.succeed();
            }finally{fixtures.forEach(Fixture::close);}
        });
    }

    /** Real survival player damage methods; only its packet transport is inert.
     * FakePlayer's unconditional immunity and PvP rejection cannot test hurt(). */
    private static ServerPlayer damageablePlayer(GameTestHelper h) {
        var profile=new GameProfile(UUID.randomUUID(),"SwordGuard");var transport=new FakePlayer(h.getLevel(),profile);
        var player=new ServerPlayer(h.getLevel().getServer(),h.getLevel(),profile,net.minecraft.server.level.ClientInformation.createDefault());
        player.connection=transport.connection;player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        try{var spawn=ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");spawn.setAccessible(true);spawn.setInt(player,0);}
        catch(ReflectiveOperationException error){throw new RuntimeException(error);}
        return player;
    }

    private static ItemStack weapon(String id) {
        var item=BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:weapon_"+id+"_gun"));
        check(item instanceof SourceSwordItem,"registered source sword "+id);
        var gun=new ItemStack(item);((SourceSwordItem)item).initializeStoredComponents(gun);
        gun.set(ModDataComponents.GUN_RESERVE.get(),20);ShotContext.ensureWeaponId(gun);return gun;
    }
    private static final class Fixture implements AutoCloseable {
        private static int arena;
        final List<net.minecraft.world.level.ChunkPos> forcedChunks=new ArrayList<>();
        final GameTestHelper helper;boolean closed;
        final String id;final ServerPlayer player;final ItemStack gun;final ShieldTarget target;final float health;
        final boolean revved,heavy;Object state;
        Fixture(GameTestHelper h,String id,boolean revved,boolean heavy,int lane) {
            this.id=id;this.revved=revved;this.heavy=heavy;helper=h;player=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"SwordPiercing"));
            // The empty template is only 5x5x5. Extra horizontal lanes
            // leave that cleared volume and may suffocate in the surrounding world.
            // Use a distinct real, loaded arena for every fixture, including lunge space.
            var origin=new BlockPos(4000+48*arena++,100,4000);
            for(int x=(origin.getX()-4)>>4;x<=(origin.getX()+8)>>4;x++)for(int z=(origin.getZ()-4)>>4;z<=(origin.getZ()+12)>>4;z++) {
                var chunk=new net.minecraft.world.level.ChunkPos(x,z);forcedChunks.add(chunk);h.getLevel().setChunkForced(x,z,true);
                h.getLevel().getChunk(x,z);
            }
            for(int x=-4;x<=8;x++)for(int z=-4;z<=12;z++) {
                h.getLevel().setBlockAndUpdate(origin.offset(x,-1,z),net.minecraft.world.level.block.Blocks.SMOOTH_STONE.defaultBlockState());
                for(int y=0;y<=5;y++)h.getLevel().setBlockAndUpdate(origin.offset(x,y,z),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
            }
            player.setPos(Vec3.atBottomCenterOf(origin));player.setYRot(0);player.setXRot(0);player.setOnGround(true);
            gun=weapon(id);player.getInventory().setItem(0,gun);player.getInventory().selected=0;player.setHealth(player.getMaxHealth()/2);health=player.getHealth();
            target=new ShieldTarget(h,player,ShotContext.weaponId(gun));target.setPos(player.position().add(0,0,1.5));target.setYRot(180);target.setYHeadRot(180);target.setYBodyRot(180);target.setXRot(0);
            check(h.getLevel().addFreshEntity(target),"shield target accepted by actual entity manager");
            target.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.SHIELD));target.startUsingItem(InteractionHand.OFF_HAND);
        }
        void startAttack(){
            check(state==null,"fixture action starts only once");
            SourceSwordCombat.guard(player,revved);check(SourceSwordCombat.attack(player,heavy),"actual source attack accepted");
            try{var states=SourceSwordCombat.class.getDeclaredField("STATES");states.setAccessible(true);state=((Map<?,?>)states.get(null)).get(player.getUUID());}
            catch(Exception e){throw new RuntimeException(e);}
        }
        boolean shieldReady(){return player.level().getEntity(target.getId())==target&&target.isBlocking()&&target.getTicksUsingItem()>=5;}
        void readyShield(){
            check(shieldReady(),"actual vanilla shield raised and loaded: "+describe());
            check(!target.isInWall()&&target.level().noCollision(target,target.getBoundingBox())&&!target.isOnFire(),"actual fixture is clear of blocks and sunlight fire: "+describe());
            check(target.foreignSources.isEmpty(),"no environmental or other-weapon hurt reached this fixture: "+describe());
            near(target.getHealth(),1000,"undamaged target before tested production contact");
            var ordinary=((ShotContext)field(state,"shot")).damageSource(player.damageSources().playerAttack(player),false);
            check(target.isDamageSourceBlocked(ordinary),"actual shield faces and blocks the ordinary damage source: "+describe());
        }
        String describe(){return "weapon="+id+", attempts="+target.attempts+", accepted="+target.accepted+", hp="+target.getHealth()
            +", player="+player.position()+", target="+target.position()+", head="+target.getYHeadRot()+", body="+target.yBodyRot
            +", blocking="+target.isBlocking()+", using="+target.getTicksUsingItem()+", targetLoaded="+(player.level().getEntity(target.getId())==target)
            +", foreignSources="+target.foreignSources+", damageTypes="+target.sources.stream().map(ShieldTarget::type).toList()
            +", sourcePiercing="+target.sources.stream().map(s->s.is(DamageTypeTags.BYPASSES_SHIELD)).toList()
            +", hitEntities="+(state==null?"not_started":field(state,"hitEntities"))+", action="+SourceSwordCombat.actionState(player)+", motion="+SourceSwordCombat.actorMotion(player);}
        void diagnostic(String phase){com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[SwordShieldTest] {} {}",phase,describe());}
        void contact(){
            diagnostic("before_contact");
            var c=new SourceSwordProfile.Contact();c.damage=20;c.reachBlocks=3;c.hitPaddingBlocks=.2;c.maxTargets=1;
            try{var m=SourceSwordCombat.class.getDeclaredMethod("contact",ServerPlayer.class,state.getClass(),SourceSwordProfile.Contact.class,Vec3.class,float.class);m.setAccessible(true);m.invoke(null,player,state,c,player.position(),player.getYRot());}
            catch(Exception e){throw new RuntimeException(e);}
            diagnostic("after_contact");
        }
        public void close(){if(closed)return;closed=true;SourceSwordCombat.logout(new PlayerEvent.PlayerLoggedOutEvent(player));target.discard();
            for(var chunk:forcedChunks)helper.getLevel().setChunkForced(chunk.x,chunk.z,false);}

    }
    private static final class ShieldTarget extends Zombie {
        int attempts,accepted;final List<DamageSource> sources=new ArrayList<>();final List<String> foreignSources=new ArrayList<>();
        final ServerPlayer expectedAttacker;final String expectedWeapon;
        ShieldTarget(GameTestHelper h,ServerPlayer attacker,String weapon){super(EntityType.ZOMBIE,h.getLevel());expectedAttacker=attacker;expectedWeapon=weapon;
            setNoAi(true);setNoGravity(true);setSilent(true);
            // Vanilla Zombie.aiStep checks any nonempty head item before ignition.
            // A pumpkin has no armor or durability and never alters hurt immunity.
            setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.CARVED_PUMPKIN));
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);getAttribute(Attributes.ARMOR).setBaseValue(0);getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(0);setHealth(1000);}
        static String type(DamageSource source){return source.typeHolder().unwrapKey().map(k->k.location().toString()).orElse(source.getMsgId());}
        @Override public boolean hurt(DamageSource source,float amount){
            boolean owned=source instanceof ShotContext.GunDamageSource gun&&source.getEntity()==expectedAttacker
                &&gun.shot().shooterId().equals(expectedAttacker.getUUID())&&gun.shot().weaponId().equals(expectedWeapon);
            if(owned){attempts++;sources.add(source);}
            boolean hit=super.hurt(source,amount);
            if(owned&&hit)accepted++;
            if(!owned){String detail=type(source)+" amount="+amount+" accepted="+hit+" health="+getHealth();foreignSources.add(detail);
                com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.error("[SwordShieldTest] unexpected fixture damage {}",detail);}
            return hit;
        }
    }
    private static Object field(Object owner,String name){try{var f=owner.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(owner);}catch(Exception e){throw new RuntimeException(e);}}
    private static void check(boolean value,String why){if(!value)throw new GameTestAssertException(why);}
    private static void near(float actual,float expected,String why){check(Math.abs(actual-expected)<.0001f,why+": "+actual+" != "+expected);}
}
