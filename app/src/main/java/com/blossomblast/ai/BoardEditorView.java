package com.blossomblast.ai;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;
import java.util.List;

public class BoardEditorView extends View {
    public static class Point {
        public final float x, y;
        public final String color;
        public Point(float x, float y, String color) { this.x=x; this.y=y; this.color=color; }
    }
    public interface Listener { void onBoardTap(float x, float y); }

    private Bitmap bitmap;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final List<Point> points = new ArrayList<>();
    private final List<Integer> suggestedPath = new ArrayList<>();
    private Listener listener;
    private RectF imageRect = new RectF();

    public BoardEditorView(Context context) {
        super(context);
        setBackgroundColor(Color.rgb(22,28,35));
        setMinimumHeight(420);
    }
    public void setListener(Listener l) { listener=l; }
    public void setBitmap(Bitmap b) { bitmap=b; points.clear(); suggestedPath.clear(); invalidate(); }
    public void addPoint(float x, float y, String color) { points.add(new Point(x,y,color)); suggestedPath.clear(); invalidate(); }
    public int findNearestPoint(float x,float y,float radius) {
        int found=-1; double best=(double)radius*radius;
        for(int i=0;i<points.size();i++) {
            Point p=points.get(i); double dx=p.x-x,dy=p.y-y,d=dx*dx+dy*dy;
            if(d<=best) { best=d; found=i; }
        }
        return found;
    }
    public void setPointColor(int index,String color) {
        if(index>=0 && index<points.size()) points.set(index,new Point(points.get(index).x,points.get(index).y,color));
        suggestedPath.clear(); invalidate();
    }
    public void removePoint(int index) {
        if(index>=0 && index<points.size()) points.remove(index);
        suggestedPath.clear(); invalidate();
    }
    public void undoPoint() { if(!points.isEmpty()) points.remove(points.size()-1); suggestedPath.clear(); invalidate(); }
    public void clearPoints() { points.clear(); suggestedPath.clear(); invalidate(); }
    public List<Point> getPoints() { return new ArrayList<>(points); }
    public void setSuggestedPath(List<Integer> path) { suggestedPath.clear(); suggestedPath.addAll(path); invalidate(); }

    private void calculateImageRect() {
        imageRect.setEmpty();
        if(bitmap==null || getWidth()==0 || getHeight()==0) return;
        float scale=Math.min((float)getWidth()/bitmap.getWidth(),(float)getHeight()/bitmap.getHeight());
        float w=bitmap.getWidth()*scale, h=bitmap.getHeight()*scale;
        float left=(getWidth()-w)/2f, top=(getHeight()-h)/2f;
        imageRect.set(left,top,left+w,top+h);
    }
    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        calculateImageRect();
        if(bitmap==null) {
            paint.setColor(Color.LTGRAY); paint.setTextSize(42);
            canvas.drawText("Chọn ảnh bàn chơi",24,getHeight()/2f,paint);
            return;
        }
        canvas.drawBitmap(bitmap,null,imageRect,paint);
        for(int i=0;i<points.size();i++) {
            Point p=points.get(i);
            float sx=imageRect.left+p.x*imageRect.width()/bitmap.getWidth();
            float sy=imageRect.top+p.y*imageRect.height()/bitmap.getHeight();
            if(suggestedPath.contains(i)) {
                paint.setColor(Color.YELLOW); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(8);
                canvas.drawCircle(sx,sy,23,paint);
                paint.setStyle(Paint.Style.FILL);
            }
            paint.setColor(colorFor(p.color)); canvas.drawCircle(sx,sy,15,paint);
            paint.setColor(Color.BLACK); paint.setTextSize(17); paint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText(String.valueOf(i+1),sx,sy+6,paint);
            paint.setTextAlign(Paint.Align.LEFT);
        }
        if(suggestedPath.size()>1) {
            paint.setColor(Color.YELLOW); paint.setStrokeWidth(7); paint.setStyle(Paint.Style.STROKE);
            for(int i=1;i<suggestedPath.size();i++) {
                Point a=points.get(suggestedPath.get(i-1)), b=points.get(suggestedPath.get(i));
                float ax=imageRect.left+a.x*imageRect.width()/bitmap.getWidth();
                float ay=imageRect.top+a.y*imageRect.height()/bitmap.getHeight();
                float bx=imageRect.left+b.x*imageRect.width()/bitmap.getWidth();
                float by=imageRect.top+b.y*imageRect.height()/bitmap.getHeight();
                canvas.drawLine(ax,ay,bx,by,paint);
            }
            paint.setStyle(Paint.Style.FILL);
        }
    }
    private int colorFor(String name) {
        if(name.equals("ĐỎ")) return Color.RED;
        if(name.equals("CAM")) return 0xffff8800;
        if(name.equals("VÀNG")) return Color.YELLOW;
        if(name.equals("LỤC")) return Color.GREEN;
        if(name.equals("LAM")) return Color.CYAN;
        if(name.equals("XANH DƯƠNG")) return Color.BLUE;
        if(name.equals("TÍM")) return 0xffa040e0;
        if(name.equals("HỒNG")) return 0xffff70b8;
        return Color.WHITE;
    }
    @Override public boolean onTouchEvent(MotionEvent event) {
        if(event.getAction()==MotionEvent.ACTION_UP && bitmap!=null && listener!=null) {
            calculateImageRect();
            if(imageRect.contains(event.getX(),event.getY())) {
                float x=(event.getX()-imageRect.left)*bitmap.getWidth()/imageRect.width();
                float y=(event.getY()-imageRect.top)*bitmap.getHeight()/imageRect.height();
                listener.onBoardTap(x,y);
                performClick();
                return true;
            }
        }
        return true;
    }
    @Override public boolean performClick() { super.performClick(); return true; }
}
