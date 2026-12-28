package com.atlanticpho.destiny2mod.client.sanctuary;

import com.atlanticpho.destiny2mod.ability.GuardianElement;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

/** Server-confirmed learning state. Absence means unknown, never implicitly learned. */
@EventBusSubscriber(modid = "destiny2mod", value = Dist.CLIENT)
public final class IkoraLearningClient {
    public record Status(boolean learned, boolean available, int price, String condition) {}
    private record Choice(String kind, String element, int slot, int index) {}
    private static Map<String, Status> entries = Map.of();
    private static Map<Choice, Status> choices = Map.of();

    public static void receive(CompoundTag snapshot) {
        var next = new HashMap<String, Status>();
        var nextChoices = new HashMap<Choice, Status>();
        for (var value : snapshot.getList("entries", Tag.TAG_COMPOUND)) {
            var row = (CompoundTag)value;
            var status = new Status(row.getBoolean("learned"), row.getBoolean("available"), row.getInt("price"), row.getString("condition"));
            next.put(row.getString("id"), status);
            for (int index : row.getIntArray("choice_indices")) nextChoices.put(new Choice(row.getString("guardian_class"),
                row.getString("element"), row.getInt("selection_slot"), index), status);
        }
        entries = Map.copyOf(next);
        choices = Map.copyOf(nextChoices);
    }

    public static Status status(String kind, GuardianElement element, String category, long hash) {
        return entries.get(kind + "/" + element.getSerializedName() + "/" + category + "/" + hash);
    }
    public static Status choice(String kind, GuardianElement element, int slot, int index) {
        return choices.get(new Choice(kind, element.getSerializedName(), slot, index));
    }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        entries = Map.of();
        choices = Map.of();
    }

    private IkoraLearningClient() {}
}

