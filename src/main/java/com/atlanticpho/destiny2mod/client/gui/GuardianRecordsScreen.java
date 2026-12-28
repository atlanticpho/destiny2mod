package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.menu.GuardianMenuData;
import com.atlanticpho.destiny2mod.menu.GuardianNamecards;
import com.atlanticpho.destiny2mod.client.ghost.GhostNativeAssets;
import com.atlanticpho.destiny2mod.client.ghost.GhostRenderer;
import com.atlanticpho.destiny2mod.ghost.GhostEntities;
import com.atlanticpho.destiny2mod.ghost.GhostEntity;
import com.mojang.blaze3d.platform.Lighting;
import org.joml.Vector3f;
import net.minecraft.advancements.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import java.util.*;

/** Actual progress/discovery, with overview cards and drill-down views. */
public final class GuardianRecordsScreen extends Screen implements ClientAdvancements.Listener,GuardianMenuSession.Owner {
    private final GuardianMenuSession session;private final int page;
    @Override public GuardianMenuSession session(){return session;}
    private GhostEntity recordsGhost;
    private final Map<ResourceLocation,AdvancementProgress> progress=new HashMap<>();
    private final LinkedHashSet<ResourceLocation> tracked=new LinkedHashSet<>();
    private EditBox search;private String query="";private int offset,category=-1,rootPage;
    private List<ItemStack> items=List.of();private List<AdvancementNode> advancements=List.of();
    private List<ResourceLocation> roots=List.of();private AdvancementNode selectedAdvance;private ItemStack selectedItem=ItemStack.EMPTY;
    private InspectTheme theme;
    final CatalogSources sources=new CatalogSources();
    private int sourceTicks;
    private boolean cardsOpen;
    private List<CardView> visibleCards=List.of();
    private String cardQuery;
    private NativeCharacterOptions.NavigationDefinition cardVersion;
    private CardView preview;
    private record CardView(GuardianNamecards.Card card,ResourceLocation icon,ResourceLocation banner,ResourceLocation roster){
        CardView(GuardianNamecards.Card card){
            this(card,asset(card,"icon"),asset(card,"banner"),asset(card,"roster"));
        }
        private static ResourceLocation asset(GuardianNamecards.Card c,String layer){
            return GuiRenderResources.gearSprite("namecards/"+c.id()+"/"+layer);
        }
    }
    private void showCards(){
        cardsOpen=true;category=-1;offset=0;preview=null;cardQuery=null;query="";selectedItem=ItemStack.EMPTY;
        if(search!=null){search.setValue("");search.setHint(InspectTheme.face("搜索名片",false));}
    }
    private record Hit(int x,int y,int w,int h,Runnable action,ItemStack item,List<Component> tooltip){}
    private final List<Hit> hits=new ArrayList<>();
    private static final String[] CATEGORIES={"武器","护甲","弹药","材料","工坊与设施","其他物品"};
    public GuardianRecordsScreen(GuardianMenuSession session,int page){super(Component.literal(GuardianMenuSession.title(page)));this.session=session;this.page=page;}
    @Override protected void init(){
        theme=new InspectTheme(width,height);session.widgets(this,b->addRenderableWidget(b));session.refresh();
        search=new InspectSearchBox(theme,421,57,195,17,Component.literal("搜索"));
        search.setMaxLength(80);search.setValue(query);search.setHint(InspectTheme.face(page==2?"搜索成就":cardsOpen?"搜索名片":"搜索物品",false));
        search.setResponder(v->{query=v;offset=0;selectedAdvance=null;selectedItem=ItemStack.EMPTY;});addRenderableWidget(search);
        if(page==2&&minecraft.getConnection()!=null)minecraft.getConnection().getAdvancements().setListener(this);
        if(page==3&&!cardsOpen)prepareCatalog();
    }
    private void prepareCatalog(){
        sources.refresh();
        if(items.isEmpty())items=BuiltInRegistries.ITEM.stream().filter(GuardianMenuData::catalogItem).map(ItemStack::new).sorted(Comparator.comparing(s->s.getHoverName().getString())).toList();
    }
    @Override public void removed(){recordsGhost=null;if(page==2&&minecraft.getConnection()!=null)minecraft.getConnection().getAdvancements().setListener(null);}
    @Override public void tick(){session.tick();if(page==3&&!selectedItem.isEmpty()&&++sourceTicks%100==0)sources.refresh();}
    @Override public boolean isPauseScreen(){return false;}
    @Override public void renderBackground(GuiGraphics g,int x,int y,float dt){}
    private List<String> discovered(){return session.data()==null?List.of():session.data().getList("Discovered",Tag.TAG_STRING).stream().map(Tag::getAsString).toList();}
    private String id(ItemStack s){return BuiltInRegistries.ITEM.getKey(s.getItem()).toString();}
    private AdvancementNode advancement(ResourceLocation id){
        for(var node:advancements)if(node.holder().id().equals(id))return node;
        return null;
    }
    private int itemCategory(ItemStack s){
        if(s.getItem() instanceof com.atlanticpho.destiny2mod.item.GunItem)return 0;
        if(s.getItem() instanceof com.atlanticpho.destiny2mod.armor.D2ArmorPiece)return 1;
        String key=id(s);if(key.contains("ammo"))return 2;
        if(s.getItem() instanceof net.minecraft.world.item.BlockItem)return 4;
        if(key.contains("core")||key.contains("prism")||key.contains("shard")||key.contains("material")||key.contains("module"))return 3;
        return 5;
    }
    private boolean matches(Component name){return name.getString().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT));}
    private void text(GuiGraphics g,String value,int x,int y,int max,int color){g.drawString(font,net.minecraft.locale.Language.getInstance().getVisualOrder(font.substrByWidth(InspectTheme.face(value,false),max)),x,y,color,false);}
    private void action(GuiGraphics g,String label,int x,int y,int w,int h,Runnable run){NativeCharacterOptions.control(g,x,y,w,h,false,false);text(g,label,x+5,y+5,w-10,InspectTheme.WHITE);hits.add(new Hit(x,y,w,h,run,ItemStack.EMPTY,List.of()));}
    private void bar(GuiGraphics g,int x,int y,int w,float value){g.fill(x,y,x+w,y+3,0xff424b55);g.fill(x,y,x+(int)(w*Math.clamp(value,0,1)),y+3,InspectTheme.GOLD);}
    private final List<NativeCharacterOptions.Card> cards=new ArrayList<>();
    private int cardIndex;
    private double frameTime;
    private void icon(GuiGraphics g,ItemStack item,int x,int y,int size){
        if(cardIndex==cards.size())cards.add(new NativeCharacterOptions.Card());
        cards.get(cardIndex++).draw(g,item,x,y,size,false,frameTime);
    }
    private void overview(){
        if(cardsOpen)prepareCatalog();
        cardsOpen=false;search.setHint(InspectTheme.face(page==2?"搜索成就":"搜索物品",false));category=-1;query="";search.setValue("");offset=0;selectedItem=ItemStack.EMPTY;selectedAdvance=null;}
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        NativeCharacterOptions.drawBackdrop(g,width,height);hits.clear();cardIndex=0;frameTime=System.nanoTime()*1e-6;theme.push(g);
        InspectTheme.heading(g,page==2?"成就进度":cardsOpen?"名片收藏":"物品图鉴",24,61,1.3f,330);
        if(page==2){refreshAdvancements();if(category<0&&query.isBlank())progressOverview(g);else progressList(g);}
        else if(cardsOpen)namecardList(g);
        else{
            action(g,"名片收藏",303,55,97,20,this::showCards);
            if(category<0&&query.isBlank())catalogOverview(g);else catalogList(g);
        }
        theme.pop(g);session.render(g,width,height);super.render(g,mx,my,dt);
        int x=(int)((mx-theme.ox)/theme.scale),y=(int)((my-theme.oy)/theme.scale);
        for(var hit:hits)if(x>=hit.x&&x<hit.x+hit.w&&y>=hit.y&&y<hit.y+hit.h){
            if(!hit.item.isEmpty())theme.weaponTooltip(g,hit.item,ItemStack.EMPTY,mx,my,width,height);
            else if(!hit.tooltip.isEmpty())g.renderComponentTooltip(font,hit.tooltip,mx,my);
        }
    }
    private void refreshAdvancements(){
        if(minecraft.getConnection()==null)return;
        advancements=minecraft.getConnection().getAdvancements().getTree().nodes().stream().filter(n->n.advancement().display().isPresent()).sorted(Comparator.comparing(n->n.holder().id().toString())).toList();
        roots=advancements.stream().map(n->n.root().holder().id()).distinct().toList();
        tracked.removeIf(id->advancement(id)==null);
        if(category>=roots.size())category=-1;
    }
    private boolean done(AdvancementNode n){var p=progress.get(n.holder().id());return p!=null&&p.isDone();}
    private float percent(AdvancementNode n){var p=progress.get(n.holder().id());return p==null?0:p.getPercent();}
    private String title(AdvancementNode n){return n.advancement().display().orElseThrow().getTitle().getString();}
    // This advancement thumbnail owns its idle clip independently of the character scene.
    private void drawRecordsGhost(GuiGraphics g,int x,int y,int size){
        var model=GhostNativeAssets.current();
        var level=minecraft.level;
        if(level==null||model==null)return;
        if(recordsGhost==null||recordsGhost.level()!=level)recordsGhost=new GhostEntity(GhostEntities.GHOST.get(),level);
        if(!(minecraft.getEntityRenderDispatcher().getRenderer(recordsGhost) instanceof GhostRenderer renderer))return;
        double seconds=(level.getGameTime()%10000L)/20.0;
        var pose=model.clips().get("idle").sample((float)seconds,true);
        var min=new Vector3f(Float.POSITIVE_INFINITY);
        var max=new Vector3f(Float.NEGATIVE_INFINITY);
        model.geometry().bounds(pose.transforms(),min,max);
        float scale=size/Math.max(.001f,Math.max(max.y-min.y,max.z-min.z));
        int eyelid=Math.round(model.eyes().get("idle").sample(seconds,true)*65535);
        g.flush();var stack=g.pose();stack.pushPose();
        try{
            stack.translate(x,y,180);stack.scale(scale,-scale,-scale);
            stack.translate(-(max.y+min.y)/2,-(max.z+min.z)/2,-(max.x+min.x)/2);
            Lighting.setupForEntityInInventory();
            var buffers=minecraft.renderBuffers().bufferSource();
            renderer.renderPose(model,pose,eyelid,stack,buffers,net.minecraft.client.renderer.LightTexture.FULL_BRIGHT);
            buffers.endBatch();
        }finally{stack.popPose();Lighting.setupFor3DItems();}
    }
    private void progressOverview(GuiGraphics g){
        theme.player(g,24,86,285,325,160,.3f);
        g.flush();com.mojang.blaze3d.systems.RenderSystem.clear(256,net.minecraft.client.Minecraft.ON_OSX);drawRecordsGhost(g,242,127,23);
        g.fillGradient(24,232,285,324,0x00202830,0xee18212b);long complete=advancements.stream().filter(this::done).count();
        InspectTheme.heading(g,"探索进度",34,247,1.8f,215);text(g,complete+" / "+advancements.size()+" 已完成",34,273,230,InspectTheme.WHITE);
        bar(g,34,292,240,advancements.isEmpty()?0:complete/(float)advancements.size());
        InspectTheme.section(g,"成就分类",307,84,309);int pages=Math.max(1,(roots.size()+5)/6);rootPage=Math.clamp(rootPage,0,pages-1);
        for(int i=rootPage*6;i<Math.min(roots.size(),rootPage*6+6);i++){
            var root=roots.get(i);var node=minecraft.getConnection().getAdvancements().getTree().get(root);var d=node.advancement().display();if(d.isEmpty())continue;
            int x=307+(i%6)%2*157,y=103+(i%6)/2*43,ci=i;NativeCharacterOptions.control(g,x,y,152,38,false,false);g.renderItem(d.get().getIcon(),x+7,y+9);
            int children=0,completeRoot=0;
            for(var child:advancements)if(child.root().holder().id().equals(root)){children++;if(done(child))completeRoot++;}
            text(g,title(node),x+29,y+6,118,InspectTheme.WHITE);text(g,completeRoot+" / "+children,x+29,y+21,118,InspectTheme.MUTED);
            hits.add(new Hit(x,y,152,38,()->{category=ci;offset=0;},ItemStack.EMPTY,List.of(d.get().getDescription())));
        }
        action(g,"‹",540,236,22,17,()->rootPage=Math.max(0,rootPage-1));text(g,(rootPage+1)+" / "+pages,570,241,35,InspectTheme.MUTED);action(g,"›",607,236,15,17,()->rootPage=Math.min(pages-1,rootPage+1));
        InspectTheme.section(g,"追踪目标  "+tracked.size()+" / 3",307,258,309);
        if(tracked.isEmpty())text(g,"",307,282,305,InspectTheme.MUTED);
        int row=0;for(var id:tracked){var n=advancement(id);if(n==null)continue;int y=279+row++*17;
            text(g,(done(n)?"✓ ":"")+title(n),312,y,233,InspectTheme.WHITE);text(g,Math.round(percent(n)*100)+"%",571,y,43,InspectTheme.GOLD);
            hits.add(new Hit(307,y-2,309,16,()->{category=roots.indexOf(n.root().holder().id());selectedAdvance=n;offset=0;},ItemStack.EMPTY,List.of()));}
    }
    private void progressList(GuiGraphics g){
        action(g,"‹ 进度总览",24,85,95,19,this::overview);
        var list=advancements.stream().filter(n->category<0||n.root().holder().id().equals(roots.get(category))).filter(n->matches(n.advancement().display().orElseThrow().getTitle())).toList();offset=Math.clamp(offset,0,Math.max(0,list.size()-7));
        for(int i=offset;i<Math.min(list.size(),offset+7);i++){var n=list.get(i);int y=111+(i-offset)*29;
            NativeCharacterOptions.control(g,24,y,298,26,false,n==selectedAdvance);g.renderItem(n.advancement().display().orElseThrow().getIcon(),29,y+4);
            text(g,title(n),51,y+4,220,InspectTheme.WHITE);text(g,done(n)?"完成":Math.round(percent(n)*100)+"%",282,y+4,37,InspectTheme.GOLD);bar(g,51,y+20,259,percent(n));hits.add(new Hit(24,y,298,26,()->selectedAdvance=n,ItemStack.EMPTY,List.of()));}
        if(list.isEmpty())text(g,"没有匹配的进度",24,119,285,InspectTheme.MUTED);
        if(selectedAdvance!=null&&!list.contains(selectedAdvance))selectedAdvance=null;
        if(selectedAdvance==null){return;}
        var n=selectedAdvance;InspectTheme.section(g,title(n),342,88,274);int y=112;
        for(var line:font.split(InspectTheme.face(n.advancement().display().orElseThrow().getDescription().getString(),false),270)){g.drawString(font,line,342,y,InspectTheme.WHITE,false);y+=12;if(y>205)break;}
        var p=progress.get(n.holder().id());int completed=0,total=0;if(p!=null){for(var ignored:p.getCompletedCriteria())completed++;total=completed;for(var ignored:p.getRemainingCriteria())total++;}
        // Client advancement definitions omit trigger criteria; use synchronized progress instead.
        text(g,total>0?"完成条件  "+completed+" / "+total:"条件尚未同步",342,222,270,InspectTheme.MUTED);text(g,"当前进度  "+Math.round(percent(n)*100)+"%",342,244,270,InspectTheme.GOLD);bar(g,342,261,270,percent(n));
        hits.add(new Hit(342,107,274,105,()->{},ItemStack.EMPTY,List.of(n.advancement().display().orElseThrow().getDescription())));
        boolean followed=tracked.contains(n.holder().id());action(g,followed?"取消追踪":tracked.size()<3?"追踪目标":"追踪已满（3 个）",342,280,164,22,()->{if(!tracked.remove(n.holder().id())&&tracked.size()<3)tracked.add(n.holder().id());});
    }
    private void turnCards(int direction){
        int start=(offset+direction)*6;
        if(start>=0&&start<visibleCards.size()&&direction!=0){
            offset+=direction;preview=visibleCards.get(start);
        }
    }
    private void namecardList(GuiGraphics g){
        var state=GuardianMenuSession.namecards();
        var version=GuiRenderResources.characterOptions().navigation();
        if(cardVersion!=version||!query.equals(cardQuery)){
            cardVersion=version;cardQuery=query;
            var term=query.trim().toLowerCase(Locale.ROOT);
            visibleCards=GuardianNamecards.CARDS.stream().filter(c->term.isEmpty()||
                    (c.title()+" "+c.english()+" "+c.description()+" "+c.group()).toLowerCase(Locale.ROOT).contains(term))
                    .map(CardView::new).toList();
            String current=preview==null?state.equipped():preview.card.id();
            preview=visibleCards.stream().filter(v->v.card.id().equals(current)).findFirst()
                    .orElse(visibleCards.isEmpty()?null:visibleCards.getFirst());
            if(preview!=null)offset=visibleCards.indexOf(preview)/6;
        }
        action(g,"‹ 收藏总览",24,85,95,19,this::overview);
        text(g,"已收藏  "+state.unlocked().size()+" / "+GuardianNamecards.CARDS.size(),136,90,145,InspectTheme.MUTED);
        if(preview==null){text(g,"没有匹配的名片",24,117,240,InspectTheme.MUTED);return;}
        int pages=(visibleCards.size()+5)/6;
        offset=Math.clamp(offset,0,pages-1);
        for(int i=6*offset;i<Math.min(6*offset+6,visibleCards.size());i++){
            var row=visibleCards.get(i);var c=row.card;
            boolean known=state.unlocked().contains(c.id());
            int y=111+(i%6)*32;
            NativeCharacterOptions.control(g,24,y,235,29,false,row==preview);
            if(row.icon!=null)g.blitSprite(row.icon,27,y+3,23,23);
            text(g,c.title(),57,y+8,133,known?InspectTheme.WHITE:InspectTheme.MUTED);
            text(g,state.equipped().equals(c.id())?"装备中":known?"已获得":"未解锁",195,y+8,60,known?InspectTheme.GOLD:InspectTheme.MUTED);
            hits.add(new Hit(24,y,235,29,()->preview=row,ItemStack.EMPTY,List.of()));
        }
        if(offset>0)action(g,"‹",24,307,24,18,()->turnCards(-1));
        text(g,(offset+1)+" / "+pages,113,311,74,InspectTheme.MUTED);
        if(offset+1<pages)action(g,"›",235,307,24,18,()->turnCards(1));
        var c=preview.card;
        InspectTheme.section(g,c.group()+"  ·  "+c.title(),282,88,334);
        if(preview.banner!=null)NativeCharacterOptions.banner(g,preview.banner,282,112,334,25);
        if(preview.roster!=null)g.blitSprite(preview.roster,282,148,262,53);
        if(preview.icon!=null)g.blitSprite(preview.icon,561,148,53,53);
        if(preview.banner==null||preview.roster==null||preview.icon==null)
            text(g,"名片图像未安装",282,206,334,InspectTheme.MUTED);
        text(g,c.description(),282,224,334,InspectTheme.WHITE);
        int y=241;
        for(var line:font.split(InspectTheme.face(c.detail(),false),327)){
            g.drawString(font,line,282,y,InspectTheme.MUTED,false);y+=12;
        }
        if(!state.unlocked().contains(c.id()))text(g,"尚未解锁",282,296,334,InspectTheme.MUTED);
        else if(state.equipped().equals(c.id()))text(g,"当前装备",282,296,334,InspectTheme.GOLD);
    }

    private void catalogOverview(GuiGraphics g){
        var found=new HashMap<String,ItemStack>();
        for(var item:items)found.put(id(item),item);
        var recent=new ArrayList<ItemStack>();
        for(var key:discovered()){
            var item=found.remove(key);
            if(item!=null){if(recent.size()==12)recent.removeLast();recent.addFirst(item);}
        }
        long count=items.size()-found.size();InspectTheme.section(g,session.data()==null?"收藏同步中…":"物品  —  "+count+" / "+items.size(),24,84,351);
        int[] totals=new int[CATEGORIES.length],known=new int[CATEGORIES.length];
        var first=new ItemStack[CATEGORIES.length];
        for(var item:items){
            int kind=itemCategory(item);
            if(totals[kind]++==0)first[kind]=item;
            if(!found.containsKey(id(item)))known[kind]++;
        }
        for(int c=0;c<CATEGORIES.length;c++){int kind=c,x=24+c%3*119,y=106+c/3*106;
            NativeCharacterOptions.control(g,x,y,113,99,false,false);if(first[c]!=null)icon(g,first[c],x+38,y+13,35);
            text(g,CATEGORIES[c],x+10,y+61,96,InspectTheme.WHITE);text(g,known[c]+" / "+totals[c],x+10,y+79,96,InspectTheme.MUTED);hits.add(new Hit(x,y,113,99,()->{category=kind;offset=0;},ItemStack.EMPTY,List.of()));}
        InspectTheme.section(g,"最新发现",397,84,219);
        for(int i=0;i<recent.size();i++){var item=recent.get(i);int x=397+i%4*55,y=105+i/4*55;icon(g,item,x,y,49);hits.add(new Hit(x,y,49,49,()->{category=itemCategory(item);selectedItem=item;offset=0;},item,List.of()));}
        if(recent.isEmpty())text(g,session.data()==null?"发现记录同步中…":"获得物品后会记录在这里",397,112,219,InspectTheme.MUTED);
        
    }
    private void catalogList(GuiGraphics g){
        action(g,"‹ 收藏总览",24,85,95,19,this::overview);var list=items.stream().filter(s->category<0||itemCategory(s)==category).filter(s->matches(s.getHoverName())).toList();int pages=Math.max(1,(list.size()+23)/24);offset=Math.clamp(offset,0,pages-1);
        var found=discovered();for(int i=offset*24;i<Math.min(list.size(),offset*24+24);i++){var item=list.get(i);int x=24+(i%24)%6*48,y=114+(i%24)/6*48;icon(g,item,x,y,42);if(!found.contains(id(item)))g.fill(x,y,x+42,y+42,0x77313a45);hits.add(new Hit(x,y,42,42,()->selectedItem=item,item,List.of()));}
        action(g,"‹",24,310,26,18,()->offset=Math.max(0,offset-1));text(g,(offset+1)+" / "+pages,64,316,95,InspectTheme.MUTED);action(g,"›",282,310,26,18,()->offset=Math.min(pages-1,offset+1));
        if(list.isEmpty())text(g,"没有匹配物品",24,118,282,InspectTheme.MUTED);if(selectedItem.isEmpty()){return;}
        InspectTheme.section(g,selectedItem.getHoverName().getString(),340,85,276);icon(g,selectedItem,340,107,47);text(g,found.contains(id(selectedItem))?"已发现":"尚未发现",397,113,210,InspectTheme.GOLD);text(g,CATEGORIES[itemCategory(selectedItem)],397,135,210,InspectTheme.MUTED);
        sources.select(selectedItem);
        InspectTheme.section(g,"获取来源",340,171,276);
        if(sources.total()<0)text(g,"加载中…",340,195,270,InspectTheme.MUTED);
        else if(sources.total()==0)text(g,"暂无已知来源",340,195,270,InspectTheme.MUTED);
        for(int i=0;i<sources.rows().size();i++){
            var row=sources.rows().get(i);int y=191+i*36;
            NativeCharacterOptions.control(g,340,y,276,32,false,false);text(g,row.title(),346,y+3,262,InspectTheme.WHITE);
            text(g,row.detail(),346,y+17,262,InspectTheme.MUTED);
            hits.add(new Hit(340,y,276,32,()->{},ItemStack.EMPTY,CatalogSources.tooltip(row)));
        }
        if(sources.total()>=0&&sources.pages()>1){
            if(sources.page()>0)action(g,"‹",340,308,24,18,()->sources.turn(-1));
            text(g,(sources.page()+1)+" / "+sources.pages(),382,314,180,InspectTheme.MUTED);
            if(sources.page()+1<sources.pages())action(g,"›",592,308,24,18,()->sources.turn(1));
        }
        hits.add(new Hit(340,107,47,47,()->{},selectedItem,List.of()));
    }
    @Override public boolean mouseClicked(double mx,double my,int button){if(super.mouseClicked(mx,my,button))return true;int x=(int)((mx-theme.ox)/theme.scale),y=(int)((my-theme.oy)/theme.scale);if(button==0)for(var hit:hits)if(x>=hit.x&&x<hit.x+hit.w&&y>=hit.y&&y<hit.y+hit.h){hit.action.run();return true;}return false;}
    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){if(page==3&&!selectedItem.isEmpty()&&x>=theme.ox+340*theme.scale&&y>=theme.oy+171*theme.scale){sources.turn(-(int)Math.signum(dy));return true;}if(cardsOpen)turnCards(-(int)Math.signum(dy));else if(category>=0||!query.isBlank())offset=Math.max(0,offset-(int)Math.signum(dy));return true;}
    @Override public boolean keyPressed(int key,int scan,int mods){if(search.isFocused()&&!com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys.matches(com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys.BACK,key,scan))return super.keyPressed(key,scan,mods);if(com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys.matches(com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys.BACK,key,scan)&&(cardsOpen||category>=0||!query.isBlank())){overview();return true;}return session.key(key,scan,mods)||super.keyPressed(key,scan,mods);}
    public void onUpdateAdvancementProgress(AdvancementNode n,AdvancementProgress p){progress.put(n.holder().id(),p);}
    public void onSelectedTabChanged(AdvancementHolder h){}
    public void onAddAdvancementRoot(AdvancementNode n){}
    public void onRemoveAdvancementRoot(AdvancementNode n){progress.remove(n.holder().id());}
    public void onAddAdvancementTask(AdvancementNode n){}
    public void onRemoveAdvancementTask(AdvancementNode n){progress.remove(n.holder().id());}
    public void onAdvancementsCleared(){progress.clear();}
}
