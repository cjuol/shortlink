package com.cjuol.shortlink.qr;

import com.google.zxing.qrcode.decoder.Version;

/**
 * Calcula qué módulos son "funcionales" (no datos) para una versión de QR:
 * patrones de posición (finder) + separadores, patrones de sincronización
 * (timing), patrones de alineación, información de formato, módulo oscuro e
 * información de versión. Estos módulos deben renderizarse intactos.
 */
final class FunctionalZones {

    private FunctionalZones() {
    }

    static boolean[][] compute(int versionNumber) {
        int dimension = 17 + 4 * versionNumber;
        boolean[][] f = new boolean[dimension][dimension];

        // Finder (7x7) + separador (1 módulo) en las tres esquinas.
        markFinder(f, 0, 0);
        markFinder(f, dimension - 8, 0);
        markFinder(f, 0, dimension - 8);

        // Timing: fila 6 y columna 6.
        for (int i = 8; i < dimension - 8; i++) {
            f[6][i] = true;
            f[i][6] = true;
        }

        // Alineación (versión >= 2), saltando las que caen sobre un finder.
        if (versionNumber >= 2) {
            int[] centers = Version.getVersionForNumber(versionNumber).getAlignmentPatternCenters();
            for (int cx : centers) {
                for (int cy : centers) {
                    if (!f[cy][cx]) {
                        markAlignment(f, cx, cy);
                    }
                }
            }
        }

        // Información de formato (15 bits) + módulo oscuro fijo.
        markFormatInfo(f, dimension);
        f[dimension - 8][8] = true;

        // Información de versión (versión >= 7).
        if (versionNumber >= 7) {
            markVersionInfo(f, dimension);
        }

        return f;
    }

    private static void markFinder(boolean[][] f, int x0, int y0) {
        for (int y = y0; y < y0 + 8; y++) {
            for (int x = x0; x < x0 + 8; x++) {
                f[y][x] = true;
            }
        }
    }

    private static void markAlignment(boolean[][] f, int cx, int cy) {
        for (int y = cy - 2; y <= cy + 2; y++) {
            for (int x = cx - 2; x <= cx + 2; x++) {
                f[y][x] = true;
            }
        }
    }

    private static void markFormatInfo(boolean[][] f, int dimension) {
        int[][] first = {
                {8, 0}, {8, 1}, {8, 2}, {8, 3}, {8, 4}, {8, 5}, {8, 7}, {8, 8},
                {7, 8}, {5, 8}, {4, 8}, {3, 8}, {2, 8}, {1, 8}, {0, 8}
        };
        for (int[] p : first) {
            f[p[1]][p[0]] = true;
        }
        // Segunda copia: fila 8 (top-right) y columna 8 (bottom-left).
        for (int i = 0; i < 8; i++) {
            f[8][dimension - 1 - i] = true;
        }
        for (int i = 0; i < 7; i++) {
            f[dimension - 7 + i][8] = true;
        }
    }

    private static void markVersionInfo(boolean[][] f, int dimension) {
        for (int y = 0; y < 6; y++) {
            for (int x = dimension - 11; x <= dimension - 9; x++) {
                f[y][x] = true;
            }
        }
        for (int y = dimension - 11; y <= dimension - 9; y++) {
            for (int x = 0; x < 6; x++) {
                f[y][x] = true;
            }
        }
    }
}
