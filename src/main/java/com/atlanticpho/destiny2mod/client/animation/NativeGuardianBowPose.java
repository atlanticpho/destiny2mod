package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.render.NativeBowWorldPose;
import com.atlanticpho.destiny2mod.combat.SourceBowProfile;
import com.google.gson.*;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;

/** Body poses come from the TP actor's own compositor and IK. Its hand targets
 * come from the held weapon's original grip/support curves. MC owns charge
 * acceptance and the final 4+5-pixel palm constraint, not authored pose keys. */
public final class NativeGuardianBowPose {
    private record Source(String clip,String reference,float end){}
    private static Map<String,Source> stances=Map.of();
    private static Set<ResourceLocation> weapons=Set.of();
    public static void clear(){NativeBowWorldPose.clear();}
    record Resources(Map<String,Source> stances,Set<ResourceLocation> weapons){}
    static Resources prepare(JsonObject root,java.util.Set<String> requested){
        var loaded=new HashMap<String,Source>();var owned=new HashSet<ResourceLocation>();
        for(var value:root.getAsJsonArray("weapons"))owned.add(ResourceLocation.parse(value.getAsString()));
        for(var value:root.getAsJsonArray("profiles")){
            var row=value.getAsJsonObject();String stance=row.get("stance").getAsString(),clip=row.get("clip").getAsString(),reference=row.get("reference").getAsString();
            float end=row.get("phase_end").getAsFloat();
            requested.add(clip);requested.add(reference);
            loaded.putIfAbsent(stance,new Source(clip,reference,end));
        }

        return new Resources(Map.copyOf(loaded),Set.copyOf(owned));
    }
    static void resources(Resources prepared){clear();stances=prepared.stances();weapons=prepared.weapons();}
    public static boolean enabled(ItemStack stack){var gun=IGun.getIGunOrNull(stack);return gun!=null&&weapons.contains(gun.getGunId(stack))&&SourceBowProfile.of(stack)!=null;}
    public static boolean nativeLeftPalm(Player player,float partial){
        return !com.atlanticpho.destiny2mod.client.SuperClient.active(player)
            &&enabled(player.getMainHandItem())&&NativeGuardianGroundPose.presentation(player,partial)!=null;
    }
    static GuardianMotionClips.Clip compose(Player player,float partial,GuardianMotionClips.Clip base){
        var stack=player.getMainHandItem();if(!enabled(stack)){NativeBowWorldPose.release(player);return base;}
        var frame=NativeBowWorldPose.sample(player,stack,partial);if(frame==null)return base;
        var row=stances.get(player.isCrouching()?"crouch":"stand");var result=base;
        // The existing TP reload is already its own source action. Nocking
        // only changes weapon-part controls and its physical hand contacts.
        if(!frame.nocking()&&row!=null){
            var clip=GuardianMotionClips.get(row.clip);var reference=GuardianMotionClips.get(row.reference);
            if(clip!=null&&reference!=null)result=GuardianPoseComposition.weaponDelta(base,clip,reference,frame.charge()*row.end,1,false);
        }
        var values=GuardianPoseComposition.snapshot(result,0);
        float scale=NativeGuardianBodySockets.modelScale(player);
        if(scale>0){
            var gripFromSupport=new Vector3f(frame.grip()).sub(frame.support()).mul(scale);
            if(NativeWeaponSupportConstraint.fitBow(values,gripFromSupport))result=GuardianPoseComposition.frozen(values);
        }
        return result;
    }
    private NativeGuardianBowPose(){}
}
