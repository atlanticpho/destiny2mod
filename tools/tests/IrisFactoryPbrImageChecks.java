package com.atlanticpho.destiny2mod.client.compat;

import com.atlanticpho.destiny2mod.client.render.PreparedTextureImages;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.platform.NativeImage;

/** Iris retains material/holder boundaries; original image behavior is checked
 * by PreparedTextureImageChecks against the shared production CPU owner. */
public final class IrisFactoryPbrImageChecks {
    private static int checks;
    private static boolean absentIrisChecked;
    private static final ResourceLocation C=id("textures/factory.png"),N=id("textures/factory_n.png"),S=id("textures/factory_s.png");
    private static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("test",path);}
    private static void check(boolean yes,String why){checks++;if(!yes)throw new AssertionError(why);}
    private static PreparedTextureImages.Scope images(IrisFactoryPbrImages.Scope scope)throws Exception{
        var field=scope.getClass().getDeclaredField("images");field.setAccessible(true);return (PreparedTextureImages.Scope)field.get(scope);
    }
    private static Object pending(IrisFactoryPbrImages.Scope scope,ResourceLocation path)throws Exception{
        var shared=images(scope);var map=shared.getClass().getDeclaredField("images");map.setAccessible(true);
        Object slot=((Map<?,?>)map.get(shared)).get(path);var field=slot.getClass().getDeclaredField("ready");field.setAccessible(true);
        var decoded=((java.util.concurrent.CompletableFuture<?>)field.get(slot)).join();var image=decoded.getClass().getDeclaredMethod("image");image.setAccessible(true);return image.invoke(decoded);
    }
    private static void closed(NativeImage image){try{image.getPixelRGBA(0,0);throw new AssertionError("unused image still allocated");}catch(IllegalStateException expected){checks++;}}
    private static void gates()throws Exception{
        var resources=new PreparedTextureImageChecks.Resources(Map.of());var jobs=new AtomicInteger();Executor forbidden=task->{jobs.incrementAndGet();throw new AssertionError("ineligible submit");};
        check(IrisFactoryPbrImages.forMaterial(resources,N,S,N,false,false,forbidden)==null,"no active material");
        check(IrisFactoryPbrImages.forMaterial(resources,N,S,N,true,true,forbidden)==null,"dynamic material unchanged");
        check(IrisFactoryPbrImages.forMaterial(resources,N,S,S,true,false,forbidden)==null,"normal source mismatch");
        check(IrisFactoryPbrImages.forRegistration(resources,C,N,S,N,true,false,true,false,forbidden)==null,"no PBR consumer");
        check(IrisFactoryPbrImages.forRegistration(resources,C,N,S,N,true,true,false,false,forbidden)==null,"non-world stage");
        check(IrisFactoryPbrImages.forRegistration(resources,C,N,S,N,false,true,true,false,forbidden)==null,"no material registration");
        check(IrisFactoryPbrImages.forRegistration(resources,C,N,S,N,true,true,true,true,forbidden)==null,"dynamic registration unchanged");
        check(IrisFactoryPbrImages.forRegistration(resources,C,N,S,S,true,true,true,false,forbidden)==null,"registration source mismatch");
        check(jobs.get()==0&&resources.opens.get()==0,"ineligible paths perform zero tasks and resource opens");
    }
    private static void sharedCnsOwnership()throws Exception{
        var document=PreparedTextureImageChecks.document(BufferedImage.TYPE_INT_ARGB,"{\"texture\":{\"blur\":true,\"clamp\":false}}");
        var resources=new PreparedTextureImageChecks.Resources(Map.of(C,document,N,document,S,document));var jobs=new AtomicInteger();Executor executor=task->{jobs.incrementAndGet();task.run();};
        try(var outer=PreparedTextureImages.prepare(resources,executor,C)){
            try(var scope=IrisFactoryPbrImages.forRegistration(resources,C,N,S,N,true,true,true,false,executor)){
                check(jobs.get()==3&&resources.opens.get()==3,"Iris CNS borrows outer C and submits only N/S");
                check(IrisFactoryPbrImages.reusesRegistration(resources,C),"NS original loader recognizes registration parent");
                check(!IrisFactoryPbrImages.reusesRegistration(new PreparedTextureImageChecks.Resources(resources.documents),C),"registration reuse requires exact resource manager");
                check(!IrisFactoryPbrImages.reusesRegistration(resources,N),"other base cannot borrow this material");
                Object n=pending(scope,N),s=pending(scope,S);
                try(var child=IrisFactoryPbrImages.forMaterial(resources,N,S,N,true,false,executor)){
                    check(jobs.get()==3,"nested companion scope does not resubmit prepared N/S");
                }
                check(PreparedTextureImageChecks.Access.pixels(n).getWidth()==3&&PreparedTextureImageChecks.Access.pixels(s).getWidth()==3,"borrowed child cannot close parent N/S");
                for(var path:List.of(C,N,S)){
                    var accepted=PreparedTextureImages.take(resources,path);PreparedTextureImageChecks.Access.valid(accepted);
                    check(images(scope).handedOff(path),"Iris logs actual shared handoff");
                    check(PreparedTextureImages.take(resources,path)==null,"Iris channel transfers only once");
                    PreparedTextureImageChecks.Access.close(accepted);
                }
                check(outer.handedOff(C),"outer C owner records its borrowed transfer");
            }
            check(PreparedTextureImages.take(resources,C)==null,"borrowed completed C cannot transfer twice after restore");
        }
        check(PreparedTextureImages.take(resources,N)==null&&!IrisFactoryPbrImages.reusesRegistration(resources,C),"both scope owners retired");
    }
    private static void failedCAndRegistration()throws Exception{
        var document=PreparedTextureImageChecks.document(BufferedImage.TYPE_INT_ARGB,null);
        var resources=new PreparedTextureImageChecks.Resources(Map.of(N,document,S,document));resources.failed=C;resources.runtime=new IllegalArgumentException("source C failure");
        try(var scope=IrisFactoryPbrImages.forRegistration(resources,C,N,S,N,true,true,true,false,Runnable::run)){
            var n=PreparedTextureImageChecks.Access.pixels(pending(scope,N));var s=PreparedTextureImageChecks.Access.pixels(pending(scope,S));
            try{PreparedTextureImages.take(resources,C);throw new AssertionError("source C failure hidden");}catch(IllegalArgumentException expected){check(expected==resources.runtime,"original source C failure identity");}
            check(!images(scope).handedOff(C),"failed C not reported as transferred");scope.close();closed(n);closed(s);
        }
        var ordinary=new PreparedTextureImageChecks.Resources(Map.of(C,document,N,document,S,document));
        try(var scope=IrisFactoryPbrImages.forRegistration(ordinary,C,N,S,N,true,true,true,false,Runnable::run)){
            var manager=new TextureManager(ordinary);var input=new SimpleTexture(C);
            scope.registered(manager,C,input);
            var byPath=TextureManager.class.getDeclaredField("byPath");byPath.setAccessible(true);
            @SuppressWarnings("unchecked") var stored=(Map<ResourceLocation,AbstractTexture>)byPath.get(manager);stored.put(C,new SimpleTexture(id("textures/placeholder.png")));
            scope.registered(manager,C,input);
            var id=AbstractTexture.class.getDeclaredField("id");id.setAccessible(true);check(id.getInt(input)==-1,"unregistered/replaced input never gets an ID or holder");
        }
    }
    private static void absentIris()throws Exception{
        try{Class.forName("net.irisshaders.iris.api.v0.IrisApi",false,IrisFactoryPbrImageChecks.class.getClassLoader());}
        catch(ClassNotFoundException absent){
            var resources=new PreparedTextureImageChecks.Resources(Map.of());
            check(IrisFactoryPbrImages.beginRegistration(resources,null)==null,"absent Iris returns before material/optional API");
            check(resources.opens.get()==0,"absent Iris opens no image");absentIrisChecked=true;
        }
    }
    public static void main(String[] args)throws Exception{
        absentIris();gates();sharedCnsOwnership();failedCAndRegistration();
        System.out.println("IrisFactoryPbrImageChecks PASS checks="+checks+" shared_CPU_owner=true actual_iris_absent_gate="+absentIrisChecked+" actual_GL_upload=false actual_mixin_transformation=false");
    }
}
