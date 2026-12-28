package com.atlanticpho.destiny2mod.mixin.common;
import com.atlanticpho.destiny2mod.menu.BackpackCrafting;
import net.minecraft.world.inventory.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import java.util.List;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Pseudo @Mixin(targets="net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase",remap=false)
public abstract class SophisticatedCraftingMixin implements BackpackCrafting.Owner {
    @Shadow protected Player player;
    @Shadow public List<Slot> upgradeSlots;
    @Shadow public net.minecraft.core.NonNullList<ItemStack> remoteUpgradeSlots;
    @Shadow private net.minecraft.core.NonNullList<ItemStack> lastUpgradeSlots;
    @Shadow protected abstract void addUpgradeSlot(Slot slot);
    @Unique private BackpackCrafting destiny2mod$craft;
    public BackpackCrafting destiny2mod$crafting(){return destiny2mod$craft;}
    @Inject(method="addUpgradeSettingsContainers",at=@At("RETURN"))
    private void destiny2mod$add(Player p,CallbackInfo ci){
        if(!getClass().getName().startsWith("net.p3pp3rf1y.sophisticatedbackpacks."))return;
        if(destiny2mod$craft==null)destiny2mod$craft=new BackpackCrafting((AbstractContainerMenu)(Object)this,p);
        for(var slot:destiny2mod$craft.slots)addUpgradeSlot(slot);
    }
    @Inject(method="removeUpgradeSettingsSlots",at=@At("HEAD"))
    private void destiny2mod$detach(CallbackInfo ci){if(destiny2mod$craft!=null)for(int i=upgradeSlots.size()-1;i>=0;i--)if(destiny2mod$craft.slots.contains(upgradeSlots.get(i))){upgradeSlots.remove(i);lastUpgradeSlots.remove(i);remoteUpgradeSlots.remove(i);}}
    @Inject(method="quickMoveStack",at=@At("HEAD"),cancellable=true)
    private void destiny2mod$move(Player p,int slot,CallbackInfoReturnable<ItemStack> ci){
        if(destiny2mod$craft==null)return;
        var craftingSlot=destiny2mod$craft.craftingSlot(slot);
        if(craftingSlot!=null)ci.setReturnValue(destiny2mod$craft.quickMove(p,craftingSlot));
    }
    @Inject(method="removed",at=@At("HEAD"))
    private void destiny2mod$close(Player p,CallbackInfo ci){if(destiny2mod$craft!=null)destiny2mod$craft.close();}
}
