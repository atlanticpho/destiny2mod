package com.atlanticpho.destiny2mod.client.gui;

import static com.atlanticpho.destiny2mod.client.gui.NativeSubclassTransitions.*;
import java.util.ArrayList;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;

/** Current 80C0DA0E inner bounty page. Static source data belongs to reload.
 * MC supplies journal entries and an orthographic viewport. The director's
 * navigation/camera owner is not emulated by this inner-page renderer. */
public record NativeQuestJournal(Map<Integer,Map<String,float[]>> properties,
                                 Map<String,Layout> tracks,List<Layer> layers,Layer cell,Layer occupied,ResourceLocation arrow,ResourceLocation font,float fontSize,int columns,int capacity) {
    public record Layer(int node,ResourceLocation sprite,boolean mirror) {}
    public static NativeQuestJournal prepare(JsonObject source,Map<String,ResourceLocation> sprites,net.minecraft.server.packs.resources.ResourceManager manager) {
        var props=new HashMap<Integer,Map<String,float[]>>();
        for(var e:source.getAsJsonObject("properties").entrySet()) {
            var row=new HashMap<String,float[]>();
            for(var p:e.getValue().getAsJsonObject().entrySet()) {
                var v=p.getValue();if(v.isJsonPrimitive()&&v.getAsJsonPrimitive().isBoolean())continue;
                float[] a;if(v.isJsonArray()){a=new float[v.getAsJsonArray().size()];for(int i=0;i<a.length;i++)a[i]=v.getAsJsonArray().get(i).getAsFloat();}
                else a=new float[]{v.getAsFloat()};
                for(float x:a)if(!Float.isFinite(x))throw new IllegalArgumentException("Non-finite quest journal property");
                row.put(p.getKey(),a);
            }
            props.put(Integer.parseInt(e.getKey()),Map.copyOf(row));
        }
        var images=new HashMap<Integer,ResourceLocation>();
        for(var value:source.getAsJsonArray("textures")) {
            var v=value.getAsJsonObject();String key=v.get("sprite").getAsString();var sprite=sprites.get(key);
            if(sprite==null)throw new IllegalArgumentException("Missing current quest journal texture "+key);
            images.put(v.get("node").getAsInt(),sprite);
        }
        var layers=new ArrayList<Layer>();
        for(int node=5022;node<=5027;node++) {
            var row=source.getAsJsonObject("properties").getAsJsonObject(Integer.toString(node));
            var bitmap=images.get(node<=5023?5027:node<=5025?5026:node);
            layers.add(new Layer(node,java.util.Objects.requireNonNull(bitmap),row.has("1539")&&row.get("1539").getAsBoolean()));
        }
        var arrow=ResourceLocation.parse(source.get("arrow").getAsString());
        if(manager.getResource(arrow.withPath("textures/gui/sprites/"+arrow.getPath()+".png")).isEmpty())
            throw new IllegalArgumentException("Missing current quest arrow "+arrow);
        var f=source.getAsJsonObject("font");
        int columns=source.get("columns").getAsInt(),capacity=source.get("capacity").getAsInt();
        if(columns<=0||capacity<=0||capacity%columns!=0)throw new IllegalArgumentException("Invalid source bounty grid");
        return new NativeQuestJournal(Map.copyOf(props),NativeSubclassTransitions.prepare(source.getAsJsonObject("transitions")),
                List.copyOf(layers),new Layer(5097,java.util.Objects.requireNonNull(images.get(5097)),false),
                new Layer(5100,java.util.Objects.requireNonNull(sprites.get("native/white")),false),arrow,ResourceLocation.parse(f.get("font").getAsString()),
                f.get("size").getAsFloat(),columns,capacity);
    }
    private float n(int node,String key,float absent){var value=properties.get(node).get(key);return value==null?absent:value[0];}
    private float p(int node,String key){return n(node,key,0)*1080;}
    private float pageX(){return (p(5030,"1536")-p(5031,"1536"))/2+p(5031,"1540")+p(50,"529/2/0")+p(5047,"518")+p(5080,"529/2/0");}
    private float pageY(){return (p(5030,"1537")-p(5031,"1537"))/2+p(5031,"1541");}
    private float gridX(){return pageX()+p(220,"520")+p(5091,"529/2/0");}
    private float gridY(){return pageY()+p(5084,"1537");}
    public int cardX(int index){return Math.round((gridX()+index%columns*p(293,"520"))/3);}
    public int cardY(int index){return Math.round((gridY()+index/columns*p(293,"521"))/3);}
    public int cardSize(){return Math.round(p(294,"520")/3);}
    public final class Display {
        private final Instance background=tracks.get("background").instance();
        private final Arrow left=new Arrow("left",218),right=new Arrow("right",337);
        private final List<Instance> markers=new ArrayList<>();
        private int page=-1,count,visible;
        public Display(){background.play("96A85647",clock());}
        private double clock(){return System.nanoTime()/1_000_000.0;}
        public void update(int page,int size){
            int count=Math.max(1,(size+capacity-1)/capacity);
            visible=Math.min(capacity,size-page*capacity);
            if(this.page==page&&this.count==count)return;
            this.page=page;this.count=count;
            while(markers.size()<count)markers.add(tracks.get("marker").instance());
            double now=clock();
            for(int i=0;i<count;i++)markers.get(i).play(i==page?"CDFAB424":"6DA9A122",now);
        }
        public int hit(float x,float y){
            if(count<2||y<gridY()||y>=gridY()+p(5090,"1537"))return 0;
            if(left.contains(x)&&page>0)return -1;
            if(right.contains(x)&&page+1<count)return 1;
            return 0;
        }
        public void render(GuiGraphics g,boolean showGrid,boolean wide,float mx,float my){
            double now=clock();background.advance(now);
            float alpha=background.value(tracks.get("background").index(5020,ALPHA));
            g.pose().pushPose();g.pose().scale(1f/3,1f/3,1);
            for(var layer:layers)if(wide||layer.node>=5026)
                draw(g,layer,p(layer.node,"518"),p(layer.node,"519"),p(layer.node,"520"),p(layer.node,"521"),alpha);
            if(showGrid) {
                catalogue(g,visible);
                if(count>1){
                    int hit=hit(mx,my);
                    left.render(g,hit==-1,page>0,now);right.render(g,hit==1,page+1<count,now);
                    float pitch=p(360,"520"),w=p(362,"520");
                    float x=pageX()+(p(5083,"1536")-pitch*count)/2;
                    float y=gridY()+p(5090,"1537")+p(359,"529/2/1");
                    for(int i=0;i<count;i++){
                        var m=markers.get(i);m.advance(now);
                        white(g,x+i*pitch,y,w,p(362,"521"),m.value(tracks.get("marker").index(362,ALPHA)));
                    }
                }
            }
            g.pose().popPose();
        }
        private class Arrow {
            final Layout hover,enabled;
            final Instance h,e;
            final int base;
            boolean hovered,active;
            Arrow(String name,int base){
                this.base=base;hover=tracks.get(name);enabled=tracks.get(name+"_enabled");
                h=hover.instance();e=enabled.instance();
            }
            float x(){return base==218?pageX():gridX()+p(5091,"1536")+p(339,"529/2/0");}
            boolean contains(float mx){return mx>=x()&&mx<x()+p(base+2,"520");}
            float opacity(int i){return h.value(hover.index(base+i,ALPHA));}
            float tint(int i){return e.value(enabled.index(base+i,COLOUR,3));}
            void render(GuiGraphics g,boolean over,boolean on,double now){
                if(hovered!=over){hovered=over;h.play(over?"7DB06164":"711D1AEF",now);}
                if(active!=on){active=on;e.play(on?"F8CBBF4C":"C1A03855",now);}
                h.advance(now);e.advance(now);
                float x=x(),y=gridY(),w=p(base+2,"520"),height=p(base+8,"1537");
                white(g,x,y,w,height,opacity(12)*tint(12));
                border(g,x,y,w,height,p(base+14,"1027"),opacity(14));
                border(g,x+h.value(hover.index(base+17,X))*1080,y,w,height,p(base+15,"1027"),opacity(15));
                int node=base+20;
                g.pose().pushPose();g.pose().translate(x+w/2,y+height/2,0);
                g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(n(node,"1541",0)));
                g.setColor(1,1,1,opacity(21)*tint(21));
                g.blitSprite(arrow,-Math.round(p(node,"1536")),-Math.round(p(node,"1537")),
                        Math.round(p(node+1,"520")),Math.round(p(node+1,"521")));
                g.setColor(1,1,1,1);g.pose().popPose();
            }
        }
    }
    private void border(GuiGraphics g,float x,float y,float w,float h,float b,float alpha){
        if(alpha<=0)return;
        white(g,x,y,w,b,alpha);white(g,x,y+h-b,w,b,alpha);
        white(g,x,y+b,b,h-2*b,alpha);white(g,x+w-b,y+b,b,h-2*b,alpha);
    }
    private void white(GuiGraphics g,float x,float y,float w,float h,float alpha){
        g.setColor(1,1,1,alpha);
        g.blitSprite(occupied.sprite,Math.round(x),Math.round(y),Math.round(w),Math.round(h));
        g.setColor(1,1,1,1);
    }
    private void catalogue(GuiGraphics g,int count) {
            float gx=gridX(),gy=gridY(),dx=p(293,"520"),dy=p(293,"521");
            float ow=p(5100,"520"),oh=p(5100,"521");
            for(int i=0;i<capacity;i++){
                float x=gx+i%columns*dx,y=gy+i/columns*dy;
                draw(g,cell,x,y,dx,dy,1);
                if(i<count)draw(g,occupied,x,y,ow,oh,1);
        }
        float headerWidth=p(5083,"1536")-p(208,"529/2/0")-p(208,"529/2/2");
        float x=pageX()+p(208,"529/2/0")+headerWidth-p(209,"520");
        float y=pageY()+p(208,"529/2/1")+fontSize-7;
        // Source label 8BD34845 = Bounties; text is localized for the MC journal.
        var label=Component.literal("悬赏").withStyle(Style.EMPTY.withFont(font));
        g.drawString(Minecraft.getInstance().font,label,Math.round(x),Math.round(y),0xffffffff,false);
    }
    private void draw(GuiGraphics g,Layer layer,float x,float y,float w,float h,float alpha) {
        if(alpha<=0)return;
        float[] c=properties.get(layer.node).get("524");
        int color=NativeVendorWidgets.channel(c[3]*n(layer.node,"517",1)*alpha)<<24
                |NativeVendorWidgets.channel(c[0])<<16|NativeVendorWidgets.channel(c[1])<<8|NativeVendorWidgets.channel(c[2]);
        NativeVendorWidgets.mirrored(g,layer.sprite,x,y,w,h,layer.mirror,false,color);
    }
}
