"""Freeze a manual static frame/API review; do not execute any renderer."""
import argparse
from pathlib import Path
import prepare_solar_grenade_field_owner as base


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh static review receipt required')
    a.out.mkdir(parents=True);root=base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'
    names=['NativeSolarMcRenderer','NativeSolarMcSharedBindings','NativeSolarMcLightRenderer','NativeSolarMcLightFrame',
           'NativeSolarMcColourFeedback','NativeSolarMcCameraFeedback','NativeSolarMcFrameTargets','NativeSolarLightGridFrame',
           'NativeSolarMcFrameBindings','NativeSolarMcSpace','NativeSolarGrenadeFactory','NativeSolarParticleRecordUpdate','NativeSolarParticleCpu']
    files={}
    for name in names:
        source=root/(name+'.java');frozen=a.out/source.name;frozen.write_bytes(base.raw(source))
        files[name]=dict(source=base.ref(source),frozen=base.ref(frozen))
    base.save(a.out/'report.json',dict(item=2216698406,tool=base.ref(__file__),files=files,
        static_review=[
            'Root renderer prepares one common grid for every cast, submits all opaque meshes, and rasterizes the same light snapshot once; raster never clears/recomputes grids.',
            'SharedBindings accepts GridView and supplies three resolved volumes plus per-cast translated probe96 origins; local identity/allocation never crosses cast registries.',
            'Common and actual cast source spaces both use unitsPerBlock1 with identical axes; offset-only merging is valid for this concrete Factory.',
            'FrameTargets refreshes existing depth/surface textures in place; previously captured shared-resource views retain correct allocation identities.',
            'Light raster reads current targets.resources after opaque surface publication; its two MRTs alone are cleared at raster.',
            'ColourFeedback receives actual mcOrigin from each cast and converts to the common camera space before projection; source timestamps choose the four newest entries.',
            'finishFrame captures completed hand colour then applies owned screens and colour feedback once; colour collection does not advance source clocks.',
            'ParticleRecordUpdate supplies age42->age0->stage4, movement and angular state. Before-birth compaction and per-record banks0/1 are required by its concrete caller.',
            'ParticleCpu emitter import now excludes banks0/1; newly born records retain their own lane masks. Collector integration is being completed by the particle owner.'
        ],
        limitations=['No runtime admission, Java compilation, JVM, formula evaluation, GL or MC was performed.',
            'This is a bounded source/interface review, not final visual acceptance.',
            'ParticleCollector is under concurrent assembly and is intentionally not asserted complete by this review.',
            'If a future cast changes source axes or scale, the present translation-only common-space merge must be extended.'],
        source_only=True,Java_compiled=False,native_executed=False,formulas_evaluated=False,VM_run=False,GL_run=False,MC_run=False,
        runtime_admitted=False,whole_skill_test_allowed=False,complete_skill=False))
    print(dict(files=len(files),source_only=True))


if __name__=='__main__':main()
