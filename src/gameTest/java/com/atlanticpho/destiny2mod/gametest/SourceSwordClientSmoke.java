package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.atlanticpho.destiny2mod.client.animation.SourceSwordPose;
import com.atlanticpho.destiny2mod.client.input.SourceSwordInput;
import com.atlanticpho.destiny2mod.combat.SourceSwordCombat;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.AmmoEconomy;
import com.atlanticpho.destiny2mod.item.SourceSwordItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/** Real packets, input consumers, native player pose and held-item renderer in
 * the existing disposable preview world. Never included in the release JAR. */
public final class SourceSwordClientSmoke {
    private static final String[] IDS={"weapon_1270948323","weapon_3487253372","weapon_3366545721"};
    private static int tick,startup,weapon,equipWait;
    private static boolean prepared,lightSeen,heavySeen,guardSeen,poseAdvanced;
    private static boolean startupReset;
    private static int startupResetTicks;
    private static volatile boolean startupResetComplete;
    private static long drawStart;
    private static float poseStart;
    private static float idleTime;
    private static long idleClockStart,idleStateStart;
    private static String idleInstance;
    private static int idleClockWait;
    private static double movementPhase;
    private static long transitionStart;
    private static volatile boolean ready,damageVerified,heavyAmmoVerified;
    private static volatile String failure;
    private static net.minecraft.world.entity.monster.Zombie target;
    private static volatile net.minecraft.world.phys.Vec3 actorOrigin,cancelOrigin;
    private static volatile double actorExpected;
    private static volatile float actorYaw;
    private static volatile boolean actorFreeVerified,actorWallVerified,actorCancelVerified,actorPoweredVerified;
    private static final String[] ENTITY_CASES={"BODY","BLADE","LETHAL","MOVING","NEAREST","ALLY","FORWARD_INPUT","STEP"};
    private static FixtureZombie entityTarget,farEntityTarget;
    private static final java.util.List<FixtureZombie> entityFixtures=new java.util.ArrayList<>();
    private static volatile boolean entityPrepared;
    private static volatile EntityResult entityResult;
    private static net.minecraft.world.phys.Vec3 movingStart;
    private static String originalTeam;
    private static boolean playerTeamChanged;
    private static boolean stepFixturePlaced;
    private record EntityResult(String name,int targetId,boolean stopped,int stoppedId,String reason,
                                net.minecraft.world.phys.Vec3 playerPosition,net.minecraft.world.phys.Vec3 stopPosition,
                                double sourceSeconds,double travelled,double expected,float health) { }
    /** Test-only mobile enemies: no range freeze tag, loot, XP, knockback or
     * incidental entity pushing. The client still sees a normal zombie. */
    private static final class FixtureZombie extends net.minecraft.world.entity.monster.Zombie {
        FixtureZombie(net.minecraft.server.level.ServerLevel level) {super(net.minecraft.world.entity.EntityType.ZOMBIE,level);}
        @Override protected boolean shouldDropLoot(){return false;}
        @Override public boolean shouldDropExperience(){return false;}
        @Override public boolean isPushable(){return false;}
        @Override public void push(net.minecraft.world.entity.Entity other){}
    }
    private static void check(boolean value,String text){if(!value)throw new AssertionError("Sword smoke: "+text);}
    private static void server(Minecraft mc,java.util.function.Consumer<net.minecraft.server.level.ServerPlayer> task){
        var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            try{var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);if(p==null)throw new AssertionError("Missing server player");task.accept(p);}
            catch(Throwable error){failure=error.toString();Destiny2Mod.LOGGER.error("[SourceSwordSmoke] SERVER_FAIL",error);}
        });
    }
    public static void tick(Minecraft mc){
        if(failure!=null)throw new AssertionError(failure);
        mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){check(++startup<2400,"world startup timeout");return;}
        if(!prepared){
            // A preceding renderer run can save a sword and third-person view.
            // Exercise an actual holster before establishing this fixture's
            // first-person return camera; do not overwrite a live camera latch.
            if(!startupReset){startupReset=true;mc.player.getInventory().selected=0;server(mc,p->{
                p.getInventory().clearContent();p.getInventory().selected=0;p.setInvulnerable(false);
                p.inventoryMenu.broadcastFullState();startupResetComplete=true;});return;}
            if(!startupResetComplete||!mc.player.getMainHandItem().isEmpty()||++startupResetTicks<8)return;
            prepared=true;mc.setScreen(null);mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.fov().set(70);mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;
            mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
        }
        if(weapon>=IDS.length){
            try {java.nio.file.Files.writeString(mc.gameDirectory.toPath().resolve("source-sword-gameplay-acceptance.json"),
                "{\"status\":\"PASS\",\"weapons\":[1270948323,3487253372,3366545721],\"actual_damage_and_actor_collision\":true,\"scope\":\"existing full sword input, locomotion, guard, reserve, actor and enemy collision fixture\",\"original_ik_recovered\":false,\"original_cancel_window_recovered\":false}");}
            catch(java.io.IOException e){throw new AssertionError("Fresh sword receipt",e);}
            Destiny2Mod.LOGGER.info("[SourceSwordSmoke] PASS all 3 ITEMS: standing and original walk/run/directional cycles, source sampled-pose transitions, source pose/socket, LMB-light/RMB-heavy/held-C-guard, damage/ammo/energy, original actor distances/local-player authority/wall collision/switch cancellation, enemy body/blade stop/lethal latch/moving/nearest/friendly/forward-input/half-slab-step-safe-rollback, chainsaw original 6.783605m powered-heavy, guard icon and non-sword reset");mc.stop();return;}
        String id=IDS[weapon];int phase=tick++;
        if(phase==0){
            equipWait=0;mc.player.getInventory().selected=0;
            ready=false;damageVerified=false;heavyAmmoVerified=false;lightSeen=heavySeen=guardSeen=poseAdvanced=false;
            actorFreeVerified=actorWallVerified=actorCancelVerified=actorPoweredVerified=false;
            mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);com.atlanticpho.destiny2mod.client.AbilityClient.MELEE.setDown(false);mc.options.setCameraType(CameraType.FIRST_PERSON);
            drawStart=SourceSwordPose.heldDraws;
            server(mc,p->{
                var level=p.serverLevel();level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
                if(target!=null)target.discard();
                // Remove only this disposable smoke world's marked fixtures.
                // Older smoke targets had D2RangeTarget plus all three flags.
                for(var old:level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,
                    new net.minecraft.world.phys.AABB(-16,75,-16,16,96,16),entity->
                        entity.getTags().contains("D2SwordSmoke")||entity.getTags().contains("D2RangeTarget")
                        &&entity.isNoAi()&&entity.isNoGravity()&&entity.isSilent()))old.discard();
                for(int x=-12;x<=12;x++)for(int z=-12;z<=12;z++){
                    level.setBlockAndUpdate(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState());
                    for(int y=80;y<87;y++)level.setBlockAndUpdate(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
                }
                p.setGameMode(GameType.SURVIVAL);p.setHealth(p.getMaxHealth());p.teleportTo(.5,80,.5);p.setYRot(180);p.setXRot(0);
                p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(),true);
                p.getInventory().clearContent();p.getInventory().selected=0;
                var item=BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:"+id+"_gun"));check(item instanceof SourceSwordItem,"registered sword item "+id);
                var stack=new ItemStack(item);((SourceSwordItem)item).initializeStoredComponents(stack);
                stack.set(ModDataComponents.GUN_RESERVE.get(),12);com.atlanticpho.destiny2mod.combat.ShotContext.ensureWeaponId(stack);
                p.getInventory().setItem(0,stack);p.inventoryMenu.broadcastChanges();
                var gun=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:weapon_1392919471_gun")));
                check(gun.getItem() instanceof com.atlanticpho.destiny2mod.item.GunItem,"non-sword fixture");
                ((com.atlanticpho.destiny2mod.item.GunItem)gun.getItem()).initializeStoredComponents(gun);
                p.getInventory().setItem(1,gun);p.inventoryMenu.broadcastChanges();
                var profile=SourceSwordCombat.profile(stack);check(profile!=null&&profile.thirdPerson,"original third person profile");
                var contacts=profile.actions.get(profile.chains.get("light").getFirst()).contacts;
                var contact=contacts.get(contacts.size()/3);var point=contact.sweep[3];
                // Put a durable target inside an actual source blade sweep.
                target=new net.minecraft.world.entity.monster.Zombie(net.minecraft.world.entity.EntityType.ZOMBIE,level);
                target.setNoAi(true);target.setNoGravity(true);target.setSilent(true);target.addTag("D2RangeTarget");target.addTag("D2SwordSmoke");
                target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(200);target.setHealth(200);
                target.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(net.minecraft.world.item.Items.IRON_HELMET));
                var actor=profile.actions.get(profile.chains.get("light").getFirst()).actorTrajectory.sample(contact.timeSeconds);
                target.setPos(p.getX()-point[0]-actor[1],Math.max(80,p.getY()+point[1]-.8+actor[2]),p.getZ()-point[2]-actor[0]);
                ready=true;
            });return;
        }
        if(phase<20 && (!ready || mc.player.getMainHandItem().getItem()!=BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:"+id+"_gun")))){check(++equipWait<400,"equipment sync timeout "+id);tick--;return;}
        if(phase==20){
            // Item synchronization precedes the server's idle-state packet.
            // Sampling before that packet mixes absolute world time with the
            // subsequently received action epoch and is not a clock test.
            var idleState=SourceSwordInput.state(mc.player);
            if(mc.player.getMainHandItem().getItem()!=BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:"+id+"_gun"))
                    ||idleState==null||!idleState.action().equals("idle")||idleState.guarding()) {
                check(++equipWait<400,"initial server idle state synchronization "+id);tick--;return;
            }
            var initialIdle=SourceSwordPose.sample(mc.player,0);check(initialIdle!=null,"native standing clip loaded");
            var idleDebug=SourceSwordPose.debug(mc.player);
            if(idleDebug==null||!idleDebug.mode().equals("standing")||idleDebug.transitionWeight()<1) {
                check(++equipWait<400,"initial original standing pose synchronization "+id);tick--;return;
            }
            check(ready,"server fixture");check(mc.player.getMainHandItem().getItem() instanceof SourceSwordItem,"client equipped sword");
            var profile=SourceSwordCombat.profile(mc.player.getMainHandItem());
            check(profile.locomotion!=null&&profile.locomotion.motionSets.size()==4,"four original root trajectory motion sets");
            int moveClips=0;for(var set:profile.locomotion.motionSets)for(var sample:set.samples){
                check(GuardianMotionClips.get(SourceSwordPose.resource(sample.clip))!=null,"native locomotion clip loaded "+sample.clip);moveClips++;
            }
            check(moveClips==19,"complete selected nineteen original speed samples");
            check(profile.idlePoseSeconds==null,"standing must not freeze an attack frame");
            var idle=SourceSwordPose.sample(mc.player,0);check(idle!=null,"native standing clip loaded");idleTime=idle.time();
            idleClockStart=mc.level.getGameTime();idleStateStart=idleState.startTick();idleInstance=idleState.instance();idleClockWait=0;
            check(!profile.actions.values().stream().anyMatch(a->a.clip.equals(profile.idleClip)),"standing is independent of attack clips");
            check(idle.clip().sample("weapon.position",idle.time())!=null,"standing uses original attachment position");
            for(var action:profile.actions.values()) {
                check(GuardianMotionClips.get(SourceSwordPose.resource(action.clip))!=null,"source clip loaded "+action.clip);
                check(action.actorTrajectory!=null&&action.actorTrajectory.pointerOffset.equals("0x60"),"independent original actor stream "+action.clip);
            }
            check(TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).isPresent(),"actual mesh display loaded");
            check(mc.options.getCameraType()==CameraType.THIRD_PERSON_BACK,"third-person sword camera");
            check(com.atlanticpho.destiny2mod.client.AbilityClient.SWORD_GUARD_ICON.equals(com.atlanticpho.destiny2mod.client.AbilityClient.swordGuardIcon(mc.player)),"dedicated native skill icon replaces melee only on sword");
            try(var input=mc.getResourceManager().getResourceOrThrow(com.atlanticpho.destiny2mod.client.AbilityClient.SWORD_GUARD_ICON).open();
                var image=com.mojang.blaze3d.platform.NativeImage.read(input)){
                check(image.getWidth()==74&&image.getHeight()==74,"original guard texture dimensions");
            }catch(java.io.IOException error){throw new AssertionError("Dedicated guard skill texture",error);}
            mc.player.setYRot(180);mc.player.setXRot(0);capture(mc,id+"-idle");
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        }
        if(phase==25){
            var idleState=SourceSwordInput.state(mc.player);
            check(idleState!=null&&idleState.action().equals("idle")&&idleState.startTick()==idleStateStart&&idleState.instance().equals(idleInstance),"standing clock retains synchronized idle epoch "+id);
            if(mc.level.getGameTime()-idleClockStart<5) {
                check(++idleClockWait<400,"standing test waits for five actual world ticks "+id);tick--;return;
            }
            var idle=SourceSwordPose.sample(mc.player,0);check(idle!=null&&Math.abs(idle.time()-idleTime)>1,"standing clock advances without an action: start="+idleTime+" end="+(idle==null?"missing":idle.time())+" worldTicks="+(mc.level.getGameTime()-idleClockStart));
            Destiny2Mod.LOGGER.info("[SourceSwordSmoke] IDLE_CLOCK_PASS {} start={} end={} actualWorldTicks={} idleEpoch={}",id,idleTime,idle.time(),mc.level.getGameTime()-idleClockStart,idleStateStart);
            capture(mc,id+"-idle-front");mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        }
        // Travel through actual input/physics before combat. No pose-only velocity
        // injection: MC displacement, original source selection and phase all run.
        if(phase>=29&&phase<99) {
            int move=phase-29;
            if(move==0){mc.options.keyUp.setDown(true);movementPhase=0;transitionStart=SourceSwordPose.transitionSamples;}
            if(move==14){mc.options.keyUp.setDown(false);mc.options.keyDown.setDown(true);}
            if(move==28){mc.options.keyDown.setDown(false);mc.options.keyUp.setDown(true);mc.options.keySprint.setDown(true);}
            if(move==42){mc.options.keyUp.setDown(false);mc.options.keySprint.setDown(false);mc.player.setSprinting(false);mc.options.keyLeft.setDown(true);}
            if(move==52){mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(true);}
            if(move==62){mc.options.keyRight.setDown(false);server(mc,p->{p.teleportTo(.5,80,.5);p.setYRot(180);p.setXRot(0);p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);});}
            if(move==8||move==22||move==36||move==48||move==58) {
                var sample=SourceSwordPose.sample(mc.player,0);var debug=SourceSwordPose.debug(mc.player);
                check(sample!=null&&debug!=null&&debug.mode().equals("locomotion"),"actual movement selects original cycles "+move);
                check(debug.speed()>1&&debug.clips().stream().allMatch(c->c.startsWith("native.")),"source speed selection "+move);
                check(sample.clip().sample("weapon.position",sample.time())!=null,"moving original socket offset "+move);
                if(move==8||move==36)check(debug.forward()>.8,"forward root trajectory mapping");
                if(move==22)check(debug.forward()<-.8,"backward root trajectory mapping");
                if(move==48)check(debug.left()>.8,"left root trajectory mapping");
                if(move==58)check(debug.left()<-.8,"right root trajectory mapping");
                if(move==36)check(mc.player.isSprinting()&&debug.speed()>4.4,"actual sprint speed selects original run cycle");
                if(move==8)movementPhase=debug.phase();
                Destiny2Mod.LOGGER.info("[SourceSwordSmoke] LOCOMOTION_PASS {} input={} speed={} phase={} sources={}",id,move,debug.speed(),debug.phase(),debug.clips());
                capture(mc,id+"-move-"+move);
            }
            if(move==10){SourceSwordPose.sample(mc.player,0);check(Math.abs(SourceSwordPose.debug(mc.player).phase()-movementPhase)>.005,"original movement cycle advances with distance");}
            if(move==68){
                SourceSwordPose.sample(mc.player,0);check(SourceSwordPose.debug(mc.player).mode().equals("standing"),"stop returns to selected original standing cycle");
                check(SourceSwordPose.transitionSamples>transitionStart,"original sampled-pose changeover actually used");
            }
            return;
        }
        if(phase>=99)phase-=70;
        // Keep standing captures clear. Spawn the damage fixture immediately
        // before the first real input; its helmet prevents unrelated sun damage.
        if(phase==29)server(mc,p->p.serverLevel().addFreshEntity(target));
        if(phase==30)mc.options.keyAttack.setDown(true);
        if(phase==32)mc.options.keyAttack.setDown(false);
        if(phase>=34&&phase<57){
            var state=SourceSwordInput.state(mc.player);var sample=SourceSwordPose.sample(mc.player,0);
            if(state!=null&&state.action().startsWith("light")){
                lightSeen=true;check(sample!=null,"accepted light has source pose");
                var rotation=sample.clip().sample("weapon.rotation",sample.time());check(rotation!=null,"source socket channel");
                if(phase==34)poseStart=rotation[0];if(Math.abs(rotation[0]-poseStart)>.5)poseAdvanced=true;
            }
        }
        if(phase==42)capture(mc,id+"-light");
        if(phase==64)server(mc,p->{
            check(AmmoEconomy.count(p.getMainHandItem())==11,"light consumes reserve exactly once "+id);
            check(target.getHealth()<200,"actual server source sweep damages target "+id);damageVerified=true;
            Destiny2Mod.LOGGER.info("[SourceSwordSmoke] SERVER_LIGHT_PASS {} ammo={} targetHealth={}",id,AmmoEconomy.count(p.getMainHandItem()),target.getHealth());
        });
        if(phase==70)com.atlanticpho.destiny2mod.client.AbilityClient.MELEE.setDown(true);
        if(phase==92){
            var state=SourceSwordInput.state(mc.player);guardSeen=state!=null&&state.guarding();
            check(guardSeen,"held C guard synchronized");check(state.energy()<1&&state.energy()>0,"original guard drain reaches material input");capture(mc,id+"-guard");
        }
        if(phase==93)com.atlanticpho.destiny2mod.client.AbilityClient.MELEE.setDown(false);
        if(phase==96){check(!SourceSwordInput.state(mc.player).guarding(),"releasing C ends guard");mc.options.keyUse.setDown(true);}
        if(phase>=100&&phase<120){var state=SourceSwordInput.state(mc.player);heavySeen|=state!=null&&state.action().contains("heavy");}
        if(phase==108)capture(mc,id+"-heavy");
        if(phase==136){mc.options.keyUse.setDown(false);server(mc,p->{check(AmmoEconomy.count(p.getMainHandItem())==10,"RMB-heavy consumes exactly once");heavyAmmoVerified=true;});}
        if(phase==139)com.atlanticpho.destiny2mod.client.AbilityClient.MELEE.setDown(true);
        if(phase==142){server(mc,p->{p.getInventory().selected=1;p.inventoryMenu.broadcastChanges();});mc.player.getInventory().selected=1;}
        if(phase==155){
            check(!SourceSwordPose.active(mc.player),"holster releases native pose");check(SourceSwordInput.state(mc.player)==null,"holster invalidates previous action instance");
            check(mc.options.getCameraType()==CameraType.FIRST_PERSON,"holster restores previous camera");
            check(mc.player.getMainHandItem().getItem() instanceof com.atlanticpho.destiny2mod.item.GunItem
                &&!(mc.player.getMainHandItem().getItem() instanceof SourceSwordItem),"switch back to firearm");
            check(!SourceSwordInput.holding(),"firearm does not consume sword input bindings");
            check(com.atlanticpho.destiny2mod.client.AbilityClient.swordGuardIcon(mc.player)==null,"non-sword restores class melee icon");
            com.atlanticpho.destiny2mod.client.AbilityClient.MELEE.setDown(false);
            check(lightSeen&&heavySeen&&guardSeen&&poseAdvanced&&damageVerified&&heavyAmmoVerified,"all real input and server checks");
            check(SourceSwordPose.heldDraws>drawStart,"actual source socket rendered");
            check(SourceSwordPose.transitionSamples>transitionStart,"action and movement transitions sampled");
            Destiny2Mod.LOGGER.info("[SourceSwordSmoke] ITEM_PASS {} draws={} poseAdvanced={} locomotion=true transitions=true damage=true ammo=true guard=true heavy=true",id,SourceSwordPose.heldDraws-drawStart,poseAdvanced);
        }
        if(phase>=156){
            int actorStep=phase-156,finish=weapon==1?154:94;
            if(actorStep<=finish){trajectory(mc,id,actorStep);return;}
            if(entityStop(mc,id,actorStep-finish-1)){weapon++;tick=0;}return;
        }
        check(phase<240,"sword cycle timeout");
    }
    private static void startActor(net.minecraft.server.level.ServerPlayer player,String key,boolean heavy) {
        var action=SourceSwordCombat.profile(player.getMainHandItem()).actions.get(key);
        actorOrigin=player.position();actorYaw=player.getYRot();actorExpected=action.actorTrajectory.sample(action.durationSeconds)[0];
        check(SourceSwordCombat.attack(player,heavy),"actor test accepts "+key);
    }
    private static void completeActor(net.minecraft.server.level.ServerPlayer player,String id,boolean wall) {
        var motion=SourceSwordCombat.actorMotion(player);check(motion!=null,"server actor accounting");
        Destiny2Mod.LOGGER.info("[SourceSwordSmoke] ACTOR_MEASURE {} wall={} expected={} requested={} travelled={} position={} collider={}",
            id,wall,actorExpected,motion.requested(),motion.travelled(),player.position(),player.getBoundingBox());
        check(Math.abs(motion.requested().horizontalDistance()-actorExpected)<2e-6,"full original cumulative distance "+id);
        double actual=motion.travelled().horizontalDistance();
        if(wall) {
            check(actual>2.1&&actual<2.21&&actual<actorExpected-1,"wall truncates original movement "+id);
            check(player.getBoundingBox().minZ>=-2-1e-6,"actual server collider stays outside wall "+id);
            check(player.serverLevel().noCollision(player,player.getBoundingBox()),"actor collision result is clear "+id);
            actorWallVerified=true;
        } else {
            check(Math.abs(actual-actorExpected)<2e-5,"free actor moves source distance "+id);
            double yaw=Math.toRadians(actorYaw);
            var expected=actorOrigin.add(-Math.sin(yaw)*actorExpected,0,Math.cos(yaw)*actorExpected);
            check(player.position().subtract(expected).horizontalDistance()<.02,"source +X maps to actual facing "+id);
            actorFreeVerified=true;
        }
        Destiny2Mod.LOGGER.info("[SourceSwordSmoke] ACTOR_{}_PASS {} source={}m actual={}m sourceSeconds={} yaw={} position={}",wall?"WALL":"FREE",id,actorExpected,actual,motion.sourceSeconds(),motion.startYaw(),player.position());
    }
    private static boolean trajectory(Minecraft mc,String id,int step) {
        if(step==0) {
            mc.player.getInventory().selected=0;
            server(mc,p->{
                if(target!=null)target.discard();
                p.getInventory().selected=0;p.inventoryMenu.broadcastChanges();
                p.getMainHandItem().set(ModDataComponents.GUN_RESERVE.get(),20);
                p.connection.teleport(.5,80,.5,weapon==0?180:weapon==1?90:0,0);
                p.connection.resetPosition();p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            });
        }
        if(step==6)server(mc,p->startActor(p,"light_1",false));
        if(step==36)server(mc,p->completeActor(p,id,false));
        if(step==40) {
            check(actorFreeVerified,"server free actor check completed");
            double yaw=Math.toRadians(actorYaw);var expected=actorOrigin.add(-Math.sin(yaw)*actorExpected,0,Math.cos(yaw)*actorExpected);
            check(mc.player.position().subtract(expected).horizontalDistance()<.08,"owning client retains authoritative source endpoint "+id);
            capture(mc,id+"-actor-free");
        }
        if(step==42)server(mc,p->{
            for(int x=-3;x<=3;x++)for(int y=80;y<84;y++)p.serverLevel().setBlockAndUpdate(new BlockPos(x,y,-3),Blocks.SMOOTH_STONE.defaultBlockState());
            p.connection.teleport(.5,80,.5,180,0);p.connection.resetPosition();p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        });
        if(step==46)server(mc,p->startActor(p,"heavy",true));
        if(step==76)server(mc,p->completeActor(p,id,true));
        if(step==80) {
            check(actorWallVerified,"server wall check completed");
            check(mc.player.getBoundingBox().minZ>=-2-.01&&mc.player.getZ()<-1.6,"owning client receives actual wall collision "+id);
            capture(mc,id+"-actor-wall");
        }
        if(step==82)server(mc,p->{
            for(int x=-3;x<=3;x++)for(int y=80;y<84;y++)p.serverLevel().setBlockAndUpdate(new BlockPos(x,y,-3),Blocks.AIR.defaultBlockState());
            p.connection.teleport(.5,80,.5,180,0);p.connection.resetPosition();p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            startActor(p,"light_1",false);
        });
        if(step==84) {
            mc.player.getInventory().selected=1;
            server(mc,p->{p.getInventory().selected=1;p.inventoryMenu.broadcastChanges();cancelOrigin=p.position();});
        }
        if(step==90)server(mc,p->{
            check(SourceSwordCombat.actorMotion(p)==null,"switch cancels source actor state "+id);
            check(p.position().subtract(cancelOrigin).horizontalDistance()<.02,"cancelled trajectory never resumes "+id);
            actorCancelVerified=true;Destiny2Mod.LOGGER.info("[SourceSwordSmoke] ACTOR_CANCEL_PASS {} position={}",id,p.position());
        });
        if(step==94) {
            check(actorCancelVerified&&!SourceSwordPose.active(mc.player),"owning client holster cancellation "+id);
            check(mc.options.getCameraType()==CameraType.FIRST_PERSON,"cancel fixture restores first-person before next sword");
            if(weapon!=1)return true;
            mc.player.getInventory().selected=0;
            server(mc,p->{p.getInventory().selected=0;p.inventoryMenu.broadcastChanges();p.connection.teleport(.5,80,.5,180,0);p.connection.resetPosition();});
        }
        if(step==100)server(mc,p->SourceSwordCombat.guard(p,true));
        if(step==104)server(mc,p->startActor(p,"powered_heavy",true));
        if(step==144)server(mc,p->{
            check(actorExpected>6.7,"original powered heavy must not become a fixed dash");completeActor(p,id+"-powered-heavy",false);actorPoweredVerified=true;
            SourceSwordCombat.guard(p,false);
        });
        if(step==148) {
            check(actorPoweredVerified,"chainsaw source powered-heavy accounting");
            check(Math.abs(mc.player.getZ()-(actorOrigin.z-actorExpected))<.08,"owning client original powered-heavy 6.783605m endpoint");
            capture(mc,id+"-actor-powered-heavy");
            // Finish the powered test with a real holster transition. Starting
            // the next fixture while still holding a sword and forcibly setting
            // first person bypasses the camera controller's equip transition.
            equipWait=0;mc.player.getInventory().selected=1;
            server(mc,p->{p.getInventory().selected=1;p.inventoryMenu.broadcastChanges();});
        }
        if(step==154) {
            if(SourceSwordPose.active(mc.player)||SourceSwordInput.state(mc.player)!=null
                    ||mc.options.getCameraType()!=CameraType.FIRST_PERSON) {
                check(++equipWait<100,"powered fixture waits for actual holster/camera synchronization");tick--;return false;
            }
            return true;
        }
        check(step<160,"actor client timeout");return false;
    }
    private static net.minecraft.world.scores.PlayerTeam fixtureTeam(net.minecraft.server.level.ServerPlayer player,String name) {
        var scoreboard=player.getScoreboard();var team=scoreboard.getPlayerTeam(name);
        if(team==null)team=scoreboard.addPlayerTeam(name);
        team.setCollisionRule(net.minecraft.world.scores.Team.CollisionRule.NEVER);return team;
    }
    private static void restoreTeam(net.minecraft.server.level.ServerPlayer player) {
        if(!playerTeamChanged)return;
        var scoreboard=player.getScoreboard();var current=player.getTeam();
        if(current!=null)scoreboard.removePlayerFromTeam(player.getScoreboardName(),current);
        if(originalTeam!=null) {
            var previous=scoreboard.getPlayerTeam(originalTeam);
            if(previous!=null)scoreboard.addPlayerToTeam(player.getScoreboardName(),previous);
        }
        playerTeamChanged=false;originalTeam=null;
    }
    private static void clearEntityFixtures(net.minecraft.server.level.ServerPlayer player) {
        restoreTeam(player);
        if(stepFixturePlaced) {
            player.serverLevel().setBlockAndUpdate(new BlockPos(0,80,-1),Blocks.AIR.defaultBlockState());stepFixturePlaced=false;
        }
        for(var fixture:entityFixtures) {
            var team=fixture.getTeam();if(team!=null)player.getScoreboard().removePlayerFromTeam(fixture.getScoreboardName(),team);
            fixture.discard();
        }
        entityFixtures.clear();entityTarget=farEntityTarget=null;
    }
    private static FixtureZombie fixture(net.minecraft.server.level.ServerPlayer player,double x,double y,double z,float health,boolean ally) {
        var mob=new FixtureZombie(player.serverLevel());mob.setNoAi(true);mob.setNoGravity(true);mob.setSilent(true);mob.addTag("D2SwordSmoke");
        mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(200);mob.setHealth(health);
        mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
        mob.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(net.minecraft.world.item.Items.IRON_HELMET));
        mob.setPos(x,y,z);mob.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        var team=fixtureTeam(player,ally?"D2SwordSmokeAlly":"D2SwordSmokeEnemy");
        if(ally&&!playerTeamChanged) {
            originalTeam=player.getTeam()==null?null:player.getTeam().getName();playerTeamChanged=true;
            player.getScoreboard().addPlayerToTeam(player.getScoreboardName(),team);
        }
        player.getScoreboard().addPlayerToTeam(mob.getScoreboardName(),team);
        player.serverLevel().addFreshEntity(mob);entityFixtures.add(mob);return mob;
    }
    private static void prepareEntityCase(net.minecraft.server.level.ServerPlayer player,String name) {
        clearEntityFixtures(player);if(target!=null)target.discard();
        player.getInventory().selected=0;player.getMainHandItem().set(ModDataComponents.GUN_RESERVE.get(),20);
        player.inventoryMenu.broadcastChanges();player.connection.teleport(.5,80,.5,180,0);player.connection.resetPosition();
        player.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);SourceSwordCombat.guard(player,false);
        if(name.equals("NEAREST"))farEntityTarget=fixture(player,.5,80,-1.30,200,false);
        if(name.equals("BLADE")) {
            var action=SourceSwordCombat.profile(player.getMainHandItem()).actions.get("light_1");
            var contact=action.contacts.stream().filter(c->c.timeSeconds>=.04).findFirst().orElseThrow();
            var point=contact.sweep[3];var actor=action.actorTrajectory.sample(contact.timeSeconds);
            entityTarget=fixture(player,.5-point[0]-actor[1],Math.max(80,80+point[1]-.8+actor[2]),.5-point[2]-actor[0],200,false);
            check(entityTarget.getBoundingBox().minX>player.getBoundingBox().maxX+.25,"blade fixture is outside the actor body lane");
        } else if(name.equals("MOVING")) {
            entityTarget=fixture(player,1.35,80,-1.9,200,false);movingStart=entityTarget.position();
        } else if(name.equals("STEP")) {
            // Native forward .143292 -> .286585 crosses the slab's z=0 edge.
            // The enemy clips that same world-step at forward .25. A proportional
            // rollback of vanilla's +.5 Y would embed the player in this slab.
            player.serverLevel().setBlockAndUpdate(new BlockPos(0,80,-1),Blocks.SMOOTH_STONE_SLAB.defaultBlockState()
                .setValue(net.minecraft.world.level.block.SlabBlock.TYPE,net.minecraft.world.level.block.state.properties.SlabType.BOTTOM));
            stepFixturePlaced=true;entityTarget=fixture(player,.5,80.5,-.35,200,false);
        } else entityTarget=fixture(player,.5,80,-1.25,name.equals("LETHAL")?1:200,name.equals("ALLY"));
        check(com.atlanticpho.destiny2mod.ability.MeleeCombat.enemy(player,entityTarget)!=name.equals("ALLY"),"fixture enemy/ally qualification "+name);
        entityPrepared=true;
    }
    private static void verifyEntityCase(net.minecraft.server.level.ServerPlayer player,String id,String name) {
        var motion=SourceSwordCombat.actorMotion(player);check(motion!=null,"entity source accounting "+name);
        double expected=SourceSwordCombat.profile(player.getMainHandItem()).actions.get("light_1").actorTrajectory.sample(60)[0];
        double travelled=motion.travelled().horizontalDistance();
        check(Math.abs(motion.requested().horizontalDistance()-expected)<2e-6,"entity stop preserves full source clock/request accounting "+name);
        check(motion.sourceSeconds()>1.23,"entity stop completes original action clock "+name);
        if(name.equals("ALLY")) {
            check(!motion.stopped(),"friendly entity must not latch actor stop "+id);
            check(Math.abs(travelled-expected)<2e-5,"friendly entity preserves original free distance "+id);
            check(entityTarget.getHealth()==200,"friendly entity takes no sword damage "+id);
            check(player.getZ()<entityTarget.getBoundingBox().minZ-.3,"friendly fixture does not block passage "+id);
        } else {
            check(motion.stopped()&&motion.stopEntityId()==entityTarget.getId(),"enemy latches the correct nearest stop identity "+id+" "+name);
            check(motion.stopPosition()!=null&&motion.stopSourceSeconds()<motion.sourceSeconds(),"enemy latch records an earlier source sample "+name);
            check(travelled<expected-.25,"enemy truncates remaining original actor distance "+name);
            if(!name.equals("FORWARD_INPUT"))check(player.position().subtract(motion.stopPosition()).horizontalDistance()<.02,"stopped actor never resumes through remaining clip "+name);
            if(!name.equals("STEP"))check(entityTarget.getHealth()<200,"original blade damages stopped enemy "+id+" "+name);
            if(name.equals("BLADE"))check(motion.stopReason().equals("CONTACT"),"off-lane enemy stops on native blade contact");
            else check(!player.getBoundingBox().deflate(1e-5).intersects(entityTarget.getBoundingBox().deflate(1e-5)),"player collider never penetrates enemy "+name);
            if(name.equals("LETHAL"))check(!entityTarget.isAlive()&&entityTarget.getHealth()<=0,"lethal hit keeps the stop latch after enemy death");
            if(name.equals("MOVING"))check(entityTarget.position().distanceTo(movingStart)>.8,"enemy actually moves during attack");
            if(name.equals("NEAREST"))check(farEntityTarget!=null&&farEntityTarget.getId()<entityTarget.getId(),"far candidate was registered before near candidate");
            if(name.equals("STEP")) {
                check(motion.maximumWorldStepHeight()>=.49,"source movement actually triggers the half-block world step "+id);
                check(motion.unsafeWorldCandidates()>=1,"half-step body fraction exercises unsafe world rollback "+id);
                check(player.serverLevel().noCollision(player,player.getBoundingBox()),"stopped step actor is outside all world blocks "+id);
                check(entityTarget.getY()==80.5,"enemy stands on the half slab "+id);
                Destiny2Mod.LOGGER.info("[SourceSwordSmoke] ENTITY_STEP_EVIDENCE {} maximumWorldStepHeight={} unsafeWorldCandidates={} actorY={} targetY={} worldClear=true",
                    id,motion.maximumWorldStepHeight(),motion.unsafeWorldCandidates(),player.getY(),entityTarget.getY());
            }
        }
        entityResult=new EntityResult(name,entityTarget.getId(),motion.stopped(),motion.stopEntityId(),motion.stopReason(),player.position(),motion.stopPosition(),motion.sourceSeconds(),travelled,expected,entityTarget.getHealth());
        Destiny2Mod.LOGGER.info("[SourceSwordSmoke] ENTITY_{}_PASS {} target={} stopped={} stopId={} reason={} sourceSeconds={} stopSourceSeconds={} source={}m travelled={}m position={} latch={} health={}",
            name,id,entityTarget.getId(),motion.stopped(),motion.stopEntityId(),motion.stopReason(),motion.sourceSeconds(),motion.stopSourceSeconds(),expected,travelled,player.position(),motion.stopPosition(),entityTarget.getHealth());
        try {
            var directory=java.nio.file.Path.of(System.getProperty("destiny2mod.swordEntityStopEvidence","E:/destiny2mod-workspace/research/runs/weapon-followup-20261007/sword-entity-stop"));
            java.nio.file.Files.createDirectories(directory);
            var row=new java.util.LinkedHashMap<String,Object>();row.put("weapon",id);row.put("case",name);row.put("target",entityTarget.getId());row.put("stopped",motion.stopped());row.put("stop_id",motion.stopEntityId());row.put("reason",motion.stopReason());row.put("source_seconds",motion.sourceSeconds());row.put("stop_source_seconds",motion.stopSourceSeconds());row.put("source_metres",expected);row.put("travelled_metres",travelled);row.put("player_position",new double[]{player.getX(),player.getY(),player.getZ()});row.put("target_health",entityTarget.getHealth());
            row.put("maximum_world_step_height",motion.maximumWorldStepHeight());row.put("unsafe_world_candidates",motion.unsafeWorldCandidates());
            row.put("world_collision_clear",player.serverLevel().noCollision(player,player.getBoundingBox()));row.put("target_y",entityTarget.getY());
            java.nio.file.Files.writeString(directory.resolve("client-cases.jsonl"),new com.google.gson.Gson().toJson(row)+"\n",java.nio.file.StandardOpenOption.CREATE,java.nio.file.StandardOpenOption.APPEND);
        } catch(java.io.IOException error){throw new AssertionError("Entity-stop evidence",error);}
    }
    private static boolean entityStop(Minecraft mc,String id,int step) {
        int index=step/56,phase=step%56;
        if(index>=ENTITY_CASES.length) {
            if(phase==0) {
                equipWait=0;mc.options.keyUp.setDown(false);mc.player.getInventory().selected=1;
                server(mc,p->{clearEntityFixtures(p);p.getInventory().selected=1;p.inventoryMenu.broadcastChanges();});
            }
            if(phase<6)return false;
            if(SourceSwordPose.active(mc.player)||SourceSwordInput.state(mc.player)!=null||mc.options.getCameraType()!=CameraType.FIRST_PERSON) {
                check(++equipWait<100,"entity fixture waits for real holster synchronization");tick--;return false;
            }
            return true;
        }
        String name=ENTITY_CASES[index];
        if(phase==0) {
            entityPrepared=false;entityResult=null;equipWait=0;mc.options.keyUp.setDown(false);mc.player.getInventory().selected=0;
            server(mc,p->prepareEntityCase(p,name));
        }
        if(phase==8) {
            if(!entityPrepared||!(mc.player.getMainHandItem().getItem() instanceof SourceSwordItem)) {
                check(++equipWait<100,"entity fixture waits for equipment "+name);tick--;return false;
            }
            server(mc,p->startActor(p,"light_1",false));
            if(name.equals("FORWARD_INPUT"))mc.options.keyUp.setDown(true);
        }
        if(name.equals("MOVING")&&phase>=9&&phase<=11)server(mc,p->{
            entityTarget.move(net.minecraft.world.entity.MoverType.SELF,new net.minecraft.world.phys.Vec3(-.3,0,0));entityTarget.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        });
        if(name.equals("FORWARD_INPUT")&&phase==26)mc.options.keyUp.setDown(false);
        if(phase==36)server(mc,p->verifyEntityCase(p,id,name));
        if(phase==40) {
            check(entityResult!=null,"server entity result synchronized "+name);
            check(mc.player.position().subtract(entityResult.playerPosition()).horizontalDistance()<.08,"owning client matches stopped server actor "+name);
            var sample=SourceSwordPose.sample(mc.player,0);check(sample!=null,"original pose remains after enemy stop "+name);
            capture(mc,id+"-entity-"+name.toLowerCase(java.util.Locale.ROOT));
        }
        return false;
    }
    private static void capture(Minecraft mc,String name){
        try{var folder=mc.gameDirectory.toPath().resolve("screenshots/source-swords");java.nio.file.Files.createDirectories(folder);
            try(var image=net.minecraft.client.Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(folder.resolve(name+".png"));}
        }catch(java.io.IOException error){throw new AssertionError(error);}
    }
    private SourceSwordClientSmoke(){}
}
