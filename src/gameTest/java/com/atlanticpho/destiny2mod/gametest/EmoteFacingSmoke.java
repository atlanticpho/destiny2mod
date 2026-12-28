package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.mobility.*;
import com.atlanticpho.destiny2mod.mobility.*;
import net.minecraft.client.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import org.lwjgl.glfw.GLFW;

/** Disposable client world: real request/state packets, renderer and camera separation. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class EmoteFacingSmoke {
    private static int phase,ticks,start,renders,lastRenders;
    private static float anchor,viewYaw,viewPitch;
    private static volatile boolean ready;
    private static volatile String failure;
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.emoteFacingSmoke");}
    private static void check(boolean value,String message){if(!value)throw new IllegalStateException(message);}
    private static void near(float a,float b){check(Math.abs(net.minecraft.util.Mth.wrapDegrees(a-b))<.01f,a+" != "+b);}
    private static void next(int value){phase=value;start=ticks;lastRenders=renders;}
    private static void turn(Minecraft mc,float yaw,float pitch){viewYaw=yaw;viewPitch=pitch;mc.player.setYRot(yaw);mc.player.setXRot(pitch);}
    private static void verify(Minecraft mc){
        var facing=EmoteClient.facingYaw(mc.player,0);check(facing!=null,"active emote facing missing");near(facing,anchor);
        near(mc.player.getYRot(),viewYaw);near(mc.player.getXRot(),viewPitch);
        check(renders>lastRenders,"actual player render not observed");
    }
    private static void capture(Minecraft mc,String name){Screenshot.grab(mc.gameDirectory,name,mc.getMainRenderTarget(),m->{});}
    @SubscribeEvent public static void render(RenderPlayerEvent.Pre event){
        if(!enabled()||event.getEntity()!=Minecraft.getInstance().player)return;
        var p=event.getEntity();Float facing=EmoteClient.facingYaw(p,event.getPartialTick());if(facing==null)return;
        try{near(p.getYRot(),facing);near(p.yRotO,facing);near(p.yBodyRot,facing);near(p.yBodyRotO,facing);
            near(p.yHeadRot,facing);near(p.yHeadRotO,facing);near(p.getXRot(),0);near(p.xRotO,0);renders++;
        }catch(Throwable ex){failure="render scope: "+ex;}
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!enabled())return;var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        mc.mouseHandler.releaseMouse();
        if(mc.getWindow().getWidth()<640||mc.getWindow().getHeight()<360){GLFW.glfwRestoreWindow(mc.getWindow().getWindow());GLFW.glfwSetWindowSize(mc.getWindow().getWindow(),1280,720);mc.resizeDisplay();return;}
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen)mc.screen.onClose();
        var path=mc.gameDirectory.toPath().toAbsolutePath().normalize().toString().replace('\\','/');
        if(!path.endsWith("/validation/runs/ghost-client-smoke"))throw new IllegalStateException("Refuse non-test world");
        if(mc.screen instanceof net.minecraft.client.gui.screens.BackupConfirmScreen)
            mc.screen.children().stream().filter(c->c instanceof net.minecraft.client.gui.components.Button b&&b.getMessage().getString().equals(net.minecraft.network.chat.Component.translatable("selectWorld.backupJoinConfirmButton").getString())).findFirst().ifPresent(c->((net.minecraft.client.gui.components.Button)c).onPress());
        if(++ticks>1800)failure="timeout phase "+phase;
        if(failure!=null){Destiny2Mod.LOGGER.error("[EmoteFacingSmoke] FAIL {}",failure);mc.stop();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null)return;
        try{
            if(phase==0){
                mc.setScreen(null);mc.options.hideGui=true;mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);mc.getToasts().clear();
                float yaw=mc.player.getYRot(),pitch=mc.player.getXRot(),body=mc.player.yBodyRot;
                try{EmoteFacing.render(mc.player,77,()->{throw new IllegalStateException("render-test");});throw new AssertionError("exception swallowed");}
                catch(IllegalStateException ex){check(ex.getMessage().equals("render-test"),"unexpected render error");}
                near(mc.player.getYRot(),yaw);near(mc.player.getXRot(),pitch);near(mc.player.yBodyRot,body);
                var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{try{
                    var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);EmoteService.cancel(p);MobilityService.clearVehicle(p);
                    p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);p.setInvulnerable(true);p.getInventory().clearContent();
                    p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_CLASS.get(),com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN);
                    for(var slot:com.atlanticpho.destiny2mod.armor.ArmorSlot.values())com.atlanticpho.destiny2mod.armor.ArmorEquipment.set(p,slot,net.minecraft.world.item.ItemStack.EMPTY);
                    var center=p.blockPosition();for(int x=-8;x<=8;x++)for(int z=-8;z<=8;z++)for(int y=219;y<=224;y++)
                        p.serverLevel().setBlockAndUpdate(new BlockPos(center.getX()+x,y,center.getZ()+z),y==219?Blocks.STONE.defaultBlockState():Blocks.AIR.defaultBlockState());
                    p.teleportTo(p.serverLevel(),center.getX()+.5,220,center.getZ()+.5,30,0);p.setOnGround(true);p.serverLevel().setDayTime(6000);ready=true;
                }catch(Throwable ex){failure=ex.toString();}});next(1);
            }else if(phase==1&&ready&&ticks-start>30){turn(mc,30,0);EmoteClient.request(EmoteService.WAVE);next(2);
            }else if(phase==2&&ticks-start>6){anchor=30;check(EmoteClient.facingYaw(mc.player,0)!=null,"wave packet received");turn(mc,-100,35);next(3);
            }else if(phase==3&&ticks-start>6){verify(mc);capture(mc,"emote-facing-wave.png");next(4);
            }else if(phase==4&&ticks-start>45){check(EmoteClient.facingYaw(mc.player,0)==null,"wave facing released");turn(mc,-100,0);EmoteClient.request(EmoteService.SIT);next(5);
            }else if(phase==5&&ticks-start>8){anchor=-100;turn(mc,160,-20);next(6);
            }else if(phase==6&&ticks-start>8){verify(mc);next(7);
            }else if(phase==7&&ticks-start>60){verify(mc);capture(mc,"emote-facing-sit.png");EmoteClient.request(EmoteService.STOP);next(8);
            }else if(phase==8&&ticks-start>8){verify(mc);turn(mc,65,40);next(9);
            }else if(phase==9&&ticks-start>8){verify(mc);next(10);
            }else if(phase==10&&ticks-start>50){check(EmoteClient.facingYaw(mc.player,0)==null,"sit exit facing released");turn(mc,65,0);next(11);
            }else if(phase==11&&ticks-start>10){EmoteClient.request(EmoteService.TOAST);next(12);
            }else if(phase==12&&ticks-start>8){anchor=65;turn(mc,-40,15);next(13);
            }else if(phase==13&&ticks-start>70){verify(mc);check(ToastProps.capturedCount()>0,"toast props missing");capture(mc,"emote-facing-toast-orbit.png");
                var remote=new net.minecraft.client.player.RemotePlayer(mc.level,new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"FacingObserver"));
                remote.setYRot(-140);EmoteClient.receive(new EmotePacket(remote.getUUID(),EmoteService.SIT,"titan",mc.level.getGameTime()-80,anchor));
                near(EmoteClient.facingYaw(remote,0),anchor);remote.setYRot(170);near(EmoteClient.facingYaw(remote,0),anchor);
                EmoteClient.receive(new EmotePacket(remote.getUUID(),EmoteService.STOP,"",0,0));check(EmoteClient.facingYaw(remote,0)==null,"remote stop leaked");
                EmoteClient.request(EmoteService.STOP);turn(mc,-135,-15);next(14);
            }else if(phase==14&&ticks-start>12){verify(mc);next(15);
            }else if(phase==15&&ticks-start>100){check(EmoteClient.facingYaw(mc.player,0)==null,"toast exit facing released");turn(mc,90,0);next(16);
            }else if(phase==16&&ticks-start>10){EmoteClient.request(EmoteService.SIT);next(17);
            }else if(phase==17&&ticks-start>8){check(EmoteClient.facingYaw(mc.player,0)!=null,"cancel fixture active");mc.options.keyUp.setDown(true);next(18);
            }else if(phase==18&&ticks-start>4){mc.options.keyUp.setDown(false);check(EmoteClient.facingYaw(mc.player,0)==null,"movement cancellation retained facing");mc.options.hideGui=false;
                Destiny2Mod.LOGGER.info("[EmoteFacingSmoke] PASS wave, sit enter/loop/exit, toast enter/loop/exit, independent yaw/pitch, actual render scope and restore, exception restore, remote state, movement cancellation; renderedFrames={}",renders);mc.stop();
            }
        }catch(Throwable ex){failure=ex.toString();Destiny2Mod.LOGGER.error("[EmoteFacingSmoke] failed",ex);}
    }
}
