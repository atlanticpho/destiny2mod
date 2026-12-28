package com.atlanticpho.destiny2mod.client.render;

/** Conservative screen work bounds for the unchanged projectile bloom kernels.
 * All coordinates use OpenGL's bottom-left origin and half-open pixel edges. */
final class ProjectileHdrRegion {
    // Horizontal taps extend 3.230769 full pixels, vertical taps extend
    // 3.230769 half-resolution pixels. Include every bilinear reconstruction
    // footprint and pixel-center rounding, with room to spare in both axes.
    static final int BLOOM_PADDING = 32;

    record Rect(int left, int bottom, int right, int top) {
        boolean empty() { return right <= left || top <= bottom; }
        long pixels() { return empty() ? 0 : (long)(right-left)*(top-bottom); }
        Rect union(Rect other) {
            if (empty()) return other;
            if (other.empty()) return this;
            return new Rect(Math.min(left,other.left),Math.min(bottom,other.bottom),
                Math.max(right,other.right),Math.max(top,other.top));
        }
        Rect scaled(int sourceWidth,int sourceHeight,int width,int height) {
            if (empty()) return EMPTY;
            return new Rect((int)((long)left*width/sourceWidth),
                (int)((long)bottom*height/sourceHeight),
                (int)(((long)right*width+sourceWidth-1)/sourceWidth),
                (int)(((long)top*height+sourceHeight-1)/sourceHeight));
        }
    }
    static final Rect EMPTY = new Rect(0,0,0,0);
    private ProjectileHdrRegion() {}
    static Rect full(int width,int height) { return new Rect(0,0,width,height); }

    static Rect fromNdc(int width,int height,float left,float bottom,float right,float top) {
        if (!Float.isFinite(left)||!Float.isFinite(bottom)||!Float.isFinite(right)
            ||!Float.isFinite(top)||left>right||bottom>top) return full(width,height);
        // A completely clipped primitive produces no HDR fragments. Its
        // offscreen geometry cannot enter the blur because that source texture
        // contains only actual screen fragments, exactly as in the full pass.
        if (right < -1 || left > 1 || top < -1 || bottom > 1) return EMPTY;
        int x0=(int)Math.floor((Math.max(-1,left)*.5+.5)*width);
        int y0=(int)Math.floor((Math.max(-1,bottom)*.5+.5)*height);
        int x1=(int)Math.ceil((Math.min(1,right)*.5+.5)*width);
        int y1=(int)Math.ceil((Math.min(1,top)*.5+.5)*height);
        return new Rect(Math.max(0,x0-BLOOM_PADDING),Math.max(0,y0-BLOOM_PADDING),
            Math.min(width,x1+BLOOM_PADDING),Math.min(height,y1+BLOOM_PADDING));
    }
}
