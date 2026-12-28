package com.atlanticpho.destiny2mod.client.resource.index;

import com.atlanticpho.destiny2mod.client.resource.ClientAssetsManager;
import com.atlanticpho.destiny2mod.client.resource.GunDisplayInstance;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.GunDisplay;
import com.atlanticpho.destiny2mod.resource.CommonAssetsManager;
import com.atlanticpho.destiny2mod.resource.ICommonResourceProvider;
import com.atlanticpho.destiny2mod.resource.pojo.GunIndexPOJO;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.google.common.base.Preconditions;
import net.minecraft.resources.ResourceLocation;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;

/** 与 TACZ com.tacz.guns.client.resource.index.ClientGunIndex 逐字一致。 */
public class ClientGunIndex {
    private String name;
    private GunData gunData;
    private String type;
    private String itemType;
    private GunDisplayInstance display;

    private ClientGunIndex() {
    }

    public static ClientGunIndex getInstance(GunIndexPOJO gunIndexPOJO) throws IllegalArgumentException {
        return getInstance(gunIndexPOJO, CommonAssetsManager.clientResources());
    }

    public static ClientGunIndex getInstance(GunIndexPOJO gunIndexPOJO, ICommonResourceProvider resources) throws IllegalArgumentException {
        return getInstance(gunIndexPOJO, resources, null);
    }

    public static ClientGunIndex getInstance(GunIndexPOJO gunIndexPOJO, ICommonResourceProvider resources,
                                             GunDisplayInstance prepared) {
        ClientGunIndex index = new ClientGunIndex();
        ClientGunIndex.checkIndex(gunIndexPOJO, index);
        GunDisplay display = prepared == null ? checkDisplay(gunIndexPOJO) : null;
        ClientGunIndex.checkData(gunIndexPOJO, index, resources);
        ClientGunIndex.checkName(gunIndexPOJO, index);
        index.display = prepared != null ? prepared : GunDisplayInstance.create(display);
        return index;
    }

    private static void checkIndex(GunIndexPOJO gunIndexPOJO, ClientGunIndex index) {
        Preconditions.checkArgument(gunIndexPOJO != null, "index object file is empty");
        Preconditions.checkArgument(StringUtils.isNoneBlank(gunIndexPOJO.getType()), "index object missing type field");
        index.type = gunIndexPOJO.getType();
        index.itemType = gunIndexPOJO.getItemType();
    }

    private static void checkName(GunIndexPOJO gunIndexPOJO, ClientGunIndex index) {
        index.name = gunIndexPOJO.getName();
        if (StringUtils.isBlank(index.name)) {
            index.name = "custom.tacz.error.no_name";
        }
    }

    private static void checkData(GunIndexPOJO gunIndexPOJO, ClientGunIndex index, ICommonResourceProvider resources) {
        ResourceLocation pojoData = gunIndexPOJO.getData();
        Preconditions.checkArgument(pojoData != null, "index object missing pojoData field");
        GunData data = resources.getGunData(pojoData);
        Preconditions.checkArgument(data != null, "there is no corresponding data file");
        index.gunData = data;
    }

    @NotNull
    private static GunDisplay checkDisplay(GunIndexPOJO gunIndexPOJO) {
        ResourceLocation pojoDisplay = gunIndexPOJO.getDisplay();
        Preconditions.checkArgument(pojoDisplay != null, "index object missing display field");
        GunDisplay display = ClientAssetsManager.INSTANCE.getGunDisplay(pojoDisplay);
        Preconditions.checkArgument(display != null, "there is no corresponding display file");
        return display;
    }

    public String getType() {
        return this.type;
    }

    public String getItemType() {
        return this.itemType;
    }

    public String getName() {
        return this.name;
    }

    public GunData getGunData() {
        return this.gunData;
    }

    public GunDisplayInstance getDefaultDisplay() {
        return this.display;
    }
}
