package com.atlanticpho.destiny2mod.client.input;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerSprint;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

/**
 * P0-b：客户端操作输入驱动（TACZ LocalPlayerDataHolder#tickHandleAction/tickShootCtrl 等价）。
 * - 左键射击：SEMI 按下瞬间、AUTO/BURST 按住连发（shoot() 内部处理冷却）。
 * - 切枪检测：主手物品变化 → draw()（触发拔枪动画/状态，修复切换物品栏后不渲染）。
 * - R 键换弹：reload()。
 */
@EventBusSubscriber(modid = Destiny2Mod.MODID, value = Dist.CLIENT)
public final class ShootInputHandler {
    public static final KeyMapping RELOAD_KEY = new KeyMapping(
        "key.destiny2mod.reload", KeyConflictContext.IN_GAME,
        InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, "key.categories.destiny2mod");

    private static ItemStack lastMainHand = ItemStack.EMPTY;
    private static ResourceLocation lastGunId = null;
    private static int lastSelectedSlot = -1;
    private static String lastWeaponInstance = "";
    private static boolean lastUseDown = false;
    private static boolean lastAttackDown = false;
    private static long triggerSequence;
    public static long triggerSequence(){return triggerSequence;}
    private static String heldGrenadeInstance="";
    private static final com.atlanticpho.destiny2mod.combat.ReloadAttackBuffer reloadAttack =
        new com.atlanticpho.destiny2mod.combat.ReloadAttackBuffer();
    /** A matching server refusal/cancellation retires its queued edge as well. */
    public static void cancelBufferedReloadAttack() { reloadAttack.clear(); }
    private static void releaseGrenades(){
        if(!heldGrenadeInstance.isEmpty())com.atlanticpho.destiny2mod.network.NetworkHandler.sendToServer(
            new com.atlanticpho.destiny2mod.network.message.ClientMessageGrenadeRelease(heldGrenadeInstance));
        heldGrenadeInstance="";
    }

    private ShootInputHandler() {
    }

    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.HIGHEST)
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || !player.isAlive() || mc.isPaused() || player.getVehicle() instanceof com.atlanticpho.destiny2mod.mobility.SparrowEntity) {
            reloadAttack.clear();
            SourceSwordInput.cancel();
            WeaponChargeInput.cancel();
            if(player!=null)releaseGrenades();else heldGrenadeInstance="";
            lastMainHand = ItemStack.EMPTY;
            lastGunId = null;
            lastSelectedSlot = -1;
            lastWeaponInstance = "";
            lastUseDown = false;
            lastAttackDown = mc.options.keyAttack.isDown();
            LocalPlayerSprint.stopSprint = false;
            return;
        }
        IClientPlayerGunOperator operator = IClientPlayerGunOperator.fromLocalPlayer(player);

        // ---- 切枪检测：gunId + 快捷栏槽位 + 武器实例 ----
        // 不能用 isSameItemSameComponents 比较枪械：每发射击 GUN_AMMO-1 都会改变组件，
        // 会误判为换枪 → draw() 重置射击时间戳/状态锁（射速被拖慢、spin 动画被杀、IS_DRAWING 刷屏）。
        // 槽位比较解决「多把同 gunId 枪」问题：从 A 槽切到 B 槽（同 gunId）时 gunId 不变，
        // 但 selected 变化 → 必须触发 draw，否则服务端 currentGunItem 仍引用旧槽位的枪，弹药扣错。
        ItemStack mainHand = player.getMainHandItem();
        IGun mainHandGun = IGun.getIGunOrNull(mainHand);
        ResourceLocation gunId = mainHandGun != null ? mainHandGun.getGunId(mainHand) : null;
        int selectedSlot = player.getInventory().selected;
        String weaponInstance = gunId == null ? "" : com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(mainHand);
        boolean changed;
        if (gunId != null) {
            changed = !java.util.Objects.equals(gunId, lastGunId) || selectedSlot != lastSelectedSlot
                || !java.util.Objects.equals(weaponInstance, lastWeaponInstance);
        } else {
            changed = lastGunId != null || selectedSlot != lastSelectedSlot
                || !ItemStack.isSameItemSameComponents(mainHand, lastMainHand);
        }
        if (changed) {
            reloadAttack.clear();
            WeaponChargeInput.cancel();
            releaseGrenades();
            // Menu operations may empty the old live stack before this tick.
            // draw expects the previous weapon, not the newly selected item.
            com.atlanticpho.destiny2mod.client.GuardianActionClient.interruptDaybreakPutAway();
            operator.draw(lastMainHand);
        }
        lastGunId = gunId;
        lastSelectedSlot = selectedSlot;
        lastWeaponInstance = weaponInstance;
        lastMainHand = mainHand.copy();

        // Curios also defaults to G. Route shared bindings by held item without rewriting user options.
        if(mainHandGun!=null)for(var key:mc.options.keyMappings) {
            if(key.getName().equals("key.curios.open.desc") && key.getKey().equals(RefitKey.REFIT_KEY.getKey()))
                while(key.consumeClick()) { }
        }
        while (RefitKey.REFIT_KEY.consumeClick()) {
            if (mc.screen == null && mainHandGun != null) {
                operator.aim(false);
                mc.setScreen(new com.atlanticpho.destiny2mod.client.gui.GunRefitScreen(mainHand));
            }
        }
        if (mc.screen != null) {
            LocalPlayerSprint.stopSprint = false;
            reloadAttack.clear();
            SourceSwordInput.cancel();
            WeaponChargeInput.cancel();
            lastAttackDown = mc.options.keyAttack.isDown();
            releaseGrenades();
            if (lastUseDown) operator.aim(false);
            lastUseDown = false;
            operator.tickAimingProgress();
            return;
        }
        if (com.atlanticpho.destiny2mod.client.ghost.GhostFirstPerson.interceptGunInput(
                mc.options.keyAttack.isDown() || mc.options.keyUse.isDown())) {
            reloadAttack.clear();
            SourceSwordInput.cancel();
            WeaponChargeInput.cancel();
            lastAttackDown = mc.options.keyAttack.isDown();
            releaseGrenades();
            if (lastUseDown) operator.aim(false);
            lastUseDown = false;
            LocalPlayerSprint.stopSprint = false;
            while (RELOAD_KEY.consumeClick()) { }
            while (mc.options.keyAttack.consumeClick()) { }
            operator.tickAimingProgress();
            return;
        }
        if (com.atlanticpho.destiny2mod.client.render.VoidAspectView.ownsEquipment(player)
                ||com.atlanticpho.destiny2mod.client.render.NativeFistsControlTagStorage.actualFistsInputContext(player)
                ||com.atlanticpho.destiny2mod.client.SuperClient.active(player)||com.atlanticpho.destiny2mod.client.render.NativeFistsWholeEquipmentHost.suppressesEquipment(player)) {
            // Super input has its own owner. The gun remains in MC's main hand;
            // polling it here would turn super secondary into ADS and held
            // primary into an unrelated permanent gun sprint lock.
            reloadAttack.clear();
            SourceSwordInput.cancel();
            WeaponChargeInput.cancel();
            releaseGrenades();
            if (lastUseDown || operator.isAim()) operator.aim(false);
            lastUseDown = false;
            lastAttackDown = mc.options.keyAttack.isDown();
            LocalPlayerSprint.stopSprint = false;
            while (RELOAD_KEY.consumeClick()) { }
            operator.tickAimingProgress();
            return;
        }
        if (mainHand.getItem() instanceof com.atlanticpho.destiny2mod.item.SourceSwordItem) {
            reloadAttack.clear();
            WeaponChargeInput.cancel();
            releaseGrenades();
            if (lastUseDown) operator.aim(false);
            lastUseDown=false;
            lastAttackDown=mc.options.keyAttack.isDown();
            LocalPlayerSprint.stopSprint=lastAttackDown;
            SourceSwordInput.poll(mainHand);
            operator.tickAimingProgress();
            return;
        }
        SourceSwordInput.cancel();
        // ---- 右键瞄准（ADS）：按下/松开沿状态边沿同步到服务端 ----
        boolean useDown = mc.options.keyUse.isDown();
        if (useDown != lastUseDown || changed && useDown) {
            lastUseDown = useDown;
            if (IGun.getIGunOrNull(player.getMainHandItem()) != null) {
                if(useDown)com.atlanticpho.destiny2mod.client.GuardianActionClient.interruptDaybreakPutAway();
                operator.aim(useDown);
            }
        }

        // ---- R 键换弹 ----
        while (RELOAD_KEY.consumeClick()) {
            reloadAttack.clear();
            WeaponChargeInput.cancel();
            Destiny2Mod.LOGGER.info("[Input] R key pressed, mainHand={}", player.getMainHandItem().getItem());
            if (IGun.getIGunOrNull(player.getMainHandItem()) != null) {
                com.atlanticpho.destiny2mod.client.GuardianActionClient.interruptDaybreakPutAway();
                operator.reload();
            }
        }

        // ---- 左键射击（主手持枪才处理）----
        KeyMapping attack = mc.options.keyAttack;
        boolean holdingGun = IGun.getIGunOrNull(player.getMainHandItem()) != null;
        // 开火键打断冲刺（对齐 TACZ ShootKey.autoShoot：LocalPlayerSprint.stopSprint = SHOOT_KEY.isDown()）
        // 不设这个的话，按住开火键时玩家仍在冲刺，LivingEntityAim.tickSprint 会把 sprintTimeS
        // 一直顶在 GunData.sprintTime（默认 0.2s），于是 LocalPlayerShoot（客户端）与
        // LivingEntityShoot（服务端）都返回 IS_SPRINTING —— 即「跑步时射击不生效」。
        LocalPlayerSprint.stopSprint = holdingGun && attack.isDown();
        if (LocalPlayerSprint.stopSprint && player.isSprinting()) player.setSprinting(false);
        boolean pressing = attack.isDown();
        boolean clicked = attack.consumeClick();
        // Vanilla may have consumed the click before ClientTickEvent.Post.
        boolean pressed = pressing && !lastAttackDown;
        if(pressed||!pressing&&lastAttackDown)triggerSequence++;
        lastAttackDown = pressing;
        if(!pressing)releaseGrenades();
        var grenade=com.atlanticpho.destiny2mod.combat.GrenadeProfile.of(mainHand);
        if((pressing || clicked) && grenade!=null && grenade.remoteRelease)
            heldGrenadeInstance=mainHand.getOrDefault(com.atlanticpho.destiny2mod.component.ModDataComponents.WEAPON_INSTANCE_ID.get(),"");
        boolean repeat = false;
        if (holdingGun) {
            var gun = IGun.getIGunOrNull(mainHand);
            var mode = gun.getFireMode(mainHand);
            repeat = mode == com.atlanticpho.destiny2mod.api.item.gun.FireMode.AUTO;
            // Retrofit repeats trigger requests, while preserving the gun's native mode and cadence.
            boolean retrofit = com.atlanticpho.destiny2mod.workshop.WeaponMods.active(mainHand,3564974257L);
            if(mode==com.atlanticpho.destiny2mod.api.item.gun.FireMode.SEMI&&retrofit)repeat=true;
            if (mode == com.atlanticpho.destiny2mod.api.item.gun.FireMode.BURST) {
                repeat = retrofit || com.atlanticpho.destiny2mod.api.TimelessAPI.getCommonGunIndex(gun.getGunId(mainHand))
                    .map(index -> index.getGunData().getBurstData().isContinuousShoot()).orElse(false);
            }
        }
        var chargeProfile=com.atlanticpho.destiny2mod.combat.WeaponChargeProfile.active(mainHand,player);
        boolean charged=chargeProfile!=null;
        var authoritativeOperator = com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(player);
        boolean queued = reloadAttack.pending(mainHand, selectedSlot);
        boolean requiredFeed = holdingGun && !com.atlanticpho.destiny2mod.combat.HeatWeapons.isHeat(mainHand) && mainHandGun.getCurrentAmmoCount(mainHand) <= 0
            && (operator.getDataHolder().clientReloading || authoritativeOperator.getSynReloadState().getStateType().isReloading()
                || mainHand.getItem() instanceof com.atlanticpho.destiny2mod.api.item.gun.AbstractGunItem gun
                    && gun.canReload(player, mainHand)
                    && (player.getAbilities().instabuild || com.atlanticpho.destiny2mod.item.AmmoEconomy.count(mainHand) > 0));
        if (requiredFeed && (clicked || pressed)) {
            reloadAttack.remember(mainHand, selectedSlot);
            queued = true;
        }
        if (queued && requiredFeed) {
            // A rejected early auto-reload request is retried through the same
            // admission until its source fire-recovery/cooldown permits it.
            // Attack never cancels this required feed, even for a short tap.
            if (!operator.getDataHolder().clientReloading && !authoritativeOperator.getSynReloadState().getStateType().isReloading()){
                com.atlanticpho.destiny2mod.client.GuardianActionClient.interruptDaybreakPutAway();
                operator.reload();
            }
        }
        boolean readyQueued = queued && holdingGun && mainHandGun.getCurrentAmmoCount(mainHand) > 0;
        if(charged&&(clicked||readyQueued||pressing))com.atlanticpho.destiny2mod.client.GuardianActionClient.interruptDaybreakPutAway();
        WeaponChargeInput.click(clicked || readyQueued,chargeProfile);
        boolean chargeHeld = WeaponChargeInput.pollHeld(mainHand,chargeProfile);
        if ((charged ? chargeHeld : (clicked || pressed || readyQueued || (pressing && repeat))) && holdingGun) {
            com.atlanticpho.destiny2mod.client.GuardianActionClient.interruptDaybreakPutAway();
            var result = operator.shoot();
            if (result == com.atlanticpho.destiny2mod.api.entity.ShootResult.SUCCESS
                || charged && WeaponChargeInput.renderSnapshot(mainHand) != null
                || result == com.atlanticpho.destiny2mod.api.entity.ShootResult.FORGE_EVENT_CANCEL)
                reloadAttack.clear();
            if(!pressing)releaseGrenades();
        }
        if (!requiredFeed && !readyQueued && !pressing) reloadAttack.clear();

        // ---- 瞄准进度 tick（第一人称开镜等依赖）----
        operator.tickAimingProgress();
    }
}
