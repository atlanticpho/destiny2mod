package com.atlanticpho.destiny2mod.client.gui;

/** Screen-local placement. A real MC slot retains a 16px item and the
 * AbstractContainerScreen hit test adds one pixel on each edge. */
record GuardianSlotLayout(int left,int top,int width,int height,int pitch) {
    // Use a common rounded edge for adjacent upgrade cells, including the
    // far edge. Rounding widths separately can overflow the JEI boundary.
    static int controlEdge(int position,int width){return Math.round(position*width/160f);}
    static int controlWidth(int position,int span,int width){
        return controlEdge(position+span,width)-controlEdge(position,width);
    }

    static int inset(int pitch){return (pitch-16)/2;}

    static GuardianSlotLayout inventory(int width,int top,int bottom){
        // 9 columns, a separator and a five-column equipment/crafting area.
        // Allow four item rows and a 22px row of backpack selectors.
        int pitch=Math.clamp(Math.min((width-32)/15,(bottom-top-67)/4),18,28);
        int w=15*pitch+16,h=4*pitch+67;
        return new GuardianSlotLayout((width-w)/2,top+(bottom-top-h)/2,w,h,pitch);
    }

    static GuardianSlotLayout creative(int width,int top,int bottom,int categoryWidth){
        int start=14+categoryWidth+10,room=width-start-6;
        int pitch=Math.clamp(Math.min((room-27)/9,(bottom-top-28)/6),18,28);
        int w=9*pitch+27;
        return new GuardianSlotLayout(start+(room-w)/2,top,w,bottom-top,pitch);
    }

    // Keep a player row, at least three storage columns and a five-cell
    // upgrade strip. JEI gets the remaining sidebar without covering slots.
    static int backpackWidth(int width,boolean jei){
        int minimum=(9+3+5)*18+14;
        int sidebar=jei?Math.min(Math.clamp(width/6,72,110),Math.max(0,width-minimum)):0;
        return width-sidebar;
    }

    record Backpack(int margin,int pitch,int controlsWidth,int right,int columns,int rows,
                    int storageY,int inventoryY,int hotbarY,int craftY) {}

    static Backpack backpack(int width,int top,int bottom){
        boolean narrow=width<360;
        int margin=narrow?4:Math.clamp(Math.round(width*.025f),10,20);
        int gap=narrow?3:width>=600?12:8;
        int controls=Math.max(5*18,Math.round(width*.23f));
        int available=bottom-top;
        int pitch=Math.clamp(Math.min((width-2*margin-controls-2*gap)/21,(available-47)/7),18,26);
        int right=margin+9*pitch+gap;
        // A transiently undersized window can be reported during resize.
        // Pagination and the management toolbar both consume this divisor.
        int columns=Math.max(3,(width-margin-controls-gap-right)/pitch);
        int strip=columns*pitch;
        int buttons=strip>=72?4:6,perRow=strip/18;
        int storage=top+40+Math.ceilDiv(buttons,perRow)*20;
        int rows=Math.max(1,(bottom-25-storage)/pitch);
        boolean compact=available<7*pitch+47;
        int inventory=top+(compact?13:17);
        int hotbar=inventory+3*pitch+(compact?0:10);
        int craft=hotbar+pitch+(compact?1:20);
        return new Backpack(margin,pitch,controls,right,columns,rows,storage,inventory,hotbar,craft);
    }

    // Recipe row, thumbnails and pager use the same 18px pitch as the filters.
    static int recipePageSize(int width){return Math.max(1,width/18)*3;}
    static int recipePagerY(int slotBottom){return slotBottom+16+3*18+2;}
    static int upgradeScrollX(int right){return right+1;}

    int creativeGap(){return Math.clamp(height-24-6*pitch,0,14);}
}
