package com.atlanticpho.destiny2mod.range;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** The board owns its numbers. No commands, display entities or HUD overlays. */
public final class RangeBoardEntity extends BlockEntity {
    private String role="team",title="TEAM";
    private double damage,dps;
    public RangeBoardEntity(BlockPos pos,BlockState state){super(RangeBlocks.BOARD_ENTITY.get(),pos,state);}
    public String title(){return title;}
    public String number(){return role.equals("distance")?title:String.format(Locale.ROOT,"%.0f",damage);}
    public String secondary(){return String.format(Locale.ROOT,"DPS %.1f",dps);}
    public boolean distance(){return role.equals("distance");}
    public double damage(){return damage;}
    public String digits(boolean upper){int count=upper?6:7;long modulus=upper?1000000:10000000;return String.format(Locale.ROOT,"%0"+count+"d",((long)Math.floor(Math.max(0,upper?dps:damage)))%modulus);}
    public void configure(String role,String text){this.role=role;this.title=text;sync();}
    public void refresh(){
        if(!(level instanceof ServerLevel server)||!server.dimension().equals(RangeService.DIMENSION)||distance())return;
        var data=RangeData.get(server);RangeStats stats=data.team;String name="TEAM";
        if(role.startsWith("player")){
            int slot;
            try { slot=Integer.parseInt(role,6,role.length(),10); }
            catch(NumberFormatException malformed){ return; }
            if(slot<0)return;
            stats=null;name="GUARDIAN "+((long)slot+1);
            if(slot<data.players.size()){
                var entries=data.players.entrySet().iterator();
                for(int i=0;i<slot;i++)entries.next();
                var entry=entries.next();stats=entry.getValue();var player=server.getServer().getPlayerList().getPlayer(entry.getKey());name=player==null?"OFFLINE":player.getGameProfile().getName();}
        }
        double next=stats==null?0:stats.total,rate=stats==null?0:stats.dps(server.getGameTime());
        if(next!=damage||rate!=dps||!name.equals(title)){damage=next;dps=rate;title=name;sync();}
    }
    private void sync(){setChanged();if(level!=null)level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),3);}
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){super.saveAdditional(tag,lookup);tag.putString("Role",role);tag.putString("Title",title);tag.putDouble("Damage",damage);tag.putDouble("Dps",dps);}
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){super.loadAdditional(tag,lookup);role=tag.getString("Role");title=tag.getString("Title");damage=tag.getDouble("Damage");dps=tag.getDouble("Dps");}
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup){return saveWithoutMetadata(lookup);}
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}
}
