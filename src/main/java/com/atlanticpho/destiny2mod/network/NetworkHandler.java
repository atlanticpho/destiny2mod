package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.network.message.ClientMessagePlayerAim;
import com.atlanticpho.destiny2mod.network.message.ClientMessagePlayerBoltGun;
import com.atlanticpho.destiny2mod.network.message.ClientMessagePlayerCancelReload;
import com.atlanticpho.destiny2mod.network.message.ClientMessagePlayerCrawl;
import com.atlanticpho.destiny2mod.network.message.ClientMessagePlayerDrawGun;
import com.atlanticpho.destiny2mod.network.message.ClientMessagePlayerFireSelect;
import com.atlanticpho.destiny2mod.network.message.ClientMessagePlayerMelee;
import com.atlanticpho.destiny2mod.network.message.ClientMessagePlayerReloadGun;
import com.atlanticpho.destiny2mod.network.message.ClientMessagePlayerShoot;
import com.atlanticpho.destiny2mod.network.message.ServerMessageGunBolt;
import com.atlanticpho.destiny2mod.network.message.ServerMessageGunDraw;
import com.atlanticpho.destiny2mod.network.message.ServerMessageGunFireSelect;
import com.atlanticpho.destiny2mod.network.message.ServerMessageGunMelee;
import com.atlanticpho.destiny2mod.network.message.ServerMessageGunReload;
import com.atlanticpho.destiny2mod.network.message.ServerMessageGunShoot;
import com.atlanticpho.destiny2mod.network.message.ShotReceipt;
import com.atlanticpho.destiny2mod.network.message.ServerMessageSyncGunPack;
import com.atlanticpho.destiny2mod.network.message.ServerMessageUpdateEntityData;
import com.atlanticpho.destiny2mod.network.InfuseRequestPacket;
import com.atlanticpho.destiny2mod.network.SyncLightDataPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** 与 TACZ com.tacz.guns.network.NetworkHandler 一致。
 * 1.21.1 适配：Forge SimpleChannel → NeoForge PayloadRegistrar + CustomPacketPayload + StreamCodec。
 * 裁剪：handshake（SyncedEntityData 键映射，客户端服务端同 mod 固定键序）、Craft/Refit/LevelUp 等未移植消息。 */
public final class NetworkHandler {
    private static final String PROTOCOL_VERSION = "76";

    public static void register(final RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("destiny2mod").versioned(PROTOCOL_VERSION).optional();
        com.atlanticpho.destiny2mod.collection.CollectionEquipment.register(registrar);
        registrar.playToClient(com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearningStatePacket.TYPE,
                com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearningStatePacket.STREAM_CODEC,
                com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearningStatePacket::handle);
        registrar.playToClient(com.atlanticpho.destiny2mod.sanctuary.SanctuaryVendorPacket.TYPE,
                com.atlanticpho.destiny2mod.sanctuary.SanctuaryVendorPacket.CODEC,
                com.atlanticpho.destiny2mod.sanctuary.SanctuaryVendorPacket::handle);
        registrar.playToServer(com.atlanticpho.destiny2mod.sanctuary.SanctuaryVendorPacket.Action.TYPE,
                com.atlanticpho.destiny2mod.sanctuary.SanctuaryVendorPacket.Action.CODEC,
                com.atlanticpho.destiny2mod.sanctuary.SanctuaryVendorPacket.Action::handle);
        registrar.playToClient(StasisResponsePacket.TYPE,StasisResponsePacket.STREAM_CODEC,StasisResponsePacket::handle);
        registrar.playToClient(GuardianElementEffectPacket.TYPE,GuardianElementEffectPacket.STREAM_CODEC,GuardianElementEffectPacket::handle);
        registrar.playToClient(SolarHunterCue.TYPE,SolarHunterCue.STREAM_CODEC,SolarHunterCue::handle);
        registrar.playToClient(ConsecrationAction.TYPE,ConsecrationAction.STREAM_CODEC,ConsecrationAction::handle);
        registrar.playToClient(StasisLanceState.TYPE,StasisLanceState.STREAM_CODEC,StasisLanceState::handle);
        registrar.playToClient(SolarMark.TYPE,SolarMark.STREAM_CODEC,SolarMark::handle);
        registrar.playToClient(SolarGrenadeLifecyclePacket.TYPE,SolarGrenadeLifecyclePacket.STREAM_CODEC,SolarGrenadeLifecyclePacket::handle);
        registrar.playToClient(ThermiteGrenadeLifecyclePacket.TYPE,ThermiteGrenadeLifecyclePacket.STREAM_CODEC,ThermiteGrenadeLifecyclePacket::handle);
        registrar.playToClient(FusionGrenadeLifecyclePacket.TYPE,FusionGrenadeLifecyclePacket.STREAM_CODEC,FusionGrenadeLifecyclePacket::handle);
        registrar.playToClient(IncendiaryGrenadeLifecyclePacket.TYPE,IncendiaryGrenadeLifecyclePacket.STREAM_CODEC,IncendiaryGrenadeLifecyclePacket::handle);
        registrar.playToClient(HealingGrenadeLifecyclePacket.TYPE,HealingGrenadeLifecyclePacket.STREAM_CODEC,HealingGrenadeLifecyclePacket::handle);
        registrar.playToClient(TripmineGrenadeLifecyclePacket.TYPE,TripmineGrenadeLifecyclePacket.STREAM_CODEC,TripmineGrenadeLifecyclePacket::handle);
        registrar.playToClient(SwarmGrenadeLifecyclePacket.TYPE,SwarmGrenadeLifecyclePacket.STREAM_CODEC,SwarmGrenadeLifecyclePacket::handle);
        registrar.playToClient(FireboltGrenadeLifecyclePacket.TYPE,FireboltGrenadeLifecyclePacket.STREAM_CODEC,FireboltGrenadeLifecyclePacket::handle);
        registrar.playToClient(ThrowingHammerLifecyclePacket.TYPE,ThrowingHammerLifecyclePacket.STREAM_CODEC,ThrowingHammerLifecyclePacket::handle);
        registrar.playToClient(BarricadeLifecyclePacket.TYPE,BarricadeLifecyclePacket.STREAM_CODEC,BarricadeLifecyclePacket::handle);
        registrar.playToClient(SolarWarlockMeleeLifecyclePacket.TYPE,SolarWarlockMeleeLifecyclePacket.STREAM_CODEC,SolarWarlockMeleeLifecyclePacket::handle);
        registrar.playToClient(HammerOfSolLifecyclePacket.TYPE,HammerOfSolLifecyclePacket.STREAM_CODEC,HammerOfSolLifecyclePacket::handle);
        registrar.playToClient(BurningMaulLifecyclePacket.TYPE,BurningMaulLifecyclePacket.STREAM_CODEC,BurningMaulLifecyclePacket::handle);
        registrar.playToClient(BurningMaulActorPacket.TYPE,BurningMaulActorPacket.STREAM_CODEC,BurningMaulActorPacket::handle);
        registrar.playToClient(BurningMaulWavePacket.TYPE,BurningMaulWavePacket.STREAM_CODEC,BurningMaulWavePacket::handle);
        registrar.playToClient(HammerOfSolFragmentPacket.TYPE,HammerOfSolFragmentPacket.STREAM_CODEC,HammerOfSolFragmentPacket::handle);
        registrar.playToClient(TripmineRecipientPacket.TYPE,TripmineRecipientPacket.STREAM_CODEC,TripmineRecipientPacket::handle);
        registrar.playToClient(HammerStrikeLifecyclePacket.TYPE,HammerStrikeLifecyclePacket.STREAM_CODEC,HammerStrikeLifecyclePacket::handle);
        registrar.playToClient(ProximityKnifeLifecyclePacket.TYPE,ProximityKnifeLifecyclePacket.STREAM_CODEC,ProximityKnifeLifecyclePacket::handle);
        registrar.playToClient(HunterSolarKnifeLifecyclePacket.TYPE,HunterSolarKnifeLifecyclePacket.STREAM_CODEC,HunterSolarKnifeLifecyclePacket::handle);
        registrar.playToClient(GuardianRoamingSuperStatePacket.TYPE,GuardianRoamingSuperStatePacket.STREAM_CODEC,GuardianRoamingSuperStatePacket::handle);
        registrar.playToClient(GuardianSuperCastPacket.TYPE,GuardianSuperCastPacket.STREAM_CODEC,GuardianSuperCastPacket::handle);
        registrar.playToServer(GuardianCameraViewPacket.TYPE,GuardianCameraViewPacket.STREAM_CODEC,GuardianCameraViewPacket::handle);
        registrar.playToClient(GoldenGunAimPacket.TYPE,GoldenGunAimPacket.STREAM_CODEC,GoldenGunAimPacket::handle);
        registrar.playToClient(GuardianSolarSuperMotionPacket.TYPE,GuardianSolarSuperMotionPacket.STREAM_CODEC,GuardianSolarSuperMotionPacket::handle);
        registrar.playToServer(com.atlanticpho.destiny2mod.creativebench.CreativeWeaponBenchRequest.TYPE,
            com.atlanticpho.destiny2mod.creativebench.CreativeWeaponBenchRequest.CODEC,
            com.atlanticpho.destiny2mod.creativebench.CreativeWeaponBenchRequest::handle);
        registrar.playToClient(com.atlanticpho.destiny2mod.creativebench.CreativeWeaponBenchState.TYPE,
            com.atlanticpho.destiny2mod.creativebench.CreativeWeaponBenchState.CODEC,
            com.atlanticpho.destiny2mod.creativebench.CreativeWeaponBenchState::handle);
        registrar.playToServer(com.atlanticpho.destiny2mod.network.message.ClientMessageWeaponCharge.TYPE,
            com.atlanticpho.destiny2mod.network.message.ClientMessageWeaponCharge.CODEC,
            com.atlanticpho.destiny2mod.network.message.ClientMessageWeaponCharge::handle);
        registrar.playToClient(com.atlanticpho.destiny2mod.network.message.ServerMessageWeaponCharge.TYPE,
            com.atlanticpho.destiny2mod.network.message.ServerMessageWeaponCharge.CODEC,
            com.atlanticpho.destiny2mod.network.message.ServerMessageWeaponCharge::handle);
        registrar.playToClient(com.atlanticpho.destiny2mod.network.message.ServerMessageChargeSound.TYPE,
            com.atlanticpho.destiny2mod.network.message.ServerMessageChargeSound.CODEC,
            com.atlanticpho.destiny2mod.network.message.ServerMessageChargeSound::handle);
        registrar.playToServer(com.atlanticpho.destiny2mod.menu.ArmoryPacket.Action.TYPE,com.atlanticpho.destiny2mod.menu.ArmoryPacket.Action.CODEC,com.atlanticpho.destiny2mod.menu.ArmoryPacket.Action::handle);
        registrar.playToClient(com.atlanticpho.destiny2mod.menu.ArmoryPacket.TYPE,com.atlanticpho.destiny2mod.menu.ArmoryPacket.CODEC,com.atlanticpho.destiny2mod.menu.ArmoryPacket::handle);
        registrar.playToClient(WeaponResourceOwnersPacket.TYPE,WeaponResourceOwnersPacket.CODEC,WeaponResourceOwnersPacket::handle);
        registrar.playToServer(com.atlanticpho.destiny2mod.menu.CatalogSourcePacket.Query.TYPE,com.atlanticpho.destiny2mod.menu.CatalogSourcePacket.Query.CODEC,com.atlanticpho.destiny2mod.menu.CatalogSourcePacket.Query::handle);
        registrar.playToClient(com.atlanticpho.destiny2mod.menu.CatalogSourcePacket.TYPE,com.atlanticpho.destiny2mod.menu.CatalogSourcePacket.CODEC,com.atlanticpho.destiny2mod.menu.CatalogSourcePacket::handle);
        registrar.playToServer(com.atlanticpho.destiny2mod.menu.GuardianMenuPacket.Query.TYPE,com.atlanticpho.destiny2mod.menu.GuardianMenuPacket.Query.CODEC,com.atlanticpho.destiny2mod.menu.GuardianMenuPacket.Query::handle);
        registrar.playToServer(com.atlanticpho.destiny2mod.menu.GuardianMenuPacket.EquipNamecard.TYPE,com.atlanticpho.destiny2mod.menu.GuardianMenuPacket.EquipNamecard.CODEC,com.atlanticpho.destiny2mod.menu.GuardianMenuPacket.EquipNamecard::handle);
        registrar.playToServer(com.atlanticpho.destiny2mod.menu.BackpackRecipePacket.TYPE,com.atlanticpho.destiny2mod.menu.BackpackRecipePacket.CODEC,com.atlanticpho.destiny2mod.menu.BackpackRecipePacket::handle);
        registrar.playToServer(com.atlanticpho.destiny2mod.menu.BackpackManagementPacket.TYPE,com.atlanticpho.destiny2mod.menu.BackpackManagementPacket.CODEC,com.atlanticpho.destiny2mod.menu.BackpackManagementPacket::handle);
        registrar.playToClient(com.atlanticpho.destiny2mod.menu.GuardianMenuPacket.TYPE,com.atlanticpho.destiny2mod.menu.GuardianMenuPacket.CODEC,com.atlanticpho.destiny2mod.menu.GuardianMenuPacket::handle);
        registrar.playToServer(com.atlanticpho.destiny2mod.ghost.GhostRequest.TYPE, com.atlanticpho.destiny2mod.ghost.GhostRequest.CODEC, com.atlanticpho.destiny2mod.ghost.GhostRequest::handle);
        registrar.playToServer(com.atlanticpho.destiny2mod.mobility.MobilityRequest.TYPE,com.atlanticpho.destiny2mod.mobility.MobilityRequest.CODEC,com.atlanticpho.destiny2mod.mobility.MobilityRequest::handle);
        registrar.playToClient(com.atlanticpho.destiny2mod.mobility.MobilityStatus.TYPE,com.atlanticpho.destiny2mod.mobility.MobilityStatus.CODEC,com.atlanticpho.destiny2mod.mobility.MobilityStatus::handle);
        registrar.playToClient(com.atlanticpho.destiny2mod.mobility.EmotePacket.TYPE,com.atlanticpho.destiny2mod.mobility.EmotePacket.CODEC,com.atlanticpho.destiny2mod.mobility.EmotePacket::handle);
        registrar.playToServer(com.atlanticpho.destiny2mod.mobility.EmotePacket.Action.TYPE,com.atlanticpho.destiny2mod.mobility.EmotePacket.Action.CODEC,com.atlanticpho.destiny2mod.mobility.EmotePacket.Action::handle);
        registrar.playToClient(com.atlanticpho.destiny2mod.patrol.PatrolPacket.TYPE,com.atlanticpho.destiny2mod.patrol.PatrolPacket.CODEC,com.atlanticpho.destiny2mod.patrol.PatrolPacket::handle);
        registrar.playToServer(com.atlanticpho.destiny2mod.patrol.PatrolPacket.Action.TYPE,com.atlanticpho.destiny2mod.patrol.PatrolPacket.Action.CODEC,com.atlanticpho.destiny2mod.patrol.PatrolPacket.Action::handle);
        registrar.playToServer(SkillSelectionPacket.TYPE,SkillSelectionPacket.STREAM_CODEC,SkillSelectionPacket::handle);
        registrar.playToClient(StormsEdgeStatePacket.TYPE,StormsEdgeStatePacket.STREAM_CODEC,StormsEdgeStatePacket::handle);
        registrar.playToClient(StormsEdgeArrivalPacket.TYPE,StormsEdgeArrivalPacket.STREAM_CODEC,StormsEdgeArrivalPacket::handle);
        registrar.playToClient(ArcFlashbangImpactPacket.TYPE,ArcFlashbangImpactPacket.STREAM_CODEC,ArcFlashbangImpactPacket::handle);
        registrar.playToClient(ArcLightningImpactPacket.TYPE,ArcLightningImpactPacket.STREAM_CODEC,ArcLightningImpactPacket::handle);
        registrar.playToClient(BallLightningWavePacket.TYPE,BallLightningWavePacket.STREAM_CODEC,BallLightningWavePacket::handle);
        registrar.playToClient(ArcGrenadeContactPacket.TYPE,ArcGrenadeContactPacket.STREAM_CODEC,ArcGrenadeContactPacket::handle);
        registrar.playToClient(ArcPulseImpactPacket.TYPE,ArcPulseImpactPacket.STREAM_CODEC,ArcPulseImpactPacket::handle);
        registrar.playToClient(ArcboltLifecyclePacket.TYPE,ArcboltLifecyclePacket.STREAM_CODEC,ArcboltLifecyclePacket::handle);
        registrar.playToClient(NativeArcAbilityAudioPacket.TYPE,NativeArcAbilityAudioPacket.STREAM_CODEC,NativeArcAbilityAudioPacket::handle);
        registrar.playToClient(ChaosReachBeamStartPacket.TYPE,ChaosReachBeamStartPacket.STREAM_CODEC,ChaosReachBeamStartPacket::handle);
        registrar.playToClient(NativeFistsHostFactPacket.TYPE,NativeFistsHostFactPacket.STREAM_CODEC,NativeFistsHostFactPacket::handle);
        registrar.playToClient(NativeThundercrashPhasePacket.TYPE,NativeThundercrashPhasePacket.STREAM_CODEC,NativeThundercrashPhasePacket::handle);
        registrar.playToClient(NativeFistsTrackingPacket.TYPE,NativeFistsTrackingPacket.STREAM_CODEC,NativeFistsTrackingPacket::handle);
        registrar.playToServer(GuardianLoadoutRequest.TYPE,GuardianLoadoutRequest.STREAM_CODEC,GuardianLoadoutRequest::handle);
        registrar.playToClient(GuardianLoadoutStatePacket.TYPE,GuardianLoadoutStatePacket.STREAM_CODEC,GuardianLoadoutStatePacket::handle);
        registrar.playToClient(ArcVisualPacket.TYPE,ArcVisualPacket.STREAM_CODEC,ArcVisualPacket::handle);
        registrar.playToClient(CaptainShotPayload.TYPE,CaptainShotPayload.CODEC,CaptainShotPayload::handle);
        registrar.playToClient(WalkerImpactPayload.TYPE,WalkerImpactPayload.STREAM_CODEC,WalkerImpactPayload::handle);
        registrar.playToClient(ChainLightningHitPacket.TYPE,ChainLightningHitPacket.STREAM_CODEC,ChainLightningHitPacket::handle);
        registrar.playToClient(ChainLightningPathPacket.TYPE,ChainLightningPathPacket.STREAM_CODEC,ChainLightningPathPacket::handle);
        registrar.playToServer(ThrusterRequestPacket.TYPE,ThrusterRequestPacket.STREAM_CODEC,ThrusterRequestPacket::handle);
        registrar.playToServer(AbilityRequestPacket.TYPE,AbilityRequestPacket.STREAM_CODEC,AbilityRequestPacket::handle);
        registrar.playToServer(AttackReleasePacket.TYPE,AttackReleasePacket.STREAM_CODEC,AttackReleasePacket::handle);
        registrar.playToServer(AttackHoldPacket.TYPE,AttackHoldPacket.STREAM_CODEC,AttackHoldPacket::handle);
        registrar.playToClient(AbilityStatePacket.TYPE,AbilityStatePacket.STREAM_CODEC,AbilityStatePacket::handle);
        registrar.playToClient(ArcAbilityStatePacket.TYPE,ArcAbilityStatePacket.STREAM_CODEC,ArcAbilityStatePacket::handle);
        registrar.playToClient(SuperStatePacket.TYPE,SuperStatePacket.STREAM_CODEC,SuperStatePacket::handle);
        registrar.playToServer(GuardianJumpPacket.TYPE,GuardianJumpPacket.STREAM_CODEC,GuardianJumpPacket::handle);
        registrar.playToServer(GuardianGlideInputPacket.TYPE,GuardianGlideInputPacket.STREAM_CODEC,GuardianGlideInputPacket::handle);
        registrar.playToServer(GuardianActionMovementPacket.TYPE,GuardianActionMovementPacket.STREAM_CODEC,GuardianActionMovementPacket::handle);
        registrar.playToServer(IcarusDashRequestPacket.TYPE,IcarusDashRequestPacket.STREAM_CODEC,IcarusDashRequestPacket::handle);
        registrar.playToClient(GuardianGlidePhysicsPacket.TYPE,GuardianGlidePhysicsPacket.STREAM_CODEC,GuardianGlidePhysicsPacket::handle);
        registrar.playToServer(GuardianSlidePacket.TYPE,GuardianSlidePacket.STREAM_CODEC,GuardianSlidePacket::handle);
        registrar.playToClient(GuardianActionPacket.TYPE,GuardianActionPacket.STREAM_CODEC,GuardianActionPacket::handle);
        registrar.playToClient(GuardianSkillReleasePacket.TYPE,GuardianSkillReleasePacket.STREAM_CODEC,GuardianSkillReleasePacket::handle);
        registrar.playToClient(BladeBarrageSalvoPacket.TYPE,BladeBarrageSalvoPacket.STREAM_CODEC,BladeBarrageSalvoPacket::handle);
        registrar.playToClient(BladeBarrageFxPacket.TYPE,BladeBarrageFxPacket.STREAM_CODEC,BladeBarrageFxPacket::handle);
        registrar.playToClient(SongOfFlameFxPacket.TYPE,SongOfFlameFxPacket.STREAM_CODEC,SongOfFlameFxPacket::handle);
        registrar.playToClient(WellOfRadianceFxPacket.TYPE,WellOfRadianceFxPacket.STREAM_CODEC,WellOfRadianceFxPacket::handle);
        registrar.playToClient(DaybreakFxPacket.TYPE,DaybreakFxPacket.STREAM_CODEC,DaybreakFxPacket::handle);
        registrar.playToClient(IcarusDashStatePacket.TYPE,IcarusDashStatePacket.STREAM_CODEC,IcarusDashStatePacket::handle);
        registrar.playToClient(SolarRiftLifecyclePacket.TYPE,SolarRiftLifecyclePacket.STREAM_CODEC,SolarRiftLifecyclePacket::handle);
        registrar.playToClient(DaybreakHeldStagePacket.TYPE,DaybreakHeldStagePacket.STREAM_CODEC,DaybreakHeldStagePacket::handle);
        registrar.playToClient(GuardianStatePacket.TYPE,GuardianStatePacket.STREAM_CODEC,GuardianStatePacket::handle);
        registrar.playToClient(PerkFlinchPacket.TYPE,PerkFlinchPacket.CODEC,PerkFlinchPacket::handle);
        registrar.playToServer(com.atlanticpho.destiny2mod.network.message.ClientMessageGrenadeRelease.TYPE,
            com.atlanticpho.destiny2mod.network.message.ClientMessageGrenadeRelease.CODEC,com.atlanticpho.destiny2mod.network.message.ClientMessageGrenadeRelease::handle);
        // Stamp arrival on the server connection. World access remains on the server thread.
        registrar.executesOn(net.neoforged.neoforge.network.registration.HandlerThread.NETWORK)
            .playToServer(ClientMessagePlayerShoot.TYPE, ClientMessagePlayerShoot.STREAM_CODEC, ClientMessagePlayerShoot::handle);
        registrar.playToServer(ClientMessagePlayerDrawGun.TYPE, ClientMessagePlayerDrawGun.STREAM_CODEC, ClientMessagePlayerDrawGun::handle);
        registrar.playToServer(ClientMessagePlayerReloadGun.TYPE, ClientMessagePlayerReloadGun.STREAM_CODEC, ClientMessagePlayerReloadGun::handle);
        registrar.playToServer(ClientMessagePlayerCancelReload.TYPE, ClientMessagePlayerCancelReload.STREAM_CODEC, ClientMessagePlayerCancelReload::handle);
        registrar.playToServer(ClientMessagePlayerAim.TYPE, ClientMessagePlayerAim.STREAM_CODEC, ClientMessagePlayerAim::handle);
        registrar.playToServer(ClientMessagePlayerCrawl.TYPE, ClientMessagePlayerCrawl.STREAM_CODEC, ClientMessagePlayerCrawl::handle);
        registrar.playToServer(WeaponTriggerPacket.TYPE,WeaponTriggerPacket.CODEC,WeaponTriggerPacket::handle);
        registrar.playToClient(ServerWeaponTriggerPacket.TYPE,ServerWeaponTriggerPacket.CODEC,ServerWeaponTriggerPacket::handle);
        registrar.playToServer(ClientMessagePlayerMelee.TYPE, ClientMessagePlayerMelee.STREAM_CODEC, ClientMessagePlayerMelee::handle);
        registrar.playToServer(ClientMessagePlayerFireSelect.TYPE, ClientMessagePlayerFireSelect.STREAM_CODEC, ClientMessagePlayerFireSelect::handle);
        registrar.playToServer(ClientMessagePlayerBoltGun.TYPE, ClientMessagePlayerBoltGun.STREAM_CODEC, ClientMessagePlayerBoltGun::handle);
        registrar.playToClient(ServerMessageUpdateEntityData.TYPE, ServerMessageUpdateEntityData.STREAM_CODEC, ServerMessageUpdateEntityData::handle);
        registrar.playToClient(ShotReceipt.TYPE,ShotReceipt.CODEC,ShotReceipt::handle);
        registrar.playToClient(ServerMessageGunShoot.TYPE, ServerMessageGunShoot.STREAM_CODEC, ServerMessageGunShoot::handle);
        registrar.playToClient(ServerMessageGunReload.TYPE, ServerMessageGunReload.STREAM_CODEC, ServerMessageGunReload::handle);
        registrar.playToClient(com.atlanticpho.destiny2mod.network.message.ServerMessageGunReloadStage.TYPE,
            com.atlanticpho.destiny2mod.network.message.ServerMessageGunReloadStage.STREAM_CODEC,
            com.atlanticpho.destiny2mod.network.message.ServerMessageGunReloadStage::handle);
        registrar.playToClient(ServerMessageGunBolt.TYPE, ServerMessageGunBolt.STREAM_CODEC, ServerMessageGunBolt::handle);
        registrar.playToClient(ServerMessageGunMelee.TYPE, ServerMessageGunMelee.STREAM_CODEC, ServerMessageGunMelee::handle);
        registrar.playToClient(ServerMessageGunFireSelect.TYPE, ServerMessageGunFireSelect.STREAM_CODEC, ServerMessageGunFireSelect::handle);
        registrar.playToClient(ServerMessageGunDraw.TYPE, ServerMessageGunDraw.STREAM_CODEC, ServerMessageGunDraw::handle);
        // TACZ gunpack 数据同步（服务端权威数据 → 客户端 CommonNetworkCache）
        registrar.playToClient(ServerMessageSyncGunPack.TYPE, ServerMessageSyncGunPack.STREAM_CODEC, ServerMessageSyncGunPack::handle);
        // 自研 HUD 光等同步（原 PacketHandler 注册，并入统一 channel）
        registrar.playToClient(SyncLightDataPacket.TYPE, SyncLightDataPacket.STREAM_CODEC, SyncLightDataPacket::handle);
        registrar.playToServer(ArmorWorkshopRequest.TYPE,ArmorWorkshopRequest.STREAM_CODEC,ArmorWorkshopRequest::handle);
        registrar.playToClient(ArmorWorkshopState.TYPE,ArmorWorkshopState.STREAM_CODEC,ArmorWorkshopState::handle);
        registrar.playToClient(VoidGrenadeHand.TYPE,VoidGrenadeHand.STREAM_CODEC,VoidGrenadeHand::handle);
        registrar.playToClient(VoidChargeState.TYPE,VoidChargeState.STREAM_CODEC,VoidChargeState::handle);
        registrar.playToClient(ArcAspectEvent.TYPE,ArcAspectEvent.CODEC,ArcAspectEvent::handle);
        registrar.playToClient(VoidAspectEvent.TYPE,VoidAspectEvent.CODEC,VoidAspectEvent::handle);
        registrar.playToClient(VoidCloakPacket.TYPE,VoidCloakPacket.STREAM_CODEC,VoidCloakPacket::handle);
        registrar.playToClient(VoidPriorityPacket.TYPE,VoidPriorityPacket.STREAM_CODEC,VoidPriorityPacket::handle);
        registrar.playToClient(OrbCollectedPacket.TYPE,OrbCollectedPacket.STREAM_CODEC,OrbCollectedPacket::handle);
        registrar.playToClient(ArmorBuffPacket.TYPE,ArmorBuffPacket.STREAM_CODEC,ArmorBuffPacket::handle);
        registrar.playToServer(ArmorRequestPacket.TYPE, ArmorRequestPacket.STREAM_CODEC, ArmorRequestPacket::handle);
        registrar.playToClient(ArmorStatePacket.TYPE, ArmorStatePacket.STREAM_CODEC, ArmorStatePacket::handle);
        registrar.playToServer(WorkshopRequestPacket.TYPE, WorkshopRequestPacket.STREAM_CODEC, WorkshopRequestPacket::handle);
        registrar.playToClient(WorkshopStatePacket.TYPE, WorkshopStatePacket.STREAM_CODEC, WorkshopStatePacket::handle);
        registrar.playToServer(RefitRequestPacket.TYPE, RefitRequestPacket.STREAM_CODEC, RefitRequestPacket::handle);
        registrar.playToServer(SkinRequestPacket.TYPE,SkinRequestPacket.CODEC,SkinRequestPacket::handle);
        // 自研灌注请求（原 PacketHandler 注册，并入统一 channel）
        registrar.playToServer(InfuseRequestPacket.TYPE, InfuseRequestPacket.STREAM_CODEC, InfuseRequestPacket::handle);
        // 射击视觉（曳光/弹孔）：子弹实体同 tick 消亡，客户端同步不可靠，服务端广播弹道/命中参数
        registrar.playToClient(ServerPelletImpact.TYPE,ServerPelletImpact.CODEC,ServerPelletImpact::handle);
        registrar.playToClient(ServerProjectileEnd.TYPE,ServerProjectileEnd.CODEC,ServerProjectileEnd::handle);
        registrar.playToClient(ServerBlight.TYPE,ServerBlight.CODEC,ServerBlight::handle);
        registrar.playToClient(ServerEffigyAction.TYPE,ServerEffigyAction.CODEC,ServerEffigyAction::handle);
        registrar.playToClient(ServerAreaEffect.TYPE,ServerAreaEffect.STREAM_CODEC,ServerAreaEffect::handle);
        registrar.playToClient(ServerNaniteEffect.TYPE,ServerNaniteEffect.STREAM_CODEC,ServerNaniteEffect::handle);
        registrar.playToClient(ServerMessageTracer.TYPE, ServerMessageTracer.STREAM_CODEC, ServerMessageTracer::handle);
        registrar.playToClient(ServerMessageBulletHole.TYPE, ServerMessageBulletHole.STREAM_CODEC, ServerMessageBulletHole::handle);
        registrar.playToClient(CastLiftPacket.TYPE,CastLiftPacket.STREAM_CODEC,CastLiftPacket::handle);
    }

    public static void sendToServer(CustomPacketPayload payload) {
        if(payload instanceof AbilityRequestPacket||payload instanceof AttackHoldPacket
                ||payload instanceof AttackReleasePacket||payload instanceof ClientMessagePlayerShoot)
            com.atlanticpho.destiny2mod.client.NativeThirdPersonViewClient.publish();
        PacketDistributor.sendToServer(payload);
    }

    public static void sendToClientPlayer(CustomPacketPayload payload, ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    public static void sendToTrackingEntityAndSelf(CustomPacketPayload payload, Entity entity) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, payload);
    }

    /** 仅发送给追踪该实体的玩家（不含实体自身），与 TACZ sendToTrackingEntity 一致。 */
    public static void sendToTrackingEntity(CustomPacketPayload payload, Entity entity) {
        PacketDistributor.sendToPlayersTrackingEntity(entity, payload);
    }

    public static void sendToAllPlayers(CustomPacketPayload payload) {
        PacketDistributor.sendToAllPlayers(payload);
    }

    /** 发送给位置附近（64 格内）的所有玩家（射击视觉用：子弹实体同 tick 消亡，无法依赖实体追踪集合）。 */
    public static void sendToPlayersNear(net.minecraft.server.level.ServerLevel level, net.minecraft.world.phys.Vec3 pos,
                                         CustomPacketPayload payload) {
        for (ServerPlayer p : level.players()) {
            if (p.distanceToSqr(pos) < 64 * 64) {
                sendToClientPlayer(payload, p);
            }
        }
    }

    private NetworkHandler() {
    }
}
