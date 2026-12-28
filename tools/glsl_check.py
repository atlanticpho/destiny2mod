#!/usr/bin/env python3
"""本地 GLSL 编译检查（不需要开游戏）。

为什么要它：core shader 只在游戏运行时编译，编译失败会 **静默回退旧粒子动画**，
表现就是"怎么放的是旧动画"。2026-09-17 就是被这个坑了一次（d2_pulse_core.fsh 第 110 行）。

用 moderngl 建一个独立 GL 上下文（本机驱动 = 游戏同一驱动），逐个编译 d2_pulse_*.fsh/vsh。
用法：python tools/glsl_check.py [--dir 目录]
"""
from __future__ import annotations

import argparse
import pathlib
import re
import sys

try:
    import moderngl
except ImportError:
    print('需要 moderngl：pip install moderngl')
    raise SystemExit(2)

DEFAULT = pathlib.Path(__file__).resolve().parents[1] / 'src/main/resources/assets/minecraft/shaders/core'


# GLSL 保留字：拿来当变量名会直接编译失败（2026-09-17 的 "patch" 事故）
RESERVED = ('patch', 'sample', 'filter', 'common', 'partition', 'active', 'interface', 'buffer',
            'template', 'resource', 'subroutine', 'namespace', 'using', 'class', 'union', 'enum',
            'typedef', 'extern', 'static', 'inline', 'asm', 'packed', 'half', 'fixed', 'double',
            'long', 'short', 'unsigned', 'sizeof', 'cast', 'flat', 'smooth', 'noperspective',
            'centroid', 'coherent', 'volatile', 'restrict', 'readonly', 'writeonly', 'shared')


def reserved_hits(src: str):
    out = []
    for i, line in enumerate(src.splitlines(), 1):
        code = line.split('//')[0]
        for w in RESERVED:
            if re.search(r'\b%s\b' % re.escape(w), code):
                out.append((i, w, line.strip()[:80]))
    return out


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument('--dir', default=str(DEFAULT))
    ap.add_argument('--all', action='store_true', help='检查目录下全部 shader，而不只是 d2_pulse_*')
    a = ap.parse_args(argv)

    root = pathlib.Path(a.dir)
    ctx = moderngl.create_standalone_context()
    print('GL: %s' % ctx.info['GL_VERSION'])
    files = sorted(root.glob('*.fsh' if a.all else 'd2_pulse_*.fsh')) \
        + sorted(root.glob('*.vsh' if a.all else 'd2_pulse_*.vsh'))
    if not files:
        print('没找到 shader 文件：', root)
        return 1

    bad = 0
    for p in files:
        src = p.read_text(encoding='utf-8')
        non_ascii = [(i + 1, l) for i, l in enumerate(src.splitlines())
                     if any(ord(ch) > 127 for ch in l)]
        kinds = 'fsh' if p.suffix == '.fsh' else 'vsh'
        err = None
        try:
            if kinds == 'fsh':
                ctx.program(fragment_shader=src)
            else:
                ctx.program(vertex_shader=src)
            status = 'OK'
        except Exception as ex:
            status = '编译失败'
            err = ex
            bad += 1
        print('%-28s %-6s  非ASCII行 %d' % (p.name, status, len(non_ascii)))
        if err is not None:
            print('   ' + str(err).replace('\n', '\n   ')[:1500])
            if non_ascii:
                print('   （含非 ASCII 的行：%s）' % ', '.join(str(n) for n, _ in non_ascii[:12]))
    print('\n结论：%s' % ('全部编译通过' if bad == 0 else '%d 个文件编译失败' % bad))
    return 1 if bad else 0


if __name__ == '__main__':
    sys.exit(main())
