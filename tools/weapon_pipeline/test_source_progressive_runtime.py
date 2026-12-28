import unittest
from source_progressive_runtime import validate_parameters


class ProgressiveInputs(unittest.TestCase):
    def fixture(self):
        program = {'parameters': {
            '1:0': dict(key='1:0', namespace=1, status='property_input', property_hash='43A361CE', dependencies=[]),
            '1:1': dict(key='1:1', namespace=1, status='property_input', property_hash='FB2E53BC', dependencies=[]),
            '1:2': dict(key='1:2', namespace=1, status='expression', expression_status='decoded', dependencies=['1:1'],
                        interpolation={'execution_recovered': True}),
        }}
        overlays = [dict(original_inputs=dict(weight_parameter='1:0', clock=dict(mode=2, clock_executable=True, parameter='1:2')))]
        return program, overlays

    def test_only_owned_dependency_closure_is_required(self):
        program, overlays = self.fixture()
        program['parameters']['1:3'] = dict(key='1:3', namespace=1, status='property_input', property_hash='0B440DA9', dependencies=[])
        self.assertEqual(validate_parameters(program, overlays), ['1:0', '1:1', '1:2'])

    def test_random_dependency_cannot_silently_become_zero(self):
        program, overlays = self.fixture()
        program['parameters']['1:1']['property_hash'] = '0B440DA9'
        with self.assertRaisesRegex(ValueError, 'Unbound original progressive property'):
            validate_parameters(program, overlays)

    def test_unrecovered_interpolation_rejected(self):
        program, overlays = self.fixture()
        program['parameters']['1:2']['interpolation']['execution_recovered'] = False
        with self.assertRaisesRegex(ValueError, 'Unrecovered'):
            validate_parameters(program, overlays)

    def test_action_local_cache_cannot_be_treated_as_shared(self):
        program, overlays = self.fixture()
        program['parameters']['1:2']['namespace'] = 0
        with self.assertRaisesRegex(ValueError, 'Activity-scoped'):
            validate_parameters(program, overlays)

    def test_unknown_clock_rejected(self):
        program, overlays = self.fixture()
        overlays[0]['original_inputs']['clock']['mode'] = 3
        with self.assertRaisesRegex(ValueError, 'recovered absolute'):
            validate_parameters(program, overlays)


if __name__ == '__main__':
    unittest.main()
