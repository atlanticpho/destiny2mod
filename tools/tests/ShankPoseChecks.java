package com.atlanticpho.destiny2mod.client.render.enemy;

import com.atlanticpho.destiny2mod.enemy.fallen.ShankPose;
import com.atlanticpho.destiny2mod.enemy.fallen.ShankEntity.Kind;
import com.atlanticpho.destiny2mod.enemy.fallen.CaptainRound;

import java.io.*;
import java.lang.reflect.Proxy;
import java.nio.file.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.joml.Matrix4f;

/** Offline replay of the production reader and palette writer. Output consists of
 * full 3x4 matrices, in source bone order, for the attached Python comparison. */
public final class ShankPoseChecks {
    private static void socket(ShankRenderer.Pose pose,ShankPose.Rig rig,Kind kind,CaptainRound round,
                               int node,float x,float y,float z){
        var v=pose.exit(kind,round,rig);
        var values=pose.rows;
        for(int axis=0;axis<3;axis++){
            int i=node*12+axis*4;
            float expected=values[i]*x+values[i+1]*y+values[i+2]*z+values[i+3];
            if(!(Math.abs(expected-v.get(axis))<1e-5))throw new AssertionError(kind+" socket "+axis);
        }
    }

    public static void main(String[] args)throws Exception{
        Path assets=Path.of(args[0]);
        var manager=(ResourceManager)Proxy.newProxyInstance(ResourceManager.class.getClassLoader(),
                new Class<?>[]{ResourceManager.class},(proxy,method,a)->{
                    if(method.getName().equals("open"))return Files.newInputStream(assets.resolve(((ResourceLocation)a[0]).getPath()));
                    throw new UnsupportedOperationException(method.toString());
                });
        for(String key:new String[]{"shank","heavy"}){
            var rig=ShankPose.Rig.load(manager,key);
            var pose=new ShankRenderer.Pose();
            int n=rig.parent().length;
            int[] pairs=new int[n*2];
            for(int i=0;i<n;i++){pairs[2*i]=i;pairs[2*i+1]=-1;}
            var identity=new Matrix4f();
            try(var out=new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(Path.of(args[1],key+".bin"))))){
                for(int clip=0;clip<5;clip++){
                    var src=rig.clips()[clip];
                    out.writeInt(src.source());out.writeInt(src.frames());
                    for(int frame=0;frame<src.frames();frame++){
                        pose.write(rig,pairs,identity,clip==4?0:clip,frame,clip==4?frame:-1);
                        for(int j=0;j<n*12;j++)out.writeFloat(pose.rows[j]);
                        if(key.equals("shank")){
                            socket(pose,rig,Kind.STANDARD,CaptainRound.SHANK,1,0,.824f,-.575f);
                            socket(pose,rig,Kind.TRACER,CaptainRound.TRACER,1,0,.825f,-.677f);
                            socket(pose,rig,Kind.REPEATER,CaptainRound.SHANK,7,0,.360929f,-.937909f);
                        }else{
                            socket(pose,rig,Kind.HEAVY,CaptainRound.HEAVY_LEFT,1,1.027610f,1.199281f,-1.628759f);
                            socket(pose,rig,Kind.HEAVY,CaptainRound.HEAVY_RIGHT,1,-1.021838f,1.199281f,-1.628759f);
                        }
                    }
                }
            }
        }
    }
}