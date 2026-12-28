package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.client.GuardianSkillIcons;
import com.atlanticpho.destiny2mod.client.sanctuary.SanctuaryUiAssets;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

/** Current 80A9F799 main item popup (80A9F72A), restricted to Build offers.
 * Resource definitions are prepared at reload; this instance owns measured text
 * and the popup's placement history. MC supplies wallet/price and font advances. */
public final class NativeVendorLearningTooltip {
    public record FontStyle(ResourceLocation font,float size,float advance) {}
    public record Definition(Map<Integer,Map<String,float[]>> properties,Map<Integer,FontStyle> fonts,
                             NativeTooltipPlacement.Rules placement,NativeTooltipPlacement.Rules inventoryPlacement,int bodyColor) {
        float n(int node,String key){return properties.get(node).get(key)[0];}
        float px(int node,String key){return n(node,key)*1080;}
        int color(int node){return rgba(properties.get(node).get("524"),n(node,"517"));}
    }
    public static Definition prepare(JsonObject source) {
        var properties=new HashMap<Integer,Map<String,float[]>>();
        for(var e:source.getAsJsonObject("properties").entrySet()) {
            var values=new HashMap<String,float[]>();
            for(var p:e.getValue().getAsJsonObject().entrySet()) {
                var v=p.getValue();if(v.isJsonPrimitive()&&v.getAsJsonPrimitive().isBoolean())continue;
                float[] a;
                if(v.isJsonArray()) {a=new float[v.getAsJsonArray().size()];for(int i=0;i<a.length;i++)a[i]=v.getAsJsonArray().get(i).getAsFloat();}
                else a=new float[]{v.getAsFloat()};
                for(float f:a)if(!Float.isFinite(f))throw new IllegalArgumentException("Non-finite vendor tooltip property");
                values.put(p.getKey(),a);
            }
            properties.put(Integer.parseInt(e.getKey()),Map.copyOf(values));
        }
        var fonts=new HashMap<Integer,FontStyle>();
        for(var e:source.getAsJsonObject("fonts").entrySet()) {
            var v=e.getValue().getAsJsonObject();fonts.put(Integer.parseInt(e.getKey()),new FontStyle(
                    ResourceLocation.parse(v.get("font").getAsString()),v.get("size").getAsFloat(),v.get("line_advance").getAsFloat()));
        }
        float[] body=new float[4];for(int i=0;i<4;i++)body[i]=source.getAsJsonArray("build_body_rgba").get(i).getAsFloat();
        var learning=source.getAsJsonObject("placement");
        // Vendor inventory popups open toward the centre. The lesson template reverses both axes.
        var inventory=learning.deepCopy();
        var reverse=inventory.getAsJsonArray("reverse");
        reverse.set(0,new com.google.gson.JsonPrimitive(false));
        reverse.set(1,new com.google.gson.JsonPrimitive(false));
        return new Definition(Map.copyOf(properties),Map.copyOf(fonts),NativeTooltipPlacement.Rules.read(learning),
                NativeTooltipPlacement.Rules.read(inventory),
                rgba(body,properties.get(3729).get("517")[0]));
    }
    private static int rgba(float[] c,float alpha){return Math.round(c[3]*alpha*255)<<24|Math.round(c[0]*255)<<16|Math.round(c[1]*255)<<8|Math.round(c[2]*255);}
    private record Line(FormattedCharSequence text,float x,float y,int color) {}
    private record PerkImage(ResourceLocation sprite,float y) {}
    private final Definition source;
    private final NativeTooltipPlacement placement=new NativeTooltipPlacement();
    private GuardianSkillIcons.Tooltip content;
    private List<Line> lines=List.of();
    private List<PerkImage> perkImages=List.of();
    private float perkTop=-1;
    private int price=-1,balance=-1;
    private boolean owned,details;
    private float headerHeight,bodyHeight,costHeight,height;
    public NativeVendorLearningTooltip(Definition source){this.source=source;}
    public void hide(){placement.hide();}
    private float text(List<Line> out,String value,int node,float x,float y,int color,float width,float minimum) {
        return text(out,Component.literal(value).withStyle(Style.EMPTY.withFont(source.fonts.get(node).font)),node,x,y,color,width,minimum);
    }
    private float text(List<Line> out,Component component,int node,float x,float y,int color,float width,float minimum) {
        var style=source.fonts.get(node);
        var wrapped=NativeSkillTooltip.tooltipLines(Minecraft.getInstance().font,component,Math.round(width));
        float yy=y;
        for(var line:wrapped){out.add(new Line(line,x,yy+style.size-7,color));yy+=style.advance;}
        return Math.max(minimum,wrapped.isEmpty()?0:style.size+(wrapped.size()-1)*style.advance);
    }
    private void measure(GuardianSkillIcons.Tooltip next,int nextPrice,int available,boolean learned,boolean navigation) {
        if(content==next&&price==nextPrice&&balance==available&&owned==learned&&details==navigation)return;
        details=navigation;
        balance=available;owned=learned;
        content=next;price=nextPrice;var out=new ArrayList<Line>();
        // B84200: vertical flow sums visible child measurements and margins.
        // 1538 selects automatic height; 1537 is not a minimum-height constraint.
        float x=source.px(3534,"529/2/0"),y=source.px(3534,"529/2/1");
        float titleY=y+source.px(3535,"529/2/1");
        float title=text(out,next.name(),3535,x+source.px(3535,"529/2/0"),titleY,0xffffffff,
                source.px(3535,"520"),source.px(3535,"529/3/1"));
        float typeY=titleY+title+source.px(3540,"529/2/1");
        float type=text(out,next.type(),3540,x,typeY,Math.round(source.n(3540,"517")*255)<<24|0xffffff,
                source.px(3540,"520"),source.px(3540,"529/3/1"));
        headerHeight=Math.max(source.px(3529,"521"),typeY+type+source.px(3540,"529/2/3"));
        if(details)headerHeight=titleY+title+y;
        headerHeight+=source.px(3406,"521");
        // 80A9F537 uses separate auto-height rows for ItemDescription and
        // ItemFlavourText. Empty text controls collapse, including their margins.
        float cursor=headerHeight;
        var images=new ArrayList<PerkImage>();
        perkTop=-1;
        for(var section:next.sections()) {
            if(section.runs().isEmpty())continue;
            if(section.kind().equals("perk")) {
                // 80A9F715, non-equipment Build branch. MC lessons supply
                // displayable perks, without a weapon comparison or socket title.
                if(perkTop<0){perkTop=cursor;cursor+=source.px(4271,"1537");}
                float top=source.px(4287,"529/2/1");
                float imageTop=source.px(4286,"529/2/1");
                images.add(new PerkImage(section.icon(),cursor+imageTop));
                var component=NativeSkillTooltip.styledSection(section,source.fonts.get(4291).font);
                float body=text(out,component,4291,source.px(4287,"529/2/0"),cursor+top,
                        rgba(source.properties.get(4298).get("65538/1"),1),source.px(4291,"520"),0);
                float row=top+body+source.px(4291,"529/2/3")+source.px(4287,"529/2/3");
                cursor+=Math.max(source.px(4284,"529/3/1"),Math.max(row,imageTop+source.px(4286,"521")));
            }else if(section.kind().equals("description")||section.kind().equals("flavor")) {
                int node=section.kind().equals("description")?3730:3736;
                float top=source.px(node,"529/2/1");
                var component=NativeSkillTooltip.styledSection(section,source.fonts.get(node).font);
                float body=text(out,component,node,source.px(node,"529/2/0"),cursor+top,
                        Math.round(source.n(node,"517")*255)<<24|0xffffff,source.px(node,"520"),source.px(node,"521"));
                float row=top+body+source.px(node,"529/2/3");
                cursor+=node==3736?Math.max(row,source.px(3734,"529/3/1")):row;
            }
        }
        perkImages=List.copyOf(images);
        bodyHeight=cursor-headerHeight;
        if(details){
            var action=Component.literal("\ueece详细信息").withStyle(Style.EMPTY.withFont(source.fonts.get(4733).font));
            costHeight=source.px(4731,"1537");
            float right=source.px(3529,"520")-source.px(3730,"529/2/2");
            out.add(new Line(action.getVisualOrderText(),right-Minecraft.getInstance().font.width(action),
                    cursor+(costHeight+source.fonts.get(4733).size)*.5f-7,0xffffffff));
            height=cursor+costHeight;lines=List.copyOf(out);return;
        }
        if(owned){costHeight=0;height=headerHeight+bodyHeight;lines=List.copyOf(out);return;}
        float costY=headerHeight+bodyHeight+source.px(4741,"1537");
        float rowHeight=source.px(4731,"1537");
        // 80C0E3C2: 4731 is a child of icon 4730, not a sibling. Their X offsets add.
        float flowX=source.px(4730,"518")+source.px(4731,"518");
        float opacity=source.n(4731,"517");
        int ink=rgba(source.properties.get(4734).get(balance>=price?"515":"516"),opacity);
        text(out,"微光",4732,flowX,costY,ink,source.px(4732,"520"),rowHeight);
        // 4736 selects the rich-text format. Only argument 0 (wallet) is coloured.
        int funds=rgba(source.properties.get(4736).get(balance>=price?"515":"516"),1)&0xffffff;
        var face=Style.EMPTY.withFont(source.fonts.get(4733).font);
        var amount=Component.empty().withStyle(face)
                .append(Component.literal(String.format(java.util.Locale.ROOT,"%,d",balance)).withStyle(face.withColor(funds)))
                .append(Component.literal(String.format(java.util.Locale.ROOT," / %,d",price)).withStyle(face));
        float right=flowX+source.px(4731,"1536");
        out.add(new Line(amount.getVisualOrderText(),right-Minecraft.getInstance().font.width(amount),
                costY+source.fonts.get(4733).size-7,Math.round(source.n(4731,"517")*255)<<24|0xffffff));
        costHeight=source.px(4741,"1537")+rowHeight+source.px(4740,"529/3/1");
        height=headerHeight+bodyHeight+costHeight;lines=List.copyOf(out);
    }
    public void render(GuiGraphics g,InspectTheme theme,int viewportWidth,int viewportHeight,float mouseX,float mouseY,
                       GuardianSkillIcons.Tooltip next,int price,int balance,boolean owned) {
        render(g,theme,viewportWidth,viewportHeight,mouseX,mouseY,next,price,balance,owned,false,null);
    }
    public void render(GuiGraphics g,InspectTheme theme,int viewportWidth,int viewportHeight,float mouseX,float mouseY,
                       GuardianSkillIcons.Tooltip next,int price,int balance,boolean owned,boolean inventory,
                       NativeVendorWidgets.ActionProgress progress) {
        if(next==null){hide();return;}
        measure(next,price,balance,owned,inventory&&next.type().isEmpty());float scale=theme.scale/3;
        placement.place(inventory?source.inventoryPlacement:source.placement,mouseX/scale,mouseY/scale,
                viewportWidth/scale,viewportHeight/scale,source.px(3529,"520"),height+(progress==null?0:progress.height()));
        g.pose().pushPose();g.pose().scale(1f/3,1f/3,1);
        g.pose().translate(placement.x()-theme.ox/scale,placement.y()-theme.oy/scale,0);
        plate(g,0,headerHeight-source.px(3406,"521"),source.color(3529));
        plate(g,headerHeight-source.px(3406,"521"),source.px(3406,"521"),source.color(3406));
        plate(g,headerHeight,bodyHeight,source.bodyColor);
        if(perkTop>=0) {
            plate(g,perkTop,source.px(4273,"521"),Math.round(source.n(4273,"517")*255)<<24|0xffffff);
            g.setColor(1,1,1,1);
            for(var image:perkImages)if(image.sprite!=null)
                g.blitSprite(image.sprite,Math.round(source.px(4286,"529/2/0")),Math.round(image.y),
                        Math.round(source.px(4286,"520")),Math.round(source.px(4286,"521")));
        }
        if(details)plate(g,headerHeight+bodyHeight,costHeight,source.color(4726));
        else if(!owned){
            plate(g,headerHeight+bodyHeight,costHeight,source.color(4726));
            plate(g,headerHeight+bodyHeight,source.px(4743,"521"),Math.round(source.n(4743,"517")*255)<<24|0xffffff);
            float iconY=headerHeight+bodyHeight+source.px(4741,"1537");
            g.setColor(1,1,1,1);
            g.blitSprite(SanctuaryUiAssets.sprite("currency_glimmer"),Math.round(source.px(4730,"518")),Math.round(iconY),
                    Math.round(source.px(4730,"520")),Math.round(source.px(4730,"521")));
        }
        if(progress!=null)progress.draw(g,height);
        for(var line:lines)g.drawString(Minecraft.getInstance().font,line.text,Math.round(line.x),Math.round(line.y),line.color,false);
        g.pose().popPose();
    }
    private void plate(GuiGraphics g,float y,float height,int color) {
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
        g.setColor((color>>16&255)/255f,(color>>8&255)/255f,(color&255)/255f,(color>>>24)/255f);
        g.blitSprite(SanctuaryUiAssets.sprite("native/white"),0,Math.round(y),Math.round(source.px(3529,"520")),Math.round(height));
        g.setColor(1,1,1,1);
    }
}
