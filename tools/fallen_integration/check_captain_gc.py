"""Attribute G1 pauses to a Captain combat run. Read-only, no Minecraft hooks.

python tools/fallen_integration/check_captain_gc.py path/to/checked-photon ...
Pass each client directory, with a sibling <name>.log for legacy runs.
The previous harness logged wall time to seconds, so keep uncertain boundary
pauses separate. Never estimate allocated bytes from the amount reclaimed.
"""
import argparse
from datetime import datetime, timedelta
import json
from math import ceil
from pathlib import Path
import re

PAUSE = re.compile(r'^\[([^\]]+)\].*?GC\((\d+)\) Pause (Young|Full).*? (\d+)M->(\d+)M\(\d+M\) ([\d.]+)ms')
REGION = re.compile(r'GC\((\d+)\) (Eden|Survivor|Old|Humongous) regions: (\d+)->(\d+)')
PHASE = re.compile(r'^\[(\d\d:\d\d:\d\d)\].*?\[Captain50\] PHASE (\d+) RTT=', re.M)


def intervals(folder, first):
    path = folder / 'windows.json'
    if path.is_file():
        windows = json.loads(path.read_bytes())
        if len(windows) != 4 or any(len(w) != 8 or w[4] <= w[0] or w[7] <= w[3] for w in windows):
            raise ValueError('Incomplete allocation counters')
        return [(w[0], w[4], 0) for w in windows], windows
    text = folder.parent.joinpath(folder.name+'.log').read_text(encoding='utf8', errors='replace')
    pairs = PHASE.findall(text)[:4]
    if [k for _, k in pairs] != list('0123'):
        raise ValueError('Missing Captain50 phase starts')
    result = []
    # Logging precision is only 1s. Starts in [stamp, stamp+1000ms).
    # Tick 71 to 378 is the timed window at nominal 20 TPS.
    for stamp, _ in pairs:
        when = datetime.combine(first.date(), datetime.strptime(stamp, '%H:%M:%S').time(), first.tzinfo)
        if when + timedelta(seconds=1) < first:
            when += timedelta(days=1)
        ms = round(when.timestamp()*1000)
        result.append((ms+71*50, ms+378*50, 1000))
    return result, None


def summary(folder):
    log = (folder/'gc.log').read_text(encoding='utf8')
    first = datetime.fromisoformat(log.split(']', 1)[0][1:])
    spans, counters = intervals(folder, first)
    regions = {}
    for gc, area, before, after in REGION.findall((folder/'regions.log').read_text(encoding='utf8')):
        regions.setdefault(int(gc), {})[area] = [int(before), int(after)]
    timed, edge, full = [], [], []
    for line in log.splitlines():
        match = PAUSE.match(line)
        if not match:
            continue
        stamp, gc, kind, before, after, ms = match.groups()
        end = round(datetime.fromisoformat(stamp).timestamp()*1000)
        start = end - float(ms)
        for phase, (lo, hi, uncertainty) in enumerate(spans):
            if start >= hi + uncertainty or end < lo:
                continue
            event = dict(phase=phase, gc=int(gc), kind=kind, ms=float(ms),
                         heapMiB=[int(before), int(after)], regions=regions.get(int(gc), {}))
            if start < lo + uncertainty or end >= hi:
                edge.append(event)
            elif kind == 'Full':
                full.append(event)
            else:
                timed.append(event)
            break
    frames = json.loads((folder/'frames.json').read_bytes())
    samples = [row for row in frames if 0 <= row['tick'] < 1520 and 71 <= row['tick'] % 380 < 378]
    times = sorted(row['frameNs']/1e6 for row in samples)
    if not samples or min(row['count'] for row in samples) != 50:
        raise ValueError('Incomplete 50-Captain scene')
    results = dict(run=folder.name, clock='server phase timestamps' if counters else 'nominal 20 TPS, seconds precision',
                   frameCount=len(times), frame99ms=round(times[ceil(.99*len(times))-1], 4),
                   framesOver16=sum(ms>1000/60 for ms in times), maxFrameMs=max(times),
                   youngCount=len(timed), youngMs=round(sum(e['ms'] for e in timed), 3),
                   longestYoung=max(timed, key=lambda e:e['ms'], default=None),
                   full=full, boundary=edge, timedYoung=timed)
    if counters:
        for name, idx, clock in [('render',2,3),('server',1,0)]:
            amount = sum(w[idx+4]-w[idx] for w in counters)
            duration = sum(w[clock+4]-w[clock] for w in counters)
            if any(w[idx]<0 or w[idx+4]<w[idx] for w in counters):
                raise ValueError('Invalid thread counters')
            results[name+'MiBps'] = round(amount*1000/2**20/duration, 3)
    return results


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('folders', type=Path, nargs='+')
    print(json.dumps([summary(path) for path in parser.parse_args().folders], indent=2))
