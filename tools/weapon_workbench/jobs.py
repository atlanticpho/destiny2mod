"""Persistent serial conversion jobs with stage logs and process-tree cancellation."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path, WORKSPACE_ROOT
from artifact_store import ArtifactStore
from managed_research import reserve_backup,finish_backup,snapshot_copy
import concurrent.futures
import json
import os
from pathlib import Path
import shutil
import subprocess
import threading
import time
import uuid
from .catalog import read,write
from .resources import write_graph
from tools.weapon_pipeline.weapon_capabilities import direct_route
from tools.weapon_pipeline.source_export_guards import require_legacy_export_safe, require_current_pose_decoder, RETIRED_JOB_KINDS, POSE_JOB_KINDS

class Cancelled(Exception):pass

RETIRED_JOBS=RETIRED_JOB_KINDS

def require_current_job(kind):
    if kind in RETIRED_JOBS:
        require_legacy_export_safe(None,None,operation=kind)

def require_current_pose_job(kind):
    if kind in POSE_JOB_KINDS:
        require_current_pose_decoder()

def needs_audio_upgrade(report):
    return report.get('adapter_revision',0)<2

class Jobs:
    def __init__(self, app):
        self.app=app;self.directory=app.state/'jobs';self.directory.mkdir(parents=True,exist_ok=True)
        self.pool=concurrent.futures.ThreadPoolExecutor(max_workers=1,thread_name_prefix='weapon-worker')
        self.lock=threading.RLock();self.rows={};self.cancelled=set();self.processes={}
        for p in self.directory.glob('*.json'):
            row=read(p)
            if row['status'] in ('queued','running'):row.update(status='interrupted',stage='服务重启，任务未完成');write(p,row)
            self.rows[row['id']]=row

    def save(self,row):write(self.directory/(row['id']+'.json'),row)
    def list(self):
        with self.lock:return sorted((dict(x) for x in self.rows.values()),key=lambda x:x['created'],reverse=True)[:100]
    def submit(self,kind,ident=None):
        require_current_job(kind)
        require_current_pose_job(kind)
        if kind not in ('catalog','refresh','analyze','assets','source','source_actions','source_runtime','source_package','reticles','reticle_pack','materials','native','actions','audio','grenade','direct','rebuild','install_build'):raise ValueError('未知任务')
        if kind not in ('catalog','refresh'):
            item=self.app.catalog.get(ident)
            if kind=='source_package':
                if not direct_route(item):raise ValueError('当前源整枪接入不支持此发射机制')
                latest=read(self.root(ident)/'latest_source_runtime.json',{})
                if not latest.get('mc_scheduler_ready'):raise ValueError('请先补全玩家动作与 Java 调度')
            if kind=='reticle_pack':
                latest=read(self.root(ident)/'latest_reticles.json',{}) or read(self.root(ident)/'latest_source.json',{})
                if not latest.get('root'):raise ValueError('请先提取与转换准星')
                work=_project_path(Path(latest['root'])).resolve()
                if not work.is_relative_to(self.root(ident).resolve()):raise ValueError('准星目录越界')
                if not read(work/'converted/reticles.json',{}).get('mc_projection_ready'):raise ValueError('准星投影尚未就绪')
            if kind in ('source_actions','source_runtime'):
                latest=read(self.root(ident)/'latest_source.json',{})
                if not latest.get('root'):raise ValueError('请先按原数据转换以获得玩家动作表')
                work=_project_path(Path(latest['root'])).resolve()
                if not work.is_relative_to(self.root(ident).resolve()):raise ValueError('源动作目录越界')
                if not (work/'converted/player_assembly_report.json').exists():raise ValueError('玩家动作组合报告尚未生成')
            if kind=='rebuild' and item.get('profile')!='mountaintop_classic':
                raise ValueError('尚未支持这把武器的完整转换；可使用分析或基础资源导出')
            if kind=='grenade' and item.get('type')!=23:raise ValueError('榴弹通用流程仅支持 API 榴弹类型')
            if kind=='direct' and not direct_route(item):raise ValueError('此武器的弹药／发射类型尚未接入通用整枪流程；类型准入后仍需验证本武器的原始资源与机制')
            if kind=='install_build' and item.get('profile')!='mountaintop_classic':
                latest=read(self.root(ident)/'latest.json',{})
                if not latest.get('base_combat_package'):raise ValueError('请先生成榴弹基础战斗包')
            if kind in ('materials','native','actions','audio'):
                latest=read(self.root(ident)/'latest.json',{})
                if not latest.get('root'):raise ValueError('请先导出基础资源')
                if latest.get('profile')=='mountaintop_classic':raise ValueError('经典山巅请使用完整重建，以保留专用光学材质和运行绑定')
                if kind=='native' and not self.app.native_profile(_project_path(Path(latest['root']))/'source'):
                    raise ValueError('尚无匹配此原始机构和完整骨架的动画适配器')
                if kind=='actions' and not (_project_path(Path(latest['root']))/'converted/native_family.json').exists():
                    raise ValueError('请先完成对应家族的原始动画转换')
                if kind=='audio' and not (_project_path(Path(latest['root']))/'converted/native_runtime_report.json').exists():
                    raise ValueError('请先生成 Java 播放配置，以核对动作别名和源动画')
        with self.lock:
            if any(r['status'] in ('queued','running') and r['kind']==kind and r.get('weapon')==ident for r in self.rows.values()):
                raise ValueError('相同任务已经在队列中')
            row=dict(id=uuid.uuid4().hex[:12],kind=kind,weapon=ident,status='queued',stage='等待执行',created=time.time(),logs=[],result=None)
            self.rows[row['id']]=row;self.save(row);self.pool.submit(self.run,row['id']);return dict(row)

    def log(self,job,message):
        with self.lock:
            row=self.rows[job];line=str(message).rstrip()
            if not line:return
            with (self.directory/(job+'.log')).open('a',encoding='utf-8') as f:f.write(line+'\n')
            row['logs']=(row['logs']+[line])[-100:];self.save(row)

    def check(self,job):
        if job in self.cancelled:raise Cancelled()

    def cancel(self,job):
        with self.lock:
            row=self.rows.get(job)
            if not row:raise ValueError('任务不存在')
            if row['status'] not in ('queued','running'):return
            self.cancelled.add(job);proc=self.processes.get(job)
            if proc and proc.poll() is None:
                if os.name=='nt':subprocess.run(['taskkill','/PID',str(proc.pid),'/T','/F'],capture_output=True,creationflags=subprocess.CREATE_NO_WINDOW)
                else:proc.terminate()

    def stage(self,job,name):
        self.check(job)
        with self.lock:self.rows[job]['stage']=name;self.save(self.rows[job])
        self.log(job,'\n['+name+']')

    def command(self,job,args,cwd=None):
        self.check(job);env=os.environ.copy();env['PYTHONPATH']=self.app.settings['python_dependencies'];env['PYTHONIOENCODING']='utf-8'
        with subprocess.Popen(list(map(str,args)),cwd=cwd or self.app.repo,env=env,stdout=subprocess.PIPE,stderr=subprocess.STDOUT,
            text=True,encoding='utf-8',errors='replace',creationflags=subprocess.CREATE_NO_WINDOW if os.name=='nt' else 0) as proc:
            with self.lock:self.processes[job]=proc
            for line in proc.stdout:self.log(job,line)
            code=proc.wait()
        with self.lock:self.processes.pop(job,None)
        self.check(job)
        if code:raise RuntimeError(f'阶段命令退出码 {code}；详见日志')

    def py(self,job,name,*args):self.command(job,[self.app.settings['python'],self.app.pipeline/name,*args])
    def bridge(self,job,action,source,ident):
        s=self.app.settings
        self.command(job,[s['powershell'],'-NoProfile','-File',self.app.pipeline/'charm_bridge.ps1','-Action',action,
            '-InventoryHash',str(ident),'-GameDirectory',s['game_directory'],'-CharmDirectory',s['charm_directory'],'-OutputDirectory',source])

    def root(self,ident):return _project_path(Path(self.app.settings['output_root']))/str(int(ident))

    def run(self,job):
        row=self.rows[job]
        reservation=None
        try:
            require_current_job(row['kind'])
            require_current_pose_job(row['kind'])
            self.stage(job,'启动');row['status']='running';self.save(row)
            kind=row['kind'];ident=row['weapon'];result={}
            if kind in ('catalog','refresh'):
                result=self.app.catalog.sync(lambda m:(self.check(job),self.log(job,m)),refresh=kind=='refresh')
            else:
                item=self.app.catalog.get(ident);root=self.root(ident);root.mkdir(parents=True,exist_ok=True)
                if kind not in ('source_actions','install_build') and root.resolve().is_relative_to(WORKSPACE_ROOT.resolve()):
                    store=ArtifactStore()
                    dependencies=[_project_path(Path(v['root'])) for p in root.glob('latest*.json') if isinstance(v:=read(p,{}),dict) and v.get('root')]
                    store.depend_on(dependencies)
                    reservation=(store,store.reserve('workbench-'+str(ident),[_project_path(root/'runs'/job)]))
                write(_project_path(root/'api_inventory.json'),item)
                if kind=='analyze':
                    self.stage(job,'解析本地武器目录与资源入口')
                    work=_project_path(root/'runs'/job)
                    self.bridge(job,'catalog',work/'source',ident)
                    result=write_graph(work)
                    # The current graph contains only this extraction. An old
                    # named profile is not evidence for the current resource.
                    write(_project_path(root/'resource_graph.json'),result)
                    result=dict(nodes=len(result['nodes']),edges=len(result['edges']),root=str(work),stage='catalog_links',
                                note='入口解析完成；完整动作链支持情况见适配器状态')
                elif kind=='assets':
                    self.stage(job,'从本地包提取模型、染色与音频')
                    # Each export is isolated; failed extraction never replaces the last result.
                    work=_project_path(root/'runs'/job);source=work/'source'
                    self.bridge(job,'extract',source,ident)
                    self.stage(job,'刚性 mesh 与关联音频转换')
                    self.py(job,'convert.py',source,work/'converted','--weapon','weapon_'+str(ident),'--model-scale','38',
                            '--audio','--vgmstream',self.app.settings['vgmstream'],'--dependency-path',self.app.settings['python_dependencies'])
                    graph=write_graph(work)
                    result=dict(root=str(work),id='weapon_'+str(ident),asset_only=True,playable=False,
                                nodes=len(graph['nodes']),edges=len(graph['edges']),note='基础资源导出，尚未绑定动作、完整材质及玩法')
                    write(_project_path(root/'latest_assets.json'),result)
                    # A later basic export must not hide a completed full conversion.
                    if not read(_project_path(root/'latest.json'),{}).get('profile'):
                        write(_project_path(root/'latest.json'),result)
                elif kind=='source':result=self.source_convert(job,root,item)
                elif kind=='source_runtime':result=self.source_runtime(job,root,item)
                elif kind=='source_package':result=self.source_package(job,root,item)
                elif kind=='reticle_pack':
                    work=_project_path(root/'runs'/job)
                    self.source_reticles(job,work,item)
                    output=_project_path(root/'runs'/job/'resourcepack')
                    self.stage(job,'按源 inventory 匹配已安装武器，生成准星文件夹资源包')
                    self.py(job,'reticle_pack.py',work/'converted','--resources',self.app.repo/'src/main/resources',
                        '--shared-root',_project_path(Path(self.app.settings['output_root']))/'_shared','--output',output)
                    report=read(output/'reticle_pack_report.json')
                    result=dict(root=str(output),id='weapon_'+str(ident),reticle_pack=True,folder_pack=True,
                        displays=len(report['displays']),unique_textures=report['unique_textures'],
                        note='文件夹资源包已生成，可放入 Minecraft resourcepacks 启用；尚未客户端验收')
                    self.check(job);write(_project_path(root/'latest_reticle_pack.json'),result)
                elif kind=='reticles':
                    work=_project_path(root/'runs'/job)
                    self.source_reticles(job,work,item)
                    report=read(work/'converted/reticles.json')
                    result=dict(root=str(work),id='weapon_'+str(ident),reticles=True,
                        mc_projection_ready=report['mc_projection_ready'],projected_layers=report['projected_layers'],
                        unique_textures=report['unique_textures'],native_optics_recovered=False,
                        note='准星源资源与 MC 投影片段已生成；原版 HUD 状态与光学遮挡见报告')
                    self.check(job)
                    write(_project_path(root/'latest_reticles.json'),result)
                elif kind=='source_actions':
                    latest=read(_project_path(root/'latest_source.json'));work=_project_path(Path(latest['root']));slug=latest['id']
                    self.stage(job,'从现有原数据重新生成动作选择库，不重解模型和动画')
                    self.py(job,'source_action_library.py',work,'--weapon',slug)
                    report=read(work/'converted/source_action_library_report.json')
                    result=dict(root=str(work),id=slug,source_action_library=True,action_count=report['action_count'],
                        branch_counts=report['branch_counts'],playable=False,complete_conversion=False,
                        note='通用源动作选择库已生成；运行输入、共享叠加层和事件调度仍以报告为准')
                elif kind=='grenade':result=self.grenade(job,root,item)
                elif kind=='direct':result=self.direct(job,root,item)
                elif kind=='rebuild':result=self.rebuild(job,root,item)
                elif kind in ('materials','native','actions','audio'):result=self.generalize(job,root,kind)
                elif kind=='install_build':result=self.install(job,root) if item.get('profile')=='mountaintop_classic' else self.install_grenade(job,root,item)
            self.check(job)
            if reservation:
                reservation[0].complete(reservation[1],disposable=False)
            with self.lock:row.update(status='completed',stage='完成',result=result,finished=time.time());self.save(row)
        except Cancelled:
            with self.lock:row.update(status='cancelled',stage='已取消',finished=time.time());self.save(row)
        except Exception as e:
            self.log(job,type(e).__name__+': '+str(e))
            with self.lock:row.update(status='failed',failed_stage=row['stage'],stage='失败：'+row['stage'],error=str(e),finished=time.time());self.save(row)

    def inspect_source_sockets(self,job,work,slug):
        s=self.app.settings
        self.stage(job,'烘焙和动画采样前检查原始枪口挂点归属')
        self.py(job,'source_mounts.py',work,'--weapon',slug,'--inspect-only','--extract-owners',
            '--game',s['game_directory'],'--charm',s['charm_directory'],'--powershell',s['powershell'])

    def source_convert(self,job,root,item,*,fresh=False,publish=True,strict=False,resume_prepare=False):
        require_current_pose_decoder()
        s=self.app.settings;work=_project_path(root/'runs'/job);slug='weapon_'+str(item['hash'])
        prior=read(_project_path(root/'latest.json'),{});prior_root=_project_path(Path(prior['root'])) if prior.get('root') else None
        self.stage(job,'从本武器原始资源建立转换目录')
        if resume_prepare:
            catalog=read(work/'source/catalog.json',{})
            saved=read(work/'api_inventory.json',{})
            if (not fresh or catalog.get('strategy')!='DESTINY2_LATEST'
                or [r.get('inventory_hash') for r in catalog.get('items',[])]!=[item['hash']]
                or saved.get('hash')!=item['hash'] or saved.get('manifest_version')!=item.get('manifest_version')):
                raise ValueError('本次原始资源续跑身份或 API 版本不匹配')
        else:
            # A prior latest.json pointer is history, never admission for new
            # output. New jobs extract the configured current game resources.
            self.bridge(job,'extract',work/'source',item['hash'])
        write(work/'api_inventory.json',item)
        if strict:
            # Layer discovery now consumes the selected source firing lifecycle.
            # Its named translation tables must exist on a fresh run as well as
            # on resumes; otherwise every new gun fails before material baking.
            self.ensure_gameplay_inputs(job,work)
            self.stage(job,'先检查本武器玩家动作与奔跑层的源结构支持情况')
            self.py(job,'player_motion.py',work,'--weapon',slug,'--oracle-directory',s['oracle_directory'],
                '--game',s['game_directory'],'--charm',s['charm_directory'],'--powershell',s['powershell'])
            self.py(job,'source_player_layers.py',work,'--weapon',slug,'--inspect-only','--cache',s['output_root'],
                '--oracle',s['oracle_directory'],'--game',s['game_directory'],'--charm',s['charm_directory'],
                '--powershell',s['powershell'])
        self.stage(job,'按实际骨骼和网格生成模型')
        self.py(job,'convert.py',work/'source',work/'converted','--weapon',slug,'--model-scale','38',
            '--audio','--vgmstream',s['vgmstream'],'--dependency-path',s['python_dependencies'])
        if strict:self.inspect_source_sockets(job,work,slug)
        self.source_materials(job,work,slug)
        self.source_reticles(job,work,item)
        self.stage(job,'解读武器自身动作表、动画库、控制骨架并转换')
        self.py(job,'source_motion.py',work,'--weapon',slug,'--oracle-directory',s['oracle_directory'],
            '--game',s['game_directory'],'--charm',s['charm_directory'],'--powershell',s['powershell'],
            *(['--allow-player-owned-motion'] if strict else []))
        self.stage(job,'沿原始具名字段提取普通／机瞄准星与内容覆盖资源')
        self.py(job,'hud_program_links.py',work,'--extract-missing','--game',s['game_directory'],
            '--charm',s['charm_directory'],'--powershell',s['powershell'],
            '--shared-textures',_project_path(Path(s['output_root']))/'_shared')
        self.stage(job,'按原片段标记绑定本武器声音；保留未解析事件')
        self.py(job,'bind_native_audio.py',work,'--weapon',slug,'--timeline-only','--wwiser',s['wwiser'],
            '--vgmstream',s['vgmstream'],'--game',s['game_directory'],'--charm',s['charm_directory'],'--powershell',s['powershell'])
        self.stage(job,'沿武器原始引用读取第一人称骨架、动作表并解码')
        self.py(job,'player_motion.py',work,'--weapon',slug,'--decode','--oracle-directory',s['oracle_directory'],
            '--game',s['game_directory'],'--charm',s['charm_directory'],'--powershell',s['powershell'],
            *(['--local-source'] if strict else []))
        self.complete_source_player(job,work,slug,strict=strict)
        graph=write_graph(work);report=read(work/'converted/source_motion_report.json')
        material=read(work/'converted/material_report.json');audio=read(work/'converted/native_audio_report.json')
        player=read(work/'converted/player_motion_report.json');player_audio=read(work/'converted/player_audio_report.json')
        assembly=read(work/'converted/player_assembly_report.json')
        action_library=read(work/'converted/source_action_library_report.json')
        runtime=read(work/'converted/source_player_runtime_report.json',{})
        report.update(material_conversion=True,audio_decoded=True,source_timeline_checked=True,
            player_resource_chain=True,player_clips=player['decoded_clips'],
            player_assembly_clips=assembly['clips'],mc_arm_proxies=assembly['mc_arm_proxies'],
            material_complete=material['complete'],bound_sound_markers=audio['bound_markers']+player_audio['bound_markers'],
            source_action_library=True,source_action_branch_counts=action_library['branch_counts'],
            mc_scheduler_ready=runtime.get('mc_scheduler_ready',False),
            remaining=[*runtime.get('remaining',[]),'original opaque input assignment and unsupported action/layer branches','ADS placement and in-game hand/camera validation',
                       *([assembly.get('reason','player assembly incomplete')] if not assembly['mc_arm_proxies'] else []),'runtime audio perspective/environment and shot events',
                       'special material shaders' if not material['complete'] else 'in-game material visual validation',
                       'gameplay and full installation'])
        write(work/'converted/source_motion_report.json',report)
        result=dict(root=str(work),id=slug,asset_only=True,playable=False,source_driven=True,
            source_runtime=bool(runtime.get('mc_scheduler_ready')),mc_scheduler_ready=bool(runtime.get('mc_scheduler_ready')),
            native_motion=True,material_conversion=True,animation_audio=True,source_action_library=True,complete_conversion=False,clips=report['clips'],actions=report['actions'],
            nodes=len(graph['nodes']),edges=len(graph['edges']),
            note='模型、部件/玩家源动作、材质/LabPBR及声音标记已处理；双臂组合状态见报告，共享叠加层与完整游戏接入尚未完成')
        if strict and not result['mc_scheduler_ready']:raise ValueError('通用玩家调度未就绪，保留失败产物，不安装')
        if publish:
            write(_project_path(root/'latest_source.json'),result)
            if result['mc_scheduler_ready']:write(_project_path(root/'latest_source_runtime.json'),result)
            write(_project_path(root/'latest_reticles.json'),dict(root=str(work),id=slug))
        # Keep an already playable package selected. Source previews are separate outputs.
        if publish and not (prior.get('playable') or prior.get('base_combat_package') or prior.get('profile')):write(_project_path(root/'latest.json'),result)
        return result

    def complete_source_player(self,job,work,slug,*,strict=True):
        require_current_pose_decoder()
        s=self.app.settings;optional=[] if strict else ['--allow-incomplete']
        self.ensure_gameplay_inputs(job,work)
        self.source_shared_layers(job,work,slug,allow_incomplete=not strict)
        self.stage(job,'将第一人称原始声音标记接入玩家动作文件')
        self.py(job,'bind_native_audio.py',work,'--weapon',slug,'--timeline-only','--motion-owner','player',
            '--wwiser',s['wwiser'],'--vgmstream',s['vgmstream'],'--game',s['game_directory'],
            '--charm',s['charm_directory'],'--powershell',s['powershell'])
        self.source_ads(job,work,slug)
        self.stage(job,'按原始骨骼映射组合枪体、相机及双手预览')
        self.py(job,'assemble_source_player.py',work,'--weapon',slug,'--oracle-directory',s['oracle_directory'],*optional)
        self.stage(job,'生成通用原始动作选择库，保留运行条件与未完成片段')
        self.py(job,'source_action_library.py',work,'--weapon',slug)
        self.py(job,'source_player_runtime.py',work,'--weapon',slug,*optional)

    def ensure_gameplay_inputs(self,job,work):
        s=self.app.settings
        self.stage(job,'读取原始属性分组与装填常量，供动作调度绑定')
        self.py(job,'source_gameplay.py',work,'--game',s['game_directory'],
            '--charm',s['charm_directory'],'--powershell',s['powershell'])
        self.py(job,'source_camera_globals.py',work,'--game',s['game_directory'],
            '--charm',s['charm_directory'],'--powershell',s['powershell'])

    def source_ads(self,job,work,slug,*,bind=False,check_only=False,converted_directory=None):
        """Every resume path retains original ADS dispatch and its holding basis."""
        require_current_pose_decoder()
        self.stage(job,'核对并补齐原版瞄准射击及现有持枪参考系')
        flags=(['--bind'] if bind else [])+(['--check-only'] if check_only else [])
        if converted_directory is not None:flags+=['--converted-directory',converted_directory]
        self.py(job,'source_ads_resume.py',work,'--weapon',slug,
            '--oracle-directory',self.app.settings['oracle_directory'],*flags)

    def resume_source_direct(self,job,root,item,*,bindings_only=False,assembly_only=False):
        """Re-evaluate a failed fresh run using verified local source/sample bytes."""
        require_current_pose_decoder()
        if not direct_route(item):raise ValueError('源动作续跑不支持此发射机制')
        s=self.app.settings;work=_project_path(root/'runs'/job);slug='weapon_'+str(item['hash'])
        for name in ('source/catalog.json','source/player_motion/catalog.json','converted/source_motion_report.json',
                     'converted/material_report.json','converted/reticles.json','api_inventory.json'):
            if not (work/name).is_file():raise ValueError('源动作续跑缺少 '+name)
        if read(work/'api_inventory.json')['hash']!=item['hash'] or read(work/'source/catalog.json')['items'][0]['inventory_hash']!=item['hash']:
            raise ValueError('源动作续跑武器身份不匹配')
        self.ensure_gameplay_inputs(job,work)
        self.inspect_source_sockets(job,work,slug)
        if assembly_only:
            if bindings_only:raise ValueError('Assembly and bindings resume modes are exclusive')
            for name in ('source_player_layers_report.json','player_audio_report.json'):
                if not (work/'converted'/name).is_file():raise ValueError('Assembly resume missing '+name)
            self.source_ads(job,work,slug)
            self.stage(job,'从已解码原始采样重新组合枪体、相机与双手')
            self.py(job,'assemble_source_player.py',work,'--weapon',slug,'--oracle-directory',s['oracle_directory'])
            self.py(job,'source_player_runtime.py',work,'--weapon',slug)
        elif bindings_only:
            self.stage(job,'校验本次源动画与 Java 配置后续跑挂点、声音及资源接入')
            self.py(job,'source_player_runtime.py',work,'--weapon',slug)
        else:
            self.stage(job,'重新核对本次原始玩家动作；仅复用源字节与后端校验一致的采样')
            self.py(job,'player_motion.py',work,'--weapon',slug,'--decode','--local-source','--oracle-directory',s['oracle_directory'],
                '--game',s['game_directory'],'--charm',s['charm_directory'],'--powershell',s['powershell'])
            self.complete_source_player(job,work,slug)
        return self.finish_source_package(job,root,item,work,fresh=False)

    def source_reticles(self,job,work,item):
        s=self.app.settings;shared=_project_path(Path(s['output_root']))/'_shared';source=work/'source/reticles'
        self.stage(job,'读取原版 Reticle 部件，建立共享贴图引用及准星状态报告')
        self.command(job,[s['powershell'],'-NoProfile','-File',self.app.pipeline/'charm_bridge.ps1',
            '-Action','reticles','-InventoryHash',str(item['hash']),'-GameDirectory',s['game_directory'],
            '-CharmDirectory',s['charm_directory'],'-OutputDirectory',source,
            '-SharedTextureDirectory',shared/'source_textures'])
        self.py(job,'reticle_resources.py',source/'reticle_surfaces.json',work/'converted/reticles.json',
            '--shared-root',shared)

    def source_materials(self,job,work,slug):
        s=self.app.settings
        import sys
        if str(self.app.pipeline) not in sys.path:sys.path.insert(0,str(self.app.pipeline))
        from material_pipeline import material_export_request
        materials,missing=material_export_request(work/'source')
        if missing:
            self.stage(job,'读取全部可绘制材质的原版着色器与常量（含贴花）')
            tags=work/'source/material_tags.txt';tags.write_text('\n'.join(materials)+'\n',encoding='ascii')
            self.command(job,[s['powershell'],'-NoProfile','-File',self.app.pipeline/'charm_bridge.ps1','-Action','materials',
                '-GameDirectory',s['game_directory'],'-CharmDirectory',s['charm_directory'],
                '-OutputDirectory',work/'source','-TagList',tags])
        self.stage(job,'重新建立刚性 mesh 和按材质部件分离的图集')
        self.py(job,'convert.py',work/'source',work/'converted','--weapon',slug,'--model-scale','38')
        self.py(job,'material_pipeline.py','prepare',work,'--weapon',slug)
        self.stage(job,'通用 PlayerGear 六通道烘焙')
        self.command(job,[s['blender'],'--background','--factory-startup','--threads','2','--python',self.app.pipeline/'blender_materials.py','--',work,slug,s['shader_library']])
        self.stage(job,'打包 LabPBR、金属度、粗糙度和发光贴图')
        self.py(job,'material_pipeline.py','pack',work,'--weapon',slug)

    def generalize(self,job,root,kind,existing=None,slug=None):
        require_current_job(kind)
        require_current_pose_job(kind)
        s=self.app.settings
        if existing is None:
            ident=int(root.name);slug='weapon_'+str(ident);work=_project_path(root/'runs'/job)
            self.stage(job,'从当前游戏包重新提取材质源资源')
            self.bridge(job,'extract',work/'source',ident)
        else:work=existing
        if kind=='materials':self.source_materials(job,work,slug)
        elif kind=='native':
            profile=self.app.native_profile(work/'source')
            self.stage(job,'按机构与骨架匹配，重新读取原始控制骨架和动画')
            tags=work/'source/native_family_tags.txt';tags.write_text('\n'.join(profile['source_sha256']),encoding='ascii')
            self.command(job,[s['powershell'],'-NoProfile','-File',self.app.pipeline/'charm_bridge.ps1','-Action','tags',
                             '-GameDirectory',s['game_directory'],'-CharmDirectory',s['charm_directory'],
                             '-OutputDirectory',work/'source','-TagList',tags])
            fetched=read(work/'source/extra_tags.json',[])
            if isinstance(fetched,dict):fetched=[fetched]
            good={r['hash'] for r in fetched if r.get('status')=='extracted'}
            if set(profile['source_sha256'])-good:raise ValueError('原始动画资源未全部重新读取，拒绝使用遗留文件冒充本次提取')
            self.py(job,'native_family.py','verify',work)
            self.stage(job,'原始动画解码与家族共享运动层')
            self.py(job,'decode_latest.py',work/'source','--rig',profile['rig'],'--skeleton',profile['skeleton'],
                     '--oracle-directory',s['oracle_directory'],'--clips',*profile['clips'],'--output',work/'animation_research/decoded')
            if profile['id']!='gl02_native':raise ValueError('该家族运动层执行器尚未登记')
            self.py(job,'complete_mountaintop_motion.py',work,'--oracle-directory',s['oracle_directory'])
        elif kind=='actions':
            self.stage(job,'重新提取原始动作表、条件注册表及运动层引用')
            self.py(job,'fetch_native_actions.py',work,'--game',s['game_directory'],'--charm',s['charm_directory'],'--powershell',s['powershell'])
            profile=self.app.native_profile(work/'source');a=profile['action_sources']
            self.stage(job,'解码动作选择条件并生成公共 Java 播放配置')
            self.py(job,'decode_action_selectors.py',work,'--selector',a['selector'],'--bank',a['bank'],'--registry',a['registry'])
            self.py(job,'build_native_runtime.py',work,'--weapon',slug)
        if kind!='audio' and (work/'converted/native_family.json').exists():
            self.stage(job,'生成原始手部接触点、MC 肩部代理和 Blockbench 动画')
            self.py(job,'native_family.py','anchors',work,'--weapon',slug)
            self.py(job,'export_animations.py',work,'--weapon',slug,'--fps','30')
            texture=work/'converted/textures/gun/uv'/f'{slug}.png'
            if not texture.exists():
                texture.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(work/'converted/textures'/f'{slug}_albedo.png',texture)
            self.py(job,'export_blockbench.py',work,'--weapon',slug)
            if kind!='actions' and (work/'converted/native_runtime_report.json').exists():
                self.py(job,'build_native_runtime.py',work,'--weapon',slug)
        if kind=='audio' or (work/'converted/native_audio_report.json').exists():
            self.stage(job,'解析本武器 Wwise 分支并绑定原动画声音标记')
            self.py(job,'bind_native_audio.py',work,'--weapon',slug,'--wwiser',s['wwiser'],
                    '--vgmstream',s['vgmstream'],'--game',s['game_directory'],'--charm',s['charm_directory'],
                    '--powershell',s['powershell'])
        graph=write_graph(work)
        result=dict(root=str(work),id=slug,asset_only=True,playable=False,material_conversion=(work/'converted/material_report.json').exists(),
                    native_motion=(work/'converted/native_family.json').exists(),runtime_profile=(work/'converted/native_runtime_report.json').exists(),nodes=len(graph['nodes']),edges=len(graph['edges']),
                    animation_audio=(work/'converted/native_audio_report.json').exists(),
                    note='通用资产、动作选择和声音时间轴分阶段转换；独立玩法、瞄准光学和完整音频运行混音尚未完成')
        if existing is None:write(_project_path(root/'latest.json'),result)
        return result

    def grenade(self,job,root,item,fresh=False):
        require_current_job('grenade')
        from tools.weapon_pipeline.grenade_family import classify
        family=classify(item)
        if item.get('profile')=='mountaintop_classic' and not fresh:return self.rebuild(job,root,item)
        work=_project_path(root/'runs'/job);slug='weapon_'+str(item['hash']);s=self.app.settings
        prior=read(_project_path(root/'latest.json'),{});prior_root=_project_path(Path(prior['root'])) if prior.get('root') else None
        require_legacy_export_safe(prior_root or work,slug,self.app.repo/'src/main/resources','Legacy grenade rebuild')
        self.stage(job,'榴弹通用流程：建立隔离资源目录')
        if prior_root and not fresh:
            for folder in ('source','converted','animation_research'):
                if (prior_root/folder).exists():shutil.copytree(prior_root/folder,work/folder)
        else:
            self.bridge(job,'extract',work/'source',item['hash'])
            self.py(job,'convert.py',work/'source',work/'converted','--weapon',slug,'--model-scale','38',
                '--audio','--vgmstream',s['vgmstream'],'--dependency-path',s['python_dependencies'])
        write(work/'api_inventory.json',item)
        if not (work/'converted/material_report.json').exists():self.generalize(job,root,'materials',work,slug)
        blockers=[]
        if not self.app.native_profile(work/'source'):blockers.append('本武器机构/骨架尚无匹配的原版动画适配器')
        else:
            for stage,report in [('native','native_family.json'),('actions','native_runtime_report.json'),('audio','native_audio_report.json')]:
                path=work/'converted'/report
                if not path.exists() or (stage=='audio' and needs_audio_upgrade(read(path,{}))):
                    self.generalize(job,root,stage,work,slug)
        if not family['gameplay_adapter']:blockers.append('玩法尚未实现：'+family['label'])
        material=read(work/'converted/material_report.json',{})
        if material.get('custom_surfaces') or not material.get('complete'):blockers.append('特殊材质尚未转换')
        if not blockers:
            self.stage(job,'从本武器原始机构组装挂点、弹体和通用战斗配置')
            self.py(job,'assemble_grenade.py',work,'--weapon',slug,'--inventory',work/'api_inventory.json','--repo',self.app.repo)
        result=dict(root=str(work),id=slug,asset_only=bool(blockers),playable=False,base_combat_package=not blockers,
            complete_conversion=False,grenade_family=family,blockers=blockers,
            note='基础战斗包可安装；完整 perk/特殊机制/原版混音仍以报告为准' if not blockers else '已完成可执行资源阶段；未伪造缺失动画或玩法')
        write(work/'converted/grenade_pipeline_report.json',result)
        if not fresh:write(_project_path(root/'latest.json'),result)
        return result

    def source_shared_layers(self,job,work,slug,allow_incomplete=False):
        s=self.app.settings;optional=['--allow-incomplete'] if allow_incomplete else []
        self.stage(job,'核对共享控制描述和骨架，转换源共享持枪与运动动作')
        self.py(job,'shared_player_motion.py',work,'--weapon',slug,'--cache',s['output_root'],'--oracle',s['oracle_directory'],*optional)
        self.stage(job,'沿本武器玩家组件读取命名奔跑层并组合原始运动')
        self.py(job,'source_player_layers.py',work,'--weapon',slug,'--cache',s['output_root'],'--oracle',s['oracle_directory'],
            '--game',s['game_directory'],'--charm',s['charm_directory'],'--powershell',s['powershell'],*optional)

    def source_runtime(self,job,root,item):
        require_current_pose_decoder()
        s=self.app.settings;latest=read(_project_path(root/'latest_source.json'));prior=_project_path(Path(latest['root'])).resolve()
        if not prior.is_relative_to(root.resolve()):raise ValueError('源动作目录越界')
        slug=latest['id'];work=_project_path(root/'runs'/job)
        self.stage(job,'建立隔离玩家动作转换目录，保留原预览与手工编辑')
        for folder in ('source','converted','animation_research'):
            shutil.copytree(prior/folder,work/folder)
        write(work/'api_inventory.json',item)
        self.ensure_gameplay_inputs(job,work)
        self.source_shared_layers(job,work,slug)
        self.stage(job,'绑定原始声音标记并重新组合枪体和双臂')
        self.py(job,'bind_native_audio.py',work,'--weapon',slug,'--timeline-only','--motion-owner','player',
            '--wwiser',s['wwiser'],'--vgmstream',s['vgmstream'],'--game',s['game_directory'],
            '--charm',s['charm_directory'],'--powershell',s['powershell'])
        self.source_ads(job,work,slug)
        self.py(job,'assemble_source_player.py',work,'--weapon',slug,'--oracle-directory',s['oracle_directory'])
        self.stage(job,'生成按动作区分输入条件的公共 Java 播放配置')
        self.py(job,'source_player_runtime.py',work,'--weapon',slug)
        report=read(work/'converted/source_player_runtime_report.json')
        if not report.get('mc_scheduler_ready'):raise ValueError('通用玩家调度未就绪')
        result=dict(latest,root=str(work),source_runtime=True,mc_scheduler_ready=True,playable=False,installed=False,
            complete_conversion=False,source_clips=report['source_clips'],
            note='源动作与共享层已生成公共 Java 调度配置；尚未完成整枪游戏接入与验收')
        self.check(job);write(_project_path(root/'latest_source.json'),result);write(_project_path(root/'latest_source_runtime.json'),result)
        return result

    def source_package(self,job,root,item):
        require_current_pose_decoder()
        s=self.app.settings;latest=read(_project_path(root/'latest_source_runtime.json'));prior=_project_path(Path(latest['root'])).resolve()
        if not latest.get('mc_scheduler_ready') or not prior.is_relative_to(root.resolve()):raise ValueError('源运行目录无效')
        if not direct_route(item):raise ValueError('不支持此发射机制')
        slug='weapon_'+str(item['hash']);work=_project_path(root/'runs'/job)
        if latest['id']!=slug:raise ValueError('源运行武器身份不匹配')
        self.stage(job,'建立隔离整枪接入目录，保留源预览和手工编辑')
        for folder in ('source','converted','animation_research'):shutil.copytree(prior/folder,work/folder)
        write(work/'api_inventory.json',item)
        return self.finish_source_package(job,root,item,work,fresh=False)

    def finish_source_package(self,job,root,item,work,*,fresh,stage_only=False):
        """Shared fresh/resume packaging; publish pointers only after build succeeds."""
        require_current_pose_decoder()
        s=self.app.settings;slug='weapon_'+str(item['hash'])
        # Old bindings-only/source-package resumes may predate the separate
        # source ADS cache. Never let packaging reinstall their legacy poses.
        self.source_ads(job,work,slug)
        self.stage(job,'读取实际装配瞄具及成对镜片，保留原始部件候选')
        self.py(job,'source_art_regions.py',work,'--game',s['game_directory'],
            '--charm',s['charm_directory'],'--powershell',s['powershell'])
        self.stage(job,'读取源部件腰射/瞄准可见性，自动补齐旧导出缓存')
        self.py(job,'source_part_visibility.py','--ensure-source',work,'--game',s['game_directory'],
            '--charm',s['charm_directory'],'--powershell',s['powershell'])
        self.stage(job,'读取原始命名枪口、瞄准眼点及父骨骼变换')
        self.py(job,'source_mounts.py',work,'--weapon',slug,'--extract-owners','--game',s['game_directory'],
            '--charm',s['charm_directory'],'--powershell',s['powershell'])
        self.stage(job,'沿原始音频序列解析射击、环境分支和远端换弹')
        self.py(job,'source_weapon_audio.py',work,'--weapon',slug,'--game',s['game_directory'],
            '--charm',s['charm_directory'],'--powershell',s['powershell'],'--vgmstream',s['vgmstream'],'--wwiser',s['wwiser'])
        self.source_reticles(job,work,item)
        self.stage(job,'按 API 属性及原始动作时长生成基础战斗包，保留未实现材质和 perk')
        self.py(job,'source_fire_effects.py',work,'--extract','--game',s['game_directory'],
            '--charm',s['charm_directory'],'--powershell',s['powershell'],'--shared-root',_project_path(Path(s['output_root']))/'_shared')
        self.stage(job,'提取原始透明镜片材质及六面反射贴图，保留未实现的运行输入')
        self.py(job,'source_lens_assets.py',work,'--extract','--game',s['game_directory'],
            '--charm',s['charm_directory'],'--powershell',s['powershell'],'--shared-root',_project_path(Path(s['output_root']))/'_shared')
        self.stage(job,'生成武器玩法、弹体模型及整枪资源配置')
        self.py(job,'source_gameplay.py',work,'--game',s['game_directory'],
            '--charm',s['charm_directory'],'--powershell',s['powershell'])
        self.py(job,'source_weapon_package.py',work,'--weapon',slug,'--inventory',work/'api_inventory.json','--repo',self.app.repo,
            '--oracle-directory',s['oracle_directory'])
        package=read(work/'converted/source_weapon_package.json')
        result=dict(root=str(work),id=slug,base_combat_package=True,source_package=True,fresh_source=fresh,
            mc_scheduler_ready=True,source_runtime=True,
            source_mode='fresh_source_player_pipeline' if fresh else 'verified_source_runtime_copy_with_fresh_audio_and_reticles',
            material_gaps=package['material_gaps'],missing_perks=package['missing_perks'],blockers=[])
        write(work/'converted/source_direct_pipeline_report.json',result)
        if stage_only:
            return self.prepare_direct(job,root,item,result)
        result=self.finish_direct(job,root,item,result)
        self.publish_source_package(root,result)
        return result

    def publish_source_package(self,root,result):
        require_current_pose_decoder()
        for name in ('latest_source.json','latest_source_runtime.json','latest_source_package.json'):
            write(_project_path(root/name),result)

    def direct(self,job,root,item):
        """Fresh source extraction -> independently loadable folder -> install/build.

        Never copy old converted files or publish a failed candidate as latest.
        Resource closure and original-feature coverage are separate results.
        """
        require_current_pose_decoder()
        route=direct_route(item)
        if route in ('source_primary','source_special','source_trace','source_bow','grenade'):
            result=self.source_convert(job,root,item,fresh=True,publish=False,strict=True)
            return self.finish_source_package(job,root,item,_project_path(Path(result['root'])),fresh=True)
        raise ValueError('不支持此发射机制')

    def prepare_direct(self,job,root,item,result):
        """Close the isolated resource graph before any shared installation."""
        require_current_pose_decoder()
        work=_project_path(Path(result['root']));slug=result['id']
        if work.resolve()!=(_project_path(root/'runs'/job)).resolve() or slug!='weapon_'+str(item['hash']):
            raise ValueError('直出续跑目录或武器身份不匹配')
        self.stage(job,'转换公共奔跑准星资源')
        s=self.app.settings
        self.py(job,'shared_sprint_source.py','--shared-root',_project_path(Path(s['output_root']))/'_shared',
            '--extract-missing','--game',s['game_directory'],'--charm',s['charm_directory'],'--powershell',s['powershell'])
        self.stage(job,'生成独立资源目录，合并原始准星与共享贴图并检查完整引用')
        self.py(job,'direct_package.py',work,'--weapon',slug,'--inventory',work/'api_inventory.json',
            '--repo',self.app.repo,'--shared-root',_project_path(Path(self.app.settings['output_root']))/'_shared')
        report=read(work/'direct_export_report.json')
        if not report['resource_closed']:raise ValueError('直出资源引用不完整：'+str(report['errors']))
        result.update(installed=False,build=False,resource_closed=True,staged=True,
            resource_folder=report['resource_folder'],report=str(work/'direct_export_report.json'),
            complete_conversion=report['complete_conversion'])
        write(work/'converted/source_direct_pipeline_report.json',result)
        return result

    def finish_direct(self,job,root,item,result):
        require_current_pose_decoder()
        result=self.prepare_direct(job,root,item,result)
        work=_project_path(Path(result['root']));slug=result['id'];s=self.app.settings
        report=read(work/'direct_export_report.json')
        self.stage(job,'安装本次全新生成的资源目录')
        self.py(job,'direct_package.py',work,'--weapon',slug,'--inventory',work/'api_inventory.json',
            '--repo',self.app.repo,'--shared-root',_project_path(Path(self.app.settings['output_root']))/'_shared','--install')
        self.stage(job,'构建包含本次直出武器的 MOD')
        self.command(job,[self.app.settings['powershell'],'-NoProfile','-File',self.app.repo/'scripts/build-windows.ps1','-Tasks','build'])
        result.update(installed=True,build=True,resource_closed=True,fresh_source=result.get('fresh_source',True),
            direct_export=True,playable=False,complete_conversion=report['complete_conversion'],
            resource_folder=report['resource_folder'],report=str(work/'direct_export_report.json'),
            jar=str(_project_path(self.app.repo/'build/libs/destiny2mod-1.0.0.jar')),
            note='资源引用闭合并已构建；游戏验收与原版功能缺口见直出报告')
        write(_project_path(root/'latest.json'),result);write(_project_path(root/'latest_reticles.json'),dict(root=str(work),id=slug))
        report.update(installed=True,build=True,jar=result['jar'])
        write(work/'direct_export_report.json',report)
        return result

    def install_grenade(self,job,root,item):
        require_current_job('grenade')
        latest=read(_project_path(root/'latest.json'));work=_project_path(Path(latest['root']));slug=latest['id']
        require_legacy_export_safe(work,slug,self.app.repo/'src/main/resources','Legacy grenade install')
        self.stage(job,'安装榴弹基础战斗包与生成式物品注册表')
        self.py(job,'assemble_grenade.py',work,'--weapon',slug,'--inventory',work/'api_inventory.json','--repo',self.app.repo,'--install')
        self.stage(job,'编译并构建 MOD')
        self.command(job,[self.app.settings['powershell'],'-NoProfile','-File',self.app.repo/'scripts/build-windows.ps1','-Tasks','build'])
        latest.update(installed=True,build=True,playable=True,complete_conversion=False)
        write(_project_path(root/'latest.json'),latest)
        return dict(latest,jar=str(_project_path(self.app.repo/'build/libs/destiny2mod-1.0.0.jar')))

    def rebuild(self,job,root,item):
        require_current_job('rebuild')
        s=self.app.settings;original=_project_path(Path(s['mountaintop_source']));work=_project_path(root/'runs'/job)
        require_legacy_export_safe(original,'mountaintop',self.app.repo/'src/main/resources','Legacy Mountaintop rebuild')
        if read(original/'source/catalog.json',{}).get('items',[{}])[0].get('inventory_hash')!=item['hash']:
            raise ValueError('适配器源武器不匹配')
        # Validate before running the old specialized model stages. A directory
        # without owned player selectors must go through source motion first.
        self.source_ads(job,original,'mountaintop',check_only=True)
        self.stage(job,'建立隔离转换目录，核对源资源')
        # The registered adapter uses existing verified native resource discovery.
        # This is intentionally not presented as arbitrary-weapon auto-discovery.
        for folder in ('source','animation_research'):
            shutil.copytree(original/folder,work/folder,ignore=shutil.ignore_patterns('__pycache__','*.blend','*.bbmodel'))
        self.check(job);write(work/'api_inventory.json',item)
        manifest=read(self.app.pipeline/'mountaintop.json');native=manifest['weapons'][0]['native_preview']
        self.stage(job,'模型、UV 与原始关联音频转换')
        self.py(job,'convert.py',work/'source',work/'converted','--weapon','mountaintop','--model-scale','38',
                '--audio','--vgmstream',s['vgmstream'],'--dependency-path',s['python_dependencies'])
        self.stage(job,'原始动画解码')
        self.py(job,'decode_latest.py',work/'source','--rig',native['rig'],'--skeleton',native['skeleton'],
                '--oracle-directory',s['oracle_directory'],'--clips',*native['clips'],'--output',work/'animation_research/decoded')
        self.stage(job,'共享动作、握持基准与奔跑运动层')
        self.py(job,'complete_mountaintop_motion.py',work,'--oracle-directory',s['oracle_directory'])
        self.stage(job,'Blender 原材质场景与烘焙')
        self.command(job,[s['blender'],'--background','--factory-startup','--python',self.app.pipeline/'blender_preview.py','--',work/'source',work/'review',s['shader_library']])
        self.command(job,[s['blender'],'--background',work/'review/mountaintop_source_review.blend','--python',self.app.pipeline/'blender_bake.py','--',work/'converted'])
        self.stage(job,'模型挂点、准星与 LabPBR')
        self.py(job,'assemble_mountaintop.py',work);self.py(job,'export_labpbr.py',work)
        self.stage(job,'动画、动作选择器及音频时间轴')
        self.py(job,'export_animations.py',work,'--fps','30')
        a=native['action_sources'];self.py(job,'decode_action_selectors.py',work,'--selector',a['selector'],'--bank',a['bank'],'--registry',a['registry'])
        self.py(job,'bind_mountaintop_actions.py',work,'--staging-only')
        self.py(job,'build_native_runtime.py',work,'--weapon','mountaintop','--profile-only')
        self.py(job,'export_blockbench.py',work)
        self.py(job,'bind_mountaintop_audio.py',work,'--wwiser',s['wwiser'],'--vgmstream',s['vgmstream'])
        self.stage(job,'检查资源引用与必需动作')
        import sys
        if str(self.app.pipeline) not in sys.path:sys.path.insert(0,str(self.app.pipeline))
        from batch import native_animation_status
        status=native_animation_status(work/'converted/animations/mountaintop.animation.json',work/'converted/geo_models/gun/mountaintop_geo.json')
        if not status['ready']:raise ValueError('导出检查失败：'+str(status))
        graph=write_graph(work)
        result=dict(root=str(work),id='mountaintop',profile='mountaintop_classic',resource_validation=status,
            asset_only=False,playable=False,installed=False,source_mode='verified_existing_source',
            note='已重建完整资源；Java 行为复用已安装的山巅适配器；需安装并通过 build',nodes=len(graph['nodes']),edges=len(graph['edges']))
        write(_project_path(root/'latest.json'),result);return result

    def install(self,job,root):
        require_current_job('install_build')
        result=read(_project_path(root/'latest.json'),{})
        if result.get('profile')!='mountaintop_classic' or not result.get('resource_validation',{}).get('ready'):
            raise ValueError('请先完成并通过完整资源重建')
        work=_project_path(Path(result['root']));resources=self.app.repo/'src/main/resources';s=self.app.settings
        require_legacy_export_safe(work,'mountaintop',resources,'Legacy Mountaintop install')
        self.stage(job,'备份并安装已验证的山巅资源')
        backup=_project_path(root/'install_backups'/job)
        backup_reservation=reserve_backup(backup)
        # Preserve shared registries and every file the installer/importer updates.
        for relative in ['assets/destiny2_gunpack','data/destiny2_gunpack','assets/destiny2mod/lang',
                         'assets/destiny2mod/models/item','data/destiny2mod/weapon_perks.json',
                         'assets/destiny2mod/inspect_icons.json','assets/destiny2mod/inspect_views.json',
                         'assets/destiny2mod/textures/gui/inspect/icons',
                         'data/destiny2mod/tags/item/kinetic_weapons.json']:
            src=resources/relative;dst=backup/relative
            if src.is_dir():
                for f in src.rglob('*'):
                    if f.is_file():snapshot_copy(f,dst/f.relative_to(src))
            elif src.exists():snapshot_copy(src,dst)
        evidence=self.app.repo/'docs/mountaintop-api-import.json'
        if evidence.exists():snapshot_copy(evidence,backup/'mountaintop-api-import.json')
        finish_backup(backup_reservation)
        self.py(job,'install_mountaintop.py',work,resources)
        self.py(job,'bind_mountaintop_audio.py',work,'--wwiser',s['wwiser'],'--vgmstream',s['vgmstream'],
                '--install-audio',resources/'assets/destiny2_gunpack')
        self.py(job,'import_mountaintop_inventory.py',work,'--repo',self.app.repo)
        self.stage(job,'Java 编译、服务器测试与 JAR 构建')
        self.command(job,[s['powershell'],'-NoProfile','-File',self.app.repo/'tools/weapon_workbench/build.ps1','-Repo',self.app.repo])
        return dict(root=str(work),installed=True,build=True,jar=str(_project_path(self.app.repo/'build/libs/destiny2mod-1.0.0.jar')),
                    backup=str(backup),visual_acceptance='本次重建尚未重新进行客户端视觉验收')
