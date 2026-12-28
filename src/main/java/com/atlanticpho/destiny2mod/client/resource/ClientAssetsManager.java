package com.atlanticpho.destiny2mod.client.resource;

import com.atlanticpho.destiny2mod.resource.manager.ResourceNumbers;

import com.atlanticpho.destiny2mod.client.animation.gltf.AnimationStructure;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimation;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BedrockModelPOJO;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.CubesItem;
import com.atlanticpho.destiny2mod.client.resource.manager.DisplayManager;
import com.atlanticpho.destiny2mod.client.resource.manager.BedrockAnimationManager;
import com.atlanticpho.destiny2mod.client.resource.manager.GltfManager;
import com.atlanticpho.destiny2mod.client.resource.manager.PackInfoManager;
import com.atlanticpho.destiny2mod.client.resource.pojo.CommonTransformObject;
import com.atlanticpho.destiny2mod.client.resource.pojo.PackInfo;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.ammo.AmmoDisplay;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.attachment.AttachmentDisplay;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.block.BlockDisplay;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.GunDisplay;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.ReticleProgram;
import com.atlanticpho.destiny2mod.client.resource.serialize.ItemStackSerializer;
import com.atlanticpho.destiny2mod.client.resource.serialize.Vector3fSerializer;
import com.atlanticpho.destiny2mod.resource.manager.JsonDataManager;
import com.atlanticpho.destiny2mod.resource.manager.StreamingJsonDataManager;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;

/**
 * 与 TACZ com.tacz.guns.client.resource.ClientAssetsManager 一致。
 * 裁剪：ScriptManager/Lua 脚本（状态机改用 DefaultGunAnimationStateMachine，不再加载 Lua）。
 * 1.21.1 适配：reloadResourcePacks()；无 @OnlyIn(Dist.CLIENT)。
 */
public enum ClientAssetsManager {
    INSTANCE;

    public static final Gson GSON;
    private DisplayManager<GunDisplay> gunDisplay;
    private JsonDataManager<ReticleProgram> reticlePrograms;
    private DisplayManager<AmmoDisplay> ammoDisplay;
    private DisplayManager<AttachmentDisplay> attachmentDisplay;
    private JsonDataManager<BlockDisplay> blockDisplay;
    private StreamingJsonDataManager<BedrockModelPOJO> bedrockModel;
    private BedrockAnimationManager bedrockAnimation;
    private GltfManager gltfAnimation;
    private PackInfoManager packInfo;
    private List<PreparableReloadListener> listeners;

    public void reloadAndRegister(Consumer<PreparableReloadListener> register) {
        if (this.listeners == null) {
            this.listeners = new ArrayList<>();
            this.reticlePrograms = this.register(new DisplayManager<>(ReticleProgram.class, GSON, "reticle_programs", "ReticleProgramLoader"));
            this.gunDisplay = new DisplayManager<>(GunDisplay.class, GSON, "display/guns", "GunDisplayLoader");
            this.ammoDisplay = new DisplayManager<>(AmmoDisplay.class, GSON, "display/ammo", "AmmoDisplayLoader");
            this.attachmentDisplay = new DisplayManager<>(AttachmentDisplay.class, GSON, "display/attachments", "AttachmentDisplayLoader");
            this.bedrockAnimation = new BedrockAnimationManager();
            this.gltfAnimation = new GltfManager();
            this.listeners.add(DisplayManager.slotDisplays(gunDisplay, ammoDisplay, attachmentDisplay, bedrockAnimation, gltfAnimation));
            this.blockDisplay = this.register(new DisplayManager<>(BlockDisplay.class, GSON, "display/blocks", "BlockDisplayLoader"));
            var geometry = ResourceNumbers.vectors(GSON.newBuilder()).create();
            this.bedrockModel = this.register(new StreamingJsonDataManager<BedrockModelPOJO>(
                    reader -> geometry.fromJson(reader, BedrockModelPOJO.class),
                    FileToIdConverter.json("geo_models"), "BedrockModelLoader", true) {
                @Override protected BedrockModelPOJO decode(net.minecraft.server.packs.resources.Resource resource,
                                                             java.io.Reader reader) {
                    BedrockModelPOJO model;
                    if ("mod/destiny2mod".equals(resource.sourcePackId())) {
                        var input = new com.atlanticpho.destiny2mod.resource.manager.GeometryReader(reader);
                        model = geometry.fromJson(input, BedrockModelPOJO.class);
                        try {
                            if (input.peek() != com.google.gson.stream.JsonToken.END_DOCUMENT)
                                throw new com.google.gson.JsonSyntaxException("Trailing geometry data");
                        } catch (java.io.IOException e) { throw new com.google.gson.JsonParseException(e); }
                    } else model = super.decode(resource,reader);
                    if (model != null) model.prepareGeometry();
                    return model;
                }
            });

            this.packInfo = this.register(new PackInfoManager());
        }
        this.listeners.forEach(register);
    }

    private <T extends PreparableReloadListener> T register(T listener) {
        this.listeners.add(listener);
        return listener;
    }

    @Nullable
    public GunDisplay getGunDisplay(ResourceLocation id) {
        return this.gunDisplay.getData(id);
    }

    @Nullable
    public ReticleProgram getReticleProgram(ResourceLocation id) {
        return this.reticlePrograms == null ? null : this.reticlePrograms.getData(id);
    }

    public Set<Map.Entry<ResourceLocation, GunDisplay>> getGunDisplays() {
        return this.gunDisplay.getAllData().entrySet();
    }

    @Nullable
    public AttachmentDisplay getAttachmentDisplay(ResourceLocation id) {
        return this.attachmentDisplay.getData(id);
    }

    @Nullable
    public AmmoDisplay getAmmoDisplay(ResourceLocation id) {
        return this.ammoDisplay.getData(id);
    }

    @Nullable
    public BlockDisplay getBlockDisplay(ResourceLocation id) {
        return this.blockDisplay.getData(id);
    }

    @Nullable
    public BedrockModelPOJO getBedrockModelPOJO(ResourceLocation id) {
        return this.bedrockModel.getData(id);
    }

    @Nullable
    public List<ObjectAnimation> getBedrockAnimations(ResourceLocation id) {
        var templates = bedrockAnimation.getData(id);
        return templates == null ? null : templates.stream().map(ObjectAnimation.Template::instantiate).toList();
    }

    @Nullable
    List<ObjectAnimation.Template> getBedrockTemplates(ResourceLocation id) {
        return bedrockAnimation.getData(id);
    }



    @Nullable
    public AnimationStructure getGltfAnimation(ResourceLocation id) {
        return this.gltfAnimation.getGltfAnimation(id);
    }

    @Nullable
    public PackInfo getPackInfo(String namespace) {
        return this.packInfo.getData(namespace);
    }

    @Nullable
    public PackInfo getPackInfo(@Nullable ResourceLocation namespace) {
        if (namespace == null) {
            return null;
        }
        return this.packInfo.getData(namespace.getNamespace());
    }

    /** 重载全部枪包。裁剪：CommonAssetsManager 服务端部分不移植，仅客户端索引重载。 */
    public static void reloadAllPack() {
        try {
            Minecraft.getInstance().reloadResourcePacks();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    static {
        GSON = new GsonBuilder()
            .setLenient()
            .registerTypeAdapterFactory(new com.atlanticpho.destiny2mod.util.CaseInsensitiveEnumTypeAdapterFactory())
            .registerTypeAdapter(ResourceLocation.class, new ResourceLocation.Serializer())
            .registerTypeAdapter(CubesItem.class, new CubesItem.Deserializer())
            .registerTypeAdapter(Vector3f.class, new Vector3fSerializer())
            .registerTypeAdapter(CommonTransformObject.class, new CommonTransformObject.Serializer())
            .registerTypeAdapter(ItemStack.class, new ItemStackSerializer())
            .registerTypeAdapter(ItemTransforms.class, new ItemTransforms.Deserializer())
            .registerTypeAdapter(ItemTransform.class, new ItemTransform.Deserializer())
            .create();
    }
}
