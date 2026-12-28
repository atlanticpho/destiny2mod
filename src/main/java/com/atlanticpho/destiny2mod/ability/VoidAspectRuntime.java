package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import static com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Server-owned aspects and Twilight relics. Ranges, ammo, durations and cadence
 * are MC tuning. Source inventory text specifies the interaction and rewards. */
@EventBusSubscriber(modid="destiny2mod")
public final class VoidAspectRuntime {
    public static final long TWILIGHT=4260353955L;
    public static final int PICK_UP=481,SWING=482,HURL=483;
    private static final int DROP_TICKS=400,CARRY_TICKS=300,AMMO=6;
    private record Active(ServerPlayer owner,ServerLevel level,VoidAspectEvent event){}
    private static final Map<Long,Active> active=new LinkedHashMap<>();
    private record Relic(long id,long ready,int ammo,long expires){}
    private static final Map<ServerPlayer,Relic> carried=new IdentityHashMap<>();
    // 80C35A30 20E3+110h. Both swing variants have 0.18s contact rows.
    // 737650 tests incoming >= local separately on each side. A successful
    // contact does not manufacture a 38D6 for a row without the pointer.
    enum Attack {
        GROUND(10,true), AIR(10,false), GROUND_THROW(1,false), AIR_THROW(1,false);
        final int priority; final boolean branch;
        Attack(int priority,boolean branch){this.priority=priority;this.branch=branch;}
        boolean respondsTo(Attack incoming){return branch&&incoming.priority>=priority;}
    }
    private record Duel(long relic,ServerLevel level,ServerPlayer target,long contact,Attack attack){}
    private static final Map<ServerPlayer,Duel> duels=new IdentityHashMap<>();
    private record ReturnFlight(ServerPlayer owner,ServerLevel level,long end){}
    private static final Map<Long,ReturnFlight> flights=new HashMap<>();
    private static long now(ServerPlayer p){return p.level().getGameTime();}
    private static void send(ServerPlayer p,VoidAspectEvent event){
        if(!p.isFakePlayer()&&!p.hasDisconnected()&&p.connection.hasChannel(VoidAspectEvent.TYPE))NetworkHandler.sendToClientPlayer(event,p);
    }
    private static void broadcast(Active a,VoidAspectEvent event){
        if(a.event.kind()==AXE||event.kind()==STOP){
            for(var viewer:a.level.players())send(viewer,event);
        }else NetworkHandler.sendToTrackingEntityAndSelf(event,a.owner);
    }
    static void show(ServerPlayer p,long id,VoidAspectEvent.Kind kind,long end,Vec3 point,Vec3 axis,int target,float value){
        var event=new VoidAspectEvent(id,p.getId(),p.getUUID(),kind,now(p),end,point,axis,target,value);
        var state=new Active(p,p.serverLevel(),event);
        active.put(id,state);broadcast(state,event);
    }
    static void stop(long id){
        var a=active.remove(id);if(a==null)return;
        var v=a.event;
        broadcast(a,new VoidAspectEvent(id,v.owner(),v.uuid(),STOP,v.start(),v.end(),v.point(),v.axis(),-1,0));
    }
    static void flash(ServerPlayer p,VoidAspectEvent.Kind kind,int duration,Vec3 at,Vec3 direction,int target,float value){
        var event=new VoidAspectEvent(GuardianElementFx.nextId(),p.getId(),p.getUUID(),kind,now(p),now(p)+duration,at,direction,target,value);
        NetworkHandler.sendToTrackingEntityAndSelf(event,p);
    }
    static void link(ServerPlayer p,Vec3 at,LivingEntity target,boolean fromHand,int ticks){
        flash(p,TETHER,ticks,at,Vec3.ZERO,target.getId(),fromHand?1:0);
    }
    static void drop(ServerPlayer p,Vec3 point,Vec3 normal,Vec3 flight){
        Vec3 start=point.add(normal.scale(.12)).add(0,.08,0);
        var floor=p.level().clip(new ClipContext(start,start.add(0,-8,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
        if(floor.getType()==HitResult.Type.MISS)return;
        Vec3 landing=landingPoint(p,floor.getLocation());
        // AXE is a floor contact. Keep the azimuth of the throw even when the
        // collision normal points straight up, independent of later camera turns.
        Vec3 across=new Vec3(flight.z,0,-flight.x).normalize();
        if(across.lengthSqr()==0)across=new Vec3(1,0,0);
        show(p,GuardianElementFx.nextId(),AXE,now(p)+DROP_TICKS,landing,across,-1,AMMO);
    }
    // MC placement only. Keep the damage/impact at contact, but separate the
    // recoverable props from outstretched mob arms and other axes at that hit.
    private static Vec3 landingPoint(ServerPlayer p,Vec3 base){
        if(clearLanding(p,base))return base;
        var level=p.serverLevel();
        Vec3 sight=base.subtract(p.position()).multiply(1,0,1).normalize();
        if(sight.lengthSqr()==0)sight=new Vec3(0,0,1);
        Vec3 side=new Vec3(sight.z,0,-sight.x);
        var from=base.add(0,.9,0);
        for(int ring=1;ring<=2;ring++){
            double radius=ring==1?1.35:2.15;
            for(int i=0;i<8;i++){
                // Prefer either side as seen from the thrower.
                int octant=switch(i){case 0->0;case 1->4;case 2->1;case 3->3;case 4->7;case 5->5;case 6->2;default->6;};
                double a=octant*Math.PI/4;
                var probe=from.add(side.scale(radius*Math.cos(a))).add(sight.scale(radius*Math.sin(a)));
                if(!level.hasChunkAt(BlockPos.containing(probe))||!level.getWorldBorder().isWithinBounds(BlockPos.containing(probe)))continue;
                if(level.clip(new ClipContext(from,probe,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getType()!=HitResult.Type.MISS)continue;
                var ground=level.clip(new ClipContext(probe,probe.add(0,-1.8,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
                if(ground.getType()!=HitResult.Type.BLOCK)continue;
                var at=ground.getLocation();
                if(clearLanding(p,at))return at;
            }
        }
        // A confined impact still produces its pickup at the original floor.
        return base;
    }
    private static boolean clearLanding(ServerPlayer p,Vec3 at){
        var level=p.serverLevel();
        // Cover the embedded head and the raised, tilted haft of 80C35A08.
        var prop=new AABB(at.x-.5,at.y,at.z-.5,at.x+.5,at.y+1.82,at.z+.5);
        if(!level.noCollision(prop)||!level.getEntitiesOfClass(LivingEntity.class,prop.inflate(.30,0,.30),
                e->e.isAlive()&&!e.isSpectator()).isEmpty())return false;
        for(var a:active.values())if(a.level==level&&a.event.kind()==AXE&&a.event.end()>now(p)
                &&a.event.point().distanceToSqr(at)<1.05*1.05)return false;
        return true;
    }
    private static boolean valid(ServerPlayer p){return !p.hasDisconnected()&&!p.isRemoved()&&p.isAlive()&&!p.isSpectator();}
    public static boolean holding(ServerPlayer p){return carried.containsKey(p);}
    @SubscribeEvent
    public static void incoming(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event){
        if(!(event.getEntity() instanceof ServerPlayer p)||event.getAmount()<=0||event.isCanceled())return;
        var item=carried.get(p);
        if(item==null||!NativeTwilightAdjustment.applies(event.getSource()))return;
        var state=active.get(item.id);
        long tick=now(p);
        if(state==null||state.level!=p.level()||tick>=state.event.end())return;
        event.setAmount(event.getAmount()*NativeTwilightAdjustment.multiplier(tick-(item.expires-CARRY_TICKS)));
    }
    // 80C35A12 transition to state 0 spawns 80C35E5D. Invalidating
    // a world/player does not perform that transition.
    private static void released(Active state){
        if(state!=null&&state.event.kind()==CARRY&&state.owner.level()==state.level&&valid(state.owner))
            broadcast(state,new VoidAspectEvent(state.event.id(),state.event.owner(),state.event.uuid(),
                    RELEASE,now(state.owner),now(state.owner)+20,state.owner.getEyePosition(),state.owner.getLookAngle(),-1,
                    Math.max(0,state.event.end()-now(state.owner))/20f));
    }
    private static void finish(ServerPlayer p,Active state){
        // RELEASE supersedes CARRY on the same id. A following STOP would
        // erase a queued event when the render clock is behind the server.
        duels.remove(p);
        carried.remove(p);
        active.remove(state.event.id());
        released(state);
    }
    private static void release(ServerPlayer p){
        duels.remove(p);
        var relic=carried.remove(p);if(relic!=null)stop(relic.id);
    }
    private static void pickup(ServerPlayer p){
        if(holding(p)||VoidPassives.draining(p)||VoidGrenadeCharge.holding(p)||
                p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0||p.getData(ModAttachmentTypes.ARC_BUSY.get())>0)return;
        Active nearest=null;double best=3*3;
        for(var a:active.values()){
            if(a.event.kind()!=AXE||a.level!=p.level()||a.owner.level()!=a.level||now(p)>=a.event.end()||!valid(a.owner)||!NativeGrenadeGameplay.healingAlly(a.owner,p))continue;
            Vec3 c=a.event.point().add(0,.65,0);
            double d=p.getEyePosition().distanceToSqr(c);
            if(d<best&&MeleeCombat.visible(p,p.getEyePosition(),c)){nearest=a;best=d;}
        }
        if(nearest==null)return;
        stop(nearest.event.id());
        long id=GuardianElementFx.nextId();
        carried.put(p,new Relic(id,now(p)+4,AMMO,now(p)+CARRY_TICKS));
        show(p,id,CARRY,now(p)+CARRY_TICKS,p.position(),p.getLookAngle(),-1,AMMO);
    }
    public static void request(ServerPlayer p,int slot){
        if(!valid(p))return;
        if(slot==PICK_UP){pickup(p);return;}
        var relic=carried.get(p);if(relic==null||relic.ammo<=0||now(p)<relic.ready)return;
        var state=active.get(relic.id);
        if(state==null||state.level!=p.level()){release(p);return;}
        if(now(p)>=state.event.end()){finish(p,state);return;}
        var eye=p.getEyePosition();var look=p.getLookAngle();
        // 80C35A30 +0x688 / +0x698. Match support at input acceptance,
        // independently of vertical velocity and later landing.
        boolean supported=p.onGround()||p.verticalCollisionBelow;
        if(slot==SWING){
            int ammo=relic.ammo-1;
            // Keep the final paid strike visible through its authored attack
            // window. No input may spend the exhausted relic a second time.
            int duration=supported?10:14;
            long end=ammo==0?Math.min(state.event.end(),now(p)+duration):state.event.end();
            carried.put(p,new Relic(relic.id,now(p)+(supported?11:14),ammo,relic.expires));
            show(p,relic.id,CARRY,end,p.position(),look,-1,ammo);
            flash(p,supported?SLASH:AIR_SLASH,supported?10:14,eye,look,-1,ammo);
            p.swing(net.minecraft.world.InteractionHand.MAIN_HAND,true);
            ServerPlayer opponent=null;
            double nearest=Double.POSITIVE_INFINITY;
            for(var t:p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(4),e->MeleeCombat.enemy(p,e))){
                var delta=t.getBoundingBox().getCenter().subtract(eye);
                if(delta.lengthSqr()>16||delta.normalize().dot(look)<=.35||!MeleeCombat.visible(p,eye,eye.add(delta)))continue;
                if(t instanceof ServerPlayer other&&holding(other)&&now(other)<carried.get(other).expires){
                    if(delta.lengthSqr()<nearest){
                        if(opponent!=null)strike(p,opponent,14);
                        opponent=other;nearest=delta.lengthSqr();
                    }else strike(p,other,14);
                }else strike(p,t,14);
            }
            if(opponent!=null){
                var attack=supported?Attack.GROUND:Attack.AIR;
                var prior=duels.get(opponent);
                if(prior!=null&&prior.target==p&&prior.level==p.level()&&now(p)<prior.contact
                        &&carried.get(opponent).id==prior.relic&&(attack.respondsTo(prior.attack)||prior.attack.respondsTo(attack))){
                    duels.remove(opponent);
                    var point=p.getBoundingBox().getCenter().lerp(opponent.getBoundingBox().getCenter(),.5);
                    if(attack.respondsTo(prior.attack))clash(p,point,opponent);
                    if(prior.attack.respondsTo(attack))clash(opponent,point,p);
                }else duels.put(p,new Duel(relic.id,p.serverLevel(),opponent,now(p)+4,attack));
            }
        }else if(slot==HURL){
            var profile=NativeSuperGameplay.profile(TWILIGHT);
            var payload=new GuardianSkillProjectileEntity.Payload("super",GuardianElement.VOID,profile.damage(),0,0,
                    profile.flightTicks(),profile.gravity(),1,0,0,0,0,0,false,0,false,profile.trackingRadius(),profile.trackingTurn(),0);
            long id=GuardianElementFx.nextId();
            // Spawn can synchronously collide before returning.
            flights.put(id,new ReturnFlight(p,p.serverLevel(),now(p)+profile.flightTicks()+1));
            var axe=GuardianSkillProjectileEntity.spawn(p,TWILIGHT,eye.add(look.scale(.25)),look.scale(profile.speed()),payload,id);
            if(axe==null&&flights.remove(id)!=null)return;
            finish(p,state);
            flash(p,supported?THROW:AIR_THROW,22,eye,look,-1,0);
            p.swing(net.minecraft.world.InteractionHand.MAIN_HAND,true);
        }
    }
    private static void clash(ServerPlayer p,Vec3 point,ServerPlayer target){
        flash(p,CLASH,24,point,target.position().subtract(p.position()).normalize(),target.getId(),0);
        var item=carried.get(p);
        carried.put(p,new Relic(item.id,now(p)+24,item.ammo,item.expires));
        if(item.ammo==0){
            show(p,item.id,CARRY,Math.min(now(p)+24,item.expires),p.position(),p.getLookAngle(),-1,0);
        }
    }
    private static void strike(ServerPlayer p,LivingEntity target,float damage){
        if(SkillElementCombat.hurt(p,target,ArmorStat.SUPER,GuardianElement.VOID,damage,null)&&target.isAlive())
            SkillElementCombat.weaken(p,target,ArmorStat.SUPER,100);
    }
    static boolean returned(ServerPlayer p,GuardianSkillProjectileEntity entity,Vec3 point){
        var flight=flights.get(entity.castIdentity());
        if(flight==null||flight.owner!=p||flight.level!=p.level())return false;
        flights.remove(entity.castIdentity());
        if(!valid(p)||now(p)>flight.end)return true;
        var profile=NativeSuperGameplay.profile(TWILIGHT);
        double radius=profile.radius();
        var from=point.add(entity.surfaceNormal().scale(.06));
        GuardianElementFx.send(p,TWILIGHT,GuardianElement.VOID,"void_contact",point,entity.surfaceNormal(),(float)radius,1,GuardianElementFx.nextId());
        double diameter=2d*radius;
        for(var target:p.serverLevel().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(point,diameter,diameter,diameter),t->MeleeCombat.enemy(p,t))){
            if(target.getBoundingBox().distanceToSqr(point)<=radius*radius&&MeleeCombat.visible(p,from,target.getBoundingBox().getCenter()))
                strike(p,target,profile.damage());
        }
        return true;
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        for(var it=duels.entrySet().iterator();it.hasNext();){
            var entry=it.next();var p=entry.getKey();var d=entry.getValue();
            var item=carried.get(p);
            if(!valid(p)||item==null||item.id!=d.relic||now(p)>=item.expires||p.level()!=d.level||!valid(d.target)||d.target.level()!=d.level){it.remove();continue;}
            if(now(p)<d.contact)continue;
            it.remove();
            if(MeleeCombat.enemy(p,d.target)&&p.distanceToSqr(d.target)<=16&&
                    MeleeCombat.visible(p,p.getEyePosition(),d.target.getBoundingBox().getCenter()))strike(p,d.target,14);
        }
        active.values().removeIf(a->{
            if(a.level.getGameTime()>=a.event.end()){released(a);return true;}
            if(valid(a.owner)&&a.owner.level()==a.level&&
                    (a.event.kind()!=AXE||a.level.hasChunkAt(BlockPos.containing(a.event.point()))))return false;
            var v=a.event;
            broadcast(a,new VoidAspectEvent(v.id(),v.owner(),v.uuid(),STOP,v.start(),v.end(),v.point(),v.axis(),-1,0));return true;
        });
        carried.entrySet().removeIf(r->!active.containsKey(r.getValue().id));
        flights.values().removeIf(f->!valid(f.owner)||f.owner.level()!=f.level||f.level.getGameTime()>f.end);
    }
    private static void syncDrops(ServerPlayer viewer){
        for(var a:active.values())if(a.event.kind()==AXE&&viewer.level()==a.level&&a.event.end()>now(viewer))send(viewer,a.event);
    }
    @SubscribeEvent public static void join(PlayerEvent.PlayerLoggedInEvent e){
        if(e.getEntity() instanceof ServerPlayer p)syncDrops(p);
    }
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){
        if(e.getEntity() instanceof ServerPlayer p)syncDrops(p);
    }
    @SubscribeEvent public static void tracking(PlayerEvent.StartTracking e){
        if(e.getEntity() instanceof ServerPlayer p&&e.getTarget() instanceof ServerPlayer owner)
            for(var a:active.values())if(a.owner==owner&&p.level()==a.level)send(p,a.event);
    }
    static void clear(ServerPlayer p){
        release(p);
        flights.values().removeIf(f->f.owner==p);
        for(var a:List.copyOf(active.values()))if(a.owner==p)stop(a.event.id());
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent e){
        active.clear();duels.clear();carried.clear();flights.clear();
    }
    private VoidAspectRuntime(){}
}
