"""Recheck the finite skill visual admission routes; no build/game invocation.

This is a source/consumer audit, not a GPU census or native-VFX restoration test.
Writes a fresh receipt and pinned source snapshot; refuses to overwrite receipts.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path

import argparse
from datetime import datetime, timezone
import hashlib
import json
from pathlib import Path
import re
import shutil
import sys
from zipfile import ZipFile

BASE = "src/main/java/com/atlanticpho/destiny2mod/"
MODIFIED = [
    "client/render/NativeGrenadeScreenPreview.java",
    "client/effects/SnowstormEffects.java",
    "client/effects/VolumetricEffects.java",
    "armor/ArmorEffects.java",
    "combat/StasisCrystalCombat.java",
]
SNOW_CALLERS = {
    "client/ArcClassVisuals.java", "client/HunterVisuals.java",
    "client/effects/GuardianEffectEvents.java", "client/effects/SnowstormEffects.java",
    "client/effects/VolumetricEffects.java", "client/render/armor/ArcBodyAura.java",
    "client/render/BarricadeRenderer.java", "client/render/OrbRenderer.java",
    "client/render/PulseGrenadeRenderer.java",
}
LEGACY_ARC_LAYERS = {
    "d2_arc_field", "d2_arc_cloud", "d2_arc_shell",
    "d2_arc_bolt", "d2_arc_core", "d2_arc_spark",
}


def sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def masked(source: str) -> str:
    """Blank comments/string contents without changing character offsets."""
    pattern = r'//[^\n]*|/\*[\s\S]*?\*/|"(?:\\.|[^"\\])*"|\'(?:\\.|[^\'\\])*\''
    return re.sub(pattern, lambda m: re.sub(r"[^\n]", " ", m.group()), source)


def method(source: str, name: str, occurrence: int = 0) -> str:
    clean = masked(source)
    pattern = r"(?:public|private|protected|static)[^;{}]*\b" + re.escape(name) + r"\s*\([^;{}]*\)\s*(?:throws\s+[^;{}]+)?\s*\{"
    matches = list(re.finditer(pattern, clean))
    if len(matches) <= occurrence:
        raise ValueError(f"Cannot find method {name} #{occurrence}")
    start = matches[occurrence].start()
    opening = clean.index("{", start)
    depth = 1
    for index in range(opening + 1, len(clean)):
        if clean[index] == "{":
            depth += 1
        elif clean[index] == "}":
            depth -= 1
            if depth == 0:
                return source[start:index + 1]
    raise ValueError(f"Unclosed method {name}")


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", type=Path, default=_project_path(Path(__file__)).resolve().parents[3])
    parser.add_argument("--out", type=Path, required=True)
    parser.add_argument("--minecraft-sources", type=Path)
    args = parser.parse_args()
    repo, out = args.repo.resolve(), args.out.resolve()
    if (out / "receipt.json").exists():
        raise SystemExit("Refusing to overwrite receipt.json; choose a fresh --out")
    out.mkdir(parents=True, exist_ok=True)
    sources = {}
    source_bytes = {}
    checks = []
    findings = []

    def read(relative: str) -> str:
        if relative not in sources:
            path = _project_path(repo / BASE / relative)
            data = path.read_bytes()
            source_bytes[relative] = data
            sources[relative] = {"path": BASE + relative, "sha256": sha(data), "bytes": len(data)}
        return source_bytes[relative].decode("utf-8-sig")

    def check(label: str, passed: bool, **details):
        checks.append({"check": label, "passed": bool(passed), **details})

    def hit(relative: str, needle: str):
        source = read(relative)
        index = source.index(needle)
        return {"path": BASE + relative, "line": source.count("\n", 0, index) + 1,
                "source_sha256": sources[relative]["sha256"], "excerpt": source.splitlines()[source.count("\n", 0, index)].strip()}

    def finding(identifier: str, status: str, route: str, references, limits: str):
        findings.append({"id": identifier, "status": status, "route": route,
                         "references": [hit(path, needle) for path, needle in references], "limits": limits})

    guardian = read("client/effects/GuardianElementEffects.java")
    check("authored_admission_false", "return false;" in method(guardian, "authoredSkillEffectsAllowed"))
    check("native_admission_false", "return false;" in method(guardian, "nativeSkillEmittersAdmitted"))
    check("event_lifecycle_has_no_draw_event", not re.search(r"Render(?:Gui|LevelStage|Hand)Event|addParticle\(|sendParticles\(|addVertex\(|glDraw", guardian))

    screen = read("client/render/NativeGrenadeScreenPreview.java")
    for name, sink in (("start", "taps = count;"), ("beforeHud", "event.getGuiGraphics().flush();")):
        body = method(screen, name)
        gate = body.find("if (!GuardianElementEffects.nativeSkillEmittersAdmitted())")
        check(f"radial_{name}_gate_precedes_activation_or_draw", 0 <= gate < body.find(sink)
              and "stop();" in body[gate:body.find(sink)] and "return" in body[gate:body.find(sink)])
    finding("radial_debug_preview", "fixed_both_admission_and_draw", "/d2native radial -> start -> RenderGuiEvent.Pre -> full-screen blur", [
        ("client/render/NativeGrenadeScreenPreview.java", "private static int start"),
        ("client/render/NativeGrenadeScreenPreview.java", "public static void beforeHud")],
        "86657 pixel shader retained. Diagnostic strength/weights/center are not a confirmed 245048 skill dispatch. No runtime relaunch in this audit.")

    snow = read("client/effects/SnowstormEffects.java")
    set_body = re.search(r"AUTHORED_SKILL_EFFECTS=Set\.of\(([\s\S]*?)\);", snow).group(1)
    blocked = set(re.findall(r'"([^"\n]+)"', set_body))
    asset_paths = sorted((_project_path(repo / "src/main/resources/assets/destiny2mod/guardian_effects")).glob("*.particle.json"))
    asset_names = {p.name.removesuffix(".particle.json") for p in asset_paths}
    arc_layers_body = re.search(r"Layer\[\] LAYERS\s*=\s*\{([\s\S]*?)\};", read("ability/ArcGrenadeFx.java")).group(1)
    arc_names = set(re.findall(r'new Layer\("([^"\n]+)"', arc_layers_body))
    check("legacy_arc_layer_names_match_actual_layer_table", arc_names == LEGACY_ARC_LAYERS,
          missing=sorted(LEGACY_ARC_LAYERS - arc_names), unexpected=sorted(arc_names - LEGACY_ARC_LAYERS))
    retired_path = _project_path(repo / "art/abilities/d2_skills_245048_20261010/skill_effects_20261012/retired_authored_skill_fx_run1/receipt.json")
    retired = json.loads(retired_path.read_text(encoding="utf-8"))
    retired_names = {_project_path(Path(row["runtime_path"])).name.removesuffix(".particle.json") for row in retired["rows"]
                     if row["runtime_path"].startswith("src/main/resources/")}
    check("authored_emitter_runtime_resources_removed", not asset_names and len(retired_names) == 31,
          runtime_names=sorted(asset_names), archived_definition_count=len(retired_names))
    check("removed_emitter_bytes_preserved", all((_project_path(repo / row["archived_path"])).is_file()
          and sha((_project_path(repo / row["archived_path"])).read_bytes()) == row["sha256"] for row in retired["rows"]))
    build = (_project_path(repo / "build.gradle")).read_text(encoding="utf-8-sig")
    check("build_rejects_reexported_and_stale_authored_emitters", build.count('exclude("assets/destiny2mod/guardian_effects/**")') == 2)
    atlas_path = retired_path.parent.parent / "retired_authored_skill_atlases_run1/receipt.json"
    atlases = json.loads(atlas_path.read_text(encoding="utf-8"))
    check("authored_skill_atlases_removed_from_source_and_processed_resources",
          atlases["authored_atlas_count"] == 8 and all(not (_project_path(repo / row["runtime_path"])).exists() for row in atlases["rows"]))
    check("retired_atlas_bytes_preserved", all((_project_path(repo / row["archived_path"])).is_file()
          and sha((_project_path(repo / row["archived_path"])).read_bytes()) == row["sha256"] for row in atlases["rows"]))
    atlas_names = {_project_path(Path(row["runtime_path"])).stem for row in atlases["rows"]}
    check("build_rejects_reexported_and_stale_authored_atlases",
          build.count("retiredSkillAtlases.each { exclude(it) }") == 2
          and all("'" + name + "'" in build for name in atlas_names))
    shader_path = retired_path.parent.parent / "retired_authored_skill_shaders_run1/receipt.json"
    shaders = json.loads(shader_path.read_text(encoding="utf-8"))
    check("authored_skill_shaders_removed_from_source_and_processed_resources",
          shaders["reviewed_runtime_count"] == 21 and all(not (_project_path(repo / row["runtime_path"])).exists() for row in shaders["rows"]))
    check("retired_shader_bytes_preserved", all((_project_path(repo / row["archived_path"])).is_file()
          and sha((_project_path(repo / row["archived_path"])).read_bytes()) == row["sha256"] for row in shaders["rows"]))
    check("build_rejects_reexported_and_stale_authored_shaders",
          build.count("retiredSkillShaders.each { exclude(it) }") == 2
          and all("'" + name + "'" in build for name in shaders["shader_names"]))
    bootstrap = read("Destiny2Mod.java")
    check("authored_shader_bootstrap_listeners_removed", "RiftShaders.register(event)" not in bootstrap and "PulseShaders.register(event)" not in bootstrap)
    for shader_class in ("RiftShaders", "PulseShaders"):
        check("retired_shader_registration_defence_" + shader_class,
              "if (!com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects.authoredSkillEffectsAllowed()) return;"
              in method(read("client/render/" + shader_class + ".java"), "register"))
    expected_blocked = retired_names | LEGACY_ARC_LAYERS
    check("all_current_guardian_effect_names_explicitly_blocked", blocked == expected_blocked,
          blocked_count=len(blocked), resource_count=len(asset_names),
          retained_legacy_layer_count=len(LEGACY_ARC_LAYERS),
          missing=sorted(expected_blocked - blocked), extra=sorted(blocked - expected_blocked))
    for name, occurrence in (("prepare", 0), ("definition", 0), ("draw", 1), ("surface", 0)):
        body = method(snow, name, occurrence)
        check(f"snowstorm_{name}_central_gate", "admitted(name)" in body)
    volume = read("client/effects/VolumetricEffects.java")
    body = method(volume, "draw")
    check("volumetric_direct_entry_blocks_fallback", body.index("if(!SnowstormEffects.admitted(name))return true;") < body.index("EffectGeometry.shape(name)"))
    call_inventory = []
    caller_paths = set()
    pattern = re.compile(r"\b(?:SnowstormEffects\.(?:draw|surface|definition|material)|VolumetricEffects\.draw)\s*\(")
    for path in sorted((_project_path(repo / BASE)).rglob("*.java")):
        source = path.read_text(encoding="utf-8-sig")
        relative = path.relative_to(_project_path(repo / BASE)).as_posix()
        for match in pattern.finditer(source):
            line = source.count("\n", 0, match.start()) + 1
            caller_paths.add(relative)
            call_inventory.append({"path": BASE + relative, "line": line, "excerpt": source.splitlines()[line - 1].strip()})
            read(relative)
    check("no_unreviewed_snowstorm_or_volumetric_callers", caller_paths <= SNOW_CALLERS,
          unexpected=sorted(caller_paths - SNOW_CALLERS))
    finding("central_authored_skill_names", "defence_added_no_previous_reachable_caller_bypass", "resource reload/definition/draw/surface -> exact skill-name admission; Volumetric direct entry also consumes blocked draw", [
        ("client/effects/SnowstormEffects.java", "AUTHORED_SKILL_EFFECTS=Set.of"),
        ("client/effects/SnowstormEffects.java", "if(!admitted(name))continue;"),
        ("client/effects/VolumetricEffects.java", "if(!SnowstormEffects.admitted(name))return true;")],
        f"{len(retired_names)} authored skill definitions are archived outside runtime resources, with resource/JAR exclusions against stale or reexported copies. These names and {len(LEGACY_ARC_LAYERS)} retained ArcGrenadeFx layer names remain excluded from load/draw. Original research is retained. Walker uses MATERIAL directly; no independent weapon effect-name block was added.")

    gated = [
        ("client/ArcClassVisuals.java", "authoredSkillEffectsAllowed"),
        ("client/HunterVisuals.java", "authoredSkillEffectsAllowed"),
        ("client/effects/GuardianEffectEvents.java", "authoredSkillEffectsAllowed"),
        ("client/render/armor/ArcBodyAura.java", "authoredSkillEffectsAllowed"),
        ("client/render/BarricadeRenderer.java", "authoredSkillEffectsAllowed"),
        ("client/render/PulseGrenadeRenderer.java", "authoredSkillEffectsAllowed"),
        ("client/render/PulseGrenadeModel.java", "authoredSkillEffectsAllowed"),
        ("client/render/OrbRenderer.java", "authoredSkillEffectsAllowed"),
        ("client/effects/SkillVfxPrototypes.java", "authoredSkillEffectsAllowed"),
        ("client/render/NativeGrenadeParticlePreview.java", "nativeSkillEmittersAdmitted"),
        ("client/render/NativeGrenadeExplosionPreview.java", "nativeSkillEmittersAdmitted"),
    ]
    for path, gate in gated:
        check("existing_caller_gate_" + _project_path(Path(path)).stem, gate in read(path))
    for path in ("client/render/PulseVfx.java", "client/render/HealingRiftRenderer.java"):
        check("constant_disabled_" + _project_path(Path(path)).stem, "public static final boolean ENABLED = false;" in read(path))
    finding("existing_closed_skill_renderers", "statically_blocked", "Arc/Hunter/event/armor/screen/entity render subscribers and debug probes", gated,
        "Existing gates were reviewed and left intact. Pulse/rift shader toggles and textual probes cannot change compile-time ENABLED=false. Helper native shader passes have only the gated preview owner.")

    armor = read("armor/ArmorEffects.java")
    check("class_absorption_hides_status_particles", "new MobEffectInstance(MobEffects.ABSORPTION,100,0,false,false,true)" in method(armor, "classCast"))
    finding("class_absorption_particles", "fixed", "NativeClassGameplay.spend / Arc class releases / barricade / thruster -> ArmorEffects.classCast -> vanilla status particles", [
        ("armor/ArmorEffects.java", "public static void classCast"),
        ("ability/NativeClassGameplay.java", "ArmorEffects.classCast(owner)")],
        "Effect duration, absorption value and HUD icon preserved. visible=false disables particles; blindness fog and actual invisibility remain gameplay states, not a restored native FX claim.")

    crystal = read("combat/StasisCrystalCombat.java")
    freeze = method(crystal, "freezeImpl")
    check("skill_freeze_does_not_write_vanilla_screen_state", "if(!(owner instanceof FreezeSource))target.setTicksFrozen(Math.max(target.getTicksFrozen(),100));" in freeze)
    check("freeze_gameplay_and_source_cleanup_retained", all(s in crystal for s in (
        "new FreezeSource(owner,kind)", "target.setDeltaMovement(Vec3.ZERO)", "frozen(LivingEntity target)",
        "state.owners.remove(new FreezeSource(owner,kind))", "if(state.until()<=target.level().getGameTime())")))
    check("crystal_snowflake_emission_skips_skill_adapter", crystal.count('if(!"minecraft_adapter".equals(p.parameterSource))level.sendParticles(') == 2)
    for path in ("ability/NativeGrenadeGameplay.java", "ability/NativeRoamingSupers.java"):
        check("skill_crystal_profile_is_mc_adapter_" + _project_path(Path(path)).stem, 'p.parameterSource="minecraft_adapter"' in read(path))
    check("skill_crystal_entity_invisible", 'if("minecraft_adapter".equals(profile.parameterSource))crystal.setInvisible(true);' in read("entity/StasisCrystalEntity.java"))
    check("crystal_renderer_respects_invisible", "if(entity.isInvisible()||entity.isRemoved())return;" in read("client/render/StasisCrystalRenderer.java"))
    finding("freeze_powder_snow_screen", "fixed_for_owned_skills_weapon_and_environment_preserved", "SkillElementCombat.freeze(owner,kind) -> FreezeSource -> freezeImpl -> former FrozenTicks write -> vanilla Gui powder-snow overlay", [
        ("combat/SkillElementCombat.java", "StasisCrystalCombat.freeze(target,ticks,owner,kind)"),
        ("combat/StasisCrystalCombat.java", "if(!(owner instanceof FreezeSource))target.setTicksFrozen"),
        ("combat/StasisCrystalCombat.java", "if(state.until()<=target.level().getGameTime())")],
        "Skill entry leaves existing FrozenTicks unchanged. Raw/legacy weapon freeze still writes FrozenTicks. Removing a skill source does not thaw while legacyUntil or another source remains active. Freeze FROZEN status, slow, AI/movement mixins and source cleanup are preserved. This is source-flow proof, not a newly executed server test.")
    finding("crystal_construct_render", "statically_blocked_for_skills_weapon_preserved", "skill glacier/behemoth -> minecraft_adapter profile -> invisible entity -> renderer early return; shatter skips snowflake", [
        ("entity/StasisCrystalEntity.java", 'if("minecraft_adapter".equals(profile.parameterSource))'),
        ("client/render/StasisCrystalRenderer.java", "if(entity.isInvisible()||entity.isRemoved())return;"),
        ("combat/StasisCrystalCombat.java", 'if(!"minecraft_adapter".equals(p.parameterSource))level.sendParticles')],
        "No bound native crystal mesh yet. Physics and damage remain active. Legacy gun crystals and gun shatter particles remain deliberately intact.")

    emissions = []
    direct_pattern = re.compile(r"\.(?:sendParticles|addParticle|addAlwaysVisibleParticle)\s*\(")
    for prefix in ("ability", "armor", "entity/GuardianSkillProjectileEntity.java"):
        root = _project_path(repo / BASE / prefix)
        paths = root.rglob("*.java") if root.is_dir() else [root]
        for path in sorted(paths):
            source = path.read_text(encoding="utf-8-sig")
            for match in direct_pattern.finditer(masked(source)):
                line = source.count("\n", 0, match.start()) + 1
                emissions.append({"path": path.relative_to(repo).as_posix(), "line": line, "excerpt": source.splitlines()[line - 1].strip()})
    check("no_direct_skill_or_armor_particle_calls", not emissions, calls=emissions)

    bomb = read("ability/VoidHunterAbilities.java")
    check("snare_bomb_hides_substitute_item_after_construction", "state=s;hideSubstituteVisual();" in bomb
          and "setInvisible(true);setItem(net.minecraft.world.item.ItemStack.EMPTY);" in method(bomb, "hideSubstituteVisual"))
    check("snare_bomb_load_reapplies_hidden_item", "super.readAdditionalSaveData(tag);hideSubstituteVisual();" in method(bomb, "readAdditionalSaveData"))
    check("snare_bomb_server_collision_carrier_is_not_client_tracked", "return false;" in method(bomb, "broadcastToPlayer"))
    finding("snare_bomb_temporary_snowball", "item_hidden_and_server_only", "selected Snare Bomb -> VisualBomb server Snowball collision transport -> ChunkMap broadcastToPlayer=false prevents vanilla client spawn/tick", [
        ("ability/NativeMeleeAnimations.java", "1139822081L"),
        ("ability/VoidHunterAbilities.java", "private void hideSubstituteVisual"),
        ("ability/VoidHunterAbilities.java", "public boolean broadcastToPlayer")],
        "Invisible alone is insufficient because vanilla ThrownItemRenderer ignores it. EMPTY is synchronized after the nonempty vanilla default. The tracking override also suppresses inherited client water bubbles without changing server motion, water drag, collision or damage. Exact Entity/ChunkMap/ServerEntity consumers are pinned in solar_fx_cleanup_audit_run1; no runtime verification was executed in this audit.")

    finding("retained_diagnostics_and_gameplay", "reachable_intentionally_not_skill_replacement", "opt-in /d2anim sockets axes; status HUD icons; actual blindness/invisibility; sound", [
        ("client/effects/GuardianAnimationDebug.java", "if(!sockets||"),
        ("ability/NativeMeleeStatuses.java", "false,false,true"),
        ("ability/NativeRoamingSupers.java", "MobEffects.INVISIBILITY,40,0,false,false,true")],
        "Socket axes default off and are an explicit positional diagnostic, not a cast VFX. No authored skill FX was retained for visibility. Base Minecraft hit/death/environment presentation is outside this removal.")
    finding("weapons_and_walker", "preserved_separate_producers", "gun shot/projectile/perk renderers, Techsec kinetic weapon wave, Walker geometry", [
        ("armor/TechsecEffect.java", "public static boolean kinetic"),
        ("client/effects/WalkerEffects.java", "VolumetricEffects.MATERIAL"),
        ("client/render/GuardianSkillProjectileRenderer.java", "NativeSkillMeshAssets.worldMesh")],
        "Techsec's visible blindness effect originates only from GunDamageSource kinetic set effects; it is not silently changed by the skill-only sweep. Original source mesh/texture draw routes remain admitted independently; no synthetic core fallback is added.")

    vanilla_evidence = None
    candidates = [args.minecraft_sources] if args.minecraft_sources else sorted(
        (Path.home() / ".gradle/caches/neoformruntime/intermediate_results").glob("decompile_*.jar"))
    for candidate in candidates:
        if candidate is None:
            continue
        with ZipFile(candidate) as archive:
            entry = "net/minecraft/client/gui/Gui.java"
            if entry not in archive.namelist():
                continue
            data = archive.read(entry)
            source = data.decode("utf-8")
            needle = "this.minecraft.player.getTicksFrozen() > 0"
            if needle not in source:
                continue
            index = source.index(needle)
            line = source.count("\n", 0, index) + 1
            excerpt = "\n".join(source.splitlines()[max(0, line - 5):line + 5])
            (out / "minecraft_gui_frozen_overlay_excerpt.txt").write_text(excerpt + "\n", encoding="utf-8")
            vanilla_evidence = {"archive": str(candidate.resolve()), "entry": entry,
                "entry_sha256": sha(data), "line": line, "excerpt_file": "minecraft_gui_frozen_overlay_excerpt.txt"}
            effect_entry = "net/minecraft/world/effect/MobEffectInstance.java"
            effect_data = archive.read(effect_entry)
            effect_source = effect_data.decode("utf-8")
            effect_lines = effect_source.splitlines()
            excerpt = "\n".join(effect_lines[52:82])
            (out / "vanilla_mob_effect_constructor_excerpt.txt").write_text(excerpt + "\n", encoding="utf-8")
            vanilla_evidence["status_effect"] = {"entry": effect_entry, "entry_sha256": sha(effect_data),
                "excerpt_first_line": 53, "excerpt_file": "vanilla_mob_effect_constructor_excerpt.txt"}
            check("vanilla_three_argument_status_defaults_visible", bool(re.search(
                r"public MobEffectInstance\(Holder<MobEffect>[^)]*, int [^,]+, int [^)]+\)\s*\{\s*this\([^;]+, false, true\);", effect_source)))
            break
    check("vanilla_frozen_overlay_consumer_found_locally", vanilla_evidence is not None)

    for relative, metadata in sources.items():
        target = out / "source_snapshot" / relative
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_bytes(source_bytes[relative])
        metadata["snapshot"] = target.relative_to(out).as_posix()
    resources = [{"path": p.relative_to(repo).as_posix(), "sha256": sha(p.read_bytes()), "bytes": p.stat().st_size} for p in asset_paths]
    receipt = {"schema": 1, "created_utc": datetime.now(timezone.utc).isoformat(), "repo": str(repo),
        "validation_kind": "finite_static_runtime_call_path_and_admission_audit", "gradle_run": False,
        "client_run": False, "server_gametest_run": False, "gpu_draw_census": False,
        "native_vfx_restored": False, "known_emitter_material_dispatch_gap_remains": True,
        "modified_production_files_this_audit": [BASE + p for p in MODIFIED],
        "checks_passed": all(c["passed"] for c in checks), "checks": checks, "findings": findings,
        "snowstorm_call_inventory": call_inventory, "blocked_skill_effect_names": sorted(blocked),
        "retained_research_resource_pins": resources, "vanilla_consumer": vanilla_evidence,
        "source_files": sources, "tool_sha256": sha(_project_path(Path(__file__)).read_bytes())}
    (out / "receipt.json").write_text(json.dumps(receipt, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    coexist = {"validation_kind": "static_source_paths_not_executed_gameplay",
        "source_sha256": sources["combat/StasisCrystalCombat.java"]["sha256"],
        "cases": [
            {"sequence": "skill only, previous environment FrozenTicks=0", "write": "FreezeSource skips write; value remains 0", "gameplay": "FROZEN entry and movement/AI ownership active"},
            {"sequence": "skill only, existing environment FrozenTicks=N", "write": "FreezeSource skips write; N is left unchanged", "gameplay": "owned freeze independent from environment state"},
            {"sequence": "weapon legacy then skill, then clear skill", "write": "legacy writes >=100; skill skips write", "cleanup": "legacyUntil>now prevents thaw; FrozenTicks retained"},
            {"sequence": "skill then weapon legacy, then clear skill", "write": "skill skips write; subsequent legacy still writes >=100", "cleanup": "legacyUntil>now prevents thaw; FrozenTicks retained"},
            {"sequence": "two skills of different ArmorStat kinds, clear one", "write": "neither skill writes FrozenTicks", "cleanup": "other owner/kind deadline prevents thaw; independent freeze remains"},
        ], "limits": "This table follows the actual freezeImpl/clearOwned/until/thaw branches; it is not a newly executed Minecraft test."}
    (out / "freeze_source_coexistence_paths.json").write_text(json.dumps(coexist, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    lines = ["# Skill visual admission runtime-path audit", "", "Static source audit only. No Gradle, server test or client was run; no native VFX restoration acceptance.", "",
             f"Checks: {sum(c['passed'] for c in checks)}/{len(checks)}. Current authored skill definitions blocked centrally: {len(blocked)}.", ""]
    for row in findings:
        lines.extend([f"## {row['id']}", "", f"Status: `{row['status']}`", "", row["route"], ""])
        lines.extend(f"- `{ref['path']}:{ref['line']}` — `{ref['excerpt']}`" for ref in row["references"])
        lines.extend(["", row["limits"], ""])
    lines.extend(["## Re-run", "", "Use a fresh output directory; the tool refuses an existing receipt.", "", "```powershell",
        "& 'C:/Users/Administrator/AppData/Local/Programs/Python/Python312/python.exe' -X utf8 -B tools/destiny_skill_assets/latest/audit_skill_fx_runtime_admission.py --out art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_only_runtime_audit_FRESH",
        "```", ""])
    (out / "REVIEW.md").write_text("\n".join(lines), encoding="utf-8")
    print(json.dumps({"receipt": str(out / "receipt.json"), "checks_passed": receipt["checks_passed"],
        "checks": len(checks), "failed": [c["check"] for c in checks if not c["passed"]], "reviewed_sources": len(sources)}, ensure_ascii=False))
    return 0 if receipt["checks_passed"] else 1


if __name__ == "__main__":
    sys.exit(main())
