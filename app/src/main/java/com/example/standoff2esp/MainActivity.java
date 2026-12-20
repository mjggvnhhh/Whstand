package com.example.standoff2esp;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int REQUEST_OVERLAY = 1001;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 36, 28, 28);
        root.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView title = new TextView(this);
        title.setText("ESP Overlay — prototype");
        title.setTextSize(22);
        root.addView(title);

        TextView info = new TextView(this);
        info.setPadding(0, 20, 0, 20);
        info.setText("POCO X3 NFC • Android 12 • ARM64\n\nThis build provides a floating control panel only. It does not detect players or reveal opponents through walls.");
        root.addView(info);

        Button permission = new Button(this);
        permission.setText("Grant overlay permission");
        permission.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
                startActivityForResult(i, REQUEST_OVERLAY);
            } else startOverlay();
        });
        root.addView(permission);

        Button start = new Button(this);
        start.setText("Start floating panel");
        start.setOnClickListener(v -> {
            if (Settings.canDrawOverlays(this)) startOverlay();
            else permission.performClick();
        });
        root.addView(start);

        Button stop = new Button(this);
        stop.setText("Stop panel");
        stop.setOnClickListener(v -> stopService(new Intent(this, OverlayService.class)));
        root.addView(stop);
        setContentView(root);
    }

    private void startOverlay() {
        startService(new Intent(this, OverlayService.class));
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_OVERLAY && Settings.canDrawOverlays(this)) startOverlay();
    }
}
