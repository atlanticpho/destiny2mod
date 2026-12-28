package com.atlanticpho.destiny2mod.client.render;

public final class FrameUploadBudgetChecks {
    private static long ns, bytes;
    private static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        var frame=new FrameUploadBudget(5,()->ns,()->bytes);
        var log=new StringBuilder();
        frame.offer(0,b->{throw new AssertionError("duplicate");});
        frame.offer(0,b->{log.append("W");do{bytes+=512*1024;}while(b.more());});
        frame.offer(3,b->{log.append("E");check(bytes==2*1024*1024);ns+=6_000_000;});
        frame.drain(60);
        check(log.toString().equals("WE")&&frame.overruns()==1&&frame.turns()==2&&!frame.active());
        frame.offer(1,b->log.append("C"));
        frame.offer(4,b->{log.append("M");bytes+=5*1024*1024;});
        frame.drain(60);
        check(log.toString().equals("WEM")&&frame.lastBytes()==5*1024*1024);
        frame.offer(1,b->log.append("C"));
        frame.offer(4,b->log.append("M"));
        frame.drain(60);
        check(log.toString().equals("WEMCM"));
        frame.charge(0,4*1024*1024);
        frame.offer(3,b->{throw new AssertionError("mandatory charge ignored");});
        frame.drain(60);
        frame.charge(9_000_000,0);
        frame.offer(3,b->{throw new AssertionError("time charge ignored");});
        frame.drain(30);
        frame.offer(0,b->{throw new IllegalStateException();});
        try{frame.drain(120);throw new AssertionError();}catch(IllegalStateException expected){}
        check(!frame.active());
        for(int i=0;i<5;i++){
            for(int lane=0;lane<5;lane++){
                int id=lane;
                frame.offer(lane,b->{log.append(id);ns+=10_000_000;});
            }
            frame.drain(60);
        }
        check(log.toString().endsWith("12340"));
        System.out.println("PASS timing, bytes, mandatory work, rotation, duplicate, exception reset");
    }
}
