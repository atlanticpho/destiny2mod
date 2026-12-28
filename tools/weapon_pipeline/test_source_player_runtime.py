import copy
import struct
import unittest
import numpy as np
from shared_player_motion import compatible_prefix,validate_shared_header,complete_absolute_prefix
from source_player_runtime import compile_runtime,choose_branch
from build_native_runtime import ALIASES
from decode_action_selectors import fnv


class SharedControlsTests(unittest.TestCase):
    def test_rest_can_differ_only_for_complete_absolute_channels(self):
        header=dict(mode_raw=0,blocks=[dict(channel_masks=[[0,1],[0],[0,1]]),dict(channel_masks=[[],[1],[]])])
        self.assertTrue(complete_absolute_prefix(header,2))
        missing=copy.deepcopy(header);missing['blocks'][1]['channel_masks'][1]=[]
        self.assertFalse(complete_absolute_prefix(missing,2))
        self.assertFalse(complete_absolute_prefix(dict(header,mode_raw=2),2))
        a=self.resource();b=self.resource();b[512]^=1;bones=[{'hash':'a','parent':-1},{'hash':'b','parent':0}]
        self.assertFalse(compatible_prefix(a,b,bones,bones,2))
        self.assertTrue(compatible_prefix(a,b,bones,bones,2,rest_independent=True))
        b[352]^=1
        self.assertFalse(compatible_prefix(a,b,bones,bones,2,rest_independent=True))

    def resource(self):
        raw=bytearray(700);struct.pack_into('<Q',raw,0,len(raw));struct.pack_into('<q',raw,24,40)
        struct.pack_into('<I',raw,60,0x80808b5f)
        for field,start,stride in ((0xb8,352,52),(0xc8,512,32)):
            at=64+field;struct.pack_into('<I',raw,at,2);struct.pack_into('<q',raw,at+8,start-at-24)
            raw[start:start+2*stride]=bytes([stride])*(2*stride)
        return raw

    def test_same_dimensions_do_not_imply_shared_binding(self):
        a=self.resource();b=self.resource();bones=[{'hash':'a','parent':-1},{'hash':'b','parent':0}]
        self.assertTrue(compatible_prefix(a,b,bones,bones,2))
        for offset in (352,512):
            altered=b.copy();altered[offset]^=1
            self.assertFalse(compatible_prefix(a,altered,bones,bones,2))
        changed=copy.deepcopy(bones);changed[1]['parent']=-1
        self.assertFalse(compatible_prefix(a,b,bones,changed,2))
        malformed=b.copy();struct.pack_into('<q',malformed,64+0xb8+8,999999)
        self.assertFalse(compatible_prefix(a,malformed,bones,bones,2))

    def test_foreign_dynamic_controls_and_additive_are_not_silently_ignored(self):
        header=dict(mode_raw=0,blocks=[dict(dynamic=True,channel_masks=[[0],[1]])])
        validate_shared_header(header,2)
        header['blocks'][0]['channel_masks'][0].append(2)
        with self.assertRaisesRegex(ValueError,'foreign'):validate_shared_header(header,2)
        header['blocks']=[];header['mode_raw']=1
        with self.assertRaisesRegex(ValueError,'Additive'):validate_shared_header(header,2)


class SourceRuntimeTests(unittest.TestCase):
    def test_trigger_condition_precedes_pose_similarity(self):
        variants=[dict(status='selectable',runtime_conditions={'14':fnv(token)},choices=[dict(clip=clip,weight=1)])
                  for token,clip in [('fire_auto','AUTO'),('','MANUAL')]]
        score=lambda clip,action:0 if clip=='AUTO' else 10
        for mode,expected in [('semi','MANUAL'),('burst','MANUAL'),('auto','AUTO')]:
            picked,_=choose_branch('fire',variants,{},score,{},mode)
            self.assertEqual(expected,picked['choices'][0]['clip'])
        # A gun with only a default branch must remain supported in auto mode.
        picked,_=choose_branch('fire',variants[1:],{},score,{},'auto')
        self.assertEqual('MANUAL',picked['choices'][0]['clip'])

    def source(self):
        actions=[];animations={};conditions={}
        for i,action in enumerate(ALIASES.values()):
            clip=f'{i+1:08X}';token=f'{i+100:08X}';conditions[action]=token
            actions.append(dict(action_hash=fnv(action),names=[action],type=2,links=[[12,0]],
                conditions=[dict(name_hash=token,names=[],less=-1,greater=-1,result=-1)],choices=[[dict(clip=clip,weight=1)]]))
            animations['native.'+clip.lower()]=dict(bones={},animation_length=.1)
        animations['native.abcdefab']=dict(bones={},animation_length=.5)
        return dict(source_context={'3':'DEADBEEF'},token_registry={},actions=actions),animations,conditions

    def test_per_action_conditions_are_not_replaced_by_one_global_template(self):
        source,animations,conditions=self.source();original=copy.deepcopy(animations)
        resource,result=compile_runtime(source,animations,lambda clip,action:0.,'native.abcdefab')
        self.assertEqual(original,animations)
        self.assertEqual({'3':'DEADBEEF'},resource['context'])
        self.assertEqual(conditions,{k:v['12'] for k,v in resource['action_contexts'].items()})
        self.assertFalse(resource['native_input_assignment_recovered'])
        self.assertTrue(result['run']['loop']);self.assertFalse(result['shoot']['loop'])
        for clip in animations:self.assertEqual(animations[clip],result[clip])

    def test_missing_weighted_candidate_rejects_entire_action(self):
        source,animations,_=self.source()
        source['actions'][0]['choices'][0].append(dict(clip='FFFFFFFF',weight=.2))
        with self.assertRaisesRegex(ValueError,'No complete source branch'):compile_runtime(source,animations,lambda *a:0.,'native.abcdefab')

    def test_segmented_reload_keeps_owned_clips_without_inventing_exit(self):
        source,animations,_=self.source()
        for action in source['actions']:
            name=action['names'][0]
            replacement={'reload_empty':'reload_enter','reload_full':'reload_continue_empty'}.get(name)
            if replacement:
                action['names']=[replacement];action['action_hash']=fnv(replacement)
                tag=action['choices'][0][0]['clip']
                animations['native.'+tag.lower()]['animation_length']=.5 if replacement=='reload_enter' else .9
        original=copy.deepcopy(animations)
        resource,result=compile_runtime(source,animations,lambda *a:0.,'native.abcdefab')
        config=resource['segmented_reload']
        self.assertEqual({'reload_intro':'reload_enter','reload_loop':'reload_continue_empty'},config['actions'])
        self.assertEqual((.5,.9,0.),(config['intro_seconds'],config['loop_seconds'],config['end_seconds']))
        self.assertNotIn('reload_end',result);self.assertNotIn('reload_tactical',result)
        self.assertEqual(original,animations)
        for clip in original:self.assertEqual(original[clip],result[clip])

    def test_empty_source_action_is_not_replaced_by_idle(self):
        source,animations,_=self.source();source['actions'][2]['choices'][0]=[]
        with self.assertRaisesRegex(ValueError,'No complete source branch'):compile_runtime(source,animations,lambda *a:0.,'native.abcdefab')

    def test_owned_rounds_contract_survives_library_compilation_with_magazine_fallback(self):
        source,animations,_=self.source()
        for action,tag,seconds in [('reload_enter','12345678',.5),('reload_continue_empty','23456789',.9)]:
            source['actions'].append(dict(action_hash=fnv(action),names=[action],type=2,links=[[3,0]],
                conditions=[dict(name_hash='DEADBEEF',names=[],less=-1,greater=-1,result=-1)],
                choices=[[dict(clip=tag,weight=1)]]))
            animations['native.'+tag.lower()]=dict(bones={},animation_length=seconds)
        # The unrelated generic magazine aliases remain compatible until the
        # actual owned positive constant is supplied.
        ordinary,_=compile_runtime(source,animations,lambda *a:0.,'native.abcdefab')
        self.assertNotIn('segmented_reload',ordinary)
        source['source_reload_contract']=dict(rounds_per_loop=1,rounds_source=dict(offset=1940))
        resource,result=compile_runtime(source,animations,lambda *a:0.,'native.abcdefab')
        self.assertEqual(source['source_reload_contract'],resource['source_reload_contract'])
        self.assertEqual('12345678',resource['action_evidence']['reload_intro']['candidates'][0]['clip'])
        self.assertEqual('23456789',resource['action_evidence']['reload_loop']['candidates'][0]['clip'])
        self.assertNotIn('reload_empty',result);self.assertNotIn('reload_tactical',result)

    def test_sprint_requires_an_actual_composed_clip(self):
        source,animations,_=self.source()
        with self.assertRaisesRegex(ValueError,'sprint layer'):compile_runtime(source,animations,lambda *a:0.,'native.missing')


if __name__=='__main__':unittest.main()
