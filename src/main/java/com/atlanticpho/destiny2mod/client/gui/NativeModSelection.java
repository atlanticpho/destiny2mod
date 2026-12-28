package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.collection.CollectionCatalogue;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.ghost.GhostMods;
import com.atlanticpho.destiny2mod.network.*;
import com.atlanticpho.destiny2mod.workshop.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import java.util.List;
import static com.atlanticpho.destiny2mod.client.gui.EquipmentModOverview.*;

/** Inventory bindings for the existing E327 rail, F693 sockets, grid and tooltip.
 * No inferred Ghost-specific CUI coordinates or replacement artwork. */
final class NativeModSelection {
    private final Minecraft mc=Minecraft.getInstance();
    private final NativeCharacterOptions.Card shellCard=new NativeCharacterOptions.Card();
    private final String instance;
    private final boolean ghost;
    private final List<Long> empty;
    private List<Integer> state=List.of();
    private List<Long> keys=List.of();
    private EquipmentInspection.Layout layout;
    private int socket;
    private boolean waiting;
    private ItemStack item=ItemStack.EMPTY;
    private List<ItemStack> rail;
    private String caption;
    NativeModSelection(ItemStack gun){
        ghost=gun==null;
        instance=ghost?CollectionCatalogue.selected(mc.player,"ghost"):ShotContext.weaponId(gun);
        if(ghost){
            var sockets=GhostMods.sockets(mc.player);
            empty=List.copyOf(sockets.subList(0,Math.min(4,sockets.size())));
        }else empty=List.of(2323986101L);
    }
    boolean live(){
        if(mc.player==null||instance.isEmpty()||empty.isEmpty())return false;
        if(ghost)return instance.equals(CollectionCatalogue.selected(mc.player,"ghost"));
        ItemStack found=ItemStack.EMPTY;
        for(var gun:mc.player.getInventory().items){
            if(!instance.equals(ShotContext.weaponId(gun)))continue;
            if(!found.isEmpty())return false;
            found=gun;
        }
        if(!WeaponMods.hasGeneralSlot(found))return false;
        if(found!=item){item=found;layout=null;}
        return true;
    }
    void close(){
        if(ghost)com.atlanticpho.destiny2mod.client.collection.CollectionClient.preview("");
    }
    void open(){
        if(!live())return;
        if(ghost)com.atlanticpho.destiny2mod.client.collection.CollectionClient.preview(instance);
        refresh();
        if(waiting)return;
        waiting=true;
        if(ghost)NetworkHandler.sendToServer(new GhostModRequest(0,0,0));
        else NetworkHandler.sendToServer(new WorkshopRequestPacket(instance,0,Workshop.QUERY,0));
    }
    void ghostState(GhostModState s){
        if(!ghost)return;
        state=List.of(s.revision(),s.xp(),s.tracker(),s.economic(),s.activity());
        waiting=false;
    }
    void weaponState(WorkshopStatePacket s){
        if(ghost||!instance.equals(s.weaponId()))return;
        waiting=false;live();
    }
    private void refresh(){
        layout=GuiRenderResources.inspection();rail=List.of(item);
        caption=ghost?CollectionCatalogue.ENTRIES.get(instance).name():item.getHoverName().getString();
        keys=ghost?GhostMods.options(socket+1).stream().map(d->Integer.toUnsignedLong(d.key()))
                .filter(id->plug(id)!=null).toList()
            :WeaponMods.choices(item).stream().map(WeaponMods.Definition::hash).filter(id->plug(id)!=null).toList();
    }
    private long selectedKey(int index){
        if(ghost)return state.isEmpty()?0:Integer.toUnsignedLong(state.get(index+1));
        var mod=WeaponMods.current(item);return mod==null?0:mod.hash();
    }
    private long imageKey(int index){
        long key=selectedKey(index);return key==0?empty.get(index):key;
    }
    boolean canApply(long id){
        if(waiting||id==0||!keys.contains(id)||id==selectedKey(socket))return false;
        if(!ghost)return WeaponMods.allowed(item,WeaponMods.byHash((int)id));
        if(state.isEmpty())return false;
        var old=GhostMods.get(state.get(socket+1));
        return GhostMods.spent(state)-(old==null?0:old.cost())+GhostMods.get((int)id).cost()<=GhostMods.CAPACITY;
    }
    private int rows(){
        return layout.grid().rows();
    }
    private int hit(EquipmentModOverview panel,int x,int y){
        return panel.displayedChoice(0,socket,x,y,keys.size()+1);
    }
    int choiceCount(){return keys.size()+1;}
    boolean press(EquipmentModOverview panel,int x,int y){
        if(waiting||!live()||layout!=GuiRenderResources.inspection())return false;
        int col=cell(x,y,GRID,TOP,empty.size());
        if(col>=0){socket=col;refresh();return true;}
        int i=hit(panel,x,y);
        if(i<0)return false;
        long key=i==0?0:keys.get(i-1);
        if(i==0?selectedKey(socket)==0:!canApply(key))return true;
        waiting=true;
        if(ghost)NetworkHandler.sendToServer(new GhostModRequest(state.getFirst(),socket+1,(int)key));
        else NetworkHandler.sendToServer(new WorkshopRequestPacket(instance,
            item.getOrDefault(ModDataComponents.WORKSHOP_REVISION.get(),0),
            key==0?Workshop.REMOVE_MOD:Workshop.INSTALL_MOD,(int)key));
        return true;
    }
    private static void drawPlug(GuiGraphics g,long id,int x,int y,float opacity){
        image(g,plug(id),x,y,SIZE,opacity);
        var d=GhostMods.get((int)id);if(d!=null)energyCost(g,d.cost(),x,y,opacity);
    }
    long render(GuiGraphics g,EquipmentModOverview panel,InspectTheme theme,int x,int y,float dt){
        if(!live())return 0;
        if(layout!=GuiRenderResources.inspection())refresh();
        double now=System.nanoTime()*1e-6;
        if(ghost){
            var region=NativeSubclassBody.inspectionRegion;
            com.atlanticpho.destiny2mod.client.collection.CollectionPreviewScreen.drawShell(g,
                    CollectionCatalogue.appearance(mc.player,"ghost"),
                    (region.x()+region.width()*.5f)*360,(region.y()+region.height()*.5f)*360,
                    region.width()*360,region.height()*360,dt);
        }else{
            // Workshop preview applies its own canvas transform. ItemPreview only accepts armor.
            g.pose().pushPose();
            try{
                g.pose().setIdentity();
                theme.preview(g,item,0);
            }finally{g.pose().popPose();}
        }
        g.pose().scale(1/3f,1/3f,1);
        panel.update(0,socket,now);
        panel.draw(g,rail,false,0,caption,x,y,socket);
        if(ghost){
            var shell=GuiRenderResources.characterSelection().entries().get(instance);
            if(shell!=null)shellCard.drawSource(g,shell.art(),LEFT,FIRST,SIZE,false,now,1);
            if(!state.isEmpty())caption(g,GhostMods.spent(state)+" / "+GhostMods.CAPACITY,GRID+empty.size()*PITCH,TOP,1);
        }
        for(int i=0;i<empty.size();i++)drawPlug(g,imageKey(i),GRID+i*PITCH,TOP,1);
        panel.selected(g,GRID+socket*PITCH,TOP);
        int cols=layout.grid().columns(),rows=rows();
        if(panel.beginGrid(g,GRID,CHOICES,cols,rows,PITCH)){
            int skip=panel.skip();
            if(skip==0)drawPlug(g,empty.get(socket),GRID,CHOICES,panel.opacity());
            for(int i=skip==0?1:0;i+skip<=keys.size()&&i<cols*rows;i++){
                long key=keys.get(i+skip-1);
                drawPlug(g,key,GRID+i%cols*PITCH,CHOICES+i/cols*PITCH,panel.opacity());
            }
            g.pose().popPose();
        }
        int idx=cell(x,y,GRID,TOP,empty.size());
        if(idx>=0)return imageKey(idx);
        int i=hit(panel,x,y);return i<0?0:i==0?empty.get(socket):keys.get(i-1);
    }
}
