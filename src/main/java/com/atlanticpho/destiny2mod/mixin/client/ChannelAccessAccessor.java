package com.atlanticpho.destiny2mod.mixin.client;

import java.util.Set;
import net.minecraft.client.sounds.ChannelAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ChannelAccess.class)
public interface ChannelAccessAccessor {
    @Accessor("channels")
    Set<ChannelAccess.ChannelHandle> destiny2mod$channels();
}
