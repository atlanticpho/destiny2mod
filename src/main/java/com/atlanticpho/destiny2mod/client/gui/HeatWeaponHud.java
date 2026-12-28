package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.combat.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Uses the normal combat HUD anchor, GUI scale, visibility and inventory synchronization. */
public final class HeatWeaponHud {
    public static void row(GuiGraphics g,ItemStack stack,int x,int y,boolean active,
                           HeatWeaponProfile p,String reserve){
        // Thresholds belong to the base profile. Shot, cooling and vent rates do not affect this bar.
        var s=HeatWeapons.state(stack);
        int color=s.overheated()?0xffff7467:s.venting()?0xff70cbea:s.limiter()>0?0xff80df9d:0xfff4cb79;
        String percent=Math.round(s.heat()*100)+"%";
        text(g,percent,x+79,y+3,active?1f:.8f,color,true);
        text(g,reserve,x+84,y+4,.65f,0xffc3cbcf,false);
        int by=y+(active?19:13),bx=x+4,bw=92;
        g.fill(bx,by,bx+bw,by+3,0xff202b30);
        boolean dynamic=p.dynamic();
        int threshold=Math.round(bw*(dynamic?p.limiterThreshold:p.perfectVentThreshold));
        // Both the safe timing zone and live fill remain visible at every GUI scale.
        g.fill(dynamic?bx:bx+threshold,by,dynamic?bx+threshold:bx+bw,by+3,0xff456958);
        g.fill(bx,by+1,bx+Math.round(bw*s.heat()),by+3,color);
        g.fill(bx+threshold,by-1,bx+threshold+1,by+4,0xff9ddbb7);
        if(active){
            String key=s.overheated()?"hud.destiny2mod.overheated":s.perfect()?"hud.destiny2mod.perfect_vent":s.venting()?"hud.destiny2mod.venting":s.limiter()>0?"hud.destiny2mod.limiter":"hud.destiny2mod.heat";
            text(g,Component.translatable(key).getString(),x+41,y+13,.55f,color,false);
        }
    }
    private static void text(GuiGraphics g,String value,int x,int y,float scale,int color,boolean right){
        var font=Minecraft.getInstance().font;g.pose().pushPose();g.pose().translate(x,y,0);g.pose().scale(scale,scale,1);
        g.drawString(font,value,right?-font.width(value):0,0,color,false);g.pose().popPose();
    }
    private HeatWeaponHud(){}
}
