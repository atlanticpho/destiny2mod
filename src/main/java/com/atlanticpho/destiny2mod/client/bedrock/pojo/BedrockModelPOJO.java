package com.atlanticpho.destiny2mod.client.bedrock.pojo;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import javax.annotation.Nullable;

/** 与 TACZ com.tacz.guns.client.resource.pojo.model.BedrockModelPOJO 逐字一致。 */
public class BedrockModelPOJO {
    @SerializedName("format_version")
    private String formatVersion;
    @SerializedName("geometry.model")
    @Nullable
    private GeometryModelLegacy geometryModelLegacy;
    @SerializedName("minecraft:geometry")
    @Nullable
    private List<GeometryModelNew> geometryModelNew;

    public void prepareGeometry() {
        if (geometryModelNew != null && !geometryModelNew.isEmpty() && formatVersion != null
                && BedrockVersion.isNewVersion(this) && geometryModelNew.getFirst() != null) {
            geometryModelNew.getFirst().preparePolygons();
        }
    }

    public String getFormatVersion() {
        return this.formatVersion;
    }

    @Nullable
    public GeometryModelLegacy getGeometryModelLegacy() {
        return this.geometryModelLegacy;
    }

    @Nullable
    public GeometryModelNew getGeometryModelNew() {
        if (this.geometryModelNew == null || this.geometryModelNew.isEmpty()) {
            return null;
        }
        return this.geometryModelNew.get(0);
    }
}
