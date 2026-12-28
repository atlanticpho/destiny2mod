"""Shared diagnostic clock applied to every binding of the native age-step extern."""
import json
from pathlib import Path

ROOT=Path(__file__).resolve().parents[2]
REPORT=json.loads((ROOT/'src/main/resources/assets/destiny2mod/native_vfx/particle_compute_bindings.json').read_text())
REGISTERS={n['node']:n['step_registers'] for n in REPORT['nodes']}


def apply(node,cb,step):
    cb[REGISTERS[node],:]=step
