package com.atlanticpho.destiny2mod.client.skin;

import java.util.HashMap;
import java.util.Map;

/** Request leases belong to one resource generation and one attempt, including after a clear. */
final class SkinLoadRequests<K> {
    // Client retry backoff, not a weapon/material source parameter.
    static final long RETRY_MILLIS=2_000;
    static final class Ticket {
        final long generation;
        private Ticket(long generation){this.generation=generation;}
    }
    private record Failure(long generation,long retryAt){}
    private final Map<K,Ticket> pending=new HashMap<>();
    private final Map<K,Failure> failures=new HashMap<>();

    synchronized Ticket begin(K key,long generation,long now){
        var failed=failures.get(key);
        if(failed!=null&&failed.generation()==generation&&now<failed.retryAt())return null;
        var current=pending.get(key);
        if(current!=null&&current.generation==generation)return null;
        var ticket=new Ticket(generation);pending.put(key,ticket);return ticket;
    }
    synchronized boolean succeeded(K key,Ticket ticket,long generation){
        if(!pending.remove(key,ticket)||ticket.generation!=generation)return false;
        failures.remove(key);
        return true;
    }
    /** Return true only for the first warning in this generation; retries remain bounded. */
    synchronized boolean failed(K key,Ticket ticket,long generation,long now,boolean permanent){
        if(!pending.remove(key,ticket)||ticket.generation!=generation)return false;
        var old=failures.put(key,new Failure(generation,permanent?Long.MAX_VALUE:now+RETRY_MILLIS));
        return old==null||old.generation()!=generation;
    }
    synchronized boolean hasFailed(K key,long generation){
        var failed=failures.get(key);return failed!=null&&failed.generation()==generation;
    }
    synchronized void clear(){pending.clear();failures.clear();}
}
