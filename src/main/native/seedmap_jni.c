#include <jni.h>
#include <stdint.h>
#include <stdlib.h>

/* Include the version-aware Cubiomes bindings in this translation unit so
 * the small JNI adapter can call their internal nearest-position routines. */
#include "bindings.c"

JNIEXPORT jintArray JNICALL
Java_com_macekill_addon_modules_SeedMapNative_findNearestNative(
    JNIEnv *env, jclass klass, jlong seed, jint structureType,
    jint centerX, jint centerZ, jint radius, jintArray visitedArray)
{
    (void) klass;
    if (radius <= 0 || radius > 50000 || visitedArray == NULL)
        return NULL;

    jsize visitedLength = (*env)->GetArrayLength(env, visitedArray);
    if (visitedLength > (jsize)(8192 * 2)) visitedLength = 8192 * 2;
    jint *visited = (*env)->GetIntArrayElements(env, visitedArray, NULL);
    if (visited == NULL) return NULL;

    quzr_visited_count = visitedLength / 2;
    for (int i = 0; i < quzr_visited_count; i++) {
        quzr_visited[i].x = visited[i * 2];
        quzr_visited[i].z = visited[i * 2 + 1];
    }
    (*env)->ReleaseIntArrayElements(env, visitedArray, visited, JNI_ABORT);

    int32_t criterion[10] = { 0, structureType, -1, 0, 0, 0, 0, 0, radius, -1 };
    int rc = sf_configure(MC_NEWEST, SF_JAVA, SF_TARGET_ORIGIN, 0, criterion, 1, NULL, 0);
    if (rc < 0) return NULL;

    Crit *c = &g_crit[0];
    applySeed(sf_gen(c->dim), c->dim, (uint64_t) seed);
    if (c->dim == DIM_END) {
        initSurfaceNoise(&g_ensn, DIM_END, (uint64_t) seed);
        g_ensnready = 1;
    }

    Pos nearest[64];
    int biomes[64];
    int count = sf_collect(c, (uint64_t) seed, centerX, centerZ, radius, nearest, biomes, 64);
    if (count <= 0) return NULL;

    jint values[3] = { nearest[0].x, nearest[0].z, c->dim };
    jintArray result = (*env)->NewIntArray(env, 3);
    if (result != NULL) (*env)->SetIntArrayRegion(env, result, 0, 3, values);
    return result;
}
