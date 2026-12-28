package com.atlanticpho.destiny2mod.item;

import com.atlanticpho.destiny2mod.client.render.AmmoItemRenderer;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** 弹药物品：绑定枪包弹药 id（客户端 BEWLR 渲染 geo 弹药模型，服务端弹药计数）。 */
public class AmmoItem extends Item {
    private final ResourceLocation ammoId;

    public AmmoItem(ResourceLocation ammoId, Properties properties) {
        super(properties);
        this.ammoId = ammoId;
    }

    public ResourceLocation getAmmoId() {
        return this.ammoId;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        super.initializeClient(consumer);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            consumer.accept(new IClientItemExtensions() {
                private AmmoItemRenderer renderer;
                @Override
                public AmmoItemRenderer getCustomRenderer() {
                    if(renderer==null)renderer=new AmmoItemRenderer();
                    return renderer;
                }
            });
        }
    }
}
