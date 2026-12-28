"""Compile only the evidenced Void selector joins. Run offline against the supplied export."""
import argparse
from collections import Counter, defaultdict
from hashlib import sha256
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DATA = ROOT / "src/main/resources/data/destiny2mod"
CHAOS = 2321824285


def read(path):
    return json.loads(path.read_text(encoding="utf-8-sig"))


def require(ok, message):
    if not ok:
        raise ValueError(message)


def native_fields(root, fields, version, routes):
    """Join the field declarations back to the actual component bytes, offline."""
    meta = read(fields / "manifest.json")
    require(meta["game_version"] == version, "different native versions")
    data = read(fields / "native-field-records.json")
    components = {}
    for r in data["roots"]:
        owner = r["component"]
        raw = (root / "raw" / (owner + ".bin")).read_bytes()
        require(sha256(raw).hexdigest() == r["source_sha256"], f"stale component {owner}")
        components[owner] = raw
    pointers = {(r["owner"], r["offset"]): r for r in data["resource_pointers"]}
    modifiers = {(r["owner"], r["offset"]): r for r in data["keyed_modifier_rows"]}
    for (owner, offset), row in modifiers.items():
        raw = components[owner][offset:offset+56]
        require(raw.hex() == row["raw56_hex"] and int.from_bytes(raw[16:20], "little") == int(row["key"], 16),
                f"invalid modifier bytes {owner}/{offset}")
    joins = read(fields / "conditional-key-joins.json")
    expected = Counter((h, r["wrapper"], r["parameter_key"]) for h, x in routes.items() for r in x["rows"])
    require(expected == Counter((x["inventory_hash"], x["wrapper"], x["parameter_key"]) for x in joins), "conditional input mismatch")
    grouped = defaultdict(list)
    for row in joins:
        grouped[row["inventory_hash"]].append(row)
        require(not row["actual_selected_branch_verified"], "review new branch evidence")
        for match in row["matches"]:
            owner = match["owner"]
            require(modifiers[owner, match["offset"]] == match and match["key"] == row["parameter_key"], "wrong key")
            pointer = pointers[owner, match["pointer_offset"]]
            require(pointer["path"].startswith(match["path"] + ".") and
                    0 <= pointer["target_offset"] < len(components[owner]), "invalid modifier target")
    coverage = read(fields / "coverage/void-skills.json")
    require(len(coverage) == len(routes) and {x["inventory_hash"] for x in coverage} == routes.keys(), "missing coverage")
    roots = {x["tag"]: x for x in read(fields / "candidate-asset-sources.json")}
    for tag, source in roots.items():
        raw = (fields / "raw" / (tag + ".bin")).read_bytes()
        require(sha256(raw).hexdigest() == source["sha256"] and not source["candidate_semantics_verified"], tag)
    opaque = read(fields / "opaque-reference-candidates.json")
    resolved = {x["hash64"]: x["target"] for x in read(fields / "resolved64.json")}
    for c in opaque:
        raw = components[c["owner"]]
        require(raw[c["offset"]:c["offset"]+16].hex() == c["raw16_hex"] and (c["direct"] or resolved[c["hash64"]]) in roots,
                f"invalid opaque record {c['owner']}/{c['offset']}")
    links = defaultdict(set)
    for edge in read(fields / "typed-links.json") + read(fields / "buffer-storage-references.json"):
        links[edge["owner"]].add(edge["target"])

    def closure(tag):
        stack, seen = [tag], set()
        while stack:
            current = stack.pop()
            if current not in seen:
                seen.add(current)
                stack.extend(links[current])
        return seen

    deps = {tag: closure(tag) for tag in roots}
    models = {x["tag"] for x in read(fields / "model-index.json") if x["parts"]}
    events = read(fields / "audio-routes.json")
    require(not any(x["skill_phase_assignment_verified"] for x in events), "review audio bindings")
    evidence = ["", "## 同键修饰行下的候选源", "",
                "找到的目标仍处在未声明内部字段的记录中。仅追踪其类型化下游，模型列只计含几何的记录。相同标签表示共享引用。", "",
                "|物品|候选根|候选模型|候选声音事件|", "|---|---|---|---|"]
    for x in coverage:
        reached = set().union(*(deps[t] for t in x["candidate_root_tags"]))
        require(reached == set(x["candidate_dependency_tags"]), f"unexpected closure {x['name']}")
        for tag in sorted({r["target"] for r in x["candidates_under_equal_key_rows"]}):
            children = deps[tag]
            sounds = sorted(e["sound"] for e in events if e["entity"] in children)
            evidence.append(f"|{x['name']}|{tag}|{', '.join(sorted(children & models)) or '—'}|{', '.join(sounds) or '—'}|")
    evidence += ["", "## 候选声音及媒体", "", "下表列出所有候选实体的声音事件。最后一列按静态依赖列出可能涉及的技能，包含共享引用和未匹配的分支。缺少实际播放阶段和停止条件。", "",
                 "|实体|组件|事件|媒体标签|涉及技能|", "|---|---|---|---|---|"]
    for e in events:
        names = [x["name"] for x in coverage if e["entity"] in x["candidate_dependency_tags"]]
        media = [m["tag"] for m in e["media"]]
        evidence.append(f"|{e['entity']}|{e['component']}|{e['sound']}|{', '.join(media)}|{'、'.join(names)}|")
    gaps = read(fields / "native-field-gaps.json")
    summary = Counter()
    lines = []
    for x in coverage:
        h = x["inventory_hash"]
        rows = grouped[h]
        matched = sum(bool(r["matches"]) for r in rows)
        require((len(rows), matched, x["item"]) == (x["conditional_rows"], x["key_equal_rows"], routes[h]["item"])
                and not x["phase_view_mount_stop_binding_verified"], f"review item {h}")
        state = ("无条件行" if not rows else "全未匹配" if not matched else
                 "部分匹配" if matched < len(rows) else "全部同键")
        summary[state] += 1
        missing = ", ".join(r["parameter_key"] for r in rows if not r["matches"])
        tags = sorted({c["target"] for c in x["candidates_under_equal_key_rows"]})
        require(set(tags) <= roots.keys(), "missing candidate")
        lines.append(f"|{x['name']}|{h}|{matched}/{len(rows)}|{state}|{missing or '—'}|{', '.join(tags) or '—'}|")
    absent = Counter(r["parameter_key"] for r in joins if not r["matches"])
    if set(absent) != {"811C9DC5"}:
        raise ValueError(f"review unmatched parameter keys {absent}")
    key = next(iter(absent))
    primary = sum(m["key"] == key for m in modifiers.values())
    adjacent = sum(int.from_bytes(bytes.fromhex(m["raw56_hex"])[20:24], "little") == int(key, 16)
                   for m in modifiers.values())
    report = ["# 虚空原生字段与未闭合绑定", "", f"来源版本 {version}。按前一批的原始字节核对 {len(components)} 个组件及 {len(modifiers)} 个修饰行。",
              "、".join(f"{k} {n} 项" for k, n in summary.items()) + "。同键只代表静态匹配，所有项目仍缺原生阶段验证。",
              f"候选根资源 {len(roots)} 个，已校验文件哈希。{len(gaps)} 个解析边界中，"
              f"{sum('custom serializer' in x['reason'] for x in gaps)} 个缺自定义序列化字段，其余缺类型声明。",
              "", f"未匹配的 {absent[key]} 条输入都使用参数键 `{key}`。在全部修饰行的 +16 键字段里出现 {primary} 次，"
              f"在相邻 +20 位置出现 {adjacent} 次。+20 的含义未核实，不能把该位置的字节相等作为同键依据。"
              "应优先查明此键的解释规则和实际选支，避免按缺少的文件数统计这些行。",
              "", "## 逐项排查", "", "末列仅列同键修饰行范围内的候选标签，不用于播放。无条件行的被动技能可能只修改数值或共用表现。",
              "", "|技能|物品编号|同键/输入|字段状态|未匹配参数键|同键行下候选|", "|---|---|---|---|---|---|", *lines,
              "", "## 混沌加速组件交集", "", "同键行还可能属于其他手雷。先按物品和共享封装配对，再取双方具有相同组件的记录。表内偏移为十进制。",
              "", "|手雷|封装|组件|参数键|同组件/同键总数|修饰行偏移 → 指针目标偏移及类型|", "|---|---|---|---|---|---|"]
    return grouped, pointers, report, evidence


def compile_routes(root, fields):
    manifest = read(root / "manifest.json")
    version, counts = manifest["game_version"], manifest["counts"]
    edges = {(e["owner"], e["target"]) for e in read(root / "asset-dependency-graph.json")["edges"]}
    rows = read(root / "coverage/void-skills.json")
    routes = {r["inventory_hash"]: r for r in read(root / "void-authored-routes.json")}
    entries = [r for r in read(DATA / "guardian_skill_definitions.json")["entries"] if r["element"] == "void"]
    names = {r["inventory_hash"]: r["name_zh"] for r in entries}
    require(len(rows) == len(names) == len(routes) == 65 and
            names == {r["inventory_hash"]: r["name"] for r in rows}, "Void identity mismatch")
    total = sum(len(r["rows"]) for r in rows)
    distinct = {x["wrapper"] for r in rows for x in r["rows"]}
    require((total, len(distinct)) == (counts["conditional_rows"], counts["conditional_wrappers"]), "inconsistent counts")
    missing = [r["name"] for r in rows if not r["rows"]]
    wrappers = {}
    report = ["# 虚空与终结技素材核对", "", f"来源版本 {version}，按物品标识与中文名核对。只采纳物品明确引用的记录，排除无归属探测结果。",
              "条件行和共享引用不能证明具体施放阶段、播放时机、第一或第三人称选择。粒子、材质为依赖数，包含共享项。", "",
              f"{len(rows)-len(missing)} 项有条件记录，共 {total} 行，涉及 {len(distinct)} 个共享封装。"
              f"另有 {len(missing)} 项缺少独立路由，可能共用其他技能表现或只改变数值。", "",
              "、".join(missing) + "。", "",
              "具体动作、声音、特效和当前玩法见[素材缺口清单](VOID_SKILL_ASSETS.md)。", "",
              "|技能|物品哈希|资源|条件行|共享引用|粒子|材质|", "|---|---|---|---|---|---|---|"]
    for r in rows:
        h = r["inventory_hash"]
        require(all(r[k] == routes[h][k] for k in ("item", "rows")), f"route mismatch {h}")
        wrappers[h] = {x["wrapper"] for x in r["rows"]}
        require(all((r["item"], tag) in edges for tag in wrappers[h]), f"missing selector edge {h}")
        require(wrappers[h] == set(r["wrappers"]), f"wrapper mismatch {h}")
        report.append(f"|{r['name']}|{h}|{r['item']}|{len(r['rows'])}|{', '.join(sorted(wrappers[h])) or '缺独立路由'}|"
                      f"{len(r['particle_tags'])}|{len(r['material_tags'])}|")
    grenades = {r["inventory_hash"] for r in entries if r["category"] == "grenade"}
    # The item description groups the four short-range blasts together. Only magnetic
    # has an actual shared wrapper. Never attribute its emitter to the other three.
    joins = {}
    for h in sorted(grenades):
        links = wrappers[h] & wrappers[CHAOS]
        require(len(links) <= 1, f"ambiguous grenade {h}")
        if links:
            require(not joins.keys() & links, f"shared by multiple grenades {h}")
            joins[links.pop()] = h
    require(len(grenades) == 7 and len(joins) == 4 and joins.keys() == wrappers[CHAOS], "incomplete Chaos joins")
    grouped, pointers, field_report, evidence = native_fields(root, fields, version, routes)
    bindings = []
    for row in routes[CHAOS]["rows"]:
        h = joins[row["wrapper"]]
        branch, = [x for x in grouped[CHAOS] if x["wrapper"] == row["wrapper"]]
        # Verify the first four bytes independently of the wrapper and parameter.
        # Their runtime meaning has not been established.
        prefix = row["raw40_hex"][:8]
        require({r["raw40_hex"][:8] for r in routes[h]["rows"] if r["wrapper"] == row["wrapper"]} == {prefix},
                f"selector prefix mismatch {h}")
        owners = {m["owner"] for x in grouped[h] if x["wrapper"] == row["wrapper"] for m in x["matches"]}
        owner, = owners
        matches = [m for m in branch["matches"] if m["owner"] == owner]
        require(matches, f"no common modifier component {h}")
        details = []
        for m in matches:
            ptr = pointers[owner, m["pointer_offset"]]
            details.append(f"{m['offset']} → {ptr['target_offset']} ({ptr['target_type']})")
        field_report.append(f"|{names[h]}|{row['wrapper']}|{owner}|{row['parameter_key']}|{len(matches)}/{len(branch['matches'])}|{'、'.join(details)}|")
        bindings.append(dict(grenade=h, wrapper=row["wrapper"], parameter=row["parameter_key"],
                             source_offset=row["source_offset"], component=owner, modifier_offsets=[m["offset"] for m in matches]))
    field_report.extend(evidence)
    output = dict(version=version, aspect=CHAOS, phase_verified=False, shared=bindings)
    finishers = [r for r in read(root / "coverage/appearance-items.json") if r["category"] == "Finisher"]
    require(len({r["inventory_hash"] for r in finishers}) == len(finishers) == 111, "finisher coverage")
    report += ["", "## 终结技", "", "以下均缺施放触发、双方动作及视角绑定，未核实账号拥有或装备。仅作离线核对，不自动解锁。", "",
               "|名称|物品哈希|资源|装配|实体|", "|---|---|---|---|---|"]
    for f in finishers:
        assignment, = f["assignments"]
        entity, = f["source_entities"]
        chain = [f["item"], assignment["parent"], assignment["data"], entity]
        require(all(pair in edges for pair in zip(chain, chain[1:])), f"missing finisher edge {chain}")
        require(not f["playback_equip_trigger_binding_verified"] and not f["account_owned_or_equipped_verified"], "review updated evidence")
        report.append(f"|{f['name']}|{f['inventory_hash']}|{f['item']}|{assignment['parent']} → {assignment['data']}|{entity}|")
    return {ROOT / "docs/VOID_NATIVE_FIELDS.md": "\n".join(field_report) + "\n",
            DATA / "guardian_void_chaos.json": json.dumps(output, indent=2) + "\n",
            ROOT / "docs/VOID_ROUTE_COVERAGE.md": "\n".join(report) + "\n"}


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("export", type=Path)
    parser.add_argument("--fields", type=Path, help="Native field export (defaults to the adjacent 245298 run)")
    parser.add_argument("--check", action="store_true")
    args = parser.parse_args()
    for path, content in compile_routes(args.export, args.fields or args.export.parent / "void-native-field-export-20261212").items():
        if args.check:
            require(path.read_text(encoding="utf8") == content, f"stale {path}")
        else:
            if not path.is_file() or path.read_text(encoding="utf8") != content:
                path.write_text(content, encoding="utf8")
        print(path)
