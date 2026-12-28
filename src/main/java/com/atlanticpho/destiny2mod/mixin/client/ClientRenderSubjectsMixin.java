package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.RenderSubjects;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class ClientRenderSubjectsMixin implements RenderSubjects.Owner {
    @Unique private final RenderSubjects destiny2mod$tracked=new RenderSubjects();
    @Override public RenderSubjects destiny2mod$subjects(){return destiny2mod$tracked;}

    @Mixin(targets="net.minecraft.client.multiplayer.ClientLevel$EntityCallbacks")
    public static abstract class Tracking {
        @Inject(method="onTrackingStart(Lnet/minecraft/world/entity/Entity;)V",at=@At("TAIL"))
        private void destiny2mod$add(Entity entity,CallbackInfo ci){
            RenderSubjects.of(entity.level()).tracking(entity,true);
        }
        @Inject(method="onTrackingEnd(Lnet/minecraft/world/entity/Entity;)V",at=@At("HEAD"))
        private void destiny2mod$remove(Entity entity,CallbackInfo ci){
            RenderSubjects.of(entity.level()).tracking(entity,false);
        }
    }
}