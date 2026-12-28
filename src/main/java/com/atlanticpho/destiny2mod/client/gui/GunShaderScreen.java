package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.client.skin.*;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.network.*;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;
import java.util.*;

/** Weapon Appearance shader slot: hover grid, secondary-click preview, held primary-click apply. */
public final class GunShaderScreen extends Screen implements GuardianMenuSession.Child {
    @Override public Screen parent(){return parent;}
    // Explicit MC input adaptation, not a decoded Destiny UI duration.
    static final long APPLY_HOLD_MILLIS=600;
    private static final int COLUMNS=5,PAGE_SIZE=10,GRID_X=94,GRID_Y=218,STEP=38,SIZE=34;
    private static final ShaderCatalog.Entry FACTORY=new ShaderCatalog.Entry("factory","默认着色器","恢复武器的原厂配色。",null,0,"");
    private final Screen parent;private final String weaponId,sourceKey;
    private final java.util.function.Supplier<ItemStack> source;
    private InspectTheme theme;private float yaw=155;private int page;
    private List<ShaderCatalog.Entry> shaders=List.of();
    private final List<ShaderIcon> icons=new ArrayList<>();
    private Button currentSlot,previous,next;
    private String previewed,holding,pendingApply;
    private ShaderIcon holdingIcon;
    private long heldAt;
    private NativeVendorWidgets.ActionProgress actionTrack;
    private boolean gridOpen,favoriteKeyDown;
    private double pointerX=-1,pointerY=-1;
    public GunShaderScreen(Screen parent,ItemStack stack){
        this(parent,stack,null,()->{var player=net.minecraft.client.Minecraft.getInstance().player;return player==null?ItemStack.EMPTY:player.getMainHandItem();});
    }
    public GunShaderScreen(Screen parent,ItemStack stack,String sourceKey,java.util.function.Supplier<ItemStack> source){
        super(Component.literal("武器外观"));this.parent=parent;weaponId=ShotContext.weaponId(stack);this.sourceKey=sourceKey;this.source=source;
    }
    private ItemStack gun(){var stack=source.get();return stack==null?ItemStack.EMPTY:stack;}
    private boolean canApply(){return sourceKey==null||ArmoryClient.ready();}
    private String applied(){return gun().getOrDefault(ModDataComponents.GUN_SKIN.get(),"factory");}
    private ItemStack withShader(String shader){var copy=gun().copy();if(shader.equals("factory"))copy.remove(ModDataComponents.GUN_SKIN.get());else copy.set(ModDataComponents.GUN_SKIN.get(),shader);return copy;}
    private ItemStack preview(){return previewed==null?gun():withShader(previewed);}
    private ShaderCatalog.Entry entry(String id){return shaders.stream().filter(s->s.id().equals(id)).findFirst().orElse(FACTORY);}
    @Override protected void init(){
        cancelHold();
        theme=new InspectTheme(width,height);var all=new ArrayList<ShaderCatalog.Entry>();all.add(FACTORY);all.addAll(ShaderCatalog.entries());shaders=List.copyOf(all);
        page=Math.clamp(page,0,Math.max(0,(shaders.size()-1)/PAGE_SIZE));icons.clear();
        currentSlot=addRenderableWidget(new Button(theme.x(40),theme.y(218),Math.round(42*theme.scale),Math.round(42*theme.scale),Component.literal("着色器"),b->{gridOpen=!gridOpen;visibility();},supplier->supplier.get()){
            @Override protected void renderWidget(GuiGraphics g,int mx,int my,float partial){
                drawIcon(g,entry(applied()),getX(),getY(),42,isHoveredOrFocused()||gridOpen,true,false);
            }
        });
        int end=Math.min(shaders.size(),page*PAGE_SIZE+PAGE_SIZE);
        for(int i=page*PAGE_SIZE;i<end;i++){
            int local=i-page*PAGE_SIZE;var icon=new ShaderIcon(shaders.get(i),GRID_X+(local%COLUMNS)*STEP,GRID_Y+(local/COLUMNS)*STEP);
            icons.add(icon);addRenderableWidget(icon);
        }
        previous=addRenderableWidget(theme.button("‹",94,304,26,17,b->{cancelHold();page--;rebuildWidgets();}));
        next=addRenderableWidget(theme.button("›",250,304,26,17,b->{cancelHold();page++;rebuildWidgets();}));
        addRenderableWidget(theme.button("返回",566,344,50,13,b->onClose()));visibility();
    }
    private void visibility(){
        for(var icon:icons)icon.visible=gridOpen;
        previous.visible=next.visible=gridOpen&&shaders.size()>PAGE_SIZE;previous.active=page>0;next.active=(page+1)*PAGE_SIZE<shaders.size();
    }
    private static boolean inside(double x,double y,int left,int top,int width,int height){return x>=left&&x<left+width&&y>=top&&y<top+height;}
    private void pointer(double screenX,double screenY){
        pointerX=(screenX-theme.ox)/theme.scale;pointerY=(screenY-theme.oy)/theme.scale;
        if(inside(pointerX,pointerY,40,218,42,42))gridOpen=true;
        else if(gridOpen&&!inside(pointerX,pointerY,38,208,246,shaders.size()>PAGE_SIZE?118:Math.max(1,(icons.size()+COLUMNS-1)/COLUMNS)*STEP+20))gridOpen=false;
        if(holdingIcon!=null&&!holdingIcon.isMouseOver(screenX,screenY))cancelHold();visibility();
    }
    @Override public void mouseMoved(double x,double y){pointer(x,y);super.mouseMoved(x,y);}
    private void togglePreview(String shader){cancelHold();previewed=Objects.equals(previewed,shader)?null:shader;}
    private void cancelHold(){holding=null;holdingIcon=null;heldAt=0;actionTrack=null;}
    private boolean ready(String shader){
        if(shader.equals("factory"))return true;var stack=withShader(shader);var display=TimelessAPI.getGunDisplay(stack).orElse(null);
        return display!=null&&GunSkins.materialFor(stack,display.getBaseModelTexture(),display.getGeoLocation())!=null;
    }

    @Override public void tick(){
        if(weaponId.isEmpty()||!weaponId.equals(ShotContext.weaponId(gun()))||!com.atlanticpho.destiny2mod.item.WeaponShaderService.supports(gun())){onClose();return;}
        if(pendingApply!=null&&pendingApply.equals(applied())){previewed=null;pendingApply=null;}
        if(pendingApply!=null&&sourceKey!=null&&ArmoryClient.ready())pendingApply=null;

        if(holding!=null){
            if(!minecraft.isWindowActive()){cancelHold();return;}
            boolean loaded=ready(holding);
            if(loaded&&Util.getMillis()-heldAt>=APPLY_HOLD_MILLIS){
                if(!holding.equals(applied())&&canApply()){
                    if(sourceKey==null){NetworkHandler.sendToServer(new SkinRequestPacket(weaponId,holding));pendingApply=holding;}
                    else if(ArmoryClient.shader(weaponId,holding,sourceKey))pendingApply=holding;
                }
                cancelHold();
            }
        }
    }
    @Override public boolean mouseReleased(double x,double y,int button){if(button==0&&holding!=null){cancelHold();return true;}return super.mouseReleased(x,y,button);}
    @Override public boolean keyPressed(int key,int scan,int modifiers){
        if(key==GLFW.GLFW_KEY_ESCAPE&&previewed!=null){previewed=null;cancelHold();return true;}
        if(key==GLFW.GLFW_KEY_F){
            if(favoriteKeyDown)return true;favoriteKeyDown=true;
            var hovered=icons.stream().filter(i->i.visible&&(inside(pointerX,pointerY,Math.round((i.getX()-theme.ox)/theme.scale),Math.round((i.getY()-theme.oy)/theme.scale),SIZE,SIZE)||i.isFocused())).findFirst().orElse(null);
            if(hovered!=null&&!hovered.entry.id().equals("factory")){ShaderFavorites.toggle(hovered.entry.id());cancelHold();rebuildWidgets();return true;}
        }
        return super.keyPressed(key,scan,modifiers);
    }
    @Override public boolean keyReleased(int key,int scan,int modifiers){if(key==GLFW.GLFW_KEY_F)favoriteKeyDown=false;return super.keyReleased(key,scan,modifiers);}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        var stack=preview();theme.background(g,width,height,stack);theme.preview(g,stack,yaw);theme.push(g);
        InspectTheme.heading(g,"武器外观",40,99,1.15f,235);
        InspectTheme.section(g,"武器装饰",40,186,238);
        InspectTheme.text(g,"着色器",40,203,InspectTheme.MUTED);
        if(gridOpen){
            int rows=Math.max(1,(icons.size()+COLUMNS-1)/COLUMNS);g.fill(89,212,280,GRID_Y+rows*STEP+4,0xdf23252e);g.renderOutline(89,212,191,rows*STEP+10,0x88797a85);
            if(shaders.size()>PAGE_SIZE)InspectTheme.text(g,(page+1)+" / "+((shaders.size()+PAGE_SIZE-1)/PAGE_SIZE),157,308,InspectTheme.MUTED);
        }
        InspectTheme.text(g,entry(applied()).name(),40,270,InspectTheme.WHITE);
        if(previewed!=null){
            InspectTheme.text(g,"预览 · "+entry(previewed).name(),320,304,InspectTheme.WHITE);
            var display=TimelessAPI.getGunDisplay(stack).orElse(null);
            boolean failed=display!=null&&GunSkins.failed(stack,display.getBaseModelTexture(),display.getGeoLocation());
            boolean loaded="factory".equals(previewed)||!failed&&display!=null&&GunSkins.materialFor(stack,display.getBaseModelTexture(),display.getGeoLocation())!=null;
            String status=failed?"此武器的染色资源暂不可用":loaded?"":"正在载入着色器…";
            if(!status.isEmpty())InspectTheme.text(g,status,320,318,InspectTheme.MUTED);
        }
        InspectTheme.text(g,"鼠标拖动  旋转",40,346,InspectTheme.MUTED);
        if(previewed!=null)InspectTheme.text(g,"Esc  结束预览",406,346,InspectTheme.MUTED);
        theme.pop(g);super.render(g,mx,my,partial);
        var hovered=icons.stream().filter(i->i.visible&&i.isHoveredOrFocused()).findFirst().orElse(null);
        if(hovered!=null)tooltip(g,hovered.entry);
        else if(currentSlot.isHoveredOrFocused())tooltip(g,entry(applied()));
    }
    private static int rarityColor(int rarity){return switch(rarity){case 3->0xff386242;case 4->0xff3d607b;case 5->0xff563f66;case 6->0xffaa8e30;default->0xff55545a;};}
    private void tooltip(GuiGraphics g,ShaderCatalog.Entry shader){
        var font=minecraft.font;var lines=font.split(InspectTheme.face(shader.description(),false),188);
        int panelHeight=65+lines.size()*10+(shader.id().equals("factory")?0:12);
        theme.push(g);g.pose().translate(0,0,500);
        int x=94,y=Math.max(81,208-panelHeight);
        g.fill(x,y,x+200,y+panelHeight,0xf0151720);g.fill(x,y,x+200,y+31,rarityColor(shader.rarity()));g.fill(x,y,x+200,y+1,0xffd4cbdc);
        InspectTheme.heading(g,shader.name(),x+8,y+7,1.05f,183);InspectTheme.text(g,shader.rarityName().isEmpty()?"着色器":shader.rarityName()+"  /  着色器",x+8,y+20,0xffd8d3de);
        int row=y+37;for(var line:lines){g.drawString(font,line,x+8,row,InspectTheme.WHITE,false);row+=10;}
        boolean current=shader.id().equals(applied());
        InspectTheme.text(g,current?"已应用":"按住鼠标左键  应用",x+8,row+3,current?InspectTheme.GOLD:InspectTheme.WHITE);
        InspectTheme.text(g,"鼠标右键  "+(shader.id().equals(previewed)?"结束预览":"预览"),x+8,row+14,InspectTheme.WHITE);
        if(!shader.id().equals("factory"))InspectTheme.text(g,"F  "+(ShaderFavorites.contains(shader.id())?"取消收藏":"收藏"),x+8,row+25,InspectTheme.MUTED);
        if(holding!=null&&holding.equals(shader.id())){
            if(actionTrack==null||!actionTrack.current())actionTrack=NativeVendorWidgets.ActionProgress.itemAction();
            actionTrack.drawHeld(g,x,y+panelHeight,200,(Util.getMillis()-heldAt)/(float)APPLY_HOLD_MILLIS);
        }
        g.pose().popPose();g.flush();
    }
    private void drawIcon(GuiGraphics g,ShaderCatalog.Entry shader,int x,int y,int size,boolean hover,boolean applied,boolean preview){
        g.pose().pushPose();g.pose().translate(x,y,50);g.pose().scale(theme.scale,theme.scale,1);
        g.fill(0,0,size,size,0xff41434a);
        if(shader.icon()!=null)g.blit(shader.icon(),1,1,size-2,size-2,0,0,1,1,1,1);
        else{g.fill(3,3,size-3,size-3,0xff36383d);var text=InspectTheme.face(shader.id().equals("factory")?"默认":"?",false);g.drawString(minecraft.font,text,(size-minecraft.font.width(text))/2,(size-8)/2,InspectTheme.MUTED,false);}
        g.renderOutline(0,0,size,size,hover?InspectTheme.WHITE:applied?InspectTheme.GOLD:0xffaaa6b0);
        if(hover||preview)g.renderOutline(-2,-2,size+4,size+4,preview?0xffefebf3:0xffd2ccd8);
        if(applied)g.fill(2,size-4,size-2,size-2,InspectTheme.GOLD);
        if(ShaderFavorites.contains(shader.id())){
            g.fill(size-11,1,size-1,11,0xbb191b20);g.drawString(minecraft.font,Component.literal("★"),size-10,1,InspectTheme.WHITE,false);
        }
        g.pose().popPose();
    }
    private final class ShaderIcon extends Button {
        private final ShaderCatalog.Entry entry;
        ShaderIcon(ShaderCatalog.Entry entry,int x,int y){
            super(theme.x(x),theme.y(y),Math.round(SIZE*theme.scale),Math.round(SIZE*theme.scale),Component.literal(entry.name()),b->togglePreview(entry.id()),Button.DEFAULT_NARRATION);this.entry=entry;
        }
        @Override public boolean mouseClicked(double x,double y,int button){
            if(!active||!visible||!isMouseOver(x,y))return false;
            if(button==1){togglePreview(entry.id());playDownSound(minecraft.getSoundManager());return true;}
            if(button==0){cancelHold();previewed=null;if(canApply()&&!entry.id().equals(applied())){holding=entry.id();holdingIcon=this;heldAt=Util.getMillis();ready(holding);}return true;}
            return false;
        }
        @Override protected void renderWidget(GuiGraphics g,int mx,int my,float partial){
            drawIcon(g,entry,getX(),getY(),SIZE,isHoveredOrFocused(),entry.id().equals(applied()),entry.id().equals(previewed));
        }
    }
    @Override public void renderBackground(GuiGraphics g,int x,int y,float partial){}
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){cancelHold();previewed=null;minecraft.setScreen(parent);}
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){
        if(button==0&&x>=theme.x(300)&&y>=theme.y(78)&&y<theme.y(300)){yaw+=(float)(dx/theme.scale)*.6f;return true;}
        return super.mouseDragged(x,y,button,dx,dy);
    }
}
