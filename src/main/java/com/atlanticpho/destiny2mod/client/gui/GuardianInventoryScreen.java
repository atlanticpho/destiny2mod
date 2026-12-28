package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.mixin.client.GuardianSlotAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;

/** The player's actual vanilla menu: standard drag, split, quick-move and crafting semantics. */
public final class GuardianInventoryScreen extends AbstractContainerScreen<InventoryMenu> implements GuardianMenuSession.Owner {
    private final GuardianMenuSession session;
    @Override public GuardianMenuSession session(){return session;}
    private int[][] original;
    private java.util.List<GuardianBackpacks.Entry> backpacks=java.util.List.of();
    private final java.util.List<net.minecraft.client.gui.components.Button> backpackButtons=new java.util.ArrayList<>();
    private int backpackPage,backpackTicks;
    private int pitch,utilityX,inventoryY,hotbarY,equipmentY,bagY;

    public GuardianInventoryScreen(GuardianMenuSession session){
        super(Minecraft.getInstance().player.inventoryMenu,Minecraft.getInstance().player.getInventory(),Component.literal("物品栏"));this.session=session;
    }
    @Override protected void init(){
        var canvas=new InspectTheme(width,height);
        var bounds=GuardianSlotLayout.inventory(width,canvas.y(58),canvas.y(339));
        pitch=bounds.pitch();utilityX=10*pitch+16;imageWidth=bounds.width();imageHeight=bounds.height();
        super.init();leftPos=bounds.left();topPos=bounds.top();
        inventoryY=17;hotbarY=inventoryY+3*pitch+14;equipmentY=inventoryY+2*pitch+30;bagY=hotbarY+pitch+14;
        if(original==null){original=new int[menu.slots.size()][2];for(int i=0;i<original.length;i++){original[i][0]=menu.slots.get(i).x;original[i][1]=menu.slots.get(i).y;}}
        for(int i=0;i<menu.slots.size();i++)move(i,-10000,-10000);
        for(int i=9;i<36;i++)grid(i,(i-9)%9*pitch,inventoryY+(i-9)/9*pitch);
        for(int i=36;i<45;i++)grid(i,(i-36)*pitch,hotbarY);
        for(int i=1;i<=4;i++)grid(i,utilityX+(i-1)%2*pitch,inventoryY+(i-1)/2*pitch);
        grid(0,utilityX+3*pitch,inventoryY+pitch/2);
        for(int i=5;i<=8;i++)grid(i,utilityX+(i-5)*pitch,equipmentY);
        grid(45,utilityX+4*pitch,equipmentY);
        session.widgets(this,b->addRenderableWidget(b));session.refresh();
        refreshBackpacks(true);
    }
    private void refreshBackpacks(boolean force){
        var updated=GuardianBackpacks.entries(minecraft.player);
        if(!force&&updated.size()==backpacks.size()){
            boolean unchanged=true;
            for(int i=0;i<updated.size();i++){
                var a=updated.get(i);var b=backpacks.get(i);
                if(!a.key().equals(b.key())||!a.unavailableReason().equals(b.unavailableReason())
                        ||!a.location().equals(b.location())||!net.minecraft.world.item.ItemStack.matches(a.icon(),b.icon())){
                    unchanged=false;break;
                }
            }
            if(unchanged)return;
        }
        backpacks=updated;
        backpackButtons.forEach(this::removeWidget);backpackButtons.clear();
        int perPage=6;backpackPage=Math.clamp(backpackPage,0,Math.max(0,(backpacks.size()-1)/perPage));
        for(int i=backpackPage*perPage;i<Math.min(backpacks.size(),backpackPage*perPage+perPage);i++){
            var entry=backpacks.get(i);var button=new BackpackButton(leftPos+i%perPage*26,topPos+bagY,entry);
            button.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(entry.icon().getHoverName().getString()+" · "+entry.location()+"\n"+(entry.unavailableReason().isEmpty()?"打开背包":entry.unavailableReason()))));
            button.active=entry.unavailableReason().isEmpty();backpackButtons.add(button);addRenderableWidget(button);
        }
        if(backpacks.size()>perPage){
            var prev=new BagPageButton(leftPos+6*26,topPos+bagY,"‹",b->{backpackPage--;refreshBackpacks(true);});prev.active=backpackPage>0;
            var next=new BagPageButton(leftPos+7*26,topPos+bagY,"›",b->{backpackPage++;refreshBackpacks(true);});next.active=(backpackPage+1)*perPage<backpacks.size();
            backpackButtons.add(prev);backpackButtons.add(next);addRenderableWidget(prev);addRenderableWidget(next);
        }
    }
    private final class BagPageButton extends net.minecraft.client.gui.components.Button {
        BagPageButton(int x,int y,String label,OnPress action){super(x,y,22,22,InspectTheme.face(label,false),action,DEFAULT_NARRATION);}
        @Override protected void renderWidget(GuiGraphics g,int mx,int my,float dt){NativeCharacterOptions.control(g,getX(),getY(),width,height,isHoveredOrFocused(),false);g.drawCenteredString(font,getMessage(),getX()+width/2,getY()+7,active?InspectTheme.WHITE:InspectTheme.MUTED);}
    }
    private final class BackpackButton extends net.minecraft.client.gui.components.Button {
        private final GuardianBackpacks.Entry entry;
        BackpackButton(int x,int y,GuardianBackpacks.Entry entry){super(x,y,22,22,entry.icon().getHoverName(),b->GuardianBackpacks.open(entry,session),DEFAULT_NARRATION);this.entry=entry;}
        @Override protected void renderWidget(GuiGraphics g,int mx,int my,float dt){
            NativeCharacterOptions.control(g,getX(),getY(),width,height,isHoveredOrFocused(),false);
            g.renderItem(entry.icon(),getX()+3,getY()+3);
        }
    }
    private void grid(int i,int x,int y){int pad=GuardianSlotLayout.inset(pitch);move(i,x+pad,y+pad);}
    public net.minecraft.client.renderer.Rect2i recipeArea(){return new net.minecraft.client.renderer.Rect2i(utilityX+2*pitch,inventoryY+pitch/2,pitch,pitch);}
    public java.util.Optional<Slot> recipeIngredient(double x,double y){return menu.slots.stream().filter(s->s.isActive()&&s.hasItem()&&isHovering(s.x,s.y,16,16,x,y)).findFirst();}
    @Override protected boolean isHovering(int x,int y,int w,int h,double mx,double my){
        if(w!=16||h!=16)return super.isHovering(x,y,w,h,mx,my);
        int pad=GuardianSlotLayout.inset(pitch)-1;
        return super.isHovering(x-pad,y-pad,pitch-2,pitch-2,mx,my);
    }
    private void move(int i,int x,int y){var slot=(GuardianSlotAccessor)menu.slots.get(i);slot.destiny2mod$setX(x);slot.destiny2mod$setY(y);}
    public void finishInventory(){if(minecraft.player!=null)minecraft.player.closeContainer();}
    @Override public void removed(){
        if(original!=null){for(int i=0;i<original.length;i++)move(i,original[i][0],original[i][1]);original=null;}
        super.removed();
    }
    @Override protected void containerTick(){session.tick();if(++backpackTicks%20==0)refreshBackpacks(false);}
    @Override public void renderBackground(GuiGraphics g,int x,int y,float dt){
        NativeCharacterOptions.drawBackdrop(g,width,height);renderBg(g,dt,x,y);session.render(g,width,height);
    }
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        heading(g,"随身物品",0,0,9*pitch-2);
        InspectTheme.text(g,"快捷栏",leftPos,topPos+hotbarY-12,InspectTheme.MUTED);
        heading(g,"合成  2×2",utilityX,0,5*pitch-2);
        InspectTheme.text(g,"原版护甲",leftPos+utilityX,topPos+equipmentY-14,InspectTheme.MUTED);
        InspectTheme.text(g,"副手",leftPos+utilityX+4*pitch,topPos+equipmentY-14,InspectTheme.MUTED);
        if(!backpacks.isEmpty())InspectTheme.text(g,"背包",leftPos,topPos+bagY-12,InspectTheme.MUTED);
        NativeCharacterOptions.drawSlots(g,menu.slots,leftPos,topPos,pitch,null);
        InspectTheme.text(g,"→",leftPos+utilityX+2*pitch+3,topPos+inventoryY+pitch/2+4,InspectTheme.MUTED);
    }
    private void heading(GuiGraphics g,String text,int x,int y,int w){InspectTheme.text(g,text,leftPos+x,topPos+y,InspectTheme.WHITE);g.fill(leftPos+x,topPos+y+12,leftPos+x+w,topPos+y+13,0xff858a94);}
    @Override protected void renderLabels(GuiGraphics g,int x,int y){}
    @Override public void render(GuiGraphics g,int x,int y,float dt){super.render(g,x,y,dt);renderTooltip(g,x,y);}
    @Override public boolean keyPressed(int key,int scan,int mods){return session.key(key,scan,mods)||super.keyPressed(key,scan,mods);}
}
