"""Run the armor suite against the current Gradle output without a game window."""

from run_animation_system_checks import run_checks

TESTS = ('ArmorSystemsChecks', 'ClothChecks', 'SnowstormChecks')


if __name__ == '__main__':
    raise SystemExit(run_checks(TESTS, {}))
