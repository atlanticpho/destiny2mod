package com.atlanticpho.destiny2mod.client.sound;
import java.util.*;
import java.util.concurrent.*;
public final class NativeSoundStartQueueChecks {
 static int checks;
 static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
 public static void main(String[] args){
  var q=new NativeSoundStartQueue<Object,String>();var jobs=new ArrayDeque<Runnable>();var released=new ArrayList<String>();var played=new ArrayList<String>();var errors=new ArrayList<Throwable>();
  Object a=new Object(),b=new Object();var one=new CompletableFuture<String>();
  q.submit(a,()->one,jobs::add,s->true,s->{var f=q.take(s);check(f!=null&&f.isDone(),"Engine received an unfinished channel future");played.add(f.join());},released::add,(s,e)->errors.add(e));
  check(!q.ready(a)&&played.isEmpty(),"Pending sound entered engine play");
  check(q.hasRequest(a)&&!q.hasRequest(b),"Unresolved channel belongs only to the submitted voice");
  q.submit(a,()->{throw new AssertionError("Duplicate allocation");},jobs::add,s->true,s->{},released::add,(s,e)->errors.add(e));
  one.complete("one");check(played.isEmpty(),"Audio executor modified engine ownership");
  check(q.hasRequest(a),"A completed future must remain pending until the main thread resumes play");
  jobs.remove().run();
  check(played.equals(List.of("one"))&&released.isEmpty()&&!q.ready(a),"Normal channel ownership changed");
  check(!q.hasRequest(a),"Accepted channel still reported as queued");
  var canceled=new CompletableFuture<String>();q.submit(a,()->canceled,jobs::add,s->true,s->{throw new AssertionError("Canceled request replayed");},released::add,(s,e)->errors.add(e));q.cancel(a);canceled.complete("cancel");jobs.remove().run();check(released.equals(List.of("cancel")),"Pending STOP leaked channel");
  var stale=new CompletableFuture<String>();q.submit(a,()->stale,jobs::add,s->true,s->{throw new AssertionError("Reloaded request replayed");},released::add,(s,e)->errors.add(e));q.clear();
  check(!q.hasRequest(a),"Resource reload left retired voice awaiting a channel");
  var next=new CompletableFuture<String>();q.submit(a,()->next,jobs::add,s->true,s->played.add(q.take(s).join()),released::add,(s,e)->errors.add(e));stale.complete("old-generation");next.complete("new-generation");while(!jobs.isEmpty())jobs.remove().run();check(played.getLast().equals("new-generation")&&released.contains("old-generation"),"Old completion consumed newer request");
  var stopped=new CompletableFuture<String>();q.submit(b,()->stopped,jobs::add,s->false,s->{throw new AssertionError("Retired voice replayed");},released::add,(s,e)->errors.add(e));stopped.complete("retired");jobs.remove().run();check(released.contains("retired"),"Retired voice leaked channel");
  q.submit(a,()->CompletableFuture.completedFuture("hook-cancel"),jobs::add,s->true,s->{},released::add,(s,e)->errors.add(e));jobs.remove().run();check(released.contains("hook-cancel"),"Rejected engine play leaked channel");
  q.submit(a,()->CompletableFuture.completedFuture(null),jobs::add,s->true,s->{check(q.take(s).join()==null,"Capacity failure fabricated a channel");},released::add,(s,e)->errors.add(e));jobs.remove().run();
  check(!q.hasRequest(a),"Capacity denial left an idle voice waiting");
  var failed=new CompletableFuture<String>();q.submit(a,()->failed,jobs::add,s->true,s->{throw new AssertionError("Failed acquisition replayed");},released::add,(s,e)->errors.add(e));failed.completeExceptionally(new IllegalStateException("test"));jobs.remove().run();check(errors.size()==1&&!q.ready(a),"Allocation error was hidden");
  q.submit(a,()->CompletableFuture.completedFuture("category"),jobs::add,s->true,s->{throw new AssertionError("Category STOP replayed");},released::add,(s,e)->errors.add(e));q.cancelMatching(s->s==a);jobs.remove().run();check(released.contains("category"),"Category STOP leaked channel");
  q.submit(a,()->CompletableFuture.completedFuture("inline"),Runnable::run,s->true,s->played.add(q.take(s).join()),released::add,(s,e)->errors.add(e));check(played.getLast().equals("inline")&&!q.ready(a),"Immediate completion broke ownership");
  System.out.println("PASS NativeSoundStartQueueChecks "+checks+" checks; nonblocking handoff, cancellation, reload, capacity, hook rejection, failure and inline completion");
 }
}
