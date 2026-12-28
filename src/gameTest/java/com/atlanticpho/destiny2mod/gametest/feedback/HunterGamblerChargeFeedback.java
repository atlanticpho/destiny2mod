package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.level.storage.LevelResource;

/** One real C2S spend followed by a real nearby-enemy Gambler dodge. Called by
 * the sole existing feedback controller; no subscriber or synthetic cast. */
public final class HunterGamblerChargeFeedback {
    public static final String ID="hunter_withering_gambler";
    private static final long HASH=1341767667L;
    private static final String RESOURCE="d2_melee_charges_"+HASH;
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    public record Snapshot(UUID owner,long tick,long prepared,int charges,int remaining,int meleeCooldown,int classCooldown,int busy,
            long meleeCast,long meleeStart,long dodgeCast,long dodgeStart,int dodgeAction,int carriers,
            boolean paidOne,boolean projectileSeen,boolean enemyValid,boolean rewarded,boolean rewardClockCleared,
            long rewardObserved,List<String> failures){}
    private static final class ServerState {
        final ServerPlayer owner;final Object level;final long prepared;final Husk target;
        final Set<String> failures=new LinkedHashSet<>();
        long melee,meleeStart=-1,dodge,dodgeStart=-1,rewardObserved=-1;int dodgeAction,carriers,previous=2;
        boolean paidOne,projectileSeen,enemyValid,rewarded,rewardClockCleared;
        ServerState(ServerPlayer owner,Husk target){this.owner=owner;level=owner.level();prepared=owner.level().getGameTime();this.target=target;}
    }
    private static ServerState watched;
    private static volatile Snapshot latest;
    public static Snapshot snapshot(){return latest;}
    public static void clear(ServerPlayer owner){if(watched!=null&&watched.owner==owner){watched=null;latest=null;}}
    /** Only this pre-input fixture writes resources. All following ticks observe. */
    public static void prepare(ServerPlayer p,String id){
        clear(p);if(!ID.equals(id))return;
        var world=p.server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
        if(p.server.isDedicatedServer()||!world.startsWith(Path.of("E:/destiny2mod-workspace/validation/runs").toAbsolutePath().normalize()))
            throw new IllegalStateException("Hunter charge fixture requires the isolated integrated validation world");
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.HUNTER);
        p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.HUNTER,GuardianElement.STASIS));
        var entries=NativeMeleeAnimations.options(GuardianClass.HUNTER,GuardianElement.STASIS);int selected=-1;
        for(int i=0;i<entries.size();i++)if(entries.get(i).inventoryHash()==HASH)selected=i;
        if(selected<0)throw new IllegalStateException("Actual Withering Blade selection missing");
        NativeMeleeAnimations.select(p,selected);ArcClassAbilities.choose(p,"class",1);
        p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),0);
        // Reset starting energy once, through the existing resource initializer.
        // No refund method or Cast/Authority entry is invoked by this fixture.
        p.getPersistentData().remove(RESOURCE);
        if(NativeMeleeGameplay.charges(p,NativeMeleeGameplay.profile(HASH))!=2||ArcClassAbilities.choice(p,"class")!=1)
            throw new IllegalStateException("Actual two-charge/Gambler preparation failed");
        var target=EntityType.HUSK.create(p.serverLevel());if(target==null)throw new IllegalStateException("Actual nearby enemy missing");
        target.addTag("guardian_motion_feedback");target.setNoAi(true);target.setPersistenceRequired();target.setInvulnerable(true);
        target.moveTo(p.getX()+2.5,p.getY(),p.getZ(),180,0);
        if(!p.serverLevel().addFreshEntity(target))throw new IllegalStateException("Actual nearby enemy spawn failed");
        watched=new ServerState(p,target);serverTick(p);GuardianAbilities.sync(p);GuardianSkillSelection.sync(p);
    }
    /** Read only: unlike charges(), direct resource inspection never advances a recharge. */
    public static void serverTick(ServerPlayer p){
        var w=watched;if(w==null||w.owner!=p)return;
        if(p.level()!=w.level||!p.isAlive()||p.isRemoved()){w.failures.add("real_owner_or_world_retired");return;}
        long now=p.level().getGameTime();var tag=p.getPersistentData().getCompound(RESOURCE);
        int count=tag.getInt("available"),remaining=tag.getInt("remaining");
        var melee=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW);
        if(melee!=null&&melee.start()>=w.prepared){w.melee=melee.instance();w.meleeStart=melee.start();
            if(melee.action()!=9)w.failures.add("actual_melee_action_differed");}
        if(w.melee>0&&count==1&&remaining>0)w.paidOne=true;
        int carriers=0;
        for(var entity:p.serverLevel().getAllEntities())if(entity instanceof GuardianSkillProjectileEntity carrier
                &&carrier.getOwner()==p&&carrier.inventoryHash()==HASH&&carrier.castIdentity()==w.melee){carriers++;w.projectileSeen=true;}
        w.carriers=Math.max(w.carriers,carriers);
        var dodge=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.CLASS);
        if(dodge!=null&&dodge.start()>=w.prepared&&HunterActionRules.nativeGambler(dodge.action())){
            if(w.dodge==0&&!w.paidOne)w.failures.add("actual_dodge_preceded_single_spend");
            w.dodge=dodge.instance();w.dodgeStart=dodge.start();w.dodgeAction=dodge.action();
            if(now-w.dodgeStart<=HunterActionRules.dodgeRewardTick(true))w.enemyValid|=w.target.isAlive()
                &&MeleeCombat.enemy(p,w.target)&&p.getBoundingBox().inflate(8).intersects(w.target.getBoundingBox())
                &&MeleeCombat.visible(p,p.getEyePosition(),w.target.getEyePosition());
        }
        if(count==2&&w.previous==1){
            if(w.dodge==0||now<w.dodgeStart+HunterActionRules.dodgeRewardTick(true))w.failures.add("charge_returned_before_real_dodge_reward");
            else{w.rewarded=true;w.rewardClockCleared=remaining==0;w.rewardObserved=now;}
        }
        if(count<0||count>2)w.failures.add("invalid_reserve_count");
        w.previous=count;
        latest=new Snapshot(p.getUUID(),now,w.prepared,count,remaining,p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get()),
            p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get()),p.getData(ModAttachmentTypes.ARC_BUSY.get()),
            w.melee,w.meleeStart,w.dodge,w.dodgeStart,w.dodgeAction,w.carriers,w.paidOne,w.projectileSeen,w.enemyValid,
            w.rewarded,w.rewardClockCleared,w.rewardObserved,List.copyOf(w.failures));
    }

    private static Path output;private static String candidate;
    private static boolean active,requested,dodged;private static long last=-1;private static String lastPhase="";
    private static final JsonArray inputs=new JsonArray(),samples=new JsonArray();
    public static void configure(Path directory,String sha){output=directory.resolve("hunter-withering-gambler/receipt.json");candidate=sha;active=false;}
    public static void begin(String id){active=ID.equals(id);requested=false;dodged=false;last=-1;lastPhase="";inputs.asList().clear();samples.asList().clear();}
    private static void input(String what,long now){var r=new JsonObject();r.addProperty("normal_C2S",what);r.addProperty("client_tick",now);inputs.add(r);}
    private static void sample(String phase,Snapshot state){if(lastPhase.equals(phase))return;lastPhase=phase;
        var r=new JsonObject();r.addProperty("phase",phase);r.add("actual_server",JSON.toJsonTree(state));samples.add(r);}
    public static void tick(Minecraft mc,int age,long now){
        if(!active||mc.player==null||last==now)return;last=now;
        mc.options.keyUp.setDown(false);mc.options.keyDown.setDown(false);mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);
        mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);mc.options.keyJump.setDown(false);mc.options.keySprint.setDown(false);
        mc.player.setYRot(0);mc.player.setXRot(0);
        var state=snapshot();if(state==null||!state.owner().equals(mc.player.getUUID()))return;
        if(!requested&&age>=4&&state.charges()==2&&state.busy()==0&&mc.player.onGround()){
            sample("real_initial_two_charges",state);NetworkHandler.sendToServer(new AbilityRequestPacket(2));requested=true;input("Withering Blade slot2",now);return;}
        if(requested&&!dodged&&state.paidOne()&&state.projectileSeen()&&state.charges()==1&&state.remaining()>100&&state.busy()==0){
            sample("actual_paid_one_charge_with_own_carrier",state);
            NetworkHandler.sendToServer(new ThrusterRequestPacket(-1,0));dodged=true;input("Gambler backward dodge",now);return;}
        if(dodged&&state.dodgeCast()>0)sample(state.rewarded()?"actual_second_charge_restored":"actual_gambler_before_reward",state);
    }
    public static JsonObject finish(){
        if(!active)return null;var state=snapshot();var failures=new LinkedHashSet<String>();
        if(state==null)failures.add("no_actual_server_snapshot");else{
            failures.addAll(state.failures());
            if(!requested||!state.paidOne()||state.meleeCast()<=0||!state.projectileSeen())failures.add("real_C2S_single_spend_or_carrier_missing");
            if(!dodged||state.dodgeCast()<=0||!state.enemyValid())failures.add("real_near_enemy_gambler_missing");
            if(!state.rewarded()||!state.rewardClockCleared()||state.charges()!=2||state.remaining()!=0)failures.add("second_reserve_charge_not_restored");
            if(state.rewardObserved()>state.dodgeStart()+HunterActionRules.dodgeRewardTick(true)+2)failures.add("reward_observed_outside_actual_dodge_reward_window");
        }
        var result=new JsonObject();result.addProperty("case",ID);result.addProperty("candidate_sha256",candidate);
        result.addProperty("passed",failures.isEmpty());result.add("failures",JSON.toJsonTree(failures));
        result.add("normal_C2S_inputs",inputs.deepCopy());result.add("actual_samples",samples.deepCopy());result.add("final_actual_server",JSON.toJsonTree(state));
        result.addProperty("initial_resources_prepared_only",true);result.addProperty("internal_cast_or_refund_injected",false);
        result.addProperty("native_action_import_claimed",false);result.addProperty("visual_acceptance",false);
        try{Files.createDirectories(output.getParent());Files.writeString(output,JSON.toJson(result));}
        catch(java.io.IOException ex){throw new IllegalStateException("Cannot write real Hunter charge receipt",ex);}
        active=false;return result;
    }
    private HunterGamblerChargeFeedback(){}
}
