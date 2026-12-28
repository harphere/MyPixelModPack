package dev.chet.mypixelmodpack;
import org.junit.Test;
import static org.junit.Assert.*;
public class IconTapGestureTest {
 @Test public void shortTapWithSmallMovementQualifies(){IconTapGesture g=new IconTapGesture();g.begin(10,10,100,8,500);assertTrue(g.update(12,11,200,1));}
 @Test public void dragCannotRecoverByReturningToStart(){IconTapGesture g=new IconTapGesture();g.begin(10,10,100,8,500);assertFalse(g.update(10,30,150,1));assertFalse(g.update(10,10,200,1));}
 @Test public void extraFingerCancelsEntireGesture(){IconTapGesture g=new IconTapGesture();g.begin(10,10,100,8,500);assertFalse(g.update(10,10,150,2));assertFalse(g.update(10,10,200,1));}
 @Test public void longPressAndCancellationDoNotQualify(){IconTapGesture g=new IconTapGesture();g.begin(10,10,100,8,500);assertFalse(g.update(10,10,601,1));g.begin(10,10,700,8,500);g.cancel();assertFalse(g.update(10,10,800,1));}
 @Test public void freshTapAfterCancelledGestureCanQualify(){IconTapGesture g=new IconTapGesture();g.begin(0,0,0,8,500);g.cancel();g.begin(1,1,1000,8,500);assertTrue(g.update(1,1,1100,1));}
 @Test public void movementReasonIncludesMaximumEvenAfterReturning(){IconTapGesture g=new IconTapGesture();g.begin(0,0,100,8,500);assertFalse(g.update(0,10,150,1));assertFalse(g.update(0,0,170,1));assertEquals("movement_exceeded_slop",g.rejectionReason());assertTrue(g.measurements().contains("max_movement_px=10"));assertTrue(g.measurements().contains("duration_ms=70"));}
 @Test public void timeoutHasDistinctReason(){IconTapGesture g=new IconTapGesture();g.begin(0,0,100,8,500);assertFalse(g.update(0,0,601,1));assertEquals("long_press_timeout",g.rejectionReason());}
 @Test public void multiplePointersHaveDistinctReason(){IconTapGesture g=new IconTapGesture();g.begin(0,0,100,8,500);assertFalse(g.update(0,0,150,2));assertEquals("pointer_count",g.rejectionReason());assertTrue(g.measurements().contains("pointers=2"));}
 @Test public void backwardsEventTimeHasDistinctReason(){IconTapGesture g=new IconTapGesture();g.begin(0,0,100,8,500);assertFalse(g.update(0,0,99,1));assertEquals("event_time_reversed",g.rejectionReason());}
 @Test public void exactThresholdsStillQualify(){IconTapGesture g=new IconTapGesture();g.begin(0,0,100,8,500);assertTrue(g.update(8,0,600,1));assertEquals("none",g.rejectionReason());}
 @Test public void diagnosticsResetForNewGesture(){IconTapGesture g=new IconTapGesture();g.begin(0,0,100,8,500);g.update(0,15,160,1);g.begin(20,20,1000,8,500);assertTrue(g.update(20,20,1010,1));assertEquals("none",g.rejectionReason());assertTrue(g.measurements().contains("max_movement_px=0"));assertTrue(g.measurements().contains("duration_ms=10"));}
}
