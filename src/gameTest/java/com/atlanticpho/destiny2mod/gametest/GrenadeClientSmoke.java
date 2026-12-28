package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.client.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Opt-in checks in the existing disposable preview world, excluded from release. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class GrenadeClientSmoke {
    private static boolean prepared;private static volatile boolean ready;private static int ticks,startup;
    private static int sprintSamples;private static long firstSprintProgress=-1;private static boolean sprintAdvanced,stoppedAfterSprint;
    private static int adsAirSamples,adsGroundSamples;
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("destiny2mod.grenadeClientSmoke"))return;
        var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){if(++startup>2400)mc.stop();return;}
        if(!prepared){
            prepared=true;mc.setScreen(null);mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);
            mc.options.fov().set(70);mc.options.hideGui=false;mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
            var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);var level=p.serverLevel();
                level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
                for(int x=-6;x<=6;x++)for(int z=-35;z<=6;z++){
                    level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
                    for(int y=80;y<=85;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
                }
                p.setGameMode(GameType.CREATIVE);p.getAbilities().flying=false;p.onUpdateAbilities();
                p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(),true);
                p.getInventory().selected=0;var gun=new ItemStack(ModRegistry.GENERATED_GUNS.get(System.getProperty("destiny2mod.grenadeSmokeWeapon","weapon_1946491241")).value());
                gun.set(ModDataComponents.GUN_AMMO.get(),1);p.getInventory().setItem(0,gun);
                p.teleportTo(level,0,80,4,180,0);p.inventoryMenu.broadcastChanges();ready=true;
            });return;
        }
        if(!ready)return;ticks++;
        var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        if(ticks==80){capture(mc,"idle");checkPbr(mc);checkProjectileAudio(mc);}
        if(ticks==100)op.aim(true);
        if(ticks==106)capture(mc,"ads-entry");
        if(ticks==130)capture(mc,"ads-settled");
        // Keep ADS through the jump/landing cycle: this caught the rear stock
        // covering the sight when iron_view reused the distant hip camera.
        if(ticks==160)mc.player.jumpFromGround();
        if(ticks==164)capture(mc,"ads-jump");
        if(ticks==174)capture(mc,"ads-landing-entry");
        if(ticks==180)capture(mc,"ads-landing");
        if(ticks==190)capture(mc,"ads-recovered");
        if(ticks>=162&&ticks<=190){
            var display=TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow();
            var runner=display.getAnimationStateMachine().getAnimationController().getAnimation(0);
            if(runner==null)throw new AssertionError("ADS animation missing");
            if(runner.getTransitionTo()!=null)runner=runner.getTransitionTo();
            if(!runner.getAnimation().name.equals("native.80a8a0eb"))
                throw new AssertionError("ADS locomotion shake: "+runner.getAnimation().name);
            if(mc.player.onGround())adsGroundSamples++;else adsAirSamples++;
        }
        if(ticks==195)op.aim(false);
        if(ticks==80||ticks==130||ticks==200){
            var muzzle=com.atlanticpho.destiny2mod.client.render.ProjectileMuzzleCapture.forShot(mc.player.getMainHandItem());
            Destiny2Mod.LOGGER.info("[GrenadeSmoke] muzzle capture tick={} offset={}",ticks,muzzle);
            if(ticks==130 && Math.abs(muzzle.x)>.1)throw new AssertionError("ADS still using hip eye: "+muzzle);
            if(!com.atlanticpho.destiny2mod.combat.ProjectileMuzzle.valid(muzzle))throw new AssertionError("Invalid rendered muzzle: "+muzzle);
        }
        if(ticks==200)Destiny2Mod.LOGGER.info("[GrenadeSmoke] shoot={}",op.shoot());
        if(ticks==203)capture(mc,"shot");
        if(ticks==211)capture(mc,"recoil");
        if(ticks==234)capture(mc,"reload");
        if(ticks>=200&&ticks<=245){
            TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).ifPresent(display->{
                var sm=display.getAnimationStateMachine();var runner=sm.getAnimationController().getAnimation(0);
                if(runner!=null){if(runner.getTransitionTo()!=null)runner=runner.getTransitionTo();
                    Destiny2Mod.LOGGER.info("[GrenadeSmoke] tick={} clip={} progress={}",ticks,runner.getAnimation().name,runner.getProgressNs());}
            });
        }
        if(ticks==310)mc.setScreen(new com.atlanticpho.destiny2mod.client.gui.GunRefitScreen(mc.player.getMainHandItem()));
        if(ticks==320)capture(mc,"perks");
        if(ticks==330&&mc.screen!=null)mc.screen.children().stream().filter(c->c instanceof net.minecraft.client.gui.components.Button b&&b.getMessage().getString().startsWith("●"))
            .findFirst().ifPresent(mc.screen::setFocused);
        if(ticks==334)capture(mc,"perk-tooltip");
        if(ticks==350)mc.setScreen(new com.atlanticpho.destiny2mod.client.gui.WeaponWorkshopScreen(mc.player.getMainHandItem()));
        if(ticks==380)capture(mc,"mods");
        if(ticks==400)mc.setScreen(null);
        if(ticks>=410&&ticks<455){mc.options.keyUp.setDown(true);mc.options.keySprint.setDown(true);mc.player.setSprinting(true);}
        if(ticks==428||ticks==433||ticks==438)capture(mc,"sprint-"+ticks);
        if(ticks==455){mc.options.keyUp.setDown(false);mc.options.keySprint.setDown(false);mc.player.setSprinting(false);}
        if(ticks>=410&&ticks<=485){
            TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).ifPresent(display->{
                var runner=display.getAnimationStateMachine().getAnimationController().getAnimation(0);
                if(runner!=null){if(runner.getTransitionTo()!=null)runner=runner.getTransitionTo();
                    String clip=runner.getAnimation().name;long progress=runner.getProgressNs();
                    if(clip.equals("native.80a8a111")){
                        sprintSamples++;if(firstSprintProgress<0)firstSprintProgress=progress;
                        else if(progress!=firstSprintProgress)sprintAdvanced=true;
                    }
                    if(ticks>=470&&clip.equals("native.80a8a10b"))stoppedAfterSprint=true;
                    Destiny2Mod.LOGGER.info("[GrenadeSmoke] motion tick={} clip={} progress={} velocity={} distance={} grounded={}",
                        ticks,clip,progress,mc.player.getDeltaMovement(),mc.player.walkDist,mc.player.onGround());
                }
            });
        }
        if(ticks==480)capture(mc,"sprint-stopped");
        if(ticks==490){
            if(adsAirSamples<3||adsGroundSamples<3)throw new AssertionError("ADS jump/landing not exercised");
            Destiny2Mod.LOGGER.info("[GrenadeSmoke] PASS stable source ADS: {} airborne and {} grounded samples",adsAirSamples,adsGroundSamples);
            if(sprintSamples<5||!sprintAdvanced||!stoppedAfterSprint)throw new AssertionError("Native sprint input did not complete: samples="+sprintSamples+" advanced="+sprintAdvanced+" stopped="+stoppedAfterSprint);
            Destiny2Mod.LOGGER.info("[GrenadeSmoke] PASS native sprint input: {} samples; changing phase; return to idle",sprintSamples);mc.stop();
        }
    }
    private static void capture(Minecraft mc,String name){Screenshot.grab(mc.gameDirectory,"grenade-"+name+".png",mc.getMainRenderTarget(),m->Destiny2Mod.LOGGER.info("[GrenadeSmoke] screenshot {}",name));}
    private static void checkProjectileAudio(Minecraft mc){
        var profile=com.atlanticpho.destiny2mod.combat.GrenadeProfile.of(mc.player.getMainHandItem());
        if(profile==null || profile.flightSound.isBlank() || profile.impactSounds.length==0)throw new AssertionError("No projectile audio profile");
        var sounds=new java.util.ArrayList<String>();sounds.add(profile.flightSound);sounds.addAll(java.util.Arrays.asList(profile.impactSounds));
        for(String id:sounds){
            var event=mc.getSoundManager().getSoundEvent(net.minecraft.resources.ResourceLocation.parse(id));
            if(event==null || event.getWeight()==0)throw new AssertionError("Missing projectile audio event: "+id);
        }
        Destiny2Mod.LOGGER.info("[GrenadeSmoke] PASS projectile audio: {} spatial event definitions with media",sounds.size());
    }
    private static void checkPbr(Minecraft mc){
        if(!net.neoforged.fml.ModList.get().isLoaded("iris"))return;
        try{
            var manager=Class.forName("net.irisshaders.iris.pbr.texture.PBRTextureManager");
            var base=mc.getTextureManager().getTexture(net.minecraft.resources.ResourceLocation.parse("destiny2_gunpack:textures/gun/uv/"+System.getProperty("destiny2mod.grenadeSmokeWeapon","weapon_1946491241")+".png"));
            Object holder=manager.getMethod("getHolder",int.class).invoke(manager.getField("INSTANCE").get(null),base.getId());
            if(holder==null)throw new AssertionError("Iris never loaded MountainTop PBR companions");
            var type=Class.forName("net.irisshaders.iris.pbr.texture.PBRTextureHolder");
            int old=org.lwjgl.opengl.GL11.glGetInteger(org.lwjgl.opengl.GL11.GL_TEXTURE_BINDING_2D);
            try{for(String channel:new String[]{"normalTexture","specularTexture"}){
                var tex=(net.minecraft.client.renderer.texture.AbstractTexture)type.getMethod(channel).invoke(holder);
                com.mojang.blaze3d.platform.GlStateManager._bindTexture(tex.getId());
                int w=org.lwjgl.opengl.GL11.glGetTexLevelParameteri(org.lwjgl.opengl.GL11.GL_TEXTURE_2D,0,org.lwjgl.opengl.GL11.GL_TEXTURE_WIDTH);
                int h=org.lwjgl.opengl.GL11.glGetTexLevelParameteri(org.lwjgl.opengl.GL11.GL_TEXTURE_2D,0,org.lwjgl.opengl.GL11.GL_TEXTURE_HEIGHT);
                if(w<1024||h<1024)throw new AssertionError(channel+" uses fallback PBR: "+w+"x"+h);
                Destiny2Mod.LOGGER.info("[GrenadeSmoke] PASS Iris {} texture={} size={}x{}",channel,tex.getId(),w,h);
            }}finally{com.mojang.blaze3d.platform.GlStateManager._bindTexture(old);}
        }catch(ReflectiveOperationException e){throw new IllegalStateException("PBR probe failed",e);}
    }
}
