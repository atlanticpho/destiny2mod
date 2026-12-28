package com.atlanticpho.destiny2mod.client.animation;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/** Run in a fresh JVM with the processed assets directory as argument. */
public final class GuardianMotionReloadChecks {
    private static final ResourceLocation ID=ResourceLocation.parse("destiny2mod:guardian_animations/reload_probe.json");

    private static ResourceManager pack(AtomicInteger opens,byte[]... versions){
        return (ResourceManager)Proxy.newProxyInstance(ResourceManager.class.getClassLoader(),new Class<?>[]{ResourceManager.class},
            (proxy,method,args)->{
                if(!method.getName().equals("listResources")||!"guardian_animations".equals(args[0]))
                    throw new AssertionError(method);
                if(versions.length==0)return Map.of();
                return Map.of(ID,new Resource(null,()->{
                    int version=Math.min(opens.getAndIncrement(),versions.length-1);
                    return new ByteArrayInputStream(versions[version]){
                        @Override public byte[] readAllBytes(){throw new AssertionError("whole-file allocation");}
                    };
                }));
            });
    }

    public static void main(String[] args)throws Exception {
        var root=Path.of(args[0],"destiny2mod","guardian_animations");
        try(var files=Files.walk(root)){
            var paths=files.filter(p->p.toString().endsWith(".json")).sorted().limit(3).toList();
            byte[] first=Files.readAllBytes(paths.get(0));
            byte[] second=Files.readAllBytes(paths.get(1));
            byte[] third=Files.readAllBytes(paths.get(2));
            var owner=GuardianMotionClips.INSTANCE;
            var count=new AtomicInteger();
            var base=pack(count,first);
            var original=owner.prepare(base,null);
            var clip=original.get("reload_probe");
            if(clip==null||count.get()!=1)throw new AssertionError("cold stream");
            owner.apply(original,base,null);
            if(owner.prepare(base,null).get("reload_probe")!=clip||count.get()!=2)
                throw new AssertionError("unchanged pose");
            // The second open returns a different payload. Cache the decoded
            // stream under its own identity, never under the probe identity.
            var changed=new AtomicInteger();
            var replacement=owner.prepare(pack(changed,second,third),null).get("reload_probe");
            if(replacement==null||replacement==clip||changed.get()!=2||GuardianMotionClips.get("reload_probe")!=clip)
                throw new AssertionError("changed stream or premature publication");
            var replay=new AtomicInteger();
            if(owner.prepare(pack(replay,third),null).get("reload_probe")!=replacement||replay.get()!=1)
                throw new AssertionError("wrong decoded identity");
            if(owner.prepare(pack(new AtomicInteger(),second),null).get("reload_probe")==replacement)
                throw new AssertionError("probe identity polluted");
            var removed=pack(new AtomicInteger());
            owner.apply(owner.prepare(removed,null),removed,null);
            if(GuardianMotionClips.get("reload_probe")!=null)throw new AssertionError("removed pose retained");
            System.out.println("PASS cold, reuse, changed second open, isolated publish, removal, no readAllBytes");
        }
    }
}
