package com.atlanticpho.destiny2mod.network.message;

import com.atlanticpho.destiny2mod.entity.sync.core.DataEntry;
import com.atlanticpho.destiny2mod.entity.sync.core.SyncedEntityData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 与 TACZ com.tacz.guns.network.message.ServerMessageUpdateEntityData 逐字一致（NeoForge Payload 适配）。 */
public class ServerMessageUpdateEntityData implements CustomPacketPayload {
    public static final Type<ServerMessageUpdateEntityData> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("destiny2mod", "server_message_update_entity_data"));
    public static final StreamCodec<FriendlyByteBuf, ServerMessageUpdateEntityData> STREAM_CODEC = StreamCodec.ofMember(ServerMessageUpdateEntityData::encode, ServerMessageUpdateEntityData::decode);

    private final int entityId;
    private final List<DataEntry<?, ?>> entries;

    public ServerMessageUpdateEntityData(int entityId, List<DataEntry<?, ?>> entries) {
        this.entityId = entityId;
        this.entries = entries;
    }

    public static void encode(ServerMessageUpdateEntityData message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.entityId);
        buffer.writeVarInt(message.entries.size());
        message.entries.forEach(entry -> entry.write(buffer));
    }

    public static ServerMessageUpdateEntityData decode(FriendlyByteBuf buffer) {
        int entityId = buffer.readVarInt();
        int size = buffer.readVarInt();
        if(size<0||size>buffer.readableBytes())throw new io.netty.handler.codec.DecoderException("Invalid entity data entry count");
        List<DataEntry<?, ?>> entries = new ArrayList<>();
        for (int i = 0; i < size; ++i) {
            entries.add(DataEntry.read(buffer));
        }
        return new ServerMessageUpdateEntityData(entityId, entries);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ServerMessageUpdateEntityData message, IPayloadContext context) {
        if (context.flow().isClientbound()) {
            ClientLevel level = Minecraft.getInstance().level;
            if (level == null) {
                return;
            }
            Entity entity = level.getEntity(message.entityId);
            if (entity == null) {
                return;
            }
            SyncedEntityData instance = SyncedEntityData.instance();
            message.entries.forEach(entry -> instance.set(entity, entry.getKey(), entry.getValue()));
        }
    }
}
