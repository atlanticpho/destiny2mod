package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.ability.GuardianElement;
import com.atlanticpho.destiny2mod.component.WeaponElement;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

/** Branch marks use the existing Minecraft GUI sprite atlas, including resource-pack overrides. */
public record GuardianElementStyle(GuardianElement element,int color,ResourceLocation sprite) {
    private static Map<GuardianElement,GuardianElementStyle> styles=styles(null);

    public static void reload(ResourceManager resources){styles=styles(resources);}
    public static GuardianElementStyle of(GuardianElement element){return styles.get(element);}

    private static Map<GuardianElement,GuardianElementStyle> styles(ResourceManager resources){
        var map=new EnumMap<GuardianElement,GuardianElementStyle>(GuardianElement.class);
        for(var element:GuardianElement.values()){
            String path="combat/"+element.getSerializedName();
            var sprite=ResourceLocation.fromNamespaceAndPath("destiny2mod",path);
            var file=sprite.withPath("textures/gui/"+path+".png");
            int color=element==GuardianElement.PRISMATIC?0xffe9aecf:WeaponElement.byName(element.getSerializedName()).color;
            map.put(element,new GuardianElementStyle(element,color,
                    resources!=null&&resources.getResource(file).isPresent()?sprite:null));
        }
        return Map.copyOf(map);
    }
    public void drawIcon(GuiGraphics graphics,int x,int y,int size){
        if(sprite!=null){
            boolean blend=org.lwjgl.opengl.GL11.glIsEnabled(org.lwjgl.opengl.GL11.GL_BLEND);
            if(!blend)RenderSystem.enableBlend();
            try { graphics.blitSprite(sprite,x,y,size,size); }
            finally { if(!blend)RenderSystem.disableBlend(); }
            return;
        }
        var font=Minecraft.getInstance().font;
        String label=element.label();
        int width=font.width(label);
        float scale=Math.min((float)size/width,(float)size/font.lineHeight);
        graphics.pose().pushPose();
        try {
        graphics.pose().translate(x+size/2f,y+size/2f,0);
        graphics.pose().scale(scale,scale,1);
            graphics.drawString(font,label,-width/2,-font.lineHeight/2,color,false);
        } finally { graphics.pose().popPose(); }
    }
}
