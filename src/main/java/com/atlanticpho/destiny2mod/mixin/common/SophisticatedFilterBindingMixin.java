package com.atlanticpho.destiny2mod.mixin.common;

import java.util.function.Supplier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** These native constructors capture the initial wrapper, unlike Core's supplyFromWrapper helper.
 * Keep their original filter slots and packets, but follow setUpgradeWrapper after inventory sync. */
@Pseudo
@Mixin(targets={
    "net.p3pp3rf1y.sophisticatedbackpacks.upgrades.deposit.DepositUpgradeContainer",
    "net.p3pp3rf1y.sophisticatedbackpacks.upgrades.refill.RefillUpgradeContainer",
    "net.p3pp3rf1y.sophisticatedbackpacks.upgrades.toolswapper.ToolSwapperUpgradeContainer"
},remap=false)
public abstract class SophisticatedFilterBindingMixin {
    @ModifyArg(method="<init>",at=@At(value="INVOKE",target="Lnet/p3pp3rf1y/sophisticatedcore/upgrades/FilterLogicContainer;<init>(Ljava/util/function/Supplier;Lnet/p3pp3rf1y/sophisticatedcore/common/gui/IServerUpdater;Ljava/util/function/Consumer;)V"),index=0,require=0)
    private Supplier<?> destiny2mod$currentFilter(Supplier<?> original){return destiny2mod$filterSupplier();}

    @ModifyArg(method="<init>",at=@At(value="INVOKE",target="Lnet/p3pp3rf1y/sophisticatedbackpacks/upgrades/deposit/DepositFilterLogicContainer;<init>(Ljava/util/function/Supplier;Lnet/p3pp3rf1y/sophisticatedcore/common/gui/IServerUpdater;Ljava/util/function/Consumer;)V"),index=0,require=0)
    private Supplier<?> destiny2mod$currentDepositFilter(Supplier<?> original){return destiny2mod$filterSupplier();}

    @Unique private java.lang.reflect.Method destiny2mod$filter;
    @Unique private Supplier<?> destiny2mod$filterSupplier(){
        try{
            var current=getClass().getMethod("getUpgradeWrapper");
            return ()->{
                try{
                    var wrapper=current.invoke(this);
                    if(destiny2mod$filter==null||!destiny2mod$filter.getDeclaringClass().isInstance(wrapper))
                        destiny2mod$filter=wrapper.getClass().getMethod("getFilterLogic");
                    return destiny2mod$filter.invoke(wrapper);
                }catch(ReflectiveOperationException e){throw new IllegalStateException("Native backpack filter binding",e);}
            };
        }catch(NoSuchMethodException e){throw new IllegalStateException("Missing upgrade wrapper",e);}
    }
}
