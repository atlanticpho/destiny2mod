package com.atlanticpho.destiny2mod.client;

/** 客户端缓存：由 SyncLightDataPacket 更新，供 HUD 读取。 */
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod",value=net.neoforged.api.distmarker.Dist.CLIENT)
public final class ClientLightData {
    @net.neoforged.bus.api.SubscribeEvent
    public static void logout(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) {
        currentLight=0;
        lightCap=500;
    }
    public static int currentLight = 0;
    public static int lightCap = 500;

    private ClientLightData() {}
}
