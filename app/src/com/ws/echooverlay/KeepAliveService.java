package com.ws.echooverlay;
import android.accessibilityservice.AccessibilityService;import android.content.Intent;import android.view.accessibility.AccessibilityEvent;
public class KeepAliveService extends AccessibilityService{
 protected void onServiceConnected(){startService(new Intent(this,OverlayService.class));}
 public void onAccessibilityEvent(AccessibilityEvent e){}
 public void onInterrupt(){}
}
