package com.atlanticpho.destiny2mod.api.client.event;

import com.atlanticpho.destiny2mod.api.event.common.KubeJSGunEventPoster;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

/** 与 TACZ com.tacz.guns.api.client.event.RenderLevelBobEvent 一致（1.21.1 用 ICancellableEvent 替代 Forge isCancelable）。 */
public class RenderLevelBobEvent extends Event implements KubeJSGunEventPoster<RenderLevelBobEvent> {
    public boolean isCancelable() {
        return true;
    }

    public static class BobHurt extends RenderLevelBobEvent implements ICancellableEvent {
        private boolean canceled = false;

        @Override
        public void setCanceled(boolean canceled) {
            this.canceled = canceled;
        }

        @Override
        public boolean isCanceled() {
            return this.canceled;
        }
    }

    public static class BobView extends RenderLevelBobEvent implements ICancellableEvent {
        private boolean canceled = false;

        @Override
        public void setCanceled(boolean canceled) {
            this.canceled = canceled;
        }

        @Override
        public boolean isCanceled() {
            return this.canceled;
        }
    }
}
