package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.ability.HunterActionRules;
import com.atlanticpho.destiny2mod.ability.FistsRules;
import static com.atlanticpho.destiny2mod.network.GuardianActionPacket.*;

/** Reviewed playback policy for each supported network action. Authored track data stays in JSON. */
public final class GuardianActionDefinitions {
    public record Definition(int action, String clip, GuardianActionPlayback.Mode mode,
                             boolean castArms, boolean mirror, boolean upperBodyOnly) {
        public Definition(int action,String clip,GuardianActionPlayback.Mode mode,boolean castArms,boolean mirror) {
            this(action,clip,mode,castArms,mirror,upperBody(action,clip));
        }
        /** Reviewed MOD composition policy; imported/authored zero tracks are kept intact. */
        private static boolean upperBody(int action,String clip) { return action == 6 && clip.equals("pulse_throw") || action == NATIVE_SNARE_BOMB || action == 25 || (action == 26 || action == 40) && clip.equals("native_245048_ball_lightning_a926") || com.atlanticpho.destiny2mod.ability.NativeMeleeAnimations.upperBodyOnly(action) || com.atlanticpho.destiny2mod.ability.NativeSuperAnimations.upperBodyOnly(action) || com.atlanticpho.destiny2mod.ability.NativeGrenadeAnimations.nativeAction(action) || com.atlanticpho.destiny2mod.ability.NativeSequenceAnimations.upperBodyOnly(action) || action==42 && NativeWarlockBlinkMotion.CLIP.equals(clip); }
        public boolean includesBone(String bone) {
            return !upperBodyOnly() || bone.equals("torso") || bone.equals("head")
                || bone.equals("leftArm") || bone.equals("rightArm");
        }
    }

    private GuardianActionDefinitions() {}

    public static boolean supportedBody(int action,int bodyAction){
        return bodyAction==action||(bodyAction==CRACKSHOT_SUPPORTED||bodyAction==CRACKSHOT_AIR)&&HunterActionRules.nativeDodge(action)||action==38&&bodyAction==STORM_GLIDE_ENTER_BODY||action==39&&bodyAction==STORM_GLIDE_EXIT_BODY||action==11&&com.atlanticpho.destiny2mod.ability.NativeTitanDashAnimations.seismic(bodyAction)
            || action==FistsRules.SLAM_FLIGHT&&FistsRules.slamBody(bodyAction)
            || com.atlanticpho.destiny2mod.ability.ThundercrashRules.body(action,bodyAction);
    }
    /** Body choice is frozen by the accepting server. Keep the super identity
     * for masks and ownership while sharing the charged melee's actual clip. */
    public static Definition resolve(int action,int bodyAction,boolean sword,boolean localFirstPerson,float facing,float dx,float dz){
        if(!supportedBody(action,bodyAction))return null;
        if(bodyAction==CRACKSHOT_SUPPORTED||bodyAction==CRACKSHOT_AIR){
            // 80C3223D C609D6F0. Row+192 is a support-mode mask. Row+200
            // selects direction independently of the equipped dodge variant.
            boolean supported=bodyAction==CRACKSHOT_SUPPORTED;
            String clip=switch(action){
                case NATIVE_GAMBLER_DODGE,NATIVE_MARKSMAN_DODGE -> supported?"solar_aspects/80a8b50f":"solar_aspects/80a8b618";
                case NATIVE_GAMBLER_BACK,NATIVE_MARKSMAN_BACK -> supported?"solar_aspects/80a8b517":"solar_aspects/80a8b62d";
                case NATIVE_GAMBLER_LEFT,NATIVE_MARKSMAN_LEFT -> supported?"solar_aspects/80a8b518":"solar_aspects/80a8b622";
                case NATIVE_GAMBLER_RIGHT,NATIVE_MARKSMAN_RIGHT -> supported?"solar_aspects/80a8b51a":"solar_aspects/80a8b62b";
                default -> throw new IllegalArgumentException("Unsupported marked dodge");
            };
            return new Definition(action,clip,GuardianActionPlayback.Mode.ONCE,true,false);
        }
        if((action==38||action==39)&&stormGlideBody(bodyAction))
            return new Definition(action,"",GuardianActionPlayback.Mode.CONTROLS,false,false);
        var body=resolve(bodyAction,sword,localFirstPerson,facing,dx,dz);
        if(com.atlanticpho.destiny2mod.ability.ThundercrashRules.body(action,bodyAction))
            return new Definition(action,body.clip(),GuardianActionPlayback.Mode.SOURCE_CLOCK,true,false);
        if (action == FistsRules.SLAM_FLIGHT && bodyAction != action) {
            return new Definition(action, body.clip(), GuardianActionPlayback.Mode.HOLD, true, false);
        }
        return body==null||action==bodyAction?body:new Definition(action,body.clip(),body.mode(),body.castArms(),body.mirror());
    }

    public static boolean supported(int action) {
        return action >= 1 && (com.atlanticpho.destiny2mod.ability.NativeArcStaffAttackSource.action(action) || action <= 76 || com.atlanticpho.destiny2mod.ability.NativeMeleeAnimations.nativeAction(action) || com.atlanticpho.destiny2mod.ability.NativeSequenceAnimations.nativeAction(action)) && action != STOP_SLIDE && action != STOP_LIFT && action != CLEAR_ALL
            && action != GAMBLER_DODGE && action != MARKSMAN_DODGE;
    }

    public static Definition resolve(int action, boolean sword, boolean localFirstPerson,
                                     float facing, float dx, float dz) {
        if (!supported(action)) return null;
        // Work18 selects attack clips; the continuous body owner selects idle
        // and locomotion. A pending source request has no substitute clip.
        if(action==12||action==13)
            return new Definition(action,"",GuardianActionPlayback.Mode.HOLD,true,false);
        if(action==11){
            // Fists light attack consumes the Seismic Strike body selection.
            // Keep the super's publication clock, not a second animation binding.
            var shoulder=com.atlanticpho.destiny2mod.ability.NativeTitanDashAnimations.action(
                    com.atlanticpho.destiny2mod.ability.NativeTitanDashAnimations.SEISMIC_STRIKE);
            return new Definition(action,shoulder.clip(),GuardianActionPlayback.Mode.SOURCE_CLOCK,true,false);
        }
        if(action==10){
            var startup=com.atlanticpho.destiny2mod.ability.NativeSequenceAnimations.sourceAction(119041299L,0xB5EFE5F7);
            return new Definition(action,startup.clip(),GuardianActionPlayback.Mode.SOURCE_CLOCK,true,false);
        }
        // The real landing opens B92F. Work 2 addresses the paid actor's CABD69DE action.
        // Its native clock is not compressed to the former ten-tick MC window.
        if(action==16){
            var landing=com.atlanticpho.destiny2mod.ability.NativeSequenceAnimations.sourceAction(119041299L,0xCABD69DE);
            return new Definition(action,landing.clip(),GuardianActionPlayback.Mode.SOURCE_CLOCK,true,false);
        }
        if(action==27){
            var startup=com.atlanticpho.destiny2mod.ability.NativeSequenceAnimations.sourceAction(3769507633L,0xABC3E122);
            return new Definition(action,startup.clip(),GuardianActionPlayback.Mode.SOURCE_ONCE,true,false);
        }
        if(action==18||action==28||action==ARC_STAFF_GUARD)
            return new Definition(action,"",GuardianActionPlayback.Mode.CONTROLS,true,false);
        var staff=com.atlanticpho.destiny2mod.ability.NativeArcStaffAttackSource.byAction(action);
        if(staff!=null)return new Definition(action,staff.clip(),GuardianActionPlayback.Mode.SOURCE_CLOCK,true,false);
        var sequence=com.atlanticpho.destiny2mod.ability.NativeSequenceAnimations.action(action);
        if(sequence!=null)return new Definition(action,sequence.clip(),
            com.atlanticpho.destiny2mod.ability.TrappersAmbush.descent(sequence)
                ||com.atlanticpho.destiny2mod.ability.StasisActions.descent(sequence)
                ?GuardianActionPlayback.Mode.HOLD:GuardianActionPlayback.Mode.SOURCE_ONCE,true,false);
        if(com.atlanticpho.destiny2mod.ability.NativeGrenadeAnimations.nativeAction(action))
            return new Definition(action,com.atlanticpho.destiny2mod.ability.NativeGrenadeAnimations.clip(action),GuardianActionPlayback.Mode.SOURCE_ONCE,true,false);
        if(action==25)return new Definition(action,com.atlanticpho.destiny2mod.ability.NativeMeleeAnimations.ARC_HUNTER_CLIP,GuardianActionPlayback.Mode.SOURCE_ONCE,true,false);
        var imported=com.atlanticpho.destiny2mod.ability.NativeMeleeAnimations.action(action);
        if(imported!=null)return new Definition(action,imported.clip(),GuardianActionPlayback.Mode.SOURCE_ONCE,true,false);
        var importedSuper=com.atlanticpho.destiny2mod.ability.NativeSuperAnimations.action(action);
        if(importedSuper!=null)return new Definition(action,importedSuper.clip(),GuardianActionPlayback.Mode.ONCE,true,false);
        String clip = switch (action) {
            case AIR_JUMP -> "air_jump";
            case SLIDE -> "slide";
            case 3, 4 -> com.atlanticpho.destiny2mod.ability.NativeSequenceAnimations.arcBarricadeBody(action==4).clip();
            case 5 -> "rocket_lift";
            case 6 -> "pulse_throw";
            case 7 -> "seismic_strike";
            case 9 -> "basic_melee";
            // Charge receiver 80C39361/W6 and the committed 34DF action select different body clips.
            case 14 -> "native_245048_thunderclap_abf6";
            case 15 -> "thunderclap_release";
            // Existing paid MC startup selects DEB1 Work27 explicitly; do not fall back to a handwritten clip.
            case 17 -> com.atlanticpho.destiny2mod.ability.NativeSequenceAnimations.sourceAction(119041298L,0x39961203).clip();
            case 19 -> com.atlanticpho.destiny2mod.ability.NativeSequenceAnimations.sourceAction(119041298L,0x08974143).clip();
            case 20 -> "native_ballistic_airborne";
            case 21 -> "native_ballistic_landing";
            case 22 -> com.atlanticpho.destiny2mod.ability.NativeSequenceAnimations.thrusterAction(facing,dx,dz).clip();
            case NATIVE_MARKSMAN_DODGE -> com.atlanticpho.destiny2mod.ability.MarksmanDodgeSample.CLIP;
            case NATIVE_MARKSMAN_BACK -> "native_245048_marksman_ad90";
            case NATIVE_MARKSMAN_LEFT -> "native_245048_marksman_ad92";
            case NATIVE_MARKSMAN_RIGHT -> "native_245048_marksman_adc6";
            case NATIVE_GAMBLER_DODGE -> "native_245048_gambler_a8d5";
            case NATIVE_GAMBLER_BACK -> "native_245048_gambler_a8ca";
            case NATIVE_GAMBLER_LEFT -> "native_245048_gambler_adc4";
            case NATIVE_GAMBLER_RIGHT -> "native_245048_gambler_adc7";
            case NATIVE_SNARE_BOMB -> "native_245048_snare_a8d8";
            case 24 -> com.atlanticpho.destiny2mod.ability.NativeSequenceAnimations.primaryClip(25156515L,"rift_cast");
            // Sparse source-bound primary pose; MC projectile scheduling remains independent.
            case 26,40 -> "native_245048_ball_lightning_a926";
            // Actual Staff requests resolve before this legacy switch.
            case 31 -> com.atlanticpho.destiny2mod.ability.ArcSuperSelection.stormtranceEntry().clip();
            case 32,33,36,37 -> "";
            case HUNTER_JUMP -> "hunter_jump";
            case 35 -> "warlock_glide";
            case 38 -> "storm_jump";
            case 39 -> "storm_jump_land";
            case HUNTER_BLINK -> "hunter_blink";
            case SKIP_THROW -> "skip_throw";
            default -> throw new IllegalArgumentException("Unmapped Guardian action " + action);
        };
        if(action==32||action==33||action==36||action==37)
            return new Definition(action,clip,GuardianActionPlayback.Mode.CONTROLS,action!=32,false);
        return new Definition(action, clip, mode(clip), HunterActionRules.nativeDodge(action) || action == NATIVE_SNARE_BOMB || action == 14 || action == 15 || action == 26 || action == 40 || castArms(clip), false);
    }

    public static GuardianActionPlayback.Mode mode(String clip) {
        if(clip.startsWith("native_245048_priority_action_")||clip.startsWith("native_245048_thruster_"))return GuardianActionPlayback.Mode.SOURCE_ONCE;
        return switch (clip) {
            case "native_245048_ball_lightning_a926", "native_245048_snare_a8d8" -> GuardianActionPlayback.Mode.SOURCE_ONCE;
            case "native_ballistic_landing", "thunderclap_release" -> GuardianActionPlayback.Mode.SOURCE_CLOCK;
            case "native_245048_thunderclap_abf6","storm_jump","native_ballistic_airborne" -> GuardianActionPlayback.Mode.HOLD;
            default -> GuardianActionPlayback.Mode.ONCE;
        };
    }

    public static String mirrorBone(String bone) {
        return bone.startsWith("left") ? "right" + bone.substring(4) : bone.startsWith("right") ? "left" + bone.substring(5) : bone;
    }

    public static boolean castArms(String clip) {
        return clip.startsWith("native_245048_priority_action_") || clip.startsWith("native_245048_thruster_") || HunterActionRules.castArms(clip) || clip.contains("barricade") || clip.equals("pulse_throw")
            || clip.equals("seismic_strike") || clip.equals("basic_melee") || clip.equals("rift_cast")
            || clip.startsWith("chain_lightning") || clip.startsWith("fists_") || clip.startsWith("thunderclap_")
            || clip.startsWith("thundercrash_") || (clip.startsWith("ballistic_")||clip.startsWith("native_ballistic_")) || clip.startsWith("thruster_");
    }
}
