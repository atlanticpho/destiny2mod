package com.atlanticpho.destiny2mod.enemy.walker;

/** Native named-action -> bank-row -> clip references recovered from Dusk Walker.
 * Used by the first entity/render adapter. Clip existence is not full visual approval.
 */
public enum WalkerAction {
    IDLE("80BFB5C1", "80BFB5E0"),
    MOVE_FRONT("80FC65EF", "80BFB5E1"),
    MOVE_BACK("80FC65F0", "80BFB5E2"),
    MOVE_LEFT("80FC65F1", "80BFB5E3"),
    MOVE_RIGHT("80FC65F2", "80BFB5E4"),
    TURN_LEFT("80FC65ED", "80BFB5CB"),
    TURN_RIGHT("80FC65EE", "80BFB5CA"),
    EXPOSE_ENTER("80FC65F4", "80BFB5E0"),
    EXPOSE_LOOP("80BFB5CE", null),
    EXPOSE_EXIT("80FC65F5", "80BFB5E0"),
    FIRE_ENTER("80BFB5D3", "80BFB5E0"),
    FIRE_LOOP("80BFB5D7", null),
    FIRE_EXIT("80BFB5D4", "80BFB5E0"),
    SPAWN_SHANK_ENTER("80FC65F6", "80BFB5E0"),
    SPAWN_SHANK_LOOP("80BFB5D8", null),
    SPAWN_SHANK_EXIT("80FC65F7", "80BFB5E0"),
    EMP("80FC65F9", "80BFB5E0"),
    SURPRISE_FRONT("80FC65FA", "80BFB5E0"),
    AIRBORNE("80BFB5D5", null),
    LAND("80FC65F8", null),
    DEATH("80FC65F3", "80BFB5E0"),
    TELEPORT_OUT("80FC65FB", null),
    TELEPORT_OUT_LOOP("80BFB5E6", null);

    private final String baseClip;
    private final String injuredClip;

    WalkerAction(String baseClip, String injuredClip) {
        this.baseClip = baseClip;
        this.injuredClip = injuredClip;
    }

    public String baseClip() { return baseClip; }
    public String injuredClip() { return injuredClip; }
}
