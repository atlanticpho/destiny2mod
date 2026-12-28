package com.atlanticpho.destiny2mod.sanctuary.quest;

/** Save-owned monotonic elapsed calendar; changing a time source rebases it without adding a jump. */
public final class QuestCalendar {
    public static void advance(QuestSavedData d,QuestCatalog.Settings settings,long raw){
        raw=Math.max(0,raw);
        if(d.clockMode.isEmpty()){
            d.calendarTicks=Math.max(d.day*24000L,settings.clock().equals("real_time")?0:raw);
            d.day=d.calendarTicks/24000L;d.week=Math.max(d.week,d.day/settings.weekDays());
            d.cycleStartTick=d.calendarTicks-(d.calendarTicks%(settings.weekDays()*24000L));
            d.clockMode=settings.clock();d.clockRaw=raw;d.clockRealSeconds=settings.realDaySeconds();d.cycleDays=settings.weekDays();
        }else if(!d.clockMode.equals(settings.clock())||d.clockRealSeconds!=settings.realDaySeconds()){
            d.clockMode=settings.clock();d.clockRaw=raw;d.clockRealSeconds=settings.realDaySeconds();d.clockRemainder=0;
        }else{
            long delta=Math.max(0,raw-d.clockRaw);
            d.clockRaw=Math.max(d.clockRaw,raw);
            if(settings.clock().equals("real_time")){
                long denominator=settings.realDaySeconds()*1000L;
                long whole=delta/denominator,remainder=delta%denominator;
                long scaled=remainder*24000L+d.clockRemainder;
                d.calendarTicks+=whole*24000L+scaled/denominator;d.clockRemainder=scaled%denominator;
            }else d.calendarTicks+=delta;
        }
        // A length change preserves the current cycle and its receipts, starting its new countdown now.
        if(d.cycleDays!=settings.weekDays()){d.cycleDays=settings.weekDays();d.cycleStartTick=d.calendarTicks;}
        long cycleTicks=d.cycleDays*24000L,passed=(d.calendarTicks-d.cycleStartTick)/cycleTicks;
        if(passed>0){d.week+=passed;d.cycleStartTick+=passed*cycleTicks;}
        d.day=d.calendarTicks/24000L;
    }
    private QuestCalendar(){}
}
