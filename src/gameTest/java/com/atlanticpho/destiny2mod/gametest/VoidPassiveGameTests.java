package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.light.*;
import com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.WeaponElement;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_guardian_loadout")
@PrefixGameTestTemplate(false)
public final class VoidPassiveGameTests {
    @GameTest(template="empty",batch="void_passives")
    public static void actualVoidChoicesCoverAllActiveIdentities(GameTestHelper h){
        var element=GuardianElement.VOID;
        for(var kind:GuardianClass.values()){
            var grenades=NativeGrenadeAnimations.options(kind,element);
            check(grenades.size()==7&&grenades==NativeGrenadeAnimations.options(kind,element),"prepared grenade choices");
            long last=0;
            for(var entry:grenades){
                check(entry.inventoryHash()>last&&NativeGrenadeGameplay.profile(entry.inventoryHash()).element()==element,"stable selection order");
                last=entry.inventoryHash();
            }
            var supers=NativeSuperAnimations.options(kind,element);
            check(supers.size()==3,"three supers per class");
            for(var entry:supers)check(NativeSuperGameplay.profile(entry.inventoryHash())!=null
                ||NativeRoamingSupers.profile(entry.inventoryHash())!=null,"super has release");
            var p=player(h,kind,94+kind.ordinal()*3);
            try{
                var offers=IkoraLearning.snapshot(p).getList("entries",net.minecraft.nbt.Tag.TAG_COMPOUND);
                for(var entry:GuardianSkillDefinitions.entries()){
                    if(entry.guardianClass()!=kind||entry.element()!=element)continue;
                    boolean active=!entry.category().equals("aspect")&&!entry.category().equals("fragment");
                    if(!active)continue;
                    var id=IkoraLearning.id(entry);
                    check(offers.stream().map(v->(net.minecraft.nbt.CompoundTag)v).anyMatch(v->v.getString("id").equals(id)
                        &&(v.getBoolean("learned")||v.getBoolean("available"))),"missing active offer "+id);
                }
            }finally{cleanup(p);}
        }
        h.succeed();
    }
    @GameTest(template="empty",batch="void_passives")
    public static void ambushUsesOneCastAndOnlyDamagesAtTheFloor(GameTestHelper h){
        var p=player(h,GuardianClass.HUNTER,122);
        var ground=p.blockPosition().below(6);
        var before=p.serverLevel().getBlockState(ground);
        p.serverLevel().setBlockAndUpdate(ground,Blocks.STONE.defaultBlockState());
        var victim=enemy(p,2);victim.setPos(victim.position().add(0,-5,0));victim.setHealth(2);
        var other=enemy(p,8);p.setHealth(5);
        equip(p,TrappersAmbush.INVENTORY);
        var channel=GuardianActionAuthority.Channel.HUNTER_THROW;
        p.setOnGround(true);GuardianAbilities.request(p,TrappersAmbush.REQUEST);
        check(GuardianActionAuthority.tracking(p,channel)==null&&p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())==0,"no grounded spend");
        p.setOnGround(false);
        GuardianAbilities.request(p,TrappersAmbush.REQUEST);
        var first=GuardianActionAuthority.tracking(p,channel);
        check(first!=null&&first.action()==172&&first.duration()==6,"sourced windup");
        int paid=p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get());
        GuardianAbilities.request(p,TrappersAmbush.REQUEST);
        check(paid>0&&GuardianActionAuthority.tracking(p,channel)==first&&p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==0,"class energy only");
        for(int i=1;i<=29;i++){
            final int tick=i;
            h.runAfterDelay(i,()->{
                try{
                    VoidPassives.tick(new PlayerTickEvent.Post(p));
                    var phase=GuardianActionAuthority.tracking(p,channel);
                    if(tick==7)check(phase!=null&&phase.action()==171&&victim.isAlive()
                        &&GuardianActionIdentity.cast(first.instance())==GuardianActionIdentity.cast(phase.instance()),"same cast in descent");
                    if(tick==12){
                        check(phase!=null&&phase.action()==173&&phase.duration()==18&&!victim.isAlive()&&p.getHealth()>5
                            &&Math.abs(p.getY()-ground.getY()-1)<.01,"floor contact, damage and heal");
                        p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),300);
                        other.hurt(p.damageSources().playerAttack(p),500);
                        check(p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==210,"ambush granted devour");
                    }
                    if(tick==29){
                        check(phase==null&&p.getData(ModAttachmentTypes.ARC_BUSY.get())==0,"recovery retired");
                        h.succeed();
                    }
                }finally{
                    if(tick==29){p.serverLevel().setBlockAndUpdate(ground,before);cleanup(p,victim,other);}
                }
            });
        }
    }
    @GameTest(template="empty",batch="void_passives")
    public static void ambushSwitchCannotLeaveAFlightOrRefund(GameTestHelper h){
        var p=player(h,GuardianClass.HUNTER,136);
        try{
            p.setOnGround(false);
            GuardianAbilities.request(p,TrappersAmbush.REQUEST);
            check(p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())==0,"unowned");
            equip(p,TrappersAmbush.INVENTORY);
            GuardianAbilities.request(p,TrappersAmbush.REQUEST);
            int paid=p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get());
            check(paid>0&&GuardianLoadouts.selectElement(p,GuardianElement.ARC).accepted(),"switch during windup");
            VoidPassives.tick(new PlayerTickEvent.Post(p));
            check(GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW)==null
                &&p.getData(ModAttachmentTypes.ARC_BUSY.get())==0&&p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())==paid,"retirement");
        }finally{cleanup(p);}
        h.succeed();
    }
    @GameTest(template="empty",batch="void_passives")
    public static void bastionBelongsToThePlacedWallAndOnlyPulsesBehindIt(GameTestHelper h){
        var p=player(h,GuardianClass.TITAN,148);
        long hash=NativeTitanBarricadeSources.of(GuardianElement.VOID,false).inventoryHash();
        var origin=BarricadeGeometry.world(new Vec3(0,0,1.1),p.position(),0);
        var contact=NativeBarricadeGeometry.groundContacts(NativeTitanBarricadeSources.geometryKey(hash),origin,0).getFirst();
        var floor=BlockPos.containing(contact).below();
        var before=p.serverLevel().getBlockState(floor);
        try{
            p.setYRot(0);p.setOnGround(true);equip(p,1602994569L);
            NativeClassGameplay.release(p,hash,101);
            check(SourcePerkBridge.overshieldAmount(p)==0,"invalid placement grants nothing");
            p.serverLevel().setBlockAndUpdate(floor,Blocks.STONE.defaultBlockState());
            NativeClassGameplay.release(p,hash,102);
            var walls=p.serverLevel().getEntitiesOfClass(BarricadeEntity.class,p.getBoundingBox().inflate(5),w->p.getUUID().equals(w.owner));
            check(walls.size()==1,"expected one placed wall, got "+walls.size()+" at "+floor+" ground="+p.onGround()+" hash="+hash);
            var wall=walls.getFirst();
            check(SourcePerkBridge.overshieldAmount(p)>0,"shield on placement");
            SourcePerkBridge.clearAbilityOvershield(p,ArmorStat.CLASS);
            wall.tickCount=10;p.setPos(wall.position().add(0,0,2));NativeClassGameplay.tick(new PlayerTickEvent.Post(p));
            check(SourcePerkBridge.overshieldAmount(p)==0,"no frontal pulse");
            wall.tickCount=20;p.setPos(wall.position().add(0,0,-2));NativeClassGameplay.tick(new PlayerTickEvent.Post(p));
            check(SourcePerkBridge.overshieldAmount(p)>0,"rear pulse");
            check(GuardianLoadouts.selectAspect(p,0,0).accepted()&&GuardianLoadouts.selectAspect(p,0,1602994569L).accepted(),"re-equip");
            SourcePerkBridge.clearAbilityOvershield(p,ArmorStat.CLASS);
            wall.tickCount=30;NativeClassGameplay.tick(new PlayerTickEvent.Post(p));
            check(SourcePerkBridge.overshieldAmount(p)==0,"re-equip cannot reactivate an old wall");
        }finally{cleanup(p);p.serverLevel().setBlockAndUpdate(floor,before);}
        h.succeed();
    }
    @GameTest(template="empty",batch="void_passives")
    public static void siphonConsumesOnePrimedHitAndCountsOnlyFrontTargets(GameTestHelper h){
        var p=player(h,GuardianClass.WARLOCK,162);p.setYRot(0);p.setXRot(0);
        var back=enemy(p,-4);var front=enemy(p,1);var second=enemy(p,-1);
        front.setPos(front.position().add(0,0,4));second.setPos(second.position().add(0,0,4));
        try{
            equip(p,VoidPassives.SIPHON);
            SkillElementCombat.hurt(p,back,ArmorStat.MELEE,GuardianElement.VOID,1,p);
            check(!VoidPassives.siphonReady(p),"non-projectile cannot prime");
            back.invulnerableTime=0;
            var profile=NativeMeleeGameplay.profile(2299867342L);
            NativeMeleeGameplay.spend(p,profile);NativeMeleeGameplay.spend(p,profile);
            NativeMeleeGameplay.release(p,profile.inventoryHash(),444);
            var orb=p.serverLevel().getEntitiesOfClass(GuardianSkillProjectileEntity.class,p.getBoundingBox().inflate(4),e->e.getOwner()==p).getFirst();
            check(SkillElementCombat.hurt(p,back,ArmorStat.MELEE,GuardianElement.VOID,3,orb)&&VoidPassives.siphonReady(p),"accepted pocket hit");
            orb.discard();back.invulnerableTime=0;
            float hp=back.getHealth();
            p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),300);
            GuardianAbilities.request(p,2);
            check(!VoidPassives.siphonReady(p)&&back.getHealth()==hp&&front.getHealth()<front.getMaxHealth()
                &&second.getHealth()<second.getMaxHealth(),"frontal targets only");
            check(p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())==180&&SourcePerkBridge.overshieldAmount(p)>0
                &&NativeMeleeGameplay.charges(p,profile)==0,"two rewards without another charge");
            GuardianAbilities.request(p,2);
            check(p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())==180,"cannot repeat");
        }finally{cleanup(p,back,front,second);}
        h.succeed();
    }
    @GameTest(template="empty",batch="void_passives")
    public static void reprisalAndVigilanceUseDifferentConditions(GameTestHelper h){
        var p=player(h,GuardianClass.TITAN,174);var a=enemy(p,2);var b=enemy(p,4);var c=enemy(p,6);
        try{
            equip(p,1602994569L,2272984669L,3854948621L);
            p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),0);
            p.setData(ModAttachmentTypes.PLAYER_SHIELD.get(),3f);
            a.hurt(p.damageSources().playerAttack(p),500);
            check(p.getData(ModAttachmentTypes.SUPER_CHARGE.get())==120&&SourcePerkBridge.overshieldAmount(p)==0,"three nearby combatants, intact shield");
            p.setData(ModAttachmentTypes.PLAYER_SHIELD.get(),0f);
            b.hurt(p.damageSources().playerAttack(p),500);
            check(p.getData(ModAttachmentTypes.SUPER_CHARGE.get())==120&&SourcePerkBridge.overshieldAmount(p)>0,"two nearby combatants, broken shield");
            check(GuardianLoadouts.selectElement(p,GuardianElement.ARC).accepted()
                &&GuardianLoadouts.selectElement(p,GuardianElement.VOID).accepted()&&SourcePerkBridge.overshieldAmount(p)==0,"no shield revival");
        }finally{cleanup(p,a,b,c);}
        h.succeed();
    }
    @GameTest(template="empty",batch="void_passives")
    public static void leechingAndPersistenceCombineStatsAndRespectBuffOwnership(GameTestHelper h){
        var p=player(h,GuardianClass.HUNTER,186);var a=enemy(p,2);var b=enemy(p,4);
        try{
            equip(p,187655373L,2272984670L,2272984671L);
            check(ArmorEffects.value(p,ArmorStat.HEALTH)==0,"stat deltas combined before clamp");
            SkillElementCombat.hurt(p,a,ArmorStat.GRENADE,GuardianElement.VOID,500,null);
            check(!p.hasEffect(MobEffects.REGENERATION),"no grenade leech");
            b.hurt(p.damageSources().playerAttack(p),500);
            check(p.hasEffect(MobEffects.REGENERATION),"melee leech");
            ArcClassAbilities.dodge(p,1,0);
            var effect=p.getEffect(MobEffects.INVISIBILITY);
            check(effect!=null&&effect.getDuration()==150,"extended dodge");
            ArcClassAbilities.cancel(p);
            check(GuardianLoadouts.selectFragment(p,2272984671L,false).accepted(),"remove persistence");
            check(effect.getDuration()==150&&VoidPassives.buffTicks(p,100)==100
                &&ArmorEffects.value(p,ArmorStat.HEALTH)==10,"active duration retained, next grant normal");
        }finally{cleanup(p,a,b);}
        h.succeed();
    }
    private static void shot(ServerPlayer p,Mob target,WeaponElement element){
        var stack=new ItemStack(Items.STONE);
        stack.set(ModDataComponents.WEAPON_ELEMENT.get(),element);
        var shot=new ShotContext(p.getUUID(),"void_test",stack,1,0);
        var damage=new ShotContext.GunDamageSource(p.damageSources().playerAttack(p),shot,false);
        check(damage.element()==element&&target.hurt(damage,2),"accepted shot "+element);
    }
    @GameTest(template="empty",batch="void_passives")
    public static void harvestAndStarvationArePickupBound(GameTestHelper h){
        var p=player(h,GuardianClass.HUNTER,202);var victim=enemy(p,3);var next=enemy(p,6);
        try{
            equip(p,187655373L,2661180601L,2661180603L);
            SkillElementCombat.weakenGrenade(p,victim,100);
            SkillElementCombat.hurt(p,victim,ArmorStat.SUPER,GuardianElement.VOID,500,null);
            var drops=p.level().getEntitiesOfClass(OrbOfPower.class,p.getBoundingBox().inflate(8),e->p.getUUID().equals(e.creator()));
            check(drops.size()==2,"one orb and one breach on a weakened kill");
            var orb=drops.stream().filter(x->!x.breach()).findFirst().orElseThrow();
            var breach=drops.stream().filter(OrbOfPower::breach).findFirst().orElseThrow();
            check(!orb.tryCollect(p)&&!breach.tryCollect(p),"no distant reward");
            p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
            p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),300);
            for(int i=0;i<OrbRules.PICKUP_DELAY;i++){orb.tick();breach.tick();}
            p.setPos(orb.position());
            check(orb.tryCollect(p)&&!orb.tryCollect(p),"self pickup at full charge, once only");
            p.setHealth(2);p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),300);
            next.hurt(p.damageSources().playerAttack(p),500);
            check(p.getHealth()>2&&p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==210,"orb activated devour");
            check(breach.tryCollect(p)&&breach.isRemoved()&&!breach.tryCollect(p)
                &&p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())==200,"breach pays only class energy once");
            orb.discard();
        }finally{cleanup(p,victim,next);}
        h.succeed();
    }
    @GameTest(template="empty",batch="void_passives")
    public static void volatileRoundsNeedGrenadeKillAndVoidShot(GameTestHelper h){
        var p=player(h,GuardianClass.WARLOCK,214);var a=enemy(p,2);var b=enemy(p,4);var c=enemy(p,7);var d=enemy(p,10);
        try{
            equip(p,VoidPassives.SIPHON,2661180600L);
            check(ArmorEffects.value(p,ArmorStat.MELEE)==10,"instability melee stat");
            SkillElementCombat.hurt(p,a,ArmorStat.GRENADE,GuardianElement.VOID,500,null);
            shot(p,b,WeaponElement.SOLAR);shot(p,c,WeaponElement.VOID);
            check(!SkillElementCombat.volatileMarked(b)&&SkillElementCombat.volatileMarked(c),"snapshot element");
            check(GuardianLoadouts.selectFragment(p,2661180600L,false).accepted()
                &&GuardianLoadouts.selectFragment(p,2661180600L,true).accepted(),"replace fragment");
            shot(p,d,WeaponElement.VOID);
            check(!SkillElementCombat.volatileMarked(d),"no stale rounds");
            GuardianLoadouts.selectElement(p,GuardianElement.ARC);
            check(!SkillElementCombat.volatileMarked(c),"retire mark");
        }finally{cleanup(p,a,b,c,d);}
        h.succeed();
    }
    @GameTest(template="empty",batch="void_passives")
    public static void stylishRequiresDebuffedKillAndConsumesOnlyOneMelee(GameTestHelper h){
        var p=player(h,GuardianClass.HUNTER,225);var a=enemy(p,2);var b=enemy(p,6);var c=enemy(p,9);
        try{
            double speed=p.getAttributeValue(Attributes.SNEAKING_SPEED);
            equip(p,187655374L,VoidKeywords.DILATION);
            check(p.getAttributeValue(Attributes.SNEAKING_SPEED)>speed&&ArmorEffects.value(p,ArmorStat.WEAPONS)==10
                &&ArmorEffects.value(p,ArmorStat.SUPER)==10,"dilation");
            SkillElementCombat.volatileMark(p,a,100,ArmorStat.MELEE);
            a.hurt(p.damageSources().playerAttack(p),500);
            check(p.hasEffect(VoidStatusEffects.SIGHT)&&p.hasEffect(MobEffects.INVISIBILITY),"volatile lethal hit grants sight");
            b.hurt(p.damageSources().playerAttack(p),2);c.hurt(p.damageSources().playerAttack(p),2);
            check(SkillElementCombat.abilityWeakened(b)&&!SkillElementCombat.abilityWeakened(c)&&!p.hasEffect(VoidStatusEffects.SIGHT),"one weaken");
            GuardianLoadouts.selectElement(p,GuardianElement.ARC);
            check(p.getAttributeValue(Attributes.SNEAKING_SPEED)==speed&&!p.hasEffect(MobEffects.INVISIBILITY),"owned effects retired");
        }finally{cleanup(p,a,b,c);}
        h.succeed();
    }
    @GameTest(template="empty",batch="void_passives")
    public static void suppressionAndHarvestShareOneBreach(GameTestHelper h){
        var p=player(h,GuardianClass.TITAN,237);var victim=enemy(p,3);
        try{
            equip(p,1602994570L,2272984657L,2661180601L);
            SourcePerkBridge.suppress(p,victim,ArmorStat.GRENADE);
            check(ArmorEffects.value(p,ArmorStat.GRENADE)==10&&ArmorEffects.value(p,ArmorStat.WEAPONS)==30,"suppression buff");
            SkillElementCombat.weakenGrenade(p,victim,100);
            victim.hurt(p.damageSources().playerAttack(p),500);
            var drops=p.level().getEntitiesOfClass(OrbOfPower.class,p.getBoundingBox().inflate(6),e->p.getUUID().equals(e.creator()));
            check(drops.size()==2&&drops.stream().filter(OrbOfPower::breach).count()==1,"no duplicate breach");
            drops.forEach(OrbOfPower::discard);
            GuardianLoadouts.selectFragment(p,2272984657L,false);
            check(ArmorEffects.value(p,ArmorStat.WEAPONS)==0,"temporary buff retired");
        }finally{cleanup(p,victim);}
        h.succeed();
    }
    @GameTest(template="empty",batch="void_passives")
    public static void bulwarkRequiresShieldForReachDamageAndEnergy(GameTestHelper h){
        var p=player(h,GuardianClass.TITAN,249);var a=enemy(p,2);var b=enemy(p,4);
        try{
            equip(p,1602994570L);
            double reach=p.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE);
            SourcePerkBridge.addAbilityOvershield(p,ArmorStat.MELEE,10,100);
            VoidPassives.tick(new PlayerTickEvent.Post(p));
            check(p.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE)>reach,"reach");
            float shield=SourcePerkBridge.overshieldAmount(p);
            p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),300);p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),300);
            a.hurt(p.damageSources().playerAttack(p),4);b.hurt(p.damageSources().playerAttack(p),500);
            check(a.getMaxHealth()-a.getHealth()>4&&SourcePerkBridge.overshieldAmount(p)>shield,"melee bonus");
            check(p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==240&&p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==240,"both energies");
            SourcePerkBridge.clearAbilityOvershield(p,ArmorStat.MELEE);
            VoidPassives.tick(new PlayerTickEvent.Post(p));
            check(p.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE)==reach,"no stale reach");
        }finally{cleanup(p,a,b);}
        h.succeed();
    }
    @GameTest(template="empty",batch="void_passives")
    public static void voidSoulNeedsRiftAndShotAndRetiresWithRift(GameTestHelper h){
        var p=player(h,GuardianClass.WARLOCK,262);var target=enemy(p,4);var nearby=enemy(p,6);
        try{
            equip(p,2321824287L);
            p.setOnGround(true);NativeClassGameplay.release(p,2209081649L,517);
            p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),300);
            p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),300);
            NativeClassGameplay.tick(new PlayerTickEvent.Post(p));
            check(!SkillElementCombat.abilityWeakened(target),"waiting for a weapon hit");
            shot(p,target,WeaponElement.SOLAR);
            for(int i=0;i<6;i++)NativeClassGameplay.tick(new PlayerTickEvent.Post(p));
            check(SkillElementCombat.abilityWeakened(nearby)&&SourcePerkBridge.suppressed(nearby)
                &&p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())<300,"drain and healing rift energy");
            nearby.invulnerableTime=0;nearby.hurt(p.damageSources().playerAttack(p),500);
            check(p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())==220,"class refund on drained kill");
            NativeClassGameplay.release(p,2209081648L,518);
            check(!SkillElementCombat.abilityWeakened(target)&&!SourcePerkBridge.suppressed(target),"recast removes previous drain");
            p.setHealth(5);target.invulnerableTime=0;shot(p,target,WeaponElement.VOID);
            for(int i=0;i<6;i++)NativeClassGameplay.tick(new PlayerTickEvent.Post(p));
            check(p.getHealth()>5,"empowering rift heals");
        }finally{cleanup(p,target,nearby);}
        h.succeed();
    }
    @GameTest(template="empty",batch="void_passives")
    public static void sentinelHasOneBonusThrowPerPaidCast(GameTestHelper h){
        var p=player(h,GuardianClass.TITAN,278);
        try{
            equip(p,1602994570L);
            long hash=4260353952L;
            var options=NativeSuperAnimations.options(GuardianClass.TITAN,GuardianElement.VOID);
            for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==hash)NativeSuperAnimations.select(p,i);
            p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
            var profile=NativeRoamingSupers.profile(hash);
            NativeRoamingSupers.spend(p,profile);NativeRoamingSupers.release(p,hash,719);
            check(NativeRoamingSupers.owns(p),"paid sentinel");
            int before=NativeRoamingSupers.trackingState(p).remainingTicks();
            GuardianAbilities.request(p,1);GuardianAbilities.request(p,1);
            var thrown=p.serverLevel().getEntitiesOfClass(GuardianSkillProjectileEntity.class,p.getBoundingBox().inflate(4),e->e.getOwner()==p);
            check(thrown.size()==profile.projectiles()&&NativeRoamingSupers.trackingState(p).remainingTicks()==before,"one free shield, repeated input rejected");
            thrown.forEach(Entity::discard);
        }finally{cleanup(p);}
        h.succeed();
    }
    private static void check(boolean ok,String why){if(!ok)throw new GameTestAssertException(why);}
    @GameTest(template="empty",batch="void_fourth")
    public static void explicitFinisherAndVolatileBreach(GameTestHelper h){
        var p=player(h,GuardianClass.HUNTER,39);
        var victim=enemy(p,2);var other=enemy(p,5);var plain=enemy(p,-2);
        try{
            equip(p,187655373L,2661180602L,3854948620L);
            check(ArmorEffects.value(p,ArmorStat.CLASS)==10,"obscurity class stat");
            victim.setTarget(p);other.setTarget(p);p.setYRot(-90);
            plain.hurt(p.damageSources().playerAttack(p),500);
            GuardianAbilities.request(p,VoidFinisher.REQUEST);
            check(!p.hasEffect(MobEffects.INVISIBILITY)&&victim.getHealth()==100,"ordinary kill and healthy target excluded");
            victim.setHealth(4);
            GuardianAbilities.request(p,VoidFinisher.REQUEST);
            check(!victim.isAlive()&&p.hasEffect(MobEffects.INVISIBILITY)&&!p.hasEffect(VoidStatusEffects.SIGHT),"finisher invisibility only");
            check(other.getHealth()<100&&SkillElementCombat.volatileMarked(other),"finisher explosion marks survivor");
            other.invulnerableTime=0;other.hurt(p.damageSources().playerAttack(p),500);
            var drops=p.level().getEntitiesOfClass(OrbOfPower.class,p.getBoundingBox().inflate(9),e->p.getUUID().equals(e.creator())&&e.breach());
            check(drops.size()==1,"volatile kill yields one breach");
            drops.forEach(Entity::discard);
            check(GuardianLoadouts.selectFragment(p,2661180602L,false).accepted(),"no stale action lock after finisher");
            check(!p.hasEffect(MobEffects.INVISIBILITY),"remove only the owning fragment effect");
        }finally{cleanup(p,victim,other,plain);}
        h.succeed();
    }
    @GameTest(template="empty",batch="void_fourth")
    public static void prowlMarksOnlyOneAndRewardsCloudEntry(GameTestHelper h){
        var p=player(h,GuardianClass.HUNTER,73);
        var priority=enemy(p,2);var other=enemy(p,4);var far=enemy(p,8);
        try{
            equip(p,187655375L);priority.setTarget(p);other.setTarget(p);far.setTarget(p);
            p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),300);
            p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),400);
            VoidPassives.tick(new PlayerTickEvent.Post(p));
            far.hurt(p.damageSources().playerAttack(p),500);
            check(!p.hasEffect(VoidStatusEffects.PROWL),"unmarked kill");
            priority.hurt(p.damageSources().playerAttack(p),500);
            check(p.hasEffect(VoidStatusEffects.PROWL)&&p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==200
                &&p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())==300,"priority grants energy and handling");
            VoidPassives.tick(new PlayerTickEvent.Post(p));
            check(p.hasEffect(MobEffects.INVISIBILITY),"entered cloud");
        }finally{cleanup(p,priority,other,far);}
        h.succeed();
    }
    private static NativeGrenadeGameplay.Profile voidGrenade(ServerPlayer p,long hash){
        var kind=GuardianLoadouts.current(p).guardianClass();
        if(!IkoraLearning.learned(p,kind,GuardianElement.VOID,"grenade",hash))learn(p,"grenade",hash);
        var options=NativeGrenadeAnimations.options(kind,GuardianElement.VOID);
        for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==hash)NativeGrenadeAnimations.select(p,i);
        return NativeGrenadeGameplay.profile(hash);
    }
    @GameTest(template="empty",batch="void_fourth")
    public static void extraChargeAndNoSwapRefill(GameTestHelper h){
        var p=player(h,GuardianClass.WARLOCK,105);
        try{
            equip(p,2321824285L);
            var profile=voidGrenade(p,1016030582L);
            NativeGrenadeGameplay.spend(p,profile);
            check(NativeGrenadeGameplay.ready(p,profile),"second grenade available");
            check(GuardianLoadouts.selectAspect(p,0,0).accepted(),"remove Chaos");
            check(p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==profile.cooldownTicks(),"unpaid reserve retained");
            GuardianLoadouts.selectAspect(p,0,2321824285L);
            check(!NativeGrenadeGameplay.ready(p,profile),"no free swap charge");
        }finally{cleanup(p);}
        h.succeed();
    }
    @GameTest(template="empty",batch="void_fourth")
    public static void shieldReleasesOnceInFront(GameTestHelper h){
        var p=player(h,GuardianClass.TITAN,135);var front=enemy(p,3);var rear=enemy(p,-3);
        equip(p,1602994571L);voidGrenade(p,1016030582L);p.setYRot(-90);
        GuardianAbilities.request(p,VoidGrenadeCharge.START);
        GuardianAbilities.request(p,VoidGrenadeCharge.CANCEL);
        GuardianAbilities.request(p,VoidGrenadeCharge.RELEASE);
        check(p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==0&&front.getHealth()==100,"cancel before arming");
        GuardianAbilities.request(p,VoidGrenadeCharge.START);
        h.runAfterDelay(10,()->{
            try{
                VoidPassives.tick(new PlayerTickEvent.Post(p));
                check(SourcePerkBridge.overshieldAmount(p)>0&&p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())>0,"shield paid");
                GuardianAbilities.request(p,VoidGrenadeCharge.RELEASE);
                check(front.getHealth()<100&&front.hasEffect(MobEffects.BLINDNESS)&&rear.getHealth()==100,"front wave only");
                float after=front.getHealth();front.invulnerableTime=0;
                GuardianAbilities.request(p,VoidGrenadeCharge.RELEASE);
                check(front.getHealth()==after,"release once");
            }finally{cleanup(p,front,rear);}
            h.succeed();
        });
    }
    @GameTest(template="empty",batch="void_fourth")
    public static void chaosBlastUsesRealCastAndReducedCost(GameTestHelper h){
        var p=player(h,GuardianClass.WARLOCK,168);var front=enemy(p,4);var rear=enemy(p,-4);
        equip(p,2321824285L);var profile=voidGrenade(p,1547656727L);p.setYRot(-90);
        GuardianAbilities.request(p,VoidGrenadeCharge.START);
        h.runAfterDelay(22,()->{
            GuardianAbilities.request(p,VoidGrenadeCharge.RELEASE);
            check(p.getData(ModAttachmentTypes.ARC_BUSY.get())>0&&front.getHealth()==100,"accepted real cast before release");
            h.runAfterDelay(profile.releaseTick(),()->{
                try{
                    NativeMeleeAnimations.tick(new PlayerTickEvent.Post(p));
                    check(front.getHealth()<100&&rear.getHealth()==100,"charged directional blast");
                    NativeGrenadeGameplay.spend(p,profile);
                    check(p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==profile.cooldownTicks()*3/4,"reduced first charge cost");
                }finally{cleanup(p,front,rear);}
                h.succeed();
            });
        });
    }
    @GameTest(template="empty",batch="void_fourth")
    public static void chargedAxionEmitsTwoDistinctWaves(GameTestHelper h){
        var p=player(h,GuardianClass.WARLOCK,212);
        equip(p,2321824285L);var profile=voidGrenade(p,3232422679L);
        GuardianAbilities.request(p,VoidGrenadeCharge.START);
        h.runAfterDelay(21,()->{
            GuardianAbilities.request(p,VoidGrenadeCharge.RELEASE);
            h.runAfterDelay(profile.releaseTick(),()->{
                NativeMeleeAnimations.tick(new PlayerTickEvent.Post(p));
                var parent=projectiles(p).getFirst();
                check(parent.overcharged()&&NativeGrenadeGameplay.impact(parent,null,p.position().add(2,1,0)),"charged contact");
                parent.discard();
                NativeGrenadeGameplay.tick(new ServerTickEvent.Post(()->true,p.server));
                var first=projectiles(p);
                check(first.size()==3&&first.stream().allMatch(e->e.payload().trackingRadius()==12),"first enhanced wave");
                first.forEach(Entity::discard);
                h.runAfterDelay(11,()->{
                    try{
                        var second=projectiles(p);
                        check(second.size()==3&&second.stream().allMatch(e->e.castIdentity()==parent.castIdentity()),"second wave owned by same throw");
                        second.forEach(Entity::discard);
                    }finally{cleanup(p);}
                    h.succeed();
                });
            });
        });
    }
    private static java.util.List<GuardianSkillProjectileEntity> projectiles(ServerPlayer p){
        return p.serverLevel().getEntitiesOfClass(GuardianSkillProjectileEntity.class,p.getBoundingBox().inflate(12),e->e.isAlive()&&e.getOwner()==p);
    }
    private static ServerPlayer player(GameTestHelper h,GuardianClass kind,int height){
        var p=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"VoidTest"+height)){
            @Override public boolean hasDisconnected(){return false;}
        };
        p.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,height,2))));
        p.setNoGravity(true);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),kind);
        check(GuardianLoadouts.selectElement(p,GuardianElement.VOID).accepted(),"select Void");
        PlayerWallet.setGlimmer(p,12000);
        return p;
    }
    private static void learn(ServerPlayer p,String category,long hash){
        var entry=GuardianSkillDefinitions.find(GuardianLoadouts.current(p).guardianClass(),GuardianElement.VOID,category,hash).orElseThrow();
        int before=PlayerWallet.glimmer(p);
        check(IkoraLearning.learn(p,IkoraLearning.id(entry)).accepted(),"learn "+hash);
        check(PlayerWallet.glimmer(p)==before-IkoraLearning.price(category),"correct price "+hash);
    }
    private static void equip(ServerPlayer p,long aspect,long... fragments){
        check(!GuardianLoadouts.selectAspect(p,0,aspect).accepted(),"unlearned aspect rejected");
        learn(p,"aspect",aspect);
        check(GuardianLoadouts.selectAspect(p,0,aspect).accepted(),"equip "+aspect);
        for(long hash:fragments){
            learn(p,"fragment",hash);
            check(GuardianLoadouts.selectFragment(p,hash,true).accepted(),"equip "+hash);
        }
    }
    private static Mob enemy(ServerPlayer p,double offset){
        var m=EntityType.IRON_GOLEM.create(p.serverLevel());
        m.setNoGravity(true);m.setNoAi(true);m.setPos(p.position().add(offset,0,0));
        p.serverLevel().addFreshEntity(m);return m;
    }
    private static void cleanup(ServerPlayer p,Mob... targets){
        GuardianAbilities.cancel(p);p.discard();for(var target:targets)target.discard();
    }
    @GameTest(template="empty",batch="void_passives")
    public static void stepRequiresAcceptedDodgeAndPreservesPotions(GameTestHelper h){
        var p=player(h,GuardianClass.HUNTER,32);
        try{
            equip(p,187655373L);
            p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),5);
            ArcClassAbilities.dodge(p,1,0);
            check(!p.hasEffect(MobEffects.INVISIBILITY),"rejected dodge");
            p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),0);
            ArcClassAbilities.dodge(p,1,0);
            check(p.hasEffect(MobEffects.INVISIBILITY),"accepted dodge");
            GuardianLoadouts.selectElement(p,GuardianElement.ARC);
            check(!p.hasEffect(MobEffects.INVISIBILITY),"branch retires step");
            GuardianLoadouts.selectElement(p,GuardianElement.VOID);
            p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY,400));
            p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),0);
            ArcClassAbilities.dodge(p,1,0);
            GuardianAbilities.cancel(p);
            check(p.getEffect(MobEffects.INVISIBILITY).getDuration()==400,"unrelated invisibility preserved");
        }finally{cleanup(p);}
        h.succeed();
    }
    @GameTest(template="empty",batch="void_passives")
    public static void volatileDetonatesOnceAndWeakeningRetires(GameTestHelper h){
        var p=player(h,GuardianClass.TITAN,44);var mob=enemy(p,3);var other=enemy(p,5);
        try{
            equip(p,1602994568L,2272984668L);
            p.setHealth(5);
            check(SkillElementCombat.hurt(p,mob,ArmorStat.GRENADE,GuardianElement.VOID,2,null),"grenade");
            check(SkillElementCombat.volatileMarked(mob)&&SkillElementCombat.grenadeWeakened(mob),"two owned statuses");
            check(other.getHealth()==other.getMaxHealth(),"no instant detonation");
            mob.invulnerableTime=0;
            float before=mob.getHealth();
            check(mob.hurt(p.damageSources().playerAttack(p),4),"second hit");
            check(before-mob.getHealth()>4,"weakening increased damage");
            check(p.getHealth()>5&&!SkillElementCombat.volatileMarked(mob),"one heal and consumed mark");
            check(other.getHealth()<other.getMaxHealth()&&SkillElementCombat.volatileMarked(other),"splash propagated");
            GuardianLoadouts.selectElement(p,GuardianElement.ARC);
            check(!SkillElementCombat.grenadeWeakened(mob)&&!SkillElementCombat.volatileMarked(other),"owner retirement");
        }finally{cleanup(p,mob,other);}
        h.succeed();
    }
    @GameTest(template="empty",batch="void_passives")
    public static void devourNeedsVoidKillAndRetiresWhenUnequipped(GameTestHelper h){
        var p=player(h,GuardianClass.WARLOCK,56);var first=enemy(p,3);var second=enemy(p,6);var third=enemy(p,9);var last=enemy(p,12);
        try{
            equip(p,2321824284L);
            p.setHealth(4);p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),500);
            first.hurt(p.damageSources().playerAttack(p),500);
            check(!first.isAlive()&&p.getHealth()==4,"ordinary kill cannot activate");
            SkillElementCombat.hurt(p,second,ArmorStat.MELEE,GuardianElement.VOID,500,null);
            check(p.getHealth()==p.getMaxHealth()&&p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==350,"activate");
            p.setHealth(4);third.hurt(p.damageSources().playerAttack(p),500);
            check(p.getHealth()==p.getMaxHealth()&&p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==200,"refresh");
            check(GuardianLoadouts.selectAspect(p,0,0).accepted()&&GuardianLoadouts.selectAspect(p,0,2321824284L).accepted(),"re-equip");
            p.setHealth(4);last.hurt(p.damageSources().playerAttack(p),500);
            check(p.getHealth()==4,"old session gone");
        }finally{cleanup(p,first,second,third,last);}
        h.succeed();
    }
    @GameTest(template="empty",batch="void_passives")
    public static void provisionCreditsReserveAndRemnantsExtendsSeekers(GameTestHelper h){
        var p=player(h,GuardianClass.WARLOCK,68);var target=enemy(p,4);
        try{
            equip(p,2321824284L,2272984664L,2272984666L);
            check(ArmorEffects.value(p,ArmorStat.GRENADE)==10,"fragment stat");
            var melee=NativeMeleeGameplay.profile(2299867342L);
            NativeMeleeGameplay.spend(p,melee);
            check(NativeMeleeGameplay.charges(p,melee)==1,"reserve");
            SkillElementCombat.hurt(p,target,ArmorStat.GRENADE,GuardianElement.VOID,2,null);
            NativeMeleeGameplay.spend(p,melee);
            check(p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==melee.cooldownTicks()-60,"reserve credited exactly once");
            long hash=3232422679L;learn(p,"grenade",hash);
            var options=NativeGrenadeAnimations.options(GuardianClass.WARLOCK,GuardianElement.VOID);
            for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==hash)NativeGrenadeAnimations.select(p,i);
            NativeGrenadeGameplay.release(p,hash,777);
            var parent=p.serverLevel().getEntitiesOfClass(GuardianSkillProjectileEntity.class,p.getBoundingBox().inflate(6),e->e.getOwner()==p).getFirst();
            check(NativeGrenadeGameplay.impact(parent,null,p.position().add(1,1,0)),"impact");parent.discard();
            NativeGrenadeGameplay.tick(new ServerTickEvent.Post(()->true,p.server));
            var children=p.serverLevel().getEntitiesOfClass(GuardianSkillProjectileEntity.class,p.getBoundingBox().inflate(6),e->e.getOwner()==p&&e.isDerivedProjectile());
            check(children.size()==3&&children.stream().allMatch(e->e.payload().lifetimeTicks()==120),"longer seeker lifetime");
        }finally{cleanup(p,target);}
        h.succeed();
    }
    @GameTest(template="empty",batch="void_passives")
    public static void exchangeAndExpulsionUseDifferentKillPredicates(GameTestHelper h){
        var p=player(h,GuardianClass.HUNTER,80);var first=enemy(p,2);var second=enemy(p,5);var near=enemy(p,7);
        try{
            equip(p,187655373L,2272984667L,2272984665L);
            p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),500);
            first.hurt(p.damageSources().playerAttack(p),500);
            check(p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==410&&second.getHealth()==second.getMaxHealth(),"ordinary melee");
            SkillElementCombat.hurt(p,second,ArmorStat.MELEE,GuardianElement.VOID,500,null);
            check(p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==320&&near.getHealth()<near.getMaxHealth(),"Void melee");
        }finally{cleanup(p,first,second,near);}
        h.succeed();
    }
}
