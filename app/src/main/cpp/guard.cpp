#include <jni.h>
#include <cstdint>
#include <cstring>

// Expected activation code is stored XOR-masked so it does not appear as plain text in the .so.
// Recover the plain text by XOR-ing each byte with MASK (0x5A).
static const uint8_t EXPECTED[] = {
    0x14, 0x1B, 0x0E, 0x13, 0x0C, 0x1F, 0x77, 0x68, 0x6A, 0x68, 0x6C
};
static const uint8_t MASK = 0x5A;

extern "C" JNIEXPORT jboolean JNICALL
Java_com_wanfengyyds_muxue_pages_fragment1_soguard_NativeGuard_verify(
        JNIEnv *env, jclass, jstring input) {
    if (input == nullptr) return JNI_FALSE;
    const char *s = env->GetStringUTFChars(input, nullptr);
    if (s == nullptr) return JNI_FALSE;

    size_t n = std::strlen(s);
    jboolean ok = (n == sizeof(EXPECTED)) ? JNI_TRUE : JNI_FALSE;
    if (ok == JNI_TRUE) {
        for (size_t i = 0; i < n; i++) {
            if ((uint8_t) (((uint8_t) s[i]) ^ MASK) != EXPECTED[i]) {
                ok = JNI_FALSE;
                break;
            }
        }
    }
    env->ReleaseStringUTFChars(input, s);
    return ok;
}
