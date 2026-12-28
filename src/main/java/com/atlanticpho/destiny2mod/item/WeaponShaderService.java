package com.atlanticpho.destiny2mod.item;

import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import java.nio.file.Path;

/** Cosmetic selection only. Resource availability is client-specific, item ownership is server authority. */
public final class WeaponShaderService {
    private WeaponShaderService(){}
    /** Player-selectable dyes only; original factory dyes remain part of every material. */
    public static boolean supports(net.minecraft.world.item.ItemStack stack){
        if (stack == null || !(stack.getItem() instanceof GunItem gun)) return false;
        var rarity=gun.getFixedRarity();
        return rarity==com.atlanticpho.destiny2mod.component.Rarity.RARE
            ||rarity==com.atlanticpho.destiny2mod.component.Rarity.LEGENDARY;
    }
    public static boolean valid(String shader){
        return shader!=null&&shader.length()<=128&&!shader.contains("..")&&!shader.equals(".")
            &&shader.matches("[a-z0-9_.-]+(?::[a-z0-9_./-]+)?");
    }
    public static Path directory(Path gameDirectory,String shader){
        if(!valid(shader))throw new IllegalArgumentException("Invalid shader identifier");
        Path root=gameDirectory.resolve("d2skins").toAbsolutePath().normalize();
        Path directory=root.resolve(shader.contains(":")?shader.replace(':','/'):"destiny2_shared/"+shader).normalize();
        if(!directory.startsWith(root))throw new IllegalArgumentException("Invalid shader directory");return directory;
    }
    public static ResourceLocation resource(String shader){
        if(!valid(shader))throw new IllegalArgumentException("Invalid shader identifier");
        ResourceLocation id=ResourceLocation.parse(shader.contains(":")?shader:"destiny2_shared:"+shader);
        return ResourceLocation.fromNamespaceAndPath(id.getNamespace(),"shaders/"+id.getPath()+".json");
    }
    public static boolean applyMainHand(ServerPlayer player,String weaponId,String shader){
        if(player.isSpectator()||!player.isAlive()||weaponId==null||weaponId.isEmpty())return false;
        var stack=player.getMainHandItem();
        if(IGun.getIGunOrNull(stack)==null||!weaponId.equals(ShotContext.weaponId(stack)))return false;
        if(!applyToStack(stack,shader))return false;
        player.getInventory().setChanged();player.inventoryMenu.broadcastChanges();
        if(player.containerMenu!=player.inventoryMenu)player.containerMenu.broadcastChanges();return true;
    }
    /** Mutates only an already-authorized stack; storage ownership/CAS belongs to ArmoryService. */
    public static boolean applyToStack(net.minecraft.world.item.ItemStack stack,String shader){
        if(IGun.getIGunOrNull(stack)==null||stack.getCount()!=1||!valid(shader))return false;
        if(!shader.equals("factory")&&!shader.equals("clear")&&!supports(stack))return false;
        if(shader.equals("factory")||shader.equals("clear"))stack.remove(ModDataComponents.GUN_SKIN.get());
        else stack.set(ModDataComponents.GUN_SKIN.get(),shader);
        return true;
    }
}
