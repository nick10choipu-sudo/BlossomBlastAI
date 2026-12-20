package com.blossomblast.ai;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.media.MediaProjectionManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.InputStream;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int REQUEST_CAPTURE = 42;
    private static final int REQUEST_IMAGE = 43;
    private TextView captureStatus, accessStatus, imageStatus, resultView;
    private EditText rowsInput, colsInput;
    private Bitmap boardBitmap;
    private String mode = "BOTH";

    private int dp(float value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }
    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size);
        t.setTextColor(color); t.setGravity(Gravity.CENTER); return t;
    }
    private Button button(String value) { Button b = new Button(this); b.setText(value); return b; }

    private boolean isAccessibilityServiceEnabled() {
        String enabledServices = Settings.Secure.getString(getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (TextUtils.isEmpty(enabledServices)) return false;
        ComponentName target = new ComponentName(this, BlossomAccessibilityService.class);
        TextUtils.SimpleStringSplitter splitter = new TextUtils.SimpleStringSplitter(':');
        splitter.setString(enabledServices);
        while (splitter.hasNext()) {
            ComponentName enabled = ComponentName.unflattenFromString(splitter.next());
            if (target.equals(enabled)) return true;
        }
        return false;
    }
    private void refreshAccessibilityStatus() {
        if (accessStatus == null) return;
        boolean enabled = isAccessibilityServiceEnabled();
        accessStatus.setText(enabled ? "Trợ năng: Blossom Blast AI đã được bật" :
                "Trợ năng: chưa bật. Mở Cài đặt trợ năng để cấp quyền.");
        accessStatus.setTextColor(enabled ? Color.rgb(100,220,140) : Color.LTGRAY);
    }
    private void chooseImage() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        startActivityForResult(intent, REQUEST_IMAGE);
    }
    private int hueBucket(float hue) {
        if (hue < 15 || hue >= 345) return 0; // red
        if (hue < 40) return 1;               // orange
        if (hue < 70) return 2;               // yellow
        if (hue < 165) return 3;              // green
        if (hue < 200) return 4;              // cyan
        if (hue < 255) return 5;              // blue
        if (hue < 290) return 6;              // purple
        return 7;                             // pink
    }
    private String bucketName(int bucket) {
        switch(bucket) {
            case 0: return "ĐỎ";
            case 1: return "CAM";
            case 2: return "VÀNG";
            case 3: return "LỤC";
            case 4: return "LAM";
            case 5: return "XANH DƯƠNG";
            case 6: return "TÍM";
            case 7: return "HỒNG";
            default: return "KHÔNG RÕ";
        }
    }
    private String analyzeCell(int left, int top, int right, int bottom) {
        int insetX = Math.max(1, (right-left)/5), insetY = Math.max(1, (bottom-top)/5);
        int[] bins = new int[8]; int valid = 0;
        float[] hsv = new float[3];
        for (int y=top+insetY; y<bottom-insetY; y+=2) {
            for (int x=left+insetX; x<right-insetX; x+=2) {
                int pixel = boardBitmap.getPixel(x,y);
                Color.colorToHSV(pixel,hsv);
                if (hsv[1] < 0.20f || hsv[2] < 0.18f) continue;
                int bin = hueBucket(hsv[0]);
                bins[bin]++; valid++;
            }
        }
        if (valid < 5) return "KHÔNG RÕ";
        int best=0;
        for(int i=1;i<bins.length;i++) if(bins[i]>bins[best]) best=i;
        float hue=(best*45f)+22.5f;
        String name=bucketName(best);
        int confidence=(int)(100f*bins[best]/valid);
        return name+" "+confidence+"%";
    }
    private void analyzeBoard() {
        if (boardBitmap == null) { imageStatus.setText("Hãy chọn ảnh chụp bàn chơi trước."); return; }
        int rows, cols;
        try {
            rows=Integer.parseInt(rowsInput.getText().toString().trim());
            cols=Integer.parseInt(colsInput.getText().toString().trim());
        } catch(Exception e) { resultView.setText("Nhập số hàng và số cột hợp lệ."); return; }
        if(rows<3 || rows>20 || cols<3 || cols>20) {
            resultView.setText("Số hàng/cột phải từ 3 đến 20."); return;
        }
        StringBuilder out=new StringBuilder();
        out.append("KẾT QUẢ PHÂN TÍCH MÀU • ").append(rows).append(" × ").append(cols).append("\n");
        out.append("Ảnh: ").append(boardBitmap.getWidth()).append(" × ").append(boardBitmap.getHeight()).append("\n\n");
        int width=boardBitmap.getWidth(), height=boardBitmap.getHeight();
        for(int r=0;r<rows;r++) {
            out.append(String.format(Locale.US,"%02d | ",r+1));
            int top=(int)((long)r*height/rows), bottom=(int)((long)(r+1)*height/rows);
            for(int c=0;c<cols;c++) {
                int left=(int)((long)c*width/cols), right=(int)((long)(c+1)*width/cols);
                out.append(String.format(Locale.US,"%-13s",analyzeCell(left,top,right,bottom)));
            }
            out.append("\n");
        }
        out.append("\nLưu ý: Đây là nhận diện màu theo lưới đều, chưa nhận diện hình dạng/loại hoa và chưa suy luận nước đi. Cần ảnh bàn chơi rõ, cắt sát vùng bàn và nhập đúng số hàng/cột.");
        resultView.setText(out.toString());
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(12,15,28));
        getWindow().setNavigationBarColor(Color.rgb(12,15,28));
        LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18),dp(18),dp(18),dp(20)); root.setBackgroundColor(Color.rgb(12,15,28));
        ScrollView scroll=new ScrollView(this); scroll.addView(root);
        TextView title=text("BLOSSOM BLAST AI",25,Color.rgb(255,105,180)); title.setTypeface(null,1);
        root.addView(title,new LinearLayout.LayoutParams(-1,-2));
        root.addView(text("GAME ASSISTANT • BOARD SCAN 0.5.0",12,Color.LTGRAY));
        TextView modeTitle=text("CHẾ ĐỘ HOẠT ĐỘNG",15,Color.WHITE);
        LinearLayout modes=new LinearLayout(this); modes.setGravity(Gravity.CENTER);
        for(String label:new String[]{"HỖ TRỢ","TỰ ĐỘNG","BOTH"}) {
            Button b=button(label); b.setOnClickListener(v->{mode=label; new AlertDialog.Builder(this).setMessage("Đã chọn: "+mode).setPositiveButton("OK",null).show();});
            modes.addView(b,new LinearLayout.LayoutParams(0,-2,1));
        }
        root.addView(modeTitle); root.addView(modes);
        TextView intro=text("Cấp quyền cần thiết và thử phân tích ảnh bàn hoa.",14,Color.LTGRAY);
        intro.setPadding(0,dp(14),0,dp(8)); root.addView(intro);
        Button capture=button("1. CHO PHÉP CHIA SẺ MÀN HÌNH");
        capture.setOnClickListener(v->{MediaProjectionManager m=(MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE);startActivityForResult(m.createScreenCaptureIntent(),REQUEST_CAPTURE);});
        root.addView(capture);
        Button accessibility=button("2. MỞ CÀI ĐẶT TRỢ NĂNG");
        accessibility.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        root.addView(accessibility);
        captureStatus=text("Chia sẻ màn hình: cần cấp quyền trong phiên",13,Color.LTGRAY); root.addView(captureStatus);
        accessStatus=text("Trợ năng: đang kiểm tra",13,Color.LTGRAY); root.addView(accessStatus); refreshAccessibilityStatus();

        TextView scanTitle=text("THỬ NGHIỆM NHẬN DIỆN BÀN HOA",17,Color.rgb(255,150,200));
        scanTitle.setPadding(0,dp(20),0,dp(8)); root.addView(scanTitle);
        Button pick=button("CHỌN ẢNH CHỤP BÀN CHƠI");
        pick.setOnClickListener(v->chooseImage()); root.addView(pick);
        imageStatus=text("Chưa chọn ảnh.",13,Color.LTGRAY); root.addView(imageStatus);
        LinearLayout dimensions=new LinearLayout(this); dimensions.setGravity(Gravity.CENTER);
        rowsInput=new EditText(this); rowsInput.setSingleLine(true); rowsInput.setText("8"); rowsInput.setHint("Số hàng"); rowsInput.setTextColor(Color.WHITE); rowsInput.setHintTextColor(Color.GRAY); rowsInput.setInputType(2);
        colsInput=new EditText(this); colsInput.setSingleLine(true); colsInput.setText("8"); colsInput.setHint("Số cột"); colsInput.setTextColor(Color.WHITE); colsInput.setHintTextColor(Color.GRAY); colsInput.setInputType(2);
        dimensions.addView(rowsInput,new LinearLayout.LayoutParams(0,dp(54),1));
        dimensions.addView(colsInput,new LinearLayout.LayoutParams(0,dp(54),1)); root.addView(dimensions);
        Button scan=button("PHÂN TÍCH MÀU TỪNG Ô"); scan.setOnClickListener(v->analyzeBoard()); root.addView(scan);
        resultView=text("Kết quả nhận diện sẽ xuất hiện ở đây.",12,Color.WHITE);
        resultView.setGravity(Gravity.START); resultView.setPadding(dp(10),dp(12),dp(10),dp(12));
        resultView.setBackgroundColor(Color.rgb(35,39,57)); root.addView(resultView);
        TextView note=text("BẢN THỬ NGHIỆM 0.5.0: bộ phân tích màu đang được sửa nền tảng. Chưa hỗ trợ gợi ý nước đi trên bàn hoa so le; không dùng kết quả màu để tự thao tác game.",12,Color.LTGRAY);
        note.setPadding(0,dp(14),0,dp(8)); root.addView(note);
        root.addView(text("Vivo V2425A • BlossomBlastAI 0.5.0",11,Color.GRAY));
        setContentView(scroll);
    }
    @Override protected void onResume(){super.onResume();refreshAccessibilityStatus();}
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
        super.onActivityResult(requestCode,resultCode,data);
        if(resultCode!=RESULT_OK || data==null)return;
        if(requestCode==REQUEST_CAPTURE && captureStatus!=null){
            captureStatus.setText("Chia sẻ màn hình: đã cấp quyền trong phiên này");
            captureStatus.setTextColor(Color.rgb(100,220,140));
        } else if(requestCode==REQUEST_IMAGE && data.getData()!=null){
            try(InputStream in=getContentResolver().openInputStream(data.getData())){
                boardBitmap=BitmapFactory.decodeStream(in);
                imageStatus.setText(boardBitmap==null?"Không đọc được ảnh. Hãy chọn ảnh PNG/JPG khác.":"Đã chọn ảnh: "+boardBitmap.getWidth()+" × "+boardBitmap.getHeight());
            }catch(Exception e){imageStatus.setText("Không mở được ảnh: "+e.getMessage());}
        }
    }
}
