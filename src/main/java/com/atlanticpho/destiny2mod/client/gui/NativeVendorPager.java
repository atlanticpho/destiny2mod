package com.atlanticpho.destiny2mod.client.gui;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;

/** 80A9F800 pager. Static tracks are prepared at reload; this display owns state.
 * MC categories are inputs to source nodes 448..451, not a fixed rows-per-page setting. */
public final class NativeVendorPager {
    public record Definition(List<List<Integer>> configurations,NativeSubclassTransitions.Layout hover,
            NativeSubclassTransitions.Layout enabled,NativeSubclassTransitions.Layout selected,
            NativeSubclassTransitions.Layout entry,NativeSubclassTransitions.Layout turn) {}
    public static Definition prepare(JsonObject source,Map<String,NativeSubclassTransitions.Layout> tracks) {
        var configurations=new ArrayList<List<Integer>>();
        for(var value:source.getAsJsonArray("configurations")) {
            var row=new ArrayList<Integer>();for(var indexValue:value.getAsJsonArray())row.add(indexValue.getAsInt());
            if(row.size()!=3)throw new IllegalArgumentException("Native pager configuration arity");
            configurations.add(List.copyOf(row));
        }
        if(configurations.size()!=3)throw new IllegalArgumentException("Native pager configuration count");
        return new Definition(List.copyOf(configurations),tracks.get("pager_hover"),tracks.get("pager_enabled"),
                tracks.get("pager_selected"),tracks.get("pager_entry"),tracks.get("pager_turn"));
    }
    private final NativeVendorWidgets widgets;
    private final Definition source;
    private final NativeSubclassTransitions.Instance entry,turn;
    private final Arrow previous=new Arrow(),next=new Arrow();
    private final List<NativeSubclassTransitions.Instance> markers=new ArrayList<>();
    private int page,count=1,capacity=12,pending;
    private boolean entering;
    private float contentHeight;
    private final class Arrow {
        NativeSubclassTransitions.Instance hover,enabled;
        boolean hovered,active;
        void initialize(){hover=source.hover.instance();enabled=source.enabled.instance();}
        void state(boolean h,boolean a,double now) {
            if(h!=hovered){hovered=h;hover.play(h?"7DB06164":"711D1AEF",now);}
            if(a!=active){active=a;enabled.play(a?"F8CBBF4C":"C1A03855",now);}
            hover.advance(now);enabled.advance(now);
        }
    }
    NativeVendorPager(NativeVendorWidgets widgets,Definition source) {
        this.widgets=widgets;this.source=source;previous.initialize();next.initialize();
        entry=source.entry.instance();entry.play("91F37225",now());turn=source.turn.instance();
    }
    private static double now(){return System.nanoTime()/1_000_000.0;}
    private NativeIkoraNavigation.Preview preview;
    /** Use the preview vendor panel's own content rectangle with the shared page controls. */
    public void preview(NativeIkoraNavigation.Preview layout,int rows){
        preview=layout;
        float row=widgets.categoryHeader()+widgets.itemPitch()+layout.groupGap();
        capacity=Math.max(1,(int)((layout.y()+layout.height()-layout.top()+layout.groupGap())/row));
        resize(rows);
    }
    public void categories(List<Integer> sizes) {
        var configuration=source.configurations.get(widgets.rankHeaderVisible()?0:2); // 464, first true pair
        int maximum=sizes.stream().limit(6).mapToInt(Integer::intValue).max().orElse(0);
        capacity=sizes.size()>1&&maximum>configuration.get(2)?1:
                sizes.size()>2&&maximum>configuration.get(0)?2:sizes.size()>3?3:12;
        resize(sizes.size());
    }
    private void resize(int size){
        count=Math.max(1,(size+capacity-1)/capacity);page=Math.min(page,count-1);
        while(markers.size()<count)markers.add(source.selected.instance());
        selectMarkers();
    }
    private void selectMarkers(){for(int i=0;i<count;i++)markers.get(i).play(i==page?"CDFAB424":"6DA9A122",now());}
    public int start(){return page*capacity;}
    public int end(int size){return Math.min(size,start()+capacity);}
    public int page(){return page;}
    public int count(){return count;}
    public void contentHeight(float value){contentHeight=value;}
    public boolean moving(){return pending!=0||entering;}
    public boolean request(int direction) {
        if(moving()||direction==0||page+direction<0||page+direction>=count)return false;
        pending=direction;turn.play(direction<0?"1E148200":"05C7EC00",now());return true;
    }
    /** 827C60 waits for the exit event before changing object+14C. */
    public boolean advance() {
        double time=now();entry.advance(time);turn.advance(time);
        if(pending!=0&&!turn.running()) {
            int direction=pending;page=Math.clamp((long)page+direction,0,count-1);pending=0;entering=true;selectMarkers();
            turn.play(direction<0?"7669B0D3":"1FE86B5F",time);return true;
        }
        if(entering&&!turn.running())entering=false;
        return false;
    }
    public float contentX(){return turn.value(source.turn.index(466,NativeSubclassTransitions.X))*360;}
    public float contentAlpha(){return turn.value(source.turn.index(466,NativeSubclassTransitions.ALPHA));}
    private float u(int node,String property){return widgets.units(node,property);}
    private float left(){return preview!=null?preview.x()-u(5932,"529/2/0")-arrowWidth():widgets.paneX()+u(5913,"529/2/0")+u(5932,"529/2/0");}
    private float right(){return preview!=null?preview.x()+preview.width()+u(5932,"529/2/0")+arrowWidth():widgets.catalogueRight()-u(5932,"529/2/2");}
    private float top(){return preview!=null?preview.top()+widgets.categoryHeader():widgets.catalogueY()+u(5932,"529/2/1");}
    private float height(){return preview!=null?preview.y()+preview.height()-top()-preview.groupGap():u(5932,"1537");}
    public float bottom(){return top()+height();}
    public float arrowX(int direction){return direction<0?left():right()-u(872,"520");}
    public float arrowY(){return top();}
    public float arrowWidth(){return u(872,"520");}
    public float arrowHeight(){return height();}
    public int hit(float x,float y) {
        if(count<2||y<top()||y>=bottom())return 0;
        float width=u(872,"520");
        if(x>=left()&&x<left()+width)return -1;
        if(x>=right()-width&&x<right())return 1;
        return 0;
    }
    public void render(GuiGraphics graphics,float mx,float my) {
        if(count<2)return;
        double time=now();float alpha=entry.value(source.entry.index(5932,NativeSubclassTransitions.ALPHA));
        int hit=hit(mx,my);
        previous.state(hit==-1&&page>0,page>0,time);next.state(hit==1&&page+1<count,page+1<count,time);
        arrow(graphics,previous,left(),true,alpha);arrow(graphics,next,right()-u(872,"520"),false,alpha);
        float width=0;
        for(int i=0;i<count;i++)width+=i==count-1?u(919,"520"):(count<=10||i==page?u(920,"520"):u(923,"520"));
        float x=(left()+right()-width)/2;
        float y=bottom()+u(5936,"521")+(preview==null?Math.max(0,contentHeight-u(5935,"521")):0)-u(910,"521");
        for(int i=0;i<count;i++) {
            var marker=markers.get(i);marker.advance(time);
            float w=count<=10||i==page?u(912,"520"):u(922,"520");
            NativeVendorWidgets.sprite(graphics,"white",x,y,w,u(912,"521"),white(alpha*marker.value(source.selected.index(913,NativeSubclassTransitions.ALPHA))));
            x+=count<=10||i==page?u(920,"520"):u(923,"520");
        }
    }
    private float hover(Arrow arrow,int node,long property){return arrow.hover.value(source.hover.index(node,property));}
    private void arrow(GuiGraphics g,Arrow arrow,float x,boolean flip,float alpha) {
        float y=top(),w=u(872,"520"),h=height();
        float disabled=arrow.enabled.value(source.enabled.index(878,NativeSubclassTransitions.COLOUR,3));
        NativeVendorWidgets.sprite(g,"white",x,y,w,h,white(alpha*disabled*hover(arrow,878,NativeSubclassTransitions.ALPHA)));
        frame(g,x,y,w,h,u(880,"1027"),alpha*hover(arrow,880,NativeSubclassTransitions.ALPHA));
        // The two source instances retain the same translation track.
        float shift=hover(arrow,883,NativeSubclassTransitions.X)*360;
        frame(g,x+shift,y,w,h,u(881,"1027"),alpha*hover(arrow,881,NativeSubclassTransitions.ALPHA));
        float aw=u(887,"520"),ah=u(887,"521");
        float opacity=arrow.enabled.value(source.enabled.index(887,NativeSubclassTransitions.COLOUR,3))*hover(arrow,887,NativeSubclassTransitions.ALPHA)*alpha;
        NativeVendorWidgets.mirrored(g,com.atlanticpho.destiny2mod.client.sanctuary.SanctuaryUiAssets.sprite("native/page_arrow"),
                x+(w-aw)/2,y+(h-ah)/2,aw,ah,flip,false,white(opacity));
    }
    private static void frame(GuiGraphics g,float x,float y,float w,float h,float b,float alpha) {
        int color=white(alpha);
        NativeVendorWidgets.sprite(g,"white",x,y,w,b,color);NativeVendorWidgets.sprite(g,"white",x,y+h-b,w,b,color);
        NativeVendorWidgets.sprite(g,"white",x,y+b,b,h-2*b,color);NativeVendorWidgets.sprite(g,"white",x+w-b,y+b,b,h-2*b,color);
    }
    private static int white(float alpha){return Math.clamp(Math.round(alpha*255),0,255)<<24|0xffffff;}
}
