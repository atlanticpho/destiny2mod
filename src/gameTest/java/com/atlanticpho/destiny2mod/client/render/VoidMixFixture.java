package com.atlanticpho.destiny2mod.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import com.atlanticpho.destiny2mod.Destiny2Mod;

/** Repeated identical Work6 route through the game mixer. File offsets belong
 * to OpenAL Soft's isolated stereo wave device, not the pre-mix PCM probe. */
public final class VoidMixFixture {
    private static NativeSolarGrenadeAudio audio;
    public static void tick(Minecraft mc,int age){
        if(audio!=null){
            audio.frame(.05f);
            if(audio.idle()){audio.close();audio=null;}
        }
        if(age>320||age%80!=0)return;
        if(audio!=null)throw new IllegalStateException("Overlapping mixer samples");
        var camera=mc.gameRenderer.getMainCamera();
        int step=age/80;
        double distance=switch(step){case 0->6;case 1->-6;case 2->48;case 3->-48;default->0;};
        Destiny2Mod.LOGGER.info("[VoidFx] stereo offset={} distance={}",new java.io.File(System.getenv("D2_VOID_MIX_WAVE")).length(),distance);
        if(step==4)return;
        Vec3 point=camera.getPosition().add(new Vec3(camera.getLeftVector().x(),camera.getLeftVector().y(),camera.getLeftVector().z()).scale(distance));
        audio=new NativeSolarGrenadeAudio(mc.player,-8877L,4260353955L,0x80C35B0D,0,()->point,k->switch(k){
            case 0xDC44E70B,0xE729F6E8->1;
            case 0x6530DAFC->2.75;
            case 0x6A1C27EE->0;
            default->throw new IllegalStateException();
        });
        audio.create(1).start08(1,null,0);
    }
}
