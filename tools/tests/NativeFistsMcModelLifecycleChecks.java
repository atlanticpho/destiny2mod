package com.atlanticpho.destiny2mod.client.render;

/** Tests the explicit MC trigger policy and independent clocks/termination.
 * No Minecraft world, entity, native engine or fabricated S2C packet. */
public final class NativeFistsMcModelLifecycleChecks {
    private static int checks;
    private static void check(boolean ok,String message){checks++;if(!ok)throw new AssertionError(message);}
    private static NativeFistsMcModelLifecycle.Event event(long sequence,int action,int duration,long start,long publication,double receipt){
        return new NativeFistsMcModelLifecycle.Event((1L<<32)|sequence,sequence,action,duration,start,publication,receipt);
    }
    private static float scalar(NativeFistsMcModelLifecycle state,String key,double ordinal){
        var value=state.read(key,ordinal);check(value!=null&&value.length==4,"Model getter has no float4");
        for(int i=1;i<4;i++)check(value[i]==value[0],"MC scalar getter lanes diverged");return value[0];
    }
    private static void bodyRequests(){
        var random=new NativeSolarWorkClock.SharedRandom(7);
        var finite=new NativeSolarWorkClock.State(0);
        var held=new NativeSolarWorkClock.State(0);
        var declaration=new NativeSolarWorkClock.SourceDefinition(18,0x10,0,0,0,0);
        finite.started(NativeSolarWorkClock.start(declaration,random,0,0,v->v));
        check(finite.remainingTicks==NativeSolarWorkClock.INDEFINITE,"Source flags10 initially wait for action recipient");
        NativeFistsEquipmentRequests.bodyStarted(finite,.7f,0,false);
        check(finite.remainingTicks>0,"Finite body recipient did not publish completion");
        int[] started={0};
        var first=new NativeSolarSourceGroup.Child(true,0,true);
        var second=new NativeSolarSourceGroup.Child(true,1,true);
        var definition=new NativeSolarSourceGroup.Definition(0,0,0,0,0,false,null,null,null,false,java.util.List.of(first,second));
        var group=new NativeSolarSourceGroup.State(0,true);
        var predicates=new NativeSolarSourceGroup.SourcePredicates(){
            public boolean startPasses(){return true;}public boolean finishPasses(){return false;}public boolean channelInRange(){return true;}
        };
        NativeSolarSourceGroup.ChildStarter start=(child,elapsed)->{
            started[0]++;
            if(child.sourceIndex()==1){held.started(NativeSolarWorkClock.start(declaration,random,0,0,v->v));NativeFistsEquipmentRequests.bodyStarted(held,.9f,elapsed,true);}
            return new NativeSolarSourceGroup.Started(true,elapsed);
        };
        NativeSolarSourceGroup.startIteration(definition,group,random,0,true,predicates,start);
        check(started[0]==1,"Sequential group must not overwrite first body request");
        NativeSolarSourceGroup.updateChildren(definition,group,predicates,start);
        check(started[0]==1,"Second request began before first completed");
        NativeSolarWorkClock.advanceClock(finite,finite.remainingTicks,null);
        check(NativeSolarWorkClock.advanceClock(finite,1,null)==NativeSolarWorkClock.ClockAction.FINISH,"Finite request never reports END");
        group.childFinished(first);NativeSolarSourceGroup.updateChildren(definition,group,predicates,start);
        check(started[0]==2&&held.remainingTicks==NativeSolarWorkClock.INDEFINITE,"Second original held request did not start");
        check(NativeSolarWorkClock.advanceClock(held,1000000000,null)==NativeSolarWorkClock.ClockAction.NONE,"Held request fabricated a finite timeout");
        NativeFistsEquipmentRequests.bodyStarted(finite,.7f,1,false);
        check(finite.remainingTicks==0,"Delayed replay invented additional action duration");
    }
    private static com.atlanticpho.destiny2mod.network.NativeFistsHostFactPacket fact(int kind,long event,long tick){
        var zero=net.minecraft.world.phys.Vec3.ZERO;var uuid=new java.util.UUID(0,1);
        return new com.atlanticpho.destiny2mod.network.NativeFistsHostFactPacket(1,uuid,
            com.atlanticpho.destiny2mod.network.GuardianActionIdentity.of(1,1),
            com.atlanticpho.destiny2mod.network.GuardianActionIdentity.of(1,kind==1?1:2),event,kind,kind==1?10:12,120,kind==1?18:40,300,tick,
            -1,new java.util.UUID(0,0),zero,zero,new net.minecraft.world.phys.Vec3(0,0,1),false,zero,false,false,null);
    }
    private static void launchAuthority(){
        var request=fact(com.atlanticpho.destiny2mod.network.NativeFistsHostFactPacket.ACTION,2,120);
        var state=new NativeFistsSlamAirborneDuration.State(fact(com.atlanticpho.destiny2mod.network.NativeFistsHostFactPacket.PAID_START,1,120));
        state.actualFact(request,50);
        check(state.actualAirborne(request.actionIdentity())==null,"Unlaunched ground request fabricated airborne state");
        var launch=fact(com.atlanticpho.destiny2mod.network.NativeFistsHostFactPacket.LAUNCHED,3,122);
        state.actualFact(launch,52);
        check(Boolean.TRUE.equals(state.actualAirborne(launch.actionIdentity())),"Accepted launch lost to stale interpolated ground flag");
        check(state.actualAirborne(com.atlanticpho.destiny2mod.network.GuardianActionIdentity.of(1,3))==null,"Slam authority leaked into a replacement action");
        var clock=new NativeFistsHostFacts.Fact(launch,52,null).newClock();
        check(clock.elapsedTicks(52)==0&&clock.elapsedTicks(55)==3,"Launch phase inherited pre-launch action time");
        for(int kind:new int[]{4,5,6,7,8,9}){
            var episode=new NativeFistsHostFacts.Fact(fact(kind,8,480),600,null).newClock();
            check(episode.elapsedTicks(600)==0&&episode.elapsedTicks(607)==7,"Event episode inherited the previous action age: "+kind);
        }
        var delayedAction=new NativeFistsHostFacts.Fact(fact(2,9,124),600,null).newClock();
        check(delayedAction.elapsedTicks(600)==4,"Accepted action lost its real pre-publication age");
        state.actualFact(fact(com.atlanticpho.destiny2mod.network.NativeFistsHostFactPacket.LANDED,4,136),66);
        check(Boolean.FALSE.equals(state.actualAirborne(launch.actionIdentity())),"Real landing did not terminate flight predicate");
        state.actualFact(fact(com.atlanticpho.destiny2mod.network.NativeFistsHostFactPacket.HARD_STOP,5,139),69);
        check(state.actualAirborne(launch.actionIdentity())==null,"Stopped super retained airborne override");
    }
    public static void main(String[] args){
        bodyRequests();
        launchAuthority();
        var start=event(1,10,18,100,100,10);
        var actions=new NativeFistsMcModelLifecycle(NativeFistsMcModelLifecycle.ACTIONS,101,start);
        var helper=new NativeFistsMcModelLifecycle(NativeFistsMcModelLifecycle.LAUNCH_HELPER,102,start);
        var screen=new NativeFistsMcModelLifecycle(NativeFistsMcModelLifecycle.SCREEN,103,start);
        check(NativeFistsMcModelLifecycle.slot(NativeFistsMcModelLifecycle.ACTIONS)==8
            &&NativeFistsMcModelLifecycle.slot(NativeFistsMcModelLifecycle.LAUNCH_HELPER)==2
            &&NativeFistsMcModelLifecycle.slot(NativeFistsMcModelLifecycle.SCREEN)==4,"Source slots became view/action selectors");
        actions.update(start,1,0x80C3D86C,false,"paid admission");
        actions.update(start,1,0x80C3D876,false,"paid activation");
        check(scalar(actions,"1161C1AC",10)==1,"Action attachment did not activate");
        check(scalar(helper,"1161C1AC",10)==0&&scalar(screen,"1161C1AC",10)==0,"Paid root activation leaked to both other models");
        var impact=event(2,10,18,100,108,18);
        screen.update(impact,1,0x80C3D8AF,true,"real startup impact");
        check(scalar(screen,"A5EE7DB9",18)==0,"Impact phase backfilled pre-impact time");
        check(scalar(screen,"5033FF29",18)==1,"Real startup impact did not activate the screen");
        var returned=screen.read("5033FF29",18);returned[0]=99;
        check(scalar(screen,"5033FF29",18)==1,"A consumer mutated model state through its returned vector");
        check(NativeFistsMcModelLifecycle.actionSequence(11)==0,"Light melee acquired a ground-slam phase");
        check(NativeFistsMcModelLifecycle.heavySequence(false)==0x80C3D885,"Ground heavy lost its jumping slam source");
        check(NativeFistsMcModelLifecycle.heavySequence(true)==0x80C3D889,"Air heavy lost its airborne source");
        check(NativeFistsMcModelLifecycle.actionSequence(13)==0x80C3D875,"Idle did not select the original empty phase");
        check(NativeFistsMcModelLifecycle.landingSequence(false)==0x80C3D899
            &&NativeFistsMcModelLifecycle.landingSequence(true)==0x80C3D899,"Landing replayed the airborne anticipation sequence");
        var light=event(3,11,12,200,206,50);
        actions.update(light,2,NativeFistsMcModelLifecycle.actionSequence(11),false,"delayed accepted light");
        check(scalar(actions,"72CF17DA",53)==.75f,"Delayed publication lost its already-elapsed action time");
        check(scalar(actions,"72CF17DA",52)==.75f,"An earlier render ordinal regressed the attachment clock");
        check(scalar(screen,"1161C1AC",53)==1&&scalar(helper,"1161C1AC",53)==0,"Action episode was broadcast to other models");
        var repeat=event(4,11,12,210,210,54);
        actions.update(repeat,2,0x80C3D885,false,"accepted repeat light");
        check(scalar(actions,"72CF17DA",54)==0,"A repeated light retained the preceding action clock");
        check(scalar(actions,"72CF17DA",60)==.5f,"Repeated light did not advance its own clock");
        boolean rejected=false;
        try{actions.update(light,2,0x80C3D885,false,"stale packet");}catch(IllegalArgumentException expected){rejected=true;}
        check(rejected,"A stale event regressed the independent model episode");
        var launched=event(5,12,40,230,232,62);
        helper.update(launched,1,0,true,"actual launch");
        check(scalar(helper,"1161C1AC",62)==1,"Real launch failed to activate its helper");
        var landed=event(6,12,40,230,245,75);
        actions.update(landed,2,NativeFistsMcModelLifecycle.landingSequence(true),true,"actual airborne landing");
        helper.update(landed,2,0,true,"actual landed");
        check(scalar(actions,"72CF17DA",75)==0,"Landing effect caught up through time before the real landing");
        check(actions.read("unsupported_original_getter",75)==null,"Unknown native quantity received a neutral fallback");
        var end=event(7,13,40,270,300,100);
        actions.end(end,0x80C3D89A);screen.end(end,0);helper.end(end,0);
        check(scalar(actions,"1161C1AC",100)==0&&scalar(screen,"5033FF29",100)==0,"Natural end left a model head active");
        check(actions.terminal()&&Boolean.FALSE.equals(actions.snapshot(100).get("retired")),"Natural end discarded its remaining source tail immediately");
        actions.retire();check(Boolean.TRUE.equals(actions.snapshot(100).get("retired")),"Drained source allocation did not retire");
        screen.stop();helper.stop();
        rejected=false;
        try{screen.update(event(8,11,12,310,310,110),2,0,false,"late action after stop");}catch(IllegalStateException expected){rejected=true;}
        check(rejected&&scalar(screen,"5033FF29",110)==0,"Late action restarted a stopped model");
        System.out.println("PASS: Fists MC attached model lifecycle "+checks+" checks; independent episodes, delayed replay, normal/airborne effects, repeats and terminal tails");
    }
}
