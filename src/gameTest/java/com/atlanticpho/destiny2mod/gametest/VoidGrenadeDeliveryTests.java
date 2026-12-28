package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.light.PlayerWallet;
import com.atlanticpho.destiny2mod.network.*;
import com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.*;
import net.neoforged.neoforge.network.handling.ServerPayloadContext;

@GameTestHolder("destiny2mod_guardian_loadout") @PrefixGameTestTemplate(false)
public final class VoidGrenadeDeliveryTests {
    private static final long SCATTER=1514173218L,AXION=3232422679L;

    @GameTest(template="empty",batch="void_grenade_delivery") public static void titanVoidSplitGrenades(GameTestHelper h){both(h,GuardianClass.TITAN);}
    @GameTest(template="empty",batch="void_grenade_delivery") public static void hunterVoidSplitGrenades(GameTestHelper h){both(h,GuardianClass.HUNTER);}
    @GameTest(template="empty",batch="void_grenade_delivery") public static void warlockVoidSplitGrenades(GameTestHelper h){both(h,GuardianClass.WARLOCK);}

    private record Cast(ServerPlayer player,long hash,long instance,BlockPos wall){}
    private static void both(GameTestHelper h,GuardianClass kind){
        var casts=List.of(start(h,kind,SCATTER),start(h,kind,AXION));
        h.runAfterDelay(8,()->{
            try{
                for(var cast:casts)checkContact(h,cast);
                h.succeed();
            }finally{
                for(var cast:casts){GuardianAbilities.cancel(cast.player);cast.player.discard();wall(h,cast.wall,false);}
            }
        });
    }
    private static Cast start(GameTestHelper h,GuardianClass kind,long hash){
        var p=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"Void"+kind.name()+hash%1000)){
            @Override public boolean hasDisconnected(){return false;}
        };
        p.setGameMode(GameType.SURVIVAL);p.setNoGravity(true);
        p.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,86+kind.ordinal()*24+(hash==AXION?12:0),2))));
        p.setXRot(0);p.setYRot(0);p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),kind);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        h.getLevel().addNewPlayer(p);
        GuardianLoadoutRequest.handle(new GuardianLoadoutRequest(GuardianLoadoutRequest.ELEMENT,0,GuardianElement.VOID.ordinal()),
                new ServerPayloadContext(p.connection,GuardianLoadoutRequest.TYPE.id()));
        var rows=NativeGrenadeAnimations.options(kind,GuardianElement.VOID);
        int index=java.util.stream.IntStream.range(0,rows.size()).filter(i->rows.get(i).inventoryHash()==hash).findFirst().orElseThrow();
        // This delivery fixture owns the exact grenade it will release; acquisition still
        // goes through the production learning transaction rather than bypassing its gate.
        if(!IkoraLearning.learned(p,kind,GuardianElement.VOID,"grenade",hash)){
            PlayerWallet.setGlimmer(p,3000);
            check(IkoraLearning.learn(p,IkoraLearning.id(rows.get(index))).accepted(),"Fixture learns its exact Void grenade");
            check(PlayerWallet.glimmer(p)==0,"Fixture grenade learning pays exactly 3000 Glimmer");
        }
        SkillSelectionPacket.handle(new SkillSelectionPacket(kind,GuardianElement.VOID,4,index),new ServerPayloadContext(p.connection,SkillSelectionPacket.TYPE.id()));
        check(NativeGrenadeAnimations.selected(p).inventoryHash()==hash,"Actual selection packet equipped the learned grenade identity");
        var request=new AbilityRequestPacket(AbilitySlot.GRENADE.ordinal());
        var ctx=new ServerPayloadContext(p.connection,AbilityRequestPacket.TYPE.id());
        AbilityRequestPacket.handle(request,ctx);
        var action=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW);
        check(action!=null&&action.action()==NativeGrenadeAnimations.action(p),"Missing paid throw action "+kind+"/"+hash);
        int cooldown=NativeGrenadeGameplay.profile(hash).cooldownTicks();
        check(p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==cooldown,"Normal grenade input did not spend exactly its configured cost");
        AbilityRequestPacket.handle(request,ctx);
        check(action.equals(GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW)),"Repeated input launched twice");
        var wall=BlockPos.containing(p.getEyePosition().add(0,0,4));wall(h,wall,true);
        return new Cast(p,hash,action.instance(),wall);
    }
    private static void wall(GameTestHelper h,BlockPos centre,boolean present){
        for(int x=-2;x<=2;x++)for(int y=-1;y<=1;y++)h.getLevel().setBlockAndUpdate(centre.offset(x,y,0),(present?Blocks.STONE:Blocks.AIR).defaultBlockState());
    }
    private static List<GuardianSkillProjectileEntity> projectiles(Cast cast,boolean children){
        return cast.player.serverLevel().getEntitiesOfClass(GuardianSkillProjectileEntity.class,cast.player.getBoundingBox().inflate(20),p->
                !p.isRemoved()&&p.getOwner()==cast.player&&p.inventoryHash()==cast.hash&&p.castIdentity()==cast.instance&&p.isDerivedProjectile()==children);
    }
    private static Mob target(GameTestHelper h,Vec3 position){
        var mob=EntityType.IRON_GOLEM.create(h.getLevel());mob.setNoAi(true);mob.setNoGravity(true);mob.setPos(position);h.getLevel().addFreshEntity(mob);return mob;
    }
    private static void checkContact(GameTestHelper h,Cast cast){
        var p=cast.player;
        NativeMeleeAnimations.tick(new PlayerTickEvent.Post(p));
        var parents=projectiles(cast,false);
        check(parents.size()==1&&projectiles(cast,true).isEmpty(),"One paid release in flight before contact");
        var parent=parents.getFirst();
        for(int i=0;i<10&&!parent.isRemoved();i++)parent.tick();
        check(parent.isRemoved()&&parent.position().distanceTo(Vec3.atCenterOf(cast.wall))<1.5,"Parent did not reach actual wall");
        NativeGrenadeGameplay.tick(new ServerTickEvent.Post(()->true,p.server));
        var children=projectiles(cast,true);
        check(children.size()==NativeGrenadeGameplay.profile(cast.hash).projectiles(),"Wrong number of children for actual impact "+cast.hash);
        var centre=Vec3.atCenterOf(cast.wall);
        var enemy=target(h,centre.add(1.5,-.9,-1.1));
        var ally=target(h,centre.add(-1.5,-.9,-1.1));
        var covered=target(h,centre.add(0,-.9,1.4));
        var team=p.getScoreboard().addPlayerTeam("vg"+UUID.randomUUID().toString().substring(0,8));
        p.getScoreboard().addPlayerToTeam(p.getScoreboardName(),team);p.getScoreboard().addPlayerToTeam(ally.getScoreboardName(),team);
        try{
            if(cast.hash==SCATTER){
                check(children.stream().allMatch(child->child.payload().trackingRadius()==0&&child.payload().splashDamage()>0),"Fragments must explode without target guidance");
                check(children.stream().anyMatch(c->c.launchDirection().dot(children.getFirst().launchDirection())<0),"Fragments did not spread around the surface normal");
                for(var fragment:children.subList(0,2)){
                    fragment.setPos(centre.add(0,0,-1.1));fragment.setDeltaMovement(0,0,1);
                    float before=enemy.getHealth();fragment.tick();
                    check(fragment.isRemoved()&&enemy.getHealth()<before,"Distinct block-contact fragment did not damage a nearby visible enemy");
                    float after=enemy.getHealth();fragment.tick();check(enemy.getHealth()==after,"One fragment exploded twice");
                }
                check(ally.getHealth()==ally.getMaxHealth()&&covered.getHealth()==covered.getMaxHealth(),"Scatter blast crossed cover or hit an ally");
            }else{
                var bolt=children.getFirst();bolt.setPos(centre.add(0,0,-1.9));bolt.setDeltaMovement(0,0,-.4);
                float hp=enemy.getHealth();double initial=bolt.getDeltaMovement().x;
                bolt.tick();check(bolt.getDeltaMovement().x>initial&&bolt.payload().splashDamage()==0,"Live Axion bolt did not turn to the newly visible enemy");
                for(int i=0;i<36&&!bolt.isRemoved();i++)bolt.tick();
                check(bolt.isRemoved()&&enemy.getHealth()<hp,"Tracking bolt did not deliver its own contact damage");
            }
            check(!projectiles(cast,true).isEmpty(),"Need live children for exit control");
            check(GuardianLoadouts.selectElement(p,GuardianElement.ARC).accepted()&&projectiles(cast,true).isEmpty(),"Branch exit left live child projectiles");
        }finally{p.getScoreboard().removePlayerTeam(team);enemy.discard();ally.discard();covered.discard();}
    }
    private static void check(boolean pass,String message){if(!pass)throw new GameTestAssertException(message);}
}
