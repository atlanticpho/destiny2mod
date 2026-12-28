package com.atlanticpho.destiny2mod.client.collection;
import com.atlanticpho.destiny2mod.collection.CollectionItem;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import java.util.*;
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class CollectionClient {
    private static final Map<net.minecraft.world.entity.Entity,String> tracked=new IdentityHashMap<>();
    private static String preview="";
    private static boolean ownersChanged;
    static { com.atlanticpho.destiny2mod.collection.CollectionPresentation.prepareClient=CollectionClient::changed; }

    private static void changed(net.minecraft.world.entity.Entity entity,String id){
        if(tracked.containsKey(entity)&&!Objects.equals(tracked.put(entity,id),id))ownersChanged=true;
    }
    @SubscribeEvent public static void joined(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event){
        if(!event.getLevel().isClientSide())return;
        var entity=event.getEntity();
        if(entity instanceof com.atlanticpho.destiny2mod.mobility.SparrowEntity s)tracked.put(entity,s.collectionId());
        else if(entity instanceof com.atlanticpho.destiny2mod.ghost.GhostEntity g)tracked.put(entity,g.collectionId());
        else return;
        ownersChanged=true;
    }
    @SubscribeEvent public static void left(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent event){
        if(event.getLevel().isClientSide()&&tracked.remove(event.getEntity())!=null)ownersChanged=true;
    }
    public static void preview(String id){if(!Objects.equals(preview,id)){preview=id;ownersChanged=true;}}
    private static void prepareOwners(){
        var ids=new HashSet<>(tracked.values());
        ids.remove("");
        if(!preview.isEmpty())ids.add(preview);
        CollectionAssets.activate(ids);
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Pre event){if(ownersChanged){prepareOwners();ownersChanged=false;}CollectionAssets.advanceUploads();}
    @SubscribeEvent public static void use(PlayerInteractEvent.RightClickItem event){
        var mc=Minecraft.getInstance();
        if(event.getEntity()!=mc.player||!(event.getItemStack().getItem() instanceof CollectionItem item))return;
        var entry=item.entry();
        if(!entry.kind().equals("emote")){
            if(entry.kind().equals("ship")||mc.player.isShiftKeyDown())mc.execute(()->mc.setScreen(new CollectionPreviewScreen(entry)));
        }
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){preview="";ownersChanged=false;tracked.clear();CollectionAssets.activate(Set.of());CollectionAssets.releaseGpu();}
    @EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        @SubscribeEvent public static void reload(RegisterClientReloadListenersEvent event){event.registerReloadListener(new CollectionAssets());}
    }
}
