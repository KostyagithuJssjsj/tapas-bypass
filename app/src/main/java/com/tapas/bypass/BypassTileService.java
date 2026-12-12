package com.tapas.bypass;

import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class BypassTileService extends TileService {

    public static final String NODE = "/sys/class/power_supply/bbc/current_now";
    public static final String NORMAL_CURRENT = "3000000";

    @Override
    public void onStartListening() {
        super.onStartListening();
        refreshTile();
    }

    @Override
    public void onClick() {
        super.onClick();
        if (!isUsbConnected()) {
            refreshTile();
            return;
        }
        boolean enableBypass = !isBypassActive();
        runRoot("echo " + (enableBypass ? "0" : NORMAL_CURRENT) + " > " + NODE);
        updateTile(true, enableBypass);
    }

    private void refreshTile() {
        if (!isUsbConnected()) {
            updateTile(false, false);
        } else {
            updateTile(true, isBypassActive());
        }
    }

    private boolean isUsbConnected() {
        Intent intent = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (intent == null) return false;
        int plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0);
        return plugged != 0;
    }

    private boolean isBypassActive() {
        try {
            return Integer.parseInt(runRoot("cat " + NODE).trim()) == 0;
        } catch (Exception e) {
            return false;
        }
    }

    private void updateTile(boolean usbConnected, boolean bypassActive) {
        Tile tile = getQsTile();
        if (tile == null) return;
        if (!usbConnected) {
            tile.setState(Tile.STATE_UNAVAILABLE);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                tile.setSubtitle("Нет кабеля");
            }
        } else {
            tile.setState(bypassActive ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                tile.setSubtitle(bypassActive ? "От сети" : "Зарядка");
            }
        }
        tile.updateTile();
    }

    public static String runRoot(String cmd) {
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"su", "-c", cmd});
            BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line = br.readLine();
            p.waitFor();
            return line != null ? line : "";
        } catch (Exception e) {
            return "";
        }
    }
}
