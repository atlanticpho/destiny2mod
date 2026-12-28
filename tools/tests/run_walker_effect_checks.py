"""Run Walker CPU effect geometry checks against the current Gradle output."""

from run_animation_system_checks import OUT, run_checks


if __name__ == '__main__':
    raise SystemExit(run_checks(('EffectGeometryChecks',),
                               {'EffectGeometryChecks': [str(OUT / 'meshes.json')]}))
