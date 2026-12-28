import copy
import unittest
import tempfile
from pathlib import Path
from source_motion import write
from source_recoil import apply, DIRECTIONS, resolve_source_root


class SourceRootOwnership(unittest.TestCase):
    def fixture(self,base):
        folder=base/'123';root=folder/'runs'/'owned';root.mkdir(parents=True)
        write(folder/'latest.json',dict(id='weapon_123',root=str(root)))
        write(folder/'api_inventory.json',dict(hash=123))
        return folder,root

    def test_legacy_envelope_resolves_only_its_owned_run(self):
        with tempfile.TemporaryDirectory() as tmp:
            base=Path(tmp);folder,root=self.fixture(base)
            self.assertEqual(resolve_source_root(dict(weapon='weapon_123'),dict(inventory_hash=123),[base]),root.resolve())
            self.assertIsNone(resolve_source_root(dict(weapon='weapon_other'),dict(hash=123),[base]))

    def test_mismatched_normalized_inventory_rejected(self):
        with tempfile.TemporaryDirectory() as tmp:
            base=Path(tmp);folder,root=self.fixture(base)
            write(folder/'api_inventory.json',dict(hash=999))
            with self.assertRaises(ValueError):resolve_source_root(dict(weapon='weapon_123'),dict(hash=123),[base])

    def test_cross_inventory_run_rejected(self):
        with tempfile.TemporaryDirectory() as tmp:
            base=Path(tmp);folder,root=self.fixture(base)
            write(folder/'latest.json',dict(id='weapon_123',root=str(base/'999'/'runs'/'other')))
            with self.assertRaises(ValueError):resolve_source_root(dict(weapon='weapon_123'),dict(hash=123),[base])


class RecoilInputs(unittest.TestCase):
    def fixture(self):
        cols=list(DIRECTIONS.values())
        group=dict(hash='group',tables=[dict(columns=cols,rows=[[-.02,-.04,.01,-.01],[-.03,-.06,0,0]],minimum=0,maximum=100,interpolation='linear')])
        report=dict(selected_group='group',owners=[dict(tag='owned',sha256='digest',groups=[group])])
        data=dict(source_perk_stats=dict(curves=dict(recoil=dict(values=[1,.5]))))
        return report,data

    def test_signed_endpoints_not_sorted_or_abs(self):
        r,d=self.fixture();self.assertEqual(apply(r,d)['status'],'installed')
        self.assertEqual(d['source_perk_stats']['curves']['recoil_pitch_min']['values'],[-.02,-.03])
        self.assertEqual(d['source_perk_stats']['curves']['recoil_yaw_max']['values'],[-.01,0])
        self.assertFalse(d['source_recoil']['native_solver_verified'])

    def test_no_borrowing_other_group(self):
        r,d=self.fixture();r['selected_group']='other'
        self.assertEqual(apply(r,d)['status'],'unresolved');self.assertNotIn('source_recoil',d)

    def test_missing_column_does_not_partially_mutate(self):
        r,d=self.fixture();r['owners'][0]['groups'][0]['tables'][0]['columns'][2]=None
        before=copy.deepcopy(d);self.assertEqual(apply(r,d)['status'],'unresolved');self.assertEqual(d,before)

    def test_ambiguous_owner_rejected(self):
        r,d=self.fixture();r['owners']*=2
        self.assertEqual(apply(r,d)['status'],'unresolved')

    def test_nonfinite_input_rejected(self):
        r,d=self.fixture();r['owners'][0]['groups'][0]['tables'][0]['rows'][0][0]=float('nan')
        with self.assertRaises(ValueError):apply(r,d)


if __name__=='__main__':unittest.main()
