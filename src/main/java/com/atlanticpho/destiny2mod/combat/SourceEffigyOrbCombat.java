package com.atlanticpho.destiny2mod.combat;
import com.atlanticpho.destiny2mod.network.ServerEffigyAction;
import com.atlanticpho.destiny2mod.network.ServerEffigyAction.Move;

import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.item.SourceEffigyOrbItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.perk.*;
import java.util.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.tick.*;

/** Published Evolution parameters with explicit MC relic/inventory adapters.
 * Source timings and MC tick rounding documented in RELIC_DISPATCH_2026-12-19.md. */
@EventBusSubscriber(modid="destiny2mod")
public final class SourceEffigyOrbCombat {
    // 245298 cradle_orb_spawner (80C30DC0 +2148) action scalar 5.0.
    // State entry arms condition 1 independently of the work-3 spawn result.
    public static final int ENERGY=30,GROUND_TICKS=600,SPAWN_COOLDOWN_TICKS=100,
        LIGHT_TICKS=10,FIELD_TICKS=6,IDLE_DRAIN_TICKS=20,GUARD_DRAIN_TICKS=5;
    // 245298 80CEF7DC, 808020E3 +0x100. Keep contact on the first server
    // tick at or after the authored time. A6FE8ACA's air leg is ground-gated.
    private static int contactTicks(int millis){return (millis+49)/50;}
    private static final int AIR_LIGHT=contactTicks(200),GROUND_LIGHT=contactTicks(300);
    public static final int LIFT_TICKS=contactTicks(400),SLAM_TICKS=contactTicks(630);
    // 80CEF7DA/DB and 80CEF830. Mapping the airborne variant and scaling
    // PvE/PvP damage are MC decisions, not native executable coefficients.
    private static final float MC_PVE=.9f;
    private static float lightDamage(boolean air,boolean pvp){
        return pvp?(air?112.5f:150f):(air?225:300)*MC_PVE;
    }
    public static final double FIELD_RADIUS=5,LIGHT_REACH=3;
    private static final ResourceLocation GUN=ResourceLocation.parse("destiny2_gunpack:weapon_1363238943");
    private record Guard(String instance,long until){}
    private static final Map<UUID,Guard> GUARDS=new HashMap<>();
    private static final Map<LivingEntity,Long> DISORIENTED=new WeakHashMap<>();
    private SourceEffigyOrbCombat(){}
    public static CompoundTag data(ItemStack orb){return orb.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();}
    private static void save(ItemStack orb,CompoundTag tag){
        // Accepted sphere damage may advance the catalyst in the nested source
        // gun. A previously captured action/drain tag must not overwrite that
        // independently committed weapon progress on the same server tick.
        var latest=data(orb);if(tag.contains("effigy_stowed")&&latest.contains("effigy_stowed"))tag.put("effigy_stowed",latest.get("effigy_stowed").copy());
        orb.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));
    }
    private static boolean valid(ItemStack orb){return valid(orb,data(orb));}
    private static boolean valid(ItemStack orb,CompoundTag t){return orb.getItem() instanceof SourceEffigyOrbItem&&t.getInt("effigy_schema")==2&&t.hasUUID("effigy_creator")&&!ShotContext.weaponId(orb).isEmpty();}
    public static boolean holding(Player player){return player.getMainHandItem().getItem() instanceof SourceEffigyOrbItem;}
    public static float energyFraction(ItemStack orb){return Math.clamp(orb.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)/(float)ENERGY,0,1);}
    public static boolean guardVisual(LivingEntity owner){
        var orb=owner.getMainHandItem();var tag=data(orb);
        return orb.getItem() instanceof SourceEffigyOrbItem&&owner.isAlive()&&!owner.isSpectator()
            &&tag.getBoolean("effigy_guarding")&&tag.getLong("effigy_guard_until")>=owner.level().getGameTime();
    }
    public static boolean guarding(ServerPlayer player){
        var g=GUARDS.get(player.getUUID());var orb=player.getMainHandItem();
        return holding(player)&&player.isAlive()&&!player.isSpectator()&&!player.isPassenger()
            &&player.getData(ModAttachmentTypes.ARC_BUSY.get())<=0&&player.getData(ModAttachmentTypes.SUPER_ACTIVE.get())<=0
            &&orb.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)>1
            &&g!=null&&g.instance.equals(ShotContext.weaponId(orb))&&g.until>=player.level().getGameTime();
    }
    /** Source fixed intrinsic also covers owned stacks predating fixed-plug
     * migration, without granting this intrinsic to a different weapon. */
    public static boolean transmutation(ShotContext shot){
        var state=SharedPerkEffects.state(shot.weaponSnapshot());
        if(state.getBoolean("batch_exotic_secondary")||state.getBoolean("batch_perk_splash"))return false;
        var weapon=shot.weaponSnapshot();
        var gun=IGun.getIGunOrNull(weapon);
        if(gun==null||!GUN.equals(gun.getGunId(weapon)))return false;
        var selected=weapon.get(ModDataComponents.WEAPON_PERK_DATA.get());
        if(selected!=null&&selected.archetype()!=null)
            return TraitEffects.sourceSlot(selected.archetype(),1657401727L);
        return TraitEffects.identity(WeaponPerkRegistry.firstSlots(GUN,Rarity.EXOTIC),"",1657401727L);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void killed(LivingDeathEvent event){
        if(event.isCanceled()||event.getEntity().level().isClientSide()||event.getEntity().getTags().contains("D2RangeTarget")
            ||!(event.getSource() instanceof ShotContext.GunDamageSource source)
            ||!(source.getEntity() instanceof ServerPlayer player)||!source.shot().shooterId().equals(player.getUUID()))return;
        spawn(player,source.shot(),event.getEntity());
    }
    /** One accepted weapon death. Repeated delivery must not create a second relic. */
    public static void spawn(ServerPlayer owner,ShotContext shot,LivingEntity dead){
        // MC maps final-blow victims onto hostile living actors. A display,
        // spectator or protected ally must not consume the owner's next orb.
        if(!dead.isDeadOrDying()||dead instanceof net.minecraft.world.entity.decoration.ArmorStand
            ||!opponent(owner,dead)||!shot.shooterId().equals(owner.getUUID())||owner.level()!=dead.level()||dead.getTags().contains("D2RangeTarget")||dead.getPersistentData().getBoolean("effigy_sphere_spawned"))return;
        long now=owner.level().getGameTime();var state=owner.getPersistentData();
        if(!transmutation(shot))return;
        // Consume this eligible death before dispatching ItemEntity join events. A rejected
        // or reentrant delivery cannot be replayed as a new kill when the timer expires.
        var victim=dead.getPersistentData();
        if(victim.getBoolean("effigy_sphere_processed"))return;
        victim.putBoolean("effigy_sphere_processed",true);
        if(state.getLong("effigy_sphere_cooldown")>now)return;
        var orb=new ItemStack(com.atlanticpho.destiny2mod.registry.ModRegistry.EFFIGY_ORB.get());
        ShotContext.ensureWeaponId(orb);orb.set(ModDataComponents.GUN_AMMO.get(),ENERGY);
        orb.set(ModDataComponents.RARITY.get(),shot.weaponSnapshot().getOrDefault(ModDataComponents.RARITY.get(),Rarity.EXOTIC));
        var tag=new CompoundTag();tag.putInt("effigy_schema",2);tag.putUUID("effigy_creator",owner.getUUID());
        tag.putString("effigy_team",owner.getTeam()==null?"":owner.getTeam().getName());tag.putString("effigy_source_weapon",shot.weaponId());
        tag.putInt("effigy_light",shot.playerLight());tag.putLong("effigy_ground_until",now+GROUND_TICKS);save(orb,tag);
        var entity=new ItemEntity(owner.level(),dead.getX(),dead.getY()+.3,dead.getZ(),orb);entity.setPickUpDelay(10);
        // 008E5070 enters state 232. Its work-3 return is ignored at 008E0EA7,
        // and condition 1 is then armed at 008E534E. Reserve the state before
        // MC join callbacks so reentrant kills cannot enter the same state twice.
        state.putLong("effigy_sphere_cooldown",now+SPAWN_COOLDOWN_TICKS);
        if(owner.level().addFreshEntity(entity))victim.putBoolean("effigy_sphere_spawned",true);
    }
    private static boolean available(Player player,ItemStack orb){
        if(!valid(orb)||!player.isAlive()||player.isSpectator()||holding(player)||player.isPassenger()
            ||player.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0||player.getData(ModAttachmentTypes.ARC_BUSY.get())>0)return false;
        var tag=data(orb);String team=tag.getString("effigy_team");
        return tag.getLong("effigy_ground_until")>player.level().getGameTime()
            &&(tag.getUUID("effigy_creator").equals(player.getUUID())||team.isEmpty()||player.getTeam()!=null&&team.equals(player.getTeam().getName()));
    }
    /** Relics temporarily occupy the selected hand, even with a full inventory.
     * Save the old weapon and restore it exactly once on consume/stow. */
    public static boolean pickUp(ServerPlayer player,ItemEntity entity){
        if(entity.hasPickUpDelay()||!available(player,entity.getItem())||!player.hasLineOfSight(entity))return false;
        var orb=entity.getItem().copy();var tag=data(orb);var old=player.getMainHandItem();
        if(!old.isEmpty())tag.put("effigy_stowed",old.save(player.registryAccess()));
        tag.putLong("effigy_pickup_tick",player.level().getGameTime());tag.putBoolean("effigy_picked",true);tag.putLong("effigy_drain",player.level().getGameTime()+IDLE_DRAIN_TICKS);
        save(orb,tag);player.take(entity,entity.getItem().getCount());entity.discard();
        player.getInventory().setItem(player.getInventory().selected,orb);sync(player);return true;
    }
    private static void sync(ServerPlayer player){player.getInventory().setChanged();player.inventoryMenu.broadcastChanges();}
    private static void finish(ServerPlayer player,ItemStack orb){
        if(orb.isEmpty()||!(orb.getItem() instanceof SourceEffigyOrbItem))return;

        var old=ItemStack.parseOptional(player.registryAccess(),data(orb).getCompound("effigy_stowed"));
        int slot=-1;for(int i=0;i<player.getInventory().getContainerSize();i++)if(player.getInventory().getItem(i)==orb){slot=i;break;}
        GUARDS.remove(player.getUUID());orb.shrink(orb.getCount());
        if(!old.isEmpty()){
            if(slot>=0)player.getInventory().setItem(slot,old);
            else if(!player.getInventory().add(old))player.drop(old,false);
        }
        sync(player);
    }
    public static void clear(ServerPlayer player){
        GUARDS.remove(player.getUUID());
        for(int i=0;i<player.getInventory().getContainerSize();i++){
            var orb=player.getInventory().getItem(i);if(orb.getItem() instanceof SourceEffigyOrbItem)finish(player,orb);
        }
        var carried=player.containerMenu.getCarried();
        if(carried.getItem() instanceof SourceEffigyOrbItem){finish(player,carried);player.containerMenu.setCarried(ItemStack.EMPTY);}
    }
    // A weapon draw clears ordinary gun perk state, but must not consume the
    // relic just equipped by pickup. Only real player lifecycle exits dispose it.
    private static void exit(ServerPlayer player){clear(player);SourceEffigyCatalyst.clear(player);}
    @SubscribeEvent public static void playerDeath(LivingDeathEvent event){if(!event.isCanceled()&&event.getEntity() instanceof ServerPlayer player)exit(player);}
    @SubscribeEvent public static void login(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event){if(event.getEntity() instanceof ServerPlayer player)exit(player);}
    @SubscribeEvent public static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event){if(event.getEntity() instanceof ServerPlayer player)exit(player);}
    @SubscribeEvent public static void dimension(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent event){if(event.getEntity() instanceof ServerPlayer player)exit(player);}
    public static boolean supported(Player player){
        if(player.onGround())return true;
        // The last movement packet can leave onGround false at a stationary
        // block surface. Do not count adjacent walls or a block below a gap.
        var b=player.getBoundingBox();
        var feet=new AABB(b.minX+1e-5,b.minY-1e-4,b.minZ+1e-5,b.maxX-1e-5,b.minY,b.maxZ-1e-5);
        return player.level().getBlockCollisions(player,feet).iterator().hasNext();
    }
    public static boolean interruptedFlight(Player p){
        return p.getAbilities().flying||p.isFallFlying()||p.isInWaterOrBubble()||p.isInLava();
    }
    private static boolean follows(Player player,CompoundTag tag,int operation,long now){
        if(now<tag.getLong("effigy_buffer")||now>tag.getLong("effigy_close")||tag.getBoolean("effigy_guarding"))return false;
        boolean air=tag.getBoolean("effigy_air");
        return air!=supported(player)&&(!air||operation==1);
    }
    public static void input(ServerPlayer player,int operation){
        if(operation==3){GUARDS.remove(player.getUUID());if(holding(player)){var t=data(player.getMainHandItem());if(t.getBoolean("effigy_guarding"))t.putLong("effigy_guard_change",player.level().getGameTime());t.putBoolean("effigy_guarding",false);save(player.getMainHandItem(),t);sync(player);}return;}
        if(!holding(player)||!player.isAlive()||player.isSpectator()||player.isPassenger()
            ||player.getData(ModAttachmentTypes.ARC_BUSY.get())>0||player.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0)return;
        var orb=player.getMainHandItem();if(!valid(orb)){finish(player,orb);return;}
        long now=player.level().getGameTime();var tag=data(orb);
        int ammo=orb.getOrDefault(ModDataComponents.GUN_AMMO.get(),0);
        if(operation==2){
            if(tag.contains("effigy_contact")||tag.contains("effigy_queued"))return;
            if(ammo>1){
                // A heartbeat extends held input, never postpones an already
                // scheduled drain or charges for a zero-length guard press.
                var previous=GUARDS.get(player.getUUID());String instance=ShotContext.weaponId(orb);
                if(previous==null||!previous.instance.equals(instance)||previous.until<now){
                    tag.remove("effigy_light_first");
                    tag.putLong("effigy_guard_drain",now+(ammo<=3?IDLE_DRAIN_TICKS:GUARD_DRAIN_TICKS));save(orb,tag);
                }
                GUARDS.put(player.getUUID(),new Guard(instance,now+15));
            }
            return;
        }
        if((operation!=0&&operation!=1)||ammo<=0||tag.contains("effigy_queued")||tag.getBoolean("effigy_slam"))return;
        if(tag.contains("effigy_action_tick")&&now<tag.getLong("effigy_next_attack")){
            if(follows(player,tag,operation,now)){
                tag.putInt("effigy_queued",operation);save(orb,tag);
            }
            return;
        }
        start(player,orb,tag,now,operation);
    }
    // 80CEF7DC / 808020DE. MC interprets the three channels as buffer,
    // transition and close. Never round an input or damage event forward in time.
    private static void start(ServerPlayer player,ItemStack orb,CompoundTag tag,long now,int operation){
        boolean ground=supported(player);
        boolean chain=tag.getBoolean("effigy_light_first")&&follows(player,tag,operation,now);
        Move move=operation==1?(ground?Move.GROUND_SLAM:Move.AIR_SLAM)
                :!ground?Move.AIR_LIGHT:chain?Move.LIGHT_RIGHT:Move.LIGHT_LEFT;
        boolean air=move==Move.AIR_SLAM||move==Move.AIR_LIGHT,right=move==Move.LIGHT_RIGHT;
        GUARDS.remove(player.getUUID());tag.putBoolean("effigy_guarding",false);
        tag.remove("effigy_queued");
        tag.putBoolean("effigy_air",air);tag.putBoolean("effigy_slam",operation==1);
        tag.putBoolean("effigy_light_first",move==Move.LIGHT_LEFT);
        tag.putLong("effigy_buffer",now+(right?5:1));
        tag.putLong("effigy_next_attack",now+10);
        tag.putLong("effigy_close",now+(right?12:14));
        tag.putString("effigy_action",operation==1?"heavy":"light");tag.putLong("effigy_action_tick",now);
        // 0073A93D copies action +0x100 into +0x688. 00736995 gates
        // +0x108 light contact or +0xF8 ground payload once per pending attack.
        // The airborne +0x68 phase has its own callback. Ground support is the MC bridge.
        tag.putLong("effigy_contact",now+(operation==1?(air?LIFT_TICKS:SLAM_TICKS):air?AIR_LIGHT:GROUND_LIGHT));
        tag.putBoolean("effigy_wait_ground",move==Move.AIR_SLAM);
        ServerEffigyAction.publish(player,move);
        if(operation==0)orb.set(ModDataComponents.GUN_AMMO.get(),orb.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)-1);
        save(orb,tag);player.swing(net.minecraft.world.InteractionHand.MAIN_HAND,true);sync(player);
    }
    private static boolean advance(ServerPlayer player,ItemStack orb,CompoundTag tag,long now,int ammo){
        if(!tag.contains("effigy_contact")&&!tag.contains("effigy_queued"))return false;
        if(player.isPassenger()||player.getData(ModAttachmentTypes.ARC_BUSY.get())>0||player.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0){
            if(tag.getBoolean("effigy_slam")){finish(player,orb);return true;}
            tag.remove("effigy_contact");tag.remove("effigy_queued");tag.remove("effigy_slam");tag.remove("effigy_light_first");
            return false;
        }
        if(tag.contains("effigy_contact")){
            if(now<tag.getLong("effigy_contact"))return true;
            if(tag.getBoolean("effigy_wait_ground")){
                if(!supported(player)){
                    if(interruptedFlight(player))finish(player,orb);
                    return true;
                }
                // 808037D1 selector 17 clears +6E7 and submits phase +B8
                // in the same callback. MC feet support after the lift supplies
                // this event. The ground attack's +100 time is unrelated.
                tag.remove("effigy_wait_ground");
            }
            tag.remove("effigy_contact");save(orb,tag);
            var shot=credit(player,orb);
            if(tag.getBoolean("effigy_slam")){
                // Same accepted contact for pose, damage and consumption. Notify
                // spectators and the owner before the first target hurt packet.
                ServerEffigyAction.publish(player,Move.SLAM_IMPACT);
                for(var target:targets(player,player.position(),FIELD_RADIUS))
                    if(hurt(player,shot,target,target instanceof Player?300:1500*MC_PVE))SourcePerkBridge.suppress(player,target);
                finish(player,orb);return true;
            }
            Vec3 from=player.getEyePosition();
            var hit=WeaponShotGeometry.trace(player,from,from.add(player.getLookAngle().scale(LIGHT_REACH)),Set.of());
            if(hit instanceof EntityHitResult e&&e.getEntity() instanceof LivingEntity target&&canAffect(player,target))
                if(hurt(player,shot,target,lightDamage(tag.getBoolean("effigy_air"),target instanceof Player)))disorient(target,LIGHT_TICKS);
            if(ammo<=0){finish(player,orb);return true;}
        }
        if(tag.contains("effigy_queued")&&now>=tag.getLong("effigy_next_attack")){
            int operation=tag.getInt("effigy_queued");tag.remove("effigy_queued");
            if(follows(player,tag,operation,now)){
                start(player,orb,tag,now,operation);return true;
            }
            save(orb,tag);
        }
        return false;
    }
    private static ShotContext credit(ServerPlayer player,ItemStack orb){
        var copy=orb.copy();copy.set(ModDataComponents.WEAPON_ELEMENT.get(),WeaponElement.VOID);copy.remove(ModDataComponents.WEAPON_PERK_DATA.get());
        var state=new CompoundTag();state.putBoolean("batch_exotic_secondary",true);copy.set(ModDataComponents.PERK_ACTIVE.get(),state);
        return new ShotContext(player.getUUID(),ShotContext.weaponId(copy),copy,1,data(orb).getInt("effigy_light"));
    }
    private static boolean hurt(ServerPlayer player,ShotContext shot,LivingEntity target,float amount){
        target.invulnerableTime=0;
        boolean hit=target.hurt(shot.damageSource(player.damageSources().playerAttack(player),false),PerkBallistics.units(shot.weaponSnapshot(),amount));
        if(hit){SourceEffigyCatalyst.contact(player,player.getMainHandItem(),target);WeaponPerkEvents.onHit(player,shot,target,false);}return hit;
    }
    private static boolean canAffect(ServerPlayer player,LivingEntity target){return target.isAlive()&&opponent(player,target);}
    private static boolean opponent(ServerPlayer player,LivingEntity target){return target!=player&&!target.isSpectator()&&!player.isAlliedTo(target)&&(!(target instanceof Player other)||player.canHarmPlayer(other));}
    private static List<LivingEntity> targets(ServerPlayer player,Vec3 center,double radius){
        return player.level().getEntitiesOfClass(LivingEntity.class,new AABB(center,center).inflate(radius),t->canAffect(player,t)
            &&t.getBoundingBox().getCenter().distanceTo(center)<=radius
            &&player.level().clip(new ClipContext(center.add(0,.2,0),t.getBoundingBox().getCenter(),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,player)).getType()==HitResult.Type.MISS
            &&com.atlanticpho.destiny2mod.ability.BarricadeEntity.trace(player.level(),center.add(0,.2,0),t.getBoundingBox().getCenter())==null);
    }
    /** MC contact-window disorient only: native post-contact linger is absent. */
    private static void disorient(LivingEntity target,int ticks){
        if(target instanceof Mob mob){DISORIENTED.put(target,target.level().getGameTime()+ticks);mob.setTarget(null);mob.getNavigation().stop();}
    }
    public static boolean disoriented(LivingEntity target){return DISORIENTED.getOrDefault(target,Long.MIN_VALUE)>target.level().getGameTime();}
    @SubscribeEvent public static void blindTarget(LivingChangeTargetEvent event){if(disoriented(event.getEntity()))event.setNewAboutToBeSetTarget(null);}
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer player))return;
        for(int i=0;i<player.getInventory().getContainerSize();i++){
            var item=player.getInventory().getItem(i);if(item!=player.getMainHandItem()&&item.getItem() instanceof SourceEffigyOrbItem)finish(player,item);
        }
        var carried=player.containerMenu.getCarried();
        if(carried.getItem() instanceof SourceEffigyOrbItem){finish(player,carried);player.containerMenu.setCarried(ItemStack.EMPTY);}
        if(!player.isAlive()||player.isSpectator()){clear(player);return;}
        if(!holding(player)){GUARDS.remove(player.getUUID());return;}
        var orb=player.getMainHandItem();var tag=data(orb);
        if(!valid(orb,tag)){finish(player,orb);return;}
        long now=player.level().getGameTime();int ammo=orb.getOrDefault(ModDataComponents.GUN_AMMO.get(),0);
        boolean action=tag.contains("effigy_contact")||tag.contains("effigy_queued");
        if(action&&advance(player,orb,tag,now,ammo))return;
        boolean guard=guarding(player)&&player.getData(ModAttachmentTypes.ARC_BUSY.get())<=0&&player.getData(ModAttachmentTypes.SUPER_ACTIVE.get())<=0&&!player.isPassenger();
        if(!guard)GUARDS.remove(player.getUUID());
        if(!guard&&!action&&ammo>0&&tag.getBoolean("effigy_picked")&&!tag.getBoolean("effigy_guarding")
                &&tag.getLong("effigy_guard_until")==0&&now<tag.getLong("effigy_drain"))return;

        if(tag.getBoolean("effigy_guarding")!=guard)tag.putLong("effigy_guard_change",now);
        tag.putBoolean("effigy_picked",true);tag.putBoolean("effigy_guarding",guard);tag.putLong("effigy_guard_until",guard?now+15:0);
        if(!tag.contains("effigy_drain"))tag.putLong("effigy_drain",now+IDLE_DRAIN_TICKS);
        if(guard){
            if(now>=tag.getLong("effigy_field")){
                var shot=credit(player,orb);
                tag.putLong("effigy_field",now+FIELD_TICKS);boolean damaged=false;
                for(var target:targets(player,player.getBoundingBox().getCenter(),FIELD_RADIUS)){
                    disorient(target,FIELD_TICKS);damaged|=hurt(player,shot,target,target instanceof Player?12:28);
                }
                if(damaged)player.heal(player.getMaxHealth()*5f/200);
            }
            if(now>=tag.getLong("effigy_guard_drain")){
                ammo--;tag.putLong("effigy_guard_drain",now+(ammo<=3?IDLE_DRAIN_TICKS:GUARD_DRAIN_TICKS));
            }
            tag.putLong("effigy_drain",now+IDLE_DRAIN_TICKS);
        }else if(now>=tag.getLong("effigy_drain")){ammo--;tag.putLong("effigy_drain",now+IDLE_DRAIN_TICKS);}
        orb.set(ModDataComponents.GUN_AMMO.get(),Math.max(0,ammo));save(orb,tag);
        if(ammo<=0)finish(player,orb);else sync(player);
    }
    @SubscribeEvent public static void entityTick(EntityTickEvent.Post event){
        if(event.getEntity().level().isClientSide())return;
        if(event.getEntity() instanceof LivingEntity living&&disoriented(living)&&living instanceof Mob mob){mob.setTarget(null);mob.getNavigation().stop();}
        if(!(event.getEntity() instanceof ItemEntity entity)||!(entity.getItem().getItem() instanceof SourceEffigyOrbItem))return;
        var tag=data(entity.getItem());
        if(!valid(entity.getItem())||tag.getBoolean("effigy_picked")||entity.level().getGameTime()>=tag.getLong("effigy_ground_until"))entity.discard();
    }
    @SubscribeEvent public static void toss(ItemTossEvent event){
        if(event.getEntity().getItem().getItem() instanceof SourceEffigyOrbItem&&event.getPlayer() instanceof ServerPlayer player){finish(player,event.getEntity().getItem());event.getEntity().discard();}
    }
    @SubscribeEvent public static void container(net.neoforged.neoforge.event.entity.player.PlayerContainerEvent.Open event){
        // The relic is a temporary hand weapon, not bankable inventory. Finish
        // before a chest/menu can hide the serialized original weapon in it.
        if(event.getEntity() instanceof ServerPlayer player)clear(player);
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void pickup(ItemEntityPickupEvent.Pre event){
        if(!(event.getItemEntity().getItem().getItem() instanceof SourceEffigyOrbItem))return;
        event.setCanPickup(net.neoforged.neoforge.common.util.TriState.FALSE);
        if(event.getPlayer() instanceof ServerPlayer player)pickUp(player,event.getItemEntity());
    }
    @SubscribeEvent public static void damage(LivingIncomingDamageEvent event){if(!event.isCanceled()&&event.getEntity() instanceof ServerPlayer player&&guarding(player)){
        event.setAmount(event.getAmount()*(event.getSource().getEntity() instanceof Player?.5f:.2f));
    }}
    @SubscribeEvent public static void feedback(LivingDamageEvent.Post event){
        if(event.getEntity() instanceof ServerPlayer player&&guarding(player)&&event.getNewDamage()>=.01f){
            var orb=player.getMainHandItem();var tag=data(orb);
            tag.putLong("effigy_feedback",player.level().getGameTime());save(orb,tag);
        }
    }
    @SubscribeEvent public static void knockback(LivingKnockBackEvent event){if(event.getEntity() instanceof ServerPlayer player&&guarding(player))event.setCanceled(true);}
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){GUARDS.clear();DISORIENTED.clear();}
}
