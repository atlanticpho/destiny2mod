package com.atlanticpho.destiny2mod.enemy.fallen;

import java.io.*;
import java.nio.file.*;
import org.joml.Matrix4f;

/** Verify in-place interpolation and replay original skin matrices through the actual draw palette. */
public class CaptainPoseChecks {
    public static void main(String[] args) throws Exception {
        String species=args.length>2?args[2]:"captain";
        FallenAssets.registerSpecies(species);
        var bank=FallenAssets.bank(species);
        var reference=new FallenPoseMixer();var scratch=new FallenPoseMixer();
        double now=0;int frames=0;float delta=0;
        for(int pass=0;pass<2;pass++)for(var clip:bank.clips().entrySet()){
            var data=clip.getValue();
            long start=(long)now;
            for(int k=0;k<(pass==0?data.frames().length*2:4);k++){
                double time=k/60d;
                int n=bank.names().length;
                var input=new float[n][];
                for(int i=0;i<n;i++)input[i]=data.bone(i,time);
                var expected=reference.sample(clip.getKey(),start,now,input,6);
                var test=scratch.sampleCaptain(clip.getKey(),start,now,data,time,n,6,false);
                for(int i=0;i<n;i++)for(int j=0;j<6;j++)
                    delta=Math.max(delta,Math.abs(expected[i][j]-test[i][j]));
                frames++;now+=1.0/3;
            }
        }
        if(delta!=0)throw new AssertionError(delta);
        System.out.println("poses="+frames+" clips="+bank.clips().size()+" maxDelta="+delta);

        var cls=Class.forName("com.atlanticpho.destiny2mod.client.render.enemy.CaptainMesh$Pose");
        var ctor=cls.getDeclaredConstructor(String.class);ctor.setAccessible(true);
        var pose=ctor.newInstance(species);
        var field=cls.getDeclaredField("skin");field.setAccessible(true);
        var matrices=(Matrix4f[])field.get(pose);
        var result=cls.getDeclaredField("rows");result.setAccessible(true);
        var write=cls.getDeclaredMethod("writePalette",int[].class,Matrix4f.class);write.setAccessible(true);
        var identity=new Matrix4f();
        try(var stream=new DataInputStream(new BufferedInputStream(Files.newInputStream(Path.of(args[0]))));
            var out=new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(Path.of(args[1]))))){
            int count=stream.readInt();var pairs=new int[2*stream.readInt()];
            for(int i=0;i<pairs.length;i++)pairs[i]=stream.readInt();
            for(int i=0;i<count;i++){
                for(var matrix:matrices){
                    float a=stream.readFloat(),b=stream.readFloat(),c=stream.readFloat(),d=stream.readFloat();
                    float e=stream.readFloat(),f=stream.readFloat(),g=stream.readFloat(),h=stream.readFloat();
                    float j=stream.readFloat(),k=stream.readFloat(),l=stream.readFloat(),m=stream.readFloat();
                    matrix.set(a,e,j,0,b,f,k,0,c,g,l,0,d,h,m,1);
                }
                write.invoke(pose,pairs,identity);
                var row=(float[])result.get(pose);
                for(int n=0;n<pairs.length*6;n++)out.writeFloat(row[n]);
            }
        }
    }
}
