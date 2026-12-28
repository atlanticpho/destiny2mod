package com.atlanticpho.destiny2mod.client.gui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
/** Keep editor geometry and text measurement in the same logical canvas as the page. */
final class InspectSearchBox extends EditBox {
    private final InspectTheme theme;
    InspectSearchBox(InspectTheme theme,int x,int y,int width,int height,Component title){
        super(Minecraft.getInstance().font,x,y,width,height,title);this.theme=theme;
        setTextShadow(false);
    }
    private double lx(double x){return (x-theme.ox)/theme.scale;}
    private double ly(double y){return (y-theme.oy)/theme.scale;}
    @Override protected boolean clicked(double x,double y){return super.clicked(lx(x),ly(y));}
    @Override public boolean isMouseOver(double x,double y){return super.isMouseOver(lx(x),ly(y));}
    @Override public void onClick(double x,double y){super.onClick(lx(x),ly(y));}
    @Override public ScreenRectangle getRectangle(){return new ScreenRectangle(theme.x(getX()),theme.y(getY()),Math.round(getWidth()*theme.scale),Math.round(getHeight()*theme.scale));}
    @Override public void renderWidget(GuiGraphics g,int x,int y,float dt){
        isHovered=isMouseOver(x,y);theme.push(g);
        try{super.renderWidget(g,(int)lx(x),(int)ly(y),dt);}finally{theme.pop(g);}
    }
}
