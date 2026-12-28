package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.FistsRules;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.atlanticpho.destiny2mod.network.NativeFistsHostFactPacket;
import io.netty.buffer.Unpooled;
import java.util.UUID;
import net.minecraft.world.phys.Vec3;

public final class NativeFistsBodyBudgetChecks {
    private static final UUID OWNER = UUID.fromString("20d56025-22ce-43e8-a93c-594eb7a684ab");
    private static final long PAID = GuardianActionIdentity.of(3, 1);
    private static final int FULL = FistsRules.DURATION;

    private static NativeFistsAbilityStateQuantity.ActualFact fact(long sequence,
            NativeFistsAbilityStateQuantity.Kind kind, int ticks, double ordinal) {
        int action = sequence == 1 ? 10 : 11;
        return new NativeFistsAbilityStateQuantity.ActualFact(OWNER, 7, PAID,
                GuardianActionIdentity.of(3, sequence), sequence, kind, action, ticks, (long) ordinal, ordinal);
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        var world = new Object();
        var start = fact(1, NativeFistsAbilityStateQuantity.Kind.PAID_START, FULL, 10);
        var state = new NativeFistsAbilityStateQuantity.State(world, start);
        check(state.energy(10) == 1f, "First source Work needs the full paid budget before any HUD or animation packet");
        check(state.energy(12) == (FULL - 2f) / FULL, "Age the actual starting budget");
        var shoulder = fact(2, NativeFistsAbilityStateQuantity.Kind.ACTION, 300, 20);
        state.accept(world, shoulder);
        check(state.energy(25) == 295f / FULL, "Honor the server spend rather than the previous estimate");
        check(state.energy(19) == 300f / FULL, "An earlier render ordinal cannot inflate energy");
        try {
            state.accept(new Object(), fact(3, NativeFistsAbilityStateQuantity.Kind.OTHER, 290, 30));
            throw new AssertionError("Different world accepted a prior paid episode");
        } catch (IllegalArgumentException expected) { }
        state.accept(world, fact(3, NativeFistsAbilityStateQuantity.Kind.HARD_STOP, 290, 30));
        check(state.energy(30) == 0, "STOP retires remaining energy immediately");
        var next = new NativeFistsAbilityStateQuantity.State(world, start);
        next.actualMcStop("actual world retirement", 14);
        check(next.energy(14) == 0, "Local retirement releases the cast read");
        var packet = new NativeFistsHostFactPacket(7, OWNER, PAID, PAID, 1, NativeFistsHostFactPacket.PAID_START,
                10, 90, FistsRules.CAST, FULL, 90, -1, new UUID(0, 0), Vec3.ZERO, Vec3.ZERO, Vec3.ZERO,
                false, Vec3.ZERO, false, false, null);
        var buffer = Unpooled.buffer();
        try {
            NativeFistsHostFactPacket.STREAM_CODEC.encode(buffer, packet);
            check(packet.equals(NativeFistsHostFactPacket.STREAM_CODEC.decode(buffer)) && !buffer.isReadable(),
                    "Wire copy must preserve identity and energy together");
        } finally { buffer.release(); }
        System.out.println("PASS: paid start, elapsed time, actual spend, world ownership, retirement and packet round trip");
    }
}
