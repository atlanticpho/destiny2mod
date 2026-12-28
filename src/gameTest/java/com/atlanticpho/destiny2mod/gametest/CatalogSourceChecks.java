package com.atlanticpho.destiny2mod.gametest;
import com.atlanticpho.destiny2mod.menu.CatalogSourceIndex;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.atlanticpho.destiny2mod.workshop.Workshop;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import com.google.gson.*;
import java.util.*;
final class CatalogSourceChecks {
    private static List<CatalogSourceIndex.Source> beforeReload;
    private static void check(boolean b,String m){if(!b)throw new IllegalStateException(m);}
    static void run(ServerPlayer player){
        compat("run",player);
        var server=player.server;int count=player.getInventory().countItem(Workshop.material("enhancement_core"));
        beforeReload=CatalogSourceIndex.describe(server,Workshop.material("enhancement_core"));
        for(var suffix:List.of("direct","nested","tag"))check(beforeReload.stream().anyMatch(r->r.reference().equals("destiny2mod:catalog_test/"+suffix)),"loaded loot entry "+suffix);
        check(beforeReload.stream().anyMatch(r->r.kind().equals("advancement")&&r.reference().equals("destiny2mod:catalog_test")),"advancement reward references nested table");
        check(beforeReload.stream().anyMatch(r->r.reference().equals("destiny2mod:rewards/walker/elite")),"actual walker material table");
        check(CatalogSourceIndex.describe(server,ModRegistry.SUNSHOT_GUN.get()).stream().anyMatch(r->r.kind().equals("combat")),"actual shared random weapon pool");
        check(CatalogSourceIndex.describe(server,ModRegistry.MOUNTAINTOP_GUN.get()).stream().noneMatch(r->r.reference().equals("destiny2mod:monster_equipment")),"unlisted gun not invented as random drop");
        check(CatalogSourceIndex.describe(server,ModRegistry.GUARDIAN_ARMOR.get("brave_titan/chest").get()).stream().anyMatch(r->r.kind().equals("patrol")),"patrol class armor");
        check(CatalogSourceIndex.describe(server,Items.CRAFTING_TABLE).stream().anyMatch(r->r.kind().equals("recipe")),"loaded server recipe");
        var advancement=server.getAdvancements().get(ResourceLocation.parse("destiny2mod:catalog_test"));
        check(!player.getAdvancements().getOrStartProgress(advancement).isDone(),"index does not award advancement");
        check(count==player.getInventory().countItem(Workshop.material("enhancement_core")),"index never generates loot");
        var a=ResourceLocation.parse("destiny2mod:a");var b=ResourceLocation.parse("destiny2mod:b");
        var tables=new HashMap<ResourceLocation,JsonElement>();
        tables.put(a,JsonParser.parseString("{\"pools\":[{\"rolls\":1,\"entries\":[{\"type\":\"minecraft:loot_table\",\"value\":\"destiny2mod:b\"},{\"type\":\"minecraft:item\",\"name\":\"minecraft:diamond\",\"weight\":0}]}]}"));
        tables.put(b,JsonParser.parseString("{\"pools\":[{\"rolls\":1,\"entries\":[{\"type\":\"minecraft:loot_table\",\"value\":\"destiny2mod:a\"},{\"type\":\"minecraft:item\",\"name\":\"minecraft:iron_ingot\",\"conditions\":[{\"type\":\"minecraft:item\",\"name\":\"minecraft:gold_ingot\"}]}]}]}"));
        check(CatalogSourceIndex.tableItems(a,tables,new HashSet<>(),0).equals(Set.of(Items.IRON_INGOT)),"cycles terminate; conditions and zero weight are not outputs");
        com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[CatalogSources] PASS server recipes, nested tables, tags, advancement/patrol/boss sources, no invented gun drops, cycle and read-only guards");
    }
    static void afterReload(ServerPlayer player){
        compat("afterReload",player);
        var after=CatalogSourceIndex.describe(player.server,Workshop.material("enhancement_core"));
        check(after!=beforeReload&&after.equals(beforeReload),"source cache rebuilt after actual data-pack reload");
        com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[CatalogSources] PASS data-pack reload invalidation");
    }
    private static void compat(String action,ServerPlayer player){
        if(!net.neoforged.fml.ModList.get().isLoaded("ftbquests")){
            check(com.atlanticpho.destiny2mod.menu.FtbQuestSources.describe(player,Items.DIAMOND).isEmpty(),"optional quest mod absent");return;
        }
        try{Class.forName("com.atlanticpho.destiny2mod.gametest.CatalogCompatChecks").getMethod(action,ServerPlayer.class).invoke(null,player);}
        catch(ReflectiveOperationException e){throw new IllegalStateException("catalog compat "+action,e);}
    }
}
