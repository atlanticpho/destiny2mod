package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.mixin.client.GuardianSlotAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import java.util.*;
import com.atlanticpho.destiny2mod.menu.BackpackManagement;
import com.atlanticpho.destiny2mod.menu.BackpackManagementPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.renderer.Rect2i;
import net.neoforged.neoforge.network.PacketDistributor;
import static com.atlanticpho.destiny2mod.menu.BackpackManagement.Action.*;

/** Three persistent columns sharing the owning backpack's original menu and transaction IDs. */
public final class GuardianBackpackScreen extends AbstractContainerScreen<AbstractContainerMenu> implements GuardianMenuSession.Owner {
    private static final String[] COOKING_LABELS=new String[]{"原料","燃料","产物"};
    private static final String[] ANVIL_LABELS=new String[]{"物品","材料","产物"};
    private static final String[] SMITHING_LABELS=new String[]{"模板","装备","材料","产物"};
    private static final String[] BATTERY_LABELS=new String[]{"物品供电","物品充电"};
    private static final String[] DEFAULT_LABELS=new String[]{"原料","产物"};
    private final GuardianMenuSession session;
    @Override public GuardianMenuSession session(){return session;}
    private final GuardianBackpacks.Entry entry;
    private final BackpackMenuLayout layout;
    private final BackpackFunctions functions;
    private record InlinePanel(BackpackFunctions.Panel panel,int y,int slotsY,int height,int recipePagerY){}
    private List<InlinePanel> panels=List.of();
    private final List<Button> functionButtons=new ArrayList<>();
    // A mode change can keep the same geometry but change the native command.
    private final List<BackpackFunctions.Control> commands=new ArrayList<>();
    private final List<FluidFilterButton> fluidFilterButtons=new ArrayList<>();
    private record NameField(BackpackFunctions.Panel panel,EditBox box,int y){}
    private final List<NameField> nameFields=new ArrayList<>();
    private final List<RecipeButton> recipeButtons=new ArrayList<>();
    private final Map<String,Integer> recipePages=new HashMap<>();
    private final Map<UUID,Optional<net.minecraft.world.entity.LivingEntity>> capturedPreviews=new HashMap<>();
    private final IdentityHashMap<Slot,BackpackFunctions.Panel> capturedSlots=new IdentityHashMap<>();
    private record MixedFilter(BackpackFunctions.Panel owner,int index){}
    private final IdentityHashMap<Slot,MixedFilter> mixedFilters=new IdentityHashMap<>();
    private List<Object> identities=List.of();
    private final IdentityHashMap<Slot,int[]> positions=new IdentityHashMap<>();
    private final Set<Slot> visible=Collections.newSetFromMap(new IdentityHashMap<>());
    private int page,bagPage,ticks,contentTop,right,storageY,columns,rows,footer,controlsX,controlsWidth,inventoryY,hotbarY,functionScroll,functionHeight,margin,pitch,craftY;
    // Rebuilt only when this menu reflows. The vanilla hover callback
    // receives coordinates rather than a Slot, including for JEI targets.
    private final it.unimi.dsi.fastutil.longs.LongOpenHashSet gridOrigins=new it.unimi.dsi.fastutil.longs.LongOpenHashSet();
    private final Set<Slot> gridSlots=Collections.newSetFromMap(new IdentityHashMap<>());
    private Button previous,next;
    private boolean pointerDown,failed,structureDirty=true;
    private int preparedState=-1;
    private Object preparedUpgrades;
    private Object preparedCaptured;
    private net.minecraft.locale.Language preparedLanguage;
    private boolean preparedToolSlots;
    private int preparedSleepingBag=-1;
    private int mixedFluidClick=-1;
    private List<GuardianBackpacks.Entry> bags=List.of();
    private final List<Button> bagButtons=new ArrayList<>();
    private final List<Button> managementButtons=new ArrayList<>();
    private Object managementOrder;
    private int editMode;
    private boolean memoryMatch;
    private final Set<Integer> paintedSlots=new HashSet<>();
    private List<GhostTarget> hoveredGhostTargets=List.of(),dragGhostTargets=List.of();
    private int ghostGeneration;
    private boolean ghostDragging;
    public GuardianBackpackScreen(AbstractContainerMenu menu,Component title,GuardianMenuSession session,GuardianBackpacks.Entry entry){
        super(menu,Minecraft.getInstance().player.getInventory(),title);this.session=session;this.entry=entry;layout=new BackpackMenuLayout(menu);functions=new BackpackFunctions(menu,layout.sophisticated);memoryMatch=functions.match();
        if(layout.sophisticated)BackpackClientAccess.call(menu,"setUpgradeChangeListener",(java.util.function.Consumer<Object>)changed->structureDirty=true);
    }
    @Override protected void init(){
        invalidateGhostTargets();
        imageWidth=GuardianSlotLayout.backpackWidth(width,net.neoforged.fml.ModList.get().isLoaded("jei"));
        imageHeight=height;super.init();leftPos=0;topPos=0;identities=List.of();functionButtons.clear();commands.clear();fluidFilterButtons.clear();nameFields.clear();recipeButtons.clear();
        var canvas=new InspectTheme(width,height);
        contentTop=canvas.y(58);footer=canvas.y(339);
        var bounds=GuardianSlotLayout.backpack(imageWidth,contentTop,footer);
        margin=bounds.margin();pitch=bounds.pitch();
        controlsWidth=bounds.controlsWidth();controlsX=imageWidth-margin-controlsWidth;
        right=bounds.right();columns=bounds.columns();rows=bounds.rows();storageY=bounds.storageY();
        inventoryY=bounds.inventoryY();hotbarY=bounds.hotbarY();craftY=bounds.craftY();
        session.widgets(this,b->addRenderableWidget(b));
        previous=addRenderableWidget(button("‹",right,footer-22,20,b->{if(!pointerDown){page=Math.max(0,page-1);reflow();}}));
        next=addRenderableWidget(button("›",right+columns*pitch-20,footer-22,20,b->{if(!pointerDown){page=Math.min(pages()-1,page+1);reflow();}}));
        refreshBags();initManagement();reflow();session.refresh();
    }
    private void initManagement(){
        managementButtons.clear();
        for(int i=0;i<10;i++){final int index=i;
            var b=new Button(0,0,18,18,Component.empty(),v->management(index),java.util.function.Supplier::get){
                @Override protected void renderWidget(GuiGraphics g,int mx,int my,float dt){
                    boolean selected=index==5&&editMode==1||index==9&&editMode==2;
                    NativeCharacterOptions.control(g,getX(),getY(),width,height,isHoveredOrFocused(),selected);
                    g.setColor(1,1,1,active?1f:.35f);
                    try{toolbarIcon(index).draw(g,getX(),getY());}finally{g.setColor(1,1,1,1);}
                }
            };
            managementButtons.add(b);addRenderableWidget(b);
        }
    }
    private BackpackToolbarIcon toolbarIcon(int index){return BackpackToolbarIcon.get(layout.sophisticated,index,managementOrder,memoryMatch,index==5&&editMode==1||index==9&&editMode==2,hasShiftDown());}
    private void management(int index){
        if(index==5||index==9){invalidateGhostTargets();int requested=index==5?1:2;editMode=editMode==requested?0:requested;functions.trash.cancel();reflow();return;}
        if(index==6){memoryMatch=!memoryMatch;sendManagement(MEMORY_MATCH,-1,ItemStack.EMPTY);return;}
        if(index>=7){sendManagement(editMode==1?(index==7?MEMORY_ALL:MEMORY_NONE):(index==7?NO_SORT_ALL:NO_SORT_NONE),-1,ItemStack.EMPTY);return;}
        if(layout.sophisticated){switch(index){case 0->BackpackFunctions.invoke(menu,"sort");case 1->BackpackFunctions.invoke(menu,"setSortBy",BackpackFunctions.invoke(BackpackFunctions.invoke(menu,"getSortBy"),"next"));case 2->BackpackFunctions.invoke(menu,"transferItemsToStorage",true);case 3->BackpackFunctions.invoke(menu,"transferItemsToStorage",!hasShiftDown());case 4->BackpackFunctions.invoke(menu,"transferItemsToPlayerInventory",!hasShiftDown());}}
        else BackpackFunctions.travelerAction(3,index<=1?0:index-1,index==1||hasShiftDown());
    }
    private void refreshManagement(){
        if(layout.sophisticated)memoryMatch=functions.match();
        managementOrder=BackpackFunctions.invoke(layout.sophisticated?menu:functions.wrapper(),layout.sophisticated?"getSortBy":"getSortType");
        BackpackToolbarIcon.prepare(layout.sophisticated,managementOrder);
        // Native sort/transfer strip, with inline memory/no-sort tabs. Keep its height fixed across modes.
        for(var b:managementButtons){b.visible=false;b.active=false;}
        int perRow=Math.max(1,columns*pitch/18),slot=0;
        int count=editMode==0?6:editMode==1?5:4;
        for(int slotIndex=0;slotIndex<count;slotIndex++){
            int index=slotIndex>=count-2?(slotIndex==count-2?5:9)
                :editMode==0?(slotIndex==0?0:slotIndex==1&&layout.sophisticated?1:slotIndex+1)
                :slotIndex+(editMode==1?6:7);var b=managementButtons.get(index);b.visible=true;b.active=menu.getCarried().isEmpty();int position=index==5?4:index==9?5:slot++;
            if(index==5||index==9){if(columns*pitch>=72){b.setX(right+columns*pitch-(index==5?36:18));b.setY(contentTop+17);}else{b.setX(right+(position%perRow)*18);b.setY(contentTop+40+(position/perRow)*20);}}
            else{b.setX(right+(position%perRow)*18);b.setY(contentTop+40+(position/perRow)*20);}
            var description=toolbarIcon(index).description();
            if(!description.equals(b.getMessage())){b.setMessage(description);b.setTooltip(Tooltip.create(description));}
        }
    }
    private void sendManagement(BackpackManagement.Action action,int slot,ItemStack sample){PacketDistributor.sendToServer(new BackpackManagementPacket(menu.containerId,action.ordinal(),slot,memoryMatch,sample.isEmpty()?ItemStack.EMPTY:sample.copyWithCount(1)));}
    private boolean paint(double x,double y,int button){
        if(editMode==0||button>1)return false;
        for(var slot:layout.storage)if(visible.contains(slot)&&isHovering(slot.x,slot.y,16,16,x,y)){
            if(paintedSlots.add(slot.index))sendManagement(editMode==1?(button==0?MEMORY_SET:MEMORY_CLEAR):(button==0?NO_SORT_SET:NO_SORT_CLEAR),slot.index,menu.getCarried());return true;
        }
        return false;
    }
    /** JEI caches the actual Rect2i objects for highlights; mutate them when the layout moves. */
    public final class GhostTarget {
        private final Rect2i area=new Rect2i(-10000,-10000,0,0);
        private final java.util.function.Supplier<Rect2i> bounds;
        private final Runnable action;
        private final int generation=ghostGeneration,mode=editMode;
        private boolean consumed;
        private GhostTarget(java.util.function.Supplier<Rect2i> bounds,Runnable action){this.bounds=bounds;this.action=action;refresh();}
        private void hide(){area.setX(-10000);area.setY(-10000);area.setWidth(0);area.setHeight(0);}
        private void refresh(){
            if(consumed||generation!=ghostGeneration||mode!=editMode||failed||minecraft.screen!=GuardianBackpackScreen.this||minecraft.player==null||minecraft.player.containerMenu!=menu||!menu.getCarried().isEmpty()){hide();return;}
            var r=bounds.get();if(r==null){hide();return;}area.setX(r.getX());area.setY(r.getY());area.setWidth(r.getWidth());area.setHeight(r.getHeight());
        }
        public Rect2i area(){refresh();return area;}
        public Runnable accept(){return ()->{refresh();if(area.getWidth()==0)return;consumed=true;action.run();hide();};}
    }
    private Rect2i ghostSlotArea(Slot slot){return layout.all.contains(slot)&&visible.contains(slot)&&slot.isActive()?new Rect2i(slot.x,slot.y,16,16):null;}
    private void invalidateGhostTargets(){ghostGeneration++;hoveredGhostTargets.forEach(GhostTarget::hide);dragGhostTargets.forEach(GhostTarget::hide);hoveredGhostTargets=List.of();dragGhostTargets=List.of();ghostDragging=false;}
    public boolean isGhostDragging(){return ghostDragging;}
    public void endGhostDrag(){if(!ghostDragging&&dragGhostTargets.isEmpty())return;dragGhostTargets.forEach(t->{t.consumed=true;t.hide();});dragGhostTargets=List.of();ghostDragging=false;pointerDown=false;mixedFluidClick=-1;paintedSlots.clear();}
    public List<GhostTarget> ghostTargets(ItemStack item,net.neoforged.neoforge.fluids.FluidStack fluid){
        return ghostTargets(item,fluid,false);
    }
    /** Include off-screen native samples so scrolling during a drag exposes their current targets. */
    public List<GhostTarget> ghostTargets(ItemStack ingredient,net.neoforged.neoforge.fluids.FluidStack ingredientFluid,boolean start){
        var item=ingredient.copyWithCount(1);var fluid=ingredientFluid.copy();
        var targets=new ArrayList<GhostTarget>();
        if(editMode==1){if(!item.isEmpty())for(var s:layout.storage)targets.add(new GhostTarget(()->!s.hasItem()?ghostSlotArea(s):null,()->sendManagement(MEMORY_SET,s.index,item)));}
        else if(editMode==0){
        if(!item.isEmpty())for(var s:layout.all)if(filterSlot(s)){
            targets.add(new GhostTarget(()->s.mayPlace(item)?ghostSlotArea(s):null,()->{
                if(layout.sophisticated)sendSophisticatedGhost(s,item);
                else BackpackFunctions.travelerAction(16,0,item.copyWithCount(1),s.index);
            }));
        }
        if(!fluid.isEmpty()){
            for(var b:fluidFilterButtons)targets.add(new GhostTarget(()->fluidFilterButtons.contains(b)&&b.visible&&b.active?new Rect2i(b.getX(),b.getY(),18,18):null,()->BackpackFunctions.invoke(BackpackFunctions.invoke(b.panel.value(),"getFluidFilterContainer"),"setFluid",b.index,fluid.copy())));
            if(item.isEmpty())for(var e:mixedFilters.entrySet()){var mixed=e.getValue();var s=e.getKey();targets.add(new GhostTarget(()->mixed.equals(mixedFilters.get(s))?ghostSlotArea(s):null,()->BackpackFunctions.invoke(BackpackFunctions.invoke(mixed.owner().value(),"getFluidFilterContainer"),"setFluid",mixed.index(),fluid.copy())));}
        }
        }
        if(start){endGhostDrag();dragGhostTargets=List.copyOf(targets);ghostDragging=!targets.isEmpty();}
        else {hoveredGhostTargets.forEach(GhostTarget::hide);hoveredGhostTargets=List.copyOf(targets);}
        return targets;
    }
    private boolean filterSlot(Slot slot){return BackpackClientAccess.type(layout.sophisticated?"net.p3pp3rf1y.sophisticatedcore.common.gui.IFilterSlot":"com.tiviacz.travelersbackpack.inventory.menu.slot.FilterSlotItemHandler").isInstance(slot);}
    private void sendSophisticatedGhost(Slot slot,ItemStack item){
        var containers=(Map<?,?>)BackpackFunctions.invoke(menu,"getUpgradeContainers");
        Map.Entry<?,?> owner=null;
        for(var candidate:containers.entrySet()){
            if((Boolean)BackpackFunctions.invoke(candidate.getValue(),"containsSlot",slot)){owner=candidate;break;}
        }
        if(owner==null)return;
        var previous=(Optional<?>)BackpackFunctions.invoke(functions.wrapper(),"getOpenTabId");int before=previous.isPresent()?((Number)previous.get()).intValue():-1;
        int id=((Number)owner.getKey()).intValue();BackpackFunctions.invoke(menu,"setOpenTabId",id);
        try{PacketDistributor.sendToServer((net.minecraft.network.protocol.common.custom.CustomPacketPayload)BackpackClientAccess.construct(BackpackClientAccess.type("net.p3pp3rf1y.sophisticatedcore.compat.recipeviewers.common.SetGhostSlotPayload"),item.copyWithCount(1),slot.index));}
        finally{BackpackFunctions.invoke(menu,"setOpenTabId",before);}
    }
    private Button button(String label,int x,int y,int w,Button.OnPress action){return new Button(x,y,w,18,InspectTheme.face(label,false),action,java.util.function.Supplier::get){
        @Override protected void renderWidget(GuiGraphics g,int mx,int my,float dt){
            NativeCharacterOptions.control(g,getX(),getY(),width,height,isHoveredOrFocused(),false);
            // Keep long native setting labels legible within the side column.
            float scale=Math.min(1f,(width-6f)/Math.max(1,font.width(getMessage())));g.pose().pushPose();g.pose().translate(getX()+width/2f,getY()+5,0);g.pose().scale(scale,scale,1);g.drawCenteredString(font,getMessage(),0,0,active?InspectTheme.WHITE:InspectTheme.MUTED);g.pose().popPose();
        }
    };}
    private void refreshBags(){
        bags=GuardianBackpacks.entries(minecraft.player);int bagWidth=columns*pitch-(columns*pitch>=72?36:0);int capacity=Math.max(1,(bagWidth-8)/27);
        bagPage=Math.clamp(bagPage,0,Math.max(0,(bags.size()-1)/capacity));bagButtons.forEach(this::removeWidget);bagButtons.clear();
        for(int i=bagPage*capacity;i<Math.min(bags.size(),(bagPage+1)*capacity);i++){
            var bag=bags.get(i);int x=right+i%capacity*27;
            var b=new Button(x,contentTop+15,25,22,bag.icon().getHoverName(),v->{if(!bag.key().equals(entry.key()))GuardianBackpacks.open(bag,session);},java.util.function.Supplier::get){
                @Override protected void renderWidget(GuiGraphics g,int mx,int my,float dt){NativeCharacterOptions.control(g,getX(),getY(),width,height,isHoveredOrFocused(),bag.key().equals(entry.key()));g.renderItem(bag.icon(),getX()+4,getY()+3);}
            };
            b.active=bag.unavailableReason().isEmpty();b.setTooltip(Tooltip.create(Component.literal(bag.icon().getHoverName().getString()+" · "+bag.location()+(b.active?"":"\n"+bag.unavailableReason()))));bagButtons.add(b);addRenderableWidget(b);
        }
        if(bags.size()>capacity){var b=button("›",right+bagWidth-8,contentTop+16,8,v->{bagPage=(bagPage+1)%((bags.size()+capacity-1)/capacity);refreshBags();});bagButtons.add(b);addRenderableWidget(b);}
    }
    private int pages(){return Math.max(1,(layout.storage.size()+columns*rows-1)/(columns*rows));}
    private void move(Slot slot,int x,int y){positions.computeIfAbsent(slot,s->new int[]{s.x,s.y});var access=(GuardianSlotAccessor)slot;access.destiny2mod$setX(x);access.destiny2mod$setY(y);if(x>=0)visible.add(slot);}
    private void moveGrid(Slot slot,int x,int y){
        int pad=GuardianSlotLayout.inset(pitch);
        move(slot,x+pad,y+pad);
        gridSlots.add(slot);
        gridOrigins.add(net.minecraft.world.level.ChunkPos.asLong(slot.x,slot.y));
    }
    @Override protected boolean isHovering(int x,int y,int w,int h,double mx,double my){
        if(w==16&&h==16&&gridOrigins.contains(net.minecraft.world.level.ChunkPos.asLong(x,y))){int pad=GuardianSlotLayout.inset(pitch)-1;return super.isHovering(x-pad,y-pad,pitch-2,pitch-2,mx,my);}
        return super.isHovering(x,y,w,h,mx,my);
    }
    private void reflow(){
        if(failed)return;
        BackpackClientAccess.prepare(()->{try{
            layout.activateCraft=true;layout.refresh();functions.refresh();functions.openInline();refreshFunctionButtons();
            functions.prepareDisplayAccess(layout.storage);
            visible.clear();gridSlots.clear();gridOrigins.clear();for(var slot:layout.all)move(slot,-10000,-10000);
            for(var slot:layout.all)if(slot.container==minecraft.player.getInventory()){
                int index=slot.getContainerSlot();if(index>=9&&index<36)moveGrid(slot,margin+(index-9)%9*pitch,inventoryY+(index-9)/9*pitch);
                else if(index>=0&&index<9)moveGrid(slot,margin+index*pitch,hotbarY);
            }
            page=Math.clamp(page,0,pages()-1);int capacity=columns*rows;
            for(int i=page*capacity;i<Math.min(layout.storage.size(),(page+1)*capacity);i++)moveGrid(layout.storage.get(i),right+(i%capacity)%columns*pitch,storageY+(i%capacity)/columns*pitch);
            int craftColumns=layout.crafting.size()==4?2:3;
            for(int i=0;i<layout.crafting.size();i++)moveGrid(layout.crafting.get(i),margin+i%craftColumns*pitch,craftY+i/craftColumns*pitch);
            if(layout.result!=null)moveGrid(layout.result,margin+4*pitch,craftY+pitch);
            previous.active=page>0;next.active=page+1<pages();layoutFunctions();refreshManagement();hoveredGhostTargets.forEach(GhostTarget::refresh);dragGhostTargets.forEach(GhostTarget::refresh);
            preparedState=menu.getStateId();preparedUpgrades=functions.upgradeRevision();preparedToolSlots=functions.toolSlotsShown();preparedSleepingBag=functions.sleepingBagColor();
            var captured=functions.capturedRevision();if(preparedCaptured!=captured)capturedPreviews.clear();preparedCaptured=captured;preparedLanguage=net.minecraft.locale.Language.getInstance();structureDirty=false;
        }catch(ReflectiveOperationException|RuntimeException e){failed=true;com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.error("Unable to lay out native backpack menu",e);minecraft.player.displayClientMessage(Component.literal("背包布局异常，请关闭后重试。"),false);}});
    }
    private int controlBottom(){return footer-8;}
    private int controlTop(){return contentTop+17;}
    private int filterColumns(){return Math.max(1,controlsWidth/18);}
    /** Recipe thumbnails keep the native recipe indices and result transaction; paging is presentation only. */
    private final class RecipeButton extends Button {
        private final BackpackFunctions.Panel panel;private final int index,relativeY,direction;private final boolean pager;
        RecipeButton(BackpackFunctions.Panel panel,int index,int x,int y,boolean pager,int direction){
            super(x,0,pager?20:18,18,Component.literal(pager?(direction<0?"‹":"›"):""),b->{},java.util.function.Supplier::get);
            this.panel=panel;this.index=index;relativeY=y;this.pager=pager;this.direction=direction;
            if(!pager)setTooltip(Tooltip.create(BackpackUpgradeExtras.recipeStack(BackpackUpgradeExtras.recipes(panel).get(index)).getHoverName()));
        }
        @Override public void onPress(){if(pager){recipePages.compute(panel.key(),(k,v)->Math.max(0,(v==null?0:v)+direction));identities=List.of();}else BackpackUpgradeExtras.selectRecipe(panel,index);}
        void refresh(){setY(controlTop()+relativeY-functionScroll);visible=getY()>=controlTop()&&getY()+18<=controlBottom();if(pager){int count=BackpackUpgradeExtras.recipes(panel).size(),pages=Math.max(1,Math.ceilDiv(count,GuardianSlotLayout.recipePageSize(controlsWidth))),current=recipePages.getOrDefault(panel.key(),0);active=direction<0?current>0:current+1<pages;}}
        @Override protected void renderWidget(GuiGraphics g,int mx,int my,float dt){
            boolean selected=!pager&&BackpackUpgradeExtras.selectedRecipe(panel)==index;
            NativeCharacterOptions.control(g,getX(),getY(),width,height,isHoveredOrFocused(),selected);
            if(pager)g.drawCenteredString(font,getMessage(),getX()+getWidth()/2,getY()+5,active?InspectTheme.WHITE:InspectTheme.MUTED);
            else{var stack=BackpackUpgradeExtras.recipeStack(BackpackUpgradeExtras.recipes(panel).get(index));g.renderItem(stack,getX()+1,getY()+1);g.renderItemDecorations(font,stack,getX()+1,getY()+1);}
        }
    }
    /** Native fluid filter samples; these widgets are never real inventory slots. */
    private final class FluidFilterButton extends Button {
        private final BackpackFunctions.Panel panel;
        private final int index,relativeY;
        FluidFilterButton(BackpackFunctions.Panel panel,int index,int y){
            super(controlsX+index%filterColumns()*18,0,18,18,Component.empty(),b->{
                try{functions.clickFluidFilter(panel,index);}catch(RuntimeException e){com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.error("Native fluid filter failed",e);}
            },java.util.function.Supplier::get);
            this.panel=panel;this.index=index;relativeY=y+index/filterColumns()*18;
        }
        void refresh(){
            setY(controlTop()+relativeY-functionScroll);visible=getY()>=controlTop()&&getY()+height<=controlBottom();
            var fluid=functions.filterFluid(panel,index);
            var label=Component.literal("流体过滤 "+(index+1)+"："+(fluid.isEmpty()?"空":fluid.getHoverName().getString()));
            if(!getMessage().equals(label)){
                setMessage(label);setTooltip(Tooltip.create(label.copy().append("\n持流体容器点击设置，空手点击清除。\n全部为空时允许所有流体。")));
            }
        }
        @Override protected void renderWidget(GuiGraphics g,int mx,int my,float dt){
            NativeCharacterOptions.control(g,getX(),getY(),width,height,isHoveredOrFocused(),false);
            var fluid=functions.filterFluid(panel,index);
            if(!fluid.isEmpty()){
                var properties=net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions.of(fluid.getFluid());
                var texture=properties.getStillTexture(fluid);
                if(texture!=null){
                    var sprite=minecraft.getTextureAtlas(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS).apply(texture);int color=properties.getTintColor(fluid);
                    g.blit(getX()+1,getY()+1,0,16,16,sprite,(color>>16&255)/255f,(color>>8&255)/255f,(color&255)/255f,(color>>>24)/255f);
                }
            }

        }
    }
    private void refreshFunctionButtons(){
        commands.clear();
        var nextIdentities=new ArrayList<Object>();
        var controlsByPanel=new IdentityHashMap<BackpackFunctions.Panel,List<BackpackFunctions.Control>>();
        for(var p:functions.panels){
            if(p.kind().equals("storage"))continue;
            nextIdentities.add(p.key());nextIdentities.add(p.kind());nextIdentities.add(p.value());
            nextIdentities.add(List.copyOf(p.slots()));
            var controls=functions.controls(p);controlsByPanel.put(p,controls);commands.addAll(controls);
            nextIdentities.add(functions.fluidFilterCount(p));
            for(var caption:functions.captions(p))nextIdentities.add(caption.y());
            for(var c:controls){nextIdentities.add(c.x());nextIdentities.add(c.y());nextIdentities.add(c.width());}
            if(p.kind().equals("converter"))nextIdentities.add(List.copyOf(BackpackUpgradeExtras.recipes(p)));
            if(p.kind().equals("sb_refill"))nextIdentities.add(BackpackFunctions.invoke(p.value(),"allowsTargetSlotSelection"));
        }
        if(!identities.equals(nextIdentities)){
            structureDirty=true;
            identities=nextIdentities;
            for(var b:functionButtons)removeWidget(b);
            functionButtons.clear();
            for(var b:fluidFilterButtons)removeWidget(b);
            fluidFilterButtons.clear();
            for(var n:nameFields)removeWidget(n.box());
            nameFields.clear();
            for(var b:recipeButtons)removeWidget(b);
            recipeButtons.clear();
            var sections=new ArrayList<InlinePanel>();int y=0;
            for(var p:functions.panels){if(p.kind().equals("storage"))continue;
                int body=y+17;var controls=controlsByPanel.get(p);int h=0;
                for(var c:controls){h=Math.max(h,c.y()+18);int cy=body+c.y();
                    int commandIndex=functionButtons.size();
                    var b=button("",controlsX+GuardianSlotLayout.controlEdge(c.x(),controlsWidth),controlTop()+cy-functionScroll,GuardianSlotLayout.controlWidth(c.x(),c.width(),controlsWidth),v->{try{BackpackClientAccess.prepare(commands.get(commandIndex).action());structureDirty=true;}catch(RuntimeException e){com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.error("Native backpack control failed",e);}});
                    // Position/label are refreshed below without rebuilding the native control.
                    b.setMessage(InspectTheme.face(c.label().get(),false));b.setTooltip(controlTooltip(p,c.label().get()));functionButtons.add(b);addRenderableWidget(b);
                }
                for(var caption:functions.captions(p))h=Math.max(h,caption.y()+14);
                if(p.kind().equals("anvil")){
                    var box=new EditBox(font,controlsX,0,controlsWidth,18,Component.literal("物品名称"));box.setMaxLength(50);box.setValue(Objects.toString(BackpackFunctions.invoke(p.value(),"getItemName"),""));
                    box.setResponder(name->BackpackFunctions.invoke(p.value(),"setItemName",name));box.setTooltip(Tooltip.create(Component.literal("物品名称")));nameFields.add(new NameField(p,box,body+38));addRenderableWidget(box);
                }
                int slotsY=body+switch(p.kind()){case "cooking","pump","item_filter","basic_filter","traveler_collection","refill","battery","anvil","smithing","converter","jukebox","traveler_jukebox"->h+18;case "feeding"->p.slots().isEmpty()?h:81;case "tank"->75;case "upgrades"->0;case "alchemy"->BackpackUpgradeExtras.alchemyRowsY(p);case "sb_refill"->19;default->h+4;};
                boolean refillRows=p.kind().equals("sb_refill")&&(Boolean)BackpackFunctions.invoke(p.value(),"allowsTargetSlotSelection");
                int slotsHeight=p.kind().equals("crafting")?0:p.kind().equals("cooking")?58:p.kind().equals("tank")?44:p.kind().equals("alchemy")?BackpackUpgradeExtras.alchemyRowOffset(p,p.slots().size()):refillRows?p.slots().size()*19:((p.slots().size()+filterColumns()-1)/filterColumns())*18;
                int filters=functions.fluidFilterCount(p);
                if(filters>0){
                    slotsHeight=((filters+filterColumns()-1)/filterColumns())*18;
                    for(int n=0;n<filters;n++){var b=new FluidFilterButton(p,n,slotsY);fluidFilterButtons.add(b);addRenderableWidget(b);}
                }
                int bottom=Math.max(body+h,slotsY+slotsHeight),pager=0;
                if(p.kind().equals("converter")){
                    pager=GuardianSlotLayout.recipePagerY(bottom);
                    int ry=bottom+16,capacity=GuardianSlotLayout.recipePageSize(controlsWidth);var recipes=BackpackUpgradeExtras.recipes(p);int pages=Math.max(1,(recipes.size()+capacity-1)/capacity);int pageIndex=Math.clamp(recipePages.getOrDefault(p.key(),0),0,pages-1);recipePages.put(p.key(),pageIndex);
                    for(int n=pageIndex*capacity;n<Math.min(recipes.size(),(pageIndex+1)*capacity);n++){var b=new RecipeButton(p,n,controlsX+(n%capacity)%filterColumns()*18,ry+(n%capacity)/filterColumns()*18,false,0);recipeButtons.add(b);addRenderableWidget(b);}
                    for(int direction=-1;direction<=1;direction+=2){var b=new RecipeButton(p,-1,controlsX+(direction<0?0:controlsWidth-20),pager,true,direction);recipeButtons.add(b);addRenderableWidget(b);}
                    bottom=pager+20;
                }
                if(p.kind().equals("captured_mob"))bottom=Math.max(bottom,body+116);
                for(var caption:functions.captions(p))bottom=Math.max(bottom,body+caption.y()+14);
                if(p.kind().equals("other"))bottom=Math.max(bottom,body+18);
                sections.add(new InlinePanel(p,y,slotsY,bottom-y+12,pager));y=bottom+12;
            }
            panels=sections;functionHeight=y;
        }
        functionScroll=Math.clamp(functionScroll,0,Math.max(0,functionHeight-(controlBottom()-controlTop())));
        int i=0,panelIndex=0;
        for(var panel:functions.panels){
            var controls=controlsByPanel.get(panel);if(controls==null)continue;
            var section=panels.get(panelIndex++);
            for(var c:controls){
                var b=functionButtons.get(i++);
                b.active=c.active().get();b.setY(controlTop()+section.y()+17+c.y()-functionScroll);
                String value=c.label().get();var label=InspectTheme.face(value,false);
                if(!b.getMessage().equals(label)){b.setMessage(label);b.setTooltip(controlTooltip(panel,value));}
                b.visible=b.getY()>=controlTop()&&b.getY()+18<=controlBottom();
            }
        }
        fluidFilterButtons.forEach(FluidFilterButton::refresh);
        recipeButtons.forEach(RecipeButton::refresh);
        for(var n:nameFields){var box=n.box();box.setY(controlTop()+n.y()-functionScroll);box.visible=box.getY()>=controlTop()&&box.getY()+18<=controlBottom();if(!box.visible)box.setFocused(false);if(!box.isFocused()){String value=Objects.toString(BackpackFunctions.invoke(n.panel().value(),"getItemName"),"");if(!box.getValue().equals(value)){box.setResponder(s->{});box.setValue(value);box.setResponder(s->BackpackFunctions.invoke(n.panel().value(),"setItemName",s));}}}
    }
    private Tooltip controlTooltip(BackpackFunctions.Panel panel,String label){return Tooltip.create(Component.literal(label+(panel.kind().equals("trash")?"\n左键选中或拖选物品，右键取消单项。\n清理已选会删除选中的整组物品或清空选中的储液罐。":"")));}
    private void layoutFunctions(){
        mixedFilters.clear();
        capturedSlots.clear();
        if(layout.sophisticated){
            var wrapper=BackpackFunctions.invoke(menu,"getStorageWrapper");int nativeColumns;
            nativeColumns=(Integer)BackpackFunctions.invoke(BackpackClientAccess.type("net.p3pp3rf1y.sophisticatedbackpacks.upgrades.mobcatcher.MobCatcherStorage"),"getColumns",wrapper);
            for(var p:functions.panels)if(p.kind().equals("captured_mob"))for(int i=0;i<layout.storage.size();i++)if((Boolean)BackpackFunctions.invoke(p.value(),"occupiesSlot",i,nativeColumns))capturedSlots.put(layout.storage.get(i),p);
        }
        for(var section:panels){var p=section.panel();if(p.kind().equals("crafting"))continue;
            var mixedOwner=functions.voidFilterOwner(p);
            for(int i=0;i<p.slots().size();i++){
                if(mixedOwner!=null&&!BackpackFunctions.tagMode(p.value()))mixedFilters.put(p.slots().get(i),new MixedFilter(mixedOwner,i));
                if(p.kind().equals("cooking")){
                    int y=controlTop()+section.slotsY()-functionScroll;
                    if(y>=controlTop()&&y+17<=controlBottom())move(p.slots().get(i),controlsX+i*controlsWidth/3,y);
                    continue;
                }
                if(p.kind().equals("alchemy")||p.kind().equals("sb_refill")&&(Boolean)BackpackFunctions.invoke(p.value(),"allowsTargetSlotSelection")){
                    int y=controlTop()+section.slotsY()+(p.kind().equals("alchemy")?BackpackUpgradeExtras.alchemyRowOffset(p,i):i*19)-functionScroll;
                    if(y>=controlTop()&&y+17<=controlBottom())move(p.slots().get(i),controlsX,y);continue;
                }
                if(Set.of("anvil","smithing","converter","battery").contains(p.kind())){
                    int y=controlTop()+section.slotsY()-functionScroll;
                    if(y>=controlTop()&&y+17<=controlBottom())move(p.slots().get(i),controlsX+i*controlsWidth/p.slots().size(),y);continue;
                }
                boolean tank=p.kind().equals("tank");int column=tank?(layout.sophisticated?i%2:i/2):i%filterColumns();int row=tank?(layout.sophisticated?i/2:i%2):i/filterColumns();
                int y=controlTop()+section.slotsY()+row*(tank?25:18)-functionScroll;
                if(y>=controlTop()&&y+17<=controlBottom())move(p.slots().get(i),controlsX+column*(tank?controlsWidth/2:18),y);
            }
        }
    }
    private void renderFunctions(GuiGraphics g){
        int edge=controlsX+controlsWidth;
        g.enableScissor(controlsX-2,controlTop(),edge,controlBottom());
        for(var section:panels){var p=section.panel();int y=controlTop()+section.y()-functionScroll;
            if(y>=controlBottom()||y+section.height()<=controlTop())continue;
            NativeCharacterOptions.control(g,controlsX,y,controlsWidth,13,false,false);g.drawString(font,net.minecraft.locale.Language.getInstance().getVisualOrder(font.substrByWidth(InspectTheme.face(p.title(),false),controlsWidth-4)),controlsX+2,y+3,InspectTheme.WHITE,false);
            for(var c:functions.captions(p)){int cx=controlsX+GuardianSlotLayout.controlEdge(c.x(),controlsWidth);int cy=y+17+c.y()+5;float scale=Math.min(1f,(float)GuardianSlotLayout.controlWidth(c.x(),c.width(),controlsWidth)/Math.max(1,font.width(InspectTheme.face(c.text().get(),false))));g.pose().pushPose();g.pose().translate(cx,cy,0);g.pose().scale(scale,scale,1);InspectTheme.text(g,c.text().get(),0,0,InspectTheme.MUTED);g.pose().popPose();}
            if(p.kind().equals("cooking")){
                int sy=controlTop()+section.slotsY()-functionScroll;
                for(int i=0;i<3;i++)InspectTheme.text(g,COOKING_LABELS[i],controlsX+i*controlsWidth/3,sy-12,InspectTheme.MUTED);
                if(functions.cookingRequiresWear()){
                    InspectTheme.text(g,"穿戴背包后加工",controlsX,sy+24,InspectTheme.MUTED);
                    continue;
                }
                var progress=functions.cooking(p,minecraft.level.getGameTime());
                for(int i=0;i<2;i++){float amount=i==0?progress.progress():progress.fuel();int by=sy+24+i*16;
                    InspectTheme.text(g,(i==0?"加工 ":"燃料 ")+Math.round(amount*100)+"%",controlsX,by,InspectTheme.MUTED);
                    int bx=controlsX+52,w=controlsWidth-54;g.fill(bx,by+2,bx+w,by+7,0xff18232c);g.fill(bx,by+2,bx+Math.round(w*amount),by+7,i==0?0xff62c3de:0xffe7bc61);
                }
            }else if(p.kind().equals("item_filter")||p.kind().equals("basic_filter")){
                InspectTheme.text(g,BackpackFunctions.storageFilter(p.value())?"按容器内容匹配":BackpackFunctions.tagMode(p.value())?"标签样本":functions.voidFilterOwner(p)!=null?"物品 / 流体样本":"物品样本",controlsX,controlTop()+section.slotsY()-functionScroll-12,InspectTheme.MUTED);
            }else if(p.kind().equals("traveler_collection")||p.kind().equals("refill")){
                InspectTheme.text(g,functions.travelerSampleLabel(p),controlsX,controlTop()+section.slotsY()-functionScroll-12,InspectTheme.MUTED);
            }else if(p.kind().equals("pump")&&functions.fluidFilterCount(p)>0){
                InspectTheme.text(g,"流体过滤",controlsX,controlTop()+section.slotsY()-functionScroll-12,InspectTheme.MUTED);
            }else if(p.kind().equals("tank")){
                var tanks=functions.tanks(p);for(int i=0;i<tanks.size();i++){var tank=tanks.get(i);int x=controlsX+i*controlsWidth/2;int w=controlsWidth/2-4;
                    String name=tank.fluid().isEmpty()?"空":tank.fluid().getHoverName().getString();
                    g.drawString(font,net.minecraft.locale.Language.getInstance().getVisualOrder(font.substrByWidth(InspectTheme.face(name,false),w)),x,y+41,InspectTheme.WHITE,false);
                    g.fill(x,y+55,x+w,y+65,0xff18232c);g.fill(x,y+55,x+(int)(w*Math.clamp(tank.fluid().getAmount()/(float)Math.max(1,tank.capacity()),0,1)),y+65,0xff62c3de);
                    g.pose().pushPose();g.pose().translate(x,y+69,0);float scale=Math.min(1f,w/(float)Math.max(1,font.width(tank.fluid().getAmount()+"/"+tank.capacity()+" mB")));g.pose().scale(scale,scale,1);InspectTheme.text(g,tank.fluid().getAmount()+"/"+tank.capacity()+" mB",0,0,InspectTheme.MUTED);g.pose().popPose();
                }
            }
            else if(Set.of("anvil","smithing","converter","battery").contains(p.kind())){
                String[] names=switch(p.kind()){case "anvil"->ANVIL_LABELS;case "smithing"->SMITHING_LABELS;case "battery"->BATTERY_LABELS;default->DEFAULT_LABELS;};
                int sy=controlTop()+section.slotsY()-functionScroll;
                for(int i=0;i<names.length;i++){float scale=Math.min(1f,(controlsWidth/(float)names.length-2)/Math.max(1,font.width(InspectTheme.face(names[i],false))));g.pose().pushPose();g.pose().translate(controlsX+i*controlsWidth/names.length,sy-12,0);g.pose().scale(scale,scale,1);InspectTheme.text(g,names[i],0,0,InspectTheme.MUTED);g.pose().popPose();}
                if(p.kind().equals("converter")){int count=BackpackUpgradeExtras.recipes(p).size(),pages=Math.max(1,Math.ceilDiv(count,GuardianSlotLayout.recipePageSize(controlsWidth)));String label=(recipePages.getOrDefault(p.key(),0)+1)+" / "+pages;
                    int pager=controlTop()+section.recipePagerY()-functionScroll;
                    float scale=Math.min(1f,(controlsWidth-44f)/Math.max(1,font.width(label)));
                    g.pose().pushPose();g.pose().translate(controlsX+controlsWidth/2f,pager+9,0);g.pose().scale(scale,scale,1);
                    g.drawCenteredString(font,label,0,-4,InspectTheme.MUTED);g.pose().popPose();}
            }
            else if(p.kind().equals("captured_mob")){
                int top=y+60,bottom=top+65;
                if(bottom<=controlTop()||top>=controlBottom())continue;
                var id=(UUID)BackpackFunctions.invoke(p.value(),"id");var entity=capturedPreviews.computeIfAbsent(id,k->{
                    try{var type=net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.get((net.minecraft.resources.ResourceLocation)BackpackFunctions.invoke(p.value(),"entityType"));var created=type.create(minecraft.level);if(created instanceof net.minecraft.world.entity.LivingEntity living){living.load(((net.minecraft.nbt.CompoundTag)BackpackFunctions.invoke(p.value(),"entityNbt")).copy());return Optional.of(living);}}
                    catch(RuntimeException e){com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.warn("Unable to preview captured mob {}",id,e);}return Optional.empty();
                });

                if(entity.isPresent()){var e=entity.get();float scale=Math.min(58/Math.max(.5f,e.getBbHeight()),(controlsWidth-12)/Math.max(.5f,e.getBbWidth()));net.minecraft.client.gui.screens.inventory.InventoryScreen.renderEntityInInventory(g,controlsX+controlsWidth/2f,bottom,scale,new org.joml.Vector3f(),new org.joml.Quaternionf().rotateZ((float)Math.PI),new org.joml.Quaternionf().rotateY((float)Math.PI),e);}
            }
            else if(p.kind().equals("other"))InspectTheme.text(g,"未识别的扩展升级",controlsX,y+38,InspectTheme.MUTED);
        }
        g.disableScissor();
        if(functionHeight>controlBottom()-controlTop()){int h=controlBottom()-controlTop(),thumb=Math.max(12,h*h/functionHeight);int y=controlTop()+(h-thumb)*functionScroll/Math.max(1,functionHeight-h);int x=GuardianSlotLayout.upgradeScrollX(edge);g.fill(x,controlTop(),x+2,controlBottom(),0x553d4752);g.fill(x,y,x+2,y+thumb,0xffd4d2cf);}
    }
    /** Scroll only the side controls; storage and crafting never change pages. */
    public void scrollToUpgrade(String kind){for(var p:panels)if(p.panel().kind().equals(kind)){functionScroll=p.y();reflow();return;}}
    public NonNullList<Slot> displayedSlots(){return layout.all;}
    public boolean isSlotVisible(Slot slot){return visible.contains(slot);}
    public int contentWidth(){return imageWidth;}
    public net.minecraft.client.renderer.Rect2i recipeArea(){return new net.minecraft.client.renderer.Rect2i(margin+3*pitch,craftY+pitch,pitch,pitch);}
    public Optional<Slot> recipeIngredient(double x,double y){return visible.stream().filter(s->s.isActive()&&s.hasItem()&&isHovering(s.x,s.y,16,16,x,y)).findFirst();}
    @Override protected void renderSlot(GuiGraphics g,Slot slot){if(visible.contains(slot)){
        super.renderSlot(g,slot);
        if(layout.storage.contains(slot)){
            var sample=functions.memory(slot.index);if(!sample.isEmpty()){if(!slot.hasItem()){g.renderItem(sample,slot.x,slot.y);g.pose().pushPose();g.pose().translate(0,0,200);g.fill(slot.x,slot.y,slot.x+16,slot.y+16,0xaa17232e);g.pose().popPose();}g.fill(slot.x,slot.y,slot.x+4,slot.y+4,0xff6be1ec);}
            if(functions.noSort(slot.index))g.renderOutline(slot.x-1,slot.y-1,18,18,InspectTheme.GOLD);
        }
        if(functions.trash.selected(slot))g.fill(slot.x,slot.y,slot.x+16,slot.y+16,0x88cc3344);var mixed=mixedFilters.get(slot);if(mixed==null)return;
        var fluid=functions.filterFluid(mixed.owner(),mixed.index());if(fluid.isEmpty())return;
        var properties=net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions.of(fluid.getFluid());var texture=properties.getStillTexture(fluid);
        if(texture!=null){var sprite=minecraft.getTextureAtlas(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS).apply(texture);int color=properties.getTintColor(fluid);g.blit(slot.x,slot.y,0,16,16,sprite,(color>>16&255)/255f,(color>>8&255)/255f,(color&255)/255f,(color>>>24)/255f);}
    }}
    @Override protected void renderTooltip(GuiGraphics g,int x,int y){
        for(var slot:layout.storage)if(visible.contains(slot)&&isHovering(slot.x,slot.y,16,16,x,y)){
            var sample=functions.memory(slot.index);
            if(editMode>0||!slot.hasItem()&&!sample.isEmpty()){
                var lines=new ArrayList<Component>();if(!sample.isEmpty())lines.add(sample.getHoverName());
                if(editMode>0)for(var line:toolbarIcon(editMode==1?5:9).tooltip())for(var text:line.getString().split("\n"))lines.add(Component.literal(text));
                else if(functions.noSort(slot.index))lines.addAll(toolbarIcon(9).tooltip());
                g.renderComponentTooltip(font,lines,x,y);return;
            }
        }
        for(var e:capturedSlots.entrySet())if(visible.contains(e.getKey())&&isHovering(e.getKey().x,e.getKey().y,16,16,x,y)){var p=e.getValue();g.renderComponentTooltip(font,List.of(Component.literal(p.title()),Component.literal("生命 "+BackpackFunctions.invoke(p.value(),"currentHealth")+" / "+BackpackFunctions.invoke(p.value(),"maxHealth")),Component.literal("点击查看与释放")),x,y);return;}
        if(menu.getCarried().isEmpty())for(var e:mixedFilters.entrySet()){
            var slot=e.getKey();if(!visible.contains(slot)||!isHovering(slot.x,slot.y,16,16,x,y))continue;
            var mixed=e.getValue();var fluid=functions.filterFluid(mixed.owner(),mixed.index());
            var name=!fluid.isEmpty()?fluid.getHoverName():slot.hasItem()?slot.getItem().getHoverName():Component.literal("销毁过滤样本");
            g.renderComponentTooltip(font,List.of(name,Component.literal("左键设置物品；持流体容器右键设置流体"),Component.literal("同格物品与流体互斥；空手点击清除")),x,y);return;
        }
        super.renderTooltip(g,x,y);
    }
    @Override public void renderBackground(GuiGraphics g,int x,int y,float dt){NativeCharacterOptions.drawBackdrop(g,width,height);renderBg(g,dt,x,y);session.render(g,width,height);}
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        boolean compact=craftY-hotbarY-pitch<13;
        InspectTheme.text(g,"随身物品",margin,contentTop,InspectTheme.WHITE);
        if(!compact)InspectTheme.text(g,"快捷栏",margin,hotbarY-11,InspectTheme.MUTED);
        InspectTheme.text(g,layout.crafting.size()==4?"合成  2×2":"合成  3×3",
                compact?margin+5*pitch:margin,compact?craftY+pitch:craftY-13,InspectTheme.WHITE);
        InspectTheme.text(g,"→",margin+3*pitch+3,craftY+pitch+5,InspectTheme.MUTED);
        InspectTheme.text(g,"背包  "+layout.storage.size()+" 格",right,contentTop,InspectTheme.WHITE);
        g.fill(margin,contentTop+12,margin+9*pitch-2,contentTop+13,0xff858a94);g.fill(right,contentTop+12,right+columns*pitch-2,contentTop+13,0xff858a94);
        InspectTheme.text(g,"背包升级",controlsX,contentTop,InspectTheme.WHITE);renderFunctions(g);
        NativeCharacterOptions.drawSlots(g,visible,0,0,pitch,gridSlots);
        for(var slot:visible){int size=gridSlots.contains(slot)?pitch-2:16,pad=(size-16)/2;
            if(capturedSlots.containsKey(slot))NativeCharacterOptions.control(g,slot.x-pad+1,slot.y-pad+1,size-2,size-2,false,true);
            if(slot.hasItem()&&!slot.mayPickup(minecraft.player))g.renderOutline(slot.x,slot.y,16,16,InspectTheme.GOLD);
            if(!slot.isActive()&&slot.hasItem()){g.renderItem(slot.getItem(),slot.x,slot.y);g.renderItemDecorations(font,slot.getItem(),slot.x,slot.y);}
        }
        var pageLabel=InspectTheme.face((page+1)+" / "+pages(),false);
        float scale=Math.min(1f,(columns*pitch-42f)/Math.max(1,font.width(pageLabel)));
        g.pose().pushPose();g.pose().translate(right+columns*pitch/2f,footer-13,0);g.pose().scale(scale,scale,1);
        g.drawCenteredString(font,pageLabel,0,-4,InspectTheme.MUTED);g.pose().popPose();
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y){}
    @Override public void render(GuiGraphics g,int x,int y,float dt){
        try{
            if(!layout.sophisticated)functions.beginSlotDraw();
            super.render(g,x,y,dt);
            renderTooltip(g,x,y);
        }finally{
            if(!layout.sophisticated)functions.endSlotDraw();
        }
    }
    @Override protected void containerTick(){
        session.tick();if(++ticks%40==0)refreshBags();
        if(failed)return;
        if(layout.sophisticated&&(Boolean)BackpackFunctions.invoke(menu,"detectSettingsChangeAndReload"))structureDirty=true;
        if(preparedLanguage!=net.minecraft.locale.Language.getInstance()||preparedCaptured!=functions.capturedRevision())structureDirty=true;
        if(!layout.sophisticated&&(preparedUpgrades!=functions.upgradeRevision()||preparedToolSlots!=functions.toolSlotsShown()||preparedSleepingBag!=functions.sleepingBagColor()))structureDirty=true;
        if(structureDirty||preparedState!=menu.getStateId())reflow();
        else{
            BackpackClientAccess.prepare(()->{refreshFunctionButtons();refreshManagement();});
            if(structureDirty)reflow();
        }
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        paintedSlots.clear();if(paint(x,y,button)){pointerDown=true;mixedFluidClick=button;return true;}
        if(button==0)for(var e:capturedSlots.entrySet())if(visible.contains(e.getKey())&&isHovering(e.getKey().x,e.getKey().y,16,16,x,y)){for(var p:panels)if(p.panel().key().equals(e.getValue().key())){functionScroll=p.y();reflow();return true;}}
        if(functions.trash.active())for(var slot:visible)if(isHovering(slot.x,slot.y,16,16,x,y)){functions.trash.choose(slot,button);pointerDown=true;mixedFluidClick=button;return true;}
        if(button==1&&!menu.getCarried().isEmpty())for(var e:mixedFilters.entrySet()){
            var slot=e.getKey();if(!visible.contains(slot)||!slot.isActive()||!isHovering(slot.x,slot.y,16,16,x,y))continue;
            if(functions.clickMixedFluidFilter(e.getValue().owner(),e.getValue().index())){pointerDown=true;mixedFluidClick=button;return true;}
        }
        boolean result=super.mouseClicked(x,y,button);pointerDown=true;return result;
    }
    @Override public boolean mouseReleased(double x,double y,int button){pointerDown=false;if(mixedFluidClick==button){mixedFluidClick=-1;return true;}return super.mouseReleased(x,y,button);}
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){if(ghostDragging)return true;if(editMode>0){paint(x,y,button);return true;}if(functions.trash.active()){for(var slot:visible)if(isHovering(slot.x,slot.y,16,16,x,y))functions.trash.choose(slot,button);return true;}return mixedFluidClick==button||super.mouseDragged(x,y,button,dx,dy);}
    @Override protected void slotClicked(Slot slot,int slotId,int button,net.minecraft.world.inventory.ClickType type){if(editMode>0&&slot!=null&&layout.storage.contains(slot))return;super.slotClicked(slot,slotId,button,type);structureDirty=true;}
    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){if(!pointerDown&&x<imageWidth&&y>=controlTop()&&y<controlBottom()){
        if(x>=controlsX){functionScroll=Math.clamp(functionScroll-(int)Math.signum(dy)*19,0,Math.max(0,functionHeight-(controlBottom()-controlTop())));reflow();return true;}
        if(x>=right){page=Math.clamp(page-(int)Math.signum(dy),0,pages()-1);reflow();return true;}
        }return super.mouseScrolled(x,y,dx,dy);}
    @Override public boolean keyPressed(int key,int scan,int mods){for(var n:nameFields)if(n.box().isFocused()){if(key==org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE||key==org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER){n.box().setFocused(false);return true;}return n.box().keyPressed(key,scan,mods)||n.box().canConsumeInput();}if(com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys.matches(com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys.UP,key,scan)){functionScroll=Math.max(0,functionScroll-38);reflow();return true;}if(com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys.matches(com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys.DOWN,key,scan)){functionScroll+=38;reflow();return true;}return session.key(key,scan,mods)||super.keyPressed(key,scan,mods);}
    public void finishInventory(){if(minecraft.player!=null)minecraft.player.closeContainer();}
    @Override public void removed(){invalidateGhostTargets();functions.trash.cancel();if(layout.sophisticated)BackpackFunctions.invoke(menu,"setUpgradeChangeListener",(Object)null);for(var e:positions.entrySet()){var s=(GuardianSlotAccessor)e.getKey();s.destiny2mod$setX(e.getValue()[0]);s.destiny2mod$setY(e.getValue()[1]);}positions.clear();super.removed();}
    /** Called by the optional mod's actual recipe response, whose default handler only accepts its own Screen. */
    public void travelerRecipe(net.minecraft.resources.ResourceLocation id,net.minecraft.world.item.ItemStack output){
        // Only the Traveler 3x3 upgrade owns this response. The vanilla 2x2 extension has its own sync.
        if(layout.sophisticated||layout.crafting.size()!=9||layout.result==null)return;
        var result=(net.minecraft.world.inventory.ResultContainer)layout.result.container;
        result.setRecipeUsed(minecraft.level.getRecipeManager().byKey(id).orElse(null));
        result.setItem(0,output);
    }
}

