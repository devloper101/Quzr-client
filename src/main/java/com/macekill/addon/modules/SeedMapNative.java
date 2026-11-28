package com.macekill.addon.modules;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/** Loads Quzr's bundled offline Cubiomes seed-map bridge. */
final class SeedMapNative {
    private static boolean loaded;

    private SeedMapNative() {}

    static synchronized int[] findNearest(long seed, int structureId, int x, int z, int radius, int[] visited) {
        load();
        return findNearestNative(seed, structureId, x, z, radius, visited);
    }

    private static void load() {
        if (loaded) return;
        String os = System.getProperty("os.name", "").toLowerCase();
        String arch = System.getProperty("os.arch", "").toLowerCase();
        if (!os.contains("win") || !(arch.equals("amd64") || arch.equals("x86_64"))) {
            throw new UnsupportedOperationException("The bundled offline seed map currently supports Windows x64.");
        }
        Path dll = null;
        try (InputStream in = SeedMapNative.class.getResourceAsStream("/quzr/natives/windows-x86_64/seedmap.dll")) {
            if (in == null) throw new IOException("Bundled seed map library is missing.");
            dll = Files.createTempFile("quzr-seedmap-", ".dll");
            Files.copy(in, dll, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            dll.toFile().deleteOnExit();
            System.load(dll.toAbsolutePath().toString());
            loaded = true;
        } catch (IOException | UnsatisfiedLinkError e) {
            if (dll != null) try { Files.deleteIfExists(dll); } catch (IOException ignored) { }
            throw new IllegalStateException("Could not load Quzr's offline structure map engine.", e);
        }
    }

    private static native int[] findNearestNative(long seed, int structureId, int x, int z, int radius, int[] visited);
}
