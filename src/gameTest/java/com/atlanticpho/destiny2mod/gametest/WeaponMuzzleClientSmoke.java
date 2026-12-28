package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.client.render.ProjectileMuzzleCapture;
import com.atlanticpho.destiny2mod.combat.ProjectileMuzzle;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.client.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Multiple actual models through render -> packet sampling. Disposable smoke world only. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class WeaponMuzzleClientSmoke {
    private static final String[] GUNS=System.getProperty("destiny2mod.muzzleSmokeWeapons",
        "mountaintop,weapon_1946491241,weapon_2907129557,weapon_1345867570,mindbenders").split(",");
    private static int ticks,index,phase,samples,startup;
    private static boolean prepared;
    private static volatile boolean ready;
    private static volatile String packetFailure;
    private static final java.util.Set<String> fired=java.util.concurrent.ConcurrentHashMap.newKeySet();
    @SubscribeEvent public static void serverProjectile(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if(!Boolean.getBoolean("destiny2mod.weaponMuzzleSmoke")||event.getLevel().isClientSide()||event.loadedFromDisk())return;
        if(!(event.getEntity() instanceof net.minecraft.world.entity.projectile.Projectile projectile)
            ||!(projectile.getOwner() instanceof net.minecraft.server.level.ServerPlayer player))return;
        if(!(projectile instanceof com.atlanticpho.destiny2mod.entity.DestinyBullet)
            &&!(projectile instanceof com.atlanticpho.destiny2mod.entity.MountaintopGrenade))return;
        var data=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(player).getDataHolder();
        if(!ProjectileMuzzle.valid(data.shotMuzzleViewOffset,data.shotMuzzleThirdPerson)) {packetFailure="live packet lost its rendered muzzle";return;}
        var expected=player.getEyePosition().add(ProjectileMuzzle.worldOffset(data.shotMuzzleViewOffset,player.getXRot(),player.getYRot()));
        if(projectile.position().distanceToSqr(expected)>1e-8) {packetFailure="server projectile ignored live packet muzzle";return;}
        String gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(player.getMainHandItem()).getGunId(player.getMainHandItem()).getPath();
        fired.add(gun+":"+data.shotMuzzleThirdPerson);
        Destiny2Mod.LOGGER.info("[WeaponMuzzleSmoke] NETWORK PASS gun={} third={} spawn={}",gun,data.shotMuzzleThirdPerson,projectile.position());
    }
    private static ItemStack weapon(String name) {
        return new ItemStack(switch(name) {
            case "mountaintop" -> ModRegistry.MOUNTAINTOP_GUN.get();
            case "sunshot" -> ModRegistry.SUNSHOT_GUN.get();
            case "sweetbusiness" -> ModRegistry.SWEET_BUSINESS_GUN.get();
            case "mindbenders" -> ModRegistry.MINDBENDERS_GUN.get();
            default -> ModRegistry.GENERATED_GUNS.get(name).value();
        });
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        if(!Boolean.getBoolean("destiny2mod.weaponMuzzleSmoke"))return;
        var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){if(++startup>1600)throw new AssertionError("Muzzle world startup timeout");return;}
        mc.player.getInventory().selected=0;
        if(!prepared) {
            prepared=true;mc.setScreen(null);mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);
            mc.options.hideGui=false;mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;
            mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
        }
        if(!ready) {
            if(ticks++!=0)return;
            int selected=index;var uuid=mc.player.getUUID();
            mc.getSingleplayerServer().execute(()->{
                var p=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);
                p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(),true);
                p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);p.getAbilities().flying=true;p.onUpdateAbilities();
                p.teleportTo(p.serverLevel(),0,100,0,0,0);
                var stack=weapon(GUNS[selected]);com.atlanticpho.destiny2mod.combat.ShotContext.ensureWeaponId(stack);
                stack.set(com.atlanticpho.destiny2mod.component.ModDataComponents.GUN_AMMO.get(),10);
                p.getInventory().selected=0;p.getInventory().setItem(0,stack);p.inventoryMenu.broadcastChanges();ready=true;
            });return;
        }
        ticks++;
        if(packetFailure!=null)throw new AssertionError("Muzzle network failure: "+packetFailure);
        if(ticks<65)return;
        var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        if((ticks-65)%25==0) {
            mc.options.setCameraType(phase<6?CameraType.FIRST_PERSON:phase<12?CameraType.THIRD_PERSON_BACK:CameraType.THIRD_PERSON_FRONT);
            mc.player.setYRot((phase%3)*90);mc.player.setXRot((phase%3-1)*30);
            mc.options.fov().set(phase%2==0?70:95);op.aim(phase%6>=3);
        }
        if((ticks-65)%25!=24)return;
        var offset=ProjectileMuzzleCapture.forShot(mc.player.getMainHandItem());
        if(!ProjectileMuzzle.valid(offset,phase>=6)||(phase<6&&-offset.z<.25)) {
            throw new AssertionError("Muzzle capture failed gun="+GUNS[index]+" phase="+phase+" offset="+offset+" status="+ProjectileMuzzleCapture.diagnostic());
        }
        Destiny2Mod.LOGGER.info("[WeaponMuzzleSmoke] PASS gun={} phase={} offset={}",GUNS[index],phase,offset);
        // Bow release is exercised through real charge packets by SourceBowTests;
        // this fixture checks its rendered anchor without bypassing that gate.
        if(phase%6==4&&com.atlanticpho.destiny2mod.combat.SourceBowProfile.of(mc.player.getMainHandItem())==null)
            Destiny2Mod.LOGGER.info("[WeaponMuzzleSmoke] shoot gun={} phase={} result={}",GUNS[index],phase,op.shoot());
        samples++;phase++;
        if(phase==18) {
            op.aim(false);phase=0;index++;ticks=0;ready=false;
            if(index==GUNS.length){
                Destiny2Mod.LOGGER.info("[WeaponMuzzleSmoke] COMPLETE {} guns {} rendered cases; network modes={}",GUNS.length,samples,fired);
                int expected=0;
                for(String name:GUNS){var stack=weapon(name);
                    if(com.atlanticpho.destiny2mod.item.GunDataAccess.bulletType(stack)==com.atlanticpho.destiny2mod.component.BulletType.PROJECTILE
                        &&com.atlanticpho.destiny2mod.combat.SourceBowProfile.of(stack)==null)expected+=2;
                }
                if(fired.size()!=expected)throw new AssertionError("Muzzle network expected "+expected+" actual modes="+fired);
                mc.stop();
            }
        }
    }
}
