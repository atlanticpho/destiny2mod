package com.atlanticpho.destiny2mod.client.tooltip;

import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.component.AmmoType;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.Rarity;
import com.atlanticpho.destiny2mod.component.WeaponPerkData;
import com.atlanticpho.destiny2mod.inventory.tooltip.GunTooltip;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry;
import com.atlanticpho.destiny2mod.resource.index.CommonGunIndex;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunRecoil;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunRecoilKeyFrame;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

/**
 * D2 风格枪械详情卡（重写自 TACZ ClientGunTooltip）。
 * - 稀有度背景色 + 物品名 + 星级（名下方横排）；
 * - 概要：光等 / 弹药类型；
 * - 6 项统计：射程(腰射基础格)、稳定性(摆动幅度°)、操控性(开镜 ms)、
 *   填充速度(换弹 ms)、RPM(基础射速)、弹匣容量；
 * - Archetype 行（有才显示）+ Perk 槽 + 大师杰作 + 异域催化（预留）。
 */
public class ClientGunTooltip implements ClientTooltipComponent {
    private static final int ROW_H = 10;
    /** W5.3：满阶（十阶）大师杰作金边色（toolip 边框 / 物品栏图标描边共用）。 */
    public static final int MASTERWORK_GOLD = 0xFFFFD700;

    private final ItemStack gun;
    private final IGun iGun;
    private final CommonGunIndex gunIndex;
    private final GunData gunData;
    private final Rarity rarity;
    private final int tier;
    private final int light;
    private final String ammoName;
    /** W5.3：大师杰作阶数（0=未宗师化，10=满阶金边）。 */


    private final List<Component> rows = new ArrayList<>();
    private final List<Integer> rowColors = new ArrayList<>();
    /** 头部行数（物品名 + 星级），用稀有度底色渲染。 */
    private int headerRows = 0;
    private int maxWidth;

    public ClientGunTooltip(GunTooltip tooltip) {
        this.gun = tooltip.getGun();
        this.iGun = tooltip.getIGun();
        this.gunIndex = tooltip.getGunIndex();
        this.gunData = this.gunIndex.getGunData();
        Rarity r = this.gun.get(ModDataComponents.RARITY.get());
        this.rarity = r == null ? Rarity.COMMON : r;
        Integer tierVal = this.gun.get(ModDataComponents.TIER.get());
        this.tier = tierVal == null ? 1 : Math.max(1, tierVal);
        Integer lightVal = this.gun.get(ModDataComponents.LIGHT_LEVEL.get());
        this.light = lightVal == null ? 0 : lightVal;
        this.ammoName = ammoNameFor(GunDataAccess.ammoType(this.gun));

        this.buildRows();
    }

    private void buildRows() {
        Font font = Minecraft.getInstance().font;

        // 头部区（不透明稀有度底色）：物品名（白）+ 星级（Tier 色）
        // 物品名由本组件绘制（GatherComponents 已移除原版第一行，避免重复）
        addRow(this.gun.getHoverName(), 0xFFFFFF);
        int starColor = starColorFor(this.tier);
        addRow(Component.literal("★".repeat(this.tier) + "  T" + this.tier), starColor);
        this.headerRows = 2;

        // 概要：光等 / 弹药类型
        addRow(Component.literal("光等 " + this.light + "  │  " + this.ammoName+"  │  "+GunDataAccess.element(this.gun).label), 0xAAAAAA);

        // 分隔线
        addRow(Component.literal("─".repeat(22)), 0x555555);

        boolean sword=this.gun.getItem() instanceof com.atlanticpho.destiny2mod.item.SourceSwordItem;
        if(sword) {
            addRow(Component.literal(statsLine("伤害",String.format(java.util.Locale.ROOT,"%.1f",com.atlanticpho.destiny2mod.item.SourceSwordItem.damageFor(gun)))),0xFFFFFF);
            addRow(Component.literal(statsLine("格挡减伤",String.format(java.util.Locale.ROOT,"%.1f%%",com.atlanticpho.destiny2mod.item.SourceSwordItem.blockFor(gun)*100))),0xFFFFFF);
            addRow(Component.literal(statsLine("能量恢复",String.format(java.util.Locale.ROOT,"%.2f/s",com.atlanticpho.destiny2mod.item.SourceSwordItem.rechargeFor(gun)))),0xFFFFFF);
            addRow(Component.literal(statsLine("格挡消耗",String.format(java.util.Locale.ROOT,"%.2f/s",com.atlanticpho.destiny2mod.item.SourceSwordItem.decayFor(gun)))),0xFFFFFF);
            addRow(Component.literal(statsLine("弹药容量",String.valueOf(com.atlanticpho.destiny2mod.item.AmmoEconomy.cap(gun)))),0xFFFFFF);
            addRow(Component.literal("左键轻击 · 右键格挡 · 近战键重击"),0xAAAAAA);
        } else {
        // 6 项统计
        addRow(Component.literal(statsLine("射程", rangeText())), 0xFFFFFF);
        addRow(Component.literal(statsLine("稳定性", stabilityText())), 0xFFFFFF);
        addRow(Component.literal(statsLine("操控性", aimTimeText())), 0xFFFFFF);
        var heat=com.atlanticpho.destiny2mod.combat.HeatWeapons.profile(this.gun);
        if(heat==null)addRow(Component.literal(statsLine("填充速度", reloadText())), 0xFFFFFF);
        else {
            addRow(Component.literal(statsLine("热量生成",String.format(java.util.Locale.ROOT,"%.1f%%/发",heat.heatPerShot*100))),0xFFFFFF);
            addRow(Component.literal(statsLine("冷却效率",String.format(java.util.Locale.ROOT,"%.1f%%/秒",heat.passivePerTick*2000))),0xFFFFFF);
            addRow(Component.literal(statsLine("散热速度",String.format(java.util.Locale.ROOT,"%.1f%%/秒",heat.ventPerTick*2000))),0xFFFFFF);
        }
        addRow(Component.literal(statsLine("RPM", rpmText())), 0xFFFFFF);
        if(heat==null)addRow(Component.literal(statsLine("弹匣", String.valueOf(com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(this.gun)))), 0xFFFFFF);
        }

        // Archetype（有才显示；sweetbusiness 无 → 空着）
        WeaponPerkData wpd = this.gun.get(ModDataComponents.WEAPON_PERK_DATA.get());
        if (wpd != null && wpd.archetype() != null) {
            addRow(Component.literal("框架: " + perkName(wpd.archetype())), 0xFFB400);
        }

        // Perk 槽区
        if(this.gun.getItem() instanceof IGun sun && sun.getGunId(this.gun).toString().equals("destiny2_gunpack:sunshot")) {
            addRow(Component.literal("烈日灼烧：爆炸弹药，高亮受击目标"),0xF5CB79);
            addRow(Component.literal("烈日爆炸：击杀爆炸，灼烧并连锁"),0xF5CB79);
        }
        if (wpd != null) {
            if (wpd.barrel() != null) {
                addRow(Component.literal((sword?"剑刃: ":"弹膛: ") + perkName(wpd.barrel())), 0x55FFFF);
            }
            if (wpd.magazine() != null) {
                addRow(Component.literal((sword?"剑格: ":com.atlanticpho.destiny2mod.combat.HeatWeapons.isHeat(gun)?"散热器: ":"弹匣: ") + perkName(wpd.magazine())), 0x55FFFF);
            }
            if (wpd.selectedTrait1() != null) {
                addRow(Component.literal("特性1: " + perkName(wpd.selectedTrait1())), 0x55FFFF);
            }
            if (wpd.selectedTrait2() != null) {
                addRow(Component.literal("特性2: " + perkName(wpd.selectedTrait2())), 0x55FFFF);
            }
            if (wpd.selectedOrigin() != null) {
                addRow(Component.literal("起源: " + perkName(wpd.selectedOrigin())), 0x55FFFF);
            }
            // W5.2/W5.3：大师杰作阶数 + 聚焦属性增益 + 阶内进度（5 阶起显示击杀计数）
            if (wpd.masterworkTier() > 0 || wpd.masterworkProgress() > 0) {
                StringBuilder mw = new StringBuilder("大师杰作 ★").append(wpd.masterworkTier())
                    .append("（").append(com.atlanticpho.destiny2mod.perk.MasterworkBonus.bonusText(this.gun));
                if (wpd.masterworkTier() >= com.atlanticpho.destiny2mod.perk.MasterworkTracker.KILL_COUNTER_TIER) {
                    mw.append("，击杀 ").append(wpd.masterworkKills());
                }
                if (!com.atlanticpho.destiny2mod.perk.MasterworkBonus.isMaxed(this.gun)) {
                    mw.append("，").append(com.atlanticpho.destiny2mod.perk.MasterworkTracker.progressText(wpd));
                }
                addRow(Component.literal(mw.append("）").toString()), 0xFFD700);
            }
        }

        // 异域催化行：仅异域 + 装备催化后才显示（催化系统二级界面实现后接入）
        // if (this.rarity == Rarity.EXOTIC && hasCatalyst) { addRow(...); }

        for (Component row : this.rows) {
            this.maxWidth = Math.max(font.width(row), this.maxWidth);
        }
    }

    private void addRow(Component row, int color) {
        this.rows.add(row);
        this.rowColors.add(color);
    }

    private static String statsLine(String label, String value) {
        return pad(label, 10) + value;
    }

    /** 中英文混合宽度补齐（中文按 2 计）。 */
    private static String pad(String s, int width) {
        int len = 0;
        for (int i=0; i<s.length(); i++) len += s.charAt(i)>127 ? 2 : 1;
        return len>=width ? s : s+" ".repeat(width-len);
    }

    private static String perkName(ResourceLocation id) {
        com.atlanticpho.destiny2mod.perk.WeaponPerk def = WeaponPerkRegistry.getPerk(id.getPath());
        return def != null ? def.name() : id.getPath();
    }

    // ===== 6 项统计取值（数据源 = gunData，与游戏内实际一致） =====

    /** 射程：腰射基础格数 = damage_adjust 第一段距离（sweetbusiness=25）。 */
    private String rangeText() {
        return String.valueOf(Math.round(com.atlanticpho.destiny2mod.item.GunDataAccess.effectiveRange(this.gun)));
    }

    /** 稳定性：程序摆动幅度（recoil pitch 最大摆动 × 25 折算度数；示例 0.6→15°）。 */
    private String stabilityText() {
        GunRecoil recoil = this.gunData.getRecoil();
        float max = recoil == null ? 0 : recoil.maximumPitch();
        return Math.round(max * 25f * com.atlanticpho.destiny2mod.perk.WeaponStats.recoil(this.gun)) + "°";
    }

    /** 操控性：开镜速度 aim_time → ms。 */
    private String aimTimeText() {
        return Math.round(com.atlanticpho.destiny2mod.item.GunDataAccess.aimSeconds(this.gun) * 1000f) + "ms";
    }

    /** 填充速度：换弹 feed.empty → ms。 */
    private String reloadText() {
        return com.atlanticpho.destiny2mod.item.GunItem.reloadTotalTicks(this.gun, null, com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(this.gun)) * 50 + "ms";
    }

    /** RPM：基础射速（spin_up.base_rpm，Sweet Business=360；无 spin_up 用 rpm）。 */
    private String rpmText() {
        var spinUp = this.gunData.getSpinUp();
        int rpm = spinUp != null ? spinUp.getBaseRpm() : this.gunData.getRoundsPerMinute();
        return String.valueOf(Math.round(rpm * com.atlanticpho.destiny2mod.perk.WeaponStats.multiplier(this.gun, "fire_rate")));
    }

    private static String ammoNameFor(AmmoType type) {
        return switch (type) {
            case PRIMARY -> "普通弹药";
            case SPECIAL -> "特殊弹药";
            case HEAVY -> "重弹药";
        };
    }

    @Override
    public int getHeight() {
        return this.rows.size() * ROW_H + 4;
    }

    @Override
    public int getWidth(Font font) {
        return this.maxWidth + 8;
    }

    /**
     * 头部区不透明稀有度底色（物品名 + 星级两行），覆盖整个 tooltip 头部区域
     * （向左右各扩展至 tooltip 内边距，向上覆盖顶部 padding）。
     * 其余行背景由 RenderTooltipEvent.Color 设为半透明稀有度色（GunTooltipColorHandler）。
     */
    @Override
    public void renderImage(Font font, int mouseX, int mouseY, GuiGraphics graphics) {
        int headerH = this.headerRows * ROW_H;
        int x1 = mouseX - 3;
        int x2 = mouseX + this.maxWidth + 11;
        int y1 = mouseY - 3;
        int y2 = mouseY + headerH;
        // 头部底色只与稀有度相关（W5.3：满阶视觉走物品栏金边 + tooltip 边框，不改动头部底色）
        graphics.fill(x1, y1, x2, y2, headerColorFor(this.rarity));
    }

    @Override
    public void renderText(Font font, int mouseX, int mouseY, Matrix4f pose,
                           MultiBufferSource.BufferSource bufferSource) {
        // 头部文字（物品名 + 星级）在不透明稀有度底上，其余行在半透明稀有度背景上。
        int yOffset = mouseY;
        for (int i = 0; i < this.rows.size(); i++) {
            int color = this.rowColors.get(i);
            font.drawInBatch8xOutline(this.rows.get(i).getVisualOrderText(), mouseX, yOffset, color, 0, pose, bufferSource, 15728880);
            yOffset += ROW_H;
        }
    }

    /** 稀有度 → 头部底色（不透明，覆盖头部两行）。 */
    public static int headerColorFor(Rarity rarity) {
        return switch (rarity) {
            case COMMON -> 0xFF555555;
            case UNCOMMON -> 0xFF2E7D32;
            case RARE -> 0xFF1565C0;
            case LEGENDARY -> 0xFF6A1B9A;
            case EXOTIC -> 0xFFB8860B;
        };
    }

    /** 稀有度 → 边框色（满阶大师杰作强制金色，W5.3）。 */
    public static int borderColorFor(Rarity rarity, boolean masterworkMaxed) {
        return masterworkMaxed ? MASTERWORK_GOLD : borderColorFor(rarity);
    }

    /** 稀有度 → 边框色（亮色，供 GunTooltipColorHandler 使用）。 */
    public static int borderColorFor(Rarity rarity) {
        return switch (rarity) {
            case COMMON -> 0xCCFFFFFF;
            case UNCOMMON -> 0xCC55FF55;
            case RARE -> 0xCC55FFFF;
            case LEGENDARY -> 0xCCA64CFF;
            case EXOTIC -> 0xCCFFD700;
        };
    }

    /** 星级颜色：T1白 T2绿 T3蓝 T4紫 T5金。 */
    public static int starColorFor(int tier) {
        return switch (tier) {
            case 2 -> 0xFF55FF55;
            case 3 -> 0xFF55FFFF;
            case 4 -> 0xFFA64CFF;
            case 5 -> 0xFFFFD700;
            default -> 0xFFFFFFFF;
        };
    }

    private static void fillRect(Matrix4f pose, int x, int y, int width, int height, int argb) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        int a = (argb >> 24) & 0xFF;
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        builder.addVertex(pose, x, y, 0).setColor(r, g, b, a);
        builder.addVertex(pose, x, y + height, 0).setColor(r, g, b, a);
        builder.addVertex(pose, x + width, y + height, 0).setColor(r, g, b, a);
        builder.addVertex(pose, x + width, y, 0).setColor(r, g, b, a);
        BufferUploader.drawWithShader(builder.buildOrThrow());
        RenderSystem.disableBlend();
    }
}
