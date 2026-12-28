import copy
import unittest
from source_trinity_gear import uv1_contract,vertex_policy,identify,token_contract,validate_gpu_report


class SourceTrinityGearTests(unittest.TestCase):
    def part(self):
        return dict(positions=[[0,0,0],[1,0,0]],uv=[[.2,.3],[.4,.5]],uv1=[[.2,.7],[.4,.5]],
            colour_slots=[[.333,0,.25,0]]*2,uv1_provenance=dict(convention='native_d3d'))

    def test_uv_adapter_rejects_independent_stream(self):
        part=self.part();self.assertLess(uv1_contract(part)['maximum_difference'],1e-12)
        part['uv1'][0][1]=.3
        with self.assertRaisesRegex(ValueError,'Independent UV1'):uv1_contract(part)

    def test_uv_adapter_rejects_unproven_gear_slot(self):
        part=self.part();part['colour_slots'][1]=[.666,0,.25,0]
        with self.assertRaisesRegex(ValueError,'Weapon1Primary'):uv1_contract(part)

    def test_unknown_program_does_not_admit(self):
        self.assertIsNone(identify('void main(){discard;}','void main(){}'))

    def test_token_contract_ignores_only_comments_and_whitespace(self):
        self.assertEqual(token_contract('float4 a=1; // note\n'),token_contract('float4  a = 1 ;'))
        self.assertNotEqual(token_contract('float4 a=1;'),token_contract('float4 a=2;'))

    def gpu_report(self):
        cases=[dict(material=tag,source_kind=kind,max_normalized_error=.0004)
            for tag in ('80CFA916','80CFA91B')for kind in ('constant','source_plate_native_mips')for _ in range(81)]
        contract=dict(production_shader_sha256='original-shader',source_pixel_sha256={'80CFA916':'original-ps'},source_plate_mip_sha256={'AlbedoPlate':['all-five-original-mips']})
        return dict(status='passed',engineering_tolerance=.005,source_ps_unmodified=True,production_runtime_modified=True,
            legacy_aniso_negative_control=False,cases=cases,maximum_normalized_error=.0004,**contract),contract

    def test_gpu_evidence_accepts_exact_production_contract(self):
        report,contract=self.gpu_report();self.assertEqual(validate_gpu_report(report,contract),[])

    def test_gpu_evidence_invalidates_shader_source_or_mip_changes(self):
        report,contract=self.gpu_report()
        for key in contract:
            mutated=copy.deepcopy(report);mutated[key]='changed'
            self.assertIn('Changed '+key,validate_gpu_report(mutated,contract))

    def test_gpu_evidence_rejects_relaxed_tolerance_negative_control_or_sample_failure(self):
        report,contract=self.gpu_report()
        for key,value in (('engineering_tolerance',.01),('source_ps_unmodified',False),('legacy_aniso_negative_control',True)):
            mutated=copy.deepcopy(report);mutated[key]=value
            self.assertTrue(validate_gpu_report(mutated,contract))
        report['cases'][0]['max_normalized_error']=.006
        self.assertTrue(validate_gpu_report(report,contract))

    def test_gpu_evidence_rejects_missing_material_or_original_plate_cases(self):
        report,contract=self.gpu_report();report['cases']=report['cases'][:162]
        self.assertTrue(validate_gpu_report(report,contract))


if __name__=='__main__':unittest.main()
