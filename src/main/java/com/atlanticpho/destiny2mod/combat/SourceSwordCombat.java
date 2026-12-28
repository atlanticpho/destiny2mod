package com.atlanticpho.destiny2mod.combat;

import com.atlanticpho.destiny2mod.ability.MeleeCombat;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.item.AmmoEconomy;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.item.SourceSwordItem;
import com.atlanticpho.destiny2mod.network.SourceSwordPackets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Server-authoritative imported sword actions. Input packets contain no damage,
 * target, timing, ammunition or clip values. All of those come from the held item. */
@EventBusSubscriber(modid = "destiny2mod")
public final class SourceSwordCombat {
    private static final Map<UUID, State> STATES = new HashMap<>();
    private static final class State {
        final ItemStack stack;
        final String instance;
        final int slot;
        final net.minecraft.world.level.Level level;
        final SourceSwordProfile profile;
        double energy, lastTick, lastSpent, guardStarted, lastCompleted, lastSentEnergy;
        long lastEnergySync;
        SourceSwordPackets.State snapshot;
        boolean guardHeld, guarding;
        String chain = "", actionKey;
        int combo;
        SourceSwordProfile.Action action;
        // A source input window may outlive the clip. No pose, hit or audio is extended.
        SourceSwordProfile.Action completed;
        String completedKey;
        SourceSwordTimeline timeline;
        SourceSwordTimeline soundTimeline;
        PendingInput pending;
        SourceSwordProfile.FollowUp pendingFollowUp;
        double pendingTransition;
        double pendingReceived;
        FollowUpTransition transition;
        boolean actionAirborne;
        double timeScale=1;
        double actionStarted,actorTime;
        float actorYaw;
        float contactYaw;
        Vec3 contactOrigin;
        Vec3 actorRequested=Vec3.ZERO,actorTravelled=Vec3.ZERO;
        Vec3 motionOrigin,stopPosition;
        boolean actorStopped;
        int stopEntityId=-1;
        double stopSourceSeconds;
        double maximumWorldStepHeight;
        int unsafeWorldCandidates;
        String stopReason;
        ShotContext shot;
        SourceSwordDamageInstances damageInstances;
        final java.util.Set<Integer> hitEntities = new java.util.HashSet<>();
        State(ServerPlayer player, SourceSwordProfile profile) {
            stack = player.getMainHandItem(); instance = ShotContext.ensureWeaponId(stack);
            slot = player.getInventory().selected; level = player.level(); this.profile = profile;
            energy = profile.guard == null ? 0 : profile.guard.energyCapacity;
            lastTick = now(player); lastSpent = lastTick - (profile.guard == null ? 0 : profile.guard.rechargeDelaySeconds);
            lastCompleted = -Double.MAX_VALUE;
            var saved = stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.EMPTY).copyTag().getCompound("d2_source_sword_energy");
            if (profile.guard != null && saved.contains("value") && Double.isFinite(saved.getDouble("value"))) {
                energy = Math.clamp(saved.getDouble("value"),0,profile.guard.energyCapacity);
                if (saved.getString("dimension").equals(level.dimension().location().toString())
                        && Double.isFinite(saved.getDouble("sample")) && saved.getDouble("sample") <= lastTick
                        && Double.isFinite(saved.getDouble("spent"))) {
                    lastSpent = Math.min(lastTick,saved.getDouble("spent"));
                    double recharge = Math.max(0,lastTick - Math.max(saved.getDouble("sample"),lastSpent+profile.guard.rechargeDelaySeconds));
                    energy = Math.min(profile.guard.energyCapacity,energy+recharge*profile.guard.rechargePerSecond
                        * com.atlanticpho.destiny2mod.perk.NativePerkStats.ratio(stack,"sword_regen")*(1+.005*com.atlanticpho.destiny2mod.perk.SharedPerkEffects.stat(stack,"3022301683")));
                } else lastSpent = lastTick;
            }
        }
    }

    /** One follow-up with the context when clicked; no attack backlog. */
    private record PendingInput(boolean heavy, boolean guarded, boolean airborne, double guardStarted,String actionOverride) { }

    public static SourceSwordProfile profile(ItemStack stack) {
        if (!(stack.getItem() instanceof SourceSwordItem)) return null;
        return GunDataAccess.gunData(stack).map(d -> d.getSourceSword()).orElse(null);
    }
    private static double now(ServerPlayer player) { return player.level().getGameTime() / 20.0; }
    private static boolean available(ServerPlayer player) {
        return player.isAlive() && !player.isSpectator() && !player.isPassenger()
            && !(player.getVehicle() instanceof com.atlanticpho.destiny2mod.mobility.SparrowEntity)
            && player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.ARC_BUSY.get()) <= 0
            && player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.SUPER_ACTIVE.get()) <= 0;
    }
    private static boolean valid(ServerPlayer player, State state) {
        return available(player) && player.level() == state.level
            && player.getMainHandItem() == state.stack && player.getInventory().selected == state.slot
            && ShotContext.weaponId(state.stack).equals(state.instance)
            && profile(state.stack) == state.profile;
    }
    private static State state(ServerPlayer player) {
        var current = STATES.get(player.getUUID());
        if (current != null && !valid(player, current)) { clear(player); current = null; }
        if (current == null && available(player)) {
            var profile = profile(player.getMainHandItem());
            if (profile != null) {
                current = new State(player, profile); STATES.put(player.getUUID(), current);
                current.lastSentEnergy = current.energy;
                emit(player, current, "idle", 0, false);
            }
        }
        return current;
    }

    public static void guard(ServerPlayer player, boolean held) {
        if(held&&PraxicBladeCombat.committed(player))return;
        var state = state(player); if (state == null) return;
        advance(player, state);
        if (!valid(player, state)) return;
        if (held && state.profile.guard == null) return;
        if (held && !state.guardHeld) state.guardStarted = now(player);
        state.guardHeld = held;
        updateGuard(player, state);
    }

    /** Heavy is an independent input. Guarded light remains a light attack,
     * allowing source-defined revved light chains without forcing a heavy. */
    public static boolean attack(ServerPlayer player, boolean heavy) {
        if(PraxicBladeCombat.committed(player)){PraxicBladeCombat.recall(player);return true;}
        var state = state(player); if (state == null) return false;
        advance(player, state);
        if (!valid(player, state) || IGunOperator.fromLivingEntity(player).getSynDrawCoolDown() > 0) return false;
        var request = new PendingInput(heavy,state.guardHeld,!player.onGround(),state.guardStarted,null);
        if (state.timeline != null) {
            state.pending=request;
            state.pendingReceived=now(player);
            state.pendingFollowUp=followUp(player,state,request);
            if(state.pendingFollowUp!=null&&selectAttack(player,state,request,state.pendingFollowUp)==null)state.pendingFollowUp=null;
            if(state.pendingFollowUp!=null) {
                state.pendingTransition=state.pendingFollowUp.deadline(state.actionStarted,state.timeScale,now(player));
                advance(player,state);
            }
            return true;
        }
        if(state.completed!=null&&!state.guarding&&!state.actionAirborne&&!request.airborne){
            double received=now(player);
            double elapsed=(received-state.actionStarted)/state.timeScale;
            for(var window:state.completed.followUps){
                if(!window.input.equals(heavy?"heavy":"light")||!window.accepts(elapsed)
                        ||window.transitionSeconds>elapsed)continue;
                state.pendingReceived=received;
                state.pendingTransition=received;
                if(startAttack(player,state,request,window))return true;
            }
        }
        return startAttack(player,state,request);
    }

    /** Only the fixed Praxic controller may request its owned throw actions;
     * packets cannot supply an arbitrary action key or ammunition cost. */
    public static boolean praxicAction(ServerPlayer player,String action){
        if(!RenegadesExotics.is(player.getMainHandItem(),RenegadesExotics.PRAXIC))return false;
        var state=state(player);if(state==null)return false;advance(player,state);
        if(!valid(player,state)||state.timeline!=null||!state.profile.actions.containsKey(action))return false;
        return startAttack(player,state,new PendingInput(true,false,!player.onGround(),0,action));
    }

    private static SourceSwordProfile.FollowUp followUp(ServerPlayer player,State state,PendingInput request) {
        if(state.actionAirborne||request.airborne||!player.onGround()||state.profile.followUpPolicy==null)return null;
        String input=request.heavy?"heavy":"light";
        double elapsed=(now(player)-state.actionStarted)/state.timeScale;
        return state.action.followUps.stream().filter(w->input.equals(w.input)&&w.accepts(elapsed)).findFirst().orElse(null);
    }

    private record AttackSelection(String chain,int index,boolean guarded,boolean continued,
            String key,SourceSwordProfile.Action action,double exoticCost) { }

    /** Side-effect-free preflight permits a failed transition to retain its old action. */
    private static AttackSelection selectAttack(ServerPlayer player,State state,PendingInput request,
            SourceSwordProfile.FollowUp follow) {
        if (!valid(player,state) || IGunOperator.fromLivingEntity(player).getSynDrawCoolDown() > 0) return null;
        if(follow!=null&&(state.actionAirborne||request.airborne||!player.onGround()))return null;
        boolean heavy = request.heavy;
        boolean activeCombo = follow!=null||now(player) - state.lastCompleted <= state.profile.comboResetSeconds;
        boolean guarded = com.atlanticpho.destiny2mod.perk.ExoticSwordEffects.revved(
            state.stack,request.guarded,state.energy,activeCombo);
        String input = heavy ? "heavy" : "light";
        List<String> contextKeys = List.of(
            (request.airborne ? "air_" : "") + (guarded ? "guarded_" : "") + input,
            guarded ? "guarded_" + input : input, input);
        String contextChain=contextKeys.stream().filter(state.profile.chains::containsKey).findFirst().orElse(null);
        if(follow!=null&&!follow.nextChain.equals(contextChain))return null;
        String chain = contextChain;
        if (chain == null) return null;
        if(follow!=null) {
            boolean nextGuarded=chain.startsWith("guarded_");
            if(nextGuarded&&!guarded)return null;
            guarded=nextGuarded;
        }
        var choices = state.profile.chains.get(chain);
        boolean continued=chain.equals(state.chain) && activeCombo;
        int index = follow!=null?choices.indexOf(follow.nextAction):continued ? state.combo % choices.size() : 0;
        if(index<0)return null;
        String key = request.actionOverride!=null?request.actionOverride:choices.get(index);
        var action = state.profile.actions.get(key);
        if(action==null)return null;
        double exoticCost=com.atlanticpho.destiny2mod.perk.ExoticSwordEffects.energyCost(state.stack,guarded,heavy,
            state.profile.guard==null?0:state.profile.guard.energyCapacity,state.energy);
        if (state.energy < Math.max(action.minimumEnergy, Math.max(action.energyCost,exoticCost))
                ||com.atlanticpho.destiny2mod.perk.ExoticSwordEffects.lament(state.stack)&&guarded&&state.energy<=0
                || action.minimumGuardSeconds > 0 && (!request.guarded
                    || now(player) - request.guardStarted < action.minimumGuardSeconds)) return null;
        if (!player.getAbilities().instabuild && AmmoEconomy.count(state.stack) < action.ammoCost) {
            // An empty entry is separate from an accepted combo or an exotic throw.
            if(follow!=null||request.actionOverride!=null)return null;
            chain=(request.airborne?"air_":"")+"empty_"+input;
            var empty=state.profile.chains.get(chain);
            if(empty==null)return null;
            key=empty.getFirst();
            action=state.profile.actions.get(key);
            if(action.ammoCost!=0||action.minimumEnergy>state.energy||action.energyCost>state.energy)return null;
            return new AttackSelection(chain,0,false,false,key,action,0);
        }
        return new AttackSelection(chain,index,guarded,continued,key,action,exoticCost);
    }

    private static boolean startAttack(ServerPlayer player,State state,PendingInput request) {
        return startAttack(player,state,request,null);
    }
    private static boolean startAttack(ServerPlayer player,State state,PendingInput request,SourceSwordProfile.FollowUp follow) {
        var selected=selectAttack(player,state,request,follow);if(selected==null)return false;
        var action=selected.action;boolean guarded=selected.guarded,continued=selected.continued,heavy=request.heavy;
        String chain=selected.chain,key=selected.key;int index=selected.index;double exoticCost=selected.exoticCost;
        // Handling is not sword swing speed. Only this action's bound native
        // timing stat and explicit sword-time modifiers can change its clock.
        double timeScale = com.atlanticpho.destiny2mod.perk.WeaponStats.multiplier(state.stack,"sword_attack_time")
            * (action.timingStat == null ? 1 : com.atlanticpho.destiny2mod.perk.NativePerkStats.ratio(state.stack,action.timingStat));
        if (timeScale <= 0 || !Double.isFinite(action.durationSeconds * timeScale)) return false;
        double started = now(player);
        var contacts = action.contactsAt(started,timeScale);
        var sounds = action.soundsAt(started,timeScale);
        state.transition=follow==null?null:new FollowUpTransition(state.action==null?state.completedKey:state.actionKey,key,
            Math.round(state.actionStarted*20),Math.round(state.pendingReceived*20),
            (long)Math.ceil(state.pendingTransition*20-1e-8),player.level().getGameTime(),
            follow.sourceWindow,state.timeScale,
            state.timeline==null?state.completed.contacts.size():state.timeline.consumed(),
            (state.action==null?state.completed:state.action).contacts.size());
        state.completed=null;state.completedKey=null;
        if(follow!=null)state.lastCompleted=started;
        if (action.ammoCost>0&&!player.getAbilities().instabuild) AmmoEconomy.consume(state.stack, action.ammoCost);
        double energyCost=Math.max(action.energyCost,exoticCost);
        double initialEnergy=state.energy;
        state.energy -= energyCost;
        if (energyCost > 0) state.lastSpent = started;
        if (energyCost > 0) persistEnergy(state);
        com.atlanticpho.destiny2mod.perk.ExoticSwordEffects.started(state.stack,guarded,heavy,continued,action.ammoCost>0);
        state.chain = chain; state.combo = index + 1;
        state.actionKey = key; state.action = action; state.actionAirborne=request.airborne;
        com.atlanticpho.destiny2mod.perk.SharedPerkEffects.fired(player,state.stack);
        var perkState=com.atlanticpho.destiny2mod.perk.SharedPerkEffects.state(state.stack);
        if(state.profile.guard!=null&&state.profile.guard.energyCapacity>0)
            com.atlanticpho.destiny2mod.perk.RollEffects.swordEnergy(state.stack,perkState,initialEnergy/state.profile.guard.energyCapacity);
        perkState.putBoolean("batch_x_powered_sword",action.ammoCost>0);
        perkState.putBoolean("batch_x_light_sword",!heavy&&action.ammoCost>0);
        state.stack.set(com.atlanticpho.destiny2mod.component.ModDataComponents.PERK_ACTIVE.get(),perkState);
        state.shot = ShotContext.capture(player, state.stack);
        state.damageInstances = com.atlanticpho.destiny2mod.perk.ExoticSwordEffects.instances(state.shot.weaponSnapshot());
        state.hitEntities.clear();
        PraxicBladeCombat.started(player,key,state.shot,action.durationSeconds*timeScale,state.profile.comboResetSeconds);
        state.timeline = contacts;
        state.timeScale=timeScale;
        state.actionStarted=started;state.actorTime=0;state.actorYaw=player.getYRot();
        state.contactOrigin=player.position();state.contactYaw=player.getYRot();
        state.actorRequested=Vec3.ZERO;state.actorTravelled=Vec3.ZERO;
        state.motionOrigin=player.position();state.actorStopped=false;state.stopEntityId=-1;
        state.stopPosition=null;state.stopSourceSeconds=0;state.stopReason=null;
        state.maximumWorldStepHeight=0;state.unsafeWorldCandidates=0;
        state.soundTimeline=sounds;
        state.guarding = false;
        player.setSprinting(false);
        emit(player, state, key, action.durationSeconds * timeScale, false);
        player.getInventory().setChanged(); player.inventoryMenu.broadcastChanges();
        advance(player, state); // Consume any source samples at time zero once.
        return true;
    }

    private static void advance(ServerPlayer player, State state) {
        if (!valid(player, state)) { clear(player); return; }
        double time = now(player), delta = Math.max(0, time - state.lastTick); state.lastTick = time;
        var guard = state.profile.guard;
        if (guard != null) {
            if (state.guarding && guard.energyPerSecond > 0) {
                if(delta>0)state.energy = Math.max(0, state.energy - delta * guard.energyPerSecond
                    * com.atlanticpho.destiny2mod.perk.NativePerkStats.ratio(state.stack,"sword_decay")); state.lastSpent = time;
            } else if (delta>0 && state.energy<guard.energyCapacity && state.timeline == null && time - state.lastSpent >= guard.rechargeDelaySeconds) {
                state.energy = Math.min(guard.energyCapacity, state.energy + delta * guard.rechargePerSecond * com.atlanticpho.destiny2mod.perk.RollEffects.cooling(state.stack)
                    * com.atlanticpho.destiny2mod.perk.NativePerkStats.ratio(state.stack,"sword_regen")*(1+.005*com.atlanticpho.destiny2mod.perk.SharedPerkEffects.stat(state.stack,"3022301683")));
            }
        }
        if (state.timeline != null) {
            // Owner movement packets and ordinary WASD physics do not treat
            // living mobs as solid either. Clip their horizontal displacement
            // during this action, retaining gravity and outward/sideways escape.
            clipOwnerMovement(player,state);
            var follow=state.pendingFollowUp;var pendingInput=state.pending;
            boolean transition=follow!=null&&pendingInput!=null&&time+1e-9>=state.pendingTransition
                &&selectAttack(player,state,pendingInput,follow)!=null;
            if(follow!=null&&time+1e-9>=state.pendingTransition&&!transition)state.pendingFollowUp=null;
            // Drain only the accepted old interval, even when this tick is late.
            // MC uses its action clock here; native +578 event offsets are not claimed.
            advanceSamples(player,state,transition?Math.min(time,state.pendingTransition):time);
            if(!valid(player,state)){clear(player);return;}
            if(transition) {
                state.pending=null;state.pendingFollowUp=null;
                if(startAttack(player,state,pendingInput,follow))return;
                // A contact callback may change ammo/energy/availability after
                // preflight. Retain the original activity and its remaining samples.
                if(!valid(player,state)){clear(player);return;}
                state.pending=pendingInput;
                advanceSamples(player,state,time);
                if(!valid(player,state)){clear(player);return;}
            }
            if (state.timeline.finished(time)) {
                if(state.profile.followUpPolicy!=null&&state.action.hasLateWindow()){
                    state.completed=state.action;
                    state.completedKey=state.actionKey;
                }
                state.timeline = null; state.soundTimeline=null; state.action = null; state.actionKey = null; state.shot = null; state.damageInstances = null;
                state.lastCompleted = time;
                var pending = state.pending; state.pending = null; state.pendingFollowUp=null;
                // Finish the original clock, then start the requested original
                // action in this tick. Its actor/hit latches are independent.
                if (pending == null || !startAttack(player,state,pending)) emit(player, state, "idle", 0, false);
            }
        }
        // Energy is live combat state. Avoid rewriting the held ItemStack every
        // frame: that would restart held-item rendering and repeatedly sync NBT.
        if (state.lastSentEnergy != state.energy && player.level().getGameTime() - state.lastEnergySync >= 4) {
            SourceSwordPackets.send(player, state.instance, "energy", 0, state.guarding, state.energy);
            state.lastEnergySync = player.level().getGameTime(); state.lastSentEnergy = state.energy;
        }
        updateGuard(player, state);
        if(state.timeline==null)com.atlanticpho.destiny2mod.perk.ExoticSwordEffects.idle(state.stack,state.guardHeld,state.energy,
            time,state.lastCompleted,state.profile.comboResetSeconds);
    }

    private static void advanceSamples(ServerPlayer player,State state,double time) {
        var beforeActor=player.position();
        int soundFirst=state.soundTimeline.consumed(),soundEnd=state.soundTimeline.drain(time);
        for(int index=soundFirst;index<soundEnd;index++)sound(player,state,state.action.sounds.get(index));
        int first=state.timeline.consumed(),end=state.timeline.drain(time);
        for(int index=first;index<end&&valid(player,state);index++) {
            var sample=state.action.contacts.get(index);
            advanceActor(player,state,sample.timeSeconds);
            contact(player,state,sample,state.contactOrigin,state.contactYaw);
            state.contactOrigin=player.position();state.contactYaw=player.getYRot();
        }
        if(!valid(player,state))return;
        advanceActor(player,state,(time-state.actionStarted)/state.timeScale);
        if(player.position().distanceToSqr(beforeActor)>1e-16)syncActor(player,beforeActor);
        state.motionOrigin=player.position();
    }

    /** Consume original cumulative differences, not a chosen dash speed. Each
     * blocked difference is consumed once; no delayed catch-up can cross a wall. */
    private static void advanceActor(ServerPlayer player,State state,double sourceSeconds) {
        var trajectory=state.action.actorTrajectory;
        if(trajectory==null)return;
        double end=Math.clamp(sourceSeconds,state.actorTime,state.action.durationSeconds);
        double yaw=Math.toRadians(state.actorYaw),sin=Math.sin(yaw),cos=Math.cos(yaw);
        while(state.actorTime+1e-10<end) {
            double next=Math.min(end,(Math.floor((state.actorTime+1e-9)*trajectory.sampleRate)+1)/trajectory.sampleRate);
            var a=trajectory.sample(state.actorTime);var b=trajectory.sample(next);
            double lunge=com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.lunge(state.shot.weaponSnapshot());
            double forward=(b[0]-a[0])*lunge,left=(b[1]-a[1])*lunge;
            var wanted=new Vec3(-sin*forward+cos*left,b[2]-a[2],cos*forward+sin*left);
            var before=player.position();
            var beforeBox=player.getBoundingBox();
            if(!state.actorStopped&&wanted.lengthSqr()>1e-20) {
                boolean grounded=player.onGround();
                // Entity.move discards collision results whose length squared
                // is <=1e-7. Native AB7E contains real submillimetre samples;
                // resolve those with the very same block/entity/border collider
                // rather than lose distance or accumulate a later catch-up.
                var micro=wanted.lengthSqr()<=1e-7?net.minecraft.world.entity.Entity.collideBoundingBox(
                    player,wanted,player.getBoundingBox(),player.level(),
                    player.level().getEntityCollisions(player,player.getBoundingBox().expandTowards(wanted))):null;
                player.move(MoverType.SELF,wanted);
                if(micro!=null&&player.position().distanceToSqr(before)<1e-20&&micro.lengthSqr()>1e-20)
                    player.setPos(before.add(micro));
                // First resolve real world geometry (including steps), then
                // clip that allowed segment against living targets. A target
                // behind a wall must not latch a false enemy collision.
                var allowed=player.position().subtract(before);
                state.maximumWorldStepHeight=Math.max(state.maximumWorldStepHeight,allowed.y-wanted.y);
                var collision=firstEnemy(player,beforeBox,allowed);
                if(collision!=null) {
                    var clipped=allowed.scale(collision.fraction);
                    double fraction=collision.fraction;
                    // Vanilla can raise onto a step before moving horizontally.
                    // A fraction of its final displacement is not necessarily
                    // on that safe path. Retain the previous valid sample if a
                    // proportional enemy stop would embed the player in blocks.
                    if(!player.level().noCollision(player,beforeBox.move(clipped))) {
                        clipped=Vec3.ZERO;fraction=0;state.unsafeWorldCandidates++;
                    }
                    player.setPos(before.add(clipped));
                    stopActor(state,collision.owner,"BODY",state.actorTime+(next-state.actorTime)*fraction,player.position());
                }
                if(grounded&&Math.abs(wanted.y)<1e-8&&Math.abs(player.getY()-before.y)<1e-8
                        &&!player.level().noCollision(player,player.getBoundingBox().move(0,-1e-5,0)))player.setOnGround(true);
            }
            state.actorRequested=state.actorRequested.add(wanted);
            state.actorTravelled=state.actorTravelled.add(player.position().subtract(before));
            state.actorTime=next;
        }
    }

    private static void syncActor(ServerPlayer player,Vec3 before) {
        // An owning player's next position packet otherwise overwrites a server
        // move. Vanilla teleport acknowledgement makes the collision result
        // authoritative; no velocity packet also applies this displacement.
        // Horizontal source movement keeps the client's vertical velocity and
        // free camera. A real collision step in Y needs an absolute Y update.
        var flags=java.util.EnumSet.of(net.minecraft.world.entity.RelativeMovement.Y_ROT,
            net.minecraft.world.entity.RelativeMovement.X_ROT);
        if(Math.abs(player.getY()-before.y)<1e-8)flags.add(net.minecraft.world.entity.RelativeMovement.Y);
        player.connection.teleport(player.getX(),player.getY(),player.getZ(),player.getYRot(),player.getXRot(),flags);
        player.connection.resetPosition();
    }

    private record EnemyCollision(LivingEntity owner,double fraction) { }

    /** Damage and body obstruction share eligibility, including one-way pet
     * ownership and multipart parents. No weapon/entity registry IDs are used. */
    private static LivingEntity enemyOwner(ServerPlayer player,Entity entity) {
        while(entity instanceof net.neoforged.neoforge.entity.PartEntity<?> part)entity=part.getParent();
        return entity instanceof LivingEntity living&&MeleeCombat.enemy(player,living)&&!living.isAlliedTo(player)
            &&(!RenegadesExotics.is(player.getMainHandItem(),RenegadesExotics.PRAXIC)||!RenegadesExotics.ally(player,living))?living:null;
    }

    private static EnemyCollision firstEnemy(ServerPlayer player,AABB box,Vec3 displacement) {
        if(displacement.lengthSqr()<1e-20)return null;
        LivingEntity first=null;double best=Double.POSITIVE_INFINITY;
        for(var entity:player.level().getEntities(player,box.expandTowards(displacement).inflate(1e-7),e->enemyOwner(player,e)!=null)) {
            var owner=enemyOwner(player,entity);
            double fraction=SourceSwordEntityCollision.firstContact(box,displacement,entity.getBoundingBox());
            if(Double.isFinite(fraction)&&(first==null||fraction<best
                    ||fraction==best&&owner.getId()<first.getId())){first=owner;best=fraction;}
        }
        return first==null?null:new EnemyCollision(first,best);
    }

    private static void stopActor(State state,LivingEntity target,String reason,double sourceSeconds,Vec3 position) {
        if(state.actorStopped)return;
        // Latch before hurt(): death, knockback, despawn and later contact
        // samples cannot restart the unconsumed part of this original stream.
        state.actorStopped=true;state.stopEntityId=target.getId();state.stopReason=reason;
        state.stopSourceSeconds=sourceSeconds;state.stopPosition=position;
    }

    private static void clipOwnerMovement(ServerPlayer player,State state) {
        var current=player.position();var previous=state.motionOrigin;
        if(previous==null)return;
        var horizontal=new Vec3(current.x-previous.x,0,current.z-previous.z);
        var startBox=player.getBoundingBox().move(-horizontal.x,0,-horizontal.z);
        var collision=firstEnemy(player,startBox,horizontal);
        if(collision!=null) {
            var corrected=current.subtract(horizontal.scale(1-collision.fraction));
            if(!safeOwnerPosition(player,corrected)) {
                var sameHeight=new Vec3(previous.x,current.y,previous.z);
                corrected=safeOwnerPosition(player,sameHeight)?sameHeight
                    :safeOwnerPosition(player,previous)?previous:current;
            }
            player.setPos(corrected);
            stopActor(state,collision.owner,"BODY",state.actorTime,corrected);
            if(corrected.distanceToSqr(current)>1e-20)syncActor(player,current);
        }
    }

    private static boolean safeOwnerPosition(ServerPlayer player,Vec3 position) {
        var box=player.getBoundingBox().move(position.subtract(player.position()));
        return player.level().noCollision(player,box)
            &&player.level().getEntities(player,box.deflate(1e-7),e->enemyOwner(player,e)!=null).isEmpty();
    }

    /** Read-only actual collision accounting for the disposable client smoke. */
    public record ActorMotion(double sourceSeconds,float startYaw,Vec3 requested,Vec3 travelled,
            boolean stopped,int stopEntityId,Vec3 stopPosition,double stopSourceSeconds,String stopReason,
            double maximumWorldStepHeight,int unsafeWorldCandidates) { }
    public static ActorMotion actorMotion(ServerPlayer player) {
        var state=STATES.get(player.getUUID());
        return state==null?null:new ActorMotion(state.actorTime,state.actorYaw,state.actorRequested,state.actorTravelled,
            state.actorStopped,state.stopEntityId,state.stopPosition,state.stopSourceSeconds,state.stopReason,
            state.maximumWorldStepHeight,state.unsafeWorldCandidates);
    }

    /** Accepted source-window transition, retained with this action for inspection. */
    public record FollowUpTransition(String fromAction,String toAction,long fromTick,long receivedTick,
            long deadlineTick,long executedTick,String sourceWindow,double timeScale,int oldContactsConsumed,int oldContactCount) { }
    public static FollowUpTransition followUpTransition(ServerPlayer player) {
        var state=STATES.get(player.getUUID());return state!=null&&state.action!=null&&valid(player,state)?state.transition:null;
    }

    /** Read-only accepted action/queue state for real input/server verification. */
    public record ActionState(String action,String clip,long startTick,double durationSeconds,
            boolean queued,boolean queuedHeavy,boolean queuedGuarded) { }
    public static ActionState actionState(ServerPlayer player) {
        var state=STATES.get(player.getUUID());
        if(state==null||state.snapshot==null)return null;
        return new ActionState(state.actionKey,state.action==null?null:state.action.clip,state.snapshot.startTick(),
            state.snapshot.durationSeconds(),state.pending!=null,state.pending!=null&&state.pending.heavy,
            state.pending!=null&&state.pending.guarded);
    }

    private static void sound(ServerPlayer player,State state,SourceSwordProfile.Sound sound) {
        float pitch=(float)Math.clamp(sound.pitch/state.timeScale,.01,16);
        if(sound.localSound!=null)player.playNotifySound(net.minecraft.sounds.SoundEvent.createVariableRangeEvent(
            sound.localSound),net.minecraft.sounds.SoundSource.PLAYERS,sound.volume,pitch);
        if(sound.remoteSound!=null)player.level().playSound(player,player.getX(),player.getY(),player.getZ(),
            net.minecraft.sounds.SoundEvent.createVariableRangeEvent(sound.remoteSound),
            net.minecraft.sounds.SoundSource.PLAYERS,sound.volume,pitch);
    }

    private static void emit(ServerPlayer player,State state,String action,double duration,boolean guard) {
        state.snapshot=new SourceSwordPackets.State(player.getId(),state.instance,action,player.level().getGameTime(),duration,guard,state.energy);
        com.atlanticpho.destiny2mod.network.NetworkHandler.sendToTrackingEntityAndSelf(state.snapshot,player);
    }
    private static SourceSwordPackets.State snapshot(State state) {
        var old=state.snapshot;
        return new SourceSwordPackets.State(old.entityId(),old.instance(),old.action(),old.startTick(),old.durationSeconds(),state.guarding,state.energy);
    }
    @SubscribeEvent public static void tracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking event) {
        if(event.getEntity() instanceof ServerPlayer viewer && event.getTarget() instanceof ServerPlayer owner) {
            var state=STATES.get(owner.getUUID());
            if(state!=null&&valid(owner,state)&&state.snapshot!=null)
                com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(snapshot(state),viewer);
        }
    }

    private static void updateGuard(ServerPlayer player, State state) {
        boolean guard = state.guardHeld && !PraxicBladeCombat.committed(player) && state.timeline == null && state.profile.guard != null && state.energy > 0;
        if (guard != state.guarding) {
            state.guarding = guard;
            if(guard){state.completed=null;state.completedKey=null;}
            emit(player, state, guard ? "guard" : "guard_exit", 0, guard);
        }
    }

    private static void contact(ServerPlayer player, State state, SourceSwordProfile.Contact contact,Vec3 previousOrigin,float previousYaw) {
        var from = player.getEyePosition(); var to = from.add(player.getLookAngle().scale(contact.reachBlocks));
        net.minecraft.world.phys.Vec3[] sweep=null;
        AABB bounds=new AABB(from,to);
        if(contact.sweep!=null) {
            sweep=new net.minecraft.world.phys.Vec3[4];
            for(int i=0;i<4;i++) {
                double radians=Math.toRadians(i<2?previousYaw:player.getYRot()),cos=Math.cos(radians),sin=Math.sin(radians);
                var p=contact.sweep[i];
                sweep[i]=(i<2?previousOrigin:player.position()).add(p[0]*cos-p[2]*sin,p[1],p[0]*sin+p[2]*cos);
            }
            bounds=new AABB(sweep[0],sweep[1]).minmax(new AABB(sweep[2],sweep[3]));
        }
        record Target(Entity body,LivingEntity owner, double distance) { }
        var uniqueHits = new java.util.HashMap<Integer,Target>();
        for (var entity : player.level().getEntities(player,bounds.inflate(contact.hitPaddingBlocks), e -> {
                var owner=enemyOwner(player,e);return owner!=null&&!state.hitEntities.contains(owner.getId());
            })) {
            var box = entity.getBoundingBox().inflate(contact.hitPaddingBlocks);
            var intersection = box.contains(from) ? java.util.Optional.of(from) : box.clip(from, to);
            if(sweep!=null) {
                intersection=java.util.Optional.empty();
                // Four boundary sweeps plus both diagonals prevent fast original
                // blade motion tunnelling through a target between server ticks.
                for(int a=0;a<4 && intersection.isEmpty();a++)for(int b=a+1;b<4 && intersection.isEmpty();b++)
                    intersection=box.contains(sweep[a])?java.util.Optional.of(sweep[a]):box.clip(sweep[a],sweep[b]);
            }
            if (intersection.isPresent() && MeleeCombat.visible(player, from, intersection.get())) {
                var owner=enemyOwner(player,entity);var hit=new Target(entity,owner,from.distanceToSqr(intersection.get()));
                uniqueHits.merge(owner.getId(),hit,(a,b)->a.distance<=b.distance?a:b);
            }
        }
        if(uniqueHits.isEmpty())return;
        var hits = new java.util.ArrayList<>(uniqueHits.values());
        hits.sort(java.util.Comparator.comparingDouble(Target::distance));
        float damage = contact.damage * GunDataAccess.perkDamageMultiplier(state.shot.weaponSnapshot(), player)
            * com.atlanticpho.destiny2mod.combat.RarityDamageConversion.ratio(state.shot.weaponSnapshot())
            * com.atlanticpho.destiny2mod.perk.NativePerkStats.ratio(state.shot.weaponSnapshot(),"sword_damage");
        for (int index = 0; index < Math.min(contact.maxTargets, hits.size()); index++) {
            var hit = hits.get(index);var target=hit.owner();
            if (!valid(player, state)) break;
            stopActor(state,target,"CONTACT",state.actorTime,player.position());
            state.hitEntities.add(target.getId());
            // One visible blade contact owns the whole MC instance group. The
            // action latch prevents later samples/late ticks repeating it.
            var shot=state.shot;var instances=state.damageInstances;
            for(int instance=0;instance<instances.count();instance++) {
                if(!valid(player,state)||!target.isAlive()||hit.body().isRemoved())break;
                // Each real instance may bypass the previous instance's vanilla
                // hurt cooldown, while hurt() still decides immunity/cancellation.
                target.invulnerableTime=0;
                if(hit.body().hurt(new SourceSwordDamageSource(player.damageSources().playerAttack(player),shot),
                        damage*instances.multiplier(instance)*RenegadesExotics.swordTargetMultiplier(shot.weaponSnapshot(),target)))
                    com.atlanticpho.destiny2mod.perk.WeaponPerkEvents.onHit(player,shot,target,false);
            }
        }
    }

    @SubscribeEvent public static void damage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var state = STATES.get(player.getUUID());
        if (event.isCanceled()||state == null || !valid(player, state) || state.profile.guard == null) return;
        if(!state.guarding||event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_SHIELD)){guardPerks(player,event,false);return;}
        var position = event.getSource().getSourcePosition();
        if (position == null) {guardPerks(player,event,false);return;}
        var direction = position.subtract(player.getEyePosition());
        if (direction.lengthSqr() < 1e-12 || player.getLookAngle().dot(direction.normalize()) < state.profile.guard.frontDotMinimum) {guardPerks(player,event,false);return;}
        var guard = state.profile.guard;
        float amount = event.getAmount();
        double cost = Math.max(0, amount) * guard.energyPerDamage;
        float fraction = cost > state.energy && cost > 0 ? (float) (state.energy / cost) : 1;
        var stats=GunDataAccess.gunData(state.stack).map(d->d.getNativePerkStats()).orElse(null);
        double block=stats==null?Double.NaN:stats.valueFor(state.stack,"sword_block",false);
        float retained=Double.isFinite(block)?(float)(1-Math.clamp(block,0,1)):guard.damageRetained;
        if(!Double.isFinite(block))retained*=1-.005f*(float)com.atlanticpho.destiny2mod.workshop.WeaponMods.investment(state.stack,"209426660");
        event.setAmount(amount * (1 - fraction * (1 - retained)));
        guardPerks(player,event,event.getAmount()<amount,amount);
        state.energy = Math.max(0, state.energy - cost); state.lastSpent = now(player);
        persistEnergy(state);
        updateGuard(player, state);
    }
    /** Read the accepted, identity-bound guard; a key flag alone is insufficient. */
    public static boolean guarding(ServerPlayer player){
        var state=STATES.get(player.getUUID());return state!=null&&valid(player,state)&&state.guarding;
    }
    private static void guardPerks(ServerPlayer player,LivingIncomingDamageEvent event,boolean blocked){guardPerks(player,event,blocked,event.getAmount());}
    private static void guardPerks(ServerPlayer player,LivingIncomingDamageEvent event,boolean blocked,float amount){
        com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.guardDamage(player,amount*200/player.getMaxHealth(),blocked,
            event.getSource().getDirectEntity() instanceof LivingEntity);
    }

    private static void clear(ServerPlayer player) {
        var previous = STATES.remove(player.getUUID());
        if (previous != null) {
            persistEnergy(previous);
            com.atlanticpho.destiny2mod.perk.ExoticSwordEffects.stopped(previous.stack);
            SourceSwordPackets.send(player, previous.instance, "stop", 0, false, 0);
        }
    }
    private static void persistEnergy(State state) {
        if (state.profile.guard == null) return;
        var custom = state.stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
            net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
        var saved = new net.minecraft.nbt.CompoundTag();
        saved.putDouble("value",state.energy); saved.putDouble("sample",state.lastTick); saved.putDouble("spent",state.lastSpent);
        saved.putString("dimension",state.level.dimension().location().toString());
        custom.put("d2_source_sword_energy",saved);
        state.stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.of(custom));
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            var state = state(player);
            if (state != null) {
                advance(player, state);
                // Replay preserves the original start clock and recovers from
                // entity/equipment packets arriving after the first state packet.
                if(state.snapshot!=null && player.level().getGameTime()%20==0)
                    com.atlanticpho.destiny2mod.network.NetworkHandler.sendToTrackingEntityAndSelf(snapshot(state),player);
            }
        }
    }
    @SubscribeEvent public static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        var state=STATES.remove(event.getEntity().getUUID());if(state!=null){persistEnergy(state);com.atlanticpho.destiny2mod.perk.ExoticSwordEffects.stopped(state.stack);}
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event) {
        STATES.values().forEach(state->{persistEnergy(state);com.atlanticpho.destiny2mod.perk.ExoticSwordEffects.stopped(state.stack);});STATES.clear();
    }
    private SourceSwordCombat() { }
}
