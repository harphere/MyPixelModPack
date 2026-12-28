package dev.chet.mypixelmodpack;

/** Gesture eligibility only; no Android dependencies or event consumption. */
final class IconTapGesture {
    private boolean active;
    private float x,y,slop;
    private long time,timeout;
    private long elapsed;
    private double maxDistance;
    private int pointers;
    private String rejection="none";
    void begin(float x,float y,long time,float slop,long timeout) {
        this.x=x; this.y=y; this.time=time; this.slop=slop; this.timeout=timeout; active=true;
        elapsed=0;maxDistance=0;pointers=1;rejection="none";
    }
    boolean update(float x,float y,long time,int pointers) {
        elapsed=time-this.time;this.pointers=pointers;
        maxDistance=Math.max(maxDistance,Math.hypot(x-this.x,y-this.y));
        // Keep the original thresholds and preserve the first reason through later events.
        if(active) {
            if(pointers!=1)rejection="pointer_count";
            else if(time<this.time)rejection="event_time_reversed";
            else if(elapsed>timeout)rejection="long_press_timeout";
            else if(maxDistance>slop)rejection="movement_exceeded_slop";
            if(!"none".equals(rejection))active=false;
        }
        return active;
    }
    String rejectionReason(){return rejection;}
    String measurements(){
        return "duration_ms="+elapsed+"; max_movement_px="+Math.round(maxDistance)
            +"; slop_px="+Math.round(slop)+"; timeout_ms="+timeout+"; pointers="+pointers;
    }
    void cancel() { active=false; }
}
