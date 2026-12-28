package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** World zoom and declared source hand projection are independent.
 * API zoom/10 is a world-zoom adapter. NativeHandFov resolves the source
 * horizontal angle at its 16:9 reference aspect to Minecraft's vertical FOV.
 */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeGunFov {
    /** The manual pulse arm uses camera space while the normal gun hand pass is stowed. */
    public static boolean pulseThrowOwnsHandPass(int action,float elapsed) {
        return action==6&&elapsed>=3&&elapsed<23;
    }
    public static double magnify(double fov,double zoom,double progress) {
        if(!Double.isFinite(zoom)||zoom<1||zoom>20)return fov;
        double factor=1+(zoom-1)*Math.clamp(progress,0,1);
        return Math.toDegrees(2*Math.atan(Math.tan(Math.toRadians(fov)*.5)/factor));
    }
    @SubscribeEvent public static void fov(ViewportEvent.ComputeFov event) {
        var mc=Minecraft.getInstance();var p=mc.player;
        if(p==null||event.getCamera().getEntity()!=p||!mc.options.getCameraType().isFirstPerson())return;
        // A held/casting super owns its view. Its hidden inventory gun cannot
        // contribute an ADS zoom or a hand lens to that independent rig.
        var superState=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(p);
        if(superState!=null&&superState.consumesWeapons()
            ||com.atlanticpho.destiny2mod.client.NativeSuperCastContext.context(p)!=null)return;
        // Preserve the incoming hand lens (including environment modifiers) for this
        // independent skill rig. The world ADS lens and ordinary gun lens still apply.
        if(!event.usedConfiguredFov()&&pulseThrowOwnsHandPass(
                com.atlanticpho.destiny2mod.client.GuardianActionClient.actionKind(p),
                com.atlanticpho.destiny2mod.client.GuardianActionClient.throwTime(p,(float)event.getPartialTick())))return;
        // Golden owns this independent arm pass; the stowed item display does not own its lens.
        // Preserve the incoming MC hand lens without claiming an unresolved native Golden camera.
        if(!event.usedConfiguredFov()&&!p.isSpectator()
                &&NativeHunterGoldenHeldSource.firstPerson(p,(float)event.getPartialTick())!=null)return;
        var stack=p.getMainHandItem();
        // Magnification belongs to the display, independently of the animation
        // adapter and the server's gun-data cache (also valid on remote servers).
        TimelessAPI.getGunDisplay(stack).ifPresent(display->{
            float progress=IClientPlayerGunOperator.fromLocalPlayer(p).getClientAimingProgress((float)event.getPartialTick());
            var hand=WeaponArt.camera(stack,display.getNativeHandFov());
            event.setFOV(!event.usedConfiguredFov() && hand!=null
                ? hand.resolve(event.getFOV(),progress)
                : magnify(event.getFOV(),display.getIronZoom(stack),progress));
        });
    }
}
