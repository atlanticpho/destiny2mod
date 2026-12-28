package com.atlanticpho.destiny2mod.client.animation.statemachine;

/** Minecraft input policy for imported full-pose clips. Does not generate motion. */
public final class NativeWeaponActionPolicy {
    public enum Action { IDLE, DRAW, SHOOT, RELOAD, INSPECT, PUT_AWAY }
    private Action action = Action.IDLE;
    private String movement = "idle";

    public Action action() { return action; }
    public String movement() { return movement; }
    public void reset() { action = Action.IDLE; movement = "idle"; }

    public boolean input(String input) {
        if (input.equals("idle") || input.equals("walk") || input.equals("run")) {
            movement = input;
            return false;
        }
        if (action == Action.PUT_AWAY && !input.equals("draw")) return false;
        Action next = switch (input) {
            case "draw" -> Action.DRAW;
            case "put_away" -> Action.PUT_AWAY;
            case "shoot" -> Action.SHOOT;
            case "reload" -> Action.RELOAD;
            case "inspect" -> action == Action.IDLE ? Action.INSPECT : action;
            case "cancel_reload" -> action == Action.RELOAD ? Action.IDLE : action;
            default -> action;
        };
        // Repeated accepted shots replay the clip; repeated reload signals do not.
        if (next == action && !input.equals("shoot") && !input.equals("draw")) return false;
        action = next;
        return true;
    }

    public boolean finished() {
        if (action == Action.IDLE || action == Action.PUT_AWAY) return false;
        action = Action.IDLE;
        return true;
    }
}
