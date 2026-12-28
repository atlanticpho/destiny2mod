package com.atlanticpho.destiny2mod.menu;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

import java.lang.reflect.Method;
import java.util.*;

/** Optional, read-only FTB Quests 2101 adapter. No claim, command, script or RNG is invoked. */
public final class FtbQuestSources {
    private static final String QUEST = "dev.ftb.mods.ftbquests.quest.";
    private static final Map<Key, Method> METHODS = new HashMap<>();
    private static boolean warned;

    public static List<CatalogSourceIndex.Source> describe(ServerPlayer player, Item item) {
        if (!ModList.get().isLoaded("ftbquests")) return List.of();
        try {
            Object file = Class.forName(QUEST + "ServerQuestFile").getField("INSTANCE").get(null);
            if (file == null || (boolean) call(file, "isLoading")) return List.of();
            // Reading the catalog must not create team/progress records.
            Object api = Class.forName("dev.ftb.mods.ftbteams.api.FTBTeamsAPI").getMethod("api").invoke(null);
            var team = (Optional<?>) call(call(api, "getManager"), "getTeamForPlayerID", UUID.class, player.getUUID());
            if (team.isEmpty()) return List.of();
            Object data = call(file, "getNullableTeamData", UUID.class, call(team.get(), "getId"));
            if (data == null) return List.of();
            Class<?> teamClass = Class.forName(QUEST + "TeamData");
            Class<?> questClass = Class.forName(QUEST + "Quest");
            var rows = new LinkedHashSet<CatalogSourceIndex.Source>();
            var modes=new LinkedHashSet<String>();
            Set<Object> path=Collections.newSetFromMap(new IdentityHashMap<>());
            int[] budget=new int[1];
            for (Object chapter : (Iterable<?>) call(file, "getAllChapters")) {
                if (!(boolean) call(chapter, "isVisible", teamClass, data)) continue;
                for (Object quest : (Iterable<?>) call(chapter, "getQuests")) {
                    if (!(boolean) call(quest, "isVisible", teamClass, data)) continue;
                    if ((boolean) call(quest, "hideDetailsUntilStartable")
                            && !(boolean) call(data, "canStartTasks", questClass, quest)) continue;

                    for (Object reward : (Iterable<?>) call(quest, "getRewards")) {
                        modes.clear();budget[0]=4096;
                        inspect(reward,item,"固定物品奖励",modes,path,0,budget);
                        if(modes.isEmpty())continue;
                        Component title=(Component)call(quest,"getTitle");
                        String chapterName=((Component)call(chapter,"getTitle")).getString();
                        for (String mode : modes) rows.add(new CatalogSourceIndex.Source("ftb_quest", title,
                                chapterName + " · " + mode,
                                "ftbquests:" + call(quest, "getCodeString") + "/" + call(reward, "getCodeString")));
                    }
                }
            }
            return List.copyOf(rows);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            if (!warned) { warned = true; Destiny2Mod.LOGGER.warn("Cannot read optional FTB quest acquisition sources", e); }
            return List.of();
        }
    }

    private static void inspect(Object reward, Item item, String mode, Set<String> matches,
                                Set<Object> path, int depth, int[] budget) throws ReflectiveOperationException {
        if (reward == null || depth >= 32 || --budget[0] < 0 || !path.add(reward)) return;
        try {
            // Exact built-in types only: custom rewards may override the award semantics.
            String type = reward.getClass().getName();
            if (type.equals(QUEST + "reward.ItemReward")) {
                ItemStack stack = (ItemStack) call(reward, "getItem");
                if (!stack.isEmpty() && stack.is(item)) matches.add(mode);
                return;
            }
            boolean choice = type.equals(QUEST + "reward.ChoiceReward");
            boolean all = type.equals(QUEST + "reward.AllTableReward");
            boolean random = type.equals(QUEST + "reward.RandomReward");
            boolean loot = type.equals(QUEST + "reward.LootReward");
            if (!choice && !all && !random && !loot) return;
            Object table = call(reward, "getTable");
            if (table == null) return;
            if (!(boolean) call(table, "shouldShowTooltip")) return;
            if ((random || loot) && ((Number) call(table, "getTotalWeight", boolean.class, loot)).floatValue() <= 0) return;
            for (Object weighted : (Iterable<?>) call(table, "getWeightedRewards")) {
                if(budget[0]<=0)break;
                float weight = ((Number) call(weighted, "getWeight")).floatValue();
                if ((random || loot) && weight < 0) continue;
                String next = mode;
                if (choice) next = mode.equals("固定物品奖励") ? "自选奖励" : mode + "／自选";
                // FTB awards zero-weight entries automatically when the table has positive total weight.
                else if ((random || loot) && weight > 0) next = mode.equals("固定物品奖励") ? "随机奖励" : mode + "／随机";
                inspect(call(weighted, "getReward"), item, next, matches, path, depth + 1, budget);
            }
        } finally { path.remove(reward); }
    }

    private static Object call(Object target, String name) throws ReflectiveOperationException {
        return method(target.getClass(),name,null).invoke(target);
    }
    private static Object call(Object target, String name, Class<?> parameter, Object arg) throws ReflectiveOperationException {
        return method(target.getClass(), name, parameter).invoke(target, arg);
    }
    private record Key(Class<?> type,String name,Class<?> parameter){}
    private static Method method(Class<?> type,String name,Class<?> parameter)throws NoSuchMethodException {
        var key=new Key(type,name,parameter);
        Method result=METHODS.get(key);
        if(result==null){result=parameter==null?type.getMethod(name):type.getMethod(name,parameter);METHODS.put(key,result);}
        return result;
    }
    private FtbQuestSources() {}
}
