package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.entity.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.StasisLanceState;
import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import com.atlanticpho.destiny2mod.ability.NativeSequenceAnimations.Action;
import com.atlanticpho.destiny2mod.ability.NativeSequenceAnimations.SourceKey;
import com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning;
import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import static com.atlanticpho.destiny2mod.ability.StasisPassives.*;

public final class StasisActions {
    public static final int DIVE_REQUEST=40,LANCE_THROW=41,LANCE_SLAM=42;
    public static final int STRIKE_HOLD=43,STRIKE_RELEASE=44,STRIKE_CANCEL=45;
    public static final long SHIVER=2028772231L;
    private record Turret(Vec3 point,long end,long event){
        void publish(ServerPlayer owner,Vec3 direction){
            int remaining=(int)Math.max(0,end-now(owner));
            GuardianElementFx.send(owner,WATCHER,GuardianElement.STASIS,"field_actor",point,direction,0,remaining,event);
        }
        void close(ServerPlayer owner){
            GuardianElementFx.send(owner,WATCHER,GuardianElement.STASIS,"field_stop",point,Vec3.ZERO,0,0,event);
        }
    }
    private final List<Turret> turrets=new ArrayList<>();
    private Vec3 lance;
    private long dropEvent,lanceEnd,holdStart,holdHash,diveReady;
    private boolean carrying,diving,sliding;
    public static boolean canHold(GuardianLoadout l){
        return l!=null&&l.element()==GuardianElement.STASIS&&l.aspects().contains(WATCHER);
    }
    public static boolean canDive(GuardianLoadout l){
        return l!=null&&l.element()==GuardianElement.STASIS&&l.aspects().contains(DIVE);
    }
    static List<LivingEntity> near(ServerPlayer p,Vec3 pos,double r){
        double diameter=2d*r;
        return p.level().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(pos,diameter,diameter,diameter),
            t->MeleeCombat.enemy(p,t)&&t.getBoundingBox().distanceToSqr(pos)<=r*r
                &&MeleeCombat.visible(p,pos.add(0,.25,0),t.getBoundingBox().getCenter()));
    }
    static void seeker(ServerPlayer p,LivingEntity victim){
        Vec3 from=victim.getBoundingBox().getCenter();
        LivingEntity target=null;
        double best=0;
        for(var candidate:near(p,from,10)){
            if(candidate==victim||StasisCrystalCombat.frozen(candidate))continue;
            double distance=candidate.distanceToSqr(from);
            if(target==null||Double.compare(distance,best)<0){target=candidate;best=distance;}
        }
        if(target!=null)bolt(p,BOLTS,from,target.getBoundingBox().getCenter().subtract(from).normalize(),victim);
    }
    private static boolean bolt(ServerPlayer p,long item,Vec3 pos,Vec3 aim,LivingEntity ignored){
        boolean turret=item==WATCHER;
        var payload=new GuardianSkillProjectileEntity.Payload("grenade_child",GuardianElement.STASIS,0,0,0,
            60,0,1,turret?0:50,turret?60:0,0,0,0,false,0,false,item==BOLTS?10:0,item==BOLTS?.25:0,0);
        var bolt=GuardianSkillProjectileEntity.spawnChild(p,item,pos,aim.scale(item==LANCE?1.5:.85),payload,GuardianElementFx.nextId());
        if(bolt!=null&&ignored!=null)bolt.excludeStasisTarget(ignored);
        return bolt!=null;
    }
    boolean drop(ServerPlayer p,Vec3 at,long time){
        if(carrying||lance!=null)return false;
        lance=at;lanceEnd=time+200;
        dropEvent=GuardianElementFx.nextId();
        GuardianElementFx.send(p,LANCE,GuardianElement.STASIS,"field_actor",at,Vec3.ZERO,0,200,dropEvent);
        StasisLanceState.send(p,false,at);
        p.displayClientMessage(Component.literal("钻石长矛 · 靠近拾取"),true);
        return true;
    }
    private void endDrop(ServerPlayer p){
        if(dropEvent==0)return;
        GuardianElementFx.send(p,LANCE,GuardianElement.STASIS,"field_stop",carrying?p.position():lance,Vec3.ZERO,0,0,dropEvent);
        dropEvent=0;
    }
    private void release(ServerPlayer p){
        endDrop(p);
        if(carrying||lance!=null)StasisLanceState.send(p,false,null);
        carrying=false;
        lance=null;lanceEnd=0;
    }
    void track(ServerPlayer p,ServerPlayer viewer){
        if((carrying||lance!=null)&&viewer.connection.hasChannel(StasisLanceState.TYPE))
            com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(
                new StasisLanceState(p.getId(),p.getUUID(),carrying,lance),viewer);
    }
    // 80C3D7D4: W14/W18 in group 8 (W18 sets byte +42), W20 in group 11.
    // The MC adapter schedules the short airborne tracks around actual support
    // and enters recovery only on landing. 31717/31718 request the same body
    // for the sliding melee. No second Shiver purchase or dash is performed.
    record Bodies(Action windup,Action descent,Action landing,Action howl) {}
    static Bodies bind(java.util.Map<SourceKey,Action> lookup){
        return new Bodies(lookup.get(new SourceKey(DIVE,0x39D08A04)),lookup.get(new SourceKey(DIVE,0xEC549B98)),
            lookup.get(new SourceKey(DIVE,0x6A8F9DD1)),lookup.get(new SourceKey(STORM,0x4D22643F)));
    }
    private static Bodies bodies(){return GuardianSkillDefinitions.sequences().ice();}
    public static boolean descent(Action action){return action==bodies().descent();}
    private static final GuardianActionAuthority.Channel BODY=GuardianActionAuthority.Channel.HUNTER_THROW;
    private GuardianActionPacket aspectBody;
    private boolean publishBody(ServerPlayer p,Action action,int duration,boolean phase){
        var packet=phase?GuardianActionAuthority.phase(p,BODY,aspectBody,action.id(),now(p),duration,0,0)
                :GuardianActionAuthority.begin(p,BODY,action.id(),now(p),duration,0,0);
        if(packet==null)return false;
        aspectBody=packet;
        GuardianActionAuthority.send(p,packet);
        return true;
    }
    private void endBody(ServerPlayer p){
        if(aspectBody!=null)GuardianActionAuthority.stop(p,BODY,aspectBody);
        aspectBody=null;
    }
    private static void diveMotion(ServerPlayer p,Vec3 motion){
        p.fallDistance=0;
        p.setDeltaMovement(motion);
        p.connection.send(new ClientboundSetEntityMotionPacket(p));
    }
    private long diveEvent;
    private void endDive(ServerPlayer p){
        diving=false;
        if(diveEvent!=0)GuardianElementFx.send(p,DIVE,GuardianElement.STASIS,"field_stop",p.position(),Vec3.ZERO,0,0,diveEvent);
        diveEvent=0;
    }
    void clear(ServerPlayer p){endDive(p);endBody(p);release(p);for(var turret:turrets)turret.close(p);turrets.clear();}
    static boolean request(ServerPlayer p,int slot){
        if(!active(p))return false;
        var self=state(p).actions;
        if(self.carrying){
            if(slot==2||slot==4||slot==LANCE_SLAM||slot==LANCE_THROW){
                if(!has(p,LANCE)||!VoidGrenadeCharge.free(p))return true;
                if(slot==LANCE_THROW){
                    if(!bolt(p,LANCE,p.getEyePosition(),p.getLookAngle(),null))return true;
                }else{
                    // MC placement: intersect the swing with the collision surface
                    // in front of the player. Keep the freeze query player-centered.
                    var forward=Vec3.directionFromRotation(0,p.getYRot());
                    var tip=p.position().add(forward.scale(p.getBbWidth()+.5));
                    var contact=p.level().clip(new ClipContext(p.getEyePosition(),tip.add(0,-.25,0),
                        ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
                    boolean solid=contact.getType()==HitResult.Type.BLOCK;
                    var normal=solid?Vec3.atLowerCornerOf(contact.getDirection().getNormal()):new Vec3(0,1,0);
                    var at=solid?contact.getLocation().add(normal.scale(.025)):tip;
                    GuardianElementFx.send(p,LANCE,GuardianElement.STASIS,"impact",at,normal,0,0,GuardianElementFx.nextId());
                    for(var t:near(p,p.position(),4))SkillElementCombat.freeze(p,t,60,ArmorStat.MELEE);
                }
                self.release(p);
            }
            return true;
        }
        if(slot==LANCE_SLAM||slot==LANCE_THROW)return true;
        if(slot==DIVE_REQUEST){
            if(!has(p,DIVE)||p.onGround()||p.isInWaterOrBubble()||self.diving||now(p)<self.diveReady||!VoidGrenadeCharge.free(p))return true;
            GuardianMobility.cancel(p);
            var start=bodies().windup();
            if(!self.publishBody(p,start,start.duration(),false))return true;
            self.diving=true;
            self.diveEvent=GuardianElementFx.nextId();
            GuardianElementFx.send(p,DIVE,GuardianElement.STASIS,"field_actor",p.position(),p.getLookAngle(),0,1200,self.diveEvent);
            diveMotion(p,p.getDeltaMovement().multiply(.4,0,.4));return true;
        }
        if(slot==2&&has(p,STORM)&&GuardianSlideEvents.isSliding(p)){
            var melee=NativeMeleeGameplay.profile(2028772231L);
            if(!NativeMeleeAnimations.eligible(p)||!NativeMeleeGameplay.ready(p,melee)
                ||p.getData(ModAttachmentTypes.ARC_BUSY.get())>0||p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0)return true;
            GuardianSlideEvents.cancelForAbility(p);
            var howl=bodies().howl();
            if(!self.publishBody(p,howl,howl.duration(),false))return true;
            NativeMeleeGameplay.spend(p,melee);
            var forward=Vec3.directionFromRotation(0,p.getYRot());
            var start=p.position().add(0,.5,0);
            var affected=new HashSet<UUID>();
            Vec3 previous=null;
            for(int i=1;i<=5;i++){
                var point=start.add(forward.scale(i*1.28));
                if(!MeleeCombat.visible(p,start,point))break;
                for(var t:near(p,point,1.5))if(affected.add(t.getUUID())){
                    if(t instanceof Player)SkillElementCombat.slow(p,t,80,ArmorStat.MELEE);
                    else SkillElementCombat.freeze(p,t,60,ArmorStat.MELEE);
                }
                var segment=NativeGrenadeGameplay.plant(p,point,previous,NativeGrenadeGameplay.ICE,i-1,false);
                if(segment==null)break;
                previous=segment.position();
            }
            GuardianAbilities.sync(p);return true;
        }
        if(slot==VoidGrenadeCharge.CANCEL){self.holdHash=0;return true;}
        if(slot!=VoidGrenadeCharge.START&&slot!=VoidGrenadeCharge.RELEASE)return false;
        long held=self.holdHash;
        if(slot==VoidGrenadeCharge.RELEASE)self.holdHash=0;
        if(!has(p,WATCHER)||!VoidGrenadeCharge.free(p)||!IkoraLearning.canUseSelected(p,4))return true;
        var selected=NativeGrenadeAnimations.selected(p);if(selected==null)return true;
        var profile=NativeGrenadeGameplay.profile(selected.inventoryHash());
        if(!NativeGrenadeGameplay.ready(p,profile))return true;
        if(slot==VoidGrenadeCharge.START){
            if(held==0){self.holdStart=now(p);self.holdHash=selected.inventoryHash();}
        }else if(held==selected.inventoryHash()){
            if(now(p)-self.holdStart<12){NativeGrenadeAnimations.throwSelected(p,null);return true;}
            var eye=p.getEyePosition();
            var end=eye.add(p.getLookAngle().scale(8));
            var hit=p.level().clip(new ClipContext(eye,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
            Vec3 point=hit.getType()==HitResult.Type.MISS?end:hit.getLocation().add(Vec3.atLowerCornerOf(hit.getDirection().getNormal()).scale(.4));
            if(!p.level().hasChunkAt(net.minecraft.core.BlockPos.containing(point))||!p.level().noCollision(AABB.ofSize(point,0.4,0.4,0.4)))return true;
            var turret=new Turret(point,now(p)+(has(p,DURANCE)?600:500),GuardianElementFx.nextId());
            self.turrets.add(turret);
            turret.publish(p,p.getLookAngle());
            GuardianElementFx.send(p,WATCHER,GuardianElement.STASIS,"impact",point,new Vec3(0,1,0),0,0,GuardianElementFx.nextId());
            NativeGrenadeGameplay.spend(p,profile);GuardianAbilities.sync(p);
        }
        return true;
    }
    private static int breakNearby(ServerPlayer p,double radius){
        var point=p.position();
        int hits=0;
        for(var crystal:p.level().getEntitiesOfClass(StasisCrystalEntity.class,p.getBoundingBox().inflate(radius))){
            if(crystal.getBoundingBox().distanceToSqr(point)>radius*radius||!MeleeCombat.visible(p,p.getEyePosition(),crystal.getBoundingBox().getCenter()))continue;
            if(crystal.hurt(p.damageSources().playerAttack(p),crystal.health()))hits++;
        }
        for(var t:near(p,point,radius))if(StasisCrystalCombat.frozen(t)&&shatter(p,t,false)){
            SkillElementCombat.hurt(p,t,ArmorStat.CLASS,GuardianElement.STASIS,8,p);hits++;
        }
        return hits;
    }
    void tick(ServerPlayer p,State s,long time){
        if(holdHash!=0&&(!has(p,WATCHER)||!VoidGrenadeCharge.free(p)))holdHash=0;
        if(aspectBody!=null){
            boolean live=GuardianActionAuthority.tracking(p,BODY)==aspectBody
                    &&has(p,aspectBody.action()==bodies().howl().id()?STORM:DIVE)
                    &&!p.isPassenger()&&!p.isInWaterOrBubble()&&!SourcePerkBridge.suppressed(p)
                    &&p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())<=0;
            if(!live||!diving&&time-aspectBody.start()>=aspectBody.duration()){
                endDive(p);
                endBody(p);
            }
        }
        if(diving){
            p.fallDistance=0;
            if(p.onGround()){
                endDive(p);
                var landing=bodies().landing();
                if(!publishBody(p,landing,landing.duration(),true)){endBody(p);return;}
                diveReady=time+80;
                // Both completion branches of 80C3D7D4 create 80C2FB96. A cancellation never lands.
                GuardianElementFx.send(p,DIVE,GuardianElement.STASIS,"impact",p.position(),p.getLookAngle(),0,0,GuardianElementFx.nextId());
                grant(p,breakNearby(p,5));
            }else if(aspectBody.action()==bodies().windup().id()){
                if(time-aspectBody.start()<aspectBody.duration()){
                    diveMotion(p,p.getDeltaMovement().multiply(1,0,1));
                }else{
                    var drop=bodies().descent();
                    // The published hold can cover a fall to the world's floor.
                    // The landing phase replaces it immediately on contact.
                    int ticks=Math.max(drop.duration(),2+(int)Math.ceil((p.getY()-p.level().getMinBuildHeight())/1.75));
                    if(!publishBody(p,drop,ticks,true)){endDive(p);endBody(p);return;}
                    diveMotion(p,p.getDeltaMovement().multiply(1,0,1).add(0,-1.75,0));
                }
            }else if(p.getDeltaMovement().y> -1.75){
                // MC air travel can replace the first impulse while the client
                // acknowledges a position correction. Maintain the descent only
                // while the same action owns the actor and is unsupported.
                diveMotion(p,p.getDeltaMovement().multiply(1,0,1).add(0,-1.75,0));
            }
        }
        boolean slide=has(p,CRYO)&&GuardianSlideEvents.isSliding(p);
        if(slide&&!sliding)breakNearby(p,3);
        else if(slide)breakNearby(p,1.2);
        sliding=slide;
        if(carrying||lance!=null){
            if(!has(p,LANCE)||time>=lanceEnd||p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0)release(p);
            else if(!carrying&&p.distanceToSqr(lance)<3&&MeleeCombat.visible(p,p.getEyePosition(),lance.add(0,.3,0))){
                endDrop(p);holdHash=0;holdStart=0;carrying=true;lance=null;lanceEnd=time+200;
                dropEvent=GuardianElementFx.nextId();
                GuardianElementFx.send(p,LANCE,GuardianElement.STASIS,"field_charged",p.position(),Vec3.ZERO,0,200,dropEvent);
                StasisLanceState.send(p,true,null);p.displayClientMessage(Component.literal("钻石长矛 · 攻击投掷 / 近战猛击"),true);
            }
        }
        for(var it=turrets.iterator();it.hasNext();){
            var turret=it.next();
            if(time>=turret.end||!has(p,WATCHER)||!p.level().hasChunkAt(net.minecraft.core.BlockPos.containing(turret.point))){turret.close(p);it.remove();continue;}
            if((turret.end-time)%10!=0)continue;
            LivingEntity nearest=null;
            double best=Double.POSITIVE_INFINITY;
            for(var candidate:near(p,turret.point,18)){
                if(StasisCrystalCombat.frozen(candidate))continue;
                double distance=candidate.distanceToSqr(turret.point);
                if(nearest==null||Double.compare(distance,best)<0){nearest=candidate;best=distance;}
            }
            if(nearest==null)continue;
            Vec3 aim=nearest.getBoundingBox().getCenter().subtract(turret.point).normalize();
            if(aim.lengthSqr()>.99&&bolt(p,WATCHER,turret.point,aim,null)){
                turret.publish(p,aim);
                GuardianElementFx.send(p,WATCHER,GuardianElement.STASIS,"impact_child",turret.point,aim,0,0,GuardianElementFx.nextId());
            }
        }
    }
}
