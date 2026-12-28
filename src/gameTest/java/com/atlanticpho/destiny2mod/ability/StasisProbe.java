package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.entity.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.world.item.ItemStack;
import static com.atlanticpho.destiny2mod.ability.StasisPassives.*;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** Isolated integration scenarios. Inputs explicitly supplied by this probe are
 * not measurements of natural drop probabilities or acquisition in Destiny. */
public final class StasisProbe {
    public static volatile int variant;
    private static boolean sidePlaced;
    public static void test(ServerPlayer p,GuardianSkillDefinitions.Entry row,int tick,List<Mob> targets){
        var level=p.serverLevel();var t=targets.getFirst();long id=row.inventoryHash();
        if(id==2625980631L&&Boolean.getBoolean("destiny2mod.iceVictims")&&variant>0){
            // Exercise weighted receiver choices with fresh events, without
            // overriding the production timeline RNG or its source weights.
            if(tick>=264&&tick<744&&(tick-264)%12==0)StasisCrystalCombat.freeze(p,7,p,ArmorStat.GRENADE);
            if(Boolean.getBoolean("destiny2mod.castMotionReview")&&tick>=264&&tick<1032){
                var broken=targets.getFirst();var expired=targets.getLast();
                if(tick==264){
                    broken.setPos(p.position().add(-2,0,5));expired.setPos(p.position().add(2,0,5));
                    for(var mob:targets){
                        mob.setHealth(mob.getMaxHealth());
                        com.atlanticpho.destiny2mod.difficulty.EnemyAttachmentTypes.setRank(mob,com.atlanticpho.destiny2mod.difficulty.EnemyRank.MAJOR);
                    }
                }
                if((tick-264)%12==0){
                    SkillElementCombat.freeze(p,broken,64);
                    SkillElementCombat.freeze(p,expired,7);
                }else if((tick-264)%12==4)StasisCrystalCombat.breakFreeze(broken);
            }
            // Isolated fixtures outside the moving storm. Exercise the real
            // server status transitions and tracking packet, not a cue preview.
            var v=targets.getLast();
            if(tick==76){
                v.setPos(p.position().add(-3,0,4));
                com.atlanticpho.destiny2mod.difficulty.EnemyAttachmentTypes.setRank(v,com.atlanticpho.destiny2mod.difficulty.EnemyRank.MAJOR);
            }
            if(tick==78||tick==82)SkillElementCombat.slow(p,v,18);
            if(tick==88||tick==113||tick==143)SkillElementCombat.freeze(p,v,tick==113?14:80);
            if(tick==94||tick==150)StasisCrystalCombat.breakFreeze(v);
            if(tick==140)com.atlanticpho.destiny2mod.difficulty.EnemyAttachmentTypes.setRank(v,com.atlanticpho.destiny2mod.difficulty.EnemyRank.BOSS);
            // Local player cannot self-inflict Slow. Supply the network input
            // explicitly for the player-only loop, separate from the real freezes.
            if(tick==158||tick==183)com.atlanticpho.destiny2mod.network.StasisResponsePacket.send(p,
                    tick==158?com.atlanticpho.destiny2mod.network.StasisResponsePacket.SLOW:
                    com.atlanticpho.destiny2mod.network.StasisResponsePacket.CLEAR_SLOW,level.getGameTime()+25);
            if(tick==166||tick==188)StasisCrystalCombat.freeze(p,tick==166?80:12,p,ArmorStat.GRENADE);
            if(tick==172)StasisCrystalCombat.breakFreeze(p);
        }
        if(id==2625980631L&&Boolean.getBoolean("destiny2mod.iceSide")){
            if(tick==16){
                for(int i=0;i<targets.size();i++)targets.get(i).setPos(p.position().add(i*3,0,12));
                p.setXRot(3);p.setYRot(0);
            }
            if(tick>=26&&tick<=52||tick==92||tick==248){
                var flight=level.getEntitiesOfClass(GuardianSkillProjectileEntity.class,p.getBoundingBox().inflate(48),
                        v->v.getOwner()==p&&v.inventoryHash()==id);
                System.out.println("[IceSickle] tick="+tick+" live="+flight.size()+" storm="+flight.stream().filter(GuardianSkillProjectileEntity::stormSickle).count()
                        +" target="+t.getHealth()+" frozen="+StasisCrystalCombat.frozen(t));
            }
        }
        if(id==2028772231L){
            if(variant==1&&tick==14){
                p.teleportTo(level,p.getX(),p.getY()+4,p.getZ(),0,0);
                p.setOnGround(false);
            }
            if(tick==16&&variant==1&&p.onGround())throw new AssertionError("Expected airborne Shiver Strike");
            if(tick>=16&&tick<=38)System.out.println("[IceStrike] tick="+tick+" variant="+variant+" airborne="+!p.onGround());
        }
        if((id==1399218L||id==WINTER&&(variant==1||variant>=4))&&tick>=25&&tick<=57){
            var parts=level.getEntitiesOfClass(GuardianSkillProjectileEntity.class,p.getBoundingBox().inflate(32),
                    v->v.getOwner()==p&&v.inventoryHash()==1399218L&&v.isDerivedProjectile());
            if(!parts.isEmpty())System.out.println("[SplinterWave] id="+id+" variant="+variant+" tick="+tick+" live="+parts.size()
                    +" births="+parts.stream().map(v->v.birthGameTime()).distinct().sorted().toList());
        }
        if(tick==16&&(id==1399218L||id==WINTER&&(variant==1||variant>=4))){
            boolean attach=id==WINTER?variant==1:variant==0;
            if(id==WINTER?variant==5:variant==2){
                var crystal=NativeGrenadeGameplay.plant(p,p.position().add(0,0,4),null,NativeGrenadeGameplay.ICE,0,false);
                if(crystal==null)throw new AssertionError("Missing Splinter crystal target");
                System.out.println("[SplinterCrystal] target="+crystal.getBoundingBox());
            }
            for(int i=0;i<targets.size();i++)targets.get(i).setPos(p.position().add(attach&&i==0?0:4+i,0,3+i));
            if(NativeGrenadeGameplay.splinterAttachedBranch(true,1)||NativeGrenadeGameplay.splinterAttachedBranch(false,0)
                    ||!NativeGrenadeGameplay.splinterAttachedBranch(true,0))throw new AssertionError("Splinter bounce selector");
            System.out.println("[IceSplinter] variant="+variant+" placed="+attach+" winter="+(id==WINTER));
        }
        if(id==3683904166L&&Boolean.getBoolean("destiny2mod.iceSide")){
            if(tick==54){
                for(int i=0;i<targets.size();i++)targets.get(i).setPos(p.position().add(i*3,0,5));
                p.setXRot(3);p.setYRot(0);
            }
            if(tick==82){
                for(int i=0;i<targets.size();i++)targets.get(i).setPos(p.position().add(i*3,0,13));
                p.setXRot(1);p.setYRot(0);
            }
            if(tick>=54&&tick<=104){
                var flight=level.getEntitiesOfClass(GuardianSkillProjectileEntity.class,p.getBoundingBox().inflate(48),
                        v->v.getOwner()==p&&v.inventoryHash()==id);
                System.out.println("[IceStaff] tick="+tick+" live="+flight.size()+" voices="+flight.stream().filter(GuardianSkillProjectileEntity::wrathVoice).count()
                        +" target="+t.getHealth()+" frozen="+StasisCrystalCombat.frozen(t));
            }
        }
        boolean passive=Set.of("fragment","aspect").contains(row.category());
        if(id==1341767667L&&Boolean.getBoolean("destiny2mod.iceSide")){
            // The smoke world persists the previous run's spent reserves. Start this exercise full.
            if(tick==16){
                var profile=NativeMeleeGameplay.profile(id);
                NativeMeleeGameplay.restoreOneCharge(p,profile);
                NativeMeleeGameplay.restoreOneCharge(p,profile);
            }
            if(tick==54)GuardianAbilities.request(p,2);
            System.out.println("[IceBlade] age="+tick+" charges="+NativeMeleeGameplay.charges(p,NativeMeleeGameplay.profile(id))
                    +" hp="+t.getHealth()+" frozen="+StasisCrystalCombat.frozen(t));
        }
        if(id==1341767667L&&(tick==16||tick==36)&&Boolean.getBoolean("destiny2mod.iceSide")){
            for(int i=0;i<targets.size();i++)targets.get(i).setPos(p.position().add(0,0,9+3*i));
        }
        if(tick==16&&passive){
            var s=state(p);
            if(id==RENDING||id==CHILL||id==CHAINS){
                if(id==CHAINS)grant(p,2);
                var item=new ItemStack(ModRegistry.SWEET_BUSINESS_GUN.get());
                item.set(ModDataComponents.WEAPON_ELEMENT.get(),id==CHILL?WeaponElement.STASIS:WeaponElement.KINETIC);
                var shot=new ShotContext(p.getUUID(),"stasis-test",item,1,0);
                var src=(ShotContext.GunDamageSource)shot.damageSource(p.damageSources().playerAttack(p),false);
                if(id==RENDING){
                    SkillElementCombat.freeze(p,t,100);
                    t.hurt(src,4);
                }else{
                    int n=0;
                    while(s.drops.isEmpty()&&n++<32){
                        var enemy=(Mob)t.getType().create(level);
                        enemy.setPos(p.position().add(0,0,5));
                        enemy.setNoAi(true);enemy.addTag("solar_common_qa");
                        level.addFreshEntity(enemy);enemy.hurt(src,512);
                        enemy.discard();
                    }
                    System.out.println("[IceGun] "+id+" element="+src.element()+" kills="+n+" shard="+s.drops.size());
                }
            }
            if(id==WINTER){
                p.teleportTo(level,30.5,282,.5,0,10);
                if(variant==1)SkillElementCombat.freeze(p,t,100);
                GuardianAbilities.request(p,1);
            }
            if(id==SHROUD||id==FROSTPULSE){
                t.setPos(p.position().add(0,0,3));GuardianAbilities.request(p,0);
            }
            if(id==DIVE){
                t.setPos(p.position().add(0,0,2));
                SkillElementCombat.freeze(p,t,100);
                p.teleportTo(level,p.getX(),p.getY()+3,p.getZ(),0,0);p.setOnGround(false);
                GuardianAbilities.request(p,StasisActions.DIVE_REQUEST);
            }
            if(id==STORM||id==CRYO){
                t.setPos(p.position().add(0,0,2));
                if(id==CRYO)SkillElementCombat.freeze(p,t,100);
                p.setSprinting(true);p.setDeltaMovement(0,0,.38);GuardianSlideEvents.request(p,1);
                if(id==STORM)GuardianAbilities.request(p,2);
            }
            if(id==WATCHER){
                if(Boolean.getBoolean("destiny2mod.icePickupReview")){
                    for(int n=0;n<targets.size();n++)targets.get(n).setPos(p.position().add(3+n*2,0,7));
                }
                GuardianAbilities.request(p,VoidGrenadeCharge.START);
            }
            if(id==LANCE){t.setPos(p.position().add(0,0,4));SkillElementCombat.hurt(p,t,ArmorStat.MELEE,GuardianElement.STASIS,160,p);}
            if(id==BOLTS){SkillElementCombat.freeze(p,t,60);StasisPassives.shatter(p,t,false);}
            if(id==GRIM||id==TECTONIC||id==GLACIAL||id==HUNGER||id==CONDUCTION||id==RIME){
                p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),500);
                if(id==RIME)grant(p,7);
                boolean staged=id==TECTONIC&&Boolean.getBoolean("destiny2mod.icePickupReview");
                if(staged)for(int n=0;n<targets.size();n++)targets.get(n).setPos(p.position().add(5+n*2,0,6));
                shard(p,p.getBoundingBox().getCenter().add(0,0,id==CONDUCTION?6:staged?4:0));
            }
            if(id==FRACTURES||id==IMPETUS||id==REVERSAL||id==FISSURES){
                if(id==REVERSAL)grant(p,1);
                if(id==FRACTURES||id==FISSURES)SkillElementCombat.freeze(p,t,80);
                if(id==IMPETUS){
                    var saved=p.getMainHandItem();
                    var gun=new ItemStack(ModRegistry.SWEET_BUSINESS_GUN.get());
                    gun.set(ModDataComponents.GUN_AMMO.get(),1);
                    int capacity=com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(gun);
                    gun.set(ModDataComponents.GUN_RESERVE.get(),capacity);
                    try{
                        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,gun);
                        SkillElementCombat.hurt(p,t,ArmorStat.MELEE,GuardianElement.STASIS,4,p);
                        System.out.println("[IceImpetus] before=1 after="+gun.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)
                                +" capacity="+capacity+" handling="+handling(p));
                    }finally{p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,saved);}
                }else SkillElementCombat.hurt(p,t,ArmorStat.MELEE,GuardianElement.STASIS,4,p);
            }
            if(id==HEDRONS||id==BONDS||id==REFRACTION){
                p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),300);
                SkillElementCombat.freeze(p,t,60);
                if(id!=HEDRONS){
                    var box=p.getBoundingBox().inflate(48);
                    int count=level.getEntitiesOfClass(OrbOfPower.class,box).size();
                    SkillElementCombat.hurt(p,t,ArmorStat.MELEE,GuardianElement.STASIS,160,p);
                    System.out.println("[IceOrb] "+id+" delta="+(level.getEntitiesOfClass(OrbOfPower.class,box).size()-count));
                }
            }
            if(id==DURANCE)SkillElementCombat.slow(p,t,60);
            if(id==SHARDS||id==TORMENT){
                p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),500);
                if(id==SHARDS)crystal(p,p.position());
                else receive(p,t,id,50f);
            }
        }
        if(Boolean.getBoolean("destiny2mod.iceCrystalTest")){
            if(id==1399217L&&variant==2){
                var side=new net.minecraft.core.BlockPos(32,283,5);
                if(tick==16)sidePlaced=level.isEmptyBlock(side)&&level.setBlockAndUpdate(side,net.minecraft.world.level.block.Blocks.GLASS.defaultBlockState());
                if(tick==88&&sidePlaced&&level.getBlockState(side).is(net.minecraft.world.level.block.Blocks.GLASS))level.removeBlock(side,false);
            }
            if(id==STORM&&tick==36)p.teleportTo(level,37,282,3.7,90,5);
            if(id==4184589900L&&variant==0&&tick==36){
                p.setNoGravity(true);
                p.setDeltaMovement(Vec3.ZERO);
                p.teleportTo(level,30.5,292,3,0,75);
            }
            if(id==4184589900L&&variant==0&&tick==88){
                p.setNoGravity(false);
                p.teleportTo(level,30.5,282,.5,0,10);
            }
            var blocks=level.getEntitiesOfClass(StasisCrystalEntity.class,p.getBoundingBox().inflate(32),b->b.skillBlock()&&b.planter()==p.getId());
            if(tick==36||tick==54||tick==88)for(var b:blocks)
                System.out.println("[CrystalQA] owner="+id+" tick="+tick+" pos="+b.position()+" age="+b.age()+" h="+b.getBoundingBox().getYsize()+" variant="+b.quake());
            boolean quake=id==2021620139L;
            if(!(id==1399217L&&variant==2)&&(tick==(quake?88:54)||tick==(quake?106:58))){
                blocks.sort(Comparator.comparingDouble(b->b.distanceToSqr(p)));
                if(!blocks.isEmpty()){
                    var b=blocks.getFirst();
                    float before=b.health();
                    boolean hit=b.hurt(p.damageSources().playerAttack(p),before*(tick==54||tick==88?.3f:1));
                    System.out.println("[CrystalHit] owner="+id+" tick="+tick+" hit="+hit+" hp="+b.health()+" removed="+b.isRemoved()+" count="+blocks.size());
                }
            }
        }
        if(((id==GRIM||id==GLACIAL||id==TECTONIC)&&tick==74)||(id==TORMENT&&tick==36)){
            if(id==TORMENT)grant(p,1);
            receive(p,t,id,50f);
        }
        if(id==TORMENT&&tick==54)receive(p,t,id,1f);
        if(id==WATCHER&&tick==36)GuardianAbilities.request(p,VoidGrenadeCharge.RELEASE);
        if(id==LANCE&&tick==20){
            p.teleportTo(p.serverLevel(),p.getX(),p.getY(),p.getZ()+3,0,0);
        }
        if(id==TECTONIC&&tick==74&&Boolean.getBoolean("destiny2mod.icePickupReview"))
            shard(p,p.getBoundingBox().getCenter().add(0,0,4));
        if(id==TECTONIC&&tick==54&&Boolean.getBoolean("destiny2mod.icePickupReview"))
            p.teleportTo(p.serverLevel(),p.getX(),p.getY(),p.getZ()+3,0,0);
        if(id==LANCE&&tick==(Boolean.getBoolean("destiny2mod.icePickupReview")?54:36)){
            targets.getLast().setPos(p.position().add(0,0,variant==0&&Boolean.getBoolean("destiny2mod.iceSide")?14:3));
            p.setYRot(0);p.setXRot(0);
            GuardianAbilities.request(p,variant==0?StasisActions.LANCE_THROW:StasisActions.LANCE_SLAM);
        }
        if(tick==20||tick==36||tick==58||tick==88||tick==114){
            var s=state(p);
            var box=p.getBoundingBox().inflate(48);
            System.out.println("[IceQA] "+id+" tick="+tick+" armor="+armor(p)+" drops="+s.drops.size()
                +" boosted="+(s.shardsUntil>now(p))+" handling="+handling(p)+" frozen="+targets.stream().map(StasisCrystalCombat::frozen).toList()
                +" slow="+targets.stream().map(x->{var e=x.getEffect(StasisStatusEffects.SLOW);return e==null?0:e.getDuration();}).toList()
                +" orbs="+level.getEntitiesOfClass(OrbOfPower.class,box).size()+" crystals="+level.getEntitiesOfClass(StasisCrystalEntity.class,box).size()+" live="+level.getEntitiesOfClass(GuardianSkillProjectileEntity.class,box).size()
                +" hp="+targets.stream().map(Mob::getHealth).toList()+" grenade="+p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())
                +" class="+p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())+" melee="+p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())
                +" super="+p.getData(ModAttachmentTypes.SUPER_ACTIVE.get()));
        }
    }
    private static void receive(ServerPlayer p,Mob attacker,long id,float shield){
        p.setData(ModAttachmentTypes.PLAYER_SHIELD.get(),shield);
        p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),500);
        p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),500);
        p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),500);
        boolean was=p.isInvulnerable();
        p.invulnerableTime=0;
        p.setInvulnerable(false);
        float health=p.getHealth();
        try{
            p.hurt(attacker.damageSources().mobAttack(attacker),4);
            System.out.println("[IceShield] "+id+" armor="+armor(p)+" shield="+shield+"->"+p.getData(ModAttachmentTypes.PLAYER_SHIELD.get())
                +" healthLoss="+(health-p.getHealth())+" grenade="+(500-p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get()))
                +" class="+(500-p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get()))+" melee="+(500-p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())));
        }finally{
            p.setInvulnerable(was);
        }
    }
}
