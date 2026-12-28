package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.ghost.GhostSoundTimeline;
import java.util.List;
import net.minecraft.gametest.framework.*;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_patrol")
@PrefixGameTestTemplate(false)
public final class GhostSoundTests {
    private static final List<GhostSoundTimeline.Marker> MARKERS = List.of(
        new GhostSoundTimeline.Marker(0, "start"), new GhostSoundTimeline.Marker(.3, "movement"));
    private static void check(boolean value, String message) { if (!value) throw new AssertionError(message); }
    @GameTest(template = "empty") public static void nativeMarkersFireOnceAndLoopAtSourceBoundary(GameTestHelper h) {
        var cursor = new GhostSoundTimeline();
        check(cursor.advance("scan:1", 0, 1, true, MARKERS).equals(List.of("start")), "frame zero plays at entry");
        check(cursor.advance("scan:1", 0, 1, true, MARKERS).isEmpty(), "duplicate render/tick must not repeat");
        cursor.advance("scan:1", .2, 1, true, MARKERS);
        check(cursor.advance("scan:1", .35, 1, true, MARKERS).equals(List.of("movement")), "marker crossing plays exactly once");
        cursor.advance("scan:1", .95, 1, true, MARKERS);
        check(cursor.advance("scan:1", 1.05, 1, true, MARKERS).equals(List.of("start")), "loop wrap includes next cycle frame zero");
        check(cursor.advance("scan:1", 1.05, 1, true, MARKERS).isEmpty(), "loop wrap not duplicated");
        h.succeed();
    }
    @GameTest(template = "empty") public static void lateTrackingAndClockChangesDoNotReplayOldAudio(GameTestHelper h) {
        var cursor = new GhostSoundTimeline();
        check(cursor.advance("scan:1", 12.5, 1, true, MARKERS).isEmpty(), "late observer skips all historical events");
        check(cursor.advance("scan:1", 14.5, 1, true, MARKERS).equals(List.of("movement")), "stall only allows events in latest quarter second");
        check(cursor.advance("scan:1", .2, 1, true, MARKERS).isEmpty(), "clock rewind does not replay past events");
        check(cursor.advance("recall:2", 0, 1, false, MARKERS).equals(List.of("start")), "new authoritative phase has a fresh cursor");
        check(cursor.advance("recall:2", 2, 1, false, MARKERS).isEmpty(), "one-shot does not loop");
        h.succeed();
    }
}
