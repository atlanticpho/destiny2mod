package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.render.ClientTracerStore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 服务端 -> 客户端：射击曳光。
 * 子弹速度极快（可达 15+ 格/tick），服务端实体在同 tick 内命中消亡，客户端实体可能从未 tick，
 * 基于实体同步的曳光不可靠——改为服务端发射时广播弹道参数，客户端本地模拟曳光线段。
 *
 * @param origin  已确认射击的枪口世界坐标，客户端不得再用当前相机替换
 * @param dir     单位方向向量
 * @param speed   弹速（格/tick）；<=0 表示 hitscan（瞬时弹道，直接画满整段后快速淡出）
 * @param maxDist 最大飞行距离（命中点距离或射程）
 */
public record ServerMessageTracer(Vec3 origin, Vec3 dir, float speed, double maxDist,
                                  int shooterId, ResourceLocation gunId) implements CustomPacketPayload {
    public static final Type<ServerMessageTracer> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID, "gun_tracer"));

    public static final StreamCodec<ByteBuf, ServerMessageTracer> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public ServerMessageTracer decode(ByteBuf buf) {
            Vec3 origin = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
            Vec3 dir = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
            float speed = buf.readFloat();
            double maxDist = buf.readDouble();
            int shooterId=buf.readInt();
            ResourceLocation gunId=ResourceLocation.parse(ByteBufCodecs.STRING_UTF8.decode(buf));
            return new ServerMessageTracer(origin, dir, speed, maxDist, shooterId, gunId);
        }

        @Override
        public void encode(ByteBuf buf, ServerMessageTracer p) {
            buf.writeDouble(p.origin().x);
            buf.writeDouble(p.origin().y);
            buf.writeDouble(p.origin().z);
            buf.writeDouble(p.dir().x);
            buf.writeDouble(p.dir().y);
            buf.writeDouble(p.dir().z);
            buf.writeFloat(p.speed());
            buf.writeDouble(p.maxDist());
            buf.writeInt(p.shooterId());
            ByteBufCodecs.STRING_UTF8.encode(buf,p.gunId().toString());
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ServerMessageTracer packet, IPayloadContext context) {
        ClientTracerStore.add(packet);
    }
}
