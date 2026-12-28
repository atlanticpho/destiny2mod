import unittest
import xml.etree.ElementTree as ET
from bind_native_audio import event_root, alias_sources, apply_timeline, source_timeline_context
from bind_mountaintop_audio import media_branch
from native_audio_runtime import layers,resolve_role,compile_projectile


def node(name, fields):
    result=ET.Element('object',name=name)
    for key,value in fields:ET.SubElement(result,'field',name=key,value=str(value))
    return result


class NativeAudioTests(unittest.TestCase):
    def test_unused_authored_weights_do_not_change_random_playback(self):
        random=node('CAkRanSeqCntr',[('eMode',0),('bIsContinuous',0),('_bIsUsingWeight',0),
            ('weight',30000),('weight',50000),('ulChildID',2),('ulChildID',3)])
        nodes={1:random,2:node('CAkSound',[('sourceID',20)]),3:node('CAkSound',[('sourceID',30)])}
        self.assertEqual([20,30],[r['media'] for r in media_branch(nodes,1,{})])
        random.find('.//field[@name="_bIsUsingWeight"]').set('value','1')
        with self.assertRaisesRegex(ValueError,'Unequal Wwise'):media_branch(nodes,1,{})

    def test_pose_regeneration_restores_only_source_verified_audio(self):
        import tempfile,hashlib
        from pathlib import Path
        from unittest.mock import patch
        from source_motion import write
        from bind_native_audio import restore_player_timeline
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);bank=root/'source/raw/BBBBBBBB.bin';bank.parent.mkdir(parents=True);bank.write_bytes(b'original bank')
            clip=root/'source/raw/AAAAAAAA.bin';clip.write_bytes(b'original clip')
            write(root/'source/sounds.json',[dict(event='12345678',sound='CCCCCCCC')])
            write(root/'converted/sounds.json',{'test.sound':dict(sounds=[])})
            write(root/'converted/player_audio_report.json',dict(weapon='test',motion_owner='player',
                timelines={'AAAAAAAA':{'0.5':dict(effect='destiny2_gunpack:test.sound')}},
                events={'test.sound':dict(sound='CCCCCCCC',bank='BBBBBBBB',bank_sha256=hashlib.sha256(bank.read_bytes()).hexdigest())}))
            doc=dict(animations={'native.aaaaaaaa':dict(animation_length=1,bones={'unchanged':{}})})
            with patch('bind_native_audio.clip_events',return_value=[dict(time=.5,event_hash='12345678')]):
                result=restore_player_timeline(root,'test',doc,{'AAAAAAAA':clip})
                self.assertIn('sound_effects',result['animations']['native.aaaaaaaa'])
                self.assertEqual(doc['animations']['native.aaaaaaaa']['bones'],result['animations']['native.aaaaaaaa']['bones'])
                self.assertNotIn('sound_effects',doc['animations']['native.aaaaaaaa'])
                bank.write_bytes(b'changed bank')
                with self.assertRaisesRegex(ValueError,'Changed source audio bank'):restore_player_timeline(root,'test',doc,{'AAAAAAAA':clip})
            with patch('bind_native_audio.clip_events',return_value=[dict(time=.7,event_hash='12345678')]):
                with self.assertRaisesRegex(ValueError,'no longer matches'):restore_player_timeline(root,'test',doc,{'AAAAAAAA':clip})

    def test_layer_audio_checks_owner_table_node_and_actual_layer_clip(self):
        import tempfile,hashlib
        from pathlib import Path
        from unittest.mock import patch
        from source_motion import write
        from bind_native_audio import motion_clip_paths
        from decode_action_selectors import fnv
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);folder=root/'source/player_layers/raw';folder.mkdir(parents=True)
            table=folder/'AAAAAAAA.bin';table.write_bytes(b'layer table')
            clip=folder/'BBBBBBBB.bin';clip.write_bytes(b'layer clip')
            digest=lambda p:hashlib.sha256(p.read_bytes()).hexdigest()
            reference=dict(component='CCCCCCCC',target='AAAAAAAA');node=dict(clip='BBBBBBBB',offset=123)
            source=dict(tag='BBBBBBBB',source_layer=reference,source_layer_sha256=digest(table),source_node=node,sha256=digest(clip))
            write(root/'converted/source_player_layers_report.json',dict(source=source))
            write(root/'source/player_layers/hash64_links.json',[])
            native=dict(animations={'native.bbbbbbbb':{}})
            nodes=[dict(name_hash=fnv('sprint'),groups=[dict(nodes=[node])])]
            with patch('source_player_layers.owned_layer_reference',return_value=reference),\
                 patch('decode_action_selectors.decode_layer_links',return_value=nodes):
                resolved=motion_clip_paths(root,native,'player',dict(source_sha256={}))
                self.assertEqual(clip,resolved['BBBBBBBB'])
                table.write_bytes(b'changed table')
                with self.assertRaisesRegex(ValueError,'layer table'):motion_clip_paths(root,native,'player',dict(source_sha256={}))
                table.write_bytes(b'layer table');clip.write_bytes(b'changed clip')
                with self.assertRaisesRegex(ValueError,'bytes differ'):motion_clip_paths(root,native,'player',dict(source_sha256={}))

    def test_source_timeline_needs_ownership_not_registered_player_profile(self):
        import tempfile,hashlib
        from pathlib import Path
        from bind_mountaintop_audio import write
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);raw=root/'source/raw/12345678.bin';raw.parent.mkdir(parents=True);raw.write_bytes(b'original')
            own=dict(resources=dict(selector=dict(tag='ABCDEF00')),source_sha256={'12345678':hashlib.sha256(b'original').hexdigest()})
            write(root/'converted/source_motion_discovery.json',own)
            write(root/'converted/native/example_owned_selectors.json',dict(source='ABCDEF00',actions=[]))
            native=dict(animations={'native.12345678':{}})
            self.assertEqual([],source_timeline_context(root,'example',native)['selectors']['actions'])
            raw.write_bytes(b'changed')
            with self.assertRaisesRegex(ValueError,'bytes differ'):source_timeline_context(root,'example',native)

    def test_projectile_roles_keep_transients_and_continuous_flight_distinct(self):
        nodes={1:node('CAkEvent',[('ulActionID',2)]),2:node('CAkActionPlay',[('idExt',3)]),
            3:node('CAkRanSeqCntr',[('eMode',0),('bIsContinuous',1),('ulChildID',4)]),
            4:node('CAkSound',[('sourceID',101)]),
            5:node('CAkEvent',[('ulActionID',6),('ulActionID',7)]),
            6:node('CAkActionPlay',[('idExt',8)]),7:node('CAkActionPlay',[('idExt',3)]),
            8:node('CAkSound',[('sourceID',102)])}
        profile=dict(flight=dict(event='1',bank_sha256='verified'),impact=[dict(event='5',bank_sha256='verified')])
        emitted=[]
        def emit(name,sound,root,selection,mono):
            emitted.append((root,[r['media'] for r in selection],mono));return 'weapon:'+name
        result=compile_projectile('weapon',profile,[dict(sound='linked')],{'linked':'bank'},{'bank':nodes},lambda b:'verified',emit)
        self.assertTrue(result['ready']);self.assertEqual([(3,[101],True),(8,[102],True)],emitted)
        self.assertEqual(1,len(result['impact_sounds']));self.assertEqual(3,result['excluded'][0]['root'])
        with self.assertRaisesRegex(ValueError,'Missing'):
            compile_projectile('weapon',profile,[],{'linked':'bank'},{'bank':nodes},lambda b:'verified',emit)
        with self.assertRaisesRegex(ValueError,'changed'):
            compile_projectile('weapon',profile,[dict(sound='linked')],{'linked':'bank'},{'bank':nodes},lambda b:'changed',emit)

    def test_simultaneous_layers_stay_separate(self):
        layer=node('CAkLayerCntr',[]);children=ET.SubElement(layer,'object',name='Children')
        for child in [2,3]:ET.SubElement(children,'field',name='ulChildID',value=str(child))
        nodes={1:layer,2:node('CAkSound',[('sourceID',101)]),3:node('CAkSound',[('sourceID',102)])}
        self.assertEqual([[101],[102]],[[leaf['media'] for leaf in branch] for _,branch in layers(nodes,1,{})])
        children[0].set('value','1')
        with self.assertRaisesRegex(ValueError,'cycle'):layers(nodes,1,{})

    def test_roles_require_weapon_reference_and_verified_bytes(self):
        nodes={'bank':{1:node('CAkEvent',[('ulActionID',2)]),2:node('CAkActionPlay',[('idExt',3)])}}
        role=dict(event='00000001',bank_sha256='verified');banks={'sound':'bank'}
        with self.assertRaisesRegex(ValueError,'Missing'):resolve_role(role,[],banks,nodes,lambda b:'verified')
        with self.assertRaisesRegex(ValueError,'changed'):resolve_role(role,[dict(sound='sound')],banks,nodes,lambda b:'other')
        self.assertEqual(('sound',[3],[]),resolve_role(role,[dict(sound='sound')],banks,nodes,lambda b:'verified'))

    def test_layered_actions_are_not_flattened_into_random_sounds(self):
        nodes={1:node('CAkEvent',[('ulActionID',2),('ulActionID',3)]),
               2:node('CAkActionPlay',[('idExt',4)]),3:node('CAkActionPlay',[('idExt',5)])}
        with self.assertRaisesRegex(ValueError,'Layered'):event_root(nodes)
        del nodes[1][1]
        self.assertEqual(4,event_root(nodes))

    def test_attached_branch_and_equal_weight_variants(self):
        switch=node('CAkSwitchCntr',[('ulGroupID',10),('ulDefaultSwitch',99)])
        for value,child in [(42,2),(99,3)]:
            package=ET.SubElement(switch,'object',name='CAkSwitchPackage')
            ET.SubElement(package,'field',name='ulSwitchID',value=str(value))
            ET.SubElement(package,'field',name='NodeID',value=str(child))
        nodes={1:switch,2:node('CAkRanSeqCntr',[('eMode',0),('bIsContinuous',0),('weight',50),('weight',50),('ulChildID',4),('ulChildID',5)]),
               3:node('CAkSound',[('sourceID',999)]),4:node('CAkSound',[('sourceID',101)]),5:node('CAkSound',[('sourceID',102)])}
        self.assertEqual([101,102],[r['media'] for r in media_branch(nodes,1,{10:42})])
        nodes[2][3].set('value','25')
        with self.assertRaisesRegex(ValueError,'Unequal'):media_branch(nodes,1,{10:42})

    def test_aliases_follow_source_provenance_without_changing_motion(self):
        aliases=alias_sources(dict(action_evidence={'reload_empty':dict(candidates=[dict(clip='ABCD')]),'run':dict(layer=dict(clip='EF01'))}))
        bones={'barrel':{'rotation':{'0.0':[1,2,3]}}}
        doc={'animations':{'native.abcd':{'bones':bones},'reload_empty':{'bones':bones},'run':{'bones':bones}}}
        timeline={'ABCD':{'0.3':{'effect':'pack:reload'}},'EF01':{}}
        bound=apply_timeline(doc,timeline,aliases)
        self.assertEqual(bound['animations']['native.abcd']['sound_effects'],bound['animations']['reload_empty']['sound_effects'])
        self.assertEqual(doc['animations']['native.abcd']['bones'],bound['animations']['native.abcd']['bones'])
        self.assertNotIn('sound_effects',doc['animations']['native.abcd'])
        with self.assertRaisesRegex(ValueError,'source mapping'):apply_timeline(doc,timeline)


if __name__=='__main__':unittest.main()
