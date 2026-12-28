package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.combat.SourcePerkBridge;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Exercise the actual server request router with both imported Arc melees.
 * Client key delivery and native visuals/audio remain separate checks. */
@GameTestHolder("destiny2mod_arc_integration") @PrefixGameTestTemplate(false)
public final class NativeArcDispatchTests {
    @GameTest(template="empty",timeoutTicks=30)
    public static void staffGroundHeavyOwnsBothMeleeGesturesAndOrdinaryMeleeReturns(GameTestHelper h){
        for(int choice=0;choice<2;choice++)for(int slot:new int[]{2,4})checkDispatch(h,choice,slot,false);
        h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=30)
    public static void staffAirSlamOwnsBothMeleeGesturesAndOrdinaryMeleeReturns(GameTestHelper h){
        for(int choice=0;choice<2;choice++)for(int slot:new int[]{2,4})checkDispatch(h,choice,slot,true);
        h.succeed();
    }
    private static void checkDispatch(GameTestHelper h,int choice,int slot,boolean airborne){
        var owner=player(h);
        try{
            NativeMeleeAnimations.select(owner,choice);var melee=NativeMeleeAnimations.selected(owner);
            check(melee!=null&&melee.inventoryHash()==(choice==0?2716335211L:2716335210L),"fixture selected actual combination/disorienting loadout");
            NativeSuperAnimations.select(owner,0);
            check(NativeSuperAnimations.selected(owner)==null,"fixture chose existing Arc Staff simulation");
            owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
            owner.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),311);
            GuardianAbilities.request(owner,3);
            var cast=ArcClassAbilities.trackingAction(owner);
            check(cast!=null&&cast.action()==27&&owner.getData(ModAttachmentTypes.SUPER_CHARGE.get())==0,"normal F enters and pays for staff once");
            // Advance the real staff production handler through its cast to idle;
            // do not manufacture an active-super attachment or a private State.
            for(int tick=0;tick<=HunterActionRules.STAFF_CAST;tick++)ArcClassAbilities.tick(new PlayerTickEvent.Post(owner));
            var idle=ArcClassAbilities.trackingAction(owner);
            check(idle!=null&&idle.action()==28,"production cast handler reached staff idle");
            // The production selector checks support under the actual hitbox.
            if (!airborne) h.getLevel().setBlockAndUpdate(BlockPos.containing(owner.position().add(0,-1,0)),
                net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
            owner.setOnGround(!airborne);
            int lifetime = NativeArcStaffAttackSource.start(!airborne,true).hostLifetime();
            owner.setData(ModAttachmentTypes.SUPER_ACTIVE.get(), 14+lifetime-1);
            GuardianAbilities.request(owner,slot);
            check(ArcClassAbilities.trackingAction(owner)==idle
                &&owner.getData(ModAttachmentTypes.SUPER_ACTIVE.get())==14+lifetime-1,
                "unfunded Staff attack must preserve the idle phase and exact energy");
            owner.setData(ModAttachmentTypes.SUPER_ACTIVE.get(), 14+lifetime);
            int before=owner.getData(ModAttachmentTypes.SUPER_ACTIVE.get());
            int ordinaryCooldown=owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get());
            GuardianAbilities.request(owner,slot);
            var attack=ArcClassAbilities.trackingAction(owner);
            check(attack!=null&&attack.action()==(airborne?GuardianActionPacket.ARC_STAFF_AIR_SLAM:30),"active staff receives gesture "+slot+" with melee "+melee.inventoryHash());
            check(owner.getData(ModAttachmentTypes.SUPER_ACTIVE.get())==before-14,"heavy input spends the staff attack budget");
            check(owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==ordinaryCooldown,"staff heavy does not spend ordinary melee energy");
            check(GuardianActionAuthority.tracking(owner,GuardianActionAuthority.Channel.HUNTER_THROW)==null,"ordinary melee action cannot intercept active staff");
            GuardianAbilities.cancel(owner);
            check(owner.getData(ModAttachmentTypes.SUPER_ACTIVE.get())==0,"common cleanup exits the active staff");
            owner.setOnGround(true);owner.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),0);
            GuardianAbilities.request(owner,2);
            var ordinary=choice==0?ArcClassAbilities.trackingAction(owner):GuardianActionAuthority.tracking(owner,GuardianActionAuthority.Channel.HUNTER_THROW);
            check(ordinary!=null&&ordinary.action()==25,"both charged Hunter choices publish their A561CF51 body after staff ends");
            check(owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==600,"ordinary melee resumes its own charge cost");
        }finally{GuardianAbilities.cancel(owner);SourcePerkBridge.clear(owner);owner.discard();}
    }
    @GameTest(template="empty",batch="arc_small_abilities",timeoutTicks=30)
    public static void arcWarlockMeleesUsePaidReleaseAndAmplifiedBranches(GameTestHelper h){
        for(boolean amplified:new boolean[]{false,true}){
            var owner=warlock(h);
            var targets=new java.util.ArrayList<net.minecraft.world.entity.monster.Zombie>();
            try{
                var origin=owner.position();
                for(int x:new int[]{0,-5,5,-10,10,-15,15}){
                    var target=net.minecraft.world.entity.EntityType.ZOMBIE.create(h.getLevel());
                    target.setNoAi(true);target.setNoGravity(true);target.setPos(origin.add(x,0,3));
                    h.getLevel().addFreshEntity(target);targets.add(target);
                }
                ArcClassAbilities.choose(owner,"melee",1);
                owner.setData(ModAttachmentTypes.AMPLIFIED.get(),amplified?100:0);
                GuardianAbilities.request(owner,2);
                var cast=ArcClassAbilities.trackingAction(owner);
                check(cast!=null&&cast.action()==40,"selected chain uses the normal melee input");
                var profile=NativeMeleeGameplay.profile(1232050831L);
                check(NativeMeleeGameplay.charges(owner,profile)==1,"only one reserve spent");
                pumpClass(owner,profile.releaseTick()-1);
                check(targets.stream().allMatch(t->t.getHealth()==t.getMaxHealth()),"no premature chain damage");
                pumpClass(owner,1);
                long hits=targets.stream().filter(t->t.getHealth()<t.getMaxHealth()).count();
                check(hits==(amplified?7:4),"chain paths struck "+hits+" in amplified="+amplified);
            }finally{
                targets.forEach(net.minecraft.world.entity.Entity::discard);GuardianAbilities.cancel(owner);SourcePerkBridge.clear(owner);owner.discard();
            }
        }
        h.succeed();
    }
    @GameTest(template="empty",batch="arc_small_abilities",timeoutTicks=30)
    public static void ballLightningStrikesBelowAndRiftKeepsAcceptedChoice(GameTestHelper h){
        var owner=warlock(h);
        var target=net.minecraft.world.entity.EntityType.ZOMBIE.create(h.getLevel());
        try{
            target.setNoAi(true);target.setNoGravity(true);target.setPos(owner.position().add(0,-3,4));h.getLevel().addFreshEntity(target);
            ArcClassAbilities.choose(owner,"melee",0);GuardianAbilities.request(owner,2);
            var cast=ArcClassAbilities.trackingAction(owner);
            check(cast!=null&&cast.action()==26,"selected ball uses the normal melee input");
            pumpClass(owner,NativeMeleeGameplay.profile(1232050830L).releaseTick());
            check(target.getHealth()==target.getMaxHealth(),"ball must fly before the downward strike");
            var balls=h.getLevel().getEntitiesOfClass(com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity.class,
                owner.getBoundingBox().inflate(6),ball->ball.inventoryHash()==1232050830L&&ball.getOwner()==owner);
            check(balls.size()==1&&balls.getFirst().castIdentity()>0,"paid release created one tracked projectile");
            ArcClassAbilities.cancel(owner);
            for(int i=0;i<8&&!balls.getFirst().isRemoved();i++)balls.getFirst().tick();
            check(target.getHealth()<target.getMaxHealth()&&balls.getFirst().isRemoved(),"released ball struck below its path after the casting body ended");
            ArcClassAbilities.choose(owner,"class",0);GuardianAbilities.request(owner,0);ArcClassAbilities.choose(owner,"class",1);
            pumpClass(owner,16);var field=NativeArcRiftLifecycle.tracking(owner);
            check(field!=null&&field.inventoryHash()==25156515L,"deployed field owns the healing rift accepted before selection changed");
        }finally{target.discard();GuardianAbilities.cancel(owner);SourcePerkBridge.clear(owner);owner.discard();}
        h.succeed();
    }
    @GameTest(template="empty",batch="arc_small_abilities",timeoutTicks=30)
    public static void amplifiedBallUsesThreeSeparateDownwardStrikes(GameTestHelper h){
        var owner=warlock(h);
        var target=net.minecraft.world.entity.EntityType.ZOMBIE.create(h.getLevel());
        try{
            ArcClassAbilities.choose(owner,"melee",0);
            owner.setData(ModAttachmentTypes.AMPLIFIED.get(),80);
            GuardianAbilities.request(owner,2);
            pumpClass(owner,NativeMeleeGameplay.profile(1232050830L).releaseTick());
            var ball=h.getLevel().getEntitiesOfClass(com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity.class,
                    owner.getBoundingBox().inflate(5),entity->entity.getOwner()==owner&&entity.inventoryHash()==1232050830L).getFirst();
            owner.setData(ModAttachmentTypes.AMPLIFIED.get(),0);
            ArcClassAbilities.cancel(owner);
            target.setNoAi(true);target.setNoGravity(true);
            target.setPos(ball.position().add(ball.getDeltaMovement()).add(0,-3,0));
            h.getLevel().addFreshEntity(target);
            ball.tick();
            check(ball.isResting()&&!ball.isRemoved()&&target.getHealth()<target.getMaxHealth(),"paid amplified first strike");
            target.setPos(ball.position().add(6,-3,0));float health=target.getHealth();
            for(int i=0;i<10;i++)ball.tick();
            check(!ball.isRemoved()&&target.getHealth()==health,"second strike re-queries recipients at the stationary carrier");
            target.setPos(ball.position().add(0,-3,0));target.invulnerableTime=0;
            for(int i=0;i<9;i++)ball.tick();
            check(!ball.isRemoved()&&target.getHealth()==health,"no strike before the half-second interval");
            ball.tick();
            check(ball.isRemoved()&&target.getHealth()<health,"third strike and source carrier retirement");
        }finally{target.discard();GuardianAbilities.cancel(owner);SourcePerkBridge.clear(owner);owner.discard();}
        h.succeed();
    }
    @GameTest(template="empty",batch="arc_small_abilities",timeoutTicks=30)
    public static void allArcAirMovementSelectionsReachTheirServerAction(GameTestHelper h){
        int accepted=0;
        for(var kind:GuardianClass.values()){
            var options=GuardianMobility.options(kind,GuardianElement.ARC);
            for(int i=0;i<options.size();i++){
                var owner=player(h,kind,45);
                try{
                    var option=options.get(i);
                    GuardianMobility.select(owner,i);owner.setOnGround(false);
                    owner.setData(ModAttachmentTypes.LAST_AIR_JUMP.get(),owner.level().getGameTime()-5);
                    com.atlanticpho.destiny2mod.armor.GuardianMovementEvents.requestJump(owner);
                    var channel=switch(kind){
                        case HUNTER->option.mode()==GuardianMobility.Mode.BLINK?GuardianActionAuthority.Channel.HUNTER_BLINK:GuardianActionAuthority.Channel.HUNTER_JUMP;
                        case TITAN->GuardianActionAuthority.Channel.LIFT;
                        case WARLOCK->GuardianActionAuthority.Channel.GLIDE;
                    };
                    var packet=GuardianActionAuthority.tracking(owner,channel);
                    check(packet!=null,"normal jump input published "+option.mode());
                    if(kind==GuardianClass.WARLOCK){
                        var state=GuardianMobility.flightSnapshot(owner);
                        check(state.get("inventory_hash").equals(option.inventoryHash())&&state.containsKey("native_parameters"),"selected glide owns source parameters");
                    }
                    accepted++;
                }finally{GuardianAbilities.cancel(owner);owner.discard();}
            }
        }
        check(accepted==10,"all ten selectable Arc air movements ran");h.succeed();
    }
    @GameTest(template="empty",batch="arc_small_abilities",timeoutTicks=30)
    public static void barricadesDeployTheirAcceptedStyleAndThrusterPublishesFacing(GameTestHelper h){
        for(int style=0;style<3;style++){
            var owner=player(h,GuardianClass.TITAN,54);
            BarricadeEntity field=null;
            var floor=new java.util.HashMap<BlockPos,net.minecraft.world.level.block.state.BlockState>();
            try{
                var base=owner.blockPosition().below();
                for(var pos:BlockPos.betweenClosed(base.offset(-4,0,-4),base.offset(4,0,4))){
                    floor.put(pos.immutable(),h.getLevel().getBlockState(pos));
                    h.getLevel().setBlockAndUpdate(pos,net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
                }
                owner.setYRot(73);owner.setData(ModAttachmentTypes.RALLY_BARRICADE.get(),style==1);
                owner.setData(ModAttachmentTypes.THRUSTER.get(),style==2);
                GuardianAbilities.request(owner,0);
                if(style==2){
                    var motion=ArcMobility.trackingAction(owner);
                    check(motion!=null&&motion.action()==22&&motion.facing()==73,"paid Thruster publishes the cast yaw");
                    check(owner.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())>0,"Thruster spent class energy");
                }else{
                    var cast=GuardianAbilities.trackingAction(owner);
                    check(cast!=null&&cast.action()==(style==1?4:3),"barricade cast accepted");
                    owner.setData(ModAttachmentTypes.RALLY_BARRICADE.get(),style==0);
                    for(int t=0;t<AbilityRules.DEPLOY_TICK;t++)GuardianAbilities.tick(new PlayerTickEvent.Post(owner));
                    field=h.getLevel().getEntitiesOfClass(BarricadeEntity.class,owner.getBoundingBox().inflate(5),b->owner.getUUID().equals(b.owner)).stream().findFirst().orElse(null);
                    check(field!=null&&field.rally()==(style==1),"deployed the accepted barricade style");
                    verifyCover(h,owner,field,style==1);
                    check(owner.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())>0,"deployed field spent class energy");
                }
            }finally{
                if(field!=null)field.discard();
                GuardianAbilities.cancel(owner);owner.discard();
                floor.forEach((pos,previous)->h.getLevel().setBlockAndUpdate(pos,previous));
            }
        }
        h.succeed();
    }
    @GameTest(template="empty",batch="arc_small_abilities",timeoutTicks=30)
    public static void hunterTapOnCooldownReachesBasicMelee(GameTestHelper h){
        for(int choice=0;choice<2;choice++){
            var owner=player(h);
            try{
                NativeMeleeAnimations.select(owner,choice);
                var melee=NativeMeleeAnimations.selected(owner);
                owner.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),311);
                var input=new MeleeInput();
                int slot=melee.requestSlot(input.update(false,true,true),false);
                check(slot==MeleeInput.TAP,"tap on cooldown reaches the server");
                check(melee.requestSlot(MeleeInput.HOLD,false)==MeleeInput.NONE,"charged gesture needs energy");
                GuardianAbilities.request(owner,slot);
                var cast=ArcClassAbilities.trackingAction(owner);
                check(cast!=null&&cast.action()==9,"cooldown tap starts ordinary melee");
                check(owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==311,"basic melee preserves recharge");
            }finally{GuardianAbilities.cancel(owner);SourcePerkBridge.clear(owner);owner.discard();}
        }
        h.succeed();
    }

    @GameTest(template="empty",batch="arc_small_abilities",timeoutTicks=30)
    public static void thunderclapResolvesGroundContactAtRelease(GameTestHelper h){
        for(boolean grounded:new boolean[]{false,true})for(boolean manual:new boolean[]{false,true}){
            var owner=player(h,GuardianClass.TITAN,30);
            var channel=GuardianActionAuthority.Channel.ARC;
            try{
                NativeArcSuperTests.learn(owner,"melee",2708585279L);
                check(ArcLoadout.select(owner,false,ArcLoadout.Melee.THUNDERCLAP.ordinal())==1,"equipped learned Thunderclap");
                GuardianAbilities.request(owner,7);
                var charge=GuardianActionAuthority.tracking(owner,channel);
                check(charge!=null&&charge.action()==14,"charge began through the normal input route");
                owner.setOnGround(grounded);
                if(manual)GuardianAbilities.request(owner,8);
                else for(int i=0;i<(grounded?ArcExpansionRules.THUNDER_CHARGE:1);i++)ArcAbilities.tick(new PlayerTickEvent.Post(owner));
                var release=GuardianActionAuthority.tracking(owner,channel);
                if(grounded){
                    check(release!=null&&release.action()==15,"grounded charge published its release");
                    check(com.atlanticpho.destiny2mod.network.GuardianActionIdentity.cast(charge.instance())==
                          com.atlanticpho.destiny2mod.network.GuardianActionIdentity.cast(release.instance()),"release kept the accepted cast");
                    GuardianAbilities.request(owner,8);
                    check(GuardianActionAuthority.tracking(owner,channel)==release,"duplicate key-up cannot publish another release");
                }else{
                    check(release==null&&owner.getData(ModAttachmentTypes.ARC_BUSY.get())==0,"leaving ground cancels the held charge");
                }
                check(owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==(grounded?ArcAbilityRules.MELEE_COOLDOWN:0),"only a grounded release spends energy");
            }finally{GuardianAbilities.cancel(owner);SourcePerkBridge.clear(owner);owner.discard();}
        }
        h.succeed();
    }

    @GameTest(template="empty",batch="arc_small_abilities",timeoutTicks=30)
    public static void chainLightningStopsAtCoverBeforeFirstContact(GameTestHelper h){
        var owner=warlock(h);
        var target=net.minecraft.world.entity.EntityType.ZOMBIE.create(h.getLevel());
        var cover=BlockPos.containing(owner.getEyePosition().add(0,0,2));
        var previous=h.getLevel().getBlockState(cover);
        try{
            target.setNoAi(true);target.setNoGravity(true);target.setPos(owner.position().add(0,0,4));
            h.getLevel().addFreshEntity(target);
            h.getLevel().setBlockAndUpdate(cover,net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
            ArcClassAbilities.choose(owner,"melee",1);
            GuardianAbilities.request(owner,2);
            var cast=ArcClassAbilities.trackingAction(owner);
            check(cast!=null&&cast.action()==40,"accepted chain cast into cover");
            pumpClass(owner,NativeMeleeGameplay.profile(1232050831L).releaseTick());
            check(target.getHealth()==target.getMaxHealth(),"covered target received no damage");
        }finally{
            h.getLevel().setBlockAndUpdate(cover,previous);
            target.discard();GuardianAbilities.cancel(owner);SourcePerkBridge.clear(owner);owner.discard();
        }
        h.succeed();
    }
    @GameTest(template="empty",batch="arc_small_abilities",timeoutTicks=60)
    public static void classAspectsAndFragments(GameTestHelper h){
        var p=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"ArcChecks")){
            @Override public boolean hasDisconnected(){return false;}
            @Override public boolean isInvulnerableTo(net.minecraft.world.damagesource.DamageSource source){return false;}
        };
        p.setGameMode(GameType.SURVIVAL);p.setNoGravity(true);
        p.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(18,64,8))));p.setOnGround(true);
        p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        try{
            var at=p.blockPosition().below();var previous=p.level().getBlockState(at);
            try{
                p.level().setBlock(at,net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),2);
                h.assertTrue(!NativeArcAbilityEvents.stormAir(p,Vec3.ZERO),"supported Stormtrance");
                p.setOnGround(false);p.setPos(p.position().add(0,.25,0));
                h.assertTrue(!NativeArcAbilityEvents.stormAir(p,new Vec3(0,-.15,0)),"imminent landing");
                h.assertTrue(NativeArcAbilityEvents.stormAir(p,new Vec3(0,-.1,0)),"beyond prediction");
                h.assertTrue(NativeArcAbilityEvents.stormAir(p,new Vec3(0,.1,0)),"ascending");
                for(boolean air:new boolean[]{true,false}){
                    var packet=new com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket(p.getId(),0x100000001L,1081893460L,0,1).withStormAir(air);
                    var codec=com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket.STREAM_CODEC;
                    var buf=io.netty.buffer.Unpooled.buffer();
                    try{codec.encode(buf,packet);h.assertTrue(packet.equals(codec.decode(buf))&&!buf.isReadable(),"entry selector codec");}
                    finally{buf.release();}
                }
            }finally{p.level().setBlock(at,previous,2);p.setPos(p.position().add(0,-.25,0));p.setOnGround(true);}
            new ArcPassiveChecks(p).run();
        }finally{p.discard();}
        h.succeed();
    }
    private static void verifyCover(GameTestHelper h,ServerPlayer owner,BarricadeEntity field,boolean rally){
        var enemy=net.minecraft.world.entity.EntityType.ZOMBIE.create(h.getLevel());
        var former=net.minecraft.world.entity.EntityType.VILLAGER.create(h.getLevel());
        var start=owner.position();
        var forward=Vec3.directionFromRotation(0,owner.getYRot());
        enemy.setNoAi(true);enemy.setPos(start.add(forward.scale(6)));
        former.setNoAi(true);former.setPos(start.add(forward.scale(8)));
        h.getLevel().addFreshEntity(enemy);h.getLevel().addFreshEntity(former);
        var gun=new net.minecraft.world.item.ItemStack(com.atlanticpho.destiny2mod.registry.ModRegistry.SWEET_BUSINESS_GUN.get());
        owner.getInventory().setItem(0,gun);owner.getInventory().selected=0;
        try{
            enemy.setTarget(former);field.tick();
            check(enemy.getTarget()==owner,"cover diverts a hostile in front");
            check(BarricadeEntity.rallyCover(owner)==rally,"only the deployed rally style grants weapon bonuses");
            com.atlanticpho.destiny2mod.perk.SharedPerkEffects.fired(owner,gun);
            double range=com.atlanticpho.destiny2mod.perk.SharedPerkEffects.stat(gun,"1240592695");
            double stability=com.atlanticpho.destiny2mod.perk.SharedPerkEffects.stat(gun,"155624089");
            double reload=com.atlanticpho.destiny2mod.perk.SharedPerkEffects.stat(gun,"4188031367");
            owner.setPos(start.add(forward.scale(3)));field.tick();
            check(enemy.getTarget()==former&&!BarricadeEntity.rallyCover(owner),"front side releases diversion and rally");
            com.atlanticpho.destiny2mod.perk.SharedPerkEffects.fired(owner,gun);
            check(range-com.atlanticpho.destiny2mod.perk.SharedPerkEffects.stat(gun,"1240592695")== (rally?15:0)
                &&stability-com.atlanticpho.destiny2mod.perk.SharedPerkEffects.stat(gun,"155624089")== (rally?20:0)
                &&reload-com.atlanticpho.destiny2mod.perk.SharedPerkEffects.stat(gun,"4188031367")== (rally?30:0),"cover bonuses follow actual held state");
            owner.setPos(start);field.tick();check(enemy.getTarget()==owner,"returning to cover re-enters");
            field.discard();check(enemy.getTarget()==former&&!BarricadeEntity.rallyCover(owner),"wall retirement restores original target");
        }finally{enemy.discard();former.discard();}
    }

    @GameTest(template="empty",batch="arc_small_abilities",timeoutTicks=40)
    public static void ballisticSlamAcceptsSprintOrAnyAirborneCast(GameTestHelper h){
        for(boolean grounded:new boolean[]{true,false}){
            var owner=player(h,GuardianClass.TITAN,78);
            var tick=new PlayerTickEvent.Post(owner);
            var target=net.minecraft.world.entity.EntityType.ZOMBIE.create(h.getLevel());
            try{
                NativeArcSuperTests.learn(owner,"melee",2708585276L);
                check(ArcLoadout.select(owner,false,ArcLoadout.Melee.BALLISTIC.ordinal())==1,"equipped slam");
                GuardianAbilities.request(owner,2);
                check(ArcMobility.trackingAction(owner)==null&&owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==0,"stationary floor rejected");
                if(grounded){
                    owner.setSprinting(true);ArcAbilities.tick(tick);owner.setPos(owner.position().add(0,0,.25));ArcAbilities.tick(tick);
                    var ceiling=owner.blockPosition().above(2);
                    var saved=h.getLevel().getBlockState(ceiling);
                    try{
                        h.getLevel().setBlockAndUpdate(ceiling,net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
                        GuardianAbilities.request(owner,2);
                        check(ArcMobility.trackingAction(owner)==null&&owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==0,
                            "insufficient headroom rejects takeoff before payment");
                    }finally{h.getLevel().setBlockAndUpdate(ceiling,saved);}
                }else owner.setOnGround(false);
                GuardianAbilities.request(owner,2);
                check(ArcMobility.trackingAction(owner)!=null&&ArcMobility.trackingAction(owner).action()==20,"accepted sprint or airborne slam "+grounded);
                if(grounded)check(owner.getDeltaMovement().y>0,"ground cast starts takeoff");
                owner.setOnGround(false);
                for(int i=0;i<=ArcMobilityRules.WINDUP;i++)ArcMobility.tick(tick);
                check(owner.getDeltaMovement().y<0,"actual dive");
                target.setPos(owner.position().add(1,0,0));h.getLevel().addFreshEntity(target);
                owner.setOnGround(true);ArcMobility.tick(tick);
                check(ArcMobility.trackingAction(owner).action()==21&&new SourcePerkBridge().boltCharges(owner)==1,"one landed hit and charge");
            }finally{target.discard();GuardianAbilities.cancel(owner);SourcePerkBridge.clear(owner);owner.discard();}
        }
        h.succeed();
    }

    @GameTest(template="empty",batch="arc_small_abilities",timeoutTicks=50)
    public static void empoweringRiftPaysEnergyAndCreditsVictimAtDeath(GameTestHelper h){
        var owner=player(h,GuardianClass.WARLOCK,93);
        var enemy=net.minecraft.world.entity.EntityType.ZOMBIE.create(h.getLevel());
        enemy.setNoAi(true);enemy.setNoGravity(true);enemy.setPos(owner.position().add(1,0,0));h.getLevel().addFreshEntity(enemy);
        NativeArcSuperTests.learn(owner,"class",25156514L);
        GuardianSkillSelection.select(owner,1,1);GuardianAbilities.request(owner,0);pumpClass(owner,16);
        owner.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),200);
        owner.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),200);
        int period=owner.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get());
        h.runAfterDelay(11,()->{
            try{
                pumpClass(owner,1);
                check(owner.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==190&&owner.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==190
                    &&owner.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())==period-10,"one accepted pulse on all three energy owners");
                check(owner.getPersistentData().getLong("d2_empowered_until")>owner.level().getGameTime(),"damage boost remains active");
                var stack=new net.minecraft.world.item.ItemStack(com.atlanticpho.destiny2mod.registry.ModRegistry.SWEET_BUSINESS_GUN.get());
                owner.getInventory().setItem(0,stack);
                owner.setPos(owner.position().add(0,0,-6));
                check(ArcClassAbilities.grantsAmmoCredit(owner,enemy),"killer outside, defeated target inside");
                var drop=new net.neoforged.neoforge.event.entity.living.LivingDropsEvent(enemy,owner.damageSources().playerAttack(owner),new java.util.ArrayList<>(),true);
                var flush=new net.neoforged.neoforge.event.tick.ServerTickEvent.Post(()->true,owner.server);
                owner.getPersistentData().putInt("d2_special_drought",4);
                com.atlanticpho.destiny2mod.item.AmmoEconomy.drops(drop);drop.setCanceled(true);
                com.atlanticpho.destiny2mod.item.AmmoEconomy.flush(flush);
                check(owner.getPersistentData().getInt("d2_special_drought")==4,"cancelled drops get no credit");
                var accepted=new net.neoforged.neoforge.event.entity.living.LivingDropsEvent(enemy,owner.damageSources().playerAttack(owner),new java.util.ArrayList<>(),true);
                com.atlanticpho.destiny2mod.item.AmmoEconomy.drops(accepted);
                enemy.setPos(owner.position().add(1,0,0));
                check(!ArcClassAbilities.grantsAmmoCredit(owner,enemy),"target outside has no bonus");
                com.atlanticpho.destiny2mod.item.AmmoEconomy.flush(flush);
                check(owner.getPersistentData().getInt("d2_special_drought")==0,"retained two points of credit at death");
                GuardianAbilities.cancel(owner);enemy.setPos(owner.position().add(0,0,6));
                check(!ArcClassAbilities.grantsAmmoCredit(owner,enemy),"removed field no longer grants credit");
            }finally{enemy.discard();GuardianAbilities.cancel(owner);owner.discard();}
            h.succeed();
        });
    }
    private static void pumpClass(ServerPlayer owner,int ticks){
        for(int i=0;i<ticks;i++)ArcClassAbilities.tick(new PlayerTickEvent.Post(owner));
    }
    private static ServerPlayer warlock(GameTestHelper h){
        return player(h,GuardianClass.WARLOCK,60);
    }
    private static ServerPlayer player(GameTestHelper h){
        return player(h,GuardianClass.HUNTER,12);
    }
    // GameTest force-loads only chunks touched by its template. Keep targets and the swept lane inside.
    private static ServerPlayer player(GameTestHelper h,GuardianClass kind,int height){
        var owner=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"ArcDispatch")){
            @Override public boolean hasDisconnected(){return false;}
        };
        owner.setGameMode(GameType.SURVIVAL);owner.setNoGravity(true);
        owner.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(18,height,8))));owner.setOnGround(true);
        owner.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        owner.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),kind);
        owner.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(kind,GuardianElement.ARC));
        h.getLevel().addNewPlayer(owner);return owner;
    }
    private static void check(boolean result,String reason){if(!result)throw new GameTestAssertException(reason);}
    private NativeArcDispatchTests(){}
}
