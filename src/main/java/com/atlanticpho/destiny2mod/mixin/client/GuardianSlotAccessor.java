package com.atlanticpho.destiny2mod.mixin.client;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
/** Client layout only. The inventory screen restores every coordinate on removal. */
@Mixin(Slot.class)
public interface GuardianSlotAccessor {
    @Mutable @Accessor("x") void destiny2mod$setX(int x);
    @Mutable @Accessor("y") void destiny2mod$setY(int y);
}
