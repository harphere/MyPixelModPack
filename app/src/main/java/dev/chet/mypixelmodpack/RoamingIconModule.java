package dev.chet.mypixelmodpack;

import android.view.View;
import android.view.ViewGroup;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import android.content.res.Resources;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/** Hides the SystemUI roaming presentation, never the telephony/service roaming state. */
public final class RoamingIconModule {
    private final Map<Resources,Map<Integer,Boolean>> matchesByResources=new WeakHashMap<>();
    private Object hiddenFlow;
    private boolean viewReported,flowReported,flowFailureReported;

    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam load) {
        if(!"com.android.systemui".equals(load.processName))return;
        int flowHooks=installViewModelHooks(load.classLoader);
        // Resolve resource names when a real view arrives: overlay/ROM IDs can differ,
        // and startup resources need not expose the eventual view's ID.
        XposedHelpers.findAndHookMethod(View.class,"setVisibility",int.class,new XC_MethodHook(){
            @Override protected void beforeHookedMethod(MethodHookParam p) {
                View view=(View)p.thisObject;
                if(matches(view)) {p.args[0]=View.GONE;seenView(view);}
            }
        });
        XposedHelpers.findAndHookMethod(ViewGroup.class,"addView",View.class,int.class,ViewGroup.LayoutParams.class,new XC_MethodHook(){
            @Override protected void afterHookedMethod(MethodHookParam p) {
                if(!p.hasThrowable() && p.args[0] instanceof View)hide((View)p.args[0]);
            }
        });
        for(String name:new String[]{"com.android.systemui.statusbar.pipeline.mobile.ui.binder.MobileIconBinder",
                "com.android.systemui.statusbar.StatusBarMobileView"}) {
            Class<?> type=XposedHelpers.findClassIfExists(name,load.classLoader);
            if(type==null)continue;
            for(String method:new String[]{"bind","onFinishInflate","updateState","applyMobileState"})
                XposedBridge.hookAllMethods(type,method,new XC_MethodHook(){
                    @Override protected void afterHookedMethod(MethodHookParam p) {
                        if(p.thisObject instanceof View)hide((View)p.thisObject);
                        for(Object arg:p.args)if(arg instanceof View)hide((View)arg);
                    }
                });
        }
        // Catch already-inflated views at status-bar attach/configuration boundaries.
        Class<?> statusBar=XposedHelpers.findClassIfExists("com.android.systemui.statusbar.phone.PhoneStatusBarView",load.classLoader);
        if(statusBar!=null)for(String method:new String[]{"onAttachedToWindow","onFinishInflate","onConfigurationChanged"})
            XposedBridge.hookAllMethods(statusBar,method,new XC_MethodHook(){
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    View root=(View)p.thisObject;root.post(()->hide(root));
                }
            });
        PackRuntime.report("hide_roaming_hooks","UI roaming flow getters="+flowHooks+"; resource-name view fallback active (no early exit for missing IDs)");
    }

    private int installViewModelHooks(ClassLoader loader) {
        int count=0;
        for(String name:new String[]{
                "com.android.systemui.statusbar.pipeline.mobile.ui.viewmodel.MobileIconViewModel",
                "com.android.systemui.statusbar.pipeline.mobile.ui.viewmodel.CellularIconViewModel",
                "com.android.systemui.statusbar.pipeline.mobile.ui.viewmodel.MobileIconViewModelImpl",
                "com.android.systemui.statusbar.pipeline.mobile.ui.viewmodel.LocationBasedMobileViewModel"}) {
            Class<?> type=XposedHelpers.findClassIfExists(name,loader);
            if(type==null || type.isInterface())continue;
            for(Method method:type.getDeclaredMethods()) {
                if(!("getRoaming".equals(method.getName()) || "isRoaming".equals(method.getName()) || "getIsRoaming".equals(method.getName())) || method.getParameterCount()!=0 || Modifier.isAbstract(method.getModifiers()))continue;
                try {
                    XposedBridge.hookMethod(method,new XC_MethodHook(){
                        @Override protected void afterHookedMethod(MethodHookParam p) {
                            if(p.hasThrowable())return;
                            try {
                                Class<?> resultType=method.getReturnType();
                                boolean booleanResult=resultType==boolean.class || resultType==Boolean.class;
                                Object replacement=booleanResult ? Boolean.FALSE : hiddenFlow;
                                if(replacement==null) {
                                    Class<?> factory=XposedHelpers.findClass("kotlinx.coroutines.flow.StateFlowKt",loader);
                                    replacement=XposedHelpers.callStaticMethod(factory,"MutableStateFlow",Boolean.FALSE);
                                    hiddenFlow=replacement;
                                }
                                if(booleanResult || resultType.isInstance(replacement)) {
                                    p.setResult(replacement);
                                    if(!flowReported) {flowReported=true;PackRuntime.report("hide_roaming_flow","UI-only roaming flow replaced with false: "+name);}
                                }
                            }catch(Throwable error) {
                                if(!flowFailureReported) {flowFailureReported=true;PackRuntime.report("hide_roaming_flow","UI flow replacement unavailable; view fallback remains active: "+error.getClass().getSimpleName());}
                            }
                        }
                    });
                    count++;
                }catch(Throwable error){XposedBridge.log("PackRoaming: getter hook unavailable: "+name+": "+error);}
            }
        }
        return count;
    }

    static boolean roamingResourceName(String name) {
        return "mobile_roaming".equals(name) || "mobile_roaming_space".equals(name)
            || "mobile_roaming_icon".equals(name) || "mobile_roaming_indicator".equals(name);
    }
    private boolean matches(View view) {
        int id=view.getId();if(id==View.NO_ID || id==0)return false;
        Map<Integer,Boolean> matchedIds=matchesByResources.get(view.getResources());
        if(matchedIds==null) {matchedIds=new HashMap<>();matchesByResources.put(view.getResources(),matchedIds);}
        Boolean known=matchedIds.get(id);if(known!=null)return known;
        try {
            boolean match=roamingResourceName(view.getResources().getResourceEntryName(id));
            matchedIds.put(id,match);return match;
        }catch(RuntimeException unavailable){return false;}
    }
    private void hide(View view) {
        if(matches(view)) {view.setVisibility(View.GONE);seenView(view);}
        if(view instanceof ViewGroup) {ViewGroup group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++)hide(group.getChildAt(i));}
    }
    private void seenView(View view) {
        if(!viewReported) {viewReported=true;PackRuntime.report("hide_roaming_view","Roaming view/spacer hidden: "+view.getResources().getResourceEntryName(view.getId()));}
    }
}
