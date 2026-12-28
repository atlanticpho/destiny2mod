package com.atlanticpho.destiny2mod.network.message;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 与 TACZ com.tacz.guns.network.message.ClientMessagePlayerCrawl 逐字一致（NeoForge Payload 适配）。 */
public record ClientMessagePlayerCrawl(boolean isCrawl) implements CustomPacketPayload {
    public static final Type<ClientMessagePlayerCrawl> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("destiny2mod", "client_player_crawl"));
    public static final StreamCodec<FriendlyByteBuf, ClientMessagePlayerCrawl> STREAM_CODEC = StreamCodec.ofMember(ClientMessagePlayerCrawl::encode, ClientMessagePlayerCrawl::decode);

    public static void encode(ClientMessagePlayerCrawl message, FriendlyByteBuf buf) {
        buf.writeBoolean(message.isCrawl);
    }

    public static ClientMessagePlayerCrawl decode(FriendlyByteBuf buf) {
        return new ClientMessagePlayerCrawl(buf.readBoolean());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ClientMessagePlayerCrawl message, IPayloadContext context) {
        if (context.flow().isServerbound() && context.player() instanceof ServerPlayer entity) {
            IGunOperator.fromLivingEntity(entity).crawl(message.isCrawl);
        }
    }
}
