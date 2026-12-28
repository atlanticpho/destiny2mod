package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.client.GuardianSkillIcons;
import com.atlanticpho.destiny2mod.client.sanctuary.SanctuaryUiAssets;
import com.atlanticpho.destiny2mod.client.sanctuary.SanctuaryUiAssets.FocusGroup;
import com.atlanticpho.destiny2mod.client.sanctuary.SanctuaryUiAssets.FocusRoute;
import com.atlanticpho.destiny2mod.client.sanctuary.SanctuaryVendorClient;
import com.atlanticpho.destiny2mod.client.sanctuary.SanctuaryVendorInteraction;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.sanctuary.SanctuaryVendorPacket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Server task data in the source vendor category/item layout over the world camera.
 * Task content, wallet visibility and non-Light lessons remain explicit MC adapters. */
public final class SanctuaryVendorScreen extends Screen {
    private record Objective(String text, int progress, int target) {}
    // N07 is the cover for a collection. Individual rows always show their own item.
    private static final String GIFT = "reward_vanilla_materials";
    private static final int DETAIL_ACTION_Y = 338;
    private record Reward(String text, String sprite, ItemStack itemIcon, int tier) {
        static Reward read(CompoundTag row) {
            String id=row.getString("Item");
            String text=row.getString("Text");
            if(id.isEmpty())return new Reward(text,row.getString("Icon"),ItemStack.EMPTY,0);
            var key=ResourceLocation.tryParse(id);
            var item=key==null?null:net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(key).orElse(null);
            if(item==null)return new Reward(text,"",ItemStack.EMPTY,0);
            String label=item.getDescription().getString()+" ×"+row.getInt("Count");
            if(row.getInt("Tier")>0)label+="（阶级 "+row.getInt("Tier")+"）";
            return new Reward(label,"",item.getDefaultInstance(),row.getInt("Tier"));
        }
    }
    private record Entry(String id, String definition, String vendor, String title, String description, String kind,
                         String icon, String status, String reason, List<Objective> objectives, List<Reward> rewards,
                         boolean accept, boolean claim, boolean submit, boolean inspect, boolean abandon,
                         boolean learn, int price, int engramCost, long inventoryHash, String element, String guardianClass) {
        boolean offer(){return kind.equals("focus")||kind.equals("decode");}
        boolean rewardOffer() { return kind.equals("rank_preview") || kind.equals("reward") || kind.equals("focus"); }
        boolean singleReward() { return rewardOffer() && rewards.size()==1; }
        static Entry read(CompoundTag tag) {
            var objectives = new ArrayList<Objective>();
            for (var value : tag.getList("Objectives", Tag.TAG_COMPOUND)) {
                var row = (CompoundTag) value;
                objectives.add(new Objective(row.getString("Text"), row.getInt("Progress"), row.getInt("Target")));
            }
            var rewards = new ArrayList<Reward>();
            for (var value : tag.getList("Rewards", Tag.TAG_COMPOUND)) {
                rewards.add(Reward.read((CompoundTag)value));
            }
            return new Entry(tag.getString("Id"), tag.getString("Definition"), tag.getString("Vendor"), tag.getString("Title"),
                    tag.getString("Description"), tag.getString("Kind"), tag.getString("Icon"), tag.getString("Status"),
                    tag.getString("UnavailableReason"), List.copyOf(objectives), List.copyOf(rewards),
                    tag.getBoolean("CanAccept"), tag.getBoolean("CanClaim"), tag.getBoolean("CanSubmit"),
                    tag.getBoolean("CanInspect"), tag.getBoolean("CanAbandon"), tag.getBoolean("CanLearn"),
                    tag.getInt("Price"), tag.getInt("EngramCost"), tag.getLong("InventoryHash"), tag.getString("Element"), tag.getString("GuardianClass"));
        }
        float progress() {
            int total = 0, done = 0;
            for (var objective : objectives) { total += objective.target; done += Math.min(objective.target, objective.progress); }
            return total == 0 ? 0 : Math.clamp(done / (float) total, 0, 1);
        }
    }
    private final int npcId;
    private CompoundTag state;
    private InspectTheme theme;
    private NativeVendorWidgets.Definition uiVersion;
    private NativeVendorWidgets nativeWidgets;
    private NativeQuestJournal.Display journalDisplay;
    private NativeVendorPager nativePager;
    private NativeVendorFooter nativeFooter;
    private List<Entry> entries = List.of();
    private final Map<String, Integer> pages = new HashMap<>();
    private Entry selection;
    private String category = "skill", element = "arc", guardianClass = "titan", notice = "";
    private int detailScroll;
    private boolean closing;
    private Entry hovered;
    private record Heading(String label,float y) {}
    private final List<Heading> headings=new ArrayList<>();
    private float catalogueScroll,catalogueHeight;
    private float builtCatalogueY;
    private int catalogueOffset;
    private int learningDepth;
    private GuardianSkillIcons.Tooltip navigationHover;
    private NativeVendorLearningTooltip nativeLearningTooltip;
    private int selectedAnchorX,selectedAnchorY;
    private record DetailText(net.minecraft.util.FormattedCharSequence text,int node,float x,float y,int color) {}
    private record DetailReward(Reward reward,float y) {}
    private final List<DetailText> detailTexts=new ArrayList<>();
    private final List<DetailReward> detailRewards=new ArrayList<>();
    private float detailHeight;

    public SanctuaryVendorScreen(int entityId, CompoundTag data) {
        super(Component.literal(data.getBoolean("Journal") ? "任务日志" : "圣城商人"));
        npcId = entityId;
        state = data;
        readEntries();
        var player = Minecraft.getInstance().player;
        if (player != null) guardianClass = player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()).name().toLowerCase(Locale.ROOT);
    }
    public int entityId() { return npcId; }
    public boolean matchesIdentity(CompoundTag data) {
        return journal() ? data.getBoolean("Journal") : data.hasUUID("EntityUUID") && state.hasUUID("EntityUUID")
                && data.getUUID("EntityUUID").equals(state.getUUID("EntityUUID"))
                && data.getString("Vendor").equals(vendor());
    }
    public void replacedByServer() { closing = true; }
    private boolean journal() { return state.getBoolean("Journal"); }
    private boolean learning() { return state.getBoolean("Learning"); }
    private String vendor() { return state.getString("Vendor"); }
    private Entry selected(){return selection;}
    private void readEntries() {
        entries = state.getList("Entries", Tag.TAG_COMPOUND).stream().map(value -> Entry.read((CompoundTag) value)).toList();
        focusDirty=true;
        notice=state.getString("Notice");
        if(selection!=null){
            String id=selection.id;selection=null;
            for(var entry:entries)if(entry.id.equals(id)){selection=entry;break;}
        }
    }
    public void receive(CompoundTag data) { state = data; readEntries(); if (theme != null) rebuild(); }
    @Override protected void init() {
        NativeGuiBackdrop.prepare();
        bindResources();
        theme = new InspectTheme(width, height); rebuild();
        if (!journal() && (!state.hasUUID("EntityUUID")
                || !SanctuaryVendorInteraction.open(this, vendor(), state.getUUID("EntityUUID")))) onClose();
    }
    @Override public boolean isPauseScreen() { return false; }
    @Override public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {}

    private void bindResources() {
        if(uiVersion==SanctuaryUiAssets.widgets())return;
        uiVersion=SanctuaryUiAssets.widgets();
        nativeWidgets=new NativeVendorWidgets(uiVersion);
        if(route!=null)startFocusHeader();
        nativeWidgets.bindHeader(vendor());
        if(journal())journalDisplay=SanctuaryUiAssets.journal().new Display();
        vendorPager=nativeWidgets.pager();focusPager=nativeWidgets.pager();focusDirty=true;
        offerTips.clear();
        nativeFooter=new NativeVendorFooter(SanctuaryUiAssets.footer());
        nativeLearningTooltip=new NativeVendorLearningTooltip(SanctuaryUiAssets.learningTooltip());
    }
    private void rebuild() {
        bindResources();
        cancelPress();
        var catalog=SanctuaryUiAssets.focusGroups(vendor());
        if(focusDirty)refreshFocus(catalog);
        nativePager=route!=null?focusPager:vendorPager;
        nativeFooter.refreshBindings();
        nativeWidgets.walletAmounts(state.getInt("Glimmer"),state.getInt("Dust"),!learning());
        nativeWidgets.pendingRewards(state.getInt("PendingRankItems"));
        nativeWidgets.detailSelected(selected()!=null&&!learning());
        nativeWidgets.advance();builtCatalogueY=nativeWidgets.catalogueY();catalogueOffset=0;
        clearWidgets();
        headings.clear();
        if (selected() != null) {
            var entry = selected();
            if(learning()) {
                learningWidgets();
                button("返回",382,338,60,17,true,this::dismissLesson);
                button(entry.status.equals("learned")?"已学习":"学习 · "+entry.price+" 微光",450,338,166,17,
                        entry.learn&&state.getInt("Glimmer")>=entry.price,()->action(entry,"learn"));
                return;
            }
            prepareDetail(entry);
            button("返回",382,DETAIL_ACTION_Y,60,17,true,()->{selection=null;detailScroll=0;rebuild();});
            {
                String operation = entry.claim ? "claim" : entry.submit ? "submit" : entry.inspect ? "inspect" : "accept";
                String label = entry.claim ? "领取奖励" : entry.submit ? "交付物资" : entry.inspect ? "验收附近设施"
                        : entry.accept ? "接取任务" : entry.status.equals("active") ? "正在进行" : "暂不可接取";
                boolean remoteAllowed = !journal() || operation.equals("inspect");
                if (journal() && entry.status.equals("complete")) label = "前往 NPC 领取奖励";
                else if (journal() && !remoteAllowed && (entry.claim || entry.submit || entry.accept)) label = "前往 NPC 办理";
                boolean enabled = remoteAllowed && (entry.claim || entry.submit || entry.inspect || entry.accept);
                if(entry.kind.equals("rank_preview"))label=entry.status.equals("complete")?"已解锁":"升级时发放";
                button(label, 450, DETAIL_ACTION_Y, 166, 17, enabled, () -> action(entry, operation));
                if (entry.abandon) button("放弃任务", 290, DETAIL_ACTION_Y, 80, 17, true, () -> action(entry, "abandon"));
            }
            return;
        }
        if(nativeFooterVisible()) {
            addRenderableWidget(new FooterAction(false));if(!preview())addRenderableWidget(new FooterAction(true));
        }else if(!journal())button("关闭", 574, 338, 48, 17, true, this::onClose);
        if (journal()) journalWidgets();
        else if (learning()) learningWidgets();
        else if (route!=null) focusInventory();
        else {
            catalogueHeight=0;
            record Group(String kind,String label,FocusGroup focus,int count) {}
            var groups=new ArrayList<Group>();
            for(var group:new String[][]{{"rank_preview","声望奖励"},{"focus",""},{"weekly","周常任务"},{"daily","悬赏任务"},{"activity","委托与考核"}}){
                if(group[0].equals("focus")){
                    for(var section:availableGroups)groups.add(new Group("focus",section.label(),section,section.routes().size()));
                    continue;
                }
                int count=0;for(var entry:entries)if(entry.kind.equals(group[0]))count++;
                if(group[0].equals("rank_preview")&&decode!=null)count++;
                if(count>0)groups.add(new Group(group[0],group[1],null,count));
            }
            nativePager.categories(groups.stream().map(Group::count).toList());
            catalogueScroll=0;
            for(int i=nativePager.start();i<nativePager.end(groups.size());i++){
                var row=groups.get(i);
                if(row.focus==null)group(row.kind,row.label,row.count);
                else {
                    float top=beginContainerGroup(row.label,row.count);
                    for(int index=0;index<row.count;index++){
                        var target=row.focus.routes().get(index);
                        int x=Math.round(nativeWidgets.catalogueX()+index%nativeWidgets.containerColumns()*nativeWidgets.containerPitchX());
                        int y=Math.round(top+index/nativeWidgets.containerColumns()*nativeWidgets.containerPitchY());
                        addRenderableWidget(new NavigationCard(target.page().title(),SanctuaryUiAssets.sprite("native/"+target.page().icon()),
                                x,y,Math.round(nativeWidgets.containerWidth()),Math.round(nativeWidgets.containerHeight()),()->focusPage(target),target));
                    }
                }
            }
            nativePager.contentHeight(catalogueHeight);
            if(nativePager.count()>1){addRenderableWidget(new PageArrow(-1));addRenderableWidget(new PageArrow(1));}
            // Some vendors have no interactive rank header. Keep their queue accessible.
            if(!preview()&&state.getInt("PendingRankItems")>0&&(!nativeWidgets.rankHeaderVisible()||!nativeWidgets.hasRankRewardImage(vendor())))
                button("领取升级奖励",382,DETAIL_ACTION_Y,100,17,true,this::claimEngram);
            if(!preview()&&state.getInt("PendingRankBonuses")>0)
                button("领取额外奖励",482,DETAIL_ACTION_Y,92,17,true,()->send(vendor(),"rank_bonus","claim"));
            if (!state.getBoolean("PermanentReputation") && state.getInt("Rank") >= 16) button("重置声望", 534, 101, 78, 17, true,
                    () -> send(vendor(), "", "reset"));
        }
    }
    private void group(String kind,String label,int count) {
        float first=beginGroup(label,count);
        int index=0;
        if(kind.equals("rank_preview")&&decode!=null)catalogueCard(decode,index++,first);
        for(var entry:entries)if(entry.kind.equals(kind))catalogueCard(entry,index++,first);
    }
    private float beginGroup(String label,int count) {
        float y=nativeWidgets.catalogueY()+catalogueHeight-catalogueScroll;
        headings.add(new Heading(label,y));catalogueHeight+=nativeWidgets.groupHeight(count);
        return y+nativeWidgets.categoryHeader();
    }
    private int itemX(int index){return Math.round(nativeWidgets.catalogueX()+index%nativeWidgets.columns()*nativeWidgets.itemPitch());}
    private int itemY(int index,float y){return Math.round(y+index/nativeWidgets.columns()*nativeWidgets.itemPitch());}
    private void catalogueCard(Entry entry,int index,float y) {
        card(entry,itemX(index),itemY(index,y),Math.round(nativeWidgets.itemSize()));
    }
    private void navigate(String label,ResourceLocation sprite,int index,float y,Runnable action) {
        int columns=preview()?previewLayout().columns():nativeWidgets.containerColumns();
        int x=Math.round((preview()?previewLayout().x():nativeWidgets.catalogueX())+index%columns*nativeWidgets.containerPitchX());
        int yy=Math.round(y+index/columns*nativeWidgets.containerPitchY());
        addRenderableWidget(new NavigationCard(label,sprite,x,yy,Math.round(nativeWidgets.containerWidth()),Math.round(nativeWidgets.containerHeight()),action,null));
    }
    private float beginContainerGroup(String label,int count) {
        float y=nativeWidgets.catalogueY()+catalogueHeight-catalogueScroll;
        headings.add(new Heading(label,y));catalogueHeight+=nativeWidgets.containerGroupHeight(count);
        return y+nativeWidgets.categoryHeader();
    }
    // A preview vendor owns a separate inventory. Its cards never enter the task detail host.
    private List<FocusGroup> availableGroups=List.of();
    private final Map<Long,List<Entry>> offersByRoute=new HashMap<>();
    private boolean focusDirty;

    // Rebuild only when a server snapshot or the client route definitions change.
    // A known icon, label or preview vendor cannot make merchandise available.
    private void refreshFocus(List<FocusGroup> catalog){
        focusDirty=false;
        offersByRoute.clear();
        offerTips.clear();
        nativeLearningTooltip.hide();
        decode=null;
        var groups=new ArrayList<FocusGroup>();
        var previous=route;
        route=null;
        if(!journal()&&!learning())for(var group:catalog){
            var visible=new ArrayList<FocusRoute>();
            for(var target:group.routes()){
                var items=new ArrayList<Entry>();
                Entry random=null;
                for(var value:state.getList(target.inventory(),Tag.TAG_COMPOUND)){
                    var offer=Entry.read((CompoundTag)value);
                    if(!offer.vendor.equals(vendor())||offer.id.isBlank()||(!offer.accept&&!offer.claim))continue;
                    if(offer.kind.equals("decode")){random=offer;continue;}
                    if(offer.kind.equals("focus")&&offer.singleReward()&&!offer.rewards.getFirst().itemIcon.isEmpty())items.add(offer);
                }
                if(items.isEmpty())continue;
                visible.add(target);
                offersByRoute.put(target.entry(),List.copyOf(items));
                if(random!=null&&nativeWidgets.hasRankRewardImage(vendor()))decode=random;
                if(previous!=null&&previous.entry()==target.entry()){
                    route=target;
                    if(items.getFirst().claim)focusPager=nativeWidgets.pager();
                }
            }
            if(!visible.isEmpty())groups.add(new FocusGroup(group.label(),List.copyOf(visible)));
        }
        availableGroups=List.copyOf(groups);
        if(previous!=null&&route==null){
            focusHeader=null;
            catalogueScroll=0;
            notice="";
            focusPager=nativeWidgets.pager();
        }
    }
    private NativeVendorPager vendorPager,focusPager;
    private FocusRoute route;
    private NativeSubclassTransitions.Instance focusHeader;
    private int headerSlot,descriptionSlot;
    private void startFocusHeader(){
        var layout=uiVersion.focusHeader();
        headerSlot=layout.index(4197,NativeSubclassTransitions.ALPHA);
        descriptionSlot=layout.index(4221,NativeSubclassTransitions.ALPHA);
        focusHeader=layout.instance();
        focusHeader.play("B5FE16A5",System.nanoTime()/1_000_000d);
    }
    private Entry decode;
    private final Map<String,GuardianSkillIcons.Tooltip> offerTips=new HashMap<>();
    private void focusPage(FocusRoute next){
        route=next;
        catalogueScroll=0;
        selection=null;
        notice="";
        nativeLearningTooltip.hide();
        if(next!=null){
            focusPager=nativeWidgets.pager();
            startFocusHeader();
        }else focusHeader=null;
        rebuild();
    }
    private static int slotOrder(Entry e){
        if(e.rewards.isEmpty()||!(e.rewards.getFirst().itemIcon.getItem() instanceof com.atlanticpho.destiny2mod.armor.D2ArmorPiece armor))return 5;
        return switch(armor.armorSlot()){
            case HEAD->0;case GAUNTLET->1;case CHEST->2;case LEGS->3;case CLASS_ITEM->4;
        };
    }
    private void focusInventory(){
        previewPage=route.page();
        var layout=previewLayout();
        record Row(String label,List<Entry> offers){}
        var rows=new ArrayList<Row>();
        var sets=new java.util.LinkedHashMap<String,List<Entry>>();
        for(var e:offersByRoute.get(route.entry())){
            String label=e.claim?"待领取奖励":com.atlanticpho.destiny2mod.armor.ArmorCatalog.label(e.definition);
            if(e.definition.equals("techsec")||e.definition.startsWith("techsec_"))label="科技安保套装";
            sets.computeIfAbsent(label,k->new ArrayList<>()).add(e);
        }
        // Keep native set order for matching rows and retain extra datapack offers.
        var order=new java.util.LinkedHashSet<String>();
        order.add("待领取奖励");
        for(var label:previewPage.labels())order.add(label.equals("科技安全套装")?"科技安保套装":label);
        order.addAll(sets.keySet());
        for(var label:order){
            var items=sets.get(label);
            if(items==null)continue;
            items.sort(java.util.Comparator.comparingInt(SanctuaryVendorScreen::slotOrder));
            for(int i=0;i<items.size();i+=layout.columns())
                rows.add(new Row(label,items.subList(i,Math.min(items.size(),i+layout.columns()))));
        }
        nativePager.preview(layout,rows.size());
        float y=layout.top();
        for(int i=nativePager.start();i<nativePager.end(rows.size());i++){
            var row=rows.get(i);
            headings.add(new Heading(row.label,y));
            y+=nativeWidgets.categoryHeader();
            int size=Math.round(nativeWidgets.itemSize());
            for(int n=0;n<row.offers.size();n++)
                card(row.offers.get(n),Math.round(layout.x()+n*nativeWidgets.itemPitch()),Math.round(y),size);
            y+=nativeWidgets.itemPitch()+layout.groupGap();
        }
        nativePager.contentHeight(y-layout.top());
        if(nativePager.count()>1){addRenderableWidget(new PageArrow(-1));addRenderableWidget(new PageArrow(1));}
    }
    private void claimEngram(){
        if(!preview()&&!journal()&&state.getInt("PendingRankItems")>0)send(vendor(),"rank_rewards","claim");
    }
    private void activate(Entry entry,int x,int y){
        if(entry.offer()){
            // Paid actions are dispatched only by the completed hold, never Button.onPress.
            if(entry.claim)action(entry,"focus");
            return;
        }
        selection=entry;selectedAnchorX=x;selectedAnchorY=y;detailScroll=0;rebuild();
    }
    private boolean affordable(Entry entry){
        return entry.claim||(entry.price<=state.getInt("Glimmer")&&entry.engramCost<=state.getInt("PendingRankItems"));
    }
    private static GuardianSkillIcons.Tooltip offerTip(String name,String type,String description){
        if(description.isBlank())return new GuardianSkillIcons.Tooltip(name,type,"","",List.of(),null,0);
        var run=new GuardianSkillIcons.TooltipRun(description,-1,null);
        var section=new GuardianSkillIcons.TooltipSection("description","",description,List.of(run),null);
        return new GuardianSkillIcons.Tooltip(name,type,"",description,List.of(section),null,0);
    }
    private void offerTooltip(GuiGraphics graphics,Entry e,int mx,int my){
        boolean navigation=e==null;
        int price=navigation?0:e.price;
        var tip=navigation?navigationHover:offerTips.computeIfAbsent(e.id,k->{
            var reward=e.rewards.isEmpty()?null:e.rewards.getFirst();
            String name=reward==null||reward.itemIcon.isEmpty()?e.title:reward.itemIcon.getItem().getDescription().getString();
            String type=e.claim?"待领取奖励":e.kind.equals("decode")?"先锋记忆水晶":"护甲";
            if(reward!=null&&reward.tier>0)type+=" · 阶级 "+reward.tier;
            String cost=e.engramCost>0?"光球 "+state.getInt("PendingRankItems")+" / "+e.engramCost:"";
            return offerTip(name,type,cost);
        });
        theme.push(graphics);
        // Render the native plate above item models and their decoration frames.
        graphics.pose().translate(0,0,400);
        nativeLearningTooltip.render(graphics,theme,width,height,mx,my,tip,price,state.getInt("Glimmer"),price==0,true,
                held instanceof Card card&&card.entry==e?progress:null);
        theme.pop(graphics);
    }

    private NativeIkoraNavigation.Page previewPage;
    private boolean preview(){return route!=null||(learning()&&learningDepth>0);}
    private NativeIkoraNavigation.Preview previewLayout(){return SanctuaryUiAssets.ikora().preview();}
    private void dismissLesson(){selection=null;notice="";nativeLearningTooltip.hide();detailScroll=0;rebuild();}
    private void learningBack(){learningDepth--;catalogueScroll=0;dismissLesson();}
    private void chooseElement(String value){element=value;learningDepth=1;catalogueScroll=0;dismissLesson();}
    private void chooseCategory(String value){category=value;learningDepth=2;catalogueScroll=0;dismissLesson();}
    private void learningWidgets() {
        catalogueHeight=0;
        var nav=SanctuaryUiAssets.ikora();
        if(learningDepth==0) {
            var branches=nav.branches().stream().filter(b->b.guardianClass().equals(guardianClass)).toList();
            float y=beginContainerGroup(nav.rootLabel(),branches.size());int index=0;
            for(var branch:branches) {
                navigate(branch.page().title(),SanctuaryUiAssets.sprite("native/"+branch.icon()),index++,y,()->chooseElement(branch.element()));
            }
            return;
        }
        var branch=nav.branch(guardianClass,element);
        var layout=nav.preview();
        float top=layout.top()-catalogueScroll;
        if(learningDepth==1){
            previewPage=branch.page();
            for(int group=0;group<previewPage.labels().size();group++) {
                int count=0;
                float y=top+catalogueHeight;
                for(var c:branch.categories()){
                    if(c.group()!=group)continue;
                    if(count==0)headings.add(new Heading(previewPage.labels().get(group),y));
                    navigate(c.page().title(),SanctuaryUiAssets.sprite("native/"+c.icon()),count++,y+nativeWidgets.categoryHeader(),()->chooseCategory(c.kind()));
                }
                if(count==0)continue;
                catalogueHeight+=nativeWidgets.categoryHeader()+((count+layout.columns()-1)/layout.columns())
                        *nativeWidgets.containerPitchY()+layout.groupGap();
            }
        }else {
            var sub=branch.categories().stream().filter(c->c.kind().equals(category)).findFirst().orElseThrow();
            previewPage=sub.page();
            headings.add(new Heading(previewPage.labels().getFirst(),top));
            var offers=new HashMap<Long,Entry>();
            for(var e:entries)if(e.element.equals(element)&&e.guardianClass.equals(guardianClass)&&e.kind.equals(category))
                offers.put(e.inventoryHash,e);
            int index=0;
            for(long id:sub.sales()) {
                var e=offers.get(id);if(e==null)continue;
                int x=Math.round(layout.x()+index%layout.columns()*nativeWidgets.itemPitch());
                int y=Math.round(top+nativeWidgets.categoryHeader()+index/layout.columns()*nativeWidgets.itemPitch());
                card(e,x,y,Math.round(nativeWidgets.itemSize()));index++;
            }
            catalogueHeight=nativeWidgets.categoryHeader()+((index+layout.columns()-1)/layout.columns())*nativeWidgets.itemPitch()+layout.groupGap();
        }
    }
    private void journalWidgets() {
        var source=SanctuaryUiAssets.journal();int capacity=source.capacity(),page=page("journal",entries.size(),capacity);
        journalDisplay.update(page,entries.size());
        for(int i=page*capacity;i<Math.min(entries.size(),(page+1)*capacity);i++)
            card(entries.get(i),source.cardX(i%capacity),source.cardY(i%capacity),source.cardSize());
    }
    private int page(String key, int size, int capacity) {
        int page = Math.clamp(pages.getOrDefault(key, 0), 0, Math.max(0, (size - 1) / capacity));
        pages.put(key, page); return page;
    }
    private void turn(String key, int delta) { pages.merge(key, delta, Integer::sum); rebuild(); }
    private void send(String vendor, String entry, String operation) {
        NetworkHandler.sendToServer(new SanctuaryVendorPacket.Action(npcId, vendor, entry, operation));
    }
    private void action(Entry entry, String operation) { send(entry.vendor, entry.id, operation); }

    private void button(String label, int x, int y, int width, int height, boolean enabled, Runnable action) {
        var button = new VendorButton(label, x, y, width, height, action); button.active = enabled; addRenderableWidget(button);
    }
    private void card(Entry entry, int x, int y, int size) { addRenderableWidget(new Card(entry, x, y, size)); }
    private void text(GuiGraphics graphics, String value, int x, int y, int maximum, int color) {
        var text = font.substrByWidth(InspectTheme.face(value, false), maximum);
        graphics.drawString(font, net.minecraft.locale.Language.getInstance().getVisualOrder(text), x, y, color, false);
    }
    private void icon(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int size) {
        if (sprite != null) {
            com.mojang.blaze3d.systems.RenderSystem.enableBlend();
            com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
            graphics.blitSprite(sprite, x, y, size, size);
        }
    }
    private ResourceLocation entryIcon(Entry entry) {
        if (entry.inventoryHash != 0) return GuardianSkillIcons.sprite(GuardianSkillIcons.icon(entry.inventoryHash));
        if(entry.kind.equals("daily") || entry.kind.equals("weekly") || entry.icon.startsWith("bounty_")) {
            var profile=SanctuaryUiAssets.vendor(entry.vendor);
            return profile==null?null:profile.bounty();
        }
        if(entry.kind.equals("decode"))return SanctuaryUiAssets.sprite(uiVersion.headers().get(vendor()).rewardSprite());
        if(entry.rewardOffer())return entry.rewards.size()>1?SanctuaryUiAssets.sprite(GIFT):null;
        return SanctuaryUiAssets.sprite(entry.icon);
    }
    private void rewardIcon(GuiGraphics graphics,Reward reward,int x,int y,int size) {
        if(reward.itemIcon.isEmpty()) {
            if(reward.sprite.isBlank())return;
            icon(graphics,SanctuaryUiAssets.sprite(reward.sprite),x,y,size);
            return;
        }
        graphics.pose().pushPose();
        graphics.pose().translate(x,y,0);
        graphics.pose().scale(size/16f,size/16f,1);
        graphics.renderItem(reward.itemIcon,0,0);
        graphics.pose().popPose();
    }
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if(uiVersion!=SanctuaryUiAssets.widgets())rebuild();
        if(!journal()&&!learning()&&selected()==null&&nativePager.advance())rebuild();
        nativeWidgets.advance();catalogueOffset=journal()||preview()?0:Math.round(nativeWidgets.catalogueY()-builtCatalogueY);
        nativeFooter.advance();
        for(var child:children()) {
            if(child instanceof Card card)card.setY(theme.y(card.logicalY+catalogueOffset));
            else if(child instanceof NavigationCard card)card.setY(theme.y(card.y+catalogueOffset));
            else if(child instanceof PageArrow arrow)arrow.updateBounds();
            else if(child instanceof FooterAction action)action.updateBounds();
        }
        advancePurchase(mouseX,mouseY);
        hovered = null;navigationHover=null;
        theme.push(graphics);
        if(!journal()&&!preview())nativeWidgets.background(graphics);
        if (journal()) journalDisplay.render(graphics,selected()==null,(long)width*9>(long)height*21,
                (mouseX-theme.ox)*3/theme.scale,(mouseY-theme.oy)*3/theme.scale);
        else {
            if(preview()){
                var layout=previewLayout();
                if(focusHeader!=null)focusHeader.advance(System.nanoTime()/1_000_000d);
                layout.render(graphics,previewPage,nativeWidgets,focusHeader==null?1:focusHeader.value(headerSlot),
                        focusHeader==null?1:focusHeader.value(descriptionSlot));
                beginCatalogueClip(graphics);
                graphics.pose().pushPose();
                if(paging())graphics.pose().translate(nativePager.contentX(),0,0);
                for(var h:headings)nativeWidgets.category(graphics,h.label,layout.x(),h.y,layout.width(),paging()?nativePager.contentAlpha():1);
                graphics.pose().popPose();
                graphics.disableScissor();
            }else vendorBackground(graphics);
        }

        if(!notice.isBlank())text(graphics,notice,22,343,452,InspectTheme.GOLD);
        if(nativeFooterVisible())nativeFooter.render(graphics,!preview());
        if (selected() != null) {
            if(!learning()) {
                detail(graphics, selected());
            }
        }
        theme.pop(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        if(learning()&&selected()!=null) {
            theme.push(graphics);
            learningTooltip(graphics,selected(),theme.x(selectedAnchorX),theme.y(selectedAnchorY));
            theme.pop(graphics);
        }
        if(!journal()&&!learning()&&selected()==null) {
            theme.push(graphics);
            nativePager.render(graphics,(mouseX-theme.x(0))/theme.scale,(mouseY-theme.y(0))/theme.scale);
            theme.pop(graphics);
        }
        if(navigationHover!=null)offerTooltip(graphics,null,mouseX,mouseY);
        else if(hovered!=null&&hovered.offer()&&selected()==null)offerTooltip(graphics,hovered,mouseX,mouseY);
        else if (hovered != null && selected() == null) tooltip(graphics, hovered, mouseX, mouseY);
        else if(hovered==null&&selected()==null&&nativeLearningTooltip!=null)nativeLearningTooltip.hide();
    }
    private void vendorBackground(GuiGraphics graphics) {
        var profile = SanctuaryUiAssets.vendor(vendor());
        String title = profile == null ? Component.translatable("entity.destiny2mod.npc_" + vendor()).getString() : profile.title();
        String role = profile == null ? "圣城" : profile.role();
        nativeWidgets.nameplate(graphics,title,role,profile==null?"":profile.description());
        if(nativeWidgets.rankHeaderVisible()) {
            int reputation=state.getInt("Reputation"),goal=state.getInt("RankGoal"),floor=state.getInt("RankFloor");
            nativeWidgets.rankBar(graphics,vendor(),goal<=floor?1:Math.clamp((reputation-floor)/(float)(goal-floor),0,1));
            nativeWidgets.header(graphics,vendor(),state.getInt("Rank"));
            String rankName=nativeWidgets.rankName(vendor(),state.getInt("Rank"));
            nativeWidgets.rankLabel(graphics,(rankName.isBlank()?"":rankName+" // ")+"阶级 "+state.getInt("Rank"));
            nativeWidgets.reputationDescription(graphics,vendor());
            nativeWidgets.rankReward(graphics,vendor(),state.getInt("PendingRankItems"));
        }
        nativeWidgets.wallet(graphics);
        beginCatalogueClip(graphics);
        graphics.pose().pushPose();graphics.pose().translate(paging()?nativePager.contentX():0,0,0);
        for(var heading:headings)nativeWidgets.category(graphics,heading.label,heading.y+catalogueOffset,paging()?nativePager.contentAlpha():1);
        graphics.pose().popPose();
        graphics.disableScissor();
    }
    private void beginCatalogueClip(GuiGraphics graphics) {
        if(preview()){
            var layout=previewLayout();
            graphics.enableScissor(theme.x(Math.round(layout.x())),theme.y(Math.round(layout.top())),
                    theme.x(640),theme.y(Math.round(catalogueBottom())));
            return;
        }
        graphics.enableScissor(theme.x(Math.round(nativeWidgets.catalogueX())),theme.y(Math.round(nativeWidgets.catalogueY())),
                theme.x(Math.round(nativeWidgets.catalogueRight())),theme.y(Math.round(catalogueBottom())));
    }
    private boolean paging(){return !journal()&&!learning()&&selected()==null;}
    private float catalogueBottom(){
        if(selected()!=null&&!learning())return DETAIL_ACTION_Y;
        return preview()?previewLayout().y()+previewLayout().height():paging()?nativePager.bottom():nativeWidgets.catalogueBottom();
    }
    private int detailScrollLimit(){
        return Math.max(0,Math.round(detailHeight-(catalogueBottom()-nativeWidgets.catalogueY())));
    }
    private boolean catalogueMouse(double x,double y) {
        if(preview())return x>=theme.x(Math.round(previewLayout().x()))&&x<theme.x(640)
                &&y>=theme.y(Math.round(previewLayout().top()))&&y<theme.y(Math.round(catalogueBottom()));
        return x>=theme.x(Math.round(nativeWidgets.catalogueX()))&&x<theme.x(Math.round(nativeWidgets.catalogueRight()))
                &&y>=theme.y(Math.round(nativeWidgets.catalogueY()))&&y<theme.y(Math.round(catalogueBottom()));
    }

    private float detailParagraph(String value,int node,float x,float y,float width,int color) {
        for(var line:nativeWidgets.wrap(value,node,width)) {
            detailTexts.add(new DetailText(line,node,x,y,color));y+=nativeWidgets.lineAdvance(node);
        }
        return y;
    }
    /** Server objectives/rewards populate the original 80C0E926 detail text stack.
     * MC owns these rows; typography, content width and section margins are source data. */
    private void prepareDetail(Entry entry) {
        detailTexts.clear();detailRewards.clear();float width=nativeWidgets.units(1364,"520");
        float y=detailParagraph(entry.title,1364,0,0,width,0xffffffff);
        y+=nativeWidgets.units(1364,"529/2/3")+nativeWidgets.units(1365,"529/2/3");
        y=detailParagraph(status(entry),1366,0,y,width,0xccffffff)+nativeWidgets.units(1366,"529/2/3");
        y=detailParagraph(entry.description,1369,0,y,width,0xccffffff)+nativeWidgets.units(1369,"529/2/3");
        for(var objective:entry.objectives)
            y=detailParagraph(objective.text+"  "+objective.progress+" / "+objective.target,1369,0,y,width,0xccffffff);
        if(!entry.objectives.isEmpty())y+=nativeWidgets.units(1371,"529/2/3");
        if(!entry.rewards.isEmpty()) {
            y=detailParagraph(entry.rewardOffer()?"声望奖励":"任务奖励",1385,0,y,width,0xffffffff)+nativeWidgets.units(1385,"529/2/3");
            for(var reward:entry.rewards) {
                detailRewards.add(new DetailReward(reward,y));
                float next=detailParagraph(reward.text,1390,nativeWidgets.itemPitch(),y,width-nativeWidgets.itemPitch(),0xffffffff);
                y=Math.max(next,y+nativeWidgets.itemPitch());
            }
        }
        if(!entry.reason.isBlank())y=detailParagraph(entry.reason,1385,0,y,width,0xccffffff);
        detailHeight=y;detailScroll=Math.clamp(detailScroll,0,detailScrollLimit());
    }
    private void detail(GuiGraphics graphics, Entry entry) {
        float x=nativeWidgets.catalogueX(),y=nativeWidgets.catalogueY()-detailScroll;
        beginCatalogueClip(graphics);
        // Original detail watermark node1360; its image is the selected offer.
        var sprite=entryIcon(entry);
        if(sprite!=null) {
            graphics.setColor(1,1,1,nativeWidgets.number(1360,"517"));
            icon(graphics,sprite,Math.round(x+nativeWidgets.units(1360,"529/2/0")),
                    Math.round(y+nativeWidgets.units(1360,"529/2/1")),Math.round(nativeWidgets.units(1360,"520")));
            graphics.setColor(1,1,1,1);
        }
        for(var line:detailTexts)nativeWidgets.line(graphics,line.text,line.node,x+line.x,y+line.y,line.color);
        for(var reward:detailRewards) {
            int yy=Math.round(y+reward.y),xx=Math.round(x),size=Math.round(nativeWidgets.itemSize());
            rewardIcon(graphics,reward.reward,xx,yy,size);
        }
        graphics.disableScissor();
    }
    private String status(Entry entry) {
        if(entry.kind.equals("rank_preview"))return switch(entry.status) {
            case "complete" -> "已解锁";
            case "locked" -> "未解锁";
            default -> "升级时发放";
        };
        if(entry.offer())return entry.claim?"待领取":(entry.engramCost>0?entry.engramCost+" 光球 + ":"")+entry.price+" 微光";
        if(entry.kind.equals("reward"))return "待领取";
        return switch (entry.status) { case "complete" -> "完成 · 可领取奖励"; case "active" -> "进行中";
            case "learned" -> "已学习"; case "locked" -> "尚未开放"; default -> learning() ? "可学习" : "可接取"; };
    }
    private void tooltip(GuiGraphics graphics, Entry entry, int mx, int my) {
        if(learning()) {
            theme.push(graphics);learningTooltip(graphics,entry,mx,my);theme.pop(graphics);return;
        }
        // The vendor popup's host bindings have not been verified. Do not
        // replace it with Minecraft's tooltip. Clicking still opens details.
    }
    private void learningTooltip(GuiGraphics graphics,Entry entry,int mx,int my) {
        nativeLearningTooltip.render(graphics,theme,width,height,mx,my,
                GuardianSkillIcons.tooltip(entry.inventoryHash),entry.price,state.getInt("Glimmer"),entry.status.equals("learned"));
    }
    @Override public boolean mouseScrolled(double x, double y, double dx, double dy) {
        if(progress!=null)cancelPress();
        if (selected() != null) {
            if(!learning())detailScroll=Math.clamp(detailScroll-(int)(dy*nativeWidgets.itemPitch()),0,
                    detailScrollLimit());
            return true;
        }
        if(journal()){if(dy!=0)turn("journal",dy<0?1:-1);return true;}
        if(!journal()&&catalogueMouse(x,y)) {
            if(paging()){nativePager.request(dy<0?1:-1);return true;}
            float maximum=Math.max(0,catalogueHeight-(catalogueBottom()-(preview()?previewLayout().top():nativeWidgets.catalogueY())));
            catalogueScroll=Math.clamp(catalogueScroll-(float)dy*nativeWidgets.itemPitch(),0,maximum);rebuild();return true;
        }
        return super.mouseScrolled(x, y, dx, dy);
    }
    @Override public boolean mouseClicked(double x,double y,int button) {
        if(held!=null)return true;
        if(journal()&&selected()==null&&button==0) {
            int step=journalDisplay.hit((float)((x-theme.ox)*3/theme.scale),(float)((y-theme.oy)*3/theme.scale));
            if(step!=0){turn("journal",step);return true;}
        }
        if(paging()) {
            int direction=nativePager.hit((float)((x-theme.x(0))/theme.scale),(float)((y-theme.y(0))/theme.scale));
            if(button==0&&direction!=0){nativePager.request(direction);return true;}
            if(nativePager.moving())return true;
        }
        if(!preview()&&nativeWidgets.rankHeaderVisible()&&selected()==null&&button==0&&state.getInt("PendingRankItems")>0
                &&nativeWidgets.hasRankRewardImage(vendor())
                &&x>=theme.x(Math.round(nativeWidgets.rewardX()))&&x<theme.x(Math.round(nativeWidgets.rewardX()+nativeWidgets.rewardSize()))
                &&y>=theme.y(Math.round(nativeWidgets.rewardY()))&&y<theme.y(Math.round(nativeWidgets.rewardY()+nativeWidgets.rewardSize()))) {
            claimEngram();return true;
        }
        return super.mouseClicked(x,y,button);
    }
    @Override public boolean keyPressed(int key, int scan, int modifiers) {
        if(nativeFooterVisible()&&!preview()&&com.atlanticpho.destiny2mod.client.input.ArmorInput.KEY.matches(key,scan)) {
            openCharacter();return true;
        }
        if(key==org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE&&route!=null){focusPage(null);return true;}
        if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE && selected() != null) { dismissLesson(); return true; }
        if(key==org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE&&learning()&&learningDepth>0){learningBack();return true;}
        return super.keyPressed(key, scan, modifiers);
    }
    private boolean nativeFooterVisible(){return !journal()&&selected()==null;}
    private void footerBack(){if(route!=null)focusPage(null);else if(learning()&&learningDepth>0)learningBack();else onClose();}
    private void openCharacter(){onClose();minecraft.setScreen(new ArmorOverviewScreen());}
    @Override public void onClose() {
        SanctuaryVendorInteraction.close(this);
        if (!closing && minecraft.getConnection() != null) send(vendor(), "", "close");
        closing = true;
        super.onClose();
    }
    @Override public void removed() {
        cancelPress();
        SanctuaryVendorInteraction.close(this);
        if (!closing && minecraft.getConnection() != null) send(vendor(), "", "close");
        closing = true;
    }
    /** Source text is drawn by the footer; the button retains MC focus and narration. */
    private final class FooterAction extends Button {
        private final boolean character;
        FooterAction(boolean character) {
            super(0,0,1,1,nativeFooter.label(character),ignored->{if(character)openCharacter();else footerBack();},DEFAULT_NARRATION);
            this.character=character;updateBounds();
        }
        void updateBounds(){
            setX(theme.x(Math.round(nativeFooter.x(character))));setY(theme.y(Math.round(nativeFooter.y())));
            setWidth(Math.round(nativeFooter.width(character)*theme.scale));setHeight(Math.round(nativeFooter.height()*theme.scale));
        }
        @Override protected void renderWidget(GuiGraphics graphics,int mx,int my,float partialTick){}
    }
    private final class VendorButton extends Button {
        final int logicalX, logicalY, logicalWidth, logicalHeight;
        VendorButton(String label, int x, int y, int w, int h, Runnable action) {
            super(theme.x(x), theme.y(y), Math.max(1, Math.round(w * theme.scale)), Math.max(1, Math.round(h * theme.scale)),
                    InspectTheme.face(label, false), ignored -> action.run(), DEFAULT_NARRATION);
            logicalX = x; logicalY = y; logicalWidth = w; logicalHeight = h;
        }
        @Override protected void renderWidget(GuiGraphics graphics, int mx, int my, float partialTick) {
            theme.push(graphics);
            nativeWidgets.actionText(graphics,getMessage().getString(),logicalX,logicalY,
                    active?(isHoveredOrFocused()?0xffffffff:0xffdddddd):0xff888888);
            theme.pop(graphics);
        }
    }
    /** The native pager draws the artwork; this button owns keyboard narration and input bounds. */
    private final class PageArrow extends Button {
        final int direction;
        PageArrow(int direction) {
            super(0,0,1,1,Component.literal(direction<0?"上一页":"下一页"),ignored->nativePager.request(direction),DEFAULT_NARRATION);
            this.direction=direction;updateBounds();
        }
        void updateBounds(){
            setX(theme.x(Math.round(nativePager.arrowX(direction))));setY(theme.y(Math.round(nativePager.arrowY())));
            setWidth(Math.round(nativePager.arrowWidth()*theme.scale));setHeight(Math.round(nativePager.arrowHeight()*theme.scale));
            active=!nativePager.moving()&&(direction<0?nativePager.page()>0:nativePager.page()+1<nativePager.count());
        }
        @Override protected void renderWidget(GuiGraphics graphics,int mx,int my,float partialTick){}
    }
    // Mouse capture belongs to this screen, so dragging off, paging, or rebuilding cancels a press.
    private Button held;
    private int heldButton;
    private NativeVendorWidgets.ActionProgress progress;
    private void cancelPress(){
        held=null;
        progress=null;
        setDragging(false);
    }
    private boolean hold(Button target,double mx,double my,int button){
        if(!target.active||!target.visible||!target.isMouseOver(mx,my)||!catalogueMouse(mx,my))return false;
        held=target;heldButton=button;
        if(target instanceof Card card&&card.entry.price>0&&!card.entry.claim)
            progress=new NativeVendorWidgets.ActionProgress(uiVersion.actionStyle(),System.nanoTime()/1_000_000d);
        return true;
    }
    private boolean insidePress(double mx,double my){
        return held.active&&held.visible&&held.isMouseOver(mx,my)&&catalogueMouse(mx,my)&&!nativePager.moving();
    }
    private void advancePurchase(double mx,double my){
        if(progress==null)return;
        if(closing||!minecraft.isWindowActive()||minecraft.screen!=this||uiVersion!=SanctuaryUiAssets.widgets()
                ||!insidePress(mx,my)||!(held instanceof Card card)||!affordable(card.entry)){
            cancelPress();
            return;
        }
        if(!progress.finished(System.nanoTime()/1_000_000d))return;
        // Release capture before sending, even if the response rebuilds this screen immediately.
        cancelPress();
        card.playDownSound(minecraft.getSoundManager());
        action(card.entry,"focus");
    }
    @Override public void mouseMoved(double mx,double my){
        if(progress!=null&&!insidePress(mx,my))cancelPress();
        super.mouseMoved(mx,my);
    }
    @Override public boolean mouseDragged(double mx,double my,int button,double dx,double dy){
        if(progress!=null&&button==heldButton){
            if(!insidePress(mx,my))cancelPress();
            return true;
        }
        return super.mouseDragged(mx,my,button,dx,dy);
    }
    @Override public boolean mouseReleased(double mx,double my,int button){
        if(held==null||heldButton!=button)return super.mouseReleased(mx,my,button);
        if(progress!=null){
            advancePurchase(mx,my);
            if(progress!=null)cancelPress();
            return true;
        }
        var target=held;
        boolean activate=insidePress(mx,my);
        cancelPress();
        if(activate){
            target.playDownSound(minecraft.getSoundManager());
            target.onPress();
        }
        return true;
    }
    private void beginTile(GuiGraphics g){
        theme.push(g);
        // Selection extends beyond the catalogue's first column. Clip the moving viewport, not its border.
        int margin=Math.round((nativeWidgets.containerPitchX()-nativeWidgets.containerWidth())/2)+1;
        if(preview()){
            var layout=previewLayout();
            g.enableScissor(theme.x(Math.round(layout.x())-margin),theme.y(Math.round(layout.top())),
                    theme.x(Math.round(layout.x()+layout.width())+margin),theme.y(Math.round(catalogueBottom())+margin));
        }else g.enableScissor(theme.x(Math.round(nativeWidgets.catalogueX())-margin),theme.y(Math.round(nativeWidgets.catalogueY())),
                    theme.x(Math.round(nativeWidgets.catalogueX()+nativeWidgets.catalogueWidth())+margin),theme.y(Math.round(catalogueBottom())+margin));
        if(paging())g.pose().translate(nativePager.contentX(),0,0);
    }
    private boolean pointing(Button button,int x,int y){
        boolean keyboard=button.isFocused()&&minecraft.getLastInputType().isKeyboard();
        return (keyboard||button.isHovered()&&catalogueMouse(x,y))&&(!paging()||!nativePager.moving());
    }
    private final class NavigationCard extends Button {
        final ResourceLocation sprite;final int x,y,cardWidth,cardHeight;
        final NativeVendorWidgets.ItemFocus focus=nativeWidgets.new ItemFocus();
        final GuardianSkillIcons.Tooltip info;
        NavigationCard(String label,ResourceLocation sprite,int x,int y,int cardWidth,int cardHeight,Runnable action,FocusRoute target) {
            super(theme.x(x),theme.y(y),Math.round(cardWidth*theme.scale),Math.round(cardHeight*theme.scale),InspectTheme.face(label,false),ignored->action.run(),DEFAULT_NARRATION);
            this.sprite=sprite;this.x=x;this.y=y;this.cardWidth=cardWidth;this.cardHeight=cardHeight;
            info=target==null?null:offerTip(label,"",target.page().description());
        }
        @Override public boolean mouseClicked(double mx,double my,int button){
            if(info!=null)return (button==0||button==1)&&hold(this,mx,my,button);
            return catalogueMouse(mx,my)&&super.mouseClicked(mx,my,button);
        }
        @Override protected void renderWidget(GuiGraphics g,int mx,int my,float partialTick) {
            if(info==null){theme.push(g);beginCatalogueClip(g);}else beginTile(g);
            float alpha=paging()?nativePager.contentAlpha():1;
            boolean hover=pointing(this,mx,my);
            NativeVendorWidgets.blit(g,sprite,x,y+catalogueOffset,cardWidth,cardHeight,Math.round(255*alpha)<<24|0xffffff);
            focus.draw(g,x,y+catalogueOffset,cardWidth,cardHeight,alpha,hover,hover&&held==this);
            g.disableScissor();theme.pop(g);
            if(hover)navigationHover=info;
        }
    }
    private final class Card extends Button {
        final Entry entry; final int logicalX, logicalY, size;
        final NativeVendorWidgets.ItemFocus focus;
        @Override public boolean mouseClicked(double mx,double my,int button){
            if(focus!=null)return button==0&&affordable(entry)&&hold(this,mx,my,button);
            return (journal()||catalogueMouse(mx,my))&&super.mouseClicked(mx,my,button);
        }
        Card(Entry entry, int x, int y, int size) {
            super(theme.x(x), theme.y(y), Math.max(1, Math.round(size * theme.scale)), Math.max(1, Math.round(size * theme.scale)),
                    InspectTheme.face(entry.title + " · " + status(entry), false),
                    ignored -> activate(entry,x+size,y+catalogueOffset), DEFAULT_NARRATION);
            this.entry = entry;focus=entry.offer()?nativeWidgets.new ItemFocus():null; logicalX = x; logicalY = y; this.size = size;
        }
        @Override protected void renderWidget(GuiGraphics graphics, int mx, int my, float partialTick) {
            if(focus!=null)beginTile(graphics);
            else{
                theme.push(graphics);
                if(!journal())beginCatalogueClip(graphics);
                graphics.pose().translate(paging()?nativePager.contentX():0,0,0);
            }
            float alpha=paging()?nativePager.contentAlpha():1;
            int y=logicalY+catalogueOffset;
            graphics.setColor(1,1,1,alpha);
            if(learning()) {
                // The vendor item renderer draws the current container's
                // background and primary separately. The subclass selector's
                // foreground-only image is not the vendor's complete item.
                for(var layer:SanctuaryUiAssets.learningImages(entry.inventoryHash))
                    icon(graphics,layer,logicalX,y,size);
            }else if(entry.singleReward()) {
                var reward=entry.rewards.getFirst();
                rewardIcon(graphics,reward,logicalX,y,size);
                // GuiGraphics.renderItem draws at z=150. Match renderItemDecorations
                // so even opaque item models leave the frame and check mark visible.
                if(!reward.itemIcon.isEmpty())graphics.pose().translate(0,0,200);
            }else icon(graphics, entryIcon(entry), logicalX, y, size);
            graphics.setColor(1,1,1,1);
            boolean over=focus!=null?pointing(this,mx,my):isHoveredOrFocused()&&(journal()||catalogueMouse(mx,my));
            if(focus!=null)focus.draw(graphics,logicalX,y,size,size,alpha,over,held==this&&over);
            else nativeWidgets.frame(graphics,logicalX,y,size,alpha);
            if (entry.status.equals("active")) {
                nativeWidgets.progress(graphics,logicalX,y,size,entry.progress(),alpha);
            }
            if (entry.status.equals("complete") || entry.status.equals("learned")) nativeWidgets.complete(graphics,logicalX,y,size,alpha);
            if (entry.status.equals("locked")) nativeWidgets.locked(graphics,logicalX,y,size,alpha);
            if(!journal())graphics.disableScissor();
            theme.pop(graphics);
            if(over)hovered=entry;
        }
    }
}
