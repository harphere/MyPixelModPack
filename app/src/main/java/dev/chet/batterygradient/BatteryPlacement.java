package dev.chet.batterygradient;

import android.view.View;
import android.view.ViewGroup;

/** Follow Iconify's battery row structurally, including swapped rows and landscape single-row mode. */
final class BatteryPlacement {
    static final String END_SIDE = "dual_statusbar_end_side";
    static final String ICONIFY_BATTERY = "iconify_sb_battery_icon";
    private BatteryPlacement() {}

    static View anchor(View root, ViewGroup systemIcons, View previous) {
        View tagged=root.findViewWithTag(ICONIFY_BATTERY);
        if(tagged!=null) return tagged;
        // Keep the original anchor after Iconify reparents it out of system_icons.
        if(previous!=null && previous.isAttachedToWindow() && within(previous,root)) return previous;
        for(int i=systemIcons.getChildCount()-1;i>=0;i--) {
            View child=systemIcons.getChildAt(i);
            if("ComposeView".equals(child.getClass().getSimpleName())) return child;
        }
        int id=root.getResources().getIdentifier("battery","id","com.android.systemui");
        return id==0 ? null : root.findViewById(id);
    }

    static ViewGroup destination(View root, ViewGroup systemIcons, View anchor) {
        View end=root.findViewWithTag(END_SIDE);
        if(end instanceof ViewGroup) {
            ViewGroup rows=(ViewGroup)end;
            View signalRow=branch(systemIcons,rows);
            View batteryRow=branch(anchor,rows);
            if(batteryRow instanceof ViewGroup && batteryRow!=signalRow) return (ViewGroup)batteryRow;
            // Logical battery row is the sibling of the signal row, not always child zero.
            // Iconify swaps these children and changes orientation for single-row mode.
            if(signalRow!=null && rows.getChildCount()==2) {
                for(int i=0;i<2;i++) {
                    View row=rows.getChildAt(i);
                    if(row!=signalRow && row instanceof ViewGroup) return (ViewGroup)row;
                }
            }
        }
        if(anchor!=null && anchor.getParent() instanceof ViewGroup && within(anchor,root))
            return (ViewGroup)anchor.getParent();
        return systemIcons;
    }

    private static View branch(View view,ViewGroup ancestor) {
        if(view==null || view==ancestor) return null;
        View current=view;
        while(current.getParent() instanceof View) {
            if(current.getParent()==ancestor) return current;
            current=(View)current.getParent();
        }
        return null;
    }
    private static boolean within(View view,View root) {
        for(View current=view;current!=null;current=current.getParent() instanceof View ? (View)current.getParent() : null)
            if(current==root) return true;
        return false;
    }
}
