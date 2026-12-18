package com.chet.navdotstyle;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/** Original vectors inspired by the supplied square/gear, arrow and corner icons. */
public final class SquareToolsGlyphs {
    public static final String STYLE = "square_tools";
    public static final int BACK=0, HOME=1, RECENTS=2;
    private SquareToolsGlyphs() {}

    public static void draw(Canvas canvas,int role,float cx,float cy,float size,Paint source,boolean imeVisible) {
        Paint paint=new Paint(source);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.25f);
        paint.setStrokeCap(Paint.Cap.SQUARE);
        paint.setStrokeJoin(Paint.Join.ROUND);
        int saved=canvas.save();
        canvas.translate(cx-size/2f,cy-size/2f);
        canvas.scale(size/28f,size/28f);
        if(role==BACK && imeVisible) canvas.rotate(-90f,14f,14f);
        Path frame=new Path();
        if(role==BACK) {
            // Open the upper-right corner to make room for the gear.
            frame.moveTo(12.5f,4f);frame.lineTo(3f,4f);frame.lineTo(3f,25f);
            frame.lineTo(24f,25f);frame.lineTo(24f,17f);
            canvas.drawPath(frame,paint);
            Path gear=new Path();
            for(int tooth=0;tooth<8;tooth++) {
                for(int point=0;point<4;point++) {
                    double angle=Math.toRadians(tooth*45f+point*11.25f-90f);
                    float radius=(point==1 || point==2)?6.1f:4.8f;
                    float x=20f+(float)Math.cos(angle)*radius,y=8f+(float)Math.sin(angle)*radius;
                    if(tooth==0 && point==0)gear.moveTo(x,y);else gear.lineTo(x,y);
                }
            }
            gear.close();
            gear.addCircle(20f,8f,1.95f,Path.Direction.CW);
            gear.setFillType(Path.FillType.EVEN_ODD);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawPath(gear,paint);
        } else if(role==HOME) {
            frame.moveTo(12f,4f);frame.lineTo(3f,4f);frame.lineTo(3f,25f);
            frame.lineTo(24f,25f);frame.lineTo(24f,16f);
            canvas.drawPath(frame,paint);
            Path arrow=new Path();
            arrow.moveTo(10f,18f);arrow.lineTo(24f,4f);
            arrow.moveTo(16f,4f);arrow.lineTo(24f,4f);arrow.lineTo(24f,12f);
            canvas.drawPath(arrow,paint);
        } else if(role==RECENTS) {
            frame.moveTo(15f,4f);frame.lineTo(24f,4f);frame.lineTo(24f,25f);
            frame.lineTo(3f,25f);frame.lineTo(3f,16f);
            canvas.drawPath(frame,paint);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawRoundRect(new RectF(2f,3f,11.5f,12.5f),.65f,.65f,paint);
        }
        canvas.restoreToCount(saved);
    }
}
