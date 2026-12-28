package com.atlanticpho.destiny2mod.client.gui;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import com.atlanticpho.destiny2mod.client.sanctuary.SanctuaryUiAssets;

/** Original previewVendorHash links, prepared with the resource generation. */
public record NativeIkoraNavigation(List<Branch> branches,String rootLabel,Preview preview) {
    public record Page(String icon,String title,String description,List<String> labels) {
        static Page read(JsonObject row){
            var names=new ArrayList<String>();
            row.getAsJsonArray("labels").forEach(v->names.add(v.getAsString()));
            return new Page(row.get("icon").getAsString(),row.get("title").getAsString(),
                    row.get("description").getAsString(),List.copyOf(names));
        }
    }
    public record Category(String kind,String icon,int group,long item,long vendor,Page page,List<Long> sales) {}
    public record Branch(String element,String guardianClass,String icon,long vendor,List<Category> categories,Page page) {}
    /** 80C0E4AA -> 80C0E4A9. Values are normalized to the MC inspection canvas once per reload. */
    public record Preview(ResourceLocation background,float bx,float by,float bw,float bh,
                          float x,float y,float width,float height,int columns,float header,float gap,
                          float titleGap,float titleTop,float titleSize,ResourceLocation titleFont,
                          float descriptionHeight,float descriptionWidth,int descriptionColor,float groupGap) {
        static Preview read(JsonObject q){
            var r=q.getAsJsonArray("background_rect");
            int columns=q.get("columns").getAsInt();
            if(columns<=0)throw new IllegalArgumentException("Empty preview grid");
            return new Preview(ResourceLocation.parse(q.get("background").getAsString()),
                    r.get(0).getAsFloat()/3,r.get(1).getAsFloat()/3,r.get(2).getAsFloat()/3,r.get(3).getAsFloat()/3,
                    u(q,"x"),u(q,"y"),u(q,"width"),u(q,"height"),columns,u(q,"header"),u(q,"gap"),
                    u(q,"title_gap"),u(q,"title_top"),q.get("title_size").getAsFloat(),ResourceLocation.parse(q.get("title_font").getAsString()),
                    u(q,"description_height"),u(q,"description_width"),Math.round(q.get("description_alpha").getAsFloat()*255)<<24|0xffffff,u(q,"group_gap"));
        }
        static float u(JsonObject q,String name){return q.get(name).getAsFloat()/3;}
        float top(){return y+header+descriptionHeight+gap;}
        public void render(GuiGraphics g,Page page,NativeVendorWidgets widgets,float headerAlpha,float descriptionAlpha){
            // Shared 80A9F5F9, children 18/19. Do not include character-page-only 80C0E28D.
            for(int i=0;i<2;i++){
                NativeVendorWidgets.mirrored(g,background,bx+bw*i,by,bw,bh,i==1,false,0xffffffff);
            }
            int titleInk=NativeVendorWidgets.channel(headerAlpha)<<24|0xffffff;
            NativeVendorWidgets.blit(g,SanctuaryUiAssets.sprite("native/"+page.icon),x,y,widgets.containerWidth(),widgets.containerHeight(),titleInk);
            g.pose().pushPose();
            g.pose().translate(x+widgets.containerWidth()+titleGap,y+titleTop,0);
            g.pose().scale(1f/3,1f/3,1);
            // Font treats alpha below 4 as opaque.
            if((titleInk>>>24)>=4)g.drawString(Minecraft.getInstance().font,Component.literal(page.title).withStyle(Style.EMPTY.withFont(titleFont)),
                    0,Math.round(titleSize-7),titleInk,false);
            g.pose().popPose();
            float yy=y+header;
            int opacity=Math.round((descriptionColor>>>24)*descriptionAlpha);
            if(opacity<4)return;
            for(var line:widgets.wrap(page.description,870,descriptionWidth)){
                widgets.line(g,line,870,x,yy,(opacity<<24)|(descriptionColor&0xffffff));
                yy+=widgets.lineAdvance(870);
            }
        }
    }
    public Branch branch(String guardianClass,String element) {
        return branches.stream().filter(b->b.guardianClass.equals(guardianClass)&&b.element.equals(element)).findFirst().orElse(null);
    }
    public static NativeIkoraNavigation prepare(JsonObject source) {
        var branches=new ArrayList<Branch>();
        for(var value:source.getAsJsonArray("branches")) {
            var row=value.getAsJsonObject();var categories=new ArrayList<Category>();
            for(var item:row.getAsJsonArray("categories")) {
                var c=item.getAsJsonObject();
                if(c.getAsJsonArray("kinds").size()!=1)throw new IllegalArgumentException("Ambiguous Ikora category");
                String kind=switch(c.getAsJsonArray("kinds").get(0).getAsString()) {
                    case "supers"->"super";case "class_abilities"->"class";case "grenades"->"grenade";
                    case "aspects"->"aspect";case "fragments"->"fragment";case "movement"->"movement";case "melee"->"melee";
                    default->throw new IllegalArgumentException("Unknown Ikora category");
                };
                var sales=new ArrayList<Long>();
                for(var sale:c.getAsJsonArray("sales"))sales.add(sale.getAsLong());
                categories.add(new Category(kind,c.get("icon").getAsString(),c.get("group").getAsInt(),c.get("item").getAsLong(),c.get("vendor").getAsLong(),Page.read(c),List.copyOf(sales)));
            }
            branches.add(new Branch(row.get("element").getAsString(),row.get("guardian_class").getAsString(),row.get("icon").getAsString(),row.get("vendor").getAsLong(),List.copyOf(categories),Page.read(row)));
        }
        return new NativeIkoraNavigation(List.copyOf(branches),source.get("root_label").getAsString(),Preview.read(source.getAsJsonObject("preview")));
    }
}
