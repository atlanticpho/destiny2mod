package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.client.sanctuary.SanctuaryUiAssets;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;

/** The current 80A9F9E1 vendor footer (A984C436, table row 24).
 * Resources are prepared at reload. This display owns only tracks and measured labels. */
public final class NativeVendorFooter {
    public record Definition(Map<Integer,Map<String,float[]>> properties,ResourceLocation font,float fontSize,
            String dismiss,String character,NativeSubclassTransitions.Layout footer,NativeSubclassTransitions.Layout parent) {
        float n(int node,String key){return properties.get(node).get(key)[0];}
        float u(int node,String key){return n(node,key)*360;}
    }
    public static Definition prepare(JsonObject json) {
        var nodes=new HashMap<Integer,Map<String,float[]>>();
        for(var entry:json.getAsJsonObject("properties").entrySet()) {
            var props=new HashMap<String,float[]>();
            for(var field:entry.getValue().getAsJsonObject().entrySet()) {
                var v=field.getValue();
                if(v.isJsonPrimitive()&&v.getAsJsonPrimitive().isBoolean())continue;
                float[] values;
                if(v.isJsonArray()) {
                    values=new float[v.getAsJsonArray().size()];
                    for(int i=0;i<values.length;i++)values[i]=v.getAsJsonArray().get(i).getAsFloat();
                }else values=new float[]{v.getAsFloat()};
                for(float value:values)if(!Float.isFinite(value))throw new IllegalArgumentException("Invalid native footer property");
                props.put(field.getKey(),values);
            }
            nodes.put(Integer.parseInt(entry.getKey()),Map.copyOf(props));
        }
        var font=json.getAsJsonObject("font");var labels=json.getAsJsonObject("labels");
        var tracks=NativeSubclassTransitions.prepare(json.getAsJsonObject("transitions"));
        return new Definition(Map.copyOf(nodes),ResourceLocation.parse(font.get("font").getAsString()),font.get("size").getAsFloat(),
                labels.getAsJsonObject("dismiss").get("text").getAsString(),labels.getAsJsonObject("character").get("text").getAsString(),
                tracks.get("footer"),tracks.get("parent"));
    }
    private final Definition source;
    private final NativeSubclassTransitions.Instance footer,parent;
    private Component dismiss,character;
    private float dismissWidth,characterWidth;
    private final int alphaSlot,ySlot,backgroundSlot,parentSlot;
    public NativeVendorFooter(Definition source) {
        this.source=source;footer=source.footer.instance();parent=source.parent.instance();
        alphaSlot=source.footer.index(164,NativeSubclassTransitions.ALPHA);
        ySlot=source.footer.index(165,NativeSubclassTransitions.Y);
        backgroundSlot=source.footer.index(167,NativeSubclassTransitions.ALPHA);
        parentSlot=source.parent.index(377,NativeSubclassTransitions.ALPHA);
        double now=clock();footer.play("06F613E0",now);parent.play("5590E1A5",now);
        refreshBindings();
    }
    private static double clock(){return System.nanoTime()/1_000_000.0;}
    public void refreshBindings() {
        var key=com.atlanticpho.destiny2mod.client.input.ArmorInput.KEY;
        // Input identities are MC bindings. The glyphs themselves are the
        // original PC font cmap, also used by the native skill tooltip.
        var input=key.getKey();int code=input.getValue();
        Component glyph=input.getType()==com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM&&code>=33&&code<=126
                ?Component.literal(Character.toString(0xee00+code)):key.getTranslatedKeyMessage();
        var style=Style.EMPTY.withFont(source.font);
        dismiss=Component.literal("\ueeda").append(source.dismiss).withStyle(style);
        character=glyph.copy().append(source.character).withStyle(style);
        var font=Minecraft.getInstance().font;
        dismissWidth=font.width(dismiss)/3f;characterWidth=font.width(character)/3f;
    }
    public void advance(){double now=clock();footer.advance(now);parent.advance(now);}
    public Component label(boolean openCharacter){return openCharacter?character:dismiss;}
    public float x(boolean openCharacter) {
        float right=640-source.u(169,"529/2/2");
        float dismissX=right-source.u(145,"529/2/2")-dismissWidth;
        return openCharacter?dismissX-source.u(389,"529/2/2")-source.u(302,"529/2/2")-characterWidth:dismissX;
    }
    public float y(){return 360-source.u(386,"1537")+source.u(169,"529/2/1")+footer.value(ySlot)*360;}
    public float width(boolean openCharacter){return openCharacter?characterWidth:dismissWidth;}
    public float height(){return source.u(169,"1537");}
    public void render(GuiGraphics graphics,boolean showCharacter) {
        advance();float alpha=parent.value(parentSlot)*footer.value(alphaSlot);
        float baseY=360-source.u(386,"1537")+footer.value(ySlot)*360;
        float[] rgb=source.properties.get(167).get("524");
        int color=channel(alpha*footer.value(backgroundSlot)*rgb[3])<<24|channel(rgb[0])<<16|channel(rgb[1])<<8|channel(rgb[2]);
        // 166 is horizontally centered. 167 is an oversized original white
        // bitmap with source tint; its extent is clipped by the host viewport.
        float bx=(640-source.u(166,"520"))/2+source.u(167,"518");
        NativeVendorWidgets.sprite(graphics,"white",bx,baseY+source.u(167,"519"),source.u(167,"520"),source.u(167,"521"),color);
        draw(graphics,false,145,alpha);if(showCharacter)draw(graphics,true,302,alpha);
    }
    private void draw(GuiGraphics graphics,boolean openCharacter,int node,float alpha) {
        float[] rgb=source.properties.get(node).get("524");
        int color=channel(alpha*rgb[3])<<24|channel(rgb[0])<<16|channel(rgb[1])<<8|channel(rgb[2]);
            if((color>>>24)<4)return;
            graphics.pose().pushPose();
            try{
                graphics.pose().translate(x(openCharacter),y()+source.u(node,"529/2/1"),0);graphics.pose().scale(1/3f,1/3f,1);
                graphics.drawString(Minecraft.getInstance().font,label(openCharacter),0,Math.round(source.fontSize-7),color,false);
            }finally{graphics.pose().popPose();}
    }
    private static int channel(float v){return Math.clamp(Math.round(v*255),0,255);}
}
