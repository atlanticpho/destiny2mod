package com.atlanticpho.destiny2mod.client.bedrock.pojo;

import com.google.gson.annotations.SerializedName;
import net.minecraft.core.Direction;

/** 与 TACZ com.tacz.guns.client.resource.pojo.model.FaceUVsItem 逐字一致。 */
public class FaceUVsItem {
    @SerializedName("down")
    private FaceItem down;
    @SerializedName("east")
    private FaceItem east;
    @SerializedName("north")
    private FaceItem north;
    @SerializedName("south")
    private FaceItem south;
    @SerializedName("up")
    private FaceItem up;
    @SerializedName("west")
    private FaceItem west;

    public static FaceUVsItem singleSouthFace() {
        FaceUVsItem faces = new FaceUVsItem();
        faces.north = FaceItem.EMPTY;
        faces.east = FaceItem.EMPTY;
        faces.west = FaceItem.EMPTY;
        faces.south = FaceItem.single16X();
        faces.up = FaceItem.EMPTY;
        faces.down = FaceItem.EMPTY;
        return faces;
    }

    public FaceItem getFace(Direction direction) {
        switch (direction) {
            case WEST: {
                return this.west == null ? FaceItem.EMPTY : this.west;
            }
            case EAST: {
                return this.east == null ? FaceItem.EMPTY : this.east;
            }
            case NORTH: {
                return this.north == null ? FaceItem.EMPTY : this.north;
            }
            case SOUTH: {
                return this.south == null ? FaceItem.EMPTY : this.south;
            }
            case DOWN: {
                return this.down == null ? FaceItem.EMPTY : this.down;
            }
        }
        return this.up == null ? FaceItem.EMPTY : this.up;
    }
}
