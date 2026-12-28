// Authored source only. Not built, loaded or executed while the skill is incomplete.
// Import identities: solar_work39_closure_run4/report.json, original_CRT_imports.
#define WIN32_LEAN_AND_MEAN
#define NOMINMAX
#include <Windows.h>
#include <jni.h>
#include <xmmintrin.h>
#include <emmintrin.h>
#include <mutex>

namespace {
using Unary = float(__cdecl *)(float);
using Binary = float(__cdecl *)(float, float);
std::once_flag initialize_once;
HMODULE source_math_module = nullptr;
Unary source_tanf = nullptr, source_acosf = nullptr, source_sinf = nullptr;
Unary source_cosf = nullptr, source_sqrtf = nullptr, source_asinf = nullptr, source_expf = nullptr;
Binary source_atan2f = nullptr, source_powf = nullptr;

void fail(JNIEnv* env, const char* message) {
    jclass type = env->FindClass("java/lang/IllegalStateException");
    if (type != nullptr) env->ThrowNew(type, message);
}

bool ready(JNIEnv* env) {
    std::call_once(initialize_once, [] {
        // The original executable imports these API-set float entrypoints.
        // Resolve the OS implementation; do not substitute Java double math or
        // execute copied game instructions. Keep it loaded for the process lifetime.
        source_math_module = LoadLibraryExW(L"api-ms-win-crt-math-l1-1-0.dll", nullptr,
                                           LOAD_LIBRARY_SEARCH_SYSTEM32);
        if (source_math_module == nullptr) return;
        source_tanf = reinterpret_cast<Unary>(GetProcAddress(source_math_module, "tanf"));
        source_acosf = reinterpret_cast<Unary>(GetProcAddress(source_math_module, "acosf"));
        source_sinf = reinterpret_cast<Unary>(GetProcAddress(source_math_module, "sinf"));
        source_cosf = reinterpret_cast<Unary>(GetProcAddress(source_math_module, "cosf"));
        source_sqrtf = reinterpret_cast<Unary>(GetProcAddress(source_math_module, "sqrtf"));
        source_asinf = reinterpret_cast<Unary>(GetProcAddress(source_math_module, "asinf"));
        source_expf = reinterpret_cast<Unary>(GetProcAddress(source_math_module, "expf"));
        source_atan2f = reinterpret_cast<Binary>(GetProcAddress(source_math_module, "atan2f"));
        source_powf = reinterpret_cast<Binary>(GetProcAddress(source_math_module, "powf"));
    });
    if (source_tanf && source_acosf && source_sinf && source_cosf && source_sqrtf
            && source_atan2f && source_powf && source_asinf && source_expf) return true;
    fail(env, "The original Windows float CRT math imports could not be resolved");
    return false;
}
}

extern "C" JNIEXPORT void JNICALL
Java_com_atlanticpho_destiny2mod_ability_NativeSolarFloatMath_initializeNative(JNIEnv* env, jclass) {
    ready(env);
}

extern "C" JNIEXPORT jfloat JNICALL
Java_com_atlanticpho_destiny2mod_ability_NativeSolarFloatMath_unaryNative(
        JNIEnv* env, jclass, jint operation, jfloat value) {
    if (!ready(env)) return 0; //A pending Java exception prevents use of this value.
    switch (operation) {
    case 0: return _mm_cvtss_f32(_mm_rsqrt_ps(_mm_set1_ps(value)));
    case 1: return source_tanf(value);
    case 2: return source_acosf(value);
    case 3: return source_sinf(value);
    case 4: return source_cosf(value);
    case 5:
        // Original source uses ordered nonnegative SQRTSS, CRT sqrtf otherwise.
        return value >= 0.0f ? _mm_cvtss_f32(_mm_sqrt_ss(_mm_set_ss(value))) : source_sqrtf(value);
    case 6: return _mm_cvtss_f32(_mm_cvtepi32_ps(_mm_cvtps_epi32(_mm_set1_ps(value))));
    case 7: return source_asinf(value);
    case 8: return source_expf(value);
    default:
        fail(env, "Unknown original unary math operation");
        return 0;
    }
}

extern "C" JNIEXPORT jfloat JNICALL
Java_com_atlanticpho_destiny2mod_ability_NativeSolarFloatMath_binaryNative(
        JNIEnv* env, jclass, jint operation, jfloat first, jfloat second) {
    if (!ready(env)) return 0;
    switch (operation) {
    case 0: return source_atan2f(first, second);
    case 1: return source_powf(first, second);
    default:
        fail(env, "Unknown original binary math operation");
        return 0;
    }
}
