package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.NativeHandFov;
import com.google.gson.Gson;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("destiny2mod_projectiles")
@PrefixGameTestTemplate(false)
public final class NativeCameraTests {
    @GameTest(template="empty")
    public static void explicitGlobalDefaultPreservesIncomingLens(GameTestHelper h) {
        var json=new com.google.gson.JsonObject();
        json.addProperty("ads_uses_engine_default",true);
        json.addProperty("fov_axis","horizontal_16_9");
        var curve=new com.google.gson.JsonArray();
        for(int i=0;i<=1000;i++)curve.add(i/1000.0);
        json.add("ads_curve_samples",curve);
        var gson=new Gson();var camera=gson.fromJson(json,NativeHandFov.class);
        for(double incoming:new double[]{60,70,80})for(double progress:new double[]{0,.5,1})
            if(Math.abs(camera.resolve(incoming,progress)-incoming)>1e-6)
                throw new AssertionError("Global-default lens changed incoming hand FOV");
        json.remove("ads_uses_engine_default");
        json.addProperty("ads_fov_degrees",50);
        camera=gson.fromJson(json,NativeHandFov.class);
        camera.prepareFocus();
        double expected=Math.toDegrees(2*Math.atan(Math.tan(Math.toRadians(50)/2)/(double)(16f/9f)));
        if(Math.abs(camera.resolve(70,1)-expected)>1e-6)
            throw new AssertionError("Authored source ADS FOV no longer applied");
        h.succeed();
    }
}
