package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import java.util.*;
import static com.atlanticpho.destiny2mod.ability.SolarPassives.*;

/** Diagnostic inputs only for the isolated SolarCommonClientSmoke world. */
public final class SolarPassiveProbe {
    public static int dodgeCase=-1;
    private static void hit(ServerPlayer p,Mob target,ArmorStat stat){
        target.invulnerableTime=0;target.setHealth(1);
        SkillElementCombat.hurt(p,target,stat,GuardianElement.SOLAR,10,p);
    }
    private static void gun(ServerPlayer p,Mob target){
        var item=new ItemStack(ModRegistry.SWEET_BUSINESS_GUN.get());
        item.set(ModDataComponents.WEAPON_ELEMENT.get(),WeaponElement.SOLAR);
        var shot=new ShotContext(p.getUUID(),"solar-probe",item,1,0);
        target.setHealth(1);
        target.hurt(shot.damageSource(p.damageSources().playerAttack(p),false),8);
    }
    private static void grenade(ServerPlayer p,int ticks){p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),ticks);}
    public static void input(ServerPlayer p,long id,int tick,List<Mob> targets){
        var t=targets.getFirst();var other=targets.get(1);var a=state(p).actions;
        boolean extended=Boolean.getBoolean("destiny2mod.solarExtended");
        if(Boolean.getBoolean("destiny2mod.solarMaxStacks")){
            if(tick==24&&(id==ROARING||id==TEMPERING)){
                for(int n=0;n<2;n++){
                    var mob=EntityType.ZOMBIE.create(p.serverLevel());mob.setNoAi(true);
                    mob.setPos(p.position().add(4,0,1));p.level().addFreshEntity(mob);
                    if(id==ROARING)hit(p,mob,ArmorStat.GRENADE);else gun(p,mob);
                }
            }
            if(id==MARK&&tick>=26&&tick<36){
                if(tick==26)p.setHealth(8);
                var item=new ItemStack(ModRegistry.SWEET_BUSINESS_GUN.get());
                item.set(ModDataComponents.WEAPON_ELEMENT.get(),WeaponElement.SOLAR);
                var shot=new ShotContext(p.getUUID(),"solar-probe",item,1,0);
                t.invulnerableTime=0;
                t.hurt(shot.damageSource(p.damageSources().playerAttack(p),true),1);
            }
            if(id==MARK&&tick==38)gun(p,other);
        }
        if(extended&&id==CRACK){
            var op=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p);
            boolean reacquire=Boolean.getBoolean("destiny2mod.solarReacquire");
            if(Boolean.getBoolean("destiny2mod.solarMarks")&&(tick==16||tick==30||tick==42||reacquire&&(tick==55||tick==58))){
                var target=targets.get(tick==16?0:tick==30?1:2);
                var aim=target.getBoundingBox().getCenter().subtract(p.getEyePosition());
                float yaw=(float)Math.toDegrees(Math.atan2(-aim.x,aim.z));
                float pitch=(float)-Math.toDegrees(Math.atan2(aim.y,aim.horizontalDistance()));
                p.teleportTo(p.serverLevel(),p.getX(),p.getY(),p.getZ(),yaw,pitch);
            }
            if(tick==16&&dodgeCase!=16)op.aim(true);
            if(reacquire){
                if(tick==55)op.aim(true);
                if(tick==62){
                    op.aim(false);
                    System.out.println("[MarkGate] quick reacquire marks="+a.marks.size());
                }
            }
            if(tick==54&&Boolean.getBoolean("destiny2mod.solarMarks")){
                p.setHealth(8);
                System.out.println("[HunterCheck] before="+p.getHealth()+" marks="+a.marks.size()
                    +" ids="+a.marks.stream().map(Mob::getId).toList()+" targets="+targets.stream().map(Mob::getId).toList());
            }
            if(tick==54){System.out.println("[SolarProbe] ADS="+op.getSynAimingProgress()+" acquired="+a.marks.size());
                op.aim(false);
                if(dodgeCase<0)GuardianAbilities.request(p,0);
                else{
                    int d=dodgeCase%4;
                    if(dodgeCase%8>=4){
                        p.teleportTo(p.serverLevel(),p.getX(),p.getY()+1.25,p.getZ(),p.getYRot(),p.getXRot());
                        p.setOnGround(false);
                    }
                    boolean support=p.onGround();
                    ArcClassAbilities.dodge(p,d==0?1:d==1?-1:0,d==2?1:d==3?-1:0);
                    System.out.println("[DodgeCase] "+dodgeCase+" support="+support+" option="+ArcClassAbilities.choice(p,"class"));
                }
                System.out.println("[HunterCheck] after="+p.getHealth()+" marks="+a.marks.size()+" hp="+targets.stream().map(m->m.getHealth()).toList());}
        }
        if(extended&&id==CRACK&&tick==88){
            System.out.println("[SolarProbe] post ADS marks="+a.marks.size()+" damage="+(100-t.getHealth()));
        }
        boolean staged=Boolean.getBoolean("destiny2mod.solarHunterStaged");
        if(staged&&id==GAMBLE&&tick==42){
            // Keep the first trajectory clear of the collision targets for a shot in flight.
            if(Boolean.getBoolean("destiny2mod.solarBothThrows"))
                p.teleportTo(p.serverLevel(),30.5,282,.5,85,-14);
            GuardianAbilities.request(p,1);
        }
        if(staged&&id==GAMBLE&&tick==88&&Boolean.getBoolean("destiny2mod.solarBothThrows")){
            p.teleportTo(p.serverLevel(),30.5,282,.5,0,3);
            GuardianAbilities.request(p,1);
        }
        if(extended&&id==GAMBLE&&tick==(staged?46:20)&&!Boolean.getBoolean("destiny2mod.solarBranches")){
            var list=p.level().getEntitiesOfClass(com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity.class,
                p.getBoundingBox().inflate(12),x->x.getOwner()==p&&x.inventoryHash()==GAMBLE);
            System.out.println("[SolarProbe] shootable="+list.size());
            for(var x:list)System.out.println("[SolarProbe] airborne="+x.position()+" detonation="+x.shootGamble(p)+" duplicate="+x.shootGamble(p));
        }
        if(extended&&id==DASH){
            if(tick==16)GuardianAbilities.request(p,VoidGrenadeCharge.START);
            if(tick==36||tick==54||tick==74){
                p.teleportTo(p.serverLevel(),30.5,286,.5,0,0);p.setOnGround(false);
                NativeIcarusDash.request(p,1,0);
                System.out.println("[SolarProbe] dash attempt "+tick+" "+NativeIcarusDash.snapshot(p));
            }
        }
        if(tick==16||tick==74&&id==GAMBLE&&Boolean.getBoolean("destiny2mod.solarBothThrows")){
            if(!has(p,id))throw new IllegalStateException("unequipped "+id);
            if(id==GAMBLE){
                for(int i=0;i<6;i++){
                    var mob=EntityType.ZOMBIE.create(p.serverLevel());mob.setNoAi(true);
                    mob.setPos(p.position().add(4,0,1));p.level().addFreshEntity(mob);
                    hit(p,mob,ArmorStat.MELEE);mob.discard();
                }
                System.out.println("[SolarProbe] charge="+a.charge);
                if(!staged)GuardianAbilities.request(p,1);
            }
            if(!extended&&id==CRACK)a.marks.addAll(targets); // isolate discharge after acquisition
            if(!extended&&id==CRACK||id==HELLION||id==MARK||id==BASTION)GuardianAbilities.request(p,0);
            if(id==KNOCK){
                state(p).radiant=now(p)+100;p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),500);
                hit(p,t,ArmorStat.MELEE);
                System.out.println("[SolarProbe] generic melee cooldown="+p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get()));
                long selected=NativeMeleeAnimations.selected(p).inventoryHash();
                other.setHealth(1);
                if(selected==4016776973L)NativeProximityKnifeDamage.direct(p,GuardianElementFx.nextId(),other,10,p);
                else NativeHunterSolarKnifeDamage.direct(p,selected,GuardianElementFx.nextId(),other,10,p,false);
                System.out.println("[SolarProbe] equipped knife="+selected+" cooldown="+p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get()));
            }
            if(id==ROARING||id==SOL)hit(p,t,ArmorStat.GRENADE);
            if(id==CONSECRATION){
                p.setSprinting(true);p.setDeltaMovement(0,0,.38);GuardianSlideEvents.request(p,1);
                System.out.println("[SolarProbe] slide="+GuardianSlideEvents.isSliding(p));
                GuardianAbilities.request(p,2);
            }
            if(id==TOUCH)GuardianAbilities.request(p,1);
            if(id==HEAT){p.setHealth(8);GuardianAbilities.request(p,VoidGrenadeCharge.START);}
            if(!extended&&id==DASH){p.teleportTo(p.serverLevel(),30.5,286,.5,0,0);p.setOnGround(false);NativeIcarusDash.request(p,1,0);}
            if(id==TORCHES)SkillElementCombat.hurt(p,t,ArmorStat.MELEE,GuardianElement.SOLAR,4,p);
            if(id==COMBUSTION)hit(p,t,ArmorStat.SUPER);
            if(id==TEMPERING){gun(p,t);gun(p,other);}
            if(id==BENEVOLENCE){
                // Isolate recognition of a different recipient from team selection.
                var ally=new net.neoforged.neoforge.common.util.FakePlayer(p.serverLevel(),
                    new com.mojang.authlib.GameProfile(UUID.randomUUID(),"SolarAid"));
                restore(p,ally,60,1);clear(ally);grenade(p,600);
            }
            if(id==SINGEING||id==ASHES||id==SEARING||id==MERCY){
                p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),600);
                p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),600);
                SkillElementCombat.scorch(p,t,20,ArmorStat.MELEE);
                if(id==SEARING||id==MERCY)hit(p,t,ArmorStat.GRENADE);
            }
            if(id==EMPYREAN||id==SOLACE){restore(p,p,60,1);if(id==EMPYREAN)hit(p,t,ArmorStat.GRENADE);}
            if(id==BEAMS)GuardianAbilities.request(p,3);
            if(id==BLISTERING||id==CHAR||id==ERUPTION||id==WONDER){
                if(id==ERUPTION)other.setPos(t.position().add(5,0,0));
                if(id==BLISTERING||id==WONDER){grenade(p,600);t.setHealth(1);other.setHealth(1);}
                SkillElementCombat.ignite(p,t,ArmorStat.CLASS);
            }
            if(id==RESOLVE){p.setHealth(8);hit(p,t,ArmorStat.GRENADE);}
        }
        if(Boolean.getBoolean("destiny2mod.solarBranches")){
            if(id==BEAMS&&(tick==54||tick==82||tick==106||tick==114))GuardianAbilities.request(p,5);
            if(id==BEAMS&&tick==142)NativeRoamingSupers.cancel(p);
            if(id==WONDER&&tick==20)System.out.println("[SolarWonder] orbs="+p.serverLevel().getEntitiesOfClass(OrbOfPower.class,
                    p.getBoundingBox().inflate(16),o->p.getUUID().equals(o.creator())&&o.tickCount<12).size());
            if(id==SOL&&tick==142)System.out.println("[SolarProbe] expired fields="+state(p).fields.size()+" sun="+sun(p));
        }
        if(tick==20&&id==CONSECRATION)GuardianAbilities.request(p,2);
        if(tick==36&&id==HEAT)GuardianAbilities.request(p,VoidGrenadeCharge.RELEASE);
        if(tick==36&&(id==SOL&&!Boolean.getBoolean("destiny2mod.sunspotLayers")||id==MERCY&&!Boolean.getBoolean("destiny2mod.solarExpire")))p.teleportTo(p.serverLevel(),30.5,282,7,0,0);
        if(tick==54&&id==MERCY&&Boolean.getBoolean("destiny2mod.solarExpire"))p.teleportTo(p.serverLevel(),31.5,282,6.6,0,20);
        if(tick==54&&id==BASTION){
            System.out.println("[SolarProbe] wallBeforeDetonation="+(a.wall!=null?a.wall.position():null));
            GuardianAbilities.request(p,0);
        }
        // Compare both authored screen radii with a distant camera on the same stage.
        if(tick==461&&id==COMBUSTION&&Boolean.getBoolean("destiny2mod.solarExpire"))
            p.teleportTo(p.serverLevel(),30.5,282,21.5,171,3);
        if(id==HELLION&&Boolean.getBoolean("destiny2mod.solarExpire")){
            boolean side=Boolean.getBoolean("destiny2mod.solarSide");
            if(side&&tick==36)p.teleportTo(p.serverLevel(),28,282,1,-65,4);
            if(tick==74)a.stopMortar(p);
            if(side&&tick==132){
                for(var mob:targets)mob.discard();
                p.teleportTo(p.serverLevel(),31,282,9,175,0);
                System.out.println("[SolarProbe] Hellion targets removed");
            }
            if(tick==(side?142:88)){
                p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),0);
                GuardianAbilities.request(p,0);
            }
        }
        if(tick==16||tick==36||tick==58||tick>=461||id==HELLION&&(tick==74||tick==114)){
            var s=state(p);long n=now(p);
            System.out.println("[SolarProbe] "+id+" @"+tick+" radiant="+(s.radiant-n)+" restore="+(s.restoration-n)
                +" aid="+(s.aid-n)+" singe="+(s.singe-n)+" temper="+s.temperStacks+" mark="+s.marks+" roar="+s.roaring
                +" wonder="+(s.wonder-n)+" heat="+heat(p)+" sun="+sun(p)+" fields="+s.fields.size()
                +" wall="+(a.wall!=null?a.wall.position():null)+" mortar="+(a.mortar-n)+" slam="+(a.slam-n)+" marks="+a.marks.size()
                +" scorch="+targets.stream().map(SkillElementCombat::scorchTotal).toList()+" reload="+reload(p)
                +" hp="+p.getHealth()+" dash="+NativeIcarusDash.snapshot(p));
        }
    }
}
