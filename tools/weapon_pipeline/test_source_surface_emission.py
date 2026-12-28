import json
import tempfile
import unittest
from pathlib import Path

import numpy as np
from PIL import Image

from source_surface_emission import bind, PRODUCER


class SourceSurfaceEmissionTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        self.slug = 'weapon_123'
        self.profile = self.root / (self.slug+'.surface.json')
        self.color = np.full((2, 2, 4), 255, dtype=np.uint8)
        self.emission = np.zeros((2, 2, 4), dtype=np.uint8)

    def save(self):
        Image.fromarray(self.color).save(self.root / (self.slug+'.png'))
        Image.fromarray(self.emission).save(self.root / (self.slug+'_emission.png'))

    def test_binds_existing_source_pixels_without_changing_rgb_or_labpbr(self):
        self.emission[1, 0] = (10, 150, 255, 255)
        self.save()
        texture = self.root / (self.slug+'_emission.png')
        before = texture.read_bytes()
        result = bind(self.root, self.slug)
        value = json.loads(self.profile.read_text())
        self.assertEqual(result['status'], 'bound')
        self.assertEqual(value['source_emission']['visible_emission_pixels'], 1)
        self.assertEqual(value['producer'], PRODUCER)
        self.assertEqual(value['idle']['emission'], 'destiny2_gunpack:textures/gun/uv/weapon_123_emission.png')
        self.assertFalse(value['translucent'])
        self.assertEqual(before, texture.read_bytes())
        self.assertEqual(bind(self.root, self.slug), result)

    def test_zero_rebake_disables_its_own_stale_binding_for_reinstall(self):
        self.emission[0, 0] = (200, 100, 0, 255)
        self.save()
        bind(self.root, self.slug)
        self.emission[:] = 0
        self.save()
        self.assertEqual(bind(self.root, self.slug)['status'], 'no_visible_source_emission')
        self.assertTrue(json.loads(self.profile.read_text())['disabled'])

    def test_dynamic_surface_profile_is_never_replaced(self):
        text = json.dumps(dict(translucent=True, idle={}, firing=dict(emission=['source:frame0','source:frame1'])))
        self.profile.write_text(text)
        self.save()
        self.assertEqual(bind(self.root, self.slug)['status'], 'existing_profile_preserved')
        self.assertEqual(text, self.profile.read_text())

    def test_opaque_black_is_rejected_before_it_becomes_a_shader_black_plate(self):
        self.emission[..., 3] = 255
        self.emission[0, 0, 0] = 100
        self.save()
        with self.assertRaisesRegex(ValueError, 'opaque black'):
            bind(self.root, self.slug)
        self.assertFalse(self.profile.exists())

    def test_emission_cannot_fill_transparent_holes(self):
        self.emission[0, 0] = (255, 255, 255, 255)
        self.color[0, 0, 3] = 0
        self.save()
        with self.assertRaisesRegex(ValueError, 'transparent base'):
            bind(self.root, self.slug)

    def test_resource_closure_includes_static_and_animated_passes_only(self):
        from direct_package import surface_texture_references
        emission='destiny2_gunpack:textures/gun/uv/weapon_123_emission.png'
        frame='destiny2_gunpack:textures/gun/uv/weapon_123_fire_1.png'
        profile=dict(idle=dict(emission=emission),firing=dict(emission=[emission,frame]),
                     source_emission=dict(texture='offline.png',sha256='proof'))
        self.assertEqual(list(surface_texture_references(profile)),[emission,emission,frame])
        with self.assertRaisesRegex(ValueError,'Invalid gun surface texture'):
            list(surface_texture_references(dict(idle=dict(emission='missing_namespace.png'))))


if __name__ == '__main__':
    unittest.main()
