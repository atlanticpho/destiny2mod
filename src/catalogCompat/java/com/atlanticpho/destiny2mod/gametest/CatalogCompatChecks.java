package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.menu.*;
import com.atlanticpho.destiny2mod.workshop.Workshop;
import dev.ftb.mods.ftbquests.quest.*;
import dev.ftb.mods.ftbquests.quest.loot.*;
import dev.ftb.mods.ftbquests.quest.reward.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import java.nio.file.*;
import java.util.*;

/** Compiles only with -PcatalogCompat. Exercises real loaded KubeJS and FTB classes. */
public final class CatalogCompatChecks {
    private static Quest live;
    private static long id=System.currentTimeMillis()<<10;
    private static void check(boolean value,String message){if(!value)throw new IllegalStateException(message);}
    private static Quest quest(Chapter chapter,String title){var q=new Quest(++id,chapter);q.setRawTitle(title);q.addTask(new dev.ftb.mods.ftbquests.quest.task.CheckmarkTask(++id,q));chapter.addQuest(q);return q;}
    private static ItemReward item(Quest q,Item item){var r=new ItemReward(++id,q,new ItemStack(item));q.addReward(r);return r;}
    private static boolean recipe(ServerPlayer p,Item item,String id){return CatalogSourceIndex.describe(p.server,item).stream().anyMatch(r->r.kind().equals("recipe")&&r.reference().equals(id));}
    private static boolean source(ServerPlayer p,Item item,Quest q,String detail){return FtbQuestSources.describe(p,item).stream().anyMatch(r->r.reference().startsWith("ftbquests:"+q.getCodeString()+"/")&&r.detail().contains(detail));}
    private static void flags(ServerPlayer p,Quest q,String name,boolean value){var tag=new CompoundTag();tag.putBoolean(name,value);q.readData(tag,p.registryAccess());}
    public static void run(ServerPlayer p)throws Exception{
        check(recipe(p,Items.GOLD_INGOT,"otherpack:catalog_changed"),"actual KubeJS custom namespace output");
        check(recipe(p,Workshop.material("enhancement_core"),"otherpack:catalog_core"),"actual KubeJS D2 item recipe");
        check(!recipe(p,Items.GOLD_NUGGET,"minecraft:gold_nugget"),"actual KubeJS removed vanilla recipe");
        var file=ServerQuestFile.INSTANCE;check(file!=null,"FTB file loaded");
        var data=file.getTeamData(p).orElseThrow();
        var chapter=new Chapter(++id,file,file.getDefaultChapterGroup());chapter.setRawTitle("图鉴兼容验证");file.getDefaultChapterGroup().addChapter(chapter);
        live=quest(chapter,"固定奖励验证");var direct=item(live,Workshop.material("enhancement_core"));
        int before=p.getInventory().countItem(Workshop.material("enhancement_core"));
        check(source(p,Workshop.material("enhancement_core"),live,"固定物品奖励"),"FTB direct item source");
        var table=new RewardTable(++id,file);table.addReward(new WeightedReward(new ItemReward(++id,table.getFakeQuest(),new ItemStack(Items.DIAMOND)),1));
        table.addReward(new WeightedReward(new ItemReward(++id,table.getFakeQuest(),new ItemStack(Items.EMERALD)),0));
        var choiceQ=quest(chapter,"自选奖励验证");var choice=new ChoiceReward(++id,choiceQ);choice.setTable(table);choiceQ.addReward(choice);
        var randomQ=quest(chapter,"随机奖励验证");var random=new RandomReward(++id,randomQ);random.setTable(table);randomQ.addReward(random);
        var allQ=quest(chapter,"整表奖励验证");var all=new AllTableReward(++id,allQ);all.setTable(table);allQ.addReward(all);
        var lootQ=quest(chapter,"抽奖奖励验证");var loot=new LootReward(++id,lootQ);loot.setTable(table);lootQ.addReward(loot);
        check(source(p,Items.DIAMOND,choiceQ,"自选奖励"),"FTB choice semantics");
        check(source(p,Items.DIAMOND,randomQ,"随机奖励"),"FTB random semantics");
        check(source(p,Items.DIAMOND,lootQ,"随机奖励"),"FTB loot semantics");
        check(source(p,Items.DIAMOND,allQ,"固定物品奖励"),"FTB all-table semantics");
        check(source(p,Items.EMERALD,randomQ,"固定物品奖励"),"FTB zero weight is guaranteed alongside roll");
        var zeroTable=new RewardTable(++id,file);zeroTable.addReward(new WeightedReward(new ItemReward(++id,zeroTable.getFakeQuest(),new ItemStack(Items.DIAMOND)),0));
        var zeroQ=quest(chapter,"空权重验证");var zero=new RandomReward(++id,zeroQ);zero.setTable(zeroTable);zeroQ.addReward(zero);
        check(!source(p,Items.DIAMOND,zeroQ,""),"zero total table does not produce rewards");
        var nestedTable=new RewardTable(++id,file);var nested=new ChoiceReward(++id,nestedTable.getFakeQuest());nested.setTable(table);nestedTable.addReward(new WeightedReward(nested,1));
        var nestedQ=quest(chapter,"嵌套奖励验证");var nr=new RandomReward(++id,nestedQ);nr.setTable(nestedTable);nestedQ.addReward(nr);
        check(source(p,Items.DIAMOND,nestedQ,"随机奖励／自选"),"nested table semantics");
        var cycle=new RandomReward(++id,table.getFakeQuest());cycle.setTable(table);table.addReward(new WeightedReward(cycle,1));
        check(source(p,Items.DIAMOND,randomQ,"随机奖励"),"cyclic reward table terminates");table.removeReward(table.getWeightedRewards().getLast());
        var hidden=quest(chapter,"隐藏任务验证");item(hidden,Items.DIAMOND);flags(p,hidden,"invisible",true);
        check(!source(p,Items.DIAMOND,hidden,""),"hidden quest source omitted");
        var hiddenChapter=new Chapter(++id,file,file.getDefaultChapterGroup());var ct=new CompoundTag();ct.putBoolean("always_invisible",true);hiddenChapter.readData(ct,p.registryAccess());file.getDefaultChapterGroup().addChapter(hiddenChapter);
        var hc=quest(hiddenChapter,"隐藏章节验证");item(hc,Items.DIAMOND);check(!source(p,Items.DIAMOND,hc,""),"hidden chapter omitted");
        var locked=quest(chapter,"隐藏详情验证");item(locked,Items.DIAMOND);flags(p,locked,"hide_details_until_startable",true);locked.addDependency(hidden);data.clearCachedProgress();
        check(!source(p,Items.DIAMOND,locked,""),"locked quest details omitted");
        var secretTable=new RewardTable(++id,file);var secretTag=new CompoundTag();secretTag.putBoolean("hide_tooltip",true);secretTag.putInt("loot_size",1);secretTable.readData(secretTag,p.registryAccess());secretTable.addReward(new WeightedReward(new ItemReward(++id,secretTable.getFakeQuest(),new ItemStack(Items.DIAMOND)),1));
        var secretQ=quest(chapter,"隐藏奖励表验证");var secretR=new RandomReward(++id,secretQ);secretR.setTable(secretTable);secretQ.addReward(secretR);check(!source(p,Items.DIAMOND,secretQ,""),"hidden reward contents omitted");
        var commandQ=quest(chapter,"命令奖励不执行");var command=new CommandReward(++id,commandQ);var commandTag=new CompoundTag();commandTag.putString("command","give @p destiny2mod:enhancement_core 64");command.readData(commandTag,p.registryAccess());commandQ.addReward(command);
        check(!source(p,Workshop.material("enhancement_core"),commandQ,""),"commands never parsed or executed as item rewards");
        // Editing the in-memory graph must be visible without /reload.
        live.removeReward(direct);check(!source(p,Workshop.material("enhancement_core"),live,""),"live removed reward gone");live.addReward(direct);
        check(!data.isRewardClaimed(p.getUUID(),direct)&&before==p.getInventory().countItem(Workshop.material("enhancement_core")),"source queries never claim or grant");
        Files.writeString(Path.of("kubejs/server_scripts/catalog_sources.js"),"""
            ServerEvents.recipes(event => {
                event.remove({id: 'minecraft:gold_nugget'});
                event.shapeless('minecraft:iron_ingot', ['minecraft:dirt']).id('otherpack:catalog_changed');
                event.shaped('destiny2mod:enhancement_core', ['II','II'], {I:'minecraft:iron_ingot'}).id('otherpack:catalog_core');
            });
            """);
        Destiny2Mod.LOGGER.info("[CatalogCompat] PASS real KubeJS recipes; FTB direct/choice/random/loot/all/nested/zero-weight/cycle/hidden/live-edit/read-only sources");
    }
    public static void afterReload(ServerPlayer p){
        check(!recipe(p,Items.GOLD_INGOT,"otherpack:catalog_changed")&&recipe(p,Items.IRON_INGOT,"otherpack:catalog_changed"),"KubeJS changed output refreshed");
        check(!recipe(p,Items.DIAMOND,"otherpack:catalog_removed"),"KubeJS removed recipe refreshed");
        check(source(p,Workshop.material("enhancement_core"),live,"固定物品奖励"),"quest sources survive recipe reload");
        Destiny2Mod.LOGGER.info("[CatalogCompat] PASS actual /reload after KubeJS recipe replacement and removal");
    }
}
