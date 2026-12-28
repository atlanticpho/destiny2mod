package com.atlanticpho.destiny2mod.sanctuary;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/** Sanctuary vendors are stationary Entity instances, not Mob spawner entries. */
public final class SanctuarySpawnEgg extends Item {
    private final String character;
    public SanctuarySpawnEgg(String character){
        super(new Properties());
        this.character=character;
    }
    @Override public InteractionResult useOn(UseOnContext ctx){
        var level=ctx.getLevel();
        var clicked=ctx.getClickedPos();
        var pos=level.getBlockState(clicked).getCollisionShape(level,clicked).isEmpty()
            ?clicked:clicked.relative(ctx.getClickedFace());
        var player=ctx.getPlayer();
        if(player==null||!level.mayInteract(player,pos)||!player.mayUseItemAt(pos,ctx.getClickedFace(),ctx.getItemInHand())
            ||!level.getWorldBorder().isWithinBounds(pos)||level.isOutsideBuildHeight(pos)||level.isOutsideBuildHeight(pos.above()))return InteractionResult.FAIL;
        if(level.isClientSide)return InteractionResult.SUCCESS;
        var npc=SanctuaryNpcRegistry.TYPES.get(character).get().create(level);
        if(npc==null)return InteractionResult.FAIL;
        npc.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,player.getYRot()+180,0);
        if(!level.noCollision(npc)||!level.getEntitiesOfClass(SanctuaryNpcEntity.class,npc.getBoundingBox()).isEmpty()
            ||!level.addFreshEntity(npc))return InteractionResult.FAIL;
        ctx.getItemInHand().consume(1,player);
        return InteractionResult.CONSUME;
    }
}
