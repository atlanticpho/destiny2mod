#!/usr/bin/env python3
"""从参考录像里量脉冲手雷的**节奏与分层时序**（不是量"像不像"，是量节奏本身）。

量出来的东西直接对应代码里的常量：
    * 脉冲发数与间隔      → ArcAbilityRules.PULSE_COUNT / PULSE_INTERVAL
    * 单发脉冲的起/落时长  → PulseAppearance 各层的 envelope(rise, hold, decay)
    * 各层的相对寿命       → 白核/球壳/电弧/地面环/碎屑 谁先消失

用法：
    python tools/measure_pulse_video.py --video 录像.mp4 [--fps 60] [--out build/pulse_measure]
    python tools/measure_pulse_video.py --frames build/my_frames      # 已经抽好帧的情况

依赖：ffmpeg（--video 模式）、numpy、PIL。
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path

import argparse
import json
import pathlib
import shutil
import statistics
import subprocess
import sys

import numpy as np
from PIL import Image, ImageDraw


def extract(video: pathlib.Path, out: pathlib.Path, fps: int) -> list[pathlib.Path]:
    exe = shutil.which('ffmpeg')
    if not exe:
        print('!! 找不到 ffmpeg。请先装 ffmpeg，或用 --frames 指定已抽好的帧目录。')
        raise SystemExit(2)
    out.mkdir(parents=True, exist_ok=True)
    cmd = [exe, '-y', '-loglevel', 'error', '-i', str(video),
           '-vf', 'fps=%d' % fps, str(out / 'f_%05d.png')]
    print('抽帧：', ' '.join(cmd))
    subprocess.run(cmd, check=True)
    frames = sorted(out.glob('f_*.png'))
    print('抽到 %d 帧（%d fps）' % (len(frames), fps))
    return frames


def metrics(p: pathlib.Path) -> dict:
    a = np.asarray(Image.open(p).convert('RGB')).astype(np.int16)
    r, g, b = a[:, :, 0], a[:, :, 1], a[:, :, 2]
    blue = (b > 190) & ((b - r) > 55)
    white = (r > 235) & (g > 240) & (b > 245)
    arc = (b > 225) & ((b - r) > 65)
    m = {
        'blue': int(blue.sum()),
        'white': int(white.sum()),
        'arc': int(arc.sum()),
        'lum': float((0.2126 * r + 0.7152 * g + 0.0722 * b).mean()),
    }
    if m['blue'] > 30:
        ys, xs = np.nonzero(blue)
        diag = float(np.hypot(a.shape[0], a.shape[1]))
        m['r90'] = float(np.percentile(np.hypot(ys - ys.mean(), xs - xs.mean()), 90) / diag)
        m['cy'] = float(ys.mean())
    if m['white'] > 30:
        ys, xs = np.nonzero(white)
        m['core_r'] = float(np.sqrt(m['white'] / np.pi) / float(np.hypot(a.shape[0], a.shape[1])))
    return m


def detect_pulses(mass: np.ndarray, fps: int, min_gap_s=0.25, thresh=0.35):
    """在蓝质量曲线上找脉冲：局部极大 + 阈值 + 最小间隔。"""
    if mass.max() <= 0:
        return []
    x = (mass - np.median(mass)) / max(mass.max() - np.median(mass), 1)
    peaks = []
    gap = int(min_gap_s * fps)
    for i in range(1, len(x) - 1):
        if x[i] < thresh or x[i] < x[i - 1] or x[i] < x[i + 1]:
            continue
        if peaks and i - peaks[-1] < gap:
            if x[i] > x[peaks[-1]]:
                peaks[-1] = i
            continue
        peaks.append(i)
    return peaks


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument('--video')
    ap.add_argument('--frames')
    ap.add_argument('--fps', type=int, default=60)
    ap.add_argument('--out', default='build/pulse_measure')
    a = ap.parse_args(argv)

    out = _project_path(pathlib.Path(a.out))
    out.mkdir(parents=True, exist_ok=True)
    if a.video:
        frames = extract(_project_path(pathlib.Path(a.video)), out / 'frames', a.fps)
    elif a.frames:
        frames = sorted(_project_path(pathlib.Path(a.frames)).glob('*.png'))
        print('自带帧 %d 张' % len(frames))
        if not frames:
            print('!! 目录里没有 png')
            return 2
    else:
        print(__doc__)
        return 1

    rows = [metrics(p) for p in frames]
    fps = float(a.fps)
    mass = np.array([r['blue'] for r in rows], dtype=np.float64)
    print('\n帧号   时间(s)  蓝质量      r90(归一) 白核     细丝px')
    for i, r in enumerate(rows):
        print('%5d %8.3f %9d %9.3f %8d %9d'
              % (i + 1, (i + 1) / fps, r['blue'], r.get('r90', 0.0), r['white'], r['arc']))

    peaks = detect_pulses(mass, fps)
    print('\n=== 检测到的脉冲：%d 发 ===' % len(peaks))
    times = [ (p + 1) / fps for p in peaks ]
    for k, (p, t) in enumerate(zip(peaks, times)):
        print('  第 %d 发  t=%.3fs  峰值蓝质量=%d' % (k + 1, t, int(mass[p])))
    if len(times) > 1:
        gaps = [round(times[i + 1] - times[i], 3) for i in range(len(times) - 1)]
        print('  间隔：%s  中位 %.3fs  → 换算 %d tick'
              % (gaps, statistics.median(gaps), round(statistics.median(gaps) * 20)))

    # 单发脉冲的衰减形状（用于定 envelope 的落时长）
    print('\n=== 单发脉冲的衰减（以峰值为 1.000）===')
    for p in peaks[:3]:
        prof = []
        for dt_s in (0.05, 0.10, 0.15, 0.20, 0.25, 0.30, 0.40):
            j = p + int(round(dt_s * fps))
            if j < len(mass) and mass[p] > 0:
                prof.append('%+.2fs:%.2f' % (dt_s, mass[j] / mass[p]))
        print('  t=%.3fs  %s' % ((p + 1) / fps, '  '.join(prof)))

    # 峰值帧接触表（方便我肉眼看形状）
    strip_n = min(len(peaks), 6)
    if strip_n:
        ims = []
        for p in peaks[:strip_n]:
            im = Image.open(frames[p]).convert('RGB')
            im.thumbnail((300, 300))
            ims.append(((p + 1) / fps, im))
        w = sum(i.width for _, i in ims) + 10 * (len(ims) + 1)
        h = max(i.height for _, i in ims) + 30
        canvas = Image.new('RGB', (w, h), (12, 13, 18))
        dr = ImageDraw.Draw(canvas)
        x = 10
        for t, im in ims:
            canvas.paste(im, (x, 24))
            dr.text((x, 8), 'peak t=%.3fs' % t, fill=(210, 216, 230))
            x += im.width + 10
        dst = out / 'peaks.png'
        canvas.save(dst)
        print('\n峰值帧接触表：', dst)

    (out / 'measure.json').write_text(json.dumps(
        {'fps': fps, 'frames': len(frames), 'peaks_s': times,
         'intervals_s': [round(times[i + 1] - times[i], 4) for i in range(len(times) - 1)],
         'per_frame': rows}, ensure_ascii=False, indent=1), encoding='utf-8')
    print('原始数据：', out / 'measure.json')

    print('\n=== 给代码的换算建议 ===')
    if len(times) > 1:
        med = statistics.median([times[i + 1] - times[i] for i in range(len(times) - 1)])
        print('  PULSE_INTERVAL ≈ %d tick（%0.3fs）' % (round(med * 20), med))
    print('  单发脉冲的落时长看上面"衰减"那行：降到 25% 的时间 × 20 ≈ 该层 decay tick')
    return 0


if __name__ == '__main__':
    sys.exit(main())
