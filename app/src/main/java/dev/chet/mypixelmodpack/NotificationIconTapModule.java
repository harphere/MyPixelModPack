package dev.chet.mypixelmodpack;

import android.app.ActivityOptions;
import android.app.KeyguardManager;
import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Rect;
import android.graphics.drawable.Icon;
import android.service.notification.StatusBarNotification;
import android.telecom.TelecomManager;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/** One app/action per short status-bar tap. Native drag handling remains in control. */
public final class NotificationIconTapModule {
    private static final class Candidate {
        final View view;final StatusBarNotification sbn;final Rect bounds;
        Candidate(View view,StatusBarNotification sbn,Rect bounds){this.view=view;this.sbn=sbn;this.bounds=bounds;}
    }
    private static final class Request {
        final Intent launch;final StatusBarNotification sbn;final NotificationTapPolicy.Route route;
        Request(Intent launch,StatusBarNotification sbn,NotificationTapPolicy.Route route){this.launch=launch;this.sbn=sbn;this.route=route;}
    }
    private final Set<Class<?>> surfaces=new HashSet<>();
    private final ThreadLocal<Integer> dispatchDepth=ThreadLocal.withInitial(()->0);
    private final IconTapGesture gesture=new IconTapGesture();
    private Candidate target;
    private NotificationTapPolicy.Route selectedRoute=NotificationTapPolicy.Route.NONE;
    private long downTime;
    private boolean tracking;
    private Object activityStarter;

    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam load) throws Throwable {
        if(!"com.android.systemui".equals(load.processName))return;
        captureActivityStarter(load.classLoader);
        Set<Method> hooked=new HashSet<>();
        XC_MethodHook callback=new XC_MethodHook(){
            @Override protected void beforeHookedMethod(MethodHookParam p) {
                if(!(p.thisObject instanceof View) || !surface((View)p.thisObject))return;
                int depth=dispatchDepth.get();dispatchDepth.set(depth+1);p.setObjectExtra("pack_depth",Boolean.TRUE);
                // A ROM override can call another hooked superclass, or forward into PhoneStatusBarView.
                if(depth!=0)return;
                View root=(View)p.thisObject;MotionEvent event=(MotionEvent)p.args[0];
                try {handle(root,event,p);}
                catch(Throwable error){reset();note(root,"last","gesture failed: "+error.getClass().getSimpleName());}
            }
            @Override protected void afterHookedMethod(MethodHookParam p) {
                if(p.getObjectExtra("pack_depth")==null)return;
                dispatchDepth.set(Math.max(0,dispatchDepth.get()-1));
                Object old=p.getObjectExtra("pack_action");if(old==null)return;
                ((MotionEvent)p.args[0]).setAction((Integer)old);
                View root=(View)p.thisObject;
                if(p.hasThrowable()){note(root,"last","SystemUI rejected gesture cancellation");return;}
                Request request=(Request)p.getObjectExtra("pack_request");
                if(!root.post(()->open(root.getContext(),request)))note(root,"open","launch could not be queued");
            }
        };
        for(String name:new String[]{"com.android.systemui.statusbar.window.StatusBarWindowView",
                "com.android.systemui.statusbar.phone.StatusBarWindowView",
                "com.android.systemui.statusbar.phone.PhoneStatusBarView"}) {
            Class<?> type=XposedHelpers.findClassIfExists(name,load.classLoader);if(type==null)continue;
            try {Method method=type.getMethod("dispatchTouchEvent",MotionEvent.class);
                if(!hooked.contains(method)){XposedBridge.hookMethod(method,callback);hooked.add(method);}
                surfaces.add(type);
            }catch(Throwable error){XposedBridge.log("PackIconTap: touch surface unavailable: "+name+": "+error);}
        }
        if(hooked.isEmpty())throw new IllegalStateException("No supported status-bar touch surface");
        // Dispatcher reports overwrite notification_tap; keep installation details separately.
        PackRuntime.report("notification_tap_hooks","touch surfaces="+surfaces.size()+"; cancellation diagnostics active; thresholds unchanged");
    }
    private void handle(View root,MotionEvent event,XC_MethodHook.MethodHookParam p) {
        int action=event.getActionMasked();
        if(action==MotionEvent.ACTION_DOWN) {
            // Forwarded copies of the same DOWN must not reset a live candidate.
            if(tracking && downTime==event.getDownTime())return;
            if(tracking) {
                note(root,"cancel","cancelled: new_DOWN_before_release; app="+target.sbn.getPackageName()
                    +"; previous "+gesture.measurements()+"; surface="+root.getClass().getSimpleName());
            }
            reset();if(!unlocked(root.getContext())){note(root,"last","screen locked; shortcut ignored");return;}
            View bar=findBar(root);if(bar==null || !bar.isShown()){note(root,"last","touch reached "+root.getClass().getSimpleName()+"; no visible status-bar icon host");return;}
            float x=event.getRawX(),y=event.getRawY();
            ArrayList<Candidate> icons=new ArrayList<>();collect(bar,icons);
            float[] left=new float[icons.size()],top=new float[icons.size()],right=new float[icons.size()],bottom=new float[icons.size()];
            for(int i=0;i<icons.size();i++){Rect b=icons.get(i).bounds;left[i]=b.left;top[i]=b.top;right[i]=b.right;bottom[i]=b.bottom;}
            int[] at=new int[2];bar.getLocationOnScreen(at);float density=bar.getResources().getDisplayMetrics().density;
            int hit=IconTapTargeting.pick2D(x,y,at[0],at[1],at[0]+bar.getWidth(),at[1]+bar.getHeight(),left,top,right,bottom,6*density,12*density);
            if(hit<0){note(root,"last","touch reached "+root.getClass().getSimpleName()+"; no icon hit; visible notification icons="+icons.size());return;}
            Candidate chosen=icons.get(hit);
            if(!sameUser(chosen.sbn)){note(root,"last","different user/profile; no shortcut");return;}
            selectedRoute=route(root.getContext(),chosen.sbn);
            if(selectedRoute==NotificationTapPolicy.Route.NONE){note(root,"last","unsupported app or non-completed download: "+chosen.sbn.getPackageName());return;}
            target=chosen;tracking=true;downTime=event.getDownTime();
            gesture.begin(x,y,event.getEventTime(),ViewConfiguration.get(root.getContext()).getScaledTouchSlop(),ViewConfiguration.getLongPressTimeout());
            note(root,"selection","selected "+chosen.sbn.getPackageName()+"; icons="+icons.size()+"; surface="+root.getClass().getSimpleName());
            return;
        }
        if(!tracking)return;
        boolean eligible=gesture.update(event.getRawX(),event.getRawY(),event.getEventTime(),event.getPointerCount());
        if(action==MotionEvent.ACTION_CANCEL || action==MotionEvent.ACTION_POINTER_DOWN || !eligible) {
            String reason=action==MotionEvent.ACTION_CANCEL?"window_CANCEL"
                :action==MotionEvent.ACTION_POINTER_DOWN?"pointer_DOWN":gesture.rejectionReason();
            String detail="cancelled: "+reason+"; app="+target.sbn.getPackageName()
                +"; action="+MotionEvent.actionToString(event.getAction())+"; "+gesture.measurements()
                +"; same_down_time="+(downTime==event.getDownTime())
                +"; surface="+root.getClass().getSimpleName();
            // Keep cancellation evidence even if a later lock-screen touch replaces 'last'.
            note(root,"cancel",detail);note(root,"last",detail);reset();return;
        }
        if(action!=MotionEvent.ACTION_UP)return;
        if(!unlocked(root.getContext())){reset();return;}
        StatusBarNotification current=refresh(root,target,selectedRoute);
        if(current==null){reset();note(root,"last","selected app notification disappeared; no other app selected");return;}
        Intent launch=selectedRoute==NotificationTapPolicy.Route.APP
            ? root.getContext().getPackageManager().getLaunchIntentForPackage(current.getPackageName()):null;
        PendingIntent pending=current.getNotification().contentIntent;
        if(launch==null && (pending==null || (selectedRoute==NotificationTapPolicy.Route.APP && !pending.isActivity()))) {
            reset();note(root,"open","no app activity/content action for "+current.getPackageName());return;
        }
        p.setObjectExtra("pack_request",new Request(launch,current,selectedRoute));
        p.setObjectExtra("pack_action",event.getAction());
        note(root,"release","tap accepted: "+current.getPackageName()+"; "+gesture.measurements());
        // Give the outer window a clean CANCEL instead of an unfinished DOWN stream.
        event.setAction(MotionEvent.ACTION_CANCEL);reset();
    }
    private void reset(){gesture.cancel();tracking=false;target=null;selectedRoute=NotificationTapPolicy.Route.NONE;}
    private boolean surface(View view){for(Class<?> type:surfaces)if(type.isInstance(view))return true;return false;}
    private static boolean unlocked(Context context){KeyguardManager k=(KeyguardManager)context.getSystemService(Context.KEYGUARD_SERVICE);return k!=null&&!k.isKeyguardLocked();}
    private static boolean sameUser(StatusBarNotification sbn){return sbn.getUser().equals(android.os.Process.myUserHandle());}
    private static boolean named(View view,String simple){for(Class<?> type=view.getClass();type!=null;type=type.getSuperclass())if(simple.equals(type.getSimpleName()))return true;return false;}
    private static View findBar(View root){
        if(named(root,"PhoneStatusBarView"))return root;
        if(root instanceof ViewGroup){ViewGroup group=(ViewGroup)root;for(int i=0;i<group.getChildCount();i++){View found=findBar(group.getChildAt(i));if(found!=null)return found;}}
        return null;
    }
    private static StatusBarNotification notification(View view){
        for(String method:new String[]{"getNotification","getEntry"})try{
            Object value=XposedHelpers.callMethod(view,method);
            if(value instanceof StatusBarNotification)return (StatusBarNotification)value;
            if(value!=null){Object sbn=XposedHelpers.callMethod(value,"getSbn");if(sbn instanceof StatusBarNotification)return (StatusBarNotification)sbn;}
        }catch(Throwable unavailable){}
        for(String field:new String[]{"mNotification","mEntry"})try{
            Object value=XposedHelpers.getObjectField(view,field);
            if(value instanceof StatusBarNotification)return (StatusBarNotification)value;
            if(value!=null){Object sbn=XposedHelpers.callMethod(value,"getSbn");if(sbn instanceof StatusBarNotification)return (StatusBarNotification)sbn;}
        }catch(Throwable unavailable){}
        return null;
    }
    private static void collect(View view,ArrayList<Candidate> icons){
        if(!view.isShown() || view.getAlpha()<=.1f || view.getWidth()<=0)return;
        if(named(view,"StatusBarIconView")){
            StatusBarNotification sbn=notification(view);boolean visible=true;
            try{visible=((Integer)XposedHelpers.callMethod(view,"getVisibleState"))==0;}catch(Throwable unavailable){}
            Rect local=new Rect();
            if(sbn!=null && visible && view.getLocalVisibleRect(local)){
                int[] at=new int[2];view.getLocationOnScreen(at);local.offset(at[0],at[1]);icons.add(new Candidate(view,sbn,local));
            }
        }
        if(view instanceof ViewGroup){ViewGroup group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++)collect(group.getChildAt(i),icons);}
    }
    private static StatusBarNotification refresh(View root,Candidate selected,NotificationTapPolicy.Route route){
        StatusBarNotification direct=selected.view.isAttachedToWindow()?notification(selected.view):null;
        if(direct!=null && sameUser(direct) && NotificationTapPolicy.mayRefresh(selected.sbn.getPackageName(),selected.sbn.getKey(),direct.getPackageName(),direct.getKey(),route)
            && (route!=NotificationTapPolicy.Route.COMPLETED_DOWNLOAD || route(root.getContext(),direct)==route))return direct;
        View bar=findBar(root);if(bar==null)return null;
        ArrayList<Candidate> icons=new ArrayList<>();collect(bar,icons);StatusBarNotification fallback=null;
        for(Candidate candidate:icons){StatusBarNotification n=candidate.sbn;
            if(!sameUser(n) || !NotificationTapPolicy.mayRefresh(selected.sbn.getPackageName(),selected.sbn.getKey(),n.getPackageName(),n.getKey(),route))continue;
            if(route==NotificationTapPolicy.Route.COMPLETED_DOWNLOAD && route(root.getContext(),n)!=route)continue;
            if(selected.sbn.getKey().equals(n.getKey()))return n;fallback=n;
        }
        return fallback;
    }
    private static NotificationTapPolicy.Route route(Context context,StatusBarNotification sbn){
        String pkg=sbn.getPackageName();Notification n=sbn.getNotification();
        boolean phone=false;
        if(!NotificationTapPolicy.regularApp(pkg) && !NotificationTapPolicy.TITANIUM.equals(pkg))try{
            TelecomManager telecom=(TelecomManager)context.getSystemService(Context.TELECOM_SERVICE);phone=telecom!=null&&pkg.equals(telecom.getDefaultDialerPackage());
        }catch(RuntimeException unavailable){}
        if(NotificationTapPolicy.regularApp(pkg) || phone)return NotificationTapPolicy.Route.APP;
        if(!NotificationTapPolicy.TITANIUM.equals(pkg))return NotificationTapPolicy.Route.NONE;
        String iconName=null;
        if(NotificationTapPolicy.TITANIUM.equals(pkg))try{
            Icon icon=n.getSmallIcon();if(icon!=null && icon.getType()==Icon.TYPE_RESOURCE){
                String owner=icon.getResPackage();if(owner==null || owner.isEmpty())owner=pkg;
                iconName=context.getPackageManager().getResourcesForApplication(owner).getResourceEntryName(icon.getResId());
            }
        }catch(Exception unavailable){}
        return NotificationTapPolicy.route(pkg,phone,(n.flags&Notification.FLAG_ONGOING_EVENT)!=0,n.getChannelId(),n.getGroup(),iconName,
            n.contentIntent!=null,n.extras!=null && n.extras.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE,false),
            n.extras==null?0:n.extras.getInt(Notification.EXTRA_PROGRESS,0),n.extras==null?0:n.extras.getInt(Notification.EXTRA_PROGRESS_MAX,0));
    }
    private void captureActivityStarter(ClassLoader loader){
        for(String name:new String[]{"com.android.systemui.statusbar.phone.ActivityStarterImpl","com.android.systemui.activity.ActivityStarterImpl"}){
            Class<?> type=XposedHelpers.findClassIfExists(name,loader);if(type==null)continue;
            try{XposedBridge.hookAllConstructors(type,new XC_MethodHook(){@Override protected void afterHookedMethod(MethodHookParam p){if(!p.hasThrowable())activityStarter=p.thisObject;}});}
            catch(Throwable unavailable){XposedBridge.log("PackIconTap: optional ActivityStarter capture unavailable: "+name);}
        }
    }
    private Object starter(Context context){
        if(activityStarter!=null)return activityStarter;
        try{ClassLoader loader=context.getClassLoader();activityStarter=XposedHelpers.callStaticMethod(XposedHelpers.findClass("com.android.systemui.Dependency",loader),"get",XposedHelpers.findClass("com.android.systemui.plugins.ActivityStarter",loader));}
        catch(Throwable unavailable){}
        return activityStarter;
    }
    // 0 = API absent (safe to use a fallback), 1 = requested, -1 = body failed (never retry a possibly sent action).
    private int viaStarter(Context context,Object action){
        Object starter=starter(context);if(starter==null)return 0;
        try{
            Method method;
            if(action instanceof PendingIntent){method=starter.getClass().getMethod("startPendingIntentDismissingKeyguard",PendingIntent.class);method.setAccessible(true);method.invoke(starter,action);}
            else{method=starter.getClass().getMethod("postStartActivityDismissingKeyguard",Intent.class,int.class);method.setAccessible(true);method.invoke(starter,action,0);}
            return 1;
        }catch(InvocationTargetException failure){PackRuntime.report("notification_tap_open","ActivityStarter rejected launch: "+failure.getCause().getClass().getSimpleName());return -1;}
        catch(ReflectiveOperationException|RuntimeException unavailable){return 0;}
    }
    private void open(Context context,Request request){
        if(!unlocked(context) || !sameUser(request.sbn))return;
        try{
            String pkg=request.sbn.getPackageName();PendingIntent pending=request.sbn.getNotification().contentIntent;
            if(request.route==NotificationTapPolicy.Route.COMPLETED_DOWNLOAD){sendContent(context,pending,pkg);return;}
            if(request.launch!=null){
                Intent intent=request.launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);int result=viaStarter(context,intent);
                if(result!=0){if(result>0)PackRuntime.report("notification_tap_open","app launch requested: "+pkg);return;}
                try{collapse(context);context.startActivity(intent);PackRuntime.report("notification_tap_open","direct app launch requested: "+pkg);return;}
                catch(RuntimeException unavailable){/* An activity-only content action can still open the selected app. */}
            }
            if(pending!=null && pending.isActivity())sendContent(context,pending,pkg);
            else PackRuntime.report("notification_tap_open","selected app has no usable launcher/content activity: "+pkg);
        }catch(Throwable failure){PackRuntime.report("notification_tap_open","launch failed: "+failure.getClass().getSimpleName());}
    }
    private void sendContent(Context context,PendingIntent pending,String pkg)throws PendingIntent.CanceledException{
        if(pending==null || !unlocked(context))return;
        int result=viaStarter(context,pending);
        if(result!=0){if(result>0)PackRuntime.report("notification_tap_open","notification content action requested: "+pkg);return;}
        collapse(context);ActivityOptions options=ActivityOptions.makeBasic();
        options.setPendingIntentBackgroundActivityStartMode(ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED);
        pending.send(context,0,null,null,null,null,options.toBundle());
        PackRuntime.report("notification_tap_open","notification content action sent: "+pkg);
    }
    private static void collapse(Context context){
        try{
            // StatusBarManager is available inside SystemUI but its service-name constant
            // is not in the public SDK's @ServiceName list. Use the typed lookup instead.
            Class<?> managerType=Class.forName("android.app.StatusBarManager");
            Object manager=context.getSystemService(managerType);
            if(manager!=null)XposedHelpers.callMethod(manager,"collapsePanels");
        }catch(Throwable unavailable){/* Optional shade collapse; app launch remains usable. */}
    }
    private static void note(View root,String stage,String text){root.post(()->PackRuntime.report("notification_tap_"+stage,text));}
}
