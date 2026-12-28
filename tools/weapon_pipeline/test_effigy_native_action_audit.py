"""Prevent an original selector fallback from being promoted to an Effigy action."""
import unittest

from audit_effigy_native_actions import admit_sphere_action


class NativeActionAdmissionTests(unittest.TestCase):
    def test_exact_carry_clip_still_requires_sphere_dispatch(self):
        chosen = dict(choices=[dict(hash64='7BB431ED89760000')], path=[
            dict(dimension=3, token='AFA6D2DC', entry_fallback=False)])
        self.assertFalse(admit_sphere_action(chosen, sphere_dispatch_verified=False))

    def test_sword_entry_fallback_cannot_be_admitted_even_with_dispatch(self):
        chosen = dict(choices=[dict(hash64='5FD47350A1000000')], path=[
            dict(dimension=3, token='924E78C4', entry_fallback=True)])
        self.assertFalse(admit_sphere_action(chosen, sphere_dispatch_verified=True))

    def test_verified_dispatch_and_authored_type_branch_can_be_admitted(self):
        chosen = dict(choices=[dict(hash64='7BB431ED89760000')], path=[
            dict(dimension=3, token='AFA6D2DC', entry_fallback=False)])
        self.assertTrue(admit_sphere_action(chosen, sphere_dispatch_verified=True))

    def test_unresolved_selector_has_no_action(self):
        self.assertFalse(admit_sphere_action(dict(choices=None, path=[]),
            sphere_dispatch_verified=True))


if __name__ == '__main__':
    unittest.main()
