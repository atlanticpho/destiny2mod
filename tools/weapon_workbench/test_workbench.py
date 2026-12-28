import json
from pathlib import Path
import tempfile
import threading
import unittest
import urllib.error
import urllib.request
from http.server import ThreadingHTTPServer
from .catalog import Catalog,write
from .resources import source_graph
from .server import App,Handler

class WorkbenchTests(unittest.TestCase):
    def test_progress_save_retries_windows_reader_conflict_atomically(self):
        from unittest.mock import patch
        with tempfile.TemporaryDirectory() as tmp:
            path=Path(tmp)/'job.json';write(path,dict(status='old'))
            original=Path.replace;calls=[]
            def replace(source,target):
                calls.append(str(target))
                if len(calls)==1:
                    self.assertEqual(json.loads(path.read_text()),dict(status='old'))
                    raise PermissionError('Reader has not released its Windows handle')
                return original(source,target)
            with patch.object(Path,'replace',replace),patch('tools.weapon_workbench.catalog.time.sleep'):
                write(path,dict(status='new'))
            self.assertEqual(len(calls),2)
            self.assertEqual(json.loads(path.read_text()),dict(status='new'))

    def test_retired_jobs_preserve_selected_outputs_and_queue(self):
        from tools.weapon_pipeline.source_export_guards import RETIRED_JOB_KINDS,POSE_JOB_KINDS
        root=self.app.jobs.root(123)
        saved=dict(root=str(root/'runs/selected'),id='weapon_123',playable=True)
        for name in ('latest.json','latest_source.json','latest_source_runtime.json'):
            write(root/name,saved)
        hand_edit=root/'runs/selected/hand-edited-model.json'
        hand_edit.parent.mkdir(parents=True,exist_ok=True)
        hand_edit.write_bytes(b'preserve user edits')
        before={p.relative_to(root):p.read_bytes() for p in root.rglob('*') if p.is_file()}
        for kind in sorted(RETIRED_JOB_KINDS|POSE_JOB_KINDS):
            with self.subTest(kind=kind),self.assertRaisesRegex((ValueError,NotImplementedError),'PIPE-0[12]'):
                self.app.jobs.submit(kind,123)
        self.assertEqual([],self.app.jobs.list())
        self.assertEqual(before,{p.relative_to(root):p.read_bytes() for p in root.rglob('*') if p.is_file()})

    def test_ui_and_queue_keep_conversion_disabled_for_every_weapon_type(self):
        from unittest.mock import patch
        write(self.app.jobs.root(123)/'latest_source_runtime.json',dict(mc_scheduler_ready=True))
        for kind,ammo in [(6,1),(9,1),(14,1),(17,1),(24,1),(23,2),(23,3),(13,1),
                          (9,2),(12,2),(12,1),(7,2),(7,1),(10,3),(10,2),(11,2),(11,1)]:
            with self.subTest(kind=kind,ammo=ammo):
                with patch.object(self.app.catalog,'get',return_value=dict(self.item,type=kind,ammo=ammo)):
                    detail=self.app.detail(123)
                    for capability in ('can_install','can_native','can_actions','can_audio','can_source_package','can_direct'):
                        self.assertFalse(detail[capability],capability)
                    self.assertFalse(detail['pipeline']['whole_clip_blend_aux_available'])
                    with self.assertRaisesRegex(NotImplementedError,'PIPE-02'):
                        self.app.jobs.submit('direct',123)
        self.assertEqual([],self.app.jobs.list())

    def test_specialized_rebuild_native_destination_is_rejected_before_source_copy(self):
        from unittest.mock import patch
        root=self.app.jobs.root(123);original=self.root/'old-specialized';job='rebuild-native'
        self.app.settings['mountaintop_source']=str(original)
        path=self.app.repo/'src/main/resources/assets/destiny2_gunpack/data/guns/mountaintop_data.json'
        write(path,dict(source_recoil={'owned':True}));before=path.read_bytes()
        with patch.object(self.app.jobs,'py',side_effect=AssertionError('No subprocess allowed')):
            with self.assertRaisesRegex(ValueError,'source/direct'):
                self.app.jobs.rebuild(job,root,dict(self.item,profile='mountaintop_classic'))
        self.assertEqual(before,path.read_bytes());self.assertFalse((root/'runs'/job).exists())

    def test_specialized_install_native_source_is_rejected_before_backups(self):
        from unittest.mock import patch
        root=self.app.jobs.root(123);work=root/'runs/legacy'
        write(root/'latest.json',dict(profile='mountaintop_classic',root=str(work),resource_validation={'ready':True}))
        write(work/'converted/native/mountaintop_runtime.json',dict(source_ads_fire_dispatch={}))
        with patch.object(self.app.jobs,'py',side_effect=AssertionError('No subprocess allowed')):
            with self.assertRaisesRegex(ValueError,'source/direct'):
                self.app.jobs.install('blocked-install',root)
        self.assertFalse((root/'install_backups').exists());self.assertFalse((self.app.repo/'src/main/resources').exists())

    def test_old_audio_cache_does_not_skip_new_projectile_adapter(self):
        from .jobs import needs_audio_upgrade
        self.assertTrue(needs_audio_upgrade({}))
        self.assertTrue(needs_audio_upgrade(dict(weapon_audio_ready=True,adapter_revision=1)))
        self.assertFalse(needs_audio_upgrade(dict(adapter_revision=2,projectile_audio_ready=False)))

    def test_reticles_independent_job_preserves_weapon_and_exposes_projected_fragment(self):
        from unittest.mock import patch
        root=self.app.jobs.root(123);saved=dict(root=str(root/'runs/playable'),id='existing',playable=True)
        write(root/'latest.json',saved)
        with patch.object(self.app.jobs.pool,'submit'):job=self.app.jobs.submit('reticles',123)
        def extract(job,work,item):
            write(work/'converted/reticles.json',dict(mc_projection_ready=True,projected_layers=1,unique_textures=1))
            write(work/'converted/reticles.mc_display.json',dict(display_fragment={'crosshairs':{}}))
        with patch.object(self.app.jobs,'source_reticles',side_effect=extract):self.app.jobs.run(job['id'])
        self.assertEqual('completed',self.app.jobs.rows[job['id']]['status'])
        self.assertEqual(saved,json.loads((root/'latest.json').read_text()))
        self.assertFalse((root/'latest_source.json').exists())
        self.assertTrue(self.app.artifact(123,'source_reticle_display').is_file())

    def test_failed_reticle_refresh_does_not_replace_previous_output(self):
        from unittest.mock import patch
        root=self.app.jobs.root(123);saved=dict(root=str(root/'runs/previous'),id='weapon_123')
        write(root/'latest_reticles.json',saved)
        with patch.object(self.app.jobs.pool,'submit'):job=self.app.jobs.submit('reticles',123)
        with patch.object(self.app.jobs,'source_reticles',side_effect=RuntimeError('extract failed')):self.app.jobs.run(job['id'])
        self.assertEqual('failed',self.app.jobs.rows[job['id']]['status'])
        self.assertEqual(saved,json.loads((root/'latest_reticles.json').read_text()))

    def test_reticle_pack_uses_fresh_source_and_preserves_existing_weapon(self):
        from unittest.mock import patch
        with self.assertRaisesRegex(ValueError,'提取与转换'):
            self.app.jobs.submit('reticle_pack',123)
        root=self.app.jobs.root(123)
        prior=root/'runs/reticles'
        write(root/'latest_reticles.json',dict(root=str(prior),id='weapon_123'))
        write(prior/'converted/reticles.json',dict(mc_projection_ready=False))
        with self.assertRaisesRegex(ValueError,'未就绪'):
            self.app.jobs.submit('reticle_pack',123)
        write(prior/'converted/reticles.json',dict(mc_projection_ready=True))
        weapon=dict(root=str(root/'runs/selected'),id='weapon_123',playable=True)
        write(root/'latest.json',weapon)
        original=(prior/'converted/reticles.json').read_bytes()
        with patch.object(self.app.jobs.pool,'submit'):
            job=self.app.jobs.submit('reticle_pack',123)
        def extract(job_id,work,item):
            self.assertNotEqual(prior,work)
            write(work/'converted/reticles.json',dict(mc_projection_ready=True))
        def execute(job_id,name,*args):
            self.assertEqual('reticle_pack.py',name)
            write(Path(args[-1])/'reticle_pack_report.json',dict(displays=[{}],unique_textures=1))
        with patch.object(self.app.jobs,'source_reticles',side_effect=extract) as source, \
             patch.object(self.app.jobs,'py',side_effect=execute):
            self.app.jobs.run(job['id'])
        source.assert_called_once()
        self.assertEqual('completed',self.app.jobs.rows[job['id']]['status'])
        self.assertTrue((root/'latest_reticle_pack.json').exists())
        self.assertEqual(weapon,json.loads((root/'latest.json').read_text()))
        self.assertEqual(original,(prior/'converted/reticles.json').read_bytes())

    def setUp(self):
        self.temp=tempfile.TemporaryDirectory();self.root=Path(self.temp.name)
        self.app=App(self.root,self.root/'state')
        self.app.settings['output_root']=str(self.root/'output')
        self.item=dict(hash=123,name='同名武器',english_name='Example',icon='',type=7,type_name='霰弹枪',ammo=2,tier=5,element=1,profile=None,sockets=[],stats=[])
        with self.app.catalog.connect() as db:
            for h in [123,124]:
                item=dict(self.item,hash=h)
                db.execute('INSERT INTO weapons VALUES(?,?,?,?,?,?,?)',(str(h),item['name'],item['english_name'],7,2,5,json.dumps(item)))
    def tearDown(self):self.app.jobs.pool.shutdown(wait=True);self.temp.cleanup()

    def test_same_name_keeps_different_hashes(self):
        self.assertEqual([123,124],sorted(x['hash'] for x in self.app.catalog.search('同名')['items']))
        self.assertEqual(124,self.app.catalog.get(124)['hash'])
        self.assertEqual(0,self.app.catalog.search('Example',kind=6)['total'])

    def test_graph_does_not_promote_scan_candidates(self):
        root=self.root/'weapon';write(root/'source/catalog.json',dict(items=[dict(inventory_hash=123,pattern='80ABCDEF',entities=['80BBBBBB'])]))
        write(root/'source/hash64_links.json',[dict(source='80BBBBBB',target='80CCCCCC')])
        graph=source_graph(root)
        self.assertEqual(1,graph['candidate_count'])
        self.assertFalse(any(e['target']=='80CCCCCC' for e in graph['edges']))
        self.assertTrue(any(e['target']=='80BBBBBB' for e in graph['edges']))


    def test_interrupted_job_never_becomes_completed(self):
        from .jobs import Jobs
        path=self.app.jobs.directory/'test.json'
        write(path,dict(id='test',kind='rebuild',status='running',created=0,stage='decode',logs=[]))
        recovered=Jobs(self.app)
        try:self.assertEqual('interrupted',recovered.list()[0]['status'])
        finally:recovered.pool.shutdown()

    def test_http_token_host_and_file_boundaries(self):
        server=ThreadingHTTPServer(('127.0.0.1',0),Handler);server.app=self.app
        thread=threading.Thread(target=server.serve_forever,daemon=True);thread.start()
        base=f'http://127.0.0.1:{server.server_port}'
        try:
            with urllib.request.urlopen(base+'/api/bootstrap') as r:boot=json.load(r)
            self.assertEqual(2,boot['catalog']['count'])
            for headers in [{},{'X-Workbench-Token':boot['token'],'Origin':'https://untrusted.invalid'}]:
                req=urllib.request.Request(base+'/api/settings',data=b'{}',headers=headers)
                with self.assertRaises(urllib.error.HTTPError) as err:urllib.request.urlopen(req)
                self.assertEqual(403,err.exception.code)
            req=urllib.request.Request(base+'/api/health',headers={'Host':'untrusted.invalid'})
            with self.assertRaises(urllib.error.HTTPError) as err:urllib.request.urlopen(req)
            self.assertEqual(403,err.exception.code)
            with self.assertRaises(urllib.error.HTTPError) as err:urllib.request.urlopen(base+'/%2e%2e/server.py')
            self.assertEqual(404,err.exception.code)
            shared=Path(self.app.settings['output_root'])/'_shared/assets/destiny2_shared/textures/by_content'
            shared.mkdir(parents=True);name='a'*64+'.png';(shared/name).write_bytes(b'shared-png-fixture')
            with urllib.request.urlopen(base+'/api/shared/'+name) as r:
                self.assertEqual('image/png',r.headers['Content-Type']);self.assertEqual(b'shared-png-fixture',r.read())
            for path in ('../server.py','x.png','a'*64+'.json'):
                with self.assertRaises((ValueError,FileNotFoundError)):self.app.shared_texture(path)
        finally:server.shutdown();server.server_close();thread.join()

    def test_manifest_preserves_socket_indices_and_unknown_perks(self):
        build=self.root/'build';manifest={'version':'fixture','jsonWorldComponentContentPaths':{}}
        write(build/'mountaintop-manifest.json',{'Response':manifest})
        item={'hash':123,'itemType':3,'itemSubType':7,'displayProperties':{'name':'Example'},
              'sockets':{'socketEntries':[{'singleInitialItemHash':999,'defaultVisible':False,'plugSources':4},
                  {'singleInitialItemHash':444,'randomizedPlugSetHash':7,'reusablePlugItems':[{'plugItemHash':555}]}]}}
        definitions={'123':item,'444':{'plug':{},'displayProperties':{'name':'Initial'}},
                     '555':{'plug':{'plugCategoryIdentifier':'trait'},'displayProperties':{'name':'Unknown perk'}}}
        write(build/'bungie-items.json',definitions);write(build/'mountaintop-items-zh-chs.json',definitions)
        write(build/'mountaintop-DestinyPlugSetDefinition.json',{'7':{'reusablePlugItems':[{'plugItemHash':555},{'plugItemHash':666,'currentlyCanRoll':False}]}})
        for table in ['DestinyStatDefinition','DestinyInventoryBucketDefinition']:write(build/('mountaintop-'+table+'.json'),{})
        self.app.catalog.sync(lambda _:None)
        result=self.app.catalog.get(123)
        self.assertEqual([0,1],[s['index'] for s in result['sockets']])
        self.assertFalse(result['sockets'][0]['visible'])
        self.assertEqual(4,result['sockets'][0]['source_flags'])
        self.assertEqual([444,555],[p['hash'] for p in result['sockets'][1]['plugs']])
        self.assertIsNone(result['sockets'][1]['plugs'][1]['implementation'])

if __name__=='__main__':unittest.main(verbosity=2)
