"""Development shader compilation only, following MC's separable stage path.

Uniform namespaces are independent per stage. This deliberately does not link
unmodified VS/PS sources into a monolithic program or execute any effect.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import ctypes
import json
from pathlib import Path
import sys

ROOT = _project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0, str(_project_path(ROOT / "build/native-screen-python")))
import moderngl


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("stages", type=Path)
    args = parser.parse_args()
    data = json.loads(args.stages.read_text(encoding="utf8"))
    if data["converted"] != data["stage_count"] or data["errors"]:
        raise ValueError("Complete converted stage set required")
    context = moderngl.create_standalone_context(require=430)
    library = ctypes.WinDLL("opengl32")
    library.wglGetProcAddress.argtypes = [ctypes.c_char_p]
    library.wglGetProcAddress.restype = ctypes.c_void_p
    u, i = ctypes.c_uint, ctypes.c_int
    pointer = ctypes.POINTER(i)
    def proc(name, result, *parameters):
        address = library.wglGetProcAddress(name.encode())
        if not address:
            raise RuntimeError("Required current-context function absent: " + name)
        return ctypes.WINFUNCTYPE(result, *parameters)(address)
    create_shader = proc("glCreateShader", u, u)
    source_shader = proc("glShaderSource", None, u, i, ctypes.POINTER(ctypes.c_char_p), pointer)
    compile_shader = proc("glCompileShader", None, u)
    get_shader = proc("glGetShaderiv", None, u, u, pointer)
    shader_log = proc("glGetShaderInfoLog", None, u, i, pointer, ctypes.c_char_p)
    delete_shader = proc("glDeleteShader", None, u)
    create_program = proc("glCreateProgram", u)
    parameter = proc("glProgramParameteri", None, u, u, i)
    attach = proc("glAttachShader", None, u, u)
    link = proc("glLinkProgram", None, u)
    get_program = proc("glGetProgramiv", None, u, u, pointer)
    program_log = proc("glGetProgramInfoLog", None, u, i, pointer, ctypes.c_char_p)
    delete_program = proc("glDeleteProgram", None, u)
    def status(handle, getter, logger, flag):
        success = i();getter(handle, flag, ctypes.byref(success))
        if success.value:
            return
        size = i();getter(handle, 0x8B84, ctypes.byref(size))
        message = ctypes.create_string_buffer(max(1, size.value))
        logger(handle, len(message), None, message)
        raise RuntimeError(message.value.decode(errors="replace") or "Program failed without a driver log")
    locations = {}
    for row in data["rows"]:
        if row["stage"] != "Vertex":
            continue
        current = {}
        for item in row["ABI"]["signature"]:
            semantic = item["semantic"]
            if item["output"] and not semantic.upper().startswith("SV_POSITION"):
                current.setdefault(semantic, len(current))
        locations[row["material"]] = current
    compiled = 0
    for row in data["rows"]:
        source = _project_path(Path(row["wrapper"]["path"])).read_text(encoding="utf8")
        qualifier = "out" if row["stage"] == "Vertex" else "in"
        for semantic, location in locations.get(row["material"], {}).items():
            source = source.replace(qualifier + " vec4 Native_" + semantic + ";",
                "layout(location=" + str(location) + ") " + qualifier + " vec4 Native_" + semantic + ";")
        if row["stage"] == "Vertex":
            source = source.replace("void main()", "out gl_PerVertex { vec4 gl_Position; };\nvoid main()")
        shader = create_shader({"Vertex": 0x8B31, "Pixel": 0x8B30, "Compute": 0x91B9}[row["stage"]])
        program = 0
        try:
            encoded = (ctypes.c_char_p * 1)(source.encode())
            source_shader(shader, 1, encoded, None);compile_shader(shader)
            status(shader, get_shader, shader_log, 0x8B81)
            program = create_program();parameter(program, 0x8258, 1)
            attach(program, shader);link(program)
            status(program, get_program, program_log, 0x8B82)
            compiled += 1
        except Exception as error:
            raise RuntimeError(row["material"] + "/" + row["stage"] + ": " + str(error)) from error
        finally:
            if program:
                delete_program(program)
            delete_shader(shader)
    context.release()
    print(json.dumps(dict(development_shader_diagnostic=True, source_stage_programs_linked=compiled,
        MC_separable_link_and_stage_interface_preprocessing=True, draws=0, dispatches=0,
        visual_acceptance_passed=False)))


if __name__ == "__main__":
    main()
