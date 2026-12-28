package com.atlanticpho.destiny2mod.combat;

import com.atlanticpho.destiny2mod.network.ServerTraitEffect;
import com.atlanticpho.destiny2mod.network.ServerTraitEffect.Phase;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.AmmoEconomy;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.perk.SharedPerkEffects;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Fixed intrinsic behaviors from the three owned exotic definitions. Distances,
 * charge increments and durations here are explicit Minecraft balance adapters.
 * Every delayed effect retains the original physical weapon's shot snapshot. */
@EventBusSubscriber(modid="destiny2mod")
public final class RenegadesExotics {
    public static final long PRAXIC=3049715579L, HEIRLOOM=1685137410L, LUZAKU=4284533075L;
    private static final List<Nest> NESTS=new ArrayList<>();
    private static final List<Threadling> THREADLINGS=new ArrayList<>();
    private static final class Nest {
        final ServerPlayer owner; final ShotContext shot; final ServerLevel level; final Vec3 position;
        int age;
        Nest(ServerPlayer p,ShotContext s,Vec3 v){owner=p;shot=s;level=p.serverLevel();position=v;}
    }
    private static long wormId;
    private static final class Threadling {
        final long id=++wormId;
        final java.util.Set<java.util.UUID> viewers=new java.util.HashSet<>();
        final ServerPlayer owner;final ShotContext shot;final ServerLevel level;
        Vec3 position;int age;
        Threadling(ServerPlayer p,ShotContext s,Vec3 v){owner=p;shot=s;level=p.serverLevel();position=v;
            ServerTraitEffect.send(level,Phase.HATCH,id,v,v,100,viewers);
        }
    }
    public static boolean is(ItemStack stack,long hash){return GunDataAccess.gunData(stack).map(d->d.getSourceInventoryHash()==hash).orElse(false);}
    public static int heirloomTier(double fraction){
        if(!Double.isFinite(fraction))return 0;
        return fraction>=1?3:fraction>=24f/36f?2:fraction>=10f/36f?1:0;
    }
    public static float heirloomDamage(int tier){return switch(tier){case 1->1.365f;case 2->1.91f;case 3->2.45f;default->1;};}
    public static float heirloomBlast(int tier){return switch(tier){case 1->1.17f;case 2->1.27f;case 3->1.91f;default->1;};}
    public static double heirloomRadius(int tier,double base){return switch(tier){case 1->5;case 2->6;case 3->9.5;default->base;};}
    static boolean charging(ServerPlayer p,ItemStack stack){
        return stack==p.getMainHandItem()&&p.isAlive()&&!p.isSpectator()
                &&IGunOperator.fromLivingEntity(p).getSynAimingProgress()>.9f&&!HeatWeapons.state(stack).venting();
    }
    public static void snapshot(ServerPlayer player,ShotContext shot){
        if(!is(shot.weaponSnapshot(),HEIRLOOM))return;
        var state=SharedPerkEffects.state(shot.weaponSnapshot());
        state.putInt("renegades_heirloom_tier",heirloomTier(aimCharge(shot.weaponSnapshot())));
        shot.weaponSnapshot().set(ModDataComponents.PERK_ACTIVE.get(),state);
        var weapon=shot.findWeapon(player);
        if(!weapon.isEmpty()){
            var live=SharedPerkEffects.state(weapon);live.putInt("renegades_aim_charge",0);
            weapon.set(ModDataComponents.PERK_ACTIVE.get(),live);shot.persistWeapon(player,weapon);
        }
    }
    /** Owned definition charges by holding ADS, without holding the trigger.
     * The three charge thresholds are 10, 24 and 36 simulation ticks. */
    public static float aimCharge(ItemStack stack){return is(stack,HEIRLOOM)?Math.clamp(SharedPerkEffects.state(stack).getInt("renegades_aim_charge")/36f,0f,1f):0;}
    public static ItemStack announcement(LivingEntity shooter,ItemStack stack){
        if(!is(stack,HEIRLOOM)&&!is(stack,LUZAKU))return stack;
        var copy=stack.copy();var state=SharedPerkEffects.state(copy);
        state.putBoolean("renegades_audio_mode_bound",true);
        state.putBoolean("renegades_audio_alternate",is(stack,HEIRLOOM)?aimCharge(stack)>=1:
            shooter instanceof Player p&&healingTarget(p,stack)!=null);
        copy.set(ModDataComponents.PERK_ACTIVE.get(),state);return copy;
    }
    /** Balanced form's ordinary-combatant bonus; magnitude is an MC balance value. */
    public static float swordTargetMultiplier(ItemStack stack,LivingEntity target){
        return is(stack,PRAXIC)&&!(target instanceof Player)
            &&com.atlanticpho.destiny2mod.difficulty.EnemyAttachmentTypes.getRank(target)
                ==com.atlanticpho.destiny2mod.difficulty.EnemyRank.MINOR?1.3f:1;
    }
    public static void charge(ServerPlayer p,java.util.List<ItemStack> carried){
        for(var stack:carried){
            if(!is(stack,HEIRLOOM))continue;var state=SharedPerkEffects.state(stack);int before=state.getInt("renegades_aim_charge");
            int after=charging(p,stack)?Math.min(36,before+1):0;
            if(after!=before){state.putInt("renegades_aim_charge",after);stack.set(ModDataComponents.PERK_ACTIVE.get(),state);
                p.getInventory().setChanged();p.inventoryMenu.broadcastChanges();}
        }
    }
    public static int tier(ShotContext shot){return is(shot.weaponSnapshot(),HEIRLOOM)?SharedPerkEffects.state(shot.weaponSnapshot()).getInt("renegades_heirloom_tier"):0;}
    public static boolean secondary(ShotContext shot){return SharedPerkEffects.state(shot.weaponSnapshot()).getBoolean("renegades_secondary");}
    private static ShotContext secondaryShot(ServerPlayer player,ItemStack stack){
        var shot=ShotContext.capture(player,stack);var state=SharedPerkEffects.state(shot.weaponSnapshot());
        state.putBoolean("renegades_secondary",true);shot.weaponSnapshot().set(ModDataComponents.PERK_ACTIVE.get(),state);return shot;
    }
    public static void hit(ServerPlayer player,ShotContext shot,LivingEntity target){
        if(secondary(shot))return;
        if(is(shot.weaponSnapshot(),HEIRLOOM)){
            // MC has no Destiny Champion entity category. A real accepted bolt
            // impact staggers hostile mobs, with an immunity deadline per target.
            long now=player.level().getGameTime();var tag=target.getPersistentData();
            if(target instanceof net.minecraft.world.entity.Mob mob&&tag.getLong("renegades_stagger_immune")<=now){
                mob.getNavigation().stop();target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,40,9));
                tag.putLong("renegades_stagger_immune",now+160);
            }
        }
        if(!is(shot.weaponSnapshot(),LUZAKU))return;
        var weapon=shot.findWeapon(player);if(weapon.isEmpty())return;
        var state=SharedPerkEffects.state(weapon);state.putInt("renegades_healing",Math.min(100,state.getInt("renegades_healing")+5));
        weapon.set(ModDataComponents.PERK_ACTIVE.get(),state);shot.persistWeapon(player,weapon);
    }
    public static boolean ally(Player owner,LivingEntity target){
        return target!=owner&&target.isAlive()&&!target.isSpectator()&&(owner.isAlliedTo(target)
            ||target instanceof TamableAnimal pet&&owner.getUUID().equals(pet.getOwnerUUID())
            ||target instanceof Player other&&!owner.canHarmPlayer(other));
    }
    public static boolean enemy(ServerPlayer owner,LivingEntity target){
        return com.atlanticpho.destiny2mod.ability.MeleeCombat.enemy(owner,target)&&!ally(owner,target);
    }
    /** Same read-only preflight on both sides; the server traces again at discharge. */
    public static LivingEntity healingTarget(Player player,ItemStack stack){
        if(!is(stack,LUZAKU)||IGunOperator.fromLivingEntity(player).getSynAimingProgress()>.5f
            ||SharedPerkEffects.state(stack).getInt("renegades_healing")<25)return null;
        Vec3 start=player.getEyePosition(),end=start.add(player.getLookAngle().scale(24));
        var wall=player.level().clip(new ClipContext(start,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,player));
        if(wall.getType()!=HitResult.Type.MISS)end=wall.getLocation();
        var hit=ProjectileUtil.getEntityHitResult(player.level(),player,start,end,new AABB(start,end).inflate(.4),
            e->e instanceof LivingEntity target&&ally(player,target),.4f);
        return hit!=null&&hit.getEntity() instanceof LivingEntity target&&target.getHealth()<target.getMaxHealth()?target:null;
    }
    public static boolean heal(ServerPlayer player,ItemStack stack){
        var target=healingTarget(player,stack);if(target==null)return false;
        var state=SharedPerkEffects.state(stack);long now=player.level().getGameTime();
        state.putInt("renegades_healing",state.getInt("renegades_healing")-25);
        int rapid=state.getLong("renegades_heal_window")>=now?state.getInt("renegades_rapid_heals")+1:1;
        state.putLong("renegades_heal_window",now+120);state.putInt("renegades_rapid_heals",rapid);
        SourceHealing.heal(player,target,target.getMaxHealth()*.3f);

        var gun=IGun.getIGunOrNull(stack);
        int need=Math.max(0,GunDataAccess.magazineSize(stack)-gun.getCurrentAmmoCount(stack));
        gun.setCurrentAmmoCount(stack,gun.getCurrentAmmoCount(stack)+AmmoEconomy.consume(stack,need));
        if(rapid>=3){state.putLong("renegades_luzaku_boost",now+200);state.putInt("renegades_rapid_heals",0);
            var shot=secondaryShot(player,stack);for(int i=0;i<3;i++)spawn(player,shot,target.position().add((i-1)*.3,.1,0));}
        stack.set(ModDataComponents.PERK_ACTIVE.get(),state);
        player.serverLevel().sendParticles(ParticleTypes.HEART,target.getX(),target.getY()+1,target.getZ(),6,.25,.3,.25,0);
        // Visible healing connection, without damage or ammunition expenditure.
        Vec3 direction=target.getBoundingBox().getCenter().subtract(player.getEyePosition());
        for(int i=0;i<12;i++){var p=player.getEyePosition().add(direction.scale(i/12.0));
            player.serverLevel().sendParticles(ParticleTypes.HAPPY_VILLAGER,p.x,p.y,p.z,1,0,0,0,0);}
        return true;
    }
    public static float damageMultiplier(ItemStack stack,long now){return is(stack,LUZAKU)&&SharedPerkEffects.state(stack).getLong("renegades_luzaku_boost")>now?1.3f:1;}
    public static void kill(ServerPlayer player,ShotContext shot,LivingEntity dead){
        if(secondary(shot))return;
        if(is(shot.weaponSnapshot(),PRAXIC)){
            var weapon=shot.findWeapon(player);if(weapon.isEmpty())return;
            var state=SharedPerkEffects.state(weapon);long now=player.level().getGameTime();
            int kills=state.getLong("renegades_praxic_window")>=now?state.getInt("renegades_praxic_kills")+1:1;
            state.putLong("renegades_praxic_window",now+100);state.putInt("renegades_praxic_kills",kills%3);
            if(kills>=3){AmmoEconomy.addReserve(weapon,1);player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.REGENERATION,100,1));}
            weapon.set(ModDataComponents.PERK_ACTIVE.get(),state);shot.persistWeapon(player,weapon);
        }
        if(!is(shot.weaponSnapshot(),LUZAKU))return;
        var secondary=secondaryShot(player,shot.weaponSnapshot());
        var near=NESTS.stream().filter(n->n.owner==player&&n.level==player.level()&&n.position.distanceToSqr(dead.position())<=900).findFirst();
        if(near.isPresent()){spawn(player,secondary,dead.position().add(0,.1,0));return;}
        if(NESTS.stream().filter(n->n.owner==player).count()>=3)return;
        NESTS.add(new Nest(player,secondary,dead.position()));
    }
    public static void hatch(ServerPlayer owner,ShotContext shot,Vec3 point){spawn(owner,secondaryShot(owner,shot.weaponSnapshot()),point);}
    private static void spawn(ServerPlayer owner,ShotContext shot,Vec3 position){
        if(THREADLINGS.stream().filter(t->t.owner==owner).count()<24)THREADLINGS.add(new Threadling(owner,shot,position));
    }
    private static boolean valid(ServerPlayer owner,ServerLevel level){return owner.isAlive()&&!owner.hasDisconnected()&&owner.level()==level;}
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        var nests=NESTS.iterator();while(nests.hasNext()){
            var n=nests.next();if(n.level.getServer()!=event.getServer())continue;
            if(!valid(n.owner,n.level)||++n.age>350){nests.remove();continue;}
            if(n.age%100==0)spawn(n.owner,n.shot,n.position.add(0,.15,0));
            if(n.age%4==0)for(int i=0;i<8;i++){double a=i*Math.PI/4+n.age*.02;
                n.level.sendParticles(ParticleTypes.HAPPY_VILLAGER,n.position.x+Math.cos(a)*.7,n.position.y+.15,n.position.z+Math.sin(a)*.7,1,0,0,0,0);}
        }
        var worms=THREADLINGS.iterator();while(worms.hasNext()){
            var t=worms.next();if(t.level.getServer()!=event.getServer())continue;
            if(!valid(t.owner,t.level)||++t.age>100||!t.level.hasChunkAt(net.minecraft.core.BlockPos.containing(t.position))){ServerTraitEffect.send(t.level,Phase.STOP,t.id,t.position,t.position,0,t.viewers);worms.remove();continue;}
            LivingEntity target=null;
            double nearest=Double.POSITIVE_INFINITY;
            for(var enemy:t.level.getEntitiesOfClass(LivingEntity.class,new AABB(t.position.x-12,t.position.y-12,t.position.z-12,t.position.x+12,t.position.y+12,t.position.z+12),
                    candidate->enemy(t.owner,candidate))){
                double distance=enemy.distanceToSqr(t.position);
                if(distance<nearest&&t.owner.hasLineOfSight(enemy)){nearest=distance;target=enemy;}
            }
            if(target==null)continue;
            Vec3 delta=target.getBoundingBox().getCenter().subtract(t.position);Vec3 next=t.position.add(delta.normalize().scale(Math.min(.45,delta.length())));
            if(t.level.clip(new ClipContext(t.position,next,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,t.owner)).getType()!=HitResult.Type.MISS){
                ServerTraitEffect.send(t.level,Phase.STOP,t.id,t.position,t.position,0,t.viewers);
                worms.remove();continue;
            }
            ServerTraitEffect.send(t.level,Phase.MOVE,t.id,t.position,next,100-t.age,t.viewers);
            t.position=next;
            if(target.getBoundingBox().inflate(.3).contains(next)){
                target.hurt(t.shot.damageSource(t.owner.damageSources().playerAttack(t.owner),false),4);
                ServerTraitEffect.send(t.level,Phase.IMPACT,t.id,next,next,9,t.viewers);
                worms.remove();
            }
        }
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){NESTS.clear();THREADLINGS.clear();}
    @SubscribeEvent public static void login(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event){
        if(!(event.getEntity() instanceof ServerPlayer p))return;
        for(var stack:AmmoEconomy.carriedWeapons(p))if(is(stack,HEIRLOOM)){
            var state=SharedPerkEffects.state(stack);state.putInt("renegades_aim_charge",0);
            stack.set(ModDataComponents.PERK_ACTIVE.get(),state);
        }
    }
    private RenegadesExotics(){}
}
