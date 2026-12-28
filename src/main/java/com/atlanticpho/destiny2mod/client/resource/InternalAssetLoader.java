package com.atlanticpho.destiny2mod.client.resource;

import com.atlanticpho.destiny2mod.client.animation.BedrockAnimationReader;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimation;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockModel;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BedrockModelPOJO;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BedrockVersion;
import com.google.gson.JsonIOException;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * 与 TACZ com.tacz.guns.client.resource.InternalAssetLoader 逐字一致。
 * 1.21.1 适配：Minecraft.getInstance().getResourceManager().openAsReader / open。
 */
public class InternalAssetLoader {
    public static final ResourceLocation MOUNTAINTOP_GRENADE_MODEL = ResourceLocation.parse("destiny2_gunpack:models/bedrock/mountaintop_grenade.json");
    public static final ResourceLocation DEFAULT_BULLET_TEXTURE = ResourceLocation.fromNamespaceAndPath("tacz", "textures/entity/basic_bullet.png");
    public static final ResourceLocation DEFAULT_BULLET_MODEL = ResourceLocation.fromNamespaceAndPath("tacz", "models/bedrock/basic_bullet.json");
    public static final ResourceLocation TARGET_MINECART_MODEL_LOCATION = ResourceLocation.fromNamespaceAndPath("tacz", "models/bedrock/target_minecart.json");
    public static final ResourceLocation TARGET_MINECART_TEXTURE_LOCATION = ResourceLocation.fromNamespaceAndPath("tacz", "textures/entity/target_minecart.png");
    public static final ResourceLocation ENTITY_EMPTY_TEXTURE = ResourceLocation.fromNamespaceAndPath("tacz", "textures/entity/empty.png");
    public static final ResourceLocation TARGET_MODEL_LOCATION = ResourceLocation.fromNamespaceAndPath("tacz", "models/bedrock/target.json");
    public static final ResourceLocation TARGET_TEXTURE_LOCATION = ResourceLocation.fromNamespaceAndPath("tacz", "textures/block/target.png");
    public static final ResourceLocation STATUE_MODEL_LOCATION = ResourceLocation.fromNamespaceAndPath("tacz", "models/bedrock/statue.json");
    public static final ResourceLocation STATUE_TEXTURE_LOCATION = ResourceLocation.fromNamespaceAndPath("tacz", "textures/block/statue.png");
    public static final ResourceLocation SMITH_TABLE_MODEL_LOCATION = ResourceLocation.fromNamespaceAndPath("tacz", "models/bedrock/gun_smith_table.json");
    public static final ResourceLocation SMITH_TABLE_TEXTURE_LOCATION = ResourceLocation.fromNamespaceAndPath("tacz", "textures/block/gun_smith_table.png");
    private static final ResourceLocation DEFAULT_PISTOL_ANIMATIONS_LOC = ResourceLocation.fromNamespaceAndPath("tacz", "animations/pistol_default.animation.json");
    private static final ResourceLocation DEFAULT_RIFLE_ANIMATIONS_LOC = ResourceLocation.fromNamespaceAndPath("tacz", "animations/rifle_default.animation.json");
    private static Map<ResourceLocation, BedrockModel> BEDROCK_MODELS = Map.of();
    private static List<ObjectAnimation> defaultPistolAnimations;
    private static List<ObjectAnimation> defaultRifleAnimations;

    public record Prepared(List<ObjectAnimation> pistol,List<ObjectAnimation> rifle,Map<ResourceLocation,BedrockModel> models){}
    public static Prepared prepare(ResourceManager manager,com.atlanticpho.destiny2mod.resource.CommonAssetsManager common) {
        var models=new java.util.LinkedHashMap<ResourceLocation,BedrockModel>();
        // The projectile uses the firing gun id, even if its display is in another pack.
        for(var gun:common.getAllGuns()){
            // GunItem also launches physical rounds for explosive launchers without a custom profile.
            var index=gun.getValue();
            if(index.getGunData().getGrenadeProfile()==null&&!"grenade_launcher".equals(index.getType())
                    &&!"rocket_launcher".equals(index.getType()))continue;
            var id=gun.getKey();
            var model=ResourceLocation.fromNamespaceAndPath(id.getNamespace(),"models/bedrock/"+id.getPath()+"_grenade.json");
            var source=manager.getResource(model);
            if(source.isPresent())models.put(model,loadBedrockModel(source.get(),model));
        }
        models.put(DEFAULT_BULLET_MODEL,loadBedrockModel(manager.getResource(DEFAULT_BULLET_MODEL).orElseThrow(),DEFAULT_BULLET_MODEL));
        return new Prepared(loadAnimations(manager,DEFAULT_PISTOL_ANIMATIONS_LOC),
            loadAnimations(manager,DEFAULT_RIFLE_ANIMATIONS_LOC),models);
    }
    public static void apply(Prepared value){
        defaultPistolAnimations=value.pistol();defaultRifleAnimations=value.rifle();BEDROCK_MODELS=value.models();
    }

    private static List<ObjectAnimation> loadAnimations(ResourceManager manager,ResourceLocation id) {
        try {
            var resource=manager.getResourceOrThrow(id);
            try(var reader=resource.openAsReader()){
                return "mod/destiny2mod".equals(resource.sourcePackId())
                    ? BedrockAnimationReader.readBundled(reader) : BedrockAnimationReader.read(reader);
            }
        } catch (IOException | com.google.gson.JsonParseException e) {
            throw new IllegalStateException("Cannot prepare default animation " + id, e);
        }
    }

    private static BedrockModel loadBedrockModel(net.minecraft.server.packs.resources.Resource resource,ResourceLocation location) {
        try (InputStream stream = resource.open()) {
            BedrockModelPOJO pojo = ClientAssetsManager.GSON.fromJson(new InputStreamReader(stream, StandardCharsets.UTF_8), BedrockModelPOJO.class);
            return new BedrockModel(pojo, BedrockVersion.NEW);
        } catch (JsonIOException | JsonSyntaxException | IOException e) {
            throw new IllegalStateException("Cannot prepare entity model "+location,e);
        }
    }

    public static List<ObjectAnimation> getDefaultPistolAnimations() {
        return defaultPistolAnimations;
    }

    public static List<ObjectAnimation> getDefaultRifleAnimations() {
        return defaultRifleAnimations;
    }

    public static Optional<BedrockModel> getBedrockModel(ResourceLocation location) {
        return Optional.ofNullable(BEDROCK_MODELS.get(location));
    }
}
