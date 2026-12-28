package com.atlanticpho.destiny2mod.client.compat;

import com.atlanticpho.destiny2mod.client.gui.*;
import com.atlanticpho.destiny2mod.menu.*;
import mezz.jei.api.*;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.builder.IClickableIngredientFactory;
import mezz.jei.api.gui.handlers.*;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.transfer.*;
import mezz.jei.api.registration.*;
import mezz.jei.api.runtime.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.crafting.*;
import net.neoforged.neoforge.network.PacketDistributor;
import java.util.*;
import java.util.function.*;

/** Optional JEI public-API plugin. Native menus retain native 3x3 transfer and recipe semantics. */
@JeiPlugin
public final class GuardianJeiPlugin implements IModPlugin {
    private static IJeiRuntime runtime;
    private static IRecipeTransferHandlerHelper helper;
    public ResourceLocation getPluginUid(){return ResourceLocation.parse("destiny2mod:guardian_inventory");}
    public void onRuntimeAvailable(IJeiRuntime value){runtime=value;}
    public void onRuntimeUnavailable(){runtime=null;helper=null;}
    public static IJeiRuntime runtime(){return runtime;}
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration){helper=registration.getTransferHelper();}
    public void registerGuiHandlers(IGuiHandlerRegistration registration){
        registration.addGuiContainerHandler(GuardianInventoryScreen.class,handler(GuardianInventoryScreen::recipeArea,GuardianInventoryScreen::recipeIngredient));
        registration.addGuiContainerHandler(GuardianBackpackScreen.class,handler(GuardianBackpackScreen::recipeArea,GuardianBackpackScreen::recipeIngredient));
        registration.addGhostIngredientHandler(GuardianBackpackScreen.class,new BackpackGhostHandler());
    }
    public static final class BackpackGhostHandler implements IGhostIngredientHandler<GuardianBackpackScreen>{
        private GuardianBackpackScreen draggingScreen;
        private mezz.jei.api.ingredients.ITypedIngredient<?> draggingIngredient;
        private List<GuardianBackpackScreen.GhostTarget> draggingTargets=List.of();
        public <I> List<Target<I>> getTargetsTyped(GuardianBackpackScreen screen,mezz.jei.api.ingredients.ITypedIngredient<I> ingredient,boolean start){
            var item=ingredient.getItemStack().orElse(net.minecraft.world.item.ItemStack.EMPTY);
            var fluid=ingredient.getType()==mezz.jei.api.neoforge.NeoForgeTypes.FLUID_STACK?(net.neoforged.neoforge.fluids.FluidStack)ingredient.getIngredient():net.neoforged.neoforge.fluids.FluidStack.EMPTY;
            if(fluid.isEmpty()&&!item.isEmpty()){
                var handler=item.getCapability(net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.ITEM);
                if(handler!=null&&handler.getTanks()>0)fluid=handler.getFluidInTank(0);
            }
            var result=new ArrayList<Target<I>>();
            // JEI 19.38 resolves an exact-class registration twice (exact + assignable).
            // Reuse one drag session; replacing it would invalidate its first handler entry.
            List<GuardianBackpackScreen.GhostTarget> targets;
            if(start&&draggingScreen==screen&&draggingIngredient==ingredient&&screen.isGhostDragging())targets=draggingTargets;
            else {if(start)onComplete();targets=screen.ghostTargets(item,fluid,start);if(start){draggingScreen=screen;draggingIngredient=ingredient;draggingTargets=targets;}}
            for(var target:targets)result.add(new Target<>(){public Rect2i getArea(){return target.area();}public void accept(I ignored){if(Minecraft.getInstance().screen==screen)target.accept().run();}});
            return result;
        }
        public void onComplete(){if(draggingScreen!=null)draggingScreen.endGhostDrag();draggingScreen=null;draggingIngredient=null;draggingTargets=List.of();}
    }
    private interface Hover<S>{Optional<Slot> at(S screen,double x,double y);}
    private static <S extends AbstractContainerScreen<?>> IGuiContainerHandler<S> handler(Function<S,Rect2i> area,Hover<S> hover){return new IGuiContainerHandler<>(){
        public List<Rect2i> getGuiExtraAreas(S screen){return List.of(new Rect2i(0,0,screen.width,(int)Math.ceil(screen.height*0.15)),new Rect2i(0,(int)(screen.height*0.94),screen.width,screen.height-(int)(screen.height*0.94)));}
        public Optional<? extends IClickableIngredient<?>> getClickableIngredientUnderMouse(IClickableIngredientFactory factory,S screen,double x,double y){return hover.at(screen,x,y).flatMap(s->factory.createBuilder(s.getItem()).buildWithArea(screen.getGuiLeft()+s.x,screen.getGuiTop()+s.y,16,16));}
        public Collection<IGuiClickableArea> getGuiClickableAreas(S screen,double x,double y){var r=area.apply(screen);return List.of(IGuiClickableArea.createBasic(r.getX(),r.getY(),r.getWidth(),r.getHeight(),RecipeTypes.CRAFTING));}
    };}
    public static Optional<IRecipeTransferHandler<AbstractContainerMenu,RecipeHolder<CraftingRecipe>>> fallback(AbstractContainerMenu menu){
        if(runtime==null||helper==null||!BackpackRecipeTransfer.available(menu))return Optional.empty();
        var screen=Minecraft.getInstance().screen;
        var owner=screen instanceof GuardianBackpackScreen bag?bag:runtime.getRecipesGui().getParentScreen().filter(GuardianBackpackScreen.class::isInstance).map(GuardianBackpackScreen.class::cast).orElse(null);
        if(owner==null||owner.getMenu()!=menu)return Optional.empty();
        return Optional.of(new IRecipeTransferHandler<>(){
            public Class<? extends AbstractContainerMenu> getContainerClass(){return menu.getClass();}
            public Optional<MenuType<AbstractContainerMenu>> getMenuType(){return Optional.empty();}
            public RecipeType<RecipeHolder<CraftingRecipe>> getRecipeType(){return RecipeTypes.CRAFTING;}
            public IRecipeTransferError transferRecipe(AbstractContainerMenu container,RecipeHolder<CraftingRecipe> recipe,IRecipeSlotsView slots,Player player,boolean maximum,boolean transfer){
                var result=BackpackRecipeTransfer.plan(container,player,recipe.value(),maximum);
                if(result.error()!=BackpackRecipeTransfer.Error.NONE)return helper.createUserErrorWithTooltip(Component.literal(switch(result.error()){
                    case TOO_LARGE->"此配方需要 3×3 合成能力";case MISSING->"缺少合成材料";case NO_ROOM->"没有空间放回合成格中的物品";default->"当前无法填充配方，请先放下鼠标上的物品";}));
                if(transfer)PacketDistributor.sendToServer(new BackpackRecipePacket(container.containerId,recipe.id(),maximum));
                return null;
            }
        });
    }
}
