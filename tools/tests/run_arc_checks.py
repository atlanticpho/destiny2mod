"""Run the Arc suite against the current Gradle output without a game window."""

from run_animation_system_checks import CLIPS, run_checks

TESTS = ('AbilityChecks', 'ArcAbilityChecks', 'ArcChargePacketChecks', 'ArcExpansionChecks',
         'ArcMobilityChecks', 'FistsChecks', 'GuardianMovementChecks', 'SnowstormChecks',
         'ThundercrashChecks')


if __name__ == '__main__':
    raise SystemExit(run_checks(TESTS, {'GuardianMovementChecks': [str(CLIPS)]}))
