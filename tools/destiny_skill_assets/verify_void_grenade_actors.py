"""Cross-check real-client held and Work29 recipient draws against the packaged emitters."""
import argparse
from pathlib import Path
import json
import re

parser=argparse.ArgumentParser(description=__doc__)
parser.add_argument('log',type=Path)
args=parser.parse_args()
log=args.log.read_bytes()
log=log.decode('utf16' if log.startswith(b'\xff\xfe') else 'utf8',errors='replace')
assert all(k in log for k in ('[VoidFx] PASS','BUILD SUCCESSFUL','[VoidFx] GL errors=0'))
folder=args.log.resolve().parent/re.search(r'\[VoidFx\] output=.*(void-fx-\d+)',log)[1]
resources=Path(__file__).resolve().parents[2]/'src/main/resources/assets/destiny2mod/native_skills/void_grenades'
emitters=json.loads((resources/'emitters.json').read_bytes())['works']
def by_work(sequence):
 return {x['work_index']:{p['particle'] for p in x['particles']} for x in emitters if x['sequence']==sequence}
hand=by_work('80C34C4B')
hit=by_work('80A5B9A5')
assert len(hand)==50 and len(hit)==3
cases=re.findall(r'\[VoidFx\] inventory=(\d+) paid=true [^\r\n]*arc=0 [^\r\n]*ok=true',log)
extended='[VoidFx] viewing spike subject' in log
assert len(cases) in ((9,10) if extended else (8,))
sheets=['''<!doctype html><html lang="zh-CN"><meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>虚空手雷 · 施放与受击</title>
<style>body{background:#100e1b;color:#eee9ff;max-width:1260px;margin:auto;padding:32px;font:16px/1.65 system-ui}
small,code{color:#cbc2e9;overflow-wrap:anywhere}section{display:grid;grid-template-columns:repeat(auto-fit,minmax(min(100%,385px),1fr));gap:12px}
img{width:100%;display:block}a{color:#d6c8ff;text-decoration:none}h2{margin-top:2em;border-top:1px solid #605870;padding-top:.7em}
summary{cursor:pointer}details{padding:.6em 0}h1{line-height:1.3}</style>
<h1>虚空手雷 · 手持与受击实机核对</h1>
<p>2026-12-13　第一人称　8 组施放　36 种手持粒子　3 种受击粒子　0 个 OpenGL 错误</p>
<p>工作项取自实际启动回调，粒子编号来自客户端绘制批次。截图按采样时刻保存，点击查看原图。编号齐全不能证明每种粒子都能被单独看清。</p>
<p>MC 使用视线左下方的手持位置。蓄力中央有白色高亮，受击碎光较细。坚不可摧不触发术士消耗分支，父通道 31F2C947 对应 consume_begin，原版起始信号持续时长未证实。EE02C835 保持原始初值 0。剩余声音和尖刺视角效果未计入本次验收。</p>''']
if extended:
 sheets[0]=sheets[0].split('<p>MC 使用')[0].replace('第一人称　8 组','第一与第三人称　%d 组'%len(cases))
 sheets.append('<p>手持绑定在 MC 左手外沿，第一人称使用术士保持动作。泰坦格挡扣费时检查术士特效未触发。尖刺用真实目标的相机取景，点击截图查看原图。</p>')
 sheets.append('<nav><a href="#case-0">手持</a>　<a href="#case-3">目标受击</a>　<a href="#case-6">尖刺视角</a>　<a href="#audio">九条声音</a>　<a href="#sky">像素测量</a></nav>')
evidence=[]
for i,(item,name) in enumerate(zip(cases,['散射 · 混沌加速','磁性 · 手持超新星','涡流 · 坚不可摧负例','量子光束 · 子体直击','磁性 · 引爆','压制 · 引爆','尖刺 · 持续命中','虚空墙壁 · 持续命中'])):
 works={int(n) for n in re.search(rf'actor={i} works=\[([^\]]*)\] expected=\d+ ok=true',log)[1].split(', ') if n}
 tags=set(re.search(rf'actor_rasters={i} \[([^\]]*)\]',log)[1].split(', '))-{''}
 src=hand if i<3 else hit
 if i==0:expected={k for k in hand if k<28}
 elif i==1:expected={k for k in hand if k>=42}
 elif i==2:expected=set()
 else:expected=set(hit)
 assert works==expected,(i,expected^works)
 selected=set().union(*(src[w] for w in works))
 assert tags==selected,(i,selected^tags)
 evidence.append(dict(inventory=item,case=name,works=sorted(works),particles=sorted(tags)))
 sheets.append(f'<h2 id="case-{i}">{i+1}　{name}</h2><small>{item}　{len(works)} 个工作项　{len(tags)} 种粒子</small>')
 frames={int(p.stem.split("-")[-1]):p for p in folder.glob(f'actor-{i}-{item}-tick-*.png')}
 assert len(frames)>=9
 if i<3:assert 202 in frames
 def frame(t):
  path=frames[t]
  label={201:'蓄力中',202:'满蓄' if i!=2 else '持续扣费',203:'第一人称保持',204:'第三人称背面',205:'第三人称正面'}.get(t,f'松手后第 {t} 刻')
  if extended and i==6:
   label={28:'投掷者视角',32:'受击者视角',48:'喷流中',68:'喷流中',76:'离开后的过渡',88:'离开后恢复'}.get(t,'采样')+f' · 第 {t} 刻'
  return f'<a href="{path.name}"><img loading="lazy" src="{path.name}" alt="{label}">{label}</a>'
 main=[201,202,26] if i<3 else [26,31,38] if i in (3,4) else [31,38,53]
 if extended and i<3:main=[202,203,204,205]
 if extended and i in (4,5):main=[20,38,53]
 if extended and i==7:main=[26,38,53]
 if extended and i==6:main=[28,32,48,68,76,88]
 sheets.append('<section>'+''.join(frame(t) for t in main if t in frames)+'</section><details><summary>查看全部采样和工作项</summary><section>')
 sheets.extend(frame(t) for t in sorted(frames) if t not in main)
 sheets.append('</section><code>'+'<br>'.join(f'W{k}　'+', '.join(sorted(src[k])) for k in sorted(works))+'</code></details>')
if extended:
 import hashlib,wave,numpy as np
 assert cases[8]=='1016030582'
 sheets.append('<h2>9　涡流 · 持续区域</h2><section>')
 for tick in (26,53,90):
  src=f'actor-8-{cases[8]}-tick-{tick}.png'
  assert (folder/src).exists()
  sheets.append(f'<a href="{src}"><img loading="lazy" src="{src}">第 {tick} 刻</a>')
 if len(cases)==10:
  assert cases[9]=='1514173218'
  sheets.append('</section><h2>10　散射 · 普通子体</h2><section>')
  for tick in (23,26,38):
   src=f'actor-9-{cases[9]}-tick-{tick}.png'
   assert (folder/src).exists()
   sheets.append(f'<a href="{src}"><img loading="lazy" src="{src}">第 {tick} 刻</a>')
 sheets.append('</section><h2 id="audio">新增声音 · 分轨回放</h2><p>取自实机送往 OpenAL 的流，每项最多保存前 4 秒。分轨在空间衰减与最终混音之前，同一工作项的多次播放可能拼接。尖刺飞行使用源参数合成。</p><section>')
 labels={('80C34C4B',27):'普通满蓄',('80C34C4B',75):'超新星满蓄',('80A5B9A5',0):'受击目标',('80C363B3',5):'尖刺飞行',
         ('80C3646B',22):'尖刺喷流',('80C36362',0):'墙壁落点',('80C3638B',6):'墙壁扩散',('80C3652A',0):'涡流区域',('80C36470',0):'尖刺受击视角'}
 tracks=json.loads((resources/'phase_audio.json').read_bytes())
 starts={(a.upper(),int(b)) for a,b in re.findall(r'phase_work=\d+ seq=(\w+) work=(\d+)',log)}
 # Compare actual pixels away from the beam and HUD in the fixed QA scene.
 # This measures visibility and retirement, not original colour fidelity.
 from PIL import Image
 def pixels(i,t):
  with Image.open(next(folder.glob(f'actor-{i}-*-tick-{t}.png'))) as img:
   return np.asarray(img,dtype=np.float32)[:,:,:3]
 def edge(t):
  img=pixels(6,t)
  h,w=img.shape[:2]
  return img[round(130*h/720):round(180*h/720),round(15*w/1280):round(85*w/1280)].mean((0,1),dtype=np.float64).round(1).tolist()
 edge_samples={t:edge(t) for t in (28,32,48,68,76,80,88,96)}
 hand_samples={}
 for i in range(3):
  img=pixels(i,203)
  h,w=img.shape[:2]
  hand_samples[i]=int((img[:round(.75*h),:round(610*w/1280)].min(axis=2)>242).sum())
 print('Upper-left sky',edge_samples,'Held highlights',hand_samples)
 (folder/'screen.json').write_text(json.dumps(dict(sky_rgb=edge_samples,held_highlights=hand_samples),indent=2),encoding='utf8')
 sheets.append(f'<details id="sky" open><summary>画面取样</summary><p>尖刺视角左上方天空区域的平均 RGB，避开喷流和 HUD。28 刻为投掷者，32 至 68 刻为受击目标，72 刻移出，80 至 96 刻仍是目标视角。</p><code>{edge_samples}</code><p>手持采样 203，左侧画面中三个通道都超过 242 的像素数，按普通满蓄、手持超新星和消耗排序。该值只说明高亮可见。</p><code>{list(hand_samples.values())}</code></details>')
 measurements=[]
 all_samples=[]
 grenade_audio=[w for w in tracks['works'] if w['inventory_hash'] in {int(i) for i in cases}|{0}]
 assert len(grenade_audio)==24 and not tracks['unresolved']
 for row in grenade_audio:
  key=row['sequence'],row['work']
  if len(cases)<10 and key not in labels:continue
  assert key in starts,key
  file=folder/f"{key[0]}-{key[1]}-{row['sound']}-2.pcm".lower()
  pcm=file.read_bytes()
  samples=np.frombuffer(pcm,dtype='<i2').reshape(-1,2).astype('float64')/32768.
  rms=float(np.sqrt(np.mean(samples**2)))
  peak=float(np.abs(samples).max())
  assert rms>0 and peak>0,key
  db=round(float(20*np.log10(rms)),2)
  sec=round(len(samples)/48000,3)
  all_samples.append(dict(sequence=key[0],work=key[1],sound=row['sound'],seconds=sec,rms_dBFS=db,peak=peak))
  if key not in labels:continue
  wav=file.with_suffix('.wav')
  with wave.open(str(wav),'wb') as out:
   out.setparams((2,2,48000,0,'NONE','not compressed'))
   out.writeframes(pcm)
  measurements.append(dict(name=labels[key],sequence=key[0],work=key[1],sound=row['sound'],seconds=sec,peak=peak,rms_dBFS=db,pcm_sha256=hashlib.sha256(pcm).hexdigest()))
  sheets.append(f'<div><b>{labels[key]}</b>　{db} dBFS<br><small>{key[0]} W{key[1]}　{row["sound"]}</small><br><audio controls preload="none" src="{wav.name}"></audio></div>')
 assert len(measurements)==len(labels)
 if len(cases)==10:
  assert len(all_samples)==24
  (folder/'all-work6.json').write_text(json.dumps(all_samples,indent=2),encoding='utf8')
  sheets.append('<p><a href="all-work6.json">24 个工作项的采样值</a>　<a href="particles.json">粒子编号</a>　<a href="screen.json">画面取样</a></p>')
 sheets.append('</section>')
 print([(m['name'],m['rms_dBFS'],round(m['peak'],3)) for m in measurements])
 (folder/'audio.json').write_text(json.dumps(measurements,indent=2,ensure_ascii=False),encoding='utf8')
assert len(set.union(*(set(r['particles']) for r in evidence[:3])))==36
(folder/'particles.json').write_text(json.dumps(evidence,ensure_ascii=False,indent=2),encoding='utf8')
(folder/'index.html').write_text('\n'.join(sheets)+'</html>',encoding='utf8')
print(folder,[(r['case'],len(r['particles'])) for r in evidence])
