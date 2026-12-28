package com.atlanticpho.destiny2mod.building.door;

import java.io.*;
import java.util.Base64;
import java.util.zip.InflaterInputStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

public enum DoorType {
    // Generated profiles begin
    S("cabin", 5, 4, 1.52f, 1.64f,
            "eNrt00EKwCAMBMC0QQoazf9/2zUHEUmLYG9VcJFRctCoihExg8WJOHTbg1FVqhtUTXpLiGswC88YxhoIxVtwljJvRCjTgkVkyQJW0SIjyi/t6ztdel+vX17N67+hT+1Ib/tPz9oNep4xew=="),
    M("service", 3, 4, 1.52f, 1.64f,
            "eNrj5wcCVjBi5B8ibDDFzsrPygtl86Oy2ZHY/Lz8zKxc/BDEy0ccm4Efgnh5iGRzgdHAskl0M6lhghyeCDZm+EPjhX8IpitkNgClox99"),
    W("wide", 9, 4, 1.8f, 1.8f,
            "eNrt1ssSgyAMBdCgUmx88P9/2xCRMmr1im7aaRbCjEcFhID3y+BYWuq0dOSLTBdLV8WKKTMpEMOASR+9aL4i6ro+Ik5M6K8b5TJsGyMmjL9Rw5Cx6+HMTN/3a+Myw6YV01Sennr/IS9NzYym2zChcXYMczKEGFJDuZmbORl5K7VSZoZ9o4ZzM4UY7aAaaYZp9w2JITFG77C058hUW4Y+GScmDOaDhvmpUqMD9TYjYqaubxq7MNRxrNiVYcSkyt+UjuHev0D+6Zm54UtNnKvInIfWDrQGkbUM5AQkt0A5Csh1SM6Eci+Sw0/tBcieguxNvxB3nTf42hnprvNY2fnwBS88Y/E="),
    HA("split", 21, 10, 2.32f, 2.32f,
            "eNrt2rEKwzAQRMFt1Kjx//9tQjAhAUGKNNIyU75OqLHvdF0AAAAAwH4i7h5Hprh5TNIVxzNOceuYLG7u5DhecRbFZHHOk+O446yJyeKcJ8fxjrMkJotznhzHR5ziljFZ3NzJcXzFKW4Yk8XNiaIoiqL4Z/TJsX/s+/b2e3VA7JszFM6C+uZ1hTPVvrl34W6ib39UuOPr2ywXxr73DB7hHBABAAAAAPjlAVOhrl4="),
    HB("lift", 21, 10, 2.85f, 2.85f,
            "eNrt2sEJgDAQRUELEOy/W6+SkyBJ9rszHTx2RYy5LgAAAAAAAHg6R4oUTXeMFGUURa9ik6LoVXxflDK4zkUpq/ixqODgFNVfxRlFewenqP4qLitaNjhF9VdRkaL1D5ciRYoUKVLkDavI14SiPl/lzoKcQDolbl7kj5iiqUUp3GcILYr2vyL36xQBAAAAAADATjfnvN1/"),
    G("base", 31, 13, 2.85f, 2.85f,
            "eNrt3EEKg0AMBdAsKi22Ze5/2+4qiMnQRWksL9sPLnxEcZxMxMgrItYiXqbxGOXV6/hWxpe1jJc6fo5v1r2Oo8qvEUiQIEGCBAkSJEiQIEGCBAkSJEiQIEGCBAkSJEiQIEGCBAkSJEiQIEGCBAkSJEiQIEGCBAkSJD8geewLCRIkSLqTxL6QIEHyGcnxcw0JEiQbyXGMpC9J2kRIkCCZxUiakhw3ERIkSDaS4xhJX5KsiZAgQTKLkXQlSZoICRIkb5IkRoIECZLTkiSvGiRIkCBBggQJEiRIkCDxqYgECRKL8xbnkSDxo7cRie0QSJDYWtePxAZUJEgMM/QjMfKDBInx0X4khqyRIHFgBxIkUxKHPyFBguR0JNlNQ4IECRIkSJAgQYIECRIkSJAgQYIECRIkSJAgQYIECRIkSJAgQYIECRIkSJAgQYIECRIkSJAgQfLnJC+Hrnd2"),
    R("tunnel", 33, 21, 4.6f, 4.6f,
            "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");
    // Generated profiles end

    public final String id;
    public final int width, height;
    public final float opening, closing;
    private final byte[] masks;
    private final int openTicks;
    DoorType(String id,int width,int height,float opening,float closing,String compressed) {
        this.id=id;
        this.width=width;
        this.height=height;
        this.opening=opening;
        this.closing=closing;
        openTicks=(int)Math.ceil(opening*20);
        int size=(openTicks+2+(int)Math.ceil(closing*20))*width*height;
        try (var stream=new InflaterInputStream(new ByteArrayInputStream(Base64.getDecoder().decode(compressed)))) {
            masks=new byte[size];
            stream.readNBytes(masks,0,size);
        } catch(IOException e) { throw new UncheckedIOException(e); }
    }
    public String kit() { return "cabal_"+id+"_kit"; }
    int ticks(boolean opening) { return opening?openTicks:(int)Math.ceil(closing*20); }
    int mask(int x,int y,boolean opening,int age) {
        if (Math.abs(x)>width/2 || y<0 || y>=height) return 0;
        int sample=(opening?0:openTicks+1)+Math.clamp(age,0,ticks(opening));
        return masks[(sample*height+y)*width+x+width/2];
    }
    public boolean cell(int x,int y) {
        return mask(x,y,true,0)!=0 || (x==0 && y==0);
    }
    AABB area(BlockPos center, Direction face,double depth) {
        double x=face.getAxis()==Direction.Axis.Z?width/2.0:depth;
        double z=face.getAxis()==Direction.Axis.X?width/2.0:depth;
        return new AABB(center.getX()+.5-x,center.getY(),center.getZ()+.5-z,
                center.getX()+.5+x,center.getY()+height,center.getZ()+.5+z);
    }
}
