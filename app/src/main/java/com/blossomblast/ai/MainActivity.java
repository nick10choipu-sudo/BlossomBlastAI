package com.blossomblast.ai;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;
import android.provider.Settings;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int REQUEST_CAPTURE = 42;
    private TextView captureStatus;
    private TextView accessStatus;
    private String mode = "BOTH";

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private Button button(String value) {
        Button b = new Button(this);
        b.setText(value);
        return b;
    }

    private boolean isAccessibilityServiceEnabled() {
        String enabledServices = Settings.Secure.getString(
                getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        );
        if (TextUtils.isEmpty(enabledServices)) {
            return false;
        }

        ComponentName target = new ComponentName(this, BlossomAccessibilityService.class);
        TextUtils.SimpleStringSplitter splitter = new TextUtils.SimpleStringSplitter(':');
        splitter.setString(enabledServices);
        while (splitter.hasNext()) {
            ComponentName enabled = ComponentName.unflattenFromString(splitter.next());
            if (target.equals(enabled)) {
                return true;
            }
        }
        return false;
    }

    private void refreshAccessibilityStatus() {
        if (accessStatus == null) return;

        if (isAccessibilityServiceEnabled()) {
            accessStatus.setText("Trợ năng: Blossom Blast AI đã được bật");
            accessStatus.setTextColor(Color.rgb(100, 220, 140));
        } else {
            accessStatus.setText("Trợ năng: chưa bật. Nhấn nút số 2, chọn Blossom Blast AI rồi bật dịch vụ.");
            accessStatus.setTextColor(Color.LTGRAY);
        }
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(12, 15, 28));
        getWindow().setNavigationBarColor(Color.rgb(12, 15, 28));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(22), dp(28), dp(22), dp(20));
        root.setBackgroundColor(Color.rgb(12, 15, 28));

        TextView title = text("BLOSSOM BLAST AI", 25, Color.rgb(255, 105, 180));
        title.setTypeface(null, 1);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView subtitle = text("GAME ASSISTANT • ANDROID", 12, Color.LTGRAY);
        subtitle.setPadding(0, dp(7), 0, dp(22));
        root.addView(subtitle);

        TextView modeTitle = text("CHẾ ĐỘ HOẠT ĐỘNG", 15, Color.WHITE);
        root.addView(modeTitle);
        LinearLayout modes = new LinearLayout(this);
        modes.setGravity(Gravity.CENTER);
        Button assist = button("HỖ TRỢ");
        Button auto = button("TỰ ĐỘNG");
        Button both = button("BOTH");
        View.OnClickListener choose = v -> {
            mode = ((Button) v).getText().toString();
            new AlertDialog.Builder(this).setMessage("Đã chọn chế độ: " + mode)
                    .setPositiveButton("OK", null).show();
        };
        assist.setOnClickListener(choose);
        auto.setOnClickListener(choose);
        both.setOnClickListener(choose);
        modes.addView(assist, new LinearLayout.LayoutParams(0, -2, 1));
        modes.addView(auto, new LinearLayout.LayoutParams(0, -2, 1));
        modes.addView(both, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(modes);

        TextView info = text("Thiết lập quyền để chuẩn bị phân tích màn hình và hỗ trợ thao tác.", 14, Color.LTGRAY);
        info.setPadding(dp(8), dp(20), dp(8), dp(12));
        root.addView(info);

        Button capture = button("1. CHO PHÉP CHIA SẺ MÀN HÌNH");
        capture.setOnClickListener(v -> {
            MediaProjectionManager manager =
                    (MediaProjectionManager) getSystemService(MEDIA_PROJECTION_SERVICE);
            startActivityForResult(manager.createScreenCaptureIntent(), REQUEST_CAPTURE);
        });
        root.addView(capture, new LinearLayout.LayoutParams(-1, -2));

        Button accessibility = button("2. MỞ CÀI ĐẶT TRỢ NĂNG");
        accessibility.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        root.addView(accessibility, new LinearLayout.LayoutParams(-1, -2));

        captureStatus = text("Chia sẻ màn hình: chưa cấp quyền", 13, Color.rgb(255, 190, 90));
        captureStatus.setPadding(0, dp(12), 0, dp(4));
        root.addView(captureStatus);

        accessStatus = text("Trợ năng: đang kiểm tra...", 13, Color.LTGRAY);
        root.addView(accessStatus);
        refreshAccessibilityStatus();

        TextView notice = text(
                "LƯU Ý: Đây là bản nền tảng thử nghiệm. Bộ nhận diện bàn hoa và thuật toán chọn nước đi chưa được tích hợp; ứng dụng hiện chưa tự chơi game.",
                13, Color.WHITE);
        notice.setBackgroundColor(Color.rgb(35, 39, 57));
        notice.setPadding(dp(14), dp(14), dp(14), dp(14));
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(-1, -2);
        np.topMargin = dp(22);
        root.addView(notice, np);

        TextView footer = text("Vivo V2425A • BlossomBlastAI 0.2.0", 11, Color.GRAY);
        footer.setPadding(0, dp(18), 0, 0);
        root.addView(footer);

        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshAccessibilityStatus();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CAPTURE && captureStatus != null) {
            if (resultCode == RESULT_OK) {
                captureStatus.setText("Chia sẻ màn hình: đã được cấp quyền trong phiên này");
                captureStatus.setTextColor(Color.rgb(100, 220, 140));
            } else {
                captureStatus.setText("Chia sẻ màn hình: chưa cấp quyền");
                captureStatus.setTextColor(Color.rgb(255, 190, 90));
            }
        }
    }
}
