package com.atlanticpho.destiny2mod.event;

import com.atlanticpho.destiny2mod.entity.sync.core.DataHolder;
import com.atlanticpho.destiny2mod.entity.sync.core.SyncedEntityData;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.message.ServerMessageSyncGunPack;
import com.atlanticpho.destiny2mod.network.message.ServerMessageUpdateEntityData;
import com.atlanticpho.destiny2mod.perk.ArmorSetRegistry;
import com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry;
import com.atlanticpho.destiny2mod.resource.CommonAssetsManager;
import com.atlanticpho.destiny2mod.resource.modifier.AttachmentPropertyManager;
import java.util.List;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** 与 TACZ com.tacz.guns.event.CommonEvent 一致（资源重载注册与 modifier 初始化）。
 * 新增：服务端 tick 发送实体同步数据（对应 TACZ ServerPlayNetHandlerMixin 的 tick 逻辑）。 */
public final class CommonEvent {
    public static void onAddReloadListener(AddReloadListenerEvent event) {
        CommonAssetsManager instance = new CommonAssetsManager();
        instance.reloadAndRegister(event::addListener);
        var recipes = event.getServerResources().getRecipeManager();
        event.addListener(new SimplePreparableReloadListener<Runnable>() {
            @Override
            protected Runnable prepare(ResourceManager manager, ProfilerFiller profiler) {
                return WeaponPerkRegistry.preparePools(manager);
            }

            @Override
            protected void apply(Runnable commitPerks, ResourceManager manager, ProfilerFiller profiler) {
                CommonAssetsManager.stageServerAssets(recipes, instance, commitPerks);
            }
        });
    }

    /** 服务端/公共侧初始化：注册枪械属性修改器（RpmModifier 等）。 */
    public static void init() {
        AttachmentPropertyManager.registerModifier();
        // Classpath definitions are shared by the client and integrated server.
        WeaponPerkRegistry.init();
        ArmorSetRegistry.init();
    }

    /**
     * 服务端 gunpack 数据同步：玩家加入 / 数据包重载完成后，
     * 把 CommonAssetsManager 的网络缓存（DataType → JSON 字符串）下发给客户端。
     * 客户端据此填充 CommonNetworkCache（远程连接时替换本地实例）。
     */
    public static void onDatapackSync(net.neoforged.neoforge.event.OnDatapackSyncEvent event) {
        CommonAssetsManager instance = CommonAssetsManager.commitServerResources(event.getPlayerList().getServer());
        ServerMessageSyncGunPack packet = new ServerMessageSyncGunPack(instance.getNetworkCache());
        if (event.getPlayer() != null) {
            NetworkHandler.sendToClientPlayer(packet, event.getPlayer());
        } else {
            NetworkHandler.sendToAllPlayers(packet);
        }
    }

    /** 服务端每 tick：把脏实体同步数据发送给追踪者（对应 TACZ SyncedEntityData 的 tick 发送）。 */
    public static void onServerTick(ServerTickEvent.Pre event) {
        SyncedEntityData syncedEntityData = SyncedEntityData.instance();
        if (!syncedEntityData.isDirty()) {
            return;
        }
        for (Entity entity : syncedEntityData.getDirtyEntities()) {
            DataHolder holder = syncedEntityData.getDataHolder(entity);
            if (holder == null) {
                continue;
            }
            List<com.atlanticpho.destiny2mod.entity.sync.core.DataEntry<?, ?>> dirty = holder.gatherDirty();
            if (!dirty.isEmpty()) {
                if (entity instanceof net.minecraft.server.level.ServerPlayer self) {
                    NetworkHandler.sendToTrackingEntity(new ServerMessageUpdateEntityData(entity.getId(), dirty), entity);
                    var own = new java.util.ArrayList<com.atlanticpho.destiny2mod.entity.sync.core.DataEntry<?, ?>>();
                    for (var entry : dirty) {
                        if (entry.getKey().syncMode() == com.atlanticpho.destiny2mod.entity.sync.core.SyncedDataKey.SyncMode.ALL)
                            own.add(entry);
                    }
                    if (!own.isEmpty()) NetworkHandler.sendToClientPlayer(new ServerMessageUpdateEntityData(entity.getId(), own), self);
                } else {
                    NetworkHandler.sendToTrackingEntity(new ServerMessageUpdateEntityData(entity.getId(), dirty), entity);
                }
                holder.clean();
            }
        }
        syncedEntityData.getDirtyEntities().clear();
        syncedEntityData.setDirty(false);
    }

    public static void onServerStopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event) {
        CommonAssetsManager.onServerStopped();
        SyncedEntityData.instance().getDirtyEntities().clear();
        SyncedEntityData.instance().setDirty(false);
    }

    public static void onServerAboutToStart(net.neoforged.neoforge.event.server.ServerAboutToStartEvent event) {
        CommonAssetsManager.commitServerResources(event.getServer());
    }

    private CommonEvent() {
    }
}

