package com.atlanticpho.destiny2mod.combat;

import com.google.gson.annotations.SerializedName;

/** Separate gameplay stage clocks and authored clip lengths. Schema 1 retains
 * its explicit full-clip adapter; schema 2 uses verified independent stages. */
public final class SegmentedReload {
    public int schema = 1;
    @SerializedName("intro_seconds") public double introSeconds;
    @SerializedName("loop_seconds") public double loopSeconds;
    @SerializedName("end_seconds") public double endSeconds;
    @SerializedName("feed_seconds") public double feedSeconds;
    @SerializedName("rounds_per_loop") public int roundsPerLoop = 1;
    @SerializedName("source_intro_seconds") public double sourceIntroSeconds;
    @SerializedName("source_loop_seconds") public double sourceLoopSeconds;
    @SerializedName("source_end_seconds") public double sourceEndSeconds;
    @SerializedName("feed_fraction") public double feedFraction;
    private SegmentedReload copy() {
        var result=new SegmentedReload();result.schema=schema;result.introSeconds=introSeconds;
        result.loopSeconds=loopSeconds;result.endSeconds=endSeconds;result.feedSeconds=feedSeconds;
        result.roundsPerLoop=roundsPerLoop;result.sourceIntroSeconds=sourceIntroSeconds;
        result.sourceLoopSeconds=sourceLoopSeconds;result.sourceEndSeconds=sourceEndSeconds;
        result.feedFraction=feedFraction;return result;
    }
    public SegmentedReload withPerks(net.minecraft.world.item.ItemStack stack) {
        int rounds=Math.clamp(com.atlanticpho.destiny2mod.perk.SharedPerkEffects.reloadRounds(stack,roundsPerLoop),1,8);
        if(rounds==roundsPerLoop)return this;
        var result=copy();
        result.roundsPerLoop=rounds;return result;
    }

    /** Only the native loop properties are modified. The fixed intro is not a
     * reload-stat curve. Existing MC perk/masterwork scalars remain adapters. */
    public SegmentedReload withClock(net.minecraft.world.item.ItemStack stack,
                                     net.minecraft.world.entity.player.Player holder) {
        var result=withPerks(stack);
        if(schema!=2)return result;
        var definition=com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(stack).orElse(null);
        double loop=loopSeconds;
        if(definition!=null && definition.getSourceReloadTiming()!=null)
            loop=definition.getSourceReloadTiming().seconds(stack,
                stack.getOrDefault(com.atlanticpho.destiny2mod.component.ModDataComponents.GUN_AMMO.get(),0)>0,(float)loop);
        loop*=com.atlanticpho.destiny2mod.item.GunDataAccess.perkReloadScalar(stack,holder);
        return result.withLoopSeconds(loop);
    }

    /** Authoritative stage clock travels with the action packet; never infer it
     * from the tick-rounded total or apply its scalar to the intro. */
    public SegmentedReload withLoopSeconds(double seconds) {
        double feed=schema==2?seconds*feedFraction:feedSeconds;
        if(!Double.isFinite(seconds)||seconds<.05||seconds>10||!Double.isFinite(feed)||feed<=0||feed>seconds)
            throw new IllegalArgumentException("Invalid segmented reload loop duration");
        var result=copy();result.loopSeconds=seconds;
        result.feedSeconds=feed;return result;
    }

    public int loops(int rounds) {
        if (rounds < 1 || rounds > 1024) throw new IllegalArgumentException("Invalid reload capacity");
        if(roundsPerLoop<=0)throw new IllegalArgumentException("Nonpositive segmented reload feed");
        return 1+(rounds-1)/roundsPerLoop;
    }
    public double seconds(int rounds) { return introSeconds + loops(rounds) * loopSeconds + endSeconds; }
    public int[] feedTicks(int rounds, int durationTicks) {
        if (durationTicks < 1) throw new IllegalArgumentException("Invalid reload duration");
        int[] result = new int[loops(rounds)];
        double scale = schema==2 ? 20 : durationTicks / seconds(rounds);
        for (int i = 0; i < result.length; i++)
            result[i] = Math.clamp((int)Math.ceil((introSeconds + i * loopSeconds + feedSeconds) * scale - 1e-8), 1, durationTicks);
        return result;
    }
    public double stageMillis(String stage, int rounds, int totalMillis) {
        double seconds = switch (stage) {
            case "reload_intro" -> introSeconds;
            case "reload_loop" -> loopSeconds;
            case "reload_end" -> endSeconds;
            default -> throw new IllegalArgumentException("Unknown reload stage " + stage);
        };
        return schema==2 ? seconds*1000 : seconds / seconds(rounds) * totalMillis;
    }
    public double sourceStageSeconds(String stage) {
        return switch(stage) {
            case "reload_intro" -> schema==2?sourceIntroSeconds:introSeconds;
            case "reload_loop" -> schema==2?sourceLoopSeconds:loopSeconds;
            case "reload_end" -> schema==2?sourceEndSeconds:endSeconds;
            default -> throw new IllegalArgumentException("Unknown reload stage "+stage);
        };
    }
}
