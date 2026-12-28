package com.atlanticpho.destiny2mod.client.resource.pojo.display.gun;

import com.atlanticpho.destiny2mod.api.item.gun.FireMode;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.IDisplay;
import com.google.common.collect.Maps;
import com.atlanticpho.destiny2mod.resource.pojo.data.attachment.ZoomData;
import com.google.gson.annotations.SerializedName;
import java.util.EnumMap;
import java.util.Map;
import com.atlanticpho.destiny2mod.sound.SoundManager;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

/** 与 TACZ com.tacz.guns.client.resource.pojo.display.gun.GunDisplay 逐字一致。 */
public class GunDisplay implements IDisplay {
    @SerializedName("model_type")
    private String modelType = "default";
    @SerializedName("model")
    private ResourceLocation modelLocation;
    @SerializedName("texture")
    private ResourceLocation modelTexture;
    @SerializedName("iron_zoom")
    private float ironZoom = 1.2f;
    @SerializedName("source_zoom")
    private SourceZoom sourceZoom;
    public SourceZoom getSourceZoom() { return sourceZoom; }
    @SerializedName("zoom_model_fov")
    private float zoomModelFov = 70.0f;
    @SerializedName("native_hand_fov")
    private NativeHandFov nativeHandFov;
    public NativeHandFov getNativeHandFov() { return nativeHandFov; }
    @SerializedName("native_scope_hides_hands")
    private boolean nativeScopeHidesHands;
    public boolean getNativeScopeHidesHands() { return nativeScopeHidesHands; }
    @SerializedName("zoom")
    private ZoomData zoomData;
    @Nullable
    @SerializedName("lod")
    private GunLod gunLod;
    @Nullable
    @SerializedName("hud")
    private ResourceLocation hudTextureLocation;
    @Nullable
    @SerializedName("hud_empty")
    private ResourceLocation hudEmptyTextureLocation;
    @Nullable
    @SerializedName("slot")
    private ResourceLocation slotTextureLocation;
    @SerializedName("ammo_count_style")
    @NotNull
    private AmmoCountStyle ammoCountStyle = AmmoCountStyle.NORMAL;
    @SerializedName("damage_style")
    @NotNull
    private DamageStyle damageStyle = DamageStyle.PER_PROJECTILE;
    @Nullable
    @SerializedName("third_person_animation")
    private String thirdPersonAnimation;
    @Nullable
    @SerializedName("animation")
    private ResourceLocation animationLocation;
    @Nullable
    @SerializedName("state_machine")
    private ResourceLocation stateMachineLocation;
    @Nullable
    @SerializedName("state_machine_param")
    private Map<String, Object> stateMachineParam = null;
    @Nullable
    @SerializedName("use_default_animation")
    private DefaultAnimationType defaultAnimationType;
    @Nullable
    @SerializedName("default_animation")
    private ResourceLocation defaultAnimation = null;
    @Nullable
    @SerializedName("player_animator_3rd")
    private ResourceLocation playerAnimator3rd;
    @Nullable
    @SerializedName("sounds")
    private Map<String, ResourceLocation> sounds;
    @Nullable
    @SerializedName("transform")
    private GunTransform transform;
    @Nullable
    @SerializedName("shell")
    private ShellEjection shellEjection;
    @Nullable
    @SerializedName("ammo")
    private com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.GunAmmo gunAmmo;
    @Nullable
    @SerializedName("muzzle_flash")
    private MuzzleFlash muzzleFlash;
    @SerializedName("offhand_show")
    private LayerGunShow offhandShow = new LayerGunShow();
    @Nullable
    @SerializedName("hotbar_show")
    private Map<String, LayerGunShow> hotbarShow = null;
    @SerializedName("text_show")
    private Map<String, TextShow> textShows = Maps.newHashMap();
    @SerializedName("show_crosshair")
    private boolean showCrosshair = false;
    @Nullable
    @SerializedName("crosshair")
    private ResourceLocation crosshairTexture;
    @Nullable
    @SerializedName("crosshairs")
    private CrosshairSet crosshairs;
    @SerializedName("controllable")
    private EnumMap<FireMode, ControllableData> controllableData = Maps.newEnumMap(FireMode.class);

    public String getModelType() {
        return this.modelType;
    }

    public ResourceLocation getModelLocation() {
        return this.modelLocation;
    }

    public ResourceLocation getModelTexture() {
        return this.modelTexture;
    }

    @Nullable
    public GunLod getGunLod() {
        return this.gunLod;
    }

    @Nullable
    public ResourceLocation getHudTextureLocation() {
        return this.hudTextureLocation;
    }

    @Nullable
    public ResourceLocation getHudEmptyTextureLocation() {
        return this.hudEmptyTextureLocation;
    }

    @Nullable
    public ResourceLocation getSlotTextureLocation() {
        return this.slotTextureLocation;
    }

    @Nullable
    public ResourceLocation getAnimationLocation() {
        return this.animationLocation;
    }

    @Nullable
    public ResourceLocation getStateMachineLocation() {
        return this.stateMachineLocation;
    }

    @Nullable
    public Map<String, Object> getStateMachineParam() {
        return this.stateMachineParam;
    }

    @Nullable
    public DefaultAnimationType getDefaultAnimationType() {
        return this.defaultAnimationType;
    }

    @Nullable
    public ResourceLocation getDefaultAnimation() {
        return this.defaultAnimation;
    }

    @Nullable
    public ResourceLocation getPlayerAnimator3rd() {
        return this.playerAnimator3rd;
    }

    @Nullable
    public String getThirdPersonAnimation() {
        return this.thirdPersonAnimation;
    }

    @Nullable
    public Map<String, ResourceLocation> getSounds() {
        return this.sounds;
    }

    @Nullable
    public GunTransform getTransform() {
        return this.transform;
    }

    @Nullable
    public ShellEjection getShellEjection() {
        return this.shellEjection;
    }

    @Nullable
    public GunAmmo getGunAmmo() {
        return this.gunAmmo;
    }

    @Nullable
    public MuzzleFlash getMuzzleFlash() {
        return this.muzzleFlash;
    }

    public LayerGunShow getOffhandShow() {
        return this.offhandShow;
    }

    @Nullable
    public Map<String, LayerGunShow> getHotbarShow() {
        return this.hotbarShow;
    }

    public float getIronZoom() {
        return this.ironZoom;
    }

    public ZoomData getZoomData() {
        return this.zoomData;
    }

    public float getZoomModelFov() {
        return this.zoomModelFov;
    }

    public Map<String, TextShow> getTextShows() {
        return this.textShows;
    }

    public boolean isShowCrosshair() {
        return this.showCrosshair;
    }

    /** 准星纹理（display 配置 crosshair 字段）；null = 用默认准星样式。 */
    @Nullable
    public ResourceLocation getCrosshairTexture() {
        return this.crosshairTexture;
    }

    @Nullable
    public CrosshairSet getCrosshairs() { return crosshairs; }

    public EnumMap<FireMode, ControllableData> getControllableData() {
        return this.controllableData;
    }

    @NotNull
    public AmmoCountStyle getAmmoCountStyle() {
        return this.ammoCountStyle;
    }

    @NotNull
    public DamageStyle getDamageStyle() {
        return this.damageStyle;
    }

    @Override
    public void init() {
        if (nativeHandFov != null) nativeHandFov.prepareFocus();
        if (transform == null || transform.getScale() == null) transform = GunTransform.getDefault();
        if (sounds == null || sounds.isEmpty()) sounds = Map.of();
        else {
            sounds.putIfAbsent(SoundManager.DRY_FIRE_SOUND, ResourceLocation.fromNamespaceAndPath("tacz", SoundManager.DRY_FIRE_SOUND));
            sounds.putIfAbsent(SoundManager.FIRE_SELECT, ResourceLocation.fromNamespaceAndPath("tacz", SoundManager.FIRE_SELECT));
            sounds.putIfAbsent(SoundManager.HEAD_HIT_SOUND, ResourceLocation.fromNamespaceAndPath("tacz", SoundManager.HEAD_HIT_SOUND));
            sounds.putIfAbsent(SoundManager.FLESH_HIT_SOUND, ResourceLocation.fromNamespaceAndPath("tacz", SoundManager.FLESH_HIT_SOUND));
            sounds.putIfAbsent(SoundManager.KILL_SOUND, ResourceLocation.fromNamespaceAndPath("tacz", SoundManager.KILL_SOUND));
            sounds.putIfAbsent(SoundManager.MELEE_BAYONET, ResourceLocation.fromNamespaceAndPath("tacz", "melee_bayonet/melee_bayonet_01"));
            sounds.putIfAbsent(SoundManager.MELEE_STOCK, ResourceLocation.fromNamespaceAndPath("tacz", "melee_stock/melee_stock_01"));
            sounds.putIfAbsent(SoundManager.MELEE_PUSH, ResourceLocation.fromNamespaceAndPath("tacz", "melee_stock/melee_stock_02"));
            sounds = java.util.Collections.unmodifiableMap(sounds);
        }
        var particle=gunAmmo==null?null:gunAmmo.getParticle();
        if(particle!=null&&org.apache.commons.lang3.StringUtils.isNotBlank(particle.getName()))
            particle.setParticleOptions(com.atlanticpho.destiny2mod.util.ParticleParser.parseParticle(particle.getName()));
        // 与 TACZ 逐字一致：display JSON 的纹理路径为无前缀 ResourceLocation（如 gun/uv/sweetbusiness），
        // 用 converter.idToFile()（= 加 textures/ 前缀 + .png）转为可加载的纹理路径。
        // 注意：TACZ 用的是 idToFile（m_245698_，加前缀），不是 fileToId（去前缀）——后者会截断无前缀路径。
        if (this.modelTexture != null) {
            this.modelTexture = converter.idToFile(this.modelTexture);
        }
        if (this.hudTextureLocation != null) {
            this.hudTextureLocation = converter.idToFile(this.hudTextureLocation);
        }
        if (this.hudEmptyTextureLocation != null) {
            this.hudEmptyTextureLocation = converter.idToFile(this.hudEmptyTextureLocation);
        }
        if (this.slotTextureLocation != null) {
            this.slotTextureLocation = converter.idToFile(this.slotTextureLocation);
        }
        if (this.crosshairTexture != null) {
            this.crosshairTexture = converter.idToFile(this.crosshairTexture);
        }
        if (this.crosshairs != null) this.crosshairs.init();
        if (this.gunLod != null && this.gunLod.modelTexture != null) {
            this.gunLod.modelTexture = converter.idToFile(this.gunLod.modelTexture);
        }
        if (this.muzzleFlash != null && this.muzzleFlash.texture != null) {
            this.muzzleFlash.texture = converter.idToFile(this.muzzleFlash.texture);
        }
    }
}
