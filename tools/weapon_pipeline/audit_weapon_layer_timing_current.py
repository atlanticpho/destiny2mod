"""Audit local weapon/HUD frame timing and Iris/Photon transforms without launching MC.

Run with the bundled Python. Inputs are local files only; no Gradle, installation,
configuration changes, or runtime attribution is performed. Fail on source/pack drift
instead of silently carrying a prior conclusion forward.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path

import argparse
import hashlib
import json
import re
import subprocess
import zipfile
from datetime import datetime, timezone
from pathlib import Path


ROOT = _project_path(Path(__file__)).resolve().parents[2]
DEFAULT_MC_SOURCE = _project_path(Path(
    "C:/Users/Administrator/.gradle/caches/neoformruntime/intermediate_results/"
    "sourcesAndCompiledWithNeoForge_d7e4ae59e34a0c66d60b2ed9fa82dfe3e4661d0e_output.jar"
))
DEFAULT_NEO_SOURCE = _project_path(Path(
    "C:/Users/Administrator/.gradle/caches/modules-2/files-2.1/net.neoforged/neoforge/"
    "21.1.233/d5d7bc199775d60b364960c45079595739d75081/neoforge-21.1.233-sources.jar"
))
DEFAULT_GAME = _project_path(Path("E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233"))
DEFAULT_JAVAP = _project_path(Path("C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin/javap.exe"))


def sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def file_record(path: Path) -> dict:
    return {"path": str(path.resolve()), "sha256": sha(path.read_bytes()), "bytes": path.stat().st_size}


def properties(text: str) -> dict[str, str]:
    result = {}
    for raw in text.splitlines():
        line = raw.strip()
        if not line or line.startswith(("#", "!")):
            continue
        key, separator, value = line.partition("=")
        assert separator, f"Unsupported property line: {line!r}"
        result[key.strip()] = value.strip().replace("\\ ", " ").replace("\\:", ":")
    return result


def evidence(text: str, anchor: str, radius: int = 3) -> dict:
    lines = text.splitlines()
    matches = [i for i, line in enumerate(lines) if anchor.strip() == line.strip()]
    if not matches:
        matches = [i for i, line in enumerate(lines) if anchor in line]
    assert len(matches) == 1, f"Expected unique anchor {anchor!r}, got {len(matches)}"
    index = matches[0]
    lo, hi = max(0, index - radius), min(len(lines), index + radius + 1)
    return {"anchor": anchor, "line": index + 1, "start_line": lo + 1,
            "end_line": hi, "fragment": "\n".join(f"{i + 1}: {lines[i]}" for i in range(lo, hi))}


def checked_fragment(text: str, required: str) -> None:
    assert required in text, f"Current source does not satisfy expected contract: {required!r}"


def archive_entry(archive: zipfile.ZipFile, name: str, anchors: list[str]) -> tuple[str, dict]:
    data = archive.read(name)
    text = data.decode("utf-8")
    return text, {"entry": name, "sha256": sha(data),
                  "evidence": [evidence(text, anchor) for anchor in anchors]}


def bytecode_method(text: str, declaration: str) -> str:
    start = text.index("  " + declaration)
    next_method = re.search(r"\n  (?:public|private|protected|static) ", text[start + 3:])
    end = len(text) if next_method is None else start + 3 + next_method.start()
    return text[start:end].rstrip()


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--mc-source-jar", type=Path, default=DEFAULT_MC_SOURCE)
    parser.add_argument("--neoforge-source-jar", type=Path, default=DEFAULT_NEO_SOURCE)
    parser.add_argument("--game-dir", type=Path, default=DEFAULT_GAME)
    parser.add_argument("--javap", type=Path, default=DEFAULT_JAVAP)
    parser.add_argument("--output", type=Path, default=_project_path(ROOT / "build/weapon-layer-frame-20261009/timing-receipt.json"))
    args = parser.parse_args()
    iris_config = args.game_dir / "config/iris.properties"
    iris_properties = properties(iris_config.read_text(encoding="utf-8"))
    assert iris_properties.get("enableShaders") == "true", "No enabled shader pack to audit"
    pack_name = iris_properties["shaderPack"]
    pack = args.game_dir / "shaderpacks" / pack_name
    pack_options = pack.with_name(pack.name + ".txt")
    options = properties(pack_options.read_text(encoding="utf-8")) if pack_options.exists() else {}
    iris_candidates = sorted((args.game_dir / "mods").glob("iris-neoforge-*.jar"))
    assert len(iris_candidates) == 1, f"Expected one installed Iris jar: {iris_candidates}"
    iris = iris_candidates[0]
    paths = {"minecraft_patched_sources": args.mc_source_jar,
             "neoforge_sources": args.neoforge_source_jar, "installed_iris": iris,
             "iris_configuration": iris_config, "enabled_shader_pack": pack,
             "javap": args.javap, "audit_script": _project_path(Path(__file__))}
    if pack_options.exists():
        paths["shader_pack_options"] = pack_options
    receipt = {"schema": "weapon_layer_timing_local_audit_v1",
               "generated_at_utc": datetime.now(timezone.utc).isoformat(),
               "inputs": {key: file_record(path) for key, path in paths.items()},
               "configuration": {"iris": iris_properties, "pack_overrides": options},
               "checks": {}, "entries": {}, "runtime": {
                   "minecraft_launched": False, "gradle_run": False,
                   "geometry_or_RETICLE_01_runtime_cause_attributed": False}}

    with zipfile.ZipFile(args.mc_source_jar) as mc:
        game, rec = archive_entry(mc, "net/minecraft/client/renderer/GameRenderer.java", [
            "float f = deltaTracker.getGameTimeDeltaPartialTick(true);",
            "private void renderItemInHand(Camera camera, float partialTick, Matrix4f projectionMatrix)",
            "this.renderItemInHand(camera, f, matrix4f1);", ".renderHandsWithItems("])
        receipt["entries"]["game_renderer"] = rec
        checked_fragment(game, ".renderHandsWithItems(\n                        partialTick,")
        hand, rec = archive_entry(mc, "net/minecraft/client/renderer/ItemInHandRenderer.java", [
            "public void renderHandsWithItems(float partialTicks,",
            "renderSpecificFirstPersonHand(InteractionHand.MAIN_HAND,",
            "renderSpecificFirstPersonHand(InteractionHand.OFF_HAND,"])
        receipt["entries"]["item_in_hand_renderer"] = rec
        for which in ("MAIN_HAND", "OFF_HAND"):
            checked_fragment(hand, f"renderSpecificFirstPersonHand(InteractionHand.{which}, poseStack, buffer, combinedLight, partialTicks,")
        timer, rec = archive_entry(mc, "net/minecraft/client/DeltaTracker.java", [
            "if (!runsNormally && this.frozen)",
            "return this.paused ? this.pausedDeltaTickResidual : this.deltaTickResidual;"])
        receipt["entries"]["delta_tracker"] = rec
        checked_fragment(timer, "if (!runsNormally && this.frozen) {\n                return 1.0F;\n            } else {\n                return this.paused ? this.pausedDeltaTickResidual : this.deltaTickResidual;")
        buffer, rec = archive_entry(mc, "com/mojang/blaze3d/vertex/BufferUploader.java", [
            "vertexbuffer.drawWithShader(RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(), RenderSystem.getShader());"])
        receipt["entries"]["buffer_uploader"] = rec
        vertex, rec = archive_entry(mc, "com/mojang/blaze3d/vertex/VertexBuffer.java", [
            "shader.setDefaultUniforms(this.mode, modelViewMatrix, projectionMatrix, Minecraft.getInstance().getWindow());"])
        receipt["entries"]["vertex_buffer"] = rec
        checked_fragment(vertex, "shader.setDefaultUniforms(this.mode, modelViewMatrix, projectionMatrix, Minecraft.getInstance().getWindow());\n        shader.apply();")
    with zipfile.ZipFile(args.neoforge_source_jar) as neo:
        hooks, rec = archive_entry(neo, "net/neoforged/neoforge/client/ClientHooks.java", [
            "public static boolean renderSpecificFirstPersonHand(",
            "new RenderHandEvent(hand, poseStack, bufferSource, packedLight, partialTick,"])
        receipt["entries"]["neoforge_client_hooks"] = rec
        event, rec = archive_entry(neo, "net/neoforged/neoforge/client/event/RenderHandEvent.java", [
            "this.partialTick = partialTick;", "public float getPartialTick()"])
        receipt["entries"]["render_hand_event"] = rec
        checked_fragment(event, "public float getPartialTick() {\n        return partialTick;")
    crosshair = _project_path(ROOT / "src/main/java/com/atlanticpho/destiny2mod/client/event/RenderCrosshairEvent.java")
    receipt["inputs"]["crosshair_consumer"] = file_record(crosshair)
    crosshair_text = crosshair.read_text(encoding="utf-8")
    receipt["entries"]["crosshair_consumer"] = {
        "path": str(crosshair.resolve()), "evidence": [evidence(crosshair_text,
        "float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);")]}
    receipt["checks"]["partial_tick"] = {
        "normal_running_true_equals_false": True, "only_boolean_divergence": "frozen && !runsNormally returns 1",
        "paused_uses_same_saved_residual": True, "render_hand_value_is_forwarded_without_resampling": True,
        "ordinary_movement_delay_explained_by_boolean_difference": False}

    javap_command = [str(args.javap), "-p", "-c", "-classpath", str(iris),
                     "net.irisshaders.iris.pipeline.programs.ExtendedShader"]
    bytecode = subprocess.run(javap_command, check=True, capture_output=True, text=True, encoding="utf-8").stdout
    apply = bytecode_method(bytecode, "public void apply();")
    matrices = bytecode_method(bytecode, "private void updateMatrices();")
    apply_calls = re.findall(r"// Method (\w+):\(\)V", apply)
    assert apply_calls == ["setupTextures", "updateMatrices", "updateUniforms", "applyBlendModes", "bindFramebuffer"], apply_calls
    assert "setDefaultUniforms(" not in bytecode, "ExtendedShader now overrides default MVP upload"
    assert "RenderSystem.getProjectionMatrix" not in matrices and "RenderSystem.getModelViewMatrix" not in matrices
    instructions = [line.strip() for line in matrices.splitlines() if re.match(r"\s*\d+: ", line)]
    set_targets = []
    for i, line in enumerate(instructions):
        if "// Method com/mojang/blaze3d/shaders/Uniform.set:" not in line:
            continue
        targets = []
        for j in range(i):
            match = re.search(r"// Field (\w+):Lcom/mojang/blaze3d/shaders/Uniform;", instructions[j])
            if match and not (j + 1 < len(instructions) and "Uniform.getFloatBuffer:" in instructions[j + 1]):
                targets.append(match.group(1))
        assert targets, "Could not identify Uniform.set receiver"
        set_targets.append(targets[-1])
    assert set_targets == ["projectionInverse", "projectionInverse", "modelViewInverse", "normalMatrix"], set_targets
    assert not any("putfield" in line and re.search(r"Field (PROJECTION_MATRIX|MODEL_VIEW_MATRIX):", line) for line in instructions)
    receipt["bytecode"] = {"command": javap_command, "stdout_sha256": sha(bytecode.encode()),
                           "apply": apply, "update_matrices": matrices, "uniform_set_receivers": set_targets}
    receipt["checks"]["iris_extended_shader"] = {
        "apply_preserves_supplied_mvp": True, "apply_adds_jitter": False,
        "matrix_updates_are_inverse_and_normal_only": True}

    hand_command = [str(args.javap), "-p", "-c", "-classpath", str(iris),
                    "net.irisshaders.iris.pathways.HandRenderer"]
    hand_bytecode = subprocess.run(hand_command, check=True, capture_output=True, text=True, encoding="utf-8").stdout
    setup = bytecode_method(hand_bytecode,
        "private com.mojang.blaze3d.vertex.PoseStack setupGlState(net.minecraft.client.renderer.GameRenderer, net.minecraft.client.Camera, org.joml.Matrix4fc, float);")
    assert re.search(r"iconst_0\s+\d+: invokeinterface[^\n]+invokeGetFov:", setup)
    for required in ("// float 0.125f", "Matrix4f.scale:(FFF)", "GameRenderer.getProjectionMatrix:",
                     "Matrix4f.mul:", "GameRenderer.resetProjectionMatrix:", "invokeBobHurt:", "invokeBobView:"):
        checked_fragment(setup, required)
    hand_methods = {}
    for method in ("renderSolid", "renderTranslucent"):
        declaration = f"public void {method}(org.joml.Matrix4fc, float, net.minecraft.client.Camera, net.minecraft.client.renderer.GameRenderer, net.irisshaders.iris.pipeline.WorldRenderingPipeline);"
        body = bytecode_method(hand_bytecode, declaration)
        positions = [body.index(token) for token in ("// Method setupGlState:",
            "// Method org/joml/Matrix4fStack.set:", "// Method com/mojang/blaze3d/systems/RenderSystem.applyModelViewMatrix:",
            "// Method net/minecraft/client/renderer/ItemInHandRenderer.renderHandsWithItems:")]
        assert positions == sorted(positions), f"{method} no longer applies hand matrices before rendering"
        assert body.index("// Method net/minecraft/client/renderer/GameRenderer.resetProjectionMatrix:") > positions[-1]
        assert body.index("// Method org/joml/Matrix4fStack.popMatrix:") > positions[-1]
        hand_methods[method] = body
    receipt["bytecode"]["hand_renderer"] = {
        "command": hand_command, "stdout_sha256": sha(hand_bytecode.encode()),
        "setup_gl_state": setup, **hand_methods}
    lens_path = _project_path(ROOT / "src/main/java/com/atlanticpho/destiny2mod/client/render/NativeLensRenderer.java")
    lens = lens_path.read_text(encoding="utf-8")
    receipt["inputs"]["native_lens_capture_consumer"] = file_record(lens_path)
    capture_anchors = [
        "var matrix=new Matrix4f(RenderSystem.getModelViewMatrix()).mul(pose.pose());",
        "QUEUE.add(new Draw(layer,matrix,new Matrix3f(matrix).invert().transpose(),new Matrix4f(RenderSystem.getProjectionMatrix())",
        "mv.pushMatrix();mv.identity();RenderSystem.applyModelViewMatrix();",
        "RenderSystem.setProjectionMatrix(d.projection,VertexSorting.DISTANCE_TO_ORIGIN);",
        "buffer.addVertex(d.pose,v[k]/16f,v[k+1]/16f,v[k+2]/16f)"]
    receipt["entries"]["native_lens_capture_consumer"] = {
        "path": str(lens_path.resolve()), "evidence": [evidence(lens, anchor) for anchor in capture_anchors]}
    receipt["checks"]["iris_hand_capture"] = {
        "hand_FOV_uses_getFov_false": True, "projection_depth_z_scale": 0.125,
        "bob_hurt_and_optional_bob_view_are_in_hand_modelview": True,
        "solid_and_translucent_apply_hand_matrices_before_render": True,
        "native_lens_captures_these_RenderSystem_matrices": True,
        "these_Iris_hand_changes_are_not_missing_from_native_lens_capture": True}

    with zipfile.ZipFile(pack) as photon:
        for name, entry, included in (
            ("solid_hand", "shaders/world0/gbuffers_hand.vsh", "/program/gbuffers_all_solid.vsh"),
            ("translucent_hand", "shaders/world0/gbuffers_hand_water.vsh", "/program/gbuffers_all_translucent.vsh")):
            text, rec = archive_entry(photon, entry, [f'#include "{included}"'])
            receipt["entries"][name] = rec
        settings, rec = archive_entry(photon, "shaders/settings.glsl", ["  #define TAA", "//#define TAAU"])
        receipt["entries"]["photon_settings"] = rec
        assert re.search(r"^\s*#define TAA\s*$", settings, re.M)
        assert not re.search(r"^\s*#define TAAU\s*$", settings, re.M)
        taa = options.get("TAA", "true") == "true"
        taau = options.get("TAAU", "false") == "true"
        assert taa and not taau, "Current bounded Photon audit requires native-resolution TAA enabled, TAAU disabled"
        props, rec = archive_entry(photon, "shaders/shaders.properties", [
            "variable.float.jitter_x =", "variable.float.jitter_y =", "uniform.vec2.taa_offset ="])
        receipt["entries"]["photon_uniforms"] = rec
        for axis in ("x", "y"):
            assert re.search(rf"variable\.float\.jitter_{axis}\s*=\s*frac\([^\n]+\)\s*\*\s*2\.0\s*-\s*1\.0", props)
        checked_fragment(props, "uniform.vec2.taa_offset = vec2(jitter_x / viewWidth, jitter_y / viewWidth)")
        multipliers = []
        for name, entry, variable, view_variable in (
            ("photon_solid_vertices", "shaders/program/gbuffers_all_solid.vsh", "clip_pos", "view_pos"),
            ("photon_translucent_vertices", "shaders/program/gbuffers_all_translucent.vsh", "position_clip", "position_view")):
            text, rec = archive_entry(photon, entry, [
                f"vec4 {variable} = project(gl_ProjectionMatrix, {view_variable});",
                f"{variable}.xy += taa_offset * {variable}.w * 0.66;"])
            position_anchors = (["vec3 pos = transform(gl_ModelViewMatrix, gl_Vertex.xyz);",
                "pos = view_to_scene_space(pos);", "pos = pos + cameraPosition;",
                "pos = animate_vertex(pos, is_top_vertex, light_levels.y, material_mask);",
                "pos = pos - cameraPosition;", "vec3 view_pos = scene_to_view_space(pos);"]
                if variable == "clip_pos" else [
                    "transform(gl_ModelViewMatrix, gl_Vertex.xyz); // To view space",
                    "position_scene = view_to_scene_space(position_scene); // To scene space",
                    "position_scene = position_scene + cameraPosition; // To world space",
                    "position_scene = animate_vertex(",
                    "position_scene = position_scene - cameraPosition; // Back to scene space",
                    "position_view = scene_to_view_space(position_scene);"])
            position_evidence = [evidence(text, anchor) for anchor in position_anchors]
            positions = [record["line"] for record in position_evidence]
            assert positions == sorted(positions), "Current Photon position roundtrip changed order"
            rec["evidence"].extend(position_evidence)
            assert not re.search(rf"\b{variable}\.z\s*(?:[+*/-]?=)", text)
            receipt["entries"][name] = rec
            match = re.search(rf"#elif defined TAA\s+{variable}\.xy \+= taa_offset \* {variable}\.w \* ([0-9.]+);\s+#endif", text)
            assert match, "Hand shader no longer uses the audited native-resolution TAA branch"
            multipliers.append(float(match.group(1)))
        assert multipliers[0] == multipliers[1]
        taa_text, rec = archive_entry(photon, "shaders/program/c4_taa_exposure.fsh", [
            "bool hand = closest.z < hand_depth;",
            "closest.xy - reproject_scene_space(closest_scene, hand, is_lod).xy;",
            "catmull_rom_filter_fast_rgb(colortex5, previous_uv, 0.6);",
            "current_color = mix(history_color, current_color, alpha);"])
        receipt["entries"]["photon_taa_history"] = rec
        space, rec = archive_entry(photon, "shaders/include/utility/space_conversion.glsl", [
            "hand ? vec3(0.0) : cameraPosition - previousCameraPosition;",
            "transform(gbufferPreviousModelView, scene_pos + camera_offset);"])
        receipt["entries"]["photon_temporal_reprojection"] = rec
        pixel_bound = multipliers[0] / 2
        receipt["checks"]["photon_temporal"] = {
            "TAA_enabled": taa, "TAAU_enabled": taau,
            "hand_vertices_add_jitter_after_mvp": True,
            "jitter_xy_ndc_absolute_upper_bound": f"{multipliers[0]} / viewWidth",
            "horizontal_pixel_absolute_upper_bound": pixel_bound,
            "vertical_pixel_absolute_upper_bound_formula": f"{pixel_bound} * viewHeight / viewWidth",
            "history_reprojection_and_history_blend_present": True,
            "jitter_is_subpixel_at_landscape_aspect": True,
            "large_geometry_detachment_explained_by_jitter": False,
            "RETICLE_01_caused_by_history": "not_runtime_attributed"}
        receipt["checks"]["bounded_hand_position_path"] = {
            "extra_shader_position_path_beyond_saved_MVP": [
                "view_to_scene_space", "+ cameraPosition", "animate_vertex",
                "- cameraPosition", "scene_to_view_space"],
            "same_roundtrip_present_in_solid_and_translucent": True,
            "no_explicit_clip_z_or_hand_FOV_edit_in_these_two_entry_functions": True,
            "roundtrip_cancels_in_exact_arithmetic_if_animate_vertex_is_identity": True,
            "camera_position_add_subtract_can_lose_float32_precision": True,
            "float32_error_magnitude_or_actual_camera_coordinates_measured": False,
            "animate_vertex_body_or_gun_material_mask_followed": False,
            "animate_vertex_effect_on_this_gun": "pending_bounded_gate_check",
            "only_jitter_remaining_claim_supported": False,
            "new_confirmed_cause_of_reported_large_detachment": False}

        # Expand only the direct animate_vertex call and its hand/material gate.
        # The existing near-origin geometry helper is not evidence against this
        # shader's coordinate-dependent float32 world-position roundtrip.
        displacement, rec = archive_entry(photon, "shaders/include/vertex/displacement.glsl", [
            "#undef WAVING_PLANTS", "#undef WAVING_LEAVES", "#undef WATER_DISPLACEMENT",
            "vec3 animate_vertex(", "switch (material_mask)", "default:"])
        receipt["entries"]["photon_vertex_displacement_gate"] = rec
        checked_fragment(displacement, "#if !defined PROGRAM_GBUFFERS_TERRAIN && \\\n    !(defined PROGRAM_SHADOW_FALLBACK || defined PROGRAM_SHADOW_SOLID || \\\n      defined PROGRAM_SHADOW_CUTOUT)\n#undef WAVING_PLANTS\n#undef WAVING_LEAVES\n#endif")
        checked_fragment(displacement, "#if !defined PROGRAM_GBUFFERS_WATER && \\\n    !(defined PROGRAM_SHADOW_FALLBACK || defined PROGRAM_SHADOW_WATER)\n#undef WATER_DISPLACEMENT\n#endif")
        utility, rec = archive_entry(photon, "shaders/include/vertex/utility.glsl", [
            "uint get_material_mask()", "defined PROGRAM_GBUFFERS_HAND || defined PROGRAM_GBUFFERS_HAND_WATER"])
        receipt["entries"]["photon_hand_material_id_gate"] = rec
        checked_fragment(utility, ") && defined IS_IRIS\n    return uint(max(currentRenderedItemId - 10000, 0));")
        global_text, rec = archive_entry(photon, "shaders/include/global.glsl", ['#include "/settings.glsl"'])
        receipt["entries"]["photon_global_program_gate"] = rec
        masks, rec = archive_entry(photon, "shaders/include/misc/material_masks.glsl", [])
        receipt["entries"]["photon_material_masks_macro_check"] = rec
        assert not re.search(r"^\s*#define\s+PROGRAM_", global_text + "\n" + settings, re.M)
        assert not re.search(r"^\s*#define\s+(WAVING_PLANTS|WAVING_LEAVES|WATER_DISPLACEMENT|PROGRAM_\w+)", masks, re.M)
        for entry, program in (("shaders/world0/gbuffers_hand.vsh", "PROGRAM_GBUFFERS_HAND"),
                               ("shaders/world0/gbuffers_hand_water.vsh", "PROGRAM_GBUFFERS_HAND_WATER")):
            entry_text = photon.read(entry).decode()
            assert re.findall(r"^#define (PROGRAM_\w+)\s*$", entry_text, re.M) == [program]
        animate = displacement[displacement.index("vec3 animate_vertex("):displacement.rindex("#endif // INCLUDE_VERTEX_DISPLACEMENT")]
        effective, removed = re.subn(r"#ifdef (?:WATER_DISPLACEMENT|WAVING_PLANTS|WAVING_LEAVES)\b.*?#endif", "", animate, flags=re.S)
        assert removed == 3, "Displacement cases changed; review hand gates again"
        assert re.findall(r"\breturn\s+([^;]+);", effective) == ["world_pos"]
        assert not re.search(r"world_pos(?:\.[xyz]+)?\s*[+*/-]=", effective)
        receipt["entries"]["photon_vertex_displacement_gate"]["effective_hand_function_after_three_undefs"] = effective.strip()
        receipt["checks"]["bounded_hand_position_path"].update({
            "animate_vertex_body_followed": True,
            "hand_material_id_producer_followed": True,
            "actual_gun_currentRenderedItemId_measured": False,
            "animate_vertex_body_or_gun_material_mask_followed": True,
            "animate_vertex_effect_on_this_gun": "identity_for_hand_programs_regardless_of_material_id",
            "hand_displacement_macros_undefined": ["WAVING_PLANTS", "WAVING_LEAVES", "WATER_DISPLACEMENT"],
            "player_displacement_computed_but_never_applied_in_hand_branch": True,
            "near_origin_helper_excludes_far_coordinate_float_precision": False,
            "bounded_macro_gate_check_is_full_GPU_preprocessing": False})
    receipt["scope"] = {
        "verified": "local source forwarding, installed Iris bytecode, active Photon source/configuration",
        "not_verified": "GPU draw equivalence, layer motion in MC, actual temporal lag, RETICLE-01 root cause",
        "production_or_configuration_modified": False}
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(receipt, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(json.dumps({"receipt": str(args.output.resolve()), "sha256": sha(args.output.read_bytes()),
                      "checks": receipt["checks"]}, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
