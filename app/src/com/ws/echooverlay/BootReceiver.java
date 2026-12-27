package com.ws.echooverlay;
import android.content.*;
public class BootReceiver extends BroadcastReceiver{public void onReceive(Context c,Intent i){c.startService(new Intent(c,OverlayService.class));}}
