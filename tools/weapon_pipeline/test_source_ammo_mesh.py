import copy
import unittest
import numpy as np
from source_ammo_mesh import loading_round
from decode_action_selectors import fnv


def fixture():
    points=[];faces=[]
    triangles=((0,1,2),(0,2,3),(4,6,5),(4,7,6),(0,4,5),(0,5,1),
               (3,2,6),(3,6,7),(0,3,7),(0,7,4),(1,5,6),(1,6,2))
    for center in (-3,0,3):
        offset=len(points)
        points.extend([[x+center,y,z] for x,y,z in [(-.5,-.5,-2),(.5,-.5,-2),(.5,.5,-2),(-.5,.5,-2),
            (-.5,-.5,2),(.5,-.5,2),(.5,.5,2),(-.5,.5,2)]])
        faces.extend([[[offset+i,offset+i,offset+i] for i in face] for face in triangles])
    mesh=dict(positions=points,normals=[[0,1,0]]*len(points),uvs=[[.1,.2]]*len(points),polys=faces)
    geo=dict(bones=[dict(name='source_rounds',parent='ammo_joint',poly_mesh=mesh)])
    rig=dict(source=[dict(index=8,hash=fnv('b_ammo'))],bone_names={'8':'ammo_joint'})
    return geo,rig,dict(pivot=[0,0,-20],rotation=[0,0,0])


class AmmoMeshTests(unittest.TestCase):
    def test_selects_intact_round_and_remaps_all_vertex_streams(self):
        geo,rig,muzzle=fixture();before=copy.deepcopy(geo)
        bones,report=loading_round(geo,rig,muzzle)
        self.assertEqual(geo,before)
        self.assertEqual(report['instances'],3)
        mesh=bones[0]['poly_mesh']
        self.assertEqual(len(mesh['polys']),12)
        np.testing.assert_allclose(np.ptp(mesh['positions'],axis=0),[1,1,4])
        for face in mesh['polys']:
            for vertex in face:
                for index,field in zip(vertex,('positions','normals','uvs')):
                    self.assertLess(index,len(mesh[field]))

    def test_ambiguous_barrel_and_missing_named_joint_fail(self):
        geo,rig,muzzle=fixture();muzzle['pivot'][0]=1.5
        with self.assertRaisesRegex(ValueError,'unique loading round'):loading_round(geo,rig,muzzle)
        rig['source'][0]['hash']=fnv('b_drum')
        with self.assertRaisesRegex(ValueError,'b_ammo'):loading_round(geo,rig,muzzle)


if __name__=='__main__':unittest.main()
