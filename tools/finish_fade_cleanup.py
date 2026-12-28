"""收尾：淡入淡出改为"按片段声明、缺省 0"之后的两个遗漏点。

1. `guardian_animations/slide.json` 是**手写资源**（不属于任何 rig），它的入场/退场过渡本来就依赖
   淡入淡出，所以在它自己身上显式声明 `blend_in_ticks: 2 / blend_out_ticks: 3`
   （否则默认 0 = 完整播放，但入场/退场会硬切，`GuardianMovementChecks` 的 "Slide entry/exit snapped" 会失败）。
2. `tools/tests/thundercrash_assets.py` 里 `thundercrash_flight` 的 blend 断言改为"缺省即 0"，
   这样导出器就不需要再为它写死 blend 字段。
"""
import json, pathlib

ROOT = pathlib.Path(__file__).resolve().parents[1]
SLIDE = ROOT / 'src/main/resources/assets/destiny2mod/guardian_animations/slide.json'
TEST = ROOT / 'tools/tests/thundercrash_assets.py'


def patch_slide():
    data = json.loads(SLIDE.read_text(encoding='utf-8'))
    if 'blend_in_ticks' in data:
        return 'slide.json 已声明 blend，跳过'
    data['blend_in_ticks'] = 2
    data['blend_out_ticks'] = 3
    SLIDE.write_text(json.dumps(data, indent=2) + '\n', encoding='utf-8')
    return 'slide.json 已声明 blend 2/3（入场/退场过渡）'


def patch_test():
    t = TEST.read_text(encoding='utf-8')
    old = "assert data['blend_in_ticks']==data['blend_out_ticks']==0"
    new = "assert data.get('blend_in_ticks',0)==data.get('blend_out_ticks',0)==0"
    if old not in t:
        return 'thundercrash blend 断言未找到（可能已改），跳过'
    TEST.write_text(t.replace(old, new), encoding='utf-8')
    return 'thundercrash blend 断言已改为缺省 0'


if __name__ == '__main__':
    print(patch_slide())
    print(patch_test())
