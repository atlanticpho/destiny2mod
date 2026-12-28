package com.atlanticpho.destiny2mod.client.gui;

import com.google.gson.JsonObject;

/** Current DA4EC0/DA3FE0 popup positioning (1132 native replay cases).
 * Rules belong to a resource version; history belongs to one visible popup. */
public final class NativeTooltipPlacement {
    public record Rules(float referenceWidth, float referenceHeight, float cursorWidth, float cursorHeight, boolean cursorRound,
            float left, float top, float right, float bottom, boolean marginsRound, float thresholdX, float thresholdY,
            float hysteresisX, boolean reverseX, boolean reverseY, boolean verticalFit, boolean cursorAnchor,
            float paddingX, float paddingY, float acceleration, float maximumSpeed) {
        public static Rules read(JsonObject node) {
            var margins=node.getAsJsonArray("margins");var threshold=node.getAsJsonArray("threshold");
            var hysteresis=node.getAsJsonArray("hysteresis");var reverse=node.getAsJsonArray("reverse");
            var padding=node.getAsJsonArray("padding");
            return new Rules(node.get("reference_width").getAsFloat(),node.get("reference_height").getAsFloat(),
                    node.get("cursor_width").getAsFloat(),node.get("cursor_height").getAsFloat(),node.get("cursor_round").getAsBoolean(),
                    margins.get(0).getAsFloat(),margins.get(1).getAsFloat(),margins.get(2).getAsFloat(),margins.get(3).getAsFloat(),
                    node.get("margin_round").getAsBoolean(),
                    threshold.get(0).getAsFloat(),threshold.get(1).getAsFloat(),hysteresis.get(0).getAsFloat(),
                    reverse.get(0).getAsBoolean(),reverse.get(1).getAsBoolean(),node.get("vertical_fit").getAsBoolean(),
                    node.get("cursor_anchor_flag").getAsBoolean(),padding.get(0).getAsFloat(),padding.get(1).getAsFloat(),
                    node.get("acceleration").getAsFloat(),node.get("maximum_speed").getAsFloat());
        }
    }

    private Rules rules;
    private boolean visible;
    private float offsetX,offsetY,previousX,velocity,stateX;
    private int direction,x,y;
    private float beforeX,afterX,belowY,safeLeft,safeRight,safeBottom;

    // Anchors for MC inventory grids, using the same cursor, padding and
    // rounded safe margins as the original tooltip placement calculation.
    int besideColumn(float edge,float width,boolean toRight){
        float proposed=toRight?Math.max(edge,afterX):Math.min(edge-width,beforeX);
        return (int)Math.rint(clamp(proposed,safeLeft,Math.max(safeRight-width,0)));
    }
    // Only the hovered icon is reserved. Background and neighbouring cells
    // can stay under the popup. Preserve the original placement if it fits.
    int besideIcon(float left,float top,float right,float bottom,int width,int height){
        if(x+width<=left||x>=right||y+height<=top||y>=bottom)return x;
        int before=(int)Math.floor(left-width),after=(int)Math.ceil(right);
        boolean fitsLeft=before>=safeLeft,fitsRight=after+width<=safeRight;
        if(fitsLeft&&(!fitsRight||x-before<=after-x))return before;
        return fitsRight?after:x;
    }
    int belowIfFits(float height){
        return belowY+height<=safeBottom?(int)Math.rint(belowY):y;
    }

    public void hide(){visible=false;}
    public int x(){return x;}
    public int y(){return y;}

    /** The host calls once per GUI frame. Original acceleration is per UI update, not seconds. */
    public void place(Rules next,float mouseX,float mouseY,float screenWidth,float screenHeight,float width,float height){
        if(rules!=next){rules=next;visible=false;}
        float scale=screenHeight/rules.referenceHeight;
        float cursorWidth=rules.cursorWidth*scale,cursorHeight=rules.cursorHeight*scale;
        if(rules.cursorRound){cursorWidth=(float)Math.rint(cursorWidth);cursorHeight=(float)Math.rint(cursorHeight);}
        float left=rules.left*scale,top=rules.top*scale,rightMargin=rules.right*scale,bottomMargin=rules.bottom*scale;
        if(rules.marginsRound){
            left=(float)Math.rint(left);top=(float)Math.rint(top);
            rightMargin=(float)Math.rint(rightMargin);bottomMargin=(float)Math.rint(bottomMargin);
        }
        float right=screenWidth-rightMargin,bottom=screenHeight-bottomMargin;
        float nx=normalize(mouseX,screenWidth),ny=normalize(mouseY,screenHeight);
        boolean reset=!visible;
        boolean onLeft=reset?(rules.reverseX?rules.thresholdX>=nx:nx>rules.thresholdX):offsetX<0;
        boolean above=reset?(rules.reverseY?rules.thresholdY>=ny:ny>rules.thresholdY):offsetY<0;
        float paddingX=(screenWidth/rules.referenceWidth)*rules.paddingX,paddingY=(screenHeight/rules.referenceHeight)*rules.paddingY;
        safeLeft=left;safeRight=right;safeBottom=bottom;
        beforeX=mouseX+offset(cursorWidth,paddingX,width,true,rules.cursorAnchor);
        afterX=mouseX+offset(cursorWidth,paddingX,width,false,rules.cursorAnchor);
        belowY=mouseY+offset(cursorHeight,paddingY,height,false,rules.cursorAnchor);
        offsetX=offset(cursorWidth,paddingX,width,onLeft,rules.cursorAnchor);
        offsetY=offset(cursorHeight,paddingY,height,above,rules.cursorAnchor);
        if(rules.verticalFit){
            float proposed=mouseY+offsetY;
            boolean pastBottom=proposed+height>=bottom;
            if(top>=proposed||pastBottom){
                float alternate=cursorHeight*.5f;
                if(!(offsetY<0))alternate=-(alternate+height);
                alternate+=mouseY;
                if(top<alternate&&alternate+height<bottom){
                    offsetY=cursorHeight*.5f;
                    if(pastBottom)offsetY=-(offsetY+height);
                }
            }
        }
        if(reset){direction=0;velocity=0;}
        else{
            int motion=sign(nx-previousX);
            float boundary=rules.thresholdX+motion*rules.hysteresisX;
            int after=sign(nx-boundary),before=sign(previousX-boundary);
            if(after!=0&&after==motion&&after!=before)direction=motion;
        }
        float proposedX;
        if(direction!=0){
            velocity=clamp(velocity+direction*rules.acceleration,-rules.maximumSpeed,rules.maximumSpeed);
            proposedX=stateX+(rules.reverseX?velocity:-velocity);
            float minimum=mouseX+offset(cursorWidth,paddingX,width,true,rules.cursorAnchor);
            float maximum=mouseX+offset(cursorWidth,paddingX,width,false,rules.cursorAnchor);
            proposedX=clamp(proposedX,minimum,maximum);
            boolean stopped=rules.reverseX
                    ?proposedX==minimum&&direction<0||proposedX==maximum&&direction>0
                    :proposedX==minimum&&direction>0||proposedX==maximum&&direction<0;
            if(stopped){
                offsetX=offset(cursorWidth,paddingX,width,rules.reverseX?direction<=0:direction>0,rules.cursorAnchor);
                direction=0;velocity=0;
            }
        }else proposedX=mouseX+offsetX;
        stateX=clamp(proposedX,left,right);
        x=(int)Math.rint(clamp(stateX,left,Math.max(right-width,0)));
        y=(int)Math.rint(clamp(mouseY+offsetY,top,Math.max(bottom-height,0)));
        previousX=nx;visible=true;
    }

    private static float offset(float cursor,float padding,float popup,boolean before,boolean anchored){
        float value=cursor*.5f+padding;
        if(anchored&&!before)value+=cursor;
        return before?-(value+popup):value;
    }
    private static float normalize(float pixel,float extent){return 2*(clamp(pixel,0,extent)/extent)-1;}
    private static float clamp(float value,float low,float high){return Math.min(Math.max(value,low),high);}
    private static int sign(float value){return value>0?1:value<0?-1:0;}
}
