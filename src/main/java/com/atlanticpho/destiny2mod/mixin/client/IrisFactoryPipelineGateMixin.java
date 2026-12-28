package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.compat.IrisFactoryPbrImages;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/** The installed Iris consumer's exact gate, without the unrelated
 * isMainBound condition in shouldOverrideShaders(). */
@Pseudo
@Mixin(targets="net.irisshaders.iris.pipeline.IrisRenderingPipeline",remap=false)
public abstract class IrisFactoryPipelineGateMixin implements IrisFactoryPbrImages.PipelinePbrGate {
    @Shadow private boolean shouldBindPBR;
    @Shadow private boolean isRenderingWorld;

    @Unique @Override public boolean destiny2mod$consumesPbr(){return shouldBindPBR&&isRenderingWorld;}
    @Unique @Override public boolean destiny2mod$hasPbrResources(){return shouldBindPBR;}
}
