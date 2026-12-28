package com.atlanticpho.destiny2mod.client.render;

/** One current hand capture and one world stage, in either renderer order.
 * This controls attachment timing only; it neither invents a pose nor raycasts.
 */
public final class BeamFrameRouting {
    public enum Route { WAIT, CURRENT_SCENE_DEPTH, SAVED_SCENE_DEPTH }
    private long frame,world=-1,capture=-1;
    private boolean capturedBeforeWorld,drawn;
    public void begin(){frame++;world=capture=-1;drawn=false;}
    public void worldReady(){world=frame;}
    public void capture(){if(!drawn){capture=frame;capturedBeforeWorld=world!=frame;}}
    public Route claim(){return claim(true);}
    /** An early Iris hand uses current depth directly. A late vanilla hand
     * must wait for this frame's actual saved snapshot, never an old target. */
    public Route claim(boolean savedDepthReady){
        if(drawn||world!=frame||capture!=frame)return Route.WAIT;
        if(!capturedBeforeWorld&&!savedDepthReady)return Route.WAIT;
        drawn=true;
        return capturedBeforeWorld?Route.CURRENT_SCENE_DEPTH:Route.SAVED_SCENE_DEPTH;
    }
    public long frame(){return frame;}
    public long worldFrame(){return world;}
    public long captureFrame(){return capture;}
}
