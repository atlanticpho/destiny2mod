"""Regression check for packed live decals, using the production PBR shader.

Run with numpy, moderngl and a GL 3.3 context. Includes fields that current
presets may leave constant, notably alpha on a previously transparent decal.
"""
from pathlib import Path
import moderngl
import numpy as np


def pair(x, y):
    return round(x * 4095) * 4096 + round(y * 4095)


def main():
    assets = Path(__file__).resolve().parents[2] / "src/main/resources/assets"
    program = assets / "destiny2mod/shaders/program"
    fragment = (program / "native_dye_pbr.fsh").read_text(encoding="utf8")
    for name in ("destiny2_native_gbuffer.glsl", "destiny2_native_dye.glsl"):
        fragment = fragment.replace(f"#moj_import <{name}>",
                                    (assets / "minecraft/shaders/include" / name).read_text(encoding="utf8"))
    ctx = moderngl.create_standalone_context(require=330)
    shader = ctx.program(vertex_shader=(program / "native_dye_pbr.vsh").read_text(encoding="utf8"),
                         fragment_shader=fragment)
    size = (7, 8)
    output = ctx.framebuffer([ctx.texture(size, 4) for _ in range(3)])
    output.use()
    vao = ctx.vertex_array(shader, [])
    # Rows exercise all combinations of enabled, wear and smooth. Column 6
    # retains the original transparent colour and specular data (map.a == 0).
    textures = []
    for unit in range(16):
        pixels = np.zeros((8, 7, 4), dtype="f4")
        if unit == 8:
            for i in range(8):
                for slot in range(6):
                    pixels[i, slot] = (pair(.2, .3), pair(.4, .6), pair(.8, .5), -(64 + i * 8 + slot))
        elif unit in (3, 4, 5):
            pixels[:, :, 3] = (unit - 2) / 5
        elif unit == 14:
            pixels[:] = (.5, .5, 1, 1)
        tex = ctx.texture(size, 4, pixels.tobytes(), dtype="f4")
        tex.filter = (moderngl.NEAREST, moderngl.NEAREST)
        tex.use(unit)
        textures.append(tex)
        if f"Sampler{unit}" in shader:
            shader[f"Sampler{unit}"].value = unit
    shader["NativeDye"].value = 3
    recipes = np.zeros((128, 4), dtype="f4")
    recipes[:2] = [(0, 0, 5, 7), (0, 0, 1, 1)]
    shader["DyeRecipes"].write(recipes)
    for frame in (0, 1):
        fields = np.zeros((63, 4), dtype="f4")
        for slot in range(6):
            p = (slot // 2) * 21 + 3 + (slot % 2) * 9
            fields[p] = (.25 + frame * slot / 16, .25, .25, 1)
            fields[p + 2] = (0, 0, frame, frame)
            fields[p + 4] = (0, 1, 0, 1)
            fields[p + 6] = (0, 1, 0, frame)
        shader["DyeFields"].write(fields)
        vao.render(vertices=3)
        for attachment in (0, 2):
            data = output.read(components=4, attachment=attachment)
            got = np.frombuffer(data, dtype="u1").reshape(8, 7, 4)
            expected = np.zeros_like(got, dtype="f4")
            for i in range(8):
                for slot in range(6):
                    enabled, wear, smooth = i & 4, i & 2, i & 1
                    changed = enabled and frame
                    rgb = np.array([.2 + changed * slot / 16, .3, .4])
                    gloss = (slot // 2 + 1) / 5 if changed else .6
                    if attachment == 0:
                        expected[i, slot, :3] = 1.055 * rgb ** (1 / 2.4) - .055
                        expected[i, slot, 3] = .4 * frame if wear else .8
                    else:
                        expected[i, slot] = (gloss if smooth else 0, 1 if changed else 10 / 255, 0, 1)
            np.testing.assert_allclose(got, expected * 255, atol=1, rtol=0)
    assert ctx.error == "GL_NO_ERROR"
    print("PASS 6 slots x 8 masks x 2 frames plus unmapped texels")


if __name__ == "__main__":
    main()
