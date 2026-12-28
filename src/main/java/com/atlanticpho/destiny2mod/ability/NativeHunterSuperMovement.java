package com.atlanticpho.destiny2mod.ability;

import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Hunter-only MC mobility grants. The selected, paid server cast owns the
 * grant; original animation/root-motion and weapon projectile speeds are separate. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeHunterSuperMovement {
    private static final ResourceLocation ID=ResourceLocation.parse("destiny2mod:hunter_super_movement");
    public record Profile(double speedBonus,double jumpBonus,double airJumpMultiplier) {}
    public static Profile profile(long inventory){return GuardianSkillDefinitions.hunterMovement(inventory);}
    static void loadDefinitions(it.unimi.dsi.fastutil.longs.Long2ObjectMap<GuardianSkillDefinitions.Components> components){
        try(var stream=NativeHunterSuperMovement.class.getResourceAsStream("/data/destiny2mod/native_hunter_super_movement.json")){
            if(stream==null)throw new IllegalStateException("Missing Hunter movement adapters");
            var root=JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject();
            for(var value:root.getAsJsonArray("entries")){
                var row=value.getAsJsonObject();long hash=row.get("inventory_hash").getAsLong();
                var profile=new Profile(row.get("movement_speed_bonus").getAsDouble(),row.get("jump_strength_bonus").getAsDouble(),row.get("air_jump_multiplier").getAsDouble());
                components.put(hash,new GuardianSkillDefinitions.Components(profile,null,null,null));
            }
        }catch(java.io.IOException error){throw new IllegalStateException("Cannot load Hunter movement adapters",error);}
    }
    private static Profile active(ServerPlayer owner){
        var state=NativeRoamingSupers.trackingState(owner);
        return state!=null&&NativeRoamingSupers.ownsReleasedMovementPhase(owner,state.inventoryHash(),state.castIdentity())
            ?profile(state.inventoryHash()):null;
    }
    private static void attribute(AttributeInstance attribute,double amount,AttributeModifier.Operation operation){
        if(attribute==null)return;var old=attribute.getModifier(ID);
        if(amount==0){if(old!=null)attribute.removeModifier(ID);return;}
        if(old!=null&&old.amount()==amount&&old.operation()==operation)return;
        attribute.removeModifier(ID);attribute.addTransientModifier(new AttributeModifier(ID,amount,operation));
    }
    public static void update(ServerPlayer owner){
        var movement=active(owner);
        attribute(owner.getAttribute(Attributes.MOVEMENT_SPEED),movement==null?0:movement.speedBonus(),AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        attribute(owner.getAttribute(Attributes.JUMP_STRENGTH),movement==null?0:movement.jumpBonus(),AttributeModifier.Operation.ADD_VALUE);
    }
    /** The server's existing impulse consumes one air-jump allowance; this only
     * scales that impulse for this Hunter's released, paid super. */
    public static double airJumpVelocity(ServerPlayer owner,double ordinary){
        var movement=active(owner);return movement==null?ordinary:ordinary*movement.airJumpMultiplier();
    }
    public static void clear(ServerPlayer owner){
        attribute(owner.getAttribute(Attributes.MOVEMENT_SPEED),0,AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        attribute(owner.getAttribute(Attributes.JUMP_STRENGTH),0,AttributeModifier.Operation.ADD_VALUE);
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event){if(event.getEntity() instanceof ServerPlayer owner)update(owner);}
    @SubscribeEvent public static void death(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event){if(event.getEntity() instanceof ServerPlayer owner)clear(owner);}
    @SubscribeEvent public static void dimension(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent event){if(event.getEntity() instanceof ServerPlayer owner)clear(owner);}
    @SubscribeEvent public static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event){if(event.getEntity() instanceof ServerPlayer owner)clear(owner);}
    private NativeHunterSuperMovement(){}
}
