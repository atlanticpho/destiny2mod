package com.atlanticpho.destiny2mod.combat;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import java.util.Map;

/** Opt-in adapter for decoded sword actions. No gun defaults, authored poses or
 * weapon-name lookup are used when a sword's source contract is incomplete. */
public final class SourceSwordProfile {
    public int schema;
    @SerializedName("runtime_enabled") public boolean runtimeEnabled;
    @SerializedName("source_strategy") public String sourceStrategy;
    @SerializedName("third_person") public boolean thirdPerson;
    @SerializedName("grip_policy") public String gripPolicy;
    @SerializedName("model_units_per_metre") public float modelUnitsPerMetre=38;
    /** Physical MC proportions are independent of the mesh storage unit. */
    @SerializedName("world_units_per_metre") public float worldUnitsPerMetre=16;
    /** Explicit MC action-clock adapter for decoded ground attack windows.
     * Native hit-event clock corrections and movement cancel remain unbound. */
    @SerializedName("follow_up_policy") public String followUpPolicy;
    public Map<String, Action> actions = Map.of();
    /** Ordered native combo choices. Keys describe the MC input and source condition. */
    public Map<String, List<String>> chains = Map.of();
    @SerializedName("combo_reset_seconds") public double comboResetSeconds;
    @SerializedName("idle_clip") public String idleClip;
    /** MC can hold an explicitly identified source sample instead of fabricating an idle loop. */
    @SerializedName("idle_pose_seconds") public Double idlePoseSeconds;
    /** Original motion-set cycles; MC owns speed/direction and transitions. */
    public Locomotion locomotion;
    @SerializedName("draw_clip") public String drawClip;
    @SerializedName("put_away_clip") public String putAwayClip;
    public Guard guard;

    public static final class Locomotion {
        public String policy;
        @SerializedName("guard_upper_body_policy") public String guardUpperBodyPolicy;
        @SerializedName("transition_seconds") public double transitionSeconds;
        @SerializedName("minimum_speed") public double minimumSpeed;
        @SerializedName("motion_sets") public List<MotionSet> motionSets=List.of();
        public void prepare(){
            var ordered=new java.util.ArrayList<>(motionSets);
            for(var set:ordered)set.angle=Math.atan2(set.sourceDirection[1],set.sourceDirection[0]);
            ordered.sort(java.util.Comparator.comparingDouble(set->set.angle));
            motionSets=List.copyOf(ordered);
        }
    }
    public static final class MotionSet {
        @SerializedName("source_direction") public double[] sourceDirection;
        public transient double angle;
        public List<MotionSample> samples=List.of();
    }
    public static final class MotionSample {
        public String clip;
        @SerializedName("duration_seconds") public double durationSeconds;
        @SerializedName("speed_metres_per_second") public double speedMetresPerSecond;
        @SerializedName("cycle_distance_metres") public double cycleDistanceMetres;
    }

    public static final class Action {
        /** Explicit MC projectile delivery; pose still uses this owned action. */
        @SerializedName("projectile_action") public boolean projectileAction;
        boolean hasLateWindow(){
            for (var window : followUps) if ((float)window.acceptEndSeconds >= durationSeconds) return true;
            return false;
        }
        SourceSwordTimeline contactsAt(double start,double scale){
            return new SourceSwordTimeline(start,durationSeconds,contacts,scale);
        }
        SourceSwordTimeline soundsAt(double start,double scale){
            return new SourceSwordTimeline(start,durationSeconds,sounds,scale);
        }
        public String clip;
        @SerializedName("source_action") public String sourceAction;
        @SerializedName("duration_seconds") public double durationSeconds;
        @SerializedName("timing_stat") public String timingStat;
        @SerializedName("ammo_cost") public int ammoCost;
        @SerializedName("energy_cost") public double energyCost;
        @SerializedName("minimum_energy") public double minimumEnergy;
        @SerializedName("minimum_guard_seconds") public double minimumGuardSeconds;
        /** Independent cumulative actor stream at raw +0x60. Kept separate
         * from control-bone root and player model pose offsets. */
        @SerializedName("actor_trajectory") public ActorTrajectory actorTrajectory;
        /** Original motion samples consumed by the MC collision adapter. This
         * does not assign gameplay meaning to undecoded native event integers. */
        public List<Contact> contacts = List.of();
        public List<Sound> sounds = List.of();
        @SerializedName("follow_ups") public List<FollowUp> followUps = List.of();
    }

    public static final class FollowUp {
        public String input;
        @SerializedName("next_action") public String nextAction;
        @SerializedName("next_chain") public String nextChain;
        @SerializedName("source_node") public String sourceNode;
        @SerializedName("source_window") public String sourceWindow;
        @SerializedName("source_next_node") public String sourceNextNode;
        @SerializedName("accept_start_seconds") public double acceptStartSeconds;
        @SerializedName("transition_seconds") public double transitionSeconds;
        @SerializedName("accept_end_seconds") public double acceptEndSeconds;

        public boolean accepts(double sourceSeconds) {
            // Original clock/curve comparisons are float32 and inclusive.
            float sample=(float)sourceSeconds;
            return Float.isFinite(sample)&&sample>=acceptStartSeconds&&sample<=acceptEndSeconds;
        }
        public double deadline(double started,double scale,double received) {
            // A late accepted click never rewinds already consumed samples.
            return Math.max(received,started+transitionSeconds*scale);
        }
    }

    public static final class ActorTrajectory {
        public String policy;
        @SerializedName("pointer_offset") public String pointerOffset;
        @SerializedName("stream_offset") public int streamOffset;
        public int codec;
        @SerializedName("source_frames") public int sourceFrames;
        @SerializedName("sample_rate") public int sampleRate;
        /** [source seconds, source +X forward, +Y left, +Z up], in metres.
         * Fractional interpolation was checked against the native codec. */
        public List<double[]> samples=List.of();

        public double[] sample(double seconds) {
            double frame=Math.clamp(seconds*sampleRate,0,samples.size()-1);
            int first=(int)Math.floor(frame),second=Math.min(first+1,samples.size()-1);
            double weight=frame-first;var a=samples.get(first);var b=samples.get(second);
            return new double[]{a[1]+(b[1]-a[1])*weight,a[2]+(b[2]-a[2])*weight,a[3]+(b[3]-a[3])*weight};
        }
    }

    public static class Sample {
        @SerializedName("time_seconds") public double timeSeconds;
    }

    public static final class Sound extends Sample {
        @SerializedName("local_sound") public net.minecraft.resources.ResourceLocation localSound;
        @SerializedName("remote_sound") public net.minecraft.resources.ResourceLocation remoteSound;
        public float volume=1, pitch=1;
    }

    public static final class Contact extends Sample {
        public float damage;
        @SerializedName("reach_blocks") public double reachBlocks;
        @SerializedName("hit_padding_blocks") public double hitPaddingBlocks;
        @SerializedName("max_targets") public int maxTargets;
        /** Previous/current source blade grip and tip, feet-relative MC blocks. */
        public double[][] sweep;
    }

    public static final class Guard {
        public String clip;
        @SerializedName("enter_clip") public String enterClip;
        @SerializedName("exit_clip") public String exitClip;
        @SerializedName("enter_seconds") public double enterSeconds;
        @SerializedName("exit_seconds") public double exitSeconds;
        @SerializedName("damage_retained") public float damageRetained;
        @SerializedName("front_dot_minimum") public double frontDotMinimum;
        @SerializedName("energy_capacity") public double energyCapacity;
        @SerializedName("energy_per_second") public double energyPerSecond;
        @SerializedName("energy_per_damage") public double energyPerDamage;
        @SerializedName("recharge_per_second") public double rechargePerSecond;
        @SerializedName("recharge_delay_seconds") public double rechargeDelaySeconds;
    }

    public boolean enabled() {
        return runtimeEnabled;
    }

}
