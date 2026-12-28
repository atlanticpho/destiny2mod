package com.atlanticpho.destiny2mod.perk;

import com.atlanticpho.destiny2mod.network.ServerBlight.Audience;
import com.atlanticpho.destiny2mod.network.ServerTraitEffect;
import com.atlanticpho.destiny2mod.network.ServerTraitEffect.Phase;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.ArmorEffects;
import com.atlanticpho.destiny2mod.armor.ArmorStat;
import com.atlanticpho.destiny2mod.armor.OrbOfPower;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.entity.AmmoPickupEntity;
import com.atlanticpho.destiny2mod.entity.MountaintopGrenade;
import com.atlanticpho.destiny2mod.item.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import java.util.*;
import java.util.function.Consumer;
import static com.atlanticpho.destiny2mod.perk.RollTrait.*;

/** Delayed and spatial effects for weapon rolls. Instances belong to the firing
 * player and level. Never retain an inventory stack or look up a new roll for damage. */
@EventBusSubscriber(modid=Destiny2Mod.MODID)
public final class RollWorld {
    private static final Vec3 BLAST_OFFSET=new Vec3(1.8,.3,0);
    private RollWorld(){}
    private record Task(ServerPlayer owner,ServerLevel level,long due,Runnable run){}
    private static final ArrayDeque<Task> pending=new ArrayDeque<>();
    private static Task later(ServerPlayer p,int delay,Runnable run){
        var task=new Task(p,p.serverLevel(),p.level().getGameTime()+delay,run);
        pending.add(task);return task;
    }
    private record Mine(ServerPlayer owner,ServerLevel level,ShotContext shot,Vec3 at,LivingEntity attached,
                        net.minecraft.core.BlockPos support,long end){
        Vec3 point(){return attached==null?at:attached.getBoundingBox().getCenter();}
        boolean expired(){
            return end<=level.getGameTime()||owner.isRemoved()||!owner.isAlive()||owner.hasDisconnected()||owner.level()!=level
                    ||(attached!=null&&(!attached.isAlive()||attached.isRemoved()||attached.level()!=level))
                    ||(support!=null&&(!level.hasChunkAt(support)||level.getBlockState(support).isAir()));
        }
    }
    private static final Map<ServerPlayer,ArrayList<Mine>> traps=new IdentityHashMap<>();
    public static boolean trap(ServerPlayer owner,ShotContext shot,HitResult hit,Vec3 at){
        if(shot==null||!SharedPerkEffects.has(shot.weaponSnapshot(),"",389268985L))return false;
        var host=hit instanceof EntityHitResult h&&h.getEntity() instanceof LivingEntity e&&valid(owner,e)?e:null;
        var block=hit instanceof BlockHitResult h&&h.getType()==HitResult.Type.BLOCK?h.getBlockPos():null;
        if(block==null&&host==null)return false;
        var list=traps.computeIfAbsent(owner,k->new ArrayList<>(6));
        while(list.size()>=6)list.removeFirst();
        list.addLast(new Mine(owner,owner.serverLevel(),shot,at,host,block,owner.level().getGameTime()+200));
        return true;
    }
    private static void tickTraps(){
        if(traps.isEmpty())return;
        for(var it=traps.entrySet().iterator();it.hasNext();){
            var entry=it.next();var list=entry.getValue();list.removeIf(Mine::expired);
            if(list.isEmpty()){it.remove();continue;}
            var owner=entry.getKey();long now=owner.level().getGameTime();
            if(now%10!=0)continue;
            var hits=new IdentityHashMap<LivingEntity,ShotContext>();
            for(int i=0;i<list.size();i++){
                var mine=list.get(i);
                var from=mine.point();
                if(mine.attached!=null)hits.put(mine.attached,mine.shot);
                for(int j=0;j<i;j++){
                    var other=list.get(j);
                    if(!mine.shot.weaponId().equals(other.shot.weaponId()))continue;
                    var to=other.point();double distance=from.distanceToSqr(to);
                    if(distance<.001||distance>64||!MeleeCombat.visible(owner,from,to))continue;
                    var path=new com.atlanticpho.destiny2mod.network.ChainLightningPathPacket(owner.getId(),now,from,List.of(to));
                    net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntityAndSelf(owner,path);
                    for(var victim:owner.level().getEntitiesOfClass(LivingEntity.class,new AABB(from,to).inflate(.4),e->valid(owner,e))){
                        var box=victim.getBoundingBox().inflate(.35);
                        if((box.contains(from)||box.clip(from,to).isPresent())&&MeleeCombat.visible(owner,from,victim.getBoundingBox().getCenter()))
                            hits.putIfAbsent(victim,mine.shot);
                    }
                }
            }
            hits.forEach((victim,shot)->hurt(owner,shot,victim,46));
        }
    }
    private static final Map<LivingEntity,Poison> poisons=new IdentityHashMap<>();
    private static final Map<LivingEntity,Poison> arrowPoisons=new IdentityHashMap<>();
    @SubscribeEvent public static void stop(ServerStoppedEvent e){pending.clear();traps.clear();poisons.clear();arrowPoisons.clear();infections.clear();pools.clear();poolHits.clear();}
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        tickTraps();tickBlight();
        for(int n=pending.size();n>0;n--){
            Task task=pending.remove();
            if(task.run instanceof Poison poison&&poison.active().get(poison.target)!=poison)continue;
            var p=task.owner;
            if(!p.isAlive()||p.hasDisconnected()||p.level()!=task.level||task.level.getServer()!=event.getServer()){
                if(task.run instanceof Poison poison)poison.active().remove(poison.target);
                continue;
            }
            if(task.level.getGameTime()<task.due)pending.add(task);
            else task.run.run();
        }
    }
    /** Called once when a live projectile actually ends its flight without contact. */
    public static void missed(ServerPlayer p,ShotContext shot){
        if(!MULLIGAN.on(shot.weaponSnapshot())||p.getRandom().nextFloat()>=.2f)return;
        var g=shot.findWeapon(p);
        if(g.isEmpty()||!MULLIGAN.on(g))return;
        int ammo=g.getOrDefault(ModDataComponents.GUN_AMMO.get(),0);
        if(ammo<GunDataAccess.magazineSize(g))g.set(ModDataComponents.GUN_AMMO.get(),ammo+1);
        shot.persistWeapon(p,g);
    }
    private static boolean valid(ServerPlayer p,LivingEntity target){
        return !target.isRemoved()&&target.level()==p.level()&&MeleeCombat.enemy(p,target);
    }
    static void each(ServerPlayer p,LivingEntity center,int r,Consumer<LivingEntity> action){
        Vec3 from=center.getBoundingBox().getCenter();
        for(var target:p.level().getEntitiesOfClass(LivingEntity.class,center.getBoundingBox().inflate(r),
                e->e!=center&&valid(p,e))){
            Vec3 point=target.getBoundingBox().getCenter();
            if(point.distanceToSqr(from)<=r*r&&MeleeCombat.visible(p,from,point))action.accept(target);
        }
    }
    public static float armorBypass(ItemStack g){
        return (float)Math.clamp(TraitEffects.number(g.get(ModDataComponents.WEAPON_PERK_DATA.get()),"PIERCE","armor_ignore",0),0,1);
    }
    public static boolean severed(LivingEntity e){
        return RollEffects.active(e.getPersistentData(),"sever",e.level().getGameTime());
    }
    static void sever(LivingEntity e,long t){RollEffects.arm(e.getPersistentData(),"sever",t,120);}
    static void exhaust(LivingEntity target,long t){
        target.getPersistentData().putLong("d2_x_exhaust_until",t+100);
    }
    @SubscribeEvent public static void incoming(LivingIncomingDamageEvent event){
        var victim=event.getEntity();if(victim.level().isClientSide())return;
        var source=event.getSource();long t=victim.level().getGameTime();
        if(source instanceof ShotContext.GunDamageSource gun&&PIERCING.on(gun.shot().weaponSnapshot())){
            float ignore=armorBypass(gun.shot().weaponSnapshot());
            event.addReductionModifier(net.neoforged.neoforge.common.damagesource.DamageContainer.Reduction.ARMOR,
                    (container,absorbed)->absorbed*(1-ignore));
        }
        if(victim instanceof ServerPlayer defender && source.getEntity() instanceof LivingEntity){
            var tag=defender.getPersistentData();
            if(tag.getLong("d2_x_vanguard_until")>t)
                event.setAmount(event.getAmount()*(1-.02f*Math.clamp(tag.getInt("d2_x_vanguard_stacks"),0,3)));
        }
        if(source.getEntity() instanceof LivingEntity attacker){
            if(attacker.getPersistentData().getLong("d2_x_exhaust_until")>t)event.setAmount(event.getAmount()*(attacker instanceof net.minecraft.world.entity.player.Player?.90f:.75f));
            if(severed(attacker))event.setAmount(event.getAmount()*.6f);
            if(attacker instanceof ServerPlayer p&&!(source instanceof ShotContext.GunDamageSource)
                    &&(source instanceof ArmorEffects.AbilityDamageSource skill?skill.stat==ArmorStat.MELEE:source.is(DamageTypes.PLAYER_ATTACK))){
                var g=p.getMainHandItem();
                if(ONE_TWO.on(g)&&RollEffects.active(RollEffects.state(g),"punch",t)){
                    // MC only exposes the incoming melee amount. Scale it once.
                    event.setAmount(event.getAmount()*(SharedPerkEffects.type(g)==WeaponType.HAND_CANNON?1.75f:2.5f));
                    var s=SourcePerkEffects.selected(g);s.remove("batch_r_punch");RollEffects.save(g,s);
                }
            }
        }
        if(victim instanceof ServerPlayer p&&SUPERCONDUCTOR.on(p.getMainHandItem())
                &&SourcePerkBridge.arcDamage(source)){
            p.getPersistentData().putLong("d2_x_conductor",t+100);
            event.setAmount(event.getAmount()*.6f);
        }
    }
    static void crystal(ServerPlayer p,LivingEntity target,boolean enhanced){
        weaponCrystal(p,target.position(),enhanced);
    }
    static void corpsebloom(ServerPlayer p,LivingEntity target,boolean enhanced){
        // 80C35022 groups 4/5 have equal-weight children at -90,-45,0,45,135,180,225 degrees.
        // MC uses the incoming horizontal direction for the local forward basis.
        Vec3 origin=target.position();
        ServerTraitEffect.send(p.serverLevel(),Phase.BLOOM_ORIGIN,target.getId(),origin,origin.add(0,.1,0),14);
        Vec3 d=origin.subtract(p.position());
        int child=p.getRandom().nextInt(7);
        double base=d.horizontalDistanceSqr()>1e-8?Math.atan2(d.z,d.x):Math.toRadians(p.getYRot()+90);
        double azimuth=base+(child<4?child-2:child-1)*Math.PI/4;
        Vec3 at=origin.add(3*Math.cos(azimuth),0,3*Math.sin(azimuth));
        // Every launch work has +12 and +16 equal to .133 seconds. Round up to server ticks.
        later(p,3,()->NativeGrenadeGameplay.plantCorpsebloom(p,origin,at,enhanced));
    }
    private static void weaponCrystal(ServerPlayer p,Vec3 at,boolean enhanced){
        later(p,1,()->NativeGrenadeGameplay.plantWeaponCrystal(p,at,enhanced));
    }
    private static void hurt(ServerPlayer p,ShotContext shot,LivingEntity target,float units){
        if(!valid(p,target))return;
        var secondary=ExoticWeaponEffects.asSecondary(shot);
        target.hurt(secondary.damageSource(p.damageSources().playerAttack(p),false),PerkBallistics.units(shot.weaponSnapshot(),units));
    }
    private static List<LivingEntity> splash(ServerPlayer p,ShotContext shot,Vec3 at,double radius,float amount){
        var g=shot.weaponSnapshot();
        return PerkBallistics.splash(p,shot,at,radius,PerkBallistics.units(g,amount),PerkBallistics.units(g,amount*.5f),null,.55f);
    }
    static void flashCounter(ServerPlayer p,ItemStack gun,int duration){
        var shot=ShotContext.capture(p,gun);
        var from=p.getBoundingBox().getCenter();
        var forward=p.getLookAngle();
        // MC adapter: forward cone, linear interpolation between measured endpoints.
        each(p,p,8,e->{
            Vec3 delta=e.getBoundingBox().getCenter().subtract(from);
            double d=delta.length();
            if(delta.dot(forward)<d*.5)return;
            MeleeCombat.blind(e,duration);
            float u=(float)Math.min(1,d/8);
            hurt(p,shot,e,e instanceof net.minecraft.world.entity.player.Player?14+31*u:75+35*u);
        });
    }
    static void blast(ServerPlayer p,ShotContext shot,LivingEntity target,boolean enhanced){
        Vec3 at=target.position().add(0,target.getBbHeight()+.25,0);
        var kinetic=PerkBallistics.detonation(shot,WeaponElement.KINETIC);
        var gun=kinetic.weaponSnapshot();
        ServerTraitEffect.send(p.serverLevel(),Phase.FUSE,0,target.getBoundingBox().getCenter(),at,17);
        later(p,17,()->{
            if(!p.serverLevel().hasChunkAt(net.minecraft.core.BlockPos.containing(at)))return;
            ServerTraitEffect.send(p.serverLevel(),Phase.FLASH,0,at,at,8);
            for(var e:PerkBallistics.splashDamage(p,kinetic,at,10,PerkBallistics.units(gun,10),
                    PerkBallistics.units(gun,4),null,1)){
                MeleeCombat.blind(e,e instanceof net.minecraft.world.entity.player.Player?(enhanced?25:20):70);
            }
        });
    }
    static void chain(ServerPlayer p,ShotContext shot,LivingEntity target){
        each(p,target,7,e->{hurt(p,shot,e,42);spark(p,e);});
    }
    private static void spark(ServerPlayer p,LivingEntity e){
        p.serverLevel().sendParticles(ParticleTypes.ELECTRIC_SPARK,e.getX(),e.getY()+1,e.getZ(),12,.2,.6,.2,.06);
    }
    static void strike(ServerPlayer p,ShotContext shot,LivingEntity target){
        var at=target.getBoundingBox().getCenter();
        later(p,3,()->{
            if(SharedPerkEffects.has(shot.weaponSnapshot(),"",4148158229L))
                SourceExpandedPerks.runtime.boltCharge(p,1);
            for(var e:splash(p,shot,at,4,95)){MeleeCombat.blind(e,25);spark(p,e);}
        });
    }
    static int nanites(LivingEntity target){
        return RollEffects.stacks(target.getPersistentData(),"nanites",target.level().getGameTime());
    }
    static void attach(ServerPlayer p,ShotContext shot,LivingEntity target,int count,long t){
        var tag=target.getPersistentData();
        tag.putInt("batch_n_nanites",Math.min(15,nanites(target)+count));
        RollEffects.arm(tag,"nanites",t,180);
        var point=target.getBoundingBox().getCenter();
        com.atlanticpho.destiny2mod.network.ServerNaniteEffect.publish(p,shot,point,point,target.getId(),
            tag.getInt("batch_n_nanites"),t+180);
    }
    static void swarm(ServerPlayer p,ShotContext shot,Vec3 origin){
        // The kill owns nine seekers in total, never nine per victim.
        later(p,1,()->seek(p,shot,origin,9,60));
    }
    private static void seek(ServerPlayer p,ShotContext shot,Vec3 at,int remaining,int life){
        if(remaining<=0||life<=0)return;
        var list=p.level().getEntitiesOfClass(LivingEntity.class,new AABB(at.x-7,at.y-7,at.z-7,at.x+7,at.y+7,at.z+7),
            e->valid(p,e)&&at.distanceToSqr(e.getBoundingBox().getCenter())<=49&&MeleeCombat.visible(p,at,e.getBoundingBox().getCenter()));
        list.sort(Comparator.comparingDouble(e->e.distanceToSqr(at)));
        int used=0;
        for(var target:list){
            if(used==remaining)break;
            used++;
            flyNanite(p,shot,at,target,life);
        }
        int left=remaining-used;
        if(left>0)later(p,3,()->seek(p,shot,at,left,life-3));
    }
    // MC motion adapter. Each launch spends one seeker from the original kill.
    // Use swept contacts so fast motion cannot jump a wall or an intervening enemy.
    private static void flyNanite(ServerPlayer p,ShotContext shot,Vec3 at,LivingEntity target,int life){
        if(life<=0||!valid(p,target))return;
        var delta=target.getBoundingBox().getCenter().subtract(at);
        var next=delta.lengthSqr()<=1?at.add(delta):at.add(delta.normalize());
        var level=p.serverLevel();
        var block=level.clip(new net.minecraft.world.level.ClipContext(at,next,
            net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p));
        Vec3 end=block.getType()==HitResult.Type.MISS?next:block.getLocation();
        var shield=com.atlanticpho.destiny2mod.ability.BarricadeEntity.trace(level,at,end);
        if(shield!=null)end=shield.getLocation();
        boolean blocked=shield!=null||block.getType()!=HitResult.Type.MISS;
        LivingEntity hit=null;
        double nearest=blocked?at.distanceToSqr(end):Double.POSITIVE_INFINITY;
        for(var e:level.getEntitiesOfClass(LivingEntity.class,new AABB(at,end).inflate(.01),e->valid(p,e))){
            var box=e.getBoundingBox();
            Vec3 point=box.contains(at)?at:box.clip(at,end).orElse(null);
            if(point!=null&&at.distanceToSqr(point)<nearest){nearest=at.distanceToSqr(point);hit=e;}
        }
        if(hit!=null)end=at.add(end.subtract(at).normalize().scale(Math.sqrt(nearest)));
        com.atlanticpho.destiny2mod.network.ServerNaniteEffect.publish(p,shot,at,end,-1,1,level.getGameTime()+1);
        if(hit!=null){
            attach(p,shot,hit,1,level.getGameTime());
            hurt(p,shot,hit,77);
        }else if(!blocked&&life>1){
            later(p,1,()->flyNanite(p,shot,next,target,life-1));
        }
    }
    static void contact(ServerPlayer p,ShotContext shot,LivingEntity target,boolean precision,long t){
        var g=shot.weaponSnapshot();
        if(RollEffects.state(g).getBoolean("perfect_draw")&&SharedPerkEffects.has(g,"",2186532310L)){
            if(target.isAlive())new Poison(p,shot,target,8,5,true).schedule();
            if(precision){
                if(!(target instanceof net.minecraft.world.entity.player.Player)&&target.isAlive())MeleeCombat.blind(target,30);
                each(p,target,5,e->new Poison(p,shot,e,8,5,true).schedule());
            }
        }
        if(DEVOURER.on(g)&&target.isAlive()){
            boolean strong=RollEffects.active(RollEffects.state(g),"devourer",t);
            new Poison(p,shot,target,strong?20:7,4,false).schedule();
        }
    }
    // A refresh supersedes the prior application even when both hits land in the same tick.
    // No persistent poison token survives on the entity after a task is cancelled or finished.
    private static final class Poison implements Runnable{
        final ServerPlayer owner;
        final LivingEntity target;
        final boolean arrow;
        ShotContext shot;
        int power,left;
        long due;
        Poison(ServerPlayer owner,ShotContext shot,LivingEntity target,int power,int left,boolean arrow){
            this.owner=owner;this.shot=shot;this.target=target;this.power=power;this.left=left;this.arrow=arrow;
        }
        Map<LivingEntity,Poison> active(){return arrow?arrowPoisons:poisons;}
        void schedule(){
            var current=active().get(target);
            if(current!=null&&current.owner==owner){
                current.shot=shot;current.power=power;current.left=left;
                return;
            }
            due=current==null?owner.level().getGameTime()+11:current.due;
            active().put(target,this);
            pending.add(new Task(owner,owner.serverLevel(),due,this));
        }
        public void run(){
            active().remove(target);
            if(!valid(owner,target))return;
            if(arrow)com.atlanticpho.destiny2mod.enemy.fallen.FallenChampion.disrupt(owner,target,shot);
            hurt(owner,shot,target,power);
            if(left>1&&target.isAlive()&&!active().containsKey(target))
                new Poison(owner,shot,target,power,left-1,arrow).schedule();
        }
    }
    static void missile(ServerPlayer p,ShotContext shot,LivingEntity center){
        var at=center.getBoundingBox().getCenter();
        var targets=new ArrayList<LivingEntity>();each(p,center,14,targets::add);
        targets.stream().min(Comparator.comparingDouble(e->e.distanceToSqr(at))).ifPresent(e->guide(p,shot,at,e,16));
    }
    private static void guide(ServerPlayer p,ShotContext shot,Vec3 at,LivingEntity e,int ticks){
        later(p,1,()->{
            if(!valid(p,e))return;
            var delta=e.getBoundingBox().getCenter().subtract(at);
            var next=delta.length()<1.5?at.add(delta):at.add(delta.normalize().scale(1.5));
            if(!MeleeCombat.visible(p,at,next))return;
            p.serverLevel().sendParticles(ParticleTypes.CRIT,next.x,next.y,next.z,3,.05,.05,.05,0);
            if(delta.length()<=1.5)splash(p,shot,next,2,62);
            else if(ticks>1)guide(p,shot,next,e,ticks-1);
        });
    }
    public static boolean explosiveLauncher(ItemStack g){
        var type=SharedPerkEffects.type(g);
        if(type!=WeaponType.ROCKET_LAUNCHER&&type!=WeaponType.GRENADE_LAUNCHER)return false;
        var explosion=GunDataAccess.gunData(g).map(d->d.getBulletData().getExplosionData()).orElse(null);
        return explosion!=null&&explosion.isExplode();
    }
    public static UUID lock(ServerPlayer p,ItemStack gun,boolean aiming,Vec3 direction){
        if(!aiming||!TRACKING.on(gun))return null;
        return acquireTarget(p,direction);
    }
    private static UUID acquireTarget(ServerPlayer p,Vec3 direction){
        Vec3 eye=p.getEyePosition();
        UUID id=null;double best=.985;
        for(var target:p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().expandTowards(direction.scale(90)).inflate(12),e->valid(p,e))){
            Vec3 point=target.getBoundingBox().getCenter();
            double dot=point.subtract(eye).normalize().dot(direction);
            if(dot>best&&MeleeCombat.visible(p,eye,point)){best=dot;id=target.getUUID();}
        }
        return id;
    }
    public static void guideCharge(ServerPlayer p,com.atlanticpho.destiny2mod.entity.DestinyBullet bullet,Vec3 direction){
        UUID id=acquireTarget(p,direction);
        if(id!=null&&p.serverLevel().getEntity(id) instanceof LivingEntity victim)
            bullet.setHomingTarget(victim,10,96);
    }
    public static void steer(MountaintopGrenade rocket,UUID id){
        if(!(rocket.level() instanceof ServerLevel level)||!(rocket.getOwner() instanceof ServerPlayer p)
                ||!(level.getEntity(id) instanceof LivingEntity e)||!valid(p,e))return;
        Vec3 vel=rocket.getDeltaMovement(),desired=e.getBoundingBox().getCenter().subtract(rocket.position()).normalize();
        if(vel.dot(desired)<=0)return;
        rocket.setDeltaMovement(vel.normalize().scale(.76).add(desired.scale(.24)).normalize().scale(vel.length()));
    }
    private static double highExplosiveRadius(ItemStack g){return RollEffects.highExplosive(g)?4.5:3.5;}
    public static double radius(ShotContext shot){
        if(shot==null)return 1;
        var gun=shot.weaponSnapshot();
        // Source inventory blast investments, converted once at launch. MC
        // maps +100 points to +50% radius. Reload already uses its own curve.
        int points=LASTING.value(gun,50,55)-BIPOD.value(gun,30,25)
                +(RollEffects.highExplosive(gun)?15:0)-(SharedPerkEffects.has(gun,"",409831596L)?20:0);
        points+=(int)com.atlanticpho.destiny2mod.workshop.WeaponMods.investment(gun,"3614673599");
        if(WeaponModEffects.key(gun)==2483028032L)points=Math.max(points,30);
        if(RollEffects.state(gun).getBoolean("batch_light_shot"))points+=100;
        return (1+.005*points)*(danger(shot)?1.35:1)*(1+.05*(DANGER.value(gun,0,1)+TRACKING.value(gun,0,1)));
    }
    public static boolean danger(ShotContext shot){return shot!=null&&RollEffects.state(shot.weaponSnapshot()).getBoolean("batch_danger");}
    public static void explosion(ServerPlayer p,ShotContext shot,Vec3 point,LivingEntity direct){
        var g=shot.weaponSnapshot();
        if(CLUSTER.on(g)){
            // Count, radius and peak damage are separate from the MC spread and travel delay.
            float pve=PerkBallistics.units(g,CLUSTER.value(g,150,165));
            float pvp=PerkBallistics.units(g,CLUSTER.rank(g)==2?12.1f:11f);
            for(int i=0;i<8;i++){
                var pos=point.add(BLAST_OFFSET.yRot((float)(Math.PI*i/4)));
                if(MeleeCombat.visible(p,point,pos))later(p,4+i%3,()->PerkBallistics.splash(p,shot,pos,4,pve,pvp,null,.55f));
            }
        }
        if(BLIGHT.on(g))inflictBlight(p,shot,point,direct);
        if(RollEffects.state(g).getBoolean("batch_pack_shot")){
            int count=0;
            for(var e:p.level().getEntitiesOfClass(LivingEntity.class,new AABB(point.x-10,point.y-10,point.z-10,point.x+10,point.y+10,point.z+10),e->valid(p,e))){
                if(!MeleeCombat.visible(p,point,e.getBoundingBox().getCenter()))continue;
                guide(p,shot,point,e,12);if(++count==5)break;
            }
        }
    }
    // MC combat tuning, in ticks. Direct infection and floor exposure have
    // independent damage clocks. A refresh must not postpone the next tick.
    public static final int BLIGHT_PERIOD=11;
    public static final int INFECTION_TICKS=10*BLIGHT_PERIOD;
    public static final int BLIGHT_POOL_TICKS=8*BLIGHT_PERIOD;
    public static final double POOL_RADIUS=3.5;
    private static final Map<LivingEntity,Infection> infections=new IdentityHashMap<>();
    private static final List<Pool> pools=new ArrayList<>();
    private static final Map<LivingEntity,Long> poolHits=new IdentityHashMap<>();
    private record Infection(ServerPlayer owner,ServerLevel world,ShotContext shot,long next,long end,Audience audience){}
    private record Pool(ServerPlayer owner,ServerLevel world,ShotContext shot,Vec3 center,AABB area,long start,long end,Audience audience){}
    private static boolean present(ServerLevel level,ServerPlayer p){
        return p.level()==level&&!p.hasDisconnected()&&!p.isRemoved();
    }
    private static void inflictBlight(ServerPlayer p,ShotContext shot,Vec3 point,LivingEntity direct){
        if(direct==null){pool(p,shot,point);return;}
        if(!valid(p,direct))return;
        long now=p.level().getGameTime();
        var old=infections.get(direct);
        long next=old!=null&&old.end>now?old.next:now+BLIGHT_PERIOD;
        long end=now+INFECTION_TICKS;
        if(old!=null)old.audience.close(old.world);
        var audience=new Audience(p,shot.weaponSnapshot(),direct.position(),direct,end);
        infections.put(direct,new Infection(p,p.serverLevel(),shot,next,end,audience));
    }
    private static void pool(ServerPlayer p,ShotContext shot,Vec3 at){
        var level=p.serverLevel();
        var hit=level.clip(new net.minecraft.world.level.ClipContext(at.add(0,.15,0),at.add(0,-POOL_RADIUS,0),
            net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p));
        if(hit.getType()==HitResult.Type.MISS)return;
        Vec3 floor=hit.getLocation().add(0,.025,0);
        long now=level.getGameTime(),end=now+BLIGHT_POOL_TICKS;
        pools.add(new Pool(p,level,shot,floor,new AABB(floor,floor).inflate(POOL_RADIUS,1,POOL_RADIUS),now,end,new Audience(p,shot.weaponSnapshot(),floor,null,end)));
    }
    private static void tickBlight(){
        if(!infections.isEmpty())for(var t:List.copyOf(infections.keySet())){
            var d=infections.get(t);
            if(d==null)continue;
            long now=d.world.getGameTime();
            if(!present(d.world,d.owner)||t.level()!=d.world||t.isRemoved()||now>d.end){d.audience.close(d.world);infections.remove(t);continue;}
            d.audience.update(d.world,t.position());
            if(t.isAlive()&&now>=d.next&&valid(d.owner,t)){
                infections.put(t,new Infection(d.owner,d.world,d.shot,now+BLIGHT_PERIOD,d.end,d.audience));
                t.invulnerableTime=0;
                hurt(d.owner,d.shot,t,32);
            }
            if(t.isDeadOrDying()){
                d.audience.close(d.world);
                infections.remove(t);
                pool(d.owner,d.shot,t.position());
            }else if(now>=d.end)infections.remove(t);
        }
        if(!poolHits.isEmpty())poolHits.entrySet().removeIf(e->e.getKey().isRemoved()||e.getKey().level().getGameTime()>=e.getValue());
        for(int i=pools.size()-1;i>=0;i--){
            Pool f=pools.get(i);long now=f.world.getGameTime();
            if(!present(f.world,f.owner)||now>f.end){f.audience.close(f.world);pools.remove(i);continue;}
            if(now<f.end)f.audience.update(f.world,f.center);
            if(now==f.start||(now-f.start)%BLIGHT_PERIOD!=0)continue;
            var area=f.area;
            for(var t:f.world.getEntitiesOfClass(LivingEntity.class,area,v->valid(f.owner,v))){
                if(poolHits.containsKey(t)||Math.abs(t.getY()-f.center.y)>1
                        ||t.position().subtract(f.center).horizontalDistanceSqr()>POOL_RADIUS*POOL_RADIUS
                        ||!MeleeCombat.visible(f.owner,f.center,t.getBoundingBox().getCenter()))continue;
                poolHits.put(t,now+BLIGHT_PERIOD);
                t.invulnerableTime=0;
                hurt(f.owner,f.shot,t,27);
            }
            if(now>=f.end)pools.remove(i);
        }
    }
    public static void impact(ServerPlayer p,ShotContext shot,Vec3 at,LivingEntity target){
        var gun=shot.weaponSnapshot();var s=RollEffects.state(gun);
        if(s.getBoolean("batch_exotic_secondary")||s.getBoolean("batch_perk_splash"))return;
        if(GunDataAccess.gunData(gun).map(d->d.getSourceInventoryHash()==417164956L).orElse(false)){
            for(var victim:splash(p,shot,at,highExplosiveRadius(gun),90))SkillElementCombat.scorch(p,victim,30,ArmorStat.WEAPONS);
            return;
        }
        if(s.getBoolean("batch_sticky_shot")&&STICKY.on(gun)&&shot.projectile().placeAdhesive()){
            var world=p.serverLevel();
            var local=target==null?Vec3.ZERO:at.subtract(target.position());
            var kinetic=PerkBallistics.detonation(shot,WeaponElement.KINETIC);
            // 16 ticks, 6 m and 50% at the edge. Preserve the existing MC damage budget.
            float damage=PerkBallistics.units(gun,STICKY.value(gun,95,110));
            later(p,16,()->{
                var point=target!=null&&target.level()==world&&!target.isRemoved()?target.position().add(local):at;
                if(!world.hasChunkAt(net.minecraft.core.BlockPos.containing(point)))return;
                var victims=PerkBallistics.splashDamage(p,kinetic,point,6,damage,damage*.5f,null,.5f);
                for(var victim:victims)exhaust(victim,world.getGameTime());
            });
        }
        if(IGNITION.on(gun))later(p,14,()->{
            Vec3 point=target!=null&&valid(p,target)?target.getBoundingBox().getCenter():at;
            var volley=GunDataAccess.gunData(gun).map(d->d.getTimedVolley()).orElse(null);
            float damage=90f/(volley==null?1:volley.projectileCount);
            com.atlanticpho.destiny2mod.network.ServerAreaEffect.publish(p,gun,point,7,14);
            var victims=PerkBallistics.splashDamage(p,shot,point,7,PerkBallistics.units(gun,damage),
                    PerkBallistics.units(gun,damage*.5f),null,.55f);
            for(var victim:victims)SkillElementCombat.scorch(p,victim,10,ArmorStat.WEAPONS);
        });
        if(PACK.on(gun)&&!explosiveLauncher(gun))explosion(p,shot,at,target);
    }
    /** Only the unobstructed segment of the actual shot can collect a pickup. */
    public static boolean loot(ServerPlayer p,ShotContext shot,Vec3 from,Vec3 to){
        if(!SHOOT_LOOT.on(shot.weaponSnapshot()))return false;
        var list=p.level().getEntities(p,new AABB(from,to).inflate(.3),e->e instanceof AmmoPickupEntity||e instanceof OrbOfPower orb&&!orb.breach());
        list.sort(Comparator.comparingDouble(e->e.distanceToSqr(from)));
        for(var e:list){
            var box=e.getBoundingBox().inflate(.2);
            if(!box.contains(from)&&box.clip(from,to).isEmpty()||!p.hasLineOfSight(e))continue;
            if(e instanceof OrbOfPower orb&&orb.tryShotPickup(p))return true;
            if(e instanceof AmmoPickupEntity ammo&&ammo.tryShotPickup(p)){
                for(var g:AmmoEconomy.carriedWeapons(p))SharedPerkEffects.refill(g,GunDataAccess.magazineSize(g),GunDataAccess.magazineSize(g));
                return true;
            }
        }
        return false;
    }
}

