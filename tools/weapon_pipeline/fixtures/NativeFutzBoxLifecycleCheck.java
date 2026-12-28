import com.atlanticpho.destiny2mod.client.sound.*;
import com.atlanticpho.destiny2mod.mixin.client.NativeSampleAccurateSoundMixin;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sound.sampled.AudioFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.*;
import net.minecraft.client.sounds.*;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public final class NativeFutzBoxLifecycleCheck {
    static NativeFutzBoxProfile profile;static ResourceLocation event;static int checks;
    static final Object mixin=new NativeSampleAccurateSoundMixin(){};
    static void require(boolean value,String message){if(!value)throw new AssertionError(message);checks++;}
    static void hook(String name,Class<?>[] types,Object... args)throws Exception{
        var method=NativeSampleAccurateSoundMixin.class.getDeclaredMethod(name,types);method.setAccessible(true);method.invoke(mixin,args);
    }
    static void stopAll()throws Exception{hook("destiny2mod$closeTailDecoders",new Class<?>[]{CallbackInfo.class},new CallbackInfo());}
    static void stop(NativeFutzBoxSound sound)throws Exception{hook("destiny2mod$stopTailDecoder",new Class<?>[]{SoundInstance.class,CallbackInfo.class},sound,new CallbackInfo());}
    static NativeFutzBoxSound sound(){return new NativeFutzBoxSound(Minecraft.getInstance().camera,event,1,1,96,profile);}
    static Sound asset(){return new Sound(event,1,1,1,null,true,false,96);}
    static final class Decoder implements AudioStream {
        final AtomicInteger closes=new AtomicInteger();final int rate;boolean throwClose;
        CountDownLatch reading,release;
        Decoder(){this(44100);}Decoder(int rate){this.rate=rate;}
        public AudioFormat getFormat(){return new AudioFormat(rate,16,1,true,false);}
        public ByteBuffer read(int size)throws IOException{
            if(reading!=null){reading.countDown();try{if(!release.await(5,TimeUnit.SECONDS))throw new IOException("Read latch timeout");}
                catch(InterruptedException e){throw new IOException(e);}}
            if(closes.get()!=0)throw new AssertionError("Decoder read after close");return ByteBuffer.allocate(size);
        }
        public void close()throws IOException{closes.incrementAndGet();if(throwClose)throw new IOException("fixture close failure");}
    }
    static void failed(CompletableFuture<?> future){try{future.join();throw new AssertionError("Cancelled decode was published");}catch(CompletionException|CancellationException expected){checks++;}}
    public static void main(String[] args)throws Exception{
        var json=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();profile=new NativeFutzBoxProfile(json);
        event=ResourceLocation.parse(json.getAsJsonArray("bindings").get(0).getAsJsonObject().get("event").getAsString());
        var pending=new SoundBufferLibrary();var one=sound();var result=one.getStream(pending,asset(),false);stop(one);
        var first=new Decoder();pending.decoded.complete(first);failed(result);require(first.closes.get()==1,"Single stop leaked delayed decoder");
        // Exceeds the diagnostic weak ring to prove it is not the ownership set.
        var decoders=new ArrayList<Decoder>();var futures=new ArrayList<CompletableFuture<AudioStream>>();var requests=new ArrayList<SoundBufferLibrary>();
        for(int i=0;i<80;i++){var request=new SoundBufferLibrary();requests.add(request);decoders.add(new Decoder());futures.add(sound().getStream(request,asset(),false));}
        stopAll();for(int i=0;i<80;i++){requests.get(i).decoded.complete(decoders.get(i));failed(futures.get(i));require(decoders.get(i).closes.get()==1,"stopAll lost pending voice outside weak ring");}
        var publishedRequest=new SoundBufferLibrary();var published=sound();var decoded=new Decoder();publishedRequest.decoded.complete(decoded);
        var ready=published.getStream(publishedRequest,asset(),false).join();stopAll();
        require(decoded.closes.get()==1&&ready.read(256)==null,"Published before attach leaked on stopAll");
        var singleRequest=new SoundBufferLibrary();var single=sound();var singleDecoded=new Decoder();singleRequest.decoded.complete(singleDecoded);
        var singleReady=single.getStream(singleRequest,asset(),false).join();stop(single);
        require(singleDecoded.closes.get()==1&&singleReady.read(256)==null,"Published single stop did not close stream");
        var normalRequest=new SoundBufferLibrary();var normal=sound();var normalDecoded=new Decoder();normalRequest.decoded.complete(normalDecoded);
        var normalReady=normal.getStream(normalRequest,asset(),false).join();require(normalReady.read(256).remaining()==256,"Normal attached PCM failed");
        normalReady.close();normalReady.close();stopAll();require(normalDecoded.closes.get()==1,"Normal host close lost ownership or closed twice");
        var brokenRequest=new SoundBufferLibrary();var broken=sound();var invalid=new Decoder(32000);brokenRequest.decoded.complete(invalid);
        failed(broken.getStream(brokenRequest,asset(),false));require(invalid.closes.get()==1,"Failed DSP constructor leaked decoder");
        var throwingRequest=new SoundBufferLibrary();var throwing=sound();var throwingDecoder=new Decoder();throwingDecoder.throwClose=true;throwingRequest.decoded.complete(throwingDecoder);
        var throwingReady=throwing.getStream(throwingRequest,asset(),false).join();stopAll();stopAll();throwingReady.close();
        require(throwingDecoder.closes.get()==1,"Throwing source.close retained ownership");
        // Stop must serialize with actual Stream.read, not race decoder.close.
        var blockingRequest=new SoundBufferLibrary();var blocking=sound();var blockingDecoder=new Decoder();
        blockingDecoder.reading=new CountDownLatch(1);blockingDecoder.release=new CountDownLatch(1);blockingRequest.decoded.complete(blockingDecoder);
        var blockingReady=blocking.getStream(blockingRequest,asset(),false).join();var pool=Executors.newFixedThreadPool(2);
        var reader=pool.submit(()->{try{return blockingReady.read(256);}catch(IOException e){throw new CompletionException(e);}});
        require(blockingDecoder.reading.await(5,TimeUnit.SECONDS),"PCM reader did not start");
        var stopper=pool.submit(()->blocking.setStop());Thread.sleep(30);require(!stopper.isDone()&&blockingDecoder.closes.get()==0,"Stop closed decoder during read");
        blockingDecoder.release.countDown();reader.get(5,TimeUnit.SECONDS);stopper.get(5,TimeUnit.SECONDS);pool.shutdown();
        require(blockingDecoder.closes.get()==1&&blockingReady.read(256)==null,"Reader cancellation failed to close");
        // Simultaneous publication/stopAll always leaves the source closed once.
        var workers=Executors.newFixedThreadPool(2);
        for(int i=0;i<100;i++){
            var request=new SoundBufferLibrary();var racing=sound();var raceFuture=racing.getStream(request,asset(),false);var source=new Decoder();
            var start=new CountDownLatch(1);var complete=workers.submit(()->{try{start.await();request.decoded.complete(source);}catch(InterruptedException e){throw new RuntimeException(e);}});
            var cancel=workers.submit(()->{try{start.await();stopAll();}catch(Exception e){throw new RuntimeException(e);}});
            start.countDown();complete.get(5,TimeUnit.SECONDS);cancel.get(5,TimeUnit.SECONDS);
            require(source.closes.get()==1,"Concurrent complete/stopAll leaked decoder");
            if(!raceFuture.isCompletedExceptionally())require(raceFuture.join().read(256)==null,"Cancelled published stream remained readable");
        }
        workers.shutdown();
        var channel=new ChannelAccess();var ordinary=sound();
        hook("destiny2mod$playlistPool",new Class<?>[]{ChannelAccess.class,com.mojang.blaze3d.audio.Library.Pool.class,SoundInstance.class},channel,com.mojang.blaze3d.audio.Library.Pool.STREAMING,ordinary);
        require(channel.pool==com.mojang.blaze3d.audio.Library.Pool.STATIC&&ordinary.staticPool(),"Tail consumed music streaming pool");
        System.out.println("PASS "+checks+" checks: delayed stop/stopAll, 80 pending sources, published-before-attach, normal close, constructor/close failure, read serialization, 100 publication races, effect source pool");
    }
}
