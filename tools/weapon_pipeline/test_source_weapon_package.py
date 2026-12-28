import struct
import unittest
import xml.etree.ElementTree as ET
import numpy as np
from source_mounts import decode, mounts_from_source,merge_owned_sockets
from source_weapon_package import gameplay
from source_weapon_audio import classify, PERSPECTIVE, ENVIRONMENT
from native_audio_runtime import layers
from decode_action_selectors import fnv
from source_surface_routes import zero_output_alpha, build as route_surfaces


def node(name, **fields):
    n=ET.Element('object',name=name)
    for key,value in fields.items():ET.SubElement(n,'field',name=key,value=str(value))
    return n


class SourceMountTests(unittest.TestCase):
    def test_fixed_display_keeps_up_vertical_and_places_barrel_sideways(self):
        from scipy.spatial.transform import Rotation
        geo={'minecraft:geometry':[dict(bones=[dict(name='root',poly_mesh=dict(positions=[[-1,-3,-10],[1,2,4]]))])]}
        row=dict(name='primary_trigger',name_hash=fnv('primary_trigger'),parent_index=0,object_matrix=np.eye(4))
        mounts,_=mounts_from_source(geo,dict(units_per_metre=38,bone_names={'0':'root'}),dict(rows=[row]),False)
        frame=Rotation.from_euler('xyz',mounts['fixed']['rotation'],degrees=True).inv()
        np.testing.assert_allclose(frame.apply([0,1,0]),[0,1,0],atol=1e-7)
        self.assertAlmostEqual(abs(frame.apply([0,0,-1])[0]),1)
        np.testing.assert_allclose(mounts['fixed']['pivot'],[0,-.5,-3])

    def test_multiple_brake_ports_keep_separate_parented_transforms(self):
        base=dict(name='primary_trigger',name_hash=fnv('primary_trigger'),parent_hash='root',parent_index=0,object_matrix=np.eye(4).tolist())
        ports=[]
        for sign in (-1,1):
            m=np.eye(4);m[:2,:2]=[[0,-sign],[sign,0]];m[0,3]=.75
            ports.append(dict(base,name=None,name_hash=fnv('fx_muzzle_brake'),object_matrix=m.tolist()))
        geo={'minecraft:geometry':[dict(bones=[dict(name='root',poly_mesh=dict(positions=[[0,0,0],[1,1,1]]))])]}
        mounts,_=mounts_from_source(geo,dict(units_per_metre=38,bone_names={'0':'root'}),dict(rows=[base,*ports]),False)
        a,b=mounts['source_brake_0'],mounts['source_brake_1']
        self.assertEqual(a['parent'],'root');self.assertEqual(b['parent'],'root')
        self.assertEqual(a['pivot'],b['pivot']);self.assertNotEqual(a['rotation'],b['rotation'])
        merged=merge_owned_sockets(dict(rows=[base,*ports]),[])
        self.assertEqual(len(merged['rows']),3)
    def test_selected_entity_socket_overrides_archetype_without_mesh_heuristic(self):
        identity=np.eye(4);native=identity.copy();native[0,3]=.7701642513
        default=dict(name='primary_trigger',name_hash=fnv('primary_trigger'),parent_hash='root',object_matrix=identity.tolist())
        row=dict(default,object_matrix=native.tolist())
        base=dict(component='pattern',rows=[default,dict(default,name='iron_sight',name_hash=fnv('iron_sight'))])
        entity=dict(entity='selected',component='socket_component',rows=[row])
        merged=merge_owned_sockets(base,[entity])
        self.assertAlmostEqual(merged['rows'][0]['object_matrix'][0][3],.7701642513)
        self.assertEqual(merged['rows'][0]['owner_entity'],'selected')
        self.assertEqual(merged['rows'][1]['name'],'iron_sight')
        self.assertEqual(base['rows'][0]['object_matrix'][0][3],0)
        conflict=dict(entity,entity='another',rows=[dict(row,object_matrix=identity.tolist())])
        with self.assertRaisesRegex(ValueError,'Conflicting'):merge_owned_sockets(base,[entity,conflict])
    def source(self,parent=1):
        data=bytearray(512);struct.pack_into('<Q',data,0,len(data));struct.pack_into('<q',data,24,40)
        struct.pack_into('<I',data,60,0x8080819d);struct.pack_into('<I',data,248,1)
        struct.pack_into('<q',data,256,48)
        struct.pack_into('<8f2i2I',data,320,0,0,0,1,1,0,0,1,0,parent,int(fnv('primary_trigger'),16),0)
        return data

    def test_socket_parent_rotation_and_translation_are_applied(self):
        q=2**-.5
        bones=[dict(hash='root',rotation=[0,0,0,1],position=[0,0,0],scale=1),
               dict(hash='part',rotation=[0,0,q,q],position=[2,3,4],scale=1)]
        rows=decode(self.source(),bones)
        np.testing.assert_allclose(np.array(rows[0]['object_matrix'])[:3,3],[2,4,4],atol=1e-6)
        self.assertEqual(rows[0]['parent_hash'],'part')
        rig=dict(units_per_metre=38,bone_names={'1':'part'})
        geo={'minecraft:geometry':[dict(bones=[dict(name='part',poly_mesh=dict(positions=[[0,0,0],[1,1,1]]))])]}
        mounts,_=mounts_from_source(geo,rig,dict(rows=rows),False)
        np.testing.assert_allclose(mounts['muzzle_pos']['pivot'],[152,152,-76],atol=1e-5)
        self.assertEqual(mounts['muzzle_pos']['parent'],'part')
        with self.assertRaisesRegex(ValueError,'iron_sight'):mounts_from_source(geo,rig,dict(rows=rows))

    def test_invalid_parent_space_and_transform_fail(self):
        bones=[dict(hash='root',rotation=[0,0,0,1],position=[0,0,0],scale=1)]
        with self.assertRaisesRegex(ValueError,'space/parent'):decode(self.source(),bones)
        data=self.source(0);struct.pack_into('<i',data,352,1)
        with self.assertRaisesRegex(ValueError,'space/parent'):decode(data,bones)
        data=self.source(0);struct.pack_into('<f',data,320,float('nan'))
        with self.assertRaisesRegex(ValueError,'transform'):decode(data,bones)


class SourceAudioTests(unittest.TestCase):
    def test_owned_cross_bank_stop_does_not_erase_shot_voice(self):
        from source_weapon_audio import action_graph, event_actions
        event=node('CAkEvent')
        for i in (2,3,4):ET.SubElement(event,'field',name='ulActionID',value=str(i))
        ns={2:node('CAkActionStop',idExt=99),3:node('CAkActionStop',idExt=10),
            4:node('CAkActionPlay',idExt=10),10:node('CAkSwitchCntr',ulGroupID=PERSPECTIVE)}
        with self.assertRaisesRegex(ValueError,'Unmatched'):action_graph(ns,event,{'shot':ns})
        result=action_graph(ns,event,{'shot':ns,'shared':{99:node('CAkSwitchCntr')}})
        self.assertEqual([10],result['play'])
        self.assertEqual([99,10],result['stop'])
        self.assertEqual(['shared'],result['cross_stops'][0]['banks'])
        self.assertIn('not executed',result['cross_stops'][0]['runtime_status'])
        # Reload callers still require an executable simple event topology.
        with self.assertRaisesRegex(ValueError,'Unmatched'):event_actions(ns,event)
        with self.assertRaisesRegex(ValueError,'Unmatched'):
            action_graph(ns,event,{'shared':{99:node('CAkEvent')}})

    def test_absent_environment_requires_a_complete_audible_owned_tree(self):
        from source_weapon_audio import VIEWS
        shot=node('CAkEvent');ET.SubElement(shot,'field',name='ulActionID',value='2');ET.SubElement(shot,'field',name='ulActionID',value='3')
        switch=node('CAkSwitchCntr',ulGroupID=PERSPECTIVE)
        for view,child in zip(VIEWS.values(),(11,12)):
            p=node('CAkSwitchPackage',ulSwitchID=view);ET.SubElement(p,'field',name='NodeID',value=str(child));switch.append(p)
        ns={1:shot,2:node('CAkActionPlay',idExt=10),3:node('CAkActionStop',idExt=10),10:switch,
            11:node('CAkSound',sourceID=100),12:node('CAkSound',sourceID=101)}
        dry=node('CAkEvent');ET.SubElement(dry,'field',name='ulActionID',value='2')
        dn={int(fnv('pw_empty'),16):dry,2:node('CAkActionPlay',idExt=3),3:node('CAkSound',sourceID=102)}
        seq={'shot':[dict(sound='a',immediate_root=True)],'dry':[dict(sound='b',immediate_root=True)]}
        args=(seq,{'a':'shot','b':'dry'},{'shot':ns,'dry':dn})
        result=classify(*args)
        self.assertEqual([],result['environment_layers'])
        self.assertIsNone(result['environment'])
        self.assertEqual(3,len(result['no_separate_environment']['nodes']))
        # Another perfectly plausible event in the same bank is not owned by
        # this sound descriptor. It must not make direct export ambiguous.
        ns[77]=shot
        with self.assertRaisesRegex(ValueError,'unique'):classify(*args)
        bindings={'a':dict(references=[dict(event='00000001')]),
                  'b':dict(references=[dict(event=fnv('pw_empty'))])}
        selected=classify(*args,sound_bindings=bindings)
        self.assertEqual('00000001',selected['shot']['event'])
        ns.pop(77)
        ns.pop(12)
        with self.assertRaisesRegex(ValueError,'external shot tree'):classify(*args)
        ns[12]=node('CAkSwitchCntr',ulGroupID=ENVIRONMENT)
        with self.assertRaisesRegex(ValueError,'Unresolved environment'):classify(*args)

    def test_continuous_shot_requires_its_own_matching_end_event(self):
        def event(*ids):
            result=node('CAkEvent')
            for ident in ids:ET.SubElement(result,'field',name='ulActionID',value=str(ident))
            return result
        ns={1:event(2,3),2:node('CAkActionPlay',idExt=10),
            3:node('CAkActionSetAkProp',idExt=10,ulActionType=2563),
            4:event(5,6),5:node('CAkActionBreak',idExt=10),6:node('CAkActionPlay',idExt=11),
            10:node('CAkSwitchCntr',ulGroupID=PERSPECTIVE),11:node('CAkSwitchCntr',ulGroupID=ENVIRONMENT),
            20:event(21),21:node('CAkActionPlay',idExt=999)}
        dry={int(fnv('pw_empty'),16):event(2),2:node('CAkActionPlay',idExt=3),3:node('CAkSound')}
        seq={'owned':[dict(sound='shot',immediate_root=True)],'dry':[dict(sound='dry',immediate_root=True)]}
        args=(seq,{'shot':'a','dry':'b'},{'a':ns,'b':dry})
        roles=classify(*args)
        self.assertTrue(roles['shot']['mc_per_shot_grain'])
        self.assertEqual([10],roles['shot']['play'])
        self.assertEqual([11],roles['environment']['play'])
        self.assertEqual(10,roles['shot']['properties'][0]['target'])
        # An unrelated Break or missing paired lifecycle must never identify a
        # sustained voice merely because a perspective switch exists.
        ns[5]=node('CAkActionBreak',idExt=12)
        with self.assertRaisesRegex(ValueError,'shot/dry'):classify(*args)

    def test_embedded_environment_and_parallel_shot_voice_are_preserved(self):
        event=node('CAkEvent')
        for i in (2,3,4,5):ET.SubElement(event,'field',name='ulActionID',value=str(i))
        ns={1:event,2:node('CAkActionPlay',idExt=10),3:node('CAkActionStop',idExt=10),
            4:node('CAkActionPlay',idExt=11),5:node('CAkActionPlay',idExt=12),
            10:node('CAkSwitchCntr',ulGroupID=PERSPECTIVE),11:node('CAkSwitchCntr',ulGroupID=ENVIRONMENT),12:node('CAkSound')}
        dry_event=node('CAkEvent');ET.SubElement(dry_event,'field',name='ulActionID',value='2')
        dry={99:dry_event,2:node('CAkActionPlay',idExt=3),3:node('CAkSwitchCntr',ulGroupID=PERSPECTIVE)}
        seq={'shot':[dict(sound='s',immediate_root=True)],'dry':[dict(sound='d',immediate_root=True)]}
        args=(seq,{'s':'s','d':'d'},{'s':ns,'d':dry})
        with self.assertRaisesRegex(ValueError,'shot/dry'):classify(*args)
        roles=classify(*args,event_names={'00000063':['ar_empty']})
        self.assertEqual([10,12],roles['shot']['play']);self.assertEqual([11],roles['environment']['play'])
        self.assertTrue(roles['environment']['embedded_in_shot'])
        extra=node('CAkEvent');ET.SubElement(extra,'field',name='ulActionID',value='7')
        ns.update({6:extra,7:node('CAkActionPlay',idExt=13),13:node('CAkSwitchCntr',ulGroupID=ENVIRONMENT)})
        layered=classify(*args,event_names={'00000063':['ar_empty']})
        self.assertEqual([[11],[13]],[t['play'] for t in layered['environment_layers']])
        with self.assertRaisesRegex(ValueError,'shot/dry'):classify(*args,event_names={'00000063':['ar_reload_empty']})

    def test_only_explicit_empty_switch_is_silence(self):
        switch=node('CAkSwitchCntr',ulGroupID=2);switch.append(node('CAkSwitchPackage',ulSwitchID=3))
        self.assertEqual([],layers({1:switch},1,{2:3},allow_silence=True))
        with self.assertRaises(ValueError):layers({1:switch},1,{2:4},allow_silence=True)
        with self.assertRaises(ValueError):layers({1:switch},1,{2:3})
        with self.assertRaises(ValueError):layers({1:node('CAkLayerCntr')},1,{},allow_silence=True)

    def test_roles_follow_owned_topology_and_reject_ambiguity(self):
        def event(*ids):
            n=node('CAkEvent')
            for i in ids:ET.SubElement(n,'field',name='ulActionID',value=str(i))
            return n
        ns={1:event(2,3),2:node('CAkActionPlay',idExt=4),3:node('CAkActionStop',idExt=4),
            4:node('CAkSwitchCntr',ulGroupID=PERSPECTIVE),5:event(6),6:node('CAkActionPlay',idExt=7),
            7:node('CAkSwitchCntr',ulGroupID=ENVIRONMENT)}
        dry={int(fnv('pw_empty'),16):event(2),2:node('CAkActionPlay',idExt=4),4:node('CAkSound')}
        seq={'component':[dict(sound='shot',immediate_root=True)],'dry':[dict(sound='dry',immediate_root=True)]}
        roles=classify(seq,{'shot':'a','dry':'b'},{'a':ns,'b':dry})
        self.assertEqual('component',roles['shot']['component'])
        seq['duplicate']=[dict(sound='shot',immediate_root=True)]
        with self.assertRaisesRegex(ValueError,'unique'):classify(seq,{'shot':'a','dry':'b'},{'a':ns,'b':dry})
        seq.pop('duplicate');seq['component'][0]['immediate_root']=False
        with self.assertRaisesRegex(ValueError,'unique'):classify(seq,{'shot':'a','dry':'b'},{'a':ns,'b':dry})


class PrimaryGameplayTests(unittest.TestCase):
    def test_trace_is_continuous_hitscan_and_not_admitted_as_projectile(self):
        from weapon_capabilities import direct_route,source_projectile
        item=dict(type=25,ammo=2,element=2,hash=123,bucket_hash=456,
            stats=[dict(hash=4284893193,value=1000),dict(hash=3871231066,value=194)])
        animations={n:dict(animation_length=.5) for n in
            ('shoot','draw','put_away','run_enter','reload_empty','reload_tactical')}
        kind,data=gameplay(item,animations,{})
        self.assertEqual('source_trace',direct_route(item));self.assertFalse(source_projectile(item))
        self.assertEqual(('trace_rifle','hitscan',['auto']),(kind,data['bullet_type'],data['fire_mode']))
        self.assertEqual(1000,data['rpm']);self.assertEqual(194,data['ammo_amount'])

    def test_bow_draw_duration_is_not_charge_stat_and_uses_owned_nock(self):
        from weapon_capabilities import direct_route
        item=dict(type=31,ammo=1,element=2,hash=123,bucket_hash=456,
            stats=[dict(hash=2961396640,value=50),dict(hash=447667954,value=700)])
        animations={n:dict(animation_length=.4) for n in
            ('shoot','draw','put_away','run_enter','reload_empty','reload_tactical')}
        kind,data=gameplay(item,animations,{})
        self.assertEqual(('bow','source_bow'),(kind,direct_route(item)))
        self.assertEqual(700,data['charge_trigger']['duration_ms'])
        self.assertTrue(data['charge_trigger']['fire_on_release']);self.assertFalse(data['charge_trigger']['repeat'])
        self.assertEqual(.4,data['source_bow']['nock_time_seconds'])
        item['stats']=item['stats'][:1]
        with self.assertRaisesRegex(ValueError,'Draw Time'):gameplay(item,animations,{})

    def test_machine_gun_retains_heavy_ammo_and_owned_api_cadence(self):
        from weapon_capabilities import direct_route
        item=dict(type=8,ammo=3,element=4,hash=123,bucket_hash=456,
            stats=[dict(hash=4284893193,value=450),dict(hash=3871231066,value=59)])
        animations={n:dict(animation_length=.5) for n in
            ('shoot','draw','put_away','run_enter','reload_empty','reload_tactical')}
        kind,data=gameplay(item,animations,{})
        self.assertEqual('machine_gun',kind)
        self.assertEqual('source_special',direct_route(item))
        self.assertEqual('machine_gun',data['ammo_profile'])
        self.assertEqual('destiny2_gunpack:heavy_ammo',data['ammo'])
        self.assertEqual(['auto'],data['fire_mode'])
        self.assertEqual(450,data['rpm'])
        self.assertEqual(59,data['ammo_amount'])
        self.assertEqual(1,data['bullet']['bullet_amount'])
        for wrong_ammo in (1,2):
            self.assertIsNone(direct_route(dict(item,ammo=wrong_ammo)))
            with self.assertRaisesRegex(ValueError,'Unsupported MC projectile'):
                gameplay(dict(item,ammo=wrong_ammo),animations,{})

    def test_fusion_requires_owned_timing_and_keeps_one_ammo_per_volley(self):
        from weapon_capabilities import direct_route
        item=dict(type=11,ammo=2,element=3,hash=123,bucket_hash=456,
            stats=[dict(hash=2961396640,value=967),dict(hash=3871231066,value=5)])
        animations={n:dict(animation_length=.5) for n in
            ('shoot','draw','put_away','run_enter','reload_empty','reload_tactical')}
        charge=dict(inventory_hash=123,native_cycle_rate_per_second=1.25,
            candidate_profile=dict(schema=1,duration_ms=967,repeat=False),
            candidate_volley_profile=dict(schema=1,projectile_count=5,interval_ms=1000/30))
        kind,data=gameplay(item,animations,{},charge=charge)
        self.assertEqual('fusion_rifle',kind)
        self.assertEqual('source_special',direct_route(item))
        self.assertEqual(75,data['rpm'])
        self.assertEqual(charge['candidate_profile'],data['charge_trigger'])
        self.assertEqual(charge['candidate_volley_profile'],data['timed_volley'])
        self.assertEqual(1,data['bullet']['bullet_amount'])
        self.assertEqual('destiny2_gunpack:special_ammo',data['ammo'])
        for invalid in (None,dict(charge,inventory_hash=124),dict(charge,candidate_volley_profile=None)):
            with self.assertRaisesRegex(ValueError,'own decoded'):gameplay(item,animations,{},charge=invalid)

    def test_rocket_uses_heavy_ammo_and_straight_explosive_entity(self):
        from weapon_capabilities import direct_route
        item=dict(type=10,ammo=3,element=2,hash=123,bucket_hash=456,
            stats=[dict(hash=4284893193,value=15),dict(hash=3871231066,value=1)])
        animations={n:dict(animation_length=.5) for n in
            ('shoot','draw','put_away','run_enter','reload_empty','reload_tactical')}
        muzzle=dict(hip=[.2,-.2,-1],ads=[0,0,-1])
        kind,data=gameplay(item,animations,muzzle)
        self.assertEqual('rocket_launcher',kind)
        self.assertEqual('source_special',direct_route(item))
        self.assertIsNone(direct_route(dict(item,ammo=1)))
        self.assertEqual('destiny2_gunpack:heavy_ammo',data['ammo'])
        self.assertEqual(0,data['grenade']['gravity'])
        self.assertEqual(1,data['grenade']['drag'])
        self.assertFalse(data['grenade']['remote_release'])
        self.assertEqual(muzzle['ads'],data['grenade']['muzzle_ads'])
        self.assertTrue(data['bullet']['explosion']['explode'])
        self.assertFalse(data['projectile_adapter']['native_physics_recovered'])

    def test_segmented_timeline_is_not_flattened_into_magazine_actions(self):
        item=dict(type=12,ammo=2,element=1,hash=123,bucket_hash=456,
            stats=[dict(hash=4284893193,value=72),dict(hash=3871231066,value=5)])
        animations={n:dict(animation_length=t) for n,t in [('shoot',.3),('draw',.5),('put_away',.6),('run_enter',.2)]}
        timeline=dict(intro_seconds=.5,loop_seconds=.9,end_seconds=.2,rounds_per_loop=2,rounds_source=dict(inventory_hash=123))
        _,data=gameplay(item,animations,{},timeline)
        self.assertEqual(timeline,data['segmented_reload'])
        self.assertAlmostEqual(3.4,data['reload']['feed']['empty'])
        with self.assertRaisesRegex(ValueError,'owned native'):
            gameplay(item,animations,{},dict(timeline,rounds_source=dict(inventory_hash=124)))
        with self.assertRaisesRegex(ValueError,'own native projectile distribution'):
            gameplay(dict(item,type=7),animations,{},timeline)
        kind,shotgun=gameplay(dict(item,type=7),animations,{},timeline,
            dict(inventory_hash=123,angles_radians=[.02,.02],projectile_count=12))
        self.assertEqual('shotgun',kind)
        self.assertEqual(12,shotgun['bullet']['bullet_amount'])
        self.assertEqual(timeline,shotgun['segmented_reload'])

    def test_distortion_stage_never_becomes_an_opaque_color_ring(self):
        from tempfile import TemporaryDirectory
        from pathlib import Path
        from PIL import Image
        from source_motion import write
        with TemporaryDirectory() as tmp:
            root=Path(tmp);base=root/'converted/textures/gun/uv';base.mkdir(parents=True)
            target=root/'converted/first_person/textures/gun/uv';target.mkdir(parents=True)
            Image.new('RGBA',(4,4),(128,128,255,255)).save(base/'gun.png')
            write(root/'converted/material_plan.json',dict(charts=[dict(entity='glass',rect=[1,1,2,2],part=dict(index=0,material='refraction',render_stage='Distortion'))]))
            result=route_surfaces(root,'gun')
            self.assertEqual(result['routes'][0]['source_stage'],'Distortion')
            with Image.open(target/'gun.png') as im:
                self.assertEqual(im.getpixel((1,1)),(0,0,0,0))
                self.assertEqual(im.getpixel((0,0)),(128,128,255,255))

    def test_forward_data_plates_do_not_occlude_and_original_atlas_survives(self):
        from tempfile import TemporaryDirectory
        from pathlib import Path
        from PIL import Image
        from source_motion import write
        with TemporaryDirectory() as tmp:
            root=Path(tmp);base=root/'converted/textures/gun/uv';base.mkdir(parents=True)
            target=root/'converted/first_person/textures/gun/uv';target.mkdir(parents=True)
            Image.new('RGBA',(4,4),(20,30,255,255)).save(base/'gun.png');original=(base/'gun.png').read_bytes()
            write(root/'converted/material_plan.json',dict(charts=[dict(entity='mesh',rect=[1,1,2,2],part=dict(index=0,material='mat',render_stage='Transparents'))]))
            write(root/'source/materials/materials.json',[dict(material='mat')])
            (root/'source/materials/mat_Pixel.hlsl').write_text('void main(){o0.w = cb0[1].x;}')
            report=route_surfaces(root,'gun')
            self.assertTrue(report['routes'][0]['omitted_source_effect'])
            self.assertFalse(report['source_forward_rgb_recovered'])
            with Image.open(target/'gun.png') as im:
                self.assertEqual((0,0,0,0),im.getpixel((1,1)));self.assertEqual((20,30,255,255),im.getpixel((0,0)))
            self.assertEqual(original,(base/'gun.png').read_bytes())

    def test_forward_pass_zero_alpha_is_not_inferred_from_rgb(self):
        self.assertTrue(zero_output_alpha('void main(){o0.xyz = r0.xyz; o0.w = 0; return;}'))
        self.assertFalse(zero_output_alpha('void main(){o0.w = cb0[3].x;}'))
        self.assertFalse(zero_output_alpha('void main(){o0.w = 0; o0.w = v0.x;}'))
        self.assertFalse(zero_output_alpha('void main(){/* o0.w = 0; */ o0.w = 1;}'))
        self.assertFalse(zero_output_alpha('void main(){if(v0.x) o0.w = 0; return;}'))
        self.assertFalse(zero_output_alpha('void main(){if(v0.x){o0.w = 0;}return;}'))
    def test_api_rate_capacity_and_source_action_timing(self):
        item=dict(type=14,ammo=1,element=1,hash=123,bucket_hash=456,
                  stats=[dict(hash=4284893193,value=200),dict(hash=3871231066,value=17)])
        animations={n:dict(animation_length=t) for n,t in [('reload_empty',2.7),('reload_tactical',2.2),('shoot',.3),('draw',.5),('put_away',.6),('run_enter',.2)]}
        kind,data=gameplay(item,animations,{})
        self.assertEqual('scout_rifle',kind);self.assertEqual(17,data['ammo_amount']);self.assertEqual(200,data['rpm'])
        self.assertEqual('hand_cannon',gameplay(dict(item,type=9),animations,{})[0])
        self.assertEqual(2.7,data['reload']['feed']['empty']);self.assertEqual(['semi'],data['fire_mode'])
        self.assertEqual('pulse_rifle',gameplay(dict(item,type=13),animations,{})[0])
        sniper,ammo=gameplay(dict(item,type=12,ammo=2),animations,{})
        self.assertEqual('sniper_rifle',sniper)
        self.assertEqual('destiny2_gunpack:special_ammo',ammo['ammo'])
        self.assertEqual(1,ammo['bullet']['bullet_amount'])
        with self.assertRaises(ValueError):gameplay(dict(item,type=12,ammo=1),animations,{})
        for category in (23,7,11):
            with self.assertRaises(ValueError):gameplay(dict(item,type=category),animations,{})
        with self.assertRaises(ValueError):gameplay(dict(item,ammo=2),animations,{})
        with self.assertRaises(ValueError):gameplay(dict(item,stats=[]),animations,{})


if __name__=='__main__':unittest.main()
