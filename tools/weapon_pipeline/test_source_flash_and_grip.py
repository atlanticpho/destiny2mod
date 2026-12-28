import unittest
import numpy as np
from source_mounts import thirdperson_attachment,composed_ads_view
from source_additive_flash import parameters


class SourceFlashAndGripTests(unittest.TestCase):
    def test_native_elliptic_flare_varies_with_view_in_its_camera_plane(self):
        from source_elliptic_flash import reference_vertices
        axis=np.array([1.,0,0]);origin=np.array([.2,.3,.4]);size=.7;minimum=.3;maximum=1.2
        for angle in [.2,.7,1.3]:
            view=np.array([np.cos(angle),np.sin(angle),0]);camera=origin+view*4
            vertices=np.asarray(reference_vertices(origin,axis,camera,size,minimum,maximum,0))
            np.testing.assert_allclose((vertices-origin)@view,0,atol=1e-12)
            expected=minimum+abs(axis@view)**2.5*(maximum-minimum)
            self.assertAlmostEqual(np.linalg.norm(vertices[0]-vertices[1]),2*size*maximum)
            self.assertAlmostEqual(np.linalg.norm(vertices[1]-vertices[2]),2*size*expected)
        self.assertEqual([],reference_vertices(origin,axis,origin+axis,size,minimum,maximum,0))

    def test_blue_flash_requires_verified_host_visibility_routing(self):
        for remote in (False,True):
            pixel=[91,0,88,33,91,1,88,34,91,2,88,35,93,41,41,0,66,0,1,85,0,66,1,84,0,4,93,37,41,0,84,0,4,32,12,82,109 if remote else 101]
            vertex=[75,26,0 if remote else 1,82,9 if remote else 10,74,27,77,82,111 if remote else 103]
            mat=dict(stages=dict(Pixel=dict(bytecode=pixel),Vertex=dict(bytecode=vertex)))
            layout='ice_environment_remote' if remote else 'ice_environment'
            self.assertEqual((None,2.2),parameters(mat,layout));vertex[-1]+=1
            with self.assertRaisesRegex(ValueError,'routing'):parameters(mat,layout)

    def test_eye_uses_animated_reference_parent_not_bind_parent(self):
        from scipy.spatial.transform import Rotation
        reference=np.eye(4);reference[:3,3]=[.3,.1,-.2]
        root=np.eye(4);root[:3,:3]=Rotation.from_euler('z',.15).as_matrix()
        parent=root.copy();parent[:3,:3]=root[:3,:3]@Rotation.from_euler('y',.3).as_matrix();parent[:3,3]=[.12,0,.04]
        local=np.eye(4);local[:3,3]=[-.3,0,.17]
        native=dict(camera_gun=root,camera_bones={'1':[parent.tolist()]})
        view,eye=composed_ads_view(dict(reference_camera_gun=reference),native,local,
                                  parent_index=1,local_eye=local)
        # A point on the animated sight axis must remain on the view axis.
        point=parent@local@np.array([1.,0,0,1])
        np.testing.assert_allclose(np.linalg.inv(view)@np.linalg.inv(reference)@point,[1,0,0,1],atol=1e-12)
        np.testing.assert_allclose(np.linalg.inv(view)@np.linalg.inv(reference)@root,np.linalg.inv(eye),atol=1e-12)
        native['camera_bones']['1'].append(root.tolist())
        with self.assertRaisesRegex(ValueError,'disagree'):
            composed_ads_view(dict(reference_camera_gun=reference),native,local,parent_index=1,local_eye=local)

    def test_authored_eye_does_not_double_apply_ads_pose(self):
        from scipy.spatial.transform import Rotation
        idle=np.eye(4);idle[:3,:3]=Rotation.from_euler('xyz',[.05,.1,.2]).as_matrix();idle[:3,3]=[.5,.1,-.2]
        ads=np.eye(4);ads[:3,:3]=Rotation.from_euler('xyz',[.01,-.04,.02]).as_matrix();ads[:3,3]=[.3,0,-.18]
        eye=np.eye(4);eye[:3,3]=[-.27,0,.178]
        view,marker=composed_ads_view(dict(reference_camera_gun=idle.tolist()),dict(camera_gun=ads.tolist()),eye)
        animation=np.linalg.inv(idle)@ads
        np.testing.assert_allclose(np.linalg.inv(view)@animation,np.linalg.inv(marker),atol=1e-12)
        recoil=np.eye(4);recoil[:3,:3]=Rotation.from_euler('y',.2).as_matrix()
        np.testing.assert_allclose(np.linalg.inv(view)@animation@recoil,np.linalg.inv(marker)@recoil,atol=1e-12)

    def test_grip_world_size_independent_of_model_preview_scale(self):
        m=np.eye(4);m[:3,3]=[.3,.1,.2]
        evidence=dict(rows=[dict(name='grip',object_matrix=m.tolist())])
        for scale in [16,38,64]:
            mount,s=thirdperson_attachment(dict(units_per_metre=scale),evidence)
            np.testing.assert_allclose(np.asarray(mount['pivot'])*s/16,[.1,.2,-.3])
            self.assertEqual([0.,0.,0.],mount['rotation'])

    def test_missing_and_ambiguous_grip_are_not_origin_fallbacks(self):
        for rows in [[],[dict(name='grip')]*2]:
            with self.assertRaisesRegex(ValueError,'grip'):
                thirdperson_attachment(dict(units_per_metre=38),dict(rows=rows))

    def test_uniform_colour_is_not_zero_cbuffer_default(self):
        mat=dict(stages=dict(Pixel=dict(bytecode=[91,0,88,33,91,1,88,34,75,26,0,82,9],cbuffer=[[0]*4]*10)))
        self.assertEqual((0,2.2),parameters(mat,'constant_colour'))
        mat['stages']['Pixel']['bytecode'][-1]=8
        with self.assertRaisesRegex(ValueError,'Unresolved'):parameters(mat,'constant_colour')

if __name__=='__main__':unittest.main()
