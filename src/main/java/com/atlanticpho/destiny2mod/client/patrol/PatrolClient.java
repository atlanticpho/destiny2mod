package com.atlanticpho.destiny2mod.client.patrol;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.patrol.PatrolPacket;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Layout follows the original D2 left activity objective hierarchy; glyphs are redrawn. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class PatrolClient {
    public static CompoundTag state=new CompoundTag();
    public static boolean owns(java.util.UUID owner){var p=Minecraft.getInstance().player;return p!=null&&p.getUUID().equals(owner);}
    private static String notice="";
    private static long noticeUntil;
    public static void receive(CompoundTag n){
        if(n==null)return;var mc=Minecraft.getInstance();
        if(n.getBoolean("Offer")){mc.setScreen(new Offer(n));return;}
        if(n.getBoolean("Complete")&&!state.getBoolean("Complete")){notice="巡逻完成";noticeUntil=System.currentTimeMillis()+4500;}
        if(n.contains("Notice")){notice=n.getString("Notice");noticeUntil=System.currentTimeMillis()+4500;}state=n;
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){state=new CompoundTag();notice="";noticeUntil=0;}
    public static boolean target(BlockPos p){return state.getBoolean("Active")&&state.getBoolean("InDimension")&&BlockPos.of(state.getLong("Target")).distSqr(p)<4;}
    public static void diamond(GuiGraphics g,int x,int y,int color){for(int i=0;i<=5;i++){int j=5-i;g.fill(x+i,y+j,x+i+1,y+j+1,color);g.fill(x-i,y+j,x-i+1,y+j+1,color);g.fill(x+i,y-j,x+i+1,y-j+1,color);g.fill(x-i,y-j,x-i+1,y-j+1,color);}}
    @SubscribeEvent public static void hud(RenderGuiEvent.Post event){
        var mc=Minecraft.getInstance();if(mc.player==null||mc.options.hideGui||mc.screen!=null)return;var g=event.getGuiGraphics();var f=mc.font;
        int x=22,y=Math.max(58,g.guiHeight()/5),w=Math.min(244,g.guiWidth()/2-26);
        if(state.getBoolean("Active")){
            boolean done=state.getBoolean("Complete");int kind=state.getInt("Kind"),progress=state.getInt("Progress"),scan=state.getInt("ScanTicks");
            int accent=done?0xff8de0a8:0xffc8e6e9;
            if (!com.atlanticpho.destiny2mod.client.ghost.GhostOverlay.visible()) {
            g.pose().pushPose();g.pose().translate(x,y,0);g.pose().scale(.75f,.75f,1);g.pose().translate(-x,-y,0);
            g.fill(x-10,y-10,x+w,y+68,0x30202830);g.fill(x-10,y-10,x-8,y+68,accent);
            diamond(g,x,y,accent);g.drawString(f,"巡逻  /  "+(kind==4?"调查":kind==5?"收集":"扫描"),x+14,y-4,0xffeef4f4,false);
            String objective=done?"巡逻完成 · 领取奖励":kind==4?"调查两处现场":kind==5?"采集并交回样本":"扫描异常信号";g.drawString(f,objective,x,y+14,0xffffffff,false);
            boolean scanning=state.getBoolean("Scanning");
                var target=state.getBoolean("InDimension")?BlockPos.of(state.getLong("Target")):null;
                boolean inRange=!done&&kind!=4&&kind!=5&&scanning&&target!=null&&com.atlanticpho.destiny2mod.patrol.PatrolService.inScanRange(mc.player,target);
            String detail=done?"返回标记位置领取巡逻补给":kind==4?"现场 "+(progress+1)+" / 2 · 在视线内停留 "+(scan/20)+" / 3 秒":
                    kind==5?(progress==2?"返回原信标交付样本":"与标记交互取样  "+progress+" / 2"):"扫描地点  "+Math.min(progress+1,2)+" / 2  ·  "+(scanning?(inRange?"留在扫描区域":"扫描暂停 · 返回区域"):"靠近扫描点并交互");
            g.drawString(f,f.plainSubstrByWidth(detail,w-4),x,y+29,0xffd0d7df,false);
            double ratio=done?1:kind==4?scan/60d:kind==5?progress/3d:scan/(double)com.atlanticpho.destiny2mod.patrol.PatrolService.SCAN_DURATION_TICKS;g.fill(x,y+44,x+w-12,y+46,0x666f8192);g.fill(x,y+44,x+(int)((w-12)*Math.clamp(ratio,0,1)),y+46,accent);
                var center=target==null?null:Vec3.atCenterOf(target);
                int distance=target==null?0:(int)Math.ceil(mc.player.position().distanceTo(center));
                int seconds=state.getInt("Seconds");
            String footer=state.getBoolean("InDimension")?distance+" 米  ·  "+(done?"奖励待领取":String.format("%d:%02d",seconds/60,seconds%60)):"返回主世界继续巡逻";
            g.drawString(f,footer,x,y+54,0xffbccbd7,false);
            g.pose().popPose();
                if(center!=null){
                Vec3 delta=center.subtract(mc.player.getEyePosition());double angle=Math.atan2(-delta.x,delta.z)*180/Math.PI-mc.player.getYRot();angle=net.minecraft.util.Mth.wrapDegrees(angle);
                int mx=g.guiWidth()/2+(int)Math.clamp(angle*1.5,-g.guiWidth()/2d+28,g.guiWidth()/2d-28);int my=30;diamond(g,mx,my,accent);g.drawCenteredString(f,distance+"m",mx,my+9,accent);
                }
            }
        }
        if(System.currentTimeMillis()<noticeUntil){int cy=g.guiHeight()/2+20,cx=g.guiWidth()/2;g.fill(cx-112,cy-13,cx+112,cy+16,0xb0193337);g.fill(cx-112,cy-13,cx+112,cy-12,0xff8de0a8);g.drawCenteredString(f,notice,cx,cy-3,0xffeffff4);}
    }
    public static final class Offer extends Screen {
        private final CompoundTag offer;
        public Offer(CompoundTag offer){super(Component.literal("巡逻信标"));this.offer=offer;}
        @Override public boolean isPauseScreen(){return false;}
        @Override public void renderBackground(GuiGraphics g,int mx,int my,float partial){}
        @Override protected void init(){int x=width/2-105,y=height/2-33;
            if(!offer.getBoolean("Active")){button(x,y,"扫描  ·  机灵扫描两处信号",1);
                button(x,y+28,"调查  ·  在两处现场各停留 3 秒",4);
                button(x,y+56,"收集  ·  采集两份样本并返回",5);}
            else if(offer.getBoolean("Reward"))button(x,y,"领取待领巡逻奖励",2);
            else if(offer.getBoolean("Elsewhere"))button(x,y,"请返回原信标领取奖励",6);
            else button(x,y,"放弃当前巡逻",3);
            addRenderableWidget(Button.builder(Component.literal("关闭"),b->onClose()).bounds(x,y+86,210,20).build());
        }
        private void button(int x,int y,String title,int operation){addRenderableWidget(Button.builder(Component.literal(title),b->{if(operation!=6)NetworkHandler.sendToServer(new PatrolPacket.Action(operation,offer.getUUID("Site")));onClose();}).bounds(x,y,210,24).build());}
        @Override public void render(GuiGraphics g,int mx,int my,float partial){g.fill(width/2-140,height/2-82,width/2+140,height/2+80,0xef14202c);g.fill(width/2-140,height/2-82,width/2-137,height/2+80,0xff8bcfc4);g.drawCenteredString(font,title,width/2,height/2-70,0xffffffff);g.drawCenteredString(font,"守护者，接入地区巡逻网络",width/2,height/2-52,0xffb4c4cd);super.render(g,mx,my,partial);}
    }
}
