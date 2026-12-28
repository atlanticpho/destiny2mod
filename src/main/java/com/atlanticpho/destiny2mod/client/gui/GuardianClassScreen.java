package com.atlanticpho.destiny2mod.client.gui;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.network.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
public final class GuardianClassScreen extends Screen {
 private long lastPreviewShot=-1,nextPreviewShot;private boolean previewPowered;private GuardianClass effectClass;
 private InspectTheme theme;private GuardianClass selected=GuardianClass.TITAN;private boolean waiting;private String notice="";private final GuardianPreview preview=new GuardianPreview();
 public GuardianClassScreen(){super(Component.literal("选择职业"));}
 public void receive(GuardianStatePacket packet){if(packet.chosen()){onClose();return;}if(!packet.notice().isEmpty()){notice=packet.notice();waiting=false;rebuildWidgets();}}
 @Override protected void init(){
  for(var slot:com.atlanticpho.destiny2mod.armor.ArmorSlot.values())
   com.atlanticpho.destiny2mod.client.render.armor.ArmorArtAssets.prepareDisplay(GuardianPreview.presetArt(selected,slot));
  theme=new InspectTheme(width,height);for(var c:GuardianClass.values()){int bx=337+c.ordinal()*87;var b=addRenderableWidget(new Button(theme.x(bx),theme.y(68),Math.round(57*theme.scale),Math.round(94*theme.scale),Component.literal(c.label()),button->{selected=c;rebuildWidgets();},supplier->supplier.get()){@Override protected void renderWidget(GuiGraphics g,int mx,int my,float dt){theme.push(g);banner(g,bx,c,selected==c,isHoveredOrFocused());theme.pop(g);}});b.active=!waiting;}
  var confirm=addRenderableWidget(theme.button(waiting?"正在确认…":"确认 "+selected.label(),410,288,130,24,b->{waiting=true;NetworkHandler.sendToServer(new ArmorRequestPacket(selected.ordinal()+1));rebuildWidgets();}));confirm.active=!waiting;addRenderableWidget(theme.button("Esc 返回",578,340,57,17,b->onClose()));}
    private static void banner(GuiGraphics g,int x,GuardianClass c,boolean chosen,boolean hover){
        int color=switch(c){case TITAN->0xffa15d61;case HUNTER->0xff5696bd;case WARLOCK->0xffd6b956;};
        int panel=chosen?0xffe9e7df:hover?0xff737d88:0xff38424b;
        int cx=x+28,ink=chosen?color:0xffd4dbe0;
        var out=g.bufferSource().getBuffer(net.minecraft.client.renderer.RenderType.gui());
        var pose=g.pose().last();
        strip(out,pose,x,x+57,68,x,x+57,142,color);
        strip(out,pose,x,x+57,142,x+28,x+29,162,color);
        strip(out,pose,x+1,x+56,69,x+1,x+56,142,panel);
        strip(out,pose,x+1,x+56,142,x+26,x+31,160,panel);
        if(c==GuardianClass.TITAN){
            strip(out,pose,cx-8,cx+8,92,cx-16,cx+16,100,ink);
            strip(out,pose,cx-16,cx+16,100,cx-16,cx+16,117,ink);
            strip(out,pose,cx-16,cx+16,117,cx-8,cx+8,125,ink);
            int cut=chosen?0xffe9e7df:0xff38424b;
            strip(out,pose,cx-16,cx-14,100,cx+15,cx+17,117,cut);
            strip(out,pose,cx+15,cx+17,100,cx-16,cx-14,117,cut);
        }else if(c==GuardianClass.HUNTER){
            for(int row=0;row<3;row++){
                int y=94+row*10;
                strip(out,pose,cx,cx+5,y,cx-11,cx-6,y+11,ink);
                strip(out,pose,cx-4,cx+1,y,cx+7,cx+12,y+11,ink);
            }
        }else for(int k=-1;k<=1;k++){
            int mid=cx+k*11;
            strip(out,pose,mid,mid+1,99,mid-11,mid+12,121,ink);
        }
    }
    private static void strip(com.mojang.blaze3d.vertex.VertexConsumer out,com.mojang.blaze3d.vertex.PoseStack.Pose pose,
                              int x1,int x2,int y1,int x3,int x4,int y2,int color){
        out.addVertex(pose,x1,y1,0).setColor(color);out.addVertex(pose,x3,y2,0).setColor(color);
        out.addVertex(pose,x4,y2,0).setColor(color);out.addVertex(pose,x2,y1,0).setColor(color);
 }
 @Override public boolean keyPressed(int key,int scan,int modifiers){
  if(key==org.lwjgl.glfw.GLFW.GLFW_KEY_V&&selected!=GuardianClass.TITAN){previewPowered=!previewPowered;return true;}
  if(key==org.lwjgl.glfw.GLFW.GLFW_KEY_R)return true;
  return super.keyPressed(key,scan,modifiers);
 }
 private void updateEffects(){
  long now=System.nanoTime();
  if(effectClass!=selected){effectClass=selected;lastPreviewShot=-1;nextPreviewShot=0;previewPowered=false;}
  boolean trigger=minecraft.isWindowActive()&&!waiting&&selected!=GuardianClass.TITAN&&com.mojang.blaze3d.platform.InputConstants.isKeyDown(minecraft.getWindow().getWindow(),org.lwjgl.glfw.GLFW.GLFW_KEY_R);
  if(trigger&&now>=nextPreviewShot){lastPreviewShot=now;nextPreviewShot=now+(selected==GuardianClass.HUNTER?430_000_000L:75_000_000L);}
  preview.effects(lastPreviewShot<0?-1:(now-lastPreviewShot)/50_000_000f,previewPowered);
 }
 @Override public boolean isPauseScreen(){return false;}
 @Override public void renderBackground(GuiGraphics g,int x,int y,float dt){}
 @Override public void render(GuiGraphics g,int x,int y,float dt){updateEffects();g.fill(0,0,width,height,0xff0c1015);theme.push(g);g.fillGradient(0,0,640,360,0xff070a0e,0xff252c32);preview.draw(g,153,326,145,-8,selected,null);g.fill(397,27,508,28,0xff8d9398);InspectTheme.heading(g,"选择职业",427,37,1.5f,115);InspectTheme.heading(g,selected.label(),352,201,1.7f,240);g.fill(352,213,552,214,0x887f858c);String description=switch(selected){case TITAN->"身披重甲，以力量守护战友，击碎敌阵。";case HUNTER->"灵活且勇猛，猎人行动敏捷，枪法如神。";case WARLOCK->"将宇宙奥秘化作武器，保护自己，毁灭敌人。";};g.drawWordWrap(font,InspectTheme.face(description,false),352,220,213,InspectTheme.MUTED);InspectTheme.text(g,notice,352,263,InspectTheme.GOLD);if(selected!=GuardianClass.TITAN)InspectTheme.text(g,"按住 R 试射 · V "+(previewPowered?"关闭强化":"预览强化"),352,251,InspectTheme.MUTED);theme.pop(g);super.render(g,x,y,dt);}
}
