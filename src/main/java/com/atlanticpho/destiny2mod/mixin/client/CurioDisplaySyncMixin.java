package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.render.armor.WornArmor;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Curios applies remote stacks, slot visibility and active state on the
 * client thread. Observe the resolved target; read its slots after dispatch. */
@Mixin(targets="top.theillusivec4.curios.common.network.client.CuriosClientPackets",remap=false)
public abstract class CurioDisplaySyncMixin {
    @ModifyExpressionValue(method={
        "handle(Ltop/theillusivec4/curios/common/network/server/SPacketBreak;)V",
        "handle(Ltop/theillusivec4/curios/common/network/server/sync/SPacketSyncRender;)V",
        "handle(Ltop/theillusivec4/curios/common/network/server/sync/SPacketSyncModifiers;)V",
        "handle(Ltop/theillusivec4/curios/common/network/server/sync/SPacketSyncCurios;)V",
        "handle(Ltop/theillusivec4/curios/common/network/server/sync/SPacketSyncStack;)V",
        "handle(Ltop/theillusivec4/curios/common/network/server/sync/SPacketSyncActiveState;)V"
    },require=6,at=@At(value="INVOKE",target="Lnet/minecraft/client/multiplayer/ClientLevel;getEntity(I)Lnet/minecraft/world/entity/Entity;"))
    private static Entity destiny2mod$target(Entity entity){
        WornArmor.accessories(entity);
        return entity;
    }
}