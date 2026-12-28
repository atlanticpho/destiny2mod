package com.atlanticpho.destiny2mod.sanctuary;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning;
import com.atlanticpho.destiny2mod.sanctuary.quest.QuestService;
import com.atlanticpho.destiny2mod.sanctuary.quest.ArmorFocus;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Visible views belong to the connection. Persistent progress belongs to QuestSavedData. */
@EventBusSubscriber(modid = Destiny2Mod.MODID)
public final class SanctuaryVendorService {
    private record View(int entityId, UUID entity, String vendor, boolean journal, ArmorFocus focus) {
        View(int entityId,UUID entity,String vendor,boolean journal){
            this(entityId,entity,vendor,journal,new ArmorFocus());
        }
    }
    private static final Map<UUID, View> VIEWS = new HashMap<>();
    private static final Set<UUID> DIRTY = new HashSet<>();

    /** Queue the next snapshot only for an open shop. An immediate transaction reply consumes it. */
    public static void walletChanged(ServerPlayer player){
        var view=VIEWS.get(player.getUUID());
        if(view!=null&&!view.journal)DIRTY.add(player.getUUID());
    }

    public static void initialize() {
        QuestService.setChangeListener((player, vendor) -> {
            var view = VIEWS.get(player.getUUID());
            if (view != null && (vendor.isEmpty() || view.journal || view.vendor.equals(vendor))) DIRTY.add(player.getUUID());
        });
    }
    public static boolean supports(String vendor) { return vendor.equals("ikora") || QuestService.supports(vendor); }

    public static void open(ServerPlayer player, SanctuaryNpcEntity npc) {
        String vendor = npc.characterId();
        if (!supports(vendor) || !near(player, npc)) return;
        if (QuestService.supports(vendor)) QuestService.meet(player, vendor);
        var view = new View(npc.getId(), npc.getUUID(), vendor, false);
        VIEWS.put(player.getUUID(), view);
        send(player, view, true, "");
    }

    public static void action(ServerPlayer player, SanctuaryVendorPacket.Action action) {
        if (action.operation().equals("close")) {
            var view = VIEWS.get(player.getUUID());
            if (view != null && view.entityId == action.entityId() && view.vendor.equals(action.vendor())) {
                VIEWS.remove(player.getUUID()); DIRTY.remove(player.getUUID());
            }
            return;
        }
        if (action.operation().equals("journal")) {
            var view = new View(-1, null, "", true);
            VIEWS.put(player.getUUID(), view);
            send(player, view, true, "");
            return;
        }
        var view = VIEWS.get(player.getUUID());
        if (view == null) return;
        if (view.journal) {
            String notice = "";
            if (action.operation().equals("inspect") || action.operation().equals("abandon")) {
                if (QuestService.supports(action.vendor())) notice = QuestService.action(player, action.vendor(), action.entry(), action.operation());
            } else if (!action.operation().equals("refresh")) notice = "请前往对应 NPC 处接取、交付或领取奖励";
            send(player, view, false, notice);
            return;
        }
        var entity = player.level().getEntity(view.entityId);
        if (!(entity instanceof SanctuaryNpcEntity npc) || !npc.getUUID().equals(view.entity)
                || !npc.characterId().equals(action.vendor()) || action.entityId() != view.entityId || !near(player, npc)) {
            send(player, view, false, "请靠近对应 NPC 后再操作");
            return;
        }
        String notice = "";
        CompoundTag state=null;
        if (view.vendor.equals("ikora")) {
            if(action.operation().equals("learn")){
                var result=IkoraLearning.learn(player,action.entry());
                notice=result.notice();state=result.state();
            }
        } else if (action.operation().equals("focus")) {
            view.focus.confirm(player,view.vendor,action.entry());
        } else if (!action.operation().equals("refresh")) {
            notice = QuestService.action(player, view.vendor, action.entry(), action.operation());
        }
        send(player,view,false,notice,state);
    }

    private static boolean near(ServerPlayer player, SanctuaryNpcEntity npc) {
        return player.isAlive() && npc.isAlive() && player.level() == npc.level() && player.distanceToSqr(npc) <= 64;
    }
    private static boolean valid(ServerPlayer player, View view) {
        if (view.journal) return player.isAlive();
        return player.level().getEntity(view.entityId) instanceof SanctuaryNpcEntity npc
                && npc.getUUID().equals(view.entity) && npc.characterId().equals(view.vendor) && near(player, npc);
    }
    private static void close(ServerPlayer player, View view) {
        var data = new CompoundTag();
        data.putBoolean("Closed", true); data.putBoolean("Journal", view.journal);
        data.putString("Vendor", view.vendor);
        if (view.entity != null) data.putUUID("EntityUUID", view.entity);
        PacketDistributor.sendToPlayer(player, new SanctuaryVendorPacket(view.entityId, false, data));
    }

    private static CompoundTag learning(CompoundTag source) {
        var result = new CompoundTag();
        result.putString("Vendor", "ikora"); result.putBoolean("Learning", true);
        result.putInt("Glimmer", source.getInt("glimmer"));
        var entries = new ListTag();
        for (var value : source.getList("entries", Tag.TAG_COMPOUND)) {
            var original = (CompoundTag) value;
            var row = new CompoundTag();
            row.putString("Id", original.getString("id")); row.putString("Vendor", "ikora");
            row.putString("Title", original.getString("name")); row.putString("Description", original.getString("description"));
            row.putString("Kind", original.getString("category")); row.putString("Element", original.getString("element"));
            row.putString("GuardianClass", original.getString("guardian_class"));
            row.putLong("InventoryHash", original.getLong("inventory_hash")); row.putInt("Price", original.getInt("price"));
            boolean learned = original.getBoolean("learned"), available = original.getBoolean("available");
            row.putBoolean("Available", available); row.putBoolean("CanLearn", available && !learned);
            row.putString("Status", learned ? "learned" : available ? "available" : "locked");
            row.putString("UnavailableReason", original.getString("condition"));
            entries.add(row);
        }
        result.put("Entries", entries);
        return result;
    }

    private static void send(ServerPlayer player,View view,boolean open,String notice){send(player,view,open,notice,null);}
    private static void send(ServerPlayer player,View view,boolean open,String notice,CompoundTag learned) {
        CompoundTag data = view.journal ? QuestService.journal(player)
                : view.vendor.equals("ikora") ? learning(learned==null?IkoraLearning.snapshot(player):learned) : QuestService.snapshot(player, view.vendor);
        if(!view.journal && QuestService.supports(view.vendor))view.focus.append(player,view.vendor,data);
        data.putBoolean("Journal", view.journal); data.putString("Vendor", view.vendor);
        if (view.entity != null) data.putUUID("EntityUUID", view.entity);
        data.putString("Notice", notice);
        PacketDistributor.sendToPlayer(player, new SanctuaryVendorPacket(view.entityId, open, data));
        DIRTY.remove(player.getUUID());
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post event) {
        // Session validity is independent of quest changes; stale cameras must not wait for a dirty reward view.
        for(var it=VIEWS.entrySet().iterator();it.hasNext();){
            var entry=it.next();
            var player=event.getServer().getPlayerList().getPlayer(entry.getKey());
            if(player!=null&&valid(player,entry.getValue()))continue;
            if(player!=null)close(player,entry.getValue());
            DIRTY.remove(entry.getKey());it.remove();
        }
        if (DIRTY.isEmpty()) return;
        for (UUID id : Set.copyOf(DIRTY)) {
            var player = event.getServer().getPlayerList().getPlayer(id);
            var view = VIEWS.get(id);
            if (player != null && view != null) send(player, view, false, "");
            else DIRTY.remove(id);
        }
    }
    @SubscribeEvent public static void reloaded(net.neoforged.neoforge.event.OnDatapackSyncEvent event) {
        if(event.getPlayer()==null)DIRTY.addAll(VIEWS.keySet());
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        VIEWS.remove(event.getEntity().getUUID()); DIRTY.remove(event.getEntity().getUUID());
    }
    @SubscribeEvent public static void stopped(ServerStoppedEvent event) { VIEWS.clear(); DIRTY.clear(); }
    private SanctuaryVendorService() {}
}
