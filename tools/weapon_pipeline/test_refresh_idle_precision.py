import copy
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch
import numpy as np
from refresh_idle_precision import refresh,replace_channel,source_sample,desired_clips
from source_motion import read,write,sha


class RefreshIdlePrecisionTests(unittest.TestCase):
    def fixture(self,base):
        root=base/'run';resources=base/'resources';slug='fixture'
        write(root/'converted/first_person/rig.json',dict(source=[dict(index=0,parent=-1)],bone_names={'0':'root'},source_roles={'camera':0}))
        sample=root/'animation_research/player_decoded/80ABCDEF.npz';sample.parent.mkdir(parents=True)
        np.savez(sample,object_poses=np.zeros((2,1,8)),normalized_times=np.array([0.,1.]))
        values={'position':np.array([[.004]*3,[.006]*3]),'rotation':np.zeros((2,3)),'scale':np.ones((2,3))}
        track={kind:{'0.0':np.round(a[0],2).tolist(),'1.0':np.round(a[1],2).tolist()}for kind,a in values.items()}
        native=dict(bones={'root':track},animation_length=1.)
        original={'animations':{'native.80abcdef':native,'idle':copy.deepcopy(native),'shoot':copy.deepcopy(native),
            'jump':copy.deepcopy(native),'native.unrelated':copy.deepcopy(native)}}
        folders=[resources/'assets/destiny2_gunpack',root/'converted/first_person',root/'resourcepack/assets/destiny2_gunpack']
        for i,folder in enumerate(folders):
            data=copy.deepcopy(original)
            for a in data['animations'].values():
                a['bones']['lefthand']={'position':{'0.0':[i,5,6]}};a['sound_effects']={'0.0':{'effect':'owned'+str(i)}}
            for name in ('fixture.animation.json','fixture_native.animation.json'):write(folder/'animations'/name,data)
            write(folder/'native/fixture_runtime.json',dict(animation_sha256='old',source_progressive={'runtime_enabled':True,'proof':'preserve'},
                action_evidence={a:{'candidates':[{'clip':'80ABCDEF'}]}for a in ('idle','idle_aim','shoot')}))
        return root,resources,folders,sample,values

    def run_refresh(self,root,resources,sample,values,out):
        with patch('refresh_idle_precision.source_sample',return_value=(sample,[],{'route':'fixture'})),patch('refresh_idle_precision.local_channels',return_value=({'root':values},0,None)):
            return refresh(root,'fixture',resources,out,True)

    def test_preserves_each_copy_hands_audio_other_actions_and_admission(self):
        with tempfile.TemporaryDirectory()as temporary:
            base=Path(temporary);root,res,folders,sample,values=self.fixture(base)
            result=self.run_refresh(root,res,sample,values,base/'out');self.assertEqual(result['files'],9);self.assertFalse(result['rejected'])
            for i,folder in enumerate(folders):
                native=folder/'animations/fixture_native.animation.json';a=read(native)['animations']
                for n in ('idle','shoot','native.80abcdef'):self.assertEqual(a[n]['bones']['root']['position']['0.0'],[.004]*3)
                for n in ('jump','native.unrelated'):self.assertEqual(a[n]['bones']['root']['position']['0.0'],[0]*3)
                self.assertEqual(a['idle']['bones']['lefthand']['position']['0.0'],[i,5,6]);self.assertEqual(a['idle']['sound_effects']['0.0']['effect'],'owned'+str(i))
                p=read(folder/'native/fixture_runtime.json');self.assertEqual(p['animation_sha256'],sha(native.read_bytes()));self.assertEqual(p['source_progressive'],{'runtime_enabled':True,'proof':'preserve'})

    def test_edited_copy_is_rejected_without_blocking_other_owned_copies(self):
        with tempfile.TemporaryDirectory()as temporary:
            base=Path(temporary);root,res,folders,sample,values=self.fixture(base)
            bad=folders[-1]/'animations/fixture_native.animation.json';d=read(bad);d['animations']['native.80abcdef']['bones']['root']['position']['1.0']=[9]*3;write(bad,d)
            original=bad.read_bytes();r=self.run_refresh(root,res,sample,values,base/'out')
            self.assertEqual(bad.read_bytes(),original);self.assertEqual(len(r['rejected']),1)
            self.assertEqual(read(folders[0]/'animations/fixture_native.animation.json')['animations']['idle']['bones']['root']['position']['0.0'],[.004]*3)

    def test_same_count_but_wrong_source_time_grid_is_rejected(self):
        with self.assertRaisesRegex(ValueError,'timeline'):
            replace_channel({'0.0':[0]*3,'1.0':[.01]*3},np.array([[.004]*3,[.006]*3]),[0,.5],1.)

    def test_same_grid_but_different_mapping_is_rejected(self):
        with self.assertRaisesRegex(ValueError,'mapping'):
            replace_channel({'0.0':[0]*3,'1.0':[9]*3},np.array([[.004]*3,[.006]*3]),[0,1],1.)

    def test_ads_source_route_uses_its_recorded_identity_flag_and_hashes(self):
        with tempfile.TemporaryDirectory()as temporary:
            root=Path(temporary);tag='80ABCDEF';research=root/'animation_research'
            raw=root/'source/player_motion/raw';raw.mkdir(parents=True)
            for name in (tag,'80AAAAAA','80BBBBBB'):(raw/(name+'.bin')).write_bytes(name.encode())
            original=research/'ads_fire_decoded'/(tag+'.npz');original.parent.mkdir(parents=True);np.savez(original,object_poses=np.zeros((2,1,8)))
            mapped=research/'ads_fire_runtime_decoded'/(tag+'.npz');mapped.parent.mkdir(parents=True);np.savez(mapped,object_poses=np.ones((2,1,8)))
            provenance=dict(source_sha256=sha((raw/(tag+'.bin')).read_bytes()),rig_provenance=dict(rig='80AAAAAA',skeleton='80BBBBBB',rig_sha256=sha((raw/'80AAAAAA.bin').read_bytes()),skeleton_sha256=sha((raw/'80BBBBBB.bin').read_bytes())))
            row=dict(tag=tag,samples_sha256=sha(original.read_bytes()),provenance=provenance)
            write(original.parent/'report.json',dict(clips=[row],skeleton=[]))
            route=dict(tag=tag,source_samples_sha256=row['samples_sha256'],source_provenance=provenance,identity=False,runtime_samples_sha256=sha(mapped.read_bytes()))
            write(mapped.parent/'report.json',dict(clips=[route]));self.assertEqual(source_sample(root,'fixture',tag)[0],mapped)
            route['identity']=True;write(mapped.parent/'report.json',dict(clips=[route]));self.assertEqual(source_sample(root,'fixture',tag)[0],original)
            route['source_samples_sha256']='wrong';write(mapped.parent/'report.json',dict(clips=[route]))
            with self.assertRaisesRegex(ValueError,'recorded original samples'):source_sample(root,'fixture',tag)

    def test_alias_collision_does_not_choose_arbitrary_precise_source(self):
        with tempfile.TemporaryDirectory()as temporary:
            base=Path(temporary);root,res,folders,sample,values=self.fixture(base)
            for folder in folders:
                for p in (folder/'animations').glob('*.json'):
                    d=read(p);d['animations']['native.80abcdff']=copy.deepcopy(d['animations']['native.80abcdef']);write(p,d)
                p=folder/'native/fixture_runtime.json';d=read(p);d['action_evidence']['idle']['candidates'].append({'clip':'80ABCDFF'});write(p,d)
            other=copy.deepcopy(values);other['position']=np.array([[.003]*3,[.007]*3])
            with patch('refresh_idle_precision.source_sample',return_value=(sample,[],{'route':'fixture'})),patch('refresh_idle_precision.local_channels',side_effect=[({'root':values},0,None),({'root':other},0,None)]):
                r=refresh(root,'fixture',res,base/'out',True)
            self.assertTrue(any(x['stage']=='alias'for x in r['rejected']))
            a=read(folders[0]/'animations/fixture_native.animation.json')['animations']
            self.assertEqual(a['idle']['bones']['root']['position']['0.0'],[0]*3)
            self.assertEqual(a['native.80abcdef']['bones']['root']['position']['0.0'],[.004]*3)
            self.assertEqual(a['native.80abcdff']['bones']['root']['position']['0.0'],[.003]*3)

    def test_explicit_actions_exclude_default_ads_dispatch(self):
        runtime=dict(action_evidence={'draw':{'candidates':[{'clip':'80ABCDEF'}]},'idle':{'candidates':[{'clip':'80AAAAAA'}]}},
            mc_ads_fire_clips={'fire':'native.80bbbbbb'},source_ads_fire_dispatch={'clips':[{'tag':'80CCCCCC'}]})
        self.assertEqual(desired_clips(runtime,('draw',)),{'native.80abcdef':{'draw'}})
        self.assertNotIn('native.80abcdef',desired_clips(runtime))
        self.assertIn('native.80bbbbbb',desired_clips(runtime))

    def test_run_uses_existing_sprint_override_only_when_requested(self):
        runtime={'motion_overrides':{'sprint_loop':'native.80abcdef'}}
        self.assertEqual(desired_clips(runtime,('run',)),{'native.80abcdef':{'run'}})
        self.assertEqual(desired_clips(runtime),{})
        with self.assertRaisesRegex(ValueError,'owned native'):
            desired_clips({'motion_overrides':{'sprint_loop':'invented_loop'}},('run',))

    def test_multiple_requested_action_aliases_do_not_collapse_to_last_clip_role(self):
        with tempfile.TemporaryDirectory()as temporary:
            base=Path(temporary);root,res,folders,sample,values=self.fixture(base)
            write(folders[0]/'display/guns/fixture_display.json',{'animation':'destiny2_gunpack:fixture'})
            path=folders[0]/'native/fixture_runtime.json';data=read(path)
            data['action_evidence']['draw']={'candidates':[{'clip':'80ABCDEF'}]}
            data['motion_overrides']={'sprint_loop':'native.80abcdff'};write(path,data)
            path=folders[0]/'animations/fixture.animation.json';data=read(path)
            for alias in ('draw','run','native.80abcdff'):
                data['animations'][alias]=copy.deepcopy(data['animations']['native.80abcdef'])
            write(path,data)
            with patch('refresh_idle_precision.source_sample',return_value=(sample,[],{'route':'fixture'})),patch('refresh_idle_precision.local_channels',return_value=({'root':values},0,None)):
                result=refresh(root,'fixture',res,base/'out',True,('draw','run'),True)
            self.assertEqual(result['requested_actions'],['draw','run'])
            data=read(path)['animations']
            for alias in ('draw','run'):
                self.assertEqual(data[alias]['bones']['root']['position']['0.0'],[.004]*3)
            self.assertEqual(data['idle']['bones']['root']['position']['0.0'],[0]*3)

    def test_loaded_only_restores_selected_action_without_modifying_review_copies(self):
        with tempfile.TemporaryDirectory()as temporary:
            base=Path(temporary);root,res,folders,sample,values=self.fixture(base)
            for folder in folders:
                for path in (folder/'animations').glob('*.json'):
                    data=read(path);data['animations']['draw']=copy.deepcopy(data['animations']['native.80abcdef']);write(path,data)
                path=folder/'native/fixture_runtime.json';data=read(path)
                data['action_evidence']['draw']={'candidates':[{'clip':'80ABCDEF'}]};write(path,data)
            write(folders[0]/'display/guns/fixture_display.json',{'animation':'destiny2_gunpack:fixture'})
            protected_paths=[p for f in folders for p in f.rglob('*.json')if p!=folders[0]/'animations/fixture.animation.json']
            hashes={str(p):sha(p.read_bytes())for p in protected_paths}
            with patch('refresh_idle_precision.source_sample',return_value=(sample,[],{'route':'fixture'})),patch('refresh_idle_precision.local_channels',return_value=({'root':values},0,None)):
                result=refresh(root,'fixture',res,base/'out',True,('draw',),True)
            self.assertEqual(result['files'],1);self.assertTrue(result['loaded_only']);self.assertEqual(result['requested_actions'],['draw'])
            data=read(folders[0]/'animations/fixture.animation.json')['animations']
            self.assertEqual(data['draw']['bones']['root']['position']['0.0'],[.004]*3)
            self.assertEqual(data['idle']['bones']['root']['position']['0.0'],[0]*3)
            self.assertEqual(hashes,{str(p):sha(p.read_bytes())for p in protected_paths})

    def test_loaded_only_follows_display_resource_instead_of_assuming_slug(self):
        with tempfile.TemporaryDirectory()as temporary:
            base=Path(temporary);root,res,folders,sample,values=self.fixture(base)
            destination=res/'assets/shared_weapon/animations/nested/custom.animation.json'
            write(destination,read(folders[0]/'animations/fixture.animation.json'))
            write(folders[0]/'display/guns/fixture_display.json',{'animation':'shared_weapon:nested/custom'})
            old_hash=sha((folders[0]/'animations/fixture.animation.json').read_bytes())
            with patch('refresh_idle_precision.source_sample',return_value=(sample,[],{'route':'fixture'})),patch('refresh_idle_precision.local_channels',return_value=({'root':values},0,None)):
                result=refresh(root,'fixture',res,base/'out',True,loaded_only=True)
            self.assertEqual(Path(result['actual_loaded_animation']),destination.resolve())
            self.assertEqual(old_hash,sha((folders[0]/'animations/fixture.animation.json').read_bytes()))
            self.assertEqual(read(destination)['animations']['idle']['bones']['root']['position']['0.0'],[.004]*3)

    def test_optional_action_recovers_equivalent_channels_preserving_edited_channel(self):
        with tempfile.TemporaryDirectory()as temporary:
            base=Path(temporary);root,res,folders,sample,values=self.fixture(base)
            write(folders[0]/'display/guns/fixture_display.json',{'animation':'destiny2_gunpack:fixture'})
            path=folders[0]/'native/fixture_runtime.json';data=read(path)
            data['action_evidence']['jump']={'candidates':[{'clip':'80ABCDEF'}]};write(path,data)
            path=folders[0]/'animations/fixture.animation.json';data=read(path)
            data['animations']['native.80abcdef']['bones']['root']['rotation']['1.0']=[9]*3
            data['animations']['jump']=copy.deepcopy(data['animations']['native.80abcdef']);write(path,data)
            with patch('refresh_idle_precision.source_sample',return_value=(sample,[],{'route':'fixture'})),patch('refresh_idle_precision.local_channels',return_value=({'root':values},0,None)):
                result=refresh(root,'fixture',res,base/'out',True,('jump',),True)
            self.assertEqual(len(result['rejected']),1)
            restored=read(path)['animations']['jump']['bones']['root']
            self.assertEqual(restored['rotation']['1.0'],[9]*3)
            self.assertEqual(restored['position']['0.0'],[.004]*3)

if __name__=='__main__':unittest.main()
