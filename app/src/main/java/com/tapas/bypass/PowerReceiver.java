package com.tapas.bypass;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.service.quicksettings.TileService;

public class PowerReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null) return;
        if (Intent.ACTION_POWER_DISCONNECTED.equals(intent.getAction())) {
            BypassTileService.runRoot("echo " + BypassTileService.NORMAL_CURRENT + " > " + BypassTileService.NODE);
        }
        TileService.requestListeningState(context, new ComponentName(context, BypassTileService.class));
    }
}
