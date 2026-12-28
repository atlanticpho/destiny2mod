"""Bytecode identities for the verified common PlayerGear material equations."""
import json
import copy
import math
from pathlib import Path

PIXEL='6ee226c238fa8f7cbfd4ca8a699d4ee02e1f6532c917b183e2f05d03cb3bc14a'
PROGRAMS={
    PIXEL:dict(dye_selection='vertex'),
    '937ed6d902fbc224e5a5eaa95d5f2d0360e8d927a4f2a09e9c2e570a7c9debaf':dict(dye_selection='vertex',emission=dict(kind='dye',cb_index=18)),
    '243d5be3f772cdb83b08774ce5bb82cda4aad824b033f3a58f0704e15cc88e86':dict(dye_selection='vertex',emission=dict(kind='dye',cb_index=21)),
    '489a9081a7e601caf3eefe61f6a0730413b05789a09fdb09036470f18ec07407':dict(dye_selection='vertex',emission=dict(kind='fixed',cb_index=19)),
    'd10049007170964d0441ea25ddf39a1b68cca2f324378e92b6dd134970e23630':dict(dye_selection='vertex',emission=dict(kind='fixed',cb_index=17,dynamic=True)),
    # Latest 80CF83A7: independently executed by audit_recluse_current_dye.py.
    # The undyed gstack.A branch owns cb0[2].xy; other programs keep their default.
    '21c53f2ff2ab6884465becb51d9a4e638cbdc47d916e2cdb73a7bc3d2ff53c58':dict(
        dye_selection='vertex',base_metallic_cb_index=2,emission=dict(kind='dye',cb_index=15)),
}
PROGRAMS.update(json.loads(Path(__file__).with_name('source_opaque_recipes.json').read_text(encoding='utf-8-sig')))


def factory_snapshot(stage,recipe,part):
    """Retain original TFX for explicitly admitted static clip snapshots."""
    policy=recipe.get('factory_snapshot')
    if not policy:return None
    cb=stage['cbuffer']
    for index,expected in policy.get('cb_x',{}).items():
        value=cb[int(index)][0]
        if not math.isfinite(value) or value!=expected:
            raise ValueError('Source factory clip snapshot differs at cb0['+str(index)+'].x')
    if 'minimum_colour_z' in policy:
        colours=part.get('colours',[])
        if not colours or any(len(c)<3 or not math.isfinite(c[2]) or c[2]<policy['minimum_colour_z'] for c in colours):
            raise ValueError('Source vertex-colour clip does not pass in this factory snapshot')
    return dict(kind='exported_material_cbuffer',policy=copy.deepcopy(policy),
                source_pixel_stage=copy.deepcopy(stage),live_source_tfx_preserved=True,
                live_source_tfx_executed=False)
