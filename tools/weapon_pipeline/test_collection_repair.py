"""MC equipment adapter regression checks. No game files or network required."""
import unittest
from package_collection_baseline import attach_mc_arms
from install_collection_batch import validate_gun_bounds
from source_mounts import merge_owned_sockets


def socket(role,x):
    return dict(name_hash=role,name=role,parent_hash="base",
                object_matrix=[[1,0,0,x],[0,1,0,.125],[0,0,1,-.25],[0,0,0,1]])


class CollectionRepairTests(unittest.TestCase):
    def test_body_offset_required_even_without_extra_surfaces(self):
        desc=dict(texture_width=1024,texture_height=512,visible_bounds_width=3,visible_bounds_height=3)
        model={"minecraft:geometry":[dict(description=desc)]}
        for bad in (None,[0,0],[0,0,float("nan")]):
            desc["visible_bounds_offset"]=bad
            with self.assertRaises(ValueError):validate_gun_bounds(model,"test")
        desc["visible_bounds_offset"]=[0,0,0]
        validate_gun_bounds(model,"test")

    def test_mc_palm_endpoints_and_owned_socket_conflicts(self):
        shape=dict(bones=[dict(name=side+suffix) for side in ("left","right") for suffix in ("hand","hand_pos")])
        rows=[socket("support",.38),socket("support",.39),socket("grip",0)]
        owner=dict(entity="render",component="group",rows=rows)
        with self.assertRaises(ValueError):merge_owned_sockets(dict(rows=[]),[owner])
        selected=merge_owned_sockets(dict(rows=[]),[owner],multi_roles={"support"})
        attach_mc_arms(shape,selected,16)
        bones={b["name"]:b for b in shape["bones"]}
        for side,x,z in [("left",-6,-6.16),("right",6,0)]:
            hand=side+"hand"
            child=bones[hand+"_pos"]
            self.assertEqual(child["parent"],hand)
            self.assertEqual(bones[hand]["pivot"],[2,-4,z])
            self.assertEqual(child["pivot"],[2-x,-16,z])
        with self.assertRaises(ValueError):attach_mc_arms(shape,selected,38)
