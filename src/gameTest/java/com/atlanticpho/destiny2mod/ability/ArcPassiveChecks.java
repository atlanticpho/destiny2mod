package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import java.util.*;
import static com.atlanticpho.destiny2mod.ability.ArcPassives.*;

/** Exercise real combat subscribers in both the dedicated and the isolated integrated server. */
public final class ArcPassiveChecks {
    private static final SourcePerkBridge bridge=new SourcePerkBridge();
    private static void require(boolean value,String reason){if(!value)throw new AssertionError(reason);}
    private static void passed(String label){System.out.println("[ArcPassive] PASS "+label);}
    private final ServerPlayer p;
    private final ArrayList<Zombie> mobs=new ArrayList<>();
    private final net.minecraft.world.phys.Vec3 base;
    private final PlayerTickEvent.Post event;
    public ArcPassiveChecks(ServerPlayer owner){p=owner;base=p.position();event=new PlayerTickEvent.Post(p);}
    private void reset(){
        for(var z:mobs)z.discard();mobs.clear();
        GuardianAbilities.cancel(p);SourcePerkBridge.clear(p);
        p.setPos(base);p.setDeltaMovement(0,0,0);p.setOnGround(true);p.setYRot(0);p.setXRot(0);p.setSprinting(false);
        p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),0);
        p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),0);
        p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),0);
        p.setData(ModAttachmentTypes.AMPLIFIED.get(),0);
        p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);
        p.setData(ModAttachmentTypes.ABILITY_CAST.get(),0);
        p.setData(ModAttachmentTypes.PLAYER_SHIELD.get(),0f);
        p.setHealth(p.getMaxHealth());p.invulnerableTime=0;
    }
    private void config(GuardianClass kind,long a,long b,Long... f){
        reset();
        var l=new GuardianLoadout(kind,GuardianElement.ARC,List.of(a,b),List.of(f));
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),kind);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),l);
        for(long id:l.aspects())if(id!=0)require(GuardianSkillDefinitions.runtimeAvailable(l,"aspect",id),"aspect "+id);
        for(long id:f)require(GuardianSkillDefinitions.runtimeAvailable(l,"fragment",id),"fragment "+id);
        require(active(p)!=null,"active Arc owner");
    }
    private Zombie spawn(double x,double z){
        var m=EntityType.ZOMBIE.create(p.level());m.setPos(base.add(x,0,z));m.setNoAi(true);m.setNoGravity(true);
        p.serverLevel().addFreshEntity(m);mobs.add(m);return m;
    }
    private void slide(){
        p.setOnGround(true);p.setSprinting(true);p.setDeltaMovement(0,0,.4);p.removeData(ModAttachmentTypes.SLIDE_STATE.get());
        GuardianSlideEvents.request(p,1);require(GuardianSlideEvents.isSliding(p),"enter slide");
    }
    private void attack(Zombie front,float damage){
        var src=p.damageSources().mobAttack(front);
        if(!(p instanceof net.neoforged.neoforge.common.util.FakePlayer)){
            boolean damaged=p.hurt(src,damage);
            System.out.println("[ArcPassive] hurt="+damaged+" invulnerable="+p.isInvulnerableTo(src)
                    +" changing="+p.isChangingDimension()+" difficulty="+p.level().getDifficulty()+" source="+src.getSourcePosition()+" pos="+p.position());
            return;
        }
        // A new FakePlayer has spawn protection. Deliver the same damage event
        // pair explicitly on that fixture; the client scenario uses real hurt().
        var data=new net.neoforged.neoforge.common.damagesource.DamageContainer(src,damage);
        var incoming=new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(p,data);
        ArcPassives.incoming(incoming);
        if(incoming.isCanceled())return;
        p.setHealth(p.getHealth()-incoming.getAmount());
        ArcPassives.damage(new net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post(p,data));
    }
    private void step(int n){for(int i=0;i<n;i++)ArcPassives.tick(event);}
    private boolean blind(Zombie t){return t.getData(ModAttachmentTypes.ARC_BLIND.get())>0;}
    private void hit(Zombie t,ArmorStat stat,float amount){
        t.invulnerableTime=0;
        require(ArmorEffects.hurt(p,t,stat,amount,p.damageSources().playerAttack(p)),"damage "+stat);
    }
    private Zombie scene;
    public void finish(){reset();}
    public void lowerShield(){p.setSprinting(false);step(1);}
    public void breakShield(){
        p.setSprinting(true);step(20);
        boolean saved=p.isInvulnerable();
        try{
            p.setInvulnerable(false);
            attack(scene,10);
            require(p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())>0,"shield did not break");
        }finally{p.setInvulnerable(saved);}
    }
    public void amplifySoul(){p.setData(ModAttachmentTypes.AMPLIFIED.get(),300);GuardianAbilities.sync(p);}
    public void endSoul(){clear(p);}
    public void again(){hit(scene,ArmorStat.MELEE,4);}
    public void prepare(int i){
        switch(i){
            case 0->config(GuardianClass.WARLOCK,SOUL,0);
            case 1->config(GuardianClass.WARLOCK,SENTRY,0);
            case 2->config(GuardianClass.WARLOCK,MIND,0);
            case 3->config(GuardianClass.HUNTER,ASCENSION,0);
            case 4->config(GuardianClass.TITAN,JUGGERNAUT,0);
            case 5->config(GuardianClass.HUNTER,TEMPEST,0);
            case 6->config(GuardianClass.WARLOCK,SURGE,0);
            case 7->config(GuardianClass.HUNTER,CURRENT,0);
            default->{config(GuardianClass.TITAN,0,0);return;}
        }
        scene=spawn(i==6?1:i==1||i==4?2:0,i==2?9:i==6?6:4);scene.addTag("arc_aspect_qa");
        scene.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(net.minecraft.world.item.Items.IRON_HELMET));
        scene.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(200);scene.setHealth(200);
    }
    public void surgeFixture(int terrain){
        if(terrain==1){
            scene.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_ABSORPTION).setBaseValue(40);
            scene.setAbsorptionAmount(40);
        }
        if(terrain==4)scene.setPos(base.add(4.97,1,5.8));
        if(terrain==5){scene.setBaby(true);scene.setPos(base.add(4.85,1,6.75));}
        if(terrain>=8)scene.discard();
    }
    public void fire(int i){
        switch(i){
            case 0->soul(p,p);
            case 1->{
                for(int n=0;n<6;n++)hit(spawn(3,4),ArmorStat.GRENADE,500);
                require(request(p,1),"sentry");
            }
            case 2->hit(scene,ArmorStat.GRENADE,500);
            case 3->{p.setOnGround(false);require(ascend(p),"ascension");}
            case 4->{p.setSprinting(true);step(20);}
            case 5,6->{slide();require(request(p,2),"slide");}
            case 7->{dodged(p);hit(scene,ArmorStat.MELEE,4);}
        }
    }
    public void run(){
        int prior=p.tickCount;
        try{
            config(GuardianClass.HUNTER,FLOW,CURRENT,FREQUENCY,SHOCK,IONS,DISCHARGE);
            var t=spawn(0,2);
            hit(t,ArmorStat.GRENADE,2);require(SourcePerkBridge.jolted(t),"grenade jolt");passed("Shock");
            dodged(p);require(reach(p,3)>3,"dodge primes melee");
            hit(t,ArmorStat.MELEE,2);require(blind(t)&&reach(p,3)==3,"blind and consume melee bonus");passed("Lethal Current");
            require(weaponBonus(p,false)>0,"stability bonus");passed("Frequency");
            p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),300);
            hit(t,ArmorStat.MELEE,500);require(!t.isAlive()&&bridge.amplified(p)&&weaponBonus(p,true)>40,"amplified reload");passed("Flow State");
            int bolts=bridge.boltCharges(p);step(7);
            require(p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())<300,"trace collected");passed("Ions");
            require(bridge.boltCharges(p)>bolts,"trace bolt");passed("Discharge pickup");
            config(GuardianClass.HUNTER,ASCENSION,0);
            var ascending=spawn(0,2);p.setOnGround(false);
            ArcClassAbilities.dodge(p,0,0);
            require(bridge.amplified(p)&&p.getDeltaMovement().y>0&&SourcePerkBridge.jolted(ascending)
                &&p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())>0,"ascension burst");passed("Ascension");
            config(GuardianClass.HUNTER,TEMPEST,0,MOMENTUM);
            var swept=spawn(0,3);slide();
            var gun=new ItemStack(ModRegistry.SWEET_BUSINESS_GUN.get());
            p.getInventory().setItem(p.getInventory().selected,gun);
            gun.set(ModDataComponents.GUN_AMMO.get(),0);
            pickedAmmo(p);
            require(bridge.boltCharges(p)>0,"ammo slide charge");passed("Momentum");
            var distant=spawn(0,8);
            var outside=spawn(3,5);
            require(request(p,2)&&!SourcePerkBridge.jolted(swept),"uppercut cannot hit at cast");
            step(1);
            require(!SourcePerkBridge.jolted(swept),"uppercut before launch");
            step(4);
            require(SourcePerkBridge.jolted(swept)&&swept.getDeltaMovement().y>0
                &&!SourcePerkBridge.jolted(distant),"near target before far target");
            double impulse=swept.getDeltaMovement().y;
            step(7);
            require(SourcePerkBridge.jolted(distant)&&!SourcePerkBridge.jolted(outside)
                &&swept.getDeltaMovement().y==impulse,"uppercut spent or outside corridor");
            passed("Tempest Strike");
            config(GuardianClass.WARLOCK,SURGE,MIND);
            var materialize=spawn(1,6);slide();
            boolean activated=request(p,2);
            require(activated&&(p instanceof net.neoforged.neoforge.common.util.FakePlayer||p.distanceToSqr(base)>4)&&bridge.amplified(p)&&SourcePerkBridge.jolted(materialize),
                "movement and landing activated="+activated+" delta="+p.position().subtract(base)+" amp="+bridge.amplified(p)+" jolt="+SourcePerkBridge.jolted(materialize));passed("Lightning Surge");
            config(GuardianClass.WARLOCK,MIND,SOUL);
            var soulTarget=spawn(0,3);soul(p,p);step(1);
            require(soulTarget.getHealth()<soulTarget.getMaxHealth(),"soul projectile damage");passed("Arc Soul");
            hit(soulTarget,ArmorStat.GRENADE,500);step(9);
            require(bridge.amplified(p),"mind trace grants amplification");passed("Electrostatic Mind");
            config(GuardianClass.WARLOCK,SENTRY,0);
            for(int i=0;i<6;i++){var victim=spawn(0,2);hit(victim,ArmorStat.GRENADE,500);}
            var near=spawn(0,4);var chain=spawn(2,4);
            require(request(p,1),"sentry charged");step(1);
            require(blind(near)&&blind(chain)&&bridge.boltCharges(p)>=2&&chain.getHealth()<chain.getMaxHealth(),"sentry chain");passed("Ionic Sentry");
            config(GuardianClass.TITAN,TOUCH,KEEP,FOCUS,HASTE,MAGNITUDE);
            p.setData(ModAttachmentTypes.ARC_GRENADE.get(),ArcLoadout.Grenade.LIGHTNING.ordinal());
            require(ArcAbilities.pulseLifetime(has(p,MAGNITUDE))==ArcAbilities.pulseLifetime(false)+3*ArcAbilityRules.PULSE_INTERVAL,"extended grenade clock");passed("Magnitude timing");
            ArcAbilities.request(p,1);
            require(p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==0&&VoidGrenadeCharge.spareCharging(p),"first charge");
            require(VoidGrenadeCharge.spendDouble(p,1000)>0,"second charge pays existing debt");passed("Touch of Thunder lightning reserve");
            classCast(p);require(bridge.boltCharges(p)>=3,"ally bolt charge");passed("Storm's Keep");
            p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),300);p.setSprinting(true);p.tickCount=100;
            step(20);require(p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())<300,"sprint charge");passed("Focus");
            var total=new ArrayList<>(List.of(50,50,50,50,50,50));applyStats(p,total);
            require(total.get(ArmorStat.HEALTH.ordinal())==70,"sprint stats");passed("Haste");
            config(GuardianClass.TITAN,JUGGERNAUT,KNOCKOUT,RECHARGE,FEEDBACK,RESISTANCE,INSTINCT);
            p.setSprinting(true);step(20);var front=spawn(0,2);float health=p.getHealth();
            attack(front,4);
            require(p.getHealth()==health&&bridge.boltCharges(p)>0,"forward shield health="+p.getHealth()+" bolts="+bridge.boltCharges(p)+" sprint="+p.isSprinting()+" cooldown="+p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get()));passed("Juggernaut");
            p.setSprinting(false);step(1);p.setHealth(5);p.invulnerableTime=0;
            p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),200);
            p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),200);
            step(1);require(p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==190&&p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==190,"critical cooldown");passed("Recharge");
            spawn(2,1);spawn(-2,1);attack(front,2);
            require(SourcePerkBridge.jolted(front),"critical burst");passed("Instinct");
            require(p.getHealth()>3,"resistance");passed("Resistance");
            var low=spawn(0,3);low.setHealth(6);hit(low,ArmorStat.MELEE,2);
            require(low.getHealth()<4,"feedback multiplier");passed("Feedback");
            require(reach(p,3)>3,"knockout reach");hit(low,ArmorStat.MELEE,500);
            require(bridge.amplified(p)&&p.getHealth()>4,"knockout heal");passed("Knockout");
            config(GuardianClass.TITAN,KEEP,TOUCH,VOLTS,BRILLIANCE,AMPLITUDE,BEACONS);
            var fin=spawn(0,2);fin.setHealth(2);p.swinging=false;
            VoidFinisher.request(p);require(bridge.amplified(p)&&bridge.boltCharges(p)>0,"finisher");passed("Volts");
            var special=new ItemStack(ModRegistry.MOUNTAINTOP_GUN.get());
            special.set(ModDataComponents.WEAPON_ELEMENT.get(),WeaponElement.ARC);
            var shot=ShotContext.capture(p,special);
            var target=spawn(0,3);var other=spawn(1,3);
            var source=shot.damageSource(p.damageSources().playerAttack(p),false);
            target.hurt(source,500);
            if(GunDataAccess.ammoType(special)!=AmmoType.PRIMARY){require(blind(other),"special arc kill");passed("Beacons");}
            else System.out.println("[ArcPassive] unavailable ammo data in dedicated environment");
            MeleeCombat.blind(other,40);
            var other2=spawn(2,3);
            special.set(ModDataComponents.WEAPON_ELEMENT.get(),WeaponElement.KINETIC);
            other.hurt(ShotContext.capture(p,special).damageSource(p.damageSources().playerAttack(p),true),500);
            require(blind(other2),"blind precision explosion");passed("Brilliance");
            var orbs=p.level().getEntitiesOfClass(OrbOfPower.class,p.getBoundingBox().inflate(10),o->p.getUUID().equals(o.creator()));
            require(!orbs.isEmpty(),"orb generation");passed("Amplitude");orbs.forEach(OrbOfPower::discard);
        }finally{p.tickCount=prior;reset();}
    }
}
