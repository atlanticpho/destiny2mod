package com.atlanticpho.destiny2mod.enemy.fallen;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/** A cancelled incoming hit never reaches this post-mitigation shield consumer. */
@EventBusSubscriber(modid=Destiny2Mod.MODID)
public final class FallenShieldEvents {
    @SubscribeEvent(priority=EventPriority.LOW)
    public static void damage(LivingDamageEvent.Pre event) {
        if(event.getEntity() instanceof com.atlanticpho.destiny2mod.enemy.cabal.CabalEntity cabal)
            event.setNewDamage(cabal.absorb(event.getSource(),event.getNewDamage()));
        else if(event.getEntity() instanceof FallenInfantryEntity fallen)
            event.setNewDamage(FallenElementShield.absorb(fallen,null,event.getSource(),event.getNewDamage()));
        else if(event.getEntity() instanceof ShankEntity drone&&drone.elementShield!=null)
            event.setNewDamage(FallenElementShield.absorb(drone,drone.elementShield,event.getSource(),event.getNewDamage()));
        else if(event.getEntity() instanceof FallenUnitEntity eye&&eye.elementShield!=null)
            event.setNewDamage(FallenElementShield.absorb(eye,eye.elementShield,event.getSource(),event.getNewDamage()));
        else if(event.getEntity() instanceof FallenUnitEntity unit&&unit.champion!=null)
            event.setNewDamage(unit.champion.absorb(unit,event.getSource(),event.getNewDamage()));
    }
    private FallenShieldEvents(){}
}
