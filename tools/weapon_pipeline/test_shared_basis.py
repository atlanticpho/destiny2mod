import unittest
from shared_player_motion import shared_basis,constant_holding_layer,validate_shared_header,reload_holding_reference


class SharedBasisTests(unittest.TestCase):
    def test_reload_reference_requires_source_actions_and_agreeing_poses(self):
        import tempfile
        from pathlib import Path
        import numpy as np
        from source_motion import sha
        from decode_action_selectors import fnv
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);a=np.array([[[0,0,0,1,0,0,0,1]]],dtype=float)
            rows=[]
            for tag in ('A','B'):
                np.savez(root/f'{tag}.npz',controls=a)
                rows.append(dict(tag=tag,sample_sha256=sha((root/f'{tag}.npz').read_bytes())))
            selectors=dict(evaluations=[dict(action_hash=fnv(n),variants=[dict(choices=[dict(clip=t,weight=1) for t in ('A','B')])]) for n in ('reload_empty','reload_full')])
            self.assertEqual('A',reload_holding_reference(selectors,rows,root)['clip'])
            with self.assertRaises(ValueError):reload_holding_reference(dict(evaluations=selectors['evaluations'][:1]),rows,root)
            a[0,0,4]=.02;np.savez(root/'B.npz',controls=a)
            with self.assertRaisesRegex(ValueError,'Changed'):reload_holding_reference(selectors,rows,root)
            rows[1]['sample_sha256']=sha((root/'B.npz').read_bytes())
            with self.assertRaisesRegex(ValueError,'disagree'):reload_holding_reference(selectors,rows,root)

    def test_layer_cannot_replace_absolute_idle_basis(self):
        idle=[dict(clip='layer',weight=100),dict(clip='owned',weight=1)]
        self.assertEqual('owned',shared_basis({'layer':{'idle'}},idle,{'owned'}))
        with self.assertRaises(ValueError):shared_basis({'layer':{'idle'}},idle,set())

    def test_only_complete_constant_layer_has_explicit_hold_contract(self):
        import copy
        h=dict(mode_raw=2,channels=3,blocks=[dict(dynamic=False,channel_masks=[[0,1,2]]*3)])
        self.assertTrue(constant_holding_layer(h))
        validate_shared_header(h,2,allow_constant_hold=True)
        with self.assertRaises(ValueError):validate_shared_header(h,2)
        for field in ('dynamic','sparse','mode'):
            bad=copy.deepcopy(h)
            if field=='dynamic':bad['blocks'][0]['dynamic']=True
            elif field=='sparse':bad['blocks'][0]['channel_masks'][0]=[0,1]
            else:bad['mode_raw']=3
            self.assertFalse(constant_holding_layer(bad))
            with self.assertRaises(ValueError):validate_shared_header(bad,2,allow_constant_hold=True)

    def test_native_rig_needs_no_foreign_idle(self):
        self.assertIsNone(shared_basis({},[dict(clip='owned',weight=1)]))

    def test_missing_shared_basis_still_rejects_incomplete_transfer(self):
        with self.assertRaisesRegex(ValueError,'No referenced shared idle'):
            shared_basis({'foreign_jump':{'jump'}},[dict(clip='owned',weight=1)])

    def test_only_requested_shared_idle_can_supply_basis(self):
        self.assertEqual('shared_idle',shared_basis({'shared_idle':{'idle'}},[
            dict(clip='owned',weight=100),dict(clip='shared_idle',weight=1)]))
