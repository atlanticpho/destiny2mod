package com.atlanticpho.destiny2mod.mixin.client;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** Count real simulation steps; setGameTime corrections are not steps. */
@Mixin(ClientLevel.class)
public abstract class NativeSkillClientLevelClockMixin {
    @Inject(method="tickTime",at=@At("TAIL")) private void destiny2$skillSimulationTick(CallbackInfo ci){NativeSkillClientClock.simulationTick((ClientLevel)(Object)this);}
}
