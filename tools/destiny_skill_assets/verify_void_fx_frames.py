from PIL import Image
import numpy as np
from pathlib import Path
import argparse
import csv
import os
import re
import json

parser=argparse.ArgumentParser(description="Validate the Void client smoke screenshots against its Gradle log")
parser.add_argument("log",type=Path)
parser.add_argument("--shield-reference", type=Path, help="Earlier smoke log with the same shield renderer")
parser.add_argument("--guided",type=Path,help="Charged scatter client smoke log")
parser.add_argument("--vortex",type=Path,help="Charged vortex client smoke log")
parser.add_argument("--contacts",type=Path,help="Floor and wall Spike test with a separate Axion target")
args=parser.parse_args()
s=Path(__file__).resolve().parents[2]/'src/main/resources/assets/destiny2mod'
logfile=args.log.resolve()
root=logfile.parent
log=logfile.read_text(encoding="utf8",errors="ignore")
assert "[VoidFx] PASS" in log and "BUILD SUCCESSFUL" in log
assert "[VoidFx] GL errors=0" in log and "type=ERROR, severity=HIGH" not in log
results=[l for l in log.splitlines() if re.search(r'\[VoidFx\] (inventory|rift)=',l)]
assert len(results)==15 and all('ok=true' in r and 'arc=0' in r for r in results)
folder=root/re.search(r'\[VoidFx\] output=.*(void-fx-\d+)',log)[1]
items=json.loads((s/'native_skills/void_mesh/index.json').read_text('utf8'))
labels={1016030582:'涡流手雷',2299867342:'口袋奇点',1514173218:'散射手雷',1547656727:'磁性手雷',3232422679:'量子光束'}
audio=json.loads((s/'native_skills/void_mesh/void_grenade_audio.json').read_text('utf8'))
banks={x['sound']:x for x in audio['sound_definitions']}
audio_rows={str(x['inventory_hash']):x for x in audio['works']}
starts=re.findall(r'\[VoidFx\] release_audio=(\d+) sources=\[destiny2mod:native_skills\.void\.grenade\.([0-9a-f]{8})\]',log)
assert len(starts)==8 and set(i for i,_ in starts)==audio_rows.keys()
evidence=[]
for item,clip in starts:
 work=audio_rows[item]
 bank=banks[work['sound']]
 nodes=bank['nodes']
 assert bank['binding']['entry_event']==work['entry_event']
 action,=nodes[work['entry_event']]['actions']
 switch=nodes[nodes[action]['target']]
 assert switch['group']=='C290B13C'
 branch,=switch['switches']['FCE565B9']
 expected={nodes[x['node']]['media'] for x in nodes[branch]['choices']}
 assert clip.upper() in expected,(item,clip,expected)
 evidence.append(f"<li>{item} · {work['sequence']} · {work['entry_event']} → {clip.upper()}</li>")
surface=int(re.search(r'\[VoidFx\] shield_surface=80C333C7 submissions=(\d+)',log)[1])
assert surface>0
print("verified",len(starts),"local grenade source starts and",surface,"shield material submissions")
bodies={x["inventory_hash"]:x for x in json.loads((s/"guardian_grenade_projectiles.json").read_text())["bindings"] if "void_reference" in x and not x["derived"]}
assert len(bodies)==5 and all(not x["derived"] for x in bodies.values())
standalone={1255073825:"虚空尖刺",2809141585:"虚空墙壁",2265076177:"抑制手雷"}
body=['''<!doctype html><html lang="zh"><meta charset="utf-8"><title>虚空技能 · 实机画面对照</title>
<style>body{background:#14131e;color:#f7f5fe;font:16px/1.6 system-ui;margin:32px auto;padding:0 4%;max-width:1080px}p{color:#d4cde6}h2{margin:2.5rem 0 1rem;border-top:1px solid #41334e;padding-top:1.5rem}a{color:#c8abff}section{display:grid;gap:14px;grid-template-columns:repeat(2,1fr)}.cut{display:block;aspect-ratio:1;image-rendering:pixelated;outline:1px solid #58546d;background-repeat:no-repeat;max-width:360px}img{width:100%;display:block}details{margin-top:12px}summary{cursor:pointer;color:#cab3ff}small{font-weight:400;color:#aba6bd}nav{display:flex;gap:18px;flex-wrap:wrap}h3{margin-bottom:0}</style>
<h1>虚空技能 · 实机画面对照</h1>
<p>点击图像查看隔离客户端原始 PNG。每组局部图取自同一次绘制前后，按 RGB 发生变化的区域放大。每层独立采样，像素数不能相加。帧末图另行展示，包含其他图层、手臂和界面。</p>
<p>飞行物按 MC 挂点、碰撞和伤害事件调度。手雷时间帧以按键为起点，每秒 20 刻。材质记录来自实际提交的粒子绘制批次，不能证明每个像素都可见。充能分支、原生触发条件、近战命中、最终听感和光影包未验。</p>
<p>本轮 15 项施放检查中，电弧声音事件包探针均为零。启用 OpenGL 调试回调，连续施放两种裂痕和重载复测期间没有收到 GL 错误。探针仅覆盖本次客户端和采样路径。</p>
<p>亮度提示　手雷核心偏白，边缘偏紫。80C3466F 近距离色差小，单独很难看清。画面差值反映该次提交，不能代表最终肉眼感受。</p>''',f'<a href="../{logfile.name}">开发客户端日志</a><nav>']
for k,v in list(labels.items())+list(standalone.items())+[(4220332374,'圣盾投掷'),(4220332375,'圣盾强袭'),('rift','裂痕')]:
 body.append(f'<a href="#v{k}">{v}</a>')
body.append('</nav><details><summary>七种手雷的本地出手声 · 含重载后复测</summary><p>已核对客户端声源事件、原始序列、声音事件及媒体编号。阶段声音另列。远端播放和最终听感未验。</p><ul>'+''.join(evidence)+'</ul></details>')
def frame(name):
 path=folder/f'{name}-frame.png'
 assert path.is_file(),path
 return f'<a href="{path.name}"><img src="{path.name}"></a>'
def pair(h,part,desc,third=False):
 name=('third-' if third else '')+str(h)+part
 def pic(k):return np.asarray(Image.open(folder/f'{name}-{k}.png').convert("RGB"))
 a,b=map(pic,["before","after"])
 y,x=np.where((a!=b).any(axis=2));n=len(x)
 assert n>0
 lines=[line for line in log.splitlines() if f"[VoidFx] layers={h} " in line]
 logged=dict(s.split('=') for s in re.search(r'pixels=\{([^}]+)',lines[int(third)])[1].split(', '))
 assert logged[part]==str(n),(n,part,lines)
 size=min(min(b.shape[:2])-1,max(42 if third else 108,int(max(np.ptp(x),np.ptp(y))*1.5)));H,W=b.shape[:2]
 l=max(0,min(W-size,int(x.min()+x.max()-size)//2));top=max(0,min(H-size,int(y.min()+y.max()-size)//2))
 delta=np.abs(a[y,x].astype(int)-b[y,x].astype(int)).max(axis=1)
 print(name,n,'peak',delta.max(),'delta>=8',sum(delta>=8))
 body.append(f'<h3>{desc}</h3><p>变化 {n} 像素，其中 {sum(delta>=8)} 个至少有一个通道相差 8 级。单通道最大差值 {delta.max()}。</p><section>')
 for k,caption in [('before','绘制前'),('after','绘制后')]:
  body.append(f'<div>{caption}<a class="cut" href="{name}-{k}.png" style="background-image:url({name}-{k}.png);background-size:{W/size*100}% auto;background-position:{l/(W-size)*100}% {top/(H-size)*100}%"></a></div>')
 body.append('</section>')
sequences=json.loads((s/"native_skills/void_grenades/phase_sequences.json").read_text())["rows"]
roles={"void_hand":"手持","void_hit":"受击","flight":"飞行","contact":"触地","detonation":"引爆","void_field":"持续场","void_edge":"墙壁两侧","void_step":"墙壁分段","void_tip":"墙壁末端","void_end":"结束","child":"子体飞行","impact_child":"子体引爆","child_terminal":"追踪子体引爆"}
observed={}
for item,entries in re.findall(r'\[VoidFx\] native_rasters=(\d+) \{([^}]+)\}',log):
 rows=observed.setdefault(int(item),{})
 for seq,mats in re.findall(r'([a-f0-9]{8})=\[([^\]]+)\]',entries):
  rows.setdefault(seq.upper(),set()).update(mats.split(", "))
if args.guided:
 guided=args.guided.read_text(encoding="utf8",errors="ignore")
 assert all(key in guided for key in ("[VoidFx] PASS","BUILD SUCCESSFUL","[VoidFx] GL errors=0","progress=100","spareCharging=true","arc=0","ok=true"))
 guided_folder=args.guided.resolve().parent/re.search(r'\[VoidFx\] output=.*(void-fx-\d+)',guided)[1]
 hit=re.search(r'\[VoidFx\] native_rasters=1514173218 \{([^}]+)\}',guided)[1]
 branches={seq.upper():set(mats.split(", ")) for seq,mats in re.findall(r'([a-f0-9]{8})=\[([^\]]+)\]',hit)}
 assert set(branches)=={"80C34C4B","80C365D2","80C366FA","80C36721","80C3673D"}
 assert "80C3673D" not in observed[1514173218] and "80C3673A" in observed[1514173218]
 observed[1514173218]["80C3673D"]=branches["80C3673D"]
if args.vortex:
 charged=args.vortex.read_text(encoding="utf8",errors="ignore")
 assert all(key in charged for key in ("[VoidFx] PASS","BUILD SUCCESSFUL","[VoidFx] GL errors=0","progress=100","spareCharging=true","arc=0","ok=true"))
 vortex_folder=args.vortex.resolve().parent/re.search(r'\[VoidFx\] output=.*(void-fx-\d+)',charged)[1]
 hit=re.search(r'\[VoidFx\] native_rasters=1016030582 \{([^}]+)\}',charged)[1]
 extended={seq.upper():set(mats.split(", ")) for seq,mats in re.findall(r'([a-f0-9]{8})=\[([^\]]+)\]',hit)}
 assert set(extended)==set(observed[1016030582])|{"80C34C4B"}
 extra=sorted(extended["80C3652A"]-observed[1016030582]["80C3652A"])
 assert "80C35654" in extra
if args.contacts:
 contacts=args.contacts.read_text(encoding='utf8',errors='ignore')
 assert all(key in contacts for key in ("[VoidFx] PASS","BUILD SUCCESSFUL","[VoidFx] GL errors=0"))
 contact_folder=args.contacts.resolve().parent/re.search(r'\[VoidFx\] output=.*(void-fx-\d+)',contacts)[1]
 runs=re.findall(r'native_rasters=1255073825 .*?80c3646b=\[([^\]]+)\]',contacts)
 assert len(runs)==2 and all("80C36424" in m and "80C36417" in m and "80C44B6A" in m for m in runs)
 body.append('<h2>虚空尖刺 · 接触专项</h2><p>独立施放。第一组贴地，第二组贴墙，投出后移至侧面。第 119 刻仍有残留粒子。专项贴地测试第 20、23、31 刻没有独立帧，下方完整回归保留了这些时刻。</p><section>')
 for prefix in ('','wall-'):
  for tick in (26,53,90,119):
   path=contact_folder/f"{prefix}1255073825-tick-{tick}.png"
   assert path.is_file()
   if tick in (53,90):
    # Directional check in the isolated grey fixture. Limit the sample to
    # the scene and leave the HUD and hand out of the color bounds.
    with Image.open(path) as im:
     pixels=np.asarray(im.convert('RGB'),dtype=np.int16)
    height,width=pixels.shape[:2]
    red,green,blue=pixels[round(.12*height):round(.70*height)].transpose(2,0,1)
    y,x=np.where((blue>190)&(blue-green>18)&(red-green>6)&(red>155))
    assert len(x)>.005*width*height,(path,len(x))
    dx,dy=np.ptp(x),np.ptp(y)
    assert (dx>2*dy if prefix else dy>dx),(path,dx,dy)
    print('Spike colored bounds',path.name,len(x),dx+1,dy+1)
   name=Path(os.path.relpath(path,folder)).as_posix()
   body.append(f'<a href="{name}"><img loading="lazy" src="{name}">第 {tick} 刻</a>')
 body.append('</section>')
phase_audio=json.loads((s/'native_skills/void_grenades/phase_audio.json').read_text())
media={x['id'].lower() for x in phase_audio['media']}
phase_runs=[log]+([guided] if args.guided else [])+([charged] if args.vortex else [])
source_works={(r['sequence'],r['work']):set(r.get('inventory_hashes',[r['inventory_hash']])) for r in phase_audio['works']}
played=set()
for run in phase_runs:
 for item,seq,index in re.findall(r'phase_work=(\d+) seq=(\w+) work=(\d+)',run):
  key=seq.upper(),int(index)
  assert int(item) in source_works[key],(item,key)
  played.add(key)
 for item,sources in re.findall(r'phase_audio=(\d+) sources=\[([^\]]*)\]',run):
  ids=re.findall(r'void\.phases\.([0-9a-f]{8})',sources)
  assert ids and set(ids)<=media,(item,ids)
ordinary={k for k in source_works if k[0] not in ('80C34C4B','80C36470','80A5B9A5')}
if args.guided:assert ordinary<=played,ordinary-played
print('phase Work6 observed',len(played),'of',len(source_works))
body.append(f'<h2>阶段声音</h2><p>实机记录到 {len(played)} / {len(source_works)} 种已绑定工作项。客户端声源事件与素材编号已核对，最终听感未验。</p>')
body.append('<p>播放器尚未支持的原始声音事件</p><ul>'+''.join(f"<li>{q['sequence']} / {q['work']} · {q['sound']} · {q['reason']}</li>"for q in phase_audio['unresolved'])+'</ul>')
for h,title in (labels | standalone).items():
 body.append(f'<h2 id="v{h}">{title} <small>{h}</small></h2>'+frame(h))
 if str(h) in audio_rows:
  assert h in observed,h
  expected={r["sequence"]["sequence"] for r in sequences if r["inventory"]==h}
  missing=set() if args.guided or h!=1514173218 else {"80C3673D"}
  hits={r['sequence']['sequence'] for r in sequences if r['phase']=='void_hit' and h in r['inventories']}
  assert set(observed[h])-hits==expected-missing,(h,set(observed[h])^(expected-missing))
  flight,={r["sequence"]["sequence"] for r in sequences if r["inventory"]==h and r["phase"]=="flight"}
  assert observed[h].get(flight),(h,flight)
  print("grenade",h,"submitted",sorted(observed[h]),"not observed",sorted(expected-set(observed[h])))
  body.append("<h3>飞行与落地连续采样</h3><section>")
  for tick in (13,16,20,23,26,31,38,53,75,90,119):
   name=f"{h}-tick-{tick}.png"
   assert (folder/name).is_file(),name
   body.append(f'<a href="{name}"><img loading="lazy" src="{name}">第 {tick} 刻</a>')
  if h==1016030582 and args.vortex:
   body.append("</section><h3>混沌加速蓄力至 100% 后投掷</h3><p>本次蓄力场相对普通场多记录到的材质有 "+ "、".join(extra)+"。本页下方序列列表记录普通投掷。</p><section>")
   for tick in (13,20,26,38,53,75,119):
    shot=vortex_folder/f"{h}-tick-{tick}.png"
    assert shot.is_file(),shot
    name=Path(os.path.relpath(shot,folder)).as_posix()
    body.append(f'<a href="{name}"><img loading="lazy" src="{name}">松开后第 {tick} 刻</a>')
  if h==1514173218 and args.guided:
   body.append("</section><h3>混沌加速蓄力至 100% 后投掷</h3><p>普通子体引爆记录到 80C3673A。单独蓄力测试记录到 80C3673D，未同时播放普通引爆。两条分支的对应关系按 MC 追踪状态选择。</p><section>")
   for tick in (13,20,26,38,53,75,119):
    shot=guided_folder/f"{h}-tick-{tick}.png"
    assert shot.is_file(),shot
    name=Path(os.path.relpath(shot,folder)).as_posix()
    body.append(f'<a href="{name}"><img loading="lazy" src="{name}">松开后第 {tick} 刻</a>')
  body.append("</section><details open><summary>粒子序列与本轮实机材质</summary>")
  for r in sequences:
   if r["inventory"]!=h and not (r["phase"]=="void_hit" and h in r["inventories"]):continue
   if h==3232422679 and r['phase']=='child':continue
   key=r["sequence"]["sequence"]
   tags=observed[h].get(key,set())
   body.append(f'<p>{roles[r["phase"]]} · {key} · {len(tags)} 种材质<br><small>'+("、".join(sorted(tags)) or "本轮未记录该序列的独立绘制批次")+"</small></p>")
  phase_events=re.findall(rf'phase_work={h} seq=(\w+) work=(\d+) event=(\d+) at=([^\r\n]+)',log)
  phase_clips=re.findall(rf'phase_audio={h} sources=\[([^\]]*)\]',log)
  ids=re.findall(r'void\.phases\.([a-f0-9]{8})',str(phase_clips))
  assert set(ids)<=media
  body.append(f'<p>阶段声音记录了 {len(phase_events)} 个工作项启动和 {len(ids)} 次客户端声源事件。</p>')
  if h==3232422679:
   points={event:pos for seq,work,event,pos in phase_events if seq=='80c36794'}
   assert len(set(points.values()))>=2,points
   body.append("<p>量子光束主弹与子体共享飞行和接触序列。80C36794 工作项触发位置为 "+"、".join(points.values())+"。</p>")
  body.append("</details>")
 if h in bodies:
  r=bodies[h]
  pair(h,'-body',f"主弹体　{r['entity']} → {r['model']} → {r['material']}")
  body.append('<p>原版虚空实体与其他属性共享此模型和底图。第一条实体引用按 MC 主弹体挂载，不继承其他属性的粒子、声音和时钟。</p>')
 for r in items['routes']:
  if r['inventory']!=h:continue
  code=r['particle'];layer=items['layers'][code]
  part={'80C3218F':'-outer','80C32188':'','80C328E7':''}.get(code,'-'+code)
  pair(h,part,f"{r['sequence']} / 工作项 {r['work']}　{code} → {layer['program']} → {layer['material']} <small>{layer['lifetime']:.3f} 秒</small>")
 if h in (1016030582,2299867342):
  pair(h,'','资源重载后第三人称核心层',True)
  body.append('<details><summary>第三人称帧末画面</summary>'+frame('third-'+str(h))+'</details>')
h=4220332374
body.append(f'<h2 id="v{h}">圣盾投掷</h2><p>观察者在投出后移动到飞行路径旁，查看原材质的侧向表现。正对轨迹时原有角度衰减和施放手臂会影响可见度。</p>')
for k,t in [('-trail','80C3601F 拖尾'),('-edge','80C36016 盾缘')]:
 pair(h,k,t)
if args.shield_reference:
 old=args.shield_reference.resolve()
 prior=old.read_text(encoding="utf8",errors="ignore")
 assert old.parent==root and "[VoidFx] PASS" in prior
 ref=re.search(r'\[VoidFx\] output=.*(void-fx-\d+)',prior)[1]
 paths=[f"../{ref}/4220332374-trail-{k}.png" for k in ("before","after")]
 a,b=[np.asarray(Image.open(folder/q).convert("RGB")) for q in paths]
 delta=np.abs(a.astype(int)-b.astype(int)).max(axis=2)
 count=int((delta>0).sum())
 assert f"-trail={count}" in prior
 body.append(f'<h3>补充侧视对照 · 上一次构建</h3><p>上次的圣盾绘制代码相同，采样时刻不同。此处来自<a href="../{old.name}">上次运行</a>，不计入本次结果。拖尾改变 {count} 个像素，单通道最大差值 {delta.max()}。</p>')
 body.append('<section>'+''.join(f'<a href="{q}"><img src="{q}"></a>' for q in paths)+'</section>')
for h in (4220332374,4220332375):
 if h==4220332375:body.append(f'<h2 id="v{h}">圣盾强袭</h2><p>第三人称冲刺，盾体 80C3813B。原图 80C38165、控制图 80C38162 和法线 80C38166 由材质 80C333C7 的 MC 移植版采样，记录到 {surface} 次材质提交。MC 左前臂挂载，未验证原生挂点，未接入命中层与原引擎的延迟光照。</p>')
 body.append('<section>')
 assert list(folder.glob(f'{h}-*-frame.png'))
 for f in sorted(folder.glob(f'{h}-*-frame.png'),key=lambda x:int(x.stem.split('-')[1])):
  body.append(frame(f.stem[:-6]))
 body.append('</section>')
body.append('<h2 id="vrift">虚空术士裂痕</h2>')
for h,title in [(2209081649,'治愈裂痕'),(2209081648,'强能裂痕')]:
 event=next(x for x in log.splitlines() if f'[VoidFx] rift={h} ' in x)
 material=re.search(r'material=(\w+)',event)[1]
 frames=re.search(r'frames=(\d+)',event)[1]
 assert "retired=true" in event and "ok=true" in event
 body.append(f'<h2>{title} <small>{h}</small></h2><p>实机投影材质 {material}，{frames} 次客户端采样命中实际绘制记录。{("自然到期" if h==2209081649 else "主动清除")}后场景实例已退出。</p><a href="{h}-frame.png"><img src="{h}-frame.png"></a>')
# A material submission is evidence for a sequence/material pair, not for
# every emitter that may share that pair. Keep dormant actors out of totals.
pairs={key:set(mats) for by_seq in observed.values() for key,mats in by_seq.items()}
if args.vortex:
 for key,mats in extended.items():pairs[key].update(mats)
report=folder/'grenade-materials.csv'
missing=[]
with (s.parents[4]/'docs/VOID_GRENADE_BINDINGS.csv').open(encoding='utf-8-sig') as src,report.open('w',encoding='utf-8-sig',newline='') as dst:
 writer=csv.writer(dst)
 writer.writerow(['粒子','光栅材质','序列与工作项','同序列同材质提交记录'])
 for row in csv.DictReader(src):
  for entry in row['序列与工作项'].split(' | '):
   key=entry.split('/')[0]
   present=row['光栅材质'] in pairs.get(key,set())
   result='有' if present else '本次未观察到' if key in pairs else '未选择分支'
   writer.writerow([row['粒子'],row['光栅材质'],entry,result])
   if key in pairs and not present:missing.append(entry+' · '+row['粒子']+' → '+row['光栅材质'])
body.append('<h2>手雷材质提交核对</h2><p>共记录 '+str(len(pairs))+' 个不同的源序列。多个粒子可共享材质，提交记录无法证明每个粒子都显示在屏幕上。<a href="grenade-materials.csv">查看完整逐项清单</a></p>')
body.append('<p>已绑定序列中，本轮未观察到对应材质的工作项</p><ul>'+''.join('<li>'+line+'</li>' for line in missing)+'</ul>')
print('unobserved sequence/material pairs',missing)
(folder/'index.html').write_text('\n'.join(body)+'</html>',encoding='utf8')
from html.parser import HTMLParser
class Check(HTMLParser):
 def handle_starttag(self,tag,attrs):
  for k,url in attrs:
   if k in ('src','href') and not url.startswith('#'):assert (folder/url).is_file(),url
Check().feed((folder/'index.html').read_text('utf8'))
print(folder, len(body))
