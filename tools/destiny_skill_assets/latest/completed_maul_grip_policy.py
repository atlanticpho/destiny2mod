"""Retire only the two legacy palm slots replaced by completed Maul bodies.

The completed model-root consumer never reads gripInLocator. Do not refresh
old adapter hashes to make that obsolete palm-space policy look current.
"""

CLIPS = frozenset({
    "native_245048_priority_action_1972080b_ab1a",
    "native_245048_priority_action_334f4a72_aaf7",
})


def uses_completed_model_root(binding, body):
    if (binding.get("body_clip") not in CLIPS or binding.get("view") != "tp"
            or binding.get("hand") != "right"):
        return False
    if not binding.get("completed_body_attachment"):
        return False
    if (body.get("inventory_hash") != 2747500760
            or not body.get("native_compositor_primary_auxiliary_applied")):
        raise ValueError("Completed Maul body identity differs")
    tracks = body["tracks"]
    reference = tracks["weapon.position"]
    if not reference or body.get("interpolation") != "linear":
        raise ValueError("Completed Maul source clock is absent")
    clock = [row[0] for row in reference]
    for key in ("weapon.rotation", "weapon.left_wrist_position", "weapon.wrist_source_contract"):
        if [row[0] for row in tracks[key]] != clock:
            raise ValueError("Completed Maul channels use different clocks")
    if any(row[1:] != [1, 16, 8] for row in tracks["weapon.wrist_source_contract"]):
        raise ValueError("Completed Maul wrist consumer contract differs")
    return True


def retire(document, completed):
    """Modify only matching adapter rows; return their prior records as evidence."""
    keys = {("tp", binding["body_clip"], 2747500760, "right")
            for binding, body in completed if uses_completed_model_root(binding, body)}
    retired, keep = [], []
    for row in document["bindings"]:
        key = row["key"]
        identity = (key["view"], key["body_clip"], key["inventory_hash"], key["hand"])
        (retired if identity in keys else keep).append(row)
    document["bindings"] = keep
    return retired
