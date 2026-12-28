package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlClip;
import java.lang.reflect.InvocationTargetException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;

/** Offline comparison against the old prototype copy and whole-array decoder. */
public final class ReloadOwnershipChecks {
    public static void main(String[] args) throws Exception {
        var unpack=NativeControlClip.class.getDeclaredMethod("unpack",String.class,int.class,int.class,int.class,byte[].class);
        unpack.setAccessible(true);
        int decodes=0;
        for(int length:new int[]{0,1,2,1535,1536,1537,3072,99999,987654}){
            var bytes=ByteBuffer.allocate(length*4).order(ByteOrder.LITTLE_ENDIAN);
            for(int i=0;i<length;i++)bytes.putFloat((float)Math.sin(i));
            for(var encoder:List.of(Base64.getEncoder(),Base64.getEncoder().withoutPadding())){
                String source=encoder.encodeToString(bytes.array());
                float[] actual=(float[])unpack.invoke(null,source,length,1,1,new byte[8192]);
                bytes.rewind();
                for(float value:actual)if(Float.floatToRawIntBits(value)!=bytes.getInt())throw new AssertionError("float");
                if(bytes.hasRemaining())throw new AssertionError("short");
                decodes++;
            }
        }
        for(String bad:List.of("AAAA","AAAAAAA?","AA=A"+"AAAA".repeat(4095),"AACAfw==")){
            try{
                unpack.invoke(null,bad,Math.max(1,(bad.length()/16)*3),1,1,new byte[8192]);
                throw new AssertionError("accepted invalid input");
            }catch(InvocationTargetException expected){
                if(!(expected.getCause() instanceof IllegalArgumentException))throw expected;
            }
        }
        int clips=0,channels=0;
        try(var files=Files.walk(Path.of(args[0],"destiny2_gunpack","animations"))){
            for(var file:files.filter(p->p.toString().endsWith(".animation.json")).toList()){
                try(var reader=Files.newBufferedReader(file)){
                    for(var source:BedrockAnimationReader.read(reader)){
                        var ref=new ObjectAnimation(source);
                        var template=new ObjectAnimation.Template(source);
                        var instance=template.instantiate();
                        var other=template.instantiate();
                        if(!ref.name.equals(instance.name)||ref.playType!=instance.playType||
                                ref.getMaxEndTimeS()!=instance.getMaxEndTimeS()||
                                !List.copyOf(ref.getChannels().keySet()).equals(List.copyOf(instance.getChannels().keySet())))
                            throw new AssertionError(file);
                        if(ref.getSoundChannel()!=null&&(instance.getSoundChannel()==other.getSoundChannel()
                                ||ref.getSoundChannel().content!=instance.getSoundChannel().content))throw new AssertionError("sound");
                        for(var e:ref.getChannels().entrySet()){
                            var copy=instance.getChannels().get(e.getKey());
                            var next=other.getChannels().get(e.getKey());
                            if(copy==next||copy.size()!=e.getValue().size())throw new AssertionError("shared list");
                            for(int i=0;i<copy.size();i++){
                                var a=e.getValue().get(i);var b=copy.get(i);var c=next.get(i);
                                if(a.type!=b.type||a.content!=b.content||a.interpolator!=b.interpolator||
                                        b==c||b.getListeners()==c.getListeners()||!b.node.equals(a.node))throw new AssertionError("track");
                                float t=a.getEndTimeS()*0.375f;
                                if(!Arrays.equals(a.getResult(t),b.getResult(t)))throw new AssertionError("sample");
                                b.amplitude=0;
                                if(c.amplitude!=1)throw new AssertionError("state");
                                channels++;
                            }
                        }
                        clips++;
                    }
                }
            }
        }
        if(clips==0||channels==0)throw new AssertionError("no animations");
        System.out.println("PASS "+decodes+" decodes, "+clips+" clips, "+channels+" channels");
    }
}
