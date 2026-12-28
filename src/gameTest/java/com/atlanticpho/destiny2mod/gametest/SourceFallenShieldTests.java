package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.enemy.fallen.*;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_perks") @PrefixGameTestTemplate(false)
public final class SourceFallenShieldTests {
    @GameTest(template="empty") public static void cancelledIncomingDoesNotConsumeCaptainShield(GameTestHelper h){
        var captain=captain(h);float hp=captain.getHealth();int action=captain.combatAction();
        Consumer<LivingIncomingDamageEvent> cancel=e->{if(e.getEntity()==captain)e.setCanceled(true);};
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,false,LivingIncomingDamageEvent.class,cancel);
        try {
            check(!captain.hurt(captain.damageSources().generic(),10),"cancelled actual incoming hit is rejected");
            near(captain.shield(),40,"cancelled hit preserves full shield");near(captain.getHealth(),hp,"cancelled hit preserves health");
            check(captain.combatAction()==action,"cancelled hit does not play flinch");
        }finally{NeoForge.EVENT_BUS.unregister(cancel);captain.discard();}
        h.succeed();
    }
    @GameTest(template="empty") public static void acceptedHitConsumesPostMitigationShieldOnly(GameTestHelper h){
        var captain=captain(h);float hp=captain.getHealth();float[] incoming={Float.NaN};
        Consumer<LivingDamageEvent.Pre> capture=e->{if(e.getEntity()==captain)incoming[0]=e.getNewDamage();};
        NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL,false,LivingDamageEvent.Pre.class,capture);
        try {
            check(captain.hurt(captain.damageSources().generic(),10),"shield-only damage remains an accepted hit");
            check(incoming[0]>0&&incoming[0]<40,"actual post-mitigation input captured");
            near(captain.shield(),40-incoming[0],"shield consumes the actual mitigated amount");near(captain.getHealth(),hp,"fully absorbed damage does not touch health");
        }finally{NeoForge.EVENT_BUS.unregister(capture);captain.discard();}
        h.succeed();
    }
    @GameTest(template="empty") public static void breakingShieldSpillsOnlyUnabsorbedDamage(GameTestHelper h){
        var captain=captain(h);float hp=captain.getHealth();float[] incoming={Float.NaN};
        Consumer<LivingDamageEvent.Pre> capture=e->{if(e.getEntity()==captain)incoming[0]=e.getNewDamage();};
        NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL,false,LivingDamageEvent.Pre.class,capture);
        try {
            check(captain.hurt(captain.damageSources().generic(),60),"actual shield-breaking hit accepted");
            check(incoming[0]>40&&incoming[0]<hp+40,"actual mitigated input crosses shield without killing");
            near(captain.shield(),0,"shield depleted");near(captain.getHealth(),hp-(incoming[0]-40),"only health spill is applied after shield");
        }finally{NeoForge.EVENT_BUS.unregister(capture);captain.discard();}
        h.succeed();
    }
    private static FallenInfantryEntity captain(GameTestHelper h){
        var entity=FallenRegistry.type("captain").get().create(h.getLevel());
        entity.setVariant(FallenVariant.defaultFor("captain"));entity.setNoAi(true);
        entity.getAttribute(Attributes.ARMOR).setBaseValue(0);entity.getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(0);
        entity.setPos(net.minecraft.world.phys.Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,2,2))));
        h.getLevel().addFreshEntity(entity);return entity;
    }
    private static void check(boolean value,String why){if(!value)throw new AssertionError(why);}
    private static void near(float value,float expected,String why){check(Math.abs(value-expected)<.0001f,why+": "+value+" != "+expected);}
}
