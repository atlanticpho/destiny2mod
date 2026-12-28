package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFeedbackClock;
import com.atlanticpho.destiny2mod.mixin.client.NativeSolarCameraAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.joml.Vector3f;

/** Actual31DE presentation consumer. Sample camera banks once per render frame. It never writes player aim or creates a hit. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeSolarMcCameraFeedback {
    record Frame(Vec3 sourceLocalOffset,float pitch,float yaw,float roll) {}
    private static Object level;
    private static long frame=Long.MIN_VALUE;
    private static Frame cached=new Frame(Vec3.ZERO,0,0,0);
    @NativeRenderLayout.FrameEntry
    static Frame current(float partialTick) {
        var mc=Minecraft.getInstance();long current=GuardianPoseSockets.frame();
        if(level==mc.level&&frame==current)return cached;
        level=mc.level;frame=current;
        float[] offset=new float[3],angles=new float[3];
        if(mc.level!=null) {
            long now=NativeSolarMcClock.sourceTicks(mc.level.getGameTime())+(long)(Math.max(0,Math.min(1,partialTick))*NativeSolarMcClock.SOURCE_TICKS_PER_MC_TICK);
            for(var cast:NativeSolarGrenadeFactory.liveCasts()) {
                var value=cast.targets().feedback().sample(now);accumulate(value,offset,angles);
            }
            NativeFistsMcFeedback.accumulateCamera(now,offset,angles);
        }
        cached=new Frame(new Vec3(offset[0],offset[1],offset[2]),angles[0],angles[1],angles[2]);
        return cached;
    }
    static void accumulate(NativeSolarMcFeedback.Frame value,float[] offset,float[] angles){
        var p=value.sourceLocalOffset();
        offset[0]=NativeSolarFeedbackClock.chooseBankSlot(offset[0],(float)p.x);
        offset[1]=NativeSolarFeedbackClock.chooseBankSlot(offset[1],(float)p.y);
        offset[2]=NativeSolarFeedbackClock.chooseBankSlot(offset[2],(float)p.z);
        angles[0]=NativeSolarFeedbackClock.chooseBankSlot(angles[0],value.pitchRadians());
        angles[1]=NativeSolarFeedbackClock.chooseBankSlot(angles[1],value.yawRadians());
        angles[2]=NativeSolarFeedbackClock.chooseBankSlot(angles[2],value.rollRadians());
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void camera(ViewportEvent.ComputeCameraAngles event) {
        if(NativeSolarGrenadeFactory.liveCasts().isEmpty()&&!NativeFistsMcFeedback.hasLive())return;
        var value=current((float)event.getPartialTick());
        event.setPitch(event.getPitch()+(float)Math.toDegrees(value.pitch()));
        event.setYaw(event.getYaw()+(float)Math.toDegrees(value.yaw()));
        event.setRoll(event.getRoll()+(float)Math.toDegrees(value.roll()));
        Vec3 source=value.sourceLocalOffset();
        //Source actor-local axes are +Xforward,+Yleft,+Zup. MC camera-local
        //axes are +Xright,+Yup,-Zforward. Use this frame's real camera rotation.
        var moved=new Vector3f((float)-source.y,(float)source.z,(float)-source.x).rotate(event.getCamera().rotation());
        Vec3 position=event.getCamera().getPosition();
        ((NativeSolarCameraAccess)event.getCamera()).destiny2mod$solarSetPosition(position.x+moved.x,position.y+moved.y,position.z+moved.z);
    }
    private NativeSolarMcCameraFeedback() {}
    static void releaseWorld(Object world){if(level==world){level=null;frame=Long.MIN_VALUE;cached=new Frame(Vec3.ZERO,0,0,0);}}
}
