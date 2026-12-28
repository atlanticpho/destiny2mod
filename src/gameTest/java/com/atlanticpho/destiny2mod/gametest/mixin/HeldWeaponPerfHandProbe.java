package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.gametest.HeldWeaponPerfWitness;
import com.atlanticpho.destiny2mod.client.event.FirstPersonRenderGunEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(FirstPersonRenderGunEvent.class)
public abstract class HeldWeaponPerfHandProbe {
    private static String scope(RenderHandEvent event){return event.getHand()==net.minecraft.world.InteractionHand.MAIN_HAND?"source_hand_main":"source_hand_off";}
    @Inject(method="onRenderHand",at=@At("HEAD"),require=1) private static void begin(RenderHandEvent event,CallbackInfo ci){HeldWeaponPerfWitness.scopeBegin(scope(event),true);}
    @Inject(method="onRenderHand",at=@At("RETURN"),require=1) private static void end(RenderHandEvent event,CallbackInfo ci){HeldWeaponPerfWitness.scopeEnd(scope(event));}
}
