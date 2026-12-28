package com.atlanticpho.destiny2mod.client.resource;

import com.atlanticpho.destiny2mod.api.client.animation.statemachine.AnimationStateMachine;
import com.atlanticpho.destiny2mod.api.client.other.GunModelTypeManager;
import com.atlanticpho.destiny2mod.api.item.gun.FireMode;
import com.atlanticpho.destiny2mod.client.animation.Animations;
import com.atlanticpho.destiny2mod.client.animation.AnimationController;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimation;
import com.atlanticpho.destiny2mod.client.animation.gltf.AnimationStructure;
import com.atlanticpho.destiny2mod.client.animation.statemachine.DefaultGunAnimationStateMachine;
import com.atlanticpho.destiny2mod.client.animation.statemachine.GunAnimationStateContext;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockGunModel;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BedrockModelPOJO;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BedrockVersion;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.ammo.AmmoParticle;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.AmmoCountStyle;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.ControllableData;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.DamageStyle;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.DefaultAnimationType;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.GunAmmo;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.GunDisplay;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.GunLod;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.GunTransform;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.LayerGunShow;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.MuzzleFlash;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.ShellEjection;
import com.atlanticpho.destiny2mod.resource.pojo.data.attachment.ZoomData;

import com.atlanticpho.destiny2mod.util.ColorHex;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.commands.arguments.ParticleArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.Nullable;

/**
 * 与 TACZ com.tacz.guns.client.resource.GunDisplayInstance 一致。
 * 裁剪：Lua 状态机 → DefaultGunAnimationStateMachine（TACZ default_state_machine.lua 的 Java 翻译）；stateMachineParam 保留 Map 透传。
 */
public class GunDisplayInstance {
    private String thirdPersonAnimation = "empty";
    private BedrockGunModel gunModel;
    @Nullable
    private Pair<BedrockGunModel, ResourceLocation> lodModel;
    private AnimationStateMachine<GunAnimationStateContext> animationStateMachine;
    @Nullable
    private Map<String, Object> stateMachineParam;
    @Nullable
    private ResourceLocation playerAnimator3rd = ResourceLocation.fromNamespaceAndPath("tacz", "rifle_default.player_animation");
    private Map<String, ResourceLocation> sounds;
    private GunTransform transform;
    private ResourceLocation modelTexture;
    private ResourceLocation slotTexture;
    private ResourceLocation hudTexture;
    @Nullable
    private ResourceLocation hudEmptyTexture;
    @Nullable
    private ShellEjection shellEjection;
    @Nullable
    private MuzzleFlash muzzleFlash;
    private LayerGunShow offhandShow;
    @Nullable
    private Int2ObjectArrayMap<LayerGunShow> hotbarShow;
    private float ironZoom;
    private com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.SourceZoom sourceZoom;
    public float getIronZoom(net.minecraft.world.item.ItemStack stack) {
        if (sourceZoom != null) return sourceZoom.resolve(stack);
        // Legacy displays store only the base multiplier. One zoom point = 0.1x here.
        float points = (float) com.atlanticpho.destiny2mod.workshop.WeaponMods.investment(stack, "3555269338");
        return points == 0 ? ironZoom : Math.clamp(ironZoom + points / 10f, 1f, 20f);
    }
    private float zoomModelFov;
    private com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.NativeHandFov nativeHandFov;
    public com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.NativeHandFov getNativeHandFov() { return nativeHandFov; }
    private boolean nativeScopeHidesHands;
    public boolean getNativeScopeHidesHands() { return nativeScopeHidesHands; }
    @Nullable
    private ZoomData zoomData;
    private boolean showCrosshair = false;
    @Nullable
    private ResourceLocation crosshairTexture;
    @Nullable
    private com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.CrosshairSet crosshairs;
    @Nullable
    private AmmoParticle particle;
    @Nullable
    private float[] tracerColor = null;
    private EnumMap<FireMode, ControllableData> controllableData;
    private AmmoCountStyle ammoCountStyle = AmmoCountStyle.NORMAL;
    private DamageStyle damageStyle = DamageStyle.PER_PROJECTILE;

    GunDisplayInstance(GunDisplay display) {
        this.checkTextureAndModel(display);
        this.checkLod(display);
        this.checkSlotTexture(display);
        this.checkHUDTexture(display);
        this.checkAnimation(display);
        this.sounds = display.getSounds();
        this.transform = display.getTransform();
        this.checkShellEjection(display);
        this.checkGunAmmo(display);
        this.checkMuzzleFlash(display);
        this.checkLayerGunShow(display);
        this.checkIronZoom(display);
        this.sourceZoom=display.getSourceZoom();

        this.checkTextShow(display);
        this.checkZoomModelFov(display);
        this.nativeHandFov = display.getNativeHandFov();
        this.nativeScopeHidesHands = display.getNativeScopeHidesHands();

        this.zoomData = display.getZoomData();
        this.showCrosshair = display.isShowCrosshair();
        this.crosshairTexture = display.getCrosshairTexture();
        this.crosshairs = display.getCrosshairs();
        this.controllableData = display.getControllableData();
        this.ammoCountStyle = display.getAmmoCountStyle();
        this.damageStyle = display.getDamageStyle();
    }

    public static GunDisplayInstance create(GunDisplay display) throws IllegalArgumentException {
        return new GunDisplayInstance(display);
    }

    private void checkIronZoom(GunDisplay display) {
        this.ironZoom = display.getIronZoom();
        if (this.ironZoom < 1.0f) {
            this.ironZoom = 1.0f;
        }
    }

    private void checkZoomModelFov(GunDisplay display) {
        this.zoomModelFov = display.getZoomModelFov();
        if (this.zoomModelFov > 70.0f) {
            this.zoomModelFov = 70.0f;
        }
    }

    private void checkTextShow(GunDisplay display) {
        Map<String, com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.TextShow> textShowMap = Maps.newHashMap();
        display.getTextShows().forEach((key, value) -> {
            if (StringUtils.isNotBlank(key)) {
                int color = ColorHex.colorTextToRbgInt(value.getColorText());
                value.setColorInt(color);
                textShowMap.put(key, value);
            }
        });
        this.gunModel.setTextShowList(textShowMap);
    }

    private void checkTextureAndModel(GunDisplay display) {
        String modelType = display.getModelType();
        BiFunction<BedrockModelPOJO, BedrockVersion, ? extends BedrockGunModel> constructor = GunModelTypeManager.getModelInstanceConstructor(modelType);
        ResourceLocation modelLocation = display.getModelLocation();
        Preconditions.checkArgument(modelLocation != null, "display object missing model field");
        BedrockModelPOJO modelPOJO = ClientAssetsManager.INSTANCE.getBedrockModelPOJO(modelLocation);
        Preconditions.checkArgument(modelPOJO != null, "there is no corresponding model file");
        ResourceLocation textureLocation = display.getModelTexture();
        Preconditions.checkArgument(textureLocation != null, "missing default texture");
        this.modelTexture = textureLocation;
        this.geoModelLocation = modelLocation;
        if (BedrockVersion.isLegacyVersion(modelPOJO) && modelPOJO.getGeometryModelLegacy() != null) {
            this.gunModel = constructor.apply(modelPOJO, BedrockVersion.LEGACY);
        }
        if (BedrockVersion.isNewVersion(modelPOJO) && modelPOJO.getGeometryModelNew() != null) {
            this.gunModel = constructor.apply(modelPOJO, BedrockVersion.NEW);
        }
        Preconditions.checkArgument(this.gunModel != null, "there is no model data in the model file");
    }

    private void checkLod(GunDisplay display) {
        GunLod gunLod = display.getGunLod();
        if (gunLod != null) {
            ResourceLocation texture = gunLod.getModelTexture();
            if (gunLod.getModelLocation() == null) {
                return;
            }
            if (texture == null) {
                return;
            }
            BedrockModelPOJO modelPOJO = ClientAssetsManager.INSTANCE.getBedrockModelPOJO(gunLod.getModelLocation());
            if (modelPOJO == null) {
                return;
            }
            if (BedrockVersion.isLegacyVersion(modelPOJO) && modelPOJO.getGeometryModelLegacy() != null) {
                this.lodModel = Pair.of(new BedrockGunModel(modelPOJO, BedrockVersion.LEGACY), texture);
            }
            if (BedrockVersion.isNewVersion(modelPOJO) && modelPOJO.getGeometryModelNew() != null) {
                this.lodModel = Pair.of(new BedrockGunModel(modelPOJO, BedrockVersion.NEW), texture);
            }
        }
    }

    private void checkAnimation(GunDisplay display) {
        AnimationController controller;
        ResourceLocation location = display.getAnimationLocation();
        if (location == null) {
            controller = new AnimationController(Lists.newArrayList(), this.gunModel);
        } else {
            AnimationStructure gltfAnimations = ClientAssetsManager.INSTANCE.getGltfAnimation(location);
            var animations = ClientAssetsManager.INSTANCE.getBedrockTemplates(location);
            if (animations != null) {
                controller = AnimationController.fromTemplates(animations, this.gunModel);
            } else if (gltfAnimations != null) {
                controller = Animations.createControllerFromGltf(gltfAnimations, this.gunModel);
            } else {
                throw new IllegalArgumentException("animation not found: " + location);
            }
            ResourceLocation defaultAnimation = display.getDefaultAnimation();
            if (defaultAnimation != null) {
                var defaults = ClientAssetsManager.INSTANCE.getBedrockTemplates(defaultAnimation);
                if (defaults == null) {
                    throw new IllegalArgumentException("animation not found: " + defaultAnimation);
                }
                for (var animation : defaults) {
                    controller.provideTemplateIfAbsent(animation);
                }
            } else {
                DefaultAnimationType defaultAnimationType = display.getDefaultAnimationType();
                if (defaultAnimationType != null) {
                    switch (defaultAnimationType) {
                        case RIFLE -> {
                            java.util.List<ObjectAnimation> rifleDefaults = InternalAssetLoader.getDefaultRifleAnimations();
                            if (rifleDefaults != null) {
                                for (ObjectAnimation animation : rifleDefaults) {
                                    controller.providePrototypeIfAbsent(animation.name, () -> new ObjectAnimation(animation));
                                }
                            }
                        }
                        case PISTOL -> {
                            java.util.List<ObjectAnimation> pistolDefaults = InternalAssetLoader.getDefaultPistolAnimations();
                            if (pistolDefaults != null) {
                                for (ObjectAnimation animation : pistolDefaults) {
                                    controller.providePrototypeIfAbsent(animation.name, () -> new ObjectAnimation(animation));
                                }
                            }
                        }
                    }
                }
            }
        }
        // 按显示配置的 state_machine 路径选择 Java 状态机（Lua 裁剪后的分发；未注册回退默认 rifle）
        String smLocation = display.getStateMachineLocation() != null ? display.getStateMachineLocation().toString() : null;
        this.animationStateMachine = com.atlanticpho.destiny2mod.client.animation.statemachine.GunAnimationStateMachines
            .create(smLocation, controller);
        Map<String, Object> params = display.getStateMachineParam();
        if (params != null) {
            this.stateMachineParam = params;
        }
        if (StringUtils.isNotBlank(display.getThirdPersonAnimation())) {
            this.thirdPersonAnimation = display.getThirdPersonAnimation();
        }
        if (display.getPlayerAnimator3rd() != null) {
            this.playerAnimator3rd = display.getPlayerAnimator3rd();
        }
    }



    private void checkSlotTexture(GunDisplay display) {
        this.slotTexture = Objects.requireNonNullElseGet(display.getSlotTextureLocation(), MissingTextureAtlasSprite::getLocation);
    }

    private void checkHUDTexture(GunDisplay display) {
        this.hudTexture = Objects.requireNonNullElseGet(display.getHudTextureLocation(), MissingTextureAtlasSprite::getLocation);
        this.hudEmptyTexture = display.getHudEmptyTextureLocation();
    }

    private void checkShellEjection(GunDisplay display) {
        this.shellEjection = display.getShellEjection();
    }

    private void checkGunAmmo(GunDisplay display) {
        AmmoParticle particle;
        GunAmmo displayGunAmmo = display.getGunAmmo();
        if (displayGunAmmo == null) {
            return;
        }
        String tracerColorText = displayGunAmmo.getTracerColor();
        if (StringUtils.isNotBlank(tracerColorText)) {
            this.tracerColor = ColorHex.colorTextToRbgFloatArray(tracerColorText);
        }
        if ((particle = displayGunAmmo.getParticle()) != null) {
            String name = particle.getName();
            if (StringUtils.isNotBlank(name)) {

                Preconditions.checkArgument(particle.getCount() > 0, "particle count must be greater than 0");
                Preconditions.checkArgument(particle.getLifeTime() > 0, "particle life time must be greater than 0");
                this.particle = particle;
            }
        }
    }

    private void checkMuzzleFlash(GunDisplay display) {
        this.muzzleFlash = display.getMuzzleFlash();
        if (this.muzzleFlash != null && this.muzzleFlash.getTexture() == null) {
            this.muzzleFlash = null;
        }
    }

    private void checkLayerGunShow(GunDisplay display) {
        Map<String, LayerGunShow> show;
        this.offhandShow = display.getOffhandShow();
        if (this.offhandShow == null) {
            this.offhandShow = new LayerGunShow();
        }
        if ((show = display.getHotbarShow()) == null || show.isEmpty()) {
            return;
        }
        this.hotbarShow = new Int2ObjectArrayMap<>();
        for (String key : show.keySet()) {
            try {
                this.hotbarShow.put(Integer.parseInt(key), show.get(key));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("index number is error: " + key);
            }
        }
    }

    public BedrockGunModel getGunModel() {
        return this.gunModel;
    }

    @Nullable
    public Pair<BedrockGunModel, ResourceLocation> getLodModel() {
        return this.lodModel;
    }

    public AnimationStateMachine<GunAnimationStateContext> getAnimationStateMachine() {
        return this.animationStateMachine;
    }

    @Nullable
    public Map<String, Object> getStateMachineParam() {
        return this.stateMachineParam;
    }

    @Nullable
    public ResourceLocation getSounds(String name) {
        return this.sounds.get(name);
    }

    public GunTransform getTransform() {
        return this.transform;
    }

    public ResourceLocation getSlotTexture() {
        return this.slotTexture;
    }

    public ResourceLocation getHUDTexture() {
        return this.hudTexture;
    }

    @Nullable
    public ResourceLocation getHudEmptyTexture() {
        return this.hudEmptyTexture;
    }

    public ResourceLocation getModelTexture() {
        // Skin selection requires an ItemStack. Shared display metadata remains factory-only.
        return this.modelTexture;
    }

    private ResourceLocation geoModelLocation;

    /** geo 模型位置（皮肤合成读取模型 UV 用）。 */
    public ResourceLocation getGeoLocation() {
        return this.geoModelLocation;
    }

    /** 原厂基准贴图（不经皮肤后缀），皮肤管理用。 */
    public ResourceLocation getBaseModelTexture() {
        return this.modelTexture;
    }

    public String getThirdPersonAnimation() {
        return this.thirdPersonAnimation;
    }

    @Nullable
    public ShellEjection getShellEjection() {
        return this.shellEjection;
    }

    @Nullable
    public float[] getTracerColor() {
        return this.tracerColor;
    }

    @Nullable
    public AmmoParticle getParticle() {
        return this.particle;
    }

    @Nullable
    public MuzzleFlash getMuzzleFlash() {
        return this.muzzleFlash;
    }

    public LayerGunShow getOffhandShow() {
        return this.offhandShow;
    }

    @Nullable
    public Int2ObjectArrayMap<LayerGunShow> getHotbarShow() {
        return this.hotbarShow;
    }

    public float getIronZoom() {
        return this.ironZoom;
    }

    public float getZoomModelFov() {
        return this.zoomModelFov;
    }

    @Nullable
    public ZoomData getZoomData() {
        return this.zoomData;
    }

    public boolean isShowCrosshair() {
        return this.showCrosshair;
    }

    /** 准星纹理；null = 未指定，用默认准星样式（dot_1.png）。 */
    @Nullable
    public ResourceLocation getCrosshairTexture() {
        return this.crosshairTexture;
    }

    @Nullable
    public com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.CrosshairSet getCrosshairs() {
        return crosshairs;
    }

    @Nullable
    public ResourceLocation getPlayerAnimator3rd() {
        return this.playerAnimator3rd;
    }

    public EnumMap<FireMode, ControllableData> getControllableData() {
        return this.controllableData;
    }

    public AmmoCountStyle getAmmoCountStyle() {
        return this.ammoCountStyle;
    }

    public DamageStyle getDamageStyle() {
        return this.damageStyle;
    }
}
