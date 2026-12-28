package com.atlanticpho.destiny2mod.client.input;

import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.network.ServerWeaponTriggerPacket;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Explicit local input / server validated remote input, never a shot-pulse timeout. */
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod",value=net.neoforged.api.distmarker.Dist.CLIENT)
public final class NativeTriggerInput {
    private record Held(ServerWeaponTriggerPacket input,Object world,long expires){}
    private static final Map<LivingEntity,Held> REMOTE=new WeakHashMap<>();
    private static Object world;
    private static void changed(){var next=Minecraft.getInstance().level;if(world!=next){REMOTE.clear();world=next;}}
    @net.neoforged.bus.api.SubscribeEvent public static void tick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event){changed();}
    public static void accept(ServerWeaponTriggerPacket input){
        changed();
        var mc=Minecraft.getInstance();if(mc.level==null)return;
        var entity=mc.level.getEntity(input.entityId());
        if(!(entity instanceof LivingEntity owner)||!owner.getUUID().equals(input.entityUuid())||owner==mc.player)return;
        var previous=REMOTE.get(owner);
        if(!input.down()){
            if(previous!=null&&same(previous.input,input))REMOTE.remove(owner);
        }else REMOTE.put(owner,new Held(input,mc.level,mc.level.getGameTime()+12));
    }
    private static boolean same(ServerWeaponTriggerPacket a,ServerWeaponTriggerPacket b){
        return a.slot()==b.slot()&&a.instance().equals(b.instance())&&a.gun().equals(b.gun());
    }
    public static boolean held(LivingEntity owner,ItemStack stack){
        changed();
        var mc=Minecraft.getInstance();var gun=IGun.getIGunOrNull(stack);
        if(owner==null||!owner.isAlive()||gun==null||owner.level()!=mc.level)return false;
        if(owner==mc.player)return mc.screen==null&&!mc.isPaused()&&mc.options.keyAttack.isDown()
            &&matches(owner,stack,gun.getGunId(stack),mc.player.getInventory().selected,ShotContext.weaponId(stack));
        var state=REMOTE.get(owner);if(state==null)return false;
        if(state.world!=mc.level||state.expires<mc.level.getGameTime()
            ||!matches(owner,stack,state.input.gun(),state.input.slot(),state.input.instance())){
            REMOTE.remove(owner);return false;
        }
        return true;
    }
    private static boolean matches(LivingEntity owner,ItemStack stack,net.minecraft.resources.ResourceLocation gun,int slot,String instance){
        if(instance.isEmpty()||!instance.equals(ShotContext.weaponId(stack)))return false;
        var item=IGun.getIGunOrNull(stack);var held=owner.getMainHandItem();var heldGun=IGun.getIGunOrNull(held);
        return item!=null&&heldGun!=null&&gun.equals(item.getGunId(stack))&&gun.equals(heldGun.getGunId(held))
            &&instance.equals(ShotContext.weaponId(held))&&(owner!=Minecraft.getInstance().player||Minecraft.getInstance().player.getInventory().selected==slot);
    }
    public static void clear(){REMOTE.clear();world=null;}
    private NativeTriggerInput(){}
}
