package com.atlanticpho.destiny2mod.client.resource;

import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.resource.index.ClientAmmoIndex;
import com.atlanticpho.destiny2mod.client.resource.index.ClientAttachmentIndex;
import com.atlanticpho.destiny2mod.client.resource.index.ClientBlockIndex;
import com.atlanticpho.destiny2mod.client.resource.index.ClientGunIndex;
import com.atlanticpho.destiny2mod.resource.CommonAssetsManager;
import com.atlanticpho.destiny2mod.resource.ICommonResourceProvider;
import com.atlanticpho.destiny2mod.resource.modifier.AttachmentPropertyManager;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Compiles display/index references before publishing one client resource generation. */
public final class ClientIndexManager {
    public record Prepared(Map<ResourceLocation, GunDisplayInstance> displays,
                           Map<ResourceLocation, ClientGunIndex> guns,
                           Map<ResourceLocation, ClientAmmoIndex> ammo,
                           Map<ResourceLocation, ClientAttachmentIndex> attachments,
                           Map<ResourceLocation, ClientBlockIndex> blocks) {
        public Prepared {
            displays = Map.copyOf(displays);
            guns = Map.copyOf(guns);
            ammo = Map.copyOf(ammo);
            attachments = Map.copyOf(attachments);
            blocks = Map.copyOf(blocks);
        }
    }
    private static volatile Prepared current = new Prepared(Map.of(), Map.of(), Map.of(), Map.of(), Map.of());

    public static Prepared prepare(ICommonResourceProvider common) {
        var displays = compile("gun display", ClientAssetsManager.INSTANCE.getGunDisplays(),
                (id, source) -> GunDisplayInstance.create(source));
        // The first default binding owns the display's animation state. Other
        // guns referring to that display still need independent playback.
        var bound = new java.util.HashSet<ResourceLocation>();
        var guns = compile("gun index", common.getAllGuns(), (id, source) -> {
            var pojo = source.getPojo();
            var key = pojo.getDisplay();
            return ClientGunIndex.getInstance(pojo, common, bound.add(key) ? displays.get(key) : null);
        });
        var ammo = compile("ammo index", common.getAllAmmos(),
                (id, source) -> ClientAmmoIndex.getInstance(source.getPojo()));
        var attachments = compile("attachment index", common.getAllAttachments(),
                (id, source) -> ClientAttachmentIndex.getInstance(id, source.getPojo(), common));
        var blocks = compile("block index", common.getAllBlocks(),
                (id, source) -> ClientBlockIndex.getInstance(source.getPojo()));
        return new Prepared(displays, guns, ammo, attachments, blocks);
    }

    private static <S, T> Map<ResourceLocation, T> compile(String kind,
            Iterable<Map.Entry<ResourceLocation, S>> entries, BiFunction<ResourceLocation, S, T> factory) {
        var compiled = new HashMap<ResourceLocation, T>();
        for (var entry : entries) {
            try {
                compiled.put(entry.getKey(), factory.apply(entry.getKey(), entry.getValue()));
            } catch (IllegalArgumentException error) {
                throw new IllegalArgumentException("Invalid client " + kind + " " + entry.getKey(), error);
            }
        }
        return compiled;
    }

    private static long resourceGeneration;
    public static java.util.concurrent.CompletableFuture<Void> reload(java.util.concurrent.Executor background,java.util.concurrent.Executor game){
        long generation=++resourceGeneration;
        var common=CommonAssetsManager.clientResources();
        return java.util.concurrent.CompletableFuture.supplyAsync(()->prepare(common),background)
            .thenAcceptAsync(prepared->{
                if(generation==resourceGeneration&&common==CommonAssetsManager.clientResources())publish(prepared,true);
            },game);
    }

    /** Prepare against a single display generation. Resource apply, logout or
     * another server packet invalidates an unfinished binding before publication. */
    public static void bindNetwork(long request,com.atlanticpho.destiny2mod.resource.network.CommonNetworkCache.Prepared common){
        var cache=com.atlanticpho.destiny2mod.resource.network.CommonNetworkCache.INSTANCE;
        if(!cache.accepts(request))return;
        long generation=resourceGeneration;
        java.util.concurrent.CompletableFuture.supplyAsync(()->prepare(common),net.minecraft.Util.backgroundExecutor())
            .whenCompleteAsync((prepared,error)->{
                if(!cache.accepts(request))return;
                if(generation!=resourceGeneration){bindNetwork(request,common);return;}
                if(error!=null){com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.error("Failed to bind network gun indices",error);return;}
                if(!cache.publish(request,common))return;
                CommonAssetsManager.activateClientNetworkCache();
                publish(prepared,true);
            },Minecraft.getInstance());
    }
    public static void restorePreview(){
        var local=CommonAssetsManager.clientLocal();
        long generation=++resourceGeneration;
        var cache=com.atlanticpho.destiny2mod.resource.network.CommonNetworkCache.INSTANCE;
        long request=cache.reserve();
        com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerRecoil.clear();
        current=new Prepared(Map.of(),Map.of(),Map.of(),Map.of(),Map.of());
        java.util.concurrent.CompletableFuture.supplyAsync(()->prepare(local),net.minecraft.Util.backgroundExecutor())
            .whenCompleteAsync((prepared,error)->{
                if(generation!=resourceGeneration||!cache.accepts(request))return;
                if(error!=null){com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.error("Failed to bind local gun indices",error);return;}
                publish(prepared,false);
            },Minecraft.getInstance());
    }

    public static void publish(Prepared prepared, boolean redrawHeldGun) {
        com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerRecoil.clear();
        current = prepared;
        com.atlanticpho.destiny2mod.client.gui.ArmoryClient.resourcesChanged();
        com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info(
                "[ClientIndex] guns={} ammo={} attachments={} blocks={} gunDisplays={}",
                prepared.guns().size(), prepared.ammo().size(), prepared.attachments().size(),
                prepared.blocks().size(), prepared.displays().size());
        var player = Minecraft.getInstance().player;
        if (redrawHeldGun && player != null && IGun.mainHandHoldGun(player)) {
            AttachmentPropertyManager.postChangeEvent(player, player.getMainHandItem());
            IClientPlayerGunOperator.fromLocalPlayer(player).draw(ItemStack.EMPTY);
        }
    }

    public static ClientGunIndex getGunIndex(ResourceLocation id) { return current.guns().get(id); }
    public static GunDisplayInstance getGunDisplay(ResourceLocation id) { return current.displays().get(id); }
    public static ClientAmmoIndex getAmmoIndex(ResourceLocation id) { return current.ammo().get(id); }
    public static ClientAttachmentIndex getAttachmentIndex(ResourceLocation id) { return current.attachments().get(id); }
    public static ClientBlockIndex getBlockIndex(ResourceLocation id) { return current.blocks().get(id); }
    public static Set<Map.Entry<ResourceLocation, ClientGunIndex>> getAllGuns() { return current.guns().entrySet(); }
    public static Set<Map.Entry<ResourceLocation, ClientAmmoIndex>> getAllAmmo() { return current.ammo().entrySet(); }
    public static Set<Map.Entry<ResourceLocation, ClientAttachmentIndex>> getAllAttachments() { return current.attachments().entrySet(); }
    public static Set<Map.Entry<ResourceLocation, ClientBlockIndex>> getAllBlocks() { return current.blocks().entrySet(); }
}
