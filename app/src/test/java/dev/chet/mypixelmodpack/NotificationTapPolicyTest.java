package dev.chet.mypixelmodpack;
import org.junit.Test;
import static org.junit.Assert.*;
public class NotificationTapPolicyTest {
 private NotificationTapPolicy.Route download(boolean ongoing,String channel,String icon,boolean action,boolean indeterminate,int value,int max){return NotificationTapPolicy.route(NotificationTapPolicy.TITANIUM,false,ongoing,channel,"downloads",icon,action,indeterminate,value,max);}
 @Test public void messagingAndExistingAppsOpenWithoutDownloadMetadata(){
  for(String pkg:new String[]{"org.kman.AquaMail","rpkandrodev.yaata","com.whatsapp","com.whatsapp.w4b","org.telegram.messenger","org.telegram.messenger.web","tw.nekomimi.nekogram","tw.nekomimi.nekogram.beta","com.android.dialer"})
   assertEquals(NotificationTapPolicy.Route.APP,NotificationTapPolicy.route(pkg,false,false,null,null,null,false,false,0,0));
  assertEquals(NotificationTapPolicy.Route.APP,NotificationTapPolicy.route("custom.dialer",true,false,null,null,null,false,false,0,0));
  assertEquals(NotificationTapPolicy.Route.NONE,NotificationTapPolicy.route("unrelated.app",false,false,null,null,null,true,false,0,0));
 }
 @Test public void completedTitaniumChannelAndOfflinePinAreRecognized(){
  assertEquals(NotificationTapPolicy.Route.COMPLETED_DOWNLOAD,download(false,"completed_downloads",null,true,false,0,0));
  assertEquals(NotificationTapPolicy.Route.COMPLETED_DOWNLOAD,download(false,"downloads","offline_pin",true,false,0,0));
 }
 @Test public void progressPausedAndFailedDownloadsAreNotOpened(){
  assertEquals(NotificationTapPolicy.Route.NONE,download(true,"completed_downloads",null,true,false,0,0));
  assertEquals(NotificationTapPolicy.Route.NONE,download(false,"completed_downloads",null,true,true,0,0));
  assertEquals(NotificationTapPolicy.Route.NONE,download(false,"completed_downloads",null,true,false,25,100));
  assertEquals(NotificationTapPolicy.Route.NONE,download(false,"downloads","ic_pause_white_24dp",true,false,0,0));
  assertEquals(NotificationTapPolicy.Route.NONE,download(false,"downloads","stat_sys_download_done",true,false,0,0));
  assertEquals(NotificationTapPolicy.Route.NONE,download(false,"completed_downloads",null,false,false,0,0));
 }
 @Test public void appRefreshCanChangeKeyButNeverApp(){
  assertTrue(NotificationTapPolicy.mayRefresh("org.kman.AquaMail","old","org.kman.AquaMail","new",NotificationTapPolicy.Route.APP));
  assertFalse(NotificationTapPolicy.mayRefresh("org.kman.AquaMail","old","rpkandrodev.yaata","new",NotificationTapPolicy.Route.APP));
 }
 @Test public void completedFileCannotBeSubstitutedByAnotherFile(){
  assertTrue(NotificationTapPolicy.mayRefresh(NotificationTapPolicy.TITANIUM,"file-a",NotificationTapPolicy.TITANIUM,"file-a",NotificationTapPolicy.Route.COMPLETED_DOWNLOAD));
  assertFalse(NotificationTapPolicy.mayRefresh(NotificationTapPolicy.TITANIUM,"file-a",NotificationTapPolicy.TITANIUM,"file-b",NotificationTapPolicy.Route.COMPLETED_DOWNLOAD));
  assertFalse(NotificationTapPolicy.mayRefresh("app","key","app","key",NotificationTapPolicy.Route.NONE));
 }
}
