"""Package exact frozen main outputs and prepare a disposable JAR client check.

The validation addon is never part of the distributable or installation. The
template contributes only its manifest and already declared bundled libraries.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from artifact_store import ArtifactStore
import argparse,hashlib,json,shutil,subprocess,zipfile,re,os,uuid
from functools import lru_cache
from pathlib import Path
from urllib.parse import urlparse,unquote
ROOT=_project_path(Path(__file__)).resolve().parents[2]
IDS='3146657388 3146657389 3984776322 1419158093 2819552809 3210792817 1863583117 2873508409 71057630 4062069077 954563454 1685137410 3049715579 4284533075 1085743380'.split()
JAVA=_project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin'))
@lru_cache(maxsize=128)
def _digest_unchanged_file(path, file_identity):
    with Path(path).open('rb')as f:result=hashlib.file_digest(f,'sha256').hexdigest()
    stat=Path(path).stat()
    if (stat.st_dev,stat.st_ino,stat.st_size,stat.st_mtime_ns)!=file_identity:
        raise RuntimeError('Input changed while hashing: '+path)
    return result

def digest(path):
    # Keep the first real identity check. Repeated consumers in this invocation
    # reuse its digest only while the same file identity/size/mtime is intact.
    path=_project_path(Path(path)).resolve();stat=path.stat()
    return _digest_unchanged_file(str(path),(stat.st_dev,stat.st_ino,stat.st_size,stat.st_mtime_ns))
def write(path,value):_project_path(Path(path)).write_text(json.dumps(value,indent=2,ensure_ascii=False),encoding='utf8')

def local_logging(client,lines,name='feedback-log4j2.xml'):
    """Keep the launch config and all relative logs inside this isolated client."""
    result=[]
    for line in lines:
        value=line.strip('"')
        if value.startswith(('-Dlog4j.configurationFile=','-Dlog4j2.configurationFile=')):
            raw=value.split('=',1)[1].replace('\\\\','\\')
            if raw.startswith('file:'):
                raw=unquote(urlparse(raw).path)
                if re.match(r'^/[A-Za-z]:',raw):raw=raw[1:]
            source=Path(raw)
            if not source.is_file():raise ValueError('Seed log configuration missing: '+str(source))
            target=client/name;shutil.copy2(source,target)
            result.append('-Dlog4j2.configurationFile='+target.resolve().as_uri())
        else:result.append(line)
    return result

def feedback_sources(arc_integration=False):
    base=ROOT/'src/gameTest/java/com/atlanticpho/destiny2mod/gametest'
    if arc_integration:
        return [base/'ArcIntegrationClientSmoke.java',base/'ArcGrenadeBatchClient.java',base/'ArcMinorPhotonBatch.java',base/'mixin/ArcMinorInputProbe.java',base/'mixin/ArcIntegrationAudioPcmProbe.java',
                base/'mixin/ArcIntegrationStormProbe.java',base/'mixin/ArcNativeSkinProbe.java',base/'ArcNativeRenderObserver.java',base/'ArcNativePixelObserver.java',base/'mixin/ArcNativeParticlePixelProbe.java',base/'ArcNativeStaffClientSegment.java',base/'mixin/ArcNativeStaffMeshProbe.java',base/'mixin/ArcNativeStaffSupportProbe.java',base/'ArcNativeRiftClientSegment.java',base/'mixin/ArcNativeActionSkinProbe.java',base/'ArcNativeStaffMeshScope.java',base/'mixin/ArcNativeObserverCameraProbe.java',base/'ArcStaffEnergyPixelObserver.java',base/'mixin/ArcStaffEnergyProducerProbe.java',base/'ArcNativeStaffTravelClientSegment.java',base/'ArcNativeFlashbangClientSegment.java',base/'ArcStaffSurfacePixelObserver.java',base/'mixin/ArcStaffBaseSourceProbe.java',base/'ArcNativeAudioLayerObserver.java',base/'ArcNativeLightningClientSegment.java',base/'ArcNativePulseClientSegment.java',base/'ArcNativeArcboltClientSegment.java',base/'ArcNativeThunderclapClientSegment.java',base/'ArcNativeThundercrashClientSegment.java',base/'mixin/ArcThunderclapReleaseProbe.java',base/'ArcNativeThundercrashStartObserver.java',base/'ArcNativeReceiptJson.java',base/'ArcNativeFistsStartObserver.java',base/'ArcNativeFistsHandObserver.java',base/'ArcNativeStandaloneReceipt.java',base/'ArcNativeStartCameraWitness.java',base/'ArcNativeFistsCompleteClientSegment.java',base/'ArcNativeFistsCompleteObserver.java',base/'mixin/ArcFistsCompleteProbe.java']
    return [base/'GuardianFeedbackBatchFixture.java',
            base/'GuardianMotionFeedbackFixture.java',
            base/'GuardianProjectileFeedbackFixture.java',
            base/'GuardianThermalHudFeedbackFixture.java',
            base/'feedback/NativeGuardianFeedbackBatchClientHarness.java',
            base/'feedback/GuardianMotionFeedbackSegment.java',
            base/'feedback/NativeSolarSixFxClientObserver.java',
            base/'feedback/NativeGoldenPoseSourceObserver.java',
            base/'feedback/GoldenCameraEyeComparison.java',
            base/'feedback/WarlockGlideFeedback.java',
            base/'feedback/WarlockGlideExitFeedback.java',
            base/'feedback/HunterGamblerChargeFeedback.java',
            base/'feedback/WarlockSmallAbilityFeedback.java',
            base/'feedback/TitanSmallAbilityFeedback.java',
            base/'feedback/TitanBarricadeFeedback.java',
            base/'feedback/NativeWellAuxiliaryFeedback.java',
            base/'feedback/TitanHoSFragmentAudioFeedback.java',
            base/'feedback/TitanMaulMode2Feedback.java',
            base/'feedback/NativeBladeCompletionFeedback.java',
            base/'feedback/NativeSongFxLifecycleFeedback.java',
            base/'feedback/NativeSolarPersistentFeedback.java',
            base/'feedback/NativeWarlockSuperClosureFeedback.java',
            base/'feedback/NativeIcarusDashFeedback.java',
            base/'mixin/FeedbackBladeRootStepProbe.java',
            base/'mixin/FeedbackBladeLifecycleProbe.java',
            base/'feedback/NativeSolarRiftFeedback.java',
            base/'mixin/FeedbackRiftLifecycleProbe.java',
            base/'mixin/FeedbackRiftGameplayProbe.java',
            base/'mixin/FeedbackRiftArmorDamageProbe.java',
            base/'mixin/FeedbackRiftDamageResultProbe.java',
            base/'mixin/FeedbackRiftParticleOriginsProbe.java',
            base/'mixin/FeedbackRiftParticleDrawProbe.java',
            base/'mixin/FeedbackRiftProjectionDrawProbe.java',
            base/'mixin/FeedbackRiftLightDrawProbe.java',
            base/'mixin/FeedbackWellBodyOverlayProbe.java',
            base/'mixin/FeedbackWellBodySurfaceProbe.java',
            base/'mixin/FeedbackWellAuxiliaryPhaseProbe.java',
            base/'mixin/FeedbackWellAuxiliaryLightProbe.java',
            base/'mixin/FeedbackWellAuxiliaryScreenProbe.java',
            base/'mixin/FeedbackWellAuxiliaryFrameProbe.java',
            base/'mixin/FeedbackHammerFragmentAudioOwnerProbe.java',
            base/'feedback/HunterBlinkBodyFeedback.java',
            base/'feedback/NativeSmallSkillAudioFeedback.java',
            base/'mixin/FeedbackHunterBlinkBodyProbe.java',
            base/'mixin/FeedbackSmallSkillAudioOwnerProbe.java',
            base/'mixin/FeedbackSmallSkillAudioPcmProbe.java',
            base/'mixin/FeedbackSmallSkillAudioPacketProbe.java',
            base/'mixin/FeedbackGoldenOriginalPoseProbe.java',
            base/'feedback/NativeDaybreakMotionFeedback.java',
            base/'mixin/FeedbackDaybreakGroundMotionProbe.java',
            base/'mixin/FeedbackDaybreakAirMotionProbe.java',
            base/'mixin/FeedbackDaybreakLandingMotionProbe.java',
            base/'feedback/GoldenActivationAuxiliaryObserver.java',
            base/'feedback/NativeSuperReticleObserver.java',
            base/'feedback/NativeShoulderFeedbackSegment.java',
            base/'mixin/FeedbackGoldenActivationAuxProbe.java',
            base/'mixin/FeedbackSolarSixPacketProbe.java',
            base/'mixin/FeedbackSolarSixGoldenEventProbe.java',
            base/'mixin/FeedbackSolarSixRasterProbe.java',
            base/'feedback/FeedbackDaybreakGeometryProbe.java',
            base/'mixin/FeedbackDaybreakGeometryAssembleProbe.java',
            base/'mixin/FeedbackDaybreakGeometryDrawProbe.java',
            base/'mixin/FeedbackSolarSixMrtProbe.java',
            base/'feedback/FeedbackWarlockAVSharedObserver.java',
            base/'mixin/FeedbackWarlockAVSharedScopeProbe.java',
            base/'mixin/FeedbackWarlockAVSharedRasterProbe.java',
            base/'feedback/GuardianProjectileFeedbackSegment.java',
            base/'feedback/GuardianThermalHudFeedbackSegment.java',
            *[base/'mixin'/('FeedbackMotion'+kind+'Probe.java')
              for kind in ('Player','Mount','Bow','Super','LegacyScale','BodyConsumer','WarlockBodyConsumer','Mesh','Camera')],
            base/'mixin/FeedbackProjectileShotProbe.java',
            base/'mixin/FeedbackProjectilePerfProbe.java',
            base/'mixin/FeedbackThermalGeometryProbe.java',
            base/'mixin/FeedbackThermalMaterialProbe.java',
            base/'mixin/FeedbackThermalLensProbe.java',
            base/'mixin/FeedbackNativeHudProbe.java',
            base/'ArcIntegrationClientSmoke.java',base/'ArcGrenadeBatchClient.java',base/'mixin/ArcIntegrationAudioPcmProbe.java',base/'mixin/ArcIntegrationStormProbe.java',base/'mixin/ArcNativeSkinProbe.java',base/'ArcNativeRenderObserver.java',base/'ArcNativePixelObserver.java',base/'mixin/ArcNativeParticlePixelProbe.java',base/'ArcNativeStaffClientSegment.java',base/'mixin/ArcNativeStaffMeshProbe.java',base/'mixin/ArcNativeStaffSupportProbe.java',base/'ArcNativeRiftClientSegment.java',base/'mixin/ArcNativeActionSkinProbe.java',base/'ArcNativeStaffMeshScope.java',base/'mixin/ArcNativeObserverCameraProbe.java',base/'ArcStaffEnergyPixelObserver.java',base/'mixin/ArcStaffEnergyProducerProbe.java',base/'ArcNativeStaffTravelClientSegment.java',base/'ArcNativeFlashbangClientSegment.java',base/'ArcStaffSurfacePixelObserver.java',base/'mixin/ArcStaffBaseSourceProbe.java',base/'ArcNativeAudioLayerObserver.java',base/'ArcNativeLightningClientSegment.java',base/'ArcNativePulseClientSegment.java',base/'ArcNativeArcboltClientSegment.java',base/'ArcNativeThunderclapClientSegment.java',base/'ArcNativeThundercrashClientSegment.java',base/'mixin/ArcThunderclapReleaseProbe.java',base/'ArcNativeThundercrashStartObserver.java',base/'ArcNativeReceiptJson.java',base/'ArcNativeFistsStartObserver.java',base/'ArcNativeFistsHandObserver.java',base/'ArcNativeStandaloneReceipt.java',base/'ArcNativeStartCameraWitness.java',base/'ArcNativeFistsCompleteClientSegment.java',base/'ArcNativeFistsCompleteObserver.java',base/'mixin/ArcFistsCompleteProbe.java']

def stage_feedback_sources(source,arc_integration=False):
    tests=feedback_sources(arc_integration);subscribers=0
    for java in tests:
        text=java.read_text(encoding='utf8')
        rewritten,count=re.subn(r'modid\s*=\s*"destiny2mod"','modid="feedback_validation"',text)
        subscribers+=count
        (source/java.name).write_text(rewritten,encoding='utf8')
    expected_subscribers=1 if arc_integration else 4
    if subscribers!=expected_subscribers:raise ValueError('Feedback subscriber count differs for the selected addon scope')
    return tests

def check_feedback_package_isolation(jar, sources):
    # NeoForge resolves the addon and production JAR as separate JPMS modules.
    # A test source in a production package compiles, but prevents game startup.
    with zipfile.ZipFile(jar) as candidate:
        production={name.rsplit('/',1)[0].replace('/','.') for name in candidate.namelist()
                    if name.endswith('.class') and '/' in name and not name.startswith('META-INF/')}
    conflicts=[]
    for source in sources:
        text=source.read_text(encoding='utf8')
        match=re.search(r'^\s*package\s+([\w.]+)\s*;',text,re.M)
        if match and match[1] in production:conflicts.append(str(source)+': '+match[1])
        if match and match[1].endswith('.mixin'):
            declaration=re.search(r'^\s*(?:(?:public|abstract|final)\s+)*(?:class|interface)\s+\w+',text,re.M)
            annotation=re.search(r'@Mixin\s*\(',text)
            if declaration and (not annotation or annotation.start()>declaration.start()):
                raise ValueError('Ordinary helper in reserved Mixin package: '+str(source))
    if conflicts:raise ValueError('Feedback addon splits production module packages: '+', '.join(conflicts))

def addon_metadata(mod,arc_integration=False):
    text='modLoader="javafml"\nloaderVersion="[1,)"\nlicense="All Rights Reserved"\n[[mods]]\nmodId="'+mod+'"\nversion="1.0"\ndisplayName="Disposable Integrated Validation"\n'
    if mod=='feedback_validation':
        for resource in feedback_resources(arc_integration):
            if resource.name.endswith('.mixins.json'):text+='[[mixins]]\nconfig="'+feedback_resource_name(resource)+'"\n'
    return text

def feedback_resources(arc_integration=False):
    base=ROOT/'src/gameTest/resources'
    common=[base/'destiny2mod.arc-integration.mixins.json',base/'data/destiny2mod/native_fists_complete_client_census.json']
    if arc_integration:return common
    return [base/('destiny2mod.feedback-'+kind+'-probes.mixins.json')
            for kind in ('motion','projectile','thermal-hud','solar-six')]+common

def feedback_resource_name(resource):
    return Path(resource).relative_to(ROOT/'src/gameTest/resources').as_posix()

def feedback_compile_dependencies():
    animator=_project_path(ROOT/'build/playeranimator-compat/player-animation-lib-forge-2.0.4+1.21.1.jar')
    # The packaged launch resolves these as mods/Jar-in-Jar, hence they need
    # explicit javac-only paths. They must never be added twice at runtime.
    extras=Path.home()/'.gradle/caches/modules-2/files-2.1/io.github.llamalad7/mixinextras-neoforge/0.5.3'
    matches=list(extras.glob('*/*.jar'))
    if len(matches)!=1 or not animator.is_file():raise ValueError('Existing feedback compiler dependencies unavailable')
    return [animator,matches[0]]

def feedback_plan_inputs(jar,plan,expected):
    if plan is None or expected is None or not re.fullmatch('[0-9a-f]{64}',expected):
        raise ValueError('Explicit feedback plan and SHA256 required before allocating a client')
    plan=Path(plan).resolve();store=ArtifactStore();store.safe(plan)
    if digest(plan)!=expected:raise ValueError('Feedback plan fingerprint differs')
    doc=json.loads(plan.read_text(encoding='utf8'))
    if doc.get('schema')!=1 or doc.get('candidate_sha256')!=digest(jar) or len(doc.get('goals',[]))<2:
        raise ValueError('Feedback plan must bind this candidate and multiple complete goals')
    selected=doc.get('selected',{})
    if set(selected)!={'base','motion','thermal','projectile'} or any(not isinstance(v,list) or len(v)!=len(set(v)) for v in selected.values()):
        raise ValueError('Invalid selected feedback case catalog')
    if sum(map(len,selected.values()))!=doc.get('selected_current_cases') or doc['selected_current_cases']<2:
        raise ValueError('Explicit combined feedback case total differs')
    pins={str(plan):expected}
    for row in doc['references']:
        # The actual client loader uses these exact two strings as the owner key.
        # Reject their observed omission before starting the VM, not in preworld.
        if any(not isinstance(row.get(key),str) or not row[key] for key in ('batch','segment')):
            raise ValueError('Prior feedback reference requires batch and segment strings')
        source=store.safe(row['path'])
        if digest(source)!=row['sha256']:raise ValueError('Prior feedback receipt differs: '+str(source))
        prior=json.loads(source.read_text(encoding='utf8'))
        if prior.get('frozen_candidate_sha256',prior.get('candidate_sha256'))!=row['candidate_sha256'] or not prior.get('complete',prior.get('done',False)):
            raise ValueError('Prior feedback candidate/completion differs: '+str(source))
        pins[str(source)]=row['sha256']
    return plan,doc,pins

def check_reticle_probe_abi(jar,classes,source):
    """The observed R39 failure: javac cannot check a Mixin callback's ABI.
    Bind the changed overloaded renderer and boolean primitive to the exact
    candidate before another world/client can be allocated.
    """
    def methods(classpath,name):
        result=subprocess.run([str(JAVA/'javap.exe'),'-p','-s','-classpath',str(classpath),name],
            capture_output=True,text=True,encoding='utf8',errors='replace',check=True)
        return {(name,descriptor.strip()) for name,descriptor in re.findall(
            r'^\s*(?:public|private|protected).*?\s+(\w+)\([^\n]*\);\s*\n\s*descriptor:\s*([^\n]+)',result.stdout,re.M)}
    draw='(Lnet/minecraft/client/gui/GuiGraphics;Lcom/atlanticpho/destiny2mod/client/resource/pojo/display/gun/ReticleProgram;FFLcom/atlanticpho/destiny2mod/client/render/SourceHudReticleRenderer$Submitted;)V'
    line='(Lorg/joml/Matrix4f;FFFFFI)Z'
    radial='(Lorg/joml/Matrix4f;FFFILcom/atlanticpho/destiny2mod/client/resource/pojo/display/gun/ReticleProgram$Primitive;)V'
    actual=methods(jar,'com.atlanticpho.destiny2mod.client.render.SourceHudReticleRenderer')
    if not {('draw',draw),('line',line),('radial',radial)}.issubset(actual):
        raise ValueError('Candidate reticle renderer/probe targets changed')
    callbacks=methods(classes,'com.atlanticpho.destiny2mod.gametest.mixin.FeedbackNativeHudProbe$Reticle')
    if ('lineSubmitted','(Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable;)V') not in callbacks:
        raise ValueError('Boolean reticle primitive requires CallbackInfoReturnable')
    text=(source/'FeedbackNativeHudProbe.java').read_text(encoding='utf8')
    if text.count('method="draw'+draw+'"')!=3 or 'method="line'+line+'"' not in text:
        raise ValueError('Reticle observers must select the actual implementation overload')
    return dict(candidate_targets=3,boolean_callback=True,explicit_draw_overload=True,client_started=False)

def seal_feedback_addon(output,classes,resources,arc,receipt):
    """Atomically publish the small addon after successful compilation."""
    addon=output/'feedback-validation-only.jar'
    pending=output/'feedback-validation-only.jar.pending'
    with zipfile.ZipFile(pending,'x',zipfile.ZIP_DEFLATED) as z:
        z.writestr('META-INF/neoforge.mods.toml',addon_metadata('feedback_validation',arc))
        for resource in resources:z.write(resource,feedback_resource_name(resource))
        for path in classes.rglob('*.class'):
            # javac accepts long Windows output paths. zipfile calls os.stat,
            # which needs the extended absolute path for these same files.
            on_disk = "\\\\?\\" + str(path) if os.name == "nt" else path
            z.write(on_disk,path.relative_to(classes).as_posix())
    os.replace(pending,addon)
    receipt.update(addon=str(addon),addon_sha256=digest(addon));write(output/'receipt.json',receipt)
    return receipt

def preflight_feedback_addon(jar,launch_seed,output,feedback_plan=None,expected_plan_sha256=None):
    """Compile the exact addon without allocating or launching a game client.

    Only source/classes/a small test JAR and receipts enter an existing external
    research reservation. This is not a runtime or mixin application acceptance.
    """
    jar,launch_seed,output=(Path(p).resolve() for p in (jar,launch_seed,output))
    feedback_plan,plan,plan_pins=feedback_plan_inputs(jar,feedback_plan,expected_plan_sha256)
    store=ArtifactStore();store.safe(output)
    if not output.is_relative_to(store.root/'research'):
        raise ValueError('Choose a fresh external research preflight directory')
    if not any(row['state']!='retired'
               and any(Path(p).is_relative_to(store.root/'research') and output.is_relative_to(Path(p))
                       for p in row['paths']) for row in store.records()):
        raise ValueError('Preflight output must be inside an existing research reservation')
    arc=bool(plan.get('arc_integration'))
    sources=feedback_sources(arc);resources=feedback_resources(arc)
    source_reader=ROOT/'tools/destiny_skill_assets/latest/SolarSuperResourceCheck.java' if not arc and plan.get('solar_six_vfx') else None
    location_reader=ROOT/'tools/destiny_skill_assets/latest/GoldenHeldLocationProofCheck.java' if source_reader else None
    tail_bounds_reader=ROOT/'tools/destiny_skill_assets/latest/ParticleTailBoundsCheck.java' if source_reader else None
    golden_muzzle_reader=ROOT/'tools/destiny_skill_assets/latest/GoldenShotMuzzleCheck.java' if source_reader else None
    golden_activation_routes=ROOT/'tools/destiny_skill_assets/latest/GoldenActivationRouteReadinessCheck.java' if source_reader else None
    golden_activation_auxiliary=ROOT/'tools/destiny_skill_assets/latest/GoldenActivationAuxiliaryCheck.java' if source_reader else None
    golden_pose_contract=ROOT/'tools/destiny_skill_assets/latest/GoldenPoseContractCheck.java' if source_reader else None
    birth_reader=ROOT/'tools/destiny_skill_assets/latest/SolarSuperParticleBirthCheck.java' if source_reader else None
    geometry_reader=ROOT/'tools/destiny_skill_assets/latest/SolarSuperParticleGeometryCheck.java' if source_reader else None
    material_reader=ROOT/'tools/destiny_skill_assets/latest/SolarSuperMaterialRouteCheck.java' if source_reader else None
    auxiliary_reader=ROOT/'tools/destiny_skill_assets/latest/SolarSuperAuxiliaryCheck.java' if source_reader else None
    well_bdca_reader=ROOT/'tools/destiny_skill_assets/latest/WellBdcaSourceGraphCheck.java' if source_reader else None
    case_catalog_reader=ROOT/'tools/weapon_pipeline/FeedbackCaseCatalogCheck.java' if source_reader else None
    offline_sources=[source_reader,location_reader,tail_bounds_reader,golden_muzzle_reader,golden_activation_routes,golden_activation_auxiliary,golden_pose_contract,birth_reader,geometry_reader,material_reader,auxiliary_reader,well_bdca_reader,case_catalog_reader] if source_reader else []
    missing=[str(p) for p in [jar,launch_seed/'launch.args',*sources,*resources,*feedback_compile_dependencies(),*offline_sources] if not p.is_file()]
    if missing:raise ValueError('Feedback preflight inputs missing: '+', '.join(missing))
    if output.exists():
        # An archive failure need not discard successful Arc compilation.
        # Only the plan/packager metadata may change; every compiler input,
        # candidate and launch dependency must still match its real receipt.
        receipt=json.loads((output/'receipt.json').read_text(encoding='utf8'))
        metadata={str(Path(__file__).resolve()),str(feedback_plan)}
        compiler_inputs={str(path) for path in (jar,launch_seed/'launch.args',*sources,*resources)}
        if (not arc or receipt.get('arc_integration') is not True
                or receipt.get('exit_code')!=0 or receipt.get('source_drift')
                or receipt.get('candidate_sha256')!=digest(jar)
                or receipt.get('selected_current_cases')!=plan['selected_current_cases']
                or set(receipt['source_pins'])-metadata!=compiler_inputs
                or any(digest(path)!=expected for path,expected in receipt['source_pins'].items() if path not in metadata)):
            raise ValueError('Existing preflight compilation cannot be reused with changed compiler inputs')
        receipt['archive_resume_previous_metadata']={path:receipt['source_pins'].get(path) for path in metadata}
        receipt['source_pins'].update({path:digest(path) for path in metadata})
        receipt.update(feedback_plan=str(feedback_plan),feedback_plan_sha256=expected_plan_sha256,
                       archive_resumed_from_successful_compilation=True)
        return seal_feedback_addon(output,output/'classes',resources,arc,receipt)
    check_feedback_package_isolation(jar,sources)
    pins={str(p):digest(p) for p in [jar,Path(__file__).resolve(),launch_seed/'launch.args',*sources,*resources]}
    for offline_source in offline_sources:pins[str(offline_source)]=digest(offline_source)
    pins.update(plan_pins)
    store.depend_on([jar,launch_seed,*plan_pins]);output.mkdir();source=output/'source';source.mkdir();classes=output/'classes';classes.mkdir()
    stage_feedback_sources(source,arc)
    (source/'ValidationAddon.java').write_text('package com.atlanticpho.destiny2mod.validation;\n@net.neoforged.fml.common.Mod("feedback_validation") public final class ValidationAddon { public ValidationAddon(){} }\n',encoding='utf8')
    lines=(launch_seed/'launch.args').read_text(encoding='utf8').splitlines();cp=lines[lines.index('"-cp"')+1].strip('"').replace('\\\\','\\')
    if any(str(ROOT/p).lower() in cp.lower() for p in ('build/classes/java/main','build/resources/main')):
        raise ValueError('Seed compile classpath exposes mutable production outputs')
    annotations=sorted((Path.home()/'.gradle/caches/modules-2/files-2.1/org.jetbrains/annotations').glob('*/*/*.jar'))[-1]
    compile_cp=str(jar)+';'+cp+';'+str(annotations)+';'+';'.join(str(p) for p in feedback_compile_dependencies())
    args=['-proc:none','--release','21','-encoding','UTF-8','-sourcepath',str(source),'-classpath',compile_cp,'-d',str(classes),*[str(source/p.name) for p in sources],str(source/'ValidationAddon.java')]
    argfile=output/'compile.args';argfile.write_text('\n'.join('"'+a.replace('\\','\\\\')+'"' for a in args),encoding='utf8')
    result=subprocess.run([str(JAVA/'javac.exe'),'-J-Duser.language=en','@'+str(argfile)],capture_output=True,text=True,encoding='utf8',errors='replace')
    (output/'compile.log').write_text(result.stdout+result.stderr,encoding='utf8')
    drift=[p for p,h in pins.items() if digest(p)!=h]
    receipt=dict(candidate=str(jar),candidate_sha256=pins[str(jar)],source_pins=pins,source_drift=drift,
                 feedback_plan=str(feedback_plan),feedback_plan_sha256=expected_plan_sha256,selected_current_cases=plan['selected_current_cases'],
                  arc_integration=arc,arc_lifecycle=plan.get('arc_lifecycle') is True,
                  exit_code=result.returncode,client_allocated=False,client_started=False,mixins_runtime_applied=False)
    write(output/'receipt.json',receipt)
    if result.returncode or drift:raise RuntimeError('Feedback compile/source freeze failed: '+str(output/'compile.log'))
    receipt['reticle_probe_abi']=(dict(skipped=True,reason='Arc addon contains no reticle observer')
                                 if arc else check_reticle_probe_abi(jar,classes,source))
    write(output/'receipt.json',receipt)
    if source_reader:
        # Validate real Work33/Work23 readers before spending a client startup.
        # Keep this flat-classpath helper out of the NeoForge addon module.
        check_classes=output/'source-reader-classes';check_classes.mkdir()
        check_compile=subprocess.run([str(JAVA/'javac.exe'),'-proc:none','--release','21','-encoding','UTF-8',
            '-sourcepath',str(output/'no-extra-sources'),'-classpath',str(classes)+';'+compile_cp,'-d',str(check_classes),*[str(p) for p in offline_sources]],
            capture_output=True,text=True,encoding='utf8',errors='replace')
        (output/'source-reader-compile.log').write_text(check_compile.stdout+check_compile.stderr,encoding='utf8')
        if check_compile.returncode:
            receipt.update(exit_code=check_compile.returncode,source_reader_passed=False);write(output/'receipt.json',receipt)
            raise RuntimeError('Source reader compile failed: '+str(output/'source-reader-compile.log'))
        registry=subprocess.run([str(JAVA/'java.exe'),'-Xmx512M','-classpath',str(check_classes)+';'+str(classes)+';'+compile_cp,
            'FeedbackCaseCatalogCheck',str(feedback_plan)],capture_output=True,text=True,encoding='utf8',errors='replace')
        (output/'case-catalog.log').write_text(registry.stdout+registry.stderr,encoding='utf8')
        receipt['actual_case_catalog_passed']=registry.returncode==0
        if registry.returncode:
            receipt.update(exit_code=registry.returncode);write(output/'receipt.json',receipt)
            raise RuntimeError('Actual feedback case registry differs: '+str(output/'case-catalog.log'))
        connected=subprocess.run([str(JAVA/'java.exe'),'-classpath',str(check_classes)+';'+compile_cp,
            'com.atlanticpho.destiny2mod.client.animation.GoldenPoseContractCheck'],capture_output=True,text=True,encoding='utf8',errors='replace')
        (output/'source-golden-pose-contract.log').write_text(connected.stdout+connected.stderr,encoding='utf8')
        receipt['source_golden_pose_contract_passed']=connected.returncode==0
        if connected.returncode:
            receipt.update(exit_code=connected.returncode);write(output/'receipt.json',receipt)
            raise RuntimeError('Connected Golden pose lost source/geometry ownership: '+str(output/'source-golden-pose-contract.log'))
        native=output/'source-reader-native';native.mkdir()
        with zipfile.ZipFile(jar) as candidate:
            for name in ('destiny2_solar_math.dll','destiny2_solar_math.sha256'):
                (native/name).write_bytes(candidate.read('assets/destiny2mod/native_skills/solar_math/windows-x86_64/'+name))
        checked=subprocess.run([str(JAVA/'java.exe'),'-Xmx2G','-classpath',str(check_classes)+';'+compile_cp,
            'com.atlanticpho.destiny2mod.client.render.SolarSuperResourceCheck',str(jar),str(native/'destiny2_solar_math.dll')],
            capture_output=True,text=True,encoding='utf8',errors='replace')
        (output/'source-reader.log').write_text(checked.stdout+checked.stderr,encoding='utf8')
        receipt.update(source_reader_passed=checked.returncode==0,source_reader_exit_code=checked.returncode,
            source_reader_no_GL=True,source_reader_no_client=True)
        birth_inventory=re.search(r'^SOLAR_SUPER_BIRTH_INVENTORY particles=(\d+) actual_cpu_birth_samples=(\d+) GPU_emitter_only=(\d+) source_gated_not_passed=(\d+) failures=(\d+)\b',checked.stdout,re.M)
        receipt['source_cpu_birth_samples_passed']=checked.returncode==0 and birth_inventory is not None and int(birth_inventory[5])==0
        if birth_inventory:
            receipt['source_cpu_birth_inventory']=dict(zip(('particles','actual_cpu_birth_samples','GPU_emitter_only','source_gated_not_passed','failures'),map(int,birth_inventory.groups())))
            receipt['source_cpu_birth_all_95_executed']=False
            receipt['source_gpu_birth_executed']=False
            receipt['source_gpu_location_metadata_checked']=int(birth_inventory[3])
        geometry_inventory=re.search(r'^SOLAR_SUPER_GEOMETRY_INVENTORY particles=(\d+) segment_abi=(\d+) endpoint_abi=(\d+) model_references=(\d+) GPU_prepare_not_executed=(\d+) failures=(\d+)\b',checked.stdout,re.M)
        receipt['source_geometry_declarations_passed']=checked.returncode==0 and geometry_inventory is not None and int(geometry_inventory[6])==0
        if geometry_inventory:
            receipt['source_geometry_inventory']=dict(zip(('particles','segment_abi','endpoint_abi','model_references','GPU_prepare_not_executed','failures'),map(int,geometry_inventory.groups())))
            receipt['source_geometry_GL_executed']=False
        geometry_pack=re.search(r'^SOURCE_CPU_GEOMETRY_PACK_INVENTORY actual_cpu_geometry_pack_samples=(\d+) failures=(\d+)\b',checked.stdout,re.M)
        receipt['source_cpu_geometry_pack_passed']=checked.returncode==0 and geometry_pack is not None and int(geometry_pack[2])==0
        if geometry_pack:
            receipt['source_cpu_geometry_pack_samples']=int(geometry_pack[1])
            receipt['source_gpu_geometry_pack_executed']=False
        material_routes=re.search(r'^SOLAR_SUPER_MATERIAL_ROUTE_INVENTORY calls=(\d+) posed=(\d+) held_or_fan=(\d+) failures=(\d+)\b',checked.stdout,re.M)
        receipt['source_material_routes_passed']=checked.returncode==0 and material_routes is not None and int(material_routes[4])==0
        if material_routes:
            receipt['source_material_route_inventory']=dict(zip(('calls','posed','held_or_fan','failures'),map(int,material_routes.groups())))
        auxiliary=re.search(r'^SOLAR_SUPER_AUXILIARY_INVENTORY screens=(\d+) lights=(\d+) flares=(\d+) lifecycle_cycles=(\d+) actual_flare_frame_samples=(\d+) source_parameter_loads=(\d+) failures=(\d+) source_gated_not_restored=(\d+)\b',checked.stdout,re.M)
        receipt['source_auxiliary_lifecycle_passed']=checked.returncode==0 and auxiliary is not None and int(auxiliary[7])==0
        if auxiliary:
            receipt['source_auxiliary_inventory']=dict(zip(('screens','lights','flares','lifecycle_cycles','actual_flare_frame_samples','source_parameter_loads','failures','source_gated_not_restored'),map(int,auxiliary.groups())))
        well_bdca=re.search(r'^WELL_BDCA_GRAPH_CHECK declarations=(\d+) actual_CPU_birth_pack=(\d+) GPU_emitter_location_only=(\d+) known_named_port_gated=(\d+) model_references=(\d+) referenced_shader_stages=(\d+) failures=(\d+)\b',checked.stdout,re.M)
        receipt['well_bdca_source_reader_passed']=checked.returncode==0 and well_bdca is not None and int(well_bdca[7])==0 and 'WELL_BDCA_TIMELINE_PASS' in checked.stdout
        if well_bdca:
            receipt['well_bdca_source_inventory']=dict(zip(('declarations','actual_CPU_birth_pack','GPU_emitter_location_only','known_named_port_gated','model_references','referenced_shader_stages','failures'),map(int,well_bdca.groups())))
        if checked.returncode:
            receipt['exit_code']=checked.returncode;write(output/'receipt.json',receipt)
            raise RuntimeError('Source reader preflight failed: '+str(output/'source-reader.log'))
        if not receipt['source_cpu_birth_samples_passed']:
            receipt.update(exit_code=1,source_reader_passed=False);write(output/'receipt.json',receipt)
            raise RuntimeError('Source CPU birth sample inventory missing or failed: '+str(output/'source-reader.log'))
        if not receipt['source_geometry_declarations_passed']:
            receipt.update(exit_code=1,source_reader_passed=False);write(output/'receipt.json',receipt)
            raise RuntimeError('Source geometry declaration inventory missing or failed: '+str(output/'source-reader.log'))
        if not receipt['source_cpu_geometry_pack_passed']:
            receipt.update(exit_code=1,source_reader_passed=False);write(output/'receipt.json',receipt)
            raise RuntimeError('Source CPU geometry pack inventory missing or failed: '+str(output/'source-reader.log'))
        if not receipt['source_material_routes_passed']:
            receipt.update(exit_code=1,source_reader_passed=False);write(output/'receipt.json',receipt)
            raise RuntimeError('Source body/held material route inventory missing or failed: '+str(output/'source-reader.log'))
        if not receipt['source_auxiliary_lifecycle_passed']:
            receipt.update(exit_code=1,source_reader_passed=False);write(output/'receipt.json',receipt)
            raise RuntimeError('Source auxiliary lifecycle inventory missing or failed: '+str(output/'source-reader.log'))
        if not receipt['well_bdca_source_reader_passed']:
            receipt.update(exit_code=1,source_reader_passed=False);write(output/'receipt.json',receipt)
            raise RuntimeError('Well BDCA source birth/pack/timeline inventory missing or failed: '+str(output/'source-reader.log'))
        locations=subprocess.run([str(JAVA/'java.exe'),'-Xmx2G','-classpath',str(check_classes)+';'+compile_cp,
            'com.atlanticpho.destiny2mod.client.render.GoldenHeldLocationProofCheck',str(jar)],
            capture_output=True,text=True,encoding='utf8',errors='replace')
        (output/'source-location-proof.log').write_text(locations.stdout+locations.stderr,encoding='utf8')
        receipt.update(source_location_proof_passed=locations.returncode==0,source_location_proof_exit_code=locations.returncode,
            source_location_proof_no_GL=True,source_location_proof_no_client=True)
        if locations.returncode:
            receipt.update(exit_code=locations.returncode,source_reader_passed=False);write(output/'receipt.json',receipt)
            raise RuntimeError('Source location address proof failed: '+str(output/'source-location-proof.log'))
        tail_bounds=subprocess.run([str(JAVA/'java.exe'),'-classpath',str(check_classes)+';'+compile_cp,
            'com.atlanticpho.destiny2mod.client.render.ParticleTailBoundsCheck'],
            capture_output=True,text=True,encoding='utf8',errors='replace')
        (output/'source-tail-bounds.log').write_text(tail_bounds.stdout+tail_bounds.stderr,encoding='utf8')
        receipt.update(source_tail_bounds_passed=tail_bounds.returncode==0,source_tail_bounds_exit_code=tail_bounds.returncode,
            source_tail_bounds_no_GL=True,source_tail_bounds_no_client=True)
        if tail_bounds.returncode:
            receipt.update(exit_code=tail_bounds.returncode,source_reader_passed=False);write(output/'receipt.json',receipt)
            raise RuntimeError('Source tail bounds preflight failed: '+str(output/'source-tail-bounds.log'))
        activation_routes=subprocess.run([str(JAVA/'java.exe'),'-classpath',str(check_classes)+';'+compile_cp,
            'com.atlanticpho.destiny2mod.client.render.GoldenActivationRouteReadinessCheck',str(jar),str(native/'destiny2_solar_math.dll')],
            capture_output=True,text=True,encoding='utf8',errors='replace')
        (output/'source-golden-activation-routes.log').write_text(activation_routes.stdout+activation_routes.stderr,encoding='utf8')
        receipt.update(source_golden_activation_routes_passed=activation_routes.returncode==0,
            source_golden_activation_routes_exit_code=activation_routes.returncode,
            source_golden_activation_routes_no_GL=True,source_golden_activation_routes_no_client=True)
        if activation_routes.returncode:
            receipt.update(exit_code=activation_routes.returncode,source_reader_passed=False);write(output/'receipt.json',receipt)
            raise RuntimeError('Golden startup missing-socket regression failed: '+str(output/'source-golden-activation-routes.log'))
        muzzle=subprocess.run([str(JAVA/'java.exe'),'-classpath',str(check_classes)+';'+compile_cp,
            'com.atlanticpho.destiny2mod.client.render.GoldenShotMuzzleCheck'],
            capture_output=True,text=True,encoding='utf8',errors='replace')
        (output/'source-golden-muzzle.log').write_text(muzzle.stdout+muzzle.stderr,encoding='utf8')
        receipt.update(source_golden_muzzle_passed=muzzle.returncode==0,source_golden_muzzle_exit_code=muzzle.returncode,
            source_golden_muzzle_no_GL=True,source_golden_muzzle_no_client=True)
        if muzzle.returncode:
            receipt.update(exit_code=muzzle.returncode,source_reader_passed=False);write(output/'receipt.json',receipt)
            raise RuntimeError('Source Golden muzzle preflight failed: '+str(output/'source-golden-muzzle.log'))
    receipt=seal_feedback_addon(output,classes,resources,arc,receipt)
    print(json.dumps(dict(compiled=True,source_files=len(sources),addon_sha256=receipt['addon_sha256'],client_started=False)),flush=True)
    return receipt

def package(frozen,template,output):
    frozen,template,output=(_project_path(Path(p)).resolve() for p in (frozen,template,output))
    if output.exists():raise ValueError('Preserve prior release; choose a fresh output')
    if not (frozen/'manifest.json').is_file()or not template.is_file():raise ValueError('Frozen manifest or template JAR missing; provide current inputs before allocating a release')
    store=ArtifactStore();store.depend_on([frozen,template])
    token=store.reserve('releases',[output,output.with_suffix('.receipt.json')])
    manifest=json.loads((frozen/'manifest.json').read_text());entries={}
    for row in manifest['files']:
        for prefix in ('classes/java/main/','resources/main/'):
            if row['path'].startswith(prefix):
                path=frozen/row['path'];name=row['path'][len(prefix):]
                if digest(path)!=row['sha256']:raise ValueError('Frozen source drift: '+str(path))
                if name in entries:raise ValueError('Duplicate release path '+name)
                entries[name]=(path,row['sha256']);break
    output.parent.mkdir(parents=True,exist_ok=True);extra={}
    with zipfile.ZipFile(template)as source,zipfile.ZipFile(output,'x',zipfile.ZIP_DEFLATED,compresslevel=1)as z:
        for name in source.namelist():
            if name.endswith('/'):continue
            if name=='META-INF/MANIFEST.MF'or name.startswith(('META-INF/jarjar/','META-INF/licenses/')):
                if name in entries:continue
                value=source.read(name);z.writestr(name,value);extra[name]=hashlib.sha256(value).hexdigest()
        for name,(path,_)in sorted(entries.items()):z.write(path,name)
    with zipfile.ZipFile(output)as z:
        expected={**{n:h for n,(_,h)in entries.items()},**extra}
        if set(z.namelist())!=set(expected):raise ValueError('Packaged file set differs')
        for name,h in expected.items():
            with z.open(name)as f:
                if hashlib.file_digest(f,'sha256').hexdigest()!=h:raise ValueError('Packaged byte mismatch '+name)
        if any('/gametest/'in n for n in z.namelist()):raise ValueError('Development test class leaked into release')
    receipt=dict(frozen=str(frozen.resolve()),frozen_manifest_sha256=digest(frozen/'manifest.json'),jar=str(output.resolve()),jar_sha256=digest(output),main_entries=len(entries),bundled_metadata=extra,template_sha256=digest(template),exact_frozen_main_bytes=True,client_acceptance='pending packaged client run')
    write(output.with_suffix('.receipt.json'),receipt);print(json.dumps(receipt),flush=True)
    store.complete(token,disposable=True)

def client(frozen,jar,name,weapons=None,extra_air=False,shader_template=None,heap_gb=None,first_person=False,inspect_only=False,scale=False,native_body=False,client_seed=None,feedback_batch=False,preflight_attempt=0,feedback_plan=None,expected_plan_sha256=None):
    weapons=weapons or IDS
    if not weapons or any(w not in IDS for w in weapons):raise ValueError('Unknown validation weapon')
    frozen,jar=_project_path(Path(frozen)).resolve(),_project_path(Path(jar)).resolve();client=_project_path(ROOT/'build'/('renegades-client-'+name))
    plan_pins={};plan=None
    if feedback_batch:feedback_plan,plan,plan_pins=feedback_plan_inputs(jar,feedback_plan,expected_plan_sha256)
    if feedback_batch and plan.get('status')!='frozen_ready_to_launch':
        raise ValueError('Feedback plan is still a draft; finish the complete fixes before allocating a client')
    resume=client.exists()
    if resume and not preflight_attempt:raise ValueError('Preserve earlier client attempt')
    if preflight_attempt not in range(4) or preflight_attempt and not resume:raise ValueError('At most three explicit compiler-only repairs of an existing client')
    if resume and (not feedback_batch or (client/'launch.args').exists() or (client/'guardian-feedback-batch/receipt.json').exists()):
        raise ValueError('Only an unlaunched feedback compiler preflight may resume')
    baseline=_project_path(Path(client_seed)).resolve() if client_seed else _project_path(ROOT/'build/renegades-client-feedback-iris-r9-20261019')
    if shader_template is None:raise ValueError('Choose the single shader client template explicitly')
    shader_template=_project_path(Path(shader_template)).resolve()
    iris=shader_template/'config/iris.properties'
    required=[frozen/'launch.args',jar,baseline/'options.txt',iris,shader_template/'shaderpacks',JAVA/'javac.exe',_project_path(ROOT/'build/playeranimator-compat/player-animation-lib-forge-2.0.4+1.21.1.jar')]
    if feedback_batch:required.extend([*feedback_sources(),*feedback_resources()])
    if feedback_batch:required.extend(feedback_compile_dependencies())
    missing=[str(p)for p in required if not p.exists()]
    if missing:raise ValueError('Required input missing; historical inputs were explicitly deleted. Supply current inputs before allocating a client: '+', '.join(missing))
    if 'enableShaders=true'not in iris.read_text():raise ValueError('Chosen shader template is not enabled')
    store=ArtifactStore();store.depend_on([frozen,jar,baseline,shader_template,*plan_pins])
    if resume:
        pending=json.loads((client/'client-preflight-receipt.json').read_text(encoding='utf8'))
        if pending['candidate_sha256']!=digest(jar) or pending['frozen']!=str(frozen) or pending['shader_template']!=str(shader_template):
            raise ValueError('Preflight inputs differ; do not repurpose an existing client')
        token=pending['artifact_token'];owned=next(r for r in store.records() if r['token']==token)
        if owned['state']!='active' or owned['paths']!=[str(client)]:raise ValueError('Preflight client reservation differs')
    else:
        token=store.reserve('frozen-client',[client]);client.mkdir()
    for folder in (() if resume else ('config','defaultconfigs','mods','saves/heat-preview')):
        if(baseline/folder).exists():
            if folder=='mods':
                for mod in (baseline/folder).glob('*.jar'):
                    if mod.name not in ('destiny2mod-1.0.0.jar','renegades-validation-only.jar'):store.shared_copy(mod,client/folder/mod.name)
            else:shutil.copytree(baseline/folder,client/folder)
    if not resume:shutil.copy2(baseline/'options.txt',client/'options.txt')
    (client/'mods').mkdir(exist_ok=True)
    if shader_template is None:raise ValueError('Choose the single shader client template explicitly; do not silently launch a second vanilla pass')
    shader_template=_project_path(Path(shader_template)).resolve()
    iris=shader_template/'config/iris.properties'
    if not iris.is_file() or 'enableShaders=true' not in iris.read_text():raise ValueError('Chosen shader template is not enabled')
    for mod in (() if resume else (shader_template/'mods').glob('*.jar')):
        if mod.name not in ('destiny2mod-1.0.0.jar','renegades-validation-only.jar'):store.shared_copy(mod,client/'mods'/mod.name)
    if not resume:
        store.snapshot_tree(shader_template/'shaderpacks',client/'shaderpacks')
        shutil.copy2(iris,client/'config/iris.properties')
    # Body/held verification must use the user's already-established runtime.
    # A compile classpath does not register this optional mod with ModList.
    player_animator=_project_path(ROOT/'build/playeranimator-compat/player-animation-lib-forge-2.0.4+1.21.1.jar')
    if not player_animator.is_file():raise ValueError('Existing PlayerAnimator validation runtime is missing')
    if not resume:
        store.shared_copy(player_animator,client/'mods'/player_animator.name)
        store.shared_copy(jar,client/'mods'/jar.name)
    suffix='' if not preflight_attempt else '-preflight-'+str(preflight_attempt)
    source=client/('validation-source'+suffix);classes=client/('validation-classes'+suffix);source.mkdir();classes.mkdir()
    write(client/'client-preflight-receipt.json',dict(candidate_sha256=digest(jar),frozen=str(frozen),shader_template=str(shader_template),artifact_token=token,preflight_attempt=preflight_attempt,launched=False))
    validation_mod='feedback_validation' if feedback_batch else 'renegades_validation'
    if feedback_batch:
        tests=stage_feedback_sources(source)
    else:
        java=_project_path(ROOT/'src/gameTest/java/com/atlanticpho/destiny2mod/gametest/RenegadesClientValidation.java')
        test=java.read_text(encoding='utf8').replace('@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)','@EventBusSubscriber(modid="renegades_validation",value=Dist.CLIENT)')
        if test==java.read_text(encoding='utf8'):raise ValueError('Validation subscriber declaration changed')
        (source/java.name).write_text(test,encoding='utf8')
        helper=java.with_name('RenegadesHeldContinuityProbe.java')
        shutil.copy2(helper,source/helper.name)
        fp_helper=java.with_name('RenegadesFirstPersonProbe.java')
        shutil.copy2(fp_helper,source/fp_helper.name)
        tests=[java,helper,fp_helper]
    (source/'ValidationAddon.java').write_text('package com.atlanticpho.destiny2mod.validation;\n@net.neoforged.fml.common.Mod("'+validation_mod+'") public final class ValidationAddon { public ValidationAddon(){} }\n',encoding='utf8')
    lines=(frozen/'launch.args').read_text().splitlines();index=lines.index('"-cp"')+1
    cp=lines[index].strip('"').replace('\\\\','\\')
    annotations=sorted((Path.home()/'.gradle/caches/modules-2/files-2.1/org.jetbrains/annotations').glob('*/*/*.jar'))[-1]
    # Compile observers against the exact candidate they will exercise.
    compile_cp=str(jar)+';'+cp+';'+str(annotations)
    if feedback_batch:compile_cp+=';'+';'.join(str(p) for p in feedback_compile_dependencies())
    args=['-proc:none','--release','21','-encoding','UTF-8','-sourcepath',str(source),'-classpath',compile_cp,'-d',str(classes),*[str(source/p.name) for p in tests],str(source/'ValidationAddon.java')]
    argfile=client/('compile-addon'+suffix+'.args');argfile.write_text('\n'.join('"'+a.replace('\\','\\\\')+'"'for a in args),encoding='utf8')
    result=subprocess.run([str(JAVA/'javac.exe'),'-J-Duser.language=en','@'+str(argfile)],capture_output=True,text=True,encoding='utf8',errors='replace')
    (client/('compile-addon'+suffix+'.log')).write_text(result.stdout+result.stderr,encoding='utf8')
    if result.returncode:raise RuntimeError(result.stdout+result.stderr)
    addon_name='feedback-validation-only.jar' if feedback_batch else 'renegades-validation-only.jar'
    with zipfile.ZipFile(client/'mods'/addon_name,'x',zipfile.ZIP_DEFLATED)as z:
        z.writestr('META-INF/neoforge.mods.toml',addon_metadata(validation_mod))
        if feedback_batch:
            for resource in feedback_resources():z.write(resource,feedback_resource_name(resource))
        for path in classes.rglob('*.class'):z.write(path,path.relative_to(classes).as_posix())
    main_paths={str(frozen/'classes/java/main'),str(frozen/'resources/main')}
    bundled=('commons-math3-3.6.1.jar','bendy-lib-forge-5.1.jar')
    cp=';'.join(p for p in cp.split(';')if p not in main_paths and not p.endswith(bundled) and 'player-animation-lib-forge-' not in p)
    if str(frozen)in cp:raise ValueError('Frozen main output remains on production launch classpath')
    lines[index]='"'+cp.replace('\\','\\\\')+'"'
    # Development launch lists these jars independently; the production mod
    # supplies its declared Jar-in-Jar copies. Avoid two JPMS modules with the
    # same name while preserving all ordinary runtime dependencies.
    for i,line in enumerate(lines):
        if line.startswith('-DlegacyClassPath.file='):
            old=_project_path(Path(line.split('=',1)[1].replace('\\\\','\\')))
            entries=[p for p in old.read_text().splitlines()if not p.endswith(bundled) and 'player-animation-lib-forge-' not in p]
            local=client/'packaged-legacy-classpath.txt';local.write_text('\n'.join(entries)+'\n')
            lines[i]='-DlegacyClassPath.file='+str(local).replace('\\','\\\\')
    lines=[l for l in lines if not l.startswith('"-Dfml.modFolders=')and l!='-Dneoforge.enableGameTest=true']
    lines=[('-Ddestiny2mod.renegadesWeapons='+','.join(weapons))if l.startswith('-Ddestiny2mod.renegadesWeapons=')else l for l in lines]
    lines.insert(0,'-Ddestiny2mod.requirePackagedValidation=true')
    lines=[line for line in lines if not line.strip('"').startswith(('-Xmx','-Xms'))]
    lines.insert(0,'-Ddestiny2mod.renegadesThermalIrisValidation=true')
    if heap_gb is not None:
        lines.insert(0,f'-Xmx{heap_gb}G')
    # JDK PipeImpl creates AF_UNIX sockets even for the Windows selector.
    # Keep this disposable client's socket namespace out of shared Windows Temp.
    socket_temp=client/'java-sockets';socket_temp.mkdir()
    lines=[line for line in lines if not line.strip('"').startswith('-Djdk.net.unixdomain.tmpdir=')]
    lines.insert(0,'-Djdk.net.unixdomain.tmpdir='+socket_temp.as_posix())
    for flag,value in [('--width','1920'),('--height','1080')]:
        matches=[i for i,line in enumerate(lines) if line.strip('"')==flag]
        if matches:lines[matches[0]+1]=value
        else:lines.extend([flag,value])
    options=client/'options.txt';text=options.read_text()
    for key,value in [('overrideWidth','1920'),('overrideHeight','1080'),('fullscreen','false')]:
        text=re.sub(r'^'+key+r':.*$',key+':'+value,text,flags=re.M) if re.search(r'^'+key+':',text,re.M) else text+'\n'+key+':'+value+'\n'
    options.write_text(text)
    if extra_air:lines.insert(0,'-Ddestiny2mod.renegadesExtraAir=true')
    for name,enabled in [('FirstPersonValidation',first_person),('InspectOnly',inspect_only),('ScaleValidation',scale),('NativeBodyValidation',native_body)]:
        if enabled:lines.insert(0,'-Ddestiny2mod.renegades'+name+'=true')
    if feedback_batch:
        # One sequential controller owns all cases. Seed clients may contain
        # old specialized flags; none may survive into this integrated batch.
        lines=[l for l in lines if not l.strip('"').startswith('-Ddestiny2mod.')]
        local_plan=client/'feedback-plan.json';store.shared_copy(feedback_plan,local_plan)
        lines[:0]=['-Ddestiny2mod.guardianFeedbackBatch=true',
                   '-Ddestiny2mod.guardianFeedbackCandidate='+digest(jar),
                   '-Ddestiny2mod.guardianFeedbackPlan='+local_plan.as_posix(),
                   '-Ddestiny2mod.guardianFeedbackPlanSha256='+expected_plan_sha256]
    lines=local_logging(client,lines)
    (client/'launch.args').write_text('\n'.join(lines)+'\n',encoding='utf8')
    write(client/'packaged-launch-receipt.json',dict(jar=str(jar),sha256=digest(jar),installed_copy_sha256=digest(client/'mods'/jar.name),frozen_main_on_classpath=False,validation_addon_only=True,weapons=[] if feedback_batch else weapons,extra_air=extra_air,test_sources={str(p):digest(p) for p in tests},test_resources={str(p):digest(p) for p in feedback_resources()} if feedback_batch else {},feedback_batch=feedback_batch,feedback_plan=str(feedback_plan) if feedback_batch else None,feedback_plan_sha256=expected_plan_sha256,selected_current_cases=plan['selected_current_cases'] if feedback_batch else None,shader_template=str(shader_template),heap_gb=heap_gb,resolution=[1920,1080],single_shader_environment=True,artifact_token=token))
    print(json.dumps(dict(client=str(client),jar_sha256=digest(jar))),flush=True)
    store.complete(token,disposable=True)

def check_arc_segment_transition(*,expected_current,candidate_sha256,installed_sha256,packaged_receipt,
                                 previous_receipt,previous_receipt_sha256,previous_plan,previous_plan_sha256,
                                 new_plan,new_plan_sha256,addon_preflight):
    """Pure gate for one explicit, disjoint Solar-to-Arc segment on the same JAR."""
    if any(value!=expected_current for value in (candidate_sha256,installed_sha256,
            packaged_receipt.get('sha256'),previous_receipt.get('frozen_candidate_sha256'),
            previous_plan.get('candidate_sha256'),new_plan.get('candidate_sha256'))):
        raise ValueError('Arc segment continuation requires the exact same candidate throughout')
    if (previous_receipt.get('complete') is not True or previous_receipt.get('all_logic_passed') is not True
            or previous_receipt.get('visual_acceptance') is not False):
        raise ValueError('Arc segment requires a completed logic-pass receipt with explicit visual non-acceptance')
    if (previous_plan_sha256!=packaged_receipt.get('feedback_plan_sha256')
            or previous_plan_sha256!=previous_receipt.get('frozen_plan_sha256')
            or new_plan_sha256==previous_plan_sha256):
        raise ValueError('Arc segment requires the previous plan bound by both package and original receipt, and a different new plan')
    if (previous_plan.get('arc_integration',False) is not False or previous_plan.get('solar_six_vfx') is not True
            or new_plan.get('arc_integration') is not True):
        raise ValueError('Only an explicit Solar-to-Arc segment transition is allowed')
    previous_segment=new_plan.get('previous_segment',{})
    if (not isinstance(previous_segment,dict) or previous_segment.get('plan_sha256')!=previous_plan_sha256
            or previous_segment.get('receipt_sha256')!=previous_receipt_sha256):
        raise ValueError('Arc segment must pin the exact previous plan and original receipt bytes')
    def selected_cases(document):
        selected=document.get('selected',{})
        if (not isinstance(selected,dict) or set(selected)!={'base','motion','thermal','projectile'}
                or any(not isinstance(v,list) or any(not isinstance(case,str) for case in v) for v in selected.values())):
            raise ValueError('Arc segment requires the four explicit selected case lists')
        return {case for cases in selected.values() for case in cases}
    old_cases,new_cases=selected_cases(previous_plan),selected_cases(new_plan)
    if old_cases & new_cases:raise ValueError('Arc segment must not repeat any selected previous case')
    if addon_preflight is None:raise ValueError('Arc segment requires a fresh Arc addon compile preflight')
    return dict(kind='solar_to_arc',same_candidate_sha256=expected_current,
        previous_segment=dict(plan_sha256=previous_plan_sha256,receipt_sha256=previous_receipt_sha256),
        new_plan_sha256=new_plan_sha256,previous_case_count=len(old_cases),new_case_count=len(new_cases))


def check_arc_lifecycle_segment_transition(*,expected_current,candidate_sha256,installed_sha256,packaged_receipt,
                                          previous_receipt,previous_receipt_sha256,previous_plan,previous_plan_sha256,
                                          previous_launch_plan_sha256,new_plan,new_plan_sha256,addon_preflight):
    """Pure gate from the five original Arc cases to four new lifecycle cases."""
    if any(value!=expected_current for value in (candidate_sha256,installed_sha256,
            packaged_receipt.get('sha256'),previous_receipt.get('frozen_candidate_sha256'),
            previous_plan.get('candidate_sha256'),new_plan.get('candidate_sha256'))):
        raise ValueError('Arc lifecycle segment requires the exact same candidate throughout')
    if (previous_receipt.get('complete') is not True or previous_receipt.get('all_logic_passed') is not True
            or previous_receipt.get('visual_acceptance') is not False or previous_receipt.get('failed_cases')!=[]
            or previous_receipt.get('completed_cases')!=5 or previous_receipt.get('required_cases')!=5):
        raise ValueError('Arc lifecycle segment requires the original five-case Arc logic pass without visual acceptance')
    if (previous_plan_sha256!=packaged_receipt.get('feedback_plan_sha256')
            or previous_plan_sha256!=previous_launch_plan_sha256
            or ('frozen_plan_sha256' in previous_receipt and previous_receipt['frozen_plan_sha256']!=previous_plan_sha256)
            or new_plan_sha256==previous_plan_sha256):
        raise ValueError('Arc lifecycle segment requires the actual launch plan fingerprint and a different new plan')
    if (previous_plan.get('arc_integration') is not True or previous_plan.get('arc_lifecycle',False) is not False
            or new_plan.get('arc_integration') is not True or new_plan.get('arc_lifecycle') is not True):
        raise ValueError('Only an explicit original-Arc-to-lifecycle segment transition is allowed')
    previous_segment=new_plan.get('previous_segment',{})
    if (not isinstance(previous_segment,dict) or previous_segment.get('plan_sha256')!=previous_plan_sha256
            or previous_segment.get('receipt_sha256')!=previous_receipt_sha256):
        raise ValueError('Arc lifecycle segment must pin the exact previous plan and original receipt bytes')
    def selected_cases(document,expected):
        selected=document.get('selected',{})
        if (not isinstance(selected,dict) or set(selected)!={'base','motion','thermal','projectile'}
                or any(not isinstance(v,list) or any(not isinstance(case,str) for case in v) for v in selected.values())):
            raise ValueError('Arc lifecycle segment requires the four explicit selected case lists')
        cases=[case for values in selected.values() for case in values]
        if len(cases)!=len(expected) or set(cases)!=expected or document.get('selected_current_cases')!=len(expected):
            raise ValueError('Arc lifecycle segment case catalog differs from its exact frozen scope')
        return set(cases)
    old_cases=selected_cases(previous_plan,{'storms_edge_three_real_F_throws','arc_staff_C_disorienting_selection',
        'arc_source_audio_119041298','arc_source_audio_1081893461','arc_source_audio_2708585279'})
    new_cases=selected_cases(new_plan,{'storms_edge_miss_fuse_and_expiry','storms_edge_element_cancel_in_flight',
        'storms_edge_death_respawn_in_flight','storms_edge_dimension_transfer_in_flight'})
    completed=previous_receipt.get('cases')
    if (not isinstance(completed,list) or any(not isinstance(case,str) for case in completed)
            or len(completed)!=5 or set(completed)!=old_cases or old_cases & new_cases):
        raise ValueError('Arc lifecycle segment requires original completed cases to match the disjoint plan catalog')
    if addon_preflight is None:raise ValueError('Arc lifecycle segment requires a fresh lifecycle addon compile preflight')
    return dict(kind='arc_to_lifecycle',same_candidate_sha256=expected_current,
        previous_segment=dict(plan_sha256=previous_plan_sha256,receipt_sha256=previous_receipt_sha256),
        previous_launch_plan_sha256=previous_launch_plan_sha256,new_plan_sha256=new_plan_sha256,
        previous_case_count=len(old_cases),new_case_count=len(new_cases))


def check_solar_regression_segment_transition(*,expected_current,candidate_sha256,installed_sha256,packaged_receipt,
        previous_receipt,previous_receipt_sha256,previous_plan,previous_plan_sha256,new_plan,new_plan_sha256,
        addon_preflight,previous_arguments,previous_launch_args_sha256,previous_plan_path,previous_receipt_path,
        core_plan,core_plan_sha256,core_receipt,core_receipt_sha256,core_arguments,core_launch_args_sha256,
        core_plan_path,core_receipt_path):
    """Pure exact Arc core -> Arc lifecycle -> Solar regression gate."""
    core_cases={'storms_edge_three_real_F_throws','arc_staff_C_disorienting_selection',
        'arc_source_audio_119041298','arc_source_audio_1081893461','arc_source_audio_2708585279'}
    life_cases={'storms_edge_miss_fuse_and_expiry','storms_edge_element_cancel_in_flight',
        'storms_edge_death_respawn_in_flight','storms_edge_dimension_transfer_in_flight'}
    solar_cases={'solar_persistent_song_paid_owner','solar_persistent_well_deployed_field',
        'hunter_solar_375052468_ground','hunter_solar_375052471_air',
        'warlock_solar_rift_healing_lifecycle','warlock_solar_rift_empowering_lifecycle'}
    if any(value!=expected_current for value in (candidate_sha256,installed_sha256,packaged_receipt.get('sha256'),
            previous_receipt.get('frozen_candidate_sha256'),previous_plan.get('candidate_sha256'),
            core_receipt.get('frozen_candidate_sha256'),core_plan.get('candidate_sha256'),new_plan.get('candidate_sha256'))):
        raise ValueError('Solar regression requires the same candidate for actual Arc core, lifecycle and Solar')
    if (previous_plan_sha256!=packaged_receipt.get('feedback_plan_sha256')
            or new_plan_sha256 in (previous_plan_sha256,core_plan_sha256)
            or previous_plan.get('arc_integration') is not True or previous_plan.get('arc_lifecycle') is not True
            or core_plan.get('arc_integration') is not True or core_plan.get('arc_lifecycle') is not False
            or new_plan.get('arc_integration') is not False or new_plan.get('arc_lifecycle') is not False
            or new_plan.get('solar_six_vfx') is not True or new_plan.get('solar_posture_only') is not False):
        raise ValueError('Only explicit Arc core/lifecycle to a different Solar regression plan is allowed')
    def catalog(document,expected,bucket):
        selected=document.get('selected',{})
        if (not isinstance(selected,dict) or set(selected)!={'base','motion','thermal','projectile'}
                or any(not isinstance(v,list) or any(not isinstance(x,str) for x in v) for v in selected.values())):
            raise ValueError('Solar regression requires the four explicit selected case lists')
        cases=[x for values in selected.values() for x in values]
        if (len(cases)!=len(expected) or set(cases)!=expected or document.get('selected_current_cases')!=len(expected)
                or set(selected[bucket])!=expected):
            raise ValueError('Solar regression requires the exact core5, lifecycle4 and Solar6 case catalogs')
    def passed(receipt,sha,expected):
        cases=receipt.get('cases')
        if (receipt.get('complete') is not True or receipt.get('all_logic_passed') is not True
                or receipt.get('visual_acceptance') is not False or receipt.get('failed_cases')!=[]
                or receipt.get('frozen_plan_sha256')!=sha or receipt.get('completed_cases')!=len(expected)
                or receipt.get('required_cases')!=len(expected) or not isinstance(cases,list)
                or any(not isinstance(x,str) for x in cases) or len(cases)!=len(expected) or set(cases)!=expected):
            raise ValueError('Solar regression requires the complete actual core5 and lifecycle4 logic passes')
    catalog(core_plan,core_cases,'base');catalog(previous_plan,life_cases,'base');catalog(new_plan,solar_cases,'motion')
    passed(core_receipt,core_plan_sha256,core_cases);passed(previous_receipt,previous_plan_sha256,life_cases)
    if (new_plan.get('previous_segment')!={'plan_sha256':previous_plan_sha256,
            'receipt_sha256':previous_receipt_sha256,'launch_args_sha256':previous_launch_args_sha256}
            or previous_plan.get('previous_segment',{}).get('plan_sha256')!=core_plan_sha256
            or previous_plan.get('previous_segment',{}).get('receipt_sha256')!=core_receipt_sha256):
        raise ValueError('Solar regression must preserve the exact core-to-lifecycle receipt chain and live args')
    core_binding=new_plan.get('arc_core_segment',{})
    if (not isinstance(core_binding,dict) or set(core_binding)!={'plan','receipt','launch_args'}
            or any(not isinstance(core_binding[k],dict) or core_binding[k].get('sha256')!=h for k,h in
                (('plan',core_plan_sha256),('receipt',core_receipt_sha256),('launch_args',core_launch_args_sha256)))):
        raise ValueError('Solar regression must pin the actual core plan, raw receipt and archived launch args')
    def launch(arguments,sha,plan_path,receipt_path,lifecycle):
        def one(name):
            prefix='-Ddestiny2mod.'+name+'='
            values=[line[len(prefix):] for line in arguments if line.startswith(prefix)]
            if len(values)!=1:raise ValueError('Solar regression requires one actual launch argument: '+name)
            return values[0]
        if (one('guardianFeedbackCandidate')!=expected_current or one('guardianFeedbackPlanSha256')!=sha
                or Path(one('guardianFeedbackPlan')).resolve()!=Path(plan_path).resolve()
                or Path(one('guardianFeedbackOutput')).resolve()!=Path(receipt_path).resolve().parent
                or one('guardianFeedbackBatch')!='false' or one('arcIntegrationClientSmoke')!='true'
                or one('arcLifecycleClientSmoke')!=str(lifecycle).lower()):
            raise ValueError('Solar regression launch evidence does not identify the actual core/lifecycle run')
    launch(core_arguments,core_plan_sha256,core_plan_path,core_receipt_path,False)
    launch(previous_arguments,previous_plan_sha256,previous_plan_path,previous_receipt_path,True)
    if addon_preflight is None:raise ValueError('Solar regression requires a fresh Solar addon preflight')
    return dict(kind='arc_lifecycle_to_solar_regression',same_candidate_sha256=expected_current,
        previous_segment=new_plan['previous_segment'],arc_core_segment=core_binding,
        new_plan_sha256=new_plan_sha256,core_case_count=5,previous_case_count=4,new_case_count=6)


def solar_regression_core_inputs(document,client_path,store):
    """Read only the three pinned historical core inputs from this client."""
    binding=document.get('arc_core_segment',{})
    if not isinstance(binding,dict) or set(binding)!={'plan','receipt','launch_args'}:
        raise ValueError('Solar regression needs exact core plan/receipt/launch_args pins')
    paths={};pins={}
    for key,row in binding.items():
        if (not isinstance(row,dict) or not isinstance(row.get('path'),str)
                or not isinstance(row.get('sha256'),str) or not re.fullmatch('[0-9a-f]{64}',row['sha256'])):
            raise ValueError('Invalid Solar regression historical input pin')
        path=store.safe(Path(row['path']).resolve(),False)
        if not path.is_relative_to(client_path) or digest(path)!=row['sha256']:
            raise ValueError('Solar regression historical input is not this client exact frozen evidence')
        paths[key]=path;pins[str(path)]=row['sha256']
    return dict(core_plan=json.loads(paths['plan'].read_bytes()),core_plan_sha256=binding['plan']['sha256'],
        core_receipt=json.loads(paths['receipt'].read_bytes()),core_receipt_sha256=binding['receipt']['sha256'],
        core_arguments=[line.strip().strip('"') for line in paths['launch_args'].read_text(encoding='utf8').splitlines()],
        core_launch_args_sha256=binding['launch_args']['sha256'],core_plan_path=paths['plan'],core_receipt_path=paths['receipt']),pins


def check_solar_regression_addon_preflight(preflight,candidate_sha256,plan_sha256,expected_pins):
    """Solar's explicit false flags are separate from unchanged Arc gates."""
    if (preflight.get('exit_code')!=0 or preflight.get('source_drift')!=[]
            or preflight.get('candidate_sha256')!=candidate_sha256 or preflight.get('feedback_plan_sha256')!=plan_sha256
            or preflight.get('arc_integration') is not False or preflight.get('arc_lifecycle') is not False
            or preflight.get('selected_current_cases')!=6 or preflight.get('client_started') is not False
            or preflight.get('client_allocated') is not False or not expected_pins
            or any(preflight.get('source_pins',{}).get(p)!=h for p,h in expected_pins.items())):
        raise ValueError('Solar regression requires a fresh candidate/plan/tool/source-bound Solar addon preflight')


def check_arc_core_recorder_failure(*,manifest_path,client_path,packaged_receipt,previous,expected_current,
        previous_plan_path,previous_plan,previous_plan_sha256,arguments,new_plan,new_plan_sha256,addon_preflight,candidate_sha256):
    """Recover the observed five-case recorder failure, preserving partial evidence as incomplete."""
    manifest_path=Path(manifest_path).resolve();client_path=Path(client_path).resolve()
    m=json.loads(manifest_path.read_text(encoding='utf8'))
    if (manifest_path.is_relative_to(client_path) or previous.exists() or previous.with_name('startup.json').exists()
            or m.get('schema')!=1 or m.get('kind')!='arc_core_recorder_failure'
            or m.get('external_failure_manifest') is not True or m.get('complete') is not False
            or m.get('all_logic_passed') is not False or m.get('visual_acceptance') is not False
            or m.get('durable_final_receipt_available') is not False
            or m.get('partial_checkpoint_is_not_final_acceptance') is not True or m.get('required_cases')!=5):
        raise ValueError('Core recorder recovery requires an external, incomplete failure with no final receipt')
    if (Path(m['client']).resolve()!=client_path or Path(m['missing_receipt']).resolve()!=previous.resolve()
            or Path(m['feedback_output']).resolve()!=previous.parent.resolve()
            or m.get('frozen_candidate_sha256')!=expected_current or m.get('frozen_plan_sha256')!=previous_plan_sha256
            or packaged_receipt.get('feedback_plan_sha256')!=previous_plan_sha256
            or new_plan_sha256==previous_plan_sha256 or addon_preflight is None):
        raise ValueError('Core recorder recovery must bind the actual client, candidate, failed plan and new preflight')
    cases={'storms_edge_three_real_F_throws','arc_staff_C_disorienting_selection',
        'arc_source_audio_119041298','arc_source_audio_1081893461','arc_source_audio_2708585279'}
    for doc,candidate in ((previous_plan,expected_current),(new_plan,candidate_sha256)):
        selected=doc.get('selected',{})
        if (doc.get('arc_integration') is not True or doc.get('arc_lifecycle') is not False
                or doc.get('candidate_sha256')!=candidate or doc.get('selected_current_cases')!=5
                or not isinstance(selected,dict) or set(selected)!={'base','motion','thermal','projectile'}
                or selected.get('motion')!=[] or selected.get('thermal')!=[] or selected.get('projectile')!=[]
                or len(selected.get('base',[]))!=5 or set(selected['base'])!=cases
                or doc.get('all_logic_requires_all_planned_native_features') is not True):
            raise ValueError('Core recorder recovery reruns the complete original five and all planned native features')
    if (len(m.get('unverified_cases',[]))!=5 or set(m['unverified_cases'])!=cases
            or not set(previous_plan.get('native_additional_features',[]))<=set(new_plan.get('native_additional_features',[]))
            or new_plan.get('previous_recorder_failure')!={'plan_sha256':previous_plan_sha256,'manifest_sha256':digest(manifest_path)}):
        raise ValueError('Core recorder recovery cannot omit prior cases/features or manufacture a pass')
    def argument(name):
        prefix='-Ddestiny2mod.'+name+'=';values=[line[len(prefix):] for line in arguments if line.startswith(prefix)]
        if len(values)!=1:raise ValueError('Core recovery requires one actual '+name+' argument')
        return values[0]
    if (argument('guardianFeedbackPlanSha256')!=previous_plan_sha256 or argument('guardianFeedbackCandidate')!=expected_current
            or argument('guardianFeedbackBatch')!='false' or argument('arcIntegrationClientSmoke')!='true'
            or argument('arcLifecycleClientSmoke')!='false'
            or Path(argument('guardianFeedbackOutput')).resolve()!=previous.parent.resolve()):
        raise ValueError('Actual launch arguments do not identify the failed core run')
    required={'packaged_receipt','launch_args','local_plan','plan_source','preflight','launch_record','prelaunch',
        'process_exit','stdout','stderr','addon','candidate','old_tool','partial_checkpoint'}
    artifacts=m['artifacts'];pins={str(manifest_path):digest(manifest_path)};paths={}
    if set(artifacts)!=required:raise ValueError('Core recorder failure evidence inventory differs')
    for name,item in artifacts.items():
        p=Path(item['path']).resolve()
        if digest(p)!=item['sha256']:raise ValueError('Core recorder evidence changed: '+name)
        paths[name]=p;pins[str(p)]=item['sha256']
    if (artifacts['packaged_receipt']['sha256']!=digest(client_path/'packaged-launch-receipt.json')
            or artifacts['launch_args']['sha256']!=digest(client_path/'launch.args')
            or artifacts['local_plan']['sha256']!=previous_plan_sha256 or artifacts['plan_source']['sha256']!=previous_plan_sha256
            or digest(previous_plan_path)!=previous_plan_sha256 or artifacts['preflight']['sha256']!=digest(Path(packaged_receipt['addon_compile_preflight']))
            or artifacts['candidate']['sha256']!=expected_current or digest(client_path/'mods/destiny2mod-1.0.0.jar')!=expected_current
            or artifacts['addon']['sha256']!=digest(client_path/'mods/feedback-validation-only.jar')):
        raise ValueError('Core recorder evidence differs from the actual installed failed run')
    read=lambda name:json.loads(paths[name].read_text(encoding='utf-8-sig'))
    pre=read('preflight');launch=read('launch_record');exit=read('process_exit');prelaunch=read('prelaunch');partial=read('partial_checkpoint')
    sources={**packaged_receipt['test_sources'],**packaged_receipt['test_resources']}
    if (m.get('source_pins')!=sources or set(m['source_archive'])!=set(sources)
            or pre.get('exit_code')!=0 or pre.get('source_drift')!=[]
            or pre.get('arc_integration') is not True or pre.get('arc_lifecycle') is not False
            or pre.get('candidate_sha256')!=expected_current or pre.get('feedback_plan_sha256')!=previous_plan_sha256
            or pre.get('addon_sha256')!=artifacts['addon']['sha256']
            or pre['source_pins'].get(str(Path(__file__).resolve()))!=artifacts['old_tool']['sha256']
            or any(pre['source_pins'].get(p)!=h for p,h in sources.items())):
        raise ValueError('Core recorder preflight must bind the exact failed-run source, addon and old tool')
    for source,h in sources.items():
        item=m['source_archive'][source];p=Path(item['path']).resolve()
        if item['sha256']!=h or digest(p)!=h:raise ValueError('Archived core recorder source differs: '+source)
        pins[str(p)]=h
    if (launch.get('candidate_sha256')!=expected_current or launch.get('plan_sha256')!=previous_plan_sha256
            or Path(launch['feedback_output']).resolve()!=previous.parent.resolve() or not isinstance(launch.get('pid'),int)
            or exit.get('pid')!=launch['pid'] or exit.get('actual_process_exit_code') not in (0,4294967295) or not exit.get('ended_at')
            or prelaunch.get('source_drift')!=[] or prelaunch.get('candidate_sha256')!=expected_current
            or prelaunch.get('plan_sha256')!=previous_plan_sha256 or prelaunch.get('launch_args_sha256')!=artifacts['launch_args']['sha256']
            or partial.get('status')!='in_progress_phase_checkpoint' or partial.get('complete') is not False
            or partial.get('all_logic_passed') is not False or partial.get('frozen_candidate_sha256')!=expected_current
            or partial.get('frozen_plan_sha256')!=previous_plan_sha256):
        raise ValueError('Core recorder recovery requires matching actual launch, process exit and incomplete raw checkpoint')
    lines=paths['stdout'].read_text(encoding='utf8',errors='replace').splitlines()
    errors=m.get('errors',[])
    if (len(errors)!=1 or not isinstance(errors[0].get('stdout_line'),int)
            or not 1<=errors[0]['stdout_line']<=len(lines)
            or errors[0].get('message','') not in lines[errors[0]['stdout_line']-1]):
        raise ValueError('Core recorder recovery requires the exact observed terminal-writer error')
    message=errors[0]['message']
    if message=='-Infinity is not a valid double value as per JSON specification.':
        if exit['actual_process_exit_code']!=0 or not any('[ArcIntegration] receipt' in line for line in lines):
            raise ValueError('Original JSON recorder error must preserve its actual normal process exit')
    elif message=='java.lang.IllegalArgumentException: Bounded receipt key required':
        archived={Path(source).name:Path(item['path']) for source,item in m['source_archive'].items()}
        main_source=archived.get('ArcIntegrationClientSmoke.java')
        helper_source=archived.get('ArcNativeStandaloneReceipt.java')
        if (exit['actual_process_exit_code']!=4294967295 or main_source is None or helper_source is None
                or 'ArcNativeStandaloneReceipt.save("pulse-native-W3-W4",pulseSegmentReceipt)' not in main_source.read_text(encoding='utf8')
                or 'key.matches("[a-z0-9-]+")' not in helper_source.read_text(encoding='utf8')
                or not any('ArcNativeStandaloneReceipt.save(ArcNativeStandaloneReceipt.java:14)' in line for line in lines)
                or not any('ArcIntegrationClientSmoke.finish(ArcIntegrationClientSmoke.java:780)' in line for line in lines)):
            raise ValueError('Bounded-key recovery requires the exact failed source caller, helper and crash stack')
    else:
        raise ValueError('Core recorder error has no source-bound recovery')
    return dict(kind='arc_core_recorder_failure',manifest=str(manifest_path),manifest_sha256=digest(manifest_path),
        previous_plan_sha256=previous_plan_sha256,new_plan_sha256=new_plan_sha256,candidate_sha256=expected_current,
        next_candidate_sha256=candidate_sha256,durable_final_receipt_available=False,unverified_cases=sorted(cases)),pins


def check_arc_recorder_failure(*,manifest_path,client_path,packaged_receipt,previous,expected_current,
                               previous_plan_path,previous_plan,previous_plan_sha256,arguments,
                               new_plan,new_plan_sha256,addon_preflight,candidate_sha256=None):
    """Recover only a source-bound observed recorder failure, never a passed result."""
    manifest_path=Path(manifest_path).resolve();client_path=Path(client_path).resolve()
    manifest=json.loads(manifest_path.read_text(encoding='utf8'))
    if manifest.get('kind')=='arc_core_recorder_failure':
        return check_arc_core_recorder_failure(manifest_path=manifest_path,client_path=client_path,
            packaged_receipt=packaged_receipt,previous=previous,expected_current=expected_current,
            previous_plan_path=previous_plan_path,previous_plan=previous_plan,previous_plan_sha256=previous_plan_sha256,
            arguments=arguments,new_plan=new_plan,new_plan_sha256=new_plan_sha256,
            addon_preflight=addon_preflight,candidate_sha256=candidate_sha256)

    if (manifest_path.is_relative_to(client_path) or previous.exists() or previous.with_name('startup.json').exists()
            or manifest.get('schema')!=1 or manifest.get('kind')!='arc_lifecycle_recorder_failure'
            or manifest.get('external_failure_manifest') is not True or manifest.get('complete') is not False
            or manifest.get('all_logic_passed') is not False or manifest.get('visual_acceptance') is not False
            or manifest.get('durable_case_results_available') is not False or manifest.get('completed_cases') is not None
            or manifest.get('required_cases')!=4):
        raise ValueError('Only an external, explicitly unaccepted Arc lifecycle recorder failure can replace missing raw evidence')
    if (Path(manifest['client']).resolve()!=client_path or Path(manifest['missing_receipt']).resolve()!=previous.resolve()
            or Path(manifest['feedback_output']).resolve()!=previous.parent.resolve()
            or manifest.get('frozen_candidate_sha256')!=expected_current
            or manifest.get('frozen_plan_sha256')!=previous_plan_sha256
            or packaged_receipt.get('feedback_plan_sha256')!=previous_plan_sha256
            or new_plan_sha256==previous_plan_sha256 or addon_preflight is None):
        raise ValueError('Recorder recovery requires the actual failed client, plan, candidate and a fresh new preflight')
    cases={'storms_edge_miss_fuse_and_expiry','storms_edge_element_cancel_in_flight',
        'storms_edge_death_respawn_in_flight','storms_edge_dimension_transfer_in_flight'}
    for document in (previous_plan,new_plan):
        selected=document.get('selected',{})
        if (document.get('arc_integration') is not True or document.get('arc_lifecycle') is not True
                or document.get('candidate_sha256')!=expected_current or document.get('selected_current_cases')!=4
                or not isinstance(selected,dict) or set(selected)!={'base','motion','thermal','projectile'}
                or any(not isinstance(v,list) or any(not isinstance(c,str) for c in v) for v in selected.values())):
            raise ValueError('Recorder recovery is limited to the same four Arc lifecycle cases')
        catalog=[c for values in selected.values() for c in values]
        if len(catalog)!=4 or set(catalog)!=cases:raise ValueError('Recorder recovery case catalog differs')
    if len(manifest.get('unverified_cases',[]))!=4 or set(manifest['unverified_cases'])!=cases:
        raise ValueError('Recorder failure must leave all four cases unverified')
    manifest_sha256=digest(manifest_path)
    if new_plan.get('previous_recorder_failure')!={'plan_sha256':previous_plan_sha256,'manifest_sha256':manifest_sha256}:
        raise ValueError('New lifecycle plan must bind the exact external recorder failure and previous plan')
    def argument(name):
        prefix='-Ddestiny2mod.'+name+'='
        values=[line[len(prefix):] for line in arguments if line.startswith(prefix)]
        if len(values)!=1:raise ValueError('Recorder recovery requires one actual '+name+' argument')
        return values[0]
    if (argument('guardianFeedbackPlanSha256')!=previous_plan_sha256
            or argument('guardianFeedbackCandidate')!=expected_current
            or argument('guardianFeedbackBatch')!='false' or argument('arcIntegrationClientSmoke')!='true'
            or argument('arcLifecycleClientSmoke')!='true'
            or Path(argument('guardianFeedbackOutput')).resolve()!=previous.parent.resolve()):
        raise ValueError('Actual launch arguments do not identify the failed lifecycle run')
    artifacts=manifest['artifacts'];pins={str(manifest_path):manifest_sha256}
    required={'packaged_receipt','launch_args','local_plan','plan_source','preflight','launch_record',
        'process_exit','stdout','stderr','addon','candidate','old_tool'}
    if set(artifacts)!=required:raise ValueError('Recorder failure evidence inventory differs')
    paths={}
    for name,item in artifacts.items():
        path=Path(item['path']).resolve()
        if digest(path)!=item['sha256']:raise ValueError('Recorder failure evidence changed: '+name)
        paths[name]=path;pins[str(path)]=item['sha256']
    if (artifacts['packaged_receipt']['sha256']!=digest(client_path/'packaged-launch-receipt.json')
            or artifacts['launch_args']['sha256']!=digest(client_path/'launch.args')
            or paths['local_plan']!=previous_plan_path.resolve()
            or artifacts['local_plan']['sha256']!=previous_plan_sha256
            or artifacts['plan_source']['sha256']!=previous_plan_sha256
            or paths['preflight']!=Path(packaged_receipt['addon_compile_preflight']).resolve()
            or artifacts['candidate']['sha256']!=expected_current
            or artifacts['addon']['sha256']!=digest(client_path/'mods/feedback-validation-only.jar')):
        raise ValueError('Recorder failure evidence differs from the installed failed run')
    read=lambda name:json.loads(paths[name].read_text(encoding='utf-8-sig'))
    preflight=read('preflight');launch=read('launch_record');process_exit=read('process_exit')
    old_sources={**packaged_receipt['test_sources'],**packaged_receipt['test_resources']}
    if (set(old_sources)!={str(p) for p in [*feedback_sources(True),*feedback_resources(True)]}
            or manifest.get('source_pins')!=old_sources or set(manifest['source_archive'])!=set(old_sources)
            or preflight.get('exit_code')!=0 or preflight.get('source_drift')
            or preflight.get('arc_integration') is not True or preflight.get('arc_lifecycle') is not True
            or preflight.get('candidate_sha256')!=expected_current or preflight.get('feedback_plan_sha256')!=previous_plan_sha256
            or preflight.get('addon_sha256')!=artifacts['addon']['sha256']
            or preflight['source_pins'].get(str(Path(__file__).resolve()))!=artifacts['old_tool']['sha256']
            or any(preflight['source_pins'].get(p)!=h for p,h in old_sources.items())):
        raise ValueError('Failed-run preflight must bind the exact old Arc sources, tool, plan and addon')
    for source,h in old_sources.items():
        item=manifest['source_archive'][source];path=Path(item['path']).resolve()
        if item['sha256']!=h or digest(path)!=h:raise ValueError('Archived failed-run Arc source differs: '+source)
        pins[str(path)]=h
    if (launch.get('candidate_sha256')!=expected_current or launch.get('plan_sha256')!=previous_plan_sha256
            or launch.get('launch_args_sha256')!=artifacts['launch_args']['sha256']
            or launch.get('addon_sha256')!=artifacts['addon']['sha256']
            or Path(launch['client']).resolve()!=client_path or Path(launch['feedback_output']).resolve()!=previous.parent.resolve()
            or launch.get('selected_cases')!=4 or not isinstance(launch.get('pid'),int)
            or process_exit.get('pid')!=launch['pid'] or process_exit.get('exit_code')!=0
            or not process_exit.get('exited_at') or process_exit.get('receipt_exists') is not False):
        raise ValueError('Recorder failure requires the matching actual launch and exited process record')
    errors=['NaN is not a valid double value as per JSON specification.',
        'Restored context reached original expiry; cancellation evidence would be vacuous']
    lines=paths['stdout'].read_text(encoding='utf8',errors='replace').splitlines()
    if ([item.get('message') for item in manifest.get('errors',[])]!=errors
            or any(not isinstance(item.get('stdout_line'),int) or not 1<=item['stdout_line']<=len(lines)
                or item['message'] not in lines[item['stdout_line']-1] for item in manifest['errors'])
            or not any('[ArcLife] receipt' in line for line in lines)
            or not any('ArcIntegrationClientSmoke$Life.beforeExpiry' in line for line in lines)):
        raise ValueError('Recorder recovery requires both observed lifecycle errors in the original stdout')
    proof=dict(kind='arc_lifecycle_recorder_failure',manifest=str(manifest_path),manifest_sha256=manifest_sha256,
        previous_plan_sha256=previous_plan_sha256,new_plan_sha256=new_plan_sha256,
        candidate_sha256=expected_current,durable_case_results_available=False,unverified_cases=sorted(cases))
    return proof,pins


def check_arc_addon_bootstrap_failure(*,manifest_path,client_path,expected_current,previous_plan,previous_plan_sha256,
                                    new_plan,new_plan_sha256,packaged_receipt,missing_receipt,addon_preflight):
    """Retry the recorded test Scope/sound-hook bootstrap faults without fabricating a game receipt."""
    manifest_path=Path(manifest_path).resolve();m=json.loads(manifest_path.read_text(encoding='utf8'))
    cases={'storms_edge_three_real_F_throws','arc_staff_C_disorienting_selection','arc_source_audio_119041298','arc_source_audio_1081893461','arc_source_audio_2708585279'}
    if (manifest_path.is_relative_to(client_path) or missing_receipt.exists() or missing_receipt.with_name('startup.json').exists()
        or m.get('kind')!='arc_native_addon_bootstrap_failure' or m.get('complete') is not False or m.get('all_logic_passed') is not False
        or m.get('visual_acceptance') is not False or m.get('durable_case_results_available') is not False
        or set(m.get('unverified_cases',[]))!=cases or m.get('frozen_candidate_sha256')!=expected_current
        or m.get('frozen_plan_sha256')!=previous_plan_sha256 or Path(m['missing_receipt']).resolve()!=missing_receipt.resolve()
        or Path(m['client']).resolve()!=client_path or addon_preflight is None):
        raise ValueError('Require the exact external unaccepted five-case bootstrap failure')
    for doc in (previous_plan,new_plan):
        selected=doc.get('selected',{});actual=[c for values in selected.values() for c in values]
        if (doc.get('candidate_sha256')!=expected_current or doc.get('arc_integration') is not True or doc.get('arc_lifecycle') is not False
            or doc.get('selected_current_cases')!=5 or len(actual)!=5 or set(actual)!=cases
            or any(doc.get(k) is not True for k in ('arc_native_visual_checks','arc_native_asset_checks','arc_native_pixel_checks'))):
            raise ValueError('Bootstrap retry keeps all five cases and the same native motion/VFX checks')
    if (previous_plan['native_additional_features']!=new_plan['native_additional_features']
        or previous_plan['production_pins']!=new_plan['production_pins']
        or new_plan.get('previous_addon_bootstrap_failure')!={'plan_sha256':previous_plan_sha256,'manifest_sha256':digest(manifest_path)}
        or new_plan_sha256==previous_plan_sha256):raise ValueError('Bootstrap retry must retain the exact production and feature scope')
    artifacts=m['artifacts'];required={'crash','process_exit','launch_record','preflight','stdout','stderr','packaged_receipt','launch_args','local_plan','addon','candidate','old_tool'}
    if set(artifacts)!=required:raise ValueError('Bootstrap failure artifact inventory differs')
    pins={str(manifest_path):digest(manifest_path)}
    for key,row in artifacts.items():
        if digest(Path(row['path']))!=row['sha256']:raise ValueError('Bootstrap failure artifact changed: '+key)
        pins[row['path']]=row['sha256']
    read=lambda key:json.loads(Path(artifacts[key]['path']).read_text(encoding='utf-8-sig'))
    if (read('process_exit')['actual_process_exit_code']==0 or read('launch_record')['candidate_sha256']!=expected_current
        or read('launch_record')['plan_sha256']!=previous_plan_sha256 or read('preflight')['exit_code']!=0
        or read('preflight')['source_drift'] or artifacts['local_plan']['sha256']!=previous_plan_sha256
        or artifacts['candidate']['sha256']!=expected_current or artifacts['packaged_receipt']['sha256']!=digest(client_path/'packaged-launch-receipt.json')
        or artifacts['launch_args']['sha256']!=digest(client_path/'launch.args') or artifacts['addon']['sha256']!=digest(client_path/'mods/feedback-validation-only.jar')
        or packaged_receipt['feedback_plan_sha256']!=previous_plan_sha256):raise ValueError('Bootstrap evidence differs from the failed installed run')
    crash=Path(artifacts['crash']['path']).read_text(encoding='utf-8-sig')
    scope_fault='IllegalClassLoadError' in crash and 'ArcNativeStaffMeshProbe$Scope is in a defined mixin package' in crash
    sound_hook_fault=('java.lang.NullPointerException' in crash and 'Sound.getVolume()' in crash
                      and 'ArcIntegrationClientSmoke.soundScheduled' in crash and 'ArcIntegrationAudioPcmProbe$Sounds' in crash)
    if not (scope_fault or sound_hook_fault):
        raise ValueError('Only the observed test Scope class-load or unresolved sound-hook fault is admitted')
    return dict(kind=m['kind'],same_candidate_sha256=expected_current,previous_plan_sha256=previous_plan_sha256,
                failure_manifest_sha256=digest(manifest_path),all_prior_cases_unverified=True),pins


def check_arc_production_bootstrap_failure(*,manifest_path,client_path,expected_current,candidate_sha256,
        installed_sha256,previous_plan,previous_plan_sha256,new_plan,new_plan_sha256,packaged_receipt,
        missing_receipt,addon_preflight,previous_plan_path,arguments):
    """Retry only the archived Staff family loader mismatch with its exact one-line production repair."""
    from datetime import datetime
    client_path=Path(client_path).resolve();manifest_path=Path(manifest_path).resolve()
    m=json.loads(manifest_path.read_text(encoding='utf8'))
    cases={'storms_edge_three_real_F_throws','arc_staff_C_disorienting_selection','arc_source_audio_119041298',
           'arc_source_audio_1081893461','arc_source_audio_2708585279'}
    features={'arc_staff_native_seven_attack_clips','arc_fists_native_standing','arc_native_healing_rift_world240',
        'arc_native_empowering_rift_world240','arc_staff_native_constant_energy_Work5_Work6',
        'arc_staff_native_travel_actual_input_skin_mesh','arc_flashbang_native_paid_W3_W4_W5_tail_pixels',
        'arc_staff_original_base_stage0_GBuffer','arc_staff_native_Work7_Work8_distortion_Work12',
        'arc_staff_original_Work3_audio_layer','storms_edge_original_Work31_audio_layer'}
    if (manifest_path.is_relative_to(client_path) or missing_receipt.exists() or missing_receipt.with_name('startup.json').exists()
        or m.get('kind')!='arc_native_production_bootstrap_failure'
        or any(m.get(k) is not False for k in ('complete','all_logic_passed','visual_acceptance','audible_acceptance',
            'durable_case_results_available','real_case_results_fabricated'))
        or len(m.get('unverified_cases',[]))!=5 or set(m['unverified_cases'])!=cases
        or len(m.get('unverified_native_features',[]))!=11 or set(m['unverified_native_features'])!=features
        or m.get('frozen_candidate_sha256')!=expected_current or installed_sha256!=expected_current
        or candidate_sha256==expected_current or not re.fullmatch('[0-9a-f]{64}',candidate_sha256)
        or m.get('frozen_plan_sha256')!=previous_plan_sha256 or Path(m['missing_receipt']).resolve()!=missing_receipt.resolve()
        or Path(m['client']).resolve()!=client_path or addon_preflight is None):
        raise ValueError('Require the exact external unaccepted production bootstrap failure and a different candidate')
    for doc,sha in ((previous_plan,expected_current),(new_plan,candidate_sha256)):
        selected=doc.get('selected',{});actual=[c for values in selected.values() for c in values]
        if (doc.get('candidate_sha256')!=sha or doc.get('arc_integration') is not True or doc.get('arc_lifecycle') is not False
            or doc.get('selected_current_cases')!=5 or len(actual)!=5 or set(actual)!=cases
            or len(doc.get('native_additional_features',[]))!=11 or set(doc['native_additional_features'])!=features
            or any(doc.get(k) is not True for k in ('arc_native_visual_checks','arc_native_asset_checks','arc_native_pixel_checks',
                'arc_staff_source_pictures','all_logic_requires_all_planned_native_features'))
            or doc.get('arc_native_far_observer') is not False or doc.get('visual_acceptance') is not False
            or doc.get('audible_acceptance') is not False):
            raise ValueError('Production bootstrap retry retains the exact five cases, eleven features and observation checks')
    if (previous_plan['native_additional_features']!=new_plan['native_additional_features']
        or previous_plan['selected']!=new_plan['selected'] or previous_plan['goals']!=new_plan['goals']
        or new_plan.get('previous_production_bootstrap_failure')!={'plan_sha256':previous_plan_sha256,'manifest_sha256':digest(manifest_path)}
        or new_plan_sha256==previous_plan_sha256):raise ValueError('Production retry scope or manifest binding differs')
    artifacts=m['artifacts'];required={'process_exit','launch_record','preflight','stdout','stderr','packaged_receipt',
        'launch_args','local_plan','addon','candidate','old_tool','production_source','catalog'}
    if set(artifacts)!=required:raise ValueError('Production bootstrap failure artifact inventory differs')
    pins={str(manifest_path):digest(manifest_path)}
    for key,row in artifacts.items():
        path=Path(row['path']).resolve()
        if path.is_relative_to(client_path) or path.stat().st_size!=row['bytes'] or digest(path)!=row['sha256']:
            raise ValueError('Production bootstrap artifact changed: '+key)
        pins[str(path)]=row['sha256']
    read=lambda key:json.loads(Path(artifacts[key]['path']).read_text(encoding='utf-8-sig'))
    launch=read('launch_record');exited=read('process_exit');pre=read('preflight')
    if (not isinstance(launch.get('pid'),int) or launch['pid']<=0 or exited.get('pid')!=launch['pid']
        or exited.get('actual_process_exit_code')!=4294967295
        or datetime.fromisoformat(exited['ended_at'])<=datetime.fromisoformat(launch['launched_at'])
        or not m.get('process_termination') or launch.get('new_client_created') is not False or launch.get('user_mods_changed') is not False
        or launch.get('candidate_sha256')!=expected_current or launch.get('plan_sha256')!=previous_plan_sha256
        or Path(launch['feedback_output']).resolve()!=missing_receipt.parent.resolve()
        or pre.get('exit_code')!=0 or pre.get('source_drift')!=[] or pre.get('candidate_sha256')!=expected_current
        or pre.get('feedback_plan_sha256')!=previous_plan_sha256 or pre.get('arc_integration') is not True
        or pre.get('arc_lifecycle') is not False or pre.get('selected_current_cases')!=5
        or pre.get('addon_sha256')!=artifacts['addon']['sha256']
        or artifacts['local_plan']['sha256']!=previous_plan_sha256 or read('local_plan')!=previous_plan
        or digest(previous_plan_path)!=previous_plan_sha256 or artifacts['candidate']['sha256']!=expected_current
        or read('packaged_receipt')!=packaged_receipt or packaged_receipt.get('feedback_plan_sha256')!=previous_plan_sha256
        or packaged_receipt.get('sha256')!=expected_current or packaged_receipt.get('installed_copy_sha256')!=expected_current
        or artifacts['packaged_receipt']['sha256']!=digest(client_path/'packaged-launch-receipt.json')
        or artifacts['launch_args']['sha256']!=digest(client_path/'launch.args')
        or artifacts['addon']['sha256']!=digest(client_path/'mods/feedback-validation-only.jar')):
        raise ValueError('Production bootstrap evidence differs from the failed installed run')
    def argument(name):
        values=[line.split('=',1)[1] for line in arguments if line.startswith('-Ddestiny2mod.'+name+'=')]
        if len(values)!=1:raise ValueError('Production bootstrap launch argument differs: '+name)
        return values[0]
    if (argument('guardianFeedbackCandidate')!=expected_current or argument('guardianFeedbackPlanSha256')!=previous_plan_sha256
        or Path(argument('guardianFeedbackPlan')).resolve()!=Path(previous_plan_path).resolve()
        or Path(argument('guardianFeedbackOutput')).resolve()!=missing_receipt.parent.resolve()
        or any(argument(k)!=v for k,v in {'guardianFeedbackBatch':'false','arcIntegrationClientSmoke':'true',
            'arcLifecycleClientSmoke':'false','arcNativeVisualChecks':'true','arcNativeAssetChecks':'true',
            'arcNativePixelChecks':'true','arcNativeFarObserver':'false','arcStaffSourcePictures':'true'}.items())):
        raise ValueError('Production bootstrap launch scope differs')
    stdout=Path(artifacts['stdout']['path']).read_text(encoding='utf-8-sig')
    if 'java.io.IOException: Different selected Staff energy source' not in stdout or 'NativeSolarSourceAssets.java:661' not in stdout:
        raise ValueError('Only the observed Staff energy family resource-loader fault is admitted')
    repair=m['repair'];relative='src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarSourceAssets.java'
    before='arc_staff_held_80C3A431_Work5_Work6"';after='arc_staff_held_80C3A431_Work5_Work6_Work7_Work8_Work12"'
    source=(ROOT/relative).resolve();old_source=Path(artifacts['production_source']['path']).read_bytes()
    if (repair.get('relative')!=relative or repair.get('before_text')!=before or repair.get('after_text')!=after
        or repair.get('before_sha256')!=artifacts['production_source']['sha256'] or old_source.count(before.encode())!=1
        or source.read_bytes()!=old_source.replace(before.encode(),after.encode(),1)
        or digest(source)!=repair.get('after_sha256') or read('catalog').get('family')!=after[:-1]):
        raise ValueError('Production recovery permits only the evidenced family-literal replacement')
    def production(doc):
        rows=doc['production_pins'];mapping={str(Path(r['path']).resolve()):r for r in rows}
        if len(mapping)!=len(rows):raise ValueError('Duplicate production input')
        return mapping
    old_pins=production(previous_plan);new_pins=production(new_plan);key=str(source)
    if (set(old_pins)!=set(new_pins) or key not in old_pins
        or [k for k in old_pins if old_pins[k]!=new_pins[k]]!=[key]
        or old_pins[key]['sha256']!=repair['before_sha256'] or old_pins[key]['bytes']!=len(old_source)
        or new_pins[key]['sha256']!=repair['after_sha256'] or new_pins[key]['bytes']!=source.stat().st_size
        or not any(r['sha256']==artifacts['catalog']['sha256'] for r in new_pins.values())):
        raise ValueError('Only the loader source pin may change in production')
    for k,row in new_pins.items():
        path=Path(k)
        if path.stat().st_size!=row['bytes'] or digest(path)!=row['sha256']:raise ValueError('Production input changed: '+k)
        pins[k]=row['sha256']
    tool=str(Path(__file__).resolve());old_test=previous_plan['source_pins'];new_test=new_plan['source_pins']
    if (set(old_test)!=set(new_test) or tool not in old_test or old_test[tool]!=artifacts['old_tool']['sha256']
        or [k for k in old_test if old_test[k]!=new_test[k]]!=[tool] or new_test[tool]!=digest(Path(tool))
        or any(pre['source_pins'].get(k)!=h for k,h in old_test.items())
        or {**packaged_receipt['test_sources'],**packaged_receipt['test_resources']}!={k:h for k,h in old_test.items() if k!=tool}):
        raise ValueError('Production recovery keeps all test inputs and publishes only the packager tool')
    publication=new_plan['production_bootstrap_tool_publication'];pub_path=Path(publication['path']).resolve()
    if pub_path.is_relative_to(client_path) or digest(pub_path)!=publication['sha256']:
        raise ValueError('Production recovery tool publication changed')
    pub=json.loads(pub_path.read_text(encoding='utf8'));expected_file=dict(relative='tools/weapon_pipeline/package_frozen_client.py',
        before_sha256=artifacts['old_tool']['sha256'],sha256=digest(Path(tool)),bytes=Path(tool).stat().st_size)
    staged=pub['staged_manifest'];staged_path=Path(staged['path']).resolve()
    if pub.get('files')!=[expected_file] or staged_path.is_relative_to(client_path) or digest(staged_path)!=staged['sha256']:
        raise ValueError('Production recovery requires the exact external packager publication')
    fresh_path=Path(addon_preflight).resolve();fresh=json.loads(fresh_path.read_text(encoding='utf8'))
    if (fresh.get('exit_code')!=0 or fresh.get('source_drift')!=[] or fresh.get('candidate_sha256')!=candidate_sha256
        or fresh.get('feedback_plan_sha256')!=new_plan_sha256 or fresh.get('arc_integration') is not True
        or fresh.get('arc_lifecycle') is not False or fresh.get('selected_current_cases')!=5
        or any(fresh['source_pins'].get(k)!=h or digest(Path(k))!=h for k,h in new_test.items())):
        raise ValueError('Production recovery requires a fresh exact Arc core addon preflight')
    pins.update({str(pub_path):publication['sha256'],str(staged_path):staged['sha256'],str(fresh_path):digest(fresh_path),**new_test})
    return dict(kind=m['kind'],previous_candidate_sha256=expected_current,new_candidate_sha256=candidate_sha256,
        previous_plan_sha256=previous_plan_sha256,failure_manifest_sha256=digest(manifest_path),repair=repair,
        all_prior_cases_unverified=True,all_prior_features_unverified=True,real_case_results_fabricated=False,
        process_termination=m['process_termination']),pins


def check_arc_production_render_failure(*,manifest_path,client_path,expected_current,candidate_sha256,
        installed_sha256,previous_plan,previous_plan_sha256,new_plan,new_plan_sha256,packaged_receipt,
        missing_receipt,addon_preflight,previous_plan_path,arguments):
    """Retry only the archived missing Flashbang Compute-stage crash with reviewed exact publications."""
    from datetime import datetime
    client_path=Path(client_path).resolve();manifest_path=Path(manifest_path).resolve()
    m=json.loads(manifest_path.read_text(encoding='utf8'))
    cases={'storms_edge_three_real_F_throws','arc_staff_C_disorienting_selection','arc_source_audio_119041298',
           'arc_source_audio_1081893461','arc_source_audio_2708585279'}
    features={'arc_staff_native_seven_attack_clips','arc_fists_native_standing','arc_native_healing_rift_world240',
        'arc_native_empowering_rift_world240','arc_staff_native_constant_energy_Work5_Work6',
        'arc_staff_native_travel_actual_input_skin_mesh','arc_flashbang_native_paid_W3_W4_W5_tail_pixels',
        'arc_staff_original_base_stage0_GBuffer','arc_staff_native_Work7_Work8_distortion_Work12',
        'arc_staff_original_Work3_audio_layer','storms_edge_original_Work31_audio_layer'}
    if (manifest_path.is_relative_to(client_path) or missing_receipt.exists() or missing_receipt.with_name('startup.json').exists()
        or m.get('kind')!='arc_native_production_render_failure'
        or any(m.get(k) is not False for k in ('complete','all_logic_passed','visual_acceptance','audible_acceptance',
            'durable_case_results_available','real_case_results_fabricated'))
        or len(m.get('unverified_cases',[]))!=5 or set(m['unverified_cases'])!=cases
        or len(m.get('unverified_native_features',[]))!=11 or set(m['unverified_native_features'])!=features
        or m.get('frozen_candidate_sha256')!=expected_current or installed_sha256!=expected_current
        or candidate_sha256==expected_current or not re.fullmatch('[0-9a-f]{64}',candidate_sha256)
        or m.get('frozen_plan_sha256')!=previous_plan_sha256 or Path(m['missing_receipt']).resolve()!=missing_receipt.resolve()
        or Path(m['client']).resolve()!=client_path or addon_preflight is None):
        raise ValueError('Require the exact external unaccepted production render failure and a different candidate')
    for doc,sha in ((previous_plan,expected_current),(new_plan,candidate_sha256)):
        selected=doc.get('selected',{});actual=[c for values in selected.values() for c in values]
        if (doc.get('candidate_sha256')!=sha or doc.get('arc_integration') is not True or doc.get('arc_lifecycle') is not False
            or doc.get('selected_current_cases')!=5 or len(actual)!=5 or set(actual)!=cases
            or len(doc.get('native_additional_features',[]))!=11 or set(doc['native_additional_features'])!=features
            or any(doc.get(k) is not True for k in ('arc_native_visual_checks','arc_native_asset_checks','arc_native_pixel_checks',
                'arc_staff_source_pictures','all_logic_requires_all_planned_native_features'))
            or doc.get('arc_native_far_observer') is not False or doc.get('visual_acceptance') is not False
            or doc.get('audible_acceptance') is not False):
            raise ValueError('Production render retry retains the exact five cases, eleven features and observation checks')
    if (previous_plan['native_additional_features']!=new_plan['native_additional_features']
        or previous_plan['selected']!=new_plan['selected'] or previous_plan['goals']!=new_plan['goals']
        or new_plan.get('previous_production_render_failure')!={'plan_sha256':previous_plan_sha256,'manifest_sha256':digest(manifest_path)}
        or previous_plan.get('test_source_corrections')!=new_plan.get('test_source_corrections')
        or new_plan_sha256==previous_plan_sha256):raise ValueError('Production retry scope or manifest binding differs')
    artifacts=m['artifacts'];required={'process_exit','launch_record','preflight','stdout','stderr','packaged_receipt',
        'launch_args','local_plan','addon','candidate','old_tool','crash_report'}
    if set(artifacts)!=required:raise ValueError('Production render failure artifact inventory differs')
    pins={str(manifest_path):digest(manifest_path)}
    for key,row in artifacts.items():
        path=Path(row['path']).resolve()
        if path.is_relative_to(client_path) or path.stat().st_size!=row['bytes'] or digest(path)!=row['sha256']:
            raise ValueError('Production render artifact changed: '+key)
        pins[str(path)]=row['sha256']
    read=lambda key:json.loads(Path(artifacts[key]['path']).read_text(encoding='utf-8-sig'))
    launch=read('launch_record');exited=read('process_exit');pre=read('preflight')
    if (not isinstance(launch.get('pid'),int) or launch['pid']<=0 or exited.get('pid')!=launch['pid']
        or exited.get('actual_process_exit_code')!=4294967295
        or datetime.fromisoformat(exited['ended_at'])<=datetime.fromisoformat(launch['launched_at'])
        or m.get('natural_process_crash') is not True or launch.get('new_client_created') is not False or launch.get('user_mods_changed') is not False
        or launch.get('candidate_sha256')!=expected_current or launch.get('plan_sha256')!=previous_plan_sha256
        or Path(launch['feedback_output']).resolve()!=missing_receipt.parent.resolve()
        or pre.get('exit_code')!=0 or pre.get('source_drift')!=[] or pre.get('candidate_sha256')!=expected_current
        or pre.get('feedback_plan_sha256')!=previous_plan_sha256 or pre.get('arc_integration') is not True
        or pre.get('arc_lifecycle') is not False or pre.get('selected_current_cases')!=5
        or pre.get('addon_sha256')!=artifacts['addon']['sha256']
        or artifacts['local_plan']['sha256']!=previous_plan_sha256 or read('local_plan')!=previous_plan
        or digest(previous_plan_path)!=previous_plan_sha256 or artifacts['candidate']['sha256']!=expected_current
        or read('packaged_receipt')!=packaged_receipt or packaged_receipt.get('feedback_plan_sha256')!=previous_plan_sha256
        or packaged_receipt.get('sha256')!=expected_current or packaged_receipt.get('installed_copy_sha256')!=expected_current
        or artifacts['packaged_receipt']['sha256']!=digest(client_path/'packaged-launch-receipt.json')
        or artifacts['launch_args']['sha256']!=digest(client_path/'launch.args')
        or artifacts['addon']['sha256']!=digest(client_path/'mods/feedback-validation-only.jar')):
        raise ValueError('Production render evidence differs from the failed installed run')
    def argument(name):
        values=[line.split('=',1)[1] for line in arguments if line.startswith('-Ddestiny2mod.'+name+'=')]
        if len(values)!=1:raise ValueError('Production render launch argument differs: '+name)
        return values[0]
    if (argument('guardianFeedbackCandidate')!=expected_current or argument('guardianFeedbackPlanSha256')!=previous_plan_sha256
        or Path(argument('guardianFeedbackPlan')).resolve()!=Path(previous_plan_path).resolve()
        or Path(argument('guardianFeedbackOutput')).resolve()!=missing_receipt.parent.resolve()
        or any(argument(k)!=v for k,v in {'guardianFeedbackBatch':'false','arcIntegrationClientSmoke':'true',
            'arcLifecycleClientSmoke':'false','arcNativeVisualChecks':'true','arcNativeAssetChecks':'true',
            'arcNativePixelChecks':'true','arcNativeFarObserver':'false','arcStaffSourcePictures':'true'}.items())):
        raise ValueError('Production render launch scope differs')
    stdout=Path(artifacts['stdout']['path']).read_text(encoding='utf-8-sig')
    crash=Path(artifacts['crash_report']['path']).read_text(encoding='utf-8-sig')
    error='java.lang.NullPointerException: Original source stage was not staged: 80C30526 Compute'
    frames=('NativeSolarSourceAssets.stage(NativeSolarSourceAssets.java:774)',
            'NativeSolarMcParticleCollector.prepare(NativeSolarMcParticleCollector.java:992)',
            'NativeSolarMcParticleCollector.frame(NativeSolarMcParticleCollector.java:620)')
    if any(error not in text or any(frame not in text for frame in frames) for text in (stdout,crash)):
        raise ValueError('Only the archived actual Flashbang missing Compute-stage render crash is admitted')
    def archive_map(name):
        rows=m[name]
        if not isinstance(rows,dict):raise ValueError('Require archived source mapping: '+name)
        for relative,row in rows.items():
            path=Path(row['path']).resolve()
            if path.is_relative_to(client_path) or path.stat().st_size!=row['bytes'] or digest(path)!=row['sha256']:
                raise ValueError('Archived source changed: '+relative)
            pins[str(path)]=row['sha256']
        return rows
    source_archive=archive_map('source_archive');production_archive=archive_map('production_source_archive')
    def publication(name):
        ref=new_plan[name];path=Path(ref['path']).resolve()
        if path.is_relative_to(client_path) or digest(path)!=ref['sha256']:
            raise ValueError('Render recovery publication changed: '+name)
        pub=json.loads(path.read_text(encoding='utf8'));rows=pub['files']
        mapping={row['relative']:row for row in rows}
        if len(mapping)!=len(rows):raise ValueError('Duplicate render publication file: '+name)
        staged=pub['staged_manifest'];staged_path=Path(staged['path']).resolve()
        if staged_path.is_relative_to(client_path) or digest(staged_path)!=staged['sha256']:
            raise ValueError('Render recovery reviewed staging manifest changed: '+name)
        staged_doc=json.loads(staged_path.read_text(encoding='utf8'))
        fields=('relative','before_sha256','sha256','bytes')
        staged_rows=staged_doc['files']
        projected={r['relative']:{k:r[k] for k in fields} for r in staged_rows}
        if (len(projected)!=len(staged_rows) or projected!={r['relative']:{k:r[k] for k in fields} for r in rows}):
            raise ValueError('Publication differs from reviewed staging file pins: '+name)
        if name=='production_render_repair_publication':
            intended=m['intended_repair_staging']
            if Path(intended['path']).resolve()!=staged_path or intended['sha256']!=staged['sha256'] or intended['bytes']!=staged_path.stat().st_size:
                raise ValueError('Compute publication must match the failed-run intended repair')
        pins.update({str(path):ref['sha256'],str(staged_path):staged['sha256']})
        return mapping
    repairs=publication('production_render_repair_publication')
    prefix='src/main/resources/assets/destiny2mod/native_skills/arc/flashbang_impact/'
    exact_repairs={'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeArcFlashbangSourceAssetPins.java',
                   prefix+'catalog.json',prefix+'shader/80c30526_compute.glsl'}
    if set(repairs)!=exact_repairs:raise ValueError('Only the reviewed three-file 80C30526 Compute repair is admitted')
    def production(doc):
        rows=doc['production_pins'];mapping={str(Path(r['path']).resolve()):r for r in rows}
        if len(mapping)!=len(rows):raise ValueError('Duplicate production input')
        return mapping
    old_pins=production(previous_plan);new_pins=production(new_plan)
    changed={k for k in old_pins.keys()|new_pins.keys() if old_pins.get(k)!=new_pins.get(k)}
    expected={str((ROOT/relative).resolve()) for relative in repairs}
    if changed!=expected or not old_pins.keys()<=new_pins.keys():
        raise ValueError('Production changes differ from the reviewed Compute repair')
    expected_archive={relative for relative in repairs if str((ROOT/relative).resolve()) in old_pins}
    if set(production_archive)!=expected_archive:raise ValueError('Require exact old changed production source archive')
    for relative,row in repairs.items():
        path=(ROOT/relative).resolve();key=str(path);oldrow=old_pins.get(key)
        if (not path.is_relative_to(ROOT.resolve()) or row.get('before_sha256')!=(oldrow or {}).get('sha256')
            or new_pins[key]['sha256']!=row['sha256'] or new_pins[key]['bytes']!=row['bytes']
            or path.stat().st_size!=row['bytes'] or digest(path)!=row['sha256']
            or (oldrow and (production_archive[relative]['sha256']!=oldrow['sha256'] or production_archive[relative]['bytes']!=oldrow['bytes']))):
            raise ValueError('Compute repair source does not bind old and current bytes: '+relative)
    for k,row in new_pins.items():
        path=Path(k)
        if path.stat().st_size!=row['bytes'] or digest(path)!=row['sha256']:raise ValueError('Production input changed: '+k)
        pins[k]=row['sha256']
    tool=str(Path(__file__).resolve());old_test=previous_plan['source_pins'];new_test=new_plan['source_pins']
    def preflight_sources(preflight,expected,sha,plan_sha):
        observed=preflight.get('source_pins',{})
        seed_candidate=str(Path(preflight['candidate']).resolve());seed_plan=str(Path(preflight['feedback_plan']).resolve())
        seed_args=str((client_path/'launch.args').resolve())
        if (set(observed)!=set(expected)|{seed_candidate,seed_plan,seed_args}
            or any(observed.get(k)!=h for k,h in expected.items())
            or observed.get(seed_candidate)!=sha or observed.get(seed_plan)!=plan_sha
            or not re.fullmatch('[0-9a-f]{64}',observed.get(seed_args,''))):
            raise ValueError('Preflight must bind exact source pins and its three existing candidate/plan/launch seeds')
    preflight_sources(pre,old_test,expected_current,previous_plan_sha256)
    test_repairs=publication('production_render_test_source_publication')
    main='src/gameTest/java/com/atlanticpho/destiny2mod/gametest/ArcIntegrationClientSmoke.java'
    if set(test_repairs)!={main}:raise ValueError('Only the reviewed existing Main checkpoint source correction is admitted')
    tool_repairs=publication('production_render_tool_publication')
    tool_relative='tools/weapon_pipeline/package_frozen_client.py'
    if set(tool_repairs)!={tool_relative}:raise ValueError('Only this packager tool may change')
    permitted={str((ROOT/relative).resolve()):row for relative,row in {**test_repairs,**tool_repairs}.items()}
    if (set(old_test)!=set(new_test) or tool not in old_test or tool!=str((ROOT/tool_relative).resolve())
        or old_test[tool]!=artifacts['old_tool']['sha256']
        or {k for k in old_test if old_test[k]!=new_test[k]}!=set(permitted)
        or m['source_pins']!=old_test
        or {**packaged_receipt['test_sources'],**packaged_receipt['test_resources']}!={k:h for k,h in old_test.items() if k!=tool}):
        raise ValueError('Render recovery keeps all test inputs except the exact checkpoint and packager publications')
    # Archive keys are repository-relative. Existing tests are retained as evidence,
    # and changed Main/tool bytes must match the failed run's preflight pins.
    if set(source_archive)!={str(Path(k).resolve().relative_to(ROOT.resolve())).replace('\\','/') for k in old_test}:
        raise ValueError('Require complete old addon/tool source archive')
    for k,h in old_test.items():
        relative=Path(k).resolve().relative_to(ROOT.resolve()).as_posix()
        if source_archive[relative]['sha256']!=h:raise ValueError('Old source archive differs from preflight: '+k)
    for k,row in permitted.items():
        path=Path(k)
        if (row['before_sha256']!=old_test[k] or row['sha256']!=new_test[k]
            or digest(path)!=row['sha256'] or path.stat().st_size!=row['bytes']):
            raise ValueError('Reviewed test/tool correction bytes differ: '+k)
    fresh_path=Path(addon_preflight).resolve();fresh=json.loads(fresh_path.read_text(encoding='utf8'))
    if (fresh.get('exit_code')!=0 or fresh.get('source_drift')!=[] or fresh.get('candidate_sha256')!=candidate_sha256
        or fresh.get('feedback_plan_sha256')!=new_plan_sha256 or fresh.get('arc_integration') is not True
        or fresh.get('arc_lifecycle') is not False or fresh.get('selected_current_cases')!=5
        or any(digest(Path(k))!=h for k,h in new_test.items())):
        raise ValueError('Render recovery requires a fresh exact Arc core addon preflight')
    preflight_sources(fresh,new_test,candidate_sha256,new_plan_sha256)
    addon=Path(fresh['addon']).resolve()
    if not addon.is_file() or digest(addon)!=fresh.get('addon_sha256') or digest(addon)==artifacts['addon']['sha256']:
        raise ValueError('Render recovery requires the freshly rebuilt corrected addon')
    pins.update({str(fresh_path):digest(fresh_path),str(addon):digest(addon),**new_test})
    return dict(kind=m['kind'],previous_candidate_sha256=expected_current,new_candidate_sha256=candidate_sha256,
        previous_plan_sha256=previous_plan_sha256,failure_manifest_sha256=digest(manifest_path),
        production_repair_files=list(repairs),test_source_correction_files=list(test_repairs),
        all_prior_cases_unverified=True,all_prior_features_unverified=True,real_case_results_fabricated=False,
        natural_process_crash=m['natural_process_crash']),pins


def check_arc_resource_bytes_bootstrap_failure(*,manifest_path,client_path,expected_current,candidate_sha256,
        candidate_path,installed_sha256,previous_plan,previous_plan_sha256,new_plan,new_plan_sha256,
        packaged_receipt,missing_receipt,addon_preflight,previous_plan_path,arguments):
    """Retry R111 only after restoring the reviewed, originally staged resource bytes."""
    from datetime import datetime
    def access(value):
        # Keep ordinary canonical paths for containment and source-identity joins.
        # Only filesystem access/recheck keys need the Windows extended-path form.
        path=Path(value).absolute();raw=str(path);slash=chr(92);prefix=slash+slash+'?'+slash
        if os.name=='nt' and len(raw)>=248 and not raw.startswith(prefix):
            return Path(prefix+'UNC'+slash+raw[2:] if raw.startswith(slash+slash) else prefix+raw)
        return path
    def source_digest(value):
        return digest(access(value))
    client_path=Path(client_path).resolve();manifest_path=Path(manifest_path).resolve()
    failure_sha='989dc65275fb60d6551456153485db13d65964fae2ebac04a1b528bde243462f'
    old_candidate='30cbfc93ee1964193dfcaeaf4d0acf6419cf385067c9fbc2c4308eefc93e7a81'
    old_plan_sha='5394b603fa22963fb76b028bdd5e5532c164c5a9d496ddea47c71704255dc00d'
    repair_manifest_sha='5839a894b38265b6a99cee841666b4b6d1f8e829eefc2629e9e92705f7922998'
    if source_digest(manifest_path)!=failure_sha:raise ValueError('Use the canonical frozen R111 bootstrap failure manifest-v2')
    m=json.loads(access(manifest_path).read_text(encoding='utf8'))
    if (manifest_path.is_relative_to(client_path) or access(missing_receipt).exists() or access(missing_receipt.with_name('startup.json')).exists()
        or m.get('kind')!='arc_frozen_resource_bytes_bootstrap_failure' or m.get('attempt')!=111
        or any(m.get(k) is not False for k in ('complete','all_logic_passed','visual_acceptance','audible_acceptance',
            'durable_case_results_available','real_case_results_fabricated'))
        or expected_current!=old_candidate or m.get('frozen_candidate_sha256')!=old_candidate
        or installed_sha256!=old_candidate or candidate_sha256==old_candidate
        or not re.fullmatch('[0-9a-f]{64}',candidate_sha256) or source_digest(candidate_path)!=candidate_sha256
        or previous_plan_sha256!=old_plan_sha or m.get('frozen_plan_sha256')!=old_plan_sha
        or Path(m['client']).resolve()!=client_path or Path(m['missing_receipt']).resolve()!=missing_receipt.resolve()
        or m.get('candidate_immutable_snapshot') is not True or addon_preflight is None):
        raise ValueError('Resource-byte recovery requires the actual exited R111 bootstrap failure and a different candidate')
    cases=m['unverified_cases'];features=m['unverified_native_features']
    if len(cases)!=5 or len(set(cases))!=5 or len(features)!=19 or len(set(features))!=19:
        raise ValueError('The frozen R111 failure must leave all five cases and nineteen native features unverified')
    for doc,sha in ((previous_plan,old_candidate),(new_plan,candidate_sha256)):
        selected=doc.get('selected',{});actual=[c for values in selected.values() for c in values]
        if (doc.get('candidate_sha256')!=sha or doc.get('arc_integration') is not True or doc.get('arc_lifecycle') is not False
            or doc.get('selected_current_cases')!=5 or actual!=cases or doc.get('native_additional_features')!=features
            or any(doc.get(k) is not True for k in ('arc_native_visual_checks','arc_native_asset_checks','arc_native_pixel_checks',
                'arc_staff_source_pictures','all_logic_requires_all_planned_native_features'))
            or any(doc.get(k) is not False for k in ('arc_native_far_observer','solar_six_vfx','visual_acceptance','audible_acceptance'))):
            raise ValueError('Resource-byte recovery retains the complete five-case, nineteen-feature observation scope')
    if (any(previous_plan.get(k)!=new_plan.get(k) for k in ('selected','goals','references','new_batch_scope','boundaries',
            'full_scope_material_review'))
        or new_plan.get('previous_resource_bytes_bootstrap_failure')!={'plan_sha256':old_plan_sha,'manifest_sha256':failure_sha}
        or new_plan_sha256==old_plan_sha):
        raise ValueError('Resource-byte recovery scope or prior-failure plan binding differs')
    pins={str(access(manifest_path)):failure_sha}
    def pin(row,label):
        path=Path(row['path']).resolve()
        if (path.is_relative_to(client_path) or access(path).stat().st_size!=row['bytes'] or source_digest(path)!=row['sha256']):
            raise ValueError('Frozen resource-byte recovery input changed: '+label)
        pins[str(access(path))]=row['sha256'];return path
    artifacts=m['artifacts']
    if set(artifacts)!={'crash','stdout','stderr','process_exit','launch_record','prelaunch','preflight',
            'packaged_receipt','launch_args','local_plan','plan_source','old_tool','addon','candidate'}:
        raise ValueError('R111 original artifact inventory differs')
    for key,row in artifacts.items():pin(row,key)
    read=lambda key:json.loads(access(Path(artifacts[key]['path'])).read_text(encoding='utf-8-sig'))
    launch=read('launch_record');exited=read('process_exit');pre=read('preflight');prelaunch=read('prelaunch')
    if (launch.get('pid')!=17348 or exited.get('pid')!=launch['pid'] or exited.get('actual_process_exit_code')!=4294967295
        or datetime.fromisoformat(exited['ended_at'])<=datetime.fromisoformat(launch['launched_at'])
        or m.get('process_termination')!={'actual_process_exit_code':4294967295,'pid':launch['pid'],'forced':False}
        or launch.get('new_client_created') is not False or launch.get('user_mods_changed') is not False
        or launch.get('candidate_sha256')!=old_candidate or launch.get('plan_sha256')!=old_plan_sha
        or Path(launch['feedback_output']).resolve()!=missing_receipt.parent.resolve()
        or pre.get('exit_code')!=0 or pre.get('source_drift')!=[] or pre.get('candidate_sha256')!=old_candidate
        or pre.get('feedback_plan_sha256')!=old_plan_sha or pre.get('arc_integration') is not True
        or pre.get('arc_lifecycle') is not False or pre.get('selected_current_cases')!=5
        or pre.get('addon_sha256')!=artifacts['addon']['sha256']
        or prelaunch.get('source_drift')!=[] or prelaunch.get('candidate_sha256')!=old_candidate
        or prelaunch.get('plan_sha256')!=old_plan_sha or prelaunch.get('launch_args_sha256')!=artifacts['launch_args']['sha256']
        or prelaunch.get('new_client_created') is not False
        or any(artifacts[k]['sha256']!=old_plan_sha or read(k)!=previous_plan for k in ('local_plan','plan_source'))
        or source_digest(previous_plan_path)!=old_plan_sha or artifacts['candidate']['sha256']!=old_candidate
        or read('packaged_receipt')!=packaged_receipt or packaged_receipt.get('feedback_plan_sha256')!=old_plan_sha
        or packaged_receipt.get('sha256')!=old_candidate or packaged_receipt.get('installed_copy_sha256')!=old_candidate
        or packaged_receipt.get('continuation_attempt')!=111 or packaged_receipt.get('selected_current_cases')!=5
        or artifacts['packaged_receipt']['sha256']!=source_digest(client_path/'packaged-launch-receipt.json')
        or artifacts['launch_args']['sha256']!=source_digest(client_path/'launch.args')
        or artifacts['addon']['sha256']!=source_digest(client_path/'mods/feedback-validation-only.jar')):
        raise ValueError('R111 archive no longer matches the actual failed installed run')
    def argument(name):
        values=[line.split('=',1)[1] for line in arguments if line.startswith('-Ddestiny2mod.'+name+'=')]
        if len(values)!=1:raise ValueError('R111 launch argument differs: '+name)
        return values[0]
    if (argument('guardianFeedbackCandidate')!=old_candidate or argument('guardianFeedbackPlanSha256')!=old_plan_sha
        or Path(argument('guardianFeedbackPlan')).resolve()!=Path(previous_plan_path).resolve()
        or Path(argument('guardianFeedbackOutput')).resolve()!=missing_receipt.parent.resolve()
        or Path(argument('arcIntegrationEvidence')).resolve()!=missing_receipt.parent.resolve()
        or any(argument(k)!=v for k,v in {'guardianFeedbackBatch':'false','arcIntegrationClientSmoke':'true',
            'arcLifecycleClientSmoke':'false','arcNativeVisualChecks':'true','arcNativeAssetChecks':'true',
            'arcNativePixelChecks':'true','arcNativeFarObserver':'false','arcStaffSourcePictures':'true'}.items())):
        raise ValueError('R111 launch scope differs')
    stdout=access(Path(artifacts['stdout']['path'])).read_text(encoding='utf-8-sig')
    first_error=next((line for line in stdout.splitlines() if '/ERROR]' in line),'')
    if ('FMLModContainer/LOADING]: Failed to register automatic subscribers. ModID: destiny2mod' not in first_error
        or 'java.io.IOException: Original Fists FOV source changed' not in stdout
        or 'NativeFistsCameraFov.load(NativeFistsCameraFov.java:32)' not in stdout
        or 'NativeFistsCameraFov.<clinit>(NativeFistsCameraFov.java:28)' not in stdout
        or 'Sodium\'s config could not be found' not in access(Path(artifacts['crash']['path'])).read_text(encoding='utf-8-sig')):
        raise ValueError('Only the original FOV raw-byte rejection preceding the secondary Sodium crash is admitted')
    def production(doc):
        rows=doc['production_pins'];mapping={str(Path(r['path']).resolve()):r for r in rows}
        if len(mapping)!=len(rows):raise ValueError('Duplicate production pin in resource-byte recovery')
        return mapping
    old_prod=production(previous_plan);new_prod=production(new_plan)
    tool=str(Path(__file__).resolve());tool_relative='tools/weapon_pipeline/package_frozen_client.py'
    old_test=previous_plan['source_pins'];new_test=new_plan['source_pins']
    if (set(old_prod)!=set(new_prod) or set(old_test)!=set(new_test) or m.get('source_pins')!=old_test
        or old_test.get(tool)!=artifacts['old_tool']['sha256'] or new_test.get(tool)!=source_digest(Path(tool))
        or old_test.get(tool)==new_test.get(tool) or any(pre['source_pins'].get(k)!=h for k,h in old_test.items())
        or {**packaged_receipt['test_sources'],**packaged_receipt['test_resources']}!={k:h for k,h in old_test.items() if k!=tool}):
        raise ValueError('R111 original input inventories or reviewed new tool binding differ')
    archive=m['source_archive']
    if (m.get('archive_source_completeness',{}).get('all_previous_test_sources_and_resources') is not True
        or m['archive_source_completeness'].get('previous_test_source_pins')!=38 or len(archive)!=156):
        raise ValueError('The canonical complete R111 source archive is required')
    for relative,row in archive.items():
        pin(row,'source archive '+relative);target=str((ROOT/relative).resolve())
        expected=old_prod[target]['sha256'] if target in old_prod else old_test.get(target)
        if expected!=row['sha256']:raise ValueError('R111 source archive disagrees with its old source pin: '+relative)
    if any(str(Path(k).resolve().relative_to(ROOT)).replace('\\','/') not in archive for k in old_test):
        raise ValueError('R111 old test/tool/resource pin is missing from the raw archive')
    pin(m['source_aggregate'],'R111 source aggregate');pin(m['resources_aggregate'],'R111 resource aggregate')
    repair_path=pin(new_plan['resource_bytes_bootstrap_repair'],'reviewed resource restoration manifest')
    if source_digest(repair_path)!=repair_manifest_sha:raise ValueError('Only the frozen complete original-byte restoration is admitted')
    repair=json.loads(access(repair_path).read_text(encoding='utf8'))
    repaired={}
    if (len(repair.get('resource_replacements',[]))!=6 or repair.get('fixed_class_pins_kept_unchanged') is not True):
        raise ValueError('The complete six-resource raw-byte restoration is required')
    for row in repair['resource_replacements']:
        relative=row['relative'];target=(ROOT/relative).resolve();key=str(target)
        if (not relative.startswith('src/main/resources/data/destiny2mod/') or not relative.endswith('.json')
            or not target.is_relative_to(ROOT/'src/main/resources/data/destiny2mod') or key in repaired
            or relative not in archive or row.get('preserve_raw_bytes') is not True
            or row.get('before_equals_restored_CRLF_to_LF') is not True or row.get('JSON_value_equal') is not True):
            raise ValueError('Resource restoration must be one individually reviewed main/data JSON: '+relative)
        before_path=pin(dict(path=row['before_file'],sha256=row['before_sha256'],bytes=row['before_bytes']),relative+' before')
        original=pin(row['original_staged_source_pin'],relative+' original frozen source')
        restored=pin(row['restored_staged_pin'],relative+' restored stage')
        before=access(before_path).read_bytes();after=access(restored).read_bytes()
        if (before!=access(Path(archive[relative]['path'])).read_bytes() or after!=access(original).read_bytes()
            or before==after or before!=after.replace(b'\r\n',b'\n')
            or json.loads(before)!=json.loads(after) or row['sha256']!=row['after_sha256']
            or row['sha256']!=row['original_staged_source_pin']['sha256']
            or row['sha256']!=row['restored_staged_pin']['sha256'] or row['bytes']!=len(after)
            or key not in old_prod or old_prod[key]['sha256']!=row['before_sha256']
            or old_prod[key]['bytes']!=len(before) or new_prod[key]['sha256']!=row['sha256']
            or new_prod[key]['bytes']!=len(after) or access(target).read_bytes()!=after):
            raise ValueError('Only exact originally frozen bytes may replace the R111 normalized resource: '+relative)
        origin_package=row['origin_frozen']['package'];package=Path(origin_package['path']).resolve()
        if package.is_relative_to(client_path) or source_digest(package)!=origin_package['sha256']:
            raise ValueError('Original resource source package changed: '+relative)
        pins[str(access(package))]=origin_package['sha256']
        repaired[key]=dict(relative=relative,before_sha256=row['before_sha256'],sha256=row['sha256'],bytes=len(after))
    if len(repair.get('unchanged_audited_data_resources',[]))!=2:
        raise ValueError('The original unchanged body-material and census audit is required')
    for row in repair['unchanged_audited_data_resources']:
        key=str((ROOT/row['relative']).resolve());original=row['original_raw_sha256']
        if (row.get('equal_exact_original_bytes') is not True or row['v19_raw_sha256']!=original
            or row['candidate_entry_sha256']!=original or row['candidate_entry_count']!=1
            or (old_prod[key]['sha256'] if key in old_prod else old_test.get(key))!=original
            or (new_prod[key]['sha256'] if key in new_prod else new_test.get(key))!=original):
            raise ValueError('Already original body-material/census bytes must remain unchanged')
    changed_prod={k for k in old_prod if old_prod[k]!=new_prod[k]}
    changed_test={k for k in old_test if old_test[k]!=new_test[k]}
    if (changed_prod!=({tool}|(set(repaired)&set(old_prod)))
        or changed_test!=({tool}|(set(repaired)&set(old_test)))):
        raise ValueError('Only the published tool and individually reviewed resource raw bytes may change')
    for k,row in new_prod.items():
        path=Path(k)
        if access(path).stat().st_size!=row['bytes'] or source_digest(path)!=row['sha256']:
            raise ValueError('New production input changed after the raw-byte repair: '+k)
        pins[str(access(k))]=row['sha256']
    publication=new_plan['resource_bytes_bootstrap_tool_publication']
    pub_path=pin(publication,'actual packager publication');pub=json.loads(access(pub_path).read_text(encoding='utf8'))
    expected_file=dict(relative=tool_relative,before_sha256=artifacts['old_tool']['sha256'],sha256=source_digest(Path(tool)))
    files=pub.get('files',[])
    if (pub.get('production_written') is not True or len(files)!=1
        or {k:files[0].get(k) for k in expected_file}!=expected_file
        or ('bytes' in files[0] and files[0]['bytes']!=access(Path(tool)).stat().st_size)):
        raise ValueError('Resource-byte recovery requires the exact actual packager publication')
    stage_path=pin(pub['staging_manifest'],'external packager stage')
    stage=json.loads(access(stage_path).read_text(encoding='utf8'));stage_files=stage.get('files',[])
    if (len(stage_files)!=1 or stage_files[0].get('relative')!=tool_relative
        or stage_files[0].get('before_sha256')!=expected_file['before_sha256']
        or stage_files[0].get('sha256')!=expected_file['sha256'] or stage.get('production_written') is not False
        or stage_files[0].get('bytes')!=access(Path(tool)).stat().st_size):
        raise ValueError('Published packager differs from its reviewed external stage')
    staged=Path(stage_files[0]['staged']).resolve()
    if staged.is_relative_to(client_path) or access(staged).read_bytes()!=access(Path(tool)).read_bytes():
        raise ValueError('Published packager must preserve the reviewed staged LF bytes')
    pins[str(access(staged))]=expected_file['sha256'];pin(pub['production_apply'],'actual packager CAS apply receipt')
    fresh_path=Path(addon_preflight).resolve();fresh=json.loads(access(fresh_path).read_text(encoding='utf8'))
    fresh_plan_path=Path(fresh['feedback_plan']).resolve()
    expected_preflight_pins={**new_test,str(Path(candidate_path).resolve()):candidate_sha256,
        str(client_path/'launch.args'):artifacts['launch_args']['sha256'],str(fresh_plan_path):new_plan_sha256}
    if (fresh_path.is_relative_to(client_path) or fresh.get('exit_code')!=0 or fresh.get('source_drift')!=[]
        or fresh.get('candidate_sha256')!=candidate_sha256 or fresh.get('feedback_plan_sha256')!=new_plan_sha256
        or fresh.get('arc_integration') is not True or fresh.get('arc_lifecycle') is not False
        or fresh.get('selected_current_cases')!=5 or len(expected_preflight_pins)!=len(new_test)+3
        or Path(fresh['candidate']).resolve()!=Path(candidate_path).resolve()
        or fresh_plan_path.is_relative_to(client_path) or source_digest(fresh_plan_path)!=new_plan_sha256
        or json.loads(access(fresh_plan_path).read_text(encoding='utf8'))!=new_plan
        or fresh.get('source_pins')!=expected_preflight_pins
        or any(source_digest(Path(k))!=h for k,h in expected_preflight_pins.items())):
        raise ValueError('Resource-byte recovery requires a fresh addon preflight bound to every exact new input')
    addon=Path(fresh['addon']).resolve()
    if addon.is_relative_to(client_path) or source_digest(addon)!=fresh['addon_sha256']:
        raise ValueError('Fresh resource-byte recovery addon changed')
    with zipfile.ZipFile(access(artifacts['candidate']['path'])) as old_jar,zipfile.ZipFile(access(candidate_path)) as new_jar,\
            zipfile.ZipFile(access(artifacts['addon']['path'])) as old_addon,zipfile.ZipFile(access(addon)) as new_addon:
        for target,row in repaired.items():
            relative=Path(target).relative_to(ROOT).as_posix()
            main=relative.startswith('src/main/resources/')
            entry=relative.split('/resources/',1)[1]
            old_zip=old_jar if main else old_addon;new_zip=new_jar if main else new_addon
            before=old_zip.read(entry);after=new_zip.read(entry)
            if (old_zip.namelist().count(entry)!=1 or new_zip.namelist().count(entry)!=1
                or hashlib.sha256(before).hexdigest()!=row['before_sha256'] or hashlib.sha256(after).hexdigest()!=row['sha256']):
                raise ValueError('Frozen candidate/addon does not contain the exact reviewed resource repair: '+entry)
    pins.update({str(access(fresh_path)):source_digest(fresh_path),str(access(addon)):fresh['addon_sha256'],**{str(access(k)):h for k,h in expected_preflight_pins.items()}})
    return dict(kind=m['kind'],previous_candidate_sha256=old_candidate,new_candidate_sha256=candidate_sha256,
        previous_plan_sha256=old_plan_sha,failure_manifest_sha256=failure_sha,
        resource_repair_manifest_sha256=repair_manifest_sha,repaired_resources=list(repaired.values()),
        all_prior_cases_unverified=True,all_prior_features_unverified=True,real_case_results_fabricated=False,
        process_termination=m['process_termination']),pins


def check_arc_resource_address_bootstrap_failure(*,manifest_path,client_path,expected_current,candidate_sha256,
        candidate_path,installed_sha256,previous_plan,previous_plan_sha256,new_plan,new_plan_sha256,
        packaged_receipt,missing_receipt,addon_preflight,previous_plan_path,arguments):
    """Retry R112 only after the exact reviewed physical-resource address repair."""
    from datetime import datetime
    def access(value):
        # Keep ordinary canonical paths for containment and source-identity joins.
        # Only filesystem access/recheck keys need the Windows extended-path form.
        path=Path(value).absolute();raw=str(path);slash=chr(92);prefix=slash+slash+'?'+slash
        if os.name=='nt' and len(raw)>=248 and not raw.startswith(prefix):
            return Path(prefix+'UNC'+slash+raw[2:] if raw.startswith(slash+slash) else prefix+raw)
        return path
    def source_digest(value):
        return digest(access(value))
    client_path=Path(client_path).resolve();manifest_path=Path(manifest_path).resolve()
    failure_sha='22e83e9462a8589398a54f353738b73bf22a8db8d2c22f5668a100b6c628c9b8'
    old_candidate='0a1654ec4fd3804ef23c6951914553e2af39539b8e3cc6450b993d6394c3fe06'
    old_plan_sha='06f4567f42a1a8434083562c6177d1df2bfa4ab494062daa5458492f570bf9ff'
    repair_manifest_sha='3a4ed0690d0f27031d512e2dece1e50b6232ce6d2f6f56140063ff6b8cff6006'
    if source_digest(manifest_path)!=failure_sha:raise ValueError('Use the canonical frozen R112 bootstrap failure manifest-v2')
    m=json.loads(access(manifest_path).read_text(encoding='utf8'))
    if (manifest_path.is_relative_to(client_path) or access(missing_receipt).exists() or access(missing_receipt.with_name('startup.json')).exists()
        or m.get('kind')!='arc_resource_address_bootstrap_failure' or m.get('attempt')!=112
        or any(m.get(k) is not False for k in ('complete','all_logic_passed','visual_acceptance','audible_acceptance',
            'durable_case_results_available','real_case_results_fabricated'))
        or expected_current!=old_candidate or m.get('frozen_candidate_sha256')!=old_candidate
        or installed_sha256!=old_candidate or candidate_sha256==old_candidate
        or not re.fullmatch('[0-9a-f]{64}',candidate_sha256) or source_digest(candidate_path)!=candidate_sha256
        or previous_plan_sha256!=old_plan_sha or m.get('frozen_plan_sha256')!=old_plan_sha
        or Path(m['client']).resolve()!=client_path or Path(m['missing_receipt']).resolve()!=missing_receipt.resolve()
        or m.get('candidate_immutable_snapshot') is not True or addon_preflight is None):
        raise ValueError('Resource-address recovery requires the actual exited R112 bootstrap failure and a different candidate')
    cases=m['unverified_cases'];features=m['unverified_native_features']
    if len(cases)!=5 or len(set(cases))!=5 or len(features)!=19 or len(set(features))!=19:
        raise ValueError('The frozen R112 failure must leave all five cases and nineteen native features unverified')
    for doc,sha in ((previous_plan,old_candidate),(new_plan,candidate_sha256)):
        selected=doc.get('selected',{});actual=[c for values in selected.values() for c in values]
        if (doc.get('candidate_sha256')!=sha or doc.get('arc_integration') is not True or doc.get('arc_lifecycle') is not False
            or doc.get('selected_current_cases')!=5 or actual!=cases or doc.get('native_additional_features')!=features
            or any(doc.get(k) is not True for k in ('arc_native_visual_checks','arc_native_asset_checks','arc_native_pixel_checks',
                'arc_staff_source_pictures','all_logic_requires_all_planned_native_features'))
            or any(doc.get(k) is not False for k in ('arc_native_far_observer','solar_six_vfx','visual_acceptance','audible_acceptance'))):
            raise ValueError('Resource-address recovery retains the complete five-case, nineteen-feature observation scope')
    if (any(previous_plan.get(k)!=new_plan.get(k) for k in ('selected','goals','references','new_batch_scope','boundaries',
            'full_scope_material_review'))
        or new_plan.get('previous_resource_address_bootstrap_failure')!={'plan_sha256':old_plan_sha,'manifest_sha256':failure_sha}
        or new_plan_sha256==old_plan_sha):
        raise ValueError('Resource-address recovery scope or prior-failure plan binding differs')
    pins={str(access(manifest_path)):failure_sha}
    def pin(row,label):
        path=Path(row['path']).resolve()
        if (path.is_relative_to(client_path) or access(path).stat().st_size!=row['bytes'] or source_digest(path)!=row['sha256']):
            raise ValueError('Frozen resource-address recovery input changed: '+label)
        pins[str(access(path))]=row['sha256'];return path
    artifacts=m['artifacts']
    if set(artifacts)!={'close_request','stdout','stderr','process_exit','launch_record','prelaunch','preflight',
            'packaged_receipt','launch_args','local_plan','plan_source','old_tool','addon','candidate'}:
        raise ValueError('R112 original artifact inventory differs')
    for key,row in artifacts.items():pin(row,key)
    read=lambda key:json.loads(access(Path(artifacts[key]['path'])).read_text(encoding='utf-8-sig'))
    launch=read('launch_record');exited=read('process_exit');pre=read('preflight');prelaunch=read('prelaunch')
    close=read('close_request')
    if (launch.get('pid')!=22576 or exited.get('pid')!=launch['pid'] or exited.get('actual_process_exit_code')!=0
        or not (datetime.fromisoformat(launch['launched_at'])<datetime.fromisoformat(close['requested_at'])
            <datetime.fromisoformat(exited['ended_at']))
        or close.get('pid')!=launch['pid'] or close.get('parent_pid')!=5212 or close.get('parent_verified') is not True
        or not close.get('parent_command','').endswith('launch_native_run.py 112')
        or close.get('method')!='System.Diagnostics.Process.CloseMainWindow' or close.get('close_requested') is not True
        or close.get('force_kill') is not False or close.get('requested_at')!='2026-11-01T03:13:53.7217647Z'
        or m.get('process_termination')!={'actual_process_exit_code':0,'pid':launch['pid'],'forced':False,
            'graceful_close_requested':True,'close_request':artifacts['close_request']}
        or m.get('crash_report_available') is not False
        or launch.get('new_client_created') is not False or launch.get('user_mods_changed') is not False
        or launch.get('candidate_sha256')!=old_candidate or launch.get('plan_sha256')!=old_plan_sha
        or Path(launch['feedback_output']).resolve()!=missing_receipt.parent.resolve()
        or pre.get('exit_code')!=0 or pre.get('source_drift')!=[] or pre.get('candidate_sha256')!=old_candidate
        or pre.get('feedback_plan_sha256')!=old_plan_sha or pre.get('arc_integration') is not True
        or pre.get('arc_lifecycle') is not False or pre.get('selected_current_cases')!=5
        or pre.get('addon_sha256')!=artifacts['addon']['sha256']
        or prelaunch.get('source_drift')!=[] or prelaunch.get('candidate_sha256')!=old_candidate
        or prelaunch.get('plan_sha256')!=old_plan_sha or prelaunch.get('launch_args_sha256')!=artifacts['launch_args']['sha256']
        or prelaunch.get('new_client_created') is not False
        or any(artifacts[k]['sha256']!=old_plan_sha or read(k)!=previous_plan for k in ('local_plan','plan_source'))
        or source_digest(previous_plan_path)!=old_plan_sha or artifacts['candidate']['sha256']!=old_candidate
        or read('packaged_receipt')!=packaged_receipt or packaged_receipt.get('feedback_plan_sha256')!=old_plan_sha
        or packaged_receipt.get('sha256')!=old_candidate or packaged_receipt.get('installed_copy_sha256')!=old_candidate
        or packaged_receipt.get('continuation_attempt')!=112 or packaged_receipt.get('selected_current_cases')!=5
        or artifacts['packaged_receipt']['sha256']!=source_digest(client_path/'packaged-launch-receipt.json')
        or artifacts['launch_args']['sha256']!=source_digest(client_path/'launch.args')
        or artifacts['addon']['sha256']!=source_digest(client_path/'mods/feedback-validation-only.jar')):
        raise ValueError('R112 archive no longer matches the actual failed installed run')
    def argument(name):
        values=[line.split('=',1)[1] for line in arguments if line.startswith('-Ddestiny2mod.'+name+'=')]
        if len(values)!=1:raise ValueError('R112 launch argument differs: '+name)
        return values[0]
    if (argument('guardianFeedbackCandidate')!=old_candidate or argument('guardianFeedbackPlanSha256')!=old_plan_sha
        or Path(argument('guardianFeedbackPlan')).resolve()!=Path(previous_plan_path).resolve()
        or Path(argument('guardianFeedbackOutput')).resolve()!=missing_receipt.parent.resolve()
        or Path(argument('arcIntegrationEvidence')).resolve()!=missing_receipt.parent.resolve()
        or any(argument(k)!=v for k,v in {'guardianFeedbackBatch':'false','arcIntegrationClientSmoke':'true',
            'arcLifecycleClientSmoke':'false','arcNativeVisualChecks':'true','arcNativeAssetChecks':'true',
            'arcNativePixelChecks':'true','arcNativeFarObserver':'false','arcStaffSourcePictures':'true'}.items())):
        raise ValueError('R112 launch scope differs')
    stdout=access(Path(artifacts['stdout']['path'])).read_text(encoding='utf-8-sig')
    first_error=next((line for line in stdout.splitlines() if '/ERROR]' in line),'')
    bad_resource='destiny2mod:native_skills/arc/fists_actions_complete/parameter/arc_fists_all_action_Work_contracts.json'
    if ('minecraft/PathPackResources]: Invalid path '+bad_resource not in first_error
        or "Invalid segment 'arc_fists_all_action_Work_contracts.json'" not in first_error
        or 'java.io.FileNotFoundException: '+bad_resource not in stdout
        or 'Caught exception during event net.neoforged.neoforge.client.event.RegisterShadersEvent' not in stdout
        or 'dispatch for modid destiny2mod' not in stdout):
        raise ValueError('Only the original invalid physical resource address and actual RegisterShaders load failure are admitted')
    def production(doc):
        rows=doc['production_pins'];mapping={str(Path(r['path']).absolute()):r for r in rows}
        if len(mapping)!=len(rows):raise ValueError('Duplicate production pin in resource-address recovery')
        return mapping
    old_prod=production(previous_plan);new_prod=production(new_plan)
    tool=str(Path(__file__).resolve());tool_relative='tools/weapon_pipeline/package_frozen_client.py'
    old_test=previous_plan['source_pins'];new_test=new_plan['source_pins']
    if (set(old_test)!=set(new_test) or m.get('source_pins')!=old_test
        or old_test.get(tool)!=artifacts['old_tool']['sha256'] or new_test.get(tool)!=source_digest(Path(tool))
        or old_test.get(tool)==new_test.get(tool) or any(pre['source_pins'].get(k)!=h for k,h in old_test.items())
        or {**packaged_receipt['test_sources'],**packaged_receipt['test_resources']}!={k:h for k,h in old_test.items() if k!=tool}):
        raise ValueError('R112 original input inventories or reviewed new tool binding differ')
    archive=m['source_archive']
    if (m.get('archive_source_completeness',{}).get('all_previous_test_sources_and_resources') is not True
        or m['archive_source_completeness'].get('previous_test_source_pins')!=38 or len(archive)!=160
        or m['archive_source_completeness'].get('all_repaired_resources_and_whole_pin') is not True):
        raise ValueError('The canonical complete R112 source archive is required')
    for relative,row in archive.items():
        pin(row,'source archive '+relative);target=str((ROOT/relative).absolute())
        expected=old_prod[target]['sha256'] if target in old_prod else old_test.get(target)
        if expected!=row['sha256']:raise ValueError('R112 source archive disagrees with its old source pin: '+relative)
    if any(str(Path(k).resolve().relative_to(ROOT)).replace('\\','/') not in archive for k in old_test):
        raise ValueError('R112 old test/tool/resource pin is missing from the raw archive')
    pin(m['source_aggregate'],'R112 source aggregate');pin(m['resources_aggregate'],'R112 resource aggregate')
    repair_path=pin(new_plan['resource_address_bootstrap_repair'],'reviewed resource-address repair manifest')
    if source_digest(repair_path)!=repair_manifest_sha:
        raise ValueError('Only the frozen complete resource-address repair is admitted')
    repair=json.loads(access(repair_path).read_text(encoding='utf8'))
    if (len(repair.get('case_only_renames',[]))!=2 or len(repair.get('resource_replacements',[]))!=2
        or len(repair.get('files',[]))!=1 or repair.get('logical_parameter_keys_unchanged') is not True
        or repair.get('original_parameter_payload_bytes_unchanged') is not True):
        raise ValueError('The exact two address renames, two catalog repairs and whole catalog pin are required')
    renames={};resource_by_old={};catalogs={};source_repairs={}
    def source_key(relative):
        # Lexical identity must retain the old and new filename case on Windows.
        path=(ROOT/relative).absolute()
        if not path.is_relative_to(ROOT):raise ValueError('Resource repair escapes the actual project')
        return str(path)
    for row in repair['case_only_renames']:
        before_rel=row['relative_before'];after_rel=row['relative_after']
        old_key=source_key(before_rel);new_key=source_key(after_rel)
        before_resource=row['before_resource'];after_resource=row['after_resource']
        namespace,resource_path=after_resource.split(':',1)
        if (before_rel==after_rel or before_rel.lower()!=after_rel or before_resource.lower()!=after_resource
            or not before_rel.startswith('src/main/resources/assets/destiny2mod/native_skills/arc/fists_actions_complete/parameter/')
            or after_rel!='src/main/resources/assets/'+namespace+'/'+resource_path
            or not re.fullmatch('[a-z0-9_.-]+',namespace) or not re.fullmatch('[a-z0-9/._-]+',resource_path)
            or row.get('content_unchanged') is not True or row.get('windows_same_identity_no_addition') is not True
            or old_key in renames or before_resource in resource_by_old
            or old_key not in old_prod or new_key not in new_prod or before_rel not in archive):
            raise ValueError('Only the individually reviewed case-only parameter resource rename is admitted')
        original=pin(row['original_staged_source_pin'],'original renamed payload '+before_rel)
        payload=access(original).read_bytes();actual=Path(new_key)
        if (row['sha256']!=source_digest(original) or row['bytes']!=len(payload)
            or old_prod[old_key]['sha256']!=row['sha256'] or old_prod[old_key]['bytes']!=len(payload)
            or new_prod[new_key]['sha256']!=row['sha256'] or new_prod[new_key]['bytes']!=len(payload)
            or access(Path(archive[before_rel]['path'])).read_bytes()!=payload or access(actual).read_bytes()!=payload):
            raise ValueError('A renamed parameter payload must retain its original exact bytes')
        actual_names=[p.name for p in access(actual.parent).iterdir() if p.name.casefold()==actual.name.casefold()]
        temporary=ROOT/row['temporary_relative']
        if actual_names!=[actual.name] or access(temporary).exists():
            raise ValueError('The physical resource directory must contain exactly the lowercase entry and no rename temporary')
        renames[old_key]=dict(before_relative=before_rel,relative=after_rel,before_resource=before_resource,
            resource=after_resource,sha256=row['sha256'],bytes=len(payload),new_key=new_key)
        resource_by_old[before_resource]=renames[old_key]
    for row in repair['resource_replacements']:
        relative=row['relative'];key=source_key(relative)
        if key in catalogs or key not in old_prod or key not in new_prod or relative not in archive:
            raise ValueError('Catalog address replacement must belong to the frozen old and new source inventories')
        before_path=pin(dict(path=row['before_file'],sha256=row['before_sha256'],bytes=row['before_bytes']),relative+' before')
        after_path=pin(dict(path=row['staged'],sha256=row['sha256'],bytes=row['bytes']),relative+' reviewed after')
        before=access(before_path).read_bytes();after=access(after_path).read_bytes();expected=before
        expected_json=json.loads(before);addresses=row['address_replacements_only'];seen=set()
        if len(addresses)!=2:raise ValueError('Each reviewed catalog changes exactly the two physical resource addresses')
        for address in addresses:
            old_resource=address['resource'];new_resource=address['after_resource'];source=resource_by_old[old_resource]
            old_bytes=old_resource.encode('utf8');new_bytes=new_resource.encode('utf8')
            if (old_resource in seen or new_resource!=source['resource'] or address['sha256']!=source['sha256']
                or address['bytes']!=source['bytes'] or expected.count(old_bytes)!=1):
                raise ValueError('Catalog replacement must preserve the exact named parameter, payload SHA and bytes')
            expected=expected.replace(old_bytes,new_bytes,1);seen.add(old_resource)
            json_path=address['json_path'];parent=expected_json
            for part in json_path[:-1]:parent=parent[part]
            if json_path[-1]!='resource' or parent[json_path[-1]]!=old_resource:
                raise ValueError('Catalog address replacement does not match its actual source JSON field')
            parent[json_path[-1]]=new_resource
        if (seen!=set(resource_by_old) or before!=access(Path(archive[relative]['path'])).read_bytes()
            or after!=expected or json.loads(after)!=expected_json or before==after
            or old_prod[key]['sha256']!=row['before_sha256'] or old_prod[key]['bytes']!=len(before)
            or new_prod[key]['sha256']!=row['sha256'] or new_prod[key]['bytes']!=len(after)
            or access(Path(key)).read_bytes()!=after or row['after_sha256']!=row['sha256']):
            raise ValueError('Catalog repair permits only the two reviewed resource-address byte replacements')
        catalogs[key]=dict(relative=relative,before_sha256=row['before_sha256'],sha256=row['sha256'],bytes=len(after))
    source=repair['files'][0];relative=source['relative'];key=source_key(relative)
    if (relative!='src/main/java/com/atlanticpho/destiny2mod/client/render/NativeFistsWholeSourceAssetPins.java'
        or len(source.get('hunks',[]))!=1 or relative not in archive or key not in old_prod or key not in new_prod):
        raise ValueError('The only Java change is the reviewed whole-catalog SHA pin')
    before_path=Path(source['before_file']).resolve();after_path=Path(source['staged']).resolve()
    before=access(before_path).read_bytes();after=access(after_path).read_bytes();hunk=source['hunks'][0]
    pin(dict(path=str(before_path),sha256=source['before_sha256'],bytes=len(before)),relative+' before')
    pin(dict(path=str(after_path),sha256=source['sha256'],bytes=len(after)),relative+' reviewed after')
    whole_key=source_key('src/main/resources/assets/destiny2mod/native_skills/arc/fists_whole/catalog.json')
    old_whole=old_prod[whole_key]['sha256'];new_whole=new_prod[whole_key]['sha256']
    expected_before='static final String SHA256="'+old_whole+'";'
    expected_after='static final String SHA256="'+new_whole+'";'
    if (hunk!={'before':expected_before,'after':expected_after} or before.count(expected_before.encode())!=1
        or before!=access(Path(archive[relative]['path'])).read_bytes()
        or after!=before.replace(expected_before.encode(),expected_after.encode(),1)
        or old_prod[key]['sha256']!=source['before_sha256'] or old_prod[key]['bytes']!=len(before)
        or new_prod[key]['sha256']!=source['sha256'] or new_prod[key]['bytes']!=len(after)
        or access(Path(key)).read_bytes()!=after):
        raise ValueError('Only the exact old-to-new whole-catalog SHA literal may change in Java')
    source_repairs[key]=dict(relative=relative,before_sha256=source['before_sha256'],sha256=source['sha256'],bytes=len(after))
    removed=set(old_prod)-set(new_prod);added=set(new_prod)-set(old_prod)
    changed={k for k in set(old_prod)&set(new_prod) if old_prod[k]!=new_prod[k]}
    if (removed!=set(renames) or added!={row['new_key'] for row in renames.values()}
        or changed!=({tool}|set(catalogs)|set(source_repairs))
        or {k for k in old_test if old_test[k]!=new_test[k]}!={tool}):
        raise ValueError('Only the two parameter renames, two catalogs, one catalog pin and published tool may change')
    for k,row in new_prod.items():
        path=Path(k)
        if access(path).stat().st_size!=row['bytes'] or source_digest(path)!=row['sha256']:
            raise ValueError('Production input changed after the reviewed resource-address repair: '+k)
        pins[str(access(k))]=row['sha256']
    publication=new_plan['resource_address_bootstrap_tool_publication']
    pub_path=pin(publication,'actual packager publication');pub=json.loads(access(pub_path).read_text(encoding='utf8'))
    expected_file=dict(relative=tool_relative,before_sha256=artifacts['old_tool']['sha256'],sha256=source_digest(Path(tool)))
    files=pub.get('files',[])
    if (pub.get('production_written') is not True or len(files)!=1
        or {k:files[0].get(k) for k in expected_file}!=expected_file
        or ('bytes' in files[0] and files[0]['bytes']!=access(Path(tool)).stat().st_size)):
        raise ValueError('Resource-address recovery requires the exact actual packager publication')
    stage_path=pin(pub['staging_manifest'],'external packager stage')
    stage=json.loads(access(stage_path).read_text(encoding='utf8'));stage_files=stage.get('files',[])
    if (len(stage_files)!=1 or stage_files[0].get('relative')!=tool_relative
        or stage_files[0].get('before_sha256')!=expected_file['before_sha256']
        or stage_files[0].get('sha256')!=expected_file['sha256'] or stage.get('production_written') is not False
        or stage_files[0].get('bytes')!=access(Path(tool)).stat().st_size):
        raise ValueError('Published packager differs from its reviewed external stage')
    staged=Path(stage_files[0]['staged']).resolve()
    if staged.is_relative_to(client_path) or access(staged).read_bytes()!=access(Path(tool)).read_bytes():
        raise ValueError('Published packager must preserve the reviewed staged LF bytes')
    pins[str(access(staged))]=expected_file['sha256'];pin(pub['production_apply'],'actual packager CAS apply receipt')
    fresh_path=Path(addon_preflight).resolve();fresh=json.loads(access(fresh_path).read_text(encoding='utf8'))
    fresh_plan_path=Path(fresh['feedback_plan']).resolve()
    expected_preflight_pins={**new_test,str(Path(candidate_path).resolve()):candidate_sha256,
        str(client_path/'launch.args'):artifacts['launch_args']['sha256'],str(fresh_plan_path):new_plan_sha256}
    if (fresh_path.is_relative_to(client_path) or fresh.get('exit_code')!=0 or fresh.get('source_drift')!=[]
        or fresh.get('candidate_sha256')!=candidate_sha256 or fresh.get('feedback_plan_sha256')!=new_plan_sha256
        or fresh.get('arc_integration') is not True or fresh.get('arc_lifecycle') is not False
        or fresh.get('selected_current_cases')!=5 or len(expected_preflight_pins)!=len(new_test)+3
        or Path(fresh['candidate']).resolve()!=Path(candidate_path).resolve()
        or fresh_plan_path.is_relative_to(client_path) or source_digest(fresh_plan_path)!=new_plan_sha256
        or json.loads(access(fresh_plan_path).read_text(encoding='utf8'))!=new_plan
        or fresh.get('source_pins')!=expected_preflight_pins
        or any(source_digest(Path(k))!=h for k,h in expected_preflight_pins.items())):
        raise ValueError('Resource-address recovery requires a fresh addon preflight bound to every exact new input')
    addon=Path(fresh['addon']).resolve()
    if addon.is_relative_to(client_path) or source_digest(addon)!=fresh['addon_sha256']:
        raise ValueError('Fresh resource-address recovery addon changed')
    with zipfile.ZipFile(access(artifacts['candidate']['path'])) as old_jar,zipfile.ZipFile(access(candidate_path)) as new_jar:
        old_names=old_jar.namelist();new_names=new_jar.namelist()
        for row in renames.values():
            old_entry=row['before_relative'].split('/resources/',1)[1]
            new_entry=row['relative'].split('/resources/',1)[1]
            if (old_names.count(old_entry)!=1 or old_names.count(new_entry)!=0
                or new_names.count(old_entry)!=0 or new_names.count(new_entry)!=1
                or hashlib.sha256(old_jar.read(old_entry)).hexdigest()!=row['sha256']
                or hashlib.sha256(new_jar.read(new_entry)).hexdigest()!=row['sha256']):
                raise ValueError('Actual frozen JAR entries must perform only the reviewed case-only payload rename')
        for row in catalogs.values():
            entry=row['relative'].split('/resources/',1)[1]
            if (old_names.count(entry)!=1 or new_names.count(entry)!=1
                or hashlib.sha256(old_jar.read(entry)).hexdigest()!=row['before_sha256']
                or hashlib.sha256(new_jar.read(entry)).hexdigest()!=row['sha256']):
                raise ValueError('Actual frozen JAR catalog entries must contain the exact reviewed address repair')
        entry='com/atlanticpho/destiny2mod/client/render/NativeFistsWholeSourceAssetPins.class'
        old_class=old_jar.read(entry);new_class=new_jar.read(entry)
        if (old_whole.encode() not in old_class or new_whole.encode() in old_class
            or new_whole.encode() not in new_class or old_whole.encode() in new_class):
            raise ValueError('Actual JAR whole-catalog class pin must match its reviewed old/new source literal')
    pins.update({str(access(fresh_path)):source_digest(fresh_path),str(access(addon)):fresh['addon_sha256'],**{str(access(k)):h for k,h in expected_preflight_pins.items()}})
    return dict(kind=m['kind'],previous_candidate_sha256=old_candidate,new_candidate_sha256=candidate_sha256,
        previous_plan_sha256=old_plan_sha,failure_manifest_sha256=failure_sha,
        resource_repair_manifest_sha256=repair_manifest_sha,case_only_renames=list(renames.values()),
        repaired_catalogs=list(catalogs.values()),whole_catalog_source_pin=list(source_repairs.values()),
        all_prior_cases_unverified=True,all_prior_features_unverified=True,real_case_results_fabricated=False,
        process_termination=m['process_termination']),pins


def check_arc_owned_geometry_render_failure(*,manifest_path,client_path,expected_current,candidate_sha256,
        candidate_path,installed_sha256,previous_plan,previous_plan_sha256,new_plan,new_plan_sha256,
        packaged_receipt,missing_receipt,addon_preflight,previous_plan_path,arguments):
    """Retry the exact R113 owned-geometry render crash while retaining all original partial evidence."""
    from datetime import datetime
    def access(value):
        # Keep ordinary canonical paths for containment and source-identity joins.
        # Only filesystem access/recheck keys need the Windows extended-path form.
        path=Path(value).absolute();raw=str(path);slash=chr(92);prefix=slash+slash+'?'+slash
        if os.name=='nt' and len(raw)>=248 and not raw.startswith(prefix):
            return Path(prefix+'UNC'+slash+raw[2:] if raw.startswith(slash+slash) else prefix+raw)
        return path
    def source_digest(value):
        return digest(access(value))
    client_path=Path(client_path).resolve();manifest_path=Path(manifest_path).resolve()
    failure_sha='7612a17145a72bddb51db4a5a3cda5016779af7f72877c6d0c4c7c60329fa43b'
    old_candidate='895d324d622ae8428a3fecd15cad2ff5d1f0dcbbb8b136ddff027e8c924648eb'
    old_plan_sha='8c2be4b39837f0c14b10fb0e61f459efb345f76c8a4048bd649dc70970939b99'
    repair_manifest_sha='2c93b69ac48c932bbf43b7fde177631a3c6380dfb8e0c5794f23d6c6d747bc16'
    expected_repair_files={'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeFistsActionGeometrySources.java'}
    if source_digest(manifest_path)!=failure_sha:raise ValueError('Use the canonical frozen R113 render failure manifest-v2')
    m=json.loads(access(manifest_path).read_text(encoding='utf8'))
    if (manifest_path.is_relative_to(client_path) or access(missing_receipt).exists() or access(missing_receipt.with_name('startup.json')).exists()
        or m.get('kind')!='arc_owned_geometry_render_failure' or m.get('attempt')!=113
        or any(m.get(k) is not False for k in ('complete','all_logic_passed','visual_acceptance','audible_acceptance',
            'durable_case_results_available','real_case_results_fabricated'))
        or expected_current!=old_candidate or m.get('frozen_candidate_sha256')!=old_candidate
        or installed_sha256!=old_candidate or candidate_sha256==old_candidate
        or not re.fullmatch('[0-9a-f]{64}',candidate_sha256) or source_digest(candidate_path)!=candidate_sha256
        or previous_plan_sha256!=old_plan_sha or m.get('frozen_plan_sha256')!=old_plan_sha
        or Path(m['client']).resolve()!=client_path or Path(m['missing_receipt']).resolve()!=missing_receipt.resolve()
        or m.get('candidate_immutable_snapshot') is not True or addon_preflight is None):
        raise ValueError('Owned-geometry render recovery requires the actual exited R113 render failure and a different candidate')
    cases=m['unverified_cases'];features=m['unverified_native_features']
    if len(cases)!=5 or len(set(cases))!=5 or len(features)!=19 or len(set(features))!=19:
        raise ValueError('The frozen R113 failure must leave all five cases and nineteen native features unverified')
    for doc,sha in ((previous_plan,old_candidate),(new_plan,candidate_sha256)):
        selected=doc.get('selected',{});actual=[c for values in selected.values() for c in values]
        if (doc.get('candidate_sha256')!=sha or doc.get('arc_integration') is not True or doc.get('arc_lifecycle') is not False
            or doc.get('selected_current_cases')!=5 or actual!=cases or doc.get('native_additional_features')!=features
            or any(doc.get(k) is not True for k in ('arc_native_visual_checks','arc_native_asset_checks','arc_native_pixel_checks',
                'arc_staff_source_pictures','all_logic_requires_all_planned_native_features'))
            or any(doc.get(k) is not False for k in ('arc_native_far_observer','solar_six_vfx','visual_acceptance','audible_acceptance'))):
            raise ValueError('Owned-geometry render recovery retains the complete five-case, nineteen-feature observation scope')
    if (any(previous_plan.get(k)!=new_plan.get(k) for k in ('selected','goals','references','new_batch_scope','boundaries',
            'full_scope_material_review'))
        or new_plan.get('previous_owned_geometry_render_failure')!={'plan_sha256':old_plan_sha,'manifest_sha256':failure_sha}
        or new_plan_sha256==old_plan_sha):
        raise ValueError('Owned-geometry render recovery scope or prior-failure plan binding differs')
    pins={str(access(manifest_path)):failure_sha}
    def pin(row,label):
        path=Path(row['path']).resolve()
        if (path.is_relative_to(client_path) or access(path).stat().st_size!=row['bytes'] or source_digest(path)!=row['sha256']):
            raise ValueError('Frozen owned-geometry render recovery input changed: '+label)
        pins[str(access(path))]=row['sha256'];return path
    artifacts=m['artifacts']
    if set(artifacts)!={'crash','stdout','stderr','process_exit','launch_record','prelaunch','preflight',
            'packaged_receipt','launch_args','local_plan','plan_source','old_tool','addon','candidate','phase_checkpoint'}:
        raise ValueError('R113 original artifact inventory differs')
    for key,row in artifacts.items():pin(row,key)
    read=lambda key:json.loads(access(Path(artifacts[key]['path'])).read_text(encoding='utf-8-sig'))
    launch=read('launch_record');exited=read('process_exit');pre=read('preflight');prelaunch=read('prelaunch')
    if (launch.get('pid')!=31760 or exited.get('pid')!=launch['pid'] or exited.get('actual_process_exit_code')!=4294967295
        or datetime.fromisoformat(exited['ended_at'])<=datetime.fromisoformat(launch['launched_at'])
        or m.get('process_termination')!={'actual_process_exit_code':4294967295,'pid':launch['pid'],'forced':False}
        or launch.get('new_client_created') is not False or launch.get('user_mods_changed') is not False
        or launch.get('candidate_sha256')!=old_candidate or launch.get('plan_sha256')!=old_plan_sha
        or Path(launch['feedback_output']).resolve()!=missing_receipt.parent.resolve()
        or pre.get('exit_code')!=0 or pre.get('source_drift')!=[] or pre.get('candidate_sha256')!=old_candidate
        or pre.get('feedback_plan_sha256')!=old_plan_sha or pre.get('arc_integration') is not True
        or pre.get('arc_lifecycle') is not False or pre.get('selected_current_cases')!=5
        or pre.get('addon_sha256')!=artifacts['addon']['sha256']
        or prelaunch.get('source_drift')!=[] or prelaunch.get('candidate_sha256')!=old_candidate
        or prelaunch.get('plan_sha256')!=old_plan_sha or prelaunch.get('launch_args_sha256')!=artifacts['launch_args']['sha256']
        or prelaunch.get('new_client_created') is not False
        or any(artifacts[k]['sha256']!=old_plan_sha or read(k)!=previous_plan for k in ('local_plan','plan_source'))
        or source_digest(previous_plan_path)!=old_plan_sha or artifacts['candidate']['sha256']!=old_candidate
        or read('packaged_receipt')!=packaged_receipt or packaged_receipt.get('feedback_plan_sha256')!=old_plan_sha
        or packaged_receipt.get('sha256')!=old_candidate or packaged_receipt.get('installed_copy_sha256')!=old_candidate
        or packaged_receipt.get('continuation_attempt')!=113 or packaged_receipt.get('selected_current_cases')!=5
        or artifacts['packaged_receipt']['sha256']!=source_digest(client_path/'packaged-launch-receipt.json')
        or artifacts['launch_args']['sha256']!=source_digest(client_path/'launch.args')
        or artifacts['addon']['sha256']!=source_digest(client_path/'mods/feedback-validation-only.jar')):
        raise ValueError('R113 archive no longer matches the actual failed installed run')
    def argument(name):
        values=[line.split('=',1)[1] for line in arguments if line.startswith('-Ddestiny2mod.'+name+'=')]
        if len(values)!=1:raise ValueError('R113 launch argument differs: '+name)
        return values[0]
    if (argument('guardianFeedbackCandidate')!=old_candidate or argument('guardianFeedbackPlanSha256')!=old_plan_sha
        or Path(argument('guardianFeedbackPlan')).resolve()!=Path(previous_plan_path).resolve()
        or Path(argument('guardianFeedbackOutput')).resolve()!=missing_receipt.parent.resolve()
        or Path(argument('arcIntegrationEvidence')).resolve()!=missing_receipt.parent.resolve()
        or any(argument(k)!=v for k,v in {'guardianFeedbackBatch':'false','arcIntegrationClientSmoke':'true',
            'arcLifecycleClientSmoke':'false','arcNativeVisualChecks':'true','arcNativeAssetChecks':'true',
            'arcNativePixelChecks':'true','arcNativeFarObserver':'false','arcStaffSourcePictures':'true'}.items())):
        raise ValueError('R113 launch scope differs')
    stdout=access(Path(artifacts['stdout']['path'])).read_text(encoding='utf-8-sig')
    crash=access(Path(artifacts['crash']['path'])).read_text(encoding='utf-8-sig')
    error='java.lang.NullPointerException: Owned geometry1 original model missing'
    frames=('NativeSolarMcParticleGeometry.mesh(NativeSolarMcParticleGeometry.java:391)',
        'NativeSolarMcParticleGeometry.assemble(NativeSolarMcParticleGeometry.java:286)',
        'NativeSolarMcParticleCollector.rasters(NativeSolarMcParticleCollector.java:395)',
        'NativeSolarMcRenderer$Session.render(NativeSolarMcRenderer.java:1057)')
    if any(error not in text or any(frame not in text for frame in frames) for text in (stdout,crash)):
        raise ValueError('Only the actual owned geometry1 missing-model render crash is admitted')
    partial=read('phase_checkpoint')
    recorded_cases=['storms_edge_three_real_F_throws','arc_staff_C_disorienting_selection']
    recorded_features=['arc_staff_native_seven_attack_clips']
    if (m.get('world_entered') is not True or m.get('original_partial_checkpoint_is_not_final_acceptance') is not True
        or m.get('partial_recorded_cases')!=recorded_cases or m.get('partial_recorded_native_features')!=recorded_features
        or partial.get('schema')!=1 or partial.get('status')!='in_progress_phase_checkpoint'
        or partial.get('frozen_candidate_sha256')!=old_candidate or partial.get('frozen_plan_sha256')!=old_plan_sha
        or partial.get('from_phase')!=51 or partial.get('next_phase')!=52
        or partial.get('cases')!=recorded_cases or partial.get('completed_native_features')!=recorded_features
        or partial.get('failed_cases')!=[] or partial.get('failed_native_features')!=[]
        or any(partial.get(k) is not False for k in ('complete','all_logic_passed','visual_acceptance','audible_acceptance'))
        or previous_plan.get('references')!=[] or new_plan.get('references')!=[]):
        raise ValueError('Preserve the real partial checkpoint without reusing any of it as new-candidate completion')
    checkpoints=m['original_checkpoints'];images=m['original_image_inventory']
    if len(checkpoints)!=15 or len(images)!=23:
        raise ValueError('The original fifteen checkpoints and twenty-three image facts must be retained')
    for row in checkpoints:
        archived=pin(row,'original partial checkpoint')
        actual=missing_receipt.parent/archived.name
        if access(actual).stat().st_size!=row['bytes'] or source_digest(actual)!=row['sha256']:
            raise ValueError('Actual original partial checkpoint changed after its immutable archive')
        pins[str(access(actual))]=row['sha256']
    if checkpoints[-1]['sha256']!=artifacts['phase_checkpoint']['sha256']:
        raise ValueError('The final original phase checkpoint must bind the raw 51-to-52 failure frontier')
    for row in images:
        actual=Path(row['path']).resolve()
        if (actual.parent!=missing_receipt.parent or actual.suffix!='.png'
            or access(actual).stat().st_size!=row['bytes'] or source_digest(actual)!=row['sha256']):
            raise ValueError('Original image inventory changed; image existence is not visual acceptance')
        pins[str(access(actual))]=row['sha256']
    def production(doc):
        rows=doc['production_pins'];mapping={str(Path(r['path']).resolve()):r for r in rows}
        if len(mapping)!=len(rows):raise ValueError('Duplicate production pin in owned-geometry render recovery')
        return mapping
    old_prod=production(previous_plan);new_prod=production(new_plan)
    tool=str(Path(__file__).resolve());tool_relative='tools/weapon_pipeline/package_frozen_client.py'
    old_test=previous_plan['source_pins'];new_test=new_plan['source_pins']
    if (set(old_prod)!=set(new_prod) or set(old_test)!=set(new_test) or m.get('source_pins')!=old_test
        or old_test.get(tool)!=artifacts['old_tool']['sha256'] or new_test.get(tool)!=source_digest(Path(tool))
        or old_test.get(tool)==new_test.get(tool) or any(pre['source_pins'].get(k)!=h for k,h in old_test.items())
        or {**packaged_receipt['test_sources'],**packaged_receipt['test_resources']}!={k:h for k,h in old_test.items() if k!=tool}):
        raise ValueError('R113 original input inventories or reviewed new tool binding differ')
    archive=m['source_archive']
    if (m.get('archive_source_completeness',{}).get('all_previous_test_sources_and_resources') is not True
        or m['archive_source_completeness'].get('previous_test_source_pins')!=38 or len(archive)!=156):
        raise ValueError('The canonical complete R113 source archive is required')
    for relative,row in archive.items():
        pin(row,'source archive '+relative);target=str((ROOT/relative).resolve())
        expected=old_prod[target]['sha256'] if target in old_prod else old_test.get(target)
        if expected!=row['sha256']:raise ValueError('R113 source archive disagrees with its old source pin: '+relative)
    if any(str(Path(k).resolve().relative_to(ROOT)).replace('\\','/') not in archive for k in old_test):
        raise ValueError('R113 old test/tool/resource pin is missing from the raw archive')
    pin(m['source_aggregate'],'R113 source aggregate');pin(m['resources_aggregate'],'R113 resource aggregate')
    repair_path=pin(new_plan['owned_geometry_render_repair'],'reviewed owned-geometry source repair')
    if source_digest(repair_path)!=repair_manifest_sha:
        raise ValueError('Only the frozen complete owned-geometry source lookup repair is admitted')
    repair=json.loads(access(repair_path).read_text(encoding='utf8'))
    rows=repair['files'];repairs={row['relative']:row for row in rows}
    if len(repairs)!=len(rows) or set(repairs)!=expected_repair_files:
        raise ValueError('Owned-geometry recovery production source allowlist differs from the frozen repair')
    permitted={tool}
    for relative,row in repairs.items():
        target=(ROOT/relative).resolve();key=str(target)
        if not target.is_relative_to(ROOT) or relative not in archive or key not in old_prod or key not in new_prod:
            raise ValueError('Owned-geometry repair must belong to the actual old source archive and old/new production pins')
        before_path=pin(archive[relative],relative+' actual old source')
        before=access(before_path).read_bytes();staged=Path(row['staged']).resolve()
        after=access(staged).read_bytes()
        pin(dict(path=str(staged),sha256=row['sha256'],bytes=len(after)),relative+' reviewed staged source')
        expected=before
        if not row.get('hunks'):raise ValueError('Owned-geometry repair requires its exact reviewed source hunks')
        for hunk in row['hunks']:
            old=hunk['before'].encode('utf8');new=hunk['after'].encode('utf8')
            if expected.count(old)!=1:raise ValueError('Owned-geometry original source hunk is no longer unique')
            expected=expected.replace(old,new,1)
        if (before==after or after!=expected or access(target).read_bytes()!=after
            or row['before_sha256']!=old_prod[key]['sha256'] or row['before_sha256']!=archive[relative]['sha256']
            or old_prod[key]['bytes']!=len(before) or new_prod[key]['sha256']!=row['sha256']
            or new_prod[key]['bytes']!=len(after) or ('bytes' in row and row['bytes']!=len(after))):
            raise ValueError('Owned-geometry repair must be exactly the reviewed old-to-new source bytes: '+relative)
        permitted.add(key)
    changed={k for k in old_prod if old_prod[k]!=new_prod[k]}
    if changed!=permitted or {k for k in old_test if old_test[k]!=new_test[k]}!={tool}:
        raise ValueError('Only the reviewed owned-geometry source repair and published packager tool may change')
    for k,row in new_prod.items():
        path=Path(k)
        if access(path).stat().st_size!=row['bytes'] or source_digest(path)!=row['sha256']:
            raise ValueError('Production input changed after the owned-geometry repair: '+k)
        pins[str(access(k))]=row['sha256']
    publication=new_plan['owned_geometry_render_tool_publication']
    pub_path=pin(publication,'actual packager publication');pub=json.loads(access(pub_path).read_text(encoding='utf8'))
    expected_file=dict(relative=tool_relative,before_sha256=artifacts['old_tool']['sha256'],sha256=source_digest(Path(tool)))
    files=pub.get('files',[])
    if (pub.get('production_written') is not True or len(files)!=1
        or {k:files[0].get(k) for k in expected_file}!=expected_file
        or ('bytes' in files[0] and files[0]['bytes']!=access(Path(tool)).stat().st_size)):
        raise ValueError('Owned-geometry render recovery requires the exact actual packager publication')
    stage_path=pin(pub['staging_manifest'],'external packager stage')
    stage=json.loads(access(stage_path).read_text(encoding='utf8'));stage_files=stage.get('files',[])
    if (len(stage_files)!=1 or stage_files[0].get('relative')!=tool_relative
        or stage_files[0].get('before_sha256')!=expected_file['before_sha256']
        or stage_files[0].get('sha256')!=expected_file['sha256'] or stage.get('production_written') is not False
        or stage_files[0].get('bytes')!=access(Path(tool)).stat().st_size):
        raise ValueError('Published packager differs from its reviewed external stage')
    staged=Path(stage_files[0]['staged']).resolve()
    if staged.is_relative_to(client_path) or access(staged).read_bytes()!=access(Path(tool)).read_bytes():
        raise ValueError('Published packager must preserve the reviewed staged LF bytes')
    pins[str(access(staged))]=expected_file['sha256'];pin(pub['production_apply'],'actual packager CAS apply receipt')
    fresh_path=Path(addon_preflight).resolve();fresh=json.loads(access(fresh_path).read_text(encoding='utf8'))
    fresh_plan_path=Path(fresh['feedback_plan']).resolve()
    expected_preflight_pins={**new_test,str(Path(candidate_path).resolve()):candidate_sha256,
        str(client_path/'launch.args'):artifacts['launch_args']['sha256'],str(fresh_plan_path):new_plan_sha256}
    if (fresh_path.is_relative_to(client_path) or fresh.get('exit_code')!=0 or fresh.get('source_drift')!=[]
        or fresh.get('candidate_sha256')!=candidate_sha256 or fresh.get('feedback_plan_sha256')!=new_plan_sha256
        or fresh.get('arc_integration') is not True or fresh.get('arc_lifecycle') is not False
        or fresh.get('selected_current_cases')!=5 or len(expected_preflight_pins)!=len(new_test)+3
        or Path(fresh['candidate']).resolve()!=Path(candidate_path).resolve()
        or fresh_plan_path.is_relative_to(client_path) or source_digest(fresh_plan_path)!=new_plan_sha256
        or json.loads(access(fresh_plan_path).read_text(encoding='utf8'))!=new_plan
        or fresh.get('source_pins')!=expected_preflight_pins
        or any(source_digest(Path(k))!=h for k,h in expected_preflight_pins.items())):
        raise ValueError('Owned-geometry render recovery requires a fresh addon preflight bound to every exact new input')
    addon=Path(fresh['addon']).resolve()
    if addon.is_relative_to(client_path) or source_digest(addon)!=fresh['addon_sha256']:
        raise ValueError('Fresh owned-geometry render recovery addon changed')
    pins.update({str(access(fresh_path)):source_digest(fresh_path),str(access(addon)):fresh['addon_sha256'],**{str(access(k)):h for k,h in expected_preflight_pins.items()}})
    return dict(kind=m['kind'],previous_candidate_sha256=old_candidate,new_candidate_sha256=candidate_sha256,
        previous_plan_sha256=old_plan_sha,failure_manifest_sha256=failure_sha,
        production_repair_manifest_sha256=repair_manifest_sha,production_repair_files=list(repairs),
        original_partial_checkpoint_sha256=artifacts['phase_checkpoint']['sha256'],
        original_partial_recorded_cases=m['partial_recorded_cases'],original_partial_recorded_features=m['partial_recorded_native_features'],
        new_candidate_requires_full_five_plus_nineteen_rerun=True,
        all_prior_cases_unverified=True,all_prior_features_unverified=True,real_case_results_fabricated=False,
        process_termination=m['process_termination']),pins


def check_arc_owned_socket_render_failure(*,manifest_path,client_path,expected_current,candidate_sha256,
        candidate_path,installed_sha256,previous_plan,previous_plan_sha256,new_plan,new_plan_sha256,
        packaged_receipt,missing_receipt,addon_preflight,previous_plan_path,arguments):
    """Retry the exact R114 owned-socket render crash while retaining all original partial evidence."""
    from datetime import datetime
    def access(value):
        # Keep ordinary canonical paths for containment and source-identity joins.
        # Only filesystem access/recheck keys need the Windows extended-path form.
        path=Path(value).absolute();raw=str(path);slash=chr(92);prefix=slash+slash+'?'+slash
        if os.name=='nt' and len(raw)>=248 and not raw.startswith(prefix):
            return Path(prefix+'UNC'+slash+raw[2:] if raw.startswith(slash+slash) else prefix+raw)
        return path
    def source_digest(value):
        return digest(access(value))
    client_path=Path(client_path).resolve();manifest_path=Path(manifest_path).resolve()
    failure_sha='98f52268bede6f1616d87cd2f22feaafbfa0678a9eaadb3bbb3dc1e9c40c4d65'
    old_candidate='8aca3fb386e2c0cb6ca0e806090c7e2cf8de54f117576dc31c7b02c301f30192'
    old_plan_sha='667fd6d2b808967b68711b74314de11505ff00e338622139936a51687c533a8c'
    repair_manifest_sha='2dd3dcf826876921f3a533d1b6a7bb49ae23fb3dfa57de1309a6c3a6d09ff4e5'
    expected_repair_files=set(['src/main/java/com/atlanticpho/destiny2mod/client/render/NativeFistsAllocationRoutes.java', 'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeFistsCompleteBindings.java', 'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeFistsWholeOwner.java'])
    if source_digest(manifest_path)!=failure_sha:raise ValueError('Use the canonical frozen R114 render failure manifest-v2')
    m=json.loads(access(manifest_path).read_text(encoding='utf8'))
    if (manifest_path.is_relative_to(client_path) or access(missing_receipt).exists() or access(missing_receipt.with_name('startup.json')).exists()
        or m.get('kind')!='arc_owned_socket_render_failure' or m.get('attempt')!=114
        or any(m.get(k) is not False for k in ('complete','all_logic_passed','visual_acceptance','audible_acceptance',
            'durable_case_results_available','real_case_results_fabricated'))
        or expected_current!=old_candidate or m.get('frozen_candidate_sha256')!=old_candidate
        or installed_sha256!=old_candidate or candidate_sha256==old_candidate
        or not re.fullmatch('[0-9a-f]{64}',candidate_sha256) or source_digest(candidate_path)!=candidate_sha256
        or previous_plan_sha256!=old_plan_sha or m.get('frozen_plan_sha256')!=old_plan_sha
        or Path(m['client']).resolve()!=client_path or Path(m['missing_receipt']).resolve()!=missing_receipt.resolve()
        or m.get('candidate_immutable_snapshot') is not True or addon_preflight is None):
        raise ValueError('Owned-socket render recovery requires the actual exited R114 render failure and a different candidate')
    cases=m['unverified_cases'];features=m['unverified_native_features']
    if len(cases)!=5 or len(set(cases))!=5 or len(features)!=19 or len(set(features))!=19:
        raise ValueError('The frozen R114 failure must leave all five cases and nineteen native features unverified')
    for doc,sha in ((previous_plan,old_candidate),(new_plan,candidate_sha256)):
        selected=doc.get('selected',{});actual=[c for values in selected.values() for c in values]
        if (doc.get('candidate_sha256')!=sha or doc.get('arc_integration') is not True or doc.get('arc_lifecycle') is not False
            or doc.get('selected_current_cases')!=5 or actual!=cases or doc.get('native_additional_features')!=features
            or any(doc.get(k) is not True for k in ('arc_native_visual_checks','arc_native_asset_checks','arc_native_pixel_checks',
                'arc_staff_source_pictures','all_logic_requires_all_planned_native_features'))
            or any(doc.get(k) is not False for k in ('arc_native_far_observer','solar_six_vfx','visual_acceptance','audible_acceptance'))):
            raise ValueError('Owned-socket render recovery retains the complete five-case, nineteen-feature observation scope')
    if (any(previous_plan.get(k)!=new_plan.get(k) for k in ('selected','goals','references','new_batch_scope','boundaries',
            'full_scope_material_review'))
        or new_plan.get('previous_owned_socket_render_failure')!={'plan_sha256':old_plan_sha,'manifest_sha256':failure_sha}
        or new_plan_sha256==old_plan_sha):
        raise ValueError('Owned-socket render recovery scope or prior-failure plan binding differs')
    pins={str(access(manifest_path)):failure_sha}
    def pin(row,label):
        path=Path(row['path']).resolve()
        if (path.is_relative_to(client_path) or access(path).stat().st_size!=row['bytes'] or source_digest(path)!=row['sha256']):
            raise ValueError('Frozen owned-socket render recovery input changed: '+label)
        pins[str(access(path))]=row['sha256'];return path
    artifacts=m['artifacts']
    if set(artifacts)!={'crash','stdout','stderr','process_exit','launch_record','prelaunch','preflight',
            'packaged_receipt','launch_args','local_plan','plan_source','old_tool','addon','candidate','phase_checkpoint'}:
        raise ValueError('R114 original artifact inventory differs')
    for key,row in artifacts.items():pin(row,key)
    read=lambda key:json.loads(access(Path(artifacts[key]['path'])).read_text(encoding='utf-8-sig'))
    launch=read('launch_record');exited=read('process_exit');pre=read('preflight');prelaunch=read('prelaunch')
    if (launch.get('pid')!=27924 or exited.get('pid')!=launch['pid'] or exited.get('actual_process_exit_code')!=4294967295
        or datetime.fromisoformat(exited['ended_at'])<=datetime.fromisoformat(launch['launched_at'])
        or m.get('process_termination')!={'actual_process_exit_code':4294967295,'pid':launch['pid'],'forced':False}
        or launch.get('new_client_created') is not False or launch.get('user_mods_changed') is not False
        or launch.get('candidate_sha256')!=old_candidate or launch.get('plan_sha256')!=old_plan_sha
        or Path(launch['feedback_output']).resolve()!=missing_receipt.parent.resolve()
        or pre.get('exit_code')!=0 or pre.get('source_drift')!=[] or pre.get('candidate_sha256')!=old_candidate
        or pre.get('feedback_plan_sha256')!=old_plan_sha or pre.get('arc_integration') is not True
        or pre.get('arc_lifecycle') is not False or pre.get('selected_current_cases')!=5
        or pre.get('addon_sha256')!=artifacts['addon']['sha256']
        or prelaunch.get('source_drift')!=[] or prelaunch.get('candidate_sha256')!=old_candidate
        or prelaunch.get('plan_sha256')!=old_plan_sha or prelaunch.get('launch_args_sha256')!=artifacts['launch_args']['sha256']
        or prelaunch.get('new_client_created') is not False
        or any(artifacts[k]['sha256']!=old_plan_sha or read(k)!=previous_plan for k in ('local_plan','plan_source'))
        or source_digest(previous_plan_path)!=old_plan_sha or artifacts['candidate']['sha256']!=old_candidate
        or read('packaged_receipt')!=packaged_receipt or packaged_receipt.get('feedback_plan_sha256')!=old_plan_sha
        or packaged_receipt.get('sha256')!=old_candidate or packaged_receipt.get('installed_copy_sha256')!=old_candidate
        or packaged_receipt.get('continuation_attempt')!=114 or packaged_receipt.get('selected_current_cases')!=5
        or artifacts['packaged_receipt']['sha256']!=source_digest(client_path/'packaged-launch-receipt.json')
        or artifacts['launch_args']['sha256']!=source_digest(client_path/'launch.args')
        or artifacts['addon']['sha256']!=source_digest(client_path/'mods/feedback-validation-only.jar')):
        raise ValueError('R114 archive no longer matches the actual failed installed run')
    def argument(name):
        values=[line.split('=',1)[1] for line in arguments if line.startswith('-Ddestiny2mod.'+name+'=')]
        if len(values)!=1:raise ValueError('R114 launch argument differs: '+name)
        return values[0]
    if (argument('guardianFeedbackCandidate')!=old_candidate or argument('guardianFeedbackPlanSha256')!=old_plan_sha
        or Path(argument('guardianFeedbackPlan')).resolve()!=Path(previous_plan_path).resolve()
        or Path(argument('guardianFeedbackOutput')).resolve()!=missing_receipt.parent.resolve()
        or Path(argument('arcIntegrationEvidence')).resolve()!=missing_receipt.parent.resolve()
        or any(argument(k)!=v for k,v in {'guardianFeedbackBatch':'false','arcIntegrationClientSmoke':'true',
            'arcLifecycleClientSmoke':'false','arcNativeVisualChecks':'true','arcNativeAssetChecks':'true',
            'arcNativePixelChecks':'true','arcNativeFarObserver':'false','arcStaffSourcePictures':'true'}.items())):
        raise ValueError('R114 launch scope differs')
    stdout=access(Path(artifacts['stdout']['path'])).read_text(encoding='utf-8-sig')
    crash=access(Path(artifacts['crash']['path'])).read_text(encoding='utf-8-sig')
    error='java.lang.IllegalStateException: Unclosed actual source model socket D477036D'
    frames=('NativeFistsCompleteBindings.namedSocket(NativeFistsCompleteBindings.java:127)',
        'NativeFistsWholeOwner$Phase.bindSocket(NativeFistsWholeOwner.java:283)',
        'NativeSolarRoutes.rebindSockets(NativeSolarRoutes.java:77)',
        'NativeSolarRoutes.<init>(NativeSolarRoutes.java:69)',
        'NativeFistsAllocationRoutes.route(NativeFistsAllocationRoutes.java:27)',
        'NativeFistsWholeOwner$Phase.particlePoses(NativeFistsWholeOwner.java:267)')
    if any(error not in text or any(frame not in text for frame in frames) for text in (stdout,crash)):
        raise ValueError('Only the actual D477036D unclosed source-model socket render crash is admitted')
    partial=read('phase_checkpoint')
    recorded_cases=['storms_edge_three_real_F_throws','arc_staff_C_disorienting_selection']
    recorded_features=['arc_staff_native_seven_attack_clips']
    if (m.get('world_entered') is not True or m.get('original_partial_checkpoint_is_not_final_acceptance') is not True
        or m.get('partial_recorded_cases')!=recorded_cases or m.get('partial_recorded_native_features')!=recorded_features
        or partial.get('schema')!=1 or partial.get('status')!='in_progress_phase_checkpoint'
        or partial.get('frozen_candidate_sha256')!=old_candidate or partial.get('frozen_plan_sha256')!=old_plan_sha
        or partial.get('from_phase')!=51 or partial.get('next_phase')!=52
        or partial.get('cases')!=recorded_cases or partial.get('completed_native_features')!=recorded_features
        or partial.get('failed_cases')!=[] or partial.get('failed_native_features')!=[]
        or any(partial.get(k) is not False for k in ('complete','all_logic_passed','visual_acceptance','audible_acceptance'))
        or previous_plan.get('references')!=[] or new_plan.get('references')!=[]):
        raise ValueError('Preserve the real partial checkpoint without reusing any of it as new-candidate completion')
    checkpoints=m['original_checkpoints'];images=m['original_image_inventory']
    if len(checkpoints)!=15 or len(images)!=23:
        raise ValueError('The original fifteen checkpoints and twenty-three image facts must be retained')
    for row in checkpoints:
        archived=pin(row,'original partial checkpoint')
        actual=missing_receipt.parent/archived.name
        if access(actual).stat().st_size!=row['bytes'] or source_digest(actual)!=row['sha256']:
            raise ValueError('Actual original partial checkpoint changed after its immutable archive')
        pins[str(access(actual))]=row['sha256']
    if checkpoints[-1]['sha256']!=artifacts['phase_checkpoint']['sha256']:
        raise ValueError('The final original phase checkpoint must bind the raw 51-to-52 failure frontier')
    for row in images:
        actual=Path(row['path']).resolve()
        if (actual.parent!=missing_receipt.parent or actual.suffix!='.png'
            or access(actual).stat().st_size!=row['bytes'] or source_digest(actual)!=row['sha256']):
            raise ValueError('Original image inventory changed; image existence is not visual acceptance')
        pins[str(access(actual))]=row['sha256']
    def production(doc):
        rows=doc['production_pins'];mapping={str(Path(r['path']).resolve()):r for r in rows}
        if len(mapping)!=len(rows):raise ValueError('Duplicate production pin in owned-socket render recovery')
        return mapping
    old_prod=production(previous_plan);new_prod=production(new_plan)
    tool=str(Path(__file__).resolve());tool_relative='tools/weapon_pipeline/package_frozen_client.py'
    old_test=previous_plan['source_pins'];new_test=new_plan['source_pins']
    if (set(old_prod)!=set(new_prod) or set(old_test)!=set(new_test) or m.get('source_pins')!=old_test
        or old_test.get(tool)!=artifacts['old_tool']['sha256'] or new_test.get(tool)!=source_digest(Path(tool))
        or old_test.get(tool)==new_test.get(tool) or any(pre['source_pins'].get(k)!=h for k,h in old_test.items())
        or {**packaged_receipt['test_sources'],**packaged_receipt['test_resources']}!={k:h for k,h in old_test.items() if k!=tool}):
        raise ValueError('R114 original input inventories or reviewed new tool binding differ')
    archive=m['source_archive']
    if (m.get('archive_source_completeness',{}).get('all_previous_test_sources_and_resources') is not True
        or m['archive_source_completeness'].get('previous_test_source_pins')!=38 or len(archive)!=156):
        raise ValueError('The canonical complete R114 source archive is required')
    for relative,row in archive.items():
        pin(row,'source archive '+relative);target=str((ROOT/relative).resolve())
        expected=old_prod[target]['sha256'] if target in old_prod else old_test.get(target)
        if expected!=row['sha256']:raise ValueError('R114 source archive disagrees with its old source pin: '+relative)
    if any(str(Path(k).resolve().relative_to(ROOT)).replace('\\','/') not in archive for k in old_test):
        raise ValueError('R114 old test/tool/resource pin is missing from the raw archive')
    pin(m['source_aggregate'],'R114 source aggregate');pin(m['resources_aggregate'],'R114 resource aggregate')
    repair_path=pin(new_plan['owned_socket_render_repair'],'reviewed owned-socket source repair')
    if source_digest(repair_path)!=repair_manifest_sha:
        raise ValueError('Only the frozen complete owned-socket source lookup repair is admitted')
    repair=json.loads(access(repair_path).read_text(encoding='utf8'))
    rows=repair['files'];repairs={row['relative']:row for row in rows}
    if len(repairs)!=len(rows) or set(repairs)!=expected_repair_files:
        raise ValueError('Owned-socket recovery production source allowlist differs from the frozen repair')
    permitted={tool}
    for relative,row in repairs.items():
        target=(ROOT/relative).resolve();key=str(target)
        if not target.is_relative_to(ROOT) or relative not in archive or key not in old_prod or key not in new_prod:
            raise ValueError('Owned-socket repair must belong to the actual old source archive and old/new production pins')
        before_path=pin(archive[relative],relative+' actual old source')
        before=access(before_path).read_bytes();staged=Path(row['staged']).resolve()
        after=access(staged).read_bytes()
        pin(dict(path=str(staged),sha256=row['sha256'],bytes=len(after)),relative+' reviewed staged source')
        expected=before
        if not row.get('hunks'):raise ValueError('Owned-socket repair requires its exact reviewed source hunks')
        for hunk in row['hunks']:
            old=hunk['before'].encode('utf8');new=hunk['after'].encode('utf8')
            if expected.count(old)!=1:raise ValueError('Owned-socket original source hunk is no longer unique')
            expected=expected.replace(old,new,1)
        if (before==after or after!=expected or access(target).read_bytes()!=after
            or row['before_sha256']!=old_prod[key]['sha256'] or row['before_sha256']!=archive[relative]['sha256']
            or old_prod[key]['bytes']!=len(before) or new_prod[key]['sha256']!=row['sha256']
            or new_prod[key]['bytes']!=len(after) or ('bytes' in row and row['bytes']!=len(after))):
            raise ValueError('Owned-socket repair must be exactly the reviewed old-to-new source bytes: '+relative)
        permitted.add(key)
    changed={k for k in old_prod if old_prod[k]!=new_prod[k]}
    if changed!=permitted or {k for k in old_test if old_test[k]!=new_test[k]}!={tool}:
        raise ValueError('Only the reviewed owned-socket source repair and published packager tool may change')
    for k,row in new_prod.items():
        path=Path(k)
        if access(path).stat().st_size!=row['bytes'] or source_digest(path)!=row['sha256']:
            raise ValueError('Production input changed after the owned-socket repair: '+k)
        pins[str(access(k))]=row['sha256']
    publication=new_plan['owned_socket_render_tool_publication']
    pub_path=pin(publication,'actual packager publication');pub=json.loads(access(pub_path).read_text(encoding='utf8'))
    expected_file=dict(relative=tool_relative,before_sha256=artifacts['old_tool']['sha256'],sha256=source_digest(Path(tool)))
    files=pub.get('files',[])
    if (pub.get('production_written') is not True or len(files)!=1
        or {k:files[0].get(k) for k in expected_file}!=expected_file
        or ('bytes' in files[0] and files[0]['bytes']!=access(Path(tool)).stat().st_size)):
        raise ValueError('Owned-socket render recovery requires the exact actual packager publication')
    stage_path=pin(pub['staging_manifest'],'external packager stage')
    stage=json.loads(access(stage_path).read_text(encoding='utf8'));stage_files=stage.get('files',[])
    if (len(stage_files)!=1 or stage_files[0].get('relative')!=tool_relative
        or stage_files[0].get('before_sha256')!=expected_file['before_sha256']
        or stage_files[0].get('sha256')!=expected_file['sha256'] or stage.get('production_written') is not False
        or stage_files[0].get('bytes')!=access(Path(tool)).stat().st_size):
        raise ValueError('Published packager differs from its reviewed external stage')
    staged=Path(stage_files[0]['staged']).resolve()
    if staged.is_relative_to(client_path) or access(staged).read_bytes()!=access(Path(tool)).read_bytes():
        raise ValueError('Published packager must preserve the reviewed staged LF bytes')
    pins[str(access(staged))]=expected_file['sha256'];pin(pub['production_apply'],'actual packager CAS apply receipt')
    fresh_path=Path(addon_preflight).resolve();fresh=json.loads(access(fresh_path).read_text(encoding='utf8'))
    fresh_plan_path=Path(fresh['feedback_plan']).resolve()
    expected_preflight_pins={**new_test,str(Path(candidate_path).resolve()):candidate_sha256,
        str(client_path/'launch.args'):artifacts['launch_args']['sha256'],str(fresh_plan_path):new_plan_sha256}
    if (fresh_path.is_relative_to(client_path) or fresh.get('exit_code')!=0 or fresh.get('source_drift')!=[]
        or fresh.get('candidate_sha256')!=candidate_sha256 or fresh.get('feedback_plan_sha256')!=new_plan_sha256
        or fresh.get('arc_integration') is not True or fresh.get('arc_lifecycle') is not False
        or fresh.get('selected_current_cases')!=5 or len(expected_preflight_pins)!=len(new_test)+3
        or Path(fresh['candidate']).resolve()!=Path(candidate_path).resolve()
        or fresh_plan_path.is_relative_to(client_path) or source_digest(fresh_plan_path)!=new_plan_sha256
        or json.loads(access(fresh_plan_path).read_text(encoding='utf8'))!=new_plan
        or fresh.get('source_pins')!=expected_preflight_pins
        or any(source_digest(Path(k))!=h for k,h in expected_preflight_pins.items())):
        raise ValueError('Owned-socket render recovery requires a fresh addon preflight bound to every exact new input')
    addon=Path(fresh['addon']).resolve()
    if addon.is_relative_to(client_path) or source_digest(addon)!=fresh['addon_sha256']:
        raise ValueError('Fresh owned-socket render recovery addon changed')
    pins.update({str(access(fresh_path)):source_digest(fresh_path),str(access(addon)):fresh['addon_sha256'],**{str(access(k)):h for k,h in expected_preflight_pins.items()}})
    return dict(kind=m['kind'],previous_candidate_sha256=old_candidate,new_candidate_sha256=candidate_sha256,
        previous_plan_sha256=old_plan_sha,failure_manifest_sha256=failure_sha,
        production_repair_manifest_sha256=repair_manifest_sha,production_repair_files=list(repairs),
        original_partial_checkpoint_sha256=artifacts['phase_checkpoint']['sha256'],
        original_partial_recorded_cases=m['partial_recorded_cases'],original_partial_recorded_features=m['partial_recorded_native_features'],
        new_candidate_requires_full_five_plus_nineteen_rerun=True,
        all_prior_cases_unverified=True,all_prior_features_unverified=True,real_case_results_fabricated=False,
        process_termination=m['process_termination']),pins


def check_arc_owned_tfx_render_failure(*,manifest_path,client_path,expected_current,candidate_sha256,
        candidate_path,installed_sha256,previous_plan,previous_plan_sha256,new_plan,new_plan_sha256,
        packaged_receipt,missing_receipt,addon_preflight,previous_plan_path,arguments):
    """Retry the exact R115 owned-TFX render crash while retaining all original partial evidence."""
    from datetime import datetime
    def access(value):
        # Keep ordinary canonical paths for containment and source-identity joins.
        # Only filesystem access/recheck keys need the Windows extended-path form.
        path=Path(value).absolute();raw=str(path);slash=chr(92);prefix=slash+slash+'?'+slash
        if os.name=='nt' and len(raw)>=248 and not raw.startswith(prefix):
            return Path(prefix+'UNC'+slash+raw[2:] if raw.startswith(slash+slash) else prefix+raw)
        return path
    def source_digest(value):
        return digest(access(value))
    client_path=Path(client_path).resolve();manifest_path=Path(manifest_path).resolve()
    failure_sha='b1ae487f3aff52f955048fedd70f6904def294c0ec1763cf46a3a4e60f3b938d'
    old_candidate='783baa1ee819ac8ba63781e73e2bc037b787dec0da1c78662cc1e3023e61bac1'
    old_plan_sha='391a6c2dc6a467bfa9bfa979b64d88ddc56a634e87226e605264e1dc61048845'
    repair_manifest_sha='0258a3a6056498ee9489ae2558a9f5d8b0a83b046b67ac51789bd8d3fcc5d29b'
    expected_repair_files=set(['src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarTfxOperations.java', 'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarSourceTfx.java', 'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarTfxGradient.java'])
    expected_unplanned_files=set(['src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarSourceTfx.java', 'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarOriginalMath.java', 'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarFloatMath.java', 'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarTfxGradient.java'])
    if source_digest(manifest_path)!=failure_sha:raise ValueError('Use the canonical frozen R115 render failure manifest-v2')
    m=json.loads(access(manifest_path).read_text(encoding='utf8'))
    if (manifest_path.is_relative_to(client_path) or access(missing_receipt).exists() or access(missing_receipt.with_name('startup.json')).exists()
        or m.get('kind')!='arc_owned_tfx_render_failure' or m.get('attempt')!=115
        or any(m.get(k) is not False for k in ('complete','all_logic_passed','visual_acceptance','audible_acceptance',
            'durable_case_results_available','real_case_results_fabricated'))
        or expected_current!=old_candidate or m.get('frozen_candidate_sha256')!=old_candidate
        or installed_sha256!=old_candidate or candidate_sha256==old_candidate
        or not re.fullmatch('[0-9a-f]{64}',candidate_sha256) or source_digest(candidate_path)!=candidate_sha256
        or previous_plan_sha256!=old_plan_sha or m.get('frozen_plan_sha256')!=old_plan_sha
        or Path(m['client']).resolve()!=client_path or Path(m['missing_receipt']).resolve()!=missing_receipt.resolve()
        or m.get('candidate_immutable_snapshot') is not True or addon_preflight is None):
        raise ValueError('Owned-TFX render recovery requires the actual exited R115 render failure and a different candidate')
    cases=m['unverified_cases'];features=m['unverified_native_features']
    if len(cases)!=5 or len(set(cases))!=5 or len(features)!=19 or len(set(features))!=19:
        raise ValueError('The frozen R115 failure must leave all five cases and nineteen native features unverified')
    for doc,sha in ((previous_plan,old_candidate),(new_plan,candidate_sha256)):
        selected=doc.get('selected',{});actual=[c for values in selected.values() for c in values]
        if (doc.get('candidate_sha256')!=sha or doc.get('arc_integration') is not True or doc.get('arc_lifecycle') is not False
            or doc.get('selected_current_cases')!=5 or actual!=cases or doc.get('native_additional_features')!=features
            or any(doc.get(k) is not True for k in ('arc_native_visual_checks','arc_native_asset_checks','arc_native_pixel_checks',
                'arc_staff_source_pictures','all_logic_requires_all_planned_native_features'))
            or any(doc.get(k) is not False for k in ('arc_native_far_observer','solar_six_vfx','visual_acceptance','audible_acceptance'))):
            raise ValueError('Owned-TFX render recovery retains the complete five-case, nineteen-feature observation scope')
    if (any(previous_plan.get(k)!=new_plan.get(k) for k in ('selected','goals','references','new_batch_scope','boundaries',
            'full_scope_material_review'))
        or new_plan.get('previous_owned_tfx_render_failure')!={'plan_sha256':old_plan_sha,'manifest_sha256':failure_sha}
        or new_plan_sha256==old_plan_sha):
        raise ValueError('Owned-TFX render recovery scope or prior-failure plan binding differs')
    pins={str(access(manifest_path)):failure_sha}
    def pin(row,label):
        path=Path(row['path']).resolve()
        if (path.is_relative_to(client_path) or access(path).stat().st_size!=row['bytes'] or source_digest(path)!=row['sha256']):
            raise ValueError('Frozen owned-TFX render recovery input changed: '+label)
        pins[str(access(path))]=row['sha256'];return path
    artifacts=m['artifacts']
    if set(artifacts)!={'crash','stdout','stderr','process_exit','launch_record','prelaunch','preflight',
            'packaged_receipt','launch_args','local_plan','plan_source','old_tool','addon','candidate','phase_checkpoint'}:
        raise ValueError('R115 original artifact inventory differs')
    for key,row in artifacts.items():pin(row,key)
    read=lambda key:json.loads(access(Path(artifacts[key]['path'])).read_text(encoding='utf-8-sig'))
    launch=read('launch_record');exited=read('process_exit');pre=read('preflight');prelaunch=read('prelaunch')
    if (launch.get('pid')!=8512 or exited.get('pid')!=launch['pid'] or exited.get('actual_process_exit_code')!=4294967295
        or datetime.fromisoformat(exited['ended_at'])<=datetime.fromisoformat(launch['launched_at'])
        or m.get('process_termination')!={'actual_process_exit_code':4294967295,'pid':launch['pid'],'forced':False}
        or launch.get('new_client_created') is not False or launch.get('user_mods_changed') is not False
        or launch.get('candidate_sha256')!=old_candidate or launch.get('plan_sha256')!=old_plan_sha
        or Path(launch['feedback_output']).resolve()!=missing_receipt.parent.resolve()
        or pre.get('exit_code')!=0 or pre.get('source_drift')!=[] or pre.get('candidate_sha256')!=old_candidate
        or pre.get('feedback_plan_sha256')!=old_plan_sha or pre.get('arc_integration') is not True
        or pre.get('arc_lifecycle') is not False or pre.get('selected_current_cases')!=5
        or pre.get('addon_sha256')!=artifacts['addon']['sha256']
        or prelaunch.get('source_drift')!=[] or prelaunch.get('candidate_sha256')!=old_candidate
        or prelaunch.get('plan_sha256')!=old_plan_sha or prelaunch.get('launch_args_sha256')!=artifacts['launch_args']['sha256']
        or prelaunch.get('new_client_created') is not False
        or any(artifacts[k]['sha256']!=old_plan_sha or read(k)!=previous_plan for k in ('local_plan','plan_source'))
        or source_digest(previous_plan_path)!=old_plan_sha or artifacts['candidate']['sha256']!=old_candidate
        or read('packaged_receipt')!=packaged_receipt or packaged_receipt.get('feedback_plan_sha256')!=old_plan_sha
        or packaged_receipt.get('sha256')!=old_candidate or packaged_receipt.get('installed_copy_sha256')!=old_candidate
        or packaged_receipt.get('continuation_attempt')!=115 or packaged_receipt.get('selected_current_cases')!=5
        or artifacts['packaged_receipt']['sha256']!=source_digest(client_path/'packaged-launch-receipt.json')
        or artifacts['launch_args']['sha256']!=source_digest(client_path/'launch.args')
        or artifacts['addon']['sha256']!=source_digest(client_path/'mods/feedback-validation-only.jar')):
        raise ValueError('R115 archive no longer matches the actual failed installed run')
    def argument(name):
        values=[line.split('=',1)[1] for line in arguments if line.startswith('-Ddestiny2mod.'+name+'=')]
        if len(values)!=1:raise ValueError('R115 launch argument differs: '+name)
        return values[0]
    if (argument('guardianFeedbackCandidate')!=old_candidate or argument('guardianFeedbackPlanSha256')!=old_plan_sha
        or Path(argument('guardianFeedbackPlan')).resolve()!=Path(previous_plan_path).resolve()
        or Path(argument('guardianFeedbackOutput')).resolve()!=missing_receipt.parent.resolve()
        or Path(argument('arcIntegrationEvidence')).resolve()!=missing_receipt.parent.resolve()
        or any(argument(k)!=v for k,v in {'guardianFeedbackBatch':'false','arcIntegrationClientSmoke':'true',
            'arcLifecycleClientSmoke':'false','arcNativeVisualChecks':'true','arcNativeAssetChecks':'true',
            'arcNativePixelChecks':'true','arcNativeFarObserver':'false','arcStaffSourcePictures':'true'}.items())):
        raise ValueError('R115 launch scope differs')
    stdout=access(Path(artifacts['stdout']['path'])).read_text(encoding='utf-8-sig')
    crash=access(Path(artifacts['crash']['path'])).read_text(encoding='utf-8-sig')
    error='java.lang.IllegalArgumentException: Untranslated source unary: indexed_random'
    frames=('NativeSolarSourceTfx.expression(NativeSolarSourceTfx.java:99)',
        'NativeSolarSourceTfx.expression(NativeSolarSourceTfx.java:71)',
        'NativeSolarSourceTfx.expression(NativeSolarSourceTfx.java:108)',
        'NativeSolarSourceTfx.expression(NativeSolarSourceTfx.java:109)',
        'NativeSolarSourceTfx.bind(NativeSolarSourceTfx.java:37)',
        'NativeSolarOwnedMaterialBindings.bindActual(NativeSolarOwnedMaterialBindings.java:113)',
        'NativeSolarMcSourcePass.bind(NativeSolarMcSourcePass.java:60)',
        'NativeSolarMcMeshRenderer.posedSurfaceSource(NativeSolarMcMeshRenderer.java:806)',
        'NativeSolarMcRenderer$Session.render(NativeSolarMcRenderer.java:1048)')
    if any(error not in text or any(frame not in text for frame in frames) for text in (stdout,crash)):
        raise ValueError('Only the actual untranslated indexed_random body-material render crash is admitted')
    partial=read('phase_checkpoint')
    recorded_cases=['storms_edge_three_real_F_throws','arc_staff_C_disorienting_selection']
    recorded_features=['arc_staff_native_seven_attack_clips']
    if (m.get('world_entered') is not True or m.get('original_partial_checkpoint_is_not_final_acceptance') is not True
        or m.get('partial_recorded_cases')!=recorded_cases or m.get('partial_recorded_native_features')!=recorded_features
        or partial.get('schema')!=1 or partial.get('status')!='in_progress_phase_checkpoint'
        or partial.get('frozen_candidate_sha256')!=old_candidate or partial.get('frozen_plan_sha256')!=old_plan_sha
        or partial.get('from_phase')!=51 or partial.get('next_phase')!=52
        or partial.get('cases')!=recorded_cases or partial.get('completed_native_features')!=recorded_features
        or partial.get('failed_cases')!=[] or partial.get('failed_native_features')!=[]
        or any(partial.get(k) is not False for k in ('complete','all_logic_passed','visual_acceptance','audible_acceptance'))
        or previous_plan.get('references')!=[] or new_plan.get('references')!=[]):
        raise ValueError('Preserve the real partial checkpoint without reusing any of it as new-candidate completion')
    checkpoints=m['original_checkpoints'];images=m['original_image_inventory']
    if len(checkpoints)!=15 or len(images)!=24:
        raise ValueError('The original fifteen checkpoints and twenty-four image facts must be retained')
    for row in checkpoints:
        archived=pin(row,'original partial checkpoint')
        actual=missing_receipt.parent/archived.name
        if access(actual).stat().st_size!=row['bytes'] or source_digest(actual)!=row['sha256']:
            raise ValueError('Actual original partial checkpoint changed after its immutable archive')
        pins[str(access(actual))]=row['sha256']
    if checkpoints[-1]['sha256']!=artifacts['phase_checkpoint']['sha256']:
        raise ValueError('The final original phase checkpoint must bind the raw 51-to-52 failure frontier')
    for row in images:
        actual=Path(row['path']).resolve()
        if (actual.parent!=missing_receipt.parent or actual.suffix!='.png'
            or access(actual).stat().st_size!=row['bytes'] or source_digest(actual)!=row['sha256']):
            raise ValueError('Original image inventory changed; image existence is not visual acceptance')
        pins[str(access(actual))]=row['sha256']
    def production(doc):
        rows=doc['production_pins'];mapping={str(Path(r['path']).resolve()):r for r in rows}
        if len(mapping)!=len(rows):raise ValueError('Duplicate production pin in owned-TFX render recovery')
        return mapping
    old_prod=production(previous_plan);new_prod=production(new_plan)
    tool=str(Path(__file__).resolve());tool_relative='tools/weapon_pipeline/package_frozen_client.py'
    old_test=previous_plan['source_pins'];new_test=new_plan['source_pins']
    if (set(old_test)!=set(new_test) or m.get('source_pins')!=old_test
        or old_test.get(tool)!=artifacts['old_tool']['sha256'] or new_test.get(tool)!=source_digest(Path(tool))
        or old_test.get(tool)==new_test.get(tool) or any(pre['source_pins'].get(k)!=h for k,h in old_test.items())
        or {**packaged_receipt['test_sources'],**packaged_receipt['test_resources']}!={k:h for k,h in old_test.items() if k!=tool}):
        raise ValueError('R115 original input inventories or reviewed new tool binding differ')
    archive=m['source_archive']
    if (m.get('archive_source_completeness',{}).get('all_previous_test_sources_and_resources') is not True
        or m['archive_source_completeness'].get('previous_test_source_pins')!=38 or len(archive)!=156):
        raise ValueError('The canonical complete R115 source archive is required')
    for relative,row in archive.items():
        pin(row,'source archive '+relative);target=str((ROOT/relative).resolve())
        expected=old_prod[target]['sha256'] if target in old_prod else old_test.get(target)
        if expected!=row['sha256']:raise ValueError('R115 source archive disagrees with its old source pin: '+relative)
    if any(str(Path(k).resolve().relative_to(ROOT)).replace('\\','/') not in archive for k in old_test):
        raise ValueError('R115 old test/tool/resource pin is missing from the raw archive')
    pin(m['source_aggregate'],'R115 source aggregate');pin(m['resources_aggregate'],'R115 resource aggregate')
    unplanned=m['unplanned_source_before']
    if set(unplanned)!=expected_unplanned_files:
        raise ValueError('Only the four actually captured, previously unpinned TFX/math sources may be added to plan pins')
    unplanned_keys={str((ROOT/relative).resolve()) for relative in unplanned}
    if set(new_prod)!=set(old_prod)|unplanned_keys or set(old_prod)&unplanned_keys:
        raise ValueError('New production pins must add exactly the four explicitly unplanned source dependencies')
    with zipfile.ZipFile(access(artifacts['candidate']['path'])) as old_jar:
        for relative,row in unplanned.items():
            key=str((ROOT/relative).resolve())
            if (row.get('previously_plan_pinned') is not False or Path(row['actual_source_path']).resolve()!=Path(key)
                or key in old_test or relative in archive):
                raise ValueError('A captured unplanned source must never be retroactively treated as an original plan input')
            before_path=pin(row['source_before'],relative+' actual captured source-before')
            class_row=row['old_candidate_class'];pin(class_row,relative+' actual original candidate class')
            expected_entry=relative.removeprefix('src/main/java/').removesuffix('.java')+'.class'
            if class_row['entry']!=expected_entry or old_jar.namelist().count(expected_entry)!=1:
                raise ValueError('Previously unpinned source must bind the exact original candidate class entry')
            original_class=old_jar.read(expected_entry)
            if (len(original_class)!=class_row['bytes']
                or hashlib.sha256(original_class).hexdigest()!=class_row['sha256']
                or access(Path(class_row['path'])).read_bytes()!=original_class):
                raise ValueError('Original candidate class differs from its independently frozen unplanned-source evidence')
    repair_path=pin(new_plan['owned_tfx_render_repair'],'reviewed complete TFX operator repair')
    if source_digest(repair_path)!=repair_manifest_sha:
        raise ValueError('Only the frozen complete TFX operator closure repair is admitted')
    repair=json.loads(access(repair_path).read_text(encoding='utf8'))
    rows=repair['files'];repairs={row['relative']:row for row in rows}
    if len(repairs)!=len(rows) or set(repairs)!=expected_repair_files:
        raise ValueError('TFX recovery source changes differ from the reviewed complete operator repair')
    for relative,row in repairs.items():
        target=(ROOT/relative).resolve();key=str(target)
        if relative in unplanned:
            before_row=unplanned[relative]['source_before']
        elif relative in archive and key in old_prod:
            before_row=archive[relative]
            if before_row['sha256']!=old_prod[key]['sha256'] or before_row['bytes']!=old_prod[key]['bytes']:
                raise ValueError('The previously pinned TFX operation source must retain its actual old plan/archive binding')
        else:
            raise ValueError('TFX repair source is neither a captured unplanned dependency nor the frozen original plan/archive source')
        before_path=pin(before_row,relative+' actual original source');before=access(before_path).read_bytes()
        staged=Path(row['staged']).resolve();after=access(staged).read_bytes()
        pin(dict(path=str(staged),sha256=row['sha256'],bytes=len(after)),relative+' reviewed staged source')
        expected=before
        if not row.get('hunks'):raise ValueError('The TFX source repair requires its exact reviewed source hunks')
        for hunk in row['hunks']:
            old=hunk['before'].encode('utf8');new=hunk['after'].encode('utf8')
            if expected.count(old)!=1:raise ValueError('The original TFX source hunk is no longer unique')
            expected=expected.replace(old,new,1)
        if (before==after or after!=expected or access(target).read_bytes()!=after
            or row['before_sha256']!=before_row['sha256'] or new_prod[key]['sha256']!=row['sha256']
            or new_prod[key]['bytes']!=len(after) or ('bytes' in row and row['bytes']!=len(after))):
            raise ValueError('TFX repair must exactly replay the actual captured unplanned source-before bytes: '+relative)
    for relative,row in unplanned.items():
        if relative not in repairs:
            key=str((ROOT/relative).resolve());before=row['source_before']
            if new_prod[key]['sha256']!=before['sha256'] or new_prod[key]['bytes']!=before['bytes']:
                raise ValueError('An unmodified newly pinned math dependency must retain its captured original bytes')
    expected_changed_old={tool}|{str((ROOT/relative).resolve()) for relative in repairs if str((ROOT/relative).resolve()) in old_prod}
    if ({k for k in old_prod if old_prod[k]!=new_prod[k]}!=expected_changed_old
        or {k for k in old_test if old_test[k]!=new_test[k]}!={tool}):
        raise ValueError('Previously pinned inputs may change only for the reviewed TFX operation source and published packager')
    for k,row in new_prod.items():
        path=Path(k)
        if access(path).stat().st_size!=row['bytes'] or source_digest(path)!=row['sha256']:
            raise ValueError('Production input changed after the reviewed TFX operator repair: '+k)
        pins[str(access(k))]=row['sha256']
    publication=new_plan['owned_tfx_render_tool_publication']
    pub_path=pin(publication,'actual packager publication');pub=json.loads(access(pub_path).read_text(encoding='utf8'))
    expected_file=dict(relative=tool_relative,before_sha256=artifacts['old_tool']['sha256'],sha256=source_digest(Path(tool)))
    files=pub.get('files',[])
    if (pub.get('production_written') is not True or len(files)!=1
        or {k:files[0].get(k) for k in expected_file}!=expected_file
        or ('bytes' in files[0] and files[0]['bytes']!=access(Path(tool)).stat().st_size)):
        raise ValueError('Owned-TFX render recovery requires the exact actual packager publication')
    stage_path=pin(pub['staging_manifest'],'external packager stage')
    stage=json.loads(access(stage_path).read_text(encoding='utf8'));stage_files=stage.get('files',[])
    if (len(stage_files)!=1 or stage_files[0].get('relative')!=tool_relative
        or stage_files[0].get('before_sha256')!=expected_file['before_sha256']
        or stage_files[0].get('sha256')!=expected_file['sha256'] or stage.get('production_written') is not False
        or stage_files[0].get('bytes')!=access(Path(tool)).stat().st_size):
        raise ValueError('Published packager differs from its reviewed external stage')
    staged=Path(stage_files[0]['staged']).resolve()
    if staged.is_relative_to(client_path) or access(staged).read_bytes()!=access(Path(tool)).read_bytes():
        raise ValueError('Published packager must preserve the reviewed staged LF bytes')
    pins[str(access(staged))]=expected_file['sha256'];pin(pub['production_apply'],'actual packager CAS apply receipt')
    fresh_path=Path(addon_preflight).resolve();fresh=json.loads(access(fresh_path).read_text(encoding='utf8'))
    fresh_plan_path=Path(fresh['feedback_plan']).resolve()
    expected_preflight_pins={**new_test,str(Path(candidate_path).resolve()):candidate_sha256,
        str(client_path/'launch.args'):artifacts['launch_args']['sha256'],str(fresh_plan_path):new_plan_sha256}
    if (fresh_path.is_relative_to(client_path) or fresh.get('exit_code')!=0 or fresh.get('source_drift')!=[]
        or fresh.get('candidate_sha256')!=candidate_sha256 or fresh.get('feedback_plan_sha256')!=new_plan_sha256
        or fresh.get('arc_integration') is not True or fresh.get('arc_lifecycle') is not False
        or fresh.get('selected_current_cases')!=5 or len(expected_preflight_pins)!=len(new_test)+3
        or Path(fresh['candidate']).resolve()!=Path(candidate_path).resolve()
        or fresh_plan_path.is_relative_to(client_path) or source_digest(fresh_plan_path)!=new_plan_sha256
        or json.loads(access(fresh_plan_path).read_text(encoding='utf8'))!=new_plan
        or fresh.get('source_pins')!=expected_preflight_pins
        or any(source_digest(Path(k))!=h for k,h in expected_preflight_pins.items())):
        raise ValueError('Owned-TFX render recovery requires a fresh addon preflight bound to every exact new input')
    addon=Path(fresh['addon']).resolve()
    if addon.is_relative_to(client_path) or source_digest(addon)!=fresh['addon_sha256']:
        raise ValueError('Fresh owned-TFX render recovery addon changed')
    pins.update({str(access(fresh_path)):source_digest(fresh_path),str(access(addon)):fresh['addon_sha256'],**{str(access(k)):h for k,h in expected_preflight_pins.items()}})
    return dict(kind=m['kind'],previous_candidate_sha256=old_candidate,new_candidate_sha256=candidate_sha256,
        previous_plan_sha256=old_plan_sha,failure_manifest_sha256=failure_sha,
        production_repair_manifest_sha256=repair_manifest_sha,production_repair_files=list(repairs),
        previously_unplanned_source_pin_additions=list(unplanned),
        previous_source_before_not_claimed_as_old_plan_pin=True,
        original_unplanned_class_sha256={relative:row['old_candidate_class']['sha256'] for relative,row in unplanned.items()},
        original_partial_checkpoint_sha256=artifacts['phase_checkpoint']['sha256'],
        original_partial_recorded_cases=m['partial_recorded_cases'],original_partial_recorded_features=m['partial_recorded_native_features'],
        new_candidate_requires_full_five_plus_nineteen_rerun=True,
        all_prior_cases_unverified=True,all_prior_features_unverified=True,real_case_results_fabricated=False,
        process_termination=m['process_termination']),pins


def check_arc_owned_lifecycle_render_failure(*,manifest_path,client_path,expected_current,candidate_sha256,
        candidate_path,installed_sha256,previous_plan,previous_plan_sha256,new_plan,new_plan_sha256,
        packaged_receipt,missing_receipt,addon_preflight,previous_plan_path,arguments):
    """Retry the exact R116 owned-lifecycle render crash while retaining all original partial evidence."""
    from datetime import datetime
    def access(value):
        # Keep ordinary canonical paths for containment and source-identity joins.
        # Only filesystem access/recheck keys need the Windows extended-path form.
        path=Path(value).absolute();raw=str(path);slash=chr(92);prefix=slash+slash+'?'+slash
        if os.name=='nt' and len(raw)>=248 and not raw.startswith(prefix):
            return Path(prefix+'UNC'+slash+raw[2:] if raw.startswith(slash+slash) else prefix+raw)
        return path
    def source_digest(value):
        return digest(access(value))
    client_path=Path(client_path).resolve();manifest_path=Path(manifest_path).resolve()
    failure_sha='e165da4999791b1d99d9fb5c8d4f5e2cc1d615d93e96d6db54594c4155b759f1'
    old_candidate='efbd8358e62f6498ab69d9243cc5be486b9a777a16ed6bbb695ec77bf3226ac1'
    old_plan_sha='a1d978dc3e6ff3317728cdf51e11ce629bf0b6a4756216a5feb520aa4f5d7669'
    repair_manifest_sha='64c9cef3c3b4a9f9e35a98d2ea26d403d47d1dec6459f8176939b8df2fcfa3f0'
    expected_repair_files=set(['src/main/java/com/atlanticpho/destiny2mod/client/render/NativeFistsAbilityStateQuantity.java', 'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeFistsHostFacts.java', 'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeFistsWholeOwner.java', 'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeFistsCompleteBindings.java', 'src/gameTest/java/com/atlanticpho/destiny2mod/gametest/ArcNativeStaffClientSegment.java', 'src/gameTest/java/com/atlanticpho/destiny2mod/gametest/mixin/ArcNativeStaffSupportProbe.java'])
    if source_digest(manifest_path)!=failure_sha:raise ValueError('Use the canonical frozen R116 render failure manifest-v2')
    m=json.loads(access(manifest_path).read_text(encoding='utf8'))
    if (manifest_path.is_relative_to(client_path) or access(missing_receipt).exists() or access(missing_receipt.with_name('startup.json')).exists()
        or m.get('kind')!='arc_owned_ability_lifecycle_render_failure' or m.get('attempt')!=116
        or any(m.get(k) is not False for k in ('complete','all_logic_passed','visual_acceptance','audible_acceptance',
            'durable_case_results_available','real_case_results_fabricated'))
        or expected_current!=old_candidate or m.get('frozen_candidate_sha256')!=old_candidate
        or installed_sha256!=old_candidate or candidate_sha256==old_candidate
        or not re.fullmatch('[0-9a-f]{64}',candidate_sha256) or source_digest(candidate_path)!=candidate_sha256
        or previous_plan_sha256!=old_plan_sha or m.get('frozen_plan_sha256')!=old_plan_sha
        or Path(m['client']).resolve()!=client_path or Path(m['missing_receipt']).resolve()!=missing_receipt.resolve()
        or m.get('candidate_immutable_snapshot') is not True or addon_preflight is None):
        raise ValueError('Owned-lifecycle render recovery requires the actual exited R116 render failure and a different candidate')
    cases=m['unverified_cases'];features=m['unverified_native_features']
    if len(cases)!=5 or len(set(cases))!=5 or len(features)!=19 or len(set(features))!=19:
        raise ValueError('The frozen R116 failure must leave all five cases and nineteen native features unverified')
    for doc,sha in ((previous_plan,old_candidate),(new_plan,candidate_sha256)):
        selected=doc.get('selected',{});actual=[c for values in selected.values() for c in values]
        if (doc.get('candidate_sha256')!=sha or doc.get('arc_integration') is not True or doc.get('arc_lifecycle') is not False
            or doc.get('selected_current_cases')!=5 or actual!=cases or doc.get('native_additional_features')!=features
            or any(doc.get(k) is not True for k in ('arc_native_visual_checks','arc_native_asset_checks','arc_native_pixel_checks',
                'arc_staff_source_pictures','all_logic_requires_all_planned_native_features'))
            or any(doc.get(k) is not False for k in ('arc_native_far_observer','solar_six_vfx','visual_acceptance','audible_acceptance'))):
            raise ValueError('Owned-lifecycle render recovery retains the complete five-case, nineteen-feature observation scope')
    if (any(previous_plan.get(k)!=new_plan.get(k) for k in ('selected','goals','references','new_batch_scope','boundaries',
            'full_scope_material_review'))
        or new_plan.get('previous_owned_lifecycle_render_failure')!={'plan_sha256':old_plan_sha,'manifest_sha256':failure_sha}
        or new_plan_sha256==old_plan_sha):
        raise ValueError('Owned-lifecycle render recovery scope or prior-failure plan binding differs')
    pins={str(access(manifest_path)):failure_sha}
    def pin(row,label):
        path=Path(row['path']).resolve()
        if (path.is_relative_to(client_path) or access(path).stat().st_size!=row['bytes'] or source_digest(path)!=row['sha256']):
            raise ValueError('Frozen owned-lifecycle render recovery input changed: '+label)
        pins[str(access(path))]=row['sha256'];return path
    artifacts=m['artifacts']
    if set(artifacts)!={'crash','stdout','stderr','process_exit','launch_record','prelaunch','preflight',
            'packaged_receipt','launch_args','local_plan','plan_source','old_tool','addon','candidate','phase_checkpoint'}:
        raise ValueError('R116 original artifact inventory differs')
    for key,row in artifacts.items():pin(row,key)
    read=lambda key:json.loads(access(Path(artifacts[key]['path'])).read_text(encoding='utf-8-sig'))
    launch=read('launch_record');exited=read('process_exit');pre=read('preflight');prelaunch=read('prelaunch')
    if (launch.get('pid')!=14184 or exited.get('pid')!=launch['pid'] or exited.get('actual_process_exit_code')!=4294967295
        or datetime.fromisoformat(exited['ended_at'])<=datetime.fromisoformat(launch['launched_at'])
        or m.get('process_termination')!={'actual_process_exit_code':4294967295,'pid':launch['pid'],'forced':False}
        or launch.get('new_client_created') is not False or launch.get('user_mods_changed') is not False
        or launch.get('candidate_sha256')!=old_candidate or launch.get('plan_sha256')!=old_plan_sha
        or Path(launch['feedback_output']).resolve()!=missing_receipt.parent.resolve()
        or pre.get('exit_code')!=0 or pre.get('source_drift')!=[] or pre.get('candidate_sha256')!=old_candidate
        or pre.get('feedback_plan_sha256')!=old_plan_sha or pre.get('arc_integration') is not True
        or pre.get('arc_lifecycle') is not False or pre.get('selected_current_cases')!=5
        or pre.get('addon_sha256')!=artifacts['addon']['sha256']
        or prelaunch.get('source_drift')!=[] or prelaunch.get('candidate_sha256')!=old_candidate
        or prelaunch.get('plan_sha256')!=old_plan_sha or prelaunch.get('launch_args_sha256')!=artifacts['launch_args']['sha256']
        or prelaunch.get('new_client_created') is not False
        or any(artifacts[k]['sha256']!=old_plan_sha or read(k)!=previous_plan for k in ('local_plan','plan_source'))
        or source_digest(previous_plan_path)!=old_plan_sha or artifacts['candidate']['sha256']!=old_candidate
        or read('packaged_receipt')!=packaged_receipt or packaged_receipt.get('feedback_plan_sha256')!=old_plan_sha
        or packaged_receipt.get('sha256')!=old_candidate or packaged_receipt.get('installed_copy_sha256')!=old_candidate
        or packaged_receipt.get('continuation_attempt')!=116 or packaged_receipt.get('selected_current_cases')!=5
        or artifacts['packaged_receipt']['sha256']!=source_digest(client_path/'packaged-launch-receipt.json')
        or artifacts['launch_args']['sha256']!=source_digest(client_path/'launch.args')
        or artifacts['addon']['sha256']!=source_digest(client_path/'mods/feedback-validation-only.jar')):
        raise ValueError('R116 archive no longer matches the actual failed installed run')
    def argument(name):
        values=[line.split('=',1)[1] for line in arguments if line.startswith('-Ddestiny2mod.'+name+'=')]
        if len(values)!=1:raise ValueError('R116 launch argument differs: '+name)
        return values[0]
    if (argument('guardianFeedbackCandidate')!=old_candidate or argument('guardianFeedbackPlanSha256')!=old_plan_sha
        or Path(argument('guardianFeedbackPlan')).resolve()!=Path(previous_plan_path).resolve()
        or Path(argument('guardianFeedbackOutput')).resolve()!=missing_receipt.parent.resolve()
        or Path(argument('arcIntegrationEvidence')).resolve()!=missing_receipt.parent.resolve()
        or any(argument(k)!=v for k,v in {'guardianFeedbackBatch':'false','arcIntegrationClientSmoke':'true',
            'arcLifecycleClientSmoke':'false','arcNativeVisualChecks':'true','arcNativeAssetChecks':'true',
            'arcNativePixelChecks':'true','arcNativeFarObserver':'false','arcStaffSourcePictures':'true'}.items())):
        raise ValueError('R116 launch scope differs')
    stdout=access(Path(artifacts['stdout']['path'])).read_text(encoding='utf-8-sig')
    crash=access(Path(artifacts['crash']['path'])).read_text(encoding='utf-8-sig')
    error='java.lang.IllegalStateException: No actual accepted Fists lifecycle fact for source ability_state'
    frames=('NativeFistsAbilityStateQuantity.sample(NativeFistsAbilityStateQuantity.java:24)',
        'NativeFistsCompleteBindings.remaining(NativeFistsCompleteBindings.java:96)',
        'NativeFistsWholeOwner$Phase.scalar(NativeFistsWholeOwner.java:263)',
        'NativeFistsWholeActionScene.scalar(NativeFistsWholeActionScene.java:90)',
        'NativeFistsWholeActionScene.advance(NativeFistsWholeActionScene.java:85)',
        'NativeFistsWholeOwner$Phase.advance(NativeFistsWholeOwner.java:189)')
    if any(error not in text or any(frame not in text for frame in frames) for text in (stdout,crash)):
        raise ValueError('Only the actual accepted-Fists lifecycle fact loss during original source-tail render is admitted')
    partial=read('phase_checkpoint')
    recorded_cases=['storms_edge_three_real_F_throws','arc_staff_C_disorienting_selection']
    recorded_features=[]
    if (m.get('world_entered') is not True or m.get('original_partial_checkpoint_is_not_final_acceptance') is not True
        or m.get('partial_recorded_cases')!=recorded_cases or m.get('partial_recorded_native_features')!=recorded_features
        or partial.get('schema')!=1 or partial.get('status')!='in_progress_phase_checkpoint'
        or partial.get('frozen_candidate_sha256')!=old_candidate or partial.get('frozen_plan_sha256')!=old_plan_sha
        or partial.get('from_phase')!=51 or partial.get('next_phase')!=52
        or partial.get('cases')!=recorded_cases or partial.get('completed_native_features')!=recorded_features
        or partial.get('failed_cases')!=[] or partial.get('failed_native_features')!=m['partial_failed_native_features']
        or len(m.get('partial_failed_native_features',[]))!=1 or m['partial_failed_native_features'][0].get('name')!='arc_staff_native_seven_attack_clips'
        or any(partial.get(k) is not False for k in ('complete','all_logic_passed','visual_acceptance','audible_acceptance'))
        or previous_plan.get('references')!=[] or new_plan.get('references')!=[]):
        raise ValueError('Preserve the real partial checkpoint without reusing any of it as new-candidate completion')
    checkpoints=m['original_checkpoints'];images=m['original_image_inventory']
    if len(checkpoints)!=15 or len(images)!=24:
        raise ValueError('The original fifteen checkpoints and twenty-four image facts must be retained')
    for row in checkpoints:
        archived=pin(row,'original partial checkpoint')
        actual=missing_receipt.parent/archived.name
        if access(actual).stat().st_size!=row['bytes'] or source_digest(actual)!=row['sha256']:
            raise ValueError('Actual original partial checkpoint changed after its immutable archive')
        pins[str(access(actual))]=row['sha256']
    if checkpoints[-1]['sha256']!=artifacts['phase_checkpoint']['sha256']:
        raise ValueError('The final original phase checkpoint must bind the raw 51-to-52 failure frontier')
    for row in images:
        actual=Path(row['path']).resolve()
        if (actual.parent!=missing_receipt.parent or actual.suffix!='.png'
            or access(actual).stat().st_size!=row['bytes'] or source_digest(actual)!=row['sha256']):
            raise ValueError('Original image inventory changed; image existence is not visual acceptance')
        pins[str(access(actual))]=row['sha256']
    def production(doc):
        rows=doc['production_pins'];mapping={str(Path(r['path']).resolve()):r for r in rows}
        if len(mapping)!=len(rows):raise ValueError('Duplicate production pin in owned-lifecycle render recovery')
        return mapping
    old_prod=production(previous_plan);new_prod=production(new_plan)
    tool=str(Path(__file__).resolve());tool_relative='tools/weapon_pipeline/package_frozen_client.py'
    old_test=previous_plan['source_pins'];new_test=new_plan['source_pins']
    if (set(old_prod)!=set(new_prod) or set(old_test)!=set(new_test) or m.get('source_pins')!=old_test
        or old_test.get(tool)!=artifacts['old_tool']['sha256'] or new_test.get(tool)!=source_digest(Path(tool))
        or old_test.get(tool)==new_test.get(tool) or any(pre['source_pins'].get(k)!=h for k,h in old_test.items())
        or {**packaged_receipt['test_sources'],**packaged_receipt['test_resources']}!={k:h for k,h in old_test.items() if k!=tool}):
        raise ValueError('R116 original input inventories or reviewed new tool binding differ')
    archive=m['source_archive']
    if (m.get('archive_source_completeness',{}).get('all_previous_production_java_and_all_test_sources') is not True
        or m['archive_source_completeness'].get('previous_test_source_pins')!=38 or len(archive)!=344):
        raise ValueError('The canonical complete R116 source archive is required')
    for relative,row in archive.items():
        pin(row,'source archive '+relative);target=str((ROOT/relative).resolve())
        expected=old_prod[target]['sha256'] if target in old_prod else old_test.get(target)
        if expected!=row['sha256']:raise ValueError('R116 source archive disagrees with its old source pin: '+relative)
    if any(str(Path(k).resolve().relative_to(ROOT)).replace('\\','/') not in archive for k in old_test):
        raise ValueError('R116 old test/tool/resource pin is missing from the raw archive')
    pin(m['source_aggregate'],'R116 source aggregate');pin(m['resources_aggregate'],'R116 resource aggregate')
    repair_path=pin(new_plan['owned_lifecycle_render_repair'],'reviewed lifecycle and actual normal-C repair composition')
    if source_digest(repair_path)!=repair_manifest_sha:
        raise ValueError('Only the frozen complete lifecycle and actual-C repair composition is admitted')
    repair=json.loads(access(repair_path).read_text(encoding='utf8'))
    rows=repair['files'];repairs={row['relative']:row for row in rows}
    if len(repairs)!=len(rows) or set(repairs)!=expected_repair_files:
        raise ValueError('Lifecycle recovery source/test allowlist differs from the frozen composition')
    changed_main={tool};changed_test={tool}
    for relative,row in repairs.items():
        target=(ROOT/relative).resolve();key=str(target)
        if not target.is_relative_to(ROOT) or relative not in archive:
            raise ValueError('Every lifecycle/test repair requires its actual original source archive')
        before_row=archive[relative]
        if relative.startswith('src/main/java/') and key in old_prod:
            expected_before=old_prod[key]['sha256'];changed_main.add(key)
            if old_prod[key]['bytes']!=before_row['bytes']:
                raise ValueError('Old production source byte count differs from its real archived source')
            expected_after=new_prod[key]['sha256'];expected_bytes=new_prod[key]['bytes']
        elif relative.startswith('src/gameTest/java/') and key in old_test:
            expected_before=old_test[key];changed_test.add(key)
            expected_after=new_test[key];expected_bytes=None
        else:
            raise ValueError('Only the four original planned production sources and two original planned test sources may change')
        before_path=pin(before_row,relative+' actual old source');before=access(before_path).read_bytes()
        staged=Path(row['staged']).resolve();after=access(staged).read_bytes()
        pin(dict(path=str(staged),sha256=row['sha256'],bytes=len(after)),relative+' reviewed staged source')
        expected=before
        if not row.get('hunks'):raise ValueError('Lifecycle/test repair requires its exact reviewed source hunks')
        for hunk in row['hunks']:
            old=hunk['before'].encode('utf8');new=hunk['after'].encode('utf8')
            if expected.count(old)!=1:raise ValueError('Lifecycle/test original source hunk is no longer unique')
            expected=expected.replace(old,new,1)
        if (before==after or after!=expected or access(target).read_bytes()!=after
            or row['before_sha256']!=expected_before or row['before_sha256']!=before_row['sha256']
            or row['sha256']!=expected_after or (expected_bytes is not None and expected_bytes!=len(after))
            or ('bytes' in row and row['bytes']!=len(after))):
            raise ValueError('Lifecycle/test repair must exactly bind old planned source bytes and reviewed current bytes: '+relative)
    if ({k for k in old_prod if old_prod[k]!=new_prod[k]}!=changed_main
        or {k for k in old_test if old_test[k]!=new_test[k]}!=changed_test):
        raise ValueError('Only the exact lifecycle/test composition and published packager may change')
    for k,row in new_prod.items():
        path=Path(k)
        if access(path).stat().st_size!=row['bytes'] or source_digest(path)!=row['sha256']:
            raise ValueError('Production input changed after the reviewed lifecycle/test repair: '+k)
        pins[str(access(k))]=row['sha256']
    publication=new_plan['owned_lifecycle_render_tool_publication']
    pub_path=pin(publication,'actual packager publication');pub=json.loads(access(pub_path).read_text(encoding='utf8'))
    expected_file=dict(relative=tool_relative,before_sha256=artifacts['old_tool']['sha256'],sha256=source_digest(Path(tool)))
    files=pub.get('files',[])
    if (pub.get('production_written') is not True or len(files)!=1
        or {k:files[0].get(k) for k in expected_file}!=expected_file
        or ('bytes' in files[0] and files[0]['bytes']!=access(Path(tool)).stat().st_size)):
        raise ValueError('Owned-lifecycle render recovery requires the exact actual packager publication')
    stage_path=pin(pub['staging_manifest'],'external packager stage')
    stage=json.loads(access(stage_path).read_text(encoding='utf8'));stage_files=stage.get('files',[])
    if (len(stage_files)!=1 or stage_files[0].get('relative')!=tool_relative
        or stage_files[0].get('before_sha256')!=expected_file['before_sha256']
        or stage_files[0].get('sha256')!=expected_file['sha256'] or stage.get('production_written') is not False
        or stage_files[0].get('bytes')!=access(Path(tool)).stat().st_size):
        raise ValueError('Published packager differs from its reviewed external stage')
    staged=Path(stage_files[0]['staged']).resolve()
    if staged.is_relative_to(client_path) or access(staged).read_bytes()!=access(Path(tool)).read_bytes():
        raise ValueError('Published packager must preserve the reviewed staged LF bytes')
    pins[str(access(staged))]=expected_file['sha256'];pin(pub['production_apply'],'actual packager CAS apply receipt')
    fresh_path=Path(addon_preflight).resolve();fresh=json.loads(access(fresh_path).read_text(encoding='utf8'))
    fresh_plan_path=Path(fresh['feedback_plan']).resolve()
    expected_preflight_pins={**new_test,str(Path(candidate_path).resolve()):candidate_sha256,
        str(client_path/'launch.args'):artifacts['launch_args']['sha256'],str(fresh_plan_path):new_plan_sha256}
    if (fresh_path.is_relative_to(client_path) or fresh.get('exit_code')!=0 or fresh.get('source_drift')!=[]
        or fresh.get('candidate_sha256')!=candidate_sha256 or fresh.get('feedback_plan_sha256')!=new_plan_sha256
        or fresh.get('arc_integration') is not True or fresh.get('arc_lifecycle') is not False
        or fresh.get('selected_current_cases')!=5 or len(expected_preflight_pins)!=len(new_test)+3
        or Path(fresh['candidate']).resolve()!=Path(candidate_path).resolve()
        or fresh_plan_path.is_relative_to(client_path) or source_digest(fresh_plan_path)!=new_plan_sha256
        or json.loads(access(fresh_plan_path).read_text(encoding='utf8'))!=new_plan
        or fresh.get('source_pins')!=expected_preflight_pins
        or any(source_digest(Path(k))!=h for k,h in expected_preflight_pins.items())):
        raise ValueError('Owned-lifecycle render recovery requires a fresh addon preflight bound to every exact new input')
    addon=Path(fresh['addon']).resolve()
    if addon.is_relative_to(client_path) or source_digest(addon)!=fresh['addon_sha256']:
        raise ValueError('Fresh owned-lifecycle render recovery addon changed')
    pins.update({str(access(fresh_path)):source_digest(fresh_path),str(access(addon)):fresh['addon_sha256'],**{str(access(k)):h for k,h in expected_preflight_pins.items()}})
    return dict(kind=m['kind'],previous_candidate_sha256=old_candidate,new_candidate_sha256=candidate_sha256,
        previous_plan_sha256=old_plan_sha,failure_manifest_sha256=failure_sha,
        production_repair_manifest_sha256=repair_manifest_sha,production_repair_files=list(repairs),
        original_partial_checkpoint_sha256=artifacts['phase_checkpoint']['sha256'],
        original_partial_recorded_cases=m['partial_recorded_cases'],original_partial_recorded_features=m['partial_recorded_native_features'],
        original_partial_failed_native_features=m['partial_failed_native_features'],
        new_candidate_requires_full_five_plus_nineteen_rerun=True,
        all_prior_cases_unverified=True,all_prior_features_unverified=True,real_case_results_fabricated=False,
        process_termination=m['process_termination']),pins


def check_arc_owned_channel_query_render_failure(*,manifest_path,client_path,expected_current,candidate_sha256,
        candidate_path,installed_sha256,previous_plan,previous_plan_sha256,new_plan,new_plan_sha256,
        packaged_receipt,missing_receipt,addon_preflight,previous_plan_path,arguments):
    """Retry the exact R117 owned-object-query render crash while retaining all original partial evidence."""
    from datetime import datetime
    def access(value):
        # Keep ordinary canonical paths for containment and source-identity joins.
        # Only filesystem access/recheck keys need the Windows extended-path form.
        path=Path(value).absolute();raw=str(path);slash=chr(92);prefix=slash+slash+'?'+slash
        if os.name=='nt' and len(raw)>=248 and not raw.startswith(prefix):
            return Path(prefix+'UNC'+slash+raw[2:] if raw.startswith(slash+slash) else prefix+raw)
        return path
    def source_digest(value):
        return digest(access(value))
    client_path=Path(client_path).resolve();manifest_path=Path(manifest_path).resolve()
    failure_sha='2b7a06600eeb10d7a55c64302038ea02d73c5301d08ea001467f271054c1f463'
    old_candidate='baeff34af5e28654b2847b8f1bac21415d1e837c3c8d5a938571097c276c79da'
    old_plan_sha='c8212ac917c3745c8b87255a719d79b3955b2ae665005b7c41c58375dd7101b6'
    repair_manifest_sha='dfef66fe642da556be904d012d8b5b2b724eb4fe24e24269aeb69be2568cc8cc'
    expected_repair_files={'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarWork39Parameters.java'}
    if source_digest(manifest_path)!=failure_sha:raise ValueError('Use the canonical frozen R117 render failure manifest-v2')
    m=json.loads(access(manifest_path).read_text(encoding='utf8'))
    if (manifest_path.is_relative_to(client_path) or access(missing_receipt).exists() or access(missing_receipt.with_name('startup.json')).exists()
        or m.get('kind')!='arc_owned_object_channel_query_render_failure' or m.get('attempt')!=117
        or any(m.get(k) is not False for k in ('complete','all_logic_passed','visual_acceptance','audible_acceptance',
            'durable_case_results_available','real_case_results_fabricated'))
        or expected_current!=old_candidate or m.get('frozen_candidate_sha256')!=old_candidate
        or installed_sha256!=old_candidate or candidate_sha256==old_candidate
        or not re.fullmatch('[0-9a-f]{64}',candidate_sha256) or source_digest(candidate_path)!=candidate_sha256
        or previous_plan_sha256!=old_plan_sha or m.get('frozen_plan_sha256')!=old_plan_sha
        or Path(m['client']).resolve()!=client_path or Path(m['missing_receipt']).resolve()!=missing_receipt.resolve()
        or m.get('candidate_immutable_snapshot') is not True or addon_preflight is None):
        raise ValueError('Owned-object-query render recovery requires the actual exited R117 render failure and a different candidate')
    cases=m['unverified_cases'];features=m['unverified_native_features']
    if len(cases)!=5 or len(set(cases))!=5 or len(features)!=19 or len(set(features))!=19:
        raise ValueError('The frozen R117 failure must leave all five cases and nineteen native features unverified')
    for doc,sha in ((previous_plan,old_candidate),(new_plan,candidate_sha256)):
        selected=doc.get('selected',{});actual=[c for values in selected.values() for c in values]
        if (doc.get('candidate_sha256')!=sha or doc.get('arc_integration') is not True or doc.get('arc_lifecycle') is not False
            or doc.get('selected_current_cases')!=5 or actual!=cases or doc.get('native_additional_features')!=features
            or any(doc.get(k) is not True for k in ('arc_native_visual_checks','arc_native_asset_checks','arc_native_pixel_checks',
                'arc_staff_source_pictures','all_logic_requires_all_planned_native_features'))
            or any(doc.get(k) is not False for k in ('arc_native_far_observer','solar_six_vfx','visual_acceptance','audible_acceptance'))):
            raise ValueError('Owned-object-query render recovery retains the complete five-case, nineteen-feature observation scope')
    if (any(previous_plan.get(k)!=new_plan.get(k) for k in ('selected','goals','references','new_batch_scope','boundaries',
            'full_scope_material_review'))
        or new_plan.get('previous_owned_channel_query_render_failure')!={'plan_sha256':old_plan_sha,'manifest_sha256':failure_sha}
        or new_plan_sha256==old_plan_sha):
        raise ValueError('Owned-object-query render recovery scope or prior-failure plan binding differs')
    pins={str(access(manifest_path)):failure_sha}
    def pin(row,label):
        path=Path(row['path']).resolve()
        if (path.is_relative_to(client_path) or access(path).stat().st_size!=row['bytes'] or source_digest(path)!=row['sha256']):
            raise ValueError('Frozen owned-object-query render recovery input changed: '+label)
        pins[str(access(path))]=row['sha256'];return path
    artifacts=m['artifacts']
    if set(artifacts)!={'crash','stdout','stderr','process_exit','launch_record','prelaunch','preflight',
            'packaged_receipt','launch_args','local_plan','plan_source','old_tool','addon','candidate','phase_checkpoint'}:
        raise ValueError('R117 original artifact inventory differs')
    for key,row in artifacts.items():pin(row,key)
    read=lambda key:json.loads(access(Path(artifacts[key]['path'])).read_text(encoding='utf-8-sig'))
    launch=read('launch_record');exited=read('process_exit');pre=read('preflight');prelaunch=read('prelaunch')
    if (launch.get('pid')!=9900 or exited.get('pid')!=launch['pid'] or exited.get('actual_process_exit_code')!=4294967295
        or datetime.fromisoformat(exited['ended_at'])<=datetime.fromisoformat(launch['launched_at'])
        or m.get('process_termination')!={'actual_process_exit_code':4294967295,'pid':launch['pid'],'forced':False}
        or launch.get('new_client_created') is not False or launch.get('user_mods_changed') is not False
        or launch.get('candidate_sha256')!=old_candidate or launch.get('plan_sha256')!=old_plan_sha
        or Path(launch['feedback_output']).resolve()!=missing_receipt.parent.resolve()
        or pre.get('exit_code')!=0 or pre.get('source_drift')!=[] or pre.get('candidate_sha256')!=old_candidate
        or pre.get('feedback_plan_sha256')!=old_plan_sha or pre.get('arc_integration') is not True
        or pre.get('arc_lifecycle') is not False or pre.get('selected_current_cases')!=5
        or pre.get('addon_sha256')!=artifacts['addon']['sha256']
        or prelaunch.get('source_drift')!=[] or prelaunch.get('candidate_sha256')!=old_candidate
        or prelaunch.get('plan_sha256')!=old_plan_sha or prelaunch.get('launch_args_sha256')!=artifacts['launch_args']['sha256']
        or prelaunch.get('new_client_created') is not False
        or any(artifacts[k]['sha256']!=old_plan_sha or read(k)!=previous_plan for k in ('local_plan','plan_source'))
        or source_digest(previous_plan_path)!=old_plan_sha or artifacts['candidate']['sha256']!=old_candidate
        or read('packaged_receipt')!=packaged_receipt or packaged_receipt.get('feedback_plan_sha256')!=old_plan_sha
        or packaged_receipt.get('sha256')!=old_candidate or packaged_receipt.get('installed_copy_sha256')!=old_candidate
        or packaged_receipt.get('continuation_attempt')!=117 or packaged_receipt.get('selected_current_cases')!=5
        or artifacts['packaged_receipt']['sha256']!=source_digest(client_path/'packaged-launch-receipt.json')
        or artifacts['launch_args']['sha256']!=source_digest(client_path/'launch.args')
        or artifacts['addon']['sha256']!=source_digest(client_path/'mods/feedback-validation-only.jar')):
        raise ValueError('R117 archive no longer matches the actual failed installed run')
    def argument(name):
        values=[line.split('=',1)[1] for line in arguments if line.startswith('-Ddestiny2mod.'+name+'=')]
        if len(values)!=1:raise ValueError('R117 launch argument differs: '+name)
        return values[0]
    if (argument('guardianFeedbackCandidate')!=old_candidate or argument('guardianFeedbackPlanSha256')!=old_plan_sha
        or Path(argument('guardianFeedbackPlan')).resolve()!=Path(previous_plan_path).resolve()
        or Path(argument('guardianFeedbackOutput')).resolve()!=missing_receipt.parent.resolve()
        or Path(argument('arcIntegrationEvidence')).resolve()!=missing_receipt.parent.resolve()
        or any(argument(k)!=v for k,v in {'guardianFeedbackBatch':'false','arcIntegrationClientSmoke':'true',
            'arcLifecycleClientSmoke':'false','arcNativeVisualChecks':'true','arcNativeAssetChecks':'true',
            'arcNativePixelChecks':'true','arcNativeFarObserver':'false','arcStaffSourcePictures':'true'}.items())):
        raise ValueError('R117 launch scope differs')
    stdout=access(Path(artifacts['stdout']['path'])).read_text(encoding='utf-8-sig')
    crash=access(Path(artifacts['crash']['path'])).read_text(encoding='utf-8-sig')
    error='NativeFistsVisualChannels$Missing: Actual Fists channel 414428AF missing in '
    frames=('NativeFistsVisualChannels$Context.originalImportValue(NativeFistsVisualChannels.java:156)',
        'NativeFistsVisualChannels$Context.value(NativeFistsVisualChannels.java:128)',
        'NativeSolarObjectChannels$Snapshot.query(NativeSolarObjectChannels.java:27)',
        'NativeSolarObjectChannels$Snapshot.originalOp92(NativeSolarObjectChannels.java:34)',
        'NativeSolarWork39Parameters.providers(NativeSolarWork39Parameters.java:87)',
        'NativeSolarWork39Parameters.main(NativeSolarWork39Parameters.java:69)',
        'NativeFistsFlareRenderer.frame(NativeFistsFlareRenderer.java:34)')
    if any(error not in text or 'wrapper:80C310AB: no declared original namespace import' not in text
        or any(frame not in text for frame in frames) for text in (stdout,crash)):
        raise ValueError('Only the actual414428AF object-channel query render failure is admitted')
    partial=read('phase_checkpoint')
    recorded_cases=['storms_edge_three_real_F_throws','arc_staff_C_disorienting_selection']
    recorded_features=['arc_staff_native_seven_attack_clips']
    if (m.get('world_entered') is not True or m.get('original_partial_checkpoint_is_not_final_acceptance') is not True
        or m.get('partial_recorded_cases')!=recorded_cases or m.get('partial_recorded_native_features')!=recorded_features
        or partial.get('schema')!=1 or partial.get('status')!='in_progress_phase_checkpoint'
        or partial.get('frozen_candidate_sha256')!=old_candidate or partial.get('frozen_plan_sha256')!=old_plan_sha
        or partial.get('from_phase')!=51 or partial.get('next_phase')!=52
        or partial.get('cases')!=recorded_cases or partial.get('completed_native_features')!=recorded_features
        or partial.get('failed_cases')!=[] or partial.get('failed_native_features')!=m['partial_failed_native_features']
        or m.get('partial_failed_native_features')!=[]
        or any(partial.get(k) is not False for k in ('complete','all_logic_passed','visual_acceptance','audible_acceptance'))
        or previous_plan.get('references')!=[] or new_plan.get('references')!=[]):
        raise ValueError('Preserve the real partial checkpoint without reusing any of it as new-candidate completion')
    checkpoints=m['original_checkpoints'];images=m['original_image_inventory']
    if len(checkpoints)!=15 or len(images)!=24:
        raise ValueError('The original fifteen checkpoints and twenty-four image facts must be retained')
    for row in checkpoints:
        archived=pin(row,'original partial checkpoint')
        actual=missing_receipt.parent/archived.name
        if access(actual).stat().st_size!=row['bytes'] or source_digest(actual)!=row['sha256']:
            raise ValueError('Actual original partial checkpoint changed after its immutable archive')
        pins[str(access(actual))]=row['sha256']
    if checkpoints[-1]['sha256']!=artifacts['phase_checkpoint']['sha256']:
        raise ValueError('The final original phase checkpoint must bind the raw 51-to-52 failure frontier')
    for row in images:
        actual=Path(row['path']).resolve()
        if (actual.parent!=missing_receipt.parent or actual.suffix!='.png'
            or access(actual).stat().st_size!=row['bytes'] or source_digest(actual)!=row['sha256']):
            raise ValueError('Original image inventory changed; image existence is not visual acceptance')
        pins[str(access(actual))]=row['sha256']
    def production(doc):
        rows=doc['production_pins'];mapping={str(Path(r['path']).resolve()):r for r in rows}
        if len(mapping)!=len(rows):raise ValueError('Duplicate production pin in owned-object-query render recovery')
        return mapping
    old_prod=production(previous_plan);new_prod=production(new_plan)
    tool=str(Path(__file__).resolve());tool_relative='tools/weapon_pipeline/package_frozen_client.py'
    old_test=previous_plan['source_pins'];new_test=new_plan['source_pins']
    if (set(old_test)!=set(new_test) or m.get('source_pins')!=old_test
        or old_test.get(tool)!=artifacts['old_tool']['sha256'] or new_test.get(tool)!=source_digest(Path(tool))
        or old_test.get(tool)==new_test.get(tool) or any(pre['source_pins'].get(k)!=h for k,h in old_test.items())
        or {**packaged_receipt['test_sources'],**packaged_receipt['test_resources']}!={k:h for k,h in old_test.items() if k!=tool}):
        raise ValueError('R117 original input inventories or reviewed new tool binding differ')
    archive=m['source_archive']
    if (m.get('archive_source_completeness',{}).get('all_previous_production_java_and_all_test_sources') is not True
        or m['archive_source_completeness'].get('previous_test_source_pins')!=38 or len(archive)!=344):
        raise ValueError('The canonical complete R117 source archive is required')
    for relative,row in archive.items():
        pin(row,'source archive '+relative);target=str((ROOT/relative).resolve())
        expected=old_prod[target]['sha256'] if target in old_prod else old_test.get(target)
        if expected!=row['sha256']:raise ValueError('R117 source archive disagrees with its old source pin: '+relative)
    if any(str(Path(k).resolve().relative_to(ROOT)).replace('\\','/') not in archive for k in old_test):
        raise ValueError('R117 old test/tool/resource pin is missing from the raw archive')
    pin(m['source_aggregate'],'R117 source aggregate');pin(m['resources_aggregate'],'R117 resource aggregate')
    unplanned=m['unplanned_source_before']
    if set(unplanned)!=expected_repair_files or len(unplanned)!=1:
        raise ValueError('Only the exact captured Work39Parameters source may receive a new plan pin')
    relative=next(iter(unplanned));original=unplanned[relative];target=(ROOT/relative).resolve();key=str(target)
    if (key in old_prod or key in old_test or relative in archive or original.get('previously_plan_pinned') is not False
        or Path(original['actual_source_path']).resolve()!=target or set(new_prod)!=set(old_prod)|{key}):
        raise ValueError('Work39Parameters before capture is not an original plan pin; only its exact new source pin is admitted')
    before_path=pin(original['source_before'],'actual captured Work39Parameters source-before')
    class_row=original['old_candidate_class'];pin(class_row,'actual original candidate Work39Parameters class')
    expected_entry=relative.removeprefix('src/main/java/').removesuffix('.java')+'.class'
    with zipfile.ZipFile(access(artifacts['candidate']['path'])) as old_jar:
        if class_row['entry']!=expected_entry or old_jar.namelist().count(expected_entry)!=1:
            raise ValueError('Original Work39Parameters class entry differs from the captured evidence')
        original_class=old_jar.read(expected_entry)
        if (len(original_class)!=class_row['bytes'] or hashlib.sha256(original_class).hexdigest()!=class_row['sha256']
            or access(Path(class_row['path'])).read_bytes()!=original_class):
            raise ValueError('Original candidate class must match its independently frozen class bytes')
    repair_path=pin(new_plan['owned_channel_query_render_repair'],'reviewed actual-program-only Work39 query repair')
    if source_digest(repair_path)!=repair_manifest_sha:
        raise ValueError('Only the exact frozen Work39 actual-program input repair is admitted')
    repair=json.loads(access(repair_path).read_text(encoding='utf8'))
    rows=repair['files'];repairs={row['relative']:row for row in rows}
    if len(rows)!=1 or set(repairs)!=expected_repair_files:
        raise ValueError('Only the one reviewed shared Work39 source may change')
    row=repairs[relative];before=access(before_path).read_bytes();staged=Path(row['staged']).resolve();after=access(staged).read_bytes()
    pin(dict(path=str(staged),sha256=row['sha256'],bytes=len(after)),'reviewed shared Work39 source-after')
    expected=before
    if len(row.get('hunks',[]))!=2:raise ValueError('Both exact reviewed Work39 source hunks are required')
    for hunk in row['hunks']:
        old=hunk['before'].encode('utf8');new=hunk['after'].encode('utf8')
        if expected.count(old)!=1:raise ValueError('Original Work39 source hunk is no longer unique')
        expected=expected.replace(old,new,1)
    if (before==after or expected!=after or access(target).read_bytes()!=after
        or row['before_sha256']!=original['source_before']['sha256'] or new_prod[key]['sha256']!=row['sha256']
        or new_prod[key]['bytes']!=len(after) or ('bytes' in row and row['bytes']!=len(after))):
        raise ValueError('Work39 source must exactly replay the captured before bytes into the reviewed after bytes')
    if ({k for k in old_prod if old_prod[k]!=new_prod[k]}!={tool}
        or {k for k in old_test if old_test[k]!=new_test[k]}!={tool}):
        raise ValueError('Every original production/test input remains unchanged except the published packager')
    for k,row in new_prod.items():
        path=Path(k)
        if access(path).stat().st_size!=row['bytes'] or source_digest(path)!=row['sha256']:
            raise ValueError('Production input changed after the exact shared Work39 repair: '+k)
        pins[str(access(k))]=row['sha256']
    publication=new_plan['owned_channel_query_render_tool_publication']
    pub_path=pin(publication,'actual packager publication');pub=json.loads(access(pub_path).read_text(encoding='utf8'))
    expected_file=dict(relative=tool_relative,before_sha256=artifacts['old_tool']['sha256'],sha256=source_digest(Path(tool)))
    files=pub.get('files',[])
    if (pub.get('production_written') is not True or len(files)!=1
        or {k:files[0].get(k) for k in expected_file}!=expected_file
        or ('bytes' in files[0] and files[0]['bytes']!=access(Path(tool)).stat().st_size)):
        raise ValueError('Owned-object-query render recovery requires the exact actual packager publication')
    stage_path=pin(pub['staging_manifest'],'external packager stage')
    stage=json.loads(access(stage_path).read_text(encoding='utf8'));stage_files=stage.get('files',[])
    if (len(stage_files)!=1 or stage_files[0].get('relative')!=tool_relative
        or stage_files[0].get('before_sha256')!=expected_file['before_sha256']
        or stage_files[0].get('sha256')!=expected_file['sha256'] or stage.get('production_written') is not False
        or stage_files[0].get('bytes')!=access(Path(tool)).stat().st_size):
        raise ValueError('Published packager differs from its reviewed external stage')
    staged=Path(stage_files[0]['staged']).resolve()
    if staged.is_relative_to(client_path) or access(staged).read_bytes()!=access(Path(tool)).read_bytes():
        raise ValueError('Published packager must preserve the reviewed staged LF bytes')
    pins[str(access(staged))]=expected_file['sha256'];pin(pub['production_apply'],'actual packager CAS apply receipt')
    fresh_path=Path(addon_preflight).resolve();fresh=json.loads(access(fresh_path).read_text(encoding='utf8'))
    fresh_plan_path=Path(fresh['feedback_plan']).resolve()
    expected_preflight_pins={**new_test,str(Path(candidate_path).resolve()):candidate_sha256,
        str(client_path/'launch.args'):artifacts['launch_args']['sha256'],str(fresh_plan_path):new_plan_sha256}
    if (fresh_path.is_relative_to(client_path) or fresh.get('exit_code')!=0 or fresh.get('source_drift')!=[]
        or fresh.get('candidate_sha256')!=candidate_sha256 or fresh.get('feedback_plan_sha256')!=new_plan_sha256
        or fresh.get('arc_integration') is not True or fresh.get('arc_lifecycle') is not False
        or fresh.get('selected_current_cases')!=5 or len(expected_preflight_pins)!=len(new_test)+3
        or Path(fresh['candidate']).resolve()!=Path(candidate_path).resolve()
        or fresh_plan_path.is_relative_to(client_path) or source_digest(fresh_plan_path)!=new_plan_sha256
        or json.loads(access(fresh_plan_path).read_text(encoding='utf8'))!=new_plan
        or fresh.get('source_pins')!=expected_preflight_pins
        or any(source_digest(Path(k))!=h for k,h in expected_preflight_pins.items())):
        raise ValueError('Owned-object-query render recovery requires a fresh addon preflight bound to every exact new input')
    addon=Path(fresh['addon']).resolve()
    if addon.is_relative_to(client_path) or source_digest(addon)!=fresh['addon_sha256']:
        raise ValueError('Fresh owned-object-query render recovery addon changed')
    pins.update({str(access(fresh_path)):source_digest(fresh_path),str(access(addon)):fresh['addon_sha256'],**{str(access(k)):h for k,h in expected_preflight_pins.items()}})
    return dict(kind=m['kind'],previous_candidate_sha256=old_candidate,new_candidate_sha256=candidate_sha256,
        previous_plan_sha256=old_plan_sha,failure_manifest_sha256=failure_sha,
        production_repair_manifest_sha256=repair_manifest_sha,production_repair_files=list(repairs),
        original_partial_checkpoint_sha256=artifacts['phase_checkpoint']['sha256'],
        original_partial_recorded_cases=m['partial_recorded_cases'],original_partial_recorded_features=m['partial_recorded_native_features'],
        original_partial_failed_native_features=m['partial_failed_native_features'],
        previously_unplanned_source_pin_additions=list(unplanned),source_before_not_retroactively_claimed_as_old_plan_pin=True,
        new_candidate_requires_full_five_plus_nineteen_rerun=True,
        all_prior_cases_unverified=True,all_prior_features_unverified=True,real_case_results_fabricated=False,
        process_termination=m['process_termination']),pins


def load_arc_single_current_package_runtime(document):
    """Load only the exact reviewed research helper; no arbitrary plan code."""
    row=document['single_current_package_runtime'];path=Path(row['path']).resolve()
    expected=Path('E:\\destiny2mod-workspace\\research\\runs\\arc-integration-20261028\\client-check\\native-next-20261029\\fists-complete-20261030\\single_current_package.py').resolve()
    if path!=expected or row['sha256']!='269240562f424c10c00cf5538546a855b8037efe9154781a478fb5756f706a1d' or path.stat().st_size!=row['bytes'] or digest(path)!=row['sha256']:
        raise ValueError('Single-current-package runtime differs from the reviewed source')
    namespace={'__name__':'_reviewed_single_current_package_runtime','__file__':str(path)}
    exec(compile(path.read_bytes(),str(path),'exec'),namespace)
    return namespace


def check_arc_owned_feedback_render_failure(*,manifest_path,client_path,expected_current,candidate_sha256,
        candidate_path,installed_sha256,previous_plan,previous_plan_sha256,new_plan,new_plan_sha256,
        packaged_receipt,missing_receipt,addon_preflight,previous_plan_path,arguments):
    """Retry the exact R118 owned-feedback render crash while retaining all original partial evidence."""
    from datetime import datetime
    def access(value):
        # Keep ordinary canonical paths for containment and source-identity joins.
        # Only filesystem access/recheck keys need the Windows extended-path form.
        path=Path(value).absolute();raw=str(path);slash=chr(92);prefix=slash+slash+'?'+slash
        if os.name=='nt' and len(raw)>=248 and not raw.startswith(prefix):
            return Path(prefix+'UNC'+slash+raw[2:] if raw.startswith(slash+slash) else prefix+raw)
        return path
    def source_digest(value):
        return digest(access(value))
    client_path=Path(client_path).resolve();manifest_path=Path(manifest_path).resolve()
    failure_sha='1a0240f6ea52226d4a14395d70288258807dbdec81e28f0d85307cd692d32125'
    old_candidate='06dd04e0db041f466e293f1b3d44e63da55ef339ecef990432fcb456720b2057'
    old_plan_sha='d9f83eae58c95fca58e95c2ac584b0b2f08a8c643496e2818ab45462872156a2'
    repair_manifest_sha='d106340627ce189bfff74112069002f8b5a27460463610dcc66071e2e6ee816d'
    expected_repair_files={'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeFistsMcFeedback.java'}
    if source_digest(manifest_path)!=failure_sha:raise ValueError('Use the canonical frozen R118 render failure manifest.json')
    m=json.loads(access(manifest_path).read_text(encoding='utf8'))
    if (manifest_path.is_relative_to(client_path) or access(missing_receipt).exists() or access(missing_receipt.with_name('startup.json')).exists()
        or m.get('kind')!='arc_owned_feedback_source_render_failure' or m.get('attempt')!=118
        or any(m.get(k) is not False for k in ('complete','all_logic_passed','visual_acceptance','audible_acceptance',
            'durable_case_results_available','real_case_results_fabricated'))
        or expected_current!=old_candidate or m.get('frozen_candidate_sha256')!=old_candidate
        or installed_sha256!=old_candidate or candidate_sha256==old_candidate
        or not re.fullmatch('[0-9a-f]{64}',candidate_sha256) or source_digest(candidate_path)!=candidate_sha256
        or previous_plan_sha256!=old_plan_sha or m.get('frozen_plan_sha256')!=old_plan_sha
        or Path(m['client']).resolve()!=client_path or Path(m['missing_receipt']).resolve()!=missing_receipt.resolve()
        or m.get('candidate_immutable_snapshot') is not True or addon_preflight is None):
        raise ValueError('Owned-feedback render recovery requires the actual exited R118 render failure and a different candidate')
    cases=m['unverified_cases'];features=m['unverified_native_features']
    if len(cases)!=5 or len(set(cases))!=5 or len(features)!=19 or len(set(features))!=19:
        raise ValueError('The frozen R118 failure must leave all five cases and nineteen native features unverified')
    for doc,sha in ((previous_plan,old_candidate),(new_plan,candidate_sha256)):
        selected=doc.get('selected',{});actual=[c for values in selected.values() for c in values]
        if (doc.get('candidate_sha256')!=sha or doc.get('arc_integration') is not True or doc.get('arc_lifecycle') is not False
            or doc.get('selected_current_cases')!=5 or actual!=cases or doc.get('native_additional_features')!=features
            or any(doc.get(k) is not True for k in ('arc_native_visual_checks','arc_native_asset_checks','arc_native_pixel_checks',
                'arc_staff_source_pictures','all_logic_requires_all_planned_native_features'))
            or any(doc.get(k) is not False for k in ('arc_native_far_observer','solar_six_vfx','visual_acceptance','audible_acceptance'))):
            raise ValueError('Owned-feedback render recovery retains the complete five-case, nineteen-feature observation scope')
    if (any(previous_plan.get(k)!=new_plan.get(k) for k in ('selected','goals','references','new_batch_scope','boundaries',
            'full_scope_material_review'))
        or new_plan.get('previous_owned_feedback_render_failure')!={'plan_sha256':old_plan_sha,'manifest_sha256':failure_sha}
        or new_plan_sha256==old_plan_sha):
        raise ValueError('Owned-feedback render recovery scope or prior-failure plan binding differs')
    pins={str(access(manifest_path)):failure_sha}
    def pin(row,label):
        path=Path(row['path']).resolve()
        if (path.is_relative_to(client_path) or access(path).stat().st_size!=row['bytes'] or source_digest(path)!=row['sha256']):
            raise ValueError('Frozen owned-feedback render recovery input changed: '+label)
        pins[str(access(path))]=row['sha256'];return path
    artifacts=m['artifacts']
    if set(artifacts)!={'crash','stdout','stderr','process_exit','launch_record','prelaunch','preflight',
            'packaged_receipt','launch_args','local_plan','plan_source','old_tool','addon','candidate','phase_checkpoint'}:
        raise ValueError('R118 original artifact inventory differs')
    runtime_path=pin(new_plan['single_current_package_runtime'],'reviewed single-current-package runtime')
    runtime=load_arc_single_current_package_runtime(new_plan)
    baseline,relocations,baseline_pins=runtime['validate_baseline'](new_plan['active_package_baseline'],manifest_path,client_path)
    pins.update(baseline_pins)
    for key,row in artifacts.items():pin(relocations[key]if key in relocations else row,key)
    read=lambda key:json.loads(access(Path(artifacts[key]['path'])).read_text(encoding='utf-8-sig'))
    launch=read('launch_record');exited=read('process_exit');pre=read('preflight');prelaunch=read('prelaunch')
    if (launch.get('pid')!=3016 or exited.get('pid')!=launch['pid'] or exited.get('actual_process_exit_code')!=4294967295
        or datetime.fromisoformat(exited['ended_at'])<=datetime.fromisoformat(launch['launched_at'])
        or m.get('process_termination')!={'actual_process_exit_code':4294967295,'pid':launch['pid'],'forced':False}
        or launch.get('new_client_created') is not False or launch.get('user_mods_changed') is not False
        or launch.get('candidate_sha256')!=old_candidate or launch.get('plan_sha256')!=old_plan_sha
        or Path(launch['feedback_output']).resolve()!=missing_receipt.parent.resolve()
        or pre.get('exit_code')!=0 or pre.get('source_drift')!=[] or pre.get('candidate_sha256')!=old_candidate
        or pre.get('feedback_plan_sha256')!=old_plan_sha or pre.get('arc_integration') is not True
        or pre.get('arc_lifecycle') is not False or pre.get('selected_current_cases')!=5
        or pre.get('addon_sha256')!=artifacts['addon']['sha256']
        or prelaunch.get('source_drift')!=[] or prelaunch.get('candidate_sha256')!=old_candidate
        or prelaunch.get('plan_sha256')!=old_plan_sha or prelaunch.get('launch_args_sha256')!=artifacts['launch_args']['sha256']
        or prelaunch.get('new_client_created') is not False
        or any(artifacts[k]['sha256']!=old_plan_sha or read(k)!=previous_plan for k in ('local_plan','plan_source'))
        or source_digest(previous_plan_path)!=old_plan_sha or artifacts['candidate']['sha256']!=old_candidate
        or read('packaged_receipt')!=packaged_receipt or packaged_receipt.get('feedback_plan_sha256')!=old_plan_sha
        or packaged_receipt.get('sha256')!=old_candidate or packaged_receipt.get('installed_copy_sha256')!=old_candidate
        or packaged_receipt.get('continuation_attempt')!=118 or packaged_receipt.get('selected_current_cases')!=5
        or artifacts['packaged_receipt']['sha256']!=source_digest(client_path/'packaged-launch-receipt.json')
        or artifacts['launch_args']['sha256']!=source_digest(client_path/'launch.args')
        or artifacts['addon']['sha256']!=source_digest(client_path/'mods/feedback-validation-only.jar')):
        raise ValueError('R118 archive no longer matches the actual failed installed run')
    def argument(name):
        values=[line.split('=',1)[1] for line in arguments if line.startswith('-Ddestiny2mod.'+name+'=')]
        if len(values)!=1:raise ValueError('R118 launch argument differs: '+name)
        return values[0]
    if (argument('guardianFeedbackCandidate')!=old_candidate or argument('guardianFeedbackPlanSha256')!=old_plan_sha
        or Path(argument('guardianFeedbackPlan')).resolve()!=Path(previous_plan_path).resolve()
        or Path(argument('guardianFeedbackOutput')).resolve()!=missing_receipt.parent.resolve()
        or Path(argument('arcIntegrationEvidence')).resolve()!=missing_receipt.parent.resolve()
        or any(argument(k)!=v for k,v in {'guardianFeedbackBatch':'false','arcIntegrationClientSmoke':'true',
            'arcLifecycleClientSmoke':'false','arcNativeVisualChecks':'true','arcNativeAssetChecks':'true',
            'arcNativePixelChecks':'true','arcNativeFarObserver':'false','arcStaffSourcePictures':'true'}.items())):
        raise ValueError('R118 launch scope differs')
    stdout=access(Path(artifacts['stdout']['path'])).read_text(encoding='utf-8-sig')
    crash=access(Path(artifacts['crash']['path'])).read_text(encoding='utf-8-sig')
    error='java.lang.IllegalArgumentException: Only original nonlooping Fists31DE sources declared'
    frames=('NativeFistsMcFeedback$Unit.enqueue(NativeFistsMcFeedback.java:77)',
        'NativeFistsWork13.start(NativeFistsWork13.java:64)',
        'NativeFistsWholeActionScene.start(NativeFistsWholeActionScene.java:104)')
    if any(error not in text or any(frame not in text for frame in frames)for text in(stdout,crash)):
        raise ValueError('Only the actual R118 source18 loop rejection is this feedback retry')
    partial=read('phase_checkpoint')
    recorded_cases=['storms_edge_three_real_F_throws','arc_staff_C_disorienting_selection']
    recorded_features=['arc_staff_native_seven_attack_clips']
    if (m.get('world_entered') is not True or m.get('original_partial_checkpoint_is_not_final_acceptance') is not True
        or m.get('partial_recorded_cases')!=recorded_cases or m.get('partial_recorded_native_features')!=recorded_features
        or partial.get('schema')!=1 or partial.get('status')!='in_progress_phase_checkpoint'
        or partial.get('frozen_candidate_sha256')!=old_candidate or partial.get('frozen_plan_sha256')!=old_plan_sha
        or partial.get('from_phase')!=51 or partial.get('next_phase')!=52
        or partial.get('cases')!=recorded_cases or partial.get('completed_native_features')!=recorded_features
        or partial.get('failed_cases')!=[] or partial.get('failed_native_features')!=m['partial_failed_native_features']
        or m.get('partial_failed_native_features')!=[]
        or any(partial.get(k) is not False for k in ('complete','all_logic_passed','visual_acceptance','audible_acceptance'))
        or previous_plan.get('references')!=[] or new_plan.get('references')!=[]):
        raise ValueError('Preserve the real partial checkpoint without reusing any of it as new-candidate completion')
    checkpoints=m['original_checkpoints'];images=m['original_image_inventory']
    if len(checkpoints)!=15 or len(images)!=24:
        raise ValueError('The original fifteen checkpoints and twenty-four image facts must be retained')
    for row in checkpoints:
        archived=pin(row,'original partial checkpoint')
        actual=missing_receipt.parent/archived.name
        if access(actual).stat().st_size!=row['bytes'] or source_digest(actual)!=row['sha256']:
            raise ValueError('Actual original partial checkpoint changed after its immutable archive')
        pins[str(access(actual))]=row['sha256']
    if checkpoints[-1]['sha256']!=artifacts['phase_checkpoint']['sha256']:
        raise ValueError('The final original phase checkpoint must bind the raw 51-to-52 failure frontier')
    for row in images:
        actual=Path(row['path']).resolve()
        if (actual.parent!=missing_receipt.parent or actual.suffix!='.png'
            or access(actual).stat().st_size!=row['bytes'] or source_digest(actual)!=row['sha256']):
            raise ValueError('Original image inventory changed; image existence is not visual acceptance')
        pins[str(access(actual))]=row['sha256']
    def production(doc):
        rows=doc['production_pins'];mapping={str(Path(r['path']).resolve()):r for r in rows}
        if len(mapping)!=len(rows):raise ValueError('Duplicate production pin in owned-feedback render recovery')
        return mapping
    old_prod=production(previous_plan);new_prod=production(new_plan)
    tool=str(Path(__file__).resolve());tool_relative='tools/weapon_pipeline/package_frozen_client.py'
    old_test=previous_plan['source_pins'];new_test=new_plan['source_pins']
    if (set(old_prod)!=set(new_prod) or set(old_test)!=set(new_test) or m.get('source_pins')!=old_test
        or old_test.get(tool)!=artifacts['old_tool']['sha256'] or new_test.get(tool)!=source_digest(Path(tool))
        or old_test.get(tool)==new_test.get(tool) or any(pre['source_pins'].get(k)!=h for k,h in old_test.items())
        or {**packaged_receipt['test_sources'],**packaged_receipt['test_resources']}!={k:h for k,h in old_test.items() if k!=tool}):
        raise ValueError('R118 original input inventories or reviewed new tool binding differ')
    archive=m['source_archive']
    if (m.get('archive_source_completeness',{}).get('all_previous_production_java_and_all_test_sources') is not True
        or m['archive_source_completeness'].get('previous_test_source_pins')!=38 or len(archive)!=345):
        raise ValueError('The canonical complete R118 source archive is required')
    for relative,row in archive.items():
        pin(row,'source archive '+relative);target=str((ROOT/relative).resolve())
        expected=old_prod[target]['sha256'] if target in old_prod else old_test.get(target)
        if expected!=row['sha256']:raise ValueError('R118 source archive disagrees with its old source pin: '+relative)
    if any(str(Path(k).resolve().relative_to(ROOT)).replace('\\','/') not in archive for k in old_test):
        raise ValueError('R118 old test/tool/resource pin is missing from the raw archive')
    pin(m['source_aggregate'],'R118 source aggregate');pin(m['resources_aggregate'],'R118 resource aggregate')
    repair_path=pin(new_plan['owned_feedback_render_repair'],'reviewed complete feedback loop and clock repair')
    if source_digest(repair_path)!=repair_manifest_sha:
        raise ValueError('Only the frozen complete feedback loop and clock repair is admitted')
    repair=json.loads(access(repair_path).read_text(encoding='utf8'))
    rows=repair['files'];repairs={row['relative']:row for row in rows}
    if len(repairs)!=len(rows) or set(repairs)!=expected_repair_files:
        raise ValueError('Feedback recovery source allowlist differs from the frozen composition')
    changed_main={tool};changed_test={tool}
    for relative,row in repairs.items():
        target=(ROOT/relative).resolve();key=str(target)
        if not target.is_relative_to(ROOT) or relative not in archive:
            raise ValueError('Every feedback repair requires its actual original source archive')
        before_row=archive[relative]
        if relative.startswith('src/main/java/') and key in old_prod:
            expected_before=old_prod[key]['sha256'];changed_main.add(key)
            if old_prod[key]['bytes']!=before_row['bytes']:
                raise ValueError('Old production source byte count differs from its real archived source')
            expected_after=new_prod[key]['sha256'];expected_bytes=new_prod[key]['bytes']
        elif relative.startswith('src/gameTest/java/') and key in old_test:
            expected_before=old_test[key];changed_test.add(key)
            expected_after=new_test[key];expected_bytes=None
        else:
            raise ValueError('Only the original planned feedback production source may change')
        before_path=pin(before_row,relative+' actual old source');before=access(before_path).read_bytes()
        staged=Path(row['staged']).resolve();after=access(staged).read_bytes()
        pin(dict(path=str(staged),sha256=row['sha256'],bytes=len(after)),relative+' reviewed staged source')
        expected=before
        if not row.get('hunks'):raise ValueError('Feedback repair requires its exact reviewed source hunks')
        for hunk in row['hunks']:
            old=hunk['before'].encode('utf8');new=hunk['after'].encode('utf8')
            if expected.count(old)!=1:raise ValueError('Feedback original source hunk is no longer unique')
            expected=expected.replace(old,new,1)
        if (before==after or after!=expected or access(target).read_bytes()!=after
            or row['before_sha256']!=expected_before or row['before_sha256']!=before_row['sha256']
            or row['sha256']!=expected_after or (expected_bytes is not None and expected_bytes!=len(after))
            or ('bytes' in row and row['bytes']!=len(after))):
            raise ValueError('Feedback repair must exactly bind old planned source bytes and reviewed current bytes: '+relative)
    if ({k for k in old_prod if old_prod[k]!=new_prod[k]}!=changed_main
        or {k for k in old_test if old_test[k]!=new_test[k]}!=changed_test):
        raise ValueError('Only the exact feedback composition and published packager may change')
    for k,row in new_prod.items():
        path=Path(k)
        if access(path).stat().st_size!=row['bytes'] or source_digest(path)!=row['sha256']:
            raise ValueError('Production input changed after the reviewed feedback repair: '+k)
        pins[str(access(k))]=row['sha256']
    publication=new_plan['owned_feedback_render_tool_publication']
    pub_path=pin(publication,'actual packager publication');pub=json.loads(access(pub_path).read_text(encoding='utf8'))
    expected_file=dict(relative=tool_relative,before_sha256=artifacts['old_tool']['sha256'],sha256=source_digest(Path(tool)))
    files=pub.get('files',[])
    if (pub.get('production_written') is not True or len(files)!=1
        or {k:files[0].get(k) for k in expected_file}!=expected_file
        or ('bytes' in files[0] and files[0]['bytes']!=access(Path(tool)).stat().st_size)):
        raise ValueError('Owned-feedback render recovery requires the exact actual packager publication')
    stage_path=pin(pub['staging_manifest'],'external packager stage')
    stage=json.loads(access(stage_path).read_text(encoding='utf8'));stage_files=stage.get('files',[])
    if (len(stage_files)!=1 or stage_files[0].get('relative')!=tool_relative
        or stage_files[0].get('before_sha256')!=expected_file['before_sha256']
        or stage_files[0].get('sha256')!=expected_file['sha256'] or stage.get('production_written') is not False
        or stage_files[0].get('bytes')!=access(Path(tool)).stat().st_size):
        raise ValueError('Published packager differs from its reviewed external stage')
    staged=Path(stage_files[0]['staged']).resolve()
    if staged.is_relative_to(client_path) or access(staged).read_bytes()!=access(Path(tool)).read_bytes():
        raise ValueError('Published packager must preserve the reviewed staged LF bytes')
    pins[str(access(staged))]=expected_file['sha256'];pin(pub['production_apply'],'actual packager CAS apply receipt')
    fresh_path=Path(addon_preflight).resolve();fresh=json.loads(access(fresh_path).read_text(encoding='utf8'))
    fresh_plan_path=Path(fresh['feedback_plan']).resolve()
    expected_preflight_pins={**new_test,str(Path(candidate_path).resolve()):candidate_sha256,
        str(client_path/'launch.args'):artifacts['launch_args']['sha256'],str(fresh_plan_path):new_plan_sha256}
    if (fresh_path.is_relative_to(client_path) or fresh.get('exit_code')!=0 or fresh.get('source_drift')!=[]
        or fresh.get('candidate_sha256')!=candidate_sha256 or fresh.get('feedback_plan_sha256')!=new_plan_sha256
        or fresh.get('arc_integration') is not True or fresh.get('arc_lifecycle') is not False
        or fresh.get('selected_current_cases')!=5 or len(expected_preflight_pins)!=len(new_test)+3
        or Path(fresh['candidate']).resolve()!=Path(candidate_path).resolve()
        or fresh_plan_path.is_relative_to(client_path) or source_digest(fresh_plan_path)!=new_plan_sha256
        or json.loads(access(fresh_plan_path).read_text(encoding='utf8'))!=new_plan
        or fresh.get('source_pins')!=expected_preflight_pins
        or any(source_digest(Path(k))!=h for k,h in expected_preflight_pins.items())):
        raise ValueError('Owned-feedback render recovery requires a fresh addon preflight bound to every exact new input')
    addon=Path(fresh['addon']).resolve()
    if addon.is_relative_to(client_path) or source_digest(addon)!=fresh['addon_sha256']:
        raise ValueError('Fresh owned-feedback render recovery addon changed')
    pins.update({str(access(fresh_path)):source_digest(fresh_path),str(access(addon)):fresh['addon_sha256'],**{str(access(k)):h for k,h in expected_preflight_pins.items()}})
    return dict(kind=m['kind'],previous_candidate_sha256=old_candidate,new_candidate_sha256=candidate_sha256,
        previous_plan_sha256=old_plan_sha,failure_manifest_sha256=failure_sha,
        production_repair_manifest_sha256=repair_manifest_sha,production_repair_files=list(repairs),
        active_package_baseline=new_plan['active_package_baseline'],original_JAR_locators_relocated_without_reconstruction=True,
        original_partial_checkpoint_sha256=artifacts['phase_checkpoint']['sha256'],
        original_partial_recorded_cases=m['partial_recorded_cases'],original_partial_recorded_features=m['partial_recorded_native_features'],
        original_partial_failed_native_features=m['partial_failed_native_features'],
        new_candidate_requires_full_five_plus_nineteen_rerun=True,
        all_prior_cases_unverified=True,all_prior_features_unverified=True,real_case_results_fabricated=False,
        process_termination=m['process_termination']),pins

def load_arc_field_origin_single_package_runtime(document):
    row=document['single_current_package_runtime'];path=Path(row['path']).resolve()
    if path!=Path('E:\\destiny2mod-workspace\\research\\runs\\arc-integration-20261028\\client-check\\native-next-20261029\\fists-complete-20261030\\single_current_package.py').resolve()or row['sha256']!='c7d0b8edb7000993e51fa16f1d676e0fa3edab1bb60a5aaca69ce123261276fc'or path.stat().st_size!=row['bytes']or digest(path)!=row['sha256']:
        raise ValueError('R119 field retry runtime differs from the reviewed single-current-package source')
    namespace={'__name__':'_field_origin_single_package_runtime','__file__':str(path)}
    exec(compile(path.read_bytes(),str(path),'exec'),namespace)
    return namespace


def check_arc_owned_field_origin_render_failure(*,manifest_path,client_path,expected_current,candidate_sha256,
        candidate_path,installed_sha256,previous_plan,previous_plan_sha256,new_plan,new_plan_sha256,
        packaged_receipt,missing_receipt,addon_preflight,previous_plan_path,arguments):
    """Retry the exact R119 owned-field-origin render crash while retaining all original partial evidence."""
    from datetime import datetime
    def access(value):
        # Keep ordinary canonical paths for containment and source-identity joins.
        # Only filesystem access/recheck keys need the Windows extended-path form.
        path=Path(value).absolute();raw=str(path);slash=chr(92);prefix=slash+slash+'?'+slash
        if os.name=='nt' and len(raw)>=248 and not raw.startswith(prefix):
            return Path(prefix+'UNC'+slash+raw[2:] if raw.startswith(slash+slash) else prefix+raw)
        return path
    def source_digest(value):
        return digest(access(value))
    client_path=Path(client_path).resolve();manifest_path=Path(manifest_path).resolve()
    failure_sha='930f1b81ea986d5955a5eae1b0692246e2bdee3f62dc567fad4bc24883e6627f'
    old_candidate='250d480e8aabf3b71663d160602fe6999b49ab9c5d866a21bf8049c3c71c13ee'
    old_plan_sha='532ce614fac1f3531cf4eea4641b3184befc6149f3d079aa09a00a26d1398211'
    repair_manifest_sha='4c2824596c48c5f1ee3dce853048876573167a711f8da58e47b26c301f37f034'
    expected_repair_files=set(['src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarFieldOriginAdapter.java', 'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarMaterialGl.java', 'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarMcParticleMrtRenderer.java', 'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarMcParticleRenderer.java'])
    expected_unplanned_files={'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarFieldOriginAdapter.java'}
    if source_digest(manifest_path)!=failure_sha:raise ValueError('Use the canonical frozen R119 render failure manifest.json')
    m=json.loads(access(manifest_path).read_text(encoding='utf8'))
    if (manifest_path.is_relative_to(client_path) or access(missing_receipt).exists() or access(missing_receipt.with_name('startup.json')).exists()
        or m.get('kind')!='arc_owned_field_origin_render_failure' or m.get('attempt')!=119
        or any(m.get(k) is not False for k in ('complete','all_logic_passed','visual_acceptance','audible_acceptance',
            'durable_case_results_available','real_case_results_fabricated'))
        or expected_current!=old_candidate or m.get('frozen_candidate_sha256')!=old_candidate
        or installed_sha256!=old_candidate or candidate_sha256==old_candidate
        or not re.fullmatch('[0-9a-f]{64}',candidate_sha256) or source_digest(candidate_path)!=candidate_sha256
        or previous_plan_sha256!=old_plan_sha or m.get('frozen_plan_sha256')!=old_plan_sha
        or Path(m['client']).resolve()!=client_path or Path(m['missing_receipt']).resolve()!=missing_receipt.resolve()
        or m.get('candidate_immutable_snapshot') is not True or addon_preflight is None):
        raise ValueError('Owned-field-origin render recovery requires the actual exited R119 render failure and a different candidate')
    cases=m['unverified_cases'];features=m['unverified_native_features']
    if len(cases)!=5 or len(set(cases))!=5 or len(features)!=19 or len(set(features))!=19:
        raise ValueError('The frozen R119 failure must leave all five cases and nineteen native features unverified')
    for doc,sha in ((previous_plan,old_candidate),(new_plan,candidate_sha256)):
        selected=doc.get('selected',{});actual=[c for values in selected.values() for c in values]
        if (doc.get('candidate_sha256')!=sha or doc.get('arc_integration') is not True or doc.get('arc_lifecycle') is not False
            or doc.get('selected_current_cases')!=5 or actual!=cases or doc.get('native_additional_features')!=features
            or any(doc.get(k) is not True for k in ('arc_native_visual_checks','arc_native_asset_checks','arc_native_pixel_checks',
                'arc_staff_source_pictures','all_logic_requires_all_planned_native_features'))
            or any(doc.get(k) is not False for k in ('arc_native_far_observer','solar_six_vfx','visual_acceptance','audible_acceptance'))):
            raise ValueError('Owned-field-origin render recovery retains the complete five-case, nineteen-feature observation scope')
    if (any(previous_plan.get(k)!=new_plan.get(k) for k in ('selected','goals','references','new_batch_scope','boundaries',
            'full_scope_material_review'))
        or new_plan.get('previous_owned_field_origin_render_failure')!={'plan_sha256':old_plan_sha,'manifest_sha256':failure_sha}
        or new_plan_sha256==old_plan_sha):
        raise ValueError('Owned-field-origin render recovery scope or prior-failure plan binding differs')
    pins={str(access(manifest_path)):failure_sha}
    def pin(row,label):
        path=Path(row['path']).resolve()
        if (path.is_relative_to(client_path) or access(path).stat().st_size!=row['bytes'] or source_digest(path)!=row['sha256']):
            raise ValueError('Frozen owned-field-origin render recovery input changed: '+label)
        pins[str(access(path))]=row['sha256'];return path
    artifacts=m['artifacts']
    if set(artifacts)!={'crash','stdout','stderr','process_exit','launch_record','prelaunch','preflight',
            'packaged_receipt','launch_args','local_plan','plan_source','old_tool','addon','candidate','phase_checkpoint','exit_cleanup'}:
        raise ValueError('R119 original artifact inventory differs')
    runtime_path=pin(new_plan['single_current_package_runtime'],'reviewed single-current-package runtime')
    runtime=load_arc_field_origin_single_package_runtime(new_plan)
    baseline,relocations,baseline_pins=runtime['validate_baseline'](new_plan['active_package_baseline'],manifest_path,client_path)
    pins.update(baseline_pins)
    for key,row in artifacts.items():pin(relocations[key]if key in relocations else row,key)
    read=lambda key:json.loads(access(Path(artifacts[key]['path'])).read_text(encoding='utf-8-sig'))
    launch=read('launch_record');exited=read('process_exit');pre=read('preflight');prelaunch=read('prelaunch')
    if (launch.get('pid')!=19316 or exited.get('pid')!=launch['pid'] or exited.get('actual_process_exit_code')!=4294967295
        or datetime.fromisoformat(exited['ended_at'])<=datetime.fromisoformat(launch['launched_at'])
        or m.get('process_termination')!={'actual_process_exit_code':4294967295,'pid':launch['pid'],'forced':False}
        or launch.get('new_client_created') is not False or launch.get('user_mods_changed') is not False
        or launch.get('candidate_sha256')!=old_candidate or launch.get('plan_sha256')!=old_plan_sha
        or Path(launch['feedback_output']).resolve()!=missing_receipt.parent.resolve()
        or pre.get('exit_code')!=0 or pre.get('source_drift')!=[] or pre.get('candidate_sha256')!=old_candidate
        or pre.get('feedback_plan_sha256')!=old_plan_sha or pre.get('arc_integration') is not True
        or pre.get('arc_lifecycle') is not False or pre.get('selected_current_cases')!=5
        or pre.get('addon_sha256')!=artifacts['addon']['sha256']
        or prelaunch.get('source_drift')!=[] or prelaunch.get('candidate_sha256')!=old_candidate
        or prelaunch.get('plan_sha256')!=old_plan_sha or prelaunch.get('launch_args_sha256')!=artifacts['launch_args']['sha256']
        or prelaunch.get('new_client_created') is not False
        or any(artifacts[k]['sha256']!=old_plan_sha or read(k)!=previous_plan for k in ('local_plan','plan_source'))
        or source_digest(previous_plan_path)!=old_plan_sha or artifacts['candidate']['sha256']!=old_candidate
        or read('packaged_receipt')!=packaged_receipt or packaged_receipt.get('feedback_plan_sha256')!=old_plan_sha
        or packaged_receipt.get('sha256')!=old_candidate or packaged_receipt.get('installed_copy_sha256')!=old_candidate
        or packaged_receipt.get('continuation_attempt')!=119 or packaged_receipt.get('selected_current_cases')!=5
        or artifacts['packaged_receipt']['sha256']!=source_digest(client_path/'packaged-launch-receipt.json')
        or artifacts['launch_args']['sha256']!=source_digest(client_path/'launch.args')
        or artifacts['addon']['sha256']!=source_digest(client_path/'mods/feedback-validation-only.jar')):
        raise ValueError('R119 archive no longer matches the actual failed installed run')
    def argument(name):
        values=[line.split('=',1)[1] for line in arguments if line.startswith('-Ddestiny2mod.'+name+'=')]
        if len(values)!=1:raise ValueError('R119 launch argument differs: '+name)
        return values[0]
    if (argument('guardianFeedbackCandidate')!=old_candidate or argument('guardianFeedbackPlanSha256')!=old_plan_sha
        or Path(argument('guardianFeedbackPlan')).resolve()!=Path(previous_plan_path).resolve()
        or Path(argument('guardianFeedbackOutput')).resolve()!=missing_receipt.parent.resolve()
        or Path(argument('arcIntegrationEvidence')).resolve()!=missing_receipt.parent.resolve()
        or any(argument(k)!=v for k,v in {'guardianFeedbackBatch':'false','arcIntegrationClientSmoke':'true',
            'arcLifecycleClientSmoke':'false','arcNativeVisualChecks':'true','arcNativeAssetChecks':'true',
            'arcNativePixelChecks':'true','arcNativeFarObserver':'false','arcStaffSourcePictures':'true'}.items())):
        raise ValueError('R119 launch scope differs')
    stdout=access(Path(artifacts['stdout']['path'])).read_text(encoding='utf-8-sig')
    crash=access(Path(artifacts['crash']['path'])).read_text(encoding='utf-8-sig')
    error='java.lang.IllegalArgumentException: A non-field shader received a field origin'
    frames=('NativeSolarMaterialGl.fieldOriginShift(NativeSolarMaterialGl.java:724)',
        'NativeSolarMcParticleRenderer.draw(NativeSolarMcParticleRenderer.java:249)',
        'NativeSolarMcParticleMrtRenderer.prepareFields(NativeSolarMcParticleMrtRenderer.java:81)')
    if any(error not in text or any(frame not in text for frame in frames)for text in(stdout,crash)):
        raise ValueError('Only the actual R119 field-origin transport crash is this retry')
    cleanup=read('exit_cleanup')
    if (cleanup.get('actual_process_exit')!=exited or cleanup.get('current_R10_package_preserved')is not True
        or cleanup.get('research_JARs_remaining')!=0 or cleanup.get('global_GC_run')is not False
        or any(access(p).exists()and(Path(p).resolve()!=Path(candidate_path).resolve()or source_digest(p)!=candidate_sha256)
            for p in cleanup['removed_aliases'])
        or any(access(p).exists()for p in cleanup['collected_exact_unaliased_objects'])):
        raise ValueError('Retain the actual R119 single-package cleanup and do not recreate its removed inputs')
    partial=read('phase_checkpoint')
    recorded_cases=['storms_edge_three_real_F_throws','arc_staff_C_disorienting_selection']
    recorded_features=['arc_staff_native_seven_attack_clips']
    if (m.get('world_entered') is not True or m.get('original_partial_checkpoint_is_not_final_acceptance') is not True
        or m.get('partial_recorded_cases')!=recorded_cases or m.get('partial_recorded_native_features')!=recorded_features
        or partial.get('schema')!=1 or partial.get('status')!='in_progress_phase_checkpoint'
        or partial.get('frozen_candidate_sha256')!=old_candidate or partial.get('frozen_plan_sha256')!=old_plan_sha
        or partial.get('from_phase')!=51 or partial.get('next_phase')!=52
        or partial.get('cases')!=recorded_cases or partial.get('completed_native_features')!=recorded_features
        or partial.get('failed_cases')!=[] or partial.get('failed_native_features')!=m['partial_failed_native_features']
        or m.get('partial_failed_native_features')!=[]
        or any(partial.get(k) is not False for k in ('complete','all_logic_passed','visual_acceptance','audible_acceptance'))
        or previous_plan.get('references')!=[] or new_plan.get('references')!=[]):
        raise ValueError('Preserve the real partial checkpoint without reusing any of it as new-candidate completion')
    checkpoints=m['original_checkpoints'];images=m['original_image_inventory']
    if len(checkpoints)!=15 or len(images)!=25:
        raise ValueError('The original fifteen checkpoints and twenty-five image facts must be retained')
    for row in checkpoints:
        archived=pin(row,'original partial checkpoint')
        actual=missing_receipt.parent/archived.name
        if access(actual).stat().st_size!=row['bytes'] or source_digest(actual)!=row['sha256']:
            raise ValueError('Actual original partial checkpoint changed after its immutable archive')
        pins[str(access(actual))]=row['sha256']
    if checkpoints[-1]['sha256']!=artifacts['phase_checkpoint']['sha256']:
        raise ValueError('The final original phase checkpoint must bind the raw 51-to-52 failure frontier')
    for row in images:
        pin(row['archived_copy'],'original image archived bytes')
        if row['archived_copy']['sha256']!=row['sha256']:raise ValueError('Original image and archived copy differ')
        actual=Path(row['path']).resolve()
        if (actual.parent!=missing_receipt.parent or actual.suffix!='.png'
            or access(actual).stat().st_size!=row['bytes'] or source_digest(actual)!=row['sha256']):
            raise ValueError('Original image inventory changed; image existence is not visual acceptance')
        pins[str(access(actual))]=row['sha256']
    def production(doc):
        rows=doc['production_pins'];mapping={str(Path(r['path']).resolve()):r for r in rows}
        if len(mapping)!=len(rows):raise ValueError('Duplicate production pin in owned-field-origin render recovery')
        return mapping
    old_prod=production(previous_plan);new_prod=production(new_plan)
    tool=str(Path(__file__).resolve());tool_relative='tools/weapon_pipeline/package_frozen_client.py'
    old_test=previous_plan['source_pins'];new_test=new_plan['source_pins']
    unplanned=m.get('unplanned_source_before',{})
    added={str((ROOT/r).resolve())for r in expected_unplanned_files}
    if (set(unplanned)!=expected_unplanned_files or set(new_prod)!=set(old_prod)|added or set(old_test)!=set(new_test) or m.get('source_pins')!=old_test
        or old_test.get(tool)!=artifacts['old_tool']['sha256'] or new_test.get(tool)!=source_digest(Path(tool))
        or old_test.get(tool)==new_test.get(tool) or any(pre['source_pins'].get(k)!=h for k,h in old_test.items())
        or {**packaged_receipt['test_sources'],**packaged_receipt['test_resources']}!={k:h for k,h in old_test.items() if k!=tool}):
        raise ValueError('R119 original input inventories or reviewed new tool binding differ')
    archive=m['source_archive']
    if (m.get('archive_source_completeness',{}).get('all_previous_production_java_and_all_test_sources') is not True
        or m['archive_source_completeness'].get('previous_test_source_pins')!=38 or len(archive)!=345):
        raise ValueError('The canonical complete R119 source archive is required')
    for relative,row in archive.items():
        pin(row,'source archive '+relative);target=str((ROOT/relative).resolve())
        expected=old_prod[target]['sha256'] if target in old_prod else old_test.get(target)
        if expected!=row['sha256']:raise ValueError('R119 source archive disagrees with its old source pin: '+relative)
    if any(str(Path(k).resolve().relative_to(ROOT)).replace('\\','/') not in archive for k in old_test):
        raise ValueError('R119 old test/tool/resource pin is missing from the raw archive')
    pin(m['source_aggregate'],'R119 source aggregate');pin(m['resources_aggregate'],'R119 resource aggregate')
    repair_path=pin(new_plan['owned_field_origin_render_repair'],'reviewed complete feedback field transport repair')
    if source_digest(repair_path)!=repair_manifest_sha:
        raise ValueError('Only the frozen complete feedback field transport repair is admitted')
    repair=json.loads(access(repair_path).read_text(encoding='utf8'))
    native_proof=pin(new_plan['owned_field_origin_native_output_proof'],'current full-scope field output proof')
    reader_review=pin(new_plan['owned_field_origin_independent_source_review'],'independent raw field transport review')
    if source_digest(native_proof)!='00e96dff50066820ef53871cc7bbdcd4bd4435f0c162463b4abce9245572ed46'or source_digest(reader_review)!='14184e2293cbfcf562b8bd1d9b6b0baab1636706fd3c6b4c52d8e99c3d3df34e':
        raise ValueError('The exact full-scope field source proof and independent raw review are required')
    category_path=pin(new_plan['owned_field_origin_category_source_proof'],'complete actual category and pass-output source domain')
    category_review=pin(new_plan['owned_field_origin_category_independent_review'],'independent complete MRT category source review')
    if source_digest(category_path)!='47e61757edaa23d6d14a4902b5b1e4559204e98bdba948c69b0fccf3087a1c69'or source_digest(category_review)!='4fbce513493e6a7f56b83a09aab5831c32bcb22284c7875341201f1789e414bb':
        raise ValueError('The exact category v3 source proof and reviewed MRT extension are required')
    category=json.loads(access(category_path).read_text(encoding='utf8'))
    pin(category['actual_pass_output_ABI_join'],'all232 actual output ABI joins')
    category_v2=json.loads(access(pin(category['previous_manifest'],'category source v2')).read_text(encoding='utf8'))
    for name in ['category21_current_and_equivalence','source_proof','domain','consumers']:
        pin(category_v2[name],'actual category contract '+name)
    rows=repair['files'];repairs={row['relative']:row for row in rows}
    if len(repairs)!=len(rows) or set(repairs)!=expected_repair_files:
        raise ValueError('Feedback recovery source allowlist differs from the frozen composition')
    for relative,row in unplanned.items():
        key=str((ROOT/relative).resolve())
        if row.get('previously_plan_pinned')is not False or key in old_prod or relative in archive or Path(row['actual_source_path']).resolve()!=ROOT/relative:
            raise ValueError('Unplanned Adapter must not be presented as an old production/source pin')
        pin(row['source_before'],'actual previously unplanned Adapter source before')
        old_class=pin(row['old_candidate_class'],'actual old candidate Adapter class')
        with zipfile.ZipFile(access(relocations['candidate']['path']))as old_jar:
            if hashlib.sha256(old_jar.read(row['old_candidate_class']['entry'])).hexdigest()!=row['old_candidate_class']['sha256']:
                raise ValueError('Captured Adapter class differs from the actual current old candidate')
    changed_main={tool};changed_test={tool}
    for relative,row in repairs.items():
        target=(ROOT/relative).resolve();key=str(target)
        if not target.is_relative_to(ROOT) or relative not in set(archive)|set(unplanned):
            raise ValueError('Every field repair needs its actual planned archive or explicit unplanned capture')
        before_row=unplanned[relative]['source_before']if relative in unplanned else archive[relative]
        if relative in unplanned:
            expected_before=before_row['sha256'];changed_main.add(key)
            expected_after=new_prod[key]['sha256'];expected_bytes=new_prod[key]['bytes']
        elif relative.startswith('src/main/java/') and key in old_prod:
            expected_before=old_prod[key]['sha256'];changed_main.add(key)
            if old_prod[key]['bytes']!=before_row['bytes']:
                raise ValueError('Old production source byte count differs from its real archived source')
            expected_after=new_prod[key]['sha256'];expected_bytes=new_prod[key]['bytes']
        elif relative.startswith('src/gameTest/java/') and key in old_test:
            expected_before=old_test[key];changed_test.add(key)
            expected_after=new_test[key];expected_bytes=None
        else:
            raise ValueError('Only the three planned transport sources and explicit unplanned Adapter may change')
        before_path=pin(before_row,relative+' actual old source');before=access(before_path).read_bytes()
        staged=Path(row['staged']).resolve();after=access(staged).read_bytes()
        pin(dict(path=str(staged),sha256=row['sha256'],bytes=len(after)),relative+' reviewed staged source')
        expected=before
        if not row.get('hunks'):raise ValueError('Feedback repair requires its exact reviewed source hunks')
        for hunk in row['hunks']:
            old=hunk['before'].encode('utf8');new=hunk['after'].encode('utf8')
            if expected.count(old)!=1:raise ValueError('Feedback original source hunk is no longer unique')
            expected=expected.replace(old,new,1)
        if (before==after or after!=expected or access(target).read_bytes()!=after
            or row['before_sha256']!=expected_before or row['before_sha256']!=before_row['sha256']
            or row['sha256']!=expected_after or (expected_bytes is not None and expected_bytes!=len(after))
            or ('bytes' in row and row['bytes']!=len(after))):
            raise ValueError('Feedback repair must exactly bind old planned source bytes and reviewed current bytes: '+relative)
    if ({k for k in old_prod if old_prod[k]!=new_prod[k]}|added!=changed_main
        or {k for k in old_test if old_test[k]!=new_test[k]}!=changed_test):
        raise ValueError('Only the exact feedback composition and published packager may change')
    for k,row in new_prod.items():
        path=Path(k)
        if access(path).stat().st_size!=row['bytes'] or source_digest(path)!=row['sha256']:
            raise ValueError('Production input changed after the reviewed feedback repair: '+k)
        pins[str(access(k))]=row['sha256']
    publication=new_plan['owned_field_origin_render_tool_publication']
    pub_path=pin(publication,'actual packager publication');pub=json.loads(access(pub_path).read_text(encoding='utf8'))
    expected_file=dict(relative=tool_relative,before_sha256=artifacts['old_tool']['sha256'],sha256=source_digest(Path(tool)))
    files=pub.get('files',[])
    if (pub.get('production_written') is not True or len(files)!=1
        or {k:files[0].get(k) for k in expected_file}!=expected_file
        or ('bytes' in files[0] and files[0]['bytes']!=access(Path(tool)).stat().st_size)):
        raise ValueError('Owned-field-origin render recovery requires the exact actual packager publication')
    stage_path=pin(pub['staging_manifest'],'external packager stage')
    stage=json.loads(access(stage_path).read_text(encoding='utf8'));stage_files=stage.get('files',[])
    if (len(stage_files)!=1 or stage_files[0].get('relative')!=tool_relative
        or stage_files[0].get('before_sha256')!=expected_file['before_sha256']
        or stage_files[0].get('sha256')!=expected_file['sha256'] or stage.get('production_written') is not False
        or stage_files[0].get('bytes')!=access(Path(tool)).stat().st_size):
        raise ValueError('Published packager differs from its reviewed external stage')
    staged=Path(stage_files[0]['staged']).resolve()
    if staged.is_relative_to(client_path) or access(staged).read_bytes()!=access(Path(tool)).read_bytes():
        raise ValueError('Published packager must preserve the reviewed staged LF bytes')
    pins[str(access(staged))]=expected_file['sha256'];pin(pub['production_apply'],'actual packager CAS apply receipt')
    fresh_path=Path(addon_preflight).resolve();fresh=json.loads(access(fresh_path).read_text(encoding='utf8'))
    fresh_plan_path=Path(fresh['feedback_plan']).resolve()
    expected_preflight_pins={**new_test,str(Path(candidate_path).resolve()):candidate_sha256,
        str(client_path/'launch.args'):artifacts['launch_args']['sha256'],str(fresh_plan_path):new_plan_sha256}
    if (fresh_path.is_relative_to(client_path) or fresh.get('exit_code')!=0 or fresh.get('source_drift')!=[]
        or fresh.get('candidate_sha256')!=candidate_sha256 or fresh.get('feedback_plan_sha256')!=new_plan_sha256
        or fresh.get('arc_integration') is not True or fresh.get('arc_lifecycle') is not False
        or fresh.get('selected_current_cases')!=5 or len(expected_preflight_pins)!=len(new_test)+3
        or Path(fresh['candidate']).resolve()!=Path(candidate_path).resolve()
        or fresh_plan_path.is_relative_to(client_path) or source_digest(fresh_plan_path)!=new_plan_sha256
        or json.loads(access(fresh_plan_path).read_text(encoding='utf8'))!=new_plan
        or fresh.get('source_pins')!=expected_preflight_pins
        or any(source_digest(Path(k))!=h for k,h in expected_preflight_pins.items())):
        raise ValueError('Owned-field-origin render recovery requires a fresh addon preflight bound to every exact new input')
    addon=Path(fresh['addon']).resolve()
    if addon.is_relative_to(client_path) or source_digest(addon)!=fresh['addon_sha256']:
        raise ValueError('Fresh owned-field-origin render recovery addon changed')
    pins.update({str(access(fresh_path)):source_digest(fresh_path),str(access(addon)):fresh['addon_sha256'],**{str(access(k)):h for k,h in expected_preflight_pins.items()}})
    return dict(kind=m['kind'],previous_candidate_sha256=old_candidate,new_candidate_sha256=candidate_sha256,
        previous_plan_sha256=old_plan_sha,failure_manifest_sha256=failure_sha,
        production_repair_manifest_sha256=repair_manifest_sha,production_repair_files=list(repairs),
        active_package_baseline=new_plan['active_package_baseline'],original_JAR_locators_relocated_without_reconstruction=True,
        original_partial_checkpoint_sha256=artifacts['phase_checkpoint']['sha256'],
        original_partial_recorded_cases=m['partial_recorded_cases'],original_partial_recorded_features=m['partial_recorded_native_features'],
        original_partial_failed_native_features=m['partial_failed_native_features'],
        new_candidate_requires_full_five_plus_nineteen_rerun=True,
        all_prior_cases_unverified=True,all_prior_features_unverified=True,real_case_results_fabricated=False,
        process_termination=m['process_termination']),pins

def continue_feedback_batch(client_path, jar, plan, expected_plan_sha256, expected_current, addon_preflight=None,
                            continue_arc_segment=False,continue_arc_lifecycle_segment=False,previous_recorder_failure=None,previous_addon_bootstrap_failure=None,continue_solar_regression_segment=False,previous_production_bootstrap_failure=None,previous_production_render_failure=None,previous_resource_bytes_bootstrap_failure=None,previous_resource_address_bootstrap_failure=None,previous_owned_geometry_render_failure=None,previous_owned_socket_render_failure=None,previous_owned_tfx_render_failure=None,previous_owned_lifecycle_render_failure=None,previous_owned_channel_query_render_failure=None,previous_owned_feedback_render_failure=None,previous_owned_field_origin_render_failure=None):
    """Reuse an isolated client for interrupted/failed goals or a next candidate.

    A completed logic-pass batch may proceed only when its receipt explicitly
    records visual_acceptance=False and the candidate SHA changes. All existing
    identity, exited-process, managed-client, source/preflight and frozen
    multi-goal plan gates still apply. The explicit Arc option permits only a
    pinned, disjoint Solar-to-Arc segment on the same completed candidate. The
    separate lifecycle option permits exactly four new cases after Arc's five.
    Keep prior results and dependencies in place. Only the candidate alias,
    frozen plan and launch arguments change. Reuse an unchanged addon, or use
    the existing compile preflight when the remaining goals need new inputs.
    """
    if sum(bool(v) for v in (continue_arc_segment,continue_arc_lifecycle_segment,previous_recorder_failure,previous_addon_bootstrap_failure,continue_solar_regression_segment,previous_production_bootstrap_failure,previous_production_render_failure,previous_resource_bytes_bootstrap_failure,previous_resource_address_bootstrap_failure,previous_owned_geometry_render_failure,previous_owned_socket_render_failure,previous_owned_tfx_render_failure,previous_owned_lifecycle_render_failure,previous_owned_channel_query_render_failure,previous_owned_feedback_render_failure,previous_owned_field_origin_render_failure))>1:
        raise ValueError('Choose only one explicit Arc segment transition')
    explicit_segment=continue_arc_segment or continue_arc_lifecycle_segment or continue_solar_regression_segment
    recorder_recovery=previous_recorder_failure is not None
    bootstrap_recovery=previous_addon_bootstrap_failure is not None
    production_bootstrap_recovery=previous_production_bootstrap_failure is not None
    production_render_recovery=previous_production_render_failure is not None
    resource_bytes_bootstrap_recovery=previous_resource_bytes_bootstrap_failure is not None
    resource_address_bootstrap_recovery=previous_resource_address_bootstrap_failure is not None
    owned_geometry_render_recovery=previous_owned_geometry_render_failure is not None
    owned_socket_render_recovery=previous_owned_socket_render_failure is not None
    owned_tfx_render_recovery=previous_owned_tfx_render_failure is not None
    owned_lifecycle_render_recovery=previous_owned_lifecycle_render_failure is not None
    owned_channel_query_render_recovery=previous_owned_channel_query_render_failure is not None
    owned_feedback_render_recovery=previous_owned_feedback_render_failure is not None
    owned_field_origin_render_recovery=previous_owned_field_origin_render_failure is not None
    client_path,jar=Path(client_path).resolve(),Path(jar).resolve()
    store=ArtifactStore();store.safe(client_path,False)
    receipt_path=client_path/'packaged-launch-receipt.json'
    receipt=json.loads(receipt_path.read_text(encoding='utf8'))
    if not receipt.get('feedback_batch') or receipt['sha256']!=expected_current:
        raise ValueError('Expected the exact current feedback candidate')
    installed=client_path/'mods'/jar.name
    installed_sha256=digest(installed)
    if installed_sha256!=expected_current:raise ValueError('Client candidate changed')
    record=next(r for r in store.records() if r['token']==receipt['artifact_token'])
    if record['family']!='frozen-client' or record['state']=='retired' or record['paths']!=[str(client_path)]:
        raise ValueError('Existing managed client differs')
    query='@(Get-CimInstance Win32_Process | Select-Object ProcessId,ParentProcessId,CommandLine) | ConvertTo-Json -Compress'
    result=subprocess.run(['powershell','-NoProfile','-Command',query],capture_output=True,text=True,encoding='utf8',check=True)
    processes=json.loads(result.stdout.strip() or '[]')
    if isinstance(processes,dict):processes=[processes]
    parents={p['ProcessId']:p['ParentProcessId'] for p in processes}
    operators=set();pid=os.getpid()
    while pid and pid not in operators:
        operators.add(pid);pid=parents.get(pid)
    if any(p['ProcessId'] not in operators and client_path.as_posix().casefold() in
           (p.get('CommandLine') or '').replace('\\','/').casefold() for p in processes):
        raise ValueError('The previous client must have exited')
    previous=Path(receipt.get('feedback_output',client_path/'guardian-feedback-batch'))/'receipt.json'
    missing_receipt=previous
    if recorder_recovery or bootstrap_recovery or production_bootstrap_recovery or production_render_recovery or resource_bytes_bootstrap_recovery or resource_address_bootstrap_recovery or owned_geometry_render_recovery or owned_socket_render_recovery or owned_tfx_render_recovery or owned_lifecycle_render_recovery or owned_channel_query_render_recovery or owned_feedback_render_recovery or owned_field_origin_render_recovery:
        if previous.exists():raise ValueError('Recorder failure recovery is only for a missing original receipt')
        previous=store.safe(Path(previous_owned_field_origin_render_failure if owned_field_origin_render_recovery else previous_owned_feedback_render_failure if owned_feedback_render_recovery else previous_owned_channel_query_render_failure if owned_channel_query_render_recovery else previous_owned_lifecycle_render_failure if owned_lifecycle_render_recovery else previous_owned_tfx_render_failure if owned_tfx_render_recovery else previous_owned_socket_render_failure if owned_socket_render_recovery else previous_owned_geometry_render_failure if owned_geometry_render_recovery else previous_resource_address_bootstrap_failure if resource_address_bootstrap_recovery else previous_resource_bytes_bootstrap_failure if resource_bytes_bootstrap_recovery else previous_production_render_failure if production_render_recovery else previous_production_bootstrap_failure if production_bootstrap_recovery else previous_addon_bootstrap_failure if bootstrap_recovery else previous_recorder_failure).resolve(),False)
        previous_bytes=previous.read_bytes();old=json.loads(previous_bytes)
    elif previous.is_file():
        previous_bytes=previous.read_bytes();old=json.loads(previous_bytes)
    else:
        # The observed preworld plan error writes startup.json, never a world
        # receipt. Preserve that raw failure; do not manufacture a passed run.
        startup=previous.with_name('startup.json')
        previous_bytes=startup.read_bytes();old=json.loads(previous_bytes)
        if (not old.get('error') or old.get('world_open_requested') is not False
                or old.get('real_world_ready') is not False
                or old.get('integrated_server_present') is not False
                or old.get('completed_cases')!=0):
            raise ValueError('Only the recorded zero-case preworld failure can continue without a world receipt')
        previous=startup
    completed_logic_pass=bool(old.get('complete') and old.get('all_logic_passed'))
    if not explicit_segment and (old.get('frozen_candidate_sha256')!=expected_current or (completed_logic_pass and
            (old.get('visual_acceptance') is not False or digest(jar)==expected_current))):
        raise ValueError('Completed logic-pass reuse requires explicit visual non-acceptance and a different candidate')
    plan,document,pins=feedback_plan_inputs(jar,plan,expected_plan_sha256)
    if document.get('status')!='frozen_ready_to_launch':raise ValueError('Freeze the remaining multi-issue goals first')
    segment_proof=None;lifecycle_segment_proof=None;solar_segment_proof=None;recorder_failure_proof=None;bootstrap_failure_proof=None;production_bootstrap_failure_proof=None;production_render_failure_proof=None;resource_bytes_bootstrap_failure_proof=None;resource_address_bootstrap_failure_proof=None;owned_geometry_render_failure_proof=None;owned_socket_render_failure_proof=None;owned_tfx_render_failure_proof=None;owned_lifecycle_render_failure_proof=None;owned_channel_query_render_failure_proof=None;owned_feedback_render_failure_proof=None;owned_field_origin_render_failure_proof=None;single_package_transition=None;segment_pins={}
    if explicit_segment or recorder_recovery or bootstrap_recovery or production_bootstrap_recovery or production_render_recovery or resource_bytes_bootstrap_recovery or resource_address_bootstrap_recovery or owned_geometry_render_recovery or owned_socket_render_recovery or owned_tfx_render_recovery or owned_lifecycle_render_recovery or owned_channel_query_render_recovery or owned_feedback_render_recovery or owned_field_origin_render_recovery:
        launch_bytes=(client_path/'launch.args').read_bytes()
        arguments=[line.strip().strip('"') for line in launch_bytes.decode('utf8').splitlines()]
        prefix='-Ddestiny2mod.guardianFeedbackPlan='
        prior_plan_values=[line[len(prefix):].strip('"') for line in arguments if line.startswith(prefix)]
        if len(prior_plan_values)!=1:raise ValueError('Arc segment requires one actual frozen plan in current launch.args')
        prior_plan_path=store.safe(Path(prior_plan_values[0]).resolve(),False)
        if not prior_plan_path.is_relative_to(client_path):raise ValueError('Arc segment previous plan must be the local frozen client copy')
        prior_plan_bytes=prior_plan_path.read_bytes();prior_plan=json.loads(prior_plan_bytes)
        prior_plan_sha256=hashlib.sha256(prior_plan_bytes).hexdigest()
        previous_receipt_sha256=hashlib.sha256(previous_bytes).hexdigest()
        transition=dict(expected_current=expected_current,candidate_sha256=digest(jar),
            installed_sha256=installed_sha256,packaged_receipt=receipt,previous_receipt=old,
            previous_receipt_sha256=previous_receipt_sha256,previous_plan=prior_plan,previous_plan_sha256=prior_plan_sha256,
            new_plan=document,new_plan_sha256=expected_plan_sha256,addon_preflight=addon_preflight)
        if owned_field_origin_render_recovery:
            owned_field_origin_render_failure_proof,recovery_pins=check_arc_owned_field_origin_render_failure(
                manifest_path=previous,client_path=client_path,expected_current=expected_current,candidate_sha256=digest(jar),
                candidate_path=jar,installed_sha256=installed_sha256,previous_plan=prior_plan,previous_plan_sha256=prior_plan_sha256,
                new_plan=document,new_plan_sha256=expected_plan_sha256,packaged_receipt=receipt,missing_receipt=missing_receipt,
                addon_preflight=addon_preflight,previous_plan_path=prior_plan_path,arguments=arguments)
            segment_pins.update(recovery_pins)
        elif owned_feedback_render_recovery:
            owned_feedback_render_failure_proof,recovery_pins=check_arc_owned_feedback_render_failure(
                manifest_path=previous,client_path=client_path,expected_current=expected_current,candidate_sha256=digest(jar),
                candidate_path=jar,installed_sha256=installed_sha256,previous_plan=prior_plan,previous_plan_sha256=prior_plan_sha256,
                new_plan=document,new_plan_sha256=expected_plan_sha256,packaged_receipt=receipt,missing_receipt=missing_receipt,
                addon_preflight=addon_preflight,previous_plan_path=prior_plan_path,arguments=arguments)
            segment_pins.update(recovery_pins)
        elif owned_channel_query_render_recovery:
            owned_channel_query_render_failure_proof,recovery_pins=check_arc_owned_channel_query_render_failure(
                manifest_path=previous,client_path=client_path,expected_current=expected_current,candidate_sha256=digest(jar),
                candidate_path=jar,installed_sha256=installed_sha256,previous_plan=prior_plan,previous_plan_sha256=prior_plan_sha256,
                new_plan=document,new_plan_sha256=expected_plan_sha256,packaged_receipt=receipt,missing_receipt=missing_receipt,
                addon_preflight=addon_preflight,previous_plan_path=prior_plan_path,arguments=arguments)
            segment_pins.update(recovery_pins)
        elif owned_lifecycle_render_recovery:
            owned_lifecycle_render_failure_proof,recovery_pins=check_arc_owned_lifecycle_render_failure(
                manifest_path=previous,client_path=client_path,expected_current=expected_current,candidate_sha256=digest(jar),
                candidate_path=jar,installed_sha256=installed_sha256,previous_plan=prior_plan,previous_plan_sha256=prior_plan_sha256,
                new_plan=document,new_plan_sha256=expected_plan_sha256,packaged_receipt=receipt,missing_receipt=missing_receipt,
                addon_preflight=addon_preflight,previous_plan_path=prior_plan_path,arguments=arguments)
            segment_pins.update(recovery_pins)
        elif owned_tfx_render_recovery:
            owned_tfx_render_failure_proof,recovery_pins=check_arc_owned_tfx_render_failure(
                manifest_path=previous,client_path=client_path,expected_current=expected_current,candidate_sha256=digest(jar),
                candidate_path=jar,installed_sha256=installed_sha256,previous_plan=prior_plan,previous_plan_sha256=prior_plan_sha256,
                new_plan=document,new_plan_sha256=expected_plan_sha256,packaged_receipt=receipt,missing_receipt=missing_receipt,
                addon_preflight=addon_preflight,previous_plan_path=prior_plan_path,arguments=arguments)
            segment_pins.update(recovery_pins)
        elif owned_socket_render_recovery:
            owned_socket_render_failure_proof,recovery_pins=check_arc_owned_socket_render_failure(
                manifest_path=previous,client_path=client_path,expected_current=expected_current,candidate_sha256=digest(jar),
                candidate_path=jar,installed_sha256=installed_sha256,previous_plan=prior_plan,previous_plan_sha256=prior_plan_sha256,
                new_plan=document,new_plan_sha256=expected_plan_sha256,packaged_receipt=receipt,missing_receipt=missing_receipt,
                addon_preflight=addon_preflight,previous_plan_path=prior_plan_path,arguments=arguments)
            segment_pins.update(recovery_pins)
        elif owned_geometry_render_recovery:
            owned_geometry_render_failure_proof,recovery_pins=check_arc_owned_geometry_render_failure(
                manifest_path=previous,client_path=client_path,expected_current=expected_current,candidate_sha256=digest(jar),
                candidate_path=jar,installed_sha256=installed_sha256,previous_plan=prior_plan,previous_plan_sha256=prior_plan_sha256,
                new_plan=document,new_plan_sha256=expected_plan_sha256,packaged_receipt=receipt,missing_receipt=missing_receipt,
                addon_preflight=addon_preflight,previous_plan_path=prior_plan_path,arguments=arguments)
            segment_pins.update(recovery_pins)
        elif resource_address_bootstrap_recovery:
            resource_address_bootstrap_failure_proof,recovery_pins=check_arc_resource_address_bootstrap_failure(
                manifest_path=previous,client_path=client_path,expected_current=expected_current,candidate_sha256=digest(jar),
                candidate_path=jar,installed_sha256=installed_sha256,previous_plan=prior_plan,previous_plan_sha256=prior_plan_sha256,
                new_plan=document,new_plan_sha256=expected_plan_sha256,packaged_receipt=receipt,missing_receipt=missing_receipt,
                addon_preflight=addon_preflight,previous_plan_path=prior_plan_path,arguments=arguments)
            segment_pins.update(recovery_pins)
        elif resource_bytes_bootstrap_recovery:
            resource_bytes_bootstrap_failure_proof,recovery_pins=check_arc_resource_bytes_bootstrap_failure(
                manifest_path=previous,client_path=client_path,expected_current=expected_current,candidate_sha256=digest(jar),
                candidate_path=jar,installed_sha256=installed_sha256,previous_plan=prior_plan,previous_plan_sha256=prior_plan_sha256,
                new_plan=document,new_plan_sha256=expected_plan_sha256,packaged_receipt=receipt,missing_receipt=missing_receipt,
                addon_preflight=addon_preflight,previous_plan_path=prior_plan_path,arguments=arguments)
            segment_pins.update(recovery_pins)
        elif production_render_recovery:
            production_render_failure_proof,recovery_pins=check_arc_production_render_failure(
                manifest_path=previous,client_path=client_path,expected_current=expected_current,candidate_sha256=digest(jar),
                installed_sha256=installed_sha256,previous_plan=prior_plan,previous_plan_sha256=prior_plan_sha256,
                new_plan=document,new_plan_sha256=expected_plan_sha256,packaged_receipt=receipt,missing_receipt=missing_receipt,
                addon_preflight=addon_preflight,previous_plan_path=prior_plan_path,arguments=arguments)
            segment_pins.update(recovery_pins)
        elif production_bootstrap_recovery:
            production_bootstrap_failure_proof,recovery_pins=check_arc_production_bootstrap_failure(
                manifest_path=previous,client_path=client_path,expected_current=expected_current,candidate_sha256=digest(jar),
                installed_sha256=installed_sha256,previous_plan=prior_plan,previous_plan_sha256=prior_plan_sha256,
                new_plan=document,new_plan_sha256=expected_plan_sha256,packaged_receipt=receipt,missing_receipt=missing_receipt,
                addon_preflight=addon_preflight,previous_plan_path=prior_plan_path,arguments=arguments)
            segment_pins.update(recovery_pins)
        elif bootstrap_recovery:
            if digest(jar)!=expected_current:raise ValueError('Addon bootstrap retry retains the frozen production candidate')
            bootstrap_failure_proof,recovery_pins=check_arc_addon_bootstrap_failure(manifest_path=previous,client_path=client_path,
                expected_current=expected_current,previous_plan=prior_plan,previous_plan_sha256=prior_plan_sha256,
                new_plan=document,new_plan_sha256=expected_plan_sha256,packaged_receipt=receipt,missing_receipt=missing_receipt,addon_preflight=addon_preflight)
            segment_pins.update(recovery_pins)
        elif recorder_recovery:
            recorder_failure_proof,recovery_pins=check_arc_recorder_failure(manifest_path=previous,client_path=client_path,
                packaged_receipt=receipt,previous=missing_receipt,expected_current=expected_current,
                previous_plan_path=prior_plan_path,previous_plan=prior_plan,previous_plan_sha256=prior_plan_sha256,
                arguments=arguments,new_plan=document,new_plan_sha256=expected_plan_sha256,addon_preflight=addon_preflight,candidate_sha256=digest(jar))
            if digest(jar)!=expected_current and recorder_failure_proof['kind']!='arc_core_recorder_failure':
                raise ValueError('Lifecycle recorder recovery retains the same production candidate')
            segment_pins.update(recovery_pins)
        elif continue_solar_regression_segment:
            core_inputs,core_pins=solar_regression_core_inputs(document,client_path,store)
            solar_segment_proof=check_solar_regression_segment_transition(**transition,**core_inputs,
                previous_arguments=arguments,previous_launch_args_sha256=hashlib.sha256(launch_bytes).hexdigest(),
                previous_plan_path=prior_plan_path,previous_receipt_path=previous)
            segment_pins.update(core_pins);segment_pins[str(receipt_path)]=digest(receipt_path)
        elif continue_arc_lifecycle_segment:
            hash_prefix='-Ddestiny2mod.guardianFeedbackPlanSha256='
            prior_hash_values=[line[len(hash_prefix):] for line in arguments if line.startswith(hash_prefix)]
            if len(prior_hash_values)!=1:raise ValueError('Arc lifecycle segment requires one actual plan SHA256 in current launch.args')
            lifecycle_segment_proof=check_arc_lifecycle_segment_transition(**transition,previous_launch_plan_sha256=prior_hash_values[0])
        else:segment_proof=check_arc_segment_transition(**transition)
        segment_pins.update({str(prior_plan_path):prior_plan_sha256,str(previous):previous_receipt_sha256,
                      str(client_path/'launch.args'):hashlib.sha256(launch_bytes).hexdigest()})
    arc=bool(document.get('arc_integration'))
    sources={str(p):digest(p) for p in feedback_sources(arc)}
    resources={str(p):digest(p) for p in feedback_resources(arc)}
    addon=None
    if addon_preflight is not None:
        preflight_path=store.safe(Path(addon_preflight).resolve(),False)
        preflight=json.loads(preflight_path.read_text(encoding='utf8'))
        if (preflight.get('exit_code')!=0 or preflight.get('source_drift')
                or preflight.get('candidate_sha256')!=digest(jar)
                or preflight.get('feedback_plan_sha256')!=expected_plan_sha256
                or (((explicit_segment and not continue_solar_regression_segment) or recorder_recovery or bootstrap_recovery or production_bootstrap_recovery or production_render_recovery or resource_bytes_bootstrap_recovery or resource_address_bootstrap_recovery or owned_geometry_render_recovery or owned_socket_render_recovery or owned_tfx_render_recovery or owned_lifecycle_render_recovery or owned_channel_query_render_recovery or owned_feedback_render_recovery or owned_field_origin_render_recovery) and (preflight.get('arc_integration') is not True
                    or preflight['source_pins'].get(str(Path(__file__).resolve()))!=digest(Path(__file__).resolve())))
                or ((continue_arc_lifecycle_segment or recorder_recovery and recorder_failure_proof['kind']!='arc_core_recorder_failure') and preflight.get('arc_lifecycle') is not True)
                or any(preflight['source_pins'].get(p)!=h for p,h in {**sources,**resources}.items())):
            raise ValueError('The compiled addon must bind this candidate, plan and current test sources')
        if continue_solar_regression_segment:
            check_solar_regression_addon_preflight(preflight,digest(jar),expected_plan_sha256,
                {**sources,**resources,str(Path(__file__).resolve()):digest(Path(__file__).resolve())})
            segment_pins[str(preflight_path)]=digest(preflight_path)
        addon=store.safe(preflight['addon'],False)
        if digest(addon)!=preflight['addon_sha256']:raise ValueError('Preflight addon changed')
    elif sources!=receipt['test_sources'] or resources!=receipt['test_resources']:
        raise ValueError('Changed addon sources require the existing compile preflight')
    attempt=receipt.get('continuation_attempt',1 if receipt.get('continued_from_candidate') else 0)+1
    suffix='' if attempt==1 else '-'+str(attempt)
    output=client_path/('guardian-feedback-continuation'+suffix)
    local_plan=client_path/('feedback-continuation-plan'+suffix+'.json')
    saved_receipt=client_path/('packaged-launch-interrupted'+suffix+'-receipt.json')
    saved_args=client_path/('launch-interrupted'+suffix+'.args')
    if solar_segment_proof is not None:
        solar_segment_proof.update(archived_previous_launch_args=str(saved_args),archived_previous_packaged_receipt=str(saved_receipt),
            previous_plan=str(prior_plan_path),previous_receipt=str(previous))
    if any(p.exists() for p in (output,local_plan,saved_receipt,saved_args)):
        raise ValueError('Preserve the earlier continuation')
    lines=(client_path/'launch.args').read_text(encoding='utf8').splitlines()
    prefixes=('-Ddestiny2mod.guardianFeedbackCandidate=','-Ddestiny2mod.guardianFeedbackPlan=',
              '-Ddestiny2mod.guardianFeedbackPlanSha256=','-Ddestiny2mod.guardianFeedbackOutput=')
    pvp_prefixes=('-Ddestiny2mod.guardianFeedbackPvpSession=',
        '-Ddestiny2mod.guardianFeedbackPvpSessionId=',
        '-Ddestiny2mod.guardianFeedbackPvpPort=',
        '-Ddestiny2mod.guardianFeedbackPeerName=')
    harness_prefixes=('-Ddestiny2mod.guardianFeedbackBatch=','-Ddestiny2mod.arcIntegrationClientSmoke=',
                       '-Ddestiny2mod.arcLifecycleClientSmoke=','-Ddestiny2mod.arcNativeVisualChecks=','-Ddestiny2mod.arcNativeAssetChecks=','-Ddestiny2mod.arcNativePixelChecks=','-Ddestiny2mod.arcNativeFarObserver=','-Ddestiny2mod.arcStaffSourcePictures=',
                      '-Ddestiny2mod.arcIntegrationEvidence=')
    lines=[line for line in lines if not line.strip().strip('"').startswith(prefixes+pvp_prefixes+harness_prefixes)]
    lines[:0]=[prefixes[0]+digest(jar),prefixes[1]+local_plan.as_posix(),
               prefixes[2]+expected_plan_sha256,prefixes[3]+output.as_posix()]
    lines[:0]=['-Ddestiny2mod.guardianFeedbackBatch='+str(not arc).lower(),
               '-Ddestiny2mod.arcIntegrationClientSmoke='+str(arc).lower(),
               '-Ddestiny2mod.arcLifecycleClientSmoke='+str(document.get('arc_lifecycle') is True).lower(),
               '-Ddestiny2mod.arcNativeVisualChecks='+str(document.get('arc_native_visual_checks') is True).lower(),
               '-Ddestiny2mod.arcNativeAssetChecks='+str(document.get('arc_native_asset_checks') is True).lower(),
               '-Ddestiny2mod.arcNativePixelChecks='+str(document.get('arc_native_pixel_checks') is True).lower(),
               '-Ddestiny2mod.arcNativeFarObserver='+str(document.get('arc_native_far_observer') is True).lower(),
               '-Ddestiny2mod.arcStaffSourcePictures='+str(document.get('arc_staff_source_pictures') is True).lower()]
    if arc:lines.insert(0,'-Ddestiny2mod.arcIntegrationEvidence='+output.as_posix())
    if document.get('pvp'):
        pvp=document['pvp']
        lines[:0]=['-Ddestiny2mod.guardianFeedbackPvpSession='+pvp['session_directory'],
            '-Ddestiny2mod.guardianFeedbackPvpSessionId='+pvp['session_id'],
            '-Ddestiny2mod.guardianFeedbackPvpPort='+str(pvp['loopback_port']),
            '-Ddestiny2mod.guardianFeedbackPeerName='+pvp['peer_name']]
    if any(digest(p)!=h for p,h in segment_pins.items()):raise ValueError('Arc segment previous frozen inputs changed')
    store.depend_on([client_path,jar,plan,*pins,*segment_pins,*([addon,preflight_path] if addon is not None else [])])
    if owned_field_origin_render_recovery:
        runtime=load_arc_field_origin_single_package_runtime(document)
        single_package_transition=runtime['hold_previous'](client_path,attempt,document['active_package_baseline'])
    elif owned_feedback_render_recovery:
        runtime=load_arc_single_current_package_runtime(document)
        single_package_transition=runtime['hold_previous'](client_path,attempt,document['active_package_baseline'])
    receipt_path.replace(saved_receipt)
    (client_path/'launch.args').replace(saved_args)
    store.shared_copy(jar,installed)
    if addon is not None:store.shared_copy(addon,client_path/'mods/feedback-validation-only.jar')
    store.shared_copy(plan,local_plan)
    (client_path/'launch.args').write_text('\n'.join(lines)+'\n',encoding='utf8')
    receipt.update(jar=str(jar),sha256=digest(jar),installed_copy_sha256=digest(jar),
        feedback_plan=str(plan),feedback_plan_sha256=expected_plan_sha256,
        selected_current_cases=document['selected_current_cases'],feedback_output=str(output),
        continued_from_candidate=expected_current,previous_results=str(previous),
        addon_recompiled=addon is not None,addon_compile_preflight=str(addon_preflight) if addon is not None else None,
        test_sources=sources,test_resources=resources,continuation_attempt=attempt,
        completed_logic_pass_next_candidate_reuse=completed_logic_pass and not explicit_segment,
        arc_segment_continuation=segment_proof,arc_lifecycle_segment_continuation=lifecycle_segment_proof,solar_regression_segment_continuation=solar_segment_proof,
        recorder_failure_continuation=recorder_failure_proof,addon_bootstrap_failure_continuation=bootstrap_failure_proof,production_bootstrap_failure_continuation=production_bootstrap_failure_proof,production_render_failure_continuation=production_render_failure_proof,resource_bytes_bootstrap_failure_continuation=resource_bytes_bootstrap_failure_proof,resource_address_bootstrap_failure_continuation=resource_address_bootstrap_failure_proof,owned_geometry_render_failure_continuation=owned_geometry_render_failure_proof,owned_socket_render_failure_continuation=owned_socket_render_failure_proof,owned_tfx_render_failure_continuation=owned_tfx_render_failure_proof,owned_lifecycle_render_failure_continuation=owned_lifecycle_render_failure_proof,owned_channel_query_render_failure_continuation=owned_channel_query_render_failure_proof,owned_feedback_render_failure_continuation=owned_feedback_render_failure_proof,single_current_package_transition=single_package_transition,active_package_baseline=document.get('active_package_baseline')if owned_feedback_render_recovery or owned_field_origin_render_recovery else None,owned_field_origin_render_failure_continuation=owned_field_origin_render_failure_proof,new_client_allocated=False)
    write(receipt_path,receipt)
    print(json.dumps(dict(client=str(client_path),candidate_sha256=digest(jar),
        selected_current_cases=document['selected_current_cases'],new_client_allocated=False)))


def prepare_feedback_recipient(client_path, expected_current):
    """Give the same frozen package a second local player's writable state.

    No second world or immutable package is copied. Mod/shader blobs remain
    content-addressed aliases; each JVM owns its options, config and logs.
    """
    client_path=Path(client_path).resolve();store=ArtifactStore();store.safe(client_path,False)
    receipt=json.loads((client_path/'packaged-launch-receipt.json').read_text(encoding='utf8'))
    plan=json.loads(Path(receipt['feedback_plan']).read_text(encoding='utf8'))
    if receipt['sha256']!=expected_current or 'paid_tripmine_pvp' not in plan['selected']['base']:
        raise ValueError('The frozen combined plan must select the real local PVP case')
    pvp=plan['pvp'];peer=store.safe(pvp['peer_state_directory'])
    session=store.safe(pvp['session_directory'])
    if (peer.exists() or session.exists() or not peer.is_relative_to(client_path) or not session.is_relative_to(client_path)
            or pvp['peer_name']!='D2TripRecipient' or not 1024<=pvp['loopback_port']<=65535):
        raise ValueError('Use the one fresh, bounded local player session')
    if digest(client_path/'mods/destiny2mod-1.0.0.jar')!=expected_current:
        raise ValueError('Frozen production alias differs')
    store.depend_on([client_path,receipt['feedback_plan']]);peer.mkdir();session.mkdir()
    for mod in sorted((client_path/'mods').glob('*.jar')):
        store.shared_copy(mod,peer/'mods'/mod.name)
    store.snapshot_tree(client_path/'shaderpacks',peer/'shaderpacks')
    for directory in ('config','defaultconfigs'):
        if (client_path/directory).is_dir():shutil.copytree(client_path/directory,peer/directory)
    shutil.copy2(client_path/'options.txt',peer/'options.txt')
    text=(peer/'options.txt').read_text()
    text=re.sub(r'^pauseOnLostFocus:.*$','pauseOnLostFocus:false',text,flags=re.M)
    (peer/'options.txt').write_text(text)
    lines=(client_path/'launch.args').read_text(encoding='utf8').splitlines()
    result=[];i=0
    profile=bytearray(hashlib.md5(('OfflinePlayer:'+pvp['peer_name']).encode()).digest())
    profile[6]=(profile[6]&15)|48;profile[8]=(profile[8]&63)|128
    values={'--gameDir':peer.as_posix(),'--username':pvp['peer_name'],
        '--uuid':uuid.UUID(bytes=bytes(profile)).hex,'--accessToken':'0'}
    while i<len(lines):
        line=lines[i];key=line.strip('"')
        if key.startswith(('-Xmx','-Xms','-Ddestiny2mod.guardianFeedbackOutput=','-Ddestiny2mod.guardianFeedbackRole=')):
            i+=1;continue
        if key in ('--quickPlayPath','--quickPlaySingleplayer','--quickPlayMultiplayer','--quickPlayRealms'):
            i+=2;continue
        if key in values:result.extend([line,values.pop(key)]);i+=2;continue
        result.append(line);i+=1
    for key,value in values.items():result.extend([key,value])
    result[:0]=['-Ddestiny2mod.guardianFeedbackRole=recipient',
        '-Ddestiny2mod.guardianFeedbackOutput='+(peer/'guardian-feedback-recipient').as_posix()]
    result=local_logging(peer,result)
    (peer/'launch.args').write_text('\n'.join(result)+'\n',encoding='utf8')
    write(peer/'shared-package-receipt.json',dict(candidate_sha256=expected_current,
        frozen_package=str(client_path),role='real_local_recipient',same_mod_and_shader_blobs=True,
        new_frozen_package=False,heap_gb=None,network='127.0.0.1 only; no publishServer/LAN ping',
        copied_world=False,independent_mutable_state=True,session=str(session),pvp=pvp))
    print(json.dumps(dict(peer_state=str(peer),frozen_package=str(client_path),new_frozen_package=False)))


def rebuild_feedback_addon(client_path, attempt=1):
    """Repair only a failed pre-world addon bootstrap, retaining its logs/JAR."""
    client_path=Path(client_path).resolve()
    validation=_project_path(ROOT/'build/renegades-client-placeholder').parent.resolve()
    if not client_path.is_relative_to(validation):raise ValueError('External managed client required')
    receipt_path=client_path/'packaged-launch-receipt.json'
    receipt=json.loads(receipt_path.read_text(encoding='utf8'))
    if not receipt.get('feedback_batch'):raise ValueError('Only integrated feedback addons are supported')
    jar=Path(receipt['jar'])
    if digest(jar)!=receipt['sha256'] or digest(client_path/'mods'/jar.name)!=receipt['sha256']:
        raise ValueError('Production candidate changed')
    if any((client_path/'guardian-feedback-batch'/name).exists() for name in ('receipt.json','batch-receipt.json')):
        raise ValueError('A started scenario is not a bootstrap-only repair')
    if attempt not in range(1,4):raise ValueError('At most three explicit bootstrap repairs')
    backup=client_path/f'bootstrap-rejected-{attempt}'
    if backup.exists():raise ValueError('Keep earlier bootstrap repair; choose a new explicit attempt')
    source=client_path/f'feedback-addon-source-{attempt}'
    classes=client_path/f'feedback-addon-classes-{attempt}'
    if source.exists() or classes.exists():raise ValueError('Preserve earlier compiler outputs')
    backup.mkdir()
    for name in ('client.log','client.stderr.log','launch.args','compile-addon.log','packaged-launch-receipt.json'):
        if(client_path/name).exists():shutil.copy2(client_path/name,backup/name)
    old=client_path/'mods/feedback-validation-only.jar'
    if old.exists():old.replace(backup/old.name)
    source.mkdir();classes.mkdir()
    tests=stage_feedback_sources(source)
    (source/'ValidationAddon.java').write_text('package com.atlanticpho.destiny2mod.validation;\n@net.neoforged.fml.common.Mod("feedback_validation") public final class ValidationAddon { public ValidationAddon(){} }\n',encoding='utf8')
    lines=(client_path/'launch.args').read_text().splitlines();i=lines.index('"-cp"')+1
    cp=lines[i].strip('"').replace('\\\\','\\')
    annotations=sorted((Path.home()/'.gradle/caches/modules-2/files-2.1/org.jetbrains/annotations').glob('*/*/*.jar'))[-1]
    compile_cp=str(jar)+';'+cp+';'+str(annotations)+';'+';'.join(str(p) for p in feedback_compile_dependencies())
    args=['-proc:none','--release','21','-encoding','UTF-8','-sourcepath',str(source),'-classpath',compile_cp,'-d',str(classes),*[str(source/p.name) for p in tests],str(source/'ValidationAddon.java')]
    argfile=client_path/f'compile-feedback-addon-{attempt}.args';argfile.write_text('\n'.join('"'+a.replace('\\','\\\\')+'"'for a in args),encoding='utf8')
    result=subprocess.run([str(JAVA/'javac.exe'),'-J-Duser.language=en','@'+str(argfile)],capture_output=True,text=True,encoding='utf8',errors='replace')
    (client_path/f'compile-feedback-addon-{attempt}.log').write_text(result.stdout+result.stderr,encoding='utf8')
    if result.returncode:raise RuntimeError(result.stdout+result.stderr)
    with zipfile.ZipFile(old,'x',zipfile.ZIP_DEFLATED) as z:
        z.writestr('META-INF/neoforge.mods.toml',addon_metadata('feedback_validation'))
        for resource in feedback_resources():z.write(resource,feedback_resource_name(resource))
        for path in classes.rglob('*.class'):z.write(path,path.relative_to(classes).as_posix())
    # A Windows drive path is not a URL. Retain an available seed log config
    # using a real file URI; otherwise use the normal runtime logging config.
    fixed=local_logging(client_path,lines,f'feedback-log4j2-{attempt}.xml')
    (client_path/'launch.args').write_text('\n'.join(fixed)+'\n',encoding='utf8')
    receipt.update(test_sources={str(p):digest(p) for p in tests},test_resources={str(p):digest(p) for p in feedback_resources()},bootstrap_repair='Separate module packages; real isolated-world open flow; external logging',bootstrap_attempt=attempt,bootstrap_backup=str(backup))
    write(receipt_path,receipt)
    ArtifactStore().pin(receipt['artifact_token'])
    print(json.dumps(dict(client=str(client_path),candidate_unchanged=receipt['sha256'],addon_sha256=digest(old))))

if __name__=='__main__':
    p=argparse.ArgumentParser();sub=p.add_subparsers(dest='action',required=True)
    b=sub.add_parser('package');b.add_argument('frozen');b.add_argument('template');b.add_argument('output')
    repair=sub.add_parser('rebuild-feedback-addon');repair.add_argument('client');repair.add_argument('--attempt',type=int,default=1)
    continuation=sub.add_parser('continue-feedback-batch');continuation.add_argument('client');continuation.add_argument('jar')
    continuation.add_argument('--feedback-plan',required=True);continuation.add_argument('--feedback-plan-sha256',required=True)
    continuation.add_argument('--expected-current',required=True)
    continuation.add_argument('--addon-preflight')
    segments=continuation.add_mutually_exclusive_group()
    segments.add_argument('--continue-arc-segment',action='store_true',help='Explicit same-candidate, disjoint Solar-to-Arc segment with pinned previous evidence and fresh Arc addon preflight')
    segments.add_argument('--continue-arc-lifecycle-segment',action='store_true',help='Explicit same-candidate original-Arc-to-lifecycle segment with exact case catalogs and fresh lifecycle addon preflight')
    segments.add_argument('--continue-solar-regression-segment',action='store_true',help='Explicit same-candidate core5/lifecycle4-to-Solar6 regression with pinned raw evidence and fresh Solar addon preflight')
    segments.add_argument('--previous-owned-field-origin-render-failure',help='Exact R119 actual field-origin failure and reviewed raw transport repair; explicit unplanned Adapter before/class evidence; one current package and full five plus nineteen rerun')
    segments.add_argument('--previous-owned-feedback-render-failure',help='Exact exited R118 source18 feedback failure; approved complete source repair, exact active-CAS relocation and temporary previous-package hold, full five plus nineteen rerun')
    segments.add_argument('--previous-owned-channel-query-render-failure',help='Exact R117 actual414428AF Work39 query render crash; exact actual-program source repair and captured previously unplanned source/class evidence, full five plus nineteen rerun and fresh preflight')
    segments.add_argument('--previous-owned-lifecycle-render-failure',help='Exact R116 original Fists lifecycle/source-tail render failure; retain Staff original failure, exact lifecycle and normal-C test composition, all five plus nineteen checks rerun and fresh full preflight')
    segments.add_argument('--previous-owned-tfx-render-failure',help='Exact R115 indexed_random body-material render crash; complete reviewed TFX repair, actual unplanned source-before and original-JAR-class proof, full five plus nineteen rerun and fresh full preflight')
    segments.add_argument('--previous-owned-socket-render-failure',help='Exact R114 real-world source model socket render crash; original partial evidence, reviewed complete socket repair, all five plus nineteen checks rerun and fresh full addon preflight')
    segments.add_argument('--previous-owned-geometry-render-failure',help='Exact R113 real-world owned geometry1 render crash; preserve partial checkpoints, reviewed source lookup repair, full five plus nineteen rerun and fresh exact addon preflight')
    segments.add_argument('--previous-resource-address-bootstrap-failure',help='Exact R112 invalid-resource-address bootstrap failure; reviewed two case-only payload renames, catalog address replacements and catalog pin, five plus nineteen checks and fresh full addon preflight')
    segments.add_argument('--previous-resource-bytes-bootstrap-failure',help='Exact archived R111 raw-byte bootstrap rejection; restore six originally frozen JSON resources, retain five cases plus nineteen native features, and require the published tool and fresh addon preflight')
    segments.add_argument('--previous-production-render-failure',help='External exact Flashbang Compute-stage crash; reviewed production and test publications, new candidate, unchanged five plus eleven checks and fresh Arc addon preflight')
    segments.add_argument('--previous-production-bootstrap-failure',help='External unaccepted production resource-load failure; exact one-line Staff family repair, different candidate, unchanged five plus eleven checks and fresh Arc addon preflight')
    segments.add_argument('--previous-recorder-failure',help='External manifest for the observed Arc lifecycle NaN recorder failure; never substitutes for existing raw results')
    recipient=sub.add_parser('prepare-feedback-recipient');recipient.add_argument('client');recipient.add_argument('--expected-current',required=True)
    preflight=sub.add_parser('preflight-feedback-addon');preflight.add_argument('jar');preflight.add_argument('launch_seed');preflight.add_argument('output')
    preflight.add_argument('--feedback-plan',required=True);preflight.add_argument('--feedback-plan-sha256',required=True)
    c=sub.add_parser('client');c.add_argument('frozen');c.add_argument('jar');c.add_argument('name')
    c.add_argument('--weapons',nargs='+');c.add_argument('--extra-air',action='store_true')
    c.add_argument('--shader-template',required=True);c.add_argument('--heap-gb',type=int,choices=range(8,17))
    c.add_argument('--first-person',action='store_true');c.add_argument('--inspect-only',action='store_true');c.add_argument('--scale',action='store_true')
    c.add_argument('--native-body',action='store_true')
    c.add_argument('--client-seed')
    c.add_argument('--feedback-batch',action='store_true')
    c.add_argument('--preflight-attempt',type=int,default=0)
    c.add_argument('--feedback-plan');c.add_argument('--feedback-plan-sha256')
    a=p.parse_args()
    if a.action=='package':package(a.frozen,a.template,a.output)
    elif a.action=='rebuild-feedback-addon':rebuild_feedback_addon(a.client,a.attempt)
    elif a.action=='continue-feedback-batch':continue_feedback_batch(a.client,a.jar,a.feedback_plan,a.feedback_plan_sha256,a.expected_current,a.addon_preflight,a.continue_arc_segment,a.continue_arc_lifecycle_segment,a.previous_recorder_failure,continue_solar_regression_segment=a.continue_solar_regression_segment,previous_production_bootstrap_failure=a.previous_production_bootstrap_failure,previous_production_render_failure=a.previous_production_render_failure,previous_resource_bytes_bootstrap_failure=a.previous_resource_bytes_bootstrap_failure,previous_resource_address_bootstrap_failure=a.previous_resource_address_bootstrap_failure,previous_owned_geometry_render_failure=a.previous_owned_geometry_render_failure,previous_owned_socket_render_failure=a.previous_owned_socket_render_failure,previous_owned_tfx_render_failure=a.previous_owned_tfx_render_failure,previous_owned_lifecycle_render_failure=a.previous_owned_lifecycle_render_failure,previous_owned_channel_query_render_failure=a.previous_owned_channel_query_render_failure,previous_owned_feedback_render_failure=a.previous_owned_feedback_render_failure,previous_owned_field_origin_render_failure=a.previous_owned_field_origin_render_failure)
    elif a.action=='prepare-feedback-recipient':prepare_feedback_recipient(a.client,a.expected_current)
    elif a.action=='preflight-feedback-addon':preflight_feedback_addon(a.jar,a.launch_seed,a.output,a.feedback_plan,a.feedback_plan_sha256)
    else:client(a.frozen,a.jar,a.name,a.weapons,a.extra_air,a.shader_template,a.heap_gb,a.first_person,a.inspect_only,a.scale,a.native_body,a.client_seed,a.feedback_batch,a.preflight_attempt,a.feedback_plan,a.feedback_plan_sha256)
