package com.atlanticpho.destiny2mod.command;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.Rarity;
import com.atlanticpho.destiny2mod.equipment.EquipmentGenerator;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.item.SlotType;
import com.atlanticpho.destiny2mod.light.LightConfig;
import com.atlanticpho.destiny2mod.light.LightLevelCalculator;
import com.atlanticpho.destiny2mod.light.LootLightGenerator;
import com.atlanticpho.destiny2mod.light.PlayerLightData;
import com.atlanticpho.destiny2mod.network.SyncLightDataPacket;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** 调试命令 /d2：light 显示计算、cap 调整上限、loot 模拟掉落光等、give/gen 生成装备。 */
@EventBusSubscriber(modid = Destiny2Mod.MODID)
public final class ModCommands {

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> d2 = Commands.literal("d2");

        d2.then(com.atlanticpho.destiny2mod.armor.ArmorCommands.classTree())
                .then(com.atlanticpho.destiny2mod.armor.ArmorCommands.tree());
        d2.then(Commands.literal("workshop").then(Commands.literal("kit").requires(source -> source.hasPermission(2)).executes(ctx -> {
            var player = ctx.getSource().getPlayerOrException();
            com.atlanticpho.destiny2mod.workshop.Workshop.credit(player, 20000);
            for (var item : ModRegistry.WORKSHOP_ITEMS.values()) com.atlanticpho.destiny2mod.workshop.Workshop.give(player, new ItemStack(item.get(), 8));
            com.atlanticpho.destiny2mod.workshop.Workshop.give(player, com.atlanticpho.destiny2mod.workshop.WorkshopLoot.adeptGun(
                LightLevelCalculator.computeLightLevel(player), ResourceLocation.parse("destiny2mod:admin_kit")));
            player.sendSystemMessage(Component.literal("已发放工作台测试物资；持枪 G → 模组 / 催化剂"));
            return 1;
        })));
        d2.then(Commands.literal("light").executes(ctx -> light(ctx.getSource())));

        LiteralArgumentBuilder<CommandSourceStack> cap = Commands.literal("cap");
        cap.then(Commands.literal("set").then(Commands.argument("value", IntegerArgumentType.integer(0))
            .executes(ctx -> capSet(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "value")))));
        cap.then(Commands.literal("unlock").then(Commands.argument("milestone", StringArgumentType.word())
            .executes(ctx -> capUnlock(ctx.getSource(), StringArgumentType.getString(ctx, "milestone")))));
        d2.then(cap);

        LiteralArgumentBuilder<CommandSourceStack> loot = Commands.literal("loot");
        loot.then(Commands.argument("rarity", StringArgumentType.word())
            .executes(ctx -> loot(ctx.getSource(), StringArgumentType.getString(ctx, "rarity"), -1))
            .then(Commands.argument("light", IntegerArgumentType.integer(0))
                .executes(ctx -> loot(ctx.getSource(), StringArgumentType.getString(ctx, "rarity"),
                    IntegerArgumentType.getInteger(ctx, "light")))));
        d2.then(loot);

        LiteralArgumentBuilder<CommandSourceStack> give = Commands.literal("give").requires(source -> source.hasPermission(2));
        give.then(Commands.argument("rarity", StringArgumentType.word())
            .then(Commands.argument("slot", StringArgumentType.word())
                .then(Commands.argument("light", IntegerArgumentType.integer(1))
                    .executes(ctx -> give(ctx.getSource(),
                        StringArgumentType.getString(ctx, "rarity"),
                        StringArgumentType.getString(ctx, "slot"),
                        IntegerArgumentType.getInteger(ctx, "light"))))));
        d2.then(give);

        LiteralArgumentBuilder<CommandSourceStack> gen = Commands.literal("gen").requires(source -> source.hasPermission(2));
        gen.then(Commands.argument("slot", StringArgumentType.word())
            .executes(ctx -> gen(ctx.getSource(), StringArgumentType.getString(ctx, "slot"), null))
            .then(Commands.argument("rarity", StringArgumentType.word())
                .executes(ctx -> gen(ctx.getSource(), StringArgumentType.getString(ctx, "slot"),
                    StringArgumentType.getString(ctx, "rarity")))));
        d2.then(gen);

        // Phase 4: 获取灌注台（测试用）。
        d2.then(Commands.literal("table").requires(source -> source.hasPermission(2)).executes(ctx -> giveTable(ctx.getSource())));

        // 测试用：/d2 gun <type> [perk1] [perk2]，perk 可用 "destiny2mod:rampage" 或简写 "rampage"；"-" 表示不指定。
        d2.then(Commands.literal("gun").requires(source -> source.hasPermission(2)).then(Commands.argument("type", StringArgumentType.word())
            .executes(ctx -> gun(ctx.getSource(), StringArgumentType.getString(ctx, "type"), null, null))
            .then(Commands.argument("perk1", StringArgumentType.word())
                .executes(ctx -> gun(ctx.getSource(), StringArgumentType.getString(ctx, "type"),
                    StringArgumentType.getString(ctx, "perk1"), null))
                .then(Commands.argument("perk2", StringArgumentType.word())
                    .executes(ctx -> gun(ctx.getSource(), StringArgumentType.getString(ctx, "type"),
                        StringArgumentType.getString(ctx, "perk1"),
                        StringArgumentType.getString(ctx, "perk2")))))));

        // 测试用：/d2 perks [type] 列出该枪可 roll 的 trait1/trait2 候选。
        d2.then(Commands.literal("perks").then(Commands.argument("type", StringArgumentType.word())
            .executes(ctx -> perks(ctx.getSource(), StringArgumentType.getString(ctx, "type")))));

        // W5.2 测试：/d2 mw [set <tier> [progress]|add <weight>]，对主手武器操作大师杰作进度。
        LiteralArgumentBuilder<CommandSourceStack> mw = Commands.literal("mw");
        mw.executes(ctx -> mwQuery(ctx.getSource()));
        mw.then(Commands.literal("set").requires(source -> source.hasPermission(2)).then(Commands.argument("tier", IntegerArgumentType.integer(0, 10))
            .executes(ctx -> mwSet(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "tier"), 0))
            .then(Commands.argument("progress", IntegerArgumentType.integer(0))
                .executes(ctx -> mwSet(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "tier"),
                    IntegerArgumentType.getInteger(ctx, "progress"))))));
        mw.then(Commands.literal("add").requires(source -> source.hasPermission(2)).then(Commands.argument("weight", IntegerArgumentType.integer(1))
            .executes(ctx -> mwAdd(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "weight")))));
        mw.then(Commands.literal("stat").requires(source -> source.hasPermission(2)).then(Commands.argument("stat", StringArgumentType.word())
            .executes(ctx -> mwStat(ctx.getSource(), StringArgumentType.getString(ctx, "stat")))));
        d2.then(mw);

        // W-mesh 调试：/d2 mesh debug（诊断模式循环）、/d2 mesh vflip（实时切换 UV 的 V 翻转）。
        LiteralArgumentBuilder<CommandSourceStack> mesh = Commands.literal("mesh");
        mesh.then(Commands.literal("debug").executes(ctx -> meshDebug(ctx.getSource())));
        mesh.then(Commands.literal("vflip").executes(ctx -> meshVFlip(ctx.getSource())));
        mesh.then(Commands.literal("vbo").executes(ctx -> meshVbo(ctx.getSource())));
        mesh.then(Commands.literal("pbr").executes(ctx -> meshPbr(ctx.getSource())));
        d2.then(mesh);

        // D2 染色皮肤：主手持枪设置/清除 GUN_SKIN 数据组件（渲染读组件切 UV）
        d2.then(Commands.literal("skin")
            .then(Commands.argument("skin", StringArgumentType.word())
                .executes(ctx -> {
                    var src = ctx.getSource();
                    var player = src.getPlayerOrException();
                    var stack = player.getMainHandItem();
                    if (com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack) == null) {
                        src.sendFailure(Component.literal("主手未持枪械"));
                        return 0;
                    }
                    String skin = StringArgumentType.getString(ctx, "skin");
                    String weaponId=com.atlanticpho.destiny2mod.combat.ShotContext.ensureWeaponId(stack);
                    if(!com.atlanticpho.destiny2mod.item.WeaponShaderService.applyMainHand(player,weaponId,skin)){
                        src.sendFailure(Component.literal("无效着色器标识或武器已切换"));return 0;
                    }
                    src.sendSuccess(()->Component.literal(skin.equals("factory")||skin.equals("clear")?"已恢复原厂皮肤":"着色器已设置: "+skin),false);
                    return 1;
                })));
        event.getDispatcher().register(d2);
    }

    /** W-mesh 诊断模式切换：用于判断是 UV 破碎还是顶点位置错位。 */
    private static int meshDebug(CommandSourceStack src) {
        int mode = (Destiny2Mod.DEBUG_MESH_MODE + 1) % 3;
        Destiny2Mod.DEBUG_MESH_MODE = mode;
        String desc = switch (mode) {
            case 1 -> "UV 当颜色（R=u, G=v）：平滑红绿渐变=UV 连续正确，突变色块=UV 破碎";
            case 2 -> "局部坐标当颜色（按部件包围盒归一化）：平滑渐变=顶点位置正确，突变色块=顶点错位";
            default -> "关闭（正常渲染）";
        };
        src.sendSuccess(() -> Component.literal("[Destiny2Mod] 网格诊断模式 " + mode + "：" + desc), true);
        return mode;
    }

    /** W-mesh：实时切换 UV 的 V 翻转（无需重载资源，便于直接对比）。 */
    private static int meshVFlip(CommandSourceStack src) {
        boolean on = !Destiny2Mod.INVERT_MESH_V;
        Destiny2Mod.INVERT_MESH_V = on;
        src.sendSuccess(() -> Component.literal("[Destiny2Mod] 网格 UV 的 V 翻转: "
            + (on ? "开（Blockbench→MC 标准方向）" : "关（使用原始 V）")), true);
        return on ? 1 : 0;
    }

    /** W-mesh：切换 PBR 着色器，用于对比法线/粗糙度/金属度是否真正生效。 */
    private static int meshPbr(CommandSourceStack src) {
        if (net.neoforged.fml.loading.FMLEnvironment.dist != net.neoforged.api.distmarker.Dist.CLIENT) {
            src.sendFailure(Component.literal("PBR 调试只能在客户端集成服务器执行"));
            return 0;
        }
        return com.atlanticpho.destiny2mod.client.render.MeshDebugCommands.togglePbr(src);
    }
    /** W-mesh：在 VBO 与顶点消费者两条绘制路径间切换。 */
    private static int meshVbo(CommandSourceStack src) {
        boolean on = !Destiny2Mod.USE_MESH_VBO;
        Destiny2Mod.USE_MESH_VBO = on;
        src.sendSuccess(() -> Component.literal("[Destiny2Mod] 网格绘制路径: "
            + (on ? "VBO（顶点驻留显存，每帧只传骨骼矩阵）" : "顶点消费者（TRIANGLES 批次）")), true);
        return on ? 1 : 0;
    }

    // ===== 大师杰作调试（W5.2） =====

    private static int mwQuery(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        ItemStack gun = p.getMainHandItem();
        com.atlanticpho.destiny2mod.component.WeaponPerkData data =
            gun.get(ModDataComponents.WEAPON_PERK_DATA.get());
        if (data == null) {
            src.sendFailure(Component.literal("主手不是已 perk 化的武器"));
            return 0;
        }
        int max = com.atlanticpho.destiny2mod.perk.MasterworkConfig.maxTier();
        p.sendSystemMessage(Component.literal(String.format(
            "[Destiny2Mod] 大师杰作 ★%d/%d（进度 %s，%d%%，总击杀 %d，聚焦 %s）",
            data.masterworkTier(), max,
            com.atlanticpho.destiny2mod.perk.MasterworkTracker.progressText(data),
            com.atlanticpho.destiny2mod.perk.MasterworkTracker.progressPercent(data),
            data.masterworkKills(), data.masterworkStat().getSerializedName())));
        return data.masterworkTier();
    }

    private static int mwSet(CommandSourceStack src, int tier, int progress) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        ItemStack gun = p.getMainHandItem();
        if (gun.get(ModDataComponents.WEAPON_PERK_DATA.get()) == null) {
            src.sendFailure(Component.literal("主手不是已 perk 化的武器"));
            return 0;
        }
        com.atlanticpho.destiny2mod.perk.MasterworkTracker.setTier(gun, tier, progress);
        return mwQuery(src);
    }

    /** W5.3：切换主手武器的聚焦属性（正式流程在掉落时内定，见 W5.4）。 */
    private static int mwStat(CommandSourceStack src, String statName) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        ItemStack gun = p.getMainHandItem();
        if (gun.get(ModDataComponents.WEAPON_PERK_DATA.get()) == null) {
            src.sendFailure(Component.literal("主手不是已 perk 化的武器"));
            return 0;
        }
        String key = statName.trim().toLowerCase(java.util.Locale.ROOT);
        com.atlanticpho.destiny2mod.component.WeaponPerkData.MasterworkStat stat =
            com.atlanticpho.destiny2mod.component.WeaponPerkData.MasterworkStat.byName(key);
        if (!stat.getSerializedName().equals(key)) {
            StringBuilder all = new StringBuilder();
            for (com.atlanticpho.destiny2mod.component.WeaponPerkData.MasterworkStat s
                : com.atlanticpho.destiny2mod.component.WeaponPerkData.MasterworkStat.values()) {
                all.append(s.getSerializedName()).append(' ');
            }
            src.sendFailure(Component.literal("未知聚焦属性: " + statName + "，可用: " + all));
            return 0;
        }
        com.atlanticpho.destiny2mod.perk.MasterworkTracker.setStat(gun, stat);
        return mwQuery(src);
    }

    private static int mwAdd(CommandSourceStack src, int weight) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        ItemStack gun = p.getMainHandItem();
        com.atlanticpho.destiny2mod.perk.MasterworkTracker.Result r =
            com.atlanticpho.destiny2mod.perk.MasterworkTracker.addProgress(gun, weight);
        if (r == null) {
            src.sendFailure(Component.literal("主手不是已 perk 化的武器"));
            return 0;
        }
        return mwQuery(src);
    }

    /** 枪械预设：物品 / gunId / 稀有度。 */
    private record GunPreset(Item item, ResourceLocation gunId, Rarity rarity) {
    }

    /** 解析 /d2 gun 的枪械类型参数。 */
    private static GunPreset resolveGun(String type) {
        return switch (type == null ? "" : type.toLowerCase()) {
            case "mindbenders", "mindbendersambition", "mb" -> new GunPreset(
                ModRegistry.MINDBENDERS_GUN.get(),
                ResourceLocation.fromNamespaceAndPath("destiny2_gunpack", "mindbendersambition"),
                Rarity.LEGENDARY);
            default -> new GunPreset(
                ModRegistry.GENERATED_GUNS.get("weapon_1345867570").value(), GunItem.DEFAULT_GUN_ID, Rarity.EXOTIC);
        };
    }

    private static int perks(CommandSourceStack src, String type) {
        GunPreset preset = resolveGun(type);
        java.util.List<ResourceLocation> t1 =
            com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry.traitCandidates(preset.gunId(), 1);
        java.util.List<ResourceLocation> t2 =
            com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry.traitCandidates(preset.gunId(), 2);
        String msg = String.format("[Destiny2Mod] %s 可用 perk — perk1: %s | perk2: %s",
            preset.gunId().getPath(), joinIds(t1), joinIds(t2));
        src.sendSuccess(() -> Component.literal(msg), false);
        return t1.size() + t2.size();
    }

    private static String joinIds(java.util.List<ResourceLocation> ids) {
        if (ids == null || ids.isEmpty()) {
            return "-";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ids.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(ids.get(i).getPath());
        }
        return sb.toString();
    }

    private static int gun(CommandSourceStack src, String type, String perk1Arg, String perk2Arg)
        throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        GunPreset preset = resolveGun(type);
        Item gunItem = preset.item();
        ResourceLocation gunId = preset.gunId();
        Rarity fixedRarity = preset.rarity();

        // 解析 perk：简写补命名空间，未指定/非法时用 null（回退池内第一顺位）
        ResourceLocation perk1 = com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry.resolvePerkId(perk1Arg);
        ResourceLocation perk2 = com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry.resolvePerkId(perk2Arg);
        if (perk1 != null && com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry.getPerk(perk1.getPath()) == null) {
            src.sendFailure(Component.literal("未知 perk（已忽略）: " + perk1));
            perk1 = null;
        }
        if (perk2 != null && com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry.getPerk(perk2.getPath()) == null) {
            src.sendFailure(Component.literal("未知 perk（已忽略）: " + perk2));
            perk2 = null;
        }

        ItemStack stack = new ItemStack(gunItem);
        stack.set(ModDataComponents.RARITY.get(), fixedRarity);
        // 物品名称着色（MC 1.21 DataComponents.RARITY 驱动）
        stack.set(net.minecraft.core.component.DataComponents.RARITY,
            gunItem instanceof GunItem gi ? gi.toMcRarity() : net.minecraft.world.item.Rarity.COMMON);
        // GUN_AMMO 组件缺失时 getCurrentAmmoCount 会回退为满弹，无需在此预填
        stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),
            com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry.withTraits(gunId, perk1, perk2));
        stack.set(ModDataComponents.TIER.get(), 5);
        com.atlanticpho.destiny2mod.item.AmmoEconomy.addReserve(stack,com.atlanticpho.destiny2mod.item.AmmoEconomy.cap(stack));
        if (!p.getInventory().add(stack)) p.drop(stack, false);

        java.util.List<String> parts = new java.util.ArrayList<>();
        com.atlanticpho.destiny2mod.component.WeaponPerkData data =
            stack.get(ModDataComponents.WEAPON_PERK_DATA.get());
        if (data != null) {
            if (data.selectedTrait1() != null) parts.add("perk1=" + data.selectedTrait1().getPath());
            if (data.selectedTrait2() != null) parts.add("perk2=" + data.selectedTrait2().getPath());
            if (data.archetype() != null) parts.add("框架=" + data.archetype().getPath());
            if (data.barrel() != null) parts.add("弹膛=" + data.barrel().getPath());
            if (data.magazine() != null) parts.add("弹匣=" + data.magazine().getPath());
            if (data.selectedOrigin() != null) parts.add("起源=" + data.selectedOrigin().getPath());
        }
        String perkDesc = parts.isEmpty() ? "无" : String.join(", ", parts);
        p.sendSystemMessage(Component.literal(String.format(
            "[Destiny2Mod] 已获得 %s（弹匣=%d，稀有度=%s）%s",
            gunId.getPath(), GunDataAccess.magazineSize(stack), fixedRarity.getSerializedName(), perkDesc)));
        return 1;
    }

    private static int giveTable(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        ItemStack stack = new ItemStack(ModRegistry.INFUSION_TABLE_ITEM.get());
        if (!p.getInventory().add(stack)) p.drop(stack, false);
        p.sendSystemMessage(Component.literal("[Destiny2Mod] 已获得灌注台，右键放置后可打开灌注界面"));
        return 1;
    }

    private static int light(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        LightLevelCalculator.LightResult r = LightLevelCalculator.compute(p);
        p.sendSystemMessage(Component.literal("[Destiny2Mod] 光等计算: " + r));
        return r.finalLight();
    }

    private static int capSet(CommandSourceStack src, int value) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        if (!src.hasPermission(2)) {
            src.sendFailure(Component.literal("需要管理员权限"));
            return 0;
        }
        PlayerLightData.setCap(p, value);
        PacketDistributor.sendToPlayer(p, new SyncLightDataPacket(LightLevelCalculator.computeLightLevel(p), value));
        p.sendSystemMessage(Component.literal("[Destiny2Mod] 光等上限已设为 " + value));
        return value;
    }

    private static int capUnlock(CommandSourceStack src, String milestone) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        if (!src.hasPermission(2)) {
            src.sendFailure(Component.literal("需要管理员权限"));
            return 0;
        }
        int cap = LightConfig.milestoneCap(milestone);
        int result = Math.max(PlayerLightData.getCap(p), cap);
        PlayerLightData.setCap(p, result);
        PacketDistributor.sendToPlayer(p, new SyncLightDataPacket(LightLevelCalculator.computeLightLevel(p), result));
        p.sendSystemMessage(Component.literal("[Destiny2Mod] 光等上限解锁为 " + result + " (里程碑: " + milestone + ")"));
        return result;
    }

    private static int loot(CommandSourceStack src, String rarityName, int lightOverride) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        Rarity rarity = parseRarity(rarityName);
        if (rarity == null) {
            src.sendFailure(Component.literal("未知稀有度: " + rarityName));
            return 0;
        }
        int playerLight = lightOverride >= 0 ? lightOverride : LightLevelCalculator.computeLightLevel(p);
        int cap = PlayerLightData.getCap(p);
        int drop = LootLightGenerator.generate(playerLight, rarity, cap);
        p.sendSystemMessage(Component.literal(String.format(
            "[Destiny2Mod] 掉落光等: 玩家光等=%d, 稀有度=%s, 上限=%d -> 掉落光等=%d",
            playerLight, rarity.getSerializedName(), cap, drop)));
        return drop;
    }

    private static int give(CommandSourceStack src, String rarityName, String slotName, int light) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        Rarity rarity = parseRarity(rarityName);
        SlotType slot = parseSlot(slotName);
        if (rarity == null) { src.sendFailure(Component.literal("未知稀有度: " + rarityName)); return 0; }
        if (slot == null) { src.sendFailure(Component.literal("未知槽位: " + slotName)); return 0; }
        ItemStack stack = EquipmentGenerator.generateFixedLight(rarity, slot, light, p.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_CLASS.get()));
        if(stack.isEmpty()){src.sendFailure(Component.literal("该槽位／稀有度暂无正式装备；靴子请使用原版或其他 MOD 的物品。"));return 0;}
        Component message = Component.literal("[Destiny2Mod] 已生成 ").append(stack.getHoverName())
            .append(" (光等=" + stack.getOrDefault(ModDataComponents.LIGHT_LEVEL.get(), 0) + ")");
        if (!p.getInventory().add(stack)) p.drop(stack, false);
        p.sendSystemMessage(message);
        return 1;
    }

    private static int gen(CommandSourceStack src, String slotName, String rarityName) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        SlotType slot = parseSlot(slotName);
        if (slot == null) { src.sendFailure(Component.literal("未知槽位: " + slotName)); return 0; }
        Rarity rarity = rarityName == null ? null : parseRarity(rarityName);
        if (rarityName != null && rarity == null) { src.sendFailure(Component.literal("未知稀有度: " + rarityName)); return 0; }
        ItemStack stack = (rarity != null)
            ? EquipmentGenerator.generate(rarity, slot, LightLevelCalculator.computeLightLevel(p), PlayerLightData.getCap(p), p.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_CLASS.get()))
            : EquipmentGenerator.generateRandomRarity(p, slot);
        if(stack.isEmpty()){src.sendFailure(Component.literal("该槽位／稀有度暂无正式装备。"));return 0;}
        Component message = Component.literal("[Destiny2Mod] 已生成掉落 ").append(stack.getHoverName())
            .append(" (光等=" + stack.getOrDefault(ModDataComponents.LIGHT_LEVEL.get(), 0) + ")");
        if (!p.getInventory().add(stack)) p.drop(stack, false);
        p.sendSystemMessage(message);
        return 1;
    }

    private static Rarity parseRarity(String s) {
        String lower = s.toLowerCase();
        for (Rarity r : Rarity.values()) {
            if (r.getSerializedName().equals(lower)) return r;
        }
        return null;
    }

    private static SlotType parseSlot(String s) {
        return switch (s.toLowerCase()) {
            case "helmet", "head" -> SlotType.HELMET;
            case "chestplate", "chest" -> SlotType.CHESTPLATE;
            case "leggings", "legs" -> SlotType.LEGGINGS;
            case "boots", "feet" -> SlotType.BOOTS;
            case "gauntlet", "gauntlets", "hands" -> SlotType.GAUNTLETS;
            case "class", "classitem" -> SlotType.CLASS_ITEM;
            case "weapon", "gun" -> SlotType.WEAPON;
            default -> null;
        };
    }
}
