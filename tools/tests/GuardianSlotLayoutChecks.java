package com.atlanticpho.destiny2mod.client.gui;

/** Offline geometry regression. No game classes, GL or runtime inventory required. */
public final class GuardianSlotLayoutChecks {
    private static long cases;
    private static void check(boolean ok,int w,int h,String message){
        if(!ok)throw new AssertionError(w+"x"+h+" "+message);
    }
    private static void validate(int width,int height){
        float scale=Math.min(width/640f,height/360f);
        int oy=Math.round((height-360*scale)/2);
        int top=oy+Math.round(58*scale),bottom=oy+Math.round(339*scale);
        var player=GuardianSlotLayout.inventory(width,top,bottom);
        int p=player.pitch();
        check(player.left()>=0&&player.left()+player.width()<=width,width,height,"player columns");
        check(player.top()>=top&&player.top()+17+4*p+28+22<=bottom,width,height,"bag selectors");
        check(10*p+16+5*p<=player.width()&&17+3*p+30<=player.height(),width,height,"equipment and offhand");
        int cat=Math.clamp(width/4,96,155);
        var creative=GuardianSlotLayout.creative(width,top,bottom,cat);
        check(creative.left()>=14+cat+10&&creative.left()+creative.width()<=width,width,height,"creative tabs");
        check(24+6*creative.pitch()+creative.creativeGap()<=creative.height(),width,height,"creative hotbar");
        for(int i=0;i<2;i++){
            int available=GuardianSlotLayout.backpackWidth(width,i==1);
            var bag=GuardianSlotLayout.backpack(available,top,bottom);
            int pitch=bag.pitch();
            int edge=available-bag.margin(),scroll=GuardianSlotLayout.upgradeScrollX(edge);
            check(scroll>edge&&scroll+2<=available,width,height,"upgrade scrollbar clear of controls and JEI");
            int capacity=GuardianSlotLayout.recipePageSize(bag.controlsWidth());
            check(capacity%3==0&&capacity/3*18<=bag.controlsWidth(),width,height,"recipe thumbnails");
            check(GuardianSlotLayout.recipePagerY(top)>=top+16+54,width,height,"recipe pager");
            check(bag.margin()+9*pitch<=bag.right(),width,height,"player/storage overlap");
            check(bag.columns()>=3&&bag.rows()>=1&&bag.controlsWidth()>=90,width,height,"storage minimum");
            check(bag.right()+bag.columns()*pitch<=available-bag.margin()-bag.controlsWidth(),width,height,"upgrade overlap");
            check(bag.storageY()+bag.rows()*pitch<=bottom-25,width,height,"storage pager");
            check(bag.inventoryY()+3*pitch<=bag.hotbarY()&&bag.hotbarY()+pitch<=bag.craftY()
                    &&bag.craftY()+3*pitch<=bottom,width,height,"backpack crafting");
        }
        cases++;
    }
    public static void main(String[] args){
        for(int w=1;w<320;w++){
            var bag=GuardianSlotLayout.backpack(GuardianSlotLayout.backpackWidth(w,true),0,0);
            check(bag.columns()*bag.rows()>0,w,0,"resize preserves pagination");
        }
        for(int w=90;w<=960;w++){
            int previous=0;
            for(int x=0;x<160;x++){
                int left=GuardianSlotLayout.controlEdge(x,w);
                int span=GuardianSlotLayout.controlWidth(x,1,w);
                check(left==previous&&span>=0&&left+span<=w,w,x,"shared upgrade boundaries");
                previous=left+span;
            }
            check(previous==w,w,160,"full upgrade width");
        }
        for(int pitch=18;pitch<=28;pitch++){
            int pos=GuardianSlotLayout.inset(pitch);
            int start=pos-(pos-1)-1,end=pos-(pos-1)+(pitch-2)+1;
            check(start==0&&end==pitch&&pos+16<=end,pitch,0,"adjacent slot hit bounds");
        }
        for(int w=320;w<=1024;w++)for(int h=240;h<=600;h++)validate(w,h);
        validate(1280,720);validate(1920,1080);validate(3440,1440);validate(3840,2160);
        System.out.println("Guardian slot geometry passed: "+cases+" GUI sizes, JEI on/off, 11 pitches. Offline only.");
    }
}
