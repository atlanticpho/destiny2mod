package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.compat.IrisFactoryPbrImages;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/** Iris.getHolder returns its default for a miss. Residency must inspect the
 * actual registry without invoking its lazy loader or accepting that default. */
@Pseudo
@Mixin(targets="net.irisshaders.iris.pbr.texture.PBRTextureManager",remap=false)
public abstract class IrisResidentPbrLookupMixin implements IrisFactoryPbrImages.ResidentPbrLookup {
    @Shadow @Final private Int2ObjectMap<?> holders;
    @Unique @Override public Object destiny2mod$existingHolder(int texture){return holders.get(texture);}
}
