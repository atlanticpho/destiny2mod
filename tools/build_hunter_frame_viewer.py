"""Create an offline, one-decoded-frame-at-a-time reference viewer (no resampling)."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json

ROOT=_project_path(Path(__file__)).resolve().parents[1]
OUT=_project_path(ROOT/'art/motion_reference/hunter_20260913')
segments={p.parent.name:json.loads(p.read_text(encoding='utf-8'))['frames'] for p in sorted((OUT/'fullframes').glob('*/frames.json'))}
page='''<!doctype html><html lang="zh-CN"><meta charset="utf-8">
<title>猎人动作逐帧参考 · 2026-09-13</title>
<style>body{margin:0;background:#14181e;color:#e7ebef;font:16px system-ui}header{padding:14px 22px;display:flex;gap:12px;align-items:center;flex-wrap:wrap}button,select{font:inherit;background:#293543;color:inherit;border:1px solid #627488;padding:6px 12px}main{text-align:center}img{display:block;margin:auto;max-width:100%;max-height:79vh;object-fit:contain}input{width:75%;margin:18px}small{color:#b5c1cf}#info{font-variant-numeric:tabular-nums}a{color:#8fd5ff}</style>
<header><strong>连续原帧</strong><select id="segment" aria-label="动作片段"></select><button id="prev">← 上一帧</button><button id="play">慢放</button><button id="next">下一帧 →</button><select id="speed" aria-label="播放速度"><option value="4">¼ 速度</option><option value="2">½ 速度</option><option value="1">原速</option></select><span id="info"></span></header>
<main><img id="frame" alt="视频原始帧"><input id="seek" aria-label="帧序号" type="range" min="0" value="0" step="1"><br><small>左右方向键逐帧，空格播放/暂停。保留解码时间戳；即使慢放也不跳帧。点击图像查看完整分辨率。</small></main>
<script>const data=__DATA__;const sel=document.querySelector('#segment'),pic=document.querySelector('#frame'),seek=document.querySelector('#seek'),info=document.querySelector('#info'),play=document.querySelector('#play');let i=0,timer=null,playing=false;
for(const n of Object.keys(data)){const o=document.createElement('option');o.value=n;o.textContent=n;sel.append(o)}
sel.value='marksman_left';
function stop(){playing=false;clearTimeout(timer);play.textContent='慢放'}
function show(){pic.onload=null;const a=data[sel.value];i=Math.max(0,Math.min(a.length-1,i));seek.max=a.length-1;seek.value=i;const f=a[i];pic.src='fullframes/'+sel.value+'/'+f.file;info.textContent=`${i+1} / ${a.length} 帧 · ${Number(f.time_seconds).toFixed(4)} s · 解码帧 ${f.decoder_frame}`}
function schedule(){if(!playing)return;const a=data[sel.value];if(i>=a.length-1){stop();return}const dt=Math.max(.001,a[i+1].time_seconds-a[i].time_seconds)*1000*Number(document.querySelector('#speed').value);timer=setTimeout(()=>{i++;show();if(pic.complete)schedule();else pic.onload=schedule},dt)}
function toggle(){if(playing){stop();return}if(i===data[sel.value].length-1)i=0;playing=true;play.textContent='暂停';show();schedule()}
sel.onchange=()=>{stop();i=0;show()};seek.oninput=()=>{stop();i=Number(seek.value);show()};document.querySelector('#prev').onclick=()=>{stop();i--;show()};document.querySelector('#next').onclick=()=>{stop();i++;show()};play.onclick=toggle;pic.onclick=()=>window.open(pic.src,'_blank');
document.addEventListener('keydown',e=>{if(e.target.tagName==='SELECT')return;if(['ArrowLeft','ArrowRight',' '].includes(e.key))e.preventDefault();if(e.key===' ')toggle();else if(e.key==='ArrowLeft'||e.key==='ArrowRight'){stop();i+=e.key==='ArrowLeft'?-1:1;show()}});show();</script></html>'''
(OUT/'逐帧查看.html').write_text(page.replace('__DATA__',json.dumps(segments,ensure_ascii=False)),encoding='utf-8')
print('Wrote viewer:',sum(map(len,segments.values())),'frames in',len(segments),'segments')
