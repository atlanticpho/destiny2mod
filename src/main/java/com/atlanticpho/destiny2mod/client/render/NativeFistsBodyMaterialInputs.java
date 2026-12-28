package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.FistsRules;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Real MC semantic producers for named Fists frame/body quantities. Native
 * protected energy units and actor IDs remain explicit adaptation boundaries. */
public final class NativeFistsBodyMaterialInputs {
    record Frame(Map<String,float[]> providers){}
    static final class State {
        private final AbstractClientPlayer owner;private final UUID ownerUuid;private final Object level;private final long paidCast;
        private final NativeFistsAbilityStateQuantity.State lifecycle;
        State(AbstractClientPlayer owner,long paidCast,NativeFistsAbilityStateQuantity.State lifecycle){
            this.owner=owner;this.ownerUuid=owner.getUUID();this.level=owner.level();this.paidCast=paidCast;
            this.lifecycle=lifecycle;
            lifecycle.requireActualEpisode(level,ownerUuid,owner.getId(),paidCast);
        }
        Frame sample(NativeSolarMcSpace actualSpace,float actualPartialTick,UUID actualDamageOwner,
                     Entity actualControlledSourceActor,NativeSolarSourceInputs.OriginalLength sourceLength){
            Objects.requireNonNull(actualSpace);Objects.requireNonNull(actualDamageOwner);Objects.requireNonNull(actualControlledSourceActor);Objects.requireNonNull(sourceLength);
            var mc=Minecraft.getInstance();
            if(owner.level()!=level||!ownerUuid.equals(owner.getUUID())||owner.isRemoved()||actualControlledSourceActor.level()!=level||actualControlledSourceActor.isRemoved())return null;
            if(mc.level!=level||mc.player==null)return null;
            double now=NativeSkillClientClock.eventOrdinal(actualPartialTick);var values=new LinkedHashMap<String,float[]>();
            Vec3 root=actualSpace.positionFromMc(actualControlledSourceActor.getPosition(actualPartialTick));
            Vec3 aim=actualSpace.directionFromMc(actualControlledSourceActor.getViewVector(actualPartialTick));
            values.put("A7A7FE43",new float[]{(float)root.x,(float)root.y,(float)root.z,1f});
            values.put("98553192",new float[]{(float)aim.x,(float)aim.y,(float)aim.z,0f});
            splat(values,"B2EBA402",actualControlledSourceActor.isCrouching()?1f:0f);
            splat(values,"DC44E70B",actualDamageOwner.equals(mc.player.getUUID())?1f:0f);
            var physical=NativeFistsNamedSemanticInputs.mcEntityPhysics(actualControlledSourceActor,sourceLength);
            splat(values,"6A68789F",physical.actualMcOnGround()?0:1);
            splat(values,"5C6FEDF6",physical.sourceLinearSpeed());
            splat(values,"BBE0B10F",actualControlledSourceActor.isInvisible()?1:0);
            // Current object04 denominator20 is above the initialized original
            // epsilon1e-19. The actual source16 SSE max/min has only finite
            // inputs here; no unordered/missing input is replaced by a default.
            float speed=physical.sourceLinearSpeed(),ratio=speed/20.0f;
            float bounded=ratio>0f?ratio:0f;if(bounded>1f)bounded=1f;splat(values,"23BADD53",bounded);
            // D16930 seeds from the selected source actor, not the paid owner
            // for every child. The MC source-actor allocation ID stays stable.
            splat(values,"D3583E54",originalActorUniqueId(actualControlledSourceActor.getId()));
            float energy=lifecycle.energy(now);
            splat(values,"5033FF29",energy);
            return new Frame(values);
        }
    }
    /** Current D169BA..D169D9: wrapping LCG then uint16/65535. MC uses the
     * actual selected source actor allocation ID as the explicit entity2C bridge. */
    static float originalActorUniqueId(int actualSourceActorId){int wrapped=actualSourceActorId*0x0019660D+0x3C6EF35F;return (float)(wrapped>>>16)*Float.intBitsToFloat(0x37800080);}
    private static void splat(Map<String,float[]> values,String key,float f){if(!Float.isFinite(f))throw new IllegalArgumentException("Nonfinite actual Fists source scalar "+key);values.put(key,new float[]{f,f,f,f});}
    private NativeFistsBodyMaterialInputs(){}
}
