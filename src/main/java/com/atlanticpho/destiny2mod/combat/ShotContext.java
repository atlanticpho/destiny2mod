package com.atlanticpho.destiny2mod.combat;

import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.light.LightLevelCalculator;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;

/** Server-only shot snapshot. Never reads the currently held weapon at impact time. */
public record ShotContext(UUID shooterId, String weaponId, ItemStack weaponSnapshot,
                          float headMultiplier, int playerLight,
                          TargetDamageProfile targetDamage, float referenceBody, float referenceBlast,
                          float damageUnitScale, Projectile projectile) {
    /** One ledger per discharge, shared only by its own physical projectiles. */
    private static final class Ledger {
        boolean sampled,discordRefunded,harvestCounted,adhesivePlaced;
        long solverTick=Long.MIN_VALUE;
        java.util.Set<Contact> solverGroups;
        java.util.Set<UUID> rollFinalBlows;
        WeaponAccuracy.Offset dispersion;
        net.minecraft.world.phys.Vec3 precisionOrigin;
        double precisionSlope,precisionDistance;
        java.util.Map<UUID,Integer> targetHits;
        int hits, launched;

        java.util.Set<UUID> perkKills;
    }
    // A damage definition is scoped to this weapon discharge. Negative part IDs
    // are ordinary body/head. Animated multi-part targets use their physical zone.
    public enum Impact { DIRECT, GRENADE_DIRECT, ARROW_CHILD, CAGE, SPLASH }
    public record Contact(UUID target,int part,Impact definition) {}
    public static final class Projectile {
        private final Ledger ledger;
        private boolean counted,rapidHit,demolitionPaid;
        public boolean placeAdhesive(){
            if(ledger.adhesivePlaced)return false;
            ledger.adhesivePlaced=true;return true;
        }
        public boolean creditSolverGroup(long tick,Contact contact){
            if(contact.definition()==Impact.SPLASH)return false;
            if(ledger.solverGroups==null)ledger.solverGroups=new java.util.HashSet<>(8);
            if(tick!=ledger.solverTick){
                ledger.solverGroups.clear();
                ledger.solverTick=tick;
            }
            // Native six-row buffer submits overflow contacts directly.
            if(ledger.solverGroups.size()>=6)return !ledger.solverGroups.contains(contact);
            return ledger.solverGroups.add(contact);
        }
        public boolean creditRollFinalBlow(UUID victim){
            if(ledger.rollFinalBlows==null)ledger.rollFinalBlows=new java.util.HashSet<>();
            return ledger.rollFinalBlows.add(victim);
        }
        public boolean creditHarvest(){
            if(ledger.harvestCounted)return false;
            ledger.harvestCounted=true;
            return true;
        }
        public boolean creditDemolition(){
            if(demolitionPaid)return false;
            demolitionPaid=true;
            return true;
        }
        /** Piercing, duplicate callbacks and secondary damage cannot credit a bolt twice. */
        public boolean creditRapidHit(){
            if(rapidHit)return false;
            rapidHit=true;return true;
        }
        /** Charged once per discharge even when hits from two volleys interleave. */
        public boolean creditDiscord(){
            if(ledger.discordRefunded)return false;
            ledger.discordRefunded=true;
            return true;
        }
        /** All bolts share one kill credit per victim. Piercing can still kill several victims. */
        public boolean creditPerkKill(UUID target) {
            if (ledger.perkKills == null) ledger.perkKills = new java.util.HashSet<>();
            return ledger.perkKills.add(target);
        }
        private Projectile(Ledger ledger){this.ledger=ledger;}
        public int launched(){return ledger.launched;}
        public boolean hasDispersion(){return ledger.dispersion!=null;}
        public net.minecraft.world.phys.Vec3 direct(net.minecraft.world.phys.Vec3 direction){
            return ledger.dispersion==null?direction:ledger.dispersion.apply(direction);
        }
        public int registerHit(UUID id,boolean requireSameTarget){
            if(counted)return 0;
            counted=true;
            if(!requireSameTarget)return ++ledger.hits;
            if(ledger.targetHits==null)ledger.targetHits=new java.util.HashMap<>();
            return ledger.targetHits.merge(id,1,Integer::sum);
        }
    }
    public void sampleDispersion(ServerPlayer player,ItemStack weapon){
        if(projectile.ledger.sampled)return;
        projectile.ledger.dispersion=WeaponAccuracy.discharge(player,weapon,this);
        var ledger=projectile.ledger;
        float degrees=com.atlanticpho.destiny2mod.perk.SharedPerkEffects.precisionConeBonus(player,weapon);
        if(degrees>0){
            ledger.precisionOrigin=player.getEyePosition();
            ledger.precisionSlope=Math.tan(Math.toRadians(degrees));
            ledger.precisionDistance=WeaponShotGeometry.assistRange(weapon);
        }
        ledger.sampled=true;
    }
    /** MC hip precision supplement. Applies only to a confirmed ordinary
     * upper-body hit inside the cone towards the lower edge of the head.
     * Never reclassify a special weakpoint or expand collision through cover. */
    public boolean assistedPrecision(net.minecraft.world.entity.LivingEntity target,net.minecraft.world.phys.Vec3 impact){
        var ledger=projectile.ledger;
        if(ledger.precisionOrigin==null||impact==null||
                target instanceof com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity||
                SourceDivinityCombat.active(target))return false;
        var box=target.getBoundingBox();
        var center=box.getCenter();
        if(impact.y<center.y||impact.x<box.minX||impact.x>box.maxX||impact.z<box.minZ||impact.z>box.maxZ)return false;
        var sight=impact.subtract(ledger.precisionOrigin);
        var head=new net.minecraft.world.phys.Vec3(center.x,box.minY+box.getYsize()*.7,center.z).subtract(ledger.precisionOrigin);
        double dot=sight.dot(head);
        return dot>0&&head.lengthSqr()<=ledger.precisionDistance*ledger.precisionDistance
            &&sight.cross(head).lengthSqr()<=dot*dot*ledger.precisionSlope*ledger.precisionSlope;
    }
    public ShotContext nextProjectile(){
        projectile.ledger.launched++;
        return new ShotContext(shooterId,weaponId,weaponSnapshot,headMultiplier,playerLight,targetDamage,
            referenceBody,referenceBlast,damageUnitScale,new Projectile(projectile.ledger));
    }
    public ShotContext(UUID shooterId,String weaponId,ItemStack weaponSnapshot,float headMultiplier,int playerLight,
                       TargetDamageProfile targetDamage,float referenceBody,float referenceBlast,float damageUnitScale){
        this(shooterId,weaponId,snapshot(weaponSnapshot),headMultiplier,playerLight,targetDamage,
            referenceBody,referenceBlast,damageUnitScale,new Projectile(new Ledger()));
    }
    private static ItemStack snapshot(ItemStack weaponSnapshot){
        // ItemStack.copy shares component values. PERK_ACTIVE is a mutable NBT
        // value, so a later live-weapon tick must not mutate an in-flight shot.
        weaponSnapshot=weaponSnapshot.copy();
        var active=weaponSnapshot.get(ModDataComponents.PERK_ACTIVE.get());
        if(active!=null)weaponSnapshot.set(ModDataComponents.PERK_ACTIVE.get(),active.copy());
        return weaponSnapshot;
    }
    public ShotContext(UUID shooterId,String weaponId,ItemStack weaponSnapshot,float headMultiplier,int playerLight){
        this(shooterId,weaponId,weaponSnapshot,headMultiplier,playerLight,null,0,0,0);
    }
    public static String weaponId(ItemStack weapon) {
        return weapon.getOrDefault(ModDataComponents.WEAPON_INSTANCE_ID.get(), "");
    }

    public static String ensureWeaponId(ItemStack weapon) {
        String id = weaponId(weapon);
        if (id.isEmpty()) {
            id = UUID.randomUUID().toString();
            weapon.set(ModDataComponents.WEAPON_INSTANCE_ID.get(), id);
        }
        return id;
    }

    public static ShotContext capture(ServerPlayer shooter, ItemStack weapon) {
        String id = ensureWeaponId(weapon);
        var data=GunDataAccess.gunData(weapon).orElse(null);
        var bullet=data==null?null:data.getBulletData();
        var explosion=bullet==null?null:bullet.getExplosionData();
        return new ShotContext(shooter.getUUID(), id, weapon,
            GunDataAccess.headShotMultiplier(weapon), LightLevelCalculator.computeLightLevel(shooter),
            data==null?null:data.getTargetDamage(),bullet==null?0:bullet.getDamageAmount(),explosion==null?0:explosion.getDamage(),
            data==null||data.getTargetDamage()==null?0:com.atlanticpho.destiny2mod.difficulty.DifficultyConfig.requireNativeDamageUnitScale());
    }

    private static String targetKind(net.minecraft.world.entity.LivingEntity target){
        return target instanceof net.minecraft.world.entity.player.Player?"player":
            com.atlanticpho.destiny2mod.difficulty.EnemyAttachmentTypes.getRank(target).getSerializedName();
    }
    /** Input already includes the shot's perks/pellet share/range; precision is applied here once. */
    public float impactDamage(net.minecraft.world.entity.LivingEntity target,float modifiedBody,boolean precision){
        if(targetDamage==null)return modifiedBody*(precision?headMultiplier:1);
        if(referenceBody<=0)throw new IllegalStateException("Target profile requires a positive shot reference damage");
        return targetDamage.impact(targetKind(target),precision,damageUnitScale,modifiedBody/referenceBody);
    }
    /** Separate blast channel. Caller supplies radial falloff and self-damage policy. */
    public float blastDamage(net.minecraft.world.entity.LivingEntity target,float modifiedBlast){
        if(targetDamage==null)return modifiedBlast;
        if(referenceBlast<=0)throw new IllegalStateException("Target blast profile requires a positive shot reference blast");
        return targetDamage.blast(targetKind(target),damageUnitScale,modifiedBlast/referenceBlast);
    }

    public boolean isHeldBy(ServerPlayer player) {
        return shooterId.equals(player.getUUID()) && weaponId.equals(weaponId(player.getMainHandItem()));
    }

    /** Only award persistent progress to the original item still owned by the shooter.
     * Ambiguous creative copies deliberately receive no progress. */
    public ItemStack findWeapon(ServerPlayer player) {
        if (!shooterId.equals(player.getUUID())) return ItemStack.EMPTY;
        ItemStack found = ItemStack.EMPTY;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack candidate = player.getInventory().getItem(i);
            if (!candidate.isEmpty() && weaponId.equals(weaponId(candidate))) {
                if (!found.isEmpty()) return ItemStack.EMPTY;
                found = candidate;
            }
        }
        var stored=player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.ARMORY.get());
        for(String key:stored.getAllKeys()){
            var candidate=com.atlanticpho.destiny2mod.menu.ArmoryService.read(player,stored,key);
            if(!candidate.isEmpty()&&weaponId.equals(weaponId(candidate))){if(!found.isEmpty())return ItemStack.EMPTY;found=candidate;}
        }
        return found;
    }
    /** Commit the decoded stored instance after awarding delayed-shot progress/ammunition. */
    public void persistWeapon(ServerPlayer player,ItemStack changed){
        if(changed.isEmpty()||!shooterId.equals(player.getUUID())||!weaponId.equals(weaponId(changed)))return;
        for(int i=0;i<player.getInventory().getContainerSize();i++)
            if(weaponId.equals(weaponId(player.getInventory().getItem(i))))return;
        var stored=player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.ARMORY.get());
        String match=null;
        for(String key:stored.getAllKeys()){
            if(!weaponId.equals(weaponId(com.atlanticpho.destiny2mod.menu.ArmoryService.read(player,stored,key))))continue;
            if(match!=null)return;
            match=key;
        }
        if(match!=null){
            var next=stored.copy();
            next.put(match,changed.save(player.registryAccess()));
            player.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.ARMORY.get(),next);
        }
    }

    public DamageSource damageSource(DamageSource original, boolean precision) {
        return new GunDamageSource(original, this, precision);
    }
    public DamageSource damageSource(DamageSource original, boolean precision,float explosiveFraction) {
        return new GunDamageSource(original,this,precision,explosiveFraction);
    }

    /** Exact per-impact identity; nested explosions and ordinary melee do not inherit it. */
    public static class GunDamageSource extends DamageSource {
        private final ShotContext shot;
        private final boolean precision;
        private final float explosiveFraction;

        public GunDamageSource(DamageSource original, ShotContext shot, boolean precision) {
            this(original,shot,precision,0);
        }
        public GunDamageSource(DamageSource original,ShotContext shot,boolean precision,float explosiveFraction) {
            super(original.getEntity() == null ? original.typeHolder() : original.getEntity().registryAccess()
                .registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE).getHolderOrThrow(
                    net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE,
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("destiny2mod", "gun_"+GunDataAccess.element(shot.weaponSnapshot()).id))),
                original.getDirectEntity(), original.getEntity(), original.getSourcePosition());
            this.shot = shot;
            this.precision = precision;
            this.explosiveFraction=Math.clamp(explosiveFraction,0,1);
        }

        public ShotContext shot() { return shot; }
        public boolean precision() { return precision; }
        public float explosiveFraction(){return explosiveFraction;}
        public com.atlanticpho.destiny2mod.component.WeaponElement element() { return GunDataAccess.element(shot.weaponSnapshot()); }
    }
}
