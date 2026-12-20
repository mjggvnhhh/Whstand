package com.example.standoff2esp;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

public class OverlayService extends Service {
    private WindowManager wm;
    private LinearLayout panel;
    private WindowManager.LayoutParams params;

    @Override public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(18, 12, 18, 12);
        panel.setBackgroundColor(0xDD202830);

        TextView header = new TextView(this);
        header.setText("ESP PANEL  •  drag");
        header.setTextColor(Color.WHITE);
        header.setTextSize(14);
        panel.addView(header);

        String[] items = {"BOX  [UI]", "SKELETON  [UI]", "NICKNAME  [UI]",
                          "HEALTH  [UI]", "DISTANCE  [UI]", "TRACERS  [UI]"};
        for (String item : items) {
            TextView row = new TextView(this);
            row.setText("○  " + item);
            row.setTextColor(0xFFB8F4D0);
            row.setTextSize(13);
            row.setPadding(0, 7, 0, 7);
            panel.addView(row);
        }
        params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 24;
        params.y = 180;

        panel.setOnTouchListener(new android.view.View.OnTouchListener() {
            int startX, startY;
            float downX, downY;
            @Override public boolean onTouch(android.view.View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    startX = params.x; startY = params.y;
                    downX = e.getRawX(); downY = e.getRawY(); return true;
                }
                if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    params.x = startX + (int)(e.getRawX() - downX);
                    params.y = startY + (int)(e.getRawY() - downY);
                    wm.updateViewLayout(panel, params); return true;
                }
                return e.getAction() == MotionEvent.ACTION_UP;
            }
        });
        wm.addView(panel, params);
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        return START_NOT_STICKY;
    }

    @Override public void onDestroy() {
        if (panel != null && panel.isAttachedToWindow()) wm.removeView(panel);
        panel = null;
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
