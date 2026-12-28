package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid="destiny2mod")
public final class GuardianAbilities {
    private record BarricadeCast(ServerPlayer owner,net.minecraft.server.level.ServerLevel level,GuardianActionPacket packet){}
    private static final java.util.Map<java.util.UUID,BarricadeCast> casts=new java.util.HashMap<>();
    private static void clearCast(ServerPlayer p){
        if(p.getData(ModAttachmentTypes.ABILITY_CAST.get())==0)return;
        p.setData(ModAttachmentTypes.ABILITY_CAST.get(),0);
        GuardianActionAuthority.stop(p,GuardianActionAuthority.Channel.BARRICADE);
        sync(p);
    }
    private static BarricadeCast cast(ServerPlayer p){
        if(!GuardianPlayerInstances.claim(p)){clearCast(p);return null;}
        var cast=casts.get(p.getUUID());
        if(cast!=null&&(cast.owner()!=p||cast.level()!=p.serverLevel())){
            casts.remove(p.getUUID(),cast);
            clearCast(cast.owner());return null;
        }
        return cast;
    }
    public static boolean eligible(ServerPlayer p) {
        return GuardianLoadouts.isArc(p)&&p.isAlive()&&!com.atlanticpho.destiny2mod.combat.SourcePerkBridge.suppressed(p)&&p.getData(ModAttachmentTypes.CLASS_CHOSEN.get())
            &&p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==GuardianClass.TITAN
            &&GuardianSlideEvents.eligible(p)&&!GuardianSlideEvents.isSliding(p)
            &&p.containerMenu==p.inventoryMenu;
    }
    public static void sync(ServerPlayer p) {
        if(!GuardianPlayerInstances.canPublish(p))return;
        // Cast/cooldown publication does not rebuild the owner's saved branch configurations.
        FistsAbilities.sync(p);
        ArcAbilities.sync(p);
        syncClass(p);
    }
    private static void syncClass(ServerPlayer p){
        NetworkHandler.sendToClientPlayer(new AbilityStatePacket(p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get()),
            p.getData(ModAttachmentTypes.ABILITY_CAST.get()),p.getData(ModAttachmentTypes.CLASS_CHOSEN.get())
                ,p.getData(ModAttachmentTypes.RALLY_BARRICADE.get()),p.getData(ModAttachmentTypes.THRUSTER.get())),p);
    }
    public static void request(ServerPlayer p,int slot) {
        if(!GuardianPlayerInstances.claim(p)||p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()).element().previewOnly())return;
        if(slot==StasisActions.STRIKE_RELEASE||slot==StasisActions.STRIKE_CANCEL){
            NativeMeleeAnimations.finishStrike(p,slot==StasisActions.STRIKE_CANCEL);return;
        }
        boolean holdingStrike=slot==StasisActions.STRIKE_HOLD;
        if(holdingStrike){
            var entry=NativeMeleeAnimations.selected(p);
            if(entry==null||entry.inventoryHash()!=StasisActions.SHIVER||p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0)return;
            // Acquisition, slide overrides and carried items use the ordinary melee request.
            slot=2;
        }
        if(slot>=VoidAspectRuntime.PICK_UP&&slot<=VoidAspectRuntime.HURL){VoidAspectRuntime.request(p,slot);return;}
        if(VoidAspectRuntime.holding(p)||VoidPassives.draining(p))return;
        if(!com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning.allowAbilityRequest(p,slot))return;
        if(StasisActions.request(p,slot)||SolarAspects.request(p,slot)||VoidGrenadeCharge.request(p,slot))return;
        if(slot==VoidFinisher.REQUEST){VoidFinisher.request(p);return;}
        if(slot==TrappersAmbush.REQUEST){TrappersAmbush.request(p);return;}
        if(NativeRoamingSupers.request(p,slot))return;
        // Ordinary imported melee choices must not consume an active Arc super's attack.
        if((slot==2||slot==4)&&GuardianLoadouts.isArc(p)&&p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0){
            if(p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==GuardianClass.TITAN)FistsAbilities.request(p,2);
            else ArcClassAbilities.request(p,slot);
            return;
        }
        if(ArcPassives.request(p,slot))return;
        if(NativeGrenadeAnimations.request(p,slot))return;
        if(NativeClassAnimations.request(p,slot))return;
        if(slot==0&&p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==GuardianClass.HUNTER){ArcClassAbilities.dodge(p,0,0);return;}
        if(slot==3&&NativeSuperAnimations.selected(p)!=null){NativeMeleeAnimations.requestAction(p,NativeSuperAnimations.castEntry(p));return;}
        if((slot==2||slot==4)&&NativeMeleeAnimations.available(p)){NativeMeleeAnimations.request(p,slot,holdingStrike);return;}
        if(VoidHunterAbilities.available(p)){VoidHunterAbilities.request(p,slot);return;}
        if(!GuardianLoadouts.isArc(p))return;
        var priorCast=cast(p); // A replacement player/world cannot retain an old transient packet.
        if(priorCast==null)clearCast(p);
        if(p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())!=GuardianClass.TITAN&&slot!=1){ArcClassAbilities.request(p,slot);return;}
        if(slot==7||slot==8){ArcAbilities.thunder(p,slot==8);return;}
        if((slot==2||slot==4)&&p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0){FistsAbilities.request(p,2);return;}
        if(slot==3||slot==5||slot==6){FistsAbilities.request(p,slot);return;}
        if(slot==4){ArcAbilities.basicMelee(p);return;}
        if(slot==AbilitySlot.GRENADE.ordinal()||slot==AbilitySlot.MELEE.ordinal()){ArcAbilities.request(p,slot);return;}
        if(p.getData(ModAttachmentTypes.ARC_BUSY.get())>0)return;
        if(slot!=AbilitySlot.CLASS.ordinal())return;
        if(p.getData(ModAttachmentTypes.THRUSTER.get())){ArcMobility.thrust(p,0,0);return;}
        if(!AbilityRules.canCast(eligible(p),p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get()),p.getData(ModAttachmentTypes.ABILITY_CAST.get())))return;
        if(placement(p)==null){p.displayClientMessage(Component.literal("前方没有足够空间放置屏障"),true);return;}
        p.setData(ModAttachmentTypes.ABILITY_CAST.get(),AbilityRules.CAST);
        // CAST locks repeated requests; only a successfully deployed entity spends charge.
        boolean rally=p.getData(ModAttachmentTypes.RALLY_BARRICADE.get());
        var body=NativeSequenceAnimations.arcBarricadeBody(rally);
        var action=GuardianActionAuthority.begin(p,GuardianActionAuthority.Channel.BARRICADE,rally?4:3,p.level().getGameTime(),body.duration(),0,0);
        casts.put(p.getUUID(),new BarricadeCast(p,p.serverLevel(),action));
        GuardianActionAuthority.send(p,action);
        sync(p);
    }
    private static BarricadeEntity placement(ServerPlayer p) {
        return placement(p,p.getData(ModAttachmentTypes.RALLY_BARRICADE.get()));
    }
    static BarricadeEntity placement(ServerPlayer p,boolean rally) {
        float yaw=net.minecraft.util.Mth.wrapDegrees(p.getYRot());
        Vec3 pos=BarricadeGeometry.world(new Vec3(0,0,1.1),p.position(),yaw);
        var barrier=new BarricadeEntity(ModRegistry.BARRICADE.get(),p.level());
        barrier.setRally(rally);barrier.setYRot(yaw);barrier.setPos(pos);barrier.refreshBox();
        var loadout=GuardianLoadouts.current(p);
        boolean stableSource=loadout.guardianClass()==GuardianClass.TITAN&&NativeTitanBarricadeSources.of(loadout.element(),rally)!=null;
        long stableHash=rally?NativeBarricadeGeometry.RALLY:NativeBarricadeGeometry.TOWER;
        var level=p.serverLevel();var box=stableSource?NativeBarricadeGeometry.bounds(stableHash,pos,yaw):barrier.getBoundingBox();
        if(!level.getWorldBorder().isWithinBounds(box))return null;
        if(stableSource)for(var blockPos:BlockPos.betweenClosed(BlockPos.containing(box.minX,box.minY,box.minZ),BlockPos.containing(box.maxX,box.maxY,box.maxZ))) {
            // MC placement still permits partial block shapes. Test each full
            // cube's interior against the actual stable source triangles;
            // broad bounds cannot fill the curved surface's empty corners.
            if(!level.getBlockState(blockPos).isCollisionShapeFullBlock(level,blockPos))continue;
            double x=blockPos.getX(),y=blockPos.getY(),z=blockPos.getZ();
            // Original source geometry deliberately extends below its local
            // ground origin. Its buried part may occupy the supporting floor;
            // a solid cube above ground must still meet the real triangles.
            double bottom=Math.max(y+1e-4,pos.y+NativeBarricadeGeometry.EPSILON);
            if(bottom>=y+1-1e-4)continue;
            var cube=new AABB(x+1e-4,bottom,z+1e-4,x+1-1e-4,y+1-1e-4,z+1-1e-4);
            if(NativeBarricadeGeometry.touches(stableHash,pos,yaw,cube,cube.getCenter()))return null;
        }
        boolean supported=false;
        if(stableSource){
            for(var point:NativeBarricadeGeometry.groundContacts(stableHash,pos,yaw)){
                var foot=new AABB(point.x-.02,pos.y-.15,point.z-.02,point.x+.02,pos.y+.01,point.z+.02);
                if(level.getBlockCollisions(barrier,foot).iterator().hasNext()){supported=true;break;}
            }
            return supported?barrier:null;
        }
        // Narrow slices avoid rejecting empty corners of a diagonal broad-phase AABB.
        for(int i=0;i<30;i++) {
            var slice=BarricadeGeometry.slice(pos,yaw,-barrier.wallWidth()/2+i*barrier.wallWidth()/30,-barrier.wallWidth()/2+(i+1)*barrier.wallWidth()/30,barrier.wallHeight());
            // Partial collision shapes (snow layers, slabs, fences, trapdoors, etc.)
            // may intersect the pane. Only full collision cubes obstruct deployment.
            for(var blockPos:BlockPos.betweenClosed(BlockPos.containing(slice.minX+1e-6,slice.minY+1e-6,slice.minZ+1e-6),
                BlockPos.containing(slice.maxX-1e-6,slice.maxY-1e-6,slice.maxZ-1e-6))) {
                if(!stableSource&&level.getBlockState(blockPos).isCollisionShapeFullBlock(level,blockPos))return null;
            }
            // Keep real ground support, including partial blocks, but not entity bodies
            // or obstacles intersecting the upper part of the barrier.
            var foot=new AABB(slice.minX,slice.minY-.15,slice.minZ,slice.maxX,slice.minY+.01,slice.maxZ);
            if(level.getBlockCollisions(barrier,foot).iterator().hasNext())supported=true;
        }
        if(!supported)return null;
        return barrier;
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event) {
        if(!(event.getEntity() instanceof ServerPlayer p))return;
        if(!GuardianPlayerInstances.claim(p))return;
        var activeCast=cast(p);
        int cooldown=p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get()),cast=p.getData(ModAttachmentTypes.ABILITY_CAST.get());
        if(cooldown>0)p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),Math.max(0,cooldown-com.atlanticpho.destiny2mod.armor.ArmorEffects.step(p,com.atlanticpho.destiny2mod.armor.ArmorStat.CLASS)));
        if(cast>0) {
            if(activeCast==null||!eligible(p)){if(activeCast!=null)casts.remove(p.getUUID(),activeCast);clearCast(p);}
            else {
                p.setSprinting(false);p.setDeltaMovement(p.getDeltaMovement().multiply(.35,1,.35));
                p.setData(ModAttachmentTypes.ABILITY_CAST.get(),cast-1);
                if(cast==AbilityRules.CAST-AbilityRules.DEPLOY_TICK+1) {
                    var barrier=placement(p,activeCast.packet().action()==4);
                    if(barrier!=null)barrier.owner=p.getUUID();
                    if(barrier!=null&&p.serverLevel().addFreshEntity(barrier)){
                        var source=NativeTitanBarricadeSources.of(GuardianElement.ARC,barrier.rally());
                        NativeBarricadeEvents.placed(p,source.inventoryHash(),activeCast.packet().instance(),barrier,AbilityRules.LIFETIME);
                        p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),AbilityRules.COOLDOWN);com.atlanticpho.destiny2mod.armor.ArmorEffects.classCast(p);
                    }
                    else p.displayClientMessage(Component.literal("屏障部署被阻挡"),true);
                syncClass(p);return;
                }
            if(cast==1){casts.remove(p.getUUID());syncClass(p);return;}
            }
        }
        if(cooldown==1||p.tickCount%5==0)syncClass(p);
    }
    public static void cancel(ServerPlayer p) {
        ArcPassives.clear(p);SolarPassives.clear(p);StasisPassives.clear(p);
        // Global cancellation is a hard STOP. Send it before class cleanup can consume the paid event as END.
        NativeArcAbilityEvents.clear(p);
        var activeCast=casts.get(p.getUUID());if(activeCast!=null&&activeCast.owner()==p)casts.remove(p.getUUID(),activeCast);
        HunterSkills.cancel(p);
        VoidHunterAbilities.cancel(p);
        NativeMeleeAnimations.cancel(p);
        NativeMeleeGameplay.clear(p);
        NativeSolarWarlockMeleeEvents.clear(p);
        NativeGrenadeGameplay.clear(p);
        NativeClassGameplay.clear(p);
        NativeSuperGameplay.clear(p);
        NativeRoamingSupers.clear(p);
        VoidPassives.clear(p);
        NativeIcarusDash.clear(p);
        GuardianMobility.clear(p);
        GuardianElementFx.clear(p);
        ArcClassAbilities.cancel(p);
        ArcMobility.cancel(p);
        FistsAbilities.cancel(p);
        ArcAbilities.cancel(p);
        clearCast(p);
        if(GuardianPlayerInstances.canPublish(p))discardBarriers(p);
        clearAdoptedTransients(p);
        GuardianActionAuthority.clear(p);
        sync(p);
    }
    private static void discardBarriers(ServerPlayer p){
        BarricadeEntity.discardOwned(p);
    }
    static void retirePlayer(ServerPlayer p,boolean discardOldBarriers){cancel(p);if(discardOldBarriers)discardBarriers(p);}
    static void clearAdoptedTransients(ServerPlayer p){
        p.setData(ModAttachmentTypes.ABILITY_CAST.get(),0);p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);
        p.setData(ModAttachmentTypes.SUPER_ACTIVE.get(),0);p.setData(ModAttachmentTypes.ROCKET_LIFT_TICKS.get(),0);
    }
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof ServerPlayer p&&GuardianPlayerInstances.claim(p)){GuardianSkillSelection.sync(p);sync(p);}}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p){cancel(p);GuardianPlayerInstances.release(p);}}
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p&&e.getTo()==p.serverLevel().dimension()&&GuardianPlayerInstances.claim(p))cancel(p);}
    @SubscribeEvent public static void cloned(PlayerEvent.Clone e){
        if(e.getOriginal() instanceof ServerPlayer previous&&e.getEntity() instanceof ServerPlayer replacement){
            NativeSuperAnimations.copySelections(previous,replacement);
            GuardianBranchPreview.copySelections(previous,replacement);
            GuardianLoadouts.copySelections(previous,replacement);
            GuardianSkillSelection.copySelections(previous.getPersistentData(),replacement.getPersistentData());
        }
    }
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){if(e.getEntity() instanceof ServerPlayer p&&GuardianPlayerInstances.claim(p)){cancel(p);GuardianSkillSelection.sync(p);}}
    @SubscribeEvent public static void death(net.neoforged.neoforge.event.entity.living.LivingDeathEvent e){if(e.getEntity() instanceof ServerPlayer p&&e.getEntity().level()==p.serverLevel()&&GuardianPlayerInstances.claim(p))cancel(p);}
    public static GuardianActionPacket trackingAction(ServerPlayer p){
        // StartTracking fires inside addRespawnedPlayer, before PlayerList registers the
        // new UUID owner. A read-only replay lookup must not claim or retire that player.
        var cast=casts.get(p.getUUID());
        return GuardianPlayerInstances.canPublish(p)&&cast!=null&&cast.owner()==p&&cast.level()==p.serverLevel()
            &&p.getData(ModAttachmentTypes.ABILITY_CAST.get())>0?cast.packet():null;
    }
    @SubscribeEvent public static void tracking(PlayerEvent.StartTracking e) {
        if(e.getEntity() instanceof ServerPlayer viewer&&e.getTarget() instanceof ServerPlayer caster) {
            NetworkHandler.sendToClientPlayer(GuardianRoamingSuperStatePacket.snapshot(caster),viewer);
            var well=NativeRoamingSupers.trackingWell(caster);
            if(well!=null)NetworkHandler.sendToClientPlayer(well,viewer);
            var song=NativeRoamingSupers.trackingSong(caster);
            if(song!=null)NetworkHandler.sendToClientPlayer(song,viewer);
        }
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent e){VoidHunterAbilities.stopped();NativeMeleeAnimations.stopped();casts.clear();GuardianActionAuthority.forgetAll();GuardianPlayerInstances.clear();}
}
