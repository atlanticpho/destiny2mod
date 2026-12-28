"""Disassemble local original DXBC with Windows' D3D compiler (no decompiler guesses)."""
import ctypes as c
from pathlib import Path


def disassemble(data: bytes) -> str:
    dll = c.WinDLL('d3dcompiler_47.dll')
    fn = dll.D3DDisassemble
    fn.argtypes = [c.c_void_p, c.c_size_t, c.c_uint, c.c_char_p, c.POINTER(c.c_void_p)]
    fn.restype = c.c_long
    blob = c.c_void_p()
    source = c.create_string_buffer(data)
    # PRINT_HEX_LITERALS preserves tiny constants and integer/float aliasing exactly.
    # Decimal disassembly rounds the RNG scale 2^-32 to zero.
    hr = fn(source, len(data), 0x80, None, c.byref(blob))
    if hr < 0:
        raise OSError(f'D3DDisassemble: {hr:#x}')
    table = c.cast(blob, c.POINTER(c.POINTER(c.c_void_p))).contents
    try:
        pointer = c.WINFUNCTYPE(c.c_void_p, c.c_void_p)(table[3])(blob)
        size = c.WINFUNCTYPE(c.c_size_t, c.c_void_p)(table[4])(blob)
        return c.string_at(pointer, size).rstrip(b'\0').decode('ascii')
    finally:
        c.WINFUNCTYPE(c.c_uint, c.c_void_p)(table[2])(blob)


if __name__ == '__main__':
    from grenade_vfx import OUT
    for tag in ('80FA395E', '80FEA909', '80FEA903', '80FEA503'):
        output = OUT / 'shaders' / f'{tag}.asm'
        text = disassemble((OUT / 'shaders' / f'{tag}.dxbc').read_bytes())
        output.write_text(text, encoding='ascii')
        print(tag, len(text.splitlines()), sorted(set(line.strip().split(' ')[0] for line in text.splitlines() if line.strip() and not line.startswith('//'))))
