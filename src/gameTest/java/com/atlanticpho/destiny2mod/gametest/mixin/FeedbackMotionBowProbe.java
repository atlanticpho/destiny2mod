package com.atlanticpho.destiny2mod.gametest.mixin;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockGunModel;
import com.atlanticpho.destiny2mod.client.render.NativeBowWorldPose;
import com.atlanticpho.destiny2mod.gametest.feedback.GuardianMotionFeedbackSegment;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
/** Observe after original weapon-only controls reach the actual world model. */
@Mixin(value=NativeBowWorldPose.class,remap=false)
public class FeedbackMotionBowProbe {
    @Inject(method="begin(Lcom/atlanticpho/destiny2mod/client/bedrock/BedrockGunModel;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;F)Lcom/atlanticpho/destiny2mod/client/render/NativeBowWorldPose;",at=@At("RETURN"))
    private static void observed(BedrockGunModel model,ItemStack stack,Player player,float partial,CallbackInfoReturnable<NativeBowWorldPose> ci){
        GuardianMotionFeedbackSegment.bow(model,stack,player,ci.getReturnValue());
    }
}
