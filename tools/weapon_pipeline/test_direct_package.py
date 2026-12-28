import tempfile
import unittest
from pathlib import Path
from direct_package import validate,install,has_reticle_surfaces
from source_motion import write,sha,read


class DirectPackageTests(unittest.TestCase):
    def test_material_firing_graph_requires_owned_phase_without_spin_template(self):
        write(self.assets/'native/weapon_123_lens.json',dict(layers=[],
            object_graph=dict(channels=[dict(hash='59E4FF8D')])))
        for base in (self.assets,self.data):
            write(base/'data/guns/test.json',dict(source_inventory_hash=123))
        report=validate(self.pack,self.slug)
        self.assertFalse(report['resource_closed'])
        self.assertIn('Material firing graph lacks its own source barrel phase profile',report['errors'])
        profile=dict(schema=1,kind='native_material_firing_input',source_channel='59E4FF8D',inventory_hash=123,
            providers=dict(required_slots=[4,5,22,23,24,25,28,29],java_ready=True,
                blocked_slots=[],required_native_conditions=[],source=dict(inventory_hash=123),
                barrel_source=dict(component='owned-barrel',sha256='owned-sha')),
            trigger=dict(component='owned-barrel',source_sha256='owned-sha',hip_mode=1,ads_mode=1))
        path=self.assets/'native_material_firing/weapon_123.json';write(path,profile)
        self.assertTrue(validate(self.pack,self.slug)['resource_closed'])
        profile['providers']['source']['inventory_hash']=456;write(path,profile)
        self.assertIn('Material firing graph has unavailable or foreign source providers',validate(self.pack,self.slug)['errors'])
        profile['providers']['source']['inventory_hash']=123
        profile['trigger']['source_sha256']='other-sha';write(path,profile)
        self.assertIn('Material firing trigger and barrel ownership mismatch',validate(self.pack,self.slug)['errors'])
        profile['trigger']['source_sha256']='owned-sha'
        profile['providers']['blocked_slots']=[22];write(path,profile)
        self.assertIn('Material firing graph has unavailable or foreign source providers',validate(self.pack,self.slug)['errors'])

    def test_beam_native_mip_dependency_cannot_be_skipped(self):
        write(self.assets/'native/weapon_123_beam_effects.json',dict(schema=1,source='weapon_owned_firing_beam',
            layers=[dict(texture=dict(texture='destiny2_gunpack:test',mips=[dict(texture='destiny2_shared:by_content/beam_mip')]))]))
        report=validate(self.pack,self.slug)
        self.assertFalse(report['resource_closed'])
        self.assertTrue(any('beam_mip.png' in e for e in report['errors']))
        target=self.pack/'assets/destiny2_shared/textures/by_content/beam_mip.png'
        target.parent.mkdir(parents=True,exist_ok=True);target.write_bytes(b'fixture')
        self.assertTrue(validate(self.pack,self.slug)['resource_closed'])

    def test_multitarget_intrinsic_cannot_install_stale_volley_without_tracking(self):
        write(self.assets/'native/weapon_123_inventory.json',dict(sockets=[dict(initial=2200569208,
            plugs=[dict(hash=2200569208)])]))
        for base in (self.assets,self.data):
            write(base/'data/guns/test.json',dict(source_rocket_volley=dict(schema=1,projectile_count=6)))
        self.assertIn('Selected multitarget rocket intrinsic lacks its source tracking profile',validate(self.pack,self.slug)['errors'])
        for base in (self.assets,self.data):
            write(base/'data/guns/test.json',dict(source_rocket_volley=dict(schema=1,projectile_count=6),
                source_rocket_tracking=dict(schema=1,maximum_targets=6)))
        self.assertTrue(validate(self.pack,self.slug)['resource_closed'])

    def test_opaque_fallback_channels_and_dye_inputs_must_be_closed(self):
        write(self.assets/'textures/test.opaque_fallback.json',dict(schema=1,layers=[dict(material='original')],
            texture='destiny2_gunpack:textures/static.png'))
        report=validate(self.pack,self.slug)
        self.assertFalse(report['resource_closed'])
        self.assertTrue(any('static_emission.png' in e for e in report['errors']))
        for suffix in ('','_n','_s','_r','_m','_i','_emission'):
            (self.assets/'textures'/f'static{suffix}.png').write_bytes(b'fixture')
        write(self.assets/'textures/static.dye.json',dict(schema='destiny_native_dye_v1',
            inputs=dict(albedo='destiny2_shared:textures/missing_source.png')))
        self.assertFalse(validate(self.pack,self.slug)['resource_closed'])
        target=self.pack/'assets/destiny2_shared/textures/missing_source.png';target.write_bytes(b'fixture')
        self.assertTrue(validate(self.pack,self.slug)['resource_closed'])

    def test_auxiliary_lens_mips_must_be_independently_closed(self):
        layer=dict(mask=dict(texture='destiny2_gunpack:test'),faces=[],bones=[],
            pattern_aux=dict(texture='destiny2_gunpack:test',mips=[dict(texture='destiny2_shared:by_content/aux_mip')]))
        write(self.assets/'native/weapon_123_lens.json',dict(layers=[layer]))
        report=validate(self.pack,self.slug)
        self.assertFalse(report['resource_closed'])
        self.assertTrue(any('aux_mip.png' in e for e in report['errors']))
        target=self.pack/'assets/destiny2_shared/textures/by_content/aux_mip.png'
        target.parent.mkdir(parents=True,exist_ok=True);target.write_bytes(b'fixture')
        self.assertTrue(validate(self.pack,self.slug)['resource_closed'])

    def test_owned_projectile_frames_must_be_in_the_package(self):
        for base in (self.assets,self.data):
            write(base/'data/guns/test.json',dict(grenade=dict(mode='impact',
                projectile_texture='destiny2_gunpack:textures/gun/uv/owned.png',
                projectile_texture_frames=['destiny2_gunpack:textures/gun/uv/owned_1.png'])))
        self.assertFalse(validate(self.pack,self.slug)['resource_closed'])
        for name in ('owned.png','owned_1.png'):
            file=self.assets/'textures/gun/uv'/name;file.parent.mkdir(parents=True,exist_ok=True);file.write_bytes(b'fixture')
        self.assertTrue(validate(self.pack,self.slug)['resource_closed'])

    def test_unresolved_alternative_parts_cannot_be_installed(self):
        write(self.root/'direct_export_report.json',dict(resource_closed=True,
            source_art_regions=dict(unresolved_regions=[5])))
        target=self.root/'uncreated_destination'
        with self.assertRaisesRegex(ValueError,'art region selection unresolved'):install(self.root,target)
        self.assertFalse(target.exists())

    def test_rocket_cannot_fall_back_to_an_ordinary_bullet(self):
        for base in (self.assets,self.data):
            path=base/'index/guns/weapon_123.json';row=read(path);row['type']='rocket_launcher';write(path,row)
        self.assertIn('Rocket requires heavy ammo and an explosive projectile profile',validate(self.pack,self.slug)['errors'])
        for base in (self.assets,self.data):
            write(base/'data/guns/test.json',dict(ammo='destiny2_gunpack:heavy_ammo',grenade=dict(mode='impact'),
                bullet=dict(speed=60,explosion=dict(explode=True))))
        self.assertTrue(validate(self.pack,self.slug)['resource_closed'])
        (self.assets/'models/bedrock/weapon_123_grenade.json').unlink()
        self.assertFalse(validate(self.pack,self.slug)['resource_closed'])

    def test_non_trace_zero_speed_cannot_be_installed_as_hitscan(self):
        for base in (self.assets,self.data):
            write(base/'data/guns/test.json',dict(bullet=dict(speed=0)))
        self.assertIn('Non-trace weapon requires a positive projectile speed',validate(self.pack,self.slug)['errors'])
        for base in (self.assets,self.data):
            path=base/'index/guns/weapon_123.json';row=read(path);row['type']='trace_rifle';write(path,row)
        self.assertTrue(validate(self.pack,self.slug)['resource_closed'])

    def setUp(self):
        self.temp=tempfile.TemporaryDirectory();self.addCleanup(self.temp.cleanup)
        self.root=Path(self.temp.name);self.pack=self.root/'resourcepack';self.slug='weapon_123'
        self.assets=self.pack/'assets/destiny2_gunpack';self.data=self.pack/'data/destiny2_gunpack'
        index=dict(display='destiny2_gunpack:test',data='destiny2_gunpack:test')
        for base in (self.assets,self.data):
            write(base/'index/guns/weapon_123.json',index);write(base/'data/guns/test.json',{})
        mounts=('idle_view','iron_view','lefthand','righthand','lefthand_pos','righthand_pos','muzzle_pos','fixed','ground')
        write(self.assets/'geo_models/gun/test.json',{'minecraft:geometry':[dict(bones=[dict(name=n) for n in mounts])]})
        write(self.assets/'display/guns/test.json',dict(model='destiny2_gunpack:gun/test',texture='destiny2_gunpack:test',
            animation='destiny2_gunpack:weapon_123',state_machine_param=dict(native_profile='destiny2_gunpack:weapon_123'),
            crosshairs=dict(ads=dict(layers=[dict(texture='destiny2_shared:by_content/shared')])),sounds=dict(shoot='destiny2_gunpack:shot')))
        names=('idle','draw','shoot','reload_empty','reload_tactical','put_away','idle_aim','jump','run_enter','run_exit','land','native.1234')
        write(self.assets/'animations/weapon_123.animation.json',dict(animations={n:dict(bones={'righthand':{}}) for n in names}))
        write(self.assets/'native/weapon_123_runtime.json',dict(required_clips=['native.1234']))
        write(self.assets/'native/weapon_123_audio_runtime.json',dict(local_shot=['destiny2_gunpack:shot']))
        write(self.assets/'sounds.json',dict(shot=dict(sounds=['destiny2_gunpack:shot'])))
        write(self.assets/'models/bedrock/weapon_123_grenade.json',{})
        write(self.data/'weapon_perk_pools/weapon_123.json',{})
        write(self.pack/'assets/destiny2mod/generated_weapons.json',[dict(id=self.slug,gun_id='destiny2_gunpack:weapon_123')])
        write(self.pack/'assets/destiny2mod/models/item/weapon_123_gun.json',{})
        for path in [self.assets/'textures'/f'test{s}.png' for s in ('','_n','_s')]+[
            self.assets/'sounds/shot.ogg',self.pack/'assets/destiny2_shared/textures/by_content/shared.png']:
            path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(b'fixture')

    def test_closed_folder_does_not_need_installed_resources(self):
        report=validate(self.pack,self.slug);self.assertTrue(report['resource_closed'],report['errors'])

    def test_controls_must_be_owned_present_and_current(self):
        path=self.assets/'native/weapon_123_runtime.json';profile=read(path)
        curve=b'{"source_header":{"sha256":"owned"}}';digest=sha(curve)
        profile['source_progressive']={'clips':[dict(source_sha256='a'*64,resource_sha256=digest,
            resource='destiny2_gunpack:native/controls/'+'a'*64+'.json')]}
        write(path,profile)
        self.assertFalse(validate(self.pack,self.slug)['resource_closed'])
        target=self.assets/'native/controls'/('a'*64+'.json');target.parent.mkdir(parents=True);target.write_bytes(curve)
        self.assertTrue(validate(self.pack,self.slug)['resource_closed'])
        profile['source_progressive_revalidation_required']=True;write(path,profile)
        self.assertTrue(any('regeneration' in e for e in validate(self.pack,self.slug)['errors']))

    def test_segmented_reload_validates_its_own_stages_and_server_contract(self):
        path=self.assets/'animations/weapon_123.animation.json';doc=read(path)
        for name in ('reload_empty','reload_tactical'):doc['animations'].pop(name)
        for name in ('reload_intro','reload_loop'):doc['animations'][name]=dict(bones={})
        write(path,doc)
        timeline=dict(actions=dict(reload_intro='reload_enter',reload_loop='reload_continue'),
                      loop_seconds=.9,end_seconds=0,rounds_per_loop=1)
        for base in (self.assets,self.data):write(base/'data/guns/test.json',dict(segmented_reload=timeline))
        runtime=self.assets/'native/weapon_123_runtime.json'
        write(runtime,dict(segmented_reload=timeline))
        self.assertTrue(validate(self.pack,self.slug)['resource_closed'])
        doc['animations'].pop('reload_loop');write(path,doc)
        self.assertIn('Missing action reload_loop',validate(self.pack,self.slug)['errors'])
        write(runtime,{})
        self.assertIn('Segmented reload server/runtime mismatch',validate(self.pack,self.slug)['errors'])

    def test_shotgun_requires_matching_owned_distribution(self):
        for base in (self.assets,self.data):
            path=base/'index/guns/weapon_123.json';index=read(path);index['type']='shotgun';write(path,index)
        self.assertIn('Shotgun lacks owned projectile distribution',validate(self.pack,self.slug)['errors'])
        data=dict(source_inventory_hash=123,bullet=dict(bullet_amount=5),
            source_shot_pattern=dict(inventory_hash=123,projectile_count=5,distribution=[dict(count=1),dict(count=4)]))
        for base in (self.assets,self.data):write(base/'data/guns/test.json',data)
        self.assertTrue(validate(self.pack,self.slug)['resource_closed'])
        data['bullet']['bullet_amount']=1
        for base in (self.assets,self.data):write(base/'data/guns/test.json',data)
        self.assertIn('Shotgun projectile distribution/count mismatch',validate(self.pack,self.slug)['errors'])

    def test_composed_ads_clip_is_validated_by_its_actual_name(self):
        path=self.assets/'animations/weapon_123.animation.json';doc=read(path)
        doc['animations']['mc_ads.1234']=dict(bones={'righthand':{}});write(path,doc)
        write(self.assets/'native/weapon_123_runtime.json',dict(required_clips=['mc_ads.1234']))
        self.assertTrue(validate(self.pack,self.slug)['resource_closed'])
        del doc['animations']['mc_ads.1234'];write(path,doc)
        self.assertIn('Missing runtime clip mc_ads.1234',validate(self.pack,self.slug)['errors'])

    def test_slug_keeps_base_pellet_evidence_but_requires_unit_override(self):
        from direct_package import valid_source_projectile_count
        pattern=dict(projectile_count=1,distribution=[dict(count=12)],base_distribution_projectile_count=12,
            single_slug=dict(intrinsic=dict(plug_hash=123),damage_division=dict(divisor=1)))
        self.assertTrue(valid_source_projectile_count(pattern))
        pattern['single_slug']['damage_division']['divisor']=12
        self.assertFalse(valid_source_projectile_count(pattern))
        del pattern['single_slug']
        self.assertFalse(valid_source_projectile_count(pattern))

    def test_primary_needs_no_grenade_mesh_but_grenade_still_does(self):
        (self.assets/'models/bedrock/weapon_123_grenade.json').unlink()
        self.assertTrue(validate(self.pack,self.slug)['resource_closed'])
        for base in (self.assets,self.data):write(base/'data/guns/test.json',dict(grenade=dict(gravity=.03)))
        report=validate(self.pack,self.slug)
        self.assertFalse(report['resource_closed']);self.assertTrue(any('grenade' in e for e in report['errors']))

    def reticles(self,errors=None,parts=None):
        source=self.root/'source/reticles/reticle_surfaces.json'
        write(source,dict(inventory_hash=123,errors=errors or [],parts=parts or []))
        write(self.root/'converted/reticles.json',dict(inventory_hash=123,surfaces=[],source_manifest_sha256=sha(source.read_bytes())))

    def test_successful_empty_reticle_extraction_is_distinct_from_failure(self):
        self.reticles();self.assertFalse(has_reticle_surfaces(self.root,dict(hash=123)))
        self.reticles(errors=['broken extraction'])
        with self.assertRaisesRegex(ValueError,'failed reticle'):has_reticle_surfaces(self.root,dict(hash=123))

    def test_nonempty_unsupported_surfaces_are_not_treated_as_absent(self):
        self.reticles(parts=[dict(material='unknown')])
        self.assertTrue(has_reticle_surfaces(self.root,dict(hash=123)))

    def test_wrong_owner_cannot_skip_reticle_stage(self):
        self.reticles()
        with self.assertRaisesRegex(ValueError,'reticle extraction'):has_reticle_surfaces(self.root,dict(hash=999))

    def test_missing_shared_texture_audio_and_runtime_clip_fail(self):
        (self.pack/'assets/destiny2_shared/textures/by_content/shared.png').unlink()
        (self.assets/'sounds/shot.ogg').unlink()
        write(self.assets/'native/weapon_123_runtime.json',dict(required_clips=['native.absent']))
        result=validate(self.pack,self.slug)
        self.assertFalse(result['resource_closed']);self.assertEqual(3,len(result['errors']),result)

    def test_shared_program_is_json_dependency_not_texture(self):
        path=self.assets/'display/guns/test.json';display=read(path)
        display['crosshairs']['sprint']={'source_program_ref':'destiny2_shared:by_content/caret'}
        write(path,display)
        self.assertTrue(any('reticle_programs/by_content/caret.json' in e for e in validate(self.pack,self.slug)['errors']))
        write(self.pack/'assets/destiny2_shared/reticle_programs/by_content/caret.json',
              dict(adapter='mc_three_state_v1',expressions=[{}],primitives=[{}]))
        self.assertTrue(validate(self.pack,self.slug)['resource_closed'])
        display['crosshairs']['sprint']['source_program']={};write(path,display)
        self.assertIn('Ambiguous inline/shared reticle program',validate(self.pack,self.slug)['errors'])

    def test_unbound_bone_and_server_disagreement_fail(self):
        path=self.assets/'animations/weapon_123.animation.json';data=read(path)
        data['animations']['shoot']['bones']['missing']={};write(path,data)
        write(self.data/'data/guns/test.json',dict(rpm=1))
        report=validate(self.pack,self.slug);self.assertFalse(report['resource_closed']);self.assertEqual(2,len(report['errors']))

    def test_flame_palette_is_a_required_package_dependency(self):
        write(self.assets/'native/weapon_123_muzzle_flash.json',dict(layers=[dict(
            anchor='muzzle_pos',texture=dict(texture='destiny2_shared:by_content/shared'),
            palette=dict(texture='destiny2_shared:by_content/flame_palette'),
            palette_input=dict(texture='destiny2_shared:by_content/flame_input'))]))
        result=validate(self.pack,self.slug)
        self.assertFalse(result['resource_closed'])
        self.assertEqual(2,len(result['errors']))
        for name in ('flame_palette','flame_input'):
            (self.pack/f'assets/destiny2_shared/textures/by_content/{name}.png').write_bytes(b'image')
        self.assertTrue(validate(self.pack,self.slug)['resource_closed'])

    def test_flash_all_sampler_mips_are_required_and_shared_install_is_unique(self):
        from PIL import Image
        from shared_textures import import_texture
        from direct_package import effect_texture_references,install_effect_textures
        shared=self.root/'shared_source';layers=[];references=[]
        for i,key in enumerate(('texture','palette','palette_input','atlas','distortion')):
            chain=[]
            for level in range(2):
                source=self.root/f'{key}_{level}.png'
                Image.new('RGBA',(4>>level,4>>level),(i*40,level*90,80,255)).save(source)
                chain.append(import_texture(source,shared))
            references.extend(chain)
            if not layers:layers=[dict(anchor='muzzle_pos')]
            layers[0][key]=dict(chain[0],mips=chain)
        # Reusing the same chain in another layer must not create duplicate resources.
        layers.append(dict(layers[0]))
        write(self.assets/'native/weapon_123_muzzle_flash.json',dict(layers=layers))
        self.assertEqual(10,len(list(effect_texture_references(layers))))
        installed=install_effect_textures(layers,shared,self.pack)
        self.assertEqual(10,len(installed))
        self.assertTrue(validate(self.pack,self.slug)['resource_closed'])
        missing=self.pack/references[-1]['asset'];missing.unlink()
        report=validate(self.pack,self.slug)
        self.assertFalse(report['resource_closed'])
        self.assertEqual(['Missing '+references[-1]['asset']],report['errors'])
        install_effect_textures(layers,shared,self.pack)
        self.assertTrue(validate(self.pack,self.slug)['resource_closed'])

    def test_duplicate_effect_base_keeps_distinct_mip_dependencies(self):
        from direct_package import effect_texture_references
        base=dict(texture='destiny2_shared:by_content/shared')
        layers=[dict(texture=dict(base,mips=[dict(texture='destiny2_shared:by_content/mip_a')])),
                dict(texture=dict(base,mips=[dict(texture='destiny2_shared:by_content/mip_b')]))]
        self.assertEqual(['destiny2_shared:by_content/shared','destiny2_shared:by_content/mip_a',
                          'destiny2_shared:by_content/mip_b'],
                         [r['texture'] for r in effect_texture_references(layers)])

    def test_forward_dye_neutral_input_is_a_required_dependency(self):
        reference=dict(texture='destiny2_shared:by_content/shared')
        write(self.assets/'native/weapon_123_lens.json',dict(layers=[dict(
            mask=reference,faces=[],bones=[],gear_variant=15,
            dye_base=dict(texture='destiny2_gunpack:forward'))]))
        (self.assets/'textures/forward.png').write_bytes(b'image')
        write(self.assets/'textures/forward.dye.json',dict(schema='destiny_native_dye_v1',
            inputs=dict(normal='destiny2_shared:textures/by_content/source_normal.png')))
        self.assertIn('Missing assets/destiny2_shared/textures/by_content/source_normal.png',
                      validate(self.pack,self.slug)['errors'])
        (self.pack/'assets/destiny2_shared/textures/by_content/source_normal.png').write_bytes(b'image')
        self.assertTrue(validate(self.pack,self.slug)['resource_closed'])

    def report(self):
        write(self.root/'direct_export_report.json',dict(resource_closed=True,weapon=self.slug,
            files={p.relative_to(self.pack).as_posix():sha(p.read_bytes()) for p in self.pack.rglob('*') if p.is_file()}))

    def test_tamper_blocks_install_before_destination_changes(self):
        self.report();(self.assets/'textures/test.png').write_bytes(b'changed')
        with self.assertRaisesRegex(ValueError,'changed'):install(self.root,self.root/'repo')
        self.assertFalse((self.root/'repo').exists())

    def test_install_merges_shared_registries_preserves_other_weapons(self):
        repo=self.root/'repo';resources=repo/'src/main/resources'
        write(resources/'assets/destiny2mod/generated_weapons.json',[dict(id='other',gun_id='other')])
        write(resources/'assets/destiny2_gunpack/sounds.json',dict(other=dict(sounds=['other'])))
        self.report();install(self.root,repo)
        self.assertEqual({'other',self.slug},{r['id'] for r in read(resources/'assets/destiny2mod/generated_weapons.json')})
        self.assertEqual({'other','shot'},set(read(resources/'assets/destiny2_gunpack/sounds.json')))


if __name__=='__main__':unittest.main()
