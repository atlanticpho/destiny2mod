package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.ghost.GhostEntity;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import java.util.*;
import java.util.function.BiConsumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import static com.atlanticpho.destiny2mod.ability.SolarPassives.*;

/** Dedicated loopback client validation, two connected users and the real server ability path. */
@EventBusSubscriber(modid="destiny2mod")
public final class SolarTeamProbe {
    private static final String GROUP="solar_pair";

    private static int projectiles;
    private static long current;
    private static ServerPlayer peer(ServerPlayer p){return Objects.requireNonNull(p.server.getPlayerList().getPlayerByName("GuardianObserver"));}
    public static void finish(ServerPlayer p){
        var board=p.getScoreboard();var team=board.getPlayerTeam(GROUP);
        if(team!=null)board.removePlayerTeam(team);
        current=0;
    }
    @SubscribeEvent public static void birth(EntityJoinLevelEvent e){
        if(current==0||e.getLevel().isClientSide||!(e.getEntity() instanceof GuardianSkillProjectileEntity f)
                ||f.inventoryHash()!=current||f.payload()==null)return;
        System.out.println("[TeamShot] "+current+" count="+(++projectiles)+" id="+f.getId()+" cast="+f.castIdentity()
                +" tracking="+f.payload().trackingRadius()+" turn="+f.payload().trackingTurn());
    }
    public static boolean handles(long h){return h==MERCY||h==BASTION||h==HEAT||h==TORCHES;}
    public static void prepare(ServerPlayer p,GuardianSkillDefinitions.Entry e,BiConsumer<ServerPlayer,GuardianSkillDefinitions.Entry> learn,List<Mob> mobs,boolean base){
        long h=e.inventoryHash();current=h;projectiles=0;
        var u=peer(p);
        if(!u.isAlive())throw new IllegalStateException("Observer did not respawn");
        var board=p.getScoreboard();
        var team=board.getPlayerTeam(GROUP);
        if(team==null)team=board.addPlayerTeam(GROUP);
        team.setAllowFriendlyFire(false);
        board.addPlayerToTeam(p.getScoreboardName(),team);
        board.addPlayerToTeam(u.getScoreboardName(),team);
        GuardianAbilities.cancel(u);
        u.setGameMode(GameType.SURVIVAL);
        u.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        u.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);
        u.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.TITAN,GuardianElement.ARC));
        u.teleportTo(p.serverLevel(),h==MERCY?30.5:31.5,282,h==MERCY?2.5:.5,160,0);
        u.setHealth(Math.min(u.getMaxHealth(),8));u.getFoodData().setFoodLevel(12);
        if(h==CRACK)u.teleportTo(p.serverLevel(),37.5,282,-5.5,49,0);
        GuardianSkillSelection.sync(u);GuardianAbilities.sync(u);
        var kind=e.guardianClass();var solar=GuardianElement.SOLAR;
        long main=0,extra=0;List<Long> fragments=List.of();
        if(!base&&e.category().equals("super")){
            main=kind==GuardianClass.HUNTER?KNOCK:kind==GuardianClass.TITAN?SOL:DASH;
            fragments=kind==GuardianClass.WARLOCK?List.of(BEAMS,BENEVOLENCE):List.of(BEAMS,COMBUSTION);
        }
        if(h==MERCY||h==TORCHES){main=kind==GuardianClass.HUNTER?MARK:kind==GuardianClass.TITAN?SOL:DASH;fragments=List.of(h,BENEVOLENCE);}
        if(h==HEAT){main=HEAT;extra=TOUCH;fragments=List.of(BENEVOLENCE);}
        if(main!=0){
            var l=new GuardianLoadout(kind,solar,List.of(main,extra),fragments);
            for(var hash:List.of(main,extra))if(hash!=0)learn.accept(p,GuardianSkillDefinitions.entry(kind,solar,hash).orElseThrow());
            for(var hash:fragments)learn.accept(p,GuardianSkillDefinitions.entry(kind,solar,hash).orElseThrow());
            if(!GuardianSkillDefinitions.valid(l))throw new IllegalStateException("invalid "+l);
            p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),l);
        }
        if(h==BASTION){
            var opts=NativeClassAnimations.options(kind,solar);
            for(int i=0;i<opts.size();i++)if(opts.get(i).entry()!=null&&opts.get(i).entry().inventoryHash()==2495523341L){
                learn.accept(p,GuardianSkillDefinitions.entry(kind,solar,2495523341L).orElseThrow());
                NativeClassAnimations.select(p,i);
            }
        }
        if(h==HEAT){
            var opts=NativeGrenadeAnimations.options(kind,solar);
            for(int i=0;i<opts.size();i++)if(NativeGrenadeGameplay.profile(opts.get(i).inventoryHash()).behaviour().equals("healing")){
                learn.accept(p,opts.get(i));NativeGrenadeAnimations.select(p,i);break;
            }
        }
        if(h==2274196884L||h==2274196887L||h==TORCHES){
            for(var player:List.of(p,u)){
                player.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),600);
                player.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),600);
                player.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),600);
            }
        }
        if(h==375052469L)mobs.getFirst().setHealth(2);
        System.out.println("[TeamQA] begin "+h+" pair="+p.getName().getString()+"/"+u.getName().getString()+" ally="+NativeGrenadeGameplay.healingAlly(p,u)
                +" base="+base+" loadout="+GuardianLoadouts.current(p));
    }
    private static void shot(ServerPlayer u,Mob target,WeaponElement element){
        var item=new ItemStack(ModRegistry.SWEET_BUSINESS_GUN.get());
        item.set(ModDataComponents.WEAPON_ELEMENT.get(),element);
        var shot=new ShotContext(u.getUUID(),"solar-pair",item,1,0);
        int before=SkillElementCombat.scorchTotal(target);
        target.invulnerableTime=0;
        float hp=target.getHealth();
        target.hurt(shot.damageSource(u.damageSources().playerAttack(u),false),4);
        System.out.println("[TeamGun] "+current+" "+element+" cover="+SolarAspects.cover(u)+" damage="+(hp-target.getHealth())+" scorch="+before+"->"+SkillElementCombat.scorchTotal(target));
    }
    private static void hurt(ServerPlayer p){
        p.setHealth(p.getMaxHealth());p.invulnerableTime=0;
        float hp=p.getHealth();
        float shield=p.getData(ModAttachmentTypes.PLAYER_SHIELD.get());
        float absorb=p.getAbsorptionAmount();
        boolean wasInvulnerable=p.isInvulnerable();
        p.setInvulnerable(false);
        boolean ok;
        try{ok=p.hurt(p.damageSources().generic(),8);}finally{p.setInvulnerable(wasInvulnerable);}
        System.out.println("[TeamHit] "+current+" incoming=8 hpLoss="+(hp-p.getHealth())
                +" shieldLoss="+(shield-p.getData(ModAttachmentTypes.PLAYER_SHIELD.get()))+" absorbLoss="+(absorb-p.getAbsorptionAmount())
                +" accepted="+ok+" restoredInvulnerability="+p.isInvulnerable()+" absorptionBefore="+absorb+" shieldBefore="+shield);
    }
    public static void exercise(ServerPlayer p,long h,int tick,List<Mob> mobs){
        var u=peer(p);var t=mobs.getFirst();
        if(h==CONSECRATION&&tick==24)GuardianAbilities.request(p,2);
        if(h==MERCY){
            if(tick==16||tick==88)u.hurt(u.damageSources().fellOutOfWorld(),Float.MAX_VALUE);
            if(tick==58)p.setHealth(10);
            if(tick==74||tick==159)System.out.println("[TeamReturn] tick="+tick+" returned="+u.position()
                    +" caster="+p.position()+" eligible="+has(p,MERCY)+" restoredHp="+p.getHealth());
            if(tick==36){
                var ghosts=p.level().getEntitiesOfClass(GhostEntity.class,p.getBoundingBox().inflate(5),GhostEntity::rescue);
                for(var g:ghosts)System.out.println("[TeamRescue] "+p.interactOn(g,net.minecraft.world.InteractionHand.MAIN_HAND)+" repeat="+p.interactOn(g,net.minecraft.world.InteractionHand.MAIN_HAND));
            }
        }
        if(h==TORCHES&&tick==16)SkillElementCombat.hurt(p,t,ArmorStat.MELEE,GuardianElement.SOLAR,5,p);
        if(h==BASTION&&tick==16)GuardianAbilities.request(p,0);
        if(h==HEAT&&tick==16)GuardianAbilities.request(p,VoidGrenadeCharge.START);
        if(h==BASTION||h==2274196884L||h==2274196887L||h==TORCHES){
            if(tick==36)shot(u,t,WeaponElement.KINETIC);
            if(tick==45)shot(u,t,WeaponElement.SOLAR);
            if(tick==54)shot(u,t,WeaponElement.ARC);
            if(tick==58)u.teleportTo(p.serverLevel(),34.5,282,19.5,165,0);
            if(tick==74)shot(u,t,WeaponElement.KINETIC);
        }
        if(h==MARK&&tick==45){
            var score=p.getScoreboard();
            score.removePlayerFromTeam(u.getScoreboardName());
            boolean enemy=NativeGrenadeGameplay.healingAlly(p,u);
            state(u).mark=0;mark(p);
            System.out.println("[TeamFilter] enemyIsAlly="+enemy+" received="+reload(u));
            score.addPlayerToTeam(u.getScoreboardName(),score.getPlayerTeam(GROUP));
            u.setGameMode(GameType.SPECTATOR);mark(p);
            System.out.println("[TeamFilter] spectator="+reload(u));u.setGameMode(GameType.SURVIVAL);
            u.teleportTo(p.serverLevel(),34.5,282,19.5,165,0);mark(p);
            System.out.println("[TeamFilter] remote="+reload(u));
        }
        if(h==375052469L&&(tick==36||tick==88))hurt(p);
        if(h==2274196884L&&(tick==45||tick==74))hurt(u);
        if(h==2747500761L&&tick==74)p.teleportTo(p.serverLevel(),30.5,282,6.6,0,5);
        if(tick==20||tick==36||tick==45||tick==58||tick==74||tick==88||tick==114||tick==142||tick==159||tick>=315){
            var st=NativeRoamingSupers.trackingState(p);var b=state(u);long time=now(p);
            System.out.println("[TeamQA] "+h+" age="+tick+" time="+time+" budget="+(st==null?"off":st.remainingTicks()+"/"+st.maximumTicks())
                +" shots="+projectiles+" sun="+sun(p)+" fields="+state(p).fields.size()+" aid="+Math.max(0,state(p).aid-time)
                +" healerRestore="+Math.max(0,state(p).restoration-time)+" peerRestore="+Math.max(0,b.restoration-time)
                +" hp="+u.getHealth()+" peerDist="+p.distanceTo(u)+" peerRadiant="+NativeClassGameplay.radiantMultiplier(u)
                +" superBuff="+NativeRoamingSupers.weaponMultiplier(u)+" immune="+NativeRoamingSupers.stasisImmune(u)
                +" peerCD="+u.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())+" casterCD="+p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())
                +" reload="+reload(u)+" temper="+b.temperStacks+" heat="+heat(p)+" cover="+SolarAspects.cover(u));
        }
    }
}
