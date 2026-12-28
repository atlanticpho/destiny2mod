package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.combat.SourceRocketTrackingProfile;
import com.atlanticpho.destiny2mod.network.SourceRocketPackets;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import java.util.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** MC owns acquisition dwell/LOS. The material consumes the current original
 * getter's three scalar states, independently of the continuous dwell fraction. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class SourceRocketVisualState {
    private record Sample(SourceRocketPackets.State packet,long received,int slot,long launches){}
    public record Snapshot(long serverTick,long receivedTick,float progress,List<Integer> targets,long launches){}
    private static Object world;
    private static final Map<Integer,Sample> STATES=new HashMap<>();
    public record LaunchReceipt(long serverTick,long receivedTick,long receivedNanos,long launch,
                                NativeMaterialFiringInput.Snapshot phaseAfterEnqueue){}
    /** Read-only smoke timeline; normal clients never allocate launch receipts. */
    private static void world(){var level=Minecraft.getInstance().level;if(world!=level){world=level;STATES.clear();}}
    public static void receive(SourceRocketPackets.State packet){
        world();var level=Minecraft.getInstance().level;if(level==null)return;
        var entity=level.getEntity(packet.entityId());if(!(entity instanceof LivingEntity living))return;
        var stack=living.getMainHandItem();if(SourceRocketTrackingProfile.of(stack)==null
            ||!living.isAlive()||living.isRemoved()||!packet.instance().equals(ShotContext.weaponId(stack)))return;
        var previous=STATES.get(packet.entityId());if(previous!=null&&previous.packet.tick()>packet.tick())return;
        long launches=previous!=null&&previous.slot==NativeWeaponInstance.slot(living)
            &&previous.packet.instance().equals(packet.instance())?previous.launches:0;
        STATES.put(packet.entityId(),new Sample(packet,level.getGameTime(),NativeWeaponInstance.slot(living),launches+(packet.fired()?1:0)));
        if(packet.fired()){
            NativeObjectChannels.rocketShot(living,stack);
            NativeMaterialFiringInput.acceptedVolleyBolt(living,stack);
            com.atlanticpho.destiny2mod.client.gameplay.SourceRocketShotPresentation.acceptedLaunch(living,stack);

        }
    }
    private static Sample current(LivingEntity entity,ItemStack stack){
        world();if(entity==null)return null;
        var sample=STATES.get(entity.getId());if(sample==null)return null;
        if(entity.level()!=world||!entity.isAlive()||entity.isRemoved()
            ||SourceRocketTrackingProfile.of(stack)==null
            ||!NativeWeaponInstance.same(entity.getMainHandItem(),stack)
            ||NativeWeaponInstance.slot(entity)!=sample.slot
            ||entity.level().getGameTime()-sample.received>30
            ||entity.level().getGameTime()<sample.received
            ||!sample.packet.instance().equals(ShotContext.weaponId(stack))){
            STATES.remove(entity.getId());return null;
        }
        return sample;
    }
    public static float progress(LivingEntity entity,ItemStack stack){
        var sample=current(entity,stack);return sample==null?0:sample.packet.progress();
    }
    public static float targetingState(LivingEntity entity,ItemStack stack){
        var profile=SourceRocketTrackingProfile.of(stack);if(profile==null)return 0;
        var encoding=profile.targetingEncoding;if(encoding==null)return 0;
        var sample=current(entity,stack);if(sample==null||sample.packet.progress()<=0)return encoding.inactive;
        if(!sample.packet.targets().isEmpty()){
            for(var marker:sample.packet.markers())if(marker.acquired()&&live(entity,marker))return encoding.acquired;
            return encoding.inactive;
        }
        return encoding.acquiring;
    }
    public static List<Integer> targets(LivingEntity entity,ItemStack stack){
        return targets(entity,current(entity,stack));
    }
    private static List<Integer> targets(LivingEntity entity,Sample sample){
        if(sample==null||sample.packet.progress()<=0)return List.of();
        return sample.packet.markers().stream().filter(row->row.acquired()&&live(entity,row)).map(SourceRocketPackets.Target::entityId).toList();
    }
    /** No interpolation/extrapolation: each original HUD timeline consumes its
     * own authoritative fraction. UUID prevents entity-id reuse drawing a lock. */
    public static List<SourceRocketPackets.Target> markers(LivingEntity entity,ItemStack stack){
        var sample=current(entity,stack);if(sample==null)return List.of();
        return sample.packet.markers().stream().filter(row->live(entity,row)).toList();
    }
    private static boolean live(LivingEntity entity,SourceRocketPackets.Target row){
        return entity.level().getEntity(row.entityId()) instanceof LivingEntity target
            &&target.isAlive()&&!target.isRemoved()&&target.getUUID().equals(row.uuid());
    }
    /** Observe the same authoritative input that the original material graph consumes. */
    public static Snapshot snapshot(LivingEntity entity,ItemStack stack){
        var sample=current(entity,stack);return sample==null?null:new Snapshot(sample.packet.tick(),sample.received,
            sample.packet.progress(),targets(entity,sample),sample.launches);
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post ignored){
        world();var level=Minecraft.getInstance().level;if(level==null)return;
        // Expire even when no material is rendered. Re-equipping must not revive an old lock.
        for(int id:new ArrayList<>(STATES.keySet())){
            if(level.getEntity(id) instanceof LivingEntity living)current(living,living.getMainHandItem());
            else STATES.remove(id);
        }
    }
    public static void clear(){world=null;STATES.clear();}
    private SourceRocketVisualState(){}
}
