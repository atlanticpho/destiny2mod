package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.menu.InfusionMenu;
import com.atlanticpho.destiny2mod.network.InfuseRequestPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

/** 灌注界面（整合设计方案 Phase 4）：3 槽位 + 灌注按钮。 */
public class InfusionScreen extends AbstractContainerScreen<InfusionMenu> {
    /** 占位背景：借用原版锻造台 GUI 贴图（后续补自定义贴图）。 */
    private static final ResourceLocation VANILLA_TEX =
        ResourceLocation.fromNamespaceAndPath("minecraft", "textures/gui/container/smithing.png");

    private Button infuseButton;

    public InfusionScreen(InfusionMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void init() {
        super.init();
        // 按钮：GUI 顶部居中（绝对在 176x166 背景内，远离结果槽位框）
        int btnX = this.leftPos + (this.imageWidth - 80) / 2;
        int btnY = this.topPos + 14;
        this.infuseButton = Button.builder(
                Component.translatable("gui.destiny2mod.infuse_button"),
                b -> this.onInfuseClick())
            .bounds(btnX, btnY, 80, 20)
            .build();
        this.addRenderableWidget(this.infuseButton);
    }

    @Override
    protected void repositionElements() {
        super.repositionElements();
        if (this.infuseButton != null) {
            this.infuseButton.setPosition(
                this.leftPos + (this.imageWidth - 80) / 2,
                this.topPos + 14);
        }
    }

    @Override
    public void containerTick() {
        super.containerTick();
        if (this.infuseButton != null) {
            this.infuseButton.active = this.menu.canInfuse();
        }
    }

    private void onInfuseClick() {
        if (this.menu.canInfuse()) {
            PacketDistributor.sendToServer(new InfuseRequestPacket(this.menu.containerId));
        }
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        // smithing.png 是 256x256，7 参 blit 默认按 256 计算 UV，取左上 176x166 的 GUI 区域。
        guiGraphics.blit(VANILLA_TEX, x, y, 0, 0, this.imageWidth, this.imageHeight);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }
}
