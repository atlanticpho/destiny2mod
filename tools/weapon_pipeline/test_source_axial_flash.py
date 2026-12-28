import unittest
import numpy as np
from source_axial_flash import reference_vertices


class AxialGeometryTests(unittest.TestCase):
    def test_third_brake_is_excluded_before_unsupported_resource_decoding(self):
        from pathlib import Path
        from tempfile import TemporaryDirectory
        from source_motion import write
        from source_muzzle_flash import build
        from decode_action_selectors import fnv
        with TemporaryDirectory() as tmp:
            root=Path(tmp)
            write(root/'converted/source_fire_effects.json',dict(component='test',nodes=[
                dict(index=0,group='group',name_hash=fnv('3rd'),parent=-1,start=0),
                dict(index=1,group='particle',parent=0,name_hash=fnv('flash_brake'),particles=['not_extracted'])]))
            write(root/'converted/first_person/rig.json',dict(units_per_metre=38))
            result=build(root,'test',root/'shared')
            self.assertEqual([],result['layers']);self.assertEqual([],result['omitted'])
            self.assertEqual('excluded_by_project_scope',result['excluded'][0]['reason'])

    def test_muzzle_forward_extent_does_not_follow_camera(self):
        origin=np.array([2.,3.,4.]);axis=np.array([0.,0.,-1.])
        for camera in ([7,3,4],[2,8,4],[5,7,8]):
            vertices=np.array(reference_vertices(origin,axis,camera,.1,2,1,0))
            forward=(vertices-origin)@axis
            np.testing.assert_allclose(np.sort(forward),[-.07,-.07,.33,.33])
            sideways=vertices-origin-forward[:,None]*axis
            np.testing.assert_allclose(np.linalg.norm(sideways,axis=1),.1)

    def test_axis_parallel_to_camera_has_no_degenerate_geometry(self):
        self.assertEqual(reference_vertices([0,0,0],[0,0,-1],[0,0,2],1,1,1,0),[])

    def test_rotated_socket_rotates_the_entire_strip(self):
        a=np.array(reference_vertices([0,0,0],[1,0,0],[0,0,3],1,2,.5,.2))
        b=np.array(reference_vertices([0,0,0],[0,1,0],[0,0,3],1,2,.5,.2))
        rotate=np.array([[0,-1,0],[1,0,0],[0,0,1]])
        np.testing.assert_allclose(a@rotate.T,b,atol=1e-8)


if __name__=='__main__':unittest.main()
