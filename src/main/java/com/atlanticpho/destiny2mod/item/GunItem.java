package com.atlanticpho.destiny2mod.item;

import com.atlanticpho.destiny2mod.api.DefaultAssets;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.entity.ReloadState;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.api.item.attachment.AttachmentType;
import com.atlanticpho.destiny2mod.api.item.gun.AbstractGunItem;
import com.atlanticpho.destiny2mod.entity.shooter.ShooterDataHolder;
import com.atlanticpho.destiny2mod.client.renderer.item.GunItemRenderer;
import com.atlanticpho.destiny2mod.component.AmmoType;
import com.atlanticpho.destiny2mod.component.BulletType;
import com.atlanticpho.destiny2mod.component.FireMode;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.Rarity;
import com.atlanticpho.destiny2mod.entity.DestinyBullet;
import com.atlanticpho.destiny2mod.light.LightConfig;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.perk.WeaponPerk;
import com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.MagazineLockType;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/**
 * 命运2 枪械（整合设计方案 Phase 6）。
 * - 左键射击：客户端 mixin（LocalPlayerMixin）→ LocalPlayerShoot → ClientMessagePlayerShoot → 服务端 GunOperator → shoot()。
 * - 右键 ADS：仅客户端标记（FOV 缩放），use 返回 pass。
 * - 射击流程：冷却 → 弹匣消耗 → 枪口弹药实体；仅追踪步枪使用射线。
 * - 换弹：R 键或弹药耗尽自动触发，消耗该武器备弹，冷却 reloadTimeTicks。
 * - 后坐力：LocalPlayerRecoil 改变玩家瞄准方向；枪模动画独立播放。
 */
public class GunItem extends AbstractGunItem implements Equipable, com.atlanticpho.destiny2mod.api.item.nbt.GunItemDataAccessor {

    public static final ResourceLocation DEFAULT_GUN_ID = ResourceLocation.fromNamespaceAndPath("destiny2_gunpack", "weapon_1345867570");

    private final ResourceLocation gunId;
    private final Rarity fixedRarity;

    /** 每把枪独立物品：绑定各自 gunId 与固定稀有度（稀有度不参与掉落 roll）。 */
    public GunItem(ResourceLocation gunId, Rarity fixedRarity, Properties props) {
        super(SlotType.WEAPON, props);
        this.gunId = gunId;
        this.fixedRarity = fixedRarity;
    }

    // D2 guns use their own perks. This policy does not affect other mods' weapons or armor.
    @Override public boolean isEnchantable(ItemStack stack) { return false; }
    @Override public int getEnchantmentValue() { return 0; }
    @Override public int getEnchantmentValue(ItemStack stack) { return 0; }
    @Override public boolean isBookEnchantable(ItemStack stack, ItemStack book) { return false; }
    @Override public boolean supportsEnchantment(ItemStack stack, net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> enchantment) { return false; }
    @Override public boolean isPrimaryItemFor(ItemStack stack, net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> enchantment) { return false; }
    @Override public int getEnchantmentLevel(ItemStack stack, net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> enchantment) { return 0; }
    @Override public net.minecraft.world.item.enchantment.ItemEnchantments getAllEnchantments(ItemStack stack, net.minecraft.core.HolderLookup.RegistryLookup<net.minecraft.world.item.enchantment.Enchantment> lookup) {
        return net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY;
    }
    @Override public void verifyComponentsAfterLoad(ItemStack stack) {
        super.verifyComponentsAfterLoad(stack);
        stack.remove(net.minecraft.core.component.DataComponents.ENCHANTMENTS);
        stack.remove(net.minecraft.core.component.DataComponents.STORED_ENCHANTMENTS);
    }

    /** 该枪固定的稀有度（sweetbusiness=EXOTIC、mindbenders=LEGENDARY，不随掉落 roll）。 */
    public Rarity getFixedRarity() {
        return this.fixedRarity;
    }

    /** 固定稀有度 → MC Rarity（物品名称着色用，写入 DataComponents.RARITY）。 */
    public net.minecraft.world.item.Rarity toMcRarity() {
        return switch (this.fixedRarity) {
            case EXOTIC -> net.minecraft.world.item.Rarity.EPIC;
            case LEGENDARY -> net.minecraft.world.item.Rarity.RARE;
            case RARE -> net.minecraft.world.item.Rarity.UNCOMMON;
            default -> net.minecraft.world.item.Rarity.COMMON;
        };
    }

    @Override
    public Component getName(ItemStack stack) {
        Component name = super.getName(stack);
        return com.atlanticpho.destiny2mod.workshop.WeaponMods.isAdept(stack) ? name.copy().append(" (Adept)") : name;
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return this.slotType.equipmentSlot();
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, net.minecraft.world.entity.Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (!level.isClientSide) {
            // Registry aliases retain old saves, but never load the retired model/data.
            // Only replace a real inventory slot containing this exact stack; custom
            // equipment/storage callbacks can pass slot numbers from another container.
            if(entity instanceof ServerPlayer player && slot>=0 && slot<player.getInventory().getContainerSize()
                && player.getInventory().getItem(slot)==stack
                && (stack.is(ModRegistry.SWEET_BUSINESS_GUN.get()) || stack.is(ModRegistry.SUNSHOT_GUN.get()))) {
                var target=ModRegistry.GENERATED_GUNS.get(gunId.getPath());
                if(target!=null) {
                    var upgraded=stack.transmuteCopy(target.value());
                    var defaults=WeaponPerkRegistry.firstSlots(gunId,fixedRarity);
                    if(defaults!=null)upgraded.set(ModDataComponents.WEAPON_PERK_DATA.get(),defaults);
                    ((GunItem)target.value()).initializeStoredComponents(upgraded);
                    player.getInventory().setItem(slot,upgraded);
                    player.getInventory().setChanged();
                    com.atlanticpho.destiny2mod.perk.WeaponPerkEvents.clear(player);
                    return;
                }
            }
            initializeStoredComponents(stack);
            if (selected) {
                initializeSelectedProvenance(stack);
            }
        }
    }

    /** Complete the same one-time provenance initialization before an equipped snapshot is published. */
    public void initializeSelectedProvenance(ItemStack stack) {
        if (!stack.has(ModDataComponents.WEAPON_SOURCE.get())) stack.set(ModDataComponents.WEAPON_SOURCE.get(), "destiny2mod:legacy");
    }

    /** Initialize once when entering real storage, without ticking equipped weapon behavior. */
    public void initializeStoredComponents(ItemStack stack) {
            com.atlanticpho.destiny2mod.combat.ShotContext.ensureWeaponId(stack);
            if (stack.has(ModDataComponents.GUN_SKIN.get())&&!WeaponShaderService.supports(stack)) stack.remove(ModDataComponents.GUN_SKIN.get());
            if (!stack.has(ModDataComponents.WEAPON_PERK_DATA.get())
                && GunDataAccess.magazineSize(stack)>0) {
                var defaults=WeaponPerkRegistry.firstSlots(gunId,fixedRarity);
                if(defaults!=null){
                    stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),defaults);
                    stack.set(ModDataComponents.RARITY.get(),fixedRarity);
                }
            }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        // 右键 = ADS（仅客户端标记），此处不消耗也不进入使用状态。
        return InteractionResultHolder.pass(player.getItemInHand(hand));
    }

    /**
     * 枪械详情全部由 D2 风格图形 tooltip（ClientGunTooltip）接管，
     * 标准文本 tooltip 仅保留弹药余量（交互所需，其余信息不重复显示）。
     */
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int ammo = this.getCurrentAmmoCount(stack);
        tooltip.add(Component.literal(com.atlanticpho.destiny2mod.combat.HeatWeapons.isHeat(stack)
            ? "热量="+Math.round(com.atlanticpho.destiny2mod.combat.HeatWeapons.state(stack).heat()*100)+"%"
            : "弹药=" + ammo + "/" + GunDataAccess.magazineSize(stack))
            .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("备弹="+(AmmoEconomy.infinite(GunDataAccess.ammoType(stack))?"∞":AmmoEconomy.count(stack)+"/"+AmmoEconomy.cap(stack))).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal(GunDataAccess.element(stack).label));
    }

    // ---- 客户端渲染（TACZ GunItemRenderer 接入）----

    @OnlyIn(Dist.CLIENT)
    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private GunItemRenderer renderer;
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if(renderer==null)renderer=new GunItemRenderer(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
                return renderer;
            }
        });
    }

    // ---- IGun 实现（TACZ 渲染管线接入）----

    @Override
    public float getAimingZoom(ItemStack var1) {
        return 1.0f;
    }

    @Override
    public boolean useDummyAmmo(ItemStack var1) {
        return false;
    }

    @Override
    public int getDummyAmmoAmount(ItemStack var1) {
        return 0;
    }

    @Override
    public void setDummyAmmoAmount(ItemStack var1, int var2) {
    }

    @Override
    public void addDummyAmmoAmount(ItemStack var1, int var2) {
    }

    @Override
    public boolean hasMaxDummyAmmo(ItemStack var1) {
        return false;
    }

    @Override
    public int getMaxDummyAmmoAmount(ItemStack var1) {
        return 0;
    }

    @Override
    public void setMaxDummyAmmoAmount(ItemStack var1, int var2) {
    }

    @Override
    public boolean hasAttachmentLock(ItemStack var1) {
        return false;
    }

    @Override
    public void setAttachmentLock(ItemStack var1, boolean var2) {
    }

    public ResourceLocation registeredGunId() { return gunId; }

    @Override
    @Nonnull
    public ResourceLocation getGunId(ItemStack var1) {
        return this.gunId;
    }

    @Override
    public void setGunId(ItemStack var1, @Nullable ResourceLocation var2) {
    }

    @Override
    @Nonnull
    public ResourceLocation getGunDisplayId(ItemStack var1) {
        return DefaultAssets.DEFAULT_GUN_DISPLAY_ID;
    }

    @Override
    public void setGunDisplayId(ItemStack var1, @Nullable ResourceLocation var2) {
    }

    @Override
    public int getLevel(int var1) {
        return 0;
    }

    @Override
    public int getExp(int var1) {
        return 0;
    }

    @Override
    public int getMaxLevel() {
        return 0;
    }

    @Override
    public int getLevel(ItemStack var1) {
        return 0;
    }

    @Override
    public int getExp(ItemStack var1) {
        return 0;
    }

    @Override
    public int getExpToNextLevel(ItemStack var1) {
        return 0;
    }

    @Override
    public int getExpCurrentLevel(ItemStack var1) {
        return 0;
    }

    @Override
    public com.atlanticpho.destiny2mod.api.item.gun.FireMode getFireMode(ItemStack var1) {
        return GunDataAccess.fireMode(var1);
    }

    @Override
    public void setFireMode(ItemStack stack, @Nullable com.atlanticpho.destiny2mod.api.item.gun.FireMode fireMode) {
        if (fireMode == null) {
            return;
        }
        GunDataAccess.setFireMode(stack, fireMode);
    }

    /**
     * 与 TACZ AbstractGunItem.fireSelect 一致（1.21.1 适配）。
     */
    @Override
    public void fireSelect(com.atlanticpho.destiny2mod.entity.shooter.ShooterDataHolder data, ItemStack gunItemStack) {
        // 在 gunData fire_mode 列表内循环切换（与 TACZ 语义一致）
        GunDataAccess.cycleFireMode(gunItemStack);
    }

    /**
     * 与 TACZ AbstractGunItem.canReload 一致（1.21.1 适配）。
     */
    public boolean canReload(LivingEntity entity, ItemStack gunItemStack) {
        if(com.atlanticpho.destiny2mod.combat.HeatWeapons.isHeat(gunItemStack))
            return com.atlanticpho.destiny2mod.combat.HeatWeapons.state(gunItemStack).heat()>0;
        ResourceLocation gunId = this.getGunId(gunItemStack);
        com.atlanticpho.destiny2mod.resource.index.CommonGunIndex gunIndex = com.atlanticpho.destiny2mod.api.TimelessAPI.getCommonGunIndex(gunId).orElse(null);
        if (gunIndex == null) {
            return false;
        }
        if (this.useInventoryAmmo(gunItemStack)) {
            if (this.getMagazineLockType(gunItemStack) == MagazineLockType.DISABLED) {
                return false;
            }
            return true;
        }
        int ammoCount = this.getCurrentAmmoCount(gunItemStack);
        int maxAmmo = com.atlanticpho.destiny2mod.util.AttachmentDataUtils.getAmmoCountWithAttachment(gunItemStack, gunIndex.getGunData());
        return ammoCount < maxAmmo;
    }

    // ===== AbstractGunItem 抽象方法实现（TACZ 服务端逻辑 Java 化，对接项目组件） =====

    @Override
    public boolean startBolt(ShooterDataHolder data, ItemStack gunItemStack, LivingEntity shooter) {
        // 泵动枪拉栓：弹匣空时从该武器备弹装 1 发进待发位（取消换弹后的单发射击来源）；
        // 弹匣有弹时为纯泵动动作。换弹中拒绝。射速权威仍由射击冷却链保证。
        if (!(shooter instanceof ServerPlayer sp)) {
            return false;
        }
        if (sp.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get()) > sp.level().getGameTime()) {
            return false; // 换弹中
        }
        int ammo = this.getCurrentAmmoCount(gunItemStack);
        int magazineSize = GunDataAccess.magazineSize(gunItemStack);
        if (ammo <= 0) {
            AmmoType ammoType = GunDataAccess.ammoType(gunItemStack);
            boolean creative = sp.getAbilities().instabuild;
            if (!creative) {
                if (AmmoEconomy.count(gunItemStack) <= 0) {
                    return false;
                }
                AmmoEconomy.consume(gunItemStack, 1);
            }
            this.setCurrentAmmoCount(gunItemStack, 1);
            sp.inventoryMenu.broadcastChanges();
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.debug(
                "[BoltDebug] chambered from weapon reserve: ammo -> 1");
        }
        return false;
    }

    @Override
    public boolean tickBolt(ShooterDataHolder data, ItemStack gunItemStack, LivingEntity shooter) {
        return false;
    }

    @Override
    public void shoot(ShooterDataHolder data, ItemStack gunItemStack, java.util.function.Supplier<Float> pitch, java.util.function.Supplier<Float> yaw, LivingEntity shooter) {
        if (!(shooter instanceof ServerPlayer player)) {
            return;
        }
        if(com.atlanticpho.destiny2mod.combat.RenegadesExotics.heal(player,gunItemStack))return;
        if (com.atlanticpho.destiny2mod.combat.HeatWeapons.isHeat(gunItemStack)) {
            if(com.atlanticpho.destiny2mod.combat.HeatWeapons.accepted(player,gunItemStack)) {
                GunItem.fire(player,gunItemStack);
                player.setData(ModAttachmentTypes.GUN_LAST_SHOOT_TIME.get(),player.level().getGameTime());
            }
            return;
        }
        // Source profiles use the continuous native fraction writer. Preserve
        // the previous per-shot accumulator only for guns without that profile.
        long nowMs = System.currentTimeMillis();
        long lastMs = player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_SPIN_LAST_MS.get());
        long spinup = player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_SPINUP_MS.get());
        long baseIntervalMs = GunDataAccess.fireRateTicks(gunItemStack) * 50L;
        long spinupTime = 1L;
        var spinIndexOpt = com.atlanticpho.destiny2mod.api.TimelessAPI.getCommonGunIndex(this.getGunId(gunItemStack));
        if (spinIndexOpt.isPresent() && spinIndexOpt.get().getGunData().getSpinUp() != null) {
            var su = spinIndexOpt.get().getGunData().getSpinUp();
            baseIntervalMs = 60000L / Math.max(1, su.getBaseRpm());
            spinupTime = Math.max(1L, (long) (su.getTime() * 1000f));
        }
        if (spinIndexOpt.isEmpty() || spinIndexOpt.get().getGunData().getSourceSpinUpNative()==null) {
            if (lastMs > 0 && nowMs - lastMs <= baseIntervalMs * 2) {
                spinup = Math.min(spinup + (nowMs - lastMs), spinupTime);
            } else {
                spinup = 0L;
            }
            player.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_SPINUP_MS.get(), spinup);
        }
        player.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_SPIN_LAST_MS.get(), nowMs);
        // 弹药消耗：统一弹匣 -1。泵动枪的拉栓节奏由客户端本地状态驱动（服务端射速冷却兜底）。
        // 泵动枪换弹中射击 = 打断换弹（清装填会话，已装发数保留在弹匣）
        boolean manualAction = spinIndexOpt.isPresent()
            && spinIndexOpt.get().getGunData().getBolt() == com.atlanticpho.destiny2mod.resource.pojo.data.gun.Bolt.MANUAL_ACTION;
        boolean segmentedReload = spinIndexOpt.map(index -> index.getGunData().getSegmentedReload() != null).orElse(false);
        if ((manualAction || segmentedReload) && player.getData(ModAttachmentTypes.GUN_SHELL_START_TICK.get()) >= 0) {
            clearReloadSession(player);
            player.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(), 0L);
        }
        int ammo = this.getCurrentAmmoCount(gunItemStack);
        if (ammo <= 0) {
            // 弹匣空：拒绝射击（防白嫖），转自动换弹（拉栓会从背包装待发弹）
            GunItem.reload(player, gunItemStack);
            return;
        }
        com.atlanticpho.destiny2mod.combat.SourceSpinUpRuntime.accepted(player,gunItemStack);
        this.setCurrentAmmoCount(gunItemStack, ammo - 1);
        GunItem.fire(player, gunItemStack);
        player.setData(ModAttachmentTypes.GUN_LAST_SHOOT_TIME.get(), player.level().getGameTime());
        if (!com.atlanticpho.destiny2mod.combat.WeaponVolleyService.active(player)) finishShotReload(player,gunItemStack);
    }

    private static void finishShotReload(ServerPlayer player,ItemStack gunItemStack) {
        if(com.atlanticpho.destiny2mod.combat.HeatWeapons.isHeat(gunItemStack))return;
        com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.emptyMagazine(gunItemStack);
        if (IGun.getIGunOrNull(gunItemStack).getCurrentAmmoCount(gunItemStack) <= 0) {
            int sourceFireRecovery = GunDataAccess.gunData(gunItemStack)
                .map(com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData::getNativeFireRecoveryTicks).orElse(0);
            if (sourceFireRecovery > 0) {
                // Imported source fire recovery owns empty-reload admission,
                // independently of this weapon's gameplay feed deadline.
                var pending=player.getPersistentData();
                pending.putLong("d2_native_auto_reload_at",player.level().getGameTime()+sourceFireRecovery);
                pending.putString("d2_native_auto_reload_weapon",com.atlanticpho.destiny2mod.combat.ShotContext.ensureWeaponId(gunItemStack));
            } else GunItem.reload(player, gunItemStack);
            // Native profiles decay through the inactive phase during reload.
            if(com.atlanticpho.destiny2mod.combat.SourceSpinUpRuntime.profile(gunItemStack)==null)
                player.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_SPINUP_MS.get(), 0L);
        }
    }

    @Override
    public boolean startReload(ShooterDataHolder data, ItemStack gunItemStack, LivingEntity shooter) {
        if (shooter instanceof ServerPlayer player) {
            GunItem.reload(player, gunItemStack);
            return player.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get())>player.level().getGameTime();
        }
        return false;
    }

    @Override
    public ReloadState tickReload(ShooterDataHolder data, ItemStack gunItemStack, LivingEntity shooter) {
        if (shooter instanceof ServerPlayer player) {
            GunItem.tickReload(player, gunItemStack);
        }
        ReloadState state = new ReloadState();
        if (shooter instanceof ServerPlayer player) {
            long until = player.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get());
            if (until > player.level().getGameTime()) {
                state.setStateType(ReloadState.StateType.TACTICAL_RELOAD_FEEDING);
            }
        }
        return state;
    }

    @Override
    public void interruptReload(ShooterDataHolder data, ItemStack gunItemStack, LivingEntity shooter) {
        if (shooter instanceof ServerPlayer player) {
            // Network input can arrive before this tick's reload progression.
            // Settle due feeds once before clearing the remaining session; an
            // input at/after completion must not discard earned ammunition.
            tickReload(player, gunItemStack);
            player.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(), 0L);
        }
        // 清除泵动逐发装填会话（已装发数保留在弹匣里）
        if (shooter instanceof ServerPlayer player) {
            clearReloadSession(player);
        }
    }

    @Override
    public void melee(ShooterDataHolder data, LivingEntity attacker, ItemStack gunItemStack) {
        if (attacker.level().isClientSide) {
            return;
        }
        ResourceLocation gunId = this.getGunId(gunItemStack);
        com.atlanticpho.destiny2mod.api.TimelessAPI.getCommonGunIndex(gunId).ifPresent(index -> {
            com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunMeleeData gunMeleeData = index.getGunData().getMeleeData();
            if (gunMeleeData == null) {
                return;
            }
            com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunDefaultMeleeData meleeData = gunMeleeData.getDefaultMeleeData();
            if (meleeData == null) {
                return;
            }
            float damage = meleeData.getDamage();
            float distance = meleeData.getDistance();
            Vec3 eye = attacker.getEyePosition();
            Vec3 look = attacker.getViewVector(1.0f);
            Vec3 end = eye.add(look.scale(distance));
            BlockHitResult blockHit = attacker.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, attacker));
            Vec3 rayEnd = blockHit.getType() == HitResult.Type.MISS ? end : blockHit.getLocation();
            AABB aabb = new AABB(eye, rayEnd).inflate(1.0);
            Entity hit = null;
            double best = Double.MAX_VALUE;
            for (Entity e : attacker.level().getEntities(attacker, aabb, en -> en instanceof LivingEntity && !en.isSpectator())) {
                if (e == attacker) {
                    continue;
                }
                Optional<Vec3> clip = e.getBoundingBox().inflate(0.3).clip(eye, rayEnd);
                if (clip.isPresent()) {
                    double d = eye.distanceToSqr(clip.get());
                    if (d < best) {
                        best = d;
                        hit = e;
                    }
                }
            }
            if (hit instanceof LivingEntity living) {
                living.hurt(attacker.damageSources().mobAttack(attacker), damage);
            }
        });
    }

    @Override
    public int getCurrentAmmoCount(ItemStack var1) {
        if(com.atlanticpho.destiny2mod.combat.HeatWeapons.isHeat(var1))return 0;
        Integer ammo = var1.get(ModDataComponents.GUN_AMMO.get());
        // 组件缺失（创造物品栏填充时 gunData 未加载、命令/掉落前）→ 视为满弹
        if (ammo == null) {
            return GunDataAccess.magazineSize(var1);
        }
        return ammo;
    }

    @Override
    public void setCurrentAmmoCount(ItemStack var1, int var2) {
        if(com.atlanticpho.destiny2mod.combat.HeatWeapons.isHeat(var1))return;
        var1.set(ModDataComponents.GUN_AMMO.get(), var2);
    }

    @Override
    public void reduceCurrentAmmoCount(ItemStack var1) {
        int cur = this.getCurrentAmmoCount(var1);
        var1.set(ModDataComponents.GUN_AMMO.get(), Math.max(0, cur - 1));
    }

    @Override
    public void dropAllAmmo(Player var1, ItemStack var2) {
    }

    @Override
    @Nonnull
    public ItemStack getAttachment(ItemStack var1, AttachmentType var2) {
        return ItemStack.EMPTY;
    }

    @Override
    @Nonnull
    public ItemStack getBuiltinAttachment(ItemStack var1, AttachmentType var2) {
        return ItemStack.EMPTY;
    }

    @Override
    @Nullable
    public CompoundTag getAttachmentTag(ItemStack var1, AttachmentType var2) {
        return null;
    }

    @Override
    @Nonnull
    public ResourceLocation getBuiltInAttachmentId(ItemStack var1, AttachmentType var2) {
        return DefaultAssets.EMPTY_ATTACHMENT_ID;
    }

    @Override
    @Nonnull
    public ResourceLocation getAttachmentId(ItemStack var1, AttachmentType var2) {
        return DefaultAssets.EMPTY_ATTACHMENT_ID;
    }

    @Override
    public void installAttachment(@Nonnull ItemStack var1, @Nonnull ItemStack var2) {
    }

    @Override
    public void unloadAttachment(@Nonnull ItemStack var1, AttachmentType var2) {
    }

    @Override
    public boolean allowAttachment(ItemStack var1, ItemStack var2) {
        return false;
    }

    @Override
    public boolean allowAttachmentType(ItemStack var1, AttachmentType var2) {
        return false;
    }

    @Override
    public boolean hasBulletInBarrel(ItemStack var1) {
        return false;
    }

    @Override
    public void setBulletInBarrel(ItemStack var1, boolean var2) {
    }

    @Override
    public boolean useInventoryAmmo(ItemStack var1) {
        return false;
    }

    @Override
    public boolean hasInventoryAmmo(LivingEntity var1, ItemStack var2, boolean var3) {
        return false;
    }

    @Override
    public int getRPM(ItemStack var1) {
        return GunDataAccess.gunData(var1).map(d->d.getRoundsPerMinute()).orElse(300);
    }

    @Override
    public boolean isUseHeat(ItemStack var1) {
        return com.atlanticpho.destiny2mod.combat.HeatWeapons.isHeat(var1);
    }

    @Override
    public boolean isInfiniteAmmo(ItemStack var1) {
        return false;
    }

    @Override
    public MagazineLockType getMagazineLockType(ItemStack var1) {
        return MagazineLockType.DISABLED;
    }

    @Override
    public boolean isOverHeat(ItemStack var1) {
        return isUseHeat(var1)&&com.atlanticpho.destiny2mod.combat.HeatWeapons.state(var1).blocked();
    }

    @Override
    public int getHeatCount(ItemStack var1) {
        return isUseHeat(var1)?Math.round(com.atlanticpho.destiny2mod.combat.HeatWeapons.state(var1).heat()*1000):0;
    }

    @Override
    public void setHeatCount(ItemStack var1, int var2) {
    }

    @Override
    public int getUpperLimit(ItemStack var1) {
        return isUseHeat(var1)?1000:0;
    }

    @Override
    public int getHeatRate(ItemStack var1) {
        return 0;
    }

    @Override
    public int getCoolingRate(ItemStack var1) {
        return 0;
    }

    @Override
    public int getCoolingDelay(ItemStack var1) {
        return 0;
    }

    @Override
    public int getOverHeatTime(ItemStack var1) {
        return 0;
    }

    /** 开始换弹：进入换弹冷却（弹药由 finishReload 填充：泵动逐发 / 其他整段）。 */
    public static void reload(ServerPlayer player, ItemStack stack) {
        if(!player.isAlive() || stack!=player.getMainHandItem() || !(stack.getItem() instanceof GunItem))return;
        if(com.atlanticpho.destiny2mod.combat.HeatWeapons.isHeat(stack)){
            com.atlanticpho.destiny2mod.combat.HeatWeapons.reload(player,stack);return;
        }
        com.atlanticpho.destiny2mod.combat.WeaponVolleyService.cancel(player);
        long now = player.level().getGameTime();
        var pending=player.getPersistentData();
        if (pending.getLong("d2_native_auto_reload_at")>now
            && pending.getString("d2_native_auto_reload_weapon").equals(com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(stack))) return;
        long until = player.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get());
        if (now < until) {
            // 泵动枪：换弹被打断（切枪/射击清了会话）后允许立即重开，不让旧的换弹时长挡住新换弹；
            // 逐发会话仍存在 = 正在换弹中，拒绝
            if (player.getData(ModAttachmentTypes.GUN_SHELL_START_TICK.get()) >= 0
                || GunDataAccess.gunData(stack).map(d -> d.getBolt()).orElse(null)
                    != com.atlanticpho.destiny2mod.resource.pojo.data.gun.Bolt.MANUAL_ACTION
                    && !GunDataAccess.gunData(stack).map(d -> d.getSegmentedReload() != null).orElse(false)) {
                return;
            }
        }

        int ammo = stack.getItem() instanceof GunItem gi ? gi.getCurrentAmmoCount(stack) : stack.getOrDefault(ModDataComponents.GUN_AMMO.get(), 0);
        int magazineSize = GunDataAccess.magazineSize(stack);
        boolean hone=com.atlanticpho.destiny2mod.perk.RollEffects.honeRequested(player,stack,ammo);
        if (com.atlanticpho.destiny2mod.perk.RollEffects.honedLoaded(stack)||!hone&&ammo>=magazineSize)return;

        AmmoType ammoType = GunDataAccess.ammoType(stack);
        // 创造模式无背包弹药也可换弹（跳过消耗检查，finishReload 同步处理）
        boolean creative = player.getAbilities().instabuild;
        if (!hone && !creative && AmmoEconomy.count(stack) <= 0) {
            player.sendSystemMessage(Component.literal("弹药不足（缺少 " + ammoName(ammoType) + "）")
                .withStyle(ChatFormatting.RED));
            return;
        }

        var segmented = GunDataAccess.gunData(stack).map(d -> d.getSegmentedReload()).map(s->s.withClock(stack,player)).orElse(null);
        int need = segmented == null || creative ? magazineSize - ammo : Math.min(magazineSize - ammo, AmmoEconomy.count(stack));
        int duration = reloadTotalTicks(stack, player, need);
        stack.set(ModDataComponents.GUN_RELOAD_DURATION.get(), duration);
        boolean nativeMagazine = segmented == null && GunDataAccess.hasNativeMagazineCompletion(stack);
        player.getPersistentData().remove("d2_magazine_reload");
        if (nativeMagazine) {
            var plan = new net.minecraft.nbt.CompoundTag();
            plan.putLong("start", now);
            plan.putBoolean("hone",hone);
            plan.putLong("feed", now + GunDataAccess.magazineFeedTicks(stack, duration));
            plan.putLong("ready", now + GunDataAccess.magazineReadyTicks(stack, duration));
            plan.putLong("end", now + duration);
            player.getPersistentData().put("d2_magazine_reload", plan);
        }
        // The public reload lock ends at native readiness. The animation and
        // its sounds retain the separately frozen full duration above.
        player.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(), now
            + (nativeMagazine ? GunDataAccess.magazineReadyTicks(stack, duration) : duration));
        player.getPersistentData().putString("d2_reload_weapon",com.atlanticpho.destiny2mod.combat.ShotContext.ensureWeaponId(stack));
        // 泵动枪：启动逐发装填会话（玩家侧存储；切枪/射击打断保留已装发数）
        var boltForSession = GunDataAccess.gunData(stack).map(d -> d.getBolt()).orElse(null);
        if (segmented != null || boltForSession == com.atlanticpho.destiny2mod.resource.pojo.data.gun.Bolt.MANUAL_ACTION) {
            writeReloadSession(player, now, ammo);
            if (segmented != null) {
                var plan = new net.minecraft.nbt.CompoundTag();
                plan.putIntArray("feeds", segmented.feedTicks(need, duration));
                plan.putInt("rounds", need); plan.putInt("per_loop", segmented.roundsPerLoop);
                plan.putInt("next", 0); plan.putInt("fed", 0);
                if(segmented.schema==2) {
                    plan.putBoolean("native_clock",true);plan.putInt("loop_index",-1);
                    plan.putDouble("phase_end",segmented.introSeconds);
                }
                player.getPersistentData().put("d2_segmented_reload", plan);
            }
        }
        player.sendSystemMessage(Component.literal("换弹中...").withStyle(ChatFormatting.GRAY));
        com.atlanticpho.destiny2mod.combat.ReloadIntent.begin(player);
        // 打空自动换弹：通知客户端播 reload 动画 + 音效（与手动 R 走同一动画触发）
        var reloadMessage = com.atlanticpho.destiny2mod.network.message.ServerMessageGunReload.notification(
            player, stack, duration * 50, false, segmented!=null&&segmented.schema==2?segmented.loopSeconds:0,
            nativeMagazine || segmented!=null&&segmented.schema==2?now:0);
        com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(reloadMessage, player);
        com.atlanticpho.destiny2mod.network.NetworkHandler.sendToTrackingEntity(reloadMessage, player);
    }

    // ===== 泵动枪逐发装填（manual_action 专属；其他枪型保持整段填满） =====
    /** Reconcile an R prediction with the already running authoritative action.
     * Copy the actual frozen clock/phase; never restart or recompute its feed. */
    public static boolean synchronizeReload(ServerPlayer player,ItemStack stack,String rejectedPrediction) {
        long now=player.level().getGameTime(),until=player.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get());
        if(!(stack.getItem() instanceof GunItem)||until<=now
                ||!player.getPersistentData().getString("d2_reload_weapon").equals(com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(stack)))return false;
        int duration=stack.getOrDefault(ModDataComponents.GUN_RELOAD_DURATION.get(),0);
        if(duration<=0)return false;
        long start=player.getPersistentData().contains("d2_magazine_reload")
            ? player.getPersistentData().getCompound("d2_magazine_reload").getLong("start") : until-duration;
        var plan=player.getPersistentData().getCompound("d2_segmented_reload");
        var definition=GunDataAccess.gunData(stack).map(d->d.getSegmentedReload()).orElse(null);
        boolean nativeClock=definition!=null&&definition.schema==2&&plan.getBoolean("native_clock");
        double loop=nativeClock?(plan.getInt("loop_index")>=0?plan.getDouble("loop_seconds"):definition.withClock(stack,player).loopSeconds):0;
        var message=com.atlanticpho.destiny2mod.network.message.ServerMessageGunReload.replacement(
            player,stack,duration*50,loop,start,rejectedPrediction);
        com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(message,player);
        if(nativeClock&&plan.getInt("loop_index")>=0)
            sendNativeReloadStage(player,stack,start,plan.getInt("loop_index"),plan.getDouble("phase_start"),loop,
                plan.getBoolean("exit_started")?0:nativeReloadRemaining(player,stack));
        return true;
    }

    // 节奏与客户端 reload 动画分段对齐：intro 0.333s / 每发 loop 0.667s / end 0.652s。
    // 第 i 发在 intro + i*loop + 6 tick（压弹帧中段）装填；被打断（切枪）保留已装发数。

    private static final int SHELL_INTRO_TICKS = 7;   // reload_intro 0.333s
    private static final int SHELL_LOOP_TICKS = 13;   // reload_loop  0.667s（每发）
    private static final int SHELL_END_TICKS = 13;    // reload_end   0.652s
    private static final int SHELL_FEED_OFFSET = 3;   // loop 段内装填偏移（尽早装填，减少打断丢弹）

    /** 泵动枪逐发装填总时长（tick）；非泵动枪走原 reloadTicks。 */
    public static int reloadTotalTicks(ItemStack stack, net.minecraft.world.entity.player.Player player, int needShells) {
        var definition = GunDataAccess.gunData(stack).orElse(null);
        if (definition != null && definition.getSegmentedReload() != null) {
            if(definition.getSegmentedReload().schema==2)
                return Math.max(1,(int)Math.ceil(definition.getSegmentedReload().withClock(stack,player).seconds(Math.max(1,needShells))*20-1e-8));
            float seconds = (float)definition.getSegmentedReload().withPerks(stack).seconds(Math.max(1, needShells));
            if (definition.getSourceReloadTiming() != null)
                seconds = definition.getSourceReloadTiming().seconds(stack, stack.getOrDefault(ModDataComponents.GUN_AMMO.get(), 0) > 0, seconds);
            return GunDataAccess.perkReloadTicks(stack, Math.max(1, (int)Math.ceil(seconds * 20)), player);
        }
        var boltOpt = GunDataAccess.gunData(stack).map(d -> d.getBolt());
        if (boltOpt.orElse(null) == com.atlanticpho.destiny2mod.resource.pojo.data.gun.Bolt.MANUAL_ACTION) {
            int perLoop=com.atlanticpho.destiny2mod.perk.SharedPerkEffects.reloadRounds(stack,1);
            return GunDataAccess.perkReloadTicks(stack, SHELL_INTRO_TICKS + SHELL_LOOP_TICKS * Math.max(1,(needShells+perLoop-1)/perLoop) + SHELL_END_TICKS, player);
        }
        return GunDataAccess.reloadTicks(stack, player);
    }

    /** 在玩家侧记录逐发装填会话（物品 CUSTOM_DATA 写入不可靠，玩家 attachment 已验证可靠）。 */
    private static void writeReloadSession(ServerPlayer player, long startTick, int startAmmo) {
        player.getPersistentData().remove("d2_segmented_reload");
        player.setData(ModAttachmentTypes.GUN_SHELL_START_TICK.get(), startTick);
        player.setData(ModAttachmentTypes.GUN_SHELL_START_AMMO.get(), startAmmo);
        com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.debug("[ShellReload] session start: tick={}, startAmmo={}", startTick, startAmmo);
    }

    /** 清除逐发装填会话（装满/背包空/切枪/射击打断时调用）。已装发数保留在弹匣。 */
    public static void clearReloadSession(ServerPlayer player) {
        player.setData(ModAttachmentTypes.GUN_SHELL_START_TICK.get(), -1L);
        player.getPersistentData().remove("d2_segmented_reload");
        player.getPersistentData().remove("d2_magazine_reload");
    }

    /**
     * 服务端玩家 tick 入口：换弹推进。泵动枪逐发装填（每发一次消耗+同步），
     * 其他枪型到期整段填满。
     */
    public static void tickReload(ServerPlayer player, ItemStack stack) {
        var pending=player.getPersistentData();
        long autoReloadAt=pending.getLong("d2_native_auto_reload_at");
        if(autoReloadAt>0) {
            boolean same=player.isAlive() && stack==player.getMainHandItem()
                && pending.getString("d2_native_auto_reload_weapon").equals(com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(stack));
            if(!same || player.level().getGameTime()>=autoReloadAt) {
                pending.remove("d2_native_auto_reload_at");pending.remove("d2_native_auto_reload_weapon");
                if(same && stack.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)==0) reload(player,stack);
            }
        }
        if(player.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get())>0 && (!player.isAlive()
            || !player.getPersistentData().getString("d2_reload_weapon").equals(com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(stack)))) {
            player.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),0L);clearReloadSession(player);return;
        }
        if (stack.getItem() instanceof GunItem) {
            finishReload(player, stack);
        }
    }

    /** 换弹推进：泵动逐发 / 其他整段。 */
    private static void finishReload(ServerPlayer player, ItemStack stack) {
        long startTick = player.getData(ModAttachmentTypes.GUN_SHELL_START_TICK.get());
        if (startTick >= 0) {
            tickShellReload(player, stack, startTick, player.getData(ModAttachmentTypes.GUN_SHELL_START_AMMO.get()));
            return;
        }
        finishMagazineReload(player, stack);
    }

    /** 泵动逐发：每到一发时刻装填 1 发（消耗背包弹药并同步客户端）。 */
    private static void tickShellReload(ServerPlayer player, ItemStack stack, long startTick, int startAmmo) {
        if (player.getPersistentData().contains("d2_segmented_reload")) {
            tickSegmentedReload(player, stack, startTick);
            return;
        }
        long now = player.level().getGameTime();
        long until = player.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get());
        if (until <= 0) {
            clearReloadSession(player); // 会话已被外部取消
            return;
        }
        int magazineSize = GunDataAccess.magazineSize(stack);
        AmmoType ammoType = GunDataAccess.ammoType(stack);
        int ammo = stack.getItem() instanceof GunItem gi ? gi.getCurrentAmmoCount(stack) : stack.getOrDefault(ModDataComponents.GUN_AMMO.get(), 0);
        if (ammo >= magazineSize) {
            if (now >= until) {
                clearReloadSession(player);
                player.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(), 0L);
                com.atlanticpho.destiny2mod.perk.WeaponPerkEvents.onReloadFinished(player, stack);
            }
            return;
        }
        int shellIndex = ammo - startAmmo;
        if (shellIndex < 0) {
            clearReloadSession(player);
            return;
        }
        int perLoop=com.atlanticpho.destiny2mod.perk.SharedPerkEffects.reloadRounds(stack,1);
        int baseDuration = SHELL_INTRO_TICKS + SHELL_LOOP_TICKS * Math.max(1,(magazineSize-startAmmo+perLoop-1)/perLoop) + SHELL_END_TICKS;
        long shellAt = startTick + Math.round((SHELL_INTRO_TICKS + SHELL_LOOP_TICKS * (shellIndex/perLoop) + SHELL_FEED_OFFSET)
            * (until - startTick) / (double) baseDuration);
        if (now < shellAt) {
            return; // 未到本发装填时刻
        }
        boolean creative = player.getAbilities().instabuild;
        int amount=Math.min(perLoop,magazineSize-ammo);
        if (!creative) {
            if (AmmoEconomy.count(stack) <= 0) {
                clearReloadSession(player);
                player.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(), 0L);
                player.sendSystemMessage(Component.literal("弹药不足，装填中断").withStyle(ChatFormatting.RED));
                return;
            }
            amount=AmmoEconomy.consume(stack,amount);
        }
        if (stack.getItem() instanceof GunItem gi) {
            gi.setCurrentAmmoCount(stack, ammo + amount);
        } else {
            stack.set(ModDataComponents.GUN_AMMO.get(), ammo + amount);
        }
        player.inventoryMenu.broadcastChanges();
        com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.debug("[ShellReload] chambered shell #{}: ammo -> {}",
            shellIndex + 1, ammo + 1);

    }

    private static void tickSegmentedReload(ServerPlayer player, ItemStack stack, long startTick) {
        long until = player.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get());
        if (until <= 0) { clearReloadSession(player); return; }
        var plan = player.getPersistentData().getCompound("d2_segmented_reload");
        if(plan.getBoolean("native_clock")) { tickNativeSegmentedReload(player,stack,startTick,plan);return; }
        int[] feeds = plan.getIntArray("feeds");
        int next = plan.getInt("next"), fed = plan.getInt("fed");
        int capacity = GunDataAccess.magazineSize(stack);
        long now = player.level().getGameTime();
        boolean earlyStop = false;
        while (next < feeds.length && now - startTick >= feeds[next]) {
            int ammo = stack.getOrDefault(ModDataComponents.GUN_AMMO.get(), 0);
            int have = player.getAbilities().instabuild ? Integer.MAX_VALUE : AmmoEconomy.count(stack);
            int amount = Math.min(Math.min(plan.getInt("per_loop"), plan.getInt("rounds") - fed), Math.min(capacity - ammo, have));
            if (amount <= 0) { earlyStop = true; break; }
            if (!player.getAbilities().instabuild) AmmoEconomy.consume(stack, amount);
            stack.set(ModDataComponents.GUN_AMMO.get(), ammo + amount);
            fed += amount; next++;
            plan.putInt("fed", fed); plan.putInt("next", next);
            player.getInventory().setChanged(); player.inventoryMenu.broadcastChanges();
        }
        if (earlyStop || now >= until) {
            clearReloadSession(player); player.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(), 0L);
            if (fed > 0) com.atlanticpho.destiny2mod.perk.WeaponPerkEvents.onReloadFinished(player, stack);
            if (earlyStop) {
                var message = com.atlanticpho.destiny2mod.network.message.ServerMessageGunReload.notification(player, stack, 0, true,0,0);
                com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(message, player);
                com.atlanticpho.destiny2mod.network.NetworkHandler.sendToTrackingEntity(message, player);
            }
        }
    }

    /** Original ordinary mode2 freezes deadlines at loop activation. Its feed
     * callback reads the current round-count property; modifiers are not applied
     * retroactively to a loop already playing. Fractional boundaries accumulate
     * before MC tick quantization, avoiding one rounding error per shell. */
    private static void tickNativeSegmentedReload(ServerPlayer player,ItemStack stack,long startTick,
                                                  net.minecraft.nbt.CompoundTag plan) {
        var source=GunDataAccess.gunData(stack).orElseThrow().getSegmentedReload();
        double elapsed=(player.level().getGameTime()-startTick)/20.0;
        while(true) {
            int index=plan.getInt("loop_index");
            if(index>=0 && !plan.getBoolean("phase_fed") && elapsed+1e-8>=plan.getDouble("feed_at")) {
                int ammo=stack.getOrDefault(ModDataComponents.GUN_AMMO.get(),0);
                int amount=Math.min(source.withPerks(stack).roundsPerLoop,nativeReloadRemaining(player,stack));
                if(amount>0) {
                    if(!player.getAbilities().instabuild)amount=AmmoEconomy.consume(stack,amount);
                    stack.set(ModDataComponents.GUN_AMMO.get(),ammo+amount);
                    plan.putInt("fed",plan.getInt("fed")+amount);
                    player.getInventory().setChanged();player.inventoryMenu.broadcastChanges();
                }
                plan.putBoolean("phase_fed",true);
            }
            double boundary=plan.getDouble("phase_end");
            if(elapsed+1e-8<boundary)return;
            // Once the exit clip starts the tube is closed. A reserve or
            // capacity change must not restart feeding during that phase.
            boolean exiting=plan.getBoolean("exit_started");
            int remaining=exiting?0:nativeReloadRemaining(player,stack);
            if(remaining<=0) {
                if(!exiting && source.endSeconds>0 && index>=0) {
                    plan.putBoolean("exit_started",true);
                    plan.putBoolean("phase_fed",true);
                    plan.putInt("loop_index",index+1);
                    plan.putDouble("phase_start",boundary);
                    plan.putDouble("loop_seconds",source.endSeconds);
                    plan.putDouble("phase_end",boundary+source.endSeconds);
                    int total=(int)Math.ceil((boundary+source.endSeconds)*20-1e-8);
                    player.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),startTick+total);
                    stack.set(ModDataComponents.GUN_RELOAD_DURATION.get(),total);
                    sendNativeReloadStage(player,stack,startTick,index+1,boundary,source.endSeconds,0);
                    continue;
                }
                sendNativeReloadStage(player,stack,startTick,index+1,boundary,0,0);
                clearReloadSession(player);player.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),0L);
                if(plan.getInt("fed")>0)com.atlanticpho.destiny2mod.perk.WeaponPerkEvents.onReloadFinished(player,stack);
                return;
            }
            var clock=source.withClock(stack,player);
            plan.putInt("loop_index",++index);plan.putBoolean("phase_fed",false);
            plan.putDouble("phase_start",boundary);plan.putDouble("loop_seconds",clock.loopSeconds);
            plan.putDouble("phase_end",boundary+clock.loopSeconds);
            plan.putDouble("feed_at",boundary+clock.feedSeconds);
            plan.putInt("per_loop",clock.roundsPerLoop);
            // Future loops are a UI estimate only; the next activation reads
            // the current original curve and supported MOD perk values again.
            int loops=clock.loops(remaining);
            int duration=Math.max(1,(int)Math.ceil((boundary+loops*clock.loopSeconds+clock.endSeconds)*20-1e-8));
            player.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),startTick+duration);
            stack.set(ModDataComponents.GUN_RELOAD_DURATION.get(),duration);
            sendNativeReloadStage(player,stack,startTick,index,boundary,clock.loopSeconds,remaining);
        }
    }
    private static int nativeReloadRemaining(ServerPlayer player,ItemStack stack) {
        int missing=Math.max(0,GunDataAccess.magazineSize(stack)-stack.getOrDefault(ModDataComponents.GUN_AMMO.get(),0));
        return player.getAbilities().instabuild?missing:Math.min(missing,AmmoEconomy.count(stack));
    }
    private static void sendNativeReloadStage(ServerPlayer player,ItemStack stack,long session,int index,
                                               double start,double seconds,int remaining) {
        var message=new com.atlanticpho.destiny2mod.network.message.ServerMessageGunReloadStage(
            player.getId(),stack.copy(),session,index,start,seconds,remaining,
            com.atlanticpho.destiny2mod.combat.ReloadIntent.active(player));
        com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(message,player);
        com.atlanticpho.destiny2mod.network.NetworkHandler.sendToTrackingEntity(message,player);
    }

    /** Settle an owned native feed once, then unlock at readiness. Visual end
     * never authorizes ammunition or delays a ready shot. */
    private static void finishMagazineReload(ServerPlayer player, ItemStack stack) {
        long now = player.level().getGameTime();
        long until = player.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get());
        if (until <= 0) return; // 没有挂起的换弹
        var nativePlan = player.getPersistentData().getCompound("d2_magazine_reload");
        if (nativePlan.contains("feed")) {
            if (!nativePlan.getBoolean("fed") && now >= nativePlan.getLong("feed")) {
                int ammo = stack.getItem() instanceof GunItem gi ? gi.getCurrentAmmoCount(stack)
                    : stack.getOrDefault(ModDataComponents.GUN_AMMO.get(), 0);
                boolean creative = player.getAbilities().instabuild;
                int have = creative ? Integer.MAX_VALUE : AmmoEconomy.count(stack);
                int fill = com.atlanticpho.destiny2mod.combat.SunshotRules.transfer(
                    ammo, GunDataAccess.magazineSize(stack), have);
                // Mark the session before publishing ammo. A same-tick attack,
                // cancel, or repeated tick cannot transfer the magazine twice.
                nativePlan.putBoolean("fed", true);
                boolean hone=nativePlan.getBoolean("hone");
                nativePlan.putInt("loaded", hone?0:fill);
                if(hone){
                    if(com.atlanticpho.destiny2mod.perk.RollEffects.honeFeed(stack,ammo)){
                        player.getInventory().setChanged();player.inventoryMenu.broadcastChanges();
                    }
                }else if (fill > 0) {
                    if (!creative) AmmoEconomy.consume(stack, fill);
                    stack.set(ModDataComponents.GUN_AMMO.get(), ammo + fill);
                    player.getInventory().setChanged(); player.inventoryMenu.broadcastChanges();
                }
            }
            if (now >= nativePlan.getLong("ready")) {
                boolean loaded = nativePlan.getInt("loaded") > 0;
                player.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(), 0L);
                clearReloadSession(player);
                if (loaded) com.atlanticpho.destiny2mod.perk.WeaponPerkEvents.onReloadFinished(player, stack);
            }
            return;
        }
        if (now < until) return; // 仍在换弹中

        int magazineSize = GunDataAccess.magazineSize(stack);
        AmmoType ammoType = GunDataAccess.ammoType(stack);
        int ammo = stack.getItem() instanceof GunItem gi ? gi.getCurrentAmmoCount(stack) : stack.getOrDefault(ModDataComponents.GUN_AMMO.get(), 0);
        if (ammo >= magazineSize) { player.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),0L); return; }

        boolean creative = player.getAbilities().instabuild;
        int have = creative ? Integer.MAX_VALUE : AmmoEconomy.count(stack);
        if (have <= 0) { player.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),0L); return; }

        int toFill = com.atlanticpho.destiny2mod.combat.SunshotRules.transfer(ammo,magazineSize,have);
        if (!creative) {
            AmmoEconomy.consume(stack, toFill);
        }
        stack.set(ModDataComponents.GUN_AMMO.get(), ammo + toFill);
        player.getInventory().setChanged();player.inventoryMenu.broadcastChanges();
        player.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(), 0L); // 完成，重置挂起标记
        player.sendSystemMessage(Component.literal("换弹完成：" + (ammo + toFill) + "/" + magazineSize)
            .withStyle(ChatFormatting.GRAY));
        // W4.2：换弹完成 → 杀戮弹夹（DAMAGE_RELOAD）激活
        com.atlanticpho.destiny2mod.perk.WeaponPerkEvents.onReloadFinished(player, stack);
    }

    /**
     * Payday（固有特性）：拾取弹药实体时自动从该武器备弹装填进弹匣（无需手动换弹）。
     * 仅对 sweetbusiness 生效。返回是否发生了装填。
     */
    public static boolean paydayRefill(ServerPlayer player, ItemStack gun) {
        if (!(gun.getItem() instanceof GunItem)) {
            return false;
        }
        IGun iGun = IGun.getIGunOrNull(gun);
        if (iGun == null) {
            return false;
        }
        ResourceLocation gunId = iGun.getGunId(gun);
        if (!com.atlanticpho.destiny2mod.perk.SharedPerkEffects.has(gun,"payday",3755070117L)) {
            return false;
        }
        int magazineSize = GunDataAccess.magazineSize(gun);
        int ammo = gun.getItem() instanceof GunItem gi ? gi.getCurrentAmmoCount(gun) : gun.getOrDefault(ModDataComponents.GUN_AMMO.get(), 0);
        int need = magazineSize - ammo;
        if (need <= 0) {
            return false;
        }
        AmmoType ammoType = GunDataAccess.ammoType(gun);
        int have = AmmoEconomy.count(gun);
        if (have <= 0) {
            return false;
        }
        int fill = Math.min(need, have);
        AmmoEconomy.consume(gun, fill);
        gun.set(ModDataComponents.GUN_AMMO.get(), ammo + fill);
        // 弹匣已满则取消挂起的换弹（Payday 免手动换弹语义）
        player.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(), 0L);
        player.sendSystemMessage(Component.literal("Payday：弹药已装填 " + (ammo + fill) + "/" + magazineSize)
            .withStyle(ChatFormatting.GOLD));
        // Payday is an automatic refill, not a completed reload for Kill Clip.
        return true;
    }

    /**
     * 当前精准度（inaccuracy 度数，越小越准）。参考 TACZ InaccuracyType 按姿势取值；
     * 先用基础 gunData 值（暂不接入附件 InaccuracyModifier）。
     * Payday（Sweet Business 固有）：腰射（非开镜）时精准度大幅提升（×0.3）。
     */
    private static float getInaccuracy(ServerPlayer player, ItemStack stack) {
        IGun iGun = IGun.getIGunOrNull(stack);
        if (iGun == null) {
            return 0f;
        }
        ResourceLocation gunId = iGun.getGunId(stack);
        var indexOpt = TimelessAPI.getCommonGunIndex(gunId);
        if (indexOpt.isEmpty()) {
            return 0f;
        }
        var gunData = indexOpt.get().getGunData();
        var inaccuracyMap = gunData.getInaccuracy();
        if (inaccuracyMap == null || inaccuracyMap.isEmpty()) {
            return 0f;
        }
        com.atlanticpho.destiny2mod.resource.pojo.data.gun.InaccuracyType type =
            com.atlanticpho.destiny2mod.resource.pojo.data.gun.InaccuracyType.getInaccuracyType(player);
        float inaccuracy = Math.max(inaccuracyMap.getOrDefault(type, 0f), 0f);
        // Payday：sweetbusiness 腰射（非开镜）精准度提升 ×0.3
        if (type != com.atlanticpho.destiny2mod.resource.pojo.data.gun.InaccuracyType.AIM
            && com.atlanticpho.destiny2mod.perk.SharedPerkEffects.has(stack,"payday",3755070117L)
            && com.atlanticpho.destiny2mod.combat.SourceSpinUpRuntime.fraction(player,stack)>=1) {
            inaccuracy *= 0.85f;
        }
        // W5.3：大师杰作聚焦稳定性（-1%/阶，散布越小越准）
        // The source airborne term is an absolute angular error. A ratio
        // against a zero ground spread silently drops Air Assault entirely.
        var stats=gunData.getNativePerkStats();
        if(!player.onGround()&&stats!=null){
            double air=stats.valueFor(stack,"airborne",false);
            if(Double.isFinite(air)&&air>0)inaccuracy+=(float)Math.toDegrees(air);
        }
        return GunDataAccess.inaccuracy(stack, inaccuracy) * com.atlanticpho.destiny2mod.perk.SharedPerkEffects.accuracy(player,stack) * com.atlanticpho.destiny2mod.armor.ActiumEffect.accuracy(player,stack);
    }

    /** 按子弹类型发射：PROJECTILE 生成实体子弹（bullet_amount 弹丸循环，霰弹散布），HITSCAN 射线检测。 */
    private static void fire(ServerPlayer player, ItemStack stack) {
        com.atlanticpho.destiny2mod.perk.SharedPerkEffects.fired(player,stack);
        var shot = com.atlanticpho.destiny2mod.combat.ShotContext.capture(player, stack);
        // Freeze ADS at the accepted discharge, rather than the last 20 Hz
        // perk update or whatever weapon the player holds at arrow impact.
        var shotState=com.atlanticpho.destiny2mod.perk.SharedPerkEffects.state(shot.weaponSnapshot());
        shotState.putBoolean("aim",com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(player).getSynAimingProgress()>.5f);
        shot.weaponSnapshot().set(ModDataComponents.PERK_ACTIVE.get(),shotState);
        com.atlanticpho.destiny2mod.combat.RenegadesExotics.snapshot(player,shot);
        shot.sampleDispersion(player,stack);
        var rockets=GunDataAccess.gunData(stack).map(d->d.getSourceRocketVolley()).orElse(null);
        if(rockets!=null) {
            // The source overrides the internal barrel cadence separately from
            // the inventory's whole-volley RPM. No extra ammo or trigger packets.
            ItemStack snapshot=stack.copy();
            var tracking=com.atlanticpho.destiny2mod.combat.SourceRocketTracking.begin(player,stack,shot);
            com.atlanticpho.destiny2mod.combat.WeaponVolleyService.begin(player,stack,rockets.timing(),
                ()->{if(tracking==null)com.atlanticpho.destiny2mod.entity.MountaintopGrenade.launch(player,snapshot,shot);else tracking.launch(snapshot);},
                ()->{if(tracking!=null)tracking.finished();finishShotReload(player,stack);});
            return;
        }
        var volley=GunDataAccess.gunData(stack).map(d->d.getTimedVolley()).orElse(null);
        if(volley!=null) {
            // Keep one shot/perk snapshot and one whole-volley damage budget.
            // Each deadline samples the player's current muzzle and direction.
            ItemStack snapshot=stack.copy();
            float damageMultiplier=GunDataAccess.perkDamageMultiplier(snapshot,player);
            com.atlanticpho.destiny2mod.combat.WeaponVolleyService.begin(player,stack,volley,
                ()->fireProjectiles(player,snapshot,shot,volley.projectileCount,damageMultiplier),
                ()->finishShotReload(player,stack));
            return;
        }
        fireProjectiles(player,stack,shot,1,Float.NaN);
    }

    private static void fireProjectiles(ServerPlayer player,ItemStack stack,
            com.atlanticpho.destiny2mod.combat.ShotContext shot,int volleyCount,float volleyDamageMultiplier) {
        if (com.atlanticpho.destiny2mod.entity.MountaintopGrenade.matches(stack) || com.atlanticpho.destiny2mod.perk.RollWorld.explosiveLauncher(stack) || com.atlanticpho.destiny2mod.combat.GrenadeProfile.of(stack)!=null) {
            com.atlanticpho.destiny2mod.entity.MountaintopGrenade.launch(player, stack, shot);
            return;
        }
        if (GunDataAccess.bulletType(stack) == BulletType.PROJECTILE) {
            double range = GunDataAccess.range(stack)
                    *(com.atlanticpho.destiny2mod.perk.SharedPerkEffects.state(shot.weaponSnapshot()).getInt("batch_honed_shot")>=2?1.25:1);
            float bulletSpeed = GunDataAccess.bulletSpeed(stack)*com.atlanticpho.destiny2mod.perk.RollEffects.projectileSpeed(stack);
            int lifeTicks = (int) (range / Math.max(0.1, bulletSpeed)) + 40;
            float baseDamage = GunDataAccess.baseDamage(stack);
            // The native hip cone is already sampled once on the parent shot.
            boolean sourceCone=shot.projectile().hasDispersion();
            float bulletSpread=sourceCone?0:getInaccuracy(player,stack)*.5f;
            boolean aiming = com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(player)
                .getSynAimingProgress() > 0.5f;
            // 弹丸数（霰弹 bullet_amount）+ 距离衰减参数（每颗弹丸共用同一套 damage_adjust）
            int pelletCount = 1;
            boolean chargeGuidance=false;
            ResourceLocation ammoId = null;
            java.util.LinkedList<com.atlanticpho.destiny2mod.resource.pojo.data.gun.ExtraDamage.DistanceDamagePair> damageAdjust = null;
            float spinupRatio = 0f;
            IGun iGun = IGun.getIGunOrNull(stack);
            if (iGun != null) {
                var indexOpt = TimelessAPI.getCommonGunIndex(iGun.getGunId(stack));
                if (indexOpt.isPresent()) {
                    var gd = indexOpt.get().getGunData();
                    pelletCount = Math.max(1, gd.getBulletData().getBulletAmount());
                    chargeGuidance=gd.getSourceInventoryHash()==417164956L;
                    ammoId = gd.getAmmoId();
                    var extra = gd.getBulletData().getExtraDamage();
                    if (extra != null && extra.getDamageAdjust() != null) {
                        damageAdjust = extra.getDamageAdjust();
                        spinupRatio = com.atlanticpho.destiny2mod.combat.SourceSpinUpRuntime.fraction(player,stack);
                    }
                }
            }
            var bow=com.atlanticpho.destiny2mod.combat.SourceBowProfile.of(stack);
            if(bow!=null)pelletCount=Math.max(pelletCount,com.atlanticpho.destiny2mod.combat.SourceBowCombat.arrows(stack,aiming));
            var bowTargets=com.atlanticpho.destiny2mod.combat.SourceBowCombat.targets(player,stack,bow,aiming,(double)bulletSpeed*lifeTicks);
            // 总伤均分到弹丸（TACZ applyShotgunDamageSpread 语义：damageModifier = 1/bulletCount，总伤 = 配置 damage）
            float pelletDamage = baseDamage * (volleyCount>1?volleyDamageMultiplier:GunDataAccess.perkDamageMultiplier(stack, player)) / (pelletCount * volleyCount);
            net.minecraft.server.level.ServerLevel server = (net.minecraft.server.level.ServerLevel) player.level();
            // 霰弹散布：均匀圆盘分布（angle 均匀采样 0..2π，radius = spreadRad·√rand → 面积均匀）。
            // 方向在角度空间构造（yaw/pitch 加偏移后 calculateViewVector）：
            // look.yRot().xRot() 的旋转序对东西朝向失效（视线沿 ±X 时绕 X 旋转与向量平行 → pitch 散布丢失成横线）。
            // Multi-pellet spread is independent of the barrel-axis error.
            float spreadDegrees=pelletCount<=1||bow!=null?0:sourceCone
                    ? GunDataAccess.gunData(stack).orElseThrow().getInaccuracy()
                        .getOrDefault(com.atlanticpho.destiny2mod.resource.pojo.data.gun.InaccuracyType.getInaccuracyType(player),0f)
                        * com.atlanticpho.destiny2mod.perk.SharedPerkEffects.accuracy(player,stack)
                    : bulletSpread*2;
            Vec3 muzzle = com.atlanticpho.destiny2mod.combat.ProjectileMuzzle.origin(player,stack);
            var geometry=com.atlanticpho.destiny2mod.combat.WeaponShotGeometry.query(player);
            var muzzleClearance=com.atlanticpho.destiny2mod.combat.WeaponShotGeometry.trace(geometry,player.getEyePosition(),muzzle);
            float yawBase = player.getYRot();
            float pitchBase = player.getXRot();
            for (int i = 0; i < pelletCount; i++) {
                DestinyBullet bullet = new DestinyBullet(
                    player.level(), player, pelletDamage, bulletSpeed, GunDataAccess.bulletGravity(stack),
                    lifeTicks, pelletCount > 1 ? 0 : bulletSpread);
                if(bow!=null) {
                    bullet.markBowArrow();
                    Vec3 direction=com.atlanticpho.destiny2mod.combat.SourceBowCombat.direction(shot.projectile().direct(player.getLookAngle()),i,pelletCount,bow,aiming);
                    if(!bowTargets.isEmpty()) {
                        var target=bowTargets.get(i%bowTargets.size());
                        direction=target.getBoundingBox().getCenter().subtract(muzzle).normalize();
                        bullet.setHomingTarget(target,bow.turnDegrees,bow.trackingRange);
                    }
                    bullet.setDeltaMovement(direction.scale(bulletSpeed));
                } else if (pelletCount > 1) {
                    var rand = player.getRandom();
                    double angle = rand.nextDouble() * Math.PI * 2;
                    double radius = Math.toRadians(spreadDegrees) * Math.sqrt(rand.nextDouble());
                    Vec3 dir = player.calculateViewVector(
                        pitchBase + (float) Math.toDegrees(Math.sin(angle) * radius),
                        yawBase + (float) Math.toDegrees(Math.cos(angle) * radius));
                    bullet.setDeltaMovement(shot.projectile().direct(dir.normalize()).scale(bulletSpeed));
                }else if(sourceCone){
                    bullet.setDeltaMovement(shot.projectile().direct(bullet.getDeltaMovement()));
                }
                if(volleyCount>1){
                    var pattern=GunDataAccess.gunData(stack).orElseThrow().getTimedVolley();
                    float yaw=pattern.yaw(shot.projectile().launched());
                    if(yaw!=0)bullet.setDeltaMovement(bullet.getDeltaMovement().yRot((float)Math.toRadians(-yaw)));
                }
                double launchSpeed=bullet.getDeltaMovement().length();
                Vec3 shotDirection = com.atlanticpho.destiny2mod.combat.WeaponShotGeometry.direction(
                    geometry,muzzle,bullet.getDeltaMovement().normalize(),range);
                bullet.setPos(muzzle);
                bullet.setDeltaMovement(shotDirection.scale(launchSpeed));
                bullet.setYRot((float)Math.toDegrees(Math.atan2(shotDirection.x,shotDirection.z)));
                bullet.setXRot((float)Math.toDegrees(Math.atan2(shotDirection.y,shotDirection.horizontalDistance())));
                bullet.yRotO=bullet.getYRot();bullet.xRotO=bullet.getXRot();
                if(chargeGuidance)com.atlanticpho.destiny2mod.perk.RollWorld.guideCharge(player,bullet,shotDirection);
                bullet.setAmmoId(ammoId);
                bullet.setShotContext(pelletCount>1||volleyCount>1?shot.nextProjectile():shot);
                bullet.setFalloff(muzzle, GunDataAccess.exportedBaseDamage(stack), spinupRatio, aiming, damageAdjust);
                player.level().addFreshEntity(bullet);
                bullet.resolveMuzzleObstruction(muzzleClearance);
                if(bullet.isRemoved()||bullet.sendsFlightSegments()||bullet.getDeltaMovement().lengthSqr()<1e-8)continue;
                // 曳光广播（客户端本地模拟，子弹实体同 tick 消亡时客户端同步不可靠）
                Vec3 dir = bullet.getDeltaMovement().normalize();
                com.atlanticpho.destiny2mod.network.NetworkHandler.sendToPlayersNear(
                    server, bullet.position(),
                    new com.atlanticpho.destiny2mod.network.ServerMessageTracer(bullet.position(), dir, (float)launchSpeed,
                        com.atlanticpho.destiny2mod.ability.BarricadeEntity.tracerRange(server,bullet.position(),dir,range),
                        player.getId(), ((IGun)stack.getItem()).getGunId(stack)));
            }
        } else {
            fireHitscan(player, stack, shot);
        }
    }

    /** Hitscan：射线检测，命中实体应用伤害（倍率由 EnemyLightHandler 的 LivingIncomingDamageEvent 处理）。 */
    private static void fireHitscan(ServerPlayer player, ItemStack stack, com.atlanticpho.destiny2mod.combat.ShotContext shot) {
        Level level = player.level();
        Vec3 eye = player.getEyePosition();
        Vec3 look = Vec3.directionFromRotation(player.getXRot(),player.getYRot());

        // 散布（TACZ inaccuracy 机制）：inaccuracy 度数转弧度，高斯扰动弹道
        // 同霰弹：在角度空间构造方向（look.yRot().xRot() 对东西朝向会让 pitch 扰动失效）
        look=shot.projectile().direct(look);
        float inaccuracy = shot.projectile().hasDispersion()?0:getInaccuracy(player, stack);
        if (inaccuracy > 0) {
            double spread = Math.toRadians(inaccuracy);
            double yawSpread = level.random.nextGaussian() * spread;
            double pitchSpread = level.random.nextGaussian() * spread;
            look = player.calculateViewVector(
                player.getXRot() + (float) Math.toDegrees(pitchSpread),
                player.getYRot() + (float) Math.toDegrees(yawSpread));
        }

        Vec3 muzzle=com.atlanticpho.destiny2mod.combat.ProjectileMuzzle.origin(player,stack);
        var geometry=com.atlanticpho.destiny2mod.combat.WeaponShotGeometry.query(player);
        double range=GunDataAccess.range(stack);
        Vec3 direction=com.atlanticpho.destiny2mod.combat.WeaponShotGeometry.direction(geometry,muzzle,look,range);
        var clearance=com.atlanticpho.destiny2mod.combat.WeaponShotGeometry.trace(geometry,eye,muzzle);
        var result=clearance.getType()!=HitResult.Type.MISS?clearance:
            com.atlanticpho.destiny2mod.combat.WeaponShotGeometry.trace(geometry,muzzle,muzzle.add(direction.scale(range)));
        Vec3 rayEnd=result.getLocation();
        var barrierHit=result instanceof net.minecraft.world.phys.EntityHitResult e
            &&e.getEntity() instanceof com.atlanticpho.destiny2mod.ability.BarricadeEntity?e:null;
        BlockHitResult blockHit=result instanceof BlockHitResult b?b:null;
        Entity hit=result instanceof net.minecraft.world.phys.EntityHitResult e&&barrierHit==null?e.getEntity():null;
        Vec3 hitPoint=hit==null?null:result.getLocation();
        double best=muzzle.distanceToSqr(rayEnd);
        net.minecraft.server.level.ServerLevel server=(net.minecraft.server.level.ServerLevel)level;
        // A blocked barrel is clipped to the obstruction; no shot starts beyond cover.
        eye=clearance.getType()==HitResult.Type.MISS?muzzle:player.getEyePosition();
        Vec3 visibleEnd=hitPoint!=null?hitPoint:rayEnd;
        com.atlanticpho.destiny2mod.perk.RollWorld.loot(player,shot,eye,visibleEnd);
        com.atlanticpho.destiny2mod.network.NetworkHandler.sendToPlayersNear(server,eye,
            new com.atlanticpho.destiny2mod.network.ServerMessageTracer(eye,visibleEnd.subtract(eye).normalize(),0f,eye.distanceTo(visibleEnd),
                player.getId(), ((IGun)stack.getItem()).getGunId(stack)));
        // Fire the selected impact group only at a real, server-clipped
        // contact. The range endpoint of an unobstructed beam is not a hit.
        if(result.getType()!=HitResult.Type.MISS){
            var data=GunDataAccess.gunData(stack).orElse(null);
            if(data!=null&&data.getBulletData()!=null&&data.getBulletData().usesSourceSurfaceImpact()){
                var at=visibleEnd.subtract(direction.scale(.025));
                com.atlanticpho.destiny2mod.network.NetworkHandler.sendToPlayersNear(server,at,
                    new com.atlanticpho.destiny2mod.network.ServerPelletImpact(((IGun)stack.getItem()).getGunId(stack),at,0,level.random.nextInt(8)));
            }
        }
        if(hit==null&&barrierHit==null&&blockHit!=null&&blockHit.getType()!=HitResult.Type.MISS) {
            var point=blockHit.getLocation().add(Vec3.atLowerCornerOf(blockHit.getDirection().getNormal()).scale(.05));
            double blockDistance=Math.sqrt(best);float blockDamage=finalDamage(player,stack,blockDistance);
            com.atlanticpho.destiny2mod.perk.PerkBallistics.impact(player,shot,point,blockDamage,null);
            com.atlanticpho.destiny2mod.perk.PerkBallistics.continuation(player,shot,point,direction,GunDataAccess.range(stack)-blockDistance,blockDamage,null,blockHit);
            com.atlanticpho.destiny2mod.network.NetworkHandler.sendToPlayersNear(server,blockHit.getLocation(),
                new com.atlanticpho.destiny2mod.network.ServerMessageBulletHole(blockHit.getLocation(),Vec3.atLowerCornerOf(blockHit.getDirection().getNormal())));
            if (com.atlanticpho.destiny2mod.combat.SunshotCombat.isSunshot(shot))
                com.atlanticpho.destiny2mod.combat.SunshotCombat.blockImpact(player, shot,
                    blockHit.getLocation().add(Vec3.atLowerCornerOf(blockHit.getDirection().getNormal()).scale(.05)));
        }
        if (hit instanceof LivingEntity living) {
            DamageSource source = player.damageSources().playerAttack(player);
            double dist = Math.sqrt(best);
            if(result instanceof com.atlanticpho.destiny2mod.combat.WeaponShotGeometry.FieldHit field){
                field.absorb(player,finalDamage(player,stack,dist));
                return;
            }
            // W4.2 爆头判定：命中点高于目标躯干中心（AABB 顶 30% 视为头部）
            var walkerHit=living instanceof com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity walker
                ?com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatHits.trace(walker,eye,rayEnd).orElse(null):null;
            boolean precision = com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatHits.precision(living,hitPoint,walkerHit)||shot.assistedPrecision(living,hitPoint);
            // 爆头伤害：gunData head_shot_multiplier（无则 1.0）
            float hitDamage=finalDamage(player,stack,dist);
            float impactDamage = com.atlanticpho.destiny2mod.perk.PerkBallistics.direct(shot,living,hitDamage,precision);
            if (com.atlanticpho.destiny2mod.combat.SunshotCombat.isSunshot(shot)) {
                com.atlanticpho.destiny2mod.combat.SunshotCombat.impact(player,shot,living,hitPoint,impactDamage,precision,walkerHit);
                return;
            }
            if (com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatHits.hurt(living,shot.damageSource(source, precision), impactDamage,walkerHit)) {
                com.atlanticpho.destiny2mod.perk.WeaponPerkEvents.onImpact(player,shot,living,precision,walkerHit!=null?walkerHit.zone().ordinal():
                    (hitPoint.y>=living.getBoundingBox().minY+living.getBbHeight()*.7?-2:-1),com.atlanticpho.destiny2mod.combat.ShotContext.Impact.DIRECT);
                com.atlanticpho.destiny2mod.perk.PerkBallistics.impact(player,shot,hitPoint,hitDamage,living);
                com.atlanticpho.destiny2mod.perk.PerkBallistics.continuation(player,shot,hitPoint,direction,GunDataAccess.range(stack)-dist,hitDamage,living,null);
            }
        } else if(hit instanceof com.atlanticpho.destiny2mod.entity.DivinityCageEntity cage) {
            cage.hurt(shot.damageSource(player.damageSources().playerAttack(player),false),finalDamage(player,stack,Math.sqrt(best)));
        } else if(hit instanceof com.atlanticpho.destiny2mod.entity.StasisCrystalEntity crystal) {
            crystal.hurt(shot.damageSource(player.damageSources().playerAttack(player),false),finalDamage(player,stack,Math.sqrt(best)));
        } else if(barrierHit!=null) {
            barrierHit.getEntity().hurt(shot.damageSource(player.damageSources().playerAttack(player),false),finalDamage(player,stack,eye.distanceTo(rayEnd)));
        }
    }

    /**
     * 最终伤害：perk 倍率 × 距离衰减（gunData damage_adjust 分段线性）。
     * Business Time：连射加速期间衰减距离按 spinup 进度提升最多 25%（射程渐升）；
     * 开镜（ADS）衰减距离 ×1.2（腰射 25/55 → 开镜 30/60，规格换算）。
     */
    private static float finalDamage(net.minecraft.server.level.ServerPlayer player, ItemStack stack, double dist) {
        float perkMult = GunDataAccess.perkDamageMultiplier(stack, player);
        var gun=IGun.getIGunOrNull(stack);
        var indexOpt = TimelessAPI.getCommonGunIndex(gun==null?null:gun.getGunId(stack));
        if (indexOpt.isEmpty()) {
            return GunDataAccess.baseDamage(stack) * perkMult;
        }
        var d = indexOpt.get().getGunData();
        var adjust = d.getBulletData().getExtraDamage() != null
            ? d.getBulletData().getExtraDamage().getDamageAdjust() : null;
        if (adjust == null || adjust.isEmpty()) {
            return GunDataAccess.baseDamage(stack) * perkMult;
        }
        // Business Time 射程渐升：衰减距离 ×(1 + 0.25 × spinup 进度)
        double rangeMult = 1.0;
        double spinupRatio = com.atlanticpho.destiny2mod.combat.SourceSpinUpRuntime.fraction(player,stack);
        if (com.atlanticpho.destiny2mod.perk.SharedPerkEffects.has(stack,"business_time",1853177948L)) rangeMult += 0.20 * spinupRatio;
        // 开镜：衰减更远（规格腰射 25/55、开镜 30/60 → 30/25 = 1.2）
        boolean aiming = com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(player)
            .getSynAimingProgress() > 0.5f;
        if (aiming) {
            rangeMult *= 1.2;
        }
        double effDist = GunDataAccess.falloffDistance(stack, dist / rangeMult);
        // damage_adjust 分段线性插值（绝对伤害值），换算为相对基础伤害的比例
        float baseDamage = GunDataAccess.exportedBaseDamage(stack);
        double prevD = 0;
        double prevV = baseDamage;
        double value = adjust.getLast().getDamage();
        for (var pair : adjust) {
            if (effDist <= pair.getDistance()) {
                double t = pair.getDistance() > prevD ? (effDist - prevD) / (pair.getDistance() - prevD) : 1.0;
                value = prevV + (pair.getDamage() - prevV) * t;
                break;
            }
            prevD = pair.getDistance();
            prevV = pair.getDamage();
        }
        float falloffRatio = baseDamage > 0 ? (float) (value / baseDamage) : 1f;
        return GunDataAccess.baseDamage(stack) * perkMult * falloffRatio;
    }


    public static Item ammoItemFor(AmmoType type) {
        return switch (type) {
            case PRIMARY -> ModRegistry.WHITE_AMMO.get();
            case SPECIAL -> ModRegistry.GREEN_AMMO.get();
            case HEAVY -> ModRegistry.HEAVY_AMMO.get();
        };
    }

    public static String ammoName(AmmoType type) {
        return switch (type) {
            case PRIMARY -> "白色弹药";
            case SPECIAL -> "绿色弹药";
            case HEAVY -> "紫色弹药";
        };
    }

    /** 随机一种有 gunData 的枪械物品（掉落用；一把枪 = 一个物品 = 一份 gunData）。 */
    public static java.util.List<java.util.function.Supplier<Item>> randomDropPool() {
        return java.util.List.of(()->ModRegistry.GENERATED_GUNS.get("weapon_1345867570").value(), ModRegistry.MINDBENDERS_GUN,
            ()->ModRegistry.GENERATED_GUNS.get("weapon_2907129557").value());
    }
    public static java.util.function.Supplier<Item> randomGunItem() {
        var guns = randomDropPool();
        return guns.get(LightConfig.random().nextInt(guns.size()));
    }
}
