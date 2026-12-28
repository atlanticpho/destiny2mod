# SecureJarHandler registry ownership

The vendored provider is from the official 3.0.8 sources archive:
https://maven.neoforged.net/releases/cpw/mods/securejarhandler/3.0.8/securejarhandler-3.0.8-sources.jar

Original source SHA256: `16da2f64ff467c0f5ec25797c3182d8ab386717f14ccd4a4c461697698e2fc9d`.

Only `getFileSystem` changes: perform one lookup under the same registry monitor
already used by registration and removal. The original reads a HashMap without
that monitor during concurrent registration. A resize can report a live URI as
missing. Missing and closed filesystems still fail; no retry or fallback is added.

`tools/weapon_pipeline/prepare_union_runtime.py` compiles this provider against
the original binary and replaces only its class entries in an immutable runtime
dependency. The Gradle cache is untouched. The normal client module/class paths
both reference the same corrected dependency; the MOD JAR is unchanged.

This corrects a dependency concurrency bug, not a skill or render exception.
Keep NeoForge `earlyWindowControl=true`: disabling it makes vanilla MC request
an OpenGL 3.2 context, which cannot run the existing 4.3 compute shaders.
