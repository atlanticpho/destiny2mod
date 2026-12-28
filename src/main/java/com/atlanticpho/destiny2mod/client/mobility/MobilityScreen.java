package com.atlanticpho.destiny2mod.client.mobility;
import com.mojang.math.Axis;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
public final class MobilityScreen extends Screen implements com.atlanticpho.destiny2mod.client.gui.GuardianMenuSession.Child {
 @Override public Screen parent(){return parent;}
 private final Screen parent;
 private com.atlanticpho.destiny2mod.client.gui.InspectTheme theme;
 public MobilityScreen(Screen parent){super(Component.literal("快雀"));this.parent=parent;}
 @Override protected void init(){theme=new com.atlanticpho.destiny2mod.client.gui.InspectTheme(width,height);addRenderableWidget(theme.button("返回",510,308,100,22,b->onClose()));}
 @Override public boolean keyPressed(int key,int scan,int mods){if(com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys.matches(com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys.BACK,key,scan)){onClose();return true;}return super.keyPressed(key,scan,mods);}
 @Override public boolean mouseClicked(double x,double y,int button){if(button>1&&keyPressed(-100-button,0,0))return true;return super.mouseClicked(x,y,button);}
 @Override public boolean isPauseScreen(){return false;}
 @Override public void onClose(){minecraft.setScreen(parent);}
 @Override public void renderBackground(GuiGraphics g,int x,int y,float d){}
 @Override public void render(GuiGraphics g,int mx,int my,float dt){
  g.fillGradient(0,0,width,height,0xff65616d,0xff1b2b35);
  theme.push(g);g.fill(0,0,640,3,0xffb7a96d);com.atlanticpho.destiny2mod.client.gui.InspectTheme.heading(g,"Wayfarer Zero",30,32,2,540);com.atlanticpho.destiny2mod.client.gui.InspectTheme.text(g,"快雀 · 已装备",30,59,0xffb6bac3);theme.pop(g);
  var pose=g.pose();pose.pushPose();pose.translate(width*.56,height*.59,120);float scale=Math.min(width/5f,height/3f);pose.scale(scale,-scale,scale);pose.mulPose(Axis.XP.rotationDegrees(18));
  SparrowRenderer.draw(pose,g.bufferSource(),0xf000f0,135);g.flush();pose.popPose();
  theme.push(g);g.fill(0,339,640,360,0xdd111922);com.atlanticpho.destiny2mod.client.gui.InspectTheme.text(g,com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys.label(com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys.BACK)+" 返回",30,347,0xffb6bac3);theme.pop(g);super.render(g,mx,my,dt);
 }
}
