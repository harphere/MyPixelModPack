package com.chet.navdotstyle;

import android.graphics.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class) @Config(sdk=35) @GraphicsMode(GraphicsMode.Mode.NATIVE)
public class SquareToolsGlyphsTest {
    private Bitmap render(int role,int color,boolean ime) {
        Bitmap bitmap=Bitmap.createBitmap(128,128,Bitmap.Config.ARGB_8888);
        Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);paint.setColor(color);
        SquareToolsGlyphs.draw(new Canvas(bitmap),role,64,64,96,paint,ime);
        return bitmap;
    }
    @Test public void everyGlyphFitsBoundsAndUsesTheSuppliedTint() {
        for(int role=0;role<3;role++) for(int tint:new int[]{Color.WHITE,Color.BLACK}) {
            Bitmap bitmap=render(role,tint,false);int count=0;
            for(int y=0;y<128;y++)for(int x=0;x<128;x++) {
                int pixel=bitmap.getPixel(x,y);
                if(Color.alpha(pixel)>200) {count++;assertEquals(tint&0xffffff,pixel&0xffffff);assertTrue(x>=16&&x<112&&y>=16&&y<112);}
            }
            assertTrue(count>150);
        }
    }
    @Test public void iconsAreDistinctAndKeyboardRotatesOnlyBack() {
        Bitmap back=render(0,Color.WHITE,false),home=render(1,Color.WHITE,false),recents=render(2,Color.WHITE,false);
        assertFalse(back.sameAs(home));assertFalse(home.sameAs(recents));assertFalse(back.sameAs(recents));
        assertFalse(back.sameAs(render(0,Color.WHITE,true)));
        assertTrue(home.sameAs(render(1,Color.WHITE,true)));assertTrue(recents.sameAs(render(2,Color.WHITE,true)));
    }
    @Test public void gearHasTransparentCentreAndDrawingRestoresCallerState() {
        assertEquals(0,Color.alpha(render(0,Color.WHITE,false).getPixel(85,43)));
        Paint paint=new Paint();paint.setStyle(Paint.Style.FILL);paint.setStrokeWidth(7f);paint.setColor(Color.RED);
        Canvas canvas=new Canvas(Bitmap.createBitmap(128,128,Bitmap.Config.ARGB_8888));int save=canvas.getSaveCount();
        SquareToolsGlyphs.draw(canvas,0,64,64,96,paint,false);
        assertEquals(save,canvas.getSaveCount());assertEquals(Paint.Style.FILL,paint.getStyle());
        assertEquals(7f,paint.getStrokeWidth(),0f);assertEquals(Color.RED,paint.getColor());
    }
}
