package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.other.KeepingItemRenderer;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.compat.IrisFactoryPbrImages;
import com.atlanticpho.destiny2mod.client.resource.GunDisplayInstance;
import com.atlanticpho.destiny2mod.client.skin.ClientSkinManager;
import com.atlanticpho.destiny2mod.client.skin.GunSkins;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.network.WeaponResourceOwnersPacket;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.lang.ref.ReferenceQueue;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/** Carried content owns residency preparation before selection. Resource
 * generations own shared materials; world/display owners own private atlases.
 * Independent geometry and texture inputs do not wait for one whole batch. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class WeaponResourcePreparation {
    private record Content(ResourceLocation gun,ResourceLocation base,ResourceLocation geometry,String shader,ResourceLocation source,boolean previewShell){}
    private record Owner(String weapon,Object item,Content content,ItemDisplayContext view){}
    private record EffectKey(ResourceLocation gun,long skill){}
    private record Upload(java.util.function.BooleanSupplier ready,Runnable submit){}
    private static final ReferenceQueue<Object> PREVIEWS=new ReferenceQueue<>();
    private static final class PreviewOwner extends WeakReference<Object> {
        final int hash;Owner key;
        PreviewOwner(Object owner){super(owner,PREVIEWS);hash=System.identityHashCode(owner);}
        @Override public int hashCode(){return hash;}
        @Override public boolean equals(Object value){return this==value||value instanceof PreviewOwner other&&get()!=null&&get()==other.get();}
    }
    private static final Map<Content,Material> MATERIALS=new LinkedHashMap<>();
    private static final Map<Owner,Instance> INSTANCES=new LinkedHashMap<>();
    private static final Map<EffectKey,EffectResidency> EFFECTS=new LinkedHashMap<>();
    private static ResourceManager resources;
    private static Object world;
    private static long generation=-1,ownershipRevision;
    private static boolean inventoryDirty=true;
    private static final java.util.BitSet changedSlots=new java.util.BitSet();
    private record Carried(String id,CarriedDye dye){}
    private static final Map<Integer,Carried> carried=new HashMap<>();
    private static void slotChanged(net.minecraft.world.entity.player.Inventory inventory,int index){
        if(index>=0&&index<inventory.getContainerSize()&&(index<inventory.items.size()||
                index>=inventory.items.size()+inventory.armor.size())
                &&(carried.containsKey(index)||IGun.getIGunOrNull(inventory.getItem(index))!=null))changedSlots.set(index);
    }
    public static void containerChanged(int container,int slot,boolean full){
        var player=Minecraft.getInstance().player;
        if(player==null||inventoryDirty)return;
        var inventory=player.getInventory();
        if(container==-2&&!full){slotChanged(inventory,slot);return;}
        var menu=container==0?player.inventoryMenu:player.containerMenu;
        if(menu.containerId!=container)return;
        if(full){
            for(var entry:menu.slots)if(entry.container==inventory)slotChanged(inventory,entry.getContainerSlot());
        }else if(slot>=0&&slot<menu.slots.size()){
            var entry=menu.getSlot(slot);
            if(entry.container==inventory)slotChanged(inventory,entry.getContainerSlot());
        }
    }
    // Mirrors only unfinished requests, preserving the admission order of each queue.
    private static final Set<Material> pendingMaterials=new LinkedHashSet<>();
    private static final Set<Instance> pendingInstances=new LinkedHashSet<>();
    private static final Set<EffectResidency> pendingEffects=new LinkedHashSet<>();
    private static boolean idle(){
        return pendingMaterials.isEmpty()&&pendingInstances.isEmpty()&&pendingEffects.isEmpty();
    }
    private static WeaponResourceOwnersPacket ownership;
    private static Set<String> physicalOwners=Set.of();
    // Primary and independent forward plates share geometry and shader identity.
    private record CarriedDye(ResourceLocation geometry,String shader){}
    private static final Set<CarriedDye> carriedDyes=new HashSet<>();
    private static boolean matches(Content key,ClientSkinManager.Request dye){
        return dye.geometry()!=null&&dye.geometry().equals(key.geometry)&&key.shader.equals(dye.shader());
    }
    public static boolean usesDye(ClientSkinManager.Request dye){
        if(dye.geometry()==null)return false;
        if(holds(KeepingItemRenderer.getRenderer().getCurrentItem(),dye))return true;
        if(carriedDyes.contains(new CarriedDye(dye.geometry(),dye.shader())))return true;
        for(var instance:INSTANCES.values()){
            if(!matches(instance.material.key,dye)||instance.closed)continue;
            // Do not retire preparatory transfers, kept hand or a live remote hand.
            if(!instance.ready||instance==selected)return true;
            var viewer=instance.displayOwner.get();
            if(viewer instanceof net.minecraft.world.entity.LivingEntity entity&&!entity.isRemoved()){
                if(holds(entity.getMainHandItem(),dye)||holds(entity.getOffhandItem(),dye))return true;
            }
        }
        for(var m:MATERIALS.values())if(!m.closed&&!m.ready&&matches(m.key,dye))return true;
        return false;
    }
    private static boolean holds(ItemStack stack,ClientSkinManager.Request dye){
        if(stack==null||!dye.shader().equals(stack.get(com.atlanticpho.destiny2mod.component.ModDataComponents.GUN_SKIN.get())))return false;
        var display=TimelessAPI.getGunDisplay(stack).orElse(null);
        return display!=null&&dye.geometry().equals(display.getGeoLocation());
    }
    public static void retireDye(ClientSkinManager.Request dye){
        if(dye.geometry()==null)return;
        INSTANCES.entrySet().removeIf(entry->{
            if(!matches(entry.getKey().content,dye))return false;
            entry.getValue().close();return true;
        });
        MATERIALS.entrySet().removeIf(entry->{
            if(!matches(entry.getKey(),dye))return false;
            entry.getValue().close();return true;
        });
        inventoryChanged();
    }
    private static String keptOwner="";
    private static Instance selected,keptInstance;
    // The hand pass borrows the selection published at RenderFrameEvent.Pre.
    // Replace the reference before the next frame and release it with the world.
    private static ItemStack frameHand;
    private static long submitted,completed,uploadUnits,pendingDraws;
    private static long retiredTransferSlices,retiredTransferBytes,retiredTransferMax;
    private WeaponResourcePreparation(){}

    public static void inventoryChanged(){inventoryDirty=true;}
    public static void owners(WeaponResourceOwnersPacket packet){
        if(ownership==null||!ownership.player().equals(packet.player())||packet.revision()>ownership.revision())ownership=packet;
    }
    private static void generation(Minecraft mc){
        var current=mc.getResourceManager();long materialGeneration=ClientSkinManager.generation();
        if(resources!=current||generation!=materialGeneration){
            var effectKeys=List.copyOf(EFFECTS.keySet());clear();resources=current;generation=materialGeneration;
            for(var key:effectKeys)if(key.gun()!=null||NativeShieldThrowEffect.needsMips(key.skill()))EFFECTS.put(key,new EffectResidency(key));
        }
        if(world!=mc.level){clearInstances();world=mc.level;}
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){clearInstances();SourceOpaquePbrAtlas.clear();world=null;ownership=null;ownershipRevision=0;}
    private static void clearInstances(){
        INSTANCES.values().forEach(Instance::close);INSTANCES.clear();physicalOwners=Set.of();carriedDyes.clear();
        frameHand=null;selected=keptInstance=null;inventoryDirty=true;carried.clear();changedSlots.clear();ownershipRevision=0;keptOwner="";
    }
    public static void clear(){
        clearInstances();MATERIALS.values().forEach(Material::close);MATERIALS.clear();
        EFFECTS.values().forEach(EffectResidency::close);EFFECTS.clear();
        selected=null;inventoryDirty=true;submitted=completed=uploadUnits=pendingDraws=0;
        retiredTransferSlices=retiredTransferBytes=retiredTransferMax=0;
        resources=null;world=null;generation=-1;ownershipRevision=0;keptOwner="";
        pendingMaterials.clear();pendingInstances.clear();pendingEffects.clear();
        PreparedTextureUploads.releasePixels();
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void tick(ClientTickEvent.Post event){
        var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null||mc.getOverlay()!=null)return;
        generation(mc);
        boolean physicalChanged=false;
        if(inventoryDirty||!changedSlots.isEmpty()){
            var inventory=mc.player.getInventory();
            int offhand=inventory.items.size()+inventory.armor.size();
            if(inventoryDirty){
                carried.clear();
                changedSlots.set(0,inventory.items.size());
                changedSlots.set(offhand,inventory.getContainerSize());
                inventoryDirty=false;
            }
            for(int slot=changedSlots.nextSetBit(0);slot>=0;slot=changedSlots.nextSetBit(slot+1)){
                var stack=inventory.getItem(slot);
                boolean drawable=net.minecraft.world.entity.player.Inventory.isHotbarSlot(slot)||slot>=offhand;
                if(IGun.getIGunOrNull(stack)==null){carried.remove(slot);continue;}
                var instance=drawable?request(stack,ItemDisplayContext.FIRST_PERSON_RIGHT_HAND):null;
                var key=instance==null?null:instance.material.key;
                var dye=key==null||key.shader.equals("factory")?null:new CarriedDye(key.geometry,key.shader);
                carried.put(slot,new Carried(ShotContext.weaponId(stack),dye));
            }
            changedSlots.clear();
            carriedDyes.clear();
            var owned=new LinkedHashSet<String>();
            for(var entry:carried.values()){
                if(!entry.id.isEmpty())owned.add(entry.id);
                if(entry.dye!=null)carriedDyes.add(entry.dye);
            }
            physicalChanged=!physicalOwners.equals(owned);
            if(physicalChanged)physicalOwners=Set.copyOf(owned);
        }
        var held=mc.player.getMainHandItem();
        var kept=KeepingItemRenderer.getRenderer().getCurrentItem();
        keptInstance=kept==held?selected:hand(kept,keptInstance);
        var keptId=ShotContext.weaponId(kept);
        if(ownership!=null&&ownership.player().equals(mc.player.getUUID())
                &&(ownership.revision()!=ownershipRevision||physicalChanged||!keptOwner.equals(keptId))){
            var owned=new LinkedHashSet<>(ownership.weapons());owned.addAll(physicalOwners);
            if(!keptId.isEmpty())owned.add(keptId);
            SourceOpaquePbrAtlas.retainOwned(owned);
            var iterator=INSTANCES.entrySet().iterator();
            while(iterator.hasNext()){var entry=iterator.next();if(!entry.getKey().weapon.isEmpty()&&entry.getValue().localView(mc)&&!owned.contains(entry.getKey().weapon)){entry.getValue().close();iterator.remove();}}
            ownershipRevision=ownership.revision();keptOwner=keptId;
        }
    }
    private static Material material(ItemStack stack,ResourceLocation gun,ResourceLocation base,ResourceLocation geometry,GunDisplayInstance display,ItemDisplayContext view){
        return material(stack,gun,base,geometry,display,view,SourceOpaqueFallback.identity(stack,base,geometry,view,!MeshShaders.isIrisShaderPackInUse()));
    }
    private static Material material(ItemStack stack,ResourceLocation gun,ResourceLocation base,ResourceLocation geometry,GunDisplayInstance display,ItemDisplayContext view,SourceOpaqueFallback.Identity identity){
        GunSkins.materialFor(stack,identity.selected(),geometry);
        // Iris inspection uses the native view shader even when the ordinary
        // held pass consumes only the G-buffer. Keep this additional request
        // scoped to a real preview of an authored view-colour material.
        boolean previewShell=view==ItemDisplayContext.FIXED&&NativeLensRenderer.isMaterialPreview()
                &&MeshShaders.isIrisShaderPackInUse()&&NativeGearViewColor.hasView(identity.source());
        var key=new Content(gun,base,geometry,stack.getOrDefault(com.atlanticpho.destiny2mod.component.ModDataComponents.GUN_SKIN.get(),"factory"),identity.source(),previewShell);
        return MATERIALS.computeIfAbsent(key,ignored->{submitted++;return new Material(key,stack.copy(),display,identity);});
    }
    /** Picking up a real stack gives the material queue a head start. The
     * creative cursor has no physical weapon UUID. Leave private atlases,
     * display ownership and effects to the actual hotbar/hand request. */
    public static void creativePickup(ItemStack stack){
        var gun=IGun.getIGunOrNull(stack);
        if(gun==null)return;
        var mc=Minecraft.getInstance();
        if(mc.level==null||mc.player==null)return;
        generation(mc);
        var display=TimelessAPI.getGunDisplay(stack).orElse(null);
        if(display==null||display.getBaseModelTexture()==null)return;
        var view=ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
        var base=display.getBaseModelTexture();
        var geometry=display.getGeoLocation();
        material(stack,gun.getGunId(stack),base,geometry,display,view);
    }
    // A hand can change between ticks. Compare the mutable inputs, including
    // Iris availability, rather than assuming a stack reference is immutable.
    private static Instance hand(ItemStack stack,Instance previous){
        if(IGun.getIGunOrNull(stack)==null)return null;
        return hand(stack,previous,TimelessAPI.getGunDisplay(stack).orElse(null));
    }
    private static Instance hand(ItemStack stack,Instance previous,GunDisplayInstance display){
        var gun=IGun.getIGunOrNull(stack);if(gun==null||display==null)return null;
        var id=SourceOpaqueFallback.identity(stack,display.getBaseModelTexture(),display.getGeoLocation(),
            ItemDisplayContext.FIRST_PERSON_RIGHT_HAND,!MeshShaders.isIrisShaderPackInUse(),previous==null?null:previous.identity);
        if(previous!=null&&!previous.closed&&previous.material.display==display
                &&previous.weapon.equals(ShotContext.weaponId(stack))&&previous.item==stack.getItem()
                &&(!previous.weapon.isEmpty()||previous.preview.get()==stack)
                &&previous.material.key.gun.equals(gun.getGunId(stack))
                &&previous.material.key.shader.equals(stack.getOrDefault(com.atlanticpho.destiny2mod.component.ModDataComponents.GUN_SKIN.get(),"factory"))
                &&previous.identity==id&&(!previous.ready||!previous.atlasOwned||SourceOpaquePbrAtlas.ready(stack,id)))return previous;
        return request(stack,id,display);
    }
    private static Instance request(ItemStack stack,ItemDisplayContext view){
        var gun=IGun.getIGunOrNull(stack);if(gun==null)return null;
        var display=TimelessAPI.getGunDisplay(stack).orElse(null);if(display==null)return null;
        return request(stack,SourceOpaqueFallback.identity(stack,display.getBaseModelTexture(),display.getGeoLocation(),view,!MeshShaders.isIrisShaderPackInUse()),display);
    }
    static Material requestDisplay(ItemStack stack,SourceOpaqueFallback.Identity identity){
        var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return null;
        generation(mc);
        var instance=request(stack,identity,TimelessAPI.getGunDisplay(stack).orElse(null));
        return instance==null?null:instance.material;
    }
    static Material requestDisplay(ItemStack stack,SourceOpaqueFallback.Identity identity,GunDisplayInstance display,boolean atlasSelected){
        var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return null;
        generation(mc);
        var instance=request(stack,identity,display,atlasSelected);
        return instance==null?null:instance.material;
    }
    private static Instance request(ItemStack stack,SourceOpaqueFallback.Identity identity,GunDisplayInstance display){
        return request(stack,identity,display,false);
    }
    private static Instance request(ItemStack stack,SourceOpaqueFallback.Identity identity,GunDisplayInstance display,boolean atlasSelected){
        var base=identity.original();var geometry=identity.geometry();var view=identity.context();
        var gun=IGun.getIGunOrNull(stack);if(gun==null||base==null||display==null)return null;
        var material=material(stack,gun.getGunId(stack),base,geometry,display,view,identity);if(material==null)return null;
        String uuid=ShotContext.weaponId(stack);
        var held=HeldWeaponRenderContext.current();
        Object viewer=!view.firstPerson()&&held!=null?held.owner():view.firstPerson()&&!uuid.isEmpty()?Minecraft.getInstance().player:stack;
        var owner=new Owner(uuid,view.firstPerson()&&!uuid.isEmpty()?stack.getItem():new PreviewOwner(viewer),material.key,view);
        var previous=INSTANCES.get(owner);
        if(previous!=null&&!previous.closed&&previous.ready&&previous.atlasOwned&&!atlasSelected){
            if(!SourceOpaquePbrAtlas.ready(stack,identity)){previous.close();INSTANCES.remove(owner);}
        }
        if(previous!=null&&!previous.closed)return previous;
        if(previous!=null)INSTANCES.remove(owner);
        if(!uuid.isEmpty()){
            var old=INSTANCES.entrySet().iterator();
            while(old.hasNext()){
                var entry=old.next();var key=entry.getKey();
                if(key.weapon.equals(uuid)&&key.view==view&&Objects.equals(key.item,owner.item)&&!key.content.equals(material.key)){entry.getValue().close();old.remove();}
            }
        }
        return INSTANCES.computeIfAbsent(owner,ignored->{requestEffects(material.key.gun);if(owner.item instanceof PreviewOwner preview)preview.key=owner;return new Instance(stack,material,view,viewer,identity);});
    }
    /** Borrowed only for this render callback. Texture selection still happens inside
     * the live hand pass. Do not resolve a second owner when querying the layers. */
    public interface HandDraw {
        GunDisplayInstance display();
        ResourceLocation texture(ItemStack stack);
        boolean layersReady();
    }
    public static HandDraw forHandDraw(ItemStack stack){
        var instance=stack==frameHand?selected:null;
        // Item-in-hand animation may still supply a different, outgoing stack.
        if(instance==null||instance.closed){
            generation(Minecraft.getInstance());
            instance=hand(stack,keptInstance);
        }
        if(instance==null||!instance.material.bodyReady){pendingDraws++;return null;}
        return instance;
    }
    /** Inventory/display and actual packet/entity arrivals request the same
     * effect inputs. They prepare independently and never gate the whole gun. */
    public static void requestEffects(ResourceLocation gun){
        if(gun==null)return;
        NativeBeamEffects.requestViewport(gun);
        EFFECTS.computeIfAbsent(new EffectKey(gun,0),EffectResidency::new);
    }
    public static void requestSkillEffects(long inventoryHash){
        if(!NativeShieldThrowEffect.needsMips(inventoryHash))return;
        EFFECTS.computeIfAbsent(new EffectKey(null,inventoryHash),EffectResidency::new);
    }
    @SubscribeEvent(priority=EventPriority.HIGH) public static void frame(RenderFrameEvent.Pre event){
        frameHand=null;
        var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null||mc.getOverlay()!=null)return;
        generation(mc);
        PreviewOwner preview;
        while((preview=(PreviewOwner)PREVIEWS.poll())!=null){var instance=INSTANCES.remove(preview.key);if(instance!=null)instance.close();}
        SourceOpaquePbrAtlas.collectReleasedViews();
        frameHand=mc.player.getMainHandItem();
        selected=hand(frameHand,selected);
        NativeBeamEffects.prepareViewport();
        if(idle())return;
        RenderUploads.offer(RenderUploads.Lane.WEAPON,WeaponResourcePreparation::advanceFrame);
    }
    private static void advanceFrame(FrameUploadBudget budget){
        do{
            boolean worked=selected!=null&&!selected.material.bodyReady&&selected.material.advanceBody(budget);
            if(!worked&&selected!=null)worked=selected.advance(budget);
            if(!worked)for(var instance:pendingInstances)if(instance.advance(budget)){worked=true;break;}
            if(!worked)for(var material:pendingMaterials)if(material.advance(budget)){worked=true;break;}
            if(!worked)for(var effect:pendingEffects)if(effect.advance(budget)){worked=true;break;}
            if(!worked)return;
        }while(budget.more());
    }
    public static Map<String,Object> snapshotForTest(){
        var rows=new ArrayList<Map<String,Object>>();
        for(var entry:INSTANCES.entrySet())rows.add(Map.of("weapon_uuid",entry.getKey().weapon,"gun",entry.getKey().content.gun.toString(),
            "view",entry.getKey().view.toString(),"ready",entry.getValue().ready,"body_ready",entry.getValue().material.bodyReady,"layers_ready",entry.getValue().material.layersReady,"requested_ns",entry.getValue().requested,"ready_ns",entry.getValue().readyAt));
        var effects=EFFECTS.entrySet().stream().map(entry->Map.of("source",entry.getKey().gun()==null?Long.toString(entry.getKey().skill()):entry.getKey().gun().toString(),"ready",entry.getValue().ready)).toList();
        return Map.of("submitted_materials",submitted,"completed_materials",completed,"upload_units",uploadUnits,"effects",effects,
            "pending_draws",pendingDraws,"ownership_revision",ownershipRevision,"instances",rows,
            "transfer_slices",retiredTransferSlices+MATERIALS.values().stream().mapToLong(material->material.transfers.slices()).sum()+INSTANCES.values().stream().mapToLong(instance->instance.transfers.slices()).sum()+EFFECTS.values().stream().mapToLong(effect->effect.transfers.slices()).sum(),
            "transfer_bytes",retiredTransferBytes+MATERIALS.values().stream().mapToLong(material->material.transfers.bytes()).sum()+INSTANCES.values().stream().mapToLong(instance->instance.transfers.bytes()).sum()+EFFECTS.values().stream().mapToLong(effect->effect.transfers.bytes()).sum(),
            "max_transfer_step_ns",Math.max(retiredTransferMax,Math.max(EFFECTS.values().stream().mapToLong(effect->effect.transfers.maxStepNs()).max().orElse(0),Math.max(MATERIALS.values().stream().mapToLong(material->material.transfers.maxStepNs()).max().orElse(0),INSTANCES.values().stream().mapToLong(instance->instance.transfers.maxStepNs()).max().orElse(0)))));
    }
    private static boolean transfer(PreparedTextureUploads.Batch transfers, FrameUploadBudget budget){
        int steps=transfers.advanceWithin(budget);
        uploadUnits+=steps;
        return steps!=0;
    }
    private static boolean advanceUploads(ArrayDeque<Upload> uploads,PreparedTextureUploads.Batch transfers,FrameUploadBudget budget){
        if(transfers.pending())return transfer(transfers,budget);
        var pending=uploads.iterator();
        while(pending.hasNext()){
            var upload=pending.next();if(!upload.ready().getAsBoolean())continue;
            pending.remove();try(var state=new UploadState();var scope=transfers.bind()){upload.submit().run();}uploadUnits++;return true;
        }
        return false;
    }
    private static final class EffectResidency implements AutoCloseable {
        final EffectKey key;
        final PreparedTextureUploads.Batch transfers=new PreparedTextureUploads.Batch();
        final ArrayDeque<Upload> uploads=new ArrayDeque<>();
        PreparedTextureImages.Batch images;
        CompletableFuture<NativeMipTexture.Batch> mips;
        boolean planned,ready,closed;
        EffectResidency(EffectKey key){this.key=key;pendingEffects.add(this);}
        void plan(){
            var direct=new LinkedHashSet<ResourceLocation>();var samplers=new LinkedHashSet<NativeMipTexture.Sampler>();
            if(key.gun()!=null){
                NativeMuzzleFlash.directReads(key.gun(),direct::add);
                RenegadesEnergyRenderer.directReads(key.gun(),direct::add);SourceTargetHudRenderer.directReads(key.gun(),direct::add);
                NativeWeaponEffects.directReads(key.gun(),direct::add);NativeWeaponEffects.mipReads(key.gun(),samplers::add);
                var profile=NativeWeaponEffectDefinitions.perk(key.gun());
                if(profile!=null&&profile.area!=null){
                    uploads.add(new Upload(()->true,profile.area::upload));
                }
                NativePerkParticles.mipReads(key.gun(),samplers::add);NativeBeamEffects.mipReads(key.gun(),samplers::add);NativeProjectileEffects.mipReads(key.gun(),samplers::add);
            }else{
                NativeShieldThrowEffect.mipReads(key.skill(),samplers::add);
            }
            var textures=Minecraft.getInstance().getTextureManager();var allDirect=List.copyOf(direct);var allSamplers=List.copyOf(samplers);
            direct.removeIf(id->textures.getTexture(id,null)!=null);
            images=PreparedTextureImages.prepareBatch(resources,Util.backgroundExecutor(),direct.toArray(ResourceLocation[]::new));
            samplers.removeIf(sampler->NativeMipTexture.registered(sampler,textures));var manager=resources;
            mips=CompletableFuture.supplyAsync(()->{try{return NativeMipTexture.prepareSelected(manager,samplers);}catch(IOException error){throw new CompletionException(error);}},Util.backgroundExecutor());
            java.util.function.BooleanSupplier imagesReady=()->images.ready();
            for(var id:allDirect)uploads.add(new Upload(imagesReady,()->{try(var scope=images.bind()){
                var texture=textures.getTexture(id);transfers.texture(texture,()->{if(textures.getTexture(id,null)==texture)textures.release(id);});
            }}));
            uploads.add(new Upload(mips::isDone,()->{mips.join().upload(textures);for(var sampler:allSamplers)NativeMipTexture.dependency(sampler,textures,transfers);}));
            planned=true;
        }
        boolean advance(FrameUploadBudget budget){
            if(ready||closed)return false;
            if(!planned){plan();return true;}
            if(advanceUploads(uploads,transfers,budget))return true;
            if(!uploads.isEmpty()||transfers.pending())return false;
            if(key.gun()!=null)NativeMuzzleFlash.prepareTargets(key.gun());
            ready=true;images.close();mips.join().close();images=null;mips=null;pendingEffects.remove(this);return true;
        }
        @Override public void close(){
            if(closed)return;closed=true;pendingEffects.remove(this);transfers.close();if(images!=null)images.close();if(mips!=null)mips.thenAccept(NativeMipTexture.Batch::close);uploads.clear();
        }
    }
    /** A world draw can precede the first-person draw during an inventory
     * change. Each layer borrows its own uploads from the material request. */
    private record LensInputs(List<ResourceLocation> direct,List<NativeMipTexture.Sampler> mips){
        boolean resident(){
            var textures=Minecraft.getInstance().getTextureManager();
            for(var id:direct){
                var texture=textures.getTexture(id,null);
                if(texture==null||!PreparedTextureUploads.ready(texture))return false;
            }
            for(var sampler:mips)if(NativeMipTexture.resident(sampler)==null)return false;
            return true;
        }
    }
    static final class Material implements AutoCloseable {
        private final Map<NativeLensRenderer.Layer,LensInputs> pendingLayers=new IdentityHashMap<>();
        boolean layerResident(NativeLensRenderer.Layer layer){
            if(!planned||closed)return false;
            if(layersReady)return true;
            var inputs=pendingLayers.get(layer);
            if(inputs==null)return true;
            if(!inputs.resident())return false;
            pendingLayers.remove(layer);
            return true;
        }
        final Content key;ItemStack stack;final GunDisplayInstance display;
        final SourceOpaqueFallback.Identity identity;final boolean sourceOpaqueLive;
        PreparedTextureImages.Batch factoryImages,directImages,shellImages;
        List<ResourceLocation> shellTextures=List.of();
        CompletableFuture<NativeMipTexture.Batch> mips;
        final ArrayDeque<Upload> bodyUploads=new ArrayDeque<>();
        PreparedTextureImages.Batch bodyImages;
        final List<WeaponBodyMips.Refinement> refinements=new ArrayList<>();
        boolean bodyReady;
        final PreparedTextureUploads.Batch transfers=new PreparedTextureUploads.Batch();
        final ArrayDeque<Upload> uploads=new ArrayDeque<>();
        boolean planned,layersReady,ready,closed;
        Material(Content key,ItemStack stack,GunDisplayInstance display,SourceOpaqueFallback.Identity identity){
            pendingMaterials.add(this);this.key=key;this.stack=stack;this.display=display;this.identity=identity;
            sourceOpaqueLive=!MeshShaders.isIrisShaderPackInUse()||NativeLensRenderer.perWeaponSourceOpaqueAvailable(key.gun,true);
        }
        void plan(){
                if(MeshShaders.isIrisShaderPackInUse())IrisWeaponMotionBridge.prepareDrawState();
                var colors=new LinkedHashSet<ResourceLocation>();var direct=new LinkedHashSet<ResourceLocation>();var samplers=new LinkedHashSet<NativeMipTexture.Sampler>();
                var surface=GunSurfaceProfiles.dependencies(identity.source());colors.addAll(surface.colors());var bodyDirect=new LinkedHashSet<>(surface.emissions());
                var profile=NativeLensRenderer.profile(key.gun);var cubeSources=new LinkedHashSet<NativeBowCubeTexture.Source>();
                boolean atlas=SourceOpaquePbrAtlas.canPrepare(identity);
                if(profile!=null)for(var layer:profile.layers){
                    if(atlas&&SourceOpaquePbrAtlas.supports(layer))continue;
                    if(!NativeLensRenderer.layerAvailable(layer))continue;
                    if(layer.source_opaque&&!sourceOpaqueLive)continue;
                    var color=NativeLensTextureReads.texture(layer.mask);var normal=layer.normal==null?null:NativeLensTextureReads.texture(layer.normal);
                    if(layer.dye_base!=null){var dyed=GunSkins.materialFor(stack,NativeLensTextureReads.texture(layer.dye_base),key.geometry);if(dyed!=null){if(layer.gear_variant==15)color=dyed.color();normal=dyed.normal();}}
                    var layerTextures=new ArrayList<ResourceLocation>();
                    var layerMips=new ArrayList<NativeMipTexture.Sampler>();
                    NativeLensTextureReads.directReads(layer,color,normal,layerTextures::add);
                    NativeLensTextureReads.mipReads(layer,layerMips::add);
                    layerTextures.removeIf(Objects::isNull);
                    if(!layerTextures.isEmpty()||!layerMips.isEmpty()){
                        pendingLayers.put(layer,new LensInputs(layerTextures,layerMips));
                        direct.addAll(layerTextures);
                        samplers.addAll(layerMips);
                    }
                    if(layer.cubeSource!=null)cubeSources.add(layer.cubeSource);
                }
                if(atlas){SourceOpaquePbrAtlas.producerDirectReads(identity,direct::add);SourceOpaquePbrAtlas.producerMipReads(identity,samplers::add);}
                var textureManager=Minecraft.getInstance().getTextureManager();
                var factory=new LinkedHashSet<ResourceLocation>();
                var shell=new LinkedHashSet<ResourceLocation>();
                java.util.function.Consumer<ResourceLocation> addShell=shell::add,addBody=bodyDirect::add;
                for(var color:colors)NativeGearViewColor.materialReads(color,key.previewShell,addShell);
                for(var color:colors)if(ClientSkinManager.forColor(color)==null){
                    if(textureManager.getTexture(color,null)==null)factory.add(color);
                    if(IrisFactoryPbrImages.needsPreparation(textureManager,color)){factory.add(GunSurfaceProfiles.siblingTexture(color,"_n"));factory.add(GunSurfaceProfiles.siblingTexture(color,"_s"));}
                    NativeGearRenderer.materialReads(color,addBody);
                }
                WeaponArt.reads(key.gun,direct);
                if(display.getCrosshairs()!=null)display.getCrosshairs().textureReads(bodyDirect);
                if(display.getCrosshairTexture()!=null)bodyDirect.add(display.getCrosshairTexture());
                bodyDirect.removeAll(colors);
                direct.removeAll(bodyDirect);
                // Shell coverage and raw emission are not inputs to the base
                // mesh or sight. Decode alongside them, transfer independently
                // once the interactive layers have their own textures.
                shell.removeAll(bodyDirect);shell.removeAll(colors);shell.removeAll(direct);
                shell.removeIf(id->textureManager.getTexture(id,null)!=null);
                if(!shell.isEmpty()){
                    shellTextures=List.copyOf(shell);
                    shellImages=PreparedTextureImages.prepareBatch(resources,Util.backgroundExecutor(),shell.toArray(ResourceLocation[]::new));
                }
                var bodyDependencies=List.copyOf(bodyDirect);
                bodyDirect.removeIf(id->textureManager.getTexture(id,null)!=null);
                bodyDirect.removeIf(WeaponBodyMips::available);
                bodyImages=PreparedTextureImages.prepareBatch(resources,Util.backgroundExecutor(),bodyDirect.toArray(ResourceLocation[]::new));
                direct.remove(null);direct.removeAll(colors);var directDependencies=List.copyOf(direct);
                direct.removeIf(id->textureManager.getTexture(id,null)!=null);
                factory.removeIf(WeaponBodyMips::available);
                factoryImages=PreparedTextureImages.prepareBatch(resources,Util.backgroundExecutor(),factory.toArray(ResourceLocation[]::new));
                directImages=PreparedTextureImages.prepareBatch(resources,Util.backgroundExecutor(),direct.toArray(ResourceLocation[]::new));
                var samplerDependencies=List.copyOf(samplers);
                samplers.removeIf(sampler->NativeMipTexture.registered(sampler,textureManager));var manager=resources;
                mips=CompletableFuture.supplyAsync(()->{try{return NativeMipTexture.prepareSelected(manager,samplers);}catch(IOException error){throw new CompletionException(error);}},Util.backgroundExecutor());
                for(var mesh:display.getGunModel().residentPreparation(key.gun))
                    bodyUploads.add(new Upload(mesh::isDone,()->mesh.join().run()));
                java.util.function.BooleanSupplier factoryReady=()->factoryImages.ready();
                for(var color:colors)bodyUploads.add(new Upload(factoryReady,()->{try(var scope=factoryImages.bind();var mip=WeaponBodyMips.bind(resources,this::refine)){
                    var texture=textureManager.getTexture(color);IrisFactoryPbrImages.prepareResident(textureManager,color);
                    transfers.texture(texture,()->{if(textureManager.getTexture(color,null)==texture)textureManager.release(color);});
                }}));
                java.util.function.BooleanSupplier bodyReady=()->bodyImages.ready();
                for(var id:bodyDependencies)bodyUploads.add(new Upload(bodyReady,()->{try(var scope=bodyImages.bind();var mip=WeaponBodyMips.bind(resources,this::refine)){
                    var texture=textureManager.getTexture(id);
                    transfers.texture(texture,()->{if(textureManager.getTexture(id,null)==texture)textureManager.release(id);});
                }}));
                java.util.function.BooleanSupplier directReady=()->directImages.ready();
                for(var id:directDependencies)uploads.add(new Upload(directReady,()->{try(var scope=directImages.bind()){
                    var texture=textureManager.getTexture(id);
                    transfers.texture(texture,()->{if(textureManager.getTexture(id,null)==texture)textureManager.release(id);});
                }}));
                if(MeshShaders.isIrisShaderPackInUse())for(var emission:surface.emissions())bodyUploads.add(new Upload(()->{
                    var texture=textureManager.getTexture(emission,null);return texture!=null&&PreparedTextureUploads.ready(texture);
                },()->EmissionCoverageTextures.prepareResident(emission)));
                uploads.add(new Upload(mips::isDone,()->{
                    mips.join().upload(textureManager);
                    for(var sampler:samplerDependencies)NativeMipTexture.dependency(sampler,textureManager,transfers);
                }));
                if(!cubeSources.isEmpty())uploads.add(new Upload(()->true,()->NativeLensDefinitions.uploadCubes(cubeSources)));
                planned=true;
        }
        void refine(WeaponBodyMips.Refinement refinement){refinements.add(refinement);}
        boolean advanceBody(FrameUploadBudget budget){
            if(bodyReady||closed)return false;
            if(!planned){plan();return true;}
            if(advanceUploads(bodyUploads,transfers,budget))return true;
            if(!bodyUploads.isEmpty()||transfers.pending())return false;
            bodyReady=true;factoryImages.close();bodyImages.close();
            return true;
        }
        boolean advance(FrameUploadBudget budget){
            if(ready||closed)return false;
            if(!bodyReady)return advanceBody(budget);
            if(advanceUploads(uploads,transfers,budget))return true;
            if(!uploads.isEmpty()||transfers.pending())return false;
            if(!layersReady){
                // The functional sight and dynamic surfaces have their own direct,
                // mip and cube inputs. A large factory body refinement does not
                // own these passes and must not suppress them through the first ADS.
                layersReady=true;pendingLayers.clear();
                directImages.close();mips.join().close();
                java.util.function.BooleanSupplier shellReady=()->shellImages.ready();
                for(var id:shellTextures)uploads.addLast(new Upload(shellReady,()->{
                    var textures=Minecraft.getInstance().getTextureManager();
                    try(var scope=shellImages.bind()){
                        var texture=textures.getTexture(id);
                        transfers.texture(texture,()->{if(textures.getTexture(id,null)==texture)textures.release(id);});
                    }
                }));
                for(var refinement:refinements)
                    uploads.addLast(new Upload(refinement.pixels::isDone,()->refinement.submit(transfers)));
                if(!uploads.isEmpty())return true;
            }
            if(shellImages!=null){shellImages.close();shellImages=null;shellTextures=List.of();}
            ready=true;completed++;refinements.clear();pendingMaterials.remove(this);
            stack=null;factoryImages=bodyImages=directImages=null;mips=null;
            return true;
        }
        @Override public void close(){
            if(closed)return;closed=true;pendingMaterials.remove(this);
            if(shellImages!=null)shellImages.close();
            transfers.close();refinements.forEach(WeaponBodyMips.Refinement::close);bodyUploads.clear();if(bodyImages!=null)bodyImages.close();if(factoryImages!=null)factoryImages.close();if(directImages!=null)directImages.close();
            if(mips!=null)mips.thenAccept(NativeMipTexture.Batch::close);uploads.clear();
        }
    }
    private static final class Instance implements AutoCloseable,HandDraw {
        @Override public GunDisplayInstance display(){return material.display;}
        @Override public ResourceLocation texture(ItemStack stack){return SourceOpaqueFallback.selectTexture(stack,identity);}
        @Override public boolean layersReady(){return material.layersReady;}
        final String weapon;final Object item;
        ItemStack snapshot;final WeakReference<ItemStack> preview;final WeakReference<Object> displayOwner;final Material material;final ItemDisplayContext view;final SourceOpaqueFallback.Identity identity;
        final long requested=System.nanoTime();long readyAt;
        final PreparedTextureUploads.Batch transfers=new PreparedTextureUploads.Batch();
        SourceOpaquePbrAtlas.Preparation atlas;
        boolean planned,ready,closed,atlasOwned,atlasCommitted;
        Instance(ItemStack stack,Material material,ItemDisplayContext view,Object viewer,SourceOpaqueFallback.Identity identity){
            weapon=ShotContext.weaponId(stack);item=stack.getItem();pendingInstances.add(this);
            boolean identified=!weapon.isEmpty();snapshot=identified?stack.copy():null;preview=identified?null:new WeakReference<>(stack);
            this.material=material;this.view=view;displayOwner=new WeakReference<>(viewer);this.identity=identity;
        }
        boolean localView(Minecraft mc){return view.firstPerson()||displayOwner.get()==mc.player;}
        boolean advance(FrameUploadBudget budget){
            if(ready||closed)return false;
            var actual=snapshot==null?preview.get():snapshot;
            if(actual==null){close();return true;}
            if(snapshot==null){
                var gun=IGun.getIGunOrNull(actual);
                if(!ShotContext.weaponId(actual).isEmpty()||gun==null||!material.key.gun.equals(gun.getGunId(actual))
                        ||!material.key.shader.equals(actual.getOrDefault(com.atlanticpho.destiny2mod.component.ModDataComponents.GUN_SKIN.get(),"factory"))){close();return true;}
            }
            if(!planned&&material.planned){
                if(view.firstPerson()){
                    GunHandRenderContext.prepare();
                    if(material.display.getAnimationStateMachine()!=null)
                        com.atlanticpho.destiny2mod.client.animation.statemachine.GunAnimationStateContext.prepareDraw();
                }
                var viewer=displayOwner.get();if(viewer==null&&(!view.firstPerson()||snapshot==null)){close();return true;}
                try{atlas=SourceOpaquePbrAtlas.prepare(actual,identity);atlasOwned=atlas!=null;if(atlas!=null){atlas.displayOwner(viewer);atlas.geometry(material.display.getGunModel().sourceGeometry());}}catch(IOException error){throw new CompletionException(error);}
                planned=true;return true;
            }
            if(!material.ready)return material.advance(budget);
            if(!planned)return false;
            if(transfers.pending())return transfer(transfers,budget);
            if(atlas!=null&&!atlasCommitted){
                if(!atlas.ready())return false;
                var viewer=displayOwner.get();if(viewer==null&&(!view.firstPerson()||snapshot==null)){close();return true;}
                try{
                    atlas.displayOwner(viewer);
                    try(var state=new UploadState();var scope=transfers.bind()){
                        if(atlas.commit()==null){
                            atlas.close();atlas=null;atlasOwned=false;planned=false;
                            return true;
                        }
                    }
                }catch(IOException error){throw new CompletionException(error);}
                finally{java.lang.ref.Reference.reachabilityFence(viewer);}
                atlasCommitted=true;uploadUnits++;return true;
            }
            if(atlas!=null){if(!SourceOpaquePbrAtlas.ready(actual,identity))return false;atlas.close();atlas=null;}
            ready=true;readyAt=System.nanoTime();pendingInstances.remove(this);snapshot=null;return true;
        }
        @Override public void close(){
            if(closed)return;closed=true;pendingInstances.remove(this);transfers.close();if(atlas!=null)atlas.close();
            retiredTransferSlices+=transfers.slices();retiredTransferBytes+=transfers.bytes();retiredTransferMax=Math.max(retiredTransferMax,transfers.maxStepNs());
        }
    }
}
