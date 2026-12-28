package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarChildDamageWindows;
import com.atlanticpho.destiny2mod.ability.NativeSolarChildEntityLifecycle;
import com.atlanticpho.destiny2mod.ability.NativeSolarFeedbackClock;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.network.GuardianDamageReceipt;
import java.util.*;

/** Explicit MC health window plus the selected original recipient actor-random initializer. */
final class NativeTripmineRecipientInputs {
    static final double MC_RESPONSE_SECONDS=5;
    private static NativeObjectChannels.Expression source414;
    private final NativeSolarChildDamageWindows.Window window=new NativeSolarChildDamageWindows.Window(0,0,0,0);
    private final GuardianDamageReceipt packet;
    NativeTripmineRecipientInputs(GuardianDamageReceipt actual){packet=Objects.requireNonNull(actual);
        // MC policy only: one actual accepted HP decrease normalized by actual maxHP,
        // then expressed in the original reader's .01 window unit. Not native damage.
        float hp=Math.max(0,actual.healthBefore()-actual.healthAfter())/actual.maximumHealth();
        float shield=Math.max(0,actual.shieldBefore()-actual.shieldAfter())/com.atlanticpho.destiny2mod.armor.GuardianMovementEvents.MAX_SHIELD;
        float over=actual.overshieldBefore()>0?Math.max(0,actual.overshieldBefore()-actual.overshieldAfter())/actual.overshieldBefore():0;
        float fraction=Math.clamp((hp+shield)+over,0,1);
        NativeSolarChildDamageWindows.add(window,NativeSolarChildDamageWindows.sourceDefinition(NativeSolarChildEntityLifecycle.C31069,0),fraction*.01f);
    }
    static void install(NativeSolarSourceAssets assets)throws java.io.IOException{
        var inputs=assets.installationParameter("tripmine_recipient_contract").getAsJsonObject("named_inputs");
        source414=new com.google.gson.Gson().fromJson(inputs.get("source414_expression"),NativeObjectChannels.Expression.class);
    }
    GuardianDamageReceipt packet(){return packet;}
    void advance(long sourceTicks){NativeSolarChildDamageWindows.tick(window,sourceTicks);}
    /** Late network receipt does not rewind the cast or regenerate prior poses.
     * Match the production source-frame step, including the final partial step. */
    void initializeElapsed(double actualElapsed){
        if(!Double.isFinite(actualElapsed)||actualElapsed<0)throw new IllegalArgumentException("Actual recipient elapsed required");
        long remaining=NativeSolarGrenadePhaseClock.toSourceTicks((float)Math.min(actualElapsed,MC_RESPONSE_SECONDS));
        long frame=NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);
        while(remaining>0){long step=Math.min(frame,remaining);advance(step);remaining-=step;}
    }
    float normalizedWindow(){return window.value()/.01f;}
    private float original414(float normalized){
        return source414.evaluate(Map.of(
            "066031AE",new float[]{normalized,normalized,normalized,normalized},
            "E0862153",new float[]{1,1,1,1}))[0];
    }
    /** Original E2AEA..E2B33. MC maps the real accepted recipient ID to the
     * native entity+2C seed; it does not emulate the native entity ID pool. */
    static float originalActorRandom(int actualRecipientEntityId){
        int wrapped=actualRecipientEntityId*0x0019660D+0x3C6EF35F;
        int upper16=wrapped>>>16;
        return (float)upper16*Float.intBitsToFloat(0x37800080);
    }
    int sourceRandomSeedEntityId(){return packet.targetId();}
    int sourceRandomValueBits(){return Float.floatToRawIntBits(originalActorRandom(packet.targetId()));}
    Map<Integer,Float> values(NativeTripmineGrenadePresentation.Cast cast,int actualRecipientEntityId){
        if(actualRecipientEntityId!=packet.targetId())throw new IllegalArgumentException("Recipient seed must be this accepted target entity");
        float normalized=normalizedWindow();
        // C30362 local export channel172 = original 42004c00 / float4(1).
        float guardianE086=1f;
        // Evaluate the exported original AST rather than transcribing its ops.
        return Map.of(0x066031AE,normalized,0xE0862153,guardianE086,0x414428AF,original414(normalized),
                0x23F78DB7,1f,0xD3583E54,originalActorRandom(actualRecipientEntityId));
    }
}
