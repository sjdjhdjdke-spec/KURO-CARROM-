package com.kuro.carrom;

import android.app.Activity;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int REQUEST_CAPTURE = 4101;
    private static final int REQUEST_OVERLAY = 4102;
    private TextView status;
    private MediaProjectionManager projectionManager;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        projectionManager = (MediaProjectionManager) getSystemService(MEDIA_PROJECTION_SERVICE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 36, 28, 28);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(0xFF101014);

        TextView title = new TextView(this);
        title.setText("KURO AIM GUIDE");
        title.setTextColor(0xFFFF3B4E);
        title.setTextSize(26);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView info = new TextView(this);
        info.setText("\nLive screen-based carrom helper\n\n• Screen capture requires your approval\n• Aim overlay can be turned off anytime\n• You control and make every shot\n• Detection is experimental and must be tested in-game");
        info.setTextColor(0xFFE7E7EA);
        info.setTextSize(16);
        root.addView(info);

        Button start = new Button(this);
        start.setText("START AIM GUIDE");
        root.addView(start, new LinearLayout.LayoutParams(-1, -2));
        start.setOnClickListener(v -> beginCapture());

        Button stop = new Button(this);
        stop.setText("STOP AIM GUIDE");
        root.addView(stop, new LinearLayout.LayoutParams(-1, -2));
        stop.setOnClickListener(v -> {
            stopService(new Intent(this, AimOverlayService.class));
            status.setText("Aim Guide stopped.");
        });

        status = new TextView(this);
        status.setTextColor(0xFFFFC0C7);
        status.setText("\nStatus: Not running");
        root.addView(status);
        setContentView(root);
    }

    private void beginCapture() {
        if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
            Intent overlay = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivityForResult(overlay, REQUEST_OVERLAY);
            return;
        }
        startActivityForResult(projectionManager.createScreenCaptureIntent(), REQUEST_CAPTURE);
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == REQUEST_OVERLAY) {
            if (Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(this)) beginCapture();
            else status.setText("Overlay permission is needed to show the guide.");
        } else if (request == REQUEST_CAPTURE && result == RESULT_OK && data != null) {
            Intent service = new Intent(this, AimOverlayService.class);
            service.putExtra(AimOverlayService.EXTRA_RESULT_CODE, result);
            service.putExtra(AimOverlayService.EXTRA_RESULT_DATA, data);
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(service);
            else startService(service);
            status.setText("Screen capture approved. Detection is experimental.");
        } else if (request == REQUEST_CAPTURE) {
            status.setText("Screen capture permission was not granted.");
        }
    }
}
