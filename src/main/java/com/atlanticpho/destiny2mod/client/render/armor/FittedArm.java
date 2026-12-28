package com.atlanticpho.destiny2mod.client.render.armor;
import com.atlanticpho.destiny2mod.client.render.FixedMesh;

import com.google.gson.JsonParser;
import com.atlanticpho.destiny2mod.resource.manager.PreparedContent;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.IOException;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.entity.player.PlayerModelPart;

/** A skin-mapped complement to a partial arm. Prepared alongside its owner, never an item batch. */
public final class FittedArm {
    private final boolean lower;
    private final FixedMesh[] variants = new FixedMesh[8];

    private FittedArm(boolean lower, float[] source) {
        this.lower = lower;
        for(int i=0;i<variants.length;i++) {
            boolean slim=(i&2)!=0;
            float[] data=bake(source,(i&1)!=0,slim,(i&4)!=0);
            variants[i]=slim?variants[i-2].withUV(data):FixedMesh.quads(data);
        }
    }

    private static final PreparedContent<FittedArm> GEOMETRY = new PreparedContent<>();

    static FittedArm prepare(Resource resource,int coverage,String key)throws IOException {
        PreparedContent.Decoder<FittedArm,IOException> read=()->{
            try(var reader=resource.openAsReader()){return decode(reader,coverage);}
        };
        return com.atlanticpho.destiny2mod.client.render.ModelBlocks.installed(resource)
            ?GEOMETRY.resolve(coverage+"/"+key,read):read.decode();
    }

    private static FittedArm decode(java.io.Reader reader, int coverage) {
        var root = JsonParser.parseReader(reader).getAsJsonObject();
        var segment = root.get("segment").getAsString();
        if (!(coverage == 1 && segment.equals("lower") || coverage == 2 && segment.equals("upper")))
            throw new IllegalArgumentException("Skin segment must complement a half arm");
        var array = root.getAsJsonArray("vertices");
        if (array.isEmpty() || array.size() % 32 != 0) throw new IllegalArgumentException("Invalid skin quads");
        float[] source = new float[array.size()];
        for(int i=0;i<source.length;i++)source[i]=array.get(i).getAsFloat();
        return new FittedArm(coverage == 1, source);
    }

    private static float[] bake(float[] source, boolean left, boolean slim, boolean sleeve) {
        int width = slim ? 3 : 4;
        int u = left ? (sleeve ? 48 : 32) : 40;
        int v = left ? 48 : (sleeve ? 32 : 16);
        float[] out=new float[slim?source.length/4:source.length];
        for(int i=0;i<source.length;i+=8){
            int j = left ? i / 32 * 32 + 24 - i % 32 : i;

            float column = source[j + 3], row = source[j + 4];
            // Side strips are depth, width, depth, width. The left net reverses the right.
            float s;
            int strip = (int)column;
            float across = column - strip;
            if (row < 4) {
                s = 4 + (strip - 1 + (left ? 1 - across : across)) * width;
            } else {
                if (left) {
                    if (strip != 3) strip = 2 - strip;
                    across = 1 - across;
                }
                s = switch (strip) {
                    case 0 -> 4 * across;
                    case 1 -> 4 + width * across;
                    case 2 -> 4 + width + 4 * across;
                    case 3 -> 8 + width + width * across;
                    default -> throw new AssertionError(strip);
                };
            }
            int uv=slim?i/4:i+3;
            out[uv]=(u+s)/64f;out[uv+1]=(v+row)/64f;
            if(slim)continue;
            float x=source[j],y=source[j+1],z=source[j+2];
            if(sleeve){x+=(x+.04f)*.105f;z*=1.105f;y=.25f+(y-.25f)*1.02f;}
            out[i]=left?-x:x;out[i+1]=y;out[i+2]=z;
            out[i + 5] = left ? -source[j + 5] : source[j + 5];
            out[i + 6] = source[j + 6];
            out[i + 7] = source[j + 7];
        }
        return out;
    }

    public static FittedArm select(ArmorArtAssets.Art chest, ArmorArtAssets.Art glove) {
        int coverage = (chest == null ? 0 : chest.armCoverage()) | (glove == null ? 0 : glove.armCoverage());
        if (coverage == 1 && chest != null) return chest.fittedArm();
        if (coverage == 2 && glove != null) return glove.fittedArm();
        return null;
    }

    public boolean lower() { return lower; }

    public void draw(AbstractClientPlayer player, boolean left, PoseStack pose, VertexConsumer out, int light) {
        int index = (left ? 1 : 0) | (player.getSkin().model() == PlayerSkin.Model.SLIM ? 2 : 0);
        int color=com.atlanticpho.destiny2mod.client.VoidCloakClient.visibleToViewer(player)
                ?com.atlanticpho.destiny2mod.client.VoidCloakClient.SKIN:-1;
        variants[index].draw(pose.last(),out,color,OverlayTexture.NO_OVERLAY,light);
        if (player.isModelPartShown(left ? PlayerModelPart.LEFT_SLEEVE : PlayerModelPart.RIGHT_SLEEVE))
            variants[index|4].draw(pose.last(),out,color,OverlayTexture.NO_OVERLAY,light);
    }
}
