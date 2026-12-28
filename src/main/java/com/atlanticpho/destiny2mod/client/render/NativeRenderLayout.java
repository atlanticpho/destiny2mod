package com.atlanticpho.destiny2mod.client.render;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.nio.charset.StandardCharsets;

/** Resolve the compiled types stored by an installed runtime before the first render.
 * Class loading is owned by the mod loader. Static initialization and all actual
 * actors, work clocks, voices and graphics buffers retain their ordinary owners. */
public final class NativeRenderLayout {
    @Target(ElementType.TYPE)
    @Retention(RetentionPolicy.CLASS)
    @interface Root {
        String catalog() default "";
        /** Include instance method operands of runtime-owned field types. */
        boolean instanceMethods() default false;
    }

    /** Direct runtime types of the actual world/hand submission callback. */
    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.CLASS)
    @interface FrameEntry {}

    private static final ClassValue<Boolean> LINKED = new ClassValue<>() {
        @Override protected Boolean computeValue(Class<?> root) {
            String name = root.getName().substring(root.getPackageName().length() + 1);
            String path = "/META-INF/destiny2mod/render-layouts/" + name + ".txt";
            try (var input = root.getResourceAsStream(path)) {
                if (input == null) throw new IllegalStateException("Missing compiled render layout " + path);
                var reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
                for (String type; (type = reader.readLine()) != null;) {
                    Class.forName(type, false, root.getClassLoader());
                }
                return true;
            } catch (IOException | ClassNotFoundException ex) {
                throw new IllegalStateException("Cannot resolve compiled render layout " + path, ex);
            }
        }
    };

    static void link(Class<?> root) { LINKED.get(root); }

    // Class names hold no resource generation, world, actor or GPU state.
    // JVM classes remain valid when the selected skill or world changes.
    private static final java.util.Map<Long,LoadPlan> equipped = new java.util.LinkedHashMap<>();
    private static boolean selectionChanged=true;
    public static void requestEquippedPreparation(){selectionChanged=true;}
    private static final class LoadPlan implements Runnable {
        final java.util.Set<String> roots=new java.util.LinkedHashSet<>();
        boolean submitted;
        @Override public void run(){
            try{
                var types=new java.util.LinkedHashSet<String>();
                for(var root:roots){
                    String path="/META-INF/destiny2mod/render-layouts/"+root+".txt";
                    try(var layout=NativeRenderLayout.class.getResourceAsStream(path)){
                        if(layout==null)throw new IOException("Missing selected runtime layout "+root);
                        var names=new BufferedReader(new InputStreamReader(layout,StandardCharsets.UTF_8));
                        for(String type;(type=names.readLine())!=null;)types.add(type);
                    }
                }
                for(String type:types)Class.forName(type,false,NativeRenderLayout.class.getClassLoader());
            }catch(IOException|ClassNotFoundException|LinkageError failure){
                net.minecraft.client.Minecraft.getInstance().execute(()->{
                    throw new IllegalStateException("Cannot load selected skill runtime",failure);
                });
            }
        }
    }
    /** Read compiled ownership metadata during installation, never at F/draw. */
    static void installEquippedLayouts() throws IOException {
        if(!equipped.isEmpty())return;
        String directory="/META-INF/destiny2mod/render-layouts/";
        try(var input=NativeRenderLayout.class.getResourceAsStream(directory+"equipped.tsv")){
            if(input==null)throw new IOException("Missing compiled skill runtime ownership index");
            var reader=new BufferedReader(new InputStreamReader(input,StandardCharsets.UTF_8));
            for(String row;(row=reader.readLine())!=null;){
                var fields=row.split("\t");long inventory=Long.parseLong(fields[0]);
                var plan=equipped.computeIfAbsent(inventory,unused->new LoadPlan());
                plan.roots.add(fields[1]);

            }
        }
    }
    /** Called after authoritative loadout packets for the tick. No joining,
     * fake cast, or admission condition is added to the actual skill. */
    public static void prepareEquipped() {
        if(!selectionChanged||equipped.isEmpty())return;
        var client=com.atlanticpho.destiny2mod.client.GuardianSkillClient.elementalLoadout;
        var choices=com.atlanticpho.destiny2mod.client.GuardianSkillClient.loadout;
        if(client==null||choices==null||client.guardianClass().ordinal()!=choices.guardianClass())return;
        selectionChanged=false;
        var entry=com.atlanticpho.destiny2mod.ability.NativeSuperAnimations.selected(client.guardianClass(),client.element(),choices.superType());
        long inventory=entry!=null?entry.inventoryHash():client.element()==com.atlanticpho.destiny2mod.ability.GuardianElement.ARC
            ?com.atlanticpho.destiny2mod.ability.ArcSuperSelection.inventory(client.guardianClass(),choices.superType()):0;
        var plan=equipped.get(inventory);
        if(plan!=null&&!plan.submitted){plan.submitted=true;net.minecraft.Util.backgroundExecutor().execute(plan);}
    }

    private NativeRenderLayout() {}
}
