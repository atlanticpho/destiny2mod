package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.combat.SourcePerkBridge;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.GuardianDamageReceipt;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.util.FakePlayer;

record GuardianDamageTransaction(ServerPlayer target, float health, float maximumHealth, float shield, float overshield) {
    static GuardianDamageTransaction before(LivingEntity entity) {
        if (!(entity instanceof ServerPlayer target) || target instanceof FakePlayer ||
                !target.getData(ModAttachmentTypes.CLASS_CHOSEN.get())) return null;
        return new GuardianDamageTransaction(target, target.getHealth(), target.getMaxHealth(),
                target.getData(ModAttachmentTypes.PLAYER_SHIELD.get()), SourcePerkBridge.overshieldAmount(target));
    }

    GuardianDamageReceipt finish() {
        float hp = target.getHealth();
        float shields = target.getData(ModAttachmentTypes.PLAYER_SHIELD.get());
        float over = SourcePerkBridge.overshieldAmount(target);
        if (!(maximumHealth > 0) || !Float.isFinite(maximumHealth) || !Float.isFinite(health) ||
                !Float.isFinite(hp) || !Float.isFinite(shield) || !Float.isFinite(shields) ||
                !Float.isFinite(overshield) || !Float.isFinite(over)) return null;
        if (hp >= health && shields >= shield && over >= overshield) return null;
        return new GuardianDamageReceipt(target.getId(), target.getUUID(), target.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()).ordinal(),
                health, hp, maximumHealth, shield, shields, overshield, over);
    }
}
