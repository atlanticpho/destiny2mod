import struct
import tempfile
import unittest
from pathlib import Path

from source_camera_globals import inspect
from source_motion import sha, write


class CameraGlobalsProvenanceTest(unittest.TestCase):
    def fixture(self, folder):
        root = Path(folder)
        (root / 'raw').mkdir()
        startup = bytearray(88)
        struct.pack_into('<Q', startup, 0, len(startup))
        struct.pack_into('<Q', startup, 8, 1)
        struct.pack_into('<q', startup, 16, 32)
        struct.pack_into('<I', startup, 48, 1)
        struct.pack_into('<I', startup, 56, 0x8080870F)
        struct.pack_into('<I', startup, 64, 0xCF483E25)
        struct.pack_into('<II', startup, 72, 0x80DD0012, 1)
        payload = bytearray(48)
        struct.pack_into('<Q', payload, 0, len(payload))
        struct.pack_into('<ff', payload, 32, 1.2566370964, 1.3439035416)
        resources = []
        for tag, schema, raw in [('80DD0011', '8080978C', startup), ('80DD0012', '80805E15', payload)]:
            (root / 'raw' / (tag + '.bin')).write_bytes(raw)
            resources.append(dict(tag=tag, schema=schema, bytes=len(raw), sha256=sha(raw)))
            write(root / 'raw' / (tag + '.json'), dict(sha256=sha(raw), metadata={'Reference': {'Hash32': int(schema, 16)}}))
        write(root / 'source_version.json', dict(strategy='DESTINY2_LATEST', packages_fingerprint='test-package-set'))
        write(root / 'camera_globals_binding.json', dict(schema=1, strategy='DESTINY2_LATEST',
            named_root='client_startup_globals', key_name='camera_globals', key='CF483E25',
            root='80DD0011', target='80DD0012', resources=resources))
        return root

    def test_nonfixed_tags_resolve_without_assigning_familiar_angles(self):
        with tempfile.TemporaryDirectory() as temp:
            report = inspect(self.fixture(temp))
            self.assertEqual(report['binding']['target'], '80DD0012')
            self.assertEqual(report['binding']['target_offset'], 72)
            self.assertTrue(report['resource_binding_verified'])
            self.assertFalse(report['native_global_values_recovered'])
            self.assertFalse(report['projection_values_applied'])
            self.assertNotIn('ads_horizontal_degrees', report)

    def test_payload_tamper_is_not_accepted_from_metadata(self):
        with tempfile.TemporaryDirectory() as temp:
            root = self.fixture(temp)
            path = root / 'raw/80DD0012.bin'
            raw = bytearray(path.read_bytes()); raw[32] ^= 1; path.write_bytes(raw)
            with self.assertRaisesRegex(ValueError, 'payload identity'):
                inspect(root)

    def test_wrong_named_key_rejected(self):
        from source_motion import read
        with tempfile.TemporaryDirectory() as temp:
            root = self.fixture(temp)
            path = root / 'camera_globals_binding.json'; binding = read(path)
            binding['key'] = '4817D638'; write(path, binding)
            with self.assertRaisesRegex(ValueError, 'named camera'):
                inspect(root)

    def test_old_version_provenance_rejected(self):
        with tempfile.TemporaryDirectory() as temp:
            root = self.fixture(temp)
            write(root / 'source_version.json', dict(strategy='SK2999', packages_fingerprint='old'))
            with self.assertRaisesRegex(ValueError, 'named camera'):
                inspect(root)


if __name__ == '__main__':
    unittest.main()
