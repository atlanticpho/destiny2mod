package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.compat.GuardianJeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.Optional;

/** Select the added 2x2 grid only on our page; every native 3x3 handler remains registered. */
@Pseudo @Mixin(targets="mezz.jei.library.recipes.RecipeTransferManager",remap=false)
public abstract class GuardianJeiTransferMixin {
    @Inject(method="getRecipeTransferHandler",at=@At("HEAD"),cancellable=true)
    private void destiny2mod$fallback(AbstractContainerMenu menu,IRecipeCategory<?> category,CallbackInfoReturnable<Optional<?>> ci){
        if(category.getRecipeType().equals(RecipeTypes.CRAFTING))GuardianJeiPlugin.fallback(menu).ifPresent(handler->ci.setReturnValue(Optional.of(handler)));
    }
}
