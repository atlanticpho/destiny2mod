package com.atlanticpho.destiny2mod.ability;

import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Daybreak's own MC movement adaptation. No Titan grant or recovered native
 * multiplier is used. A paid released cast grants synchronized attributes;
 * movement reads that grant without resetting the accepted glide's clock. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeWarlockSuperMovement {
    public static final long DAYBREAK=2274196886L;
    private static final ResourceLocation GRANT=ResourceLocation.parse("destiny2mod:daybreak_movement");
    public record Tuning(double groundBonus,double jumpBonus,double initialGlideScale,
                         double glideControlScale,double glideCapScale,double positiveVerticalScale) {}
    private static Tuning tuning(){return GuardianSkillDefinitions.warlockMovement(DAYBREAK);}
    private static final Set<ServerPlayer> OWNERS=Collections.newSetFromMap(new WeakHashMap<>());

    static void loadDefinitions(it.unimi.dsi.fastutil.longs.Long2ObjectMap<GuardianSkillDefinitions.Components> components){
        try(var stream=NativeWarlockSuperMovement.class.getResourceAsStream("/data/destiny2mod/warlock_super_movement.json")){
            if(stream==null)throw new IllegalStateException("Missing Warlock movement tuning");
            try(var reader=new InputStreamReader(stream,StandardCharsets.UTF_8)){
                var root=JsonParser.parseReader(reader).getAsJsonObject();
                var r=root.getAsJsonObject("tuning");
                var result=new Tuning(r.get("ground_speed_bonus").getAsDouble(),r.get("jump_strength_bonus").getAsDouble(),
                    r.get("initial_glide_scale").getAsDouble(),r.get("glide_control_scale").getAsDouble(),
                    r.get("glide_horizontal_cap_scale").getAsDouble(),r.get("positive_glide_vertical_scale").getAsDouble());
                components.put(root.get("inventory_hash").getAsLong(),new GuardianSkillDefinitions.Components(null,null,result,null));
            }
        }catch(java.io.IOException error){throw new IllegalStateException("Cannot load Daybreak movement tuning",error);}
    }
    private static void attribute(AttributeInstance attribute,double value,AttributeModifier.Operation operation){
        attribute(attribute,value,operation,false);
    }
    private static void attribute(AttributeInstance attribute,double value,AttributeModifier.Operation operation,boolean retain){
        if(attribute==null)return;
        var previous=attribute.getModifier(GRANT);
        if(!retain&&value==0){if(previous!=null)attribute.removeModifier(GRANT);return;}
        if(previous!=null&&previous.amount()==value&&previous.operation()==operation)return;
        if(previous!=null)attribute.removeModifier(GRANT);
        attribute.addTransientModifier(new AttributeModifier(GRANT,value,operation));
    }
    public static void refresh(ServerPlayer player){
        var state=NativeRoamingSupers.trackingState(player);
        if(state==null||state.inventoryHash()!=DAYBREAK
            ||!NativeRoamingSupers.ownsReleasedMovementPhase(player,DAYBREAK,state.castIdentity())){clear(player);return;}
        var tuning=tuning();
        attribute(player.getAttribute(Attributes.MOVEMENT_SPEED),tuning.groundBonus(),AttributeModifier.Operation.ADD_MULTIPLIED_BASE,true);
        attribute(player.getAttribute(Attributes.JUMP_STRENGTH),tuning.jumpBonus(),AttributeModifier.Operation.ADD_VALUE);
        OWNERS.add(player);
    }
    public static void clear(ServerPlayer player){
        OWNERS.remove(player);
        removeGrant(player);
    }
    private static void removeGrant(ServerPlayer player){
        attribute(player.getAttribute(Attributes.MOVEMENT_SPEED),0,AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        attribute(player.getAttribute(Attributes.JUMP_STRENGTH),0,AttributeModifier.Operation.ADD_VALUE);
    }
    public static boolean granted(LivingEntity player){
        var attribute=player.getAttribute(Attributes.MOVEMENT_SPEED);
        return player.isAlive()&&!player.isRemoved()&&attribute!=null&&attribute.getModifier(GRANT)!=null;
    }
    public static Vec3 glideInitial(LivingEntity player,Vec3 ordinary){
        if(!granted(player))return ordinary;
        var tuning=tuning();
        return new Vec3(ordinary.x*tuning.initialGlideScale(),
            ordinary.y>0?ordinary.y*tuning.positiveVerticalScale():ordinary.y,ordinary.z*tuning.initialGlideScale());
    }
    public static double glideControl(LivingEntity player,double ordinary){return granted(player)?ordinary*tuning().glideControlScale():ordinary;}
    public static double glideCap(LivingEntity player,double ordinary){return granted(player)?ordinary*tuning().glideCapScale():ordinary;}
    /** Preserve the existing paid Daybreak host grant around the recovered
     * ordinary kernel. These multipliers remain MC tuning, not source fields. */
    public static Tuning glideTuning(LivingEntity player){
        return granted(player)?tuning():null;
    }
    // A flight that began before the super retains its accepted initial vector
    // and elapsed fuel. Only its new control/cap changes while the grant exists.
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void tick(PlayerTickEvent.Post event){
        if(event.getEntity() instanceof ServerPlayer player)refresh(player);
    }
    @SubscribeEvent public static void death(LivingDeathEvent event){if(event.getEntity() instanceof ServerPlayer player)clear(player);}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event){if(event.getEntity() instanceof ServerPlayer player)clear(player);}
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent event){if(event.getEntity() instanceof ServerPlayer player)clear(player);}
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent event){if(event.getEntity() instanceof ServerPlayer player)clear(player);}
    @SubscribeEvent public static void stopped(ServerStoppedEvent event){for(var owner:OWNERS)removeGrant(owner);OWNERS.clear();}
    private NativeWarlockSuperMovement(){}
}
