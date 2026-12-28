"""Exercise the real offline installer with independently owned native copies."""
import copy
import tempfile
import unittest
from pathlib import Path

from install_bow_hand_contacts import install
from runtime_animation_provenance import synchronize
from source_motion import read, sha, write


class BowAnimationProvenanceTest(unittest.TestCase):
    def test_install_hashes_each_written_native_and_preserves_other_fields(self):
        with tempfile.TemporaryDirectory() as temporary:
            base = Path(temporary)
            root, stage, resources = base/'root', base/'stage', base/'resources'
            slug = 'weapon_test_bow'
            old_rig = dict(hands=dict(righthand={'old': True}), camera={'source': 19})
            rig = copy.deepcopy(old_rig)
            rig['hands']['righthand'] = {'source_contact_bind_local': [1, 2, 3]}
            source = {'animations': {'native.test': {
                'animation_length': 1,
                'bones': {'righthand': {'position': {'0': [4, 5, 6]}}}}}}
            write(stage/slug/'rig.json', rig)
            write(stage/slug/'animations'/f'{slug}_native.animation.json', source)
            write(stage/slug/'hand-contact-audit.json', dict(
                max_after_contact_error_pixels=0, max_after_axis_error_degrees=0))
            write(root/'converted/first_person/rig.json', old_rig)
            write(root/'direct_export_report.json', {'resource_folder': str(root/'resourcepack')})
            summary = base/'summary.json'
            write(summary, {'weapons': [{'root': str(root), 'weapon': slug}]})
            assets = [resources/'assets/destiny2_gunpack',
                      root/'resourcepack/assets/destiny2_gunpack',
                      root/'converted/first_person']
            originals = {}
            for index, asset in enumerate(assets):
                runtime = dict(animation_sha256='stale-'+str(index), independent_owner=index,
                               untouched={'unicode': '独立副本', 'value': index+.125},
                               source_charge_controls=dict(
                                   weapon_rig=copy.deepcopy(old_rig),
                                   provenance={'unrelated': 'keep'}))
                write(asset/'native'/f'{slug}_runtime.json', runtime)
                originals[asset] = copy.deepcopy(runtime)
                for native in (False, True):
                    animation = copy.deepcopy(source)
                    animation['owner'] = {'copy': index, 'native': native}
                    animation['animations']['native.test']['bones']['root'] = {
                        'position': {'0': [index, 0, int(native)]}}
                    animation['animations']['native.test']['bones']['righthand'] = {'old': True}
                    filename = f'{slug}_native.animation.json' if native else f'{slug}.animation.json'
                    write(asset/'animations'/filename, animation)
            receipt = install(summary, stage, resources, base/'receipt')
            native_hashes = set()
            for asset in assets:
                native = asset/'animations'/f'{slug}_native.animation.json'
                runtime_path = asset/'native'/f'{slug}_runtime.json'
                runtime = read(runtime_path)
                actual = sha(native.read_bytes())
                native_hashes.add(actual)
                self.assertEqual(actual, runtime['animation_sha256'])
                self.assertNotEqual(actual, sha((asset/'animations'/f'{slug}.animation.json').read_bytes()))
                self.assertEqual(
                    {k: v for k, v in runtime.items() if k not in ('source_charge_controls', 'animation_sha256')},
                    {k: v for k, v in originals[asset].items() if k not in ('source_charge_controls', 'animation_sha256')})
                row = next(row for row in receipt['files'] if Path(row['path']) == runtime_path.resolve())
                self.assertEqual(originals[asset]['animation_sha256'], row['animation_provenance']['before_animation_sha256'])
                self.assertEqual(actual, row['animation_provenance']['animation_sha256'])
                self.assertEqual(originals[asset], read(row['backup']))
            self.assertEqual(len(assets), len(native_hashes))
            self.assertTrue(receipt['each_runtime_matches_its_written_native_animation'])

    def test_missing_native_does_not_change_runtime(self):
        with tempfile.TemporaryDirectory() as temporary:
            runtime = {'animation_sha256': 'keep', 'unrelated': {'n': 1}}
            before = copy.deepcopy(runtime)
            with self.assertRaises(FileNotFoundError):
                synchronize(runtime, Path(temporary)/'absent.animation.json')
            self.assertEqual(before, runtime)


if __name__ == '__main__':
    unittest.main()
