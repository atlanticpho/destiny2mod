package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.ghost.GhostEntities;
import com.atlanticpho.destiny2mod.ghost.GhostEntity;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/** MC co-op interaction. The deceased still confirms respawn and retains vanilla death rules.
 * The death instance owns its Ghost. Patrol navigation never references this projection. */
@EventBusSubscriber(modid="destiny2mod")
public final class SolarRescue {
    private record Request(ServerPlayer dead,GhostEntity ghost,ServerPlayer helper) {}
    private static final Map<UUID,Request> requests=new HashMap<>();
    private static final Map<ServerPlayer,Request> respawning=new IdentityHashMap<>();

    private static boolean eligible(ServerPlayer p,ServerPlayer dead){
        return p!=dead&&p.level()==dead.level()&&p.isAlive()&&!p.isRemoved()&&!p.hasDisconnected()&&!p.isSpectator()
            &&(p.isAlliedTo(dead)||!p.server.isPvpAllowed()||!p.canHarmPlayer(dead))
            &&SolarPassives.has(p,SolarPassives.MERCY);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void death(LivingDeathEvent event){
        if(event.isCanceled()||!(event.getEntity() instanceof ServerPlayer dead)||dead.isSpectator()
                ||dead.server.isHardcore()||dead.level().getGameRules().getBoolean(GameRules.RULE_DO_IMMEDIATE_RESPAWN)
                ||!dead.getData(ModAttachmentTypes.CLASS_CHOSEN.get()))return;
        clear(dead);
        if(dead.serverLevel().players().stream().noneMatch(p->eligible(p,dead)))return;
        var ghost=new GhostEntity(GhostEntities.GHOST.get(),dead.level());
        ghost.configureRescue(dead.getUUID());
        ghost.setPos(dead.position().add(0,1,0));
        ghost.setCustomName(Component.literal("救援 · ").append(dead.getDisplayName()));
        ghost.setCustomNameVisible(true);
        if(dead.serverLevel().addFreshEntity(ghost))requests.put(dead.getUUID(),new Request(dead,ghost,null));
    }
    public static boolean assist(ServerPlayer p,GhostEntity ghost){
        var r=requests.get(ghost.ownerId());
        if(r==null||r.ghost!=ghost||ghost.isRemoved()||!r.dead.isDeadOrDying()||!eligible(p,r.dead)
                ||p.distanceToSqr(ghost)>16||!p.hasLineOfSight(ghost))return false;
        if(r.helper!=null&&eligible(r.helper,r.dead)&&r.helper.distanceToSqr(ghost)<=16&&r.helper.hasLineOfSight(ghost))return false;
        requests.put(ghost.ownerId(),new Request(r.dead,ghost,p));
        p.displayClientMessage(Component.literal("正在救援，请留在机灵旁等待队友确认重生"),true);
        r.dead.sendSystemMessage(p.getDisplayName().copy().append(" 正在救援你，确认重生即可返回队友身边"));
        return true;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void respawn(PlayerEvent.PlayerRespawnEvent event){
        if(!(event.getEntity() instanceof ServerPlayer ally))return;
        var r=requests.remove(ally.getUUID());
        if(r==null)return;
        if(event.isEndConquered()||r.helper==null){r.ghost.discard();return;}
        // PlayerList still owns the old connection during PlayerRespawnEvent.
        // Move and grant only once the replacement is ticking as the connected player.
        respawning.put(ally,r);
    }
    @SubscribeEvent public static void joined(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event){
        if(respawning.isEmpty()||!(event.getEntity() instanceof ServerPlayer ally))return;
        var r=respawning.remove(ally);if(r==null)return;
        try{
            var p=r.helper;
            if(ally.connection.player!=ally||r.ghost.isRemoved()||r.dead==ally||!r.dead.isDeadOrDying()
                    ||!eligible(p,r.dead)||!NativeGrenadeGameplay.healingAlly(p,ally)||ally.level()!=p.level()
                    ||p.distanceToSqr(r.ghost)>16||!p.hasLineOfSight(r.ghost)||!p.onGround()||p.isInWaterOrBubble())return;
            var level=p.serverLevel();
            // Require a loaded, dry, supported standing position beside the rescuer.
            for(var dir:net.minecraft.core.Direction.Plane.HORIZONTAL){
                Vec3 pos=p.position().add(dir.getStepX(),0,dir.getStepZ());
                var at=net.minecraft.core.BlockPos.containing(pos);
                var box=ally.getBoundingBox().move(pos.subtract(ally.position()));
                if(!level.hasChunkAt(at)||!level.getWorldBorder().isWithinBounds(box)||!level.noCollision(ally,box)
                    ||level.containsAnyLiquid(box)||!level.getBlockState(at.below()).isValidSpawn(level,at.below(),ally.getType())
                    ||!level.getBlockState(at).isAir()||!level.getBlockState(at.above()).isAir())continue;
                ally.teleportTo(level,pos.x,pos.y,pos.z,ally.getYRot(),ally.getXRot());
                if(ally.position().distanceToSqr(pos)<.01)SolarPassives.revived(p,ally);
                break;
            }
        }finally{r.ghost.discard();}
    }
    private static void clear(ServerPlayer player){
        var r=requests.remove(player.getUUID());
        if(r!=null)r.ghost.discard();
        requests.replaceAll((id,req)->req.helper==player?new Request(req.dead,req.ghost,null):req);
        respawning.entrySet().removeIf(e->{
            if(e.getKey()!=player&&e.getValue().helper!=player)return false;
            e.getValue().ghost.discard();return true;
        });
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)clear(p);}
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p)clear(p);}
    @SubscribeEvent public static void stop(ServerStoppedEvent event){requests.clear();respawning.clear();}
    private SolarRescue(){}
}
