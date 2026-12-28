package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.mixin.client.CreativeTabContentsAccess;
import com.atlanticpho.destiny2mod.client.gui.GuardianCreativeInventoryScreen;
import com.atlanticpho.destiny2mod.mixin.client.CreativeTabParametersAccess;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.CreativeModeTabSearchRegistry;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Main-thread only. Let each category run the normal NeoForge generator once.
 * Keep the old display and search sets together until the dependent tabs can run.
 * Glyph preparation is optional and never delays content publication. */
public final class CreativeTabPreparation {
    private static CreativeTabPreparation pending;
    private final LocalPlayer player;
    private final ItemDisplayParameters previous,params;
    private final List<CreativeModeTab> tabs=CreativeModeTabs.allTabs();
    private final Contents[] staged=new Contents[tabs.size()];
    private final Contents[] originals=new Contents[tabs.size()];

    private int dependent;
    private int cursor,textStep,visibleCategories,visibleLimit;
    private boolean published,iconPrepared;

    private record Contents(CreativeTabContentsAccess tab,Collection<ItemStack> items,Set<ItemStack> search){
        Contents(CreativeTabContentsAccess tab){this(tab,tab.destiny2$items(),tab.destiny2$search());}
        void install(){tab.destiny2$items(items);tab.destiny2$search(search);}
    }

    private CreativeTabPreparation(LocalPlayer player,ItemDisplayParameters previous){
        this.player=player;
        this.previous=previous;
        params=new ItemDisplayParameters(player.level().enabledFeatures(),operator(player),player.level().registryAccess());
    }

    private static boolean operator(LocalPlayer player){
        return player.canUseGameMasterBlocks()&&Minecraft.getInstance().options.operatorItemsTab().get();
    }

    private static boolean matches(ItemDisplayParameters value,LocalPlayer player){
        return value!=null&&!value.needsUpdate(player.level().enabledFeatures(),operator(player),player.level().registryAccess());
    }

    public static void begin(LocalPlayer player){
        var current=CreativeTabParametersAccess.destiny2$current();
        if(pending!=null){
            if(pending.player==player&&pending.previous==current&&matches(pending.params,player))return;
            pending.detach();
        }
        if(matches(current,player))return;
        pending=new CreativeTabPreparation(player,current);
        NeoForge.EVENT_BUS.register(pending);
    }

    private void detach(){
        pending=null;
        NeoForge.EVENT_BUS.unregister(this);
    }

    public static void opening(){
        if(pending==null)return;
        if(pending.published)pending.detach();
        else pending.advance(true);
    }

    @SubscribeEvent
    public void afterFrame(RenderFrameEvent.Post event){
        if(pending!=this)return;
        if(!published)advance(false);
        else if(Minecraft.getInstance().player!=player||!player.isCreative()
                ||com.atlanticpho.destiny2mod.client.gui.GuardianMenuSession.prepareCreativeText(player,textStep++))detach();
    }

    private void advance(boolean opening){
        if(Minecraft.getInstance().player!=player||!player.isCreative()||!player.getAbilities().instabuild
                ||previous!=CreativeTabParametersAccess.destiny2$current()||!matches(params,player)){
            detach();
            return;
        }
        long start=System.nanoTime();
        while(cursor<tabs.size()){
            var tab=tabs.get(cursor);
            if(tab.getType()!=CreativeModeTab.Type.CATEGORY){cursor++;continue;}
            var access=(CreativeTabContentsAccess)(Object)tab;
            var old=new Contents(access);
            try{
                tab.buildContents(params);

                // Resolve the first visible category icon through the same item
                // model path as the menu. Leave custom renderers and actual
                // drawing to the screen, with no extra display list retained.
                if(!opening&&visibleLimit==0)visibleLimit=GuardianCreativeInventoryScreen.initialCapacity();
                if(!opening&&visibleCategories<visibleLimit&&tab.shouldDisplay()){
                    visibleCategories++;
                    GuardianCreativeInventoryScreen.prepareCaption(tab);
                }
                if(!opening&&!iconPrepared&&tab.shouldDisplay()){
                    iconPrepared=true;
                    var icon=tab.getIconItem();
                    if(!icon.isEmpty()){
                        var model=Minecraft.getInstance().getItemRenderer().getModel(icon,player.level(),player,0);
                        if(!model.isCustomRenderer())model.getRenderTypes(icon,true);
                    }
                }
                originals[cursor]=old;
                staged[cursor]=new Contents(access);
                cursor++;
            }finally{old.install();}
            // Generators are indivisible. Yield between pages, never inside a mod hook.
            if(!opening&&System.nanoTime()-start>=1_500_000L)return;
        }
        // A dependent generator must see all categories. Never publish a mixed
        // parameter set if another frame is needed to finish the dependency pass.
        try {
            for(var contents:staged)if(contents!=null)contents.install();
            while(dependent<tabs.size()){
                var tab=tabs.get(dependent);
                if(tab.getType()!=CreativeModeTab.Type.CATEGORY){
                    var access=(CreativeTabContentsAccess)(Object)tab;
                    originals[dependent]=new Contents(access);
                    tab.buildContents(params);
                    staged[dependent]=new Contents(access);
                }
                dependent++;
                if(!opening&&System.nanoTime()-start>=1_500_000L)return;
            }
            var trees=player.connection.searchTrees();
            for(var tab:tabs)if(tab.hasSearchBar()){
                var items=List.copyOf(tab.getDisplayItems());
                trees.updateCreativeTooltips(params.holders(),items,CreativeModeTabSearchRegistry.getNameSearchKey(tab));
                trees.updateCreativeTags(items,CreativeModeTabSearchRegistry.getTagSearchKey(tab));
            }
            CreativeTabParametersAccess.destiny2$publish(params);
            published=true;
            if(opening)detach();
            else {
                Arrays.fill(originals,null);
                Arrays.fill(staged,null);
            }
        } finally {
            if(!published)for(var old:originals)if(old!=null)old.install();
        }
    }
}
