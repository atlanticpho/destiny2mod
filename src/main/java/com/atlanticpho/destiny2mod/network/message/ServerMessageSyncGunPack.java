package com.atlanticpho.destiny2mod.network.message;

import com.atlanticpho.destiny2mod.client.resource.ClientIndexManager;
import com.atlanticpho.destiny2mod.resource.CommonAssetsManager;
import com.atlanticpho.destiny2mod.resource.network.CommonNetworkCache;
import com.atlanticpho.destiny2mod.resource.network.DataType;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 与 TACZ com.tacz.guns.network.message.ServerMessageSyncGunPack 一致（NeoForge Payload 适配）。
 * 服务端把 gunpack 数据（按 DataType 分组的 JSON 字符串缓存）同步给客户端；
 * Both remote and integrated connections select their server-supplied client cache.
 * The local preview and server resource owners remain independent.
 */
public class ServerMessageSyncGunPack implements CustomPacketPayload {
    public static final Type<ServerMessageSyncGunPack> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath("destiny2mod", "server_message_sync_gun_pack"));
    public static final StreamCodec<FriendlyByteBuf, ServerMessageSyncGunPack> STREAM_CODEC =
        StreamCodec.ofMember(ServerMessageSyncGunPack::encode, ServerMessageSyncGunPack::decode);
    // Per JSON document: UTF-16 code units, with FriendlyByteBuf's 3x UTF-8 byte bound.
    // NeoForge's existing generic packet splitter handles the complete cache packet.
    public static final int MAX_DOCUMENT_LENGTH = 1 << 20;

    private final Map<DataType, Map<ResourceLocation, String>> cache;

    public ServerMessageSyncGunPack(Map<DataType, Map<ResourceLocation, String>> cache) {
        this.cache = cache;
    }

    public Map<DataType, Map<ResourceLocation, String>> getCache() {
        return this.cache;
    }

    public static void encode(ServerMessageSyncGunPack message, FriendlyByteBuf buf) {
        buf.writeVarInt(message.cache.size());
        for (Map.Entry<DataType, Map<ResourceLocation, String>> entry : message.cache.entrySet()) {
            buf.writeEnum(entry.getKey());
            Map<ResourceLocation, String> inner = entry.getValue();
            buf.writeVarInt(inner.size());
            for (Map.Entry<ResourceLocation, String> innerEntry : inner.entrySet()) {
                buf.writeResourceLocation(innerEntry.getKey());
                buf.writeUtf(innerEntry.getValue(), MAX_DOCUMENT_LENGTH);
            }
        }
    }

    public static ServerMessageSyncGunPack decode(FriendlyByteBuf buf) {
        Map<DataType, Map<ResourceLocation, String>> cache = new HashMap<>();
        int size = buf.readVarInt();
        for (int i = 0; i < size; ++i) {
            DataType type = buf.readEnum(DataType.class);
            int innerSize = buf.readVarInt();
            Map<ResourceLocation, String> inner = new HashMap<>();
            for (int j = 0; j < innerSize; ++j) {
                ResourceLocation key = buf.readResourceLocation();
                String value = buf.readUtf(MAX_DOCUMENT_LENGTH);
                inner.put(key, value);
            }
            cache.put(type, inner);
        }
        return new ServerMessageSyncGunPack(cache);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ServerMessageSyncGunPack message, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!context.flow().isClientbound()) {
                return;
            }
            var minecraft=net.minecraft.client.Minecraft.getInstance();
            var connection=minecraft.getConnection();
            if(connection==null||connection.getConnection()!=context.connection())return;
            long request=CommonNetworkCache.INSTANCE.reserve();
            java.util.concurrent.CompletableFuture.supplyAsync(()->CommonNetworkCache.prepare(message.cache),net.minecraft.Util.backgroundExecutor())
                .whenCompleteAsync((common,error)->{
                    if(connection!=minecraft.getConnection()||!CommonNetworkCache.INSTANCE.accepts(request))return;
                    if(error!=null){com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.error("Failed to decode server gun pack",error);return;}
                    ClientIndexManager.bindNetwork(request,common);
                },minecraft);
        });
    }
}
