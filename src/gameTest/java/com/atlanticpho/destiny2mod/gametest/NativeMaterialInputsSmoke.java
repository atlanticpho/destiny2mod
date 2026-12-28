package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.render.NativeMaterialFiringInput;
import com.atlanticpho.destiny2mod.client.render.NativeObjectChannels;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import java.nio.file.Files;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

/** Real local charge/accepted firing, plus a separately labelled remote protocol fixture. */
final class NativeMaterialInputsSmoke {
    private static final String[] GUNS={"weapon_4103414242","weapon_1363238943","weapon_814876685","weapon_720351794","weapon_3260753130"};
    private static final JsonArray RESULTS=new JsonArray();
    private static int index=-1,tick,wait;
    private static volatile boolean equipped;
    private static volatile int remoteId=-1;
    private static JsonObject row;
    private static float maxCharge,maxEquipped;
    private static long serial,copySerial;
    static void tick(Minecraft mc){
        mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);
        var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        if(index<0||tick==180){
            if(++index==GUNS.length){
                try{Files.writeString(mc.gameDirectory.toPath().resolve("native-material-inputs-acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(RESULTS));}
                catch(Exception error){throw new IllegalStateException(error);}
                Destiny2Mod.LOGGER.info("[NativeMaterialInputs] PASS {}",RESULTS);mc.stop();return;
            }
            tick=wait=0;equipped=false;maxCharge=maxEquipped=0;op.aim(false);
            row=new JsonObject();row.addProperty("weapon",GUNS[index]);
            com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.resetBowMipSamplesForTest();
            var uuid=mc.player.getUUID();var slug=GUNS[index];
            mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);
                var stack=new ItemStack(ModRegistry.GENERATED_GUNS.get(slug).value());
                com.atlanticpho.destiny2mod.combat.ShotContext.ensureWeaponId(stack);
                stack.set(ModDataComponents.GUN_AMMO.get(),com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(stack));
                player.getInventory().setItem(0,stack);player.getInventory().setItem(1,ItemStack.EMPTY);player.getInventory().selected=0;
                player.inventoryMenu.broadcastChanges();equipped=true;
            });mc.player.getInventory().selected=0;return;
        }
        if(!equipped||tick==0&&!mc.player.getMainHandItem().is(ModRegistry.GENERATED_GUNS.get(GUNS[index]).value())){
            if(++wait>1200)throw new AssertionError("Material input equip timeout");return;
        }
        tick++;
        var stack=mc.player.getMainHandItem();
        boolean beam=index<2;
        if(tick>=40&&tick<90)mc.options.keyAttack.setDown(true);
        if(beam&&tick<120)NativeMaterialFiringInput.sample(stack,mc.player,clock(mc),0);
        if(!beam){
            var values=NativeObjectChannels.renderSnapshot(mc.player,stack);
            if(values.containsKey("7AA347DD"))maxCharge=Math.max(maxCharge,values.get("7AA347DD")[0]);
            if(values.containsKey("1C433B39"))maxEquipped=Math.max(maxEquipped,values.get("1C433B39")[0]);
        }
        if(tick==60){
            if(beam)copySerial=NativeMaterialFiringInput.snapshot(mc.player).serial();
            mc.player.getInventory().setItem(0,stack.copy());
        }
        if(tick==65){
            if(beam)require(NativeMaterialFiringInput.snapshot(mc.player).serial()==copySerial,"Copied stack reset the same weapon instance");
            else {var values=NativeObjectChannels.renderSnapshot(mc.player,stack);
                require(values.containsKey("7AA347DD")&&values.get("7AA347DD")[0]>.3f,"Copied stack lost active bow charge");}
            row.addProperty("copied_stack_kept_session",true);
        }
        if(tick==75&&beam){
            var s=NativeMaterialFiringInput.snapshot(mc.player);
            require(s!=null&&s.shots()>0&&s.value()==1&&s.held(),"Real held shots did not drive material lifecycle");
            serial=s.serial();row.addProperty("real_local_shots",s.shots());row.addProperty("held_lifecycle",s.value());
            if(index==0){var proof=com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.bowMipSamplesForTest().get(56);
                require(proof!=null&&proof.get("changed_rgb_pixels")>0,"Original scoped Divinity layer has no visible real firing pixels");
                row.add("divinity_dynamic_layer_pixels",new Gson().toJsonTree(proof));}
        }
        if(tick==100){
            if(beam){var s=NativeMaterialFiringInput.snapshot(mc.player);require(s!=null&&s.value()==0&&!s.held(),"Release retained weapon_firing");row.addProperty("release_zero",true);}
            else {require(maxCharge>.7f,"Real draw fraction never reached consumed material input");row.addProperty("max_consumed_charge",maxCharge);
                if(index==2){require(maxEquipped>.9f,"Trinity equip intro remained at zero");row.addProperty("max_equipped_intro",maxEquipped);}}
        }
        if(tick==105&&index==0){
            var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var p=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);
                var stand=new net.minecraft.world.entity.decoration.ArmorStand(p.serverLevel(),2,80,2);
                stand.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,p.getMainHandItem().copy());
                p.serverLevel().addFreshEntity(stand);remoteId=stand.getId();
            });
        }
        if(tick==105&&!beam)op.aim(true);
        if(tick==130&&!beam){
            var values=NativeObjectChannels.renderSnapshot(mc.player,stack);
            require(values.containsKey("79FD498A")&&values.get("79FD498A")[0]>.99f,"Bow ADS never reached consumed material input");
            row.addProperty("consumed_ads",values.get("79FD498A")[0]);
            if(index==2){var proof=com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.bowMipSamplesForTest().get(53);
                require(proof!=null&&proof.get("ads_changed_rgb_pixels")>0,"Trinity ADS alias consumer did not draw visible pixels");
                row.add("trinity_ads_layer_pixels",new Gson().toJsonTree(proof));}
        }
        if(tick==140&&!beam)op.aim(false);
        if((tick==115||tick==135)&&index==0){
            boolean down=tick==115;var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var viewer=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);var actor=viewer.serverLevel().getEntity(remoteId);
                if(!(actor instanceof net.minecraft.world.entity.LivingEntity owner))throw new AssertionError("Missing remote actor");
                var gun=owner.getMainHandItem();var id=IGun.getIGunOrNull(gun).getGunId(gun);
                com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(new com.atlanticpho.destiny2mod.network.ServerWeaponTriggerPacket(owner.getId(),owner.getUUID(),down,id,0,com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(gun)),viewer);
                if(down)com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(new com.atlanticpho.destiny2mod.network.message.ServerMessageGunShoot(owner.getId(),gun,67),viewer);
            });
        }
        if(index==0&&tick>=120&&tick<=140){
            var actor=mc.level.getEntity(remoteId);
            require(actor instanceof net.minecraft.world.entity.LivingEntity,"Remote actor did not sync");
            var owner=(net.minecraft.world.entity.LivingEntity)actor;
            // Refresh the explicit remote heartbeat before its 12-tick safety expiry.
            if(tick==124){var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var viewer=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);var serverActor=(net.minecraft.world.entity.LivingEntity)viewer.serverLevel().getEntity(remoteId);
                var gun=serverActor.getMainHandItem();com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(new com.atlanticpho.destiny2mod.network.ServerWeaponTriggerPacket(serverActor.getId(),serverActor.getUUID(),true,IGun.getIGunOrNull(gun).getGunId(gun),0,com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(gun)),viewer);
            });}
            float firing=NativeMaterialFiringInput.sample(owner.getMainHandItem(),owner,clock(mc),0);
            if(tick==122)require(firing==1,"One remote shot lost sustained held lifecycle: "+NativeMaterialFiringInput.snapshot(owner)
                +" trigger="+com.atlanticpho.destiny2mod.client.input.NativeTriggerInput.held(owner,owner.getMainHandItem())
                +" instance="+com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(owner.getMainHandItem()));
            if(tick==140){require(firing==0,"Remote release retained lifecycle");row.addProperty("remote_protocol_fixture","start + accepted shot + heartbeat + release");}
        }
        if(tick==145){mc.player.getInventory().selected=1;}
        if(tick==150){
            if(beam)require(NativeMaterialFiringInput.snapshot(mc.player)==null,"Switch leaked material lifecycle");
            mc.player.getInventory().selected=0;
        }
        if(tick==170){
            if(beam){NativeMaterialFiringInput.sample(mc.player.getMainHandItem(),mc.player,clock(mc),0);var s=NativeMaterialFiringInput.snapshot(mc.player);require(s!=null&&s.serial()!=serial&&s.value()==0,"Reequip retained old firing session");}
            row.addProperty("switch_reset",true);RESULTS.add(row);
        }
    }
    private static double clock(Minecraft mc){return Math.floor((mc.level.getGameTime()+mc.getTimer().getGameTimeDeltaPartialTick(true))*3)/60.0;}
    private static void require(boolean value,String message){if(!value)throw new AssertionError(message);}
}
