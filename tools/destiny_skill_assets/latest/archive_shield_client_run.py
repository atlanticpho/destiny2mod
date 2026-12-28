"""Archive actual shield QA output, both attempts, and every run2 frozen input.

Only creates a fresh output directory. Originals are never moved or overwritten.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
from artifact_store import ArtifactStore
from workspace_paths import WORKSPACE_ROOT
import argparse,datetime,hashlib,json,shutil

ROOT=_project_path(Path(__file__)).resolve().parents[3]
PORT=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')

def sha(path):return hashlib.sha256(path.read_bytes()).hexdigest()
def read(path):return json.loads(path.read_text(encoding='utf-8-sig'))
def write(path,value):path.write_text(json.dumps(value,ensure_ascii=False,indent=2,allow_nan=False)+'\n',encoding='utf8')

def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--actual',type=Path,default=_project_path(ROOT/'build/native-shield-source-client/shield-source-1791814241433'))
    p.add_argument('--stage',type=Path,default=PORT/'client_stage_run1')
    p.add_argument('--out',type=Path,default=PORT/'client_actual_run2')
    a=p.parse_args();actual=a.actual.resolve();stage=a.stage.resolve();out=a.out.resolve()
    if out.exists():raise FileExistsError(out)
    if not out.is_relative_to(PORT.resolve()):raise ValueError('Archive escaped explicitly named evidence directory')
    receipt=read(actual/'receipt.json');review=read(stage/'review_run2.json');freeze=read(stage/'freeze_run2.json');process=read(stage/'shield-source-run2.process.json')
    if not receipt.get('passed_layer_wiring_checks') or review.get('status')!='passed':raise ValueError('Actual wiring checks not passed')
    if review['receipt_sha256']!=sha(actual/'receipt.json'):raise ValueError('Review refers to another actual receipt')
    frozen_sha=sha(stage/'freeze_run2.json')
    if receipt['freeze_manifest_sha256']!=frozen_sha or process['freeze_manifest_sha256']!=frozen_sha:raise ValueError('Actual run freeze pin differs')
    if len(receipt['cases'])!=2 or len(receipt['screenshots'])!=6:raise ValueError('Actual two-case six-PNG scope differs')
    # Verify all inputs before creating the archive; none become assumed frozen.
    for entry in freeze['files']:
        source=_project_path(Path(entry['path'])).resolve()
        if not (source.is_relative_to(ROOT) or source.is_relative_to(WORKSPACE_ROOT)):raise ValueError('Frozen input escaped repository '+str(source))
        if sha(source)!=entry['sha256']:raise ValueError('Frozen input changed '+str(source))
    store=ArtifactStore();token=store.reserve('research-shield-archive',[out])
    out.mkdir(parents=True);copied=[]
    def copy(source,target):
        before=sha(source);target.parent.mkdir(parents=True,exist_ok=True);store.shared_copy(source,target)
        if sha(source)!=before or sha(target)!=before:raise ValueError('Archive bytes differ '+str(source))
        copied.append(dict(source=str(source),archived=str(target.relative_to(out)).replace('\\','/'),bytes=target.stat().st_size,sha256=before))
    for source in sorted(actual.rglob('*')):
        if source.is_file():copy(source,out/'actual'/source.relative_to(actual))
    for name in ['review_run2.json','freeze_run2.json','shield-source-run2.process.json','client-run2.log',
                 'freeze_run1.json','shield-source-run1.process.json','client-run1.log','world_environment.json']:
        copy(stage/name,out/'attempt_evidence'/name)
    # Snapshot every referenced source/resource/tool, not just a manifest of live paths.
    frozen_index=[]
    for entry in freeze['files']:
        source=_project_path(Path(entry['path'])).resolve()
        # Flat content addresses avoid Windows MAX_PATH when an evidence path
        # already contains the original repo-relative art/abilities hierarchy.
        target=out/'frozen_inputs'/entry['sha256'];copy(source,target)
        frozen_index.append(dict(original_path=str(source),repo_relative_path=str(source.relative_to(ROOT if source.is_relative_to(ROOT) else WORKSPACE_ROOT)).replace('\\','/'),
                                 sha256=entry['sha256'],archive_object=str(target.relative_to(out)).replace('\\','/')))
    write(out/'frozen_inputs_index.json',frozen_index)
    copy(_project_path(Path(__file__)).resolve(),out/'archive_shield_client_run.py')
    for entry in review['screenshots']:
        if sha(out/'actual'/entry['file'])!=entry['sha256']:raise ValueError('Actual screenshot differs from independent review')
    notes='''实际 MC 图像与验证边界

第二次实际运行完成两案例、六张 before/during/after 截图；实际回执和独立 review 均通过接线检查。
真实 C2S 圣盾投掷观察到 1 个请求、1 个释放包、20 次原版 source quad 提交。
独立零伤害、匀速服务端弹体夹具观察到 3 次 source quad 提交；该夹具单独记账，不算原版技能调度。
两个案例移除后各观察 13 tick，新增绘制 0；实际退出世界后状态归零。18 个原 mip 的实际资源 SHA 已核对。

本批截图可见一层紫色、沿弹体轴向的图元，能证明已转换原材质进入实际 MC 绘制。
夜间背景与原 mesh 偏暗，近距离材质/发光/曝光及完整技能观感未通过视觉匹配验收。
没有原版游戏同机位同期画面的逐帧对照；没有恢复完整发射器数量、出生时序、frame host 或全部技能分层。
观察使用客户端 QA 摄影机侧向 8m，未改服务端玩家/弹体运动。屏幕上的观察者手臂不代表第一人称动作复验。
没有重测 FP 动画，也没有完成真实多人他人视角验证。旧自制技能特效与全局候选 emitter gate 仍关闭。

第一次启动的 quoted GLSL import 错误、冻结清单和进程记录原样保留。首轮虽退出码 0，实际 shader 加载失败，完成 0 案例、0 截图。
修正 import 后才进行了第二次实际运行；不能用首轮 BUILD SUCCESSFUL 或退出码 0 代替技能验收。
'''
    (out/'manual_image_review_boundary.txt').write_text(notes,encoding='utf8')
    archive=dict(schema=1,archived_utc=datetime.datetime.now(datetime.timezone.utc).isoformat(),status='passed_byte_identity_archive',
        actual_original_directory=str(actual),stage_original_directory=str(stage),source_originals_unchanged=True,
        actual_receipt_sha256=sha(out/'actual/receipt.json'),review_sha256=sha(out/'attempt_evidence/review_run2.json'),
        run2_freeze_sha256=frozen_sha,run2_process_sha256=sha(out/'attempt_evidence/shield-source-run2.process.json'),
        frozen_input_count=len(freeze['files']),frozen_inputs_completely_archived=True,
        frozen_inputs_index_sha256=sha(out/'frozen_inputs_index.json'),frozen_input_layout='flat SHA256 objects; index maps every original path',actual_case_count=2,actual_png_count=6,
        passed_layer_wiring_checks=True,visual_match_accepted=False,native_emitter_schedule_verified=False,real_multiplayer_verified=False,
        first_attempt='Shader import failed before world entry; exit0 is not acceptance; original log/process/freeze preserved.',
        manual_image_review_boundary_sha256=sha(out/'manual_image_review_boundary.txt'),copied_files=copied,
        production_modified=False,gradle_started=False,packaged=False,installed=False)
    write(out/'archive_receipt.json',archive)
    receipt_sha=sha(out/'archive_receipt.json');(out/'archive_receipt.sha256').write_text(receipt_sha+'  archive_receipt.json\n',encoding='ascii')
    print(json.dumps(dict(status=archive['status'],out=str(out),copied_files=len(copied),frozen_inputs=len(freeze['files']),
                         archive_receipt_sha256=receipt_sha,bytes=sum(e['bytes'] for e in copied)),indent=2))
    store.complete(token,disposable=False)

if __name__=='__main__':main()
