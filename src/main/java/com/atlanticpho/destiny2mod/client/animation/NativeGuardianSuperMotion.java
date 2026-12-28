package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationLayerClock;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationParameters;
import com.google.gson.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/** Categories read from each super's actual created held actor. Profiles are
 * admitted only after original body-bank conversion; an absent profile does
 * not substitute an ordinary sword or a procedural super pose. */
public final class NativeGuardianSuperMotion {
    // Per-frame source tracks carry their admitted coordinate contract. Static
    // prop support locators cannot establish a permanent two-hand action lock.
    private record Segment(String clip,float start,float end){}
    private static boolean heldBodyOwner(long inventory){return inventory==2747500761L||inventory==2747500760L||inventory==375052468L||inventory==375052469L;}
    private record Driver(long inventory,NativeAnimationLayerClock.Spec clock,float duration,List<Segment> segments){}
    record StandingSample(String clip,float time){}
    private static Map<String,Driver> drivers;
    private static NativeAnimationParameters.Program parameterProgram;
    private static Map<String,NativeGuardianAimMotion> dynamicAim;
    private static final Map<Player,Standing> STANDING=new WeakHashMap<>();
    private record GoldenSource(GuardianMotionClips.Clip fitted,GuardianMotionClips.Clip afterAds){}
    /** Base and action consumers share two bounded partial slots. A completed
     * MC contact pose must not be fed back as an authored source wrist pose. */
    static final class GoldenSources {
        final Object level;final long cast;
        private final SourceSwordPoseCache<GoldenSource> samples=new SourceSwordPoseCache<>();
        GoldenSources(Object level,long cast){this.level=level;this.cast=cast;}
        void remember(long tick,float partial,GuardianMotionClips.Clip fitted,GuardianMotionClips.Clip afterAds){
            samples.begin(tick);samples.put(partial,new GoldenSource(fitted,afterAds));
        }
        GuardianMotionClips.Clip source(long tick,float partial,GuardianMotionClips.Clip fitted){
            samples.begin(tick);var source=samples.get(partial);
            return source!=null&&source.fitted()==fitted?source.afterAds():fitted;
        }
    }
    private static final Map<Player,GoldenSources> GOLDEN_SOURCES=new WeakHashMap<>();
    private static final Set<String> MAUL_ACTIONS=Set.of(
        "native_245048_priority_action_1972080b_ab1a","native_245048_priority_action_334f4a72_aaf7",
        "native_245048_priority_action_8eac5cab_aaf9","native_245048_priority_action_7843564f_aaeb",
        "native_245048_priority_action_d8d0835e_aaee","native_245048_priority_action_73ac484e_aae9");
    private record ActionPose(Object level,GuardianMotionClips.Clip source,float time,float weight,
        com.atlanticpho.destiny2mod.client.GuardianActionClient.MotionFrame frame){}
    private static final Map<Player,ActionPose> ACTIONS=new WeakHashMap<>();
    private static final class Standing {
        final Object level;final long cast;final String clip;
        final NativeAnimationParameters parameters;
        final NativeAnimationLayerClock clock=new NativeAnimationLayerClock();
        double last=Double.NaN;float time;
        Standing(Player player,long cast,String clip){this.level=player.level();this.cast=cast;this.clip=clip;
            parameters=parameterProgram.newState();}
    }
    static void clear(){NativeVoidRoamingMotion.clear();if(dynamicAim!=null)dynamicAim.values().forEach(NativeGuardianAimMotion::clear);STANDING.clear();GOLDEN_SOURCES.clear();ACTIONS.clear();NativeWarlockSuperMotion.clear();NativeHunterGoldenMotion.clear();NativeBladeBarrageMotion.clear();NativeThundercrashMotion.clear();NativeStormsEdgeMotion.clear();NativeArcStaffStandingMotion.clear();NativeArcStaffTravelMotion.clear();NativeArcStaffAttackMotion.clear(); NativeFistsStandingMotion.clear();}
    record Resources(Map<String,Driver> drivers,NativeAnimationParameters.Program parameterProgram,Map<String,NativeGuardianAimMotion> dynamicAim){}
    static Resources prepare(JsonObject root,net.minecraft.server.packs.resources.ResourceManager resources)throws java.io.IOException,java.security.NoSuchAlgorithmException{
        var result=new HashMap<String,Driver>();
        var aim=new HashMap<String,NativeGuardianAimMotion>();
        var program=NativeAnimationParameters.compileProgram(root.getAsJsonObject("parameter_program"));
        for(var entry:root.getAsJsonObject("clips").entrySet()){
            var row=entry.getValue().getAsJsonObject();
            if(row.has("dynamic_aim")){
                var grid=row.getAsJsonObject("dynamic_aim");
                aim.put(entry.getKey(),new NativeGuardianAimMotion(entry.getKey(),grid,resources));
            }
            if(!row.has("driver")||row.get("driver").isJsonNull())continue;
            long inventory=row.get("inventory_hash").getAsLong();
            var driver=row.getAsJsonObject("driver");var spec=NativeAnimationLayerClock.Spec.read(driver.getAsJsonObject("clock"));
            float duration=driver.get("duration_seconds").getAsFloat();
            var segments=new ArrayList<Segment>();
            if(driver.has("segments"))for(var value:driver.getAsJsonArray("segments")){
                var segment=value.getAsJsonObject();String clip=segment.get("clip").getAsString();
                float start=segment.get("start_ticks").getAsFloat(),next=segment.get("end_ticks").getAsFloat();
                segments.add(new Segment(clip,start,next));
            }
            result.put(entry.getKey(),new Driver(inventory,spec,duration,segments));
        }
        return new Resources(result,program,aim);
    }
    static void resources(Resources prepared){clear();drivers=prepared.drivers();parameterProgram=prepared.parameterProgram();dynamicAim=prepared.dynamicAim();}
    /** Observe independently of the selected ground cycle. Skin, armor and
     * prop requests share one original filter state for this actual player. */
    static void observeAim(Player player,float partial){NativeWarlockSuperMotion.observeAim(player,partial);if(dynamicAim!=null)for(var aim:dynamicAim.values())aim.observe(player,partial);}
    static Map<String,float[]> dynamicCycle(Player player,float partial,String clip,float time){
        if(clip.startsWith("warlock/"))return NativeWarlockSuperMotion.dynamicCycle(player,partial,clip,time);
        var golden=NativeHunterGoldenLookMotion.cycle(player,partial,clip,time);if(golden!=null)return golden;
        var aim=dynamicAim==null?null:dynamicAim.get(clip);return aim==null?null:aim.sample(player,partial,time);
    }
    /** Read-only evidence from Golden's actual selected body consumer. */
    public static Map<String,Object> goldenLookSnapshot(Player player){return NativeHunterGoldenLookMotion.snapshot(player);}
    /** Read-only evidence from the actual consumer; does not load or sample. */
    static NativeGuardianAimMotion.Input goldenAimInput(Player player,long inventory){
        String clip=inventory==375052468L?NativeGuardianAimMotion.GOLDEN_MARKSMAN_CLIP:
                inventory==375052469L?NativeGuardianAimMotion.GOLDEN_DEADSHOT_CLIP:null;
        var aim=dynamicAim==null||clip==null?null:dynamicAim.get(clip);
        return aim==null?null:aim.currentInput(player);
    }
    public static Map<String,Object> dynamicAimSnapshot(Player player){
        if(NativeFistsStandingMotion.ownsLocomotion(player)&&dynamicAim!=null){
            var routes=new java.util.ArrayList<Map<String,Object>>();
            for(var aim:dynamicAim.values()){
                var sample=aim.snapshot(player);
                if(Boolean.TRUE.equals(sample.get("actual_cast_matches_history")))routes.add(sample);
            }
            return Map.of("input_observed",!routes.isEmpty(),"routes",java.util.List.copyOf(routes));
        }
        var active=NativeRoamingSuperClient.state(player);
        if(active!=null&&active.inventoryHash()==2274196886L)return NativeWarlockSuperMotion.aimSnapshot(player);
        String clip=active==null?null:active.inventoryHash()==2747500761L?NativeGuardianAimMotion.CLIP
            :active.inventoryHash()==2747500760L?NativeGuardianAimMotion.MAUL_CLIP
            :active.inventoryHash()==375052468L?NativeGuardianAimMotion.GOLDEN_MARKSMAN_CLIP
            :active.inventoryHash()==375052469L?NativeGuardianAimMotion.GOLDEN_DEADSHOT_CLIP:null;
        var aim=dynamicAim==null||clip==null?null:dynamicAim.get(clip);
        return aim==null?Map.of("input_observed",false):aim.snapshot(player);
    }
    /** Only the constant-primary/animated-layer route uses this source clock.
     * Locomotion retains its accepted MC distance phase. Skin/armor/prop use
     * GroundPose's same per-player/partial cache, never independent clocks. */
    static StandingSample standingSample(Player player,String clip,double now){
        if(!clip.startsWith("super_layered/solar_")){leaveStanding(player);return null;}
        var driver=drivers.get(clip);var active=NativeRoamingSuperClient.state(player);
        if(driver==null||active==null||active.inventoryHash()!=driver.inventory()){
            leaveStanding(player);return null;
        }
        var state=STANDING.get(player);
        if(state==null||state.level!=player.level()||state.cast!=active.castId()||!state.clip.equals(clip)){
            state=new Standing(player,active.castId(),clip);STANDING.put(player,state);
        }
        if(Double.isNaN(state.last)||now>state.last){
            float dt=Double.isNaN(state.last)?0:(float)((now-state.last)/20);
            // The primary activity's recovered engine1 progression is already
            // composed in the exported source samples. This independent
            // mode1 loop has no parameter query of its own.
            state.parameters.begin(dt,Map.of(),Map.of(),Map.of());state.clock.begin();
            state.time=20*state.clock.sample(clip,driver.clock(),driver.duration(),dt,state.parameters,clip);
            state.last=now;
        }
        if(driver.segments().isEmpty())return new StandingSample(clip,state.time);
        for(var segment:driver.segments())if(state.time>=segment.start()&&state.time<segment.end())
            return new StandingSample(segment.clip(),state.time-segment.start());
        // The original mode1 modulo domain is [0,duration); this only
        // protects the final floating point tick conversion at its endpoint.
        var segment=driver.segments().getLast();
        return new StandingSample(segment.clip(),Math.clamp(state.time-segment.start(),0,segment.end()-segment.start()));
    }
    static void leaveStanding(Player player){STANDING.remove(player);}
    /** Actual Golden paid identity, including only its accepted short188 exit.
     * This does not create or extend a roaming-super state. */
    public static com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenHeldSource.GoldenPresentation goldenPresentation(Player player,float partial){
        var active=NativeRoamingSuperClient.state(player);
        if(active!=null)return (active.inventoryHash()==375052468L||active.inventoryHash()==375052469L)&&active.consumesWeapons()
            ?new com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenHeldSource.GoldenPresentation(active.inventoryHash(),active.castId()):null;
        if(!(player instanceof net.minecraft.client.player.AbstractClientPlayer owner))return null;
        if(!Float.isFinite(partial))partial=Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        return com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenHeldSource.tailPresentation(owner,partial);
    }
    static String context(Player player) {
        if(NativeFistsStandingMotion.ownsLocomotion(player))return "fists_of_havoc";
        var state=NativeRoamingSuperClient.state(player);long inventory;
        if(state==null){var tail=goldenPresentation(player,Float.NaN);if(tail==null)return null;inventory=tail.inventoryHash();}
        else inventory=state.inventoryHash();
        String key=switch((int)inventory) {
            case (int)2747500761L -> "hammer_of_sol";
            case (int)2747500760L -> "burning_maul";
            case 375052468 -> "golden_marksman";
            case 375052469 -> "golden_deadshot";
            case (int)2274196886L -> "daybreak";
            // MC movement between paid actions. Use the Guardian's body bank
            // independently of the item under the super in the hotbar.
            case (int)2722573682L -> "spectral_blades";
            case (int)4260353952L -> "sentinel_shield";
            case (int)3683904166L -> "winters_wrath";
            case 2021620139 -> "glacial_quake";
            default -> null;
        };
        return key!=null&&NativeGuardianGroundAssets.get(key)!=null?key:null;
    }
    static GuardianMotionClips.Clip fitHands(Player player,GuardianMotionClips.Clip pose){
        return fitHands(player,pose,Float.NaN);
    }
    static GuardianMotionClips.Clip fitHands(Player player,GuardianMotionClips.Clip pose,float partial){
        return fitHands(player,pose,partial,true,true);
    }
    private static GuardianMotionClips.Clip fitHands(Player player,GuardianMotionClips.Clip pose,float partial,boolean applyAim){
        return fitHands(player,pose,partial,applyAim,false);
    }
    private static GuardianMotionClips.Clip fitHands(Player player,GuardianMotionClips.Clip pose,float partial,boolean applyAim,boolean rememberBase){
        var state=NativeRoamingSuperClient.state(player);var presentation=goldenPresentation(player,partial);
        if(presentation!=null)partial=NativeGuardianViewInput.partial(partial);
        if(presentation==null)GOLDEN_SOURCES.remove(player);
        if(state==null&&presentation==null||state!=null&&!heldBodyOwner(state.inventoryHash())&&state.inventoryHash()!=2274196886L)return pose;
        if(applyAim)pose=NativeHunterGoldenMotion.aim(player,pose,partial);
        var afterAds=pose;
        var values=GuardianPoseComposition.snapshot(pose,0);
        var right=com.atlanticpho.destiny2mod.client.render.NativeGuardianHandGeometry.palmPixels(player,false);
        var left=com.atlanticpho.destiny2mod.client.render.NativeGuardianHandGeometry.palmPixels(player,true);
        boolean golden=goldenContinuousSkin(player);
        if(golden){
            var grip=com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenSourceGrip.currentThirdPersonInLocator(player,
                partial);
            if(!NativeSuperWristConstraint.fitGoldenContinuous(values,right,left,grip))return pose;
            var mc=Minecraft.getInstance();boolean local=player==mc.player;
            boolean localBack=local&&mc.options.getCameraType()==net.minecraft.client.CameraType.THIRD_PERSON_BACK;
            if(state!=null&&state.consumesWeapons()&&(!local||localBack)
                &&com.atlanticpho.destiny2mod.client.NativeHunterGoldenAim.aiming(player)){
                var surface=com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenSourceGrip.currentThirdPersonSurfaceInLocator(player,partial);
                // Local BACK uses its actual viewport: expose the original
                // muzzle/front barrel while allowing stock/hand occlusion.
                // Remote owners have no screen constraint from this viewer.
                var sample=localBack?com.atlanticpho.destiny2mod.combat.NativeHunterGoldenCameraProfile.adapt(
                    com.atlanticpho.destiny2mod.combat.NativeThirdPersonCameraProfile.sample(NativeGuardianViewInput.pitch(player,partial)),
                    state.inventoryHash(),true,player.getEyeHeight()):null;
                var clearance=localBack?NativeHunterGoldenPoseClearance.solve(values,surface,
                    NativeHunterGoldenPoseClearance.cameraPixels(sample,player.getEyeHeight(),player.isCrouching()),sample,
                    com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.currentWorldProjection().orElse(null))
                    :NativeHunterGoldenPoseClearance.solvePhysical(values,surface);
                if(clearance!=null){
                    boolean applied=clearance.solved()&&NativeSuperWristConstraint.translateGoldenContact(values,right,left,clearance.deltaPixels(),clearance.shoulderShift());
                    values.put("weapon.mc_golden_head_clearance",new float[]{clearance.physicalPixels(),clearance.beforeVisible(),applied?clearance.afterVisible():clearance.beforeVisible()});
                    values.put("weapon.mc_golden_head_clearance_vertices",new float[]{clearance.vertices(),applied?1:0,localBack?1:0});
                }
            }
        }else if(!NativeSuperWristConstraint.fit(values,right,left))return pose;
        var fitted=GuardianPoseComposition.frozen(values);
        if(rememberBase&&presentation!=null){
            var sources=GOLDEN_SOURCES.get(player);
            if(sources==null||sources.level!=player.level()||sources.cast!=presentation.castId()){
                sources=new GoldenSources(player.level(),presentation.castId());GOLDEN_SOURCES.put(player,sources);
            }
            sources.remember(player.level().getGameTime(),posePartial(partial),fitted,afterAds);
        }
        return fitted;
    }
    private static float posePartial(float partial){return SourceSwordPoseCache.partial(Float.isFinite(partial)?partial:
        Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));}
    static boolean goldenContinuousSkin(Player player){
        return goldenPresentation(player,Float.NaN)!=null
            &&com.atlanticpho.destiny2mod.client.render.armor.ArmorPlayerLayer.art(player,
                com.atlanticpho.destiny2mod.client.render.armor.ArmorPlayerLayer.visibleStack(player,
                    com.atlanticpho.destiny2mod.armor.ArmorSlot.GAUNTLET))==null;
    }
    static GuardianMotionClips.Clip upperBody(Player player,GuardianMotionClips.Clip base,
            GuardianMotionClips.Clip action,float time,float weight){
        return upperBody(player,base,action,time,weight,Float.NaN);
    }
    static GuardianMotionClips.Clip upperBody(Player player,GuardianMotionClips.Clip base,
            GuardianMotionClips.Clip action,float time,float weight,float partial){
        var presentation=goldenPresentation(player,partial);
        var sources=GOLDEN_SOURCES.get(player);
        var source=presentation!=null&&sources!=null&&sources.level==player.level()&&sources.cast==presentation.castId()
            ?sources.source(player.level().getGameTime(),posePartial(partial),base):base;
        var pose=presentation==null?null:NativeHunterGoldenMotion.actionDelta(source,action,time,weight);
        boolean goldenDelta=pose!=null;
        if(pose==null)pose=GuardianPoseComposition.upperBody(base,action,time,weight);
        // Only the action's own admitted source wrists may constrain its arms.
        // A legacy upper cast must never be pulled back to the walking grip.
        // The current Golden base already contains its ADS layer. Additive
        // action composition retains it, so only fit the completed wrists here.
        return action.tracks().containsKey("weapon.wrist_source_contract")?fitHands(player,pose,partial,!goldenDelta):pose;
    }
    /** One completed Maul action for skin, armor and prop. The source pair may
     * slide or release: this fits the current wrists, never two fixed grips.
     * Preserve the original sample time for prop visibility and source FX. */
    public static com.atlanticpho.destiny2mod.client.GuardianActionClient.MotionFrame fullBody(Player player,
            com.atlanticpho.destiny2mod.client.GuardianActionClient.MotionFrame frame){
        return fullBody(player,frame,0);
    }
    public static com.atlanticpho.destiny2mod.client.GuardianActionClient.MotionFrame fullBody(Player player,
            com.atlanticpho.destiny2mod.client.GuardianActionClient.MotionFrame frame,float partial){
        frame=NativeArcStaffAttackMotion.fullBody(player,frame,partial);
        frame=NativeThundercrashMotion.fullBody(player,frame,partial);
        if(frame.definition().action()==33||frame.definition().action()==36||frame.definition().action()==37){
            var discharge=NativeStormtranceDischarge.frame(player,partial);
            return discharge==null?frame:discharge;
        }
        if(NativeWarlockSuperMotion.completedAction(frame.definition().action()))return NativeWarlockSuperMotion.fullBody(player,frame);
        if(NativeBladeBarrageMotion.owns(frame.definition().clip()))return NativeBladeBarrageMotion.complete(player,frame);
        if(!frame.sample().active()||!MAUL_ACTIONS.contains(frame.definition().clip())
            ||!frame.clip().tracks().containsKey("weapon.wrist_source_contract"))return frame;
        var sample=frame.sample();var cached=ACTIONS.get(player);
        if(cached!=null&&cached.level()==player.level()&&cached.source()==frame.clip()
            &&cached.time()==sample.time()&&cached.weight()==sample.weight())return cached.frame();
        var connected=com.atlanticpho.destiny2mod.client.mobility.EmotePose.sample(frame.clip(),sample.time(),1);
        var body=completeHands(player,connected);
        // These owned clips have no authored entry/exit fade. STOP's existing
        // skin-only fade follows the fitted body; STOP no longer owns a prop.
        if(sample.weight()<1)body=com.atlanticpho.destiny2mod.client.mobility.EmotePose.sample(body,0,sample.weight());
        var result=new com.atlanticpho.destiny2mod.client.GuardianActionClient.MotionFrame(frame.definition(),body,
            new GuardianActionPlayback.Sample(sample.time(),1,true));
        ACTIONS.put(player,new ActionPose(player.level(),frame.clip(),sample.time(),sample.weight(),result));
        return result;
    }
    /** MC proportion adaptation of the final source wrists, shared by owned
     * full-body poses. It must run after source mixing, never per request. */
    static GuardianMotionClips.Clip completeHands(Player player,GuardianMotionClips.Clip connected){
        var values=GuardianPoseComposition.snapshot(connected,0);
        return NativeSuperWristConstraint.fit(values,
            com.atlanticpho.destiny2mod.client.render.NativeGuardianHandGeometry.palmPixels(player,false),
            com.atlanticpho.destiny2mod.client.render.NativeGuardianHandGeometry.palmPixels(player,true))?GuardianPoseComposition.frozen(values):connected;
    }
    public static com.atlanticpho.destiny2mod.client.mobility.EmoteClient.Sample fullBodyPresentation(Player player,float partial){
        if(!com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled())return null;
        var consecration=ConsecrationMotion.sample(player,partial);
        if(consecration!=null)return consecration;
        var aspect=com.atlanticpho.destiny2mod.client.render.ArcAspectView.sample(player,partial);
        if(aspect!=null)return aspect;
        // Component 3609's last action binding (31670+7008 -> 31698 W3).
        // The model end follows the same MC lifetime as its Fists counterpart.
        long end=NativeRoamingSuperClient.quakeEndStart(player);
        if(end>=0&&com.atlanticpho.destiny2mod.client.GuardianActionClient.motion(player)==null){
            float age=player.level().getGameTime()-end+partial;
            var clip=GuardianMotionClips.get("stasis/80a8ab8d");
            if(clip!=null&&age>=0&&age<clip.length())
                return new com.atlanticpho.destiny2mod.client.mobility.EmoteClient.Sample(clip,age,1);
        }
        var quake=NativeRoamingSuperClient.state(player);
        if(quake!=null&&(quake.inventoryHash()==2021620139L||quake.inventoryHash()==3683904166L)){
            // 393B8 firing components 3196B+11968 and 3197F+12576
            // select 2FF9C rows 341/342 -> 2FF98 rows 1750/1751.
            // Quake uses 38EC7 Work18 with the MC contact/air selector.
            var name=switch(quake.action()){
                case QUAKE_STRIKE,QUAKE_AIR_STRIKE -> "stasis/80a8ab8e";
                case WRATH_FIRE -> "stasis/80a8ab55";
                case WRATH_SHATTER -> "stasis/80a8ab57";
                case QUAKE_SLAM -> "stasis/80a8ab8c";
                case QUAKE_AIR_SLAM -> "stasis/80a8ab91";
                default -> null;
            };
            if(name!=null){
                float age=Math.max(0,player.level().getGameTime()-quake.actionStart()+partial);
                var clip=GuardianMotionClips.get(name);
                // 31693 G1 = W2 then W3. 31696 G1 = W3 then G2/W4.
                // MC completion uses the prepared clip length. The next attack supersedes both.
                if(clip!=null&&age>=clip.length()&&switch(quake.action()){
                    case QUAKE_STRIKE,QUAKE_AIR_STRIKE -> true;
                    default -> false;
                }){
                    age-=clip.length();
                    clip=GuardianMotionClips.get("stasis/80a8ab8f");
                }
                if(clip!=null&&age<clip.length())
                    return new com.atlanticpho.destiny2mod.client.mobility.EmoteClient.Sample(clip,age,1);
            }
        }
        var roaming=NativeVoidRoamingMotion.presentation(player,partial);if(roaming!=null)return roaming;
        var thundercrash=NativeThundercrashMotion.presentation(player,partial);if(thundercrash!=null)return thundercrash;
        var chaos=NativeChaosReachMotion.presentation(player,partial);if(chaos!=null)return chaos;
        var discharge=NativeStormtranceDischarge.frame(player,partial);
        if(discharge!=null)return new com.atlanticpho.destiny2mod.client.mobility.EmoteClient.Sample(discharge.clip(),discharge.sample().time(),discharge.sample().weight());
        var staff=NativeArcStaffAttackMotion.presentation(player,partial);if(staff!=null)return staff;
        var fists=NativeFistsStandingMotion.presentation(player,partial);if(fists!=null)return fists;
        var warlock=NativeWarlockSuperMotion.presentation(player,partial);if(warlock!=null)return warlock;
        var motion=com.atlanticpho.destiny2mod.client.GuardianActionClient.motion(player);
        if(motion==null)return null;
        boolean blade=NativeBladeBarrageMotion.owns(motion.definition().clip());
        // A complete imported full-body clip owns the same exact hinges for
        // skin, armor and sockets. Dispatch by its data contract, not a list
        // of super names: ordinary shoulder charges use this path as well.
        boolean exactBody=!motion.definition().upperBodyOnly()&&motion.clip()!=null&&motion.clip().exactBody();
        if(!blade&&!MAUL_ACTIONS.contains(motion.definition().clip())&&!exactBody)return null;
        var frame=com.atlanticpho.destiny2mod.client.GuardianActionClient.motionFrame(player,partial);
        // Blade's completed frame supplies pelvis/chest and knee hinges too.
        // Returning only its main rotations left skin/armor using straight
        // torso and legs while the sibling pivots followed the bent pose.
        return frame!=null&&frame.sample().active()&&(exactBody||frame.clip().tracks().containsKey(
                blade?"weapon.blade_current_body_contract":"weapon.wrist_source_contract"))
            ?new com.atlanticpho.destiny2mod.client.mobility.EmoteClient.Sample(frame.clip(),frame.sample().time(),frame.sample().weight()):null;
    }
    private NativeGuardianSuperMotion(){}
}
