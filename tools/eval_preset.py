import bpy

g = None
for gg in bpy.data.node_groups:
    if 'Mindbender_s Ambition' in gg.name:
        g = gg
if g is None:
    raise SystemExit("NO GROUP")

def eval_node(node, cache, seed):
    key = (node.name,)
    if key in cache:
        return
    vals = {}
    unknown = False
    for inp in node.inputs:
        if inp.type == 'VIRTUAL':
            continue
        if inp.is_linked:
            lk = inp.links[0]
            fnode, fsock = lk.from_node, lk.from_socket
            eval_node(fnode, cache, seed)
            v, ok = cache.get((fnode.name, fsock.name), (None, False))
            vals[inp.name] = v
            if not ok:
                unknown = True
        else:
            try:
                dv = inp.default_value
            except AttributeError:
                continue
            vals[inp.name] = tuple(float(c) for c in dv) if hasattr(dv, "__len__") else float(dv)
    slot, dr, dg, db, da = seed
    try:
        if node.type == 'ATTRIBUTE':
            cache[(node.name, 'Fac')] = (slot, True)
            cache[(node.name, 'Color')] = ((slot, slot, slot, 1.0), True)
            cache[(node.name, 'Vector')] = ((slot, slot, slot), True)
            cache[(node.name, 'Alpha')] = (1.0, True)
            return
        if node.type == 'GROUP_INPUT':
            for o in node.outputs:
                nm = o.name
                if nm == 'Dyemap Color': cache[(node.name, nm)] = ((dr, dg, db, 1.0), True)
                elif nm == 'Dyemap Alpha': cache[(node.name, nm)] = (da, True)
                elif nm == 'Slot Override [1-6]': cache[(node.name, nm)] = (slot, True)
                else: cache[(node.name, nm)] = (0.0, True)
            return
        if node.type == 'MATH':
            a = vals.get('Value'); b = vals.get('Value_1', 0.5)
            if a is None or b is None:
                for o in node.outputs: cache[(node.name, o.name)] = (None, False)
                return
            op = node.operation
            r = None
            if op == 'ADD': r = a + b
            elif op == 'SUBTRACT': r = a - b
            elif op == 'MULTIPLY': r = a * b
            elif op == 'MULTIPLY_ADD': c = vals.get('Value_2', 0.0); r = a * b + (c if c is not None else 0.0)
            elif op == 'FLOOR': r = float(int(a // 1))
            elif op == 'ROUND': r = float(round(a))
            elif op == 'PINGPONG':
                m = b if b != 0 else 1.0
                r = abs(((a - m/2) % (2*m)) - m/2)
            elif op == 'MAXIMUM': r = max(a, b)
            elif op == 'MINIMUM': r = min(a, b)
            elif op == 'LESS_THAN': r = 1.0 if a < b else 0.0
            elif op == 'GREATER_THAN': r = 1.0 if a > b else 0.0
            elif op == 'POWER':
                try: r = a ** b
                except Exception: r = 0.0
            if r is None:
                for o in node.outputs: cache[(node.name, o.name)] = (None, False)
            else:
                for o in node.outputs: cache[(node.name, o.name)] = (r, True)
            return
        if node.type == 'MIX_RGB':
            fac = vals.get('Fac', 0.0)
            c1 = vals.get('Color1'); c2 = vals.get('Color2')
            if c1 is None or c2 is None:
                for o in node.outputs: cache[(node.name, o.name)] = (None, False)
                return
            if not isinstance(c1, tuple): c1 = (c1, c1, c1, 1.0)
            if not isinstance(c2, tuple): c2 = (c2, c2, c2, 1.0)
            out = []
            for k in range(4):
                x = c1[k] if k < len(c1) else 1.0
                y = c2[k] if k < len(c2) else 1.0
                out.append(x * (1 - fac) + y * fac)
            cache[(node.name, 'Color')] = (tuple(out), True)
            return
        if node.type == 'VECT_MATH':
            def vec(v):
                if v is None: return None
                if isinstance(v, tuple): return tuple(float(c) for c in v[:3])
                return (float(v), float(v), float(v))
            op = node.operation
            ins = [vals.get(i.name) for i in node.inputs]
            v0 = vec(ins[0]) if len(ins) > 0 else None
            if op == 'MULTIPLY_ADD':
                v1 = vec(ins[1]) if len(ins) > 1 else None
                v2 = vec(ins[2]) if len(ins) > 2 else None
                if v0 is None or v1 is None or v2 is None:
                    for o in node.outputs: cache[(node.name, o.name)] = (None, False)
                else:
                    cache[(node.name, 'Vector')] = (tuple(a*b+c for a,b,c in zip(v0,v1,v2)), True)
                return
            v1 = vec(ins[1]) if len(ins) > 1 else (0,0,0)
            if v0 is None or v1 is None:
                for o in node.outputs: cache[(node.name, o.name)] = (None, False)
                return
            if op == 'ADD': r = tuple(a+b for a,b in zip(v0,v1))
            elif op == 'SUBTRACT': r = tuple(a-b for a,b in zip(v0,v1))
            elif op == 'MULTIPLY': r = tuple(a*b for a,b in zip(v0,v1))
            elif op == 'NORMALIZE':
                l = sum(c*c for c in v0) ** 0.5
                r = tuple(c/l if l else 0.0 for c in v0)
            else:
                for o in node.outputs: cache[(node.name, o.name)] = (None, False)
                return
            cache[(node.name, 'Vector')] = (r, True)
            if len(node.outputs) > 1:
                cache[(node.name, 'Value')] = (sum(r)/3, True)
            return
        if node.type in ('VALUE', 'RGB'):
            for o in node.outputs:
                dv = o.default_value
                cache[(node.name, o.name)] = (tuple(float(c) for c in dv) if hasattr(dv, "__len__") else float(dv), True)
            return
        if node.type == 'SEPXYZ':
            v = vals.get('Vector', (0.0, 0.0, 0.0))
            if v is None or not isinstance(v, tuple): v = (0.0, 0.0, 0.0)
            cache[(node.name, 'X')] = (float(v[0]), True)
            cache[(node.name, 'Y')] = (float(v[1]), True)
            cache[(node.name, 'Z')] = (float(v[2]), True)
            return
        if node.type == 'COMBXYZ':
            x, y, z = vals.get('X', 0.0), vals.get('Y', 0.0), vals.get('Z', 0.0)
            if None in (x, y, z):
                cache[(node.name, 'Vector')] = (None, False)
            else:
                cache[(node.name, 'Vector')] = ((x, y, z), True)
            return
        if node.type == 'MAPPING':
            v = vals.get('Vector')
            if v is None or not isinstance(v, tuple):
                cache[(node.name, 'Vector')] = (None, False)
            else:
                s = node.inputs['Scale'].default_value
                cache[(node.name, 'Vector')] = ((v[0]*s[0], v[1]*s[1], v[2]*s[2]), True)
            return
    except Exception:
        pass
    for o in node.outputs:
        cache[(node.name, o.name)] = (None, False)

# 找组输出 socket
outsocks = {}
for n in g.nodes:
    if n.type == 'GROUP_OUTPUT' and n.is_active_output:
        for i in n.inputs:
            outsocks[i.name] = i

def eval_output(name, seed):
    sock = outsocks.get(name)
    if sock is None: return None, False
    cache = {}
    for _ in range(3):  # 多轮传播（组内 DAG）
        for n in g.nodes:
            eval_node(n, cache, seed)
    return cache.get((sock.links[0].from_node.name if sock.is_linked else '?', sock.links[0].from_socket.name if sock.is_linked else '?'), (None, False))

OUT = []
for slot in [1, 2, 3, 4, 5, 6]:
    for (dr, dg, db) in [(0.0,0.0,0.0), (1.0,0.0,0.0), (0.0,1.0,0.0), (0.0,0.0,1.0), (1.0,1.0,1.0), (0.94,0.4,0.0)]:
        for da in [0.0, 1.0]:
            seed = (float(slot), dr, dg, db, da)
            row = f"slot={slot} dyemap=({dr:.2f},{dg:.2f},{db:.2f}) a={da}: "
            for name in ['Dye Color A', 'Dye Color B']:
                (v, ok) = eval_output(name, seed)
                if ok and v is not None:
                    row += f"{name}={tuple(round(float(c),3) for c in v[:3])}  "
                else:
                    row += f"{name}=<NA>  "
            OUT.append(row)

with open(r"E:/destiny2mod-template-1.21.10/tools/region_dye_table.txt", "w", encoding="utf-8") as f:
    f.write("\n".join(OUT))
print("EVAL DONE", len(OUT))
