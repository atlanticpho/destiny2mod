package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.client.renderer.item.GunItemRenderer;
import com.atlanticpho.destiny2mod.client.resource.pojo.TransformScale;
import com.atlanticpho.destiny2mod.gametest.feedback.GuardianMotionFeedbackSegment;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=GunItemRenderer.class,remap=false)
public class FeedbackMotionLegacyScaleProbe {
    @Inject(method="applyScaleTransform",at=@At("RETURN"))
    private void observed(ItemDisplayContext display,TransformScale scale,PoseStack pose,CallbackInfo ci){
        GuardianMotionFeedbackSegment.legacyScale(display,scale,pose);
    }
}
