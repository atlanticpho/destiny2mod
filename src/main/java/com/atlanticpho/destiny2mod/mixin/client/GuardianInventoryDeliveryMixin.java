package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.gui.ArmoryClient;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import com.atlanticpho.destiny2mod.client.render.armor.WornArmor;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Observe actual main-thread vanilla delivery, including the -2 path which has no Inventory revision. */
@Mixin(ClientPacketListener.class)
public abstract class GuardianInventoryDeliveryMixin {
    // setLocalMode installs creative abilities even if the server abilities packet
    // arrived first. Start during terrain loading on a new connection or respawn.
    @Inject(method={"handleLogin","handleRespawn","handlePlayerAbilities"},at=@At("TAIL"))
    private void destiny2$creativeContents(CallbackInfo ci){
        destiny2$startCreativeTabs();
    }
    @Inject(method="handleGameEvent",at=@At(value="INVOKE",
            target="Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;setLocalMode(Lnet/minecraft/world/level/GameType;)V",
            shift=At.Shift.AFTER))
    private void destiny2$changedMode(CallbackInfo ci){
        destiny2$startCreativeTabs();
    }
    @org.spongepowered.asm.mixin.Unique
    private void destiny2$startCreativeTabs(){
        var mc=net.minecraft.client.Minecraft.getInstance();
        var player=mc.player;
        if(player==null || !player.getAbilities().instabuild || !player.isCreative()
                || player.connection!=(Object)this || mc.screen instanceof net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen)return;
        com.atlanticpho.destiny2mod.client.CreativeTabPreparation.begin(player);
    }
    @Inject(method="handleContainerSetSlot",at=@At("TAIL"))
    private void destiny2$armorySlot(ClientboundContainerSetSlotPacket packet,CallbackInfo ci){ArmoryClient.containerSlotChanged(packet.getContainerId(),packet.getSlot());com.atlanticpho.destiny2mod.client.render.WeaponResourcePreparation.containerChanged(packet.getContainerId(),packet.getSlot(),false);}
    @Inject(method="handleContainerContent",at=@At("TAIL"))
    private void destiny2$armoryContents(ClientboundContainerSetContentPacket packet,CallbackInfo ci){ArmoryClient.containerContentsChanged(packet.getContainerId());com.atlanticpho.destiny2mod.client.render.WeaponResourcePreparation.containerChanged(packet.getContainerId(),-1,true);}
    @Inject(method="handleSetEquipment",at=@At("TAIL"))
    private void destiny2$armoryEquipment(ClientboundSetEquipmentPacket packet,CallbackInfo ci){ArmoryClient.equipmentChanged(packet.getEntity());
        var level=net.minecraft.client.Minecraft.getInstance().level;
        if(level!=null&&level.getEntity(packet.getEntity()) instanceof net.minecraft.client.player.AbstractClientPlayer player){
            for(var pair:packet.getSlots())WornArmor.equipment(player,pair.getFirst());
        }
    }
}
