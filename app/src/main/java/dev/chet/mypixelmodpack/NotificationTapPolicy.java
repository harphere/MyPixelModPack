package dev.chet.mypixelmodpack;

import java.util.Locale;

/** Pure notification routing rules; never inspect message text or downloaded filenames. */
final class NotificationTapPolicy {
    enum Route { NONE, APP, COMPLETED_DOWNLOAD }
    static final String TITANIUM="io.github.jqssun.helium";
    private NotificationTapPolicy() {}
    static boolean regularApp(String pkg) {
        return "org.kman.AquaMail".equals(pkg) || "rpkandrodev.yaata".equals(pkg)
            || "com.android.dialer".equals(pkg) || "com.google.android.dialer".equals(pkg)
            || "com.android.incallui".equals(pkg) || "com.whatsapp".equals(pkg)
            || "com.whatsapp.w4b".equals(pkg) || "org.telegram.messenger".equals(pkg)
            || "org.telegram.messenger.web".equals(pkg) || "tw.nekomimi.nekogram".equals(pkg)
            || "tw.nekomimi.nekogram.beta".equals(pkg);
    }
    static Route route(String pkg,boolean defaultPhone,boolean ongoing,String channel,String group,
                       String iconName,boolean hasContentAction,boolean indeterminate,int progress,int max) {
        if(regularApp(pkg) || defaultPhone)return Route.APP;
        if(!TITANIUM.equals(pkg) || ongoing || !hasContentAction || indeterminate || (max>0 && progress<max))return Route.NONE;
        boolean completedChannel="completed_downloads".equals(channel);
        // Chromium also uses offline_pin for completed offline-page downloads on the downloads channel.
        boolean completedIcon="offline_pin".equals(iconName) && group!=null
            && group.toLowerCase(Locale.ROOT).contains("download");
        return completedChannel || completedIcon ? Route.COMPLETED_DOWNLOAD : Route.NONE;
    }
    static boolean mayRefresh(String selectedPackage,String selectedKey,String currentPackage,String currentKey,Route route) {
        if(selectedPackage==null || !selectedPackage.equals(currentPackage))return false;
        // Refresh app/group notifications freely, but never substitute a different downloaded file.
        return route==Route.APP || (route==Route.COMPLETED_DOWNLOAD && selectedKey!=null && selectedKey.equals(currentKey));
    }
}
