package com.atlanticpho.destiny2mod.resource.pojo.data.attachment;

import com.google.gson.annotations.SerializedName;

/** 与 TACZ com.tacz.guns.resource.pojo.data.attachment.ZoomData 一致。 */
public class ZoomData {
    @SerializedName("zoom")
    private float[] zoom;

    public float at(int index){
        return zoom==null||zoom.length==0?1f:zoom[Math.floorMod(index,zoom.length)];
    }
    public float[] getZoom() {
        return this.zoom;
    }
}
