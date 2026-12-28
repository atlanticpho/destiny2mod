package com.atlanticpho.destiny2mod.client.gui;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Drives the actual inspection renderer without mouse input. */
public final class OrnamentProbe extends Screen {
    public static final class Base extends Screen {
        private final ItemStack gun;
        private InspectTheme theme;
        public Base(ItemStack gun){super(Component.empty());this.gun=gun;}
        @Override public boolean isPauseScreen(){return false;}
        @Override protected void init(){theme=new InspectTheme(width,height);}
        @Override public void render(GuiGraphics g,int x,int y,float dt){
            NativeCharacterOptions.drawBackdrop(g,width,height);
            theme.preview(g,gun,0);
        }
    }
    private final InspectionOrnament ornament=new InspectionOrnament();
    private final String key;
    private InspectTheme theme;
    public int visibleFrames;
    public OrnamentProbe(String id){super(Component.literal(id));key=id;}
    @Override protected void init(){
        theme=new InspectTheme(width,height);
        if(visibleFrames==0)ornament.select(key,GuiRenderResources.inspection());
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void tick(){ornament.tick();}
    @Override public void render(GuiGraphics g,int x,int y,float t){
        g.fill(0,0,width,height,0xff303a47);
        if(ornament.view()!=null){
            theme.previewDetail(g,ItemStack.EMPTY,0,0,ornament);
            visibleFrames++;
        }
    }
    public java.util.Map<String,String> evidence()throws ReflectiveOperationException{
        var field=InspectionOrnament.class.getDeclaredField("visible");field.setAccessible(true);
        var resident=field.get(ornament);
        var textures=resident.getClass().getDeclaredField("textures");textures.setAccessible(true);
        var result=new java.util.LinkedHashMap<String,String>();
        int previous=org.lwjgl.opengl.GL11.glGetInteger(0x8069);
        try{
            for(int texture:(int[])textures.get(resident)){
                org.lwjgl.opengl.GL11.glBindTexture(3553,texture);
                int levels=org.lwjgl.opengl.GL11.glGetTexParameteri(3553,0x813d)+1;
                int width=org.lwjgl.opengl.GL11.glGetTexLevelParameteri(3553,0,0x1000);
                int height=org.lwjgl.opengl.GL11.glGetTexLevelParameteri(3553,0,0x1001);
                if(width<1||height<1)throw new AssertionError("Empty ornament texture "+key);
                if(org.lwjgl.opengl.GL11.glGetTexLevelParameteri(3553,0,0x86a1)==0)continue;
                if(levels<1||levels>32)throw new AssertionError("Mip range "+key);
                for(int i=0;i<levels;i++)
                    if(org.lwjgl.opengl.GL11.glGetTexLevelParameteri(3553,i,0x1000)!=Math.max(1,width>>i)
                       ||org.lwjgl.opengl.GL11.glGetTexLevelParameteri(3553,i,0x1001)!=Math.max(1,height>>i)
                       ||org.lwjgl.opengl.GL11.glGetTexLevelParameteri(3553,i,0x86a1)==0)
                        throw new AssertionError("Incomplete ornament mip "+key+" "+i);
                result.put(Integer.toString(texture),width+"x"+height+" format="+Integer.toHexString(org.lwjgl.opengl.GL11.glGetTexLevelParameteri(3553,0,0x1003))+" levels="+levels+" compressed=1");
            }
        }finally{org.lwjgl.opengl.GL11.glBindTexture(3553,previous);}
        if(result.isEmpty())throw new AssertionError("No compressed plates "+key);
        return result;
    }
    @Override public void removed(){ornament.close();}
}
