"""Loopback-only workbench: local API, isolated jobs, static visual interface."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
from http.server import ThreadingHTTPServer,BaseHTTPRequestHandler
import json
import mimetypes
import os
from pathlib import Path
import secrets
import shutil
import sqlite3
import sys
import threading
import urllib.parse
from .catalog import Catalog,TYPES,read,write
from .jobs import Jobs
from .resources import source_graph,support
from tools.weapon_pipeline.weapon_capabilities import direct_route
from tools.weapon_pipeline.source_export_guards import pipeline_status

class App:
    def __init__(self,repo,state=None):
        self.repo=_project_path(Path(repo)).resolve();self.pipeline=self.repo/'tools/weapon_pipeline'
        self.state=_project_path(Path(state or self.repo/'build/weapon-workbench-v09')).resolve();self.state.mkdir(parents=True,exist_ok=True)
        legacy=_project_path(self.repo/'build/weapon-workbench-v08')
        if not legacy.exists():legacy=_project_path(self.repo/'build/weapon-workbench-v07')
        if not legacy.exists():legacy=_project_path(self.repo/'build/weapon-workbench-v06')
        if not legacy.exists():legacy=_project_path(self.repo/'build/weapon-workbench-v05')
        if not legacy.exists():legacy=_project_path(self.repo/'build/weapon-workbench-v04')
        if not legacy.exists():legacy=_project_path(self.repo/'build/weapon-workbench')
        if state is None and not (self.state/'catalog.sqlite3').exists() and (legacy/'catalog.sqlite3').exists():
            with sqlite3.connect(legacy/'catalog.sqlite3') as source, sqlite3.connect(self.state/'catalog.sqlite3') as target:
                source.backup(target)
            if (legacy/'settings.json').exists():shutil.copy2(legacy/'settings.json',self.state/'settings.json')
        self.web=_project_path(Path(__file__)).parent/'web';self.token=secrets.token_urlsafe(32)
        defaults=dict(python=sys.executable,powershell=shutil.which('pwsh') or 'pwsh',
            python_dependencies=str(_project_path(self.repo/'build/weapon-tools/python')),
            game_directory='E:/SteamLibrary/steamapps/common/Destiny 2',charm_directory='D:/download/Charm_Latest',
            output_root='E:/A1/weapons/workbench',mountaintop_source='E:/A1/weapons/mountaintop',
            oracle_directory='E:/A1/fallen/blockbench_native_animation/recipe',
            blender='E:/Blender 4.3/blender.exe',vgmstream='D:/download/Charm_Latest/ThirdParty/vgmstream/vgmstream-cli.exe',
            wwiser=str(_project_path(self.repo/'build/weapon-tools/wwiser/wwiser.py')),
            shader_library=str(_project_path(Path(os.environ.get('APPDATA','')))/'Blender Foundation/Blender/4.3/scripts/addons/D2MapImporter/blends/D2GearShader.blend'))
        self.setting_keys=set(defaults);defaults.update({k:v for k,v in read(self.state/'settings.json',{}).items() if k in defaults})
        self.settings=defaults;write(self.state/'settings.json',defaults)
        self.catalog=Catalog(self.repo,self.state);self.jobs=Jobs(self)

    def save_settings(self,values):
        with self.jobs.lock:
            if any(r['status'] in ('running','queued') for r in self.jobs.rows.values()):raise ValueError('请等待任务完成后更改路径')
        if not isinstance(values,dict) or set(values)-self.setting_keys:raise ValueError('未知设置')
        if any(not isinstance(v,str) or not v.strip() or len(v)>2048 for v in values.values()):raise ValueError('设置必须是有效路径')
        self.settings.update(values);write(self.state/'settings.json',self.settings)

    def health(self):
        return dict(catalog=self.catalog.status(),dependencies=[dict(name=k,path=v,exists=_project_path(Path(v)).exists()) for k,v in self.settings.items()],
                    types=TYPES,repo=str(self.repo),output_root=self.settings['output_root'],version='0.13.0',
                    pipeline=pipeline_status(),boundary=pipeline_status()['reason'])

    def artifact_root(self,ident):
        root=self.jobs.root(ident);latest=read(_project_path(root/'latest.json'),{})
        if latest.get('root'):
            candidate=_project_path(Path(latest['root'])).resolve()
            if candidate.is_relative_to(root.resolve()):return candidate,latest.get('id','mountaintop'),True
        # No fallback to the original Mountaintop project. Historical outputs
        # remain available only through their explicit, owned latest pointer.
        return root,'weapon_'+str(int(ident)),False

    def native_profile(self,source):
        from tools.weapon_pipeline.native_family import match
        return match(source)

    def detail(self,ident):
        item=self.catalog.get(ident);root,slug,generated=self.artifact_root(ident)
        item['support']=support(item,self.settings['mountaintop_source'])
        graph=read(_project_path(root/'resource_graph.json')) or read(self.jobs.root(ident)/'resource_graph.json')
        if not graph and (_project_path(root/'source/catalog.json')).exists():graph=source_graph(root)
        item['graph']=graph
        geo=_project_path(root/'converted/geo_models/gun'/f'{slug}_geo.json');anims=_project_path(root/'converted/animations'/f'{slug}.animation.json')
        if not anims.exists():anims=_project_path(root/'converted/animations'/f'{slug}_native.animation.json')
        animations=read(anims,{}).get('animations',{})
        item['preview']=dict(available=geo.exists(),generated=generated,root=str(root),
            animations=[dict(name=k,length=v.get('animation_length',0),loop=v.get('loop',False),bones=len(v.get('bones',{})),
                             sound_events=len(v.get('sound_effects',{}))) for k,v in animations.items()],
            textures=[k for k in ['color','normal','specular','roughness','metal','emission'] if self.artifact(ident,k,required=False)])
        latest=read(self.jobs.root(ident)/'latest.json',{})
        item['can_install']=(latest.get('profile')=='mountaintop_classic' and latest.get('resource_validation',{}).get('ready',False)) or bool(latest.get('base_combat_package'))
        item['grenade_package']=read(_project_path(root/'converted/grenade_package.json'))
        item['direct_export_report']=read(_project_path(root/'direct_export_report.json'))
        if item.get('type')==23:
            from tools.weapon_pipeline.grenade_family import classify
            item['grenade_family']=classify(item)
        item['can_materials']=generated and not bool(item.get('profile'))
        item['native_family']=self.native_profile(_project_path(root/'source')) if generated else None
        item['can_native']=item['can_materials'] and bool(item['native_family'])
        item['material_report']=read(_project_path(root/'converted/material_report.json'))
        item['runtime_report']=read(_project_path(root/'converted/native_runtime_report.json'))
        item['can_actions']=item['can_native'] and (_project_path(root/'converted/native_family.json')).exists()
        item['can_audio']=item['can_actions'] and bool(item['runtime_report'])
        item['animation_audio_report']=read(_project_path(root/'converted/native_audio_report.json'))
        if not item.get('profile'):
            caps=item['support']['capabilities']
            if item['native_family']:
                caps[2].update(state='conditional',detail='结构匹配 '+item['native_family']['id']+'；可生成原始动画及手臂预览，尚未绑定独立玩法')
            if item['can_materials']:
                caps[3].update(state='conditional',detail='支持普通 PlayerGear 六通道烘焙；透明/特殊 shader 保留源贴图并单独报告')
            if item['runtime_report']:
                caps[5].update(state='conditional',detail='已生成原始选择条件与公共 Java 播放配置；独立武器玩法、光学和声音绑定尚未完成')
            item['support']['note']='全新直出按本武器资源生成模型、源玩家动作和公共 Java 播放配置；未支持的动作组合、挂点、音频和弹体会单独报告。'
        item['audio_bound']=bool(self.artifact(ident,'audio',required=False))
        source_latest=read(self.jobs.root(ident)/'latest_source.json',{})
        source_root=_project_path(Path(source_latest['root'])) if source_latest.get('root') else None
        item['source_motion_report']=read(source_root/'converted/source_motion_report.json') if source_root else None
        item['player_motion_report']=read(source_root/'converted/player_motion_report.json') if source_root else None
        item['player_audio_report']=read(source_root/'converted/player_audio_report.json') if source_root else None
        item['player_assembly_report']=read(source_root/'converted/player_assembly_report.json') if source_root else None
        item['source_player_runtime_report']=read(source_root/'converted/source_player_runtime_report.json') if source_root else None
        item['source_weapon_package']=read(source_root/'converted/source_weapon_package.json') if source_root else None
        item['can_source_package']=bool(read(self.jobs.root(ident)/'latest_source_runtime.json',{}).get('mc_scheduler_ready')) and bool(direct_route(item))
        item['direct_route']=direct_route(item)
        item['can_direct']=bool(item['direct_route'])
        reticle_latest=read(self.jobs.root(ident)/'latest_reticles.json',{})
        reticle_root=_project_path(Path(reticle_latest['root'])) if reticle_latest.get('root') else source_root
        if reticle_root and not reticle_root.resolve().is_relative_to(self.jobs.root(ident).resolve()):raise ValueError('准星产物路径越界')
        item['reticle_report']=read(reticle_root/'converted/reticles.json') if reticle_root else None
        item['reticle_pack']=read(self.jobs.root(ident)/'latest_reticle_pack.json',{})
        item['source_action_library_report']=read(source_root/'converted/source_action_library_report.json') if source_root else None
        item['hud_program_links']=read(source_root/'converted/hud_program_links.json') if source_root else None
        if item['source_motion_report']:
            report=item['source_motion_report']
            item['support']['capabilities'][2].update(state='conditional',detail=f"已按源数据转换 {report['clips']} 段武器部件动画；尚未包含玩家手臂")
        item['pipeline']=pipeline_status()
        for key in ('can_install','can_native','can_actions','can_audio','can_source_package','can_direct'):
            item[key]=False
        item['support']['can_rebuild']=False
        item['support']['complete_conversion_supported']=False
        item['support']['note']=item['pipeline']['reason']
        for index in (2,5):
            item['support']['capabilities'][index].update(state='missing',detail=item['pipeline']['reason'])
        item['historical_artifacts']=bool(latest or source_latest)
        item['latest']=latest;return item

    def artifact(self,ident,kind,required=True):
        root,slug,_=self.artifact_root(ident);out=_project_path(root/'converted')
        if kind.startswith('source_'):
            latest=read(self.jobs.root(ident)/'latest_source.json',{})
            if kind.startswith('source_reticle'):
                latest=read(self.jobs.root(ident)/'latest_reticles.json',{}) or latest
            if latest.get('root'):
                root=_project_path(Path(latest['root'])).resolve();slug=latest['id'];out=_project_path(root/'converted')
                if not root.is_relative_to(self.jobs.root(ident).resolve()):raise ValueError('产物路径越界')
        table=dict(model=out/'geo_models/gun'/f'{slug}_geo.json',animation=out/'animations'/f'{slug}.animation.json',
                   bbmodel=out/f'{slug}_native.bbmodel',color=out/'textures/gun/uv'/f'{slug}.png',
                   normal=out/'textures/gun/uv'/f'{slug}_n.png',specular=out/'textures/gun/uv'/f'{slug}_s.png',
                   roughness=out/'textures/gun/uv'/f'{slug}_r.png',metal=out/'textures/gun/uv'/f'{slug}_m.png',
                   emission=out/'textures/gun/uv'/f'{slug}_emission.png',audio=out/'native'/f'{slug}_audio_runtime.json',
                   audio_timeline=out/'native_audio_report.json',grenade_package=out/'grenade_package.json',grenade_pipeline=out/'grenade_pipeline_report.json',
                   source_report=out/'source_motion_report.json',source_graph=out/'source_motion_discovery.json',
                   source_bbmodel=out/f'{slug}_native.bbmodel',source_animation=out/'animations'/f'{slug}_native.animation.json',
                   source_selectors=out/'native'/f'{slug}_owned_selectors.json')
        table.update(source_player_report=out/'player_motion_report.json',source_player_graph=out/'player_motion_discovery.json',
                     source_player_selectors=out/'native'/f'{slug}_player_selectors.json',
                     source_player_animation=out/'animations'/f'{slug}_player.animation.json',
                     source_player_audio=out/'player_audio_report.json',source_player_rig=out/'native'/f'{slug}_player_rig.json')
        table.update(source_assembly_report=out/'player_assembly_report.json',
                     source_runtime_report=out/'source_player_runtime_report.json',
                     source_package_report=out/'source_weapon_package.json',
                     source_mounts=out/'first_person/native'/f'{slug}_mounts.json',
                     source_weapon_audio=out/'source_weapon_audio_report.json',
                     source_runtime=out/'first_person/native'/f'{slug}_runtime.json',
                     source_runtime_animation=out/'first_person/animations'/f'{slug}.animation.json',
                     source_action_library_report=out/'source_action_library_report.json',
                     source_action_library=out/'first_person/native'/f'{slug}_action_library.json',
                     source_action_cases=out/'first_person/native'/f'{slug}_action_cases.json',
                     source_reticles=out/'reticles.json',source_reticle_preview=out/'reticles.preview.html',
                     source_reticle_materials=out/'reticles.mc_materials.json',
                     source_reticle_display=out/'reticles.mc_display.json',
                     source_hud_programs=out/'hud_program_links.json',
                     source_assembly_bbmodel=out/'first_person'/f'{slug}_native.bbmodel',
                     source_assembly_animation=out/'first_person/animations'/f'{slug}_native.animation.json',
                     source_assembly_model=out/'first_person/geo_models/gun'/f'{slug}_geo.json')
        table['direct_export_report']=_project_path(root/'direct_export_report.json')
        p=table.get(kind)
        if kind=='animation' and p and not p.exists():p=out/'animations'/f'{slug}_native.animation.json'
        if kind=='color' and p and not p.exists():p=out/'textures'/f'{slug}_albedo.png'
        if not p or not p.is_file():
            if required:raise FileNotFoundError('该产物尚未生成')
            return None
        if not p.resolve().is_relative_to(root.resolve()):raise ValueError('产物路径越界')
        return p

    def shared_texture(self,name):
        # Only content-addressed PNGs in the configured shared store are served.
        import re
        if not re.fullmatch(r'[0-9a-f]{64}\.png',name):raise ValueError('共享贴图标识无效')
        root=(_project_path(Path(self.settings['output_root']))/'_shared/assets/destiny2_shared/textures/by_content').resolve()
        path=(_project_path(root/name)).resolve()
        if not path.is_relative_to(root) or not path.is_file():raise FileNotFoundError('共享贴图不存在')
        return path

class Handler(BaseHTTPRequestHandler):
    def log_message(self,format,*args):pass
    @property
    def app(self):return self.server.app
    def send_json(self,value,status=200):
        data=json.dumps(value,ensure_ascii=False).encode();self.send_response(status)
        self.send_header('Content-Type','application/json; charset=utf-8');self.send_header('Cache-Control','no-store')
        self.send_header('Content-Length',len(data));self.end_headers();self.wfile.write(data)
    def host_ok(self):return self.headers.get('Host') in (f'127.0.0.1:{self.server.server_port}',f'localhost:{self.server.server_port}')
    def send_file(self,path):
        self.send_response(200);self.send_header('Content-Type',mimetypes.guess_type(path.name)[0] or 'application/octet-stream')
        self.send_header('Content-Length',path.stat().st_size);self.send_header('Cache-Control','no-cache')
        self.send_header('X-Content-Type-Options','nosniff');self.end_headers()
        with path.open('rb') as f:shutil.copyfileobj(f,self.wfile)
    def do_GET(self):
        if not self.host_ok():return self.send_json({'error':'Invalid local host'},403)
        try:
            u=urllib.parse.urlsplit(self.path);q={k:v[-1] for k,v in urllib.parse.parse_qs(u.query).items()};parts=u.path.strip('/').split('/')
            if u.path=='/api/bootstrap':return self.send_json(dict(token=self.app.token,settings=self.app.settings,**self.app.health()))
            if u.path=='/api/health':return self.send_json(self.app.health())
            if u.path=='/api/weapons':return self.send_json(self.app.catalog.search(q.get('q',''),q.get('type',0),q.get('offset',0)))
            if u.path=='/api/jobs':return self.send_json(self.app.jobs.list())
            if len(parts)==3 and parts[:2]==['api','weapons']:return self.send_json(self.app.detail(int(parts[2])))
            if len(parts)==4 and parts[0]=='api' and parts[1]=='artifacts':return self.send_file(self.app.artifact(int(parts[2]),parts[3]))
            if len(parts)==3 and parts[:2]==['api','shared']:return self.send_file(self.app.shared_texture(parts[2]))
            if len(parts)==4 and parts[:2]==['api','jobs'] and parts[3]=='log':
                if parts[2] not in self.app.jobs.rows:raise FileNotFoundError('任务不存在')
                return self.send_file(self.app.jobs.directory/(parts[2]+'.log'))
            if u.path.startswith('/api/'):raise FileNotFoundError('API 不存在')
            path=(self.app.web/('index.html' if u.path=='/' else urllib.parse.unquote(u.path.lstrip('/')))).resolve()
            if not path.is_relative_to(self.app.web.resolve()) or not path.is_file():raise FileNotFoundError('文件不存在')
            return self.send_file(path)
        except (ValueError,FileNotFoundError) as e:self.send_json({'error':str(e)},404)
        except (BrokenPipeError,ConnectionResetError):pass
        except Exception as e:self.send_json({'error':type(e).__name__+': '+str(e)},500)
    def do_POST(self):
        origin=self.headers.get('Origin')
        if not self.host_ok() or self.headers.get('X-Workbench-Token')!=self.app.token or (origin and origin not in
            (f'http://127.0.0.1:{self.server.server_port}',f'http://localhost:{self.server.server_port}')):
            return self.send_json({'error':'本地会话验证失败'},403)
        try:
            size=int(self.headers.get('Content-Length',0))
            if size>16384:raise ValueError('请求过大')
            body=json.loads(self.rfile.read(size) or '{}')
            if not isinstance(body,dict):raise ValueError('请求必须是 JSON 对象')
            if self.path=='/api/jobs':return self.send_json(self.app.jobs.submit(body['kind'],body.get('weapon')),202)
            if self.path=='/api/cancel':self.app.jobs.cancel(body['id']);return self.send_json({'ok':True})
            if self.path=='/api/settings':self.app.save_settings(body);return self.send_json({'ok':True})
            raise ValueError('未知操作')
        except (ValueError,KeyError,NotImplementedError) as e:self.send_json({'error':str(e)},400)
        except Exception as e:self.send_json({'error':type(e).__name__+': '+str(e)},500)

def main():
    p=argparse.ArgumentParser();p.add_argument('--repo',type=Path,default=_project_path(Path(__file__)).resolve().parents[2]);p.add_argument('--port',type=int,default=8774)
    p.add_argument('--state',type=Path);p.add_argument('--no-index',action='store_true');args=p.parse_args()
    app=App(args.repo,args.state);server=ThreadingHTTPServer(('127.0.0.1',args.port),Handler);server.app=app
    write(app.state/'server.json',dict(pid=os.getpid(),port=server.server_port,url=f'http://127.0.0.1:{server.server_port}'))
    if not args.no_index and not app.catalog.status()['count']:app.jobs.submit('catalog')
    print(f'Weapon Workbench http://127.0.0.1:{server.server_port}',flush=True)
    try:server.serve_forever()
    except KeyboardInterrupt:pass
    finally:server.server_close()

if __name__=='__main__':main()
