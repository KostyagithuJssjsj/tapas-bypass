package com.tapas.bypass;

import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class BypassTileService extends TileService {

    private static final String NODE = "/sys/class/power_supply/bbc/current_now";
    private static final String NORMAL_CURRENT = "3000000";

    @Override
    public void onStartListening() {
        super.onStartListening();
        updateState(isBypassActive());
    }

    @Override
    public void onClick() {
        super.onClick();
        boolean enableBypass = !isBypassActive();
        runRoot("echo " + (enableBypass ? "0" : NORMAL_CURRENT) + " > " + NODE);
        updateState(enableBypass);
    }

    private boolean isBypassActive() {
        String out = runRoot("cat " + NODE);
        try {
            return Integer.parseInt(out.trim()) == 0;
        } catch (Exception e) {
            return false;
        }
    }

    private void updateState(boolean active) {
        Tile tile = getQsTile();
        if (tile == null) return;
        tile.setState(active ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.setSubtitle(active ? "От сети" : "Зарядка");
        }
        tile.updateTile();
    }

    private String runRoot(String cmd) {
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
