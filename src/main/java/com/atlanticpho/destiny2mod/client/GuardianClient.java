package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.armor.GuardianMovementEvents;
import com.atlanticpho.destiny2mod.client.gui.GuardianClassScreen;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class GuardianClient {
    private static GuardianStatePacket state;
    private static net.minecraft.client.player.LocalPlayer appliedTo;
    private static boolean jumpHeld,offered;
    public static void receive(GuardianStatePacket packet){
        if(state!=null && packet.jumps()>state.jumps() && Minecraft.getInstance().player!=null)Minecraft.getInstance().player.fallDistance=0;
        if(!packet.equals(state)){state=packet;appliedTo=null;apply();}
        if(Minecraft.getInstance().screen instanceof GuardianClassScreen screen)screen.receive(packet);
    }
    private static void apply(){
        var player=Minecraft.getInstance().player;if(player==null || state==null)return;
        player.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),state.guardianClass());
        player.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),state.chosen());
        player.setData(ModAttachmentTypes.PLAYER_SHIELD.get(),Math.max(0,Math.min(50,state.shield())));
        player.setData(ModAttachmentTypes.AIR_JUMPS.get(),Math.max(0,Math.min(2,state.jumps())));
        appliedTo=player;
    }
    // Sample before vanilla performs its ground jump: the same press cannot trigger both jumps.
    @SubscribeEvent public static void pre(ClientTickEvent.Pre event){
        var mc=Minecraft.getInstance();boolean down=mc.options.keyJump.isDown();
        if(mc.player!=null && mc.screen==null && down && !jumpHeld && GuardianMovementEvents.canAirJump(mc.player))
            NetworkHandler.sendToServer(new GuardianJumpPacket());
        jumpHeld=down;
    }
    @SubscribeEvent public static void post(ClientTickEvent.Post event){
        var mc=Minecraft.getInstance();if(mc.player==null || mc.level==null || state==null)return;
        if(appliedTo!=mc.player)apply();
        if(!mc.isPaused())warlockJump(mc.player);
        if(!state.chosen() && !offered && mc.screen==null && mc.player.isAlive()){
            offered=true;mc.setScreen(new GuardianClassScreen());
        }
    }
    /**
     * 术士基础跳跃：每 tick 抵消 23.1% 的重力（0.08×0.231），等效重力 0.769×，
     * 于是跳跃高度与滞空时间各为其他职业的 1.3 倍（h∝v²/g、t∝v/g，同乘 1.3）。
     * 爆发滑翔/缓降（动作 38／35）期间速度由服务端驱动，这里不插手。
     */
    private static void warlockJump(net.minecraft.client.player.LocalPlayer p){
        if(p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())!=com.atlanticpho.destiny2mod.armor.GuardianClass.WARLOCK)return;
        if(p.onGround()||p.isInWaterOrBubble()||p.isInLava()||p.onClimbable()||p.isPassenger()||p.isFallFlying()||p.getAbilities().flying)return;
        int action=GuardianActionClient.actionKind(p);
        if(action==38||action==35)return;
        var air=GuardianActionClient.airMovementMotion(p);
        if(air!=null&&air.definition().action()==38)return;
        var v=p.getDeltaMovement();
        p.setDeltaMovement(v.x,v.y+0.0185,v.z);
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){state=null;appliedTo=null;jumpHeld=false;offered=false;}
    @SubscribeEvent public static void hud(RenderGuiEvent.Post event){
        var mc=Minecraft.getInstance();if(mc.player==null || state==null || mc.options.hideGui || mc.screen!=null)return;
        var g=event.getGuiGraphics();int x=(mc.getWindow().getGuiScaledWidth()-120)/2;
        g.fill(x,7,x+120,11,0x90515b65);g.fill(x,7,x+Math.round(120*Math.max(0,Math.min(50,state.shield()))/50),11,0xffb5dfed);
        String text="护盾 "+Math.round(state.shield())+"/50 · "+(state.chosen()?state.guardianClass().label():"未选择职业");
        g.drawCenteredString(mc.font,text,x+60,15,0xffd7e8ef);
    }
    private GuardianClient(){}
}
