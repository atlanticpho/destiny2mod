import com.atlanticpho.destiny2mod.client.render.BeamFrameRouting;

/** Exercise production attachment scheduling, including the Iris reversed order. */
public final class BeamFrameRoutingCheck {
    private static int checks;
    private static void expect(BeamFrameRouting state,BeamFrameRouting.Route wanted){
        expect(state,wanted,true);
    }
    private static void expect(BeamFrameRouting state,BeamFrameRouting.Route wanted,boolean savedDepthReady){
        var actual=state.claim(savedDepthReady);checks++;
        if(actual!=wanted)throw new AssertionError("expected="+wanted+" actual="+actual);
        if(actual!=BeamFrameRouting.Route.WAIT&&
                (state.frame()!=state.worldFrame()||state.frame()!=state.captureFrame()))
            throw new AssertionError("Used an earlier capture/world frame");
    }
    public static void main(String[] args){
        var state=new BeamFrameRouting();
        // Alternate renderers and frames without a hand, exactly as camera,
        // resource and weapon changes can alternate actual callbacks.
        for(int i=0;i<300;i++){
            state.begin();expect(state,BeamFrameRouting.Route.WAIT);
            state.worldReady();expect(state,BeamFrameRouting.Route.WAIT);
            state.capture();expect(state,BeamFrameRouting.Route.SAVED_SCENE_DEPTH);
            state.capture();expect(state,BeamFrameRouting.Route.WAIT);
            state.worldReady();expect(state,BeamFrameRouting.Route.WAIT);

            state.begin();state.capture();expect(state,BeamFrameRouting.Route.WAIT);
            state.capture();expect(state,BeamFrameRouting.Route.WAIT);
            state.worldReady();expect(state,BeamFrameRouting.Route.CURRENT_SCENE_DEPTH);
            state.worldReady();expect(state,BeamFrameRouting.Route.WAIT);

            state.begin();state.worldReady();expect(state,BeamFrameRouting.Route.WAIT);
            // An earlier capture must not survive a missing-hand frame.
            state.begin();state.worldReady();expect(state,BeamFrameRouting.Route.WAIT);
            // And an earlier world stage must not authorize an early hand.
            state.begin();state.capture();expect(state,BeamFrameRouting.Route.WAIT);
            // A real packet can arrive after Pre; no current-size attachment
            // exists until the next resource frame. Do not claim a fake draw.
            state.begin();state.worldReady();state.capture();
            expect(state,BeamFrameRouting.Route.WAIT,false);
            expect(state,BeamFrameRouting.Route.SAVED_SCENE_DEPTH,true);
            expect(state,BeamFrameRouting.Route.WAIT,true);
            // A skipped late draw cannot carry its old capture/snapshot into
            // the next frame after a world or viewport transition.
            state.begin();state.worldReady();state.capture();expect(state,BeamFrameRouting.Route.WAIT,false);
            state.begin();state.worldReady();expect(state,BeamFrameRouting.Route.WAIT,true);
            state.capture();expect(state,BeamFrameRouting.Route.SAVED_SCENE_DEPTH,true);
            // Iris's current scene route does not require saved-depth storage.
            state.begin();state.capture();state.worldReady();expect(state,BeamFrameRouting.Route.CURRENT_SCENE_DEPTH,false);
        }
        System.out.println("{\"passed\":true,\"checks\":"+checks+",\"frames\":"+state.frame()+",\"orders\":[\"vanilla_world_then_hand\",\"iris_hand_then_world\"],\"unprepared_depth_waits\":true,\"stale_frame_reuse\":false,\"duplicate_draws\":false}");
    }
}
