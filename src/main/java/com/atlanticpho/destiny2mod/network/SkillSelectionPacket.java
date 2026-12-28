package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.ability.GuardianElement;
import com.atlanticpho.destiny2mod.ability.GuardianLoadout;
import com.atlanticpho.destiny2mod.ability.GuardianLoadouts;
import com.atlanticpho.destiny2mod.ability.GuardianSkillSelection;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Slot indices refer to the menu for a particular class and elemental branch. */
public record SkillSelectionPacket(int guardianClass, int element, int slot, int choice) implements CustomPacketPayload {
    public static final Type<SkillSelectionPacket> TYPE = new Type<>(ResourceLocation.parse("destiny2mod:skill_selection"));
    public static final StreamCodec<ByteBuf, SkillSelectionPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SkillSelectionPacket::guardianClass, ByteBufCodecs.VAR_INT, SkillSelectionPacket::element,
            ByteBufCodecs.VAR_INT, SkillSelectionPacket::slot, ByteBufCodecs.VAR_INT, SkillSelectionPacket::choice, SkillSelectionPacket::new);

    public SkillSelectionPacket(GuardianClass kind, GuardianElement element, int slot, int choice) {
        this(kind.ordinal(), element.ordinal(), slot, choice);
    }

    public SkillSelectionPacket(GuardianLoadout shown, int slot, int choice) {
        this(shown.guardianClass(), shown.element(), slot, choice);
    }

    public boolean matches(GuardianLoadout active) {
        return guardianClass == active.guardianClass().ordinal() && element == active.element().ordinal();
    }

    @Override public Type<SkillSelectionPacket> type() { return TYPE; }

    public static void handle(SkillSelectionPacket packet, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player) || !GuardianLoadouts.canSynchronize(player)) return;
        if (packet.matches(GuardianLoadouts.current(player))) {
            GuardianSkillSelection.select(player, packet.slot(), packet.choice());
        } else {
            GuardianSkillSelection.sync(player);
        }
    }
}
