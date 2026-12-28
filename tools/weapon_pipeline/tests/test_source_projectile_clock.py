"""Source-backed clock closure and rejection of silently frozen particle controls."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import copy
import unittest
from pathlib import Path
from particle_curves import decode
from source_projectile_effects import samples
SOURCE=_project_path(Path(__file__).resolve().parents[3]/'build/weapon-followup-20261007/eyes/all-projectile-chains/entity_sources/raw/80A6CA3B.bin')
@unittest.skipUnless(SOURCE.exists(),'Current extracted source fixture required')
class ProjectileClockTests(unittest.TestCase):
 def setUp(self):self.program=decode(SOURCE.read_bytes())
 def test_material_clock_stays_live(self):
  track=samples(self.program,2,3,123)
  self.assertEqual(1,len(track['uniform_expressions']))
  self.assertIn('host_scalar',str(track['uniform_expressions']))
 def test_unknown_clock_rejected(self):
  self.program['stages'][1].append({'target':[5,0,0],'expression':{'op':'host_scalar','index':7}})
  with self.assertRaisesRegex(ValueError,'Unbound projectile clock'):samples(self.program,2,3,123)
 def test_clock_cannot_freeze_particle_width(self):
  self.program['stages'][4].append({'target':[1,6,4],'expression':{'op':'read','address':[5,0,0]}})
  with self.assertRaisesRegex(ValueError,'sampled particle control'):samples(self.program,2,3,123)
