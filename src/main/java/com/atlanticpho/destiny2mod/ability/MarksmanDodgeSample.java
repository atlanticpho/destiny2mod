package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.entity.AmmoPickupEntity;
import com.atlanticpho.destiny2mod.item.AmmoEconomy;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import net.minecraft.server.level.ServerPlayer;
import static com.atlanticpho.destiny2mod.network.GuardianActionPacket.*;

/** Four source-anatomical body directions, each with its own decoded motion curve.
 * Source bind eyes/toes establish +X front, bilateral joints +Y left, height +Z up.
 * Minecraft scale/time and world placement remain adapters; original camera/composition are unverified.
 * Activation behavior: Bungie Update 9.1.5, 2025-10-07, Marksman's Dodge.
 */
public final class MarksmanDodgeSample {
    public static final String CLIP = "native_245048_marksman_a9f9";
    public static final int DURATION = 20;
    /** Minecraft adaptation; the official change does not specify the original pickup radius. */
    public static final double PICKUP_RADIUS = 3;
    record Point(double tick, double distance) {}
    static java.util.Map<Integer,Point[]> loadDefinitions(GuardianAdditionalComponents.Inputs inputs){return java.util.Map.of(
        NATIVE_MARKSMAN_DODGE,loadMotion(inputs,"80A8A9F9"),NATIVE_MARKSMAN_BACK,loadMotion(inputs,"80A8AD90"),
        NATIVE_MARKSMAN_LEFT,loadMotion(inputs,"80A8AD92"),NATIVE_MARKSMAN_RIGHT,loadMotion(inputs,"80A8ADC6"));}
    private MarksmanDodgeSample() {}

    /** Four existing source clips; diagonal input selects its dominant source axis. */
    public static boolean supports(int forward, int strafe) { return forward != 0 || strafe != 0; }
    public static int action(int forward,int strafe) {
        if(!supports(forward,strafe))throw new IllegalArgumentException("Unsupported native Marksman direction");
        var axis=HunterActionRules.dodgeAxis(forward,strafe);
        return axis.forward()>0?NATIVE_MARKSMAN_DODGE:axis.forward()<0?NATIVE_MARKSMAN_BACK:axis.left()>0?NATIVE_MARKSMAN_LEFT:NATIVE_MARKSMAN_RIGHT;
    }

    private static Point[] loadMotion(GuardianAdditionalComponents.Inputs inputs,String sourceClip) {
        var path = "/data/destiny2mod/abilities/native_245048_marksman_"+sourceClip.substring(4).toLowerCase(java.util.Locale.ROOT)+"_motion.json";
        try{
            var root = inputs.json(path);
            var samples = root.getAsJsonArray("samples");
            var result = new Point[samples.size()];
            for (int i = 0; i < result.length; i++) {
                var row = samples.get(i).getAsJsonObject();
                double tick = row.get("mc_tick").getAsDouble(), distance = row.get("displacement_blocks").getAsDouble();
                result[i] = new Point(tick, distance);
            }
            return result;
        } catch (Exception error) { throw new IllegalStateException("Could not load native Marksman sample", error); }
    }

    public static double distance(double tick) {
        return distance(NATIVE_MARKSMAN_DODGE,tick);
    }
    public static double distance(int action,double tick) {
        var points=GuardianSkillDefinitions.additionalComponents().marksmanMotion().get(action);
        if(points==null)throw new IllegalArgumentException("Unknown native Marksman action");
        return distance(points,tick);
    }
    private static double distance(Point[] points,double tick) {
        if (!Double.isFinite(tick) || tick <= 0) return 0;
        int low=1,high=points.length;
        while(low<high){
            int mid=(low+high)>>>1;
            if(points[mid].tick()<tick)low=mid+1;else high=mid;
        }
        if(low==points.length)return points[low-1].distance();
        var a=points[low-1];var b=points[low];
        return a.distance()+(b.distance()-a.distance())*(tick-a.tick())/(b.tick()-a.tick());
    }
    public static double step(int elapsed) {
        return elapsed <= 0 || elapsed > DURATION ? 0 : distance(elapsed) - distance(elapsed - 1);
    }

    /** Shared horizontal collision/owner correction for ground and air casts.
     * Vertical velocity is retained; edge/fall/latency still await unified game validation.
     */
    public static void move(ServerPlayer player, net.minecraft.world.phys.Vec3 authorizedTarget) {
        var before = player.position(); boolean grounded = player.onGround();
        player.setSprinting(false);
        player.setDeltaMovement(0, player.getDeltaMovement().y, 0);
        // Own horizontal displacement, including zero-delta tail frames. Ordinary
        // client travel must not accumulate on top of this server-authored curve.
        player.move(net.minecraft.world.entity.MoverType.SELF,
            new net.minecraft.world.phys.Vec3(authorizedTarget.x - before.x, 0, authorizedTarget.z - before.z));
        boolean sameY = Math.abs(player.getY() - before.y) < 1e-8;
        if (grounded && sameY && !player.level().noCollision(player, player.getBoundingBox().move(0, -1e-5, 0)))
            player.setOnGround(true);
        var flags = java.util.EnumSet.of(net.minecraft.world.entity.RelativeMovement.Y_ROT,
            net.minecraft.world.entity.RelativeMovement.X_ROT);
        if (sameY) flags.add(net.minecraft.world.entity.RelativeMovement.Y);
        player.connection.teleport(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot(), flags);
        player.connection.resetPosition();
    }

    /** Accepted cast only, once, before START. No delayed reload callback.
     * Slots 0..2 are the project's three equipped weapons; storage guns are not reloaded.
     * Normal pickup distribution/perks remain; pickup before reload is an MC policy.
     */
    public static void activate(ServerPlayer player) {
        var operator = IGunOperator.fromLivingEntity(player);
        if (player.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get()) > 0
            || operator.getSynReloadState().getStateType().isReloading()) operator.cancelReload();
        player.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(), 0L); GunItem.clearReloadSession(player);
        for (var brick : player.serverLevel().getEntitiesOfClass(AmmoPickupEntity.class,
                player.getBoundingBox().inflate(PICKUP_RADIUS))) brick.tryAbilityPickup(player, PICKUP_RADIUS);
        for (int slot = 0; slot < 3; slot++) {
            var stack = player.getInventory().getItem(slot);
            if (!(stack.getItem() instanceof GunItem gun)) continue;
            int current = gun.getCurrentAmmoCount(stack);
            int missing = Math.max(0, GunDataAccess.magazineSize(stack) - current);
            int taken = player.getAbilities().instabuild ? missing : AmmoEconomy.consume(stack, missing);
            if (taken > 0) gun.setCurrentAmmoCount(stack, current + taken);
        }
        player.getInventory().setChanged(); player.inventoryMenu.broadcastChanges();
    }
}
