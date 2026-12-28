package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.client.ghost.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.client.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Real Tab round trips for every bundled weapon state-machine family. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class GhostWeaponSmoke {
    private static int ticks, phase, started, gun;
    private static boolean prepared, sawDraw;
    private static volatile String failure;
    private static ItemStack stack(int index) {
        var item = switch(index) {
            case 0 -> ModRegistry.GENERATED_GUNS.get("weapon_1946491241").value();
            case 1 -> ModRegistry.SWEET_BUSINESS_GUN.get();
            case 2 -> ModRegistry.MINDBENDERS_GUN.get();
            case 3 -> ModRegistry.SUNSHOT_GUN.get();
            default -> ModRegistry.MOUNTAINTOP_GUN.get();
        };
        var stack = new ItemStack(item); stack.set(ModDataComponents.GUN_AMMO.get(), 1); return stack;
    }
    private static void check(boolean ok,String message) { if(!ok)throw new IllegalStateException(message); }
    private static void next(int value) { phase=value; started=ticks; }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        if(!Boolean.getBoolean("destiny2mod.ghostWeaponSmoke"))return;
        var mc=Minecraft.getInstance(); mc.noRender=false; mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen)mc.screen.onClose();
        if(++ticks>2400){Destiny2Mod.LOGGER.error("[GhostWeaponSmoke] FAIL timeout");mc.stop();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null)return;
        if(failure!=null){Destiny2Mod.LOGGER.error("[GhostWeaponSmoke] FAIL {}",failure);mc.stop();return;}
        mc.setScreen(null);
        try {
            if(!prepared){
                prepared=true;mc.options.setCameraType(CameraType.FIRST_PERSON);mc.options.framerateLimit().set(60);
                mc.options.renderDistance().set(6);mc.player.getInventory().selected=0;
                var id=mc.player.getUUID();
                mc.getSingleplayerServer().execute(()->{
                    try {
                        var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);
                        for(var e:p.serverLevel().getAllEntities())if(e instanceof com.atlanticpho.destiny2mod.ghost.GhostEntity)e.discard();
                        p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(),true);
                        p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
                        com.atlanticpho.destiny2mod.patrol.PatrolData.get(p.serverLevel()).tasks.clear();
                        p.getInventory().clearContent();p.getInventory().selected=0;
                        p.teleportTo(p.serverLevel(),.5,80,3.5,180,18);
                    }catch(Throwable e){failure=e.toString();}
                }); next(0);return;
            }
            int elapsed=ticks-started;
            if(phase==0&&elapsed>10){
                var item=stack(gun);var id=mc.player.getUUID();
                mc.getSingleplayerServer().execute(()->{
                    var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);
                    p.getInventory().setItem(0,item);p.inventoryMenu.broadcastChanges();
                }); next(1);
            }else if(phase==1&&elapsed>50){
                check(mc.player.getMainHandItem().is(stack(gun).getItem()),"equipped test gun");
                KeyMapping.click(GhostClient.SUMMON.getKey());next(2);
            }else if(phase==2&&elapsed>80){
                check(GhostFirstPerson.navigationActive()&&GhostFirstPerson.hidesHands(0),"gun stowed during navigation");
                check(GhostHands.ownsProjection(GhostClient.ownGhost()),"joint hand owns Ghost");
                sawDraw=false;KeyMapping.click(GhostClient.SUMMON.getKey());next(3);
            }else if(phase==3){
                var control=TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getAnimationStateMachine().getAnimationController();
                for(int track=0;track<32;track++){
                    var runner=control.getAnimation(track);if(runner==null)continue;
                    while(runner.getTransitionTo()!=null)runner=runner.getTransitionTo();
                    String name=runner.getAnimation().name;
                    boolean draw=name.equals("draw")||name.equals("native.80a8a0fa");
                    if(draw&&runner.getProgressNs()>0&&runner.getProgressNs()<runner.getAnimation().getMaxEndTimeS()*1e9){
                        if(!sawDraw){
                            Destiny2Mod.LOGGER.info("[GhostWeaponSmoke] active redraw gun={} clip={} track={}",stack(gun),name,track);
                            Screenshot.grab(mc.gameDirectory,"ghost-redraw-"+gun+".png",mc.getMainRenderTarget(),m->{});
                        }
                        sawDraw=true;
                        check(!GhostHands.blocksWeapon(),"draw starts after original hand put-away");
                        check(GhostFirstPerson.interceptGunInput(false),"combat waits until draw finishes");
                    }
                }
                if(elapsed>65){
                    check(sawDraw,"Tab recall must play active draw for "+stack(gun));
                    check(GhostClient.ownGhost()==null&&!GhostFirstPerson.interceptGunInput(false),"input restored after draw");
                    check(mc.player.getMainHandItem().getOrDefault(ModDataComponents.GUN_AMMO.get(),0)==1,"no accidental shot");
                    Destiny2Mod.LOGGER.info("[GhostWeaponSmoke] PASS gun={}",stack(gun));
                    if(++gun==5){Destiny2Mod.LOGGER.info("[GhostWeaponSmoke] PASS all five weapon Tab round trips");mc.stop();}else next(0);
                }
            }
        }catch(Throwable e){failure=e.toString();Destiny2Mod.LOGGER.error("[GhostWeaponSmoke] failed",e);}
    }
}
