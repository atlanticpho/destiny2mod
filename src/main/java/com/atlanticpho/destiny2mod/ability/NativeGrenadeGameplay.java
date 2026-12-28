package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.entity.*;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity.Payload;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.google.gson.*;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Catalogue semantics with explicit MC damage, geometry and release parameters.
 * Visual events carry no built-in particle substitute. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeGrenadeGameplay {
    // Tripmine.radius remains legacy packet metadata, never its damage sphere.
    public record Profile(long inventoryHash,GuardianElement element,String behaviour,int releaseTick,int cooldownTicks,
        float damage,double radius,int durationTicks,int intervalTicks,int scorchStacks,int freezeTicks,
        int slowTicks,int projectiles,double speed,int delayTicks) {
        public boolean holdsProjectileAtContact(){
            return switch(behaviour){case "flux","fusion","firebolt","healing","tripmine","spike","magnetic","shatter" -> true; default -> false;};
        }
    }
    private static final class Profiles {static final Map<Long,Profile> VALUES=load();}
    public static Profile profile(long hash){return Profiles.VALUES.get(hash);}
    public static Collection<Profile> profiles(){return Profiles.VALUES.values();}
    private static Map<Long,Profile> load(){
        var result=new LinkedHashMap<Long,Profile>();
        try(var stream=NativeGrenadeGameplay.class.getResourceAsStream("/data/destiny2mod/guardian_native_grenade_gameplay.json")){
            if(stream==null)throw new IllegalStateException("Missing MC grenade adapters");
            try(var reader=new InputStreamReader(stream,StandardCharsets.UTF_8)){
                var root=JsonParser.parseReader(reader).getAsJsonObject();
                for(var value:root.getAsJsonArray("entries")){
                    var r=value.getAsJsonObject();long hash=r.get("inventory_hash").getAsLong();
                    double radius=spatialRadius(r,hash);
                    var p=new Profile(hash,GuardianElement.byId(r.get("element").getAsString()).orElseThrow(),r.get("behaviour").getAsString(),
                        r.get("release_tick").getAsInt(),r.get("cooldown_ticks").getAsInt(),r.get("damage").getAsFloat(),radius,
                        r.get("duration_ticks").getAsInt(),r.get("interval_ticks").getAsInt(),r.get("scorch_stacks").getAsInt(),r.get("freeze_ticks").getAsInt(),
                        r.get("slow_ticks").getAsInt(),r.get("projectiles").getAsInt(),r.get("speed").getAsDouble(),r.get("delay_ticks").getAsInt());
                    result.put(hash,p);
                }
            }
        }catch(java.io.IOException ex){throw new IllegalStateException("Cannot load MC grenade adapters",ex);}
        return Map.copyOf(result);
    }
    /** Native lengths bypass historical baked MC radii. Other profiles retain
     * explicitly MC-owned gameplay envelopes; their native radius is unknown. */
    private static double spatialRadius(JsonObject row,long hash){
        if(hash==2581086849L||hash==3199702642L||hash==1013086087L){
            double source=hash==1013086087L?6:hash==2581086849L?(double)Float.intBitsToFloat(0x40F66666)
                :(double)(NativeSwarmSourceTargeting.RADIUS*NativeSwarmSourceTargeting.QUERY_SCALE);
            return NativeSkillMetric.blocks(source);
        }
        return row.get("radius").getAsDouble();
    }
    public static boolean ready(ServerPlayer p,Profile profile){return profile!=null&&p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())<=0;}
    public static void spend(ServerPlayer p,Profile profile){
        spend(p,profile,null);
    }
    static void spend(ServerPlayer p,Profile profile,VoidGrenadeCharge.Mode charge){
        p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),VoidGrenadeCharge.spend(p,profile,charge));
        SourcePerkBridge.grenadeUsed(p,SkillElementCombat.weaponElement(profile.element()),profile.behaviour().equals("healing"));
    }
    public static void release(ServerPlayer p,long hash,long castIdentity){
        release(p,hash,castIdentity,null);
    }
    static void release(ServerPlayer p,long hash,long castIdentity,VoidGrenadeCharge.Mode charge){
        if(charge==VoidGrenadeCharge.Mode.BLAST){VoidGrenadeCharge.chaosBlast(p);return;}
        var profile=profile(hash);if(profile==null)return;
        Vec3 heading=p.getLookAngle().normalize();
        boolean incendiary=profile.behaviour().equals("incendiary");
        //MC timed grenade: fuse starts on release, persists through swept bounces.
        var payload=new Payload("grenade",profile.element(),profile.damage(),0,0,incendiary?80:60,.035,.99,0,0,0,0,0,false,0,false,0,0,incendiary?profile.delayTicks():0);
        GuardianSkillProjectileEntity.spawnGrenade(p,hash,p.getEyePosition().add(heading.scale(.25)).add(0,-.18,0),
            heading.scale(profile.speed()*ArmorModEvents.throwing(p)).add(0,.08,0),payload,castIdentity,charge!=null);
    }
    private static final class Field {
        final ServerPlayer owner;final ServerLevel level;final GuardianClass kind;final Profile profile;
        final long cast;final Entity anchor;final Vec3 direction,normal;final long started;
        final GuardianSkillProjectileEntity projectile;
        final Vec3 attachmentOffset;final float attachmentYaw,projectileYaw;
        long lastTick=Long.MIN_VALUE;final long effectId=GuardianElementFx.nextId();
        Vec3 point;final Map<UUID,Integer> exposure;
        final Map<Integer,Vec3> thermiteWaves;
        final Map<Integer,Set<UUID>> thermiteHit;
        final NativeTripmineMcTrigger tripmineTrigger;
        final int durationTicks,seekerTicks;
        // Membership is owned by this one field, independent of hurt immunity
        // and of any other jet covering the same recipient.
        final Map<LivingEntity,Set<UUID>> spikeRecipients;
        void updateSpike(List<LivingEntity> targets){
            spikeRecipients.entrySet().removeIf(row->{
                if(targets.contains(row.getKey()))return false;
                com.atlanticpho.destiny2mod.network.ArcGrenadeContactPacket.spikeExposure(
                        level,owner,profile.inventoryHash(),effectId,row.getKey(),false,row.getValue());
                return true;
            });
            for(var t:targets)if(!spikeRecipients.containsKey(t)){
                var viewers=new HashSet<UUID>();
                spikeRecipients.put(t,viewers);
                com.atlanticpho.destiny2mod.network.ArcGrenadeContactPacket.spikeExposure(
                        level,owner,profile.inventoryHash(),effectId,t,true,viewers);
            }
        }
        final double radius;
        int tripmineTriggerAge=-1;
        int splinterWork;
        Vec3 splinterPoint;
        final boolean touch,winter;
        boolean attachedSplinter(){
            // 80C3D2C4 slot 20: 4A00 4A01 02 4C00 reads slots 13 and 11.
            // 2DCC count=1, reference=-1, flags=0. The MC equivalent of
            // parenting is the live moving attachment used by this field.
            boolean attached=anchor instanceof LivingEntity target&&target.isAlive()&&target.level()==level;
            return splinterAttachedBranch(attached,projectile.grenadeBounceCount());
        }
        Field(ServerPlayer owner,GuardianSkillProjectileEntity projectile,Entity anchor,Vec3 point,Profile profile){
            this.owner=owner;level=owner.serverLevel();kind=GuardianLoadouts.current(owner).guardianClass();this.profile=profile;
            exposure=profile.behaviour().equals("duskfield")?new HashMap<>():Map.of();
            boolean thermite=profile.behaviour().equals("thermite");
            thermiteWaves=thermite?new HashMap<>():Map.of();
            thermiteHit=thermite?new HashMap<>():Map.of();
            spikeRecipients=profile.behaviour().equals("spike")?new IdentityHashMap<>():Map.of();
            boolean extended=profile.element()==GuardianElement.VOID&&VoidPassives.remnants(owner);
            boolean vortex=projectile.overcharged()&&profile.behaviour().equals("vortex");
            touch=profile.behaviour().equals("solar")
                ?NativeSolarGrenadeEvents.touchOfFlame(owner,projectile.castIdentity())
                :profile.element()==GuardianElement.SOLAR&&SolarPassives.has(owner,SolarPassives.TOUCH);
            winter=projectile.winterGrenade();
            radius=profile.radius()*(winter&&profile.behaviour().equals("duskfield")?1.5:vortex?1.4:touch&&profile.behaviour().equals("firebolt")?1.5:1);
            int extra=vortex?40:projectile.overcharged()&&profile.behaviour().equals("axion")?10:0;
            if(touch&&profile.behaviour().equals("solar"))extra+=NativeSolarGrenadeEvents.TOUCH_EXTENSION;
            if(touch&&profile.behaviour().equals("fusion"))extra+=12;
            if(profile.behaviour().equals("duskfield")&&StasisPassives.has(owner,StasisPassives.DURANCE))extra+=40;
            durationTicks=profile.durationTicks()+extra+(extended&&switch(profile.behaviour()){
                case "vortex","wall","spike"->true;
                default->false;
            }?40:0);
            seekerTicks=extended&&profile.behaviour().equals("axion")?120:80;
            cast=projectile.castIdentity();this.anchor=anchor;this.point=point;started=level.getGameTime();
            this.projectile=projectile;attachmentOffset=anchor==null?Vec3.ZERO:point.subtract(anchor.position());attachmentYaw=anchor==null?0:anchor.getYRot();projectileYaw=projectile.getYRot();
            Vec3 horizontal=projectile.launchDirection().multiply(1,0,1);direction=Set.of("fusion","incendiary").contains(profile.behaviour())?projectile.getLookAngle().normalize():horizontal.lengthSqr()>1e-6?horizontal.normalize():new Vec3(0,0,1);
            normal=projectile.surfaceNormal().lengthSqr()>1e-6?projectile.surfaceNormal().normalize():projectile.launchDirection().reverse();
            tripmineTrigger=profile.behaviour().equals("tripmine")?new NativeTripmineMcTrigger(point,normal):null;
        }
    }
    private static final List<Field> FIELDS=new ArrayList<>();
    private static final Map<ServerPlayer,List<StasisCrystalEntity>> CRYSTALS=new WeakHashMap<>();
    public static boolean impact(GuardianSkillProjectileEntity projectile,Entity direct,Vec3 point){
        if(!(projectile.getOwner() instanceof ServerPlayer owner)||!owner.isAlive()||owner.level()!=projectile.level())return false;
        var profile=profile(projectile.inventoryHash());if(profile==null)return false;

        var field=new Field(owner,projectile,direct,point,profile);FIELDS.add(field);
        if(profile.behaviour().equals("shatter")){
            GuardianElementFx.send(owner,profile.inventoryHash(),GuardianElement.STASIS,
                    field.attachedSplinter()?"splinter_stick":"splinter_contact",point,field.normal,0,0,GuardianElementFx.nextId());
        }
        if(profile.behaviour().equals("shatter")&&direct instanceof LivingEntity hit
                &&MeleeCombat.enemy(owner,hit)&&StasisCrystalCombat.frozen(hit)){
            if(field.winter)StasisPassives.shatterRefund(owner);
            // The direct contact owns one freeze. Later shard contacts
            // see a thawed target unless it has been frozen again.
            StasisPassives.shatter(owner,hit,false,ArmorStat.GRENADE,3,profile.damage()*2);
        }
        if(profile.element()==GuardianElement.VOID&&profile.holdsProjectileAtContact()){
            var normal=field.normal;
            projectile.setYRot((float)Math.toDegrees(Math.atan2(-normal.x,normal.z)));
            projectile.setXRot((float)Math.toDegrees(Math.atan2(-normal.y,normal.horizontalDistance())));
        }
        NativeSolarGrenadeEvents.fieldStarted(owner,projectile,field.effectId,point,field.direction,field.normal,
            (float)field.radius,field.durationTicks+profile.delayTicks());
        // BF0630 mask204 invokes2D4B method4 at actual settled contact.
        if(field.tripmineTrigger!=null)NativeTripmineGrenadeEvents.armed(owner,field.cast,point);
        GuardianElementFx.send(owner,profile.inventoryHash(),profile.element(),
            (projectile.overcharged()&&profile.behaviour().equals("vortex")||field.winter&&profile.behaviour().equals("duskfield"))?"field_charged":"field_start",point,
            profile.element()==GuardianElement.VOID&&!profile.behaviour().equals("wall")?field.normal:field.direction,
            (float)field.radius,Math.min(1200,field.durationTicks+profile.delayTicks()+(profile.element()==GuardianElement.VOID||profile.behaviour().equals("duskfield")?0:20)),field.effectId);
        return true;
    }
    private static boolean valid(Field f){
        var selected=NativeGrenadeAnimations.selected(f.owner);
        return GuardianPlayerInstances.canPublish(f.owner)&&f.owner.isAlive()&&!f.owner.isRemoved()&&!f.owner.hasDisconnected()&&f.owner.serverLevel()==f.level
            &&GuardianLoadouts.current(f.owner).guardianClass()==f.kind&&GuardianLoadouts.current(f.owner).element()==f.profile.element()
            &&selected!=null&&selected.inventoryHash()==f.profile.inventoryHash()&&f.level.hasChunkAt(BlockPos.containing(f.point));
    }
    private static List<LivingEntity> targets(Field f){
        return f.level.getEntitiesOfClass(LivingEntity.class,AABB.ofSize(f.point,2.0*f.radius,2.0*f.radius,2.0*f.radius),t->MeleeCombat.enemy(f.owner,t)).stream()
            .filter(t->t.getBoundingBox().distanceToSqr(f.point)<=f.radius*f.radius
                &&MeleeCombat.visible(f.owner,f.point.add((f.profile.behaviour().equals("fusion")?fusionContactVector(f,f.normal):f.normal).scale(.08)),t.getBoundingBox().getCenter()))
            .sorted(Comparator.comparingDouble(t->t.distanceToSqr(f.point))).toList();
    }
    private static void hit(Field f,LivingEntity target,float damage){
        // Both impact controllers create 80C3A390 on their selected target.
        // Its B634 sequence has a local-recipient predicate before the Work6 event.
        if(f.profile.behaviour().equals("flux"))
            com.atlanticpho.destiny2mod.network.ArcGrenadeContactPacket.selectedRecipient(f.owner,f.profile.inventoryHash(),f.cast,target,f.point,-1);
        if(damage>0&&!(f.profile.element()==GuardianElement.SOLAR
            ?NativeSolarGrenadeDamage.hit(f.owner,target,f.profile.inventoryHash(),f.cast,damage,f.projectile)
            :SkillElementCombat.hurt(f.owner,target,ArmorStat.GRENADE,f.profile.element(),damage,null)))return;
        // Only controllers carrying a 3F31 target creation for 80C3A420.
        if(damage>0&&f.profile.element()==GuardianElement.VOID&&switch(f.profile.behaviour()){
            case "spike","wall","magnetic","suppressor" -> true;
            default -> false;
        })com.atlanticpho.destiny2mod.network.ArcGrenadeContactPacket.selectedRecipient(f.owner,f.profile.inventoryHash(),f.cast,target,f.point,-1);
        if(f.profile.scorchStacks()>0)SkillElementCombat.scorch(f.owner,target,f.profile.scorchStacks(),ArmorStat.GRENADE);
        if(f.profile.slowTicks()>0)SkillElementCombat.slow(f.owner,target,f.profile.slowTicks(),ArmorStat.GRENADE);
        if(f.profile.freezeTicks()>0)SkillElementCombat.freeze(f.owner,target,f.profile.freezeTicks(),ArmorStat.GRENADE);
        if(f.profile.behaviour().equals("suppressor"))SourcePerkBridge.suppress(f.owner,target,ArmorStat.GRENADE);
    }
    /** MC chain adapter: keep the three-recipient budget. The grenade owns
     * the first query; each subsequent hop starts at the previous contact. */
    private static void arcbolt(Field f){
        Vec3 origin=f.point.add(f.normal.scale(.08));
        var struck=new HashSet<UUID>();
        for(int hop=0;hop<3;hop++){
            LivingEntity next=null;double nearest=Double.POSITIVE_INFINITY;
            for(var candidate:f.level.getEntitiesOfClass(LivingEntity.class,new AABB(origin,origin).inflate(f.radius),
                    t->!struck.contains(t.getUUID())&&MeleeCombat.enemy(f.owner,t))){
                var bounds=candidate.getBoundingBox();
                double distance=bounds.distanceToSqr(origin);
                if(distance>f.radius*f.radius||distance>=nearest||!MeleeCombat.visible(f.owner,origin,bounds.getCenter()))continue;
                nearest=distance;next=candidate;
            }
            if(next==null)break;
            struck.add(next.getUUID());
            var contact=next.getBoundingBox().getCenter();
            if(!SkillElementCombat.hurt(f.owner,next,ArmorStat.GRENADE,f.profile.element(),f.profile.damage(),null))break;
            com.atlanticpho.destiny2mod.network.ArcGrenadeContactPacket.selectedRecipient(f.owner,f.profile.inventoryHash(),f.cast,next,origin,-1);
            origin=contact;
        }
        visual(f,12);
    }
    private static void burst(Field f){
        if(f.profile.element()==GuardianElement.SOLAR)throw new IllegalStateException("Solar grenades require their own damage event");
        for(var target:targets(f))hit(f,target,f.profile.damage());visual(f,16);
    }
    public static boolean healingAlly(ServerPlayer owner,LivingEntity target){return target.isAlive()&&!target.isSpectator()&&(target==owner||owner.isAlliedTo(target)
        ||target instanceof Player player&&(!owner.canHarmPlayer(player)||!owner.server.isPvpAllowed()));}
    private static void visual(Field f,int count){
        // Real gameplay event retained for later decoded native VFX. No MC substitute.
        GuardianElementFx.send(f.owner,f.profile.inventoryHash(),f.profile.element(),"impact",f.point,f.direction,
            (float)f.radius,1,GuardianElementFx.nextId());
    }
    // Both the contact (.9999) and detonation (.5001) tests consume
    // the same integer difference. Only a direct attachment can reach 1.
    static boolean splinterAttachedBranch(boolean attached,int bounces){
        return (attached?1:0)-bounces>=1;
    }
    // 245298, 80C3A893 selector 22 -> projectile +124 (RVA A0DBED, 181D070).
    // resolvedSubtype = -1 for a missing handle or an invalid subshape index.
    public static int classifiedContacts(int count,float normalUp,int type,int resolvedSubtype){
        if(!(normalUp>.3f)||!(type==1||type==10||type==0&&resolvedSubtype==5))return count;
        return Math.min(count+1,255);
    }
    static int splinterWork(boolean attached,int contacts){
        return attached?26:contacts>0?2:3;
    }
    static Vec3 splinterDirection(int work,int index,int count,Vec3 normal,Vec3 heading){
        // Work16 +532/+536 in radians, +540/+544 source scalars.
        // MC distributes the configured child budget across the contact plane.
        Vec3 tangent=heading.subtract(normal.scale(heading.dot(normal)));
        if(tangent.lengthSqr()<1e-8)tangent=normal.cross(Math.abs(normal.y)>.9?new Vec3(1,0,0):new Vec3(0,1,0));
        tangent=tangent.normalize();
        double angle=switch(work){
            case 6,26,27 -> Math.PI*2*index/count;
            case 2 -> (index%2==0?-1:1)*Math.toRadians(65+115.0*(index/2+.5)/((count+1)/2));
            case 3 -> Math.toRadians(100*((index+.5)/count-.5));
            case 5,29 -> Math.toRadians(180*((index+.5)/count-.5));
            default -> throw new IllegalArgumentException("Unknown splinter work");
        };
        Vec3 radial=tangent.scale(Math.cos(angle)).add(normal.cross(tangent).scale(Math.sin(angle)));
        return radial.add(normal.scale(work==2||work==3?.2:.5)).normalize();
    }
    private static void seekers(Field f){
        if(f.profile.behaviour().equals("skip"))com.atlanticpho.destiny2mod.network.ArcGrenadeContactPacket.send(f.owner,f.profile.inventoryHash(),f.cast,f.point,f.normal);
        boolean shatter=f.profile.behaviour().equals("shatter");
        boolean extra=shatter&&f.splinterPoint!=null;
        int count=extra?2:f.profile.projectiles();
        var nearby=shatter?List.<LivingEntity>of():targets(f);
        if(shatter&&!extra){
            boolean attached=f.attachedSplinter();
            f.splinterPoint=f.point;
            f.splinterWork=splinterWork(attached,f.projectile.classifiedContacts());
            // 80C3D130 +11160 tests damage label 311 (stasis_crystal).
            // A frozen actor still follows the living-contact path.
            String phase=f.anchor instanceof StasisCrystalEntity?(f.winter?"splinter_crystal_winter":"splinter_crystal")
                    :attached?(f.winter?"splinter_attached_winter":"splinter_attached")
                    :(f.winter?"impact_winter":"impact");
            GuardianElementFx.send(f.owner,f.profile.inventoryHash(),GuardianElement.STASIS,
                    phase,f.point,f.normal,f.projectile.classifiedContacts(),0,GuardianElementFx.nextId());
        }
        if(f.profile.behaviour().equals("coldsnap")){
            var first=f.anchor instanceof LivingEntity t&&MeleeCombat.enemy(f.owner,t)?t:null;
            boolean changed=first!=null&&!StasisCrystalCombat.frozen(first);
            if(first!=null)SkillElementCombat.freeze(f.owner,first,f.profile.freezeTicks(),ArmorStat.GRENADE);
            if(f.winter)crystal(f.owner,crystalBase(f));
            int left=count-(first==null?0:1);
            int children=f.winter&&changed&&StasisCrystalCombat.frozen(first)?2:1;
            coldSeekers(f.owner,f.point.add(f.normal.scale(.12)),first,left,children,f.winter,f.cast);
            return;
        }
        var payload=new Payload("grenade_child",f.profile.element(),f.profile.damage(),0,0,f.seekerTicks,.003,.995,f.profile.freezeTicks(),f.profile.slowTicks(),f.profile.scorchStacks(),0,
            f.profile.behaviour().equals("shatter")?2:0,false,0,false,shatter?0:f.projectile.overcharged()?12:8,shatter?0:f.projectile.overcharged()?.32:.18,0);
        for(int i=0;i<count;i++){
            double a=i*Math.PI*2/Math.max(1,count);
            int work=extra?(f.anchor instanceof StasisCrystalEntity?6:f.splinterWork==26?29:5):f.splinterWork==26?26+i%2:f.splinterWork;
            Vec3 direction=shatter?splinterDirection(work,i,count,f.normal,f.direction)
                    :nearby.isEmpty()?new Vec3(Math.sin(a),.1,Math.cos(a)):nearby.get(i%nearby.size()).getBoundingBox().getCenter().subtract(f.point).normalize();
            Vec3 origin=shatter?f.splinterPoint.add(f.normal.scale(.1)):f.point.add(f.normal.scale(.08));
            var child=GuardianSkillProjectileEntity.spawnChild(f.owner,f.profile.inventoryHash(),origin,direction.scale(.5),payload,f.cast);
            if(shatter&&child!=null)child.shatterVariant(f.winter);
        }
        // Shatter already published the oriented detonation above.
        if(!shatter)visual(f,10);
    }
    private static void scatter(Field f){
        // MC dispersion and ballistics. Each finite child owns one explosion at its actual contact.
        Vec3 normal=f.normal.normalize();
        Vec3 axis=(Math.abs(normal.y)<.9?new Vec3(0,1,0):new Vec3(1,0,0)).cross(normal).normalize();
        Vec3 lateral=normal.cross(axis);
        Vec3 origin=f.point.add(normal.scale(.205));
        var profile=f.profile;
        var payload=new Payload("grenade_child",profile.element(),0,profile.damage(),profile.radius(),80,.035,.99,0,0,0,0,0,false,0,false,f.projectile.overcharged()?7:0,f.projectile.overcharged()?.2:0,0);
        for(int i=0;i<profile.projectiles();i++){
            double angle=2*Math.PI*i/profile.projectiles();
            Vec3 heading=axis.scale(Math.cos(angle)).add(lateral.scale(Math.sin(angle))).add(normal.scale(.45)).normalize();
            GuardianSkillProjectileEntity.spawnChild(f.owner,profile.inventoryHash(),origin,heading.scale(.5),payload,f.cast);
        }
        visual(f,10);
    }
    public static void detonateChild(ServerPlayer owner,GuardianSkillProjectileEntity child,Vec3 point){
        var payload=child.payload();
        double radius=payload.splashRadius();
        var bounds=AABB.ofSize(point,2.0*radius,2.0*radius,2.0*radius);
        for(var target:owner.level().getEntitiesOfClass(LivingEntity.class,bounds,t->MeleeCombat.enemy(owner,t))){
            if(target.getBoundingBox().distanceToSqr(point)>radius*radius||!MeleeCombat.visible(owner,point,target.getBoundingBox().getCenter()))continue;
            int previous=target.invulnerableTime;
            try{
                // Vanilla's shared hurt timer must not merge two distinct, single-use submunitions.
                target.invulnerableTime=0;
                SkillElementCombat.hurt(owner,target,ArmorStat.GRENADE,payload.element(),payload.splashDamage(),child);
            }finally{target.invulnerableTime=Math.max(previous,target.invulnerableTime);}
        }
        GuardianElementFx.send(owner,child.inventoryHash(),payload.element(),
                child.inventoryHash()==1514173218L?(payload.trackingRadius()>0?"impact_guided":"impact_child"):"impact",
                point,child.getDeltaMovement().normalize(),
                (float)radius,1,GuardianElementFx.nextId());
    }
    private static void swarmDrones(Field f){
        int count=f.profile.projectiles();
        Vec3 normal=f.normal.lengthSqr()>1e-6?f.normal.normalize():new Vec3(0,1,0);
        Vec3 tangent=(Math.abs(normal.y)<.9?new Vec3(0,1,0):new Vec3(1,0,0)).cross(normal).normalize(),second=normal.cross(tangent);
        // Source Work16 displacements are zero. Move outside MC's swept
        // collision radius at the actual support; do not pre-place a ring.
        Vec3 centre=f.point.add(normal.scale(.205));
        var payload=new Payload("grenade_child",f.profile.element(),f.profile.damage(),0,0,80,0,1,0,0,f.profile.scorchStacks(),0,0,false,0,false,NativeSwarmMcTargets.radiusBlocks(),0,0);
        for(int i=0;i<count;i++){
            Vec3 direction=NativeSwarmSourceDeployment.direction(i,normal,tangent,second);
            var child=GuardianSkillProjectileEntity.spawnChild(f.owner,f.profile.inventoryHash(),centre,direction.scale(NativeSkillMetric.blocks((double)NativeSwarmSourceDeployment.INITIAL_SPEED)/20),payload,f.cast);
            if(child!=null)NativeSwarmGrenadeEvents.droneLaunched(child,i);
        }
        visual(f,10);
    }
    public static void coldSeekers(ServerPlayer owner,Vec3 origin,LivingEntity prior,int remaining,int copies,boolean winter,long cast){
        if(remaining<=0)return;
        var candidates=StasisActions.near(owner,origin,8).stream()
            .filter(t->t!=prior&&!StasisCrystalCombat.frozen(t))
            .sorted(Comparator.comparingDouble(t->t.distanceToSqr(origin))).limit(copies).toList();
        var payload=new Payload("grenade_child",GuardianElement.STASIS,0,0,0,80,.003,.995,40,0,0,0,0,false,0,false,8,.32,0);
        for(var t:candidates){
            var aim=t.getBoundingBox().getCenter().subtract(origin).normalize();
            var child=GuardianSkillProjectileEntity.spawnChild(owner,1399219L,origin,aim.scale(.5),payload,cast);
            if(child!=null)child.coldTarget(t,remaining-1,winter);
        }
    }
    private static SourceChargeGrenade ice(){
        var p=new SourceChargeGrenade();p.parameterSource="minecraft_adapter";p.crystalCount=5;p.crystalSpacing=1.28;p.crystalLifetimeTicks=200;p.crystalHealth=8;
        p.freezeTicks=40;p.freezeRadius=2.5;p.shatterRadius=3;p.shatterDamage=6;p.unchargedCrystalMultiplier=1;p.rapidShatterCount=3;p.rapidShatterWindowTicks=120;p.refillRounds=1;
        return p;
    }
    static final SourceChargeGrenade ICE=ice();
    // Graveyard groups 4/5 point to 80C3D2C3 and 80C3BA9A. Their projectiles
    // share the 16 m/s link, independent of Headstone and Glacier placement.
    public static void plantCorpsebloom(ServerPlayer p,Vec3 origin,Vec3 at,boolean large){
        int travel=travelTicks(origin.distanceTo(at),16);
        var block=plant(p,at,origin,ICE,travel,!large,large);
        if(block!=null)block.connectBloom(origin.add(0,.08,0),travel);
    }
    public static void plantWeaponCrystal(ServerPlayer p,Vec3 at,boolean large){plant(p,at,null,ICE,0,large);}
    static void crystal(ServerPlayer owner,Vec3 point){
        plant(owner,point,null,ICE,0,false);
    }
    // MC placement follows the previous supported segment, never a new ray
    // through a ledge or a wall. Do not reject a diagonal sibling's AABB corner.
    static StasisCrystalEntity plant(ServerPlayer owner,Vec3 seed,Vec3 previous,SourceChargeGrenade profile,int delay,boolean quake){
        return plant(owner,seed,previous,profile,delay,quake,false);
    }
    private static StasisCrystalEntity plant(ServerPlayer owner,Vec3 seed,Vec3 previous,SourceChargeGrenade profile,int delay,boolean quake,boolean wall){
        var level=owner.serverLevel();
        if(!level.hasChunkAt(BlockPos.containing(seed)))return null;
        double base=previous==null?seed.y:previous.y;
        var start=new Vec3(seed.x,base+1.01,seed.z);
        var ground=level.clip(new ClipContext(start,start.add(0,previous==null?-4:-2.02,0),
                ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,owner));
        if(ground.getType()!=HitResult.Type.BLOCK||ground.getDirection()!=net.minecraft.core.Direction.UP)return null;
        var at=ground.getLocation().add(0,.002,0);
        if(previous!=null){
            double y=Math.max(previous.y,at.y)+.25;
            if(!MeleeCombat.visible(owner,new Vec3(previous.x,y,previous.z),new Vec3(at.x,y,at.z)))return null;
        }
        var block=quake?StasisCrystalEntity.quake(level,at,profile):StasisCrystalEntity.create(level,at,profile);
        block.plant(owner,delay,owner.getYRot()+level.random.nextInt(4)*90,wall);
        var volume=block.footprint().deflate(.001);
        if(!level.getWorldBorder().isWithinBounds(volume)||level.getBlockCollisions(block,volume).iterator().hasNext())return null;
        for(var obstacle:level.getEntities(block,volume,other->!other.isSpectator()&&other.isAlive())){
            if(obstacle instanceof StasisCrystalEntity existing&&existing.skillBlock()){
                double spacing=(block.core()+existing.core())*.5-.015;
                // The first 1.2 m placement overlaps its own centre block.
                // Keep rejecting intersections with unrelated walls and casts.
                if(wall&&previous!=null&&existing.wall()&&existing.planter()==owner.getId()
                        &&existing.position().distanceToSqr(previous)<1e-8)continue;
                if(existing.position().subtract(at).horizontalDistanceSqr()<spacing*spacing)return null;
            }else if(obstacle.canBeCollidedWith()||obstacle instanceof net.minecraft.world.entity.player.Player)return null;
        }
        if(!level.addFreshEntity(block))return null;
        if(!quake)CRYSTALS.computeIfAbsent(owner,k->new ArrayList<>()).add(block);
        return block;
    }
    // An impact point inside a living collider is not a valid crystal center.
    // Project the footprint onto the near face before testing terrain and collision.
    private static Vec3 crystalBase(Field f){
        if(!(f.anchor instanceof LivingEntity target))return f.point;
        double half=ICE.crystalSpacing*.5+.01;
        var box=target.getBoundingBox().inflate(half,0,half);
        if(f.point.x<=box.minX||f.point.x>=box.maxX||f.point.z<=box.minZ||f.point.z>=box.maxZ)return f.point;
        double x=f.direction.x,z=f.direction.z;
        double dx=Math.abs(x)<1e-6?Double.POSITIVE_INFINITY:(f.point.x-(x>0?box.minX:box.maxX))/x;
        double dz=Math.abs(z)<1e-6?Double.POSITIVE_INFINITY:(f.point.z-(z>0?box.minZ:box.maxZ))/z;
        return f.point.subtract(f.direction.scale(Math.min(dx,dz)));
    }
    private record Spoke(int degrees,int delay){}
    private static final List<Spoke> WINTER_RING=List.of(new Spoke(0,0),new Spoke(103,2),new Spoke(257,2),
        new Spoke(51,4),new Spoke(205,4),new Spoke(154,5),new Spoke(308,5));
    // 80802D5C rows at +2544, stride 64. The last row targets 80D909AF
    // (travel termination), not another crystal. MC converts distance to ticks
    // using the +2416 vector of the corresponding carrier.
    private static final List<Double> WALL_SITES=List.of(1.2,2.8);
    private static final double RING_SITE=2.1;
    private static int travelTicks(double metres,double speed){return (int)Math.round(20*metres/speed);}
    // 80C39EA8 -> 80C314C3. Source gates are half-open, with a dead
    // band on the primary channel. A whole fan is selected before checking
    // individual terrain contacts. The second input has a zero initial row
    // in 80C314C4. No writer for its alternate orientation is established.
    static int glacierGroup(float primary,float alternate){
        if(!Float.isFinite(primary)||!Float.isFinite(alternate)
            ||primary==Float.MAX_VALUE||alternate==Float.MAX_VALUE)return 0;
        if(primary<.0999f)return alternate>=.9999f?3:4;
        if(primary>=.9001f)return alternate>=.9999f?6:7;
        return 0;
    }
    private static void crystals(Field f){
        var p=ICE;var side=new Vec3(-f.direction.z,0,f.direction.x);
        var origin=crystalBase(f);
        int group=glacierGroup(f.winter?1f:0f,0f);
        if(group==0)return;
        if(group==7){
            // 80C314C3 groups 7..10, W13..19. Rotate the original quaternion
            // headings about MC up, converting the three authored delays to ticks.
            for(var spoke:WINTER_RING){
                var radial=f.direction.yRot((float)Math.toRadians(spoke.degrees())).scale(RING_SITE);
                int travel=travelTicks(RING_SITE,16);
                var end=plant(f.owner,origin.add(radial),origin,p,spoke.delay()+travel,false,true);
                if(end!=null)end.connect(origin,-travel);
            }
        }else{
            var middle=plant(f.owner,origin,null,p,0,false,true);
            if(middle!=null)for(int sign=-1;sign<=1;sign+=2){
                var last=middle;
                for(double distance:WALL_SITES){
                    var next=plant(f.owner,origin.add(side.scale(sign*distance)),last.position(),p,1+travelTicks(distance,9),false,true);
                    if(next==null)break;
                    next.connect(middle.position(),0);
                    last=next;
                }
                // One 80C39EF9 carrier per side. A blocked side terminates at
                // the last successful placement, never beyond the obstruction.
                if(last!=middle)last.connect(middle.position(),(int)-last.age()-1);
            }
        }
        for(var target:targets(f))SkillElementCombat.freeze(f.owner,target,p.freezeTicks,ArmorStat.GRENADE);
        visual(f,24);
    }
    private static boolean pulse(Field f,int age){
        String b=f.profile.behaviour();
        if(b.equals("tripmine")){
            if(f.tripmineTriggerAge>=0){
                if((age-f.tripmineTriggerAge)/20.0<NativeTripmineSourcePolicy.TRIGGER_DELAY_SECONDS)return true;
                // BE0F80:104>=108 ->C0=101 ->BE76B0 ->BDA0E0 delivers
                // the selected C2E139/C38F73 damage controller once.
                NativeTripmineGrenadeEvents.detonated(f.owner,f.cast,f.point);
                NativeSolarGrenadeDamage.tripmine(f.owner,f.profile,f.cast,f.point,f.normal,f.projectile);
                return false;
            }
            if(f.tripmineTrigger.firstEligible(f.owner,f.normal)!=null){
                f.tripmineTriggerAge=age;NativeTripmineGrenadeEvents.triggered(f.owner,f.cast,f.point);
            }
            return f.tripmineTriggerAge>=0||age<f.durationTicks-1;
        }
        if(b.equals("fusion")||b.equals("flux")) {
            if(f.anchor instanceof LivingEntity target&&target.isAlive()&&target.level()==f.level) {
                f.point=target.position().add(f.attachmentOffset.yRot((float)Math.toRadians(f.attachmentYaw-target.getYRot())));
                if(!f.projectile.isRemoved())f.projectile.setYRot(f.projectileYaw+target.getYRot()-f.attachmentYaw);
            }
            if(!f.projectile.isRemoved())f.projectile.setPos(f.point);
            if(b.equals("fusion")&&age==Math.max(0,f.profile.delayTicks()-NativeFusionGrenadeEvents.SOURCE_PRESENTATION_LEAD_TICKS))NativeFusionGrenadeEvents.detonating(f.owner,f.cast,f.point,fusionContactVector(f,f.direction),fusionContactVector(f,f.normal),(float)f.radius);
        } else if(Set.of("magnetic","shatter").contains(b)&&f.anchor instanceof LivingEntity target&&target.isAlive()&&target.level()==f.level)f.point=target.getBoundingBox().getCenter();
        if((b.equals("magnetic")||b.equals("shatter"))&&!f.projectile.isRemoved()){
            if(age>=f.profile.delayTicks())f.projectile.discard();
            else if(f.anchor instanceof LivingEntity target&&target.isAlive()&&target.level()==f.level)
                f.projectile.setPos(target.position().add(f.attachmentOffset.yRot((float)Math.toRadians(f.attachmentYaw-target.getYRot()))));
        }
        int time=age-(b.equals("incendiary")?0:f.profile.delayTicks());if(time<0)return true;
        switch(b){
            case "fusion"->{if(time==0||f.touch&&time==12){NativeFusionGrenadeEvents.detonated(f.owner,f.cast,f.point,fusionContactVector(f,f.direction),fusionContactVector(f,f.normal),(float)f.radius);NativeSolarGrenadeDamage.fusion(f.owner,f.profile,f.cast,f.point,fusionContactVector(f,f.normal),f.projectile);}return f.touch&&time<12;}
            case "incendiary"->{if(time==0){NativeIncendiaryGrenadeEvents.detonating(f.owner,f.cast,f.point,f.direction,f.normal,(float)f.radius);NativeIncendiaryGrenadeEvents.detonated(f.owner,f.cast,f.point,f.direction,f.normal,(float)f.radius);NativeSolarGrenadeDamage.incendiary(f.owner,f.profile,f.cast,f.point,f.normal,f.projectile);}return false;}
            case "flux","suppressor"->{
                if(time==0){
                    // Preserve the existing MC target-centred damage sphere independently of the visible contact point.
                    if(b.equals("flux")&&f.anchor instanceof LivingEntity target&&target.isAlive()&&target.level()==f.level)
                        f.point=target.getBoundingBox().getCenter();
                    burst(f);
                }
                return false;
            }
            case "magnetic"->{if(time==0||time==16)burst(f);return time<16;}
            case "arcbolt"->{if(time==0)arcbolt(f);return false;}
            case "firebolt"->{
                if(time==0){
                    var nearby=targets(f);Vec3 origin=f.point.add(f.normal.scale(.12));

                    NativeFireboltGrenadeEvents.detonating(f.owner,f.cast,origin,f.direction,f.normal,(float)f.radius);
                    NativeFireboltGrenadeEvents.detonated(f.owner,f.cast,origin,f.direction,f.normal,(float)f.radius);
                    int count=Math.min(f.touch?5:3,nearby.size());
                    if(count==0)return time<15;
                    var payload=new Payload("grenade_child",f.profile.element(),f.profile.damage(),0,0,12,0,1,0,0,f.profile.scorchStacks(),0,0,false,0,false,8,1,0);
                    for(int i=0;i<count;i++){
                        var target=nearby.get(i);Vec3 heading=target.getBoundingBox().getCenter().subtract(origin).normalize();
                        // MC distinct-target bolts: existing damage/scorch values, swept walls,
                        // speed.75, max12ticks remain explicit MC transport.
                        // Creation starts the child's own C36002 four-particle sequence.
                        var bolt=GuardianSkillProjectileEntity.spawnChild(f.owner,f.profile.inventoryHash(),origin,heading.scale(.75),payload,f.cast);
                        if(bolt!=null){bolt.fireboltTarget(target);NativeFireboltGrenadeEvents.boltLaunched(bolt,i,target);}
                    }
                }
                return time<15;
            }
            case "swarm"->{if(time==0)swarmDrones(f);return false;}
            case "scatter"->{scatter(f);return false;}
            case "axion"->{
                if(time==0||time==10)seekers(f);
                return f.projectile.overcharged()&&time<10;
            }
            case "skip","coldsnap"->{if(time==0)seekers(f);return false;}
            case "shatter"->{
                // D4AF W5 waits .34 s before W6. D31C W4/W28 wait .2 s.
                int wait=f.anchor instanceof StasisCrystalEntity?7:4;
                if(time==0||time==wait&&f.winter&&f.splinterPoint!=null)seekers(f);
                return f.winter&&time<wait;
            }
            case "glacier"->{if(time==0)crystals(f);return false;}
            case "healing"->{
                // MC cure radius/value and pickup radius/duration are separate
                // gameplay adapters; no native field/health constants are inferred.
                var allies=f.level.getEntitiesOfClass(LivingEntity.class,AABB.ofSize(f.point,2.0*f.radius,2.0*f.radius,2.0*f.radius),a->healingAlly(f.owner,a));
                if(time==0)for(var ally:allies)
                    if(ally.getBoundingBox().distanceToSqr(f.point)<=f.radius*f.radius
                            &&MeleeCombat.visible(f.owner,f.point.add(f.normal.scale(.1)),ally.getBoundingBox().getCenter())){
                        SourceHealing.heal(f.owner,ally,f.touch?6:4);
                        if(ally instanceof ServerPlayer player)SolarPassives.aided(f.owner,player);
                    }
                var pickup=allies.stream().filter(a->a.getBoundingBox().distanceToSqr(f.point)<=1.25*1.25
                        &&MeleeCombat.visible(f.owner,f.point.add(f.normal.scale(.1)),a.getBoundingBox().getCenter()))
                        .min(Comparator.comparingDouble(a->a.distanceToSqr(f.point))).orElse(null);
                if(pickup!=null){
                    if(pickup instanceof ServerPlayer player)SolarPassives.restore(f.owner,player,80,f.touch?2:1);
                    else pickup.addEffect(new MobEffectInstance(MobEffects.REGENERATION,80,f.touch?1:0,false,false,true));
                    NativeHealingGrenadeEvents.pickedUp(f.owner,f.cast,f.point,pickup.getId());return false;}
            }
            case "thermite"->{
                for(int wave=0;wave<ThermiteWaveMotion.START_TICKS.length;wave++) {
                    int waveAge=time-ThermiteWaveMotion.START_TICKS[wave];
                    if(waveAge<0||waveAge>=ThermiteWaveMotion.MAX_AGE_TICKS)continue;
                    if(waveAge==0){f.thermiteWaves.put(wave,f.point.add(f.normal.scale(ThermiteWaveMotion.VISUAL_CLEARANCE)));f.thermiteHit.put(wave,new HashSet<>());}
                    Vec3 previous=f.thermiteWaves.get(wave);if(previous==null)continue;
                    Vec3 point=ThermiteWaveMotion.step(f.level,f.owner,previous,f.direction,.05);
                    if(point==null){f.thermiteWaves.remove(wave);continue;}f.thermiteWaves.put(wave,point);
                    var strip=new ThermiteWaveMotion.Strip(previous,point);var box=strip.bounds;
                    for(var target:f.level.getEntitiesOfClass(LivingEntity.class,box,t->MeleeCombat.enemy(f.owner,t)))
                        if(strip.intersects(target.getBoundingBox())&&!f.thermiteHit.get(wave).contains(target.getUUID())&&MeleeCombat.visible(f.owner,point.add(0,.2,0),target.getBoundingBox().getCenter())) {
                            hit(f,target,f.profile.damage());f.thermiteHit.get(wave).add(target.getUUID());
                        }
                }
            }
            default->{
                if(time==0&&b.equals("duskfield")&&f.winter)crystal(f.owner,crystalBase(f));
                if(f.touch&&b.equals("solar")&&time>0&&time%20==0){
                    double angle=time*.12;
                    SolarAspects.projectile(f.owner,SolarPassives.TOUCH,f.point.add(0,.25,0),
                        new Vec3(Math.cos(angle)*.22,.3,Math.sin(angle)*.22),4,15,0);
                }
                if(time%f.profile.intervalTicks()==0){
                    var candidates=targets(f);
                    List<LivingEntity> targets;
                    if(b.equals("spike")){
                        targets=candidates.stream().filter(target->{
                            var delta=target.getBoundingBox().getCenter().subtract(f.point);
                            return delta.lengthSqr()<=1||delta.normalize().dot(f.normal)>=.5;
                        }).toList();
                        f.updateSpike(targets);
                    }else targets=candidates;
                    if(b.equals("duskfield")){
                        exposure: for(var it=f.exposure.keySet().iterator();it.hasNext();){
                            var id=it.next();
                            for(int i=0;i<targets.size();i++)if(targets.get(i).getUUID().equals(id))continue exposure;
                            it.remove();
                        }
                    }
                    for(var target:targets){
                        if(b.equals("wall")){
                            var center=target.getBoundingBox().getCenter();
                            double dx=center.x-f.point.x,dz=center.z-f.point.z;
                            double ax=-f.direction.z,az=f.direction.x,along=dx*ax+dz*az;
                            double sx=dx-ax*along,sz=dz-az*along;
                            if(Math.sqrt(sx*sx+sz*sz)>1)continue;
                        }
                        if(b.equals("vortex")){
                            Vec3 pull=f.point.subtract(target.position()).multiply(1,0,1).normalize().scale(f.projectile.overcharged()?.22:.12);
                            target.setDeltaMovement(target.getDeltaMovement().add(pull));target.hurtMarked=true;
                        }
                        hit(f,target,f.profile.damage());
                        if(b.equals("duskfield")){
                            int exposure=f.exposure.merge(target.getUUID(),f.profile.intervalTicks(),Integer::sum);
                            if(exposure>=60){SkillElementCombat.freeze(f.owner,target,40,ArmorStat.GRENADE);f.exposure.put(target.getUUID(),0);}
                        }
                    }
                    visual(f,6);
                }
            }
        }
        return time<f.durationTicks-1;
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        for(var f:List.copyOf(FIELDS)){
            if(!valid(f)){retire(f);continue;}
            long now=f.level.getGameTime();if(f.lastTick==now)continue;f.lastTick=now;
            long age=now-f.started;
            if(age<0||age>f.durationTicks+f.profile.delayTicks()+20||!pulse(f,(int)age))
                retire(f,f.profile.behaviour().equals("incendiary")||f.profile.behaviour().equals("healing")||f.profile.behaviour().equals("tripmine")||age>=f.durationTicks+f.profile.delayTicks()-1);
        }
        for(var entry:List.copyOf(CRYSTALS.entrySet())){
            entry.getValue().removeIf(Entity::isRemoved);
            if(!GuardianPlayerInstances.canPublish(entry.getKey())||!entry.getKey().isAlive()){entry.getValue().forEach(Entity::discard);CRYSTALS.remove(entry.getKey());}
            else if(entry.getValue().isEmpty())CRYSTALS.remove(entry.getKey());
        }
    }
    private static Vec3 fusionContactVector(Field f,Vec3 vector) {
        return f.anchor instanceof LivingEntity target&&target.isAlive()&&target.level()==f.level
            ?vector.yRot((float)Math.toRadians(f.attachmentYaw-target.getYRot())):vector;
    }
    public static void clear(ServerPlayer p){
        NativeSwarmGrenadeEvents.cancelled(p);
        SkillElementCombat.clear(p,ArmorStat.GRENADE);
        SourcePerkBridge.clearAbilitySuppression(p,ArmorStat.GRENADE);
        for(var f:List.copyOf(FIELDS))if(f.owner==p)retire(f);var crystals=CRYSTALS.remove(p);if(crystals!=null)crystals.forEach(Entity::discard);
        var projectiles=new ArrayList<GuardianSkillProjectileEntity>();
        for(var level:p.server.getAllLevels())for(var entity:level.getAllEntities())
            if(entity instanceof GuardianSkillProjectileEntity projectile&&projectile.getOwner()==p&&projectile.payload()!=null&&projectile.payload().kind().startsWith("grenade"))projectiles.add(projectile);
        projectiles.forEach(Entity::discard);
    }
    private static void retire(Field f){retire(f,false);}
    private static void retire(Field f,boolean natural){FIELDS.remove(f);if(!f.spikeRecipients.isEmpty())f.updateSpike(List.of());NativeSolarGrenadeEvents.fieldStopped(f.owner,f.profile.inventoryHash(),f.cast,f.effectId,natural);if(f.profile.holdsProjectileAtContact()&&!f.projectile.isRemoved())f.projectile.discard();GuardianElementFx.send(f.owner,f.profile.inventoryHash(),f.profile.element(),"field_stop",f.point,f.profile.element()==GuardianElement.VOID&&natural?f.normal:Vec3.ZERO,(float)f.radius,0,f.effectId);}
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){FIELDS.clear();CRYSTALS.values().forEach(v->v.forEach(Entity::discard));CRYSTALS.clear();}
    private NativeGrenadeGameplay(){}
}
