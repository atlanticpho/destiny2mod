package com.atlanticpho.destiny2mod.range;

import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;

@EventBusSubscriber(modid="destiny2mod")
public final class RangeService {
    public static final ResourceKey<Level> DIMENSION=ResourceKey.create(Registries.DIMENSION,ResourceLocation.parse("destiny2mod:firing_range"));
    public static final String TARGET="D2RangeTarget",RETURN="D2RangeReturn";
    private static final Map<net.minecraft.server.MinecraftServer,List<EntityType<?>>> CATALOG=new WeakHashMap<>();
    public static boolean inRange(Entity e){return e.level().dimension().equals(DIMENSION);}
    public static boolean training(Entity e){return e!=null&&(e.getPersistentData().getBoolean(TARGET)||(inRange(e)&&e instanceof LivingEntity&&(e instanceof Enemy||e.getType().getCategory()==MobCategory.MONSTER)));}
    public static boolean stationary(Entity e){return e instanceof LivingEntity&&inRange(e)&&training(e)&&e.level() instanceof ServerLevel level&&(!RangeData.get(level).ai||!RangeData.get(level).movement);}
    private static void anchor(LivingEntity e){var n=e.getPersistentData();n.putDouble("RangeHoldX",e.getX());n.putDouble("RangeHoldY",e.getY());n.putDouble("RangeHoldZ",e.getZ());}
    private static void hold(LivingEntity e){
        var n=e.getPersistentData();if(!n.contains("RangeHoldX"))anchor(e);
        var at=new Vec3(n.getDouble("RangeHoldX"),n.getDouble("RangeHoldY"),n.getDouble("RangeHoldZ"));
        // Covers direct teleport/setPos movement from custom AI as well as Entity.move.
        if(e.position().distanceToSqr(at)>1.0E-8)e.teleportTo(at.x,at.y,at.z);
        e.setDeltaMovement(Vec3.ZERO);e.fallDistance=0;
    }
    /** Registry classification plus the Enemy marker covers mods that use a non-MONSTER category. No entity IDs are hardcoded. */
    public static List<EntityType<?>> catalog(ServerLevel level){return CATALOG.computeIfAbsent(level.getServer(),server->{
        var result=new ArrayList<EntityType<?>>();
        for(var type:BuiltInRegistries.ENTITY_TYPE){
            if(!type.canSummon())continue;
            if(type.getCategory()==MobCategory.MONSTER){result.add(type);continue;}
            try{var probe=type.create(level);if(probe instanceof LivingEntity&&probe instanceof Enemy)result.add(type);if(probe!=null)probe.discard();}
            catch(RuntimeException ex){com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.warn("[Range] Cannot classify {}",BuiltInRegistries.ENTITY_TYPE.getKey(type),ex);}
        }
        result.sort(Comparator.comparing(t->BuiltInRegistries.ENTITY_TYPE.getKey(t).toString()));return List.copyOf(result);
    });}
    @SubscribeEvent public static void commands(RegisterCommandsEvent e){e.getDispatcher().register(Commands.literal("d2range")
        .then(Commands.literal("enter").executes(c->enter(c.getSource().getPlayerOrException())))
        .then(Commands.literal("leave").executes(c->leave(c.getSource().getPlayerOrException())))
        .then(Commands.literal("panel").executes(c->{send(c.getSource().getPlayerOrException(),true);return 1;}))
        .then(Commands.literal("reset").executes(c->{action(c.getSource().getPlayerOrException(),7);return 1;}))
        .then(Commands.literal("clear").executes(c->{action(c.getSource().getPlayerOrException(),8);return 1;})));
    }
    public static int enter(ServerPlayer p){
        var level=p.server.getLevel(DIMENSION);if(level==null){p.sendSystemMessage(Component.literal("靶场维度尚未加载，请保存并重启世界。"));return 0;}
        if(!RangeArchitecture.current(level)){
            p.sendSystemMessage(Component.literal("正在生成新版模块化靶场，旧建筑保留…"));clear(level);
            if(!RangeArchitecture.build(level)){p.sendSystemMessage(Component.literal("靶场未完成建造，无法进入"));return 0;}
        }
        if(!RangeArchitecture.repairBoundaries(level)){p.sendSystemMessage(Component.literal("靶场边界修复失败"));return 0;}
        forceChunks(level,true);
        RangeData.get(level).players.computeIfAbsent(p.getUUID(),ignored->new RangeStats());
        if(!inRange(p)){
            var r=new CompoundTag();r.putString("Dimension",p.level().dimension().location().toString());r.putDouble("X",p.getX());r.putDouble("Y",p.getY());r.putDouble("Z",p.getZ());r.putFloat("Yaw",p.getYRot());r.putFloat("Pitch",p.getXRot());p.getPersistentData().put(RETURN,r);
        }
        returnToEntry(p);p.sendSystemMessage(Component.literal("已进入靶场：右键拉杆终端或 /d2range panel。/d2range leave 返回。训练不提供掉落、经验或进度。"));return 1;
    }
    private static void returnToEntry(ServerPlayer p){var at=RangeArchitecture.ENTRY;p.teleportTo(p.server.getLevel(DIMENSION),at.x,at.y,at.z,0,0);}
    public static int leave(ServerPlayer p){
        if(!inRange(p))return 0;var r=p.getPersistentData().getCompound(RETURN);var id=ResourceLocation.tryParse(r.getString("Dimension"));
        var level=id==null?null:p.server.getLevel(ResourceKey.create(Registries.DIMENSION,id));
        if(level==null||level.dimension().equals(DIMENSION)){level=p.server.overworld();var pos=level.getSharedSpawnPos();p.teleportTo(level,pos.getX()+.5,pos.getY()+1,pos.getZ()+.5,0,0);}
        else p.teleportTo(level,r.getDouble("X"),r.getDouble("Y"),r.getDouble("Z"),r.getFloat("Yaw"),r.getFloat("Pitch"));
        p.getPersistentData().remove(RETURN);return 1;
    }
    public static List<LivingEntity> targets(ServerLevel level){
        var list=new ArrayList<LivingEntity>();var loaded=RangeData.get(level).loadedTargets;
        for(var iterator=loaded.iterator();iterator.hasNext();){
            var entity=level.getEntity(iterator.next());
            if(!(entity instanceof LivingEntity living)||!training(living)||entity.isRemoved()){iterator.remove();continue;}
            if(living.isAlive())list.add(living);
        }
        return list;
    }
    public static void select(ServerPlayer p,String id){
        if(!inRange(p)||!p.isAlive()||p.isSpectator())return;
        if(catalog(p.serverLevel()).stream().noneMatch(t->BuiltInRegistries.ENTITY_TYPE.getKey(t).toString().equals(id)))return;
        var d=RangeData.get(p.serverLevel());d.selection=id;d.setDirty();send(p,false);
    }
    public static void action(ServerPlayer p,int op){
        if(!inRange(p)||!p.isAlive()||p.isSpectator())return;
        long now=p.serverLevel().getGameTime();var tag=p.getPersistentData();if(now<tag.getLong("D2RangeNextAction"))return;tag.putLong("D2RangeNextAction",now+3);
        var d=RangeData.get(p.serverLevel());var types=catalog(p.serverLevel());if(types.isEmpty())return;
        int selected=0;for(int i=0;i<types.size();i++)if(BuiltInRegistries.ENTITY_TYPE.getKey(types.get(i)).toString().equals(d.selection))selected=i;
        switch(op){
            case 0,1 -> d.selection=BuiltInRegistries.ENTITY_TYPE.getKey(types.get(Math.floorMod(selected+(op==0?-1:1),types.size()))).toString();
            case 2 -> spawn(p,1);
            case 3 -> spawn(p,5);
            case 4 -> {d.ai=!d.ai;if(!d.ai)d.attack=false;applySettings(p.serverLevel());}
            case 5 -> {d.attack=!d.attack;if(d.attack)d.ai=true;applySettings(p.serverLevel());}
            case 6 -> d.immortal=!d.immortal;
            case 7 -> d.reset();
            case 8 -> clear(p.serverLevel());
            case 9 -> rally(p);
            case 10 -> {leave(p);return;}
            case 12 -> {d.movement=!d.movement;applySettings(p.serverLevel());}
            default -> {return;}
        }
        d.setDirty();send(p,false);
    }
    public static int spawn(ServerPlayer p,int count){
        var level=p.serverLevel();if(!inRange(p))return 0;var d=RangeData.get(level);var types=catalog(level);if(types.isEmpty())return 0;
        if(!ready(level)){p.sendSystemMessage(Component.literal("靶区实体仍在载入，请稍后生成。"));return 0;}
        var type=types.stream().filter(t->BuiltInRegistries.ENTITY_TYPE.getKey(t).toString().equals(d.selection)).findFirst().orElse(types.getFirst());d.selection=BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
        int made=0;var existing=targets(level);
        pads: for(var pos:RangeArchitecture.PADS){
            if(made>=Math.clamp(count,1,5)||existing.size()>=RangeArchitecture.PADS.size())break;
            for(var target:existing)if(target.getPersistentData().getLong("RangePad")==pos.asLong())continue pads;
            try{
                var entity=type.create(level);if(!(entity instanceof LivingEntity living)){if(entity!=null)entity.discard();continue;}
                living.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,0,0);
                if(!level.noCollision(living,living.getBoundingBox().inflate(.15,0,.15))){living.discard();continue;}
                living.getPersistentData().putBoolean(TARGET,true);living.getPersistentData().putLong("RangeEpoch",d.targetEpoch);living.getPersistentData().putLong("RangePad",pos.asLong());
                if(living instanceof Mob mob){mob.finalizeSpawn(level,level.getCurrentDifficultyAt(pos),MobSpawnType.COMMAND,null);mob.setPersistenceRequired();mob.setCanPickUpLoot(false);mob.setNoAi(!d.ai);}
                // Spawn initialization can change rotation: face the summoner afterwards,
                // including the independent head/body angles and their interpolation history.
                float yaw=(float)Math.toDegrees(Math.atan2(living.getZ()-p.getZ(),living.getX()-p.getX()))+90;
                living.setYRot(yaw);living.yRotO=yaw;living.setYHeadRot(yaw);living.yHeadRotO=yaw;living.setYBodyRot(yaw);living.yBodyRotO=yaw;
                living.setXRot(0);living.xRotO=0;anchor(living);
                if(level.addFreshEntity(living)){existing.add(living);made++;}
            }catch(RuntimeException ex){com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.warn("[Range] Failed to spawn {}",d.selection,ex);p.sendSystemMessage(Component.literal("该实体未能安全生成："+d.selection));break;}
        }
        p.sendSystemMessage(Component.literal(made==0?"没有可用且容得下该实体的生成位（上限 15）。":"已生成 "+made+" 个训练实体："+d.selection));return made;
    }
    public static void applySettings(ServerLevel level){var d=RangeData.get(level);for(var e:targets(level)){
        if(stationary(e)){if(!e.getPersistentData().contains("RangeHoldX"))anchor(e);hold(e);}else e.getPersistentData().remove("RangeHoldX");
        if(e instanceof Mob m){m.setNoAi(!d.ai);if(!d.attack){m.setTarget(null);m.setLastHurtByMob(null);m.getNavigation().stop();}}
    }if(!d.attack)removeProjectiles(level);}
    private static void removeProjectiles(ServerLevel level){var remove=new ArrayList<Entity>();for(var e:level.getAllEntities())if(e instanceof Projectile shot&&training(shot.getOwner()))remove.add(e);remove.forEach(Entity::discard);}
    public static void clear(ServerLevel level){var d=RangeData.get(level);d.targetEpoch++;d.setDirty();targets(level).forEach(Entity::discard);removeProjectiles(level);}
    public static boolean ready(ServerLevel level){
        boolean loaded=true;
        // Mobile enemies can be saved between pads, so all arena chunks must finish entity loading.
        for(int x=RangeArchitecture.minChunkX();x<=RangeArchitecture.maxChunkX();x++)for(int z=RangeArchitecture.minChunkZ();z<=RangeArchitecture.maxChunkZ();z++){level.getChunk(x,z);loaded&=level.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(x,z));}
        return loaded;
    }
    public static void rally(ServerPlayer p){
        if(!inRange(p)||!p.isAlive())return;var d=RangeData.get(p.serverLevel());long now=p.serverLevel().getGameTime();if(now-d.rallyAt.getOrDefault(p.getUUID(),-1000L)<60)return;d.rallyAt.put(p.getUUID(),now);
        for(var stack:AmmoEconomy.carriedWeapons(p)){AmmoEconomy.addReserve(stack,AmmoEconomy.cap(stack));if(stack.getItem() instanceof GunItem gun)gun.setCurrentAmmoCount(stack,GunDataAccess.magazineSize(stack));}
        p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),7200);
        com.atlanticpho.destiny2mod.ability.GuardianAbilities.sync(p);com.atlanticpho.destiny2mod.ability.ArcAbilities.sync(p);com.atlanticpho.destiny2mod.ability.FistsAbilities.sync(p);
        p.getInventory().setChanged();p.inventoryMenu.broadcastChanges();p.sendSystemMessage(Component.literal("弹药和技能已补满。个人冷却 3 秒。"));
    }
    public static void send(ServerPlayer p,boolean open){
        if(!inRange(p))return;var d=RangeData.get(p.serverLevel());var n=new CompoundTag();var types=catalog(p.serverLevel());
        if(types.stream().noneMatch(t->BuiltInRegistries.ENTITY_TYPE.getKey(t).toString().equals(d.selection))&&!types.isEmpty()){d.selection=BuiltInRegistries.ENTITY_TYPE.getKey(types.getFirst()).toString();d.setDirty();}
        n.putString("Selection",d.selection);n.putInt("CatalogSize",types.size());n.putBoolean("AI",d.ai);n.putBoolean("Attack",d.attack);n.putBoolean("Movement",d.movement);n.putBoolean("Immortal",d.immortal);n.putInt("Count",targets(p.serverLevel()).size());n.putDouble("Damage",d.team.total);n.putDouble("DPS",d.team.dps(p.serverLevel().getGameTime()));n.putDouble("Last",d.team.last);
        if(open){var list=new ListTag();for(var type:types)list.add(StringTag.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(type).toString()));n.put("Catalog",list);}
        PacketDistributor.sendToPlayer(p,new RangePacket(n,open));
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void damage(LivingDamageEvent.Post e){
        if(!training(e.getEntity())||!(e.getEntity().level() instanceof ServerLevel level)||!level.dimension().equals(DIMENSION))return;
        var d=RangeData.get(level);if(e.getSource().getEntity() instanceof ServerPlayer p){d.team.add(e.getNewDamage(),level.getGameTime());d.players.computeIfAbsent(p.getUUID(),id->new RangeStats()).add(e.getNewDamage(),level.getGameTime());}
        // Restore before LivingEntity.hurt decides whether to run death; never use invulnerability (it would bypass measurement).
        if(d.immortal)e.getEntity().setHealth(e.getEntity().getMaxHealth());
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void target(LivingChangeTargetEvent e){if(training(e.getEntity())&&e.getEntity().level() instanceof ServerLevel l&&!RangeData.get(l).attack)e.setNewAboutToBeSetTarget(null);}
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void guardDamage(LivingIncomingDamageEvent e){var owner=e.getSource().getEntity();if(training(owner)&&owner.level() instanceof ServerLevel l&&!RangeData.get(l).attack)e.setCanceled(true);}
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void drops(LivingDropsEvent e){if(training(e.getEntity()))e.setCanceled(true);}
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void experience(LivingExperienceDropEvent e){if(training(e.getEntity()))e.setCanceled(true);}
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void recover(LivingDeathEvent e){
        if(training(e.getEntity())){e.setCanceled(true);e.getEntity().discard();return;}
        if(e.getEntity() instanceof ServerPlayer p&&inRange(p)){e.setCanceled(true);p.setHealth(p.getMaxHealth());p.setRemainingFireTicks(0);p.fallDistance=0;returnToEntry(p);}
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void noExperienceOrbs(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e){if(!e.getLevel().isClientSide()&&e.getLevel().dimension().equals(DIMENSION)&&e.getEntity() instanceof ExperienceOrb)e.setCanceled(true);}
    @SubscribeEvent public static void descendants(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e){
        if(!(e.getLevel() instanceof ServerLevel level))return;
        if(!level.dimension().equals(DIMENSION)){
            if(e.getEntity() instanceof LivingEntity living&&training(living))RangeData.get(level).loadedTargets.add(living.getUUID());
            return;
        }
        var d=RangeData.get((ServerLevel)e.getLevel());var entity=e.getEntity();var tag=entity.getPersistentData();
        if(entity.getTags().contains("d2_range_display")&&!tag.getString("RangeGeneration").equals(d.displayGeneration)){e.setCanceled(true);return;}
        if(!(entity instanceof LivingEntity living)||!training(living))return;
        if(tag.getBoolean(TARGET)&&tag.getLong("RangeEpoch")!=d.targetEpoch){e.setCanceled(true);return;}
        tag.putBoolean(TARGET,true);tag.putLong("RangeEpoch",d.targetEpoch);
        if(!tag.contains("RangePad")){var pos=RangeArchitecture.PADS.stream().min(Comparator.comparingDouble(p->p.distToCenterSqr(living.position()))).orElse(RangeArchitecture.PADS.getFirst());tag.putLong("RangePad",pos.asLong());}
        if(stationary(living)&&!tag.contains("RangeHoldX"))anchor(living);
        if(living instanceof Mob mob){mob.setNoAi(!RangeData.get((ServerLevel)e.getLevel()).ai);mob.setCanPickUpLoot(false);}
        d.loadedTargets.add(living.getUUID());
    }
    @SubscribeEvent public static void unloaded(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent e){
        if(e.getLevel() instanceof ServerLevel level&&e.getEntity() instanceof LivingEntity living&&training(living))
            RangeData.get(level).loadedTargets.remove(living.getUUID());
    }
    @SubscribeEvent public static void travel(net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent e){if(training(e.getEntity()))e.setCanceled(true);}
    @SubscribeEvent public static void explosions(net.neoforged.neoforge.event.level.ExplosionEvent.Detonate e){if(e.getLevel().dimension().equals(DIMENSION))e.getAffectedBlocks().clear();}
    @SubscribeEvent public static void grief(net.neoforged.neoforge.event.entity.EntityMobGriefingEvent e){if(inRange(e.getEntity()))e.setCanGrief(false);}
    private static final net.minecraft.server.level.TicketType<Long> RANGE_TICKET=
            net.minecraft.server.level.TicketType.create("destiny2mod_range",Long::compare);
    private static void forceChunks(ServerLevel level,boolean hold){
        var data=RangeData.get(level);
        if(data.ticketsHeld==hold)return;
        var source=level.getChunkSource();
        for(int x=RangeArchitecture.minChunkX();x<=RangeArchitecture.maxChunkX();x++)
            for(int z=RangeArchitecture.minChunkZ();z<=RangeArchitecture.maxChunkZ();z++){
                var pos=new net.minecraft.world.level.ChunkPos(x,z);
                if(hold)source.addRegionTicket(RANGE_TICKET,pos,2,pos.toLong());
                else source.removeRegionTicket(RANGE_TICKET,pos,2,pos.toLong());
            }
        data.ticketsHeld=hold;
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        var level=event.getServer().getLevel(DIMENSION);if(level==null)return;
        if(level.players().isEmpty()){if(RangeData.get(level).ticketsHeld){clear(level);forceChunks(level,false);}return;}long now=level.getGameTime();var d=RangeData.get(level);
        if(!d.ticketsHeld)forceChunks(level,true);
        for(var p:level.players()){if(p.getY()<55){p.fallDistance=0;returnToEntry(p);}if(now%10==0)send(p,false);}
        for(var e:targets(level)){
            if(RangeArchitecture.outsideTargetArea(e)){var pad=BlockPos.of(e.getPersistentData().getLong("RangePad"));e.teleportTo(pad.getX()+.5,pad.getY(),pad.getZ()+.5);e.setDeltaMovement(Vec3.ZERO);anchor(e);}
            if(stationary(e))hold(e);else e.getPersistentData().remove("RangeHoldX");
            if(e instanceof Mob m&&!d.attack&&m.getTarget()!=null)m.setTarget(null);
        }
    }
    private RangeService(){}
}
