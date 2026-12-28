package com.atlanticpho.destiny2mod.client.bedrock;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.item.IAttachment;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.api.item.attachment.AttachmentType;
import com.atlanticpho.destiny2mod.client.animation.AnimationListener;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimationChannel;
import com.atlanticpho.destiny2mod.client.bedrock.functional.AttachmentRender;
import com.atlanticpho.destiny2mod.client.bedrock.functional.LeftHandRender;
import com.atlanticpho.destiny2mod.client.bedrock.functional.MuzzleFlashRender;
import com.atlanticpho.destiny2mod.client.bedrock.functional.RightHandRender;
import com.atlanticpho.destiny2mod.client.bedrock.functional.ShellRender;
import com.atlanticpho.destiny2mod.client.bedrock.functional.TextShowRender;
import com.atlanticpho.destiny2mod.client.bedrock.listener.model.ModelAdditionalMagazineListener;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BedrockModelPOJO;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BedrockVersion;
import com.atlanticpho.destiny2mod.client.resource.index.ClientAttachmentIndex;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.TextShow;
import com.atlanticpho.destiny2mod.util.RenderHelper;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/** 与 TACZ com.tacz.guns.client.model.BedrockGunModel 逐字一致（1.21.1 适配）。
 * 裁剪：PlayerAnimatorCompat（播放器动画兼容层未移植）。 */
public class BedrockGunModel extends BedrockAnimatedModel {
    protected final EnumMap<AttachmentType, List<BedrockPart>> refitAttachmentViewPath = Maps.newEnumMap(AttachmentType.class);
    private final EnumMap<AttachmentType, ItemStack> currentAttachmentItem = Maps.newEnumMap(AttachmentType.class);
    private final Set<String> adapterToRender = Sets.newHashSet();
    private final ArrayList<ShellRender> shellRenderList = new ArrayList<>();
    @Nullable
    protected List<BedrockPart> ironSightPath;
    @Nullable
    protected List<BedrockPart> idleSightPath;
    @Nullable
    protected List<BedrockPart> thirdPersonHandOriginPath;
    @Nullable
    protected List<BedrockPart> fixedOriginPath;
    @Nullable
    protected List<BedrockPart> groundOriginPath;
    @Nullable
    protected List<BedrockPart> scopePosPath;
    @Nullable
    protected List<BedrockPart> muzzleFlashPosPath;
    private final String muzzleSocket;
    public String muzzleSocket(){return muzzleSocket;}
    @Nullable
    protected BedrockPart root;
    @Nullable
    protected BedrockPart magazineNode = Optional.ofNullable(this.modelMap.get("magazine")).map(ModelRendererWrapper::getModelRenderer).orElse(null);
    @Nullable
    protected BedrockPart additionalMagazineNode = Optional.ofNullable(this.modelMap.get("additional_magazine")).map(ModelRendererWrapper::getModelRenderer).orElse(null);
    private boolean renderHand = true;
    private ItemStack currentGunItem;
    private int currentExtendMagLevel = 0;

    public BedrockGunModel(BedrockModelPOJO pojo, BedrockVersion version) {
        super(pojo, version);
        this.setFunctionalRenderer("lefthand_pos", new LeftHandRender(this));
        this.setFunctionalRenderer("righthand_pos", new RightHandRender(this));
        // The full rig exports separate launch and flash bones. The collection
        // rig exports a single muzzle_pos shared by the two consumers.
        muzzleSocket=!modelMap.containsKey("muzzle_flash")&&modelMap.containsKey("muzzle_pos")?"muzzle_pos":"muzzle_flash";
        if(muzzleSocket.equals("muzzle_flash")){
            var flash=new MuzzleFlashRender(this);
            this.setFunctionalRenderer(muzzleSocket, bedrockPart -> flash);
        }
        this.setFunctionalRenderer("bullet_in_barrel", bedrockPart -> this.ammoHiddenRender(bedrockPart, iGun -> iGun.hasBulletInBarrel(this.currentGunItem)));
        this.setFunctionalRenderer("bullet_in_mag", bedrockPart -> this.ammoHiddenRender(bedrockPart, iGun -> iGun.getCurrentAmmoCount(this.currentGunItem) > 0));
        this.setFunctionalRenderer("bullet_chain", bedrockPart -> this.ammoHiddenRender(bedrockPart, iGun -> iGun.getCurrentAmmoCount(this.currentGunItem) > 0));
        this.setFunctionalRenderer("mount", bedrockPart -> this.scopeHiddenRender(bedrockPart, scopeItem -> scopeItem != null && !scopeItem.isEmpty()));
        this.setFunctionalRenderer("carry", bedrockPart -> this.scopeHiddenRender(bedrockPart, scopeItem -> scopeItem == null || scopeItem.isEmpty()));
        this.setFunctionalRenderer("sight_folded", bedrockPart -> this.scopeHiddenRender(bedrockPart, scopeItem -> scopeItem != null && !scopeItem.isEmpty()));
        this.setFunctionalRenderer("sight", bedrockPart -> this.scopeHiddenRender(bedrockPart, scopeItem -> scopeItem == null || scopeItem.isEmpty()));
        this.setFunctionalRenderer("mag_extended_1", bedrockPart -> this.extendedMagHiddenRender(bedrockPart, 1));
        this.setFunctionalRenderer("mag_extended_2", bedrockPart -> this.extendedMagHiddenRender(bedrockPart, 2));
        this.setFunctionalRenderer("mag_extended_3", bedrockPart -> this.extendedMagHiddenRender(bedrockPart, 3));
        this.setFunctionalRenderer("mag_standard", bedrockPart -> this.extendedMagHiddenRender(bedrockPart, 0));
        this.setFunctionalRenderer("additional_magazine", this::renderAdditionalMagazine);
        this.setFunctionalRenderer("handguard_default", this::handguardDefaultRender);
        this.setFunctionalRenderer("handguard_tactical", this::handguardTacticalRender);
        this.cacheOtherPath();
        this.cacheRefitAttachmentViewPath();
        this.cacheShellOriginNodes();
        this.allAttachmentRender();
        this.setFunctionalRenderer("attachment_adapter", this::attachmentAdapterNodeRender);
    }

    private void cacheOtherPath() {
        this.ironSightPath = this.getPath(this.modelMap.get("iron_view"));
        this.idleSightPath = this.getPath(this.modelMap.get("idle_view"));
        this.thirdPersonHandOriginPath = this.getPath(this.modelMap.get("thirdperson_hand"));
        this.fixedOriginPath = this.getPath(this.modelMap.get("fixed"));
        this.groundOriginPath = this.getPath(this.modelMap.get("ground"));
        this.muzzleFlashPosPath = this.getPath(this.modelMap.get(muzzleSocket));
        this.scopePosPath = this.getPath(this.modelMap.get(AttachmentType.SCOPE.name().toLowerCase() + "_pos"));
        this.root = Optional.ofNullable(this.modelMap.get("root")).map(ModelRendererWrapper::getModelRenderer).orElse(null);
    }

    private void cacheRefitAttachmentViewPath() {
        for (AttachmentType type : AttachmentType.values()) {
            if (type == AttachmentType.NONE) {
                this.refitAttachmentViewPath.put(type, this.getPath(this.modelMap.get("refit_view")));
                continue;
            }
            String nodeName = "refit_" + type.name().toLowerCase() + "_view";
            this.refitAttachmentViewPath.put(type, this.getPath(this.modelMap.get(nodeName)));
        }
    }

    private void cacheShellOriginNodes() {
        ModelRendererWrapper rendererWrapper = this.modelMap.get("shell");
        int i = 1;
        while (rendererWrapper != null) {
            ShellRender shellRender = new ShellRender(this);
            this.setFunctionalRenderer(rendererWrapper.getModelRenderer().name, bedrockPart -> shellRender);
            this.shellRenderList.add(shellRender);
            rendererWrapper = this.modelMap.get("shell_" + i);
            ++i;
        }
    }

    @Nullable
    private IFunctionalRenderer attachmentAdapterNodeRender(BedrockPart bedrockPart) {
        for (BedrockPart child : bedrockPart.children) {
            if (child.name == null) {
                child.visible = false;
                continue;
            }
            child.visible = this.adapterToRender.contains(child.name);
        }
        return null;
    }

    private void allAttachmentRender() {
        for (AttachmentType type : AttachmentType.values()) {
            if (type == AttachmentType.NONE || type == AttachmentType.SCOPE) continue;
            String positionNodeName = type.name().toLowerCase() + "_pos";
            String defaultNodeName = type.name().toLowerCase() + "_default";
            // Each node has one renderer slot. Compose both consumers on shared
            // sockets so attachment registration cannot erase muzzle dispatch.
            var attachment=new AttachmentRender(this,type);
            var flash=positionNodeName.equals(muzzleSocket)?new MuzzleFlashRender(this):null;
            IFunctionalRenderer renderer=flash==null?attachment:(pose,vertices,view,light,overlay)->{
                flash.render(pose,vertices,view,light,overlay);
                attachment.render(pose,vertices,view,light,overlay);
            };
            this.setFunctionalRenderer(positionNodeName, bedrockPart -> {
                bedrockPart.visible = false;
                return renderer;
            });
            this.setFunctionalRenderer(defaultNodeName, bedrockPart -> {
                ItemStack attachmentItem = this.currentAttachmentItem.get(type);
                if (type == AttachmentType.MUZZLE && BedrockGunModel.checkShowMuzzle(bedrockPart, attachmentItem)) {
                    return null;
                }
                bedrockPart.visible = attachmentItem == null || attachmentItem.isEmpty();
                return null;
            });
        }
    }

    private static boolean checkShowMuzzle(BedrockPart bedrockPart, ItemStack attachmentItem) {
        ResourceLocation attachmentId;
        Optional<ClientAttachmentIndex> attachmentIndex;
        IAttachment iAttachment = IAttachment.getIAttachmentOrNull(attachmentItem);
        if (iAttachment != null && (attachmentIndex = TimelessAPI.getClientAttachmentIndex(attachmentId = iAttachment.getAttachmentId(attachmentItem))).isPresent()) {
            bedrockPart.visible = attachmentIndex.get().isShowMuzzle();
            return true;
        }
        return false;
    }

    @Nullable
    private IFunctionalRenderer handguardTacticalRender(BedrockPart bedrockPart) {
        ItemStack laserItem = this.currentAttachmentItem.get(AttachmentType.LASER);
        ItemStack gripItem = this.currentAttachmentItem.get(AttachmentType.GRIP);
        bedrockPart.visible = !laserItem.isEmpty() || !gripItem.isEmpty();
        return null;
    }

    @Nullable
    private IFunctionalRenderer handguardDefaultRender(BedrockPart bedrockPart) {
        ItemStack laserItem = this.currentAttachmentItem.get(AttachmentType.LASER);
        ItemStack gripItem = this.currentAttachmentItem.get(AttachmentType.GRIP);
        bedrockPart.visible = laserItem.isEmpty() && gripItem.isEmpty();
        return null;
    }

    @NotNull
    private IFunctionalRenderer renderAdditionalMagazine(BedrockPart bedrockPart) {
        return (poseStack, vertexBuffer, transformType, light, overlay) -> {
            if (bedrockPart.visible) {
                bedrockPart.compile(poseStack.last(), vertexBuffer, light, overlay, 1.0f, 1.0f, 1.0f, 1.0f);
                for (BedrockPart part : bedrockPart.children) {
                    part.render(poseStack, transformType, vertexBuffer, light, overlay, 1.0f, 1.0f, 1.0f, 1.0f);
                }
                if (this.magazineNode != null && this.magazineNode.visible) {
                    this.magazineNode.compile(poseStack.last(), vertexBuffer, light, overlay, 1.0f, 1.0f, 1.0f, 1.0f);
                    for (BedrockPart part : this.magazineNode.children) {
                        part.render(poseStack, transformType, vertexBuffer, light, overlay, 1.0f, 1.0f, 1.0f, 1.0f);
                    }
                }
            }
        };
    }

    public void setTextShowList(Map<String, TextShow> textShowList) {
        textShowList.forEach((name, textShow) -> this.setFunctionalRenderer(name, bedrockPart -> new TextShowRender(this, textShow, this.currentGunItem)));
    }

    public void render(PoseStack matrixStack, ItemStack gunItem, ItemDisplayContext transformType, RenderType renderType, int light, int overlay) {
        IGun iGun = IGun.getIGunOrNull(gunItem);
        if (iGun == null) {
            return;
        }
        var previousArt=com.atlanticpho.destiny2mod.client.render.WeaponArt.enter(iGun.getGunId(gunItem),gunItem);
        try {
            renderSelected(matrixStack,gunItem,transformType,renderType,light,overlay,iGun);
        } finally {
            com.atlanticpho.destiny2mod.client.render.WeaponArt.restore(previousArt);
        }
    }
    private void renderSelected(PoseStack matrixStack,ItemStack gunItem,ItemDisplayContext transformType,RenderType renderType,int light,int overlay,IGun iGun) {
        this.currentGunItem = gunItem;
        this.currentExtendMagLevel = 0;
        this.adapterToRender.clear();
        for (AttachmentType type : AttachmentType.values()) {
            if (type == AttachmentType.NONE) continue;
            ItemStack attachmentItem = iGun.getAttachment(gunItem, type);
            if (attachmentItem.isEmpty()) {
                attachmentItem = iGun.getBuiltinAttachment(gunItem, type);
            }
            this.currentAttachmentItem.put(type, attachmentItem);
            IAttachment attachment = IAttachment.getIAttachmentOrNull(attachmentItem);
            if (attachment == null) continue;
            var index = TimelessAPI.getClientAttachmentIndex(attachment.getAttachmentId(attachmentItem)).orElse(null);
            if(index==null)continue;
            if (type == AttachmentType.EXTENDED_MAG) this.currentExtendMagLevel = index.getData().getExtendedMagLevel();
            if (index.getAdapterNodeName() != null) this.adapterToRender.add(index.getAdapterNodeName());
        }
        boolean stencil = false;
        try {
            ItemStack attachmentItem = this.currentAttachmentItem.get(AttachmentType.SCOPE);
            if (this.scopePosPath != null && attachmentItem != null && !attachmentItem.isEmpty()) {
                matrixStack.pushPose();
                try {
                    for (BedrockPart part : this.scopePosPath) part.translateAndRotateAndScale(matrixStack);
                    AttachmentRender.renderAttachment(attachmentItem, this.currentGunItem, matrixStack, transformType, light, overlay);
                } finally {
                    matrixStack.popPose();
                }
                IAttachment attachment = IAttachment.getIAttachmentOrNull(attachmentItem);
                if (attachment != null) {
                    var index = TimelessAPI.getClientAttachmentIndex(attachment.getAttachmentId(attachmentItem)).orElse(null);
                    if (index != null && index.isScope()) {
                        RenderHelper.enableItemEntityStencilTest();
                        stencil = true;
                        RenderSystem.stencilFunc(index.isSight() ? 516 : 514, index.isSight() ? 127 : 0, 255);
                        RenderSystem.stencilOp(7680, 7680, 7680);
                    }
                }
            }
            super.render(matrixStack, transformType, renderType, light, overlay);
        } finally {
            if (stencil) {
                RenderHelper.disableItemEntityStencilTest();
                RenderSystem.clearStencil(0);
                RenderSystem.clear(1024, RenderSystem.isOnRenderThread());
            }
        }
    }

    @Nullable
    private IFunctionalRenderer ammoHiddenRender(BedrockPart bedrockPart, Predicate<IGun> predicate) {
        IGun iGun = IGun.getIGunOrNull(this.currentGunItem);
        if (iGun != null) {
            bedrockPart.visible = predicate.test(iGun);
        }
        return null;
    }

    @Nullable
    private IFunctionalRenderer scopeHiddenRender(BedrockPart bedrockPart, Predicate<ItemStack> predicate) {
        ItemStack scopeItem = this.currentAttachmentItem.get(AttachmentType.SCOPE);
        bedrockPart.visible = predicate.test(scopeItem);
        return null;
    }

    @Nullable
    private IFunctionalRenderer extendedMagHiddenRender(BedrockPart bedrockPart, int level) {
        bedrockPart.visible = this.currentExtendMagLevel == level;
        return null;
    }

    @Override
    public AnimationListener supplyListeners(String nodeName, ObjectAnimationChannel.ChannelType type) {
        AnimationListener listener = super.supplyListeners(nodeName, type);
        if (listener == null) {
            return null;
        }
        if (nodeName.equals("additional_magazine")) {
            return new ModelAdditionalMagazineListener(listener, this);
        }
        return listener;
    }

    @Override
    public void cleanAnimationTransform() {
        super.cleanAnimationTransform();
        if (this.additionalMagazineNode != null) {
            this.additionalMagazineNode.visible = false;
        }
    }

    public EnumMap<AttachmentType, ItemStack> getCurrentAttachmentItem() {
        return this.currentAttachmentItem;
    }

    public ItemStack getCurrentGunItem() {
        return this.currentGunItem;
    }

    @Nullable
    public BedrockPart getAdditionalMagazineNode() {
        return this.additionalMagazineNode;
    }

    @Nullable
    public List<BedrockPart> getIronSightPath() {
        return this.ironSightPath;
    }

    @Nullable
    public List<BedrockPart> getIdleSightPath() {
        return this.idleSightPath;
    }

    @Nullable
    public List<BedrockPart> getThirdPersonHandOriginPath() {
        return this.thirdPersonHandOriginPath;
    }

    @Nullable
    public List<BedrockPart> getFixedOriginPath() {
        return this.fixedOriginPath;
    }

    @Nullable
    public List<BedrockPart> getGroundOriginPath() {
        return this.groundOriginPath;
    }

    @Nullable
    public List<BedrockPart> getMuzzleFlashPosPath() {
        return this.muzzleFlashPosPath;
    }

    @Nullable
    public List<BedrockPart> getScopePosPath() {
        return this.scopePosPath;
    }

    @Nullable
    public List<BedrockPart> getRefitAttachmentViewPath(AttachmentType type) {
        return this.refitAttachmentViewPath.get(type);
    }

    @Nullable
    public ShellRender getShellRender(int index) {
        if (index < 0 || index >= this.shellRenderList.size()) {
            return null;
        }
        return this.shellRenderList.get(index);
    }

    @Nullable
    public BedrockPart getRootNode() {
        return this.root;
    }

    public boolean getRenderHand() {
        return this.renderHand;
    }

    public void setRenderHand(boolean renderHand) {
        this.renderHand = renderHand;
    }
}
