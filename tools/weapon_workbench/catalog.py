"""Bungie definition catalog, joined by hashes (not translated display names)."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
import hashlib
import os
import sqlite3
import time
import urllib.request
from contextlib import contextmanager
from pathlib import Path

TYPES={6:'自动步枪',7:'霰弹枪',8:'机枪',9:'手炮',10:'火箭发射器',11:'融合步枪',12:'狙击步枪',
       13:'脉冲步枪',14:'斥候步枪',17:'手枪',18:'刀剑',22:'线性融合步枪',23:'榴弹发射器',
       24:'微型冲锋枪',25:'追踪步枪',31:'弓',33:'偃月'}
TABLES=['DestinyInventoryItemDefinition','DestinyPlugSetDefinition','DestinyStatDefinition',
        'DestinyInventoryBucketDefinition','DestinySocketTypeDefinition','DestinySocketCategoryDefinition']

def read(path, default=None):
    return json.loads(_project_path(Path(path)).read_text(encoding='utf-8-sig')) if _project_path(Path(path)).exists() else default

def write(path, value):
    path=_project_path(Path(path));path.parent.mkdir(parents=True,exist_ok=True)
    temp=path.with_suffix(path.suffix+'.tmp');temp.write_text(json.dumps(value,ensure_ascii=False,indent=2),encoding='utf-8')
    # Windows readers may briefly hold a handle without FILE_SHARE_DELETE.
    # Retain atomic replacement and retry sharing/access conflicts only.
    for attempt in range(6):
        try:temp.replace(path);break
        except PermissionError:
            if attempt==5:raise
            time.sleep(.05*(attempt+1))

class Catalog:
    def __init__(self, repo, state):
        self.repo,self.state=_project_path(Path(repo)),_project_path(Path(state));self.cache=self.state/'manifest'
        self.path=self.state/'catalog.sqlite3';self.state.mkdir(parents=True,exist_ok=True)
        with self.connect() as db:
            db.execute('CREATE TABLE IF NOT EXISTS weapons(hash TEXT PRIMARY KEY,name TEXT,en TEXT,type INTEGER,ammo INTEGER,tier INTEGER,data TEXT)')
            db.execute('CREATE TABLE IF NOT EXISTS metadata(key TEXT PRIMARY KEY,value TEXT)')
            db.execute('CREATE TABLE IF NOT EXISTS plugs(hash TEXT PRIMARY KEY,data TEXT)')

    @contextmanager
    def connect(self):
        db=sqlite3.connect(self.path,timeout=30);db.row_factory=sqlite3.Row
        try:
            with db:yield db
        finally:db.close()

    def status(self):
        with self.connect() as db:
            return dict(count=db.execute('SELECT count(*) FROM weapons').fetchone()[0],
                        metadata={r['key']:r['value'] for r in db.execute('SELECT * FROM metadata')})

    def search(self, query='', kind=0, offset=0, limit=60):
        where='WHERE (?="" OR name LIKE ? OR en LIKE ? OR hash=?) AND (?=0 OR type=?)'
        values=(query,'%'+query+'%','%'+query+'%',query,int(kind),int(kind))
        with self.connect() as db:
            count=db.execute('SELECT count(*) FROM weapons '+where,values).fetchone()[0]
            rows=db.execute('SELECT data FROM weapons '+where+' ORDER BY CASE hash WHEN "3993415705" THEN 0 ELSE 1 END,tier DESC,name,hash LIMIT ? OFFSET ?',
                            (*values,min(max(int(limit),1),100),max(0,int(offset)))).fetchall()
        return dict(total=count,items=[self.summary(json.loads(r[0])) for r in rows])

    @staticmethod
    def summary(x):return {k:x[k] for k in ('hash','name','english_name','icon','type','type_name','ammo','tier','element','profile')}

    def get(self, ident):
        with self.connect() as db:
            row=db.execute('SELECT data FROM weapons WHERE hash=?',(str(ident),)).fetchone()
            if not row:raise ValueError('武器不在目录中，请同步 API 目录')
            item=json.loads(row[0])
            for socket in item.get('sockets',[]):
                hydrated=[]
                for plug in socket['plugs']:
                    if isinstance(plug,dict):hydrated.append(plug);continue
                    record=db.execute('SELECT data FROM plugs WHERE hash=?',(str(plug),)).fetchone()
                    if record:hydrated.append(json.loads(record[0]))
                socket['plugs']=hydrated
            return item

    def sync(self, log, refresh=False):
        self.cache.mkdir(parents=True,exist_ok=True)
        headers={'User-Agent':'DestinyWeaponWorkbench/0.1'}
        if os.environ.get('BUNGIE_API_KEY'):headers['X-API-Key']=os.environ['BUNGIE_API_KEY']
        manifest_path=self.cache/'manifest.json'
        legacy=_project_path(self.repo/'build/mountaintop-manifest.json')
        manifest=read(manifest_path) or read(legacy)
        if refresh or not manifest:
            log('读取 Bungie Manifest 版本')
            with urllib.request.urlopen(urllib.request.Request('https://www.bungie.net/Platform/Destiny2/Manifest/',headers=headers),timeout=45) as r:
                manifest=json.load(r)
        manifest=manifest.get('Response',manifest)
        if not manifest.get('version'):raise ValueError('API 未返回有效 Manifest')
        old=read(legacy,{ });old=old.get('Response',old)
        version=manifest['version']; cached=read(manifest_path,{ });cached=cached.get('Response',cached)
        version_cache=self.cache/hashlib.sha256(version.encode()).hexdigest()[:16]
        version_cache.mkdir(parents=True,exist_ok=True)
        def component(name,lang='en'):
            dest=version_cache/f'{lang}-{name}.json'
            if dest.exists():return read(dest)
            previous=_project_path(self.repo/'build'/('bungie-items.json' if name==TABLES[0] and lang=='en' else
                'mountaintop-items-zh-chs.json' if name==TABLES[0] else 'mountaintop-'+name+'.json'))
            if old.get('version')==version and previous.exists():
                log('复用已下载定义 '+lang+'/'+name);return read(previous)
            url='https://www.bungie.net'+manifest['jsonWorldComponentContentPaths'][lang][name]
            log('下载定义 '+lang+'/'+name)
            temp=dest.with_suffix('.download')
            with urllib.request.urlopen(urllib.request.Request(url,headers=headers),timeout=90) as src,temp.open('wb') as dst:
                import shutil;shutil.copyfileobj(src,dst)
            temp.replace(dest);return read(dest)
        plugs=component(TABLES[1]);stats=component(TABLES[2]);buckets=component(TABLES[3])
        all_items=component(TABLES[0]);weapons={h:x for h,x in all_items.items() if x.get('itemType')==3 and x.get('displayProperties',{}).get('name')}
        # Keep plugs only, release the large general definition dictionary before loading Chinese.
        plug_items={h:x for h,x in all_items.items() if x.get('plug') is not None};del all_items
        chinese_all=component(TABLES[0],'zh-chs')
        localized={h:x.get('displayProperties',{}) for h,x in chinese_all.items() if h in weapons or h in plug_items};del chinese_all
        implementations=read(self.repo/'src/main/resources/data/destiny2mod/weapon_perks.json',{}).get('perks',[])
        implemented={str(x['inventory_hash']):x['id'] for x in implementations if x.get('inventory_hash')}
        result=[];plug_records={}
        for h,item in weapons.items():
            dp=item['displayProperties'];zh=localized.get(h,dp);sockets=[]
            categories=item.get('sockets',{}).get('socketCategories',[])
            for i,s in enumerate(item.get('sockets',{}).get('socketEntries',[])):
                ids=[s.get('singleInitialItemHash',0)];sources=[]
                for field in ('randomizedPlugSetHash','reusablePlugSetHash'):
                    if s.get(field):
                        sources.append(dict(field=field,hash=s[field]))
                        ids.extend(p['plugItemHash'] for p in plugs.get(str(s[field]),{}).get('reusablePlugItems',[]) if p.get('currentlyCanRoll',True))
                ids.extend(p['plugItemHash'] for p in s.get('reusablePlugItems',[]))
                members=[]
                for pid in dict.fromkeys(ids):
                    p=plug_items.get(str(pid),{});display=localized.get(str(pid),p.get('displayProperties',{}))
                    if not pid:continue
                    members.append(dict(hash=pid,name=display.get('name',str(pid)),description=display.get('description',''),
                        icon=p.get('displayProperties',{}).get('icon',''),category=p.get('plug',{}).get('plugCategoryIdentifier',''),
                        stats=p.get('investmentStats',[]),implementation=implemented.get(str(pid)),
                        currently_available_in_definition=bool(p)))
                for member in members:plug_records[str(member['hash'])]=json.dumps(member,ensure_ascii=False)
                sockets.append(dict(index=i,type_hash=s.get('socketTypeHash'),initial=s.get('singleInitialItemHash'),
                    source_flags=s.get('plugSources',0),visible=s.get('defaultVisible',True),sets=sources,plugs=[m['hash'] for m in members]))
            subtype=item.get('itemSubType',0);ammo=item.get('equippingBlock',{}).get('ammoType',0)
            row=dict(hash=int(h),name=zh.get('name',dp['name']),english_name=dp['name'],icon=dp.get('icon',''),
                description=zh.get('description',''),flavor=item.get('flavorText',''),type=subtype,type_name=TYPES.get(subtype,str(subtype)),
                ammo=ammo,tier=item.get('inventory',{}).get('tierType',0),element=item.get('defaultDamageType',0),
                profile='mountaintop_classic' if h=='3993415705' else None,
                bucket_hash=item.get('inventory',{}).get('bucketTypeHash'),
                stats=[dict(hash=int(k),name=stats.get(k,{}).get('displayProperties',{}).get('name',k),value=v.get('value')) for k,v in item.get('stats',{}).get('stats',{}).items()],
                investment_stats=item.get('investmentStats',[]),socket_categories=categories,sockets=sockets,
                manifest_version=version,redacted=item.get('redacted',False),
                gameplay_policy='API definitions do not implement executable perk effects or Minecraft balance')
            result.append((h,row['name'],row['english_name'],subtype,ammo,row['tier'],json.dumps(row,ensure_ascii=False)))
        with self.connect() as db:
            db.execute('DELETE FROM weapons');db.executemany('INSERT INTO weapons VALUES(?,?,?,?,?,?,?)',result)
            db.execute('DELETE FROM plugs');db.executemany('INSERT INTO plugs VALUES(?,?)',plug_records.items())
            db.execute('INSERT OR REPLACE INTO metadata VALUES(?,?)',('manifest_version',version))
        write(manifest_path,manifest);log(f'目录就绪：{len(result)} 把武器；保留原始槽位及 perk hash')
        return dict(weapons=len(result),manifest_version=version)
