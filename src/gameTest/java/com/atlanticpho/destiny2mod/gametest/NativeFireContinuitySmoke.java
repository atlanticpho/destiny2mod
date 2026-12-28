package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerRecoil;
import com.atlanticpho.destiny2mod.client.render.AdsReticleMotion;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.google.gson.*;
import net.minecraft.client.Minecraft;
import org.joml.Quaternionf;
import java.nio.file.Files;

/** Real fire/render A/B evidence. Does not assert original-game visual parity. */
final class NativeFireContinuitySmoke {
    private static final JsonArray frames=new JsonArray();
    private static long startShots;
    private static int tick;
    static void tick(Minecraft mc,int now)throws Exception {
        tick=now;
        if(now==1)mc.player.getInventory().selected=0;
        var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        if(now==85){mc.options.bobView().set(false);startShots=LocalPlayerRecoil.appliedShots;op.aim(true);}
        if(now==125||now==225){
            if(op.getClientAimingProgress(1)<.99)throw new AssertionError("ADS not settled");
            mc.options.keyAttack.setDown(true);
        }
        if(now==165||now==265)mc.options.keyAttack.setDown(false);
        if(now==90||now==190){
            var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);
                p.getMainHandItem().set(ModDataComponents.GUN_AMMO.get(),GunDataAccess.magazineSize(p.getMainHandItem()));
                p.inventoryMenu.broadcastChanges();
            });
        }
        if(now==315){
            if(LocalPlayerRecoil.appliedShots-startShots<4||frames.size()<100)throw new AssertionError("Insufficient real shots/frames");
            var report=new JsonObject();report.addProperty("shots",LocalPlayerRecoil.appliedShots-startShots);
            report.addProperty("original_visual_parity_verified",false);report.add("frames",frames);
            Files.writeString(mc.gameDirectory.toPath().resolve("native-fire-continuity.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report));
            mc.stop();
        }
    }
    static void frame(Minecraft mc){
        if(mc.player==null||tick<105||tick>310)return;
        var display=TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow();
        var path=display.getGunModel().getMuzzleFlashPosPath();
        if(path==null||path.size()<2)throw new AssertionError("Missing weapon mount path");
        var bone=path.get(path.size()-2);
        var row=new JsonObject();row.addProperty("tick",tick);row.addProperty("time_ns",System.nanoTime());
        row.addProperty("shot",LocalPlayerRecoil.appliedShots-startShots);row.addProperty("pitch",mc.player.getXRot());
        var q=new Quaternionf(bone.additionalQuaternion);var rotation=new JsonArray();
        rotation.add(q.x);rotation.add(q.y);rotation.add(q.z);rotation.add(q.w);row.add("rotation",rotation);
        if(AdsReticleMotion.actualOpticNdc!=null){row.addProperty("optic_x",AdsReticleMotion.actualOpticNdc.x);row.addProperty("optic_y",AdsReticleMotion.actualOpticNdc.y);}
        frames.add(row);
    }
}
