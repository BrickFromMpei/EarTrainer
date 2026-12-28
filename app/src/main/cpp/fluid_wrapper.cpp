#include <jni.h>
#include <android/log.h>
#include <fluidsynth.h>
#include <string.h>
#include <stdlib.h>
#include <stdio.h>

#define LOG_TAG "FluidNative"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

typedef struct {
    fluid_settings_t *settings;
    fluid_synth_t *synth;
    fluid_audio_driver_t *driver;
} NativeHandle;

extern "C" {

JNIEXPORT jlong JNICALL
Java_com_eartrainer_audio_FluidNative_nativeInit(JNIEnv *env, jclass, jdouble sampleRate,
                                                 jstring driverHint) {
    NativeHandle *h = (NativeHandle *) calloc(1, sizeof(NativeHandle));
    h->settings = new_fluid_settings();

    double sr = sampleRate > 0 ? sampleRate : 44100.0;
    fluid_settings_setnum(h->settings, "synth.sample-rate", sr);
    fluid_settings_setint(h->settings, "synth.polyphony", 64);
    fluid_settings_setstr(h->settings, "synth.reverb.active", "yes");
    fluid_settings_setstr(h->settings, "synth.chorus.active", "yes");

    /* driverHint пуст -> FluidSynth сам выберет лучший доступный драйвер (на Android — Oboe/AAudio). */
    if (driverHint != NULL) {
        const char *hint = env->GetStringUTFChars(driverHint, NULL);
        if (hint != NULL && hint[0] != '\0') {
            fluid_settings_setstr(h->settings, "audio.driver", hint);
            LOGI("audio.driver = %s", hint);
        }
        env->ReleaseStringUTFChars(driverHint, hint);
    }

    h->synth = new_fluid_synth(h->settings);
    if (h->synth == NULL) {
        LOGE("new_fluid_synth failed");
        delete_fluid_settings(h->settings);
        free(h);
        return 0;
    }

    h->driver = new_fluid_audio_driver(h->settings, h->synth);
    if (h->driver == NULL) {
        LOGE("new_fluid_audio_driver failed");
        delete_fluid_synth(h->synth);
        delete_fluid_settings(h->settings);
        free(h);
        return 0;
    }
    LOGI("fluidsynth init OK, version %s", fluid_version_str());
    return (jlong) (uintptr_t) h;
}

JNIEXPORT jint JNICALL
Java_com_eartrainer_audio_FluidNative_nativeLoadSfont(JNIEnv *env, jclass, jlong handle,
                                                      jstring path) {
    NativeHandle *h = (NativeHandle *) (uintptr_t) handle;
    if (!h) return -1;
    const char *p = env->GetStringUTFChars(path, NULL);
    int id = fluid_synth_sfload(h->synth, p, 1);
    if (id == FLUID_FAILED) LOGE("sfload failed: %s", p); else LOGI("sfload OK id=%d", id);
    env->ReleaseStringUTFChars(path, p);
    return id;
}

JNIEXPORT void JNICALL
Java_com_eartrainer_audio_FluidNative_nativeNoteOn(JNIEnv *env, jclass, jlong handle, jint ch,
                                                   jint key, jint vel) {
    NativeHandle *h = (NativeHandle *) (uintptr_t) handle;
    if (h) fluid_synth_noteon(h->synth, ch, key, vel);
}

JNIEXPORT void JNICALL
Java_com_eartrainer_audio_FluidNative_nativeNoteOff(JNIEnv *env, jclass, jlong handle, jint ch,
                                                    jint key) {
    NativeHandle *h = (NativeHandle *) (uintptr_t) handle;
    if (h) fluid_synth_noteoff(h->synth, ch, key);
}
JNIEXPORT void JNICALL
Java_com_eartrainer_audio_FluidNative_nativeAllNotesOff(JNIEnv *env, jclass, jlong handle, jint ch) {
    NativeHandle *h = (NativeHandle *) (uintptr_t) handle;
    if (h) fluid_synth_all_notes_off(h->synth, ch);
}

JNIEXPORT void JNICALL
Java_com_eartrainer_audio_FluidNative_nativeSetProgram(JNIEnv *env, jclass, jlong handle, jint ch,
                                                       jint bank, jint prog) {
    NativeHandle *h = (NativeHandle *) (uintptr_t) handle;
    if (!h) return;
    fluid_synth_bank_select(h->synth, ch, bank);
    fluid_synth_program_change(h->synth, ch, prog);
}

JNIEXPORT void JNICALL
Java_com_eartrainer_audio_FluidNative_nativeSetGain(JNIEnv *env, jclass, jlong handle, jdouble gain) {
    NativeHandle *h = (NativeHandle *) (uintptr_t) handle;
    if (h) fluid_settings_setnum(h->settings, "synth.gain", gain);
}

JNIEXPORT void JNICALL
Java_com_eartrainer_audio_FluidNative_nativeSetReverb(JNIEnv *env, jclass, jlong handle,
                                                      jboolean on, jdouble room, jdouble damping) {
    NativeHandle *h = (NativeHandle *) (uintptr_t) handle;
    if (!h) return;
    fluid_synth_set_reverb_on(h->synth, on ? 1 : 0);
    if (on) fluid_synth_set_reverb(h->synth, room, damping, 0.5, 0.6);
}

JNIEXPORT void JNICALL
Java_com_eartrainer_audio_FluidNative_nativeSetChorus(JNIEnv *env, jclass, jlong handle, jboolean on) {
    NativeHandle *h = (NativeHandle *) (uintptr_t) handle;
    if (!h) return;
    fluid_synth_set_chorus_on(h->synth, on ? 1 : 0);
    if (on) fluid_synth_set_chorus(h->synth, 3, 0.4, 0.7, 2.0, 0);
}

JNIEXPORT jstring JNICALL
Java_com_eartrainer_audio_FluidNative_nativeAvailableDrivers(JNIEnv *env, jclass) {
    /* Публичного перечисления драйверов в этом билде нет — возвращаем версию FluidSynth. */
    return env->NewStringUTF(fluid_version_str());
}

JNIEXPORT void JNICALL
Java_com_eartrainer_audio_FluidNative_nativeRelease(JNIEnv *env, jclass, jlong handle) {
    NativeHandle *h = (NativeHandle *) (uintptr_t) handle;
    if (!h) return;
    if (h->driver) delete_fluid_audio_driver(h->driver);
    if (h->synth) delete_fluid_synth(h->synth);
    if (h->settings) delete_fluid_settings(h->settings);
    free(h);
    LOGI("fluidsynth released");
}

} /* extern "C" */
