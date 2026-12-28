package com.atlanticpho.destiny2mod.combat;

import com.atlanticpho.destiny2mod.ability.MeleeCombat;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.perk.SharedPerkEffects;
import java.util.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Server-owned tap/hold/recall and reflected bolts. The item display uses the
 * actual Praxic mesh; flight speed, release point and homing are MC adapters. */
@EventBusSubscriber(modid="destiny2mod")
public final class PraxicBladeCombat {
    private static final Map<UUID,State> STATES=new HashMap<>();
    private static final class State {
        final ServerPlayer owner;final ItemStack stack;final String instance;final int slot;final net.minecraft.server.level.ServerLevel level;
        long pressed=-1,launchAt=-1,chainUntil=-1;int lightChain,age,hits;
        boolean held,charged,returning,recallPending;ShotContext shot;Vec3 position,direction,origin;
        Display.ItemDisplay display;final Set<Integer> struck=new HashSet<>();
        State(ServerPlayer p){owner=p;level=p.serverLevel();stack=p.getMainHandItem();instance=ShotContext.ensureWeaponId(stack);slot=p.getInventory().selected;}
    }
    private static boolean weapon(ServerPlayer p){return RenegadesExotics.is(p.getMainHandItem(),RenegadesExotics.PRAXIC);}
    private static boolean valid(State s){return s.owner.isAlive()&&!s.owner.isSpectator()&&!s.owner.hasDisconnected()
        &&s.owner.level()==s.level&&s.owner.getInventory().selected==s.slot&&s.owner.getMainHandItem()==s.stack
        &&ShotContext.weaponId(s.stack).equals(s.instance)&&weapon(s.owner)
        &&(s.display==null||s.display.level()==s.owner.level());}
    private static State state(ServerPlayer p){var s=STATES.get(p.getUUID());
        if(s!=null&&!valid(s)){clear(s);STATES.remove(p.getUUID());s=null;}
        if(s==null&&weapon(p)&&p.isAlive()&&!p.isSpectator()){s=new State(p);STATES.put(p.getUUID(),s);}return s;}
    public static boolean away(ServerPlayer p){var s=STATES.get(p.getUUID());return s!=null&&valid(s)&&s.display!=null;}
    static boolean committed(ServerPlayer p){
        var s=STATES.get(p.getUUID());
        return s!=null&&valid(s)&&(s.display!=null||s.launchAt>=0);
    }
    public record Flight(boolean away,boolean charged,boolean returning,int hits,Vec3 position,Vec3 origin){}
    public static Flight flightState(ServerPlayer p){var s=STATES.get(p.getUUID());return s==null||!valid(s)?new Flight(false,false,false,0,null,null):new Flight(away(p),s.charged,s.returning,s.hits,s.position,s.origin);}
    public static void recall(ServerPlayer p){var s=STATES.get(p.getUUID());if(s!=null&&committed(p)){
        s.held=false;
        if(s.display==null||s.age==0)s.recallPending=true;
        else s.returning=true;
    }}
    public static void heavy(ServerPlayer p,boolean down){
        var s=state(p);if(s==null)return;long now=p.level().getGameTime();
        if(down){
            if(s.held)return;
            if(committed(p)){recall(p);return;}
            if(s.lightChain>=3&&now<=s.chainUntil){
                if(SourceSwordCombat.attack(p,true))s.lightChain=0;return;
            }
            s.held=true;s.pressed=now;
        }else{
            boolean wasHeld=s.held;s.held=false;
            if(committed(p)){if(s.charged)recall(p);return;}
            if(wasHeld&&s.pressed>=0){
                boolean charge=now-s.pressed>=12;
                s.pressed=-1;
                SourceSwordCombat.praxicAction(p,charge?"throw_charged":"throw_tracking");
            }
        }
    }
    public static void started(ServerPlayer p,String key,ShotContext shot,double duration,double reset){
        if(!weapon(p))return;var s=state(p);if(s==null)return;long now=p.level().getGameTime();
        if(key.startsWith("light_")||key.startsWith("air_light_")){
            s.lightChain=now<=s.chainUntil?s.lightChain+1:1;
            s.chainUntil=now+(long)Math.ceil((duration+reset)*20);
            return;
        }
        s.lightChain=0;
        if(!key.startsWith("throw_"))return;
        s.charged=key.equals("throw_charged");s.returning=false;s.recallPending=false;s.shot=shot;
        // Source pose owns the visible windup; this explicit adapter schedules
        // projectile release inside it rather than launching on mouse-down.
        s.launchAt=now+Math.max(1,Math.round(duration*20*.35));
    }
    private static void flag(State s,boolean out){
        var tag=SharedPerkEffects.state(s.stack);tag.putBoolean("renegades_praxic_out",out);
        s.stack.set(ModDataComponents.PERK_ACTIVE.get(),tag);s.owner.inventoryMenu.broadcastChanges();
    }
    private static void launch(State s){
        var p=s.owner;s.position=p.getEyePosition().add(p.getLookAngle().scale(.6));s.direction=p.getLookAngle();s.origin=p.getEyePosition();
        s.age=0;s.hits=0;s.struck.clear();s.launchAt=-1;
        var display=EntityType.ITEM_DISPLAY.create(p.serverLevel());if(display==null){clear(s);return;}
        CompoundTag nbt=new CompoundTag();nbt.put("item",s.stack.save(p.registryAccess()));
        nbt.putString("item_display","fixed");nbt.putInt("teleport_duration",1);
        // FIXED holds the blade upright. Lay its long axis in the spin plane
        // before applying display yaw so it sweeps instead of spinning in place.
        var rotation=new org.joml.Quaternionf().rotationZ((float)(Math.PI/2));
        var transform=new com.mojang.math.Transformation(null,rotation,null,null);
        nbt.put("transformation",com.mojang.math.Transformation.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE,transform).getOrThrow());
        display.load(nbt);display.setPos(s.position);
        if(!p.serverLevel().addFreshEntity(display)){clear(s);return;}
        s.display=display;flag(s,true);
    }
    private static void clear(State s){
        boolean visible=s.display!=null;
        if(visible)s.display.discard();
        s.display=null;s.launchAt=-1;s.pressed=-1;s.held=false;
        s.charged=s.returning=s.recallPending=false;
        s.age=s.hits=0;s.struck.clear();s.position=s.direction=s.origin=null;s.shot=null;
        if(visible)flag(s,false);
    }
    private static void flight(State s){
        var p=s.owner;
        if(s.display.isRemoved()){clear(s);return;}
        s.age++;
        if(s.recallPending&&s.age>1||!s.charged&&(s.hits>=5||s.age>55))s.returning=true;
        Vec3 previous=s.position,goal=p.getEyePosition().add(0,-.35,0);
        if(!s.returning){
            if(!s.charged){
                var target=p.level().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(previous,28,28,28),
                    e->RenegadesExotics.enemy(p,e)&&!s.struck.contains(e.getId())&&s.direction.dot(e.getBoundingBox().getCenter().subtract(previous))>0
                        &&p.level().clip(new ClipContext(previous,e.getBoundingBox().getCenter(),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getType()==HitResult.Type.MISS).stream()
                    .min(Comparator.comparingDouble(e->e.distanceToSqr(previous))).orElse(null);
                if(target!=null)s.direction=s.direction.scale(.5).add(target.getBoundingBox().getCenter().subtract(previous).normalize().scale(.5)).normalize();

            }else if((!s.held&&s.age>1)||s.age>80)s.returning=true;
        }
        Vec3 delta=s.returning?goal.subtract(previous).normalize().scale(1.2):s.direction.scale(s.charged?1.1:.65);
        if(!s.returning&&s.charged)delta=s.direction.scale(Math.clamp(24-previous.distanceTo(s.origin),0,1.1));
        if(s.returning&&previous.distanceToSqr(goal)<=1.2*1.2){clear(s);return;}
        Vec3 next=previous.add(delta);
        if(!s.returning){
            var block=p.level().clip(new ClipContext(previous,next,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
            if(block.getType()!=HitResult.Type.MISS){next=block.getLocation();s.returning=true;}
            for(var target:p.level().getEntitiesOfClass(LivingEntity.class,new AABB(previous,next).inflate(.55),e->RenegadesExotics.enemy(p,e)&&!s.struck.contains(e.getId()))){
                if(target.getBoundingBox().inflate(.35).clip(previous,next).isEmpty()&&!target.getBoundingBox().inflate(.35).contains(previous))continue;
                if(!s.charged&&s.hits>=5)break;
                s.struck.add(target.getId());s.hits++;
                float damage=GunDataAccess.gunData(s.stack).orElseThrow().getBulletData().getDamageAmount()*(s.charged?2:1);
                damage*=RenegadesExotics.swordTargetMultiplier(s.shot.weaponSnapshot(),target);
                if(target.hurt(s.shot.damageSource(p.damageSources().playerAttack(p),false),damage))
                    com.atlanticpho.destiny2mod.perk.WeaponPerkEvents.onHit(p,s.shot,target);
            }
        }
        s.position=next;s.display.setPos(next);s.display.setYRot((float)Math.toDegrees(Math.atan2(-s.direction.x,s.direction.z))+s.age*(s.charged?24:45));
        s.display.setXRot((float)-Math.toDegrees(Math.asin(Math.clamp(s.direction.y,-1,1))));
        if(s.returning&&s.age>200)clear(s);
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p))return;var s=STATES.get(p.getUUID());if(s==null)return;
        if(!valid(s)){clear(s);STATES.remove(p.getUUID());return;}
        long now=p.level().getGameTime();
        if(s.held&&s.pressed>=0&&now-s.pressed>=12&&!committed(p)){
            if(SourceSwordCombat.praxicAction(p,"throw_charged"))s.pressed=-1;
        }
        if(s.launchAt>=0&&now>=s.launchAt)launch(s);
        if(s.display!=null)flight(s);
    }
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOW) public static void reflect(LivingIncomingDamageEvent event){
        if(event.isCanceled()||!(event.getEntity() instanceof ServerPlayer p)||!weapon(p)||!SourceSwordCombat.guarding(p)
            ||away(p)||!event.getSource().is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE)
            ||event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_SHIELD))return;
        Vec3 source=event.getSource().getSourcePosition();if(source==null||p.getLookAngle().dot(source.subtract(p.getEyePosition()).normalize())<=0)return;
        float amount=event.getOriginalAmount();event.setCanceled(true);
        if(event.getSource().getDirectEntity() instanceof Projectile projectile)projectile.discard();
        Vec3 start=p.getEyePosition(),end=start.add(p.getLookAngle().scale(48));
        var wall=p.level().clip(new ClipContext(start,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
        if(wall.getType()!=HitResult.Type.MISS)end=wall.getLocation();
        var hit=net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(p.level(),p,start,end,
            new AABB(start,end).inflate(.25),e->e instanceof LivingEntity living&&RenegadesExotics.enemy(p,living),.25f);
        if(hit!=null)end=hit.getLocation();
        Vec3 delta=end.subtract(start);
        // Light bolt delivery uses a fresh sword shot identity, not the incoming
        // attacker's damage type; directional block and line of sight are real.
        var shot=ShotContext.capture(p,p.getMainHandItem());
        for(int i=0;i<16;i++){var v=start.add(delta.scale(i/16.0));p.serverLevel().sendParticles(ParticleTypes.END_ROD,v.x,v.y,v.z,1,0,0,0,0);}
        if(hit!=null&&hit.getEntity() instanceof LivingEntity target
            &&target.hurt(shot.damageSource(p.damageSources().playerAttack(p),false),Math.max(2,amount)))
            com.atlanticpho.destiny2mod.perk.WeaponPerkEvents.onHit(p,shot,target);
    }
    @SubscribeEvent public static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event){
        var s=STATES.remove(event.getEntity().getUUID());if(s!=null)clear(s);
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){STATES.values().forEach(PraxicBladeCombat::clear);STATES.clear();}
    private PraxicBladeCombat(){}
}
