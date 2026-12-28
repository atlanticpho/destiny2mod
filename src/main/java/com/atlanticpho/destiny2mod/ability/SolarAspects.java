package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.network.SolarHunterCue;
import com.atlanticpho.destiny2mod.network.ConsecrationAction;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import static com.atlanticpho.destiny2mod.network.ConsecrationAction.Stage.*;
import com.atlanticpho.destiny2mod.component.WeaponElement;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.*;
import java.util.*;
import static com.atlanticpho.destiny2mod.ability.SolarPassives.*;

/** Server input and world ownership for the Solar aspects. All spatial, charge and
 * recovery values here are MC parameters. No replacement presentation assets. */
final class SolarAspects {
    private SolarAspects(){}
    static final class Actions {
        final List<Mob> marks=new ArrayList<>();
        private float followedMarks;
        private int activeMarkGroup;

        // 80C3D0BB row 11 feeds 7B8F8685 into 80C3D0BA. Channel 6
        // (D023FCDA) tracks it via 808095BA, mode 1, rate 2.5/s.
        // Channel 7 (761E902F) is sign(count - channel 6). Only G6/G7
        // inherit its positive gate. G4 tests count 3 directly.
        int stepMarkCue(int count){
            float limit=2.5f/20;
            followedMarks+=Math.clamp(count-followedMarks,-limit,limit);
            int group=count==3||count>followedMarks?count:0;
            if(group==activeMarkGroup)return 0;
            activeMarkGroup=group;
            return group;
        }
        final List<Wave> waves=new ArrayList<>();
        long mortar,mortarEvent,nextShot,heldSince=-1,heldGrenade,slam,wallStart;
        int charge;
        boolean falling;
        ConsecrationAction motion;
        void stage(ServerPlayer owner,ConsecrationAction.Stage stage){
            if(stage!=RISE&&motion==null)return;
            long id=stage==RISE?GuardianElementFx.nextId():motion.cast();
            var packet=new ConsecrationAction(owner.getId(),owner.getUUID(),id,now(owner),stage);
            motion=stage==STOP?null:packet;
            if(!owner.isRemoved()&&!owner.hasDisconnected()&&GuardianPlayerInstances.canPublish(owner))
                NetworkHandler.sendToTrackingEntityAndSelf(packet,owner);
        }
        void endStrike(ServerPlayer owner){
            stage(owner,STOP);
            slam=0;falling=false;
        }
        BarricadeEntity wall;
        float stored;
        void changed(ServerPlayer p,GuardianLoadout l){
            if(!l.aspects().contains(HEAT))heldSince=-1;
            if(!l.aspects().contains(HELLION))stopMortar(p);
            if(!l.aspects().contains(CRACK)){clearMarks(p);followedMarks=0;activeMarkGroup=0;}
            if(!l.aspects().contains(GAMBLE))charge=0;
            if(!l.aspects().contains(CONSECRATION)){endStrike(p);waves.clear();}
            if(!l.aspects().contains(BASTION))wall=null;
        }
        void clearMarks(ServerPlayer p){
            if(marks.isEmpty())return;
            marks.clear();
            com.atlanticpho.destiny2mod.network.SolarMark.send(p,marks);
        }
        void stopMortar(ServerPlayer p){
            if(mortarEvent!=0)GuardianElementFx.stopField(p,mortarEvent);
            mortarEvent=0;
            mortar=0;
        }
        void cast(ServerPlayer p){
            if(has(p,HELLION)){
                stopMortar(p);
                // Parent 80C3CAD7+2312 owns 507FA050. The child imports that timer
                // as A20BC4EB. Its own 414428AF timer is a different 0.4 s input.
                int duration=20*20;
                mortar=now(p)+duration;
                nextShot=now(p)+8;
                mortarEvent=GuardianElementFx.nextId();
                GuardianElementFx.send(p,HELLION,GuardianElement.SOLAR,"field_start",SolarHellionPose.spawn(p),
                    Vec3.ZERO,0,duration,mortarEvent);
            }
            if(!has(p,CRACK))return;
            int hits=0;
            for(var target:List.copyOf(marks)){
                if(target.level()!=p.level()||target.distanceToSqr(p)>32*32||
                   !MeleeCombat.visible(p,p.getEyePosition(),target.getBoundingBox().getCenter()))continue;
                if(strike(p,target,ArmorStat.CLASS,classDamage(p,8),30))hits++;
            }
            clearMarks(p);
            if(hits==3)BRIDGE.cure(p,1);
        }
        void dealt(float amount){if(wall!=null&&wall.isAlive())stored=Math.min(30,stored+amount*.2f);}
        void tick(ServerPlayer p,State s,long t){
            if(heldSince>=0){
                if(!holding(p))heldSince=-1;
                else if(t-heldSince>=16)consume(p,s);
            }
            boolean marking=has(p,CRACK);
            if(marking&&t%3==0){
                int oldCount=marks.size();
                for(int i=oldCount-1;i>=0;i--){
                    var m=marks.get(i);
                    if(!m.isAlive()||m.level()!=p.level()||m.distanceToSqr(p)>1024)marks.remove(i);
                }
                boolean removed=marks.size()!=oldCount;
                var operator=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p);
                // ADS progress also passes through this range on the way out.
                if(marks.size()<3&&operator.getSynIsAiming()&&operator.getSynAimingProgress()>.5f){
                    var from=p.getEyePosition();var to=from.add(p.getLookAngle().scale(32));
                    var candidates=p.level().getEntitiesOfClass(Mob.class,new AABB(from,to).inflate(1),
                        m->MeleeCombat.enemy(p,m)&&m.getBoundingBox().inflate(.1).clip(from,to).isPresent()
                        &&MeleeCombat.visible(p,from,m.getBoundingBox().getCenter()));
                    var nearest=MeleeCombat.nearestToPlayer(p,candidates);
                    if(nearest!=null&&!marks.contains(nearest))marks.add(nearest);
                }
                if(removed||marks.size()!=oldCount)com.atlanticpho.destiny2mod.network.SolarMark.send(p,marks);
            }
            if(marking){
                int cue=stepMarkCue(marks.size());
                if(cue!=0)SolarHunterCue.send(p,cue);
            }
            if(mortarEvent!=0&&t>=mortar)stopMortar(p);
            if(t<mortar&&t>=nextShot&&has(p,HELLION)){
                nextShot=t+30;
                Vec3 source=mortarPoint(p);
                if(MeleeCombat.visible(p,p.getEyePosition(),source)){
                    var target=MeleeCombat.nearestToPlayer(p,enemies(p,source,24));
                    if(target!=null){
                        var aim=target.getBoundingBox().getCenter().subtract(source).normalize();
                        if(projectile(p,HELLION,source,aim.scale(.8),6,25,12))
                            GuardianElementFx.send(p,HELLION,GuardianElement.SOLAR,"impact_child",source,aim,
                                0,0,GuardianElementFx.nextId());
                    }
                }
            }
            if(wall!=null){
                if(wall.isRemoved()||wall.level()!=p.level()||!has(p,BASTION))wall=null;
                else if(!wall.rally()&&t-wallStart<16){
                    var delta=Vec3.directionFromRotation(0,wall.getYRot()).scale(.22);
                    var to=wall.position().add(delta);
                    var box=wall.getBoundingBox().move(delta);
                    // The original mesh extends below the feet. Check the moving shell above
                    // the floor separately from its ground contacts, as at initial placement.
                    var shell=box.setMinY(to.y+NativeBarricadeGeometry.EPSILON);
                    if(p.level().getWorldBorder().isWithinBounds(box)
                        &&!p.level().getBlockCollisions(wall,shell).iterator().hasNext()
                        &&supported(wall,to))wall.setPos(to);
                    else wallStart=t-16;
                }
            }
            if(motion!=null&&motion.stage()==CONTACT&&t-motion.start()>=12)motion=null; // 18 frames at 30 Hz
            if(slam!=0){
                if(t>=slam||p.isInWaterOrBubble()||SourcePerkBridge.suppressed(p)||!has(p,CONSECRATION))endStrike(p);
                else if(p.onGround()&&t>slam-37){
                    if(falling){
                        stage(p,CONTACT);
                        waves.add(new Wave(p,true));
                        slam=0;falling=false;
                    }else endStrike(p);
                }
            }
            for(int i=waves.size()-1;i>=0;i--)if(waves.get(i).step(p))waves.remove(i);
        }
        boolean holding(ServerPlayer p){
            var selected=NativeGrenadeAnimations.selected(p);
            return selected!=null&&selected.inventoryHash()==heldGrenade&&has(p,HEAT)
                &&VoidGrenadeCharge.free(p)&&NativeGrenadeGameplay.ready(p,NativeGrenadeGameplay.profile(heldGrenade));
        }
        void consume(ServerPlayer p,State s){
            heldSince=-1;
            var profile=NativeGrenadeGameplay.profile(heldGrenade);
            NativeGrenadeGameplay.spend(p,profile);
            s.heat=now(p)+300;
            boolean healing=profile.behaviour().equals("healing");
            for(var other:allies(p)){
                BRIDGE.cure(p,other,healing?2:1);
                if(healing&&has(p,TOUCH))restore(p,other,80,1);
            }
            GuardianAbilities.sync(p);
        }
    }
    static boolean projectile(ServerPlayer p,long hash,Vec3 source,Vec3 velocity,float damage,int scorch,int tracking){
        var payload=new GuardianSkillProjectileEntity.Payload("grenade_child",GuardianElement.SOLAR,damage,0,0,
            60,tracking>0?.008:.04,.99,0,0,scorch,0,0,false,0,false,tracking,tracking>0?.16:0,0);
        return GuardianSkillProjectileEntity.spawnChild(p,hash,source,velocity,payload,GuardianElementFx.nextId())!=null;
    }
    static float classDamage(ServerPlayer p,float amount){
        return amount*(float)(1+.3*ArmorStatRules.high(ArmorEffects.value(p,ArmorStat.CLASS)));
    }
    static boolean strike(ServerPlayer p,LivingEntity target,ArmorStat kind,float damage,int stacks){
        if(!SkillElementCombat.hurt(p,target,kind,GuardianElement.SOLAR,damage,p))return false;
        if(target.isAlive())SkillElementCombat.scorch(p,target,stacks,kind);
        return true;
    }
    private static boolean supported(BarricadeEntity wall,Vec3 to){
        for(var foot:NativeBarricadeGeometry.groundContacts(NativeBarricadeGeometry.TOWER,to,wall.getYRot())){
            var box=new AABB(foot.x-.02,to.y-.15,foot.z-.02,foot.x+.02,to.y+.01,foot.z+.02);
            if(wall.level().getBlockCollisions(wall,box).iterator().hasNext())return true;
        }
        return false;
    }
    static void placed(ServerPlayer p,BarricadeEntity wall){
        if(!has(p,BASTION))return;
        var a=state(p).actions;a.wall=wall;a.stored=0;a.wallStart=now(p);
    }
    static boolean cover(ServerPlayer p){
        for(var wall:p.level().getEntitiesOfClass(BarricadeEntity.class,p.getBoundingBox().inflate(4),BarricadeEntity::rally)){
            if(wall.owner==null||!(p.level().getPlayerByUUID(wall.owner) instanceof ServerPlayer caster)
                    ||!has(caster,BASTION)||!NativeGrenadeGameplay.healingAlly(caster,p))continue;
            if(ownsWall(caster,wall)&&wall.behindDeployedWall(p))return true;
        }
        return false;
    }
    /** Each release owns its direction and hit list even when the player turns
     * between the rising strike and the slam. Travel speed is an MC parameter. */
    private static final class Wave {
        final Vec3 origin,direction;
        final boolean slam;
        final Set<UUID> hit=new HashSet<>();
        double distance;
        Wave(ServerPlayer p,boolean slam){
            origin=p.position().add(0,.6,0);
            direction=Vec3.directionFromRotation(0,p.getYRot());
            this.slam=slam;
        }
        boolean step(ServerPlayer p){
            double limit=slam?9:6, width=slam?3:1.8;
            double next=Math.min(limit,distance+1.5);
            var start=origin.add(direction.scale(distance));
            var end=origin.add(direction.scale(next));
            if(!MeleeCombat.visible(p,start,end))return true;
            var swept=new AABB(start,end).inflate(width,1.5,width);
            for(var target:p.level().getEntitiesOfClass(LivingEntity.class,swept,
                    m->!hit.contains(m.getUUID())&&MeleeCombat.enemy(p,m))){
                var box=target.getBoundingBox();
                var delta=box.getCenter().subtract(origin);
                double along=delta.dot(direction),half=target.getBbWidth()*.5;
                if(along<distance-half||along>next+half||Math.abs(delta.x*direction.z-delta.z*direction.x)>width+half
                    ||!MeleeCombat.visible(p,origin,box.getCenter()))continue;
                hit.add(target.getUUID());
                boolean burning=slam&&BRIDGE.scorched(target);
                if(strike(p,target,ArmorStat.MELEE,slam?14:7,slam?0:40)&&burning)
                    SkillElementCombat.ignite(p,target,ArmorStat.MELEE);
            }
            distance=next;return next>=limit;
        }
    }
    static boolean request(ServerPlayer p,int slot){
        if(!solar(p)||!p.isAlive()||p.isSpectator())return false;
        if(slot==VoidGrenadeCharge.START||slot==VoidGrenadeCharge.RELEASE||slot==VoidGrenadeCharge.CANCEL){
            if(!has(p,HEAT))return false;
            var s=state(p);var a=s.actions;
            if(slot==VoidGrenadeCharge.CANCEL){a.heldSince=-1;return true;}
            if(slot==VoidGrenadeCharge.START){
                var selected=NativeGrenadeAnimations.selected(p);if(selected==null||a.heldSince>=0)return true;
                a.heldGrenade=selected.inventoryHash();
                if(a.holding(p))a.heldSince=now(p);
            }else if(a.heldSince>=0){
                long age=now(p)-a.heldSince;a.heldSince=-1;
                if(a.holding(p)){
                    if(age>=16)a.consume(p,s);else NativeGrenadeAnimations.throwSelected(p,null);
                }
            }
            return true;
        }
        if(p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0)return false;
        if(slot==1&&has(p,GAMBLE)){
            var a=state(p).actions;
            if(a.charge>=6&&VoidGrenadeCharge.free(p)){
                if(!projectile(p,GAMBLE,p.getEyePosition(),p.getLookAngle().scale(GAMBLE_SPEED),0,0,0))return false;
                a.charge=0;
                SolarHunterCue.send(p,SolarHunterCue.THROW);
                return true;
            }
        }
        if(slot==0&&has(p,BASTION)){
            var a=state(p).actions;
            if(a.wall!=null&&a.wall.isAlive()&&a.wall.level()==p.level()&&VoidGrenadeCharge.free(p)){
                var center=a.wall.position().add(0,.6,0);float damage=classDamage(p,10+a.stored);
                a.wall.discard();a.wall=null;
                for(var mob:enemies(p,center,6))strike(p,mob,ArmorStat.CLASS,damage,40);
                return true;
            }
        }
        if((slot==2||slot==4)&&has(p,CONSECRATION)&&NativeMeleeAnimations.eligible(p)){
            var a=state(p).actions;
            if(a.slam>now(p)&&!p.onGround()&&!a.falling){
                a.falling=true;a.stage(p,DESCENT);
                p.setDeltaMovement(0,-.32,0);p.hurtMarked=true;return true;
            }
            if(!GuardianSlideEvents.isSliding(p))return false;
            if(p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())>0||p.getData(ModAttachmentTypes.ABILITY_CAST.get())>0)return true;
            var melee=NativeMeleeAnimations.selected(p);if(melee==null)return true;
            var profile=NativeMeleeGameplay.profile(melee.inventoryHash());if(profile==null)return true;
            GuardianSlideEvents.cancelForAbility(p);
            p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),profile.cooldownTicks());
            SourcePerkBridge.abilityUsed(p,"melee",WeaponElement.SOLAR);
            a.slam=now(p)+40;a.falling=false;a.stage(p,RISE);
            a.waves.add(new Wave(p,false));p.setDeltaMovement(Vec3.directionFromRotation(0,p.getYRot()).scale(.42).add(0,.65,0));
            p.hurtMarked=true;GuardianAbilities.sync(p);return true;
        }
        return false;
    }
}
