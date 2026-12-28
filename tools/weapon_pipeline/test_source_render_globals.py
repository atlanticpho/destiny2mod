"""Named native-global discovery, version cache identity and immutable payloads."""
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

import numpy as np
from PIL import Image

import source_render_globals as globals


class NativeGlobalsTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        self.source = self.root / 'source'
        self.resources = self.root / 'resources'
        (self.source / 'global_textures').mkdir(parents=True)
        (self.source / 'materials').mkdir()
        # Arbitrary tag identities and bytes, intentionally unrelated to the
        # current source snapshot. Discovery must follow named fields.
        self.raw = np.array([.11, .27, .45, .62] * 8, dtype='<f2').tobytes()
        (self.source / 'global_textures/ABCDEF12.pixels.bin').write_bytes(self.raw)
        Image.new('RGBA', (4, 2), (21, 42, 63, 84)).save(self.source / 'global_textures/ABCDEF12.png')
        self.document = dict(strategy='DESTINY2_LATEST', render_globals='DEAD0001', global_texture_tag='DEAD0002',
            global_textures=[dict(name='IridescenceLookup', tag='ABCDEF12', format='R16G16B16A16_FLOAT',
                srgb=False, dimension='D2', width=4, height=2, pixels_sha256=globals.sha(self.raw))],
            pipelines=[dict(name='deferred_shading', material='ABCDEF34')])
        (self.source / 'materials/ABCDEF34_Pixel.bin').write_bytes(b'supported consumer')
        globals.write(self.source / 'render_globals.json', self.document)
        globals.write(self.source / 'source_version.json', dict(strategy='DESTINY2_LATEST', packages_fingerprint='test version'))
        mock = patch.dict(globals.CONSUMERS, {'deferred_shading': globals.sha(b'supported consumer')}, clear=True)
        mock.start()
        self.addCleanup(mock.stop)

    def install(self):
        return globals.install(self.source, self.resources)

    def test_named_lookup_accepts_new_tag_and_preserves_original_half_bytes(self):
        result = self.install()
        self.assertEqual(result['source_texture'], 'ABCDEF12')
        installed = self.resources / 'assets/destiny2_shared/textures/by_content' / (globals.sha(self.raw) + '.rgba16f')
        self.assertEqual(installed.read_bytes(), self.raw)
        self.assertEqual(globals.read(result['manifest'])['source_version']['packages_fingerprint'], 'test version')

    def test_changed_consumer_does_not_publish_stale_material_equation(self):
        (self.source / 'materials/ABCDEF34_Pixel.bin').write_bytes(b'changed consumer')
        with self.assertRaisesRegex(ValueError, 'consumer changed'):
            self.install()
        self.assertFalse((self.resources / 'assets').exists())

    def test_corrupt_immutable_content_is_not_silently_replaced(self):
        result = self.install()
        installed = self.resources / 'assets/destiny2_shared/textures/by_content' / (globals.sha(self.raw) + '.rgba16f')
        installed.write_bytes(b'corrupt')
        with self.assertRaisesRegex(ValueError, 'content conflicts'):
            self.install()
        self.assertEqual(installed.read_bytes(), b'corrupt')

    def test_srgb_or_wrong_format_cannot_be_used_as_linear_half_lookup(self):
        self.document['global_textures'][0]['srgb'] = True
        globals.write(self.source / 'render_globals.json', self.document)
        with self.assertRaisesRegex(ValueError, 'format'):
            self.install()

    def test_changed_package_snapshot_has_different_cache_identity(self):
        game = self.root / 'common/TestGame'
        (game / 'packages').mkdir(parents=True)
        package = game / 'packages/globals.pkg'
        package.write_bytes(b'old')
        before = globals.package_identity(game)
        package.write_bytes(b'new version')
        after = globals.package_identity(game)
        self.assertNotEqual(before['packages_fingerprint'], after['packages_fingerprint'])


if __name__ == '__main__':
    unittest.main()
