package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.ability.NativeDaybreakActions;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.ability.FistsRules;
import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.animation.*;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine;
import com.atlanticpho.destiny2mod.client.bedrock.*;
import com.atlanticpho.destiny2mod.client.compat.IrisShadowPass;
import com.atlanticpho.destiny2mod.client.event.FirstPersonRenderGunEvent;
import com.atlanticpho.destiny2mod.client.input.WeaponChargeInput;
import com.atlanticpho.destiny2mod.client.input.SourceSwordInput;
import com.atlanticpho.destiny2mod.client.render.*;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.*;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.core.util.Vec3f;
import java.lang.reflect.Field;
import java.nio.file.*;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.client.*;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Bounded auxiliary segment of the sole Guardian feedback batch. No events,
 * flags, game launch, pose sampler calls, synthetic shot, cast or hit setter.
 * Probes are test-only mixins around actual render consumers. Logical evidence
 * and six screenshots remain separate from visual acceptance. */
public final class GuardianMotionFeedbackSegment {
    private static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
    private static final JsonArray CASES=new JsonArray(),SHOTS=new JsonArray();
    private static final List<String> FAILURES=new ArrayList<>();
    private static final Map<String,Field> FIELDS=new HashMap<>();
    private static final Map<String,JsonObject> COMPLETED=new LinkedHashMap<>();
    private static final Map<String,Float> MODEL_UNITS=new HashMap<>();
    private static final Map<String,Boolean> SKIN_PROBE_HEALTH=new LinkedHashMap<>();
    private static final Map<String,String> SKIN_PROBE_ERRORS=new LinkedHashMap<>();
    private static final Map<String,String> PRAXIC_CLIPS=Map.of(
        "ready","80A8B315","light_1","80A8B393","light_2","80A8B395","light_3","80A8B39B",
        "heavy","80A8B3C6","guard_enter","80A8A90D","guard_hold","80A8B290","guard_exit","80A8A919");
    private static final String[] PRAXIC_ATTACKS={"light_1","light_2","light_3","heavy"};
    private static final class SwordEvidence {
        final String expectedClip;final Set<Long> serverTicks=new TreeSet<>(),clientTicks=new TreeSet<>(),skinTicks=new TreeSet<>(),propTicks=new TreeSet<>();
        final Set<Long> mountTicks=new TreeSet<>(),gpuDrawTicks=new TreeSet<>(),streamTicks=new TreeSet<>(),streamFlushTicks=new TreeSet<>();
        final Set<String> skinBones=new TreeSet<>();final JsonArray frames=new JsonArray(),meshFrames=new JsonArray();
        final Map<String,Long> meshRoutes=new LinkedHashMap<>();
        long requestedTick=-1,acceptedStart=-1,lastRecordedTick=-1,streamVertices,flushedStreamVertices;
        String requestKind="";double acceptedDuration;float minimumSourceTime=Float.POSITIVE_INFINITY,maximumSourceTime=Float.NEGATIVE_INFINITY;
        SwordEvidence(String clip){expectedClip=clip;}
    }
    private record SwordMount(long frame,long tick,ItemStack stack,Player owner,String key,boolean applied,boolean finite) {}
    private static final class MeshStamp {
        final SwordMount mount;final String bone;final int expectedVertices;
        MeshStamp(SwordMount mount,String bone,int count){this.mount=mount;this.bone=bone;expectedVertices=count;}
    }
    private static final class StreamStamp {
        final MeshStamp mesh;final Object source,consumer,type;final boolean body;int vertices;boolean flushed;
        StreamStamp(MeshStamp mesh,Object source,Object consumer,Object type,boolean body){
            this.mesh=mesh;this.source=source;this.consumer=consumer;this.type=type;this.body=body;
        }
    }
    /** Test-only marker merged into the three existing animation consumers.
     * Checking class metadata does not construct an animation or sample a pose. */
    public interface NativeSkinProbeInstalled {}
    public interface WarlockBodyProbeInstalled {}
    public interface NativeSwordProbeInstalled {}
    public interface NativeMeshProbeInstalled {}
    private static boolean nativeSwordProbeInstalled,nativeMeshProbeInstalled;
    private static Class<?> heldCaptureType;
    private static final class DaybreakTrial {
        final int ordinal;final String purpose;final long requested,requestServerTick;
        long parent,paidStart,initialUntil,until,initialInstance,initialStart=-1,readyIdentity,readyStart=-1,putIdentity,putStart=-1;
        long lastFireStart=-1;
        int initialAction,initialDuration,readyDuration,putDuration,ammoBefore=-1,ammoPeak=-1,ammoSpent;
        long cancel=-1,clean=-1,interrupt=-1,stageRetired=-1,hardInput=-1;String interruptKind="",hardReason="";
        boolean readyNatural,earlyCancel,newAction,interrupted,gunProof,gunReload,chargeSeen,respawned;
        long replacementIdentity;int replacementAction;
        long inputClientTick=-1,inputLastObservedServerTick=-1,clientPutIdentity,clientPutStart=-1,clientStageRetired=-1,clientReads;
        int inputClientActorTick=-1;String inputDispatchPhase="";
        long naturalActionEndTick=-1,naturalActionEndIdentity,naturalStopIdentity,naturalStopStart=-1,naturalStopPublished=-1,naturalStopReceived=-1;
        float putActionEndSourceTick=-1;
        long identityBeforeStop,identityAfterStop;int actionBeforeStop=-1,actionAfterStop=-1;
        int clientPutDuration;String inputClientDomain="",inputServerDomain="",clientPutDomain="",serverPutDomain="";
        boolean clientRetiredBeforeDeadline,serverRetiredBeforeDeadline,clientStageClearedAfterInput,serverStageClearedAfterInput,inputWindowMissed;
        long naturalClientRetired=-1,naturalServerRetired=-1;String interruptionCoverage="not_requested";
        final JsonArray actualClientStageReads=new JsonArray(),actualServerStageChanges=new JsonArray();final Set<String> serverStageChangesSeen=new HashSet<>();
        final Set<Long> fires=new LinkedHashSet<>(),releases=new LinkedHashSet<>();
        final Set<Integer> projectiles=new LinkedHashSet<>();final Set<String> eventsSeen=new HashSet<>();final JsonArray events=new JsonArray();
        DaybreakTrial(int n,String purpose,long requested,long server){ordinal=n;this.purpose=purpose;this.requested=requested;requestServerTick=server;}
    }
    /** Test-only key edges, paced by actual player ticks after the server's
     * previous paid FIRE cooldown. World-time jumps cannot erase the press. */
    static final class DaybreakFireInputWindow {
        private int began=Integer.MIN_VALUE,attempts;
        boolean down(int playerTick,long serverTick,long previousFireStart,int cooldown,boolean paidParent,boolean accepted){
            if(accepted||!paidParent||previousFireStart<0||serverTick<previousFireStart+cooldown){began=Integer.MIN_VALUE;return false;}
            // Two real key-down ticks, then two real key-up ticks before a
            // retry. Only observed authority advances the driver to GLIDE.
            if(began==Integer.MIN_VALUE||playerTick-began>=4){began=playerTick;attempts++;}
            return playerTick-began<2;
        }
        int attempts(){return attempts;}
    }
    private static final class Run {
        final int index;final GuardianMotionFeedbackFixture.Spec spec;final long began;
        final JsonArray frames=new JsonArray(),server=new JsonArray(),inputs=new JsonArray(),fpFrames=new JsonArray();
        final List<String> failures=new ArrayList<>();final Set<String> clips=new TreeSet<>(),fpActions=new TreeSet<>();
        final List<java.util.concurrent.CompletableFuture<Throwable>> screenshotWrites=new ArrayList<>();
        final Map<String,Integer> hunterArmRegularRows=new HashMap<>(),hunterArmTailRows=new HashMap<>();
        final Map<String,Long> hunterArmLastFrame=new HashMap<>();
        final Map<Boolean,JsonObject> hunterArmCameraLatest=new HashMap<>();
        int hunterArmCameraRows;
        final JsonArray hunterGpuDrawSamples=new JsonArray();
        final Map<String,float[]> fpMin=new HashMap<>(),fpMax=new HashMap<>();
        final float[] legMin={Float.POSITIVE_INFINITY,Float.POSITIVE_INFINITY},legMax={Float.NEGATIVE_INFINITY,Float.NEGATIVE_INFINITY};
        long hunterAudioParent;int hunterActivationEvents,hunterHoldEvents,hunterShotEvents,hunterExitEvents,hunterBladeEvents;
        final JsonArray hunterAudioStates=new JsonArray();final Set<String> hunterAudioEventsSeen=new HashSet<>();
        final Set<Long> hunterAudioShotCasts=new HashSet<>();boolean hunterOwnedAudioCast;
        long hunterLastShotRequestTick=-1,hunterLastShotRequestServerTick=-1,hunterLastAcceptedShotStart=-1;
        final IdentityHashMap<net.minecraft.client.model.geom.ModelPart,JsonObject> hunterTPTrack=new IdentityHashMap<>();
        final Map<String,JsonObject> hunterTPLatest=new LinkedHashMap<>();
        final Map<String,Integer> hunterTPSampleCount=new HashMap<>(),hunterTPSkinDrawCount=new HashMap<>();
        final JsonArray hunterTPHandDrawRows=new JsonArray(),hunterTPResetRows=new JsonArray();
        final Set<String> hunterTPCoverage=new LinkedHashSet<>();final Set<Long> hunterTPResetFrames=new HashSet<>();
        int hunterTPTrackReturns;boolean hunterTPGpuRequested;long hunterTPGpuRequestFrame=-1;
        final Map<String,JsonObject> hunterTPPalmLatest=new LinkedHashMap<>(),hunterTPGaitLatest=new LinkedHashMap<>();
        final JsonArray hunterTPPalmRows=new JsonArray(),hunterTPGaitRows=new JsonArray();
        final Map<String,JsonObject> hunterFPTwoSegmentLatest=new LinkedHashMap<>();final JsonArray hunterFPTwoSegmentRows=new JsonArray();
        final Set<String> hunterFPTwoSegmentCoverage=new LinkedHashSet<>(),hunterFPTwoSegmentOptionalCoverage=new LinkedHashSet<>();
        final IdentityHashMap<net.minecraft.client.model.geom.ModelPart,JsonObject> hunterBladeTPTrack=new IdentityHashMap<>();
        final Map<String,JsonObject> hunterBladeTPLatest=new LinkedHashMap<>();
        final JsonArray hunterBladeTPRows=new JsonArray(),hunterBladeTPResetRows=new JsonArray();
        final Set<String> hunterBladeTPCoverage=new LinkedHashSet<>();final Set<Long> hunterBladeTPResetFrames=new HashSet<>();
        GuardianActionClient.MotionFrame hunterBladeConsumed;long hunterBladeConsumedFrame=-1,hunterBladeObservedIdentity;
        float hunterBladeConsumedPartial;int hunterBladeTPTrackReturns;
        int hunterShotRequests,hunterActionFrames,hunterFPDraws,hunterTPDraws,hunterBladeAimTarget=-1;long hunterLastDrawFrame=-1,hunterCast;boolean hunterAirSeen,hunterBladeFirstDraw,hunterBladeFinal,hunterFpTail;final JsonArray hunterSourceDraws=new JsonArray(),hunterPresentationStates=new JsonArray();final Set<String> hunterSourcePhases=new HashSet<>(),hunterPresentationPhases=new HashSet<>();
        long wbRequest=-1,wbIdentity,wbStart=-1,wbExit=-1,wbCancel=-1,wbFinished=-1,wbLastServer=-1,wbConsumedFrame=-1,wbLastFrame=-1,wbPhotoFrame=-1;
        long sixSongPrimary=-1,sixSongSecondary=-1;
        long sixGoldenReadyEnd=-1,sixGoldenFirstShotStart=-1;
        long sixGoldenSecondShotStart=-1,sixGoldenSecondShotIdentity;
        int sixGoldenSecondShotDuration;
        final Set<Long> sixGoldenDeliveredShots=new LinkedHashSet<>();
        int sixGoldenCrouchFireFrames,sixGoldenMovingFireFrames;
        final JsonArray sixGoldenMotionJoins=new JsonArray();
        int wbJumpActor=-1,wbCameraFrames;boolean wbRequestAir,wbFirstAuthorityObservedGrounded,wbPhoto,wbHandoff,wbSongGunCoexists;
        float wbElapsed;double wbClockError,wbArmorError;GuardianMotionClips.Clip wbClip;JsonObject wbLatestPose;
        final Set<Long> wbFrames=new HashSet<>(),wbArmorFrames=new HashSet<>();final Set<Float> wbTimes=new HashSet<>();
        final JsonArray wbServer=new JsonArray(),wbRender=new JsonArray(),wbProps=new JsonArray(),wbLifecycle=new JsonArray();
        final JsonObject wbPhases=new JsonObject();final Set<String> wbCoverage=new LinkedHashSet<>();
        JsonObject wbLatestProp;boolean wbParentHeld,wbFieldGunCoexists,wbPostEntryPropHeld,wbRequestServerGrounded,wbRequestClientGrounded;
        long wbLifecycleLast=-1;
        long ready=-1,lastServer=-1,lastBody=-1,lastRecord=-1,jump=-1,superRequest=-1,roaming=-1,lastFp=-1,lastPropDraw=-1;
        boolean secondJump,reloadRequested,shotReleased,serverAir,paid,realHit;
        int fpSamples,sprintSamples,bodySamples,nativeGroundFrames,nativeAirFrames,mountFrames,bowFrames,chargedFrames,nockFrames;
        int groundSuperFrames,airSuperFrames,propSubmissions,gripSamples,supportSamples;
        int groundWristSamples,airWristSamples;long wristCheckedFrame=-1,skinPoseFrame=-1;
        // Test-only source-event and screenshot targets; never mutate a cast or pose.
        long hunterBodyFrame=-1,hunterBladeFirstIdentity,hunterGoldenAmmoRead=-1,hunterFinalShotIdentity,hunterFinalShotStart=-1;
        int hunterInitialSuperAmmo=-1,hunterLastSuperAmmo=-1;boolean hunterZeroAmmo,hunterFinalFpTail,hunterNaturalAmmoExit;
        final Set<Long> hunterActualGoldenShots=new LinkedHashSet<>();final JsonArray hunterActualGoldenAmmo=new JsonArray();
        NativeSkillMeshRenderer.SolarWristDraw solarWrist;
        final IdentityHashMap<GuardianMotionClips.Clip,Set<String>> actualSkinPoses=new IdentityHashMap<>();
        final IdentityHashMap<GuardianMotionClips.Clip,Set<Float>> actualSkinPoseTimes=new IdentityHashMap<>();
        final Map<String,Integer> wristObservationRoutes=new LinkedHashMap<>();
        Matrix4f solarMeshToLocator;double sourceMatrixError,sourceMetricError,rightWristError,leftWristError;
        double rightPalmError,leftPalmError;int palmContractFrames;
        Vector3f solarModelGrip,solarModelSupport;
        int solarModelContactSamples;double solarGripPalmDistance,solarSupportPalmDistance;
        final Set<Integer> bowObjectStates=new HashSet<>();
        final Set<String> renderedMainArms=new TreeSet<>();
        final Set<String> actualGunIds=new TreeSet<>();
        final Set<Long> groundSkinTicks=new HashSet<>(),airSkinTicks=new HashSet<>();
        final Set<Long> gaitSkinTicks=new HashSet<>();
        final Set<String> sourceSkinBones=new TreeSet<>();
        final JsonArray skinConsumers=new JsonArray();
        long lastSkinRecord=-1;
        final DaybreakFireInputWindow daybreakThirdFireInput=new DaybreakFireInputWindow();
        int bowControlSamples;double bowControlError;
        double fpRange,phaseCycles,phase=-1,phaseDistance,modelScale,effectiveModelUnits,gripError,supportError,groundSupportError,airSupportError;
        JsonObject worstSupportFrame;
        int legacyScaleFrames;Vector3f legacyDisplayScale;
        int serverSprintSamples;double sprintServerStart=-1,sprintServerEnd;
        GuardianMotionFeedbackFixture.Snapshot ordinaryGunBaseline;
        long cancelRequest=-1,recovered=-1,lastMobilityServer=-1,ordinaryAimRequest=-1,superOwnershipObservedAt=-1;
        int ordinaryModifierSamples,ordinaryAimSamples,superOwnershipSamples,superSprintSamples,superInputSamples;
        int restoredModifierSamples,restoredAimSamples,restoredSprintSamples,superGroundBodyFrames,superAirBodyFrames;
        double superSprintTravel,restoredSprintTravel;long lastSuperTravelTick=-1,lastRestoreTravelTick=-1;
        double lastSuperDistance,lastRestoreDistance;
        final JsonArray mobilityFrames=new JsonArray();final Set<String> superSourceClips=new TreeSet<>();
        final JsonArray physicsFrames=new JsonArray();
        long physicsIdentity,physicsFlight,physicsFlightStart=-1;int physicsFlightDuration;
        int physicsServerSteps,physicsClientSteps,physicsWrites,physicsCaptureMatches;
        int physicsLastServerStep,physicsContactSamples;long physicsContactTick=-1;
        boolean physicsGround,physicsClientGround,physicsNatural,physicsLanded,physicsCancelled,physicsFlightRetired;
        double physicsFormulaError;
        boolean superPrimaryRequested,superSecondaryRequested;
        long geometryCast,geometryRoam=-1,geometryLightRequest=-1,geometryHeavyRequest=-1,geometryLightAccepted=-1,geometryHeavyAccepted=-1;
        long geometryLightDone=-1,geometryHeavyDone=-1,geometryRelease=-1,geometryPauseFrame=-1,geometryPauseTick=-1;
        long geometryLightServerStart=-1,geometryHeavyServerStart=-1,geometryHeavyIdentity,geometryPreviousMotionTick=-1;
        int geometryLightServerDuration,geometryHeavyServerDuration;double geometryPreviousMotionX,geometryPreviousMotionZ,geometryGroundPositionTravel;
        boolean geometryInitialBurst,geometryPaused,geometryLongFrame;String geometryStage="prepare";
        long geometryPauseElapsedNanos,geometryProbeSequence=-1;int geometryIdle,geometryMoving,geometryGpuFrames,geometryLongGpuFrames,geometryPrepareFrames,geometryTFFrames,geometryRibbonFrames;
        double geometryMaximumFrameDt,geometryMaximumDispatchDt,geometryIntegratedError,geometryBoundOverrun;
        final Set<Integer> geometryServerActions=new TreeSet<>(),geometryClientActions=new TreeSet<>(),geometryHeldActions=new TreeSet<>();
        final Set<String> geometrySeen=new HashSet<>(),geometryHeldMaterials=new TreeSet<>();
        final Map<Long,Double> geometryNativeBounds=new HashMap<>(),geometryActualEdges=new HashMap<>();
        final JsonArray geometryEvidence=new JsonArray();

        final List<DaybreakTrial> daybreakTrials=new ArrayList<>();DaybreakTrial daybreakTrial;
        String daybreakPhase="prepare";long daybreakPhaseAt=-1,daybreakPreparedAt=-1,daybreakLastServer=-1,daybreakFinish=-1;
        int daybreakStep,daybreakCycle,daybreakPreparation=-1,daybreakGunPreviousAmmo=-1;
        boolean daybreakDone,daybreakPreparationRequested,daybreakRespawnRequested;
        int daybreakJumpIssuedActorTick=-1;String daybreakJumpIssuedPhase="";
        long daybreakFlight,daybreakFlightStart=-1;int daybreakFlightDuration;
        boolean daybreakGlideThenFire,daybreakFireThenGlide,daybreakGroundFire;
        final JsonArray daybreakSnapshots=new JsonArray(),daybreakRender=new JsonArray();
        final Map<Integer,Set<Long>> daybreakShared=new LinkedHashMap<>();final Map<Long,Integer> daybreakSubmitted=new LinkedHashMap<>();
        final Set<Long> daybreakArmor=new HashSet<>(),daybreakSharedInstances=new HashSet<>();double daybreakArmorError;long daybreakRenderTick=-1;
        int maulHeavyTailClean;boolean maulHeavyRetired;final JsonArray maulHeavyTail=new JsonArray(),maulHeavyImpact=new JsonArray();
        boolean maulHeavyContact,maulHeavyRaster;long maulHeavyImpactTick=-1;
        final Map<String,Set<Long>> maulHeavyCpuDrawFrames=new TreeMap<>();
        JsonObject maulHeavyCpuLastDraw,maulHeavyCpuImpactJoin;
        long maulCastStart=-1,maulCastClientSeen=-1,maulCastDone=-1;int maulCastDuration,maulCastTailClean;
        boolean maulCastFullChargeGround,maulCastServerPaid119,maulCastRetired,maulCastPhotoRequested,maulCastCleanupRequested;
        final JsonArray maulCastRows=new JsonArray(),maulCastCoverage=new JsonArray(),maulCastTail=new JsonArray();
        JsonObject maulCastCpu,maulCastDraw,maulCastPhotoJoin,maulCastPhotoTF;
        long maulSustainStart=-1,maulSustainExpectedEnd=-1,maulSustainLastHeld=-1,maulSustainNaturalEnd=-1;
        final Map<Integer,Long> maulSingleClickIdentities=new LinkedHashMap<>();
        final Map<Integer,Float> maulSlamLastBodyTick=new LinkedHashMap<>();
        CameraType goldenViewOrigin;
        long goldenViewDeadline=-1;
        int goldenViewEndSamples;
        boolean goldenStartupBody,goldenReadyBody,goldenPutAway;
        int maulSustainHeldSamples;boolean maulSustainLowRemaining;final JsonArray maulSustainSnapshots=new JsonArray();
        long aimFirstCast,aimSecondCast,aimFirstRoam=-1,aimSecondRoam=-1,aimFirstCancel=-1,aimFirstRelease=-1;
        long aimRecharge=-1,aimSecondRequest=-1,aimSecondCancel=-1,aimFinalRelease=-1,aimInputRecord=-1,aimPoseRecord=-1;
        long aimPreviousCast,aimPreviousUpdates,aimOldUpdates,aimLastServerTravel=-1;double aimPreviousClock=Double.NaN,aimLastServerDistance;
        float[] aimPreviousFiltered,aimPreviousRaw;float aimPreviousYaw=Float.NaN;
        int aimFilterChecks,aimDecayChecks,aimPositiveCoordinates,aimNegativeCoordinates,aimStoppedInputs;
        int aimPositiveYawChanges,aimNegativeYawChanges,aimPositiveRawPulses,aimNegativeRawPulses;
        double aimFilterError,aimStoppedMaximum,aimStoppedMinimum=Double.POSITIVE_INFINITY,aimSprintTravel,aimRestoredTravel,aimRestoredDistance;
        int aimBaselineSamples,aimBaselineAds,aimRestoredModifiers,aimRestoredAds,aimRestoredSprint;
        boolean aimFirstPaid,aimSecondPaid,aimHistoryReset,aimStaleHistoryRejected;
        long aimSecondFirstObservedUpdates=-1;
        boolean aimCounterRestartObserved,aimInitialZeroObserved;
        final Set<Long> aimPositivePoses=new TreeSet<>(),aimNegativePoses=new TreeSet<>(),aimSamePoses=new TreeSet<>(),aimArmorPoses=new TreeSet<>();
        final Set<Long> aimConsumedCasts=new TreeSet<>(),aimServerSprint=new TreeSet<>();
        final Set<Long> aimSubmittedFrames=new TreeSet<>();final Map<Long,Long> aimPoseCasts=new LinkedHashMap<>();
        final JsonArray aimInputs=new JsonArray(),aimPoses=new JsonArray(),aimLifecycle=new JsonArray();
        double aimArmorError;float aimExitFilter;
        long moveFirstCast,moveSecondCast,moveFirstRoam=-1,moveFirstExit=-1,moveRecharge=-1,moveSecondRequest=-1;
        long moveSecondRoam=-1,moveNaturalExit=-1,moveSecondExpectedEnd=-1,moveGrantAt=-1,moveJump=-1,moveLift=-1,moveLiftIdentity,moveLiftStart=-1;
        int moveBaselineIdle,moveFirstGrant,moveSecondGrant,moveClientGrant,moveCancelClean,moveNaturalClean,moveLiftDuration;
        int moveBaselineWalkN,moveBaselineSprintN,moveActiveWalkN,moveActiveSprintN,moveLiftPositive,moveLiftHorizontal;
        double moveBaselineWalk,moveBaselineSprint,moveActiveWalk,moveActiveSprint,moveBaselineJump,moveActiveJump;
        double moveBaselineServerJump,moveActiveServerJump,moveLiftMaximumY,moveLiftMaximumHorizontal;
        double moveBaselineJumpHeight,moveActiveJumpHeight;
        double moveSpeedBase=Double.NaN,moveJumpBase=Double.NaN,moveBaselineJumpValue=Double.NaN;
        boolean moveBaselineJumpSeen,moveActiveJumpSeen,moveFlightClockStable=true,moveNaturalLowRemaining;
        String movePhase="baseline_idle";GuardianMotionFeedbackFixture.Snapshot movePrevious;
        final JsonArray moveFrames=new JsonArray();
        long activationJump=-1,maulAttackRequest=-1,maulAttackAccepted=-1,maulJump=-1;
        long maulGroundContactServer=-1;int maulGroundContactSamples;
        final JsonArray maulGroundContactEvidence=new JsonArray();
        int maulPhase,contactCameraFrames,contactCameraApplications;boolean maulLift,contactCamera;
        long contactCameraSetupFrame=-1;float contactCameraYaw,contactCameraPitch,contactCameraDistance;
        net.minecraft.core.BlockPos daybreakCameraOccluder;
        net.minecraft.world.phys.Vec3 contactCameraEye,contactCameraFocus;
        final JsonArray contactCameraEvidence=new JsonArray();long lastContactCameraEvidenceTick=-1;
        final Set<Integer> actualSolarActions=new TreeSet<>();
        net.minecraft.world.phys.Vec3 previousPhasePosition;
        long phaseTick=-1;float maximumCharge;boolean usedOffhand;
        int previousAmmo=-1,ammoSpent;long acceptedLocalShots;
        Matrix4f propPose;Vector3f propGrip,propSupport;long propFrame=-1;
        final Map<String,SwordEvidence> swordEvidence=new LinkedHashMap<>();
        int praxicPhase;long praxicPhaseStart=-1,praxicRequest=-1,praxicAccepted=-1,praxicDeadline=-1;
        boolean praxicDone,praxicReleased,praxicAwayAcknowledged,praxicReadyAcknowledged;
        SwordMount swordMount;long meshObservationFrame=-1;
        final Map<Object,MeshStamp> activeMeshes=new IdentityHashMap<>(),legacyMeshes=new IdentityHashMap<>();
        final Map<Object,IdentityHashMap<Object,StreamStamp>> streams=new IdentityHashMap<>();
        final List<StreamStamp> streamProofs=new ArrayList<>();
        final JsonArray swordMountReturns=new JsonArray(),unattributedMeshReturns=new JsonArray();
        final Map<String,Long> swordMountOutcomes=new LinkedHashMap<>();
        final Map<String,Integer> swordMountDiagnosticCounts=new HashMap<>();
        GuardianMotionClips.Clip readyComposedPose;long readyComposedFrame=-1;float readyComposedTime;
        long avRequest=-1,avParent,avStart=-1,avEvent,avSourceEvent,avExit=-1,avRelease=-1,avFinished=-1,avJumpActor=-1,avLastTail=-1;
        int avDuration,avTailClean;boolean avAirRequest,avLanded,avClientAction,avPhotoRequested,avCleanupRequested;
        final JsonArray avCoverage=new JsonArray(),avAuthority=new JsonArray(),avDraws=new JsonArray(),avTail=new JsonArray();
        final Map<String,JsonObject> avLatest=new LinkedHashMap<>();final Map<String,Integer> avDrawCount=new HashMap<>();
        JsonObject avPhotoJoin;
        int avDaybreakMaximumBirths;final Set<Object> avDaybreakStates=Collections.newSetFromMap(new IdentityHashMap<>());
        long avDaybreakNaturalRetired=-1,avDaybreakNaturalTailTick=-1;final JsonArray avDaybreakNaturalTail=new JsonArray();
        final JsonArray avDaybreakBirths=new JsonArray();
        Run(int i,long tick){index=i;spec=GuardianMotionFeedbackFixture.CASES.get(i);began=tick;
            if(spec.id().equals("sword_3049715579"))PRAXIC_CLIPS.forEach((key,clip)->swordEvidence.put(key,new SwordEvidence(clip)));}
        void fail(String message){if(!failures.contains(message))failures.add(message);}
    }
    private static Run current;private static int selectionCursor,captureCount;private static long began,lastTick=-1,lastFrame=-1;
    private static List<Integer> selectedIndices=List.of();
    private static Path output;private static String candidate="";private static boolean active,done;
    private static String pendingCapture;private static long captureQueuedFrame;private static int captureObserver=-1,captureWorldFrames;
    private static net.minecraft.world.entity.Entity capturePreviousCamera;
    private static CameraType originalCamera;private static boolean originalGui;
    private static boolean shoulderPlan;
    private static boolean nativeMotionPlan;
    private static boolean ordinaryGlidePlan;
    private static Consumer<com.atlanticpho.destiny2mod.client.render.NativeGoldenGunAudioClient.SourceEvent> priorHunterGoldenAudio,ourHunterGoldenAudio;
    private static Consumer<com.atlanticpho.destiny2mod.client.render.NativeBladeBarrageAudioClient.SourceEvent> priorHunterBladeAudio,ourHunterBladeAudio;
    private static Consumer<com.atlanticpho.destiny2mod.client.render.armor.NativeGuardianFirstPersonRenderer.ArmCameraSample> priorHunterArmCamera,ourHunterArmCamera;
    private static Consumer<JsonObject> priorHunterGpu,ourHunterGpu;
    private static final Set<String> GOLDEN_ARM_CLIPS=Set.of("80A8A575","80A8A54D","80A8A546","80A8A53E","80A8A53F","80A8A577","80A8A579","80A8A57F","80A8A543","80A8A581","80A8A545");
    private static Consumer<BedrockGunModel> priorFp,ourFp;
    private static Consumer<NativeSkillMeshRenderer.SustainedMeshDraw> priorProp,ourProp;
    private static Consumer<NativeSkillMeshRenderer.SolarWristDraw> priorSolar,ourSolar;
    private static Consumer<com.atlanticpho.destiny2mod.client.render.NativeSolarLayerRuntime.EventRecordDraw> priorWarlockAV,ourWarlockAV;

    public static void begin(Minecraft mc,long now,Path directory,String candidateSha){
        if(active||done)throw new IllegalStateException("Motion segment begins exactly once");
        output=directory.resolve("body-motion");candidate=candidateSha;began=now;active=true;
        HunterGamblerChargeFeedback.configure(directory,candidateSha);TitanSmallAbilityFeedback.configure(directory,candidateSha);
        TitanBarricadeFeedback.configure(directory,candidateSha);
        TitanHoSFragmentAudioFeedback.configure(directory,candidateSha);
        TitanMaulMode2Feedback.configure(directory,candidateSha);
        NativeBladeCompletionFeedback.configure(directory,candidateSha);
        NativeSongFxLifecycleFeedback.configure(directory,candidateSha);
        NativeSolarPersistentFeedback.configure(directory,candidateSha);
        selectedIndices=List.copyOf(NativeGuardianFeedbackBatchClientHarness.selectedCaseIndices("motion",catalogIds()));
        shoulderPlan=selectedIndices.stream().map(GuardianMotionFeedbackFixture.CASES::get).anyMatch(c->c.kind().equals("shoulder_camera"));
        if(shoulderPlan)NativeShoulderFeedbackSegment.configure(directory,candidateSha);
        nativeMotionPlan=selectedIndices.stream().map(GuardianMotionFeedbackFixture.CASES::get).anyMatch(c->c.kind().equals("daybreak_motion")||c.kind().equals("hunter_solar")&&(c.superHash()==375052468L||c.superHash()==375052469L));
        if(nativeMotionPlan){NativeGoldenPoseSourceObserver.configure(directory,candidateSha);NativeDaybreakMotionFeedback.configure(directory,candidateSha);}
        ordinaryGlidePlan=selectedIndices.stream().map(GuardianMotionFeedbackFixture.CASES::get).anyMatch(c->c.kind().equals("warlock_glide"));
        if(ordinaryGlidePlan)WarlockGlideFeedback.configure(directory,candidateSha);
        if(selectedIndices.stream().map(GuardianMotionFeedbackFixture.CASES::get).anyMatch(c->Set.of("maul_streak_source_geometry","maul_heavy_materials_exit_only","maul_cast119_work4_material_only").contains(c.id()))&&!Boolean.getBoolean("destiny2mod.burningMaulStreakProbe"))throw new IllegalStateException("The selected Maul geometry case requires its explicit bounded source diagnostic flag");
        originalCamera=mc.options.getCameraType();originalGui=mc.options.hideGui;
        nativeSwordProbeInstalled=NativeSwordProbeInstalled.class.isAssignableFrom(SourceSwordPose.class)
            &&NativeSwordProbeInstalled.class.isAssignableFrom(GuardianPoseComposition.class);
        nativeMeshProbeInstalled=NativeMeshProbeInstalled.class.isAssignableFrom(SourceSwordMeshRender.class)
            &&NativeMeshProbeInstalled.class.isAssignableFrom(com.atlanticpho.destiny2mod.client.bedrock.tacz.BedrockPolyMesh.class)
            &&NativeMeshProbeInstalled.class.isAssignableFrom(BedrockModel.class);
        for(String name:List.of("GuardianGaitAnimation","GuardianLocomotionAnimation","EmoteAnimation")){
            try{var type=Class.forName("com.atlanticpho.destiny2mod.compat.playeranimator.animation."+name,false,NativeGuardianGroundPose.class.getClassLoader());
                boolean installed=NativeSkinProbeInstalled.class.isAssignableFrom(type);SKIN_PROBE_HEALTH.put(name,installed);
                if(!installed)SKIN_PROBE_ERRORS.put(name,"test observer mixin was not merged into the actual consumer class");
            }catch(LinkageError|ClassNotFoundException error){SKIN_PROBE_HEALTH.put(name,false);SKIN_PROBE_ERRORS.put(name,error.toString());}
        }
        try{heldCaptureType=Class.forName("com.atlanticpho.destiny2mod.client.render.NativeSkillHeldSourceCapture",false,NativeSkillMeshRenderer.class.getClassLoader());}
        catch(ClassNotFoundException error){throw new IllegalStateException("Actual source held submission observer unavailable",error);}
        priorFp=FirstPersonRenderGunEvent.posedModelProbe;ourFp=model->{if(priorFp!=null)priorFp.accept(model);posedFirstPerson(model);};
        FirstPersonRenderGunEvent.posedModelProbe=ourFp;
        priorHunterArmCamera=com.atlanticpho.destiny2mod.client.render.armor.NativeGuardianFirstPersonRenderer.armCameraProbe;
        ourHunterArmCamera=sample->{if(priorHunterArmCamera!=null)priorHunterArmCamera.accept(sample);hunterArmCameraSample(sample);};
        com.atlanticpho.destiny2mod.client.render.armor.NativeGuardianFirstPersonRenderer.armCameraProbe=ourHunterArmCamera;
        priorHunterGpu=com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenGpuObserver.sampleProbe;
        ourHunterGpu=row->{if(priorHunterGpu!=null)priorHunterGpu.accept(row);hunterGpuSample(row);};
        com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenGpuObserver.sampleProbe=ourHunterGpu;
        com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenGpuObserver.reset();
        priorProp=NativeSkillMeshRenderer.sustainedMeshProbe;ourProp=draw->{if(priorProp!=null)priorProp.accept(draw);propSubmitted(draw);if(nextWarlockBody(current))try{warlockBodyPropSubmitted(draw);}catch(Throwable error){bodyCoverage(current,"actual_prop_observer_failed: "+error);}};
        NativeSkillMeshRenderer.sustainedMeshProbe=ourProp;
        priorSolar=NativeSkillMeshRenderer.solarWristProbe;ourSolar=draw->{if(priorSolar!=null)priorSolar.accept(draw);solarWristConsumed(draw);};
        NativeSkillMeshRenderer.solarWristProbe=ourSolar;
        priorHunterGoldenAudio=com.atlanticpho.destiny2mod.client.render.NativeGoldenGunAudioClient.sourceEventProbe;
        ourHunterGoldenAudio=event->{if(priorHunterGoldenAudio!=null)priorHunterGoldenAudio.accept(event);hunterGoldenAudioEvent(event);};
        com.atlanticpho.destiny2mod.client.render.NativeGoldenGunAudioClient.sourceEventProbe=ourHunterGoldenAudio;
        priorHunterBladeAudio=com.atlanticpho.destiny2mod.client.render.NativeBladeBarrageAudioClient.sourceEventProbe;
        ourHunterBladeAudio=event->{if(priorHunterBladeAudio!=null)priorHunterBladeAudio.accept(event);hunterBladeAudioEvent(event);};
        com.atlanticpho.destiny2mod.client.render.NativeBladeBarrageAudioClient.sourceEventProbe=ourHunterBladeAudio;
        priorWarlockAV=com.atlanticpho.destiny2mod.client.render.NativeSolarLayerRuntime.eventRecordDrawProbe;
        ourWarlockAV=event->{if(priorWarlockAV!=null)priorWarlockAV.accept(event);warlockAVDraw(event);};
        com.atlanticpho.destiny2mod.client.render.NativeSolarLayerRuntime.eventRecordDrawProbe=ourWarlockAV;
        next(mc,now);persist();
    }
    public static boolean enabled(){return active&&!done&&current!=null;}
    /** Existing real hand callback only: no pose, phase or source-clock sampling. */
    private static void hunterArmCameraSample(com.atlanticpho.destiny2mod.client.render.armor.NativeGuardianFirstPersonRenderer.ArmCameraSample sample){
        if(nativeMotionPlan)NativeGoldenPoseSourceObserver.arm(sample);
        var mc=Minecraft.getInstance();var r=current;
        if(!enabled()||r==null||r.ready<0||!r.spec.kind().equals("hunter_solar")
            ||r.spec.superHash()!=375052468L&&r.spec.superHash()!=375052469L||r.hunterCast<=0
            ||mc.player==null||mc.level==null||mc.level.getEntity(mc.player.getId())!=mc.player
            ||mc.getCameraEntity()!=mc.player||!mc.options.getCameraType().isFirstPerson()
            ||IrisShadowPass.active()||!GOLDEN_ARM_CLIPS.contains(sample.sourceClip()))return;
        long frame=GuardianPoseSockets.frame();String key=sample.sourceClip()+"/"+sample.left();
        if(r.hunterArmLastFrame.getOrDefault(key,-1L)==frame)return;
        r.hunterArmLastFrame.put(key,frame);
        var pose=sample.sourcePose();
        float[] sourcePose={pose.shoulder().x,pose.shoulder().y,pose.shoulder().z,
            pose.upper().x,pose.upper().y,pose.upper().z,pose.upper().w,
            pose.elbow().x,pose.elbow().y,pose.elbow().z,pose.elbow().w,
            pose.upperLength(),pose.lowerLength(),pose.wrist().x,pose.wrist().y,pose.wrist().z,pose.wrist().w};
        var roaming=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(mc.player);
        var row=new JsonObject();row.addProperty("kind","actual_Golden_arm_camera_probe");
        row.addProperty("actual_render_frame",frame);row.addProperty("tick",mc.level.getGameTime());
        row.addProperty("actual_owner",mc.player.getId());row.addProperty("actual_case_parent",r.hunterCast);
        row.addProperty("actual_roaming_parent_present",roaming!=null);
        row.add("actual_roaming_parent",roaming==null?JsonNull.INSTANCE:new JsonPrimitive(roaming.castId()));
        row.addProperty("action",sample.action());row.addProperty("source_clip",sample.sourceClip());
        row.addProperty("source_tick",sample.sourceTick());row.addProperty("left",sample.left());
        row.add("source_pose_17",GSON.toJsonTree(sourcePose));row.addProperty("geometry",sample.geometry());
        row.addProperty("actual_draw_texture",sample.actualDrawTexture());
        var target=sample.targetPose();
        row.add("actual_target_pose_17",GSON.toJsonTree(new float[]{target.shoulder().x,target.shoulder().y,target.shoulder().z,
            target.upper().x,target.upper().y,target.upper().z,target.upper().w,
            target.elbow().x,target.elbow().y,target.elbow().z,target.elbow().w,
            target.upperLength(),target.lowerLength(),target.wrist().x,target.wrist().y,target.wrist().z,target.wrist().w}));
        row.addProperty("actual_target_pixels_per_source_unit",sample.targetPixelsPerSourceUnit());
        row.addProperty("actual_source_to_target_scale",sample.sourceToTargetScale());row.addProperty("actual_unit_policy",sample.unitPolicy());
        row.add("parent_to_camera_16",GSON.toJsonTree(sample.parentToCamera().get(new float[16])));
        row.add("projection_16",GSON.toJsonTree(sample.projection().get(new float[16])));
        row.addProperty("source_pose_order","shoulder.xyz,upper.xyzw,elbow.xyzw,upperLength,lowerLength,wrist.xyzw");
        row.addProperty("witness_boundary","existing camera-space source-arm callback after arm vertex emission; actual draw-selected texture; no GPU visibility claim");
        // Two latest real rows let an actual screenshot retain its own frame
        // even after the bounded timeline allowance for that clip is full.
        r.hunterArmCameraLatest.put(sample.left(),row);
        boolean tail=(sample.sourceClip().equals("80A8A577")||sample.sourceClip().equals("80A8A57F"))
            &&sample.sourceTick()>12&&sample.sourceTick()<16;
        var counts=tail?r.hunterArmTailRows:r.hunterArmRegularRows;int count=counts.getOrDefault(key,0);
        if(count>=(tail?2:4)||r.hunterArmCameraRows>=128)return;
        counts.put(key,count+1);r.hunterArmCameraRows++;r.fpFrames.add(row);
    }
    /** Consumer of the existing successful real-draw observer; no GL or producer calls. */
    private static void hunterGpuSample(JsonObject row){
        var mc=Minecraft.getInstance();var r=current;
        if(!enabled()||r==null||r.ready<0||!r.spec.kind().equals("hunter_solar")
            ||r.spec.superHash()!=375052468L&&r.spec.superHash()!=375052469L||r.hunterCast<=0
            ||mc.player==null||mc.level==null||mc.level.getEntity(mc.player.getId())!=mc.player
            ||row.get("owner").getAsInt()!=mc.player.getId()||row.get("parent").getAsLong()!=r.hunterCast
            ||r.hunterGpuDrawSamples.size()>=24)return;
        // Preserve the supplied actual phase/frame. Screenshot association is
        // a later exact-frame join, never an inferred same-frame claim.
        r.hunterGpuDrawSamples.add(row.deepCopy());
    }
    private static Object field(Object receiver,String name){
        if(receiver==null)return null;var type=receiver instanceof Class<?> c?c:receiver.getClass();String key=type.getName()+"#"+name;
        try{var f=FIELDS.get(key);if(f==null){f=type.getDeclaredField(name);f.setAccessible(true);FIELDS.put(key,f);}return f.get(receiver instanceof Class<?>?null:receiver);}
        catch(ReflectiveOperationException error){throw new IllegalStateException("Read-only actual-consumer field missing: "+key,error);}
    }
    private static Object state(Class<?> type,Player player,String map){Object rows=field(type,map);return rows instanceof Map<?,?> values?values.get(player):null;}
    private static double number(Object receiver,String name){var v=field(receiver,name);return v instanceof Number n?n.doubleValue():Double.NaN;}
    private static void keys(Minecraft mc,boolean walk,boolean sprint,boolean jump,boolean attack,boolean use){
        mc.options.keyUp.setDown(walk);mc.options.keySprint.setDown(sprint);mc.options.keyJump.setDown(jump);
        mc.options.keyAttack.setDown(attack);mc.options.keyUse.setDown(use);mc.options.keyDown.setDown(false);
        mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);mc.options.keyShift.setDown(false);
    }
    private static void input(String event,long tick){var row=new JsonObject();row.addProperty("event",event);row.addProperty("tick",tick);current.inputs.add(row);}
    private static void next(Minecraft mc,long now){
        restoreCaptureCamera(mc);FeedbackWarlockAVSharedObserver.clear();
        keys(mc,false,false,false,false,false);IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(false);
        WeaponChargeInput.cancel();
        if(selectionCursor>=selectedIndices.size()){System.clearProperty("destiny2mod.guardianFeedbackActiveMotionCase");current=null;done=true;active=false;compare();persist();return;}
        current=new Run(selectedIndices.get(selectionCursor),now);
        if(shoulderPlan)NativeShoulderFeedbackSegment.begin(current.spec);
        if(nativeMotionPlan){NativeGoldenPoseSourceObserver.begin(current.spec.id(),current.spec.superHash());NativeDaybreakMotionFeedback.begin(current.spec);}
        if(ordinaryGlidePlan)WarlockGlideFeedback.begin(current.spec);
        HunterGamblerChargeFeedback.begin(current.spec.id());TitanSmallAbilityFeedback.begin(current.spec);
        TitanBarricadeFeedback.begin(current.spec);NativeSmallSkillAudioFeedback.begin(current.spec);
        NativeWellAuxiliaryFeedback.begin(current.spec);TitanHoSFragmentAudioFeedback.begin(current.spec);
        TitanMaulMode2Feedback.begin(current.spec);
        NativeBladeCompletionFeedback.begin(current.spec.id(),current.spec.superHash());
        NativeSongFxLifecycleFeedback.begin(current.spec.id(),current.spec.superHash());
        NativeWarlockSuperClosureFeedback.begin(current.spec);
        NativeIcarusDashFeedback.begin(current.spec);
        NativeSolarRiftFeedback.begin(current.spec);
        NativeSolarPersistentFeedback.begin(current.spec);
        System.setProperty("destiny2mod.guardianFeedbackActiveMotionCase",current.spec.id());mc.setScreen(null);mc.setCameraEntity(mc.player);mc.options.hideGui=false;
        mc.player.getInventory().selected=0;mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket(0));
        mc.options.setCameraType(current.spec.kind().equals("shoulder_camera")?CameraType.THIRD_PERSON_BACK:
            Set.of("gun","fp_reference","solar_physics","daybreak_motion","warlock_super_closure").contains(current.spec.kind())?CameraType.FIRST_PERSON:CameraType.THIRD_PERSON_FRONT);
        mc.player.connection.sendCommand("d2motionfeedback prepare "+current.index);input("real_fixture_command",now);
    }
    private static boolean intendedFixtureItem(ItemStack stack,String requested){
        var item=BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(requested));
        if(stack.getItem()==item)return true;
        var actual=IGun.getIGunOrNull(stack);var intended=new ItemStack(item);var gun=IGun.getIGunOrNull(intended);
        return actual!=null&&gun!=null&&actual.getGunId(stack).equals(gun.getGunId(intended));
    }
    public static boolean tick(Minecraft mc,long now){
        if(done)return true;if(!active)return false;if(now==lastTick)return false;lastTick=now;
        if(mc.player==null||mc.level==null)throw new IllegalStateException("Motion segment lost real world");
        if(now-began>5200){System.clearProperty("destiny2mod.guardianFeedbackActiveMotionCase");FAILURES.add("motion_segment_5200_tick_watchdog");done=true;active=false;persist();return true;}
        var r=current;var s=GuardianMotionFeedbackFixture.snapshot();
        NativeSolarSixFxClientObserver.sample(r.spec.id(),r.spec.superHash(),s);
        // Absolute watchdog includes fixture readiness. Expiry is a failure,
        // never an artificial super END or a substitute for actual tail idle.
        if(maulSustainNatural(r)&&now-r.began>=440){r.fail("maul_sustain_absolute_440_tick_watchdog");finish(mc,now);return done;}
        if(warlockAV(r)&&now-r.began>=120){
            warlockAVCancel(mc,r,s,now);warlockAVCoverage(r,"absolute_120_tick_deadline_including_prepare");finish(mc,now);return done;
        }
        // This single case has an absolute budget including fixture readiness.
        if(maulCastMaterial(r)&&now-r.began>=140){
            if(r.cancelRequest<0&&s!=null&&s.index()==r.index&&r.geometryCast>0&&s.superCast()==r.geometryCast){
                NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.cancelRequest=now;input("maul_cast_material_deadline_normal_cancel_of_actual_active_parent",now);}
            maulCastCoverage(r,"absolute_140_tick_deadline");finish(mc,now);return done;
        }
        if(s!=null&&s.index()==r.index&&s.tick()!=r.lastServer){
            r.lastServer=s.tick();r.realHit|=s.hit();r.serverAir|=s.airCast()>0;
            r.paid|=s.superHash()==r.spec.superHash()&&s.superCast()>0&&s.superCharge()<FistsRules.CHARGE;
            if(maulSustainNatural(r))observeMaulSustainServer(mc,r,s,now);
            if(r.previousAmmo>=0&&s.ammo()<r.previousAmmo)r.ammoSpent+=r.previousAmmo-s.ammo();r.previousAmmo=s.ammo();
            if(r.ready>=0&&now-r.ready<62&&s.sprinting()){
                r.serverSprintSamples++;if(r.sprintServerStart<0)r.sprintServerStart=s.distance();r.sprintServerEnd=s.distance();
            }
            if(r.server.size()<100&&s.tick()%3==0)r.server.add(GSON.toJsonTree(s));
            if(praxic(r))observeSwordServer(r,s);
            if(r.spec.kind().equals("super"))observeSuperMobility(mc,r,s,now);
            if(solarAim(r))observeSolarAimServer(mc,r,s,now);
            if(solarMovement(r))observeSolarMovement(mc,r,s,now);
            if(maulGeometry(r)||maulHeavy(r))observeMaulGeometryServer(mc,r,s,now);
            if(maulCastMaterial(r))observeMaulCastServer(mc,r,s,now);
            if(daybreak(r))observeDaybreakServer(mc,r,s,now);
            if(solarPhysics(r)){
                var sp=s.solarPhysics();var cp=com.atlanticpho.destiny2mod.client.NativeSolarSuperMovementClient.status();
                boolean cancelled=r.cancelRequest<0||sp!=null&&cp!=null&&sp.castIdentity()==r.physicsIdentity&&cp.castIdentity()==r.physicsIdentity
                    &&!sp.active()&&!cp.active()&&s.busy()==0&&s.throwCast()!=r.physicsIdentity
                    &&GuardianActionClient.actionInstance(mc.player)!=r.physicsIdentity;
                if(cancelled)observeSuperMobility(mc,r,s,now);
                observeSolarPhysics(mc,r,s,now);
            }
        }
        if(daybreak(r)&&r.ready>=0)observeDaybreakClient(mc,r);
        if(r.ready<0){
            if(s!=null&&s.index()==r.index&&s.id().equals(r.spec.id())
                &&s.selected()==0&&mc.player.getInventory().selected==0
                &&BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).toString().equals(s.item())
                &&intendedFixtureItem(mc.player.getMainHandItem(),r.spec.item())
                &&(s.instance().isEmpty()||s.instance().equals(com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(mc.player.getMainHandItem())))){
                r.ready=now;input("actual_server_and_client_equipment_ready",now);
            }else if(now-r.began>60){r.fail("actual_equipment_or_server_fixture_not_ready");finish(mc,now);}
            return done;
        }
        int age=(int)(now-r.ready);if(!NativeIcarusDashFeedback.matches(r.spec))mc.setScreen(null);
        if(!r.spec.kind().equals("super")&&!solarPhysics(r)&&!solarAim(r)&&!solarMovement(r)&&!daybreak(r))IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(false);
        switch(r.spec.kind()){
            case "solar_persistent"->NativeSolarPersistentFeedback.tick(mc,r.spec,s,age,now);
            case "solar_rift"->NativeSolarRiftFeedback.tick(mc,r.spec,s,age,now);
            case "daybreak_motion"->NativeDaybreakMotionFeedback.tick(mc,r.spec,s,age,now);
            case "warlock_glide"->WarlockGlideFeedback.tick(mc,r.spec,s,age,now);
            case "shoulder_camera"->NativeShoulderFeedbackSegment.tick(mc,r.spec,s,age,now);
            case "gun","fp_reference"->{mc.options.setCameraType(age<62?CameraType.FIRST_PERSON:CameraType.THIRD_PERSON_FRONT);
                keys(mc,age>=14&&age<=56||age>=72&&age<=115,age>=14&&age<=56,false,false,false);}
            case "sword"->{mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);keys(mc,age>=16&&age<=75,false,false,false,false);
                if(praxic(r)&&age>=80)praxicTick(mc,r,s,now);}
            case "mc"->{mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);boolean use=r.spec.offhand()&&age>=28;
                keys(mc,age>=12&&age<=48,false,false,false,use);r.usedOffhand|=mc.player.isUsingItem()&&mc.player.getUsedItemHand()==net.minecraft.world.InteractionHand.OFF_HAND;}
            case "bow"->{mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);boolean hold=age>=24&&age<75;
                keys(mc,false,false,false,hold,false);var operator=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
                if(hold)operator.shoot();
                if(age==75){operator.shoot();r.shotReleased=true;input("real_charge_release_shoot_input",now);}
                if(age>=82&&!r.reloadRequested&&s!=null&&s.ammo()==0){operator.reload();r.reloadRequested=true;input("real_empty_bow_reload_input",now);}
                var charge=WeaponChargeInput.renderSnapshot(mc.player.getMainHandItem());if(charge!=null)r.maximumCharge=Math.max(r.maximumCharge,charge.fraction());}
            case "air"->{mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);keys(mc,age>=12&&age<26,false,age==16,false,false);
                if(age==16){r.jump=now;input("real_ground_jump_key",now);}
                if(age>=20&&!mc.player.onGround()&&!r.secondJump){NetworkHandler.sendToServer(new GuardianJumpPacket());r.secondJump=true;input("real_air_jump_packet",now);}}
            case "warlock_body"->warlockBodyTick(mc,r,s,now,age);
            case "warlock_av"->warlockAVTick(mc,r,s,now,age);
            case "hunter_charge"->HunterGamblerChargeFeedback.tick(mc,age,now);
            case "titan_small"->TitanSmallAbilityFeedback.tick(mc,r.spec,age,now);
            case "titan_barricade"->TitanBarricadeFeedback.tick(mc,r.spec,age,now);
            case "well_aux"->NativeWellAuxiliaryFeedback.tick(mc,r.spec,s,age,now);
            case "warlock_super_closure"->NativeWarlockSuperClosureFeedback.tick(mc,r.spec,s,age,now);
            case "warlock_air_dash"->{
                NativeIcarusDashFeedback.tick(mc,r.spec,s,age,now);
                var key=NativeIcarusDashFeedback.completedGuiCaptureKey();
                if(key!=null){var evidence=NativeIcarusDashFeedback.completedGuiCaptureEvidence();int before=SHOTS.size();capture(mc,key);
                    if(SHOTS.size()>before){var shot=SHOTS.get(SHOTS.size()-1).getAsJsonObject();shot.add("actual_completed_GUI",evidence);
                        shot.addProperty("camera_policy","previous_completed_actual_InventoryScreen_main_FBO");
                        NativeIcarusDashFeedback.completedGuiCaptureIssued(now);}}
            }
            case "titan_hos_audio"->TitanHoSFragmentAudioFeedback.tick(mc,r.spec,age,now);
            case "titan_maul_mode2_fx"->TitanMaulMode2Feedback.tick(mc,r.spec,age,now);
            case "small_skill_audio"->NativeSmallSkillAudioFeedback.tick(mc,r.spec,age,now);
            case "super"->superMobilityTick(mc,r,s,now,age);
            case "solar_audio"->solarAudioTick(mc,r,s,now,age);
            case "golden_camera"->goldenCameraTick(mc,r,s,now,age);
            case "hunter_solar"->hunterSolarTick(mc,r,s,now,age);
            case "solar_physics"->solarPhysicsTick(mc,r,s,now,age);
            case "solar_aim"->solarAimTick(mc,r,s,now,age);
            case "solar_movement"->solarMovementTick(mc,r,s,now,age);
            case "maul_geometry"->maulGeometryTick(mc,r,s,now,age);
            case "maul_heavy"->maulHeavyTick(mc,r,s,now,age);
            case "maul_cast_material"->maulCastMaterialTick(mc,r,s,now,age);
            case "daybreak_ground","daybreak_air","daybreak_interrupts","daybreak_expiry","daybreak_hard"->daybreakTick(mc,r,s,now,age);
            default->throw new IllegalStateException("Unknown motion scenario");
        }
        int effectiveTicks=NativeSolarSixFxClientObserver.caseTicks(r.spec.id(),r.spec.ticks());
        // Native posture batches include real standing hip/ADS before the
        // first shot, then FP recoil and TP crouch/walk in that same paid cast.
        if(nativeMotionPlan&&r.spec.kind().equals("hunter_solar")&&r.spec.superHash()!=375052471L)effectiveTicks+=80;
        if(nativeMotionPlan&&r.spec.superHash()==375052468L)effectiveTicks=Math.max(effectiveTicks,360);
        boolean finishDue=warlockAV(r)&&r.avFinished>=0||warlockBody(r)&&r.wbFinished>=0&&now-r.wbFinished>=4||age>=effectiveTicks||praxic(r)&&r.praxicDone||solarAim(r)&&r.aimFinalRelease>=0&&now-r.aimFinalRelease>=36
            ||solarMovement(r)&&r.moveNaturalExit>=0&&now-r.moveNaturalExit>=30
            ||maulGeometry(r)&&r.geometryRelease>=0&&now-r.geometryRelease>=15
            ||daybreak(r)&&r.daybreakDone&&now-r.daybreakFinish>=5
            ||maulHeavy(r)&&r.geometryRelease>=0&&r.maulHeavyRetired&&r.maulHeavyTailClean>=2&&now-r.geometryRelease>=8
            ||maulCastMaterial(r)&&r.geometryRelease>=0&&r.maulCastRetired&&r.maulCastTailClean>=2&&now-r.geometryRelease>=8
            ||maulSustainNatural(r)&&r.maulSustainNaturalEnd>=0&&now-r.maulSustainNaturalEnd>=4
            ||(r.spec.kind().equals("super")||solarPhysics(r))&&r.recovered>=0&&now-r.recovered>=62
            ||r.spec.kind().equals("solar_audio")&&r.cancelRequest>=0&&now-r.cancelRequest>=8
            ||r.spec.kind().equals("golden_camera")&&r.goldenViewEndSamples>=12
            ||NativeSmallSkillAudioFeedback.matches(r.spec)&&NativeSmallSkillAudioFeedback.ready()
            ||NativeWellAuxiliaryFeedback.matches(r.spec)&&NativeWellAuxiliaryFeedback.ready()
            ||TitanHoSFragmentAudioFeedback.matches(r.spec)&&TitanHoSFragmentAudioFeedback.ready()
            ||TitanMaulMode2Feedback.matches(r.spec)&&TitanMaulMode2Feedback.ready()
            ||NativeWarlockSuperClosureFeedback.matches(r.spec)&&NativeWarlockSuperClosureFeedback.ready()
            ||NativeSolarPersistentFeedback.matches(r.spec)&&NativeSolarPersistentFeedback.ready()
            ||NativeIcarusDashFeedback.matches(r.spec)&&NativeIcarusDashFeedback.ready()
            ||NativeSolarRiftFeedback.matches(r.spec)&&NativeSolarRiftFeedback.ready();
        if(NativeSolarSixFxClientObserver.finishReady(r.spec.id(),now,r.ready,effectiveTicks,finishDue))finish(mc,now);return done;
    }

    private static boolean warlockAV(Run r){return r!=null&&r.spec.kind().equals("warlock_av");}
    public static boolean warlockAVActive(){return enabled()&&warlockAV(current)&&current.ready>=0;}
    public static void warlockAVProbeError(String reason){if(warlockAVActive())warlockAVCoverage(current,reason);}
    private static void warlockAVCoverage(Run r,String reason){
        if(r.avCoverage.size()<16&&r.avCoverage.asList().stream().noneMatch(v->v.getAsString().equals(reason)))r.avCoverage.add(reason);
    }
    private static boolean daybreakAV(Run r){return warlockAV(r)&&r.spec.superHash()==2274196886L;}
    private static boolean songAV(Run r){return warlockAV(r)&&r.spec.superHash()==2274196884L;}
    private static boolean singleRecordAV(Run r){return songAV(r);}
    static boolean observingDaybreakStartWork(){return enabled()&&daybreakAV(current)&&current.avRequest>=0;}
    static void completedDaybreakStartWork(int owner,long cast,long frame,int handle,int pass,int vertices,int instances){
        var r=current;var mc=Minecraft.getInstance();
        if(!observingDaybreakStartWork()||mc.player==null||owner!=mc.player.getId()||cast!=r.avParent||IrisShadowPass.active())return;
        var row=new JsonObject();row.addProperty("owner",owner);row.addProperty("paid_cast",cast);
        row.addProperty("actual_pose_frame",frame);row.addProperty("source_work","80C348B1:15:-1:80C34809");
        row.addProperty("raster","80C346CD");row.addProperty("handle",handle);row.addProperty("source_pass",pass);
        row.addProperty("vertices",vertices);row.addProperty("instances",instances);
        r.avSourceEvent=cast;r.avLatest.put("80C346CD",row);
        int count=r.avDrawCount.merge("80C346CD",1,Integer::sum);if(count<=4)r.avDraws.add(row);
    }
    private static String ownAVName(Run r){return songAV(r)?"Song":"Daybreak";}
    private static Set<String> warlockAVMaterials(Run r){return songAV(r)?Set.of("80C3470E"):daybreakAV(r)?Set.of("80C346CD"):
        r.spec.superHash()==2979486801L?Set.of("80C33996"):Set.of("80C3BDB3","80C3BD9F");}
    private static boolean warlockAVTriple(Run r,String particle,String program,String material,String phase){
        if(songAV(r))return phase.equals("super_start")&&particle.equals("80C3470F")&&program.equals("80C3470D")&&material.equals("80C3470E");
        if(daybreakAV(r))return false;
        return r.spec.superHash()==2979486801L?phase.equals("impact")&&particle.equals("80C3D8D1")&&program.equals("80C3D8D0")&&material.equals("80C33996"):
            phase.equals("field_start")&&(particle.equals("80C3BDB5")&&program.equals("80C3BDB0")&&material.equals("80C3BDB3")
                ||particle.equals("80C3BDA2")&&program.equals("80C3BD9C")&&material.equals("80C3BD9F"));
    }
    private static void warlockAVDraw(com.atlanticpho.destiny2mod.client.render.NativeSolarLayerRuntime.EventRecordDraw event){
        var mc=Minecraft.getInstance();var r=current;
        if(!warlockAVActive()||r.avRequest<0||mc.player==null||IrisShadowPass.active()
            ||event.owner()!=mc.player.getId()||event.inventory()!=r.spec.superHash()
            ||!warlockAVTriple(r,event.particle(),event.program(),event.material(),event.phase()))return;
        if(r.avSourceEvent==0)r.avSourceEvent=event.event();
        if(event.event()!=r.avSourceEvent){warlockAVCoverage(r,"same_one_cast_received_different_source_event");return;}
        try{
            JsonObject row=FeedbackWarlockAVSharedObserver.consumed(event);if(row==null)return;
            float[] values=event.shaderInputs();
            if(songAV(r)){
                if(values.length!=24||row.get("rows").getAsInt()!=6){warlockAVCoverage(r,"actual_Song_own_six_row_record_missing");return;}
                for(int lane:new int[]{0,1,2,3,4,5,6,7,8,9,10,11,12,13,14,16,17,18,19,20,21})
                    if(!Float.isFinite(values[lane])){warlockAVCoverage(r,"actual_Song_consumed_lane_nonfinite");return;}
                row.addProperty("actual_VS_bank1_semantic_layout","EXACT_3470E_VS_READER");
                row.addProperty("actual_VS_center_bank1_row",2);row.add("actual_VS_center_xyz",GSON.toJsonTree(new float[]{values[8],values[9],values[10]}));
                row.addProperty("actual_VS_direction_bank1_row",1);row.add("actual_VS_direction_xyz",GSON.toJsonTree(new float[]{values[4],values[5],values[6]}));
                row.addProperty("actual_VS_roll_bank1_row",2);row.addProperty("actual_VS_roll_component",3);row.addProperty("actual_VS_roll",values[11]);
                row.addProperty("actual_VS_half_size_bank1_row",4);row.addProperty("actual_VS_half_size_component",3);row.addProperty("actual_VS_half_size",values[19]);
                row.addProperty("actual_VS_age_gate_bank1_row",1);row.addProperty("actual_VS_age_gate_component",3);row.addProperty("actual_VS_age_gate",values[7]);
                row.addProperty("actual_VS_coverage_bank1_row",5);row.addProperty("actual_VS_coverage_component",0);row.addProperty("actual_VS_coverage",values[20]);
                row.addProperty("actual_VS_emission_bank1_row",5);row.addProperty("actual_VS_emission_component",1);row.addProperty("actual_VS_emission",values[21]);
                row.addProperty("actual_VS_bank1_necessary_visibility_gate",values[19]>0&&values[20]>=Float.intBitsToFloat(0x358637bd)&&values[7]<=Float.intBitsToFloat(0x3f7fbe77));
                row.addProperty("bank1_necessary_gate_is_not_full_opacity_or_pixel_proof",true);
                row.add("actual_VS_consumed_bank1_lanes",GSON.toJsonTree(Map.of("0",List.of(0,1,2,3),"1",List.of(0,1,2,3),"2",List.of(0,1,2,3),"3",List.of(0,1,2),"4",List.of(0,1,2,3),"5",List.of(0,1))));
                row.addProperty("actual_source_consumed_lanes_finite",true);row.addProperty("unconsumed_padding_used_as_semantic_evidence",false);
                if(!warlockAVSongSceneMatches(row)){warlockAVCoverage(r,"actual_Song_original_alpha_draw_to_input_scene_missing");return;}
                warlockAVOwnBirth(r,event,row);
            }else{
                for(float value:values)if(!Float.isFinite(value)){warlockAVCoverage(r,"actual_consumed_host_input_nonfinite");return;}
                int center=event.material().equals("80C3BD9F")?1:2;
                if(values.length<(center+1)*4){warlockAVCoverage(r,"actual_consumed_center_row_missing");return;}
                row.addProperty("actual_VS_center_bank1_row",center);row.add("actual_VS_center_xyz",GSON.toJsonTree(new float[]{values[center*4],values[center*4+1],values[center*4+2]}));
                if(event.material().equals("80C3BDB3"))row.add("actual_VS_direction_bank1_row1_xyz",GSON.toJsonTree(new float[]{values[4],values[5],values[6]}));
                row.addProperty("BD9F_row0_velocity_claimed_as_VS_center",false);row.addProperty("host_inputs_finite",true);
            }
            row.addProperty("source_effect_visual_acceptance",false);r.avLatest.put(event.material(),row);
            int n=r.avDrawCount.getOrDefault(event.material(),0);r.avDrawCount.put(event.material(),n+1);
            if(n<4&&r.avDraws.size()<12)r.avDraws.add(row.deepCopy());
        }catch(RuntimeException error){warlockAVCoverage(r,"actual_shared_event_callback_observer: "+error);}
    }
    /** Observe the real exact binding Birth while its existing normal draw callback runs. */
    private static void warlockAVOwnBirth(Run r,com.atlanticpho.destiny2mod.client.render.NativeSolarLayerRuntime.EventRecordDraw event,JsonObject draw){
        try{
            Object births=field(com.atlanticpho.destiny2mod.client.render.NativeSolarLayerRuntime.class,"BIRTHS");
            if(!(births instanceof Iterable<?> rows))throw new IllegalStateException("Actual BIRTHS is not readable");
            int count=0;Object actualState=null;
            for(Object birth:rows){Object key=field(birth,"key"),binding=field(birth,"binding");
                if(number(key,"owner")==event.owner()&&number(key,"event")==event.event()
                    &&number(binding,"inventory_hash")==r.spec.superHash()
                    &&warlockAVTriple(r,String.valueOf(field(binding,"particle")),String.valueOf(field(binding,"program")),String.valueOf(field(binding,"material")),String.valueOf(field(binding,"event")))){
                    count++;actualState=field(birth,"eventRecord");
                    if(actualState!=null){if(r.avDaybreakStates.size()<2||r.avDaybreakStates.contains(actualState))r.avDaybreakStates.add(actualState);
                        else warlockAVCoverage(r,"actual_"+ownAVName(r)+"_more_than_two_state_objects");}
                }
            }
            r.avDaybreakMaximumBirths=Math.max(r.avDaybreakMaximumBirths,count);
            draw.addProperty("actual_exact_binding_live_births",count);
            draw.addProperty("actual_single_binding_state_matches_draw",count==1&&actualState!=null&&System.identityHashCode(actualState)==draw.get("actual_record_state_identity").getAsInt());
            var geometry=draw.getAsJsonObject("actual_geometry");
            if(count!=1||actualState==null||System.identityHashCode(actualState)!=draw.get("actual_record_state_identity").getAsInt()
                ||r.avDaybreakStates.size()!=1||geometry.get("instances").getAsInt()!=1||geometry.get("count").getAsInt()!=6)
                warlockAVCoverage(r,"actual_"+ownAVName(r)+"_single_own_birth_state_or_one_quad_missing");
            if(r.avDaybreakBirths.size()<4){var row=new JsonObject();row.addProperty("actual_pose_frame",draw.get("actual_pose_frame").getAsLong());
                row.addProperty("sourceReceiptFrame",event.sourceReceiptFrame());row.addProperty("actual_owner",event.owner());row.addProperty("actual_event",event.event());
                row.addProperty("actual_exact_binding_live_births",count);row.addProperty("actual_distinct_state_objects",r.avDaybreakStates.size());
                row.addProperty("actual_elapsed_seconds",event.elapsed());row.addProperty("actual_source_lifetime_seconds",event.lifetime());
                row.addProperty("actual_record_state_identity",actualState==null?0:System.identityHashCode(actualState));r.avDaybreakBirths.add(row);}
        }catch(RuntimeException error){warlockAVCoverage(r,"actual_"+ownAVName(r)+"_single_birth_observer: "+error);}
    }
    private static void warlockAVCancel(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now){
        if(r.spec.superHash()!=2274196887L&&!singleRecordAV(r)||r.cancelRequest>=0||r.avParent<=0||s==null||s.index()!=r.index)return;
        var actual=s.actualRoamingState();
        if(actual!=null&&actual.inventoryHash()==r.spec.superHash()&&actual.castIdentity()==r.avParent&&s.superCast()==r.avParent){
            NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.cancelRequest=now;input(songAV(r)?"warlock_AV_normal_slot3_cancel_of_actual_paid_Song_parent":daybreakAV(r)?"warlock_AV_normal_slot3_cancel_of_actual_paid_Daybreak_parent":"warlock_AV_normal_slot3_cancel_of_actual_paid_Well_parent",now);}
    }
    private static void warlockAVTick(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now,int age){
        if(songAV(r))NativeSongFxLifecycleFeedback.tick(mc,s);
        mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);if(mc.getCameraEntity()!=mc.player)mc.setCameraEntity(mc.player);
        r.contactCamera=true;keys(mc,false,false,false,false,false);
        if(s==null||s.index()!=r.index||s.body()==null)return;
        var e=GuardianMotionFeedbackFixture.bodyExpected(r.spec);var actual=s.body();
        boolean selected=actual.guardian().equals("WARLOCK")&&actual.element().equals("solar")&&actual.choice()==e.choice()&&actual.selectedInventory()==r.spec.superHash();
        var loadout=com.atlanticpho.destiny2mod.client.GuardianSkillClient.loadout;
        boolean clientReady=loadout!=null&&loadout.guardianClass()==com.atlanticpho.destiny2mod.armor.GuardianClass.WARLOCK.ordinal()
            &&com.atlanticpho.destiny2mod.client.GuardianSkillClient.elementalLoadout!=null
            &&com.atlanticpho.destiny2mod.client.GuardianSkillClient.elementalLoadout.guardianClass()==com.atlanticpho.destiny2mod.armor.GuardianClass.WARLOCK
            &&com.atlanticpho.destiny2mod.client.GuardianSkillClient.element().getSerializedName().equals("solar")
            &&(e.slot()==0?loadout.classAbility():loadout.superType())==e.choice();
        if(r.avRequest<0){
            if(!selected||!clientReady||age<8||r.contactCameraApplications<3)return;
            if(e.airborne()){
                if(r.avJumpActor<0){r.avJumpActor=mc.player.tickCount;input("warlock_AV_Phoenix_real_ground_jump_key",now);}
                keys(mc,false,false,mc.player.tickCount-r.avJumpActor<2,false,false);
                if(mc.player.onGround()||s.grounded())return;r.avAirRequest=true;
            }else if(!mc.player.onGround()||!s.grounded()||s.superCharge()!=FistsRules.CHARGE)return;
            NetworkHandler.sendToServer(new AbilityRequestPacket(e.slot()));r.avRequest=now;input("warlock_AV_one_ordinary_selected_slot"+e.slot(),now);return;
        }
        var accepted=actual.accepted();
        boolean paid=e.payment().equals("CLASS")?actual.cooldownNow()>actual.cooldownBefore():actual.chargeNow()<actual.chargeBefore();
        if(accepted!=null&&accepted.owner()==mc.player.getId()&&accepted.action()==e.action()&&accepted.duration()==e.duration()&&paid&&actual.payment().equals(e.payment())){
            // Watch samples authority after acceptance; its grounded flag is not the acceptance-instant state.
            if(r.avParent==0){r.avParent=accepted.identity();r.avStart=accepted.start();r.avDuration=accepted.duration();r.paid=true;input("warlock_AV_actual_paid_authority_packet",now);}
            if(r.avAuthority.size()<12&&(r.avAuthority.size()<3||s.tick()%5==0)){
                var row=GSON.toJsonTree(actual).getAsJsonObject();row.addProperty("actual_server_tick",s.tick());row.addProperty("actual_client_action",GuardianActionClient.actionKind(mc.player));
                row.addProperty("actual_client_identity",GuardianActionClient.actionInstance(mc.player));row.add("actual_server_roaming",GSON.toJsonTree(s.actualRoamingState()));r.avAuthority.add(row);}
        }
        if(r.avParent<=0)return;
        r.avClientAction|=GuardianActionClient.actionKind(mc.player)==e.action()&&GuardianActionClient.actionInstance(mc.player)==r.avParent;
        r.avLanded|=e.airborne()&&r.avAirRequest&&mc.player.onGround()&&s.grounded();
        if(daybreakAV(r)){r.avEvent=r.avParent;}
        else if(e.slot()==3){var roaming=s.actualRoamingState();
            if(roaming!=null&&roaming.inventoryHash()==r.spec.superHash()&&roaming.castIdentity()==r.avParent&&roaming.eventId()>0){
                if(r.avEvent==0)r.avEvent=roaming.eventId();else if(r.avEvent!=roaming.eventId())warlockAVCoverage(r,singleRecordAV(r)?"actual_"+ownAVName(r)+"_roaming_event_changed":"actual_Well_roaming_event_changed");}
        }else if(r.avSourceEvent>0)r.avEvent=r.avSourceEvent;
        var packet=actual.current();boolean serverEnded=s.tick()>=r.avStart+r.avDuration&&(packet==null||packet.action()!=e.action()||packet.identity()!=r.avParent);
        boolean clientEnded=GuardianActionClient.actionKind(mc.player)!=e.action()||GuardianActionClient.actionInstance(mc.player)!=r.avParent;
        if(r.avExit<0&&serverEnded&&clientEnded){r.avExit=now;input("warlock_AV_actual_initial_action_finished",now);}
        if(daybreakAV(r)){
            var roaming=s.actualRoamingState();
            int live=NativeSolarSixFxClientObserver.liveDaybreakStartWork(mc.player.getId(),r.avParent);
            if(r.avSourceEvent==r.avParent&&r.avExit>=0&&r.cancelRequest<0&&live==0&&roaming!=null
                    &&roaming.castIdentity()==r.avParent&&s.superCast()==r.avParent&&r.avDaybreakNaturalRetired<0)r.avDaybreakNaturalRetired=now;
            if(r.avExit>=0&&now-r.avExit>=18)warlockAVCancel(mc,r,s,now);
            if(r.cancelRequest>=0&&s.superCast()==0&&com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(mc.player)==null){
                if(r.avRelease<0)r.avRelease=now;
                if(r.avLastTail!=now){r.avLastTail=now;r.avTailClean=live==0?r.avTailClean+1:0;
                    var row=new JsonObject();row.addProperty("tick",now);row.addProperty("paid_cast",r.avParent);row.addProperty("live_W15_handles",live);r.avTail.add(row);}
                if(now-r.avRelease>=12)r.avFinished=now;
            }
            return;
        }
        if(singleRecordAV(r)&&r.avExit>=0&&r.avEvent>0&&r.cancelRequest<0&&r.avDaybreakNaturalTailTick!=now){
            r.avDaybreakNaturalTailTick=now;
            try{
                Object births=field(com.atlanticpho.destiny2mod.client.render.NativeSolarLayerRuntime.class,"BIRTHS");
                if(!(births instanceof Iterable<?> rows))throw new IllegalStateException("Actual BIRTHS is not readable");
                int live=0;for(Object birth:rows){Object key=field(birth,"key"),binding=field(birth,"binding");
                    if(number(key,"owner")==mc.player.getId()&&number(key,"event")==r.avEvent
                        &&number(binding,"inventory_hash")==r.spec.superHash()&&warlockAVMaterials(r).contains(field(binding,"material"))
                        &&warlockAVTriple(r,String.valueOf(field(binding,"particle")),String.valueOf(field(binding,"program")),String.valueOf(field(binding,"material")),String.valueOf(field(binding,"event"))))live++;}
                var roaming=s.actualRoamingState();boolean owned=roaming!=null&&roaming.inventoryHash()==r.spec.superHash()
                    &&roaming.castIdentity()==r.avParent&&s.superCast()==r.avParent;
                boolean natural=owned&&live==0&&r.avDaybreakMaximumBirths==1&&r.avSourceEvent==r.avEvent;
                if(natural&&r.avDaybreakNaturalRetired<0)r.avDaybreakNaturalRetired=now;
                if(r.avDaybreakNaturalTail.size()<4||natural&&r.avDaybreakNaturalTail.size()<8){
                    var row=new JsonObject();row.addProperty("actual_tick",now);row.addProperty("actual_owned_roaming_parent",owned);
                    row.addProperty("actual_exact_binding_births",live);row.addProperty("normal_cancel_not_yet_requested",true);
                    row.addProperty("actual_natural_source_retired_before_cancel",natural);r.avDaybreakNaturalTail.add(row);}
            }catch(RuntimeException error){warlockAVCoverage(r,"actual_"+ownAVName(r)+"_natural_tail_observer: "+error);}
        }
        if(r.avExit>=0&&now-r.avExit>=4)warlockAVCancel(mc,r,s,now);
        if(r.avRelease>=0&&now!=r.avLastTail){
            r.avLastTail=now;try{
                Object births=field(com.atlanticpho.destiny2mod.client.render.NativeSolarLayerRuntime.class,"BIRTHS");
                if(!(births instanceof Iterable<?> rows))throw new IllegalStateException("Actual BIRTHS is not readable");
                boolean live=false;for(Object birth:rows){Object key=field(birth,"key"),binding=field(birth,"binding");
                    if(number(key,"owner")==mc.player.getId()&&r.avEvent>0&&number(key,"event")==r.avEvent
                        &&number(binding,"inventory_hash")==r.spec.superHash()&&warlockAVMaterials(r).contains(field(binding,"material"))
                        &&(!singleRecordAV(r)||warlockAVTriple(r,String.valueOf(field(binding,"particle")),String.valueOf(field(binding,"program")),String.valueOf(field(binding,"material")),String.valueOf(field(binding,"event")))))live=true;}
                if(r.avEvent>0)r.avTailClean=live?0:r.avTailClean+1;
                if(r.avTail.size()<8){var row=new JsonObject();row.addProperty("actual_tick",now);row.addProperty("actual_owner",mc.player.getId());row.addProperty("actual_event",r.avEvent);
                    row.addProperty("three_exact_binding_births_live",live);row.addProperty("actual_event_identity_observed",r.avEvent>0);row.addProperty("distinct_clean_ticks",r.avTailClean);r.avTail.add(row);}
            }catch(RuntimeException error){warlockAVCoverage(r,"actual_exact_event_tail_observer: "+error);}
            // Missing observational data never blocks ordinary cancellation/cleanup.
            if(now-r.avRelease>=12)r.avFinished=now;
        }
    }
    private static void warlockAVFrame(Minecraft mc,Run r,long frame){
        if(r.avPhotoRequested||r.avParent<=0||r.avEvent<=0||r.avSourceEvent!=r.avEvent||r.contactCameraSetupFrame!=frame)return;
        if(daybreakAV(r)){
            var draw=r.avLatest.get("80C346CD");
            if(draw!=null&&draw.get("actual_pose_frame").getAsLong()==frame){
                r.avPhotoJoin=draw.deepCopy();r.avPhotoRequested=true;capture(mc,r.spec.id()+"-actual-native-W15");
            }
            return;
        }
        Set<String> required=warlockAVMaterials(r);if(!r.avLatest.keySet().containsAll(required))return;
        try{
            long serial=-1;var draws=new JsonArray();Set<Integer> stateIds=new HashSet<>();
            for(String material:required){var draw=r.avLatest.get(material);
                if(draw.get("actual_pose_frame").getAsLong()!=frame||draw.get("event").getAsLong()!=r.avEvent||!draw.get("shared_original_draw_returned_normally").getAsBoolean())return;
                if(singleRecordAV(r)&&(!draw.has("actual_VS_bank1_necessary_visibility_gate")||!draw.get("actual_VS_bank1_necessary_visibility_gate").getAsBoolean()))return;
                if(songAV(r)){
                    float sourceAgeFraction=draw.get("elapsed").getAsFloat()/draw.get("lifetime").getAsFloat();
                    // One representative image from the existing cast, not the first barely visible source frame.
                    if(!(sourceAgeFraction>=.4f&&sourceAgeFraction<=.6f))return;
                }
                long actualSerial=draw.get("sourceReceiptFrame").getAsLong();if(serial<0)serial=actualSerial;else if(serial!=actualSerial)return;
                stateIds.add(draw.get("actual_record_state_identity").getAsInt());draws.add(draw.deepCopy());}
            if(stateIds.size()!=required.size()){warlockAVCoverage(r,singleRecordAV(r)?"actual_"+ownAVName(r)+"_own_record_state_missing":"distinct_Well_actual_record_states_missing");return;}
            Object latest=field(Class.forName("com.atlanticpho.destiny2mod.client.render.NativeSolarFrameReceipt"),"latest");
            if(latest==null||number(latest,"serial")!=serial||number(latest,"gameTick")!=mc.level.getGameTime())return;
            var submissions=new JsonArray();Set<String> found=new HashSet<>();
            if(field(latest,"submissions") instanceof Iterable<?> rows)for(Object row:rows){String material=String.valueOf(field(row,"material"));
                if(required.contains(material)&&"warlock_event_source_records".equals(field(row,"domain"))&&"Raster".equals(field(row,"stage"))
                    &&number(row,"commands")>0&&number(row,"elements")>0){found.add(material);submissions.add(GSON.toJsonTree(row));}}
            if(!found.containsAll(required))return;
            JsonObject display=null;
            if(songAV(r)){for(var draw:draws)if(!warlockAVSongSceneMatches(draw.getAsJsonObject()))return;}
            else{display=FeedbackWarlockAVSharedObserver.displayReceipt(frame);if(!warlockAVDisplayMatches(display,frame,serial))return;}
            var join=new JsonObject();join.addProperty("actual_owner",mc.player.getId());join.addProperty("actual_paid_parent",r.avParent);join.addProperty("actual_event",r.avEvent);
            join.addProperty("actual_pose_frame",frame);join.addProperty("sourceReceiptFrame",serial);join.addProperty("actual_post_composition_receipt_serial",number(latest,"serial"));
            join.add("actual_normal_shared_draws",draws);join.add("actual_domain_material_raster_receipts",submissions);
            if(songAV(r)){join.addProperty("actual_display_policy","SOURCE_ALPHA_DIRECT_SCENE");join.add("actual_source_alpha_scene_draw",draws.get(0).deepCopy());join.addProperty("HDR_clear_resolve_color_copy_required",false);}
            else join.add("actual_HDR_display_return",display);
            if(songAV(r)){
                var source=draws.get(0).getAsJsonObject();
                join.addProperty("actual_photo_source_age_fraction",source.get("elapsed").getAsFloat()/source.get("lifetime").getAsFloat());
                join.addProperty("photo_selection_policy","middle_40_to_60_percent_of_actual_record_life; test_capture_choice_not_native_emitter_phase");
            }
            join.addProperty("FBO_PS_textures_geometry_are_actual_bound_host_objects",true);join.addProperty("pixel_or_source_fidelity_accepted",false);
            r.avPhotoJoin=join;r.avPhotoRequested=true;capture(mc,r.spec.id()+"-actual-shared-AV");
        }catch(ReflectiveOperationException|RuntimeException error){warlockAVCoverage(r,"actual_completed_shared_receipt_photo_join: "+error);}
    }
    private static boolean warlockAVSongSceneMatches(JsonObject row){
        return row!=null&&row.has("actual_direct_scene_color_attachment_matches_input_scene")
            &&row.get("actual_direct_scene_color_attachment_matches_input_scene").getAsBoolean()
            &&row.get("actual_pass_defaults").getAsInt()==0x8182C082&&row.get("actual_pass_override").getAsInt()==0x00008F00
            &&row.get("shared_original_draw_returned_normally").getAsBoolean();
    }
    private static boolean warlockAVDisplayMatches(JsonObject display,long frame,long serial){
        return display!=null&&display.get("actual_pose_frame").getAsLong()==frame&&display.get("sourceReceiptFrame").getAsLong()==serial
            &&display.get("mode").getAsString().equals("EVENT_HDR_DISPLAY")&&display.get("resolve_returned_normally").getAsBoolean()
            &&display.get("color_copy_returned_normally").getAsBoolean();
    }
    private static void requireWarlockAV(Run r){
        var expected=GuardianMotionFeedbackFixture.bodyExpected(r.spec);
        if(r.avRequest<0||r.avParent<=0||!r.paid||r.avDuration!=expected.duration()||!r.avClientAction)warlockAVCoverage(r,"ordinary_actual_paid_authority_and_client_action_missing");
        if(expected.airborne()&&(!r.avAirRequest||!r.avLanded))warlockAVCoverage(r,"Phoenix_actual_air_request_and_landing_missing");
        if(r.avEvent<=0||r.avEvent!=r.avSourceEvent)warlockAVCoverage(r,"actual_event_not_joined_to_one_paid_cast");
        if(daybreakAV(r)){
            if(r.avDrawCount.getOrDefault("80C346CD",0)==0)warlockAVCoverage(r,"actual_paid_W15_particle_raster_missing");
            if(r.avDaybreakNaturalRetired<0)warlockAVCoverage(r,"actual_W15_retirement_before_cancel_missing");
            if(r.avPhotoJoin==null||SHOTS.asList().stream().noneMatch(v->{var shot=v.getAsJsonObject();return shot.get("case").getAsString().equals(r.spec.id())
                &&shot.get("actual_frame").getAsLong()==r.avPhotoJoin.get("actual_pose_frame").getAsLong();}))warlockAVCoverage(r,"actual_W15_same_frame_photo_missing");
            if(r.avExit<0||r.avRelease<0||r.cancelRequest<0||r.avTailClean<2)warlockAVCoverage(r,"actual_Daybreak_exit_and_W15_release_missing");
            for(var reason:r.avCoverage)r.fail("warlock_AV_raw_coverage: "+reason.getAsString());
            return;
        }
        if(!r.avLatest.keySet().containsAll(warlockAVMaterials(r)))warlockAVCoverage(r,singleRecordAV(r)?"actual_own_"+ownAVName(r)+"_program_material_consumer_missing":"actual_three_program_material_consumers_missing");
        if(singleRecordAV(r)&&r.avDaybreakNaturalRetired<0)warlockAVCoverage(r,"actual_"+ownAVName(r)+"_natural_retirement_before_normal_cancel_missing");
        if(singleRecordAV(r)&&(r.avDaybreakMaximumBirths!=1||r.avDaybreakStates.size()!=1||r.avDaybreakBirths.isEmpty()))
            warlockAVCoverage(r,"actual_"+ownAVName(r)+"_one_birth_one_state_observation_missing");
        if(r.avPhotoJoin==null||SHOTS.asList().stream().noneMatch(v->{var shot=v.getAsJsonObject();return shot.get("case").getAsString().equals(r.spec.id())
            &&shot.get("actual_frame").getAsLong()==r.avPhotoJoin.get("actual_pose_frame").getAsLong();}))warlockAVCoverage(r,"one_actual_same_frame_shared_AV_photo_missing");
        if(songAV(r)){
            if(r.avPhotoJoin==null||!r.avPhotoJoin.has("actual_source_alpha_scene_draw")||!warlockAVSongSceneMatches(r.avPhotoJoin.getAsJsonObject("actual_source_alpha_scene_draw")))
                warlockAVCoverage(r,"same_frame_original_Song_alpha_scene_draw_missing");
        }else if(r.avPhotoJoin==null||!r.avPhotoJoin.has("actual_HDR_display_return")
            ||!warlockAVDisplayMatches(r.avPhotoJoin.getAsJsonObject("actual_HDR_display_return"),r.avPhotoJoin.get("actual_pose_frame").getAsLong(),r.avPhotoJoin.get("sourceReceiptFrame").getAsLong()))
            warlockAVCoverage(r,"same_frame_normal_HDR_resolve_and_color_copy_missing");
        if(r.avExit<0||r.avRelease<0||r.avTailClean<2||expected.slot()==3&&r.cancelRequest<0)warlockAVCoverage(r,"normal_action_exit_release_and_exact_source_tail_missing");
        for(var reason:r.avCoverage)r.fail("warlock_AV_raw_coverage: "+reason.getAsString());
    }
    private static JsonObject warlockAVReceipt(Run r){
        var row=new JsonObject();row.addProperty("maximum_total_ticks_including_prepare",120);row.addProperty("screenshots_maximum",1);
        row.addProperty("actual_request",r.avRequest);row.addProperty("actual_paid_parent",r.avParent);row.addProperty("actual_event",r.avEvent);row.addProperty("actual_shared_source_event",r.avSourceEvent);
        row.addProperty("actual_initial_action_start",r.avStart);row.addProperty("actual_initial_action_duration",r.avDuration);row.addProperty("actual_client_action_seen",r.avClientAction);
        row.addProperty("actual_air_request",r.avAirRequest);row.addProperty("actual_landed",r.avLanded);row.addProperty("actual_initial_action_exit",r.avExit);
        row.addProperty("authority_grounded_observation","server_fixture_first_matching_paid_authority_state");row.addProperty("acceptance_instant_grounded_sampled",false);
        row.addProperty("normal_cancel_request",r.cancelRequest);row.addProperty("normal_release",r.avRelease);row.addProperty("actual_clean_tail_ticks",r.avTailClean);
        row.add("actual_paid_authority_and_roaming",r.avAuthority);row.add("actual_shared_draws_bounded_first_four_per_material",r.avDraws);row.add("actual_draw_count_by_material",GSON.toJsonTree(r.avDrawCount));
        row.add("same_frame_three_program_material_photo_join",r.avPhotoJoin==null?JsonNull.INSTANCE:r.avPhotoJoin);row.add("actual_exact_event_tail",r.avTail);row.add("raw_coverage",r.avCoverage);
        row.addProperty("coverage_complete",r.avCoverage.isEmpty());row.addProperty("coverage_gap_is_production_failure",false);row.addProperty("outcome",r.avCoverage.isEmpty()?"LOGIC_OBSERVED_VISUAL_PENDING":"INCONCLUSIVE_COVERAGE");
        row.addProperty("fixture_cleanup_requested",r.avCleanupRequested);row.addProperty("visual_acceptance",false);row.addProperty("shader_replay_or_extra_draw",false);
        row.addProperty("body_heal_grip_aim_or_old_Iris_renderer_retested",false);
        if(daybreakAV(r)){
            row.addProperty("actual_required_sequence","80C348B1");row.addProperty("actual_required_work",15);
            row.addProperty("actual_required_particle","80C34809");row.addProperty("actual_required_raster","80C346CD");
            row.addProperty("actual_W15_retired_before_cancel",r.avDaybreakNaturalRetired);
        }
        if(songAV(r)){row.add("actual_required_materials",GSON.toJsonTree(warlockAVMaterials(r)));
            row.addProperty("actual_required_phase","super_start");row.addProperty("actual_required_particle","80C3470F");row.addProperty("actual_required_program","80C3470D");
            row.addProperty("actual_source_record_rows",6);row.addProperty("actual_source_record_float_count",24);
            row.addProperty("actual_maximum_exact_binding_live_births",r.avDaybreakMaximumBirths);row.addProperty("actual_distinct_binding_state_objects",r.avDaybreakStates.size());
            row.addProperty("actual_source_natural_retired_tick_before_cancel",r.avDaybreakNaturalRetired);row.add("actual_source_natural_tail_before_cancel",r.avDaybreakNaturalTail);
            row.add("actual_single_binding_birth_observations",r.avDaybreakBirths);row.addProperty("3470E_VS_semantic_layout","EXACT_3470E_VS_READER");
            row.addProperty("3470E_VS_field_map_sha256","cae3df79c8964b9cf764376d7767cdaac7bc6769a68bcd76a2ca247e46e1f19c");
            row.addProperty("actual_display_policy","SOURCE_ALPHA_DIRECT_SCENE");row.addProperty("HDR_clear_resolve_color_copy_required",false);
            row.addProperty("photo_requires_actual_bank1_necessary_visibility_gate",true);row.addProperty("bank1_gate_is_not_full_opacity_or_pixel_proof",true);
            row.addProperty("native_source_phase_or_emitter_start_recovered",false);}
        return row;
    }
    private static boolean warlockBody(Run r){return r!=null&&r.spec.kind().equals("warlock_body");}
    private static boolean nextWarlockBody(Run r){return r!=null&&GuardianMotionFeedbackFixture.nextBodyCase(r.spec);}
    private static void bodyCoverage(Run r,String reason){r.wbCoverage.add(reason);}
    private static int captureLimit(){
        if(!selectedIndices.isEmpty()&&selectedIndices.stream().allMatch(i->GuardianMotionFeedbackFixture.nextBodyCase(GuardianMotionFeedbackFixture.CASES.get(i))))return 6;
        for(int i:selectedIndices)if(GuardianMotionFeedbackFixture.CASES.get(i).kind().equals("warlock_body"))return 10;
        return 22;
    }
    private static boolean warlockBodyProbeInstalled(){
        try{return WarlockBodyProbeInstalled.class.isAssignableFrom(Class.forName(
            "com.atlanticpho.destiny2mod.compat.playeranimator.animation.GuardianLocomotionAnimation",false,NativeGuardianGroundPose.class.getClassLoader()));}
        catch(ClassNotFoundException|LinkageError error){return false;}
    }
    private static void warlockBodyTick(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now,int age){
        mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);keys(mc,false,false,false,false,false);
        if(s==null||s.index()!=r.index||s.body()==null)return;
        var expected=GuardianMotionFeedbackFixture.bodyExpected(r.spec);var actual=s.body();
        long wantedInventory=expected.action()==31?0:r.spec.superHash();
        boolean selected=actual.guardian().equals("WARLOCK")&&actual.element().equals(expected.element())
            &&actual.choice()==expected.choice()&&actual.selectedInventory()==wantedInventory;
        var clientLoadout=com.atlanticpho.destiny2mod.client.GuardianSkillClient.loadout;
        boolean clientReady=clientLoadout!=null&&clientLoadout.guardianClass()==com.atlanticpho.destiny2mod.armor.GuardianClass.WARLOCK.ordinal()
            &&com.atlanticpho.destiny2mod.client.GuardianSkillClient.elementalLoadout!=null
            &&com.atlanticpho.destiny2mod.client.GuardianSkillClient.elementalLoadout.guardianClass()==com.atlanticpho.destiny2mod.armor.GuardianClass.WARLOCK
            &&com.atlanticpho.destiny2mod.client.GuardianSkillClient.element().getSerializedName().equals(expected.element())&&(expected.slot()==0?clientLoadout.classAbility():clientLoadout.superType())==expected.choice();
        if(!selected){r.fail("warlock_body_actual_server_selection_differs");return;}
        if(r.wbRequest<0){
            if(!clientReady||r.wbCameraFrames<3||age<6)return;
            if(expected.airborne()||r.spec.id().endsWith("_air")){
                if(r.wbJumpActor<0){r.wbJumpActor=mc.player.tickCount;input("warlock_body_real_ground_jump",now);}
                keys(mc,false,false,mc.player.tickCount-r.wbJumpActor<2,false,false);
                if(mc.player.onGround()||s.grounded())return;
                r.wbRequestAir=true;
            }
            if(nextWarlockBody(r)&&!expected.airborne()&&(!mc.player.onGround()||!s.grounded()))return;
            r.wbRequestServerGrounded=s.grounded();r.wbRequestClientGrounded=mc.player.onGround();
            NetworkHandler.sendToServer(new AbilityRequestPacket(expected.slot()));r.wbRequest=now;input("warlock_body_normal_slot"+expected.slot(),now);return;
        }
        var accepted=actual.accepted();
        if(accepted==null)return;
        boolean paid=expected.payment().equals("CLASS")?actual.cooldownNow()>actual.cooldownBefore():actual.chargeNow()<actual.chargeBefore();
        if(accepted.action()!=expected.action()||accepted.duration()!=expected.duration()||accepted.owner()!=mc.player.getId()
            ||!actual.payment().equals(expected.payment())||!paid){r.fail("warlock_body_paid_authority_parameters_differ");return;}
        if(r.wbIdentity==0){r.wbIdentity=accepted.identity();r.wbStart=accepted.start();r.wbFirstAuthorityObservedGrounded=actual.firstAuthorityObservedGrounded();r.paid=true;input("warlock_body_actual_paid_packet",now);}
        else if(r.wbIdentity!=accepted.identity())r.fail("warlock_body_accepted_identity_replaced");
        if(r.wbServer.size()<24&&s.tick()!=r.wbLastServer&&(r.wbServer.size()<4||s.tick()%3==0)){
            r.wbLastServer=s.tick();var row=GSON.toJsonTree(actual).getAsJsonObject();row.addProperty("actual_server_tick",s.tick());r.wbServer.add(row);
        }
        var packet=actual.current();boolean serverEnded=s.tick()>=accepted.start()+accepted.duration()
            &&(packet==null||packet.action()!=expected.action()||packet.identity()!=accepted.identity());
        boolean clientEnded=GuardianActionClient.actionKind(mc.player)!=expected.action()||GuardianActionClient.actionInstance(mc.player)!=accepted.identity();
        if(serverEnded&&clientEnded&&r.wbExit<0){r.wbExit=now;input("warlock_body_natural_action_exit",now);}
        if(nextWarlockBody(r)&&r.wbIdentity>0)warlockBodyLifecycle(mc,r,s,now);
        if(r.wbExit<0||now-r.wbExit<8)return;
        if(nextWarlockBody(r)){warlockBodyNextHandoff(mc,r,s,now);return;}
        if(expected.action()==31){
            if(packet!=null&&packet.action()==32&&GuardianActionClient.actionKind(mc.player)==32){r.wbHandoff=true;if(r.wbFinished<0)r.wbFinished=now;}
            return;
        }
        var nativeState=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(mc.player);
        var held=mc.player.getMainHandItem();
        boolean sameItem=intendedFixtureItem(held,r.spec.item())
                &&held.getItem()==BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(s.item()))
                &&s.instance().equals(com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(held));
        if(expected.action()==81&&r.wbCancel<0){
            r.wbSongGunCoexists|=nativeState!=null&&!nativeState.consumesWeapons()&&!s.replacesHeldGun()
                &&!GuardianActionClient.hideHeld(mc.player)&&sameItem;
        }
        if(NativeSolarSixFxClientObserver.enabled()&&expected.action()==81&&r.wbCancel<0){
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            if(nativeState==null){r.fail("song_paid_parent_ended_before_actual_attacks");return;}
            if(r.sixSongPrimary<0){NetworkHandler.sendToServer(new AbilityRequestPacket(2));r.sixSongPrimary=now;input("song_actual_primary_slot2_same_paid_parent",now);return;}
            if(r.sixSongSecondary<0){
                if(now-r.sixSongPrimary<35)return;
                NetworkHandler.sendToServer(new AbilityRequestPacket(1));r.sixSongSecondary=now;input("song_actual_secondary_slot1_same_paid_parent",now);return;
            }
            if(now-r.sixSongSecondary<50||!NativeSolarSixFxClientObserver.secondaryRetired(r.spec.id())&&now-r.sixSongSecondary<130)return;
            NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.wbCancel=now;input("song_normal_slot3_after_actual_secondary_lifecycle",now);return;
        }
        if((expected.action()==81||expected.action()==100)&&r.wbCancel<0){
            NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.wbCancel=now;input("warlock_body_existing_slot3_super_cancel_after_natural_body_exit",now);return;
        }
        if(sameItem&&s.busy()==0&&!s.replacesHeldGun()&&nativeState==null&&!GuardianActionClient.hideHeld(mc.player)){
            r.wbHandoff=true;if(r.wbFinished<0)r.wbFinished=now;
        }
    }
    /** Observes the arguments/result of the real Composition call exactly once. */
    public static void warlockBodyComposed(AbstractClientPlayer player,GuardianActionDefinitions.Definition definition,
        GuardianMotionClips.Clip clip,String bone,TransformType type,GuardianActionPlayback.Sample sample,Vec3f result,float partial){
        TitanSmallAbilityFeedback.skinConsumed(player,clip,bone,type,sample,result);
        if(nextWarlockBody(current)){
            try{warlockBodyComposedObserved(player,definition,clip,bone,type,sample,result,partial);}
            catch(Throwable error){bodyCoverage(current,"actual_composition_observer_failed: "+error);}return;
        }
        warlockBodyComposedObserved(player,definition,clip,bone,type,sample,result,partial);
    }
    private static void warlockBodyComposedObserved(AbstractClientPlayer player,GuardianActionDefinitions.Definition definition,
        GuardianMotionClips.Clip clip,String bone,TransformType type,GuardianActionPlayback.Sample sample,Vec3f result,float partial){
        var mc=Minecraft.getInstance();var r=current;
        if(!enabled()||!warlockBody(r)||r.ready<0||r.wbIdentity<=0||player!=mc.player||IrisShadowPass.active()
            ||mc.options.getCameraType().isFirstPerson()||definition.action()!=GuardianMotionFeedbackFixture.bodyExpected(r.spec).action()
            ||GuardianActionClient.actionInstance(player)!=r.wbIdentity||clip==null||!sample.active()||sample.weight()<=0)return;
        var expected=GuardianMotionFeedbackFixture.bodyExpected(r.spec);
        if(!definition.clip().equals(expected.clip())||!definition.mode().name().equals(expected.mode())){r.fail("warlock_body_actual_composition_clip_or_mode_differs");return;}
        if(r.wbClip==null)r.wbClip=clip;else if(r.wbClip!=clip){r.fail("warlock_body_actual_clip_object_changed");return;}
        float elapsed=GuardianActionClient.actionTime(player,partial);
        double source=Math.min(Math.max(0,elapsed)/expected.duration(),1)*(definition.mode()==GuardianActionPlayback.Mode.ONCE?clip.length():clip.lastKeyTick());
        r.wbClockError=Math.max(r.wbClockError,Math.abs(source-sample.time()));
        if(r.wbClockError>.003)r.fail("warlock_body_actual_consumed_source_clock_differs");
        r.wbConsumedFrame=GuardianPoseSockets.frame();r.wbElapsed=elapsed;
        bodyConsumed(player,clip,bone,type,sample,result);
    }
    private static void warlockBodyRendered(Minecraft mc,Run r,AbstractClientPlayer player,PlayerModel<?> model){
        long frame=GuardianPoseSockets.frame();if(r.wbConsumedFrame!=frame||r.wbLastFrame==frame||r.wbClip==null)return;
        var bones=r.actualSkinPoses.getOrDefault(r.wbClip,Set.of());
        if(r.skinPoseFrame!=frame||!bones.containsAll(Set.of("head","torso","leftArm","rightArm","leftLeg","rightLeg")))return;
        r.wbLastFrame=frame;if(r.wbFrames.size()<24)r.wbFrames.add(frame);
        for(float time:r.actualSkinPoseTimes.getOrDefault(r.wbClip,Set.of()))if(r.wbTimes.size()<24)r.wbTimes.add(time);
        double armor=aimArmorError(mc,player,model);
        if(Double.isFinite(armor)){if(r.wbArmorFrames.size()<24)r.wbArmorFrames.add(frame);r.wbArmorError=Math.max(r.wbArmorError,armor);if(armor>.005)r.fail("warlock_body_actual_final_skin_iron_armor_rotations_diverged");}
        var row=new JsonObject();row.addProperty("actual_owner",player.getId());row.addProperty("actual_render_frame",frame);
        row.addProperty("actual_identity",r.wbIdentity);row.addProperty("actual_action",GuardianActionClient.actionKind(player));
        row.addProperty("actual_clip",GuardianMotionFeedbackFixture.bodyExpected(r.spec).clip());row.addProperty("actual_clip_object",System.identityHashCode(r.wbClip));
        row.addProperty("actual_elapsed_ticks",r.wbElapsed);row.add("actual_consumed_source_times",GSON.toJsonTree(r.actualSkinPoseTimes.getOrDefault(r.wbClip,Set.of())));
        row.add("actual_skin_bones",GSON.toJsonTree(bones));row.addProperty("actual_iron_outer_model_observed",Double.isFinite(armor));
        if(Double.isFinite(armor))row.addProperty("actual_final_model_rotation_error",armor);
        row.addProperty("actual_hideHeld_predicate",GuardianActionClient.hideHeld(player));row.addProperty("actual_item_cancel_consumer_observed",false);
        row.addProperty("actual_rigid_armor_joint_call_observed",false);row.addProperty("visual_acceptance",false);
        r.wbLatestPose=row;if(r.wbRender.size()<24)r.wbRender.add(row);
        var expected=GuardianMotionFeedbackFixture.bodyExpected(r.spec);int duration=expected.duration();
        if(nextWarlockBody(r)){
            String phase=r.wbElapsed<duration*.35f?"early":r.wbElapsed<duration*.70f?"middle":"late";
            if(!r.wbPhases.has(phase))r.wbPhases.add(phase,row.deepCopy());
            if(expected.socket())return; // exact pre-release prop/body join happens after all render callbacks
        }
        if(Double.isFinite(armor)&&r.wbElapsed>=duration*.35f&&r.wbElapsed<duration*.70f)r.wbPhotoFrame=frame;
    }
    private static void warlockBodyFrame(Minecraft mc,Run r,long frame){
        if(mc.getCameraEntity()==mc.player&&!mc.options.getCameraType().isFirstPerson()&&!IrisShadowPass.active())r.wbCameraFrames++;
        if(nextWarlockBody(r)&&GuardianMotionFeedbackFixture.bodyExpected(r.spec).socket()){
            var body=r.wbLatestPose;var prop=r.wbLatestProp;
            if(body!=null&&prop!=null&&body.get("actual_render_frame").getAsLong()==frame
                &&prop.get("actual_render_frame").getAsLong()==frame&&prop.get("actual_paid").getAsBoolean()
                &&!body.getAsJsonArray("actual_consumed_source_times").isEmpty()
                &&body.getAsJsonArray("actual_consumed_source_times").asList().stream().allMatch(t->Math.abs(t.getAsFloat()-prop.get("actual_source_time").getAsFloat())<.003)
                &&body.get("actual_identity").getAsLong()==prop.get("actual_identity").getAsLong()
                &&body.get("actual_action").getAsInt()==prop.get("actual_action").getAsInt()
                &&body.get("actual_owner").getAsInt()==prop.get("actual_owner").getAsInt()
                &&body.get("actual_iron_outer_model_observed").getAsBoolean()&&r.wbElapsed>=2&&r.wbElapsed<=6
                &&!com.atlanticpho.destiny2mod.client.NativeSkillReleaseClient.releaseReceived(mc.player,r.spec.superHash())){
                body.add("actual_pre_release_prop_submission",prop.deepCopy());r.wbPhotoFrame=frame;
            }
        }
        if(!r.wbPhoto&&r.wbPhotoFrame==frame&&r.wbLatestPose!=null){capture(mc,r.spec.id()+"-actual-body");r.wbPhoto=true;}
    }
    private static void requireWarlockBody(Run r){
        if(nextWarlockBody(r)){requireNextWarlockBody(r);return;}
        if(!r.paid||r.wbIdentity<=0||r.wbRequest<0)r.fail("warlock_body_real_paid_slot3_missing");
        if(!warlockBodyProbeInstalled())r.fail("warlock_body_composition_probe_not_installed_coverage_invalid");
        if(r.wbFrames.size()<3||r.wbTimes.size()<2||r.wbArmorFrames.size()<3)r.fail("warlock_body_actual_same_frame_skin_armor_coverage_missing");
        if(r.spec.id().endsWith("_air")&&(!r.wbRequestAir||r.wbRequestServerGrounded||r.wbRequestClientGrounded))r.fail("warlock_body_real_air_request_missing");
        if(r.wbExit<0||!r.wbHandoff)r.fail("warlock_body_natural_action_exit_or_scoped_handoff_missing");
        if(GuardianMotionFeedbackFixture.bodyExpected(r.spec).action()==81&&!r.wbSongGunCoexists)r.fail("warlock_body_Song_gun_not_restored_while_Song_remained");
        if(!NativeSolarSixFxClientObserver.enabled()&&(!r.wbPhoto||SHOTS.asList().stream().noneMatch(v->v.getAsJsonObject().get("case").getAsString().equals(r.spec.id()))))r.fail("warlock_body_actual_middle_pose_photo_missing");
    }
    /** Existing successful TP mesh callback only; never samples, draws or schedules. */
    private static void warlockBodyPropSubmitted(NativeSkillMeshRenderer.SustainedMeshDraw draw){
        var mc=Minecraft.getInstance();var r=current;
        if(!enabled()||!nextWarlockBody(r)||r.ready<0||r.wbIdentity<=0||mc.player==null||IrisShadowPass.active()
            ||!GuardianPoseSockets.worldPass()||mc.options.getCameraType().isFirstPerson()
            ||draw.ownerId()!=mc.player.getId()||draw.inventoryHash()!=r.spec.superHash()||draw.submittedVertices()<=0)return;
        var e=GuardianMotionFeedbackFixture.bodyExpected(r.spec);if(!e.socket())return;
        long frame=GuardianPoseSockets.frame();var nativeState=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(mc.player);
        if(draw.roaming()){
            if(e.action()==123&&r.wbExit>=0&&nativeState!=null&&nativeState.inventoryHash()==r.spec.superHash()&&nativeState.castId()==r.wbIdentity
                &&draw.bodyClip().equals(e.clip()))r.wbPostEntryPropHeld=true;
            return;
        }
        int action=GuardianActionClient.actionKind(mc.player);long identity=GuardianActionClient.actionInstance(mc.player);
        float elapsed=GuardianActionClient.actionTime(mc.player,mc.getTimer().getGameTimeDeltaPartialTick(false));
        if(action!=e.action()||identity!=r.wbIdentity||!draw.bodyClip().equals(e.clip())||elapsed<2||elapsed>6)return;
        boolean released=com.atlanticpho.destiny2mod.client.NativeSkillReleaseClient.releaseReceived(mc.player,r.spec.superHash());
        if(released)return;
        var row=new JsonObject();row.addProperty("actual_render_frame",frame);row.addProperty("actual_owner",draw.ownerId());
        row.addProperty("actual_inventory",draw.inventoryHash());row.addProperty("actual_identity",identity);row.addProperty("actual_action",action);
        row.addProperty("actual_binding_clip",draw.bodyClip());row.addProperty("actual_source_time",draw.sourceTime());
        row.addProperty("actual_paid",r.paid);row.addProperty("actual_elapsed_ticks",elapsed);
        row.addProperty("actual_releaseReceived",released);row.addProperty("actual_submitted_vertices",draw.submittedVertices());
        row.addProperty("actual_roaming",false);row.addProperty("actual_texture",draw.texture());row.addProperty("actual_hand",draw.hand());
        row.addProperty("visual_acceptance",false);r.wbLatestProp=row;
        if(r.wbProps.size()<12)r.wbProps.add(row.deepCopy());
    }
    private static void warlockBodyLifecycle(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now){
        if(now==r.wbLifecycleLast||r.wbLifecycle.size()>=16)return;
        // Keep room for exit/cancel/clear, not sixteen duplicate early observations.
        if(r.wbExit<0&&r.wbLifecycle.size()>=2)return;
        r.wbLifecycleLast=now;var row=new JsonObject();var state=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(mc.player);
        row.addProperty("actual_tick",now);row.addProperty("actual_server_tick",s.tick());row.addProperty("actual_body_identity",r.wbIdentity);
        row.addProperty("actual_server_body_action",s.body().current()==null?0:s.body().current().action());
        row.addProperty("actual_client_body_action",GuardianActionClient.actionKind(mc.player));row.addProperty("actual_busy",s.busy());
        row.addProperty("actual_replaces_gun",s.replacesHeldGun());row.addProperty("actual_hideHeld_predicate",GuardianActionClient.hideHeld(mc.player));
        row.addProperty("actual_client_inventory",state==null?0:state.inventoryHash());row.addProperty("actual_client_parent",state==null?0:state.castId());
        row.addProperty("actual_client_consumesWeapons",state!=null&&state.consumesWeapons());
        row.add("actual_server_roaming",GSON.toJsonTree(s.actualRoamingState()));row.addProperty("after_natural_body_exit",r.wbExit>=0);
        row.addProperty("after_normal_cancel",r.wbCancel>=0);r.wbLifecycle.add(row);
    }
    private static void warlockBodyNextHandoff(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now){
        var e=GuardianMotionFeedbackFixture.bodyExpected(r.spec);var state=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(mc.player);
        var server=s.actualRoamingState();var held=mc.player.getMainHandItem();
        boolean sameItem=intendedFixtureItem(held,r.spec.item())
            &&held.getItem()==BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(s.item()))
            &&s.instance().equals(com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(held));
        boolean sameParent=server!=null&&server.inventoryHash()==r.spec.superHash()&&server.castIdentity()==r.wbIdentity
            &&state!=null&&state.inventoryHash()==r.spec.superHash()&&state.castId()==r.wbIdentity;
        if(r.wbCancel<0&&e.handoff().equals("FIELD")){
            r.wbFieldGunCoexists|=sameParent&&!state.consumesWeapons()&&!s.replacesHeldGun()&&!GuardianActionClient.hideHeld(mc.player)&&sameItem&&s.busy()==0;
        }
        if(r.wbCancel<0&&e.handoff().equals("ROAMING")){
            r.wbParentHeld|=sameParent&&state.consumesWeapons()&&s.replacesHeldGun()&&sameItem;
        }
        if(r.wbCancel<0&&!e.handoff().equals("GUN")){
            // Cancel on the ordinary input even if body/prop/photo coverage was missing.
            // Never require the live paid parent to disappear before sending its cancel.
            if(server!=null&&server.inventoryHash()==r.spec.superHash()&&server.castIdentity()==r.wbIdentity){
                NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.wbCancel=now;
                input("warlock_body_existing_slot3_cancel_after_changed_entry",now);return;
            }
        }
        boolean expectedHandoff=e.handoff().equals("GUN")||e.handoff().equals("FIELD")&&r.wbFieldGunCoexists
            ||e.handoff().equals("ROAMING")&&r.wbParentHeld;
        if(expectedHandoff&&sameItem&&s.busy()==0&&!s.replacesHeldGun()&&state==null&&!GuardianActionClient.hideHeld(mc.player)){
            r.wbHandoff=true;if(r.wbFinished<0)r.wbFinished=now;
        }
    }
    private static void requireNextWarlockBody(Run r){
        var e=GuardianMotionFeedbackFixture.bodyExpected(r.spec);
        if(!r.paid||r.wbIdentity<=0||r.wbRequest<0)bodyCoverage(r,"ordinary_paid_slot"+e.slot()+"_not_accepted_or_not_observed");
        if(!warlockBodyProbeInstalled())bodyCoverage(r,"actual_Composition_probe_not_installed");
        if(r.wbFrames.size()<3||r.wbTimes.size()<2||r.wbArmorFrames.size()<3)bodyCoverage(r,"actual_same_frame_body_iron_coverage_missing");
        if(!r.wbPhases.has("middle")||!r.wbPhases.has("late"))bodyCoverage(r,"actual_middle_or_late_body_sample_missing");
        if(e.airborne()&&(!r.wbRequestAir||r.wbRequestServerGrounded||r.wbRequestClientGrounded))r.fail("warlock_body_real_air_request_missing");
        if(r.wbExit<0)bodyCoverage(r,"natural_changed_body_exit_not_observed");
        if(!r.wbHandoff)bodyCoverage(r,"expected_scoped_handoff_or_normal_clear_not_observed");
        if(e.handoff().equals("FIELD")&&!r.wbFieldGunCoexists)bodyCoverage(r,"Well_changed_entry_to_existing_gun_field_coexistence_not_observed");
        if(e.handoff().equals("ROAMING")&&!r.wbParentHeld)bodyCoverage(r,"expected_paid_parent_held_after_entry_not_observed");
        if(e.action()==123&&!r.wbPostEntryPropHeld)bodyCoverage(r,"Winter_post_entry_staff_submission_not_observed");
        if(e.socket()&&r.wbLatestProp==null)bodyCoverage(r,"elapsed2_to6_actual_pre_release_socket_submission_missing");
        if(!r.wbPhoto||SHOTS.asList().stream().noneMatch(v->v.getAsJsonObject().get("case").getAsString().equals(r.spec.id())))
            bodyCoverage(r,e.socket()?"pre_release_actual_same_frame_body_prop_photo_missing":"actual_middle_body_photo_missing");
    }

    private static boolean daybreak(Run r){return r!=null&&!r.spec.kind().equals("daybreak_motion")&&r.spec.kind().startsWith("daybreak_");}
    private static boolean maulHeavy(Run r){return r!=null&&r.spec.kind().equals("maul_heavy");}
    private static boolean maulCastMaterial(Run r){return r!=null&&r.spec.kind().equals("maul_cast_material");}
    private static void daybreakPhase(Run r,String phase,long now){r.daybreakPhase=phase;r.daybreakPhaseAt=now;input("daybreak_phase_"+phase,now);}
    private static boolean daybreakJumpInput(Minecraft mc,Run r,long now){
        // This branch first executes AFTER phase entry. Anchor the key hold to
        // its first actual player tick, never to the preceding phaseAt value.
        if(!r.daybreakJumpIssuedPhase.equals(r.daybreakPhase)){
            r.daybreakJumpIssuedPhase=r.daybreakPhase;r.daybreakJumpIssuedActorTick=mc.player.tickCount;
            input("daybreak_real_jump_key_two_actual_player_ticks_"+r.daybreakPhase,now);
        }
        return mc.player.tickCount-r.daybreakJumpIssuedActorTick<2;
    }
    private static void observeDaybreakServerRetirement(DaybreakTrial t,GuardianMotionFeedbackFixture.DaybreakState actual){
        for(var sample:actual.serverStages()){
            String key=sample.domain()+"/"+sample.tick()+"/"+sample.observation()+"/"+sample.identity();
            if(!t.serverStageChangesSeen.add(key))continue;
            if(sample.identity()==t.putIdentity&&t.putIdentity>0){
                t.serverPutDomain=sample.domain();t.actualServerStageChanges.add(GSON.toJsonTree(sample));
            }else if(t.putIdentity>0&&!t.serverPutDomain.isEmpty()&&sample.domain().equals(t.serverPutDomain)&&sample.domain().equals(t.inputServerDomain)
                &&sample.tick()>=t.inputLastObservedServerTick&&sample.tick()>=t.putStart){
                t.actualServerStageChanges.add(GSON.toJsonTree(sample));t.serverStageClearedAfterInput=true;
                if(t.stageRetired<0)t.stageRetired=sample.tick();
                t.serverRetiredBeforeDeadline|=sample.tick()<t.putStart+t.putDuration;
            }
        }
        t.interrupted=t.clientRetiredBeforeDeadline&&t.serverRetiredBeforeDeadline;
    }
    private static void observeDaybreakClient(Minecraft mc,Run r){
        var t=r.daybreakTrial;if(t==null||mc.player==null)return;
        long tick=mc.player.level().getGameTime();String domain=mc.player.level().dimension().location().toString();
        int action=GuardianActionClient.actionKind(mc.player);long identity=GuardianActionClient.actionInstance(mc.player);
        var motion=GuardianActionClient.motion(mc.player);t.clientReads++;
        if(action==262&&identity>0&&motion!=null){
            t.clientPutIdentity=identity;t.clientPutStart=motion.start();t.clientPutDuration=motion.duration();t.clientPutDomain=domain;
        }
        if(t.interrupt>=0&&t.clientPutIdentity==t.putIdentity&&!t.clientPutDomain.isEmpty()&&domain.equals(t.clientPutDomain)&&domain.equals(t.inputClientDomain)
            &&tick>=t.inputClientTick&&(action!=262||identity!=t.clientPutIdentity)){
            t.clientStageClearedAfterInput=true;if(t.clientStageRetired<0)t.clientStageRetired=tick;
            t.clientRetiredBeforeDeadline|=t.putActionEndSourceTick>=0&&t.putActionEndSourceTick<t.clientPutDuration;
        }
        if(t.actualClientStageReads.size()<24&&(action==262||t.interrupt>=0&&(!t.clientStageClearedAfterInput||tick<=t.clientStageRetired+2))){
            var row=new JsonObject();row.addProperty("client_tick",tick);row.addProperty("client_player_tick",mc.player.tickCount);row.addProperty("client_domain",domain);
            row.addProperty("actual_action",action);row.addProperty("actual_instance",identity);if(motion!=null){row.addProperty("actual_motion_start",motion.start());row.addProperty("actual_motion_duration",motion.duration());}
            row.addProperty("key_attack",mc.options.keyAttack.isDown());row.addProperty("key_use",mc.options.keyUse.isDown());row.addProperty("after_real_input_issued",t.interrupt>=0);t.actualClientStageReads.add(row);
        }
        t.interrupted=t.clientRetiredBeforeDeadline&&t.serverRetiredBeforeDeadline;
    }
    private static boolean throwActive(GuardianMotionFeedbackFixture.Snapshot s,int action){return s!=null&&s.throwAction()==action&&s.tick()>=s.throwStart()&&s.tick()<s.throwStart()+s.throwDuration();}
    private static boolean clientActionEnded(Minecraft mc,int action){return GuardianActionClient.actionKind(mc.player)!=action;}
    private static void daybreakRequest(Run r,GuardianMotionFeedbackFixture.Snapshot s,long now,String purpose){
        if(s==null||s.superCast()!=0||s.superCharge()!=FistsRules.CHARGE)return;
        var t=new DaybreakTrial(r.daybreakTrials.size()+1,purpose,now,s.tick());r.daybreakTrials.add(t);r.daybreakTrial=t;
        NetworkHandler.sendToServer(new AbilityRequestPacket(3));input("daybreak_actual_paid_slot3_"+purpose,now);daybreakPhase(r,"paid_initial",now);
    }
    private static boolean daybreakClean(Minecraft mc,GuardianMotionFeedbackFixture.Snapshot s){
        var d=s.daybreak();return d!=null&&s.superCast()==0&&!s.replacesHeldGun()&&s.busy()==0&&!d.ownSpeed()&&!d.ownJump()
            &&d.waitingParent()==0&&d.fireParent()==0&&aimReleased(mc,s);
    }
    private static void observeDaybreakServer(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now){
        var d=s.daybreak();if(d==null){r.fail("daybreak_actual_server_snapshot_missing");return;}
        if(r.daybreakSnapshots.size()<220&&(s.tick()%3==0||d.stageAction()==262||!d.alive())){var row=GSON.toJsonTree(s).getAsJsonObject();
            row.addProperty("client_tick",now);row.addProperty("driver_phase",r.daybreakPhase);row.addProperty("driver_cycle",r.daybreakCycle);
            row.addProperty("actual_client_action",GuardianActionClient.actionKind(mc.player));row.addProperty("actual_client_super",com.atlanticpho.destiny2mod.client.SuperClient.active(mc.player));r.daybreakSnapshots.add(row);}
        var t=r.daybreakTrial;if(t==null)return;
        if(d.paidValid()&&s.superHash()==2274196886L&&s.superCast()>0&&s.superCharge()<FistsRules.CHARGE){
            if(t.parent==0){t.parent=s.superCast();t.paidStart=d.paidStart();t.initialUntil=d.paidUntil();}
            if(s.superCast()!=t.parent)r.fail("daybreak_paid_parent_changed_within_trial_"+t.ordinal);
            t.until=d.paidUntil();if(t.until>t.initialUntil)r.fail("daybreak_equipment_extended_paid_lifetime_"+t.ordinal);
            if(!d.guardian().equals("WARLOCK")||!d.element().equals("SOLAR")||!d.mobility().equals("STRAFE_GLIDE"))r.fail("daybreak_fixture_selected_wrong_class_or_mobility");
        }
        for(var event:d.events()){
            if(event.tick()<t.requestServerTick||event.tick()>s.tick())continue;
            if(event.parent()!=0&&t.parent!=0&&event.parent()!=t.parent)continue;
            String key=event.kind()+"/"+event.instance()+"/"+event.entity();if(!t.eventsSeen.add(key))continue;t.events.add(GSON.toJsonTree(event));
            if(event.kind().equals("actual_authority_packet"))switch(event.action()){
                case 87,98->{if(t.initialInstance==0){t.initialInstance=event.instance();t.initialAction=event.action();t.initialStart=event.start();t.initialDuration=event.duration();}}
                case 261->{t.readyIdentity=event.instance();t.readyStart=event.start();t.readyDuration=event.duration();
                    t.readyNatural=t.initialStart>=0&&event.start()>=t.initialStart+t.initialDuration&&event.parent()==t.parent;}
                case 262->{t.putIdentity=event.instance();t.putStart=event.start();t.putDuration=event.duration();}
                case NativeDaybreakActions.FIRE,NativeDaybreakActions.FIRE_FOLLOWUP->{t.fires.add(event.instance());t.lastFireStart=event.start();}
                default->{if(t.readyIdentity>0&&event.start()>=t.readyStart&&event.start()<t.readyStart+t.readyDuration){t.newAction=true;t.replacementIdentity=event.instance();t.replacementAction=event.action();}}
            }
            if(event.kind().equals("actual_fire_release_transition"))t.releases.add(event.instance());
            if(event.kind().equals("actual_owned_projectile")&&event.instance()>0)t.projectiles.add(event.entity());
        }
        if(t.readyIdentity>0&&t.readyDuration!=12||t.putIdentity>0&&t.putDuration!=4)r.fail("daybreak_stage_original_duration_changed_"+t.ordinal);
        if(t.readyIdentity>0&&!t.readyNatural)r.fail("daybreak_READY_before_original_initial_end_or_wrong_parent_"+t.ordinal);
        if(t.initialInstance>0&&(t.initialDuration!=32||t.initialInstance!=t.parent&&t.parent>0))r.fail("daybreak_real_initial_identity_or_duration_wrong_"+t.ordinal);
        if(t.cancel>=0&&daybreakClean(mc,s)&&t.clean<0){t.clean=s.tick();input("daybreak_actual_paid_busy_attack_movement_clear_"+t.ordinal,now);}
        if(t.putIdentity>0&&d.stageIdentity()==t.putIdentity&&(s.superCast()!=0||s.busy()!=0||d.ownSpeed()||d.ownJump()||d.fireParent()!=0))
            r.fail("daybreak_PUT_AWAY_retained_gameplay_ownership_"+t.ordinal);
        if(t.interrupt>=0){
            observeDaybreakServerRetirement(t,d);
            if(t.ammoPeak<0)t.ammoPeak=s.ammo();else{if(s.ammo()<t.ammoPeak)t.ammoSpent+=t.ammoPeak-s.ammo();t.ammoPeak=s.ammo();}
            t.gunReload|=s.reloading();
            switch(t.interruptKind){
                case "shoot"->t.gunProof|=s.ammo()<t.ammoBefore||t.ammoSpent>0;
                case "ads"->t.gunProof|=s.gunAiming()&&s.gunAimingProgress()>0&&IClientPlayerGunOperator.fromLocalPlayer(mc.player).isAim();
                case "manual"->t.gunProof|=s.reloading();
                case "auto"->t.gunProof|=t.gunReload&&t.ammoSpent>0;
                case "draw","swap"->t.gunProof|=s.selected()==1&&mc.player.getInventory().selected==1&&s.drawCooldownMs()>0;
                case "charge"->{var charge=WeaponChargeInput.renderSnapshot(mc.player.getMainHandItem());if(charge!=null&&charge.fraction()>.05)t.chargeSeen=true;t.gunProof|=t.chargeSeen&&t.ammoSpent>0;}
            }
        }
        r.daybreakLastServer=s.tick();
    }
    private static boolean daybreakReadyFinished(Minecraft mc,GuardianMotionFeedbackFixture.Snapshot s,DaybreakTrial t){
        return t!=null&&t.parent>0&&t.readyNatural&&s.tick()>=t.readyStart+t.readyDuration&&s.busy()==0
            &&s.daybreak().stageIdentity()!=t.readyIdentity&&clientActionEnded(mc,261)&&clientActionEnded(mc,t.initialAction);
    }
    private static boolean daybreakFireActive(GuardianMotionFeedbackFixture.Snapshot snapshot){
        return snapshot!=null&&NativeDaybreakActions.isFire(snapshot.throwAction())&&throwActive(snapshot,snapshot.throwAction());
    }
    private static boolean daybreakFireFinished(Minecraft mc,GuardianMotionFeedbackFixture.Snapshot s,DaybreakTrial t,int count){
        return t.fires.size()>=count&&t.releases.size()>=count&&s.daybreak().fireIdentity()==0&&!daybreakFireActive(s)&&!NativeDaybreakActions.isFire(GuardianActionClient.actionKind(mc.player));
    }
    private static void daybreakCancel(Run r,GuardianMotionFeedbackFixture.Snapshot s,long now){
        var t=r.daybreakTrial;if(t.cancel>=0)return;t.cancel=now;t.earlyCancel=t.initialStart>=0&&s.tick()<t.initialStart+t.initialDuration;
        NetworkHandler.sendToServer(new AbilityRequestPacket(3));input("daybreak_real_normal_slot3_cancel_trial_"+t.ordinal,now);daybreakPhase(r,"normal_exit",now);
    }
    /** Real input edges interrupt the four-tick source visual. This deliberately
     * never calls the production interruption helper or an operator directly. */
    public static void beforeWeaponInput(Minecraft mc){
        if(done||!active||current==null||mc.level==null||mc.player==null||mc.isPaused()||mc.getOverlay()!=null)return;
        var r=current;var t=r.daybreakTrial;var s=GuardianMotionFeedbackFixture.snapshot();
        if(!daybreak(r)||r.ready<0||t==null||t.parent<=0||t.interrupt>=0||s==null||s.index()!=r.index||s.daybreak()==null)return;
        String kind=switch(r.spec.kind()){
            case "daybreak_ground"->r.daybreakStep==14&&t.ordinal==2?"shoot":"";
            case "daybreak_air"->r.daybreakStep==3?"ads":"";
            case "daybreak_interrupts"->r.daybreakStep==3?new String[]{"manual","auto","draw","swap"}[Math.min(r.daybreakCycle,3)]:"";
            case "daybreak_expiry"->(r.daybreakStep==1||r.daybreakStep==2)&&s.superCast()==0&&s.tick()>=t.initialUntil?"charge":"";
            default->"";
        };
        if(kind.isEmpty())return;
        var d=s.daybreak();long now=mc.level.getGameTime();var motion=GuardianActionClient.motion(mc.player);
        long actualIdentity=GuardianActionClient.actionInstance(mc.player);
        boolean immediateGround=r.spec.kind().equals("daybreak_ground")&&t.ordinal==2;
        if(GuardianActionClient.actionKind(mc.player)!=262||actualIdentity<=0||motion==null||motion.duration()!=4
            ||now<motion.start()||now>=motion.start()+motion.duration()
            ||com.atlanticpho.destiny2mod.client.SuperClient.active(mc.player))return;
        if(immediateGround){
            // The accepted action plus its actual server parent metadata is
            // sufficient. Waiting for a second fixture snapshot costs this
            // four-tick stage another network round trip.
            if(com.atlanticpho.destiny2mod.client.render.NativeDaybreakHeldOwner.acceptedParent(mc.player.getId(),actualIdentity)!=t.parent)return;
        }else if(d.stageParent()!=t.parent||d.stageIdentity()!=actualIdentity||d.stageAction()!=262
            ||s.tick()<d.stageStart()||s.tick()>=d.stageStart()+d.stageDuration())return;
        // Capture the real short stage before the ordinary input consumer clears it.
        t.putIdentity=actualIdentity;t.putStart=motion.start();t.putDuration=motion.duration();
        observeDaybreakClient(mc,r);
        if(r.spec.kind().equals("daybreak_expiry")&&r.daybreakStep==1){
            t.cancel=t.initialUntil;daybreakPhase(r,"actual_natural_expiry",now);r.daybreakStep=2;
        }
        t.interrupt=now;t.interruptKind=kind;t.interruptionCoverage="requested_in_actual262_window";t.ammoBefore=s.ammo();t.ammoPeak=s.ammo();
        t.inputClientTick=now;t.inputClientActorTick=mc.player.tickCount;t.inputDispatchPhase="ClientTickEvent.Pre";
        t.inputClientDomain=mc.player.level().dimension().location().toString();
        t.inputLastObservedServerTick=s.tick();t.inputServerDomain=d.dimension();
        input("daybreak_actual_262_"+t.putIdentity+"_real_weapon_"+kind+"_before_Post_consumer",now);
        if(kind.equals("manual"))KeyMapping.click(com.atlanticpho.destiny2mod.client.input.ShootInputHandler.RELOAD_KEY.getKey());
        if(kind.equals("draw")||kind.equals("swap")){mc.player.getInventory().selected=1;mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket(1));}
        daybreakWeaponKeys(mc,t,now,kind);
    }
    private static void daybreakWeaponKeys(Minecraft mc,DaybreakTrial t,long now,String kind){
        long elapsed=now-t.interrupt;
        if(kind.equals("shoot")||kind.equals("auto"))keys(mc,false,false,false,elapsed<2,false);
        if(kind.equals("ads"))keys(mc,false,false,false,false,elapsed<10);
        if(kind.equals("charge")){
            var charge=WeaponChargeInput.renderSnapshot(mc.player.getMainHandItem());boolean hold=!t.chargeSeen||charge!=null&&charge.fraction()<.999f;
            // A finite real charge hold, followed by the ordinary release edge.
            keys(mc,false,false,false,hold&&elapsed<65,false);
        }
    }
    private static boolean daybreakInterrupt(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now,String kind){
        var t=r.daybreakTrial;var d=s.daybreak();
        if(t.interrupt<0){
            if(t.putIdentity>0&&s.tick()>=t.putStart+t.putDuration&&d.stageIdentity()!=t.putIdentity
                &&GuardianActionClient.actionKind(mc.player)!=262&&daybreakClean(mc,s)){
                if(!t.inputWindowMissed){
                    t.inputWindowMissed=true;t.interruptKind=kind;
                    t.interruptionCoverage="not_covered_actual262_window_ended_before_input";
                    input("daybreak_"+kind+"_input_not_executed_actual262_window_already_ended",now);
                }
                return true; // Advance remaining trials; final assertion retains this unexecuted failure.
            }
            // The Pre hook issues this edge before ShootInputHandler's HIGHEST Post.
            return false;
        }
        long elapsed=now-t.interrupt;daybreakWeaponKeys(mc,t,now,kind);
        boolean queueFinished=!s.reloading()&&s.drawCooldownMs()<=0&&(!kind.equals("ads")||!s.gunAiming()&&s.gunAimingProgress()<=1e-5);
        return t.gunProof&&t.clientStageClearedAfterInput&&t.serverStageClearedAfterInput&&t.clean>=0&&queueFinished&&elapsed>=12;
    }
    private static boolean daybreakOriginalPutAwayObserved(Run r,DaybreakTrial t){
        for(var value:r.daybreakRender){var row=value.getAsJsonObject();
            if(row.get("action").getAsInt()==262&&row.get("actual_action_instance").getAsLong()==t.putIdentity
                &&row.has("same_frame_actual_source_sword_submitted_passes")&&row.get("same_frame_actual_source_sword_submitted_passes").getAsInt()>0
                &&row.get("actual_source_sword_model").getAsString().equals("80C34CE1")
                &&row.get("actual_source_sword_paid_parent").getAsLong()==t.parent
                &&row.get("same_frame_skin_armor_sword").getAsBoolean())return true;
        }
        return false;
    }
    /** Natural visual coverage has no competing weapon input. Its original
     * deadline and actual client/server exits are observed independently. */
    private static boolean daybreakNaturalPutAway(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now){
        var t=r.daybreakTrial;if(t.putIdentity<=0)return false;var d=s.daybreak();
        for(var sample:d.serverStages()){
            String key=sample.domain()+"/"+sample.tick()+"/"+sample.observation()+"/"+sample.identity();
            if(!t.serverStageChangesSeen.add(key))continue;
            if(sample.identity()==t.putIdentity){t.serverPutDomain=sample.domain();t.actualServerStageChanges.add(GSON.toJsonTree(sample));}
            else if(sample.identity()==0&&sample.tick()>=t.putStart&&!t.serverPutDomain.isEmpty()&&sample.domain().equals(t.serverPutDomain)){
                t.actualServerStageChanges.add(GSON.toJsonTree(sample));if(t.naturalServerRetired<0)t.naturalServerRetired=sample.tick();
            }
        }
        if(t.naturalClientRetired<0&&t.clientPutIdentity==t.putIdentity&&GuardianActionClient.actionKind(mc.player)!=262){
            t.naturalClientRetired=now;var row=new JsonObject();row.addProperty("client_tick",now);
            row.addProperty("client_domain",mc.player.level().dimension().location().toString());
            row.addProperty("actual_action",GuardianActionClient.actionKind(mc.player));row.addProperty("actual_instance",GuardianActionClient.actionInstance(mc.player));
            row.addProperty("after_real_input_issued",false);row.addProperty("natural_putaway_without_weapon_input",true);t.actualClientStageReads.add(row);
        }
        if(s.tick()<t.putStart+t.putDuration||t.naturalStopReceived<0||GuardianActionClient.actionKind(mc.player)==262
            ||d.stageIdentity()==t.putIdentity||!daybreakClean(mc,s))return false;
        if(t.naturalClientRetired<0||t.naturalServerRetired<0)
            r.fail("daybreak_trial_1_natural262_actual_client_or_server_expiry_not_observed");
        if(!daybreakOriginalPutAwayObserved(r,t))r.fail("daybreak_trial_1_natural262_original_material_skin_armor_consumer_not_observed");
        return true;
    }
    public static void daybreakNaturalActionEnd(net.minecraft.client.player.AbstractClientPlayer player){
        var r=current;
        if(r==null||!daybreak(r)||r.daybreakTrial==null
                ||player==null||player!=Minecraft.getInstance().player||GuardianActionClient.actionKind(player)!=262)return;
        var t=r.daybreakTrial;long identity=GuardianActionClient.actionInstance(player);
        if(t.putIdentity!=identity)return;
        var motion=GuardianActionClient.motion(player);
        if(motion!=null)t.putActionEndSourceTick=motion.elapsedTicks(player.level().getGameTime(),0);
        if(r.spec.kind().equals("daybreak_ground")&&t.ordinal==1&&t.naturalActionEndTick<0){
            t.naturalActionEndTick=player.level().getGameTime();t.naturalActionEndIdentity=identity;
        }
    }
    /** Reads the actual action immediately around delivery of this put-away's own STOP. */
    public static void daybreakNaturalStop(com.atlanticpho.destiny2mod.network.GuardianActionPacket packet,boolean before){
        var r=current;var mc=Minecraft.getInstance();
        if(r==null||!r.spec.kind().equals("daybreak_ground")||r.daybreakTrial==null||r.daybreakTrial.ordinal!=1
                ||mc.player==null||mc.player.getId()!=packet.entityId()
                ||packet.action()!=com.atlanticpho.destiny2mod.network.GuardianActionPacket.STOP)return;
        var t=r.daybreakTrial;
        if(t.putIdentity<=0||packet.instance()!=t.putIdentity||packet.start()!=t.putStart||t.naturalStopReceived>=0)return;
        int action=GuardianActionClient.actionKind(mc.player);long identity=GuardianActionClient.actionInstance(mc.player);
        if(before){
            t.naturalStopIdentity=packet.instance();t.naturalStopStart=packet.start();t.naturalStopPublished=packet.serverPublishedTick();
            t.actionBeforeStop=action;t.identityBeforeStop=identity;
        }else{
            t.naturalStopReceived=mc.level.getGameTime();t.actionAfterStop=action;t.identityAfterStop=identity;
        }
    }
    private static boolean daybreakPrepare(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now,String mode){
        if(!r.daybreakPreparationRequested){
            if(s.superCast()!=0||s.busy()!=0||s.reloading())return false;
            keys(mc,false,false,false,false,false);mc.player.getInventory().selected=0;mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket(0));
            r.daybreakPreparation=s.daybreak().preparation()+1;r.daybreakPreparationRequested=true;r.daybreakPreparedAt=now;
            mc.player.connection.sendCommand("d2motionfeedback daybreak_prepare "+mode);input("daybreak_fixture_prepare_next_real_cast_"+mode,now);return false;
        }
        return (!r.spec.kind().equals("daybreak_ground")||(s.grounded()&&mc.player.onGround()))
            &&s.daybreak().preparation()>=r.daybreakPreparation&&s.selected()==0&&mc.player.getInventory().selected==0
            &&s.instance().equals(com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(mc.player.getMainHandItem()))&&s.superCharge()==FistsRules.CHARGE
            &&s.drawCooldownMs()<=0&&now-r.daybreakPreparedAt>=4;
    }
    private static void daybreakComplete(Run r,long now){if(!r.daybreakDone){r.daybreakDone=true;r.daybreakFinish=now;daybreakPhase(r,"complete",now);}}
    private static void daybreakTick(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now,int age){
        r.contactCamera=mc.getCameraEntity()==mc.player&&!mc.options.getCameraType().isFirstPerson();
        keys(mc,false,false,false,false,false);if(s==null||s.daybreak()==null)return;
        switch(r.spec.kind()){
            case "daybreak_ground"->daybreakGroundTick(mc,r,s,now,age);
            case "daybreak_air"->daybreakAirTick(mc,r,s,now,age);
            case "daybreak_interrupts"->daybreakInterruptsTick(mc,r,s,now,age);
            case "daybreak_expiry"->daybreakExpiryTick(mc,r,s,now,age);
            case "daybreak_hard"->daybreakHardTick(mc,r,s,now,age);
        }
    }
    private static void daybreakGroundTick(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now,int age){
        var t=r.daybreakTrial;switch(r.daybreakStep){
            case 0->{if(age>=12){daybreakRequest(r,s,now,"ground_parallel_and_natural_putaway");if(r.daybreakTrial!=null)r.daybreakStep=1;}}
            case 1->{if(daybreakReadyFinished(mc,s,t)){r.daybreakStep=2;daybreakPhase(r,"ground_FIRE",now);}}
            case 2->{keys(mc,false,false,false,true,false);if(now-r.daybreakPhaseAt>=2){r.daybreakStep=3;daybreakPhase(r,"ground_FIRE_finish",now);}}
            case 3->{if(daybreakFireFinished(mc,s,t,1)){r.daybreakGroundFire=true;r.daybreakStep=4;daybreakPhase(r,"jump_before_GLIDE_then_FIRE",now);}}
            case 4->{keys(mc,false,false,daybreakJumpInput(mc,r,now),false,false);if(!s.grounded()&&!mc.player.onGround()){
                NetworkHandler.sendToServer(new GuardianJumpPacket());r.daybreakStep=5;daybreakPhase(r,"GLIDE_before_FIRE",now);}}
            case 5->{if(s.airAction()==38&&s.airCast()>0&&s.tick()>=s.airStart()&&s.tick()<s.airStart()+s.airDuration()
                &&t.lastFireStart>=0&&s.tick()>=t.lastFireStart+com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.profile(r.spec.superHash()).primaryCooldown()){
                r.daybreakFlight=s.airCast();r.daybreakFlightStart=s.airStart();r.daybreakFlightDuration=s.airDuration();r.daybreakStep=6;daybreakPhase(r,"FIRE_during_actual_GLIDE",now);}}
            case 6->{keys(mc,false,false,false,now-r.daybreakPhaseAt<2,false);if(daybreakFireFinished(mc,s,t,2)){
                NetworkHandler.sendToServer(new GuardianJumpPacket());r.daybreakStep=7;daybreakPhase(r,"actual_GLIDE_cancel_and_land",now);}}
            case 7->{if(s.grounded()&&mc.player.onGround()&&s.airCast()==0){r.daybreakStep=8;daybreakPhase(r,"jump_before_FIRE_then_GLIDE",now);}}
            case 8->{keys(mc,false,false,daybreakJumpInput(mc,r,now),false,false);if(!s.grounded()&&!mc.player.onGround()){
                r.daybreakStep=9;daybreakPhase(r,"FIRE_before_GLIDE",now);}}
            case 9->{
                int attempts=r.daybreakThirdFireInput.attempts();
                boolean fire=r.daybreakThirdFireInput.down(mc.player.tickCount,s.tick(),t.lastFireStart,
                    com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.profile(r.spec.superHash()).primaryCooldown(),
                    s.superCast()==t.parent&&s.daybreak().paidValid(),t.fires.size()>=3);
                if(r.daybreakThirdFireInput.attempts()!=attempts)input("daybreak_real_FIRE_before_GLIDE_key_attempt_"+r.daybreakThirdFireInput.attempts(),now);
                keys(mc,false,false,false,fire,false);if(daybreakFireActive(s)&&t.fires.size()>=3){
                NetworkHandler.sendToServer(new GuardianJumpPacket());r.daybreakStep=10;daybreakPhase(r,"actual_GLIDE_during_FIRE",now);}}
            case 10->{if(daybreakFireFinished(mc,s,t,3)&&r.daybreakGlideThenFire&&r.daybreakFireThenGlide){
                if(s.airCast()>0)NetworkHandler.sendToServer(new GuardianJumpPacket());daybreakCancel(r,s,now);r.daybreakStep=11;}}
            case 11->{if(daybreakNaturalPutAway(mc,r,s,now)){r.daybreakPreparationRequested=false;r.daybreakStep=12;daybreakPhase(r,"prepare_independent_262_shoot",now);}}
            case 12->{if(daybreakPrepare(mc,r,s,now,"shoot")){daybreakRequest(r,s,now,"independent_262_immediate_shoot");if(r.daybreakTrial!=t)r.daybreakStep=13;}}
            case 13->{if(t!=null&&t.parent>0&&s.daybreak().waitingParent()==t.parent
                &&s.tick()<t.initialStart+t.initialDuration){daybreakCancel(r,s,now);r.daybreakStep=14;}}
            case 14->{if(daybreakInterrupt(mc,r,s,now,"shoot"))daybreakComplete(r,now);}
        }
    }
    private static void daybreakAirTick(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now,int age){
        var t=r.daybreakTrial;switch(r.daybreakStep){
            case 0->{if(age>=10){r.daybreakStep=1;daybreakPhase(r,"actual_ground_jump_before_air_initial98",now);}}
            case 1->{keys(mc,false,false,daybreakJumpInput(mc,r,now),false,false);if(!s.grounded()&&!mc.player.onGround()){
                daybreakRequest(r,s,now,"air_initial98_and_ADS");if(r.daybreakTrial!=null)r.daybreakStep=2;}}
            case 2->{if(daybreakReadyFinished(mc,s,t)){daybreakCancel(r,s,now);r.daybreakStep=3;}}
            case 3->{if(daybreakInterrupt(mc,r,s,now,"ads"))daybreakComplete(r,now);}
        }
    }
    private static void daybreakInterruptsTick(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now,int age){
        String mode=new String[]{"manual","auto","draw","swap"}[Math.min(r.daybreakCycle,3)];var t=r.daybreakTrial;
        switch(r.daybreakStep){
            case 0->{if(age>=8&&daybreakPrepare(mc,r,s,now,mode)){daybreakRequest(r,s,now,"independent_262_"+mode);if(r.daybreakTrial!=t)r.daybreakStep=1;}}
            case 1->{if(t==null||t.parent==0)return;
                if(r.daybreakCycle==1){if(t.readyIdentity>0&&t.readyNatural&&s.daybreak().stageAction()==261
                    &&s.daybreak().stageIdentity()==t.readyIdentity&&s.daybreak().stageParent()==t.parent
                    &&s.tick()>=t.readyStart&&s.tick()<t.readyStart+t.readyDuration){
                    // Missing render evidence must fail acceptance without suppressing later real input trials.
                    daybreakCancel(r,s,now);r.daybreakStep=3;input("daybreak_actual_READY_seen_then_normal_cancel_before_empty_feed_auto_reload",now);}}
                else if(s.daybreak().waitingParent()==t.parent&&s.tick()<t.initialStart+t.initialDuration){daybreakCancel(r,s,now);r.daybreakStep=3;}}
            case 3->{if(daybreakInterrupt(mc,r,s,now,mode)){
                r.daybreakCycle++;if(r.daybreakCycle>=4)daybreakComplete(r,now);
                else{r.daybreakStep=0;r.daybreakPreparationRequested=false;daybreakPhase(r,"next_independent_paid_cast",now);}}}
        }
    }
    private static void daybreakExpiryTick(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now,int age){
        var t=r.daybreakTrial;switch(r.daybreakStep){
            case 0->{if(age>=8&&daybreakPrepare(mc,r,s,now,"charge")){daybreakRequest(r,s,now,"natural320_expiry_and_original_charge_queue");if(r.daybreakTrial!=null)r.daybreakStep=1;}}
            case 1->{if(t.parent>0&&s.superCast()==0&&s.tick()>=t.initialUntil){t.cancel=t.initialUntil; // Actual deadline, no cancellation input.
                daybreakPhase(r,"actual_natural_expiry",now);r.daybreakStep=2;}}
            case 2->{if(daybreakInterrupt(mc,r,s,now,"charge"))daybreakComplete(r,now);}
        }
    }
    private static void daybreakHardTick(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now,int age){
        var t=r.daybreakTrial;String reason=new String[]{"loadout","dimension","death"}[Math.min(r.daybreakCycle,2)];
        switch(r.daybreakStep){
            case 0->{if(age>=8&&s.daybreak().alive()&&daybreakPrepare(mc,r,s,now,"hard")){daybreakRequest(r,s,now,"hard_"+reason);if(r.daybreakTrial!=t)r.daybreakStep=1;}}
            case 1->{if(t==null||t.parent==0)return;
                boolean target=reason.equals("loadout")?s.daybreak().waitingParent()==t.parent:
                    reason.equals("dimension")?s.daybreak().stageAction()==261:daybreakReadyFinished(mc,s,t);
                if(target){if(reason.equals("death")){r.daybreakStep=2;daybreakPhase(r,"real_FIRE_before_death",now);}
                    else{t.hardInput=now;t.hardReason=reason;mc.player.connection.sendCommand("d2motionfeedback daybreak_lifecycle "+reason);input("daybreak_actual_"+reason+"_event",now);r.daybreakStep=3;}}}
            case 2->{keys(mc,false,false,false,now-r.daybreakPhaseAt<2,false);if(s.daybreak().fireIdentity()>0){
                t.hardInput=now;t.hardReason=reason;mc.player.connection.sendCommand("d2motionfeedback daybreak_lifecycle death");input("daybreak_actual_LivingDeathEvent_during_FIRE",now);r.daybreakStep=3;}}
            case 3->{var d=s.daybreak();boolean serverClear=s.superCast()==0&&s.busy()==0&&!s.replacesHeldGun()&&!d.ownSpeed()&&!d.ownJump()
                    &&d.waitingParent()==0&&d.stageIdentity()==0&&d.fireParent()==0;
                boolean event=reason.equals("loadout")?d.element().equals("ARC"):reason.equals("dimension")?!d.dimension().equals("minecraft:overworld"):!d.alive();
                if(event&&serverClear){t.clean=s.tick();if(t.putIdentity>0)r.fail("daybreak_hard_lifecycle_started_PUT_AWAY_"+reason);
                    if(reason.equals("dimension")){mc.player.connection.sendCommand("d2motionfeedback daybreak_lifecycle return");r.daybreakStep=4;}
                    else if(reason.equals("death")){if(!r.daybreakRespawnRequested){mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundClientCommandPacket(net.minecraft.network.protocol.game.ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));r.daybreakRespawnRequested=true;input("daybreak_real_PERFORM_RESPAWN_after_observed_death_cleanup",now);}r.daybreakStep=5;}
                    else{r.daybreakCycle++;r.daybreakPreparationRequested=false;r.daybreakStep=0;}}
            }
            case 4->{if(s.daybreak().dimension().equals("minecraft:overworld")&&mc.level.dimension().location().toString().equals("minecraft:overworld")){
                r.daybreakCycle++;r.daybreakPreparationRequested=false;r.daybreakStep=0;}}
            case 5->{if(s.daybreak().alive()&&mc.player.isAlive()&&daybreakClean(mc,s)&&s.daybreak().stageIdentity()==0){t.respawned=true;daybreakComplete(r,now);}}
        }
    }
    private static void maulCastCoverage(Run r,String reason){
        if(r.maulCastCoverage.size()<16&&r.maulCastCoverage.asList().stream().noneMatch(v->v.getAsString().equals(reason)))r.maulCastCoverage.add(reason);
    }
    private static void observeMaulCastServer(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now){
        if(r.superRequest>=0&&s.throwAction()==119&&s.throwCast()>0){
            if(r.geometryCast==0)r.geometryCast=s.throwCast();else if(r.geometryCast!=s.throwCast())maulCastCoverage(r,"server119_parent_changed");
            if(r.maulCastStart<0){r.maulCastStart=s.throwStart();r.maulCastDuration=s.throwDuration();}
            r.maulCastServerPaid119|=s.throwCast()==r.geometryCast&&s.superCharge()<FistsRules.CHARGE;
        }
        if(r.superRequest>=0&&s.superHash()==2747500760L&&s.superCast()>0&&s.superCharge()<FistsRules.CHARGE){
            if(r.geometryCast==0)r.geometryCast=s.superCast();else if(r.geometryCast!=s.superCast())maulCastCoverage(r,"roaming_parent_differs_from119");
        }
        int action=GuardianActionClient.actionKind(mc.player);
        if(r.superRequest>=0&&action==119){long actual=GuardianActionClient.actionInstance(mc.player);
            if(actual>0){if(r.geometryCast==0)r.geometryCast=actual;else if(r.geometryCast!=actual)maulCastCoverage(r,"client119_parent_differs_from_server");}
            if(r.maulCastClientSeen<0)r.maulCastClientSeen=now;
        }
        if(r.maulCastStart>=0&&r.maulCastDuration>0&&s.tick()>=r.maulCastStart+r.maulCastDuration&&action!=119&&r.maulCastDone<0)r.maulCastDone=now;
        if(r.cancelRequest>=0&&r.geometryRelease<0&&aimReleased(mc,s)){r.geometryRelease=now;input("maul_cast_material_normal_server_client_release",now);}
    }
    private static void maulCastMaterialTick(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now,int age){
        mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);if(mc.getCameraEntity()!=mc.player)mc.setCameraEntity(mc.player);
        r.contactCamera=true;keys(mc,false,false,false,false,false);
        if(r.superRequest<0){
            if(age>=12&&s!=null&&s.index()==r.index&&s.superCharge()==FistsRules.CHARGE&&s.superCast()==0
                &&s.grounded()&&s.verticalCollisionBelow()&&mc.player.onGround()&&GuardianActionClient.actionKind(mc.player)==0){
                r.maulCastFullChargeGround=true;NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.superRequest=now;input("maul_cast_material_one_real_full_charge_ground_slot3",now);}
            return;
        }
        if(r.cancelRequest<0&&r.maulCastDone>=0&&now-r.maulCastDone>=4&&s!=null&&s.index()==r.index&&r.geometryCast>0&&s.superCast()==r.geometryCast){
            NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.cancelRequest=now;input("maul_cast_material_normal_slot3_cancel_after_actual119_deadline",now);}
        if(r.geometryRelease>=0){
            try{boolean live=false;Object casts=field(NativeBurningMaulPresentation.class,"CASTS");
                if(!(casts instanceof Map<?,?> map)){maulCastCoverage(r,"actual_source_cast_map_unavailable");return;}
                for(var id:map.keySet())if(number(id,"owner")==mc.player.getId()&&number(id,"cast")==r.geometryCast)live=true;
                r.maulCastRetired=!live;r.maulCastTailClean=live?0:r.maulCastTailClean+1;
                if(r.maulCastTail.size()<8){var row=new JsonObject();row.addProperty("client_tick",now);row.addProperty("actual_paid_cast_still_in_source_renderer",live);row.addProperty("actual_client_action",GuardianActionClient.actionKind(mc.player));r.maulCastTail.add(row);}
            }catch(RuntimeException error){maulCastCoverage(r,"source_tail_observer_unavailable: "+error);}
        }
    }
    private static boolean maulCastMeta(Minecraft mc,Run r,JsonObject m){
        return m!=null&&geometryNumber(m,"owner",-1)==mc.player.getId()&&geometryNumber(m,"cast",-1)==r.geometryCast
            &&m.has("sequence")&&m.get("sequence").getAsString().equals("80C3B374")&&geometryNumber(m,"scope",-1)==0
            &&geometryNumber(m,"work",-1)==4&&geometryNumber(m,"source_action",-1)==0&&geometryNumber(m,"source_attack",-1)==0
            &&m.has("particle")&&m.get("particle").getAsString().equals("80C3478A");
    }
    private static String maulCastDrawKey(JsonObject m){
        var key=new StringBuilder();for(String name:List.of("owner","cast","sequence","scope","work","particle","CPU","effect_handle","actual_draw_group","actual_draw_record_base","actual_draw_group_records","frame","actual_pose_frame"))key.append('/').append(m.get(name));return key.toString();
    }
    private static boolean maulCastCpuComplete(JsonObject row){
        if(!row.has("actual_joined_CPU9_summary"))return false;var summary=row.getAsJsonObject("actual_joined_CPU9_summary");
        return !summary.has("unavailable")&&geometryNumber(summary,"records",0)>=2&&geometryNumber(summary,"rows_per_record",0)==9
            &&geometryNumber(summary,"floats_per_record",0)==36&&geometryNumber(summary,"nonfinite_lanes",-1)==0
            &&geometryNumber(summary,"record_base",-1)==geometryNumber(row,"actual_draw_record_base",-2)
            &&geometryNumber(summary,"records",-1)==geometryNumber(row,"actual_draw_group_records",-2);
    }
    private static void observeMaulCastMaterialFrame(Minecraft mc,Run r,long frame){
        if(r.geometryCast==0&&r.superRequest>=0&&GuardianActionClient.actionKind(mc.player)==119)r.geometryCast=GuardianActionClient.actionInstance(mc.player);
        if(r.geometryCast<=0)return;
        for(var row:NativeBurningMaulStreakDiagnostic.diagnosticSamples(mc.player.getId(),r.geometryCast,r.geometryProbeSequence)){
            r.geometryProbeSequence=Math.max(r.geometryProbeSequence,row.get("diagnostic_sequence").getAsLong());var meta=maulGeometryMetadata(row);
            if(!maulCastMeta(mc,r,meta))continue;String event=row.get("event").getAsString();
            if(r.maulCastRows.size()<12)r.maulCastRows.add(row.deepCopy());
            if(event.equals("actual_Maul_CPU_packed_observation_unavailable"))maulCastCoverage(r,"actual_CPU9_summary_unavailable");
            if(event.equals("actual_Maul_C3478A_joined_CPU9_ribbon")){
                if(maulCastCpuComplete(row))r.maulCastCpu=row.deepCopy();else maulCastCoverage(r,"actual_CPU9_group_summary_incomplete_or_nonfinite");}
            if(event.equals("actual_Maul_particle_draw")&&meta.has("material")&&meta.get("material").getAsString().equals("80C34785")
                &&geometryNumber(row,"count",0)>0&&geometryNumber(row,"instances",0)>0&&maulCastCpuComplete(row))r.maulCastDraw=row.deepCopy();
        }
        var cpu=r.maulCastCpu;var draw=r.maulCastDraw;
        if(!r.maulCastPhotoRequested&&cpu!=null&&draw!=null&&maulCastDrawKey(cpu).equals(maulCastDrawKey(draw))
            &&geometryNumber(draw,"actual_pose_frame",-1)==frame&&r.contactCameraSetupFrame==frame){
            try{var receipt=Class.forName("com.atlanticpho.destiny2mod.client.render.NativeSolarFrameReceipt");var latest=field(receipt,"latest");
                Object particleReceipt=null;var session=field(NativeSolarMcRenderer.class,"session");var collector=field(session,"particles");
                if(latest!=null&&number(latest,"serial")==geometryNumber(draw,"frame",-1)&&number(latest,"gameTick")==geometryNumber(draw,"client_tick",-2)
                    &&field(collector,"receipts") instanceof Iterable<?> receipts){
                    for(var candidate:receipts){var id=field(candidate,"cast");if(number(id,"owner")==mc.player.getId()&&number(id,"cast")==r.geometryCast
                        &&number(candidate,"frameSerial")==number(latest,"serial")&&number(candidate,"rasterDraws")>0
                        &&field(candidate,"rasterTags") instanceof Collection<?> tags&&tags.contains("80C34785"))particleReceipt=candidate;}
                    var actual=new JsonArray();if(particleReceipt!=null&&field(latest,"submissions") instanceof Iterable<?> submissions)
                        for(var submission:submissions)if("Raster".equals(field(submission,"stage"))&&"80C34785".equals(field(submission,"material"))&&number(submission,"commands")>0&&number(submission,"elements")>0)actual.add(GSON.toJsonTree(submission));
                    if(!actual.isEmpty()){
                        var join=new JsonObject();join.addProperty("draw_identity",maulCastDrawKey(draw));join.addProperty("CPU_diagnostic_sequence",cpu.get("diagnostic_sequence").getAsLong());join.addProperty("draw_diagnostic_sequence",draw.get("diagnostic_sequence").getAsLong());
                        for(String name:List.of("owner","cast","sequence","scope","work","particle","CPU","effect_handle","source_action","source_attack","actual_draw_group","actual_draw_record_base","actual_draw_group_records","frame","actual_pose_frame","client_tick","count","instances"))join.add(name,draw.get(name).deepCopy());
                        join.addProperty("post_original_draw_receipt_serial",number(latest,"serial"));join.add("actual_same_serial_owner_parent_particle_receipt",GSON.toJsonTree(particleReceipt));join.add("actual_post_draw_C34785_raster_receipts",actual);
                        r.maulCastPhotoJoin=join;r.maulCastPhotoRequested=true;capture(mc,"maul-cast119-work4-cpu9-original-material");
                    }
                }
            }catch(ReflectiveOperationException|RuntimeException error){maulCastCoverage(r,"same_frame_post_draw_receipt_observer_unavailable: "+error);}
        }
        // TF arrives through its existing later-frame fence. Join its original
        // draw identity to the already captured transient frame, not to readback time.
        if(r.maulCastPhotoJoin!=null&&r.maulCastPhotoTF==null)for(var value:r.maulCastRows){var row=value.getAsJsonObject();
            if(!row.get("event").getAsString().equals("actual_Maul_original_draw_vertex_feedback"))continue;var meta=maulGeometryMetadata(row);
            if(!maulCastMeta(mc,r,meta)||!meta.has("material")||!meta.get("material").getAsString().equals("80C34785")
                ||!maulCastDrawKey(meta).equals(r.maulCastPhotoJoin.get("draw_identity").getAsString()))continue;
            if(geometryNumber(row,"actual_written_triangles",0)>0&&row.has("feedback_from_original_draw")&&row.get("feedback_from_original_draw").getAsBoolean()
                &&row.has("VS_replay")&&!row.get("VS_replay").getAsBoolean()&&row.has("actual_clip_summary")
                &&geometryNumber(row.getAsJsonObject("actual_clip_summary"),"nonfinite_triangles",-1)==0)r.maulCastPhotoTF=row.deepCopy();
            else maulCastCoverage(r,"matching_original_C34785_TF_empty_or_nonfinite");
        }
    }
    private static void requireMaulCastMaterial(Run r){
        if(!r.maulCastFullChargeGround||r.superRequest<0||!r.paid||!r.maulCastServerPaid119||r.geometryCast<=0
            ||r.maulCastStart<0||r.maulCastDuration!=26||r.maulCastClientSeen<0||r.maulCastDone<0)maulCastCoverage(r,"normal_paid_ground119_26ticks_parent_missing");
        if(r.maulCastCpu==null||r.maulCastDraw==null)maulCastCoverage(r,"actual_CPU9_current_group_and_original_draw_missing");
        if(r.maulCastPhotoJoin==null||SHOTS.asList().stream().noneMatch(v->{var shot=v.getAsJsonObject();return shot.get("case").getAsString().equals(r.spec.id())
            &&shot.get("name").getAsString().equals("maul-cast119-work4-cpu9-original-material")&&shot.get("actual_frame").getAsLong()==r.maulCastPhotoJoin.get("actual_pose_frame").getAsLong();}))maulCastCoverage(r,"one_same_frame_material_photo_missing");
        if(r.maulCastPhotoTF==null)maulCastCoverage(r,"original_C34785_TF_back_join_to_photo_frame_missing");
        if(r.cancelRequest<0||r.geometryRelease<0||!r.maulCastRetired||r.maulCastTailClean<2)maulCastCoverage(r,"normal_cancel_release_and_same_parent_tail_retirement_missing");
        for(var reason:r.maulCastCoverage)r.fail("maul_cast_material_raw_coverage: "+reason.getAsString());
    }
    private static JsonObject maulCastMaterialReceipt(Run r){
        var row=new JsonObject();row.addProperty("maximum_total_ticks_including_prepare",140);row.addProperty("screenshots_maximum",1);
        row.addProperty("actual_full_charge_ground_request",r.maulCastFullChargeGround);row.addProperty("actual_paid_parent",r.geometryCast);row.addProperty("actual_server119_paid",r.maulCastServerPaid119);
        row.addProperty("actual_server119_start",r.maulCastStart);row.addProperty("actual_server119_duration",r.maulCastDuration);row.addProperty("actual_client119_seen",r.maulCastClientSeen);row.addProperty("actual119_deadline_and_client_end",r.maulCastDone);
        row.addProperty("normal_cancel_request",r.cancelRequest);row.addProperty("server_client_release",r.geometryRelease);row.addProperty("same_paid_source_tail_retired",r.maulCastRetired);row.addProperty("source_tail_clean_distinct_ticks",r.maulCastTailClean);
        row.add("actual_CPU9_draw_and_original_TF_records",r.maulCastRows);row.add("raw_coverage",r.maulCastCoverage);row.add("normal_exit_tail_observations",r.maulCastTail);
        row.addProperty("coverage_complete",r.maulCastCoverage.isEmpty());row.addProperty("coverage_gap_is_production_failure",false);
        row.addProperty("outcome",!r.maulCastCoverage.isEmpty()?"INCONCLUSIVE_COVERAGE":r.failures.isEmpty()?"LOGIC_OBSERVED_VISUAL_PENDING":"CAPTURE_FAILURE");
        row.add("same_frame_CPU9_material_photo_join",r.maulCastPhotoJoin==null?JsonNull.INSTANCE:r.maulCastPhotoJoin);
        row.add("original_draw_TF_back_joined_to_photo",r.maulCastPhotoTF==null?JsonNull.INSTANCE:r.maulCastPhotoTF);
        row.addProperty("fixture_cleanup_requested",r.maulCastCleanupRequested);row.addProperty("phase_sourceAction_rewritten",false);row.addProperty("grip_aim_light_heavy_longframe_retested",false);row.addProperty("visual_symptom_acceptance",false);
        row.addProperty("boundary","CAST phase actual sourceAction0 retained; normal paid119 parent joins C3B374/scope0/work4/C3478A current CPU9 group, post-original-draw C34785 receipt and later original TF to one actual captured frame. Raw coverage is not a production defect attribution or visual PASS.");return row;
    }
    private static void maulHeavyTick(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now,int age){
        mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);if(mc.getCameraEntity()!=mc.player)mc.setCameraEntity(mc.player);r.contactCamera=true;keys(mc,false,false,false,false,false);
        if(r.superRequest<0){if(age>=12){NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.superRequest=now;input("maul_heavy_only_real_paid_slot3",now);}return;}
        if(r.geometryRoam<0||s==null)return;
        if(r.geometryHeavyRequest<0){if(now-r.geometryRoam>=8&&s.busy()==0&&stableMaulGroundContact(mc,r,s,now,185)){
            r.geometryHeavyRequest=now;input("maul_heavy_only_one_real_ground_secondary_key",now);keys(mc,false,false,false,false,true);}return;}
        if(r.geometryHeavyDone<0){if(now-r.geometryHeavyRequest<3)keys(mc,false,false,false,false,true);return;}
        if(r.cancelRequest<0&&now-r.geometryHeavyDone>=20){NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.cancelRequest=now;input("maul_heavy_only_normal_cancel_after_actual_heavy_deadline",now);}
        if(r.geometryRelease>=0){
            Object casts=field(NativeBurningMaulPresentation.class,"CASTS");boolean live=false;
            if(casts instanceof Map<?,?> map)for(var key:map.keySet())if(number(key,"owner")==mc.player.getId()&&number(key,"cast")==r.geometryCast)live=true;
            r.maulHeavyRetired|=!live;if(!live)r.maulHeavyTailClean++;
            if(r.maulHeavyTail.size()<12){var row=new JsonObject();row.addProperty("client_tick",now);row.addProperty("actual_cast_still_in_source_renderer",live);row.addProperty("actual_client_action",GuardianActionClient.actionKind(mc.player));r.maulHeavyTail.add(row);}
        }
    }
    private static boolean solarPhysics(Run r){return r!=null&&r.spec.kind().equals("solar_physics");}
    private static boolean maulGeometry(Run r){return r!=null&&r.spec.kind().equals("maul_geometry");}
    private static boolean solarAim(Run r){return r!=null&&r.spec.kind().equals("solar_aim");}
    private static boolean maulAim(Run r){return solarAim(r)&&r.spec.superHash()==2747500760L;}
    private static boolean solarMovement(Run r){return r!=null&&r.spec.kind().equals("solar_movement");}
    private static int aimBank(Run r){return maulAim(r)?1503:1467;}
    private static int aimRoute(Run r){return maulAim(r)?985:960;}
    private static String aimClip(Run r){return "super_layered/solar_"+r.spec.superHash()+"_row_"+aimBank(r);}
    /** Only actual player snapshots are read here. No boost/lift/pose function
     * is invoked to manufacture an expected successful movement. */
    private static void observeSolarMovement(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now){
        if(r.ready<0)return;var grant=s.playerMovement();
        var client=com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.playerMovementStatus(mc.player);
        var roaming=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(mc.player);
        var tuning=com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.profile(r.spec.superHash()).playerMovement();
        if(s.solarSpeedModifiers()>1||s.solarJumpModifiers()>1)r.fail("solar_movement_own_grants_stacked_or_other_Solar_ID_retained");
        if(r.superRequest<0){
            if(s.solarSpeedModifiers()!=0||s.solarJumpModifiers()!=0||grant.paidServerCast())r.fail("solar_movement_granted_without_paid_cast");
            if(r.movePhase.equals("baseline_idle")&&!s.gunAiming()){
                r.moveBaselineIdle++;r.moveSpeedBase=grant.speedBase();r.moveJumpBase=grant.jumpBase();
                r.moveBaselineJumpValue=grant.jumpValue();r.ordinaryGunBaseline=s;
            }
        }
        boolean active=grant.paidServerCast()&&grant.inventoryHash()==r.spec.superHash()&&s.superCast()==grant.castIdentity();
        if(active){
            if(r.moveSecondRequest<0){
                if(r.moveFirstCast==0){r.moveFirstCast=grant.castIdentity();r.moveGrantAt=s.tick();input("movement_first_real_paid_attribute_grant",now);}
                if(grant.castIdentity()!=r.moveFirstCast)r.fail("solar_movement_first_paid_identity_changed");
                r.moveFirstGrant++;if(s.busy()==0&&r.moveFirstRoam<0)r.moveFirstRoam=now;
            }else{
                if(r.moveSecondCast==0){r.moveSecondCast=grant.castIdentity();r.moveGrantAt=s.tick();
                    r.moveSecondExpectedEnd=grant.tick()+grant.remainingTicks();input("movement_second_real_paid_attribute_grant",now);}
                if(grant.castIdentity()!=r.moveSecondCast||r.moveSecondCast==r.moveFirstCast)r.fail("solar_movement_second_paid_identity_not_new");
                if(grant.tick()+grant.remainingTicks()!=r.moveSecondExpectedEnd)r.fail("solar_movement_natural_cast_duration_restarted");
                r.moveSecondGrant++;if(s.busy()==0&&r.moveSecondRoam<0)r.moveSecondRoam=now;
                if(grant.remainingTicks()>0&&grant.remainingTicks()<=4)r.moveNaturalLowRemaining=true;
            }
            if(s.solarSpeedModifiers()!=1||s.solarJumpModifiers()!=1
                ||Math.abs(grant.ownSpeedBonus()-tuning.speedBonus())>1e-7||Math.abs(grant.ownJumpBonus()-tuning.jumpBonus())>1e-7
                ||Math.abs(grant.speedBase()-r.moveSpeedBase)>1e-7||Math.abs(grant.jumpBase()-r.moveJumpBase)>1e-7
                ||Math.abs(grant.jumpValue()-r.moveBaselineJumpValue-tuning.jumpBonus())>1e-7)
                r.fail("solar_movement_actual_attribute_grant_differs_from_selected_MC_adapter");
            if(s.tick()-r.moveGrantAt>=4&&roaming!=null&&roaming.inventoryHash()==r.spec.superHash()){
                if(client.inventoryHash()!=r.spec.superHash()||Math.abs(client.ownSpeedBonus()-grant.ownSpeedBonus())>1e-7
                    ||Math.abs(client.ownJumpBonus()-grant.ownJumpBonus())>1e-7)
                    r.fail("solar_movement_server_paid_attribute_not_synchronized_to_actual_client");
                else r.moveClientGrant++;
            }
        }
        if(r.ordinaryGunBaseline!=null&&(!s.instance().equals(r.ordinaryGunBaseline.instance())||s.ammo()!=r.ordinaryGunBaseline.ammo()))
            r.fail("solar_movement_retained_gun_identity_or_ammo_changed");
        double travel=r.movePrevious!=null&&s.tick()==r.movePrevious.tick()+1?
            Math.hypot(s.x()-r.movePrevious.x(),s.z()-r.movePrevious.z()):0;
        if(travel>0&&travel<1&&s.grounded()&&mc.options.keyUp.isDown())switch(r.movePhase){
            case "baseline_walk"->{if(!s.sprinting()){r.moveBaselineWalk+=travel;r.moveBaselineWalkN++;}}
            case "baseline_sprint"->{if(s.sprinting()){r.moveBaselineSprint+=travel;r.moveBaselineSprintN++;}}
            case "active_walk"->{if(active&&!s.sprinting()){r.moveActiveWalk+=travel;r.moveActiveWalkN++;}}
            case "active_sprint"->{if(active&&s.sprinting()){r.moveActiveSprint+=travel;r.moveActiveSprintN++;}}
        }
        if(r.movePhase.equals("baseline_jump")&&!s.grounded()){
            r.moveBaselineJumpSeen=true;r.moveBaselineJump=Math.max(r.moveBaselineJump,mc.player.getDeltaMovement().y);
            r.moveBaselineServerJump=Math.max(r.moveBaselineServerJump,s.actualVelocity().y);
            r.moveBaselineJumpHeight=Math.max(r.moveBaselineJumpHeight,s.y()-80);
        }
        if(r.movePhase.equals("active_jump")&&active&&!s.grounded()){
            r.moveActiveJumpSeen=true;r.moveActiveJump=Math.max(r.moveActiveJump,mc.player.getDeltaMovement().y);
            r.moveActiveServerJump=Math.max(r.moveActiveServerJump,s.actualVelocity().y);
            r.moveActiveJumpHeight=Math.max(r.moveActiveJumpHeight,s.y()-80);
        }
        if(r.moveLift>=0&&s.airCast()>0){
            if(r.moveLiftIdentity==0){r.moveLiftIdentity=s.airCast();r.moveLiftStart=s.airStart();r.moveLiftDuration=s.airDuration();}
            if(s.airCast()==r.moveLiftIdentity){
                r.moveFlightClockStable&=s.airStart()==r.moveLiftStart&&s.airDuration()==r.moveLiftDuration;
                long flightAge=s.tick()-s.airStart();
                if(active&&flightAge>=3&&flightAge<12){
                    r.moveLiftMaximumY=Math.max(r.moveLiftMaximumY,s.actualVelocity().y);
                    r.moveLiftMaximumHorizontal=Math.max(r.moveLiftMaximumHorizontal,s.actualVelocity().horizontalDistance());
                    // Ordinary STRAFE_LIFT's positive target is .25. Require
                    // actual paid server velocity, not merely the configured scale.
                    if(s.actualVelocity().y>.27)r.moveLiftPositive++;
                    if(s.actualVelocity().horizontalDistance()>.025)r.moveLiftHorizontal++;
                }
            }
        }
        boolean released=s.superCast()==0&&!s.replacesHeldGun()&&roaming==null&&!com.atlanticpho.destiny2mod.client.SuperClient.active(mc.player);
        if(r.cancelRequest>=0&&r.moveFirstExit<0&&released){r.moveFirstExit=now;input("movement_normal_cancel_actual_server_client_release",now);}
        if(r.moveSecondRequest>=0&&r.moveSecondRoam>=0&&r.moveNaturalExit<0&&released){
            r.moveNaturalExit=now;input("movement_second_cast_actual_natural_expiry",now);
            if(s.tick()<r.moveSecondExpectedEnd)r.fail("solar_movement_second_cast_ended_before_actual_remaining_countdown");
        }
        if(released&&(r.moveFirstExit>=0&&r.moveSecondRequest<0||r.moveNaturalExit>=0)){
            long since=now-(r.moveNaturalExit>=0?r.moveNaturalExit:r.moveFirstExit);
            if(since>=3&&(s.solarSpeedModifiers()!=0||s.solarJumpModifiers()!=0||client.ownSpeedBonus()!=0||client.ownJumpBonus()!=0
                ||Math.abs(grant.jumpValue()-r.moveBaselineJumpValue)>1e-7))r.fail("solar_movement_own_grant_or_jump_change_survived_actual_exit");
            if(since>=3&&s.solarSpeedModifiers()==0&&s.solarJumpModifiers()==0&&client.ownSpeedBonus()==0&&client.ownJumpBonus()==0&&sameGunModifiers(r.ordinaryGunBaseline,s)){
                if(r.moveNaturalExit>=0)r.moveNaturalClean++;else r.moveCancelClean++;
            }
        }
        if(r.moveFrames.size()<225&&(s.tick()%3==0||r.moveFirstExit==now||r.moveNaturalExit==now)){
            var row=GSON.toJsonTree(s).getAsJsonObject();row.addProperty("phase",r.movePhase);row.addProperty("client_tick",now);
            row.add("actual_client_movement",GSON.toJsonTree(client));row.addProperty("actual_horizontal_step_blocks",travel);
            row.addProperty("actual_forward_key",mc.options.keyUp.isDown());row.addProperty("actual_sprint_key",mc.options.keySprint.isDown());
            row.addProperty("actual_jump_key",mc.options.keyJump.isDown());row.addProperty("actual_player_owns_camera",mc.getCameraEntity()==mc.player);
            r.moveFrames.add(row);
        }
        r.movePrevious=s;
    }
    private static void solarMovementTick(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now,int age){
        mc.options.setCameraType(CameraType.FIRST_PERSON);if(mc.getCameraEntity()!=mc.player)mc.setCameraEntity(mc.player);
        keys(mc,false,false,false,false,false);IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(false);
        if(r.superRequest<0){
            r.movePhase=age>=26&&age<40?"baseline_walk":age>=46&&age<60?"baseline_sprint":age>=64&&age<78?"baseline_jump":"baseline_idle";
            keys(mc,age>=20&&age<60,age>=40&&age<60,age==64,false,false);
            if(age==64)input("movement_ordinary_real_ground_jump_key",now);
            if(age>=96&&s!=null&&s.grounded()&&mc.player.onGround()&&r.moveBaselineWalkN>=5&&r.moveBaselineSprintN>=5&&r.moveBaselineJumpSeen){
                NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.superRequest=now;r.movePhase="first_paid_windup";
                input("movement_first_real_paid_slot3_request",now);
            }return;
        }
        if(r.cancelRequest<0){
            if(r.moveFirstRoam<0)return;long at=now-r.moveFirstRoam;
            r.movePhase=at>=12&&at<26?"active_walk":at>=32&&at<50?"active_sprint":"active_idle";
            keys(mc,at>=6&&at<50,at>=26&&at<50,false,false,false);
            if(at>=60&&r.moveJump<0&&s!=null&&s.grounded()&&mc.player.onGround()){
                keys(mc,false,false,true,false,false);r.moveJump=now;r.movePhase="active_jump";input("movement_paid_real_ground_jump_key",now);return;
            }
            if(r.moveJump>=0&&r.moveLift<0){
                r.movePhase="active_jump";
                if(now-r.moveJump>=5&&!mc.player.onGround()&&s!=null&&!s.grounded()){
                    NetworkHandler.sendToServer(new GuardianJumpPacket());r.moveLift=now;r.movePhase="active_lift";
                    input("movement_paid_real_strafe_lift_request",now);
                }return;
            }
            if(r.moveLift>=0)r.movePhase="active_lift";
            if(at>=120){NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.cancelRequest=now;r.movePhase="cancel_wait";
                input("movement_normal_slot3_cancel_after_actual_movement",now);}return;
        }
        if(r.moveFirstExit<0)return;
        if(r.moveSecondRequest<0){
            long at=now-r.moveFirstExit;r.movePhase="cancel_recovery";keys(mc,at>=4&&at<18,false,false,false,false);
            if(at<24||s==null||!s.grounded()||!mc.player.onGround()||r.moveCancelClean<3)return;
            if(r.moveRecharge<0){mc.player.connection.sendCommand("d2motionfeedback recharge");r.moveRecharge=now;input("movement_recharge_only_after_actual_cleanup",now);return;}
            if(now-r.moveRecharge>=2&&s.superCharge()==FistsRules.CHARGE&&aimReleased(mc,s)){
                NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.moveSecondRequest=now;r.movePhase="second_paid_natural_duration";
                input("movement_second_distinct_paid_request_no_repeated_effect_sequence",now);
            }return;
        }
        r.movePhase=r.moveNaturalExit>=0?"natural_expiry_recovery":"second_paid_natural_duration";
        if(r.moveNaturalExit>=0){long at=now-r.moveNaturalExit;keys(mc,at>=4&&at<20,false,false,false,false);}
    }
    private static void observeMaulGeometryServer(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now){
        long gap=r.geometryPreviousMotionTick<0?0:s.tick()-r.geometryPreviousMotionTick;
        double actualTravel=gap>0&&gap<=3?Math.hypot(s.x()-r.geometryPreviousMotionX,s.z()-r.geometryPreviousMotionZ):Double.NaN;
        r.geometryPreviousMotionTick=s.tick();r.geometryPreviousMotionX=s.x();r.geometryPreviousMotionZ=s.z();
        if(s.superHash()==2747500760L&&s.superCast()>0&&s.superCharge()<FistsRules.CHARGE){
            if(r.geometryCast==0)r.geometryCast=s.superCast();else if(r.geometryCast!=s.superCast())r.fail("maul_geometry_paid_cast_changed");
            if(s.busy()==0&&r.geometryRoam<0){r.geometryRoam=now;input("maul_geometry_actual_paid_roaming",now);}
            if(s.busy()==0&&s.grounded()&&Double.isFinite(actualTravel)){
                r.geometryGroundPositionTravel+=actualTravel;
                if(actualTravel<=.005)r.geometryIdle++;
                if(mc.options.keyUp.isDown()&&actualTravel>.005)r.geometryMoving++;
            }
        }
        if(s.throwAction()==184||s.throwAction()==185)r.geometryServerActions.add(s.throwAction());
        if(s.throwAction()==184&&r.geometryLightRequest>=0&&r.geometryLightServerStart<0){r.geometryLightServerStart=s.throwStart();r.geometryLightServerDuration=s.throwDuration();}
        if(s.throwAction()==185&&r.geometryHeavyRequest>=0&&r.geometryHeavyServerStart<0){r.geometryHeavyServerStart=s.throwStart();r.geometryHeavyServerDuration=s.throwDuration();r.geometryHeavyIdentity=s.throwCast();}
        int action=GuardianActionClient.actionKind(mc.player);if(action==119||action==184||action==185)r.geometryClientActions.add(action);
        if(r.geometryLightRequest>=0&&action==184&&r.geometryLightAccepted<0)r.geometryLightAccepted=now;
        if(r.geometryHeavyRequest>=0&&action==185&&r.geometryHeavyAccepted<0)r.geometryHeavyAccepted=now;
        // Authority.tracking retains the last packet after its time interval;
        // only its real server deadline and the actual client active end gate the next input.
        if(r.geometryLightAccepted>=0&&r.geometryLightDone<0&&r.geometryLightServerStart>=0&&r.geometryLightServerDuration>0
            &&s.tick()>=r.geometryLightServerStart+r.geometryLightServerDuration&&action!=184)r.geometryLightDone=now;
        if(r.geometryHeavyAccepted>=0&&r.geometryHeavyDone<0&&r.geometryHeavyServerStart>=0&&r.geometryHeavyServerDuration>0
            &&s.tick()>=r.geometryHeavyServerStart+r.geometryHeavyServerDuration&&action!=185)r.geometryHeavyDone=now;
        if(r.cancelRequest>=0&&r.geometryRelease<0&&aimReleased(mc,s)){r.geometryRelease=now;input("maul_geometry_normal_server_client_release",now);}
    }
    private static void maulGeometryTick(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now,int age){
        mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);if(mc.getCameraEntity()!=mc.player)mc.setCameraEntity(mc.player);r.contactCamera=true;keys(mc,false,false,false,false,false);
        if(r.superRequest<0){if(age>=12){NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.superRequest=now;r.geometryStage="real_cast";input("maul_geometry_real_paid_slot3_request",now);}return;}
        if(r.cancelRequest>=0)return;if(r.geometryRoam<0)return;long at=now-r.geometryRoam;
        if(at<24){r.geometryStage="stationary";return;}
        if(at<46){r.geometryStage="moving_and_turning";keys(mc,true,at>=38,false,false,false);
            if(at>=28&&at<34)mc.player.turn(40,0);else if(at>=34&&at<40)mc.player.turn(-40,0);return;}
        if(r.geometryLightRequest<0){r.geometryStage="settle_before_light";if(at>=58&&s!=null&&s.busy()==0&&stableMaulGroundContact(mc,r,s,now,184)){
            r.geometryLightRequest=now;r.maulGroundContactSamples=0;input("maul_geometry_one_real_primary_ground_spin_key",now);keys(mc,false,false,false,true,false);}return;}
        if(r.geometryLightDone<0){r.geometryStage="light_materials";if(now-r.geometryLightRequest<3)keys(mc,false,false,false,true,false);return;}
        if(r.geometryHeavyRequest<0){r.geometryStage="settle_before_heavy";if(now-r.geometryLightDone>=8&&s!=null&&s.busy()==0&&stableMaulGroundContact(mc,r,s,now,185)){
            r.geometryHeavyRequest=now;input("maul_geometry_one_real_secondary_ground_slam_key",now);keys(mc,false,false,false,false,true);}return;}
        if(r.geometryHeavyDone<0){r.geometryStage="heavy_materials";if(now-r.geometryHeavyRequest<3)keys(mc,false,false,false,false,true);return;}
        r.geometryStage="heavy_tail_and_stationary";
        if(now-r.geometryHeavyDone>=36){NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.cancelRequest=now;input("maul_geometry_normal_slot3_cancel_after_material_tail",now);}
    }
    private static JsonObject maulGeometryMetadata(JsonObject row){return row.has("owner")?row:row.getAsJsonObject("actual_original_draw");}
    private static double geometryNumber(JsonObject row,String key,double missing){return row!=null&&row.has(key)&&!row.get(key).isJsonNull()?row.get(key).getAsDouble():missing;}
    private static void observeMaulGeometryFrame(Minecraft mc,Run r,long frame){
        long identity=r.geometryCast;if(identity==0&&GuardianActionClient.actionKind(mc.player)==119)identity=GuardianActionClient.actionInstance(mc.player);if(identity<=0)return;
        for(var row:NativeBurningMaulStreakDiagnostic.diagnosticSamples(mc.player.getId(),identity,r.geometryProbeSequence)){
            r.geometryProbeSequence=Math.max(r.geometryProbeSequence,row.get("diagnostic_sequence").getAsLong());
            var meta=maulGeometryMetadata(row);if(meta==null)continue;String event=row.get("event").getAsString();
            String key=event+"/"+meta.get("frame")+"/"+meta.get("effect_handle")+"/"+meta.get("material");if(!r.geometrySeen.add(key))continue;
            var compact=new JsonObject();compact.addProperty("event",event);for(String name:List.of("owner","cast","frame","actual_pose_frame","sequence","scope","work","particle","material","source_action","source_phase_age_seconds"))if(meta.has(name))compact.add(name,meta.get(name).deepCopy());
            if(row.has("actual_stream_summaries")){
                double elapsed=geometryNumber(row,"actual_render_delta_seconds",0);r.geometryMaximumFrameDt=Math.max(r.geometryMaximumFrameDt,elapsed);compact.addProperty("actual_render_delta_seconds",elapsed);
                boolean allFinite=true,prepared=false,updated=false;
                for(var value:row.getAsJsonArray("actual_stream_summaries")){var stream=value.getAsJsonObject();String name=stream.get("stream").getAsString();int count=stream.get("records").getAsInt();allFinite&=stream.get("nonfinite_lanes").getAsInt()==0;
                    if(name.equals("actual_initial_birth_GPU4")&&count>0&&stream.get("nonfinite_lanes").getAsInt()==0)r.geometryInitialBurst=true;
                    if(name.equals("updated_GPU4")){updated=count>0;r.geometryGpuFrames++;if(stream.get("maximum_speed").isJsonNull()||stream.get("maximum_speed").getAsDouble()<=0)r.fail("maul_geometry_actual_GPU_velocity_missing_or_zero");}
                    if(name.equals("prepared_GPU6")){prepared=count>0;r.geometryPrepareFrames++;long f=meta.get("actual_pose_frame").getAsLong();r.geometryNativeBounds.put(f,geometryNumber(stream,"conservative_quad_diagonal_bound_source_if_identity_render",Double.NaN));}
                }
                if(!allFinite)r.fail("maul_geometry_actual_GPU_or_prepare_nonfinite");
                var totals=row.getAsJsonObject("same_frame_actual_GPU_dispatch_totals");if(totals!=null){
                    double dt=geometryNumber(totals,"maximum_actual_update_dispatch_dt_seconds",0);r.geometryMaximumDispatchDt=Math.max(r.geometryMaximumDispatchDt,dt);if(dt>1./60+1e-7)r.fail("maul_geometry_real_update_dispatch_exceeded_certified_step");
                    int count=(int)(geometryNumber(row,"actual_new_births",0)+geometryNumber(row,"actual_existing_records",0));int steps=(int)geometryNumber(row,"actual_MC_integration_steps",0);
                    if(updated&&prepared&&count>0){double integrated=geometryNumber(totals,"records_weighted_integrated_seconds",Double.NaN)/count;double error=Math.abs(integrated-geometryNumber(row,"actual_MC_integration_total_elapsed_seconds",Double.NaN));r.geometryIntegratedError=Math.max(r.geometryIntegratedError,error);
                        if(!Double.isFinite(error)||error>1e-6||geometryNumber(totals,"update_record_submissions",-1)!=(double)count*steps||geometryNumber(totals,"birth_records",-1)!=geometryNumber(row,"actual_new_births",-2))r.fail("maul_geometry_actual_pass_counts_or_integrated_elapsed_changed");}
                    compact.add("actual_GPU_dispatch_totals",totals.deepCopy());compact.addProperty("actual_MC_steps",steps);
                }
                if(updated&&prepared&&allFinite&&r.geometryPaused&&meta.get("actual_pose_frame").getAsLong()>r.geometryPauseFrame&&elapsed>=1./3){r.geometryLongFrame=true;r.geometryLongGpuFrames++;}
                compact.addProperty("all_sampled_streams_finite",allFinite);
            }
            if(event.equals("actual_Maul_C3478A_joined_CPU9_ribbon")){r.geometryRibbonFrames++;if(row.getAsJsonObject("actual_joined_CPU9_summary").get("nonfinite_lanes").getAsInt()!=0)r.fail("maul_geometry_actual_ribbon_record_nonfinite");}
            if(event.equals("actual_Maul_original_draw_vertex_feedback")){
                long written=(long)geometryNumber(row,"actual_written_triangles",0);compact.addProperty("actual_written_triangles",written);compact.addProperty("nonempty_TF_evidence_accepted",written>0);
                var clips=row.getAsJsonObject("actual_clip_summary");compact.add("actual_clip_summary",clips.deepCopy());
                if(written>0){
                    r.geometryTFFrames++;if(clips.get("nonfinite_triangles").getAsInt()>0)r.fail("maul_geometry_actual_final_draw_clip_nonfinite");
                    String material=meta.get("material").getAsString();if(Set.of("80C3B38E","80C3B38B").contains(material)){r.geometryHeldMaterials.add(material);r.geometryHeldActions.add(meta.get("source_action").getAsInt());}
                    var source=row.getAsJsonObject("actual_C3483C_TF_unprojected_source_edges");if(source!=null&&source.has("maximum_actual_TF_source_triangle_edge")){r.geometryActualEdges.put(meta.get("actual_pose_frame").getAsLong(),geometryNumber(source,"maximum_actual_TF_source_triangle_edge",Double.NaN));compact.add("actual_C3483C_source_edges",source.deepCopy());}
                }
            }
            if(r.geometryEvidence.size()<100)r.geometryEvidence.add(compact);
        }
        for(var entry:r.geometryActualEdges.entrySet()){Double bound=r.geometryNativeBounds.get(entry.getKey());if(bound!=null&&Double.isFinite(bound)&&Double.isFinite(entry.getValue())){double over=entry.getValue()-bound;r.geometryBoundOverrun=Math.max(r.geometryBoundOverrun,over);if(over>.05)r.fail("maul_geometry_actual_quad_exceeded_same_frame_native_tail_width_bound");}}
        if(r.geometryInitialBurst&&!r.geometryPaused){r.geometryPaused=true;r.geometryPauseFrame=frame;r.geometryPauseTick=mc.level.getGameTime();input("test_addon_one_380ms_real_render_thread_pause_after_actual_GPU_birth_readback",r.geometryPauseTick);
            long start=System.nanoTime();try{Thread.sleep(380);}catch(InterruptedException error){Thread.currentThread().interrupt();r.fail("maul_geometry_test_render_pause_interrupted");}r.geometryPauseElapsedNanos=System.nanoTime()-start;return;}
        if(r.contactCameraSetupFrame!=frame||++r.contactCameraFrames<12)return;
        int action=GuardianActionClient.actionKind(mc.player);
        if(action==185&&r.geometryHeavyAccepted>=0&&mc.level.getGameTime()-r.geometryHeavyAccepted>=6)capture(mc,"maul-streak-heavy-original-materials");
        else if(r.geometryLongFrame&&r.geometryRoam>=0&&mc.level.getGameTime()-r.geometryRoam>=12&&r.geometryLightRequest<0)capture(mc,"maul-streak-after-real-long-frame");
    }
    private static boolean aimReleased(Minecraft mc,GuardianMotionFeedbackFixture.Snapshot s){
        return s.superCast()==0&&!s.replacesHeldGun()&&!com.atlanticpho.destiny2mod.client.SuperClient.active(mc.player)
            &&com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(mc.player)==null;
    }
    private static void observeSolarAimServer(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now){
        var operator=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        if(r.superRequest<0&&!s.replacesHeldGun()&&!s.reloading()&&s.drawCooldownMs()<=0){
            if(!s.gunAiming()&&s.gunAimingProgress()<=1e-5&&(s.gunWeightPresent()||s.gunExtraPresent())){
                r.ordinaryGunBaseline=s;r.aimBaselineSamples++;
            }
            if(s.gunAiming()&&s.gunAimingProgress()>0&&operator.isAim())r.aimBaselineAds++;
        }
        if(r.ordinaryGunBaseline!=null&&(!s.instance().equals(r.ordinaryGunBaseline.instance())||s.ammo()!=r.ordinaryGunBaseline.ammo()))
            r.fail("solar_aim_retained_gun_identity_or_ammo_changed");
        if(r.superRequest>=0&&s.superHash()==r.spec.superHash()&&s.superCast()>0&&s.superCharge()<FistsRules.CHARGE){
            if(r.aimSecondRequest<0){r.aimFirstPaid=true;if(r.aimFirstCast==0)r.aimFirstCast=s.superCast();
                if(s.superCast()!=r.aimFirstCast)r.fail("solar_aim_first_paid_identity_changed");
                if(s.busy()==0&&r.aimFirstRoam<0){r.aimFirstRoam=now;input("solar_aim_first_actual_paid_roaming",now);}}
            else if(s.superCast()!=r.aimFirstCast){r.aimSecondPaid=true;if(r.aimSecondCast==0)r.aimSecondCast=s.superCast();
                if(s.superCast()!=r.aimSecondCast)r.fail("solar_aim_second_paid_identity_changed");
                if(s.busy()==0&&r.aimSecondRoam<0){r.aimSecondRoam=now;input("solar_aim_second_actual_paid_roaming",now);}}
            if(s.busy()==0&&s.sprinting()&&s.grounded()){
                r.aimServerSprint.add(s.tick());
                if(r.aimLastServerTravel>=0&&s.tick()-r.aimLastServerTravel<=2)r.aimSprintTravel+=Math.max(0,s.distance()-r.aimLastServerDistance);
                r.aimLastServerTravel=s.tick();r.aimLastServerDistance=s.distance();
            }
        }
        if(r.aimFirstCancel>=0&&r.aimFirstRelease<0&&aimReleased(mc,s)){
            r.aimFirstRelease=now;input("solar_aim_first_server_client_normal_exit",now);
            var snapshot=NativeGuardianSuperMotion.dynamicAimSnapshot(mc.player);
            r.aimStaleHistoryRejected=!Boolean.TRUE.equals(snapshot.get("input_observed"))||Boolean.FALSE.equals(snapshot.get("actual_cast_matches_history"));
        }
        if(r.aimSecondCancel>=0&&aimReleased(mc,s)){
            if(r.aimFinalRelease<0){r.aimFinalRelease=now;r.aimRestoredDistance=s.distance();input("solar_aim_final_server_client_normal_exit",now);}
            long at=now-r.aimFinalRelease;
            if(at>=4&&at<10&&sameGunModifiers(r.ordinaryGunBaseline,s))r.aimRestoredModifiers++;
            if(at>=12&&at<=22&&s.gunAiming()&&s.gunAimingProgress()>0&&operator.isAim()){
                r.aimRestoredAds++;if(s.sprinting())r.fail("solar_aim_restored_gun_ADS_did_not_control_sprint");}
            if(at>=27&&at<=35&&s.grounded()&&!s.gunAiming()&&s.sprinting()){
                r.aimRestoredSprint++;r.aimRestoredTravel+=Math.max(0,s.distance()-r.aimRestoredDistance);
            }
            r.aimRestoredDistance=s.distance();
        }
        if(r.aimLifecycle.size()<125&&s.tick()%2==0){var row=GSON.toJsonTree(s).getAsJsonObject();row.addProperty("client_tick",now);
            row.addProperty("actual_local_sprint",mc.player.isSprinting());row.addProperty("actual_local_yaw",mc.player.getYRot());r.aimLifecycle.add(row);}
    }
    private static void solarAimTick(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now,int age){
        mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);if(mc.getCameraEntity()!=mc.player)mc.setCameraEntity(mc.player);
        if(maulAim(r))r.contactCamera=true;
        keys(mc,false,false,false,false,false);
        if(r.superRequest<0){
            keys(mc,false,false,false,false,!maulAim(r)&&age>=8&&age<20);
            if(age>=20&&(r.aimBaselineSamples>=2&&(maulAim(r)||r.aimBaselineAds>=2)||age>=32)){
                keys(mc,false,false,false,false,false);NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.superRequest=now;
                input("solar_aim_first_real_paid_slot3_request",now);
            }return;
        }
        if(r.aimFirstCancel<0){
            if(r.aimFirstRoam<0)return;long at=now-r.aimFirstRoam;keys(mc,true,true,false,false,false);
            if(at>=6&&at<18||at>=50&&at<58){mc.player.turn(50,0);if(at==6||at==50)input("solar_aim_real_player_turn_positive_yaw",now);}
            else if(at>=18&&at<36){mc.player.turn(-50,0);if(at==18)input("solar_aim_real_player_turn_negative_yaw",now);}
            else if(at==36)input("solar_aim_real_turn_stop_filter_recovery",now);
            if(at>=58){r.aimExitFilter=r.aimPreviousFiltered==null?0:r.aimPreviousFiltered[0];
                NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.aimFirstCancel=now;
                input("solar_aim_first_normal_slot3_exit_with_turn_history",now);}
            return;
        }
        if(r.aimFirstRelease<0)return;
        if(r.aimRecharge<0){mc.player.connection.sendCommand("d2motionfeedback recharge");r.aimRecharge=now;
            input("solar_aim_charge_preparation_after_actual_exit_same_gun",now);return;}
        if(r.aimSecondRequest<0){
            if(s!=null&&s.superCharge()==FistsRules.CHARGE&&aimReleased(mc,s)&&now-r.aimRecharge>=2){
                NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.aimSecondRequest=now;input("solar_aim_second_real_paid_slot3_request",now);}
            return;
        }
        if(r.aimSecondCancel<0){
            if(r.aimSecondRoam<0)return;long at=now-r.aimSecondRoam;keys(mc,true,true,false,false,false);
            if(at>=16){keys(mc,false,false,false,false,false);NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.aimSecondCancel=now;
                input("solar_aim_second_normal_slot3_exit",now);}return;
        }
        if(r.aimFinalRelease>=0){long at=now-r.aimFinalRelease;
            keys(mc,at>=10&&at<=22||at>=25&&at<=35,at>=10&&at<=22||at>=25&&at<=35,false,false,!maulAim(r)&&at>=10&&at<=22);
            if(at==10)input(maulAim(r)?"solar_aim_same_gun_forward_after_final_exit":"solar_aim_same_gun_real_ADS_after_final_exit",now);
            if(at==25)input("solar_aim_same_gun_real_sprint_after_ADS_release",now);
        }
    }
    private static double aimNumber(Map<String,Object> row,String key){return row.get(key) instanceof Number n?n.doubleValue():Double.NaN;}
    private static float[] aimVector(Map<String,Object> row,String key){
        if(!(row.get(key) instanceof List<?> values)||values.size()!=4)throw new IllegalStateException("Actual aim float4 missing: "+key);
        float[] result=new float[4];for(int i=0;i<4;i++){
            if(!(values.get(i) instanceof Number n)||!Float.isFinite(result[i]=n.floatValue()))throw new IllegalStateException("Actual aim float4 nonfinite: "+key);
        }return result;
    }
    private static double aimMagnitude(float[] values){double largest=0;for(float value:values)largest=Math.max(largest,Math.abs(value));return largest;}
    /** Observe only the input already consumed by the real skin/prop route. */
    private static void observeSolarAimInput(Minecraft mc,Run r){
        var snapshot=NativeGuardianSuperMotion.dynamicAimSnapshot(mc.player);
        if(!Boolean.TRUE.equals(snapshot.get("input_observed"))||!Boolean.TRUE.equals(snapshot.get("actual_cast_matches_history")))return;
        if(!mc.player.getUUID().toString().equals(snapshot.get("owner"))||aimNumber(snapshot,"level_identity")!=System.identityHashCode(mc.level)
            ||aimNumber(snapshot,"inventory_hash")!=r.spec.superHash()||aimNumber(snapshot,"bank_row")!=aimBank(r)||aimNumber(snapshot,"route_index")!=aimRoute(r)
            ||!aimClip(r).equals(snapshot.get("clip")))r.fail("solar_aim_actual_input_owner_or_route_differs");
        long cast=(long)aimNumber(snapshot,"cast_id"),updates=(long)aimNumber(snapshot,"input_updates");
        double clock=aimNumber(snapshot,"input_clock"),dt=aimNumber(snapshot,"dt_seconds"),coordinate=aimNumber(snapshot,"source_coordinate");
        float[] raw=aimVector(snapshot,"raw_aim_velocity"),filtered=aimVector(snapshot,"filtered_parameter_1_61");
        if(!Double.isFinite(clock)||!Double.isFinite(dt)||dt<0||!Double.isFinite(coordinate)
            ||Math.abs(coordinate-Math.clamp(filtered[0],-.6108652353286743,.6108652353286743))>1e-6)
            r.fail("solar_aim_actual_clock_or_coordinate_invalid");
        if(aimNumber(snapshot,"parameter_evaluations_last_update")!=1)r.fail("solar_aim_filter_not_evaluated_once_per_actual_input");
        if(cast==r.aimPreviousCast&&updates==r.aimPreviousUpdates)return;
        boolean newCast=cast!=r.aimPreviousCast;
        float actualYaw=mc.player.getYRot(),yawDelta=!newCast&&Float.isFinite(r.aimPreviousYaw)&&clock>r.aimPreviousClock
            ?net.minecraft.util.Mth.wrapDegrees(actualYaw-r.aimPreviousYaw):0;
        if(yawDelta>.01f)r.aimPositiveYawChanges++;
        if(yawDelta<-.01f)r.aimNegativeYawChanges++;
        if(r.aimSecondPaid&&cast==r.aimSecondCast&&r.aimSecondFirstObservedUpdates<0){
            r.aimSecondFirstObservedUpdates=updates;
            r.aimCounterRestartObserved=updates>0&&updates<r.aimOldUpdates;
            // The actual cast change creates a new History and parameter state.
            // A late observer can see many valid inputs before its first snapshot.
            r.aimHistoryReset=r.aimFirstRelease>=0&&r.aimStaleHistoryRejected&&cast!=r.aimFirstCast&&updates>0;
            if(updates==1){
                r.aimInitialZeroObserved=aimMagnitude(raw)<=1e-4&&aimMagnitude(filtered)<=1e-4;
                if(!r.aimInitialZeroObserved)r.fail("solar_aim_observed_first_update_initial_state_nonzero");
            }
            if(!r.aimHistoryReset)r.fail("solar_aim_new_paid_cast_did_not_reset_actual_input_history");
        }
        if(r.aimSecondRequest<0)r.aimOldUpdates=Math.max(r.aimOldUpdates,updates);
        if(!newCast&&updates==r.aimPreviousUpdates+1&&clock>r.aimPreviousClock&&r.aimPreviousFiltered!=null){
            float[] target={raw[1]/10f,raw[0]/10f,raw[2]/10f,raw[3]/10f},expected=new float[4];boolean active=false;
            float alpha=1-(float)Math.exp(((float)dt*(float)-Math.log(2))/.10354280471801758f);
            for(int i=0;i<4;i++){expected[i]=r.aimPreviousFiltered[i]+alpha*(target[i]-r.aimPreviousFiltered[i]);active|=Math.abs(target[i]-expected[i])>1e-4f;}
            for(int i=0;i<4;i++)r.aimFilterError=Math.max(r.aimFilterError,Math.abs(filtered[i]-(active?expected[i]:target[i])));
            r.aimFilterChecks++;
        }
        long at=r.aimFirstRoam<0?-1:mc.level.getGameTime()-r.aimFirstRoam;
        // The original filter retains angular history after each raw pulse.
        // Observe real turn input, source filter math and rendered coordinate
        // coverage separately; later partials can legitimately have raw.y=0.
        if(coordinate>.001)r.aimPositiveCoordinates++;
        if(coordinate<-.001)r.aimNegativeCoordinates++;
        if(raw[1]>.05)r.aimPositiveRawPulses++;
        if(raw[1]<-.05)r.aimNegativeRawPulses++;
        if(cast==r.aimFirstCast&&at>=38&&at<50&&aimMagnitude(raw)<1e-3){
            r.aimStoppedInputs++;r.aimStoppedMaximum=Math.max(r.aimStoppedMaximum,Math.abs(coordinate));r.aimStoppedMinimum=Math.min(r.aimStoppedMinimum,Math.abs(coordinate));
            if(!newCast&&r.aimPreviousRaw!=null&&aimMagnitude(r.aimPreviousRaw)<1e-3&&clock>r.aimPreviousClock){
                float elapsed=(float)((clock-r.aimPreviousClock)/20),decay=(float)Math.exp((elapsed*(float)-Math.log(2))/.10354280471801758f);
                float[] expected=new float[4];boolean active=false;
                for(int i=0;i<4;i++){expected[i]=r.aimPreviousFiltered[i]*decay;active|=Math.abs(expected[i])>1e-4;}
                for(int i=0;i<4;i++)r.aimFilterError=Math.max(r.aimFilterError,Math.abs(filtered[i]-(active?expected[i]:0)));
                r.aimDecayChecks++;
            }
        }
        if(r.aimInputs.size()<140&&(newCast||mc.level.getGameTime()-r.aimInputRecord>=2)){
            r.aimInputRecord=mc.level.getGameTime();var row=GSON.toJsonTree(snapshot).getAsJsonObject();
            row.addProperty("actual_render_frame",GuardianPoseSockets.frame());row.addProperty("client_tick",mc.level.getGameTime());
            row.addProperty("actual_player_yaw",actualYaw);row.addProperty("actual_player_yaw_delta_since_prior_observed_input",yawDelta);
            row.addProperty("actual_sprint",mc.player.isSprinting());r.aimInputs.add(row);
        }
        r.aimPreviousCast=cast;r.aimPreviousUpdates=updates;r.aimPreviousClock=clock;r.aimPreviousFiltered=filtered;r.aimPreviousRaw=raw;r.aimPreviousYaw=actualYaw;
    }
    private static Object hierarchyField(Object receiver,String name){
        for(Class<?> type=receiver.getClass();type!=null;type=type.getSuperclass())try{var value=type.getDeclaredField(name);value.setAccessible(true);return value.get(receiver);}
        catch(NoSuchFieldException ignored){}catch(IllegalAccessException error){throw new IllegalStateException(error);}
        throw new IllegalStateException("Actual consumer field missing: "+name);
    }
    private static double aimArmorError(Minecraft mc,AbstractClientPlayer player,PlayerModel<?> model){
        if(player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).getItem()!=net.minecraft.world.item.Items.IRON_CHESTPLATE)return Double.NaN;
        var renderer=mc.getEntityRenderDispatcher().getRenderer(player);var layers=hierarchyField(renderer,"layers");
        if(layers instanceof Iterable<?> entries)for(var layer:entries)if(layer.getClass().getSimpleName().equals("HumanoidArmorLayer")){
            var outer=hierarchyField(layer,"outerModel");
            if(!(outer instanceof net.minecraft.client.model.HumanoidModel<?> armor))return Double.NaN;
            double largest=0;var actual=List.of(armor.head,armor.body,armor.leftArm,armor.rightArm,armor.leftLeg,armor.rightLeg);
            var skin=List.of(model.head,model.body,model.leftArm,model.rightArm,model.leftLeg,model.rightLeg);
            for(int i=0;i<actual.size();i++){
                var a=actual.get(i);var b=skin.get(i);float[] av={a.xRot,a.yRot,a.zRot},bv={b.xRot,b.yRot,b.zRot};
                for(int j=0;j<3;j++){if(!Float.isFinite(av[j])||!Float.isFinite(bv[j]))return Double.NaN;largest=Math.max(largest,Math.abs(av[j]-bv[j]));}
            }return largest;
        }return Double.NaN;
    }
    private static void observeSolarAimPose(Minecraft mc,Run r,AbstractClientPlayer player,PlayerModel<?> model,float partial){
        var snapshot=NativeGuardianSuperMotion.dynamicAimSnapshot(player);long frame=GuardianPoseSockets.frame(),tick=mc.level.getGameTime();
        if(!Boolean.TRUE.equals(snapshot.get("actual_cast_matches_history"))||!Boolean.TRUE.equals(snapshot.get("complete_pose_consumed"))
            ||Math.abs(aimNumber(snapshot,"pose_requested_clock")-(tick+(double)partial))>.003
            ||!player.onGround()||!player.isSprinting()||player.getDeltaMovement().horizontalDistance()<=.025)return;
        if(aimNumber(snapshot,"pose_channels")!=27)r.fail("solar_aim_complete_source_pose_channels_missing");
        if(!(snapshot.get("source_samples") instanceof List<?> weights)||weights.size()!=2)r.fail("solar_aim_actual_grid_samples_missing");
        else {double total=0;for(var value:weights){
            if(!(value instanceof Map<?,?> entry)||!(entry.get("frame") instanceof Number knot)||!(entry.get("weight") instanceof Number weight)
                ||knot.intValue()<0||knot.intValue()>4||!Double.isFinite(weight.doubleValue())||weight.doubleValue()<0||weight.doubleValue()>1){r.fail("solar_aim_actual_grid_weight_invalid");continue;}
            total+=weight.doubleValue();}if(Math.abs(total-1)>1e-6)r.fail("solar_aim_actual_grid_weights_do_not_sum_to_one");}
        double coordinate=aimNumber(snapshot,"pose_source_coordinate");
        if(coordinate>.001)r.aimPositivePoses.add(frame);
        if(coordinate<-.001)r.aimNegativePoses.add(frame);
        var draw=r.solarWrist;boolean same=draw!=null&&draw.frame()==frame&&r.skinPoseFrame==frame
            &&r.actualSkinPoses.getOrDefault(draw.poseClip(),Set.of()).containsAll(List.of("leftArm","rightArm"));
        if(same){long cast=(long)aimNumber(snapshot,"cast_id");r.aimSamePoses.add(frame);r.aimConsumedCasts.add(cast);r.aimPoseCasts.put(frame,cast);}
        double armorError=aimArmorError(mc,player,model);
        if(Double.isFinite(armorError)){r.aimArmorPoses.add(frame);r.aimArmorError=Math.max(r.aimArmorError,armorError);}
        if(r.aimPoses.size()<100&&tick-r.aimPoseRecord>=2){r.aimPoseRecord=tick;var row=GSON.toJsonTree(snapshot).getAsJsonObject();
            row.addProperty("actual_render_frame",frame);row.addProperty("client_tick",tick);row.addProperty("actual_same_frame_skin_prop_completed_pose",same);
            row.addProperty("actual_chest_armor_pose_observed",Double.isFinite(armorError));if(Double.isFinite(armorError))row.addProperty("actual_armor_rotation_error",armorError);
            row.addProperty("actual_player_sprint",player.isSprinting());row.addProperty("actual_horizontal_velocity",player.getDeltaMovement().horizontalDistance());r.aimPoses.add(row);}
    }
    private static Set<Long> aimSharedSubmittedFrames(Run r){
        var frames=new TreeSet<>(r.aimSamePoses);frames.retainAll(r.aimSubmittedFrames);frames.retainAll(r.aimArmorPoses);return frames;
    }
    private static Set<Long> aimSharedSubmittedCasts(Run r){
        var casts=new TreeSet<Long>();for(long frame:aimSharedSubmittedFrames(r))if(r.aimPoseCasts.containsKey(frame))casts.add(r.aimPoseCasts.get(frame));return casts;
    }
    private static boolean physicsAir(Run r){return r.spec.id().contains("_air_");}
    private static boolean physicsCancel(Run r){return r.spec.id().endsWith("_air_cancel");}
    private static void observeSolarPhysics(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now){
        var server=s.solarPhysics();var client=com.atlanticpho.destiny2mod.client.NativeSolarSuperMovementClient.status();
        boolean actualPaidIdentity=server!=null&&(r.physicsIdentity>0?server.castIdentity()==r.physicsIdentity
            :s.throwCast()==server.castIdentity()&&s.throwAction()==com.atlanticpho.destiny2mod.ability.NativeSolarSuperMovement.action(r.spec.superHash())
                &&s.superCharge()<FistsRules.CHARGE);
        if(r.superRequest>=0&&actualPaidIdentity&&server.inventoryHash()==r.spec.superHash()){
            if(r.physicsIdentity==0)r.physicsIdentity=server.castIdentity();
            if(server.castIdentity()!=r.physicsIdentity)r.fail("physics_command_changed_paid_cast_identity");
            r.paid|=s.superCharge()<FistsRules.CHARGE;
            if(!server.powered()&&!server.active()&&server.appliedTicks()==0
                &&server.stopReason().equals("source_zero_duration_contact_branch"))r.physicsGround=true;
            if(server.appliedTicks()>r.physicsLastServerStep){
                r.physicsLastServerStep=server.appliedTicks();r.physicsServerSteps=Math.max(r.physicsServerSteps,server.appliedTicks());
                r.physicsFormulaError=Math.max(r.physicsFormulaError,physicsStepError(server));
                if(s.actualVelocity().distanceTo(server.lastOutput())<=1e-6)r.physicsWrites++;
            }
            if(!server.active()&&server.powered()){
                r.physicsNatural|=server.stopReason().equals("source_duration_complete")&&server.remaining()<=0;
                r.physicsLanded|=server.stopReason().equals("host_ground_contact")&&s.grounded()&&s.verticalCollisionBelow();
                if(r.cancelRequest>=0&&server.remaining()>0)r.physicsCancelled=true;
            }
            if(client!=null&&client.castIdentity()==server.castIdentity()){
                r.physicsClientSteps=Math.max(r.physicsClientSteps,client.appliedTicks());
                if(client.appliedTicks()>0)r.physicsFormulaError=Math.max(r.physicsFormulaError,physicsStepError(client));
                if(!client.powered()&&!client.active()&&client.appliedTicks()==0)r.physicsClientGround=true;
                if(server.initialVelocity().distanceTo(client.initialVelocity())<1e-9
                    &&server.horizontalDirection().distanceTo(client.horizontalDirection())<1e-9
                    &&server.horizontalTarget()==client.horizontalTarget()&&server.verticalTarget()==client.verticalTarget())r.physicsCaptureMatches++;
                else r.fail("client_physics_capture_differs_from_paid_server_capture");
            }
        }
        if(r.physicsFlight>0&&r.superRequest>=0){
            if(s.airCast()==r.physicsFlight){
                if(r.physicsFlightRetired||s.airStart()!=r.physicsFlightStart||s.airDuration()!=r.physicsFlightDuration
                    ||s.tick()-s.airStart()>=s.airDuration())r.fail("physical_command_restarted_or_extended_accepted_Flight");
            }else if(s.airCast()==0)r.physicsFlightRetired=true;
            else r.fail("physical_command_replaced_accepted_Flight_without_new_jump_input");
        }
        if(r.physicsFrames.size()<128&&(s.tick()%2==0||r.cancelRequest==now)){
            var row=new JsonObject();row.addProperty("client_tick",now);row.addProperty("server_tick",s.tick());
            row.addProperty("actor_tick",s.actorTick());row.add("server_command",GSON.toJsonTree(server));row.add("client_command",GSON.toJsonTree(client));
            row.add("actual_server_velocity",GSON.toJsonTree(s.actualVelocity()));row.add("actual_client_velocity",GSON.toJsonTree(mc.player.getDeltaMovement()));
            row.addProperty("client_on_ground",mc.player.onGround());row.addProperty("client_vertical_collision_below",mc.player.verticalCollisionBelow);
            row.addProperty("server_on_ground",s.grounded());row.addProperty("server_vertical_collision_below",s.verticalCollisionBelow());
            row.addProperty("actual_action",s.throwAction());row.addProperty("actual_action_identity",s.throwCast());
            row.addProperty("actual_action_start",s.throwStart());row.addProperty("actual_action_duration",s.throwDuration());
            row.addProperty("accepted_Flight_identity",s.airCast());row.addProperty("accepted_Flight_start",s.airStart());row.addProperty("accepted_Flight_duration",s.airDuration());
            row.addProperty("actual_player_owns_camera",mc.getCameraEntity()==mc.player);r.physicsFrames.add(row);
        }
    }
    /** Independent source-formula check over a real command's observed input
     * and output. This never calls capture(), step(), a pose or a cast method. */
    private static double physicsStepError(com.atlanticpho.destiny2mod.ability.NativeSolarSuperMovement.Status s){
        var p=com.atlanticpho.destiny2mod.ability.NativeSolarSuperMovement.parameters(s.inventoryHash(),s.powered());
        var input=s.lastInput();var d=s.horizontalDirection();float horizontal=(float)NativeSkillMetric.sourceUnits(input.horizontalDistance()*20);
        if(input.x*d.x+input.z*d.z<0)horizontal=-horizontal;
        float vertical=(float)NativeSkillMetric.sourceUnits(input.y*20);
        float hstep=p.horizontalRate()*(30f*(1f/20f)),vstep=p.verticalRate()*(30f*(1f/20f));
        float h=horizontal>s.horizontalTarget()?Math.max(s.horizontalTarget(),horizontal-hstep):Math.min(s.horizontalTarget(),horizontal+hstep);
        float v=vertical>s.verticalTarget()?Math.max(s.verticalTarget(),vertical-vstep):Math.min(s.verticalTarget(),vertical+vstep);
        var expected=new net.minecraft.world.phys.Vec3(d.x*(NativeSkillMetric.blocks(h)/20.0),NativeSkillMetric.blocks(v)/20.0,d.z*(NativeSkillMetric.blocks(h)/20.0));
        return expected.distanceTo(s.lastOutput());
    }
    private static void solarPhysicsTick(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now,int age){
        mc.options.setCameraType(CameraType.FIRST_PERSON);keys(mc,false,false,false,false,false);
        if(mc.getCameraEntity()!=mc.player){r.fail("physics_input_owner_was_not_local_player");mc.setCameraEntity(mc.player);}
        if(r.superRequest<0){
            boolean aim=age>=14&&age<=22;keys(mc,aim,aim,false,false,aim);
            IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(aim);
            if(age<30||r.ordinaryModifierSamples<2||r.ordinaryAimSamples<2||s==null||s.index()!=r.index)return;
            if(physicsAir(r)){
                if(r.activationJump<0){
                    if(!mc.player.onGround()||!mc.player.verticalCollisionBelow||!s.grounded()||!s.verticalCollisionBelow())return;
                    r.activationJump=now;keys(mc,false,false,true,false,false);input("physics_real_ground_jump_key",now);return;
                }
                if(mc.player.onGround()||s.grounded())return;
                if(!r.secondJump&&now-r.activationJump>=3){NetworkHandler.sendToServer(new GuardianJumpPacket());r.secondJump=true;input("physics_real_lift_request",now);return;}
                if(!r.secondJump||s.airCast()==0||now-r.activationJump<5)return;
                r.physicsFlight=s.airCast();r.physicsFlightStart=s.airStart();r.physicsFlightDuration=s.airDuration();
            }else{
                if(!mc.player.onGround()||!mc.player.verticalCollisionBelow||!s.grounded()||!s.verticalCollisionBelow())r.physicsContactSamples=0;
                if(s.tick()<=r.physicsContactTick)return;
                r.physicsContactSamples=s.tick()==r.physicsContactTick+1?r.physicsContactSamples+1:1;r.physicsContactTick=s.tick();
                if(r.physicsContactSamples<3)return;
            }
            NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.superRequest=now;
            input("physics_real_paid_initial_super_request",now);return;
        }
        if(r.cancelRequest>=0){
            if(r.recovered>=0){long at=now-r.recovered;
                keys(mc,at>=12&&at<=32||at>=38&&at<=60,at>=12&&at<=32||at>=38&&at<=60,false,false,at>=12&&at<=32);
                if(at==12)input("physics_restore_real_gun_ADS_and_forward_input",now);
                if(at==38)input("physics_restore_real_forward_and_sprint_input",now);
            }return;
        }
        if(s==null||s.index()!=r.index)return;var status=s.solarPhysics();
        if(status==null||status.castIdentity()!=r.physicsIdentity)return;
        if(physicsCancel(r)&&status.active()&&status.appliedTicks()>=4){
            mc.player.connection.sendCommand("d2motionfeedback cancel");r.cancelRequest=now;
            input("physics_normal_GuardianAbilities_cancel_lifecycle_while_command_active",now);return;
        }
        if(!physicsCancel(r)&&(r.physicsNatural||r.physicsLanded||!physicsAir(r)&&r.physicsGround)
            &&s.superCast()>0&&s.busy()==0){
            NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.cancelRequest=now;
            input("physics_normal_slot3_exit_after_observed_command_termination",now);
        }
    }
    private static boolean sameGunModifiers(GuardianMotionFeedbackFixture.Snapshot a,GuardianMotionFeedbackFixture.Snapshot b){
        return a!=null&&a.gunWeightPresent()==b.gunWeightPresent()&&a.gunExtraPresent()==b.gunExtraPresent()
            &&Math.abs(a.gunWeightAmount()-b.gunWeightAmount())<1e-7&&Math.abs(a.gunExtraAmount()-b.gunExtraAmount())<1e-7
            &&a.gunWeightOperation().equals(b.gunWeightOperation())&&a.gunExtraOperation().equals(b.gunExtraOperation());
    }
    /** Read the actual server holder/attributes and client input owner once per
     * server tick. These are observations, never attribute or aim setters. */
    private static void observeSuperMobility(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now){
        if(r.ready<0||s.tick()<=r.lastMobilityServer)return;r.lastMobilityServer=s.tick();
        var client=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(mc.player);
        var operator=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        boolean clientActive=com.atlanticpho.destiny2mod.client.SuperClient.active(mc.player);
        boolean paidOwner=s.superHash()==r.spec.superHash()&&s.superCast()>0&&s.replacesHeldGun();
        String phase=r.superRequest<0?"ordinary_gun_before_super":r.cancelRequest>=0?"cancel_wait":r.roaming<0?"paid_windup":"roaming";
        if(r.superRequest<0&&!clientActive&&!s.replacesHeldGun()&&!s.reloading()&&s.drawCooldownMs()<=0){
            if(s.gunWeightPresent()||s.gunExtraPresent()){
                // Idle baseline is kept separately from the genuine ADS check;
                // extra speed can legitimately differ while aiming.
                if(!s.gunAiming()&&s.gunAimingProgress()<=1e-5){r.ordinaryGunBaseline=s;r.ordinaryModifierSamples++;}
            }
            if(s.gunAiming()&&s.gunAimingProgress()>0&&operator.isAim())r.ordinaryAimSamples++;
        }
        if(paidOwner&&client!=null&&client.inventoryHash()==r.spec.superHash()&&client.consumesWeapons()){
            if(r.superOwnershipObservedAt<0)r.superOwnershipObservedAt=s.tick();
            r.superOwnershipSamples++;
            // Ownership can be published after the gun tick in the accepting
            // server tick; keep that transition sample, then require cleanup.
            if(s.tick()-r.superOwnershipObservedAt>=2){
                if(s.gunWeightPresent()||s.gunExtraPresent())r.fail("weapon_replacing_super_retained_gun_movement_modifier");
                if(s.gunAiming()||s.gunAimingProgress()>1e-5||operator.isAim())r.fail("weapon_replacing_super_retained_gun_ADS_owner");
            }
            long at=r.roaming<0?-1:now-r.roaming;
            if(at>=10&&at<=44&&s.grounded()&&s.busy()==0&&s.sprinting()){
                r.superSprintSamples++;
                if(r.lastSuperTravelTick>=0&&s.tick()-r.lastSuperTravelTick<=2)r.superSprintTravel+=Math.max(0,s.distance()-r.lastSuperDistance);
                r.lastSuperTravelTick=s.tick();r.lastSuperDistance=s.distance();
            }
            if(mc.options.keyAttack.isDown()||mc.options.keyUse.isDown()){
                r.superInputSamples++;
                if(com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerSprint.stopSprint||s.gunStopSprint())
                    r.fail("super_primary_or_secondary_retained_gun_stop_sprint_latch");
            }
        }
        if(r.cancelRequest>=0&&s.superCast()==0&&!s.replacesHeldGun()&&!clientActive&&client==null){
            if(r.recovered<0){r.recovered=now;input("normal_super_cancel_server_and_client_ownership_released",now);}
            phase="ordinary_gun_recovery";long elapsed=now-r.recovered;
            if(!s.instance().equals(r.ordinaryGunBaseline==null?"":r.ordinaryGunBaseline.instance()))r.fail("super_cancel_changed_retained_gun_identity");
            if(r.ordinaryGunBaseline!=null&&s.ammo()!=r.ordinaryGunBaseline.ammo())r.fail("super_inputs_changed_retained_gun_ammunition");
            if(elapsed>=4&&elapsed<10&&sameGunModifiers(r.ordinaryGunBaseline,s))r.restoredModifierSamples++;
            if(elapsed>=14&&elapsed<=32&&s.gunAiming()&&s.gunAimingProgress()>0&&operator.isAim()){
                r.restoredAimSamples++;if(s.sprinting())r.fail("ordinary_gun_ADS_no_longer_prevents_sprint_after_super_cancel");
            }
            if(elapsed>=43&&elapsed<=60&&s.grounded()&&!s.gunAiming()&&s.sprinting()){
                r.restoredSprintSamples++;
                if(r.lastRestoreTravelTick>=0&&s.tick()-r.lastRestoreTravelTick<=2)r.restoredSprintTravel+=Math.max(0,s.distance()-r.lastRestoreDistance);
                r.lastRestoreTravelTick=s.tick();r.lastRestoreDistance=s.distance();
            }
        }
        if(r.mobilityFrames.size()<190&&(s.tick()%2==0||r.cancelRequest==now||r.recovered==now)){
            var row=GSON.toJsonTree(s).getAsJsonObject();row.addProperty("phase",phase);row.addProperty("client_tick",now);
            row.addProperty("client_super_consumes_gun",clientActive);row.addProperty("client_gun_ADS",operator.isAim());
            row.addProperty("client_gun_ADS_progress",operator.getClientAimingProgress(1));
            row.addProperty("client_sprinting",mc.player.isSprinting());row.addProperty("client_horizontal_velocity",mc.player.getDeltaMovement().horizontalDistance());
            row.addProperty("actual_forward_key",mc.options.keyUp.isDown());row.addProperty("actual_sprint_key",mc.options.keySprint.isDown());
            row.addProperty("actual_primary_key",mc.options.keyAttack.isDown());row.addProperty("actual_secondary_key",mc.options.keyUse.isDown());
            row.addProperty("client_gun_stop_sprint",com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerSprint.stopSprint);
            r.mobilityFrames.add(row);
        }
    }

    private static boolean hunterGoldenTP(Run r){return r!=null&&r.spec.kind().equals("hunter_solar")
        &&r.spec.id().endsWith("_air")&&(r.spec.superHash()==375052468L||r.spec.superHash()==375052469L);}
    private static void hunterTPCoverage(Run r,String reason){if(r.hunterTPCoverage.size()<16)r.hunterTPCoverage.add(reason);}
    /** RETURN-only observer: reads the actual track arguments and already published State map. */
    public static void goldenTPTrack(net.minecraft.client.model.HumanoidModel<?> model,
            com.atlanticpho.destiny2mod.client.mobility.EmoteClient.Sample sample,net.minecraft.world.entity.LivingEntity entity,
            Map<net.minecraft.client.model.geom.ModelPart,?> states){
        var r=current;var mc=Minecraft.getInstance();
        if(!enabled()||!(hunterGoldenTP(r)||nativeMotionPlan&&hunterGoldenFP(r))||r.ready<0||entity!=mc.player||!(model instanceof PlayerModel<?> playerModel)||IrisShadowPass.active())return;
        try{
            r.hunterTPTrackReturns++;var active=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(mc.player);
            boolean owned=active!=null&&active.inventoryHash()==r.spec.superHash()&&active.castId()==r.hunterCast&&r.hunterCast>0;
            var parts=List.of(playerModel.leftArm,playerModel.rightArm,playerModel.leftSleeve,playerModel.rightSleeve);
            String[] roles={"left_arm","right_arm","left_sleeve","right_sleeve"};boolean cleared=true;
            String clipName=null;
            if(sample!=null&&field(GuardianMotionClips.class,"clips") instanceof Map<?,?> clips)
                for(var entry:clips.entrySet())if(GuardianMotionClips.get(String.valueOf(entry.getKey()))==sample.clip()){clipName=String.valueOf(entry.getKey());break;}
            for(int i=0;i<parts.size();i++){
                var part=parts.get(i);Object state=states.get(part);cleared&=state==null;r.hunterTPTrack.remove(part);
                if(state==null||!owned||sample==null)continue;
                var row=new JsonObject();row.addProperty("part_role",roles[i]);row.addProperty("actual_owner",mc.player.getId());
                row.addProperty("actual_parent",active.castId());row.addProperty("actual_inventory",active.inventoryHash());
                row.addProperty("actual_track_frame",GuardianPoseSockets.frame());row.addProperty("actual_clip_object",System.identityHashCode(sample.clip()));
                row.addProperty("source_clip_registered",clipName!=null);row.add("source_clip",clipName==null?JsonNull.INSTANCE:new JsonPrimitive(clipName));
                row.addProperty("actual_consumed_clip_length",sample.clip().length());row.add("actual_consumed_clip_channel_keys",GSON.toJsonTree(new TreeSet<>(sample.clip().tracks().keySet())));
                var counts=new JsonObject();for(String channel:List.of("leftHand.rotation","rightHand.rotation","leftArm.joint_rotation","rightArm.joint_rotation")){
                    var values=sample.clip().tracks().get(channel);if(values!=null)counts.addProperty(channel,values.size());else counts.add(channel,JsonNull.INSTANCE);}
                row.add("actual_consumed_clip_joint_track_frame_counts",counts);row.addProperty("actual_clip_is_consumed_object_not_recomputed_pose",true);
                var contract=sample.clip().tracks().get("weapon.mc_hand_anchor_contract");
                if(contract==null||contract.isEmpty()||contract.stream().anyMatch(f->f.x()!=4||f.y()!=16||f.z()!=9))throw new IllegalStateException("Actual consumed Golden body lacks constant two-segment P9 contract4");
                var sourceGrip=sample.clip().tracks().get("weapon.mc_source_grip_in_locator_blocks");
                if(sourceGrip==null||sourceGrip.isEmpty())throw new IllegalStateException("Actual consumed body lacks own source-grip track");
                row.addProperty("actual_hand_anchor_contract_version",(int)contract.getFirst().x());row.addProperty("actual_source_grip_track_frames",sourceGrip.size());
                row.addProperty("observer_sampled_contract_or_source_grip",false);
                row.addProperty("sample_time",sample.time());row.addProperty("sample_weight",sample.weight());row.addProperty("actual_part_object",System.identityHashCode(part));r.hunterTPTrack.put(part,row);
            }
            if(cleared&&active==null&&r.hunterCast>0&&r.recovered>=0&&r.hunterTPResetRows.size()<4&&r.hunterTPResetFrames.add(GuardianPoseSockets.frame())){
                var row=new JsonObject();row.addProperty("actual_frame",GuardianPoseSockets.frame());row.addProperty("actual_tick",mc.level.getGameTime());
                row.addProperty("actual_owner",mc.player.getId());row.addProperty("former_parent",r.hunterCast);row.addProperty("actual_all_four_State_entries_absent",true);
                row.addProperty("actual_roaming_parent_absent",true);row.addProperty("mesh_cache_required_to_clear",false);r.hunterTPResetRows.add(row);
            }
        }catch(RuntimeException error){hunterTPCoverage(r,"actual_track_RETURN_observer: "+error);}
    }
    /** Reads only after helper.render returns normally. Invisible/skipDraw is not a submitted skin. */
    public static void goldenTPRendered(net.minecraft.client.model.geom.ModelPart part,PoseStack pose,boolean returned,Object state,Object mesh){
        var r=current;var mc=Minecraft.getInstance();
        if(!enabled()||!(hunterGoldenTP(r)||nativeMotionPlan&&hunterGoldenFP(r))||r.ready<0||IrisShadowPass.active()||mc.player==null||mc.getCameraEntity()!=mc.player)return;
        if(!returned||!part.visible||part.skipDraw||state==null||mesh==null)return;
        try{
            JsonObject tracked=r.hunterTPTrack.get(part);if(tracked==null)return;
            if(field(state,"owner")!=mc.player||number(state,"parent")!=r.hunterCast
                ||tracked.get("actual_track_frame").getAsLong()!=GuardianPoseSockets.frame()
                ||number(state,"frame")!=GuardianPoseSockets.frame())return;
            var active=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(mc.player);
            if(active==null||active.castId()!=r.hunterCast||active.inventoryHash()!=r.spec.superHash())return;
            var elbow=(org.joml.Quaternionf)field(state,"elbow");var palm=(Vector3f)field(state,"palm");
            var row=tracked.deepCopy();String role=row.get("part_role").getAsString(),side=role.startsWith("left")?"left":"right";
            row.addProperty("actual_frame",GuardianPoseSockets.frame());row.addProperty("actual_tick",mc.level.getGameTime());
            row.addProperty("actual_normal_render_return",true);row.addProperty("socket_world_pass_at_callback",GuardianPoseSockets.worldPass());
            row.addProperty("visible",part.visible);row.addProperty("skipDraw",part.skipDraw);row.addProperty("actual_State_object",System.identityHashCode(state));row.addProperty("actual_mesh_object",System.identityHashCode(mesh));
            row.add("actual_elbow_xyzw",GSON.toJsonTree(new float[]{elbow.x,elbow.y,elbow.z,elbow.w}));
            row.add("actual_continuous_geometry_palm_pixels",GSON.toJsonTree(new float[]{palm.x,palm.y,palm.z}));
            row.addProperty("actual_palm_semantics","MC_P9_inside_continuous_lower_no_independent_Hand_rotation");
            row.addProperty("actual_State_frame",number(state,"frame"));row.addProperty("actual_State_left",Boolean.TRUE.equals(field(state,"left")));
            row.add("actual_final_ModelPart_pose_9",GSON.toJsonTree(new float[]{part.x,part.y,part.z,part.xRot,part.yRot,part.zRot,part.xScale,part.yScale,part.zScale}));
            row.add("actual_parent_pose_16",GSON.toJsonTree(pose.last().pose().get(new float[16])));row.add("actual_parent_normal_9",GSON.toJsonTree(pose.last().normal().get(new float[9])));
            hunterTwoSegmentMesh(mesh,palm,row);
            Object upperCapture=field(state,"upperCapture");
            if(field(upperCapture,"part")!=part||number(upperCapture,"emittedVertices")<=0)
                throw new IllegalStateException("Golden upper surface has no actual successful consumer");
            row.addProperty("actual_emitted_upper_vertices",number(upperCapture,"emittedVertices"));
            row.addProperty("actual_emitted_upper_ModelPart",System.identityHashCode(field(upperCapture,"part")));
            row.add("actual_emitted_upper_mesh",GSON.toJsonTree(field(upperCapture,"mesh")));
            row.addProperty("actual_upper_bridge_active",field(state,"bridge")!=null);
            row.addProperty("observer_called_pose_or_mesh",false);row.addProperty("GPU_or_visual_acceptance",false);
            r.hunterTPLatest.put(role,row);if(role.endsWith("_arm"))r.hunterTPSkinDrawCount.merge(side,1,Integer::sum);
            // Register the original one-shot GPU observer only after this normal
            // PlayerRenderer has supplied the actual pair, before AFTER_LEVEL gun submission.
            if(role.endsWith("_arm")&&!r.hunterTPGpuRequested&&r.roaming>=0&&mc.level.getGameTime()-r.roaming>=55
                &&!mc.options.getCameraType().isFirstPerson()&&!mc.player.onGround()&&r.contactCameraSetupFrame==GuardianPoseSockets.frame()
                &&hunterTPSkinPhotoSamples(r,GuardianPoseSockets.frame()).size()==2){
                var server=GuardianMotionFeedbackFixture.snapshot();
                if(server!=null&&server.index()==r.index&&!server.grounded()&&server.superCast()==r.hunterCast
                    &&server.actualRoamingState()!=null&&server.actualRoamingState().castIdentity()==r.hunterCast
                    &&server.actualRoamingState().inventoryHash()==r.spec.superHash()){
                    com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenGpuObserver.requestObservation(mc.player,r.hunterCast,false);
                    r.hunterTPGpuRequested=true;r.hunterTPGpuRequestFrame=GuardianPoseSockets.frame();
                }
            }
            int count=r.hunterTPSampleCount.getOrDefault(side,0);if(count<16){r.hunterTPHandDrawRows.add(row.deepCopy());r.hunterTPSampleCount.put(side,count+1);}
        }catch(RuntimeException error){hunterTPCoverage(r,"actual_render_RETURN_observer: "+error);}
    }
    public static JsonArray currentGoldenSkinSurfaces(){
        return current==null?new JsonArray():hunterTPSkinPhotoSamples(current,GuardianPoseSockets.frame());
    }
    /** Read only the immutable mesh just consumed by the actual continuous emitter. */
    private static void hunterTwoSegmentMesh(Object mesh,Vector3f palm,JsonObject row){
        var fields=Arrays.stream(mesh.getClass().getRecordComponents()).map(java.lang.reflect.RecordComponent::getName).toList();
        if(!new HashSet<>(fields).equals(Set.of("upper","forearm","grow")))throw new IllegalStateException("Actual runtime skin mesh is not two continuous segments");
        var upper=(List<?>)field(mesh,"upper");var lower=(List<?>)field(mesh,"forearm");
        if(upper.isEmpty()||lower.isEmpty())throw new IllegalStateException("Actual two-segment mesh is empty");
        float[] bounds={Float.POSITIVE_INFINITY,Float.POSITIVE_INFINITY,Float.POSITIVE_INFINITY,Float.NEGATIVE_INFINITY,Float.NEGATIVE_INFINITY,Float.NEGATIVE_INFINITY};
        for(var quad:lower)for(var vertex:(List<?>)field(quad,"vertices"))for(int axis=0;axis<3;axis++){
            float value=((Number)field(vertex,axis==0?"x":axis==1?"y":"z")).floatValue();
            if(!Float.isFinite(value))throw new IllegalStateException("Actual lower mesh has nonfinite coordinates");
            bounds[axis]=Math.min(bounds[axis],value);bounds[axis+3]=Math.max(bounds[axis+3],value);
        }
        float grow=((Number)field(mesh,"grow")).floatValue();
        if(Math.abs(bounds[1]-4)>.0001f||Math.abs(bounds[4]-(10+grow))>.0001f)throw new IllegalStateException("Actual lower does not span elbow through original tip");
        if(palm==null||palm.x<bounds[0]||palm.x>bounds[3]||palm.y<bounds[1]||palm.y>bounds[4]||palm.z<bounds[2]||palm.z>bounds[5])throw new IllegalStateException("Actual P9 lies outside consumed continuous mesh");
        row.add("actual_mesh_fields",GSON.toJsonTree(fields));row.addProperty("actual_visible_segments",2);
        row.addProperty("actual_upper_vertices",upper.size()*4);row.addProperty("actual_continuous_lower_vertices",lower.size()*4);
        row.add("actual_continuous_lower_bounds_pixels",GSON.toJsonTree(bounds));row.addProperty("actual_mesh_grow",grow);
        row.addProperty("independent_Hand_surface_in_actual_mesh",false);row.addProperty("observer_constructed_or_emitted_geometry",false);
    }
    private static JsonArray hunterTPSkinPhotoSamples(Run r,long frame){
        var rows=new JsonArray();for(String role:List.of("left_arm","right_arm")){
            var row=r.hunterTPLatest.get(role);if(row==null||row.get("actual_frame").getAsLong()!=frame
                ||row.get("sample_weight").getAsFloat()<=0
                ||!row.get("actual_normal_render_return").getAsBoolean())return new JsonArray();rows.add(row.deepCopy());
        }return rows;
    }
    private static boolean hunterGoldenFP(Run r){return r!=null&&r.spec.kind().equals("hunter_solar")&&r.spec.id().endsWith("_ground")
        &&(r.spec.superHash()==375052468L||r.spec.superHash()==375052469L);}
    private static void hunterFPTwoSegmentCoverage(Run r,String reason){if(r.hunterFPTwoSegmentCoverage.size()<16)r.hunterFPTwoSegmentCoverage.add(reason);}
    /** Inspect the already baked cube/UV data; never render, compile or bake geometry. */
    private static JsonObject hunterFPTwoSegmentRawCube(net.minecraft.client.model.geom.ModelPart part){
        var cubes=(List<?>)field(part,"cubes");if(cubes.size()!=1)throw new IllegalStateException("Actual cached skin ModelPart is not the owned single cube");
        var cube=(net.minecraft.client.model.geom.ModelPart.Cube)cubes.getFirst();Object polygons=null;String sourceField="polygons";
        try{
            for(var f:cube.getClass().getDeclaredFields()){
                String name=f.getName();if(!name.equals("originalQuads")&&!name.matches("fd[^$]+\\$(?:.*\\$)?originalQuads\\$[0-9a-f]+"))continue;
                f.setAccessible(true);polygons=f.get(cube);sourceField=name;break;
            }
        }catch(ReflectiveOperationException error){throw new IllegalStateException("Actual original cube quads unavailable",error);}
        if(polygons==null){
            if(Arrays.stream(net.minecraft.client.model.geom.ModelPart.Cube.class.getInterfaces()).anyMatch(type->type.getName().equals("io.github.kosmx.bendylib.MutableCuboid")))
                throw new IllegalStateException("Actual Bendy cube has no readable original quads");
            polygons=field(cube,"polygons");
        }
        if(!(polygons instanceof Object[] faces)||faces.length!=6)throw new IllegalStateException("Actual skin cube polygon count differs");
        float minX=Float.POSITIVE_INFINITY,minY=minX,minZ=minX,minU=minX,minV=minX,maxX=Float.NEGATIVE_INFINITY,maxY=maxX,maxZ=maxX,maxU=maxX,maxV=maxX;int vertices=0;
        for(var face:faces){var points=(Object[])field(face,"vertices");if(points.length!=4)throw new IllegalStateException("Actual skin cube quad count differs");
            for(var point:points){var p=(Vector3f)field(point,"pos");float uvU=((Number)field(point,"u")).floatValue(),uvV=((Number)field(point,"v")).floatValue();
                minX=Math.min(minX,p.x);maxX=Math.max(maxX,p.x);minY=Math.min(minY,p.y);maxY=Math.max(maxY,p.y);minZ=Math.min(minZ,p.z);maxZ=Math.max(maxZ,p.z);
                minU=Math.min(minU,uvU);maxU=Math.max(maxU,uvU);minV=Math.min(minV,uvV);maxV=Math.max(maxV,uvV);vertices++;
            }
        }
        var row=new JsonObject();row.addProperty("actual_cube_object",System.identityHashCode(cube));row.addProperty("actual_cube_count",cubes.size());
        row.addProperty("actual_raw_quad_source_field",sourceField);row.addProperty("actual_raw_quad_vertices",vertices);
        row.add("actual_cube_base_bounds_MC_pixels",GSON.toJsonTree(new float[]{cube.minX,cube.minY,cube.minZ,cube.maxX,cube.maxY,cube.maxZ}));
        row.add("actual_original_quad_bounds_MC_pixels",GSON.toJsonTree(new float[]{minX,minY,minZ,maxX,maxY,maxZ}));
        row.add("actual_original_UV_bounds",GSON.toJsonTree(new float[]{minU,minV,maxU,maxV}));
        row.addProperty("actual_cube_base_height_MC_pixels",cube.maxY-cube.minY);return row;
    }
    /** Called only after each original ordinary ModelPart.render returned normally. */
    public static void goldenFPModelPartReturned(net.neoforged.neoforge.client.event.RenderHandEvent event,PoseStack pose,
            net.minecraft.client.model.geom.ModelPart part,Map<Integer,?> skin,
            com.atlanticpho.destiny2mod.client.animation.NativeGuardianFPAssets.Pose value,int light,int overlay,int color){
        var r=current;var mc=Minecraft.getInstance();
        if(!enabled()||!hunterGoldenFP(r)||r.ready<0||mc.player==null||mc.getCameraEntity()!=mc.player
            ||!mc.options.getCameraType().isFirstPerson()||IrisShadowPass.active()||part==null||!part.visible||part.skipDraw)return;
        var parent=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(mc.player);
        if(parent==null||parent.castId()!=r.hunterCast||parent.inventoryHash()!=r.spec.superHash())return;
        boolean optionalSleeve=false;
        try{
            if(skin.size()>64)throw new IllegalStateException("Actual small SKIN cache bound exceeded");
            for(var entry:skin.entrySet()){
                int key=entry.getKey(),segment=(key>>1)&3;if((key&~31)!=0||segment>1)continue;Object shape=entry.getValue();
                if(field(shape,"model")!=part)continue;
                boolean left=(key&1)!=0,sleeve=(key&16)!=0,slim=(key&8)!=0;optionalSleeve=sleeve;
                String role=(left?"left":"right")+(sleeve?"_sleeve":"")+(segment==0?"_upper":"_lower");
                var row=hunterFPTwoSegmentRawCube(part);row.addProperty("part_role",role);row.addProperty("actual_owner",mc.player.getId());row.addProperty("actual_parent",parent.castId());
                row.addProperty("actual_frame",GuardianPoseSockets.frame());row.addProperty("actual_skin_cache_key",key);row.addProperty("actual_segment",segment);
                row.addProperty("left_bit1",left);row.addProperty("sleeve_bit16",sleeve);row.addProperty("slim_bit8",slim);
                row.addProperty("actual_SkinShape_object",System.identityHashCode(shape));row.addProperty("actual_drawn_ModelPart_object",System.identityHashCode(part));
                row.addProperty("actual_passed_ModelPart_is_cached_shape_model",true);row.addProperty("actual_original_ModelPart_render_normal_return",true);
                row.addProperty("actual_visible",part.visible);row.addProperty("actual_skipDraw",part.skipDraw);
                row.add("actual_ModelPart_pose_9",GSON.toJsonTree(new float[]{part.x,part.y,part.z,part.xRot,part.yRot,part.zRot,part.xScale,part.yScale,part.zScale}));
                row.add("actual_passed_pose_16",GSON.toJsonTree(pose.last().pose().get(new float[16])));row.add("actual_passed_normal_9",GSON.toJsonTree(pose.last().normal().get(new float[9])));
                row.addProperty("actual_RenderHandEvent_partial",event.getPartialTick());row.addProperty("actual_passed_packed_light",light);row.addProperty("actual_passed_overlay",overlay);row.addProperty("actual_passed_color",color);
                row.addProperty("actual_draw_arg_upper_length_pixels",value.upperLength());row.addProperty("actual_draw_arg_lower_length_pixels",value.lowerLength());
                row.addProperty("source_policy_lower_extra_Y_scale_already_in_passed_pose",segment==1?6f/8:1);
                row.addProperty("source_policy_continuous_palm_from_elbow_in_LL",1.25f);row.addProperty("source_policy_is_not_last_two_UV_rows_center",true);
                row.addProperty("observer_called_render_compile_bake_or_geometry_getter",false);row.addProperty("normal_return_and_raw_host_data_not_GPU_or_pixel_acceptance",true);
                if(row.get("actual_cube_base_height_MC_pixels").getAsFloat()!=(segment==0?4:8))throw new IllegalStateException("Actual cached two-segment cube base height differs for "+role);
                r.hunterFPTwoSegmentLatest.put(role,row);if(r.hunterFPTwoSegmentRows.size()<32)r.hunterFPTwoSegmentRows.add(row.deepCopy());return;
            }
            hunterFPTwoSegmentCoverage(r,"actual_passed_ModelPart_missing_from_ordinary_SKIN_cache");
        }catch(RuntimeException error){String reason="actual_FP_two_segment_ModelPart_RETURN_observer: "+error;
            if(optionalSleeve){if(r.hunterFPTwoSegmentOptionalCoverage.size()<16)r.hunterFPTwoSegmentOptionalCoverage.add(reason);}else hunterFPTwoSegmentCoverage(r,reason);}
    }
    private static JsonArray hunterFPTwoSegmentPhotoSamples(Run r,long frame){
        var rows=new JsonArray();for(String role:List.of("left_upper","left_lower","right_upper","right_lower")){
            var row=r.hunterFPTwoSegmentLatest.get(role);if(row==null||row.get("actual_frame").getAsLong()!=frame
                ||row.get("actual_parent").getAsLong()!=r.hunterCast||!row.get("actual_original_ModelPart_render_normal_return").getAsBoolean())return new JsonArray();rows.add(row.deepCopy());
        }return rows;
    }
    private static void requireHunterFPTwoSegment(Run r){
        boolean photo=SHOTS.asList().stream().map(JsonElement::getAsJsonObject).anyMatch(shot->shot.get("name").getAsString().equals(r.spec.id()+"-golden-first-person")
            &&shot.has("actual_Golden_FP_two_segment_skin_consumers")&&shot.getAsJsonArray("actual_Golden_FP_two_segment_skin_consumers").size()==4);
        if(!photo)hunterFPTwoSegmentCoverage(r,"actual_same_frame_FP_four_base_two_segment_skin_consumers_photo_missing");
        for(String reason:r.hunterFPTwoSegmentCoverage)r.fail("hunter_FP_two_segment_raw_coverage: "+reason);
    }
    /** Read only the actual SocketLayer getter RETURN; never call its computeIfAbsent path. */
    public static void goldenTPPalmReturned(AbstractClientPlayer actor,net.minecraft.client.model.geom.ModelPart part,Vector3f actual){
        var r=current;var mc=Minecraft.getInstance();
        if(!enabled()||!hunterGoldenTP(r)||r.ready<0||actor!=mc.player||actual==null||IrisShadowPass.active()||!part.visible||part.skipDraw)return;
        try{
            var track=r.hunterTPTrack.get(part);if(track==null||track.get("actual_track_frame").getAsLong()!=GuardianPoseSockets.frame())return;
            String role=track.get("part_role").getAsString();if(!role.endsWith("_arm"))return;
            var skin=r.hunterTPLatest.get(role);var parent=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(actor);
            if(skin==null||skin.get("actual_frame").getAsLong()!=GuardianPoseSockets.frame()
                ||skin.get("actual_part_object").getAsInt()!=System.identityHashCode(part)
                ||skin.get("actual_hand_anchor_contract_version").getAsInt()!=4||parent==null
                ||parent.inventoryHash()!=r.spec.superHash()||parent.castId()!=r.hunterCast)return;
            var row=new JsonObject();row.addProperty("part_role",role);row.addProperty("actual_owner",actor.getId());row.addProperty("actual_parent",parent.castId());
            row.addProperty("actual_part_object",System.identityHashCode(part));row.addProperty("actual_frame",GuardianPoseSockets.frame());
            row.addProperty("actual_socket_getter_return",true);row.add("actual_geometry_palm_pixels",GSON.toJsonTree(new float[]{actual.x,actual.y,actual.z}));
            var consumed=skin.getAsJsonArray("actual_continuous_geometry_palm_pixels");
            if(actual.x!=consumed.get(0).getAsFloat()||actual.y!=consumed.get(1).getAsFloat()||actual.z!=consumed.get(2).getAsFloat())throw new IllegalStateException("Actual getter P9 differs from consumed continuous geometry");
            row.addProperty("geometry_point_is_unrotated_continuous_P9",true);row.addProperty("independent_Hand_rotation_applied",false);
            row.add("actual_continuous_geometry_palm_pixels",consumed.deepCopy());
            row.add("actual_final_ModelPart_pose_9",GSON.toJsonTree(new float[]{part.x,part.y,part.z,part.xRot,part.yRot,part.zRot,part.xScale,part.yScale,part.zScale}));
            row.addProperty("observer_called_geometry_getter_or_sample",false);row.addProperty("host_argument_not_GPU_pixels",true);
            r.hunterTPPalmLatest.put(role,row);if(r.hunterTPPalmRows.size()<16)r.hunterTPPalmRows.add(row.deepCopy());
        }catch(RuntimeException error){hunterTPCoverage(r,"actual_geometry_palm_RETURN_observer: "+error);}
    }
    /** Original Gait->GuardianClipTransform result; no independent source sample is evaluated. */
    public static void hunterGaitConsumed(AbstractClientPlayer actor,GuardianMotionClips.Clip clip,String bone,TransformType type,
            GuardianActionPlayback.Sample sample,Vec3f incoming,Vec3f returned){
        var r=current;var mc=Minecraft.getInstance();
        if(!enabled()||!hunterGoldenTP(r)||r.ready<0||actor!=mc.player||IrisShadowPass.active()
            ||type!=TransformType.ROTATION||!Set.of("leftArm","rightArm").contains(bone)||clip==null||sample==null||incoming==null||returned==null)return;
        var motion=com.atlanticpho.destiny2mod.client.NativeHunterAirActionClient.motion(actor);
        var parent=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(actor);
        if(motion==null||motion.definition().action()!=34||parent==null||parent.castId()!=r.hunterCast||parent.inventoryHash()!=r.spec.superHash()
            ||!sample.active()||sample.weight()<=0)return;
        var row=new JsonObject();String role=bone.equals("leftArm")?"left_arm":"right_arm";
        row.addProperty("part_role",role);row.addProperty("actual_owner",actor.getId());row.addProperty("actual_parent",parent.castId());
        row.addProperty("actual_frame",GuardianPoseSockets.frame());row.addProperty("actual_independent_air_action",34);
        row.addProperty("actual_independent_air_identity",com.atlanticpho.destiny2mod.client.NativeHunterAirActionClient.instance(actor));
        row.addProperty("actual_clip_object",System.identityHashCode(clip));row.addProperty("actual_consumed_clip_length",clip.length());
        row.addProperty("bone",bone);row.addProperty("transform_type",type.name());row.addProperty("sample_time",sample.time());row.addProperty("sample_weight",sample.weight());
        row.addProperty("actual_sample_active",sample.active());row.add("actual_incoming_xyz",GSON.toJsonTree(new float[]{incoming.getX(),incoming.getY(),incoming.getZ()}));
        row.add("actual_returned_xyz",GSON.toJsonTree(new float[]{returned.getX(),returned.getY(),returned.getZ()}));
        row.addProperty("actual_Gait_ClipTransform_normal_return",true);row.addProperty("observer_sampled_or_reapplied_weight",false);
        r.hunterTPGaitLatest.put(role,row);if(r.hunterTPGaitRows.size()<32)r.hunterTPGaitRows.add(row.deepCopy());
    }
    private static JsonArray hunterTPPartPhotoRows(Run r,Map<String,JsonObject> latest,long frame){
        var rows=new JsonArray();for(String role:List.of("left_arm","right_arm")){
            var row=latest.get(role);if(row==null||row.get("actual_frame").getAsLong()!=frame
                ||row.get("actual_parent").getAsLong()!=r.hunterCast)return new JsonArray();rows.add(row.deepCopy());
        }return rows;
    }
    private static boolean hunterTPGeometryAndGaitPhotoReady(Run r,long frame){
        return hunterTPPartPhotoRows(r,r.hunterTPPalmLatest,frame).size()==2&&hunterTPPartPhotoRows(r,r.hunterTPGaitLatest,frame).size()==2;
    }
    private static boolean hunterBladeTP(Run r){return r!=null&&r.spec.kind().equals("hunter_solar")&&r.spec.superHash()==375052471L;}
    private static void hunterBladeTPCoverage(Run r,String reason){if(r.hunterBladeTPCoverage.size()<16)r.hunterBladeTPCoverage.add(reason);}
    /** Receives the one motionFrame object consumed inside the real Blade track. */
    public static void bladeTPFrameConsumed(net.minecraft.world.entity.LivingEntity actor,float partial,GuardianActionClient.MotionFrame frame){
        var r=current;var mc=Minecraft.getInstance();
        if(!enabled()||!hunterBladeTP(r)||r.ready<0||actor!=mc.player||IrisShadowPass.active())return;
        r.hunterBladeConsumed=frame;r.hunterBladeConsumedFrame=GuardianPoseSockets.frame();r.hunterBladeConsumedPartial=partial;
        if(frame!=null&&frame.definition().action()==141&&GuardianActionClient.actionKind(actor)==141){
            long identity=GuardianActionClient.actionInstance(actor);
            if(r.hunterBladeObservedIdentity==0)r.hunterBladeObservedIdentity=identity;
            else if(r.hunterBladeObservedIdentity!=identity)hunterBladeTPCoverage(r,"one_case_received_different_actual141_identity");
        }
    }
    public static void bladeTPTrack(net.minecraft.client.model.HumanoidModel<?> model,net.minecraft.world.entity.LivingEntity actor,float partial,
            Map<net.minecraft.client.model.geom.ModelPart,?> states){
        var r=current;var mc=Minecraft.getInstance();
        if(!enabled()||!hunterBladeTP(r)||r.ready<0||actor!=mc.player||!(model instanceof PlayerModel<?> p)||IrisShadowPass.active())return;
        try{
            r.hunterBladeTPTrackReturns++;var parts=List.of(p.leftArm,p.rightArm,p.leftSleeve,p.rightSleeve);
            String[] roles={"left_arm","right_arm","left_sleeve","right_sleeve"};boolean cleared=true;
            for(int i=0;i<parts.size();i++){
                var part=parts.get(i);var state=states.get(part);cleared&=state==null;r.hunterBladeTPTrack.remove(part);
                var frame=r.hunterBladeConsumed;
                if(state==null||frame==null||r.hunterBladeConsumedFrame!=GuardianPoseSockets.frame()
                    ||r.hunterBladeConsumedPartial!=partial||field(state,"owner")!=actor||field(state,"level")!=actor.level()
                    ||number(state,"identity")!=r.hunterBladeObservedIdentity||number(state,"frame")!=GuardianPoseSockets.frame()
                    ||field(state,"source")!=frame.clip()||frame.definition().action()!=141||!frame.sample().active()||frame.sample().weight()<=0)continue;
                else{
                    var row=new JsonObject();row.addProperty("part_role",roles[i]);row.addProperty("actual_owner",actor.getId());row.addProperty("actual_identity",r.hunterBladeObservedIdentity);
                    row.addProperty("actual_track_frame",GuardianPoseSockets.frame());row.addProperty("actual_part_object",System.identityHashCode(part));row.addProperty("actual_source_clip",frame.definition().clip());
                    row.addProperty("actual_source_object",System.identityHashCode(frame.clip()));row.addProperty("actual_consumed_MotionFrame_object",System.identityHashCode(frame));
                    row.addProperty("actual_setupAnim_partial",partial);row.addProperty("actual_source_time",frame.sample().time());row.addProperty("actual_lifetime_weight",frame.sample().weight());
                    row.addProperty("actual_motionframe_was_read_from_original_call_RETURN",true);row.addProperty("observer_recalled_motionFrame_or_reweighted_pose",false);
                    row.addProperty("actual_State_object",System.identityHashCode(state));r.hunterBladeTPTrack.put(part,row);
                }
            }
            if(cleared&&r.hunterBladeObservedIdentity>0&&r.recovered>=0&&GuardianActionClient.actionKind(actor)!=141
                &&r.hunterBladeTPResetRows.size()<4&&r.hunterBladeTPResetFrames.add(GuardianPoseSockets.frame())){
                var row=new JsonObject();row.addProperty("actual_frame",GuardianPoseSockets.frame());row.addProperty("actual_owner",actor.getId());
                row.addProperty("former_identity",r.hunterBladeObservedIdentity);row.addProperty("actual_all_four_State_entries_absent",true);
                row.addProperty("mesh_cache_required_to_clear",false);r.hunterBladeTPResetRows.add(row);
            }
        }catch(RuntimeException error){hunterBladeTPCoverage(r,"actual_Blade_track_RETURN_observer: "+error);}
    }
    public static void bladeTPRendered(net.minecraft.client.model.geom.ModelPart part,PoseStack pose,boolean returned,Object state){
        var r=current;var mc=Minecraft.getInstance();
        if(!enabled()||!hunterBladeTP(r)||r.ready<0||mc.player==null||IrisShadowPass.active()||!returned||!part.visible||part.skipDraw||state==null)return;
        try{
            var track=r.hunterBladeTPTrack.get(part);if(track==null||track.get("actual_track_frame").getAsLong()!=GuardianPoseSockets.frame()
                ||field(state,"owner")!=mc.player||field(state,"level")!=mc.level||number(state,"frame")!=GuardianPoseSockets.frame()
                ||number(state,"identity")!=r.hunterBladeObservedIdentity||GuardianActionClient.actionKind(mc.player)!=141
                ||GuardianActionClient.actionInstance(mc.player)!=r.hunterBladeObservedIdentity)return;
            Object all=field(com.atlanticpho.destiny2mod.client.mobility.NativeHunterGoldenThirdPersonHands.class,"MESHES");
            Object mesh=all instanceof Map<?,?> map?map.get(part):null;if(mesh==null){hunterBladeTPCoverage(r,"actual_shared_surface_mesh_cache_missing");return;}
            var elbow=(org.joml.Quaternionf)field(state,"elbow");var palm=(Vector3f)field(state,"palm");
            var row=track.deepCopy();String role=row.get("part_role").getAsString();row.addProperty("actual_frame",GuardianPoseSockets.frame());
            row.addProperty("actual_normal_Blade_render_return",true);row.addProperty("actual_shared_drawContinuousSurface_normal_return",true);
            row.addProperty("shared_return_reason","Blade.render straight-returns drawContinuousSurface; true+visible+nonempty actual two-part mesh identifies completed host surface emission");
            row.add("actual_elbow_xyzw",GSON.toJsonTree(new float[]{elbow.x,elbow.y,elbow.z,elbow.w}));
            row.add("actual_continuous_geometry_palm_pixels",GSON.toJsonTree(new float[]{palm.x,palm.y,palm.z}));row.addProperty("anchor_semantics","actual_Blade_continuous_MC_P9");
            hunterTwoSegmentMesh(mesh,palm,row);
            row.addProperty("actual_shared_mesh_object",System.identityHashCode(mesh));row.addProperty("actual_State_object",System.identityHashCode(state));
            row.add("actual_final_ModelPart_pose_9",GSON.toJsonTree(new float[]{part.x,part.y,part.z,part.xRot,part.yRot,part.zRot,part.xScale,part.yScale,part.zScale}));
            row.add("actual_parent_pose_16",GSON.toJsonTree(pose.last().pose().get(new float[16])));row.addProperty("host_surface_not_GPU_or_pixel_acceptance",true);
            row.addProperty("observer_computed_mesh_or_sampled_pose",false);r.hunterBladeTPLatest.put(role,row);
            if(r.hunterBladeTPRows.size()<32)r.hunterBladeTPRows.add(row.deepCopy());
        }catch(RuntimeException error){hunterBladeTPCoverage(r,"actual_Blade_render_RETURN_observer: "+error);}
    }
    private static JsonArray hunterBladeSkinPhotoSamples(Run r,long frame,long identity){
        var rows=new JsonArray();for(String role:List.of("left_arm","right_arm")){
            var row=r.hunterBladeTPLatest.get(role);if(row==null||row.get("actual_frame").getAsLong()!=frame
                ||row.get("actual_identity").getAsLong()!=identity||!row.get("actual_shared_drawContinuousSurface_normal_return").getAsBoolean())return new JsonArray();rows.add(row.deepCopy());
        }return rows;
    }
    private static int hunterBladeNativeDraws(Run r,long frame,long identity){
        var mc=Minecraft.getInstance();int count=0;for(var draw:com.atlanticpho.destiny2mod.client.NativeBladeBarrageSalvoClient.diagnosticDraws())
            if(draw.owner()==mc.player.getId()&&draw.identity()==identity&&draw.frame()==frame&&draw.nativeSubmittedPasses()>0&&"80CEEFD7".equals(draw.sourceModel()))count++;
        return count;
    }
    private static void requireHunterBladeTP(Run r){
        if(r.hunterBladeTPTrackReturns==0||r.hunterBladeTPRows.isEmpty())hunterBladeTPCoverage(r,"actual_Blade_track_and_surface_returns_missing");
        if(r.hunterBladeTPResetRows.isEmpty())hunterBladeTPCoverage(r,"actual_Blade_State_reset_after_normal_exit_missing");
        for(String suffix:List.of("-first-fan-retained","-final-fan-released")){
            boolean found=SHOTS.asList().stream().map(JsonElement::getAsJsonObject).anyMatch(shot->shot.get("name").getAsString().equals(r.spec.id()+suffix)
                &&shot.has("actual_Blade_TP_skin_consumers")&&shot.getAsJsonArray("actual_Blade_TP_skin_consumers").size()==2
                &&(!suffix.equals("-final-fan-released")||shot.get("actual_Blade_same_frame_held_draw_count").getAsInt()==0));
            if(!found)hunterBladeTPCoverage(r,"same_frame_Blade_two_actual_arms_photo_missing"+suffix);
        }
        for(String reason:r.hunterBladeTPCoverage)r.fail("hunter_Blade_TP_raw_coverage: "+reason);
    }
    private static void requireHunterTP(Run r){
        if(r.hunterTPTrackReturns==0||r.hunterTPSkinDrawCount.getOrDefault("left",0)==0||r.hunterTPSkinDrawCount.getOrDefault("right",0)==0)
            hunterTPCoverage(r,"actual_new_TP_skin_track_and_successful_render_missing");
        if(r.hunterTPResetFrames.isEmpty())hunterTPCoverage(r,"actual_new_TP_State_reset_after_exit_missing");
        if(!r.hunterTPPalmLatest.keySet().containsAll(List.of("left_arm","right_arm")))hunterTPCoverage(r,"actual_geometry_P9_getter_RETURN_for_both_parts_missing");
        if(!r.hunterTPGaitLatest.keySet().containsAll(List.of("left_arm","right_arm")))hunterTPCoverage(r,"actual_independent34_Gait_Arm_ROTATION_RETURN_missing");
        boolean photo=SHOTS.asList().stream().map(JsonElement::getAsJsonObject).anyMatch(shot->r.spec.id().equals(shot.get("case").getAsString())
            &&shot.has("actual_Golden_TP_skin_consumers")&&shot.getAsJsonArray("actual_Golden_TP_skin_consumers").size()==2
            &&shot.has("actual_Golden_GPU_same_frame")&&shot.get("actual_Golden_GPU_same_frame").getAsBoolean()
            &&shot.has("actual_Golden_TP_geometry_palms")&&shot.getAsJsonArray("actual_Golden_TP_geometry_palms").size()==2
            &&shot.has("actual_Golden_TP_Gait_consumers")&&shot.getAsJsonArray("actual_Golden_TP_Gait_consumers").size()==2);
        if(!photo)hunterTPCoverage(r,"one_side_camera_photo_with_two_actual_skin_and_three_gun_samples_missing");
        for(String reason:r.hunterTPCoverage)r.fail("hunter_TP_raw_coverage: "+reason);
    }
    /** Original shot targets survive skipped client ticks. Readiness is supplied
     * from the actual server roaming state and accepted187 cooldown below;
     * one request is emitted per target, never a same-tick catch-up loop. */
    private static boolean hunterGoldenShotDue(boolean deadshot,int sent,long at,long now,long lastRequestTick,
            long serverTick,long lastRequestServerTick,boolean ready,int acknowledged,long acceptedShotStart,int cooldown) {
        if(!ready||sent<0||sent>=(deadshot?6:3)||acknowledged!=sent
                ||now<=lastRequestTick||serverTick<=lastRequestServerTick)return false;
        if(sent>0&&(acceptedShotStart<0||serverTick<acceptedShotStart+cooldown))return false;
        int target=switch(sent){case 0->24;case 1->60;case 2->84;case 3->102;case 4->116;case 5->128;default->Integer.MAX_VALUE;};
        return at>=target;
    }
    /** Existing receive RETURN: only a real currently accepted187 can assign
     * the shared case's posture clock. This creates no cast, input or sample. */
    public static void goldenActualActionDelivered(com.atlanticpho.destiny2mod.network.GuardianActionPacket packet){
        var r=current;var mc=Minecraft.getInstance();
        if(!enabled()||!nativeMotionPlan||r==null||!r.spec.kind().equals("hunter_solar")||r.spec.superHash()!=375052468L
            ||r.ready<0||mc.player==null||packet.entityId()!=mc.player.getId()||packet.action()!=187
            ||GuardianActionClient.actionKind(mc.player)!=187||GuardianActionClient.actionInstance(mc.player)!=packet.instance()
            ||!com.atlanticpho.destiny2mod.client.NativeSkillClientClock.bound(mc.player.getId(),packet.instance()))return;
        var paid=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(mc.player);
        if(paid==null||paid.inventoryHash()!=r.spec.superHash()||paid.castId()!=r.hunterCast)return;
        if(r.sixGoldenDeliveredShots.add(packet.instance())&&r.sixGoldenDeliveredShots.size()==2){
            r.sixGoldenSecondShotIdentity=packet.instance();r.sixGoldenSecondShotStart=packet.start();r.sixGoldenSecondShotDuration=packet.duration();
        }
    }
    /** Test input windows split this accepted shot, rather than waiting until
     * the shot has ended. The original action/server duration is unchanged. */
    private static int hunterGoldenSecondShotPosture(double age,int duration){
        if(!Double.isFinite(age)||duration<=0||age<0||age>=duration)return 0;
        return age<duration*.5?1:2;
    }
    /** Normal view input follows the real target as Blade's source root lifts
     * the actor. Keeping pitch0 would test shots over its head, not aiming. */
    private static void bladeTargetView(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now){
        if(s==null||s.index()!=r.index||GuardianActionClient.actionKind(mc.player)!=141)return;
        // Keep the first real salvo aimed at the real target. After its actual
        // publication, ordinary look input sends the airborne second salvo into
        // clear sky. Its unmodified MC carrier must reach its own flight limit.
        var salvo=com.atlanticpho.destiny2mod.client.NativeBladeBarrageSalvoClient.phase(mc.player);
        if(r.spec.id().endsWith("_air")&&salvo!=null&&salvo.highestSalvo()>=0){
            mc.player.turn(net.minecraft.util.Mth.wrapDegrees(-mc.player.getYRot())/.15,(-75-mc.player.getXRot())/.15);
            if(r.hunterBladeAimTarget!=-2){r.hunterBladeAimTarget=-2;input("normal_view_turn_after_actual_first_Blade_salvo_for_unmodified_flight_expiry",now);}return;
        }
        var target=mc.level.getEntity(s.target());if(target==null||!target.isAlive())return;
        var point=target.getBoundingBox().getCenter();var eye=mc.player.getEyePosition();
        float pitch=mc.player.getXRot(),yaw=mc.player.getYRot();
        for(int i=0;i<8;i++){
            var origin=com.atlanticpho.destiny2mod.combat.NativeThirdPersonAim.cameraOrigin(mc.player,eye,pitch,yaw);
            var direction=com.atlanticpho.destiny2mod.combat.NativeThirdPersonAim.cameraDirection(pitch,yaw);
            var wanted=point.subtract(origin);
            double actualPitch=Math.toDegrees(Math.atan2(-direction.y,Math.hypot(direction.x,direction.z)));
            double actualYaw=Math.toDegrees(Math.atan2(-direction.x,direction.z));
            float dp=(float)(Math.toDegrees(Math.atan2(-wanted.y,Math.hypot(wanted.x,wanted.z)))-actualPitch);
            float dy=net.minecraft.util.Mth.wrapDegrees((float)(Math.toDegrees(Math.atan2(-wanted.x,wanted.z))-actualYaw));
            pitch=Math.clamp(pitch+dp,-89,89);yaw+=dy;
            if(Math.abs(dp)+Math.abs(dy)<.001)break;
        }
        mc.player.turn(net.minecraft.util.Mth.wrapDegrees(yaw-mc.player.getYRot())/.15,(pitch-mc.player.getXRot())/.15);
        if(r.hunterBladeAimTarget!=target.getId()){
            r.hunterBladeAimTarget=target.getId();input("normal_view_turn_tracks_actual_Blade_target_during_source_root_lift",now);
        }
    }
    private static void hunterSolarTick(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now,int age){
        boolean blade=r.spec.superHash()==375052471L,air=r.spec.id().endsWith("_air");
        boolean deadshot=r.spec.superHash()==375052469L;
        // Keep the original20tick observation tail, anchored to the real sixth187
        // server start. This is a camera window, not the6tick gameplay cooldown.
        double finalShotAge=r.hunterFinalShotIdentity>0&&r.hunterFinalShotStart>=0
            &&com.atlanticpho.destiny2mod.client.NativeSkillClientClock.bound(mc.player.getId(),r.hunterFinalShotIdentity)
            ?com.atlanticpho.destiny2mod.client.NativeSkillClientClock.serverTicks(mc.player.getId(),r.hunterFinalShotIdentity,mc.getTimer().getGameTimeDeltaPartialTick(false))-r.hunterFinalShotStart:Double.NaN;
        boolean finalDeadshotFP=deadshot&&r.hunterActualGoldenShots.size()==6&&finalShotAge>=0&&finalShotAge<20;
        boolean sixFx=NativeSolarSixFxClientObserver.enabled();
        long readyAge=nativeMotionPlan&&r.sixGoldenReadyEnd>=0&&s!=null?s.tick()-r.sixGoldenReadyEnd:-1;
        boolean standingTP=nativeMotionPlan&&r.sixGoldenFirstShotStart<0&&readyAge>=0&&readyAge<60;
        boolean firstShotFP=sixFx?(!standingTP&&(r.sixGoldenFirstShotStart<0||s==null||s.tick()<r.sixGoldenFirstShotStart+20))
            :r.roaming<0||now-r.roaming<50;
        // Both variants observe their own accepted TP READY. The first real
        // shot retains its FP recoil window; the short188 exit owns TP.
        boolean activationTP=sixFx&&r.superRequest>=0&&(r.sixGoldenReadyEnd<0||readyAge<0);
        boolean putAwayTP=nativeMotionPlan&&GuardianActionClient.actionKind(mc.player)==188;
        CameraType thirdPerson=shoulderPlan||nativeMotionPlan?CameraType.THIRD_PERSON_BACK:CameraType.THIRD_PERSON_FRONT;
        mc.options.setCameraType(blade?thirdPerson:
            activationTP||putAwayTP?thirdPerson:finalDeadshotFP||firstShotFP?CameraType.FIRST_PERSON:thirdPerson);
        if(mc.getCameraEntity()!=mc.player)mc.setCameraEntity(mc.player);
        if(hunterGoldenTP(r))r.contactCamera=!mc.options.getCameraType().isFirstPerson();
        keys(mc,false,false,false,false,false);
        if(r.superRequest<0){
            if(s!=null&&s.index()==r.index)r.ordinaryGunBaseline=s;
            if(air&&r.jump<0&&age>=6&&mc.player.onGround()){
                keys(mc,false,false,true,false,false);r.jump=now;input("hunter_real_ground_jump",now);return;
            }
            if(age>=10&&(!air||r.jump>=0&&!mc.player.onGround())){
                NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.superRequest=now;input("hunter_real_paid_super_request",now);
            }return;
        }
        if(s!=null&&s.index()==r.index){
            r.paid|=s.superCharge()<FistsRules.CHARGE&&(s.throwCast()>0||s.superCast()>0);
            r.realHit|=s.hit();
            if(!s.grounded())r.hunterAirSeen=true;
            if(!blade)hunterGoldenServer(r,s);
            else NativeBladeCompletionFeedback.server(s);
        }
        if(blade)bladeTargetView(mc,r,s,now);
        var active=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(mc.player);
        if(!blade&&active!=null&&active.inventoryHash()==r.spec.superHash()){
            if(r.roaming<0){r.roaming=now;r.hunterCast=active.castId();input("hunter_actual_paid_roaming_received",now);}
            long at=now-r.roaming;
            // Eligibility only, in the original photo window and after the real
            // parent is known. The later capture still requires actual same-frame draws.
            if(r.hunterCast>0&&active.castId()==r.hunterCast){
                if(!NativeSolarSixFxClientObserver.enabled()&&!air&&mc.options.getCameraType().isFirstPerson()&&at>=27&&at<49)
                    com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenGpuObserver.requestObservation(mc.player,r.hunterCast,true);
                // TP observation is selected only after the real helper returns both same-frame skin hands.
            }
            if(sixFx){
                // Same paid case: first shot remains FP ADS; later accepted
                // recoil must compose over actual crouch/walk locomotion.
                // Future posture batches leave a real FP hip window after READY.
                // This changes test inputs only; R41's missing window stays recorded.
                boolean initialHip=nativeMotionPlan&&r.sixGoldenReadyEnd>=0&&s!=null&&s.tick()<r.sixGoldenReadyEnd+6;
                keys(mc,at>=54&&at<100,at>=80&&at<100,false,false,!initialHip&&at>=14&&(r.sixGoldenFirstShotStart<0||s==null||s.tick()<r.sixGoldenFirstShotStart+16));
                mc.options.keyShift.setDown(at>=54&&at<76);
                if(nativeMotionPlan&&r.sixGoldenFirstShotStart<0){
                    keys(mc,false,false,false,false,readyAge>=6&&readyAge<60);
                    mc.options.keyShift.setDown(false);
                    float readyPitch=readyAge>=32&&readyAge<46?-60:readyAge>=46&&readyAge<60?60:0;
                    mc.player.setXRot(readyPitch);mc.player.xRotO=readyPitch;
                }
                if(nativeMotionPlan&&r.sixGoldenFirstShotStart>=0&&s!=null){
                    // Future batches anchor posture inputs to the real first
                    // accepted shot, so delayed READY cannot consume TP windows
                    // while the camera is still observing the FP recoil tail.
                    long shotAge=s.tick()-r.sixGoldenFirstShotStart;
                    boolean crouch=shotAge>=32&&shotAge<54,moving=shotAge>=60&&shotAge<84;
                    if(!deadshot&&r.sixGoldenSecondShotIdentity>0&&com.atlanticpho.destiny2mod.client.NativeSkillClientClock.bound(mc.player.getId(),r.sixGoldenSecondShotIdentity)){
                        double secondAge=com.atlanticpho.destiny2mod.client.NativeSkillClientClock.serverTicks(mc.player.getId(),r.sixGoldenSecondShotIdentity,
                            mc.getTimer().getGameTimeDeltaPartialTick(false))-r.sixGoldenSecondShotStart;
                        int posture=hunterGoldenSecondShotPosture(secondAge,r.sixGoldenSecondShotDuration);
                        if(posture!=0){crouch=posture==1;moving=posture==2;}
                    }
                    keys(mc,crouch||moving,moving,false,false,shotAge<16||crouch||shotAge>=88&&shotAge<112);
                    mc.options.keyShift.setDown(crouch);
                    if(shotAge>=90&&r.jump<0&&mc.player.onGround()){
                        mc.options.keyJump.setDown(true);r.jump=now;input("hunter_normal_ground_jump_during_paid_super",now);
                    }
                    if(r.jump>=0&&!r.secondJump&&!mc.player.onGround()&&now-r.jump>=4){
                        NetworkHandler.sendToServer(new GuardianJumpPacket());r.secondJump=true;
                        input("hunter_normal_second_jump_during_paid_super",now);
                    }
                    float viewPitch=shotAge>=20&&shotAge<26? -40:shotAge>=26&&shotAge<32?40:0;
                    if(shotAge<32||mc.options.getCameraType().isFirstPerson()){
                        mc.player.setXRot(viewPitch);mc.player.xRotO=viewPitch;
                    }else goldenTargetView(mc,r,s,now,shotAge);
                }
            }
            else keys(mc,at>=14&&at<42,at>=28&&at<42,at==44,false,at>=10&&at<18);
            var shotProfile=com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.profile(r.spec.superHash());
            var actualRoaming=s==null?null:s.actualRoamingState();
            boolean shotReady=s!=null&&s.index()==r.index&&s.superCast()==r.hunterCast&&s.replacesHeldGun()
                &&actualRoaming!=null&&actualRoaming.inventoryHash()==r.spec.superHash()
                &&actualRoaming.castIdentity()==r.hunterCast&&actualRoaming.ammo()>0&&actualRoaming.remainingTicks()>0;
            // Observe the actual READY end before requesting the first shot.
            // Four ADS idle ticks are an observation window, not a gameplay delay.
            if(sixFx)shotReady&=r.sixGoldenReadyEnd>=0&&s!=null&&s.tick()>=r.sixGoldenReadyEnd+(nativeMotionPlan?70:4);
            if(nativeMotionPlan&&r.hunterShotRequests>0&&r.sixGoldenFirstShotStart>=0&&s!=null){
                int afterFirst=switch(r.hunterShotRequests){case 1->40;case 2->deadshot?68:140;case 3->92;case 4->106;default->120;};
                shotReady&=s.tick()>=r.sixGoldenFirstShotStart+afterFirst;
            }
            // Golden accepts the next primary after its real gameplay cooldown,
            // even while the longer TP/FP source recoil animation is recovering.
            if(shotProfile!=null&&hunterGoldenShotDue(deadshot,r.hunterShotRequests,at,now,r.hunterLastShotRequestTick,
                    s==null?-1:s.tick(),r.hunterLastShotRequestServerTick,shotReady,r.hunterActualGoldenShots.size(),
                    r.hunterLastAcceptedShotStart,shotProfile.primaryCooldown())) {
                if(nativeMotionPlan&&r.hunterShotRequests==0){
                    mc.options.keyUse.setDown(true);mc.options.keyAttack.setDown(true);
                    input("hunter_actual_same_tick_ADS_and_primary_key_edge",now);
                }else NetworkHandler.sendToServer(new AbilityRequestPacket(5));
                r.hunterLastShotRequestTick=now;r.hunterLastShotRequestServerTick=s.tick();
                r.hunterShotRequests++;input("hunter_real_golden_shot_request",now);
            }
            if(at==47&&!mc.player.onGround()){NetworkHandler.sendToServer(new GuardianJumpPacket());input("hunter_actual_air_jump_during_roaming",now);}
            boolean marksmanObserved=!nativeMotionPlan||r.hunterActualGoldenShots.size()==3&&s!=null
                &&s.tick()>=r.hunterLastAcceptedShotStart+20&&s.tick()>=r.sixGoldenFirstShotStart+158;
            if(!deadshot&&at>=130&&marksmanObserved&&r.cancelRequest<0){NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.cancelRequest=now;input("hunter_normal_super_cancel",now);}
        }
        if(now-r.superRequest>=70&&active==null&&s!=null&&s.busy()==0&&s.throwCast()==0){
            if(r.recovered<0){r.recovered=now;input("hunter_actual_cast_and_roaming_cleanup",now);}
            if(deadshot&&r.cancelRequest<0&&s.superCast()==0&&!s.replacesHeldGun()&&r.hunterZeroAmmo&&r.hunterActualGoldenShots.size()==6)r.hunterNaturalAmmoExit=true;
        }
        if(r.recovered>=0){long at=now-r.recovered;boolean ads=at>=8&&at<=18;
            keys(mc,at>=8&&at<=18||at>=25&&at<=42,at>=8&&at<=18||at>=25&&at<=42,false,false,ads);
            var operator=IClientPlayerGunOperator.fromLocalPlayer(mc.player);operator.aim(ads);
            if(s!=null&&s.index()==r.index){
                if(r.ordinaryGunBaseline!=null&&(!s.instance().equals(r.ordinaryGunBaseline.instance())||s.ammo()!=r.ordinaryGunBaseline.ammo()))r.fail("hunter_super_changed_retained_gun_identity_or_ammo");
                if(at>=10&&at<=18&&s.gunAiming()&&operator.isAim())r.restoredAimSamples++;
                if(at>=29&&at<=42&&s.grounded()&&s.sprinting()&&!s.gunAiming())r.restoredSprintSamples++;
            }
        }
    }
    /** Ordinary mouse-view input follows the target through the real shoulder
     * camera before later TP shots. The server retains its normal ray/hit path. */
    private static void goldenTargetView(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now,long shotAge){
        var target=mc.level.getEntity(s.target());if(target==null||!target.isAlive())return;
        var point=target.getBoundingBox().getCenter();var eye=mc.player.getEyePosition();
        float pitch=mc.player.getXRot(),yaw=mc.player.getYRot();
        for(int i=0;i<8;i++){
            var source=com.atlanticpho.destiny2mod.combat.NativeThirdPersonCameraProfile.sample(pitch);
            var camera=com.atlanticpho.destiny2mod.combat.NativeHunterGoldenCameraProfile.adapt(source,r.spec.superHash(),
                com.atlanticpho.destiny2mod.client.NativeHunterGoldenAim.aiming(mc.player),mc.player.getEyeHeight());
            var origin=com.atlanticpho.destiny2mod.combat.NativeThirdPersonAim.cameraOrigin(mc.player,eye,yaw,camera);
            var direction=com.atlanticpho.destiny2mod.combat.NativeThirdPersonAim.cameraDirection(pitch,yaw);var wanted=point.subtract(origin);
            float dp=(float)(Math.toDegrees(Math.atan2(-wanted.y,Math.hypot(wanted.x,wanted.z)))-Math.toDegrees(Math.atan2(-direction.y,Math.hypot(direction.x,direction.z))));
            float dy=net.minecraft.util.Mth.wrapDegrees((float)(Math.toDegrees(Math.atan2(-wanted.x,wanted.z))-Math.toDegrees(Math.atan2(-direction.x,direction.z))));
            pitch=Math.clamp(pitch+dp,-89,89);yaw+=dy;if(Math.abs(dp)+Math.abs(dy)<.001)break;
        }
        mc.player.turn(net.minecraft.util.Mth.wrapDegrees(yaw-mc.player.getYRot())/.15,(pitch-mc.player.getXRot())/.15);
        if(shotAge==32)input("hunter_normal_view_turn_tracks_actual_Golden_target_through_shoulder_camera",now);
    }
    private static void hunterGoldenServer(Run r,GuardianMotionFeedbackFixture.Snapshot s){
        var actual=s.actualRoamingState();
        if(actual==null||actual.inventoryHash()!=r.spec.superHash()||actual.castIdentity()<=0
            ||actual.castIdentity()!=s.superCast()||!s.replacesHeldGun()||s.tick()==r.hunterGoldenAmmoRead)return;
        r.hunterGoldenAmmoRead=s.tick();
        if(r.hunterCast>0&&actual.castIdentity()!=r.hunterCast)return;
        if(r.hunterInitialSuperAmmo<0)r.hunterInitialSuperAmmo=actual.ammo();
        if(s.throwAction()==186)r.sixGoldenReadyEnd=Math.max(r.sixGoldenReadyEnd,s.throwStart()+s.throwDuration());
        if(s.throwAction()==187&&s.throwCast()>0){
            r.hunterLastAcceptedShotStart=Math.max(r.hunterLastAcceptedShotStart,s.throwStart());
            if(r.sixGoldenFirstShotStart<0)r.sixGoldenFirstShotStart=s.throwStart();
            r.hunterActualGoldenShots.add(s.throwCast());
            if(actual.ammo()==0){r.hunterFinalShotIdentity=s.throwCast();r.hunterFinalShotStart=s.throwStart();}
        }
        if(actual.ammo()!=r.hunterLastSuperAmmo){
            var row=new JsonObject();row.addProperty("actual_server_tick",s.tick());row.addProperty("actual_parent",actual.castIdentity());
            row.addProperty("actual_super_ammo",actual.ammo());row.addProperty("actual_action",s.throwAction());row.addProperty("actual_action_identity",s.throwCast());
            row.addProperty("actual_action_start",s.throwStart());row.addProperty("actual_action_duration",s.throwDuration());
            r.hunterActualGoldenAmmo.add(row);r.hunterLastSuperAmmo=actual.ammo();
        }
        r.hunterZeroAmmo|=actual.ammo()==0;
    }
    /** Join actual source draws and position intervals. Server and render
     * samples have independent three-tick sampling phases; equal tick values
     * are not required. Never admit a position interval crossing a shot edge. */
    private static void hunterGoldenMotionEvidence(Run r){
        r.sixGoldenCrouchFireFrames=r.sixGoldenMovingFireFrames=0;r.sixGoldenMotionJoins.asList().clear();
        int owner=Minecraft.getInstance().player.getId();var draws=r.hunterSourceDraws.deepCopy();
        // The receipt keeps one source-draw sample per phase. The existing
        // bounded actual draw history retains the intermediate same-frame
        // witnesses needed here; a nearby phase sample cannot replace them.
        for(var draw:com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenHeldSource.diagnosticDraws())
            if(draw.owner()==owner&&draw.castId()==r.hunterCast&&!draw.firstPerson())draws.add(GSON.toJsonTree(draw));
        for(var value:hunterGoldenMotionJoins(owner,r.spec.superHash(),r.hunterCast,r.server,r.frames,draws)){
            var join=value.getAsJsonObject();r.sixGoldenMotionJoins.add(join);
            if(join.get("crouch_source").getAsBoolean())r.sixGoldenCrouchFireFrames++;else r.sixGoldenMovingFireFrames++;
        }
    }
    /** Pure replayable counter: all witnesses are supplied actual records. */
    private static JsonArray hunterGoldenMotionJoins(int owner,long inventory,long parent,JsonArray server,JsonArray frames,JsonArray draws){
        var joins=new JsonArray();var joinedFrames=new HashSet<Long>();String own="super_layered/solar_"+inventory+"_row_";
        for(var rendered:frames){
            var frame=rendered.getAsJsonObject();if(!frame.has("actual_ground_standing_source")||!frame.has("actual_ground_mode")
                    ||!frame.get("actual_ground_mode").getAsString().equals("locomotion"))continue;
            String source=frame.get("actual_ground_standing_source").getAsString();boolean crouch=source.equals(own+64);
            if(!crouch&&!source.equals(own+36))continue;
            long frameId=frame.get("actual_render_frame").getAsLong(),frameTick=frame.get("tick").getAsLong();if(joinedFrames.contains(frameId))continue;
            JsonObject held=null;
            for(var value:draws){var draw=value.getAsJsonObject();String phase=draw.get("phase").getAsString(),clip=draw.get("sourceClip").getAsString();
                if(draw.get("owner").getAsInt()==owner&&draw.get("castId").getAsLong()==parent&&!draw.get("firstPerson").getAsBoolean()
                        &&draw.get("frame").getAsLong()==frameId&&draw.get("parts").getAsInt()>0
                        &&(phase.equals("fire")&&clip.equals("80A8A577")||phase.equals("iron_sight_fire")&&clip.equals("80A8A57F"))){held=draw;break;}}
            if(held==null)continue;
            JsonObject previous=null;
            for(var value:server){
                var sample=value.getAsJsonObject();var before=previous;previous=sample;if(before==null)continue;
                long tick=sample.get("tick").getAsLong(),beforeTick=before.get("tick").getAsLong(),elapsed=tick-beforeTick;
                if(elapsed<=0||frameTick<beforeTick||frameTick>tick||!sample.has("actualRoamingState")||!before.has("actualRoamingState"))continue;
                long shot=sample.get("throwCast").getAsLong(),start=sample.get("throwStart").getAsLong();int duration=sample.get("throwDuration").getAsInt();
                if(shot<=0||duration<=0||before.get("throwCast").getAsLong()!=shot||before.get("throwStart").getAsLong()!=start
                        ||before.get("throwDuration").getAsInt()!=duration||beforeTick<start||tick>=start+duration)continue;
                boolean paid=true;
                for(var endpoint:List.of(before,sample)){var state=endpoint.getAsJsonObject("actualRoamingState");
                    if(endpoint.get("throwAction").getAsInt()!=187||endpoint.get("superCast").getAsLong()!=parent
                            ||state.get("inventoryHash").getAsLong()!=inventory||state.get("castIdentity").getAsLong()!=parent){paid=false;break;}}
                if(!paid)continue;
                double distance=Math.hypot(sample.get("x").getAsDouble()-before.get("x").getAsDouble(),sample.get("z").getAsDouble()-before.get("z").getAsDouble()),speed=distance/elapsed;
                if(speed<=(crouch?.005:.025))continue;
                var join=new JsonObject();join.addProperty("tick",frameTick);join.addProperty("actual_render_frame",frameId);
                join.addProperty("paid_parent",parent);join.addProperty("accepted_shot",shot);join.addProperty("accepted_start",start);join.addProperty("accepted_duration",duration);
                join.addProperty("actual_ground_source",source);join.addProperty("crouch_source",crouch);join.add("actual_same_frame_held_source_draw",held.deepCopy());
                join.addProperty("previous_server_tick",beforeTick);join.addProperty("next_server_tick",tick);join.addProperty("position_interval_inside_accepted_shot",true);
                join.addProperty("evidence_kind","same_render_frame_source_and_accepted_server_position_interval");join.addProperty("server_render_exact_tick_claim",false);
                join.addProperty("server_position_distance_blocks",distance);join.addProperty("server_position_blocks_per_tick",speed);joins.add(join);joinedFrames.add(frameId);break;
            }
        }
        return joins;
    }
    /** Consume callbacks emitted only after the real source event dispatcher returns. */
    private static void hunterGoldenAudioEvent(com.atlanticpho.destiny2mod.client.render.NativeGoldenGunAudioClient.SourceEvent event){
        var mc=Minecraft.getInstance();var r=current;
        if(!enabled()||!r.spec.kind().equals("hunter_solar")||r.spec.superHash()==375052471L
                ||r.superRequest<0||event.owner()!=mc.player||!GuardianActionIdentity.valid(event.parent()))return;
        String phase=event.phase();
        if(phase.equals("activation")){
            if(event.actionIdentity()!=event.parent()||GuardianActionClient.actionKind(mc.player)!=144
                    ||GuardianActionClient.actionInstance(mc.player)!=event.actionIdentity()
                    ||r.hunterAudioParent!=0&&r.hunterAudioParent!=event.parent())return;
            r.hunterAudioParent=event.parent();
        }else if(r.hunterAudioParent==0||event.parent()!=r.hunterAudioParent
                ||r.hunterCast>0&&event.parent()!=r.hunterCast)return;
        if(phase.equals("shot")&&(GuardianActionClient.actionKind(mc.player)!=187
                ||GuardianActionClient.actionInstance(mc.player)!=event.actionIdentity()
                ||!GuardianActionIdentity.valid(event.actionIdentity())
                ||!r.hunterAudioShotCasts.add(GuardianActionIdentity.cast(event.actionIdentity()))))return;
        if(!Set.of("activation","hold","shot","exit").contains(phase)
                ||!r.hunterAudioEventsSeen.add(event.parent()+"/"+phase+"/"+event.actionIdentity()))return;
        switch(phase){case "activation"->r.hunterActivationEvents++;case "hold"->r.hunterHoldEvents++;
            case "shot"->r.hunterShotEvents++;case "exit"->r.hunterExitEvents++;}
        hunterAudioEvent(r,event.parent(),event.actionIdentity(),phase,mc);
    }
    private static void hunterBladeAudioEvent(com.atlanticpho.destiny2mod.client.render.NativeBladeBarrageAudioClient.SourceEvent event){
        var mc=Minecraft.getInstance();var r=current;
        if(!enabled()||!r.spec.kind().equals("hunter_solar")||r.spec.superHash()!=375052471L
                ||r.superRequest<0||event.owner()!=mc.player||!event.phase().equals("blade_source")
                ||!GuardianActionIdentity.valid(event.parent())||event.actionIdentity()!=event.parent()
                ||GuardianActionClient.actionInstance(mc.player)!=event.actionIdentity())return;
        if(r.hunterAudioParent!=0&&r.hunterAudioParent!=event.parent())return;
        r.hunterAudioParent=event.parent();
        if(!r.hunterAudioEventsSeen.add(event.parent()+"/blade_source/"+event.actionIdentity()))return;
        r.hunterBladeEvents++;hunterAudioEvent(r,event.parent(),event.actionIdentity(),event.phase(),mc);
    }
    private static void hunterAudioEvent(Run r,long parent,long identity,String phase,Minecraft mc){
        r.hunterOwnedAudioCast=true;
        var row=new JsonObject();row.addProperty("actual_same_player_object",true);row.addProperty("actual_parent_or_cast",parent);
        row.addProperty("actual_action_identity",identity);row.addProperty("source_event_phase",phase);
        row.addProperty("actual_tick",mc.level.getGameTime());row.addProperty("actual_frame",GuardianPoseSockets.frame());
        row.addProperty("observer_advances_audio",false);r.hunterAudioStates.add(row);
    }
    private static void hunterSolarFrame(Minecraft mc,Run r){
        long age=mc.level.getGameTime()-r.ready;
        var frame=GuardianActionClient.motionFrame(mc.player,mc.getTimer().getGameTimeDeltaPartialTick(false));
        if(frame!=null&&frame.sample().active())r.hunterActionFrames++;
        if(r.spec.superHash()!=375052471L){
            String stage=r.roaming<0?"before_roaming":mc.level.getGameTime()-r.roaming<50?"first_person_period":"third_person_period";
            if(r.recovered>=0)stage="cleaned";
            if(r.hunterPresentationPhases.add(stage)){
                var row=new JsonObject();row.addProperty("stage",stage);row.addProperty("tick",mc.level.getGameTime());
                row.addProperty("helper_ready",com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenHeldSource.ready());
                row.addProperty("actual_action",GuardianActionClient.actionKind(mc.player));row.addProperty("actual_action_identity",GuardianActionClient.actionInstance(mc.player));
                row.addProperty("actual_parent",r.hunterCast);row.addProperty("actual_parent_clock_bound",r.hunterCast>0&&com.atlanticpho.destiny2mod.client.NativeSkillClientClock.bound(mc.player.getId(),r.hunterCast));
                row.addProperty("source_renderer_session",field(com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer.class,"session")!=null);
                row.addProperty("golden_bindings",com.atlanticpho.destiny2mod.client.render.NativeSkillMeshAssets.bindings().stream().filter(b->b.inventoryHash()==375052468L).count());
                Object sessions=field(com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenHeldSource.class,"SESSIONS");Object session=sessions instanceof Map<?,?> map?map.get(mc.player.getId()):null;
                row.addProperty("owner_session",session!=null);
                if(session!=null){for(String key:List.of("parent","inventory","everActive","cachedFrame","motion")){
                    Object value=field(session,key);if(value instanceof Number n)row.addProperty(key,n);else if(value instanceof Boolean b)row.addProperty(key,b);else if(value instanceof String v)row.addProperty(key,v);
                }row.addProperty("accepted_activation",field(session,"activation")!=null);row.addProperty("accepted_shot",field(session,"shot")!=null);row.addProperty("cached_FP_state",field(session,"cached")!=null);}
                row.addProperty("socket_frame",com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame());
                row.addProperty("socket_world_pass",com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.worldPass());
                row.addProperty("socket_world_ready",Boolean.TRUE.equals(field(com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.class,"worldReady")));
                row.addProperty("socket_projection_frame",(Number)field(com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.class,"projectionFrame"));
                var captures=new JsonArray();
                try{Object entries=field(Class.forName("com.atlanticpho.destiny2mod.client.render.NativeSkillHeldSourceCapture"),"CURRENT");
                    if(entries instanceof Map<?,?> map)for(Object held:map.values())if(((Number)field(held,"ownerId")).intValue()==mc.player.getId()){
                        var entry=new JsonObject();for(String key:List.of("ownerId","cast","actionKind","sourceTime","frame"))entry.addProperty(key,(Number)field(held,key));entry.addProperty("view",String.valueOf(field(held,"view")));captures.add(entry);
                    }
                }catch(ClassNotFoundException error){throw new IllegalStateException("Actual held capture class missing",error);}
                row.add("actual_held_captures",captures);
                r.hunterPresentationStates.add(row);
            }
        }
        if(r.spec.superHash()!=375052471L){long newest=r.hunterLastDrawFrame;
            for(var draw:com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenHeldSource.diagnosticDraws()){
                if(draw.owner()!=mc.player.getId()||draw.castId()!=r.hunterCast||draw.frame()<=r.hunterLastDrawFrame)continue;
                newest=Math.max(newest,draw.frame());if(draw.firstPerson())r.hunterFPDraws++;else r.hunterTPDraws++;
                boolean tail=draw.firstPerson()&&draw.phase().contains("fire")&&draw.sourceTime()>12&&draw.sourceTime()<16;
                r.hunterFpTail|=tail;
                if(tail&&r.hunterZeroAmmo&&r.hunterActualGoldenShots.size()==6&&r.hunterFinalShotIdentity>0
                    &&com.atlanticpho.destiny2mod.client.NativeSkillClientClock.bound(mc.player.getId(),r.hunterFinalShotIdentity)){
                    double finalAge=com.atlanticpho.destiny2mod.client.NativeSkillClientClock.serverTicks(mc.player.getId(),r.hunterFinalShotIdentity,mc.getTimer().getGameTimeDeltaPartialTick(false))-r.hunterFinalShotStart;
                    if(finalAge>12&&finalAge<16&&Math.abs(finalAge-draw.sourceTime())<.05)r.hunterFinalFpTail=true;
                }
                if(r.hunterSourcePhases.add(draw.firstPerson()+"/"+draw.phase()+"/"+tail))r.hunterSourceDraws.add(GSON.toJsonTree(draw));
            }r.hunterLastDrawFrame=newest;
        }
        if(r.spec.superHash()==375052471L){
            var phase=com.atlanticpho.destiny2mod.client.NativeBladeBarrageSalvoClient.phase(mc.player);
            if(phase!=null&&phase.highestSalvo()==1&&!phase.held())r.hunterBladeFinal=true;
            for(var draw:com.atlanticpho.destiny2mod.client.NativeBladeBarrageSalvoClient.diagnosticDraws())
                if(draw.owner()==mc.player.getId()&&draw.identity()==GuardianActionClient.actionInstance(mc.player)&&draw.highestSalvo()==0&&draw.nativeSubmittedPasses()>0&&"80CEEFD7".equals(draw.sourceModel()))r.hunterBladeFirstDraw=true;

        }
        if(hunterGoldenTP(r)&&r.contactCamera&&r.contactCameraSetupFrame==GuardianPoseSockets.frame())r.contactCameraFrames++;
        hunterTargetCapture(mc,r);
    }
    /** Join only existing raw callback rows; never requests or produces a draw. */
    private static JsonArray hunterGpuPhotoSamples(Run r,int owner,boolean firstPerson,long frame){
        var rows=new JsonArray();int parts=0;String view=firstPerson?"FP":"TP";
        for(var value:r.hunterGpuDrawSamples){
            var raw=value.getAsJsonObject();
            if(raw.get("owner").getAsInt()!=owner||raw.get("parent").getAsLong()!=r.hunterCast
                ||!raw.get("view").getAsString().equals(view)||raw.get("frame").getAsLong()!=frame)continue;
            int part=raw.get("part").getAsInt();String material=raw.get("material").getAsString();
            int bit=part==0&&material.equals("80C33417")?1:part==4&&material.equals("80C3341F")?2:part==17&&material.equals("80C33424")?4:0;
            if(bit==0||(parts&bit)!=0)continue;parts|=bit;
            var row=new JsonObject();
            for(String key:List.of("sample","frame","owner","parent","view","part","material","source_clip","actual_phase","actual_action","actual_palette_source_time"))
                row.add(key,raw.get(key).deepCopy());
            rows.add(row);
        }
        return parts==7?rows:new JsonArray();
    }
    private static void hunterTargetCapture(Minecraft mc,Run r){
        if(NativeSolarSixFxClientObserver.enabled())return;
        long frame=GuardianPoseSockets.frame(),now=mc.level.getGameTime();
        if(IrisShadowPass.active()||mc.getCameraEntity()!=mc.player)return;
        boolean blade=r.spec.superHash()==375052471L,air=r.spec.id().endsWith("_air");
        if(!blade){
            if(!air&&mc.options.getCameraType().isFirstPerson()&&r.roaming>=0&&now-r.roaming>=27&&now-r.roaming<49)
                for(var draw:com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenHeldSource.diagnosticDraws())
                    if(draw.owner()==mc.player.getId()&&draw.castId()==r.hunterCast&&draw.frame()==frame&&draw.parts()>0
                        &&draw.firstPerson()&&draw.phase().contains("fire")&&draw.sourceTime()>0&&draw.sourceTime()<16
                        &&hunterGpuPhotoSamples(r,mc.player.getId(),true,draw.frame()).size()==3
                        &&hunterFPTwoSegmentPhotoSamples(r,frame).size()==4){
                        capture(mc,r.spec.id()+"-golden-first-person");break;}
            if(air&&!mc.options.getCameraType().isFirstPerson()&&!mc.player.onGround()&&r.roaming>=0&&now-r.roaming>=55){
                var server=GuardianMotionFeedbackFixture.snapshot();
                if(server!=null&&server.index()==r.index&&!server.grounded()&&server.superCast()==r.hunterCast
                    &&com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(mc.player)!=null)
                    for(var draw:com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenHeldSource.diagnosticDraws())
                        if(draw.owner()==mc.player.getId()&&draw.castId()==r.hunterCast&&draw.frame()==frame&&draw.parts()>0&&!draw.firstPerson()
                            &&hunterGpuPhotoSamples(r,mc.player.getId(),false,draw.frame()).size()==3
                            &&hunterTPSkinPhotoSamples(r,frame).size()==2&&hunterTPGeometryAndGaitPhotoReady(r,frame)
                            &&r.contactCameraSetupFrame==frame&&r.contactCameraApplications>=3){
                            capture(mc,r.spec.id()+"-golden-third-person");break;}
            }
            return;
        }
        if(mc.options.getCameraType().isFirstPerson()||r.hunterBodyFrame!=frame)return;
        var phase=com.atlanticpho.destiny2mod.client.NativeBladeBarrageSalvoClient.phase(mc.player);
        long identity=GuardianActionClient.actionInstance(mc.player);
        if(phase==null||phase.identity()!=identity)return;
        boolean actualHeldDraw=false;
        for(var draw:com.atlanticpho.destiny2mod.client.NativeBladeBarrageSalvoClient.diagnosticDraws())
            if(draw.owner()==mc.player.getId()&&draw.identity()==identity&&draw.frame()==frame&&draw.highestSalvo()==0
                &&draw.nativeSubmittedPasses()>0&&"80CEEFD7".equals(draw.sourceModel()))actualHeldDraw=true;
        if(phase.highestSalvo()==0&&phase.held()&&actualHeldDraw&&hunterBladeSkinPhotoSamples(r,frame,identity).size()==2){
            r.hunterBladeFirstIdentity=identity;capture(mc,r.spec.id()+"-first-fan-retained");
        }
        if(phase.highestSalvo()==1&&!phase.held()&&r.hunterBladeFirstIdentity==identity&&phase.finalTick()>=0
            &&hunterBladeSkinPhotoSamples(r,frame,identity).size()==2&&hunterBladeNativeDraws(r,frame,identity)==0
            &&com.atlanticpho.destiny2mod.client.NativeSkillClientClock.bound(mc.player.getId(),identity)
            &&com.atlanticpho.destiny2mod.client.NativeSkillClientClock.serverTicks(mc.player.getId(),identity,mc.getTimer().getGameTimeDeltaPartialTick(false))>=phase.finalTick())
            capture(mc,r.spec.id()+"-final-fan-released");
    }
    private static boolean maulSustainNatural(Run r){return r!=null&&r.spec.id().equals("titan_maul_sustain_natural");}
    /** Read the unchanged real paid countdown. This never shortens its budget,
     * dispatches an attack, advances presentation, or invokes a source setter. */
    private static void observeMaulSustainServer(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now){
        var actual=s.actualRoamingState();
        if(actual!=null&&actual.inventoryHash()==2747500760L&&actual.castIdentity()==s.superCast()&&actual.remainingTicks()>0){
            long end=s.tick()+actual.remainingTicks();
            if(r.geometryCast==0){r.geometryCast=actual.castIdentity();r.maulSustainExpectedEnd=end;r.maulSustainStart=end-actual.maximumTicks();
                input("maul_sustain_actual_paid_release_unchanged_countdown",now);}
            if(actual.castIdentity()!=r.geometryCast||actual.maximumTicks()!=320||end!=r.maulSustainExpectedEnd)
                r.fail("maul_sustain_actual_parent_or_320_tick_countdown_changed");
            r.maulSustainHeldSamples++;r.maulSustainLastHeld=s.tick();
            if(actual.remainingTicks()<=4)r.maulSustainLowRemaining=true;
        }else if(r.geometryCast>0&&s.superCast()==0&&actual==null&&com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(mc.player)==null
                &&GuardianActionClient.actionKind(mc.player)==0&&r.maulSustainNaturalEnd<0){
            if(s.tick()<r.maulSustainExpectedEnd)r.fail("maul_sustain_parent_ended_before_real_countdown");
            r.maulSustainNaturalEnd=now;input("maul_sustain_actual_natural_END_without_cancel",now);
        }
        int action=GuardianActionClient.actionKind(mc.player);
        if(Set.of(182,183,184,185).contains(action)||Set.of(182,183,184,185).contains(s.throwAction()))
            r.fail("maul_sustain_unrequested_attack_during_idle_scope");
        if(r.maulSustainSnapshots.size()<48&&(s.tick()%10==0||r.maulSustainNaturalEnd==now)){
            var row=new JsonObject();row.addProperty("server_tick",s.tick());row.addProperty("client_tick",now);
            row.addProperty("paid_parent",r.geometryCast);row.addProperty("actual_remaining",actual==null?0:actual.remainingTicks());
            row.addProperty("expected_unchanged_END",r.maulSustainExpectedEnd);row.addProperty("actual_action",action);
            var client=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(mc.player);
            row.addProperty("client_paid_parent",client==null?0:client.castId());
            row.addProperty("natural_END_observed",r.maulSustainNaturalEnd>=0);r.maulSustainSnapshots.add(row);
        }
    }
    private static void goldenCameraTick(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now,int age){
        if(s==null||s.index()!=r.index)return;
        if(r.superRequest<0){
            if(age<8)return;
            r.goldenViewOrigin=r.spec.id().equals("golden_camera_first_natural")?CameraType.FIRST_PERSON:CameraType.THIRD_PERSON_FRONT;
            mc.options.setCameraType(r.goldenViewOrigin);
            r.superRequest=now;
            NetworkHandler.sendToServer(new AbilityRequestPacket(3));
            input("paid_golden_cast_from_"+r.goldenViewOrigin,now);
            return;
        }
        var paid=s.actualRoamingState();
        if(paid!=null&&paid.inventoryHash()==r.spec.superHash()){
            long deadline=s.tick()+paid.remainingTicks();
            if(r.goldenViewDeadline<0){r.goldenViewDeadline=deadline;r.hunterCast=paid.castIdentity();}
            if(deadline!=r.goldenViewDeadline||paid.castIdentity()!=r.hunterCast)r.fail("golden_camera_paid_lifetime_changed");
        }
        int action=GuardianActionClient.actionKind(mc.player);
        var view=mc.options.getCameraType();
        if(action==144)r.goldenStartupBody=true;
        if(action==186)r.goldenReadyBody=true;
        if(action==188){
            if(!r.goldenPutAway)input("actual_put_away_188_camera_"+view,now);
            r.goldenPutAway=true;
            if(view!=r.goldenViewOrigin)r.fail("golden_put_away_changed_camera_to_"+view);
        }
        if(r.goldenViewDeadline>=0&&s.tick()>=r.goldenViewDeadline&&paid==null
                &&!com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.active(mc.player)&&action==0){
            if(r.goldenViewEndSamples++==0)input("actual_natural_end_camera_"+view,now);
            if(view!=r.goldenViewOrigin)r.fail("golden_natural_end_changed_camera_to_"+view);
        }
    }

    private static void solarAudioTick(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now,int age){
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);keys(mc,false,false,false,false,false);
        if(mc.getCameraEntity()!=mc.player)mc.setCameraEntity(mc.player);
        if(s==null||s.index()!=r.index)return;
        if(r.superRequest<0){
            if(age<8||!s.grounded()||!mc.player.onGround())return;
            NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.superRequest=now;
            input("source_audio_normal_paid_super_request",now);return;
        }
        if(r.cancelRequest>=0)return;
        if(r.roaming<0){
            if(s.superHash()!=r.spec.superHash()||s.superCast()<=0||s.busy()!=0)return;
            r.roaming=now;r.geometryCast=s.superCast();input("source_audio_actual_roaming_ready",now);
        }
        // Dedicated continuous-body case: no attacks, cancel, movement trial,
        // grip acceptance or screenshots. END comes only from the real budget.
        if(maulSustainNatural(r))return;
        boolean maul=r.spec.superHash()==2747500760L;
        int count=maul?4:1;
        if(r.maulPhase>=count){
            if(r.geometryRelease<0)r.geometryRelease=now;
            if(now-r.geometryRelease<24)return;
            NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.cancelRequest=now;
            input("source_audio_normal_cancel_after_complete_attacks_and_contact_window",now);return;
        }
        boolean air=maul&&r.maulPhase>=2,secondary=maul&&(r.maulPhase&1)==1;
        int expected=maul?(air?182:184)+(secondary?1:0):181;
        if(r.maulAttackRequest<0){
            if(now-r.roaming<4)return;
            if(air){
                // Both air sound branches may use this same real jump/lift;
                // they do not need a second full ascent/landing cycle. If it
                // has actually landed, a new real jump is required instead.
                if(r.maulJump>=0&&now-r.maulJump>5&&mc.player.onGround()&&s.grounded()){r.maulJump=-1;r.maulLift=false;}
                if(r.maulJump<0){
                    if(s.busy()!=0||!mc.player.onGround()||!s.grounded())return;
                    r.maulJump=now;keys(mc,false,false,true,false,false);
                    input("source_audio_real_jump_for_air_Maul",now);return;
                }
                if(mc.player.onGround()||s.grounded())return;
                if(!r.maulLift&&now-r.maulJump>=3){NetworkHandler.sendToServer(new GuardianJumpPacket());r.maulLift=true;input("source_audio_real_lift_for_air_Maul",now);return;}
                if(!r.maulLift||now-r.maulJump<5)return;
            }else if(s.busy()!=0||!s.grounded()||!mc.player.onGround())return;
            r.maulAttackRequest=now;input("source_audio_real_attack_key_"+expected,now);
            if(secondary){
                KeyMapping.click(mc.options.keyUse.getKey());
                input("single_use_click_released_before_tick_"+expected,now);
            }
        }
        if(!secondary&&now-r.maulAttackRequest<3)keys(mc,false,false,false,true,false);
        int action=GuardianActionClient.actionKind(mc.player);
        if(secondary&&action==expected){
            long identity=GuardianActionClient.actionInstance(mc.player);
            var previous=r.maulSingleClickIdentities.putIfAbsent(action,identity);
            if(previous!=null&&previous.longValue()!=identity)r.fail("maul_single_click_started_two_attacks_"+action);
            r.maulSlamLastBodyTick.merge(action,GuardianActionClient.actionTime(mc.player,0),Math::max);
        }
        if(action==184&&r.maulPhase==0&&r.maulAttackAccepted>=0&&GuardianActionClient.actionTime(mc.player,0)>=35){
            KeyMapping.click(mc.options.keyUse.getKey());
            input("single_use_click_during_previous_spin_released_before_tick_185",now);
            r.maulPhase=1;r.maulAttackRequest=now;r.maulAttackAccepted=-1;return;
        }
        if(action==expected&&r.maulAttackAccepted<0){r.maulAttackAccepted=now;r.actualSolarActions.add(action);input("source_audio_accepted_action_"+expected,now);}
        if(r.maulAttackAccepted>=0&&action!=expected&&now-r.maulAttackAccepted>3){
            r.maulPhase++;r.maulAttackRequest=r.maulAttackAccepted=-1;
        }else if(r.maulAttackAccepted<0&&now-r.maulAttackRequest>24){
            r.fail("source_audio_normal_action_not_accepted_"+expected);r.maulPhase++;r.maulAttackRequest=-1;
        }
    }
    private static void superMobilityTick(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now,int age){
        mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);keys(mc,false,false,false,false,false);
        // LocalPlayer.serverAiStep/sendPosition require the real player to
        // remain Minecraft.cameraEntity. The test camera changes only the
        // final Camera transform, never this input/position owner.
        if(mc.getCameraEntity()!=mc.player)mc.setCameraEntity(mc.player);
        if(!r.contactCamera){r.contactCamera=true;input("render_only_contact_camera_keeps_actual_local_player_control_owner",now);}
        if(r.superRequest<0){
            if(age>=10&&r.ordinaryModifierSamples>=2&&r.ordinaryAimRequest<0){r.ordinaryAimRequest=now;input("ordinary_gun_real_secondary_key_before_super",now);}
            keys(mc,false,false,false,false,r.ordinaryAimRequest>=0);
            if(age>=36&&(r.ordinaryModifierSamples>=2&&r.ordinaryAimSamples>=2||age>=60)){
                if(r.spec.id().equals("super_maul_air")){
                    if(r.activationJump<0){r.activationJump=now;input("real_jump_before_airborne_super_activation",now);}
                    keys(mc,false,false,now-r.activationJump<2,false,false);
                    if(mc.player.onGround()||s==null||s.grounded())return;
                }
                NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.superRequest=now;keys(mc,false,false,false,false,false);
                input("real_super_activation_packet_after_actual_gun_baseline",now);
            }return;
        }
        if(r.cancelRequest>=0){
            if(r.recovered>=0){long at=now-r.recovered;
                keys(mc,at>=12&&at<=32||at>=38&&at<=60,at>=12&&at<=32||at>=38&&at<=60,false,false,at>=12&&at<=32);
                if(at==12)input("ordinary_gun_real_secondary_with_forward_sprint_after_cancel",now);
                if(at==38)input("ordinary_gun_real_forward_sprint_after_ADS_release",now);
            }return;
        }
        if(s!=null&&s.index()==r.index&&s.superHash()==r.spec.superHash()&&s.superCast()>0&&s.busy()==0&&r.roaming<0){
            r.roaming=now;input("server_paid_roaming_super_ready",now);
        }
        if(r.roaming<0)return;long at=now-r.roaming;
        keys(mc,at>=6&&at<=44,at>=6&&at<=44,at==48,false,false);
        if(at==6)input("real_roaming_super_forward_and_sprint_keys",now);
        if(at==48){r.jump=now;input("real_super_ground_jump_key",now);}
        if(at>=52&&!mc.player.onGround()&&!r.secondJump){NetworkHandler.sendToServer(new GuardianJumpPacket());r.secondJump=true;input("real_super_air_jump_packet",now);}
        if(r.spec.superHash()==2747500760L&&at>=90){
            if(!maulAttackSequence(mc,r,s,now))return;
            keys(mc,false,false,false,false,false);NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.cancelRequest=now;
            input("normal_super_cancel_after_two_complete_owned_Maul_actions",now);return;
        }
        // Use the normal key consumer, not a direct ability call. Attack phases
        // may own sprint independently; only the gun-owned latch is prohibited.
        if(at>=90&&at<=92){keys(mc,true,true,false,true,false);if(!r.superPrimaryRequested){r.superPrimaryRequested=true;input("real_super_primary_with_forward_sprint",now);}}
        if(at>=135&&at<=137){keys(mc,true,true,false,false,true);if(!r.superSecondaryRequested){r.superSecondaryRequested=true;input("real_super_secondary_with_forward_sprint",now);}}
        if(at>=175&&(s!=null&&s.grounded()&&s.busy()==0||at>=205)){
            keys(mc,false,false,false,false,false);NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.cancelRequest=now;
            input("normal_super_cancel_AbilityRequestPacket_slot3",now);
        }
    }
    /** Drive complete ground/air attacks through normal keys; never replace the
     * production contact selector, action clock or body pose to obtain a frame. */
    private static boolean maulAttackSequence(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now){
        if(r.maulPhase>=2)return true;
        boolean air=r.spec.id().equals("super_maul_air"),secondary=r.maulPhase==1;
        int expected=(air?182:184)+(secondary?1:0),action=GuardianActionClient.actionKind(mc.player);
        if(r.maulAttackRequest<0){
            if(s==null||s.index()!=r.index)return false;
            if(air){
                if(r.maulJump<0){
                    if(!mc.player.onGround()||!s.grounded())return false;
                    r.maulJump=now;keys(mc,false,false,true,false,false);input("real_jump_for_Maul_action_"+expected,now);return false;
                }
                if(mc.player.onGround()||s.grounded())return false;
                if(!r.maulLift&&now-r.maulJump>=3){NetworkHandler.sendToServer(new GuardianJumpPacket());r.maulLift=true;input("real_air_jump_for_Maul_action_"+expected,now);return false;}
                if(!r.maulLift||now-r.maulJump<5)return false;
            }else if(!stableMaulGroundContact(mc,r,s,now,expected))return false;
            r.maulAttackRequest=now;input("real_key_for_complete_Maul_action_"+expected,now);
            r.maulGroundContactSamples=0;
            if(secondary)r.superSecondaryRequested=true;else r.superPrimaryRequested=true;
        }
        if(now-r.maulAttackRequest<3)keys(mc,true,true,false,!secondary,secondary);
        if(action==expected&&r.maulAttackAccepted<0)r.maulAttackAccepted=now;
        if(r.maulAttackAccepted>=0&&action!=expected&&now-r.maulAttackAccepted>3){
            if(!r.actualSolarActions.contains(expected))r.fail("Maul_action_"+expected+"_never_reached_actual_prop_consumer");
            r.maulPhase++;r.maulAttackRequest=r.maulAttackAccepted=r.maulJump=-1;r.maulLift=false;
        }else if(r.maulAttackAccepted<0&&now-r.maulAttackRequest>20){
            r.fail("real_Maul_action_"+expected+"_not_accepted");r.maulPhase++;r.maulAttackRequest=r.maulJump=-1;r.maulLift=false;
        }
        return r.maulPhase>=2;
    }
    /** Match the production upward-contact predicate without manufacturing a
     * landing. Three consecutive, newly observed server samples must agree
     * with the current local player; repeated old snapshots cannot arm keys. */
    private static boolean stableMaulGroundContact(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now,int action){
        boolean clientContact=mc.player.onGround()&&mc.player.verticalCollisionBelow;
        if(!clientContact)r.maulGroundContactSamples=0;
        if(s.tick()<=r.maulGroundContactServer)return false;
        boolean consecutive=s.tick()==r.maulGroundContactServer+1;
        r.maulGroundContactServer=s.tick();
        boolean serverContact=s.grounded()&&s.verticalCollisionBelow();
        if(clientContact&&serverContact)r.maulGroundContactSamples=consecutive?r.maulGroundContactSamples+1:1;
        else r.maulGroundContactSamples=0;
        boolean ready=r.maulGroundContactSamples>=3;
        if(r.maulGroundContactEvidence.size()<24){
            var row=new JsonObject();row.addProperty("action",action);row.addProperty("server_tick",s.tick());row.addProperty("client_tick",now);
            row.addProperty("server_grounded",s.grounded());row.addProperty("server_vertical_collision_below",s.verticalCollisionBelow());
            row.addProperty("client_grounded",mc.player.onGround());row.addProperty("client_vertical_collision_below",mc.player.verticalCollisionBelow);
            row.addProperty("consecutive_server_samples",r.maulGroundContactSamples);row.addProperty("real_keys_eligible",ready);
            r.maulGroundContactEvidence.add(row);
        }
        return ready;
    }
    private static boolean praxic(Run r){return r!=null&&r.spec.id().equals("sword_3049715579");}
    private static boolean ownSword(Minecraft mc,GuardianMotionFeedbackFixture.Snapshot s){
        return s!=null&&s.index()==current.index&&s.selected()==0&&mc.player.getInventory().selected==0
            &&s.item().equals(current.spec.item())&&s.instance().equals(com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(mc.player.getMainHandItem()));
    }
    private static void selectPraxicSlot(Minecraft mc,int slot,long now){
        mc.player.getInventory().selected=slot;mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket(slot));
        input("real_carried_item_selection_"+slot+"_normal_ShootInputHandler_draw",now);
    }
    private static boolean swordInput(Minecraft mc,int operation,long now){
        String instance=com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(mc.player.getMainHandItem());
        if(instance.isEmpty()||mc.player.getInventory().selected!=0){current.fail("praxic_real_input_lost_weapon_identity");current.praxicDone=true;return false;}
        NetworkHandler.sendToServer(new SourceSwordPackets.Input(operation,mc.player.getInventory().selected,instance));
        input("real_SourceSwordPackets_Input_"+operation+"_"+instance,now);
        return true;
    }
    private static void swordRequested(Run r,String action,long now,String kind){
        var e=r.swordEvidence.get(action);if(e.requestedTick<0){e.requestedTick=now;e.requestKind=kind;}
    }
    private static void praxicPhase(Run r,int phase,long now){
        r.praxicPhase=phase;r.praxicPhaseStart=now;r.praxicRequest=-1;r.praxicAccepted=-1;r.praxicDeadline=-1;r.praxicReleased=false;
    }
    /** Only production equipment packets and sword inputs. No action/pose setter.
     * The first80 ticks keep their independent walking measurements unchanged. */
    private static void praxicTick(Minecraft mc,Run r,GuardianMotionFeedbackFixture.Snapshot s,long now){
        if(r.praxicDone)return;
        if(r.praxicPhase==0){selectPraxicSlot(mc,1,now);praxicPhase(r,1,now);return;}
        long elapsed=now-r.praxicPhaseStart;
        if(r.praxicPhase==1){
            if(s!=null&&s.index()==r.index&&s.selected()==1&&mc.player.getInventory().selected==1
                &&s.item().equals("minecraft:air")&&mc.player.getMainHandItem().isEmpty()){
                r.praxicAwayAcknowledged=true;input("server_and_client_empty_slot_acknowledged",now);
                swordRequested(r,"ready",now,"real_carried_item_selection_0");
                selectPraxicSlot(mc,0,now);praxicPhase(r,2,now);
            }else if(elapsed>14){r.fail("praxic_empty_slot_real_equipment_ack_timeout");r.praxicDone=true;}
            return;
        }
        if(r.praxicPhase==2){
            if(ownSword(mc,s)&&s.drawCooldownMs()>0){r.praxicReadyAcknowledged=true;r.swordEvidence.get("ready").serverTicks.add(s.tick());}
            var e=r.swordEvidence.get("ready");
            if(elapsed>=28&&r.praxicReadyAcknowledged&&e.skinTicks.size()>=2&&e.propTicks.size()>=2){
                input("real_ready_B315_body_and_mesh_consumed",now);praxicPhase(r,3,now);
            }else if(elapsed>48){r.fail("praxic_ready_source_body_or_mesh_or_server_draw_ack_timeout");praxicPhase(r,3,now);}
            return;
        }
        if(r.praxicPhase>=3&&r.praxicPhase<=6){
            String expected=PRAXIC_ATTACKS[r.praxicPhase-3];var e=r.swordEvidence.get(expected);
            if(r.praxicRequest<0){
                if(!ownSword(mc,s)){
                    if(elapsed>14){r.fail("praxic_"+expected+"_real_input_equipment_identity_timeout");r.praxicDone=true;}return;
                }
                int operation=r.praxicPhase==6?SourceSwordPackets.HEAVY:SourceSwordPackets.LIGHT;
                if(!swordInput(mc,operation,now))return;
                swordRequested(r,expected,now,"real_SourceSwordPackets_Input_"+operation);r.praxicRequest=now;
            }
            if(r.praxicPhase==6&&!r.praxicReleased&&now>r.praxicRequest){swordInput(mc,SourceSwordPackets.HEAVY_UP,now);r.praxicReleased=true;}
            var accepted=s==null?null:s.swordAction();
            if(ownSword(mc,s)&&accepted!=null&&expected.equals(accepted.action())&&("native."+e.expectedClip.toLowerCase(Locale.ROOT)).equals(accepted.clip())){
                if(r.praxicAccepted<0){r.praxicAccepted=now;r.praxicDeadline=accepted.startTick()+(long)Math.ceil(accepted.durationSeconds()*20)+2;
                    input("server_accepted_"+expected+"_"+e.expectedClip,now);}
            }
            if(r.praxicAccepted>=0&&now>=r.praxicDeadline&&s!=null&&(accepted==null||accepted.action()==null)){
                if(e.serverTicks.isEmpty()||e.clientTicks.isEmpty()||e.skinTicks.size()<2||e.propTicks.size()<2)
                    r.fail("praxic_"+expected+"_accepted_but_actual_body_or_mesh_consumer_missing");
                praxicPhase(r,r.praxicPhase+1,now);
            }else if(elapsed>62){r.fail("praxic_"+expected+"_real_action_acceptance_or_completion_timeout");r.praxicDone=true;}
            return;
        }
        if(r.praxicPhase==7){
            if(r.praxicRequest<0){
                if(!swordInput(mc,SourceSwordPackets.GUARD_ON,now))return;
                swordRequested(r,"guard_enter",now,"real_SourceSwordPackets_GUARD_ON");
                swordRequested(r,"guard_hold",now,"real_SourceSwordPackets_GUARD_ON");r.praxicRequest=now;
            }
            if(s!=null&&s.swordGuarding()&&r.praxicAccepted<0){r.praxicAccepted=now;input("server_accepted_guard",now);}
            if(r.praxicAccepted>=0&&now-r.praxicAccepted>=14){
                if(swordInput(mc,SourceSwordPackets.GUARD_OFF,now))swordRequested(r,"guard_exit",now,"real_SourceSwordPackets_GUARD_OFF");
                praxicPhase(r,8,now);
            }else if(elapsed>28){r.fail("praxic_guard_real_acceptance_timeout");swordInput(mc,SourceSwordPackets.GUARD_OFF,now);r.praxicDone=true;}
            return;
        }
        if(r.praxicPhase==8&&elapsed>=9){
            if(s==null||s.swordGuarding())r.fail("praxic_guard_off_server_ack_missing");
            r.praxicDone=true;input("praxic_real_action_sequence_finished",now);
        }
    }
    private static void observeSwordServer(Run r,GuardianMotionFeedbackFixture.Snapshot s){
        if(s.index()!=r.index||!s.item().equals(r.spec.item())||s.selected()!=0)return;
        var a=s.swordAction();
        if(a!=null&&a.action()!=null&&r.swordEvidence.containsKey(a.action())){
            var e=r.swordEvidence.get(a.action());
            if(("native."+e.expectedClip.toLowerCase(Locale.ROOT)).equals(a.clip())){
                e.serverTicks.add(s.tick());e.acceptedStart=a.startTick();e.acceptedDuration=a.durationSeconds();
            }else r.fail("praxic_server_selected_wrong_source_clip_"+a.action()+"_"+a.clip());
        }
        if(s.swordGuarding())for(String key:List.of("guard_enter","guard_hold"))r.swordEvidence.get(key).serverTicks.add(s.tick());
        if(r.praxicPhase==8&&!s.swordGuarding())r.swordEvidence.get("guard_exit").serverTicks.add(s.tick());
    }
    private static NativeSourceStateMachine machine(Minecraft mc){
        return TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).map(d->d.getAnimationStateMachine())
            .filter(NativeSourceStateMachine.class::isInstance).map(NativeSourceStateMachine.class::cast).orElse(null);
    }
    private static void posedFirstPerson(BedrockGunModel model){
        var mc=Minecraft.getInstance();if(!enabled()||current.ready<0||!mc.options.getCameraType().isFirstPerson()||IrisShadowPass.active())return;
        var r=current;if(!Set.of("gun","fp_reference").contains(r.spec.kind())||mc.level.getGameTime()-r.ready<26||!mc.player.isSprinting())return;
        r.fpSamples++;var nativeMachine=machine(mc);String action="legacy";
        var actualGun=IGun.getIGunOrNull(mc.player.getMainHandItem());if(actualGun!=null)r.actualGunIds.add(actualGun.getGunId(mc.player.getMainHandItem()).toString());
        if(nativeMachine!=null){var snap=nativeMachine.shotPlaybackSnapshot();action=String.valueOf(snap.get("action"));r.fpActions.add(action);r.acceptedLocalShots=nativeMachine.confirmedLocalShots;}
        boolean admitted=nativeMachine==null?r.spec.id().equals("old_sunshot_alias"):action.equals("sprint_loop");if(!admitted)return;
        r.sprintSamples++;var root=model.getRootNode();if(root!=null)partRanges(root,r);
        if(r.fpFrames.size()<35&&mc.level.getGameTime()!=r.lastFp){r.lastFp=mc.level.getGameTime();var row=new JsonObject();
            row.addProperty("tick",r.lastFp);row.addProperty("actual_render_frame",GuardianPoseSockets.frame());row.addProperty("actual_local_sprinting",mc.player.isSprinting());
            row.addProperty("actual_source_machine",nativeMachine!=null);if(nativeMachine!=null)row.add("actual_destination_runner",GSON.toJsonTree(nativeMachine.shotPlaybackSnapshot()));
            row.addProperty("actual_model_channel_range",r.fpRange);r.fpFrames.add(row);}
    }
    private static void partRanges(BedrockPart part,Run r){
        if(part.name!=null&&(r.spec.id().equals("old_sunshot_alias")||part.name.startsWith("native_")||part.name.equals("root"))){
            var q=part.additionalQuaternion;float[] values={part.offsetX,part.offsetY,part.offsetZ,q.x,q.y,q.z,q.w,part.xRot,part.yRot,part.zRot};
            var lo=r.fpMin.computeIfAbsent(part.name,k->values.clone());var hi=r.fpMax.computeIfAbsent(part.name,k->values.clone());
            for(int i=0;i<values.length;i++){if(!Float.isFinite(values[i]))r.fail("nonfinite_actual_FP_model_channel");lo[i]=Math.min(lo[i],values[i]);hi[i]=Math.max(hi[i],values[i]);r.fpRange=Math.max(r.fpRange,hi[i]-lo[i]);}
        }
        for(var child:part.children)partRanges(child,r);
    }
    /** Called only by the actual PlayerAnimator get3DTransform operation. This
     * observes its returned source channel; it never samples or updates a pose. */
    public static void bodyConsumed(AbstractClientPlayer player,GuardianMotionClips.Clip clip,String bone,
                                    TransformType type,GuardianActionPlayback.Sample sample,Vec3f result){
        WarlockSmallAbilityFeedback.skinConsumed(player,clip,bone,type,sample,result);
        var mc=Minecraft.getInstance();if(!enabled()||current.ready<0||player!=mc.player
            ||mc.options.getCameraType().isFirstPerson()||IrisShadowPass.active()
            ||type!=TransformType.ROTATION||clip==null||!clip.localRig()||!sample.active()||sample.weight()<=0
            ||!clip.tracks().containsKey(bone+".rotation"))return;
        TitanSmallAbilityFeedback.skinConsumed(player,clip,bone,type,sample,result);
        NativeBladeCompletionFeedback.body(player,clip,bone,type,result);
        NativeWarlockSuperClosureFeedback.skinConsumed(player,clip,bone,type,sample,result);
        if(nativeMotionPlan){NativeGoldenPoseSourceObserver.body(player,clip,bone,type,result);NativeDaybreakMotionFeedback.skinConsumed(player,clip,bone,type,sample,result);WarlockGlideExitFeedback.skinConsumed(player,clip,bone,type,sample,result);}
        var r=current;
        if(warlockBody(r)&&(r.wbIdentity<=0||r.wbClip!=clip||GuardianActionClient.actionInstance(player)!=r.wbIdentity))return;
        r.sourceSkinBones.add(bone);
        if(r.spec.kind().equals("super")||solarAim(r)||daybreak(r)||warlockBody(r)){
            long frame=GuardianPoseSockets.frame();if(r.skinPoseFrame!=frame){r.actualSkinPoses.clear();r.actualSkinPoseTimes.clear();r.skinPoseFrame=frame;}
            r.actualSkinPoses.computeIfAbsent(clip,k->new HashSet<>()).add(bone);
            r.actualSkinPoseTimes.computeIfAbsent(clip,k->new TreeSet<>()).add(sample.time());
        }
        if(solarAim(r))try{observeSolarAimInput(mc,r);}catch(Throwable error){r.fail("solar_aim_actual_input_observer_failed: "+error);}
        if(!Float.isFinite(result.getX())||!Float.isFinite(result.getY())||!Float.isFinite(result.getZ()))r.fail("nonfinite_actual_native_skin_consumer");
        if(praxic(r))try{praxicBodyConsumed(r,player,clip,bone);}
            catch(Throwable error){r.fail("validation_praxic_actual_body_observer_failed: "+error);}
        if(!bone.equals("leftLeg")&&!bone.equals("rightLeg"))return;
        long tick=mc.level.getGameTime();if(player.onGround())r.groundSkinTicks.add(tick);else r.airSkinTicks.add(tick);
        if(praxic(r)&&tick-r.ready<80&&player.onGround()){
            var debug=SourceSwordPose.debug(player);if(debug!=null&&debug.mode().equals("locomotion"))r.gaitSkinTicks.add(tick);
        }
        if(r.skinConsumers.size()<90&&tick-r.lastSkinRecord>=3){r.lastSkinRecord=tick;var row=new JsonObject();
            row.addProperty("tick",tick);row.addProperty("actual_frame",GuardianPoseSockets.frame());row.addProperty("bone",bone);
            row.addProperty("actual_sample_time",sample.time());row.addProperty("actual_sample_weight",sample.weight());
            row.addProperty("actual_source_channel_keys",clip.tracks().size());row.addProperty("grounded",player.onGround());
            row.add("actual_returned_rotation_radians",GSON.toJsonTree(new float[]{result.getX(),result.getY(),result.getZ()}));r.skinConsumers.add(row);}
    }
    /** RETURN of the real PlayerRenderer, after model/armor/item consumption. */
    public static void player(AbstractClientPlayer player,PlayerModel<?> model,float partial){
        var mc=Minecraft.getInstance();if(!enabled()||current.ready<0||player!=mc.player||mc.options.getCameraType().isFirstPerson()||IrisShadowPass.active())return;
        var r=current;long tick=mc.level.getGameTime();
        if(r.spec.kind().equals("hunter_solar"))r.hunterBodyFrame=GuardianPoseSockets.frame();
        if(warlockBody(r)){try{warlockBodyRendered(mc,r,player,model);}catch(Throwable error){
            if(nextWarlockBody(r))bodyCoverage(r,"actual_render_observer_failed: "+error);else r.fail("warlock_body_actual_render_observer_failed: "+error);}return;}
        if(tick==r.lastBody)return;r.lastBody=tick;r.bodySamples++;
        try{
            if(solarAim(r))observeSolarAimPose(mc,r,player,model,partial);
            if(daybreak(r))observeDaybreakPose(mc,r,player,model);
            int age=(int)(tick-r.ready);boolean gait=(r.spec.kind().equals("gun")?age>=76:age>=20)
                &&(!praxic(r)||age<80)&&player.onGround()&&player.getDeltaMovement().horizontalDistance()>.025;
            var ground=state(NativeGuardianGroundPose.class,player,"STATES");var air=state(NativeGuardianAirPose.class,player,"STATES");
            var row=new JsonObject();row.addProperty("tick",tick);row.addProperty("actual_render_frame",GuardianPoseSockets.frame());row.addProperty("grounded",player.onGround());
            r.renderedMainArms.add(player.getMainArm().name());
            row.addProperty("actual_main_arm",player.getMainArm().name());row.addProperty("actual_using_item",player.isUsingItem());
            if(ground!=null&&number(field(ground,"cache"),"tick")==tick){
                r.nativeGroundFrames++;var profile=(NativeGuardianGroundAssets.Profile)field(ground,"profile");
                String clip=profile.standing().clip();r.clips.add(clip);row.addProperty("actual_ground_standing_source",clip);
                row.addProperty("actual_ground_mode",String.valueOf(field(ground,"mode")));
                var superState=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(player);
                if(r.spec.kind().equals("super")&&superState!=null&&superState.inventoryHash()==r.spec.superHash()){
                    String context=r.spec.superHash()==2747500761L?"hammer_of_sol":"burning_maul";
                    boolean own=profile==NativeGuardianGroundAssets.get(context,"titan");
                    row.addProperty("actual_ground_profile_matches_active_super",own);
                    if(own){r.superGroundBodyFrames++;r.superSourceClips.add(clip);}
                    else r.fail("active_Solar_super_ground_consumer_selected_other_profile");
                }
                if(r.spec.kind().equals("mc")){
                    var expected=NativeGuardianGroundAssets.get("unarmed",player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_CLASS.get()).getSerializedName());
                    if(profile!=expected)r.fail("actual_MC_item_body_did_not_consume_unarmed_native_profile");
                }
                if(gait&&Boolean.TRUE.equals(field(ground,"moving")))phase(r,number(field(ground,"cache"),"phase"),tick,player.position());
            }
            var sword=SourceSwordPose.debug(player);
            if(sword!=null&&gait&&sword.mode().equals("locomotion")){phase(r,sword.phase(),tick,player.position());r.clips.addAll(sword.clips());row.add("actual_sword_clock",GSON.toJsonTree(sword));}
            if(air!=null&&field(air,"frame") instanceof GuardianActionClient.MotionFrame f
                &&Math.abs(number(air,"actionClock")-(tick+partial))<.002&&f.sample().active()){
                r.nativeAirFrames++;row.addProperty("actual_air_source",f.definition().clip());row.addProperty("actual_air_action",f.definition().action());r.clips.add(f.definition().clip());
                var superState=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(player);
                if(r.spec.kind().equals("super")&&superState!=null&&superState.inventoryHash()==r.spec.superHash()){
                    String context=r.spec.superHash()==2747500761L?"hammer_of_sol":"burning_maul";
                    boolean own=field(air,"profile")==NativeGuardianAirAssets.get(context,"titan");
                    row.addProperty("actual_air_profile_matches_active_super",own);
                    if(own){r.superAirBodyFrames++;r.superSourceClips.add(f.definition().clip());}
                    else r.fail("active_Solar_super_air_consumer_selected_other_profile");
                }
            }
            float[] legs={model.leftLeg.xRot,model.rightLeg.xRot};
            if(gait)for(int i=0;i<2;i++){r.legMin[i]=Math.min(r.legMin[i],legs[i]);r.legMax[i]=Math.max(r.legMax[i],legs[i]);}
            row.add("actual_player_leg_rotations",GSON.toJsonTree(legs));
            if(praxic(r)){
                row.addProperty("praxic_phase",r.praxicPhase);row.add("actual_accepted_sword_client_state",GSON.toJsonTree(SourceSwordInput.state(player)));
                row.add("actual_sword_pose_debug",GSON.toJsonTree(sword));
                if(r.swordMount!=null&&r.swordMount.frame()==GuardianPoseSockets.frame()){
                    row.addProperty("actual_praxic_held_root_return",r.swordMount.applied());
                    row.addProperty("actual_praxic_held_root_action",r.swordMount.key());
                    var e=r.swordEvidence.get(r.swordMount.key());
                    if(e!=null){
                        row.addProperty("actual_praxic_complete_mesh_consumer_tick",e.propTicks.contains(tick));
                        row.addProperty("actual_praxic_drawWithShader_return_tick",e.gpuDrawTicks.contains(tick));
                        row.addProperty("actual_praxic_stream_submission_tick",e.streamTicks.contains(tick));
                        row.addProperty("actual_praxic_stream_flush_return_tick",e.streamFlushTicks.contains(tick));
                    }
                }
            }
            var left=GuardianPoseSockets.current(player,GuardianPoseSockets.View.THIRD_PERSON,GuardianPoseSockets.Socket.LEFT_HAND);
            var right=GuardianPoseSockets.current(player,GuardianPoseSockets.View.THIRD_PERSON,GuardianPoseSockets.Socket.RIGHT_HAND);
            if(left.isPresent()&&right.isPresent()){
                row.add("actual_left_hand_world",GSON.toJsonTree(left.get().worldPosition().subtract(player.position())));
                row.add("actual_right_hand_world",GSON.toJsonTree(right.get().worldPosition().subtract(player.position())));
                if(r.spec.kind().equals("bow")&&NativeGuardianBodySockets.renderedSupportFrame==GuardianPoseSockets.frame()){
                    double a=left.get().cameraPosition().distanceTo(new net.minecraft.world.phys.Vec3(NativeGuardianBodySockets.renderedSupportCamera));
                    double b=right.get().cameraPosition().distanceTo(new net.minecraft.world.phys.Vec3(NativeGuardianBodySockets.renderedGripCamera));
                    r.supportError=Math.max(r.supportError,a);r.gripError=Math.max(r.gripError,b);r.gripSamples++;r.supportSamples++;
                    row.addProperty("actual_left_bow_support_error_blocks",a);row.addProperty("actual_right_draw_grip_error_blocks",b);
                }
            }
            if(r.spec.kind().equals("super"))solarWrists(r,player,row);
            if(r.frames.size()<110&&tick-r.lastRecord>=3){r.lastRecord=tick;r.frames.add(row);}
        }catch(Throwable error){r.fail("render_consumer_observation_failed: "+error);}
    }
    private static void phase(Run r,double phase,long tick,net.minecraft.world.phys.Vec3 position){
        if(!Double.isFinite(phase)||phase<0||phase>=1){r.fail("invalid_actual_native_cycle_phase");return;}
        if(r.phaseTick>=0&&tick>r.phaseTick&&tick-r.phaseTick<=2){
            double delta=phase-r.phase;if(delta<0)delta+=1;r.phaseCycles+=delta;
            if(r.previousPhasePosition!=null)r.phaseDistance+=position.subtract(r.previousPhasePosition).horizontalDistance();
        }
        r.phase=phase;r.phaseTick=tick;r.previousPhasePosition=position;
    }
    /** RETURN of the real ready compositor. Merely loading a source resource
     * cannot produce this witness; its returned identity must reach skin later. */
    public static void swordWeaponDelta(GuardianMotionClips.Clip action,GuardianMotionClips.Clip result,float time,float weight){
        var mc=Minecraft.getInstance();if(!enabled()||!praxic(current)||current.ready<0||current.praxicPhase!=2||mc.player==null
            ||mc.options.getCameraType().isFirstPerson()||IrisShadowPass.active()||weight<=0||result==null)return;
        if(action!=GuardianMotionClips.get("weapons/body_c59991082e4dc8b4aa526db8")
            &&action!=GuardianMotionClips.get("weapons/body_226091f4831796e10f98c257"))return;
        var r=current;r.readyComposedPose=result;r.readyComposedFrame=GuardianPoseSockets.frame();r.readyComposedTime=time;
        var e=r.swordEvidence.get("ready");e.minimumSourceTime=Math.min(e.minimumSourceTime,time);e.maximumSourceTime=Math.max(e.maximumSourceTime,time);
    }
    private static String actualSwordKey(Run r,Player player,GuardianMotionClips.Clip actualSkin){
        if(r.praxicPhase==2&&r.readyComposedPose!=null
            &&(actualSkin==r.readyComposedPose||actualSkin==null&&r.readyComposedFrame==GuardianPoseSockets.frame()))return "ready";
        var accepted=SourceSwordInput.state(player);var debug=SourceSwordPose.debug(player);if(accepted==null||debug==null)return null;
        if(actualSkin!=null){
            var playback=state(SourceSwordPose.class,player,"PLAYBACK");if(playback==null)return null;var cache=field(playback,"cache");boolean same=false;
            for(String key:List.of("zero","rendered")){var value=field(cache,key);
                if(value!=null&&field(value,"sample") instanceof com.atlanticpho.destiny2mod.client.mobility.EmoteClient.Sample s&&s.clip()==actualSkin)same=true;}
            if(!same)return null;
        }
        for(var entry:PRAXIC_CLIPS.entrySet()){
            String key=entry.getKey();if(key.equals("ready"))continue;
            String expectedAction=key.startsWith("guard_")?key.equals("guard_exit")?"guard_exit":"guard":key;
            if(accepted.action().equals(expectedAction)&&debug.mode().startsWith("native."+entry.getValue().toLowerCase(Locale.ROOT)+":"))return key;
        }
        return null;
    }
    private static void praxicBodyConsumed(Run r,Player player,GuardianMotionClips.Clip actual,String bone){
        if(!bone.equals("leftArm")&&!bone.equals("rightArm"))return;
        String key=actualSwordKey(r,player,actual);if(key==null)return;
        long tick=player.level().getGameTime();var e=r.swordEvidence.get(key);e.skinTicks.add(tick);e.clientTicks.add(tick);e.skinBones.add(bone);
        if(e.frames.size()<8&&e.lastRecordedTick!=tick){e.lastRecordedTick=tick;
            var row=new JsonObject();row.addProperty("tick",tick);row.addProperty("actual_render_frame",GuardianPoseSockets.frame());
            row.addProperty("actual_returned_skin_clip_matches_source_cache",!key.equals("ready"));
            row.addProperty("actual_ready_compositor_return_identity_consumed",key.equals("ready"));
            row.addProperty("expected_source_clip",e.expectedClip);row.addProperty("bone",bone);
            row.add("actual_client_state",GSON.toJsonTree(SourceSwordInput.state(player)));
            row.add("actual_pose_debug",GSON.toJsonTree(SourceSwordPose.debug(player)));e.frames.add(row);
        }
    }
    /** Every real heldRoot return, including its rejected Java-reference gate.
     * Read existing state only: this observer must never call sample/pose. */
    public static void swordMount(PoseStack pose,ItemStack stack,boolean applied){
        var mc=Minecraft.getInstance();if(!enabled()||!praxic(current)||current.ready<0||mc.player==null||mc.level==null)return;
        var r=current;try{
            var context=HeldWeaponRenderContext.current();var owner=context==null?null:context.owner();
            var main=mc.player.getMainHandItem();long frame=GuardianPoseSockets.frame(),tick=mc.level.getGameTime();
            boolean sameReference=stack==main,sameInstance=NativeWeaponInstance.same(stack,main);
            boolean world=GuardianPoseSockets.worldPass(),shadow=IrisShadowPass.active(),finite=pose.last().pose().isFinite();
            boolean own=owner==mc.player&&!mc.options.getCameraType().isFirstPerson()&&world&&!shadow&&sameInstance;
            String key=own?actualSwordKey(r,mc.player,null):null;
            String outcome=applied?"applied":context==null?"false_no_held_context":owner!=mc.player?"false_other_owner"
                :!sameReference?"false_mainhand_Java_reference_mismatch":"false_after_owner_and_reference_gates";
            String diagnosticKey=r.praxicPhase+"/"+key+"/"+outcome+"/"+shadow;
            r.swordMountOutcomes.merge(diagnosticKey,1L,Long::sum);
            int diagnosticCount=r.swordMountDiagnosticCounts.getOrDefault(diagnosticKey,0);
            if(diagnosticCount<6&&r.swordMountReturns.size()<128){
                r.swordMountDiagnosticCounts.put(diagnosticKey,diagnosticCount+1);
                var row=new JsonObject();row.addProperty("tick",tick);row.addProperty("actual_render_frame",frame);
                row.addProperty("applied",applied);row.addProperty("outcome",outcome);row.addProperty("attributed_action",key);
                row.addProperty("context_present",context!=null);row.addProperty("owner_is_local_player",owner==mc.player);
                row.addProperty("context_partial_tick",context==null?0:context.partialTick());
                row.addProperty("owner_id",owner==null?-1:owner.getId());row.addProperty("owner_class",owner==null?"null":owner.getClass().getName());
                row.addProperty("owner_uuid",owner==null?"":owner.getUUID().toString());
                row.addProperty("local_player_alive",mc.player.isAlive());row.addProperty("local_player_spectator",mc.player.isSpectator());
                row.addProperty("local_player_passenger",mc.player.isPassenger());
                row.addProperty("same_mainhand_Java_reference",sameReference);row.addProperty("same_native_weapon_instance",sameInstance);
                row.addProperty("stack_identity",System.identityHashCode(stack));row.addProperty("mainhand_stack_identity",System.identityHashCode(main));
                row.addProperty("stack_weapon_instance",com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(stack));
                row.addProperty("mainhand_weapon_instance",com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(main));
                row.addProperty("stack_item",BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
                row.addProperty("camera_type",mc.options.getCameraType().name());row.addProperty("world_pass",world);row.addProperty("shadow_pass",shadow);
                var camera=mc.gameRenderer.getMainCamera();row.addProperty("actual_camera_entity",camera.getEntity()==null?-1:camera.getEntity().getId());
                row.addProperty("actual_camera_yaw",camera.getYRot());row.addProperty("actual_camera_pitch",camera.getXRot());
                row.addProperty("finite_returned_matrix",finite);row.addProperty("praxic_phase",r.praxicPhase);
                row.add("actual_client_state",GSON.toJsonTree(SourceSwordInput.state(mc.player)));
                row.add("actual_pose_debug",GSON.toJsonTree(SourceSwordPose.debug(mc.player)));r.swordMountReturns.add(row);
            }
            if(own){
                r.swordMount=new SwordMount(frame,tick,stack,mc.player,key,applied,finite);
                var e=r.swordEvidence.get(key);if(e!=null&&applied&&finite)e.mountTicks.add(tick);
                if(!finite)r.fail("praxic_actual_sword_mount_nonfinite");
            }
        }catch(Throwable error){r.fail("validation_praxic_actual_sword_mount_observer_failed: "+error);}
    }
    private static Run meshRun(){
        var r=current;if(!enabled()||!praxic(r)||r.ready<0)return null;
        long frame=GuardianPoseSockets.frame();
        if(r.meshObservationFrame!=frame){r.meshObservationFrame=frame;r.activeMeshes.clear();r.legacyMeshes.clear();r.streams.clear();r.streamProofs.clear();}
        return r.swordMount!=null&&r.swordMount.frame()==frame&&!IrisShadowPass.active()&&GuardianPoseSockets.worldPass()?r:null;
    }
    private static SwordEvidence meshAction(Run r,MeshStamp stamp){
        var m=stamp.mount;return m.applied()&&m.finite()&&m.frame()==GuardianPoseSockets.frame()?r.swordEvidence.get(m.key()):null;
    }
    private static void meshReturned(Run r,MeshStamp stamp,String route,boolean gpuConfirmed,int vertices,Object consumer,Object shader){
        var e=meshAction(r,stamp);var row=new JsonObject();
        row.addProperty("tick",stamp.mount.tick());row.addProperty("actual_render_frame",stamp.mount.frame());row.addProperty("route",route);
        row.addProperty("held_root_applied",stamp.mount.applied());row.addProperty("attributed_action",stamp.mount.key());
        row.addProperty("bone",stamp.bone);row.addProperty("vertices",vertices);row.addProperty("consumer_identity",System.identityHashCode(consumer));
        row.addProperty("consumer_class",consumer==null?"null":consumer.getClass().getName());
        row.addProperty("shader_class",shader==null?"null":shader.getClass().getName());
        row.addProperty("complete_owned_mesh_consumer_proof",e!=null);row.addProperty("gpu_confirmed",gpuConfirmed);
        row.addProperty("gpu_confirmation_boundary",gpuConfirmed?"real_drawWithShader_normal_return; no fragment/readback claim":"none; VertexConsumer submission and endBatch return only");
        if(e!=null){
            e.propTicks.add(stamp.mount.tick());e.meshRoutes.merge(route,1L,Long::sum);
            if(gpuConfirmed)e.gpuDrawTicks.add(stamp.mount.tick());
            if(e.meshFrames.size()<20)e.meshFrames.add(row);
        }else if(r.unattributedMeshReturns.size()<20)r.unattributedMeshReturns.add(row);
    }
    /** Runs once per mesh compile. The per-vertex hook below does no reflection,
     * context scan, JSON construction or per-vertex allocation. */
    public static void swordMeshBegin(Object mesh,String bone,int expectedVertices){
        var r=meshRun();if(r==null)return;
        try{
            var context=HeldWeaponRenderContext.current();var scope=field(SourceSwordMeshRender.class,"current");
            if(context==null||context.owner()!=r.swordMount.owner()||scope==null||field(scope,"item")!=r.swordMount.stack()
                ||field(scope,"temporalOwner")!=r.swordMount.owner())return;
            r.activeMeshes.put(mesh,new MeshStamp(r.swordMount,bone,expectedVertices));
        }catch(Throwable error){r.fail("validation_praxic_mesh_owner_observer_failed: "+error);}
    }
    public static void swordMeshEnd(Object mesh){var r=current;if(r!=null)r.activeMeshes.remove(mesh);}
    public static void swordStreamConsumer(Object mesh,Object source,Object type,Object consumer){
        var r=current;if(r==null||!enabled())return;var stamp=r.activeMeshes.get(mesh);if(stamp==null)return;
        var consumers=r.streams.computeIfAbsent(mesh,k->new IdentityHashMap<>());
        var stream=new StreamStamp(stamp,source,consumer,type,type==com.atlanticpho.destiny2mod.Destiny2Mod.MESH_RENDER_TYPE);
        consumers.put(consumer,stream);r.streamProofs.add(stream);
    }
    public static void swordVertexSubmitted(Object mesh,Object consumer){
        var r=current;if(r==null||!active||done)return;var consumers=r.streams.get(mesh);if(consumers==null)return;
        var stream=consumers.get(consumer);if(stream==null||stream.flushed)return;
        stream.vertices++;if(!stream.body)return;
        var e=r.swordEvidence.get(stream.mesh.mount.key());if(e==null)return;
        e.streamVertices++;if(stream.vertices==1)e.streamTicks.add(stream.mesh.mount.tick());
    }
    public static void swordStreamFlushReturned(Object source,Object type){
        var r=meshRun();if(r==null)return;
        for(var stream:r.streamProofs){
            if(stream.flushed||stream.source!=source||stream.type!=type||!stream.body||stream.vertices<stream.mesh.expectedVertices||stream.vertices<3)continue;
            stream.flushed=true;var e=r.swordEvidence.get(stream.mesh.mount.key());
            if(e!=null){e.streamFlushTicks.add(stream.mesh.mount.tick());e.flushedStreamVertices+=stream.vertices;}
            meshReturned(r,stream.mesh,"stream_vertices_and_same_consumer_endBatch_return",false,stream.vertices,stream.consumer,null);
        }
    }
    // Queue order identifies a submission even for shared and transient buffers.
    private static final java.util.ArrayDeque<Object> modelSubmissions=new java.util.ArrayDeque<>();
    public static void modelQueued(Object mesh){
        var key=new Object();
        modelSubmissions.addLast(key);
        GuardianThermalHudFeedbackSegment.recluseModelQueued(mesh,key);
        var r=current;if(r==null||!enabled())return;
        var stamp=r.activeMeshes.get(mesh);
        if(stamp!=null)r.legacyMeshes.put(key,stamp);
    }
    public static void modelDrawReturned(Matrix4f view,Matrix4f projection,Object shader){
        var key=modelSubmissions.removeFirst();
        swordLegacyDrawReturned(key,view,projection,shader);
        GuardianThermalHudFeedbackSegment.recluseLegacyDrawReturned(key,view,projection);
    }
    public static void swordLegacyDrawReturned(Object vertices,Matrix4f modelView,Matrix4f projection,Object shader){
        var r=meshRun();if(r==null)return;var stamp=r.legacyMeshes.remove(vertices);if(stamp==null)return;
        var context=HeldWeaponRenderContext.current();if(context==null||context.owner()!=stamp.mount.owner())return;
        if(!modelView.isFinite()||!projection.isFinite()){r.fail("praxic_actual_legacy_draw_nonfinite");return;}
        meshReturned(r,stamp,"legacy_deferred_drawWithShader_return",true,stamp.expectedVertices,vertices,shader);
    }
    public static void swordResidentDrawReturned(Object scope,Object draw){
        var r=meshRun();if(r==null||scope==null)return;
        try{
            var mount=r.swordMount;
            if(field(scope,"item")!=mount.stack()||field(scope,"temporalOwner")!=mount.owner()||Boolean.TRUE.equals(field(draw,"emission")))return;
            var modelView=(Matrix4f)field(draw,"modelView");var projection=(Matrix4f)field(draw,"projection");
            if(!modelView.isFinite()||!projection.isFinite()){r.fail("praxic_actual_resident_draw_nonfinite");return;}
            meshReturned(r,new MeshStamp(mount,"scoped_resident_owned_mesh",0),"scoped_resident_drawWithShader_return",true,0,
                field(draw,"vertices"),com.mojang.blaze3d.systems.RenderSystem.getShader());
        }catch(Throwable error){r.fail("validation_praxic_resident_draw_observer_failed: "+error);}
    }
    /** RETURN of the real native held-root operation, not a probe invocation. */
    public static void mount(PoseStack pose,ItemStack stack,boolean applied){
        if(!enabled()||current.ready<0||!applied||IrisShadowPass.active()||!GuardianPoseSockets.worldPass())return;
        var mc=Minecraft.getInstance();var context=HeldWeaponRenderContext.current();
        if(context==null||context.owner()!=mc.player||!NativeWeaponInstance.same(stack,mc.player.getMainHandItem()))return;
        current.mountFrames++;var scale=pose.last().pose().getScale(new Vector3f());
        if(!scale.isFinite())current.fail("nonfinite_actual_TP_mount_scale");else current.modelScale=scale.x;
        var gun=IGun.getIGunOrNull(stack);if(gun!=null){String id=gun.getGunId(stack).toString();
            current.actualGunIds.add(id);
            float units=MODEL_UNITS.computeIfAbsent(id,key->{
                var resource=mc.getResourceManager().getResource(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(gun.getGunId(stack).getNamespace(),"native/"+gun.getGunId(stack).getPath()+"_mounts.json"));
                if(resource.isEmpty())return 0f;
                try(var reader=resource.get().openAsReader()){var row=JsonParser.parseReader(reader).getAsJsonObject();return row.has("model_units_per_metre")?row.get("model_units_per_metre").getAsFloat():0f;}
                catch(Exception error){current.fail("owned_model_units_read_failed: "+error);return 0f;}
            });
            if(units>0)current.effectiveModelUnits=scale.x*units;
        }
        if(NativeGuardianBodySockets.lastGripError>1e-4)current.fail("actual_TP_owned_grip_detached");
    }
    /** Real generic display transform, if this branch is actually used.
     * Current sunshot_gun resolves to the canonical source gun ID: absence of
     * sunshot_mounts.json does not imply this operation will be reached. */
    public static void legacyScale(net.minecraft.world.item.ItemDisplayContext display,com.atlanticpho.destiny2mod.client.resource.pojo.TransformScale scale,PoseStack pose){
        if(!enabled()||current.ready<0||!current.spec.id().equals("old_sunshot_alias")||IrisShadowPass.active()
            ||display!=net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_LEFT_HAND&&display!=net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)return;
        var context=HeldWeaponRenderContext.current();if(context==null||context.owner()!=Minecraft.getInstance().player)return;
        if(scale!=null&&scale.getThirdPerson()!=null){current.legacyScaleFrames++;current.legacyDisplayScale=new Vector3f(scale.getThirdPerson());current.modelScale=pose.last().pose().getScale(new Vector3f()).x;}
    }
    /** Called while the real bow model's original object channels are applied. */
    public static void bow(BedrockGunModel model,ItemStack stack,Player player,NativeBowWorldPose scope){
        var mc=Minecraft.getInstance();if(!enabled()||current.ready<0||!current.spec.kind().equals("bow")||player!=mc.player||IrisShadowPass.active())return;
        var applied=field(scope,"previous");if(!(applied instanceof Map<?,?> nodes)||nodes.isEmpty())return;
        current.bowFrames++;var input=WeaponChargeInput.renderSnapshot(stack);
        if(input!=null&&input.fraction()>.85)current.chargedFrames++;
        var session=state(NativeBowWorldPose.class,player,"SESSIONS");
        if(session!=null&&field(session,"cached") instanceof NativeBowWorldPose.Frame frame){
            if(frame.nocking())current.nockFrames++;
            for(var node:nodes.keySet())if(node instanceof BedrockPart p){
                var expected=frame.parts().get(p.name);if(expected==null){current.fail("applied_bow_part_not_owned_by_actual_source_frame");continue;}
                var pos=expected.positionPixels();var q=expected.rotationXyzw();var size=expected.scale();
                double[] actual={p.offsetX,p.offsetY,p.offsetZ,p.additionalQuaternion.x,p.additionalQuaternion.y,p.additionalQuaternion.z,p.additionalQuaternion.w,p.xScale,p.yScale,p.zScale};
                double[] source={pos[0]/16,-pos[1]/16,pos[2]/16,q[0],q[1],q[2],q[3],size[0],size[1],size[2]};
                for(int i=0;i<actual.length;i++)current.bowControlError=Math.max(current.bowControlError,Math.abs(actual[i]-source[i]));current.bowControlSamples++;
            }
        }
        int hash=1;for(var node:nodes.keySet())if(node instanceof BedrockPart p){hash=31*hash+Float.floatToIntBits(p.offsetX);hash=31*hash+Float.floatToIntBits(p.offsetY);hash=31*hash+Float.floatToIntBits(p.offsetZ);hash=31*hash+p.additionalQuaternion.hashCode();}
        current.bowObjectStates.add(hash);
    }
    /** Natural production consumer callback; no probe obtains a second pose. */
    private static void solarWristConsumed(NativeSkillMeshRenderer.SolarWristDraw draw){
        if(nativeMotionPlan)NativeGoldenPoseSourceObserver.solar(draw);
        var mc=Minecraft.getInstance();
        if(enabled()&&daybreak(current)&&current.ready>=0&&mc.player!=null&&draw.player().equals(mc.player.getUUID())
            &&draw.ownerId()==mc.player.getId()&&draw.inventoryHash()==2274196886L&&draw.worldPass()&&!IrisShadowPass.active()
            &&draw.frame()==GuardianPoseSockets.frame()){current.solarWrist=draw;return;}
        if(!enabled()||current.ready<0||!current.spec.kind().equals("super")&&!solarAim(current)
            ||IrisShadowPass.active()||!draw.worldPass()||!draw.roaming()&&draw.contract()==null||mc.player==null
            ||!draw.player().equals(mc.player.getUUID())||draw.ownerId()!=mc.player.getId()
            ||draw.inventoryHash()!=current.spec.superHash()||draw.frame()!=GuardianPoseSockets.frame())return;
        current.solarWrist=draw;
        int action=GuardianActionClient.actionKind(mc.player);
        if(Set.of(119,121,181,182,183,184,185).contains(action))current.actualSolarActions.add(action);
    }
    private static Vector3f metricSourcePixels(float[] v){return new Vector3f(NativeSkillMetric.blocks(v[0]/16),NativeSkillMetric.blocks(v[1]/16),NativeSkillMetric.blocks(v[2]/16));}
    private static double matrixDifference(Matrix4f a,Matrix4f b){
        float[] first=a.get(new float[16]),second=b.get(new float[16]);double maximum=0;
        for(int i=0;i<16;i++)maximum=Math.max(maximum,Math.abs(first[i]-second[i]));return maximum;
    }
    private static void wristRoute(Run r,JsonObject row,String route){
        r.wristObservationRoutes.merge(route,1,Integer::sum);row.addProperty("actual_Solar_wrist_observation",route);
    }
    /** Compare the independent final posed skin sockets against the actual
     * source inputs consumed by this same prop render, not a static model
     * support point or an extra invocation of a native pose sampler. */
    private static void solarWrists(Run r,AbstractClientPlayer player,JsonObject row){
        var draw=r.solarWrist;long frame=GuardianPoseSockets.frame();
        if(r.wristCheckedFrame==frame)return;
        if(draw==null||draw.frame()!=frame){wristRoute(r,row,"no_same_frame_roaming_source_consumer");return;}
        if(r.propFrame!=frame||r.solarMeshToLocator==null){wristRoute(r,row,"no_same_frame_post_attach_observer");return;}
        var left=GuardianPoseSockets.current(player,GuardianPoseSockets.View.THIRD_PERSON,GuardianPoseSockets.Socket.LEFT_WRIST);
        var right=GuardianPoseSockets.current(player,GuardianPoseSockets.View.THIRD_PERSON,GuardianPoseSockets.Socket.RIGHT_WRIST);
        var view=GuardianPoseSockets.currentWorldView();
        if(left.isEmpty()||right.isEmpty()||view.isEmpty()||left.get().frame()!=frame||right.get().frame()!=frame){wristRoute(r,row,"no_same_frame_final_skin_wrists");return;}
        r.wristCheckedFrame=frame;
        var contract=draw.contract();var source=draw.positionSourcePixels();var sourceLeft=draw.leftWristSourcePixels();
        if(contract==null||contract.length!=3||contract[0]!=1||contract[1]!=16||contract[2]!=8
            ||source==null||source.length!=3||sourceLeft==null||sourceLeft.length!=3||draw.poseClip()==null){wristRoute(r,row,"invalid_completed_source_contract");r.fail("actual_Solar_wrist_source_contract_missing");return;}
        var palmContract=draw.mcHandAnchorContract();
        boolean palmMapped=palmContract!=null&&palmContract.length==3&&palmContract[0]==2&&palmContract[1]==16&&palmContract[2]==9;
        var leftPalm=GuardianPoseSockets.current(player,GuardianPoseSockets.View.THIRD_PERSON,GuardianPoseSockets.Socket.LEFT_PALM);
        var rightPalm=GuardianPoseSockets.current(player,GuardianPoseSockets.View.THIRD_PERSON,GuardianPoseSockets.Socket.RIGHT_PALM);
        var anchorPixels=draw.rightHandAnchorPixels();var leftAnchorPixels=draw.leftHandAnchorPixels();
        if(palmMapped&&(anchorPixels==null||anchorPixels.length!=3||leftAnchorPixels==null||leftAnchorPixels.length!=3
            ||draw.handAnchorMatrix()==null||!draw.handAnchorMatrix().isFinite()
            ||leftPalm.isEmpty()||rightPalm.isEmpty()||leftPalm.get().frame()!=frame||rightPalm.get().frame()!=frame)){
            wristRoute(r,row,"computed_palm_contract_without_actual_same_frame_skin_palms");
            r.fail("actual_Solar_palm_contract_or_final_skin_palms_missing");return;
        }
        var skinBones=r.skinPoseFrame==frame?r.actualSkinPoses.get(draw.poseClip()):null;
        boolean samePose=skinBones!=null&&skinBones.containsAll(List.of("leftArm","rightArm"));
        row.addProperty("same_frozen_body_pose_reached_skin_and_prop",samePose);
        if(!samePose){wristRoute(r,row,"body_object_not_seen_by_actual_skin_consumer");r.fail("actual_Solar_skin_and_prop_consumed_different_body_pose");return;}
        if(!draw.forearmMatrix().isFinite()||!draw.wristMatrix().isFinite()||!draw.propMatrix().isFinite()){r.fail("actual_Solar_wrist_prop_matrix_nonfinite");return;}
        var offset=metricSourcePixels(source);var relativeLeft=metricSourcePixels(sourceLeft);
        double metricError=offset.distance(draw.locatorOffsetBlocks());r.sourceMetricError=Math.max(r.sourceMetricError,metricError);
        // Source wrist coordinates are unchanged. A completed MC palm adapter
        // must be checked against real HAND sockets, separately from WRIST.
        var anchor=palmMapped?new Vector3f(anchorPixels).div(16):new Vector3f(0,8f/16,0);
        var expected=new Matrix4f(draw.forearmMatrix()).translate(anchor).translate(offset).rotate(draw.locatorRotation());
        boolean maulModelRoot=r.spec.superHash()==2747500760L;
        if(!maulModelRoot)expected.mul(r.solarMeshToLocator);
        double matrixError=matrixDifference(expected,r.propPose);r.sourceMatrixError=Math.max(r.sourceMatrixError,matrixError);
        var actualRightWrist=right.get().cameraPosition();var actualLeftWrist=left.get().cameraPosition();
        var actualRight=palmMapped?rightPalm.get().cameraPosition():actualRightWrist;
        var actualLeft=palmMapped?leftPalm.get().cameraPosition():actualLeftWrist;
        var rendererRight=new Matrix4f(view.get()).mul(draw.wristMatrix()).transformPosition(new Vector3f());
        var expectedLeft=new Matrix4f(view.get()).mul(draw.forearmMatrix()).transformPosition(new Vector3f(relativeLeft).add(anchor));
        var locatorDelta=new Matrix4f(view.get()).mul(draw.forearmMatrix()).transformDirection(new Vector3f(offset));
        var expectedLocator=actualRight.add(locatorDelta.x,locatorDelta.y,locatorDelta.z);
        var locatorInMesh=maulModelRoot?new Vector3f():new Matrix4f(r.solarMeshToLocator).invert().transformPosition(new Vector3f());
        var actualLocator=new Matrix4f(view.get()).mul(r.propPose).transformPosition(locatorInMesh);
        double rightError=actualRightWrist.distanceTo(new net.minecraft.world.phys.Vec3(rendererRight));
        double leftError=actualLeft.distanceTo(new net.minecraft.world.phys.Vec3(expectedLeft));
        double locatorError=expectedLocator.distanceTo(new net.minecraft.world.phys.Vec3(actualLocator));
        r.rightWristError=Math.max(r.rightWristError,rightError);
        if(palmMapped){
            var expectedHand=new Matrix4f(view.get()).mul(draw.handAnchorMatrix()).transformPosition(new Vector3f());
            double handError=actualRight.distanceTo(new net.minecraft.world.phys.Vec3(expectedHand));
            r.rightPalmError=Math.max(r.rightPalmError,handError);r.leftPalmError=Math.max(r.leftPalmError,leftError);r.palmContractFrames++;
            r.sourceMatrixError=Math.max(r.sourceMatrixError,matrixDifference(new Matrix4f(draw.forearmMatrix()).translate(anchor),draw.handAnchorMatrix()));
            row.addProperty("actual_Solar_right_skin_palm_error_blocks",handError);
            row.addProperty("actual_Solar_left_source_palm_error_blocks",leftError);
            row.add("actual_MC_palm_anchor_contract",GSON.toJsonTree(palmContract));
            row.add("actual_MC_right_palm_anchor_pixels",GSON.toJsonTree(anchorPixels));
            row.add("actual_MC_left_palm_anchor_pixels",GSON.toJsonTree(leftAnchorPixels));
            row.add("actual_renderer_palm_anchor_matrix",GSON.toJsonTree(draw.handAnchorMatrix().get(new float[16])));
        }else r.leftWristError=Math.max(r.leftWristError,leftError);
        r.gripError=Math.max(r.gripError,locatorError);r.supportError=Math.max(r.supportError,leftError);r.gripSamples++;r.supportSamples++;
        if(player.onGround()){r.groundWristSamples++;r.groundSupportError=Math.max(r.groundSupportError,leftError);}
        else{r.airWristSamples++;r.airSupportError=Math.max(r.airSupportError,leftError);}
        row.addProperty("actual_Solar_wrist_contract_frame",draw.frame());row.addProperty("actual_Solar_pose_identity",System.identityHashCode(draw.poseClip()));
        row.addProperty("actual_Solar_pose_time",draw.poseTime());row.addProperty("actual_Solar_right_skin_wrist_error_blocks",rightError);
        row.addProperty("actual_Solar_roaming_pose",draw.roaming());row.addProperty("actual_Solar_binding",draw.propBindingClip());
        row.addProperty("actual_Solar_left_source_hand_reference_error_blocks",leftError);row.addProperty("actual_Solar_source_locator_once_error_blocks",locatorError);
        row.addProperty("actual_MC_hand_reference",palmMapped?"visible_hand_volume_center":"legacy_axis_wrist_not_palm_verified");
        row.addProperty("actual_Solar_metric_conversion_error_blocks",metricError);row.addProperty("actual_Solar_full_prop_matrix_error",matrixError);
        row.add("actual_source_locator_pixels",GSON.toJsonTree(source));row.add("actual_source_left_wrist_pixels",GSON.toJsonTree(sourceLeft));
        row.add("actual_source_wrist_contract",GSON.toJsonTree(contract));row.add("actual_source_locator_orientation_xyzw",GSON.toJsonTree(new float[]{draw.locatorRotation().x,draw.locatorRotation().y,draw.locatorRotation().z,draw.locatorRotation().w}));
        row.add("actual_left_skin_wrist_camera",GSON.toJsonTree(actualLeftWrist));row.add("actual_right_skin_wrist_camera",GSON.toJsonTree(actualRightWrist));
        if(palmMapped){row.add("actual_left_skin_palm_camera",GSON.toJsonTree(actualLeft));row.add("actual_right_skin_palm_camera",GSON.toJsonTree(actualRight));}
        row.add("actual_forearm_matrix_after_bend",GSON.toJsonTree(draw.forearmMatrix().get(new float[16])));
        row.add("actual_renderer_wrist_matrix",GSON.toJsonTree(draw.wristMatrix().get(new float[16])));
        row.add("actual_original_mesh_to_locator",GSON.toJsonTree(r.solarMeshToLocator.get(new float[16])));
        row.add("actual_source_prop_matrix",GSON.toJsonTree(r.propPose.get(new float[16])));wristRoute(r,row,"actual_same_frame_source_and_skin_compared");
        // Independent authored points on the actual mesh, rather than only
        // consistency between a body wrist vector and its own render matrix.
        if(r.solarModelGrip!=null&&r.solarModelSupport!=null&&leftPalm.isPresent()&&rightPalm.isPresent()
            &&leftPalm.get().frame()==frame&&rightPalm.get().frame()==frame){
            var modelToCamera=new Matrix4f(view.get()).mul(r.propPose);
            var grip=modelToCamera.transformPosition(new Vector3f(r.solarModelGrip));
            var support=modelToCamera.transformPosition(new Vector3f(r.solarModelSupport));
            double gripDistance=rightPalm.get().cameraPosition().distanceTo(new net.minecraft.world.phys.Vec3(grip));
            double supportDistance=leftPalm.get().cameraPosition().distanceTo(new net.minecraft.world.phys.Vec3(support));
            r.solarModelContactSamples++;r.solarGripPalmDistance=Math.max(r.solarGripPalmDistance,gripDistance);
            r.solarSupportPalmDistance=Math.max(r.solarSupportPalmDistance,supportDistance);
            row.addProperty("actual_model_grip_to_right_palm_blocks",gripDistance);
            row.addProperty("actual_model_support_to_left_palm_blocks",supportDistance);
            row.add("actual_model_grip_camera",GSON.toJsonTree(grip));row.add("actual_model_support_camera",GSON.toJsonTree(support));
            row.addProperty("model_contact_is_visual_acceptance",false);
        }
        if(r.worstSupportFrame==null||leftError>=r.supportError)r.worstSupportFrame=row.deepCopy();
    }
    /** Actual post-attach matrix from the already executed production call. */
    public static void superMount(PoseStack pose,NativeSkillMeshAssets.Binding binding,AbstractClientPlayer player,boolean applied){
        if(!enabled()||current.ready<0||!applied||player!=Minecraft.getInstance().player||!current.spec.kind().equals("super")||IrisShadowPass.active())return;
        var r=current;if(binding.inventoryHash()!=r.spec.superHash())return;
        var draw=r.solarWrist;if(draw==null||draw.frame()!=GuardianPoseSockets.frame()||!draw.propBindingClip().equals(binding.bodyClip()))return;
        r.propFrame=GuardianPoseSockets.frame();r.propPose=new Matrix4f(pose.last().pose());r.solarMeshToLocator=new Matrix4f(binding.meshToLocator());
        if(r.solarModelGrip==null)try(var reader=Minecraft.getInstance().getResourceManager().getResourceOrThrow(
                net.minecraft.resources.ResourceLocation.parse("destiny2mod:guardian_super_hold_contacts.json")).openAsReader()){
            var profile=JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("profiles")
                .getAsJsonObject(Long.toUnsignedString(r.spec.superHash())).getAsJsonObject("model_root_contact_points_source");
            var grip=profile.getAsJsonArray("grip");var support=profile.getAsJsonArray("support");
            r.solarModelGrip=new Vector3f(NativeSkillMetric.blocks(grip.get(0).getAsFloat()),NativeSkillMetric.blocks(grip.get(1).getAsFloat()),NativeSkillMetric.blocks(grip.get(2).getAsFloat()));
            r.solarModelSupport=new Vector3f(NativeSkillMetric.blocks(support.get(0).getAsFloat()),NativeSkillMetric.blocks(support.get(1).getAsFloat()),NativeSkillMetric.blocks(support.get(2).getAsFloat()));
        }catch(Exception error){r.fail("actual_Solar_model_contact_source_missing");}
        r.sourceMatrixError=Math.max(r.sourceMatrixError,matrixDifference(r.propPose,draw.propMatrix()));
    }
    /** Read the completed clip already consumed by actual skin, armor and sword. */
    private static void observeDaybreakPose(Minecraft mc,Run r,AbstractClientPlayer player,PlayerModel<?> model){
        int action=GuardianActionClient.actionKind(player);if(!NativeDaybreakActions.isFire(action)&&action!=261&&action!=262)return;
        long frame=GuardianPoseSockets.frame();var completed=state(NativeWarlockSuperMotion.class,player,"ACTIONS");
        var actual=completed==null?null:field(completed,"frame");if(!(actual instanceof GuardianActionClient.MotionFrame body)||body.definition().action()!=action)return;
        var draw=r.solarWrist;var bones=draw==null?Set.<String>of():r.actualSkinPoses.getOrDefault(draw.poseClip(),Set.of());
        boolean same=draw!=null&&draw.frame()==frame&&r.skinPoseFrame==frame&&draw.poseClip()==body.clip()
            &&Math.abs(draw.poseTime()-body.sample().time())<.001&&bones.containsAll(List.of("head","torso","leftArm","rightArm","leftLeg","rightLeg"));
        double armor=aimArmorError(mc,player,model);boolean armorRead=Double.isFinite(armor);
        if(armorRead){r.daybreakArmor.add(frame);r.daybreakArmorError=Math.max(r.daybreakArmorError,armor);if(armor>.005)r.fail("daybreak_actual_skin_armor_pose_diverged");}
        boolean submitted=r.daybreakSubmitted.containsKey(frame);boolean shared=same&&armorRead&&submitted;
        if(shared){r.daybreakShared.computeIfAbsent(action,k->new TreeSet<>()).add(frame);r.daybreakSharedInstances.add(GuardianActionClient.actionInstance(player));}
        var server=GuardianMotionFeedbackFixture.snapshot();var trial=r.daybreakTrial;
        boolean parallel=shared&&NativeDaybreakActions.isFire(action)&&server!=null&&server.index()==r.index&&server.airAction()==38&&server.airCast()>0&&trial!=null;
        if(parallel){
            if(r.daybreakStep>=6&&r.daybreakStep<=7&&server.airCast()==r.daybreakFlight&&server.airStart()==r.daybreakFlightStart&&server.airDuration()==r.daybreakFlightDuration)r.daybreakGlideThenFire=true;
            if(r.daybreakStep==10&&daybreakFireActive(server)&&server.airStart()>=server.throwStart())r.daybreakFireThenGlide=true;
        }
        long tick=mc.level.getGameTime();if(r.daybreakRender.size()<100&&tick!=r.daybreakRenderTick){r.daybreakRenderTick=tick;var row=new JsonObject();
            row.addProperty("tick",tick);row.addProperty("actual_pose_frame",frame);row.addProperty("action",action);row.addProperty("actual_action_instance",GuardianActionClient.actionInstance(player));row.addProperty("actual_source_clip",body.definition().clip());
            row.addProperty("completed_pose_identity",System.identityHashCode(body.clip()));row.addProperty("actual_completed_source_channel_count",body.clip().tracks().size());
            row.addProperty("actual_completed_source_time",body.sample().time());row.addProperty("actual_skin_pose_frame",r.skinPoseFrame);
            row.addProperty("actual_sword_draw_present",draw!=null);row.addProperty("actual_sword_frame_matches",draw!=null&&draw.frame()==frame);
            row.addProperty("actual_skin_frame_matches",r.skinPoseFrame==frame);row.addProperty("actual_sword_completed_identity_matches",draw!=null&&draw.poseClip()==body.clip());
            row.addProperty("actual_sword_completed_source_time_matches",draw!=null&&Math.abs(draw.poseTime()-body.sample().time())<.001);
            row.addProperty("actual_sword_pose_has_six_skin_bones",bones.containsAll(List.of("head","torso","leftArm","rightArm","leftLeg","rightLeg")));
            if(draw!=null){row.addProperty("actual_sword_pose_frame",draw.frame());row.addProperty("actual_sword_pose_identity",System.identityHashCode(draw.poseClip()));
                row.addProperty("actual_sword_source_time",draw.poseTime());row.addProperty("actual_sword_owner_id",draw.ownerId());row.addProperty("actual_sword_inventory_hash",draw.inventoryHash());row.addProperty("actual_sword_world_pass",draw.worldPass());}
            var actualSkinPoses=new JsonArray();for(var entry:r.actualSkinPoses.entrySet()){var observed=new JsonObject();
                observed.addProperty("pose_identity",System.identityHashCode(entry.getKey()));observed.add("bones",GSON.toJsonTree(new TreeSet<>(entry.getValue())));
                observed.add("actual_sample_times",GSON.toJsonTree(r.actualSkinPoseTimes.getOrDefault(entry.getKey(),Set.of())));actualSkinPoses.add(observed);}
            row.add("actual_consumed_skin_pose_groups",actualSkinPoses);
            row.addProperty("same_frame_full_skin_and_sword_clip",same);row.addProperty("same_frame_actual_armor_read",armorRead);if(armorRead)row.addProperty("armor_rotation_error",armor);
            row.addProperty("same_frame_actual_sword_submitted_vertices",r.daybreakSubmitted.getOrDefault(frame,0));row.addProperty("same_frame_skin_armor_sword",shared);
            row.addProperty("parallel_actual_GLIDE38_clock",parallel);if(server!=null){row.addProperty("server_air_instance",server.airCast());row.addProperty("server_air_start",server.airStart());row.addProperty("server_air_duration",server.airDuration());}
            row.addProperty("actual_paid_parent",trial==null?0:trial.parent);
            boolean actualParallel=NativeDaybreakActions.isFire(action)&&server!=null&&server.index()==r.index&&server.airAction()==38&&server.airCast()>0&&trial!=null;
            row.addProperty("actual_first_order_GLIDE_clock_matches",actualParallel&&r.daybreakStep>=6&&r.daybreakStep<=7
                &&server.airCast()==r.daybreakFlight&&server.airStart()==r.daybreakFlightStart&&server.airDuration()==r.daybreakFlightDuration);
            row.addProperty("actual_second_order_GLIDE_started_during_FIRE",actualParallel&&r.daybreakStep==10
                &&daybreakFireActive(server)&&server.airStart()>=server.throwStart());
            r.daybreakRender.add(row);}
    }
    private static void daybreakCapture(Minecraft mc,Run r,long frame){
        if(r.contactCameraSetupFrame!=frame)return;
        if(r.spec.kind().equals("daybreak_ground")&&(r.daybreakShared.getOrDefault(NativeDaybreakActions.FIRE,Set.of()).contains(frame)||r.daybreakShared.getOrDefault(NativeDaybreakActions.FIRE_FOLLOWUP,Set.of()).contains(frame))
            &&(r.daybreakGlideThenFire||r.daybreakFireThenGlide))capture(mc,"daybreak-260-actual-glide-parallel-skin-armor-sword");
        if(r.spec.kind().equals("daybreak_air")&&r.daybreakShared.getOrDefault(261,Set.of()).contains(frame))capture(mc,"daybreak-261-after-actual-air98-original-end");
    }
    private static void observeMaulHeavyFrame(Minecraft mc,Run r,long frame){
        if(r.geometryCast<=0)return;
        for(var row:NativeBurningMaulStreakDiagnostic.diagnosticSamples(mc.player.getId(),r.geometryCast,r.geometryProbeSequence)){
            long seq=row.get("diagnostic_sequence").getAsLong();r.geometryProbeSequence=Math.max(r.geometryProbeSequence,seq);
            var meta=maulGeometryMetadata(row);if(meta==null||!meta.has("source_action")||meta.get("source_action").getAsInt()!=185)continue;
            String event=row.get("event").getAsString();var copy=row.deepCopy();r.geometryEvidence.add(copy);
            if(event.equals("actual_Maul_current_CPU_particle_draw")&&r.geometryHeavyIdentity>0
                &&meta.has("source_attack")&&meta.get("source_attack").getAsLong()==r.geometryHeavyIdentity
                &&meta.has("particle")&&meta.has("CPU")&&meta.has("material")
                &&row.has("actual_current_CPU_packed_summary")&&!row.getAsJsonObject("actual_current_CPU_packed_summary").has("unavailable")
                &&geometryNumber(row,"count",0)>0&&geometryNumber(row,"instances",0)>0
                &&row.has("actual_original_draw_returned_normally")&&row.get("actual_original_draw_returned_normally").getAsBoolean()
                &&row.has("draw_return_matches_collected_frame")&&row.get("draw_return_matches_collected_frame").getAsBoolean()){
                String material=meta.get("material").getAsString(),triple=meta.get("particle").getAsString()+"/"+meta.get("CPU").getAsString()+"/"+material;
                if(Set.of("80D918A4/80D918A2/80D918A3","80D918A7/80D918A5/80D918A6").contains(triple)){
                    r.maulHeavyCpuDrawFrames.computeIfAbsent(material,k->new TreeSet<>()).add(meta.get("actual_pose_frame").getAsLong());r.maulHeavyCpuLastDraw=copy;
                }
            }
            if(event.equals("actual_Maul_original_draw_vertex_feedback")&&geometryNumber(row,"actual_written_triangles",0)>0){
                var clip=row.getAsJsonObject("actual_clip_summary");if(clip.get("nonfinite_triangles").getAsInt()>0)r.fail("maul_heavy_actual_source_draw_nonfinite");
                r.geometryTFFrames++;String material=meta.get("material").getAsString();r.geometryHeldMaterials.add(material);r.geometryHeldActions.add(185);
            }
            if(event.equals("actual_Maul_C3478A_joined_CPU9_ribbon")&&row.getAsJsonObject("actual_joined_CPU9_summary").get("nonfinite_lanes").getAsInt()!=0)r.fail("maul_heavy_actual_CPU9_nonfinite");
        }
        // Actual authority packets received by the presentation, not a guessed
        // accepted+6 windup age. Do not invoke the source renderer/pose again.
        try{
            var actors=field(NativeBurningMaulPresentation.class,"ACTORS");var waves=field(NativeBurningMaulPresentation.class,"WAVES");
            if(actors instanceof Map<?,?> entries)for(var entry:entries.entrySet())if(number(entry.getKey(),"owner")==mc.player.getId()&&number(entry.getKey(),"cast")==r.geometryCast&&entry.getValue() instanceof Iterable<?> packets)
                for(var packet:packets)if(packet instanceof BurningMaulActorPacket actor&&actor.action()==185&&actor.attack()==r.geometryHeavyIdentity&&actor.stage()==BurningMaulActorPacket.FEEDBACK){
                    if(r.geometrySeen.add("actor/"+actor.attack()+"/"+actor.stage()))r.maulHeavyImpact.add(GSON.toJsonTree(actor));r.maulHeavyContact=true;if(r.maulHeavyImpactTick<0)r.maulHeavyImpactTick=actor.serverTick();}
            if(waves instanceof Map<?,?> entries)for(var entry:entries.entrySet())if(number(entry.getKey(),"owner")==mc.player.getId()&&number(entry.getKey(),"cast")==r.geometryCast&&entry.getValue() instanceof Iterable<?> packets)
                for(var packet:packets)if(packet instanceof BurningMaulWavePacket wave&&wave.action()==185&&wave.attack()==r.geometryHeavyIdentity&&wave.stage()==BurningMaulWavePacket.BORN){
                    if(r.geometrySeen.add("wave/"+wave.attack()+"/"+wave.stage()))r.maulHeavyImpact.add(GSON.toJsonTree(wave));r.maulHeavyContact=true;if(r.maulHeavyImpactTick<0)r.maulHeavyImpactTick=wave.serverTick();}
            if(r.maulHeavyContact&&mc.level.getGameTime()>=r.maulHeavyImpactTick&&mc.level.getGameTime()<=r.maulHeavyImpactTick+12){
                var receipt=Class.forName("com.atlanticpho.destiny2mod.client.render.NativeSolarFrameReceipt");var latest=field(receipt,"latest");
                if(latest!=null&&number(latest,"gameTick")>=r.maulHeavyImpactTick&&number(latest,"gameTick")<=mc.level.getGameTime()
                    &&field(latest,"submissions") instanceof Iterable<?> submissions){
                    // Frame.casts currently inventories only generic grenade
                    // actors. Use its actual same-serial per-cast particle
                    // receipt for Maul identity; never manufacture membership.
                    var session=field(NativeSolarMcRenderer.class,"session");var collector=field(session,"particles");Object castReceipt=null;
                    if(field(collector,"receipts") instanceof Iterable<?> receipts)for(var candidate:receipts){var id=field(candidate,"cast");
                        if(number(id,"owner")==mc.player.getId()&&number(id,"cast")==r.geometryCast&&number(candidate,"frameSerial")==number(latest,"serial")&&number(candidate,"rasterDraws")>0)castReceipt=candidate;}
                    var admitted=new TreeSet<String>();Object actualCast=null;var casts=field(NativeBurningMaulPresentation.class,"CASTS");
                    if(casts instanceof Map<?,?> entries)for(var entry:entries.entrySet())if(number(entry.getKey(),"owner")==mc.player.getId()&&number(entry.getKey(),"cast")==r.geometryCast)actualCast=entry.getValue();
                    if(actualCast!=null&&field(field(actualCast,"batch"),"entries") instanceof Map<?,?> entries)for(var entry:entries.values()){
                        var phase=field(field(entry,"owner"),"phase");
                        if(field(phase,"cast")!=actualCast||number(phase,"sourceAction")!=185||number(phase,"sourceAttack")!=r.geometryHeavyIdentity
                            ||!Boolean.TRUE.equals(field(entry,"published"))||!Boolean.TRUE.equals(field(entry,"visible")))continue;
                        if(field(field(entry,"source"),"slots") instanceof Map<?,?> slots&&slots.get(24) instanceof String material)admitted.add(material);
                    }
                    var drawn=new TreeSet<String>();if(castReceipt!=null&&field(castReceipt,"rasterTags") instanceof Iterable<?> materials)for(var material:materials)drawn.add(String.valueOf(material));
                    drawn.retainAll(admitted);boolean raster=false;var actual=new JsonArray();
                    for(var submission:submissions)if("Raster".equals(field(submission,"stage"))&&number(submission,"commands")>0&&number(submission,"elements")>0
                        &&drawn.contains(String.valueOf(field(submission,"material")))){raster=true;actual.add(GSON.toJsonTree(submission));}
                    if(raster){r.maulHeavyRaster=true;if(r.maulHeavyImpact.size()<6){var row=new JsonObject();row.addProperty("actual_pose_frame",frame);row.addProperty("actual_heavy_attack",r.geometryHeavyIdentity);row.addProperty("actual_frame_receipt_serial",number(latest,"serial"));row.addProperty("actual_frame_receipt_tick",number(latest,"gameTick"));
                        row.add("actual_same_serial_Maul_owner_cast_particle_receipt",GSON.toJsonTree(castReceipt));row.add("actual185_attack_admitted_entry_materials",GSON.toJsonTree(admitted));row.add("actual_matched_Maul_raster_materials",GSON.toJsonTree(drawn));row.add("actual_nonempty_raster_submissions_at_heavy_feedback",actual);r.maulHeavyImpact.add(row);}
                        var cpu=r.maulHeavyCpuLastDraw;
                        if(r.maulHeavyCpuImpactJoin==null&&r.contactCameraSetupFrame==frame&&cpu!=null
                            &&cpu.get("actual_pose_frame").getAsLong()==frame&&cpu.get("frame").getAsLong()==(long)number(latest,"serial")
                            &&actual.asList().stream().anyMatch(v->v.getAsJsonObject().get("material").getAsString().equals(cpu.get("material").getAsString()))){
                            var join=new JsonObject();for(String name:List.of("diagnostic_sequence","owner","cast","source_action","source_attack","particle","CPU","material","work","actual_draw_group","actual_draw_record_base","actual_draw_group_records","frame","actual_pose_frame","actual_draw_return_frame","actual_draw_return_pose_frame","count","instances","actual_original_draw_returned_normally","draw_return_matches_collected_frame"))if(cpu.has(name))join.add(name,cpu.get(name).deepCopy());
                            r.maulHeavyCpuImpactJoin=join;capture(mc,"maul-heavy-185-actual-impact-original-materials");}}
                }
            }
        }catch(ReflectiveOperationException error){r.fail("maul_heavy_actual_impact_receipt_observer_failed: "+error);}
    }
    private static void propSubmitted(NativeSkillMeshRenderer.SustainedMeshDraw draw){
        var mc=Minecraft.getInstance();
        if(enabled()&&daybreak(current)&&current.ready>=0&&mc.player!=null&&draw.ownerId()==mc.player.getId()
            &&draw.inventoryHash()==2274196886L&&draw.submittedVertices()>0&&!IrisShadowPass.active()&&GuardianPoseSockets.worldPass()){
            current.daybreakSubmitted.put(GuardianPoseSockets.frame(),draw.submittedVertices());
            while(current.daybreakSubmitted.size()>4096)current.daybreakSubmitted.remove(current.daybreakSubmitted.keySet().iterator().next());return;}
        if(!enabled()||current.ready<0||!current.spec.kind().equals("super")&&!solarAim(current)||IrisShadowPass.active()
            ||draw.ownerId()!=mc.player.getId()||draw.inventoryHash()!=current.spec.superHash()||!draw.roaming()||draw.submittedVertices()<=0)return;
        submittedFrame(mc);
    }
    private static void submittedFrame(Minecraft mc){
        if(solarAim(current))current.aimSubmittedFrames.add(GuardianPoseSockets.frame());
        if(current.lastPropDraw==GuardianPoseSockets.frame())return;current.lastPropDraw=GuardianPoseSockets.frame();
        current.propSubmissions++;if(mc.player.onGround())current.groundSuperFrames++;else current.airSuperFrames++;
    }
    /** The original Solar renderer normally captures instead of executing the
     * rigid fallback. Observe its actual submitted pass queue as well; a
     * capture alone or a mesh/profile existing is not a submitted pass. */
    private static void sourceSubmissions(Minecraft mc){
        if(!current.spec.kind().equals("super")&&!solarAim(current)&&!daybreak(current))return;
        var draws=field(heldCaptureType,"DRAWS");if(!(draws instanceof Iterable<?> rows))return;
        for(var draw:rows){var held=field(draw,"held");
            if(number(draw,"submittedPasses")<=0||number(held,"ownerId")!=mc.player.getId()
                ||number(held,"inventoryHash")!=current.spec.superHash()||number(held,"frame")!=GuardianPoseSockets.frame()
                ||field(held,"view")!=NativeSkillMeshAssets.View.TP)continue;
            if(daybreak(current)){daybreakSourceSubmitted(mc,current,draw,held);continue;}
            submittedFrame(mc);break;
        }
    }
    /** The source-material sword is submitted after PlayerRenderer returns.
     * Join that completed pass with this frame's already observed skin/armor;
     * the old rigid-mesh probe alone cannot observe an active Daybreak sword. */
    private static void daybreakSourceSubmitted(Minecraft mc,Run r,Object draw,Object held){
        if(field(held,"level")!=mc.level||!"80C34CE1".equals(field(draw,"model"))||Boolean.TRUE.equals(field(draw,"transparent")))return;
        long frame=GuardianPoseSockets.frame();
        for(var value:r.daybreakRender){var row=value.getAsJsonObject();
            int action=row.get("action").getAsInt();
            long paidParent=row.get("actual_paid_parent").getAsLong();
            long expectedHeld=action==262?row.get("actual_action_instance").getAsLong():paidParent;
            if(action==262&&com.atlanticpho.destiny2mod.client.render.NativeDaybreakHeldOwner.acceptedParent(
                    mc.player.getId(),expectedHeld)!=paidParent)continue;
            if(row.get("actual_pose_frame").getAsLong()!=frame
                ||number(held,"cast")!=expectedHeld
                ||number(held,"actionKind")!=row.get("action").getAsInt()
                ||!Objects.equals(field(held,"bodyClip"),row.get("actual_source_clip").getAsString())
                ||Math.abs(number(held,"sourceTime")-row.get("actual_completed_source_time").getAsDouble())>=.001)continue;
            int passes=(int)number(draw,"submittedPasses");row.addProperty("same_frame_actual_source_sword_submitted_passes",passes);
            row.addProperty("actual_source_sword_model","80C34CE1");row.addProperty("actual_source_sword_paid_parent",paidParent);
            row.addProperty("actual_source_sword_held_identity",expectedHeld);
            boolean shared=row.get("same_frame_full_skin_and_sword_clip").getAsBoolean()&&row.get("same_frame_actual_armor_read").getAsBoolean();
            row.addProperty("same_frame_skin_armor_sword",shared);if(!shared)continue;
            r.daybreakShared.computeIfAbsent(row.get("action").getAsInt(),k->new TreeSet<>()).add(frame);
            r.daybreakSharedInstances.add(row.get("actual_action_instance").getAsLong());
            boolean first=row.get("actual_first_order_GLIDE_clock_matches").getAsBoolean(),second=row.get("actual_second_order_GLIDE_started_during_FIRE").getAsBoolean();
            row.addProperty("parallel_actual_GLIDE38_clock",first||second);
            if(first)r.daybreakGlideThenFire=true;if(second)r.daybreakFireThenGlide=true;
        }
    }
    public static void frame(Minecraft mc){
        if(!enabled()||current.ready<0||mc.getOverlay()!=null||mc.screen!=null||mc.level==null)return;
        if(solarPhysics(current))return;
        long frame=GuardianPoseSockets.frame();if(frame==lastFrame)return;lastFrame=frame;
        NativeSolarSixFxClientObserver.frame();
        if(NativeSolarRiftFeedback.matches(current.spec)){var key=NativeSolarRiftFeedback.frameCaptureKey();if(key!=null){var evidence=NativeSolarRiftFeedback.photoEvidence();int before=SHOTS.size();capture(mc,key);if(SHOTS.size()>before){SHOTS.get(SHOTS.size()-1).getAsJsonObject().add("actual_Rift_source",evidence);NativeSolarRiftFeedback.photoCaptured();}}return;}
        if(NativeSolarPersistentFeedback.matches(current.spec)){var key=NativeSolarPersistentFeedback.frameCaptureKey();if(key!=null)capture(mc,key);return;}
        if(TitanMaulMode2Feedback.matches(current.spec)){TitanMaulMode2Feedback.frame(mc);return;}
        if(current.spec.kind().equals("titan_barricade")){TitanBarricadeFeedback.frame(mc);return;}
        if(NativeSmallSkillAudioFeedback.matches(current.spec))return;
        if(NativeWarlockSuperClosureFeedback.matches(current.spec)){var key=NativeWarlockSuperClosureFeedback.frameCaptureKey();if(key!=null)capture(mc,key);return;}
        if(NativeWellAuxiliaryFeedback.matches(current.spec)){var key=NativeWellAuxiliaryFeedback.frameCaptureKey();if(key!=null)capture(mc,key);return;}
        if(TitanHoSFragmentAudioFeedback.matches(current.spec))return;
        if(nativeMotionPlan){NativeGoldenPoseSourceObserver.frame();NativeDaybreakMotionFeedback.frame(mc,current.spec);}
        if(hunterBladeTP(current))NativeBladeCompletionFeedback.frame(mc,hunterBladeSkinPhotoSamples(current,frame,GuardianActionClient.actionInstance(mc.player)));
        if(Set.of("daybreak_motion","warlock_glide","hunter_charge","titan_small").contains(current.spec.kind()))return;
        if(shoulderPlan)NativeShoulderFeedbackSegment.frame(mc,current.spec);
        if(current.spec.kind().equals("shoulder_camera"))return;
        if(warlockBody(current)){
            if(nextWarlockBody(current))try{warlockBodyFrame(mc,current,frame);}catch(Throwable error){bodyCoverage(current,"actual_frame_observer_failed: "+error);}
            else warlockBodyFrame(mc,current,frame);return;}
        try{sourceSubmissions(mc);}catch(Throwable error){current.fail("actual_native_prop_submission_observer_failed: "+error);}
        if(warlockAV(current)){warlockAVFrame(mc,current,frame);return;}
        if(maulGeometry(current)){observeMaulGeometryFrame(mc,current,frame);return;}
        if(maulHeavy(current)){observeMaulHeavyFrame(mc,current,frame);return;}
        if(maulCastMaterial(current)){observeMaulCastMaterialFrame(mc,current,frame);return;}
        if(daybreak(current)){daybreakCapture(mc,current,frame);return;}
        if(solarAim(current)){if(maulAim(current))maulAimCapture(mc,current,frame);return;}
        if(solarMovement(current))return;
        if(current.spec.kind().equals("hunter_solar")){hunterSolarFrame(mc,current);return;}
        var r=current;long age=mc.level.getGameTime()-r.ready;String key=null;
        if(r.contactCamera){
            contactFrames(mc,r,frame);return;
        }
        if(pendingCapture!=null){
            var camera=mc.gameRenderer.getMainCamera();
            if(frame>captureQueuedFrame&&mc.getCameraEntity()!=null&&mc.getCameraEntity().getId()==captureObserver
                &&camera.getEntity()==mc.getCameraEntity()){
                // A shader renderer still contains the previous camera's temporal
                // history on its first observer frame. Capture after that history
                // settles, while continuing to observe the actual world renderer.
                if(++captureWorldFrames>=12){capture(mc,pendingCapture);restoreCaptureCamera(mc);}
            }else if(frame-captureQueuedFrame>32){r.fail("actual_observer_camera_did_not_reach_world_render");restoreCaptureCamera(mc);}
            return;
        }
        if(r.spec.id().equals("old_sunshot_alias")&&age>=72&&(r.legacyScaleFrames>2||r.mountFrames>2))key="01-old-alias-sunshot-third-person";
        if(r.spec.id().equals("gun_4284533075")&&age>=96&&r.mountFrames>5)key="02-new-machine-gun-third-person";
        if(r.spec.id().equals("sword_1270948323")&&age>=50&&r.bodySamples>5)key="03-old-sword-walk-reference";
        if(r.spec.id().equals("bow_814876685")&&r.chargedFrames>2&&age<75)key="04-bow-full-draw-separated-hands";
        if(r.spec.id().equals("super_hos")&&r.groundSuperFrames>3&&r.roaming>=0&&mc.level.getGameTime()-r.roaming>=25&&mc.player.onGround())key="07-hos-ground-owned-motion";
        if(r.spec.id().equals("super_hos")&&r.airSuperFrames>3&&r.serverAir&&!mc.player.onGround())key="08-hos-air-owned-motion";
        if(r.spec.id().equals("super_maul")&&r.groundSuperFrames>3&&r.roaming>=0&&mc.level.getGameTime()-r.roaming>=25&&mc.player.onGround())key="05-maul-ground-source-wrists";
        if(r.spec.id().equals("super_maul")&&r.airSuperFrames>3&&r.serverAir&&!mc.player.onGround())key="06-maul-air-source-wrists";
        if(key!=null)queueCapture(mc,key,frame);
    }
    /** Called only by the test-only Camera.setup TAIL mixin, after the actual
     * NeoForge ComputeCameraAngles and vanilla third-person setup. */
    public static boolean contactCameraRequested(Camera camera,net.minecraft.world.entity.Entity entity,boolean detached){
        var mc=Minecraft.getInstance();var r=current;
        return enabled()&&r.ready>=0&&r.contactCamera&&(r.spec.kind().equals("super")||maulAim(r)||maulGeometry(r)||maulHeavy(r)||maulCastMaterial(r)||warlockAV(r)||daybreak(r)||hunterGoldenTP(r))&&detached&&!IrisShadowPass.active()
            &&mc.player!=null&&entity==mc.player&&mc.getCameraEntity()==mc.player&&camera==mc.gameRenderer.getMainCamera();
    }
    public static float requestedContactCameraYaw(){if(current.daybreakCameraOccluder!=null)return 180F;if(hunterGoldenTP(current))return Minecraft.getInstance().player.getYRot()-60F;return maulGeometry(current)?Minecraft.getInstance().player.getYRot()+60F:current.spec.id().equals("super_maul_air")?-55F:45F;}
    public static net.minecraft.world.phys.Vec3 daybreakOccludedObserver(net.minecraft.world.phys.Vec3 focus){
        var r=current;
        r.daybreakCameraOccluder=null;
        if(!r.spec.kind().equals("daybreak_ground")||r.daybreakStep!=1||r.daybreakTrial==null
                ||!NativeSolarSixFxClientObserver.daybreakFlareColourSeen(r.daybreakTrial.parent))return null;
        var mc=Minecraft.getInstance();
        // The existing projectile fixture builds a solid wall at z=24. Observe from empty
        // space on its far side, keeping the original player, mesh and depth test intact.
        var eye=new net.minecraft.world.phys.Vec3(focus.x,focus.y,26.5);
        if(!mc.level.isEmptyBlock(net.minecraft.core.BlockPos.containing(eye)))return null;
        var hit=mc.level.clip(new net.minecraft.world.level.ClipContext(eye,focus,
            net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,mc.player));
        if(hit.getType()!=net.minecraft.world.phys.HitResult.Type.BLOCK||hit.getBlockPos().getZ()!=24)return null;
        r.daybreakCameraOccluder=hit.getBlockPos();
        return eye;
    }
    static net.minecraft.core.BlockPos daybreakCameraOccluder(){return current==null?null:current.daybreakCameraOccluder;}
    public static float requestedContactCameraDistance(){
        var r=current;
        // W23 is seen up close at startup. W25 enters the same cast later, with
        // full source strength at 10..20. Follow its actual start before moving out.
        return r.spec.kind().equals("daybreak_ground")&&r.daybreakStep==1&&r.daybreakTrial!=null
            &&NativeSolarSixFxClientObserver.daybreakActivationFlareStarted(r.daybreakTrial.parent)?12F:4F;
    }
    private static void maulAimCapture(Minecraft mc,Run r,long frame){
        if(!r.contactCamera||r.contactCameraSetupFrame!=frame||++r.contactCameraFrames<12||!aimSharedSubmittedFrames(r).contains(frame))return;
        var snapshot=NativeGuardianSuperMotion.dynamicAimSnapshot(mc.player);double coordinate=aimNumber(snapshot,"pose_source_coordinate");
        if(Math.abs(coordinate)<.02)return;
        capture(mc,coordinate>0?"maul-sprint-original-layer-positive":"maul-sprint-original-layer-negative");
    }
    public static void contactCameraApplied(Camera camera,net.minecraft.world.phys.Vec3 focus,float distance){
        var r=current;var mc=Minecraft.getInstance();if(r==null||!r.contactCamera)return;
        if(mc.getCameraEntity()!=mc.player||camera.getEntity()!=mc.player){r.fail("render_contact_camera_changed_actual_local_player_control_owner");return;}
        r.contactCameraApplications++;r.contactCameraSetupFrame=GuardianPoseSockets.frame();
        r.contactCameraEye=camera.getPosition();r.contactCameraFocus=focus;r.contactCameraYaw=camera.getYRot();r.contactCameraPitch=camera.getXRot();r.contactCameraDistance=distance;
        if(Math.abs(net.minecraft.util.Mth.wrapDegrees(r.contactCameraYaw-requestedContactCameraYaw()))>.001F||Math.abs(r.contactCameraPitch)>.001F)
            r.fail("render_contact_camera_actual_final_angles_differ_from_requested_side_view");
        long tick=mc.level.getGameTime();
        if(r.contactCameraEvidence.size()<32&&r.lastContactCameraEvidenceTick!=tick&&(r.contactCameraEvidence.size()<6||tick%20==0)){
            r.lastContactCameraEvidenceTick=tick;var row=new JsonObject();row.addProperty("tick",tick);row.addProperty("camera_setup_frame",r.contactCameraSetupFrame);
            row.addProperty("minecraft_camera_entity",mc.getCameraEntity().getId());row.addProperty("actual_camera_entity",camera.getEntity().getId());row.addProperty("local_player_entity",mc.player.getId());
            row.addProperty("vanilla_local_player_camera_owner_condition",true);row.addProperty("actual_yaw",r.contactCameraYaw);row.addProperty("requested_yaw",requestedContactCameraYaw());
            row.addProperty("actual_pitch",r.contactCameraPitch);row.addProperty("actual_vanilla_collision_zoom",distance);row.addProperty("actual_third_person_detached",camera.isDetached());
            row.add("actual_eye",GSON.toJsonTree(r.contactCameraEye));row.add("actual_focus",GSON.toJsonTree(focus));r.contactCameraEvidence.add(row);
        }
    }
    private static void contactFrames(Minecraft mc,Run r,long frame){
        var server=GuardianMotionFeedbackFixture.snapshot();var camera=mc.gameRenderer.getMainCamera();
        if(server==null||server.index()!=r.index||camera.getEntity()!=mc.player||mc.getCameraEntity()!=mc.player||r.contactCameraSetupFrame!=frame)return;
        if(++r.contactCameraFrames<12)return;
        var draw=r.solarWrist;
        if(draw==null||draw.frame()!=frame||r.propFrame!=frame)return;
        int action=GuardianActionClient.actionKind(mc.player);
        float time=GuardianActionClient.actionTime(mc.player,mc.getTimer().getGameTimeDeltaPartialTick(false));
        int duration=switch(action){case 119,121->26;case 181->32;case 182->16;case 183->17;case 184->40;case 185->47;default->0;};
        if(duration>0){
            String prefix=r.spec.id()+"-action-"+action;
            // Two genuinely different rendered phases show sliding/releasing
            // hands. The image is the live world output, never a re-posed model.
            boolean cast=action==119||action==121||action==181;
            if(cast?time>=0&&time<duration*.25f:time>=duration*.35f&&time<duration*.65f)capture(mc,prefix+"-early");
            else if(time>=duration*.7f&&time<duration*.95f)capture(mc,prefix+"-late");
        }else if(r.roaming>=0&&mc.level.getGameTime()-r.roaming>=25&&draw.roaming()){
            if(mc.player.onGround())capture(mc,r.spec.id()+"-ground-grip");
            else if(r.serverAir)capture(mc,r.spec.id()+"-air-grip");
        }
    }
    private static void queueCapture(Minecraft mc,String key,long frame){
        for(var shot:SHOTS)if(shot.getAsJsonObject().get("name").getAsString().equals(key))return;
        if(captureCount>=captureLimit())return;var server=GuardianMotionFeedbackFixture.snapshot();
        if(server==null||server.index()!=current.index||server.cameraObserver()<0)return;
        var observer=mc.level.getEntity(server.cameraObserver());if(observer==null)return;
        capturePreviousCamera=mc.getCameraEntity();captureObserver=observer.getId();captureQueuedFrame=frame;captureWorldFrames=0;pendingCapture=key;
        mc.setCameraEntity(observer);
    }
    private static void restoreCaptureCamera(Minecraft mc){
        if(pendingCapture!=null)mc.setCameraEntity(capturePreviousCamera!=null&&!capturePreviousCamera.isRemoved()?capturePreviousCamera:mc.player);
        pendingCapture=null;captureObserver=-1;capturePreviousCamera=null;captureWorldFrames=0;
    }
    private static void capture(Minecraft mc,String key){
        // The six-FX observer owns its existing Hunter captures. These two
        // current Warlock cases request their bounded pictures here instead.
        if(NativeSolarSixFxClientObserver.enabled()
                &&(current==null||!NativeWarlockSuperClosureFeedback.matches(current.spec)
                    &&!NativeWellAuxiliaryFeedback.matches(current.spec)
                    &&!NativeSolarPersistentFeedback.matches(current.spec)
                    &&!NativeIcarusDashFeedback.matches(current.spec)
                    &&!NativeSolarRiftFeedback.matches(current.spec)))return;
        for(var entry:SHOTS)if(entry.getAsJsonObject().get("name").getAsString().equals(key))return;
        if(captureCount>=captureLimit())return;
        try{Path target=output.resolve(key+".png");var image=Screenshot.takeScreenshot(mc.getMainRenderTarget());
            try{current.screenshotWrites.add(java.util.concurrent.CompletableFuture.supplyAsync(()->{
                // NativeImage ownership transfers to the existing MC IO pool.
                // Only this worker writes/closes it; it mutates no Run/JSON collection.
                try(image){Files.createDirectories(target.getParent());image.writeToFile(target);return (Throwable)null;}
                catch(Exception error){return error;}
            },net.minecraft.Util.ioPool()));}
            catch(RuntimeException|Error error){image.close();throw error;}
            var row=new JsonObject();row.addProperty("name",key);row.addProperty("file",target.toString());row.addProperty("case",current.spec.id());
            row.addProperty("tick",mc.level.getGameTime());row.addProperty("actual_frame",GuardianPoseSockets.frame());row.addProperty("candidate_sha256",candidate);
            row.addProperty("visual_acceptance",false);SHOTS.add(row);captureCount++;
            var camera=mc.gameRenderer.getMainCamera();row.addProperty("actual_camera_entity",camera.getEntity()==null?-1:camera.getEntity().getId());
            row.addProperty("actual_camera_yaw",camera.getYRot());row.addProperty("actual_camera_pitch",camera.getXRot());row.add("actual_camera_eye",GSON.toJsonTree(camera.getPosition()));
            row.addProperty("actor_yaw",mc.player.getYRot());row.addProperty("camera_policy",current.contactCamera?"render_only_final_Camera_transform_local_player_control_owner_preserved":(current.spec.kind().equals("hunter_solar")||warlockBody(current)||NativeSolarPersistentFeedback.matches(current.spec))?"actual_local_player_first_or_third_person_camera":"real_server_observer_twelve_world_frames_then_restore_player");
            row.addProperty("minecraft_camera_entity",mc.getCameraEntity()==null?-1:mc.getCameraEntity().getId());row.addProperty("local_player_entity",mc.player.getId());
            if(current.contactCamera){row.addProperty("requested_camera_yaw",requestedContactCameraYaw());row.addProperty("actual_vanilla_collision_zoom",current.contactCameraDistance);
                row.add("actual_camera_focus",GSON.toJsonTree(current.contactCameraFocus));row.addProperty("camera_setup_frame",current.contactCameraSetupFrame);}
            row.addProperty("observer_world_frames",current.contactCamera?current.contactCameraFrames:captureWorldFrames);
            row.addProperty("actual_action",GuardianActionClient.actionKind(mc.player));
            row.addProperty("actual_action_time",GuardianActionClient.actionTime(mc.player,mc.getTimer().getGameTimeDeltaPartialTick(false)));
            var actualArms=new JsonArray();
            for(var arm:current.hunterArmCameraLatest.values())
                if(arm.get("actual_render_frame").getAsLong()==GuardianPoseSockets.frame())actualArms.add(arm.deepCopy());
            row.add("actual_Golden_arm_camera_probe_rows",actualArms);
            if(hunterGoldenFP(current)&&key.endsWith("-golden-first-person")){
                row.add("actual_Golden_FP_two_segment_skin_consumers",hunterFPTwoSegmentPhotoSamples(current,GuardianPoseSockets.frame()));
                var sleeves=new JsonArray();for(String role:List.of("left_sleeve_upper","left_sleeve_lower","right_sleeve_upper","right_sleeve_lower")){
                    var actual=current.hunterFPTwoSegmentLatest.get(role);if(actual!=null&&actual.get("actual_frame").getAsLong()==GuardianPoseSockets.frame()
                        &&actual.get("actual_parent").getAsLong()==current.hunterCast)sleeves.add(actual.deepCopy());}
                row.add("actual_Golden_FP_visible_two_segment_sleeve_consumers_optional",sleeves);
            }
            if(hunterGoldenTP(current)&&key.endsWith("-golden-third-person")){
                row.add("actual_Golden_TP_skin_consumers",hunterTPSkinPhotoSamples(current,GuardianPoseSockets.frame()));
                row.add("actual_Golden_TP_geometry_palms",hunterTPPartPhotoRows(current,current.hunterTPPalmLatest,GuardianPoseSockets.frame()));
                row.add("actual_Golden_TP_Gait_consumers",hunterTPPartPhotoRows(current,current.hunterTPGaitLatest,GuardianPoseSockets.frame()));
                row.addProperty("actual_Golden_TP_same_frame_geometry_palm_and_Gait",hunterTPGeometryAndGaitPhotoReady(current,GuardianPoseSockets.frame()));
            }
            if(warlockAV(current)&&current.avPhotoJoin!=null&&current.avPhotoJoin.has("actual_HDR_display_return"))row.add("actual_Warlock_HDR_display_return",current.avPhotoJoin.get("actual_HDR_display_return").deepCopy());
            if(warlockAV(current)&&songAV(current)&&current.avPhotoJoin!=null&&current.avPhotoJoin.has("actual_source_alpha_scene_draw")){
                row.add("actual_Warlock_source_alpha_scene_draw",current.avPhotoJoin.get("actual_source_alpha_scene_draw").deepCopy());
                row.addProperty("actual_Warlock_display_policy","SOURCE_ALPHA_DIRECT_SCENE");
            }
            if(current.spec.kind().equals("hunter_solar")&&current.spec.superHash()==375052471L){
                var actualBlade=new JsonArray();long identity=GuardianActionClient.actionInstance(mc.player);
                for(var draw:com.atlanticpho.destiny2mod.client.NativeBladeBarrageSalvoClient.diagnosticDraws())
                    if(draw.owner()==mc.player.getId()&&draw.identity()==identity&&draw.frame()==GuardianPoseSockets.frame()
                        &&draw.nativeSubmittedPasses()>0&&"80CEEFD7".equals(draw.sourceModel()))actualBlade.add(GSON.toJsonTree(draw));
                row.add("actual_Blade_TP_skin_consumers",hunterBladeSkinPhotoSamples(current,GuardianPoseSockets.frame(),identity));
                row.addProperty("actual_Blade_same_frame_held_draw_count",actualBlade.size());
                var phase=com.atlanticpho.destiny2mod.client.NativeBladeBarrageSalvoClient.phase(mc.player);row.add("actual_Blade_phase",GSON.toJsonTree(phase));
                row.addProperty("actual_Blade_native_draw_return_same_frame",actualBlade.size()>0);
                row.add("actual_Blade_native_held_draws",actualBlade);
                row.add("Blade_native_material_missing_inputs",GSON.toJsonTree(com.atlanticpho.destiny2mod.client.render.NativeBladeBarrageHeldSource.diagnosticMissingInputs()));
            }
            if(current.spec.kind().equals("hunter_solar")&&(key.endsWith("-golden-first-person")||key.endsWith("-golden-third-person"))){
                var actualGpu=hunterGpuPhotoSamples(current,mc.player.getId(),mc.options.getCameraType().isFirstPerson(),GuardianPoseSockets.frame());
                row.addProperty("actual_Golden_GPU_same_frame",actualGpu.size()==3);
                row.add("actual_Golden_GPU_raw_sample_ids",actualGpu);
            }
            if(warlockBody(current)&&current.wbLatestPose!=null&&current.wbLatestPose.get("actual_render_frame").getAsLong()==GuardianPoseSockets.frame())row.add("actual_Warlock_body_frame",current.wbLatestPose.deepCopy());
            if(current.solarWrist!=null){row.addProperty("actual_prop_binding",current.solarWrist.propBindingClip());row.addProperty("actual_prop_frame",current.solarWrist.frame());}
        }catch(Exception error){current.fail("bounded_screenshot_write_failed: "+error);}
    }
    private static double legRange(Run r){double value=0;for(int i=0;i<2;i++)if(Float.isFinite(r.legMin[i]))value=Math.max(value,r.legMax[i]-r.legMin[i]);return value;}
    private static boolean skinProbeInstalled(Run r){
        var required=r.spec.kind().equals("sword")?List.of("EmoteAnimation")
            :r.spec.kind().equals("super")?List.of("GuardianGaitAnimation","GuardianLocomotionAnimation")
            :r.spec.kind().equals("air")?List.of("EmoteAnimation","GuardianLocomotionAnimation")
            :List.of("GuardianGaitAnimation");
        return required.stream().allMatch(name->Boolean.TRUE.equals(SKIN_PROBE_HEALTH.get(name)));
    }
    private static void requireSkin(Run r,int ground,int air){
        if(!skinProbeInstalled(r))r.fail("validation_native_skin_observer_not_installed_TP_evidence_invalid");
        else if(r.groundSkinTicks.size()<ground||r.airSkinTicks.size()<air)r.fail("actual_native_skin_consumer_missing_with_healthy_test_observer");
    }
    private static boolean walkingPassed(Run r){
        return r.phaseCycles>=.05&&legRange(r)>=.03&&skinProbeInstalled(r)
            &&(praxic(r)?r.gaitSkinTicks.size()>=5:r.groundSkinTicks.size()>=5);
    }
    private static boolean swordEvidencePassed(String key,SwordEvidence e){
        int frames=key.equals("guard_enter")||key.equals("guard_exit")?1:2;
        return nativeMeshProbeInstalled&&e.requestedTick>=0&&!e.serverTicks.isEmpty()&&!e.clientTicks.isEmpty()
            &&e.skinTicks.size()>=frames&&e.mountTicks.size()>=frames&&e.propTicks.size()>=frames
            &&(!key.equals("ready")||Float.isFinite(e.minimumSourceTime)&&Float.isFinite(e.maximumSourceTime)&&e.maximumSourceTime-e.minimumSourceTime>.5f);
    }
    private static JsonObject swordEvidenceReceipt(Run r){
        var rows=new JsonObject();boolean passed=nativeSwordProbeInstalled&&nativeMeshProbeInstalled&&r.praxicDone&&r.praxicAwayAcknowledged&&r.praxicReadyAcknowledged;
        var notExecuted=new JsonArray();int executed=0;
        for(var entry:r.swordEvidence.entrySet()){
            var e=entry.getValue();var row=new JsonObject();boolean consumed=swordEvidencePassed(entry.getKey(),e);passed&=consumed;
            boolean requested=e.requestedTick>=0;if(requested)executed++;else notExecuted.add(entry.getKey());
            row.addProperty("execution_status",!requested?"not_executed":consumed?"passed":"failed");
            row.addProperty("request_sent",requested);row.addProperty("actual_request_tick",e.requestedTick);row.addProperty("request_kind",e.requestKind);
            if(!requested)row.addProperty("not_executed_reason","sequence_ended_before_this_action_input; no production failure inferred");
            row.addProperty("expected_original_clip",e.expectedClip);row.add("actual_server_accepted_ticks",GSON.toJsonTree(e.serverTicks));
            row.add("actual_client_accepted_ticks",GSON.toJsonTree(e.clientTicks));row.add("actual_source_skin_ticks",GSON.toJsonTree(e.skinTicks));
            row.add("actual_applied_held_root_ticks",GSON.toJsonTree(e.mountTicks));
            row.add("actual_owned_sword_complete_mesh_consumer_ticks",GSON.toJsonTree(e.propTicks));
            row.add("actual_drawWithShader_return_ticks",GSON.toJsonTree(e.gpuDrawTicks));
            row.add("actual_stream_vertex_submission_ticks",GSON.toJsonTree(e.streamTicks));
            row.add("actual_stream_same_consumer_endBatch_return_ticks",GSON.toJsonTree(e.streamFlushTicks));
            row.addProperty("actual_stream_submitted_vertices",e.streamVertices);row.addProperty("actual_stream_flushed_vertices",e.flushedStreamVertices);
            row.add("actual_mesh_routes",GSON.toJsonTree(e.meshRoutes));row.add("actual_mesh_consumer_frames",e.meshFrames);
            row.addProperty("mesh_submission_proof",!e.propTicks.isEmpty());row.addProperty("gpu_confirmed",!e.gpuDrawTicks.isEmpty());
            row.addProperty("all_mesh_evidence_ticks_gpu_confirmed",!e.propTicks.isEmpty()&&e.gpuDrawTicks.containsAll(e.propTicks));
            row.addProperty("mesh_proof_boundary","Applied owned heldRoot plus completed resident/legacy draw, or full owned mesh emit vertices and same BufferSource/RenderType endBatch return. Stream flush does not prove GPU execution under Iris.");
            row.add("actual_source_skin_bones",GSON.toJsonTree(e.skinBones));
            row.addProperty("actual_server_action_start_tick",e.acceptedStart);row.addProperty("actual_server_duration_seconds",e.acceptedDuration);
            if(Float.isFinite(e.minimumSourceTime)&&Float.isFinite(e.maximumSourceTime)){
                row.addProperty("actual_compositor_source_time_min",e.minimumSourceTime);row.addProperty("actual_compositor_source_time_max",e.maximumSourceTime);}
            row.addProperty("logic_passed",consumed);row.addProperty("visual_acceptance",false);row.add("actual_consumer_frames",e.frames);rows.add(entry.getKey(),row);
        }
        var result=new JsonObject();result.addProperty("source_type_input","74DCD179");result.addProperty("original_walk_observation_ticks",80);
        result.addProperty("walking_logic_passed_independently",walkingPassed(r));result.addProperty("readonly_sword_observer_installed",nativeSwordProbeInstalled);
        result.addProperty("readonly_mesh_observers_installed",nativeMeshProbeInstalled);
        result.addProperty("executed_action_count",executed);result.add("not_executed_actions",notExecuted);
        result.add("actual_held_root_return_outcomes",GSON.toJsonTree(r.swordMountOutcomes));result.add("actual_held_root_returns",r.swordMountReturns);
        result.add("unattributed_or_unmounted_mesh_returns",r.unattributedMeshReturns);
        result.addProperty("empty_slot_server_and_client_acknowledged",r.praxicAwayAcknowledged);
        result.addProperty("redraw_server_identity_and_cooldown_acknowledged",r.praxicReadyAcknowledged);
        result.addProperty("sequence_ended",r.praxicDone);result.addProperty("completed",r.praxicDone&&r.praxicPhase==8);
        result.addProperty("terminal_phase",r.praxicPhase);result.addProperty("all_action_logic_passed",passed);result.add("actions",rows);
        result.addProperty("C13_audio_or_FX_covered",false);result.addProperty("third_person_putaway_covered",false);
        result.addProperty("native_scheduler_claim",false);result.addProperty("probe_called_pose_to_force_success",false);return result;
    }
    private static void requireDaybreakTrial(Run r,DaybreakTrial t,boolean naturalReady,boolean normalExit){
        if(t.parent<=0||t.initialInstance!=t.parent||t.initialDuration!=32)r.fail("daybreak_trial_"+t.ordinal+"_real_paid_initial_missing");
        if(t.initialUntil-t.paidStart!=320)r.fail("daybreak_trial_"+t.ordinal+"_original_paid320_lifetime_not_observed");
        if(naturalReady&&(!t.readyNatural||t.readyDuration!=12||!r.daybreakSharedInstances.contains(t.readyIdentity)))r.fail("daybreak_trial_"+t.ordinal+"_natural_READY261_actual_full_consumer_missing");
        if(!naturalReady&&t.readyIdentity>0)r.fail("daybreak_trial_"+t.ordinal+"_canceled_or_replaced_initial_started_late_READY");
        if(normalExit){
            if(t.cancel<0||t.clean<0||t.putIdentity<=0||t.putDuration!=4)r.fail("daybreak_trial_"+t.ordinal+"_normal_exit_cleanup_or_independent_PUT_AWAY262_missing");
            boolean natural=r.spec.kind().equals("daybreak_ground")&&t.ordinal==1;
            if(natural){
                if(t.interrupt>=0)r.fail("daybreak_trial_1_natural262_was_interrupted_by_fixture_input");
                long deadline=t.putStart+t.putDuration;
                boolean ownStop=t.naturalStopIdentity==t.putIdentity&&t.naturalStopStart==t.putStart
                    &&t.naturalStopPublished>=deadline&&t.naturalStopReceived>=0
                    &&(t.actionAfterStop!=262||t.identityAfterStop!=t.putIdentity);
                boolean retiredOnDelivery=t.actionBeforeStop==262&&t.identityBeforeStop==t.putIdentity
                    &&t.naturalActionEndTick==t.naturalStopReceived&&t.naturalClientRetired>=t.naturalStopReceived;
                boolean localClockExpired=t.putActionEndSourceTick>=t.clientPutDuration
                    &&t.naturalStopReceived>=t.naturalActionEndTick;
                if(t.clientPutIdentity!=t.putIdentity||t.naturalServerRetired<deadline
                    ||t.naturalActionEndIdentity!=t.putIdentity||!ownStop||!(retiredOnDelivery||localClockExpired))
                    r.fail("daybreak_trial_1_natural262_original_deadline_exit_not_proven");
                if(!daybreakOriginalPutAwayObserved(r,t))r.fail("daybreak_trial_1_natural262_original_material_skin_armor_consumer_not_observed");
            }else{
                t.interruptionCoverage=t.inputWindowMissed||t.interrupt<0?"not_covered_input_window_missed"
                    :!t.clientRetiredBeforeDeadline?"not_covered_client_pre_deadline"
                    :!t.serverRetiredBeforeDeadline?"not_covered_server_pre_deadline":"passed_actual_client_and_server_pre_deadline";
                if(t.inputWindowMissed||t.interrupt<0)r.fail("daybreak_trial_"+t.ordinal+"_weapon_"+t.interruptKind+"_input_not_executed_in_actual262_window");
                if(!t.gunProof)r.fail("daybreak_trial_"+t.ordinal+"_original_weapon_"+t.interruptKind+"_queue_result_not_observed");
                if(!t.clientRetiredBeforeDeadline)r.fail("daybreak_trial_"+t.ordinal+"_client262_pre_deadline_interruption_not_proven");
                if(!t.serverRetiredBeforeDeadline)r.fail("daybreak_trial_"+t.ordinal+"_server262_pre_deadline_interruption_not_proven");
                // Ground trial2 has only the immediate-input target. Its
                // separate trial1 must prove the original sword consumption.
                if(!(r.spec.kind().equals("daybreak_ground")&&t.ordinal==2)&&!r.daybreakSharedInstances.contains(t.putIdentity))
                    r.fail("daybreak_trial_"+t.ordinal+"_PUT_AWAY_full_skin_armor_sword_consumer_missing");
            }
        }
    }
    private static void requireDaybreak(Run r,Minecraft mc,long now){
        int expected=switch(r.spec.kind()){case "daybreak_ground"->2;case "daybreak_interrupts"->4;case "daybreak_hard"->3;default->1;};
        if(r.daybreakTrials.size()!=expected)r.fail("daybreak_actual_distinct_paid_trial_count_"+r.daybreakTrials.size()+"_expected_"+expected);
        if(!r.daybreakDone)r.fail("daybreak_hard_deadline_incomplete_"+r.daybreakPhase+"_step_"+r.daybreakStep+"_cycle_"+r.daybreakCycle);
        Set<Long> parents=new HashSet<>(),putaways=new HashSet<>();
        for(var t:r.daybreakTrials){
            if(t.parent>0&&!parents.add(t.parent))r.fail("daybreak_independent_paid_parent_reused");
            if(t.putIdentity>0&&!putaways.add(t.putIdentity))r.fail("daybreak_independent_PUT_AWAY_identity_reused");
            boolean normal=!r.spec.kind().equals("daybreak_hard");
            boolean ready=!r.spec.kind().equals("daybreak_interrupts")&&!r.spec.kind().equals("daybreak_hard")
                ||r.spec.kind().equals("daybreak_interrupts")&&t.ordinal==2||r.spec.kind().equals("daybreak_hard")&&t.ordinal>1;
            if(r.spec.kind().equals("daybreak_ground")&&t.ordinal==2)ready=false;
            requireDaybreakTrial(r,t,ready,normal);
            int expectedInitial=r.spec.kind().equals("daybreak_air")?98:87;
            if(t.initialAction!=expectedInitial)r.fail("daybreak_trial_"+t.ordinal+"_actual_ground87_or_air98_branch_missing");
            if(r.spec.kind().equals("daybreak_hard")){
                if(t.hardInput<0||t.clean<0||t.putIdentity!=0)r.fail("daybreak_actual_hard_lifecycle_not_clean_"+t.purpose);
                if(t.ordinal==3&&!t.respawned)r.fail("daybreak_actual_death_and_normal_respawn_cleanup_not_observed");
            }
            if(r.spec.kind().equals("daybreak_interrupts")){
                if(t.ordinal!=2&&!t.earlyCancel)r.fail("daybreak_paid_release_before_initial_end_normal_cancel_missing_"+t.ordinal);
            }
            if(r.spec.kind().equals("daybreak_ground")&&t.ordinal==2&&!t.earlyCancel)
                r.fail("daybreak_trial_2_independent_paid_early_cancel_not_observed");
        }
        if(r.spec.kind().equals("daybreak_ground")&&!r.daybreakTrials.isEmpty()){
            var t=r.daybreakTrials.getFirst();
            if(!r.daybreakGroundFire||!r.daybreakGlideThenFire||!r.daybreakFireThenGlide)r.fail("daybreak_actual_ground_and_both_GLIDE38_FIRE260_orders_missing");
            if(t.fires.size()!=3||!t.releases.equals(t.fires)||t.projectiles.size()!=3)r.fail("daybreak_three_paid_FIRE260_single_release_or_actual_projectile_counts_wrong");
            if(t.until!=t.initialUntil-3*14)r.fail("daybreak_FIRE260_original_MC_cost_not_once_per_actual_action");
            if(r.daybreakShared.getOrDefault(NativeDaybreakActions.FIRE,Set.of()).size()+r.daybreakShared.getOrDefault(NativeDaybreakActions.FIRE_FOLLOWUP,Set.of()).size()<3)r.fail("daybreak_FIRE260_full_same_frame_skin_armor_sword_missing");
        }
        if(!r.daybreakDone){mc.player.connection.sendCommand("d2motionfeedback cleanup");input("daybreak_deadline_cleanup_without_acceptance",now);}
    }
    private static JsonObject daybreakReceipt(Run r){
        var row=new JsonObject();row.addProperty("maximum_ticks",r.spec.ticks());row.addProperty("actual_paid_cast_count",r.daybreakTrials.stream().filter(t->t.parent>0).count());
        row.addProperty("driver_completed",r.daybreakDone);row.addProperty("final_driver_phase",r.daybreakPhase);row.addProperty("driver_step",r.daybreakStep);row.addProperty("driver_cycle",r.daybreakCycle);
        row.add("actual_trials",GSON.toJsonTree(r.daybreakTrials));row.add("actual_server_snapshots",r.daybreakSnapshots);row.add("actual_completed_skin_armor_sword_consumers",r.daybreakRender);
        row.add("same_frame_shared_render_frames_by_action",GSON.toJsonTree(r.daybreakShared));row.add("actual_shared_action_identities",GSON.toJsonTree(r.daybreakSharedInstances));
        row.addProperty("actual_GLIDE_then_FIRE_clock_preserved",r.daybreakGlideThenFire);row.addProperty("actual_FIRE_then_GLIDE_concurrency",r.daybreakFireThenGlide);
        row.addProperty("maximum_actual_armor_skin_rotation_error",r.daybreakArmorError);row.addProperty("ready_under12_execution","not_executed_unreachable_current_profile");
        row.addProperty("ready_under12_boundary","Static eligibility guard only: release8, initial32 and paid320 make remaining<12 unreachable through these legitimate inputs; initial replacement clears WAITING immediately. No until/start field was written.");
        row.addProperty("ordinary_skill_replaces_READY_execution","not_executed_unreachable_current_input_policy");
        row.addProperty("ordinary_skill_replaces_READY_boundary","AbilityRequest slot0 is CLASS; ordinary native skill requests are rejected during SUPER_ACTIVE/READY. The auto-reload trial uses legal normal slot3 cancellation of actual READY, then its original empty-feed gun queue. Production policy was not changed.");
        row.addProperty("FIRE_release_origin","observed_server_projectile_and_parent_phase");
        row.addProperty("pose_renderer_or_gameplay_success_sampled_or_written_by_observer",false);row.addProperty("weapon_queue_cleared_or_operator_called_by_case",false);
        row.addProperty("262_interruption_clock_domains","Actual client motion start/duration and client world tick are evaluated separately from persistent actual server stage transitions and server world tick; local early retirement never supplies missing server proof.");
        if(r.spec.kind().equals("daybreak_ground"))row.addProperty("262_separate_targets","Trial1 leaves the original262 untouched for natural expiry and actual source-model/material skin/armor consumption; trial2 uses a new real paid parent and sends ordinary shoot immediately on actual262 plus same-parent metadata, without waiting for a render or another server snapshot. Missing strict pre-deadline proof remains not_covered and a failure.");
        row.addProperty("driver_progression_boundary","Real stage cleared in both domains plus original gun queue completion advances the next trial. Missing strict pre-deadline proof remains a final failure; a completely missed input window is explicitly not_executed and does not block later trials.");
        row.addProperty("visual_acceptance",false);return row;
    }
    private static void finishScreenshotWrites(Run r){
        // Join only at the completed case/cleanup boundary, never between its
        // two live Blade phases. All failure/collection writes stay on render.
        for(var write:r.screenshotWrites){
            Throwable error;
            try{error=write.join();}catch(java.util.concurrent.CompletionException failure){error=failure.getCause();}
            if(error!=null)r.fail("bounded_screenshot_write_failed: "+error);
        }
        r.screenshotWrites.clear();
    }
    private static void finish(Minecraft mc,long now){
        var r=current;finishScreenshotWrites(r);keys(mc,false,false,false,false,false);
        for(String failure:NativeSolarSixFxClientObserver.finish(r.spec.id()))r.fail(failure);
        if(praxic(r)){
            if(!nativeSwordProbeInstalled)r.fail("validation_praxic_source_mount_or_ready_observer_not_installed_evidence_invalid");
            if(!nativeMeshProbeInstalled)r.fail("validation_praxic_mesh_observers_not_installed_evidence_invalid");
            if(!r.praxicDone)r.fail("praxic_300_tick_real_sequence_deadline_incomplete_phase_"+r.praxicPhase);
            if(r.praxicPhase>=7&&!r.praxicDone&&!mc.player.getMainHandItem().isEmpty())swordInput(mc,SourceSwordPackets.GUARD_OFF,now);
            if(!r.praxicAwayAcknowledged||!r.praxicReadyAcknowledged)r.fail("praxic_real_redraw_slot_or_server_cooldown_ack_missing");
            for(var entry:r.swordEvidence.entrySet())if(entry.getValue().requestedTick>=0&&!swordEvidencePassed(entry.getKey(),entry.getValue()))
                r.fail("praxic_"+entry.getKey()+"_original_action_real_acceptance_skin_or_mesh_missing");
        }
        if(maulCastMaterial(r)){
            requireMaulCastMaterial(r);mc.player.connection.sendCommand("d2motionfeedback cleanup");r.maulCastCleanupRequested=true;
        }
        if(warlockAV(r)){requireWarlockAV(r);mc.player.connection.sendCommand("d2motionfeedback cleanup");r.avCleanupRequested=true;}
        if(daybreak(r))requireDaybreak(r,mc,now);
        if(warlockBody(r))requireWarlockBody(r);
        if(nextWarlockBody(r))mc.player.connection.sendCommand("d2motionfeedback cleanup");
        switch(r.spec.kind()){
            case "maul_heavy"->{
                if(!r.paid||r.geometryCast<=0||r.geometryHeavyAccepted<0||r.geometryHeavyServerDuration!=47||r.geometryHeavyDone<0)r.fail("maul_heavy_one_real_paid_ground185_complete47ticks_missing");
                if(r.geometryTFFrames<2||!r.geometryHeldMaterials.containsAll(Set.of("80C3B38E","80C3B38B")))r.fail("maul_heavy_actual_nonempty_E_B_source_material_TF_missing");
                if(!r.maulHeavyContact||!r.maulHeavyRaster)r.fail("maul_heavy_actual_feedback_and_original_raster_impact_not_executed");
                if(!r.maulHeavyCpuDrawFrames.keySet().containsAll(Set.of("80D918A3","80D918A6")))r.fail("maul_heavy_actual_current_CPU_A3_A6_successful_draw_data_coverage_missing");
                if(r.maulHeavyCpuImpactJoin==null||SHOTS.asList().stream().noneMatch(v->v.getAsJsonObject().get("case").getAsString().equals(r.spec.id())
                    &&v.getAsJsonObject().get("actual_frame").getAsLong()==r.maulHeavyCpuImpactJoin.get("actual_pose_frame").getAsLong()))r.fail("maul_heavy_actual_CPU_data_joined_impact_material_image_coverage_missing");
                if(r.cancelRequest<0||r.geometryRelease<0||!r.maulHeavyRetired||r.maulHeavyTailClean<2)r.fail("maul_heavy_normal_exit_source_tail_retirement_not_executed");
                if(r.geometryRelease<0)mc.player.connection.sendCommand("d2motionfeedback cleanup");
            }
            case "hunter_solar"->{
                if(NativeSolarSixFxClientObserver.enabled()&&r.spec.superHash()!=375052471L)hunterGoldenMotionEvidence(r);
                if(!r.paid||r.superRequest<0)r.fail("hunter_actual_paid_super_not_observed");
                if(r.hunterActionFrames<3)r.fail("hunter_actual_source_action_frames_missing");
                if(r.spec.id().endsWith("_air")&&!r.hunterAirSeen)r.fail("hunter_actual_airborne_cast_not_observed");
                if(r.spec.superHash()!=375052471L&&(r.roaming<0||r.hunterShotRequests<2))r.fail("hunter_actual_golden_roaming_and_shot_input_missing");
                if(r.spec.superHash()!=375052471L&&(r.hunterFPDraws<2||r.hunterTPDraws<2))r.fail("hunter_actual_golden_FP_TP_source_draw_missing");
                if(r.spec.superHash()==375052469L&&!r.hunterFpTail)r.fail("hunter_actual_deadshot_independent_FP16_tail_draw_missing");
                if(NativeSolarSixFxClientObserver.enabled()&&r.spec.superHash()!=375052471L
                    &&(r.sixGoldenCrouchFireFrames==0||!nativeMotionPlan&&r.sixGoldenMovingFireFrames==0))r.fail("hunter_actual_golden_crouch_and_moving_fire_not_observed");
                if(!r.hunterOwnedAudioCast||r.hunterAudioParent<=0)r.fail("hunter_actual_exact_owner_parent_audio_dispatch_missing");
                if(r.spec.superHash()==375052471L){
                    if(r.hunterBladeEvents<1)r.fail("hunter_actual_Blade_owned_source_audio_event_dispatch_missing");
                }else if(r.hunterAudioParent!=r.hunterCast||r.hunterActivationEvents<1||r.hunterHoldEvents<1
                        ||r.hunterShotEvents<2||r.hunterExitEvents<1)r.fail("hunter_actual_Golden_owned_activation_hold_shot_exit_audio_dispatch_missing");
                if(!r.realHit)r.fail("hunter_actual_server_target_damage_missing");
                if(r.spec.superHash()==375052471L&&(!r.hunterBladeFirstDraw||!r.hunterBladeFinal))r.fail("hunter_blade_two_actual_salvos_or_between_salvo_prop_draw_missing");
                if(r.recovered<0)r.fail("hunter_actual_normal_cleanup_missing");
                if(r.restoredAimSamples<1||r.restoredSprintSamples<1)r.fail("hunter_actual_same_gun_ADS_or_sprint_recovery_missing");
                if(!NativeSolarSixFxClientObserver.enabled()){
                    if(hunterGoldenTP(r))requireHunterTP(r);
                    if(hunterGoldenFP(r))requireHunterFPTwoSegment(r);
                    if(hunterBladeTP(r))requireHunterBladeTP(r);
                }
                if(r.spec.superHash()==375052469L){
                    if(r.hunterShotRequests!=6||r.hunterInitialSuperAmmo!=6||r.hunterLastSuperAmmo!=0||r.hunterActualGoldenShots.size()!=6)
                        r.fail("hunter_Deadshot_six_actual187_instances_and_server_ammo6_to0_missing");
                    // This motion batch gives the short original188 exit its
                    // TP window. Keep the actual final FP tail diagnostic;
                    // the first accepted shot still requires its FP recoil.
                    if(!nativeMotionPlan&&!r.hunterFinalFpTail)r.fail("hunter_Deadshot_actual_zero_ammo_final_FP12_to16_tail_missing");
                    if(!r.hunterNaturalAmmoExit||r.cancelRequest>=0)r.fail("hunter_Deadshot_actual_ammo_depletion_natural_cleanup_missing");
                }
            }
            case "maul_geometry"->{
                if(!r.paid||r.geometryCast<=0||r.geometryRoam<0)r.fail("maul_geometry_real_paid_cast_missing");
                if(!r.geometryInitialBurst||!r.geometryPaused||!r.geometryLongFrame||r.geometryLongGpuFrames<1)r.fail("maul_geometry_actual_GPU_birth_and_single_real_long_frame_path_not_observed");
                if(r.geometryIdle<4||r.geometryMoving<4)r.fail("maul_geometry_actual_stationary_or_moving_input_window_missing");
                if(!r.geometryServerActions.containsAll(Set.of(184,185))||!r.geometryClientActions.containsAll(Set.of(184,185))||r.geometryLightDone<0||r.geometryHeavyDone<0)r.fail("maul_geometry_one_complete_real_light_and_heavy_action_missing");
                if(r.geometryGpuFrames<1||r.geometryPrepareFrames<1||r.geometryTFFrames<3||r.geometryActualEdges.isEmpty()||r.geometryMaximumDispatchDt<=0)r.fail("maul_geometry_actual_GPU_prepare_and_final_clip_witness_missing");
                if(!r.geometryHeldMaterials.containsAll(Set.of("80C3B38E","80C3B38B"))||!r.geometryHeldActions.containsAll(Set.of(0,184,185)))r.fail("maul_geometry_actual_idle_and_attack_held_material_draw_witness_missing");
                if(r.geometryActualEdges.keySet().stream().noneMatch(r.geometryNativeBounds::containsKey))r.fail("maul_geometry_same_frame_actual_quad_and_native_prepared_bound_pair_missing");
                if(r.geometryRelease<0){r.fail("maul_geometry_normal_exit_missing");mc.player.connection.sendCommand("d2motionfeedback cleanup");}
            }
            case "solar_movement"->{
                if(r.moveBaselineIdle<2||r.moveBaselineWalkN<5||r.moveBaselineSprintN<5||!r.moveBaselineJumpSeen||r.moveBaselineJump<=.1)
                    r.fail("solar_movement_actual_ordinary_walk_sprint_jump_baseline_missing");
                if(r.moveFirstCast<=0||r.moveSecondCast<=0||r.moveFirstCast==r.moveSecondCast||r.moveFirstGrant<10||r.moveSecondGrant<20||r.moveClientGrant<10)
                    r.fail("solar_movement_two_paid_nonstacked_server_and_client_grants_missing");
                if(r.moveActiveWalkN<5||r.moveActiveSprintN<5
                    ||mean(r.moveActiveWalk,r.moveActiveWalkN)<=mean(r.moveBaselineWalk,r.moveBaselineWalkN)*1.15
                    ||mean(r.moveActiveSprint,r.moveActiveSprintN)<=mean(r.moveBaselineSprint,r.moveBaselineSprintN)*1.15)
                    r.fail("solar_movement_actual_ground_walk_or_sprint_not_enhanced");
                if(!r.moveActiveJumpSeen||(r.moveActiveJump<=r.moveBaselineJump+.04&&r.moveActiveJumpHeight<=r.moveBaselineJumpHeight+.1))
                    r.fail("solar_movement_actual_ground_jump_not_enhanced_before_lift");
                if(r.moveLiftIdentity<=0||r.moveLiftPositive<2||r.moveLiftHorizontal<2||!r.moveFlightClockStable)
                    r.fail("solar_movement_actual_positive_strafe_lift_or_original_Flight_clock_missing");
                if(r.cancelRequest<0||r.moveFirstExit<0||r.moveCancelClean<3||r.moveNaturalExit<0||r.moveSecondExpectedEnd<0||r.moveNaturalClean<3)
                    r.fail("solar_movement_normal_cancel_or_natural_expiry_cleanup_missing");
                if(r.moveNaturalExit<0){mc.player.connection.sendCommand("d2motionfeedback cleanup");input("movement_deadline_cleanup_without_acceptance",now);}
            }
            case "solar_aim"->{
                if(!r.aimFirstPaid||!r.aimSecondPaid||r.aimFirstCast<=0||r.aimSecondCast<=0||r.aimFirstCast==r.aimSecondCast)
                    r.fail("solar_aim_two_distinct_real_paid_casts_missing");
                if(r.aimBaselineSamples<2||!maulAim(r)&&r.aimBaselineAds<2)r.fail("solar_aim_same_gun_initial_control_baseline_missing");
                if(r.aimServerSprint.size()<5||r.aimSprintTravel<=.3)r.fail("solar_aim_actual_server_sprint_travel_missing");
                if(r.aimPositiveYawChanges<2||r.aimNegativeYawChanges<2)
                    r.fail("solar_aim_actual_signed_player_turn_input_missing");
                if(r.aimPositiveCoordinates<2||r.aimNegativeCoordinates<2||r.aimPositivePoses.size()<2||r.aimNegativePoses.size()<2)
                    r.fail("solar_aim_actual_signed_filtered_coordinate_coverage_missing");
                if(r.aimFilterChecks<2&&r.aimDecayChecks<2||!Double.isFinite(r.aimFilterError)||r.aimFilterError>2e-5)
                    r.fail("solar_aim_original_1_61_filter_formula_not_observed");
                if(r.aimStoppedInputs<2||r.aimStoppedMaximum<=1e-4||r.aimStoppedMinimum>=r.aimStoppedMaximum*.4)
                    r.fail("solar_aim_real_turn_stop_filter_recovery_missing");
                if(Math.abs(r.aimExitFilter)<=.002||!r.aimStaleHistoryRejected||!r.aimHistoryReset)
                    r.fail("solar_aim_nonzero_old_history_exit_or_new_cast_reset_missing");
                var shared=aimSharedSubmittedFrames(r);var positive=new TreeSet<>(r.aimPositivePoses);positive.retainAll(shared);
                var negative=new TreeSet<>(r.aimNegativePoses);negative.retainAll(shared);
                if(shared.size()<3||!aimSharedSubmittedCasts(r).containsAll(List.of(r.aimFirstCast,r.aimSecondCast))||positive.size()<2||negative.size()<2)
                    r.fail("solar_aim_same_frame_actual_skin_and_prop_completed_source_consumer_missing");
                if(r.aimArmorPoses.size()<3||r.aimArmorError>1e-5)r.fail("solar_aim_actual_chest_armor_did_not_consume_skin_pose");
                if(!skinProbeInstalled(r))r.fail("solar_aim_actual_skin_observer_not_installed");
                if(r.aimFirstCancel<0||r.aimFirstRelease<0||r.aimSecondCancel<0||r.aimFinalRelease<0)
                    r.fail("solar_aim_normal_server_client_exit_cleanup_missing");
                if(r.aimRestoredModifiers<2||!maulAim(r)&&r.aimRestoredAds<2||r.aimRestoredSprint<3||r.aimRestoredTravel<=.1)
                    r.fail("solar_aim_same_gun_final_control_recovery_missing");
                if(maulAim(r)&&SHOTS.asList().stream().filter(v->v.getAsJsonObject().get("case").getAsString().equals(r.spec.id())).count()!=2)
                    r.fail("maul_new_original_sprint_layer_two_signed_render_captures_missing");
                if(r.aimFinalRelease<0){mc.player.connection.sendCommand("d2motionfeedback cleanup");input("solar_aim_deadline_cleanup_requested_without_acceptance",now);}
            }
            case "solar_physics"->{
                if(!r.paid||r.physicsIdentity<=0)r.fail("physics_real_paid_initial_action_identity_missing");
                if(r.physicsCaptureMatches<2)r.fail("physics_server_client_actual_capture_pair_missing");
                if(physicsAir(r)){
                    if(r.physicsFlight<=0||!r.secondJump||!r.serverAir)r.fail("physics_actual_prior_accepted_lift_missing");
                    if(r.physicsServerSteps<3||r.physicsClientSteps<1||r.physicsWrites<1)r.fail("physics_actual_server_velocity_write_or_local_prediction_missing");
                    if(!Double.isFinite(r.physicsFormulaError)||r.physicsFormulaError>1e-6)r.fail("physics_real_step_differs_from_own_source_formula");
                    if(physicsCancel(r)?!r.physicsCancelled:!r.physicsNatural&&!r.physicsLanded)
                        r.fail(physicsCancel(r)?"physics_real_active_command_cancel_not_observed":"physics_natural_duration_or_real_landing_end_not_observed");
                }else if(!r.physicsGround||!r.physicsClientGround||r.physicsServerSteps!=0||r.physicsClientSteps!=0)
                    r.fail("physics_source_zero_duration_ground_branch_not_observed");
                if(r.cancelRequest<0||r.recovered<0)r.fail("physics_normal_cancel_lifecycle_server_client_cleanup_missing");
                if(r.restoredModifierSamples<2||r.restoredAimSamples<2||r.restoredSprintSamples<3||r.restoredSprintTravel<=.1)
                    r.fail("physics_retained_gun_modifier_ADS_or_real_movement_recovery_missing");
            }
            case "fp_reference"->{if(r.sprintSamples<5||r.fpRange<1e-4)r.fail("old_alias_actual_FP_sprint_motion_missing");if(r.legacyScaleFrames<2&&r.mountFrames<2)r.fail("old_alias_actual_TP_display_consumer_missing");}
            case "gun"->{if(r.sprintSamples<5||r.fpRange<1e-4)r.fail("actual_FP_sprint_loop_channels_did_not_move");
                if(!r.fpActions.contains("sprint_loop"))r.fail("no_actual_native_sprint_loop_consumer");
                if(r.nativeGroundFrames<5||r.mountFrames<2)r.fail("actual_TP_ground_or_owned_mount_consumer_missing");requireSkin(r,5,0);}
            case "sword"->{if(!walkingPassed(r))r.fail("actual_sword_walking_phase_or_native_leg_motion_missing");requireSkin(r,5,0);}
            case "mc"->{if(r.nativeGroundFrames<5||legRange(r)<.03)r.fail("actual_MC_item_native_body_or_walk_missing");requireSkin(r,5,0);if(r.spec.offhand()&&!r.usedOffhand)r.fail("real_offhand_shield_interaction_missing");}
            case "bow"->{if(r.bowFrames<5||r.chargedFrames<2||r.nockFrames<2||r.bowObjectStates.size()<2)r.fail("actual_bow_draw_or_nock_object_consumers_missing");
                if(r.bowControlSamples<10||r.bowControlError>1e-5)r.fail("actual_bow_internal_parts_differ_from_real_source_object_controls");
                requireSkin(r,5,0);
                if(r.gripSamples<3||r.gripError>.065||r.supportError>.065)r.fail("actual_bow_left_support_or_right_draw_contact_failed");
                if(!r.realHit||r.ammoSpent<1)r.fail("real_bow_release_hit_and_paid_ammo_not_confirmed");}
            case "air"->{if(!r.secondJump||!r.serverAir||r.nativeAirFrames<2)r.fail("real_accepted_air_jump_did_not_reach_native_TP_body");requireSkin(r,0,2);}
            case "solar_audio"->{
                if(maulSustainNatural(r)){
                    if(!r.paid||r.geometryCast<=0||r.maulSustainStart<0||r.maulSustainLastHeld-r.maulSustainStart<200
                        ||r.maulSustainHeldSamples<2||!r.maulSustainLowRemaining||r.maulSustainExpectedEnd-r.maulSustainStart!=320
                        ||r.maulSustainNaturalEnd<0||r.cancelRequest>=0)
                        r.fail("maul_sustain_actual_10_second_HELD_320_tick_natural_END_missing");
                }else{
                    if(!r.paid||r.geometryCast<=0||r.cancelRequest<0)r.fail("source_audio_actual_paid_cast_or_normal_cancel_missing");
                    Set<Integer> expected=r.spec.superHash()==2747500760L?Set.of(184,185,182,183):Set.of(181);
                    if(!r.actualSolarActions.containsAll(expected))r.fail("source_audio_actual_accepted_attacks_missing_"+expected);
                    if(r.spec.superHash()==2747500760L)for(int action:List.of(183,185)){
                        int duration=com.atlanticpho.destiny2mod.ability.NativeSequenceAnimations.action(action).duration();
                        if(r.maulSingleClickIdentities.getOrDefault(action,0L)<=0||r.maulSlamLastBodyTick.getOrDefault(action,0f)<duration-4)
                            r.fail("maul_single_click_did_not_reach_body_tail_"+action);
                    }
                }
            }
            case "golden_camera"->{
                if(!r.paid||r.hunterCast<=0||r.goldenViewDeadline<0||!r.goldenStartupBody||!r.goldenReadyBody
                        ||!r.goldenPutAway||r.goldenViewEndSamples<12)
                    r.fail("golden_natural_camera_lifecycle_incomplete");
            }
            case "super"->{if(!r.paid||r.groundSuperFrames<3||r.airSuperFrames<3||!r.serverAir)r.fail("paid_super_ground_and_air_original_mesh_consumers_missing");
                if(r.contactCameraApplications<12||r.contactCameraFrames<12)r.fail("actual_render_only_side_camera_consumer_missing");
                if(r.spec.superHash()==2747500760L){
                    var expected=r.spec.id().equals("super_maul_air")?Set.of(182,183):Set.of(184,185);
                    if(!r.actualSolarActions.containsAll(expected))r.fail("complete_owned_Maul_attack_consumers_missing_"+expected);
                    if(!r.actualSolarActions.contains(119)&&!r.actualSolarActions.contains(121))r.fail("owned_Maul_activation_consumer_missing");
                }
                if(r.superGroundBodyFrames<3||r.superAirBodyFrames<2)r.fail("actual_Solar_super_native_ground_or_air_body_consumer_missing");requireSkin(r,3,2);
                if(r.groundWristSamples<3||r.airWristSamples<2)r.fail("actual_Solar_same_frame_skin_source_wrist_and_prop_evidence_missing");
                if(r.rightWristError>.005||r.leftWristError>.005)r.fail("actual_Solar_completed_source_wrist_pair_not_preserved");
                if(r.palmContractFrames<3||r.rightPalmError>.005||r.leftPalmError>.005)
                    r.fail("actual_Solar_completed_source_hand_pair_not_mapped_to_visible_MC_palms");
                if(r.gripError>.005||r.sourceMetricError>1e-6||r.sourceMatrixError>1e-4)r.fail("actual_Solar_locator_displacement_or_metric_not_applied_exactly_once");
                if(r.ordinaryModifierSamples<2||r.ordinaryAimSamples<2)r.fail("ordinary_gun_modifier_or_real_ADS_baseline_missing_before_super");
                if(r.superOwnershipSamples<5||r.superSprintSamples<3||r.superSprintTravel<=.1)r.fail("paid_super_actual_server_sprint_without_retained_gun_restrictions_missing");
                if(!r.superPrimaryRequested||!r.superSecondaryRequested||r.superInputSamples<2)r.fail("actual_super_primary_and_secondary_gun_ownership_observation_missing");
                if(r.cancelRequest<0||r.recovered<0)r.fail("normal_super_cancel_server_client_ownership_cleanup_missing");
                if(r.restoredModifierSamples<2||r.restoredAimSamples<2||r.restoredSprintSamples<3||r.restoredSprintTravel<=.1)
                    r.fail("ordinary_gun_modifier_ADS_or_sprint_not_observed_restored_after_super_cancel");}
        }
        if(Set.of("gun","fp_reference").contains(r.spec.kind())&&(r.serverSprintSamples<3||r.sprintServerEnd-r.sprintServerStart<1))r.fail("actual_server_sprint_travel_not_confirmed");
        if(r.spec.leftHanded()&&!r.renderedMainArms.contains("LEFT"))r.fail("left_dominant_player_never_reached_actual_renderer");
        if(r.spec.kind().equals("gun")&&(r.phaseDistance<1||r.phaseCycles<.05||legRange(r)<.03))r.fail("actual_gun_walking_distance_phase_or_legs_missing");
        var result=new JsonObject();result.addProperty("index",r.index);result.addProperty("id",r.spec.id());result.addProperty("item",r.spec.item());result.addProperty("kind",r.spec.kind());
        if(nativeMotionPlan&&Set.of("daybreak_motion","hunter_solar").contains(r.spec.kind())){var motion=r.spec.kind().equals("daybreak_motion")?NativeDaybreakMotionFeedback.finish(r.spec):NativeGoldenPoseSourceObserver.finish(r.spec.id());
            result.add("native_motion_source_comparison",motion);if(motion.has("failures"))for(var failure:motion.getAsJsonArray("failures"))r.fail(failure.getAsString());}
        if(r.spec.kind().equals("warlock_glide")){var glide=WarlockGlideFeedback.finish(r.spec);result.add("ordinary_warlock_glide",glide);
            for(var failure:glide.getAsJsonArray("failures"))r.fail(failure.getAsString());}
        if(TitanSmallAbilityFeedback.matches(r.spec)){var titan=TitanSmallAbilityFeedback.finish(r.spec);result.add("titan_small",titan);
            for(var failure:titan.getAsJsonArray("failures"))r.fail(failure.getAsString());}
        if(TitanBarricadeFeedback.matches(r.spec)){var barrier=TitanBarricadeFeedback.finish(r.spec);result.add("titan_barricade",barrier);
            for(var failure:barrier.getAsJsonArray("failures"))r.fail(failure.getAsString());}
        if(NativeWellAuxiliaryFeedback.matches(r.spec)){var well=NativeWellAuxiliaryFeedback.finish(r.spec);result.add("well_original_auxiliary",well);
            for(var failure:well.getAsJsonArray("failures"))r.fail(failure.getAsString());}
        if(TitanHoSFragmentAudioFeedback.matches(r.spec)){var audio=TitanHoSFragmentAudioFeedback.finish(r.spec);result.add("hos_fragment_original_audio",audio);
            for(var failure:audio.getAsJsonArray("failures"))r.fail(failure.getAsString());}
        if(TitanMaulMode2Feedback.matches(r.spec)){var fire=TitanMaulMode2Feedback.finish(r.spec);result.add("titan_maul_mode2_original_body_fire",fire);
            for(var failure:fire.getAsJsonArray("failures"))r.fail(failure.getAsString());}
        if(r.spec.superHash()==375052471L){var blade=NativeBladeCompletionFeedback.finish(r.spec.id());result.add("blade_complete_original_body",blade);
            for(var failure:blade.getAsJsonArray("failures"))r.fail(failure.getAsString());}
        if(NativeWarlockSuperClosureFeedback.matches(r.spec)){var closure=NativeWarlockSuperClosureFeedback.finish(r.spec);result.add(NativeWarlockSuperClosureFeedback.lateCarrier(r.spec)?"daybreak_released_carrier_lifecycle":"warlock_super_direction_closure",closure);
            for(var failure:closure.getAsJsonArray("failures"))r.fail(failure.getAsString());}
        if(NativeSolarRiftFeedback.matches(r.spec)){var rift=NativeSolarRiftFeedback.finish(r.spec);result.add("solar_Rift_actual_paid_field",rift);for(var failure:rift.getAsJsonArray("failures"))r.fail(failure.getAsString());}
        if(NativeIcarusDashFeedback.matches(r.spec)){var dash=NativeIcarusDashFeedback.finish(r.spec);result.add("Icarus_MC_core_actual_lifecycle",dash);
            for(var failure:dash.getAsJsonArray("failures"))r.fail(failure.getAsString());}
        if(NativeSolarPersistentFeedback.matches(r.spec)){var persistent=NativeSolarPersistentFeedback.finish(r.spec);result.add("solar_persistent_source_lifecycle",persistent);
            for(var failure:persistent.getAsJsonArray("failures"))r.fail(failure.getAsString());}
        if(NativeSmallSkillAudioFeedback.matches(r.spec)){var audio=NativeSmallSkillAudioFeedback.finish(r.spec);result.add("small_skill_source_audio",audio);
            for(var failure:audio.getAsJsonArray("failures"))r.fail(failure.getAsString());}
        if(r.spec.kind().equals("hunter_charge")){var charge=HunterGamblerChargeFeedback.finish();result.add("hunter_gambler_charge",charge);
            for(var failure:charge.getAsJsonArray("failures"))r.fail(failure.getAsString());}
        if(shoulderPlan){var shoulder=NativeShoulderFeedbackSegment.finish(r.spec);result.add("shoulder_camera_and_reticle",shoulder);
            for(var failure:shoulder.getAsJsonArray("failures"))r.fail(failure.getAsString());}
        result.addProperty("elapsed_game_ticks",now-r.began);result.addProperty("actual_FP_sprint_samples",r.sprintSamples);result.addProperty("actual_FP_channel_range",r.fpRange);
        if(Set.of("gun","fp_reference").contains(r.spec.kind()))result.addProperty("FP_sprint_logic_passed",r.sprintSamples>=5&&r.fpRange>=1e-4
            &&r.serverSprintSamples>=3&&r.sprintServerEnd-r.sprintServerStart>=1
            &&(r.spec.kind().equals("fp_reference")||r.fpActions.contains("sprint_loop"))
            &&r.failures.stream().noneMatch(s->s.contains("nonfinite_actual_FP")));
        result.addProperty("actual_server_sprint_samples",r.serverSprintSamples);result.addProperty("actual_server_sprint_travel_blocks",Math.max(0,r.sprintServerEnd-r.sprintServerStart));
        result.add("actual_FP_actions",GSON.toJsonTree(r.fpActions));result.addProperty("actual_player_render_ticks",r.bodySamples);
        result.addProperty("actual_native_ground_consumer_ticks",r.nativeGroundFrames);result.addProperty("actual_native_air_consumer_ticks",r.nativeAirFrames);
        result.addProperty("actual_native_ground_skin_consumer_ticks",r.groundSkinTicks.size());result.addProperty("actual_native_air_skin_consumer_ticks",r.airSkinTicks.size());
        result.addProperty("native_skin_observer_installed",skinProbeInstalled(r));result.addProperty("native_skin_evidence_valid",skinProbeInstalled(r));
        result.add("actual_native_skin_bones",GSON.toJsonTree(r.sourceSkinBones));result.add("actual_native_skin_consumers",r.skinConsumers);
        result.addProperty("actual_native_cycle_advances",r.phaseCycles);result.addProperty("actual_cycle_distance_blocks",r.phaseDistance);
        if(r.spec.kind().equals("sword"))result.addProperty("walking_logic_passed",walkingPassed(r));
        if(praxic(r))result.add("praxic_actual_source_actions",swordEvidenceReceipt(r));
        result.addProperty("actual_cycles_per_block",r.phaseDistance>0?r.phaseCycles/r.phaseDistance:0);result.addProperty("actual_leg_rotation_range_radians",legRange(r));
        result.addProperty("actual_owned_mount_draws",r.mountFrames);result.addProperty("actual_mount_matrix_scale",r.modelScale);
        result.addProperty("actual_effective_model_units_per_world_block",r.effectiveModelUnits);
        result.addProperty("actual_legacy_generic_scale_frames",r.legacyScaleFrames);result.add("actual_legacy_declared_display_scale",GSON.toJsonTree(r.legacyDisplayScale));
        result.add("actual_IGun_ids",GSON.toJsonTree(r.actualGunIds));result.addProperty("observed_TP_render_path",r.mountFrames>0?"owned_mount":r.legacyScaleFrames>0?"generic_display":"not_observed");
        result.addProperty("actual_bow_object_frames",r.bowFrames);result.addProperty("actual_bow_full_draw_frames",r.chargedFrames);result.addProperty("actual_bow_nock_frames",r.nockFrames);
        result.addProperty("actual_bow_applied_object_states",r.bowObjectStates.size());
        result.addProperty("actual_bow_source_object_control_samples",r.bowControlSamples);result.addProperty("maximum_actual_bow_source_object_control_error",r.bowControlError);
        result.add("actual_rendered_main_arms",GSON.toJsonTree(r.renderedMainArms));
        result.addProperty("actual_bow_max_charge",r.maximumCharge);result.addProperty("actual_hit_server_target",r.realHit);result.addProperty("actual_ammo_spent",r.ammoSpent);
        result.addProperty("actual_super_paid",r.paid);result.addProperty("actual_super_ground_mesh_frames",r.groundSuperFrames);result.addProperty("actual_super_air_mesh_frames",r.airSuperFrames);
        if(r.spec.kind().equals("hunter_solar")&&r.spec.superHash()==375052469L){
            var paidShots=new JsonObject();paidShots.addProperty("actual_requests",r.hunterShotRequests);
            paidShots.addProperty("actual_initial_server_ammo",r.hunterInitialSuperAmmo);paidShots.addProperty("actual_last_server_ammo",r.hunterLastSuperAmmo);
            paidShots.add("actual_187_instances",GSON.toJsonTree(r.hunterActualGoldenShots));paidShots.add("actual_server_ammo_changes",r.hunterActualGoldenAmmo);
            paidShots.addProperty("actual_final_shot_identity",r.hunterFinalShotIdentity);paidShots.addProperty("actual_final_shot_server_start",r.hunterFinalShotStart);
            paidShots.addProperty("actual_final_FP12_to16_tail",r.hunterFinalFpTail);paidShots.addProperty("actual_natural_ammo_exit",r.hunterNaturalAmmoExit);
            paidShots.addProperty("manual_cancel_request_tick",r.cancelRequest);paidShots.addProperty("observer_wrote_ammo_or_cast",false);
            result.add("Deadshot_actual_six_shots_and_final_tail",paidShots);
        }
        if(warlockAV(r))result.add("warlock_shared_three_AV_actual_consumers",warlockAVReceipt(r));
        if(songAV(r)){
            var song=NativeSongFxLifecycleFeedback.finish(r.spec.id());result.add("song_30359_actual_lifecycle",song);
            if(song.has("failures"))for(var failure:song.getAsJsonArray("failures"))r.fail(failure.getAsString());
        }
        if(daybreak(r))result.add("daybreak_equipment_actual_lifecycle",daybreakReceipt(r));
        if(maulCastMaterial(r))result.add("maul_cast119_work4_material_only",maulCastMaterialReceipt(r));
        if(r.spec.kind().equals("golden_camera")){
            var view=new JsonObject();view.addProperty("initial",String.valueOf(r.goldenViewOrigin));view.addProperty("after_natural_end",mc.options.getCameraType().name());
            view.addProperty("paid_cast",r.hunterCast);view.addProperty("unchanged_server_deadline",r.goldenViewDeadline);
            view.addProperty("put_away_188_seen",r.goldenPutAway);view.addProperty("unforced_post_exit_samples",r.goldenViewEndSamples);
            result.add("actual_golden_camera",view);
        }
        if(r.spec.id().equals("titan_maul_source_audio")){
            result.add("single_click_slam_identities",GSON.toJsonTree(r.maulSingleClickIdentities));
            result.add("single_click_last_body_ticks",GSON.toJsonTree(r.maulSlamLastBodyTick));
        }
        if(maulSustainNatural(r)){
            var sustain=new JsonObject();sustain.addProperty("paid_parent",r.geometryCast);sustain.addProperty("actual_release_budget_start",r.maulSustainStart);
            sustain.addProperty("actual_unchanged_countdown_END",r.maulSustainExpectedEnd);sustain.addProperty("last_actual_HELD_server_tick",r.maulSustainLastHeld);
            sustain.addProperty("actual_positive_remaining_samples",r.maulSustainHeldSamples);sustain.addProperty("actual_final_countdown_samples",r.maulSustainLowRemaining);
            sustain.addProperty("actual_natural_END_client_tick",r.maulSustainNaturalEnd);sustain.addProperty("manual_cancel_request",r.cancelRequest);
            sustain.addProperty("absolute_watchdog_ticks_including_prepare",440);sustain.addProperty("changed_budget_or_source_clock",false);
            sustain.addProperty("accepted_grip_movement_retested",false);sustain.addProperty("screenshots_requested",0);
            sustain.add("actual_countdown",r.maulSustainSnapshots);result.add("maul_sustain_actual_natural_lifecycle",sustain);
        }
        if(maulHeavy(r)){
            var heavy=new JsonObject();heavy.addProperty("maximum_ticks",r.spec.ticks());heavy.addProperty("actual_paid_cast",r.geometryCast);heavy.addProperty("actual_server_heavy_start",r.geometryHeavyServerStart);heavy.addProperty("actual_server_heavy_duration",r.geometryHeavyServerDuration);heavy.addProperty("actual_client_heavy_seen",r.geometryHeavyAccepted);heavy.addProperty("actual_server_deadline_and_client_end",r.geometryHeavyDone);
            heavy.add("actual_nonempty_TF_materials",GSON.toJsonTree(r.geometryHeldMaterials));heavy.add("actual_source_draw_summaries",r.geometryEvidence);heavy.add("actual_feedback_wave_and_impact_frame_submissions",r.maulHeavyImpact);heavy.add("actual_normal_exit_tail_snapshots",r.maulHeavyTail);
            heavy.add("actual_successful_CPU_draw_pose_frames_by_material",GSON.toJsonTree(r.maulHeavyCpuDrawFrames));heavy.add("actual_CPU_data_impact_image_join",r.maulHeavyCpuImpactJoin==null?JsonNull.INSTANCE:r.maulHeavyCpuImpactJoin);
            heavy.addProperty("actual_impact_window_execution",r.maulHeavyContact&&r.maulHeavyRaster?"executed":"not_executed");heavy.addProperty("source_tail_retired",r.maulHeavyRetired);heavy.addProperty("accepted_grip_aim_movement_light_or_longframe_retested",false);heavy.addProperty("visual_symptom_acceptance",false);result.add("maul_heavy_materials_exit_only",heavy);
        }
        if(maulGeometry(r)){
            var geometry=new JsonObject();geometry.addProperty("actual_paid_cast",r.geometryCast);geometry.addProperty("actual_paid_roaming_tick",r.geometryRoam);
            geometry.addProperty("initial_real_GPU_birth_readback_confirmed",r.geometryInitialBurst);geometry.addProperty("test_only_render_pause_count",r.geometryPaused?1:0);geometry.addProperty("test_only_requested_pause_ms",380);geometry.addProperty("actual_pause_wall_nanoseconds_not_performance",r.geometryPauseElapsedNanos);geometry.addProperty("pause_pose_frame",r.geometryPauseFrame);geometry.addProperty("pause_client_tick",r.geometryPauseTick);
            geometry.addProperty("stall_path_execution",!r.geometryInitialBurst?"not_executed_no_actual_GPU_birth_records":!r.geometryPaused?"not_executed":!r.geometryLongFrame?"not_executed_no_actual_frame_elapsed_at_least_one_third_second":"executed");geometry.addProperty("actual_post_pause_long_frame_observed",r.geometryLongFrame);geometry.addProperty("maximum_actual_render_dt_seconds",r.geometryMaximumFrameDt);geometry.addProperty("maximum_actual_update_dispatch_dt_seconds",r.geometryMaximumDispatchDt);geometry.addProperty("maximum_actual_integrated_elapsed_error_seconds",r.geometryIntegratedError);
            geometry.addProperty("actual_stationary_server_samples",r.geometryIdle);geometry.addProperty("actual_moving_server_samples",r.geometryMoving);geometry.addProperty("actual_ground_server_position_travel_blocks",r.geometryGroundPositionTravel);geometry.addProperty("actual_light_server_start",r.geometryLightServerStart);geometry.addProperty("actual_light_server_duration",r.geometryLightServerDuration);geometry.addProperty("actual_heavy_server_start",r.geometryHeavyServerStart);geometry.addProperty("actual_heavy_server_duration",r.geometryHeavyServerDuration);geometry.add("actual_server_actions",GSON.toJsonTree(r.geometryServerActions));geometry.add("actual_client_actions",GSON.toJsonTree(r.geometryClientActions));geometry.add("actual_TF_held_materials",GSON.toJsonTree(r.geometryHeldMaterials));geometry.add("actual_TF_held_source_actions",GSON.toJsonTree(r.geometryHeldActions));geometry.addProperty("actual_GPU_frames",r.geometryGpuFrames);geometry.addProperty("actual_prepare_frames",r.geometryPrepareFrames);geometry.addProperty("actual_post_pause_long_GPU_frames",r.geometryLongGpuFrames);geometry.addProperty("actual_TF_draws",r.geometryTFFrames);geometry.addProperty("actual_ribbon_record_frames",r.geometryRibbonFrames);geometry.addProperty("maximum_actual_source_quad_bound_overrun",r.geometryBoundOverrun);geometry.add("actual_diagnostic_joined_summaries",r.geometryEvidence);
            geometry.addProperty("native_tail_length_bound_source",1);geometry.addProperty("NDC_span_alone_used_as_failure",false);geometry.addProperty("source_shader_or_pose_replayed",false);geometry.addProperty("production_dt_or_particle_records_written_by_test",false);geometry.addProperty("accepted_grip_or_aim_retested",false);geometry.addProperty("visual_symptom_acceptance",false);geometry.addProperty("maximum_ticks",r.spec.ticks());geometry.addProperty("boundary","Actual one paid Maul: native cast effects, stationary/movement/turn, one real ground primary and secondary. Numeric stream/clip and native bounded streak checks are independent of the user's visual defect; two actual images require review. The one deliberate test-addon render pause is diagnostic load, never performance evidence.");result.add("maul_streak_source_geometry",geometry);
        }
        if(r.spec.kind().equals("super")){
            var mobility=new JsonObject();mobility.addProperty("ordinary_modifier_baseline_samples",r.ordinaryModifierSamples);
            mobility.addProperty("ordinary_real_ADS_baseline_samples",r.ordinaryAimSamples);mobility.add("ordinary_idle_gun_baseline",GSON.toJsonTree(r.ordinaryGunBaseline));
            mobility.addProperty("paid_server_client_gun_ownership_samples",r.superOwnershipSamples);
            mobility.addProperty("actual_roaming_server_sprint_samples",r.superSprintSamples);mobility.addProperty("actual_roaming_server_sprint_travel_blocks",r.superSprintTravel);
            mobility.addProperty("actual_primary_and_secondary_key_samples",r.superInputSamples);mobility.addProperty("normal_cancel_request_tick",r.cancelRequest);
            mobility.addProperty("normal_cancel_server_client_release_tick",r.recovered);
            mobility.addProperty("restored_idle_gun_modifiers_samples",r.restoredModifierSamples);mobility.addProperty("restored_real_gun_ADS_samples",r.restoredAimSamples);
            mobility.addProperty("restored_server_sprint_samples",r.restoredSprintSamples);mobility.addProperty("restored_server_sprint_travel_blocks",r.restoredSprintTravel);
            mobility.addProperty("actual_active_super_own_ground_profile_frames",r.superGroundBodyFrames);mobility.addProperty("actual_active_super_own_air_profile_frames",r.superAirBodyFrames);
            var camera=new JsonObject();camera.addProperty("policy","final_Camera_setup_transform_only_actual_local_player_camera_owner_preserved");
            camera.addProperty("setup_applications",r.contactCameraApplications);camera.addProperty("actual_world_frames",r.contactCameraFrames);camera.addProperty("expected_side_yaw",r.spec.id().equals("super_maul_air")?-55F:45F);
            camera.addProperty("last_actual_yaw",r.contactCameraYaw);camera.addProperty("last_actual_pitch",r.contactCameraPitch);camera.addProperty("last_vanilla_collision_zoom",r.contactCameraDistance);
            camera.add("last_actual_eye",GSON.toJsonTree(r.contactCameraEye));camera.add("last_actual_focus",GSON.toJsonTree(r.contactCameraFocus));camera.add("actual_setup_samples",r.contactCameraEvidence);
            camera.addProperty("isControlledCamera_overridden",false);camera.addProperty("physics_or_player_transform_overridden",false);mobility.add("render_only_contact_camera",camera);
            mobility.add("actual_active_super_profile_anchor_and_air_source_ids",GSON.toJsonTree(r.superSourceClips));mobility.add("actual_server_and_client_observations",r.mobilityFrames);
            mobility.add("Maul_ground_real_contact_barrier",r.maulGroundContactEvidence);
            mobility.addProperty("ground_clip_identity_scope","actual_consumer_profile_identity_and_standing_anchor; moving_cycle_individual_weights_not_observed");
            mobility.addProperty("probe_changed_attributes",false);mobility.addProperty("probe_forced_sprint_or_aim",false);
            mobility.addProperty("native_speed_jump_acceleration_enhancement_status","source_gap_not_verified_by_gun_ownership_adapter");
            mobility.addProperty("all_original_Solar_motion_inputs_bound",false);
            mobility.addProperty("motion_boundary","actual_own_profile_and_rendered_tracks_only; original exposed engine inputs 1:98/1:61/jump weight remain separate");
            mobility.addProperty("lifecycle_scope","real_AbilityRequestPacket_slot3_cancel_only; expiry_death_dimension_and_retained_gun_Song_Well_Ward_not_executed_in_this_case");
            result.add("actual_super_gun_movement_ownership",mobility);
            result.add("actual_owned_Solar_action_consumers",GSON.toJsonTree(r.actualSolarActions));
            result.addProperty("hand_model_visual_acceptance",false);
            result.addProperty("wrist_source_contract","v1_source_pixels16_MC_wrist8");
            result.addProperty("completed_MC_hand_contract","v2_source_pixels16_visible_hand_center9_with_actual_lateral_offset");
            result.addProperty("actual_completed_MC_palm_contract_frames",r.palmContractFrames);
            result.addProperty("maximum_actual_right_skin_palm_error_blocks",r.rightPalmError);
            result.addProperty("maximum_actual_left_source_palm_error_blocks",r.leftPalmError);
            result.addProperty("source_left_wrist_track","weapon.left_wrist_position");
            result.addProperty("actual_ground_source_wrist_samples",r.groundWristSamples);result.addProperty("actual_air_source_wrist_samples",r.airWristSamples);
            result.addProperty("maximum_actual_right_skin_wrist_error_blocks",r.rightWristError);
            result.addProperty("maximum_actual_left_source_wrist_error_blocks",r.leftWristError);
            result.addProperty("maximum_actual_ground_source_wrist_error_blocks",r.groundSupportError);
            result.addProperty("maximum_actual_air_source_wrist_error_blocks",r.airSupportError);
            result.addProperty("maximum_actual_locator_once_error_blocks",r.gripError);
            result.addProperty("maximum_actual_source_metric_error_blocks",r.sourceMetricError);
            result.addProperty("maximum_actual_source_prop_matrix_error",r.sourceMatrixError);
            result.addProperty("actual_model_contact_samples",r.solarModelContactSamples);
            result.addProperty("maximum_actual_model_grip_to_palm_distance_blocks",r.solarGripPalmDistance);
            result.addProperty("maximum_actual_model_support_to_palm_distance_blocks",r.solarSupportPalmDistance);
            result.addProperty("actual_model_contact_acceptance","observe authored model points against real palms; source hand slide/release and visual contact require separate review");
            result.addProperty("permanent_two_hand_lock_asserted",false);result.addProperty("probe_resampled_source_pose",false);
            result.addProperty("source_wrist_evidence_scope","same_render_frame_same_consumed_body_object_final_skin_wrists_and_actual_prop_matrix");
            result.add("actual_wrist_observation_routes",GSON.toJsonTree(r.wristObservationRoutes));
            if(r.worstSupportFrame!=null)result.add("worst_actual_source_wrist_frame",r.worstSupportFrame);
        }else{
            result.addProperty("actual_grip_samples",r.gripSamples);result.addProperty("actual_support_samples",r.supportSamples);
            result.addProperty("maximum_actual_grip_error_blocks",r.gripError);result.addProperty("maximum_actual_support_error_blocks",r.supportError);
            if(r.worstSupportFrame!=null)result.add("worst_actual_support_frame",r.worstSupportFrame);
        }
        if(solarAim(r)){
            var aim=new JsonObject();aim.addProperty("first_paid_cast",r.aimFirstCast);aim.addProperty("second_paid_cast",r.aimSecondCast);
            aim.addProperty("first_charge_paid",r.aimFirstPaid);aim.addProperty("second_charge_paid",r.aimSecondPaid);
            aim.addProperty("bank_row",aimBank(r));aim.addProperty("route_index",aimRoute(r));aim.addProperty("complete_source_grid_points",85);
            aim.addProperty("inventory_hash",r.spec.superHash());aim.addProperty("actual_complete_source_clip",aimClip(r));
            aim.addProperty("actual_server_sprint_ticks",r.aimServerSprint.size());aim.addProperty("actual_server_sprint_travel_blocks",r.aimSprintTravel);
            aim.addProperty("actual_positive_player_yaw_changes",r.aimPositiveYawChanges);aim.addProperty("actual_negative_player_yaw_changes",r.aimNegativeYawChanges);
            aim.addProperty("actual_positive_filtered_coordinate_input_updates",r.aimPositiveCoordinates);aim.addProperty("actual_negative_filtered_coordinate_input_updates",r.aimNegativeCoordinates);
            aim.addProperty("actual_positive_instantaneous_raw_pulses_observed",r.aimPositiveRawPulses);aim.addProperty("actual_negative_instantaneous_raw_pulses_observed",r.aimNegativeRawPulses);
            aim.addProperty("instantaneous_raw_pulse_sign_is_required_for_filtered_pose_coverage",false);
            aim.addProperty("actual_positive_filtered_pose_frames",r.aimPositivePoses.size());aim.addProperty("actual_negative_filtered_pose_frames",r.aimNegativePoses.size());
            aim.addProperty("consecutive_actual_filter_checks",r.aimFilterChecks);aim.addProperty("actual_zero_target_decay_checks",r.aimDecayChecks);
            aim.addProperty("maximum_filter_formula_error",r.aimFilterError);aim.addProperty("actual_stopped_input_samples",r.aimStoppedInputs);
            aim.addProperty("stopped_filter_maximum",r.aimStoppedMaximum);if(Double.isFinite(r.aimStoppedMinimum))aim.addProperty("stopped_filter_minimum",r.aimStoppedMinimum);
            aim.addProperty("filter_before_first_exit",r.aimExitFilter);aim.addProperty("old_history_input_updates",r.aimOldUpdates);
            aim.addProperty("stale_history_rejected_after_actual_exit",r.aimStaleHistoryRejected);aim.addProperty("new_paid_cast_history_reset",r.aimHistoryReset);
            aim.addProperty("second_cast_first_observed_input_updates",r.aimSecondFirstObservedUpdates);
            aim.addProperty("second_cast_counter_restart_observed",r.aimCounterRestartObserved);
            aim.addProperty("second_cast_initial_zero_observation",r.aimSecondFirstObservedUpdates==1?(r.aimInitialZeroObserved?"observed_zero":"observed_nonzero"):"not_observed");
            aim.addProperty("same_frame_actual_skin_prop_pose_frames",r.aimSamePoses.size());aim.add("actual_consumed_cast_ids",GSON.toJsonTree(r.aimConsumedCasts));
            aim.addProperty("same_frame_skin_armor_submitted_prop_frames",aimSharedSubmittedFrames(r).size());
            aim.add("same_frame_submitted_cast_ids",GSON.toJsonTree(aimSharedSubmittedCasts(r)));
            aim.add("actual_submitted_prop_frames",GSON.toJsonTree(r.aimSubmittedFrames));
            aim.addProperty("actual_chest_armor_pose_frames",r.aimArmorPoses.size());aim.addProperty("maximum_actual_armor_rotation_error",r.aimArmorError);
            aim.addProperty("first_normal_exit_request",r.aimFirstCancel);aim.addProperty("first_server_client_release",r.aimFirstRelease);
            aim.addProperty("second_charge_preparation",r.aimRecharge);aim.addProperty("second_normal_exit_request",r.aimSecondCancel);
            aim.addProperty("final_server_client_release",r.aimFinalRelease);aim.addProperty("restored_gun_modifier_samples",r.aimRestoredModifiers);
            aim.addProperty("restored_real_ADS_samples",r.aimRestoredAds);aim.addProperty("restored_real_sprint_samples",r.aimRestoredSprint);
            aim.addProperty("restored_real_sprint_travel_blocks",r.aimRestoredTravel);aim.addProperty("snapshots_advance_or_sample_pose",false);
            aim.addProperty("hand_grip_mesh_visual_acceptance",false);aim.addProperty("screenshots_requested",maulAim(r)?2:0);aim.addProperty("maximum_ticks",r.spec.ticks());
            for(var value:r.aimPoses){var row=value.getAsJsonObject();long frame=row.get("actual_render_frame").getAsLong();
                row.addProperty("actual_same_frame_prop_submitted",r.aimSubmittedFrames.contains(frame));
                row.addProperty("actual_same_frame_skin_armor_submitted_prop",aimSharedSubmittedFrames(r).contains(frame));}
            aim.add("actual_input_consumers",r.aimInputs);aim.add("actual_posed_source_consumers",r.aimPoses);aim.add("actual_server_lifecycle",r.aimLifecycle);
            result.add("solar_aim",aim);
        }
        if(r.spec.kind().equals("hunter_solar")){
            var hunter=new JsonObject();hunter.addProperty("inventory_hash",r.spec.superHash());
            hunter.addProperty("actual_source_action_frames",r.hunterActionFrames);hunter.addProperty("actual_shot_requests",r.hunterShotRequests);
            hunter.addProperty("actual_airborne_observed",r.hunterAirSeen);hunter.addProperty("actual_cleanup_tick",r.recovered);
            hunter.add("actual_presentation_states",r.hunterPresentationStates.deepCopy());
            hunter.add("actual_gpu_draw_samples",r.hunterGpuDrawSamples.deepCopy());
            hunter.addProperty("GPU_observer_calls_GL_from_fixture",false);
            hunter.addProperty("GPU_screenshot_same_frame_claim",SHOTS.asList().stream().map(JsonElement::getAsJsonObject)
                .anyMatch(shot->r.spec.id().equals(shot.get("case").getAsString())&&shot.has("actual_Golden_GPU_same_frame")&&shot.get("actual_Golden_GPU_same_frame").getAsBoolean()));
            hunter.addProperty("actual_golden_FP_draws",r.hunterFPDraws);hunter.addProperty("actual_golden_TP_draws",r.hunterTPDraws);hunter.addProperty("actual_golden_independent_FP16_tail",r.hunterFpTail);hunter.add("actual_source_draws",r.hunterSourceDraws.deepCopy());
            hunter.addProperty("actual_golden_crouch_fire_frames",r.sixGoldenCrouchFireFrames);hunter.addProperty("actual_golden_moving_fire_frames",r.sixGoldenMovingFireFrames);
            hunter.add("actual_golden_position_source_shot_joins",r.sixGoldenMotionJoins);
            if(r.sixGoldenSecondShotIdentity>0){hunter.addProperty("actual_posture_second187_identity",r.sixGoldenSecondShotIdentity);
                hunter.addProperty("actual_posture_second187_start",r.sixGoldenSecondShotStart);hunter.addProperty("actual_posture_second187_duration",r.sixGoldenSecondShotDuration);
                hunter.addProperty("posture_inputs_follow_actual_second187_bound_clock",true);}
            if(r.spec.superHash()!=375052471L)hunter.add("unbound_material_inputs",GSON.toJsonTree(com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenHeldSource.diagnosticMissingInputs()));
            hunter.addProperty("restored_real_gun_ADS_samples",r.restoredAimSamples);hunter.addProperty("restored_real_sprint_samples",r.restoredSprintSamples);
            hunter.addProperty("blade_actual_between_salvo_mesh_draw",r.hunterBladeFirstDraw);hunter.addProperty("blade_actual_final_salvo_retires_held",r.hunterBladeFinal);
            var audio=new JsonObject();audio.addProperty("scope","same player object and exact parent source-event callbacks only; not audible or native Wwise DSP acceptance");
            audio.addProperty("actual_exact_owner_cast_seen",r.hunterOwnedAudioCast);audio.addProperty("actual_parent_or_cast",r.hunterAudioParent);
            audio.addProperty("same_actual_roaming_parent",r.spec.superHash()==375052471L||r.hunterAudioParent==r.hunterCast);
            audio.addProperty("activation_events",r.hunterActivationEvents);audio.addProperty("hold_events",r.hunterHoldEvents);
            audio.addProperty("shot_events",r.hunterShotEvents);audio.addProperty("exit_events",r.hunterExitEvents);audio.addProperty("blade_source_events",r.hunterBladeEvents);
            audio.add("actual_source_event_records",r.hunterAudioStates.deepCopy());audio.addProperty("uses_global_counter_deltas",false);
            audio.addProperty("observer_advances_audio",false);audio.addProperty("audible_acceptance",false);
            hunter.add("actual_source_audio_event_dispatch",audio);
            if(hunterGoldenTP(r)){
                var tp=new JsonObject();tp.addProperty("scope","actual MC skin/sleeve two-segment continuous-lower helper, existing2air TP cases only");
                tp.addProperty("actual_TP_GPU_observation_requested",r.hunterTPGpuRequested);tp.addProperty("actual_TP_GPU_request_frame",r.hunterTPGpuRequestFrame);
                tp.addProperty("actual_track_RETURN_calls",r.hunterTPTrackReturns);tp.add("actual_successful_skin_draw_count_by_hand",GSON.toJsonTree(r.hunterTPSkinDrawCount));
                tp.addProperty("maximum_retained_samples_per_hand_including_sleeve",16);tp.add("actual_returned_consumers_bounded",r.hunterTPHandDrawRows);
                tp.add("actual_post_exit_State_reset",r.hunterTPResetRows);tp.add("actual_geometry_palm_RETURN_rows_max16",r.hunterTPPalmRows);
                tp.add("actual_Gait_ClipTransform_RETURN_rows_max32",r.hunterTPGaitRows);tp.addProperty("photo_only_extra_join_does_not_gate_GPU_request",true);
                tp.add("raw_coverage",GSON.toJsonTree(r.hunterTPCoverage));
                tp.addProperty("coverage_complete",r.hunterTPCoverage.isEmpty());tp.addProperty("coverage_gap_is_production_failure",false);
                tp.addProperty("outcome",r.hunterTPCoverage.isEmpty()?"LOGIC_OBSERVED_VISUAL_PENDING":"INCONCLUSIVE_COVERAGE");
                tp.addProperty("observer_called_pose_mesh_or_forced_return",false);tp.addProperty("visual_acceptance",false);hunter.add("actual_new_TP_closed_hands",tp);
            }
            if(hunterGoldenFP(r)){
                var fp=new JsonObject();fp.addProperty("scope","actual ordinary two-segment cached ModelPart.render normal RETURN; four base parts required, up to four visible sleeve parts optional");
                fp.add("actual_cached_ModelPart_RETURN_rows_max32",r.hunterFPTwoSegmentRows);fp.add("raw_coverage",GSON.toJsonTree(r.hunterFPTwoSegmentCoverage));
                fp.add("optional_sleeve_coverage",GSON.toJsonTree(r.hunterFPTwoSegmentOptionalCoverage));
                fp.addProperty("coverage_complete",r.hunterFPTwoSegmentCoverage.isEmpty());fp.addProperty("coverage_gap_is_production_failure",false);
                fp.addProperty("observer_called_render_compile_bake_or_geometry_getter",false);fp.addProperty("visual_acceptance",false);hunter.add("actual_new_FP_two_segment_skin",fp);
            }
            if(hunterBladeTP(r)){
                var tp=new JsonObject();tp.addProperty("scope","actual141 consumed MotionFrame and independent Blade track/render straight-return shared surface");
                tp.addProperty("actual_identity",r.hunterBladeObservedIdentity);tp.addProperty("actual_track_RETURN_calls",r.hunterBladeTPTrackReturns);
                tp.add("actual_surface_RETURN_rows_max32",r.hunterBladeTPRows);tp.add("actual_post_exit_State_reset",r.hunterBladeTPResetRows);
                tp.add("raw_coverage",GSON.toJsonTree(r.hunterBladeTPCoverage));tp.addProperty("coverage_complete",r.hunterBladeTPCoverage.isEmpty());
                tp.addProperty("coverage_gap_is_production_failure",false);tp.addProperty("observer_resampled_pose_or_advanced_renderer",false);
                tp.addProperty("host_surface_not_GPU_or_pixel_acceptance",true);hunter.add("actual_new_Blade_TP_lower_Hand_consumers",tp);
            }
            hunter.addProperty("visual_acceptance",false);result.add("hunter_solar",hunter);
        }
        if(solarMovement(r)){
            var movement=new JsonObject();movement.addProperty("scope","two_Solar_paid_persistent_MC_movement_adapter_no_grip_attack_or_ADS_retest");
            movement.addProperty("parameter_origin","MC_adapter");movement.addProperty("native_super_multiplier_recovered",false);
            movement.addProperty("inventory_hash",r.spec.superHash());movement.addProperty("first_paid_cast",r.moveFirstCast);
            movement.addProperty("second_paid_cast",r.moveSecondCast);movement.addProperty("first_paid_attribute_samples",r.moveFirstGrant);
            movement.addProperty("second_paid_attribute_samples",r.moveSecondGrant);movement.addProperty("actual_client_synced_grant_samples",r.moveClientGrant);
            movement.addProperty("ordinary_walk_samples",r.moveBaselineWalkN);movement.addProperty("ordinary_sprint_samples",r.moveBaselineSprintN);
            movement.addProperty("paid_walk_samples",r.moveActiveWalkN);movement.addProperty("paid_sprint_samples",r.moveActiveSprintN);
            movement.addProperty("ordinary_mean_walk_blocks_per_tick",mean(r.moveBaselineWalk,r.moveBaselineWalkN));
            movement.addProperty("ordinary_mean_sprint_blocks_per_tick",mean(r.moveBaselineSprint,r.moveBaselineSprintN));
            movement.addProperty("paid_mean_walk_blocks_per_tick",mean(r.moveActiveWalk,r.moveActiveWalkN));
            movement.addProperty("paid_mean_sprint_blocks_per_tick",mean(r.moveActiveSprint,r.moveActiveSprintN));
            movement.addProperty("ordinary_actual_client_jump_y_velocity",r.moveBaselineJump);movement.addProperty("paid_actual_client_jump_y_velocity_before_lift",r.moveActiveJump);
            movement.addProperty("ordinary_actual_server_jump_y_velocity",r.moveBaselineServerJump);movement.addProperty("paid_actual_server_jump_y_velocity_before_lift",r.moveActiveServerJump);
            movement.addProperty("ordinary_actual_server_jump_height_blocks",r.moveBaselineJumpHeight);movement.addProperty("paid_actual_server_jump_height_before_lift_blocks",r.moveActiveJumpHeight);
            movement.addProperty("accepted_lift_identity",r.moveLiftIdentity);movement.addProperty("actual_lift_start",r.moveLiftStart);
            movement.addProperty("actual_lift_duration",r.moveLiftDuration);movement.addProperty("original_Flight_clock_unchanged",r.moveFlightClockStable);
            movement.addProperty("actual_positive_lift_samples_above_ordinary_target",r.moveLiftPositive);
            movement.addProperty("actual_lift_horizontal_motion_samples_without_forward_key",r.moveLiftHorizontal);
            movement.addProperty("maximum_actual_server_lift_y_velocity",r.moveLiftMaximumY);movement.addProperty("maximum_actual_server_lift_horizontal_velocity",r.moveLiftMaximumHorizontal);
            movement.addProperty("normal_cancel_request_tick",r.cancelRequest);movement.addProperty("actual_cancel_cleanup_tick",r.moveFirstExit);
            movement.addProperty("cancel_restored_attributes_and_same_gun_samples",r.moveCancelClean);
            movement.addProperty("actual_natural_expiry_tick",r.moveNaturalExit);movement.addProperty("countdown_reached_own_final_ticks",r.moveNaturalLowRemaining);
            movement.addProperty("actual_server_remaining_countdown_end_tick",r.moveSecondExpectedEnd);
            movement.addProperty("natural_restored_attributes_and_same_gun_samples",r.moveNaturalClean);
            movement.addProperty("probe_called_movement_or_lift_step",false);movement.addProperty("probe_wrote_velocity_or_attributes",false);
            movement.addProperty("screenshots_requested",0);movement.addProperty("maximum_ticks",r.spec.ticks());
            movement.add("actual_movement_and_lifecycle_snapshots",r.moveFrames);result.add("solar_player_movement",movement);
        }
        if(solarPhysics(r)){
            var physics=new JsonObject();physics.addProperty("scope","physics_only_no_accepted_grip_or_reload_retest");
            physics.addProperty("inventory_hash",r.spec.superHash());physics.addProperty("paid_cast_identity",r.physicsIdentity);
            physics.addProperty("source_schema","8080639C");physics.addProperty("phase_policy","MC_CONFIRMED_PAID_INITIAL_ACTION_PHASE");
            physics.addProperty("expected_air_admission",physicsAir(r));physics.addProperty("server_zero_duration_branch",r.physicsGround);
            physics.addProperty("client_zero_duration_branch",r.physicsClientGround);physics.addProperty("server_steps",r.physicsServerSteps);
            physics.addProperty("client_prediction_steps",r.physicsClientSteps);physics.addProperty("actual_velocity_write_matches",r.physicsWrites);
            physics.addProperty("server_client_capture_pairs",r.physicsCaptureMatches);physics.addProperty("maximum_actual_step_formula_error",r.physicsFormulaError);
            physics.addProperty("source_duration_completed",r.physicsNatural);physics.addProperty("actual_landing_legally_terminated",r.physicsLanded);
            physics.addProperty("duration_coverage",!physicsAir(r)?"not_applicable_zero_duration":r.physicsNatural?"actual_source_duration_completed":r.physicsLanded?"not_executed_landed_before_duration":"early_cancel_case");
            physics.addProperty("early_active_command_cancelled",r.physicsCancelled);physics.addProperty("prior_Flight_identity",r.physicsFlight);
            physics.addProperty("prior_Flight_start",r.physicsFlightStart);physics.addProperty("prior_Flight_duration",r.physicsFlightDuration);
            physics.addProperty("prior_Flight_retired",r.physicsFlightRetired);physics.addProperty("normal_cancel_request_tick",r.cancelRequest);
            physics.addProperty("server_client_and_command_recovered_tick",r.recovered);physics.addProperty("restored_gun_modifier_samples",r.restoredModifierSamples);
            physics.addProperty("restored_real_ADS_samples",r.restoredAimSamples);physics.addProperty("restored_sprint_samples",r.restoredSprintSamples);
            physics.addProperty("restored_sprint_travel_blocks",r.restoredSprintTravel);physics.addProperty("native_persistent_boost_covered",false);
            physics.addProperty("probe_called_capture_or_step",false);physics.addProperty("probe_wrote_velocity_or_ground_flags",false);
            physics.addProperty("screenshots_requested",0);physics.add("actual_consumers",r.physicsFrames);result.add("solar_physics",physics);
        }
        result.add("actual_source_clips",GSON.toJsonTree(r.clips));result.add("failures",GSON.toJsonTree(r.failures));result.addProperty("logic_passed",r.failures.isEmpty());
        result.addProperty("visual_acceptance",false);result.addProperty("size_visual_acceptance",false);
        result.add("actual_input_requests",r.inputs);result.add("actual_server_snapshots",r.server);result.add("actual_rendered_frames",r.frames);result.add("actual_FP_rendered_frames",r.fpFrames);
        if(warlockBody(r)){
            var body=new JsonObject();body.add("expected",GSON.toJsonTree(GuardianMotionFeedbackFixture.bodyExpected(r.spec)));
            body.addProperty("actual_paid_identity",r.wbIdentity);body.addProperty("request_tick",r.wbRequest);body.addProperty("actual_start",r.wbStart);
            body.addProperty("natural_action_exit_tick",r.wbExit);body.addProperty("existing_slot3_cancel_tick",r.wbCancel);body.addProperty("scoped_handoff",r.wbHandoff);
            body.addProperty("air_request",r.wbRequestAir);body.addProperty("first_authority_observed_grounded",r.wbFirstAuthorityObservedGrounded);body.addProperty("acceptance_instant_grounded_sampled",false);body.addProperty("Song_ordinary_gun_coexists",r.wbSongGunCoexists);
            body.addProperty("actual_complete_skin_frames",r.wbFrames.size());body.addProperty("actual_final_iron_model_frames",r.wbArmorFrames.size());
            body.addProperty("maximum_actual_consumed_clock_error",r.wbClockError);body.addProperty("maximum_final_armor_rotation_error",r.wbArmorError);
            body.add("actual_server",r.wbServer);body.add("actual_skin_and_final_armor",r.wbRender);body.addProperty("same_frame_photo",r.wbPhoto);
            body.addProperty("rigid_armor_joint_call_observed",false);body.addProperty("item_draw_cancel_consumer_observed",false);
            body.addProperty("native_phase_recovered",false);body.addProperty("whole_super_lifecycle_tested",false);body.addProperty("visual_acceptance",false);
            if(nextWarlockBody(r)){
                body.addProperty("actual_request_slot",GuardianMotionFeedbackFixture.bodyExpected(r.spec).slot());
                body.addProperty("request_server_grounded",r.wbRequestServerGrounded);body.addProperty("request_client_grounded",r.wbRequestClientGrounded);
                body.addProperty("expected_parent_held_after_body",r.wbParentHeld);body.addProperty("Well_gun_field_coexistence",r.wbFieldGunCoexists);
                body.addProperty("Winter_actual_post_entry_staff_submission",r.wbPostEntryPropHeld);
                body.add("actual_body_phase_frames",r.wbPhases);body.add("actual_prop_submissions",r.wbProps);body.add("actual_lifecycle",r.wbLifecycle);
                body.add("coverage_gaps",GSON.toJsonTree(r.wbCoverage));body.addProperty("coverage_complete",r.wbCoverage.isEmpty());
                body.addProperty("coverage_gap_is_production_failure",false);
                body.addProperty("outcome",!r.wbCoverage.isEmpty()?"INCONCLUSIVE_COVERAGE":r.failures.isEmpty()?"LOGIC_OBSERVED_VISUAL_PENDING":"ACTUAL_MISMATCH");
                result.addProperty("logic_passed",r.failures.isEmpty()&&r.wbCoverage.isEmpty());
            }
            result.add("warlock_body",body);
        }
        CASES.add(result);COMPLETED.put(r.spec.id(),result);for(String reason:r.failures)FAILURES.add(r.spec.id()+": "+reason);
        selectionCursor++;persist();next(mc,now);
    }
    private static List<String> catalogIds(){return GuardianMotionFeedbackFixture.CASES.stream().map(GuardianMotionFeedbackFixture.Spec::id).toList();}
    private static double mean(double total,int count){return count>0?total/count:0;}
    private static JsonObject comparisonCase(String id){
        var actual=COMPLETED.get(id);if(actual!=null)return actual;
        var reference=NativeGuardianFeedbackBatchClientHarness.referencedCase("r4","motion",id);
        return reference!=null&&reference.has("logic_passed")&&reference.get("logic_passed").getAsBoolean()?reference:null;
    }
    private static void compare(){
        var baseline=comparisonCase("sword_1270948323");double rate=baseline==null?0:baseline.get("actual_cycles_per_block").getAsDouble();
        var sunshot=comparisonCase("old_sunshot");double unit=sunshot==null?0:sunshot.get("actual_effective_model_units_per_world_block").getAsDouble();
        for(var entry:COMPLETED.entrySet()){
            var row=entry.getValue();String kind=row.get("kind").getAsString();if(!kind.equals("gun")&&!kind.equals("sword"))continue;
            row.addProperty("old_sword_comparison_evidence",COMPLETED.containsKey("sword_1270948323")?"current_batch_actual_case":"pinned_historical_r4_case_not_reexecuted");
            row.addProperty("historical_comparison_is_current_candidate_verification",false);
            if(kind.equals("gun")){
                double actualUnit=row.get("actual_effective_model_units_per_world_block").getAsDouble();
                row.addProperty("canonical_Sunshot_actual_unit_reference",unit);row.addProperty("canonical_Sunshot_inventory_hash",2907129557L);
                row.addProperty("Sunshot_comparison_evidence",COMPLETED.containsKey("old_sunshot")?"current_batch_actual_case":"pinned_historical_r4_case_not_reexecuted");
                row.addProperty("actual_unit_ratio_to_canonical_Sunshot",unit>0?actualUnit/unit:0);
                if(unit<=0||actualUnit<=0||Math.abs(actualUnit/unit-1)>.01){String error=entry.getKey()+": actual posed source-model unit conversion differs from canonical Sunshot";FAILURES.add(error);row.getAsJsonArray("failures").add(error);row.addProperty("logic_passed",false);}
            }
            double actual=row.get("actual_cycles_per_block").getAsDouble();row.addProperty("old_sword_cycles_per_block",rate);
            row.addProperty("cycles_per_distance_ratio_to_old_sword",rate>0?actual/rate:0);
            // Original directions/archetypes retain different cadences. This
            // bounds the reported factor20 unit regression; visual comfort is
            // deliberately not accepted from a counter or an identical rate.
            if(rate<=0||actual<=0||actual/rate>3||actual/rate<.25){
                String error=entry.getKey()+": actual gait/source unit ratio outside reviewed old-sword comparison bounds";
                FAILURES.add(error);row.getAsJsonArray("failures").add(error);row.addProperty("logic_passed",false);
            }
        }
    }
    public static JsonObject receipt(){
        var r=new JsonObject();r.addProperty("schema",2);r.addProperty("frozen_candidate_sha256",candidate);
        r.addProperty("catalog_cases",GuardianMotionFeedbackFixture.CASES.size());r.addProperty("required_cases",selectedIndices.size());r.addProperty("completed_cases",CASES.size());
        r.add("selected_original_fixture_indices",GSON.toJsonTree(selectedIndices));
        var ledger=NativeGuardianFeedbackBatchClientHarness.selectionLedger("motion",catalogIds());
        for(var entry:ledger){var row=entry.getAsJsonObject();if(row.has("id")){
            var actual=COMPLETED.get(row.get("id").getAsString());if(actual!=null)row.addProperty("status",actual.get("logic_passed").getAsBoolean()?"passed":"failed");}}
        r.add("selection_ledger",ledger);
        r.addProperty("done",done);r.addProperty("all_logic_passed",done&&CASES.size()==selectedIndices.size()&&!failed());
        r.addProperty("native_scheduler_claim",false);r.addProperty("probe_calls_pose_to_force_success",false);r.addProperty("visual_acceptance",false);
        r.addProperty("praxic_original_actions_required",true);r.addProperty("praxic_native_sword_observer_installed",nativeSwordProbeInstalled);
        r.addProperty("praxic_native_mesh_observers_installed",nativeMeshProbeInstalled);
        r.add("native_skin_observer_class_health",GSON.toJsonTree(SKIN_PROBE_HEALTH));r.add("native_skin_observer_errors",GSON.toJsonTree(SKIN_PROBE_ERRORS));
        r.addProperty("screenshot_limit",captureLimit());r.add("screenshots",SHOTS.deepCopy());r.add("failures",GSON.toJsonTree(FAILURES));r.add("cases",CASES.deepCopy());
        r.add("catalog_goals",GSON.toJsonTree(List.of("#02 actual FP native sprint movement against old Sunshot", "#03 actual owned TP mount and Sunshot visual scale comparison",
            "#08 actual rendered walking phase/distance and leg range against old sword; no 20x clock", "#10 native empty/MC item body with real offhand interaction",
            "#11 real network bow charge/release-hit/nock; actual left support and right draw contacts", "#12 accepted second jump across five held-item contexts",
            "#13 paid HOS/Maul ground/air same-frame final skin wrists8, original completed wrist delta and locator displacement applied once to the actual prop",
            "#13 paid Solar super real forward+sprint, retained gun attribute/ADS/input ownership release and normal cancel recovery of the same gun; native physical enhancement remains a separate source gap",
            "#13 physics-only own639C: six real paid ground/air-natural/air-cancel cases, server/client captured targets and actual velocity steps, independent Flight clock, real landing/normal cancellation and same-gun control recovery; no accepted grip/reload retest or screenshots",
            "#13 HOS sprint aim only: two real paid casts, actual signed player.turn input and1:61 filter, same-frame completed skin/armor/prop consumers, stop recovery, new-cast history reset and same-gun normal exit; no grip/mesh acceptance or screenshots",
            "Praxic own74D ready, light1/2/3, three-light-chain heavy, guard enter/hold/exit; real packets, accepted server state and actual skin/mesh consumers; first80tick gait independently retained; C13 and putaway excluded")));
        var goals=new JsonArray();for(int index:selectedIndices){var spec=GuardianMotionFeedbackFixture.CASES.get(index);
            String targeted=switch(spec.id()){
                case "warlock_solar_rift_healing_lifecycle","warlock_solar_rift_empowering_lifecycle"->"Real selected WarlockSolar V/action159 and paid cooldown counter900 with real armor recovery; actual field DEPLOY300tick natural STOP, original successful ground/particle/light draw RETURN and actual healing or GunDamageSource1.2 consumption through radius entry/exit (15tick grant expiry), then real cooldown-zero secondV and normal element-change early STOP/quiet. No cooldown refill or native external actor modifier/condition-volume initialization claim";
                case "warlock_icarus_dash_core"->"Selected WarlockSolar aspect83039195: real registered dash key rejects unselected/ground/cooldown inputs; two server-confirmed MC_adapter instances with actual start/deadline/ready and horizontal travel, forward natural STOP at configured deadline with continuing gravity, real ready then left dash and early exact-instance InventoryScreen CANCEL; capture previous completed GUI after two actual frames, then normal element change after cancellation. No native Icarus clip/FX, Heat Rises, death/dimension or active-element-change claim";
                case "daybreak_ground_parallel_exit_shoot"->"Trial1: WARLOCK87/READY261, three FIRE260 and both GLIDE38 orders, natural2624 with actual source sword/skin/armor; trial2: new paid parent, normal early cancel, real short shoot immediately on accepted262 plus same-parent metadata; strict client/server pre-deadline proof stays required";
                case "daybreak_air_start_exit_ads"->"real jump to WARLOCK98 initial32, natural READY26112 and actual shared consumers; paid/busy/movement/attack clear before2624, interrupted by real ADS";
                case "daybreak_early_cancel_and_weapon_interrupts"->"four distinct paid casts/262 instances: paid early initial cancel, legal READY cancellation, manual reload, empty-feed auto reload and retained shot queue, real draw and swap; ordinary-skill replacement of READY is currently input-policy unreachable";
                case "daybreak_natural_expiry_charge"->"unchanged real320 paid deadline, no late READY; actual normal2624 interrupted by genuine bow charge/release/ammo cost";
                case "daybreak_hard_lifecycle_clear"->"three paid casts: loadout during WAITING, dimension during actual READY, death during FIRE and normal respawn; actual stage/paid/busy/movement/attack cleanup, no putaway";
                case "maul_cast119_work4_material_only"->"one normal full-charge grounded slot3 CAST119/26 paid parent; actual C3B374/scope0/work4/C3478A CPU9 current group with original C34785 post-draw receipt, one exact-frame material image and later original TF back-join; normal cancel/tail retirement within140total ticks including prepare; no grip/aim/light/heavy/longframe retest";
                case "maul_heavy_materials_exit_only"->"one paid cast and ground18547; actual same-attack A4/A7 CPU packed data with successful original A3/A6 draws and one same-frame data-joined impact image; retain original held TF/FEEDBACK/wave/raster and normal cancel/source tail retirement; no previous longframe/light/movement/aim/grip retest";
                case "titan_maul_sustain_natural"->"one normal paid cast held idle beyond10seconds; original mode1/2/0 and W44/W45 successful draw from at least3 real repeat handles, unchanged320tick natural END and original CPU tail/audio idle; no attack/cancel/grip/movement test or screenshots; absolute440tick watchdog including prepare";
                default->null;};
            if(targeted!=null){goals.add(spec.id()+": "+targeted);continue;}
            goals.add(spec.kind().equals("solar_movement")?spec.id()+": ordinary and paid real walk/sprint/jump, one accepted strafe lift, synced nonstacked MC movement grant, normal cancellation and a second cast's natural expiry with restoration; no ADS/attack/grip/reload retest":
                spec.id().equals("maul_native_sprint_aim")?spec.id()+": own1503/985 ADC2 completed original layer in real signed turn/stop inputs, same-frame skin/armor/submitted prop, distinct-cast reset and two rendered signed poses for visual review; no accepted grip/attacks or HOS85-point retest":spec.id()+": original selected catalog case; exact scope is the frozen batch plan");
        }r.add("goals",goals);
        return r;
    }
    public static boolean failed(){return !FAILURES.isEmpty();}
    private static void persist(){if(output==null)return;try{Files.createDirectories(output);Path pending=output.resolve("receipt.pending.json");Files.writeString(pending,GSON.toJson(receipt()));Files.move(pending,output.resolve("receipt.json"),StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
        catch(Exception error){throw new IllegalStateException("Motion receipt write failed",error);}}
    public static void cleanup(Minecraft mc){
        try {
            if(current!=null)finishScreenshotWrites(current);
            NativeSolarSixFxClientObserver.cleanup();
            NativeSmallSkillAudioFeedback.cleanup();
            NativeWellAuxiliaryFeedback.cleanup();TitanHoSFragmentAudioFeedback.cleanup();TitanMaulMode2Feedback.cleanup();
            NativeWarlockSuperClosureFeedback.cleanup();
            NativeIcarusDashFeedback.cleanup();
            NativeSolarRiftFeedback.cleanup();
        } finally {
            try {
                restoreCaptureCamera(mc);
                if(current!=null&&praxic(current)&&mc.player!=null&&mc.player.getInventory().selected==0){
                    String instance=com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(mc.player.getMainHandItem());
                    if(!instance.isEmpty()){
                        NetworkHandler.sendToServer(new SourceSwordPackets.Input(SourceSwordPackets.HEAVY_UP,0,instance));
                        NetworkHandler.sendToServer(new SourceSwordPackets.Input(SourceSwordPackets.GUARD_OFF,0,instance));
                    }
                }
                keys(mc,false,false,false,false,false);WeaponChargeInput.cancel();if(mc.player!=null){IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(false);mc.player.connection.sendCommand("d2motionfeedback cleanup");}
            } finally {
                releaseOwnedObservers(mc);
            }
        }
        persist();
    }

    /** Return only this segment's callbacks and camera, even if a child cleanup fails. */
    private static void releaseOwnedObservers(Minecraft mc){
        FeedbackWarlockAVSharedObserver.clear();
        if(com.atlanticpho.destiny2mod.client.render.NativeSolarLayerRuntime.eventRecordDrawProbe==ourWarlockAV)
            com.atlanticpho.destiny2mod.client.render.NativeSolarLayerRuntime.eventRecordDrawProbe=priorWarlockAV;
        if(com.atlanticpho.destiny2mod.client.render.NativeGoldenGunAudioClient.sourceEventProbe==ourHunterGoldenAudio)
            com.atlanticpho.destiny2mod.client.render.NativeGoldenGunAudioClient.sourceEventProbe=priorHunterGoldenAudio;
        if(com.atlanticpho.destiny2mod.client.render.NativeBladeBarrageAudioClient.sourceEventProbe==ourHunterBladeAudio)
            com.atlanticpho.destiny2mod.client.render.NativeBladeBarrageAudioClient.sourceEventProbe=priorHunterBladeAudio;
        if(com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenGpuObserver.sampleProbe==ourHunterGpu)
            com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenGpuObserver.sampleProbe=priorHunterGpu;
        if(com.atlanticpho.destiny2mod.client.render.armor.NativeGuardianFirstPersonRenderer.armCameraProbe==ourHunterArmCamera)
            com.atlanticpho.destiny2mod.client.render.armor.NativeGuardianFirstPersonRenderer.armCameraProbe=priorHunterArmCamera;
        if(FirstPersonRenderGunEvent.posedModelProbe==ourFp)FirstPersonRenderGunEvent.posedModelProbe=priorFp;
        if(NativeSkillMeshRenderer.sustainedMeshProbe==ourProp)NativeSkillMeshRenderer.sustainedMeshProbe=priorProp;
        if(NativeSkillMeshRenderer.solarWristProbe==ourSolar)NativeSkillMeshRenderer.solarWristProbe=priorSolar;
        if(originalCamera!=null)mc.options.setCameraType(originalCamera);mc.options.hideGui=originalGui;System.clearProperty("destiny2mod.guardianFeedbackActiveMotionCase");active=false;
    }
    private GuardianMotionFeedbackSegment(){}
}
