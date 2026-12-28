"""Join a frozen official catalogue to explicitly reviewed current MOD coverage.

An authored implementation is independent of extracted/converted/original-verified
status. Never infer native animation ownership from matching display names.
"""
import argparse
import collections
import hashlib
import json
from pathlib import Path

ROOT=Path(__file__).resolve().parents[3]
COMMON=['Pulse Grenade','Flashbang Grenade','Lightning Grenade','Storm Grenade']
IMPLEMENTED={
 'titan': COMMON+['Seismic Strike','Thunderclap','Ballistic Slam','Towering Barricade','Rally Barricade','Thruster','Catapult Lift','Fists of Havoc','Thundercrash'],
 'hunter': COMMON+['Skip Grenade','Combination Blow',"Marksman's Dodge","Gambler's Dodge",'High Jump','Strafe Jump','Triple Jump','Blink','Arc Staff'],
 'warlock': COMMON+['Ball Lightning','Chain Lightning','Healing Rift','Empowering Rift','Burst Glide','Stormtrance'],
}
CLASS_ZH={'titan':'泰坦','hunter':'猎人','warlock':'术士'}
ELEMENT_ZH={'arc':'电弧','solar':'烈日','void':'虚空','stasis':'冰影'}
CAT_ZH={'grenade':'手雷','melee':'充能近战','class':'职业技能','movement':'跳跃/移动','super':'超能','aspect':'星相','fragment':'碎片'}


def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);p.add_argument('--runtime',action='store_true');a=p.parse_args()
 rows=json.loads((a.out/'official_catalog.json').read_text('utf-8'))
 native_path=a.out/'native_definitions.json'
 native={r['inventory_hash']:r for r in json.loads(native_path.read_text('utf-8'))['records']} if native_path.exists() else {}
 evidence_paths=[ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability',ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/animation',ROOT/'src/main/resources/assets/destiny2mod/guardian_animations',
  ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/gui/GuardianSkillScreen.java',ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/gui/GuardianSkillCatalogScreen.java',
  ROOT/'src/main/java/com/atlanticpho/destiny2mod/light/ModAttachmentTypes.java',
  ROOT/'src/main/java/com/atlanticpho/destiny2mod/network/GuardianLoadoutRequest.java',ROOT/'src/main/java/com/atlanticpho/destiny2mod/network/GuardianLoadoutStatePacket.java',
  ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/GuardianSkillClient.java',ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/AbilityClient.java',
  ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/SuperClient.java',ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/GuardianClient.java',
  ROOT/'src/main/java/com/atlanticpho/destiny2mod/armor/ArmorEquipment.java',ROOT/'src/main/java/com/atlanticpho/destiny2mod/armor/GuardianMovementEvents.java',
  ROOT/'src/main/java/com/atlanticpho/destiny2mod/armor/RocketLiftEvents.java',ROOT/'src/main/resources/data/destiny2mod/guardian_skill_definitions.json']
 evidence=[]
 for directory in evidence_paths:
  for f in [directory] if directory.is_file() else sorted(directory.rglob('*')):
   if f.is_file():evidence.append(dict(path=f.relative_to(ROOT).as_posix(),sha256=hashlib.sha256(f.read_bytes()).hexdigest()))
 for r in rows:
  present=r['element']=='arc' and r['name'] in IMPLEMENTED[r['character_class']]
  r['mod_status']='partial_authored_implementation' if present else 'missing'
  r['integrated']=False # This flag is about newly sourced animation, never authored fallbacks.
  definition=native.get(r['inventory_hash'],{})
  r['native_definition_hash']=definition.get('native_definition_hash')
  r['definition_binding_confirmed']=definition.get('definition_binding_confirmed',False)
  r['definition_evidence']='native_definitions.json' if definition else None
  r['native_animation_hash']=None
  r['source_events_verified']=False
  r['first_person_verified']=False;r['third_person_verified']=False;r['multiplayer_verified']=False
  r['design_status']='existing_mod_design' if present else 'official_catalog_in_scope_adaptation_pending'
  r['configuration_available']=r['category'] in ('aspect','fragment') or present
  r['passive_effect_implemented']=False
  r['element_selection_implemented']=True
  r['gap']=('新版技能绑定、事件、动作转换及三视角验收均未完成。已有 Minecraft 适配逻辑与手工作品。' if present
   else '可保存被动配置；效果、状态联动和原版参数尚未接入。' if r['category'] in ('aspect','fragment')
   else '分支可选；当前无此主动技能的运行实现，适配参数与动作链待补齐。')
 counts=collections.Counter((r['character_class'],r['element'],r['mod_status']) for r in rows)
 (a.out/'coverage.json').write_text(json.dumps(rows,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
 (a.out/'mod_source_evidence.json').write_text(json.dumps(evidence,indent=2)+'\n',encoding='utf-8')
 lines=['# 四元素三职业覆盖矩阵（当前源码核对）','','官方 Manifest：`'+rows[0]['manifest_version']+'`。游戏 EXE 版本见 source_lock.json，两者不能视为同一版本标识。',
  '',f'{len(rows)} 条职业内选项，含共享技能、被动、星相、碎片；不是独立动画数量。',
  f'{sum(r.get("definition_binding_confirmed",False) for r in rows)} 条职业内选项已对应本机 PKG 物品定义；这不是技能与动作绑定。',
  '“部分”仅表示现有 MOD 自制逻辑/动作。已提取、已转换、已接入新版动作、已实机验证单独计量。',
  '四元素分支及两星相/碎片配置已接入服务端；保存配置不算被动效果实现，不提高下表技能覆盖数量。',
  '', '| 职业 | 元素 | 部分实现 | 缺失 | 新版动作已绑定/转换/接入/实机 |','|---|---|---:|---:|---|']
 for cls in CLASS_ZH:
  for el in ELEMENT_ZH:
   lines.append(f'| {CLASS_ZH[cls]} | {ELEMENT_ZH[el]} | {counts[cls,el,"partial_authored_implementation"]} | {counts[cls,el,"missing"]} | 0 / 0 / 0 / 0 |')
 for cls in CLASS_ZH:
  for el in ELEMENT_ZH:
   lines+=['',f'## {CLASS_ZH[cls]} × {ELEMENT_ZH[el]}','','| 类别 | 技能（官方中文 / 英文） | Inventory hash | 技能效果 | 选择/配置 | 新版绑定/转换/接入/实机 |','|---|---|---|---|---|---|']
   for r in rows:
    if r['character_class']==cls and r['element']==el:
     label='部分' if r['mod_status'].startswith('partial') else '缺失'
     configuration='可保存；效果未接入' if r['category'] in ('aspect','fragment') else '可选已有适配' if r['configuration_available'] else '尚不可选'
     lines.append(f'| {CAT_ZH[r["category"]]} | {r["name_zh"]} / {r["name"]} | `{r["inventory_hash"]}` | {label} | {configuration} | 未确认 / 未转换 / 未接入 / 未验证 |')
 lines+=['','## 当前适配差异与独立缺口','',
  '- 电弧手雷：原版清单包含7种；泰坦/术士当前仅4种，猎人5种。不能把猎人专用限制当成原版限制。',
  '- 泰坦当前火箭式空中推进不能覆盖原版3种跃升。术士当前仅爆发滑翔可选，内部 jump 值1/2不是已实现选项。',
  '- 猎人 Disorienting Blow 尚未实现；服务端旧范围允许 choice=1 不能证明有独立效果。',
  '- 震颤不能只用一次连锁伤害代替；原版增幅、离子轨迹、加速、致盲及星相联动需逐项核对。',
  '- 烈日/虚空/冰影已有服务端分支选择，但主动技能处理尚未接入；旧电弧入口在非电弧分支拒绝。源参数、Minecraft适配参数仍待逐项记录。',
  '- 被动的 animation_requirement 不等于必须有独立片段；需记录共享、混合、程序驱动的证据。',
  '- 原版源事件、FP持械握点/镜头关系、根运动、地空/武器变体、取消与打断未完成源链核验。',
  '', '## 实施顺序','',
  '1. 冻结安装版本、PKG表、工具指纹、官方socket清单。',
  '2. 校正玩家组件与72骨骨架链，区分通用组件、反射元数据、Havok候选和真正动画。',
  '3. 从技能定义定位实际状态图/控制器/片段/事件；只选完整绑定的首个技能，不预先指定脉冲手雷。',
  '4. 源姿态解算与FP/TP独立重定向、数学回读及Blockbench可编辑导出。',
  '5. 接入现有动画层、服务端一次性事件和取消/清理；完成本人FP、本人TP、远端观察验证。',
  '6. 样例通过后按本表扩展，优先补齐现有电弧，然后烈日、虚空、冰影及星相/碎片。',
  '', '## 设计决定','',
  '- 用户已允许沿用 K 键技能页扩展。',
  '- 沿用MOD设计：2星相槽，切换分支卸载星相与碎片。容量/成本已与冻结官方字段及投资属性核对；效果尚未实现。',
  '- 用户已确认：冰影默认解锁，后续再补进度条件。没有实际技能实现的条目仍标为缺失，与进度锁分开。',
  '- 技能数值按原版证据和Minecraft适配值分列；未找到数据时留空，不从动画长度猜测事件。',
  '', '## 验证状态','', '源码审计和资源结构检查不等于实机技能验收。具体本轮验证见 validation.json。']
 (a.out/'coverage.md').write_text('\n'.join(lines)+'\n',encoding='utf-8')
 if a.runtime:
  dest=ROOT/'src/main/resources/assets/destiny2mod/skill_catalog.json'
  slim=[{k:r[k] for k in ('character_class','element','category','inventory_hash','name','name_zh','description_zh','mod_status')} for r in rows]
  dest.write_text(json.dumps(dict(manifest_version=rows[0]['manifest_version'],stasis_default_unlocked=True,entries=slim),ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
 print('coverage rows',len(rows),'partial authored',sum(r['mod_status'].startswith('partial') for r in rows),'missing',sum(r['mod_status']=='missing' for r in rows))


if __name__=='__main__':main()
