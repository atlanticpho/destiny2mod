package com.atlanticpho.destiny2mod.creativebench;

import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Transient one-gun container. Closing always returns the same stack to its owner. */
public final class CreativeWeaponBenchMenu extends AbstractContainerMenu {
    private final Player owner;
    private final BlockPos station;
    private final String token=UUID.randomUUID().toString();
    private ItemStack lastSent=ItemStack.EMPTY;
    private boolean sent;
    private final SimpleContainer weapon=new SimpleContainer(1){
        @Override public void setChanged(){super.setChanged();CreativeWeaponBenchMenu.this.slotsChanged(this);}
    };
    public CreativeWeaponBenchMenu(int id,Inventory inventory){this(id,inventory,null);}
    public CreativeWeaponBenchMenu(int id,Inventory inventory,BlockPos station){
        super(CreativeWeaponBenchRegistry.MENU.get(),id);this.owner=inventory.player;this.station=station;
        addSlot(new Slot(weapon,0,12,28){
            @Override public boolean mayPlace(ItemStack stack){return owner.isCreative()&&!owner.isSpectator()&&stack.getItem() instanceof GunItem;}
            @Override public int getMaxStackSize(){return 1;}
        });
        for(int row=0;row<3;row++)for(int col=0;col<9;col++)addSlot(new Slot(inventory,col+row*9+9,79+col*18,158+row*18));
        for(int col=0;col<9;col++)addSlot(new Slot(inventory,col,79+col*18,216));
    }
    void applyResult(ItemStack result){
        // The request owner sends the resulting state with its notice.
        lastSent=result.copy();sent=true;
        getSlot(0).set(result);
    }
    public ItemStack weapon(){return weapon.getItem(0);}
    public String token(){return token;}
    @Override public void slotsChanged(net.minecraft.world.Container container){
        if(!owner.level().isClientSide&&owner.isCreative()&&weapon().getItem() instanceof GunItem gun){
            ShotContext.ensureWeaponId(weapon());
            if(!weapon().has(ModDataComponents.WEAPON_PERK_DATA.get())){
                var defaults=WeaponPerkRegistry.firstSlots(gun.getGunId(weapon()),gun.getFixedRarity());
                if(defaults!=null)weapon().set(ModDataComponents.WEAPON_PERK_DATA.get(),defaults);
            }
        }
        super.slotsChanged(container);
    }
    @Override public boolean stillValid(Player player){
        if(player!=owner||!player.isAlive()||!player.isCreative()||player.isSpectator())return false;
        if(player.level().isClientSide)return true;
        return station!=null&&player.level().getBlockState(station).is(CreativeWeaponBenchRegistry.BLOCK.get())
            &&player.distanceToSqr(station.getX()+.5,station.getY()+.5,station.getZ()+.5)<=64;
    }
    @Override public void broadcastChanges(){
        super.broadcastChanges();
        if(owner instanceof ServerPlayer player&&player.containerMenu==this&&stillValid(player)
                &&(!sent||!ItemStack.matches(lastSent,weapon()))){
            sent=true;lastSent=weapon().copy();CreativeWeaponBenchService.sendState(player,this,"");
        }
    }
    @Override public ItemStack quickMoveStack(Player player,int index){
        if(index<0||index>=slots.size()||!stillValid(player))return ItemStack.EMPTY;
        var slot=slots.get(index);if(!slot.hasItem())return ItemStack.EMPTY;
        var stack=slot.getItem();var original=stack.copy();
        if(index==0){if(!moveItemStackTo(stack,1,37,true))return ItemStack.EMPTY;}
        else if(!(stack.getItem() instanceof GunItem)||!moveItemStackTo(stack,0,1,false))return ItemStack.EMPTY;
        if(stack.isEmpty())slot.setByPlayer(ItemStack.EMPTY);else slot.setChanged();
        if(stack.getCount()==original.getCount())return ItemStack.EMPTY;
        slot.onTake(player,stack);return original;
    }
    @Override public void removed(Player player){super.removed(player);if(!player.level().isClientSide)clearContainer(player,weapon);}
}
