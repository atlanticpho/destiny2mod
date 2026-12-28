package com.atlanticpho.destiny2mod.ability;

import java.util.Objects;

/** Original1723270 selector-byte decisions, shared by Work27 and Work29. Unregistered. */
public final class NativeSolarActorSelection {
    public record Context(int originalWeak0,int originalWeak4,long originalToken8,int originalSignedTeam2c) {}
    public interface Queries {
        /**294C60 then live component-root2C; -1 retains the original invalid branch. */
        int originalOwnerEntity2c(Context context);
        int originalEntityParent3c(int entity);
        /**57AB80 ->57F3B0; null is query miss, not a zero-valued successful token. */
        Long originalTargetToken(int target);
        Context original8485b0(int target);
        /**1612350 scans the original32-entry player lookup. */
        int originalPlayer1612350(int target);
        /**1743860's actual actor bitset membership. */
        boolean originalActorBit1743860(int target);
        /**164F5D0 returns an original override team or-1. */
        int originalTeamOverride164f5d0(int target);
        /**1650210 returns0/1/2 from the original team relation table. */
        int originalTeamRelation1650210(int first,int second);
        /** Query slot8, interface+24 valid, then backing object+C8. Null means either miss. */
        Integer originalInterface8ControllerC8(int target);
        /** Query3FF7, interface+24 valid, then referenced4020+662. Null means either miss. */
        Boolean original3ff7Host662(int target);
        boolean original846a40(int signedTeam,int target);
        boolean original17235f0(int target,float originalRange);
    }
    private NativeSolarActorSelection() {}

    public static boolean rejects(int selector,int target,Context actual,float originalRange,Queries query) {
        Objects.requireNonNull(actual);Objects.requireNonNull(query);
        boolean rejected=false;
        if((selector&1)!=0)rejected=related854cf0(actual,target,query);
        if((selector&2)!=0&&!rejected)rejected=!related854cf0(actual,target,query);
        if((selector&4)!=0&&!rejected)rejected=query.originalPlayer1612350(target)!=-1;
        if((selector&8)!=0&&!rejected)rejected=query.originalPlayer1612350(target)==-1;
        if((selector&16)!=0) {
            // Native bit4 performs these queries even when a previous bit rejected the actor.
            boolean bit4=false;
            if(team84db40(actual.originalSignedTeam2c(),target,query)&&!sameOrigin854490(actual,target,query)) {
                Integer controller=query.originalInterface8ControllerC8(target);
                if(controller==null||controller!=4) {
                    Boolean host662=query.original3ff7Host662(target);
                    bit4=host662==null||!host662;
                }
            }
            rejected|=bit4;
        }
        if((selector&32)!=0&&!rejected)rejected=query.original846a40(actual.originalSignedTeam2c(),target);
        if((selector&64)!=0&&!rejected)rejected=query.original17235f0(target,originalRange);
        if((selector&128)!=0&&!rejected)rejected=query.originalActorBit1743860(target);
        return rejected;
    }

    /**854CF0 includes selected actor equality, actual3C ancestry, and independent token fallback. */
    public static boolean related854cf0(Context source,int target,Queries query) {
        int owner=query.originalOwnerEntity2c(source);
        if(owner!=-1) {
            if(owner==target)return true;
            var visited=new java.util.HashSet<Integer>();
            for(int parent=query.originalEntityParent3c(target);parent!=-1&&visited.add(parent);parent=query.originalEntityParent3c(parent))
                if(parent==owner)return true;
        }
        if(source.originalToken8()==0)return false;
        Long token=query.originalTargetToken(target);
        return token!=null&&token==source.originalToken8();
    }
    /**854490 compares exact original weak pair/token values, never Minecraft UUID or team name. */
    public static boolean sameOrigin854490(Context source,int target,Queries query) {
        if(query.originalOwnerEntity2c(source)==target)return true;
        Context selected=Objects.requireNonNull(query.original8485b0(target));
        if((selected.originalWeak0()!=-1||selected.originalWeak4()!=-1)
                &&selected.originalWeak0()==source.originalWeak0()&&selected.originalWeak4()==source.originalWeak4())return true;
        return selected.originalToken8()!=0&&selected.originalToken8()==source.originalToken8();
    }
    public static boolean team84db40(int signedTeam,int target,Queries query) {
        if(target==-1)return false;
        int override=query.originalTeamOverride164f5d0(target);
        int selectedTeam=override!=-1&&!query.originalActorBit1743860(target)?override:
                query.original8485b0(target).originalSignedTeam2c();
        return query.originalTeamRelation1650210(selectedTeam,signedTeam)==1;
    }
}
