package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.ArmorStat;
import com.atlanticpho.destiny2mod.combat.SkillElementCombat;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** One selected 20E3/38E9 contact per actual source request. The nine authored
 * rays use current MC eye/look and loaded colliders as an explicit host; the
 * original main+B00/B20 and native target classifier are not fabricated.
 * This single contact is not the complete circumferential spin damage shape.
 * Zero-length heavy records never manufacture an area or stationary burn. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeBurningMaulHitActions {
    public record Event(long cast,long attack,int action,long tick,int sourceComponent,int sourceActionOffset,
        int sourceQueryOffset,int damageOverride,int ownerContextOffset) {
        public long inventoryHash(){return 2747500760L;}
    }
    public record Contact(Event event,long start,float sourceDelay,int target,Vec3 point,boolean targetQuery,
        boolean accepted,String damageContext,String collisionHost) {}
    private record Pending(ServerPlayer owner,NativeBurningMaulAttackActions.Attack attack,NativeBurningMaulHitSource.Hit source) {}
    private record Candidate(LivingEntity target,Vec3 point,Vec3 normal,double distance) {}
    private static final Map<ServerPlayer,Pending> PENDING=new WeakHashMap<>();

    // Exact original B2EF50 ray sample constants, not a filled disc or AOE.
    private static final int[][] RAYS={{0,0},{0,1},{1,0},{0,-1},{-1,0},{1,1},{1,-1},{-1,-1},{-1,1}};

    public static void begin(ServerPlayer owner,NativeBurningMaulAttackActions.Attack attack){
        var pending=new Pending(owner,attack,NativeBurningMaulHitSource.hit(attack.action()));
        if(PENDING.putIfAbsent(owner,pending)!=null)throw new IllegalStateException("Overlapping Maul source contact");
        advance(pending);
    }
    public static void ended(ServerPlayer owner,long parent){
        var p=PENDING.get(owner);if(p!=null&&p.attack().parent()==parent)PENDING.remove(owner);
        NativeBurningMaulRegions.ended(owner,parent);
        NativeBurningMaulHeavyRegions.ended(owner,parent);
    }
    private static boolean valid(Pending p){
        var owner=p.owner();var state=NativeRoamingSupers.trackingState(owner);
        return owner.isAlive()&&!owner.isRemoved()&&!owner.hasDisconnected()&&GuardianPlayerInstances.canPublish(owner)
            &&state!=null&&state.inventoryHash()==2747500760L&&state.castIdentity()==p.attack().parent();
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event){
        for(var p:List.copyOf(PENDING.values()))advance(p);
    }
    private static void advance(Pending p){
        if(PENDING.get(p.owner())!=p)return;
        if(!valid(p)){PENDING.remove(p.owner());return;}
        long now=p.owner().level().getGameTime();
        // Float seconds retain source .6/.2 bits at the MC 20Hz time boundary.
        if((now-p.attack().start())*.05f<p.source().delay())return;
        PENDING.remove(p.owner()); // actual native arm6E8 is consumed once
        contact(p,now);
    }
    private static void contact(Pending p,long now){
        var owner=p.owner();var source=p.source();var attack=p.attack();
        if(p.attack().action()==185)NativeBurningMaulHeavyRegions.begin(owner,p.attack());
        var event=new Event(attack.parent(),attack.identity(),attack.action(),now,0x80C2F285,
            source.sourceActionOffset(),source.sourceQueryOffset(),source.hasOwnDamageOverride()?0x80C2F283:-1,-1);
        if(attack.action()==182||attack.action()==184){
            NativeBurningMaulEvents.actor(owner,attack,com.atlanticpho.destiny2mod.network.BurningMaulActorPacket.HIT,
                attack.action()==182?0x80C2F30B:0x80C2F325,0,owner.position(),owner.getLookAngle(),new Vec3(0,1,0));
        }
        Candidate hit=source.hasTargetQuery()?query(owner,source):null;
        boolean accepted=false;
        if(hit!=null){
            // Existing MC health maximum remains explicit. Native source10/10,
            // 38B6 float4 multipliers and native health conversion stay unknown.
            float amount=Objects.requireNonNull(NativeRoamingSupers.profile(2747500760L)).damage();
            accepted=SkillElementCombat.hurt(owner,hit.target(),ArmorStat.SUPER,GuardianElement.SOLAR,amount,null,event);
        }
        // Both source callbacks retain this server clock. Complete the narrow MC
        // health query before source pulses so MC invulnerability cannot mask it.
        if(attack.action()==182||attack.action()==184)NativeBurningMaulRegions.begin(owner,attack);
        // Original B2EF50 always produces one result, including its invalid
        // target fallback; B357B0's damage gate does not gate A3E5C0 event5.
        // MC owns the body-physical frame for native2C3E/2E08:36 and loaded
        // collider normals. It does not pretend that pose/provider is native.
        Vec3 point=hit==null?owner.position():hit.point();
        Vec3 normal=hit==null?new Vec3(0,1,0):hit.normal(); // original source fallback normal(0,0,1,0)
        NativeBurningMaulEvents.actor(owner,attack,com.atlanticpho.destiny2mod.network.BurningMaulActorPacket.FEEDBACK,
            0x80D9087A,0,point,owner.getLookAngle(),normal);

        // Contact-qualified D871AA remains separate; this does not force bit8.
    }
    private static Candidate query(ServerPlayer owner,NativeBurningMaulHitSource.Hit source){
        var level=owner.serverLevel();Vec3 forward=owner.getLookAngle().normalize();
        Vec3 right=new Vec3(-forward.z,0,forward.x);if(right.lengthSqr()<1e-8)right=new Vec3(1,0,0);else right=right.normalize();
        Vec3 up=right.cross(forward).normalize();
        Vec3 origin=owner.getEyePosition().add(right.scale(NativeSkillMetric.blocks(source.offsetX())))
            .add(forward.scale(NativeSkillMetric.blocks(source.offsetY()))).add(up.scale(NativeSkillMetric.blocks(source.offsetZ())));
        double length=NativeSkillMetric.blocks(source.length()),x=NativeSkillMetric.blocks(source.extentX()),y=NativeSkillMetric.blocks(source.extentY());
        double backoff=NativeSkillMetric.blocks(.6000000238418579);
        Vec3 base=origin.subtract(forward.scale(backoff));Candidate best=null;
        for(var sample:RAYS){
            Vec3 v=forward.scale(length).add(right.scale(x*sample[0])).add(up.scale(y*sample[1]));
            Vec3 from=base.add(v.scale(backoff/length)),to=from.add(v);
            var block=level.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,owner));
            Vec3 end=block.getType()==HitResult.Type.MISS?to:block.getLocation();
            var bounds=new AABB(from,end).inflate(1e-6);
            for(var target:level.getEntitiesOfClass(LivingEntity.class,bounds,t->MeleeCombat.enemy(owner,t))){
                var point=target.getBoundingBox().clip(from,end);Vec3 at=target.getBoundingBox().contains(from)?from:point.orElse(null);
                if(at==null||!MeleeCombat.visible(owner,from,at))continue;
                double distance=from.distanceToSqr(at);
                if(best==null||distance<best.distance()||distance==best.distance()&&target.getId()<best.target().getId())
                    best=new Candidate(target,at,colliderNormal(target.getBoundingBox(),at,forward),distance);
            }
        }
        return best;
    }
    private static Vec3 colliderNormal(AABB box,Vec3 point,Vec3 forward){
        double min=Math.abs(point.x-box.minX);
        int closest=0;
        double d=Math.abs(point.x-box.maxX);
        if(d<min){min=d;closest=1;}
        d=Math.abs(point.y-box.minY);
        if(d<min){min=d;closest=2;}
        d=Math.abs(point.y-box.maxY);
        if(d<min){min=d;closest=3;}
        d=Math.abs(point.z-box.minZ);
        if(d<min){min=d;closest=4;}
        d=Math.abs(point.z-box.maxZ);
        if(d<min){min=d;closest=5;}
        if(!(min<1e-5))return forward.scale(-1);
        return new Vec3(closest==0?-1:closest==1?1:0,closest==2?-1:closest==3?1:0,closest==4?-1:closest==5?1:0);
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){PENDING.clear();}
    private NativeBurningMaulHitActions(){}
}
