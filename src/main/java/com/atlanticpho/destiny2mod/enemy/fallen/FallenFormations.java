package com.atlanticpho.destiny2mod.enemy.fallen;

import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;

/** Fixed tactical roles, not a weighted list of every registered enemy. Slot zero leads. */
final class FallenFormations {
    enum Unit {
        DREG, VANDAL, CAPTAIN, WRETCH, MARAUDER,
        SHANK, TRACER, HEAVY, REPEATER, EXPLODER, SERVITOR, TRIPOD_TURRET, ROTARY_TURRET,
        OVERLOAD_CAPTAIN_ELITE, BARRIER_SERVITOR, SPECIAL3_VANDAL, SPECIAL3_WRETCH, AVAROKK;

        Mob create(ServerLevel level){
            return switch(this){
                case DREG,VANDAL,CAPTAIN,WRETCH,MARAUDER -> {
                    var name=name().toLowerCase(java.util.Locale.ROOT);
                    var mob=FallenRegistry.type(name).get().create(level);
                    if(mob!=null)mob.setVariant(FallenVariant.defaultFor(name));
                    yield mob;
                }
                case SHANK,TRACER,HEAVY,REPEATER,EXPLODER -> FallenRegistry.SHANKS.get(this==SHANK?
                        ShankEntity.Kind.STANDARD:ShankEntity.Kind.valueOf(name())).get().create(level);
                default -> FallenRegistry.UNITS.get(FallenUnitEntity.Kind.valueOf(name())).get().create(level);
            };
        }
    }

    // Each post is five mobile units. A champion replaces a slot, never an entire garrison.
    static List<Unit> post(int scale,char family,int index,Unit champion){
        if(scale==0)return switch(family){
            case '1' -> List.of(Unit.VANDAL,Unit.DREG,Unit.DREG,Unit.WRETCH,Unit.DREG);
            case '2' -> List.of(Unit.VANDAL,Unit.TRACER,Unit.DREG,Unit.DREG,Unit.WRETCH);
            case '3' -> List.of(Unit.VANDAL,Unit.WRETCH,Unit.SHANK,Unit.DREG,Unit.DREG);
            default -> List.of(Unit.MARAUDER,Unit.DREG,Unit.WRETCH,Unit.VANDAL,Unit.DREG);
        };
        return switch(index){
            case 0 -> List.of(champion==null?Unit.CAPTAIN:champion,Unit.VANDAL,Unit.DREG,Unit.WRETCH,Unit.DREG);
            case 1 -> List.of(family=='6'?Unit.REPEATER:Unit.SERVITOR,Unit.MARAUDER,Unit.VANDAL,Unit.DREG,Unit.DREG);
            case 2 -> List.of(Unit.TRACER,Unit.VANDAL,Unit.DREG,Unit.SHANK,Unit.WRETCH);
            case 3 -> List.of(Unit.CAPTAIN,Unit.MARAUDER,Unit.DREG,Unit.WRETCH,Unit.REPEATER);
            default -> throw new IllegalArgumentException("Unknown guard post "+index);
        };
    }
    static List<Unit> patrol(int scale){
        return scale==0?List.of(Unit.MARAUDER,Unit.SHANK):
                List.of(Unit.MARAUDER,Unit.WRETCH,Unit.REPEATER,Unit.DREG,Unit.VANDAL);
    }
    static List<Unit> relief(int scale){
        return switch(scale){
            case 0 -> List.of(Unit.DREG,Unit.VANDAL);
            case 1 -> List.of(Unit.MARAUDER,Unit.DREG,Unit.DREG,Unit.VANDAL,Unit.WRETCH);
            default -> List.of(Unit.CAPTAIN,Unit.MARAUDER,Unit.WRETCH,Unit.VANDAL,Unit.DREG);
        };
    }
    static List<Unit> elite(boolean barrier){
        return barrier?List.of(Unit.BARRIER_SERVITOR,Unit.VANDAL,Unit.WRETCH,Unit.SHANK):
                List.of(Unit.OVERLOAD_CAPTAIN_ELITE,Unit.MARAUDER,Unit.VANDAL,Unit.REPEATER);
    }
    static final List<Unit> BOSS_PARTY=List.of(Unit.AVAROKK,Unit.SPECIAL3_VANDAL,Unit.SPECIAL3_WRETCH);
    static final List<Unit> RALLY=List.of(Unit.SPECIAL3_VANDAL,Unit.HEAVY);
    static List<Unit> wave(com.atlanticpho.destiny2mod.patrol.PatrolData.Site site,int stage){
        int event=site.event();
        // Narrow listening posts flank a cliff. Use a tracer instead of a 3.5-wide heavy drone.
        if(event==1&&site.variant().startsWith("2")&&stage==1)
            return List.of(Unit.TRACER,Unit.SHANK,Unit.REPEATER,Unit.MARAUDER);
        return switch(event){
            case 1 -> switch(stage){
                case 0 -> List.of(Unit.VANDAL,Unit.DREG,Unit.DREG,Unit.WRETCH);
                case 1 -> List.of(Unit.HEAVY,Unit.SHANK,Unit.REPEATER,Unit.MARAUDER);
                default -> List.of(Unit.CAPTAIN,Unit.SERVITOR,Unit.VANDAL,Unit.WRETCH,Unit.DREG);
            };
            case 2 -> switch(stage){
                case 0 -> List.of(Unit.VANDAL,Unit.DREG,Unit.SHANK);
                case 1 -> List.of(Unit.MARAUDER,Unit.WRETCH,Unit.REPEATER,Unit.DREG);
                default -> List.of(Unit.CAPTAIN,Unit.HEAVY,Unit.VANDAL,Unit.DREG,Unit.SHANK);
            };
            case 9 -> switch(stage){
                case 0 -> List.of(Unit.SERVITOR,Unit.VANDAL,Unit.DREG,Unit.DREG,Unit.SHANK);
                case 1 -> List.of(Unit.CAPTAIN,Unit.MARAUDER,Unit.WRETCH,Unit.SHANK,Unit.SHANK);
                default -> List.of(Unit.BARRIER_SERVITOR,Unit.CAPTAIN,Unit.VANDAL,Unit.REPEATER);
            };
            default -> throw new IllegalArgumentException("Unknown Fallen activity "+event);
        };
    }
    private FallenFormations(){}
}
