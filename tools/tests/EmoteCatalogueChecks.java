package com.atlanticpho.destiny2mod.mobility;

/** Exercise the shared server/preview clock at real installed clip boundaries. */
public final class EmoteCatalogueChecks {
    private static int checks;
    private static void check(boolean value,String reason){checks++;if(!value)throw new AssertionError(reason);}
    public static void main(String[] args){
        check(!EmoteDefinitions.requestable(-1)&&!EmoteDefinitions.requestable(Integer.MAX_VALUE),"unknown requests rejected");
        for(String guardian:new String[]{"hunter","titan","warlock"}){
            for(int action:new int[]{EmoteService.WAVE,EmoteService.SIT,EmoteService.TOAST}){
                check(EmoteDefinitions.requestable(action),"installed action remains requestable");
                var definition=EmoteDefinitions.variant(action,guardian);
                int enter=EmoteTimings.ticks(definition.enter());
                check(EmoteService.phase(action,guardian,0).clip().equals(definition.enter()),"starts with owned enter clip");
                check(EmoteService.phase(action,guardian,enter-.25f).clip().equals(definition.enter()),"enter lasts to its declared boundary");
                check(EmoteService.releaseAction(action,guardian,enter-1)==EmoteService.STOP,"early cancellation does not jump to an exit");
                if(definition.loop()==null){
                    check(EmoteService.duration(action,guardian)==enter,"server one-shot duration matches preview");
                    check(EmoteService.phase(action,guardian,enter)==null,"one-shot finishes at boundary");
                }else{
                    check(EmoteService.duration(action,guardian)==0,"server preserves explicit loop");
                    var phase=EmoteService.phase(action,guardian,enter);
                    check(phase.clip().equals(definition.loop())&&phase.time()==0,"loop starts at zero without a gap");
                    check(EmoteService.phase(action,guardian,enter+EmoteTimings.ticks(definition.loop())).time()==0,"loop wraps at its own duration");
                    int exit=EmoteService.releaseAction(action,guardian,enter);
                    check(exit==definition.exitAction()&&!EmoteDefinitions.requestable(exit),"exit remains server-only");
                    check(EmoteService.duration(exit,guardian)>0,"exit finishes automatically");
                }
            }
            check(EmoteService.phase(EmoteService.SIT,guardian,Float.NaN)==null,"invalid dynamic time rejected");
        }
        check(EmoteService.phase(Integer.MAX_VALUE,"hunter",0)==null,"unknown playback action rejected");
        check(EmoteService.phase(EmoteService.SIT,"invalid",0)==null,"unknown class rejected");
        System.out.println("EmoteCatalogueChecks passed "+checks);
    }
}
