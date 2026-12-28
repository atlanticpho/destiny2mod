package com.atlanticpho.destiny2mod.api.client.event;

import com.atlanticpho.destiny2mod.api.event.common.KubeJSGunEventPoster;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

/** 与 TACZ com.tacz.guns.api.client.event.RenderItemInHandBobEvent 一致（1.21.1 用 ICancellableEvent 替代 Forge isCancelable）。 */
public class RenderItemInHandBobEvent extends Event implements KubeJSGunEventPoster<RenderItemInHandBobEvent> {
    public boolean isCancelable() {
        return true;
    }

    public static class BobHurt extends RenderItemInHandBobEvent implements ICancellableEvent {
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

    public static class BobView extends RenderItemInHandBobEvent implements ICancellableEvent {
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
