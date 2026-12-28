package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.SourceDivinityCombat;
import com.atlanticpho.destiny2mod.combat.SourcePerkBridge;
import com.atlanticpho.destiny2mod.component.WeaponElement;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.atlanticpho.destiny2mod.combat.SkillElementCombat;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Snare Bomb's Minecraft gameplay adapter. The source clip is a presentation input only.
 * All values below are MC balance/scheduling choices: no native release, damage, cloud,
 * invisibility is claimed. The server collision and visual flight have one owner. */
@EventBusSubscriber(modid="destiny2mod")
public final class VoidHunterAbilities {
    public static final long SNARE=1139822081L;
    public static final int COOLDOWN=600,CAST_TICKS=20,RELEASE_TICK=6;
    public static final int PROJECTILE_LIFETIME=60,TRAP_LIFETIME=120,DEBUFF_TICKS=100;
    public static final double THROW_SPEED=.85,TRIGGER_RADIUS=3,SLOW_FRACTION=.15;
    public static final float DAMAGE=4,WEAKEN_MULTIPLIER=1.15f;
    private static final GuardianActionAuthority.Channel CHANNEL=GuardianActionAuthority.Channel.HUNTER_THROW;
    private record Debuff(State source,LivingEntity target,long until,AttributeModifier slow){}
    private static final Map<LivingEntity,List<Debuff>> DEBUFFS=new IdentityHashMap<>();
    private static final class State {
        final ServerPlayer owner;
        final ServerLevel level;
        final GuardianActionPacket packet;
        final ResourceLocation slowId;
        final List<Debuff> debuffs=new java.util.ArrayList<>();
        HunterActionTimeline cast;
        VisualBomb projectile;
        Vec3 trap;
        long trapUntil,trapEffect;
        State(ServerPlayer p,GuardianActionPacket packet){
            owner=p;level=p.serverLevel();this.packet=packet;
            slowId=ResourceLocation.fromNamespaceAndPath("destiny2mod","snare_slow/"+p.getUUID()+"/"+packet.instance());
            cast=new HunterActionTimeline(packet.start(),CAST_TICKS,RELEASE_TICK);
        }
    }
    private static final Map<UUID,State> STATES=new HashMap<>();

    /** Configuration availability, separate from the current cast's temporary eligibility. */
    public static boolean available(ServerPlayer p){
        var loadout=p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        return p.getData(ModAttachmentTypes.CLASS_CHOSEN.get())
            &&p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==GuardianClass.HUNTER
            &&loadout.guardianClass()==GuardianClass.HUNTER&&loadout.element()==GuardianElement.VOID;
    }
    public static boolean eligible(ServerPlayer p){
        return available(p)&&p.isAlive()&&!p.isRemoved()&&!p.isSpectator()&&!p.isPassenger()
            &&!p.isFallFlying()&&!p.isSleeping()&&!p.getAbilities().flying&&!p.isInLava()
            &&!SourcePerkBridge.suppressed(p)&&p.containerMenu==p.inventoryMenu;
    }
    private static boolean owned(State s){
        return STATES.get(s.owner.getUUID())==s&&s.owner.serverLevel()==s.level
            &&GuardianPlayerInstances.canPublish(s.owner)&&available(s.owner)
            &&s.owner.isAlive()&&!s.owner.isRemoved()&&!s.owner.isSpectator();
    }
    private static boolean otherAction(ServerPlayer p){
        if(GuardianSlideEvents.isSliding(p)||p.getData(ModAttachmentTypes.ARC_BUSY.get())>0
            ||p.getData(ModAttachmentTypes.ABILITY_CAST.get())>0||p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0)return true;
        long now=p.level().getGameTime();
        for(var channel:GuardianActionAuthority.Channel.values()){
            if(channel==GuardianActionAuthority.Channel.LIFT||channel==GuardianActionAuthority.Channel.GLIDE
                ||channel==GuardianActionAuthority.Channel.HUNTER_JUMP||channel==GuardianActionAuthority.Channel.AIR_JUMP)continue;
            var action=GuardianActionAuthority.tracking(p,channel);
            if(action!=null&&now>=action.start()&&(double)now-action.start()<action.duration())return true;
        }
        return false;
    }
    public static void request(ServerPlayer p,int slot){
        // Both inputs mean the same charged melee; unrelated slots never create or cancel it.
        if((slot!=2&&slot!=4)||!GuardianPlayerInstances.claim(p)||!eligible(p)||otherAction(p)
            ||p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())>0)return;
        cancel(p); // A genuinely replenished charge replaces this owner's older trap/debuffs.
        long now=p.level().getGameTime();
        var packet=GuardianActionAuthority.begin(p,CHANNEL,GuardianActionPacket.NATIVE_SNARE_BOMB,now,CAST_TICKS,0,0);
        if(packet==null)return;
        var s=new State(p,packet);STATES.put(p.getUUID(),s);
        p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),COOLDOWN);
        p.setData(ModAttachmentTypes.ARC_BUSY.get(),CAST_TICKS);
        SourcePerkBridge.abilityUsed(p,"melee",WeaponElement.VOID);
        GuardianActionAuthority.send(p,packet);GuardianAbilities.sync(p);
    }
    private static void release(State s){
        if(!owned(s)||s.projectile!=null)return;
        var bomb=new VisualBomb(s);bomb.setDeltaMovement(s.owner.getLookAngle().normalize().scale(THROW_SPEED).add(0,.12,0));
        if(s.level.addFreshEntity(bomb)){
            s.projectile=bomb;
            bomb.beginFlight();
        }
    }
    private static void finishCast(State s){
        if(s.cast==null)return;
        s.cast.cancel();s.cast=null;
        if(GuardianActionAuthority.tracking(s.owner,CHANNEL)==s.packet)s.owner.setData(ModAttachmentTypes.ARC_BUSY.get(),0);
        GuardianActionAuthority.stop(s.owner,CHANNEL,s.packet);
        GuardianAbilities.sync(s.owner);
    }
    private static void impact(State s,HitResult hit){
        if(!owned(s))return;
        Vec3 at=hit.getLocation();
        if(hit instanceof BlockHitResult block)at=at.add(Vec3.atLowerCornerOf(block.getDirection().getNormal()).scale(.08));
        else if(s.projectile!=null)at=at.subtract(s.projectile.getDeltaMovement().normalize().scale(.08));
        if(s.projectile!=null){s.projectile.discard();s.projectile=null;}
        GuardianElementFx.send(s.owner,SNARE,GuardianElement.VOID,"void_contact",at,
            hit instanceof BlockHitResult surface?Vec3.atLowerCornerOf(surface.getDirection().getNormal()):s.owner.getLookAngle(),
            0,12,GuardianElementFx.nextId());
        // On deployment, including direct hits. Use the existing MC trap
        // reach and ally policy. A later hostile trigger is a separate event.
        for(var recipient:s.level.players()){
            if(NativeGrenadeGameplay.healingAlly(s.owner,recipient)
                    &&recipient.getBoundingBox().distanceToSqr(at)<=TRIGGER_RADIUS*TRIGGER_RADIUS
                    &&MeleeCombat.visible(s.owner,at,recipient.getEyePosition()))
                VoidPassives.grantInvisibility(recipient,0);
        }
        s.trap=at;s.trapUntil=s.level.getGameTime()+TRAP_LIFETIME;
        trigger(s); // Direct hits never allocate the waiting trap.
        if(s.trap!=null&&owned(s)){
            s.trapEffect=GuardianElementFx.nextId();
            GuardianElementFx.send(s.owner,SNARE,GuardianElement.VOID,"field_trap",at,
                hit instanceof BlockHitResult surface?Vec3.atLowerCornerOf(surface.getDirection().getNormal()):new Vec3(0,1,0),
                (float)TRIGGER_RADIUS,TRAP_LIFETIME,s.trapEffect);
        }
    }
    private static void endTrap(State s){
        var at=s.trap;
        s.trap=null;
        if(s.trapEffect!=0){
            GuardianElementFx.send(s.owner,SNARE,GuardianElement.VOID,"field_stop",at,Vec3.ZERO,0,0,s.trapEffect);
            s.trapEffect=0;
        }
    }
    private static boolean visible(State s,LivingEntity target){
        return target.level()==s.level&&MeleeCombat.enemy(s.owner,target)
            &&target.getBoundingBox().getCenter().distanceToSqr(s.trap)<=TRIGGER_RADIUS*TRIGGER_RADIUS
            &&MeleeCombat.visible(s.owner,s.trap,target.getBoundingBox().getCenter());
    }
    private static void trigger(State s){
        if(s.trap==null||!owned(s))return;
        var targets=s.level.getEntitiesOfClass(LivingEntity.class,AABB.ofSize(s.trap,2d*TRIGGER_RADIUS,2d*TRIGGER_RADIUS,2d*TRIGGER_RADIUS),e->visible(s,e));
        if(targets.isEmpty())return;
        Vec3 at=s.trap;endTrap(s); // Commit one-shot consumption before hurt() can re-enter cleanup.
        GuardianElementFx.send(s.owner,SNARE,GuardianElement.VOID,"field_start",at,new Vec3(0,1,0),
            (float)TRIGGER_RADIUS,DEBUFF_TICKS,GuardianElementFx.nextId());
        for(var target:targets){
            if(!owned(s))break;
            if(SkillElementCombat.hurt(s.owner,target,ArmorStat.MELEE,GuardianElement.VOID,DAMAGE,s.owner)){
                if(target.isAlive()&&owned(s)){
                    var slow=new AttributeModifier(s.slowId,-SLOW_FRACTION,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
                    var speed=target.getAttribute(Attributes.MOVEMENT_SPEED);
                    if(speed!=null){speed.removeModifier(s.slowId);speed.addTransientModifier(slow);}
                    var debuff=new Debuff(s,target,s.level.getGameTime()+DEBUFF_TICKS,slow);
                    s.debuffs.add(debuff);
                    DEBUFFS.computeIfAbsent(target,ignored->new java.util.ArrayList<>()).add(debuff);
                }
            }
        }
    }
    /** Vanilla snowball transport/collision only. No substitute item is drawn.
     * Its normal Blaze damage and impact callbacks are deliberately replaced by our server hit. */
    private static final class VisualBomb extends Snowball {
        private final State state;
        private PulseGrenadeEntity visual;
        void beginFlight(){
            var actor=new PulseGrenadeEntity(com.atlanticpho.destiny2mod.registry.ModRegistry.PULSE_GRENADE.get(),state.level);
            actor.setFlight(SNARE,state.owner,state.packet.instance());
            actor.setPos(position());
            actor.setDeltaMovement(getDeltaMovement());
            if(state.level.addFreshEntity(actor))visual=actor;
        }
        @Override public void remove(Entity.RemovalReason reason){
            if(visual!=null){visual.discard();visual=null;}
            super.remove(reason);
        }
        VisualBomb(State s){super(s.level,s.owner);state=s;hideSubstituteVisual();}
        private void hideSubstituteVisual(){
            // ThrownItemRenderer does not test isInvisible. Keep the vanilla
            // default during super construction, then synchronize EMPTY as a
            // non-default item so the remote vanilla Snowball also draws none.
            setInvisible(true);setItem(net.minecraft.world.item.ItemStack.EMPTY);
        }
        @Override public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag){
            super.readAdditionalSaveData(tag);hideSubstituteVisual();
        }
        // Keep this collision carrier server-only: a vanilla client Snowball
        // would otherwise emit its inherited underwater bubble particles.
        @Override public boolean broadcastToPlayer(ServerPlayer player){return false;}
        @Override protected boolean canHitEntity(Entity target){return target instanceof LivingEntity living
            &&living.level()==state.level&&MeleeCombat.enemy(state.owner,living)&&super.canHitEntity(target);}
        @Override protected void onHit(HitResult hit){impact(state,hit);}
        @Override public boolean canUsePortal(boolean allowPassengers){return false;}
        @Override public boolean shouldBeSaved(){return false;}
        @Override public void tick(){
            if(!owned(state)||state.projectile!=this||tickCount>=PROJECTILE_LIFETIME){discard();if(state.projectile==this)state.projectile=null;return;}
            Vec3 from=position(),next=from.add(getDeltaMovement());var box=new AABB(from,next).inflate(.15);
            for(int x=Math.floorDiv(net.minecraft.util.Mth.floor(box.minX),16);x<=Math.floorDiv(net.minecraft.util.Mth.floor(box.maxX),16);x++)
                for(int z=Math.floorDiv(net.minecraft.util.Mth.floor(box.minZ),16);z<=Math.floorDiv(net.minecraft.util.Mth.floor(box.maxZ),16);z++)
                    if(!state.level.hasChunk(x,z)){discard();state.projectile=null;return;}
            if(!state.level.getWorldBorder().isWithinBounds(box)){discard();state.projectile=null;return;}
            var block=state.level.clip(new net.minecraft.world.level.ClipContext(from,next,
                net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,this));
            var barrier=BarricadeEntity.trace(state.level,from,block.getType()==HitResult.Type.MISS?next:block.getLocation());
            if(barrier!=null){impact(state,barrier);return;}
            super.tick();
            if(visual!=null){
                visual.setPos(position());
                visual.setDeltaMovement(getDeltaMovement());
            }
        }
    }
    private static void removeDebuff(LivingEntity target,State s,Debuff debuff){
        var effects=DEBUFFS.get(target);
        if(effects!=null&&effects.remove(debuff)&&effects.isEmpty())DEBUFFS.remove(target);
        var speed=target.getAttribute(Attributes.MOVEMENT_SPEED);
        if(speed!=null&&speed.getModifier(s.slowId)==debuff.slow())speed.removeModifier(s.slowId);
    }
    public static boolean weakened(LivingEntity target){
        if(target.level().isClientSide)return false;
        var effects=DEBUFFS.get(target);
        if(effects==null)return false;
        for(var debuff:effects){
            var s=debuff.source();
            if(target.level()==s.level&&debuff.until()>s.level.getGameTime()&&owned(s))return true;
        }
        return false;
    }
    static boolean standardWeakened(LivingEntity target){
        return weakened(target)||SkillElementCombat.abilityWeakened(target);
    }
    @SubscribeEvent public static void incoming(LivingIncomingDamageEvent event){
        if(!event.isCanceled()&&standardWeakened(event.getEntity())&&!SourceDivinityCombat.active(event.getEntity()))
            event.setAmount(event.getAmount()*WEAKEN_MULTIPLIER);
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p)||!GuardianPlayerInstances.claim(p))return;
        var s=STATES.get(p.getUUID());if(s==null)return;
        if(s.owner!=p){cancel(s.owner);return;}
        if(!owned(s)||(s.cast!=null&&!eligible(p))){cancel(p);return;}
        long now=s.level.getGameTime();
        if(s.cast!=null){
            if(GuardianActionAuthority.tracking(p,CHANNEL)!=s.packet){cancel(p);return;}
            var step=s.cast.advance(now);
            if(step.release())release(s);
            p.setData(ModAttachmentTypes.ARC_BUSY.get(),step.remaining());
            if(step.ended())finishCast(s);
        }
        if(s.projectile!=null&&s.projectile.isRemoved())s.projectile=null;
        if(s.trap!=null){
            if(now>=s.trapUntil||!s.level.hasChunkAt(BlockPos.containing(s.trap)))endTrap(s);
            else {trigger(s);}
        }
        s.debuffs.removeIf(debuff->{
            var target=debuff.target();
            if(debuff.until()>now&&target.isAlive()&&!target.isRemoved()&&target.level()==s.level)return false;
            removeDebuff(target,s,debuff);return true;
        });
        if(s.cast==null&&s.projectile==null&&s.trap==null&&s.debuffs.isEmpty())STATES.remove(p.getUUID(),s);
    }
    public static void cancel(ServerPlayer p){
        var s=STATES.get(p.getUUID());if(s==null||s.owner!=p||!STATES.remove(p.getUUID(),s))return;
        finishCast(s);
        if(s.projectile!=null){s.projectile.discard();s.projectile=null;}
        endTrap(s);s.debuffs.forEach(debuff->removeDebuff(debuff.target(),s,debuff));s.debuffs.clear();
    }
    static void stopped(){for(var s:List.copyOf(STATES.values()))cancel(s.owner);STATES.clear();DEBUFFS.clear();}
    private VoidHunterAbilities(){}
}
