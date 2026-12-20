package com.blossomblast.ai;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityService.ScreenshotResult;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.hardware.HardwareBuffer;
import android.os.Build;
import android.view.Gravity;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * User-controlled companion overlay. Screen capture is requested only after
 * the user taps the capture button. This milestone does not issue game taps.
 */
public class BlossomAccessibilityService extends AccessibilityService {
    private WindowManager windowManager;
    private LinearLayout panel;
    private TextView status;
    private boolean attached;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        showPanel();
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private Button makeButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(11);
        return button;
    }

    private void showPanel() {
        if (attached || windowManager == null) return;
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(8), dp(6), dp(8), dp(6));
        panel.setBackgroundColor(Color.rgb(29, 32, 49));

        TextView heading = new TextView(this);
        heading.setText("BLOSSOM AI 0.8.0");
        heading.setTextColor(Color.rgb(255, 125, 190));
        heading.setTextSize(13);
        heading.setPadding(dp(4), dp(2), dp(4), dp(4));
        panel.addView(heading);

        status = new TextView(this);
        status.setText("Sẵn sàng. Nhấn chụp để kiểm tra quyền.");
        status.setTextColor(Color.WHITE);
        status.setTextSize(10);
        panel.addView(status);

        Button capture = makeButton("CHỤP MÀN HÌNH");
        capture.setOnClickListener(v -> captureScreen());
        panel.addView(capture);

        Button hide = makeButton("ẨN BẢNG NỔI");
        hide.setOnClickListener(v -> removePanel());
        panel.addView(hide);

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                dp(184), WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.END;
        params.x = dp(8);
        params.y = dp(90);
        try {
            windowManager.addView(panel, params);
            attached = true;
        } catch (RuntimeException e) {
            attached = false;
        }
    }

    private void captureScreen() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            status.setText("Chụp màn hình cần Android 11 trở lên.");
            return;
        }
        status.setText("Đang yêu cầu chụp màn hình…");
        takeScreenshot(android.view.Display.DEFAULT_DISPLAY, getMainExecutor(),
                new TakeScreenshotCallback() {
                    @Override
                    public void onSuccess(ScreenshotResult result) {
                        HardwareBuffer buffer = result.getHardwareBuffer();
                        Bitmap bitmap = null;
                        try {
                            bitmap = Bitmap.wrapHardwareBuffer(buffer, result.getColorSpace());
                            if (bitmap != null) {
                                status.setText("Đã chụp: " + bitmap.getWidth() + " × "
                                        + bitmap.getHeight()
                                        + ". Bản 0.8.0 chưa tự nhận diện hoa.");
                            } else {
                                status.setText("Không đọc được ảnh màn hình.");
                            }
                        } finally {
                            if (bitmap != null) bitmap.recycle();
                            buffer.close();
                        }
                    }

                    @Override
                    public void onFailure(int errorCode) {
                        status.setText("Chụp thất bại (mã " + errorCode
                                + "). Kiểm tra game đang hiển thị rồi thử lại.");
                    }
                });
    }

    private void removePanel() {
        if (attached && panel != null && windowManager != null) {
            try { windowManager.removeView(panel); } catch (RuntimeException ignored) { }
        }
        attached = false;
        panel = null;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // No game content is read or acted on automatically in this milestone.
    }

    @Override
    public void onInterrupt() {
        if (status != null) status.setText("Dịch vụ bị tạm dừng.");
    }

    @Override
    public void onDestroy() {
        removePanel();
        super.onDestroy();
    }
}
