package com.atlanticpho.destiny2mod.client.input;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.combat.SourceSwordCombat;
import com.atlanticpho.destiny2mod.item.SourceSwordItem;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.SourceSwordPackets;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;

/** Sword-only controls: left = light, right = heavy, held C melee = guard. Guard and
 * light remain independent for source-defined powered light attack chains. */
@EventBusSubscriber(modid="destiny2mod", value=Dist.CLIENT)
public final class SourceSwordInput {
    private static String instance = "";
    private static int slot = -1;
    private static boolean attackDown, useDown, guardDown;
    private static final Map<Integer, SourceSwordPackets.State> STATES = new HashMap<>();
    private static net.minecraft.client.multiplayer.ClientLevel level;

    public static boolean holding() {
        var player = Minecraft.getInstance().player;
        return player != null && !com.atlanticpho.destiny2mod.client.render.VoidAspectView.ownsEquipment(player) && player.getMainHandItem().getItem() instanceof SourceSwordItem;
    }
    public static void cancel() {
        if(useDown&&Minecraft.getInstance().getConnection()!=null)
            NetworkHandler.sendToServer(new SourceSwordPackets.Input(SourceSwordPackets.HEAVY_UP,slot,instance));
        if (guardDown && Minecraft.getInstance().getConnection() != null)
            NetworkHandler.sendToServer(new SourceSwordPackets.Input(SourceSwordPackets.GUARD_OFF,slot,instance));
        instance = ""; slot = -1; attackDown = false; useDown = false; guardDown = false;
    }
    private static boolean synchronize(ItemStack stack) {
        var mc = Minecraft.getInstance(); var player = mc.player;
        if (player == null || mc.screen != null || mc.isPaused() || !player.isAlive() || player.isSpectator()
                || !(stack.getItem() instanceof SourceSwordItem) || com.atlanticpho.destiny2mod.client.AbilityClient.arcBusy()) {
            cancel(); return false;
        }
        String current = ShotContext.weaponId(stack);
        if (!current.equals(instance) || slot != player.getInventory().selected) {
            cancel(); instance = current; slot = player.getInventory().selected;
        }
        var profile=SourceSwordCombat.profile(stack);
        boolean guard = profile!=null&&profile.guard!=null&&com.atlanticpho.destiny2mod.client.AbilityClient.MELEE.isDown();
        if (guard != guardDown) { send(guard ? SourceSwordPackets.GUARD_ON : SourceSwordPackets.GUARD_OFF); guardDown = guard; }
        return true;
    }
    public static void poll(ItemStack stack) {
        if(!synchronize(stack))return;
        var mc=Minecraft.getInstance();
        // A press released between polls still has a KeyMapping click. Consume
        // it as input instead of discarding it after sampling only isDown().
        boolean attackClick=false,useClick=false;
        while(mc.options.keyAttack.consumeClick())attackClick=true;
        while(mc.options.keyUse.consumeClick())useClick=true;
        boolean attack = mc.options.keyAttack.isDown();
        if (attack && !attackDown || attackClick) send(SourceSwordPackets.LIGHT);
        attackDown = attack;
        boolean use=mc.options.keyUse.isDown();
        if(use&&!useDown||useClick)send(SourceSwordPackets.HEAVY);
        if(!use&&(useDown||useClick))send(SourceSwordPackets.HEAVY_UP);
        useDown=use;
        while (ShootInputHandler.RELOAD_KEY.consumeClick()) { }
    }
    public static void heavy() {
        var mc = Minecraft.getInstance();
        if(mc.player!=null&&synchronize(mc.player.getMainHandItem()))send(SourceSwordPackets.HEAVY);
    }
    private static void send(int operation) {
        if (!instance.isEmpty()) NetworkHandler.sendToServer(new SourceSwordPackets.Input(operation,slot,instance));
    }
    // Two presses can straddle a tick with both release and re-press
    // between polls. Vanilla may consume the second click before poll().
    // Release the light latch on the game input edge, not just on a sampled
    // up tick. Never dispatch an attack from a release event.
    @SubscribeEvent public static void mouseReleased(InputEvent.MouseButton.Post event) {
        if(attackDown&&event.getAction()==org.lwjgl.glfw.GLFW.GLFW_RELEASE
                &&Minecraft.getInstance().options.keyAttack.matchesMouse(event.getButton()))attackDown=false;
    }
    @SubscribeEvent public static void keyReleased(InputEvent.Key event) {
        if(attackDown&&event.getAction()==org.lwjgl.glfw.GLFW.GLFW_RELEASE
                &&Minecraft.getInstance().options.keyAttack.matches(event.getKey(),event.getScanCode()))attackDown=false;
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void interaction(InputEvent.InteractionKeyMappingTriggered event) {
        if (holding() && (event.isAttack() || event.isUseItem())) {
            event.setCanceled(true); event.setSwingHand(false);
            var mc=Minecraft.getInstance();
            if(!synchronize(mc.player.getMainHandItem()))return;
            // Vanilla may consume a short click before the regular sword poll.
            // Dispatch it here and latch it so a held button's poll cannot echo.
            if(event.isAttack()&&!attackDown){send(SourceSwordPackets.LIGHT);attackDown=true;}
            if(event.isUseItem()&&!useDown){send(SourceSwordPackets.HEAVY);useDown=true;}
        }
    }
    public static void receive(SourceSwordPackets.State packet) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || !Double.isFinite(packet.durationSeconds()) || packet.durationSeconds() < 0
                || packet.durationSeconds() > 600 || !Double.isFinite(packet.energy())) return;
        if (level != mc.level) { STATES.clear(); level = mc.level; }
        if (packet.action().equals("stop")) {
            var old = STATES.get(packet.entityId());
            if (old != null && old.instance().equals(packet.instance())) STATES.remove(packet.entityId());
            return;
        }
        if (!(mc.level.getEntity(packet.entityId()) instanceof net.minecraft.world.entity.LivingEntity player)
                || !packet.instance().equals(ShotContext.weaponId(player.getMainHandItem()))) return;
        var profile = SourceSwordCombat.profile(player.getMainHandItem());
        if (profile != null && packet.action().equals("energy")) {
            var old = STATES.get(packet.entityId());
            if (old != null && old.instance().equals(packet.instance()))
                STATES.put(packet.entityId(),new SourceSwordPackets.State(old.entityId(),old.instance(),old.action(),
                    old.startTick(),old.durationSeconds(),packet.guarding(),packet.energy()));
            return;
        }
        if (profile == null || !(packet.action().equals("idle") || packet.action().equals("guard") || packet.action().equals("guard_exit")
                || profile.actions.containsKey(packet.action()))) return;
        STATES.put(packet.entityId(),packet);
        if (player == mc.player) TimelessAPI.getGunDisplay(player.getMainHandItem()).ifPresent(display -> {
            if (display.getAnimationStateMachine() instanceof com.atlanticpho.destiny2mod.client.animation.statemachine.SourceSwordStateMachine machine)
                machine.accept(packet);
        });
    }
    public static SourceSwordPackets.State state(net.minecraft.world.entity.LivingEntity player) {
        if (player.level() != level) return null;
        var state = STATES.get(player.getId());
        return state != null && state.instance().equals(ShotContext.weaponId(player.getMainHandItem())) ? state : null;
    }
    /** Original material input melee_energy: normalized server sword energy.
     * Unknown or unbound profiles have no invented full-energy material state. */
    public static float energyFraction(net.minecraft.world.entity.LivingEntity player, ItemStack stack) {
        var profile=SourceSwordCombat.profile(stack);
        if (profile==null || profile.guard==null || player==null) return 0;
        var state=state(player);
        if (state==null || !state.instance().equals(ShotContext.weaponId(stack))) return 0;
        return (float)Math.clamp(state.energy()/profile.guard.energyCapacity,0,1);
    }
    @SubscribeEvent public static void logout(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) {
        releaseWorld(level);
    }
    private SourceSwordInput() { }
    public static void releaseWorld(Object world){if(level==world){instance="";slot=-1;attackDown=false;useDown=false;guardDown=false;STATES.clear();level=null;}}
}
