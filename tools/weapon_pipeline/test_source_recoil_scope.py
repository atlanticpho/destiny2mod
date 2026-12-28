import struct
import unittest
from unittest.mock import patch
from source_scope import recoil_modifiers,selected_recoil_modifiers
from source_recoil_math import scope_parameters,native_zoom_ratio,recoil_fraction_shot,recoil_fraction_decay


def scope(values):
    data=bytearray(0x300)
    struct.pack_into('<Q',data,0,len(data))
    struct.pack_into('<q',data,24,0x80-24)
    struct.pack_into('<I',data,0x7c,0x80802b93)
    struct.pack_into('<I',data,0x80+0x154,0x80802ba4)
    struct.pack_into('<3f',data,0x80+0xec,*values)
    return bytes(data)


class RecoilScopeTests(unittest.TestCase):
    def test_scalar_offsets_and_no_camera_inheritance(self):
        value=recoil_modifiers(scope((.5,1,.8)))
        self.assertEqual(value['angle_cap']['offset'],0x16c)
        self.assertAlmostEqual(value['return_speed']['value'],.8)
        self.assertEqual(recoil_modifiers(scope((0,0,0)))['angle_cap']['value'],0)
        for bad in (-1,float('inf'),float('nan')):
            with self.assertRaises(ValueError):recoil_modifiers(scope((bad,1,1)))

    def selected(self,alternatives):
        first=scope((.5,1,.8))
        with patch('source_scope.discover',return_value=[dict(source_component='eye',owner_entity='entity')]), \
             patch('source_scope.checked_raw',return_value=first), \
             patch('source_scope.scope_components',return_value=iter([('entity','eye',first)]+alternatives)):
            return selected_recoil_modifiers('unused',{})

    def test_markerless_unique_provider_without_rig(self):
        first=scope((.5,1,.8))
        with patch('source_scope.checked_raw',return_value=first), patch('source_scope.scope_components',return_value=[('entity','single',first)]):
            result=selected_recoil_modifiers('unused',None)
            self.assertEqual(result['source_component'],'single')
            self.assertEqual(result['owner_entities'],['entity'])
            self.assertEqual(len(result['scope_candidates']),1)

    def test_markerless_ambiguous_owner_is_rejected(self):
        with patch('source_scope.scope_components',return_value=[('entity','a',scope((.5,1,.8))),('entity','b',scope((1,1,1)))]):
            with self.assertRaisesRegex(ValueError,'No unique'):
                selected_recoil_modifiers('unused',None)

    def test_markerless_scope_cannot_silently_override_eye_scope(self):
        with self.assertRaisesRegex(ValueError,'disagree'):
            self.selected([('extra','markerless',scope((1,1,1)))])

    def test_equivalent_scope_evidence_is_preserved(self):
        result=self.selected([('extra','markerless',scope((.5,1,.8)))])
        self.assertEqual(result['selection'],'equivalent_modifiers')
        self.assertEqual(len(result['scope_candidates']),2)
        self.assertFalse(result['zoom_correction']['runtime_input_bound'])

    def test_zoom_does_not_scale_speeds(self):
        cap,kick,recovery,impulse=scope_parameters([.2,2,3],[.5,1,.8],2)
        self.assertAlmostEqual(cap,.05)
        self.assertEqual(kick,2)
        self.assertAlmostEqual(recovery,2.4,places=6)
        self.assertEqual(impulse,.5)

    def test_native_zoom_is_angle_ratio_and_reversible(self):
        self.assertAlmostEqual(native_zoom_ratio(.25,1.2,.4,1.5),1.5,places=6)
        self.assertAlmostEqual(native_zoom_ratio(.25,1.2,.4,1.5,False),2.5,places=6)
        self.assertEqual(native_zoom_ratio(.5,0,0,1.5),1)

    def test_fraction_provider_owns_accumulation(self):
        # No extra current-fraction addition after the curve already consumed it.
        self.assertAlmostEqual(recoil_fraction_shot(.2,.3,.5,0,1),.25)
        self.assertEqual(recoil_fraction_shot(2,2,1,0,1),1)
        self.assertEqual(recoil_fraction_shot(-2,0,1,0,1),0)

    def test_fraction_decay_gate_and_zero_time(self):
        self.assertAlmostEqual(recoil_fraction_decay(.3,.1,2,0,1),.25)
        self.assertEqual(recoil_fraction_decay(.3,.016,0,0,1),0)
        self.assertAlmostEqual(recoil_fraction_decay(.3,2,1,0,1,True),.3)


if __name__=='__main__':unittest.main()
