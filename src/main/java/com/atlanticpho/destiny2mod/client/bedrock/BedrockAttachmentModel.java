package com.atlanticpho.destiny2mod.client.bedrock;

import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.client.bedrock.functional.TextShowRender;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BedrockModelPOJO;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BedrockVersion;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.TextShow;
import com.atlanticpho.destiny2mod.util.RenderHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;

/**
 * 与 TACZ com.tacz.guns.client.model.BedrockAttachmentModel 逐字一致。
 * 裁剪：OculusCompat.endBatch（Oculus 兼容层未移植，直接 endBatch(renderType)）。
 * 1.21.1 适配：Tesselator.begin / BufferUploader.drawWithShader / Mth.sin/cos / endBatch。
 */
public class BedrockAttachmentModel extends BedrockAnimatedModel {
    private static final String SCOPE_VIEW_NODE = "scope_view";
    private static final String SCOPE_BODY_NODE = "scope_body";
    private static final String OCULAR_RING_NODE = "ocular_ring";
    private static final String DIVISION_NODE = "division";
    private static final String OCULAR_NODE = "ocular";
    private static final String OCULAR_SIGHT_NODE = "ocular_sight";
    private static final String OCULAR_SCOPE_NODE = "ocular_scope";
    protected List<List<BedrockPart>> scopeViewPaths = new ArrayList<>();
    @Nullable
    protected List<BedrockPart> scopeBodyPath;
    @Nullable
    protected List<BedrockPart> ocularRingPath;
    protected List<List<BedrockPart>> ocularNodePaths = new ArrayList<>();
    protected List<Boolean> isScopeOcular = new ArrayList<>();
    protected List<List<BedrockPart>> divisionNodePaths = new ArrayList<>();
    @Nullable
    private ItemStack currentGunItem;
    private boolean isScope = false;
    private boolean isSight = false;
    private float scopeViewRadiusModifier = 1.0f;

    public BedrockAttachmentModel(BedrockModelPOJO pojo, BedrockVersion version) {
        super(pojo, version);
        List<BedrockPart> path = this.getPath(this.modelMap.get(SCOPE_VIEW_NODE));
        int i = 2;
        while (path != null) {
            this.scopeViewPaths.add(path);
            path = this.getPath(this.modelMap.get("scope_view_" + i++));
        }
        String ocularRegex = "^(ocular|ocular_sight|ocular_scope)(_(\\d+))?$";
        Pattern ocularPattern = Pattern.compile(ocularRegex);
        TreeMap<Integer, OcularWrapper> map = new TreeMap<>();
        for (Map.Entry<String, ModelRendererWrapper> entry : this.modelMap.entrySet()) {
            Matcher matcher = ocularPattern.matcher(entry.getKey());
            if (!matcher.matches()) continue;
            int num = 1;
            String numStr = matcher.group(3);
            if (numStr != null) {
                num = Integer.parseInt(numStr);
            }
            String type = matcher.group(1);
            boolean isScope = OCULAR_SCOPE_NODE.equals(type);
            map.put(num, new OcularWrapper(entry.getValue(), isScope));
        }
        for (OcularWrapper wrapper : map.values()) {
            path = this.getPath(wrapper.renderer);
            if (path == null) break; // Preserve the index pairing with divisionNodePaths.
            this.ocularNodePaths.add(path);
            this.isScopeOcular.add(wrapper.isScope);
        }
        ModelRendererWrapper divisionModel = this.modelMap.get(DIVISION_NODE);
        path = this.getPath(this.modelMap.get(DIVISION_NODE));
        i = 2;
        while (path != null) {
            this.divisionNodePaths.add(path);
            divisionModel.setHidden(true);
            divisionModel = this.modelMap.get("division_" + i++);
            path = this.getPath(divisionModel);
        }
        this.scopeBodyPath = this.getPath(this.modelMap.get(SCOPE_BODY_NODE));
        this.ocularRingPath = this.getPath(this.modelMap.get(OCULAR_RING_NODE));
    }

    @Nullable
    public List<BedrockPart> getScopeViewPath(int viewSwitchCount) {
        if (this.scopeViewPaths.isEmpty()) {
            return null;
        }
        if (viewSwitchCount >= this.scopeViewPaths.size()) {
            return this.scopeViewPaths.get(0);
        }
        return this.scopeViewPaths.get(viewSwitchCount);
    }

    public void setIsScope(boolean isScope) {
        this.isScope = isScope;
    }

    public void setIsSight(boolean isSight) {
        this.isSight = isSight;
    }

    public boolean isScope() {
        return this.isScope;
    }

    public boolean isSight() {
        return this.isSight;
    }

    public void setScopeViewRadiusModifier(float scopeViewRadiusModifier) {
        this.scopeViewRadiusModifier = scopeViewRadiusModifier;
    }

    public void setTextShowList(Map<String, TextShow> textShowList) {
        textShowList.forEach((name, textShow) -> this.setFunctionalRenderer(name, bedrockPart -> new TextShowRender(this, textShow, this.currentGunItem)));
    }

    public void render(ItemStack currentGunItem, PoseStack matrixStack, ItemDisplayContext transformType, RenderType renderType, int light, int overlay) {
        var previousGun=this.currentGunItem;
        this.currentGunItem=currentGunItem;
        try {
        if (transformType.firstPerson()) {
            if (this.isScope && this.isSight) {
                this.renderBoth(matrixStack, transformType, renderType, light, overlay);
            } else if (this.isScope) {
                this.renderScope(matrixStack, transformType, renderType, light, overlay);
            } else if (this.isSight) {
                this.renderSight(matrixStack, transformType, renderType, light, overlay);
            }
        } else {
            if (this.scopeBodyPath != null) {
                this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.scopeBodyPath);
            }
            if (this.ocularRingPath != null) {
                this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.ocularRingPath);
            }
        }
        super.render(matrixStack,transformType,renderType,light,overlay);
        } finally {
            this.currentGunItem=previousGun;
            this.delegateRenderers.clear();
        }
    }

    private Vector3f getBedrockPartCenter(PoseStack poseStack, @Nonnull List<BedrockPart> path) {
        poseStack.pushPose();
        try {
        for (BedrockPart part : path) {
            part.translateAndRotateAndScale(poseStack);
        }
        Vector3f result = new Vector3f(poseStack.last().pose().m30(), poseStack.last().pose().m31(), poseStack.last().pose().m32());
        return result;
        }finally{poseStack.popPose();}
    }

    private void renderTempPart(PoseStack poseStack, ItemDisplayContext transformType, RenderType renderType, int light, int overlay, @Nonnull List<BedrockPart> path) {
        BedrockPart part=path.getLast();
        boolean visible=part.visible;
        poseStack.pushPose();
        try {
        for (int i=0;i<path.size()-1;++i) path.get(i).translateAndRotateAndScale(poseStack);
        part.visible=true;
        MultiBufferSource.BufferSource bufferSource = com.atlanticpho.destiny2mod.client.render.GunHandRenderContext.buffers();
        VertexConsumer vertexConsumer = bufferSource.getBuffer(renderType);
        part.render(poseStack, transformType, vertexConsumer, light, overlay);
        bufferSource.endBatch(renderType);
        }finally{part.visible=visible;poseStack.popPose();}
    }

    private void renderOcularStencil(PoseStack matrixStack, ItemDisplayContext transformType, RenderType renderType, int light, int overlay, boolean isScope) {
        if (!this.ocularNodePaths.isEmpty()) {
            RenderSystem.colorMask(false, false, false, false);
            RenderSystem.depthMask(false);
            RenderSystem.stencilMask(255);
            RenderSystem.stencilOp(7680, 7680, 7681);
            for (int i = this.ocularNodePaths.size() - 1; i >= 0; --i) {
                if (isScope != this.isScopeOcular.get(i)) continue;
                RenderSystem.stencilFunc(516, i + 1, 255);
                this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.ocularNodePaths.get(i));
            }
            RenderSystem.stencilOp(7680, 7680, 7680);
            RenderSystem.depthMask(true);
            RenderSystem.colorMask(true, true, true, true);
        }
    }

    private void renderDivisionOnly(PoseStack matrixStack, ItemDisplayContext transformType, RenderType renderType, int light, int overlay) {
        if (!this.divisionNodePaths.isEmpty()) {
            RenderSystem.disableDepthTest();
            try {
            for (int i = 0; i < this.divisionNodePaths.size(); ++i) {
                RenderSystem.stencilFunc(514, i + 1, 255);
                this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.divisionNodePaths.get(i));
            }
            }finally{RenderSystem.enableDepthTest();}
        }
    }

    private void renderOcularAndDivision(PoseStack matrixStack, ItemDisplayContext transformType, RenderType renderType, int light, int overlay, boolean selective) {
        if (!this.ocularNodePaths.isEmpty()) {
            int i;
            RenderSystem.stencilOp(7680, 7680, 5386);
            RenderSystem.colorMask(false, false, false, false);
            RenderSystem.depthMask(false);
            float rad = 80.0f * this.scopeViewRadiusModifier;
            LocalPlayer player = Minecraft.getInstance().player;
            if (player != null) {
                rad *= IClientPlayerGunOperator.fromLocalPlayer(player).getClientAimingProgress(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
            }
            for (i = 0; i < this.ocularNodePaths.size(); ++i) {
                if (selective && !this.isScopeOcular.get(i)) continue;
                RenderSystem.stencilFunc(514, i + 1, 255);
                Vector3f ocularCenter = this.getBedrockPartCenter(matrixStack, this.ocularNodePaths.get(i));
                float centerX = ocularCenter.x() * 16.0f * 90.0f;
                float centerY = ocularCenter.y() * 16.0f * 90.0f;
                BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
                builder.addVertex(centerX, centerY, -90.0f).setColor(255, 255, 255, 255);
                for (int j = 0; j <= 90; ++j) {
                    float angle = (float) j * ((float) Math.PI * 2) / 90.0f;
                    float sin = Mth.sin(angle);
                    float cos = Mth.cos(angle);
                    builder.addVertex(centerX + cos * rad, centerY + sin * rad, -90.0f).setColor(255, 255, 255, 255);
                }
                BufferUploader.drawWithShader(builder.build());
            }
            RenderSystem.depthMask(true);
            RenderSystem.colorMask(true, true, true, true);
            RenderSystem.stencilOp(7680, 7680, 7680);
            for (i = 0; i < this.ocularNodePaths.size() && i < this.divisionNodePaths.size(); ++i) {
                if (i > 127) {
                    throw new IllegalArgumentException("Index of oculus is out of range for 127");
                }
                if (selective && !this.isScopeOcular.get(i)) {
                    RenderSystem.stencilFunc(514, i + 1, 255);
                    this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.divisionNodePaths.get(i));
                    continue;
                }
                RenderSystem.stencilFunc(514, i + 1, 255);
                this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.ocularNodePaths.get(i));
                int b = ~(i + 1) & 0xFF;
                RenderSystem.stencilFunc(514, b, 255);
                this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.divisionNodePaths.get(i));
            }
        }
    }

    private void renderBoth(PoseStack matrixStack, ItemDisplayContext transformType, RenderType renderType, int light, int overlay) {
        RenderHelper.enableItemEntityStencilTest();
        try {
        RenderSystem.clearStencil(0);
        RenderSystem.clear(1024, RenderSystem.isOnRenderThread());
        if (this.ocularRingPath != null) {
            RenderSystem.stencilFunc(519, 0, 255);
            RenderSystem.stencilOp(7680, 7680, 7680);
            this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.ocularRingPath);
        }
        this.renderOcularStencil(matrixStack, transformType, renderType, light, overlay, true);
        if (this.scopeBodyPath != null) {
            RenderSystem.stencilFunc(514, 0, 255);
            this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.scopeBodyPath);
        }
        this.renderOcularStencil(matrixStack, transformType, renderType, light, overlay, false);
        this.renderOcularAndDivision(matrixStack, transformType, renderType, light, overlay, true);
        }finally{
            RenderSystem.depthMask(true);
            RenderSystem.colorMask(true,true,true,true);
            RenderSystem.stencilOp(7680,7680,7680);
            RenderSystem.stencilFunc(519,0,255);
            RenderHelper.disableItemEntityStencilTest();
        }

    }

    private void renderSight(PoseStack matrixStack, ItemDisplayContext transformType, RenderType renderType, int light, int overlay) {
        RenderHelper.enableItemEntityStencilTest();
        try {
        RenderSystem.clearStencil(0);
        RenderSystem.clear(1024, RenderSystem.isOnRenderThread());
        this.renderOcularStencil(matrixStack, transformType, renderType, light, overlay, false);
        this.renderDivisionOnly(matrixStack, transformType, renderType, light, overlay);
        }finally{
            RenderSystem.depthMask(true);
            RenderSystem.colorMask(true,true,true,true);
            RenderSystem.stencilOp(7680,7680,7680);
            RenderSystem.stencilFunc(519,0,255);
            RenderHelper.disableItemEntityStencilTest();
        }
        if(this.scopeBodyPath!=null)this.renderTempPart(matrixStack,transformType,renderType,light,overlay,this.scopeBodyPath);
    }

    private void renderScope(PoseStack matrixStack, ItemDisplayContext transformType, RenderType renderType, int light, int overlay) {
        RenderHelper.enableItemEntityStencilTest();
        try {
        RenderSystem.clearStencil(0);
        RenderSystem.clear(1024, RenderSystem.isOnRenderThread());
        if (this.ocularRingPath != null) {
            RenderSystem.stencilFunc(519, 0, 255);
            RenderSystem.stencilOp(7680, 7680, 7680);
            this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.ocularRingPath);
        }
        this.renderOcularStencil(matrixStack, transformType, renderType, light, overlay, false);
        if (this.scopeBodyPath != null) {
            RenderSystem.stencilFunc(514, 0, 255);
            this.renderTempPart(matrixStack, transformType, renderType, light, overlay, this.scopeBodyPath);
        }
        this.renderOcularAndDivision(matrixStack, transformType, renderType, light, overlay, false);
        }finally{
            RenderSystem.depthMask(true);
            RenderSystem.colorMask(true,true,true,true);
            RenderSystem.stencilOp(7680,7680,7680);
            RenderSystem.stencilFunc(519,0,255);
            RenderHelper.disableItemEntityStencilTest();
        }

    }

    private record OcularWrapper(ModelRendererWrapper renderer, boolean isScope) {
    }
}
