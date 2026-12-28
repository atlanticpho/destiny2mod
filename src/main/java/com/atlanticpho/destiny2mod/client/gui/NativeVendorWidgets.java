package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.client.sanctuary.SanctuaryUiAssets;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Original 80C0E927 backdrop and 80A9F583 inventory-card primitives.
 * Prepared definitions belong to the resource version; this instance owns only
 * the opening clock. The surrounding task catalogue is an MC data adapter. */
public final class NativeVendorWidgets {
    private static ShaderInstance rankShader;
    static void registerRankShader(net.neoforged.neoforge.client.event.RegisterShadersEvent event)throws java.io.IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                ResourceLocation.withDefaultNamespace("d2_native_vendor_dots"),DefaultVertexFormat.POSITION_TEX_COLOR),
                shader->rankShader=shader);
    }
    private static final int[] COUNT_LAYERS={5880,5882,5884};
    public record Header(String backplate,List<String> ranks,int tint,String title,String description,List<String> rankNames,boolean hasRankHeader,String rewardSprite) {}
    public record TextStyle(net.minecraft.resources.ResourceLocation font,float size,float advance) {}
    public record Quadrant(float x,float y,float width,float height,boolean flipX,boolean flipY) {}
    public record Definition(Map<Integer, Map<String, float[]>> properties,
                             NativeSubclassTransitions.Layout itemFocus,ActionStyle actionStyle,NativeSubclassTransitions.Layout focusHeader,NativeSubclassTransitions.Layout backdrop,NativeSubclassTransitions.Layout rankOrnament,NativeSubclassTransitions.Layout rankHeight,NativeSubclassTransitions.Layout rewardCount,NativeSubclassTransitions.Layout rankEntry,Map<String,Header> headers,Map<Integer,TextStyle> fonts,NativeVendorPager.Definition paging,Map<Integer,List<Quadrant>> quadrants,Map<Long,String> walletImages,ResourceLocation emptyReward,ResourceLocation dots,ResourceLocation mask) {
        public float number(int node,String property) { return properties.get(node).get(property)[0]; }
        public float units(int node,String property) { return number(node,property)*360; }
        public int color(int node,String property,float alpha) {
            float[] c=properties.get(node).get(property);
            return channel(c[3]*alpha)<<24|channel(c[0])<<16|channel(c[1])<<8|channel(c[2]);
        }
    }
    public static Definition prepare(JsonObject source,Map<String,net.minecraft.resources.ResourceLocation> sprites) {
        var nodes=new HashMap<Integer,Map<String,float[]>>();
        for(var entry:source.getAsJsonObject("properties").entrySet()) {
            var values=new HashMap<String,float[]>();
            for(var item:entry.getValue().getAsJsonObject().entrySet()) {
                var value=item.getValue();
                if(value.isJsonPrimitive()&&value.getAsJsonPrimitive().isBoolean())continue;
                float[] components;
                if(value.isJsonArray()) {
                    components=new float[value.getAsJsonArray().size()];
                    for(int i=0;i<components.length;i++)components[i]=value.getAsJsonArray().get(i).getAsFloat();
                }else components=new float[]{value.getAsFloat()};
                for(float f:components)if(!Float.isFinite(f))throw new IllegalArgumentException("Non-finite native widget property");
                values.put(item.getKey(),components);
            }
            nodes.put(Integer.parseInt(entry.getKey()),Map.copyOf(values));
        }
        var headers=new HashMap<String,Header>();
        for(var entry:source.getAsJsonObject("headers").entrySet()) {
            var row=entry.getValue().getAsJsonObject();var ranks=new ArrayList<String>();
            for(var rankValue:row.getAsJsonArray("ranks"))ranks.add(rankValue.getAsString());
            int tint=0xffffffff;
            if(row.has("tint")) {
                var c=row.getAsJsonArray("tint");tint=0xff000000|channel(c.get(0).getAsFloat())<<16|channel(c.get(1).getAsFloat())<<8|channel(c.get(2).getAsFloat());
            }
            var names=new ArrayList<String>();
            if(row.has("rank_names"))for(var rankName:row.getAsJsonArray("rank_names"))names.add(rankName.getAsString());
            var reward=row.getAsJsonObject("reward_source");
            boolean category7=reward!=null&&reward.get("header_category_kind").getAsInt()==7;
            String sprite=category7&&row.has("reward_sprite")?row.get("reward_sprite").getAsString():null;
            if(category7&&row.has("source_faction")) {
                var selection=row.getAsJsonObject("background_source");
                if(selection==null||selection.get("source").getAsInt()!=5839||!row.has("tint")
                        ||!selection.get("bitmap").equals(row.getAsJsonObject("backplate_source").get("container")))
                    throw new IllegalArgumentException("Incorrect rank background binding for "+entry.getKey());
            }
            headers.put(entry.getKey(),new Header(row.get("backplate").isJsonNull()?null:row.get("backplate").getAsString(),List.copyOf(ranks),tint,
                    row.has("title")?row.get("title").getAsString():"",row.has("description")?row.get("description").getAsString():"",List.copyOf(names),category7&&row.has("source_faction"),sprite!=null&&sprites.containsKey(sprite)?sprite:null));
        }
        var fonts=new HashMap<Integer,TextStyle>();
        for(var e:source.getAsJsonObject("fonts").entrySet()) {
            var row=e.getValue().getAsJsonObject();fonts.put(Integer.parseInt(e.getKey()),new TextStyle(
                    net.minecraft.resources.ResourceLocation.parse(row.get("font").getAsString()),row.get("size").getAsFloat(),row.get("line_advance").getAsFloat()));
        }
        var transitions=NativeSubclassTransitions.prepare(source.getAsJsonObject("transitions"));
        var quadrants=new HashMap<Integer,List<Quadrant>>();
        for(int parent:new int[]{5759,5785}) {
            var children=new ArrayList<Quadrant>();
            for(int node=parent+1;node<=parent+4;node++) {
                var p=source.getAsJsonObject("properties").getAsJsonObject(Integer.toString(node));
                children.add(new Quadrant(p.get("518").getAsFloat()*360,p.get("519").getAsFloat()*360,
                        p.get("520").getAsFloat()*360,p.get("521").getAsFloat()*360,
                        p.has("1539")&&p.get("1539").getAsBoolean(),p.has("1540")&&p.get("1540").getAsBoolean()));
            }
            quadrants.put(parent,List.copyOf(children));
        }
        var walletImages=new HashMap<Long,String>();
        for(var value:source.getAsJsonObject("wallet").getAsJsonArray("items")) {
            var row=value.getAsJsonObject();walletImages.put(row.get("inventory_hash").getAsLong(),row.get("sprite").getAsString());
        }
        return new Definition(Map.copyOf(nodes),transitions.get("item_focus"),ActionStyle.prepare(source.getAsJsonObject("vendor_action"),transitions.get("vendor_action")),transitions.get("focus_header"),transitions.get("backdrop"),transitions.get("rank_ornament"),transitions.get("rank_height"),transitions.get("reward_count"),transitions.get("rank_entry"),Map.copyOf(headers),Map.copyOf(fonts),NativeVendorPager.prepare(source.getAsJsonObject("paging"),transitions),Map.copyOf(quadrants),Map.copyOf(walletImages),sprites.get("native/80c0e3bb"),
                sprites.get("native/80a9fb1a"),sprites.get("native/80a9f634"));
    }
    private final Definition source;
    private final NativeSubclassTransitions.Instance backdrop;
    private final NativeSubclassTransitions.Instance rankOrnament;
    private final NativeSubclassTransitions.Instance rankHeight;
    private final NativeSubclassTransitions.Instance rewardCount;
    private final NativeSubclassTransitions.Instance rankEntry;
    private boolean hasRewards;
    private final int heightSlot;
    private boolean detailSelected;
    private boolean rankHeaderVisible;
    private int headerTint;
        private List<net.minecraft.util.FormattedCharSequence> rankTitle,rankDescription;
    private boolean rankEntryStarted;
    private record WalletAmount(String sprite,List<net.minecraft.util.FormattedCharSequence> text,float width) {}
    private List<WalletAmount> wallet=List.of();
    private float walletWidth;
    public NativeVendorWidgets(Definition source) {
        this.source=source;backdrop=source.backdrop.instance();
        backdrop.play("2F87E7DD",clock());
        rankOrnament=source.rankOrnament.instance();rankOrnament.play("1A9CD12E",clock());
        rankHeight=source.rankHeight.instance();heightSlot=source.rankHeight.index(5722,NativeSubclassTransitions.HEIGHT);
        rankHeight.play("08CE970D",clock());
        rewardCount=source.rewardCount.instance();
        rankEntry=source.rankEntry.instance();
    }
    private static double clock(){return System.nanoTime()/1_000_000.0;}
    /** MC host supplies its actual viewport to 5685's runtime size bindings.
     * 5688, 5694 and 5710 all read those bindings; their authored 80% sizes
     * are editor initial values, not an additional runtime inset. */
    public float paneX(){return 640-source.units(5711,"520");}
    // 563400 initializes both missing alignment axes to leading (1).
    public float paneY(){return 0;}
    /** Current catalogue (5715), faction (5752) and reward category (5785).
     * The MC page has no service selection. An absent sprite never selects a category. */
    public void bindHeader(String vendor){
        var header=source.headers.get(vendor);
        rankHeaderVisible=header!=null&&header.hasRankHeader;
        if(rankHeaderVisible)headerTint=header.tint;
            if(header!=null&&!header.title.isBlank()){
                rankTitle=wrap(header.title,5806,source.units(5804,"1536"));
                rankDescription=wrap(header.description,5809,source.units(5809,"520"));
            }
    }
    public boolean rankHeaderVisible(){return rankHeaderVisible;}
    /** 113FBA0 writes 5960.22 for regular selections. Its NOT drives 5721.1546.
     * MC task selection is the adapter input; durations and curves are original. */
    public void detailSelected(boolean value){
        if(value==detailSelected)return;
        detailSelected=value;rankHeight.play(value?"BC4A30B4":"08CE970D",clock());
    }
    public void advance(){
        double now=clock();backdrop.advance(now);rankHeight.advance(now);rewardCount.advance(now);
        // 5714 requires a visible catalogue and strictly positive 7.517.
        // The nonzero edge drives 5718.1546, independently of rank height.
        if(!rankEntryStarted&&rankHeaderVisible&&animated(7,NativeSubclassTransitions.ALPHA)>0){
            rankEntry.play("1A9CD12E",now);rankEntryStarted=true;
        }
        rankEntry.advance(now);
    }
    private float entry(int node,long property){return rankEntry.value(source.rankEntry.index(node,property));}
    private int entryWhite(int node){return channel(entry(node,NativeSubclassTransitions.ALPHA))<<24|0xffffff;}
    public void pendingRewards(int count){
        boolean next=count>0;if(next==hasRewards)return;
        hasRewards=next;rewardCount.play(next?"5D3A9A34":"07AAEE60",clock());
    }
    public float rankX(){return paneX()+source.units(5733,"529/2/0")+source.units(5747,"529/2/0");}
    public float rankY(){return paneY()+(source.units(5733,"1537")-source.units(5747,"1537"))/2;}
    /** MC wallet occupies the authored currency slot; no empty optional service row. */
    public float currencyX(){return paneX()+source.units(5711,"520")-source.units(5904,"1536")-source.units(5904,"529/2/2");}
    public float currencyY(){return paneY()+(rankHeaderVisible?rankHeight.value(heightSlot)*360:0)+source.units(5904,"529/2/1");}
    /** Wallet data changes at server snapshot/rebuild, not while drawing.
     * The original count text has measured width (1051), with the currency
     * item's own margins/padding. MC supplies amounts and font measurement. */
    public void walletAmounts(int glimmer,int dust,boolean showDust) {
        var next=new ArrayList<WalletAmount>();
        next.add(walletAmount(3159615086L,glimmer));
        if(showDust)next.add(walletAmount(2817410917L,dust));
        wallet=List.copyOf(next);walletWidth=0;
        for(var amount:wallet)walletWidth+=amount.width;
    }
    private WalletAmount walletAmount(long item,int count) {
        String value=Integer.toString(count);
        var component=net.minecraft.network.chat.Component.literal(value).withStyle(
                net.minecraft.network.chat.Style.EMPTY.withFont(source.fonts.get(329).font));
        float width=source.units(329,"518")+Minecraft.getInstance().font.width(component)/3f
                +source.units(329,"529/2/2")+source.units(319,"1542");
        return new WalletAmount(source.walletImages.get(item),Minecraft.getInstance().font.split(component,Math.round((width-source.units(329,"518"))*3)),width);
    }
    public void wallet(GuiGraphics graphics) {
        float x=640-source.units(5904,"529/2/2")-walletWidth;
        float y=currencyY()+(source.units(5904,"1537")-source.units(315,"1537"))/2;
        float alpha=animated(7,NativeSubclassTransitions.ALPHA);
        for(var amount:wallet) {
            float w=source.units(322,"520"),h=source.units(322,"521");
            sprite(graphics,amount.sprite,x+source.units(322,"529/2/0"),
                    y+(source.units(315,"1537")-h)/2,w,h,channel(alpha)<<24|0xffffff);
            drawLines(graphics,amount.text,x+source.units(329,"518"),y+source.units(329,"519"),329,
                    channel(alpha*source.number(329,"517"))<<24|0xffffff,
                    source.units(329,"521"));
            x+=amount.width;
        }
    }
    public float catalogueX(){return paneX()+source.units(5913,"529/2/0")+source.units(5923,"529/2/0");}
    public float catalogueY(){return currencyY()+source.units(5904,"1537")+source.units(5904,"529/2/3");}
    public float catalogueBottom(){return 360;}
    public NativeVendorPager pager(){return new NativeVendorPager(this,source.paging);}
    public boolean hasRankRewardImage(String vendor){var header=source.headers.get(vendor);return header!=null&&header.rewardSprite!=null;}
    public float catalogueRight(){return 640;}
    public float containerWidth(){return source.units(767,"520");}
    public float containerHeight(){return source.units(767,"521");}
    public float containerPitchX(){return source.units(762,"520");}
    public float containerPitchY(){return source.units(762,"521");}
    public int containerColumns(){return Math.max(1,(int)((catalogueRight()-catalogueX())/containerPitchX()));}
    public float containerGroupHeight(int count){return categoryHeader()+((count+containerColumns()-1)/containerColumns())*containerPitchY()+source.units(853,"1543");}
    public float catalogueWidth(){return source.units(851,"520");}
    public int columns(){return (int)source.number(855,"2565");}
    public float itemPitch(){return source.units(538,"520");}
    public float itemSize(){return source.units(539,"520");}
    public float categoryHeader(){return source.units(856,"1537");}
    public float groupHeight(int count){return categoryHeader()+((count+columns()-1)/columns())*itemPitch()+source.units(853,"1543");}
    public void category(GuiGraphics graphics,String label,float y,float alpha) {
        category(graphics,label,catalogueX(),y,source.units(856,"1536"),alpha);
    }
    public void category(GuiGraphics graphics,String label,float x,float y,float width,float alpha) {
        float textY=y+categoryHeader()-source.units(870,"521")-source.units(870,"529/2/3");
        sourceText(graphics,label,x,textY,870,channel(alpha)<<24|0xffffff);
        sprite(graphics,"white",x,y+source.units(864,"529/2/1"),width,source.units(864,"1537"),channel(alpha*.5f)<<24|0xffffff);
    }
    public void header(GuiGraphics graphics,String vendor,int rank) {
        var header=source.headers.get(vendor);if(header==null)return;
        if(header.backplate==null)return;
        float w=source.units(5833,"1536"),h=source.units(5833,"1537");
        float x=rankX()+source.units(5833,"529/2/0");
        float y=rankY()+(source.units(5747,"1537")-h)/2;
        sprite(graphics,header.backplate,x,y,w,h,entryWhite(5839));
        if(!header.ranks.isEmpty()) {
            float rw=source.units(5840,"520"),rh=source.units(5840,"521");
            // MC rank 1 is native rank-array element 0. Rank metadata and
            // image selection are prepared resources; no frame-time IO.
            sprite(graphics,header.ranks.get(Math.clamp(rank-1,0,header.ranks.size()-1)),
                    x+(w-rw)/2,y+(h-rh)/2,rw,rh,entryWhite(5840));
        }
    }
    private void ornament(GuiGraphics graphics,int parent,int bitmap,String texture) {
        float cx=rankX()+source.units(5754,"529/2/0")+source.units(5754,"1536")/2;
        float cy=rankY()+source.units(5747,"1537")/2;
        float sx=rankOrnament.value(source.rankOrnament.index(parent,NativeSubclassTransitions.SCALE_X));
        float sy=rankOrnament.value(source.rankOrnament.index(parent,NativeSubclassTransitions.SCALE_Y));
        float alpha=rankOrnament.value(source.rankOrnament.index(parent,NativeSubclassTransitions.ALPHA))*source.number(bitmap,"517");
        float w=source.units(bitmap,"520")*sx,h=source.units(bitmap,"521")*sy;
        // At 810p, the 256 and 224 rings both land on a half-pixel.
        // An inclusive bottom fragment then reads the adjacent atlas row.
        // Align the raster bounds, keeping the source scale and animation.
        var pose=graphics.pose().last().pose();
        var window=Minecraft.getInstance().getWindow();
        float dx=(float)window.getWidth()/window.getGuiScaledWidth();
        float dy=(float)window.getHeight()/window.getGuiScaledHeight();
        float x0=snap(cx-w/2,pose.m00(),pose.m30(),dx),x1=snap(cx+w/2,pose.m00(),pose.m30(),dx);
        float y0=snap(cy-h/2,pose.m11(),pose.m31(),dy),y1=snap(cy+h/2,pose.m11(),pose.m31(),dy);
        sprite(graphics,texture,x0,y0,x1-x0,y1-y0,channel(alpha)<<24|0xffffff);
    }
    private static float snap(float coord,float scale,float translation,float pixels){
        return (Math.round((coord*scale+translation)*pixels)/pixels-translation)/scale;
    }
    public void rankBar(GuiGraphics graphics,String vendor,float progress) {
        rankOrnament.advance(clock());
        ornament(graphics,5755,5756,"rank_ring_outer");
        ornament(graphics,5757,5758,"rank_ring_inner");
        quadrantOrnament(graphics,5759,"rank_left_quadrant",
                rankX()+source.units(5759,"529/2/0"),entry(5759,NativeSubclassTransitions.ALPHA),
                entry(5759,NativeSubclassTransitions.SCALE_X),entry(5759,NativeSubclassTransitions.SCALE_Y));
        var header=source.headers.get(vendor);int tint=header==null?0xffffffff:header.tint;
        float margin=source.units(5775,"529/2/0");
        float x=rankX()+margin,y=rankY();
        float w=source.units(5747,"1536")-margin,h=entry(5775,NativeSubclassTransitions.HEIGHT)*360;
        float parentHeight=source.units(5747,"1537");
        sprite(graphics,"white",rankX(),y,source.units(5747,"1536"),parentHeight,source.color(5773,"524",entry(5773,NativeSubclassTransitions.ALPHA)));
        sprite(graphics,"rank_left_gradient",rankX(),y+(parentHeight-source.units(5774,"521"))/2,source.units(5774,"520"),source.units(5774,"521"),source.color(5774,"524",entry(5774,NativeSubclassTransitions.ALPHA)));
        // Native progress primitive multiplies the bitmap tint by each
        // authored background/foreground colour; tint alone is not a fill.
        float barY=y+(parentHeight-h)/2;
        sprite(graphics,"white",x,barY,w,h,source.color(5775,"1024",entry(5775,NativeSubclassTransitions.ALPHA)));
        int fg=source.color(5775,"1025",entry(5775,NativeSubclassTransitions.ALPHA));
        sprite(graphics,"white",x,barY,w*Math.clamp(progress,0,1),h,net.minecraft.util.FastColor.ARGB32.multiply(fg,tint));
        // Original D6AF778D87CC706A renderer 585C30 -> 585A30, eight
        // perimeter quads. The source vertical-edge texture is transparent.
        float fx=rankX(),fw=source.units(5777,"520"),fh=entry(5777,NativeSubclassTransitions.HEIGHT)*360,b=source.units(5777,"1027");
        y+=(parentHeight-fh)/2;int frameColor=entryWhite(5777);
        // 5777's authored hairline must cover one physical row even when the
        // 1080 reference viewport is downscaled. Snap both outside edges.
        var matrix=graphics.pose().last().pose();
        var window=Minecraft.getInstance().getWindow();
        float dy=(float)window.getHeight()/window.getGuiScaledHeight();
        float bottom=snap(y+fh,matrix.m11(),matrix.m31(),dy);
        y=snap(y,matrix.m11(),matrix.m31(),dy);fh=bottom-y;
        b=Math.max(1,Math.round(b*matrix.m11()*dy))/(matrix.m11()*dy);
        sprite(graphics,"rank_frame_vertical",fx,y+b,b,fh-2*b,frameColor);
        sprite(graphics,"white",fx,y,b,b,frameColor);
        sprite(graphics,"white",fx+b,y,fw-2*b,b,frameColor);
        sprite(graphics,"white",fx+fw-b,y,b,b,frameColor);
        sprite(graphics,"rank_frame_vertical",fx+fw-b,y+b,b,fh-2*b,frameColor);
        sprite(graphics,"white",fx+fw-b,y+fh-b,b,b,frameColor);
        sprite(graphics,"white",fx+b,y+fh-b,fw-2*b,b,frameColor);
        sprite(graphics,"white",fx,y+fh-b,b,b,frameColor);
        // Native tree: 5747/5753 (bar) precedes 5747/5785 (four mirrored
        // quadrants), then 5833 (rank emblem) and 5853 (reward item).
        quadrantOrnament(graphics,5785,"rank_reward_quadrant",
                rankX()+source.units(5747,"1536")-source.units(5785,"529/2/2")-source.units(5785,"520"),
                source.number(5785,"517"),source.number(5785,"1542"),source.number(5785,"1543"));
        rewardOutline(graphics,5791,5792);
        rewardOutline(graphics,5793,5794);
    }
    /** 5747 -> 5790 -> 5791/5793. Both frames use the original white bitmap
     * in all three D6AF778D87CC706A texture slots (585C30 -> 585A30). */
    private void rewardOutline(GuiGraphics graphics,int transform,int frame) {
        float cx=rankX()+source.units(5747,"1536")-source.units(5790,"529/2/2")-source.units(5790,"1536")/2;
        float cy=rankY()+source.units(5747,"1537")/2;
        float x=source.units(frame,"518"),y=source.units(frame,"519");
        float w=source.units(frame,"520"),h=source.units(frame,"521"),b=source.units(frame,"1027");
        int color=channel(entry(transform,NativeSubclassTransitions.ALPHA)*source.number(frame,"517"))<<24|0xffffff;
        graphics.pose().pushPose();graphics.pose().translate(cx,cy,0);
        graphics.pose().scale(entry(transform,NativeSubclassTransitions.SCALE_X),entry(transform,NativeSubclassTransitions.SCALE_Y),1);
        sprite(graphics,"white",x,y,w,b,color);
        sprite(graphics,"white",x,y+b,b,h-2*b,color);
        sprite(graphics,"white",x+w-b,y+b,b,h-2*b,color);
        sprite(graphics,"white",x,y+h-b,w,b,color);
        graphics.pose().popPose();
    }
    private void quadrantOrnament(GuiGraphics graphics,int parent,String texture,float x,float alpha,float sx,float sy) {
        float px=source.units(parent,"1536"),py=source.units(parent,"1537");
        float y=rankY()+(source.units(5747,"1537")-source.units(parent,"521"))/2;
        graphics.pose().pushPose();graphics.pose().translate(x+px,y+py,0);graphics.pose().scale(sx,sy,1);
        var sprite=SanctuaryUiAssets.sprite("native/"+texture);
        for(var q:source.quadrants.get(parent)) {
            mirrored(graphics,sprite,q.x-px,q.y-py,
                    q.width,q.height,q.flipX,q.flipY,channel(alpha)<<24|0xffffff);
        }
        graphics.pose().popPose();
    }
    public void nameplate(GuiGraphics graphics,String name,String role,String description) {
        float x=source.units(5695,"529/2/0");
        float y=360-source.units(5695,"1537")-source.units(5695,"529/2/3");
        sourceText(graphics,name,x,y,5698,0xccffffff);
        sourceText(graphics,role,x+source.units(5699,"529/2/0"),y+source.units(5699,"519"),5699,0xe6ffffff);
        sprite(graphics,"white",x+source.units(5704,"518"),y+source.units(5704,"519"),
                source.units(5697,"1536")-source.units(5704,"529/2/0"),source.units(5704,"521"),source.color(5704,"524",source.number(5704,"517")));
        // Final source description position is the 94.5px target in both
        // 3301286C and B5FE16A5. The event's condition remains separate.
        sourceText(graphics,description,x+source.units(5706,"518"),y+94.5f/3,5706,0xccffffff);
    }
    public void rankLabel(GuiGraphics graphics,String label) {
        var text=net.minecraft.network.chat.Component.literal(label).withStyle(net.minecraft.network.chat.Style.EMPTY.withFont(source.fonts.get(5766).font));
        sourceText(graphics,label,rankX()+source.units(5764,"529/2/0"),rankY()+entry(5764,NativeSubclassTransitions.Y)*360,5766,entryWhite(5764),
                Minecraft.getInstance().font.width(text)/3f,source.units(5766,"521"));
    }
    public float rewardX(){return rankX()+source.units(5747,"1536")-source.units(5853,"529/2/2")-source.units(5853,"520");}
    public float rewardY(){return rankY()+source.units(5853,"529/2/1");}
    public float rewardSize(){return source.units(5853,"520");}
    public void rankReward(GuiGraphics graphics,String vendor,int count) {
        // 5795 (80C0E3BD -> 80C0E3BB) is the empty underlay. MC supplies
        // pending equipment count in place of the account service quantity.
        if(source.emptyReward!=null)blit(graphics,source.emptyReward,
                rankX()+source.units(5747,"1536")-entry(5799,NativeSubclassTransitions.X)*360-source.units(5795,"520"),
                rankY()+source.units(5795,"529/2/1"),source.units(5795,"520"),source.units(5795,"521"),entryWhite(5795));
        if(!hasRewards)return;
        var header=source.headers.get(vendor);if(header==null||header.rewardSprite==null)return;
        float x=rewardX(),y=rewardY(),size=rewardSize();
        // 5853 is a separate sibling of 5850. Both its show/hide events
        // (0F49021F/D93760FC) set alpha to 1; 5850's entry is not its owner.
        blit(graphics,SanctuaryUiAssets.sprite(header.rewardSprite),x,y,size,size,0xffffffff);
        float bx=x+size-source.units(5878,"1536"),by=y+size-source.units(5878,"1537");
        for(int node:COUNT_LAYERS) {
            float alpha=rewardCount.value(source.rewardCount.index(node,NativeSubclassTransitions.ALPHA));
            float w=source.units(node,"520"),h=source.units(node,"521"),px=source.units(node,"1536"),py=source.units(node,"1537");
            graphics.pose().pushPose();graphics.pose().translate(bx+source.units(node,"518")+px,by+source.units(node,"519")+py,0);
            graphics.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(source.number(node,"1541")));
            if(node==5884) {
                float sx=rewardCount.value(source.rewardCount.index(node,NativeSubclassTransitions.SCALE_X));
                float sy=rewardCount.value(source.rewardCount.index(node,NativeSubclassTransitions.SCALE_Y));graphics.pose().scale(sx,sy,1);
                float b=source.units(5885,"1027");int color=channel(alpha)<<24|0xffffff;
                sprite(graphics,"white",-px,-py,w,b,color);sprite(graphics,"white",w-px-b,b-py,b,h-b,color);
                sprite(graphics,"white",-px,h-py-b,w-b,b,color);sprite(graphics,"white",-px,b-py,b,h-2*b,color);
            }else sprite(graphics,"white",-px,-py,w,h,channel(alpha)<<24);
            graphics.pose().popPose();
        }
        float alpha=rewardCount.value(source.rewardCount.index(5886,NativeSubclassTransitions.ALPHA));
        if(alpha>0) {
            var font=Minecraft.getInstance().font;var style=source.fonts.get(5889);
            var label=net.minecraft.network.chat.Component.literal(Integer.toString(count)).withStyle(net.minecraft.network.chat.Style.EMPTY.withFont(style.font));
            float tw=font.width(label)/3f;
            float tx=bx+source.units(5888,"518")+(source.units(5889,"520")-tw)/2;
            float ty=by+source.units(5888,"519")+(source.units(5889,"521")-style.advance/3)/2;
            sourceText(graphics,Integer.toString(count),tx,ty,5889,channel(alpha)<<24|0xffffff);
        }
    }
    public String rankName(String vendor,int rank){
        var header=source.headers.get(vendor);
        return header==null||header.rankNames.isEmpty()?"":header.rankNames.get(Math.clamp(rank-1,0,header.rankNames.size()-1));
    }
    public void reputationDescription(GuiGraphics graphics,String vendor) {
        if(detailSelected)return;
        var header=source.headers.get(vendor);if(header==null||header.title.isBlank())return;
        // 5804 vertical flow; 5805 minimum height and 5808 top margin.
        // 5806 authored x=-30 is overwritten by horizontal leading alignment.
        float x=rankX()+source.units(5804,"529/2/0"),y=rankY()+source.units(5804,"529/2/1");
        drawLines(graphics,rankTitle,x,y,5806,0xffffffff,source.units(5805,"1537"));
        sprite(graphics,"white",x,y+source.units(5805,"1537")-source.units(5807,"521"),
                source.units(5807,"520"),source.units(5807,"521"),channel(source.number(5807,"517"))<<24|0xffffff);
        drawLines(graphics,rankDescription,x,y+source.units(5805,"1537")+source.units(5808,"529/2/1"),5809,0xffffffff,source.units(5809,"521"));
    }
    private void sourceText(GuiGraphics graphics,String value,float x,float y,int node,int color) {
        sourceText(graphics,value,x,y,node,color,source.units(node,"520"),source.units(node,"521"));
    }
    private void sourceText(GuiGraphics graphics,String value,float x,float y,int node,int color,float width,float height) {
            drawLines(graphics,wrap(value,node,width),x,y,node,color,height);
        }
        private void drawLines(GuiGraphics graphics,List<net.minecraft.util.FormattedCharSequence> lines,float x,float y,int node,int color,float height){
            if((color>>>24)<4)return;
            var font=Minecraft.getInstance().font;var style=source.fonts.get(node);
            graphics.pose().pushPose();graphics.pose().translate(x,y,0);graphics.pose().scale(1/3f,1/3f,1);
            float yy=0;
            for(var line:lines){
            graphics.drawString(font,line,0,Math.round(yy+style.size-7),color,false);yy+=style.advance;
            if(yy/3>=height)break;
        }
        graphics.pose().popPose();
    }
    public float units(int node,String property){return source.units(node,property);}
    public float number(int node,String property){return source.number(node,property);}
    public float lineAdvance(int node){return source.fonts.get(node).advance/3;}
    public List<net.minecraft.util.FormattedCharSequence> wrap(String value,int node,float width) {
        return Minecraft.getInstance().font.split(net.minecraft.network.chat.Component.literal(value)
                .withStyle(net.minecraft.network.chat.Style.EMPTY.withFont(source.fonts.get(node).font)),Math.round(width*3));
    }
    public void line(GuiGraphics graphics,net.minecraft.util.FormattedCharSequence line,int node,float x,float y,int color) {
        graphics.pose().pushPose();graphics.pose().translate(x,y,0);graphics.pose().scale(1/3f,1/3f,1);
        graphics.drawString(Minecraft.getInstance().font,line,0,Math.round(source.fonts.get(node).size-7),color,false);graphics.pose().popPose();
    }
    public void actionText(GuiGraphics graphics,String label,float x,float y,int color) {
        var font=Minecraft.getInstance().font;var style=source.fonts.get(1329);
        var text=net.minecraft.network.chat.Component.literal(label).withStyle(net.minecraft.network.chat.Style.EMPTY.withFont(style.font));
        graphics.pose().pushPose();graphics.pose().translate(x,y,0);graphics.pose().scale(1/3f,1/3f,1);
        graphics.drawString(font,text,0,Math.round(style.size-7),color,false);graphics.pose().popPose();
    }
    private float animated(int node,long property){return backdrop.value(source.backdrop.index(node,property));}
    public void background(GuiGraphics graphics) {
        graphics.pose().pushPose();
        graphics.pose().translate(640-source.units(5689,"1536")+source.units(5,"529/2/0"),0,0);
        float x=source.units(7,"518"),y=source.units(7,"519");
        NativeGuiBackdrop.draw(graphics,x,y,source.units(7,"520"),source.units(7,"521"),
                animated(6,NativeSubclassTransitions.ALPHA)*animated(7,NativeSubclassTransitions.ALPHA));
        // Two authored black sheets, each composed of a .2 layer and a .1
        // state-selected layer. The .1 alternatives have identical steady
        // coverage; their source transition changes which sheet owns opacity.
        float panelX=source.units(8,"518");
        sheet(graphics,panelX+animated(9,NativeSubclassTransitions.X)*360,
                animated(9,NativeSubclassTransitions.ALPHA),10);
        sheet(graphics,panelX+animated(13,NativeSubclassTransitions.X)*360,
                animated(13,NativeSubclassTransitions.ALPHA)*source.number(14,"517"),15);
        sheet(graphics,panelX+animated(20,NativeSubclassTransitions.X)*360,
                animated(20,NativeSubclassTransitions.ALPHA),21);
        sheet(graphics,panelX+animated(24,NativeSubclassTransitions.X)*360,
                animated(24,NativeSubclassTransitions.ALPHA)*source.number(25,"517"),26);
        graphics.pose().popPose();
        if(rankHeaderVisible&&rankEntryStarted)rankBackground(graphics);
    }
    private void rankBackground(GuiGraphics g){
        // 5719 is the height owner. Its width and overscan margins belong to
        // the CUI panel, independently of the wallet or first catalogue row.
        float x=paneX(),width=source.units(5719,"1536");
        float bottom=paneY()+rankHeight.value(heightSlot)*360;
        float top=paneY()+source.units(5727,"529/2/1");
        float a=entry(5718,NativeSubclassTransitions.ALPHA);
        int tint=channel(a*source.number(5727,"517"))<<24|(headerTint&0xffffff);
        sprite(g,"white",x,top,width-source.units(5727,"529/2/2"),bottom-top,tint);
        if(source.dots!=null&&source.mask!=null) {
            // Dots repeat inside 5728; its mask 5730 spans the parent exactly once.
            float y=paneY()+source.units(5728,"529/2/1");
            drawDots(g,x,y,width,bottom-y,5729,a*entry(5728,NativeSubclassTransitions.ALPHA)*source.number(5729,"517"),true);
            // 5731.518 <- 5728.1536. Wide viewports expose the unmasked extension.
            float end=x+width;
            var pose=g.pose().last().pose();
            if(pose.m00()*end+pose.m30()<g.guiWidth()){
                float y1=paneY()+source.units(5731,"529/2/1");
                drawDots(g,end,y1,source.units(5731,"520"),bottom-y1,5729,
                        a*entry(5731,NativeSubclassTransitions.ALPHA),false);
            }
        }
        float line=source.units(5732,"521");
        sprite(g,"white",x,bottom-line,width-source.units(5732,"529/2/2"),line,
                channel(a*source.number(5732,"517"))<<24|0xffffff);
    }
    private void drawDots(GuiGraphics g,float x,float y,float w,float h,int tile,float alpha,boolean masked){
        if(alpha<=0||w<=0||h<=0)return;
        g.flush();
        var dots=NativeCharacterOptions.sprite(source.dots);
        var mask=NativeCharacterOptions.sprite(source.mask);
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(()->rankShader);RenderSystem.setShaderTexture(0,dots.atlasLocation());
        rankShader.getUniform("DotUV").set(dots.getU0(),dots.getV0(),dots.getU1(),dots.getV1());
        rankShader.getUniform("MaskUV").set(mask.getU0(),mask.getV0(),mask.getU1(),mask.getV1());
        rankShader.getUniform("Tiles").set(w/source.units(tile,"520"),h/source.units(tile,"521"),masked?1f:0f);
        var m=g.pose().last().pose();
        var out=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
        int color=channel(alpha)<<24|0xffffff;
        out.addVertex(m,x,y,0).setUv(0,0).setColor(color);
        out.addVertex(m,x,y+h,0).setUv(0,1).setColor(color);
        out.addVertex(m,x+w,y+h,0).setUv(1,1).setColor(color);
        out.addVertex(m,x+w,y,0).setUv(1,0).setColor(color);
        BufferUploader.drawWithShader(out.buildOrThrow());
    }
    private void sheet(GuiGraphics graphics,float x,float alpha,int bitmap) {
        // B97060/B9CAC0 center the oversized sheets vertically. Clipping to
        // the viewport doesn't change coverage; each horizontal flow has two.
        float h=source.units(bitmap,"521"),w=source.units(bitmap,"520")*2;
        sprite(graphics,"white",x,(360-h)/2,w,h,source.color(bitmap,"524",alpha));
    }
    private static void outline(GuiGraphics g,float x,float y,float w,float h,float b,int color){
        sprite(g,"white",x,y,w,b,color);
        sprite(g,"white",x,y+h-b,w,b,color);
        sprite(g,"white",x,y+b,b,h-2*b,color);
        sprite(g,"white",x+w-b,y+b,b,h-2*b,color);
    }
    public void frame(GuiGraphics graphics,float x,float y,float size,float alpha) {
        outline(graphics,x,y,size,size,size*source.number(99,"1025")/source.number(99,"520"),source.color(99,"1027",alpha));
    }
    // 80A9F583. The 246x108 override changes the bounds, never the 3px line weight.
    // The display instance owns the transition. Font, texture and curve data remain shared.
    public final class ItemFocus {
        private final NativeSubclassTransitions.Instance track=source.itemFocus.instance();
        private final int frame=source.itemFocus.index(767,0x4CA01DF8118B6659L);
        private final int highlight=source.itemFocus.index(767,0x7DBA8834A5FFCB46L);
        private boolean active;
        public void draw(GuiGraphics g,float x,float y,float width,float height,float alpha,boolean selected,boolean down){
            double time=System.nanoTime()/1_000_000d;
            if(active!=selected){active=selected;track.play(active?"2EAD1C4E":"88309C9F",time);}
            track.advance(time);
            float level=Math.clamp((track.value(highlight)-138f/255)/(1-138f/255),0,1);
            float weight=source.units(767,"1025");
            int base=source.color(767,"1027",1)&255;
            int grey=Math.round(base+(track.value(frame)*255-base)*level);
            if(level>0||down){
                float outset=(containerPitchX()-containerWidth()-source.units(759,"1027"))/2;
                float line=source.units(759,"1027");
                sprite(g,"white",x,y,width,height,channel(alpha*(down?.42f:.24f*level))<<24|0xffffff);
                outline(g,x-outset,y-outset,width+2*outset,height+2*outset,line,channel(alpha*(down?1:level))<<24|0xffffff);
            }
            outline(g,x,y,width,height,weight,channel(alpha)<<24|(down?0xffffff:grey*0x010101));
        }
    }
    /** 80A9F799 -> 80A9F72B. The width track and the two looping alpha tracks
     * share one display instance. Use the source's second palette for acquisition. */
    public record ActionStyle(NativeSubclassTransitions.Layout layout,int fillSlot,int backAlphaSlot,int fillAlphaSlot,
                              float width,float height,int base,int back,int fill) {
        static ActionStyle prepare(JsonObject data,NativeSubclassTransitions.Layout layout){
            if(!layout.hasEvent("5EC663C9")||!layout.hasEvent("F463098E"))
                throw new IllegalArgumentException("Incomplete vendor action tracks");
            float width=data.get("width").getAsFloat()*1080,height=data.get("height").getAsFloat()*1080;
            if(!(width>0&&height>0&&Float.isFinite(width+height)))
                throw new IllegalArgumentException("Invalid vendor action bounds");
            var colors=data.getAsJsonArray("palettes").get(1).getAsJsonArray();
            return new ActionStyle(layout,layout.index(5135,NativeSubclassTransitions.WIDTH),
                    layout.index(5134,NativeSubclassTransitions.ALPHA),layout.index(5135,NativeSubclassTransitions.ALPHA),
                    width,height,rgba(data.getAsJsonArray("backdrop"),data.get("opacity").getAsFloat()),
                    rgba(colors.get(0).getAsJsonArray(),1),rgba(colors.get(1).getAsJsonArray(),1));
        }
        private static int rgba(com.google.gson.JsonArray c,float opacity){
            return channel(c.get(3).getAsFloat()*opacity)<<24|channel(c.get(0).getAsFloat())<<16|
                    channel(c.get(1).getAsFloat())<<8|channel(c.get(2).getAsFloat());
        }
    }
    public static final class ActionProgress {
        private final ActionStyle style;
        private final NativeSubclassTransitions.Instance track;
        ActionProgress(ActionStyle style,double now){
            this.style=style;
            track=style.layout.instance();
            track.play("5EC663C9",now);
        }
        boolean finished(double now){track.advance(now);return !track.running();}
        float height(){return style.height;}
        // 80A9F799 imports both the character tooltip and its sibling
        // 80A9F72B action row. Keep one timeline per held interaction.
        static ActionProgress itemAction(){
            return new ActionProgress(SanctuaryUiAssets.widgets().actionStyle(),0);
        }
        boolean current(){return style==SanctuaryUiAssets.widgets().actionStyle();}
        void drawHeld(GuiGraphics graphics,float left,float top,float width,float fraction){
            // 5EC663C9 spans 1000 source units. The MC hold timer supplies
            // progress, so changing FPS cannot alter the commit time.
            track.advance(Math.clamp(fraction,0f,1f)*1000d);
            float scale=width/style.width;
            graphics.pose().pushPose();
            graphics.pose().translate(left,top,0);
            graphics.pose().scale(scale,scale,1);
            draw(graphics,0);
            graphics.pose().popPose();
        }
        private int tint(int color,int slot){
            return channel((color>>>24)/255f*track.value(slot))<<24|(color&0xffffff);
        }
        void draw(GuiGraphics g,float top){
            sprite(g,"white",0,top,style.width,style.height,style.base);
            sprite(g,"white",0,top,style.width,style.height,tint(style.back,style.backAlphaSlot));
            float width=track.value(style.fillSlot)*1080;
            if(width>0)sprite(g,"white",0,top,width,style.height,tint(style.fill,style.fillAlphaSlot));
        }
    }
    public void progress(GuiGraphics graphics,float x,float y,float size,float progress,float alpha) {
        float scale=size/source.units(99,"520");
        float left=source.units(102,"529/2/0")*scale,right=source.units(102,"529/2/2")*scale;
        float h=source.units(102,"521")*scale,w=size-left-right;
        float top=y+size-source.units(102,"529/2/3")*scale-h;
        sprite(graphics,"white",x+left,top,w,h,source.color(102,"1024",alpha));
        sprite(graphics,"white",x+left,top,w*Math.clamp(progress,0,1),h,source.color(102,"1025",alpha));
    }
    public void complete(GuiGraphics graphics,float x,float y,float size,float alpha) {
        float scale=size/source.units(99,"520");
        float w=source.units(136,"520")*scale,h=source.units(136,"521")*scale;
        sprite(graphics,"complete",x+size-source.units(136,"529/2/2")*scale-w,
                y+source.units(136,"529/2/1")*scale,w,h,source.color(136,"524",alpha));
    }
    public void locked(GuiGraphics graphics,float x,float y,float size,float alpha) {
        float scale=size/source.units(99,"520");
        float w=source.units(121,"520")*scale,h=source.units(121,"521")*scale;
        sprite(graphics,"lock",x+size-source.units(121,"529/2/2")*scale-w,
                y+source.units(121,"529/2/1")*scale,w,h,channel(alpha)<<24|0xffffff);
    }
    public static void sprite(GuiGraphics graphics,String key,float x,float y,float w,float h,int color) {
        blit(graphics,SanctuaryUiAssets.sprite("native/"+key),x,y,w,h,color);
    }
    static void blit(GuiGraphics graphics,net.minecraft.resources.ResourceLocation texture,float x,float y,float w,float h,int color) {
        if((color>>>24)==0)return;
        // blitSprite's POSITION_TEX path does not establish GUI blending.
        // The preceding framebuffer filter deliberately uses opaque writes.
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
        graphics.setColor((color>>16&255)/255f,(color>>8&255)/255f,(color&255)/255f,(color>>>24)/255f);
        graphics.pose().pushPose();graphics.pose().translate(x,y,0);graphics.pose().scale(w,h,1);
        graphics.blitSprite(texture,0,0,1,1);
        graphics.pose().popPose();graphics.setColor(1,1,1,1);
    }
    // CUI bitmap flags reverse UV axes. Negative model scale reverses face
    // winding and drops single-axis reflections while GUI culling is enabled.
    static void mirrored(GuiGraphics g,net.minecraft.resources.ResourceLocation id,float x,float y,float w,float h,
                         boolean flipX,boolean flipY,int color) {
        if((color>>>24)==0)return;
        g.flush();
        var image=NativeCharacterOptions.sprite(id);
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0,image.atlasLocation());
        var out=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
        NativeCharacterOptions.quad(out,g.pose().last().pose(),image,x,y,x+w,y+h,
                flipX?1:0,flipY?1:0,flipX?0:1,flipY?0:1,color);
        BufferUploader.drawWithShader(out.buildOrThrow());
    }
    static int channel(float value){return Math.clamp(Math.round(value*255),0,255);}
}
