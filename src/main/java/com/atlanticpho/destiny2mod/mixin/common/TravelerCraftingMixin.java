package com.atlanticpho.destiny2mod.mixin.common;
import com.atlanticpho.destiny2mod.menu.BackpackCrafting;
import net.minecraft.world.inventory.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Pseudo @Mixin(targets="com.tiviacz.travelersbackpack.inventory.menu.BackpackBaseMenu",remap=false)
public abstract class TravelerCraftingMixin extends AbstractContainerMenu implements BackpackCrafting.Owner {
    protected TravelerCraftingMixin(MenuType<?> type,int id){super(type,id);}
    @Unique private BackpackCrafting destiny2mod$craft;
    public BackpackCrafting destiny2mod$crafting(){return destiny2mod$craft;}
    @Inject(method="addUpgradeSlots",at=@At("RETURN"))
    private void destiny2mod$add(CallbackInfo ci){
        if(destiny2mod$craft==null){try{var p=(Player)getClass().getField("player").get(this);destiny2mod$craft=new BackpackCrafting(this,p);}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}}
        for(var slot:destiny2mod$craft.slots)addSlot(slot);
    }
    @Inject(method="quickMoveStack",at=@At("HEAD"),cancellable=true)
    private void destiny2mod$move(Player p,int slot,CallbackInfoReturnable<ItemStack> ci){
        if(destiny2mod$craft==null)return;
        var craftingSlot=destiny2mod$craft.craftingSlot(slot);
        if(craftingSlot!=null)ci.setReturnValue(destiny2mod$craft.quickMove(p,craftingSlot));
    }
    @Inject(method="removed",at=@At("HEAD"))
    private void destiny2mod$close(Player p,CallbackInfo ci){if(destiny2mod$craft!=null)destiny2mod$craft.close();}
}
