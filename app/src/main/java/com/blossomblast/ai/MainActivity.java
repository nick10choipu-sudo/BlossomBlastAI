package com.blossomblast.ai;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends Activity {
    private static final int REQUEST_IMAGE=43;
    private BoardEditorView boardView;
    private TextView imageStatus, pointStatus, resultView;
    private Bitmap boardBitmap;
    private int explored;

    private int dp(float v) { return (int)(v*getResources().getDisplayMetrics().density+0.5f); }
    private TextView label(String s,int size,int color) {
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER); return t;
    }
    private Button button(String s) { Button b=new Button(this); b.setText(s); return b; }

    private void chooseImage() {
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("image/*"); startActivityForResult(i,REQUEST_IMAGE);
    }
    private String classifyAt(float x,float y) {
        if(boardBitmap==null) return "KHÔNG RÕ";
        int radius=Math.max(3,Math.min(14,Math.min(boardBitmap.getWidth(),boardBitmap.getHeight())/90));
        int[] bins=new int[8]; float[] hsv=new float[3]; int valid=0;
        int cx=Math.round(x), cy=Math.round(y);
        for(int yy=Math.max(0,cy-radius);yy<=Math.min(boardBitmap.getHeight()-1,cy+radius);yy+=2) {
            for(int xx=Math.max(0,cx-radius);xx<=Math.min(boardBitmap.getWidth()-1,cx+radius);xx+=2) {
                Color.colorToHSV(boardBitmap.getPixel(xx,yy),hsv);
                if(hsv[1]<0.35f || hsv[2]<0.25f) continue;
                float h=hsv[0];
                int bin=(h<15||h>=345)?0:(h<40?1:(h<70?2:(h<165?3:(h<200?4:(h<255?5:(h<290?6:7))))));
                bins[bin]++; valid++;
            }
        }
        if(valid<3) return "KHÔNG RÕ";
        int best=0; for(int i=1;i<8;i++) if(bins[i]>bins[best]) best=i;
        String[] names={"ĐỎ","CAM","VÀNG","LỤC","LAM","XANH DƯƠNG","TÍM","HỒNG"};
        return names[best];
    }
    private double distance(BoardEditorView.Point a,BoardEditorView.Point b) {
        double dx=a.x-b.x,dy=a.y-b.y; return Math.sqrt(dx*dx+dy*dy);
    }
    private double adjacencyThreshold(List<BoardEditorView.Point> p) {
        ArrayList<Double> nearest=new ArrayList<>();
        for(int i=0;i<p.size();i++) {
            double d=Double.MAX_VALUE;
            for(int j=0;j<p.size();j++) if(i!=j) d=Math.min(d,distance(p.get(i),p.get(j)));
            if(d<Double.MAX_VALUE) nearest.add(d);
        }
        if(nearest.isEmpty()) return 0;
        Collections.sort(nearest);
        double median=nearest.get(nearest.size()/2);
        return median*1.62;
    }
    private void dfs(int current,int color,List<List<Integer>> graph,boolean[] used,
                     ArrayList<Integer> path,ArrayList<Integer> best,int[] budget) {
        if(--budget[0]<=0) return;
        if(path.size()>best.size()) { best.clear(); best.addAll(path); }
        for(int next:graph.get(current)) if(!used[next] && color==next) {
            // color is encoded as the point's group id in this overload.
            used[next]=true; path.add(next);
            dfs(next,color,graph,used,path,best,budget);
            path.remove(path.size()-1); used[next]=false;
        }
    }
    private List<Integer> findSuggestion(List<BoardEditorView.Point> points) {
        int n=points.size();
        ArrayList<Integer> best=new ArrayList<>();
        if(n<3) return best;
        double threshold=adjacencyThreshold(points);
        ArrayList<List<Integer>> graph=new ArrayList<>();
        for(int i=0;i<n;i++) graph.add(new ArrayList<>());
        for(int i=0;i<n;i++) for(int j=i+1;j<n;j++) {
            if(points.get(i).color.equals(points.get(j).color) &&
                    !points.get(i).color.equals("KHÔNG RÕ") &&
                    distance(points.get(i),points.get(j))<=threshold) {
                graph.get(i).add(j); graph.get(j).add(i);
            }
        }
        boolean[] used=new boolean[n];
        int[] budget={120000};
        for(int start=0;start<n && budget[0]>0;start++) {
            used[start]=true; ArrayList<Integer> path=new ArrayList<>(); path.add(start);
            dfs(start,start,graph,used,path,best,budget);
            used[start]=false;
        }
        return best;
    }
    private void solve() {
        List<BoardEditorView.Point> points=boardView.getPoints();
        if(points.size()<3) {
            resultView.setText("Hãy đánh dấu ít nhất 3 bông hoa cùng màu trên ảnh. Chạm vào tâm từng bông hoa.");
            return;
        }
        List<Integer> path=findSuggestion(points);
        boardView.setSuggestedPath(path);
        if(path.size()<3) {
            resultView.setText("Chưa tìm thấy chuỗi 3 bông cùng màu liền kề. Hãy kiểm tra các điểm đã đánh dấu, đặc biệt tâm hoa và các hoa bị bỏ sót.");
            return;
        }
        StringBuilder s=new StringBuilder();
        s.append("NƯỚC ĐI ĐỀ XUẤT\nNối ").append(path.size()).append(" bông hoa ").append(points.get(path.get(0)).color).append(".\n");
        s.append("Thứ tự điểm: ");
        for(int i=0;i<path.size();i++) s.append("#").append(path.get(i)+1).append(i+1==path.size()?"":" → ");
        s.append("\nĐường nối màu vàng đã đánh dấu trên ảnh.\n\nLưu ý: gợi ý dựa trên các tâm hoa bạn đã đánh dấu; kiểm tra đường nối có hợp lệ trong game trước khi chạm. Đây chưa phải nhận diện tự động.");
        resultView.setText(s.toString());
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(12,15,28));
        getWindow().setNavigationBarColor(Color.rgb(12,15,28));
        LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(14),dp(14),dp(14),dp(18)); root.setBackgroundColor(Color.rgb(12,15,28));
        ScrollView scroll=new ScrollView(this); scroll.addView(root);
        TextView title=label("BLOSSOM BLAST AI",25,Color.rgb(255,105,180)); title.setTypeface(null,1);
        root.addView(title); root.addView(label("SMART MOVE ADVISOR • 0.6.0",13,Color.LTGRAY));
        TextView intro=label("1. Chọn ảnh bàn chơi. 2. Chạm vào tâm từng bông hoa để đánh dấu. 3. Nhấn tìm nước đi.",14,Color.WHITE);
        intro.setPadding(0,dp(12),0,dp(8)); root.addView(intro);
        Button pick=button("CHỌN ẢNH CHỤP BÀN CHƠI"); pick.setOnClickListener(v->chooseImage()); root.addView(pick);
        imageStatus=label("Chưa chọn ảnh.",12,Color.LTGRAY); root.addView(imageStatus);
        boardView=new BoardEditorView(this);
        LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(430)); bp.topMargin=dp(8); root.addView(boardView,bp);
        boardView.setListener((x,y)->{
            String color=classifyAt(x,y);
            boardView.addPoint(x,y,color);
            pointStatus.setText("Đã đánh dấu "+boardView.getPoints().size()+" điểm. Điểm mới: "+color);
            resultView.setText("Đã cập nhật bàn. Nhấn TÌM NƯỚC ĐI để tính lại.");
        });
        LinearLayout actions=new LinearLayout(this);
        Button undo=button("HOÀN TÁC"), clear=button("XÓA ĐIỂM");
        actions.addView(undo,new LinearLayout.LayoutParams(0,-2,1));
        actions.addView(clear,new LinearLayout.LayoutParams(0,-2,1)); root.addView(actions);
        undo.setOnClickListener(v->{boardView.undoPoint();pointStatus.setText("Đã đánh dấu "+boardView.getPoints().size()+" điểm.");});
        clear.setOnClickListener(v->{boardView.clearPoints();pointStatus.setText("Đã xóa toàn bộ điểm.");resultView.setText("Chạm vào tâm từng bông hoa để đánh dấu.");});
        pointStatus=label("Chưa có điểm nào. Chạm lên từng bông hoa trong ảnh.",12,Color.LTGRAY); root.addView(pointStatus);
        Button solve=button("TÌM NƯỚC ĐI TỐT NHẤT"); solve.setOnClickListener(v->solve()); root.addView(solve);
        resultView=label("Kết quả gợi ý sẽ hiển thị ở đây.",13,Color.WHITE);
        resultView.setGravity(Gravity.START); resultView.setPadding(dp(12),dp(14),dp(12),dp(14));
        resultView.setBackgroundColor(Color.rgb(35,39,57)); root.addView(resultView);
        TextView note=label("Bản 0.6.0 là bộ gợi ý bán tự động: người chơi đánh dấu tâm hoa, ứng dụng phân loại màu và tìm chuỗi liền kề. Không tự chạm hoặc tự chơi; kết quả phụ thuộc độ chính xác khi đánh dấu và luật nối thực tế của màn chơi.",12,Color.LTGRAY);
        note.setPadding(0,dp(12),0,dp(6)); root.addView(note);
        root.addView(label("Vivo V2425A • BlossomBlastAI 0.6.0",11,Color.GRAY));
        setContentView(scroll);
    }
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode==REQUEST_IMAGE && resultCode==RESULT_OK && data!=null && data.getData()!=null) {
            try(InputStream in=getContentResolver().openInputStream(data.getData())) {
                boardBitmap=BitmapFactory.decodeStream(in);
                if(boardBitmap==null) { imageStatus.setText("Không đọc được ảnh. Chọn ảnh PNG/JPG khác."); return; }
                boardView.setBitmap(boardBitmap);
                imageStatus.setText("Ảnh đã tải: "+boardBitmap.getWidth()+" × "+boardBitmap.getHeight()+". Chạm vào tâm từng bông hoa.");
                pointStatus.setText("Chưa có điểm nào.");
                resultView.setText("Đánh dấu các bông hoa trên ảnh để tìm chuỗi.");
            } catch(Exception e) { imageStatus.setText("Lỗi mở ảnh: "+e.getMessage()); }
        }
    }
}
