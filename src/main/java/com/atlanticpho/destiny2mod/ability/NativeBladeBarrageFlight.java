package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** MC adapter: keep a real Blade carrier ticking across the viewer's chunk
 * boundary. Tickets follow the current chunk, include one entity-ticking
 * neighbour, and are removed by the real carrier removal. This never writes
 * projectile velocity, age, collision, damage or the authored profile. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeBladeBarrageFlight {
    private static final long INVENTORY=375052471L;
    private static final int REGION_RADIUS=ChunkLevel.byStatus(FullChunkStatus.FULL)
        -ChunkLevel.byStatus(FullChunkStatus.ENTITY_TICKING)+1;
    // Renewable MC ticket lease, not a Destiny projectile lifetime.
    private static final TicketType<Long> TICKET=TicketType.create("destiny2mod_blade_flight",Comparator.<Long>naturalOrder(),5);
    private static final class Ticket{
        final ChunkPos chunk;
        int users,renewed=Integer.MIN_VALUE;
        Ticket(ChunkPos chunk){this.chunk=chunk;}
    }
    private static final Map<ServerLevel,Map<ChunkPos,Ticket>> TICKETS=new IdentityHashMap<>();
    private static final class Flight {
        final ServerLevel level;final GuardianSkillProjectileEntity projectile;
        Ticket ticket;
        Flight(ServerLevel level,GuardianSkillProjectileEntity projectile){this.level=level;this.projectile=projectile;}
    }
    private static final Map<GuardianSkillProjectileEntity,Flight> FLIGHTS=new IdentityHashMap<>();
    public static void released(GuardianSkillProjectileEntity projectile){
        if(projectile.inventoryHash()!=INVENTORY||!(projectile.level() instanceof ServerLevel level)||projectile.isRemoved()||FLIGHTS.containsKey(projectile))return;
        var flight=new Flight(level,projectile);FLIGHTS.put(projectile,flight);renew(flight);
    }
    private static void renew(Flight flight){
        var chunk=flight.projectile.chunkPosition();
        var ticket=flight.ticket;
        if(ticket==null||!chunk.equals(ticket.chunk)){
            var tickets=TICKETS.computeIfAbsent(flight.level,level->new HashMap<>());
            var next=tickets.computeIfAbsent(chunk,Ticket::new);
            next.users++;
            ticket=next;
        }
        int tick=flight.level.getServer().getTickCount();
        if(ticket.renewed!=tick){
            flight.level.getChunkSource().addRegionTicket(TICKET,chunk,REGION_RADIUS,chunk.toLong());
            ticket.renewed=tick;
        }
        if(ticket!=flight.ticket){
            if(flight.ticket!=null)release(flight);
            flight.ticket=ticket;
        }
    }
    private static void release(Flight flight){
        var ticket=flight.ticket;
        if(ticket==null||--ticket.users!=0)return;
        var tickets=TICKETS.get(flight.level);tickets.remove(ticket.chunk);
        if(tickets.isEmpty())TICKETS.remove(flight.level);
        flight.level.getChunkSource().removeRegionTicket(TICKET,ticket.chunk,REGION_RADIUS,ticket.chunk.toLong());
    }
    public static void removed(GuardianSkillProjectileEntity projectile){
        var flight=FLIGHTS.remove(projectile);
        if(flight!=null)release(flight);
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Pre event){
        for(var iterator=FLIGHTS.values().iterator();iterator.hasNext();){
            var flight=iterator.next();
            if(flight.projectile.isRemoved()||flight.projectile.level()!=flight.level){
                iterator.remove();
                release(flight);
            }else renew(flight);
        }
    }
    @SubscribeEvent public static void unload(LevelEvent.Unload event){
        if(event.getLevel() instanceof ServerLevel level)
            for(var iterator=FLIGHTS.values().iterator();iterator.hasNext();){
                var flight=iterator.next();
                if(flight.level==level){
                    iterator.remove();
                    release(flight);
                }
            }
    }
    @SubscribeEvent public static void stopping(ServerStoppingEvent event){
        for(var flight:FLIGHTS.values())release(flight);
        FLIGHTS.clear();
    }
    @SubscribeEvent public static void stopped(ServerStoppedEvent event){FLIGHTS.clear();TICKETS.clear();}
    private NativeBladeBarrageFlight(){}
}
