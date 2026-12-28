package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.mixin.client.GuardianCreativeAccessor;
import com.atlanticpho.destiny2mod.mixin.client.GuardianSlotAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import java.util.*;

/** Destiny presentation; item selection, search and creative transactions remain vanilla-owned. */
public final class GuardianCreativeInventoryScreen extends CreativeModeInventoryScreen implements GuardianMenuSession.Owner {
    private final GuardianMenuSession session;
    static final class Captions {
        private record Caption(String text,net.minecraft.util.FormattedCharSequence sequence){}
        private static final Map<CreativeModeTab,Caption> captions=new IdentityHashMap<>();
        private static net.minecraft.locale.Language language;
        private static int captionWidth;
        private static net.minecraft.util.FormattedCharSequence caption(CreativeModeTab tab,Component title,int width){
            var active=net.minecraft.locale.Language.getInstance();
            if(language!=active||captionWidth!=width){
                captions.clear();language=active;captionWidth=width;
            }
            String text=title.getString();
            var result=captions.get(tab);
            if(result==null||!result.text().equals(text)){
                var line=Minecraft.getInstance().font.substrByWidth(InspectTheme.face(text,false),width-28);
                result=new Caption(text,active.getVisualOrder(line));
                captions.put(tab,result);
            }
            return result.sequence();
        }
        static void clearCaptions(){captions.clear();language=null;}
    }

    // Compute the initial sidebar a category at a time, without opening a
    // menu or installing any container on the player's inventory.
    public static int initialCapacity(){
        var window=Minecraft.getInstance().getWindow();
        var canvas=new InspectTheme(window.getGuiScaledWidth(),window.getGuiScaledHeight());
        return capacity(canvas.y(58),canvas.y(339));
    }
    private static int capacity(int top,int footer){return Math.max(1,(footer-31-(top+16))/23);}
    public static void prepareCaption(CreativeModeTab tab){
        int width=Math.clamp(Minecraft.getInstance().getWindow().getGuiScaledWidth()/4,96,155);
        GuardianMenuSession.prepareGlyphs(Captions.caption(tab,tab.getDisplayName(),width));
    }
    @Override public GuardianMenuSession session(){return session;}
    private final List<Button> categories=new ArrayList<>();
    private int categoryScroll,hotbarGap,bodyTop,footer,pitch,categoryWidth,scrollX,scrollY,scrollHeight;
    private boolean draggingScroll;
    private CreativeModeTab arrangedTab;
    private net.minecraft.world.inventory.Slot arrangedFirst;
    public GuardianCreativeInventoryScreen(GuardianMenuSession session){super(Minecraft.getInstance().player,Minecraft.getInstance().level.enabledFeatures(),Minecraft.getInstance().options.operatorItemsTab().get());this.session=session;}
    @Override protected void slotClicked(net.minecraft.world.inventory.Slot slot,int index,int button,net.minecraft.world.inventory.ClickType action){
        boolean picking=action==net.minecraft.world.inventory.ClickType.PICKUP&&getMenu().getCarried().isEmpty();
        super.slotClicked(slot,index,button,action);
        if(picking)com.atlanticpho.destiny2mod.client.render.WeaponResourcePreparation.creativePickup(getMenu().getCarried());
    }
    private GuardianCreativeAccessor access(){return (GuardianCreativeAccessor)(Object)this;}
    @Override protected void init(){super.init();
        for(var child:List.copyOf(children()))if(child instanceof Button button&&(button.getMessage().getString().equals("<")||button.getMessage().getString().equals(">")))removeWidget(button);
        var canvas=new InspectTheme(width,height);
        bodyTop=canvas.y(58);footer=canvas.y(339);categoryWidth=Math.clamp(width/4,96,155);
        var bounds=GuardianSlotLayout.creative(width,bodyTop,footer,categoryWidth);
        pitch=bounds.pitch();hotbarGap=bounds.creativeGap();
        imageWidth=bounds.width();imageHeight=bounds.height();leftPos=bounds.left();topPos=bounds.top();
        scrollX=leftPos+9*pitch+13;scrollY=topPos+24;scrollHeight=5*pitch-3;
        session.widgets(this,b->addRenderableWidget(b));session.refresh();categories.clear();
        for(var tab:CreativeModeTabs.tabs()){
            var button=new Button(14,0,categoryWidth,21,tab.getDisplayName(),b->select(tab),java.util.function.Supplier::get){
                @Override protected void renderWidget(GuiGraphics g,int mx,int my,float dt){
                    boolean selected=GuardianCreativeAccessor.destiny2mod$selectedTab()==tab;
                    NativeCharacterOptions.control(g,getX(),getY(),width,height,isHoveredOrFocused(),selected);

                    g.renderItem(tab.getIconItem(),getX()+5,getY()+2);
                    g.drawString(font,Captions.caption(tab,getMessage(),width),getX()+25,getY()+7,selected?InspectTheme.WHITE:InspectTheme.MUTED,false);
                }
            };categories.add(button);addRenderableWidget(button);
        }
        addRenderableWidget(new Button(14,footer-24,categoryWidth,18,InspectTheme.face("随身物品与背包",false),b->{minecraft.player.closeContainer();minecraft.setScreen(new GuardianInventoryScreen(session));},java.util.function.Supplier::get){
            @Override protected void renderWidget(GuiGraphics g,int mx,int my,float dt){NativeCharacterOptions.control(g,getX(),getY(),width,height,isHoveredOrFocused(),false);g.drawCenteredString(font,getMessage(),getX()+width/2,getY()+5,InspectTheme.WHITE);}
        });layout();
    }
    private void select(CreativeModeTab tab){access().destiny2mod$selectTab(tab);layout();}
    private void layoutCategories(){
        int capacity=capacity(bodyTop,footer);categoryScroll=Math.clamp(categoryScroll,0,Math.max(0,categories.size()-capacity));
        for(int i=0;i<categories.size();i++){var button=categories.get(i);button.setY(bodyTop+16+(i-categoryScroll)*23);button.visible=i>=categoryScroll&&i<categoryScroll+capacity;}
        }
    private void layout(){
        layoutCategories();
        var tab=GuardianCreativeAccessor.destiny2mod$selectedTab();
        arrangedTab=tab;
        arrangedFirst=menu.slots.getFirst();
        boolean inventory=tab.getType()==CreativeModeTab.Type.INVENTORY;
        int inset=GuardianSlotLayout.inset(pitch),firstX=8+inset,firstY=Math.min(24,imageHeight-6*pitch-hotbarGap)+inset;
        for(int i=0;i<menu.slots.size();i++){
            // Keep vanilla wrappers, destroy slot and tab-specific click handling.
            int x=-2000,y=-2000;
            if(!inventory||i>=36&&i<45){
                x=firstX+i%9*pitch;
                y=firstY+(inventory||i>=45?5*pitch+hotbarGap:i/9*pitch);
            }else if(i>=9&&i<36){
                x=firstX+(i-9)%9*pitch;y=firstY+pitch+hotbarGap+(i-9)/9*pitch;
            }else if(i>=5){
                x=firstX+(i<9?i-5:i==45?5:8)*pitch;y=firstY;
            }
            var slot=(GuardianSlotAccessor)menu.slots.get(i);
            slot.destiny2mod$setX(x);slot.destiny2mod$setY(y);
        }
        var search=access().destiny2mod$searchBox();if(search!=null){search.setX(leftPos+7);search.setY(topPos+8);search.setWidth(imageWidth-18);search.setHeight(12);search.setBordered(false);}
    }
    @Override public void renderBackground(GuiGraphics g,int x,int y,float dt){NativeCharacterOptions.drawBackdrop(g,width,height);session.render(g,width,height);renderBg(g,dt,x,y);}
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        var tab=GuardianCreativeAccessor.destiny2mod$selectedTab();
        InspectTheme.text(g,"创造物品 · 分类",14,bodyTop,InspectTheme.WHITE);
        NativeCharacterOptions.control(g,leftPos,topPos+1,imageWidth,21,false,false);
        var search=access().destiny2mod$searchBox();
        if(search!=null&&search.isVisible()){
            if(search.getValue().isEmpty()&&!search.isFocused())InspectTheme.text(g,"搜索物品…",leftPos+7,topPos+8,InspectTheme.MUTED);search.render(g,mx,my,dt);
        }else{InspectTheme.text(g,tab.getType()==CreativeModeTab.Type.INVENTORY?"随身装备与物品":tab.getDisplayName().getString(),leftPos+7,topPos+8,InspectTheme.WHITE);InspectTheme.text(g,"⌕ 搜索",leftPos+imageWidth-49,topPos+8,InspectTheme.MUTED);}
        NativeCharacterOptions.drawSlots(g,menu.slots,leftPos,topPos,pitch,null);
        if(hotbarGap>=12)InspectTheme.text(g,"快捷栏",leftPos+7,topPos+5*pitch+25,InspectTheme.MUTED);
        if(tab.getType()!=CreativeModeTab.Type.INVENTORY){
            g.fill(scrollX,scrollY,scrollX+3,scrollY+scrollHeight,0x66303e4b);int h=thumbHeight();
            int y=scrollY+Math.round(access().destiny2mod$scroll()*(scrollHeight-h));g.fill(scrollX,y,scrollX+3,y+h,0xffd5d6d7);
        }else if(hotbarGap>=12){
            InspectTheme.text(g,"护甲",leftPos+9,topPos+25+pitch,InspectTheme.MUTED);
            InspectTheme.text(g,"副手",leftPos+9+5*pitch,topPos+25+pitch,InspectTheme.MUTED);
            InspectTheme.text(g,"销毁",leftPos+9+8*pitch,topPos+25+pitch,InspectTheme.MUTED);
        }
        if(categories.size()*23>footer-bodyTop-47){g.fill(14+categoryWidth+4,bodyTop+16,14+categoryWidth+6,footer-31,0x55333e4a);int visible=Math.max(1,(footer-bodyTop-47)/23);int h=Math.max(12,(footer-bodyTop-47)*visible/categories.size());int y=bodyTop+16+(footer-bodyTop-47-h)*categoryScroll/Math.max(1,categories.size()-visible);g.fill(14+categoryWidth+4,y,14+categoryWidth+6,y+h,0xffafb3b9);}
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y){}
    @Override protected boolean checkTabClicked(CreativeModeTab tab,double x,double y){return false;}
    @Override protected boolean checkTabHovering(GuiGraphics g,CreativeModeTab tab,int x,int y){return false;}
    @Override protected boolean insideScrollbar(double x,double y){return false;}
    @Override public void render(GuiGraphics g,int x,int y,float dt){
        // Vanilla can switch tabs from search or replace inventory wrappers.
        if(arrangedTab!=GuardianCreativeAccessor.destiny2mod$selectedTab()||arrangedFirst!=menu.slots.getFirst())layout();
        super.render(g,x,y,dt);
    }
    @Override public void containerTick(){super.containerTick();session.tick();}
    @Override protected boolean isHovering(int x,int y,int w,int h,double mx,double my){
        if(w!=16||h!=16)return super.isHovering(x,y,w,h,mx,my);
        int pad=GuardianSlotLayout.inset(pitch)-1;
        return super.isHovering(x-pad,y-pad,pitch-2,pitch-2,mx,my);
    }
    private double grab;
    private int thumbHeight(){return menu.canScroll()?Math.max(13,scrollHeight*45/Math.max(45,menu.items.size())):scrollHeight;}
    private void scroll(double y){
        int travel=scrollHeight-thumbHeight();if(travel<=0)return;
        float value=(float)Math.clamp((y-scrollY-grab)/travel,0,1);
        access().destiny2mod$scroll(value);menu.scrollTo(value);
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        if(button==0&&x>=scrollX-3&&x<=scrollX+8&&y>=scrollY&&y<=scrollY+scrollHeight&&menu.canScroll()&&GuardianCreativeAccessor.destiny2mod$selectedTab().getType()!=CreativeModeTab.Type.INVENTORY){draggingScroll=true;
            int h=thumbHeight();double offset=y-scrollY-access().destiny2mod$scroll()*(scrollHeight-h);
            if(offset>=0&&offset<h)grab=offset;
            else{grab=h*.5;scroll(y);}
            return true;}
        if(button==0&&x>=leftPos&&x<leftPos+imageWidth&&y>=topPos&&y<topPos+22&&!access().destiny2mod$searchBox().isVisible()){select(CreativeModeTabs.searchTab());return true;}
        return super.mouseClicked(x,y,button);
    }
    @Override public boolean mouseReleased(double x,double y,int button){if(draggingScroll){draggingScroll=false;return true;}return super.mouseReleased(x,y,button);}
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){if(draggingScroll){scroll(y);return true;}return super.mouseDragged(x,y,button,dx,dy);}
    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){if(x<leftPos&&y>=bodyTop&&y<footer-25){categoryScroll-=(int)Math.signum(dy);layoutCategories();return true;}return super.mouseScrolled(x,y,dx,dy);}
    @Override public boolean keyPressed(int key,int scan,int mods){
        var search=access().destiny2mod$searchBox();
        if(!(search!=null&&search.isFocused()&&search.isVisible())&&session.key(key,scan,mods))return true;
        return super.keyPressed(key,scan,mods);
    }
}
