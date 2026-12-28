package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.entity.ShootResult;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Disposable synthetic fixture. Existing gun art is NOT a Renegades asset or delivery. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class HeatWeaponClientSmoke {
    private static int stage,age,startup;
    private static volatile boolean ready;
    private static volatile String dynamicInstance;
    private static volatile String failure;
    private static String capture;
    private static String startupScreen="";
    private static final List<Map<String,Object>> evidence=new ArrayList<>();
    private static final Map<Object,Object> previous=new IdentityHashMap<>();
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.heatWeaponClientSmoke");}
    private static void check(boolean ok,String why){if(!ok)throw new AssertionError("Heat fixture: "+why+" stage="+stage+" age="+age);}
    private static void next(int value){stage=value;age=0;}
    private static void server(Minecraft mc,java.util.function.Consumer<ServerPlayer> task){
        var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            try{task.accept(mc.getSingleplayerServer().getPlayerList().getPlayer(id));}
            catch(Throwable e){failure=e.toString();}
        });
    }
    private static void profile(ItemStack stack,boolean dynamic) throws Exception {
        var p=new HeatWeaponProfile();p.schema=1;p.parameterSource="minecraft_adapter";
        p.archetype=dynamic?"dynamic":"balanced";p.heatPerShot=.55f;p.passivePerTick=.0001f;p.ventPerTick=.01f;
        p.coolingDelayTicks=100;p.perfectVentThreshold=.9f;p.perfectVentMultiplier=4;
        p.limiterThreshold=.2f;p.limiterTicks=100;p.limiterHeatMultiplier=.5f;
        var common=GunDataAccess.gunData(stack).orElseThrow();
        var client=TimelessAPI.getClientGunIndex(((GunItem)stack.getItem()).getGunId(stack)).orElseThrow().getGunData();
        for(var data:List.of(common,client)){
            var field=data.getClass().getDeclaredField("heatWeapon");field.setAccessible(true);
            if(!previous.containsKey(data))previous.put(data,field.get(data));field.set(data,p);
        }
    }
    private static ItemStack fixture(net.minecraft.world.item.Item item,String name){
        var s=new ItemStack(item);((GunItem)item).initializeStoredComponents(s);ShotContext.ensureWeaponId(s);
        s.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,net.minecraft.network.chat.Component.literal(name+" [SYNTHETIC HEAT FIXTURE]"));
        s.set(ModDataComponents.GUN_AMMO.get(),0);s.set(ModDataComponents.GUN_RESERVE.get(),12);return s;
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) throws Exception {
        if(!enabled())return;var mc=Minecraft.getInstance();
        if(failure!=null)throw new AssertionError(failure);
        mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){
            check(++startup<2400,"world startup");
            if(startup%200==0){
                Destiny2Mod.LOGGER.info("[HeatFixture] startup screen={}",mc.screen==null?"none":mc.screen.getClass().getName());
                var path=mc.gameDirectory.toPath().resolve("heat-startup.png");
                try(var pixels=Screenshot.takeScreenshot(mc.getMainRenderTarget())){pixels.writeToFile(path);}
            }
            return;
        }
        check(++age<600,"stage timeout");
        var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        var stack=mc.player.getMainHandItem();var state=HeatWeapons.state(stack);
        switch(stage){
            case 0->{
                mc.setScreen(null);mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);
                mc.options.guiScale().set(2);mc.resizeDisplay();mc.options.hideGui=false;
                mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;
                mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
                mc.player.getInventory().selected=0;mc.player.connection.send(new ServerboundSetCarriedItemPacket(0));
                var a=fixture(ModRegistry.GENERATED_GUNS.get("weapon_2907129557").value(),"Dynamic");
                var b=fixture(ModRegistry.GENERATED_GUNS.get("weapon_1345867570").value(),"Balanced");
                profile(a,true);profile(b,false);
                server(mc,p->{
                    p.setGameMode(GameType.SURVIVAL);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
                    p.getInventory().clearContent();p.getInventory().selected=0;p.getInventory().setItem(0,a);p.getInventory().setItem(1,b);
                    dynamicInstance=ShotContext.weaponId(a);
                    p.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),0L);GunItem.clearReloadSession(p);
                    for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++)p.serverLevel().setBlockAndUpdate(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState());
                    p.serverLevel().setDayTime(6000);p.connection.teleport(.5,80,.5,180,0);p.connection.resetPosition();
                    p.inventoryMenu.broadcastChanges();ready=true;
                });next(1);
            }
            case 1->{if(ready&&age>60&&HeatWeapons.isHeat(stack)&&dynamicInstance.equals(ShotContext.weaponId(stack))){
                check(((GunItem)stack.getItem()).getCurrentAmmoCount(stack)==0,"fixture has no magazine");
                check(op.shoot()==ShootResult.SUCCESS,"real client fire with empty magazine");next(2);
            }}
            case 2->{if(age>20&&state.heat()>.4f){capture="shot";check(op.shoot()==ShootResult.SUCCESS,"second real shot");next(3);}}
            case 3->{if(age>20&&state.blocked()){
                check(op.shoot()==ShootResult.OVER_HEAT,"client rejects shot during forced vent");
                capture="forced-vent";op.reload();next(4);
            }}
            case 4->{if(state.blocked()&&state.heat()<=.18f){op.reload();next(5);}}
            case 5->{if(state.limiter()>0&&!state.venting()){
                capture="limiter";check(op.shoot()==ShootResult.SUCCESS,"limiter window resumes firing");next(6);
            }}
            case 6->{if(age>12&&state.heat()>.3f){op.reload();next(7);}}
            case 7->{if(state.mode()==HeatWeaponState.VENTING){capture="manual-vent";next(8);}}
            case 8->{if(age>10){
                mc.player.getInventory().selected=1;mc.player.connection.send(new ServerboundSetCarriedItemPacket(1));
                // Authored parameter binding is unresolved. This is an explicit high-heat GUI fixture.
                server(mc,p->{var s=p.getInventory().getItem(1);var n=new CompoundTag();n.putFloat("heat",.95f);n.putInt("delay",200);s.set(ModDataComponents.GUN_HEAT.get(),n);p.inventoryMenu.broadcastChanges();});
                next(9);
            }}
            case 9->{if(age>30&&stack.getItem()==ModRegistry.GENERATED_GUNS.get("weapon_1345867570").value()&&state.heat()>.9f){op.reload();next(10);}}
            case 10->{if(state.mode()==HeatWeaponState.PERFECT_VENT){capture="balanced-fast-vent";next(11);}}
            case 11->{if(age>25){mc.options.guiScale().set(3);mc.resizeDisplay();capture="scale-3";next(12);}}
            case 12->{if(age>20){mc.setScreen(new com.atlanticpho.destiny2mod.client.gui.GunRefitScreen(stack));next(13);}}
            case 13->{if(age>15){capture="refit";next(14);}}
            case 14->{if(age>10){
                check(evidence.size()==7,"all requested frames captured");
                var report=Map.of("synthetic_fixture",true,"new_weapons_installed",0,"native_parameter_validation",false,
                    "real_client_input_and_inventory_sync",true,"frames",evidence);
                Files.writeString(mc.gameDirectory.toPath().resolve("heat-client-receipt.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report));
                for(var row:previous.entrySet()){var field=row.getKey().getClass().getDeclaredField("heatWeapon");field.setAccessible(true);field.set(row.getKey(),row.getValue());}
                Destiny2Mod.LOGGER.info("HEAT_CLIENT_FIXTURE_PASS frames={} installed=0",evidence.size());mc.stop();next(15);
            }}
        }
    }
    @SubscribeEvent public static void label(RenderGuiEvent.Post event){
        if(!enabled())return;var mc=Minecraft.getInstance();
        event.getGuiGraphics().drawString(mc.font,"SYNTHETIC HEAT TEST - NOT RENEGADE WEAPON ASSETS",8,8,0xffffd080,true);
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event) throws Exception {
        if(!enabled())return;var mc=Minecraft.getInstance();
        if(mc.player==null&&mc.screen!=null&&mc.getOverlay()==null){
            String name=mc.screen.getClass().getName();
            if(!name.equals(startupScreen)){
                startupScreen=name;Destiny2Mod.LOGGER.info("[HeatFixture] startup screen={} buttons={}",name,
                    mc.screen.children().stream().filter(v->v instanceof net.minecraft.client.gui.components.AbstractButton)
                        .map(v->((net.minecraft.client.gui.components.AbstractButton)v).getMessage().getString()).toList());
                try(var pixels=Screenshot.takeScreenshot(mc.getMainRenderTarget())){pixels.writeToFile(mc.gameDirectory.toPath().resolve("heat-startup.png"));}
            }
            // The run owns a disposable copy of the GameTest level.dat, never a user's save.
            if(mc.screen instanceof net.minecraft.client.gui.screens.BackupConfirmScreen){
                for(var child:mc.screen.children())if(child instanceof net.minecraft.client.gui.components.Button button
                    &&button.getMessage().getString().equals("I know what I'm doing!")){button.onPress();break;}
            }
        }
        if(capture==null)return;
        check(org.lwjgl.opengl.GL11.glGetError()==0,"actual GUI GL state");
        var name=capture;capture=null;var file=mc.gameDirectory.toPath().resolve("screenshots/heat-"+name+".png");Files.createDirectories(file.getParent());
        try(var pixels=Screenshot.takeScreenshot(mc.getMainRenderTarget())){pixels.writeToFile(file);}
        evidence.add(Map.of("stage",name,"heat",HeatWeapons.state(mc.player.getMainHandItem()),
            "gui_scale",mc.getWindow().getGuiScale(),"screenshot",file.toAbsolutePath().toString()));
    }
    private HeatWeaponClientSmoke(){}
}
