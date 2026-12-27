package dev.chet.mypixelmodpack;

/** One horizontal icon slot, using the full status-bar height as its touch target. */
final class IconTapTargeting {
    static int pick(float x,float y,float barLeft,float barTop,float barRight,float barBottom,
                    float[] left,float[] right,float gap) {
        if(x<barLeft || x>=barRight || y<barTop || y>=barBottom) return -1;
        int selected=-1; float best=Float.MAX_VALUE;
        for(int i=0;i<left.length;i++) {
            if(right[i]<=left[i] || x<left[i]-gap || x>=right[i]+gap) continue;
            float distance=Math.abs(x-(left[i]+right[i])/2f);
            if(distance<best) { best=distance; selected=i; }
        }
        return selected;
    }
    static int pick2D(float x,float y,float barLeft,float barTop,float barRight,float barBottom,
                      float[] left,float[] top,float[] right,float[] bottom,float gapX,float gapY) {
        if(x<barLeft || x>=barRight || y<barTop || y>=barBottom
            || left.length!=top.length || left.length!=right.length || left.length!=bottom.length)return -1;
        int selected=-1;float best=Float.MAX_VALUE;
        for(int i=0;i<left.length;i++) {
            if(right[i]<=left[i] || bottom[i]<=top[i] || x<left[i]-gapX || x>=right[i]+gapX
                || y<top[i]-gapY || y>=bottom[i]+gapY)continue;
            float dx=x-(left[i]+right[i])/2f,dy=y-(top[i]+bottom[i])/2f;
            float distance=dx*dx+dy*dy;
            if(distance<best){best=distance;selected=i;}
        }
        return selected;
    }
}
