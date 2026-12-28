package com.atlanticpho.destiny2mod.client.animation;

/** Explicit MC transport bridge. Publication age is supplied by the server;
 * elapsed simulation ticks come from a local ordinal, never corrected world time.
 * This does not estimate unobserved one-way network latency. */
public final class NativeSkillCastClock {
    private final long serverStart,serverPublication;
    private final double receivedOrdinal,publicationAge;
    private double elapsed;
    private double observedPublicationAge,observedPublicationOrdinal;
    public NativeSkillCastClock(long serverStart,long serverPublication,double receivedOrdinal){
        if(serverStart<0||serverPublication<serverStart||!Double.isFinite(receivedOrdinal))throw new IllegalArgumentException("Actual publication and receipt clock required");
        this.serverStart=serverStart;this.serverPublication=serverPublication;this.receivedOrdinal=receivedOrdinal;
        publicationAge=(double)serverPublication-serverStart;elapsed=publicationAge;
        observedPublicationAge=publicationAge;observedPublicationOrdinal=receivedOrdinal;
    }
    public double elapsedTicks(double ordinal){
        if(!Double.isFinite(ordinal))throw new IllegalArgumentException("Actual local simulation ordinal required");
        elapsed=Math.max(elapsed,Math.max(publicationAge+Math.max(0,ordinal-receivedOrdinal),
            observedPublicationAge+Math.max(0,ordinal-observedPublicationOrdinal)));return elapsed;
    }
    /** A later real authority publication is a lower bound at receipt, not an
     * estimate of unobserved latency or a corrected client-world timestamp. */
    public void observePublication(long publication,double ordinal){
        if(publication<serverStart||!Double.isFinite(ordinal))throw new IllegalArgumentException("Actual later publication required");
        double now=elapsedTicks(ordinal),age=(double)publication-serverStart;
        if(age>now){observedPublicationAge=age;observedPublicationOrdinal=ordinal;elapsed=age;}
    }
    public double lastElapsedTicks(){return elapsed;}
    public long serverStart(){return serverStart;}
    public long serverPublication(){return serverPublication;}
    public double publicationAgeTicks(){return publicationAge;}
    public double receivedOrdinal(){return receivedOrdinal;}
}
