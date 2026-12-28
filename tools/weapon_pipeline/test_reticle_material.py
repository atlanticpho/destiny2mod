import copy
import json
import os
from pathlib import Path
import subprocess
import shutil
import unittest

from reticle_material import decode,evaluate,shade,compile_material,PIXEL_SHA,VERTEX_SHA

# Source byte sequences from material 80CF62EA. No inventory/weapon ID is needed
# to dispatch this material: fingerprints and material inputs determine it.
PIXEL=[91,0,88,33,77,74,12,86,39,92,121,253,73,138,41,0,42,41,0,69,0,42,41,0,82,6,
       74,95,0,82,8,74,95,1,82,9,74,95,2,82,10,74,95,3,82,11,74,95,4,82,12,75,74,5,82,21]
VERTEX=[76,2,8,83,10,75,74,4,82,14]
CONSTANTS=[[0,0,0,0],[0,0,0,0],[0,100.0001,0,0],[0,-99.0001,1,1],[0,.99,1,1]]


def surface():
    cb=[[0,0,0,0] for _ in range(22)]
    cb[3]=[.5,0,0,0];cb[4]=[1,1,1,0];cb[5]=[2.5,0,0,0];cb[7]=[1,0,0,0]
    vertex=[[0,0,0,0] for _ in range(16)];vertex[15]=[4.5,0,0,0]
    blend=dict(SourceBlend=2,DestinationBlend=6,BlendOperation=1,SourceAlphaBlend=2,
               DestinationAlphaBlend=6,AlphaBlendOperation=1,RenderTargetWriteMask=15)
    return dict(material_inputs=dict(Pixel=dict(shader_sha256=PIXEL_SHA,buffer_slot=0,tfx_bytecode=PIXEL,tfx_constants=CONSTANTS,cbuffer=cb),
        Vertex=dict(shader_sha256=VERTEX_SHA,buffer_slot=0,tfx_bytecode=VERTEX,tfx_constants=[],cbuffer=vertex)),
        textures=[dict(stage='Pixel',slot=6,texture='destiny2_shared:by_content/test',srgb=True)],
        render_states=dict(blend_enabled=True,blend=dict(BlendDesc=[blend])))


class ReticleMaterialTests(unittest.TestCase):
    def test_fixed_weapon_element_is_required_for_dynamic_mask_tint(self):
        s=surface()
        pixel=s['material_inputs']['Pixel']
        pixel['tfx_bytecode']=PIXEL[:9]+[92,73,252,232,153,82,5]+PIXEL[9:]
        self.assertEqual(compile_material(s,'DESTINY2_LATEST')['status'],'unsupported')
        result=compile_material(s,'DESTINY2_LATEST',damage_channel=3)
        self.assertEqual(result['status'],'decoded')
        self.assertEqual(result['recipe']['green_tint'],[3,3,3])
        self.assertEqual(result['fixed_damage_input'],3)

    def test_monochrome_mask_tints_both_channels_and_keeps_ads_gate(self):
        from reticle_material import MONO_PIXEL_SHA
        s=surface()
        pixel=s['material_inputs']['Pixel']
        pixel['shader_sha256']=MONO_PIXEL_SHA
        pixel['tfx_bytecode']=PIXEL[:25]+[5]
        pixel['cbuffer'][6]=[1,0,0,0]
        result=compile_material(s,'DESTINY2_LATEST')
        self.assertEqual(result['status'],'decoded')
        r=result['recipe']
        self.assertEqual(r['red_tint'],r['green_tint'])
        self.assertEqual(r['gain'],1)
        self.assertEqual(evaluate(r['control'],{'79FD498A':[0]*4}),[0]*4)
        self.assertEqual(evaluate(r['control'],{'79FD498A':[1]*4}),[1]*4)


    def test_source_bow_loaded_arrow_and_ads_multiply_without_baking(self):
        s=json.loads((Path(__file__).parent/'fixtures/reticle_80CF9712.json').read_text())
        material=compile_material(s,'DESTINY2_LATEST')
        self.assertEqual(material['status'],'decoded')
        self.assertTrue(material['ads_channel_identified'])
        recipe=material['recipe'];cb=s['material_inputs']['Pixel']['cbuffer']
        self.assertTrue(recipe['arrow_load_input'])
        self.assertEqual(recipe['red_tint'],cb[5][:3])
        self.assertEqual(recipe['green_tint'],cb[6][:3])
        for loaded in (0,.95,.98,1):
            for aim in (.98,.995,1):
                control=evaluate(recipe['control'],{'97394C37':[loaded]*4,'79FD498A':[aim]*4})
                sample=[.4,.7,.8,1];alpha=sample[2]*control[3]
                expected=[(cb[5][i]*sample[0]+cb[6][i]*sample[1])*control[i]*cb[8][0]*alpha for i in range(3)]+[alpha*min(1,max(0,cb[3][0]))]
                for actual,wanted in zip(shade(recipe,sample,control,4,1,[0,0,1,0,1]),expected):
                    self.assertAlmostEqual(actual,wanted,places=10)
        with self.assertRaisesRegex(ValueError,'Missing runtime input'):
            evaluate(recipe['control'],{'79FD498A':[1]*4})
        s['material_inputs']['Pixel']['tfx_bytecode'] += [66,0,82,8]
        self.assertEqual(compile_material(s,'DESTINY2_LATEST')['status'],'unsupported')

    def test_affine_source_shader_channels_and_alpha_discard(self):
        s=json.loads((Path(__file__).parent/'fixtures/reticle_80D00613.json').read_text())
        material=compile_material(s,'DESTINY2_LATEST')
        self.assertEqual(material['status'],'decoded')
        self.assertTrue(material['ads_channel_identified'])
        p=material['recipe'];cb=s['material_inputs']['Pixel']['cbuffer']
        for sample in ([0,0,0,1],[1,0,1,0],[.2,.4,.7,1],[.8,1,1,1]):
            for control in ([0]*4,[.5]*4,[1]*4):
                r,g,b,_=sample
                alpha=max(0,min(1,cb[6][1]*b+cb[6][0]))*control[3]
                expected=[(cb[3][1]*r+cb[3][0]+cb[5][i]*g+cb[4][i])*control[i]*cb[8][0]*alpha for i in range(3)]+[alpha]
                if alpha<1e-6:expected=[0]*4
                for a,b in zip(expected,shade(p,sample,control,4,1,[0,0,1,0,1])):self.assertAlmostEqual(a,b,places=12)
        # A changed native constant writer must not be silently ignored.
        s['material_inputs']['Pixel']['tfx_bytecode'] += [66,0,82,8]
        self.assertEqual(compile_material(s,'DESTINY2_LATEST')['status'],'unsupported')

    def test_source_channel_endian_and_external_bindings(self):
        p=decode(surface()['material_inputs']['Pixel'])
        self.assertEqual('decoded',p['status'])
        channel=next(x for x in p['inputs'] if x['kind']=='object_channel')
        self.assertEqual('79FD498A',channel['key']);self.assertEqual('parent.fp_iron_sight',channel['name'])
        self.assertEqual(39,p['bindings'][1]['encoded_target'])
        self.assertEqual('Reticle',p['bindings'][1]['expression']['name'])
        self.assertEqual(12,p['bindings'][1]['expression']['index'])
        self.assertEqual('UiHdrTransform',p['outputs']['8']['expression']['name'])
        v=decode(surface()['material_inputs']['Vertex'])
        self.assertEqual('mat4',v['outputs']['10']['type'])
        self.assertEqual(8,v['outputs']['10']['expression']['index'])

    def test_last_one_percent_curve_and_missing_input(self):
        p=compile_material(surface(),'DESTINY2_LATEST');e=p['recipe']['control']
        for x,y in [(0,0),(.98,0),(.99,0),(.995,.4999995),(1,1),(2,1)]:
            self.assertAlmostEqual(y,evaluate(e,{'79FD498A':[x]*4})[0],places=6)
        with self.assertRaisesRegex(ValueError,'Missing runtime input'):evaluate(e,{})

    def test_unknown_shader_strategy_opcode_truncation_and_blend_fail_closed(self):
        for code in ([255],[92,121],[82,6],[66,255],[69,0]):
            p=decode(dict(tfx_bytecode=code,tfx_constants=CONSTANTS))
            self.assertEqual('unsupported',p['status']);self.assertFalse(p['outputs'])
        self.assertEqual('unsupported',decode({},'DESTINY2_SHADOWKEEP')['status'])
        s=surface();s['material_inputs']['Pixel']['shader_sha256']='new-game-revision'
        self.assertEqual('unsupported',compile_material(s,'DESTINY2_LATEST')['status'])
        s=surface();s['render_states']['blend_enabled']=False
        self.assertEqual('unsupported',compile_material(s,'DESTINY2_LATEST')['status'])

    def test_source_mask_channels_premultiplication_and_visibility(self):
        p=compile_material(surface(),'DESTINY2_LATEST')['recipe']
        self.assertEqual([1,1,1,.5],shade(p,[1,0,1,0],[1]*4,4,1,[0,0,1,0,1]))
        self.assertEqual([2.5,0,0,.5],shade(p,[0,1,1,1],[1]*4,4,1,[0,0,1,0,1]))
        # Texture alpha is not the coverage channel; B and control.w are.
        self.assertEqual([.25,.25,.25,.25],shade(p,[1,0,1,0],[.5]*4,4,1,[0,0,1,0,1]))
        self.assertEqual([0,0,0,0],shade(p,[1,1,1,1],[1]*4,3,1,[0,0,1,0,1]))
        self.assertEqual([0,0,0,0],shade(p,[1,1,0,1],[1]*4,4,1,[0,0,1,0,1]))
        # Decode gamma then encode, with source HDR scale/brightness.
        self.assertEqual([3,3,3,.5],shade(p,[1,0,1,0],[1]*4,4,2,[2,2,2,0,1.5]))
        self.assertEqual([0,0,0,.5],shade(p,[1,0,1,0],[1]*4,4,1,[1,0,1,0,-1]))

    def test_same_texture_keeps_distinct_material_parameters(self):
        a=surface();b=copy.deepcopy(a)
        b['material_inputs']['Pixel']['cbuffer'][4]=[5,5,5,0]
        b['material_inputs']['Pixel']['cbuffer'][5]=[5,.75,0,0]
        b['material_inputs']['Pixel']['cbuffer'][3]=[.7,0,0,0]
        pa=compile_material(a,'DESTINY2_LATEST')['recipe'];pb=compile_material(b,'DESTINY2_LATEST')['recipe']
        self.assertEqual(pa['texture'],pb['texture']);self.assertNotEqual(pa['red_tint'],pb['red_tint'])
        self.assertEqual([5,.75,0,.7],shade(pb,[0,1,1,1],[1]*4,4,1,[0,0,1,0,1]))

    def test_swizzle_order_and_branch_output(self):
        # .wzyx = 11 10 01 00, not little-endian component ordering.
        p=decode(dict(tfx_bytecode=[66,0,41,228,82,2],tfx_constants=[[1,2,3,4]]))
        self.assertEqual([4,3,2,1],evaluate(p['outputs']['2']['expression'],{}))

    def test_lens_curve_vm_stack_order_and_missing_inputs(self):
        # Current 00525111 stack is base=8,target=2,t; verified independently
        # by check_current_tfx_lerp.py against the source handler.
        p=decode(dict(tfx_bytecode=[66,0,66,1,66,2,66,3,15,19,82,50],
            tfx_constants=[[8]*4,[2]*4,[.25]*4,[-2,3,0,0]]))
        self.assertEqual('decoded',p['status'])
        self.assertEqual([7.0625]*4,evaluate(p['outputs']['50']['expression'],{}))
        p=decode(dict(tfx_bytecode=[74,1,8,32,85,0,84,0,82,50]))
        with self.assertRaisesRegex(ValueError,'Missing runtime input'):evaluate(p['outputs']['50']['expression'],{})
        self.assertEqual([-3]*4,evaluate(p['outputs']['50']['expression'],{'1:8:float':3}))

    def test_lens_gradient_repeated_knots_and_spline8_boundary(self):
        gradient=dict(op='gradient4',constants=[[.25]*4,*[[.25,.5,0,0]]*4,[0,.5,1,1]],arg=dict(op='constant',value=[.5]*4))
        self.assertEqual([.5]*4,evaluate(gradient,{}))
        # Crossing the second block must replace, not add, the first spline.
        c=[[0]*4]*3+[[2]*4]+[[0]*4]*3+[[7]*4]+[[0,.25,.5,.75],[.8,1,1,1]]
        for x,y in ((.79,2),(.8,7),(1,7)):
            e=dict(op='spline8',constants=c,arg=dict(op='constant',value=[x]*4))
            self.assertEqual([y]*4,evaluate(e,{}))

    def test_prune_dead_simd_lanes_preserves_live_divide_error(self):
        from reticle_material import prune_vector_lanes
        c=lambda v:dict(op='constant',value=v)
        e=dict(op='divide',args=[c([1,0,0,0]),c([2,0,0,0])])
        scalar=dict(op='swizzle',components=[0]*4,arg=e)
        self.assertEqual([.5]*4,evaluate(prune_vector_lanes(scalar),{}))
        live=dict(op='swizzle',components=[1]*4,arg=e)
        with self.assertRaises(ZeroDivisionError):evaluate(prune_vector_lanes(live),{})

    def test_browser_evaluator_matches_reference_pixels(self):
        node=os.environ.get('NODE_EXE') or shutil.which('node')
        if not node:self.skipTest('Node required for browser evaluator check')
        p=compile_material(surface(),'DESTINY2_LATEST')['recipe']
        fixtures=[]
        for aim in (0,.98,.99,.995,1):
            for sample in ([1,0,1,0],[0,1,1,1],[.4,.7,.8,1]):
                for visibility in (0,3,4,7,8,12):
                    inputs={'79FD498A':[aim]*4};control=evaluate(p['control'],inputs)
                    fixtures.append(dict(recipe=p,inputs=inputs,sample=sample,visibility=visibility,
                        control=control,pixel=shade(p,sample,control,visibility,1,[0,0,1,0,1])))
        script='''const fs=require('fs'),assert=require('assert');
const {evaluateReticle,reticlePixel}=require(process.argv[1]);
for(const f of JSON.parse(fs.readFileSync(0,'utf8'))) {
 const control=evaluateReticle(f.recipe.control,f.inputs),pixel=reticlePixel(f.recipe,f.sample,control,f.visibility);
 for(let i=0;i<4;i++){assert(Math.abs(control[i]-f.control[i])<1e-10);assert(Math.abs(pixel[i]-f.pixel[i])<1e-10);}
}'''
        subprocess.run([node,'-e',script,str(Path(__file__).with_name('reticle_preview.js'))],
                       input=json.dumps(fixtures),encoding='utf-8',check=True,capture_output=True)


if __name__=='__main__':unittest.main()
