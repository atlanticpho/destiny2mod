import json,os,pathlib,sys,tempfile,unittest,subprocess
from unittest.mock import patch
sys.path.insert(0,str(pathlib.Path(__file__).resolve().parents[1]))
from artifact_store import ArtifactStore,sha
from install_managed_jar import install
from managed_release import publish
from bounded_mcp_log import append
from shared_blockbench import prepare

class StoreTests(unittest.TestCase):
    def setUp(self):
        self.tmp=tempfile.TemporaryDirectory(prefix='d2-retention-test-')
        self.root=pathlib.Path(self.tmp.name).resolve();self.store=ArtifactStore(self.root,{'limits':{'research':2,'install-backups':2,'releases':2,'blockbench-runtime':2},'protected_paths':['fixed'],'retained_jars':[]})
        self.store.running_references=lambda:''
    def tearDown(self):
        assert self.root.name.startswith('d2-retention-test-') and self.root.parent==pathlib.Path(tempfile.gettempdir()).resolve()
        self.tmp.cleanup()
    def make(self,name,data=b'bytes'):
        p=self.root/name;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(data);return p
    def registered(self,name,data=b'bytes',complete=True):
        p=self.root/name;t=self.store.reserve('research',[p]);self.make(name,data)
        if complete:self.store.complete(t,disposable=True)
        return p,t
    def test_shared_objects_and_copy_on_write(self):
        src=self.make('source',b'old');a=self.root/'a';b=self.root/'b'
        self.store.shared_copy(src,a);self.store.shared_copy(src,b)
        self.assertEqual(a.stat().st_ino,b.stat().st_ino);self.assertNotEqual(src.stat().st_ino,a.stat().st_ino)
        src.write_bytes(b'new');self.store.shared_copy(src,a)
        self.assertEqual(b.read_bytes(),b'old');self.assertEqual(a.read_bytes(),b'new')
    def test_rotate_only_registered_completed_outputs(self):
        legacy=self.make('old-legacy');a,_=self.registered('a');b,_=self.registered('b');c,_=self.registered('c')
        self.assertFalse(a.exists());self.assertTrue(b.exists() and c.exists() and legacy.exists())
    def test_active_and_pinned_block_before_allocation(self):
        _,t=self.registered('a');self.store.pin(t);self.registered('b',complete=False)
        with self.assertRaises(RuntimeError):self.store.reserve('research',[self.root/'c'])
        self.assertFalse((self.root/'c').exists())
    def test_modified_output_refuses_deletion(self):
        p,_=self.registered('a');self.registered('b');p.write_bytes(b'user edited')
        with self.assertRaises(RuntimeError):self.store.reserve('research',[self.root/'c'])
        self.assertEqual(p.read_bytes(),b'user edited')
    def test_scope_and_protection(self):
        with self.assertRaises(ValueError):self.store.reserve('research',[self.root/'fixed/x'])
        with self.assertRaises(ValueError):self.store.reserve('research',[self.root.parent/'escape'])
        with self.assertRaises(ValueError):self.store.reserve('research',[self.root/'x'],limit=0)
        with self.assertRaises(ValueError):self.store.shared_copy(self.make('src'),self.root/'fixed/file')
    def test_gc_keeps_live_alias(self):
        src=self.make('src');a=self.root/'a';self.store.shared_copy(src,a);obj=self.store.objects/sha(src)[:2]/sha(src)
        self.store.collect_objects();self.assertTrue(obj.exists());a.unlink();self.store.collect_objects();self.assertFalse(obj.exists())
    def test_backup_hash_reused_and_bounded(self):
        jar=self.make('installed.jar',b'one');a=self.store.backup_jar(jar);self.assertEqual(a,self.store.backup_jar(jar))
        jar.write_bytes(b'two');b=self.store.backup_jar(jar);jar.write_bytes(b'three');c=self.store.backup_jar(jar)
        self.assertFalse(a.exists());self.assertTrue(b.exists()and c.exists())
    def test_retained_unique_backup_reused(self):
        old=self.make('fixed/only.jar');target=self.make('installed.jar');self.store.policy['retained_jars']=[dict(path='fixed/only.jar',sha256=sha(old))]
        self.assertEqual(self.store.backup_jar(target),old);self.assertEqual(self.store.records(),[])
    def test_install_hash_rejection_is_non_mutating(self):
        src=self.make('new.jar',b'new');target=self.make('installed.jar',b'old')
        with self.assertRaises(ValueError):install(src,target,'bad',sha(src),self.root/'receipt',self.store)
        self.assertEqual(target.read_bytes(),b'old')
        result=install(src,target,sha(target),sha(src),self.root/'receipt',self.store)
        self.assertEqual(target.read_bytes(),b'new');self.assertEqual(pathlib.Path(result['backup']).read_bytes(),b'old')
    def test_release_reuse(self):
        src=self.make('candidate.jar');a=publish(src,sha(src),self.store);self.assertEqual(a,publish(src,sha(src),self.store))
        self.assertEqual(len(self.store.records()),1)
    def test_dependency_pin_before_rotation(self):
        a,t=self.registered('a');b,_=self.registered('b');self.store.depend_on([a]);self.registered('c')
        self.assertTrue(a.exists());self.assertFalse(b.exists())
    def test_running_output_not_rotated(self):
        a,_=self.registered('a');b,_=self.registered('b');self.store.running_references=lambda:str(a).lower().replace('\\','/')
        self.registered('c');self.assertTrue(a.exists());self.assertFalse(b.exists())
    def test_exclusive_lock(self):
        with self.store.lock():
            with self.assertRaises(RuntimeError):
                with self.store.lock():pass
    def test_waits_for_another_exporter_without_removing_its_lock(self):
        self.store.state.mkdir(parents=True)
        lock=self.store.state/'registry.lock'
        code="import pathlib,os,sys,time;p=pathlib.Path(sys.argv[1]);p.write_text(str(os.getpid()));print('locked',flush=True);time.sleep(.3);assert p.read_text()==str(os.getpid());p.unlink()"
        child=subprocess.Popen([sys.executable,'-c',code,str(lock)],stdout=subprocess.PIPE,text=True)
        try:
            self.assertEqual(child.stdout.readline().strip(),'locked')
            with self.store.lock():self.assertEqual(lock.read_text(),str(os.getpid()))
            self.assertEqual(child.wait(timeout=5),0)
        finally:
            if child.poll() is None:child.terminate();child.wait()
            child.stdout.close()
    def test_parallel_registry_transactions_release_cleanly(self):
        counter=self.make('counter',b'0')
        code="import sys,pathlib,time;sys.path.insert(0,sys.argv[1]);from artifact_store import ArtifactStore;s=ArtifactStore(sys.argv[2]);p=pathlib.Path(sys.argv[3]);\nfor i in range(12):\n with s.lock():\n  value=int(p.read_text());time.sleep(.003);p.write_text(str(value+1))"
        children=[subprocess.Popen([sys.executable,'-c',code,str(pathlib.Path(__file__).resolve().parents[1]),str(self.root),str(counter)],stdout=subprocess.PIPE,stderr=subprocess.PIPE,text=True) for _ in range(4)]
        try:
            for child in children:
                out,error=child.communicate(timeout=15)
                self.assertEqual(child.returncode,0,error)
            self.assertEqual(counter.read_text(),'48')
            self.assertFalse((self.store.state/'registry.lock').exists())
        finally:
            for child in children:
                if child.poll() is None:child.terminate();child.wait()
    def test_shared_blockbench_reused(self):
        self.make('install/Blockbench.exe');self.make('install/locales/en-US.pak');asar=self.make('install/resources/app.asar')
        a=prepare(asar,self.store);b=prepare(asar,self.store);self.assertEqual(a,b)
        self.assertEqual(len(self.store.records()),1)
    def test_logs_preserve_legacy_and_bound_new_segments(self):
        legacy=self.make('logs/mcp_calls.jsonl',b'preserve')
        for i in range(30):append(legacy.parent,'model',{'texture':'x'*10000},{'result':{}},max_bytes=1024,keep=3)
        self.assertEqual(legacy.read_bytes(),b'preserve');files=list(legacy.parent.glob('mcp_calls.managed*.jsonl'))
        self.assertLessEqual(len(files),3);self.assertLessEqual(sum(p.stat().st_size for p in files),3072)

    def test_real_freeze_helper_deduplicates_resources_not_mutable_classes(self):
        sys.path.insert(0,str(pathlib.Path(__file__).resolve().parents[1]/'weapon_pipeline'))
        import freeze_renegades_client as freeze
        repo=self.root/'project'
        for kind in ['classes/java/main','classes/java/gameTest','resources/main','resources/gameTest']:
            self.make('project/build/'+kind+'/file',b'stable')
        self.make('heat-weapon-client-smoke-clearance/options.txt')
        self.make('heat-weapon-client-smoke-clearance/mods/lib.jar')
        template=self.make('fixture-launch.args',b'"-cp"\n"fixture-classpath"\n-Ddestiny2mod.renegadesClientValidation=true')
        self.make('project/src/main/resources/file',b'delta')
        def resolve(p):
            p=pathlib.Path(p)
            if p.is_relative_to(repo/'build'):
                rel=p.relative_to(repo/'build')
                if rel.parts and rel.parts[0].startswith(('renegades-','heat-')):return self.root/rel
            return p
        with patch.object(freeze,'REPO',repo),patch.object(freeze,'_project_path',resolve),patch.object(freeze,'ArtifactStore',return_value=self.store):
            freeze.run('one',['1'],client_seed=self.root/'heat-weapon-client-smoke-clearance',launch_template=template)
            freeze.run('two',['1'],resource_paths=['file'],client_seed=self.root/'heat-weapon-client-smoke-clearance',launch_template=template)
        one=self.root/'renegades-frozen-one';two=self.root/'renegades-frozen-two'
        self.assertEqual((one/'resources/main/file').read_bytes(),b'stable')
        self.assertEqual((two/'resources/main/file').read_bytes(),b'delta')
        self.assertEqual((one/'resources/gameTest/file').stat().st_ino,(two/'resources/gameTest/file').stat().st_ino)
        self.assertNotEqual((one/'classes/java/main/file').stat().st_ino,(two/'classes/java/main/file').stat().st_ino)

if __name__=='__main__':unittest.main()
