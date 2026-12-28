package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Matrix4f;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.client.renderer.item.GunItemRenderer;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Shared 640 x 360 inspection canvas. Widgets retain native hit testing and narration. */
public final class InspectTheme {
    public static final int WHITE=0xfff1f2f3, MUTED=0xffb6bac3, GOLD=0xffd6bd65;
    public final float scale;
    public final int ox,oy;
    private GunItemRenderer renderer;
    private GuiRenderResources.View view(ItemStack stack){
        var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);
        String id=gun==null?"":gun.getGunId(stack).toString();
        return GuiRenderResources.view(id);
    }
    public InspectTheme(int width,int height){scale=Math.min(width/640f,height/360f);ox=Math.round((width-640*scale)/2);oy=Math.round((height-360*scale)/2);}
    int x(int x){return ox+Math.round(x*scale);} int y(int y){return oy+Math.round(y*scale);}
    public void push(GuiGraphics g){g.pose().pushPose();g.pose().translate(ox,oy,0);g.pose().scale(scale,scale,1);}
    public void pop(GuiGraphics g){g.pose().popPose();}
    /** Vanilla's entity scissor takes GUI coordinates, not coordinates in the themed pose. */
    public void player(GuiGraphics g,int left,int top,int right,int bottom,int size,float offset){
        pop(g);
        try{net.minecraft.client.gui.screens.inventory.InventoryScreen.renderEntityInInventoryFollowsAngle(g,x(left),y(top),x(right),y(bottom),Math.round(size*scale),offset,-.12f,0,Minecraft.getInstance().player);}
        finally{g.flush();com.mojang.blaze3d.systems.RenderSystem.clear(256,Minecraft.ON_OSX);push(g);}
    }
    public static Component face(String text,boolean title){return Component.literal(text).withStyle(Style.EMPTY.withFont(ResourceLocation.fromNamespaceAndPath("destiny2mod",title?"inspect_title":"inspect")));}
    public static void text(GuiGraphics g,String text,int x,int y,int color){g.drawString(Minecraft.getInstance().font,face(text,false),x,y,color,false);}
    public static void heading(GuiGraphics g,String text,int x,int y,float size,int maxWidth){
        var font=Minecraft.getInstance().font;var label=face(text,true);
        float s=Math.min(size,maxWidth/(float)Math.max(1,font.width(label)));
        g.pose().pushPose();g.pose().translate(x,y,0);g.pose().scale(s,s,1);g.drawString(font,label,0,0,WHITE,false);g.pose().popPose();
    }
    private static Rarity rarity(ItemStack stack){
        return stack.getItem() instanceof com.atlanticpho.destiny2mod.item.GunItem item ? item.getFixedRarity()
                :stack.getOrDefault(ModDataComponents.RARITY.get(),Rarity.LEGENDARY);
    }
    void background(GuiGraphics g,int width,int height,ItemStack stack){
        var rarity=rarity(stack);
        g.fill(0,0,width,height,0xff171b22);push(g);
        g.fillGradient(0,0,640,360,0xff53515f,0xff202733);
        g.fillGradient(0,0,640,360,rarity==Rarity.EXOTIC?0x80404749:0x30433549,rarity==Rarity.EXOTIC?0xcc080b10:0xaa141920);
        for(int radius:new int[]{110,156})for(int angle=0;angle<360;angle+=2){double rad=Math.toRadians(angle);int x=440+(int)(Math.cos(rad)*radius),y=175+(int)(Math.sin(rad)*radius);g.fill(x,y,x+1,y+1,0x186f7c8b);}
        int accent=switch(rarity){case EXOTIC->0xffbca33f;case LEGENDARY->0xff6b507f;case RARE->0xff466c94;case UNCOMMON->0xff47764b;case COMMON->0xff6b747b;};
        g.fill(0,0,640,14,(accent&0xffffff)|0x55000000);g.fill(0,14,640,17,accent);
        g.fill(0,339,640,360,0x6010141b);
        // Fine technical grid leaves the weapon silhouette unobstructed.
        for(int x=40;x<294;x+=12)g.fill(x,122,x+1,318,0x077f91a4);
        for(int y=122;y<319;y+=12)g.fill(40,y,294,y+1,0x077f91a4);
        g.fill(40,32,76,68,accent);g.renderOutline(40,32,36,36,rarity==Rarity.EXOTIC?GOLD:MUTED);
        var profile=view(stack);
        var icon=gearIcon(stack);
        if(icon!=null)g.blitSprite(icon,42,34,32,32);
        else{g.pose().pushPose();g.pose().translate(42,34,0);g.pose().scale(2,2,1);g.renderItem(stack,0,0);g.pose().popPose();}
        heading(g,stack.getHoverName().getString().toUpperCase(java.util.Locale.ROOT),85,46,2.0f,510);
        text(g,com.atlanticpho.destiny2mod.item.DestinyEquipmentItem.rarityCN(rarity)+"  /  "+(profile!=null?profile.type():"武器整备")+"  ·  "+com.atlanticpho.destiny2mod.item.GunDataAccess.element(stack).label+"  ·  T"+stack.getOrDefault(ModDataComponents.TIER.get(),1),86,66,MUTED);
        pop(g);
    }
    public static void section(GuiGraphics g,String label,int x,int y,int width){text(g,label,x,y,MUTED);g.fill(x,y+12,x+width,y+13,0x80bcc0c6);}
    static void bar(GuiGraphics g,String label,double value,double max,String display,int y){
        text(g,label,424,y,MUTED);g.fill(484,y+2,567,y+7,0x504f545d);
        g.fill(484,y+2,484+(int)Math.round(83*Math.max(0,Math.min(1,value/max))),y+7,WHITE);
        text(g,display,575,y,WHITE);
    }
    void preview(GuiGraphics g,ItemStack stack,float yaw){
        var profile=view(stack);
        if(profile!=null)preview(g,stack,profile.workshop(yaw),null,null);
    }
    void previewDetail(GuiGraphics g,ItemStack stack,float azimuth,float elevation,InspectionOrnament ornament){
        var profile=ornament.view();
        if(profile==null)profile=view(stack);
        if(profile==null)return;
        if(profile!=orbitView||azimuth!=orbitX||elevation!=orbitY){
            orbitView=profile;orbitX=azimuth;orbitY=elevation;
            orbitFrame=profile.orbit(azimuth,elevation);
        }
        preview(g,stack,orbitFrame,profile.layout(),ornament);
    }
    private GuiRenderResources.View orbitView;
    private GuiRenderResources.PreviewFrame orbitFrame;
    private float orbitX,orbitY;
    private void preview(GuiGraphics g,ItemStack stack,GuiRenderResources.PreviewFrame frame,EquipmentInspection.Layout layout,InspectionOrnament ornament){
        var mc=Minecraft.getInstance();g.flush();
        if(layout==null)g.enableScissor(x(250),y(78),x(632),y(325));
        else g.enableScissor(x(layout.x0()),y(layout.y0()),x(layout.x1()),y(layout.y1()));
        var projection=RenderSystem.getProjectionMatrix();
        var sorting=RenderSystem.getVertexSorting();
        var mv=RenderSystem.getModelViewStack();
        g.pose().pushPose();
        if(layout==null){
            g.pose().translate(ox,oy,0);g.pose().scale(scale,scale,1);
            frame.apply(g.pose());
        }else{
            int w=g.guiWidth(),h=g.guiHeight();
            var camera=layout.optics().camera();
            var projection3d=new Matrix4f().translation(2*(ox+scale*layout.centerX())/w-1,
                    1-2*(oy+scale*layout.centerY())/h,0).mul(camera.projection(w,h,Math.round(640*scale)));
            g.pose().setIdentity();
            frame.applyInspection(g.pose());
            mv.pushMatrix();mv.identity();RenderSystem.applyModelViewMatrix();
            RenderSystem.setProjectionMatrix(projection3d,com.mojang.blaze3d.vertex.VertexSorting.DISTANCE_TO_ORIGIN);
            RenderSystem.clear(256,Minecraft.ON_OSX);
        }
        if(layout==null)Lighting.setupForEntityInInventory();else GuiRenderResources.perspectiveLights();
        var model=TimelessAPI.getGunDisplay(stack).map(d->d.getGunModel()).orElse(null);
        boolean hand=model!=null && model.getRenderHand();
        if(model!=null)model.setRenderHand(false);
        try(var materialPreview=com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.beginMaterialPreview()){
            if(ornament!=null&&ornament.view()!=null){
                ornament.draw(RenderSystem.getProjectionMatrix(),new Matrix4f(g.pose().last().pose()).translate(.5f,.5f,.5f),ornament.seconds());
                return;
            }
            if(renderer==null)renderer=new GunItemRenderer(mc.getBlockEntityRenderDispatcher(),mc.getEntityModels());
            renderer.renderByItem(stack,ItemDisplayContext.FIXED,g.pose(),mc.renderBuffers().bufferSource(),0xf000f0,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
            mc.renderBuffers().bufferSource().endBatch();
        }finally{
            if(model!=null)model.setRenderHand(hand);
            if(layout!=null){
                RenderSystem.setProjectionMatrix(projection,sorting);
                mv.popMatrix();RenderSystem.applyModelViewMatrix();
            }
            g.pose().popPose();g.disableScissor();com.mojang.blaze3d.systems.RenderSystem.clear(256,Minecraft.ON_OSX);Lighting.setupFor3DItems();
        }
    }
    void tooltip(GuiGraphics g,String message,int mouseX,int mouseY,int screenWidth,int screenHeight){
        String[] parts=message.split("\\n",2);
        var font=Minecraft.getInstance().font;
        var lines=font.split(face(parts.length>1?parts[1]:"",false),202);
        int h=28+lines.size()*11;
        int x=Math.max(2,Math.min(mouseX+8,screenWidth-Math.round(222*scale)-2));
        int y=Math.max(2,Math.min(mouseY+8,screenHeight-Math.round(h*scale)-2));
        g.pose().pushPose();g.pose().translate(x,y,500);g.pose().scale(scale,scale,1);
        g.fill(0,0,222,h,0xf00c0e12);g.fill(0,0,222,23,0xf045454a);g.fill(0,0,222,1,0xffbfc0c5);
        heading(g,parts[0],9,12,1.2f,203);
        int row=28;for(var line:lines){g.drawString(font,line,9,row,WHITE,false);row+=11;}
        g.pose().popPose();g.flush();
    }
    /** Keep the complete item tooltip pipeline; only shrink its rendering coordinate system. */
    void weaponTooltip(GuiGraphics g,ItemStack stack,ItemStack current,int mx,int my,int width,int height){
        var mc=Minecraft.getInstance();
        var font=net.neoforged.neoforge.client.ClientHooks.getTooltipFont(stack,mc.font);
        var lines=new java.util.ArrayList<>(net.minecraft.client.gui.screens.Screen.getTooltipFromItem(mc,stack));
        if(!current.isEmpty()){
            int power=stack.getOrDefault(ModDataComponents.LIGHT_LEVEL.get(),0),old=current.getOrDefault(ModDataComponents.LIGHT_LEVEL.get(),0);
            lines.add(Component.literal("当前光等 "+old+"   差值 "+(power>old?"+":"")+(power-old)));
        }
        // Measure every component, including the full gun card and other mods' appended rows.
        var components=net.neoforged.neoforge.client.ClientHooks.gatherTooltipComponents(stack,lines,stack.getTooltipImage(),0,4096,4096,font);
        if(components.isEmpty())return;
        int cardWidth=components.stream().mapToInt(c->c.getWidth(font)).max().orElse(0)+8;
        int cardHeight=components.stream().mapToInt(c->c.getHeight()).sum()+10;
        float factor=Math.min(.72f*scale,Math.min(200*scale/cardWidth,(height-12f)/cardHeight));
        factor=Math.min(factor,(width-12f)/cardWidth);
        final int canvasWidth=(int)(width/factor),canvasHeight=(int)(height/factor);
        // Tooltip placement must see the same virtual canvas as its scaled vertices.
        // Using the ordinary ItemStack overload preserves colors, images, perk rows and hooks.
        g.flush();
        var scaled=new GuiGraphics(mc,g.bufferSource()){
            @Override public int guiWidth(){return canvasWidth;}
            @Override public int guiHeight(){return canvasHeight;}
        };
        scaled.pose().mulPose(g.pose().last().pose());scaled.pose().scale(factor,factor,1);
        scaled.renderTooltip(font,lines,stack.getTooltipImage(),stack,Math.round(mx/factor),Math.round(my/factor));
        scaled.flush();
    }
    public Button button(String text,int x,int y,int width,int height,Button.OnPress press){return new FlatButton(this,text,x,y,width,height,press,false);}
    Button iconButton(String text,int x,int y,int width,int height,Button.OnPress press){
        var button=new FlatButton(this,text,x,y,width,height,press,false);
        button.textInset=26;
        return button;
    }
    static ResourceLocation gearIcon(ItemStack stack){
        return GuiRenderResources.gearSprite(gearKey(stack));
    }
    static String gearKey(ItemStack stack){
        if(stack.isEmpty())return "";
        if(stack.getItem() instanceof com.atlanticpho.destiny2mod.armor.D2ArmorPiece piece){
            var armor=stack.get(ModDataComponents.ARMOR_DATA.get());
            if(armor==null)return "";
            return "armor/"+armor.setId()+"/"+armor.guardianClass().name().toLowerCase(java.util.Locale.ROOT)+"/"+piece.armorSlot().suffix;
        }
        var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);
        if(gun==null)return "";
        String key="weapon/"+gun.getGunId(stack).getPath();
        if(stack.getOrDefault(ModDataComponents.ADEPT.get(),false)){
            String variant=key+"_adept";
            if(GuiRenderResources.gearSprite(variant)!=null)return variant;
        }
        return key;
    }
    Button perk(String text,ResourceLocation id,int x,int y,Button.OnPress press){return new PerkButton(this,text,id,x,y,press);}
    private static void disc(GuiGraphics g,int radius,int color){
        for(int y=-radius;y<=radius;y++){int dx=(int)Math.sqrt(radius*radius-y*y);g.fill(16-dx,16+y,17+dx,17+y,color);}
    }
    private static final class PerkButton extends Button {
        private final InspectTheme theme;
        private final GuiRenderResources.PerkImage icon;
        PerkButton(InspectTheme theme,String text,ResourceLocation id,int x,int y,OnPress press){
            super(theme.x(x),theme.y(y),Math.round(33*theme.scale),Math.round(33*theme.scale),Component.literal(text),press,DEFAULT_NARRATION);
            this.theme=theme;
            icon=GuiRenderResources.perkImage(id,false,com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry.getPerk(id.getPath()));
        }
        @Override protected void renderWidget(GuiGraphics g,int mx,int my,float dt){
            g.pose().pushPose();g.pose().translate(getX(),getY(),0);g.pose().scale(theme.scale,theme.scale,1);
            boolean selected=getMessage().getString().startsWith("●");
            disc(g,16,isHoveredOrFocused()?WHITE:selected?0xffbfddec:0xff8b8d95);
            disc(g,15,selected?0xff5996b8:isHoveredOrFocused()?0xff575b65:0xff343740);
            if(icon!=null)icon.draw(g,3,3,27);
            g.pose().popPose();
        }
    }
    Button card(String text,int x,int y,int width,int height,Button.OnPress press){return new FlatButton(this,text,x,y,width,height,press,true);}
    private static final class FlatButton extends Button {
        private final InspectTheme theme;private final int w,h;private final boolean large;
        private int textInset=4;
        FlatButton(InspectTheme theme,String text,int x,int y,int w,int h,OnPress press,boolean large){super(theme.x(x),theme.y(y),Math.max(1,Math.round(w*theme.scale)),Math.max(1,Math.round(h*theme.scale)),Component.literal(text),press,DEFAULT_NARRATION);this.theme=theme;this.w=w;this.h=h;this.large=large;}
        @Override protected void renderWidget(GuiGraphics g,int mx,int my,float dt){
            g.pose().pushPose();g.pose().translate(getX(),getY(),0);g.pose().scale(theme.scale,theme.scale,1);
            boolean selected=getMessage().getString().startsWith("●");
            g.fill(0,0,w,h,selected?0xb3467da2:isHoveredOrFocused()?0xb0646770:0x70343740);
            g.renderOutline(0,0,w,h,isHoveredOrFocused()?WHITE:selected?0xffafd4e7:0xff73757d);
            if(large){heading(g,getMessage().getString(),12,78,1.6f,w-24);g.pose().popPose();return;}
            var font=Minecraft.getInstance().font;var label=face(getMessage().getString(),false);
            var fitted=net.minecraft.locale.Language.getInstance().getVisualOrder(font.substrByWidth(label,w-textInset-4));
            g.drawString(font,fitted,textInset,(h-8)/2,active||selected?WHITE:MUTED,false);g.pose().popPose();
        }
    }
}
